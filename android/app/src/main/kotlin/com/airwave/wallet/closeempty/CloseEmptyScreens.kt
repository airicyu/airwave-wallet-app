package com.airwave.wallet.closeempty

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airwave.wallet.R
import com.airwave.wallet.holdings.BaseUnits
import com.airwave.wallet.home.HomeBackBar
import com.airwave.wallet.session.WalletModel
import com.airwave.wallet.theme.AirwaveColors
import com.airwave.wallet.ui.SendAurora
import java.math.BigInteger

/**
 * Draws the Assets recycle control, the pick list, confirm, wait, and result.
 * It reads the home session and does not scan or sign.
 */
@Composable
fun CloseEmptyEntry(model: WalletModel) {
    val session = model.closeEmpty ?: return
    if (!session.ready || session.scanning) return
    val count = session.rows.size
    val live = count > 0
    val description = if (live) model.t("closeEmpty.reclaim") else model.t("closeEmpty.none")
    Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
        IconButton(
            onClick = { if (live) model.openCloseEmptyPick() },
            enabled = live,
            modifier = Modifier.alpha(if (live) 1f else 0.32f).semantics { contentDescription = description },
        ) {
            Icon(
                painterResource(R.drawable.ic_stroke_recycle),
                contentDescription = null,
                tint = Color(0xFF3DDC84),
                modifier = Modifier.size(22.dp),
            )
        }
        if (live) {
            Text(
                count.toString(),
                color = Color(0xFFD8FFE8),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.BottomEnd).background(Color(0xFF10261B), CircleShape).padding(horizontal = 3.dp),
            )
        }
    }
}

@Composable
fun CloseEmptyPickScreen(model: WalletModel) {
    val session = model.ensureCloseEmpty()
    val groups = CloseEmptyPack.groups(session.rows.filter { it.tokenAccount in session.selected }, CloseEmptyRun.priorityFee(model.settings.defaultPriorityFeeLamports))
    Column(Modifier.fillMaxSize().background(AirwaveColors.Bg)) {
        HomeBackBar(model, model.t("closeEmpty.pickTitle"))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            CheckRow(session.selected.size == session.rows.size && session.rows.isNotEmpty(), model.t("closeEmpty.selectAll"), null, null) {
                session.toggleAll()
            }
            val combined = session.rows.map { it.owner }.distinct().size > 1
            session.rows.groupBy { it.owner }.forEach { (_, rows) ->
                if (combined) {
                    val head = rows.first()
                    Text(head.ownerLabel + " · " + CloseEmptyScan.short(head.owner), color = AirwaveColors.Text, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 12.dp))
                }
                rows.forEach { row ->
                    CheckRow(row.tokenAccount in session.selected, row.symbol, CloseEmptyScan.short(row.tokenAccount), sol(row.rentLamports)) {
                        session.toggle(row.tokenAccount)
                    }
                }
            }
        }
        Column(Modifier.padding(12.dp)) {
            Text(
                fill(model, "closeEmpty.selected", session.selected.size, groups.size),
                color = AirwaveColors.TextMuted,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 13.sp,
            )
            Button(
                onClick = { model.planCloseEmpty() },
                enabled = session.selected.isNotEmpty() && !session.busy,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(model.t("closeEmpty.next")) }
        }
    }
}

