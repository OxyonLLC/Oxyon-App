package io.oxyon.hub

import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal val graphite = Color(0xFF151719)
private val carbon = Color(0xFF222528)
internal val chalk = Color(0xFFF4F2EE)
private val titanium = Color(0xFFB6B5B1)
private val champagne = Color(0xFFD8B781)
private val bronze = Color(0xFF71532B)

private val darkScheme = darkColorScheme(
    primary = champagne, onPrimary = graphite, secondary = titanium,
    background = graphite, onBackground = chalk, surface = graphite, onSurface = chalk,
    surfaceContainer = carbon, surfaceContainerLow = carbon, surfaceContainerHigh = carbon,
    surfaceContainerHighest = carbon, surfaceVariant = carbon, onSurfaceVariant = titanium,
    secondaryContainer = Color(0xFF483B2B), onSecondaryContainer = champagne,
    outline = Color(0xFF8D8E88), outlineVariant = Color(0xFF454749),
    tertiary = Color(0xFFA1CEB0), error = Color(0xFFFFB4A9)
)
private val lightScheme = lightColorScheme(
    primary = bronze, onPrimary = Color.White, secondary = Color(0xFF555851),
    background = chalk, onBackground = graphite, surface = chalk, onSurface = graphite,
    surfaceContainer = Color.White, surfaceContainerLow = Color.White,
    surfaceContainerHigh = Color.White, surfaceContainerHighest = Color.White,
    surfaceVariant = Color(0xFFECE9E3), onSurfaceVariant = Color(0xFF535550),
    secondaryContainer = Color(0xFFEDE0CC), onSecondaryContainer = bronze,
    outline = Color(0xFF797A73), outlineVariant = Color(0xFFD6D4CD),
    tertiary = Color(0xFF305F45), error = Color(0xFF9E3327)
)
private val base = Typography()
private val type = Typography(
    headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.8).sp),
    headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.Medium, fontFeatureSettings = "tnum"),
    titleLarge = base.titleLarge.copy(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    bodySmall = base.bodySmall.copy(fontSize = 13.sp, lineHeight = 19.sp),
    labelSmall = base.labelSmall.copy(fontFamily = FontFamily.Monospace, fontSize = 13.sp, lineHeight = 19.sp)
)

@Composable
fun OxyonTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) darkScheme else lightScheme, typography = type,
        shapes = Shapes(medium = RoundedCornerShape(16.dp)), content = content)
}

@Composable
internal fun SectionPanel(title: String, content: @Composable ColumnScope.() -> Unit) {
    SectionTable(title) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content)
    }
}

@Composable
internal fun Supporting(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
internal fun ExternalAction(label: String, click: () -> Unit) {
    OutlinedButton(onClick = click, modifier = Modifier.heightIn(min = 48.dp),
        shape = MaterialTheme.shapes.medium, contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)) {
        Text(label, Modifier.weight(1f, fill = false))
        Spacer(Modifier.width(8.dp))
        Text("↗", Modifier.clearAndSetSemantics { })
    }
}

@Composable
internal fun SectionTable(title: String, rows: @Composable ColumnScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
        color = colors.surfaceContainer, shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, colors.outlineVariant)) {
        Column {
            Text(title, Modifier.fillMaxWidth().background(colors.secondaryContainer)
                .padding(horizontal = 16.dp, vertical = 10.dp).semantics { heading() },
                style = MaterialTheme.typography.titleMedium, color = colors.onSecondaryContainer)
            rows()
        }
    }
}

@Composable
internal fun ProductTile(entry: Entry, installed: Boolean, click: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().clickable(onClick = click).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(entry.name, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            Text("→", Modifier.clearAndSetSemantics { }, color = colors.primary)
        }
        Supporting(entry.description)
        val publisher = if (entry.id == "evidence-explorer") "Oxyon · " else ""
        Text(publisher + entry.status + if (installed) " · Installed" else "", color = colors.primary,
            style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
internal fun ObservationStatus(label: String, fresh: Boolean) {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Spacer(Modifier.size(8.dp).background(if (fresh) colors.tertiary else colors.primary, CircleShape))
        Text(label, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
internal fun SectionCover(title: String, description: String, controls: (@Composable () -> Unit)? = null) {
    Column(Modifier.fillMaxWidth().background(graphite).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Image(painterResource(R.drawable.oxyon_lockup), "Oxyon", Modifier.width(128.dp).aspectRatio(530f / 77f))
        HorizontalDivider(color = Color(0xFF484744))
        Text(title, Modifier.semantics { heading() }, color = chalk, fontSize = 44.sp, lineHeight = 48.sp,
            letterSpacing = (-1.8).sp, fontWeight = FontWeight.Medium)
        Text(description, color = titanium, style = MaterialTheme.typography.bodyLarge)
        controls?.invoke()
    }
}

@Composable
internal fun BlockHeight(height: Long) {
    Text("Block height", style = MaterialTheme.typography.labelLarge)
    Text("%,d".format(height), style = MaterialTheme.typography.headlineMedium.copy(
        fontSize = 44.sp, lineHeight = 48.sp, letterSpacing = (-1.8).sp))
}
