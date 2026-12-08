package dev.coachmarkkit.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.coachmarkkit.CoachMarkEvent
import dev.coachmarkkit.CoachMarkProgressIndicator
import dev.coachmarkkit.CoachMarkTheme
import dev.coachmarkkit.CoachMarkTiming
import dev.coachmarkkit.LocalCoachMarkTheme
import dev.coachmarkkit.SharedPreferencesCoachMarkStore
import kotlin.time.Duration.Companion.seconds

val Rose = Color(0xFFD96690)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val colors = if (isSystemInDarkTheme()) {
                darkColorScheme(primary = Rose)
            } else {
                lightColorScheme(primary = Rose, background = Color(0xFFF2F2F7), surface = Color.White)
            }
            MaterialTheme(colorScheme = colors) {
                CompositionLocalProvider(LocalCoachMarkTheme provides CoachMarkTheme(accent = Rose)) {
                    // `--es demoStyle Cutout` opens the sample list in that style, for screenshots.
                    DemoApp(initialStyle = DemoStyle.entries.firstOrNull { it.name == intent.getStringExtra("demoStyle") })
                }
            }
        }
    }
}

enum class DemoStyle(val label: String) {
    SpotlightCard("Spotlight card"),
    Popover("Popover"),
    Cutout("Cutout"),
    Sheet("Sheet"),
    InlineTip("Inline tip"),
}

@Composable
private fun DemoApp(initialStyle: DemoStyle? = null) {
    var style by remember { mutableStateOf(initialStyle ?: DemoStyle.SpotlightCard) }
    var autoDismiss by remember { mutableIntStateOf(0) }
    var indicator by remember { mutableStateOf(CoachMarkProgressIndicator.Bar) }
    var dwell by remember { mutableIntStateOf(0) }
    var showsList by remember { mutableStateOf(initialStyle != null) }
    var showsOnboarding by remember { mutableStateOf(false) }
    val events = remember { mutableStateListOf<String>() }
    val context = LocalContext.current

    val timing = CoachMarkTiming(
        autoDismiss = if (autoDismiss > 0) autoDismiss.seconds else null,
        autoDismissIndicator = indicator,
        minimumDwell = dwell.seconds,
        showDelay = 0.3.seconds,
    )

    if (showsList) {
        BackHandler { showsList = false }
        SampleList(style = style, timing = timing, onEvent = { events.add(0, it.describe()) }, onClose = { showsList = false })
        return
    }

    if (showsOnboarding) {
        OnboardingDemo(onClose = { showsOnboarding = false })
        return
    }

    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("CoachMarkKit", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Section("Style") {
                DemoStyle.entries.forEachIndexed { index, option ->
                    if (index > 0) HorizontalDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(selected = style == option, role = Role.RadioButton) { style = option }
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(option.label, modifier = Modifier.weight(1f))
                        RadioButton(selected = style == option, onClick = null)
                    }
                }
            }
            Section("Timing") {
                Stepper("Auto-dismiss: ${if (autoDismiss == 0) "off" else "${autoDismiss}s"}", autoDismiss, 0..10) {
                    autoDismiss = it
                }
                HorizontalDivider()
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Indicator", modifier = Modifier.weight(1f))
                    CoachMarkProgressIndicator.entries.forEach { option ->
                        TextButton(onClick = { indicator = option }) {
                            Text(
                                option.name,
                                fontWeight = if (indicator == option) FontWeight.Bold else FontWeight.Normal,
                                color = if (indicator == option) Rose else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                HorizontalDivider()
                Stepper("Minimum time before Next: ${if (dwell == 0) "off" else "${dwell}s"}", dwell, 0..5) { dwell = it }
            }
            Text(
                "Auto-dismiss pauses while you touch the coach mark and is off while TalkBack runs.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Section(null) {
                TextButton(onClick = { showsOnboarding = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Onboarding patterns", modifier = Modifier.fillMaxWidth())
                }
            }
            Text(
                "Setup checklist, nudge, first-use guide, empty state, choices, skip check and first win.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Section(null) {
                TextButton(onClick = { showsList = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Open the sample list", modifier = Modifier.fillMaxWidth())
                }
                HorizontalDivider()
                TextButton(
                    onClick = {
                        SharedPreferencesCoachMarkStore.from(context).resetAll()
                        events.add(0, "Forgot seen tours")
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Forget seen tours", color = Color(0xFFE5484D), modifier = Modifier.fillMaxWidth())
                }
            }
            if (events.isNotEmpty()) {
                Section("Events") {
                    events.take(12).forEach {
                        Text(
                            it,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Section(title: String?, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (title != null) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        Card(shape = MaterialTheme.shapes.extraLarge) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) { content() }
        }
    }
}

@Composable
private fun Stepper(label: String, value: Int, range: IntRange, onChange: (Int) -> Unit) {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(label, modifier = Modifier.weight(1f))
        OutlinedButton(onClick = { onChange(value - 1) }, enabled = value > range.first) { Text("−") }
        Spacer(Modifier)
        OutlinedButton(onClick = { onChange(value + 1) }, enabled = value < range.last) { Text("+") }
    }
}

private fun CoachMarkEvent.describe(): String = when (this) {
    is CoachMarkEvent.StepShown -> "Shown step ${index + 1} ($target)"
    is CoachMarkEvent.Ended -> "Ended: ${reason.name} on step ${index + 1} after ${duration.inWholeMilliseconds / 1000.0}s"
}
