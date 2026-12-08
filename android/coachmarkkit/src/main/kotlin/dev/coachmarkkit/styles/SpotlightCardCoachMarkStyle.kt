package dev.coachmarkkit.styles

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.coachmarkkit.CoachMarkLayout
import dev.coachmarkkit.CoachMarkStyle
import dev.coachmarkkit.CoachMarkStyleScope
import dev.coachmarkkit.LocalResolvedTheme
import dev.coachmarkkit.R
import dev.coachmarkkit.ResolvedCoachMarkTheme

/**
 * The default: the screen dims, a ring lights the control, and a card beside
 * it carries an eyebrow, title, message, step dots and Next. Skip tour
 * floats on the dim. Best for first-run tours of two or three stops.
 */
public class SpotlightCardCoachMarkStyle : CoachMarkStyle {
    @Composable
    override fun Content(scope: CoachMarkStyleScope) {
        val theme = LocalResolvedTheme.current
        val density = LocalDensity.current
        val metrics = remember(density) { CoachMarkLayout.Metrics().scaled(density.density) }
        // A fresh measurement per step, so a size left over from the last step is never used.
        key(scope.index) {
            var cardHeight by remember { mutableIntStateOf(0) }
            var skipSize by remember {
                mutableStateOf(with(density) { IntSize(96.dp.roundToPx(), 36.dp.roundToPx()) })
            }
            val layout = CoachMarkLayout.of(
                target = scope.target.toBox(),
                containerWidth = scope.container.width,
                containerHeight = scope.container.height,
                safeArea = scope.safeArea,
                cardHeight = cardHeight.toFloat(),
                shape = scope.spotShape(density.density),
                skipWidth = if (scope.showsSkip) skipSize.width.toFloat() else null,
                skipHeight = skipSize.height.toFloat(),
                metrics = metrics,
            )
            if (layout != null) {
                val measured = cardHeight > 0
                CoachMarkDim(theme.dim, layout.spot, layout.spotCornerRadius, scope::tapOutside)
                CoachMarkRing(layout.spot, layout.spotCornerRadius, theme.ring, theme.ringWidth)
                if (measured) Canvas(Modifier.fillMaxSize()) { coachMarkArrow(layout, metrics, theme.surface) }
                Box(
                    modifier = Modifier
                        .at(layout.card.left, layout.card.top)
                        .width(with(density) { layout.card.width.toDp() })
                        .onSizeChanged { cardHeight = it.height }
                        // Hidden for the one pass before its height is known, so it
                        // never flashes on the wrong side of the control.
                        .alpha(if (measured) 1f else 0f),
                ) {
                    SpotlightCard(scope, theme)
                }
                layout.skip?.let { skip ->
                    CoachMarkSkipPill(
                        onClick = scope::skip,
                        modifier = Modifier
                            .at(skip.left, skip.top)
                            .onSizeChanged { skipSize = it }
                            .alpha(if (measured) 1f else 0f),
                    )
                }
            }
        }
    }
}

/** The card: eyebrow and step dots, title, message, then Back, the step's own action and Next. */
@Composable
private fun SpotlightCard(scope: CoachMarkStyleScope, theme: ResolvedCoachMarkTheme) {
    val step = scope.step
    Surface(
        shape = RoundedCornerShape(theme.cornerRadius),
        color = theme.surface,
        shadowElevation = 16.dp,
    ) {
        Box {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (step.eyebrow != null || scope.isTour) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = step.eyebrow.orEmpty().uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.72.sp,
                            color = scope.accent,
                            modifier = Modifier.weight(1f),
                        )
                        if (scope.isTour) CoachMarkStepDots(scope, theme.onSurface.copy(alpha = 0.2f))
                    }
                }
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = theme.onSurface,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = step.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.onSurfaceVariant,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (scope.canGoBack) {
                        CoachMarkTextButton(
                            text = stringResource(R.string.coachMark_back),
                            color = theme.onSurfaceVariant,
                            tag = "coachMark.back",
                            onClick = scope::back,
                        )
                    }
                    if (step.action != null) {
                        CoachMarkActionButton(scope, theme.primaryFill, theme.primaryLabel, Modifier.weight(1f))
                        CoachMarkPrimaryButton(
                            scope = scope,
                            fill = theme.onSurface.copy(alpha = 0.08f),
                            label = theme.onSurface,
                            waitingLabel = theme.onSurface,
                        )
                    } else {
                        CoachMarkPrimaryButton(
                            scope = scope,
                            fill = theme.primaryFill,
                            label = theme.primaryLabel,
                            waitingLabel = theme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            CoachMarkAutoDismissBar(scope, scope.accent)
        }
    }
}
