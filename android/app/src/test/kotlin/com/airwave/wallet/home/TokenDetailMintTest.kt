package com.airwave.wallet.home

import com.airwave.wallet.holdings.HoldingIds
import com.airwave.wallet.holdings.HoldingRow
import com.airwave.wallet.vault.AccountKind
import com.airwave.wallet.vault.AccountRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigInteger

/**
 * Checks the mint-row value for native SOL and for a token mint.
 * These tests do not call the network.
 */
class TokenDetailMintTest {
    @Test
    fun nativeUsesTheNativeKey() {
        val row = HoldingRow(
            id = HoldingIds.NATIVE,
            name = "Solana",
            symbol = "SOL",
            raw = BigInteger("120831150"),
            decimals = 9,
            tokenProgram = null,
        )
        assertEquals("tokenDetail.native", tokenDetailMintValue(row))
        assertEquals(BigInteger("120831150"), row.raw)
    }

    @Test
    fun tokenUsesItsId() {
        val mint = "MintPubkey1111111111111111111111111111111111"
        val row = HoldingRow(
            id = mint,
            name = "Token",
            symbol = "TKN",
            raw = BigInteger("42"),
            decimals = 6,
            tokenProgram = null,
        )
        assertEquals(mint.take(4) + "…" + mint.takeLast(4), tokenDetailMintValue(row))
        assertEquals(BigInteger("42"), row.raw)
    }

    @Test
    fun sendFollowsTheSigningAccount() {
        val signing = account(AccountKind.Seed, "SignerAddr")
        val watch = account(AccountKind.Watch, "WatchAddr")
        val combined = account(AccountKind.Combined, "SignerAddr")
        assertTrue(tokenDetailShowsSend(signing, listOf(signing)))
        assertFalse(tokenDetailShowsSend(watch, listOf(watch)))
        assertTrue(tokenDetailShowsSend(combined, listOf(signing, combined)))
        assertFalse(tokenDetailShowsSend(combined.copy(address = "WatchAddr"), listOf(watch, combined)))
    }

    private fun account(kind: AccountKind, address: String) = AccountRecord(
        id = address,
        kind = kind,
        label = kind.name,
        address = address,
    )
}
