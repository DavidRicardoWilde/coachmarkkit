package dev.coachmarkkit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * The moment after someone does the real thing for the first time: say what
 * they achieved, show it, and offer the natural next step while the value is
 * fresh. "First feed logged. Who else feeds Mia?"
 *
 * ```kotlin
 * Milestone(
 *     title = "Mia's first feed is logged",
 *     message = "Next time it's one tap from Home.",
 *     actionLabel = "Invite family", onAction = ::invite,
 *     secondaryLabel = "Just me for now", onSecondary = { showFirstWin = false },
 * ) {
 *     Text("Bottle · 90 ml")
 * }
 * ```
 *
 * To show it once, keep a key in a [CoachMarkStore]:
 * `if (!store.hasSeen("firstFeed")) { store.markSeen("firstFeed"); showFirstWin = true }`.
 *
 * @param icon Drawn in the badge; a tick if null.
 * @param content What was achieved, such as a summary of the new record. Optional.
 */
@Composable
@Suppress("LongParameterList")
public fun Milestone(
    title: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    message: String? = null,
    icon: ImageVector? = null,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
    theme: CoachMarkTheme = LocalCoachMarkTheme.current,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val resolved = theme.resolve()
    val haptics = LocalHapticFeedback.current
    val animate = animationsEnabled()
    val grow = remember { Animatable(if (animate) 0.6f else 1f) }
    LaunchedEffect(Unit) {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        grow.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
    }
    Column(
        modifier = modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(Modifier.size(112.dp).scale(grow.value).background(resolved.accent.copy(alpha = 0.14f), CircleShape))
            Box(Modifier.size(76.dp).background(resolved.accent, CircleShape), contentAlignment = Alignment.Center) {
                if (icon != null) {
                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
                } else {
                    OnboardingCheckGlyph(Color.White, 44.dp)
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = resolved.onSurface,
                modifier = Modifier.semantics { heading() },
            )
            message?.let { Text(it, textAlign = TextAlign.Center, color = resolved.onSurfaceVariant) }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, content = content)
        Spacer(Modifier.size(4.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            OnboardingPrimaryButton(actionLabel, "milestone.action", resolved, Modifier.fillMaxWidth(), onClick = onAction)
            if (secondaryLabel != null && onSecondary != null) {
                OnboardingTextButton(secondaryLabel, resolved.onSurfaceVariant, "milestone.secondary", onSecondary)
            }
        }
    }
}

/** False when the system's animator duration scale is 0, the Android form of Reduce Motion. */
@Composable
internal fun animationsEnabled(): Boolean {
    val context = androidx.compose.ui.platform.LocalContext.current
    return remember(context) {
        android.provider.Settings.Global.getFloat(
            context.contentResolver,
            android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) > 0f
    }
}
