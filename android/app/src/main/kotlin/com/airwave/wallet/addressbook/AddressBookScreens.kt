/**
 * Draws the address-book list, add page, and rename page.
 * The book file is updated only through AddressBookOps.
 */
package com.airwave.wallet.addressbook

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.airwave.wallet.R
import com.airwave.wallet.home.HomeBackBar
import com.airwave.wallet.home.PickCard
import com.airwave.wallet.home.TokenSendRules
import com.airwave.wallet.session.WalletModel
import com.airwave.wallet.shell.HomeDestination
import com.airwave.wallet.theme.AirwaveColors
import com.airwave.wallet.vault.BurnerKeys

@Composable
internal fun AddressBookListScreen(model: WalletModel) {
    val book = model.addressBook
    var pendingDelete by remember { mutableStateOf<AddressCard?>(null) }
    var draggingId by remember { mutableStateOf<String?>(null) }
    var dropLine by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    val cardBounds = remember { mutableStateMapOf<String, Rect>() }
    var listBounds by remember { mutableStateOf<Rect?>(null) }
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    DisposableEffect(Unit) {
        onDispose {
            draggingId = null
            dropLine = null
        }
    }
    Column(Modifier.fillMaxSize().background(AirwaveColors.Bg)) {
        Box(Modifier.fillMaxWidth()) {
            HomeBackBar(model, model.t("menu.addressBook"))
            IconButton(
                onClick = { model.menuOpen = true },
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .semantics { contentDescription = model.t("menu.menu") },
            ) {
                Icon(painterResource(R.drawable.ic_kebab), null, tint = AirwaveColors.Text)
            }
        }
        if (book is AddressBookFile.Cards) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    model.t("menu.addressBook"),
                    color = AirwaveColors.Text,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, AirwaveColors.Accent, RoundedCornerShape(10.dp))
                        .clickable { model.push(HomeDestination.AddressBookAdd) }
                        .semantics { contentDescription = model.t("common.add") },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(painterResource(R.drawable.ic_stroke_plus), null, tint = AirwaveColors.Accent)
                }
            }
        }
        when (book) {
            is AddressBookFile.Unreadable -> Text(
                model.t("addressCards.unreadable"),
                color = AirwaveColors.TextMuted,
                modifier = Modifier.padding(20.dp),
            )
            is AddressBookFile.Cards -> if (book.cards.isEmpty()) {
                Text(
                    model.t("addressCards.empty"),
                    color = AirwaveColors.TextMuted,
                    modifier = Modifier.padding(20.dp),
                )
            } else {
                Column(
                    Modifier
                        .verticalScroll(scroll, enabled = draggingId == null)
                        .onGloballyPositioned { listBounds = it.boundsInRoot() },
                ) {
                    book.cards.forEach { card ->
                        val dragging = draggingId == card.id
                        AddressBookRow(
                            model = model,
                            card = card,
                            dragging = dragging,
                            dropBefore = dropLine?.first == card.id && dropLine?.second == true,
                            dropAfter = dropLine?.first == card.id && dropLine?.second == false,
                            onDelete = { pendingDelete = card },
                            onBounds = { cardBounds[card.id] = it },
                            onDragStart = { draggingId = card.id },
                            onDrag = { rootY ->
                                val view = listBounds
                                if (view != null) {
                                    val margin = 72f
                                    val step = when {
                                        rootY < view.top + margin -> -28f
                                        rootY > view.bottom - margin -> 28f
                                        else -> 0f
                                    }
                                    if (step != 0f) scope.launch { scroll.scrollBy(step) }
                                }
                                dropLine = cardBounds.entries.firstOrNull { (_, rect) ->
                                    rootY >= rect.top && rootY < rect.bottom
                                }?.let { (id, rect) -> id to (rootY < rect.top + rect.height / 2f) }
                            },
                            onDragEnd = {
                                val line = dropLine
                                val id = draggingId
                                draggingId = null
                                dropLine = null
                                if (id == null || line == null) return@AddressBookRow
                                val next = book.cards.map { it.id }.filter { it != id }.toMutableList()
                                var index = next.indexOf(line.first)
                                if (index < 0) return@AddressBookRow
                                if (!line.second) index += 1
                                next.add(index, id)
                                model.reorderAddressCards(next)
                            },
                        )
                    }
                }
            }
        }
    }
    val deleting = pendingDelete
    if (deleting != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(model.t("addressCards.deleteTitle")) },
            text = { Text(BurnerKeys.short(deleting.address)) },
            confirmButton = {
                TextButton(onClick = {
                    pendingDelete = null
                    model.removeAddressCard(deleting.id)
                }) { Text(model.t("common.delete"), color = AirwaveColors.Danger) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text(model.t("common.cancel")) }
            },
        )
    }
}

