# macro-persistence Specification

## Purpose

Keeps the user's macros on the device so they survive app restarts, process death and reboots, and stay intact when stored data is damaged or from a newer version.

## Requirements

### Requirement: Macros persist across restarts
The app SHALL store every created or changed macro on the device and SHALL load the same macros, with the same enabled state, after the app process restarts or the device reboots.

#### Scenario: Restart keeps macros
- **WHEN** a user creates two macros, enables one, and the app is force-stopped and reopened
- **THEN** both macros exist and only the enabled one is enabled

### Requirement: Changes are saved before reporting success
A create, edit, delete or enable/disable action SHALL be written to storage before the app reports it as done.

#### Scenario: Process killed after edit
- **WHEN** a user toggles a macro off and the process is killed immediately after the toggle completes
- **THEN** the macro is still off on next start

### Requirement: Damaged data does not lose other macros
If stored data for one macro cannot be read, the app SHALL still load every other macro and SHALL tell the user which macro could not be loaded.

#### Scenario: One corrupt macro
- **WHEN** the stored data for one of three macros is unreadable
- **THEN** the other two load and the app shows an error naming the unreadable one

### Requirement: Stored data carries a format version
Stored data SHALL include a format version. The app SHALL refuse to overwrite data written by a newer version.

#### Scenario: Data from a newer version
- **WHEN** the stored format version is higher than the app supports
- **THEN** the app loads nothing, does not overwrite the data, and shows a message that the data is from a newer version
