import SwiftUI

/// Draws a coach mark: the dim, the spotlight and the explanation.
///
/// The tour does the anchoring, timing and moving between steps; a style
/// only draws, from the configuration it is given. Five come built in:
///
/// ```swift
/// .coachMarkStyle(.spotlightCard)   // the default
/// .coachMarkStyle(.popover)
/// .coachMarkStyle(.cutout)
/// .coachMarkStyle(.sheet)
/// ```
///
/// and `CoachMarkInlineTip` sits in your layout instead of over it. Write
/// your own by conforming to this protocol; `CoachMarkLayout` places a card
/// beside the target for you.
public protocol CoachMarkStyle {
    associatedtype Body: View
    typealias Configuration = CoachMarkStyleConfiguration

    /// Draws the current step over the whole screen, in screen coordinates.
    @MainActor @ViewBuilder func makeBody(configuration: Configuration) -> Body

    /// True if the coach mark dims the screen and takes every touch. A style
    /// that returns false must report the part that takes touches with
    /// `configuration.setInteractiveFrame(_:)`; touches elsewhere go to the app.
    var blocksInteraction: Bool { get }
}

extension CoachMarkStyle {
    public var blocksInteraction: Bool { true }
}

/// What a style needs to draw one step, and the actions its buttons run.
@MainActor
public struct CoachMarkStyleConfiguration {
    let tour: CoachMarkTour

    public let step: CoachMarkStep
    /// Zero-based position of the step, and the number of steps.
    public let index: Int
    public let count: Int
    public let isTour: Bool
    public let isLastStep: Bool
    public let canGoBack: Bool
    /// The control's frame, in the overlay's (the screen's) coordinates.
    public let target: CGRect
    public let container: CGSize
    public let safeArea: CoachMarkLayout.Insets
    /// The step's accent, else the theme's, else the app's accent colour.
    /// SwiftUI's `.tint(_:)` can't be read from the overlay's window, so set
    /// `CoachMarkTheme.accent` to match a tint that isn't the asset catalog's AccentColor.
    public let accent: Color
    /// The reader's layout direction. The overlay itself lays out left to
    /// right in screen points; put this back on text and button rows.
    public let contentLayoutDirection: LayoutDirection

    /// False while the minimum dwell counts down.
    public let canAdvance: Bool
    /// 0 when a step appears, 1 when Next is allowed.
    public let dwellProgress: Double
    /// Whole seconds left before Next is allowed.
    public let dwellRemaining: Int
    /// 1 when a step appears, falling to 0 as auto-dismiss runs out; nil when
    /// there is no auto-dismiss or it is off for VoiceOver.
    public let autoDismissProgress: Double?
    public let autoDismissIndicator: CoachMarkProgressIndicator

    init(tour: CoachMarkTour, target: CGRect, accent: Color, contentLayoutDirection: LayoutDirection) {
        self.tour = tour
        step = tour.step
        index = tour.index
        count = tour.steps.count
        isTour = tour.isTour
        isLastStep = tour.isLastStep
        canGoBack = tour.canGoBack
        self.target = target
        container = tour.container
        safeArea = tour.safeArea
        self.accent = accent
        self.contentLayoutDirection = contentLayoutDirection
        canAdvance = tour.canAdvance
        dwellProgress = tour.dwellProgress
        dwellRemaining = tour.dwellRemaining
        autoDismissProgress = tour.autoDismissProgress
        autoDismissIndicator = tour.timing.autoDismissIndicator
    }

    /// Next on every step but the last; Done on a tour's last step; Got it on a single coach mark.
    public var closingTitle: Text {
        if !isLastStep { return Text("coachMark.next", bundle: .module) }
        return isTour ? Text("coachMark.done", bundle: .module) : Text("coachMark.gotIt", bundle: .module)
    }

    /// "2 of 3", localized.
    public var positionText: Text {
        Text("coachMark.step \(index + 1) \(count)", bundle: .module)
    }

    /// Shows Skip tour: on a tour, until its last step.
    public var showsSkip: Bool { isTour && !isLastStep }

    public func next() { tour.next() }
    public func back() { tour.back() }
    public func skip() { tour.skip() }
    public func runAction() { tour.runAction() }
    /// For a tap on the dim: skips a tour, closes a single coach mark.
    public func tapOutside() { tour.tapOutside() }

    /// For styles that don't block the screen: the frame, in screen
    /// coordinates, that should take touches.
    public func setInteractiveFrame(_ frame: CGRect) { tour.interactiveFrame = frame }
}

/// A type-erased `CoachMarkStyle`.
struct AnyCoachMarkStyle {
    let blocksInteraction: Bool
    private let make: @MainActor (CoachMarkStyleConfiguration) -> AnyView

    init<Style: CoachMarkStyle>(_ style: Style) {
        blocksInteraction = style.blocksInteraction
        make = { AnyView(style.makeBody(configuration: $0)) }
    }

    @MainActor func makeBody(_ configuration: CoachMarkStyleConfiguration) -> AnyView { make(configuration) }
}

private struct CoachMarkStyleKey: EnvironmentKey {
    static let defaultValue = AnyCoachMarkStyle(SpotlightCardCoachMarkStyle())
}

private struct CoachMarkThemeKey: EnvironmentKey {
    static let defaultValue = CoachMarkTheme()
}

extension EnvironmentValues {
    var coachMarkStyle: AnyCoachMarkStyle {
        get { self[CoachMarkStyleKey.self] }
        set { self[CoachMarkStyleKey.self] = newValue }
    }

    /// The colours and shapes the built-in styles draw with.
    public var coachMarkTheme: CoachMarkTheme {
        get { self[CoachMarkThemeKey.self] }
        set { self[CoachMarkThemeKey.self] = newValue }
    }
}

extension View {
    /// Sets how tours attached inside this view draw.
    public func coachMarkStyle(_ style: some CoachMarkStyle) -> some View {
        environment(\.coachMarkStyle, AnyCoachMarkStyle(style))
    }

    /// Sets the colours and shapes of the built-in styles inside this view.
    public func coachMarkTheme(_ theme: CoachMarkTheme) -> some View {
        environment(\.coachMarkTheme, theme)
    }
}
