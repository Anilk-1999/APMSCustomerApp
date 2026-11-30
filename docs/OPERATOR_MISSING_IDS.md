# Operator module — resource-id status

Read off the running app on **2026-10-12** against **v1.0.21 (versionCode 36)** with
`diagnostics/InspectModuleIds -Dmodule=Operators`. Dumps: `target/ids/operators-*.xml`.

## Done in v1.0.21 — all 13 form fields now have ids

The same id serves Add, Edit and View, so one locator covers all three screens.

| Field | id |
|---|---|
| Operator Name * | `addNewOperator_operatorNameField` |
| Email ID | `addNewOperator_emailField` |
| Phone No * | `addNewOperator_phoneField` |
| Emergency No | `addNewOperator_emergencyPhoneField` |
| Operator Code | `addNewOperator_operatorCodeField` |
| Date of Birth | `addNewOperator_dobField` |
| Date of Joining | `addNewOperator_dojField` |
| Address Line I | `addNewOperator_addressLine1Field` |
| Address Line II | `addNewOperator_addressLine2Field` |
| Pin Code | `addNewOperator_pinCodeField` |
| City | `addNewOperator_cityField` |
| State | `addNewOperator_stateField` |
| Country | `addNewOperator_countryField` |

The suite was migrated off the hint-based XPaths onto these on 2026-10-12. That removes a whole
class of failure: the app appends its validation message to a field's `hint`, so a hint locator
stopped matching the moment the field went into error. An id does not move.

## Raised with the dev team — row id comes through as `null`

```
mcOperatorWidget_operatorCard_null      ← every row carries the SAME id
```

In v1.0.20 each row had its own (`operatorCard_item_1316`). In v1.0.21 the suffix is the literal
string `null` on all of them, so a row cannot be addressed by id. The suite identifies rows by
their `content-desc` instead, which works, so nothing is blocked — but per-row ids would be
better, and `_delete` / `_edit` / `_duplicate` hang off the same prefix.

## Also renamed in v1.0.21 — worth knowing for the next upgrade

| v1.0.20 | v1.0.21 |
|---|---|
| `operatorPage_sortBtn` | `mcOperator_sortBtn` |
| `operatorPage_filterBtn` | `mcOperator_filterBtn` |
| `operatorPage_searchBtn` | `mcOperator_searchBtn` |
| `operatorPage_addBtn` | `mcOperator_addBtn` |

These broke 7 scenarios on the first run against the new build. Not a defect — but an id rename
costs a debugging cycle, so it is worth flagging in release notes.

## Still without an id

| Control | Where |
|---|---|
| Blood Group (dropdown trigger) | Add / Edit |
| Submit | Add |
| Save | Edit |
| Status (toggle) | Edit |

**Submit is the one that bites.** It is matched by the caption "Submit", and the bottom sheets
use that caption too — so the form's Submit and a sheet's Submit are indistinguishable by text.
That has already caused a wrong-button tap in this module.
