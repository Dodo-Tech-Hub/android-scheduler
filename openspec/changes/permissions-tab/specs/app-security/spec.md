# Spec Delta

## MODIFIED Requirements

### Requirement: Access requested only when needed
The app SHALL request a dangerous permission or special access only when the user enables a macro that needs it, or when the user taps "Allow" for that permission on the Permissions tab. The app SHALL NOT request it at install, first launch or onboarding.

#### Scenario: Fresh install
- **WHEN** the app is installed and opened for the first time with no macros enabled
- **THEN** no permission or special access prompt appears

#### Scenario: Enabling a macro that needs it
- **WHEN** the user turns on a macro that needs a permission that is not allowed
- **THEN** the request for that permission starts

#### Scenario: Tapping Allow
- **WHEN** the user taps "Allow" on a row of the Permissions tab
- **THEN** the request for that permission starts, and no other permission is requested
