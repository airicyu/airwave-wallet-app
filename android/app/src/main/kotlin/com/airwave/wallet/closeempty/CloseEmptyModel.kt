package com.airwave.wallet.closeempty

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.airwave.wallet.account.activeAccount
import com.airwave.wallet.session.WalletModel
import com.airwave.wallet.settings.RpcResolver
import com.airwave.wallet.vault.AccountKind
import com.airwave.wallet.vault.VaultAccounts
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.math.BigInteger

/**
 * In-memory close-empty list, checks, and unsigned transactions for the home session.
 * Lock and process death drop it. Nothing here is written to the vault.
 */
class CloseEmptySession {
    var rows by mutableStateOf<List<ClosableAccount>>(emptyList())
        internal set
    var ready by mutableStateOf(false)
        internal set
    var scanning by mutableStateOf(false)
        internal set
    var failed by mutableStateOf(false)
        internal set
    var selected by mutableStateOf<Set<String>>(emptySet())
        internal set
    var plan by mutableStateOf<ClosePlan?>(null)
        internal set
    var stale by mutableStateOf(false)
        internal set
    var busy by mutableStateOf(false)
        internal set
    var result by mutableStateOf<CloseResult?>(null)
        internal set

    fun clear() {
        rows = emptyList()
        ready = false
        scanning = false
        failed = false
        selected = emptySet()
        plan = null
        stale = false
        busy = false
        result = null
    }

    fun toggle(tokenAccount: String) {
        selected = if (tokenAccount in selected) selected - tokenAccount else selected + tokenAccount
    }

    fun toggleAll() {
        selected = if (selected.size == rows.size && rows.isNotEmpty()) emptySet() else rows.map { it.tokenAccount }.toSet()
    }

    internal fun replace(next: List<ClosableAccount>, scanFailed: Boolean) {
        val keep = selected.intersect(next.map { it.tokenAccount }.toSet())
        rows = next
        selected = keep
        ready = !scanFailed
        scanning = false
        failed = scanFailed
        plan = null
        stale = false
        result = null
    }

    internal fun store(next: ClosePlan) {
        plan = next
        stale = false
    }

    internal fun markStale() {
        stale = true
        busy = false
    }

    internal fun begin() {
        busy = true
        stale = false
    }

    internal fun finish(next: CloseResult) {
        plan = null
        busy = false
        result = next
    }
}

fun WalletModel.ensureCloseEmpty(): CloseEmptySession {
    if (closeEmpty == null) closeEmpty = CloseEmptySession()
    return closeEmpty!!
}

fun WalletModel.clearCloseEmpty() {
    closeEmpty?.clear()
}

fun WalletModel.refreshCloseEmpty() {
    val session = ensureCloseEmpty()
    session.markScanning()
    val owners = signingOwners()
    if (owners.isEmpty()) {
        session.replace(emptyList(), scanFailed = false)
        session.clear()
        return
    }
    val rpc = RpcResolver.endpointForCluster(settings.cluster, settings) ?: run {
        session.replace(emptyList(), scanFailed = true)
        return
    }
    val symbols = holdings.snapshot.rows.associate { it.id to it.symbol }.filterValues { it.isNotBlank() }
    val generation = ++closeEmptyGeneration
    viewModelScope.launch {
        val loaded = withContext(Dispatchers.IO) {
            val found = mutableListOf<ClosableAccount>()
            var any = false
            var allFailed = true
            for ((owner, label) in owners) {
                val rows = CloseEmptyScan.fetch(rpc, owner, label, symbols)
                if (rows != null) {
                    any = true
                    allFailed = false
                    found += rows
                }
            }
            if (!any && allFailed) null else found
        }
        if (generation != closeEmptyGeneration) return@launch
        if (loaded == null) session.replace(emptyList(), scanFailed = true) else session.replace(loaded, scanFailed = false)
    }
}

