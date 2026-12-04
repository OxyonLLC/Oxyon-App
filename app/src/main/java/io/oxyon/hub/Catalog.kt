package io.oxyon.hub

import android.content.Context
import org.json.JSONObject
import java.time.Instant

/** A product, service or project in Explore (registry.json, built by tools/catalog.mjs from the website registry).
 *  android = its app package (Open when installed); play = its Google Play listing; announced=false = only shown
 *  when that app is already installed. New products are a row in the registry, not a code change. */
data class Entry(val id: String, val name: String, val category: String, val description: String,
                 val status: String, val path: String, val action: String,
                 val android: String? = null, val play: String? = null, val announced: Boolean = true)

private val PACKAGE = Regex("[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)+")
/** A Play listing URL for a checked package name, or null. */
fun playUrl(pkg: String?): String? = pkg?.takeIf { PACKAGE.matches(it) }?.let { "https://play.google.com/store/apps/details?id=$it" }
// Public listing destinations reviewed alongside the catalog. A beta may have only a product page.
private val reviewedPlayPackages = setOf("io.oxyon.wallet")
internal fun reviewedListing(pkg: String?) = playUrl(pkg?.takeIf { it in reviewedPlayPackages })
internal val reviewedPlayUrls = reviewedPlayPackages.mapNotNull(::playUrl).toSet()

fun validPackage(pkg: String?): String? = pkg?.takeIf { PACKAGE.matches(it) }

data class Observation(val network: String, val height: Long, val date: String, val response: String)
/** generatedAt = when the catalog's feed was generated (0 for a bundle built before feeds); a newer feed replaces it. */
data class Catalog(val entries: List<Entry>, val observation: Observation, val generatedAt: Long = 0)

fun loadCatalog(context: Context): Catalog {
    fun asset(name: String) = context.assets.open(name).bufferedReader().use { JSONObject(it.readText()) }
    return decodeCatalog(asset("registry.json"), asset("head.json"))
}

internal fun decodeCatalog(registry: JSONObject, snapshot: JSONObject): Catalog {
    require(registry.getInt("version") in 1..2)
    val records = registry.getJSONArray("entries")
    val entries = buildList {
        for (index in 0 until records.length()) {
            val row = records.getJSONObject(index)
            if (row.getBoolean("enabled")) add(Entry(
                row.getString("id"), row.getString("name"), row.getString("category"),
                row.getString("description"), row.getString("status"), row.getString("path"), row.getString("action"),
                validPackage(row.optString("android").ifEmpty { null }), validPackage(row.optString("play").ifEmpty { null }),
                row.optBoolean("announced", true)
            ))
        }
    }
    val net = snapshot.getString("net")
    require(net in setOf("mainnet", "sequence") && net == snapshot.getJSONObject("meta").getString("net"))
    val height = snapshot.getJSONObject("head").getLong("n")
    val time = snapshot.getJSONObject("meta").getLong("generatedAt")
    val excerpt = JSONObject().put("net", snapshot.getString("net"))
        .put("head", JSONObject().put("n", height)).toString(2)
    return Catalog(entries, Observation(net.replaceFirstChar { it.uppercaseChar() }, height, Instant.ofEpochMilli(time).toString(), excerpt),
        registry.optLong("generatedAt", 0))
}

// Build a fixed-origin URI from a simple site path. No authority, escapes, or traversal.
fun companyUrl(path: String): String? {
    if (!Regex("/(?:[a-zA-Z0-9_-]+/)*(?:[a-zA-Z0-9_-]+(?:\\.html)?)?").matches(path)) return null
    return "https://oxyon.io" + path
}
