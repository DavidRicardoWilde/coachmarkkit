package dev.coachmarkkit

import android.view.View
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView

/**
 * Names this control so a [CoachMarkStep] with the same `target` can point
 * at it. Works across windows: the control can sit in a dialog or a bottom
 * sheet while the coach mark covers the whole screen.
 *
 * Its bounds are clipped by scrolling parents, so a control scrolled out of
 * view counts as not on screen and its step waits or is passed over.
 */
public fun Modifier.coachMarkTarget(id: String): Modifier = composed {
    val view = LocalView.current
    val owner = remember { Any() }
    DisposableEffect(id, owner) {
        onDispose { CoachMarkTargets.remove(id, owner) }
    }
    onGloballyPositioned { coordinates ->
        if (coordinates.isAttached) {
            CoachMarkTargets.put(id, owner, coordinates.boundsInWindow().translate(view.windowOriginOnScreen()))
        }
    }
}

/**
 * The on-screen bounds of every tagged control, by id. Read each frame by
 * the host; written from layout, so it is a plain map and not observable state.
 */
internal object CoachMarkTargets {
    private class Entry(val owner: Any, val bounds: Rect)

    private val entries = HashMap<String, Entry>()

    fun put(id: String, owner: Any, bounds: Rect) {
        entries[id] = Entry(owner, bounds)
    }

    /** Removes [id] only if [owner] still holds it, so a control taking over an id isn't forgotten. */
    fun remove(id: String, owner: Any) {
        if (entries[id]?.owner === owner) entries.remove(id)
    }

    /** Bounds in screen pixels, or null if no control with [id] is on screen. */
    fun bounds(id: String): Rect? = entries[id]?.bounds
}

/** Where this view's window starts on screen. */
internal fun View.windowOriginOnScreen(): Offset {
    val location = IntArray(2)
    rootView.getLocationOnScreen(location)
    return Offset(location[0].toFloat(), location[1].toFloat())
}
