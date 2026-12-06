package com.airwave.wallet.session

import com.airwave.wallet.holdings.HoldingIds
import com.airwave.wallet.holdings.HoldingRow
import com.airwave.wallet.holdings.HoldingsHttp
import com.airwave.wallet.holdings.RpcHoldings
import com.airwave.wallet.holdings.TokenProgramKind
import com.airwave.wallet.addressbook.AddressBookFile
import com.airwave.wallet.home.TokenSendRules
import com.airwave.wallet.sns.SnsName
import com.airwave.wallet.sns.SnsProxy
import com.airwave.wallet.sns.SnsSchedule
import com.airwave.wallet.mwa.tx.SignTxMath
import com.airwave.wallet.mwa.tx.SignTxV1
import com.airwave.wallet.settings.RpcResolver
import com.airwave.wallet.solana.SendMessage
import com.airwave.wallet.solana.SolanaJsonRpc
import com.airwave.wallet.vault.BurnerKeys
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.math.BigInteger

/**
 * Builds, approves, and submits one in-wallet send from the home stack.
 * The unsigned bytes stay in memory on the session.
 */
fun WalletModel.armSnsResolve() {
    resolveJob?.cancel()
    val raw = sendRecipient
    val direct = raw.trim()
    if (TokenSendRules.isPubkey(direct)) {
        sendPill = direct
        sendPillName = null
        return
    }
    val name = SnsName.finished(raw)
    if (name == null) {
        sendPill = null
        sendPillName = null
        return
    }
    if (sendPillName != name) {
        sendPill = null
        sendPillName = null
    }
    val wait = SnsSchedule.waitMs(System.currentTimeMillis(), lastLookupAt)
    val generation = sendGen
    resolveJob = viewModelScope.launch {
        delay(wait)
        if (generation != sendGen) return@launch
        lastLookupAt = System.currentTimeMillis()
        val address = withContext(Dispatchers.IO) { SnsProxy.resolve(name) }
        if (generation != sendGen || SnsName.finished(sendRecipient) != name) return@launch
        sendPill = address
        sendPillName = if (address == null) null else name
    }
}

internal fun WalletModel.matchesBook(): Boolean {
    val cards = (addressBook as? AddressBookFile.Cards)?.cards ?: return false
    val trimmed = sendRecipient.trim()
    val name = SnsName.finished(sendRecipient)
    return cards.any { it.address == trimmed || (name != null && it.sns == name) }
}

fun WalletModel.confirmTokenSend() {
    if (sendBusy || sendConfirmHeld) return
    val row = holdings.snapshot.rows.firstOrNull { it.id == tokenDetailId } ?: return
    val amount = TokenSendRules.parseAmount(sendAmount, row.decimals, row.scaledUiMultiplier) ?: return
    val recipient = sendRecipient.trim()
    val rpc = RpcResolver.endpointForCluster(settings.cluster, settings)
    if (rpc == null) {
        sendError = "send.network"
        return
    }
    if (TokenSendRules.isPubkey(recipient)) {
        startSend(row, amount, recipient, rpc)
        return
    }
    val name = SnsName.finished(sendRecipient) ?: return
    val pill = sendPill
    val tap = recipient
    val generation = sendGen
    sendConfirmHeld = true
    viewModelScope.launch {
        val parsed = withContext(Dispatchers.IO) { SnsProxy.resolve(name) }
        if (generation != sendGen || sendRecipient.trim() != tap) {
            sendConfirmHeld = false
            return@launch
        }
        when (SnsSchedule.confirm(tap, sendRecipient.trim(), pill, parsed)) {
            SnsSchedule.Confirm.Drop -> sendConfirmHeld = false
            SnsSchedule.Confirm.Fail -> {
                sendPill = null
                sendPillName = null
                sendConfirmHeld = false
            }
            SnsSchedule.Confirm.UpdatePill -> {
                sendPill = parsed
                sendPillName = name
                sendConfirmHeld = false
            }
            SnsSchedule.Confirm.Submit -> {
                sendConfirmHeld = false
                startSend(row, amount, parsed!!, rpc)
            }
        }
    }
}

private fun WalletModel.startSend(row: HoldingRow, amount: BigInteger, recipient: String, rpc: String) {
    val seed = signingSeed ?: return
    val owner = address ?: return
    sendBusy = true
    sendError = null
    viewModelScope.launch {
        val outcome = withContext(Dispatchers.IO) {
            try {
                when (val built = buildSend(rpc, row, amount, recipient)) {
                    is SendBuild.Fail -> built.key
                    is SendBuild.Ok -> when (val sent = submitSend(rpc, built.bytes, seed, owner)) {
                        is SubmitSend.Ok -> null
                        is SubmitSend.Fail -> sent.message
                    }
                }
            } catch (_: Exception) {
                "send.rejected"
            }
        }
        sendBusy = false
        if (outcome == null) {
            clearSendForm()
            popToHome()
            refreshHoldings()
        } else {
            sendError = outcome
        }
    }
}

private sealed class SendBuild {
    data class Ok(val bytes: ByteArray) : SendBuild()
    data class Fail(val key: String) : SendBuild()
}

