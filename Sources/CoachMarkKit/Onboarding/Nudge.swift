import Foundation
import Observation

/// A just-in-time prompt: raised when the moment is right, such as backup
/// once there is data worth losing, and polite about being turned down.
/// "Not now" snoozes it; after a few of those it stops asking.
///
/// ```swift
/// @State private var backupNudge = Nudge(id: "backup", maxDeclines: 2, snooze: .seconds(7 * 86_400))
///
/// if backupNudge.isDue(when: records.count >= 10 && !backupOn) {
///     NudgeCard(backupNudge, systemImage: "icloud", title: "23 records, only on this iPhone",
///               message: "Turn on backup so a lost phone doesn't lose them.",
///               actionTitle: "Back up now") { showsBackup = true }
/// }
/// ```
@MainActor
@Observable
public final class Nudge {
    /// Names the nudge in the store.
    public let id: String
    public let version: Int
    /// How many times "Not now" is accepted before the nudge stops asking.
    public var maxDeclines: Int
    /// How long "Not now" keeps it away.
    public var snooze: Duration
    @ObservationIgnored public var store: NudgeStore

    public private(set) var record: NudgeRecord

    public init(
        id: String,
        version: Int = 1,
        maxDeclines: Int = 2,
        snooze: Duration = .seconds(7 * 86_400),
        store: NudgeStore = UserDefaultsNudgeStore.standard
    ) {
        self.id = id
        self.version = version
        self.maxDeclines = maxDeclines
        self.snooze = snooze
        self.store = store
        record = store.record(for: "\(id).v\(version)")
    }

    /// Whether to show the nudge now. `condition` is your trigger, such as
    /// "10 or more records and backup off"; the nudge adds its own rules: not
    /// accepted, not declined too often, and not snoozed.
    public func isDue(when condition: Bool, now: Date = Date()) -> Bool {
        guard CoachMarkTour.isEnabled, condition, !record.accepted, record.declines < maxDeclines else { return false }
        guard let last = record.lastDeclined else { return true }
        return now.timeIntervalSince(last) >= snooze.timeInterval
    }

    /// The person took the nudge up. It never shows again.
    public func accept() {
        record.accepted = true
        save()
    }

    /// "Not now": snoozes the nudge and counts one decline.
    public func decline(now: Date = Date()) {
        record.declines += 1
        record.lastDeclined = now
        save()
    }

    /// Forgets declines and acceptance.
    public func reset() {
        record = NudgeRecord()
        store.reset("\(id).v\(version)")
    }

    private func save() { store.save(record, for: "\(id).v\(version)") }
}

/// What a nudge remembers.
public struct NudgeRecord: Codable, Equatable, Sendable {
    public var declines: Int
    public var lastDeclined: Date?
    public var accepted: Bool

    public init(declines: Int = 0, lastDeclined: Date? = nil, accepted: Bool = false) {
        self.declines = declines
        self.lastDeclined = lastDeclined
        self.accepted = accepted
    }
}

/// Keeps nudge records. Implement it to keep them somewhere else, such as a synced account.
public protocol NudgeStore: AnyObject {
    func record(for key: String) -> NudgeRecord
    func save(_ record: NudgeRecord, for key: String)
    func reset(_ key: String)
}

/// Keeps nudge records in `UserDefaults`, under keys that start with a prefix.
public final class UserDefaultsNudgeStore: NudgeStore {
    private let defaults: UserDefaults
    private let prefix: String

    public init(defaults: UserDefaults = .standard, prefix: String = "coachMarkKit.nudge.") {
        self.defaults = defaults
        self.prefix = prefix
    }

    public func record(for key: String) -> NudgeRecord {
        guard let data = defaults.data(forKey: prefix + key),
              let record = try? JSONDecoder().decode(NudgeRecord.self, from: data) else { return NudgeRecord() }
        return record
    }

    public func save(_ record: NudgeRecord, for key: String) {
        if let data = try? JSONEncoder().encode(record) { defaults.set(data, forKey: prefix + key) }
    }

    public func reset(_ key: String) { defaults.removeObject(forKey: prefix + key) }

    /// The store nudges use unless given another.
    public static let standard = UserDefaultsNudgeStore()
}

/// Forgets everything when the app quits. For previews, tests and demos.
public final class InMemoryNudgeStore: NudgeStore {
    private var records: [String: NudgeRecord] = [:]

    public init() {}

    public func record(for key: String) -> NudgeRecord { records[key] ?? NudgeRecord() }
    public func save(_ record: NudgeRecord, for key: String) { records[key] = record }
    public func reset(_ key: String) { records[key] = nil }
}
