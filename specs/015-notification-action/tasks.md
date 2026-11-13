# Tasks: Notification Action

**Input**: [spec.md](spec.md), [plan.md](plan.md)

## 1. Text substitution

- [x] 1.1 Add `fillPlaceholders(text, details)` in `engine/`. Verify unit tests: known key, unknown key kept, no braces, repeated key, empty details, a brace with spaces left alone.

## 2. Action

- [x] 2.1 Add `Notifier` and `NotificationAction` (config, substitution, `ActionFailure("notifications are off")`, permission id). Verify `NotificationActionTest` with a fake notifier: text filled from event, empty title passed through for the notifier to default, failure reason, config round trip, and `RunLogContentTest`-style check that the log holds no message text.
- [x] 2.2 Add `AndroidNotifier` (channel "Macro notifications", incrementing ids, tap intent, auto cancel, `areNotificationsEnabled` gate). Verify by build and the device check below.

## 3. Editor and registration

- [x] 3.1 Add `notificationEditor()` (title field, message field, validation, hint, summary). Verify `NotificationEditorTest`: summary, empty-message validation, config round trip.
- [x] 3.2 Register the action and editor in `App.kt`; add `"notification" -> Category.NotificationsApps` to `categoryOf`. Verify `CategoryTest`, `EditorRegistryTest` and `./gradlew testDebugUnitTest assembleDebug` pass.

## 4. Device checks (Pixel 8 Pro)

- [x] 4.1 Macro "Day/Time in two minutes" with Show notification: runs, notification appears, tap opens the app and removes it; "Macro notifications" channel is listed in app notification settings.
  - Result (Pixel 8 Pro, 2026-11-07): notification appeared, tap opened the app and removed it. Channel `macro_notifications` exists (not read in the settings list).
- [x] 4.2 Turn notifications off for the app: the run log shows "notifications are off" or "missing permission", and a second action in the macro still runs. Enable the macro again: the request starts (see `013-permissions-tab`).
  - Result (Pixel 8 Pro, 2026-11-07): notifications off: run log "notification: missing permission android.permission.POST_NOTIFICATIONS", macro still logged RAN. Re-enable request checked under 013-permissions-tab 5.2. The second-action part is covered only by the Runner unit test.
- [x] 4.3 With `014-battery-level-trigger` (if applied): message "Battery is {level}%" shows the real level. Note results in this file.
  - Result (Pixel 8 Pro, 2026-11-07): "Battery is {level}%" showed the real level (60%).

## Workflow follow-up

- Apply after `013-permissions-tab`. Check the change against its spec.
