# Scheduler Constitution

Open-source MacroDroid-like Android automation app (triggers -> actions -> constraints). Kotlin + Jetpack Compose, single app module. Sideloaded via GitHub Releases, not Google Play.

## Core Principles

### I. Legacy targetSdk is deliberate
targetSdk is 28 to keep legacy APIs (e.g. `WifiManager.setWifiEnabled`). Do not raise it.

### II. Platform needs are stated per item
Every trigger, action and constraint spec MUST state: required permission, needs Accessibility, needs ADB/Shizuku, needs old targetSdk.

### III. Reliability onboarding
Android 13+ restricted settings, battery optimization, and a foreground service shape reliability. Specs MUST cover onboarding for these where relevant.

### IV. Security section in every plan
Every `plan.md` MUST include a Security section: new entry points (exported components, intent filters), permissions or special access, and data stored or logged.

### V. Verified on the device
Primary test device: Pixel 8 Pro (SDK 36). A feature is done only after a manual check on that device, recorded in its `tasks.md`.

## Specs layout

- `specs/NNN-name/`: one folder per feature (`spec.md`, `plan.md`, `tasks.md`).

## Governance

`AGENTS.md` holds git, commit and workflow rules and overrides tool defaults. UI work follows `docs/ui-guide.md`.

**Version**: 1.0.0 | **Ratified**: 2026-11-13 | **Last Amended**: 2026-11-13
