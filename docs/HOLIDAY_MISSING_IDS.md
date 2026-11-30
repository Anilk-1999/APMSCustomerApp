# Holidays module — resource-id status

Read off the running app on **2026-10-14** against **v1.0.21 (versionCode 36)** with
`diagnostics/ProbeHolidayScreens` (sections `popups, add, picker, viewedit, sortorder, filterapply,
search, exitconfirm`). Dumps: `target/ids/holidays-*.xml`.

## Done in v1.0.21

### List screen

| Control | id |
|---|---|
| Add | `holiday_addBtn` (also `bottomBarConf_Add`) |
| Search | `holiday_searchBtn` (also `bottomBarConf_Search`) |
| Sort | `holiday_sortBtn` (also `bottomBarConf_Sort`) |
| Filter | `holiday_filterBtn` (also `bottomBarConf_Filter`) |
| Row | `holidayWidget_item_<index>` |
| Row → Edit | `holidayWidget_item_<index>_edit` |
| Row → Delete | `holidayWidget_item_<index>_delete` |

### Add / Edit / View Holiday — one id serves all three

| Field | id |
|---|---|
| Holiday Name * | `addHoliday_nameField` |
| Holiday Date * | `addHoliday_dateField` |
| Calendar icon | `addHoliday_dateCalendarBtn` |
| Is National Holiday | `addHoliday_nationalSwitch` |
| Submit / Save | `addHoliday_submitBtn` |
| Close X | `popupTitle_close` |

### Confirmation Alert (closing a popup with unsaved changes)

| Control | id |
|---|---|
| Close X | `backPop_closeBtn` |
| Yes, Exit | `backPop_confirmExitBtn` |

### Sort popup

| Control | id |
|---|---|
| Holiday Id / Name / Date / Is National / Status rows | `sortWidget_option_holiday_id`, `_holiday_name`, `_holiday_date`, `_is_national`, `_status` |
| Asc per row | `sortWidget_ascBtn_<key>` |
| Desc per row | `sortWidget_descBtn_<key>` |
| Apply | `holidaySort_applyBtn` |

### Filter popup

| Control | id |
|---|---|
| Chips | `filterWidget_filterChip_<n>` ← see item 3 |
| Apply | `filterWidget_applyBtn` |

## Still without an id

| Control | Where |
|---|---|
| Holiday count header ("Holidays / 88 / All Holidays In The Unit") | List |
| Holiday ID (`#HDA…`) | View / Edit |
| "This field is required" messages | Add / Edit |
| Date picker — day cells, Previous / Next month, OK, Cancel | Add / Edit |

## Raised with the dev team

### 1. The Holiday popups carry no Status control

`addHoliday_statusToggle` is gone from Add, Edit and View. Status shows on the list row only and
cannot be changed anywhere. Same as the Shift popups. Two scenarios tagged `@appfieldmissing`:
`Change Holiday status from Active to Inactive` and `… from Inactive to Active`.

### 2. The Is National Holiday switch exposes no on/off state

`checked` and `selected` stay `false` whether the switch is on or off, and nothing else in the tree
changes when it is tapped. The only readable trace is the **Holiday Type** on the list row
(`National` / `State`), so every switch scenario saves and then reads the row. A
`Semantics(toggled: …)` on the switch would let the form itself be checked.

### 3. Filter chips reuse their ids across groups

```
filterWidget_filterChip_0   State      (Holiday Type)
filterWidget_filterChip_1   National   (Holiday Type)
filterWidget_filterChip_1   Active     (Status)
filterWidget_filterChip_0   Inactive   (Status)
```

The automation selects chips by their caption instead. The chips also expose no selected state.

### 4. Sort by Name / Ascending does nothing

Name Descending works (case-insensitive). Ascending leaves the list in its default order. Same
defect as Shifts. Scenario tagged `@appdefect`.

### 5. Sort by Is National: Ascending puts National holidays first

Ascending lists National holidays first and Descending lists State holidays first. If
`is_national` is a true/false flag, ascending would normally put `false` (State) first. Please
confirm which is intended. The scenario checks only that the two directions group the list
oppositely.

### 6. Leading and trailing spaces are saved as part of the Holiday Name

A Holiday created as `"  Holiday_6136  "` is stored with both pairs of spaces. The View popup
shows `"  Holiday_6136  "`. Search still finds it, because search matches on the inner text, but
the stored name is not trimmed. **The Operator Team module does trim**: a team saved as
`"  OpTeam_1234  "` shows `OpTeam_1234` in its View popup, so the two forms disagree. Shift,
Activity and the other modules' "trims spaces" scenarios never read the saved name back, so whether
they trim is not proven either. Both Holiday trim scenarios are tagged `@appdefect` until the
expected behaviour is confirmed.

### 7. Confirmed working in this build

- Search is case-insensitive (`HOLIDAY_…` in capitals finds `Holiday_…`).
- The National switch tapped in the **View** popup changes nothing: the row's Holiday Type is the same afterwards.
- Past dates are disabled in the date picker; the picker opens on today for Add and on the saved date for Edit.
- Filter counts are consistent: National + State = all Holidays, Active + Inactive = all Holidays.
- Name is capped at 50 characters; an empty or spaces-only name, and a missing date, show "This field is required" on the field.
- Closing a popup with any change (name, date or the switch) asks "Are you sure you want to exit? Any unsaved changes will be lost."; closing an untouched popup does not.

