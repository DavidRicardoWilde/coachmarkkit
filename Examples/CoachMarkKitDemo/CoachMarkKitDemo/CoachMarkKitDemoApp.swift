import CoachMarkKit
import SwiftUI

let rose = Color(red: 0.85, green: 0.40, blue: 0.56)

@main
struct CoachMarkKitDemoApp: App {
    var body: some Scene {
        WindowGroup {
            DemoView()
                .tint(rose)
                // The overlay can't read `.tint`, so the theme carries the accent.
                .coachMarkTheme(CoachMarkTheme(accent: rose))
        }
    }
}

/// Which look the demo tour uses.
enum DemoStyle: String, CaseIterable, Identifiable {
    case spotlightCard = "Spotlight card"
    case popover = "Popover"
    case cutout = "Cutout"
    case sheet = "Sheet"
    case inline = "Inline tip"

    var id: Self { self }
}

/// The settings screen: pick a style and timing, then run the tour on the sample list.
struct DemoView: View {
    @State private var style: DemoStyle = .spotlightCard
    @State private var autoDismiss = 0
    @State private var indicator: CoachMarkProgressIndicator = .bar
    @State private var dwell = 0
    @State private var isShowingList = false
    @State private var events: [String] = []

    var body: some View {
        NavigationStack {
            Form {
                Section("Style") {
                    Picker("Style", selection: $style) {
                        ForEach(DemoStyle.allCases) { Text($0.rawValue).tag($0) }
                    }
                    .pickerStyle(.inline)
                    .labelsHidden()
                }
                Section {
                    Stepper(autoDismiss == 0 ? "Auto-dismiss: off" : "Auto-dismiss: \(autoDismiss) s",
                            value: $autoDismiss, in: 0...15)
                    Picker("Indicator", selection: $indicator) {
                        Text("Bar").tag(CoachMarkProgressIndicator.bar)
                        Text("Ring").tag(CoachMarkProgressIndicator.ring)
                        Text("Hidden").tag(CoachMarkProgressIndicator.hidden)
                    }
                    .disabled(autoDismiss == 0)
                    Stepper(dwell == 0 ? "Minimum time before Next: off" : "Minimum time before Next: \(dwell) s",
                            value: $dwell, in: 0...10)
                } header: {
                    Text("Timing")
                } footer: {
                    Text("Auto-dismiss pauses while you touch the coach mark and is off while VoiceOver runs.")
                }
                Section {
                    NavigationLink("Onboarding patterns") { OnboardingPatternsView() }
                        .accessibilityIdentifier("demo.onboarding")
                } footer: {
                    Text("Setup checklist, nudge, first-use guide, empty state, choices, skip check and first win.")
                }
                Section {
                    Button("Open the sample list") { isShowingList = true }
                        .accessibilityIdentifier("demo.open")
                    Button("Forget seen tours", role: .destructive) {
                        UserDefaultsCoachMarkStore.standard.resetAll()
                        events.append("Reset all tours")
                    }
                }
                if !events.isEmpty {
                    Section("Events") {
                        ForEach(Array(events.enumerated().reversed()), id: \.offset) { Text($0.element).font(.footnote) }
                    }
                }
            }
            .navigationTitle("CoachMarkKit")
            .onAppear(perform: openFromLaunchArgument)
            .sheet(isPresented: $isShowingList) {
                SampleListView(style: style, timing: timing) { events.append($0) }
            }
        }
    }

    /// `-demoStyle cutout` (a case name) opens the sample list in that style, for screenshots.
    private func openFromLaunchArgument() {
        guard let name = UserDefaults.standard.string(forKey: "demoStyle"),
              let match = DemoStyle.allCases.first(where: { "\($0)" == name }) else { return }
        style = match
        isShowingList = true
    }

    private var timing: CoachMarkTiming {
        CoachMarkTiming(
            autoDismiss: autoDismiss == 0 ? nil : .seconds(autoDismiss),
            autoDismissIndicator: indicator,
            minimumDwell: .seconds(dwell),
            showDelay: .milliseconds(300)
        )
    }
}
