package com.airwave.wallet.home

import com.airwave.wallet.holdings.BaseUnits
import com.airwave.wallet.holdings.HoldingIds
import com.airwave.wallet.vault.BurnerKeys
import java.math.BigInteger

/**
 * Parses send amounts and decides when Confirm is enabled.
 * It does not build a transaction or read the vault.
 */
object TokenSendRules {
    private val amountPattern = Regex("""^\d+(\.\d+)?$""")

    fun parseAmount(text: String, decimals: Int): BigInteger? {
        val trimmed = text.trim()
        if (!amountPattern.matches(trimmed)) return null
        if (decimals < 0) return null
        val parts = trimmed.split(".")
        val frac = if (parts.size == 2) parts[1] else ""
        if (frac.length > decimals) return null
        val digits = parts[0] + frac.padEnd(decimals, '0')
        val raw = BigInteger(digits.trimStart('0').ifEmpty { "0" })
        return if (raw.signum() > 0) raw else null
    }

    fun halfLabel(raw: BigInteger, decimals: Int): String? {
        val half = BaseUnits.halfTowardZero(raw)
        if (half.signum() <= 0) return null
        return BaseUnits.formatBaseUnits(half, decimals)
    }

    fun maxLabel(raw: BigInteger, decimals: Int, native: Boolean, priorityFee: BigInteger): String? {
        val spend = if (native) raw.subtract(BigInteger.valueOf(5000)).subtract(priorityFee) else raw
        if (spend.signum() <= 0) return null
        return BaseUnits.formatBaseUnits(spend, decimals)
    }

    fun isPubkey(text: String): Boolean = try {
        BurnerKeys.base58Decode(text.trim()).size == 32
    } catch (_: IllegalArgumentException) {
        false
    }

    fun confirmEnabled(amount: String, recipient: String, decimals: Int): Boolean =
        parseAmount(amount, decimals) != null && isPubkey(recipient)

    fun isNative(id: String): Boolean = id == HoldingIds.NATIVE
}
