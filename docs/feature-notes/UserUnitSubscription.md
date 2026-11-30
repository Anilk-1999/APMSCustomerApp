# Notes: src/test/resources/features/CustomerLogin/Configurations/Users/UserUnitSubscription.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## About the feature (top of the file, above the Background)

```text
Unit Subscription is reached by long-pressing a User record in the list and choosing it from
the Action Menus bottom sheet. The popup is READ-ONLY: it lists the units the User is
subscribed to and offers nothing but a Close "X".

Trimmed from 12 scenarios to 4 (2026-10-11). Because the popup only displays, most of the
original set re-opened it to assert one thing each — the Action Menu offered the option, the
popup opened, it carried the User code, its UI elements were present — all of which are true
of the same single opening. Those are merged below, so every assertion still runs.

Dropped: rapid open/close and large-list scrolling edge cases, and the duplicate "closes via
X" scenario, which the merged scenarios already exercise on every exit.
```

## Section "Opening it, and what it shows" - Scenario: Unit Subscription opens from the Action Menu and lists the assigned units

Sat above the line `And Unit Subscription popup should carry the User code`.

```text
Measured: the popup carries the User's own code, so it can be proved to belong to the
record that was long-pressed rather than to whichever record happens to be on screen.
```

## Section "Opening it, and what it shows" - Scenario: A newly created User is already subscribed to the unit it was created in

Sat above the scenario.

```text
Measured on build 1.0.20/35: a freshly created User is NOT unsubscribed — the app subscribes
it to the unit it was created in, and the popup lists that unit. This scenario used to claim
the opposite and assert an empty state, which the app never shows.
```
