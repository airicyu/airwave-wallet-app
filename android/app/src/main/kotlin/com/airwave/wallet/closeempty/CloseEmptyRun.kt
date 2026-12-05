package com.airwave.wallet.closeempty

import com.airwave.wallet.holdings.JsonNumbers
import com.airwave.wallet.mwa.tx.SignTxMath
import com.airwave.wallet.mwa.tx.SignTxV1
import com.airwave.wallet.solana.SendMessage
import com.airwave.wallet.solana.SolanaJsonRpc
import com.airwave.wallet.solana.SolanaRpc
import com.airwave.wallet.vault.BurnerKeys
import org.json.JSONArray
import org.json.JSONObject
import java.math.BigInteger

/**
 * Builds, checks, signs, and classifies one close-empty wave.
 * Unsigned bytes are arguments. This object does not store them.
 */
object CloseEmptyRun {
    fun priorityFee(text: String): BigInteger {
        val parsed = text.toBigIntegerOrNull()
        return if (parsed == null || parsed.signum() < 0) BigInteger.ZERO else parsed
    }

    fun plan(rpc: String, rows: List<ClosableAccount>, fee: BigInteger, snapshot: String): ClosePlan? {
        val hash = blockhash(rpc) ?: return null
        val groups = CloseEmptyPack.groups(rows, fee)
        val txs = mutableListOf<CloseTx>()
        var simulated = true
        for (group in groups) {
            val owner = BurnerKeys.base58Decode(group.first().owner)
            val accounts = group.map { BurnerKeys.base58Decode(it.tokenAccount) }
            val token2022 = group.first().program == com.airwave.wallet.holdings.TokenProgramKind.Token2022
            val provisional = SendMessage.closes(owner, accounts, token2022, hash.hash, fee, SignTxMath.CU_LIMIT_MAX)
            val use = SolanaJsonRpc.simulateUse(rpc, provisional)
            val bytes = if (use == null) {
                simulated = false
                provisional
            } else {
                SendMessage.withLimit(provisional, SignTxMath.v1SendLimit(use.units), SendMessage.roundLoaded(use.loadedAccountsDataSize))
            }
            txs += CloseTx(group.first().owner, group, bytes, hash.height)
        }
        val (signature, priority) = CloseEmptyPack.fees(txs.size, fee)
        return ClosePlan(txs, signature, priority, snapshot, simulated)
    }

    fun fresh(rpc: String, plan: ClosePlan, feeText: String): Boolean {
        if (feeText != plan.prioritySnapshot) return false
        return plan.txs.all { tx -> tx.accounts.all { stillEmpty(rpc, it) } }
    }

    fun signAll(plan: ClosePlan, seedFor: (String) -> ByteArray?): List<ByteArray>? {
        val signed = mutableListOf<ByteArray>()
        for (tx in plan.txs) {
            val seed = seedFor(tx.owner) ?: return null
            val pub = BurnerKeys.base58Decode(tx.owner)
            signed += SignTxV1.sign(tx.bytes, seed, pub)
            seed.fill(0)
        }
        return signed
    }

    fun submitOne(rpc: String, signed: ByteArray, height: Long): Outcome {
        val sent = SolanaJsonRpc.sendTransaction(rpc, signed)
        val signature = sent.signature ?: return Outcome.Expired
        val deadline = System.currentTimeMillis() + 60_000
        while (System.currentTimeMillis() < deadline) {
            val heightNow = blockHeight(rpc)
            if (heightNow != null && heightNow > height) return Outcome.Expired
            when (SolanaJsonRpc.landed(rpc, signature)) {
                SolanaJsonRpc.Landed.Confirmed -> return Outcome.Confirmed
                SolanaJsonRpc.Landed.Failed -> return Outcome.Failed
                SolanaJsonRpc.Landed.Pending, SolanaJsonRpc.Landed.Unreachable -> Thread.sleep(2_000)
            }
        }
        return Outcome.Expired
    }

    private fun stillEmpty(rpc: String, row: ClosableAccount): Boolean {
        val params = JSONArray().put(row.tokenAccount).put(
            JSONObject().put("encoding", "jsonParsed").put("commitment", "confirmed"),
        )
        val text = SolanaRpc.post(rpc, "getAccountInfo", params) ?: return false
        val value = JSONObject(text).optJSONObject("result")?.optJSONObject("value") ?: return false
        val info = value.optJSONObject("data")?.optJSONObject("parsed")?.optJSONObject("info") ?: return false
        val amount = JsonNumbers.numberToken(info.toString(), "amount") ?: return false
        if (amount != "0" || info.optString("owner") != row.owner || info.optString("state") == "frozen") return false
        val closeAuthority = info.optString("closeAuthority")
        if (closeAuthority.isNotEmpty() && closeAuthority != row.owner) return false
        return info.optJSONArray("extensions")?.length() ?: 0 == 0
    }

    private fun blockhash(rpc: String): HashHeight? {
        val text = SolanaRpc.post(rpc, "getLatestBlockhash", JSONArray().put(JSONObject().put("commitment", "confirmed"))) ?: return null
        val value = JSONObject(text).optJSONObject("result")?.optJSONObject("value") ?: return null
        val hash = value.optString("blockhash")
        val height = JsonNumbers.numberToken(value.toString(), "lastValidBlockHeight") ?: return null
        if (hash.isEmpty() || !height.matches(Regex("\\d+"))) return null
        return HashHeight(BurnerKeys.base58Decode(hash), height.toLong())
    }

    private fun blockHeight(rpc: String): Long? {
        val text = SolanaRpc.post(rpc, "getBlockHeight", JSONArray().put(JSONObject().put("commitment", "confirmed"))) ?: return null
        val token = JsonNumbers.numberToken(text, "result") ?: return null
        return token.toLongOrNull()
    }

    private data class HashHeight(val hash: ByteArray, val height: Long)

    enum class Outcome { Confirmed, Failed, Expired }
}
