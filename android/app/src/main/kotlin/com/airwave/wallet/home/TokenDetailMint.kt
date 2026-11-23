package com.airwave.wallet.home

import com.airwave.wallet.holdings.HoldingIds
import com.airwave.wallet.holdings.HoldingRow
import com.airwave.wallet.vault.AccountKind
import com.airwave.wallet.vault.AccountRecord

/**
 * Chooses the mint-row text and whether Send is shown on the token-detail page.
 * It does not format the amount or copy the mint.
 */
fun tokenDetailMintValue(row: HoldingRow): String =
    if (row.id == HoldingIds.NATIVE) "tokenDetail.native" else shortMint(row.id)

/** Shortens a mint the same way as the web wallet: four characters, an ellipsis, four characters. */
fun shortMint(mint: String): String {
    if (mint.length < 8) return mint
    return mint.take(4) + "…" + mint.takeLast(4)
}

/** Send is shown when the active account can sign, including a combined account's current address. */
fun tokenDetailShowsSend(active: AccountRecord?, accounts: List<AccountRecord>): Boolean {
    if (active == null) return false
    if (active.kind != AccountKind.Combined) return active.canSign()
    val member = accounts.firstOrNull { it.address == active.address } ?: return false
    return member.canSign()
}
