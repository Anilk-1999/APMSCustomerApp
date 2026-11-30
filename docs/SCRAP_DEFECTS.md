# Scraps — defects and missing ids

Found while automating the module on 2026-10-09, against build 1.0.20 (versionCode 35) on a
720x1600 Android device. Each item is reproducible by hand, and names the diagnostic that
captured it so the evidence can be re-taken.

---

## 1. Matrics and UOM look editable on the Edit form and are not

**Severity: medium — two controls lie about what they offer.**

Open any Scrap's Edit form. Scrap Type, Matrics and UOM are drawn identically: a bordered field
with a chevron and the stored value beneath the caption. Tapping Scrap Type opens its options.
Tapping Matrics or UOM does nothing at all.

Measured with `diagnostics/ProbeScrapEditable`, on a form whose body had finished loading (the
Save button was already on screen, and all three controls were reporting their stored values):

```
Scrap Type reads "Scrap Type * / Process"; its options opened: true   -> Process, Damage, Rejected
Matrics    reads "Matrics / Length";       its options opened: false
UOM        reads "UOM * / Meters";         its options opened: false
```

Fixing the metric and the unit after creation is reasonable for the DATA. The controls do not say
so: there is no message, no disabled styling, and no visual difference from Scrap Type right
beside them, which does work.

**Suggested fix:** render Matrics and UOM on the Edit form the way the View popup renders Scrap
Name — a plain read-only field with no chevron. If they should be changeable after creation, then
the inert dropdown is the bug instead.

---

## 2. Popups publish their title before their body

**Severity: medium for assistive technology, low for sighted users.**

The Edit popup and the Product Subscription popup both appear as a title bar over a spinner while
they fetch their content. During that window the accessibility tree holds the title and nothing
else — no record id, no fields, no dropdowns:

```
[Able] "Edit Scrap Item" is on screen
[Able] as Edit opens: ScrapType="(absent)" Matrics="(absent)" UOM="(absent)"
[Able] record id on the form: "(none)"
```

So anything reading the screen — a screen reader, switch access, or automation — is told the form
is open and handed nothing to work with, and any tap taken then lands on the spinner.

Dumps: `target/ids/probe-scrap-edit-open.xml`, `target/ids/probe-scrapsubs-02-popup.xml`.
This is the same behaviour already raised for Raw Materials (RAW_MATERIAL_DEFECTS.md item 2).

**Suggested fix:** do not publish the popup's semantics until its content is loaded, or mark the
loading state so assistive technology can tell the two apart.

---

## 3. Row action buttons carry the literal id "null"

**Severity: low, but trivially fixable.**

Swiping a row reveals its Edit and Delete buttons, with these ids:

```
scrapCard_editBtn_null
scrapCard_deleteBtn_null
```

The suffix should be the record's id — as `productToScrapSubs_removeBtn_SCA0008` does in the
Product Scrap Subscription popup. As it stands the two buttons cannot be tied to the row they
belong to, and two rows swiped open at once would be indistinguishable. The same defect is open
against Raw Materials.

---

## 4. Filter chip ids repeat across groups

**Severity: medium — the ids cannot identify a chip.**

The Filter popup has four groups, and the chip ids restart at 1 in each one, so the same id names
three different chips on one screen (`diagnostics/ProbeScrapEdit`):

```
filterWidget_filterChip_1 = "Active"    (Status)
filterWidget_filterChip_2 = "Length"    (Metric)
filterWidget_filterChip_1 = "Weight"    (Metric)
filterWidget_filterChip_3 = "g"         (Uom)
filterWidget_filterChip_2 = "m"         (Uom)
filterWidget_filterChip_2 = "Damage"    (Scrap Type)
filterWidget_filterChip_1 = "Process"   (Scrap Type)
```

Note the numbering is not even consistent within a group — Metric runs 2 then 1. Anything that
picks a chip by id picks the wrong one.

**Suggested fix:** include the group in the id, for example
`filterWidget_metric_Length` / `filterWidget_scrapType_Process`, or at minimum make the index
unique across the popup.

---

## 5. Sort and Filter offer a Status that the module does not have

**Severity: low — an option that cannot do anything.**

The Sort popup lists Status among its sortable fields, and the Filter popup has a Status group
with an "Active" chip. Nothing in the module carries a status: not the list row
(`"#SCA0008\ncgctcc\nProcess\nScrap Type\nLength\nMetric\nm\nUom"`), not the Add form, not the
Edit form, not the View popup. `diagnostics/ProbeScrapEdit` searched the whole list screen for
any node mentioning a status and found none.

Either the Status belongs on the record and is missing from every screen, or it belongs to
neither Sort nor Filter. Worth confirming which, since the same chip was removed from Raw
Materials in this build and is said to return in the next APK.

---

## 6. The Filter does not filter, and no chip ever reports itself selected

**Severity: high — the feature does not work at all in this build.**

Captured by `diagnostics/ProbeScrapFilterChip` on 2026-10-09, with 134 Scraps in the unit:

```
unfiltered header:          Scraps / 134 / All Scraps In The Unit
chips as the popup opens:   Active=false | Length=false | Weight=false | Nos=false
                            g=false | m=false | Kg=false | Rejected=false | Damage=false | Process=false
after tapping "Length":     every chip still selected=false, checked=false
after a centre tap too:     every chip still selected=false, checked=false
header after Apply:         Scraps / 134 / All Scraps In The Unit
rows after Apply:           []
```

Two faults, and either alone would be enough:

