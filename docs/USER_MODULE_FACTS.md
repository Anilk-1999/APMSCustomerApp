# User module — the measured facts behind the code

Every number here was measured on a 720x1600 emulator (`APMS_Automation`) against APK `APMS__03`,
and each one was learned by a test failing in a way nobody expected. The code points here instead
of carrying the explanations inline.

---

## 1. Dialog nodes report the wrong position, and body and Submit disagree on the sign

Inside the Machine Subscription popup, reported and painted layouts share a centre (865), but the
tree claims 773px of height where 464px is drawn. The surplus is reported as a phantom gap just
above Submit. So the body sits half the gap too HIGH in the tree, and Submit alone half the gap
too LOW.

Measured with one machine row listed (`reports/screenshots/embedded1.png` + the tree dump of that
moment):

| node | tree says (centre y) | painted | error |
|---|---|---|---|
| close X | 528 | 681 | **+153** |
| "+" | 636 | 790 | **+154** |
| delete icon | 752 | 905 | **+153** |
| Submit | 1175 | 1021 | **−154** |

`dialogPaintOffsetY()` measures the error at Submit, because the Submit bar is the only control
whose painted position can be found independently (`findPaintedActionBar` locates it by colour).
**Body nodes are off by the same amount with the sign flipped, which is why `tapPaintCorrected`
SUBTRACTS what that method returns.**

The gap varies with the contents — 21 with an empty list, 154 with one row — so it is measured at
the moment of the tap, never assumed. The old note that "the error changes direction with the
contents" was wrong: it changes direction with which side of the gap the control is on; only the
magnitude moves with the contents.

Consequences:
- A control's reported box is worth tapping only while the gap is smaller than half that control.
- **Deleting rows makes the dialog shorter, so the gap GROWS as the list empties** — the reported
  box is at its most wrong for the last rows. That is why "delete all" cleared most of the list
  and then stalled.
- In the Operator popup every node was off by the same +229. **The relative sign is per-popup and
  must be measured, never assumed.**

---

## 2. The View User screen publishes no EditText nodes and no Status control

Swept end to end; the screen stops moving at scroll position 2.

```
android.view.View  hint="User Name *"  text="  User_425775  "  enabled=false
android.view.View  hint="Email ID *"   text="user179162890657810@apms.ai"
android.widget.Button  desc="Blood Group *\nA-"
android.widget.Button  desc="Roles *\nSuper Admin"
EditText nodes: 0
```

- `getEditTextValue` matches `android.widget.EditText` only, so it returns null for a field that
  is plainly on display. `getFieldValue(hint)` reads the value off whatever class carries it.
- Labels live in `@hint` WITH the asterisk ("User Name *") — always starts-with. Values are in
  `@text`, padded with spaces, so trim.
- **There is no Status control at any scroll position.** The record's status is on its list row
  chip. The assertion for it was removed, not tagged: the screen never had one.
- Roles and Blood Group carry their selection on the trigger's own description, not as a node of
  their own, so an exact-description lookup for "Admin" finds nothing. Use `getSelectedRole()` /
  `getSelectedBloodGroup()`, and compare with EQUALITY — `contains` lets "Admin" match
  "Super Admin".
- Reading values in field order scrolls the form back to the top, which puts Roles below the
  fold, so both triggers scroll into view before reading.

Field order: User ID · User Name · Email ID · Phone No · Emergency No · Emp Code · Blood Group ·
DOB · DOJ · Address Line I/II · Pin Code · City · State · Country · Roles · Teams · Duplicate.

---

## 3. Both subscription popups put their title BESIDE the rows, not above them

The title is a SIBLING of the rows and of Submit, so `//View[@content-desc='…']//<row>` matches
nothing. Six bugs in Machine Subscription and both Unit Subscription assertions came from this.

Row locators are therefore UNSCOPED, which is safe because while a popup is open the screen
behind it is out of the tree — including the app bar's own unit label, the one node that would
otherwise be mistaken for a row. The Unit popup then holds exactly three described nodes: the
title, the User code (`[A-Z]{2,5}[0-9]+`) and the rows; `unitRows()` drops the first two by shape.

The Machine popup's count comes from the "Add Machines N" badge, which is authoritative: the row
container runs to y1347 inside a popup ending at y1252, so counting rendered rows undercounts.

---

## 4. "Empty" and "I could not tell" must not share an answer

`countSubscribedMachines()` used to return 0 both when the list was empty and when the popup
could not be read. The popup re-renders after every deletion, and an open keyboard takes it out
of the tree entirely, so a blink mid-delete read as "empty" and `deleteAll` stopped with rows
still listed while reporting success — passing on some runs and failing on others.

It now answers `COUNT_UNKNOWN` (-1) for unreadable, every caller treats that as "look again",
and the public method throws rather than inventing a zero.

---

## 5. Waiting on a locator that cannot match costs the full timeout, invisibly

The Select Machines sheet publishes no ids, but its Submit was looked up by
`machineSubsList_submitBtn` FIRST with a 10s timeout, and only then by the id-less locator that
actually matches. Measured:

```
[SheetSubmit] lookup 10134ms via idless
[SheetSubmit] box tap 862ms registered=true
```

Eleven seconds per submit, of which the click was 0.8s. Fixed by checking the id with NO wait
(so it starts working the day the dev team adds ids) and spending the wait on the locator that
matches: the step went 11.0s → 0.79s.

A long timeout is free when the element is there and costs the whole timeout when it is not, and
the two look identical in the source. `utilities.WaitBudget` records every wait and prints the
worst offenders at the end of a run, so this is measured instead of guessed.

---

## 6. Test data must be keyed to the record it belongs to

The flat `GlobalTestData.USER_*` keys hold the LAST user touched, including ones whose creation
never completed (a boundary scenario types a phone, then submits an invalid email). A scenario
that reuses an earlier record and reads those keys compares the screen against a different
user's data, and the mismatch looks like an app bug.

`GlobalTestData.userField(name, field)` keys values to the user they belong to. Both background
creators record what they typed; `UserViewSteps.useUser()` loads them and fails if nothing was
recorded, rather than letting a null reach the comparison later.

Related: `createUserAndReturnName()` fills MANDATORY FIELDS ONLY —
`createUserWithAllFieldsAndReturnName()` is the one to use when a scenario claims to show every
field.
