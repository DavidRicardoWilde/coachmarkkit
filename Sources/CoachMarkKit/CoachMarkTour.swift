import Observation
import SwiftUI

/// A coach mark or a tour of several: its steps, timing, where it is, and
/// whether it has been seen.
///
/// Keep one in `@State`, attach it with `.coachMarkTour(_:)`, tag each
/// control with `.coachMarkTarget(_:)`, then start it:
///
/// ```swift
/// @State private var tour = CoachMarkTour(id: "lists", steps: [
///     CoachMarkStep(target: "switcher", title: "Switch lists here",
///                   message: "Tap to jump to another list.")
/// ])
///
/// var body: some View {
///     ListsScreen()
///         .coachMarkTour(tour)
///         .task { tour.startIfNeeded() }
/// }
/// ```
///
/// A step whose control isn't on screen is passed over. Nothing shows, and
/// no touch is blocked, until a step's control is found.
@MainActor
@Observable
public final class CoachMarkTour {
    public enum Phase: Equatable, Sendable {
        /// Not started, or ended.
        case idle
        /// Started; looking for a step's control on screen.
        case waiting
        /// A step is on screen.
        case showing
    }

    /// Names the tour in the store and in events.
    public let id: String
    /// Bump to show a changed tour again to people who saw an older one.
    public let version: Int
    public var steps: [CoachMarkStep]
    public var timing: CoachMarkTiming
    @ObservationIgnored public var store: CoachMarkStore
    /// Every step shown and how the tour ended, for analytics or logging.
    @ObservationIgnored public var onEvent: ((CoachMarkEvent) -> Void)?

    public private(set) var phase: Phase = .idle
    /// The step on screen, or the one the tour is waiting to show.
    public private(set) var index = 0

    // Updated every frame by the presenter while the tour runs.
    private(set) var target: CGRect?
    var container: CGSize = .zero
    var safeArea = CoachMarkLayout.Insets()
    /// For styles that let touches through: the part of the overlay that takes them.
    @ObservationIgnored var interactiveFrame: CGRect?
    @ObservationIgnored var isTouching = false
    @ObservationIgnored var isAppActive = true
    @ObservationIgnored var isVoiceOverRunning = false

    private(set) var available: [Bool] = []
    private(set) var dwellProgress: Double = 1
    private(set) var dwellRemaining = 0
    private(set) var autoDismissProgress: Double?

    @ObservationIgnored private var startIndex = 0
    @ObservationIgnored private var waitingSince: Date?
    @ObservationIgnored private var foundAt: Date?
    @ObservationIgnored private var firstShownAt: Date?
    @ObservationIgnored private var stepShownAt: Date?
    @ObservationIgnored private var lastUpdate: Date?
    @ObservationIgnored private var autoDismissElapsed: TimeInterval = 0

    /// Turns every tour off, for UI tests and screenshots. `start()` then does nothing.
    public static var isEnabled = true

    public init(
        id: String,
        version: Int = 1,
        steps: [CoachMarkStep],
        timing: CoachMarkTiming = .default,
        store: CoachMarkStore = UserDefaultsCoachMarkStore.standard
    ) {
        self.id = id
        self.version = version
        self.steps = steps
        self.timing = timing
        self.store = store
    }

    // MARK: State

    public var isPresented: Bool { phase != .idle }
    public var isTour: Bool { steps.count > 1 }
    public var hasBeenSeen: Bool { store.hasSeen(seenKey) }
    var seenKey: String { "\(id).v\(version)" }

    var step: CoachMarkStep { steps[index] }
    var nextIndex: Int? { availableIndex(after: index) }
    var previousIndex: Int? { (0..<index).last { isAvailable($0) } }
    var isLastStep: Bool { nextIndex == nil }
    var canGoBack: Bool { previousIndex != nil }
    var canAdvance: Bool { dwellRemaining == 0 }

    /// The step is on screen with its control in view, so the overlay should take touches.
    var showsTarget: Bool {
        guard phase == .showing, let target else { return false }
        return CGRect(origin: .zero, size: container).contains(CGPoint(x: target.midX, y: target.midY))
    }

    // MARK: Starting and stopping

    /// Starts the tour unless it has been seen. Returns whether it started.
    @discardableResult
    public func startIfNeeded() -> Bool {
        guard !hasBeenSeen else { return false }
        start()
        return phase != .idle
    }

    /// Starts the tour, seen or not, from `step` (or the first step after it
    /// whose control is on screen).
    public func start(at step: Int = 0) {
        guard Self.isEnabled, phase == .idle, steps.indices.contains(step) else { return }
        startIndex = step
        index = step
        waitingSince = nil
        foundAt = nil
        firstShownAt = nil
        lastUpdate = nil
        available = Array(repeating: false, count: steps.count)
        phase = .waiting
    }

    /// Forgets that this tour was seen, so `startIfNeeded()` shows it again.
    public func reset() { store.reset(seenKey) }

    /// Closes the tour without recording it as seen.
    public func cancel() { end(.unavailable) }

    // MARK: Moving through the steps

    /// Next on every step but the last, where it finishes the tour.
    /// Does nothing while the minimum dwell is counting down.
    public func next() {
        guard phase == .showing, canAdvance else { return }
        guard let nextIndex else { return end(.finished) }
        show(nextIndex, at: lastUpdate ?? Date())
    }

