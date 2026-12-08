package dev.coachmarkkit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * A [Nudge] as a card in your layout: what's at stake, one action, and "Not
 * now". Put it where the moment is, such as at the top of a list that just
 * grew; it draws nothing when the nudge isn't due.
 *
 * @param condition Your trigger. The card shows when it holds and the nudge is due.
 * @param footnote A line under the buttons, such as "Asks once more after a week". Optional.
 * @param onAction Runs after the nudge is recorded as accepted.
 */
@Composable
@Suppress("LongParameterList")
public fun NudgeCard(
    nudge: Nudge,
    condition: Boolean,
    title: String,
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    footnote: String? = null,
    theme: CoachMarkTheme = LocalCoachMarkTheme.current,
) {
    val resolved = theme.resolve()
    AnimatedVisibility(
        visible = nudge.isDue(condition),
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .onboardingCard(resolved)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                icon?.let { OnboardingIconTile(it, resolved.accent) }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = resolved.onSurface,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(message, style = MaterialTheme.typography.bodyMedium, color = resolved.onSurfaceVariant)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OnboardingPrimaryButton(actionLabel, "nudge.action", resolved) {
                    nudge.accept()
                    onAction()
                }
                OnboardingTextButton(
                    text = stringResource(R.string.coachMark_notNow),
                    color = resolved.onSurfaceVariant,
                    tag = "nudge.decline",
                    onClick = { nudge.decline() },
                )
            }
            footnote?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = resolved.onSurfaceVariant) }
        }
    }
}
