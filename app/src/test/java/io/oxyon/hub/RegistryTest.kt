package io.oxyon.hub

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Sprint 003: the live catalog treats the feed as untrusted and never loses a working catalog. */
class RegistryTest {
    @get:Rule val tmp = TemporaryFolder()

    private fun row(id: String, path: String = "/docs/", extra: JSONObject.() -> Unit = {}) = JSONObject()
        .put("id", id).put("name", "Name $id").put("category", "Build").put("description", "About $id")
        .put("status", "Free").put("path", path).put("action", "Open").put("announced", true).put("enabled", true).apply(extra)
    private fun feed(generatedAt: Long = 2_000, rows: List<JSONObject> = listOf(row("a"), row("b")), edit: JSONObject.() -> Unit = {}) = JSONObject()
        .put("version", 2).put("schema", REGISTRY_SCHEMA).put("generatedAt", generatedAt).put("entries", JSONArray(rows)).apply(edit).toString()
    private val observation = Observation("Mainnet", 1, "2026-11-27T00:00:00Z", "{}")
    private val companion = Entry("oxyon-companion", "Companion", "Apps", "d", "Testing", "/xl1/producers/", "Learn more", "com.oxyon.companion", null, announced = false)
    private val bundled = Catalog(listOf(Entry("a", "Old a", "Build", "d", "s", "/docs/", "Open"), companion), observation, generatedAt = 1_000)

    @Test fun validFeedDecodes() {
        val f = decodeFeed(feed())!!
        assertEquals(2_000L, f.generatedAt); assertEquals(listOf("a", "b"), f.entries.map { it.id })
    }

    @Test fun incompatibleOrMalformedFeedsAreRefusedWhole() {
        assertNull(decodeFeed(feed { put("version", 3) }))
        assertNull(decodeFeed(feed { put("schema", "something.else") }))
        assertNull(decodeFeed(feed { remove("generatedAt") }))
        assertNull(decodeFeed(feed(generatedAt = 0)))
        assertNull(decodeFeed(feed(rows = emptyList())))
        assertNull(decodeFeed("not json"))
        assertNull(decodeFeed("{" + " ".repeat(REGISTRY_MAX_BYTES) + "}"))
        assertNull(decodeFeed(feed(rows = listOf(row("a"), row("a")))))
        // More than a quarter bad: the whole feed is refused, not partly applied.
        assertNull(decodeFeed(feed(rows = listOf(row("a"), row("b", path = "//evil.example/")))))
    }

    @Test fun unsafeEntriesAreDropped() {
        for (bad in listOf("https://evil.example/", "//evil.example/x", "/a/../b", "/%2fadmin", "/a?token=x", "javascript:alert(1)")) {
            assertNull(bad, decodeFeedEntry(row("x", path = bad)))
        }
        assertNull(decodeFeedEntry(row("x") { put("android", "Not A Package") }))
        assertNull(decodeFeedEntry(row("x") { put("play", "../../x") }))
        assertNull(decodeFeedEntry(row("x") { put("announced", false) })) // the public feed cannot add hidden entries
        assertNull(decodeFeedEntry(row("x") { put("enabled", false) }))
        assertNull(decodeFeedEntry(row("x") { put("name", "n".repeat(501)) }))
        assertNull(decodeFeedEntry(row("Bad Id!")))
        assertNull(decodeFeedEntry(row("x") { remove("action") }))
        // Extra fields (say, "script" or "permissions") carry no meaning: the entry is read field by field.
        val e = decodeFeedEntry(row("x") { put("script", "alert(1)").put("permissions", JSONArray(listOf("CAMERA"))) })!!
        assertEquals("https://oxyon.io/docs/", companyUrl(e.path))
    }

    @Test fun lastKnownGoodAndRollback() {
        val older = decodeFeed(feed(generatedAt = 500))!!
        val newer = decodeFeed(feed(generatedAt = 5_000))!!
        assertFalse(accepts(1_000, older)); assertTrue(accepts(1_000, newer))
        assertTrue(accepts(1_000, decodeFeed(feed(generatedAt = 500) { put("rollback", true) })!!))
    }

    @Test fun mergeKeepsInstalledOnlyAppsAndTakesThePublicFeed() {
        val m = merged(bundled, decodeFeed(feed())!!)
        assertEquals(listOf("a", "b", "oxyon-companion"), m.entries.map { it.id })
        assertEquals("Name a", m.entries.first().name)
        assertFalse(m.entries.last().announced)
        assertEquals(2_000L, m.generatedAt)
    }

    @Test fun refreshIsBoundedAndNeverBreaksTheCatalog() {
        val cache = FeedCache(tmp.root)
        assertFalse(refreshDue(lastAttemptAt = 10_000, now = 10_000 + REGISTRY_REFRESH_MS - 1))
        assertTrue(refreshDue(lastAttemptAt = 10_000, now = 10_000 + REGISTRY_REFRESH_MS))
        assertTrue(refreshDue(lastAttemptAt = 10_000, now = 5_000)) // clock set back
        // Unavailable, invalid or older: nothing changes, and the cache is not touched.
        assertNull(refreshCatalog(bundled, bundled, cache) { throw java.io.IOException("offline") })
        assertNull(refreshCatalog(bundled, bundled, cache) { "{\"version\":2}" })
        assertNull(refreshCatalog(bundled, bundled, cache) { feed(generatedAt = 10) })
        assertNull(cache.read())
        // A valid, newer feed replaces it and becomes the cached last-known-good.
        val fresh = refreshCatalog(bundled, bundled, cache) { feed() }!!
        assertEquals(listOf("a", "b", "oxyon-companion"), fresh.entries.map { it.id })
        assertEquals(2_000L, cache.read()!!.generatedAt)
        // A later broken feed does not replace the cached one.
        assertNull(refreshCatalog(fresh, bundled, cache) { "garbage" })
        assertEquals(2_000L, cache.read()!!.generatedAt)
    }

    @Test fun companyUrlStaysTheOnlyWayOut() {
        for (bad in listOf("//outside.example", "/a/../b", "http://oxyon.io", "/%2fadmin", "/a?token=x")) assertNull(companyUrl(bad))
        assertEquals("https://oxyon.io/xl1/", companyUrl("/xl1/"))
    }
}
