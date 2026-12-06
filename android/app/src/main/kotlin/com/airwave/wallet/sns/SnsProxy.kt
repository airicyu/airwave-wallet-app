package com.airwave.wallet.sns

import com.airwave.wallet.home.TokenSendRules
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Reads one `.sns` name through the SNS SDK Proxy v2.
 * It does not sign, submit, or log the RPC URL.
 */
object SnsProxy {
    private const val HOST = "https://sdk-proxy-v2.sns.id/resolve/"

    fun url(domain: String): String {
        val name = URLEncoder.encode(domain, Charsets.UTF_8.name())
        return "$HOST$name"
    }

    /** The owner address when the envelope is ok and the result is a public key. */
    fun parse(body: String?): String? {
        if (body.isNullOrBlank()) return null
        val status = Regex(""""s"\s*:\s*"([^"]+)"""").find(body)?.groupValues?.get(1) ?: return null
        if (status != "ok") return null
        val result = Regex(""""result"\s*:\s*"([^"]+)"""").find(body)?.groupValues?.get(1) ?: return null
        return if (TokenSendRules.isPubkey(result)) result else null
    }

    fun resolve(domain: String): String? = try {
        val connection = URL(url(domain)).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 20_000
            connection.readTimeout = 20_000
            if (connection.responseCode != 200) {
                null
            } else {
                parse(connection.inputStream.bufferedReader().use(BufferedReader::readText))
            }
        } finally {
            connection.disconnect()
        }
    } catch (_: Exception) {
        null
    }
}
