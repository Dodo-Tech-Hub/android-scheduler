## MODIFIED Requirements

### Requirement: Settings screen per item
Each trigger, constraint and action SHALL open on its own screen that holds all of its settings, with a back button that returns to the macro screen with the changes kept in the draft, and a check button labelled "Done" at the top right that does the same, so the user can see where to confirm. The Day/Time trigger SHALL offer a time and seven weekday toggles. The Wi-Fi action SHALL offer its three modes.

#### Scenario: Day/Time settings
- **WHEN** the user opens a Day/Time trigger
- **THEN** the time and all seven weekdays are on one screen, and tapping a weekday toggles it

#### Scenario: Wi-Fi settings
- **WHEN** the user opens a Wi-Fi action
- **THEN** the modes "Turn on", "Turn off" and "Toggle" are visible and one tap selects a mode

#### Scenario: Confirm with the check button
- **WHEN** the user changes a setting on an item screen and taps the check button
- **THEN** the macro screen shows with the change kept in the draft and nothing stored until the macro is saved

#### Scenario: Check button visible and spoken
- **WHEN** an item screen is open
- **THEN** a check icon shows at the top right and TalkBack announces it as "Done"

#### Scenario: Check while invalid
- **WHEN** an item has a setting combination its type cannot run and the user taps the check button
- **THEN** the macro screen shows, the item is still marked invalid there, and the macro cannot be saved
