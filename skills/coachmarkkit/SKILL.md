---
name: coachmarkkit
description: Adds coach marks, feature tours, onboarding spotlights and inline tips to SwiftUI (iOS 17+) and Jetpack Compose (Android API 24+) apps with CoachMarkKit. Use when the user wants to point at a control and explain it, build a first-run or "what's new" tour, show a tip once, or mentions CoachMarkKit, coachMarkTarget, coachMarkTour or CoachMarkHost.
license: MIT
metadata:
  library-version: "0.1.0"
  repository: https://github.com/DavidRicardoWilde/coachmarkkit
---

# CoachMarkKit

CoachMarkKit points at a control, says what it does, and remembers that the user saw it.
One API on SwiftUI and Jetpack Compose: a `CoachMarkTour` holds the steps and state,
controls are tagged with `coachMarkTarget(id)`, and a style draws each step.

## Workflow

1. **Find the platform.** An Xcode project or `Package.swift` means SwiftUI; a Gradle
   build with Compose means Android. Do both if the app has both.
2. **Install** (skip if `CoachMarkKit` / `dev.coachmarkkit` is already imported):
   - Swift Package Manager: `https://github.com/DavidRicardoWilde/coachmarkkit.git`,
     `.upToNextMinor(from: "0.1.0")`, product `CoachMarkKit`, package `coachmarkkit`.
     For an Xcode project with no `Package.swift`, tell the user to add it under
     **File › Add Package Dependencies…** unless you can edit the project safely.
   - Gradle: add `maven("https://jitpack.io")` to `dependencyResolutionManagement.repositories`
     in `settings.gradle.kts`, then
     `implementation("com.github.DavidRicardoWilde:coachmarkkit:0.1.0")`.
3. **Tag each control** the tour talks about with a unique, stable id.
4. **Describe the steps** and create the tour once per screen.
5. **Attach the tour** to the screen and start it with `startIfNeeded()`.
6. **Build**, then tell the user how to see the tour again (`tour.reset()`, or delete
   the app), because it shows only once.

## SwiftUI

```swift
import SwiftUI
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
        .coachMarkStyle(.spotlightCard)   // optional; the default
        .onAppear { tour.startIfNeeded() }
    }
}
```

## Jetpack Compose

```kotlin
import dev.coachmarkkit.*

@Composable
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
        CoachMarkHost(tour)   // last, so it sits above the content
    }
}
```

## Rules that prevent the common mistakes

- **Ids must match exactly.** `CoachMarkStep(target:)` uses the same string as
  `coachMarkTarget(_:)`. A step whose control is not on screen is skipped; if no control
  appears within `patience` (3 s), the tour ends as `.unavailable` and shows again next time.
- **Create the tour once.** SwiftUI: `@State private var tour = CoachMarkTour(…)`
  (it is `@Observable`; never a computed property or `let` in `body`). Compose:
  `rememberCoachMarkTour(…)`, never `CoachMarkTour(…)` inside a composable.
- **Use `startIfNeeded()` for first-run tours**, `start()` only for an explicit
  "Show me around" button. Swift: `start(at: 2)`; Kotlin: `start(2)`.
- **SwiftUI modifier order:** put `.coachMarkStyle(_:)` and `.coachMarkTheme(_:)` on or
  outside the view that has `.coachMarkTour(_:)` (after it in the chain); they are read
  from that view's environment. The tour draws in its own window, so it may be attached to
  the `NavigationStack` and still cover sheets, toolbars and the status bar.
- **SwiftUI toolbars:** put `coachMarkTarget` on the `Button` or `Menu` itself, never
  inside its label, and use an icon-only control there. A toolbar `Menu` with a `Label`
  becomes a UIKit bar button and is never found; giving the control
  `.accessibilityIdentifier(sameId)` is the fallback.
- **Compose:** `CoachMarkHost(tour)` must be in the composition while the tour runs; put it
  last in the screen's root `Box`. Targets inside dialogs and bottom sheets work. A screen
  that leaves composition cancels its tour without marking it seen.
- **Version bumps re-show a tour:** `CoachMarkTour(id:version:)` /
  `rememberCoachMarkTour(id, steps, version = 2)`. Don't rename the id for that.
- **Step text:** Swift takes `LocalizedStringKey` (looked up in the app's strings) or
  `Text`; Kotlin takes `String`, so pass `stringResource(…)`. Built-in labels (Next,
  Skip tour, Got it…) are already localized in en, zh-Hans, zh-Hant, ja, ko, es.
- **UI tests and screenshots:** set `CoachMarkTour.isEnabled = false` at launch.
  In unit tests pass `store: InMemoryCoachMarkStore()`.
- **Platforms:** iOS 17+ only on Apple (no macOS); Android API 24+, Kotlin 2.0, Compose
  BOM 2024.12 or later. Don't add other dependencies.

## Choosing a style

| Need | Swift | Kotlin |
| --- | --- | --- |
| First-run tour of a screen (default) | `.coachMarkStyle(.spotlightCard)` | `CoachMarkHost(tour)` |
| Light hint that blocks nothing | `.popover` | `style = CoachMarkStyle.Popover` |
| Long text, or a control near an edge | `.sheet` | `style = CoachMarkStyle.Sheet` |
| A region, card or row | `.cutout` / `CutoutCoachMarkStyle(feather: 16)` | `style = CoachMarkStyle.Cutout(16.dp)` |
| Something new on a familiar screen | `CoachMarkInlineTip` + `coachMarkBeacon` | `CoachMarkInlineTip` + `Modifier.coachMarkBeacon(active)` |

A tour with one step is a single coach mark (Got it, no step dots or Skip).

## More

Read [references/api.md](references/api.md) for step options and action buttons, timing
(auto-dismiss, minimum dwell, show delay, patience), the seen-state store, analytics
events, inline tips, theming, custom styles and testing, on both platforms.
Full guide: https://github.com/DavidRicardoWilde/coachmarkkit#readme ·
docs: https://davidricardowilde.github.io/coachmarkkit/
