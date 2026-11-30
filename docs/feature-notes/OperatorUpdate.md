# Notes: src/test/resources/features/CustomerLogin/Configurations/Operators/OperatorUpdate.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## Section "Navigation - search, swipe and Edit" - Scenario: Search and open Edit Operator screen and verify all fields

Sat above the scenario.

```text
The checks below say each field is PRE-FILLED, so the record has to have a value in every
one of them. The plain "already created an Operator" step fills only Name, Phone and Blood
Group, which made this scenario read an empty form and pass.
```

## Section "Positive" - Scenario: Clear optional Operator fields and save

Sat above the line `And User clears Operator Address Line I field`.

```text
DOB and DOJ are deliberately NOT cleared here. MEASURED 2026-10-12 on v1.0.21: the date
picker carries no Clear button, so a date that has been set cannot be removed from this
screen - the failure read 'the date "01-10-2007" cannot be removed'. The same is true of
Blood Group. Both are OPTIONAL fields the user cannot empty again once filled; raised with
the dev team. The scenario below checks that directly, so adding a Clear later will fail
it rather than pass unnoticed.
```

## Section "Negative - mandatory fields" - Scenario: Operator DOB cannot be cleared once it is set

Sat above the scenario.

```text
MEASURED 2026-10-11: the Edit screen's Blood Group dropdown offers
[A+, A-, B+, B-, AB+, AB-, O+, O-] and nothing else, so a selection cannot be emptied once
set. That is WHY no "Blood Group is required" validation can be reached from this screen,
and it is what this scenario now checks. The step that tried to clear it could only ever
fail, and the step after it just printed a note.
```

## Build 1.0.25.1 (qa.82) - Level on the Edit Operator screen (26 Nov 2026)

The Edit screen carries the mandatory Level too. "Search and open Edit Operator screen and verify all fields"
checks it holds the level the Operator was created with; "Update Operator with all fields" and the new "Update
only Operator Level" pick a level other than the current one (read off the list) and read it back on the list card.
