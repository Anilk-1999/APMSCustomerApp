# Shifts module — resource-id status

Read off the running app on **2026-10-13** against **v1.0.21 (versionCode 36)** with
`diagnostics/InspectModuleIds -Dmodule=Shifts`, plus `diagnostics/ProbeShiftExtras` and
`diagnostics/ProbeShiftBreakSheet` for the four screens the dump tool cannot reach.
Dumps: `target/ids/shifts-*.xml`.

## Done in v1.0.21 — the whole module is addressable by id

### List screen

| Control | id |
|---|---|
| Add | `shiftPage_addBtn` |
| Search | `shiftPage_searchBtn` |
| Sort | `shiftPage_sortBtn` |
| Filter | `shiftPage_filterBtn` |
| Row | `shiftWidget_shiftCard_null` ← see below |
| Row → Edit | `shiftWidget_shiftCard_null_edit` |
| Row → Delete | `shiftWidget_shiftCard_null_delete` |

### Add / Edit / View Shift — one id serves all three

| Field | id |
|---|---|
| Shift Name * | `addNewShift_shiftNameField` |
| Shift Start * | `addNewShift_shiftStartField` |
| Shift End * | `addNewShift_shiftEndField` |
| Shift Duration (read-only) | `addNewShift_shiftHoursField` |
| Work Hours (read-only) | `addNewShift_workHoursField` |
| Shift Breaks "+" | `addNewShift_addBreakBtn` |
| Submit / Save | `addNewShift_submitBtn` |
| Close X | `popupTitleShift_close` |

### Shift time picker

| Control | id |
|---|---|
| Save | `addNewShift_saveTimeBtn` |

### Add Break sheet

| Field | id |
|---|---|
| Break Name * | `customAddBreak_breakNameField` |
| Break Start * | `customAddBreak_breakStartField` |
| Break End * | `customAddBreak_breakEndField` |
| Break Duration | `customAddBreak_breakDurationField` |
| Add | `customAddBreak_submitBtn` |

### Sort popup

| Control | id |
|---|---|
| Id / Name / Status rows | `sortWidget_option_shift_gid`, `sortWidget_option_shift_name`, `sortWidget_option_status` |
| Asc per row | `sortWidget_ascBtn_<key>` |
| Desc per row | `sortWidget_descBtn_<key>` |
| Apply | `shiftSort_applyBtn` |

### Filter popup

| Control | id |
|---|---|
| Status chip | `filterWidget_filterChip_1` |
| Apply | `filterWidget_applyBtn` |

The suite was migrated off hint-based XPaths onto these on 2026-10-13. That removes a whole class
of failure: the app appends its validation message to a field's `hint`
(`hint="Shift Start *, This field is required"`), so a hint locator stopped matching the moment
the field went into error. An id does not move — and the appended text is now what proves *which*
field was flagged.

## Still without an id

| Control | Where |
|---|---|
| Shift ID (`#SHA…`) | View / Edit |
| Status chip (Active / Inactive) | List row, Edit |
| "Status Update" confirmation + its X | Edit |
| Break rows under Shift Breaks, and each row's delete icon | Add / Edit |
| Add Break sheet's time picker — Save and Dismiss | Add Break |

**The break picker is the one that bites.** The Shift form's picker publishes
`addNewShift_saveTimeBtn`, but the Add Break sheet opens a *different* widget
(`timeRangePicker_hourSpinner` / `_minuteSpinner` / `_secondSpinner`) whose Save carries no id. On
the Edit screen the form's own button is also captioned "Save", so without an id the two are
indistinguishable by caption alone.

## Raised with the dev team

### 1. Row id comes through as `null`

```
shiftWidget_shiftCard_null          ← every row carries the SAME id
shiftWidget_shiftCard_null_edit
shiftWidget_shiftCard_null_delete
```

Identical to the Operator module's `mcOperatorWidget_operatorCard_null`. Rows are identified by
their `content-desc` instead, which works, so nothing is blocked — but per-row ids would be better.

