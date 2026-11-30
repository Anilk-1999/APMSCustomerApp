# Notes: src/test/resources/features/CustomerLogin/Configurations/RawMaterials/RawMaterialCreation.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## About the feature (top of the file, above the Background)

```text
Read off the live screens and measured on the device on 2026-10-09 (build 1.0.20/35):

  The Add form is a POPUP titled "Add New Raw Material", closed by popupTitle_close.
  Fields: Name * (rawMaterialForm_nameField), UOM * (a dropdown with no id, found by its
  label), Description (rawMaterialForm_descriptionField), an optional image tile
  (addImageTile_addBtn) and Submit. App v1.0.21 and APMS__07 renamed the two fields
  addRawMaterial_nameField and addRawMaterial_descriptionField, and the list's Add, Search, Sort
  and Filter now carry the shared bottomBarConf_* ids instead of rawMaterialPage_*.

  The UOM control is a Button whose LABEL carries the selection: "UOM *" while nothing is
  chosen, "UOM *\nKilo grams" afterwards. Its options open in a bottom sheet of nine —
  Centimeter, Grams, Kilo grams, Kilometer, Liter, Meters, Milligram, Milliliter, Millimeter —
  none of which carries an id.

  Measured caps: Name keeps 50 characters, Description keeps 250.
  Validation wording differs per field: Name says "This field is required", UOM says
  "Please select a UOM". The message is also APPENDED to the field's own hint.

  DUPLICATE NAMES ARE ALLOWED BY DESIGN (confirmed by the user, and measured: the list went
  from 11 to 12 records). No scenario may assert that a duplicate is prevented.
```

## Section "Positive" - Scenario: A second Raw Material may carry a name that already exists

Sat above the scenario.

```text
Duplicate names are allowed by design, so this proves the SECOND record is really created
rather than that the app refuses it.
```

## Section "Image" - Scenario: Create a Raw Material with an image

Sat above the scenario.

```text
@realdevice: the gallery hands the chosen image back on a handset but not on the emulator,
where the picker closes with nothing reaching the form and takes the next scenarios with it.
```

## Section "List screen" - Scenario: Filtering by Active keeps the active Raw Materials

Sat above the scenario.

```text
@appfieldmissing: the Status chip is gone in this build and returns in the next APK
(confirmed by the product owner). diagnostics/ProbeRawMaterialFilter, 2026-10-09: the chip
reads selected=false before AND after it is tapped, and Apply then leaves the screen off the
list altogether — so the filter cannot be exercised, and a scenario that tried left every
later one looking at an empty list.

The list is virtualised and holds the whole unit, so when this is re-enabled the record is
looked for THROUGH the filter with a search rather than by reading the rendered rows.
```
