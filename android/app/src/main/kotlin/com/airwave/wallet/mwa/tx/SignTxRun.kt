package com.airwave.wallet.mwa.tx

import com.airwave.wallet.holdings.BaseUnits
import com.airwave.wallet.holdings.HoldingIds
import com.airwave.wallet.holdings.HoldingsHttp
import com.airwave.wallet.holdings.JupiterMintMeta
import com.airwave.wallet.holdings.ScaledUiAmount
import com.airwave.wallet.holdings.ScaledUiMints
import com.airwave.wallet.settings.AirwaveSettings
import com.airwave.wallet.settings.Cluster
import com.airwave.wallet.settings.RpcResolver
import com.airwave.wallet.vault.BurnerKeys
import java.math.BigInteger
import java.net.URLEncoder

/**
 * Runs one sign-transaction simulation against the wallet cluster and the other of mainnet and devnet.
 * It keeps the working bytes in memory and does not submit.
 */
object SignTxRun {
    fun load(
        original: ByteArray,
        settings: AirwaveSettings,
        signer: String?,
        userLimit: Long?,
        userPrice: Long?,
        userPriority: BigInteger?,
    ): Pair<ByteArray, SignTxUi> {
        val cluster = settings.cluster
        val devnetStrip = cluster == Cluster.Devnet
        val budget = SignTxWire.inspect(original)
        val walletRpc = RpcResolver.endpointForCluster(cluster, settings)
        val other = if (cluster == Cluster.Devnet) Cluster.Mainnet else Cluster.Devnet
        val otherRpc = RpcResolver.endpointForCluster(other, settings)
        val blockhash = budget?.blockhash
        if (budget != null && blockhash != null && walletRpc != null && otherRpc != null) {
            val here = SignTxRpc.blockhashValid(walletRpc, blockhash)
            val there = SignTxRpc.blockhashValid(otherRpc, blockhash)
            if (here == false && there == true) {
                val prepared = SignTxPlan.prepare(original, settings.defaultCuPrice, null, userLimit, userPrice, userPriority, priorityDefault(settings))
                val bytes = prepared?.bytes ?: original
                return bytes to mismatch(devnetStrip, cluster, other)
            }
        }
        var measured: Long? = null
        if (budget != null && !budget.signed && budget.version != TxVersion.V1 && budget.cuLimit == null && userLimit == null && walletRpc != null) {
            val probe = SignTxWire.writeBudget(original, SignTxMath.CU_LIMIT_MAX, 0, null)
            if (probe != null) measured = SignTxRpc.simulate(walletRpc, probe)?.unitsConsumed
        }
        val prepared = SignTxPlan.prepare(
            original,
            settings.defaultCuPrice,
            measured,
            userLimit,
            userPrice,
            userPriority,
            priorityDefault(settings),
        )
            ?: return original to failed(devnetStrip, "TX_UNPARSEABLE", emptyList(), null)
        val sim = if (walletRpc == null) null else SignTxRpc.simulate(walletRpc, prepared.bytes)
        val loaded = SignTxLookups.resolve(prepared.bytes, sim, walletRpc)
        val ui = if (sim == null) {
            failed(devnetStrip, "SIM_RPC", prepared, loaded)
        } else if (sim.err != null) {
            failedOnChain(devnetStrip, sim, prepared, loaded)
        } else {
            success(devnetStrip, prepared, sim, signer, settings, loaded)
        }
        return prepared.bytes to ui
    }

    private fun mismatch(devnetStrip: Boolean, wallet: Cluster, other: Cluster): SignTxUi =
        SignTxUi(
            loading = false,
            mismatch = wallet.name + ":" + other.name,
            devnetStrip = devnetStrip,
            failureTitle = false,
            failureReason = null,
            deltas = emptyList(),
            feeTotal = null,
            signatureFee = null,
            priorityFee = null,
            cuLimit = "",
            secondField = "",
            v1 = false,
            editable = false,
            cuWriteError = false,
            instructions = emptyList(),
        )

    private fun failedOnChain(devnetStrip: Boolean, sim: TxSimulation, prepared: SignTxPrepared, loaded: List<String>): SignTxUi =
        base(devnetStrip, prepared, loaded).copy(
            failureTitle = true,
            failureReason = SignTxFail.shortReason(sim.logs, SignTxFail.compact(sim.err)),
            failSnapshot = SignTxFail.snapshot(SignTxFail.pretty(sim.err), sim.logs),
            deltas = emptyList(),
        )

    private fun failed(devnetStrip: Boolean, reason: String, prepared: SignTxPrepared, loaded: List<String>): SignTxUi =
        base(devnetStrip, prepared, loaded).copy(failureTitle = true, failureReason = reason, deltas = emptyList())

    private fun failed(devnetStrip: Boolean, reason: String, instructions: List<String>, prepared: SignTxPrepared?): SignTxUi =
        SignTxUi(false, null, devnetStrip, true, reason, emptyList(), null, null, null, "", "", false, false, false, instructions)

    private fun success(
        devnetStrip: Boolean,
        prepared: SignTxPrepared,
        sim: TxSimulation,
        signer: String?,
        settings: AirwaveSettings,
        loaded: List<String>,
    ): SignTxUi {
        val rows = labelTokens(deltas(prepared.bytes, sim, signer), settings)
        return base(devnetStrip, prepared, loaded).copy(deltas = rows)
    }