### 2. The Filter popup offers no Inactive chip

The Status filter offers exactly one chip, **Active**. There is no way to filter for Inactive
shifts, so "show me the disabled shifts" cannot be tested or done by a user. The Operator module
has the same gap.

### 3. Add Break is refused before Start and End are set

Tapping "+" without Shift Start and Shift End raises a banner reading
*"Start and End Time must be set before adding breaks."* and the sheet does not open. This looks
deliberate — recorded here so it is not mistaken for a defect, and it is now covered by a scenario.

### 4. Sort by Name / Ascending does nothing

Descending works and is correct: the list comes back ordered case-sensitively, so `shift2` and
`shift1` sort above `Shift_9448` and `Shift_9177`. Ascending leaves the list in an order that is
not ascending under that same collation, or under any other we could reproduce
(`@#$%&*Shift_4148, @#$%&*Shift_9715, ##, 12345Shift_0141`). Neither the Asc nor the Desc control
ever reports `selected=true`, so the chosen direction cannot be read back off the screen either.

Scenario tagged `@appdefect`; it runs again as soon as the control is fixed.

### 5. Duplicate Shift names are accepted — by design

Confirmed by the product owner: a Shift may carry a name that already exists, exactly as an
Activity may. Submitting a duplicate name creates a second Shift and no validation appears.

Nothing to fix. The two scenarios that expected a duplicate to be refused have been deleted, so
the suite no longer asserts a rule the app does not have.

The remaining duplicate-related scenario, `Rapid multiple Submit clicks should prevent duplicate
Shift creation`, is about something else and still applies: tapping Submit several times quickly
must not record *one* submission twice. It now searches for the name and asserts exactly one row
carries it.

### 6. A zero-length break is silently refused

Both break pickers open on the **current time**. Saving each untouched makes Break Start and Break
End identical, and the sheet's **Add** then does nothing at all — no banner, no inline error, the
sheet simply stays open. The refusal itself is reasonable; the silence is not. A user who taps Add
twice at the same minute gets no explanation.

The suite now drives the break wheel so Start and End always differ.

### 7. The Shift popups carry no Status control

Captured trees for the **Edit Shift** and **View Shift** popups hold only:

```
Edit Shift / View Shift
  popupTitleShift_close
  #SHA0045                       (the id, as a plain label)
  addNewShift_shiftNameField
  addNewShift_shiftStartField    addNewShift_shiftEndField
  addNewShift_shiftHoursField    addNewShift_workHoursField
  Shift Breaks + addNewShift_addBreakBtn
  addNewShift_submitBtn / "Save" (Edit only)
```

There is no Active / Inactive chip in either popup, and neither popup scrolls — a dump taken after
a scroll attempt is byte-identical — so nothing is hidden below the fold. Status appears on the
**list row** only, and cannot be changed from the Shift form.

Three scenarios are tagged `@appfieldmissing` and held:

- `Change Shift status from Active to Inactive`
- `Cancel Shift status change keeps status unchanged`
- `Rapid Status toggle shows only one confirmation popup`

Please confirm whether the Status toggle was dropped deliberately or is missing.

### 8. The break picker's units are bounded by the shift's own range — confirmed behaviour

The Add Break time picker only offers the units that fit inside the shift. Against a one-minute
shift only **Second** can be selected; Hour and Minute render with no value on them. This is
correct and intended — recorded so it is not mistaken for a defect.

A second rule sits on top of it: **a break must run for at least one minute.** A Break Start and
Break End that differ only in seconds is refused — the banner reads *"Invalid Time — Break end
must be after start time."* and the app **clears Break End** rather than leaving the typed value
on screen. So Second, although it is the column always on offer, can never satisfy the rule by
itself; the Minute column is the one that has to move, and it is only offered when the shift is
long enough to contain it.

It does mean a test that accepts each picker's default time produces a shift of near-zero length,
and then no break can be given any duration at all. The suite now turns the Shift form's Hour
wheel so every shift spans real time, and sets both break times on the Second column, which is
available whatever the shift's range.

