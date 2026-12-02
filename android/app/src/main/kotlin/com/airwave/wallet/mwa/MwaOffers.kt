package com.airwave.wallet.mwa
import com.airwave.wallet.session.WalletModel
import com.airwave.wallet.session.ApprovalResult
import com.airwave.wallet.session.WalletOperationKind
import com.airwave.wallet.session.WalletOperationRequest

import com.airwave.wallet.account.activeAccount
import com.airwave.wallet.vault.BurnerKeys
import com.solana.mobilewalletadapter.common.signin.SignInWithSolana
import com.solana.mobilewalletadapter.walletlib.scenario.AuthorizeRequest
import com.solana.mobilewalletadapter.walletlib.scenario.AuthorizedAccount
import com.solana.mobilewalletadapter.walletlib.scenario.ReauthorizeRequest
import com.solana.mobilewalletadapter.walletlib.scenario.SignInResult
import com.airwave.wallet.mwa.tx.SignTxBytes
import com.airwave.wallet.mwa.tx.SignTxWire
import com.airwave.wallet.solana.SolanaJsonRpc
import com.airwave.wallet.mwa.tx.SignAndSendGate
import com.solana.mobilewalletadapter.walletlib.scenario.SignAndSendTransactionsRequest
import com.solana.mobilewalletadapter.walletlib.scenario.SignMessagesRequest
import com.solana.mobilewalletadapter.walletlib.scenario.SignTransactionsRequest
import org.bouncycastle.crypto.params.Ed25519PrivateKeyParameters

/**
 * Builds one `WalletOperationRequest` from a walletlib method.
 * It does not own the Scenario or the screen step. The session applies the result.
 */
object MwaOffers {
    fun authorize(request: AuthorizeRequest, model: WalletModel): WalletOperationRequest? {
        val label = model.activeAccount()?.label.orEmpty()
        val statement = signInStatement(request.signInPayload, model.address)
        if (request.signInPayload != null && statement == null) {
            request.completeWithDecline()
            return null
        }
        val accountKey = model.address?.let { addressKey(it) }
        return WalletOperationRequest(
            kind = WalletOperationKind.Authorize,
            identityName = request.identityName.orEmpty(),
            identityUri = request.identityUri?.toString().orEmpty(),
            chain = request.chain.orEmpty(),
            accountLabel = label,
            accountShort = BurnerKeys.short(model.address.orEmpty()),
            messageUtf8 = statement,
            approve = { secret ->
                val key = publicKey(secret)
                if (statement == null) {
                    ApprovalResult.Bytes(key)
                } else if (accountKey == null || !key.contentEquals(accountKey)) {
                    ApprovalResult.Failed
                } else {
                    ApprovalResult.Bytes(BurnerKeys.sign(secret, statement.toByteArray(Charsets.UTF_8)))
                }
            },
            finish = { result ->
                when (result) {
                    is ApprovalResult.Bytes -> {
                        val key = if (statement == null) result.value else accountKey
                        if (key == null) {
                            request.completeWithDecline()
                        } else {
                            val signIn = statement?.let {
                                SignInResult(key, it.toByteArray(Charsets.UTF_8), result.value, "ed25519")
                            }
                            request.completeWithAuthorize(
                                arrayOf(
                                    AuthorizedAccount(
                                        key,
                                        BurnerKeys.base58(key),
                                        "base58",
                                        label,
                                        null,
                                        null,
                                        null,
                                    ),
                                ),
                                null,
                                "web".toByteArray(),
                                signIn,
                            )
                        }
                    }
                    else -> request.completeWithDecline()
                }
            },
        )
    }

    /** The SIWS sentence for this account, or null when the payload cannot be composed. */
    fun signInStatement(payload: SignInWithSolana.Payload?, address: String?): String? {
        if (payload == null) return null
        val key = address?.let { addressKey(it) } ?: return null
        return try {
            payload.prepareMessage(key)
        } catch (_: RuntimeException) {
            null
        }
    }

    private fun addressKey(address: String): ByteArray? =
        try {
            val key = BurnerKeys.base58Decode(address)
            if (key.size == 32) key else null
        } catch (_: IllegalArgumentException) {
            null
        }

    fun reauthorize(request: ReauthorizeRequest): WalletOperationRequest =
        WalletOperationRequest(
            kind = WalletOperationKind.Reauthorize,
            identityName = request.identityName.orEmpty(),
            identityUri = request.identityUri?.toString().orEmpty(),
            finish = { result ->
                try {
                    if (result is ApprovalResult.Rejected || result is ApprovalResult.Failed) {
                        request.completeWithDecline()
                    } else {
                        request.completeWithReauthorize()
                    }
                } catch (_: RuntimeException) {
                    // The association is already gone.
                }
            },
            approve = { ApprovalResult.Bytes(byteArrayOf()) },
        )

