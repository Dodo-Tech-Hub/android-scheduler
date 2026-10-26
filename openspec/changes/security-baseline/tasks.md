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
