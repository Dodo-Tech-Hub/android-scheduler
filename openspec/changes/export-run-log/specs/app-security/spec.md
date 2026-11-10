## MODIFIED Requirements

### Requirement: No event content in the run log
The run log, its export file and any logcat mirror of it SHALL record the macro name, the trigger, constraint and action type names, the outcome and a failure reason, and SHALL NOT record text content carried by events, such as message bodies, notification text, phone numbers or sender details.

#### Scenario: Run with event details
- **WHEN** a macro runs from an event carrying a sender name and message text
- **THEN** the run log entry contains neither the sender name nor the message text

#### Scenario: Export after such a run
- **WHEN** the log is exported after that run
- **THEN** the export file contains neither the sender name nor the message text

#### Scenario: Debug mirror after such a run
- **WHEN** the same run happens in a debuggable build
- **THEN** the logcat line contains neither the sender name nor the message text
