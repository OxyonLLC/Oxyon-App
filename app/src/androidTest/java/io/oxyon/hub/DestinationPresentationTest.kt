package io.oxyon.hub

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Exercise the installed app's controls and record the intents before the OS opens another app. */
class DestinationPresentationTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun catalogAndParticipationHandoffs() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val launches = mutableListOf<Intent>()
        val monitor = object : Instrumentation.ActivityMonitor() {
            override fun onStartActivity(intent: Intent): Instrumentation.ActivityResult {
                launches.add(Intent(intent))
                return Instrumentation.ActivityResult(Activity.RESULT_CANCELED, null)
            }
        }
        instrumentation.addMonitor(monitor)
        fun click(label: String) = ui.onNodeWithText(label).performScrollTo().performClick()
        fun checkWeb(label: String, url: String) {
            val before = launches.size
            click(label)
            ui.waitForIdle()
            assertEquals(label, before + 1, launches.size)
            assertEquals(Intent.ACTION_VIEW, launches.last().action)
            assertEquals(url, launches.last().dataString)
        }
        try {
            ui.onNodeWithContentDescription("Explore").performClick()
            val pm = ui.activity.packageManager
            for (entry in loadCatalog(ui.activity).entries) {
                val local = entry.android?.let { pm.getLaunchIntentForPackage(it) }
                if (!entry.announced && local == null) continue
                click(entry.name)
                checkWeb(entry.action, companyUrl(entry.path)!!)
                if (local != null) {
                    click("Open " + entry.name)
                    ui.waitForIdle()
                    assertEquals(local.component, launches.last().component)
                } else reviewedListing(entry.play)?.let { checkWeb("View Google Play listing", it) }
                click("Back to Explore")
            }
            ui.onNodeWithContentDescription("Community").performClick()
            checkWeb("Meet WinLEW", "https://oxyon.io/winlew/")
            checkWeb("Updates and early access", "https://oxyon.io/form/")
            ui.onNodeWithContentDescription("Settings").performClick()
            checkWeb("Company information", "https://oxyon.io/about/")
            ui.onNodeWithContentDescription("Network").performClick()
            checkWeb("Open Chain Viewer", "https://oxyon.io/xl1/")
            checkWeb("What is XL1? Oxyon's beginner guide", "https://oxyon.io/docs/start/getting-started/")
            checkWeb("Discover block producers", "https://oxyon.io/xl1/producers/")
            checkWeb("Run your own producer", "https://oxyon.io/docs/start/run-a-producer/")
            XYO_LINKS.forEach { (label, url) -> checkWeb(label, url) }
            click("Inspect the API example")
            ui.onNodeWithText("Example request").assertExists()
            click("Back to Network")
            ui.onNodeWithText("What is XL1?").assertExists()
        } finally {
            instrumentation.removeMonitor(monitor)
        }
    }
}
