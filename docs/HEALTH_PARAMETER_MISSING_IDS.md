# Health Parameters module — resource-id status

Read off the running app on **2026-10-15** against **v1.0.21 (versionCode 36)** with
`diagnostics/ProbeHealthScreens` and `diagnostics/ProbeHealthRules`. Dumps: `target/ids/health-*.xml`.
Location: Configuration › Machines › long-press a machine › Action Menus › **Health Parameters**.

## Done in v1.0.21

### Action Menus and list

| Control | id |
|---|---|
| Health Parameters / Health Register Sort | `confBottomSheet_healthParameters` / `confBottomSheet_healthRegisterSort` |
| Search / Add / Sort / Filter | `healthVitals_searchBtn` / `_addBtn` / `_sortBtn` / `_filterBtn` (also `bottomBarConf_*`) |
| Back arrow | `common_backButton` |
| Row ("#HPA0065 / name / Active / Current / Parameter Name / Ampere (A) / UOM / Analog / Data Source") | `healthConf_card_<id>` |
| Row → Edit / Delete (after a swipe) | `healthConf_editBtn_<id>` / `healthConf_deleteBtn_<id>` |

### Add / Edit / View Health — one id serves all three

| Control | id |
|---|---|
| Back arrow | `addHealth_backButton` |
| Health Name / Description / Hardware Description | `addHealth_healthNameField` / `_descriptionField` / `_hardwareDescField` |
| Data Source / Machine Status / Parameter Name / UOM / Range Type | `addHealth_dataSourceDropdown` / `_machineStatusDropdown` / `_parameterDropdown` / `_uomDropdown` / `_rangeTypeDropdown` |
| Machine Name (on a duplicated Manual record) | `addHealth_machineNameDropdown` |
| Safe Min / Safe Max / Critical Min / Critical Max (one-sided: Safe / Critical) | `addHealth_safeMinField` / `_safeMaxField` / `_criticalMinField` / `_criticalMaxField` |
| Health Timeout toggle / Stop Trigger | `addHealth_stopTriggerToggle` / `addHealth_stopTriggerField` |
| Status chip (Edit / View) | `addHealth_statusToggle` |
| Add status and values + / a status / its delete | `addHealth_addStatusButton` / `addHealth_statusItem_N` / `addHealth_deleteStatusButton_N` |
| Set Reminder / Add Users + / a user's remove | `addHealth_reminderField` / `addHealth_addUserButton` / `addHealth_removeUserButton_<userId>` |
| Upload PDF / a PDF / its delete | `addHealth_uploadPdfButton` / `addHealth_pdfFile_N` (saved: `addHealth_savedPdfFile_<uuid>`) / `…_delete` |
| Add Image / an image / its delete | `addImageTile_addBtn` / `addHealth_uploadedImageTile_N` (saved: `addHealth_remoteImageTile_N`) / `…_delete` |
| Submit / Save / Duplicate | `addHealth_submitBtn` |
| Status Update popup X / Yes, Change | `addHealth_statusChangeCloseButton` / `addHealth_statusChangeButton` |

### Popups and sheets

| Control | id |
|---|---|
| Add Status and Values: name / value / colours / Add / X | `healthData_statusNameInput` / `healthData_statusValueInput` / `healthData_colorSwatch_1..4` / `healthData_submitBtn` / `popupTitleShift_close` |
| Delete Confirmation X / Delete | `deletePopup_closeBtn` / `deletePopup_deleteBtn` |
| Select Duration X / Save | `timerSelector_closeBtn` / `timerSelector_saveBtn` |
| Manual Health Reminder: days / + slot / remove slot / stop trigger / Submit / X | `manualAlert_dayChip_1..7` / `manualAlert_addTimeSlotBtn` / `manualAlert_removeTimeSlotBtn_HH:00` / `manualAlert_stopTriggerToggle` / `manualAlert_submitBtn` / `popupTitle_close` |
| Add Time Slot Save | `healthAlertTimer_saveBtn` |
| Select Users: search / Select All / row / check box / Submit | `healthUser_searchInput` / `healthUser_selectAllBtn` / `healthUser_userRow_<id>` / `healthUser_userCheckbox_<id>` / `healthUser_submitBtn` |
| Image source sheet | `imagePickerOptions_takePhotoBtn` / `imagePickerOptions_galleryBtn` |
| Image Preview save / share | `multiImageView_saveBtn` / `multiImageView_shareBtn` |
| Confirmation Alert X / Yes, Exit | `backPop_closeBtn` / `backPop_confirmExitBtn` |

## Still without an id

