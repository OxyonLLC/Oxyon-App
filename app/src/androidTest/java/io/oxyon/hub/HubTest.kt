package io.oxyon.hub

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class HubTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun offlineJourney() {
        ui.onNodeWithText("Explore the chain head API").performClick()
        ui.onNodeWithText("Example request").assertExists()
        ui.onNodeWithText("Back to Home").performClick()
        ui.onNodeWithText("Browse the ecosystem").performClick()
        loadCatalog(ui.activity).entries.filter { it.announced }.forEach { ui.onNodeWithText(it.name).assertExists() }
        ui.onNodeWithContentDescription("Network").performClick()
        // Live when online, the archived sample when not: either way the Mainnet card is there.
        assertTrue(ui.onAllNodes(hasText("XL1 Mainnet ·", substring = true)).fetchSemanticsNodes().isNotEmpty())
        ui.onNodeWithContentDescription("Community").performClick()
        ui.onNodeWithText("Meet WinLEW").assertExists()
        ui.onNodeWithContentDescription("Settings").performClick()
        ui.onNodeWithText("Account & Settings").assertExists()
    }

    @Test fun trustedDestinations() {
        listOf("//outside.example", "/a/../b", "http://oxyon.io", "/%2fadmin", "/a?token=x").forEach {
            assertNull(companyUrl(it))
        }
        for (entry in loadCatalog(ui.activity).entries) assertNotNull(companyUrl(entry.path))
        // Query links come only from checked parts.
        val a = "2152e6aec996742fb6e52ae1aad87bd44f2ccc91"
        assertEquals("https://oxyon.io/xl1/producer/?a=$a&net=mainnet", producerUrl("mainnet", a))
        assertEquals("https://oxyon.io/xl1/chain/?block=42&net=sequence", blockUrl("sequence", 42))
        listOf("x&net=evil", a.uppercase() + "z", "", a + "0").forEach { assertNull(producerUrl("mainnet", it)) }
        assertNull(producerUrl("testnet", a)); assertNull(blockUrl("mainnet", 0)); assertNull(blockUrl("evil", 5))
    }

    /** The live decoder, checked on the bundled observation dressed as a v1 answer. */
    @Test fun liveHeadDecoder() {
        val body = ui.activity.assets.open("head.json").bufferedReader().use { org.json.JSONObject(it.readText()) }
        body.getJSONObject("meta").put("schema", HEAD_SCHEMA)
        val head = decodeHead(body, "mainnet")
        assertEquals(2089157L, head.height)
        assertEquals(40, head.producer.length)
        assertTrue(head.topLastHour.zipWithNext().all { (x, y) -> x.blocks >= y.blocks })
        assertThrows(IllegalArgumentException::class.java) { decodeHead(body, "sequence") }
        body.getJSONObject("meta").put("schema", "something.else")
        assertThrows(IllegalArgumentException::class.java) { decodeHead(body, "mainnet") }
        assertEquals("2152…cc91", shortAddress("2152e6aec996742fb6e52ae1aad87bd44f2ccc91"))
        assertEquals("30 s ago", ago(0, 30_000)); assertEquals("5 min ago", ago(0, 300_000))
    }
}
