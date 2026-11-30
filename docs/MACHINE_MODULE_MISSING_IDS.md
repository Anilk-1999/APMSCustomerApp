# Machine module — UI elements that still expose no `resource-id`

**For the APMS app developers.** The automation suite drives the Machine module end to end
(174 scenarios). 43 of its locators already use the real `resource-id`s the app publishes; the
51 below have none, so they are matched on `content-desc`, `hint`, class name or XPath instead.

Those fallbacks break whenever a caption, a help string or the widget tree changes — a label edit
that is invisible to a user can fail a dozen scenarios. Adding an id to the elements in
**Priority 1** and **Priority 2** would remove almost all of that fragility.

Naming follows the conventions the app already uses: `addMachine_*`, `machineConf_*`,
`machineSubsList_*`, `mcProdset_*`, `mcProdSetupList_*`, `reasonSubscription_*`, `operatorPopup_*`,
`userPopup_*`, `confBottomSheet_*`.

---

## Priority 1 — form fields and controls (highest value)

These are matched on a caption or a hint today. A copy change breaks them silently.

| # | Element | Where | Matched on today | Suggested id |
|---|---------|-------|------------------|--------------|
| 1 | Downtime (Days) input | Add/Edit Machine | `EditText[@hint^='Downtime']` | `addMachine_downtimeDaysInput` |
| 2 | Login Type dropdown | Add/Edit Machine | `Button` whose desc starts "Login Type" | `addMachine_loginTypeDropdown` |
| 3 | Timeout Duration field | Add/Edit Machine | `View` desc starts "Timeout Duration" | `addMachine_timeoutDurationField` |
| 4 | Idle Timeout Duration field | Add/Edit Machine | `View` desc starts "Idle Timeout Duration" | `addMachine_idleTimeoutDurationField` |
| 5 | Default Operator field | Add/Edit (Monitor licence) | desc contains "Select Operator" | `addMachine_defaultOperatorField` |
| 6 | Default Reason field | Add/Edit (Monitor licence) | desc contains "Select Reason" | `addMachine_defaultReasonField` |
| 7 | Shift chips on the form | Add/Edit Machine | `Button` whose desc contains `" To "` | `addMachine_shiftChip_<shiftId>` |
| 8 | Add Shift section label | Add/Edit Machine | desc contains "Add Shift" | `addMachine_addShiftLabel` |

> **3 and 4 are a separate question:** "Timeout Duration" and "Idle Timeout Duration" no longer
> render on any licence type. 9 scenarios are parked (`@appfieldmissing`) until we know whether the
> fields were removed deliberately or renamed. Please confirm.

## Priority 2 — pickers, sheets and their buttons

| # | Element | Where | Matched on today | Suggested id |
|---|---------|-------|------------------|--------------|
| 9 | Select Operator sheet | Default Operator picker | `EditText[@hint*='Search By Operator']` | `operatorSelect_searchField` |
| 10 | Operator rows in that sheet | same | `Button` desc starts `"#"` | `operatorSelect_itemTile_<id>` |
| 11 | Select Reason sheet | Default Reason picker | desc = "Select Reason" | `reasonSelect_sheet` |
| 12 | Reason rows in that sheet | same | `Button` desc starts `"#"` | `reasonSelect_itemTile_<id>` |
| 13 | Select Shifts sheet | Add Shift picker | desc contains "Select Shifts" | `shiftSelect_sheet` |
| 14 | Select Duration popup | PSType timer picker | desc contains "Select Duration" | `selectDuration_popup` |
| 15 | Select Duration — Save | same | XPath under the popup | `selectDuration_saveBtn` |
| 16 | Select Duration — close X | same | XPath, "the Button with no desc" | `selectDuration_closeBtn` |
| 17 | Edit Product Setup Timer popup | PSType row tap | desc = "Edit Product Setup Timer" | `mcProdsetTimer_popup` |
| 18 | — its Save | same | XPath with a `not(ancestor::…)` guard | `mcProdsetTimer_saveBtn` |
| 19 | — its close X | same | XPath, "the Button with no desc" | `mcProdsetTimer_closeBtn` |
| 20 | Machine Output / Product Setup Timer fields | same popup | `View[@hint='Machine Output Timer *']` | `mcProdsetTimer_machineOutputField`, `mcProdsetTimer_productSetupField` |
| 21 | Edit Reason Timeout popup | Reason row tap | desc = "Edit Reason Timeout" | `reasonTimeout_popup` |
| 22 | — its Save | same | desc = "Save" (global) | `reasonTimeout_saveBtn` |
| 23 | — its close X | same | XPath, "the Button with no desc" | `reasonTimeout_closeBtn` |
| 24 | Scrap Entry Timer label | same popup | desc starts "Scrap Entry Timer" | `reasonTimeout_scrapEntryTimerLabel` |
| 25 | Timeout duration drum picker | same popup | `android.widget.SeekBar` | `reasonTimeout_durationPicker` |

