# Notes: src/test/resources/features/CustomerLogin/Configurations/Operators/OperatorView.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## Section "Mandatory field visibility" - Scenario: Verify all mandatory fields are visible in View Operator screen

Sat above the line `When User clicks back arrow in View Operator screen`.

```text
Status is deliberately NOT checked here. MEASURED on the live View Operator screen
(target/ids/operators-03-view-popup.xml): the words Active and Inactive appear nowhere on
it, and the only "Status" in the tree is the Android status bar. Status is shown in the
LIST only - the product owner confirmed there is no status flow on any screen - so
asserting it here would be asserting a control the app is not meant to have.
```
