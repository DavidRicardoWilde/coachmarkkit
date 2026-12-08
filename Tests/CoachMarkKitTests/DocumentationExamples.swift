import SwiftUI
import XCTest
@testable import CoachMarkKit

// Compiles the README's Swift snippets against the public API, so a change
// that breaks them fails the build. Nothing here is run.

private struct QuickStartView: View {
    @State private var tour = CoachMarkTour(id: "lists", steps: [
        CoachMarkStep(target: "switcher",
                      title: "Switch lists here",
                      message: "Each list is one part of your plan."),
        CoachMarkStep(target: "add",
                      title: "Add a list",
                      message: "Start a list for anything you track each week.",
                      shape: .capsule)
    ])

    var body: some View {
        NavigationStack {
            Text("Lists")
                .toolbar {
                    Button("Lists", systemImage: "square.stack") { }
                        .coachMarkTarget("switcher")
                    Button("Add", systemImage: "plus") { }
                        .coachMarkTarget("add")
                }
        }
        .coachMarkTour(tour)
        .coachMarkStyle(.cutout)
        .coachMarkTheme(CoachMarkTheme(
            dim: .black.opacity(0.6),
            accent: .orange,
            primaryFill: .orange,
            primaryLabel: .white,
            cornerRadius: 20
        ))
        .onAppear { tour.startIfNeeded() }
    }
}

private struct InlineTipView: View {
    let tour: CoachMarkTour
    let tipDismissed: Bool

    var body: some View {
        VStack {
            CoachMarkInlineTip(id: "lists.new",
                               title: "Your other lists live up here",
                               message: "Tap the stack to switch lists.",
                               actionTitle: "Show me") { tour.start() }
            Button("Lists", systemImage: "square.stack") { }
                .coachMarkBeacon(!tipDismissed)
        }
    }
}

private struct BannerStyle: CoachMarkStyle {
    func makeBody(configuration: Configuration) -> some View {
        VStack {
            Spacer()
            HStack {
                configuration.step.title
                Spacer()
                Button(action: configuration.next) { configuration.closingTitle }
                    .disabled(!configuration.canAdvance)
            }
            .padding()
            .background(.thinMaterial)
        }
    }
}

@MainActor
final class DocumentationExamplesTests: XCTestCase {
    func testReadmeSnippetsBuild() {
        let step = CoachMarkStep(target: "backup",
                                 eyebrow: "Keep it safe",
                                 title: "Back up your plans",
                                 message: "Copies go to iCloud every night.",
                                 shape: .roundedRect(cornerRadius: 14),
                                 action: CoachMarkAction("Turn on backup") { })
        let tour = CoachMarkTour(id: "lists", steps: [step], timing: CoachMarkTiming(
            autoDismiss: .seconds(8),
            autoDismissIndicator: .ring,
            minimumDwell: .seconds(2),
            showDelay: .milliseconds(400),
            patience: .seconds(3)
        ), store: InMemoryCoachMarkStore())
        tour.onEvent = { event in
            switch event {
            case let .stepShown(tour, index, target):
                _ = (tour, index, target)
            case let .ended(tour, reason, index, duration):
                _ = (tour, "\(reason)", index, duration)
            }
        }
        _ = QuickStartView()
        _ = InlineTipView(tour: tour, tipDismissed: false)
        _ = Text("").coachMarkStyle(BannerStyle())
        _ = CutoutCoachMarkStyle(feather: 16)
        XCTAssertFalse(tour.hasBeenSeen)
    }
}
