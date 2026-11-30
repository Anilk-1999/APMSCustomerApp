# Notes: src/test/resources/features/CustomerLogin/Configurations/Reasons/ReasonUpdate.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## Feature description (the full original; the feature now carries a shorter one)

```text
Each scenario edits the Reason this run created and shares, found by searching its name. Edit cannot change the
Reason Name: it is read-only, so the Reason keeps its name in the pool. Reason Types (added through the + sheet,
removed with each type's remove button), Reason Group, Timeout and the Stop Trigger can change. Adding a type keeps the
Reason Group; removing the type the group belongs to clears it. Unlike Add, turning Timeout on in Edit shows the Stop Trigger as "0s", and saving it so is
refused with "Time must be at least 1 minute".

An update counts as passed only when the app reports "Record updated successfully", the row keeps its ID and shows the saved
Reason Types and Reason Group, and View Reason shows the saved Name, Types, Group, Timeout and Stop Trigger. A refused
or abandoned edit counts as passed only when View still shows the Reason as it was saved before.
```
