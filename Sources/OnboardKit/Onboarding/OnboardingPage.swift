import SwiftUI

/// The frame of a full-screen onboarding step: eyebrow, title and message at
/// the top, your content in the middle (it scrolls), and the buttons pinned to
/// the bottom. The welcome, the "two paths" question, a quick start form and
/// a guided first entry all fit in it.
///
/// ```swift
/// OnboardingPage(eyebrow: "Step 1 · Baby", title: "What stage is your baby at?",
///                message: "Daily fills with the cards that fit.",
///                actionTitle: "Set up · about 2 min", isActionEnabled: stage != nil, action: setUp,
///                secondaryTitle: "Explore the app first", secondaryAction: explore) {
///     OnboardingChoiceList(stages, selection: $stage)
/// }
/// ```
public struct OnboardingPage<Content: View>: View {
    private let eyebrow: Text?
    private let title: Text
    private let message: Text?
    private let actionTitle: Text
    private let isActionEnabled: Bool
    private let action: () -> Void
    private let secondaryTitle: Text?
    private let secondaryAction: (() -> Void)?
    private let footnote: Text?
    private let content: Content
    @Environment(\.coachMarkTheme) private var theme

    /// - Parameters:
    ///   - isActionEnabled: Turn off the primary button until the step is answered.
    ///   - footnote: A line under the buttons, such as "Daily keeps a short setup list until you're done".
    public init(
        eyebrow: LocalizedStringKey? = nil,
        title: LocalizedStringKey,
        message: LocalizedStringKey? = nil,
        actionTitle: LocalizedStringKey,
        isActionEnabled: Bool = true,
        action: @escaping () -> Void,
        secondaryTitle: LocalizedStringKey? = nil,
        secondaryAction: (() -> Void)? = nil,
        footnote: LocalizedStringKey? = nil,
        @ViewBuilder content: () -> Content
    ) {
        self.eyebrow = eyebrow.map { Text($0) }
        self.title = Text(title)
        self.message = message.map { Text($0) }
        self.actionTitle = Text(actionTitle)
        self.isActionEnabled = isActionEnabled
        self.action = action
        self.secondaryTitle = secondaryTitle.map { Text($0) }
        self.secondaryAction = secondaryAction
        self.footnote = footnote.map { Text($0) }
        self.content = content()
    }

    public var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 24) {
                VStack(alignment: .leading, spacing: 8) {
                    if let eyebrow {
                        eyebrow.font(.caption.weight(.bold)).foregroundStyle(theme.resolvedAccent)
                    }
                    title.font(.largeTitle.weight(.bold)).accessibilityAddTraits(.isHeader)
                    if let message {
                        message.font(.body).foregroundStyle(.secondary)
                    }
                }
                .fixedSize(horizontal: false, vertical: true)
                content
            }
            .frame(maxWidth: 560, alignment: .leading)
            .frame(maxWidth: .infinity)
            .padding(.horizontal, 24)
            .padding(.top, 32)
            .padding(.bottom, 16)
        }
        .scrollBounceBehavior(.basedOnSize)
        .safeAreaInset(edge: .bottom, spacing: 0) {
            VStack(spacing: 4) {
                OnboardingPrimaryButton(title: actionTitle, identifier: "onboardingPage.action",
                                        isEnabled: isActionEnabled, action: action)
                if let secondaryTitle, let secondaryAction {
                    CoachMarkTextButton(title: secondaryTitle, identifier: "onboardingPage.secondary",
                                        action: secondaryAction)
                }
                if let footnote {
                    footnote
                        .font(.footnote)
                        .foregroundStyle(.secondary)
                        .multilineTextAlignment(.center)
                        .padding(.top, 2)
                }
            }
            .frame(maxWidth: 560)
            .padding(.horizontal, 24)
            .padding(.top, 12)
            .padding(.bottom, 8)
            .frame(maxWidth: .infinity)
            .background(.bar)
        }
    }
}
