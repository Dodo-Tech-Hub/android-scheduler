# AGENTS.md

This file provides guidance to AI coding agents (Claude Code, claude.ai/code, and others) when working with code in this repository.

## Status

Greenfield. Git and OpenSpec are initialized (`openspec/config.yaml` holds project context); no source or build files exist yet. This file is derived from a handoff plan (`~/Downloads/handoff-plan.md`), not from code. Update this file once the scaffold lands, especially the Commands section.

## Project

Open-source Android automation app, MacroDroid-like (triggers -> actions -> constraints). Name: Android Scheduler. Package ID: `io.github.dodotechhub.android-scheduler`. Repo: GitHub org `Dodo-Tech-Hub`. Distributed via GitHub Releases (sideloaded APK), not Google Play.

## Planned stack

- Kotlin, Jetpack Compose, Gradle KTS
- compileSdk latest, targetSdk 28 (deliberate: keeps legacy APIs such as `WifiManager.setWifiEnabled`, avoiding a separate helper app), minSdk 26 (plan value; confirm against the primary device)
- Single app module. Split out a helper module only if Android forces it.
- Primary test device: Google Pixel 8 Pro (connected over wireless `adb`, reports SDK 36)
- Spec-driven workflow with OpenSpec (`@fission-ai/openspec`)

## Workflow (OpenSpec)

- `openspec/specs/`: current truth of app behavior.
- `openspec/changes/<name>/`: one folder per change (`proposal.md`, spec deltas, `design.md`, `tasks.md`).
- Per change: `/opsx:propose <name>` -> `/opsx:apply` -> build and test on the Pixel -> `/opsx:verify` -> `/opsx:archive`. `/opsx:explore` is for thinking only.
- Order: `macro-engine` change first (macro model, trigger/action/constraint interfaces, persistence, foreground service), then one change per picked feature.
- `research/macrodroid-features.md` is the feature inventory from public docs. Tag each entry with: required permission, needs accessibility, needs ADB/Shizuku, needs old targetSdk. Do not copy MacroDroid code or assets; reverse engineering only for narrow "how does it do X" questions.

## Commands

None yet. Expected once scaffolded (verify against the real Gradle wrapper):

```bash
./gradlew assembleDebug
./gradlew test
./gradlew installDebug
adb devices
```

CI target: GitHub Actions builds a signed release APK and attaches it to a GitHub Release on tag.

## Android constraints that shape the design

- Android 14+ refuses to install apps targeting below API 23. targetSdk 28 is safe now; the floor may rise.
- Low targetSdk triggers a Play Protect "built for older Android" warning. Acceptable for sideload.
- Android 13+ restricted settings: the user must tap App info -> Allow restricted settings before enabling Accessibility or Notification Listener. Onboarding must document this.
- Some actions need ADB-granted or Shizuku permissions regardless of targetSdk (e.g. `WRITE_SECURE_SETTINGS`).
- Reliable triggers need a foreground service and battery optimization disabled.
