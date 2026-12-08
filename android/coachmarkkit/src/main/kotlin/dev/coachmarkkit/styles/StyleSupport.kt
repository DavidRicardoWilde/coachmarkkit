package dev.coachmarkkit.styles

import androidx.compose.ui.geometry.Rect
import dev.coachmarkkit.CoachMarkLayout
import dev.coachmarkkit.CoachMarkStyleScope
import dev.coachmarkkit.inPixels

internal fun Rect.toBox(): CoachMarkLayout.Box = CoachMarkLayout.Box(left, top, width, height)

internal fun CoachMarkLayout.Box.toRect(): Rect = Rect(left, top, right, bottom)

internal fun CoachMarkStyleScope.spotShape(density: Float): CoachMarkLayout.SpotShape = step.shape.inPixels(density)