fun WalletModel.openCloseEmptyPick() {
    if (!ensureCloseEmpty().ready || ensureCloseEmpty().rows.isEmpty()) return
    push(com.airwave.wallet.shell.HomeDestination.CloseEmptyPick)
}

fun WalletModel.planCloseEmpty() {
    val session = ensureCloseEmpty()
    if (session.busy) return
    val chosen = session.rows.filter { it.tokenAccount in session.selected }
    if (chosen.isEmpty()) return
    val rpc = RpcResolver.endpointForCluster(settings.cluster, settings) ?: return
    val snapshot = settings.defaultPriorityFeeLamports
    val fee = CloseEmptyRun.priorityFee(snapshot)
    session.begin()
    viewModelScope.launch {
        val planned = withContext(Dispatchers.IO) { CloseEmptyRun.plan(rpc, chosen, fee, snapshot) }
        session.finishPlan(planned)
        if (planned != null) push(com.airwave.wallet.shell.HomeDestination.CloseEmptyConfirm)
    }
}

fun WalletModel.commitCloseEmpty() {
    val session = ensureCloseEmpty()
    val planned = session.plan ?: return
    if (!planned.simulated || session.busy) return
    val rpc = RpcResolver.endpointForCluster(settings.cluster, settings) ?: return
    session.begin()
    push(com.airwave.wallet.shell.HomeDestination.CloseEmptySending)
    viewModelScope.launch {
        val fresh = withContext(Dispatchers.IO) { CloseEmptyRun.fresh(rpc, planned, settings.defaultPriorityFeeLamports) }
        if (!fresh) {
            pop()
            session.markStale()
            return@launch
        }
        val signed = CloseEmptyRun.signAll(planned) { owner ->
            val row = accountRows.firstOrNull { it.address == owner && it.canSign() } ?: return@signAll null
            VaultAccounts.signingSeed(row, getApplication<Application>().resources)
        }
        if (signed == null) {
            pop()
            session.markStale()
            return@launch
        }
        val outcome = submitWave(rpc, planned, signed)
        session.finish(outcome)
        push(com.airwave.wallet.shell.HomeDestination.CloseEmptyResult)
    }
}

private suspend fun WalletModel.submitWave(rpc: String, planned: ClosePlan, signed: List<ByteArray>): CloseResult {
    val outcomes = coroutineScope {
        planned.txs.zip(signed).map { (tx, bytes) ->
            async(Dispatchers.IO) {
                val outcome = CloseEmptyRun.submitOne(rpc, bytes, tx.lastValidBlockHeight)
                outcome to tx.accounts.fold(BigInteger.ZERO) { acc, row -> acc.add(row.rentLamports) }
            }
        }.awaitAll()
    }
    var confirmed = 0
    var failed = 0
    var expired = 0
    var reclaimed = BigInteger.ZERO
    for ((outcome, rent) in outcomes) {
        when (outcome) {
            CloseEmptyRun.Outcome.Confirmed -> {
                confirmed += 1
                reclaimed = reclaimed.add(rent)
            }
            CloseEmptyRun.Outcome.Failed -> failed += 1
            CloseEmptyRun.Outcome.Expired -> expired += 1
        }
    }
    return CloseResult(confirmed, failed, expired, reclaimed)
}

private fun WalletModel.signingOwners(): List<Pair<String, String>> {
    val active = activeAccount() ?: return emptyList()
    val addresses = if (active.kind == AccountKind.Combined) active.members else listOf(active.address)
    val resources = getApplication<Application>().resources
    return addresses.mapNotNull { address ->
        val row = accountRows.firstOrNull { it.address == address && it.canSign() } ?: return@mapNotNull null
        val seed = VaultAccounts.signingSeed(row, resources) ?: return@mapNotNull null
        seed.fill(0)
        address to row.label
    }
}

private fun CloseEmptySession.markScanning() {
    scanning = true
    ready = false
}

private fun CloseEmptySession.finishPlan(planned: ClosePlan?) {
    busy = false
    if (planned == null) {
        stale = true
    } else {
        store(planned)
    }
}
