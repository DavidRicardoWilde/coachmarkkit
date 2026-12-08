import SwiftUI

/// The moment after someone does the real thing for the first time: say
/// what they achieved, show it, and offer the natural next step while the
/// value is fresh. "First feed logged. Who else feeds Mia?"
///
/// ```swift
/// .sheet(isPresented: $showsFirstWin) {
///     MilestoneView(systemImage: "checkmark", title: "Mia's first feed is logged",
///                   message: "Next time it's one tap from Home.",
///                   actionTitle: "Invite family", action: invite,
///                   secondaryTitle: "Just me for now", secondaryAction: { showsFirstWin = false }) {
///         Label("Bottle · 90 ml", systemImage: "drop")
///     }
/// }
/// ```
///
/// To show it once, keep a key in a `CoachMarkStore`:
/// `if !store.hasSeen("firstFeed") { store.markSeen("firstFeed"); showsFirstWin = true }`.
public struct MilestoneView<Content: View>: View {
    private let systemImage: String
    private let title: Text
    private let message: Text?
    private let actionTitle: Text
    private let action: () -> Void
    private let secondaryTitle: Text?
    private let secondaryAction: (() -> Void)?
    private let content: Content
    @Environment(\.coachMarkTheme) private var theme
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var appeared = false

    /// - Parameter content: What was achieved, such as a summary of the new record. Optional.
    public init(
        systemImage: String = "checkmark",
        title: LocalizedStringKey,
        message: LocalizedStringKey? = nil,
        actionTitle: LocalizedStringKey,
        action: @escaping () -> Void,
        secondaryTitle: LocalizedStringKey? = nil,
        secondaryAction: (() -> Void)? = nil,
        @ViewBuilder content: () -> Content
    ) {
        self.systemImage = systemImage
        self.title = Text(title)
        self.message = message.map { Text($0) }
        self.actionTitle = Text(actionTitle)
        self.action = action
        self.secondaryTitle = secondaryTitle.map { Text($0) }
        self.secondaryAction = secondaryAction
        self.content = content()
    }

    public var body: some View {
        let accent = theme.resolvedAccent
        VStack(spacing: 18) {
            Spacer(minLength: 0)
            ZStack {
                Circle().fill(accent.opacity(0.14)).frame(width: 112, height: 112)
                    .scaleEffect(appeared || reduceMotion ? 1 : 0.6)
                Circle().fill(accent).frame(width: 76, height: 76)
                Image(systemName: systemImage)
                    .font(.system(size: 34, weight: .bold))
                    .foregroundStyle(.white)
            }
            .accessibilityHidden(true)
            VStack(spacing: 8) {
                title.font(.title2.weight(.bold)).accessibilityAddTraits(.isHeader)
                if let message {
                    message.font(.body).foregroundStyle(.secondary)
                }
            }
            .multilineTextAlignment(.center)
            .fixedSize(horizontal: false, vertical: true)
            content
                .frame(maxWidth: .infinity)
            Spacer(minLength: 0)
            VStack(spacing: 4) {
                OnboardingPrimaryButton(title: actionTitle, identifier: "milestone.action", action: action)
                if let secondaryTitle, let secondaryAction {
                    CoachMarkTextButton(title: secondaryTitle, identifier: "milestone.secondary",
                                        action: secondaryAction)
                }
            }
        }
        .padding(24)
        .frame(maxWidth: .infinity)
        .sensoryFeedback(.success, trigger: appeared) { _, new in new }
        .onAppear {
            withAnimation(reduceMotion ? nil : .spring(response: 0.5, dampingFraction: 0.6)) { appeared = true }
        }
    }
}

extension MilestoneView where Content == EmptyView {
    /// A milestone with nothing between the message and the buttons.
    public init(
        systemImage: String = "checkmark",
        title: LocalizedStringKey,
        message: LocalizedStringKey? = nil,
        actionTitle: LocalizedStringKey,
        action: @escaping () -> Void,
        secondaryTitle: LocalizedStringKey? = nil,
        secondaryAction: (() -> Void)? = nil
    ) {
        self.init(systemImage: systemImage, title: title, message: message, actionTitle: actionTitle,
                  action: action, secondaryTitle: secondaryTitle, secondaryAction: secondaryAction) { EmptyView() }
    }
}
