# Implementation Plan: Notification Action

**Branch**: `015-notification-action` | **Date**: 2026-11-08 | **Spec**: [spec.md](spec.md)

## Context

- `WifiAction` shows the action pattern: a pure class with an Android seam (`WifiController`), `fromConfig`, `TYPE`, a registration and an `ItemEditor`. `ActionFailure(reason)` carries a fixed reason into the run log.
- `EngineService` creates the "engine" channel and a notification with `R.drawable.ic_notification`; `pendingActivity(context, MainActivity::class.java)` already builds the tap intent.
- `Event.details` is `Map<String, String>`; today's triggers fill `time`, `weekday` (and `level`, `charging` once `014-battery-level-trigger` lands).
- `013-permissions-tab` provides the catalog; the id `android.permission.POST_NOTIFICATIONS` resolves through it to `areNotificationsEnabled()`.

## Goals / Non-Goals

**Goals:**
- A visible, testable action with event text substitution.
- Reuse the permission catalog; no permission logic here.

**Non-Goals:**
- Remote push, buttons, sound, big text, grouping.

## Decisions

**1. `NotificationAction(title, message, notifier)`** with `Notifier.show(title, message): Boolean` (false when notifications are off). `run`: substitute placeholders in both fields, call `show`, throw `ActionFailure("notifications are off")` on false. `permissions = setOf("android.permission.POST_NOTIFICATIONS")`, so the runner also logs a missing permission before `run` is reached; the `ActionFailure` covers a user turning off the channel after the permission check passes.

**2. `AndroidNotifier`**: creates the `macro_notifications` channel ("Macro notifications", `IMPORTANCE_DEFAULT`) on first use, posts with `Notification.Builder(context, channel)`, small icon `ic_notification`, `setAutoCancel(true)`, content intent from the existing helper. Notification id from an incrementing counter so each run adds one. `areNotificationsEnabled()` is the gate.

**3. Placeholder substitution is one function, `fillPlaceholders(text, details)`** in `engine/`, using a `\{([A-Za-z0-9_]+)\}` regex and a map lookup, leaving unknown names untouched. Used here and by `016-sms-action`. Why: the spec in `macro-model` makes it a model rule, not a notification feature. Alternative: each action substitutes itself. Rejected: two copies, two behaviors.

**4. Editor**: `title` (single line) and `message` (multi-line) text fields in `Section`s, `validate` requires a non-blank message, summary shows the message truncated, a hint line "Use {level}, {time}… from the trigger". `categoryOf("notification") = NotificationsApps`.

**5. Config** `{ "title": "", "message": "..." }`; missing keys load as empty strings.

## Security

- Entry points: none. The tap `PendingIntent` is immutable and targets `MainActivity` explicitly, same as the engine notification; no exported component.
- Permissions and special access: the Notifications permission via the catalog; nothing new in the manifest.
- Data stored or logged: title and message are stored in the macro config (user-authored, not secret). The run log keeps only fixed reasons ("notifications are off"), never the text, so event details substituted into a message are not logged. Notifications show on the lock screen per system settings; the message may contain event data, so the editor hint says so.

## Risks / Trade-offs

- [At targetSdk 28 Android 13+ behaves differently for notification permission, see `013-permissions-tab`] → `areNotificationsEnabled()` is the single gate; device check covers both off and on.
- [Many runs flood the shade] → one new notification per run is the specified behavior; a trigger like "equal to 50%" could repeat. Accepted; a replace option can come later.
- [Placeholder braces in normal text] → only `{word}` with a known key is replaced; everything else stays as typed.
