package dev.coachmarkkit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp

/**
 * Coaching for the first time someone uses a feature: a few numbered
 * instructions beside the real controls, ticked off as they go, and gone for
 * good once they finish. Learning by doing, not by reading a tour.
 *
 * ```kotlin
 * val guide = rememberFirstUseGuide(
 *     id = "kicks",
 *     steps = listOf("Lie on your side, somewhere quiet", "Tap the circle each time you feel a move", "Tap Finish when you're done"),
 * )
 * Column {
 *     FirstUseGuideView(guide)
 *     KickCounter(onFirstTap = { guide.advanceTo(2) }, onSave = { guide.finish() })
 * }
 * ```
 */
@Stable
public class FirstUseGuide(
    /** Names the guide in the store. */
    public val id: String,
    steps: List<String>,
    public var store: CoachMarkStore,
    /** Bump to show a changed guide again. */
    public val version: Int = 1,
) {
    public var steps: List<String> by mutableStateOf(steps)

    /** The step being done now, from 0. */
    public var currentStep: Int by mutableIntStateOf(0)
        private set

    /** Finished, now or in an earlier session. */
    public var isFinished: Boolean by mutableStateOf(store.hasSeen("$id.v$version"))
        private set

    /** The guide should be on screen. */
    public val isActive: Boolean get() = CoachMarkTour.isEnabled && !isFinished

    /** Ticks off the current step. Past the last one it does nothing; call [finish]. */
    public fun advance() {
        advanceTo(currentStep + 1)
    }

    /** Moves to [step], ticking off the ones before it. Never moves back. */
    public fun advanceTo(step: Int) {
        val target = minOf(step, steps.size)
        if (target > currentStep) currentStep = target
    }

    /** The person did the real thing: hide the guide for good. */
    public fun finish() {
        store.markSeen("$id.v$version")
        currentStep = steps.size
        isFinished = true
    }

    /** Shows the guide again from the first step. */
    public fun reset() {
        store.reset("$id.v$version")
        currentStep = 0
        isFinished = false
    }
}

/** Remembers a [FirstUseGuide]. */
@Composable
public fun rememberFirstUseGuide(
    id: String,
    steps: List<String>,
    version: Int = 1,
    store: CoachMarkStore? = null,
): FirstUseGuide {
    val context = LocalContext.current
    val guide = remember(id, version) {
        FirstUseGuide(id, steps, store ?: SharedPreferencesCoachMarkStore.from(context), version)
    }
    SideEffect {
        if (guide.steps != steps) guide.steps = steps
        if (store != null) guide.store = store
    }
    return guide
}

/**
 * The numbered steps of a [FirstUseGuide], as a card in your layout. Done
 * steps are ticked and the current one stands out. Draws nothing once the
 * guide is finished.
 *
 * @param title A heading over the steps, such as "Your first count". Optional.
 * @param footnote The line under the steps; "These tips go away once you've done it." if null.
 */
@Composable
public fun FirstUseGuideView(
    guide: FirstUseGuide,
    modifier: Modifier = Modifier,
    title: String? = null,
    footnote: String? = null,
    theme: CoachMarkTheme = LocalCoachMarkTheme.current,
) {
    val resolved = theme.resolve()
    val accent = resolved.accent
    AnimatedVisibility(visible = guide.isActive, exit = fadeOut() + shrinkVertically(), modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(accent.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (title != null) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = resolved.onSurface,
                    modifier = Modifier.semantics { heading() },
                )
            }
            guide.steps.forEachIndexed { index, step ->
                val state = when {
                    index < guide.currentStep -> GuideRowState.Done
                    index == guide.currentStep -> GuideRowState.Current
                    else -> GuideRowState.Upcoming
                }
                FirstUseGuideRow(index + 1, guide.steps.size, step, state, resolved)
            }
            Text(
                footnote ?: stringResource(R.string.onboarding_guide_footnote),
                style = MaterialTheme.typography.bodySmall,
                color = resolved.onSurfaceVariant,
            )
        }
    }
}

private enum class GuideRowState { Done, Current, Upcoming }

@Composable
private fun FirstUseGuideRow(number: Int, total: Int, text: String, state: GuideRowState, theme: ResolvedCoachMarkTheme) {
    val accent = theme.accent
    val position = stringResource(R.string.coachMark_step, number, total)
    val done = stringResource(R.string.coachMark_done)
    Row(
        modifier = Modifier.clearAndSetSemantics {
            contentDescription = "$position, $text"
            if (state == GuideRowState.Done) stateDescription = done
        },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        val fill = when (state) {
            GuideRowState.Current -> accent
            GuideRowState.Done -> accent.copy(alpha = 0.18f)
            GuideRowState.Upcoming -> accent.copy(alpha = 0.08f)
        }
        Box(Modifier.size(24.dp).background(fill, CircleShape), contentAlignment = Alignment.Center) {
            if (state == GuideRowState.Done) {
                OnboardingCheckGlyph(accent, 16.dp)
            } else {
                Text(
                    number.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (state == GuideRowState.Current) Color.White else accent,
                )
            }
        }
        Text(
            text,
            fontWeight = if (state == GuideRowState.Current) FontWeight.SemiBold else FontWeight.Normal,
            color = if (state == GuideRowState.Upcoming) theme.onSurfaceVariant else theme.onSurface,
            textDecoration = if (state == GuideRowState.Done) TextDecoration.LineThrough else null,
            modifier = Modifier.padding(top = 1.dp),
        )
    }
}
