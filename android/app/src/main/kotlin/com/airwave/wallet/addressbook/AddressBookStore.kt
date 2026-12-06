package com.airwave.wallet.addressbook

import com.airwave.wallet.sns.SnsName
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
            val obj = JSONObject().put("id", card.id).put("name", card.name)
            if (card.sns != null) obj.put("sns", card.sns) else obj.put("address", card.address)
            array.put(obj)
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
            if (!obj.has("name") || obj.opt("name") !is String || id.isEmpty()) return null
            val card = readCard(
                id,
                obj.getString("name"),
                obj.has("address"),
                if (obj.opt("address") is String) obj.getString("address") else null,
                obj.has("sns"),
                if (obj.opt("sns") is String) obj.getString("sns") else null,
            ) ?: return null
            cards.add(card)
        }
        return AddressBookFile.Cards(cards)
    }
}

/** One card, or null when the keys are mixed, missing, or the name is not finished. */
internal fun readCard(
    id: String,
    name: String,
    hasAddress: Boolean,
    address: String?,
    hasSns: Boolean,
    sns: String?,
): AddressCard? = when {
    hasAddress && !hasSns && address != null -> AddressCard(id, name, address)
    hasSns && !hasAddress && sns != null -> {
        val finished = SnsName.finished(sns) ?: return null
        AddressCard(id, name, sns = finished)
    }
    else -> null
}
