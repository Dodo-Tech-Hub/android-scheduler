# Spec Delta

## Purpose

Lets a macro show a notification on this device with text the user writes, optionally including details of the event that started it.

## ADDED Requirements

### Requirement: Content
A Show notification action SHALL have an optional title and a required message. When the title is empty, the notification SHALL use the app name as its title. Both SHALL be saved and reloaded with the macro.

#### Scenario: Settings survive restart
- **WHEN** a macro with a Show notification action titled "Battery" with message "Low" is saved and the app restarts
- **THEN** the action still has title "Battery" and message "Low"

#### Scenario: Message required
- **WHEN** the user leaves the message empty
- **THEN** the editor shows a message asking for text and the macro cannot be saved

#### Scenario: Empty title
- **WHEN** the action has no title and runs
- **THEN** the notification title is the app name

### Requirement: Show on run
When the action runs and notifications are allowed, it SHALL post a notification with the title and message. Each run SHALL post a new notification and SHALL NOT remove earlier ones. Tapping the notification SHALL open the app and remove that notification.

#### Scenario: Two runs
- **WHEN** the macro runs twice
- **THEN** two notifications are listed

#### Scenario: Tap
- **WHEN** the user taps the notification
- **THEN** the app opens and the notification is removed

### Requirement: Own channel
Notifications from this action SHALL use their own channel named "Macro notifications", separate from the engine's persistent notification, so the user can silence one without the other.

#### Scenario: Channel visible in settings
- **WHEN** the user opens the app's notification settings after the action has run
- **THEN** "Macro notifications" is listed as its own channel

### Requirement: Permission needed
The action SHALL declare the Notifications permission as needed. When notifications are not allowed for the app, the action SHALL fail with the reason "notifications are off", the run log SHALL record it, and the macro's next action SHALL run.

#### Scenario: Notifications off
- **WHEN** notifications are blocked for the app and the macro runs
- **THEN** the run log records the action as failed with the reason "notifications are off" and the next action runs

#### Scenario: Request on enable
- **WHEN** notifications are not allowed and the user enables a macro with this action
- **THEN** the request for the Notifications permission starts, as defined by the permissions screen

### Requirement: Log holds no message text
The run log SHALL NOT record the title or the message, including any event details substituted into them.

#### Scenario: Log content
- **WHEN** a notification with message "Battery is {level}%" is posted at level 19
- **THEN** the run log entry contains no "19" and no part of the message

### Requirement: Platform requirements
The action SHALL need the Notifications permission (Android 13+ `POST_NOTIFICATIONS`, declared by the permissions screen), no Accessibility service, no ADB or Shizuku grant and no old targetSdk.

#### Scenario: No extra setup
- **WHEN** notifications are allowed and a macro with this action is enabled
- **THEN** no Accessibility, ADB or Shizuku step is asked for
