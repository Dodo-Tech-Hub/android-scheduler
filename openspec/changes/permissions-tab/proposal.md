# Proposal

## Why

The app already declares permissions on triggers and actions, and the runner logs "missing permission", but nothing ever asks for one. `app-security` says access is requested when the user enables a macro that needs it; that is not built. Upcoming SMS and notification actions cannot work without it, and users have no place to see what the app can use or has been refused.

## What Changes

- Add a third home tab, **Permissions**, listing every permission or special access the app can use, each with a plain name, a one-line reason, a status mark (Allowed / Not allowed) and, when not allowed, an **Allow** button.
- Add the request flow behind the button: system dialog for runtime permissions, the system settings page for special access, and a fall-back to the app's settings page when the system will not show a dialog any more.
- Enabling a macro that needs a missing permission starts that request (the macro still turns on).
- Make the list registry-driven: a feature registers its permission entry beside its type, so SMS and notification changes add their own line.
- Ship three entries now: Notifications, Alarms & reminders, Unrestricted battery use.
- Declare `POST_NOTIFICATIONS` in the manifest (needed to ask on Android 13+).
- Show a short hint about "Allow restricted settings" for sideloaded installs.

Assumptions: enabling a macro is never blocked by a missing permission (the run log already records the failure); a granted permission shows no button (revoking is done in system settings); the status list refreshes when the app returns to the foreground.

Out of scope: onboarding screens, revoking from inside the app, Accessibility / Notification Listener entries (added by the features that need them), the SMS entry (added by `sms-action`).

Ordering: the home bar is defined by the unarchived `main-screen-tabs` change. Archive that first, then this change modifies its "Two home tabs" requirement.

## Capabilities

### New Capabilities
- `permissions-screen`: the Permissions tab, status marks, request buttons, request-on-enable, and the restricted-settings hint.

### Modified Capabilities
- `app-security`: "Access requested only when needed" also allows a request when the user taps Allow on the Permissions tab (otherwise the tab would break the baseline wording).
- `app-navigation`: "Two home tabs" becomes three tabs (delta added once `main-screen-tabs` is archived; see tasks).

## Impact

- `ui/Home.kt` (`Tab`, `HomeBar`), `EditorViewModel` (tab state already exists), `MainActivity.kt` (new tab, request launcher, request on enable), `App.kt` (registry + checker), new `permission/` package, `AndroidManifest.xml` (`POST_NOTIFICATIONS`), `docs/ui-guide.md`.
- `PermissionChecker` in `App.kt` now asks the catalog first and falls back to `checkSelfPermission` for ids it does not know.
- No stored-format change beyond a small "asked before" flag per runtime permission.
