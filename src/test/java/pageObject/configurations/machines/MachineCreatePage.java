package pageObject.configurations.machines;

import utilities.Locators;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import pageObject.BasePage;
import utilities.DataGenerator;
import utilities.ElementUtils;

/**
 * The Add New machine form: its fields, dropdowns, toggles and Submit.
 *
 * This is also the root of the machines pages, so the locating, scrolling and gesture
 * work every machines flow needs lives here instead of being repeated in each one.
 */
public class MachineCreatePage extends pageObject.BasePage {

    public MachineCreatePage(AndroidDriver driver) { super(driver); }


    // ═══════════════════════════════════════════════════════════
    //  LOCATOR CONSTANTS  (single source of truth)
    // ═══════════════════════════════════════════════════════════

    // ──── Screen headers ────────────────────────────────────────────────────

    protected static final By ADD_SCREEN = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"Add New Machine\")");
    protected static final By EDIT_SCREEN = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"Edit Machine\")");
    protected static final By VIEW_SCREEN = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"View Machine\")");

    // ──── Add / Edit screen fields ──────────────────────────────────────────

    // The list's bottom bar by its labels (shared with every Configuration list); the form's own
    // resource-ids below were captured with diagnostics/InspectMachineIds.
    protected static final By LIST_ADD_BTN    = utilities.Locators.BOTTOM_BAR_ADD;
    protected static final By LIST_SORT_BTN   = utilities.Locators.BOTTOM_BAR_SORT;
    protected static final By LIST_FILTER_BTN = utilities.Locators.BOTTOM_BAR_FILTER;
    protected static final By FORM_BACK_BTN   = utilities.Locators.id("addMachine_backBtn");

    protected static final By NAME_INPUT = utilities.Locators.id("addMachine_nameField");
    // The Add, Edit and View screens all use these same ids;
    protected static final By NAME_ANY = utilities.Locators.id("addMachine_nameField");
    protected static final By LOCATION_INPUT = utilities.Locators.id("addMachine_locationField");
    protected static final By CODE_INPUT     = utilities.Locators.id("addMachine_codeField");
    // View screen renders fields as disabled android.view.View (not EditText) — match either with @hint.
    protected static final By LOCATION_ANY = utilities.Locators.id("addMachine_locationField");
    protected static final By CODE_ANY     = utilities.Locators.id("addMachine_codeField");

    // Dropdowns render as Buttons whose content-desc is "<Label>\n<value>" (value = "None" until chosen).
    protected static final By BRAND_DROPDOWN   = utilities.Locators.id("addMachine_brandDropdown");
    protected static final By TYPE_DROPDOWN    = utilities.Locators.id("addMachine_typeDropdown");
    protected static final By LICENSE_DROPDOWN = utilities.Locators.id("addMachine_licenseTypeDropdown");
    protected static final By IOT_DROPDOWN     = utilities.Locators.id("addMachine_deviceTypeDropdown");

    // Add Shift section (mandatory) — label + "+" button → Select Shifts bottom sheet.
    protected static final By ADD_SHIFT_LABEL = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"Add Shift\")");
    protected static final By ADD_SHIFT_BTN = utilities.Locators.id("addMachine_addShiftBtn");

    // Select Shifts bottom sheet (Dialog): header, Search, Select All, "N selected" count, rows = Buttons.
    protected static final By SHIFT_SHEET = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"Select Shifts\")");
    // The sheet's own ids (diagnostics/InspectShiftSheetIds).
    protected static final String SHIFT_TILE_PREFIX = "machineSubsList_itemTile_shift";
    protected static final By SHIFT_SHEET_SEARCH = utilities.Locators.id("machineSubsList_searchField");
    protected static final By SHIFT_ROWS = utilities.Locators.idStartingWith(SHIFT_TILE_PREFIX);
    /** Rows whose CheckBox child still reads unchecked — resolved natively, no xpath. */
    protected static final By SHIFT_ROWS_UNCHECKED = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\".*" + SHIFT_TILE_PREFIX + "_.*\")"
            + ".childSelector(new UiSelector().className(\"android.widget.CheckBox\").checked(false))");
    protected static final By SHIFT_SHEET_SUBMIT =
            utilities.Locators.id("machineSubsList_submitBtn");
    // Form shift CHIPS (after adding): Button content-desc "@\n# SHA..\n<name>\n<HH:MM To HH:MM>", each.
    protected static final By SHIFT_CHIPS =
            utilities.Locators.classWithDescriptionContaining("android.widget.Button", " To ");

    // ── License-specific form fields (Production / Monitor) ──────
    // QA 1.0.22: the two duration fields carry no label, only an id and the hint "<caption> *".
    protected static final By TIMEOUT_DURATION_FIELD = utilities.Locators.id("addMachine_timeoutDurationField");
    protected static final By IDLE_TIMEOUT_FIELD     = utilities.Locators.id("addMachine_idleTimeoutField");
    // QA 1.0.22 ids: Downtime carries no label (hint only); Login Type's label ends with its current
    // value ("Login Type *\nNo Login"), so the id is the stable handle for both.
    protected static final By DOWNTIME_INPUT         = utilities.Locators.id("addMachine_downtimeDaysField");
    protected static final By LOGIN_TYPE_DROPDOWN    = utilities.Locators.id("addMachine_loginTypeDropdown");
    // X (close) on the shared "Select Duration" drum-picker popup; it carries no label.
    protected static final By SELECT_DURATION_CLOSE  = utilities.Locators.id("timerSelector_closeBtn");
    // Operator (Monitor): field placeholder, the "Select Operator" bottom sheet (Search) + rows.
    protected static final By OPERATOR_FIELD   = utilities.Locators.descriptionContaining("Select Operator");
    protected static final By OPERATOR_SHEET   = AppiumBy.xpath("//android.widget.EditText[contains(@hint,'Search By Operator')]");
    protected static final By OPERATOR_ROWS    =
            utilities.Locators.classWithDescriptionStartingWith("android.widget.Button", "#");
    // Default Reason (Monitor): field placeholder + the "Select Reason" bottom sheet rows.
    protected static final By REASON_FIELD     = utilities.Locators.descriptionContaining("Select Reason");
    protected static final By REASON_SHEET     = utilities.Locators.description("Select Reason");
    // qa.61: rows are addMachine_defaultReasonSelect_item_<n>, desc "Air Compressor\n00:00:00" (no "#code" any more)
    protected static final By REASON_ROWS      = utilities.Locators.idMatching("addMachine_defaultReasonSelect_item_\\d+");
    // Validation alerts.
    protected static final By DOWNTIME_ALERT   = AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"between 1 and 30\")");
    protected static final By SHIFT_OVERLAP_ALERT = AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"overlap\")");
    // "Invalid Shift Selection — Please select between 2 and 4 shifts" (fewer than 2 or more than 4).
    protected static final By SHIFT_INVALID_ALERT = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"between 2 and 4\")");

    // The id names a wrapper View;
    protected static final By SUBMIT_BTN = utilities.Locators.id("addMachine_submitBtn");
    protected static final By SAVE_BTN   = AppiumBy.accessibilityId("Save");
    protected static final By EDIT_BTN   = AppiumBy.accessibilityId("Edit");

    // Machine ID on the Edit/View screen (#MCA…), a read-only View.
    protected static final By MACHINE_ID = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionStartsWith(\"#MCA\")");
    protected static final By FORM_SCROLLVIEW = AppiumBy.className("android.widget.ScrollView");

    // ──── Swipe / delete (same as the Scrap and Shift modules) ──────────────

    protected static final By DELETE_BTN = utilities.Locators.description("Delete");
    protected static final By DELETE_CONFIRMATION_POPUP = AppiumBy.xpath(
            "//*[contains(@content-desc,'Delete Confirmation') or contains(@text,'Delete Confirmation') "
            + "or contains(@content-desc,'Are you sure') or contains(@text,'Are you sure')]");

    // ──── Action menus + Operator subscription ──────────────────────────────
    //  Long-press a Machine -> "Action Menus" -> "Operator" -> Operator Subscription popup.
    //  Its "+" opens the shared machineSubsList_* bottom sheet.

    protected static final By ACTION_MENUS_SHEET = utilities.Locators.description("Action Menus");

    // A validation banner sitting over the AppBar.
    protected static final By TOAST_BANNER = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.Toast\")");

    /** Anything carrying a label — used only to describe the screen in a failure message. */
    protected static final By ANY_LABELLED = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\".+\")");
    /** Every option currently rendered in the sheet — used to explain a missing option. */
    protected static final By ACTION_MENU_OPTIONS = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\"confBottomSheet_.*\")");
    // The Action Menus options carry ids and SHORT captions ("Operator", "User", "Reason", "Product Setup.
    protected static final By OPERATOR_SUB_OPTION = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\"confBottomSheet_operator(Team)?\")");
    // Reads "Operator Subscription" normally and "Operator Team Subscription" when the machine is.
    protected static final By OPERATOR_SUB_POPUP = utilities.Locators.idMatching("operatorPopup_.*");
    // The popup's TITLE row, which carries the subscribed count at the end of its content-desc.
    protected static final By OPERATOR_SUB_HEADER = utilities.Locators.descriptionStartingWith("Operator");
    protected static final By OPERATOR_SUB_CLOSE  = utilities.Locators.POPUP_TITLE_CLOSE;
    protected static final By OPERATOR_SUB_ADD    = utilities.Locators.id("operatorPopup_addBtn");
    protected static final By OPERATOR_SUB_SUBMIT = utilities.Locators.id("operatorPopup_submitBtn");
    // One per subscribed operator — the row's own delete control, keyed by the operator code.
    protected static final By OPERATOR_DELETE_ICONS =
            utilities.Locators.idMatching("operatorPopup_removeBtn_.*");
    /** Subscribed rows are counted by their delete controls: one per row. */
    protected static final By OPERATOR_ITEMS_IN_POPUP = OPERATOR_DELETE_ICONS;

    // ── User Subscription (same popup shape as Operator;
    protected static final By USER_SUB_OPTION = utilities.Locators.id("confBottomSheet_user");
    protected static final By USER_SUB_POPUP = utilities.Locators.idMatching("userPopup_.*");
    /** As OPERATOR_SUB_HEADER — the title row that carries the count. */
    protected static final By USER_SUB_HEADER = utilities.Locators.descriptionStartingWith("User Subscription");
    protected static final By USER_SUB_CLOSE  = utilities.Locators.POPUP_TITLE_CLOSE;
    protected static final By USER_SUB_ADD    = utilities.Locators.id("userPopup_addBtn");
    protected static final By USER_SUB_SUBMIT = utilities.Locators.id("userPopup_submitBtn");
    /** One delete control per subscribed user — also how the rows are counted. */
    protected static final By USER_DELETE_ICONS =
            utilities.Locators.idMatching("userPopup_removeBtn_.*");
    protected static final By USER_ITEMS_IN_POPUP = USER_DELETE_ICONS;

    // ── Product Setup Type Subscription ──────────────
    //  A full SCREEN, not an overlay. Its "+" opens its OWN mcProdSetupList_* picker.
    //  Row tap -> "Edit Product Setup Timer": both timer fields share one hint, so select BY INDEX.
    protected static final By PSTYPE_SUB_OPTION = utilities.Locators.id("confBottomSheet_productSetupType");
    protected static final By PSTYPE_SUB_VIEW =
            utilities.Locators.descriptionStartingWith("Add Product Setup Type");
    // Count badge: a digits-only sibling View following the "Add Product Setup Type" heading.
    protected static final By PSTYPE_COUNT_BADGE = AppiumBy.xpath(
            "//android.view.View[@content-desc='Add Product Setup Type']/following-sibling::android.view.View"
            + "[string-length(@content-desc) > 0 and string-length(@content-desc) < 4"
            + " and translate(@content-desc,'0123456789','') = '']");
    protected static final By PSTYPE_ADD    = utilities.Locators.id("mcProdset_addBtn");
    protected static final By PSTYPE_BACK   = utilities.Locators.id("mcProdset_backBtn");
    protected static final By PSTYPE_SUBMIT = utilities.Locators.id("mcProdset_submitBtn");
    /** Subscribed rows, one tile per product setup type. */
    protected static final By PSTYPE_ITEMS = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\"mcProdset_itemTile_.*\")");
    /** One delete control per subscribed row. */
    protected static final By PSTYPE_DELETE_ICONS =
            utilities.Locators.idMatching("mcProdset_removeBtn_.*");
    // The "Select Product Setup Type" picker has its own ids, unlike the shared sheet.
    protected static final By PSTYPE_SHEET_SEARCH  = utilities.Locators.id("mcProdSetupList_searchField");
    protected static final By PSTYPE_SHEET_SELECT_ALL = utilities.Locators.id("mcProdSetupList_selectAllBtn");
    protected static final By PSTYPE_SHEET_SUBMIT  = utilities.Locators.id("mcProdSetupList_submitBtn");
    protected static final By PSTYPE_SHEET_ROWS    = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\"mcProdSetupList_itemTile_.*\")");
    protected static final By PSTYPE_SHEET_CHECKED = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\"mcProdSetupList_itemTile_.*\")"
            + ".childSelector(new UiSelector().className(\"android.widget.CheckBox\").checked(true))");
    protected static final By PSTYPE_SHEET_UNCHECKED = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\"mcProdSetupList_itemTile_.*\")"
            + ".childSelector(new UiSelector().className(\"android.widget.CheckBox\").checked(false))");
    /** Title of the one picker that does NOT use the shared machineSubsList_* ids. */
    protected static final String PSTYPE_SHEET_TITLE = "Select Product Setup Type";
    // "Edit Product Setup Timer" popup (opened by tapping a subscribed row).
    protected static final By PSTYPE_EDIT_TIMER_POPUP =
            utilities.Locators.description("Edit Product Setup Timer");
    // Both timer fields share hint "Machine Output Timer *" → index 0 = Machine Output, 1 = Product Setup.
    protected static final By PSTYPE_TIMER_FIELDS = AppiumBy.xpath(
            "//android.view.View[@hint='Machine Output Timer *']");
    // Edit-Timer Save: the Save NOT inside the (possibly stacked) Select Duration popup.
    protected static final By PSTYPE_EDIT_TIMER_SAVE = AppiumBy.xpath(
            "//android.widget.Button[@content-desc='Save'"
            + " and not(ancestor::android.view.View[starts-with(@content-desc,'Select Duration')])]");
    protected static final By PSTYPE_EDIT_TIMER_CLOSE = AppiumBy.xpath(
            "//android.view.View[@content-desc='Edit Product Setup Timer']//android.widget.Button[not(@content-desc)][1]");
    // "Select Duration" drum-picker popup.
    protected static final By PSTYPE_DURATION_POPUP = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"Select Duration\")");
    // By id: "Save" is also the Edit Machine form's own button, so the label is not unique.
    protected static final By PSTYPE_DURATION_SAVE = utilities.Locators.id("timerSelector_saveBtn");

    // ── Reason Subscription ─────────────────────────
    //  A full SCREEN. Its "+" opens the shared machineSubsList_* sheet, keyed on the "alarm" entity.
    //  Row tap -> "Edit Reason Timeout": five toggles, a Scrap Entry Timer and an inline drum picker.
    protected static final By REASON_SUB_OPTION = utilities.Locators.id("confBottomSheet_reason");
    protected static final By REASON_SUB_VIEW =
            utilities.Locators.descriptionStartingWith("Add Reason");
    protected static final By REASON_COUNT_BADGE = AppiumBy.xpath(
            "//android.view.View[@content-desc='Add Reason']/following-sibling::android.view.View"
            + "[string-length(@content-desc) > 0 and string-length(@content-desc) < 4"
            + " and translate(@content-desc,'0123456789','') = '']");
    protected static final By REASON_ADD    = utilities.Locators.id("reasonSubscription_addBtn");
    protected static final By REASON_BACK   = utilities.Locators.id("reasonSubscription_backBtn");
    protected static final By REASON_SUBMIT = utilities.Locators.id("reasonSubscription_submitBtn");
    /** Subscribed rows, one tile per reason. */
    protected static final By REASON_ITEMS = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\"reasonSubscription_itemTile_.*\")");
    /** One delete control per subscribed row. */
    protected static final By REASON_DELETE_ICONS =
            utilities.Locators.idMatching("reasonSubscription_removeBtn_.*");
    // "Edit Reason Timeout" popup (opened by tapping a subscribed row).
    protected static final By REASON_EDIT_POPUP = utilities.Locators.description("Edit Reason Timeout");
    protected static final By REASON_EDIT_CLOSE = AppiumBy.xpath(
            "//android.view.View[@content-desc='Edit Reason Timeout']//android.widget.Button[not(@content-desc)][1]");
    protected static final By REASON_EDIT_SAVE = utilities.Locators.description("Save");
    protected static final By REASON_SCRAP_TIMER_LABEL =
            utilities.Locators.descriptionStartingWith("Scrap Entry Timer");
    // Empty-state indicator shown on the "Add Reason" screen when no reasons are subscribed.
    protected static final By REASON_NO_RESULTS = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"No results found\")");
    // The inline Timeout duration drum picker is a set of hour/min/sec SeekBars, present only while the.
    protected static final By REASON_TIMEOUT_PICKER = AppiumBy.className("android.widget.SeekBar");

    // ──── Validation ────────────────────────────────────────────────────────

    protected static final By ANY_REQUIRED_ERROR = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"This field is required\")");
    protected static final By ANY_REQUIRED_ERROR_TEXT = AppiumBy.androidUIAutomator(
            "new UiSelector().textContains(\"This field is required\")");


    // Shared name prefix of the shifts kept for automation, overridable with -DshiftPrefix.
    protected static final String SHIFT_PREFIX = System.getProperty("shiftPrefix", "AUTO");
    /** A whole day, in minutes — the total the chosen shifts must add up to. */
    protected static final int MINUTES_IN_A_DAY = 24 * 60;
    // The app's own cap, stated on the Select Shifts sheet: "a minimum of 2 and a maximum of 4 shifts".
    protected static final int MAX_SHIFTS_PER_MACHINE = 4;
    // The app header's unit selector.
    protected static final By LIST_HEADER_UNIT = utilities.Locators.id("changeUnit_selectorBtn");
    /** The solid navy the app paints its primary action bars in, sampled from a screenshot. */
    protected static final By SHEET_ROWS = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\"machineSubsList_itemTile_.*\")");
    protected static final By SHEET_CHECKED = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\"machineSubsList_itemTile_.*\")"
            + ".childSelector(new UiSelector().className(\"android.widget.CheckBox\").checked(true))");
    protected static final By SHEET_UNCHECKED = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\"machineSubsList_itemTile_.*\")"
            + ".childSelector(new UiSelector().className(\"android.widget.CheckBox\").checked(false))");
    protected static final By SELECT_SHEET_ANY_TITLE = utilities.Locators.descriptionMatching(
            "Select (Operators|Users|Reason|Product Setup Type)(\\s*\\d+ selected)?");
    // buttonInside, NOT tapTargetInside — neither that id nor its Submit Button is clickable,
    // so a clickable-child selector matches nothing. SHIFT_SHEET_SUBMIT above already gets this right.
    protected static final By SHEET_SUBMIT_BTN = utilities.Locators.id("machineSubsList_submitBtn");
    protected static final By SHEET_SELECT_ALL = utilities.Locators.id("machineSubsList_selectAllBtn");
    protected static final By SHEET_SEARCH     = utilities.Locators.id("machineSubsList_searchField");
    /** The Add form's own id'd controls — used to tell whether a scroll actually moved it. */
    protected static final By FORM_ID_CONTROLS =
            utilities.Locators.idMatching("addMachine_.*");
    // The form's section rows — every one of them is an id-less View carrying a content-desc.
    protected static final By FORM_SECTION_ROWS =
            utilities.Locators.classWithDescriptionContaining("android.view.View", "");
    /** How many characters the Downtime (Days) field will hold (confirmed against the app). */
    protected static final int DOWNTIME_MAX_DIGITS = 3;

    // ═══════════════════════════════════════════════════════════
    //  LIST SCREEN
    // ═══════════════════════════════════════════════════════════

    /**
     * Taps Add until the form opens. A tap that lands while the list is still settling is dropped:
     * the list stays and no form comes (three scenarios of the 2026-10-31 run).
     */
    public void clickAddButton() {
        if (!elementUtils.waitForPresence(LIST_ADD_BTN, 10)) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "The Machines list shows no Add button. On screen: " + visibleMessages());
        }
        if (!tapUntilOpens(LIST_ADD_BTN, ADD_SCREEN, "the Add button on the Machines list")) {
            throw new IllegalStateException(
                    "Two taps on Add left the Machines list on screen. On screen: " + visibleMessages());
        }
    }

    /** Polls for a list-screen control by resource-id, falling back to the label older builds expose. */
    protected boolean listControlVisible(By id, String label) {
        return elementUtils.waitUntilTrue("list control " + label, 6,
                () -> !driver.findElements(id).isEmpty()
                        || !driver.findElements(AppiumBy.accessibilityId(label)).isEmpty());
    }

    public boolean isAddButtonVisible()      { return listControlVisible(LIST_ADD_BTN, "Add"); }
    public boolean isSortControlVisible()    { return listControlVisible(LIST_SORT_BTN, "Sort"); }
    public boolean isFilterControlVisible()  { return listControlVisible(LIST_FILTER_BTN, "Filter"); }

    public WebElement getRecordByName(String name) { return searchUtils.getRecordByName(name); }
    /** Row count for a name - what a "no duplicate was created" check needs. */
    public int countRecordsByName(String name) { return searchUtils.countRecordsByName(name); }

    /**
     * Searches for a name and counts the matching rows WHILE the list is still filtered.
     * Do not compose this from isRecordVisibleInList + countRecordsByName: that helper closes the search.
     */
    public int searchAndCountRecords(String name, int timeoutSecs) {
        searchUtils.ensureSearchClosed();
        searchRecord(name);
        Integer found = elementUtils.waitUntil("Machine search count", timeoutSecs, ElementUtils.POLL_STD, d -> {
            int n = searchUtils.countRecordsByName(name);
            return n > 0 ? Integer.valueOf(n) : null;
        });
        if (found == null) found = searchUtils.countRecordsByName(name);
        searchUtils.ensureSearchClosed();
        return found;
    }

    public void clickRecordByName(String name) {
        WebElement el = getRecordByName(name);
        if (el == null) throw new RuntimeException("Machine record not found in list: " + name);
        el.click();
    }

    public void swipeRecordRightToLeft(WebElement element) { swipeRightToLeft(element); }

    public void longPressRecord(String name) {
        WebElement el = getRecordByName(name);
        if (el == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "\"" + name + "\" is not in the list, so it was never long-pressed");
        }
        longPress(el);
    }

    // ── Search helpers (delegate to shared SearchUtils) ──
    public void tapSearchInput()             { searchUtils.tapSearchInput(); }
    public void clearSearchField()           { searchUtils.clearSearch(); }
    public void enterSearchText(String text) { searchUtils.typeSearchText(text); }
    public void searchRecord(String name)    { searchUtils.searchRecord(name); }
    public void exitSearch()                 { searchUtils.ensureSearchClosed(); }

    // ═══════════════════════════════════════════════════════════
    //  SCREEN VISIBILITY
    // ═══════════════════════════════════════════════════════════

    public boolean isAddScreenDisplayed()  { return elementUtils.waitForPresence(ADD_SCREEN, 12); }

    /**
     * Generic screen-title check (e.g. "Add New Machine" / "Edit Machine" / "View Machine").
     * A screen counts as displayed only once its BODY is there; the title bar paints first.
     */
    public boolean isStillOnAddScreen() {
        return elementUtils.waitForPresence(ADD_SCREEN, 8);
    }

    public boolean isScreenDisplayed(String title) {
        boolean titled = elementUtils.waitForPresence(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionContains(\"" + title + "\")"), 12);
        if (!titled) return false;
        if (title.contains("Add New Machine") || title.contains("Edit Machine")) {
            // The form is rendered when its Name field OR its pinned Submit is there: back from the Control Plan the
            // form stays scrolled down at the Control Plan button and the Name field has left the tree (2026-11-10).
            By formSubmit = utilities.Locators.id("addMachine_submitBtn");
            return elementUtils.waitUntilTrue("the machine form rendered", 15,
                    () -> elementUtils.isPresent(NAME_INPUT) || elementUtils.isPresent(formSubmit));
        }
        return true;
    }

    /** The screen-header back arrow (top-left Button) — app UI only, never system back. */
    public void clickBackArrow() {
        // A validation toast is painted over the AppBar and intercepts the back-arrow tap.
        dismissToast();
        // Aim at the arrow's id and verify the tap landed — a dirty form answers with the Confirmation Alert.
        By currentScreen = elementUtils.isPresent(ADD_SCREEN) ? ADD_SCREEN
                : elementUtils.isPresent(EDIT_SCREEN) ? EDIT_SCREEN
                : VIEW_SCREEN;
        for (int attempt = 1; attempt <= 2; attempt++) {
            WebElement arrow = elementUtils.firstOrNull(utilities.Locators.id("addMachine_backBtn"));
            if (arrow == null) arrow = elementUtils.firstOrNull(FORM_BACK_BTN);
            if (arrow != null) {
                tapCenter(arrow);
            } else if (!clickAppBarBackArrow()) {
                continue;
            }
            // Wait generously: after a rejected Submit the toast is still fading and the dialog arrives late.
            By confirmAlert = AppiumBy.androidUIAutomator(
                    "new UiSelector().descriptionContains(\"Confirmation Alert\")");
            if (elementUtils.waitForPresence(confirmAlert, 10)) return;
            if (!elementUtils.isPresent(currentScreen)) return;                // clean form, left
            if (elementUtils.isPresent(confirmAlert)) return;                  // arrived just now
            System.out.println("[Machine] back arrow tap " + attempt + " did not register");
        }
    }

    /**
     * Swipe-dismisses a toast/banner overlaying the top of the screen (right-to-left).
     * The swipe stops mid-screen so its release never lands on the back arrow. No-op when none is up.
     */
    public void dismissToast() {
        if (!elementUtils.isPresent(TOAST_BANNER)) return;
        org.openqa.selenium.Dimension size = viewport();
        // BELOW the status bar: a swipe inside it pulls the notification shade down instead.
        int y = statusBarHeight() + (int) (size.getHeight() * 0.04);
        dragFromTo((int) (size.getWidth() * 0.72), y, (int) (size.getWidth() * 0.28), y);
    }

    /** Leave a screen without saving — via the app's own AppBar back arrow (system back banned). */
    public void goBack() { clickBackArrow(); }

    /** Clicks a button on the Confirmation Alert (e.g. "Yes, Exit"). */
    public void clickConfirmationButton(String label) {
        // A Flutter dialog reports wrong bounds (see submitSubscriptionPopup), so tap the painted bar.
        By button = utilities.Locators.description(label);
        WebElement btn = elementUtils.waitForFirst(button, 8);
        if (btn == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "Confirmation Alert button \"" + label + "\" is not on screen. On screen: "
                    + visibleMessages());
        }
        if (!tapInPopupUntil(btn, () -> !isConfirmationAlertPresent())) {
            throw new IllegalStateException(
                    "Confirmation Alert did not close after tapping \"" + label + "\" - it still "
                    + "covers the screen, so every following step would be reading the alert. "
                    + "On screen: " + visibleMessages());
        }
    }

    /** Searches the list and confirms a record with the given name is present. */
    public boolean isRecordVisibleInList(String name) {
        searchUtils.ensureSearchClosed();
        // Search again before declaring a record missing — a machine saved moments ago may not be indexed.
        RuntimeException searchFailed = null;
        int searchesPerformed = 0;
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                searchRecord(name);
                searchesPerformed++;
            } catch (RuntimeException notSearched) {
                // The list had not published its Search control yet. Retry, but never let a failed
                // search be read as "the record is not there".
                searchFailed = notSearched;
                searchUtils.ensureSearchClosed();
                continue;
            }
            // WAIT for the FILTERED list; reading the instant the term is typed sees the unfiltered rows.
            // On a miss the retry below searches again.
            boolean found = elementUtils.waitUntilTrue("Machine filtered row", 8, ElementUtils.POLL_STD,
                    () -> getRecordByName(name) != null);
            searchUtils.ensureSearchClosed();
            if (found) return true;
            if (attempt < 3) System.out.println("[Machine] \"" + name + "\" not in the list yet"
                    + " — searching again (" + attempt + " of 2)");
        }
        if (searchesPerformed == 0) {
            throw new IllegalStateException(
                    "\"" + name + "\" was never actually searched for, so it cannot be called missing",
                    searchFailed);
        }
        return false;
    }

    // ═══════════════════════════════════════════════════════════
    //  NAVIGATION HELPERS
    // ═══════════════════════════════════════════════════════════

    public void searchSwipeAndOpenEdit(String name) {
        searchRecord(name);
        WebElement item = getRecordByName(name);
        if (item != null) swipeRecordRightToLeft(item);
        clickEditButton();
    }

    // ═══════════════════════════════════════════════════════════
    //  COMMON FIELD ACTIONS
    // ═══════════════════════════════════════════════════════════

    /** Types the Machine Name, failing here if the field is missing or the keystroke is rejected. */
    public void enterMachineName(String name) {
        for (int attempt = 1; attempt <= 2; attempt++) {
            WebElement field = elementUtils.waitForFirst(NAME_INPUT, 10);
            if (field == null) throw new org.openqa.selenium.NoSuchElementException("Machine Name field not found");
            // clearField, never WebElement.clear(): the raw clear is a no-op on these Flutter
            // inputs, so on the EDIT form the new name APPENDED to the one already there.
            keyboardUtils.clearField(field);
            try {
                field.sendKeys(name);
            } catch (Exception rebuilt) { /* the form re-rendered — the check below decides */ }
            keyboardUtils.dismissKeyboardWithoutBack();
            if (name.isBlank()) return;
            String shown = readFieldText(NAME_INPUT).trim();
            // An exact match, or a prefix of it when the field's length cap truncated the name.
            if (shown.equals(name.trim()) || (!shown.isEmpty() && name.trim().startsWith(shown))) return;
            System.out.println("[Machine] Machine Name holds \"" + shown + "\" after typing \""
                    + name + "\" — retyping");
        }
        throw new IllegalStateException("Machine Name holds \"" + readFieldText(NAME_INPUT).trim()
                + "\" after typing \"" + name + "\" twice");
    }

    /** The text a field holds right now, "" when it cannot be read. */
    protected String readFieldText(By locator) {
        WebElement field = elementUtils.firstOrNull(locator);
        if (field == null) return "";
        try {
            String text = field.getText();
            return text == null ? "" : text;
        } catch (Exception stale) {
            return "";
        }
    }

    /** Types into a form field; a missing field or a rejected keystroke fails the scenario here. */
    protected void typeIntoField(By locator, String what, String value) {
        WebElement field = elementUtils.waitForFirst(locator, 8);
        if (field == null) throw new IllegalStateException(what + " field is not on screen");
        // clearField, never WebElement.clear(): the raw clear leaves the existing value in place
        // on these Flutter inputs and the new text is appended to it.
        keyboardUtils.clearField(field);
        try {
            if (value != null && !value.isEmpty()) field.sendKeys(value);
        } catch (Exception e) {
            throw new IllegalStateException("Could not type into the " + what + " field: "
                    + e.getMessage(), e);
        }
        keyboardUtils.dismissKeyboardWithoutBack();
    }

    public void clearMachineNameField() { typeIntoField(NAME_INPUT, "Machine Name", ""); }

    public void enterLocation(String loc) { typeIntoField(LOCATION_INPUT, "Location", loc); }

    public void enterMachineCode(String code) { typeIntoField(CODE_INPUT, "Machine Code", code); }

    public boolean isMachineNameFieldVisible() { return elementUtils.waitForPresence(NAME_ANY, 5); }
    public boolean isLocationFieldVisible()    { return elementUtils.isPresent(LOCATION_ANY); }
    public boolean isMachineCodeFieldVisible() { return elementUtils.isPresent(CODE_ANY); }

    public boolean isMachineNameFieldEditable() {
        // The form virtualizes: scroll Name back into view before reading its enabled state.
        scrollFormTo("Machine Name");
        // The Add, Edit and View screens all give the field the same id; only "enabled" differs.
        WebElement el = elementUtils.waitForFirst(NAME_INPUT, 10);
        try {
            return el != null && el.isEnabled();
        } catch (Exception stale) { return false; }
    }

    /** Whether the last edit attempt raised the soft keyboard — set by {@link #tryToEditMachineName}. */
    protected boolean editAttemptOpenedKeyboard;

    /** The Machine Name currently shown, polled because the View body paints after the header. */
    public String getMachineNameValue() {
        // The Name field sits at the top of the form; back from the Control Plan the form is scrolled down and the
        // field has left the tree (2026-11-10), so bring the top back before reading it
        if (!elementUtils.isPresent(NAME_ANY)) scrollToTopByGesture();
        WebElement field = elementUtils.waitForFirst(NAME_ANY, 15);
        try { return field != null ? field.getText() : ""; } catch (Exception e) { return ""; }
    }

    public String getLocationValue() {
        WebElement field = elementUtils.firstOrNull(LOCATION_ANY);
        try { return field != null ? field.getText() : ""; } catch (Exception e) { return ""; }
    }

    public String getMachineCodeValue() {
        WebElement field = elementUtils.firstOrNull(CODE_ANY);
        try { return field != null ? field.getText() : ""; } catch (Exception e) { return ""; }
    }

    /** True when the field's shown text matches what was typed (tolerates a leading space and a length cap). */
    public boolean fieldRetains(String shown, String typed) {
        if (shown == null || typed == null) return false;
        String s = shown.trim();
        String t = typed.trim();
        if (s.isEmpty() || t.isEmpty()) return false;
        return s.contains(t) || t.contains(s);
    }

    // ═══════════════════════════════════════════════════════════
    //  DROPDOWNS — open + read current value
    // ═══════════════════════════════════════════════════════════

    public boolean isBrandDropdownVisible()   { return elementUtils.isPresent(BRAND_DROPDOWN); }
    public boolean isTypeDropdownVisible()     { return elementUtils.isPresent(TYPE_DROPDOWN); }
    public boolean isLicenseDropdownVisible()  { return elementUtils.isPresent(LICENSE_DROPDOWN); }
    public boolean isIotDropdownVisible()      { return elementUtils.isPresent(IOT_DROPDOWN); }

    public void openBrandDropdown()   { tapDropdown(BRAND_DROPDOWN); }
    public void openTypeDropdown()    { tapDropdown(TYPE_DROPDOWN); }
    public void openLicenseDropdown() { tapDropdown(LICENSE_DROPDOWN); }
    public void openIotDropdown()     { tapDropdown(IOT_DROPDOWN); }

    protected void tapDropdown(By locator) {
        // The four dropdowns sit near the TOP of the form and virtualize out once we scroll past them.
        if (!elementUtils.isPresent(locator)) {
            // After the shift step they are one or two swipes up, not at the top — sweep up to them first.
            if (!sweepUpTo(locator, 4)) scrollToTopByGesture();
        }
        WebElement el = elementUtils.waitForFirst(locator, 8);
        if (el == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "The dropdown is not on the form, so its picker was never opened");
        }
        try { el.click(); } catch (Exception e) { tapCenter(el); }
    }

    /** Reads the selected value from a "<Label>\n<value>" content-desc (returns "None" until chosen). */
    protected String dropdownValue(By locator) {
        WebElement el = elementUtils.firstOrNull(locator);
        if (el == null) return "";
        try {
            String cd = el.getAttribute("content-desc");
            if (cd == null) return "";
            int nl = cd.indexOf('\n');
            return nl >= 0 ? cd.substring(nl + 1).trim() : "";
        } catch (Exception e) { return ""; }
    }

    public String getBrandValue()   { return dropdownValue(BRAND_DROPDOWN); }
    public String getTypeValue()    { return dropdownValue(TYPE_DROPDOWN); }
    public String getIotValue()     { return dropdownValue(IOT_DROPDOWN); }

    /**
     * Popup-menu option picker (License/Brand/Type/IoT all open a "Popup menu").
     * Options render as Buttons whose content-desc IS the label; a "Dismiss" overlay closes the menu.
     */
    protected By dropdownOption(String value) {
        return utilities.Locators.classWithDescription("android.widget.Button", value);
    }

    /** True when a popup-menu option with the given label shows. The list paints a moment after the
     *  tap (1.0.25: a one-time look right after opening the License list found nothing), so this
     *  waits for it as selectLicenseType does; an option already there answers at once. */
    public boolean isDropdownOptionVisible(String value) {
        return elementUtils.waitForPresence(dropdownOption(value), 8);
    }

    /** Clicks a popup-menu option by its exact label. */
    /**
     * Clicks a control that MUST be on screen, failing here rather than leaving the scenario to
     * discover several steps later that nothing happened.
     */
    protected void clickRequired(By locator, String what, int timeoutSecs) {
        WebElement el = elementUtils.waitForFirst(locator, timeoutSecs);
        if (el == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    what + " is not on screen, so it was never clicked");
        }
        try { el.click(); } catch (Exception e) { tapCenter(el); }
    }

    /**
     * The rapid "+" burst the "opens only one sheet" scenarios perform.
     * Only the FIRST click is required: the sheet it opens covers the popup and removes the "+"
     * from the accessibility tree, so the follow-up clicks are MEANT to find nothing.
     */
    protected void clickAddButtonRapidly(By addButton, String what) {
        clickRequired(addButton, what, 10);
        for (int i = 0; i < 2; i++) {
            WebElement btn = elementUtils.firstOrNull(addButton);
            if (btn == null) return;                 // the sheet is up, as it should be
            try { btn.click(); } catch (Exception e) { tapCenter(btn); }
        }
    }

    /** As {@link #clickRequired}, for the Flutter controls that ignore .click() without throwing. */
    protected void tapRequired(By locator, String what, int timeoutSecs) {
        WebElement el = elementUtils.waitForFirst(locator, timeoutSecs);
        if (el == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    what + " is not on screen, so it was never tapped");
        }
        tapCenter(el);
    }

    public void selectDropdownOption(String value) {
        clickRequired(dropdownOption(value), "Popup-menu option \"" + value + "\"", 8);
    }

    /** Dismisses an open popup menu via the full-screen "Dismiss" overlay. */
    public void dismissPopupMenu() {
        WebElement d = elementUtils.firstOrNull(Locators.SCRIM_DISMISS);
        if (d != null) { try { d.click(); } catch (Exception ignored) { /* already closed */ } }
    }

    /** Opens the License dropdown and selects one of: Production / Monitor / Maintenance. */
    public void selectLicenseType(String value) {
        selectedLicense = value;
        openLicenseDropdown();
        elementUtils.waitForPresence(dropdownOption(value), 8);
        selectDropdownOption(value);
    }

    public boolean isLicenseSelected(String value) {
        return waitForContentDescContains(LICENSE_DROPDOWN, value, 6);
    }

    /** Polls up to {@code timeoutSecs} for {@code locator} to expose a content-desc containing {@code value}. */
    protected boolean waitForContentDescContains(By locator, String value, int timeoutSecs) {
        return elementUtils.waitUntil("CONTENT-DESC " + locator, timeoutSecs, d -> {
            List<WebElement> els = d.findElements(locator);
            if (els.isEmpty()) return null;
            String cd = els.get(0).getAttribute("content-desc");
            return (cd != null && cd.contains(value)) ? Boolean.TRUE : null;
        }) != null;
    }

    /**
     * Picks a RANDOM real option in an open "Popup menu", broadening coverage across runs.
     * Option Buttons carry a plain content-desc; triggers carry "Label
value", and None/Submit/Dismiss are skipped.
     */
    public void selectRandomDropdownOption() {
        elementUtils.disableImplicitWait();
        try {
            List<WebElement> options = new java.util.ArrayList<>();
            for (WebElement b : driver.findElements(By.className("android.widget.Button"))) {
                String cd;
                try { cd = b.getAttribute("content-desc"); } catch (Exception e) { continue; }
                if (cd == null || cd.trim().isEmpty()) continue;
                if (cd.contains("\n")) continue;                       // a dropdown trigger (Label\nvalue)
                if (cd.equals("Submit") || cd.equals("Dismiss")) continue;
                if (cd.equals("None")) continue;                       // the empty/default option — skip it
                if (cd.startsWith("Machine ") || cd.startsWith("IoT ") || cd.startsWith("Add ")) continue;
                options.add(b);
            }
            if (options.isEmpty()) return;
            WebElement choice = options.get(new java.util.Random().nextInt(options.size()));
            try { choice.click(); } catch (Exception e) { tapCenter(choice); }
        } finally { elementUtils.restoreImplicitWait(); }
    }

    public void selectMachineBrand()    { openBrandDropdown(); waitForPopupOption(); selectRandomDropdownOption(); }
    public void selectMachineType()     { openTypeDropdown();  waitForPopupOption(); selectRandomDropdownOption(); }
    public void selectIotDeviceType()   { openIotDropdown();   waitForPopupOption(); selectRandomDropdownOption(); }

    protected void waitForPopupOption() {
        elementUtils.waitForPresence(Locators.SCRIM_DISMISS, 6);
    }

    protected boolean hasChosenValue(By locator) {
        // Poll: the dropdown's content-desc updates asynchronously after an option is picked.
        return elementUtils.waitUntilTrue("CHOSEN VALUE " + locator, 6, () -> {
            String v = dropdownValue(locator);
            return v != null && !v.isEmpty() && !"None".equalsIgnoreCase(v);
        });
    }
    public boolean isBrandSelected() { return hasChosenValue(BRAND_DROPDOWN); }
    public boolean isTypeSelected()  { return hasChosenValue(TYPE_DROPDOWN); }
    public boolean isIotSelected()   { return hasChosenValue(IOT_DROPDOWN); }

    // ═══════════════════════════════════════════════════════════
    //  ADD SHIFT — label, "+" and the Select Shifts bottom sheet
    // ═══════════════════════════════════════════════════════════

    public boolean isAddShiftSectionVisible() { return elementUtils.isPresent(ADD_SHIFT_LABEL); }

    public void clickAddShiftButton() {
        invalidateChipCount();
        for (int attempt = 1; attempt <= 2; attempt++) {
            // The whole shift workflow happens here, so only scroll when the "+" is off screen.
            if (!elementUtils.isPresent(utilities.Locators.id("addMachine_addShiftBtn"))) {
                scrollAddShiftIntoView();
            }
            WebElement plus = elementUtils.firstOrNull(utilities.Locators.id("addMachine_addShiftBtn"));
            if (plus == null) plus = elementUtils.firstOrNull(ADD_SHIFT_BTN);
            if (plus != null) {
                tapCenter(plus);
            } else {
                WebElement label = elementUtils.waitForFirst(ADD_SHIFT_LABEL, 8);
                if (label == null) {
                    throw new org.openqa.selenium.NoSuchElementException(
                            "Neither the Add Shift \"+\" button nor its label is on the form, so "
                            + "no shift can be added. On screen: " + visibleMessages());
                }
                try {
                    Rectangle r = label.getRect();
                    int width = driver.manage().window().getSize().getWidth();
                    tapAt(width - 60, r.y + r.height / 2);   // "+" sits at the row's right edge
                } catch (Exception rebuilt) { /* retry below */ }
            }
            if (elementUtils.waitForPresence(SHIFT_SHEET, 8)) return;
            System.out.println("[Machine] Add Shift '+' tap " + attempt + " did not open the sheet");
        }
        throw new IllegalStateException(
                "The Select Shifts sheet did not open after two taps on the Add Shift \"+\". "
                + "Returning quietly here would let the next step read the FORM and report a "
                + "shift problem that never happened. On screen: " + visibleMessages());
    }

    /** Scrolls the form until the "Add Shift" row is visible. Gesture-based: UiScrollable crashes UiAutomator2. */
    protected void scrollAddShiftIntoView() {
        scrollFormTo("Add Shift");
    }

    // ── Select Shifts bottom sheet ──

    public boolean isSelectShiftsSheetDisplayed() { return elementUtils.waitForPresence(SHIFT_SHEET, 8); }

    public void searchShiftInSheet(String text) {
        WebElement f = elementUtils.waitForFirst(SHIFT_SHEET_SEARCH, 6);
        if (f == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "No search field in the Select Shifts sheet, so \"" + text + "\" was never "
                    + "typed - a filter assertion after this would be judging an UNFILTERED list.");
        }
        keyboardUtils.clearField(f);
        try {
            f.sendKeys(text);
        } catch (Exception typingFailed) {
            throw new IllegalStateException(
                    "Could not type \"" + text + "\" into the Select Shifts search field: "
                    + typingFailed.getMessage(), typingFailed);
        }
        // Put the keyboard away: it covers the sheet's rows and its Submit button.
        keyboardUtils.dismissKeyboardWithoutBack();
    }

    public void clickSelectAllShifts() { elementUtils.clickWhenFoundByAccessibility("Select All", 6); }

    public int getShiftRowCount() {
        elementUtils.disableImplicitWait();
        try { return driver.findElements(SHIFT_ROWS).size(); }
        finally { elementUtils.restoreImplicitWait(); }
    }

    /** Labels of the shift rows rendered in the Select Shifts sheet — proves a search actually filtered. */
    public java.util.List<String> getShiftRowLabels() {
        elementUtils.disableImplicitWait();
        java.util.List<String> labels = new java.util.ArrayList<>();
        try {
            for (WebElement row : driver.findElements(SHIFT_ROWS)) {
                try {
                    String desc = row.getAttribute("content-desc");
                    if (desc != null && !desc.isBlank()) labels.add(desc);
                } catch (Exception stale) { /* row scrolled away mid-read */ }
            }
        } finally { elementUtils.restoreImplicitWait(); }
        return labels;
    }

    /** Taps the Nth shift row (names are often duplicate, so selection is by index). */
    public void selectShiftByIndex(int index) {
        elementUtils.disableImplicitWait();
        try {
            List<WebElement> rows = driver.findElements(SHIFT_ROWS);
            if (index >= 0 && index < rows.size()) {
                try { rows.get(index).click(); } catch (Exception e) { tapCenter(rows.get(index)); }
            }
        } finally { elementUtils.restoreImplicitWait(); }
    }

    /** Selects the first {@code count} shifts in the sheet. */
    public void selectShifts(int count) {
        for (int i = 0; i < count; i++) selectShiftByIndex(i);
    }

    /** Counts checked shift rows. There is no "N selected" text; state lives on each row's CheckBox @checked. */
    public int getSelectedShiftCount() {
        elementUtils.disableImplicitWait();
        try {
                // A nested-predicate xpath is the query shape that wedges UiAutomator2; use the child selector.
            return driver.findElements(SHEET_CHECKED).size();
        } finally { elementUtils.restoreImplicitWait(); }
    }

    public void submitShiftSheet() {
        WebElement b = elementUtils.waitForFirst(SHIFT_SHEET_SUBMIT, 8);
        if (b == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "The Select Shifts sheet has no Submit button on screen, so no shift was added");
        }
        try { b.click(); } catch (Exception e) { tapCenter(b); }
        // The sheet's search box holds focus, so the keyboard is still up when the sheet closes — and the
        // accessibility tree stops at the keyboard, hiding the chips the sheet has just added.
        keyboardUtils.dismissKeyboardWithoutBack();
    }

    /** Dismisses the Select Shifts sheet by tapping the scrim above it, falling back to the "Dismiss" overlay. */
    public void dismissShiftSheet() {
        WebElement d = elementUtils.firstOrNull(Locators.SCRIM_DISMISS);
        if (d != null) { try { d.click(); } catch (Exception ignored) { /* try outside tap next */ } }
        if (elementUtils.isPresent(SHIFT_SHEET)) {
            int w = driver.manage().window().getSize().getWidth();
            int h = driver.manage().window().getSize().getHeight();
                // The scrim sits between the AppBar (~0.10h) and the sheet top (~0.41h); 0.08h hits the AppBar.
            tapAt(w / 2, (int) (h * 0.25));
        }
        elementUtils.waitForAbsence(SHIFT_SHEET, 5);
    }

    /** Number of shift chips currently added to the form. */
    public int getShiftChipCount() {
        // The shift step already counted them on screen — reuse that rather than traversing the form again.
        if (verifiedChipCount != null) return verifiedChipCount;
        int here = collectChipRanges(false).size();
        if (here > 0) return here;
        return collectChipRanges(true).size();
    }



    /** Parses each added shift chip's time range (minutes-from-midnight) from its content-desc. */
    protected java.util.List<int[]> readShiftChipRanges() {
        java.util.List<int[]> ranges = new java.util.ArrayList<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement chip : driver.findElements(SHIFT_CHIPS)) {
                try {
                    String cd = chip.getAttribute("content-desc");
                    if (cd == null) continue;
                    java.util.regex.Matcher m = java.util.regex.Pattern
                            .compile("(\\d{1,2}):(\\d{2})\\s*To\\s*(\\d{1,2}):(\\d{2})").matcher(cd);
                    if (m.find()) {
                        int start = Integer.parseInt(m.group(1)) * 60 + Integer.parseInt(m.group(2));
                        int end   = Integer.parseInt(m.group(3)) * 60 + Integer.parseInt(m.group(4));
                        ranges.add(new int[]{start, end});
                    }
                } catch (Exception ignored) { /* stale chip — skip */ }
            }
        } finally { elementUtils.restoreImplicitWait(); }
        return ranges;
    }

    /** True if any two added shift chips overlap in time (touching endpoints are NOT an overlap). */
    public boolean addedShiftsOverlap() {
        java.util.List<int[]> r = readShiftChipRanges();
        for (int i = 0; i < r.size(); i++) {
            for (int j = i + 1; j < r.size(); j++) {
                if (Math.max(r.get(i)[0], r.get(j)[0]) < Math.min(r.get(i)[1], r.get(j)[1])) return true;
            }
        }
        return false;
    }

    /** Deletes the shift chip at the given position via its trash icon (clickable child ImageView). */
    public void deleteShiftChipAt(int index) {
        // Drop the cached count: it is stale the moment a chip goes.
        invalidateChipCount();
        elementUtils.disableImplicitWait();
        try {
            java.util.List<WebElement> chips = driver.findElements(SHIFT_CHIPS);
            if (index < 0 || index >= chips.size()) return;
            java.util.List<WebElement> trash = chips.get(index).findElements(AppiumBy.xpath(".//android.widget.ImageView"));
            if (!trash.isEmpty()) { try { trash.get(0).click(); } catch (Exception e) { tapCenter(trash.get(0)); } }
        } finally { elementUtils.restoreImplicitWait(); }
    }


    /**
     * Adds {@code count} mutually NON-overlapping shifts that together cover the whole day.
     * Shift rows expose only the name, so the times are read from the form chips after ticking.
     */
    public void addNonOverlappingShifts(int count) {
        // Prove we are on the shift section BEFORE opening the sheet: an open sheet hides the label.
        scrollAddShiftIntoView();
        org.testng.Assert.assertTrue(isAddShiftSectionVisible(),
                "The Add Shift section is not on the form after scrolling to it");

        clickAddShiftButton();
        org.testng.Assert.assertTrue(isSelectShiftsSheetDisplayed(),
                "The Select Shifts sheet did not open from the Add Shift \"+\" button");
        // A valid set cannot be chosen up front: tick a batch, read the ranges the chips reveal, then
        // keep a covering non-overlapping subset. The app caps a machine at 4 shifts per round.
        if (knownGoodShiftNames.size() == count && tickKnownGoodShifts()) {
            submitShiftSheet();
            elementUtils.waitForAbsence(SHIFT_SHEET, 8);
            finishShiftSelection(count);
            return;
        }
        // One search beats eight batches: the tenant keeps a prefix-named pair that covers the day exactly.
        if (selectShiftsByPrefix(count)) {
            finishShiftSelection(count);
            return;
        }
        shiftsAlreadyTried.clear();
        java.util.LinkedHashMap<String, int[]> lastSeen = new java.util.LinkedHashMap<>();
        // Eight batches. Each scrolls past every shift already tried, and a gesture storm crashes UiAutomator2.
        for (int offset = 0; offset < 32; offset += MAX_SHIFTS_PER_MACHINE) {
            if (offset > 0) {
                clickAddShiftButton();
                org.testng.Assert.assertTrue(isSelectShiftsSheetDisplayed(),
                        "The Select Shifts sheet did not reopen to try the next batch of shifts");
            }
            int ticked = tickShiftBatch(offset, MAX_SHIFTS_PER_MACHINE);
            if (ticked == 0) break;                       // walked past the end of the list
            submitShiftSheet();
            elementUtils.waitForAbsence(SHIFT_SHEET, 8);

            java.util.LinkedHashMap<String, int[]> chips = collectChipRanges(false);
            if (chips.isEmpty()) chips = collectChipRanges(true);
            lastSeen.putAll(chips);

            // Judge against everything seen SO FAR: the winning pair is often split across batches.
            java.util.List<String> keep = bestCoveringSet(
                    new java.util.ArrayList<>(lastSeen.entrySet()), count);
            if (!keep.isEmpty()) {
                if (chips.keySet().containsAll(keep)) {
                    deleteChipsOtherThan(keep);           // already on the form — just prune
                } else {
                    deleteAllShiftChips();                // spread across batches — re-pick by name
                    clickAddShiftButton();
                    org.testng.Assert.assertTrue(isSelectShiftsSheetDisplayed(),
                            "The Select Shifts sheet did not reopen to re-pick the chosen shifts");
                    for (String id : keep) {
                        String name = chipNameById.get(id);
                        org.testng.Assert.assertNotNull(name,
                                "No sheet name was recorded for shift " + id + ", so it cannot be "
                                        + "re-selected");
                        org.testng.Assert.assertTrue(tickShiftRowByName(name),
                                "Shift \"" + name + "\" (" + id + ") was chosen but its row could "
                                        + "not be found in the sheet");
                    }
                    submitShiftSheet();
                    elementUtils.waitForAbsence(SHIFT_SHEET, 8);
                }
                finishShiftSelection(count);
                rememberGoodShifts(keep);
                return;
            }
            deleteAllShiftChips();                        // nothing yet — widen with the next batch
        }
        org.testng.Assert.fail("No " + count + " of the tenant's shifts cover 24h without "
                + "overlapping, so no machine can be created. Shifts tried: "
                + describeShifts(lastSeen));
    }

    /** The shift names that last covered the day, so later scenarios can skip the search. */
    protected static final java.util.List<String> knownGoodShiftNames =
            java.util.Collections.synchronizedList(new java.util.ArrayList<>());

    /** Records the pair that worked so later scenarios skip the search entirely. */
    protected void rememberGoodShifts(java.util.List<String> chosenIds) {
        java.util.List<String> names = new java.util.ArrayList<>();
        for (String id : chosenIds) {
            String name = chipNameById.get(id);
            if (name == null) return;                     // cannot re-find it later — do not cache
            names.add(name);
        }
        knownGoodShiftNames.clear();
        knownGoodShiftNames.addAll(names);
        System.out.println("[Machine] remembered a working shift set for this run: " + names);
    }

    /** Ticks the remembered shifts in the already-open sheet. False if any is no longer there. */
    protected boolean tickKnownGoodShifts() {
        java.util.List<String> names = new java.util.ArrayList<>(knownGoodShiftNames);
        for (String name : names) {
            if (!tickShiftRowByName(name)) {
                System.out.println("[Machine] remembered shift \"" + name + "\" is gone — searching again");
                knownGoodShiftNames.clear();
                return false;
            }
        }
        System.out.println("[Machine] reused the remembered shift set: " + names);
        return true;
    }

    /**
     * Ticks the prefix-named shifts and keeps them only if they really cover the day.
     * Returns false, leaving the form clean, so the caller can fall back to the batch walk.
     */
    protected boolean selectShiftsByPrefix(int count) {
        if (!elementUtils.isPresent(SHIFT_SHEET_SEARCH)) return false;
        searchShiftInSheet(SHIFT_PREFIX);

        int ticked = 0;
        elementUtils.disableImplicitWait();
        java.util.List<WebElement> rows;
        try { rows = driver.findElements(SHIFT_ROWS); }
        finally { elementUtils.restoreImplicitWait(); }
        for (WebElement row : rows) {
            if (ticked >= count) break;
            try {
                if (isShiftRowChecked(row)) { ticked++; continue; }
                try { row.click(); } catch (Exception e) { tapCenter(row); }
                ticked++;
            } catch (Exception stale) { /* row recycled mid-tick */ }
        }
        if (ticked < count) {
            System.out.println("[Machine] search \"" + SHIFT_PREFIX + "\" offered only " + ticked
                    + " shift(s) — falling back to the batch walk");
            return false;
        }

        submitShiftSheet();
        elementUtils.waitForAbsence(SHIFT_SHEET, 8);

        java.util.LinkedHashMap<String, int[]> chips = collectChipRanges(false);
        if (chips.isEmpty()) chips = collectChipRanges(true);
        int cover = minutesCoveredWithoutOverlap(new java.util.ArrayList<>(chips.entrySet()));
        if (chips.size() != count || cover < 0 || Math.abs(cover - MINUTES_IN_A_DAY) > count) {
            System.out.println("[Machine] the \"" + SHIFT_PREFIX + "\" shifts do not cover the day ("
                    + describeShifts(chips) + ", cover " + cover + ") — falling back to the walk");
            deleteAllShiftChips();
            return false;
        }
        System.out.println("[Machine] selected the \"" + SHIFT_PREFIX + "\" shifts: "
                + describeShifts(chips) + " covering " + cover + " min");
        return true;
    }

    /** Sheet rows already offered during THIS machine's shift selection. */
    protected final java.util.Set<String> shiftsAlreadyTried = new java.util.HashSet<>();

    protected int tickShiftBatch(int offset, int size) {
        java.util.LinkedHashSet<String> seenThisPass = new java.util.LinkedHashSet<>();
        int ticked = 0;
        for (int pass = 0; pass < 12 && ticked < size; pass++) {
            int before = seenThisPass.size();
            elementUtils.disableImplicitWait();
            java.util.List<WebElement> rows;
            try { rows = driver.findElements(SHIFT_ROWS); }
            finally { elementUtils.restoreImplicitWait(); }
            for (WebElement row : rows) {
                if (ticked >= size) break;
                String id;
                try { id = row.getAttribute("resource-id"); }
                catch (Exception stale) { continue; }
                if (id == null || id.isBlank() || !seenThisPass.add(id)) continue;
                    // Never offer the same shift twice: deleting a chip does not untick its sheet row.
                if (!shiftsAlreadyTried.add(id)) continue;
                if (isShiftRowChecked(row)) continue;
                try { row.click(); } catch (Exception e) { tapCenter(row); }
                ticked++;
            }
            if (ticked >= size) break;
            if (seenThisPass.size() == before && pass > 0) break;   // no new rows — end of the list
            scrollShiftSheetDown();
        }
        return ticked;
    }

    /** True when the row's CheckBox already reads checked, so tapping it would clear it. */
    protected boolean isShiftRowChecked(WebElement row) {
        try {
            for (WebElement box : row.findElements(AppiumBy.className("android.widget.CheckBox"))) {
                if ("true".equals(box.getAttribute("checked"))) return true;
            }
        } catch (Exception stale) { /* treat an unreadable row as unchecked */ }
        return false;
    }

    /** Ticks the sheet row whose visible name matches, scrolling until it is on screen. */
    protected boolean tickShiftRowByName(String name) {
        for (int pass = 0; pass < 15; pass++) {
            elementUtils.disableImplicitWait();
            java.util.List<WebElement> rows;
            try { rows = driver.findElements(SHIFT_ROWS); }
            finally { elementUtils.restoreImplicitWait(); }
            for (WebElement row : rows) {
                try {
                    String desc = row.getAttribute("content-desc");
                    if (desc == null) continue;
                        // EXACT name match only — a short name like "#b" is a substring of many others.
                    String rowName = desc.replace(System.lineSeparator(), " ").trim();
                    if (!rowName.equals(name)) continue;
                    if (isShiftRowChecked(row)) return true;      // already selected
                    try { row.click(); } catch (Exception e) { tapCenter(row); }
                    return true;
                } catch (Exception stale) { /* row recycled mid-read */ }
            }
            scrollShiftSheetDown();
        }
        return false;
    }

    /** Removes every chip whose id is not in {@code keep}, newest first so indexes stay valid. */
    protected void deleteChipsOtherThan(java.util.List<String> keep) {
        for (int guard = 0; guard < 8; guard++) {
            java.util.LinkedHashMap<String, int[]> chips = collectChipRanges(false);
            int victim = -1, i = 0;
            for (String id : chips.keySet()) {
                if (!keep.contains(id)) { victim = i; break; }
                i++;
            }
            if (victim < 0) return;
            deleteShiftChipAt(victim);
        }
    }

    /** Clears the form's shift chips so the next batch starts from nothing. */
    protected void deleteAllShiftChips() {
        for (int guard = 0; guard < 8; guard++) {
            int n = getShiftChipCount();
            if (n == 0) return;
            deleteShiftChipAt(0);
            if (getShiftChipCount() == n) return;           // not shrinking — stop rather than spin
        }
    }

    /** "SHA0392[00:00-12:00], SHA0450[10:00-19:00]" — for messages that must show the real data. */
    protected String describeShifts(java.util.Map<String, int[]> shifts) {
        StringBuilder sb = new StringBuilder();
        for (java.util.Map.Entry<String, int[]> e : shifts.entrySet()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(e.getKey()).append('[').append(clock(e.getValue()[0]))
              .append('-').append(clock(e.getValue()[1])).append(']');
        }
        return sb.length() == 0 ? "<none>" : sb.toString();
    }

    /**
     * Completes ALL the shift work while the form is still parked on the chips: counts them and
     * checks the kept shifts really do cover the day.
     */
    protected void finishShiftSelection(int expected) {
        java.util.LinkedHashMap<String, int[]> chips = lastChipRead;
        lastChipRead = null;
        if (chips == null || chips.isEmpty()) chips = collectChipRanges(false);
        if (chips.isEmpty()) chips = collectChipRanges(true);
        verifiedChipCount = chips.size();

        java.util.List<java.util.Map.Entry<String, int[]>> onForm =
                new java.util.ArrayList<>(chips.entrySet());
        int cover = minutesCoveredWithoutOverlap(onForm);
        System.out.println("[Machine] shifts on the form: " + chips.size() + " of " + expected
                + ", covering " + cover + " of " + MINUTES_IN_A_DAY + " min " + chips.keySet());

        // Assert here, while the chips are on screen: a wrong count makes every later step meaningless.
        org.testng.Assert.assertEquals(chips.size(), expected,
                "Wrong number of shift chips on the Add New Machine form after selecting shifts"
                        + " — chips: " + chips.keySet());
        // -1 means two chips own the same minute. The app refuses that and draws the error above the fold.
        org.testng.Assert.assertTrue(cover >= 0,
                "Two of the selected shifts overlap, which the app will not save (chips: "
                        + chips.keySet() + ")");
        // One minute of slack per shift: times show to the minute, so a covering pair reads 1438-1440.
        org.testng.Assert.assertTrue(Math.abs(cover - MINUTES_IN_A_DAY) <= chips.size(),
                "The selected shifts do not cover a full 24 hours — they cover " + cover
                        + " of " + MINUTES_IN_A_DAY + " minutes (chips: " + chips.keySet() + ")");
    }

    /** What the shift step verified, so the assertion does not have to re-read the form. */
    protected Integer verifiedChipCount;

    /** The chip map the prune finished on, so the verification does not re-read the same form. */
    protected java.util.LinkedHashMap<String, int[]> lastChipRead;

    /** Anything that changes the shift list makes the verified count stale. */
    protected void invalidateChipCount() { verifiedChipCount = null; }

    /** Minutes of the day the picked chips cover, or -1 when any two of them own the same minute. */
    protected int minutesCoveredWithoutOverlap(
            java.util.List<java.util.Map.Entry<String, int[]>> pick) {
        boolean[] owned = new boolean[MINUTES_IN_A_DAY];
        int covered = 0;
        for (java.util.Map.Entry<String, int[]> e : pick) {
            int[] range = e.getValue();
            int span = shiftMinutes(range);
            for (int i = 0; i < span; i++) {
                int minute = ((range[0] + i) % MINUTES_IN_A_DAY + MINUTES_IN_A_DAY) % MINUTES_IN_A_DAY;
                if (owned[minute]) return -1;
                owned[minute] = true;
                covered++;
            }
        }
        return covered;
    }

    protected java.util.List<String> bestCoveringSet(
            java.util.List<java.util.Map.Entry<String, int[]>> entries, int count) {
        java.util.List<String> widest = new java.util.ArrayList<>();
        int widestCover = -1;
        java.util.List<String> best = new java.util.ArrayList<>();
        int bestMiss = Integer.MAX_VALUE, bestCover = -1;
        int n = entries.size();
        // A handful of chips at most, so every combination can simply be tried.
        for (int mask = 0; mask < (1 << n); mask++) {
            if (Integer.bitCount(mask) != count) continue;
            java.util.List<java.util.Map.Entry<String, int[]>> pick = new java.util.ArrayList<>();
            for (int i = 0; i < n; i++) if ((mask & (1 << i)) != 0) pick.add(entries.get(i));

            // Minute-by-minute, not a sum: a sum cannot tell "covers the day" from "double-books noon".
            int cover = minutesCoveredWithoutOverlap(pick);
            if (cover < 0) continue;            // two of these shifts own the same minute

            // One minute of slack per shift: "16:59" really runs to 16:59:59, which the label cannot show.
            int miss = Math.abs(cover - MINUTES_IN_A_DAY);
            if (miss <= count && miss < bestMiss) {
                bestMiss = miss;
                best = new java.util.ArrayList<>();
                for (java.util.Map.Entry<String, int[]> e : pick) best.add(e.getKey());
                bestCover = cover;
                if (miss == 0) break;                     // an exact cover cannot be improved on
            }
            if (cover > widestCover) {
                widestCover = cover;
                widest = new java.util.ArrayList<>();
                for (java.util.Map.Entry<String, int[]> e : pick) widest.add(e.getKey());
            }
        }
        // No combination works. Return empty rather than an overlapping set that Submit would reject.
        if (!best.isEmpty()) {
            System.out.println("[Machine] shifts covering a full day (" + bestCover + " min): " + best);
            return best;
        }
        StringBuilder seen = new StringBuilder();
        for (java.util.Map.Entry<String, int[]> e : entries) {
            if (seen.length() > 0) seen.append(", ");
            seen.append(e.getKey()).append('[').append(clock(e.getValue()[0]))
                .append("-").append(clock(e.getValue()[1])).append(']');
        }
        System.out.println("[Machine] no " + count + " of these chips cover 24h without "
                + "overlapping — " + (widestCover < 0
                        ? "every combination overlaps"
                        : "the best non-overlapping set covered " + widestCover + " of "
                          + MINUTES_IN_A_DAY + " min " + widest)
                + ". Chips on the form: " + seen + ". Asking for another shift.");
        // MUTABLE: callers add to whatever comes back, and Collections.emptyList() throws there.
        return new java.util.ArrayList<>();
    }

    /** Formats a minute-of-day as "HH:MM". */
    protected String clock(int minuteOfDay) {
        int m = ((minuteOfDay % MINUTES_IN_A_DAY) + MINUTES_IN_A_DAY) % MINUTES_IN_A_DAY;
        return String.format("%02d:%02d", m / 60, m % 60);
    }

    protected int shiftMinutes(int[] range) {
        int span = ((range[1] - range[0]) % MINUTES_IN_A_DAY + MINUTES_IN_A_DAY) % MINUTES_IN_A_DAY;
        return span == 0 ? MINUTES_IN_A_DAY : span + 1;
    }

    /** Shift NAME for each chip id last read — a sheet row shows only the name. */
    protected final java.util.Map<String, String> chipNameById = new java.util.HashMap<>();

    /**
     * The name segment of a chip's content-desc, which reads like "#/# SHA0392/#b/00:00 To 12:00".
     * Taking the text between the id and the time span avoids depending on the app's separators.
     */
    protected String shiftNameFrom(String chipDesc, String id, String timeSpan) {
        int afterId = chipDesc.indexOf(id);
        int beforeTime = chipDesc.indexOf(timeSpan);
        if (afterId < 0 || beforeTime <= afterId + id.length()) return null;
        String middle = chipDesc.substring(afterId + id.length(), beforeTime);
        middle = middle.replace(System.lineSeparator(), " ").replace('\n', ' ').trim();
        while (middle.startsWith("/")) middle = middle.substring(1).trim();
        while (middle.endsWith("/")) middle = middle.substring(0, middle.length() - 1).trim();
        return middle.isEmpty() ? null : middle;
    }

    protected java.util.LinkedHashMap<String, int[]> collectChipRanges() {
        return collectChipRanges(true);
    }

    /**
     * Reads every shift chip and its time range.
     * {@code reposition} is false when the caller is already parked on the chips.
     */
    protected java.util.LinkedHashMap<String, int[]> collectChipRanges(boolean reposition) {
        // Chips below an open keyboard are ABSENT from the accessibility tree, not merely off screen.
        keyboardUtils.dismissKeyboardWithoutBack();
        java.util.LinkedHashMap<String, int[]> map = new java.util.LinkedHashMap<>();
        // Reposition only when the chips are not already in front of us: the trip costs a sweep down,
        // a fling to the top and a sweep back.
        if (reposition && !elementUtils.isPresent(SHIFT_CHIPS)) scrollFormTo("Add Shift");
        int scrolled = 0;
        java.util.regex.Pattern idP = java.util.regex.Pattern.compile("#\\s*([A-Za-z0-9]+)");
        java.util.regex.Pattern tP  = java.util.regex.Pattern.compile("(\\d{1,2}):(\\d{2})\\s*To\\s*(\\d{1,2}):(\\d{2})");
        for (int pass = 0; pass < 8; pass++) {
            int before = map.size();
            elementUtils.disableImplicitWait();
            try {
                for (WebElement c : driver.findElements(SHIFT_CHIPS)) {
                    try {
                        String cd = c.getAttribute("content-desc");
                        if (cd == null) continue;
                        java.util.regex.Matcher im = idP.matcher(cd);
                        java.util.regex.Matcher tm = tP.matcher(cd);
                        if (im.find() && tm.find()) {
                            int s = Integer.parseInt(tm.group(1)) * 60 + Integer.parseInt(tm.group(2));
                            int e = Integer.parseInt(tm.group(3)) * 60 + Integer.parseInt(tm.group(4));
                            // A night shift crosses midnight (20:00 To 07:59), so its end minute is
                            // smaller than its start; roll it forward a day before comparing.
                            if (e <= s) e += 24 * 60;
                            map.put(im.group(1), new int[]{s, e});
                            // The middle segment of the chip is the shift NAME — all a sheet row shows.
                            String name = shiftNameFrom(cd, im.group(1), tm.group(0));
                            if (name != null) chipNameById.put(im.group(1), name);
                        }
                    } catch (Exception ignored) { /* stale chip */ }
                }
            } finally { elementUtils.restoreImplicitWait(); }
            // Stop without scrolling once nothing more can be there: four chips is the app's maximum,
            // and a pass that added none means the chips below are already read.
            if (map.size() >= MAX_SHIFTS_PER_MACHINE) break;
            if (map.size() == before && pass > 0) break;

            String was = formPositionFingerprint();
            scrollFormDownStep();
            // A scroll that moved nothing means the form is at its end, and must not be counted back.
            if (!formMoved(was, formPositionFingerprint())) break;
            scrolled++;
        }
        // Come back only until the chips are in view, NOT all the way to where the scan began:
        // the full distance lands on the "Add Shift" label, which sits ABOVE the chips.
        for (int i = 0; i < scrolled; i++) {
            if (elementUtils.isPresent(SHIFT_CHIPS)) break;
            scrollFormUpStep();
        }
        return map;
    }

    /**
     * Scrolls the form to the chip with the given "# <id>" and clicks its trash icon.
     * Tries where the form already stands first: pruning deletes several chips in a row.
     */
    protected void deleteChipBySha(String id) {
        invalidateChipCount();
        By chipBy = utilities.Locators.descriptionMatching("(?s).*" + id + ".* To .*");
        if (deleteChipIfOnScreen(chipBy)) return;
        // Look UP first: the chips sit just above wherever reading them left the form.
        for (int up = 0; up < 4; up++) {
            scrollFormUpStep();
            if (deleteChipIfOnScreen(chipBy)) return;
        }
        scrollFormTo("Add Shift");
        for (int pass = 0; pass < 6; pass++) {
            if (deleteChipIfOnScreen(chipBy)) return;
            scrollFormDownStep();
        }
    }

    /** Taps a chip's trash icon if the chip is rendered right now. */
    protected boolean deleteChipIfOnScreen(By chipBy) {
        WebElement chip = elementUtils.firstOrNull(chipBy);
        if (chip == null) return false;
        try {
            java.util.List<WebElement> trash = chip.findElements(AppiumBy.xpath(".//android.widget.ImageView"));
            if (trash.isEmpty()) return false;
            try { trash.get(0).click(); } catch (Exception e) { tapCenter(trash.get(0)); }
            return true;
        } catch (Exception stale) {
            return false;
        }
    }

    /** Scrolls the open Select Shifts sheet to surface shifts further down the list. */
    protected void scrollShiftSheetDown() {
        try {
            int w = driver.manage().window().getSize().getWidth();
            int h = driver.manage().window().getSize().getHeight();
            swipeDurationColumn(w / 2, (int) (h * 0.78), (int) (h * 0.40), 450);
        } catch (Exception ignored) { /* best-effort */ }
    }


    /** Selects the shift row at {@code index} (re-found per click to avoid stale refs after re-render). */
    protected void selectShiftAtIndex(int index) {
        elementUtils.disableImplicitWait();
        try {
            java.util.List<WebElement> rows = driver.findElements(SHIFT_ROWS);
            if (index >= 0 && index < rows.size()) {
                try { rows.get(index).click(); } catch (Exception e) { tapCenter(rows.get(index)); }
            }
        } finally { elementUtils.restoreImplicitWait(); }
    }

    /** Selects the first {@code n} shift rows by index, for the count-validation steps (1 = too few, 5 = too many). */
    public void selectShiftsForValidation(int n) {
        for (int i = 0; i < n; i++) selectShiftAtIndex(i);
    }

    public boolean isInvalidShiftSelectionAlertDisplayed() {
        return elementUtils.waitForPresence(SHIFT_INVALID_ALERT, 6);
    }

    // ═══════════════════════════════════════════════════════════
    //  LICENSE-SPECIFIC FORM FIELDS (Production / Monitor)
    //  Generic helpers keyed by visible label; the Add/Edit form virtualizes, so scroll-to-find first.
    // ═══════════════════════════════════════════════════════════

    /**
     * Thorough label locator — matches a caption held as content-desc OR as a field hint.
     * A whole-tree xpath, so it must NOT be used inside a scroll loop; {@link #formLabelFast} is.
     */
    protected By formLabel(String label) {
        return AppiumBy.xpath("//*[starts-with(@content-desc,\"" + label + "\") or contains(@hint,\"" + label + "\")]");
    }

    /**
     * Cheap native locator for the same caption, for use between scroll steps.
     * Polling {@link #formLabel} after every drag is the heavy-query pattern that crashes UiAutomator2.
     */
    protected By formLabelFast(String label) {
        return AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionStartsWith(\"" + label + "\")");
    }

    /** Scrolls the form until the given locator is rendered. */
    protected void scrollFormToLocator(By by) {
        scrollFormToBy(by);   // already a specific locator — no label lookup needed
    }

    /** Puts the keyboard away before a drag, so the gesture cannot swipe-type into a field. */
    protected void ensureKeyboardIsNotUnderTheGesture() {
        keyboardUtils.dismissKeyboardWithoutBack();
    }

    protected void scrollToTopByGesture() {
        ensureKeyboardIsNotUnderTheGesture();
        for (int i = 0; i < 10; i++) {
            if (elementUtils.isPresent(NAME_INPUT)) return;
            scrollFormUpStep();
        }
    }

    /** One coarse scroll step down the form. */
    protected void scrollFormHalfScreen() {
        scrollFormDownStep();
    }

    /**
     * One scroll step down the form.
     * A raw drag, NOT "mobile: scrollGesture": the scroll gesture does nothing at all on this form.
     */

    protected void scrollFormDownStep() {
        org.openqa.selenium.Dimension size = viewport();
        int x = size.getWidth() / 2;
        // About a third of a screen, starting ABOVE the pinned Submit (y~1397 here) — a drag that
        // begins lower lands on the button and the form does not move. W3C (~0.7 s, exact distance):
        // mobile: dragGesture cost ~3 s a step and every switch / wheel / visibility check pays several.
        formDrag(x, (int) (size.getHeight() * 0.78), (int) (size.getHeight() * 0.45));
    }

    /** Finger down, glide 300 ms, rest 60 ms (no fling), up. */
    protected void formDrag(int x, int fromY, int toY) {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence drag = new Sequence(finger, 0);
        drag.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, fromY));
        drag.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        drag.addAction(finger.createPointerMove(Duration.ofMillis(300), PointerInput.Origin.viewport(), x, toY));
        drag.addAction(new org.openqa.selenium.interactions.Pause(finger, Duration.ofMillis(60)));
        drag.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(drag));
    }

    /** One scroll step back UP the form, clear of the status bar so it cannot pull the shade down. */
    protected void scrollFormUpStep() {
        org.openqa.selenium.Dimension size = viewport();
        int x = size.getWidth() / 2;
        // Same size as the downward step, starting well clear of the status bar.
        formDrag(x, (int) (size.getHeight() * 0.45), (int) (size.getHeight() * 0.78));
    }

    /** The screen size, asked for once per session instead of once per gesture. */
    /** Height to stay clear of at the bottom, read from the device's navigation bar. */
    protected int navBarAllowance() {
        try {
            Object bars = driver.getSystemBars().get("navigationBar");
            if (bars instanceof java.util.Map) {
                Object h = ((java.util.Map<?, ?>) bars).get("height");
                if (h instanceof Number && ((Number) h).intValue() > 0) return ((Number) h).intValue();
            }
        } catch (Exception deviceDidNotSay) { /* fall back to a proportion */ }
        return (int) (viewport().getHeight() * 0.075);
    }


    protected org.openqa.selenium.Dimension viewport() {
        if (cachedViewport == null) cachedViewport = driver.manage().window().getSize();
        return cachedViewport;
    }

    protected org.openqa.selenium.Dimension cachedViewport;

    protected void scrollFormTo(String label) {
        By fast = formLabelFast(label);
        By thorough = formLabel(label);

        // 1. Already on screen — nothing to do. Costs two ~50 ms lookups and no gesture.
        if (elementUtils.isPresent(fast)) { alignIntoView(fast); return; }
        if (elementUtils.isPresent(thorough)) { alignIntoView(thorough); return; }

        if (scrollFormToBy(fast, thorough)) return;
        if (elementUtils.isPresent(thorough)) alignIntoView(thorough);
    }

    /**
     * Brings a form element into view. Looks BELOW first (scenarios fill the form top to bottom),
     * then returns to the top and sweeps the whole form for the labels that sit above.
     */
    protected boolean scrollFormToBy(By by) { return scrollFormToBy(by, null); }

    protected boolean scrollFormToBy(By by, By alt) {
        if (here(by, alt)) { alignIntoView(here2(by, alt)); return true; }
        // Sweep far enough DOWN to cross the whole form before paying for a trip back to the top.
        boolean found;
        // The bound is only a safety net: the sweep stops itself at the form's last field.
        if (sweepDownTo(by, alt, 20)) { alignIntoView(here2(by, alt)); return true; }
        // Then look UP, for when the last step left the form below its target.
        if (sweepUpTo(by, alt, 8)) { alignIntoView(here2(by, alt)); return true; }

        // Not nearby — now pay for the full search, from the top down.
        scrollToTopByGesture();
        if (here(by, alt)) { alignIntoView(here2(by, alt)); return true; }
        found = sweepDownTo(by, alt, 20);
        if (found) alignIntoView(here2(by, alt));
        return found;
    }

    /** The licence the form is currently on — it decides which field is the last one. */
    protected String selectedLicense = "Production";



    /** Scrolls down, stopping as soon as the element renders. */
    protected void alignIntoView(By by) {
        // 0.55 of the screen: a field about to be TYPED into must sit above the keyboard.
        alignIntoView(by, 0.55);
    }

    protected void alignIntoView(By by, double lowestUsableFraction) {
        int comfortable = (int) (viewport().getHeight() * lowestUsableFraction);
        for (int nudge = 0; nudge < 3; nudge++) {
            WebElement el = elementUtils.firstOrNull(by);
            if (el == null) return;
            int y;
            try {
                y = el.getRect().getY();
            } catch (Exception stale) { return; }
            if (y <= comfortable) return;                         // high enough already
            // A SMALL nudge: a full sweep step travels 60% of the screen and would lift the element
            // clean off the top.
            nudgeFormUpBy(y - comfortable);
        }
    }

    /** Drags the form content up by roughly {@code pixels}, without overshooting off screen. */
    protected void nudgeFormUpBy(int pixels) {
        org.openqa.selenium.Dimension size = viewport();
        int travel = Math.min(pixels, (int) (size.getHeight() * 0.30));
        if (travel < 40) return;                                  // already close enough
        ensureKeyboardIsNotUnderTheGesture();
        int x = size.getWidth() / 2;
        int startY = (int) (size.getHeight() * 0.80);
        formDrag(x, startY, startY - travel);                     // W3C, exact distance (dragGesture ~3 s)
    }

    /** Scrolls UP, stopping as soon as the element renders or the form reaches its top. */
    protected boolean sweepUpTo(By by, int maxSteps) { return sweepUpTo(by, null, maxSteps); }

    protected boolean sweepUpTo(By by, By alt, int maxSteps) {
        ensureKeyboardIsNotUnderTheGesture();
        for (int i = 0; i < maxSteps; i++) {
            boolean atTop = elementUtils.isPresent(NAME_INPUT);
            scrollFormUpStep();
            if (here(by, alt)) return true;
            if (atTop) return false;                 // the first field was already showing
        }
        return false;
    }

    /**
     * Is either locator rendered? {@code alt} is the hint-aware xpath, queried only when the cheap
     * content-desc one misses — "Downtime (Days)" and others carry the label as a HINT only.
     */
    protected By here2(By by, By alt) {
        return (alt != null && !elementUtils.isPresent(by)) ? alt : by;
    }

    protected boolean here(By by, By alt) {
        if (elementUtils.isPresent(by)) return true;
        return alt != null && elementUtils.isPresent(alt);
    }

    /** Set by {@link #sweepDownTo}: true when it stopped because the form ended, not the bound. */
    protected boolean lastSweepReachedEnd;

    protected boolean sweepDownTo(By by, int maxSteps) { return sweepDownTo(by, null, maxSteps); }

    protected boolean sweepDownTo(By by, By alt, int maxSteps) {
        ensureKeyboardIsNotUnderTheGesture();
        lastSweepReachedEnd = false;
        String before = formPositionFingerprint();
        for (int i = 0; i < maxSteps; i++) {
            scrollFormDownStep();
            if (here(by, alt)) return true;
            // Ask whether anything MOVED rather than watching for a marker: on the Maintenance form
            // the last field is "Add Shift", which is also a search target.
            String now = formPositionFingerprint();
            if (!formMoved(before, now)) { lastSweepReachedEnd = true; return false; }
            before = now;
        }
        return false;
    }

    /**
     * Every caption the form shows, top to bottom: the first line of each label and each field hint
     * (without its " *"). The form virtualizes — rows leave the tree once scrolled away — so proving
     * a setting is GONE needs the whole sweep, not a look at the rows rendered now.
     */
    public java.util.Set<String> captionsOnWholeForm() {
        scrollToTopByGesture();
        java.util.Set<String> captions = new java.util.LinkedHashSet<>();
        String before = null;
        for (int step = 0; step < 25; step++) {
            readCaptionsInto(captions);
            String now = formPositionFingerprint();
            if (before != null && !formMoved(before, now)) return captions;
            before = now;
            scrollFormDownStep();
        }
        throw new IllegalStateException("The Add New Machine form did not reach its end in 25 steps");
    }

    protected static final By ANY_CAPTION = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\"(?s).+\")");
    protected static final By ANY_FIELD = By.className("android.widget.EditText");

    protected void readCaptionsInto(java.util.Set<String> captions) {
        for (WebElement e : driver.findElements(ANY_CAPTION)) {
            try {
                String desc = e.getAttribute("content-desc");
                if (desc != null && !desc.isBlank()) captions.add(desc.split("\n", 2)[0].trim());
            } catch (Exception stale) { /* re-rendered — the next step reads it again */ }
        }
        for (WebElement e : driver.findElements(ANY_FIELD)) {
            try {
                String hint = e.getAttribute("hint");
                if (hint != null && !hint.isBlank()) captions.add(hint.split("\n", 2)[0].replaceAll("\\s*\\*\\s*$", "").trim());
            } catch (Exception stale) { /* re-rendered */ }
        }
    }

    /**
     * Where the form is standing, as one cheap native query.
     * Uses the id'd controls the Add form publishes: they exist on every licence and scroll with it.
     */
    /**
     * Where the form stands: each id'd control's top, else the first section rows. Built from ONE page source
     * (~0.3-1 s): asking each control for its id and its rect cost two round trips apiece, and qa.61 gives every
     * switch and wheel an id - ~40 calls, ~2.5 s, on every sweep step.
     */
    protected String formPositionFingerprint() {
        try {
            java.util.List<utilities.ScreenSnapshot.Node> nodes = utilities.ScreenSnapshot.read(driver);
            StringBuilder sb = new StringBuilder();
            for (utilities.ScreenSnapshot.Node n : nodes) {
                if (!n.id().startsWith("addMachine_") || PINNED_FORM_CONTROLS.contains(n.id())) continue;
                sb.append(n.id()).append('@').append(n.top()).append(';');
            }
            // ONLY the top fields carry addMachine_* ids on older builds; every section below them is an id-less
            // android.view.View, so fall back to those rows once the sweep leaves the top.
            if (sb.length() == 0) {
                int rows = 0;
                for (utilities.ScreenSnapshot.Node n : nodes) {
                    if (!n.pkg().startsWith("com.apms") || !n.cls().equals("android.view.View") || n.desc().isBlank()) continue;
                    int nl = n.desc().indexOf(10);   // first line only
                    sb.append(nl >= 0 ? n.desc().substring(0, nl) : n.desc()).append('@').append(n.top()).append(';');
                    if (++rows == 4) break;          // four rows is plenty to spot movement
                }
            }
            return sb.toString();
        } catch (Exception gone) {
            return "";
        }
    }

    /**
     * True when the form really scrolled between two fingerprints. At the bottom, one more drag does
     * not scroll but Android's stretch overscroll still shifts every row a few pixels while it springs
     * back, so "exactly the same positions" never came and the sweep kept dragging at the bottom until
     * its step limit. A real scroll step moves the rows by a third of a screen; the stretch by far less.
     */
    /** Whether the form moved; an unchanged look is read again for up to 1 s - after a W3C drag the tree can lag. */
    protected boolean formMoved(String before, String now) {
        if (positionsDiffer(before, now)) return true;
        return elementUtils.waitUntilTrue("form moved", 1, () -> positionsDiffer(before, formPositionFingerprint()));
    }

    private boolean positionsDiffer(String before, String now) {
        java.util.Map<String, Integer> was = fingerprintPositions(before);
        java.util.Map<String, Integer> is = fingerprintPositions(now);
        int threshold = viewport().getHeight() / 12;
        boolean common = false;
        for (java.util.Map.Entry<String, Integer> row : is.entrySet()) {
            Integer y = was.get(row.getKey());
            if (y == null) continue;
            common = true;
            if (Math.abs(row.getValue() - y) > threshold) return true;
        }
        return !common && !now.equals(before);     // nothing in common: it jumped, unless both are empty
    }

    private java.util.Map<String, Integer> fingerprintPositions(String fingerprint) {
        java.util.Map<String, Integer> rows = new java.util.HashMap<>();
        for (String entry : fingerprint.split(";")) {
            int at = entry.lastIndexOf('@');
            if (at <= 0) continue;
            try { rows.put(entry.substring(0, at), Integer.parseInt(entry.substring(at + 1))); }
            catch (NumberFormatException notAPosition) { /* skip */ }
        }
        return rows;
    }

    /**
     * Form controls that do NOT scroll — the app bar's back arrow and the pinned Submit.
     * They must stay out of the position fingerprint, or it never changes and the sweep stops early.
     */
    protected static final java.util.Set<String> PINNED_FORM_CONTROLS =
            java.util.Set.of("addMachine_backBtn", "addMachine_submitBtn");

    public boolean isFormFieldVisible(String label) {
        By exact = exactFieldLocator(label);
        if (exact != null) {
            scrollFormToLocator(exact);
            return elementUtils.isPresent(exact);
        }
        scrollFormTo(label);
        return elementUtils.isPresent(formLabel(label));
    }

    /**
     * The precise locator for fields whose captions overlap, or null for everything else.
     * "Idle Timeout Duration" CONTAINS "Timeout Duration", so a caption match finds the wrong row.
     */
    protected By exactFieldLocator(String label) {
        if ("Timeout Duration".equals(label))      return TIMEOUT_DURATION_FIELD;
        if ("Idle Timeout Duration".equals(label)) return IDLE_TIMEOUT_FIELD;
        return null;
    }

    public boolean isFormFieldAbsent(String label) {
        // Cheap native check first; only pay for the whole-tree xpath when it finds nothing.
        if (elementUtils.isPresent(formLabelFast(label))) return false;
        return !elementUtils.isPresent(formLabel(label));
    }

    /** Toggles a setting row by its leading label. The Switch sits at the row's right edge; a centre tap is a no-op. */
    public void toggleFormSetting(String label) {
        WebElement el = settingRowInSafeView(label);
        if (el == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "Setting row \"" + label + "\" is not on the form");
        }
        WebElement sw = switchOf(label);
        Rectangle r = sw != null ? sw.getRect() : el.getRect();
        if (sw != null) tapAt(r.x + r.width / 2, r.y + r.height / 2);
        else            tapAt(r.x + r.width - 46, r.y + r.height / 2);     // Switch is at the right edge of the row
    }

    /** Each setting row's switch by its caption (QA build 1.0.22 ids). */
    protected static final java.util.Map<String, String> SWITCH_IDS = java.util.Map.ofEntries(
            java.util.Map.entry("Enable Authorization Feature",    "addMachine_authFeatureToggle"),
            java.util.Map.entry("Machine Operated By Team",        "addMachine_operatedByTeamToggle"),
            java.util.Map.entry("Enable Maintenance",              "addMachine_maintenanceToggle"),
            java.util.Map.entry("Maintenance Login",               "addMachine_maintenanceLoginToggle"),
            java.util.Map.entry("Enable Production Plan",          "addMachine_productionPlanToggle"),
            java.util.Map.entry("Stop Machine on Target Quantity", "addMachine_targetQtyStopToggle"),
            java.util.Map.entry("Raw Material Entry",              "addMachine_rawMaterialEntryToggle"),
            java.util.Map.entry("HMI Raw Material Entry",          "addMachine_hmiRawMaterialEntryToggle"),
            java.util.Map.entry("Raw Material Load Interlock",     "addMachine_rawMaterialThresholdStopToggle"),
            java.util.Map.entry("Image Require for Stop Reason",   "addMachine_stopReasonImageRequiredToggle"));

    protected WebElement switchOf(String label) {
        String id = SWITCH_IDS.get(label);
        return id == null ? null : elementUtils.firstOrNull(utilities.Locators.id(id));
    }

    /**
     * A switch's position from its pixels: the track is the app's blue when on and grey when off
     * (measured 0.59 of the sampled pixels blue for on, 0.00 for off). The switches publish no checked
     * state, and reading a dependent field below the switch meant dragging the form, and a drag that
     * starts on a text field focuses it: the keyboard then hides the very field being looked for.
     * Null when the label has no known switch, or the switch is not on screen.
     */
    protected Boolean switchOnByColour(String label) {
        WebElement sw = switchOf(label);
        if (sw == null) return null;
        try {
            Rectangle r = sw.getRect();
            java.awt.image.BufferedImage shot = javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(
                    driver.getScreenshotAs(org.openqa.selenium.OutputType.BYTES)));
            int blue = 0, sampled = 0;
            for (int y = r.y + r.height / 4; y < r.y + r.height * 3 / 4 && y < shot.getHeight(); y += 2) {
                for (int x = r.x; x < r.x + r.width && x < shot.getWidth(); x += 2) {
                    int rgb = shot.getRGB(x, y);
                    sampled++;
                    if ((rgb & 0xFF) - ((rgb >> 16) & 0xFF) > 60) blue++;
                }
            }
            return sampled > 0 && blue * 4 > sampled;
        } catch (java.io.IOException | org.openqa.selenium.WebDriverException unreadable) {
            return null;
        }
    }

    /**
     * The setting row for a label, scrolled clear of the screen edges before it is returned.
     * A row in the bottom band is only partly drawn, so a tap aimed at its Switch misses the control.
     */
    protected WebElement settingRowInSafeView(String label) {
        By row = utilities.Locators.classWithDescriptionStartingWith("android.view.View", label);
        scrollFormTo(label);
        for (int nudge = 0; nudge < 3; nudge++) {
            WebElement el = elementUtils.firstOrNull(row);
            if (el == null) return null;
            try {
                Rectangle r = el.getRect();
                int centre = r.getY() + r.getHeight() / 2;
                int height = viewport().getHeight();
                if (centre > height * 0.20 && centre < height * 0.82) return el;
                // Move the form the way that helps: scrolling down only ever lifts the row further up,
                // carrying a row that sits ABOVE the safe band off the top instead of into it.
                if (centre <= height * 0.20) scrollFormUpStep(); else scrollFormDownStep();
                continue;
            } catch (Exception stale) { /* re-read below */ }
            scrollFormDownStep();
        }
        return elementUtils.firstOrNull(row);
    }

    /**
     * True when a number field's wheel can still be scrolled.
     * Flutter keeps @enabled true, so read the value ScrollView's @scrollable instead.
     */
    public boolean isFormControlEnabled(String label) {
        String wheelId = WHEEL_IDS.get(label);
        if (wheelId != null) {
            // 1.0.22: the wheel's id sits on a wrapper that holds a ScrollView while the wheel is
            // usable, and a plain View once its switch disables it.
            By wheel = utilities.Locators.id(wheelId);
            scrollFormToBy(wheel);
            WebElement box = elementUtils.firstOrNull(wheel);
            return box != null && !box.findElements(By.className("android.widget.ScrollView")).isEmpty();
        }
        scrollFormTo(label);
        WebElement lbl = elementUtils.firstOrNull(formLabel(label));
        WebElement box = elementUtils.firstOrNull(numberPickerLocator(label));
        if (lbl == null || box == null) return false;          // picker removed -> disabled
        try {
            // When enabled the value ScrollView sits on the SAME row as the label; when disabled the
            // sibling resolves to a different picker far below, so detect it by the Y gap.
            return Math.abs(box.getRect().y - lbl.getRect().y) < 60;
        } catch (Exception e) { return false; }
    }

    // ──── Setting rows: which switch governs which control ─────────────────────
    //  Not one switch on this form publishes its state: every row is a plain View reporting
    //  checkable="false", and the screen holds no android.widget.Switch at all. A switch's
    //  position is therefore read from the control it governs.

    /** Parent switch -> the control that only EXISTS while the switch is on. */
    protected static final java.util.Map<String, String> SWITCH_SHOWS = java.util.Map.of(
            "Enable Authorization Feature",     "Downtime (Days)",
            "Stop Machine on Target Quantity",  "Target Stop Threshold (%)",
            // Read the state before tapping: a blind "enable" turns an already-on switch OFF and takes
            // its whole sub-tree with it.
            "Raw Material Entry",               "HMI Raw Material Entry");
    // QA build 1.0.22 removed Quality Approval and Setup Approval (and their dependents) from the
    // form; those approvals are Control Plan checks now.

    /** Parent switch -> the control that stays on screen but is only USABLE while the switch is on. */
    protected static final java.util.Map<String, String> SWITCH_ENABLES = java.util.Map.of(
            // Load Alert is a number picker, and the app DISABLES it rather than removing it.
            "Raw Material Load Interlock",      "Raw Material Load Alert",
            "Image Require for Stop Reason",    "Reason Image Upload Timer (Min)");

    /** Number wheels by caption (QA build 1.0.22 ids). */
    protected static final java.util.Map<String, String> WHEEL_IDS = java.util.Map.of(
            "Manual Health Reminder (Hrs)",    "addMachine_healthReminderWheel",
            "Target Stop Threshold (%)",       "addMachine_targetThresholdWheel",
            "Target Quantity Tolerance (%)",   "addMachine_targetToleranceWheel",
            "Raw Material Load Alert",         "addMachine_rawMaterialLoadAlertWheel",
            "Reason Image Upload Timer (Min)", "addMachine_reasonImageTimerWheel",
            "Machine Offline Timeout (Days)",  "addMachine_offlineTimeoutWheel");

    /** True/false when the switch's position can be read, null when it cannot. */
    protected Boolean readSwitchState(String label) {
        if (SWITCH_IDS.containsKey(label)) {
            settingRowInSafeView(label);
            return switchOnByColour(label);
        }
        String shown = SWITCH_SHOWS.get(label);
        if (shown != null) return isDependentOnScreen(shown);
        String enabled = SWITCH_ENABLES.get(label);
        if (enabled != null) return isFormControlEnabled(enabled);
        return null;
    }

    /**
     * True when a switch's dependent control is on screen.
     * The dependent sits directly BELOW the switch, which usually means just off the bottom, so
     * checking only what is currently rendered reports every such switch as still off.
     */
    protected boolean isDependentOnScreen(String label) {
        By fast = formLabelFast(label);
        // formLabelFast matches CONTENT-DESC only, and several dependents carry the label as a HINT
        // with no content-desc at all — "Downtime (Days)" is one.
        By thorough = formLabel(label);
        if (elementUtils.isPresent(fast) || elementUtils.isPresent(thorough)) return true;
        // setting was toggled a second time, and the scenario got SLOWER (84 s -> 120 s).
        for (int i = 0; i < 4; i++) {
            scrollFormHalfScreen();
            if (elementUtils.isPresent(fast) || elementUtils.isPresent(thorough)) return true;
        }
        return false;
    }

    /**
     * Drives a switch to the wanted position instead of blindly flipping it.
     * Every switch opens in whatever state the UNIT SETTING dictates, so "tap once" is a coin toss.
     */
    public void setFormSetting(String label, boolean on) {
        scrollFormTo(label);
        Boolean before = readSwitchState(label);
        if (before != null && before == on) return;
        toggleFormSetting(label);
        if (before == null) {
            System.out.println("[Machine] '" + label + "' governs nothing readable — tapped once,"
                    + " its position cannot be confirmed");
            return;
        }
        if (reachedPosition(label, on)) return;
        toggleFormSetting(label);                      // Flutter drops the odd tap — one retry
        if (reachedPosition(label, on)) return;
        throw new IllegalStateException("'" + label + "' did not switch "
                + (on ? "on" : "off") + " after two taps");
    }

    /** After a tap: a switch read by its colour gets a moment to finish its slide before it counts as missed. */
    protected boolean reachedPosition(String label, boolean on) {
        // qa.61: switching Enable Authorization on focuses the revealed Downtime (Days) field and its NUMERIC keypad covers
        // the switch - the colour read under the keypad said "off" and the retry tap landed on a key (2026-11-10)
        if (keyboardUtils.isKeyboardVisible()) {
            keyboardUtils.dismissKeyboardWithoutBack();
            keyboardUtils.waitForKeyboardGone(2);
        }
        if (!SWITCH_IDS.containsKey(label)) return Boolean.valueOf(on).equals(readSwitchState(label));
        settingRowInSafeView(label);
        return elementUtils.waitUntilTrue("'" + label + "' " + (on ? "on" : "off"), 3,
                () -> Boolean.valueOf(on).equals(switchOnByColour(label)));
    }

    /** True when this switch's position can actually be asserted. */
    public boolean isSwitchStateReadable(String label) {
        return SWITCH_IDS.containsKey(label) || SWITCH_SHOWS.containsKey(label) || SWITCH_ENABLES.containsKey(label);
    }

    public boolean isFormSettingOn(String label) {
        scrollFormTo(label);
        Boolean state = readSwitchState(label);
        if (state == null) {
            throw new IllegalStateException("'" + label + "' publishes no state and governs no"
                    + " control, so whether it is on cannot be established");
        }
        return state;
    }

    /** A section header is a bare View whose content-desc is exactly the section name. */
    public boolean isSectionVisible(String section) {
        By header = utilities.Locators.description(section);
        if (elementUtils.isPresent(header)) return true;
        scrollFormTo(section);
        return elementUtils.isPresent(header);
    }

    /** The value currently showing in a number scroll-picker, or -1 when it cannot be read. */
    public int getNumberFieldValue(String label) {
        scrollFormTo(label);
        return readNumberValue(label);
    }

    /** A duration value as the app writes it: "30s", "5m", "1h 30m", "24h". */
    protected static final java.util.regex.Pattern DURATION_TEXT =
            java.util.regex.Pattern.compile("[0-9]+ *[hms]");

    /**
     * What a duration field shows ("30s", "5m", "1h 30m").
     * The field's own node carries only the label in @hint, so the VALUE is read from the nearest
     * node on the same row that looks like a duration.
     */
    public String getDurationText(String label) {
        By field = "Idle Timeout Duration".equals(label) ? IDLE_TIMEOUT_FIELD : TIMEOUT_DURATION_FIELD;
        scrollFormToLocator(field);
        WebElement f = elementUtils.firstOrNull(field);
        if (f == null) return null;
        String own = f.getAttribute("content-desc");
        if (own != null && DURATION_TEXT.matcher(own).find()) return own.trim();
        String text = f.getText();
        if (text != null && DURATION_TEXT.matcher(text).find()) return text.trim();
        int rowMid;
        try {
            org.openqa.selenium.Rectangle r = f.getRect();
            rowMid = r.getY() + r.getHeight() / 2;
        } catch (Exception stale) {
            return null;
        }
        elementUtils.disableImplicitWait();
        try {
            for (WebElement node : driver.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().descriptionMatches(\"[0-9]+ *[hms].*\")"))) {
                try {
                    org.openqa.selenium.Rectangle n = node.getRect();
                    if (Math.abs(n.getY() + n.getHeight() / 2 - rowMid) <= 90) {
                        return node.getAttribute("content-desc").trim();
                    }
                } catch (Exception stale) { /* skip */ }
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return null;
    }

    /** Total seconds a duration field shows, parsed from "1h 30m 5s" style text; -1 if unreadable. */
    public int getDurationSeconds(String label) {
        String text = getDurationText(label);
        if (text == null || text.isBlank()) return -1;
        int total = 0;
        boolean matched = false;
        java.util.regex.Matcher m =
                java.util.regex.Pattern.compile("(\\d+)\\s*([hms])").matcher(text.toLowerCase());
        while (m.find()) {
            int n = Integer.parseInt(m.group(1));
            switch (m.group(2)) {
                case "h": total += n * 3600; break;
                case "m": total += n * 60;   break;
                default:  total += n;        break;
            }
            matched = true;
        }
        return matched ? total : -1;
    }

    /** Types the longest code the field accepts and returns it, so the caller can assert on it. */
    public String enterMaxLengthMachineCode() {
        // The spec says 54, but the field keeps only 50 — typing more leaves 50 on screen.
        String code = "MC" + "C".repeat(48);
        enterMachineCode(code);
        return code;
    }

    /**
     * The picker belonging to a label, found by POSITION: the scroll wheel drawn on the same row.
     * A sibling-order locator picked up a neighbouring field's wheel wherever the markup differed.
     */
    protected WebElement scrollPickerIntoView(String label) {
        scrollFormTo(label);
        for (int nudge = 0; nudge < 4; nudge++) {
            WebElement wheel = numberPickerFor(label);
            if (wheel != null) return wheel;
            WebElement fallback = elementUtils.firstOrNull(numberPickerLocator(label));
            if (fallback != null) return fallback;
            scrollFormDownStep();
        }
        return null;
    }

    protected WebElement numberPickerFor(String label) {
        WebElement lbl = elementUtils.firstOrNull(formLabelFast(label));
        if (lbl == null) lbl = elementUtils.firstOrNull(formLabel(label));
        if (lbl == null) return null;
        int labelMid;
        try {
            org.openqa.selenium.Rectangle r = lbl.getRect();
            labelMid = r.getY() + r.getHeight() / 2;
        } catch (Exception stale) {
            return null;
        }
        WebElement best = null;
        int bestGap = Integer.MAX_VALUE;
        elementUtils.disableImplicitWait();
        try {
            for (WebElement wheel : driver.findElements(FORM_SCROLLVIEW)) {
                try {
                    org.openqa.selenium.Rectangle w = wheel.getRect();
                    // A picker wheel is a small control; anything taller is the form's own scroller.
                    if (w.getHeight() > viewport().getHeight() * 0.2) continue;
                    int gap = Math.abs(w.getY() + w.getHeight() / 2 - labelMid);
                    if (gap < bestGap) { bestGap = gap; best = wheel; }
                } catch (Exception stale) { /* skip */ }
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return bestGap <= 90 ? best : null;                     // same row, or nothing
    }

    /** Reads the number showing in an already-resolved wheel. */
    /** The proven nudge gesture (250 ms, released at speed) without swipeDurationColumn's fixed 1 s wait. */
    private void nudgeWheel(int x, int fromY, int toY) { wheelGesture(x, fromY, toY, 250); }

    /** Down, glide 400 ms, rest 80 ms (no fling), up: the wheel moves exactly the distance dragged. */
    private void exactDrag(int x, int fromY, int toY) {
        PointerInput touch = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence drag = new Sequence(touch, 0);
        drag.addAction(touch.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, fromY));
        drag.addAction(touch.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        drag.addAction(touch.createPointerMove(Duration.ofMillis(400), PointerInput.Origin.viewport(), x, toY));
        drag.addAction(new org.openqa.selenium.interactions.Pause(touch, Duration.ofMillis(80)));
        drag.addAction(touch.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(drag));
    }

    /** The wheel's row height: the gap between two of its numbers on screen, else a third of the wheel. */
    private int itemExtent(WebElement wheel, Rectangle box) {
        try {
            List<Integer> ys = new java.util.ArrayList<>();
            for (WebElement v : wheel.findElements(AppiumBy.xpath(".//android.view.View"))) {
                String cd = v.getAttribute("content-desc");
                if (cd != null && cd.trim().matches("\\d+")) ys.add(v.getRect().getY());
            }
            java.util.Collections.sort(ys);
            int best = Integer.MAX_VALUE;
            for (int i = 1; i < ys.size(); i++) { int d = ys.get(i) - ys.get(i - 1); if (d > 10 && d < best) best = d; }
            if (best != Integer.MAX_VALUE) return best;
        } catch (Exception moving) { /* fall back below */ }
        return Math.max(20, box.height / 3);
    }

    private void wheelGesture(int x, int fromY, int toY, int millis) {
        PointerInput touch = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(touch, 0);
        swipe.addAction(touch.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, fromY));
        swipe.addAction(touch.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(touch.createPointerMove(Duration.ofMillis(millis), PointerInput.Origin.viewport(), x, toY));
        swipe.addAction(touch.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(swipe));
    }

    /** The wheel's value once it has stopped: the same reading for 400 ms (at most 4 s). */
    private int settledNumber(WebElement wheel) {
        int[] last = {readNumberValueFrom(wheel)};
        long[] since = {System.currentTimeMillis()};
        elementUtils.waitUntilTrue("number wheel settled", 4, () -> {
            int now = readNumberValueFrom(wheel);
            if (now != last[0]) { last[0] = now; since[0] = System.currentTimeMillis(); return false; }
            return System.currentTimeMillis() - since[0] >= 400;
        });
        return last[0];
    }

    protected int readNumberValueFrom(WebElement wheel) {
        if (wheel == null) return -1;
        try {
            for (WebElement v : wheel.findElements(AppiumBy.xpath(".//android.view.View"))) {
                String cd = v.getAttribute("content-desc");
                if (cd != null && cd.trim().matches("\\d+")) return Integer.parseInt(cd.trim());
            }
        } catch (Exception stale) { /* fall through */ }
        return -1;
    }

    protected By numberPickerLocator(String label) {
        return AppiumBy.xpath("//android.view.View[@content-desc=\"" + label
                + "\"]/following-sibling::android.widget.ScrollView[1]");
    }
    protected By numberValueLocator(String label) {
        return AppiumBy.xpath("//android.view.View[@content-desc=\"" + label
                + "\"]/following-sibling::android.widget.ScrollView[1]/android.view.View");
    }
    protected int readNumberValue(String label) {
        int byPosition = readNumberValueFrom(scrollPickerIntoView(label));
        if (byPosition >= 0) return byPosition;
        WebElement v = elementUtils.firstOrNull(numberValueLocator(label));
        if (v == null) return -1;
        try {
            String cd = v.getAttribute("content-desc");
            return (cd != null && cd.trim().matches("\\d+")) ? Integer.parseInt(cd.trim()) : -1;
        } catch (Exception e) { return -1; }
    }

    /** Types the Downtime (Days) value (mandatory 1-30 once Enable Authorization is on). */
    public void enterDowntimeDays(int value) {
        scrollFormTo("Downtime");
        WebElement f = elementUtils.firstOrNull(DOWNTIME_INPUT);
        if (f == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "Downtime (Days) field is not on the form — is Enable Authorization Feature on?");
        }
        // CLEAR PROPERLY FIRST. The field opens holding the tenant default ("25"), and a raw
        // WebElement.clear() is a no-op on this Flutter input: typing 30 then appended, the field
        // capped the result at three digits and kept "253", and Submit was rejected.
        String typed = String.valueOf(value);
        for (int attempt = 1; attempt <= 2; attempt++) {
            keyboardUtils.clearField(f);
            try { f.sendKeys(typed); } catch (Exception rebuilt) { /* the read below decides */ }
            if (typed.equals(readFieldText(DOWNTIME_INPUT).trim())) break;
            f = elementUtils.firstOrNull(DOWNTIME_INPUT);
            if (f == null) break;
        }
        keyboardUtils.dismissKeyboardWithoutBack();
        String shown = readFieldText(DOWNTIME_INPUT).trim();
        if (!shown.equals(typed)) {
            throw new IllegalStateException(
                    "Downtime (Days) holds \"" + shown + "\" after typing \"" + typed + "\"."
                    + " The field was not cleared, so Submit would be judged against a value the"
                    + " scenario never entered (it caps at " + DOWNTIME_MAX_DIGITS + " digits).");
        }
    }

    /** Types a number longer than the field allows and returns what it kept, so a scenario can assert the cap. */
    public String enterOverlongDowntimeDays() {
        scrollFormTo("Downtime");
        WebElement field = elementUtils.firstOrNull(DOWNTIME_INPUT);
        if (field == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "Downtime (Days) field is not on the form — is Enable Authorization Feature on?");
        }
        String tooLong = "1234567";
        // Clear through KeyboardUtils: a raw clear() leaves the tenant default in place, and the
        // cap would then be measured against the default plus what was typed.
        keyboardUtils.clearField(field);
        try { field.sendKeys(tooLong); } catch (Exception rebuilt) { /* the read below decides */ }
        keyboardUtils.dismissKeyboardWithoutBack();
        return readFieldText(DOWNTIME_INPUT).trim();
    }

    /** The digit cap the Downtime (Days) field enforces. */
    public int downtimeMaxDigits() { return DOWNTIME_MAX_DIGITS; }
    public boolean isDowntimeAlertDisplayed() { return elementUtils.waitForPresence(DOWNTIME_ALERT, 6); }

    // ── Duration fields (Timeout / Idle) -> shared "Select Duration" drum picker ──
    public void openDurationField(String label) {
        By field = "Idle Timeout Duration".equals(label) ? IDLE_TIMEOUT_FIELD : TIMEOUT_DURATION_FIELD;
        scrollFormToLocator(field);
        WebElement f = elementUtils.firstOrNull(field);
        if (f == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "\"" + label + "\" is not on the form, so its duration picker was never "
                    + "opened.");
        }
        Rectangle r = f.getRect();
        tapAt(r.x + r.width / 2, r.y + r.height / 2);      // fields are clickable=false -> coord tap
    }
    /**
     * Sets a duration and proves the field took it.
     * Each column is reset, and a zero is a real value rather than "leave this column alone".
     */
    public void setDurationField(String label, int h, int m, int s) {
        openDurationField(label);
        if (!isSelectDurationPopupDisplayed()) {
            throw new IllegalStateException("Tapping \"" + label + "\" did not open Select Duration. On screen: "
                    + visibleMessages());
        }
        setDurationColumn("hour", h);
        setDurationColumn("min",  m);
        setDurationColumn("sec",  s);
        clickSelectDurationSave();
    }

    /**
     * Winds one Select Duration drum to {@code target}, reading the drum's own value ("29 sec") after
     * every drag. Counting drags is not enough: a one-item nudge now and then moves two items or none
     * (thirty seconds landed on 29 in the 2026-10-31 run), so each drag is sized from what the drum holds.
     */
    protected void setDurationColumn(String unit, int target) {
        By drum = AppiumBy.androidUIAutomator("new UiSelector().className(\"android.widget.SeekBar\")"
                + ".descriptionContains(\"" + unit + "\")");
        WebElement bar = elementUtils.waitForFirst(drum, 5);
        if (bar == null) {
            throw new org.openqa.selenium.NoSuchElementException("Select Duration shows no \"" + unit + "\" drum");
        }
        Rectangle r = bar.getRect();
        int x = r.x + r.width / 2;
        int midY = r.y + r.height / 2;
        int pitch = Math.max(20, Math.round(r.height / 5.25f));     // the drum shows about five items
        int last = Integer.MIN_VALUE;
        int stalled = 0;
        for (int drag = 0; drag < 60; drag++) {
            int now = drumValue(drum);
            if (now == target || now < 0) break;
            stalled = now == last ? stalled + 1 : 0;
            if (stalled >= 3) break;
            last = now;
            // A little short of the whole distance: the drum snaps to the nearest item. Up to 14 items in one drag that
            // starts in the drum and runs past its edge (the drum keeps the finger) - 4 at most took 283 s to reach
            // 23h 59m 59s (2026-11-10); the next read corrects any small overshoot.
            int travel = Math.min(Math.abs(target - now), 14) * pitch - pitch / 3;
            int screenH = viewport().getHeight();
            if (target > now) dragDrum(x, midY, Math.max(160, midY - travel));
            else              dragDrum(x, midY, Math.min(screenH - 160, midY + travel));
        }
        int settled = drumValue(drum);
        if (settled != target) {
            throw new IllegalStateException("The \"" + unit + "\" drum would not settle on " + target
                    + " — it reads " + settled);
        }
    }

    /** The number a drum shows ("29 sec" -> 29), or -1. */
    protected int drumValue(By drum) {
        WebElement bar = elementUtils.firstOrNull(drum);
        if (bar == null) return -1;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("^\\s*(\\d+)")
                .matcher(String.valueOf(bar.getAttribute("content-desc")));
        return m.find() ? Integer.parseInt(m.group(1)) : -1;
    }

    /** A slow drag that HOLDS before lifting, so the drum snaps to an item instead of flinging past it. */
    protected void dragDrum(int x, int fromY, int toY) {
        PointerInput touch = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence drag = new Sequence(touch, 0);
        drag.addAction(touch.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, fromY));
        drag.addAction(touch.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        drag.addAction(touch.createPointerMove(Duration.ofMillis(300 + Math.abs(toY - fromY)),
                PointerInput.Origin.viewport(), x, toY));
        drag.addAction(touch.createPointerMove(Duration.ofMillis(150), PointerInput.Origin.viewport(), x, toY));
        drag.addAction(touch.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(drag));
    }

    public void closeSelectDurationPopup() {
        WebElement b = elementUtils.waitForFirst(SELECT_DURATION_CLOSE, 6);
        if (b == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "The Select Duration popup has no close button on screen");
        }
        try { b.click(); } catch (Exception e) { tapCenter(b); }
        if (!elementUtils.waitForAbsence(PSTYPE_DURATION_POPUP, 6)) {
            throw new IllegalStateException(
                    "The Select Duration popup is still open after tapping its close button");
        }
    }

    // ── HMI Login Type dropdown (No Login / Password / QR Code) ──
    public void openLoginTypeDropdown() {
        scrollFormTo("Login Type");
        clickRequired(LOGIN_TYPE_DROPDOWN, "The Login Type dropdown", 5);
    }
    public boolean isLoginTypeOptionsDisplayed() {
        return elementUtils.isPresentByAccessibility("Password")
                || elementUtils.isPresentByAccessibility("QR Code")
                || elementUtils.isPresentByAccessibility("Dismiss");
    }
    public void selectLoginType(String option) {
        openLoginTypeDropdown();
        elementUtils.clickWhenFoundByAccessibility(option, 6);
    }
    public boolean isLoginTypeSelected(String option) {
        return waitForContentDescContains(LOGIN_TYPE_DROPDOWN, option, 6);
    }

    // ──── Number scroll-pickers (Setup/Stoppage/Reason timers, Offline, Health) ────
    //  Each is a ScrollView right of the label whose child View shows the selected number.
    //  Scroll the wheel toward the target, reading it after each swipe (the app bounds the range).
    public void setNumberField(String label, int target) {
        WebElement box = scrollPickerIntoView(label);
        if (box == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "No number picker found for \"" + label + "\" — is the setting that reveals it on?");
        }
        int stalled = 0;
        int nudges = 0;
        boolean overshot = false;
        int cur = readNumberValueFrom(box);
        // Far from the target a fast flick spins the wheel many steps (it stops at its own ends, so the range's minimum and
        // maximum land exactly); near it, the proven one-swipe nudge. Each move is read once the value stops changing - no
        // fixed wait (swipeDurationColumn's 1 s wait cost a second a nudge; Target Stop 50 -> 100 took ~290 s).
        for (int i = 0; i < 60 && cur != target; i++) {
            if (cur < 0) {
                box = numberPickerFor(label);
                if (box == null) break;
                cur = readNumberValueFrom(box);
                if (cur < 0) break;
                continue;
            }
            Rectangle r = box.getRect();
            int x = r.x + r.width / 2;
            boolean up = cur < target;                               // finger up -> the number increases
            int from = up ? r.y + r.height - 8 : r.y + 8;
            int to = up ? r.y + 8 : r.y + r.height - 8;
            boolean flicked = Math.abs(target - cur) > 2 && !overshot;
            if (flicked) {
                // One drag the whole distance: start in the wheel, glide past its edge, rest, release - exact, no fling
                // (a swipe across the small wheel moved ~1 step: 50 -> 100 took 73 s, check run 2026-11-10).
                int extent = itemExtent(box, r);
                int distance = Math.min(Math.abs(target - cur), 14) * extent;
                int startY = r.y + r.height / 2;
                int screenH = viewport().getHeight();
                int endY = up ? Math.max(160, startY - distance) : Math.min(screenH - 160, startY + distance);
                exactDrag(x, startY, endY);
            } else {
                nudgeWheel(x, from, to);
            }
            nudges++;
            int before = cur;
            cur = settledNumber(box);
            if (cur >= 0 && Integer.signum(target - cur) == -Integer.signum(target - before)) overshot = true;
            if (cur == before) {
                if (flicked) { overshot = true; continue; }   // a flick that moved nothing: the proven nudge from now on
                if (++stalled >= 2) break;
            } else stalled = 0;
        }
        // Do not return quietly after giving up: every exit above is a guess, and only this read tells
        // "reached" from "stalled" from "unreadable".
        int settled = readNumberValueFrom(box);
        if (settled != target) {
            throw new IllegalStateException(
                    "\"" + label + "\" would not move to " + target + " — it reads " + settled
                    + " after " + nudges + " nudge(s). The wheel either ignored the swipes or its "
                    + "range does not include " + target + ".");
        }
    }

    // ── Operator (Monitor) -> "Select Operator" bottom sheet ──
    public void openOperatorDropdown() {
        scrollFormTo("Operator");
        WebElement f = elementUtils.firstOrNull(OPERATOR_FIELD);
        if (f == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "The Operator field is not on the form, so the Select Operator sheet was never opened");
        }
        try { f.click(); } catch (Exception e) { tapCenter(f); }
    }
    public boolean isSelectOperatorSheetDisplayed() { return elementUtils.waitForPresence(OPERATOR_SHEET, 8); }
    public void selectFirstOperator() {
        if (!elementUtils.waitForPresence(OPERATOR_SHEET, 8)) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "The Select Operator sheet did not open, so no operator was chosen");
        }
        WebElement row = elementUtils.waitForFirst(OPERATOR_ROWS, 8);
        if (row == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "The Select Operator sheet is open but lists no operators to choose from");
        }
        try { row.click(); } catch (Exception e) { tapCenter(row); }
        // The sheet closes on a successful pick; if it is still up the tap did not register.
        if (!elementUtils.waitForAbsence(OPERATOR_SHEET, 8)) {
            tapCenter(row);
            if (!elementUtils.waitForAbsence(OPERATOR_SHEET, 8)) {
                throw new IllegalStateException(
                        "The Select Operator sheet stayed open after tapping the first operator");
            }
        }
    }
    /**
     * Picks the first operator for the mandatory "Default Operator" field and proves it took.
     * Without the check a silent miss left the field empty, Submit was rejected for a mandatory
     * field it never showed, and the scenario failed later on "not visible in list".
     */
    public void selectDefaultOperator() {
        openOperatorDropdown();
        selectFirstOperator();
        if (!isDefaultOperatorSelected()) {
            throw new IllegalStateException(
                    "Default Operator is still unset after choosing one from the sheet;"
                    + " Submit would be rejected for a mandatory field. On screen: " + visibleMessages());
        }
    }
    public boolean isDefaultOperatorSelected() {
        scrollFormTo("Default Operator");
        return !elementUtils.isPresent(OPERATOR_FIELD);    // "Select Operator" placeholder gone
    }

    // ── Default Reason (Monitor, when Default Machine Status on) -> "Select Reason" bottom sheet ──
    public void openReasonDropdown() {
        scrollFormTo("Default Reason");
        WebElement f = elementUtils.firstOrNull(REASON_FIELD);
        if (f == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "The Default Reason field is not on the form, so the Select Reason sheet was never opened");
        }
        try { f.click(); } catch (Exception e) { tapCenter(f); }
    }
    /** Picks the first reason for the mandatory "Default Reason" field and proves it took. */
    public void selectDefaultReason() {
        openReasonDropdown();
        if (!elementUtils.waitForPresence(REASON_SHEET, 8)) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "The Select Reason sheet did not open, so no reason was chosen");
        }
        WebElement row = elementUtils.waitForFirst(REASON_ROWS, 8);
        if (row == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "The Select Reason sheet is open but lists no reasons to choose from");
        }
        try { row.click(); } catch (Exception e) { tapCenter(row); }
        if (!elementUtils.waitForAbsence(REASON_SHEET, 8)) tapCenter(row);
        if (!isDefaultReasonSelected()) {
            throw new IllegalStateException(
                    "Default Reason is still unset after choosing one from the sheet;"
                    + " Submit would be rejected for a mandatory field. On screen: " + visibleMessages());
        }
    }
    public boolean isDefaultReasonSelected() {
        scrollFormTo("Default Reason");
        return !elementUtils.isPresent(REASON_FIELD);
    }

    // ──── Shift overlap alert + delete a shift chip from the form ────
    // The app validates shift overlap SERVER-SIDE: Submit shows a spinner and the overlap toast
    // only arrives with the response, so wait longer than the usual 6s.
    public boolean isShiftOverlapAlertDisplayed() { return elementUtils.waitForPresence(SHIFT_OVERLAP_ALERT, 15); }
    public void deleteOneShiftFromForm() {
        int n = getShiftChipCount();
        if (n > 0) deleteShiftChipAt(n - 1);
    }

    @Override
    public void ensureModuleListReady() {
        searchUtils.ensureSearchClosed();
        searchUtils.verifyModuleListNormalState();
    }

    // ═══════════════════════════════════════════════════════════
    //  COMPOSITE — create a machine with mandatory fields, return its name
    // ═══════════════════════════════════════════════════════════

    public String createMachineAndReturnName() {
        return createMachineWithLicense("Production");
    }

    /**
     * Creates a machine on the given license and returns its name.
     * The license decides which subscriptions Action Menus later offers: Production gives Operator
     * Team / Product & PPP / Product Setup Type / Reason, Monitor gives Shift / User.
     */
    public String createMachineWithLicense(String license) {
        String name = DataGenerator.randomMachineName();
        ensureModuleListReady();
        clickAddButton();
        if (!isAddScreenDisplayed()) {
            // A leftover search or sheet can swallow the first tap; the list is settled now.
            ensureModuleListReady();
            clickAddButton();
        }
        if (!isAddScreenDisplayed()) {
            throw new IllegalStateException("Add New Machine screen did not open to create a "
                    + license + " machine");
        }
        enterMachineName(name);
        // Name + license + 2 non-overlapping shifts is enough to save; every other mandatory field
        // defaults sensibly. Shifts FIRST, then the licence, which adds its own sections below them.
        addNonOverlappingShifts(2);
        selectLicenseType(license);
        // a Monitor machine also needs its Default Operator (as "Create Machine successfully with Monitor license
        // type" does); without one the form stays open with no message (emulator, 27 Nov)
        if ("Monitor".equals(license)) selectDefaultOperator();
        clickSubmitButton();
        if (!waitForReturnToList(20)) {
            throw new IllegalStateException("The " + license + " machine \"" + name
                    + "\" was not saved — the form is still open: " + visibleMessages());
        }
        return name;
    }

    // ═══════════════════════════════════════════════════════════
    //  BUTTONS
    // ═══════════════════════════════════════════════════════════

    public void clickSubmitButton()  {
        // Every bottom sheet this form opens carries its own content-desc="Submit", so an open sheet
        // would swallow this click. Wait for all of them, not just the shift picker.
        elementUtils.waitForAbsence(SHIFT_SHEET, 6);
        elementUtils.waitForAbsence(OPERATOR_SHEET, 6);
        elementUtils.waitForAbsence(REASON_SHEET, 6);
        elementUtils.clickWhenFoundByAccessibility("Submit", 10);
        reportSubmitResponse();
    }

    /**
     * Prints any alert the app raises in the moments after Submit. Its validation messages are
     * short-lived toasts drawn beside the offending field, usually scrolled out of sight.
     */
    protected void reportSubmitResponse() {
        // Bounded: a whole-tree regex was 103 of the ~200 Appium calls in a creation scenario,
        // almost always on a happy path with no error to find.
        String message = elementUtils.waitUntil("Machine Submit response", 3, ElementUtils.POLL_STD, d -> {
            if (!elementUtils.isPresent(ADD_SCREEN)
                    && !elementUtils.isPresent(EDIT_SCREEN)) return "";   // saved
            return firstAlertText();                                      // null polls on
        });
        // null: no message and the form is still up — the caller's own assertion decides what that means.
        if (message != null && !message.isEmpty()) System.out.println("[Machine] Submit answered: " + message);
    }

    protected String firstAlertText() {
        elementUtils.disableImplicitWait();
        try {
            for (WebElement e : driver.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().descriptionMatches(\".*(required|overlap|Invalid|invalid|"
                    + "already|must|cannot|Please|failed|error).*\")"))) {
                try {
                    String desc = e.getAttribute("content-desc");
                    // Real validation messages are short. The "If enabled, ..." help text under every
                    // switch also contains "required", and reporting that was worse than saying nothing.
                    if (desc != null && !desc.isBlank() && desc.length() <= 80) {
                        return desc.replace('\n', '/').trim();
                    }
                } catch (Exception stale) { /* skip */ }
            }
            return null;
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }
    public void clickSaveButton()    { elementUtils.clickWhenFoundByAccessibility("Save", 10); }
    public boolean isSubmitVisible() { return elementUtils.isPresent(SUBMIT_BTN); }

    public void clickSubmitButtonMultipleTimes() {
        for (int i = 0; i < 3; i++) {
            WebElement btn = elementUtils.firstOrNull(SUBMIT_BTN);
            if (btn != null) try { btn.click(); } catch (Exception e) { /* gone */ }
        }
    }

    public boolean isEditButtonVisible() { return elementUtils.isPresentByAccessibility("Edit"); }
    public void clickEditButton() {
        clickRequired(EDIT_BTN, "The row's Edit button", 5);
    }

    // ═══════════════════════════════════════════════════════════
    //  VALIDATION
    // ═══════════════════════════════════════════════════════════

    public boolean isFieldRequiredErrorDisplayed() {
        Boolean shown = elementUtils.waitUntil("Machine required error", 5, ElementUtils.POLL_STD, d -> {
            if (!d.findElements(ANY_REQUIRED_ERROR).isEmpty())      return Boolean.TRUE;
            if (!d.findElements(ANY_REQUIRED_ERROR_TEXT).isEmpty())  return Boolean.TRUE;
            return null;
        });
        if (shown != null) return true;
        // Fallback: still on the Add/Edit screen → Submit was blocked by validation.
        return elementUtils.isPresent(ADD_SCREEN) || elementUtils.isPresent(EDIT_SCREEN);
    }

    public boolean isMachineNameRequiredErrorDisplayed() { return isFieldRequiredErrorDisplayed(); }

    public boolean isAnyValidationErrorDisplayed() {
        return elementUtils.isPresent(ANY_REQUIRED_ERROR)
                || elementUtils.isPresent(ANY_REQUIRED_ERROR_TEXT);
    }

    /** Fast combined text+desc poll — returns the moment the toast appears (ToastUtils). */
    public boolean isToastDisplayed(String message) {
        return toastUtils.isToastDisplayed(message, 5);
    }

    // ═══════════════════════════════════════════════════════════
    //  RETURN-TO-LIST / SUCCESS SIGNALS
    // ═══════════════════════════════════════════════════════════

    /** Every readable label on screen — so a rejected Submit says WHY instead of just "not created". */
    public String visibleMessages() {
        java.util.List<String> seen = new java.util.ArrayList<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement e : driver.findElements(ANY_LABELLED)) {
                try {
                    String desc = e.getAttribute("content-desc");
                    if (desc == null || desc.isBlank()) continue;
                    desc = desc.replace(System.lineSeparator(), "/").replace("\n", "/").trim();
                    if (desc.matches(".*(Wifi|Battery|Phone|notification|Overview|Home|Back).*")) continue;
                    if (desc.length() > 60) desc = desc.substring(0, 60) + "…";
                    if (seen.size() < 25 && !seen.contains(desc)) seen.add(desc);
                } catch (Exception stale) { /* skip */ }
            }
        } finally { elementUtils.restoreImplicitWait(); }
        return String.join(" | ", seen);
    }

    /**
     * True once Submit was ACCEPTED: the Add/Edit screen is gone AND a list control is on screen.
     * A list control on its own is not proof — a bottom sheet open over a rejected form publishes
     * its own Search control, which read as "back on the list" while the form had never left.
     */
    public boolean waitForReturnToList(int timeoutSecs) {
        return elementUtils.waitUntil("Machine return to list", timeoutSecs, ElementUtils.POLL_STD, d -> {
            if (!d.findElements(ADD_SCREEN).isEmpty())  return null;
            if (!d.findElements(EDIT_SCREEN).isEmpty()) return null;
            if (!d.findElements(Locators.BOTTOM_BAR_ADD).isEmpty())    return Boolean.TRUE;
            if (!d.findElements(Locators.BOTTOM_BAR_SEARCH).isEmpty()) return Boolean.TRUE;
            if (!d.findElements(Locators.BOTTOM_BAR_FILTER).isEmpty()) return Boolean.TRUE;
            if (!d.findElements(Locators.BOTTOM_BAR_SORT).isEmpty())   return Boolean.TRUE;
            return null;
        }) != null;
    }

    public boolean isTextVisible(String text) {
        String escaped = text.replace("\"", "\\\"");
        return elementUtils.isPresentByUIAutomator("new UiSelector().textContains(\"" + escaped + "\")")
                || elementUtils.isPresentByUIAutomator("new UiSelector().descriptionContains(\"" + escaped + "\")");
    }

    // ═══════════════════════════════════════════════════════════
    //  EDIT SCREEN — ID / editability / save
    // ═══════════════════════════════════════════════════════════

    public boolean isMachineIdVisible() { return elementUtils.waitForPresence(MACHINE_ID, 6); }

    protected boolean isEditTextEditable(By locator) {
        elementUtils.disableImplicitWait();
        try {
            WebElement el = elementUtils.firstOrNull(locator);
            return el != null && el.isEnabled();
        } catch (Exception e) { return false; }
        finally { elementUtils.restoreImplicitWait(); }
    }

    public void clickSaveButtonMultipleTimes() {
        for (int i = 0; i < 3; i++) {
            WebElement btn = elementUtils.firstOrNull(SAVE_BTN);
            if (btn != null) try { btn.click(); } catch (Exception e) { /* gone */ }
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  VIEW SCREEN — read-only + Duplicate
    // ═══════════════════════════════════════════════════════════

    /** Any node carrying this hint, whatever class draws it. */
    protected By fieldByHint(String hint) {
        return AppiumBy.xpath("//*[starts-with(@hint,'" + hint + "')]");
    }

    /** True when no Machine field renders as an enabled EditText — i.e. the View screen is read-only. */
    public boolean hasNoEditableFieldsInView() {
        for (String hint : List.of("Machine Name", "Location", "Machine Code")) {
            WebElement field = elementUtils.waitForFirst(fieldByHint(hint), 10);
            if (field == null) {
                throw new org.openqa.selenium.NoSuchElementException(
                        "\"" + hint + "\" is not on the View Machine screen");
            }
            try {
                if (field.isEnabled()) return false;
            } catch (Exception stale) { /* re-rendered — the remaining fields still decide */ }
        }
        return true;
    }

    public boolean isDuplicateButtonVisible() { return elementUtils.isPresentByAccessibility("Duplicate"); }
    public void clickDuplicateButton() { elementUtils.clickWhenFoundByAccessibility("Duplicate", 8); }

    public boolean isConfirmationAlertPresent() {
        return elementUtils.isPresentByUIAutomator("new UiSelector().descriptionContains(\"Confirmation Alert\")")
                || elementUtils.isPresentByUIAutomator("new UiSelector().textContains(\"Confirmation Alert\")");
    }

    /** True when a Confirmation Alert shows up within the given time (it can paint a beat after the tap). */
    public boolean confirmationAlertAppearsWithin(int seconds) {
        return elementUtils.waitUntilTrue("Confirmation Alert", seconds, this::isConfirmationAlertPresent);
    }

    public void searchAndOpenView(String name) {
        searchRecord(name);
        WebElement el = getRecordByName(name);
        if (el == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "Machine record not found in the list to open: " + name);
        }
        el.click();
    }

    /**
     * Scrolls the form DOWN by a vertical swipe.
     * This Flutter form scrolls by gesture though it exposes no scrollable=true node.
     */
    public void scrollFormDown() {
        scrollDown();
    }

    // ═══════════════════════════════════════════════════════════
    //  DELETE FLOW  (locators/handling identical to the Scrap/Shift modules)
    // ═══════════════════════════════════════════════════════════

    public boolean isDeleteButtonVisible() {
        return elementUtils.isPresentByAccessibility("Delete")
                || elementUtils.isPresent(DELETE_BTN);
    }

    public boolean isDeleteConfirmationPopupDisplayed() {
        return elementUtils.waitForPresence(DELETE_CONFIRMATION_POPUP, 10, ElementUtils.POLL_FAST);
    }

    public boolean isDeleteConfirmationMessageDisplayed() {
        return elementUtils.isPresent(DELETE_CONFIRMATION_POPUP);
    }

    public boolean isDeleteConfirmationCloseButtonVisible() {
        return elementUtils.isPresentByAccessibility("X")
                || elementUtils.isPresentByAccessibility("Close")
                || elementUtils.isPresent(AppiumBy.xpath(
                        "//*[contains(@content-desc,'Delete Confirmation')]"
                        + "//android.widget.Button[not(@content-desc) or @content-desc='X' or @content-desc='Close']"))
                || elementUtils.isPresent(DELETE_BTN);
    }

    public void confirmDeleteInPopup() {
        WebElement btn = elementUtils.waitUntil("Delete confirmation button", 8, d -> {
            List<WebElement> els = d.findElements(AppiumBy.accessibilityId("Delete"));
            if (els.isEmpty()) els = d.findElements(DELETE_BTN);
            return els.isEmpty() ? null : els.get(0);
        });
        if (btn == null) return;   // confirmation already dismissed
        try { btn.click(); } catch (Exception ignored) { /* NOSONAR — confirmation already dismissed */ }
    }

    public void closeDeleteConfirmationPopup() {
        elementUtils.disableImplicitWait();
        try {
            List<WebElement> xBtns = driver.findElements(io.appium.java_client.AppiumBy.androidUIAutomator("new UiSelector().className(\"android.widget.Button\").descriptionMatches(\"X|Close|close\")"));
            if (!xBtns.isEmpty()) { xBtns.get(0).click(); return; }
            xBtns = driver.findElements(AppiumBy.xpath(
                    "//*[contains(@content-desc,'Delete Confirmation')]"
                    + "//android.widget.Button[not(@content-desc) or @content-desc='X'][1]"));
            if (!xBtns.isEmpty()) { xBtns.get(0).click(); return; }
        } catch (Exception ignored) { /* NOSONAR */ }
        finally { elementUtils.restoreImplicitWait(); }
        tapScrimToDismissOverlay();   // no X found — dismiss the dialog via outside tap (system back banned)
    }

    /** Success = a "deleted/successfully" toast OR a clean return to the Machines list screen. */
    public boolean isDeleteSuccessMessageDisplayed() {
        if (isToastDisplayed("deleted") || isToastDisplayed("Deleted")
                || isToastDisplayed("successfully")) return true;
        return waitForReturnToList(15);
    }

    // ═══════════════════════════════════════════════════════════
    //  SHARED "Select <X>" BOTTOM SHEET
    //  Operator, User, Reason and the Shift picker all open the SAME sheet, whose controls carry
    //  machineSubsList_* ids; only the row tiles differ, keyed by entity:
    //      machineSubsList_itemTile_operator_<id> | _user_<id> | _alarm_<id> | _shift_<id>
    //  Product Setup Type is the one exception: it has its own mcProdSetupList_* picker.
    //  The title is only a HEADER bar — rows, search, Select All and Submit are its SIBLINGS, so
    //  they must NOT be scoped under it. The sheet is the only thing on screen carrying them.
    //  The four entity-specific methods below all delegate here so behaviour stays in one place.
    // ═══════════════════════════════════════════════════════════


    /**
     * The sheet title node, matched as the whole content-desc plus the counter the app appends
     * once a row is ticked ("Select Users 2 selected"). Neither an exact nor a prefix match will do.
     */
    protected By sheetTitle(String title) {
        // Build 1.0.25 titles the Product Setup Type picker "Select Product Setup Types" (plural); the steps keep the
        // singular name, so that title takes an optional "s" (sanity run, 26 Nov).
        String shown = isPsTypeSheet(title) ? title + "s?" : title;
        return utilities.Locators.descriptionMatching(shown + "(\\s*\\d+ selected)?");
    }

    // "Select Product Setup Type" is the ONE exception to the shared sheet: its own mcProdSetupList_* ids.
    protected boolean isPsTypeSheet(String title)   { return PSTYPE_SHEET_TITLE.equals(title); }
    protected By sheetRows(String title)            { return isPsTypeSheet(title) ? PSTYPE_SHEET_ROWS       : SHEET_ROWS; }
    protected By sheetUnchecked(String title)       { return isPsTypeSheet(title) ? PSTYPE_SHEET_UNCHECKED  : SHEET_UNCHECKED; }
    protected By sheetChecked(String title)         { return isPsTypeSheet(title) ? PSTYPE_SHEET_CHECKED    : SHEET_CHECKED; }
    protected By sheetSubmit(String title)          { return isPsTypeSheet(title) ? PSTYPE_SHEET_SUBMIT     : SHEET_SUBMIT_BTN; }
    protected By sheetSelectAllToggle(String title) { return isPsTypeSheet(title) ? PSTYPE_SHEET_SELECT_ALL : SHEET_SELECT_ALL; }
    protected By sheetSearchField(String title)     { return isPsTypeSheet(title) ? PSTYPE_SHEET_SEARCH     : SHEET_SEARCH; }

    /** True once the named "Select <X>" bottom sheet is rendered. */
    public boolean isSheetDisplayed(String title) {
        return elementUtils.waitForPresence(sheetTitle(title), 10);
    }

    /**
     * Checks the first currently-unchecked row, then waits for it to register.
     * Flutter IGNORES .click() on these rows WITHOUT throwing, so they must be tapped by coordinates.
     */
    public void selectOneInSheet(String title) {
        elementUtils.waitForPresence(sheetRows(title), 8);
        checkOneUncheckedRow(title, countSelectedInSheet(title));
    }

    /**
     * Checks up to {@code count} DISTINCT unchecked rows and returns how many actually registered,
     * so the caller can assert the subscription list grew by exactly that many.
     */
    public int selectMultipleInSheet(String title, int count) {
        elementUtils.waitForPresence(sheetRows(title), 10);
        int selected = 0;
        for (int i = 0; i < count; i++) {
            if (!checkOneUncheckedRow(title, countSelectedInSheet(title))) break;
            selected++;
        }
        return selected;
    }

    /**
     * Checks the first unchecked row and confirms the selected count really rose to {@code before+1}.
     * Flutter rows ignore synthetic taps, so three gestures are tried in turn before giving up.
     */
    protected boolean checkOneUncheckedRow(String title, int before) {
        WebElement row = elementUtils.waitForFirst(sheetUnchecked(title), 10);
        if (row == null) return false;
        WebElement cb = checkboxOf(row);

        tapElementRealistic(cb);
        if (waitForSelectedCount(title, before + 1, 3)) return true;

        try { clickGestureElement(cb); } catch (Exception ignored) { /* try next strategy */ }
        if (waitForSelectedCount(title, before + 1, 3)) return true;

        WebElement freshRow = elementUtils.waitForFirst(sheetUnchecked(title), 3);
        if (freshRow != null) tapElementRealistic(freshRow);
        return waitForSelectedCount(title, before + 1, 3);
    }

    /** The CheckBox inside a sheet row (falls back to the row itself if none is exposed). */
    protected WebElement checkboxOf(WebElement row) {
        elementUtils.disableImplicitWait();
        try {
            java.util.List<WebElement> cbs = row.findElements(By.className("android.widget.CheckBox"));
            return cbs.isEmpty() ? row : cbs.get(0);
        } catch (Exception e) { return row; }
        finally { elementUtils.restoreImplicitWait(); }
    }

    /** Polls until at least {@code target} rows are checked; Flutter registers the selection asynchronously. */
    protected boolean waitForSelectedCount(String title, int target, int timeoutSecs) {
        return elementUtils.waitUntilTrue("selected count " + title, timeoutSecs,
                () -> countSelectedInSheet(title) >= target)
                || countSelectedInSheet(title) >= target;
    }

    /** Clicks the "Select All" / "Deselect All" toggle (coordinate tap — Flutter ignores .click()). */
    public void clickSelectAllInSheet(String title) {
        tapRequired(sheetSelectAllToggle(title), "The \"Select All\" toggle in the " + title + " sheet", 8);
    }

    /** Types into the sheet's Search field to filter rows. */
    public void searchInSheet(String title, String text) {
        WebElement field = elementUtils.waitForFirst(sheetSearchField(title), 8);
        if (field == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "The " + title + " sheet has no search field, so \"" + text + "\" was never typed"
                    + " — a filter assertion after this would judge an UNFILTERED list.");
        }
        keyboardUtils.clearField(field);
        try {
            field.sendKeys(text);
        } catch (Exception typingFailed) {
            throw new IllegalStateException("Could not type \"" + text + "\" into the " + title
                    + " sheet's search field: " + typingFailed.getMessage(), typingFailed);
        }
        // The keyboard hides the sheet's rows and Submit, so the filtered result is unreachable.
        keyboardUtils.dismissKeyboardWithoutBack();
    }

    /** Clicks the in-sheet "Submit" (global Submit as a fallback), then waits for the sheet to close. */
    public void clickSheetSubmit(String title) {
        WebElement btn = elementUtils.waitForFirst(sheetSubmit(title), 10);
        if (btn == null) btn = elementUtils.waitForFirst(AppiumBy.accessibilityId("Submit"), 5);
        if (btn == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "The " + title + " sheet has no Submit button on screen, so nothing was submitted");
        }
        tapCenter(btn);                    // Flutter ignores .click(); use a coordinate tap
        elementUtils.waitForAbsence(sheetTitle(title), 8);
    }

    /**
     * Selected-row count in the open sheet, read from the sheet's own "N selected" indicator.
     * Falls back to counting checked CheckBoxes, which the a11y tree does not always reflect.
     */
    public int countSelectedInSheet(String title) {
        elementUtils.disableImplicitWait();
        try {
            for (WebElement e : driver.findElements(utilities.Locators.descriptionContaining("selected"))) {
                String s = e.getAttribute("content-desc");
                if (s == null || s.isEmpty()) { try { s = e.getText(); } catch (Exception ignored) { s = null; } }
                if (s == null) continue;
                java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)\\s+selected").matcher(s);
                if (m.find()) return Integer.parseInt(m.group(1));
            }
            return driver.findElements(sheetChecked(title)).size();
        } catch (Exception e) { return 0; }
        finally { elementUtils.restoreImplicitWait(); }
    }

    /** True if the open sheet's Submit button is present. */
    public boolean isSheetSubmitVisible(String title) { return elementUtils.waitForPresence(sheetSubmit(title), 6); }

    /**
     * Dismisses the open sheet by tapping the scrim ABOVE it. No-op if the sheet is already gone.
     * The barrier's own .click() is ignored by Flutter WITHOUT throwing, and the barrier's centre
     * lands on the sheet itself, so neither a click nor a centre tap will do.
     */
    public void dismissSheetIfOpen(String title) {
        if (!elementUtils.isPresent(sheetTitle(title))) return;
        org.openqa.selenium.Dimension screen = viewport();
        for (int attempt = 0; attempt < 3; attempt++) {
            tapAtRealistic(screen.getWidth() / 2, scrimYAboveSheet(title, screen));
            if (elementUtils.waitForAbsence(sheetTitle(title), 4)) return;
        }
    }

    /** A y inside the scrim strip above the open sheet; falls back to the top tenth of the screen. */
    protected int scrimYAboveSheet(String title, org.openqa.selenium.Dimension screen) {
        try {
            WebElement titleNode = elementUtils.firstOrNull(sheetTitle(title));
            if (titleNode != null) {
                int top = titleNode.getRect().getY();
                if (top > 80) return top / 2;
            }
        } catch (Exception unreadable) { /* fall through to the proportional default */ }
        return (int) (screen.getHeight() * 0.10);
    }

    // ═══════════════════════════════════════════════════════════
    //  OPERATOR SUBSCRIPTION  (long-press Machine -> Action Menus -> Operator Subscription)
    // ═══════════════════════════════════════════════════════════

    public boolean isActionMenusBottomSheetDisplayed() { return elementUtils.waitForPresence(ACTION_MENUS_SHEET, 8); }

    /**
     * The options the Action Menus sheet is showing right now, as a readable list.
     * Which options appear depends on the machine's license, so "not visible" is meaningless alone.
     */
    public String visibleActionMenuOptions() {
        java.util.List<String> captions = new java.util.ArrayList<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement option : driver.findElements(ACTION_MENU_OPTIONS)) {
                try {
                    String desc = option.getAttribute("content-desc");
                    captions.add(desc == null || desc.isBlank()
                            ? String.valueOf(option.getAttribute("resource-id")) : desc.trim());
                } catch (Exception stale) { /* skip */ }
            }
        } catch (Exception sheetGone) { /* report what was collected */ }
        finally { elementUtils.restoreImplicitWait(); }
        return captions.isEmpty() ? "<the sheet showed no options>" : String.join(" | ", captions);
    }

    /** Dismisses the Action Menus sheet by tapping the scrim outside it (system back is banned). */
    public boolean dismissActionMenus() {
        if (!elementUtils.isPresent(ACTION_MENUS_SHEET)) return true;
        tapScrimToDismissOverlay();
        if (elementUtils.waitForAbsence(ACTION_MENUS_SHEET, 4)) return true;
        tapScrimToDismissOverlay();   // first tap can be dropped under load — one retry
        return elementUtils.waitForAbsence(ACTION_MENUS_SHEET, 4);
    }

    /**
     * Scrolls the Action Menus sheet until {@code optionLocator} renders; options below the fold
     * virtualize out of the tree. Idempotent — returns at once when it is already there.
     */
    protected void scrollActionMenuTo(By optionLocator, String optionDesc) {
        // Gestures only — UiScrollable.scrollIntoView crashes the UiAutomator2 instrumentation here.
        for (int i = 0; i < 8 && !elementUtils.isPresent(optionLocator); i++) scrollDown();
    }

    /**
     * Opens a subscription from the Action Menus sheet and PROVES it opened.
     * Flutter ignores .click() on these rows without throwing, so a click/catch pair never reaches
     * the tap: the sheet closing, then the view's own "+", are the only evidence the tap landed.
     */
    protected void openSubscriptionFromActionMenus(By option, String label, By openedMarker) {
        scrollActionMenuTo(option, label);
        for (int attempt = 1; attempt <= 2; attempt++) {
            WebElement opt = elementUtils.waitForFirst(option, 8);
            if (opt == null) {
                throw new org.openqa.selenium.NoSuchElementException(
                        "The Action Menus sheet does not offer \"" + label + "\". It offered: "
                        + visibleActionMenuOptions());
            }
            if (attempt == 1) { try { opt.click(); } catch (Exception ignored) { /* tap next */ } }
            else tapCenter(opt);
            if (elementUtils.waitForAbsence(ACTION_MENUS_SHEET, 6)) break;
        }
        if (!elementUtils.waitForPresence(openedMarker, 15)) {
            throw new IllegalStateException(
                    "\"" + label + "\" did not open after tapping it in the Action Menus sheet."
                    + " On screen: " + visibleMessages());
        }
    }

    public void clickOperatorSubscriptionOption() {
        openSubscriptionFromActionMenus(OPERATOR_SUB_OPTION, "Operator", OPERATOR_SUB_ADD);
    }

    /**
     * True once the Operator Subscription popup has LOADED, not merely rendered its shell.
     * The "+", header count and rows arrive a beat after the title, so wait for the "+".
     */
    public boolean isOperatorSubscriptionPopupDisplayed() {
        return elementUtils.waitForPresence(OPERATOR_SUB_POPUP, 10)
                && elementUtils.waitForPresence(OPERATOR_SUB_ADD, 10);
    }

    public void clickOperatorSubAddButton() {
        clickRequired(OPERATOR_SUB_ADD, "The Operator Subscription \"+\" button", 10);
    }

    public void clickOperatorSubscriptionSubmit() {
        submitSubscriptionPopup(OPERATOR_SUB_SUBMIT, OPERATOR_SUB_POPUP);
    }

    /**
     * Closes a subscription popup through its "X", verifying by EFFECT rather than by the
     * button's reported box: every node in these popups is painted well below where it is reported.
     */
    protected void closeSubscriptionPopup(By closeLocator, By submitLocator) {
        if (!driver.findElements(LIST_HEADER_UNIT).isEmpty()) return;   // already on the list
        if (isSelectSheetOpen()) dismissAnySelectSheet();
        WebElement btn = elementUtils.waitForFirst(closeLocator, 8);
        if (btn == null) return;

        // One aimed tap beats a blind walk: the walk cost 84-120s a scenario and crashed UiAutomator2.
        Integer delta = popupPaintOffset(submitLocator);
        if (delta != null) {
            try {
                Rectangle r = btn.getRect();
                tapAt(r.getX() + r.getWidth() / 2, r.getY() + r.getHeight() / 2 + delta);
                if (settleAfterClose()) return;
            } catch (Exception gone) { /* fall through to the walk */ }
        }

        // Fallback for a theme where the colour match fails: the original walk, but bounded.
        btn = elementUtils.waitForFirst(closeLocator, 5);
        if (btn == null) { settleAfterClose(); return; }
        tapInPopupUntil(btn, () -> isConfirmationAlertPresent()
                || !driver.findElements(LIST_HEADER_UNIT).isEmpty());
        settleAfterClose();
    }

    /** Confirms the exit dialog if it appeared and reports whether the list is back. */
    protected boolean settleAfterClose() {
        // Closing with unsaved changes raises a "Confirmation Alert" — confirm exit.
        if (isConfirmationAlertPresent()) clickConfirmationButton("Yes, Exit");
        return elementUtils.waitForPresence(LIST_HEADER_UNIT, 4);
    }

    /**
     * How far BELOW its reported box a popup node is actually painted, measured rather than assumed.
     * The navy Submit bar is the one control locatable in the pixels, so the gap it shows is the
     * whole window's error.
     */
    protected Integer popupPaintOffset(By submitLocator) {
        try {
            WebElement submit = elementUtils.firstOrNull(submitLocator);
            if (submit == null) return null;
            org.openqa.selenium.Point painted = findPaintedActionBar();
            if (painted == null) return null;
            Rectangle r = submit.getRect();
            return painted.getY() - (r.getY() + r.getHeight() / 2);
        } catch (Exception cannotMeasure) {
            return null;
        }
    }

    /** Dismisses whichever "Select <X>" sheet is open, via the scrim strip above it. */
    protected void dismissAnySelectSheet() {
        WebElement title;
        try { title = elementUtils.firstOrNull(SELECT_SHEET_ANY_TITLE); }
        catch (Exception gone) { return; }
        if (title == null) return;
        org.openqa.selenium.Dimension screen = viewport();
        for (int attempt = 0; attempt < 3; attempt++) {
            int y;
            try {
                int top = title.getRect().getY();
                y = top > 80 ? top / 2 : (int) (screen.getHeight() * 0.10);
            } catch (Exception stale) { y = (int) (screen.getHeight() * 0.10); }
            tapAtRealistic(screen.getWidth() / 2, y);
            if (elementUtils.waitForAbsence(SELECT_SHEET_ANY_TITLE, 4)) return;
            try { title = elementUtils.firstOrNull(SELECT_SHEET_ANY_TITLE); }
            catch (Exception gone) { return; }
            if (title == null) return;
        }
    }

    /**
     * Waits for a subscription popup to be GONE, by watching for the LIST to come back.
     * A positive signal on purpose: the popup leaves stale semantics behind, so its own ids can
     * still be in the tree after it has closed.
     */
    protected boolean waitForSubscriptionPopupClosed(By popupLocator, int timeoutSecs) {
        elementUtils.disableImplicitWait();
        try {
            boolean closed = elementUtils.waitUntilTrue("subscription popup closed", timeoutSecs, ElementUtils.POLL_STD,
                    () -> !driver.findElements(LIST_HEADER_UNIT).isEmpty()
                       || (driver.findElements(popupLocator).isEmpty() && !isSelectSheetOpen()));
            if (!closed) return !elementUtils.isPresent(popupLocator) && !isSelectSheetOpen();
            // A popup that went behind the "unsaved changes" alert was ABANDONED, not saved.
            return !isConfirmationAlertPresent() && !isSelectSheetOpen();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /**
     * True while ANY "Select <X>" bottom sheet is on screen.
     * A sheet drawn over a subscription popup removes the popup's nodes from the a11y tree, so
     * "the popup closed" would otherwise be satisfied by a sheet merely covering it.
     */
    protected boolean isSelectSheetOpen() {
        try {
            return !driver.findElements(SELECT_SHEET_ANY_TITLE).isEmpty();
        } catch (Exception gone) {
            return false;
        }
    }

    protected boolean submitSubscriptionPopup(By submitLocator, By popupLocator) {
        WebElement btn = elementUtils.waitForFirst(submitLocator, 10);
        if (btn == null) return false;

        // Aim at the bar the app actually painted; the box-derived walk below is only a fallback.
        org.openqa.selenium.Point painted = findPaintedActionBar();
        if (painted != null) {
            tapAt(painted.getX(), painted.getY());
            if (waitForSubscriptionPopupClosed(popupLocator, 6)) return true;
        }

        int x, y, step;
        try {
            Rectangle r = btn.getRect();
            // Walk down the LEFT of the Submit bar: each row's DELETE icon sits at the right edge, so a
            // centred walk deletes rows on the way down.
            x = r.getX() + Math.max(r.getWidth() / 6, 30);
            y = r.getY() + r.getHeight() / 2;
            step = Math.max(r.getHeight() / 2, 40);
        } catch (Exception gone) {
            return false;
        }
        // Search BOTH ways around the reported position: with one row Submit reads 736 while painted
        // near 1007, but on an empty popup it reads 1196.
        int top = statusBarHeight() + 60;                       // clear of the status bar
        int bottom = viewport().getHeight() - navBarAllowance();  // clear of the nav bar
        for (int ring = 0; ring < 8; ring++) {
            for (int sign : new int[]{1, -1}) {
                if (ring == 0 && sign == -1) continue;          // centre tapped once
                int at = y + sign * ring * step;
                if (at < top || at > bottom) continue;
                tapAt(x, at);
                if (waitForSubscriptionPopupClosed(popupLocator, 2)) return true;
                if (isConfirmationAlertPresent()) return false;  // we hit Close — stop, do not flail
            }
        }
        return false;
    }

    public boolean waitForOperatorSubscriptionPopupClosed(int timeoutSecs) {
        return waitForSubscriptionPopupClosed(OPERATOR_SUB_POPUP, timeoutSecs);
    }

    // ── Select Operators bottom sheet (delegates to the shared sheet helpers) ──
    public boolean isSelectOperatorsSheetDisplayed() { return isSheetDisplayed("Select Operators"); }
    public void selectOneOperator()                  { selectOneInSheet("Select Operators"); }
    public int selectMultipleOperators(int count)    { return selectMultipleInSheet("Select Operators", count); }
    public void clickSelectAllOperators()            { clickSelectAllInSheet("Select Operators"); }
    public void clickSelectOperatorsSubmit()         { clickSheetSubmit("Select Operators"); }

    public int countSubscribedOperators() {
        int header = parseHeaderCount(OPERATOR_SUB_HEADER);
        if (header >= 0) return header;
        elementUtils.disableImplicitWait();
        try { return driver.findElements(OPERATOR_ITEMS_IN_POPUP).size(); }
        catch (Exception e) { return 0; }
        finally { elementUtils.restoreImplicitWait(); }
    }

    public boolean waitForOperatorCountAtMost(int n, int timeoutSecs) {
        return elementUtils.waitUntilTrue("subscribed operator count", timeoutSecs, ElementUtils.POLL_STD,
                () -> countSubscribedOperators() <= n)
                || countSubscribedOperators() <= n;
    }

    /**
     * Taps a control inside a subscription popup and proves the tap took effect.
     * Same defect as {@link #submitSubscriptionPopup}: a tap computed from the element's box misses.
     */
    protected boolean tapInPopupUntil(WebElement target, java.util.function.BooleanSupplier effect) {
        int x, y, step;
        try {
            Rectangle r = target.getRect();
            x = r.getX() + r.getWidth() / 2;
            y = r.getY() + r.getHeight() / 2;
            step = Math.max(r.getHeight() / 2, 40);
        } catch (Exception gone) {
            return false;
        }
        int bottom = viewport().getHeight() - navBarAllowance();
        for (int attempt = 0; y < bottom && attempt < 10; attempt++, y += step) {
            tapAt(x, y);
            if (elementUtils.waitUntilTrue("popup tap effect", 2, effect)) return true;
            // Not yet: try a little lower.
        }
        return false;
    }

    protected boolean waitForOperatorIconsBelowOrGone(int n, int timeoutSecs) {
        return elementUtils.waitUntilTrue("operator delete icons", timeoutSecs,
                () -> { int s = driver.findElements(OPERATOR_DELETE_ICONS).size(); return s < n || s == 0; });
    }
    public void clickSelectAllUsers()            { clickSelectAllInSheet("Select Users"); }

    /** Reads the count from a popup header content-desc ("...\nAdd Operators\n5" -> 5), or -1. */
    protected int parseHeaderCount(By popupLocator) {
        WebElement popup = elementUtils.firstOrNull(popupLocator);
        if (popup == null) return -1;
        try {
            String cd = popup.getAttribute("content-desc");
            if (cd == null) return -1;
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)\\s*$").matcher(cd.trim());
            return m.find() ? Integer.parseInt(m.group(1)) : -1;
        } catch (Exception e) { return -1; }
    }

    public void clickProductSetupTypeSubscriptionOption() {
        openSubscriptionFromActionMenus(PSTYPE_SUB_OPTION, "Product Setup Type", PSTYPE_ADD);
    }

    public boolean isProductSetupTypeSubscriptionViewDisplayed() {
        // Content loads async: gate on the "+" so callers never act on a bare shell.
        return elementUtils.waitForPresence(PSTYPE_SUB_VIEW, 10)
            && elementUtils.waitForPresence(PSTYPE_ADD, 10);
    }

    public void clickPSTypeAddButton() {
        clickRequired(PSTYPE_ADD, "The Product Setup Type \"+\" button", 10);
    }

    // ── Select Product Setup Type bottom sheet (delegates to the shared sheet helpers) ──
    public boolean isSelectProductSetupTypeSheetDisplayed()   { return isSheetDisplayed("Select Product Setup Type"); }
    public int selectMultipleProductSetupTypes(int count)     { return selectMultipleInSheet("Select Product Setup Type", count); }
    public void clickSelectProductSetupTypeSubmit()           { clickSheetSubmit("Select Product Setup Type"); }

    // ── Subscribed list state ──
    public boolean hasProductSetupTypesInSubscription() {
        return elementUtils.waitForPresence(PSTYPE_ITEMS, 5);
    }

    public int countSubscribedProductSetupTypes() {
        int badge = parseBadgeCount(PSTYPE_COUNT_BADGE);
        if (badge >= 0) return badge;
        elementUtils.disableImplicitWait();
        try { return driver.findElements(PSTYPE_ITEMS).size(); }
        catch (Exception e) { return 0; }
        finally { elementUtils.restoreImplicitWait(); }
    }

    /**
     * Reads the subscribed count from the digits-only badge beside the heading, or -1 if absent.
     * The badge, not the rendered rows — the list virtualizes.
     */
    protected int parseBadgeCount(By badgeLocator) {
        WebElement badge = elementUtils.firstOrNull(badgeLocator);
        if (badge == null) return -1;
        try {
            String cd = badge.getAttribute("content-desc");
            return (cd != null && cd.trim().matches("\\d+")) ? Integer.parseInt(cd.trim()) : -1;
        } catch (Exception e) { return -1; }
    }

    /** True once the subscribed count drops below {@code n} (or reaches 0). */
    protected boolean waitForPSTypeCountBelowOrGone(int n, int timeoutSecs) {
        return elementUtils.waitUntilTrue("subscribed PSType count", timeoutSecs,
                () -> { int s = countSubscribedProductSetupTypes(); return s < n || s == 0; });
    }

    protected int timerFieldCount() {
        elementUtils.disableImplicitWait();
        try { return driver.findElements(PSTYPE_TIMER_FIELDS).size(); }
        catch (Exception e) { return 0; }
        finally { elementUtils.restoreImplicitWait(); }
    }

    /** Sets the Machine Output Timer (field index 0): open Select Duration, scroll columns, Save. */
    public void setMachineOutputTimer(int hours, int minutes, int seconds) {
        setTimerByIndex(0, hours, minutes, seconds);
    }

    /** Sets the Product Setup Timer (field index 1): open Select Duration, scroll columns, Save. */
    public void setProductSetupTimer(int hours, int minutes, int seconds) {
        setTimerByIndex(1, hours, minutes, seconds);
    }


    public void clickSelectDurationSave() {
        WebElement btn = elementUtils.waitForFirst(PSTYPE_DURATION_SAVE, 8);
        if (btn == null) btn = elementUtils.waitForFirst(AppiumBy.accessibilityId("Save"), 5);
        if (btn == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "The Select Duration popup has no Save button on screen, so the duration was not saved");
        }
        try { btn.click(); } catch (Exception e) { tapCenter(btn); }
        elementUtils.waitForAbsence(PSTYPE_DURATION_POPUP, 6);
    }
    protected void setTimerByIndex(int index, int hours, int minutes, int seconds) {
        tapTimerFieldByIndex(index);
        if (!elementUtils.waitForPresence(PSTYPE_DURATION_POPUP, 10)) return;
        setDurationSeekBar("hour", hours);
        setDurationSeekBar("min",  minutes);
        setDurationSeekBar("sec",  seconds);
        clickSelectDurationSave();
        // back on the Edit Product Setup Timer popup
        elementUtils.waitForPresence(PSTYPE_EDIT_TIMER_POPUP, 8);
    }

    public boolean isSelectDurationPopupDisplayed() {
        return elementUtils.waitForPresence(PSTYPE_DURATION_POPUP, 10);
    }

    /** Taps a timer field (0 = Machine Output, 1 = Product Setup) by bounds; they are clickable=false. */
    protected void tapTimerFieldByIndex(int index) {
        elementUtils.disableImplicitWait();
        try {
            List<WebElement> fields = driver.findElements(PSTYPE_TIMER_FIELDS);
            if (fields.size() <= index) return;
            Rectangle r = fields.get(index).getRect();
            int x = r.x + r.width  / 2;
            int y = r.y + r.height / 2;
            PointerInput touch = new PointerInput(PointerInput.Kind.TOUCH, "finger");
            Sequence tap = new Sequence(touch, 0);
            tap.addAction(touch.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
            tap.addAction(touch.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
            tap.addAction(touch.createPointerMove(Duration.ofMillis(80), PointerInput.Origin.viewport(), x, y));
            tap.addAction(touch.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
            driver.perform(List.of(tap));
        } catch (Exception ignored) { /* tolerant — caller asserts popup presence */ }
        finally { elementUtils.restoreImplicitWait(); }
    }

    /** Scrolls a drum-picker column (hour/min/sec) bottom-to-top to a target value (~4 items/swipe). */
    protected void setDurationSeekBar(String unitDesc, int value) {
        if (value <= 0) return;
        elementUtils.disableImplicitWait();
        try {
            WebElement bar = elementUtils.waitForFirst(AppiumBy.androidUIAutomator(
                    "new UiSelector().className(\"android.widget.SeekBar\")"
                    + ".descriptionContains(\"" + unitDesc + "\")"), 5);
            if (bar == null) return;
            Rectangle r    = bar.getRect();
            int x          = r.x + r.width  / 2;
            int midY       = r.y + r.height / 2;
            int itemHeight = (r.height - 20) / 4;
            // Step one item at a time: a drag flings the wheel past its target (30 landed on 37-41).
            for (int i = 0; i < value; i++) {
                swipeDurationColumn(x, midY + itemHeight / 2, midY - itemHeight / 2, 120);
            }
        } finally { elementUtils.restoreImplicitWait(); }
    }

    protected void swipeDurationColumn(int x, int startY, int endY, int durationMs) {
        PointerInput touch = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(touch, 0);
        swipe.addAction(touch.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, startY));
        swipe.addAction(touch.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(touch.createPointerMove(Duration.ofMillis(durationMs), PointerInput.Origin.viewport(), x, endY));
        swipe.addAction(touch.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(swipe));
        elementUtils.waitForPresence(PSTYPE_DURATION_POPUP, 1);
    }

    /** Cheap empty signal (no fling): placeholder present, or no delete icons rendered. */
    protected boolean isReasonsEmptyQuick() {
        return !driver.findElements(REASON_NO_RESULTS).isEmpty()
            || driver.findElements(REASON_DELETE_ICONS).isEmpty();
    }

    protected WebElement firstReasonRow() {
        // Rows render a beat AFTER the badge and "+", so wait for the row rather than bailing early.
        return elementUtils.waitForFirst(REASON_ITEMS, 10);
    }

    protected By reasonToggleLocator(String label) {
        return utilities.Locators.classWithDescriptionStartingWith("android.view.View", label);
    }

    /** Scrolls the Edit Reason Timeout popup so the hour/min/sec columns are fully on screen. No-op once visible. */
    protected void scrollReasonTimeoutPickerIntoView() {
        elementUtils.disableImplicitWait();
        try {
            int screenH = driver.manage().window().getSize().getHeight();
            for (int i = 0; i < 6; i++) {
                List<WebElement> bars = driver.findElements(REASON_TIMEOUT_PICKER);
                if (!bars.isEmpty()) {
                    Rectangle r = bars.get(0).getRect();
                    // Fully visible (bottom of the columns within the viewport) — done.
                    if (r.y >= 0 && r.y + r.height <= screenH) return;
                }
                scrollDown();
            }
        } catch (Exception ignored) { /* best-effort scroll; setDurationSeekBar re-locates */ }
        finally { elementUtils.restoreImplicitWait(); }
    }
}
