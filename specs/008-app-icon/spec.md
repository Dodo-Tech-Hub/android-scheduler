# Feature Specification: App Icon

**Feature Branch**: `008-app-icon`
**Created**: 2026-10-30
**Status**: Implemented, verification pending
**Input**: Converted from OpenSpec change `app-icon`.

## Overview

### Why

The app has no icon of its own: the launcher shows the default Android icon and the engine notification borrows the stock `android.R.drawable.ic_popup_reminder`. Users who sideload the APK cannot pick the app out on the home screen or in the status bar, and the GitHub page has no logo. A whip-and-alarm-clock mark is now drawn (`docs/icon.svg`) and needs to be applied everywhere the app shows itself.

### What Changes

- Add an adaptive launcher icon: off-white whip whose lash loops into an alarm clock with legs, bells and a gear, on a `#1A1A1A` background. The vector source is `docs/icon.svg`, with no preview guides (the red dotted safe-zone circle was a preview aid only).
- Add a monochrome layer so Android 13+ themed icons tint the mark like other apps.
- Replace the stock notification small icon with a white silhouette of the same mark.
- Show the logo at the top of `README.md`.
- Commit a 512x512 PNG export for GitHub Releases and third-party store metadata (for example Obtainium).

### Capabilities

#### New Capabilities
- `app-branding`: how the app identifies itself visually: launcher icon (adaptive and themed), status-bar notification icon, and the repo logo assets.

#### Modified Capabilities
_None._ The engine notification keeps its content and behavior from `background-execution`; only its small icon changes, which `app-branding` owns.

### Impact

- New resources: `res/drawable/ic_launcher_foreground.xml` (also used as the monochrome layer), `res/drawable/ic_notification.xml`, `res/mipmap-anydpi/ic_launcher.xml`, `res/values/ic_launcher_background.xml`.
- `AndroidManifest.xml`: `android:icon`.
- `EngineService.kt`: `setSmallIcon` points to `R.drawable.ic_notification`.
- New repo assets: `docs/icon.svg`, `docs/icon-512.png`; `README.md` header.
- No new permissions, components or dependencies. targetSdk stays 28.

### Purpose (app-branding)

Defines how the app identifies itself visually on the device and on its project page: launcher icon, themed icon, status-bar icon, and the logo assets shipped with the source.

## User Scenarios & Testing

### app-branding: Launcher icon

**Acceptance Scenarios**:
1. **Scenario: Icon on home screen** — **When** the APK is installed on the Pixel 8 Pro **Then** the launcher shows the whip-clock icon, not the default Android icon
2. **Scenario: Circle mask** — **When** the launcher crops icons to a circle **Then** no part of the whip, clock, bells, legs or gear is cut off

### app-branding: Themed icon

**Acceptance Scenarios**:
1. **Scenario: Themed icons on** — **When** the user turns on themed icons in the Pixel wallpaper settings **Then** the app icon shows the whip-clock mark in the theme color, not the full-color icon

### app-branding: Notification icon

**Acceptance Scenarios**:
1. **Scenario: Status bar** — **When** at least one macro is enabled and the engine notification is shown **Then** the status bar shows the whip-clock silhouette, not a stock Android icon

### app-branding: Logo assets in the repository

**Acceptance Scenarios**:
1. **Scenario: GitHub page** — **When** a visitor opens the repository on GitHub **Then** the README shows the whip-clock logo above the project description
2. **Scenario: Store metadata** — **When** someone needs a raster icon for a release page or a store such as Obtainium **Then** `docs/icon-512.png` is available at 512x512 pixels and matches the launcher icon

## Requirements

### Functional Requirements

- **FR-001** (app-branding, ADDED): **Launcher icon**. The app SHALL show its own icon in the launcher, app info and recent apps: an off-white whip whose lash loops into an alarm clock with two bells, two legs and a gear inside, on a dark `#1A1A1A` background. The mark SHALL stay fully visible under any launcher mask shape (circle, squircle, rounded square).
- **FR-002** (app-branding, ADDED): **Themed icon**. The app SHALL provide a single-color version of the launcher mark so that, when the user turns on themed icons (Android 13+), the launcher tints the mark with the wallpaper colors like other apps.
- **FR-003** (app-branding, ADDED): **Notification icon**. The engine's persistent notification SHALL use a single-color silhouette of the whip-clock mark as its status-bar icon, readable at status-bar size.
- **FR-004** (app-branding, ADDED): **Logo assets in the repository**. The repository SHALL contain the vector master of the mark and a 512x512 PNG export of the full-color launcher icon, both free of preview guides, and the README SHALL show the logo at the top.

### Capabilities affected
- `app-branding`

## Success Criteria

N/A
