package dev.coachmarkkit

import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.coachmarkkit.styles.CoachMarkTextButton

/**
 * A tip that takes its place in your layout instead of covering the screen.
 * Nothing is blocked and the page still scrolls. It remembers being
 * dismissed, so it shows once.
 *
 * ```kotlin
 * Column {
 *     CoachMarkInlineTip(
 *         id = "lists.new",
 *         title = "Your other lists live up here",
 *         message = "Tap the stack to switch lists.",
 *         actionLabel = "Show me",
 *         onAction = { tour.start() },
 *     )
 *     ListsView()
 * }
 * ```
 *
 * Pair it with `Modifier.coachMarkBeacon(active)` on the control it talks about.
 *
 * @param eyebrow The label over the title; "New" if null.
 * @param actionLabel A button that runs [onAction] and dismisses the tip.
 */
@Composable
@Suppress("LongParameterList")
public fun CoachMarkInlineTip(
    id: String,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    version: Int = 1,
    eyebrow: String? = null,
    actionLabel: String? = null,
    store: CoachMarkStore? = null,
    theme: CoachMarkTheme = LocalCoachMarkTheme.current,
    onAction: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val resolvedStore = remember(store, context) { store ?: SharedPreferencesCoachMarkStore.from(context) }
    val key = "$id.v$version"
    var dismissed by rememberSaveable(key) { mutableStateOf(!CoachMarkTour.isEnabled || resolvedStore.hasSeen(key)) }
    val resolved = theme.resolve()
    val accent = resolved.accent
    fun dismiss() {
        resolvedStore.markSeen(key)
        dismissed = true
    }
    AnimatedVisibility(visible = !dismissed, exit = fadeOut() + shrinkVertically(), modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(accent.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
                .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("✦", color = accent, style = MaterialTheme.typography.labelMedium)
                Text(
                    text = eyebrow ?: stringResource(R.string.coachMark_new),
                    color = accent,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() },
            )
            Text(text = message, style = MaterialTheme.typography.bodyMedium, color = resolved.onSurfaceVariant)
            Row(modifier = Modifier.offset(x = (-8).dp)) {
                if (actionLabel != null) {
                    CoachMarkTextButton(actionLabel, accent, "coachMark.inline.action") {
                        dismiss()
                        onAction?.invoke()
                    }
                }
                CoachMarkTextButton(
                    text = stringResource(R.string.coachMark_notNow),
                    color = resolved.onSurfaceVariant,
                    tag = "coachMark.inline.dismiss",
                    onClick = ::dismiss,
                )
            }
        }
    }
}

/**
 * A pulsing dot on this control's top end corner, to draw the eye to
 * something new. The pulse stops when the system turns animations off; the dot stays.
 */
public fun Modifier.coachMarkBeacon(active: Boolean): Modifier = composed {
    if (!active) return@composed this
    val accent = LocalCoachMarkTheme.current.resolve().accent
    val context = LocalContext.current
    val animate = remember(context) {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
    }
    val pulse = if (animate) {
        val transition = rememberInfiniteTransition(label = "beacon")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
            label = "pulse",
        ).value
    } else {
        null
    }
    drawWithContent {
        drawContent()
        val radius = 5.dp.toPx()
        val center = Offset(size.width + 3.dp.toPx() - radius, 3.dp.toPx() * -1 + radius)
        if (pulse != null) {
            drawCircle(
                color = accent.copy(alpha = 0.9f * (1 - pulse)),
                radius = radius * (1 + 2 * pulse),
                center = center,
                style = Stroke(2.dp.toPx()),
            )
        }
        drawCircle(accent, radius, center)
    }
}
