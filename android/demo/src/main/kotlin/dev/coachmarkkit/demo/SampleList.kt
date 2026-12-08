package dev.coachmarkkit.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.coachmarkkit.CoachMarkAction
import dev.coachmarkkit.CoachMarkEvent
import dev.coachmarkkit.CoachMarkHost
import dev.coachmarkkit.CoachMarkInlineTip
import dev.coachmarkkit.CoachMarkSpotShape
import dev.coachmarkkit.CoachMarkStep
import dev.coachmarkkit.CoachMarkStyle
import dev.coachmarkkit.CoachMarkTiming
import dev.coachmarkkit.InMemoryCoachMarkStore
import dev.coachmarkkit.coachMarkBeacon
import dev.coachmarkkit.coachMarkTarget
import dev.coachmarkkit.rememberCoachMarkTour

@Composable
fun SampleList(style: DemoStyle, timing: CoachMarkTiming, onEvent: (CoachMarkEvent) -> Unit, onClose: () -> Unit) {
    val tour = rememberCoachMarkTour(
        id = "demo.lists",
        timing = timing,
        steps = listOf(
            CoachMarkStep(
                target = "switcher",
                eyebrow = "Other lists",
                title = "Switch lists here",
                message = "Each list is one part of your plan. Tap here to jump to another and choose what it shows.",
            ),
            CoachMarkStep(
                target = "workouts",
                eyebrow = "Progress",
                title = "Track progress at a glance",
                message = "Each row fills as you tick things off, so you see the week without opening it.",
                shape = CoachMarkSpotShape.RoundedRect(14.dp),
            ),
            CoachMarkStep(
                target = "add",
                eyebrow = "Make it yours",
                title = "Add a list",
                message = "Start a list for anything you track each week.",
                shape = CoachMarkSpotShape.Capsule,
                action = CoachMarkAction("Add one now") {},
            ),
        ),
    )
    tour.onEvent = onEvent
    val inline = style == DemoStyle.InlineTip
    LaunchedEffect(inline) { if (!inline) tour.startIfNeeded() }

    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
                    RoundIcon(Icons.Filled.Close, "Close", onClose)
                    Text(
                        "Weekly plan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                    )
                    RoundIcon(
                        Icons.Filled.List,
                        "Switch lists",
                        onClick = {},
                        modifier = Modifier
                            .coachMarkTarget("switcher")
                            .coachMarkBeacon(inline),
                    )
                }
                if (inline) {
                    CoachMarkInlineTip(
                        id = "demo.inline",
                        title = "Your other lists live up here",
                        message = "Tap the stack to switch lists or pick what each one shows.",
                        actionLabel = "Show me",
                        store = InMemoryCoachMarkStore(),
                        onAction = { tour.start() },
                    )
                }
                SectionTitle("On your Today screen")
                Card(shape = RoundedCornerShape(24.dp)) {
                    ListRow("Groceries", "Milk, eggs, coffee", Icons.Filled.ShoppingCart, 0.3f)
                    HorizontalDivider(Modifier.padding(start = 72.dp))
                    ListRow("Workouts", "3 of 4 this week", Icons.Filled.Favorite, 0.75f, Modifier.coachMarkTarget("workouts"))
                    HorizontalDivider(Modifier.padding(start = 72.dp))
                    ListRow("Reading", "Chapter 12 of 30", Icons.Filled.Star, 0.4f)
                }
                SectionTitle("More lists")
                Card(shape = RoundedCornerShape(24.dp)) {
                    ListRow("Budget", "Monthly spending", Icons.Filled.DateRange, 0.6f)
                    HorizontalDivider(Modifier.padding(start = 72.dp))
                    ListRow("Travel", "Lisbon in March", Icons.Filled.Place, 0.1f)
                }
                Box(Modifier.height(120.dp))
            }
            ExtendedFloatingActionButton(
                onClick = {},
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("New list") },
                shape = CircleShape,
                containerColor = Rose,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp)
                    .coachMarkTarget("add"),
            )
        }
    }
    val coachMarkStyle = when (style) {
        DemoStyle.SpotlightCard, DemoStyle.InlineTip -> CoachMarkStyle.SpotlightCard
        DemoStyle.Popover -> CoachMarkStyle.Popover
        DemoStyle.Cutout -> CoachMarkStyle.Cutout()
        DemoStyle.Sheet -> CoachMarkStyle.Sheet
    }
    CoachMarkHost(tour, style = coachMarkStyle)
}

@Composable
private fun RoundIcon(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface),
    ) {
        Icon(icon, contentDescription = label, tint = Rose)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 16.dp, top = 8.dp),
    )
}

@Composable
private fun ListRow(title: String, subtitle: String, icon: ImageVector, progress: Float, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Rose.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, contentDescription = null, tint = Rose) }
        Column(modifier = Modifier.padding(start = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LinearProgressIndicator(
                progress = { progress },
                color = Rose,
                modifier = Modifier.fillMaxWidth(),
                drawStopIndicator = {},
            )
        }
    }
}
