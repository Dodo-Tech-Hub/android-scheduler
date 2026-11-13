# Implementation Plan: Rename App Scheduler

**Branch**: `010-rename-app-scheduler` | **Date**: 2026-11-08 | **Spec**: [spec.md](spec.md)

## Context

"Android Scheduler" appears in five places in the repo: `strings.xml` (`app_name`, used by the manifest label), a hard-coded `setContentTitle("Android Scheduler")` in `EngineService.kt`, `README.md` (title and logo alt), the "Name:" line in `AGENTS.md`, and nothing in tests or specs. `rootProject.name = "android-scheduler"` and the application id are identifiers, not display text.

## Goals / Non-Goals

**Goals:**
- One source of truth for the display name (`app_name`).

**Non-Goals:**
- Renaming identifiers, the repo or the package.

## Decisions

**1. Change `app_name` only, and make the engine notification read it.** `EngineService` uses `getString(R.string.app_name)` instead of a literal. Why: the literal is the one copy that would drift again. Alternative: edit the literal. Rejected: same bug next rename.

**2. Keep the application id and `rootProject.name`.** A new application id means a different app to Android: no in-place update, data and permissions lost, and the Pixel test install would need a manual uninstall. Cost of keeping it: the code package still says `androidscheduler`; nobody sees it.

**3. Docs.** README title and alt text, and the `AGENTS.md` "Name:" line, say "Scheduler". The `AGENTS.md` package-ID sentence stays as is.

## Security

- Entry points: none. Permissions and special access: none. Data stored or logged: none changed.

## Risks / Trade-offs

- ["Scheduler" is generic and may be indistinguishable in the launcher or in search] → accepted by the request; the icon carries recognition.
- [Old name left in a place missed by grep, such as a generated asset] → task 2.1 greps the repo and the built APK label.
- [Locale-specific resources override `app_name`] → none exist today; the check covers `res/values-*`.
