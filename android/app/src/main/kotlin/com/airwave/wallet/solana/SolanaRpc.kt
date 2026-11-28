package com.airwave.wallet.solana

import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 * Posts one Solana JSON-RPC request and returns the response body.
 * Callers parse that text. This object does not name methods or read balances.
 */
object SolanaRpc {
    fun post(rpcUrl: String, method: String, params: JSONArray): String? {
        if (rpcUrl.isBlank()) return null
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
            val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
            stream?.bufferedReader()?.use(BufferedReader::readText)
        } catch (_: Exception) {
            null
        } finally {
            connection.disconnect()
        }
    }
}
