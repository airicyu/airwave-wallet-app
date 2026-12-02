package com.airwave.wallet.holdings

import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode

/**
 * Converts Token-2022 Scaled UI Amounts between raw units and a display label.
 * It does not call RPC or draw a row.
 */
object ScaledUiAmount {
    /** One mint's scaledUiAmountConfig, before the clock picks the live multiplier. */
    data class Config(
        val multiplier: BigDecimal,
        val newMultiplier: BigDecimal,
        val newMultiplierEffectiveTimestamp: Long,
    )

    fun configFromMintJson(raw: String): Config? {
        val at = raw.indexOf("\"scaledUiAmountConfig\"")
        if (at < 0) return null
        val stateKey = raw.indexOf("\"state\"", at)
        if (stateKey < 0) return null
        val open = raw.indexOf('{', stateKey)
        if (open < 0) return null
        val close = matchObject(raw, open) ?: return null
        val state = raw.substring(open, close + 1)
        val multiplier = positiveDecimal(JsonNumbers.numberToken(state, "multiplier")) ?: return null
        val next = positiveDecimal(JsonNumbers.numberToken(state, "newMultiplier")) ?: return null
        val timestamp = wholeSeconds(JsonNumbers.numberToken(state, "newMultiplierEffectiveTimestamp")) ?: return null
        return Config(multiplier, next, timestamp)
    }

    fun currentMultiplier(config: Config, unixSec: Long): BigDecimal? {
        val picked = if (unixSec >= config.newMultiplierEffectiveTimestamp) config.newMultiplier else config.multiplier
        if (picked.signum() <= 0) return null
        if (picked.compareTo(BigDecimal.ONE) == 0) return null
        return picked
    }

    /** Unsigned scaled label. A negative raw keeps one leading minus only when the caller did not add a sign. */
    fun formatMagnitude(raw: BigInteger, decimals: Int, multiplier: BigDecimal): String {
        if (decimals < 0) return "0"
        if (raw.signum() == 0) return "0"
        val negative = raw.signum() < 0
        val product = BigDecimal(raw.abs()).multiply(multiplier).setScale(0, RoundingMode.DOWN)
        val body = if (decimals == 0) {
            product.toPlainString()
        } else {
            val quotient = product.divide(BigDecimal.TEN.pow(decimals), decimals, RoundingMode.DOWN)
            quotient.stripTrailingZeros().toPlainString()
        }
        if (body == "0") return "0"
        return if (negative) "-$body" else body
    }

    fun label(raw: BigInteger, decimals: Int, multiplier: BigDecimal?): String {
        if (multiplier == null) return BaseUnits.formatBaseUnits(raw, decimals)
        return formatMagnitude(raw, decimals, multiplier)
    }

    fun parse(amountUi: String, decimals: Int, multiplier: BigDecimal): BigInteger? {
        val trimmed = amountUi.trim()
        if (!trimmed.matches(Regex("\\d+(\\.\\d+)?"))) return null
        if (decimals < 0 || multiplier.signum() <= 0) return null
        val frac = trimmed.substringAfter('.', "")
        if (trimmed.contains('.') && frac.length > decimals) return null
        return try {
            val ui = BigDecimal(trimmed)
            if (ui.signum() <= 0) return null
            val raw = ui.multiply(BigDecimal.TEN.pow(decimals)).divide(multiplier, 0, RoundingMode.DOWN)
            val asInt = raw.toBigInteger()
            if (asInt.signum() <= 0) null else asInt
        } catch (_: Exception) {
            null
        }
    }

    fun quotient(raw: BigInteger, decimals: Int, multiplier: BigDecimal): BigDecimal {
        if (decimals < 0 || raw.signum() == 0) return BigDecimal.ZERO
        val product = BigDecimal(raw.abs()).multiply(multiplier).setScale(0, RoundingMode.DOWN)
        if (decimals == 0) return product
        return product.divide(BigDecimal.TEN.pow(decimals), decimals, RoundingMode.DOWN)
    }

    private fun positiveDecimal(token: String?): BigDecimal? {
        if (token == null || !token.matches(Regex("\\d+(\\.\\d+)?"))) return null
        val value = BigDecimal(token)
        return if (value.signum() > 0) value else null
    }

    private fun wholeSeconds(token: String?): Long? {
        if (token == null || !token.matches(Regex("\\d+(\\.\\d+)?"))) return null
        return BigDecimal(token).setScale(0, RoundingMode.DOWN).toLong()
    }

    private fun matchObject(raw: String, open: Int): Int? {
        var depth = 0
        var inString = false
        var escaped = false
        for (index in open until raw.length) {
            val char = raw[index]
            if (inString) {
                if (escaped) escaped = false
                else if (char == '\\') escaped = true
                else if (char == '"') inString = false
                continue
            }
            when (char) {
                '"' -> inString = true
                '{' -> depth++
                '}' -> {
                    depth--
                    if (depth == 0) return index
                }
            }
        }
        return null
    }
}