1. **A chip never publishes its state.** `selected` and `checked` both stay false whether or not
   the chip has been tapped, so nothing reading the screen can tell a chosen filter from an
   unchosen one. The chip is `android.view.View` with `clickable=true`, so it is meant to be tapped.

   The tap itself IS registered — closing the popup after choosing a chip raises "Are you sure
   you want to exit? Any unsaved changes will be lost", which only appears when something has
   changed. So the app knows the chip is on; it simply never says so to anything reading the
   screen. For a screen reader that means a filter can be switched on with no way to confirm it,
   and no way to tell which filters are already active.
2. **Apply empties the list.** After Apply the Scraps list renders no rows at all, while the
   header still claims 134. A scenario that filters therefore leaves every later scenario looking
   at an empty list — the same behaviour already raised against Raw Materials
   (RAW_MATERIAL_DEFECTS.md item 4).

Three scenarios in ScrapCreation.feature are tagged `@appdefect` with this evidence and are
excluded by ScrapsTestRunner. Remove the tag once the filter works.

---

## 7. A satisfied UOM keeps its "required" error

**Severity: medium — the form contradicts itself.**

Submit an empty Add form: three errors appear, one under Scrap Name, one under Scrap Type, one
under UOM. Now fill them in. Typing a name clears the Scrap Name error and choosing a type clears
the Scrap Type error — but the UOM error survives being satisfied.

Choosing Matrics "Length" fills the unit automatically, and the control then reads:

```
UOM *
Meters, This field is required
```

So the field plainly holds "Meters" while still telling the user it is required. Measured on
2026-10-10 in the Scraps Add form; the other two fields on the same form revalidate correctly, so
this is an inconsistency inside one screen rather than a general design.

**Suggested fix:** revalidate UOM when its value changes, including when Matrics sets it, the way
Scrap Name and Scrap Type already revalidate on input.

A scenario asserting the corrected behaviour is in ScrapCreation.feature tagged `@appdefect`
("The UOM error clears once Matrics fills the unit") and is excluded by ScrapsTestRunner. Remove
the tag once the error clears.

---

## 8. The Product Subscription popup takes the WRONG ROW off the display

**Severity: high — the user watches the wrong product disappear and submits believing it.**

Each remove button names its own product in its id, so there is no doubt which was tapped.
Captured by `diagnostics/ProbeScrapSubsWrongRow` on 2026-10-10:

```
subscribed before the removal: [PSA0005, PSA0002]
tapped the remove button named PSA0005 (id scrapToProductSubs_removeBtn_PSA0005)
the popup now DISPLAYS:  [PSA0005]    <-- the removed one is STILL THERE
after reopening, SAVED:  [PSA0002]    (the save is correct)
```

The SAVE does exactly what was asked — PSA0005 is gone once submitted. The DISPLAY removes a
different row. So between the tap and the submit the user is looking at a list that contradicts
what the app is about to do: the product they chose to remove is still shown, and one they meant
to keep has vanished.

The count is right throughout (2 -> 1), which is why this survives a casual check — only the
identity is wrong.

**This is the same defect as the Product -> Scrap direction** (PRODUCT docs / memory
`project-scrap-subscription-facts`), where it was found in 2026-10-07 with identical symptoms. A
fix in one direction should be applied to both.

**Suggested fix:** rebuild the row list from the model after a removal rather than removing by
position.

Scenarios asserting what the popup SHOWS immediately after a removal are tagged `@appdefect` in
ScrapProductSubscription.feature; the scenarios that assert what was SAVED run normally, because
the save is correct.

---

## 9. The Product Subscription close X is inert while the popup holds an unsaved product

**Severity: high — there is no way out of the popup except to submit.**

Open the Product Subscription popup for a Scrap with NOTHING subscribed, add one product through
the Select Products sheet, and tap the popup's close X. Captured by
`diagnostics/ProbeScrapSubsCloseX` on 2026-10-10:

```
the popup now holds 1 product(s), none of them submitted
tap 1 -> popup still open: true, Confirmation Alert: false
tap 2 -> popup still open: true, Confirmation Alert: false
tap 3 -> popup still open: true, Confirmation Alert: false
```

Three taps, nothing. No Confirmation Alert, no close. The user cannot abandon the change — the
only way out is to submit something they decided against.

**It is not universal, and that matters for the fix.** An earlier capture
(`diagnostics/ProbeScrapProductSubs`, same build) tapped the same X on a Scrap that ALREADY had
13 saved products, after adding a fourteenth, and the Confirmation Alert appeared normally. So
the X works when the subscription had saved content before the edit, and is inert when the
popup's only content is unsaved. That is the difference worth starting from.

**This mirrors the Product -> Scrap direction**, where the same X is documented as inert with
unsaved scraps (memory `project-scrap-subscription-facts`, item 2). A fix should cover both.

Two scenarios in ScrapProductSubscription.feature assert the alert and are tagged `@appdefect`.
Remove the tags once the X offers a way out.

---

## Controls with no resource-id

Every control below has to be found by its caption, which breaks on any copy change:

**Add / Edit form**
- the Scrap Type, Matrics and UOM dropdowns
- every option inside them (Process, Damage, Rejected; None, Length, Scraps, Weight; the thirteen units)
- Submit (Add) and Save (Edit)
- the validation messages ("This field is required")
- the record id shown on the Edit and View popups

**Confirmation Alert**
- the alert itself, its message and the "Yes, Exit" button

**Sort popup**
- the field rows (Scrap Id, Name, Scrap Type, Metric, Uom, Status) and their Asc / Desc controls
- Apply

**Action Menus sheet**
- the sheet itself and its Scrim; only the option carries one
  (`confBottomSheet_productSubscription`)

The list screen is the good example to copy: it names the rows, all four bottom-bar buttons and
the search field (`scrapCard_item_<id>`, `scrapPage_addBtn`, `scrapPage_searchField`).
