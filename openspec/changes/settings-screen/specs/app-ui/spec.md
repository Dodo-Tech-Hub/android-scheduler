## MODIFIED Requirements

### Requirement: Light and dark theme
The app SHALL show the theme chosen in the theme setting: in Auto, a light theme when the system is in light mode and a dark theme when the system is in dark mode; in Light or Dark, that theme whatever the system says. It SHALL switch without a restart when the setting or, in Auto, the system changes. All text and icons SHALL stay readable in both themes.

#### Scenario: System switches to dark
- **WHEN** the theme is Auto, the app is open and the user turns on system dark mode
- **THEN** the app redraws in the dark theme without restarting and without losing what is on screen

#### Scenario: Fixed mode ignores the system
- **WHEN** the theme is Light and the user turns on system dark mode
- **THEN** the app stays in the light theme

#### Scenario: Readable in both themes
- **WHEN** any screen is shown in light or dark theme
- **THEN** body text meets a contrast ratio of at least 4.5:1 against its background
