# Tasks

## 1. Action

- [x] 1.1 Add `SmsSender`, `SendResult` and `SmsAction` (config, placeholder fill, 30 s timeout, fixed failure reasons, `SEND_SMS` permission id). Verify `SmsActionTest` with a fake sender: success, each failure reason, timeout, text filled from event, config round trip, and a log-content check that neither number nor message reaches the run log.
- [x] 1.2 Add `AndroidSms` (default `SmsManager`, multipart send, per-part `PendingIntent`s to `SmsSentReceiver`, pending map removed on finish or cancel, manifest receiver). Verify the result-combining logic with a unit test over part result lists (all OK, one error of each kind); the timeout is covered by `SmsActionTest`.

## 2. Editor and registration

- [x] 2.1 Add `smsEditor()` (number field, message field, placeholder hint, carrier-cost note, validation, summary). Verify `SmsEditorTest`: valid and invalid numbers (letters, 2 digits, `+84 90-123 (4567)`), empty message, summary, config round trip.
- [x] 2.2 Declare `SEND_SMS` in the manifest; register the action, editor and the "Send text messages" catalog entry in `App.kt`; add `"sms" -> Category.Telephony` to `categoryOf`. Verify `CategoryTest`, `EditorRegistryTest`, a catalog test that the entry appears, and `./gradlew testDebugUnitTest assembleDebug` pass.

## 3. Specs ordering

- [ ] 3.1 After `permissions-tab` is archived, add `specs/permissions-screen/spec.md` here with a MODIFIED "Permission list and status" naming the "Send text messages" row. Verify `openspec validate sms-action`.

## 4. Device checks (Pixel 8 Pro)

- [x] 4.1 Fresh install: no SMS prompt at launch. Enable a macro with Send SMS: the request starts; if no dialog appears, allow restricted settings in App info and retry. Note which was needed. Result: no SMS prompt at launch; request started on enable. App installed over adb, which is exempt from restricted settings, so the dialog appeared with no extra step (a sideloaded install may still need it).
- [x] 4.2 Run the macro to your own second number: text arrives, run log shows "Ran". Send a message over 160 characters: arrives as one joined message. Check the log holds no number or text. Result: text arrived with the run log showing "Ran"; a 204-character text arrived joined once Read phone state was allowed (before that it failed with SecurityException: getGroupIdLevel1, fixed in 5.1-5.3); the run log entries hold no number or text.
- [ ] 4.3 Airplane mode on: run log shows a fixed failure reason and the next action still runs. Deny the permission: "missing permission" in the log and nothing is sent. Note results in this file.

## 5. Long texts (found by device check 4.2)

- [x] 5.1 Add `SmsAction.limitToOneText` (first 70 characters, no cut surrogate pair) and use it in `AndroidSms` when `READ_PHONE_STATE` is not granted. Verify `SmsActionTest`: short text unchanged, 71 characters cut to 70, a pair at the boundary is not split, empty text.
- [x] 5.2 Declare `READ_PHONE_STATE` in the manifest; register a "Read phone state" catalog entry in `App.kt` (runtime, reason: needed for long text messages); add the 70-character note to the message field in `smsEditor`. Verify `SmsEditorTest`/catalog test and `./gradlew testDebugUnitTest assembleDebug`.
- [x] 5.3 Pixel: with Read phone state not allowed, a long message sends its first 70 characters and the run log shows "Ran"; after Allow, the long message arrives complete as one joined message. Note results here. Result: Pixel, 204-character text. Read phone state off: first text cut at 70 characters ("...TEST long me"), run log "Ran". Read phone state on: full text ending "END" arrived as one joined message, run log "Ran".

## Workflow follow-up

- Apply after `permissions-tab` and `notification-action`. Verify with `/opsx:verify`, then archive with `/opsx:archive`. Facebook Messenger is not part of this change.
