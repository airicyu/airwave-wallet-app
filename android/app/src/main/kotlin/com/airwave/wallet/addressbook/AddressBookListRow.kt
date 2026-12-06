/**
 * Draws one address-book card, its grip, and the rename and delete buttons.
 * The list screen owns the drag state and the file write.
 */
package com.airwave.wallet.addressbook

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.airwave.wallet.R
import com.airwave.wallet.session.WalletModel
import com.airwave.wallet.shell.HomeDestination
import com.airwave.wallet.theme.AirwaveColors
import com.airwave.wallet.ui.CopyIcon

@Composable
internal fun AddressBookRow(
    model: WalletModel,
    card: AddressCard,
    dragging: Boolean,
    dropBefore: Boolean,
    dropAfter: Boolean,
    onDelete: () -> Unit,
    onBounds: (Rect) -> Unit,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .zIndex(if (dragging) 1f else 0f)
            .padding(horizontal = 16.dp, vertical = 3.dp),
    ) {
        if (dropBefore) BookDropLine()
        Row(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(AirwaveColors.BgElevated)
                .border(1.dp, AirwaveColors.StrokeSoft, shape)
                .alpha(if (dragging) 0.55f else 1f)
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .onGloballyPositioned { onBounds(it.boundsInRoot()) },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BookGrip(model.t("addressCards.reorder"), onDragStart, onDrag, onDragEnd)
            Column(Modifier.weight(1f).padding(start = 8.dp)) {
                if (card.name.isNotBlank()) {
                    androidx.compose.material3.Text(
                        card.name,
                        color = AirwaveColors.Text,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    androidx.compose.material3.Text(
                        card.line(),
                        color = AirwaveColors.TextMuted,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                    )
                    if (card.address != null) {
                        CopyIcon(card.address, model.t("accounts.copy"), model.t("copy.copied"), size = 14.dp)
                    }
                }
            }
            BookSideButton(
                icon = R.drawable.ic_stroke_rename,
                description = model.t("accounts.rename"),
                tint = AirwaveColors.TextMuted,
                fill = AirwaveColors.Fill,
                bordered = true,
                onClick = {
                    model.addressBookEditId = card.id
                    model.push(HomeDestination.AddressBookRename)
                },
            )
            BookSideButton(
                icon = R.drawable.ic_stroke_trash,
                description = model.t("common.delete"),
                tint = Color.White,
                fill = AirwaveColors.Danger,
                bordered = false,
                onClick = onDelete,
                start = 6.dp,
            )
        }
        if (dropAfter) BookDropLine()
    }
}

@Composable
private fun BookSideButton(
    icon: Int,
    description: String,
    tint: Color,
    fill: Color,
    bordered: Boolean,
    onClick: () -> Unit,
    start: Dp = 0.dp,
) {
    Box(
        Modifier
            .padding(start = start)
            .size(28.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(fill)
            .then(if (bordered) Modifier.border(1.dp, AirwaveColors.Stroke, RoundedCornerShape(8.dp)) else Modifier)
            .clickable(onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
    }
}

@Composable
private fun BookDropLine() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .height(2.dp)
            .background(AirwaveColors.Accent),
    )
}

@Composable
private fun BookGrip(
    label: String,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit,
) {
    val topInRoot = remember { mutableFloatStateOf(0f) }
    androidx.compose.foundation.Canvas(
        Modifier
            .size(width = 28.dp, height = 44.dp)
            .semantics { contentDescription = label }
            .onGloballyPositioned { topInRoot.floatValue = it.boundsInRoot().top }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { onDragStart() },
                    onDragEnd = { onDragEnd() },
                    onDragCancel = { onDragEnd() },
                    onDrag = { change, _ ->
                        change.consume()
                        onDrag(topInRoot.floatValue + change.position.y)
                    },
                )
            },
    ) {
        val dot = 2.dp.toPx()
        val gapX = 5.dp.toPx()
        val gapY = 5.dp.toPx()
        val originX = (size.width - gapX) / 2f
        val originY = (size.height - gapY * 4) / 2f
        repeat(5) { row ->
            repeat(2) { col ->
                drawCircle(
                    color = AirwaveColors.TextMuted,
                    radius = dot,
                    center = androidx.compose.ui.geometry.Offset(originX + col * gapX, originY + row * gapY),
                )
            }
        }
    }
}
