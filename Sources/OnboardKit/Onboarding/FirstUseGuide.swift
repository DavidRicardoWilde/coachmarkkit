import Observation
import SwiftUI

/// Coaching for the first time someone uses a feature: a few numbered
/// instructions beside the real controls, ticked off as they go, and gone
/// for good once they finish. Learning by doing, not by reading a tour.
///
/// ```swift
/// @State private var guide = FirstUseGuide(id: "kicks", steps: [
///     "Lie on your side, somewhere quiet",
///     "Tap the circle each time you feel a move",
///     "Tap Finish when you're done",
/// ])
///
/// VStack {
///     FirstUseGuideView(guide)
///     KickCounter(onFirstTap: { guide.advance(to: 2) }, onSave: { guide.finish() })
/// }
/// ```
@MainActor
@Observable
public final class FirstUseGuide {
    /// Names the guide in the store.
    public let id: String
    /// Bump to show a changed guide again.
    public let version: Int
    public var steps: [Text]
    @ObservationIgnored public var store: CoachMarkStore

    /// The step being done now, from 0.
    public private(set) var currentStep = 0
    /// Finished, now or in an earlier session.
    public private(set) var isFinished: Bool

    public convenience init(
        id: String,
        version: Int = 1,
        steps: [LocalizedStringKey],
        store: CoachMarkStore = UserDefaultsCoachMarkStore.standard
    ) {
        self.init(id: id, version: version, steps: steps.map { Text($0) }, store: store)
    }

    public init(
        id: String,
        version: Int = 1,
        steps: [Text],
        store: CoachMarkStore = UserDefaultsCoachMarkStore.standard
    ) {
        self.id = id
        self.version = version
        self.steps = steps
        self.store = store
        isFinished = store.hasSeen("\(id).v\(version)")
    }

    /// The guide should be on screen.
    public var isActive: Bool { CoachMarkTour.isEnabled && !isFinished }

    /// Ticks off the current step. Past the last one it does nothing; call `finish()`.
    public func advance() {
        advance(to: currentStep + 1)
    }

    /// Moves to `step`, ticking off the ones before it. Never moves back.
    public func advance(to step: Int) {
        let target = min(step, steps.count)
        if target > currentStep { currentStep = target }
    }

    /// The person did the real thing: hide the guide for good.
    public func finish() {
        store.markSeen("\(id).v\(version)")
        currentStep = steps.count
        isFinished = true
    }

    /// Shows the guide again from the first step.
    public func reset() {
        store.reset("\(id).v\(version)")
        currentStep = 0
        isFinished = false
    }
}

/// The numbered steps of a `FirstUseGuide`, as a card in your layout.
/// Done steps are ticked and the current one stands out. Draws nothing once
/// the guide is finished.
public struct FirstUseGuideView: View {
    private let guide: FirstUseGuide
    private let title: Text?
    private let footnote: Text?
    @Environment(\.coachMarkTheme) private var theme
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    /// - Parameters:
    ///   - title: A heading over the steps, such as "Your first count". Optional.
    ///   - footnote: The line under the steps; "These tips go away once you've done it." if nil.
    public init(_ guide: FirstUseGuide, title: LocalizedStringKey? = nil, footnote: LocalizedStringKey? = nil) {
        self.guide = guide
        self.title = title.map { Text($0) }
        self.footnote = footnote.map { Text($0) }
    }

    public var body: some View {
        Group {
            if guide.isActive {
                let accent = theme.resolvedAccent
                VStack(alignment: .leading, spacing: 12) {
                    if let title {
                        title.font(.headline).accessibilityAddTraits(.isHeader)
                    }
                    ForEach(Array(guide.steps.enumerated()), id: \.offset) { index, step in
                        FirstUseGuideRow(number: index + 1, text: step, total: guide.steps.count,
                                         state: index < guide.currentStep ? .done
                                             : index == guide.currentStep ? .current : .upcoming,
                                         accent: accent)
                    }
                    (footnote ?? Text("onboarding.guide.footnote", bundle: .module))
                        .font(.footnote)
                        .foregroundStyle(.secondary)
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(16)
                .background(accent.opacity(0.08), in: RoundedRectangle(cornerRadius: 20, style: .continuous))
                .accessibilityElement(children: .contain)
                .transition(reduceMotion ? .opacity : .opacity.combined(with: .scale(scale: 0.97, anchor: .top)))
            }
        }
        .animation(reduceMotion ? nil : .snappy, value: guide.currentStep)
        .animation(reduceMotion ? nil : .snappy, value: guide.isFinished)
    }
}

private struct FirstUseGuideRow: View {
    enum Phase { case done, current, upcoming }

    let number: Int
    let text: Text
    let total: Int
    let state: Phase
    let accent: Color
    @Environment(\.coachMarkTheme) private var theme

    var body: some View {
        HStack(alignment: .firstTextBaseline, spacing: 12) {
            ZStack {
                Circle().fill(state == .current ? accent : accent.opacity(state == .done ? 0.18 : 0.08))
                if state == .done {
                    Image(systemName: "checkmark").font(.caption.weight(.bold)).foregroundStyle(accent)
                } else {
                    Text(number, format: .number)
                        .font(.caption.weight(.bold))
                        .foregroundStyle(state == .current ? .white : accent)
                }
            }
            .frame(width: 24, height: 24)
            .alignmentGuide(.firstTextBaseline) { $0[VerticalAlignment.center] + 5 }
            .accessibilityHidden(true)
            text
                .font(state == .current ? .body.weight(.semibold) : .body)
                .foregroundStyle(state == .upcoming ? .secondary : .primary)
                .strikethrough(state == .done, color: .secondary)
                .fixedSize(horizontal: false, vertical: true)
        }
        .accessibilityElement(children: .combine)
        .accessibilityLabel(Text("coachMark.step \(number) \(total)", bundle: .module) + Text(verbatim: ", ") + text)
        .accessibilityValue(state == .done ? Text("coachMark.done", bundle: .module) : Text(verbatim: ""))
    }
}
