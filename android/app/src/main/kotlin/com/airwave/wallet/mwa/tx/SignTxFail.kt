package com.airwave.wallet.mwa.tx

import org.json.JSONArray
import org.json.JSONObject

/**
 * Builds the short card line and the frozen sheet text for one on-chain simulation failure.
 * It does not call RPC and it does not keep the text after the sheet closes.
 */
object SignTxFail {
    fun tail(logs: List<String>): List<String> = if (logs.size <= 20) logs else logs.takeLast(20)

    /** Compact JSON for the card, or null when [err] is absent. */
    fun compact(err: Any?): String? = when (err) {
        null, JSONObject.NULL -> null
        is String -> quote(err)
        is JSONObject -> err.toString()
        is JSONArray -> err.toString()
        else -> err.toString()
    }

    /** Two-space JSON for the sheet. A string is wrapped in quotes. */
    fun pretty(err: Any?): String = when (err) {
        null, JSONObject.NULL -> ""
        is String -> quote(err)
        is JSONObject -> err.toString(2)
        is JSONArray -> err.toString(2)
        else -> err.toString()
    }

    /** Last `Error:` slice in [logs], otherwise [errCompact], each truncated as 0.21.0 decided. */
    fun shortReason(logs: List<String>, errCompact: String?): String? {
        val kept = tail(logs)
        for (index in kept.indices.reversed()) {
            val line = kept[index]
            val at = line.indexOf("Error:")
            if (at >= 0) return clip(line.substring(at).trim(), 120)
        }
        if (errCompact.isNullOrEmpty() || errCompact == "{}") return null
        return clip(errCompact, 80)
    }

    /** Pretty err, a blank line, then the log tail. Empty parts are dropped. */
    fun snapshot(errPretty: String, logs: List<String>): String {
        val body = tail(logs).joinToString("\n")
        return listOf(errPretty, body).filter { it.isNotEmpty() }.joinToString("\n\n")
    }

    private fun clip(text: String, max: Int): String {
        val limit = if (max == 120) 117 else 77
        return if (text.length > max) text.take(limit) + "…" else text
    }

    private fun quote(value: String): String = buildString {
        append('"')
        for (ch in value) {
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                else -> append(ch)
            }
        }
        append('"')
    }
}
