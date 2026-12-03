# Units (Configurations) — app defects and behaviour notes for the automation

Collected while automating Configurations > Units on 2026-12-01..03 (QA build com.apms.ai.qa 1.0.26-qa.92, stage, unit
"Apms Stage Test", Android 15 emulator). The Units list, View Unit, Unit settings, Machine Sort, Notification and
Process Email flows work. Every test change to the unit was put back and read back after each scenario.

## Defects

### 1. View Unit > Address: the address fields carry the Contact Info labels

| Steps | Expected | Actual |
|---|---|---|
| Configurations > Units > tap a unit > View Unit > Next > Next (Address page) | "Address Line 1" and "Address Line 2" are labelled as address fields | **Address Line 1 is labelled "Contact Name \*", Address Line 2 is labelled "Contact Email \*"** |

Pin Code, City, State and Country carry their own labels. Ids: `addUnits_addressLine1Field` (hint "Contact Name *"),
`addUnits_addressLine2Field` (hint "Contact Email *").
Automation: "The Address page of View Unit labels its own fields" (UnitList.feature, tagged `@appdefect` until fixed).

### 2. A banner covers the screen's back arrow and swallows the tap

| Steps | Expected | Actual |
|---|---|---|
| Unit settings: enter Downtime (Days) 0, Submit, tap the back arrow while "must be between 1 and 30" shows | the back arrow responds | **nothing happens; the tap lands on the banner** |
| Machine Sort: move a machine, Submit, tap the back arrow while "Record updated successfully" shows | the back arrow responds | **nothing happens until the banner goes** |

The same happens on Add New Machine (known since June). A user who taps back at once has to tap again. The automation
waits for the banner to go before tapping back.

## Behaviour notes (not defects, checked by the scenarios)

- A unit's settings are the defaults of every **new** machine (Add New Machine starts with them); an existing machine
  keeps its own settings (Machines > Action Menus > Settings > Machine). Checked for every setting both screens share.
- Unit settings: Submit closes the screen with "Success / Record updated successfully". An empty Downtime (Days) shows
  "This field is required" under the field (no banner); Maintenance Stop Days 31 shows "Value must be ≤ 30" while
  typing. Leaving after a refused value asks the Confirmation Alert.
- Allowed Roles is hidden while User Login On HMI is off. Switching off Stop Machine on Target Quantity disables (does
  not hide) Target Stop Threshold and Target Quantity Tolerance. Switching off Enable Authorization Feature hides
  Downtime (Days).
- Machine Sort: Submit shows only after a machine is moved. Pulling the list down at its top with a move pending asks
  "Do You Want To Save The Changes?" (Refresh / Save). The saved order is the order of the All tab of the M1 Machines
  screen.
- Notification Setting: a switched event is saved only by Submit; leaving before Submit asks the Confirmation Alert.
- Process Email: text that is not an email address does not become a recipient; leaving after only typing in a search
  box asks nothing.
- Closing the Units Sort popup after choosing an option asks the Confirmation Alert; with no choice made it closes at once.
