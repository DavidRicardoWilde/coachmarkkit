import SwiftUI
import UIKit

extension View {
    /// Shows `tour` over everything while it runs.
    ///
    /// It draws in its own window, so it works the same from a sheet, a
    /// popover or a full-screen page, covers the status bar and the sheet's
    /// header, and isn't clipped by the view it is applied to. It follows its
    /// control every frame through scrolling, rotation and sheet animations.
    /// While no step's control is on screen it shows nothing and blocks no
    /// touches.
    public func coachMarkTour(_ tour: CoachMarkTour) -> some View {
        modifier(CoachMarkTourModifier(tour: tour))
    }
}

/// Carries the host's environment into the overlay's window, which doesn't inherit it.
private struct CoachMarkTourModifier: ViewModifier {
    let tour: CoachMarkTour
    @Environment(\.coachMarkStyle) private var style
    @Environment(\.coachMarkTheme) private var theme
    @Environment(\.locale) private var locale
    @Environment(\.layoutDirection) private var layoutDirection
    @Environment(\.dynamicTypeSize) private var dynamicTypeSize
    @Environment(\.colorScheme) private var colorScheme

    func body(content: Content) -> some View {
        content.background {
            CoachMarkPresenter(tour: tour, isPresented: tour.isPresented, blocksInteraction: style.blocksInteraction,
                               makeOverlay: makeOverlay)
                .allowsHitTesting(false)
                .accessibilityHidden(true)
        }
    }

    private func makeOverlay() -> AnyView {
        AnyView(
            CoachMarkOverlay(tour: tour, style: style, contentLayoutDirection: layoutDirection)
                .environment(\.coachMarkTheme, theme)
                .environment(\.locale, locale)
                .environment(\.dynamicTypeSize, dynamicTypeSize)
                .environment(\.colorScheme, colorScheme)
        )
    }
}

/// The overlay's content: whatever the style draws for the current step.
private struct CoachMarkOverlay: View {
    let tour: CoachMarkTour
    let style: AnyCoachMarkStyle
    let contentLayoutDirection: LayoutDirection
    @Environment(\.coachMarkTheme) private var theme

    var body: some View {
        ZStack(alignment: .topLeading) {
            if tour.showsTarget, let target = tour.target {
                style.makeBody(CoachMarkStyleConfiguration(
                    tour: tour, target: target, accent: tour.step.accent ?? theme.accent ?? .accentColor,
                    contentLayoutDirection: contentLayoutDirection
                ))
            }
        }
        .frame(width: tour.container.width, height: tour.container.height, alignment: .topLeading)
        // Frames are physical screen points, so lay out left to right; styles
        // turn text back to the reader's direction.
        .environment(\.layoutDirection, .leftToRight)
        .ignoresSafeArea()
        .accessibilityElement(children: .contain)
        .accessibilityAddTraits(style.blocksInteraction ? .isModal : [])
        .accessibilityAction(.escape) { tour.skip() }
        .onChange(of: tour.index) { _, _ in UIAccessibility.post(notification: .screenChanged, argument: nil) }
    }
}

/// Opens and closes the overlay's window as the tour starts and ends.
private struct CoachMarkPresenter: UIViewRepresentable {
    let tour: CoachMarkTour
    let isPresented: Bool
    let blocksInteraction: Bool
    let makeOverlay: () -> AnyView

    func makeCoordinator() -> Coordinator { Coordinator() }

    func makeUIView(context: Context) -> UIView {
        let view = UIView()
        view.isUserInteractionEnabled = false
        return view
    }

    func updateUIView(_ view: UIView, context: Context) {
        let coordinator = context.coordinator
        if isPresented {
            coordinator.present(from: view, tour: tour, blocksInteraction: blocksInteraction, makeOverlay: makeOverlay)
        } else {
            coordinator.close()
        }
    }

    static func dismantleUIView(_ view: UIView, coordinator: Coordinator) {
        coordinator.tour?.cancel()
        coordinator.close()
    }

    @MainActor
    final class Coordinator: NSObject {
        private(set) var tour: CoachMarkTour?
        private var window: CoachMarkWindow?
        private weak var hostWindow: UIWindow?
        private var displayLink: CADisplayLink?
        private var isRevealed = false
        private var isRetrying = false

