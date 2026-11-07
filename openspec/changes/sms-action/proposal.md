# Proposal

## Why

Users asked for an action that sends a message. Of the options, only SMS can be sent silently from the background (`Send SMS` is in the MacroDroid inventory). Facebook Messenger has no API for personal accounts, so it cannot be sent without a user tap or an Accessibility hack.

## What Changes

- Add a **Send SMS** action with a phone number and a message; the message can use `{name}` placeholders from the event (same rule as the notification action).
- The action succeeds only after the system reports every part of the message as sent; long messages are split into parts automatically.
- It needs the Send SMS permission, which gets its own row on the Permissions tab ("Send text messages") and is requested when a macro with this action is enabled.
- Sending a text that needs several parts needs the Read phone state permission (Android's text splitter calls a phone-state API; found on the Pixel). It gets its own Permissions tab row ("Read phone state", explained as needed for long texts). Without it only the first 70 characters are sent, so one text always fits.
- Failures give plain fixed reasons in the run log (no service, radio off, generic failure, timed out); the number and text are never logged.
- The editor warns that carrier charges may apply.

Assumptions: the device's default SIM is used (no SIM picker); delivery reports are not tracked, only "sent"; one recipient per action; "original messenger" means SMS.

Out of scope: Facebook Messenger or any other chat app (would need an Accessibility-based change later), MMS, receiving SMS, SIM choice, rate limiting beyond the system's own warning.

Depends on: `permissions-tab` (catalog and request flow) and `notification-action` (shared `{name}` substitution).

## Capabilities

### New Capabilities
- `sms-action`: number and message, placeholders, send confirmation, failures, permission, platform needs.

### Modified Capabilities
- `permissions-screen`: the list gains a "Send text messages" row. (Added when `permissions-tab` is archived; see tasks.)

## Impact

- New `action/SmsAction.kt`, `action/AndroidSms.kt`, `action/SmsEditor.kt`; registration in `App.kt` (action, editor, catalog entry); one line in `categoryOf`; manifest `SEND_SMS` and `READ_PHONE_STATE`.
- `docs/ui-guide.md` unchanged. Manifest gains a dangerous permission; it is never requested at install.