@Composable
internal fun AddressBookAddScreen(model: WalletModel) {
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val trimmed = address.trim()
    val valid = TokenSendRules.isPubkey(trimmed)
    val invalidVisible = trimmed.isNotEmpty() && !valid
    Column(Modifier.fillMaxSize().background(AirwaveColors.Bg)) {
        HomeBackBar(model, model.t("addressCards.add"))
        Column(Modifier.padding(horizontal = 20.dp).weight(1f)) {
            FieldLabel(model.t("addressCards.name"))
            BookField(name, model.t("common.optional")) { name = it.take(AddressBookRules.NAME_MAX) }
            FieldLabel(model.t("addressCards.address"))
            BookField(address, "") {
                address = it
                error = null
            }
            val message = error ?: if (invalidVisible) "addressCards.invalid" else null
            if (message != null) {
                Text(model.t(message), color = AirwaveColors.Danger, modifier = Modifier.padding(top = 8.dp))
            }
        }
        Text(
            model.t("addressCards.add"),
            color = if (valid && error == null) AirwaveColors.Bg else AirwaveColors.TextDim,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .background(
                    if (valid && error == null) AirwaveColors.Accent else AirwaveColors.Fill,
                    RoundedCornerShape(12.dp),
                )
                .clickable(enabled = valid && error == null) {
                    val rejected = model.addAddressCard(name, address)
                    if (rejected == null) model.pop() else error = rejected
                }
                .padding(vertical = 14.dp),
        )
    }
}

@Composable
internal fun AddressBookRenameScreen(model: WalletModel) {
    val id = model.addressBookEditId
    val card = (model.addressBook as? AddressBookFile.Cards)?.cards?.firstOrNull { it.id == id }
    var name by remember(card?.id) { mutableStateOf(card?.name.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().background(AirwaveColors.Bg)) {
        HomeBackBar(model, model.t("accounts.rename"))
        Column(Modifier.padding(horizontal = 20.dp).weight(1f)) {
            if (card == null) {
                Text(model.t("addressCards.notFound"), color = AirwaveColors.Danger)
            } else {
                Text(BurnerKeys.short(card.address), color = AirwaveColors.TextMuted, fontSize = 13.sp)
                FieldLabel(model.t("addressCards.name"))
                BookField(name, model.t("common.optional")) { name = it.take(AddressBookRules.NAME_MAX) }
                if (error != null) {
                    Text(model.t(error!!), color = AirwaveColors.Danger, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
        if (card != null) {
            Text(
                model.t("common.confirm"),
                color = AirwaveColors.Bg,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .background(AirwaveColors.Accent, RoundedCornerShape(12.dp))
                    .clickable {
                        val rejected = model.renameAddressCard(card.id, name)
                        if (rejected == null) model.pop() else error = rejected
                    }
                    .padding(vertical = 14.dp),
            )
        }
    }
}

@Composable
internal fun AddressBookPickRows(model: WalletModel, onPick: (String) -> Unit) {
    when (val book = model.addressBook) {
        is AddressBookFile.Unreadable -> Text(
            model.t("addressCards.unreadable"),
            color = AirwaveColors.TextMuted,
            modifier = Modifier.padding(20.dp),
        )
        is AddressBookFile.Cards -> if (book.cards.isEmpty()) {
            Text(
                model.t("addressCards.empty"),
                color = AirwaveColors.TextMuted,
                modifier = Modifier.padding(20.dp),
            )
        } else {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp)) {
                book.cards.forEach { card ->
                    PickCard(
                        label = card.name.ifBlank { BurnerKeys.short(card.address) },
                        address = card.address,
                        mark = R.drawable.ic_stroke_book to Color(0xFF6CB4E8),
                        onClick = { onPick(card.address) },
                    )
                }
            }
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(text, color = AirwaveColors.TextMuted, fontSize = 13.sp, modifier = Modifier.padding(top = 16.dp, bottom = 6.dp))
}

@Composable
private fun BookField(value: String, placeholder: String, onChange: (String) -> Unit) {
    BasicTextField(
        value = value,
        onValueChange = onChange,
        textStyle = TextStyle(color = AirwaveColors.Text, fontSize = 16.sp),
        cursorBrush = SolidColor(AirwaveColors.Accent),
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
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
