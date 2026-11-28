package com.airwave.wallet.holdings

import com.airwave.wallet.solana.SolanaRpc
import org.json.JSONArray
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.URL

/**
 * Performs HTTP GET and Solana JSON-RPC POST for holdings fetches.
 * It does not parse token rows or keep a snapshot.
 */
object HoldingsHttp {
    fun get(url: String, headers: Map<String, String> = emptyMap()): String? = try {
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            headers.forEach { (name, value) -> connection.setRequestProperty(name, value) }
            val code = connection.responseCode
            if (code !in 200..299) null else connection.inputStream.bufferedReader().use(BufferedReader::readText)
        } finally {
            connection.disconnect()
        }
    } catch (_: Exception) {
        null
    }

    fun rpc(url: String, method: String, params: JSONArray): String? = SolanaRpc.post(url, method, params)
}
