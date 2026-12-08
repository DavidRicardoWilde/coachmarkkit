package dev.coachmarkkit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * The frame of a full-screen onboarding step: eyebrow, title and message at
 * the top, your content in the middle (it scrolls), and the buttons pinned to
 * the bottom. The welcome, the "two paths" question, a quick start form and a
 * guided first entry all fit in it.
 *
 * ```kotlin
 * OnboardingPage(
 *     eyebrow = "Step 1 · Baby",
 *     title = "What stage is your baby at?",
 *     actionLabel = "Set up · about 2 min", actionEnabled = stage != null, onAction = ::setUp,
 *     secondaryLabel = "Explore the app first", onSecondary = ::explore,
 * ) {
 *     OnboardingChoiceList(stages, selection = stage, onSelect = { stage = it })
 * }
 * ```
 *
 * @param actionEnabled Turn off the primary button until the step is answered.
 * @param footnote A line under the buttons, such as "Home keeps a short setup list until you're done".
 */
@Composable
@Suppress("LongParameterList")
public fun OnboardingPage(
    title: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    message: String? = null,
    actionEnabled: Boolean = true,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
    footnote: String? = null,
    theme: CoachMarkTheme = LocalCoachMarkTheme.current,
    content: @Composable ColumnScope.() -> Unit,
) {
    val resolved = theme.resolve()
    Column(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    eyebrow?.let {
                        Text(it, color = resolved.accent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        title,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = resolved.onSurface,
                        modifier = Modifier.semantics { heading() },
                    )
                    message?.let { Text(it, color = resolved.onSurfaceVariant) }
                }
                Column(content = content)
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(resolved.surface),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                OnboardingPrimaryButton(
                    actionLabel,
                    "onboardingPage.action",
                    resolved,
                    Modifier.fillMaxWidth(),
                    enabled = actionEnabled,
                    onClick = onAction,
                )
                if (secondaryLabel != null && onSecondary != null) {
                    OnboardingTextButton(secondaryLabel, resolved.onSurfaceVariant, "onboardingPage.secondary", onSecondary)
                }
                footnote?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = resolved.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
        }
    }
}
