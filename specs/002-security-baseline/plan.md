# Implementation Plan: Security Baseline

**Branch**: `002-security-baseline` | **Date**: 2026-10-26 | **Spec**: [spec.md](spec.md)

## Context

No code yet; `001-macro-engine` scaffolds the app with a boot receiver and a foreground service, and `004-trigger-day-time` adds an alarm receiver plus a receiver for `TIME_SET`, `TIMEZONE_CHANGED` and `MY_PACKAGE_REPLACED`. At targetSdk 28, a component with an intent filter is exported unless it says otherwise, and the platform does not force a mutability flag on `PendingIntent`. Cleartext HTTP is already off by default at targetSdk 28. See `spec.md` for motivation and the rules.

## Goals / Non-Goals

**Goals:**
- Rules that fail the build or a test when broken, not only a document.
- Zero exported components if the platform allows it.

**Non-Goals:**
- Threat model for features not planned yet (macro import, HTTP actions, shell, SMS); each brings its own Security note under the new design rule.
- CI release workflow; this change only defines the key handling and the manual checksum step that CI will automate later.
- Code obfuscation or tamper detection: the app is open source.

## Decisions

**Every component declares `android:exported` explicitly, `false` by default.** The system server delivers broadcasts to non-exported receivers because the export check is skipped for the system uid, so boot, package-replaced and time-change receivers should work with `exported="false"`. Task 1.2 verifies that on the Pixel. If a broadcast does not arrive, that one receiver becomes `exported="true"` and checks `intent.action` against its expected list (spec: exported components check what they receive). Alternative: protect exported receivers with a signature permission. Rejected: the system sender holds no such permission, so it would block the real broadcast too.

**One helper creates every `PendingIntent`.** `pendingBroadcast(context, receiverClass, requestCode, extras)` sets an explicit component and `FLAG_IMMUTABLE | FLAG_UPDATE_CURRENT`. A JVM test scans `app/src/main` and fails if `PendingIntent.get` appears outside the helper file. Reason: Android lint's `UnspecifiedImmutableFlag` only reports for targetSdk 31+, so it does nothing here. Alternative: a custom lint rule. Rejected: a module and API surface for what a 20-line test does.

**Manifest test.** A JVM test parses `app/src/main/AndroidManifest.xml` and fails if any `receiver`, `service`, `activity` or `provider` lacks `android:exported`, if an exported component is not on an allowlist in the test (launcher activity only, plus any receiver task 1.2 forces), or if `usesCleartextTraffic="true"` or `allowBackup="true"` appears. Library components merged in later (for example `androidx.profileinstaller`) are covered by the device check in task 3.1 instead, since they ship their own guards.

**Run log stores type ids, not event details.** The run log entry type has fields for macro name, type ids, outcome and reason only; event details are passed to actions in memory and never reach the log writer. A unit test fires an event with details and asserts they are absent from the serialized log. Failure reasons come from code (exception class and a fixed message), not from event text.

**`android:allowBackup="false"`.** At targetSdk 28 this disables cloud backup, device-to-device transfer and `adb backup`. Alternative: backup rules that include macros but exclude the log. Rejected for now: macros could carry personal data once SMS or HTTP actions exist; a future export feature gives users a deliberate way to move macros.

**Permissions requested on enable.** The engine already asks each type for its declared permissions; enabling a macro checks them and starts the request flow for missing ones. No request runs in `Application.onCreate` or onboarding. Verified by a fresh-install check on the Pixel.

**Release signing from environment variables.** `signingConfigs.release` reads `ANDROID_KEYSTORE_PATH`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS` and `ANDROID_KEY_PASSWORD`; if any is missing, `assembleRelease` fails rather than producing an unsigned or debug-signed APK. Keystore files (`*.jks`, `*.keystore`) are in `.gitignore`. `docs/RELEASING.md` covers where the key lives (password manager plus an offline backup), the GitHub Actions secrets names for later CI, and the checksum step (`shasum -a 256 app-release.apk`) attached to the release notes.

**Spec design rule.** The project spec config (`config.yaml`) gets `rules.design` asking for a "Security" section: new entry points, permissions or special access, data stored or logged. It is a rule for the agent writing artifacts, so it costs nothing at runtime.

## Risks / Trade-offs

- **A system broadcast is not delivered to a non-exported receiver on Android 16** → task 1.2 finds out; fallback is exported with action check, recorded in the test allowlist and `docs/RELEASING.md`.
- **No backup means users lose macros on a new phone** → accepted until an export change exists; noted in README.
- **Source-scan test is crude** (misses reflection or a renamed import) → good enough for a small codebase; the device check in task 3.1 is the backstop.
- **Losing the release key** blocks all updates for existing installs → offline backup step in `docs/RELEASING.md`.
