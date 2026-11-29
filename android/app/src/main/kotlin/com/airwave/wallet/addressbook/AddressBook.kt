package com.airwave.wallet.addressbook

import com.airwave.wallet.vault.BurnerKeys

/**
 * One saved contact: a display name and a Solana address.
 * The file store owns persistence. This type does not read disk.
 */
data class AddressCard(val id: String, val name: String, val address: String)

/**
 * The book as loaded from disk: either a card list or bytes that did not parse.
 * Callers do not invent a second copy of the file.
 */
sealed class AddressBookFile {
    /** Cards in display order. An empty list is a missing file or a parsed empty array. */
    data class Cards(val cards: List<AddressCard>) : AddressBookFile()

    /** The file exists and is not a card array. Those bytes stay on disk. */
    data object Unreadable : AddressBookFile()
}

/**
 * The outcome of add, rename, or remove before anything is written.
 * A rejection names the catalog key and leaves the previous list alone.
 */
sealed class AddressBookChange {
    /** The next full list, in display order. */
    data class Saved(val cards: List<AddressCard>) : AddressBookChange()

    /** A catalog key. The previous list is unchanged. */
    data class Rejected(val key: String) : AddressBookChange()
}

/**
 * Checks names and addresses for the address book.
 * It does not read or write the book file.
 */
object AddressBookRules {
    const val NAME_MAX = 15

    fun add(cards: List<AddressCard>, name: String, address: String, id: String): AddressBookChange {
        val trimmedName = name.trim()
        if (trimmedName.length > NAME_MAX) return AddressBookChange.Rejected("addressCards.invalid")
        val trimmedAddress = address.trim()
        if (!isPubkey(trimmedAddress)) return AddressBookChange.Rejected("addressCards.invalid")
        if (cards.any { it.address == trimmedAddress }) return AddressBookChange.Rejected("addressCards.duplicate")
        return AddressBookChange.Saved(cards + AddressCard(id, trimmedName, trimmedAddress))
    }

    fun rename(cards: List<AddressCard>, id: String, name: String): AddressBookChange {
        val trimmedName = name.trim()
        if (trimmedName.length > NAME_MAX) return AddressBookChange.Rejected("addressCards.invalid")
        val index = cards.indexOfFirst { it.id == id }
        if (index < 0) return AddressBookChange.Rejected("addressCards.notFound")
        val next = cards.toMutableList()
        next[index] = cards[index].copy(name = trimmedName)
        return AddressBookChange.Saved(next)
    }

    fun remove(cards: List<AddressCard>, id: String): AddressBookChange {
        if (cards.none { it.id == id }) return AddressBookChange.Rejected("addressCards.notFound")
        return AddressBookChange.Saved(cards.filter { it.id != id })
    }

    private fun isPubkey(text: String): Boolean = try {
        BurnerKeys.base58Decode(text).size == 32
    } catch (_: IllegalArgumentException) {
        false
    }
}
