## MODIFIED Requirements

### Requirement: Category identity
Each trigger, action and constraint category SHALL have its own icon and color, shown wherever an item of that category appears in a list and on the button that adds an item of that category. When a kind has 4 or fewer types, the add buttons SHALL be laid out in two equal-width columns.

#### Scenario: Same category, same look
- **WHEN** a Day/Time trigger appears in the macro list and in the macro screen
- **THEN** it shows the same icon and color in both places

#### Scenario: Add button shows the category icon
- **WHEN** the macro screen offers "Wi-Fi" as an action to add
- **THEN** its button shows the Wi-Fi action's category icon next to the label and is still announced as "Add action Wi-Fi"

#### Scenario: Two columns
- **WHEN** a kind offers three types to add
- **THEN** the first two buttons share a row with equal widths and the third sits alone below, at the same width as one column

#### Scenario: Many types
- **WHEN** a kind offers more than 4 types
- **THEN** the types are chosen from the existing dropdown, not from buttons
