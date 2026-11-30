# Notes: src/test/resources/features/CustomerLogin/Configurations/RawMaterials/RawMaterialUpdate.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## About the feature (top of the file, above the Background)

```text
Read off the live screens on 2026-10-09 (build 1.0.20/35):

  Edit sits behind a RIGHT-TO-LEFT SWIPE on a row, which reveals rawMaterialCard_editBtn_null
  and rawMaterialCard_deleteBtn_null (renamed rawWidget_editBtn_ / rawWidget_deleteBtn_ in app
  v1.0.21 and APMS__07, matched by prefix). Both ids end in the literal string "null" instead of the
  record's id, so the buttons cannot be tied to a row by id — only one row's buttons are
  revealed at a time, which is what makes them usable at all. Raised with the dev team.

  The Edit popup is titled "Edit Raw Material", carries the same field ids as Add, and its
  action button reads SAVE rather than Submit. The UOM control keeps its selection in its own
  label: "UOM *\nKilo grams".

  ONE record is created at the start and reused by every scenario here; a scenario that
  renames it stores the new name, so the next one still finds it. Scenarios that would leave
  the record unfindable get a throwaway record of their own.

  Duplicate names are allowed by design, so renaming onto an existing name must SAVE.
```

## Section "Positive" - Scenario: The unit of measure cannot be changed once the record exists

Sat above the scenario.

```text
The unit of measure is fixed once a Raw Material exists: the Edit form shows it but its
dropdown does not open. Proved on the device — no tap anywhere on the control opens the
options sheet — and confirmed as intended by the product owner.
```

## Section "Positive" - Scenario: Rename a Raw Material to the maximum 50 characters

Sat above the scenario.

```text
Its own record: a 50-character name makes the shared record hard to find again.
```

## Section "Positive" - Scenario: Rename a Raw Material onto a name that already exists

Sat above the scenario.

```text
TWO records of its own. Duplicates are allowed, so renaming anything onto the SHARED
record's name would leave two rows reading alike for the rest of the run, and every later
scenario that expects to find one record would fail — correctly.
```

## Section "Edge cases" - Scenario: Rapid Save clicks update the Raw Material only once

Sat above the line `And Raw Materials count should be unchanged`.

```text
Counted with the search CLOSED: a rename leaves the box holding the old name, so the list
is filtered to nothing and the badge reads 0 while the record is perfectly fine.
```
