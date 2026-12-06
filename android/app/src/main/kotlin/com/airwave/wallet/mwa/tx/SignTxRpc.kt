package com.airwave.wallet.mwa.tx

import com.airwave.wallet.solana.SolanaRpc
import org.json.JSONObject
import java.math.BigInteger
import java.util.Base64

/** One simulateTransaction value, or null when the RPC call itself failed. */
data class TxSimulation(
    val err: Any?,
    val logs: List<String> = emptyList(),
    val unitsConsumed: Long?,
    val preBalances: List<BigInteger>?,
    val postBalances: List<BigInteger>?,
    val preTokens: List<SimTokenBalance> = emptyList(),
    val postTokens: List<SimTokenBalance> = emptyList(),
    val loadedWritable: List<String> = emptyList(),
    val loadedReadonly: List<String> = emptyList(),
)

/** One token balance row from simulateTransaction. */
data class SimTokenBalance(
    val mint: String,
    val owner: String,
    val amount: BigInteger,
    val decimals: Int,
)

/**
 * Calls simulateTransaction and isBlockhashValid for a sign-transaction approval.
 * It does not send the transaction.
 */
object SignTxRpc {
    fun simulate(rpcUrl: String, tx: ByteArray): TxSimulation? {
        val params = org.json.JSONArray().put(Base64.getEncoder().encodeToString(tx)).put(
            JSONObject()
                .put("encoding", "base64")
                .put("sigVerify", false)
                .put("replaceRecentBlockhash", false)
                .put("commitment", "confirmed"),
        )
        val value = post(rpcUrl, "simulateTransaction", params)?.optJSONObject("result")?.optJSONObject("value")
            ?: return null
        val err = if (value.isNull("err")) null else value.get("err")
        val units = if (value.isNull("unitsConsumed")) null else value.optLong("unitsConsumed")
        val logs = value.optJSONArray("logs")
        val kept = if (logs == null) emptyList() else List(logs.length()) { logs.optString(it) }
        val loaded = value.optJSONObject("loadedAddresses")
        return TxSimulation(
            err,
            SignTxFail.tail(kept),
            units,
            balances(value, "preBalances"),
            balances(value, "postBalances"),
            tokens(value, "preTokenBalances"),
            tokens(value, "postTokenBalances"),
            strings(loaded, "writable"),
            strings(loaded, "readonly"),
        )
    }

    fun blockhashValid(rpcUrl: String, blockhash: String): Boolean? {
        val params = org.json.JSONArray().put(blockhash).put(JSONObject().put("commitment", "confirmed"))
        val value = post(rpcUrl, "isBlockhashValid", params)?.optJSONObject("result") ?: return null
        if (value.isNull("value")) return null
        return value.optBoolean("value")
    }

    private fun tokens(value: JSONObject, key: String): List<SimTokenBalance> {
        val array = value.optJSONArray(key) ?: return emptyList()
        return List(array.length()) { index ->
            val row = array.optJSONObject(index) ?: return@List null
            val ui = row.optJSONObject("uiTokenAmount") ?: return@List null
            val amount = ui.optString("amount", "")
            if (!amount.matches(Regex("\\d+"))) return@List null
            SimTokenBalance(
                mint = row.optString("mint", ""),
                owner = row.optString("owner", ""),
                amount = BigInteger(amount),
                decimals = ui.optInt("decimals", 0),
            )
        }.filterNotNull().filter { it.mint.isNotEmpty() }
    }

    private fun strings(value: JSONObject?, key: String): List<String> {
        val array = value?.optJSONArray(key) ?: return emptyList()
        return List(array.length()) { array.optString(it) }.filter { it.isNotEmpty() }
    }

    private fun balances(value: JSONObject, key: String): List<BigInteger>? {
        val array = value.optJSONArray(key) ?: return null
        return List(array.length()) { index -> BigInteger.valueOf(array.optLong(index)) }
    }

    private fun post(rpcUrl: String, method: String, params: org.json.JSONArray): JSONObject? {
        val text = SolanaRpc.post(rpcUrl, method, params) ?: return null
        val json = try {
            JSONObject(text)
        } catch (_: Exception) {
            return null
        }
        return if (json.optJSONObject("error") != null) null else json
    }
}
