# CoachMarkKit API reference (0.1.0)

Swift first, Kotlin second. Names, defaults and behaviour match on both platforms.

## Steps

| Property | Default | Meaning |
| --- | --- | --- |
| `target` | — | The id given to `coachMarkTarget` on the control. |
| `title` | — | The headline. |
| `message` | — | One or two sentences on what the control does. |
| `eyebrow` | `nil` | A short label over the title, such as "New". |
| `shape` | circle | `.circle`, `.capsule`, `.roundedRect(cornerRadius:)` / `CoachMarkSpotShape.Circle`, `.Capsule`, `RoundedRect(14.dp)` |
| `accent` | the theme's | Colours the eyebrow, step dots and progress for this step. |
| `action` | `nil` | A button of the step's own. Tapping it ends the tour (reason `action`), then runs it. |
| `minimumDwell` | the tour's | This step's minimum time before Next. |

```swift
CoachMarkStep(target: "backup",
              eyebrow: "Keep it safe",
              title: "Back up your plans",
              message: "Copies go to iCloud every night.",
              shape: .roundedRect(cornerRadius: 14),
              action: CoachMarkAction("Turn on backup") { settings.backup = true })
```

```kotlin
CoachMarkStep(
    target = "backup",
    eyebrow = "Keep it safe",
    title = "Back up your plans",
    message = "Copies go to iCloud every night.",
    shape = CoachMarkSpotShape.RoundedRect(14.dp),
    action = CoachMarkAction("Turn on backup") { settings.backup = true },
)
```

Swift also has an initializer taking `Text` for `eyebrow`, `title` and `message`.
Steps whose control is not on screen are passed over; Back returns only to steps shown.

## Tour

```swift
CoachMarkTour(id: String, version: Int = 1, steps: [CoachMarkStep],
              timing: CoachMarkTiming = .default,
              store: CoachMarkStore = UserDefaultsCoachMarkStore.standard)
```

```kotlin
rememberCoachMarkTour(id: String, steps: List<CoachMarkStep>, version: Int = 1,
                      timing: CoachMarkTiming = CoachMarkTiming(), store: CoachMarkStore? = null)
// Outside composition: CoachMarkTour(id, steps, store, version = 1, timing = CoachMarkTiming())
```

| Member | Meaning |
| --- | --- |
| `startIfNeeded()` | Starts unless seen; returns whether it started (discardable in Swift). |
| `start(at:)` / `start(step)` | Starts regardless, from a step (default 0). |
| `reset()` | Forgets that it was seen. |
| `cancel()` | Ends with `unavailable`, not recorded as seen. |
| `next()`, `back()`, `skip()` | Drive it from code. |
| `isPresented`, `phase`, `index`, `hasBeenSeen` | State, observable on both platforms. |
| `onEvent` | Analytics callback, see Events. |
| `CoachMarkTour.isEnabled` | Static switch; `false` stops every tour and inline tip. |

Seen state is keyed by `id` and `version`. iOS: `UserDefaults.standard`, prefix
`coachMarkKit.seen.`. Android: `SharedPreferences` file `coachMarkKit`. Seen when it ends
as finished, skipped, timed out or by its action; not when cancelled or unavailable.
Custom storage: conform to `CoachMarkStore` (`hasSeen`, `markSeen`, `reset`).
`InMemoryCoachMarkStore` keeps nothing between launches.

## Timing

```swift
CoachMarkTiming(
    autoDismiss: .seconds(8),          // ends with .timedOut after 8 s on one step
    autoDismissIndicator: .ring,       // .bar (default), .ring or .hidden
    minimumDwell: .seconds(2),         // Next counts down "Next in 2" first
    showDelay: .milliseconds(400),     // waits after the control appears
    patience: .seconds(3)              // gives up if no control appears
)
```

```kotlin
CoachMarkTiming(
    autoDismiss = 8.seconds,
    autoDismissIndicator = CoachMarkProgressIndicator.Ring,
    minimumDwell = 2.seconds,
    showDelay = 400.milliseconds,
    patience = 3.seconds,
)
```

Defaults: no auto-dismiss, bar indicator, zero dwell, zero delay, 3 s patience. Clocks pause
in the background and while a finger is down; with VoiceOver or TalkBack on, auto-dismiss
is off.

## Events

