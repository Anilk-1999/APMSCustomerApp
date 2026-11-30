# Notes: src/test/resources/features/CustomerLogin/Configurations/Scraps/ScrapProductSubscription.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## About the feature (top of the file, above the Background)

```text
Read off the live screens on 2026-10-09 (build 1.0.20/35) by diagnostics/ProbeScrapProductSubs.

  Long-pressing a Scrap row opens an "Action Menus" bottom sheet holding exactly ONE option,
  confBottomSheet_productSubscription ("Product Subscription"), over a "Scrim" that dismisses
  it. A swipe reveals Edit and Delete instead, so the gesture has to be a real long press.

  The popup's header is ONE node carrying the count on its third line:
  "Product Subscription\nAdd Products\n13\nNote: If enabled, scrap entry is mandatory on the HMI."

  Popup controls: scrapToProductSubs_addBtn, scrapToProductSubs_submitBtn, popupTitle_close,
  and one scrapToProductSubs_removeBtn_<PSA code> per subscribed row. The rows read
  "#PSA0027\n<product name>", and the remove button names its own product, so there is never
  any doubt which row was acted on.

  The popup PUBLISHES ITS TITLE BEFORE ITS BODY: for a moment the tree holds the title and
  popupTitle_close alone, with no header, no rows and no buttons. It counts as open only once
  scrapToProductSubs_addBtn is there.

  "+" opens a bottom sheet titled "Select Products" holding scrapProductSheet_searchField,
  scrapProductSheet_selectAllBtn, one scrapProductSheet_productTile_<id> per product and
  scrapProductSheet_submitBtn, over a "Dismiss" barrier. ALREADY-SUBSCRIBED PRODUCTS ARE LEFT
  OUT of the sheet — that is how the app prevents a duplicate — so the sheet offers fewer
  products than the unit holds.

  The sheet's title carries the selection: "Select Products" becomes
  "Select Products\n1 selected", and a "Clear" control appears beside Select All once
  anything is ticked.

  THE SHEET IS VIRTUALISED like the list: about five tiles are in the tree however many
  products it offers (measured: five rendered, Select All reported 208 selected). The tiles
  therefore cannot be counted or enumerated — the TITLE is the only honest count of the
  sheet, and any scenario that needs a known number of products narrows the sheet with its
  search first.

  A search that matches nothing leaves the sheet showing "No results found", and its search
  field is then not reliably in the accessibility tree — so the search cannot be undone from
  inside the sheet. Reopening the sheet is what restores it, and the sheet comes back
  unsearched with nothing ticked.

  The sheet's Submit is INERT until something is ticked: it does not close the sheet and adds
  nothing. Same as the Product -> Scrap direction, where the button reports clickable=false.

  The sheet's Submit puts the chosen products into the popup and the header count rises at
  once; the popup's own Submit is what saves.

  A REMOVAL IS ONLY HALF RIGHT ON SCREEN: the count falls by one, but the popup takes a
  DIFFERENT row off than the button that was tapped (SCRAP_DEFECTS item 8). The save does
  what was asked. So identity is asserted AFTER the submit, never on the display. Closing the popup with unsaved rows raises
  "Are you sure you want to exit? Any unsaved changes will be lost."

  ONE Scrap is created at the start and reused by every scenario, so the subscription starts
  empty and every count in this file is deterministic.
```

## Section "Positive - add products" - Scenario: A removed product is offered again only once the removal is saved

Sat above the scenario.

```text
The sheet decides what to offer from the SAVED subscription, not from what the popup is
currently holding, so a product removed but not yet submitted is still withheld. It becomes
available again only once the removal has been saved. Same contract as the Product -> Scrap
direction.
```

## Section "Positive - remove products" - Scenario: The remove button takes off the row it names

Sat above the scenario.

```text
@appdefect — diagnostics/ProbeScrapSubsWrongRow, 2026-10-10: tapping the remove button named
PSA0005 left [PSA0005] on screen and took the other row off. The SAVE is correct (reopening
showed [PSA0002]); only the display is wrong. Remove the tag once the popup takes off the row
whose button was tapped. The scenario below it proves the save, and runs.
```

## Section "Edge cases" - Scenario: Closing the popup with unsaved products asks before discarding them

Sat above the scenario.

```text
@appdefect — diagnostics/ProbeScrapSubsCloseX, 2026-10-10: with a product added but not
submitted, the popup's close X does nothing at all — three taps, no alert, no close. The user
cannot abandon the change. Remove the tag once the X offers a way out (SCRAP_DEFECTS item 9).
```

## Section "Edge cases" - Scenario: Dismissing the Confirmation Alert keeps the unsaved products

Sat above the scenario.

```text
@appdefect — diagnostics/ProbeScrapSubsCloseX, 2026-10-10: with a product added but not
submitted, the popup's close X does nothing at all — three taps, no alert, no close. The user
cannot abandon the change. Remove the tag once the X offers a way out (SCRAP_DEFECTS item 9).
```
