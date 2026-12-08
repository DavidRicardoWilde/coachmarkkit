package dev.coachmarkkit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import dev.coachmarkkit.styles.CutoutCoachMarkStyle
import dev.coachmarkkit.styles.PopoverCoachMarkStyle
import dev.coachmarkkit.styles.SheetCoachMarkStyle
import dev.coachmarkkit.styles.SpotlightCardCoachMarkStyle

/**
 * Draws a coach mark: the dim, the spotlight and the explanation.
 *
 * The tour does the anchoring, timing and moving between steps; a style only
 * draws, from the scope it is given. Four come built in:
 *
 * ```kotlin
 * CoachMarkHost(tour, style = CoachMarkStyle.SpotlightCard) // the default
 * CoachMarkHost(tour, style = CoachMarkStyle.Popover)
 * CoachMarkHost(tour, style = CoachMarkStyle.Cutout())
 * CoachMarkHost(tour, style = CoachMarkStyle.Sheet)
 * ```
 *
 * and [CoachMarkInlineTip] sits in your layout instead of over it. Write
 * your own by implementing this interface; [CoachMarkLayout] places a card
 * beside the target for you.
 */
@Stable
public interface CoachMarkStyle {
    /**
     * True if the coach mark dims the screen and takes every touch. A style
     * that returns false must report the part that takes touches with
     * [CoachMarkStyleScope.setInteractiveBounds]; touches elsewhere go to the app.
     */
    public val blocksInteraction: Boolean get() = true

    /** Draws the current step over the whole window, in the overlay's pixels. */
    @Composable
    public fun Content(scope: CoachMarkStyleScope)

    public companion object {
        /** The dimmed spotlight with a card beside the control. The default. */
        public val SpotlightCard: CoachMarkStyle = SpotlightCardCoachMarkStyle()

        /** A bubble pointing at the control, with no dim and nothing blocked. */
        public val Popover: CoachMarkStyle = PopoverCoachMarkStyle()

        /** A ring on the control and the explanation in a sheet at the bottom (or top). */
        public val Sheet: CoachMarkStyle = SheetCoachMarkStyle()

        /** A soft-edged hole in a deep dim, with the text set on the dark. */
        @Suppress("FunctionName")
        public fun Cutout(feather: androidx.compose.ui.unit.Dp = CutoutCoachMarkStyle.DefaultFeather): CoachMarkStyle =
            CutoutCoachMarkStyle(feather)
    }
}

/** What a style needs to draw one step, and the actions its buttons run. Values are live. */
@Stable
public class CoachMarkStyleScope internal constructor(
    private val tour: CoachMarkTour,
    /** The control's bounds, in the overlay's pixels. */
    public val target: Rect,
    public val container: Size,
    public val safeArea: CoachMarkLayout.Insets,
    private val themeAccent: Color,
    private val onInteractiveBounds: (Rect) -> Unit,
) {
    public val step: CoachMarkStep get() = tour.step

    /** Zero-based position of the step. */
    public val index: Int get() = tour.index
    public val count: Int get() = tour.steps.size
    public val isTour: Boolean get() = tour.isTour
    public val isLastStep: Boolean get() = tour.isLastStep
    public val canGoBack: Boolean get() = tour.canGoBack

    /** The step's accent, else the theme's, else the Material primary. */
    public val accent: Color get() = step.accent ?: themeAccent

    /** False while the minimum dwell counts down. */
    public val canAdvance: Boolean get() = tour.canAdvance

    /** 0 when a step appears, 1 when Next is allowed. */
    public val dwellProgress: Float get() = tour.dwellProgress.toFloat()

    /** Whole seconds left before Next is allowed. */
    public val dwellRemaining: Int get() = tour.dwellRemaining

    /** 1 when a step appears, falling to 0; null with no auto-dismiss or while TalkBack runs. */
    public val autoDismissProgress: Float? get() = tour.autoDismissProgress?.toFloat()
    public val autoDismissIndicator: CoachMarkProgressIndicator get() = tour.timing.autoDismissIndicator

    /** Shows Skip tour: on a tour, until its last step. */
    public val showsSkip: Boolean get() = isTour && !isLastStep

    /** Next on every step but the last; Done on a tour's last step; Got it on a single coach mark. */
    @Composable
    public fun closingLabel(): String = stringResource(
        when {
            !isLastStep -> R.string.coachMark_next
            isTour -> R.string.coachMark_done
            else -> R.string.coachMark_gotIt
        },
    )

    /** "2 of 3", localized. */
    @Composable
    public fun positionLabel(): String = stringResource(R.string.coachMark_step, index + 1, count)

    /** "Next in 3", localized, while the minimum dwell counts down; else [closingLabel]. */
    @Composable
    public fun primaryLabel(): String =
        if (canAdvance) closingLabel() else stringResource(R.string.coachMark_nextIn, dwellRemaining)

    public fun next(): Unit = tour.next()
    public fun back(): Unit = tour.back()
    public fun skip(): Unit = tour.skip()
    public fun runAction(): Unit = tour.runAction()

    /** For a tap on the dim: skips a tour, closes a single coach mark. */
    public fun tapOutside(): Unit = tour.tapOutside()

    /** For styles that don't block the screen: the bounds, in the overlay's pixels, that take touches. */
    public fun setInteractiveBounds(bounds: Rect): Unit = onInteractiveBounds(bounds)
}
