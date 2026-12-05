package com.airwave.wallet.solana

import com.airwave.wallet.mwa.tx.SignTxCodec
import com.airwave.wallet.mwa.tx.SignTxV1
import com.airwave.wallet.vault.BurnerKeys
import org.bouncycastle.crypto.params.Ed25519PublicKeyParameters
import java.math.BigInteger
import java.security.MessageDigest

/**
 * Builds an unsigned version-1 transfer for in-wallet send.
 * It does not sign, submit, or call RPC.
 */
object SendMessage {
    /** Solana's default cap. A v1 transaction with this field omitted is capped at 0. */
    const val LOADED_CAP = 67_108_864L
    private const val LOADED_PAGE = 32_768L

    private val system = ByteArray(32)
    private val ataProgram = BurnerKeys.base58Decode("ATokenGPvbdGVxr1b2hvZbsiqW5xWH25efTNsLJA8knL")
    private val spl = BurnerKeys.base58Decode("TokenkegQfeZyiNwAJbNbGKPFXCWuBvf9Ss623VQ5DA")
    private val token2022 = BurnerKeys.base58Decode("TokenzQdBNbLqP5VEhdkAS6EPFLC1PHnBqCXEpPxuEb")

    fun native(payer: ByteArray, destination: ByteArray, lamports: BigInteger, blockhash: ByteArray, fee: BigInteger, limit: Long): ByteArray {
        val data = SignTxCodec.u32(2) + SignTxCodec.u64Big(lamports)
        return message(
            blockhash,
            listOf(payer, destination, system),
            listOf(Ix(2, listOf(0, 1), data)),
            fee,
            limit,
            readonlyNonSigners = 1,
        )
    }

    fun token(
        payer: ByteArray,
        owner: ByteArray,
        mint: ByteArray,
        amount: BigInteger,
        decimals: Int,
        token2022: Boolean,
        createDestination: Boolean,
        blockhash: ByteArray,
        fee: BigInteger,
        limit: Long,
    ): ByteArray {
        val program = if (token2022) this.token2022 else spl
        val source = ata(payer, mint, program)
        val dest = ata(owner, mint, program)
        val keys = mutableListOf(payer, source, dest, mint, program)
        val ixs = mutableListOf<Ix>()
        var readonly = 2
        if (createDestination) {
            keys += owner
            keys += system
            keys += ataProgram
            readonly = 5
            ixs += Ix(7, listOf(0, 2, 5, 3, 6, 4), byteArrayOf(1))
        }
        val transfer = SignTxCodec.u64Big(amount) + byteArrayOf(decimals.toByte())
        ixs += Ix(4, listOf(1, 3, 2, 0), byteArrayOf(12) + transfer)
        return message(blockhash, keys, ixs, fee, limit, readonly)
    }

    /** Smallest positive multiple of 32KiB. A measured 0 becomes one page. */
    fun roundLoaded(measured: Long): Long {
        if (measured <= 0) return LOADED_PAGE
        return (measured + LOADED_PAGE - 1) / LOADED_PAGE * LOADED_PAGE
    }

    fun closes(
        owner: ByteArray,
        tokenAccounts: List<ByteArray>,
        token2022: Boolean,
        blockhash: ByteArray,
        fee: BigInteger,
        limit: Long,
    ): ByteArray {
        val program = if (token2022) this.token2022 else spl
        val keys = listOf(owner) + tokenAccounts + listOf(program)
        val programIndex = keys.lastIndex
        val ixs = tokenAccounts.indices.map { index ->
            Ix(programIndex, listOf(index + 1, 0, 0), byteArrayOf(9))
        }
        return message(blockhash, keys, ixs, fee, limit, readonlyNonSigners = 1)
    }

    fun withLimit(bytes: ByteArray, limit: Long, loaded: Long): ByteArray {
        val next = SignTxV1.write(bytes, limit, null)
        val keys = next[41].toInt() and 0xff
        SignTxCodec.u32(loaded).copyInto(next, 42 + keys * 32 + 12)
        return next
    }

    fun ata(owner: ByteArray, mint: ByteArray, program: ByteArray): ByteArray =
        pda(ataProgram, listOf(owner, program, mint))

    private fun message(
        blockhash: ByteArray,
        keys: List<ByteArray>,
        ixs: List<Ix>,
        fee: BigInteger,
        limit: Long,
        readonlyNonSigners: Int,
    ): ByteArray {
        val head = ByteArray(42)
        head[0] = 0x81.toByte()
        head[1] = 1
        head[3] = readonlyNonSigners.toByte()
        head[4] = 15
        head[40] = ixs.size.toByte()
        head[41] = keys.size.toByte()
        blockhash.copyInto(head, 8)
        val body = ArrayList<Byte>()
        keys.forEach { body += it.toList() }
        body += SignTxCodec.u64Big(fee).toList()
        body += SignTxCodec.u32(limit).toList()
        body += SignTxCodec.u32(LOADED_CAP).toList()
        val headers = ixs.map { ix ->
            byteArrayOf(
                ix.program.toByte(),
                ix.accounts.size.toByte(),
                (ix.data.size and 0xff).toByte(),
                ((ix.data.size shr 8) and 0xff).toByte(),
            )
        }
        headers.forEach { body += it.toList() }
        ixs.forEach { ix ->
            body += ix.accounts.map { it.toByte() }
            body += ix.data.toList()
        }
        return head + body.toByteArray() + ByteArray(64)
    }

    private fun pda(program: ByteArray, seeds: List<ByteArray>): ByteArray {
        for (bump in 255 downTo 0) {
            val digest = MessageDigest.getInstance("SHA-256")
            seeds.forEach { digest.update(it) }
            digest.update(byteArrayOf(bump.toByte()))
            digest.update(program)
            digest.update("ProgramDerivedAddress".toByteArray())
            val hash = digest.digest()
            if (offCurve(hash)) return hash
        }
        throw IllegalStateException("pda")
    }

    private fun offCurve(pub: ByteArray): Boolean = try {
        Ed25519PublicKeyParameters(pub, 0)
        false
    } catch (_: Exception) {
        true
    }

    private data class Ix(val program: Int, val accounts: List<Int>, val data: ByteArray)
}
