# Tasks: Macro Engine

**Input**: [spec.md](spec.md), [plan.md](plan.md)

## 1. Project scaffold

- [x] 1.1 Create the Gradle KTS Android project (Kotlin, Compose, application id `io.github.dodotechhub.androidscheduler`, minSdk 26, targetSdk 28, compileSdk latest, kotlinx.serialization plugin) and verify `./gradlew assembleDebug` succeeds
- [x] 1.2 Add Android `.gitignore` entries (build outputs, `local.properties`, `.gradle`) and verify `git status` shows no build artifacts after a build
- [x] 1.3 Install the debug APK on the Pixel with `adb install -r` and verify the empty app launches
- [x] 1.4 Add `README.md` (what the app is, build command, sideload install, restricted-settings note) and update the Commands section of `AGENTS.md`, then verify the documented commands run as written

## 2. Macro model and runner (JVM tests)

- [x] 2.1 Define the macro data class and the `Trigger`, `Action`, `Constraint` interfaces with permission declaration, and verify a unit test builds a macro and rejects one with no trigger
- [x] 2.2 Implement the type registry (register by id, unknown id yields a disabled macro with error) and verify unit tests for register, lookup and unknown id
- [x] 2.3 Implement the runner: constraints AND, actions sequential, failure isolation, event details passed to actions; verify unit tests for each scenario in `macro-model` (constraint false, middle action throws, missing permission, either trigger fires, disabled macro)
- [x] 2.4 Implement arm/disarm of triggers for enabled macros and verify a unit test with a fake trigger shows disarm on disable and no further runs

## 3. Persistence

- [x] 3.1 Implement JSON storage with format version, per-macro parsing and atomic write (temp file then rename); verify unit tests for round trip, one corrupt macro among three, and newer-version data left untouched
- [x] 3.2 Wire storage to the engine so create, edit, delete and enable/disable save before returning, and verify a test that reloads from the file and sees the change
- [x] 3.3 Verify on the Pixel: create macros in the debug screen, force-stop the app, reopen, and confirm macros and enabled state persist

## 4. Background execution

- [x] 4.1 Implement the foreground service that starts on first enabled macro and stops on last, with a notification showing the enabled count and opening the app; verify on the Pixel by toggling a macro and watching the notification
- [x] 4.2 Add the boot receiver and `RECEIVE_BOOT_COMPLETED`, and verify on the Pixel: reboot with one macro enabled and confirm the service is running without opening the app (record the Android 16 result in `plan.md` Risks)
- [x] 4.3 Implement the run log (500-entry cap, persisted), with unit tests for cap eviction and entries for ran, skipped and failed
- [x] 4.4 Build the minimal screen: macro list with toggles, run log view, battery optimization notice with link to the system setting; verify on the Pixel that each element appears and the link opens the right screen
- [x] 4.5 Verify on the Pixel that a test macro (a debug fake trigger firing on a timer) still runs after swiping the app from recents

## 5. Integration check

- [x] 5.1 Run `./gradlew test assembleDebug` clean and confirm all unit tests pass and the APK builds
- [x] 5.2 Walk every scenario in the three specs once on the Pixel (or confirm the covering unit test) and record any gap
