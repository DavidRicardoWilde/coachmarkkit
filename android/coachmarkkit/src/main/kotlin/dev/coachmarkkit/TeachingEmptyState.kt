package dev.coachmarkkit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * An empty screen that teaches: what will appear here, why it's worth it, and
 * the one step that gets there. Use it where a list or a feed is empty on
 * first visit, instead of an explanation up front.
 *
 * ```kotlin
 * if (entries.isEmpty()) {
 *     TeachingEmptyState(
 *         icon = Icons.Outlined.Book,
 *         title = "Moments worth sharing",
 *         message = "Write a line, add a photo, mark a first.",
 *         actionLabel = "Write the first entry", onAction = ::compose,
 *         secondaryLabel = "Create a family to share", onSecondary = ::createFamily,
 *         footnote = "Journal stays private until you create a family.",
 *     )
 * }
 * ```
 */
@Composable
@Suppress("LongParameterList")
public fun TeachingEmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
    footnote: String? = null,
    theme: CoachMarkTheme = LocalCoachMarkTheme.current,
) {
    val resolved = theme.resolve()
    Column(
        modifier = modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(
            modifier = Modifier.widthIn(max = 420.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            OnboardingIconTile(icon, resolved.accent, 64.dp)
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = resolved.onSurface,
                modifier = Modifier.semantics { heading() },
            )
            Text(message, textAlign = TextAlign.Center, color = resolved.onSurfaceVariant)
            if (actionLabel != null && onAction != null) {
                OnboardingPrimaryButton(
                    actionLabel,
                    "emptyState.action",
                    resolved,
                    Modifier.fillMaxWidth().widthIn(max = 320.dp).padding(top = 6.dp),
                    onClick = onAction,
                )
            }
            if (secondaryLabel != null && onSecondary != null) {
                OnboardingTextButton(secondaryLabel, resolved.accent, "emptyState.secondary", onSecondary)
            }
            footnote?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = resolved.onSurfaceVariant,
                )
            }
        }
    }
}
