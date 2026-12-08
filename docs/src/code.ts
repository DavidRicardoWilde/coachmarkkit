// Code samples shared by every language. Each has a SwiftUI and/or a Compose version;
// when it has both, the page shows a tab for each. Keep them in step with the README.

export interface Sample {
  swift?: string;
  kotlin?: string;
  swiftFile?: string;
  kotlinFile?: string;
  /** For a sample that is neither, such as a shell command. */
  plain?: { label: string; code: string; kind?: string };
}

export const samples = {
  install: {
    swiftFile: 'Package.swift',
    swift: `dependencies: [
    .package(url: "https://github.com/DavidRicardoWilde/coachmarkkit.git", .upToNextMinor(from: "0.1.0"))
],
targets: [
    .target(
        name: "MyApp",
        dependencies: [.product(name: "CoachMarkKit", package: "coachmarkkit")]
    )
]`,
    kotlinFile: 'settings.gradle.kts · app/build.gradle.kts',
    kotlin: `// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}

// app/build.gradle.kts
dependencies {
    implementation("com.github.DavidRicardoWilde:coachmarkkit:0.1.0")
}`,
  },
  quickStart: {
    swiftFile: 'ListsView.swift',
    swift: `import SwiftUI
import CoachMarkKit

struct ListsView: View {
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
            ListContent()
                .toolbar {
                    Button("Lists", systemImage: "square.stack") { }
                        .coachMarkTarget("switcher")
                    Button("Add", systemImage: "plus") { }
                        .coachMarkTarget("add")
                }
        }
        .coachMarkTour(tour)
        .onAppear { tour.startIfNeeded() }
    }
}`,
    kotlinFile: 'ListsScreen.kt',
    kotlin: `@Composable
fun ListsScreen() {
    val tour = rememberCoachMarkTour(
        id = "lists",
        steps = listOf(
            CoachMarkStep(target = "switcher", title = "Switch lists here",
                          message = "Each list is one part of your plan."),
            CoachMarkStep(target = "add", title = "Add a list",
                          message = "Start a list for anything you track each week.",
                          shape = CoachMarkSpotShape.Capsule),
        ),
    )
    LaunchedEffect(Unit) { tour.startIfNeeded() }

    Box(Modifier.fillMaxSize()) {
        ListContent(
            switcherModifier = Modifier.coachMarkTarget("switcher"),
            addModifier = Modifier.coachMarkTarget("add"),
        )
        CoachMarkHost(tour)
    }
}`,
  },
  runDemo: {
    plain: {
      label: 'TERMINAL',
      code: `# iOS: open in Xcode and run on an iPhone simulator
open Examples/CoachMarkKitDemo/CoachMarkKitDemo.xcodeproj

# Android: install on a running emulator
cd android
./gradlew :demo:installDebug`,
    },
  },
  agentSkill: {
    plain: {
      label: 'Terminal · Claude Code',
      code: `# Any agent that reads Agent Skills: Claude Code, Codex, Cursor, GitHub Copilot, Gemini CLI…
npx skills add DavidRicardoWilde/coachmarkkit

# Claude Code, as a plugin (type it in Claude Code)
/plugin install coachmarkkit --marketplace DavidRicardoWilde/coachmarkkit`,
    },
  },
  agentPrompt: {
    plain: {
      label: 'Prompt',
      kind: 'PROMPT',
      code: `Add CoachMarkKit (https://github.com/DavidRicardoWilde/coachmarkkit) to this app.
Read https://davidricardowilde.github.io/coachmarkkit/llms-full.txt first and follow it.

Build a first-run tour of <the screen> with these steps:
1. <control> – <what it does, in one sentence>
2. <control> – <what it does, in one sentence>

Show it once, keep the default style, localize the text the way the rest of the app does,
and build the project when you are done.`,
    },
  },
  agentsMd: {
    plain: {
      label: 'AGENTS.md',
      kind: 'MARKDOWN',
      code: `## Coach marks
This app uses CoachMarkKit for coach marks, feature tours and inline tips.
Before adding or changing one, read https://davidricardowilde.github.io/coachmarkkit/llms-full.txt
Keep tour ids stable; raise a tour's version to show a changed tour again.`,
    },
  },
  step: {
    swift: `CoachMarkStep(target: "backup",
              eyebrow: "Keep it safe",
              title: "Back up your plans",
              message: "Copies go to iCloud every night.",
              shape: .roundedRect(cornerRadius: 14),
              action: CoachMarkAction("Turn on backup") { settings.backup = true })`,
    kotlin: `CoachMarkStep(
    target = "backup",
    eyebrow = "Keep it safe",
    title = "Back up your plans",
    message = "Copies go to Drive every night.",
    shape = CoachMarkSpotShape.RoundedRect(14.dp),
    action = CoachMarkAction("Turn on backup") { settings.backup = true },
)`,
  },
  styles: {
    swift: `.coachMarkTour(tour)
.coachMarkStyle(.spotlightCard)   // the default
.coachMarkStyle(.popover)
.coachMarkStyle(.sheet)
.coachMarkStyle(.cutout)          // or CutoutCoachMarkStyle(feather: 16)`,
    kotlin: `CoachMarkHost(tour, style = CoachMarkStyle.SpotlightCard)   // the default
CoachMarkHost(tour, style = CoachMarkStyle.Popover)
CoachMarkHost(tour, style = CoachMarkStyle.Sheet)
CoachMarkHost(tour, style = CoachMarkStyle.Cutout(feather = 16.dp))`,
  },
  timing: {
    swift: `let tour = CoachMarkTour(id: "lists", steps: steps, timing: CoachMarkTiming(
    autoDismiss: .seconds(8),          // ends the tour after 8 s on one step
    autoDismissIndicator: .ring,       // .bar (default), .ring or .hidden
    minimumDwell: .seconds(2),         // Next counts down "Next in 2" first
    showDelay: .milliseconds(400),     // waits after the control appears
    patience: .seconds(3)              // gives up if no control appears
))`,
    kotlin: `val tour = rememberCoachMarkTour(
    id = "lists",
    steps = steps,
    timing = CoachMarkTiming(
        autoDismiss = 8.seconds,
        autoDismissIndicator = CoachMarkProgressIndicator.Ring,
        minimumDwell = 2.seconds,
        showDelay = 400.milliseconds,
        patience = 3.seconds,
    ),
)`,
  },
  once: {
    swift: `tour.startIfNeeded()        // first visit only
tour.start()                // always, from the first step
tour.start(at: 2)           // from the third step
tour.reset()                // forget it was seen

// Show it to everyone again after the feature changes
CoachMarkTour(id: "lists", version: 2, steps: steps)`,
    kotlin: `tour.startIfNeeded()        // first visit only
tour.start()                // always, from the first step
tour.start(step = 2)        // from the third step
tour.reset()                // forget it was seen

// Show it to everyone again after the feature changes
rememberCoachMarkTour(id = "lists", version = 2, steps = steps)`,
  },
  store: {
    swift: `final class AccountCoachMarkStore: CoachMarkStore {
    let account: Account
    init(account: Account) { self.account = account }

    func hasSeen(_ key: String) -> Bool { account.seenTips.contains(key) }
    func markSeen(_ key: String) { account.seenTips.insert(key) }
    func reset(_ key: String) { account.seenTips.remove(key) }
    func resetAll() { account.seenTips.removeAll() }
}

CoachMarkTour(id: "lists", steps: steps, store: AccountCoachMarkStore(account: account))`,
    kotlin: `class AccountCoachMarkStore(private val account: Account) : CoachMarkStore {
    override fun hasSeen(key: String) = key in account.seenTips
    override fun markSeen(key: String) { account.seenTips += key }
    override fun reset(key: String) { account.seenTips -= key }
}

rememberCoachMarkTour(id = "lists", steps = steps, store = AccountCoachMarkStore(account))`,
  },
  events: {
    swift: `tour.onEvent = { event in
    switch event {
    case let .stepShown(tour, index, target):
        analytics.log("coach_mark_step", ["tour": tour, "index": index, "target": target])
    case let .ended(tour, reason, index, duration):
        analytics.log("coach_mark_end", ["tour": tour, "reason": "\\(reason)",
                                         "index": index, "seconds": duration])
    }
}`,
    kotlin: `tour.onEvent = { event ->
    when (event) {
        is CoachMarkEvent.StepShown -> analytics.log("coach_mark_step", event.index)
        is CoachMarkEvent.Ended -> analytics.log("coach_mark_end", event.reason, event.duration)
    }
}`,
  },
  inline: {
    swift: `VStack {
    CoachMarkInlineTip(id: "lists.new",
                       title: "Your other lists live up here",
                       message: "Tap the stack to switch lists.",
                       actionTitle: "Show me") { tour.start() }
    ListContent()
}

Button("Lists", systemImage: "square.stack") { }
    .coachMarkBeacon(!tipDismissed)`,
    kotlin: `CoachMarkInlineTip(
    id = "lists.new",
    title = "Your other lists live up here",
    message = "Tap the stack to switch lists.",
    actionLabel = "Show me",
    onAction = { tour.start() },
)

IconButton(onClick = {}, modifier = Modifier.coachMarkBeacon(active = true)) {
    Icon(Icons.Filled.List, contentDescription = "Switch lists")
}`,
  },
  theme: {
    swift: `ContentView()
    .coachMarkTheme(CoachMarkTheme(
        dim: .black.opacity(0.6),
        accent: .orange,
        primaryFill: .orange,
        primaryLabel: .white,
        cornerRadius: 20
    ))`,
    kotlin: `CompositionLocalProvider(
    LocalCoachMarkTheme provides CoachMarkTheme(accent = Orange, primaryFill = Orange),
) {
    AppContent()
}

// or for one host
CoachMarkHost(tour, theme = CoachMarkTheme(accent = Orange))`,
  },
  custom: {
    swift: `struct BannerStyle: CoachMarkStyle {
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

ContentView().coachMarkStyle(BannerStyle())`,
    kotlin: `object BannerStyle : CoachMarkStyle {
    @Composable
    override fun Content(scope: CoachMarkStyleScope) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            Row(Modifier.background(MaterialTheme.colorScheme.surface).padding(16.dp)) {
                Text(scope.step.title)
                Button(onClick = scope::next, enabled = scope.canAdvance) {
                    Text(scope.primaryLabel())
                }
            }
        }
    }
}

CoachMarkHost(tour, style = BannerStyle)`,
  },
  testing: {
    swift: `// In the app's startup, for UI tests and screenshot runs
CoachMarkTour.isEnabled = !ProcessInfo.processInfo.arguments.contains("-uiTesting")

// In unit tests: a fresh store every time
CoachMarkTour(id: "lists", steps: steps, store: InMemoryCoachMarkStore())`,
    kotlin: `// In instrumented tests and screenshot runs
CoachMarkTour.isEnabled = false

// In unit tests: a fresh store every time
CoachMarkTour("lists", steps, InMemoryCoachMarkStore())`,
  },
} satisfies Record<string, Sample>;

export type SampleKey = keyof typeof samples;
