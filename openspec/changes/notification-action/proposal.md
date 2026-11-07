# Proposal

## Why

"Display Notification" is the first pick action in `research/macrodroid-features.md`: it gives every macro visible output and is the simplest way to see a trigger work. The user also wants a notification that can say something about the event, such as the battery level.

## What Changes

- Add a **Show notification** action with a title (optional) and a message (required).
- Message and title can contain `{name}` placeholders filled from the event's details (for example `{level}`, `{time}`, `{weekday}`); a placeholder with no matching detail stays as typed.
- Each run posts a new notification on a dedicated "Macro notifications" channel; tapping it opens the app and removes it.
- The action needs the Notifications permission; when it is off the action fails with a plain reason in the run log.
- Register a **Notifications** permission use through the catalog from `permissions-tab` (the entry already exists there; this action declares it).
- Add its editor and category line.

Assumptions: "push notification" means a local notification on this phone, not a remote push; every run posts a new notification (no replace); default importance, no sound or vibration options yet.

Out of scope: remote push (ntfy, FCM), notification buttons, custom sound, icons or big text, clearing notifications, a "Notification" trigger.

Depends on: `permissions-tab` (permission catalog and request flow).

## Capabilities

### New Capabilities
- `notification-action`: title and message, placeholders, channel and tap behavior, permission failure, platform needs.

### Modified Capabilities
- `macro-model`: adds the rule that action text can read event details through `{name}` placeholders.

## Impact

- New `action/NotificationAction.kt`, `action/AndroidNotifier.kt`, `action/NotificationEditor.kt`; a small shared text-substitution function in `engine/`; registration in `App.kt`; one line in `categoryOf`.
- No new manifest permission (declared by `permissions-tab`). Reuses the app icon and the activity pending intent helper.
