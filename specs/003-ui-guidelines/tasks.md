# Tasks: UI Guidelines

**Input**: [spec.md](spec.md), [plan.md](plan.md)

Requires `001-macro-engine` group 1 (project scaffold) and task 4.4 (list screen). Apply before `004-trigger-day-time` and `005-action-wifi-toggle` so their screens use these components.

## 1. Theme

- [x] 1.1 Add the light and dark `ColorScheme`s from one seed color, typography and shapes, choose by `isSystemInDarkTheme()`, and set `configChanges="uiMode"` on the activity; verify a Robolectric test renders a screen in both modes with accessibility checks on (contrast passes)
- [x] 1.2 Verify on the Pixel: open the list screen, switch system dark mode on and off, and confirm the app redraws without restarting and the run log scroll position is kept

## 2. Shared components

- [x] 2.1 Add the `Category` enum with icon and light/dark color per category, and verify a unit test that every category has both colors and an icon
- [x] 2.2 Add `ChoiceRow` (segmented, with vertical radio fallback for long labels) and `MultiChoiceRow` (filter chips); verify Robolectric UI tests: each option visible, one tap selects, touch height at least 48 dp, accessibility checks pass
- [x] 2.3 Add `ComboBox` with type-to-filter and current value shown; verify UI tests that typing "bat" filters the list, one tap picks, free text is not accepted as a value, accessibility checks pass
- [x] 2.4 Add `ObjectScreen`, `Section`, `CategoryIcon` and an icon button wrapper whose `contentDescription` parameter is required; verify a UI test that the icon button's touch area is at least 48 x 48 dp and TalkBack text is present

## 3. Apply to the existing screen and document

- [x] 3.1 Move the `001-macro-engine` list screen onto the theme and components (category icons on rows, labelled toggle and delete actions per macro); verify its UI test passes with accessibility checks on
- [x] 3.2 Write `docs/ui-guide.md` (rules, component per rule, palette, density values, wording do/don't, reference apps) and link it from `AGENTS.md`; verify every requirement in `app-ui` maps to a section of the guide

## 4. Integration check

- [x] 4.1 Run `./gradlew test assembleDebug` and confirm all tests pass; walk each scenario in `app-ui` once (device or covering test) and record scenarios that can only be checked once later screens exist (combo box for trigger type, macro overview)

## Apply status

Applied locally. Deferred (tech debt, not a checklist task): walk the list screen with TalkBack on the Pixel in both themes and confirm every control is announced with a meaningful label and decorative images are skipped. Only the accessibility tree was read on the device (labels present, category icon not exposed); a spoken TalkBack pass was not completed.

Scenario walk (4.1): `./gradlew test assembleDebug` passes (64 debug unit tests, 46 release; Compose UI tests run in debug only).
- Device: system switches to dark (no relaunch, scroll kept).
- Covering unit test: readable in both themes (color contrast math), Wi-Fi mode, weekdays, small icon button, decorative image, delete label.
- Only checkable once later screens exist: combo box for trigger type (one-tap pick; the popup does not lay out under Robolectric, filtering is tested as a function), Day/Time trigger screen, macro overview, same category in a second place, the exact-alarm error restyled.
- Not met as written: the Compose accessibility checks report nothing under Robolectric, so `assertClickablesAccessible()` (48 dp touch area, spoken label) stands in for them.
