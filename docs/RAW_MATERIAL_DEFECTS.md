# Raw Materials — defects and missing ids

Found while automating the module on 2026-10-09, against build 1.0.20 (versionCode 35) on a
720x1600 Android device. Each item is reproducible by hand, and names the diagnostic that
captured it so the evidence can be re-taken.

---

## 1. The Edit form shows a UOM dropdown that cannot be opened

**Severity: medium — the control lies about what it offers.**

Open any Raw Material's Edit form. The unit of measure is drawn exactly like the one on the Add
form: a bordered field with a chevron, captioned "UOM *". Tapping it does nothing.

That is intended behaviour for the DATA — the unit is fixed once the record exists — but the
control does not say so. Measured with `diagnostics/ProbeEditUomTap`: taps were tried at six
positions spanning the whole control and 120 px either side of it, and the options sheet never
opened.

A user sees an editable-looking dropdown, taps it, and nothing happens; there is no message and
no visual difference from the Add form, where the same control works.

**Suggested fix:** render it on the Edit form the way the View popup renders Name and
Description — a plain read-only field, no chevron, visually distinct from the editable ones. If
the unit should be changeable after creation, then the dropdown is the bug instead.

---

## 2. The Edit form opens as an empty popup while it loads

**Severity: medium for automation, low for users; worth knowing either way.**

The Edit popup appears as a title bar over a spinner while it fetches the record. During that
window the accessibility tree still hands back the PREVIOUS screen's nodes: a UOM control
reading "UOM *" with no unit, at coordinates where nothing can be tapped.

So anything reading the screen — a screen reader, switch access, or automation — can be told the
Edit form is open and be handed a stale description of a different screen. Screenshot:
`target/ids/rawmat-edit-form.png`.

**Suggested fix:** do not publish the popup's semantics until its content is loaded, or mark the
loading state so assistive technology can tell the two apart.

---

## 3. Row action buttons carry the literal id "null"

**Severity: low, but trivially fixable.**

Swiping a row reveals its Edit and Delete buttons, with these ids:

```
rawMaterialCard_editBtn_null
rawMaterialCard_deleteBtn_null
```

The suffix should be the record's id — as `mcSubsPopup_removeBtn_MCA0380` does in the Machine
Subscription popup. As it stands the two buttons cannot be tied to the row they belong to, and
two rows swiped open at once would be indistinguishable.

---

## 4. The Filter sheet's Status chip does nothing in this build

**Known: the chip was removed in build 1.0.20/35 and returns in the next APK.** Recorded so the
behaviour is not mistaken for a new fault.

`diagnostics/ProbeRawMaterialFilter`: `filterWidget_filterChip_1` ("Active") reports
`selected=false` both before and after it is tapped, and tapping Apply afterwards leaves the
screen off the Raw Materials list. The suite's filter scenario is tagged `@appfieldmissing` and
will run once the chip is back.

---

## Controls with no resource-id

Every control below has to be found by its caption, which breaks on any copy change:

**Add / Edit form**
- the UOM dropdown
- Submit (Add) and Save (Edit)
- the validation messages ("This field is required", "Please select a UOM")

**UOM options sheet**
- the sheet itself
- all nine options (Centimeter, Grams, Kilo grams, Kilometer, Liter, Meters, Milligram,
  Milliliter, Millimeter)

**Sort sheet**
- the field rows (Id, Name, Status) and their Asc / Desc controls
- Apply

The Filter sheet is the good example to copy: it names both its chip and its button
(`filterWidget_filterChip_1`, `filterWidget_applyBtn`).