private sealed class SubmitSend {
    data object Ok : SubmitSend()
    data class Fail(val message: String) : SubmitSend()
}

private fun WalletModel.buildSend(rpc: String, row: HoldingRow, amount: BigInteger, recipient: String): SendBuild {
    val owner = address ?: return SendBuild.Fail("send.rejected")
    val payer = BurnerKeys.base58Decode(owner)
    val dest = BurnerKeys.base58Decode(recipient)
    val parsedFee = settings.defaultPriorityFeeLamports.toBigIntegerOrNull()
    val fee = if (parsedFee == null || parsedFee.signum() < 0) BigInteger.ZERO else parsedFee
    val reserve = BigInteger.valueOf(5000).add(fee)
    val hashText = SolanaJsonRpc.latestBlockhash(rpc) ?: return SendBuild.Fail("send.network")
    val hash = BurnerKeys.base58Decode(hashText)
    val provisional = if (row.id == HoldingIds.NATIVE) {
        val balance = solBalance(rpc, owner) ?: return SendBuild.Fail("send.network")
        if (amount.add(reserve) > balance) return SendBuild.Fail("send.buildFailed")
        SendMessage.native(payer, dest, amount, hash, fee, SignTxMath.CU_LIMIT_MAX)
    } else {
        val program = row.tokenProgram ?: return SendBuild.Fail("send.unsupported")
        val programId = if (program == TokenProgramKind.Token2022) HoldingIds.TOKEN_2022 else HoldingIds.TOKEN_PROGRAM
        val programBytes = BurnerKeys.base58Decode(programId)
        val mint = BurnerKeys.base58Decode(row.id)
        val source = SendMessage.ata(payer, mint, programBytes)
        val sourceInfo = SolanaJsonRpc.accountLookup(rpc, BurnerKeys.base58(source)) ?: return SendBuild.Fail("send.network")
        val sourceData = when (sourceInfo) {
            is SolanaJsonRpc.AccountLookup.Missing -> return SendBuild.Fail("send.buildFailed")
            is SolanaJsonRpc.AccountLookup.Found -> sourceInfo
        }
        if (sourceData.owner != programId) return SendBuild.Fail("send.buildFailed")
        val onChain = tokenAmount(sourceData.data) ?: return SendBuild.Fail("send.buildFailed")
        if (amount > onChain) return SendBuild.Fail("send.buildFailed")
        val destAta = SendMessage.ata(dest, mint, programBytes)
        val destInfo = SolanaJsonRpc.accountLookup(rpc, BurnerKeys.base58(destAta)) ?: return SendBuild.Fail("send.network")
        val missing = destInfo is SolanaJsonRpc.AccountLookup.Missing
        var needed = reserve
        if (missing) {
            val rent = SolanaJsonRpc.rentExempt(rpc, 165) ?: return SendBuild.Fail("send.network")
            needed = needed.add(rent)
        }
        val sol = solBalance(rpc, owner) ?: return SendBuild.Fail("send.network")
        if (sol < needed) return SendBuild.Fail("send.buildFailed")
        SendMessage.token(payer, dest, mint, amount, row.decimals, program == TokenProgramKind.Token2022, missing, hash, fee, SignTxMath.CU_LIMIT_MAX)
    }
    val use = SolanaJsonRpc.simulateUse(rpc, provisional) ?: return SendBuild.Fail("send.rejected")
    val limit = SignTxMath.v1SendLimit(use.units)
    val loaded = SendMessage.roundLoaded(use.loadedAccountsDataSize)
    return SendBuild.Ok(SendMessage.withLimit(provisional, limit, loaded))
}

private fun solBalance(rpc: String, owner: String): BigInteger? {
    val body = HoldingsHttp.rpc(rpc, "getBalance", RpcHoldings.balanceParams(owner)) ?: return null
    return RpcHoldings.lamports(body)
}

private fun tokenAmount(data: ByteArray): BigInteger? {
    if (data.size < 72) return null
    return SignTxCodecAmount(data)
}

private fun SignTxCodecAmount(data: ByteArray): BigInteger =
    com.airwave.wallet.mwa.tx.SignTxCodec.readU64Big(data, 64)

private fun submitSend(rpc: String, tx: ByteArray, seed: ByteArray, owner: String): SubmitSend {
    val pub = BurnerKeys.base58Decode(owner)
    val signed = SignTxV1.sign(tx, seed, pub)
    val sent = SolanaJsonRpc.sendTransaction(rpc, signed)
    val signature = sent.signature ?: return SubmitSend.Fail(sent.errorMessage ?: "send.network")
    val deadline = System.currentTimeMillis() + 60_000
    while (System.currentTimeMillis() < deadline) {
        when (SolanaJsonRpc.landed(rpc, signature)) {
            SolanaJsonRpc.Landed.Confirmed -> return SubmitSend.Ok
            SolanaJsonRpc.Landed.Failed -> return SubmitSend.Fail("send.rejected")
            SolanaJsonRpc.Landed.Pending, SolanaJsonRpc.Landed.Unreachable -> Thread.sleep(2_000)
        }
    }
    return SubmitSend.Fail("send.rejected")
}
