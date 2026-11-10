# Spec Delta

## Purpose

Lets a macro send a text message (SMS) to a phone number, with text the user writes and optional event details, and tells the user plainly when it could not be sent.

## ADDED Requirements

### Requirement: Content
A Send SMS action SHALL have a required phone number and a required message. The number MAY contain digits, spaces, dashes, parentheses and a leading plus, with at least 3 digits. Both SHALL be saved and reloaded with the macro.

#### Scenario: Settings survive restart
- **WHEN** a macro with a Send SMS action to "+84 90 123 4567" with message "On my way" is saved and the app restarts
- **THEN** the action still has that number and message

#### Scenario: Invalid number
- **WHEN** the user enters a number with letters or fewer than 3 digits
- **THEN** the editor shows a message asking for a valid phone number and the macro cannot be saved

#### Scenario: Message required
- **WHEN** the user leaves the message empty
- **THEN** the editor shows a message asking for text and the macro cannot be saved

### Requirement: Send and confirm
When the action runs and the Send text messages permission is allowed, it SHALL send the message to the number using the device's default SIM. The action SHALL succeed only after the system reports every part as sent. If this does not happen within 30 seconds, the action SHALL fail with a timeout reason.

#### Scenario: Short message
- **WHEN** a macro sends "On my way" and the system reports it sent
- **THEN** the action succeeds and the recipient receives the text

#### Scenario: Timeout
- **WHEN** the system has not reported every part as sent after 30 seconds
- **THEN** the run log records the action as failed with a timeout reason

### Requirement: Long text
When the Read phone state permission is allowed, a message too long for one text SHALL be sent as several parts. When it is not allowed, the text SHALL be cut to its first 70 characters before sending, so it goes as one text.

#### Scenario: Long message with phone state allowed
- **WHEN** the message is longer than one text and Read phone state is allowed
- **THEN** it is sent in parts and the action succeeds only after all parts are reported sent

#### Scenario: Long message without phone state
- **WHEN** the message is longer than 70 characters and Read phone state is not allowed
- **THEN** only the first 70 characters are sent as one text and the action does not fail with a permission error

### Requirement: Event details in the message
The message SHALL support `{name}` placeholders filled from the event's details, as the macro model defines.

#### Scenario: Battery level in text
- **WHEN** a Battery level trigger fires at 19% and the message reads "Battery is {level}%"
- **THEN** the text sent reads "Battery is 19%"

### Requirement: Failures
When sending fails, the action SHALL fail with one of these fixed reasons, and the macro's next action SHALL run: "no mobile service", "radio is off", "SMS could not be sent", "SMS timed out". The run log SHALL NOT record the number, the message or any substituted event detail.

#### Scenario: No service
- **WHEN** the system reports no service and the macro runs
- **THEN** the run log records the action as failed with the reason "no mobile service" and the next action runs

#### Scenario: Log content
- **WHEN** an SMS to "+84 90 123 4567" with message "Battery is 19%" fails
- **THEN** the run log entry contains neither the number nor any part of the message

### Requirement: Permission needed
The action SHALL declare the Send text messages permission as needed. When it is not allowed, the action SHALL NOT send anything and the run log SHALL record "missing permission". The Permissions tab SHALL list "Send text messages" with its status and "Allow" button, and enabling a macro with this action while it is not allowed SHALL start the request.

#### Scenario: Not allowed
- **WHEN** the permission is denied and the macro runs
- **THEN** no SMS is sent and the run log records the action as failed with "missing permission"

#### Scenario: Request on enable
- **WHEN** the permission is not allowed and the user enables a macro with this action
- **THEN** the request for Send text messages starts

#### Scenario: Row on the tab
- **WHEN** the user opens the Permissions tab
- **THEN** a "Send text messages" row shows "Allowed" or "Not allowed"

### Requirement: Read phone state for long texts
The Permissions tab SHALL list "Read phone state" with the reason that it is needed to send text messages longer than one text, its status and an "Allow" button. The action SHALL NOT declare this permission as needed: its absence limits the text, it does not stop the send. The editor's message field SHALL state the 70-character limit that applies without it.

#### Scenario: Row on the tab
- **WHEN** the user opens the Permissions tab
- **THEN** a "Read phone state" row shows "Allowed" or "Not allowed" and says it is needed for long text messages

#### Scenario: Editor note
- **WHEN** the user opens a Send SMS action
- **THEN** a note says that without the Read phone state permission only the first 70 characters are sent

#### Scenario: Not requested at install
- **WHEN** the app is installed and opened with no Send SMS macro enabled
- **THEN** no Read phone state prompt appears

### Requirement: Cost notice
The action's editor SHALL show a note that the carrier may charge for each text sent.

#### Scenario: Note visible
- **WHEN** the user opens a Send SMS action
- **THEN** a note about carrier charges is visible

### Requirement: Platform requirements
The action SHALL need the runtime permission SEND_SMS, and uses the runtime permission READ_PHONE_STATE for texts of several parts. SEND_SMS on sideloaded Android 13+ may first need "Allow restricted settings" for the app. It SHALL need no Accessibility service, no ADB or Shizuku grant and no old targetSdk. The permission SHALL NOT be requested at install or first launch.

#### Scenario: Fresh install
- **WHEN** the app is installed and opened with no Send SMS macro enabled
- **THEN** no SMS permission prompt appears

#### Scenario: Manifest
- **WHEN** the manifest is read
- **THEN** it declares SEND_SMS and READ_PHONE_STATE
