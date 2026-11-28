/**
 * Draws the read-only token detail page for the holding id stored on the session.
 * It does not fetch balances and it does not sign.
 */
package com.airwave.wallet.home

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import com.airwave.wallet.account.activeAccount
import com.airwave.wallet.ui.CopyIcon
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airwave.wallet.R
import com.airwave.wallet.holdings.BaseUnits
import com.airwave.wallet.holdings.HoldingIds
import com.airwave.wallet.holdings.HoldingPhase
import com.airwave.wallet.holdings.HoldingRow
import com.airwave.wallet.session.WalletModel
import com.airwave.wallet.theme.AirwaveColors

@Composable
fun TokenDetailScreen(model: WalletModel) {
    val snapshot = model.holdings.snapshot
    val id = model.tokenDetailId
    val match = snapshot.rows.firstOrNull { it.id == id }
    var shown by remember(id) { mutableStateOf(match) }
    if (match != null) shown = match
    val row = shown
    LaunchedEffect(snapshot.phase, id, match) {
        if (snapshot.phase != HoldingPhase.Loading && match == null) model.pop()
    }
    if (row == null) return
    Column(Modifier.fillMaxSize()) {
        DetailTop(model, row.name)
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TokenIcon(row.iconUrl, 64.dp)
            Text(
                row.name,
                color = AirwaveColors.Text,
                fontSize = 18.sp,
                modifier = Modifier.padding(top = 8.dp),
            )
            if (tokenDetailShowsSend(model.activeAccount(), model.accountRows)) {
                Row(
                    Modifier
                        .padding(top = 8.dp)
                        .border(1.dp, AirwaveColors.Stroke, RoundedCornerShape(8.dp))
                        .clickable { model.openTokenSend() }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_stroke_send),
                        contentDescription = null,
                        tint = AirwaveColors.Text,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(model.t("tokenDetail.send"), color = AirwaveColors.Text, fontSize = 14.sp)
                }
            }
        }
        Column(Modifier.fillMaxWidth().padding(top = 24.dp)) {
            MetaRow(model.t("tokenDetail.amount"), BaseUnits.formatBaseUnits(row.raw, row.decimals) + " " + row.symbol)
            MintRow(model, row)
        }
    }
}

@Composable
private fun DetailTop(model: WalletModel, title: String) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = { model.pop() },
            modifier = Modifier.semantics { contentDescription = model.t("menu.back") },
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_stroke_back),
                contentDescription = null,
                tint = AirwaveColors.Text,
                modifier = Modifier.size(18.dp),
            )
        }
        Text(
            title,
            color = AirwaveColors.Text,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
        Box(Modifier.size(48.dp))
    }
}

@Composable
private fun MintRow(model: WalletModel, row: HoldingRow) {
    val native = row.id == HoldingIds.NATIVE
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(model.t("tokenDetail.mint"), color = AirwaveColors.TextMuted, fontSize = 14.sp)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                if (native) model.t("tokenDetail.native") else tokenDetailMintValue(row),
                color = AirwaveColors.Text,
                fontSize = 14.sp,
            )
            if (!native) {
                CopyIcon(row.id, model.t("accounts.copy"), model.t("copy.copied"))
            }
        }
    }
}

@Composable
private fun MetaRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, color = AirwaveColors.TextMuted, fontSize = 14.sp)
        Text(value, color = AirwaveColors.Text, fontSize = 14.sp)
    }
}
