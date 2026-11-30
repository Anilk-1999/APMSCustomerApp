# Notes: src/test/resources/features/CustomerLogin/Configurations/Spares/SpareStockUpdate.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## Section "Negative" - Scenario Outline: New Update Stock "<stock>" is refused as not a valid number

Sat above the scenario.

```text
The number keypad has a minus key and a decimal point, so both of these can be typed by a user.
```

## Section "Boundary values (BVA)" - Scenario: Remarks of 51 characters are refused and keep the stock as it was

Sat above the scenario.

```text
Remarks counts "(n/250)" but Save refuses more than 50 characters ("Maximum 50 characters allowed"). The saved
limit is 50; the field's own cap is the app defect below (docs/SPARE_DEFECTS.md).
```
