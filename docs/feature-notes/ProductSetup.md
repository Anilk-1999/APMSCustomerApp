# Notes: src/test/resources/features/CustomerLogin/Insights/Machines/HmiProductionFlow/ProductSetup.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## Feature description (the full original; the feature now carries a shorter one)

```text
From IDLE the operator taps Machine Setup, picks a setup type, a job sheet and one of its products, and confirms
"Start machine setup?" (it also starts by itself when its countdown ends). SETUP shows the Product Setup Timer and
the job sheet. Hold Setup pauses the setup until RESUME SETUP; Exit Setup returns to IDLE after an exit reason. When
the timer reaches zero, "Time completed" locks the screen until the setup is extended (by the setup type's time or
a custom time). Setup Verification shows the approvers with a QR each: the customer app's QR Scan reads the QR and
shows a 4-digit code, which is typed on the HMI to approve the setup.
Every HMI step is checked again in the customer app: notifications, the status card and Control Plan Logs.

Test data - nothing is fixed here; the run finds it first and prints it in the report:
  <machine>, <unit>   the machine the HMI is registered to, and its unit
  <team>, <lead>      the operator team that signs in, and its team lead
  <setup type>        the setup type of the machine with the shortest Product Setup time; <setup type time> that time
  <long setup type>   the shortest one of at least 3 minutes (used where the QR scan in the customer app needs time)
  <full flow setup type>   the shortest one of at least 6 minutes: a whole setup up to the first piece approval fits in
                      its time; <full flow setup type time> that time
  <job sheet>, <product>   a job sheet the run creates in the customer app for this machine, and its product
  <approver>          the user the customer app is logged in as; <setup approval type> how the machine's Control
                      Plan lets the setup verification be approved (Self, Team or Role)
  <hold reason>, <exit reason>   the first reason the HMI lists when the setup is held or exited
  <serial>            the raw material serial the run's job sheet was created with
  These are noted while the full flow runs:
  <raw material>      the raw material the HMI offers for the job sheet (the first one)
  <scrap>, <scrap unit>   the first scrap the HMI scrap entry lists, and its unit
  <rejection reason>  the first reason the HMI rejection entry lists
  <scrap qty>, <rejected pcs>   a random quantity (2 to 9) typed on the HMI for the scrap and the rejection, new each time
  <conversion>, <conversion unit>   the product's conversion value as the HMI shows it before the approval
```

## Section "Positive - every saved value is read back" - Scenario: Exit with a reason returns to IDLE, and the customer app shows Idle and the Product Setup End

Sat above the scenario.

```text
User, 2026-11-11: an exited setup also sends "Product Setup End".
```
