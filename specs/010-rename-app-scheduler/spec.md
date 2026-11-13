# Feature Specification: Rename App Scheduler

**Feature Branch**: `010-rename-app-scheduler`
**Created**: 2026-11-08
**Status**: Implemented
**Input**: Converted from OpenSpec change `rename-app-scheduler`.

## Overview

### Why

The product name is now "Scheduler". The app still calls itself "Android Scheduler" in the launcher, the engine notification and the README.

### What Changes

- Show the name **Scheduler** wherever users see it: launcher label and app info (`app_name`), the engine's persistent notification title, and the README title and logo alt text.
- Update `AGENTS.md` so its "Name:" line matches.
- Add one spec rule that the user-visible name is "Scheduler" and that no screen or notification shows the old name.

Assumptions: only the display name changes. The application id (`io.github.dodotechhub.androidscheduler`), the Kotlin package, `rootProject.name`, the GitHub repo and org, and the documented package-ID line stay as they are, because changing an application id makes the system treat the app as a different app (installed copies would not update, data and permissions would be lost). The name is "Scheduler" with a capital S, no suffix. The icon is unchanged.

Out of scope: renaming the repository, package or application id; new logo; store listings.

### Capabilities

#### New Capabilities
- `app-name`: the user-visible name and where it appears.

#### Modified Capabilities
- None. The `015-notification-action` change uses "the app name" as its default title; it picks up "Scheduler" automatically.

### Impact

- `app/src/main/res/values/strings.xml`, `EngineService.kt` (hard-coded title becomes the string resource), `README.md`, `AGENTS.md`.
- No manifest, permission or stored-format change. Existing installs keep their data and update in place.

### Purpose (app-name)

Defines the name the app shows to users, so the product has one name everywhere it is visible.

## User Scenarios & Testing

### app-name: Visible name

**Acceptance Scenarios**:
1. **Scenario: Launcher label** — **When** the APK is installed on the Pixel 8 Pro **Then** the launcher and App info show "Scheduler"
2. **Scenario: Engine notification** — **When** at least one macro is enabled and the engine notification is shown **Then** its title reads "Scheduler"
3. **Scenario: Project page** — **When** a visitor opens the repository on GitHub **Then** the README title and logo description read "Scheduler"

### app-name: Identity unchanged

**Acceptance Scenarios**:
1. **Scenario: Update over an old install** — **When** the renamed APK is installed over a build with the old name **Then** the install succeeds as an update and the user's macros are still listed

## Requirements

### Functional Requirements

- **FR-001** (app-name, ADDED): **Visible name**. The app SHALL present itself to users as "Scheduler": the launcher label, the app info and recent-apps title, and the title of the engine's persistent notification. No screen, notification or project page text SHALL show the earlier name "Android Scheduler".
- **FR-002** (app-name, ADDED): **Identity unchanged**. Changing the name SHALL NOT change the application id, so an installed copy updates in place and keeps its macros, run log and granted permissions.

### Capabilities affected
- `app-name`

## Success Criteria

N/A
