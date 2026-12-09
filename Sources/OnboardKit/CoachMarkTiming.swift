import Foundation

/// How long a coach mark waits, stays and holds the user.
///
/// ```swift
/// .coachMarkTiming(.init(autoDismiss: .seconds(5)))
/// .coachMarkTiming(.init(minimumDwell: .seconds(3)))
/// ```
public struct CoachMarkTiming: Equatable, Sendable {
    /// Closes the tour after this long on one step, ending with `.timedOut`.
    /// Paused while a finger is on the coach mark or the app is in the
    /// background, and off while VoiceOver runs, so time limits stay adjustable.
    public var autoDismiss: Duration?
    /// How the remaining auto-dismiss time is drawn.
    public var autoDismissIndicator: CoachMarkProgressIndicator
    /// Next stays disabled, with a countdown, for this long on each step.
    /// Skip always works.
    public var minimumDwell: Duration
    /// Waits this long after the control is found before showing, so the
    /// screen can settle.
    public var showDelay: Duration
    /// Gives up, ending with `.unavailable`, if no step's control appears
    /// on screen within this long.
    public var patience: Duration

    public init(
        autoDismiss: Duration? = nil,
        autoDismissIndicator: CoachMarkProgressIndicator = .bar,
        minimumDwell: Duration = .zero,
        showDelay: Duration = .zero,
        patience: Duration = .seconds(3)
    ) {
        self.autoDismiss = autoDismiss
        self.autoDismissIndicator = autoDismissIndicator
        self.minimumDwell = minimumDwell
        self.showDelay = showDelay
        self.patience = patience
    }

    public static let `default` = CoachMarkTiming()
}

/// How a style draws the time left before auto-dismiss.
public enum CoachMarkProgressIndicator: Equatable, Sendable {
    /// A bar that drains along the coach mark's foot.
    case bar
    /// A ring around the close button, where the style has one; a bar otherwise.
    case ring
    /// Nothing drawn.
    case hidden
}

extension Duration {
    var timeInterval: TimeInterval {
        let parts = components
        return TimeInterval(parts.seconds) + TimeInterval(parts.attoseconds) / 1e18
    }
}
