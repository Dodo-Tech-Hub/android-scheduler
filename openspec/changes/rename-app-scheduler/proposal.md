# Proposal

## Why

The product name is now "Scheduler". The app still calls itself "Android Scheduler" in the launcher, the engine notification and the README.

## What Changes

- Show the name **Scheduler** wherever users see it: launcher label and app info (`app_name`), the engine's persistent notification title, and the README title and logo alt text.
- Update `AGENTS.md` so its "Name:" line matches.
- Add one spec rule that the user-visible name is "Scheduler" and that no screen or notification shows the old name.

Assumptions: only the display name changes. The application id (`io.github.dodotechhub.androidscheduler`), the Kotlin package, `rootProject.name`, the GitHub repo and org, and the documented package-ID line stay as they are, because changing an application id makes the system treat the app as a different app (installed copies would not update, data and permissions would be lost). The name is "Scheduler" with a capital S, no suffix. The icon is unchanged.

Out of scope: renaming the repository, package or application id; new logo; store listings.

## Capabilities

### New Capabilities
- `app-name`: the user-visible name and where it appears.

### Modified Capabilities
- None. The notification-action change uses "the app name" as its default title; it picks up "Scheduler" automatically.

## Impact

- `app/src/main/res/values/strings.xml`, `EngineService.kt` (hard-coded title becomes the string resource), `README.md`, `AGENTS.md`.
- No manifest, permission or stored-format change. Existing installs keep their data and update in place.
