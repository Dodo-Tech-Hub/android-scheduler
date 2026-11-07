# Spec Delta

## MODIFIED Requirements

### Requirement: Create and open a macro
The macro list SHALL offer a way to create a new macro through the floating "+" button, and tapping a macro row SHALL open that macro on its own screen. The enabled switch and delete button on the row SHALL keep working without opening the macro.

#### Scenario: New macro
- **WHEN** the user taps the floating "+" button labelled "New macro"
- **THEN** an empty macro screen opens with a name field, and nothing is stored until the user saves

#### Scenario: Open existing macro
- **WHEN** the user taps the row of a macro named "Night mode"
- **THEN** the macro screen opens showing that macro's name, triggers, constraints and actions

#### Scenario: Switch does not open
- **WHEN** the user taps the enabled switch on a row
- **THEN** the macro turns on or off and the macro screen does not open
