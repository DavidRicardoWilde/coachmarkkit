import Foundation

/// Keeps guidance to one thing at a time. Ask it before showing a tour, a
/// hint, a nudge or a guide, and it allows a few per session and none while
/// paused, such as while a timer runs or a sheet is open.
///
/// ```swift
/// let pacer = GuidancePacer.shared   // one per app, at most one hint per visit
///
/// .task {
///     if !hintTour.hasBeenSeen, pacer.claim(hintTour.id) { hintTour.start() }
/// }
/// ```
///
/// Call `startSession()` when the app returns to the foreground.
@MainActor
public final class GuidancePacer {
    /// How many pieces of guidance a session may show.
    public var maxPerSession: Int
    /// While true, nothing new is allowed.
    public var isPaused = false
    /// The ids allowed this session, in order.
    public private(set) var shown: [String] = []

    public init(maxPerSession: Int = 1) {
        self.maxPerSession = maxPerSession
    }

    /// Whether `id` may show now. A yes counts toward the session; asking
    /// again for an id already allowed this session is always yes.
    public func claim(_ id: String) -> Bool {
        if shown.contains(id) { return true }
        guard !isPaused, shown.count < maxPerSession else { return false }
        shown.append(id)
        return true
    }

    /// Whether anything more may show this session, without claiming.
    public var hasRoom: Bool { !isPaused && shown.count < maxPerSession }

    /// Starts a new session, such as when the app comes back to the foreground.
    public func startSession() { shown.removeAll() }

    /// One pacer for the whole app, allowing one piece of guidance per session.
    public static let shared = GuidancePacer()
}

extension CoachMarkTour {
    /// Starts the tour if it hasn't been seen and `pacer` has room for it.
    @discardableResult
    public func startIfNeeded(pacer: GuidancePacer) -> Bool {
        guard !hasBeenSeen, pacer.claim(id) else { return false }
        start()
        return phase != .idle
    }
}
