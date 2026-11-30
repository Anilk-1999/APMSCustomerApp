# Notes: src/test/resources/features/CustomerLogin/Configurations/Products/ProductCreation.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## About the feature (top of the file, above the Background)

```text
Add New Product is a POPUP (not a full screen) opened from the Products list "+ Add" control.
Its header carries the title and a Close "X"; the Submit button is pinned to the bottom of the
popup and stays visible while the body scrolls.

Fields, in the order they appear:
  Product Name *      input
  Product Code        input, optional
  Product Group       dropdown, optional — opens EMPTY, no default selection
  Description         multi-line input, optional
  Product UOM *       dropdown — defaults to "Nos"
  Conversion Value *  numeric input
  Conversion UOM *    dropdown — defaults to "Nos"
Then three optional sections, each with its own control:
  Raw Materials          "+"  -> Raw Material List bottom sheet
  Machine Subscription   "+"  -> Machine List bottom sheet
  Upload PDF             file icon

Because both UOM dropdowns open already set to "Nos", the minimal create is
Product Name + Conversion Value. A scenario that "leaves Conversion UOM empty" cannot exist.

IMAGE / AVATAR UPLOAD: the pencil above Product Name opens the APP'S OWN sheet — "Take a
Photo" / "Choose from Gallery", with a Dismiss scrim. Everything stays inside com.apms.ai,
so it can be asserted normally.
UPLOAD PDF: hands over to ANDROID'S OWN file picker (com.google.android.documentsui). The
app leaves the screen entirely, so the scenarios below go only as far as the handover and
back — picking a real file is the system picker's behaviour, not this app's.
(superseded note) File and image upload was once deferred app-wide; neither had scenarios
here beyond proving the control is on screen. Do not re-flag this.

CLOSING: Close "X" dismisses the popup and discards the data — the app raises NO Confirmation
Alert for Products, unlike Add New Machine and Add New User, which are full screens. Scenarios
here must not expect one.

OPEN QUESTIONS FOR THE DEV TEAM
  - Product Name maximum length is not published; "maximum length" below uses the generator's
    cap and asserts retention only. Confirm the real limit and this becomes a boundary test.
  - Product Code has no stated limit or format rule, and no duplicate rule — confirm whether a
    duplicate Product Code should be rejected the way a duplicate Product Name is.
  - Conversion Value: the app accepts non-numeric and negative input without an inline error,
    so those scenarios assert retention and a safe outcome, not a rejection. Confirm the
    intended rule and they become negative tests with a real expected message.
```

## About the feature (top of the file, above the Background)

```text
The "Product" step is not decoration. Account Preferences shows "Products" TWICE: an Insights
tile near the top, and the Configurations row under the "Product" group divider further down.
Scrolling to that divider first is what puts the right row on screen; without it the tile wins
and the run lands on the Insights Production screen instead of the Products list.
```

## Section "Create, search and check the created data" - Scenario: Created Product carries a Product ID with the PSA prefix

Sat above the line `And Product ID should start with hash PSA prefix`.

```text
Read off the LIST row. The View Product popup carries no identifier at all — confirmed
against the app on 2026-10-08, where the whole popup held only "View Product" and
"Duplicate" besides its fields.
```

## Section "Duplicate creation" - Scenario: A Product can be created with a name that already exists

Sat above the scenario.

```text
The app ALLOWS duplicate Product names by design — confirmed against the live list, which
holds three records all named "claude P2". So this asserts the second one is created, not
that it is refused.
```

## Section "Duplicate creation" - Scenario: Create Product reusing an existing Product Code with a new Product Name

Sat above the scenario.

```text
The first Product is created HERE, with a Product Code, because the code it is given is the
one the second Product then reuses. The shared "already created a Product" background fills
the two mandatory fields only, so there would be no code to reuse.
```

## Section "Boundary / edge - Conversion Value (strict retention)" - Scenario: Non-numeric Conversion Value is refused with an inline format error

Sat above the scenario.

```text
A Conversion Value the app cannot parse is flagged INLINE: the field turns red and
"Invalid format" appears beneath it. The popup stays open and nothing is created.
```

## Section "Boundary / edge - Conversion Value (strict retention)" - Scenario: A Conversion Value with too many digits is refused

Sat above the scenario.

```text
The app allows four digits before the decimal point and says so itself:
"Maximum 4 digits allowed before decimal". Confirmed against the app on 2026-10-08.
```

## Section "Image and PDF upload" (its header block)

```text
IMAGE AND PDF UPLOAD

@realdevice: both controls hand over to a picker outside the app — the image pencil to the
app's own sheet and then the gallery, Upload PDF to Android's file picker. On the emulator
the handover completes and the picker closes, but the chosen file never arrives on the form;
on a real handset it does. Tried there without success: four tap targets, two gesture types,
both picker views, and both a stub and a real 700KB PDF. Run these on a handset.
```
