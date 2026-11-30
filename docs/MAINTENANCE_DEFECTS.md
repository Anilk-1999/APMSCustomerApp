# Maintenance (Breakdown / BDM) — app defects and behaviour notes for the automation

Collected while automating Insights > Maintenance on 2026-11-03/04 (QA build com.apms.ai.qa qa.52, stage, unit "Apms
Stage Test.", Android 15 emulator). The app's Create, Cancel, Reschedule and Complete flows work.

## Defects

### 1. An empty BDM Request Form asks "Confirmation Alert" once a BDM record has been viewed

Confirmed as an app defect by the user on 2026-11-04. **Fixed in qa.61** (checked 2026-11-06): the scenario below
passes, and ProbeBdmFormAfterStart leaves a new empty form without the alert first thing, after a BDM View Form visit
and after a Start screen visit. The scenario now runs in every suite run to keep it fixed; the app restart the suite
used to work around it is gone.

| Steps | Expected | Actual |
|---|---|---|
| Fresh app session: Maintenance Tracker > "+" > "Breakdown (BDM)" > back arrow, nothing entered | leaves to the tracker | leaves to the tracker |
| Upcoming > Breakdown (BDM) > open any record (BDM View Form) > back > back; then "+" > "Breakdown (BDM)" > back arrow, nothing entered | leaves to the tracker | **"Confirmation Alert" asks to confirm leaving** |
| The same after a record's Start screen was opened and left | leaves to the tracker | **asks** |
| Answer "Yes, Exit", then open a new empty form again and leave | leaves to the tracker | **asks again, every time** |
| Restart the app, then open a new empty form and leave | leaves to the tracker | leaves to the tracker |

The new form looks empty each time (no machine, member, activity group or Cause). Evidence: ProbeBdmFormAfterStart and
ProbeBdmAlertAfterRestart (2026-11-04).
Automation: "Leaving the BDM Request Form with nothing entered does not ask after a BDM record was viewed"
(BdmCreation.feature).

### 2. Leaving the BDM Request Form with only a typed Cause does not ask - the typed text is lost (qa.61)

Found 2026-11-07 (full run on qa.61), checked with diagnostics/ProbeBdmExitRules.

| Steps (Maintenance Tracker > "+" > "Breakdown (BDM)") | Expected | Actual (qa.61) |
|---|---|---|
| Type a Cause only, tap the back arrow | "Confirmation Alert" asks before leaving | **leaves at once, the Cause is lost** |
| Choose a machine only, tap the back arrow | asks | asks |
| Add a member only, tap the back arrow | asks | asks |
| Machine, dates, Cause and member entered, Submit refused, back arrow | asks | asks |

Typed text is unsaved data, so leaving should ask as it does for the other fields (qa.52 asked).
Automation: "Leaving the BDM Request Form with typed data asks first - Yes, Exit leaves without saving" and
"Closing the Confirmation Alert with its X keeps the BDM Request Form and the typed data" (BdmCreation.feature,
@appdefect).

## Behaviour the features follow

1. **Leaving an untouched BDM Request Form** does not ask, also after an empty Submit (2026-11-04 13:53) and, since
   qa.61, also after a record was viewed (defect 1 fixed).
2. **The BDM views show "Date & Time" beside "Created By"**, which is when the record was saved; the Reporting
   Date&Time is not shown on the view. The create feature checks that "Date & Time" is today.
3. **The completed view** shows the request number, machine, Submitted Date, Created By, Date & Time, Cause, Activity
   Groups, Additional and Custom Activities and Service Team Info. The Start screen's Instructions, Remarks and
   Corrective Measure are not part of it, so the completion feature does not read them back there.
4. **Success messages**: Cancel - "Success / Record cancelled successfully"; Reschedule - "Success / Record updated
   successfully"; Complete - "Success / Record created successfully". They leave by themselves within about 2 s, so
   the tap-to-dismiss check stays with the BDM form's banners.
5. **Default "This month" ranges**: Cancelled and Completed read "01 Nov 2026 08:00 to 04 Nov 2026 07:59" on 03 Nov
   (the month so far); Rescheduled reads "01 Nov 2026 08:00 to 01 Dec 2026 07:59" (the whole month).
6. **The Start screen's back arrow**, with nothing entered, returns to Upcoming > Breakdown (BDM) without the alert.
7. **Filters depend on the tab**: opened from Preventive (PM) the sheet adds Periodic Repeat Type, Metric Type and PM
   Forms and lists the PM machines; the BDM features open Filters from Breakdown (BDM).

8. **Filter sheet title (qa.61, 2026-11-06)**: the Rescheduled list's sheet is titled "Filter"; the Cancelled and
   Completed lists call the same sheet "Filters". The features expect each list's own title; worth aligning in the app.
9. **Filters sheet buttons (qa.61, 2026-11-06)**: "Clear All" now clears every tick AND closes the sheet, listing every
   record again (on qa.52 it only cleared, and Apply closed the sheet). A tap outside the sheet now closes it without
   applying the ticks (on qa.52 the sheet ignored it). The features follow the qa.61 behaviour.
10. **Filters are per tab (qa.61, 2026-11-06)**: a machine filter applied on Breakdown (BDM) does not narrow the
    Preventive (PM) tab (it still lists all 21 cancelled PM records). Each tab has its own Filters sheet, so this looks
    intended - to confirm with the product owner.
11. **Member rule wording (qa.61, 2026-11-07)**: Submit with no member is refused on both screens, but the banner
    differs - the BDM Request Form says "Alert / Add Assign Member.", the Start screen says "Alert / Atleast One Member
    Should Be Selected" ("Atleast" is one word in the app). Worth aligning; the features expect each screen's text.
12. **Completed records can be edited (qa.61, 2026-11-07)**: swiping a card in Completed Maintenance > Breakdown (BDM)
    shows one action, "Edit" (completedWidget_editBtn_<n>); qa.52 showed none. The Edit flow itself is not automated
    yet - waiting for its rules.

## Seen on the emulator

- The Maintenance Tracker sometimes stays on its loading skeleton the first time after a login; opening another tab
  and coming back loads it (the suite does this and logs it).

## Tests that wait on data

- `@needsdata`: "activities that add up to 100" (BdmCreation.feature BVA) needs activity groups and activities that add
  up to exactly 100 and 101.
- `@needsdata` (2026-11-06): Cancel, Complete and Reschedule "from the machine's own list" open the automation machine
  from Active Machines; its card shows only "Alert / No data has been generated by the Machine." until the machine runs
  (HMI/PLC), so there is no machine view or machine Maintenance Tracker to use yet.
