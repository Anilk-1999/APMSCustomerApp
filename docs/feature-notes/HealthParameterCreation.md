# Notes: src/test/resources/features/CustomerLogin/Configurations/HealthParameters/HealthParameterCreation.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## Section "Negative" - Scenario Outline: A <source> Parameter Name search with no match offers nothing

Sat above the line `Examples:`.

```text
Not Digital Duration or Digital Meter: their Parameter Name lists are too short for the app to offer a
search box (1 and 2 options, probed 2026-10-19); removed at the user's request.
```

## Section "Edge cases" - Scenario: A new Manual reminder opens with its defaults — Mon, User Notification 05, Hrs 12 and Trigger to HMI 05

Sat above the scenario.

```text
APP DIFFERS FROM THE DEFAULT: a new reminder should open with day Mon, User Notification 05, Manual Health
Reminder 12 and Trigger to HMI 05 (user, 2026-10-19). It reopens with values from earlier reminders instead:
Hrs read 12 in run162 and run164 but 1 in run163 and run165, with nothing in the suite submitting 1.
```

## Section "Edge cases" - Scenario: The reminder summary shows the minutes its wheels hold once Set Machine Stop Trigger is on

Sat above the scenario.

```text
APP DEFECT: with Set Machine Stop Trigger on, the reminder summary reads "Trigger timeout: 0 minutes,
Stop timeout: 0 minutes" while both wheels show 05; the saved Set Reminder field then reads 5 minutes.
```

## Section "Boundary values (BVA)" - Examples:

Sat above the scenario.

```text
APP DIFFERS FROM THE SPEC: both minute wheels offer 05 to 30 in steps of 5; the spec says 1 to 35.
```
