package pageObject.configurations.operators;

import utilities.Locators;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import pageObject.BasePage;
import utilities.DataGenerator;
import utilities.ElementUtils;
import utilities.GlobalTestData;
import utilities.SwipeHelper;

/** The Add New Operator form, and the root of the Operator pages: the locating, scrolling
 *  and gesture work every Operator flow needs lives here. */
public class OperatorCreatePage extends pageObject.BasePage {

    public OperatorCreatePage(AndroidDriver driver) {
        super(driver);
        // Each field is typed and its keyboard closed by the test: see KeyboardUtils.skipWaitingForRisingKeyboard.
        keyboardUtils.skipWaitingForRisingKeyboard();
    }

    /** Scrolls without a press-and-hold: one on a text field raised the "Paste" bubble (see BasePage). */
    @Override
    protected boolean dragsWithoutHold() { return true; }

    /** MEASURED on this module: reading a field back with the keyboard still up took the
     *  in-scope suite from 2527 s to 2192 s. The Users module measured the opposite - its form
     *  is taller, so an open keyboard costs the next field more than it saves this one - which
     *  is why this is per module and not a default. */
    @Override
    protected boolean readsBackWithKeyboardOpen() { return true; }


    // ═══════════════════════════════════════════════════════════
    //  SCREEN TITLE LOCATORS (full screens)
    // ═══════════════════════════════════════════════════════════

    protected static final By ADD_OPERATOR_SCREEN = io.appium.java_client.AppiumBy.accessibilityId("Add New Operator");

    protected static final By EDIT_OPERATOR_SCREEN = io.appium.java_client.AppiumBy.accessibilityId("Edit Operator");

    protected static final By VIEW_OPERATOR_SCREEN = io.appium.java_client.AppiumBy.accessibilityId("View Operator");

    // ═══════════════════════════════════════════════════════════
    //  ADD / EDIT SCREEN — EDITABLE FIELDS
    // ═══════════════════════════════════════════════════════════

    protected static final By OPERATOR_NAME_INPUT = Locators.id("addNewOperator_operatorNameField");

    // Email is editable on both Add and Edit Operator screens
    protected static final By EMAIL_INPUT = Locators.id("addNewOperator_emailField");

    protected static final By PHONE_INPUT = Locators.id("addNewOperator_phoneField");

    protected static final By EMERGENCY_NO_INPUT = Locators.id("addNewOperator_emergencyPhoneField");

    protected static final By OPERATOR_CODE_INPUT = Locators.id("addNewOperator_operatorCodeField");

    // Blood Group is a Button (dropdown trigger) — content-desc = "Blood Group *" when unselected
    protected static final By BLOOD_GROUP_BTN = utilities.Locators.classWithDescriptionStartingWith("android.widget.Button", "Blood Group");

    // DOB and DOJ are android.view.View (NOT EditText) — same pattern as UsersPage.
    // starts-with REQUIRED: in the error state the app APPENDS the error to the hint
    // (e.g. "Date of Joining, Invalid date format") — exact matches then find NOTHING.
    protected static final By DOB_FIELD = Locators.id("addNewOperator_dobField");

    protected static final By DOJ_FIELD = Locators.id("addNewOperator_dojField");

    protected static final By ADDRESS1_INPUT = Locators.id("addNewOperator_addressLine1Field");

    protected static final By ADDRESS2_INPUT = Locators.id("addNewOperator_addressLine2Field");

    protected static final By PIN_CODE_INPUT = Locators.id("addNewOperator_pinCodeField");

    protected static final By CITY_INPUT = Locators.id("addNewOperator_cityField");

    protected static final By STATE_INPUT = Locators.id("addNewOperator_stateField");

    protected static final By COUNTRY_INPUT = Locators.id("addNewOperator_countryField");

    // ═══════════════════════════════════════════════════════════
    //  EDIT SCREEN — READ-ONLY / STATE FIELDS
    // ═══════════════════════════════════════════════════════════

    // Operator ID badge — content-desc starts with "#OPA"
    protected static final By OPERATOR_ID_FIELD = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionStartsWith(\"#OPA\")");

    // Status toggle — clickable, content-desc is "Active" or "Inactive"
    protected static final By STATUS_FIELD = io.appium.java_client.AppiumBy.androidUIAutomator("new UiSelector().className(\"android.view.View\").descriptionMatches(\"Active|Inactive\")");

    // Edit button revealed by swipe on a list record
    protected static final By EDIT_BTN = AppiumBy.accessibilityId("Edit");

    // ═══════════════════════════════════════════════════════════
    //  FORM ACTION BUTTONS
    // ═══════════════════════════════════════════════════════════

    protected static final By SUBMIT_BTN = utilities.Locators.classWithDescription("android.widget.Button", "Submit");

    // ═══════════════════════════════════════════════════════════
    //  DATE PICKER CONTROLS
    // ═══════════════════════════════════════════════════════════

    protected static final By BLOOD_GROUP_AS_BUTTON = utilities.Locators.classWithDescriptionStartingWith("android.widget.Button", "Blood Group");

    protected static final By BLOOD_GROUP_AS_VIEW = utilities.Locators.classWithDescriptionStartingWith("android.view.View", "Blood Group");

