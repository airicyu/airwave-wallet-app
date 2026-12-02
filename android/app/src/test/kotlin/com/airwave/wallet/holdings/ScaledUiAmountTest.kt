package com.airwave.wallet.holdings

import com.airwave.wallet.home.rowsFromEnhanced
import com.airwave.wallet.mwa.tx.SignTxDelta
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.math.BigInteger

/** Covers Scaled UI config, display, parse, USD, and the activity minus sign. */
class ScaledUiAmountTest {
    private val mintJson = """
        {"extension":"scaledUiAmountConfig","state":{"multiplier":"1.5","newMultiplier":2,"newMultiplierEffectiveTimestamp":100}}
    """.trimIndent()

    @Test
    fun timestampPicksTheLiveMultiplier() {
        val config = ScaledUiAmount.configFromMintJson(mintJson)!!
        assertEquals(BigDecimal("1.5"), ScaledUiAmount.currentMultiplier(config, 99))
        assertEquals(BigDecimal("2"), ScaledUiAmount.currentMultiplier(config, 100))
    }

    @Test
    fun multiplierOfOneIsOmitted() {
        val json = """{"extension":"scaledUiAmountConfig","state":{"multiplier":1,"newMultiplier":1,"newMultiplierEffectiveTimestamp":0}}"""
        val config = ScaledUiAmount.configFromMintJson(json)!!
        assertNull(ScaledUiAmount.currentMultiplier(config, 10))
        assertNull(ScaledUiMints.multiplierFromAccountJson("{}", 10))
    }

    @Test
    fun displayTruncatesTowardZeroAndParseFloors() {
        val two = BigDecimal("2")
        assertEquals("0.000001", ScaledUiAmount.formatMagnitude(BigInteger.ONE, 6, BigDecimal("1.9")))
        assertEquals("1", ScaledUiAmount.formatMagnitude(BigInteger.ONE, 0, BigDecimal("1.9")))
        assertEquals(BigInteger("750000"), ScaledUiAmount.parse("1.5", 6, two))
        assertNull(ScaledUiAmount.parse("0", 6, two))
        assertNull(ScaledUiAmount.parse("0.0000001", 6, BigDecimal("10000000")))
    }

    @Test
    fun usdUsesTheScaledQuotient() {
        val multiplier = BigDecimal("2")
        val label = BaseUnits.usdLabel("3", BigInteger("1000000"), 6, multiplier)
        assertEquals("$6.00", label)
        assertEquals(BigInteger("600"), BaseUnits.usdSort("3", BigInteger("1000000"), 6, multiplier))
    }

    @Test
    fun activityKeepsTheMinusOutsideTheScaledMagnitude() {
        val owner = "Owner111111111111111111111111111111111111111"
        val mint = "Mint1111111111111111111111111111111111111111"
        val body = """[{"signature":"Sig111111111111111111111111111111111111111111111111111111111111","type":"TRANSFER","timestamp":1700000000,"tokenTransfers":[{"fromUserAccount":"$owner","toUserAccount":"Dest111111111111111111111111111111111111111","mint":"$mint","rawTokenAmount":{"tokenAmount":"1000000","decimals":6}}]}]"""
        val row = rowsFromEnhanced(body, owner, false, mapOf(mint to BigDecimal("2")))!!.rows[0]
        assertTrue(row.detail.startsWith("−2 "))
        assertTrue(!row.detail.contains("−-"))
    }

    @Test
    fun signDeltaKeepsTheMinusOutsideTheLabel() {
        val row = SignTxDelta("USDC", "mint", "1000000", 6, "USDC", positive = false, amountLabel = "2")
        val shown = (if (row.positive) "+" else "−") + row.amountLabel + " " + row.symbol
        assertEquals("−2 USDC", shown)
    }
}
