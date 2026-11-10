# Spec Delta

## ADDED Requirements

### Requirement: Event details in action text
Action settings that hold free text and say so (such as a notification message or an SMS message) SHALL replace each `{name}` with the value of the event detail called `name`. A `{name}` with no matching detail SHALL be left as typed. Substituted text SHALL be used only in the action's effect and SHALL NOT be written to the run log.

#### Scenario: Detail filled in
- **WHEN** a trigger fires with the detail `level` = `19` and an action text reads "Battery is {level}%"
- **THEN** the action uses "Battery is 19%"

#### Scenario: Unknown name
- **WHEN** an action text reads "Hello {nobody}" and the event has no detail `nobody`
- **THEN** the action uses "Hello {nobody}"

#### Scenario: Text without placeholders
- **WHEN** an action text has no braces
- **THEN** the action uses it unchanged
