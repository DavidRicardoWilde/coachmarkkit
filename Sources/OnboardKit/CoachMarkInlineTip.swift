import SwiftUI

/// A tip that takes its place in your layout instead of covering the screen.
/// Nothing is blocked and the page still scrolls. It remembers being
/// dismissed, so it shows once.
///
/// ```swift
/// VStack {
///     CoachMarkInlineTip(id: "lists.new",
///                        title: "Your other lists live up here",
///                        message: "Tap the stack to switch lists.",
///                        actionTitle: "Show me") { tour.start() }
///     ListsView()
/// }
/// ```
///
/// Pair it with `.coachMarkBeacon(_:)` on the control it talks about.
public struct CoachMarkInlineTip: View {
    private let key: String
    private let eyebrow: Text?
    private let title: Text
    private let message: Text
    private let actionTitle: Text?
    private let action: (() -> Void)?
    private let store: CoachMarkStore
    @State private var isDismissed: Bool
    @Environment(\.coachMarkTheme) private var theme
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    /// - Parameters:
    ///   - eyebrow: The label over the title; "New" if nil.
    ///   - actionTitle: A button that runs `action` and dismisses the tip.
    public init(
        id: String,
        version: Int = 1,
        eyebrow: LocalizedStringKey? = nil,
        title: LocalizedStringKey,
        message: LocalizedStringKey,
        actionTitle: LocalizedStringKey? = nil,
        store: CoachMarkStore = UserDefaultsCoachMarkStore.standard,
        action: (() -> Void)? = nil
    ) {
        key = "\(id).v\(version)"
        self.eyebrow = eyebrow.map { Text($0) }
        self.title = Text(title)
        self.message = Text(message)
        self.actionTitle = actionTitle.map { Text($0) }
        self.action = action
        self.store = store
        _isDismissed = State(initialValue: !CoachMarkTour.isEnabled || store.hasSeen("\(id).v\(version)"))
    }

    public var body: some View {
        if !isDismissed {
            let accent = theme.accent ?? .accentColor
            VStack(alignment: .leading, spacing: 8) {
                HStack(spacing: 6) {
                    Image(systemName: "sparkle")
                        .font(.caption.weight(.bold))
                        .accessibilityHidden(true)
                    (eyebrow ?? Text("coachMark.new", bundle: .module))
                        .font(.caption.weight(.bold))
                }
                .foregroundStyle(accent)
                title
                    .font(.headline)
                    .fixedSize(horizontal: false, vertical: true)
                    .accessibilityAddTraits(.isHeader)
                message
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
                    .fixedSize(horizontal: false, vertical: true)
                HStack(spacing: 4) {
                    if let actionTitle {
                        CoachMarkTextButton(title: actionTitle, color: accent, identifier: "coachMark.inline.action") {
                            dismiss()
                            action?()
                        }
                    }
                    CoachMarkTextButton(title: Text("coachMark.notNow", bundle: .module),
                                        identifier: "coachMark.inline.dismiss", action: dismiss)
                }
                .padding(.leading, -8)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(.horizontal, 18)
            .padding(.top, 16)
            .padding(.bottom, 6)
            .background(accent.opacity(0.12), in: RoundedRectangle(cornerRadius: 20, style: .continuous))
            .accessibilityElement(children: .contain)
            .transition(reduceMotion ? .opacity : .opacity.combined(with: .scale(scale: 0.96, anchor: .top)))
        }
    }

    private func dismiss() {
        store.markSeen(key)
        withAnimation(reduceMotion ? nil : .snappy) { isDismissed = true }
    }
}

extension View {
    /// A pulsing dot on this control, to draw the eye to something new.
    /// The pulse stops under Reduce Motion; the dot stays.
    public func coachMarkBeacon(_ isActive: Bool, alignment: Alignment = .topTrailing) -> some View {
        overlay(alignment: alignment) {
            if isActive { CoachMarkBeacon().offset(x: alignment.horizontal == .leading ? -3 : 3, y: -3) }
        }
    }
}

private struct CoachMarkBeacon: View {
    @Environment(\.coachMarkTheme) private var theme
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var pulse = false

    var body: some View {
        let accent = theme.accent ?? .accentColor
        Circle()
            .fill(accent)
            .frame(width: 10, height: 10)
            .background {
                if !reduceMotion {
                    Circle()
                        .stroke(accent, lineWidth: 2)
                        .scaleEffect(pulse ? 3 : 1)
                        .opacity(pulse ? 0 : 0.9)
                        .animation(.easeOut(duration: 1.8).repeatForever(autoreverses: false), value: pulse)
                }
            }
            .onAppear { pulse = true }
            .allowsHitTesting(false)
            .accessibilityHidden(true)
    }
}
