# Spec Delta

## ADDED Requirements

### Requirement: Platform requirements
The Day/Time trigger SHALL need no install-time permission, no Accessibility service and no ADB or Shizuku grant. Its only special access is "Alarms & reminders". At targetSdk 28 the system allows exact alarms without a user grant; a higher target would need the app to declare that access.

#### Scenario: Fresh install
- **WHEN** the app is installed and a Day/Time macro is enabled
- **THEN** no permission prompt and no Accessibility or ADB step is needed for the trigger to fire

#### Scenario: Exact alarms at the current target
- **WHEN** the app targets API 28 and a Day/Time macro is enabled on a device that has not granted "Alarms & reminders"
- **THEN** the trigger still schedules exact alarms and the system records the allow reason as compatibility
