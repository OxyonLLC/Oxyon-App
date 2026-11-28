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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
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
            val graphite = Color(0xFF151719)
            val carbon = Color(0xFF222528)
            val champagne = Color(0xFFD8B781)
            val chalk = Color(0xFFF4F2EE)
            val bronze = Color(0xFF71532B)
            MaterialTheme(colorScheme = if (dark) darkColorScheme(
                primary = champagne,
                onPrimary = graphite,
                background = graphite,
                surface = graphite,
                onBackground = chalk,
                onSurface = chalk,
                surfaceContainer = carbon,
                surfaceContainerLow = carbon,
                surfaceVariant = carbon,
                surfaceContainerHigh = carbon,
                surfaceContainerHighest = carbon,
                onSurfaceVariant = chalk,
                secondaryContainer = bronze,
                onSecondaryContainer = chalk)
                else lightColorScheme(
                primary = bronze,
                onPrimary = chalk,
                background = chalk,
                surface = chalk,
                onBackground = graphite,
                onSurface = graphite,
                surfaceContainer = chalk,
                surfaceContainerLow = chalk,
                surfaceVariant = chalk,
                surfaceContainerHigh = Color(0xFFEAE6DF),
                surfaceContainerHighest = Color(0xFFEAE6DF),
                onSurfaceVariant = graphite,
                secondaryContainer = champagne,
                onSecondaryContainer = graphite)) {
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
        if (!url.startsWith("$API_ORIGIN/") && !url.startsWith("$XYO_EXPLORER_ORIGIN/xl1/") && XYO_LINKS.none { it.second == url }) return
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "No browser available to open the link.", Toast.LENGTH_LONG).show()
        }
    }
}

private val areas = listOf("Home" to Icons.Default.Home, "Explore" to Icons.Default.Search,
    "Network" to Icons.Default.Info, "Community" to Icons.Default.Face, "Settings" to Icons.Default.Settings)

