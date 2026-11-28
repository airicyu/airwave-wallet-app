package com.airwave.wallet.solana

import com.airwave.wallet.mwa.tx.SignTxCodec
import com.airwave.wallet.mwa.tx.SignTxV1
import com.airwave.wallet.vault.BurnerKeys
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigInteger

class SendMessageTest {
    @Test
    fun nativeTransferKeepsFeePayerAndAmount() {
        val payer = ByteArray(32) { 1 }
        val dest = ByteArray(32) { 2 }
        val hash = ByteArray(32) { 3 }
        val amount = BigInteger.valueOf(42)
        val tx = SendMessage.native(payer, dest, amount, hash, BigInteger.valueOf(5000), 200_000)
        assertEquals(1, tx[3].toInt())
        val compiled = SignTxV1.compiled(tx)
        assertEquals(BurnerKeys.base58(payer), compiled.keys.first())
        val data = compiled.instructions.single().data
        assertEquals(amount, SignTxCodec.readU64Big(data, 4))
    }
}
