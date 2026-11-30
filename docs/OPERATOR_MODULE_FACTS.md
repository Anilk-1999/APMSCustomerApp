# Operator module — the measured facts behind the code

Everything here was read off the running app (emulator-5554, 720x1600, APK 1.0.20/35) with the
probes named in each section. Nothing in this file is inferred from another module: where Operator
and User differ, the difference is stated.

Re-measure before trusting any of it against a new build.


## 1. The DOB year list offers 1993–2008 and does not scroll

Measured by `diagnostics/ProbeYearListScrollable` and `ProbeOperatorDatePicker`:

```
picker opens on        : "Select year / October 2008"   (NOT today)
year cells             : 1993 … 2008   (16)
ScrollView bounds      : [45,663][675,1195]   height 532
year cells span        : y = 663 … 1195       height 532
```

The content is exactly as tall as its viewport, so there is nothing to scroll — dragging inside
the grid's own bounds moves it by nothing. **1993–2008 is every year the app offers**, i.e. an
Operator may be 18 to 33 years old and no older.

Consequences:

* A literal year outside that window is unreachable. The module used to ask for `"May", "1990"`,
  which can never be selected. Dates now come from `DataGenerator.dobForPicker()`, which stays
  inside the window as time moves.
* The shared `selectDateInPicker` has a branch that scrolls the year list. On this build that
  branch cannot succeed, and it has probably never run in the User module either: User's DOB is
  generated 19 years back (2007), which is already on screen.
* **Open question for the dev team**: is the 18–33 restriction intended? It is a rolling 16-year
  window, not an 18-year minimum.

Why this mattered more than a wrong date: the old code tapped OK whether or not the picker had
reached the target, and OK commits the picker's **default** date. Every DOB scenario was green
while the record was being saved with a date nobody asked for. `openDateFieldAndSelect` now
cancels instead, and says so.


## 2. The app appends its error text to the field's hint

This is documented app-wide, but Operator's locators did not follow it. Eleven text inputs matched
the hint EXACTLY:

```java
"//android.widget.EditText[@hint='Phone No *']"          // matches nothing once an error shows
"//android.widget.EditText[starts-with(@hint,'Phone No *')]"   // correct
```

The moment "Mobile number must be 10 digits" appears, the hint changes and an exact match finds
nothing. The failure reads *"Phone No is no longer on the form after typing …"* while the screen
dump in the same message shows both the field and the error.

The file's own comment already said `starts-with REQUIRED` — it had been applied to DOB and DOJ
only. All twelve sites now use `starts-with`.


## 3. A Submit refusal is a top banner that is gone before the next step looks

Submit on the Add New Operator form takes up to **17 s**. The phone error is not an inline message
under the field; it is a banner at the top of the screen, painted for a few seconds.

A check that runs after the Submit step has finished therefore reports "not displayed" for a
message the app did show. `clickSubmitButton` now snapshots the screen before tapping and records
whatever is new (`reportSubmitAnswer`), and the assertion consults that record as well as the
screen. Same mechanism as the User module's duplicate-email/phone checks.


## 4. The list screen publishes ids; the forms publish none

From `target/ids/operators-01-list.xml` (`InspectModuleIds -Dmodule=Operators`):

| Screen | ids |
|---|---|
| List | `operatorCard_item_<id>`, `operatorPage_{add,search,sort,filter}Btn` |
| Swiped row | `operatorCard_item_<id>_{edit,delete,duplicate}` |
| Add / View / Edit | **none** except `addImageTile_addBtn` |

So the list is addressed by id and the forms by hint — the same split as the User module.

A row's `content-desc` is newline separated:

```
#OPA0027 / <name> / Active / 0.0 / +355748878787 / Phone No
#OPA0032 / <name> / Active /     / +911234565432 / Phone No
```

The numeric line is **not on every row**, so a value can only be found by the label that FOLLOWS
it, never by its index. Status is the bare word `Active`/`Inactive` with no label in front of it —
looking for a "Status" label is what made the equivalent User check report a missing field to the
dev team when the field was there all along.


## 5. "With all fields" has to actually fill them

`User has already created an Operator with all fields` and `… with mandatory fields only` both
called the same mandatory-only creation, which fills Name, Phone and Blood Group. Two View
scenarios asked for an all-fields record, got an almost-empty one, checked that each field was
*visible*, and passed — against an empty form.