> **20 is a defect in its own right:** both timer fields carry the *same* hint,
> `"Machine Output Timer *"`. They can only be told apart by index. Distinct ids (or distinct
> hints) would fix it.

## Priority 3 — screen headers, counts and alerts

| # | Element | Matched on today | Suggested id |
|---|---------|------------------|--------------|
| 26 | "Add New Machine" header | desc contains | `addMachine_screenTitle` |
| 27 | "Edit Machine" header | desc contains | `editMachine_screenTitle` |
| 28 | "View Machine" header | desc contains | `viewMachine_screenTitle` |
| 29 | Machine id (`#MCA…`) on the Edit screen | desc starts "#MCA" | `editMachine_recordId` |
| 30 | Add Product Setup Type count badge | sibling-of-heading XPath | `mcProdset_countBadge` |
| 31 | Add Reason count badge | sibling-of-heading XPath | `reasonSubscription_countBadge` |
| 32 | Operator Subscription popup header | desc starts "Operator" | `operatorPopup_title` |
| 33 | User Subscription popup header | desc starts "User Subscription" | `userPopup_title` |
| 34 | Add Product Setup Type screen | desc starts | `mcProdset_screenTitle` |
| 35 | Add Reason screen | desc starts | `reasonSubscription_screenTitle` |
| 36 | "No results found" placeholder | desc contains | `common_noResultsPlaceholder` |
| 37 | Action Menus bottom sheet | desc = "Action Menus" | `actionMenus_sheet` |
| 38 | Delete Confirmation popup | desc/text contains, either spelling | `deleteConfirm_popup` |
| 39 | Delete button (swipe action) | desc = "Delete" | `machineConf_deleteBtn` |
| 40 | Save button (Edit screen) | accessibility id "Save" | `editMachine_saveBtn` |
| 41 | Edit button (swipe action) | accessibility id "Edit" | `machineConf_editBtn` |
| 42-45 | Validation messages: shift overlap, "between 2 and 4" shifts, "between 1 and 30" downtime, "This field is required" | desc/text contains the wording | `validation_<rule>` — any stable id |

> **42-45 matter more than they look.** Matching a validation message on its wording means every
> copy edit silently turns a real assertion into a passing one. A stable id on the error container
> would make the suite reliable here.

## Not needed — generic, by design

`FORM_SCROLLVIEW`, `TOAST_BANNER`, `ANY_LABELLED`, `FORM_SECTION_ROWS`, `SELECT_SHEET_ANY_TITLE`,
`ANY_REQUIRED_ERROR*` as a sweep. These deliberately match *any* element of a kind and should stay
structural.

---

## Separately: three app issues the suite has already parked

1. **Machine delete does not exist.** Swiping a Machine row offers Edit and Duplicate only.
   12 scenarios are tagged `@notimplemented`.
2. **Subscription popups refuse an empty submit.** At least one record must remain, so
   "delete them all and submit" cannot pass. 2 scenarios tagged `@emptysubmitblocked`.
3. **Dialog node bounds are wrong by about 229 px.** Every node inside a subscription popup or a
   Flutter dialog is reported well above where it is painted, so a tap computed from the element's
   own box misses it. The suite works around this by sampling the painted action bar from a
   screenshot. A fix here would remove a lot of machinery.

Related: after a bottom sheet closes, the list screen's bottom toolbar is not re-published to the
accessibility tree until something pokes it.
