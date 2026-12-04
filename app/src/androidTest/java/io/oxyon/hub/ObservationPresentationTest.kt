package io.oxyon.hub

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

class ObservationPresentationTest {
    @get:Rule val ui = createComposeRule()

    @Test fun failedRefreshKeepsTheTimestampAndIndependentCheck() {
        val observed = 1_790_000_000_000L
        val head = Head("mainnet", 42, "f".repeat(64), "a".repeat(40), observed, observed,
            12, 3, 1000, emptyList())
        val failed = mutableStateOf(false)
        val clock = mutableStateOf(observed)
        ui.setContent { OxyonTheme(false) { LiveHead(head, clock.value, {}, failed.value) } }

        ui.onNodeWithText("XL1 Mainnet · Live").assertExists()
        ui.runOnIdle { failed.value = true }
        ui.onNodeWithText("XL1 Mainnet · Last received").assertExists()
        ui.runOnIdle { clock.value = observed + STALE_AFTER_MS + 1 }
        ui.onNodeWithText("XL1 Mainnet · Stale").assertExists()
        ui.onNodeWithText(java.time.Instant.ofEpochMilli(observed).toString()).assertExists()
        ui.onNodeWithText("Check this block on XYO's explorer").assertExists()
    }
}
