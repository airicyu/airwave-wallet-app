/**
 * Draws the on-chain simulation failure line and the sheet that freezes that tap's text.
 * Send-submit failures stay an in-card disclosure. This file does not simulate or reject.
 */
package com.airwave.wallet.ui.mwa

import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airwave.wallet.mwa.tx.SignTxUi
import com.airwave.wallet.session.WalletModel
import com.airwave.wallet.theme.AirwaveColors
import com.airwave.wallet.ui.CopyIcon

@Composable
internal fun SignTxFailure(model: WalletModel, ui: SignTxUi, onOpen: (String) -> Unit) {
    Text(
        model.t(if (ui.sendFailure) "mwa.signSend.sendFail" else "mwa.signTx.failTitle"),
        color = AirwaveColors.Danger,
        fontWeight = FontWeight.SemiBold,
    )
    if (!ui.failureReason.isNullOrEmpty()) {
        Text(ui.failureReason, color = AirwaveColors.Text)
    }
    if (ui.sendFailure) {
        SendFailDisclosure(model, ui.failureReason.orEmpty())
    } else if (ui.failSnapshot != null) {
        Text(
            "▸ " + model.t("mwa.signTx.failDetails"),
            color = AirwaveColors.TextMuted,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            modifier = Modifier.clickable { onOpen(ui.failSnapshot) },
        )
    }
    Text(
        model.t("mwa.signTx.failHint"),
        color = AirwaveColors.TextMuted,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun SendFailDisclosure(model: WalletModel, reason: String) {
    var open by remember { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            model.t("mwa.signTx.failDetails"),
            color = AirwaveColors.TextMuted,
            modifier = Modifier.weight(1f).clickable { open = !open },
        )
        CopyIcon(
            text = reason,
            idleLabel = model.t("accounts.copy"),
            copiedLabel = model.t("copy.copied"),
            idleTint = AirwaveColors.Text,
        )
    }
    if (open) {
        Text(reason, color = AirwaveColors.TextMuted, modifier = Modifier.heightIn(max = 320.dp))
    }
}

@Composable
internal fun SignTxFailSheet(model: WalletModel, text: String, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val context = LocalContext.current
    val scale = Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    val alpha by animateFloatAsState(targetValue = 1f, animationSpec = tween(if (scale == 0f) 0 else 150), label = "failSheet")
    Column(
        Modifier.fillMaxSize().alpha(alpha).background(AirwaveColors.Bg).padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                model.t("mwa.signTx.failDetails"),
                color = AirwaveColors.Text,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f),
            )
            CopyIcon(
                text = text,
                idleLabel = model.t("accounts.copy"),
                copiedLabel = model.t("copy.copied"),
                idleTint = AirwaveColors.Text,
            )
            TextButton(
                onClick = onClose,
                modifier = Modifier.clearAndSetSemantics {
                    contentDescription = model.t("mwa.signTx.closeFailDetails")
                },
            ) {
                Text("×", color = AirwaveColors.Text, fontSize = 22.sp)
            }
        }
        Text(
            text,
            color = AirwaveColors.TextMuted,
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
        )
    }
}
