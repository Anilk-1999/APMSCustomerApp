# Module Flow Standard (APMS Customer App — Test Automation)

The **canonical Gherkin flow + step vocabulary** every Configuration module must follow, derived from the
reference modules **Users** and **Operators**. Use this when building automation for any new module
(Machines, Shifts, Scraps, Products, Reasons, etc.) so feature files, step phrasing, coverage, and
conventions stay identical across the suite.

> Replace the placeholders when applying:
> - `{Entity}` — singular module noun, e.g. `Machine`, `User`, `Scrap`
> - `{Entities}` / `{List}` — plural / list name, e.g. `Machines`
> - `{Section}` — Configuration section header, e.g. `Machine`, `User`, `Unit`, `Product`
> - `{Screen}` — `Add New {Entity}` / `Edit {Entity}` / `View {Entity}` (screen) **or** popup equivalents
> - `{popup vs screen}` — some modules use full **screens** (User/Operator/Machine), others use **popups**
>   (Scrap/Shift). Keep the verbs (`back arrow` for screens, `Close "X"` for popups) consistent with the UI.

---

## 0. Global conventions (apply to every module)

**Architecture**
- Page Object Model: one `pageObject.configurations.{Entity}Page` extending `BasePage`.
- **Split step files**, one per flow, all in one package `StepDefinitions.configurations.{entities}`:
  `{Entity}CreationSteps`, `{Entity}UpdateSteps`, `{Entity}ViewSteps`, `{Entity}DeleteSteps`,
  `{Entity}{Machine|Unit}SubscriptionSteps`.
- Each step text is defined **exactly once** across the package. Common steps live in
  `StepDefinitions.common` (`CommonFormSteps`, `CommonNavigationSteps`) and are **never redefined**.
- One **runner per flow** in `testRunner` + an optional combined `{Entities}TestRunner`. Glue is always:
  `{"StepDefinitions.common", "StepDefinitions.configurations.login", "StepDefinitions.configurations.{entities}", "hooks"}`.

**Timing (mandatory)**
- **No `Thread.sleep`. No hardcoded delays.**
- Implicit wait = **0** during element scans: `elementUtils.disableImplicitWait()` → `findElements(...)` →
  `restoreImplicitWait()`. All real waits are **explicit** `WebDriverWait` polling.

**Keyboard (since 26 Nov 2026)** — runs use **no on-screen keyboard**: the session switches the device to Appium's
EmptyIME (`appium:hideKeyboard`), so fields are tapped and typed with nothing covering the form. A scenario that
checks the keyboard itself (a number keypad, or that a read-only field opens no keyboard) **must carry
`@devicekeyboard`**; the hooks switch the device's own keyboard on for it and off after. Without the tag such a
check passes or fails without proving anything. `-DdeviceKeyboard=true` keeps the device keyboard for a whole run.
Text always goes in through a **tapped (focused)** field: text set on an unfocused field shows but the app does not
take it as input.

**Locators** — `AppiumBy.accessibilityId` → `androidUIAutomator` → `xpath` (last resort). Match EditText
hints with `starts-with(@hint,'...')` (Flutter appends `, This field is required` on error). Dropdowns
render as `Button[content-desc='Label\nvalue']`.

**Data** — `DataGenerator.random{Entity}Name()` etc.; persist the created name via
`ScenarioContext.{ENTITY}_NAME` + `GlobalTestData` + `GlobalEntityStore` (clear on delete).

**Reuse from common** (do NOT redefine): `User clicks on profile icon`,
`User clicks on {string} section`, `User clicks on {string} feature`,
`verify that the {string} screen is displayed`, `verify the {string} section is displayed`,
`verify user navigates to {string} list screen`, search shorthand
(`User clicks on search icon`, `User taps on search input field`,
`User clears existing text in search field`, `User waits for search results to load`,
`User clicks search close X button`, `search field should be closed`,
`module list should be in normal state`), `{string} popup should be displayed`,
`User clicks Submit button`, `User clicks Save button`, `all fields should be properly aligned`,
and the **status** steps (`User clicks on Status button`, `Status confirmation popup should be displayed`,
`status should be changed to Inactive/Active`, `status should remain unchanged`,
`only one confirmation popup should appear`).

