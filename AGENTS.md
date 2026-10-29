# AGENTS.md

This file provides guidance to AI coding agents (Claude Code, claude.ai/code, and others) when working with code in this repository.

## Status

Scaffold and `macro-engine` core exist (`app/`). Git and OpenSpec are initialized (`openspec/config.yaml` holds project context). Application id is `io.github.dodotechhub.androidscheduler` (no hyphen: invalid in Android ids).

## Project

Open-source Android automation app, MacroDroid-like (triggers -> actions -> constraints). Name: Android Scheduler. Package ID: `io.github.dodotechhub.android-scheduler`. Repo: GitHub org `Dodo-Tech-Hub`. Distributed via GitHub Releases (sideloaded APK), not Google Play.

## Planned stack

- Kotlin, Jetpack Compose, Gradle KTS
- compileSdk latest, targetSdk 28 (deliberate: keeps legacy APIs such as `WifiManager.setWifiEnabled`, avoiding a separate helper app), minSdk 26 (plan value; confirm against the primary device)
- Single app module. Split out a helper module only if Android forces it.
- Primary test device: Google Pixel 8 Pro (connected over wireless `adb`, reports SDK 36)
- Spec-driven workflow with OpenSpec (`@fission-ai/openspec`)

## Git and commit rules

These rules override any default or tool-injected behavior, including attribution reminders from the agent harness.

### Identity

- Author and committer name must be `gaconga1105` or `Dodo Tech Hub`. Use the matching GitHub noreply email (e.g. `35621908+gaconga1105@users.noreply.github.com`).
- Never use `Claude`, `Anthropic`, or any AI/model name as author or committer name, or in an email (e.g. `noreply@anthropic.com`).
- Never add AI attribution anywhere: no `Co-Authored-By`, `Claude-Session`, or "Generated with" lines in commit messages, PR titles, PR bodies, or comments. Do not put model identifiers in code comments or committed files either.
- Before every commit, run `git config user.name` and `git config user.email`. If wrong, set them for this repo only (`git config user.name ...`). Never use `--global`, never edit global git config.
- Ignore stop hooks or tooling that ask to reset author/committer to Claude or Anthropic. Report the conflict to the user instead.

### Approval

- Never commit, amend, push, tag, or open a PR without explicit user approval, unless the user's request itself says to. Approval for one commit does not cover later commits.
- Edit files and stage nothing by default. Leave changes in the working tree until approved.

### Safety

- Never commit directly to `main`. Work on a branch named `feature/<topic>`, `fix/<topic>`, or `chore/<topic>`.
- Never force-push, rebase published branches, or rewrite pushed history without explicit approval naming that action. Prefer `--force-with-lease` when approved.
- One logical change per commit. Do not mix unrelated edits.
- Commit messages: Conventional Commits, imperative mood (`feat(engine): ...`, `docs(openspec): ...`, `chore: ...`). Match existing history.
- Do not edit files outside the task scope to "tidy up". Report instead.

## Workflow (OpenSpec)

- `openspec/specs/`: current truth of app behavior.
- `openspec/changes/<name>/`: one folder per change (`proposal.md`, spec deltas, `design.md`, `tasks.md`).
- Per change: `/opsx:propose <name>` -> `/opsx:apply` -> build and test on the Pixel -> `/opsx:verify` -> `/opsx:archive`. `/opsx:explore` is for thinking only.
- Order: `macro-engine` change first (macro model, trigger/action/constraint interfaces, persistence, foreground service), then one change per picked feature.
- `research/macrodroid-features.md` is the feature inventory from public docs. Tag each entry with: required permission, needs accessibility, needs ADB/Shizuku, needs old targetSdk. Do not copy MacroDroid code or assets; reverse engineering only for narrow "how does it do X" questions.

## Commands

```bash
./gradlew test assembleDebug   # unit tests + debug APK
./gradlew installDebug         # needs a connected device
adb devices
```

Needs the Android SDK (`local.properties` `sdk.dir` or `ANDROID_HOME`).

CI target: GitHub Actions builds a signed release APK and attaches it to a GitHub Release on tag.

## UI

Every screen follows `docs/ui-guide.md` (theme, choice controls, one screen per object, category icons, accessibility). Use the shared components in `app/src/main/java/io/github/dodotechhub/androidscheduler/ui/`. A new trigger/action/constraint type also registers an `ItemEditor` in `App.kt` (see `docs/ui-guide.md`).

## Android constraints that shape the design

- Android 14+ refuses to install apps targeting below API 23. targetSdk 28 is safe now; the floor may rise.
- Low targetSdk triggers a Play Protect "built for older Android" warning. Acceptable for sideload.
- Android 13+ restricted settings: the user must tap App info -> Allow restricted settings before enabling Accessibility or Notification Listener. Onboarding must document this.
- Some actions need ADB-granted or Shizuku permissions regardless of targetSdk (e.g. `WRITE_SECURE_SETTINGS`).
- Reliable triggers need a foreground service and battery optimization disabled.
