package com.airwave.wallet.addressbook

import com.airwave.wallet.sns.SnsName
import com.airwave.wallet.vault.BurnerKeys

/**
 * One saved contact: a display name and either a Solana address or a `.sns` name.
 * The file store owns persistence. This type does not read disk.
 */
data class AddressCard(
    val id: String,
    val name: String,
    val address: String? = null,
    val sns: String? = null,
) {
    /** The string written into the send field. */
    fun target(): String = sns ?: address.orEmpty()

    /** The second line: the stored name, or the short address. */
    fun line(): String = sns ?: BurnerKeys.short(address.orEmpty())
}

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
 * The outcome of add, rename, remove, or reorder before anything is written.
 * A rejection leaves the previous list alone. A blank key is a reorder the list does not announce.
 */
sealed class AddressBookChange {
    /** The next full list, in display order. */
    data class Saved(val cards: List<AddressCard>) : AddressBookChange()

    /** A catalog key, or a blank key when reorder is not a permutation. */
    data class Rejected(val key: String) : AddressBookChange()

    /** The id order already matches the file. Nothing is written. */
    data object Unchanged : AddressBookChange()
}

/**
 * Checks names and addresses for the address book.
 * It does not read or write the book file.
 */
object AddressBookRules {
    const val NAME_MAX = 15

    fun add(cards: List<AddressCard>, name: String, target: String, id: String): AddressBookChange {
        val trimmedName = name.trim()
        if (trimmedName.length > NAME_MAX) return AddressBookChange.Rejected("addressCards.invalid")
        val sns = SnsName.finished(target)
        if (sns != null) {
            if (cards.any { it.sns == sns }) return AddressBookChange.Rejected("addressCards.duplicate")
            return AddressBookChange.Saved(cards + AddressCard(id, trimmedName, sns = sns))
        }
        val trimmedAddress = target.trim()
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

    /** Permutes cards to orderedIds. A bad order is a blank rejection. The same order is unchanged. */
    fun reorder(cards: List<AddressCard>, orderedIds: List<String>): AddressBookChange {
        val byId = cards.associateBy { it.id }
        val permutation = orderedIds.size == cards.size &&
            orderedIds.toSet().size == orderedIds.size &&
            orderedIds.all { it in byId }
        if (!permutation) return AddressBookChange.Rejected("")
        if (orderedIds == cards.map { it.id }) return AddressBookChange.Unchanged
        return AddressBookChange.Saved(orderedIds.map { byId.getValue(it) })
    }

    private fun isPubkey(text: String): Boolean = try {
        BurnerKeys.base58Decode(text).size == 32
    } catch (_: IllegalArgumentException) {
        false
    }
}