**Background (every feature file)**
```gherkin
Background:
  When User clicks on profile icon
  When User clicks on "Configurations" section
  When User clicks on "{Entities}" feature
```
The **first scenario** of each feature uses the verbose nav assertion form:
```gherkin
  When User clicks on profile icon
  Then verify that the "Account Preferences" screen is displayed
  When User clicks on "Configurations" section
  Then verify the "{Section}" section is displayed
  When User clicks on "{Entities}" feature
  Then verify user navigates to "{Entities}" list screen
```

---

## 1. CREATION flow — `{Entity}Creation.feature`

**Section headers (in order)**
```
# NAVIGATION FLOW
# OPEN ADD NEW {ENTITY} SCREEN
# POSITIVE SCENARIOS
# DROPDOWN / FIELD INTERACTION
# NEGATIVE — MANDATORY FIELD VALIDATION
# NEGATIVE — <each constrained field> VALIDATION   (Email / Phone / numeric / length …)
# EDGE CASE SCENARIOS
# UI VALIDATION SCENARIOS
```

**Canonical steps**
```
# open
User clicks on "+ Add" button in {Entities} list screen
"Add New {Entity}" screen should be displayed
<Field> field should be visible            # one per field
<Field> dropdown should be visible         # one per dropdown
Submit button should be visible in Add New {Entity} screen

# input (mandatory + optional)
User enters valid <Field>
User selects <Field> from dropdown
User leaves <Field> empty
User does not select <Field>
User enters only spaces in <Field> field
User enters <Field> with leading and trailing spaces
User enters invalid <Field> format          # email/format fields
User enters existing <Field>                 # duplicate fields
User attempts to enter more than N digits in <Field> field

# submit + outcome
User clicks Submit button in Add New {Entity} screen
{Entity} should be created successfully
newly created {Entity} should be visible in {Entities} list screen
system should trim spaces and create {Entity} successfully

# validation outcomes
"This field is required" should be displayed
"<Field> is required" should be displayed
<field> format validation error should be displayed
duplicate <Field> error should be displayed
<Field> field should not accept more than N digits
<Field> field should contain exactly N digits
<Field> field should show numeric keyboard only

# back / cancel (Confirmation Alert ONLY when data was entered)
User clicks back arrow in Add New {Entity} screen
"Confirmation Alert" popup should be displayed
User clicks on "Yes, Exit" button on the confirmation popup
screen should be closed without saving {Entity} data
{Entity} should be navigate into "{Entities}" list

# edge
User clicks Submit button multiple times quickly in Add New {Entity} screen
system should prevent duplicate {Entity} creation
user should be able to scroll the Add New {Entity} form
```

**Scenario checklist (must cover)**
- Navigate to list; open Add screen + **all fields visible**.
- Create with **mandatory only**; create with **all fields**; create **without optional fields**.
- Each **dropdown**: open → options shown → select (+ multi-select where applicable).
- **Negative mandatory**: submit empty (all required errors), one-missing per mandatory field, only-spaces.
- **Negative field-specific**: invalid format, duplicate, < min length, > max length, non-numeric.
- **Boundary**: max-length / single-char / numeric / special chars (assert **field retains value**).
- **Edge**: rapid Submit (no duplicate), close-with-data → Confirmation Alert → Yes, Exit,
  close-without-data → no alert, form scroll.
- **UI**: fields aligned; list row shows ID / Name / key fields / Status.

---

## 2. UPDATE flow — `{Entity}Update.feature`

**Section headers**
```
# SEARCH + SWIPE + EDIT FLOW
# POSITIVE SCENARIOS
# NEGATIVE — MANDATORY FIELD VALIDATION
# NEGATIVE — <field> VALIDATION
# STATUS MANAGEMENT
# EDGE CASE SCENARIOS
# UI VALIDATION SCENARIOS
```

