package com.airwave.wallet.mwa.tx

import com.airwave.wallet.solana.SolanaRpc
import com.airwave.wallet.vault.BurnerKeys
import org.json.JSONArray
import org.json.JSONObject
import java.util.Base64

/**
 * Resolves v0 address-lookup accounts into message index order: every writable, then every readonly.
 * Uses simulateTransaction loadedAddresses when the counts match, otherwise reads the lookup tables.
 */
internal object SignTxLookups {
    private const val META = 56

    fun resolve(bytes: ByteArray, sim: TxSimulation?, rpcUrl: String?): List<String> {
        val lookups = SignTxWire.addressLookups(bytes)
        if (lookups.isEmpty()) return emptyList()
        val writableCount = lookups.sumOf { it.writable.size }
        val readonlyCount = lookups.sumOf { it.readonly.size }
        val fromSim = sim?.let { ordered(it.loadedWritable, it.loadedReadonly, writableCount, readonlyCount) }
        if (fromSim != null) return fromSim
        if (rpcUrl.isNullOrBlank()) return emptyList()
        val tables = fetch(rpcUrl, lookups.map { BurnerKeys.base58(it.table) })
        return pick(lookups, tables)
    }

    fun addresses(data: ByteArray): List<String> {
        val out = ArrayList<String>()
        var at = META
        while (at + 32 <= data.size) {
            out += BurnerKeys.base58(data.copyOfRange(at, at + 32))
            at += 32
        }
        return out
    }

    fun ordered(writable: List<String>, readonly: List<String>, writableCount: Int, readonlyCount: Int): List<String>? =
        if (writable.size == writableCount && readonly.size == readonlyCount) writable + readonly else null

    fun pick(lookups: List<AltLookup>, tables: Map<String, List<String>>): List<String> {
        val writable = ArrayList<String>()
        val readonly = ArrayList<String>()
        lookups.forEach { lookup ->
            val rows = tables[BurnerKeys.base58(lookup.table)].orEmpty()
            lookup.writable.forEach { writable += rows.getOrElse(it) { "" } }
            lookup.readonly.forEach { readonly += rows.getOrElse(it) { "" } }
        }
        return (writable + readonly).filter { it.isNotEmpty() }.let { filled ->
            if (filled.size == writable.size + readonly.size) filled else emptyList()
        }
    }

    private fun fetch(rpcUrl: String, keys: List<String>): Map<String, List<String>> {
        val params = JSONArray()
            .put(JSONArray().apply { keys.forEach { put(it) } })
            .put(JSONObject().put("encoding", "base64").put("commitment", "confirmed"))
        val text = SolanaRpc.post(rpcUrl, "getMultipleAccounts", params) ?: return emptyMap()
        val value = try {
            JSONObject(text).optJSONObject("result")?.optJSONArray("value")
        } catch (_: Exception) {
            null
        } ?: return emptyMap()
        return keys.mapIndexedNotNull { index, key ->
            val row = value.optJSONObject(index) ?: return@mapIndexedNotNull null
            val data = row.optJSONArray("data")?.optString(0).orEmpty()
            val raw = try {
                Base64.getDecoder().decode(data)
            } catch (_: IllegalArgumentException) {
                return@mapIndexedNotNull null
            }
            key to addresses(raw)
        }.toMap()
    }
}
