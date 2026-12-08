package dev.coachmarkkit

/**
 * Keeps guidance to one thing at a time. Ask it before showing a tour, a hint,
 * a nudge or a guide, and it allows a few per session and none while paused,
 * such as while a timer runs or a sheet is open.
 *
 * ```kotlin
 * val pacer = GuidancePacer.shared   // one per app, at most one hint per visit
 * LaunchedEffect(Unit) { hintTour.startIfNeeded(pacer) }
 * ```
 *
 * Call [startSession] when the app returns to the foreground.
 *
 * @param maxPerSession How many pieces of guidance a session may show.
 */
public class GuidancePacer(public var maxPerSession: Int = 1) {
    /** While true, nothing new is allowed. */
    public var isPaused: Boolean = false

    private val allowed = mutableListOf<String>()

    /** The ids allowed this session, in order. */
    public val shown: List<String> get() = allowed.toList()

    /** Whether anything more may show this session, without claiming. */
    public val hasRoom: Boolean get() = !isPaused && allowed.size < maxPerSession

    /**
     * Whether [id] may show now. A yes counts toward the session; asking again
     * for an id already allowed this session is always yes.
     */
    public fun claim(id: String): Boolean {
        if (id in allowed) return true
        if (!hasRoom) return false
        allowed += id
        return true
    }

    /** Starts a new session, such as when the app comes back to the foreground. */
    public fun startSession() {
        allowed.clear()
    }

    public companion object {
        /** One pacer for the whole app, allowing one piece of guidance per session. */
        public val shared: GuidancePacer = GuidancePacer()
    }
}

/** Starts the tour if it hasn't been seen and [pacer] has room for it. */
public fun CoachMarkTour.startIfNeeded(pacer: GuidancePacer): Boolean {
    if (hasBeenSeen || !pacer.claim(id)) return false
    start()
    return phase != CoachMarkTour.Phase.Idle
}
