# Implementation Plan: Add Button Icons

**Branch**: `011-add-button-icons` | **Date**: 2026-11-08 | **Spec**: [spec.md](spec.md)

## Context

- `TypePicker` (`ui/MacroScreens.kt`) shows every type as an `OutlinedButton` in a `FlowRow` when a kind has `MAX_INLINE_SINGLE` (4) or fewer types, else a `ComboBox`. Today: triggers 2 types, actions 3, constraints 0.
- Item rows already use `CategoryIcon(categoryOf(typeId), size 32 dp)`, which tints with the category color per theme and hides itself from TalkBack.
- Each button has `contentDescription = "Add <noun> <label>"`, used by an existing test (`Add action Wi-Fi`).
- Layout check at 411 dp phone width: section content is about 340 dp, so two columns give about 165 dp per button (icon plus a label of about 120 dp), three would give about 105 dp.

## Goals / Non-Goals

**Goals:**
- Icon on every add button, in a tidy grid.

**Non-Goals:**
- Icons in the dropdown; new icons; changing types.

## Decisions

**1. Icon from the existing category.** The button content is `CategoryIcon(categoryOf(t.typeId), Modifier.size(24.dp))`, a 8 dp gap, then the label `Text` (up to 2 lines). Why: one source for icon and color; a new type that registers in `categoryOf` gets its button icon for free. Alternative: a new icon field on `ItemEditor`. Rejected: duplicates `categoryOf`.

**2. Two columns by chunking, not `FlowRow`.** `types.chunked(2)` renders a `Row` per pair; each cell is `Modifier.weight(1f)`; an odd last row gets an empty `Spacer(weight(1f))` for the missing cell. Why: a `FlowRow` weight gives a lone last button the whole row; chunking keeps it at one column and avoids the experimental layout API. Rows use `IntrinsicSize.Min` height so a two-line label makes both buttons in the row equal height.

**3. Keep behavior, description and height.** Click and `contentDescription` are unchanged; `heightIn(min = 48.dp)`. The icon is decorative.

**4. Dropdown path untouched.** Above 4 types the `ComboBox` stays as is.

## Security

- Entry points: none new. No exported component, intent filter or manifest change.
- Permissions and special access: none.
- Data stored or logged: none. A layout change only.

## Risks / Trade-offs

- [Long labels may wrap to two lines or look cramped in a narrow window such as split-screen] → two-line labels are allowed and rows equalize height; verify on the Pixel in both themes, and with the largest font size.
- [Two columns assume a phone-width screen] → on a wide screen the buttons just get wider; acceptable for now.
- [A third column would fit more types at once] → rejected: it is cramped at phone width and the dropdown takes over above 4 types anyway.
