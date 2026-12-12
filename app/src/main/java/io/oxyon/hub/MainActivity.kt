package io.oxyon.hub

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.activity.SystemBarStyle
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Bundled registry, then the last valid feed from cache (last-known-good), then at most one refresh per 6 h.
        val bundled = loadCatalog(this)
        val cache = FeedCache(filesDir)
        val start = cache.read()?.takeIf { accepts(bundled.generatedAt, it) }?.let { merged(bundled, it) } ?: bundled
        val registryPrefs = getSharedPreferences("registry", MODE_PRIVATE)
        val prefs = getSharedPreferences("appearance", MODE_PRIVATE)
        setContent {
            var catalog by remember { mutableStateOf(start) }
            LaunchedEffect(Unit) {
                val now = System.currentTimeMillis()
                if (refreshDue(registryPrefs.getLong("lastAttemptAt", 0), now)) {
                    registryPrefs.edit().putLong("lastAttemptAt", now).apply()
                    val fresh = withContext(Dispatchers.IO) { refreshCatalog(catalog, bundled, cache) }
                    if (fresh != null) catalog = fresh
                }
            }
            var theme by remember { mutableStateOf(prefs.getString("theme", "System") ?: "System") }
            val dark = theme == "Dark" || (theme == "System" && isSystemInDarkTheme())
            DisposableEffect(dark) {
                val style = if (dark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose { }
            }
            OxyonTheme(dark) {
                Hub(catalog, theme, { theme = it; prefs.edit().putString("theme", it).apply() }, ::openPage, ::openUrl, ::installed, ::launch)
            }
        }
    }

    private fun openPage(path: String) { openUrl(companyUrl(path) ?: return) }
    /** Whether an Oxyon app is installed (packages declared in the manifest's <queries>). */
    private fun installed(pkg: String?): Boolean = pkg != null && packageManager.getLaunchIntentForPackage(pkg) != null
    private fun launch(pkg: String) { packageManager.getLaunchIntentForPackage(pkg)?.let { startActivity(it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } }

    /** Only oxyon.io links built by companyUrl, blockUrl or producerUrl, and XYO explorer block links built by xyoBlockUrl, reach here. */
    private fun openUrl(url: String) {
        if (!url.startsWith("$API_ORIGIN/") && !url.startsWith("$XYO_EXPLORER_ORIGIN/xl1/") && url !in reviewedPlayUrls && XYO_LINKS.none { it.second == url }) return
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "No browser available to open the link.", Toast.LENGTH_LONG).show()
        }
    }
}

