package com.airwave.wallet.mwa

import java.nio.charset.CharacterCodingException
import java.nio.charset.CharsetDecoder
import java.nio.charset.CodingErrorAction
import java.nio.charset.StandardCharsets

/** Holds UTF-8 text when the bytes decode, and always the lowercase hex of those same bytes. */
data class MessageDisplay(
    val utf8: String?,
    val hex: String,
)

/**
 * Decides UTF-8 or hex display for MWA payloads and fails empty payloads before offer.
 * It does not sign or talk to walletlib.
 */
object MwaPayloads {
    fun emptyPayloads(payloads: Array<ByteArray>?): Boolean {
        val first = payloads?.firstOrNull() ?: return true
        return first.isEmpty()
    }

    /**
     * Returns the UTF-8 body of a version 1 off-chain message, or null when the bytes are not that shape.
     * The caller still signs the original buffer.
     */
    fun offchainBody(bytes: ByteArray): ByteArray? {
        if (bytes.size < 18) return null
        if (bytes[0] != 0xff.toByte()) return null
        val marker = "solana offchain".encodeToByteArray()
        for (i in marker.indices) {
            if (bytes[i + 1] != marker[i]) return null
        }
        if (bytes[16].toInt() != 1) return null
        val count = bytes[17].toInt() and 0xff
        if (count !in 1..255) return null
        val bodyAt = 18 + count * 32
        if (bodyAt >= bytes.size) return null
        return bytes.copyOfRange(bodyAt, bytes.size)
    }

    /** Card text and raw hex for one sign-message payload. A version 1 body replaces the preamble when it is UTF-8. */
    fun signMessageDisplay(bytes: ByteArray): MessageDisplay {
        val body = offchainBody(bytes)
        if (body != null) {
            val shown = display(body)
            if (shown.utf8 != null) return shown
        }
        return display(bytes)
    }

    fun display(bytes: ByteArray): MessageDisplay {
        val decoder: CharsetDecoder = StandardCharsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
        val hex = bytes.joinToString("") { b -> "%02x".format(b) }
        return try {
            val text = decoder.decode(java.nio.ByteBuffer.wrap(bytes)).toString()
            MessageDisplay(text, hex)
        } catch (_: CharacterCodingException) {
            MessageDisplay(null, hex)
        }
    }

    fun failBeforeOffer(hasPending: Boolean, isWatch: Boolean): Boolean =
        hasPending || isWatch

    /** True when the wallet must decline before offer: no payload, an empty first payload, or more than one. */
    fun declineBeforeOffer(payloads: Array<ByteArray>?): Boolean {
        if (emptyPayloads(payloads)) return true
        return payloads!!.size != 1
    }

    /**
     * True when there is no address list, or the list is exactly the active public key.
     * Any other list is not valid for this account.
     */
    fun addressesAllow(addresses: Array<ByteArray>?, active: ByteArray): Boolean {
        if (addresses == null || addresses.isEmpty()) return true
        return addresses.size == 1 && addresses[0].contentEquals(active)
    }
}
