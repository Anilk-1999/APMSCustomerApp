# Notes: src/test/resources/features/CustomerLogin/Configurations/Reasons/ReasonCreation.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## Feature description (the full original; the feature now carries a shorter one)

```text
A Reason is a Reason Name dropdown, one or more Reason Types, a Reason Group dropdown and a Timeout switch whose Stop
Trigger is a duration set on hour, minute and second wheels. Reason Types are ticked in the Select Reason Types sheet
(opened by the + beside "Reason Types") and listed on the form, three at a time with Show More for the rest. The
Reason Group dropdown offers the groups of the picked types, and a group that no picked type has is cleared.
A Reason Name comes from a fixed pool: a saved Reason takes its name out of the Reason Name dropdown until the Reason
is deleted. So every scenario that creates a Reason deletes it again, and the Background deletes any Reason an earlier
scenario created and left behind. The suite deletes only Reasons it created, known by their #ID.

A delete asks twice (Delete Confirmation, then Review Deletion) and is queued: the Reason stays listed as "Delete
Pending" until the queue runs, about a minute later, and only then gives its name back.

A Reason counts as created only when the Add popup gives way to the list, the list count rises by one, the row
shows the Reason as Active with the saved Reason Types and Reason Group, and View Reason shows the saved Name, Types,
Group, Timeout and Stop Trigger. Reason Types are compared as a set: the row lists them in another order than the form. A refused save counts as passed only when the app names the problem and the list
count is unchanged. Creating a Reason shows no success message (Update shows "Record updated successfully"); one
scenario tagged appdefect holds that until the app confirms a create.
```

## Section "Positive" - Scenario: Creating a Reason confirms the save with a success banner

Sat above the scenario.

```text
APP DEFECT, seen by diagnostics/ProbeReasonCreateBanner on 2026-10-25: after Submit the list returns with the new
Reason and no banner at all, where every other module confirms a create with "Record created successfully".
```

## Section "Edge cases" - Scenario: A deleted Reason's name stays out of the Reason Name dropdown until its delete has run

Sat above the scenario.

```text
APP DEFECT, seen in the device run of 2026-10-25: the name comes back to the dropdown as soon as the delete is
queued, a Reason saved under it gets the deleted Reason's #ID, and the queued delete then removes that new Reason too.
```
