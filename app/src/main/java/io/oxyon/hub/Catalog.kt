package io.oxyon.hub

import android.content.Context
import org.json.JSONObject
import java.time.Instant

data class Entry(val id: String, val name: String, val category: String, val description: String,
                 val status: String, val path: String, val action: String)

data class Observation(val network: String, val height: Long, val date: String, val response: String)
data class Catalog(val entries: List<Entry>, val observation: Observation)

fun loadCatalog(context: Context): Catalog {
    fun asset(name: String) = context.assets.open(name).bufferedReader().use { JSONObject(it.readText()) }
    return decodeCatalog(asset("registry.json"), asset("head.json"))
}

internal fun decodeCatalog(registry: JSONObject, snapshot: JSONObject): Catalog {
    require(registry.getInt("version") == 1)
    val records = registry.getJSONArray("entries")
    val entries = buildList {
        for (index in 0 until records.length()) {
            val row = records.getJSONObject(index)
            if (row.getBoolean("enabled")) add(Entry(
                row.getString("id"), row.getString("name"), row.getString("category"),
                row.getString("description"), row.getString("status"), row.getString("path"), row.getString("action")
            ))
        }
    }
    val net = snapshot.getString("net")
    require(net in setOf("mainnet", "sequence") && net == snapshot.getJSONObject("meta").getString("net"))
    val height = snapshot.getJSONObject("head").getLong("n")
    val time = snapshot.getJSONObject("meta").getLong("generatedAt")
    val excerpt = JSONObject().put("net", snapshot.getString("net"))
        .put("head", JSONObject().put("n", height)).toString(2)
    return Catalog(entries, Observation(net.replaceFirstChar { it.uppercaseChar() }, height, Instant.ofEpochMilli(time).toString(), excerpt))
}

// Build a fixed-origin URI from a simple site path. No authority, escapes, or traversal.
fun companyUrl(path: String): String? {
    if (!Regex("/(?:[a-zA-Z0-9_-]+/)*(?:[a-zA-Z0-9_-]+(?:\\.html)?)?").matches(path)) return null
    return "https://oxyon.io" + path
}
