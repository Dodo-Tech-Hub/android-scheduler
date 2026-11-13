# Implementation Plan: UI Guidelines

**Branch**: `003-ui-guidelines` | **Date**: 2026-10-26 | **Spec**: [spec.md](spec.md)

## Context

`001-macro-engine` scaffolds a Kotlin + Jetpack Compose app with Material 3 and one list screen (macros, run log, battery notice). No theme or shared components exist yet. Feature changes (`004-trigger-day-time`, `005-action-wifi-toggle`) add settings that need choice controls. See `spec.md` for motivation and the rules.

Reference apps: MacroDroid is the main reference for tone and density, as the user requested (colored category icons, card rows, plain labels). Google's own Pixel apps (Clock, Settings) are the reference for Material 3 controls. No screenshots were supplied; more references can be added to `docs/ui-guide.md` without changing this design.

## Goals / Non-Goals

**Goals:**
- A small set of shared components so each feature screen follows `app-ui` by default.
- Automated checks for touch size and content descriptions, so later changes cannot drift unnoticed.

**Non-Goals:**
- The macro editor itself (comes with a later change).
- Icon artwork beyond Material Symbols, a manual theme switch in app settings, localisation, tablet layouts.

## Decisions

**Material 3 Compose with a fixed brand palette, not dynamic color.** Light and dark `ColorScheme`s from one seed color, chosen with `isSystemInDarkTheme()`, which recomposes when the system mode changes (spec: no restart). Alternative: Material You dynamic color on the Pixel. Rejected: category colors must look the same on every device and must contrast with the surface, which a wallpaper-derived palette cannot guarantee. Also set `android:configChanges="uiMode"` on the activity so the switch does not recreate it and lose state.

**Category palette as data.** One `Category` enum (Time, Device, Connectivity, Apps, …, matching the groups in `research/macrodroid-features.md`) maps to an icon and a light/dark color pair. Each registered type names its category. Every list row draws a `CategoryIcon` from that enum, which is how the "same look everywhere" rule holds.

**Choice controls, one component per rule.**
- `ChoiceRow` (single choice, at most 4): M3 `SingleChoiceSegmentedButtonRow`.
- `MultiChoiceRow` (multi choice, at most 7, e.g. weekdays): row of `FilterChip`s, wrapping with `FlowRow`.
- `ComboBox` (more options): M3 `ExposedDropdownMenuBox` with an editable `TextField` anchor (`MenuAnchorType.PrimaryEditable`) that filters by substring as the user types.
A component picks itself by option count where the caller passes a list, so screens do not choose by hand. Interpretation recorded: the user's "combo box over drop down" is read as "type-to-filter field that shows the current value", not "editable free text"; free text is never accepted as a value.

**Per-object screen = `ObjectScreen` + `Section`.** `ObjectScreen` is a `Scaffold` with a top app bar and one `LazyColumn`; `Section` is a titled card. Time is the only allowed dialog, using the M3 `TimePicker` in a dialog because a full clock face inline would take the whole screen.

**Density: comfortable, not compact.** 16 dp screen padding, 12 dp between cards, 56-72 dp list rows with a leading 40 dp category icon. Matches MacroDroid's roomy cards.

**Accessibility enforced in components and tests.** M3 controls already apply `minimumInteractiveComponentSize()`; custom tappables (rows, icon buttons) apply it explicitly. Icon-only components take a required `contentDescription: String` parameter (no default), so forgetting one is a compile error; decorative images pass `null`. UI tests run with Compose's `enableAccessibilityChecks()` (Accessibility Test Framework), which fails on small touch targets, missing labels and low contrast. Tests run under Robolectric so they stay in `./gradlew test`.

**Guide lives in `docs/ui-guide.md`.** Short: the rules, the component to use for each, the palette, wording examples. `AGENTS.md` links to it.

## Risks / Trade-offs

- **Fixed palette ignores the user's Pixel wallpaper colors** → accepted for consistent category colors; can add dynamic color for neutral surfaces later.
- **Accessibility Test Framework under Robolectric misses some issues that only show on a device** → also walk the main screens with TalkBack on the Pixel once per change that adds UI.
- **"Four or fewer inline" fails for long option labels** on narrow screens → `ChoiceRow` falls back to a vertical radio list when labels do not fit; still one tap, still no menu.
- **`configChanges="uiMode"`** means the activity handles mode changes itself → Compose handles it; only non-Compose views (none planned) would need care.
