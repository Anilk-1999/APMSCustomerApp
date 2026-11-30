# Notes: src/test/resources/features/CustomerLogin/Configurations/Users/UserCreation.feature

Moved here word for word from the feature file's comments and description on 2026-11-18, so the feature reads
as plain business steps. Each heading says where the text sat in the feature.

## About the feature (top of the file, above the Background)

```text
Background navigates to Users list before every scenario.
CommonNavigationSteps short-circuits navigation when the list screen is already visible.
```

## Section "Dropdowns and field interaction" - Scenario: Verify Roles dropdown options

Sat above the scenario.

```text
@appdefect: the back arrow discards a SELECTED ROLE without raising the Confirmation
Alert. The same form does raise it once a text field has been typed into (see "Close
Add New User screen with data"), so an unsaved dropdown choice is lost silently.
```

## Section "Dropdowns and field interaction" - Scenario: Both phone fields carry the country code

Sat above the scenario.

```text
The form carries a country-code control on BOTH phone fields, measured as "+91" with an
India flag. No scenario touched it before, so a build that dropped it would go unnoticed.
```

## Section "UI validation" - Scenario: Users list rows show Status

Sat above the scenario.

```text
A row publishes its status as the bare word Active/Inactive — unlike the phone, email and
role, it carries no label. This was tagged @appfieldmissing until 2026-10-11 because the
check looked for that missing label, not because the app was missing the status.
```

## Section "List screen - count, sort and filter" - Scenario: Users list shows its count badge and both list controls

Sat above the scenario.

```text
Measured on build 1.0.20/35 by diagnostics/ProbeUserFormFacts. The list screen grew
userPage_{add,search,sort,filter}Btn and userCard_item_<id> in this build; no scenario
touched Sort or Filter before.

  Sort offers Id, Name, Status and EMP Code, each with Asc and Desc, plus Apply.
  Filter offers Status (Active, Inactive) and Role (Admin, Maintenance, Manager,
  Super Admin, Supervisor), plus filterWidget_applyBtn.
  Both are POPUPS closed by popupTitle_close.

  The chip ids REPEAT across the groups — filterWidget_filterChip_1 is "Active" under Status
  and "Super Admin" under Role — so a chip is only ever found by its label.
```

## Section "Boundary values (BVA)" - Scenario Outline: The <field> field holds <kept> characters when <typed> are typed

Sat above the scenario.

```text
Measured caps: User Name, Email ID, Emp Code, Address Line I and II, City, State and Country
keep 50 characters; Phone No and Emergency No keep 10; Pin Code keeps 6.
```

## Build 1.0.25.1 (qa.82) - what changed on the User form (26 Nov 2026)

- **Teams is gone** from Add, Edit and View User, for every role. The Teams steps and the scenarios "Create User
  with single Team", "Create User with multiple Teams" and "Verify Teams multi-select" were removed.
- **Roles is a single choice.** The list closes by itself on a pick and the field reads "Roles * | <role>".
- **The Roles list scrolls inside itself.** On stage it holds 9 roles (Super Admin, Admin, Production, Manager,
  Maintenance, Quality, custom admin, sa, m_QA_...) and draws about five, so a role further down is in the screen
  tree only after the LIST is dragged (BasePage popupListOptions / tapPopupListOption). "Supervisor" no longer
  exists; the old fixed pick of it failed every time.
- Roles are set up per customer, so no feature names a role: "User selects Role from dropdown" picks one of the
  roles the list draws, the update picks one other than the current role, and the Roles list scenario reads the
  whole list and picks the last and then the first role.
- The Users Filter "Role" group lists 6 roles (the roles the Users have), not all 9; each chip is checked to be a
  role the Add New User form offers. Its "Status" group showed only "Active" on 26 Nov (the Operators Filter
  also lists only the statuses its records have), so the old "Inactive" chip check was dropped - to be confirmed
  with the dev team whether "Inactive" should always be offered.
- Still a defect (@appdefect "Leaving the Add New User form with only a Role picked asks to confirm"): the back
  arrow leaves without the Confirmation Alert when only a role is picked. The Operator form does raise it when
  only a Level is picked.
- The Users list cards are now `userWidget_item_<n>` and show a second badge `userWidget_roleBadge_<code>` with the
  user's Roles & Levels role (for example "Maintenance Engineer").
- `DuplicateUser.feature` still has "User updates Teams in Duplicate screen", but that feature has no step code
  and no runner, so it was left as it is.
