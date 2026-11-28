package com.airwave.wallet.home

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airwave.wallet.R
import com.airwave.wallet.account.activeAccount
import com.airwave.wallet.holdings.BaseUnits
import com.airwave.wallet.holdings.HoldingPhase
import com.airwave.wallet.session.WalletModel
import com.airwave.wallet.session.confirmTokenSend
import java.math.BigInteger
import com.airwave.wallet.theme.AirwaveColors
import com.airwave.wallet.ui.SendAurora
import com.airwave.wallet.vault.BurnerKeys

/**
 * Draws the in-wallet send form and the address picker for the open holding.
 * It does not sign or submit.
 */
@Composable
fun TokenSendScreen(model: WalletModel) {
    val snapshot = model.holdings.snapshot
    val row = snapshot.rows.firstOrNull { it.id == model.tokenDetailId }
    LaunchedEffect(snapshot.phase, row) {
        if (snapshot.phase != HoldingPhase.Loading && row == null) model.pop()
    }
    if (row == null) return
    val fee = model.settings.defaultPriorityFeeLamports.toBigIntegerOrNull() ?: BigInteger.ZERO
    val native = TokenSendRules.isNative(row.id)
    val half = TokenSendRules.halfLabel(row.raw, row.decimals)
    val max = TokenSendRules.maxLabel(row.raw, row.decimals, native, fee)
    val enabled = TokenSendRules.confirmEnabled(model.sendAmount, model.sendRecipient, row.decimals)
    Box(Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize()) {
        SendTop(model, model.t("send.titleWithSymbol").replace("{symbol}", row.symbol))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Text(model.t("send.balance"), color = AirwaveColors.TextMuted, fontSize = 13.sp)
            Text(
                BaseUnits.formatBaseUnits(row.raw, row.decimals) + " " + row.symbol,
                color = AirwaveColors.Text,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
            )
            Text(model.t("send.amount"), color = AirwaveColors.TextMuted, fontSize = 13.sp)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                SendField(
                    model.sendAmount,
                    "0",
                    Modifier.weight(1f),
                ) { model.updateSendAmount(it) }
                Chip("50%", half != null) { if (half != null) model.updateSendAmount(half) }
                Chip(model.t("send.max"), max != null) { if (max != null) model.updateSendAmount(max) }
            }
            Text(
                model.t("send.recipient"),
                color = AirwaveColors.TextMuted,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 16.dp),
            )
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                SendField(
                    model.sendRecipient,
                    model.t("send.recipientPlaceholder"),
                    Modifier.weight(1f),
                ) { model.updateSendRecipient(it) }
                IconButton(
                    onClick = { model.push(com.airwave.wallet.shell.HomeDestination.SendPickAddress) },
                    modifier = Modifier
                        .size(44.dp)
                        .semantics { contentDescription = model.t("addressCards.pick") },
                ) {
                    Icon(
                        painterResource(R.drawable.ic_stroke_book),
                        contentDescription = null,
                        tint = AirwaveColors.Text,
                    )
                }
            }
            model.sendError?.let {
                Text(model.t(it), color = AirwaveColors.Danger, modifier = Modifier.padding(top = 12.dp))
            }
        }
        val canConfirm = enabled && !model.sendBusy
        Text(
            model.t("send.confirm"),
            color = if (canConfirm) AirwaveColors.Bg else AirwaveColors.TextDim,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (canConfirm) AirwaveColors.Accent else AirwaveColors.Fill)
                .clickable(enabled = canConfirm) { model.confirmTokenSend() }
                .padding(vertical = 14.dp),
        )
    }
    if (model.sendBusy) {
        Box(Modifier.fillMaxSize().background(AirwaveColors.Bg), contentAlignment = Alignment.Center) {
            SendAurora()
        }
    }
    }
}

@Composable
fun SendPickScreen(model: WalletModel) {
    var tab by remember { mutableIntStateOf(0) }
    val active = model.activeAccount()?.id
    val rows = model.accountRows.filter { it.id != active }
    Column(Modifier.fillMaxSize()) {
        SendTop(model, model.t("addressCards.pick"))
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
            TabChip(model.t("addressCards.tabWallet"), tab == 0, Modifier.weight(1f)) { tab = 0 }
            TabChip(model.t("addressCards.tabCards"), tab == 1, Modifier.weight(1f)) { tab = 1 }
        }
        if (tab == 1) {
            Text(
                model.t("addressCards.empty"),
                color = AirwaveColors.TextMuted,
                modifier = Modifier.padding(20.dp),
            )
        } else if (rows.isEmpty()) {
            Text(
                model.t("send.pickNone"),
                color = AirwaveColors.TextMuted,
                modifier = Modifier.padding(20.dp),
            )
        } else {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                rows.forEach { row ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                model.updateSendRecipient(row.address)
                                model.pop()
                            }
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier
                                .size(16.dp)
                                .border(2.dp, AirwaveColors.TextMuted, CircleShape),
                        )
                        Column(Modifier.padding(start = 12.dp)) {
                            Text(row.label.ifBlank { row.address }, color = AirwaveColors.Text, fontSize = 15.sp)
                            Text(BurnerKeys.short(row.address), color = AirwaveColors.TextMuted, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SendTop(model: WalletModel, title: String) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = { model.pop() },
            modifier = Modifier.semantics { contentDescription = model.t("menu.back") },
        ) {
            Icon(
                painterResource(R.drawable.ic_stroke_back),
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
private fun SendField(value: String, placeholder: String, modifier: Modifier, onChange: (String) -> Unit) {
    BasicTextField(
        value = value,
        onValueChange = onChange,
        textStyle = TextStyle(color = AirwaveColors.Text, fontSize = 16.sp),
        cursorBrush = SolidColor(AirwaveColors.Accent),
        singleLine = true,
        modifier = modifier
            .border(1.dp, AirwaveColors.Stroke, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp),
        decorationBox = { inner ->
            Box {
                if (value.isEmpty()) Text(placeholder, color = AirwaveColors.TextDim, fontSize = 16.sp)
                inner()
            }
        },
    )
}

@Composable
private fun Chip(label: String, enabled: Boolean, onClick: () -> Unit) {
    Text(
        label,
        color = if (enabled) AirwaveColors.Text else AirwaveColors.TextDim,
        fontSize = 13.sp,
        modifier = Modifier
            .padding(start = 8.dp)
            .clip(RoundedCornerShape(999.dp))
            .border(1.dp, AirwaveColors.Stroke, RoundedCornerShape(999.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    )
}

@Composable
private fun TabChip(label: String, on: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Text(
        label,
        color = if (on) AirwaveColors.Bg else AirwaveColors.TextMuted,
        textAlign = TextAlign.Center,
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (on) AirwaveColors.Accent else AirwaveColors.Fill)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
    )
}