    public func back() {
        guard phase == .showing, let previousIndex else { return }
        show(previousIndex, at: lastUpdate ?? Date())
    }

    /// Ends the tour and records it as seen. Always allowed.
    public func skip() { end(.skipped) }

    /// Runs the current step's own action after ending the tour.
    public func runAction() {
        guard phase == .showing, let action = step.action else { return }
        end(.action)
        action.perform()
    }

    /// A tap outside the coach mark: a tour is skipped, a single coach mark closes.
    func tapOutside() {
        if isTour { skip() } else if canAdvance { next() }
    }

    // MARK: Frame updates

    /// Called every frame while the tour runs. `measure` gives a step's
    /// control's frame in the overlay, or nil while it isn't on screen.
    func update(now: Date, measure: (CoachMarkStep) -> CGRect?) {
        guard phase != .idle else { return }
        // A paused display link (the app in the background) must not count as time on screen.
        let delta = min(lastUpdate.map { now.timeIntervalSince($0) } ?? 0, 0.1)
        lastUpdate = now
        let frames = steps.map(measure)
        let nowAvailable = frames.map { $0.map { !$0.isEmpty } ?? false }
        if available != nowAvailable { available = nowAvailable }

        switch phase {
        case .idle:
            return
        case .waiting:
            if waitingSince == nil { waitingSince = now }
            if let first = availableIndex(from: startIndex) {
                if foundAt == nil { foundAt = now }
                if now.timeIntervalSince(foundAt ?? now) >= timing.showDelay.timeInterval {
                    show(first, at: now)
                    setTarget(frames[first])
                }
            } else {
                foundAt = nil
                if now.timeIntervalSince(waitingSince ?? now) > timing.patience.timeInterval { end(.unavailable) }
            }
        case .showing:
            setTarget(frames[index])
            updateTimers(now: now, delta: delta)
        }
    }

    private func updateTimers(now: Date, delta: TimeInterval) {
        let shown = now.timeIntervalSince(stepShownAt ?? now)
        let dwell = (step.minimumDwell ?? timing.minimumDwell).timeInterval
        let progress = dwell > 0 ? min(1, shown / dwell) : 1
        let remaining = dwell > 0 ? Int(max(0, dwell - shown).rounded(.up)) : 0
        if dwellProgress != progress { dwellProgress = progress }
        if dwellRemaining != remaining { dwellRemaining = remaining }

        guard let limit = timing.autoDismiss?.timeInterval, limit > 0, !isVoiceOverRunning else {
            if autoDismissProgress != nil { autoDismissProgress = nil }
            return
        }
        if isAppActive, !isTouching, target != nil { autoDismissElapsed += delta }
        let left = max(0, 1 - autoDismissElapsed / limit)
        if autoDismissProgress != left { autoDismissProgress = left }
        if autoDismissElapsed >= limit { end(.timedOut) }
    }

    private func setTarget(_ frame: CGRect?) {
        if target != frame { target = frame }
    }

    private func show(_ newIndex: Int, at now: Date) {
        index = newIndex
        stepShownAt = now
        if firstShownAt == nil { firstShownAt = now }
        autoDismissElapsed = 0
        autoDismissProgress = timing.autoDismiss == nil ? nil : 1
        let dwell = (steps[newIndex].minimumDwell ?? timing.minimumDwell).timeInterval
        dwellRemaining = Int(dwell.rounded(.up))
        dwellProgress = dwell > 0 ? 0 : 1
        phase = .showing
        onEvent?(.stepShown(tour: id, index: newIndex, target: steps[newIndex].target))
    }

    private func end(_ reason: CoachMarkEnd) {
        guard phase != .idle else { return }
        let duration = firstShownAt.map { (lastUpdate ?? Date()).timeIntervalSince($0) } ?? 0
        let endedAt = index
        phase = .idle
        target = nil
        interactiveFrame = nil
        isTouching = false
        autoDismissProgress = nil
        if reason != .unavailable { store.markSeen(seenKey) }
        onEvent?(.ended(tour: id, reason: reason, index: endedAt, duration: duration))
    }

    private func isAvailable(_ index: Int) -> Bool {
        available.indices.contains(index) && available[index]
    }

    private func availableIndex(from start: Int) -> Int? {
        (start..<steps.count).first { isAvailable($0) }
    }

    private func availableIndex(after current: Int) -> Int? {
        current + 1 < steps.count ? availableIndex(from: current + 1) : nil
    }
}

/// How a tour ended.
public enum CoachMarkEnd: Equatable, Sendable {
    /// The last step's Done, or Got it on a single coach mark.
    case finished
    /// Skip tour, a tap on the dim, or the escape gesture.
    case skipped
    /// A step's own action button.
    case action
    /// Auto-dismiss ran out.
    case timedOut
    /// No step's control appeared in time, or the tour was cancelled.
    /// The tour is not recorded as seen.
    case unavailable
}

/// What a tour reports to `onEvent`.
public enum CoachMarkEvent: Equatable, Sendable {
    case stepShown(tour: String, index: Int, target: String)
    /// `duration` is the time from the first step shown to the end, in seconds.
    case ended(tour: String, reason: CoachMarkEnd, index: Int, duration: TimeInterval)
}
