# Machine Groups module — resource-id status

Read off the running app on **2026-10-15** against **v1.0.21 (versionCode 36)** with
`diagnostics/ProbeModuleScreens -Dmatch="machine group" -Dprefix=mgroups` and
`diagnostics/ProbeMachineGroupRules`. Dumps: `target/ids/mgroups-*.xml`.
Location: Configurations › **Machine Groups**.

## Done in v1.0.21

### List screen

| Control | id |
|---|---|
| Search / Add / Sort / Filter | `machineGroup_searchBtn` / `_addBtn` / `_sortBtn` / `_filterBtn` (also `bottomBarConf_*`) |
| Row (carries "#MGA0003 / name / Active / 2 / Machine Count") | `mcGroup_row_<id>` |
| Row → Edit / Delete (after a swipe) | `mcGroup_editBtn_<id>` / `mcGroup_deleteBtn_<id>` |

### Add / Edit / View Machine Group — one id serves all three

| Control | id |
|---|---|
| Machine Group Name * | `addMcGroup_nameField` (an EditText in Add/Edit, a disabled View in View) |
| Add Machines "+" | `addMcGroup_addMachineBtn` |
| Remove on a listed machine | `addMcGroup_removeMachineBtn_<machineId>` |
| Submit / Save | `addMcGroup_submitBtn` |
| Close X | `popupTitle_close` |

### Select Machines sheet

| Control | id |
|---|---|
| Search ("Search machine name") | `mcGroupBottomList_searchField` |
| Clear search | `mcGroupBottomList_clearSearchBtn` |
| Select All | `mcGroupBottomList_selectAllBtn` |
| Machine tile / its check box | `mcGroupBottomList_machineTile_<machineId>` / `mcGroupBottomList_machineCheckbox_<machineId>` |
| Submit | `mcGroupBottomList_submitBtn` |

### Confirmation Alert, Sort, Filter

| Control | id |
|---|---|
| Alert close / Yes, Exit | `backPop_closeBtn` / `backPop_confirmExitBtn` (same ids as Holidays) |
| Sort options | `sortWidget_option_mc_group_gid` · `_mc_group_name` · `_status`, each with `sortWidget_ascBtn_*` / `sortWidget_descBtn_*` |
| Sort Apply | `mcGroupSort_applyBtn` |
| Filter chips | `filterWidget_filterChip_1` (Active), `filterWidget_filterChip_0` (Inactive) |
| Filter Apply | `filterWidget_applyBtn` |

## Still without an id

| Control | Where |
|---|---|
| Popup titles ("Add New / Edit / View Machine Group") | Add / Edit / View |
| Machine Group ID (`#MGA…`) | Edit / View |
| "Add Machines" / "Machines List" label, its "*" and the machine count beside it | Add / Edit / View |
| A listed machine (only its remove icon has an id; in View the rows have no id at all) | Add / Edit / View |
| Sheet title "Select Machines" (it becomes "Select Machines / No results found" on an empty search) | Sheet |
| The sheet's dismiss scrim ("Dismiss") | Sheet |
| Banners "Invalid / Please add machines.", "Success / Record created successfully", "Success / Record updated successfully" | Add / Edit |
| "This field is required" under the name | Add / Edit |
| Header "Machine Groups / N / All Machine Groups In The Unit" | List |
| "End Of List" below the last row | List |
| "Confirmation Alert" title and its message | Exit alert |
| Sort and Filter popup titles; the "Status" group label in Filter | Sort / Filter |

The filter chips are numbered by position (`_0`, `_1`), not by meaning, and the Sort/Filter popups
close with the same `popupTitle_close` id as the Add popup.

## Raised with the dev team

### 0. The default list hides a group when two groups share a name (paging defect)

The list loads 20 groups at a time ordered by **name only**. Names are not unique (duplicates are
allowed), so two groups with the same name that fall either side of a page boundary come back as
one group listed twice and the other never listed. On 2026-10-15 the header counted 147 groups,
scrolling the default list showed 146, and `#MGA0076 MchGrp_0928` — one of two groups with that
name — never appeared. Sorted by Id (unique) all 147 are listed. A user scrolling the default list
cannot find that group without searching for it. Fix: add a unique tiebreaker (the id) to the
ORDER BY of the paged query.

No automated scenario covers this: the list-scrolling scenarios were taken out of the suite.

### 1. The popup reports stale positions after it resizes (accessibility defect)

When a machine is added or removed, the popup grows or shrinks and is re-centred on screen, but its
accessibility nodes keep the positions they had before the resize until the next touch. With one
machine added, "+" is drawn at y≈824 while the tree places it at y≈866 — on top of the new machine's
remove icon, which is drawn at y≈866–950. A tap on the reported "+" therefore **removes the machine**
instead of opening Select Machines. Submit is off by the same amount in the opposite direction.
This breaks TalkBack / switch access the same way it breaks automation. The tests work around it by
measuring the painted Submit bar and correcting every popup tap (`MachineGroupCreatePage.tapBody`).

### 2. The popup has no height limit

Select All picks every machine in the unit (494 on the test unit). The popup then grows taller than
the screen, its header and Close X slide under the status bar, and a user cannot close it. The tests
keep groups to three machines or fewer.

### 3. Description and Status are gone from the popups

The September build had a Description field and a Status control; v1.0.21 has neither in Add, Edit or
View. Rows still show a Status, and Inactive groups exist (`#MGA0006 chudu`), but nothing in the app
can change a group's Status any more. Please confirm this is intended. Covered by
`Machine Group popup should offer no Description field and no Status control`, so their return will
be noticed.

### 4. A legacy group has no name

`#MGA0017` is listed with no name at all (`#MGA0017 / Active / 1 / Machine Count`). The current build
refuses a blank or spaces-only name, so this is old data; it sorts first by Name.

### 5. A searched sheet labels check boxes with the wrong machine id

While Select Machines is searched, each visible check box keeps the id of the machine that used to
sit in its row. Searching ". monitor" (machine 2653) shows one tile, `mcGroupBottomList_machineTile_2653`,
whose check box is `mcGroupBottomList_machineCheckbox_2651` — the first machine of the unfiltered
list. The id corrects itself only after the tile is tapped. The tile ids are right, so the tests read
a machine's check box as its tile's child and never by the check box's own id.

### 6. Confirmed behaviour

- Empty Submit flags the name ("Machine Group Name *, This field is required" in the hint). A name
  without machines shows the banner **"Invalid / Please add machines."**; so does Save in Edit after
  removing every machine.
- Duplicate names are allowed, in Add and in Edit. Names are saved **trimmed**.
- Save in Edit with nothing changed reports "Record updated successfully" and closes — unlike
  Operator Team, which says "No changes to save" and stays open.
- Closing asks "Are you sure you want to exit? Any unsaved changes will be lost." only for a **net**
  change: a typed name or an added machine asks; adding and removing the same machine, or renaming
  and renaming back, closes directly. The alert's X returns to the popup with the input kept.
- Select Machines: Submit is disabled until a machine is ticked and again once it is unticked;
  dismissing the sheet discards its ticks; a tick survives clearing the search; the search ignores
  case; machines already in the group are **not offered** again.
- Search on the list ignores case, and the header counts the search results.
- Sort: Name and Id both ways; Status ascending lists Active first. Filter: Active + Inactive = all.
