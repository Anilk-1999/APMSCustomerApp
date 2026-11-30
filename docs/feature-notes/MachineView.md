# Notes: src/test/resources/features/CustomerLogin/Configurations/Machines/MachineView.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## About the feature (top of the file, above the Background)

```text
Open the View Machine screen by TAPPING a Machine record. All fields are read-only.
Read-only: Machine ID (#MCA), Name, Location, Code, Brand, Type, License Type, IoT Device Type.
A "Duplicate" button is present (no Save). Back arrow returns with NO Confirmation Alert.
```

## Section "Data accuracy" - Scenario: Verify View Machine screen shows updated data after an update

Sat above the line `When User clicks search close X button`.

```text
After the rename, the list is still filtered by the OLD name (no record shown) — close that
search, then search again with the NEW/latest updated name before opening the record.
```
