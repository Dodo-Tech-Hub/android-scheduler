# Feature Specification: Security Baseline

**Feature Branch**: `002-security-baseline`
**Created**: 2026-10-26
**Status**: Implemented, verification pending
**Input**: Converted from OpenSpec change `security-baseline`.

## Overview

### Why

An automation app holds strong powers (Wi-Fi now; SMS, Accessibility, notification access and HTTP later), runs all the time, and reacts to outside events. Targeting SDK 28 also turns off protections newer apps get for free: components with an intent filter are exported by default, and `PendingIntent` mutability is not enforced. If the first receivers are built without rules, any other app on the phone can fire macros. Setting the baseline now, before `004-trigger-day-time` adds the first receivers, is cheaper than retrofitting it.

### What Changes

- Only components that the system must reach from outside are exported, and those check what they receive.
- Every `PendingIntent` is immutable unless it must be mutable, and then it is explicit.
- The run log stores names and outcomes, never the text content of events (message bodies, notification text).
- App data (macros, run log) is excluded from Android backup and `adb backup`.
- Network traffic, when added, is HTTPS only.
- Special access and dangerous permissions are requested only when a macro that needs them is enabled.
- Release APKs are signed with a key kept outside the repository, and each release publishes a SHA-256 checksum.
- Lint checks for exported components and `PendingIntent` flags fail the build.
- Every future `plan.md` includes a short Security note (new entry points, permissions, data stored), set as a spec rule.

Depends on `001-macro-engine` group 1 (project scaffold). Apply before `004-trigger-day-time`.

### Capabilities

#### New Capabilities
- `app-security`: app-wide security rules: exposed entry points, `PendingIntent` use, data kept out of logs and backups, network, permission requests, and release signing.

#### Modified Capabilities
- None. Existing changes were not yet merged, so they have no capability specs to modify; `001-macro-engine` and `004-trigger-day-time` must meet `app-security` when applied.

### Impact

- `AndroidManifest.xml`: explicit `android:exported` on every component, `android:allowBackup="false"`.
- `build.gradle.kts`: lint checks raised to errors; release `signingConfig` read from environment variables.
- `.gitignore`: keystore files.
- New `docs/RELEASING.md` (signing key storage, checksum step).
- Project spec config (`config.yaml`): a `rules.design` entry requiring a Security note.
- Out of scope: macro import/export review flow, HTTP actions, CI release workflow (each gets its own change and must meet `app-security`).

## User Scenarios & Testing

### app-security: Only required components are exported

**Acceptance Scenarios**:
1. **Scenario: Other app targets an internal receiver** — **When** another app sends an explicit intent to the app's alarm receiver **Then** the system does not deliver it and no macro runs
2. **Scenario: Exported component list** — **When** the installed app's components are listed with `adb shell dumpsys package` **Then** every exported component is one the system must reach and is listed in `docs/RELEASING.md` with its reason

### app-security: Exported components check what they receive

**Acceptance Scenarios**:
1. **Scenario: Spoofed intent to the boot receiver** — **When** another app sends an explicit intent with a made-up action to the boot receiver **Then** the receiver ignores it and the service state does not change

### app-security: Pending intents cannot be altered

**Acceptance Scenarios**:
1. **Scenario: Build check** — **When** code creates a pending intent without an explicit mutability flag or without an explicit target **Then** `./gradlew test` fails naming the file

### app-security: No event content in the run log

**Acceptance Scenarios**:
1. **Scenario: Run with event details** — **When** a macro runs from an event carrying a sender name and message text **Then** the run log entry contains neither the sender name nor the message text

### app-security: App data excluded from backup

**Acceptance Scenarios**:
1. **Scenario: adb backup** — **When** `adb backup` is run for the app **Then** the backup contains no macros and no run log

### app-security: Network traffic is encrypted

**Acceptance Scenarios**:
1. **Scenario: Cleartext refused** — **When** any part of the app attempts an `http://` request **Then** the request fails and nothing is sent in cleartext

### app-security: Access requested only when needed

**Acceptance Scenarios**:
1. **Scenario: Fresh install** — **When** the app is installed and opened for the first time with no macros enabled **Then** no permission or special access prompt appears

### app-security: Signed releases with published checksum

**Acceptance Scenarios**:
1. **Scenario: Key not in repository** — **When** the repository history is searched for keystore files or signing passwords **Then** none are found
2. **Scenario: User checks a download** — **When** a user computes the SHA-256 of a downloaded release APK **Then** it matches the checksum published with that release

## Requirements

### Functional Requirements

- **FR-001** (app-security, ADDED): **Only required components are exported**. An app component SHALL be reachable by other apps only when the system must deliver to it from outside the app, such as the boot broadcast. All other components SHALL be reachable only from within the app.
- **FR-002** (app-security, ADDED): **Exported components check what they receive**. An exported component SHALL act only on the intent actions it is meant to handle and SHALL ignore any other intent without side effects.
- **FR-003** (app-security, ADDED): **Pending intents cannot be altered**. Every pending intent the app creates SHALL be immutable unless the receiving system feature requires a mutable one, and every pending intent SHALL name its target component explicitly.
- **FR-004** (app-security, ADDED): **No event content in the run log**. The run log SHALL record the macro name, the trigger, constraint and action type names, the outcome and a failure reason, and SHALL NOT record text content carried by events, such as message bodies, notification text or sender details.
- **FR-005** (app-security, ADDED): **App data excluded from backup**. Macros, the run log and all other app-private data SHALL be excluded from Android cloud backup, device-to-device transfer and `adb backup`.
- **FR-006** (app-security, ADDED): **Network traffic is encrypted**. Any network request the app makes SHALL use HTTPS. Cleartext HTTP SHALL be refused by the app.
- **FR-007** (app-security, ADDED): **Access requested only when needed**. The app SHALL request a dangerous permission or special access only when the user enables a macro that needs it, and SHALL NOT request it at install, first launch or onboarding.
- **FR-008** (app-security, ADDED): **Signed releases with published checksum**. Each release APK SHALL be signed with the project's release key, which SHALL NOT be stored in the repository, and each release SHALL publish the APK's SHA-256 checksum next to it.

### Capabilities affected
- `app-security`

## Success Criteria

N/A
