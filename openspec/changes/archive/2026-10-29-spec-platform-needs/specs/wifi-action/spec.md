# Spec Delta

## ADDED Requirements

### Requirement: Platform requirements
The Wi-Fi action SHALL need the install-time permissions CHANGE_WIFI_STATE and ACCESS_WIFI_STATE, no Accessibility service and no ADB or Shizuku grant. It SHALL rely on the app targeting API 28, because later targets make the system ignore the call that changes Wi-Fi.

#### Scenario: Manifest
- **WHEN** the manifest is read
- **THEN** it declares CHANGE_WIFI_STATE and ACCESS_WIFI_STATE and the app's targetSdk is 28

#### Scenario: No extra setup
- **WHEN** a user enables a macro with a Wi-Fi action
- **THEN** no Accessibility, ADB or Shizuku step is asked for
