# Feature Specification: Notification Action

**Feature Branch**: `015-notification-action`
**Created**: 2026-11-08
**Status**: Implemented
**Input**: Converted from OpenSpec change `notification-action`.

## Overview

### Why

"Display Notification" is the first pick action in `research/macrodroid-features.md`: it gives every macro visible output and is the simplest way to see a trigger work. The user also wants a notification that can say something about the event, such as the battery level.

### What Changes

- Add a **Show notification** action with a title (optional) and a message (required).
- Message and title can contain `{name}` placeholders filled from the event's details (for example `{level}`, `{time}`, `{weekday}`); a placeholder with no matching detail stays as typed.
- Each run posts a new notification on a dedicated "Macro notifications" channel; tapping it opens the app and removes it.
- The action needs the Notifications permission; when it is off the action fails with a plain reason in the run log.
- Register a **Notifications** permission use through the catalog from `013-permissions-tab` (the entry already exists there; this action declares it).
- Add its editor and category line.

Assumptions: "push notification" means a local notification on this phone, not a remote push; every run posts a new notification (no replace); default importance, no sound or vibration options yet.

Out of scope: remote push (ntfy, FCM), notification buttons, custom sound, icons or big text, clearing notifications, a "Notification" trigger.

Depends on: `013-permissions-tab` (permission catalog and request flow).

### Capabilities

New Capabilities
- `notification-action`: title and message, placeholders, channel and tap behavior, permission failure, platform needs.

Modified Capabilities
- `macro-model`: adds the rule that action text can read event details through `{name}` placeholders.

### Impact

- New `action/NotificationAction.kt`, `action/AndroidNotifier.kt`, `action/NotificationEditor.kt`; a small shared text-substitution function in `engine/`; registration in `App.kt`; one line in `categoryOf`.
- No new manifest permission (declared by `013-permissions-tab`). Reuses the app icon and the activity pending intent helper.

### Purpose (notification-action)

Lets a macro show a notification on this device with text the user writes, optionally including details of the event that started it.

## User Scenarios & Testing

### macro-model: Event details in action text

**Acceptance Scenarios**:
1. **Scenario: Detail filled in** — **When** a trigger fires with the detail `level` = `19` and an action text reads "Battery is {level}%" **Then** the action uses "Battery is 19%"
2. **Scenario: Unknown name** — **When** an action text reads "Hello {nobody}" and the event has no detail `nobody` **Then** the action uses "Hello {nobody}"
3. **Scenario: Text without placeholders** — **When** an action text has no braces **Then** the action uses it unchanged

### notification-action: Content

**Acceptance Scenarios**:
1. **Scenario: Settings survive restart** — **When** a macro with a Show notification action titled "Battery" with message "Low" is saved and the app restarts **Then** the action still has title "Battery" and message "Low"
2. **Scenario: Message required** — **When** the user leaves the message empty **Then** the editor shows a message asking for text and the macro cannot be saved
3. **Scenario: Empty title** — **When** the action has no title and runs **Then** the notification title is the app name

### notification-action: Show on run

**Acceptance Scenarios**:
1. **Scenario: Two runs** — **When** the macro runs twice **Then** two notifications are listed
2. **Scenario: Tap** — **When** the user taps the notification **Then** the app opens and the notification is removed

### notification-action: Own channel

**Acceptance Scenarios**:
1. **Scenario: Channel visible in settings** — **When** the user opens the app's notification settings after the action has run **Then** "Macro notifications" is listed as its own channel

### notification-action: Permission needed

**Acceptance Scenarios**:
1. **Scenario: Notifications off** — **When** notifications are blocked for the app and the macro runs **Then** the run log records the action as failed with the reason "notifications are off" and the next action runs
2. **Scenario: Request on enable** — **When** notifications are not allowed and the user enables a macro with this action **Then** the request for the Notifications permission starts, as defined by the permissions screen

### notification-action: Log holds no message text

**Acceptance Scenarios**:
1. **Scenario: Log content** — **When** a notification with message "Battery is {level}%" is posted at level 19 **Then** the run log entry contains no "19" and no part of the message

### notification-action: Platform requirements

**Acceptance Scenarios**:
1. **Scenario: No extra setup** — **When** notifications are allowed and a macro with this action is enabled **Then** no Accessibility, ADB or Shizuku step is asked for

## Requirements

### Functional Requirements

- **FR-001** (macro-model, ADDED): **Event details in action text**. Action settings that hold free text and say so (such as a notification message or an SMS message) SHALL replace each `{name}` with the value of the event detail called `name`. A `{name}` with no matching detail SHALL be left as typed. Substituted text SHALL be used only in the action's effect and SHALL NOT be written to the run log.
- **FR-002** (notification-action, ADDED): **Content**. A Show notification action SHALL have an optional title and a required message. When the title is empty, the notification SHALL use the app name as its title. Both SHALL be saved and reloaded with the macro.
- **FR-003** (notification-action, ADDED): **Show on run**. When the action runs and notifications are allowed, it SHALL post a notification with the title and message. Each run SHALL post a new notification and SHALL NOT remove earlier ones. Tapping the notification SHALL open the app and remove that notification.
- **FR-004** (notification-action, ADDED): **Own channel**. Notifications from this action SHALL use their own channel named "Macro notifications", separate from the engine's persistent notification, so the user can silence one without the other.
- **FR-005** (notification-action, ADDED): **Permission needed**. The action SHALL declare the Notifications permission as needed. When notifications are not allowed for the app, the action SHALL fail with the reason "notifications are off", the run log SHALL record it, and the macro's next action SHALL run.
- **FR-006** (notification-action, ADDED): **Log holds no message text**. The run log SHALL NOT record the title or the message, including any event details substituted into them.
- **FR-007** (notification-action, ADDED): **Platform requirements**. The action SHALL need the Notifications permission (Android 13+ `POST_NOTIFICATIONS`, declared by the permissions screen), no Accessibility service, no ADB or Shizuku grant and no old targetSdk.

### Capabilities affected

- `macro-model`
- `notification-action`

## Success Criteria

N/A
