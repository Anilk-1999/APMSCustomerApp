# Notes: src/test/resources/features/CustomerLogin/Insights/Machines/ProductionPlan/ProductionPlanCancel.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## Feature description (the full original; the feature now carries a shorter one)

```text
A plan is cancelled from the machine's Production Plan list: swipe its card left, tap Cancel, give a reason in the
"Cancel Record" popup and tap "Yes, Cancel". The plan leaves the list and is listed under Cancelled with the date,
the user and the reason; tapping it there opens "Cancelled Plan Details".
Rules (user, 2026-11-05): only a New plan can be edited, rescheduled or cancelled. A plan becomes In Progress only
when it runs on the HMI device, and On Hold when the plan is changed on the HMI; only an On Hold plan can be
completed. The reason is required (spaces alone are refused) and holds at most 250 characters (2026-11-05, probes).
Closing the popup after typing a reason asks "Are you sure you want to exit ? Any unsaved changes will be lost.".
Only plans automation created (target/production-plan-ledger.txt, Instruction "AUTO PLAN ...") are ever cancelled;
"the New list is open with a New plan created by automation" creates one when none is listed. The In
Progress and On Hold scenarios use whatever such plan is on the machine and only swipe it - nothing is tapped.
Lines marked "# confirm on the first run" hold texts the app has not shown yet.
```

## Section "Negative - nothing is cancelled" - Scenario: A reason of only spaces is refused and the plan stays New

Sat above the scenario.

```text
The app counts a reason of only spaces as empty, so its X closes at once like an untouched popup (2026-11-05).
```

## Section "Negative - nothing is cancelled" - Scenario: An In Progress plan offers no actions - it cannot be cancelled

Sat above the scenario.

```text
A plan reaches In Progress only when the HMI runs it; none is running on this machine. Returns with the HMI work.
```
