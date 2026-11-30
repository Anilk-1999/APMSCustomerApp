# Notes: src/test/resources/features/CustomerLogin/Insights/Machines/HmiProductionFlow/OperatorLoginAndLogout.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## Feature description (the full original; the feature now carries a shorter one)

```text
The operator signs in and out on the machine's HMI; every step is checked again in the customer app (the machine's
Notifications, its Information status card, Team Attendance and Attendance Details).
On LOGOFF the HMI lists the operator teams of the machine. Tapping a team signs its team lead in at once and opens
"Team Attendance", where the lead marks the other members present (or absent again) and saves. IDLE shows who is
signed in, an auto-logout countdown and four tiles. Log out asks for a logout reason and returns to LOGOFF.

Test data - nothing is fixed here; the run finds it first and prints it in the report:
  <machine>          the machine the HMI is registered to
  <unit>             the unit the customer app's notifications name
  <team>, <lead>     the machine's operator team with the most members, and its team lead
  <member 1>, <member 2>   two other members of that team, as the HMI lists them; <members> how many
                   members it has besides the lead
  <other team>, <other lead>   another operator team of the machine, and its lead
  <logout reason>, <logout reason 2>   the first and second logout reasons the HMI lists
  <logout search>    a word that only one logout reason has: <logout search reason>
Numbers that come from the configuration (how many members, how many teams) are never written here: they are
compared with what the HMI and the customer app show.
```

## Section "Edge cases" - Scenario: Restarting the HMI app at IDLE starts it again on LOGOFF with no team signed in

Sat above the scenario.

```text
User, 2026-11-11: after a crash or an app restart, in any status, the HMI starts again on LOGOFF; the operator
login is not kept.
```

## Section "Edge cases" - Scenario: The machine view team chip counts the members present the same way the HMI does

Sat above the scenario.

```text
User, 2026-11-11: with the lead and one member present the chip should read 2/3; it reads 3/3 (finding F16).
```
