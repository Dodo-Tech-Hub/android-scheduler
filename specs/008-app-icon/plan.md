# Implementation Plan: App Icon

**Branch**: `008-app-icon` | **Date**: 2026-10-30 | **Spec**: [spec.md](spec.md)

## Context

- A draft of the launcher icon already exists in the working tree (uncommitted): `docs/icon.svg`, `res/drawable/ic_launcher_foreground.xml`, `res/mipmap-anydpi/ic_launcher.xml`, `res/values/ic_launcher_background.xml`, and `android:icon` in the manifest. The red dotted circle seen in previews was only drawn in scratch preview files, never in these sources.
- The same working tree also holds unrelated uncommitted work for `009-main-screen-tabs`.
- minSdk 26, so every supported device has adaptive icons. targetSdk 28 does not limit adaptive or themed icons; the launcher reads them from resources.
- `EngineService` sets `android.R.drawable.ic_popup_reminder` as the notification small icon.

## Goals / Non-Goals

**Goals:**
- One vector master (`docs/icon.svg`) that every other asset follows.
- All Android icons as vector drawables: no per-density PNGs in `res/`.

**Non-Goals:**
- Custom splash screen. Android 12+ already shows the launcher icon on the window background at launch; no splash API work.
- Round icon (`android:roundIcon`): adaptive icons cover every mask.
- Play Store feature graphic or screenshots: the app is not on Google Play.

## Decisions

- **Adaptive icon in `mipmap-anydpi` only.** minSdk 26 means no legacy PNG fallback is needed. Alternative: Android Studio Image Asset output with PNGs per density, rejected as redundant files.
- **Monochrome layer reuses the foreground drawable.** The foreground is a single color on transparent, with the gear hole cut out by an even-odd fill, so `<monochrome android:drawable="@drawable/ic_launcher_foreground"/>` gives the launcher the right alpha mask. No extra file. Alternative: a separate monochrome vector, only needed if the foreground ever gains a second color.
- **Notification icon is a separate 24dp vector.** Status-bar icons are drawn from alpha only and at 24dp, so the launcher foreground (108dp viewport, 66dp safe zone) would render tiny. `ic_notification.xml` reuses the same path data, scaled to fill the 24dp viewport, with the gear simplified to a ring with a hole if the teeth blur at that size on the Pixel.
- **512px PNG rendered from the SVG master and committed.** Rendered on macOS with `qlmanage -t -s 512 -o docs docs/icon.svg` then renamed to `docs/icon-512.png`; the command goes into `docs/RELEASING.md`. ImageMagick's built-in SVG renderer was tried and draws nested transforms wrong, so it is not used. Alternative: generate in CI, rejected as extra tooling for a file that changes rarely.
- **README logo uses `docs/icon.svg`.** GitHub renders SVG in README; one `<img>` with a fixed width keeps it small.

## Risks / Trade-offs

- [Vector and SVG master drift apart] → The vector drawable header names `docs/icon.svg` as master; any design change edits both in the same commit.
- [Gear unreadable in the 24dp status-bar icon] → Check on the Pixel; simplify the gear in `ic_notification.xml` only.
- [PNG export depends on macOS `qlmanage`] → Acceptable: the PNG is committed, and any SVG renderer can redo it.

## Security

- No new entry points: no new or changed exported components or intent filters.
- No new permissions or special access.
- No data stored or logged. Changes are resource files, one icon reference in `EngineService`, and docs.

## Migration Plan

Install over the existing debug build; the launcher picks up the new icon. Rollback is reverting the commit.
