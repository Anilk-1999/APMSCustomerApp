# Notes: src/test/resources/features/CustomerLogin/Configurations/Products/ProductView.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## About the feature (top of the file, above the Background)

```text
Tapping a Product record opens the read-only View Product popup.

Read off the View Product screen (2026-10-06):
  Every field is read-only. The same addProduct_* ids as the Add/Edit form, but rendered as
  android.view.View with enabled=false; the three dropdowns are Buttons with clickable=false.
  Raw Materials, Machine Subscription and Upload PDF list their rows WITHOUT a delete icon
  and WITHOUT a "+" button, unlike Edit, and those rows are plain Views, not clickable.
  The avatar has NO edit pencil, unlike Edit.
  The bottom action button is "Duplicate". There is NO Save button.

The screen takes no input, so it needs no input scenarios. What is worth asserting is that
every field is shown, that nothing on it can be changed, that the values belong to the
Product that was created, and that Duplicate carries them into a new Add popup.

Read-only is proved by the enabled/clickable flags, never by typing and re-reading the text:
sendKeys mutates the accessibility node of these disabled Views even though the app ignores
the input, so a text comparison fails on a field that is genuinely locked.
```

## Section "Open - search, tap the record, every field is shown" - Scenario: Search and open View Product popup and verify every field

Sat above the line `And Product Name field should be visible`.

```text
No Product ID here: the popup carries none. The old assertion passed only because the
filtered list row BEHIND the popup still matched "#PSA" — confirmed on 2026-10-08.
```

## Section "Data accuracy - the values belong to this Product" - Scenario: Displayed values match the Product that was created

Sat above the scenario.

```text
Every field is filled at creation and every one is read back here. A Product created with the
two mandatory fields alone can only prove "this is not blank", which passes on a screen
showing somebody else's data.
```
