# Notes: src/test/resources/features/CustomerLogin/Insights/Machines/ProductionPlan/ProductionPlanControlPlan.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## Feature description (the full original; the feature now carries a shorter one)

```text
Each product of a production plan carries a Control Plan (Reminder): the reminders the HMI asks for that product in
that plan. Order of configuration (user, 2026-11-04): first Machine > Action Menus > Control Plan decides which checks
and events are on; then Machine > Product & PPP > product > Control Plan (Reminder) holds the reminders; a new plan
takes the REMINDERS from Product & PPP and the CHECKS/EVENTS from the machine's Control Plan. A product the machine is
not subscribed to falls back to the machine's Control Plan default reminders. Changes made inside a plan apply to that
plan only ("A new plan starts from the product's Control Plan in PPP.").
Rules (user, 2026-11-04): a check that is on needs a reminder - Pieces (up to 8 digits, no decimals) or Running Time;
Stop Machine at Limit is optional and its Limit is then required and greater than the reminder; Evidence Required is
optional with a Time Limit of 5, 10, 15, 20, 25 or 30 minutes (10 by default); Image evidence is always on; Rejection
Entry needs at least one rejection reason and Scrap Entry at least one scrap.
Configuration on "Quick QA APMS Production Machine" (user's screenshots, 2026-11-04): machine Control Plan has Setup
Verification, In-Process Quality Check, First Piece Approval, Rejection Entry and Scrap Entry on; Product & PPP
"10*10 Products" had IPQC 30 / 60 pcs with Evidence Required (25 min), Rejection Entry 40 / 50 pcs with 1 reason and
Scrap Entry 90 / 100 pcs with 7 scraps. The user changes Product & PPP as they work (2 scraps on 2026-11-05 night), so
scenarios compare a plan with what Product & PPP or the plan's own check shows, not with these numbers. Scenarios that
change the machine or Product & PPP configuration put it back before they end (@configchange). The Rejection / Scrap Subscription popup saves the product's own reasons, not the
plan's (2026-11-05, findings item 13), so a scenario that adds a reason removes it again (@reasonchange).
Texts are the app's own (qa.61, InspectProductionPlanIds, 2026-11-04); lines marked
"# confirm on the first run" hold texts the app has not shown yet.
```

## Section "Positive - inheritance, saved and read back" - Scenario: A new plan takes the Product & PPP reminders and keeps them after saving

Sat above the line `Given the machine has room for a new production plan`.

```text
a plan keeps the Control Plan it was created with; a later Product & PPP change reaches only the next new plan (user, 2026-11-05)
```

## Section "Positive - inheritance, saved and read back" - Scenario: A change to the product's rejection reasons reaches saved plans and new plans alike

Sat above the line `Given the machine has room for a new production plan`.

```text
user, 2026-11-05: rejection reasons and scraps follow the product's configuration in every plan, saved ones too;
only the reminders a plan was created with stay with it
```

## Section "Positive - inheritance, saved and read back" - Scenario: A plan with a Running Time reminder for In-Process Quality Check

Sat above the line `And User sets the duration to 0 hour 4 min 0 sec and saves it`.

```text
a short duration (user, 2026-11-17: under 5 minutes, so the Select Duration drums turn only a few steps)
```

## Section "Positive - inheritance, saved and read back" - Scenario: A plan with a Running Time reminder for In-Process Quality Check

Sat above the line `When User switches "Stop Machine at Limit" off for "In-Process Quality Check"`.

```text
a Running Time reminder empties the Pieces Limit, so Stop Machine at Limit is switched off for this plan
```

## Section "Negative" - Scenario: A product without rejection reasons is refused even with Rejection and Scrap Entry off

Sat above the line `Given the machine can take a new production plan`.

```text
new 14*34 starts with both entries off and 0 reasons; requirements 8.5 / 9.4 tie the reasons to an enabled entry,
the app still asks for one (2026-11-05) - findings item 10
```

## Section "Edge cases" - Scenario: A check with every event off still brings its reminder into a new plan

Sat above the line `Given the machine can take a new production plan`.

```text
seen 2026-11-05: Rejection Entry with "0 of 7 events" is still in the plan's Control Plan with its reminder
```

## Section "Edge cases" - Scenario: Done takes an empty Pieces reminder

Sat above the line `Given the machine can take a new production plan`.

```text
a check that is on needs a reminder (rules above), but Done takes an empty Remind At (2026-11-05) - findings item 11
```

## Section "Edge cases" - Scenario: Switching Evidence Required back on offers the Time Limit again

Sat after the last step `And the evidence Time Limit of "In-Process Quality Check" should read "25"`.

```text
the earlier Time Limit comes back, not the default 10 (seen 2026-11-05)
```