    private fun base(devnetStrip: Boolean, prepared: SignTxPrepared, loaded: List<String>): SignTxUi {
        val priority = prepared.priorityLamports
        val total = if (priority == null) null else prepared.signatureLamports.add(priority)
        val second = if (prepared.version == TxVersion.V1) priority?.toString().orEmpty() else prepared.cuPrice?.toString().orEmpty()
        return SignTxUi(
            loading = false,
            mismatch = null,
            devnetStrip = devnetStrip,
            failureTitle = false,
            failureReason = null,
            deltas = emptyList(),
            feeTotal = total,
            signatureFee = prepared.signatureLamports,
            priorityFee = priority,
            cuLimit = prepared.cuLimit?.toString().orEmpty(),
            secondField = second,
            v1 = prepared.version == TxVersion.V1,
            editable = prepared.editable,
            cuWriteError = prepared.cuWriteError,
            instructions = SignTxWire.inspect(prepared.bytes)?.instructionPrograms ?: emptyList(),
            loadedAddresses = loaded,
        )
    }

    private fun deltas(bytes: ByteArray, sim: TxSimulation, signer: String?): List<SignTxDelta> {
        val rows = mutableListOf<SignTxDelta>()
        val keys = SignTxWire.inspect(bytes)?.accountKeys.orEmpty()
        val index = if (signer.isNullOrBlank()) 0 else keys.indexOf(signer).let { if (it < 0) 0 else it }
        val pre = sim.preBalances
        val post = sim.postBalances
        if (pre != null && post != null && index < pre.size && index < post.size) {
            val change = post[index].subtract(pre[index])
            if (change.signum() != 0) {
                rows += SignTxDelta("SOL", "", change.abs().toString(), 9, "SOL", change.signum() > 0)
            }
        }
        val ownedPre = sums(sim.preTokens, signer)
        val ownedPost = sums(sim.postTokens, signer)
        (ownedPre.keys + ownedPost.keys).distinct().forEach { mint ->
            val before = ownedPre[mint]
            val after = ownedPost[mint]
            val change = (after?.first ?: BigInteger.ZERO).subtract(before?.first ?: BigInteger.ZERO)
            if (change.signum() == 0) return@forEach
            val decimals = after?.second ?: before?.second ?: 0
            val short = BurnerKeys.short(mint)
            rows += SignTxDelta(short, mint, change.abs().toString(), decimals, short, change.signum() > 0)
        }
        return rows
    }

    private fun sums(rows: List<SimTokenBalance>, signer: String?): Map<String, Pair<BigInteger, Int>> {
        if (signer.isNullOrBlank()) return emptyMap()
        val map = linkedMapOf<String, Pair<BigInteger, Int>>()
        rows.filter { it.owner == signer }.forEach { row ->
            val current = map[row.mint]
            val next = (current?.first ?: BigInteger.ZERO).add(row.amount)
            map[row.mint] = next to row.decimals
        }
        return map
    }

    private fun labelTokens(rows: List<SignTxDelta>, settings: AirwaveSettings): List<SignTxDelta> {
        val mints = rows.map { it.mint }.filter { it.isNotEmpty() }.distinct()
        val lookup = (mints + HoldingIds.WRAPPED).distinct()
        val hits = if (settings.cluster == Cluster.Mainnet) jupiter(lookup, settings) else null
        val solIcon = hits?.get(HoldingIds.WRAPPED)?.iconUrl
        val endpoint = RpcResolver.endpointForCluster(settings.cluster, settings)
        val multipliers = if (endpoint == null || mints.isEmpty()) emptyMap() else ScaledUiMints.load(endpoint, mints)
        return rows.map { row ->
            val named = if (row.mint.isEmpty()) {
                row.copy(iconUrl = solIcon)
            } else {
                val hit = hits?.get(row.mint)
                if (hit == null) {
                    row
                } else {
                    val short = BurnerKeys.short(row.mint)
                    val symbol = hit.symbol.ifEmpty { short }
                    val score = hit.organicScore?.let { BaseUnits.organicScoreLabel(it) }
                    row.copy(
                        name = symbol,
                        symbol = symbol,
                        verified = hit.verified,
                        organicScore = score,
                        iconUrl = hit.iconUrl,
                    )
                }
            }
            val multiplier = multipliers[named.mint] ?: return@map named
            val magnitude = ScaledUiAmount.formatMagnitude(BigInteger(named.raw), named.decimals, multiplier)
            named.copy(amountLabel = magnitude)
        }
    }

    private fun jupiter(mints: List<String>, settings: AirwaveSettings): Map<String, JupiterMintMeta.Hit>? {
        val key = settings.jupiterApiKey.trim()
        val headers = if (key.isEmpty()) emptyMap() else mapOf("x-api-key" to key)
        val query = mints.joinToString(",") { URLEncoder.encode(it, "UTF-8") }
        val body = HoldingsHttp.get("https://api.jup.ag/tokens/v2/search?query=$query", headers) ?: return null
        return JupiterMintMeta.hits(body)
    }

    private fun priorityDefault(settings: AirwaveSettings): BigInteger =
        settings.defaultPriorityFeeLamports.toBigIntegerOrNull() ?: SignTxMath.V1_DEFAULT_PRIORITY
}
