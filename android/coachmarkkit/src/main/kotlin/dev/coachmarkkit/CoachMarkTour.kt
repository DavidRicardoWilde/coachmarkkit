package dev.coachmarkkit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.time.Duration
import kotlin.time.Duration.Companion.nanoseconds

/**
 * A coach mark or a tour of several: its steps, timing, where it is, and
 * whether it has been seen.
 *
 * Remember one, draw it with [CoachMarkHost], tag each control with
 * `Modifier.coachMarkTarget(id)`, then start it:
 *
 * ```kotlin
 * val tour = rememberCoachMarkTour(
 *     id = "lists",
 *     steps = listOf(CoachMarkStep(target = "switcher", title = "Switch lists here", message = "…")),
 * )
 * ListsScreen()
 * CoachMarkHost(tour)
 * LaunchedEffect(Unit) { tour.startIfNeeded() }
 * ```
 *
 * A step whose control isn't on screen is passed over. Nothing shows, and no
 * touch is blocked, until a step's control is found.
 */
@Stable
public class CoachMarkTour(
    /** Names the tour in the store and in events. */
    public val id: String,
    steps: List<CoachMarkStep>,
    public var store: CoachMarkStore,
    /** Bump to show a changed tour again to people who saw an older one. */
    public val version: Int = 1,
    timing: CoachMarkTiming = CoachMarkTiming(),
) {
    public enum class Phase {
        /** Not started, or ended. */
        Idle,

        /** Started; looking for a step's control on screen. */
        Waiting,

        /** A step is on screen. */
        Showing,
    }

    public var steps: List<CoachMarkStep> by mutableStateOf(steps)
    public var timing: CoachMarkTiming by mutableStateOf(timing)

    /** Every step shown and how the tour ended, for analytics or logging. */
    public var onEvent: ((CoachMarkEvent) -> Unit)? = null

    public var phase: Phase by mutableStateOf(Phase.Idle)
        private set

    /** The step on screen, or the one the tour is waiting to show. */
    public var index: Int by mutableIntStateOf(0)
        private set

    // Updated every frame by the host while the tour runs.
    internal var target: Rect? by mutableStateOf(null)
        private set
    internal var container: Size by mutableStateOf(Size.Zero)
    internal var isTouching: Boolean = false
    internal var isAppActive: Boolean = true
    internal var isAccessibilityRunning: Boolean = false

    private var available: List<Boolean> by mutableStateOf(emptyList())
    internal var dwellProgress: Double by mutableDoubleStateOf(1.0)
        private set
    internal var dwellRemaining: Int by mutableIntStateOf(0)
        private set
    internal var autoDismissProgress: Double? by mutableStateOf(null)
        private set

    private var startIndex = 0
    private var waitingSince: Long? = null
    private var foundAt: Long? = null
    private var firstShownAt: Long? = null
    private var stepShownAt: Long? = null
    private var lastUpdate: Long? = null
    private var autoDismissElapsed = 0.0

    // State

    public val isPresented: Boolean get() = phase != Phase.Idle
    public val isTour: Boolean get() = steps.size > 1
    public val hasBeenSeen: Boolean get() = store.hasSeen(seenKey)
    internal val seenKey: String get() = "$id.v$version"

    internal val step: CoachMarkStep get() = steps[index]
    internal val nextIndex: Int? get() = availableIndexAfter(index)
    internal val previousIndex: Int? get() = (0 until index).lastOrNull(::isAvailable)
    internal val isLastStep: Boolean get() = nextIndex == null
    internal val canGoBack: Boolean get() = previousIndex != null
    internal val canAdvance: Boolean get() = dwellRemaining == 0

    /** The step is on screen with its control in view, so the overlay should take touches. */
    internal val showsTarget: Boolean
        get() {
            val target = target ?: return false
            if (phase != Phase.Showing) return false
            val center = target.center
            return center.x in 0f..container.width && center.y in 0f..container.height
        }

    // Starting and stopping

    /** Starts the tour unless it has been seen. Returns whether it started. */
    public fun startIfNeeded(): Boolean {
        if (hasBeenSeen) return false
        start()
        return phase != Phase.Idle
    }

    /** Starts the tour, seen or not, from [step] (or the first step after it whose control is on screen). */
    public fun start(step: Int = 0) {
        if (!isEnabled || phase != Phase.Idle || step !in steps.indices) return
        startIndex = step
        index = step
        waitingSince = null
        foundAt = null
        firstShownAt = null
        lastUpdate = null
        available = List(steps.size) { false }
        phase = Phase.Waiting
    }

    /** Forgets that this tour was seen, so [startIfNeeded] shows it again. */
    public fun reset() {
        store.reset(seenKey)
    }

    /** Closes the tour without recording it as seen. */
    public fun cancel() {
        end(CoachMarkEnd.Unavailable)
    }

    // Moving through the steps

    /** Next on every step but the last, where it finishes the tour. Does nothing while the minimum dwell counts down. */
    public fun next() {
        if (phase != Phase.Showing || !canAdvance) return
        val next = nextIndex ?: return end(CoachMarkEnd.Finished)
        show(next, lastUpdate ?: 0L)
    }

    public fun back() {
        if (phase != Phase.Showing) return
        val previous = previousIndex ?: return
        show(previous, lastUpdate ?: 0L)
    }

    /** Ends the tour and records it as seen. Always allowed. */
    public fun skip() {
        end(CoachMarkEnd.Skipped)
    }

    /** Runs the current step's own action after ending the tour. */
    public fun runAction() {
        if (phase != Phase.Showing) return
        val action = step.action ?: return
        end(CoachMarkEnd.Action)
        action.perform()
    }

    /** A tap outside the coach mark: a tour is skipped, a single coach mark closes. */
    internal fun tapOutside() {
        if (isTour) skip() else if (canAdvance) next()
    }

    // Frame updates

    /**
     * Called every frame while the tour runs. [measure] gives a step's
     * control's bounds in the overlay, or null while it isn't on screen.
     */
    internal fun update(nowNanos: Long, measure: (CoachMarkStep) -> Rect?) {
        if (phase == Phase.Idle) return
        // A paused frame clock (the app in the background) must not count as time on screen.
        val delta = min(lastUpdate?.let { seconds(nowNanos - it) } ?: 0.0, MAX_FRAME_SECONDS)
        lastUpdate = nowNanos
        val frames = steps.map(measure)
        val nowAvailable = frames.map { it != null && !it.isEmpty }
        if (available != nowAvailable) available = nowAvailable

        when (phase) {
            Phase.Idle -> return
            Phase.Waiting -> {
                if (waitingSince == null) waitingSince = nowNanos
                val first = availableIndex(from = startIndex)
                if (first != null) {
                    val found = foundAt ?: nowNanos.also { foundAt = it }
                    if (seconds(nowNanos - found) >= timing.showDelay.inSeconds) {
                        show(first, nowNanos)
                        updateTarget(frames[first])
                    }
                } else {
                    foundAt = null
                    if (seconds(nowNanos - (waitingSince ?: nowNanos)) > timing.patience.inSeconds) {
                        end(CoachMarkEnd.Unavailable)
                    }
                }
            }
            Phase.Showing -> {
                updateTarget(frames[index])
                updateTimers(nowNanos, delta)
            }
        }
    }

    private fun updateTimers(nowNanos: Long, delta: Double) {
        val shown = seconds(nowNanos - (stepShownAt ?: nowNanos))
        val dwell = (step.minimumDwell ?: timing.minimumDwell).inSeconds
        val progress = if (dwell > 0) min(1.0, shown / dwell) else 1.0
        val remaining = if (dwell > 0) ceil(max(0.0, dwell - shown) - ROUNDING).toInt().coerceAtLeast(0) else 0
        if (dwellProgress != progress) dwellProgress = progress
        if (dwellRemaining != remaining) dwellRemaining = remaining

        val limit = timing.autoDismiss?.inSeconds
        if (limit == null || limit <= 0 || isAccessibilityRunning) {
            if (autoDismissProgress != null) autoDismissProgress = null
            return
        }
        if (isAppActive && !isTouching && target != null) autoDismissElapsed += delta
        val left = max(0.0, 1 - autoDismissElapsed / limit)
        if (autoDismissProgress != left) autoDismissProgress = left
        if (autoDismissElapsed >= limit - ROUNDING) end(CoachMarkEnd.TimedOut)
    }

    private fun updateTarget(frame: Rect?) {
        if (target != frame) target = frame
    }

    private fun show(newIndex: Int, nowNanos: Long) {
        index = newIndex
        stepShownAt = nowNanos
        if (firstShownAt == null) firstShownAt = nowNanos
        autoDismissElapsed = 0.0
        autoDismissProgress = if (timing.autoDismiss == null) null else 1.0
        val dwell = (steps[newIndex].minimumDwell ?: timing.minimumDwell).inSeconds
        dwellRemaining = ceil(dwell).toInt()
        dwellProgress = if (dwell > 0) 0.0 else 1.0
        phase = Phase.Showing
        onEvent?.invoke(CoachMarkEvent.StepShown(tour = id, index = newIndex, target = steps[newIndex].target))
    }

    private fun end(reason: CoachMarkEnd) {
        if (phase == Phase.Idle) return
        val duration = firstShownAt?.let { ((lastUpdate ?: it) - it).nanoseconds } ?: Duration.ZERO
        val endedAt = index
        phase = Phase.Idle
        target = null
        isTouching = false
        autoDismissProgress = null
        if (reason != CoachMarkEnd.Unavailable) store.markSeen(seenKey)
        onEvent?.invoke(CoachMarkEvent.Ended(tour = id, reason = reason, index = endedAt, duration = duration))
    }

    private fun isAvailable(index: Int) = available.getOrNull(index) == true

    private fun availableIndex(from: Int): Int? = (from until steps.size).firstOrNull(::isAvailable)

    private fun availableIndexAfter(current: Int): Int? =
        if (current + 1 < steps.size) availableIndex(from = current + 1) else null

    public companion object {
        /** Turns every tour and tip off, for UI tests and screenshots. [start] then does nothing. */
        @JvmStatic
        public var isEnabled: Boolean = true

        private const val MAX_FRAME_SECONDS = 0.1

        /** Absorbs floating-point drift from summing frame times. */
        private const val ROUNDING = 1e-9

        private fun seconds(nanos: Long) = nanos / 1e9

        private val Duration.inSeconds get() = inWholeNanoseconds / 1e9
    }
}

