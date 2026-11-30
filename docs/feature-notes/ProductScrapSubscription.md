# Notes: src/test/resources/features/CustomerLogin/Configurations/Products/ProductScrapSubscription.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## About the feature (top of the file, above the Background)

```text
Long press a Product record -> Action Menus bottom sheet -> "Scrap Subscription".

Read off the app (2026-10-07), with the ids this flow publishes:
  Action Menus      mainBottomSheet_machineAndPppSubscription, mainBottomSheet_scrapSubscription
  Subscription popup popupTitle_close, productToScrapSubs_addBtn, productToScrapSubs_submitBtn,
                    productToScrapSubs_removeBtn_<SCRAPCODE> (one per subscribed row)
  Select Scraps sheet scrapSubsSheet_searchInput, scrapSubsSheet_selectAllBtn,
                    scrapSubsSheet_itemRow_<n>, scrapSubsSheet_itemCheckbox_<n>,
                    scrapSubsSheet_submitBtn

The popup header is ONE node whose content-desc carries the whole header:
  "Scrap Subscription\nAdd Scraps\n3\nNote: If enabled, scrap entry is mandatory on the HMI."
so the count badge is read from it. A subscribed row is a Button described
"#SCA0008\ncgctcc(m)\nProcess" — scrap code, name with its UOM, scrap type.
Sheet Submit is clickable=false until at least one scrap is ticked.

ONE Product serves the whole feature. Creating one per scenario cost more than every
assertion in the file put together, and nothing here renames or deletes it.
```

## Section "Add scraps" - Scenario: An already subscribed scrap is not offered again by the sheet

Sat above the scenario.

```text
Proved against the app on 2026-10-07 (diagnostics.ProbeScrapSheet): with SCA0008 and SCA0010
subscribed, the reopened sheet listed neither of them and ticked nothing. The app keeps a
scrap off the sheet once it is subscribed, which is how it stops the same one being added
twice — it does NOT show it ticked.
```

## Section "Delete scraps" - Scenario: A scrap removed but not yet submitted is not offered again

Sat above the scenario.

```text
Proved against the app on 2026-10-07 (diagnostics.ProbeScrapSheet): after removing SCA0010
from the popup WITHOUT submitting, the sheet still did not offer SCA0010 — the app decides
what to offer from the SAVED subscription, not from the edit in progress. So a scrap cannot
be taken off and put back in one session; the removal has to be submitted first.
```

## Section "Delete scraps" - Scenario: The scrap whose delete icon is tapped is the one removed

Sat above the scenario.

```text
APP DEFECT — the popup takes the WRONG ROW off the list

Proved on 2026-10-07. Each remove icon's id names its scrap
(productToScrapSubs_removeBtn_SCA0008), so there is no doubt which one was tapped:

  rows [SCA0008, SCA0010] -> tapped SCA0008's icon
  popup then showed       [SCA0008]      (it took SCA0010 off)
  after Submit + reopen   [SCA0010]      (SCA0008 is the one that went)

The save does what the user asked; the DISPLAY removes a different row, so the user watches
the wrong scrap disappear and submits believing they removed it. Raised with the dev team.
Tagged so the suite reports real regressions, and the gap stays in the feature file.
```

## Section "Delete scraps" - Scenario: A deletion persists after save and reopen

Sat above the scenario.

```text
Same defect seen from the other end: the scrap the popup showed being removed comes back
after the save, because the app removed a different one. See the note above.
```

## Section "Discarding changes" - Scenario: Closing the popup without submitting discards the added scraps

Sat above the scenario.

```text
APP DEFECT — the close X is inert while the popup holds unsaved scraps.

Proved on 2026-10-07: with one scrap added and not submitted, the X was tapped twice and the
popup stayed open, with no confirmation alert anywhere on screen. The same popup closes on
the first tap when nothing has been changed. A user who adds a scrap by mistake has no way
out but to submit it. Raised with the dev team.
```

## Section "App gap - kept visible, excluded from runs" - Scenario: Toggle a subscribed scrap enable state

Sat above the scenario.

```text
@appfieldmissing: a subscribed scrap row carries a remove icon only. The note in the popup
says "If enabled, scrap entry is mandatory on the HMI", but this build publishes no per-scrap
enable toggle to turn that on or off. Raised with the dev team.
```
