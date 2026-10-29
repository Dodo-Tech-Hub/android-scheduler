# app-security Specification

## Purpose

Sets the security rules every part of the app must meet, so other apps cannot drive macros, private data does not leak through logs or backups, and users can trust that a sideloaded release came from this project.

## Requirements

### Requirement: Only required components are exported
An app component SHALL be reachable by other apps only when the system must deliver to it from outside the app, such as the boot broadcast. All other components SHALL be reachable only from within the app.

#### Scenario: Other app targets an internal receiver
- **WHEN** another app sends an explicit intent to the app's alarm receiver
- **THEN** the system does not deliver it and no macro runs

#### Scenario: Exported component list
- **WHEN** the installed app's components are listed with `adb shell dumpsys package`
- **THEN** every exported component is one the system must reach and is listed in `docs/RELEASING.md` with its reason

### Requirement: Exported components check what they receive
An exported component SHALL act only on the intent actions it is meant to handle and SHALL ignore any other intent without side effects.

#### Scenario: Spoofed intent to the boot receiver
- **WHEN** another app sends an explicit intent with a made-up action to the boot receiver
- **THEN** the receiver ignores it and the service state does not change

### Requirement: Pending intents cannot be altered
Every pending intent the app creates SHALL be immutable unless the receiving system feature requires a mutable one, and every pending intent SHALL name its target component explicitly.

#### Scenario: Build check
- **WHEN** code creates a pending intent without an explicit mutability flag or without an explicit target
- **THEN** `./gradlew test` fails naming the file

### Requirement: No event content in the run log
The run log SHALL record the macro name, the trigger, constraint and action type names, the outcome and a failure reason, and SHALL NOT record text content carried by events, such as message bodies, notification text or sender details.

#### Scenario: Run with event details
- **WHEN** a macro runs from an event carrying a sender name and message text
- **THEN** the run log entry contains neither the sender name nor the message text

### Requirement: App data excluded from backup
Macros, the run log and all other app-private data SHALL be excluded from Android cloud backup, device-to-device transfer and `adb backup`.

#### Scenario: adb backup
- **WHEN** `adb backup` is run for the app
- **THEN** the backup contains no macros and no run log

### Requirement: Network traffic is encrypted
Any network request the app makes SHALL use HTTPS. Cleartext HTTP SHALL be refused by the app.

#### Scenario: Cleartext refused
- **WHEN** any part of the app attempts an `http://` request
- **THEN** the request fails and nothing is sent in cleartext

### Requirement: Access requested only when needed
The app SHALL request a dangerous permission or special access only when the user enables a macro that needs it, and SHALL NOT request it at install, first launch or onboarding.

#### Scenario: Fresh install
- **WHEN** the app is installed and opened for the first time with no macros enabled
- **THEN** no permission or special access prompt appears

### Requirement: Signed releases with published checksum
Each release APK SHALL be signed with the project's release key, which SHALL NOT be stored in the repository, and each release SHALL publish the APK's SHA-256 checksum next to it.

#### Scenario: Key not in repository
- **WHEN** the repository history is searched for keystore files or signing passwords
- **THEN** none are found

#### Scenario: User checks a download
- **WHEN** a user computes the SHA-256 of a downloaded release APK
- **THEN** it matches the checksum published with that release
