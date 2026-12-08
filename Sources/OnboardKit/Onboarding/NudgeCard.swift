import SwiftUI

/// A `Nudge` as a card in your layout: what's at stake, one action, and
/// "Not now". Put it where the moment is, such as at the top of a list that
/// just grew; it draws nothing when the nudge isn't due.
///
/// ```swift
/// NudgeCard(backupNudge, when: records.count >= 10 && !backupOn,
///           systemImage: "icloud", title: "23 records, only on this iPhone",
///           message: "Turn on backup so a lost phone doesn't lose them.",
///           actionTitle: "Back up now") { showsBackup = true }
/// ```
public struct NudgeCard: View {
    private let nudge: Nudge
    private let condition: Bool
    private let systemImage: String?
    private let title: Text
    private let message: Text
    private let actionTitle: Text
    private let footnote: Text?
    private let action: () -> Void
    @Environment(\.coachMarkTheme) private var theme
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    /// - Parameters:
    ///   - when: Your trigger. The card shows when it holds and the nudge is due.
    ///   - footnote: A line under the buttons, such as "Asks once more after a week". Optional.
    ///   - action: Runs after the nudge is recorded as accepted.
    public init(
        _ nudge: Nudge,
        when condition: Bool,
        systemImage: String? = nil,
        title: LocalizedStringKey,
        message: LocalizedStringKey,
        actionTitle: LocalizedStringKey,
        footnote: LocalizedStringKey? = nil,
        action: @escaping () -> Void
    ) {
        self.nudge = nudge
        self.condition = condition
        self.systemImage = systemImage
        self.title = Text(title)
        self.message = Text(message)
        self.actionTitle = Text(actionTitle)
        self.footnote = footnote.map { Text($0) }
        self.action = action
    }

    public var body: some View {
        let isDue = nudge.isDue(when: condition)
        Group {
            if isDue {
                let accent = theme.resolvedAccent
                VStack(alignment: .leading, spacing: 12) {
                    HStack(alignment: .top, spacing: 12) {
                        if let systemImage {
                            OnboardingIconTile(systemImage: systemImage, accent: accent)
                        }
                        VStack(alignment: .leading, spacing: 4) {
                            title.font(.headline).accessibilityAddTraits(.isHeader)
                            message.font(.subheadline).foregroundStyle(.secondary)
                        }
                        .fixedSize(horizontal: false, vertical: true)
                    }
                    HStack(spacing: 8) {
                        OnboardingPrimaryButton(title: actionTitle, identifier: "nudge.action") {
                            nudge.accept()
                            action()
                        }
                        .fixedSize()
                        CoachMarkTextButton(title: Text("coachMark.notNow", bundle: .module),
                                            identifier: "nudge.decline") { nudge.decline() }
                    }
                    if let footnote {
                        footnote.font(.footnote).foregroundStyle(.secondary)
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(16)
                .onboardingCard(theme)
                .accessibilityElement(children: .contain)
                .transition(reduceMotion ? .opacity : .opacity.combined(with: .move(edge: .top)))
            }
        }
        .animation(reduceMotion ? nil : .snappy, value: isDue)
    }
}
