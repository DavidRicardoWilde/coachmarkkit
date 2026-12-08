import Foundation

/// Remembers which tours have been seen, so `startIfNeeded()` shows each once.
public protocol CoachMarkStore: AnyObject {
    func hasSeen(_ key: String) -> Bool
    func markSeen(_ key: String)
    func reset(_ key: String)
    /// Forgets every tour this store has recorded.
    func resetAll()
}

/// Keeps seen tours in `UserDefaults`, under keys that start with a prefix.
public final class UserDefaultsCoachMarkStore: CoachMarkStore {
    private let defaults: UserDefaults
    private let prefix: String

    public init(defaults: UserDefaults = .standard, prefix: String = "coachMarkKit.seen.") {
        self.defaults = defaults
        self.prefix = prefix
    }

    public func hasSeen(_ key: String) -> Bool { defaults.bool(forKey: prefix + key) }
    public func markSeen(_ key: String) { defaults.set(true, forKey: prefix + key) }
    public func reset(_ key: String) { defaults.removeObject(forKey: prefix + key) }

    public func resetAll() {
        for key in defaults.dictionaryRepresentation().keys where key.hasPrefix(prefix) {
            defaults.removeObject(forKey: key)
        }
    }

    /// The store tours use unless given another.
    public static let standard = UserDefaultsCoachMarkStore()
}

/// Forgets everything when the app quits. For previews, tests and demos.
public final class InMemoryCoachMarkStore: CoachMarkStore {
    private var seen: Set<String> = []

    public init() {}

    public func hasSeen(_ key: String) -> Bool { seen.contains(key) }
    public func markSeen(_ key: String) { seen.insert(key) }
    public func reset(_ key: String) { seen.remove(key) }
    public func resetAll() { seen.removeAll() }
}
