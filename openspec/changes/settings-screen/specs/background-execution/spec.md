## MODIFIED Requirements

### Requirement: Restart after boot
After the device finishes booting, the app SHALL restart the service if at least one macro is enabled and the "Start after reboot" setting is on.

#### Scenario: Reboot with enabled macro
- **WHEN** the device reboots with one macro enabled and "Start after reboot" on
- **THEN** the service is running after boot without the user opening the app

#### Scenario: Reboot with nothing enabled
- **WHEN** the device reboots and no macro is enabled
- **THEN** the service is not started

#### Scenario: Start after reboot off
- **WHEN** the device reboots with one macro enabled and "Start after reboot" off
- **THEN** the service is not started until the user opens the app
