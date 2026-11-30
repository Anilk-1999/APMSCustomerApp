# Notes: src/test/resources/features/CustomerLogin/Configurations/Products/ProductUpdate.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## About the feature (top of the file, above the Background)

```text
Swipe a Product record right-to-left to reveal Edit / Delete / Duplicate, then open Edit.

Read off the Edit Product screen (2026-10-06):
  EDITABLE      Product image (avatar + pencil), Product Name *, Product Code,
                Product Group, Description,
                Raw Materials (+ and a delete icon per row),
                Machine Subscription (+ and a delete icon per row),
                Upload PDF (upload icon, file row with a delete icon)
  READ-ONLY     Product ID (#PSA…), Product UOM *, Conversion Value *,
                Latest Conversion Value, Conversion UOM *

The four unit/conversion fields render greyed out: once a Product is created its units cannot
be changed from this screen. There is NO Status toggle. The action button is "Save".

Upload PDF takes ONE file only. Attaching a second raises a banner at the TOP of the screen:
"Limit Exceeded" / "Only one PDF is allowed." — not an inline field error.

@realdevice on the PDF scenarios: attaching one hands over to Android's file picker, and on
the emulator the picker closes without the file ever reaching the form (four tap targets, two
gesture types, both picker views and a real 700KB PDF all tried). Every scenario that needs a
Product with a PDF already on it therefore runs on a handset, not here.
```

## Section "Negative - validation" - Scenario: A Product can be renamed to a name that already exists

Sat above the scenario.

```text
Duplicate Product names are ALLOWED by design — confirmed against the live list, which holds
three records all named "claude P2". So renaming onto an existing name must SUCCEED.
```

## Section "Popup behaviour" - Scenario: Closing Edit with unsaved changes discards them without asking

Sat above the scenario.

```text
Edit Product closes WITHOUT asking, even with unsaved edits — unlike the Machine screens,
which raise a Confirmation Alert. Measured: the close X dismissed the popup directly.
```
