# Notes: src/test/resources/features/CustomerLogin/Configurations/Users/UserMachineSubscription.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## About the feature (top of the file, above the Background)

```text
Machine Subscription is accessed via long press on a User record in the list.
User must be searched first, then long pressed to open Action Menus bottom sheet.
Action Menus bottom sheet appears with "Machine Subscription" and "Unit Subscription" options.
Machine Subscription popup: "+" to add machines, delete icon per machine, Submit button, Close X button.
```

## Section "Positive - delete machines" - Scenario: Delete all machines from Machine Subscription and submit

Sat above the scenario.

```text
@emptysubmitblocked: deleting every machine leaves an EMPTY list, and the popup refuses to
submit one — the same app limit the two scenarios below carry. This scenario passed until
2026-10-11 only because deleteAll stopped early and left rows behind, so its Submit was never
actually empty. Now that the deletion completes, the limit shows.
```

## Section "Negative" - Scenario: Submit Select Machines bottom sheet without selecting any machine

Sat above the scenario.

```text
@emptysubmitblocked: the sheet will not submit an EMPTY selection — it stays open. Proved not
to be a missed tap: Submit was tried three times at the painted action bar AND at the button's
reported box, and the sheet never closed. Same app limit already recorded for the Operator and
User Subscription popups, which refuse a submit once their list has been emptied.
```
