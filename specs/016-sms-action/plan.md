# Implementation Plan: SMS Action

**Branch**: `016-sms-action` | **Date**: 2026-11-08 | **Spec**: [spec.md](spec.md)

## Context

- Same action pattern as `WifiAction`: pure class + Android seam + `fromConfig` + editor. Runner checks `permissions` first and logs "missing permission"; `ActionFailure` carries fixed reasons only.
- `013-permissions-tab` supplies the catalog (`Runtime` entries) and request-on-enable; `015-notification-action` supplies `fillPlaceholders`.
- `SmsManager.sendMultipartTextMessage` with one `sentIntent` per part reports a result code per part through a `PendingIntent`.

## Goals / Non-Goals

**Goals:**
- A silent background send with a real "sent" result.
- No sensitive content in logs.

**Non-Goals:**
- Delivery reports, SIM picker, MMS, other chat apps, rate limiting.

## Decisions

**1. `SmsAction(number, message, sms)`** with `SmsSender.send(number, text): SendResult` (suspend), `SendResult` = `Sent` or a failure enum (`NO_SERVICE`, `RADIO_OFF`, `GENERIC`). `run` fills placeholders, calls the sender under `withTimeoutOrNull(30_000)`, maps results to fixed `ActionFailure` reasons. `permissions = setOf(Manifest.permission.SEND_SMS)`.

**2. `AndroidSms`**: `SmsManager` (system service on Android 12+, `getDefault()` below), `divideMessage` then `sendMultipartTextMessage` with one `PendingIntent` per part, built through the existing `pendingBroadcast` helper (explicit, immutable, unique request code per part; the send id travels as an extra). The target is `SmsSentReceiver`, a non-exported manifest receiver, because the helper only builds explicit intents and an explicit intent cannot reach a dynamically registered receiver. The receiver hands each part's result code to `AndroidSms`, which keeps an in-memory map from send id to a `CompletableDeferred`; when all parts have reported, the first non-OK code wins (`RESULT_ERROR_NO_SERVICE`, `RESULT_ERROR_RADIO_OFF`, anything else generic). The map entry is removed when the send finishes or is cancelled by the timeout. A `RuntimeException` from the send call (permission revoked, number refused) is a generic failure.

**3. Catalog entry** registered in `App.kt`: id `android.permission.SEND_SMS`, label "Send text messages", reason "Lets macros send text messages", `Runtime`. The permission row, request on enable and app-settings fallback come from `013-permissions-tab`; no new screen code.

**4. Validation** in the editor: number must match digits with optional `+`, spaces, dashes, parentheses and at least 3 digits; message non-blank. The number is stored as typed and passed to `SmsManager` with spaces and dashes stripped.

**5. Editor** copy: hint for placeholders, note "Your carrier may charge for each text." `categoryOf("sms") = Telephony`.

**6. Not building a limiter.** Android already warns and asks the user when an app sends many texts quickly. A flapping trigger could still send repeatedly; the cost note is the guard for now.

**7. Long texts need `READ_PHONE_STATE`; without it the text is limited.** Found on the Pixel: `SmsManager.divideMessage` calls `TelephonyManager.getGroupIdLevel1`, which the system refuses without `READ_PHONE_STATE` (`SecurityException: getGroupIdLevel1`). So the catalog gets a second runtime entry, "Read phone state" (reason: needed to send long text messages), and `AndroidSms` checks it at send time: allowed means the normal multipart path; not allowed means the text first goes through `limitToOneText` (first 70 UTF-16 characters, never cutting a surrogate pair; 70 is the single-text size of the widest encoding) and then the same path with one part. The action does not declare the permission as needed, so a missing grant limits the text instead of failing the run. Request is from the Permissions tab only (not on enable). Alternative: split the text ourselves in 67-character parts; rejected by the user in favour of the permission. Trade-off: without the grant, a plain 160-character text is also cut to 70.

## Security

- Entry points: one non-exported manifest receiver (`SmsSentReceiver`), reached only through the app's own explicit, immutable `PendingIntent`s. No exported component or intent filter added.
- Permissions and special access: `READ_PHONE_STATE` (dangerous, runtime, read-only phone state; used only so the system's text splitter works; requested only from the Permissions tab). `SEND_SMS` (dangerous, runtime, never requested at install or launch; requested on enable and from the Permissions tab). Hard-restricted for sideloaded installs on Android 13+; the tab already shows the "Allow restricted settings" hint.
- Data stored or logged: number and message live in the macro config (user data, in app-private storage). The run log gets only fixed reasons; number, text and substituted details are never logged, which an existing-style log-content test enforces.

## Risks / Trade-offs

- [Sideloaded Android 13+ may give no permission dialog until restricted settings are allowed] → hint on the tab; device check.
- [Sent callback never arrives (some ROMs, airplane mode)] → 30 s timeout with a fixed reason; the pending map entry is removed either way.
- [Dual-SIM phones use the system default SIM] → documented non-goal; SIM choice can be added later.
- [Unintended SMS cost through a repeating trigger] → cost note in the editor, edge-triggered battery trigger, system "sending many messages" warning. No app-level limiter.
- [A macro text containing a real `{level}` meant literally] → rare; unknown names stay as typed, known names always fill.
