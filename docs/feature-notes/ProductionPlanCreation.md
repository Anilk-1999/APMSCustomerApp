# Notes: src/test/resources/features/CustomerLogin/Insights/Machines/ProductionPlan/ProductionPlanCreation.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## Feature description (the full original; the feature now carries a shorter one)

```text
A production plan (job sheet) is added from the machine's information screen in two ways - the static "+" button
(menu: Product, PPP, Production Plan, Manual Health, QR Scan) and the "+" of the Production Plan section - and both
open the same "Add Production Plan" form, with the machine already chosen. The dashboard's Plan tab opens the same
form with the Machine Name left to choose.
Rules (user, 2026-11-04): Schedule Start and End allow today and later only, End later than Start (date and time);
Instruction optional, 250 characters; "save this plan as template" shows Template Name * (50) and Description * (250);
at least one product; per product Target Quantity (blank = no target; up to 8 digits, or up to 5 digits before a
decimal point), Instruction (250), Raw Materials (optional; Serial No * and Quantity per row, PDF only, 25 MB at most)
and its Control Plan (Reminder) - ProductionPlanControlPlan.feature covers that screen. A saved plan takes the user
back to the machine view, shows under the New cell without a refresh and reads "New" in the list.
At most 10 production plans can be open on a machine (user, 2026-11-04): a new one needs a plan cancelled first.
"the machine has room for a new production plan" notes the plans already listed and, when there are 10, cancels the
oldest New plan that automation created (its Instruction starts "AUTO PLAN") - never anyone else's.
Plans are created on "Quick QA APMS Production Machine", the machine the user configured for this (Machine Control
Plan and Product & PPP). Texts are the app's own (qa.52 on stage, InspectProductionPlanIds passes 1-3, 2026-11-04);
lines marked "# confirm on the first run" hold texts the app has not shown yet.
```

## Section "Navigation" - Scenario: Leaving a form with an Instruction typed closes it without asking - nothing is saved

Sat above the line `Given the machine can take a new production plan`.

```text
the form shows no Confirmation Alert (2026-11-05) - docs/PRODUCTION_PLAN_FINDINGS.md item 5
```

## Section "Positive - every plan is saved and read back on the machine view, in the list and in its view" - Scenario: Create a plan with no Target Quantity - the product has no target

Sat after the last step `Then the view should list the product "10*10 Products" with the Target Quantity "0"`.

```text
the view shows a blank Target Quantity as "0" (seen 2026-11-04) - docs/PRODUCTION_PLAN_FINDINGS.md item 3
```

## Section "Positive - every plan is saved and read back on the machine view, in the list and in its view" - Scenario: Create a plan with a decimal Target Quantity - the Nos product keeps the whole number

Sat above the line `Given the machine has room for a new production plan`.

```text
the View shows "12345" for "12345.67" on a Nos product (2026-11-04/05) - docs/PRODUCTION_PLAN_FINDINGS.md item 4
```

## Section "Positive - every plan is saved and read back on the machine view, in the list and in its view" - Scenario: Create a plan for a product the machine is not subscribed to

Sat above the line `When User expands the check "Rejection Entry"`.

```text
an unsubscribed product takes the machine's Control Plan reminders and has no reasons or scraps; the app refuses
the save until each entry has one (requirement 9.4; switching the entries off does not help - findings item 10)
```

## Section "Positive - every plan is saved and read back on the machine view, in the list and in its view" - Scenario: Create a product from the product sheet's "+" - it comes back ticked and the plan is saved with it

Sat above the line `And User expands the check "Rejection Entry"`.

```text
a brand-new product has no rejection reasons or scraps; the app refuses the save until each entry has one
```

## Section "Positive - every plan is saved and read back on the machine view, in the list and in its view" - Scenario: Create a plan with a raw material PDF attached

Sat above the scenario.

```text
App Lock: back from the system file picker the app re-authenticates; this emulator has no screen lock, so the app
lands on Login (logcat BiometricService status 7, 2026-11-05). Waits for a device PIN or App Lock off - user to decide.
```

## Section "Positive - every plan is saved and read back on the machine view, in the list and in its view" - Scenario: Create a plan with a raw material PDF of exactly 25 MB

Sat above the scenario.

```text
App Lock: back from the system file picker the app re-authenticates; this emulator has no screen lock, so the app
lands on Login (logcat BiometricService status 7, 2026-11-05). Waits for a device PIN or App Lock off - user to decide.
```

## Section "Positive - every plan is saved and read back on the machine view, in the list and in its view" - Scenario: Create a plan with every field filled - two products, raw materials and instructions

Sat above the line `Given the machine has room for a new production plan`.

```text
with the template on the product cards offer no Raw Materials, so the template plan is its own scenario below
whole-number targets: decimals are covered by their own scenario (findings item 4)
```

## Section "Negative - nothing is saved" - Scenario: A raw material file that is not a PDF is refused

Sat above the scenario.

```text
App Lock: back from the system file picker the app re-authenticates; this emulator has no screen lock, so the app
lands on Login (logcat BiometricService status 7, 2026-11-05). Waits for a device PIN or App Lock off - user to decide.
```

## Section "Negative - nothing is saved" - Scenario: A raw material PDF over 25 MB is refused

Sat above the scenario.

```text
App Lock: back from the system file picker the app re-authenticates; this emulator has no screen lock, so the app
lands on Login (logcat BiometricService status 7, 2026-11-05). Waits for a device PIN or App Lock off - user to decide.
```

## Section "Edge cases" - Scenario: A Schedule End equal to the Schedule Start is saved with a 0s duration

Sat above the line `Given the machine has room for a new production plan`.

```text
requirement 3.2 asks for a refusal; the app saves the plan (2026-11-05) - docs/PRODUCTION_PLAN_FINDINGS.md item 8
```

## Section "Edge cases" - Scenario: Switching the template on takes Raw Materials off the product cards

Sat above the line `Given the machine can take a new production plan`.

```text
seen 2026-11-05: with the template on a product card has Target Quantity, Instruction and Control Plan only - findings item 12
```

## Section "Edge cases" - Scenario: A Target Quantity with two decimal points is not saved

Sat above the line `When User clicks Submit on the production plan form`.

```text
the field takes a second decimal point (2026-11-05) - docs/PRODUCTION_PLAN_FINDINGS.md item 6
```

## Section "Edge cases" - Scenario: A new plan is counted under the New cell once the New list has been opened

Sat above the line `Given the machine has room for a new production plan`.

```text
the New cell does not change by itself after a save (2026-11-04) - docs/PRODUCTION_PLAN_FINDINGS.md item 1
checked against the list rather than "one more than before": the HMI can start or hold other plans meanwhile
```

## Section "Boundary values (BVA)" - Scenario: A sixth digit before the decimal point is taken by the Target Quantity

Sat above the line `Given the machine can take a new production plan`.

```text
requirement 6.1 allows five digits before the point; the field takes six (2026-11-05) - findings item 7
```

## Section "Boundary values (BVA)" - Scenario: A sixth digit before the decimal point is taken by a raw material Quantity

Sat above the line `Given the machine can take a new production plan`.

```text
requirement 7.2 allows five digits before the point; the field takes six (2026-11-05) - findings item 7
```
