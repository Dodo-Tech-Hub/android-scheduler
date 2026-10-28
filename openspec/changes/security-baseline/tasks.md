# Tasks

Requires `macro-engine` group 1 (project scaffold). Apply before `trigger-day-time`.

## 1. Entry points

- [ ] 1.1 Set `android:exported` explicitly on every manifest component (`false` except the launcher activity) and add the manifest JVM test (explicit exported, allowlist, no cleartext, no backup); verify the test fails on a component without the attribute and passes after
- [ ] 1.2 On the Pixel, with the boot receiver `exported="false"`, reboot and verify the service starts; record the result in `design.md` Risks. If it does not start, set it to exported, add an action check, add it to the allowlist, and verify a unit test that an unexpected action is ignored
- [ ] 1.3 Verify from a shell that another app cannot reach internal receivers: `adb shell am broadcast -n io.github.dodotechhub.androidscheduler/<receiver>` is refused for each non-exported receiver

## 2. Pending intents and data

- [ ] 2.1 Add the `pendingBroadcast` helper (explicit component, `FLAG_IMMUTABLE`) and the source-scan test that fails on `PendingIntent.get` outside it; verify the test fails on a planted call and passes after removing it
- [ ] 2.2 Restrict the run log entry to macro name, type ids, outcome and reason, and verify a unit test that an event with a sender and message text leaves neither in the serialized log
- [ ] 2.3 Set `android:allowBackup="false"` and verify on the Pixel that `adb backup` of the app contains no `macros.json` or run log
- [ ] 2.4 Move permission checks to macro enable and verify on the Pixel that a fresh install (`adb uninstall` then `adb install`) shows no prompt at first launch

## 3. Release signing and process

- [ ] 3.1 Add the release `signingConfig` from the four environment variables (fail when missing) and keystore patterns to `.gitignore`; verify `assembleRelease` fails without the variables and succeeds with a local test key, and `git log --all -- '*.jks' '*.keystore'` is empty
- [ ] 3.2 Write `docs/RELEASING.md` (key storage and backup, secrets names, checksum step, exported-component list with reasons) and verify the checksum command output matches a fresh `shasum -a 256` of the built APK
- [ ] 3.3 Add `rules.design` to `openspec/config.yaml` requiring a Security section, and verify `openspec instructions design --change <any change> --json` shows the rule

## 4. Integration check

- [ ] 4.1 Run `./gradlew test assembleDebug`, then `adb shell dumpsys package io.github.dodotechhub.androidscheduler` on the Pixel; confirm all tests pass, every exported component (including merged library ones) is listed in `docs/RELEASING.md`, and each `app-security` scenario is covered by a test or device check

## Apply status (unverified, written without a build)

Code written, not built or tested (Maven Central returned HTTP 429 in the cloud session). Boxes stay unticked until `./gradlew test` passes locally:
- 1.1 `SecurityRulesTest`, manifest `exported` attributes, `BootReceiver` set to `exported="false"`
- 2.1 `PendingIntents.kt` helper and scan test; `EngineService` uses it
- 2.2 `Runner` logs exception class only; `RunLogContentTest`; `RunnerTest` line 52 updated
- 2.3 `allowBackup="false"` (still needs the `adb backup` check)
- 3.1 signing config from env vars in `app/build.gradle.kts`, keystore patterns in `.gitignore` (still needs the `assembleRelease` checks)
- 3.2 `docs/RELEASING.md` (checksum command still to verify)
- 3.3 `rules.design` in `openspec/config.yaml` (still to verify with the CLI)

Not done:
- 1.2, 1.3, 4.1: need the Pixel (boot receiver non-exported check, `am broadcast` refusal, `dumpsys package`)
- 2.4: permission check on macro enable needs a request flow in the UI; nothing requests permissions at launch today and no macro type declares one yet
