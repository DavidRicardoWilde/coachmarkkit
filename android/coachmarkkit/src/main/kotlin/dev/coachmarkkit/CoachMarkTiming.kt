package dev.coachmarkkit

import androidx.compose.runtime.Immutable
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * How long a coach mark waits, stays and holds the user.
 *
 * ```kotlin
 * CoachMarkTiming(autoDismiss = 5.seconds)
 * CoachMarkTiming(minimumDwell = 3.seconds)
 * ```
 *
 * @param autoDismiss Closes the tour after this long on one step, ending with
 *   [CoachMarkEnd.TimedOut]. Paused while a finger is on the coach mark or the
 *   app is in the background, and off while TalkBack runs, so time limits stay
 *   adjustable.
 * @param autoDismissIndicator How the remaining auto-dismiss time is drawn.
 * @param minimumDwell Next stays disabled, with a countdown, for this long on
 *   each step. Skip always works.
 * @param showDelay Waits this long after the control is found before
 *   showing, so the screen can settle.
 * @param patience Gives up, ending with [CoachMarkEnd.Unavailable], if no
 *   step's control appears on screen within this long.
 */
@Immutable
public data class CoachMarkTiming(
    val autoDismiss: Duration? = null,
    val autoDismissIndicator: CoachMarkProgressIndicator = CoachMarkProgressIndicator.Bar,
    val minimumDwell: Duration = Duration.ZERO,
    val showDelay: Duration = Duration.ZERO,
    val patience: Duration = 3.seconds,
)

/** How a style draws the time left before auto-dismiss. */
public enum class CoachMarkProgressIndicator {
    /** A bar that drains along the coach mark's foot. */
    Bar,

    /** A ring around the close button, where the style has one; a bar otherwise. */
    Ring,

    /** Nothing drawn. */
    Hidden,
}
