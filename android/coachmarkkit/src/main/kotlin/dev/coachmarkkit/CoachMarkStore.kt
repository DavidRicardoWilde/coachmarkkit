package dev.coachmarkkit

import android.content.Context
import android.content.SharedPreferences

/**
 * Remembers which tours and tips have been seen, by key (`"<id>.v<version>"`).
 * Implement it to keep seen state somewhere else, such as a synced account.
 */
public interface CoachMarkStore {
    public fun hasSeen(key: String): Boolean
    public fun markSeen(key: String)
    public fun reset(key: String)
}

/** Keeps seen state in the app's SharedPreferences. */
public class SharedPreferencesCoachMarkStore(private val preferences: SharedPreferences) : CoachMarkStore {
    override fun hasSeen(key: String): Boolean = preferences.getBoolean(PREFIX + key, false)

    override fun markSeen(key: String) {
        preferences.edit().putBoolean(PREFIX + key, true).apply()
    }

    override fun reset(key: String) {
        preferences.edit().remove(PREFIX + key).apply()
    }

    /** Forgets every tour and tip, for a debug menu. */
    public fun resetAll() {
        val editor = preferences.edit()
        preferences.all.keys.filter { it.startsWith(PREFIX) }.forEach(editor::remove)
        editor.apply()
    }

    public companion object {
        private const val PREFIX = "coachMarkKit.seen."
        private const val FILE = "coachMarkKit"

        /** The store CoachMarkKit uses unless you pass another. */
        public fun from(context: Context): SharedPreferencesCoachMarkStore =
            SharedPreferencesCoachMarkStore(context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE))
    }
}

/** Forgets everything when the process ends. For previews, tests and demos. */
public class InMemoryCoachMarkStore : CoachMarkStore {
    private val seen = mutableSetOf<String>()

    override fun hasSeen(key: String): Boolean = key in seen

    override fun markSeen(key: String) {
        seen += key
    }

    override fun reset(key: String) {
        seen -= key
    }
}