**Canonical steps**
```
# search + swipe + open edit (search shorthand from common)
User enters newly created {Entity} Name
system should display matching {Entity} results
User verifies {Entity} appears in list
User swipes {Entity} record from right to left
Edit option should be visible
User clicks on Edit button
"Edit {Entity}" screen should be displayed

# edit-screen field state
{Entity} ID should be visible and non-editable in Edit {Entity} screen
<Field> field should be pre-filled and editable
<Field> field should be visible and non-editable in Edit {Entity} screen   # read-only fields
Status should be visible and clickable in Edit {Entity} screen
Save button should be visible in Edit {Entity} screen

# update actions
User updates <Field>
User clears <Field> field
User clicks Save button in Edit {Entity} screen
User clicks Save button in Edit {Entity} screen without making changes

# outcomes
{Entity} should be updated successfully
updated {Entity} should be reflected in list
changes should not be saved in {Entity}

# status (reuse common status steps)
User clicks on Status button
Status confirmation popup should be displayed
User clicks on "Yes, Change" button
status should be changed to Inactive
status should be changed to Active
status should remain unchanged
only one confirmation popup should appear

# back / cancel
User clicks back arrow in Edit {Entity} screen
"Confirmation Alert" popup should be displayed
User clicks on "Yes, Exit" button on the confirmation popup

# edge
User swipes {Entity} record from right to left multiple times quickly
only one Edit option should be visible in {Entity} list
User clicks Save button multiple times quickly in Edit {Entity} screen
system should prevent duplicate {Entity} update
```

**Scenario checklist**
- Search + open Edit + **verify all fields pre-filled / editability** (incl. ID & read-only fields).
- Update **all fields**; update **each field individually**; **clear optional** + save; **save no-change**.
- Trim spaces on update; verify **read-only fields cannot change** (e.g. Email/ID where applicable).
- **Status**: Active→Inactive, Inactive→Active, both directions, **cancel** (unchanged), **rapid toggle** = one popup.
- **Negative**: empty/only-spaces mandatory, duplicate, format, length.
- **Edge**: rapid Save (no dup), rapid swipe (one Edit), close-unsaved → Confirmation Alert.
- **UI**: fields aligned, editable enabled, form scroll.

---

## 3. VIEW flow — `View{Entity}Details.feature`