        func present(from view: UIView, tour: CoachMarkTour, blocksInteraction: Bool,
                     makeOverlay: @escaping () -> AnyView) {
            guard window == nil else { return }
            // The host's view may not be in its window on the first pass.
            guard let host = view.window, let scene = host.windowScene else {
                guard !isRetrying else { return }
                isRetrying = true
                Task { @MainActor [weak self, weak view] in
                    guard let self, let view else { return }
                    self.isRetrying = false
                    if tour.isPresented {
                        self.present(from: view, tour: tour, blocksInteraction: blocksInteraction,
                                     makeOverlay: makeOverlay)
                    }
                }
                return
            }
            self.tour = tour
            hostWindow = host
            let window = CoachMarkWindow(windowScene: scene)
            window.tour = tour
            window.blocksInteraction = blocksInteraction
            window.windowLevel = .alert + 1
            window.overrideUserInterfaceStyle = host.overrideUserInterfaceStyle
            window.tintColor = host.tintColor
            window.backgroundColor = .clear
            let controller = UIHostingController(rootView: makeOverlay())
            controller.view.backgroundColor = .clear
            window.rootViewController = controller
            // Invisible, and letting touches through, until a step shows.
            window.alpha = 0
            window.isHidden = false
            self.window = window
            isRevealed = false
            tick()
            let link = CADisplayLink(target: self, selector: #selector(tick))
            link.add(to: .main, forMode: .common)
            displayLink = link
        }

        func close() {
            displayLink?.invalidate()
            displayLink = nil
            tour = nil
            guard let window else { return }
            self.window = nil
            let host = hostWindow
            let wasKey = window.isKeyWindow
            UIView.animate(withDuration: 0.2, animations: { window.alpha = 0 }, completion: { _ in
                window.isHidden = true
                window.rootViewController = nil
                if wasKey { host?.makeKey() }
                UIAccessibility.post(notification: .screenChanged, argument: nil)
            })
        }

        @objc private func tick() {
            guard let window, let tour else { return }
            if tour.container != window.bounds.size { tour.container = window.bounds.size }
            let insets = window.safeAreaInsets
            let safeArea = CoachMarkLayout.Insets(top: insets.top, leading: insets.left,
                                                  bottom: insets.bottom, trailing: insets.right)
            if tour.safeArea != safeArea { tour.safeArea = safeArea }
            tour.isAppActive = UIApplication.shared.applicationState == .active
            tour.isVoiceOverRunning = UIAccessibility.isVoiceOverRunning
            let windows = window.windowScene?.windows.sorted { lhs, _ in lhs.isKeyWindow } ?? []
            tour.update(now: Date()) { step in
                CoachMarkTargets.shared.frame(of: step.target, in: window, searching: windows)
            }
            if !isRevealed, tour.phase == .showing { reveal(window) }
        }

        private func reveal(_ window: CoachMarkWindow) {
            isRevealed = true
            if window.blocksInteraction { window.makeKey() }
            let reduceMotion = UIAccessibility.isReduceMotionEnabled
            UIView.animate(withDuration: reduceMotion ? 0.15 : 0.25) { window.alpha = 1 }
            UIAccessibility.post(notification: .screenChanged, argument: nil)
        }
    }
}

/// Lets touches through while there is nothing to point at, and outside the
/// coach mark for styles that don't block the screen. Tells the tour while a
/// finger is down, so auto-dismiss can wait.
private final class CoachMarkWindow: UIWindow {
    weak var tour: CoachMarkTour?
    var blocksInteraction = true

    override func hitTest(_ point: CGPoint, with event: UIEvent?) -> UIView? {
        guard let tour, tour.showsTarget else { return nil }
        if !blocksInteraction {
            guard let frame = tour.interactiveFrame, frame.contains(point) else { return nil }
        }
        return super.hitTest(point, with: event)
    }

    override func sendEvent(_ event: UIEvent) {
        if event.type == .touches, let touches = event.allTouches {
            tour?.isTouching = touches.contains { $0.phase != .ended && $0.phase != .cancelled }
        }
        super.sendEvent(event)
    }
}
