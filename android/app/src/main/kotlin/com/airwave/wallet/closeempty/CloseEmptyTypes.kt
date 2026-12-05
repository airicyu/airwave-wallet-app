package com.airwave.wallet.closeempty

import com.airwave.wallet.holdings.TokenProgramKind
import java.math.BigInteger

/**
 * One zero-balance token account that this session can close.
 * The scan builds it. The screen only reads it.
 */
data class ClosableAccount(
    val tokenAccount: String,
    val owner: String,
    val ownerLabel: String,
    val mint: String,
    val symbol: String,
    val program: TokenProgramKind,
    val rentLamports: BigInteger,
)

/**
 * One unsigned close transaction and the accounts it contains.
 * Bytes stay in memory until submit or lock.
 */
data class CloseTx(
    val owner: String,
    val accounts: List<ClosableAccount>,
    val bytes: ByteArray,
    val lastValidBlockHeight: Long,
)

/**
 * The confirm-screen plan: groups, fees, and unsigned bytes.
 * A null fee means simulation failed and Confirm stays disabled.
 */
data class ClosePlan(
    val txs: List<CloseTx>,
    val signatureLamports: BigInteger,
    val priorityLamports: BigInteger,
    val prioritySnapshot: String,
    val simulated: Boolean,
)

/**
 * Counts after every transaction in the wave has a result.
 * Reclaimed lamports include only transactions that landed and succeeded.
 */
data class CloseResult(
    val confirmed: Int,
    val failed: Int,
    val expired: Int,
    val reclaimedLamports: BigInteger,
)
