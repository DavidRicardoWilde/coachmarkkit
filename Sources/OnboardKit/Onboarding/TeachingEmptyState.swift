import SwiftUI

/// An empty screen that teaches: what will appear here, why it's worth it,
/// and the one step that gets there. Use it where a list or a feed is empty
/// on first visit, instead of an explanation up front.
///
/// ```swift
/// if entries.isEmpty {
///     TeachingEmptyState(systemImage: "book", title: "Moments worth sharing",
///                        message: "Write a line, add a photo, mark a first.",
///                        actionTitle: "Write the first entry", action: compose,
///                        secondaryTitle: "Create a family to share", secondaryAction: createFamily,
///                        footnote: "Journal stays private until you create a family.")
/// }
/// ```
public struct TeachingEmptyState: View {
    private let systemImage: String
    private let title: Text
    private let message: Text
    private let actionTitle: Text?
    private let action: (() -> Void)?
    private let secondaryTitle: Text?
    private let secondaryAction: (() -> Void)?
    private let footnote: Text?
    @Environment(\.coachMarkTheme) private var theme

    public init(
        systemImage: String,
        title: LocalizedStringKey,
        message: LocalizedStringKey,
        actionTitle: LocalizedStringKey? = nil,
        action: (() -> Void)? = nil,
        secondaryTitle: LocalizedStringKey? = nil,
        secondaryAction: (() -> Void)? = nil,
        footnote: LocalizedStringKey? = nil
    ) {
        self.systemImage = systemImage
        self.title = Text(title)
        self.message = Text(message)
        self.actionTitle = actionTitle.map { Text($0) }
        self.action = action
        self.secondaryTitle = secondaryTitle.map { Text($0) }
        self.secondaryAction = secondaryAction
        self.footnote = footnote.map { Text($0) }
    }

    public var body: some View {
        let accent = theme.resolvedAccent
        VStack(spacing: 14) {
            OnboardingIconTile(systemImage: systemImage, accent: accent, size: 64)
                .padding(.bottom, 4)
            title
                .font(.title3.weight(.bold))
                .accessibilityAddTraits(.isHeader)
            message
                .font(.body)
                .foregroundStyle(.secondary)
            VStack(spacing: 4) {
                if let actionTitle, let action {
                    OnboardingPrimaryButton(title: actionTitle, identifier: "emptyState.action", action: action)
                        .frame(maxWidth: 320)
                }
                if let secondaryTitle, let secondaryAction {
                    CoachMarkTextButton(title: secondaryTitle, color: accent, identifier: "emptyState.secondary",
                                        action: secondaryAction)
                }
            }
            .padding(.top, 6)
            if let footnote {
                footnote.font(.footnote).foregroundStyle(.secondary)
            }
        }
        .multilineTextAlignment(.center)
        .fixedSize(horizontal: false, vertical: true)
        .frame(maxWidth: 420)
        .padding(24)
        .frame(maxWidth: .infinity)
        .accessibilityElement(children: .contain)
    }
}
