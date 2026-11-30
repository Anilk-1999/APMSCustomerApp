# Notes: src/test/resources/features/CustomerLogin/Configurations/ProductSetupTypes/ProductSetupTypeUpdate.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## About the feature (top of the file, above the Background)

```text
A right-to-left swipe on a row reveals Edit and Delete; Edit opens the form with its values.

Read off the app (2026-10-08):
  The swipe actions carry ids: productSetupWidget_card__edit and productSetupWidget_card__delete.
  The Edit popup renders the SAME addProductSetup_* ids as Add, with the fields as EditText and
  their values already in them, shows the record's id (#STA0866) above the name, and its action
  button reads "Save" rather than "Submit".
  Both timers keep opening the Select Duration picker, and the "at least 1 minute" rule applies
  here too.
  Closing with unsaved changes raises the Confirmation Alert.

Delete is only checked for being OFFERED. The delete flows for every module are being written
together later, because deletion here is tied to cron behaviour.
```

## Section "Image on the Edit form" - Scenario: Change the image on an existing Product Setup Type

Sat above the scenario.

```text
@realdevice: the gallery hands back to the app on a handset but not on the emulator.
```

## Section "Edge cases" - Scenario: The Edit form shows the record id

Sat above the scenario.

```text
The Edit form does NOT show the record id. diagnostics/ProbeRecordIdOnForms, 2026-10-08: with
the Edit popup open the whole accessibility tree holds no node mentioning "STA" at all, while
the View popup of the same record carries "#STA0066" at [53,533][179,568]. The step below
passed until the list behind the popup stopped being in the tree — it had been matching a
LIST ROW, whose description also begins with the same id. Raised with the dev team in
docs/PRODUCT_SETUP_TYPE_DEFECTS.md: View shows the id, Edit does not.
```
