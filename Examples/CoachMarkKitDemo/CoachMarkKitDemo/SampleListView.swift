import CoachMarkKit
import SwiftUI

/// A sample list in a sheet, with toolbar buttons, as in an app: the tour
/// points at a toolbar button inside a sheet, a row and a bottom button.
struct SampleListView: View {
    let style: DemoStyle
    let timing: CoachMarkTiming
    let log: (String) -> Void

    @Environment(\.dismiss) private var dismiss
    @State private var tour: CoachMarkTour

    init(style: DemoStyle, timing: CoachMarkTiming, log: @escaping (String) -> Void) {
        self.style = style
        self.timing = timing
        self.log = log
        _tour = State(initialValue: CoachMarkTour(
            id: "demo.lists",
            steps: [
                CoachMarkStep(target: "switcher", eyebrow: "Other lists", title: "Switch lists here",
                              message: "Each list is one part of your plan. Tap here to jump to another and choose what it shows."),
                CoachMarkStep(target: "workouts", eyebrow: "Progress", title: "Track progress at a glance",
                              message: "Each row fills as you tick things off, so you see the week without opening it.",
                              shape: .roundedRect(cornerRadius: 14)),
                CoachMarkStep(target: "add", eyebrow: "Make it yours", title: "Add a list",
                              message: "Start a list for anything you track each week.", shape: .capsule,
                              action: CoachMarkAction("Add one now") {})
            ],
            timing: timing,
            store: InMemoryCoachMarkStore()
        ))
    }

    var body: some View {
        NavigationStack {
            List {
                if style == .inline {
                    CoachMarkInlineTip(id: "demo.inline", title: "Your other lists live up here",
                                       message: "Tap the stack to switch lists or pick what each one shows.",
                                       actionTitle: "Show me", store: InMemoryCoachMarkStore()) {
                        tour.start()
                    }
                    .listRowInsets(EdgeInsets())
                    .listRowBackground(Color.clear)
                }
                Section("On your Today screen") {
                    row("Groceries", "Milk, eggs, coffee", "cart", progress: 0.3)
                    row("Workouts", "3 of 4 this week", "figure.run", progress: 0.75)
                        .coachMarkTarget("workouts")
                    row("Reading", "Chapter 12 of 30", "book", progress: 0.4)
                }
                Section("More lists") {
                    row("Budget", "Monthly spending", "creditcard", progress: 0.6)
                    row("Travel", "Lisbon in March", "airplane", progress: 0.1)
                    row("Habits", "Water, stretch, sleep", "leaf", progress: 0.9)
                }
            }
            .safeAreaInset(edge: .bottom) {
                Button {} label: {
                    Label("New list", systemImage: "plus")
                        .font(.body.weight(.semibold))
                        .padding(.horizontal, 22)
                        .frame(minHeight: 50)
                        .background(Capsule().fill(.tint))
                        .foregroundStyle(.white)
                }
                .coachMarkTarget("add")
                .padding(.bottom, 8)
            }
            .navigationTitle("Weekly plan")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Close", systemImage: "xmark") { dismiss() }
                }
                ToolbarItem(placement: .primaryAction) {
                    // An Image label, so SwiftUI keeps the tagged view on screen in the bar.
                    Button { tour.start() } label: { Image(systemName: "square.stack") }
                        .accessibilityLabel("Switch lists")
                        .coachMarkTarget("switcher")
                        .coachMarkBeacon(style == .inline)
                }
            }
        }
        .coachMarkTour(tour)
        .modifier(DemoStyleModifier(style: style))
        .task {
            tour.onEvent = { event in
                switch event {
                case .stepShown(_, let index, let target): log("Shown step \(index + 1): \(target)")
                case .ended(_, let reason, let index, let duration):
                    log("Ended at step \(index + 1): \(reason), \(duration.formatted(.number.precision(.fractionLength(1)))) s")
                }
            }
            if style != .inline { tour.startIfNeeded() }
        }
    }

    private func row(_ title: String, _ subtitle: String, _ icon: String, progress: Double) -> some View {
        HStack(spacing: 14) {
            Image(systemName: icon)
                .font(.body.weight(.semibold))
                .foregroundStyle(.tint)
                .frame(width: 40, height: 40)
                .background(RoundedRectangle(cornerRadius: 11).fill(.tint.opacity(0.12)))
            VStack(alignment: .leading, spacing: 4) {
                Text(title).font(.headline)
                Text(subtitle).font(.subheadline).foregroundStyle(.secondary)
                ProgressView(value: progress).tint(.accentColor)
            }
        }
        .padding(.vertical, 4)
    }
}

/// Applies the chosen built-in style.
private struct DemoStyleModifier: ViewModifier {
    let style: DemoStyle

    func body(content: Content) -> some View {
        switch style {
        case .spotlightCard, .inline: content.coachMarkStyle(.spotlightCard)
        case .popover: content.coachMarkStyle(.popover)
        case .cutout: content.coachMarkStyle(.cutout)
        case .sheet: content.coachMarkStyle(.sheet)
        }
    }
}
