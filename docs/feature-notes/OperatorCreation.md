# Notes: src/test/resources/features/CustomerLogin/Configurations/Operators/OperatorCreation.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## Section "Negative - mandatory fields" - Scenario: Submit Add New Operator without any data

Sat above the line `Then "This field is required" should be displayed`.

```text
Phone's message reads "Phone No is required" (MEASURED 2026-10-11 by diffing the screen
across Submit). It is a SECOND-stage
validation that only fires when the inline validators pass — with everything empty the
inline Name/Blood-Group errors block it, so no phone message appears here (screenshot-proven).
```

## Section "Negative - mandatory fields" - Scenario: Create Operator without Phone No

Sat above the line `Then "Phone No is required" should be displayed`.

```text
MEASURED: the app's wording is "Phone No is required" — the same as the User module.
An earlier note here claimed a banner reading "Phone Number is required." and told us not
to unify the wording across modules; it was transcribed from a screenshot and was wrong.
```

## Section "Negative - Phone No" - Scenario: Create Operator with only spaces in Operator Phone No

Sat above the line `Then "Phone No is required" should be displayed`.

```text
Spaces-only = empty to the app → the same "Phone No is required" message.
```

## Section "List screen - count, sort and filter" - Scenario: Operators list shows its count badge and both list controls

Sat above the scenario.

```text
Read off the running app by diagnostics/ProbeOperatorSortFilter. No scenario touched Sort or
Filter before, and the labels differ from the User module's, so none of this is assumed:

  Sort offers Id, Name, Operator Code and Status, each with Asc and Desc, plus Apply.
  (The User module's fourth field is "EMP Code"; Operator's is "Operator Code".)

  Filter offers the group Status with ONE chip, "Active", on filterWidget_filterChip_1,
  plus filterWidget_applyBtn. There is no Inactive chip, nothing scrolls, and the popup has
  a blank band between the chip (ends y=593) and Apply (starts y=1108). The Users Filter by
  contrast offers Active AND Inactive plus five Role chips — raised with the dev team as a
  possible gap: an Inactive Operator cannot be filtered for.

  Both popups close on popupTitle_close.
```

## Build 1.0.25.1 (qa.82) - the new Level field (26 Nov 2026)

- **"Level *" is new and mandatory**, between Blood Group and DOB (`addNewOperator_levelDropdown`, a Button whose
  description carries the pick: "Level *" newline "Senior"). Without it Submit shows "Level *, This field is
  required" on the field. This is what broke the Background "all-fields Operator" creation on 1.0.25.
- The list is a single choice that closes on a pick. Its levels are the skill levels of the "Operator" role in
  Configurations > Roles & Levels (on stage: Senior, Junior, Helper, lineman - 4 rows, no scrolling). They are
  read off the list, never named in a feature; the same list helper as the Users' Roles drags the list if it
  ever grows past the screen.
- Picking only a Level and pressing back raises the Confirmation Alert.
- The Operators list card shows the level as a badge `mcOperatorWidget_levelBadge_null` (the same id on every
  card, so it is matched by its position inside the card). Create scenarios read the level back from it.
- Operators created before 1.0.25 have no level ("Level *" empty on View); saving one of them from Edit needs a
  level first.
- Open question for the team: is the Level list always the levels of the role named "Operator", or of every role
  whose "Applies To" includes operators? ("Shift Supervisor", Applies To "Both", has 2 levels that the list does
  not show.)
