package com.airwave.wallet.addressbook

import com.airwave.wallet.session.WalletModel
import java.util.UUID

/**
 * Adds, renames, and removes address cards through the one book file.
 * Screens call these. They do not write the vault.
 */
fun WalletModel.addAddressCard(name: String, address: String): String? {
    val current = addressBook as? AddressBookFile.Cards ?: return "addressCards.unreadable"
    return applyChange(AddressBookRules.add(current.cards, name, address, UUID.randomUUID().toString()))
}

/** Writes a new name for one card. Returns a catalog key when the write does not happen. */
fun WalletModel.renameAddressCard(id: String, name: String): String? {
    val current = addressBook as? AddressBookFile.Cards ?: return "addressCards.unreadable"
    return applyChange(AddressBookRules.rename(current.cards, id, name))
}

/** Removes one card after the dialog confirms. Returns a catalog key when the id is missing. */
fun WalletModel.removeAddressCard(id: String): String? {
    val current = addressBook as? AddressBookFile.Cards ?: return "addressCards.unreadable"
    return applyChange(AddressBookRules.remove(current.cards, id))
}

private fun WalletModel.applyChange(change: AddressBookChange): String? {
    return when (change) {
        is AddressBookChange.Rejected -> change.key
        is AddressBookChange.Saved -> {
            addressBookStore.write(change.cards)
            addressBook = AddressBookFile.Cards(change.cards)
            null
        }
    }
}
