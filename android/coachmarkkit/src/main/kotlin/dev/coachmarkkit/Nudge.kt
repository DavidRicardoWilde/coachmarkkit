package dev.coachmarkkit

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days

/**
 * A just-in-time prompt: raised when the moment is right, such as backup once
 * there is data worth losing, and polite about being turned down. "Not now"
 * snoozes it; after a few of those it stops asking.
 *
 * ```kotlin
 * val backupNudge = rememberNudge(id = "backup", maxDeclines = 2, snooze = 7.days)
 * NudgeCard(
 *     nudge = backupNudge,
 *     condition = records.size >= 10 && !backupOn,
 *     title = "23 records, only on this phone",
 *     message = "Turn on backup so a lost phone doesn't lose them.",
 *     actionLabel = "Back up now",
 *     onAction = { showBackup = true },
 * )
 * ```
 *
 * @param maxDeclines How many times "Not now" is accepted before the nudge stops asking.
 * @param snooze How long "Not now" keeps it away.
 */
@Stable
public class Nudge(
    /** Names the nudge in the store. */
    public val id: String,
    public var store: NudgeStore,
    public val version: Int = 1,
    public var maxDeclines: Int = 2,
    public var snooze: Duration = 7.days,
) {
    private val key: String get() = "$id.v$version"

    public var record: NudgeRecord by mutableStateOf(store.record(key))
        private set

    /**
     * Whether to show the nudge now. [condition] is your trigger, such as "10 or
     * more records and backup off"; the nudge adds its own rules: not accepted,
     * not declined too often, and not snoozed. [now] is in milliseconds since the epoch.
     */
    public fun isDue(condition: Boolean, now: Long = System.currentTimeMillis()): Boolean {
        if (!CoachMarkTour.isEnabled || !condition || record.accepted || record.declines >= maxDeclines) return false
        val last = record.lastDeclined ?: return true
        return now - last >= snooze.inWholeMilliseconds
    }

    /** The person took the nudge up. It never shows again. */
    public fun accept() {
        record = record.copy(accepted = true)
        store.save(record, key)
    }

    /** "Not now": snoozes the nudge and counts one decline. */
    public fun decline(now: Long = System.currentTimeMillis()) {
        record = record.copy(declines = record.declines + 1, lastDeclined = now)
        store.save(record, key)
    }

    /** Forgets declines and acceptance. */
    public fun reset() {
        record = NudgeRecord()
        store.reset(key)
    }
}

/** What a nudge remembers. [lastDeclined] is in milliseconds since the epoch. */
@Immutable
public data class NudgeRecord(
    val declines: Int = 0,
    val lastDeclined: Long? = null,
    val accepted: Boolean = false,
)

/** Keeps nudge records. Implement it to keep them somewhere else, such as a synced account. */
public interface NudgeStore {
    public fun record(key: String): NudgeRecord
    public fun save(record: NudgeRecord, key: String)
    public fun reset(key: String)
}

/** Keeps nudge records in the app's SharedPreferences. */
public class SharedPreferencesNudgeStore(private val preferences: SharedPreferences) : NudgeStore {
    override fun record(key: String): NudgeRecord = NudgeRecord(
        declines = preferences.getInt("$PREFIX$key.declines", 0),
        lastDeclined = if (preferences.contains("$PREFIX$key.last")) preferences.getLong("$PREFIX$key.last", 0) else null,
        accepted = preferences.getBoolean("$PREFIX$key.accepted", false),
    )

    override fun save(record: NudgeRecord, key: String) {
        val editor = preferences.edit()
            .putInt("$PREFIX$key.declines", record.declines)
            .putBoolean("$PREFIX$key.accepted", record.accepted)
        if (record.lastDeclined != null) {
            editor.putLong("$PREFIX$key.last", record.lastDeclined)
        } else {
            editor.remove("$PREFIX$key.last")
        }
        editor.apply()
    }

    override fun reset(key: String) {
        preferences.edit()
            .remove("$PREFIX$key.declines")
            .remove("$PREFIX$key.last")
            .remove("$PREFIX$key.accepted")
            .apply()
    }

    public companion object {
        private const val PREFIX = "coachMarkKit.nudge."
        private const val FILE = "coachMarkKit"

        /** The store nudges use unless you pass another. */
        public fun from(context: Context): SharedPreferencesNudgeStore =
            SharedPreferencesNudgeStore(context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE))
    }
}

/** Forgets everything when the process ends. For previews, tests and demos. */
public class InMemoryNudgeStore : NudgeStore {
    private val records = mutableMapOf<String, NudgeRecord>()

    override fun record(key: String): NudgeRecord = records[key] ?: NudgeRecord()

    override fun save(record: NudgeRecord, key: String) {
        records[key] = record
    }

    override fun reset(key: String) {
        records -= key
    }
}

/** Remembers a [Nudge]. */
@Composable
public fun rememberNudge(
    id: String,
    version: Int = 1,
    maxDeclines: Int = 2,
    snooze: Duration = 7.days,
    store: NudgeStore? = null,
): Nudge {
    val context = LocalContext.current
    return remember(id, version) {
        Nudge(id, store ?: SharedPreferencesNudgeStore.from(context), version, maxDeclines, snooze)
    }.also {
        it.maxDeclines = maxDeclines
        it.snooze = snooze
    }
}
