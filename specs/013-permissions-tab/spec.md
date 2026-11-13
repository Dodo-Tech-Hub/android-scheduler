# Feature Specification: Permissions Tab

**Feature Branch**: `013-permissions-tab`
**Created**: 2026-11-08
**Status**: Implemented, verification pending
**Input**: Converted from OpenSpec change `permissions-tab`.

## Overview

### Why

The app already declares permissions on triggers and actions, and the runner logs "missing permission", but nothing ever asks for one. `app-security` says access is requested when the user enables a macro that needs it; that is not built. Upcoming SMS and notification actions cannot work without it, and users have no place to see what the app can use or has been refused.

### What Changes

- Add a third home tab, **Permissions**, listing every permission or special access the app can use, each with a plain name, a one-line reason, a status mark (Allowed / Not allowed) and, when not allowed, an **Allow** button.
- Add the request flow behind the button: system dialog for runtime permissions, the system settings page for special access, and a fall-back to the app's settings page when the system will not show a dialog any more.
- Enabling a macro that needs a missing permission starts that request (the macro still turns on).
- Make the list registry-driven: a feature registers its permission entry beside its type, so SMS and notification changes add their own line.
- Ship three entries now: Notifications, Alarms & reminders, Unrestricted battery use.
- Declare `POST_NOTIFICATIONS` in the manifest (needed to ask on Android 13+).
- Show a short hint about "Allow restricted settings" for sideloaded installs.

Assumptions: enabling a macro is never blocked by a missing permission (the run log already records the failure); a granted permission shows no button (revoking is done in system settings); the status list refreshes when the app returns to the foreground.

Out of scope: onboarding screens, revoking from inside the app, Accessibility / Notification Listener entries (added by the features that need them), the SMS entry (added by `016-sms-action`).

Ordering: the home bar is defined by `009-main-screen-tabs`. That feature must be finished first; then this change modifies its "Two home tabs" requirement.

### Capabilities

New Capabilities
- `permissions-screen`: the Permissions tab, status marks, request buttons, request-on-enable, and the restricted-settings hint.

Modified Capabilities
- `app-security`: "Access requested only when needed" also allows a request when the user taps Allow on the Permissions tab (otherwise the tab would break the baseline wording).
- `app-navigation`: "Two home tabs" becomes three tabs (update the `app-navigation` capability spec made once `009-main-screen-tabs` is finished; see tasks).

### Impact

- `ui/Home.kt` (`Tab`, `HomeBar`), `EditorViewModel` (tab state already exists), `MainActivity.kt` (new tab, request launcher, request on enable), `App.kt` (registry + checker), new `permission/` package, `AndroidManifest.xml` (`POST_NOTIFICATIONS`), `docs/ui-guide.md`.
- `PermissionChecker` in `App.kt` now asks the catalog first and falls back to `checkSelfPermission` for ids it does not know.
- No stored-format change beyond a small "asked before" flag per runtime permission.

### Purpose (permissions-screen)

Shows the user every permission and special access the app can use, whether each is allowed, and lets them request it from one place or when they enable a macro that needs it.

## User Scenarios & Testing

### app-navigation: Three home tabs

**Acceptance Scenarios**:
1. **Scenario: Open the app** — **When** the app is opened **Then** the Macros tab is selected and all three tab labels are visible
2. **Scenario: Switch tab** — **When** the user taps "Logs" **Then** the log screen shows and the Logs tab is marked selected
3. **Scenario: Open Permissions** — **When** the user taps "Permissions" **Then** the permission list shows and the Permissions tab is marked selected
4. **Scenario: Editing hides the bar** — **When** the user opens a macro **Then** the macro screen shows without the bottom bar
5. **Scenario: Rotation keeps the tab** — **When** the Permissions tab is selected and the device is rotated **Then** the Permissions tab is still selected

### app-navigation: Floating add button

**Acceptance Scenarios**:
1. **Scenario: Add a macro** — **When** the user taps the "+" button **Then** an empty macro screen opens
2. **Scenario: Last row reachable** — **When** the list is scrolled to its end **Then** the last macro row, including its switch and delete button, is fully visible and tappable above the button
3. **Scenario: Not on Logs** — **When** the Logs tab is selected **Then** no "+" button is shown
4. **Scenario: Not on Permissions** — **When** the Permissions tab is selected **Then** no "+" button is shown

### app-security: Access requested only when needed

**Acceptance Scenarios**:
1. **Scenario: Fresh install** — **When** the app is installed and opened for the first time with no macros enabled **Then** no permission or special access prompt appears
2. **Scenario: Enabling a macro that needs it** — **When** the user turns on a macro that needs a permission that is not allowed **Then** the request for that permission starts
3. **Scenario: Tapping Allow** — **When** the user taps "Allow" on a row of the Permissions tab **Then** the request for that permission starts, and no other permission is requested

### permissions-screen: Permissions tab

**Acceptance Scenarios**:
1. **Scenario: Open the tab** — **When** the user taps "Permissions" **Then** the permission list shows and the Permissions tab is marked selected
2. **Scenario: Rotation keeps the tab** — **When** the Permissions tab is selected and the device is rotated **Then** the Permissions tab is still selected

### permissions-screen: Permission list and status

**Acceptance Scenarios**:
1. **Scenario: Mixed statuses** — **When** Notifications are allowed and Unrestricted battery use is not **Then** the Notifications row reads "Allowed" and the Unrestricted battery use row reads "Not allowed"
2. **Scenario: Status refreshes on return** — **When** the user allows a permission in system settings and returns to the app **Then** that row reads "Allowed" without restarting the app
3. **Scenario: Feature adds its own row** — **When** a feature type that needs its own permission is part of the app **Then** the list has a row for that permission

