# Tasks: Macro Editor

**Input**: [spec.md](spec.md), [plan.md](plan.md)

## 1. Draft and editor hook

- [x] 1.1 Add `DraftItem`, `MacroDraft` (name, three item lists, add/remove/move, `fromMacro`, `build(registry)`) in `ui/` and unit-test round trip, add, remove, move, new-vs-existing id and enabled state, unknown item kept as is. Verify with `./gradlew testDebugUnitTest`.
- [x] 1.2 Add `ItemEditor` and `EditorRegistry` (label, default config, summary, validate, form; types without an editor fall back to type id) and unit-test lookup, fallback summary and duplicate registration refused. Verify with `./gradlew testDebugUnitTest`.
- [x] 1.3 Add draft save rules: refuse with "Add at least one trigger" and with the first invalid item's message; keep draft when `repo` throws the newer-version error. Unit-test each scenario of "Invalid settings are blocked" and "Save keeps or discards the draft". Verify with `./gradlew testDebugUnitTest`.

## 2. Type forms

- [x] 2.1 Add the Day/Time editor (time row opening the system time picker, 7 weekday toggles via `MultiChoiceRow`, "Pick at least one day", summary "22:00 · Mon, Tue") and register it in `App.kt`. Verify with a Robolectric test of validate, summary and weekday toggling.
- [x] 2.2 Add the Wi-Fi editor (`ChoiceRow` of Turn on, Turn off, Toggle; summary "Turn off Wi-Fi") and register it in `App.kt`. Verify with a Robolectric test that all three modes are visible and one tap changes the config.

## 3. Screens and navigation

- [x] 3.1 Add `EditorViewModel` (screen stack, draft) and make `MainActivity` show List, Macro or Item screens with `BackHandler`; leaving Macro drops the draft. Verify with a unit test of stack and draft behavior and by rotating the Pixel on a macro screen with edits.
- [x] 3.2 Add the macro screen: name field, Triggers, Constraints (empty note, no Add control), Actions with Move up/down, Remove, Save, Delete (stored macros only), error banner for macros with a load error. Verify with a Robolectric test per scenario in "Macro screen content" and "Add, edit, remove and order items".
- [x] 3.3 Add the item screen (title from the editor label, form, validation message, back) and the type picker (buttons for 4 or fewer types, `ComboBox` above that). Verify with a Robolectric test that adding a Wi-Fi action opens its screen and back keeps the change in the draft.
- [x] 3.4 Make `MacroRow` open the macro on tap and add "New macro" to the list, keeping the switch and delete button independent. Verify with a Robolectric test that the switch tap does not open the macro.
- [x] 3.5 Run `assertClickablesAccessible()` on every new screen and check the spoken labels ("Remove action Wi-Fi", "Move action Wi-Fi down"). Verify the test passes in light and dark.

## 4. Docs and device checks

- [x] 4.1 Add "adding an editor for a new type" to `docs/ui-guide.md` and one line to `AGENTS.md`. Verify the steps match the Day/Time registration in `App.kt`.
- [x] 4.2 On the Pixel: create a macro with a Day/Time trigger two minutes ahead and a Wi-Fi action, save, enable, and confirm it fires and the run log shows it. Verify in both themes.
- [x] 4.3 On the Pixel: edit the enabled macro's time and confirm it fires at the new time and not the old; delete it and confirm no further run. Verify from the run log.
- [x] 4.4 On the Pixel: check one-tap type pick, a touch tap on each Wi-Fi mode (including Toggle, which Robolectric cannot tap), the system time picker, back-discards, and rotation with unsaved edits. Verify by hand and note the result in this file.

## Workflow follow-up

- Verify against `spec.md` after tasks complete.

## Device check results (Pixel 8 Pro, 2026-10-29)

- 4.2: macro built in the editor (Day and time 20:30, Wi-Fi turn on) fired at 20:30:00, run log RAN.
- 4.3: time edited to 20:43 on the enabled macro fired once at 20:43:00; delete removed it and the system logged its alarm as cancelled.
- 4.4: touch tap on Wi-Fi Toggle works; system time picker sets the time; Back discards edits; typed name survives rotation; dark theme checked by screenshot.
- Not spoken-checked with TalkBack; content descriptions are covered by unit tests only.
