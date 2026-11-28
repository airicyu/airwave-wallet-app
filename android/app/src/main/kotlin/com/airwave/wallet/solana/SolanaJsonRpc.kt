package com.airwave.wallet.solana

import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.util.Base64
import java.io.OutputStreamWriter
import java.math.BigInteger
import java.net.HttpURLConnection
import java.net.URL

/**
 * Sends a signed transaction and estimates fees over JSON-RPC for sign-and-send.
 * It does not parse instruction names or hold keys.
 */
object SolanaJsonRpc {
    /** The `sendTransaction` outcome. [errorMessage] is the JSON-RPC `error.message` when one exists. */
    data class SendResult(val signature: String?, val errorMessage: String?)

    fun sendTransaction(rpcUrl: String, signedTx: ByteArray, minContextSlot: Int? = null): SendResult {
        val encoded = LegacyTransaction.base64Wire(signedTx)
        val config = JSONObject()
            .put("encoding", "base64")
            .put("skipPreflight", false)
        if (minContextSlot != null) config.put("minContextSlot", minContextSlot)
        val params = JSONArray().put(encoded).put(config)
        val json = post(rpcUrl, "sendTransaction", params) ?: return SendResult(null, null)
        val err = json.optJSONObject("error")
        if (err != null) {
            val message = err.optString("message", "")
            return SendResult(null, message.takeIf { it.isNotEmpty() })
        }
        if (json.isNull("result")) return SendResult(null, null)
        val sig = json.optString("result", "")
        return SendResult(sig.takeIf { it.isNotEmpty() && it != "null" }, null)
    }

    fun estimateFeeLamports(rpcUrl: String, payload: ByteArray): BigInteger? {
        val message = LegacyTransaction.messageBase64(payload) ?: return null
        val params = JSONArray().put(message).put(
            JSONObject().put("encoding", "base64"),
        )
        val result = post(rpcUrl, "getFeeForMessage", params)?.optJSONObject("result")
            ?: return null
        if (result.isNull("value")) return null
        val fee = result.optLong("value", -1L)
        return if (fee >= 0) BigInteger.valueOf(fee) else null
    }

    fun balance(rpcUrl: String, address: String): BigInteger? {
        val value = post(rpcUrl, "getBalance", JSONArray().put(address).put(JSONObject().put("commitment", "confirmed")))
            ?.optJSONObject("result")?.optLong("value", -1L) ?: return null
        return if (value >= 0) BigInteger.valueOf(value) else null
    }

    fun latestBlockhash(rpcUrl: String): String? {
        val value = post(rpcUrl, "getLatestBlockhash", JSONArray().put(JSONObject().put("commitment", "confirmed")))
            ?.optJSONObject("result")?.optJSONObject("value") ?: return null
        val hash = value.optString("blockhash", "")
        return hash.takeIf { it.isNotEmpty() }
    }

    sealed class AccountLookup {
        data object Missing : AccountLookup()
        data class Found(val owner: String, val data: ByteArray) : AccountLookup()
    }

    /** Null when the RPC call itself fails. [AccountLookup.Missing] when the account is absent. */
    fun accountLookup(rpcUrl: String, address: String): AccountLookup? {
        val json = post(
            rpcUrl,
            "getAccountInfo",
            JSONArray().put(address).put(JSONObject().put("encoding", "base64").put("commitment", "confirmed")),
        ) ?: return null
        if (json.has("error") || json.isNull("result")) return null
        val result = json.optJSONObject("result") ?: return null
        if (result.isNull("value")) return AccountLookup.Missing
        val row = result.optJSONObject("value") ?: return null
        val owner = row.optString("owner", "")
        val encoded = row.optJSONArray("data")?.optString(0, "") ?: return null
        if (owner.isEmpty() || encoded.isEmpty()) return null
        return AccountLookup.Found(owner, Base64.getDecoder().decode(encoded))
    }

    fun rentExempt(rpcUrl: String, bytes: Int): BigInteger? {
        val result = post(rpcUrl, "getMinimumBalanceForRentExemption", JSONArray().put(bytes)) ?: return null
        if (result.has("error") || result.isNull("result")) return null
        return BigInteger.valueOf(result.optLong("result", -1L)).takeIf { it.signum() >= 0 }
    }

    data class SimUse(val units: Long, val loadedAccountsDataSize: Long)

    fun simulateUse(rpcUrl: String, tx: ByteArray): SimUse? {
        val params = JSONArray().put(LegacyTransaction.base64Wire(tx)).put(
            JSONObject().put("encoding", "base64").put("sigVerify", false).put("replaceRecentBlockhash", false).put("commitment", "confirmed"),
        )
        val value = post(rpcUrl, "simulateTransaction", params)?.optJSONObject("result")?.optJSONObject("value") ?: return null
        if (!value.isNull("err")) return null
        val units = value.optLong("unitsConsumed", -1L)
        if (units < 0) return null
        val loaded = value.optLong("loadedAccountsDataSize", 0L).coerceAtLeast(0L)
        return SimUse(units, loaded)
    }

    enum class Landed { Pending, Confirmed, Failed, Unreachable }

    fun landed(rpcUrl: String, signature: String): Landed {
        val value = post(
            rpcUrl,
            "getSignatureStatuses",
            JSONArray().put(JSONArray().put(signature)).put(JSONObject().put("searchTransactionHistory", false)),
        )?.optJSONObject("result")?.optJSONArray("value") ?: return Landed.Unreachable
        val row = value.optJSONObject(0) ?: return Landed.Pending
        if (!row.isNull("err")) return Landed.Failed
        val status = row.optString("confirmationStatus", "")
        return if (status == "confirmed" || status == "finalized") Landed.Confirmed else Landed.Pending
    }

    private fun post(rpcUrl: String, method: String, params: JSONArray): JSONObject? {
        val body = JSONObject()
            .put("jsonrpc", "2.0")
            .put("id", 1)
            .put("method", method)
            .put("params", params)
        val connection = URL(rpcUrl).openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 15_000
            connection.readTimeout = 15_000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json")
            OutputStreamWriter(connection.outputStream).use { it.write(body.toString()) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val text = stream.bufferedReader().use(BufferedReader::readText)
            JSONObject(text)
        } catch (_: Exception) {
            null
        } finally {
            connection.disconnect()
        }
    }
}
