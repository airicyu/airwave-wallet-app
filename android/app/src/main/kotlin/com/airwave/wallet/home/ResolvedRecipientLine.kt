package com.airwave.wallet.home

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airwave.wallet.R
import com.airwave.wallet.session.WalletModel
import com.airwave.wallet.session.matchesBook
import com.airwave.wallet.theme.AirwaveColors
import com.airwave.wallet.ui.CopyIcon
import com.airwave.wallet.vault.BurnerKeys

/**
 * Draws the line under the send recipient: label, optional book mark, and the short address.
 * It does not resolve names. The session already chose the address.
 */
@Composable
fun ResolvedRecipientLine(model: WalletModel) {
    val pill = model.sendPill
    Row(
        Modifier.padding(top = 16.dp).heightIn(min = 28.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(model.t("send.resolvedTarget"), color = AirwaveColors.TextMuted, fontSize = 13.sp)
        Spacer(Modifier.width(14.dp))
        if (model.matchesBook()) {
            Icon(
                painterResource(R.drawable.ic_stroke_book),
                contentDescription = model.t("addressCards.pick"),
                tint = AirwaveColors.Accent,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(6.dp))
        }
        if (pill == null) {
            Text("-", color = AirwaveColors.TextMuted, fontSize = 13.sp)
        } else {
            val context = LocalContext.current
            Row(
                Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xFFD7E9F8))
                    .semantics { contentDescription = pill }
                    .clickable {
                        val clipboard = context.getSystemService(ClipboardManager::class.java)
                        clipboard?.setPrimaryClip(ClipData.newPlainText("address", pill))
                    }
                    .padding(horizontal = 10.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(BurnerKeys.short(pill), color = Color(0xFF16324D), fontSize = 12.sp)
                CopyIcon(pill, model.t("accounts.copy"), model.t("copy.copied"), size = 16.dp, idleTint = Color(0xFF16324D))
            }
        }
    }
}
