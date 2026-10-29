# macro-model Specification

## Purpose

Defines what a macro is and how it runs: triggers start it, constraints gate it, actions do the work. Also defines the extension points that let later changes add trigger, action and constraint types.

## Requirements

### Requirement: Macro structure
A macro SHALL have a unique id, a name, an enabled flag, at least one trigger, zero or more constraints, and an ordered list of zero or more actions.

#### Scenario: Macro without a trigger is rejected
- **WHEN** a macro is saved with no triggers
- **THEN** the save is refused with an error naming the missing trigger

#### Scenario: Macro with no actions is allowed
- **WHEN** a macro with one trigger and no actions is saved
- **THEN** the save succeeds and the macro can fire without effect

### Requirement: Triggers combine with OR
A macro SHALL run when any one of its triggers fires. Each firing SHALL start exactly one run.

#### Scenario: Either trigger starts the macro
- **WHEN** a macro has triggers A and B and trigger B fires
- **THEN** the macro runs once

#### Scenario: Disabled macro ignores triggers
- **WHEN** a disabled macro's trigger event occurs
- **THEN** no run starts and nothing is logged as a failure

### Requirement: Constraints combine with AND
Before running actions, the engine SHALL evaluate every constraint on the macro. Actions SHALL run only if all constraints pass.

#### Scenario: One constraint fails
- **WHEN** a macro has two constraints and one returns false at trigger time
- **THEN** no actions run and the run log records the macro as skipped by constraint

#### Scenario: No constraints
- **WHEN** a macro has no constraints and a trigger fires
- **THEN** actions run

### Requirement: Sequential actions with failure isolation
Actions SHALL run one at a time in list order. If an action fails, the engine SHALL record the failure and continue with the next action.

#### Scenario: Middle action fails
- **WHEN** a macro has actions 1, 2, 3 and action 2 throws an error
- **THEN** action 3 still runs and the run log records the failure of action 2 with its reason

#### Scenario: Missing permission
- **WHEN** an action needs a permission the user has not granted
- **THEN** the action is skipped, the failure is logged naming the permission, and the macro continues

### Requirement: Extension points for feature types
The engine SHALL allow a trigger, action or constraint type to be added by registering it under a stable type id, without changing engine code. Each type SHALL declare the permissions or special access it needs.

#### Scenario: New type is available
- **WHEN** a new action type is registered
- **THEN** macros can contain it, and it is saved and reloaded by type id

#### Scenario: Unknown type on load
- **WHEN** a stored macro references a type id that is not registered
- **THEN** the macro loads as disabled with a recorded error, and other macros load normally

### Requirement: Triggers listen only while armed
A trigger SHALL listen for its event only while its macro is enabled and the engine is running. Disabling a macro SHALL stop its triggers from listening.

#### Scenario: Disable stops listening
- **WHEN** a user disables a macro
- **THEN** its triggers stop listening and no further runs start

### Requirement: Trigger event data
A trigger firing SHALL pass the engine an event that names the trigger and may carry text details. Constraints and actions of that run SHALL be able to read the event.

#### Scenario: Event reaches actions
- **WHEN** a trigger fires with a detail such as a sender name
- **THEN** actions in that run can read that detail
