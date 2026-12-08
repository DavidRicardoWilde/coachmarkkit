# Contributing to CoachMarkKit

Thanks for your interest in improving CoachMarkKit. Bug reports, documentation fixes, examples, and focused pull requests are welcome.

## Start a conversation

- Use [GitHub Issues](https://github.com/DavidRicardoWilde/coachmarkkit/issues/new) for reproducible bugs and specific feature requests.
- For a bug, say which platform it is on and include a minimal example, the steps to reproduce it, what happened and what you expected, a screenshot when useful, and your OS, device or simulator, Xcode or Android Studio, and CoachMarkKit versions.

## Before opening a pull request

- Keep changes focused and describe the behavior they change.
- Keep the two platforms in step. A change to tour behavior, a style or the public API should land on iOS and Android together, or the pull request should say why not.
- Follow the existing style and document public APIs (`///` in Swift, KDoc in Kotlin).
- Update the README and the docs site (`docs/src/code.ts` and `docs/src/i18n/content/`) when public API usage changes. Swift snippets are compiled by `Tests/CoachMarkKitTests/DocumentationExamples.swift`.
- Run the tests and include the results:
  - iOS: `xcodebuild test -scheme CoachMarkKit -destination 'platform=iOS Simulator,name=iPhone 17'` and `swiftlint` when available.
  - Android: `cd android && ./gradlew :coachmarkkit:testDebugUnitTest :demo:assembleDebug`.
- For visible changes, include a screenshot or recording from each platform you touched.
