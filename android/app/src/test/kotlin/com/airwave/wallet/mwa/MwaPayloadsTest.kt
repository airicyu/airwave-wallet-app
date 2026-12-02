package com.airwave.wallet.mwa

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Checks MWA payload display and the fail-before-offer rules.
 */
class MwaPayloadsTest {
    @Test
    fun emptyPayloadsDecline() {
        assertTrue(MwaPayloads.emptyPayloads(null))
        assertTrue(MwaPayloads.emptyPayloads(emptyArray()))
        assertTrue(MwaPayloads.emptyPayloads(arrayOf(ByteArray(0))))
        assertFalse(MwaPayloads.emptyPayloads(arrayOf("airwave mwa test".toByteArray())))
    }

    @Test
    fun utf8MessageKeepsText() {
        val shown = MwaPayloads.display("airwave mwa test".toByteArray())
        assertEquals("airwave mwa test", shown.utf8)
        assertEquals("61697277617665206d77612074657374", shown.hex)
    }

    @Test
    fun invalidUtf8UsesHex() {
        val shown = MwaPayloads.display(byteArrayOf(0xff.toByte(), 0xfe.toByte()))
        assertNull(shown.utf8)
        assertEquals("fffe", shown.hex)
    }

    @Test
    fun multiPayloadDeclinesBeforeOffer() {
        val one = "hello".toByteArray()
        assertTrue(MwaPayloads.declineBeforeOffer(null))
        assertTrue(MwaPayloads.declineBeforeOffer(arrayOf(ByteArray(0))))
        assertTrue(MwaPayloads.declineBeforeOffer(arrayOf(ByteArray(0), one)))
        assertTrue(MwaPayloads.declineBeforeOffer(arrayOf(one, one)))
        assertFalse(MwaPayloads.declineBeforeOffer(arrayOf(one)))
    }

    @Test
    fun addressListMustBeExactlyTheActiveKey() {
        val active = byteArrayOf(1, 2, 3)
        val other = byteArrayOf(9, 9, 9)
        assertTrue(MwaPayloads.addressesAllow(null, active))
        assertTrue(MwaPayloads.addressesAllow(emptyArray(), active))
        assertTrue(MwaPayloads.addressesAllow(arrayOf(active), active))
        assertFalse(MwaPayloads.addressesAllow(arrayOf(other), active))
        assertFalse(MwaPayloads.addressesAllow(arrayOf(active, other), active))
    }

    @Test
    fun secondPendingAndWatchFailBeforeOffer() {
        assertTrue(MwaPayloads.failBeforeOffer(hasPending = true, isWatch = false))
        assertTrue(MwaPayloads.failBeforeOffer(hasPending = false, isWatch = true))
        assertFalse(MwaPayloads.failBeforeOffer(hasPending = false, isWatch = false))
    }

    @Test
    fun version1BodyIsTheCardAndTheRawHex() {
        val body = "hello".encodeToByteArray()
        val payload = version1(body, signerCount = 1)
        val shown = MwaPayloads.signMessageDisplay(payload)
        assertEquals("hello", shown.utf8)
        assertEquals("68656c6c6f", shown.hex)
    }

    @Test
    fun versionZeroAndAShortPrefixAreNotVersion1() {
        val bytes = version1("hello".encodeToByteArray(), signerCount = 1)
        bytes[16] = 0
        assertNull(MwaPayloads.offchainBody(bytes))
        assertNull(MwaPayloads.offchainBody(byteArrayOf(0xff.toByte())))
    }

    @Test
    fun truncatedSignerSectionIsNotVersion1() {
        val bytes = version1("hello".encodeToByteArray(), signerCount = 1)
        assertNull(MwaPayloads.offchainBody(bytes.copyOf(40)))
    }

    @Test
    fun emptyBodyIsNotVersion1() {
        val bytes = version1(ByteArray(0), signerCount = 1)
        assertNull(MwaPayloads.offchainBody(bytes))
    }

    @Test
    fun nonUtf8BodyKeepsTheWholePayload() {
        val payload = version1(byteArrayOf(0xff.toByte(), 0xfe.toByte()), signerCount = 1)
        val shown = MwaPayloads.signMessageDisplay(payload)
        assertNull(shown.utf8)
        assertEquals(payload.joinToString("") { "%02x".format(it) }, shown.hex)
    }

    @Test
    fun signInStatementMatchesPrepareMessage() {
        val key = ByteArray(32) { 3 }
        val address = com.airwave.wallet.vault.BurnerKeys.base58(key)
        val expected = com.solana.mobilewalletadapter.common.signin.SignInWithSolana.Payload("swap.app", "Sign in")
            .prepareMessage(key.copyOf())
        val got = MwaOffers.signInStatement(
            com.solana.mobilewalletadapter.common.signin.SignInWithSolana.Payload("swap.app", "Sign in"),
            address,
        )
        assertEquals(expected, got)
        assertNull(
            MwaOffers.signInStatement(
                com.solana.mobilewalletadapter.common.signin.SignInWithSolana.Payload(null, "Sign in"),
                address,
            ),
        )
    }

    private fun version1(body: ByteArray, signerCount: Int): ByteArray {
        val out = ByteArray(18 + signerCount * 32 + body.size)
        out[0] = 0xff.toByte()
        "solana offchain".encodeToByteArray().copyInto(out, 1)
        out[16] = 1
        out[17] = signerCount.toByte()
        body.copyInto(out, 18 + signerCount * 32)
        return out
    }
}
