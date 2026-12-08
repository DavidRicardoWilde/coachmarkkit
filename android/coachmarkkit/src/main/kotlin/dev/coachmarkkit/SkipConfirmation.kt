package dev.coachmarkkit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** One thing that waits when someone skips setup, for [SkipConfirmation]. */
@Immutable
public data class SkipConsequence(
    val id: String,
    val icon: ImageVector,
    val title: String,
    val detail: String? = null,
)

/**
 * An honest exit from onboarding: what skipping leaves undone, a short way to
 * do the essentials, and the skip itself, never hidden. Show it in a bottom
 * sheet when someone taps Skip.
 *
 * ```kotlin
 * ModalBottomSheet(onDismissRequest = { confirmSkip = false }) {
 *     SkipConfirmation(
 *         title = "Explore first? Sure.",
 *         message = "Here's what waits until you finish. You can do each from Home later.",
 *         consequences = listOf(SkipConsequence("backup", Icons.Outlined.CloudOff, "Backup is off", "Records stay only on this phone.")),
 *         continueLabel = "Quick start · 30 seconds",
 *         onContinue = ::showQuickStart,
 *         onSkip = ::enterApp,
 *     )
 * }
 * ```
 *
 * @param continueLabel The way back in, such as "Quick start".
 * @param skipLabel The exit; "Skip for now" if null.
 */
@Composable
@Suppress("LongParameterList")
public fun SkipConfirmation(
    title: String,
    consequences: List<SkipConsequence>,
    continueLabel: String,
    onContinue: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
    message: String? = null,
    skipLabel: String? = null,
    theme: CoachMarkTheme = LocalCoachMarkTheme.current,
) {
    val resolved = theme.resolve()
    Column(modifier = modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = resolved.onSurface,
                modifier = Modifier.semantics { heading() },
            )
            message?.let { Text(it, color = resolved.onSurfaceVariant) }
        }
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            consequences.forEach { item ->
                Row(
                    modifier = Modifier.semantics(mergeDescendants = true) {},
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    OnboardingIconTile(item.icon, resolved.accent, 36.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(item.title, fontWeight = FontWeight.SemiBold, color = resolved.onSurface)
                        item.detail?.let {
                            Text(it, style = MaterialTheme.typography.bodyMedium, color = resolved.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            OnboardingPrimaryButton(continueLabel, "skipConfirmation.continue", resolved, Modifier.fillMaxWidth(), onClick = onContinue)
            OnboardingTextButton(
                text = skipLabel ?: stringResource(R.string.onboarding_skipForNow),
                color = resolved.onSurfaceVariant,
                tag = "skipConfirmation.skip",
                onClick = onSkip,
            )
        }
    }
}
