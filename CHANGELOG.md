# Changelog

This changelog follows the version tags in Git. See [all tags](https://github.com/DavidRicardoWilde/coachmarkkit/tags) and [GitHub releases](https://github.com/DavidRicardoWilde/coachmarkkit/releases) for the canonical release history.

## Unreleased (0.2.0)

- Onboarding components beyond coach marks, on both platforms: `SetupChecklist` with `SetupChecklistCard` and `SetupChecklistList`; `FirstUseGuide` with `FirstUseGuideView`; `Nudge` with `NudgeCard` and a `NudgeStore`; `MilestoneView` (`Milestone` on Android); `OnboardingChoiceList`; `OnboardingPage`; `SkipConfirmationView` (`SkipConfirmation` on Android); `TeachingEmptyState`; and `GuidancePacer` with `startIfNeeded(pacer:)` to keep guidance to one thing at a time.
- New labels for these components in all six languages.
- Both demo apps have an Onboarding patterns screen.

- An Agent Skill in `skills/coachmarkkit/` for Claude Code, Codex, Cursor, GitHub Copilot, Gemini CLI and other agents, installable with `npx skills add DavidRicardoWilde/coachmarkkit` or as a Claude Code plugin.
- `llms.txt` and `llms-full.txt` on the docs site, and an AI agents page in every language.

## [0.1.0](https://github.com/DavidRicardoWilde/coachmarkkit/tree/0.1.0)

- First version of CoachMarkKit for SwiftUI (iOS 17+) and Jetpack Compose (API 24+).
- Four overlay styles: spotlight card, popover, sheet and cutout, plus an inline tip with a beacon.
- Timing options: auto-dismiss with a bar or ring, a minimum time before Next, a delay before showing, and how long to wait for a step's control.
- Show-once tours keyed by id and version, with `UserDefaults`, `SharedPreferences` or your own store.
- Step actions, analytics events, theming, and labels in six languages.
