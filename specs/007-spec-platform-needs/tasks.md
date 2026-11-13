# Tasks: Spec Platform Needs

**Input**: [spec.md](spec.md)

## 1. Specs

- [x] 1.1 Add the Platform requirements delta to `day-time-trigger` and `wifi-action`; verify spec consistency check passes.
- [x] 1.2 Check each statement against the app: manifest permissions, `targetSdk = 28` in `app/build.gradle.kts`, no Accessibility service declared, no Shizuku or `WRITE_SECURE_SETTINGS` use; verify with the grep results noted below.

## Check notes

- Manifest permissions: FOREGROUND_SERVICE, RECEIVE_BOOT_COMPLETED, CHANGE_WIFI_STATE, ACCESS_WIFI_STATE; none exists only for Day/Time.
- `targetSdk = 28`, `minSdk = 26`.
