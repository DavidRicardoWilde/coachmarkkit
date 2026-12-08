package dev.coachmarkkit.styles

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.coachmarkkit.CoachMarkLayout
import dev.coachmarkkit.CoachMarkProgressIndicator
import dev.coachmarkkit.CoachMarkStyle
import dev.coachmarkkit.CoachMarkStyleScope
import dev.coachmarkkit.LocalResolvedTheme
import dev.coachmarkkit.R
import dev.coachmarkkit.ResolvedCoachMarkTheme

/**
 * A deep dim with a soft-edged hole shaped to the target, and the
 * explanation set straight on the dark in large white type. Best for
 * explaining a region, a card or a row rather than one button.
 *
 * @param feather How soft the hole's edge is.
 */
public class CutoutCoachMarkStyle(private val feather: Dp = DefaultFeather) : CoachMarkStyle {
    @Composable
    override fun Content(scope: CoachMarkStyleScope) {
        val theme = LocalResolvedTheme.current
        val density = LocalDensity.current
        val metrics = remember(density) {
            CoachMarkLayout.Metrics(gutter = 24f, maxCardWidth = 420f, spotPadding = 12f, gap = 28f, arrowHeight = 0f)
                .scaled(density.density)
        }
        key(scope.index) {
            var height by remember { mutableIntStateOf(0) }
            val layout = CoachMarkLayout.of(
                target = scope.target.toBox(),
                containerWidth = scope.container.width,
                containerHeight = scope.container.height,
                safeArea = scope.safeArea,
                cardHeight = height.toFloat(),
                shape = scope.spotShape(density.density),
                metrics = metrics,
            )
            if (layout != null) {
                val measured = height > 0
                CoachMarkDim(theme.deepDim, layout.spot, layout.spotCornerRadius, scope::tapOutside, feather)
                if (measured) Leader(layout)
                Box(
                    modifier = Modifier
                        .at(layout.card.left, layout.card.top)
                        .width(with(density) { layout.card.width.toDp() })
                        .onSizeChanged { height = it.height }
                        .alpha(if (measured) 1f else 0f)
                        // A soft second layer of dim behind the words, so busy content
                        // under the text never competes with it.
                        .softScrim(theme.deepDim, spread = 32.dp, radius = 48.dp)
                        // Taps on the words don't fall through to the dim and skip the tour.
                        .pointerInput(Unit) { detectTapGestures { } },
                ) {
                    CutoutText(scope, theme)
                }
            }
        }
    }

    public companion object {
        public val DefaultFeather: Dp = 10.dp
    }
}

/** A hairline from the spotlight to the text. */
@Composable
private fun Leader(layout: CoachMarkLayout) {
    Canvas(Modifier.fillMaxSize()) {
        val inset = 4.dp.toPx()
        val below = layout.edge == CoachMarkLayout.Edge.Below
        val top = if (below) layout.spot.bottom + inset else layout.card.bottom + inset
        val bottom = if (below) layout.card.top - inset else layout.spot.top - inset
        if (bottom <= top) return@Canvas
        val x = (layout.spot.left + 24.dp.toPx()).coerceIn(layout.card.left + 2, layout.card.right - 2)
        drawLine(Color.White.copy(alpha = 0.55f), Offset(x, top), Offset(x, bottom), strokeWidth = 1.dp.toPx())
    }
}

@Composable
private fun CutoutText(scope: CoachMarkStyleScope, theme: ResolvedCoachMarkTheme) {
    val step = scope.step
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val overline = if (scope.isTour) scope.positionLabel() else step.eyebrow
        if (overline != null) {
            Text(
                overline,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.7f),
            )
        }
        Text(
            text = step.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = step.message,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.82f),
        )
        val progress = scope.autoDismissProgress
        if (progress != null && scope.autoDismissIndicator != CoachMarkProgressIndicator.Hidden) {
            CoachMarkAutoDismissLine(progress, Color.White.copy(alpha = 0.7f))
        }
        Row(
            modifier = Modifier.padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val action = step.action
            if (action != null) {
                Box(
                    modifier = Modifier
                        .heightIn(min = 46.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable(role = Role.Button, onClick = scope::runAction)
                        .padding(horizontal = 20.dp)
                        .testTag("coachMark.action"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(action.label, color = Color(0xFF1A1A1A), fontWeight = FontWeight.SemiBold)
                }
            }
            CoachMarkPrimaryButton(
                scope = scope,
                fill = if (action == null) Color.White else Color.White.copy(alpha = 0.2f),
                label = if (action == null) Color(0xFF1A1A1A) else Color.White,
                waitingLabel = Color.White,
                height = 46.dp,
            )
            if (scope.canGoBack) {
                CoachMarkTextButton(
                    text = stringResource(R.string.coachMark_back),
                    color = Color.White.copy(alpha = 0.75f),
                    tag = "coachMark.back",
                    onClick = scope::back,
                )
            }
            Spacer(Modifier.weight(1f))
            if (scope.showsSkip) {
                CoachMarkTextButton(
                    text = stringResource(R.string.coachMark_skip),
                    color = Color.White.copy(alpha = 0.75f),
                    tag = "coachMark.skip",
                    onClick = scope::skip,
                )
            }
        }
    }
}
