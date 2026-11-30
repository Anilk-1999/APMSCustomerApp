# User module — UI elements that expose no `resource-id`

**For the APMS app developers.** The automation suite drives the User module end to end
(102 scenarios). The Users **list** screen publishes ids and the suite now uses every one of them.
The **Add New User**, **View User** and **Edit User** screens publish **none at all** — 35 of the
37 controls the suite has to reach carry no id, so each one is matched on a caption, a hint, a
class name or an XPath instead.

Those fallbacks break whenever a caption, a help string or the widget tree changes. A label edit
that no user would notice can fail a dozen scenarios, and it fails them with a confusing message,
because the locator simply stops matching.

Captured on 5 Oct 2026 from the live app (`com.apms.ai`, Android 11, 720x1600) by
`diagnostics/InspectModuleIds` — the screens were dumped, scrolled to the bottom, and dumped again,
so this list is the whole form, not just the part that fits on one screen.

Naming below follows the conventions the app already uses elsewhere: `addMachine_*`,
`bottomBarConf_*`, `common_*`, `drawerComponent_*`.

---

## What the app already publishes (and the suite already uses)

| Element | Screen | `resource-id` |
|---------|--------|---------------|
| Add / Search / Sort / Filter | Users list bottom bar | `bottomBarConf_Add`, `bottomBarConf_Search`, `bottomBarConf_Sort`, `bottomBarConf_Filter` |
| Back arrow | Users list | `common_backButton` |
| Unit selector | Users list | `changeUnit_selectorBtn` |
| Profile button | Dashboard | `common_profileButton` |
| Drawer menu items | Account Preferences | `drawerComponent_menuItem_*` |

---

## Priority 1 — Add / Edit User form fields

Matched on a hint today. These are the fields every creation and update scenario types into.

| # | Element | Type | Matched on today | Suggested id |
|---|---------|------|------------------|--------------|
| 1 | User Name * | EditText | `hint` starts "User Name" | `addUser_nameInput` |
| 2 | Email ID * | EditText | `hint` starts "Email ID" | `addUser_emailInput` |
| 3 | Phone No * | EditText | `hint` starts "Phone No" | `addUser_phoneInput` |
| 4 | Emergency No | EditText | `hint` starts "Emergency No" | `addUser_emergencyNoInput` |
| 5 | Emp Code | EditText | `hint` starts "Emp Code" | `addUser_empCodeInput` |
| 6 | Address Line I | EditText | `hint` starts "Address Line I" | `addUser_addressLine1Input` |
| 7 | Address Line II | EditText | `hint` starts "Address Line II" | `addUser_addressLine2Input` |
| 8 | Pin Code | EditText | `hint` starts "Pin Code" | `addUser_pinCodeInput` |
| 9 | City | EditText | `hint` starts "City" | `addUser_cityInput` |
| 10 | State | EditText | `hint` starts "State" | `addUser_stateInput` |
| 11 | Country | EditText | `hint` starts "Country" | `addUser_countryInput` |

> **Hints change under validation.** When a field fails validation the app **appends** the error to
> the hint, so the hint is no longer the caption it was. Every locator therefore has to match on
> "starts with", which is exactly the kind of workaround an id removes.

## Priority 2 — pickers and date fields

These are the ones that cost the most test time today, because they are neither inputs nor marked
clickable and have to be reached by position.

| # | Element | Type | Matched on today | Suggested id |
|---|---------|------|------------------|--------------|
| 12 | Blood Group * | Button | `content-desc` = "Blood Group *" | `addUser_bloodGroupDropdown` |
| 13 | Date of Birth | **View** | `hint` = "Date of Birth" | `addUser_dobField` |
| 14 | Date of Joining | **View** | `hint` = "Date of Joining" | `addUser_dojField` |
| 15 | Country code / flag | View | `content-desc` = the flag emoji + "+91" | `addUser_countryCodeSelector` |
| 16 | Roles * | Button | `content-desc` = "Roles *" | `addUser_rolesDropdown` |
| 17 | Teams | View | `content-desc` starts "Teams" | `addUser_teamsField` |

> **13 and 14 report `clickable=false`** and are plain `android.view.View` nodes. They open a date
> picker when tapped, so the flag is wrong — the automation has to tap them by coordinate, which is
> slow and brittle. Either an id or a correct `clickable` flag would fix it; both would be better.
>
> **15 is matched on an emoji.** The country-code selector's only label is the flag character. That
> is the most fragile locator in the module.

## Priority 3 — approval toggles and screen buttons

| # | Element | Type | Matched on today | Suggested id |
|---|---------|------|------------------|--------------|
| 18 | Production Approval toggle | View | `content-desc` = "Production Approval" | `addUser_productionApprovalToggle` |
| 19 | Quality analyst toggle | View | `content-desc` = "Quality analyst" | `addUser_qualityAnalystToggle` |
| 20 | Product Setup Approver toggle | View | `content-desc` = "Product Setup Approver" | `addUser_productSetupApproverToggle` |
| 21 | Submit (Add form) | Button | `content-desc` = "Submit" | `addUser_submitButton` |
| 22 | Save (Edit form) | Button | `content-desc` = "Save" | `editUser_saveButton` |
| 23 | Back arrow on the Add/Edit form | Button | unlabelled button in the top-left corner | `addUser_backButton` |

> **23 has no label and no id**, so it is found by screen position. It is the only way out of the
> form without submitting, and the system Back button is not an option — it pops Flutter routes
> unpredictably.

## Priority 4 — list rows, row actions and the View screen

| # | Element | Type | Matched on today | Suggested id |
|---|---------|------|------------------|--------------|
| 24 | A user row in the list | View | `content-desc` starts "#USA…" | `userWidget_item_<userId>` |
| 25 | Edit (row swipe action) | Button | `content-desc` = "Edit" | `userRow_editButton` |
| 26 | Delete (row swipe action) | Button | `content-desc` = "Delete" | `userRow_deleteButton` |
| 27 | Duplicate (row swipe action) | Button | `content-desc` = "Duplicate" | `userRow_duplicateButton` |
| 28 | Duplicate (View User screen) | Button | `content-desc` = "Duplicate" | `viewUser_duplicateButton` |

> **24 is the one that matters most for the list.** Other modules publish a row id
> (`activityWidget_item_0`, `machineSubsList_itemTile_*`), so the Users list is the exception. Today
> a row is found by the record code inside a multi-line `content-desc`, and every row-level
> scenario depends on that string's exact shape.
>
> **25–28: the same caption appears twice.** "Duplicate" is both a swipe action on a row and a
> button on the View screen, so the two can only be told apart by which screen is open.

---

## One behaviour worth confirming

On the **Edit User** screen, `Email ID *` is an `android.view.View`, not an `EditText` — on the Add
screen the same field is an `EditText`. That reads as "email cannot be changed after creation". If
that is intended, no change is needed; we only want to be sure it is deliberate rather than a
side effect of how the Edit form is built.
