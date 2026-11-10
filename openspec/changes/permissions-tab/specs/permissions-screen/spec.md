# Spec Delta

## Purpose

Shows the user every permission and special access the app can use, whether each is allowed, and lets them request it from one place or when they enable a macro that needs it.

## ADDED Requirements

### Requirement: Permissions tab
The home bottom bar SHALL have a third tab, "Permissions", with an icon and a text label, next to "Macros" and "Logs". The tab SHALL show no floating "+" button.

#### Scenario: Open the tab
- **WHEN** the user taps "Permissions"
- **THEN** the permission list shows and the Permissions tab is marked selected

#### Scenario: Rotation keeps the tab
- **WHEN** the Permissions tab is selected and the device is rotated
- **THEN** the Permissions tab is still selected

### Requirement: Permission list and status
The tab SHALL list every permission or special access the app can use, one row each, with a plain-language name, a one-line reason, and a status mark reading "Allowed" or "Not allowed". The mark SHALL be conveyed by text and icon, not by color alone. The list SHALL include at least Notifications, Alarms & reminders and Unrestricted battery use, and SHALL also include any permission a feature registers for itself.

#### Scenario: Mixed statuses
- **WHEN** Notifications are allowed and Unrestricted battery use is not
- **THEN** the Notifications row reads "Allowed" and the Unrestricted battery use row reads "Not allowed"

#### Scenario: Status refreshes on return
- **WHEN** the user allows a permission in system settings and returns to the app
- **THEN** that row reads "Allowed" without restarting the app

#### Scenario: Feature adds its own row
- **WHEN** a feature type that needs its own permission is part of the app
- **THEN** the list has a row for that permission

### Requirement: Request button
A row whose status is "Not allowed" SHALL have an "Allow" button with a spoken label naming the permission, such as "Allow Notifications". A row whose status is "Allowed" SHALL have no button. Tapping the button SHALL start the request for that permission: the system permission dialog for a runtime permission, or the system settings page for a special access.

#### Scenario: Runtime permission
- **WHEN** the user taps "Allow" on a runtime permission row that the system can still ask about
- **THEN** the system permission dialog appears

#### Scenario: Special access
- **WHEN** the user taps "Allow" on the Alarms & reminders row
- **THEN** the system settings page for that access opens

#### Scenario: Already allowed
- **WHEN** a permission is allowed
- **THEN** its row shows "Allowed" and no "Allow" button

### Requirement: Fall back to app settings
If the user taps "Allow" for a runtime permission and the system no longer shows its dialog, the app SHALL open the app's own settings page, with a line telling the user to allow the permission there.

#### Scenario: Denied twice
- **WHEN** the user has denied a runtime permission twice and taps "Allow" again
- **THEN** the app's settings page opens instead of a dialog

### Requirement: Request when a macro needs it
When the user enables a macro whose triggers, constraints or actions need a permission that is not allowed, the app SHALL start the request for each missing permission. The macro SHALL still turn on. The app SHALL NOT request any permission at install, first launch or when no macro needing it is enabled.

#### Scenario: Enable a macro needing a permission
- **WHEN** a macro needs a permission that is not allowed and the user turns the macro on
- **THEN** the macro turns on and the request for that permission starts

#### Scenario: Fresh install
- **WHEN** the app is installed and opened with no macros enabled
- **THEN** no permission dialog or settings page appears

#### Scenario: User refuses
- **WHEN** the user denies the request and the macro later runs
- **THEN** the run log records the action as failed with a "missing permission" reason and the macro's other actions still run

### Requirement: Restricted settings hint
The Permissions tab SHALL show a note that on sideloaded installs the user may first need to open App info, tap the menu and choose "Allow restricted settings" before a button works.

#### Scenario: Note visible
- **WHEN** the Permissions tab is open
- **THEN** the note naming "Allow restricted settings" is visible

### Requirement: Accessible controls
Every button and status mark on the tab SHALL have a touch area of at least 48 x 48 dp and a spoken label that names the permission and the status or action.

#### Scenario: Screen reader
- **WHEN** a screen reader focuses the Notifications row's button
- **THEN** it announces "Allow Notifications"

### Requirement: Platform requirements
The tab SHALL need the install-time permission POST_NOTIFICATIONS declared in the manifest so the system can ask for it, no Accessibility service, no ADB or Shizuku grant, and SHALL work at targetSdk 28. It SHALL NOT store permission results; status is read from the system each time.

#### Scenario: Manifest
- **WHEN** the manifest is read
- **THEN** it declares POST_NOTIFICATIONS and the app's targetSdk is 28

#### Scenario: Status is read live
- **WHEN** a permission is revoked in system settings while the app is running
- **THEN** the row reads "Not allowed" the next time the tab is shown
