package com.airwave.wallet.closeempty

import com.airwave.wallet.holdings.HoldingIds
import com.airwave.wallet.holdings.HoldingsHttp
import com.airwave.wallet.holdings.JsonNumbers
import com.airwave.wallet.holdings.RpcHoldings
import com.airwave.wallet.holdings.TokenProgramKind
import org.json.JSONObject
import java.math.BigInteger

/**
 * Reads zero-balance token accounts for one owner from JSON-RPC text.
 * It does not choose the active account or keep a cache.
 */
object CloseEmptyScan {
    fun fetch(rpc: String, owner: String, label: String, symbols: Map<String, String>): List<ClosableAccount>? {
        val legacy = read(rpc, owner, label, HoldingIds.TOKEN_PROGRAM, TokenProgramKind.SplToken, symbols) ?: return null
        val token2022 = read(rpc, owner, label, HoldingIds.TOKEN_2022, TokenProgramKind.Token2022, symbols) ?: return null
        return legacy + token2022
    }

    fun parse(body: String, owner: String, label: String, program: TokenProgramKind, symbols: Map<String, String>): List<ClosableAccount>? {
        if (body.contains("\"error\"")) return null
        val value = JSONObject(body).optJSONObject("result")?.optJSONArray("value") ?: return null
        val rows = mutableListOf<ClosableAccount>()
        for (index in 0 until value.length()) {
            val item = value.optJSONObject(index) ?: continue
            val row = one(item, owner, label, program, symbols) ?: continue
            rows += row
        }
        return rows
    }

    private fun read(
        rpc: String,
        owner: String,
        label: String,
        programId: String,
        program: TokenProgramKind,
        symbols: Map<String, String>,
    ): List<ClosableAccount>? {
        val body = HoldingsHttp.rpc(rpc, "getTokenAccountsByOwner", RpcHoldings.programParams(owner, programId)) ?: return null
        return parse(body, owner, label, program, symbols)
    }

    private fun one(
        item: JSONObject,
        owner: String,
        label: String,
        program: TokenProgramKind,
        symbols: Map<String, String>,
    ): ClosableAccount? {
        val tokenAccount = item.optString("pubkey")
        val info = item.optJSONObject("account")?.optJSONObject("data")?.optJSONObject("parsed")?.optJSONObject("info") ?: return null
        val text = info.toString()
        val amount = JsonNumbers.numberToken(text, "amount") ?: return null
        if (amount != "0") return null
        if (info.optString("state") == "frozen") return null
        if (info.optString("owner") != owner) return null
        val closeAuthority = info.optString("closeAuthority")
        if (closeAuthority.isNotEmpty() && closeAuthority != owner) return null
        if (program == TokenProgramKind.Token2022 && info.optJSONArray("extensions")?.length() ?: 0 > 0) return null
        val mint = info.optString("mint")
        if (tokenAccount.isEmpty() || mint.isEmpty()) return null
        val lamports = JsonNumbers.numberToken(item.optJSONObject("account")?.toString().orEmpty(), "lamports") ?: return null
        if (!lamports.matches(Regex("\\d+"))) return null
        return ClosableAccount(
            tokenAccount = tokenAccount,
            owner = owner,
            ownerLabel = label.ifBlank { short(owner) },
            mint = mint,
            symbol = symbols[mint] ?: if (mint == HoldingIds.WRAPPED) "wSOL" else short(mint),
            program = program,
            rentLamports = BigInteger(lamports),
        )
    }

    fun short(value: String): String =
        if (value.length <= 8) value else value.take(4) + "…" + value.takeLast(4)
}
