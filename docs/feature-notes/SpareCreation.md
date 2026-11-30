# Notes: src/test/resources/features/CustomerLogin/Configurations/Spares/SpareCreation.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## Section "Negative" - Scenario Outline: Current Stock "<stock>" is refused as not a valid number

Sat above the scenario.

```text
The number keypad has a minus key and a decimal point, so both of these can be typed by a user.
```

## Section "Boundary values (BVA)" - Scenario: Name stops at 50 characters, Description at 250, and a 20-character Code is saved with them

Sat above the scenario.

```text
The Spare Code field takes 50 characters, but the save refuses more than 20 ("Spare code must not exceed 20
characters"). The saved limit is 20; the field's own cap is the app defect below (docs/SPARE_DEFECTS.md).
```
