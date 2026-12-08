package dev.coachmarkkit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * One option of an [OnboardingChoiceList].
 *
 * @param badge A small label beside the title, such as "Recommended".
 */
@Immutable
public data class OnboardingChoice<T>(
    val id: T,
    val title: String,
    val detail: String? = null,
    val icon: ImageVector? = null,
    val badge: String? = null,
    val isEnabled: Boolean = true,
)

/**
 * Large, tappable options for the one question onboarding has to ask, such as
 * "Where are you in the journey?", "How do you want to back up?" or "New here,
 * or joining someone?". One can be picked at a time.
 *
 * ```kotlin
 * var stage by remember { mutableStateOf<Stage?>(null) }
 * OnboardingChoiceList(
 *     choices = listOf(
 *         OnboardingChoice(Stage.Pregnant, "Pregnant", detail = "Week by week"),
 *         OnboardingChoice(Stage.Born, "Baby is here"),
 *     ),
 *     selection = stage,
 *     onSelect = { stage = it },
 * )
 * ```
 */
@Composable
public fun <T> OnboardingChoiceList(
    choices: List<OnboardingChoice<T>>,
    selection: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    theme: CoachMarkTheme = LocalCoachMarkTheme.current,
) {
    val resolved = theme.resolve()
    val accent = resolved.accent
    val haptics = LocalHapticFeedback.current
    Column(modifier = modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        choices.forEach { choice ->
            val selected = selection == choice.id
            val shape = RoundedCornerShape(18.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .clip(shape)
                    .background(if (selected) accent.copy(alpha = 0.08f) else resolved.surface)
                    .border(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) accent else resolved.onSurface.copy(alpha = 0.1f),
                        shape = shape,
                    )
                    .selectable(selected = selected, enabled = choice.isEnabled, role = Role.RadioButton) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(choice.id)
                    }
                    .alpha(if (choice.isEnabled) 1f else 0.5f)
                    .padding(14.dp)
                    .testTag("onboardingChoice.${choice.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                choice.icon?.let { OnboardingIconTile(it, accent, 44.dp) }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(choice.title, fontWeight = FontWeight.SemiBold, color = resolved.onSurface)
                        choice.badge?.let {
                            Text(
                                it,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                                modifier = Modifier
                                    .background(accent.copy(alpha = 0.14f), CircleShape)
                                    .padding(horizontal = 7.dp, vertical = 3.dp),
                            )
                        }
                    }
                    choice.detail?.let {
                        Text(it, style = MaterialTheme.typography.bodyMedium, color = resolved.onSurfaceVariant)
                    }
                }
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .border(2.dp, if (selected) accent else resolved.onSurface.copy(alpha = 0.25f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) Box(Modifier.size(12.dp).background(accent, CircleShape))
                }
            }
        }
    }
}
