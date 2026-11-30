# HMI end to end - notes

Features: `Insights/Machines/HmiEndToEnd/RegisterToProductionAndLogout.feature` (runner `HmiFullJourneyRunner`; the same scenario is also the first of HmiEndToEndScenarios.feature) and
`RegisterToProductSetup.feature` (runner `HmiEndToEndRunner`, tag `@hmidemo`).

An engineer registers the HMI, then an operator team runs one job sheet with two products through setup, production
entries, stops, a job switch, a second setup, an operator change, exit and logout. Every HMI action is read back in the
customer app, and the job sheet is completed there at the end. Known app defects are recorded ("..., else an app defect
is recorded") and listed when the scenario ends; they do not stop it.

## Placeholders

All are loaded from the HMI settings or found by the run; none is fixed in the features.

| Placeholder | Meaning |
|---|---|
| `<machine>`, `<unit>`, `<client>` | the machine the HMI is registered to, its unit and client (`hmi-settings.properties`) |
| `<plc ...>`, `<... register>`, `<word order>` | the machine's PLC connection and registers (`hmi-settings.properties`) |
| `<team>`, `<lead>` | the operator team that signs in, and its lead |
| `<other team>`, `<other lead>` | the team that takes over on WAITING, and its lead |
| `<job sheet>` | the run's job sheet, created at the start with two products |
| `<product>`, `<serial>` | the product being run and its raw material serial |
| `<second product>`, `<previous product>` | the job sheet's other product; after the switch, the first one |
| `<full flow setup type>` | a setup type of at least 6 minutes |
| `<approver>`, `<setup approval type>` | the customer app user who approves the Control Plan checks, and how (Self, Team, Role) |
| `<stop reason>`, `<logout reason>` | the reasons picked on the HMI |
| `<scrap qty>`, `<rejected pcs>` | random quantities entered on the HMI |

## Lists read from the app, never fixed in the features (user, 2026-11-18)

- Control Plan checks: every card the machine's Control Plan shows is switched on.
- Sync data: the APIs counted by "Ready to sync N APIs" must all sync ("All N APIs synced", "N of N succeeded.").
- Verify data: every "Dataset k of N" is walked; known layouts (Alarms, Product, Health columns) are checked exactly,
  a new dataset by its "#" header.
- Register mapping: healths by their sort position; registers follow from each health's width.
- Team login: exactly the operator teams subscribed to the machine in the customer app.
