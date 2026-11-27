package io.oxyon.hub

import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

/**
 * Live catalog (Sprint 003). The Hub reads Oxyon's PUBLIC capability feed so a newly approved product appears
 * without an app release. The feed is untrusted data:
 *  - one fixed https origin and path, no redirects, a size cap, timeouts;
 *  - strict validation: schema + version, every entry checked (oxyon.io paths only via companyUrl, package names
 *    checked, text bounded), the whole feed refused if too many entries are bad;
 *  - it can only ADD public, announced entries. It cannot hide the bundle's unannounced (installed-only) apps, add
 *    new ones, run code, or grant anything: opening and launching stay limited to what the app already allows
 *    (oxyon.io links, and packages declared in the manifest's <queries>);
 *  - last-known-good: a feed replaces the current one only if it is valid and newer (or an explicit rollback);
 *  - offline or failing: the cached feed, else the bundled registry, exactly as before.
 */
const val REGISTRY_URL = "$API_ORIGIN/app/registry.v2.json"
const val REGISTRY_SCHEMA = "oxyon.app.registry.v2"
const val REGISTRY_MAX_BYTES = 256 * 1024
const val REGISTRY_MAX_ENTRIES = 200
/** At most one network refresh per this interval (bounded refresh). */
const val REGISTRY_REFRESH_MS = 6 * 3600_000L
private const val TEXT_MAX = 500

data class Feed(val generatedAt: Long, val entries: List<Entry>, val rollback: Boolean)

/** One feed entry, or null if any field is missing, oversized or unsafe. */
internal fun decodeFeedEntry(row: JSONObject?): Entry? {
    if (row == null) return null
    fun text(key: String): String? = row.optString(key).takeIf { it.isNotBlank() && it.length <= TEXT_MAX }
    val id = text("id")?.takeIf { Regex("[a-z0-9][a-z0-9-]{0,63}").matches(it) } ?: return null
    val path = text("path")?.takeIf { companyUrl(it) != null } ?: return null
    if (!row.optBoolean("enabled", false)) return null
    if (!row.optBoolean("announced", false)) return null // the public feed never carries hidden entries
    val android = row.optString("android").ifEmpty { null }
    val play = row.optString("play").ifEmpty { null }
    if ((android != null && validPackage(android) == null) || (play != null && validPackage(play) == null)) return null
    return Entry(id, text("name") ?: return null, text("category") ?: return null, text("description") ?: return null,
        text("status") ?: return null, path, text("action") ?: return null, android, play, announced = true)
}

/** The whole feed, or null if it is not a valid, compatible v2 feed. Never partially trusted. */
internal fun decodeFeed(body: String): Feed? = runCatching {
    require(body.length <= REGISTRY_MAX_BYTES)
    val root = JSONObject(body)
    require(root.optInt("version") == 2 && root.optString("schema") == REGISTRY_SCHEMA) { "unknown version" }
    val generatedAt = root.getLong("generatedAt")
    require(generatedAt > 0)
    val rows = root.getJSONArray("entries")
    require(rows.length() in 1..REGISTRY_MAX_ENTRIES)
    val entries = (0 until rows.length()).mapNotNull { decodeFeedEntry(rows.optJSONObject(it)) }
    require(entries.size * 4 >= rows.length() * 3) { "too many invalid entries" } // at least 75% must be valid
    require(entries.map { it.id }.toSet().size == entries.size) { "duplicate ids" }
    Feed(generatedAt, entries, root.optBoolean("rollback", false))
}.getOrNull()

/** Last-known-good rule: take a feed only if it is newer than what we have, or an explicit rollback. */
internal fun accepts(currentGeneratedAt: Long, feed: Feed): Boolean = feed.generatedAt > currentGeneratedAt || feed.rollback

/** The catalog shown: the feed's public entries, plus the bundle's installed-only apps the feed cannot contain. */
internal fun merged(bundled: Catalog, feed: Feed): Catalog {
    val local = bundled.entries.filter { !it.announced && feed.entries.none { e -> e.id == it.id } }
    return bundled.copy(entries = feed.entries + local, generatedAt = feed.generatedAt)
}

/** Blocking GET of the feed text: fixed URL, https only, no redirects, size-capped. Call off the main thread. */
fun fetchFeedText(): String {
    val connection = URL(REGISTRY_URL).openConnection() as HttpURLConnection
    connection.instanceFollowRedirects = false
    connection.connectTimeout = 8000
    connection.readTimeout = 8000
    connection.setRequestProperty("Accept", "application/json")
    connection.setRequestProperty("User-Agent", "OxyonHub-Android")
    try {
        require(connection.responseCode == 200) { "HTTP ${connection.responseCode}" }
        require(connection.url.host == "oxyon.io" && connection.url.protocol == "https") { "unexpected origin" }
        val bytes = connection.inputStream.use { input ->
            val out = java.io.ByteArrayOutputStream()
            val buf = ByteArray(8192)
            while (true) {
                val n = input.read(buf); if (n < 0) break
                out.write(buf, 0, n); require(out.size() <= REGISTRY_MAX_BYTES) { "feed too large" }
            }
            out.toByteArray()
        }
        return String(bytes, Charsets.UTF_8)
    } finally {
        connection.disconnect()
    }
}

/** The cache of the last valid feed, kept in the app's private files. */
class FeedCache(private val dir: File) {
    private val file get() = File(dir, "registry-feed.json")
    fun read(): Feed? = runCatching { decodeFeed(file.readText()) }.getOrNull()
    /** Atomic replace: write a temp file, then rename. */
    fun write(body: String) {
        val tmp = File(dir, "registry-feed.json.tmp")
        tmp.writeText(body)
        if (!tmp.renameTo(file)) { file.delete(); tmp.renameTo(file) }
    }
}

/** Whether a network refresh is due (bounded: one per REGISTRY_REFRESH_MS; a clock set back counts as due). */
fun refreshDue(lastAttemptAt: Long, now: Long): Boolean = now - lastAttemptAt >= REGISTRY_REFRESH_MS || now < lastAttemptAt

/** One refresh attempt: the new catalog, or null when the feed is unavailable, invalid or not newer. Never throws. */
fun refreshCatalog(current: Catalog, bundled: Catalog, cache: FeedCache, fetch: () -> String = ::fetchFeedText): Catalog? {
    val body = runCatching(fetch).getOrNull() ?: return null
    val feed = decodeFeed(body) ?: return null
    if (!accepts(current.generatedAt, feed)) return null
    cache.write(body)
    return merged(bundled, feed)
}
