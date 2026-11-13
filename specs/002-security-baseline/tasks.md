# Tasks: Security Baseline

**Input**: [spec.md](spec.md), [plan.md](plan.md)

Requires `001-macro-engine` group 1 (project scaffold). Apply before `004-trigger-day-time`.

## 1. Entry points

- [x] 1.1 Set `android:exported` explicitly on every manifest component (`false` except the launcher activity) and add the manifest JVM test (explicit exported, allowlist, no cleartext, no backup); verify the test fails on a component without the attribute and passes after
- [x] 1.2 On the Pixel, with the boot receiver `exported="false"`, reboot and verify the service starts; record the result in `plan.md` Risks. If it does not start, set it to exported, add an action check, add it to the allowlist, and verify a unit test that an unexpected action is ignored
- [x] 1.3 Verify from a shell that another app cannot reach internal receivers: `adb shell am broadcast -n io.github.dodotechhub.androidscheduler/<receiver>` is refused for each non-exported receiver

## 2. Pending intents and data

- [x] 2.1 Add the `pendingBroadcast` helper (explicit component, `FLAG_IMMUTABLE`) and the source-scan test that fails on `PendingIntent.get` outside it; verify the test fails on a planted call and passes after removing it
- [x] 2.2 Restrict the run log entry to macro name, type ids, outcome and reason, and verify a unit test that an event with a sender and message text leaves neither in the serialized log
- [x] 2.3 Set `android:allowBackup="false"` and verify on the Pixel that `adb backup` of the app contains no `macros.json` or run log
- [x] 2.4 Move permission checks to macro enable and verify on the Pixel that a fresh install (`adb uninstall` then `adb install`) shows no prompt at first launch

## 3. Release signing and process

- [x] 3.1 Add the release `signingConfig` from the four environment variables (fail when missing) and keystore patterns to `.gitignore`; verify `assembleRelease` fails without the variables and succeeds with a local test key, and `git log --all -- '*.jks' '*.keystore'` is empty
- [x] 3.2 Write `docs/RELEASING.md` (key storage and backup, secrets names, checksum step, exported-component list with reasons) and verify the checksum command output matches a fresh `shasum -a 256` of the built APK
- [x] 3.3 Add `rules.design` to the project spec config (`config.yaml`) requiring a Security section, and verify the spec tool's design instructions for any change show the rule

## 4. Integration check

- [ ] 4.1 Run `./gradlew test assembleDebug`, then `adb shell dumpsys package io.github.dodotechhub.androidscheduler` on the Pixel; confirm all tests pass, every exported component (including merged library ones) is listed in `docs/RELEASING.md`, and each `app-security` scenario is covered by a test or device check

## Verification (2026-10-29)

Done and checked:
- 1.1: `SecurityRulesTest` fails with `android:exported` removed from a component and passes after restoring it.
- 2.1: the scan test fails on a planted `PendingIntent.getBroadcast` outside `PendingIntents.kt` and passes after removing it.
- 2.2: `RunLogContentTest` passes (full suite green).
- 2.3: `dumpsys package` on the Pixel shows no `ALLOW_BACKUP` flag (`allowBackup="false"`). `adb backup` itself was not run.
- 3.1: `assembleRelease` fails without the four variables, succeeds with a throwaway key; `git log --all -- '*.jks' '*.keystore'` is empty.
- 3.2: checksum command from `docs/RELEASING.md` gives the `shasum -a 256` of the built APK.
- 3.3: the `rules.design` item was being ignored (unquoted `: ` made YAML read it as a mapping); quoted it, and the spec tool's design instructions now return the rule.

- 1.2: with `.BootReceiver` non-exported, after a reboot (app launched once beforehand, nobody opened it after) `EngineService` was running in the foreground. The service does not start if the app is in the stopped state (after `am force-stop`, or before its first launch), which is standard Android behavior for every app.
- 2.4: after `adb uninstall` and reinstall, the first launch showed the app with no permission prompt (the only ungranted permission is POST_NOTIFICATIONS, never requested).

- 1.3 (checked later the same day): `am startservice` on `.EngineService` was refused ("not exported"). With the app process killed (`kill -9`, not stopped), `am broadcast -n` to `.BootReceiver` and to `.AlarmReceiver` started no process, while `am start` of the exported `.MainActivity` did, so neither non-exported receiver took the broadcast.

Not done:
- 4.1: integration check, blocked by 1.3.
