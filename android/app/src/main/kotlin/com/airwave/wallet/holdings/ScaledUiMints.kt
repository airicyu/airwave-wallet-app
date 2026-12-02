package com.airwave.wallet.holdings

import com.airwave.wallet.solana.SolanaRpc
import org.json.JSONArray
import org.json.JSONObject
import java.math.BigDecimal

/**
 * Loads the current Scaled UI multiplier for each mint that has the extension.
 * It does not aggregate balances or format labels.
 */
object ScaledUiMints {
    fun load(rpcUrl: String, mints: List<String>, unixSec: Long = System.currentTimeMillis() / 1000): Map<String, BigDecimal> {
        val unique = mints.filter { it.isNotEmpty() }.distinct()
        if (unique.isEmpty() || rpcUrl.isBlank()) return emptyMap()
        val out = linkedMapOf<String, BigDecimal>()
        for (chunk in unique.chunked(20)) {
            for (mint in chunk) {
                val multiplier = one(rpcUrl, mint, unixSec) ?: continue
                out[mint] = multiplier
            }
        }
        return out
    }

    fun multiplierFromAccountJson(body: String, unixSec: Long): BigDecimal? {
        val config = ScaledUiAmount.configFromMintJson(body) ?: return null
        return ScaledUiAmount.currentMultiplier(config, unixSec)
    }

    private fun one(rpcUrl: String, mint: String, unixSec: Long): BigDecimal? {
        val params = JSONArray().put(mint).put(
            JSONObject().put("encoding", "jsonParsed").put("commitment", "confirmed"),
        )
        val body = try {
            SolanaRpc.post(rpcUrl, "getAccountInfo", params)
        } catch (_: Exception) {
            null
        } ?: return null
        return multiplierFromAccountJson(body, unixSec)
    }
}
