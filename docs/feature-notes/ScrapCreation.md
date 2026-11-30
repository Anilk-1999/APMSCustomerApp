# Notes: src/test/resources/features/CustomerLogin/Configurations/Scraps/ScrapCreation.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## About the feature (top of the file, above the Background)

```text
Read off the live screens and measured on the device on 2026-10-09 (build 1.0.20/35),
by diagnostics/ProbeScrapForm and diagnostics/ProbeScrapEdit.

  The Add form is a POPUP titled "Add New Scrap Item", closed by popupTitle_close.
  Fields: Scrap Name * (scrapForm_nameField), Description (scrapForm_descriptionField),
  Scrap Type *, Matrics, UOM * (three dropdowns with no ids, found by their labels), an
  optional image tile (addImageTile_addBtn) and Submit. App v1.0.21 and APMS__07 renamed the
  two fields addScrap_nameField and addScrap_descriptionField.

  Each dropdown is a Button whose LABEL carries its own selection: "Scrap Type *" while
  nothing is chosen, "Scrap Type *\nProcess" afterwards. Matrics starts at "Matrics\nNone".
  An open dropdown is an overlay that REPLACES the rest of the tree with its options and a
  full-screen "Dismiss" barrier; choosing an option closes it.

  Scrap Type offers Process, Damage, Rejected.
  Matrics offers None, Length, Scraps, Weight (Scraps added in APMS__07; its only unit is "Each").
  UOM offers all thirteen units while Matrics is None — Centimeter, Grams, Kilo grams,
  Kilometer, Liter, Meters, Milligram, Milliliter, Millimeter, Nos, Piece, Set, Unit.

  MATRICS DRIVES UOM. Choosing Length sets UOM to "Meters" on the spot and the UOM dropdown
  then offers Meters alone; choosing Weight sets it to "Grams" and offers Grams and Kilo
  grams. UOM is never disabled — it is opened before Matrics is touched in the first UI
  scenario below, and it opens.

  Measured caps: Scrap Name keeps 50 characters, Description keeps 250.
  Every mandatory field is refused with the SAME message, "This field is required", and the
  popup stays open. Each of the three draws its OWN error line beneath it, so an empty submit
  shows exactly three — one under Scrap Name, one under Scrap Type, one under UOM. A
  dropdown ALSO carries the message inside its own label ("Scrap Type *, This field is
  required"), so the label says which control failed while the lines say how many did.
  Matrics is optional and never complains, and neither does Description.

  Because all three lines are identical, the Scrap Name's is told apart by position: it is
  the only one that sits ABOVE the Scrap Type control.

  Where the message lands inside a dropdown's label depends on whether that dropdown already
  holds a value. Empty, it joins the caption: "Scrap Type *, This field is required". Filled,
  it joins the VALUE instead, on line two: "UOM *" over "Meters, This field is required" — so
  reading the selection means taking line two and stripping the message off it.

  Closing the form after any change raises a Confirmation Alert reading "Are you sure you
  want to exit? Any unsaved changes will be lost." with a "Yes, Exit" button; an untouched
  form closes on the first tap.

  DUPLICATE NAMES ARE ALLOWED (measured: the list went from 4 records to 5 on a submit that
  reused an existing name). No scenario may assert that a duplicate is prevented.

  The list row reads "#SCA0439\nScrap_4614\nActive\nRejected\nScrap Type\nLength\nMetric\nm\nUom" — code,
  name, status, scrap type, metric and the UOM in its short form. APMS__07 added the status line;
  the popups still carry no Status.
```

## Section "Positive" - Scenario: A second Scrap may carry a name that already exists

Sat above the scenario.

```text
Duplicate names are allowed, so this proves the SECOND record is really created rather than
that the app refuses it.
```

## Section "Negative" - Scenario: The UOM error clears once Matrics fills the unit

Sat above the scenario.

```text
@appdefect — measured 2026-10-10: after an empty submit, typing a name clears the Scrap Name
error and choosing a type clears the Scrap Type error, but the UOM error SURVIVES being
satisfied. Choosing Matrics "Length" fills the unit, and the control still reads
"UOM *" over "Meters, This field is required". The user is told a field is missing while it
plainly holds a value. Remove the tag once the UOM error clears like the other two.
```

## Section "Boundary values (BVA)" - Scenario Outline: The Scrap Name field holds <kept> characters when <typed> are typed

Sat above the scenario.

```text
Measured limits: Scrap Name keeps 50 characters, Description keeps 250. Each field is walked
at min-1, min, min+1, max-1, max and max+1.
```

## Section "Boundary values (BVA)" - Scenario: A Scrap with a one character name is accepted

Sat above the scenario.

```text
A one-character name cannot be located by searching for it: a single character matches
almost every record in the unit and the list renders only about four of them. The boundary is
therefore proved on the form and by the count, not by reading the row back.
```

## Section "Edge cases" - Scenario: A Scrap created while a filter is applied is kept and shows once the filter is cleared

Sat above the scenario.

```text
@appdefect — diagnostics/ProbeScrapFilterChip, 2026-10-09: no filter chip ever reports
selected=true, before or after a tap or a centre tap, and Apply then leaves the list showing
ZERO rows while the header still reads "Scraps / 134". Remove the tag once the app filters.
```

## Section "Image" - Scenario: Create a Scrap with an image

Sat above the scenario.

```text
@realdevice: the gallery hands the chosen image back on a handset but not on the emulator,
where the picker closes with nothing reaching the form and takes the next scenarios with it.
```

## Section "List screen" - Scenario: Closing the Sort popup leaves the order alone

Sat above the scenario.

```text
The Sort popup reopens showing the order already in force and treats that as an unsaved
change, so its close X asks before discarding it — the same as the Filter popup. A sort is
applied here first so the popup always has a selection to discard; relying on one left by an
earlier scenario made this pass in the suite and fail when run on its own.
```

## Section "List screen" - Scenario: Filtering by the metric Length lists only Length scraps

Sat above the scenario.

```text
@appdefect — diagnostics/ProbeScrapFilterChip, 2026-10-09: no filter chip ever reports
selected=true, before or after a tap or a centre tap, and Apply then leaves the list showing
ZERO rows while the header still reads "Scraps / 134". Remove the tag once the app filters.
```

## Section "List screen" - Scenario: Filtering by the scrap type Process lists only Process scraps

Sat above the scenario.

```text
@appdefect — diagnostics/ProbeScrapFilterChip, 2026-10-09: no filter chip ever reports
selected=true, before or after a tap or a centre tap, and Apply then leaves the list showing
ZERO rows while the header still reads "Scraps / 134". Remove the tag once the app filters.
```

## Section "List screen" - Scenario: Closing the Filter popup leaves the list unfiltered

Sat above the scenario.

```text
Choosing a chip counts as an unsaved change, so the close X asks before discarding it — even
though the chip itself never reports selected=true. The tap IS registered; only its state is
unpublished (SCRAP_DEFECTS item 6).
```
