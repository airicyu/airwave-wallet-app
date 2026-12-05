/**
 * Draws the centered title bar with a back control used by token detail and send.
 * It pops the home stack and does not choose another route.
 */
package com.airwave.wallet.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.airwave.wallet.session.WalletModel
import com.airwave.wallet.theme.AirwaveColors

@Composable
fun HomeBackBar(model: WalletModel, title: String, backEnabled: Boolean = true) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = { if (backEnabled) model.pop() },
            enabled = backEnabled,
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
