# Tasks: Rename App Scheduler

**Input**: [spec.md](spec.md), [plan.md](plan.md)

## 1. Rename

- [x] 1.1 Set `app_name` to "Scheduler" in `strings.xml` and make `EngineService` use `getString(R.string.app_name)` for the notification title. Verify `./gradlew testDebugUnitTest assembleDebug` passes.
- [x] 1.2 Update the `README.md` title and logo alt text and the `AGENTS.md` "Name:" line to "Scheduler"; leave the application id, package and `rootProject.name` alone. Verify `git diff` touches only those lines.

## 2. Verification

- [x] 2.1 Verify `grep -rni "android scheduler" . --exclude-dir=.git --exclude-dir=build --exclude-dir=archive` finds nothing, no `res/values-*` overrides `app_name`, and the built APK label reads "Scheduler" (`aapt2 dump badging`).
- [x] 2.2 On the Pixel, install over the existing build: it updates in place with macros intact, the launcher and App info show "Scheduler", and the engine notification title reads "Scheduler". Note results in this file.
  - Result (Pixel 8 Pro, 2026-11-07): updated in place with macros intact, launcher label "Scheduler", engine notification title "Scheduler".

## Workflow follow-up

- Verify with `/speckit-analyze`.
