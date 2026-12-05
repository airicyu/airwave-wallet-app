package com.airwave.wallet.closeempty

import com.airwave.wallet.holdings.TokenProgramKind
import com.airwave.wallet.vault.BurnerKeys
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigInteger

/** Checks close-empty packing and fee sums. It does not call RPC. */
class CloseEmptyPackTest {
    private val fee = BigInteger.valueOf(5_000)
    private val owner = BurnerKeys.base58(ByteArray(32) { 7 })

    @Test
    fun sameOwnerAndProgramStayTogetherUntilTheSizeCap() {
        val rows = (1..40).map { row(it, TokenProgramKind.SplToken) }
        val groups = CloseEmptyPack.groups(rows, fee)
        assertTrue(groups.size > 1)
        groups.forEach { group ->
            assertTrue(CloseEmptyPack.serialized(group, fee).size <= 1232)
        }
        assertEquals(groups, CloseEmptyPack.groups(rows, fee))
    }

    @Test
    fun aSecondProgramStartsANewTransaction() {
        val rows = listOf(row(1, TokenProgramKind.SplToken), row(2, TokenProgramKind.Token2022))
        val groups = CloseEmptyPack.groups(rows, fee)
        assertEquals(2, groups.size)
        assertEquals(setOf(TokenProgramKind.SplToken, TokenProgramKind.Token2022), groups.map { it.single().program }.toSet())
    }

    @Test
    fun feeSumIsSignaturePlusPriority() {
        val (signature, priority) = CloseEmptyPack.fees(3, BigInteger.valueOf(5_000))
        assertEquals(BigInteger.valueOf(15_000), signature)
        assertEquals(BigInteger.valueOf(15_000), priority)
        assertEquals(BigInteger.valueOf(30_000), signature.add(priority))
    }

    private fun row(n: Int, program: TokenProgramKind): ClosableAccount {
        val account = ByteArray(32) { 1 }
        account[0] = n.toByte()
        account[1] = program.ordinal.toByte()
        return ClosableAccount(BurnerKeys.base58(account), owner, "Owner", BurnerKeys.base58(account), "USDC", program, BigInteger.ONE)
    }
}
