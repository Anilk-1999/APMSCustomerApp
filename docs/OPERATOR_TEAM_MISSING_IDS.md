# Operator Team module — resource-id status

Read off the running app on **2026-10-14** against **v1.0.21 (versionCode 36)** with
`diagnostics/ProbeTeamScreens`, `diagnostics/ProbeTeamMembers` and `diagnostics/ProbeTeamRules`.
Dumps: `target/ids/teams-*.xml`. Location: Configurations › User › **Operator Team** (below Operators).

## Done in v1.0.21

### List screen

| Control | id |
|---|---|
| Search | `prrOperatorTeams_searchBtn` (also `bottomBarConf_Search`) |
| Add | `prrOperatorTeams_addBtn` (also `bottomBarConf_Add`) |
| Row | `prrOperatorTeamWidget_card_<uuid>` |
| Row → Edit | `prrOperatorTeamWidget_editBtn_<uuid>` |
| Row → Delete | `prrOperatorTeamWidget_deleteBtn_<uuid>` |

### Add / Edit / View Operator Team — one id serves all three

| Field | id |
|---|---|
| Team Code | `addPrrOperatorTeam_codeField` |
| Team Name * | `addPrrOperatorTeam_nameField` |
| Description | `addPrrOperatorTeam_descField` |
| Add Team Member "+" | `addPrrOperatorTeam_addMemberBtn` |
| Submit / Save | `addPrrOperatorTeam_submitBtn` |
| Close X | `prrOperatorTeamTitle_closeBtn` |

### Team member n (0-based)

| Control | id |
|---|---|
| Header ("operator / level / Team lead") | `addPrrOperatorTeam_memberHeader_<n>` |
| Lead star | `addPrrOperatorTeam_memberLeadBtn_<n>` |
| Expand / collapse | `addPrrOperatorTeam_memberExpandBtn_<n>` |
| Remove | `addPrrOperatorTeam_memberRemoveBtn_<n>` |
| Operator * | `addPrrOperatorTeam_memberOperatorField_<n>` |
| Level * | `addPrrOperatorTeam_memberLevelField_<n>` |

### Confirmation Alert

| Control | id |
|---|---|
| Close X | `prrOperatorTeamExitPopup_closeBtn` |
| Yes, Exit | `prrOperatorTeamExitPopup_exitBtn` |

The alert looks identical to the one in Holidays but carries module-specific ids
(Holidays uses `backPop_closeBtn` / `backPop_confirmExitBtn`).

## Still without an id

| Control | Where |
|---|---|
| Team count header ("Operator Team / 6 / View the list …") | List |
| Row text (id, name, status, code, operator count) — the id'd card itself carries no content-desc | List |
| Team ID (`#OPTA…`) | View / Edit |
| Member count "(n)" beside Add Team Members | Add / Edit / View |
| Operator and Level menu options, and the menu's Dismiss scrim | Add / Edit |
| "Invalid / Add at least one team member." banner | Add / Edit |
| "This field is required" messages | Add / Edit |

## Raised with the dev team

### 1. Team Code rules — confirmed working

Team Code does not stop typing at a limit (it accepted 300 characters), but it validates live:

| Team Code | Message on the field | Submit |
|---|---|---|
| 1 character | "Team code must be at least 2 characters" | refused |
| 2 – 50 characters | none | allowed |
| 51 or more | "Maximum 50 characters allowed." | refused |
| a code another team in the unit already uses | "This team code already exists." plus the banner "Alert / Operator team code '<code>' already exists in this unit" | refused |

Team Name and Description, by contrast, stop accepting input at 50 and 250 characters. Covered by
four scenarios in `OperatorTeamCreation.feature`, and the same rules are enforced in Edit.

More Team Code behaviour, each covered by a scenario:

- Letters are upper-cased as they are typed (`ab-12_x` → `AB-12_X`), so uniqueness ignores case:
  `gid` is refused while `GID` exists.
- Spaces around the code are trimmed on save; special characters (`@#…`) are accepted.
- A blank or spaces-only code is replaced by one generated from the Team Name — upper case, `_`
  becomes `-` (`OpTeam_0415` → `OPTEAM-0415`).
- **Clearing the code in Edit and saving keeps the old code** (the save reports success, the row
  still shows the previous code). Creating with a blank code generates one, so this may be
  intended ("blank means unchanged") — please confirm. The scenario asserts the observed behaviour.
- Search matches the Team Code as well as the name.

### 1a. Success messages

- Create: "Success / Operator team created with N member(s)".
- Edit: "Success / Operator team and roster updated".

### 1b. Where Operator Teams are used

A **Production machine operated by a team** offers "Operator Team" in its long-press Action Menus.
It opens "Operator Team Subscription" (`operatorTeamPopup_addBtn`), whose "Select Operator Teams"
sheet (`machineSubsList_searchField`, rows `machineSubsList_itemTile_opteam_<uuid>` reading
"#OPTA… / name") offers every team — a newly created one included. The Level menu offers exactly the
skill levels of the roles in **Roles & Levels**, in position order.

### 2. The list has no Sort or Filter

Every other Configurations list carries Sort and Filter; Operator Team offers only Search and Add.
Covered by `The Operator Team list offers Search and Add only`, so adding them later will be noticed.

### 3. The Operator Team popups carry no Status control

Status shows on the row (`Active`) but cannot be changed from Add, Edit or View — the same as
Holidays and Shifts.

### 4. Confirmed behaviour

- The first member added becomes Team lead automatically; "Make team lead" moves the lead, and
  there is only ever one lead. Removing the lead hands the lead back to the remaining member.
- An operator already in the team is not offered again in another member's Operator menu.
- Empty Submit flags only Team Name; a name with no members shows the banner
  "Invalid / Add at least one team member."; a member without Operator or Level shows
  "This field is required" on each; a spaces-only Team Name is refused.
- Closing a popup with a **net** change asks "Are you sure you want to exit? Any unsaved changes
  will be lost."; adding a member and removing it again counts as no change and closes directly.
- Save in Edit with nothing changed shows the banner **"Alert / No changes to save"** and keeps the
  popup open. Holidays behaves differently — it closes as if saved — so the two modules disagree.
- Team names are saved **trimmed** (`"  OpTeam_1234  "` is stored as `OpTeam_1234`). Holidays does
  not trim — see `HOLIDAY_MISSING_IDS.md` item 6.
- The View popup lists members in a different order from the one they were added in (the second
  member added can appear first). The tests check the set of members and the Team lead, not the order.
- An Operator or Level field in View reports `enabled=true` in the accessibility tree although it
  is drawn greyed out; the read-only check therefore taps it and requires that no menu opens.
