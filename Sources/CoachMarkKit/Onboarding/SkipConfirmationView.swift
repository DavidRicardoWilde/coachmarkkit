import SwiftUI

/// One thing that waits when someone skips setup, for `SkipConfirmationView`.
public struct SkipConsequence: Identifiable {
    public var id: String
    public var systemImage: String
    public var title: Text
    public var detail: Text?

    public init(id: String, systemImage: String, title: LocalizedStringKey, detail: LocalizedStringKey? = nil) {
        self.init(id: id, systemImage: systemImage, title: Text(title), detail: detail.map { Text($0) })
    }

    public init(id: String, systemImage: String, title: Text, detail: Text?) {
        self.id = id
        self.systemImage = systemImage
        self.title = title
        self.detail = detail
    }
}

/// An honest exit from onboarding: what skipping leaves undone, a short way
/// to do the essentials, and the skip itself, never hidden. Present it in a
/// sheet when someone taps Skip.
///
/// ```swift
/// .sheet(isPresented: $confirmsSkip) {
///     SkipConfirmationView(
///         title: "Explore first? Sure.",
///         message: "Here's what waits until you finish. You can do each from Home later.",
///         consequences: [
///             SkipConsequence(id: "backup", systemImage: "icloud.slash", title: "Backup is off",
///                             detail: "Records stay only on this iPhone."),
///         ],
///         continueTitle: "Quick start · 30 seconds", onContinue: showQuickStart,
///         onSkip: enterApp)
///     .presentationDetents([.medium, .large])
/// }
/// ```
public struct SkipConfirmationView: View {
    private let title: Text
    private let message: Text?
    private let consequences: [SkipConsequence]
    private let continueTitle: Text
    private let onContinue: () -> Void
    private let skipTitle: Text?
    private let onSkip: () -> Void
    @Environment(\.coachMarkTheme) private var theme

    /// - Parameters:
    ///   - continueTitle: The way back in, such as "Quick start".
    ///   - skipTitle: The exit; "Skip for now" if nil.
    public init(
        title: LocalizedStringKey,
        message: LocalizedStringKey? = nil,
        consequences: [SkipConsequence],
        continueTitle: LocalizedStringKey,
        onContinue: @escaping () -> Void,
        skipTitle: LocalizedStringKey? = nil,
        onSkip: @escaping () -> Void
    ) {
        self.title = Text(title)
        self.message = message.map { Text($0) }
        self.consequences = consequences
        self.continueTitle = Text(continueTitle)
        self.onContinue = onContinue
        self.skipTitle = skipTitle.map { Text($0) }
        self.onSkip = onSkip
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: 18) {
            VStack(alignment: .leading, spacing: 6) {
                title.font(.title2.weight(.bold)).accessibilityAddTraits(.isHeader)
                if let message {
                    message.font(.body).foregroundStyle(.secondary)
                }
            }
            .fixedSize(horizontal: false, vertical: true)
            VStack(alignment: .leading, spacing: 14) {
                ForEach(consequences) { item in
                    HStack(alignment: .top, spacing: 12) {
                        OnboardingIconTile(systemImage: item.systemImage, accent: theme.resolvedAccent, size: 36)
                        VStack(alignment: .leading, spacing: 2) {
                            item.title.font(.body.weight(.semibold))
                            if let detail = item.detail {
                                detail.font(.subheadline).foregroundStyle(.secondary)
                            }
                        }
                        .fixedSize(horizontal: false, vertical: true)
                    }
                    .accessibilityElement(children: .combine)
                }
            }
            Spacer(minLength: 0)
            VStack(spacing: 4) {
                OnboardingPrimaryButton(title: continueTitle, identifier: "skipConfirmation.continue",
                                        action: onContinue)
                CoachMarkTextButton(title: skipTitle ?? Text("onboarding.skipForNow", bundle: .module),
                                    identifier: "skipConfirmation.skip", action: onSkip)
            }
        }
        .padding(24)
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}
