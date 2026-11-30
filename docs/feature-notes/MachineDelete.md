# Notes: src/test/resources/features/CustomerLogin/Configurations/Machines/MachineDelete.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## About the feature (top of the file, above the Background)

```text
EXCLUDED FROM RUNS — the app has no Machine delete yet.
Verified twice on the 2026-09-24 build: swiping a row reveals only "Edit | Duplicate", and the
long-press Action Menus sheet offers no Delete either. The scenarios are kept as written so
they can be switched back on the moment the feature ships: drop the @notimplemented tag (the
MachinesTestRunner excludes it via tags = "not @notimplemented").
```

## About the feature (top of the file, above the Background)

```text
Swipe a Machine record right-to-left reveals Edit and Delete options.
Clicking Delete opens the Delete Confirmation popup. Confirming removes the Machine permanently.
```
