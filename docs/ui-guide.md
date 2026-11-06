# UI guide

Rules every screen follows. They come from the `app-ui` spec (`openspec/changes/ui-guidelines/specs/app-ui/spec.md`, in `openspec/specs/app-ui/` once archived). Components live in `app/src/main/java/io/github/dodotechhub/androidscheduler/ui/`.

## Reference apps

- **MacroDroid**: tone and density (colored category icons, roomy card rows, plain labels).
- **Pixel Clock and Settings**: Material 3 controls and spacing.

## Rules and the component for each

| Rule (`app-ui` requirement) | Use | Notes |
|---|---|---|
| Light and dark theme | `AppTheme` | Follows the system setting, switches live. The activity handles `uiMode` itself (`configChanges`), so `AppTheme` paints the page background; do not rely on the window background. |
| Inline choices for short option sets | `ChoiceRow` (one of up to 4), `MultiChoiceRow` (several of up to 7) | All options visible, one tap, no menu. `ChoiceRow` falls back to a radio list when labels are long. Both refuse more options than their limit. |
| Combo box for long option sets | `ComboBox` | More than 4 options: type to filter, current value stays in the field, free text is never a value. No plain drop-down menus. |
| One screen per parent object | `ObjectScreen` + `Section` | One vertical scroll, labelled sections. No sub-screens or dialogs for settings. Only system pickers (such as the time picker) may open on top. |
| Category identity | `Category`, `categoryOf(typeId)`, `CategoryIcon` | One icon and one color per category and theme. A new type adds its line to `categoryOf`. |
| Friendly wording | (writing rule) | See below. |
| Minimum touch target | Material 3 controls, `AppIconButton` | 48 x 48 dp. Compose grows the touch area of every clickable to 48 dp; custom tappables must not shrink it. |
| Content descriptions | `AppIconButton(contentDescription = ...)`, `CategoryIcon` | The description is a required parameter. `CategoryIcon` is decorative (hidden from screen readers) because the row text carries the meaning. Name the action and the object: "Delete macro Night mode". |

## Home layout

- Two tabs in a bottom bar (`HomeBar`): Macros and Logs, each with an icon and a label. The bar shows only on those two screens; macro and item screens are full screen. Tab icons are core Material icons (`Menu`, `Info`).
- New macro is the round `NewMacroButton` (floating, bottom right, spoken label "New macro"), on the Macros tab only. Pass it to `ObjectScreen(floatingActionButton = ...)`, which adds the bottom padding so the last row stays reachable.
- The Logs tab (`LogScreen`) lists run log entries newest first with plain outcomes (`outcomeText`).
- No debug or seed controls ship in any build.

## Adding an editor for a new type

A new trigger, action or constraint type needs its settings form, or it cannot be added or changed from the app.

1. Write an `ItemEditor` next to the type (see `dayTimeEditor()` in `trigger/` and `wifiEditor()` in `action/`): label, default config, one-line summary, `validate` (a friendly message or null) and a `form` that reads the config and calls `onChange` with the new one. Use the shared choice components inside `Section`s.
2. Register it in `App.kt` beside the type: `editors.register(Kind.Trigger, ...)`.
3. Add the type's line to `categoryOf`.

Types without an editor are still listed (by type id) and can be removed, but not changed.

## Palette

- One blue seed (`#2F5FA6`). Fixed light and dark schemes in `Theme.kt`, no wallpaper-based dynamic color, so category colors look the same on every device.
- Text and icon colors reach at least 4.5:1 against their surface in both themes. `ThemeTest` and `CategoryTest` check this.
- Category colors: see `Category.kt`.

## Density

Comfortable, not compact. 16 dp screen padding, 12 dp between cards, list rows at least 72 dp high with a 40 dp category icon at the start (`MacroRow`).

## Wording

Plain everyday words, sentence case, and errors say what to do next.

- Do: "Needs Alarms & reminders access. Open the setting." Don't: "SCHEDULE_EXACT_ALARM denied."
- Do: "Turn on Wi-Fi". Don't: "Set WifiManager state ENABLED".
- Do: "Delete macro Night mode". Don't: "Remove".

## Tests

- `assertClickablesAccessible()` (test helper) checks every clickable for a 48 dp touch area and a spoken label. The Compose accessibility checks were tried and report nothing under Robolectric, so they are not used.
- The dropdown popup does not lay out under Robolectric. Test `ComboBox` filtering through `comboOptions` and check the one-tap pick on the device.
- Walk each screen that changes with TalkBack on the Pixel, in both themes.
