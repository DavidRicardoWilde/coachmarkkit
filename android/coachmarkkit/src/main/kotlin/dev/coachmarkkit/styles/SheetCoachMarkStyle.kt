package dev.coachmarkkit.styles

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.coachmarkkit.CoachMarkLayout
import dev.coachmarkkit.CoachMarkStyle
import dev.coachmarkkit.CoachMarkStyleScope
import dev.coachmarkkit.LocalResolvedTheme
import dev.coachmarkkit.R
import dev.coachmarkkit.ResolvedCoachMarkTheme

/**
 * The ring stays on the control while the explanation moves into a sheet at
 * the bottom of the screen, at thumb height, with segmented progress. When
 * the control is low on the screen the sheet comes from the top instead.
 * Best for steps with more to say, or one-handed use on large phones.
 */
public class SheetCoachMarkStyle : CoachMarkStyle {
    @Composable
    override fun Content(scope: CoachMarkStyleScope) {
        val theme = LocalResolvedTheme.current
        val density = LocalDensity.current
        val padding = with(density) { 8.dp.toPx() }
        val shape = scope.spotShape(density.density)
        val spot = CoachMarkLayout.spotBox(scope.target.toBox(), shape, padding)
        val spotRadius = CoachMarkLayout.cornerRadius(spot, shape, padding)
        val container = scope.container
        CoachMarkDim(theme.dim.copy(alpha = theme.dim.alpha * 0.75f), spot, spotRadius, scope::tapOutside)
        CoachMarkRing(spot, spotRadius, theme.ring, theme.ringWidth)
        key(scope.index) {
            var height by remember { mutableIntStateOf(0) }
            // From the top only when a bottom sheet would cover the control.
            val fromTop = height > 0 && spot.bottom + with(density) { 16.dp.toPx() } > container.height - height
            val maxWidth = with(density) { 560.dp.toPx() }
            val width = minOf(container.width, maxWidth)
            Box(
                modifier = Modifier
                    .at((container.width - width) / 2, if (fromTop) 0f else container.height - height)
                    .width(with(density) { width.toDp() })
                    .onSizeChanged { height = it.height }
                    .alpha(if (height > 0) 1f else 0f)
                    .pointerInput(Unit) { detectTapGestures { } },
            ) {
                SheetContent(scope, theme, fromTop)
            }
        }
    }
}

@Composable
private fun SheetContent(scope: CoachMarkStyleScope, theme: ResolvedCoachMarkTheme, fromTop: Boolean) {
    val step = scope.step
    val density = LocalDensity.current
    val radius = 28.dp
    val shape = if (fromTop) {
        RoundedCornerShape(bottomStart = radius, bottomEnd = radius)
    } else {
        RoundedCornerShape(topStart = radius, topEnd = radius)
    }
    val safeTop = with(density) { scope.safeArea.top.toDp() }
    val safeBottom = with(density) { scope.safeArea.bottom.toDp() }
    Surface(shape = shape, color = theme.surface, shadowElevation = 16.dp) {
        Box {
            Column(
                modifier = Modifier.padding(
                    start = 24.dp,
                    end = 24.dp,
                    top = if (fromTop) safeTop + 8.dp else 10.dp,
                    bottom = if (fromTop) 16.dp else maxOf(safeBottom, 16.dp),
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .size(width = 36.dp, height = 5.dp)
                        .background(theme.onSurface.copy(alpha = 0.18f), CircleShape),
                )
                if (scope.isTour) CoachMarkSegments(scope, theme.onSurface.copy(alpha = 0.14f))
                step.eyebrow?.let {
                    Text(
                        text = it.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.72.sp,
                        color = scope.accent,
                    )
                }
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = theme.onSurface,
                    modifier = Modifier.semantics { heading() },
                )
                Text(text = step.message, style = MaterialTheme.typography.bodyLarge, color = theme.onSurfaceVariant)
                Column(modifier = Modifier.padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (step.action != null) {
                        CoachMarkActionButton(scope, theme.primaryFill, theme.primaryLabel, Modifier.fillMaxWidth())
                        CoachMarkPrimaryButton(
                            scope = scope,
                            fill = theme.onSurface.copy(alpha = 0.08f),
                            label = theme.onSurface,
                            waitingLabel = theme.onSurface,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        CoachMarkPrimaryButton(
                            scope = scope,
                            fill = theme.primaryFill,
                            label = theme.primaryLabel,
                            waitingLabel = theme.onSurface,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (scope.canGoBack) {
                            CoachMarkTextButton(
                                text = stringResource(R.string.coachMark_back),
                                color = theme.onSurfaceVariant,
                                tag = "coachMark.back",
                                onClick = scope::back,
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        if (scope.showsSkip) {
                            CoachMarkTextButton(
                                text = stringResource(R.string.coachMark_skipTour),
                                color = theme.onSurfaceVariant,
                                tag = "coachMark.skip",
                                onClick = scope::skip,
                            )
                        }
                    }
                }
            }
            CoachMarkAutoDismissBar(scope, scope.accent)
        }
    }
}
