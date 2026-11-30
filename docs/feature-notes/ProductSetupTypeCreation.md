# Notes: src/test/resources/features/CustomerLogin/Configurations/ProductSetupTypes/ProductSetupTypeCreation.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## About the feature (top of the file, above the Background)

```text
Account Preferences -> Configurations -> Product -> Product Setup Types -> Add.

The Add popup, read off the app and the ids it publishes (2026-10-08):
  productSetupTitle_close                 the close X (NOT popupTitleMain_close)
  addProductSetup_profileImage            the avatar
  addProductSetup_editProfileImageBtn     its pencil -> Take a Photo / Choose from Gallery
  addProductSetup_nameField               "Product Setup Name *"   mandatory
  addProductSetup_descriptionField        "Description"            optional
  addProductSetup_mcOutputTimeField       "Machine Output Timer *" mandatory, opens a picker
  addProductSetup_productSetupTimeField   "Product Setup Timer *"  mandatory, opens a picker
  addProductSetup_submitBtn               Submit

Neither timer field is clickable and neither has a tappable child: the whole popup body is one
clickable View, so a timer is opened by tapping where its field is painted.

The timer fields open a "Select Duration" popup: hour / minute / second wheels, a 00:00:00
readout and Save. The app refuses anything under a minute with the alert
"Duration should be at least 1 minute" — records in the list showing seconds pre-date the rule.

A list row carries its id, name, status and both timers in one content-desc:
  "#STA0029 | bdbsbbd | Active | 01h 00m | Machine Output Timer | 00h 02m | Product Setup Timer"
Every row shares the id productSetupWidget_card_, so a record is found by its name, never by
an indexed id.
```

## Section "Image" - Scenario: Create Product Setup Type with an image

Sat above the scenario.

```text
@realdevice: the gallery hands back to the app on a handset but not on the emulator, where the
picker closes and the chosen file never reaches the form. Same limitation as the Products
image and PDF scenarios.
```
