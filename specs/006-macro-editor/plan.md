# Implementation Plan: Macro Editor

**Branch**: `006-macro-editor` | **Date**: 2026-10-29 | **Spec**: [spec.md](spec.md)

## Context

- The engine builds triggers, constraints and actions from `(typeId, config: JsonObject)` through `TypeRegistry`; every `Typed` already exposes its `config`. `MacroRepository` has `create`, `update`, `delete`, and `Engine.sync` re-arms any macro whose instance changed (`now !== old`), driven by `EngineService` collecting `repo.macros`.
- UI has `ObjectScreen`, `Section`, `ChoiceRow`, `MultiChoiceRow`, `ComboBox`, `AppIconButton`, `CategoryIcon`, `categoryOf`. `MainActivity` shows only the list; there is no navigation and no `NavHost` dependency.
- The activity handles `uiMode` itself but is recreated on rotation, so editor state must survive that.
- See spec.md for scope and requirements.

## Goals / Non-Goals

**Goals:**
- A new type adds its form with one registration call, no editor edits.
- Edits never touch stored data until Save.
- No new dependency.

**Non-Goals:**
- Live validation of device state (for example whether Alarms & reminders access is granted); that stays in the existing blocked-alarm flow.
- A general form generator from a schema. Each type writes its own small Compose form.

## Decisions

**1. The draft edits configs, not live objects.** A draft is `name` plus three lists of `DraftItem(key, typeId, config)`. A form reads and writes the `JsonObject`; Save builds real objects with `registry.create*` and calls `repo.create` or `repo.update`. Why: triggers hold alarms and listeners, so they must not be created for a screen that may be discarded; and unknown types already round-trip as a config. Alternative: edit live `Trigger` objects. Rejected: needs mutable types or throwaway instances per keystroke.

**2. Editor hook is a small class in `ui/`, registered beside the type.**
`ItemEditor(typeId, label, defaultConfig, summary(cfg): String, validate(cfg): String?, form: @Composable (cfg, onChange) -> Unit)` held in an `EditorRegistry` with one map per kind. `App.kt` registers the editor next to `registry.trigger(...)` / `registry.action(...)`. Category stays in `categoryOf` (existing convention), so the hook does not repeat it. Types with no editor are still listed (summary falls back to the type id) and removable, which covers unknown and debug types. Alternative: put the form on the `Trigger`/`Action` interface. Rejected: pulls Compose into the engine package.

**3. Validation lives in the editor and the factory.** `validate(cfg)` returns a friendly message (for example "Pick at least one day") shown on the item screen and used to disable Save. The factory still throws on bad config, so Save wraps `create*` in `runCatching` as a last guard and shows a generic "Could not save. Check each trigger and action." Alternative: validate only in the factory and show its message. Rejected: factory messages are developer text, against the friendly-wording rule.

**4. Navigation is a small state stack in a `ViewModel`.** Destinations: `List`, `Macro`, `Item(kind, key)`. The same `ViewModel` holds the draft, so rotation keeps both. `BackHandler` pops one level; leaving `Macro` drops the draft. Alternative: `navigation-compose`. Rejected: three screens do not justify a dependency, and `ViewModel` comes with `activity-compose`.

**5. Save keeps id and enabled state.** New macro: random UUID, saved disabled (the user turns it on from the list, so first run is a deliberate act). Existing: `update` with the same id and `enabled`. A macro with `error != null` keeps `enabled = false` and `error` is recomputed by reload. Because `Engine.sync` compares instances, `update` already re-arms an enabled macro; no engine change.

**6. Day/Time time input uses the system `TimePickerDialog`.** The UI guide allows system pickers on top of a screen. The row shows the time and opens the picker on tap. Weekdays use `MultiChoiceRow` (7 options, all visible). Wi-Fi mode uses `ChoiceRow` (3 options).

**7. Type picker.** "Add <kind>" shows one `ChoiceRow`-style set of buttons when 4 or fewer types exist, else a `ComboBox`, per the choice rules. Adding creates the item with `defaultConfig` and navigates to its screen.

**8. Constraints section is present but empty today.** Shows "No constraints are available yet." with no Add control until a constraint type registers. Keeps the macro screen shape the `app-ui` spec asks for.

## Security

- Entry points: none added. No exported component, intent filter or deep link. Navigation is in-process state.
- Permissions and special access: none added. No Accessibility, ADB or Shizuku. Works at targetSdk 28. The Wi-Fi action keeps its existing install-time Wi-Fi permissions; the Day/Time trigger keeps its exact-alarm access.
- Data stored: the same `macros.json` at the same `FORMAT_VERSION`; the editor only changes what is written, never the format. The macro name is user text and is stored, as before.
- Data logged: nothing new. The editor writes no run log lines and no Logcat output of names or settings; error messages shown on screen are fixed strings.
- Backup: `macros.json` stays in app-private storage.

## Risks / Trade-offs

- [Back discards unsaved edits without asking] → Save sits in the top bar and the screen says "Back discards changes" beside it. A confirm step can be added later if users lose work.
- [A form crash on an odd stored config] → Forms read config through safe getters with the type's default as fallback; `validate` flags the rest.
- [Editing an enabled macro briefly disarms its triggers] → Same as toggling it off and on; accepted.
- [Rotation recreates the activity] → Draft and stack live in the `ViewModel`; text field state uses `rememberSaveable`.
- [Robolectric cannot lay out the `ComboBox` popup or the system time dialog] → Test filtering as functions and check pick and time dialog on the Pixel.