`createOperatorWithAllFieldsAndReturnName()` fills all fourteen fields plus DOB and DOJ, records
every value under `GlobalTestData.operatorField(name, …)`, and is cached separately so it is never
served a mandatory-only record.


## 6. The Blood Group dropdown may already be open

A scenario can tap the trigger in its own step and then ask for a value:

```gherkin
When User clicks on Blood Group dropdown
Then Blood Group options list should be displayed
And User should be able to select one Blood Group value
```

While the dropdown is open its overlay covers the trigger, so `selectBloodGroup` must not tap the
trigger unconditionally — it checks for the options first. The options are
`android.view.MenuItem[@content-desc]` (the `android.widget` spelling matches nothing).


## 7. The list's Sort and Filter popups, and the Inactive chip that is not there

Read off the open popups by `diagnostics/ProbeOperatorSortFilter`
(`target/ids/operators-{sort,filter}-open.xml`).

**Sort** — four fields, each with its own Asc and Desc, then Apply:

| Field | Operator | User (for contrast) |
|---|---|---|
| 1 | Id | Id |
| 2 | Name | Name |
| 3 | **Operator Code** | **EMP Code** |
| 4 | Status | Status |

Copying the User list would have put "EMP Code" in an Operator scenario, where it matches nothing.

**Filter** — the Status group with exactly ONE chip:

```
filterWidget_filterChip_1   desc="Active"   [67,529][182,593]
filterWidget_applyBtn                       [70,1108][650,1192]
```

There is **no Inactive chip**: the word does not appear anywhere in the popup's page source, the
popup holds no scrollable node, and the band between the chip (ends y=593) and Apply (starts
y=1108) is empty. So nothing is hidden below the fold — the app offers one chip.

The Users Filter, by contrast, offers Status (Active, Inactive) plus five Role chips.

**Open with the dev team**: an Inactive Operator cannot be filtered for. Until that is answered the
scenarios assert what is really there, and assert the chip COUNT as well as the chip, so that a
chip being added later fails the test rather than passing silently.

Both popups close on `popupTitle_close`. Chip ids repeat across groups in this widget, so a chip is
only ever found by its label.


## 8. Form state is cached app-side and survives a close-and-reopen

Reopening the Add New Operator form can show the PREVIOUS session's validation labels and field
values, sometimes rendering a few seconds after the screen opens. Watched live: the labels vanish
on reopen and then re-render moments later. Closing and reopening is therefore useless churn.

`openAddOperatorFormFresh()` instead:

* wipes stale VALUES the moment they render — only a value can corrupt a scenario, e.g. a cached
  Name makes "Create without Operator Name" submit successfully instead of erroring;
* only logs stale LABELS — typing clears them, Submit re-validates, and `clickSubmitButton`
  snapshots errors-before-tap so a stale label cannot fake an outcome.

The settle-watch runs from the SECOND open onwards; the first open of a run has nothing to leak.


## 9. The Select Machines sheet renames itself once a row is ticked

Its title becomes "Select Machines 2 selected" as soon as anything is ticked — and submitting only
ever happens after ticking. So a Submit scoped under `@content-desc='Select Machines'` can never
match at the moment it is needed, and the code fell through to a bare content-desc "Submit", which
is the caption the FORM's Submit carries too. The sheet's own button has an id
(`machineSubsList_submitBtn`); matching on that avoids both problems.


## 10. A cached record name can outlive the record

The suite remembers "the Operator under test" by name. A rename saved by a scenario that does not
refresh every store leaves the old name behind, and every later scenario then fails on "No results
found" — which reads like a broken search rather than stale test state.

Two things keep them in step, and both are needed:

* a rename updates `GlobalEntityStore`, `GlobalTestData.OPERATOR_NAME`, the all-fields key, AND
  moves the per-record values via `GlobalTestData.renameEntity` — the values are keyed BY the name,
  so without that last step a View check reports "no Phone No was recorded" for a record whose
  phone was recorded under its old name;
* `isRecordStillOnList` re-checks by SEARCH before reusing a cached name. The list is virtualised,
  so a record being absent from the rendered rows proves nothing.

Date fields are cleared through the picker's own Clear button (`clearDateField`), which then
confirms the field actually changed. Both clear methods used to print a note and return, so
"User clears Operator DOB field" passed without touching the app.
