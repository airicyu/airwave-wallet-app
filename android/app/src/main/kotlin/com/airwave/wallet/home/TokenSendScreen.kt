package com.airwave.wallet.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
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
import com.airwave.wallet.holdings.HoldingPhase
import com.airwave.wallet.holdings.ScaledUiAmount
import com.airwave.wallet.session.WalletModel
import com.airwave.wallet.session.confirmTokenSend
import java.math.BigInteger
import com.airwave.wallet.theme.AirwaveColors
import com.airwave.wallet.ui.SendAurora
import com.airwave.wallet.vault.AccountKind
import com.airwave.wallet.vault.AccountRecord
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
    val half = TokenSendRules.halfLabel(row.raw, row.decimals, row.scaledUiMultiplier)
    val max = TokenSendRules.maxLabel(row.raw, row.decimals, native, fee, row.scaledUiMultiplier)
    val enabled = TokenSendRules.confirmEnabled(
        model.sendAmount,
        model.sendRecipient,
        row.decimals,
        row.scaledUiMultiplier,
        model.sendPill,
    ) && !model.sendConfirmHeld
    Box(Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize()) {
        HomeBackBar(model, model.t("send.titleWithSymbol").replace("{symbol}", row.symbol))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Row(
                Modifier.padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(model.t("send.balance"), color = AirwaveColors.TextMuted, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                Text(
                    ScaledUiAmount.label(row.raw, row.decimals, row.scaledUiMultiplier) + " " + row.symbol,
                    color = AirwaveColors.Text,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f).padding(start = 12.dp),
                )
            }
            HorizontalDivider(Modifier.padding(top = 18.dp, bottom = 20.dp), color = AirwaveColors.Stroke)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(model.t("send.amount"), color = AirwaveColors.TextDim, fontSize = 13.sp)
                SendField(model.sendAmount, "0", Modifier.weight(1f)) { model.updateSendAmount(it) }
                Chip("50%", half != null) { if (half != null) model.updateSendAmount(half) }
                Chip(model.t("send.max"), max != null) { if (max != null) model.updateSendAmount(max) }
            }
            Text(
                model.t("send.recipient"),
                color = AirwaveColors.TextDim,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 28.dp, bottom = 10.dp),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SendField(
                    model.sendRecipient,
                    model.t("send.recipientPlaceholder"),
                    Modifier.weight(1f),
                ) { model.updateSendRecipient(it) }
                Box(
                    Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, AirwaveColors.Stroke, RoundedCornerShape(8.dp))
                        .background(AirwaveColors.Fill)
                        .semantics { contentDescription = model.t("addressCards.pick") }
                        .clickable { model.push(com.airwave.wallet.shell.HomeDestination.SendPickAddress) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painterResource(R.drawable.ic_stroke_book),
                        contentDescription = null,
                        tint = AirwaveColors.TextMuted,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            ResolvedRecipientLine(model)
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
        Column(
            Modifier.fillMaxSize().background(AirwaveColors.Bg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            SendAurora()
            Text(
                model.t("approval.confirming"),
                color = AirwaveColors.Text,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 18.dp),
            )
            Text(
                model.t("approval.waitingChain"),
                color = AirwaveColors.TextMuted,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp),
            )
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
        HomeBackBar(model, model.t("addressCards.pick"))
        Row(Modifier.fillMaxWidth()) {
            PickTab(model.t("addressCards.tabWallet"), tab == 0, Modifier.weight(1f)) { tab = 0 }
            PickTab(model.t("addressCards.tabCards"), tab == 1, Modifier.weight(1f)) { tab = 1 }
        }
        if (tab == 1) {
            com.airwave.wallet.addressbook.AddressBookPickRows(model) { address ->
                model.updateSendRecipient(address)
                model.pop()
            }
        } else if (rows.isEmpty()) {
            Text(
                model.t("send.pickNone"),
                color = AirwaveColors.TextMuted,
                modifier = Modifier.padding(20.dp),
            )
        } else {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp)) {
                rows.forEach { row ->
                    PickCard(
                        label = row.label.ifBlank { row.address },
                        address = BurnerKeys.short(row.address),
                        mark = accountMark(row),
                        onClick = {
                            model.updateSendRecipient(row.address)
                            model.pop()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SendField(value: String, placeholder: String, modifier: Modifier, onChange: (String) -> Unit) {
    BasicTextField(
        value = value,
        onValueChange = onChange,
        textStyle = TextStyle(color = AirwaveColors.Text, fontSize = 15.sp),
        cursorBrush = SolidColor(AirwaveColors.Accent),
        singleLine = true,
        modifier = modifier
            .height(40.dp)
            .border(1.dp, AirwaveColors.StrokeSoft, RoundedCornerShape(8.dp))
            .background(AirwaveColors.Fill, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp),
        decorationBox = { inner ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) Text(placeholder, color = AirwaveColors.TextDim, fontSize = 15.sp)
                inner()
            }
        },
    )
}

@Composable
private fun Chip(label: String, enabled: Boolean, onClick: () -> Unit) {
    Text(
        label,
        color = if (enabled) AirwaveColors.TextMuted else AirwaveColors.TextDim,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .height(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, AirwaveColors.Stroke, RoundedCornerShape(8.dp))
            .background(AirwaveColors.Fill)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp)
            .wrapContentHeight(Alignment.CenterVertically),
    )
}

@Composable
private fun PickTab(label: String, on: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            label,
            color = if (on) AirwaveColors.Text else AirwaveColors.TextMuted,
            fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 12.dp),
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(if (on) AirwaveColors.Accent else Color(0xFF3A4654)),
        )
    }
}

internal fun accountMark(row: AccountRecord): Pair<Int, Color> = when (row.kind) {
    AccountKind.Combined -> R.drawable.ic_stroke_layers to Color(0xFFC084FC)
    AccountKind.Watch -> R.drawable.ic_stroke_eye to Color(0xFF6CB4E8)
    else -> R.drawable.ic_stroke_key to Color(0xFFD08B5B)
}

@Composable
internal fun PickCard(label: String, address: String, mark: Pair<Int, Color>, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(shape)
            .border(1.dp, Color(0xFF3A4654), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(mark.first),
            contentDescription = null,
            tint = mark.second,
            modifier = Modifier.size(18.dp),
        )
        Column(Modifier.padding(start = 12.dp)) {
            Text(label, color = AirwaveColors.Text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text(address, color = AirwaveColors.TextMuted, fontSize = 13.sp)
        }
    }
}
