package io.oxyon.hub

import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

/**
 * Live XL1 reads from Oxyon's public API v1 (https://oxyon.io/api/xl1/v1/{net}/head). Read-only, no account.
 * Every view keeps source, network, timestamp and freshness (AGENTS.md); when the read fails the Hub falls back
 * to the archived observation and says so.
 */
data class Producer(val address: String, val blocks: Int)

data class Head(
    val network: String,        // "mainnet" | "sequence"
    val height: Long,
    val producer: String,       // 40-hex signing address of the block's producer
    val blockAtMs: Long,        // when the head block was produced
    val generatedAtMs: Long,    // when Oxyon's observer produced this answer
    val blocksLastHour: Int,
    val activeProducersLastHour: Int,
    val medianBlockMs: Long,
    val topLastHour: List<Producer>,
)

const val API_ORIGIN = "https://oxyon.io"
const val HEAD_SCHEMA = "oxyon.xl1.api.head.v1"
/** A head older than this is shown as stale (the chain makes a block every few seconds). */
const val STALE_AFTER_MS = 5 * 60_000L
val NETWORKS = listOf("mainnet", "sequence")

private val HEX40 = Regex("[0-9a-f]{40}")

/** Decodes one v1 head answer; throws on anything that is not a well-formed head for the asked network. */
internal fun decodeHead(body: JSONObject, expectNet: String): Head {
    val meta = body.getJSONObject("meta")
    require(meta.optString("schema") == HEAD_SCHEMA) { "not a v1 head answer" }
    val net = body.getString("net")
    require(net == expectNet && meta.getString("net") == net) { "network mismatch" }
    val head = body.getJSONObject("head")
    val producer = head.getString("producer").lowercase()
    require(HEX40.matches(producer)) { "producer address" }
    val height = head.getLong("n")
    require(height > 0)
    val producers = body.optJSONObject("producers")
    val last1h = producers?.optJSONArray("last1h")
    val top = buildList {
        if (last1h != null) for (i in 0 until last1h.length()) {
            val row = last1h.getJSONObject(i)
            val address = row.optString("producer").lowercase()
            if (HEX40.matches(address)) add(Producer(address, row.optInt("blocks")))
        }
    }.sortedByDescending { it.blocks }
    return Head(
        network = net, height = height, producer = producer,
        blockAtMs = head.optLong("epoch"), generatedAtMs = meta.optLong("generatedAt", body.optLong("generatedAt")),
        blocksLastHour = body.optJSONObject("pace")?.optInt("last1h") ?: 0,
        activeProducersLastHour = producers?.optInt("active1h") ?: top.size,
        medianBlockMs = body.optJSONObject("blockTime")?.optLong("medianMs") ?: 0,
        topLastHour = top,
    )
}

/** Blocking GET of one network's head. Call off the main thread. */
fun fetchHead(net: String): Head {
    require(net in NETWORKS)
    val connection = URL("$API_ORIGIN/api/xl1/v1/$net/head").openConnection() as HttpURLConnection
    connection.connectTimeout = 8000
    connection.readTimeout = 8000
    connection.setRequestProperty("Accept", "application/json")
    connection.setRequestProperty("User-Agent", "OxyonHub-Android")
    try {
        require(connection.responseCode == 200) { "HTTP ${connection.responseCode}" }
        val text = connection.inputStream.bufferedReader().use { it.readText() }
        return decodeHead(JSONObject(text), net)
    } finally {
        connection.disconnect()
    }
}

fun shortAddress(address: String) = address.take(4) + "…" + address.takeLast(4)

fun networkName(net: String) = net.replaceFirstChar { it.uppercaseChar() }

/** "12 s ago", "4 min ago", "3 h ago". */
fun ago(ms: Long, now: Long = System.currentTimeMillis()): String {
    val s = ((now - ms) / 1000).coerceAtLeast(0)
    return when {
        s < 90 -> "$s s ago"
        s < 90 * 60 -> "${s / 60} min ago"
        s < 48 * 3600 -> "${s / 3600} h ago"
        else -> "${s / 86400} days ago"
    }
}

/**
 * oxyon.io links with a query, built from checked parts only (companyUrl stays strict: no queries at all).
 * Block page: /xl1/chain/?block=N&net=… ; producer page: /xl1/producer/?a=<40 hex>&net=…
 */
fun blockUrl(net: String, height: Long): String? =
    if (net in NETWORKS && height > 0) "$API_ORIGIN/xl1/chain/?block=$height&net=$net" else null

fun producerUrl(net: String, address: String): String? =
    if (net in NETWORKS && HEX40.matches(address)) "$API_ORIGIN/xl1/producer/?a=$address&net=$net" else null
