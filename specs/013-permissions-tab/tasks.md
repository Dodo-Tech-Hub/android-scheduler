# Tasks: Permissions Tab

**Input**: [spec.md](spec.md), [plan.md](plan.md)

## 1. Catalog

- [x] 1.1 Add `PermissionCatalog` and `PermissionInfo` (id, label, reason, `isAllowed`, `Runtime` or `Settings` kind) with the three entries (Notifications, Alarms & reminders, Unrestricted battery use). Verify unit tests with a fake context-free status lambda: list order, status per entry, duplicate id refused.
- [x] 1.2 Make the app's `PermissionChecker` ask the catalog first and fall back to `checkSelfPermission` for unknown ids; register the entries in `App.kt`. Verify a `RunnerTest` case: a catalog-known missing id logs "missing permission", an unknown granted id passes.
- [x] 1.3 Add `POST_NOTIFICATIONS` to `AndroidManifest.xml`. Verify the manifest test or `grep` shows it and targetSdk is still 28.

## 2. Request flow

- [x] 2.1 Add `PermissionRequester` (runtime launcher, settings intent, app-details fallback after a second denial using the "asked before" flag). Verify unit tests of the decision logic (first ask, denied once, denied twice, special access) with the Android calls behind small lambdas.
- [x] 2.2 Request on enable: after a macro is enabled from the Macros tab, collect missing permission ids across its triggers, constraints and actions and start the requests. Verify a unit test of the collection (no missing, one missing, duplicates across items) and that enabling still succeeds when a request is refused.

## 3. Tab

- [x] 3.1 Add `Permissions` to `Tab` (lock icon) and `PermissionsScreen` (rows with status mark, reason, "Allow" button, restricted-settings note). Verify Robolectric tests: both statuses render as text, "Allow" only on not-allowed rows, spoken label "Allow Notifications", no "+" button, `assertClickablesAccessible()` passes.
- [x] 3.2 Wire the tab in `MainActivity`: third bar item, rows read from the catalog and refreshed on resume, Allow calls the requester, tab kept across rotation. Verify `./gradlew testDebugUnitTest` and an `EditorViewModelTest` case for the new tab.
- [x] 3.3 Update `docs/ui-guide.md` (three tabs, status mark rule, permission row) and add the Permissions icon note. Verify the guide matches the code.

## 4. Specs ordering

- [x] 4.1 After `009-main-screen-tabs` is finished, update the `app-navigation` capability spec with a MODIFIED "Home tabs" requirement (three tabs, Permissions added). Verify by checking spec consistency. Done: RENAMED "Two home tabs" to "Three home tabs" with a MODIFIED block, and MODIFIED "Floating add button" (not on Permissions either).

## 5. Device checks (Pixel 8 Pro)

- [x] 5.1 Fresh install: no dialog at launch; Permissions tab shows Notifications and Unrestricted battery use as expected; note whether Alarms & reminders reads Allowed.
  - Result (Pixel, 2026-11-07): adb install over old build, not fresh. Tab shows Notifications and Alarms & reminders Allowed, Unrestricted battery use and Send text messages Not allowed. Alarms reads Allowed at targetSdk 28. SMS Allow showed the system dialog directly (adb install is exempt from restricted settings); I denied it.
- [x] 5.2 Tap Allow on Notifications: record whether the dialog appears at targetSdk 28 or the settings page opens; allow it and return, the row flips to Allowed. Revoke in settings, return, row flips back.
  - Result (Pixel 8 Pro, 2026-11-07): targetSdk 28 on Android 16 shows no POST_NOTIFICATIONS dialog and always answers "denied" with rationale true, so the fallback never opened. Fixed: below targetSdk 33 the entry is a Settings request. Allow now opens the app notification page; enabling it and going back flips the row to Allowed; disabling flips it to Not allowed.
- [ ] 5.3 Deny twice, tap Allow: the app settings page opens. Check light and dark theme and TalkBack. Note results in this file. Partial: after two denials, tapping Allow opened the app settings page (user-confirmed on the Pixel); light and dark themes checked earlier. TalkBack not checked.

## Workflow follow-up

- Check the change against its spec. Finish `009-main-screen-tabs` first (task 4.1).
