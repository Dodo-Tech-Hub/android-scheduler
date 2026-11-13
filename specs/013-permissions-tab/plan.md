# Implementation Plan: Permissions Tab

**Branch**: `013-permissions-tab` | **Date**: 2026-11-08 | **Spec**: [spec.md](spec.md)

## Context

- `Typed.permissions` is a set of free strings on every trigger, constraint and action. `Runner` asks `PermissionChecker.firstMissing` before each action; `App.kt` implements it with `checkSelfPermission`. Nothing requests a permission. Details in spec.md.
- The Macros tab already holds two ad-hoc requests (battery optimization settings, "Alarms & reminders" settings). The Permissions tab becomes the one home for them; the Macros-tab notices stay.
- `EditorViewModel` owns tab state; `Tab` and `HomeBar` live in `ui/Home.kt`.

## Goals / Non-Goals

**Goals:**
- One catalog that answers "is it allowed?" and "how do I ask?" for both the screen and the runner.
- A feature adds a permission by registering one entry.

**Non-Goals:**
- Onboarding, in-app revoke, Accessibility or Notification Listener flows.

## Decisions

**1. `PermissionCatalog` of `PermissionInfo(id, label, reason, isAllowed(Context), kind)`**, registered in `App.kt` beside editors. `kind` is `Runtime(androidPermissionNames)` or `Settings(intentFactory)`. Why: same registry style as `TypeRegistry` and `EditorRegistry`; the screen and the runner share one source. Alternative: hard-code the list in the screen. Rejected: SMS and notification changes would edit it.

**2. Runner check goes through the catalog.** `PermissionChecker` returns the first needed id whose catalog entry is not allowed; an id the catalog does not know falls back to `checkSelfPermission`. Why: Notifications need `areNotificationsEnabled()`, not `checkSelfPermission`, at targetSdk 28. Type ids stay the Android permission names (e.g. `android.permission.POST_NOTIFICATIONS`), so existing types keep working.

**3. Entries now:**
- Notifications: allowed = `NotificationManager.areNotificationsEnabled()`; request = runtime `POST_NOTIFICATIONS`, falling back to the app notification settings page.
- Alarms & reminders: allowed = the same exact-alarm check the Day/Time trigger uses; request = `ACTION_REQUEST_SCHEDULE_EXACT_ALARM` on Android 12+. Expected to read "Allowed" at targetSdk 28 (system grants compatibility); verify on the Pixel.
- Unrestricted battery use: allowed = `isIgnoringBatteryOptimizations`; request = the existing `ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS` page (no extra manifest permission).

**4. Request via the activity.** `MainActivity` registers one `RequestMultiplePermissions` launcher (Compose `rememberLauncherForActivityResult`) and a small `PermissionRequester` that takes a catalog entry: `Runtime` launches the launcher, `Settings` starts the intent. After a denial result with `shouldShowRequestPermissionRationale == false` and a stored "asked before" flag (SharedPreferences), open the app's details settings page. Why: Android stops showing the dialog after two denials, and that case is exactly when the settings page is the only route. Cost: a user who denies a second time is sent to settings; acceptable because the dialog would not return anyway.

**5. Request on enable.** `App.setEnabled` stays as is. The Macros tab, after enabling, collects the union of `permissions` of the macro's triggers, constraints and actions, filters by catalog status, and hands each missing entry to the requester. Why: the UI owns the activity; the engine must not. Runtime ids are batched into one launcher call; `Settings` entries open one after another only for the first missing one (one settings page per enable, the tab lists the rest).

**6. Status refresh** by reading the catalog on `ON_RESUME` (lifecycle observer in the tab). No caching.

**7. Tab.** Add `Permissions` to `Tab` with `Icons.Filled.Lock` (core set, no extended-icons dependency); `HomeBar` already iterates `Tab.values()`. `PermissionsScreen(rows, onAllow, bottomBar)` follows `LogScreen` (an `ObjectScreen` with cards). Status mark: `Icons.Filled.Check` + "Allowed" or `Icons.Filled.Warning` + "Not allowed"; colors from the theme, text always present.

**8. Baseline wording.** `app-security` says access is requested only when the user enables a macro that needs it. The Allow button requests without a macro, so this change carries a MODIFIED `app-security` requirement that adds "or taps Allow on the Permissions tab". Why: the tab is the one place a user can grant ahead of time or retry after a denial; the rule's intent (never at install, launch or onboarding, never unasked) still holds.

**9. `app-navigation` update.** The "Two home tabs" requirement exists only in `009-main-screen-tabs`. Finish that first; then update the `app-navigation` capability spec with a MODIFIED "Three home tabs" requirement (depends on 009-main-screen-tabs). Modifying it before that would fail the spec consistency check.

## Security

- Entry points: none. No exported component or intent filter. Settings intents are implicit system actions with `package:` URIs for this app only.
- Permissions and special access: adds `POST_NOTIFICATIONS` to the manifest. No dangerous permission is requested at install or launch.
- Data stored or logged: one boolean per runtime permission ("asked before") in app-private SharedPreferences. Nothing about permissions goes to the run log except the existing fixed "missing permission" text.

## Risks / Trade-offs

- [At targetSdk 28 on Android 13+ the system shows no POST_NOTIFICATIONS dialog and answers "denied" at once] → Pixel check confirmed it; the Notifications entry is a Settings request when targetSdk is below 33.
- [Hard-restricted permissions (SMS) on sideloaded Android 13+ show no dialog until "Allow restricted settings"] → static hint on the tab; check on the Pixel.
- [Alarms row always reads Allowed at targetSdk 28] → expected; it still gives the user one place to see it.
- [Second denial opens settings unasked] → described in decision 4; accepted.
