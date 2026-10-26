# Proposal

## Why

An automation app holds strong powers (Wi-Fi now; SMS, Accessibility, notification access and HTTP later), runs all the time, and reacts to outside events. Targeting SDK 28 also turns off protections newer apps get for free: components with an intent filter are exported by default, and `PendingIntent` mutability is not enforced. If the first receivers are built without rules, any other app on the phone can fire macros. Setting the baseline now, before `trigger-day-time` adds the first receivers, is cheaper than retrofitting it.

## What Changes

- Only components that the system must reach from outside are exported, and those check what they receive.
- Every `PendingIntent` is immutable unless it must be mutable, and then it is explicit.
- The run log stores names and outcomes, never the text content of events (message bodies, notification text).
- App data (macros, run log) is excluded from Android backup and `adb backup`.
- Network traffic, when added, is HTTPS only.
- Special access and dangerous permissions are requested only when a macro that needs them is enabled.
- Release APKs are signed with a key kept outside the repository, and each release publishes a SHA-256 checksum.
- Lint checks for exported components and `PendingIntent` flags fail the build.
- Every future `design.md` includes a short Security note (new entry points, permissions, data stored), set as an OpenSpec rule.

Depends on `macro-engine` group 1 (project scaffold). Apply before `trigger-day-time`.

## Capabilities

### New Capabilities
- `app-security`: app-wide security rules: exposed entry points, `PendingIntent` use, data kept out of logs and backups, network, permission requests, and release signing.

### Modified Capabilities
- None. Existing changes are not yet archived, so they have no main specs to modify; `macro-engine` and `trigger-day-time` must meet `app-security` when applied.

## Impact

- `AndroidManifest.xml`: explicit `android:exported` on every component, `android:allowBackup="false"`.
- `build.gradle.kts`: lint checks raised to errors; release `signingConfig` read from environment variables.
- `.gitignore`: keystore files.
- New `docs/RELEASING.md` (signing key storage, checksum step).
- `openspec/config.yaml`: a `rules.design` entry requiring a Security note.
- Out of scope: macro import/export review flow, HTTP actions, CI release workflow (each gets its own change and must meet `app-security`).
