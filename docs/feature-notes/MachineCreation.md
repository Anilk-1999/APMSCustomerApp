# Notes: src/test/resources/features/CustomerLogin/Configurations/Machines/MachineCreation.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## About the feature (top of the file, above the Background)

```text
Add New Machine is a full SCREEN reached from the Machines list "+ Add" control.
Downtime (Days): valid range 1-30, and the field itself accepts at most THREE digits
  (anything longer is truncated as you type) — confirmed against the app.
Common fields: Machine Name (mandatory), Location, Machine Code (max 54), Machine Brand,
Machine Type, Machine License Type (mandatory), IoT Device Type,
(Machine Code is documented as 54 characters but the field keeps 50 — confirm which.)
Add Shift (mandatory, 2-4 NON-overlapping). NOTE: the upper bound cannot be exercised here —
this tenant holds only four shifts, so "more than 4" is unselectable. Seed a fifth shift and
the scenario can come back.

SWITCHES THAT PUBLISH NO STATE: Machine Operated By Team, Enable Production Plan,
Enable Maintenance, Maintenance Login, HMI Raw Material Entry and Raw Material Entry govern no
other control, and the app exposes checked="false" on every switch whatever its position. Their
position therefore cannot be asserted at all; the scenarios drive them and prove the machine
still saves. Ask the dev team for Semantics(toggled:) and these become assertable.

TOGGLE DEFAULTS ARE NOT FIXED — every switch opens in whatever state the UNIT SETTING dictates.
No scenario may assume a switch starts on or off: drive it with "User enables"/"User disables"
and then assert, never "User toggles" followed by an assertion about the result.
Leaving the screen with unsaved data raises a "Confirmation Alert" -> "Yes, Exit".

Machine License Type unlocks different settings:
  MAINTENANCE : no extra fields.
  PRODUCTION  : the settings are grouped into labelled sections on the form —
      Access & General | Health | Maintenance | Production | Control Plan | Raw Material |
      Stoppage & Reasons | Timeout
      (QA build 1.0.22: the Quality and Setup sections were removed; their approvals moved into
      the Control Plan screen. Timeout Duration and Idle Timeout Duration are back on the form.)

      Access & General
      - Enable Authorization Feature (toggle) -> Downtime (Days) input, mandatory, 1-30.
        The range is only enforced WHILE the switch is on: "auth_downtime must be between 1
        and 30 when auth is enabled". With it off the app ignores the value entirely, so a
        scenario that skips the switch passes without testing anything.
      - HMI Login Type -> Login Type (mandatory dropdown: No Login / Password / QR Code)
      - Machine Operated By Team (toggle, optional)
      Health
      - Manual Health Reminder (Hrs) number, 1-12
      Maintenance
      - Enable Maintenance (toggle, optional)
      - Maintenance Login (toggle, optional)
      Production
      - Enable Production Plan (toggle, optional)
      - Stop Machine on Target Quantity (toggle) -> Target Stop Threshold (%) 50-100
              -> Target Quantity Tolerance (%) 0-30
              (both hide again when the toggle is switched off)
      Control Plan
      - one "Control Plan" button ("The approvals and entries the HMI asks on this machine.")
        opening the Control Plan screen: Approvals (First Piece Approval, Setup Verification,
        In-Process Quality Check) and Entries (Rejection Entry, Scrap Entry), each a card with
        a master toggle; "Done" returns to the form. "Saved when the machine is added."
      Raw Material
      - Raw Material Entry (toggle, optional)
      - HMI Raw Material Entry (toggle, optional)
      - Raw Material Load Interlock (toggle) -> Raw Material Load Alert (%) 70-90
      Stoppage & Reasons
      - Image Require for Stop Reason (toggle) -> Reason Image Upload Timer (Min) number, 10-30
      Timeout
      - Idle Timeout Setting -> Idle Timeout Duration (mandatory, Select Duration picker,
              30 seconds to 23h 59m 59s)
      - Timeout Settings -> Timeout Duration (mandatory, Select Duration picker,
              30 seconds to 23h 59m 59s)
        NOTE: the spec says the maximum is 24 hours, but the hour drum stops at 23 — the
        highest selectable duration is 23h 59m 59s. Confirm whether that is intended.
      - Machine Offline Timeout (Days) number, 1-7
  MONITOR :
      - Operator (mandatory dropdown -> Select Operator bottom sheet)
      - Default Machine Status (toggle) -> Default Reason (mandatory -> Select Reason bottom sheet)
      - Machine Offline Timeout (Days) number
      - Manual Health Reminder (Hrs) number
```

