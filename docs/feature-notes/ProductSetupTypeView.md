# Notes: src/test/resources/features/CustomerLogin/Configurations/ProductSetupTypes/ProductSetupTypeView.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## About the feature (top of the file, above the Background)

```text
Tapping a row opens the read-only View Product Setup Type popup.

Read off the app (2026-10-08):
  It renders the SAME addProductSetup_* ids as the Add and Edit forms, but the fields come
  back as android.view.View instead of EditText, and the popup carries NO action button at
  all — no Save, no Submit, no Duplicate — and no avatar pencil. The only control is the
  close X, productSetupTitle_close. The record's id (#STA0029) IS shown here, unlike the
  View Product popup in the Products module.

The screen takes no input, so it needs no input scenarios: what is worth asserting is that
every field is shown, that nothing on it can be changed, and that the values are the ones the
record was created with.

Read-only is proved by the class and the enabled flag, never by typing and reading back:
sendKeys mutates the accessibility node of a disabled View even though the app ignores it.
```
