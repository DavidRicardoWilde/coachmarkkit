import SwiftUI

/// One option of an `OnboardingChoiceList`.
public struct OnboardingChoice<ID: Hashable>: Identifiable {
    public var id: ID
    public var title: Text
    public var detail: Text?
    public var systemImage: String?
    /// A small label beside the title, such as "Recommended".
    public var badge: Text?
    public var isEnabled: Bool

    public init(
        id: ID,
        title: LocalizedStringKey,
        detail: LocalizedStringKey? = nil,
        systemImage: String? = nil,
        badge: LocalizedStringKey? = nil,
        isEnabled: Bool = true
    ) {
        self.init(id: id, title: Text(title), detail: detail.map { Text($0) }, systemImage: systemImage,
                  badge: badge.map { Text($0) }, isEnabled: isEnabled)
    }

    /// Builds an option from `Text` values, for text that is already localized or styled.
    public init(id: ID, title: Text, detail: Text?, systemImage: String? = nil, badge: Text? = nil,
                isEnabled: Bool = true) {
        self.id = id
        self.title = title
        self.detail = detail
        self.systemImage = systemImage
        self.badge = badge
        self.isEnabled = isEnabled
    }
}

/// Large, tappable options for the one question onboarding has to ask, such
/// as "Where are you in the journey?", "How do you want to back up?" or
/// "New here, or joining someone?". One can be picked at a time.
///
/// ```swift
/// @State private var stage: Stage?
///
/// OnboardingChoiceList([
///     OnboardingChoice(id: Stage.pregnant, title: "Pregnant", detail: "Week by week", systemImage: "heart"),
///     OnboardingChoice(id: Stage.born, title: "Baby is here", systemImage: "figure.and.child.holdinghands"),
/// ], selection: $stage)
/// ```
public struct OnboardingChoiceList<ID: Hashable>: View {
    private let choices: [OnboardingChoice<ID>]
    @Binding private var selection: ID?
    @Environment(\.coachMarkTheme) private var theme

    public init(_ choices: [OnboardingChoice<ID>], selection: Binding<ID?>) {
        self.choices = choices
        _selection = selection
    }

    public var body: some View {
        let accent = theme.resolvedAccent
        VStack(spacing: 10) {
            ForEach(choices) { choice in
                let isSelected = selection == choice.id
                Button { selection = choice.id } label: {
                    HStack(spacing: 14) {
                        if let systemImage = choice.systemImage {
                            OnboardingIconTile(systemImage: systemImage, accent: accent, size: 44)
                        }
                        VStack(alignment: .leading, spacing: 3) {
                            HStack(spacing: 8) {
                                choice.title.font(.body.weight(.semibold)).foregroundStyle(.primary)
                                if let badge = choice.badge {
                                    badge
                                        .font(.caption2.weight(.bold))
                                        .foregroundStyle(accent)
                                        .padding(.horizontal, 7)
                                        .padding(.vertical, 3)
                                        .background(accent.opacity(0.14), in: Capsule())
                                }
                            }
                            if let detail = choice.detail {
                                detail.font(.subheadline).foregroundStyle(.secondary)
                            }
                        }
                        .multilineTextAlignment(.leading)
                        Spacer(minLength: 8)
                        ZStack {
                            Circle().strokeBorder(isSelected ? accent : Color.primary.opacity(0.25), lineWidth: 2)
                            if isSelected { Circle().fill(accent).padding(5) }
                        }
                        .frame(width: 22, height: 22)
                        .accessibilityHidden(true)
                    }
                    .padding(14)
                    .frame(minHeight: 64)
                    .background {
                        RoundedRectangle(cornerRadius: 18, style: .continuous)
                            .fill(isSelected ? accent.opacity(0.08) : theme.surface)
                            .overlay {
                                RoundedRectangle(cornerRadius: 18, style: .continuous)
                                    .strokeBorder(isSelected ? accent : Color.primary.opacity(0.1),
                                                  lineWidth: isSelected ? 2 : 1)
                            }
                    }
                    .contentShape(Rectangle())
                    .opacity(choice.isEnabled ? 1 : 0.5)
                }
                .buttonStyle(.plain)
                .disabled(!choice.isEnabled)
                .accessibilityAddTraits(isSelected ? .isSelected : [])
                .accessibilityIdentifier("onboardingChoice.\(String(describing: choice.id))")
                .sensoryFeedback(.selection, trigger: isSelected) { _, new in new }
            }
        }
    }
}