@Composable
fun CloseEmptyConfirmScreen(model: WalletModel) {
    val session = model.ensureCloseEmpty()
    val plan = session.plan
    val rows = plan?.txs?.flatMap { it.accounts } ?: session.rows.filter { it.tokenAccount in session.selected }
    val rent = rows.fold(BigInteger.ZERO) { acc, row -> acc.add(row.rentLamports) }
    Column(Modifier.fillMaxSize().background(AirwaveColors.Bg)) {
        HomeBackBar(model, model.t("closeEmpty.confirmTitle"), backEnabled = !session.busy)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Text("+" + sol(rent) + " SOL", color = AirwaveColors.Ok, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            Text(fill(model, "closeEmpty.summary", rows.size, plan?.txs?.size ?: 0), color = AirwaveColors.TextMuted)
            if (session.stale) Text(model.t("closeEmpty.stale"), color = AirwaveColors.Danger, modifier = Modifier.padding(top = 8.dp))
            val unknown = model.t("closeEmpty.unknown")
            FeeLine(model.t("closeEmpty.fee"), plan, plan?.signatureLamports?.add(plan.priorityLamports), unknown, solSuffix = true)
            FeeLine(model.t("closeEmpty.signatureFee"), plan, plan?.signatureLamports, unknown, solSuffix = false)
            FeeLine(model.t("closeEmpty.priorityFee"), plan, plan?.priorityLamports, unknown, solSuffix = false)
            plan?.txs?.forEachIndexed { index, tx ->
                Text(fill(model, "closeEmpty.txGroup", tx.accounts.size, index = index + 1), color = AirwaveColors.TextMuted, modifier = Modifier.padding(top = 12.dp))
                tx.accounts.forEach { row ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(row.symbol, fontWeight = FontWeight.SemiBold, color = AirwaveColors.Text)
                        Text(CloseEmptyScan.short(row.tokenAccount), color = AirwaveColors.TextMuted, modifier = Modifier.weight(1f).padding(horizontal = 8.dp))
                        Text(sol(row.rentLamports), color = AirwaveColors.TextMuted)
                    }
                }
            }
        }
        Button(
            onClick = { model.commitCloseEmpty() },
            enabled = plan?.simulated == true && !session.busy,
            modifier = Modifier.fillMaxWidth().padding(12.dp),
        ) { Text(model.t("closeEmpty.confirm")) }
    }
}

@Composable
fun CloseEmptyWaitScreen(model: WalletModel) {
    Column(
        Modifier.fillMaxSize().background(AirwaveColors.Bg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        SendAurora()
        Text(
            model.t("closeEmpty.confirming"),
            color = AirwaveColors.Text,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 18.dp),
        )
        Text(
            model.t("closeEmpty.waiting"),
            color = AirwaveColors.TextMuted,
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
fun CloseEmptyResultScreen(model: WalletModel) {
    val result = model.ensureCloseEmpty().result
    Column(Modifier.fillMaxSize().background(AirwaveColors.Bg)) {
        HomeBackBar(model, model.t("closeEmpty.resultTitle"), backEnabled = false)
        Column(Modifier.weight(1f).padding(horizontal = 16.dp)) {
            Text("+" + sol(result?.reclaimedLamports ?: BigInteger.ZERO) + " SOL", color = AirwaveColors.Ok, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            Text(model.t("closeEmpty.txCount").replace("{m}", ((result?.confirmed ?: 0) + (result?.failed ?: 0) + (result?.expired ?: 0)).toString()), color = AirwaveColors.TextMuted)
            CountLine(model.t("closeEmpty.confirmed"), (result?.confirmed ?: 0).toString())
            CountLine(model.t("closeEmpty.failed"), (result?.failed ?: 0).toString())
            CountLine(model.t("closeEmpty.expired"), (result?.expired ?: 0).toString())
        }
        Button(
            onClick = {
                model.popToHome()
                model.refreshHoldings()
            },
            modifier = Modifier.fillMaxWidth().padding(12.dp),
        ) { Text(model.t("closeEmpty.done")) }
    }
}

@Composable
private fun CheckRow(on: Boolean, name: String, account: String?, rent: String?, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(16.dp).background(if (on) AirwaveColors.Accent else Color.Transparent, RoundedCornerShape(4.dp)).border(1.5.dp, if (on) AirwaveColors.Accent else AirwaveColors.TextMuted, RoundedCornerShape(4.dp)),
        )
        Text(name, color = AirwaveColors.Text, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 8.dp))
        if (account != null) Text(account, color = AirwaveColors.TextMuted, modifier = Modifier.weight(1f).padding(horizontal = 8.dp))
        if (rent != null) Text(rent, color = AirwaveColors.TextMuted)
    }
}

@Composable
private fun FeeLine(label: String, plan: ClosePlan?, lamports: BigInteger?, unknown: String, solSuffix: Boolean) {
    val value = when {
        plan == null || !plan.simulated || lamports == null -> unknown
        solSuffix -> sol(lamports) + " SOL"
        else -> sol(lamports)
    }
    CountLine(label, value)
}

@Composable
private fun CountLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = AirwaveColors.TextMuted)
        Text(value, color = AirwaveColors.Text)
    }
}

private fun sol(lamports: BigInteger): String = BaseUnits.formatBaseUnits(lamports, 9)

private fun fill(model: WalletModel, key: String, n: Int = 0, m: Int = 0, index: Int = 0): String =
    model.t(key).replace("{n}", n.toString()).replace("{m}", m.toString()).replace("{i}", index.toString())