**Section headers**
```
# NAVIGATION — OPEN VIEW {ENTITY} SCREEN
# MANDATORY FIELD VISIBILITY
# OPTIONAL FIELD VISIBILITY
# READ-ONLY ASSERTIONS
# DATA ACCURACY
# EDGE CASE SCENARIOS
# UI VALIDATION SCENARIOS
```
(Add `# DUPLICATE BUTTON` if the module's View has a Duplicate action.)

**Canonical steps** (View opens by **tapping the record**)
```
User clicks on the {Entity} record
"View {Entity}" screen should be displayed
User opens View {Entity} screen
<Field> should be visible in View {Entity} screen
all {Entity} View fields should be non-editable
<Field> field is non-editable in View {Entity} screen
all {Entity} fields should be read-only in View {Entity} screen
Save button should NOT be visible
Edit option should NOT be available
<Field> should match created data
<Field> should match updated data
User clicks back arrow in View {Entity} screen
no Confirmation Alert should appear
# edge
User clicks {Entity} record multiple times quickly
only one View {Entity} screen should open
user should be able to scroll and view all content in View {Entity} screen
all {Entity} View fields should be aligned properly
```

**Scenario checklist**
- Open by tap; back → **no Confirmation Alert** (read-only).
- **Mandatory** + **optional** fields visible; mandatory-only record.
- **Read-only**: all fields non-editable, no Save, no Edit.
- **Data accuracy**: values match created; values match **after update**.
- **Edge**: rapid tap → one View; scrollable.
- **UI**: aligned/readable.

---

## 4. DELETE flow — `{Entity}Delete.feature`

**Section headers**
```
# NAVIGATION & SWIPE — REVEAL DELETE OPTION
# DELETE CONFIRMATION POPUP — UI VALIDATION
# POSITIVE SCENARIOS — CONFIRM DELETE
# NEGATIVE SCENARIOS — CANCEL DELETE
# EDGE CASE SCENARIOS
# UI VALIDATION SCENARIOS
```

**Canonical steps**
```
# background setup creates a disposable record (clears GlobalEntityStore on success)
User has already created a {Entity} for delete

# swipe reveal (Delete-click via common "User clicks on {string} option")
User swipes {Entity} record from right to left
Edit option should be visible
delete icon should be clearly visible after swipe
User clicks on "Delete" option

# confirmation popup
Delete Confirmation popup should be displayed
delete confirmation message should be displayed
"Delete" button should be visible in Delete Confirmation popup
X close button should be visible in Delete Confirmation popup
User confirms {Entity} deletion
User closes Delete Confirmation popup without deleting

# outcomes
{Entity} should be deleted successfully
delete success message should be displayed
{Entity} should not be deleted
{Entity} record should be displayed in list
no results should be displayed
deleted {Entity} should not be present
list UI should update immediately

# edge
user performs partial swipe
delete option should not trigger incorrectly
```

**Scenario checklist**
- Search+verify; swipe reveals Edit + Delete (+ Duplicate if present).
- Confirmation popup UI; **confirm delete → success**; deleted absent in search; list updates;
  persistence after re-search.
- **Cancel** via X → not deleted → still in list.
- **Edge**: partial swipe doesn't trigger; rapid swipe+Delete no crash.
- **UI**: popup layout.

Delete locators are shared across modules:
`DELETE_BTN = //android.widget.Button[@content-desc='Delete' or @text='Delete']`,
`DELETE_CONFIRMATION_POPUP` matching `Delete Confirmation` / `Are you sure`.

---

## 5. SUBSCRIPTION flows — `{Entity}{Machine|Unit}Subscription.feature`

Opened via **long-press → Action Menus bottom sheet → <option>**.

**Section headers (editable subscription, e.g. Machine)**
```
# NAVIGATION — SEARCH + LONG PRESS + ACTION MENU
# POSITIVE SCENARIOS — ADD <ITEMS>
# POSITIVE SCENARIOS — DELETE <ITEMS>
# NEGATIVE SCENARIOS
# EDGE CASE SCENARIOS
# UI VALIDATION SCENARIOS
```

**Canonical steps**
```
User long presses on {Entity} record
Action Menus bottom sheet should be displayed
Machine Subscription option should be visible in Action Menus
User clicks on Machine Subscription option
Machine Subscription popup should be displayed
"+" add machine button should be visible
Submit button should be visible in Machine Subscription popup
Close "X" button should be visible in Machine Subscription popup

# add
User clicks "+" button in Machine Subscription popup
"Select Machines" bottom sheet should be displayed
User selects one machine from bottom sheet
User selects multiple machines from bottom sheet
User clicks Submit button in Select Machines bottom sheet
selected machine(s) should be added to Machine Subscription list
each machine in list should have a delete icon

# save
User clicks Submit button in Machine Subscription popup
Machine Subscription should be saved successfully

# delete
User clicks delete icon on one machine in list
User deletes multiple machines from Machine Subscription list
User deletes all machines from Machine Subscription list
that machine should be removed from Machine Subscription list
Machine Subscription list should be empty

# close
User clicks Close "X" button in Machine Subscription popup
Machine Subscription popup should be closed without saving

# edge
User clicks "+" button in Machine Subscription popup multiple times quickly
only one "Select Machines" bottom sheet should be displayed
User clicks Submit button in Machine Subscription popup multiple times quickly
system should prevent duplicate Machine Subscription save
User clicks delete icon multiple times quickly on one machine
that machine should be removed only once from Machine Subscription list
```

**Read-only subscription (e.g. Unit)** — no add/delete/Submit:
```
Unit Subscription popup should be displayed
unit names should be visible in Unit Subscription popup
Unit Subscription popup should be read-only
no Submit button should be present in Unit Subscription popup
Unit Subscription popup should show empty state message
User clicks Close "X" button in Unit Subscription popup
```

**Scenario checklist**
- Long-press → Action Menus shows option(s); open popup + UI; empty state.
- Add single / multiple / append; persists after save; each item has delete icon.
- Delete single / multiple / all + save; re-add in same session.
- Submit-without-selection closes sheet, nothing added; close-without-saving discards.
- Edge: rapid "+" = one sheet, rapid Submit = no dup save, rapid delete = removed once.
- UI: popup + bottom-sheet aligned; multi-select enabled.

---

## 6. Cross-cutting conventions (do these the same everywhere)

| Convention | Rule |
|---|---|
| **Confirmation Alert** | Leaving an Add/Edit screen **with unsaved data** → `"Confirmation Alert" popup should be displayed` → `User clicks on "Yes, Exit" button on the confirmation popup`. **No data** → straight back to list, no alert. |
| **Return to list** | End every scenario back on the list: `{Entity} should be navigate into "{Entities}" list` (after closing search where used). Negative/popup-left-open scenarios must clean up (close X / back) so the next scenario's Background nav succeeds. |
| **Status change** | Always via the shared common status steps + `"Yes, Change"`. Cover both directions, cancel, and rapid-toggle = one popup. |
| **Search** | Always the common search shorthand; finish with `User clicks search close X button` → `search field should be closed`. |
| **Strict assertions** | Assert **real element state**, never just "screen stable": field value retained (`getXxxValue` vs typed), dropdown value selected, exact selected-count, the specific required error, record present/absent in list. Avoid weak "handle safely" except for true stability checks (e.g. rapid-submit). |
| **Validation** | Use `starts-with(@hint,'<Field>')` and poll for `"This field is required"` (desc + text); fall back to "still on Add/Edit screen" only as a secondary signal. |
| **Image/avatar upload** | **Deferred app-wide** — skip per module, do not re-flag. |

---

## 7. Coverage matrix (target per flow)

| Category | Creation | Update | View | Delete | Subscription |
|---|---|---|---|---|---|
| Positive | ✅ mandatory-only, all-fields, optional-omitted | ✅ all + per-field, no-change | ✅ open + data accuracy | ✅ confirm delete | ✅ add single/multiple, save |
| Negative | ✅ each mandatory, format, duplicate | ✅ each mandatory, duplicate, format | n/a (read-only) | ✅ cancel | ✅ submit-no-selection |
| Boundary | ✅ max/min/length/numeric/special | ✅ length/format | — | — | ✅ max items |
| Edge | ✅ rapid-submit, close-with/without-data | ✅ rapid-save, rapid-swipe, close-unsaved | ✅ rapid-tap=one view | ✅ partial/rapid swipe | ✅ rapid +/submit/delete |
| Functional | ✅ create end-to-end, dropdown selects | ✅ status both ways, recompute | ✅ data-after-update | ✅ persistence, list-updates | ✅ persist/re-add |
| UI | ✅ aligned, list row fields | ✅ aligned, editable | ✅ aligned, read-only | ✅ popup layout | ✅ popup + sheet layout |

---

## 8. Definition of done (per module)

1. `mvn -q -DskipTests test-compile` → **exit 0**.
2. `mvn test -Dtest={Entity}<Flow>Runner -Dcucumber.execution.dry-run=true` → **0 undefined / 0 ambiguous /
   0 duplicate**, BUILD SUCCESS, for **every** flow runner.
3. No `Thread.sleep`; implicit wait 0 during scans; explicit waits only.
4. Every on-screen **action** has a step + at least one scenario (no missed actions).
5. Coverage matrix (§7) satisfied with **strict assertions** (§6).
