# Notes: src/test/resources/features/CustomerLogin/Configurations/Machines/MachineProductSetupTypeSubscription.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## About the feature (top of the file, above the Background)

```text
Long-press a Machine -> "Action Menus" -> "Product Setup Type Subscription" -> full screen
("Add Product Setup Type"). Add via "+" -> "Select Product Setup Type" bottom sheet; delete via
per-row trash icon; Submit saves; Back exits. Same structure as the Operator/User subscriptions,
PLUS the unique timer flow: tap a subscribed row -> "Edit Product Setup Timer" popup -> tap each
timer field -> "Select Duration" drum picker -> Save -> Save.
```

## Section "Edge cases" - Scenario: Verify Add Product Setup Type screen UI elements

Sat above the scenario.

```text
NOTE: "Rapid delete icon clicks should remove only once" removed — the app has no delete debounce,
so two fast taps legitimately remove two rows. Same decision as the User/Operator subscriptions.
```