private val areas = listOf("Home" to Icons.Default.Home, "Explore" to Icons.Default.Search,
    "Network" to Icons.Default.Info, "Community" to Icons.Default.Face, "Settings" to Icons.Default.Settings)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Hub(catalog: Catalog, theme: String, setTheme: (String) -> Unit, open: (String) -> Unit, openUrl: (String) -> Unit,
                installed: (String?) -> Boolean = { false }, launch: (String) -> Unit = {}) {
    // Live heads for both networks, refreshed every 30 s while the app is open. null = not read yet or failed.
    val heads = remember { mutableStateMapOf<String, Head>() }
    val failed = remember { mutableStateMapOf<String, Boolean>() }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            for (net in NETWORKS) {
                val head = withContext(Dispatchers.IO) { runCatching { fetchHead(net) }.getOrNull() }
                failed[net] = head == null
                if (head != null) heads[net] = head
            }
            now = System.currentTimeMillis()
            repeat(30) { delay(1000); now = System.currentTimeMillis() }
        }
    }
    var area by rememberSaveable { mutableStateOf("Home") }
    var detailId by rememberSaveable { mutableStateOf<String?>(null) }
    val detail = catalog.entries.find { it.id == detailId }
    val api = catalog.entries.find { it.id == "xl1-head-api" }
    BackHandler(enabled = detail != null || area != "Home") {
        if (detail != null) detailId = null else area = "Home"
    }
    val scrollStates = rememberSaveableStateHolder()
    Scaffold(bottomBar = {
        NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer, tonalElevation = 0.dp) {
            val labelsFit = LocalDensity.current.fontScale <= 1.15f && androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= 390
            areas.forEach { (name, icon) ->
                NavigationBarItem(modifier = Modifier.semantics { contentDescription = name },
                    selected = name == area, onClick = { area = name; detailId = null },
                    label = if (labelsFit) { { Text(name, Modifier.clearAndSetSemantics { }, maxLines = 1) } } else null, alwaysShowLabel = labelsFit,
                    icon = { Icon(icon, contentDescription = null) })
            }
        }
    }) { padding ->
        scrollStates.SaveableStateProvider(detailId ?: area) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
                Column(Modifier.widthIn(max = 640.dp).fillMaxSize().verticalScroll(rememberScrollState())) {
                    if (detail != null) {
                        SectionCover(detail.name, detail.category) {
                            TextButton(onClick = { detailId = null },
                                colors = ButtonDefaults.textButtonColors(contentColor = chalk)) { Text("Back to " + area) }
                        }
                        SectionPanel("Access") {
                            Text(detail.status, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Text(detail.description)
                            if (installed(detail.android)) Button(onClick = { launch(detail.android!!) }) { Text("Open " + detail.name) }
                            else reviewedListing(detail.play)?.let { url -> ExternalAction("View Google Play listing") { openUrl(url) } }
                            Link(detail.action, detail.path, open)
                        }
                        if (detail.id == api?.id) {
                            SectionPanel("Example request") {
                                Text("GET " + detail.path, fontFamily = FontFamily.Monospace)
                                Supporting("Coverage: Mainnet and Sequence. Usage limits and service guarantees are unconfirmed.")
                            }
                            SectionPanel("Archived response excerpt") {
                                Text(catalog.observation.date, style = MaterialTheme.typography.labelSmall)
                                Text(catalog.observation.response, fontFamily = FontFamily.Monospace)
                            }
                        }
                    } else when (area) {
                        "Home" -> {
                            HomeCover { area = "Explore" }
                            HomeObservation(heads["mainnet"], catalog.observation, now, failed["mainnet"], openUrl,
                                api?.let { entry -> { detailId = entry.id } })
                        }
                        "Explore" -> {
                            SectionCover("Explore", "Tools, guides and testing opportunities.")
                            val visible = catalog.entries.filter { it.announced || installed(it.android) }
                            visible.groupBy { it.category }.forEach { (category, group) ->
                                SectionTable(category) {
                                    group.forEachIndexed { index, item ->
                                        if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        ProductTile(item, installed(item.android)) { detailId = item.id }
                                    }
                                }
                            }
                        }
                        "Network" -> {
                            var selected by rememberSaveable { mutableStateOf("mainnet") }
                            SectionCover("Network", "Observed XL1 chain heads from Oxyon’s public API.") {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    NETWORKS.forEach { net ->
                                        FilterChip(selected = selected == net, onClick = { selected = net },
                                            label = { Text(networkName(net)) },
                                            colors = FilterChipDefaults.filterChipColors(labelColor = chalk,
                                                selectedContainerColor = Color(0xFFD8B781), selectedLabelColor = graphite))
                                    }
                                }
                            }
                            Column {
                                Text(if (selected == "mainnet") "Production network · checked every 30 seconds"
                                    else "Testing network · checked every 30 seconds", Modifier.padding(start = 18.dp, top = 12.dp, end = 18.dp),
                                    style = MaterialTheme.typography.bodyMedium)
                                val head = heads[selected]
                                if (head != null) LiveHead(head, now, openUrl, failed[selected] == true, showProducers = true)
                                else if (selected == "mainnet") Snapshot(catalog.observation, failed[selected])
                                else SectionPanel("XL1 Sequence") {
                                    Supporting(if (failed[selected] == true) "Live data unavailable. No saved Sequence observation."
                                        else "Checking the Sequence head…")
                                }
                                SectionPanel("Network tools") {
                                    Link("Open Chain Viewer", "/xl1/", open)
                                    api?.let { TextButton(onClick = { detailId = it.id }) { Text("Inspect the API example") } }
                                }
                                LearnXl1(open, openUrl)
                            }
                        }
                        "Community" -> {
                            SectionCover("Community", "Connect with WinLEW, join an Oxyon testing program or visit the shop.")
                            SectionPanel("WinLEW") {
                                Text("WinLEW is the community where Oxyon projects have been tried and tested.")
                                Link("Meet WinLEW", "/winlew/", open)
                            }
                            SectionPanel("Early access") {
                                Supporting("Choose which testing programs and project updates to hear about. Each program has its own access requirements.")
                                Link("Updates and early access", "/form/", open)
                            }
                            SectionPanel("Shop") {
                                Text("Oxyon shirts, hoodies and more. Coming soon.")
                                Link("Visit the Oxyon shop", "/shop/", open)
                            }
                        }
                        "Settings" -> {
                            SectionCover("Account & Settings", "Appearance, privacy and company information.")
                            SectionPanel("Appearance") {
                                Column(Modifier.selectableGroup()) {
                                    listOf("System", "Light", "Dark").forEach { choice ->
                                        val select = { setTheme(choice) }
                                        Row(Modifier.fillMaxWidth().selectable(selected = theme == choice,
                                            role = Role.RadioButton, onClick = select).heightIn(min = 48.dp),
                                            verticalAlignment = Alignment.CenterVertically) {
                                            RadioButton(selected = theme == choice, onClick = null)
                                            Spacer(Modifier.width(12.dp))
                                            Text(choice)
                                        }
                                    }
                                }
                            }
                            SectionPanel("Privacy") {
                                Supporting("Browse without an account. Your appearance preference stays on this device. The Hub reads public network and catalog data from oxyon.io. Links open outside the Hub.")
                            }
                            SectionPanel("About Oxyon") {
                                Supporting("Android app · " + BuildConfig.VERSION_NAME)
                                Link("Company information", "/about/", open)
                            }
                        }
                    }
                }
            }
        }
    }
}

