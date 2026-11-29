package com.airwave.wallet.addressbook

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Reads and writes `airwave.addressBook.v1` as one JSON array.
 * It does not open the vault file or settings.
 */
class AddressBookStore(private val file: File) {
    fun load(): AddressBookFile {
        if (!file.exists()) return AddressBookFile.Cards(emptyList())
        val text = try {
            file.readText()
        } catch (_: Exception) {
            return AddressBookFile.Unreadable
        }
        return parse(text) ?: AddressBookFile.Unreadable
    }

    fun write(cards: List<AddressCard>) {
        val array = JSONArray()
        cards.forEach { card ->
            array.put(
                JSONObject()
                    .put("id", card.id)
                    .put("name", card.name)
                    .put("address", card.address),
            )
        }
        file.writeText(array.toString())
    }

    private fun parse(text: String): AddressBookFile.Cards? {
        if (!text.trimStart().startsWith("[")) return null
        val array = try {
            JSONArray(text)
        } catch (_: Throwable) {
            return null
        }
        val cards = mutableListOf<AddressCard>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: return null
            val id = obj.optString("id", "")
            if (!obj.has("name") || !obj.has("address") || id.isEmpty()) return null
            if (obj.opt("name") !is String || obj.opt("address") !is String) return null
            cards.add(AddressCard(id, obj.getString("name"), obj.getString("address")))
        }
        return AddressBookFile.Cards(cards)
    }
}
