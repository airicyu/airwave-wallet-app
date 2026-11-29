/**
 * Draws the address-book list, add page, and rename page.
 * The book file is updated only through AddressBookOps.
 */
package com.airwave.wallet.addressbook

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.airwave.wallet.home.HomeBackBar
import com.airwave.wallet.home.TokenSendRules
import com.airwave.wallet.session.WalletModel
import com.airwave.wallet.shell.HomeDestination
import com.airwave.wallet.theme.AirwaveColors
import com.airwave.wallet.ui.CopyIcon
import com.airwave.wallet.vault.BurnerKeys

@Composable
internal fun AddressBookListScreen(model: WalletModel) {
    val book = model.addressBook
    var pendingDelete by remember { mutableStateOf<AddressCard?>(null) }
    Column(Modifier.fillMaxSize().background(AirwaveColors.Bg)) {
        Box(Modifier.fillMaxWidth()) {
            HomeBackBar(model, model.t("menu.addressBook"))
            if (book is AddressBookFile.Cards) {
                IconButton(
                    onClick = { model.push(HomeDestination.AddressBookAdd) },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .semantics { contentDescription = model.t("common.add") },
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
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    book.cards.forEach { card ->
                        AddressBookRow(model, card) { pendingDelete = card }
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
private fun AddressBookRow(model: WalletModel, card: AddressCard, onDelete: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(card.name, color = AirwaveColors.Text, fontSize = 15.sp)
            Text(BurnerKeys.short(card.address), color = AirwaveColors.TextMuted, fontSize = 13.sp)
        }
        CopyIcon(card.address, model.t("accounts.copy"), model.t("copy.copied"))
        IconButton(
            onClick = {
                model.addressBookEditId = card.id
                model.push(HomeDestination.AddressBookRename)
            },
            modifier = Modifier.semantics { contentDescription = model.t("accounts.rename") },
        ) {
            Icon(painterResource(R.drawable.ic_stroke_rename), null, tint = AirwaveColors.TextMuted, modifier = Modifier.size(18.dp))
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier.semantics { contentDescription = model.t("common.delete") },
        ) {
            Icon(painterResource(R.drawable.ic_stroke_trash), null, tint = AirwaveColors.Danger, modifier = Modifier.size(18.dp))
        }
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
            Column(Modifier.verticalScroll(rememberScrollState())) {
                book.cards.forEach { card ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onPick(card.address) }
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(8.dp).background(AirwaveColors.TextMuted, CircleShape))
                        Column(Modifier.padding(start = 12.dp)) {
                            Text(card.name, color = AirwaveColors.Text, fontSize = 15.sp)
                            Text(BurnerKeys.short(card.address), color = AirwaveColors.TextMuted, fontSize = 13.sp)
                        }
                    }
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