/** "What is XL1?": from watching the numbers to understanding them, and the way to XYO Network. Details live on the web. */
@Composable
private fun LearnXl1(open: (String) -> Unit, openUrl: (String) -> Unit) {
    SectionPanel("What is XL1?") {
        Text("XL1 is XYO Network's blockchain. Block producers, computers that take turns adding blocks, build it. The numbers above are its two networks: Mainnet, and Sequence for testing.")
        Link("What is XL1? Oxyon's beginner guide", "/docs/start/getting-started/", open)
        Link("Discover block producers", "/xl1/producers/", open)
        Link("Run your own producer", "/docs/start/run-a-producer/", open)
    }
    SectionPanel("From XYO Network") {
        XYO_LINKS.forEach { (label, url) -> ExternalAction(label) { openUrl(url) } }
        Text("Oxyon is independent: not affiliated with, sponsored by or endorsed by XYO Network. Running a producer is optional and free to learn about; nothing here asks you to buy anything.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
internal fun LiveHead(head: Head, now: Long, openUrl: (String) -> Unit, failed: Boolean, showProducers: Boolean = false) {
    val stale = now - head.generatedAtMs > STALE_AFTER_MS
    SectionPanel("Latest observation") {
        val state = when {
            stale -> "Stale"
            failed -> "Last received"
            else -> "Live"
        }
        ObservationStatus("XL1 " + networkName(head.network) + " · " + state, fresh = !stale && !failed)
        BlockHeight(head.height)
        if (failed) Supporting("Refresh unavailable. Showing the last received observation.")
        Text("Produced " + ago(head.blockAtMs, now) + " by " + shortAddress(head.producer))
        Supporting("%,d blocks · %,d active producers".format(head.blocksLastHour, head.activeProducersLastHour) + " in the last hour (Oxyon’s count)")
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text("Source: oxyon.io API v1 · updated " + ago(head.generatedAtMs, now), style = MaterialTheme.typography.bodySmall)
        Text(java.time.Instant.ofEpochMilli(head.generatedAtMs).toString(), style = MaterialTheme.typography.labelSmall)
    }
    SectionPanel("Verify this block") {
        blockUrl(head.network, head.height)?.let { url -> ExternalAction("Open this block on oxyon.io") { openUrl(url) } }
        xyoBlockUrl(head.network, head.hash)?.let { url ->
            Supporting("Compare the height, hash and producer on XYO’s independent explorer.")
            ExternalAction("Check this block on XYO's explorer") { openUrl(url) }
        }
    }
    if (showProducers && head.topLastHour.isNotEmpty()) {
        SectionPanel("Top producers · last hour · Oxyon's count") {
            head.topLastHour.take(3).forEachIndexed { i, p ->
                TextButton(onClick = { producerUrl(head.network, p.address)?.let(openUrl) }, contentPadding = PaddingValues(0.dp)) {
                    Text("#" + (i + 1) + "  " + shortAddress(p.address) + "  ·  " + "%,d blocks".format(p.blocks) + " ↗")
                }
            }
        }
    }
}

@Composable
private fun Snapshot(sample: Observation, failed: Boolean?) {
    SectionPanel("Saved observation") {
        Text("XL1 ${sample.network} · Archived observation", style = MaterialTheme.typography.labelLarge)
        Supporting(if (failed == true) "Live data unavailable. Showing a saved sample." else "Checking for a live observation…")
        BlockHeight(sample.height)
        Text("Observed " + sample.date, style = MaterialTheme.typography.labelSmall)
        Supporting("Source: Oxyon Chain Viewer API fixture")
    }
}

@Composable
private fun Link(label: String, path: String, open: (String) -> Unit) {
    if (companyUrl(path) != null) ExternalAction(label) { open(path) }
}
