package com.airwave.wallet.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigInteger

class TokenSendRulesTest {
    @Test
    fun parseRejectsZeroAndExtraFraction() {
        assertNull(TokenSendRules.parseAmount("0", 9))
        assertNull(TokenSendRules.parseAmount("1.1234567890", 9))
        assertEquals(BigInteger.ONE, TokenSendRules.parseAmount("0.000000001", 9))
    }

    @Test
    fun halfAndMaxUseIntegerUnits() {
        val raw = BigInteger("1000000000")
        assertEquals("0.5", TokenSendRules.halfLabel(raw, 9))
        assertEquals("0.99999", TokenSendRules.maxLabel(raw, 9, native = true, BigInteger.valueOf(5000)))
        assertNull(TokenSendRules.maxLabel(BigInteger.valueOf(5000), 9, native = true, BigInteger.valueOf(5000)))
        assertEquals("2", TokenSendRules.maxLabel(BigInteger.valueOf(2), 0, native = false, BigInteger.ZERO))
    }

    @Test
    fun confirmNeedsAmountAndPubkey() {
        val key = "11111111111111111111111111111111"
        assertFalse(TokenSendRules.confirmEnabled("", key, 9))
        assertFalse(TokenSendRules.confirmEnabled("1", "not-a-key", 9))
        assertTrue(TokenSendRules.isPubkey(key))
    }
}
