# Notes: src/test/resources/features/CustomerLogin/Configurations/HealthParameters/HealthParameterUpdate.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## Section "Edge cases" - Scenario: Switching the stop trigger on in Edit starts Trigger to HMI at its default 05

Sat above the scenario.

```text
APP DIFFERS FROM THE DEFAULT: the reminder starts with Mon, User Notification 05, Hrs 12 and Trigger to HMI 05
(user, 2026-10-19), but in Edit of a record saved without a stop trigger, switching it on shows Trigger to HMI 15.
```
