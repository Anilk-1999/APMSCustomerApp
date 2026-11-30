# Notes: src/test/resources/features/CustomerLogin/Configurations/ProductSetupTypes/ProductSetupMachineSubscription.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## About the feature (top of the file, above the Background)

```text
Long press a Product Setup Type row -> Action Menus -> "Machine Subscription".

Read off the app (2026-10-08):
  The Action Menus sheet offers ONE option here, unlike the Products list which offers two.
  The popup shows "Add Machines <count>", a "+", a "No results found" empty state and Submit.
  The "+" opens a "Select Machines" sheet: a "Search machine name" box, a Select All button
  that flips to "Deselect All", and rows showing the machine NAME only. Its Submit stays
  disabled until something is ticked, and a "<n> selected" counter with a "Clear" link appears
  once it is.
  A subscribed row carries the machine's CODE and name (#MCA1538 / .aaaaa) plus a delete icon.
  Closing the popup with unsaved changes raises the Confirmation Alert — unlike the Products
  scrap popup, whose X is inert in that state.

ONE Product Setup Type serves the whole feature; each scenario puts THAT record into the state
it needs instead of creating another.
```

## Section "Adding machines" - Scenario: Select All after a search subscribes exactly the machines it ticked

Sat above the scenario.

```text
Select All takes every machine the tenant has — 372 of them — so the list is narrowed to one
machine first. That keeps the subscription small while still proving the whole Select All
path: it respects the filter, the sheet hands over what it ticked, and the save keeps it.
```

## Section "Removing machines" - Scenario: Delete a single machine from the subscription

Sat above the scenario.

```text
The popup drops a DIFFERENT row than the icon tapped, so what the screen loses is only
counted here; which machine actually went is proved after the save, where the app is right.
The defect itself is held by the @appdefect scenario at the end of this file.
```

## Section "Edge cases - repeated taps" - Scenario: Rapid delete icon clicks remove the machine only once

Sat above the scenario.

```text
App defect (docs/PRODUCT_SETUP_TYPE_DEFECTS.md 5): three taps 150 ms apart on one delete icon
removed TWO machines in three runs on 1.0.22, because the dialog re-centres after the first
removal and the next tap lands on another row's icon.
```

## Section "Edge cases - repeated taps" - Scenario: The popup drops the machine whose delete icon was tapped

Sat above the scenario.

```text
APP DEFECT, proved by diagnostics/ProbeDeleteWrongRow on 2026-10-08: tapping
mcSubsPopup_removeBtn_MCA0081 left the popup showing [MCA0082, MCA0081] — it had dropped
MCA0073 — while the save removed MCA0081, the machine whose icon was tapped. The backend is
right and the list on screen is wrong, the same defect the Products scrap popup carries.
```