### 9. Break rules, and how they are reported

Confirmed against the running app and now covered by scenarios tagged `@breaks`:

| Rule | What the app does |
|---|---|
| Break End must be after Break Start | Banner *"Invalid Time — Break end must be after start time."*, and **Break End is cleared** |
| A break must last at least a minute | Refused; **no message at all**, the sheet just stays open |
| Two breaks may not overlap | Refused; **no message at all**, the sheet just stays open |
| The picker offers only units that fit the shift | Hour/Minute carry no value on a very short shift |

**Worth fixing:** two of the four refusals are silent. A user who builds a 40-second break, or one
that overlaps an existing break, gets no explanation — the Add button simply appears to do
nothing. The first rule already has a clear banner; the other two should say something similar.

### 10. Break rows DO carry ids; the delete control does not appear in the tree

Break rows on the Add/Edit form are published as `addNewShift_breakItem_0`, `_1`, and so on — a
real id per row, which is better than the list rows manage (see item 1). Each row is a Button
holding one nested Button with the same id and content-desc.

There is, however, **no delete control anywhere under the row** — no image, no button, nothing
following the `<row id>_delete` convention used elsewhere. The trash icon is painted but is not in
the accessibility tree, so it cannot be reached by a screen reader either.

### 11. Shift search is case-sensitive

Searching **`SHIFT`** returns no results while the list holds `Shift_0135`. Only the exactly-cased
`Shift` matches. A user who types a Shift's name in capitals is told it does not exist.

This is the same case-sensitivity as the Sort control in item 4, where Descending orders
`shift2, shift1, Shift_9448, Shift_9177` — correct only if lower-case sorts after upper. The
backend appears to compare case throughout.

Covered by `Shift search matches regardless of the case typed`, tagged `@appdefect`.

### 12. Two break refusals are silent — please add a message

Recorded again here because it is the one item a user would actually notice. Of the four break
rules the app enforces (item 9), only "Break end must be after start time" says anything. A break
shorter than a minute, and a break overlapping an existing one, are both refused with **no banner,
no inline error, nothing** — the sheet simply stays open and the Add button appears dead.

---

## 13. A Break End the picker itself offered is silently discarded

**Screen:** Add New Shift → Add Break bottom sheet → Break End time picker

The one-minute minimum is enforced in two places, and the second one throws away a value the
app had just offered the user.

1. The picker's **Minute column will not move below `Break Start minute + 1`**. Measured twice:
   start minute 16 → column clamped at 17; start minute 22 → clamped at 23. Five identical reads
   each time, so the column is genuinely pinned, not slow.
2. Saving that offered time **clears Break End to empty** with no message.

Step 2 fires even when the offered time is a legal break. Measured:

| Break Start | Nearest end the picker offered | Gap | Break End after Save |
|---|---|---|---|
| `…:16:45` | `…:17:00` | 15s | cleared |
| `…:22:00` | `…:23:00` | **60s** | cleared |

The second row is the problem. 60 seconds satisfies the stated one-minute minimum, the picker
offered it as the nearest selectable value, and the app still discarded it.

**Unresolved, needs the dev team or a dedicated probe** — two candidates, not yet separated:
- the rule is really *more than* a minute rather than *at least* a minute, or
- **Save commits nothing when no spinner actually moved.** In this flow the Minute column was
  clamped, so no column ever moved; the paths that work (`setBreakEndTime`) always drag first.

If it is the second, the same dead-Save would hit a real user whose first choice happens to be
the value already displayed.

**Automation status:** `The shortest break the app offers is one minute` asserts the clamp in
step 1 strictly (lowest offered minute == start minute + 1) and proves no break is created. It
deliberately does **not** assert the save outcome, because which of the two causes is at work is
unmeasured. The measured gap is printed on every run (`[Shift] The nearest Break End the picker
would offer is …`) so the evidence accumulates.
