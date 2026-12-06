/**
 * Draws the assets tab body, including the guide, empty skip, failure state, and the token list.
 * It does not own the snapshot and does not parse RPC JSON.
 */
package com.airwave.wallet.home
import com.airwave.wallet.shell.SubTopBar
import com.airwave.wallet.ui.CopyIcon
import com.airwave.wallet.session.WalletModel
import com.airwave.wallet.shell.HomeDestination

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airwave.wallet.R
import com.airwave.wallet.holdings.ScaledUiAmount
import com.airwave.wallet.holdings.HoldingIds
import com.airwave.wallet.holdings.HoldingPhase
import com.airwave.wallet.holdings.HoldingRow
import com.airwave.wallet.holdings.TokenIconLoader
import com.airwave.wallet.theme.AirwaveColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

@Composable
fun HomeAssetsScreen(model: WalletModel) {
    val snapshot = model.holdings.snapshot
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        when (snapshot.phase) {
            HoldingPhase.Guide -> HoldingsGuide(model)
            HoldingPhase.Skipped -> HoldingsSkipped(model)
            HoldingPhase.Loading -> Text(model.t("assets.loading"), color = AirwaveColors.TextMuted)
            HoldingPhase.Failed -> {
                Text(model.t("assets.failed"), color = AirwaveColors.Danger)
            }
            HoldingPhase.Ready, HoldingPhase.Idle -> {
                snapshot.rows.forEach { row ->
                    TokenRow(row, onClick = { model.openTokenDetail(row.id) })
                }
            }
        }
    }
}

@Composable
internal fun HoldingsGuide(model: WalletModel) {
    val context = LocalContext.current
    Text(model.t("rpcGuide.title"), color = AirwaveColors.Text, style = MaterialTheme.typography.titleLarge)
    Text(model.t("rpcGuide.body"), color = AirwaveColors.TextMuted)
    TextButton(onClick = {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.helius.dev/")))
    }) {
        Text(model.t("rpcGuide.link"))
    }
    Row {
        TextButton(onClick = { model.skipHoldingsGuide() }) { Text(model.t("rpcGuide.skip")) }
        TextButton(onClick = { model.push(HomeDestination.Rpc) }) { Text(model.t("rpcGuide.set")) }
    }
}

@Composable
internal fun HoldingsSkipped(model: WalletModel) {
    Text(model.t("home.noAssets"), color = AirwaveColors.TextMuted)
    TextButton(onClick = { model.push(HomeDestination.Rpc) }) { Text(model.t("rpcGuide.set")) }
}

@Composable
private fun TokenRow(row: HoldingRow, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(AirwaveColors.Fill)
            .border(1.dp, AirwaveColors.Stroke, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        TrustSlot(row)
        TokenIcon(row.iconUrl, 40.dp)
        Column(Modifier.weight(1f)) {
            Text(
                row.name,
                color = AirwaveColors.Text,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                ScaledUiAmount.label(row.raw, row.decimals, row.scaledUiMultiplier) + " " + row.symbol,
                color = AirwaveColors.TextMuted,
                fontSize = 12.sp,
                maxLines = 1,
            )
        }
        Text(row.usdLabel, color = AirwaveColors.Text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Composable
private fun TrustSlot(row: HoldingRow) {
    val native = row.id == HoldingIds.NATIVE
    Box(Modifier.size(26.dp), contentAlignment = Alignment.Center) {
        if (native || row.verified) {
            HoldingShield(if (native) null else row.organicScore)
        }
    }
}

@Composable
internal fun HoldingShield(score: String?, size: Dp = 26.dp) {
    val scale = size.value / 26f
    val fill = lerp(AirwaveColors.BgElevated, AirwaveColors.Ok, 0.18f)
    val badgeFill = lerp(AirwaveColors.Bg, AirwaveColors.Ok, 0.16f)
    val badgeStroke = lerp(AirwaveColors.Stroke, AirwaveColors.Ok, 0.35f)
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .matchParentSize()
                .clip(RoundedCornerShape((7 * scale).dp))
                .background(fill),
        )
        Icon(
            painter = painterResource(R.drawable.ic_token_trust_verified),
            contentDescription = null,
            modifier = Modifier.size((16 * scale).dp),
            tint = Color.Unspecified,
        )
        if (!score.isNullOrBlank()) {
            Text(
                score,
                color = AirwaveColors.Ok,
                fontSize = (8 * scale).sp,
                fontWeight = FontWeight.Bold,
                lineHeight = (11 * scale).sp,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (2 * scale).dp, y = (2 * scale).dp)
                    .clip(RoundedCornerShape((4 * scale).dp))
                    .background(badgeFill)
                    .border(1.dp, badgeStroke, RoundedCornerShape((4 * scale).dp))
                    .padding(horizontal = (3 * scale).dp),
            )
        }
    }
}

@Composable
internal fun TokenIcon(url: String?, size: Dp) {
    var bitmap by remember(url) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(url) {
        bitmap = null
        if (url.isNullOrBlank() || !url.startsWith("https:")) return@LaunchedEffect
        bitmap = withContext(Dispatchers.IO) { TokenIconLoader.bitmap(url)?.asImageBitmap() }
    }
    Box(
        Modifier.size(size).clip(CircleShape).background(AirwaveColors.Bg),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!,
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
            )
        }
    }
}
