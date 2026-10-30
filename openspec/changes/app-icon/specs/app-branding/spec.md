# Spec Delta

## Purpose

Defines how the app identifies itself visually on the device and on its project page: launcher icon, themed icon, status-bar icon, and the logo assets shipped with the source.

## ADDED Requirements

### Requirement: Launcher icon
The app SHALL show its own icon in the launcher, app info and recent apps: an off-white whip whose lash loops into an alarm clock with two bells, two legs and a gear inside, on a dark `#1A1A1A` background. The mark SHALL stay fully visible under any launcher mask shape (circle, squircle, rounded square).

#### Scenario: Icon on home screen
- **WHEN** the APK is installed on the Pixel 8 Pro
- **THEN** the launcher shows the whip-clock icon, not the default Android icon

#### Scenario: Circle mask
- **WHEN** the launcher crops icons to a circle
- **THEN** no part of the whip, clock, bells, legs or gear is cut off

### Requirement: Themed icon
The app SHALL provide a single-color version of the launcher mark so that, when the user turns on themed icons (Android 13+), the launcher tints the mark with the wallpaper colors like other apps.

#### Scenario: Themed icons on
- **WHEN** the user turns on themed icons in the Pixel wallpaper settings
- **THEN** the app icon shows the whip-clock mark in the theme color, not the full-color icon

### Requirement: Notification icon
The engine's persistent notification SHALL use a single-color silhouette of the whip-clock mark as its status-bar icon, readable at status-bar size.

#### Scenario: Status bar
- **WHEN** at least one macro is enabled and the engine notification is shown
- **THEN** the status bar shows the whip-clock silhouette, not a stock Android icon

### Requirement: Logo assets in the repository
The repository SHALL contain the vector master of the mark and a 512x512 PNG export of the full-color launcher icon, both free of preview guides, and the README SHALL show the logo at the top.

#### Scenario: GitHub page
- **WHEN** a visitor opens the repository on GitHub
- **THEN** the README shows the whip-clock logo above the project description

#### Scenario: Store metadata
- **WHEN** someone needs a raster icon for a release page or a store such as Obtainium
- **THEN** `docs/icon-512.png` is available at 512x512 pixels and matches the launcher icon