```swift
tour.onEvent = { event in
    switch event {
    case let .stepShown(tour, index, target): analytics.log("coach_mark_step", tour, index, target)
    case let .ended(tour, reason, index, duration): analytics.log("coach_mark_end", tour, "\(reason)", index, duration)
    }
}
```

```kotlin
tour.onEvent = { event ->
    when (event) {
        is CoachMarkEvent.StepShown -> analytics.log("coach_mark_step", event.tour, event.index, event.target)
        is CoachMarkEvent.Ended -> analytics.log("coach_mark_end", event.tour, event.reason, event.duration)
    }
}
```

End reasons (`CoachMarkEnd`): `finished`, `skipped` (Skip, tap on the dim, back/escape
gesture), `action`, `timedOut`, `unavailable` (not recorded as seen). Kotlin spells them
`Finished`, `Skipped`, `Action`, `TimedOut`, `Unavailable`. `duration` is seconds from the
first step shown.

## Inline tips

An inline tip sits in your layout, blocks nothing, and remembers being dismissed.

```swift
CoachMarkInlineTip(id: "lists.new",
                   title: "Your other lists live up here",
                   message: "Tap the stack to switch lists.",
                   actionTitle: "Show me") { tour.start() }

Button("Lists", systemImage: "square.stack") { }
    .coachMarkBeacon(!tipDismissed)          // pulsing dot; alignment: .topTrailing
```

```kotlin
CoachMarkInlineTip(
    id = "lists.new",
    title = "Your other lists live up here",
    message = "Tap the stack to switch lists.",
    actionLabel = "Show me",
    onAction = { tour.start() },
)
IconButton(onClick = {}, modifier = Modifier.coachMarkBeacon(active = true)) { … }
```

Both take `version`, `eyebrow` and `store` too.

## Theming

```swift
.coachMarkTheme(CoachMarkTheme(dim: .black.opacity(0.6), accent: .orange,
                               primaryFill: .orange, primaryLabel: .white, cornerRadius: 20))
```

```kotlin
CoachMarkHost(tour, theme = CoachMarkTheme(accent = Orange, primaryFill = Orange))
// or CompositionLocalProvider(LocalCoachMarkTheme provides CoachMarkTheme(…)) { … }
```

Tokens: `dim`, `deepDim`, `ring`, `ringWidth`, `surface`, `accent`, `primaryFill`,
`primaryLabel`, `cornerRadius`. On Android a token left `Color.Unspecified` comes from the
Material theme.

## Custom styles

```swift
struct BannerStyle: CoachMarkStyle {
    func makeBody(configuration: Configuration) -> some View {
        HStack {
            configuration.step.title
            Spacer()
            Button(action: configuration.next) { configuration.closingTitle }
                .disabled(!configuration.canAdvance)
        }
        .padding()
        .background(.thinMaterial)
        .frame(maxHeight: .infinity, alignment: .bottom)
    }
}
// .coachMarkStyle(BannerStyle())
```

```kotlin
object BannerStyle : CoachMarkStyle {
    @Composable
    override fun Content(scope: CoachMarkStyleScope) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            Row(Modifier.background(MaterialTheme.colorScheme.surface).padding(16.dp)) {
                Text(scope.step.title)
                Button(onClick = scope::next, enabled = scope.canAdvance) { Text(scope.primaryLabel()) }
            }
        }
    }
}
// CoachMarkHost(tour, style = BannerStyle)
```

The configuration/scope carries `step`, `index`, `count`, `isTour`, `isLastStep`,
`canGoBack`, `target` (the control's frame), `container`, `safeArea`, `accent`,
`canAdvance`, `dwellProgress`, `dwellRemaining`, `autoDismissProgress`,
`autoDismissIndicator`, `showsSkip`, and `next()`, `back()`, `skip()`, `runAction()`,
`tapOutside()`. A style blocks every touch unless `blocksInteraction` returns `false` and
it reports where it draws with `setInteractiveFrame(_:)` (iOS) /
`setInteractiveBounds(_:)` (Android). `CoachMarkLayout` places a card beside a target
inside the safe area and can be reused.

## Testing

```swift
CoachMarkTour.isEnabled = !ProcessInfo.processInfo.arguments.contains("-uiTesting")
CoachMarkTour(id: "lists", steps: steps, store: InMemoryCoachMarkStore())
```

```kotlin
CoachMarkTour.isEnabled = false
CoachMarkTour("lists", steps, InMemoryCoachMarkStore())
```
