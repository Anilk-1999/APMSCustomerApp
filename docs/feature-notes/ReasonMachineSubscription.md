# Notes: src/test/resources/features/CustomerLogin/Configurations/Reasons/ReasonMachineSubscription.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## Feature description (the full original; the feature now carries a shorter one)

```text
Long press a Reason row, then "Machine Subscription" in Action Menus. The popup shows "Add Machines" with a count, one
row per subscribed machine ("#MCA0084 / . monitor") with a remove button, a "+" that opens the Select Machines sheet,
Submit and a close X. The sheet lists machines by name, leaves out the ones the Reason already holds, searches by
"contains" ignoring case, and offers Select All (which ticks only the machines a search shows) and Clear. Its Submit
stays disabled until a machine is ticked. Submit on the popup saves whatever it lists, an empty list included, and
the app reports "Record updated successfully".

Each scenario works on the Reason this run created and shares, emptied of machines by the Background. A save counts
as passed only when the popup closes onto the list, the app reports "Record updated successfully", and the reopened
popup lists exactly the machines that were saved. A discarded change counts as passed only when the reopened popup
still lists the machines saved before.
```

## Section "Edge cases" - Scenario: Rapid Submit clicks save the subscription once

Sat above the scenario.

```text
No rapid "+" check: the Select Machines sheet's scrim covers the "+" as soon as the sheet opens, so a second quick
tap lands on the scrim and may close the sheet again, depending on the animation's timing.
```

## Section "Edge cases" - Scenario: After a machine is removed, each remaining machine's remove button names that machine

Sat above the scenario.

```text
APP DEFECT, seen in the device run of 2026-10-26: after "#MCA0082 / . dup prod." is removed, the row left, "#MCA0084 /
. monitor", carries machinePopup_removeBtn_MCA0082 and machinePopup_machineImage_MCA0082 until the popup is reopened.
```
