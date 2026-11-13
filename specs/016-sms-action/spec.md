# Feature Specification: SMS Action

**Feature Branch**: `016-sms-action`
**Created**: 2026-11-08
**Status**: Implemented, verification pending
**Input**: Converted from OpenSpec change `sms-action`.

## Overview

### Why

Users asked for an action that sends a message. Of the options, only SMS can be sent silently from the background (`Send SMS` is in the MacroDroid inventory). Facebook Messenger has no API for personal accounts, so it cannot be sent without a user tap or an Accessibility hack.

### What Changes

- Add a **Send SMS** action with a phone number and a message; the message can use `{name}` placeholders from the event (same rule as the notification action).
- The action succeeds only after the system reports every part of the message as sent; long messages are split into parts automatically.
- It needs the Send SMS permission, which gets its own row on the Permissions tab ("Send text messages") and is requested when a macro with this action is enabled.
- Sending a text that needs several parts needs the Read phone state permission (Android's text splitter calls a phone-state API; found on the Pixel). It gets its own Permissions tab row ("Read phone state", explained as needed for long texts). Without it only the first 70 characters are sent, so one text always fits.
- Failures give plain fixed reasons in the run log (no service, radio off, generic failure, timed out); the number and text are never logged.
- The editor warns that carrier charges may apply.

Assumptions: the device's default SIM is used (no SIM picker); delivery reports are not tracked, only "sent"; one recipient per action; "original messenger" means SMS.

Out of scope: Facebook Messenger or any other chat app (would need an Accessibility-based change later), MMS, receiving SMS, SIM choice, rate limiting beyond the system's own warning.

Depends on: `013-permissions-tab` (catalog and request flow) and `015-notification-action` (shared `{name}` substitution).

### Capabilities

New Capabilities
- `sms-action`: number and message, placeholders, send confirmation, failures, permission, platform needs.

Modified Capabilities
- `permissions-screen`: the list gains a "Send text messages" row. (Added once `013-permissions-tab` is finished; see tasks.)

### Impact

- New `action/SmsAction.kt`, `action/AndroidSms.kt`, `action/SmsEditor.kt`; registration in `App.kt` (action, editor, catalog entry); one line in `categoryOf`; manifest `SEND_SMS` and `READ_PHONE_STATE`.
- `docs/ui-guide.md` unchanged. Manifest gains a dangerous permission; it is never requested at install.

### Purpose (sms-action)

Lets a macro send a text message (SMS) to a phone number, with text the user writes and optional event details, and tells the user plainly when it could not be sent.

## User Scenarios & Testing

### sms-action: Content

**Acceptance Scenarios**:
1. **Scenario: Settings survive restart** — **When** a macro with a Send SMS action to "+84 90 123 4567" with message "On my way" is saved and the app restarts **Then** the action still has that number and message
2. **Scenario: Invalid number** — **When** the user enters a number with letters or fewer than 3 digits **Then** the editor shows a message asking for a valid phone number and the macro cannot be saved
3. **Scenario: Message required** — **When** the user leaves the message empty **Then** the editor shows a message asking for text and the macro cannot be saved

### sms-action: Send and confirm

**Acceptance Scenarios**:
1. **Scenario: Short message** — **When** a macro sends "On my way" and the system reports it sent **Then** the action succeeds and the recipient receives the text
2. **Scenario: Timeout** — **When** the system has not reported every part as sent after 30 seconds **Then** the run log records the action as failed with a timeout reason

### sms-action: Long text

**Acceptance Scenarios**:
1. **Scenario: Long message with phone state allowed** — **When** the message is longer than one text and Read phone state is allowed **Then** it is sent in parts and the action succeeds only after all parts are reported sent
2. **Scenario: Long message without phone state** — **When** the message is longer than 70 characters and Read phone state is not allowed **Then** only the first 70 characters are sent as one text and the action does not fail with a permission error

### sms-action: Event details in the message

**Acceptance Scenarios**:
1. **Scenario: Battery level in text** — **When** a Battery level trigger fires at 19% and the message reads "Battery is {level}%" **Then** the text sent reads "Battery is 19%"

### sms-action: Failures

**Acceptance Scenarios**:
1. **Scenario: No service** — **When** the system reports no service and the macro runs **Then** the run log records the action as failed with the reason "no mobile service" and the next action runs
2. **Scenario: Log content** — **When** an SMS to "+84 90 123 4567" with message "Battery is 19%" fails **Then** the run log entry contains neither the number nor any part of the message

### sms-action: Permission needed

**Acceptance Scenarios**:
1. **Scenario: Not allowed** — **When** the permission is denied and the macro runs **Then** no SMS is sent and the run log records the action as failed with "missing permission"
2. **Scenario: Request on enable** — **When** the permission is not allowed and the user enables a macro with this action **Then** the request for Send text messages starts
3. **Scenario: Row on the tab** — **When** the user opens the Permissions tab **Then** a "Send text messages" row shows "Allowed" or "Not allowed"

### sms-action: Read phone state for long texts

**Acceptance Scenarios**:
1. **Scenario: Row on the tab** — **When** the user opens the Permissions tab **Then** a "Read phone state" row shows "Allowed" or "Not allowed" and says it is needed for long text messages
2. **Scenario: Editor note** — **When** the user opens a Send SMS action **Then** a note says that without the Read phone state permission only the first 70 characters are sent
3. **Scenario: Not requested at install** — **When** the app is installed and opened with no Send SMS macro enabled **Then** no Read phone state prompt appears

### sms-action: Cost notice

**Acceptance Scenarios**:
1. **Scenario: Note visible** — **When** the user opens a Send SMS action **Then** a note about carrier charges is visible

### sms-action: Platform requirements

**Acceptance Scenarios**:
1. **Scenario: Fresh install** — **When** the app is installed and opened with no Send SMS macro enabled **Then** no SMS permission prompt appears
2. **Scenario: Manifest** — **When** the manifest is read **Then** it declares SEND_SMS and READ_PHONE_STATE

## Requirements

### Functional Requirements

- **FR-001** (sms-action, ADDED): **Content**. A Send SMS action SHALL have a required phone number and a required message. The number MAY contain digits, spaces, dashes, parentheses and a leading plus, with at least 3 digits. Both SHALL be saved and reloaded with the macro.
- **FR-002** (sms-action, ADDED): **Send and confirm**. When the action runs and the Send text messages permission is allowed, it SHALL send the message to the number using the device's default SIM. The action SHALL succeed only after the system reports every part as sent. If this does not happen within 30 seconds, the action SHALL fail with a timeout reason.
- **FR-003** (sms-action, ADDED): **Long text**. When the Read phone state permission is allowed, a message too long for one text SHALL be sent as several parts. When it is not allowed, the text SHALL be cut to its first 70 characters before sending, so it goes as one text.
- **FR-004** (sms-action, ADDED): **Event details in the message**. The message SHALL support `{name}` placeholders filled from the event's details, as the macro model defines.
- **FR-005** (sms-action, ADDED): **Failures**. When sending fails, the action SHALL fail with one of these fixed reasons, and the macro's next action SHALL run: "no mobile service", "radio is off", "SMS could not be sent", "SMS timed out". The run log SHALL NOT record the number, the message or any substituted event detail.
- **FR-006** (sms-action, ADDED): **Permission needed**. The action SHALL declare the Send text messages permission as needed. When it is not allowed, the action SHALL NOT send anything and the run log SHALL record "missing permission". The Permissions tab SHALL list "Send text messages" with its status and "Allow" button, and enabling a macro with this action while it is not allowed SHALL start the request.
- **FR-007** (sms-action, ADDED): **Read phone state for long texts**. The Permissions tab SHALL list "Read phone state" with the reason that it is needed to send text messages longer than one text, its status and an "Allow" button. The action SHALL NOT declare this permission as needed: its absence limits the text, it does not stop the send. The editor's message field SHALL state the 70-character limit that applies without it.
- **FR-008** (sms-action, ADDED): **Cost notice**. The action's editor SHALL show a note that the carrier may charge for each text sent.
- **FR-009** (sms-action, ADDED): **Platform requirements**. The action SHALL need the runtime permission SEND_SMS, and uses the runtime permission READ_PHONE_STATE for texts of several parts. SEND_SMS on sideloaded Android 13+ may first need "Allow restricted settings" for the app. It SHALL need no Accessibility service, no ADB or Shizuku grant and no old targetSdk. The permission SHALL NOT be requested at install or first launch.

### Capabilities affected

- `sms-action`

## Success Criteria

N/A