    protected static final By ERR_PIN_CODE = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\"(?i).*(6.*digit|digit.*6|pin.*code|pincode).*\")");

    protected static final By ERR_DOJ = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\"(?i).*(joining|DOJ|date of join|date.*joining).*\")");

    // An empty Machine Subscription popup reads "No results found" (build 1.0.21).
    protected static final By MACHINE_SUB_EMPTY = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\"(?i).*(no results found|no machine|empty|no data|not subscribed).*\")");

    protected static final By ADD_BY_LABEL = AppiumBy.accessibilityId("+ Add");

    protected static final By ANY_EDIT_TEXT = org.openqa.selenium.By.className("android.widget.EditText");

    protected static final By YES_EXIT = Locators.EXIT_CONFIRM;

    protected static final By YES_EXIT_BY_CLASS = utilities.Locators.EXIT_CONFIRM;

    protected static final By DATE_PICKER_OK = AppiumBy.accessibilityId("OK");
    protected static final By DATE_PICKER_CANCEL = AppiumBy.accessibilityId("Cancel");

    // ═══════════════════════════════════════════════════════════
    //  VALIDATION ERRORS
    // ═══════════════════════════════════════════════════════════

    protected static final By ERR_FIELD_REQUIRED = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"This field is required\")");

    protected static final By ERR_INVALID_EMAIL = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\"(?i).*(invalid.*email|valid.*email|email.*format).*\")");

    protected static final By ERR_DUPLICATE_PHONE = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\"(?i).*(phone.*already|already.*phone|duplicate.*phone).*\")");

    protected static final By ERR_INVALID_PHONE = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\"(?i).*(invalid.*phone|phone.*digit|must be 10|10.*digit|Phone No is required).*\")");

    protected static final By ERR_INVALID_EMERGENCY = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\"(?i).*(invalid.*emergency|emergency.*digit|emergency.*10|10.*digit|must be 10).*\")");

    protected static final By ERR_ANY_VALIDATION = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\"(?i).*(required|invalid|already exists|already exist|duplicate|exceed|digit|format|must be|already taken|already registered).*\")");

    protected static final By ERR_ANY_VALIDATION_TEXT = AppiumBy.androidUIAutomator(
            "new UiSelector().textMatches(\"(?i).*(required|invalid|already exists|already exist|duplicate|exceed|digit|format|must be|already taken|already registered).*\")");

    // ═══════════════════════════════════════════════════════════
    //  ACTION MENUS BOTTOM SHEET
    //  Operators only have Machine Subscription (no Unit Subscription)
    // ═══════════════════════════════════════════════════════════

    protected static final By ACTION_MENUS_SHEET = io.appium.java_client.AppiumBy.accessibilityId("Action Menus");

    protected static final By MACHINE_SUBSCRIPTION_OPTION = io.appium.java_client.AppiumBy.accessibilityId("Machine Subscription");

    // ═══════════════════════════════════════════════════════════
    //  MACHINE SUBSCRIPTION POPUP
    //  Build 1.0.21 (probed 2026-10-28, diagnostics/InspectOperatorMachineSubscription): the
    //  "Machine Subscription" title View holds only the close X. The "+", the rows and Submit are
    //  its siblings, each under its own id, so locators scoped under the title find nothing.
    // ═══════════════════════════════════════════════════════════

    /** The popup's own controls. They render after its title, so this also means "loaded". */
    protected static final By MACHINE_SUBSCRIPTION_POPUP = Locators.idMatching("operatorMcPopup_.*");

    protected static final By MACHINE_SUBSCRIPTION_CLOSE_BTN = Locators.POPUP_TITLE_CLOSE;

    protected static final By MACHINE_ADD_BTN = Locators.id("operatorMcPopup_addBtn");

    protected static final By MACHINE_SUBSCRIPTION_SUBMIT = Locators.id("operatorMcPopup_submitBtn");

    /** One delete control per subscribed machine, keyed by its code: operatorMcPopup_removeBtn_MCA0082. */
    protected static final By MACHINE_DELETE_ICONS = Locators.idMatching("operatorMcPopup_removeBtn_.*");

    /** Subscribed rows are counted by their delete controls: one per row. */
    protected static final By MACHINE_ITEMS_IN_POPUP = MACHINE_DELETE_ICONS;

    // ═══════════════════════════════════════════════════════════
    //  SELECT MACHINES BOTTOM SHEET
    //  Build 1.0.21 renamed it from machineSubsList_* to operatorSubsSheet_*.
    // ═══════════════════════════════════════════════════════════

    // The title gains a counter once a row is ticked — see docs/OPERATOR_MODULE_FACTS.md 9.
    protected static final By MACHINE_SELECT_SHEET = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionStartsWith(\"Select Machines\")");

    /** Each machine's tick box: operatorSubsSheet_machineCheckbox_<machine id>. */
    protected static final By MACHINE_SELECT_ITEMS = Locators.idMatching("operatorSubsSheet_machineCheckbox_.*");

    // buttonInside, NOT tapTargetInside — the id'd View is not clickable, its Submit Button is.
    protected static final By MACHINE_SELECT_SHEET_SUBMIT = Locators.id("operatorSubsSheet_submitBtn");

    protected static final By UNCHECKED_MACHINE_ITEM = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\"operatorSubsSheet_machineCheckbox_.*\").checked(false)");

    protected static final By CHECKED_MACHINE_ITEM = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\"operatorSubsSheet_machineCheckbox_.*\").checked(true)");

    // ═══════════════════════════════════════════════════════════
    //  LIST SCREEN ACTIONS
    // ═══════════════════════════════════════════════════════════

    /** Opens Add New Operator via the list's bottom-bar Add button, which carries a
     *  resource-id — a header "+" sharing the content-desc "Add" cannot be matched. */
    public void clickAddButton() {
        int screenH = driver.manage().window().getSize().getHeight();
        Boolean tapped = elementUtils.waitUntil("Operators Add button", 20, d -> {
            try {
                List<WebElement> bar = d.findElements(Locators.BOTTOM_BAR_ADD);
                if (!bar.isEmpty()) {
                    tapElementRealistic(bar.get(0));
                    return Boolean.TRUE;
                }
                // Lists that offer a "+ Add" FAB instead of the bottom bar
                for (WebElement fab : d.findElements(AppiumBy.androidUIAutomator(
                        "new UiSelector().description(\"+ Add\")"))) {
                    try {
                        if (fab.getLocation().getY() > screenH * 0.5) {
                            tapElementRealistic(fab);
                            return Boolean.TRUE;
                        }
                    } catch (Exception stale) { /* re-find next poll */ }
                }
                return null;
            } catch (Exception lookAgain) {
                return null;
            }
        });
        if (tapped == null) {
            // Swallowing this once left the Add form unopened and the failure to surface several
            // steps later as "Add New Operator screen not displayed", which hides the real cause.
            throw new org.openqa.selenium.NoSuchElementException(
                    "The Operators list screen's Add button never appeared, so the Add form was"
                    + " never opened. On screen: " + visibleMessages());
        }
    }

    /** Opens the Add New Operator form and makes it SAFE to use: the app caches form state
     *  and it re-renders after open. See docs/OPERATOR_MODULE_FACTS.md 8. */
    public void openAddOperatorFormFresh() {
        clickAddButton();
        // 1.0.25, 26 Nov: right after a scenario went back to the list, the app took no tap on Add (as on Users).
        // Tap again only when the form has not opened - never two forms - and say so, so the report shows it.
        for (int retap = 1; retap <= 2 && !elementUtils.waitForPresence(ADD_OPERATOR_SCREEN, retap == 1 ? 5 : 7); retap++) {
            System.out.println("[OperatorsPage] Add New Operator did not open after tapping Add - tapping Add again (" + retap + ")");
            clickAddButton();
        }
        if (!elementUtils.waitForPresence(ADD_OPERATOR_SCREEN, 10)) return;       // let the screen assert report it

        // Older builds kept the last form's values and drew them late, so this used to read every field's text and
        // hint, then watch for 2.5 s more on every open: about 5 s before the first field was typed (phone, 26 Nov).
        // Build 1.0.25 opened the form empty in 46 of 46 opens. Now one page-source read decides; the per-field
        // clear runs only when a field really holds a value.
        if (formHoldsAValue()) clearStaleEditTextValues();
    }

    /** One page-source read: true when an EditText of the open form shows a value (not just its hint). */
    private boolean formHoldsAValue() {
        for (utilities.ScreenSnapshot.Node n : utilities.ScreenSnapshot.read(driver)) {
            if (!n.cls().endsWith("EditText")) continue;
            String value = n.text() == null ? "" : n.text().trim();
            if (!value.isEmpty() && !value.equals(n.hint() == null ? "" : n.hint().trim())) return true;
        }
        return false;
    }

    /** Clears every EditText on the freshly opened Add form that carries a stale value.
     *  True when at least one had to be cleared. */
    protected boolean clearStaleEditTextValues() {
        boolean clearedAny = false;
        elementUtils.disableImplicitWait();
        try {
            for (WebElement f : driver.findElements(By.className("android.widget.EditText"))) {
                try {
                    String value = f.getText();
                    String hint  = f.getAttribute("hint");
                    // Empty Flutter EditTexts sometimes echo their hint as text — not a stale value
                    if (value == null || value.isEmpty() || value.equals(hint)) continue;
                    System.out.println("[OperatorPage] STALE value '" + value + "' in field (hint='"
                            + hint + "') — clearing");
                    f.click();
                    f.clear();
                    clearedAny = true;
                } catch (Exception ignored) { /* stale element — skip */ }
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        if (clearedAny) keyboardUtils.hideKeyboardSafely();
        return clearedAny;
    }

    public boolean isAddButtonVisible()       { return flutterUtils.isFabVisible(); }

    public void clickSearchIcon()             { searchUtils.openSearch(); }
    public void tapSearchInput()              { searchUtils.tapSearchInput(); }
    public void clearSearchField()            { searchUtils.clearSearch(); }
    public void enterSearchText(String text)  { searchUtils.typeSearchText(text); }
    public void exitSearch()                  { searchUtils.ensureSearchClosed(); }

    // ═══════════════════════════════════════════════════════════
    //  LIST ROWS
    //  Row shape and the optional line: see docs/OPERATOR_MODULE_FACTS.md 4.
    // ═══════════════════════════════════════════════════════════

    protected static final By OPERATOR_ROWS = Locators.idMatching("mcOperatorWidget_operatorCard_.*");

    // ═══════════════════════════════════════════════════════════
    //  THE LIST SCREEN — COUNT, SORT AND FILTER
    //  The two popups are built from SHARED widget ids (filterWidget_*, popupTitle_close); only
    //  the field and chip LABELS are per module. Chip ids repeat across the groups, so a chip is
    //  only ever found by its label.
    // ═══════════════════════════════════════════════════════════

    protected static final By OPERATOR_LIST_HEADER =
            Locators.descriptionContaining("All Operators In The Unit");

    protected static final By OPERATOR_SORT_BTN   = Locators.BOTTOM_BAR_SORT;
    protected static final By OPERATOR_FILTER_BTN = Locators.BOTTOM_BAR_FILTER;

    protected static final By SORT_MARKER   = Locators.descriptionContaining("Ascending");
    protected static final By SORT_APPLY    = Locators.description("Apply");
    protected static final By SORT_ASC      = Locators.description("Asc");
    protected static final By SORT_DESC     = Locators.description("Desc");
    protected static final By FILTER_APPLY  = Locators.FILTER_APPLY;
    protected static final By FILTER_CHIPS  = Locators.idMatching("filterWidget_filterChip_.*");
    protected static final By LIST_POPUP_CLOSE = Locators.POPUP_TITLE_CLOSE;

    // Labels read off the live popups by diagnostics/ProbeOperatorSortFilter.
    // See docs/OPERATOR_MODULE_FACTS.md 7.
    public static final List<String> OPERATOR_SORT_FIELDS =
            java.util.List.of("Id", "Name", "Operator Code", "Status");

    public boolean isSortButtonVisible()   { return elementUtils.isPresent(OPERATOR_SORT_BTN); }
    public boolean isFilterButtonVisible() { return elementUtils.isPresent(OPERATOR_FILTER_BTN); }

    public void clickSortButton()   { tapRequired(OPERATOR_SORT_BTN, "the Sort button"); }
    public void clickFilterButton() { tapRequired(OPERATOR_FILTER_BTN, "the Filter button"); }

    public boolean isOperatorListHeaderVisible() {
        return elementUtils.waitForPresence(OPERATOR_LIST_HEADER, 10);
    }

    /** The number the list header carries, e.g. "Operators / 40 / All Operators In The Unit". */
    public int operatorListCount() {
        WebElement header = elementUtils.waitForFirst(OPERATOR_LIST_HEADER, 10);
        if (header == null) {
            throw new NoSuchElementException(
                    "The Operators list is not on screen. On screen: " + visibleMessages());
        }
        for (String line : String.valueOf(header.getAttribute("content-desc")).split("\n")) {
            if (line.trim().matches("[0-9]+")) return Integer.parseInt(line.trim());
        }
        throw new IllegalStateException("The Operators list header carries no count.");
    }

    /** The header count once the list behind it has loaded (see BasePage.settledHeaderCount). */
    public int settledCount() {
        return settledHeaderCount("Operators", this::operatorListCount, OPERATOR_ROWS, 10);
    }

    public int settledOperatorListCount(int expected) {
        int count = operatorListCount();
        if (count == expected) return count;
        // Only re-read while the badge is still catching up, and re-read WITHOUT waiting for the
        // header again: operatorListCount waits up to 10 s for it, so the old loop could spend
        // far longer than its own deadline re-waiting for a header that was already on screen.
        int[] latest = { count };
        elementUtils.waitUntil("Operators list count " + expected, 10, d -> {
            WebElement header = elementUtils.firstOrNull(OPERATOR_LIST_HEADER);
            if (header == null) return Boolean.TRUE;                     // header gone: stop re-reading
            for (String line : String.valueOf(header.getAttribute("content-desc")).split("\n")) {
                if (line.trim().matches("[0-9]+")) { latest[0] = Integer.parseInt(line.trim()); break; }
            }
            return latest[0] == expected ? Boolean.TRUE : null;
        });
        return latest[0];
    }

    public boolean isSortPopupDisplayed() {
        return elementUtils.waitForPresence(SORT_MARKER, 8)
            && elementUtils.waitForPresence(SORT_APPLY, 8);
    }

    public boolean isSortPopupClosed()  { return elementUtils.waitForAbsence(SORT_MARKER, 8); }
    public boolean isSortApplyVisible() { return elementUtils.isPresent(SORT_APPLY); }

    public boolean doesSortOfferField(String field) {
        return elementUtils.isPresent(Locators.description(field));
    }

    public int sortDirectionCount() {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(SORT_ASC).size();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /** Picks the Asc or Desc control that sits beside the named field, never the first on screen. */
    public void sortOperatorsBy(String field, boolean ascending) {
        if (!isSortPopupDisplayed()) clickSortButton();
        WebElement label = elementUtils.waitForFirst(Locators.description(field), 8);
        if (label == null) {
            throw new NoSuchElementException("The Sort popup offers no \"" + field
                    + "\". On screen: " + visibleMessages());
        }
        int top = label.getLocation().getY();
        int bottom = top + label.getSize().getHeight();
        for (WebElement option : driver.findElements(ascending ? SORT_ASC : SORT_DESC)) {
            int centre = option.getLocation().getY() + option.getSize().getHeight() / 2;
            if (centre >= top && centre <= bottom) {
                tapElementRealistic(option);
                return;
            }
        }
        throw new NoSuchElementException("No " + (ascending ? "Asc" : "Desc")
                + " control sits beside \"" + field + "\" in the Sort popup."
                + " On screen: " + visibleMessages());
    }

    public void applyOperatorSort() {
        tapRequired(SORT_APPLY, "the Sort popup's Apply button");
        if (!isSortPopupClosed()) {
            throw new IllegalStateException("The Sort popup stayed open after Apply.");
        }
        if (!elementUtils.waitForPresence(OPERATOR_LIST_HEADER, 10)) {
            throw new IllegalStateException("Apply did not return to the Operators list.");
        }
    }

    public boolean isFilterPopupDisplayed() { return elementUtils.waitForPresence(FILTER_APPLY, 8); }
    public boolean isFilterPopupClosed()    { return elementUtils.waitForAbsence(FILTER_APPLY, 8); }
    public boolean isFilterApplyVisible()   { return elementUtils.isPresent(FILTER_APPLY); }

    public boolean doesFilterOfferGroup(String group) {
        return elementUtils.isPresent(Locators.description(group));
    }

    private List<WebElement> operatorFilterChips() {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(FILTER_CHIPS);
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    public List<String> operatorFilterChipLabels() {
        List<String> labels = new java.util.ArrayList<>();
        for (WebElement chip : operatorFilterChips()) {
            labels.add(String.valueOf(chip.getAttribute("content-desc")));
        }
        return labels;
    }

    /** The chips under one group of the Filter popup ("Status", "Level"). Chip ids repeat across the groups, so a
     *  chip's group is the group box it is drawn in (1.0.25: "Level" [75,683][645,801] holds the four levels). */
    public List<String> operatorFilterChipLabelsOf(String group) {
        WebElement box = elementUtils.waitForFirst(Locators.description(group), 5);
        if (box == null) {
            throw new NoSuchElementException("The Operators Filter popup offers no \"" + group + "\" group."
                    + " On screen: " + visibleMessages());
        }
        org.openqa.selenium.Rectangle area = box.getRect();
        List<String> labels = new java.util.ArrayList<>();
        for (WebElement chip : operatorFilterChips()) {
            org.openqa.selenium.Rectangle r = chip.getRect();
            int middle = r.getY() + r.getHeight() / 2;
            if (middle >= area.getY() && middle <= area.getY() + area.getHeight()) {
                labels.add(String.valueOf(chip.getAttribute("content-desc")).trim());
            }
        }
        return labels;
    }

    /** Closes the open Level list with a tap outside it, picking nothing. */
    public void closeLevelListWithoutPicking() {
        tapScrimToDismissOverlay();
        if (!elementUtils.waitForAbsence(DROPDOWN_SCRIM, 10)) {
            throw new IllegalStateException("Add New Operator > Level: the list stayed open after a tap outside it."
                    + " On screen: " + visibleMessages());
        }
    }

    public boolean isEveryOperatorFilterChipUnselected() {
        for (WebElement chip : operatorFilterChips()) {
            if ("true".equals(chip.getAttribute("selected"))) return false;
        }
        return true;
    }

    /** Chip ids repeat across the groups, so a chip is found by its LABEL, never by its id. */
    public void selectOperatorFilterChip(String label) {
        if (!isFilterPopupDisplayed()) clickFilterButton();
        for (WebElement chip : operatorFilterChips()) {
            if (label.equals(String.valueOf(chip.getAttribute("content-desc")))) {
                tapElementRealistic(chip);
                return;
            }
        }
        throw new NoSuchElementException("The Filter popup offers no \"" + label
                + "\" chip. It offers: " + operatorFilterChipLabels());
    }

    public void applyOperatorFilter() {
        tapRequired(FILTER_APPLY, "the Filter popup's Apply button");
        if (!isFilterPopupClosed()) {
            throw new IllegalStateException("The Filter popup stayed open after Apply.");
        }
        if (!elementUtils.waitForPresence(OPERATOR_LIST_HEADER, 10)) {
            throw new IllegalStateException("Apply did not return to the Operators list.");
        }
    }

    public void closeListPopup() { tapRequired(LIST_POPUP_CLOSE, "the popup's close X"); }

    public WebElement getRecordByName(String name) {
        return searchUtils.getRecordByName(name);
    }

    public int renderedOperatorRowCount() {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(OPERATOR_ROWS).size();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    public boolean waitForOperatorRows() {
        return elementUtils.waitForPresence(OPERATOR_ROWS, 12, ElementUtils.POLL_FAST);
    }

    /** Line one of every rendered row — the record's code, e.g. "#OPA0027". */
    public List<String> renderedOperatorCodes() {
        return lineOfEachRow(0);
    }

    /** Line two of every rendered row — the Operator's name. */
    /** Each rendered card's Operator name with the Phone No it shows ("+919620788888"), top to bottom, in one pass. */
    public java.util.LinkedHashMap<String, String> phoneByOperatorOnScreen() {
        java.util.LinkedHashMap<String, String> rows = new java.util.LinkedHashMap<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement row : driver.findElements(OPERATOR_ROWS)) {
                String[] lines = String.valueOf(row.getAttribute("content-desc")).split("\n");
                if (lines.length < 2) continue;
                for (int i = 1; i < lines.length; i++) {
                    if ("Phone No".equals(lines[i].trim())) {
                        rows.put(lines[1].trim(), lines[i - 1].trim());
                        break;
                    }
                }
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return rows;
    }

    /** Each rendered card's name exactly as the card shows it, spaces kept - for the sort-order check (NameOrder). */
    public List<String> renderedOperatorNamesAsShown() {
        List<String> names = new java.util.ArrayList<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement row : driver.findElements(OPERATOR_ROWS)) {
                String[] lines = String.valueOf(row.getAttribute("content-desc")).split("\n");
                if (lines.length > 1 && !lines[1].isBlank()) names.add(lines[1]);
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return names;
    }

    public List<String> renderedOperatorNames() {
        return lineOfEachRow(1);
    }

    private List<String> lineOfEachRow(int index) {
        List<String> out = new java.util.ArrayList<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement row : driver.findElements(OPERATOR_ROWS)) {
                String[] lines = String.valueOf(row.getAttribute("content-desc")).split("\n");
                out.add(lines.length > index ? lines[index].trim() : "");
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return out;
    }

    /** The value each row carries against a label, taken from the line BEFORE the label. */
    public List<String> valuesLabelled(String label) {
        List<String> values = new java.util.ArrayList<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement row : driver.findElements(OPERATOR_ROWS)) {
                String[] lines = String.valueOf(row.getAttribute("content-desc")).split("\n");
                String found = null;
                for (int i = 1; i < lines.length; i++) {
                    if (label.equals(lines[i].trim())) {
                        found = lines[i - 1].trim();
                        break;
                    }
                }
                values.add(found == null ? "" : found);
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return values;
    }

    /** The status token on every rendered row — the bare word Active or Inactive, with no
     *  "Status" label in front of it. See docs/OPERATOR_MODULE_FACTS.md 4. */
    public List<String> statusOnEachRow() {
        List<String> statuses = new java.util.ArrayList<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement row : driver.findElements(OPERATOR_ROWS)) {
                String found = "";
                for (String line : String.valueOf(row.getAttribute("content-desc")).split("\n")) {
                    String token = line.trim();
                    if (token.equalsIgnoreCase("Active") || token.equalsIgnoreCase("Inactive")) {
                        found = token;
                        break;
                    }
                }
                statuses.add(found);
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return statuses;
    }

    public void clickRecordByName(String name) {
        WebElement item = getRecordByName(name);
        if (item == null) {
            throw new NoSuchElementException("No record named \"" + name
                    + "\" is on the list, so it was never opened. On screen: " + visibleMessages());
        }
        // Flutter drops the instantaneous .click() under load — a realistic press/hold/release
        // fires reliably where an instant tap is swallowed.
        tapElementRealistic(item);
    }

    public void swipeRecordRightToLeft(WebElement operatorRecord) {
        swipeRightToLeft(operatorRecord);
    }

    public void longPressRecord(String name) {
        WebElement item = getRecordByName(name);
        if (item == null) {
            throw new NoSuchElementException("No record named \"" + name
                    + "\" is on the list, so its action menu was never opened."
                    + " On screen: " + visibleMessages());
        }
        longPress(item);
    }

    public void clickEditButton() {
        tapRequired(EDIT_BTN, "the row's Edit button");
    }

    public boolean isEditButtonVisible() {
        return elementUtils.isPresentByAccessibility("Edit");
    }

    // ═══════════════════════════════════════════════════════════
    //  BACK NAVIGATION (full screens — the app's own AppBar arrow,
    //  NEVER the Android system back button)
    // ═══════════════════════════════════════════════════════════

    public void pressBackArrow() {
        keyboardUtils.hideKeyboardIfVisible();
        // If the date picker is open, close it via ITS OWN Cancel button first
        if (isDatePickerVisible()) {
            WebElement cancel = elementUtils.firstOrNull(DATE_PICKER_CANCEL);
            if (cancel != null) tapElementRealistic(cancel);
            else tapScrimToDismissOverlay();
            elementUtils.waitForAbsence(DATE_PICKER_OK, 4);
        }
        // A validation banner is painted OVER the AppBar and swallows the arrow tap.
        int w = driver.manage().window().getSize().getWidth();
        // BELOW the status bar. At 7.5% of the height this ran at y=120 on a 1600px screen, inside
        // the 145px status bar, so the drag pulled the NOTIFICATION SHADE down over the app.
        int bandY = bannerBandY();
        try { dragFromTo((int) (w * 0.92), bandY, (int) (w * 0.45), bandY); } catch (Exception ignored) { /* no banner */ }
        // Tap the arrow and VERIFY it registered: outcome = exit Confirmation Alert appeared OR
        // we left the form screen. Re-tap once if the tap was dropped.
        for (int attempt = 0; attempt < 2; attempt++) {
            clickAppBarBackArrow();
            if (backArrowOutcomeReached(4)) return;
        }
    }

    /** True once the back tap took effect: exit Confirmation Alert shown OR no Add/Edit/View form on screen. */
    protected boolean backArrowOutcomeReached(int timeoutSecs) {
        return elementUtils.waitUntil("back arrow outcome", timeoutSecs, d -> {
            if (!d.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().description(\"Yes, Exit\")")).isEmpty()) return Boolean.TRUE;
            boolean onForm = !d.findElements(ADD_OPERATOR_SCREEN).isEmpty()
                          || !d.findElements(EDIT_OPERATOR_SCREEN).isEmpty()
                          || !d.findElements(VIEW_OPERATOR_SCREEN).isEmpty();
            return onForm ? null : Boolean.TRUE;
        }) != null;
    }

    public void pressBackAndConfirmIfAsked() {
        clickAppBarBackArrow();
        popupUtils.confirmExitIfAlertShows(3);
    }

    // ═══════════════════════════════════════════════════════════
    //  ADD / EDIT SCREEN — FIELD INPUT
    // ═══════════════════════════════════════════════════════════

    public void enterOperatorName(String name) {
        typeInto(OPERATOR_NAME_INPUT, "Operator Name", name);
    }

    public void clearOperatorNameField() {
        clearFieldOrFail(OPERATOR_NAME_INPUT, "Operator Name");
    }

    public void enterEmail(String email) {
        typeInto(EMAIL_INPUT, "Email ID", email);
    }

    public void clearEmailField() {
        clearFieldOrFail(EMAIL_INPUT, "Email ID");
    }

    public void enterPhone(String phone) {
        typeInto(PHONE_INPUT, "Phone No", phone);
    }

    public void clearPhoneField() {
        clearFieldOrFail(PHONE_INPUT, "Phone No");
    }

    /** Just focuses the Emergency No field (shows numeric keyboard) without entering any value. */
    public void tapEmergencyNoField() {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Emergency No");
        WebElement f = elementUtils.waitForFirst(EMERGENCY_NO_INPUT, 10);
        if (f != null) { try { f.click(); } catch (Exception ignored) { /* best-effort */ } }
    }

    public void enterEmergencyNo(String emergency) {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Emergency No");
        typeInto(EMERGENCY_NO_INPUT, "Emergency No", emergency);
    }

    public void clearEmergencyNoField() {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Emergency No");
        clearFieldOrFail(EMERGENCY_NO_INPUT, "Emergency No");
    }

    public void enterOperatorCode(String code) {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Operator Code");
        typeInto(OPERATOR_CODE_INPUT, "Operator Code", code);
    }

    public void selectBloodGroup(String group) {
        keyboardUtils.hideKeyboardSafely();
        // The dropdown may already be open, and its overlay then covers the trigger.
        if (!elementUtils.isPresent(BLOOD_GROUP_OPTIONS)) {
            tapRequired(BLOOD_GROUP_BTN, "the Blood Group dropdown");
        }
        selectDropdownOption(group);
        String shown = getSelectedBloodGroup();
        if (!group.equals(shown)) {
            throw new IllegalStateException("Blood Group reads \"" + shown + "\" after \"" + group
                    + "\" was tapped, so the selection never took. On screen: " + visibleMessages());
        }
    }

    /** The Blood Group trigger carries its own selection — the chosen value publishes no node. */
    public String getSelectedBloodGroup() {
        return selectionFrom(triggerOnScreen(BLOOD_GROUP_BTN, "Blood Group"));
    }

    // ═══════════════════════════════════════════════════════════
    //  LEVEL (1.0.25)
    //  A mandatory "Level *" between Blood Group and DOB: a Button carrying its selection
    //  ("Level *" newline "Senior") that opens a single-choice list closing on a pick. The levels
    //  are the customer's own (Configurations > Roles & Levels; on stage Senior, Junior, Helper,
    //  lineman), so they are read off the list, never named in a feature.
    // ═══════════════════════════════════════════════════════════

    protected static final By LEVEL_BTN = utilities.Locators.classWithDescriptionStartingWith("android.widget.Button", "Level");

    // A list card shows its operator's level as a badge, a node of its own inside the card. Every
    // card's badge has the same id (mcOperatorWidget_levelBadge_null), so it is matched by position.
    // idStartingWith wants a numeric record id after the prefix; this one ends in "_null".
    private static final By LIST_LEVEL_BADGES = utilities.Locators.idMatching(".*mcOperatorWidget_levelBadge_.*");

    /** True when the Level field is on the form; it sits under Blood Group, so a short look down. */
    public boolean isLevelFieldVisible() {
        return elementUtils.isPresent(LEVEL_BTN) || scrollUntilRendered(LEVEL_BTN, 3);
    }

    public void openLevelList() {
        keyboardUtils.hideKeyboardSafely();
        if (!elementUtils.isPresent(LEVEL_BTN)) scrollEitherWayUntilRendered(LEVEL_BTN, 6);
        // A drag can put the keyboard back up, and the form under it then leaves the tree.
        keyboardUtils.dismissKeyboardWithoutBack();
        tapRequired(LEVEL_BTN, "the Level dropdown");
    }

    /** Every level the open Level list offers, top to bottom (dragged to its end if it scrolls). */
    public List<String> levelOptionLabels() {
        return popupListOptions();
    }

    /** Picks {@code level} in the Level list that is ALREADY open and proves the field took it. */
    public void pickLevelInOpenList(String level) {
        tapPopupListOption(level, "Level");
        confirmLevelTaken(level);
    }

    private void confirmLevelTaken(String level) {
        if (!elementUtils.waitForAbsence(DROPDOWN_SCRIM, 10)) {
            throw new IllegalStateException("Add/Edit Operator > Level: the list is still open after \""
                    + level + "\" was tapped. On screen: " + visibleMessages());
        }
        String shown = getSelectedLevel();
        if (!level.equals(shown)) {
            throw new IllegalStateException("Add/Edit Operator > Level: expected the field to read \"" + level
                    + "\" after it was picked, the field reads \"" + shown + "\". On screen: " + visibleMessages());
        }
    }

    public void selectLevel(String level) {
        openLevelList();
        pickLevelInOpenList(level);
    }

    /** Picks one of the levels the list draws when it opens, at random, other than {@code except}
     *  (may be null, so an update always changes the level), and returns it. */
    public String selectAnyLevelExcept(String except) {
        openLevelList();
        String level = pickAnyPopupListOption("Add/Edit Operator > Level", except);
        confirmLevelTaken(level);
        return level;
    }

    /** The level the field carries; "" when none is picked. */
    public String getSelectedLevel() {
        return selectionFrom(triggerOnScreen(LEVEL_BTN, "Level"));
    }

    /** The whole of the Level field's description: a missing level reads "Level *, This field is
     *  required" - the message is part of the field itself. */
    public String levelFieldText() {
        return String.valueOf(triggerOnScreen(LEVEL_BTN, "Level").getAttribute("content-desc"));
    }

    /** The level badge on the list card of {@code name}; "" when the card shows none. */
    public String levelOnListCard(String name) {
        WebElement card = getRecordByName(name);
        if (card == null) {
            throw new NoSuchElementException("Operators list: no card for \"" + name + "\". On screen: "
                    + visibleMessages());
        }
        org.openqa.selenium.Rectangle box = card.getRect();
        for (WebElement badge : driver.findElements(LIST_LEVEL_BADGES)) {
            org.openqa.selenium.Rectangle r = badge.getRect();
            int x = r.getX() + r.getWidth() / 2;
            int y = r.getY() + r.getHeight() / 2;
            if (x >= box.getX() && x <= box.getX() + box.getWidth()
                    && y >= box.getY() && y <= box.getY() + box.getHeight()) {
                return String.valueOf(badge.getAttribute("content-desc")).trim();
            }
        }
        return "";
    }

    // android.view.MenuItem, NOT android.widget.MenuItem — the widget spelling matches none.
    protected static final By BLOOD_GROUP_OPTIONS =
            io.appium.java_client.AppiumBy.androidUIAutomator("new UiSelector().className(\"android.view.MenuItem\").descriptionMatches(\".+\")");

    /** The options the open Blood Group dropdown is offering. Reads until two consecutive reads
     *  agree: a sheet still painting would otherwise be read as offering none. */
    public List<String> bloodGroupOptionLabels() {
        List<String> previous = descriptionsOfOptions();
        // Nothing there: the sheet is not open. Re-reading cannot change that, and each re-read
        // costs ANOTHER 8 s wait inside descriptionsOfOptions. Answer now.
        if (previous.isEmpty()) return previous;
        // Something is there, so only the COUNT can still be settling. Confirm with zero-wait
        // reads and a short cap, never by waiting for presence again.
        java.util.concurrent.atomic.AtomicReference<List<String>> prior =
                new java.util.concurrent.atomic.AtomicReference<>(previous);
        List<String> settled = elementUtils.waitForValue("Blood Group options settled", 2,
                this::optionsOnScreenNow, current -> current.equals(prior.getAndSet(current)));
        return settled != null ? settled : prior.get();
    }

    /** The options in the tree right now — no waiting, for use once presence is established. */
    private List<String> optionsOnScreenNow() {
        List<String> labels = new java.util.ArrayList<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement e : driver.findElements(BLOOD_GROUP_OPTIONS)) {
                String d = String.valueOf(e.getAttribute("content-desc"));
                if (!"null".equals(d) && !d.isEmpty()) labels.add(d.trim());
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return labels;
    }

    private List<String> descriptionsOfOptions() {
        List<String> labels = new java.util.ArrayList<>();
        if (!elementUtils.waitForPresence(BLOOD_GROUP_OPTIONS, 8)) return labels;
        elementUtils.disableImplicitWait();
        try {
            for (WebElement e : driver.findElements(BLOOD_GROUP_OPTIONS)) {
                String d = String.valueOf(e.getAttribute("content-desc"));
                if (!"null".equals(d) && !d.isEmpty()) labels.add(d.trim());
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return labels;
    }

    public void enterDOB(String month, String year, String day) {
        openDateFieldAndSelect(DOB_FIELD, "Date of Birth", month, year, day);
    }

    public void enterDOJ(String month, String year, String day) {
        openDateFieldAndSelect(DOJ_FIELD, "Date of Joining", month, year, day);
    }

    /** Opens a date field's picker, selects the date and PROVES it landed — OK on an
     *  unverified selection commits the picker's DEFAULT date.
     *  See docs/OPERATOR_MODULE_FACTS.md 1. */
    protected void openDateFieldAndSelect(By dateField, String label,
                                          String month, String year, String day) {
        keyboardUtils.hideKeyboardSafely();
        WebElement f = elementUtils.waitForFirst(dateField, 10);
        if (f == null) {
            throw new NoSuchElementException("No " + label + " field on the form, so no date was"
                    + " ever set. On screen: " + visibleMessages());
        }
        boolean pickerOpen = false;
        for (int attempt = 0; attempt < 3 && !pickerOpen; attempt++) {
            if (!elementUtils.isPresent(ADD_OPERATOR_SCREEN)
                    && !elementUtils.isPresent(EDIT_OPERATOR_SCREEN)) {
                throw new IllegalStateException(
                        "The form closed while setting " + label + ", so the picker was never"
                        + " opened. On screen: " + visibleMessages());
            }
            try { tapElementRealistic(f); } catch (Exception ignored) { }
            pickerOpen = elementUtils.waitForPresence(YEAR_DROPDOWN_BTN, 4)
                      || elementUtils.isPresent(DATE_PICKER_OK);
            if (!pickerOpen) {
                f = elementUtils.firstOrNull(dateField);
                if (f == null) {
                    throw new NoSuchElementException("The " + label + " field left the form while"
                            + " its picker was being opened. On screen: " + visibleMessages());
                }
            }
        }
        if (!pickerOpen) {
            throw new IllegalStateException("The " + label + " picker did not open after three taps"
                    + " on the field. On screen: " + visibleMessages());
        }
        if (!selectDateInPicker(month, year, day)) {
            WebElement cancel = elementUtils.firstOrNull(DATE_PICKER_CANCEL);
            if (cancel != null) { try { tapElementRealistic(cancel); } catch (Exception ignored) { } }
            elementUtils.waitForAbsence(DATE_PICKER_OK, 4);
            throw new IllegalStateException("The " + label + " picker never reached "
                    + month + " " + year + " / " + day + ", so it was cancelled rather than"
                    + " committing its default date. On screen: " + visibleMessages());
        }
        tapRequired(DATE_PICKER_OK, "the " + label + " picker's OK button");
        elementUtils.waitForAbsence(DATE_PICKER_OK, 4);
    }

    public void clickDOBField() {
        keyboardUtils.hideKeyboardSafely();
        tapRequired(DOB_FIELD, "the Dob field");
    }

    public void clickDOJField() {
        keyboardUtils.hideKeyboardSafely();
        tapRequired(DOJ_FIELD, "the Doj field");
    }

    public void clickDatePickerOk() {
        tapRequired(DATE_PICKER_OK, "the date picker's OK button");
    }

    public void clickDatePickerCancel() {
        tapRequired(DATE_PICKER_CANCEL, "the date picker's Cancel button");
    }

    public void enterAddress1(String addr) {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Address Line I");
        typeInto(ADDRESS1_INPUT, "Address Line I", addr);
    }

    public void clearAddress1Field() {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Address Line I");
        clearFieldOrFail(ADDRESS1_INPUT, "Address Line I");
    }

    public void enterAddress2(String addr) {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Address Line II");
        typeInto(ADDRESS2_INPUT, "Address Line II", addr);
    }

    public void clearAddress2Field() {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Address Line II");
        clearFieldOrFail(ADDRESS2_INPUT, "Address Line II");
    }

    /** Scrolls the form until the Pin Code field is visible. */
    public void scrollToPinCodeField() {
        keyboardUtils.hideKeyboardIfVisible();
        // Primary: UIAutomator scroll into view
        scrollToHint("Pin Code");
        // Fallback: if Pin Code field is still not visible, swipe down manually and retry
        elementUtils.disableImplicitWait();
        try {
            if (driver.findElements(PIN_CODE_INPUT).isEmpty()) {
                new SwipeHelper(driver).scrollDown();
                scrollToHint("Pin Code");
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /** Just focuses the Pin Code field (shows numeric keyboard) without entering any value. */
    public void tapPinCodeField() {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Pin Code");
        WebElement f = elementUtils.waitForFirst(PIN_CODE_INPUT, 10);
        if (f != null) { try { f.click(); } catch (Exception ignored) { /* best-effort */ } }
    }

    public void enterPinCode(String pin) {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Pin Code");
        typeInto(PIN_CODE_INPUT, "Pin Code", pin);
    }

    public void clearPinCodeField() {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Pin Code");
        clearFieldOrFail(PIN_CODE_INPUT, "Pin Code");
    }

    public void enterCity(String city) {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("City");
        typeInto(CITY_INPUT, "City", city);
    }

    public void enterState(String state) {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("State");
        typeInto(STATE_INPUT, "State", state);
    }

    public void enterCountry(String country) {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Country");
        typeInto(COUNTRY_INPUT, "Country", country);
    }

    // ═══════════════════════════════════════════════════════════
    //  FORM ACTIONS
    // ═══════════════════════════════════════════════════════════

    public void clickSubmitButton() {
        keyboardUtils.hideKeyboardSafely();
        closeSelectionBubbleIfShown();
        // Flutter drops an instantaneous tap, and a dropped Submit runs NO validation pass,
        // so retry only a tap that produced nothing.
        boolean errorsBeforeTap = anyValidationErrorVisibleInstant();
            // The app's answer can be a banner that clears within seconds, so diff the screen
            // across the tap. See docs/OPERATOR_MODULE_FACTS.md 3.
        java.util.Set<String> beforeSubmit = messagesOnScreen();
        for (int attempt = 0; attempt < 3; attempt++) {
            WebElement btn = elementUtils.waitForFirstByAccessibility("Submit", attempt == 0 ? 10 : 3);
            if (btn == null) {                             // Submit already gone → form submitted
                reportSubmitAnswer("[Operators]", beforeSubmit, 0);
                return;
            }
            try { tapCenter(btn); } catch (Exception ignored) { /* re-find next iteration */ }
            // A SHORT look where we stand: that catches the form closing, and an error raised
            // against a field that happens to be on screen.
            if (formActionProducedOutcome("Submit", 2, errorsBeforeTap)) {
                reportSubmitAnswer("[Operators]", beforeSubmit, 0);
                return;
            }
            // The refusal is attached to a field ABOVE the button, so go to it.
            // See docs/OPERATOR_MODULE_FACTS.md 3.
            if (sweepUpFor(ERR_ANY_VALIDATION, ERR_ANY_VALIDATION_TEXT)) {
                reportSubmitAnswer("[Operators]", beforeSubmit, 0);
                return;
            }
            if (!elementUtils.isPresent(ADD_OPERATOR_SCREEN)) {          // the form closed after all
                reportSubmitAnswer("[Operators]", beforeSubmit, 0);
                return;
            }
        }
        // The three attempts produced nothing, so what the app did is genuinely unknown —
        // this is the one place the full watch earns its time.
        reportSubmitAnswer("[Operators]", beforeSubmit, 6000);
    }

    public void clickSaveButton() {
        keyboardUtils.hideKeyboardSafely();
        closeSelectionBubbleIfShown();
        boolean errorsBeforeTap = anyValidationErrorVisibleInstant();
        // A refusal here - a duplicate phone, say - comes from the SERVER and is painted for a
        // few seconds. Snapshot the screen now so the check that follows can consult what the
        // app actually answered instead of arriving after the banner has cleared.
        java.util.Set<String> beforeSave = messagesOnScreen();
        for (int attempt = 0; attempt < 3; attempt++) {
            WebElement btn = elementUtils.waitForFirstByAccessibility("Save", attempt == 0 ? 10 : 3);
            if (btn == null) {
                // An open keyboard hides Save just as well as a closed form does.
                if (!elementUtils.isPresent(EDIT_OPERATOR_SCREEN)) return;
                keyboardUtils.dismissKeyboardWithoutBack();
                btn = elementUtils.waitForFirstByAccessibility("Save", 5);
                if (btn == null) {
                    if (!elementUtils.isPresent(EDIT_OPERATOR_SCREEN)) return;
                    throw new NoSuchElementException(
                            "The Edit Operator form is still open but its Save button is not on"
                            + " screen, so the form was never saved. On screen: " + visibleMessages());
                }
            }
            try { tapCenter(btn); } catch (Exception ignored) { /* re-find next iteration */ }
            if (formActionProducedOutcome("Save", 2, errorsBeforeTap)) {
                reportSubmitAnswer("[Operators]", beforeSave, 0);
                return;
            }
            // Same as Submit: the refusal is attached to a field above the button, so go to it.
            if (sweepUpFor(ERR_ANY_VALIDATION, ERR_ANY_VALIDATION_TEXT)) {
                reportSubmitAnswer("[Operators]", beforeSave, 0);
                return;
            }
            if (!elementUtils.isPresent(EDIT_OPERATOR_SCREEN)) {         // the form closed after all
                reportSubmitAnswer("[Operators]", beforeSave, 0);
                return;
            }
        }
        reportSubmitAnswer("[Operators]", beforeSave, 6000);
    }

    /** Instant (implicit-wait-0) check: is any validation error currently rendered? */
    protected boolean anyValidationErrorVisibleInstant() {
        elementUtils.disableImplicitWait();
        try {
            return !driver.findElements(ERR_ANY_VALIDATION).isEmpty()
                || !driver.findElements(ERR_ANY_VALIDATION_TEXT).isEmpty();
        } catch (Exception e) {
            return false;
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /** True once a Submit/Save tap visibly took effect: the button left the screen, or a
     *  validation error appeared that was not there before the tap. */
    protected boolean formActionProducedOutcome(String buttonLabel, int timeoutSecs, boolean errorsBeforeTap) {
        return elementUtils.waitUntil(buttonLabel + " outcome", timeoutSecs, d -> {
            if (d.findElements(AppiumBy.accessibilityId(buttonLabel)).isEmpty()) return Boolean.TRUE;
            if (!errorsBeforeTap) {
                if (!d.findElements(ERR_ANY_VALIDATION).isEmpty())      return Boolean.TRUE;
                if (!d.findElements(ERR_ANY_VALIDATION_TEXT).isEmpty()) return Boolean.TRUE;
            }
            return null;
        }) != null;
    }

    // ═══════════════════════════════════════════════════════════
    //  SCREEN STATE CHECKS
    // ═══════════════════════════════════════════════════════════

    public boolean isAddNewOperatorScreenDisplayed() {
        return elementUtils.waitForPresence(ADD_OPERATOR_SCREEN, 10);
    }

    public boolean isEditOperatorScreenDisplayed() {
        return elementUtils.waitForPresence(EDIT_OPERATOR_SCREEN, 10);
    }

    public boolean isViewOperatorScreenDisplayed() {
        return elementUtils.waitForPresence(VIEW_OPERATOR_SCREEN, 10);
    }

    public boolean isOperatorIdVisible() {
        return elementUtils.waitForPresence(OPERATOR_ID_FIELD, 5);
    }

    public boolean isStatusFieldVisible() {
        return elementUtils.isPresent(STATUS_FIELD);
    }

    public boolean isOperatorNameFieldVisible() {
        return elementUtils.isPresent(OPERATOR_NAME_INPUT);
    }

    public boolean isEmailFieldVisible() {
        return elementUtils.isPresent(EMAIL_INPUT);
    }

    public boolean isPhoneFieldVisible() {
        return elementUtils.isPresent(PHONE_INPUT);
    }

    public boolean isBloodGroupFieldVisible() {
        return elementUtils.isPresent(BLOOD_GROUP_BTN)
                || elementUtils.isPresent(BLOOD_GROUP_AS_BUTTON)
                || elementUtils.isPresent(BLOOD_GROUP_AS_VIEW);
    }

    public boolean isDOBFieldVisible() {
        return elementUtils.isPresent(DOB_FIELD);
    }

    public boolean isDOJFieldVisible() {
        return elementUtils.isPresent(DOJ_FIELD);
    }

    public boolean isDatePickerVisible() {
        return elementUtils.isPresent(YEAR_DROPDOWN_BTN) || elementUtils.isPresent(DATE_PICKER_OK);
    }

    public boolean isConfirmationAlertDisplayed() {
        return elementUtils.isPresentByUIAutomator(
                "new UiSelector().descriptionContains(\"Confirmation Alert\")");
    }

    // ═══════════════════════════════════════════════════════════
    //  VALIDATION ERROR CHECKS
    // ═══════════════════════════════════════════════════════════

    public boolean isRequiredErrorDisplayed() {
        scrollToTop();
        return elementUtils.waitForPresence(ERR_FIELD_REQUIRED, 5);
    }

    public boolean isInvalidEmailErrorDisplayed() {
        scrollToTop();
        return elementUtils.waitForPresence(ERR_INVALID_EMAIL, 5);
    }

    public boolean isDuplicatePhoneErrorDisplayed() {
        scrollToTop();
        return elementUtils.waitForPresence(ERR_DUPLICATE_PHONE, 5);
    }

    public boolean isPhoneValidationErrorDisplayed() {
        scrollToTop();
        return elementUtils.waitForPresence(ERR_INVALID_PHONE, 5);
    }

    public boolean isEmergencyNumberValidationErrorDisplayed() {
        scrollToTop();
        return elementUtils.waitForPresence(ERR_INVALID_EMERGENCY, 5);
    }

    public boolean isAnyValidationErrorDisplayed() {
        if (elementUtils.waitForPresence(ERR_ANY_VALIDATION, 2)
                || elementUtils.waitForPresence(ERR_ANY_VALIDATION_TEXT, 2)) return true;
        scrollToTop();
        return elementUtils.waitForPresence(ERR_ANY_VALIDATION, 3)
                || elementUtils.waitForPresence(ERR_ANY_VALIDATION_TEXT, 2);
    }

    public boolean isPinCodeValidationErrorDisplayed() {
        scrollToHint("Pin Code");
        return elementUtils.waitForPresence(ERR_PIN_CODE, 5);
    }

    // ═══════════════════════════════════════════════════════════
    //  ACTION MENUS BOTTOM SHEET
    // ═══════════════════════════════════════════════════════════

    public boolean isActionMenusBottomSheetDisplayed() {
        return elementUtils.waitForPresence(ACTION_MENUS_SHEET, 10);
    }

    public boolean isMachineSubscriptionOptionVisible() {
        return elementUtils.isPresent(MACHINE_SUBSCRIPTION_OPTION);
    }

    public void clickMachineSubscriptionOption() {
        tapRequired(MACHINE_SUBSCRIPTION_OPTION, "the Machine Subscription option");
    }

    // ═══════════════════════════════════════════════════════════
    //  MACHINE SUBSCRIPTION POPUP
    //  App defect (memory: dialog bounds are wrong): every node in this dialog reports its bounds from
    //  before the dialog last resized. Measured 2026-10-28 with one machine listed: the body is painted
    //  ~154 px BELOW its reported box and Submit ~154 px ABOVE it. A tap computed from a box misses
    //  (click, realistic tap, clickGesture and adb input tap all sent no API call), so taps aim at the
    //  painted position and are proved by their effect.
    // ═══════════════════════════════════════════════════════════

    public boolean isMachineSubscriptionPopupDisplayed() {
        return elementUtils.waitForPresence(MACHINE_SUBSCRIPTION_POPUP, 10);
    }

    private static final By EXIT_ALERT = Locators.EXIT_CONFIRM;

    /**
     * Taps the popup's X where it is painted and proves the tap landed: the popup closes (nothing changed)
     * or the exit Confirmation Alert opens (unsaved changes). The alert is NOT confirmed here: the features
     * assert it and tap "Yes, Exit" themselves (this used to confirm it, so they never saw it).
     */
    public void clickMachineSubscriptionCloseButton() {
        WebElement close = required(MACHINE_SUBSCRIPTION_CLOSE_BTN, "The Machine Subscription popup's close X");
        for (int attempt = 0; attempt < 3; attempt++) {
            org.openqa.selenium.Point at = paintedCentre(close);
            System.out.println("[Operator] tapping the Machine Subscription X where it is painted: " + at);
            tapAt(at.getX(), at.getY());
            if (within(10, () -> countOf(MACHINE_SUBSCRIPTION_POPUP) == 0 || countOf(EXIT_ALERT) > 0)) return;
            close = elementUtils.firstOrNull(MACHINE_SUBSCRIPTION_CLOSE_BTN);
            if (close == null) break;
        }
        throw new IllegalStateException("The Machine Subscription popup neither closed nor raised its exit"
                + " Confirmation Alert after its X was tapped. On screen: " + visibleMessages());
    }

    public boolean waitForMachineSubscriptionPopupClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(MACHINE_SUBSCRIPTION_POPUP, timeoutSecs);
    }

    /** Submit's painted centre minus its reported one; the body is off by as much the other way. 0 if unknown. */
    protected int dialogPaintOffsetY() {
        org.openqa.selenium.Point painted = findPaintedActionBar();
        WebElement submit = elementUtils.firstOrNull(MACHINE_SUBSCRIPTION_SUBMIT);
        if (painted == null || submit == null) return 0;
        try {
            return painted.getY() - (submit.getLocation().getY() + submit.getSize().getHeight() / 2);
        } catch (Exception gone) {
            return 0;
        }
    }

    /** Where the app painted a body element of the dialog (not Submit: it sits on the other side of the gap). */
    protected org.openqa.selenium.Point paintedCentre(WebElement bodyElement) {
        org.openqa.selenium.Rectangle box = bodyElement.getRect();
        return new org.openqa.selenium.Point(box.getX() + box.getWidth() / 2,
                box.getY() + box.getHeight() / 2 - dialogPaintOffsetY());
    }

    protected void tapPaintCorrected(WebElement bodyElement) {
        org.openqa.selenium.Point at = paintedCentre(bodyElement);
        tapAt(at.getX(), at.getY());
    }

    private WebElement required(By locator, String what) {
        WebElement element = elementUtils.waitForFirst(locator, 10);
        if (element == null) {
            throw new NoSuchElementException(what + " is not on screen. On screen: " + visibleMessages());
        }
        return element;
    }

    private boolean within(int seconds, java.util.function.BooleanSupplier condition) {
        return elementUtils.waitUntilTrue("Operator machine subscription state", seconds, () -> {
            try { return condition.getAsBoolean(); } catch (Exception lookAgain) { return false; }
        });
    }

    private int countOf(By locator) {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(locator).size();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    public void clickMachineAddButton() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            tapPaintCorrected(required(MACHINE_ADD_BTN, "The Machine Subscription popup's \"+\""));
            if (elementUtils.waitForPresence(MACHINE_SELECT_SHEET, 6)) return;
        }
        throw new IllegalStateException("The Select Machines sheet did not open after three taps on \"+\"."
                + " On screen: " + visibleMessages());
    }

    /**
     * The rapid "+" burst of the "opens only one sheet" scenario. The first tap is required; the later
     * ones go to the same spot only while the "+" is still in the tree, since the sheet that opens
     * covers the popup and takes the "+" out of it.
     */
    public void clickMachineAddButtonRapidly() {
        org.openqa.selenium.Point at = paintedCentre(required(MACHINE_ADD_BTN, "The Machine Subscription popup's \"+\""));
        tapAt(at.getX(), at.getY());
        for (int i = 0; i < 2; i++) {
            if (elementUtils.firstOrNull(MACHINE_ADD_BTN) == null) return;   // the sheet is up, as it should be
            tapAt(at.getX(), at.getY());
        }
    }

    public boolean isMachineSelectBottomSheetDisplayed() {
        return elementUtils.waitForPresence(MACHINE_SELECT_SHEET, 10);
    }

    /** Ticks one more machine and proves it took: the sheet's ticked count must rise. */
    public void selectOneMachine() {
        int before = countOf(CHECKED_MACHINE_ITEM);
        tapRequired(UNCHECKED_MACHINE_ITEM, "An unticked machine in the Select Machines sheet");
        if (!within(4, () -> countOf(CHECKED_MACHINE_ITEM) > before)) {
            throw new IllegalStateException("The machine tapped in the Select Machines sheet did not become ticked"
                    + " (" + before + " ticked before and after). On screen: " + visibleMessages());
        }
    }

    /** Ticks this many machines, one at a time: each tick repaints the sheet ("N selected"). */
    public void selectMultipleMachines(int count) {
        for (int i = 0; i < count; i++) {
            selectOneMachine();
        }
    }

    /** Submits the "Select Machines" sheet by its own id — the sheet renames itself once a
     *  row is ticked. See docs/OPERATOR_MODULE_FACTS.md 9. */
    public void clickMachineSelectSheetSubmit() {
        for (int attempt = 0; attempt < 3; attempt++) {
            WebElement btn = elementUtils.waitForFirst(
                    MACHINE_SELECT_SHEET_SUBMIT, attempt == 0 ? 10 : 2);
            if (btn == null) {
            // Only the sheet's absence tells a missing Submit from an already-closed sheet.
                if (elementUtils.waitForAbsence(MACHINE_SELECT_SHEET, 4)) return;
                throw new org.openqa.selenium.NoSuchElementException(
                        "The Select Machines sheet has no Submit button on screen and the sheet is"
                        + " still open, so the selection was never submitted. On screen: "
                        + visibleMessages());
            }
            tap(btn);
            if (elementUtils.waitForAbsence(MACHINE_SELECT_SHEET, 4)) return;
        }
        throw new IllegalStateException(
                "The Select Machines sheet was still open after 3 Submit taps, so the selection was"
                + " never submitted. On screen: " + visibleMessages());
    }

    /** Where Submit is painted: the navy action bar, or its reported box when the bar cannot be found. */
    protected org.openqa.selenium.Point paintedSubmit() {
        WebElement submit = required(MACHINE_SUBSCRIPTION_SUBMIT, "The Machine Subscription popup's Submit");
        org.openqa.selenium.Point painted = findPaintedActionBar();
        if (painted != null) return painted;
        org.openqa.selenium.Rectangle box = submit.getRect();
        return new org.openqa.selenium.Point(box.getX() + box.getWidth() / 2, box.getY() + box.getHeight() / 2);
    }

    /**
     * Taps Submit where it is painted. Whether the save went through is the next step's check (the popup
     * closes); a tap that the app did not receive at all is tapped once more on a fresh measurement.
     */
    public void clickMachineSubscriptionSubmit() {
        org.openqa.selenium.Point at = paintedSubmit();
        tapAt(at.getX(), at.getY());
        if (waitForMachineSubscriptionPopupClosed(6)) return;
        if (elementUtils.firstOrNull(MACHINE_SUBSCRIPTION_SUBMIT) == null) return;
        at = paintedSubmit();
        tapAt(at.getX(), at.getY());
    }

    /** The rapid Submit burst: three taps on the painted bar while the popup is still open. */
    public void clickMachineSubscriptionSubmitRapidly() {
        org.openqa.selenium.Point at = paintedSubmit();
        tapAt(at.getX(), at.getY());
        for (int i = 0; i < 2; i++) {
            if (elementUtils.firstOrNull(MACHINE_SUBSCRIPTION_SUBMIT) == null) return;   // the popup has closed
            tapAt(at.getX(), at.getY());
        }
    }

    private int countSubscribedMachines() {
        return countOf(MACHINE_ITEMS_IN_POPUP);
    }

    /** The rows' trash icons are painted light red (#EF9A9A) at the popup's right edge. */
    private static final int[] TRASH_ICON_RGB = {239, 154, 154};

    /**
     * The first listed machine's trash icon where the app PAINTED it. With several rows the dialog's
     * bounds error is not one offset (the popup grew from its centre: its top moved up, its bottom down),
     * so a box-derived tap missed every time with 5 machines listed; the icon's colour does not move.
     */
    private org.openqa.selenium.Point firstPaintedTrashIcon() {
        required(MACHINE_DELETE_ICONS, "A subscribed machine's delete icon");
        List<org.openqa.selenium.Point> icons = actionHelper.findPaintedIcons(TRASH_ICON_RGB, 0.75);
        if (icons.isEmpty()) {
            throw new IllegalStateException("The popup lists machines, but no trash icon is painted on screen."
                    + " On screen: " + visibleMessages());
        }
        return icons.get(0);
    }

    /**
     * Deletes the first listed machine and proves it: the list must get one shorter. A tap right after the
     * popup opened was seen to be dropped (5 machines, the icon hit dead centre, nothing removed), so an
     * unanswered tap is repeated on a fresh look - only while the count is unchanged, so never twice.
     */
    public void deleteMachineFromSubscription() {
        int before = countSubscribedMachines();
        org.openqa.selenium.Point at = null;
        for (int attempt = 0; attempt < 3; attempt++) {
            at = firstPaintedTrashIcon();
            tapAt(at.getX(), at.getY());
            if (within(3, () -> countSubscribedMachines() < before)) return;
        }
        throw new IllegalStateException("The trash icon painted at " + at + " was tapped three times, but the popup"
                + " still lists " + before + " machine(s). Trash icons painted now: "
                + actionHelper.findPaintedIcons(TRASH_ICON_RGB, 0.75) + ". On screen: " + visibleMessages());
    }

    /**
     * ONE machine's trash icon double-tapped as a single gesture. Two separate taps were ~250 ms apart: the
     * first removed the row, the popup shrank and re-centred, and the second landed on the "+" (3 -> 0 rows,
     * the Select Machines sheet open), which is not what a fast double tap does.
     */
    public void deleteMachineRapidly() {
        org.openqa.selenium.Point at = firstPaintedTrashIcon();
        driver.executeScript("mobile: doubleClickGesture", java.util.Map.of("x", at.getX(), "y", at.getY()));
        // Even a one-gesture double tap is slower than the app's relayout: the first tap removes the row, the
        // popup shrinks, and the second tap lands on the "+" and opens the Select Machines sheet, which hides
        // the popup's rows (they then count as 0). Close that sheet before counting.
        if (within(2, () -> countOf(MACHINE_SELECT_SHEET) > 0)) {
            System.out.println("[Operator] the second tap of the rapid delete opened the Select Machines sheet;"
                    + " closing it by its scrim");
            closeMachineSelectSheet();
        }
    }

    /** Closes the Select Machines sheet by its scrim, above the sheet (no Back: it would close the popup too). */
    public void closeMachineSelectSheet() {
        WebElement sheet = required(MACHINE_SELECT_SHEET, "The Select Machines sheet");
        int sheetTop = sheet.getRect().getY();
        tapAt(driver.manage().window().getSize().getWidth() / 2, Math.max(sheetTop / 2, 200));
        if (!elementUtils.waitForAbsence(MACHINE_SELECT_SHEET, 5)) {
            throw new IllegalStateException("The Select Machines sheet did not close when its scrim was tapped."
                    + " On screen: " + visibleMessages());
        }
    }

    /** The sheet's Submit as the app reports it: 1.0.21 disables it until a machine is ticked. */
    public boolean isMachineSelectSheetSubmitEnabled() {
        if (!within(10, () -> countOf(MACHINE_SELECT_SHEET_SUBMIT) > 0)) {
            throw new NoSuchElementException("The Select Machines sheet has no Submit button."
                    + " On screen: " + visibleMessages());
        }
        return "true".equals(driver.findElements(MACHINE_SELECT_SHEET_SUBMIT).get(0).getAttribute("enabled"));
    }

    public void deleteAllMachinesFromSubscription() {
        deleteMachineFromSubscription();
        for (int i = 0; i < 30 && countSubscribedMachines() > 0; i++) {
            deleteMachineFromSubscription();
        }
        if (countSubscribedMachines() > 0) {
            throw new IllegalStateException("Machines were still listed after 30 deletes. On screen: " + visibleMessages());
        }
    }

    public boolean hasMachinesInSubscription() {
        return elementUtils.waitForPresence(MACHINE_ITEMS_IN_POPUP, 5);
    }

    public int getMachineCount() {
        elementUtils.waitForPresence(MACHINE_ITEMS_IN_POPUP, 5);
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(MACHINE_ITEMS_IN_POPUP).size();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /** Waits up to timeoutSecs for all machine rows to disappear — use after deleteAll. */
    public boolean waitForAllMachinesGone(int timeoutSecs) {
        return elementUtils.waitForAbsence(MACHINE_ITEMS_IN_POPUP, timeoutSecs);
    }

    public boolean isMachineSubscriptionEmpty() {
        return elementUtils.waitForPresence(MACHINE_SUB_EMPTY, 5);
    }

    /** Waits: the popup paints its title first and its controls after (popup-loads-after-title). */
    public boolean isMachineSubscriptionSubmitVisible() {
        return elementUtils.waitForPresence(MACHINE_SUBSCRIPTION_SUBMIT, 10);
    }

    // ═══════════════════════════════════════════════════════════
    //  SUCCESS / NAVIGATION WAITS
    // ═══════════════════════════════════════════════════════════

    public boolean waitForCreateSuccess(int timeoutSecs) {
        return popupUtils.waitForCreateSuccess(timeoutSecs);
    }

    public boolean waitForUpdateSuccess(int timeoutSecs) {
        return popupUtils.waitForUpdateSuccess(timeoutSecs);
    }

    public boolean waitForReturnToList(int timeoutSecs) {
        return elementUtils.waitUntil("Operators list", timeoutSecs, d -> {
            if (!d.findElements(Locators.BOTTOM_BAR_ADD).isEmpty()) return Boolean.TRUE;
            if (!d.findElements(ADD_BY_LABEL).isEmpty()) return Boolean.TRUE;
            if (!d.findElements(Locators.BOTTOM_BAR_SEARCH).isEmpty()) return Boolean.TRUE;
            if (!d.findElements(Locators.BOTTOM_BAR_FILTER).isEmpty()) return Boolean.TRUE;
            if (!d.findElements(Locators.BOTTOM_BAR_SORT).isEmpty()) return Boolean.TRUE;
            if (!d.findElements(ANY_EDIT_TEXT).isEmpty()) return Boolean.TRUE;
            return null;
        }) != null;
    }

    public boolean verifyReturnedToList() {
        return waitForReturnToList(15);
    }

    // ═══════════════════════════════════════════════════════════
    //  SEARCH HELPERS
    // ═══════════════════════════════════════════════════════════

    /** Whether a record by this name still exists, leaving the screen as it was found.
     *  See docs/OPERATOR_MODULE_FACTS.md 10. */
    public boolean isRecordStillOnList(String name) {
        exitSearch();
        clickSearchIcon();
        try {
            clearSearchField();
            enterSearchText(name);
            return getRecordByName(name) != null;
        } finally {
            exitSearch();
        }
    }

    public void searchRecord(String name) {
        searchUtils.searchRecord(name);
    }

    public void openEditOperatorScreen(String name) {
        searchUtils.searchRecord(name);
        WebElement operatorRecord = searchUtils.getRecordByName(name);
        if (operatorRecord == null) throw new RuntimeException("Operator not found in list: " + name);
        swipeRightToLeft(operatorRecord);
        tapRequired(EDIT_BTN, "the row's Edit button");
        elementUtils.waitForPresence(EDIT_OPERATOR_SCREEN, 10);
    }

    public boolean verifyUpdatedRecordInList(String name) {
        searchUtils.searchRecord(name);
        return searchUtils.getRecordByName(name) != null;
    }

    // ═══════════════════════════════════════════════════════════
    //  COMPOSITE — BACKGROUND SETUP
    // ═══════════════════════════════════════════════════════════

    /** Creates an Operator with mandatory fields only and returns its name. */
    public String createOperatorAndReturnName() {
        String name  = DataGenerator.randomOperatorName();
        String phone = DataGenerator.randomPhone();
        String blood = "A+";
        openAddOperatorFormFresh();   // recovers if the app shows stale validation errors
        enterOperatorName(name);
        enterPhone(phone);
        selectBloodGroup(blood);
        String level = selectAnyLevelExcept(null);
        clickSubmitButton();
        if (!popupUtils.waitForCreateSuccess(30)) {
            throw new RuntimeException(
                    "Background setup failed: Operator '" + name + "' was not created within 30s."
                    + " On screen: " + visibleMessages());
        }
        rememberCreatedOperator(name, phone, blood);
        GlobalTestData.set(GlobalTestData.operatorField(name, "level"), level);
        return name;
    }

    /** Creates an Operator with EVERY field filled and returns its name.
     *  See docs/OPERATOR_MODULE_FACTS.md 5. */
    public String createOperatorWithAllFieldsAndReturnName() {
        String name      = DataGenerator.randomOperatorName();
        String email     = DataGenerator.randomEmail();
        String phone     = DataGenerator.randomPhone();
        String emergency = DataGenerator.randomPhone();
        String code      = DataGenerator.randomOperatorCode();
        String blood     = DataGenerator.randomBloodGroup();
        String address1  = DataGenerator.randomAddress();
        String address2  = "Near Main Road";
        String pin       = DataGenerator.randomPinCode();
        String city      = "Bengaluru";
        String state     = "Karnataka";
        String country   = "India";
        String[] dob = DataGenerator.dobForPicker();
        String[] doj = DataGenerator.dojForPicker();

        openAddOperatorFormFresh();
        enterOperatorName(name);
        enterEmail(email);
        enterPhone(phone);
        enterEmergencyNo(emergency);
        enterOperatorCode(code);
        selectBloodGroup(blood);
        String level = selectAnyLevelExcept(null);
        enterDOB(dob[0], dob[1], dob[2]);
        enterDOJ(doj[0], doj[1], doj[2]);
        enterAddress1(address1);
        enterAddress2(address2);
        enterPinCode(pin);
        enterCity(city);
        enterState(state);
        enterCountry(country);
        clickSubmitButton();
        if (!popupUtils.waitForCreateSuccess(30)) {
            throw new IllegalStateException("Background setup failed: the all-fields Operator '"
                    + name + "' was not created within 30s. On screen: " + visibleMessages());
        }
        rememberCreatedOperator(name, phone, blood);
        GlobalTestData.set(GlobalTestData.operatorField(name, "level"),     level);
        GlobalTestData.set(GlobalTestData.operatorField(name, "email"),     email);
        GlobalTestData.set(GlobalTestData.operatorField(name, "emergency"), emergency);
        GlobalTestData.set(GlobalTestData.operatorField(name, "code"),      code);
        GlobalTestData.set(GlobalTestData.operatorField(name, "address1"),  address1);
        GlobalTestData.set(GlobalTestData.operatorField(name, "address2"),  address2);
        GlobalTestData.set(GlobalTestData.operatorField(name, "pin"),       pin);
        GlobalTestData.set(GlobalTestData.operatorField(name, "city"),      city);
        GlobalTestData.set(GlobalTestData.operatorField(name, "state"),     state);
        GlobalTestData.set(GlobalTestData.operatorField(name, "country"),   country);
        return name;
    }

    /** Records what was typed AGAINST THE NAME, so a later creation cannot overwrite it. A View
     *  screen check has nothing to compare against unless the value was kept here first. */
    protected void rememberCreatedOperator(String name, String phone, String blood) {
        GlobalTestData.set(GlobalTestData.operatorField(name, "phone"), phone);
        GlobalTestData.set(GlobalTestData.operatorField(name, "blood"), blood);
        GlobalTestData.set(GlobalTestData.OPERATOR_NAME, name);
    }

    // ═══════════════════════════════════════════════════════════
    //  TOAST / SNACKBAR CHECK
    // ═══════════════════════════════════════════════════════════

    /** Fast combined text+desc poll — returns the moment the toast appears (ToastUtils).
     *  Replaces three SEQUENTIAL locator polls (up to 11 s when absent) with one 200 ms loop. */
    public boolean isToastDisplayed(String message) {
        return toastUtils.isToastDisplayed(message, 5);
    }

    // ═══════════════════════════════════════════════════════════
    //  DOJ VALIDATION ERROR
    // ═══════════════════════════════════════════════════════════

    public boolean isDOJValidationErrorDisplayed() {
        return elementUtils.waitForPresence(ERR_DOJ, 5);
    }

    // ═══════════════════════════════════════════════════════════
    //  PRIVATE HELPERS
    // ═══════════════════════════════════════════════════════════

    /** Taps an open dropdown's option. */
    protected void selectDropdownOption(String optionText) {
        By option = AppiumBy.androidUIAutomator(
                "new UiSelector().description(\"" + optionText + "\")");
        WebElement found = elementUtils.waitForFirst(option, 5);
        if (found == null && scrollUntilRendered(option, 8)) {
            found = elementUtils.waitForFirst(option, 3);
        }
        if (found == null) {
            throw new NoSuchElementException("The open dropdown offers no option \"" + optionText
                    + "\", so nothing was selected. On screen: " + visibleMessages());
        }
        tapElementRealistic(found);
    }

    protected void scrollToTop() {
        scrollToTopByGesture(10);
    }

    /** One scroll step, for diagnostics that measure how far a list moves per gesture. */
    public void scrollYearListOneStep() {
        scrollDownStep();
    }

    // ═══════════════════════════════════════════════════════════
    //  STATUS BUTTON
    // ═══════════════════════════════════════════════════════════

    public void clickStatusButton() {
        tapRequired(STATUS_FIELD, "the Status toggle");
    }

    public String getStatusValue() {
        elementUtils.disableImplicitWait();
        try {
            List<WebElement> els = driver.findElements(STATUS_FIELD);
            return els.isEmpty() ? null : els.get(0).getAttribute("content-desc");
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  SAVE / SUBMIT VISIBILITY
    // ═══════════════════════════════════════════════════════════

    public boolean isSaveButtonVisible() {
        return elementUtils.isPresentByAccessibility("Save");
    }

    public boolean isSubmitButtonVisible() {
        return elementUtils.isPresentByAccessibility("Submit");
    }

    public boolean isOperatorPhoneFieldVisible() {
        return elementUtils.isPresent(PHONE_INPUT);
    }

    // ═══════════════════════════════════════════════════════════
    //  BLOOD GROUP DROPDOWN CLICK
    // ═══════════════════════════════════════════════════════════

    public void clickBloodGroupDropdown() {
        tapRequired(BLOOD_GROUP_BTN, "the Blood Group button");
    }

    // ═══════════════════════════════════════════════════════════
    //  YES, EXIT BUTTON
    // ═══════════════════════════════════════════════════════════

    public void clickYesExitButton() {
        elementUtils.disableImplicitWait();
        try {
            List<WebElement> btns = driver.findElements(YES_EXIT);
            if (!btns.isEmpty()) { btns.get(0).click(); return; }
            btns = driver.findElements(YES_EXIT_BY_CLASS);
            if (btns.isEmpty()) {
                throw new NoSuchElementException("No \"Yes, Exit\" button on screen, so the"
                        + " confirmation was never answered. On screen: " + visibleMessages());
            }
            btns.get(0).click();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  EDIT TEXT VALUE READER
    // ═══════════════════════════════════════════════════════════

    /** Whether an EDITABLE field carrying this hint is in the tree right now: one look, no
     *  waiting, no scrolling — this exists to prove ABSENCE cheaply. */
    public boolean hasEditableFieldWithHint(String hint) {
        elementUtils.disableImplicitWait();
        try {
            return !driver.findElements(AppiumBy.xpath(
                    "//android.widget.EditText[starts-with(@hint,'" + hint + "')]")).isEmpty();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    public String getEditTextValue(String hint) {
        elementUtils.disableImplicitWait();
        try {
            List<WebElement> els = driver.findElements(
                    AppiumBy.xpath("//android.widget.EditText[starts-with(@hint,'" + hint + "')]"));
            return els.isEmpty() ? null : els.get(0).getText();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  CLEAR FIELD EXTRAS (date and other fields)
    // ═══════════════════════════════════════════════════════════

    private static final By DATE_PICKER_CLEAR = Locators.SHEET_CLEAR;

    /** The DOB field's locator, for checks that need to drive its picker. */
    public By dobField() { return DOB_FIELD; }

    public void clearDOBField() {
        clearDateField(DOB_FIELD, "Date of Birth");
    }

    public void clearDOJField() {
        clearDateField(DOJ_FIELD, "Date of Joining");
    }

    /** Empties a date field through its picker's own Clear button, and proves the field
     *  changed. See docs/OPERATOR_MODULE_FACTS.md 10. */
    /** Whether the open date picker offers a Clear. MEASURED on v1.0.21: it does not, so a date
     *  cannot be removed once set. Leaves the picker closed either way. */
    public boolean datePickerOffersClear(By field, String label) {
        keyboardUtils.hideKeyboardSafely();
        tapRequired(field, "the " + label + " field");
        if (!elementUtils.waitForPresence(DATE_PICKER_OK, 5)) {
            throw new IllegalStateException("Tapping " + label + " did not open its date picker,"
                    + " so nothing can be said about a Clear button."
                    + " On screen: " + visibleMessages());
        }
        boolean hasClear = elementUtils.waitForFirst(DATE_PICKER_CLEAR, 2) != null;
        tapRequired(DATE_PICKER_CANCEL, "the date picker's Cancel button");
        elementUtils.waitForAbsence(DATE_PICKER_OK, 4);
        return hasClear;
    }

    private void clearDateField(By field, String label) {
        keyboardUtils.hideKeyboardSafely();
        String before = shownFieldText(field);
        // Already empty: the thing this step exists to achieve is true, so opening the picker to
        // hunt for a Clear button would fail on a field that holds nothing. Nothing is being
        // skipped quietly - the postcondition is checked, and it already holds.
        if (before.isEmpty()) return;
        tapRequired(field, "the " + label + " field");

        if (!elementUtils.waitForPresence(DATE_PICKER_OK, 5)) {
            throw new IllegalStateException(
                    "Tapping " + label + " did not open its date picker, so the date \"" + before
                    + "\" was never cleared. On screen: " + visibleMessages());
        }
        WebElement clear = elementUtils.waitForFirst(DATE_PICKER_CLEAR, 2);
        if (clear == null) {
            tapRequired(DATE_PICKER_CANCEL, "the date picker's Cancel button");
            elementUtils.waitForAbsence(DATE_PICKER_OK, 4);
            throw new IllegalStateException(
                    "The " + label + " picker has no Clear button, so the date \"" + before
                    + "\" cannot be removed from this screen and this step did nothing."
                    + " On screen: " + visibleMessages());
        }
        tapElementRealistic(clear);
        elementUtils.waitForAbsence(DATE_PICKER_OK, 10);
        String after = shownFieldText(field);
        if (after.equals(before)) {
            throw new IllegalStateException(label + " still reads \"" + after
                    + "\" after its picker's Clear was tapped, so the date was never removed.");
        }
    }

    public void clearCityField() {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("City");
        clearFieldOrFail(CITY_INPUT, "City");
    }

    public void clearStateField() {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("State");
        clearFieldOrFail(STATE_INPUT, "State");
    }

    public void clearCountryField() {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Country");
        clearFieldOrFail(COUNTRY_INPUT, "Country");
    }

    private static final By BLOOD_GROUP_CLEAR_OPTION = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\"(?i) *(select blood group|select|none|clear) *\")");

    /** Whether the Blood Group dropdown offers anything that empties the selection.
     *  See docs/OPERATOR_MODULE_FACTS.md 6. */
    public boolean bloodGroupOffersClearOption() {
        keyboardUtils.hideKeyboardSafely();
        if (!elementUtils.isPresent(BLOOD_GROUP_OPTIONS)) {
            tapRequired(BLOOD_GROUP_BTN, "the Blood Group dropdown");
        }
        try {
            return elementUtils.waitForFirst(BLOOD_GROUP_CLEAR_OPTION, 3) != null;
        } finally {
            tapScrimToDismissOverlay();
            elementUtils.waitForAbsence(DROPDOWN_SCRIM, 5);
        }
    }

    /** Taps the SAME place on a row several times, without looking the row up again — the
     *  first tap opens the View screen, so the list is gone before the second. */
    public void tapRecordRepeatedly(String name, int times) {
        WebElement row = getRecordByName(name);
        if (row == null) {
            throw new NoSuchElementException("No record named \"" + name
                    + "\" is on the list, so it was never tapped. On screen: " + visibleMessages());
        }
        int x = row.getLocation().getX() + row.getSize().getWidth() / 2;
        int y = row.getLocation().getY() + row.getSize().getHeight() / 2;
        for (int i = 0; i < times; i++) {
            tapAt(x, y);
        }
    }

    public void clearBloodGroupSelection() {
        keyboardUtils.hideKeyboardSafely();
        String before = shownFieldText(BLOOD_GROUP_BTN);
        tapRequired(BLOOD_GROUP_BTN, "the Blood Group dropdown");

        WebElement empty = elementUtils.waitForFirst(BLOOD_GROUP_CLEAR_OPTION, 3);
        if (empty == null) {
            // The options are read while the dropdown is still open.
            String offered = String.join(", ", bloodGroupOptionLabels());
            tapScrimToDismissOverlay();
            elementUtils.waitForAbsence(DROPDOWN_SCRIM, 5);
            throw new IllegalStateException(
                    "The Blood Group dropdown offers no empty option, so the selection \"" + before
                    + "\" cannot be cleared from this screen and this step did nothing."
                    + " The dropdown offered: [" + offered + "]."
                    + " On screen: " + visibleMessages());
        }
        tapElementRealistic(empty);
        if (!elementUtils.waitForAbsence(DROPDOWN_SCRIM, 10)) {
            tapScrimToDismissOverlay();
        }
        String after = shownFieldText(BLOOD_GROUP_BTN);
        if (after.equals(before)) {
            throw new IllegalStateException(
                    "Blood Group still reads \"" + after + "\" after its empty option was tapped,"
                    + " so the selection was never cleared. On screen: " + visibleMessages());
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  SEARCH AND LONG PRESS (for legacy feature file support)
    // ═══════════════════════════════════════════════════════════

    public void searchAndLongPress(String name) {
        searchRecord(name);
        longPressRecord(name);
    }

}
