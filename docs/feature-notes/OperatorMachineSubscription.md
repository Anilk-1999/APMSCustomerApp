# Notes: src/test/resources/features/CustomerLogin/Configurations/Operators/OperatorMachineSubscription.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## About the feature (top of the file, above the Background)

```text
Machine Subscription is accessed via long press on an Operator record in the list.
Operator must be searched first, then long pressed to open Action Menus bottom sheet.
Action Menus bottom sheet appears with "Machine Subscription" option.
Machine Subscription popup: "+" to add machines, delete icon per machine, Submit button, Close X button.
```

## Section "Positive - delete machines" - Scenario: Delete all machines from Operator Machine Subscription and submit

Sat above the scenario.

```text
An Operator keeps at least one machine: Submit with an emptied list sends POST operator-mc-sub/<id>/ and the
backend answers 422 "List should have at least 1 item after validation, not 0" (body.machine_ids). The popup
stays open and the saved machines are untouched (logcat, 2026-10-28). The app shows no message for it.
```

## Section "Negative" - Scenario: Submit Select Machines bottom sheet without selecting any machine

Sat above the scenario.

```text
Build 1.0.21 disables the sheet's Submit until a machine is ticked (its Button reads enabled=false, and true
once one is ticked; probed 2026-10-28), so an empty selection cannot be submitted: the sheet is closed instead.
```