@Composable
private fun Hub(catalog: Catalog, theme: String, setTheme: (String) -> Unit, open: (String) -> Unit, openUrl: (String) -> Unit,
                installed: (String?) -> Boolean = { false }, launch: (String) -> Unit = {}) {
    val visible = catalog.entries.filter { it.announced || installed(it.android) }
    // Live heads for both networks, refreshed every 30 s while the app is open. null = not read yet or failed.
    val heads = remember { mutableStateMapOf<String, Head>() }
    var failed by remember { mutableStateOf(false) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            var anyOk = false
            for (net in NETWORKS) {
                val head = withContext(Dispatchers.IO) { runCatching { fetchHead(net) }.getOrNull() }
                if (head != null) { heads[net] = head; anyOk = true }
            }
            failed = !anyOk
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
    Scaffold(bottomBar = {
        NavigationBar {
            areas.forEach { (name, icon) ->
                NavigationBarItem(selected = name == area, onClick = { area = name; detailId = null },
                    label = { Text(name, maxLines = 1) }, alwaysShowLabel = false,
                    icon = { Icon(icon, contentDescription = if (area == name) null else name) })
            }
        }
    }) { padding ->
        key(area, detailId) {
            Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
                .padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (detail != null) {
                    TextButton(onClick = { detailId = null }) { Text("Back to " + area) }
                    Text(detail.category, style = MaterialTheme.typography.labelLarge)
                    Title(detail.name)
                    Text(detail.status, color = MaterialTheme.colorScheme.primary)
                    Text(detail.description)
                    if (detail.id == api?.id) {
                        Text("Example request")
                        Text("GET " + detail.path, fontFamily = FontFamily.Monospace)
                        Text("Archived response excerpt · " + catalog.observation.date)
                        Text(catalog.observation.response, fontFamily = FontFamily.Monospace)
                        Text("Coverage: Mainnet and Sequence. Usage limits and service guarantees are unconfirmed.")
                    }
                    // Installed: open it. Not installed but on Google Play: offer the listing. Always: the page on oxyon.io.
                    if (installed(detail.android)) Button(onClick = { launch(detail.android!!) }) { Text("Open " + detail.name) }
                    else playUrl(detail.play)?.let { url -> Button(onClick = { openUrl(url) }) { Text("Get it on Google Play") } }
                    Link(detail.action, detail.path, open)
                } else when (area) {
                    "Home" -> {
                        Image(painterResource(R.drawable.oxyon), "Oxyon", Modifier.size(68.dp))
                        Title("Oxyon")
                        Text("We build tools for exploring networks and checking the evidence behind a claim.")
                        heads["mainnet"]?.let { LiveHead(it, now, openUrl) } ?: Snapshot(catalog.observation, failed)
                        api?.let { Button(onClick = { detailId = it.id }) { Text("Explore the chain head API") } }
                        TextButton(onClick = { area = "Explore" }) { Text("Browse the ecosystem") }
                    }
                    "Explore" -> {
                        Title("Explore")
                        Text("Everything Oxyon builds, in one place. New projects appear here as they launch.")
                        visible.groupBy { it.category }.forEach { (category, group) ->
                            Text(category, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            group.forEach { item ->
                                OutlinedCard(onClick = { detailId = item.id }, modifier = Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(16.dp)) {
                                        Text(item.name, style = MaterialTheme.typography.titleLarge)
                                        Text(item.description, style = MaterialTheme.typography.bodyMedium)
                                        Text(item.status + if (installed(item.android)) " · Installed" else "", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                    "Network" -> {
                        Title("Network")
                        Text("Both XL1 networks, read live from Oxyon's public API v1 every 30 seconds.")
                        if (heads.isEmpty()) Snapshot(catalog.observation, failed)
                        NETWORKS.forEach { net -> heads[net]?.let { LiveHead(it, now, openUrl, showProducers = true) } }
                        Link("Open Chain Viewer", "/xl1/", open)
                        api?.let { TextButton(onClick = { detailId = it.id }) { Text("Inspect the API example") } }
                        LearnXl1(open, openUrl)
                    }
                    "Community" -> {
                        Title("Community")
                        Text("WinLEW is the community where Oxyon projects have been tried and tested.")
                        Link("Meet WinLEW", "/winlew/", open)
                        Link("Updates and early access", "/form/", open)
                        Text("Programs have separate access requirements. The website handles signup choices.")
                    }
                    "Settings" -> {
                        Title("Account & Settings")
                        Text("Appearance", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("System", "Light", "Dark").forEach {
                                FilterChip(selected = theme == it, onClick = { setTheme(it) }, label = { Text(it) })
                            }
                        }
                        Text("Privacy", style = MaterialTheme.typography.titleMedium)
                        Text("Browse without an account. Your theme stays on this device. Network data is read from oxyon.io's public API; nothing about you is sent. External links open outside the app.")
                        Link("Company information", "/about/", open)
                        Text("Oxyon · " + BuildConfig.VERSION_NAME)
                    }
                }
            }
        }
    }
}

/** "What is XL1?": from watching the numbers to understanding them, and the way to XYO Network. Details live on the web. */
@Composable
private fun LearnXl1(open: (String) -> Unit, openUrl: (String) -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("EVER WONDERED WHAT THIS IS?", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text("What is XL1?", style = MaterialTheme.typography.titleLarge)
            Text("XL1 is XYO Network's blockchain. Block producers, computers that take turns adding blocks, build it. The numbers above are its two networks: Mainnet, and Sequence for testing.")
            Link("What is XL1? Oxyon's beginner guide", "/docs/start/getting-started/", open)
            Link("Discover block producers", "/xl1/producers/", open)
            Link("Run your own producer", "/docs/start/run-a-producer/", open)
            Text("From XYO Network, the team that makes XL1:", style = MaterialTheme.typography.titleSmall)
            XYO_LINKS.forEach { (label, url) -> OutlinedButton(onClick = { openUrl(url) }) { Text("$label  ↗") } }
            Text("Oxyon is independent: not affiliated with, sponsored by or endorsed by XYO Network. Running a producer is optional and free to learn about; nothing here asks you to buy anything.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun Title(value: String) = Text(value, style = MaterialTheme.typography.headlineLarge)

@Composable
private fun LiveHead(head: Head, now: Long, openUrl: (String) -> Unit, showProducers: Boolean = false) {
    val stale = now - head.generatedAtMs > STALE_AFTER_MS
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(if (stale) Color(0xFFB0893A) else Color(0xFF3FB27F)))
                Text("XL1 " + networkName(head.network) + " · " + (if (stale) "Stale" else "Live"), style = MaterialTheme.typography.labelLarge)
            }
            Text("Block " + "%,d".format(head.height), style = MaterialTheme.typography.headlineMedium)
            Text("Produced " + ago(head.blockAtMs, now) + " by " + shortAddress(head.producer))
            Text(head.blocksLastHour.toString() + " blocks in the last hour · " + head.activeProducersLastHour + " producers active")
            if (showProducers && head.topLastHour.isNotEmpty()) {
                Text("Top producers · last hour · Oxyon's count", style = MaterialTheme.typography.titleSmall)
                head.topLastHour.take(3).forEachIndexed { i, p ->
                    TextButton(onClick = { producerUrl(head.network, p.address)?.let(openUrl) }, contentPadding = PaddingValues(0.dp)) {
                        Text("#" + (i + 1) + "  " + shortAddress(p.address) + "  ·  " + p.blocks + " blocks")
                    }
                }
            }
            Text("Source: oxyon.io API v1 · updated " + ago(head.generatedAtMs, now), style = MaterialTheme.typography.bodySmall)
            blockUrl(head.network, head.height)?.let { url -> OutlinedButton(onClick = { openUrl(url) }) { Text("Open this block on oxyon.io") } }
            xyoBlockUrl(head.network, head.hash)?.let { url ->
                Text("Don't take our word for it: XYO's explorer is a source Oxyon does not run. The same block there should show the same height, hash and producer.", style = MaterialTheme.typography.bodySmall)
                OutlinedButton(onClick = { openUrl(url) }) { Text("Check this block on XYO's explorer") }
            }
        }
    }
}

@Composable
private fun Snapshot(sample: Observation, failed: Boolean = false) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("XL1 ${sample.network} · Archived observation", style = MaterialTheme.typography.labelLarge)
            if (failed) Text("Live data unavailable (offline?). Showing a saved sample.", color = MaterialTheme.colorScheme.primary)
            Text("Block " + sample.height, style = MaterialTheme.typography.headlineMedium)
            Text("Observed " + sample.date)
            Text("Source: Oxyon Chain Viewer API fixture")
        }
    }
}

@Composable
private fun Link(label: String, path: String, open: (String) -> Unit) {
    if (companyUrl(path) != null) OutlinedButton(onClick = { open(path) }) { Text(label) }
}
