package com.airwave.wallet.closeempty

import com.airwave.wallet.holdings.TokenProgramKind
import com.airwave.wallet.mwa.tx.SignTxMath
import com.airwave.wallet.solana.SendMessage
import com.airwave.wallet.vault.BurnerKeys
import java.math.BigInteger

/**
 * Splits closable accounts into transactions that fit in 1232 bytes.
 * It does not call RPC or sign.
 */
object CloseEmptyPack {
    private val sizingHash = ByteArray(32) { 1 }

    fun groups(rows: List<ClosableAccount>, fee: BigInteger): List<List<ClosableAccount>> {
        val packed = mutableListOf<List<ClosableAccount>>()
        val buckets = rows.groupBy { it.owner + ":" + it.program.name }
        for (bucket in buckets.values) {
            val batch = mutableListOf<ClosableAccount>()
            for (row in bucket) {
                val next = batch + row
                if (batch.isNotEmpty() && serialized(next, fee).size > 1232) {
                    packed += batch.toList()
                    batch.clear()
                }
                batch += row
            }
            if (batch.isNotEmpty()) packed += batch.toList()
        }
        return packed
    }

    fun fees(txCount: Int, priorityEach: BigInteger): Pair<BigInteger, BigInteger> {
        val signature = SignTxMath.SIG_LAMPORTS.multiply(BigInteger.valueOf(txCount.toLong()))
        val priority = priorityEach.multiply(BigInteger.valueOf(txCount.toLong()))
        return signature to priority
    }

    fun serialized(rows: List<ClosableAccount>, fee: BigInteger): ByteArray {
        val owner = BurnerKeys.base58Decode(rows.first().owner)
        val accounts = rows.map { BurnerKeys.base58Decode(it.tokenAccount) }
        val token2022 = rows.first().program == TokenProgramKind.Token2022
        return SendMessage.closes(owner, accounts, token2022, sizingHash, fee, SignTxMath.CU_LIMIT_MAX)
    }
}
