# Notes: src/test/resources/features/CustomerLogin/Configurations/Machines/MachineReasonSubscription.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## About the feature (top of the file, above the Background)

```text
Long-press a Machine -> "Action Menus" -> "Reason Subscription" -> full screen ("Add Reason").
Add via "+" -> "Select Reason" bottom sheet; delete via per-row trash icon; Submit saves; Back
exits. Same structure as the Product Setup Type subscription, PLUS the unique per-row edit:
tap a subscribed reason -> "Edit Reason Timeout" popup (5 toggles + Scrap Entry Timer picker +
inline hour/min/sec drum picker) -> Save / Close.
```

## Section "Edge cases" - Scenario: Verify Add Reason screen UI elements

Sat above the scenario.

```text
NOTE: "Rapid delete icon clicks should remove only once" removed — the app has no delete debounce,
so two fast taps legitimately remove two rows. Same decision as the User/Operator/PSType subscriptions.
```
