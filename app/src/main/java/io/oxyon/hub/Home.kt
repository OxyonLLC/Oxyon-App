package io.oxyon.hub

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Instant

private val coverGold = Color(0xFFD8B781)

@Composable
internal fun HomeCover(browse: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(graphite).padding(24.dp)) {
        Image(painterResource(R.drawable.oxyon_lockup), "Oxyon",
            Modifier.width(142.dp).aspectRatio(530f / 77f))
        Spacer(Modifier.height(20.dp))
        HorizontalDivider(color = Color(0xFF484744))
        Spacer(Modifier.height(24.dp))
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val stacked = maxWidth < 295.dp || LocalDensity.current.fontScale > 1.3f
            val title: @Composable () -> Unit = {
                Text("Every decision deserves evidence.", Modifier.semantics { heading() },
                    color = chalk, fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
                    fontSize = 40.sp, lineHeight = 41.sp, letterSpacing = (-1.6).sp)
            }
            val mark: @Composable () -> Unit = {
                Image(painterResource(R.drawable.oxyon), null,
                    Modifier.size(if (stacked) 96.dp else (maxWidth * .42f).coerceAtMost(200.dp)))
            }
            if (stacked) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) { mark(); title() }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.weight(1f)) { title() }
                    mark()
                }
            }
        }
    }
    SectionPanel("Explore") {
        Supporting("Find Oxyon products, network tools and guides to checking evidence.")
        Button(onClick = browse, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            shape = RoundedCornerShape(6.dp), colors = ButtonDefaults.buttonColors(
                containerColor = coverGold, contentColor = graphite)) {
            Text("Browse the ecosystem", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            Text("→", Modifier.clearAndSetSemantics { }, fontSize = 22.sp)
        }
    }
}

@Composable
internal fun HomeObservation(head: Head?, sample: Observation, now: Long, failed: Boolean?,
                             openUrl: (String) -> Unit, inspectApi: (() -> Unit)?) {
    SectionPanel("Network observation") {
        val state = when {
            head == null -> "Archived observation"
            now - head.generatedAtMs > STALE_AFTER_MS -> "Stale"
            failed == true -> "Last received"
            else -> "Live"
        }
        val network = if (head == null) sample.network else networkName(head.network)
        ObservationStatus("XL1 $network · $state", fresh = state == "Live")
        BlockHeight(head?.height ?: sample.height)
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        if (head == null) {
            Supporting(if (failed == true) "Live data unavailable. Showing a saved sample." else "Checking for a live observation…")
            Supporting("Source: Oxyon Chain Viewer API fixture")
            Text("Observed " + sample.date, style = MaterialTheme.typography.labelSmall)
        } else {
            if (failed == true) Supporting("Refresh unavailable. Showing the last received observation.")
            Supporting("Produced " + ago(head.blockAtMs, now) + " by " + shortAddress(head.producer))
            Supporting("%,d blocks · %,d active producers in the last hour (Oxyon’s count)".format(
                head.blocksLastHour, head.activeProducersLastHour))
            Supporting("Source: oxyon.io API v1 · updated " + ago(head.generatedAtMs, now))
            Text(Instant.ofEpochMilli(head.generatedAtMs).toString(), style = MaterialTheme.typography.labelSmall)
            Supporting("Compare the height, hash and producer on XYO’s independent explorer.")
            xyoBlockUrl(head.network, head.hash)?.let { ExternalAction("Check this block on XYO's explorer") { openUrl(it) } }
            blockUrl(head.network, head.height)?.let { ExternalAction("Open this block on oxyon.io") { openUrl(it) } }
        }
        inspectApi?.let { TextButton(onClick = it) { Text("Explore the chain head API") } }
    }
}