    /** Null when the payload must be declined before offer. The protocol request is already completed. */
    fun signMessage(request: SignMessagesRequest, model: WalletModel): WalletOperationRequest? {
        val payloads = request.payloads
        if (MwaPayloads.declineBeforeOffer(payloads)) {
            request.completeWithDecline()
            return null
        }
        val bytes = payloads!![0]
        val shown = MwaPayloads.signMessageDisplay(bytes)
        val account = model.activeAccount()
        return WalletOperationRequest(
            kind = WalletOperationKind.SignMessage,
            identityName = request.identityName.orEmpty(),
            identityUri = request.identityUri?.toString().orEmpty(),
            chain = request.chain.orEmpty(),
            accountLabel = account?.label.orEmpty(),
            accountShort = BurnerKeys.short(model.address.orEmpty()),
            messageUtf8 = shown.utf8,
            messageHex = shown.hex,
            approve = { secret -> ApprovalResult.Bytes(BurnerKeys.sign(secret, bytes)) },
            finish = { result ->
                when (result) {
                    is ApprovalResult.Bytes -> request.completeWithSignedPayloads(arrayOf(result.value))
                    else -> request.completeWithDecline()
                }
            },
        )
    }

    /** Null when the payload must be declined before offer. The protocol request is already completed. */
    fun signTransaction(
        request: SignTransactionsRequest,
        model: WalletModel,
        bytes: SignTxBytes,
    ): WalletOperationRequest? {
        val payloads = request.payloads
        if (MwaPayloads.declineBeforeOffer(payloads)) {
            request.completeWithDecline()
            return null
        }
        val original = payloads[0]
        if (SignTxWire.inspect(original) == null) {
            request.completeWithDecline()
            return null
        }
        bytes.original = original
        bytes.working = original
        bytes.sealed = null
        val account = model.activeAccount()
        return WalletOperationRequest(
            kind = WalletOperationKind.SignTransaction,
            identityName = request.identityName.orEmpty(),
            identityUri = request.identityUri?.toString().orEmpty(),
            chain = request.chain.orEmpty(),
            accountLabel = account?.label.orEmpty(),
            accountShort = BurnerKeys.short(model.address.orEmpty()),
            approve = { secret ->
                val signed = SignTxWire.partialSign(bytes.working, secret)
                if (signed == null) ApprovalResult.Failed else ApprovalResult.Bytes(signed)
            },
            finish = { result ->
                when (result) {
                    is ApprovalResult.Bytes -> request.completeWithSignedPayloads(arrayOf(result.value))
                    else -> request.completeWithDecline()
                }
            },
        )
    }

    /** Null when the payload or chain must be declined before offer. The protocol request is already completed. */
    fun signAndSend(
        request: SignAndSendTransactionsRequest,
        model: WalletModel,
        bytes: SignTxBytes,
    ): WalletOperationRequest? {
        val payloads = request.payloads
        if (SignAndSendGate.declinePayload(payloads) || SignTxWire.inspect(payloads[0]) == null) {
            request.completeWithDecline()
            return null
        }
        val gate = SignAndSendGate.offer(request.chain, model.settings)
        if (gate !is SignAndSendGate.Offer.Open) {
            request.completeWithDecline()
            return null
        }
        val original = payloads[0]
        bytes.original = original
        bytes.working = original
        bytes.sealed = null
        val minContextSlot = request.minContextSlot
        val account = model.activeAccount()
        return WalletOperationRequest(
            kind = WalletOperationKind.SignAndSend,
            identityName = request.identityName.orEmpty(),
            identityUri = request.identityUri?.toString().orEmpty(),
            chain = request.chain.orEmpty(),
            accountLabel = account?.label.orEmpty(),
            accountShort = BurnerKeys.short(model.address.orEmpty()),
            approve = { secret -> submit(bytes, secret, gate.rpcUrl, minContextSlot) },
            finish = { result ->
                when (result) {
                    is ApprovalResult.Signatures -> request.completeWithSignatures(result.value)
                    is ApprovalResult.SendFailed -> Unit
                    else -> request.completeWithDecline()
                }
            },
        )
    }

    private fun submit(bytes: SignTxBytes, secret: ByteArray, rpcUrl: String, minContextSlot: Int?): ApprovalResult {
        val signed = bytes.sealed ?: SignTxWire.partialSign(bytes.working, secret) ?: return ApprovalResult.Failed
        bytes.sealed = signed
        val pub = publicKey(secret)
        val slot = SignTxWire.signerSlot(signed, pub) ?: return ApprovalResult.SendFailed(null)
        val sent = SolanaJsonRpc.sendTransaction(rpcUrl, signed, minContextSlot)
        if (sent.signature != null && SignAndSendGate.signatureMatches(sent.signature, slot)) {
            return ApprovalResult.Signatures(arrayOf(slot))
        }
        return ApprovalResult.SendFailed(sent.errorMessage)
    }

    fun addressesAllow(request: SignMessagesRequest, activeAddress: String?): Boolean {
        val active = activeAddress?.let { BurnerKeys.base58Decode(it) }
        val listed = request.addresses
        if (listed != null && listed.isNotEmpty() &&
            (active == null || !MwaPayloads.addressesAllow(listed, active))
        ) {
            request.completeWithAuthorizationNotValid()
            return false
        }
        return true
    }

    private fun publicKey(seed: ByteArray): ByteArray =
        Ed25519PrivateKeyParameters(seed, 0).generatePublicKey().encoded
}
