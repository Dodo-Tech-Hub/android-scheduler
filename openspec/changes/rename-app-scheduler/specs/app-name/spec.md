# Spec Delta

## Purpose

Defines the name the app shows to users, so the product has one name everywhere it is visible.

## ADDED Requirements

### Requirement: Visible name
The app SHALL present itself to users as "Scheduler": the launcher label, the app info and recent-apps title, and the title of the engine's persistent notification. No screen, notification or project page text SHALL show the earlier name "Android Scheduler".

#### Scenario: Launcher label
- **WHEN** the APK is installed on the Pixel 8 Pro
- **THEN** the launcher and App info show "Scheduler"

#### Scenario: Engine notification
- **WHEN** at least one macro is enabled and the engine notification is shown
- **THEN** its title reads "Scheduler"

#### Scenario: Project page
- **WHEN** a visitor opens the repository on GitHub
- **THEN** the README title and logo description read "Scheduler"

### Requirement: Identity unchanged
Changing the name SHALL NOT change the application id, so an installed copy updates in place and keeps its macros, run log and granted permissions.

#### Scenario: Update over an old install
- **WHEN** the renamed APK is installed over a build with the old name
- **THEN** the install succeeds as an update and the user's macros are still listed
