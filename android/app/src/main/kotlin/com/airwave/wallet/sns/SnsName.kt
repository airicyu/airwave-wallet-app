package com.airwave.wallet.sns

/**
 * Recognizes one finished `.sns` name.
 * It does not call the network.
 */
object SnsName {
    private val pattern = Regex("^[a-z0-9-]{1,32}\\.sns$")

    /** Trim, lowercase, then accept only the finished-name pattern. */
    fun finished(raw: String): String? {
        val name = raw.trim().lowercase()
        return if (pattern.matches(name)) name else null
    }
}
