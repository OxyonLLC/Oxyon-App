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
        loadCatalog(ui.activity).entries.forEach { ui.onNodeWithText(it.name).assertExists() }
        ui.onNodeWithContentDescription("Network").performClick()
        ui.onNodeWithText("XL1 Mainnet · Archived observation").assertExists()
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
    }
}
