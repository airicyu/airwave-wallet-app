package com.airwave.wallet.addressbook

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

/**
 * Checks address-book rules and that a bad file is not replaced.
 * These tests do not use a live key.
 */
class AddressBookTest {
    private val pubkey = "11111111111111111111111111111111"

    @Test
    fun emptyNameAppends() {
        val saved = AddressBookRules.add(emptyList(), "  ", "  $pubkey  ", "a") as AddressBookChange.Saved
        assertEquals("", saved.cards[0].name)
        assertEquals(pubkey, saved.cards[0].address)
    }

    @Test
    fun nameLimitAndDuplicate() {
        val first = (AddressBookRules.add(emptyList(), "Bob", pubkey, "a") as AddressBookChange.Saved).cards
        assertTrue(AddressBookRules.add(first, "x".repeat(16), pubkey, "b") is AddressBookChange.Rejected)
        val second = AddressBookRules.add(first, "Ann", pubkey, "b") as AddressBookChange.Rejected
        assertEquals("addressCards.duplicate", second.key)
        val other = "So11111111111111111111111111111111111111112"
        val appended = AddressBookRules.add(first, "Ann", other, "b") as AddressBookChange.Saved
        assertEquals(listOf("a", "b"), appended.cards.map { it.id })
    }

    @Test
    fun reorderPermutationAndRejections() {
        val cards = listOf(AddressCard("a", "A", pubkey), AddressCard("b", "B", pubkey), AddressCard("c", "", pubkey))
        val moved = AddressBookRules.reorder(cards, listOf("b", "a", "c")) as AddressBookChange.Saved
        assertEquals(listOf("b", "a", "c"), moved.cards.map { it.id })
        assertTrue(AddressBookRules.reorder(cards, listOf("a", "b", "c")) is AddressBookChange.Unchanged)
        assertEquals("", (AddressBookRules.reorder(cards, listOf("a", "a", "b")) as AddressBookChange.Rejected).key)
        assertEquals("", (AddressBookRules.reorder(cards, listOf("a", "b", "z")) as AddressBookChange.Rejected).key)
        assertEquals("", (AddressBookRules.reorder(cards, listOf("a", "b")) as AddressBookChange.Rejected).key)
    }

    @Test
    fun unreadableBytesStay() {
        val dir = Files.createTempDirectory("address-book").toFile()
        val file = dir.resolve("airwave.addressBook.v1")
        file.writeText("not-json")
        val store = AddressBookStore(file)
        assertTrue(store.load() is AddressBookFile.Unreadable)
        assertEquals("not-json", file.readText())
    }
}