| Control | Where |
|---|---|
| Header "Health Parameters / N / All Health Parameter Information In This Machine", "End Of List", "No results found" | List |
| Screen titles, breadcrumbs, record id "#HPA…" | Add / Edit / View |
| No of Decimal (has `addHealth_decimalDropdown` only on Digital Meter) | Add / Edit / View |
| Every dropdown option, including the Parameter Name search box | Dropdowns |
| "Default : If machine is Run / Wait / Stop.", "Health Range / Set the health range values.", "Health Timeout" text | Add / Edit / View |
| Range prefixes ≥ ≤ < >, "Reserved Range" and its lines, "Note : Safe range must be…" | Add / Edit / View |
| "This field is required", "Invalid range" under a field | Add / Edit |
| "Upload PDF *", "Upload Image *", "(N/2 Uploaded)", "Add status and values *", "Add Users *" labels | Add / Edit / View |
| User card ("# USA0052 / name / phone") — only its image and remove icon have ids | Add / Edit / View |
| Banners (Success / Invalid / PDF Required / Image Required / Limit Exceeded / Alert / Required / Validation Error) | everywhere |
| Status Update and Delete Confirmation titles and messages | popups |
| Select Duration title ("Select Duration / 00:00") and its three wheels | Select Duration |
| Add Time Slot hour and minute wheels | Add Time Slot |
| Reminder summary, User Notification / Manual Health Reminder / Trigger to HMI values and their wheels | Manual Health Reminder |
| "Please select a color", sheet title "Add Status and Values" | Status sheet |
| Select Users title (incl. "N selected" / "No results found") | Select Users |
| Image editor: Back, undo, redo, ✓ (✓ has no label at all) and its tools | Image editor |
| Image Preview title and "1/1" | Preview |
| PDF Preview title and its page counter ("1 / 12"); Download and Share carry `pdfViewer_downloadBtn` / `pdfViewer_shareBtn` on a wrapper only — the tappable Button inside has no id | PDF Preview |

## For the dev team / product to confirm

1. **Digital Status and Digital Meter have no Health Timeout.** The spec lists Health Timeout for every Data Source.
   Neither type has a critical range, so it may be intended — please confirm.
2. **Select Duration's title drops the hours.** 23 h 51 m 1 s reads "51:01"; Stop Trigger itself reads "23h 51m 1s".
3. **Placeholders**: Description shows "Model Name" and Hardware Description shows "Purpose".
4. **Wording**: a reminder without a time slot says "Required / Please select at least one time slot." (spec:
   "Add at least one time slot").
5. **Machine Status is locked per Data Source**: Digital Counter → Running, Digital Meter and Manual → Default.
6. **Duplicate** is offered only on a Manual record's View (opens a cloned Add New Health with a Machine Name dropdown).
7. **Status** toggles between Active and **Repair** (not Inactive).
8. Saved numbers are shown unpadded: with No of Decimal 2, a saved 5 reads "5.0", not "5.00".
9. **Reminder wheels**: User Notification (Mins) and Trigger to HMI (Mins) offer **05 to 30 in steps of 5**; the spec
   says 1 to 35. Manual Health Reminder (Hrs) offers 1 to 12 as specified. Defaults (confirmed by QA, 2026-10-19):
   day Mon, User Notification 05, Manual Health Reminder 12, Trigger to HMI 05. The two minute-wheel checks are
   tagged `@appdefect` in `HealthParameterCreation.feature` until this is settled.
10. After the minute wheels are moved, the reminder summary reads "Trigger timeout: 0 minutes, Stop timeout:
    0 minutes" even though the wheels show 05.
11. **A Manual record without users** is refused only by a banner that disappears after about 5 seconds
    ("Invalid / Should be assigned to at least one user"). Add Users is marked `*` but shows no inline error, unlike
    every other required field.
12. **Changing the Data Source** (Analog → Digital Meter → Analog) clears UOM and the range values, but Parameter Name
    comes back holding the earlier choice with no UOM. Right after the switch, Parameter Name already shows
    "This field is required" although nothing was submitted.
13. **Downloaded and shared PDFs lose their name**: PDF Preview's Download proposes `file_NNNN.pdf` and Share sends
    `file_NNNN.pdf`, not the uploaded `health-doc-1.pdf`. The "PDF saved to disk" banner shows for about a second.
14. **A Health Name is saved trimmed**: "  Name  " is listed as "Name" (the field itself keeps the spaces while typing).
15. **A machine takes at most 45 Health Parameters.** Add on a full machine shows "Alert / Maximum 45 Health
    Parameters allowed" for about 2 seconds and stays on the list; tapping Add again shows nothing at all. The cap is
    not in the spec — please confirm the number, and whether a second tap should repeat the alert.
16. **A whole-minute Health Timeout is shown with a trailing space on View**: Stop Trigger reads "1m " after saving,
    where the form showed "1m" before Submit (cosmetic).
17. **The reminder does not reliably start from its defaults.** After a reminder with Hrs 1 was submitted and the
    form abandoned, new Manual forms (also after the app's data was cleared) opened at Hrs 1 instead of 12. Across
    later runs the first popup read 12, 1, 12, 1 with nothing in the suite submitting 1. (Tagged `@appdefect` in the
    Creation feature; the positive scenarios set the wheels themselves.)
18. **Edit starts Trigger to HMI at 15, not 05**: on a Manual record saved without a stop trigger, switching
    "Set Machine Stop Trigger" on in Edit shows 15. On Add it shows 05. (Tagged `@appdefect` in the Update feature.)
19. **Validation found while probing**: a reminder whose User Notification is not greater than Trigger to HMI is
    refused with "Invalid Timeout / User Notification time must be greater than Machine Trigger time."
20. **Digital Duration offers one Parameter Name (Usage) and Digital Meter two (Liquid Flowrate, Power)**, so neither
    shows the Parameter Name search box. The two "search with no match" checks for them were removed.
