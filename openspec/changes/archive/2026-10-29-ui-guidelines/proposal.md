# Proposal

## Why

Every feature change will add screens (macro list, run log, trigger/action/constraint settings, later an editor). Without shared rules each screen picks its own theme, controls and spacing, and the app drifts into something slow to use and hard to read. Setting the rules now, before the first real screen beyond the `macro-engine` list, keeps every later screen consistent at no extra cost.

## What Changes

- Light and dark theme that follows the system setting.
- Fewest-steps rule: choices are shown inline where they fit, and longer lists use a combo box (type to filter, pick in one step) instead of a plain drop-down menu.
- One scrollable screen per parent object: all settings of a macro, trigger, action or constraint sit on that object's screen, grouped in sections, instead of being split across sub-screens or dialogs.
- Friendly tone and density modelled on MacroDroid: each trigger, action and constraint category has its own icon and color, labels use plain everyday words, and lists use roomy, card-style rows.
- Accessibility: every tappable control has a touch target of at least 48 x 48 dp, and every icon-only control or meaningful image has a content description.
- A written guide, `docs/ui-guide.md`, that later changes follow, and shared Compose components that put the rules into practice.
- The `macro-engine` list screen is moved onto the theme and components.

Depends on `macro-engine` (project scaffold and list screen).

## Capabilities

### New Capabilities
- `app-ui`: app-wide look and interaction rules that every screen must meet: theme, choice controls, per-object screen layout, category identity, and accessibility.

### Modified Capabilities
- None.

## Impact

- New theme and shared component package in the app module; no new dependencies beyond Material 3 Compose, which the scaffold already uses.
- New `docs/ui-guide.md`, referenced from `AGENTS.md`.
- Every later change that adds UI is bound by `app-ui` and should list its scenarios in its own verification.