### permissions-screen: Request button

**Acceptance Scenarios**:
1. **Scenario: Runtime permission** — **When** the user taps "Allow" on a runtime permission row that the system can still ask about **Then** the system permission dialog appears
2. **Scenario: Special access** — **When** the user taps "Allow" on the Alarms & reminders row **Then** the system settings page for that access opens
3. **Scenario: Already allowed** — **When** a permission is allowed **Then** its row shows "Allowed" and no "Allow" button

### permissions-screen: Fall back to app settings

**Acceptance Scenarios**:
1. **Scenario: Denied twice** — **When** the user has denied a runtime permission twice and taps "Allow" again **Then** the app's settings page opens instead of a dialog

### permissions-screen: Request when a macro needs it

**Acceptance Scenarios**:
1. **Scenario: Enable a macro needing a permission** — **When** a macro needs a permission that is not allowed and the user turns the macro on **Then** the macro turns on and the request for that permission starts
2. **Scenario: Fresh install** — **When** the app is installed and opened with no macros enabled **Then** no permission dialog or settings page appears
3. **Scenario: User refuses** — **When** the user denies the request and the macro later runs **Then** the run log records the action as failed with a "missing permission" reason and the macro's other actions still run

### permissions-screen: Restricted settings hint

**Acceptance Scenarios**:
1. **Scenario: Note visible** — **When** the Permissions tab is open **Then** the note naming "Allow restricted settings" is visible

### permissions-screen: Accessible controls

**Acceptance Scenarios**:
1. **Scenario: Screen reader** — **When** a screen reader focuses the Notifications row's button **Then** it announces "Allow Notifications"

### permissions-screen: Platform requirements

**Acceptance Scenarios**:
1. **Scenario: Manifest** — **When** the manifest is read **Then** it declares POST_NOTIFICATIONS and the app's targetSdk is 28
2. **Scenario: Status is read live** — **When** a permission is revoked in system settings while the app is running **Then** the row reads "Not allowed" the next time the tab is shown

## Requirements

### Functional Requirements

- **FR-001** (app-navigation, RENAMED and MODIFIED): **Three home tabs** (FROM: `Two home tabs`, TO: `Three home tabs`). The home of the app SHALL have three tabs in a bottom bar, "Macros", "Logs" and "Permissions", each with an icon and a text label, and the app SHALL open on "Macros". The bar SHALL show only on the three home screens, not on the macro or item screens.
- **FR-002** (app-navigation, MODIFIED): **Floating add button**. The Macros tab SHALL show a round button with a "+" symbol floating near the bottom right, above the tab bar, with the spoken label "New macro". It SHALL NOT cover the last macro row when the list is scrolled to the end, and it SHALL NOT show on the Logs or Permissions tabs.
- **FR-003** (app-security, MODIFIED): **Access requested only when needed**. The app SHALL request a dangerous permission or special access only when the user enables a macro that needs it, or when the user taps "Allow" for that permission on the Permissions tab. The app SHALL NOT request it at install, first launch or onboarding.
- **FR-004** (permissions-screen, ADDED): **Permissions tab**. The home bottom bar SHALL have a third tab, "Permissions", with an icon and a text label, next to "Macros" and "Logs". The tab SHALL show no floating "+" button.
- **FR-005** (permissions-screen, ADDED): **Permission list and status**. The tab SHALL list every permission or special access the app can use, one row each, with a plain-language name, a one-line reason, and a status mark reading "Allowed" or "Not allowed". The mark SHALL be conveyed by text and icon, not by color alone. The list SHALL include at least Notifications, Alarms & reminders and Unrestricted battery use, and SHALL also include any permission a feature registers for itself.
- **FR-006** (permissions-screen, ADDED): **Request button**. A row whose status is "Not allowed" SHALL have an "Allow" button with a spoken label naming the permission, such as "Allow Notifications". A row whose status is "Allowed" SHALL have no button. Tapping the button SHALL start the request for that permission: the system permission dialog for a runtime permission, or the system settings page for a special access.
- **FR-007** (permissions-screen, ADDED): **Fall back to app settings**. If the user taps "Allow" for a runtime permission and the system no longer shows its dialog, the app SHALL open the app's own settings page, with a line telling the user to allow the permission there.
- **FR-008** (permissions-screen, ADDED): **Request when a macro needs it**. When the user enables a macro whose triggers, constraints or actions need a permission that is not allowed, the app SHALL start the request for each missing permission. The macro SHALL still turn on. The app SHALL NOT request any permission at install, first launch or when no macro needing it is enabled.
- **FR-009** (permissions-screen, ADDED): **Restricted settings hint**. The Permissions tab SHALL show a note that on sideloaded installs the user may first need to open App info, tap the menu and choose "Allow restricted settings" before a button works.
- **FR-010** (permissions-screen, ADDED): **Accessible controls**. Every button and status mark on the tab SHALL have a touch area of at least 48 x 48 dp and a spoken label that names the permission and the status or action.
- **FR-011** (permissions-screen, ADDED): **Platform requirements**. The tab SHALL need the install-time permission POST_NOTIFICATIONS declared in the manifest so the system can ask for it, no Accessibility service, no ADB or Shizuku grant, and SHALL work at targetSdk 28. It SHALL NOT store permission results; status is read from the system each time.

### Capabilities affected

- `app-navigation`
- `app-security`
- `permissions-screen`

## Success Criteria

N/A