## Section "Production - section layout" - Scenario: Production form no longer offers the Quality and Setup settings

Sat above the scenario.

```text
QA build 1.0.22 moved the Quality and Setup settings into the Control Plan screen.
```

## Section "Production - Enable Authorization Feature and Downtime (Days) 1-30" - Scenario: Downtime (Days) accepts at most three digits

Sat above the line `When User enters 30 in Downtime Days field`.

```text
The cap keeps three digits, but the VALUE range is 1-30 — so what the field is left holding
after that check is out of range and the app rightly refuses it. Put a legal value back
before creating the machine, otherwise this scenario asserts the range rule, not the cap.
```

## Section "Production - Control Plan" (its header block)

```text
PRODUCTION — CONTROL PLAN (QA build 1.0.22: replaces the Quality and Setup sections)
  The form's "Control Plan" button opens a screen of cards: Approvals (First Piece Approval,
  Setup Verification, In-Process Quality Check) and Entries (Rejection Entry, Scrap Entry).
  A card's editor says "Turn on <card> to edit it / its events" while the card is off; that
  notice and each card's summary are how the state is read, as no toggle publishes its position.
  The screen's Done button appears only once something on the plan has changed.
  "Saved when the machine is added". A saved plan is read back at Machine -> long press ->
  Action Menus -> Control Plan (Settings section); View and Edit Machine show only the identity
  fields. Approved by: Self = the operator, Team = operator team members, Role = user roles.
  Evidence time limit 5-30. Default Reminder: Pieces up to 8 digits, Running Time up to 23:59:59.
  Cards as they open (qa.61, 2026-11-09):
    First Piece Approval      "At Setup to Production · With evidence"   (one event: Setup to Production)
    Setup Verification        "At Setup Verification · With evidence"    (one event)
    In-Process Quality Check  "0 of 2 events · With evidence"            (Idle to Production, Product Change)
    Rejection Entry           "0 of 7 events · 0 mandatory"  (Setup to Production, Operator Change, Product Change,
                              Manual Button, Exit From Production, Exit From Setup, Production To Setup)
    Scrap Entry               "0 of 9 events · 0 mandatory"  (the seven above + Tentative Reason, Actual Reason)
  An Entries event's mandatory switch means the HMI operator MUST enter the value at that event.
```

## Section "Production - Control Plan" - Scenario: Create a Production machine with every Control Plan check on - read back in Action Menus > Control Plan

Sat above the scenario.

```text
The complete flow: every check switched on with its events, approver and a mandatory entry, the machine saved,
then the plan read back where the user keeps it - Machines list -> long press -> Action Menus -> Control Plan.
```

## Section "Edge cases" - Scenario: Close Add New Machine screen without any data leaves without a Confirmation Alert

Sat above the scenario.

```text
qa.61 (2026-11-10): an EMPTY Add form now leaves without asking (earlier builds always asked) - as the other forms do
```

## Build 1.0.25.1 (qa.82) - Machine License Type list (26 Nov 2026)

The Add New Machine form did not change in 1.0.25. "Machine License Type dropdown shows all three options" failed
because it looked for the options once, the moment the list was tapped open; the list paints a moment later. The
check now waits for each option (up to 8 s; the first one only). Production, Monitor and Maintenance are all shown.