/** Remembers a tour that keeps its seen state in the app's SharedPreferences. */
@Composable
public fun rememberCoachMarkTour(
    id: String,
    steps: List<CoachMarkStep>,
    version: Int = 1,
    timing: CoachMarkTiming = CoachMarkTiming(),
    store: CoachMarkStore? = null,
): CoachMarkTour {
    val context = LocalContext.current
    val tour = remember(id, version) {
        CoachMarkTour(id, steps, store ?: SharedPreferencesCoachMarkStore.from(context), version, timing)
    }
    // Applied after composition, so changing steps or timing never writes state mid-composition.
    SideEffect {
        tour.steps = steps
        tour.timing = timing
        if (store != null) tour.store = store
    }
    return tour
}

/** How a tour ended. */
public enum class CoachMarkEnd {
    /** The last step's Done, or Got it on a single coach mark. */
    Finished,

    /** Skip tour, a tap on the dim, or Back on the device. */
    Skipped,

    /** A step's own action button. */
    Action,

    /** Auto-dismiss ran out. */
    TimedOut,

    /** No step's control appeared in time, or the tour was cancelled. The tour is not recorded as seen. */
    Unavailable,
}

/** What a tour reports to [CoachMarkTour.onEvent]. */
public sealed interface CoachMarkEvent {
    public data class StepShown(val tour: String, val index: Int, val target: String) : CoachMarkEvent

    /** [duration] is the time from the first step shown to the end. */
    public data class Ended(
        val tour: String,
        val reason: CoachMarkEnd,
        val index: Int,
        val duration: Duration,
    ) : CoachMarkEvent
}
