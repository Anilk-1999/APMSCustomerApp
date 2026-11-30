package pageObject.configurations.reasons;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import pageObject.BasePage;
import utilities.ElementUtils;
import utilities.Locators;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class ReasonCreatePage extends BasePage {

    public ReasonCreatePage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — LIST SCREEN
    // ═══════════════════════════════════════════════════════════

    protected static final By ADD_BTN     = Locators.BOTTOM_BAR_ADD;
    protected static final By SEARCH_BTN  = Locators.BOTTOM_BAR_SEARCH;
    protected static final By SORT_BTN    = Locators.BOTTOM_BAR_SORT;
    protected static final By FILTER_BTN  = Locators.BOTTOM_BAR_FILTER;
    protected static final By ROWS        = Locators.idMatching("reasonWidget_row_[0-9]+");
    protected static final By ROW_EDIT    = Locators.idMatching("reasonWidget_row_[0-9]+_edit");
    protected static final By ROW_DELETE  = Locators.idMatching("reasonWidget_row_[0-9]+_delete");
    protected static final By LIST_HEADER = Locators.descriptionContaining("All Reasons In The Unit");
    protected static final By NO_RESULTS  = Locators.NO_RESULTS;
    protected static final By EDIT_TEXT   = By.className("android.widget.EditText");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — ADD / EDIT / VIEW POPUP
    // ═══════════════════════════════════════════════════════════

    protected static final By ADD_POPUP  = AppiumBy.accessibilityId("Add New Reason");
    protected static final By EDIT_POPUP = AppiumBy.accessibilityId("Edit Reason");
    protected static final By VIEW_POPUP = AppiumBy.accessibilityId("View Reason");

    protected static final By CLOSE_BTN      = Locators.POPUP_TITLE_CLOSE;
    protected static final By SUBMIT_BTN     = Locators.id("addNewPage_submitBtn");
    protected static final By REASON_ID      = Locators.descriptionMatching("#ALA[0-9]+");
    protected static final By STATUS_CONTROL = Locators.idMatching("addNewPage_status.*");
    protected static final By IMAGE_TILE     = Locators.id("addNewPage_addImageTile");

    protected static final By NAME_DROPDOWN  = Locators.id("addNewPage_reasonNameDropdown");
    protected static final By NAME_FIELD     = Locators.id("addNewPage_reasonNameField");
    protected static final By GROUP_DROPDOWN = Locators.id("addNewPage_reasonGroupDropdown");
    protected static final By TIMEOUT_SWITCH = Locators.id("addNewPage_timeoutSwitch");
    protected static final By TIMEOUT_TILE   = Locators.descriptionStartingWith("Timeout\n");
    protected static final By STOP_TRIGGER   = Locators.id("addNewPage_stopTriggerField");

    protected static final By MENU_BARRIER   = Locators.SCRIM_DISMISS;
    protected static final By MENU_SEARCH    = By.className("android.widget.EditText");
    protected static final By LABELLED_BUTTONS = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.Button\").descriptionMatches(\".+\")");
    protected static final By MENU_OPTIONS   = LABELLED_BUTTONS;

    protected static final By DURATION       = Locators.descriptionStartingWith("Select Duration");
    protected static final By DURATION_CLOSE = Locators.id("timerSelector_closeBtn");
    protected static final By DURATION_SAVE  = Locators.id("timerSelector_saveBtn");

    public enum Dropdown {
        NAME("Reason Name", NAME_DROPDOWN),
        GROUP("Reason Group", GROUP_DROPDOWN);

        public final String label;
        final By locator;

        Dropdown(String label, By locator) {
            this.label = label;
            this.locator = locator;
        }

        public static Dropdown of(String label) {
            return Arrays.stream(values()).filter(d -> d.label.equals(label)).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("No Reason dropdown is called '" + label + "'"));
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — REASON TYPES (picked in a sheet, listed as chips on the form)
    // ═══════════════════════════════════════════════════════════

    protected static final By TYPES_LABEL     = AppiumBy.accessibilityId("Reason Types");
    protected static final By TYPES_NOTE      = Locators.descriptionStartingWith("The Reason Group list follows");
    protected static final By TYPES_ADD_BTN   = Locators.id("addNewPage_addReasonTypeBtn");
    protected static final By TYPE_REMOVE_BTN = Locators.idMatching("addNewPage_removeReasonTypeBtn_[0-9]+");
    protected static final By TYPES_SHOW_MORE = Locators.id("addNewPage_showMoreReasonTypesBtn");
    protected static final By COUNT_BADGES    = Locators.descriptionMatching("[0-9]+");

    protected static final By TYPE_SHEET        = Locators.descriptionStartingWith("Select Reason Types");
    protected static final By TYPE_SHEET_SEARCH = Locators.id("reasonTypeSheet_searchField");
    protected static final By TYPE_SHEET_ALL    = Locators.id("reasonTypeSheet_selectAllBtn");
    protected static final By SHEET_CLEAR       = Locators.SHEET_CLEAR;
    protected static final By TYPE_SHEET_ITEMS  = Locators.idMatching("reasonTypeSheet_typeItem_[0-9]+");
    protected static final By TYPE_SHEET_SUBMIT = Locators.id("reasonTypeSheet_submitBtn");

    public static final String GROUP_NEEDS_TYPES = "Select Reason Types first";

    protected static By sheetItem(String type) {
        return AppiumBy.androidUIAutomator("new UiSelector().resourceIdMatches(\"reasonTypeSheet_typeItem_[0-9]+\")"
                + ".description(\"" + type.replace("\"", "\\\"") + "\")");
    }

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — BANNERS, CONFIRMATIONS, SORT, FILTER, NAVIGATION
    // ═══════════════════════════════════════════════════════════

    protected static final By BANNER_TITLES = Locators.descriptionMatching("(?s)(Success|Invalid|Alert).*");

    protected static final By EXIT_ALERT   = Locators.EXIT_ALERT;
    protected static final By EXIT_CONFIRM = Locators.EXIT_CONFIRM;
    protected static final By EXIT_DISMISS = Locators.EXIT_ALERT_CLOSE;

    protected static final By DELETE_POPUP   = AppiumBy.accessibilityId("Delete Confirmation");
    protected static final By DELETE_CONFIRM = Locators.id("deletePopup_deleteBtn");
    protected static final By DELETE_CLOSE   = Locators.id("deletePopup_closeBtn");

    protected static final By REVIEW_POPUP  = AppiumBy.accessibilityId("Review Deletion");
    protected static final By REVIEW_DELETE = Locators.id("configDeletion_deleteBtn");
    protected static final By REVIEW_CANCEL = Locators.id("configDeletion_cancelBtn");
    protected static final By REVIEW_NOTE   = Locators.descriptionContaining(" can be deleted");

    protected static final By SORT_APPLY   = Locators.id("reasonSort_applyBtn");
    protected static final By FILTER_APPLY = Locators.FILTER_APPLY;

    protected static final Map<String, String> SORT_KEYS = Map.of(
            "Reason Id", "alarm_id",
            "Name", "alarm_name",
            "Reason Group", "algroup_name",
            "Reason Type", "altype_name",
            "Status", "status");

    protected static final By BACK_ARROW          = Locators.BACK_BUTTON;
    protected static final By ACCOUNT_PREFERENCES = Locators.ACCOUNT_PREFERENCES_HEADER;

    // ═══════════════════════════════════════════════════════════
    //  THE ROW MODEL
    // ═══════════════════════════════════════════════════════════

    public record ReasonRow(String id, String name, String status, String group, List<String> types) {

        static ReasonRow parse(String desc) {
            if (desc == null) return null;
            String[] lines = desc.split("\n");
            if (lines.length < 7 || !lines[0].trim().matches("#ALA[0-9]+")) return null;
            return new ReasonRow(lines[0].trim(), lines[1].trim(), lines[2].trim(), valueBefore(lines, "Reason Group"),
                    splitTypes(valueBefore(lines, "Reason Type")));
        }

        public String firstType() {
            return types.isEmpty() ? "" : types.get(0);
        }

        private static List<String> splitTypes(String shown) {
            return shown.isEmpty() ? List.of() : Arrays.stream(shown.split(",")).map(String::trim).toList();
        }

        private static String valueBefore(String[] lines, String label) {
            for (int i = 3; i < lines.length; i++) {
                if (lines[i].trim().equals(label)) return lines[i - 1].trim();
            }
            return "";
        }

        public int idNumber() {
            return Integer.parseInt(id.replaceAll("[^0-9]", ""));
        }
    }

    public static String typesText(java.util.Collection<String> types) {
        return types.stream().map(String::trim).filter(t -> !t.isEmpty()).sorted().collect(java.util.stream.Collectors.joining(", "));
    }

    public static List<String> typesList(String commaSeparated) {
        return Arrays.stream(commaSeparated.split(",")).map(String::trim).filter(t -> !t.isEmpty()).toList();
    }

    // ═══════════════════════════════════════════════════════════
    //  SHARED HELPERS
    // ═══════════════════════════════════════════════════════════

    protected List<WebElement> findAll(By locator) {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(locator);
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    protected WebElement required(By locator, String what, int timeoutSecs) {
        WebElement element = elementUtils.waitForFirst(locator, timeoutSecs);
        if (element == null) {
            throw new NoSuchElementException(what + " not found (" + locator + ")");
        }
        return element;
    }

    protected void tapRealistic(By locator, String what, int timeoutSecs) {
        actionHelper.tapElementRealistic(required(locator, what, timeoutSecs));
    }

    protected <T> T poll(int timeoutSecs, Supplier<T> read, Predicate<T> done) {
        T first = read.get();
        if (done.test(first)) return first;
        return elementUtils.waitForValue("Reasons poll", timeoutSecs, ElementUtils.POLL_STD, read, done);
    }

    protected void closeKeyboard() {
        keyboardUtils.dismissKeyboardWithoutBack();
    }

    protected String labelsOnScreen() {
        List<String> labels = new ArrayList<>();
        for (WebElement e : findAll(Locators.descriptionMatching(".+"))) {
            try {
                String d = e.getAttribute("content-desc");
                if (!d.contains("notification") && labels.size() < 15) labels.add(d.replace("\n", " / "));
            } catch (Exception stale) {
                return String.join(" | ", labels);
            }
        }
        return String.join(" | ", labels);
    }

    protected static String attr(WebElement element, String name) {
        String value = element.getAttribute(name);
        return value == null ? "" : value;
    }

    protected void tapCloseX(String what) {
        Rectangle r = required(CLOSE_BTN, what, 10).getRect();
        int y = Math.min(Math.max(r.getY() + r.getHeight() / 2, statusBarHeight() + 12), r.getY() + r.getHeight() - 4);
        actionHelper.tapAtRealistic(r.getX() + r.getWidth() / 2, y);
    }

    // ═══════════════════════════════════════════════════════════
    //  LIST SCREEN
    // ═══════════════════════════════════════════════════════════

    public void clickAddButton() {
        tapRealistic(ADD_BTN, "Add button on the Reasons list", 10);
        if (!elementUtils.waitForPresence(ADD_POPUP, 15)) {
            throw new IllegalStateException("Add New Reason popup did not open. On screen: " + labelsOnScreen());
        }
    }

    public void clickAddButtonTwiceQuickly() {
        doubleClickGestureElement(required(ADD_BTN, "Add button on the Reasons list", 10));
    }

    public int addPopupCount() {
        elementUtils.waitForPresence(ADD_POPUP, 15);
        return findAll(ADD_POPUP).size();
    }

    public boolean isListScreenDisplayed() { return elementUtils.waitForPresence(ADD_BTN, 15); }

    public boolean isListButtonVisible(String which) {
        By button = switch (which) {
            case "Search" -> SEARCH_BTN;
            case "Add"    -> ADD_BTN;
            case "Sort"   -> SORT_BTN;
            case "Filter" -> FILTER_BTN;
            default -> throw new IllegalArgumentException("The Reasons list has no '" + which + "' button");
        };
        return elementUtils.waitForPresence(button, 5);
    }

    public boolean verifyReturnedToList() {
        return poll(15, this::isOnReasonList, Boolean::booleanValue);
    }

    protected boolean isOnReasonList() {
        if (isAnyPopupOpenNow() || !findAll(EXIT_ALERT).isEmpty() || !findAll(DELETE_POPUP).isEmpty() || !findAll(REVIEW_POPUP).isEmpty()) {
            return false;
        }
        return !findAll(ROWS).isEmpty() || !findAll(ADD_BTN).isEmpty() || !findAll(SEARCH_BTN).isEmpty()
                || !findAll(EDIT_TEXT).isEmpty();
    }

    public String headerText() {
        WebElement header = elementUtils.waitForFirst(LIST_HEADER, 10);
        return header == null ? null : header.getAttribute("content-desc");
    }

    public int headerCount() {
        WebElement header = elementUtils.firstOrNull(LIST_HEADER);
        if (header == null) return -1;
        try {
            String[] lines = header.getAttribute("content-desc").split("\n");
            return lines.length > 1 ? Integer.parseInt(lines[1].trim()) : -1;
        } catch (Exception unreadable) {
            return -1;
        }
    }

    public int waitForHeaderCount(Predicate<Integer> done, int timeoutSecs) {
        return poll(timeoutSecs, this::headerCount, done);
    }

    /** The header count once the list behind it has loaded (see BasePage.settledHeaderCount). */
    public int settledCount() {
        return settledHeaderCount("Reasons", this::headerCount, ROWS, 10);
    }

    public boolean isNoResultsShown() { return elementUtils.isPresent(NO_RESULTS); }

    public List<ReasonRow> renderedRows() {
        List<ReasonRow> rows = new ArrayList<>();
        for (WebElement row : findAll(ROWS)) {
            try {
                ReasonRow parsed = ReasonRow.parse(row.getAttribute("content-desc"));
                if (parsed != null) rows.add(parsed);
            } catch (Exception rebuilt) {
                return poll(3, this::renderedRowsStrict, r -> true);
            }
        }
        return rows;
    }

    protected List<ReasonRow> renderedRowsStrict() {
        List<ReasonRow> rows = new ArrayList<>();
        for (WebElement row : findAll(ROWS)) {
            try {
                ReasonRow parsed = ReasonRow.parse(row.getAttribute("content-desc"));
                if (parsed != null) rows.add(parsed);
            } catch (Exception rebuiltAgain) {
                throw new IllegalStateException("The Reasons list kept rebuilding while it was being read");
            }
        }
        return rows;
    }

    public List<ReasonRow> waitForRows(Predicate<List<ReasonRow>> done, int timeoutSecs) {
        return poll(timeoutSecs, this::renderedRows, done);
    }

    protected WebElement rowElement(String name, String id, boolean pending, int timeoutSecs) {
        closeKeyboard();
        return poll(timeoutSecs, () -> {
            for (WebElement row : findAll(ROWS)) {
                try {
                    ReasonRow parsed = ReasonRow.parse(row.getAttribute("content-desc"));
                    if (parsed != null && name.equals(parsed.name()) && (id == null || id.equals(parsed.id()))
                            && pending == DELETE_PENDING.equals(parsed.status())) return row;
                } catch (Exception rebuilt) {
                    return null;
                }
            }
            return null;
        }, row -> row != null);
    }

    protected WebElement requiredRow(String name, String id) {
        WebElement row = rowElement(name, id, false, 10);
        if (row == null) throw new NoSuchElementException("Reason '" + name + "' " + (id == null ? "" : id) + " is not listed");
        return row;
    }

    protected WebElement requiredPendingRow(String name, String id) {
        WebElement row = rowElement(name, id, true, 10);
        if (row == null) throw new NoSuchElementException("Reason '" + name + "' " + id + " is not listed as " + DELETE_PENDING);
        return row;
    }

    // ═══════════════════════════════════════════════════════════
    //  SEARCH + OPENING A RECORD
    // ═══════════════════════════════════════════════════════════

    public void enterSearchText(String text) { searchUtils.typeSearchText(text); }

    public boolean isSearchOpen() { return searchUtils.isSearchOpen(); }

    public void searchFor(String text) {
        searchUtils.ensureSearchClosed();
        searchUtils.searchRecord(text);
        closeKeyboard();
    }

    public void closeSearch() {
        searchUtils.ensureSearchClosed();
    }

    public void clickRecord(String name, String id) {
        actionHelper.tapElementRealistic(requiredRow(name, id));
        if (!elementUtils.waitForPresence(VIEW_POPUP, 15)) {
            throw new IllegalStateException("View Reason did not open after tapping '" + name + "'");
        }
        waitForValuesLoaded();
    }

    public void clickRecordTwiceQuickly(String name, String id) {
        doubleClickGestureElement(requiredRow(name, id));
    }

    public int viewPopupCount() {
        elementUtils.waitForPresence(VIEW_POPUP, 15);
        return findAll(VIEW_POPUP).size();
    }

    protected void waitForValuesLoaded() {
        if (poll(10, this::reasonName, v -> !v.isEmpty()).isEmpty()) {
            throw new IllegalStateException("The Reason popup opened but its Reason Name never loaded. On screen: " + labelsOnScreen());
        }
    }

    public void swipeRecord(String name, String id) {
        WebElement row = requiredRow(name, id);
        swipeRightToLeft(row);
        if (!elementUtils.waitForPresence(ROW_EDIT, 5)) {
            WebElement again = requiredRow(name, id);
            swipeRightToLeft(again);
            if (!elementUtils.waitForPresence(ROW_EDIT, 5)) {
                throw new IllegalStateException("Swiping Reason '" + name + "' revealed no Edit or Delete");
            }
        }
    }

    public void tapPendingRow(String name, String id) {
        actionHelper.tapElementRealistic(requiredPendingRow(name, id));
    }

    public void swipePendingRow(String name, String id) {
        swipeRightToLeft(requiredPendingRow(name, id));
    }

    public boolean waitForAnyPopup(int timeoutSecs) {
        return poll(timeoutSecs, this::isAnyPopupOpenNow, Boolean::booleanValue);
    }

    public boolean isRowEditShown() { return elementUtils.waitForPresence(ROW_EDIT, 3); }

    public boolean isRowDeleteShown() { return elementUtils.waitForPresence(ROW_DELETE, 3); }

    public void clickRowEdit() {
        tapRealistic(ROW_EDIT, "Edit on the swiped Reason row", 5);
        if (!elementUtils.waitForPresence(EDIT_POPUP, 15)) {
            throw new IllegalStateException("Edit Reason did not open. On screen: " + labelsOnScreen());
        }
        waitForValuesLoaded();
    }

    public void clickRowDelete() {
        tapRealistic(ROW_DELETE, "Delete on the swiped Reason row", 5);
        if (!elementUtils.waitForPresence(DELETE_POPUP, 8)) {
            throw new IllegalStateException("Delete on the Reason row raised no Delete Confirmation. On screen: " + labelsOnScreen());
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  POPUP — FIELDS
    // ═══════════════════════════════════════════════════════════

    public String dropdownLabel(Dropdown dropdown) {
        return attr(required(dropdown.locator, dropdown.label + " dropdown", 10), "content-desc");
    }

    public String dropdownValue(Dropdown dropdown) {
        if (dropdown == Dropdown.NAME && findAll(NAME_DROPDOWN).isEmpty()) return reasonName();
        String[] lines = dropdownLabel(dropdown).split("\n");
        if (lines.length < 2) return "";
        String value = lines[1].replace(", This field is required", "").trim();
        return value.equals("No data available") || value.equals(GROUP_NEEDS_TYPES) ? "" : value;
    }

    public String dropdownHint(Dropdown dropdown) {
        if (dropdown == Dropdown.NAME && findAll(NAME_DROPDOWN).isEmpty()) return attr(required(NAME_FIELD, "Reason Name field", 10), "hint");
        return dropdownLabel(dropdown).split("\n")[0].replace(", This field is required", "");
    }

    public String waitForDropdownLabel(Dropdown dropdown, Predicate<String> done, int timeoutSecs) {
        return poll(timeoutSecs, () -> dropdownLabel(dropdown).replace("\n", " / "), done);
    }

    public boolean isDropdownClickable(Dropdown dropdown) {
        if (dropdown == Dropdown.NAME && findAll(NAME_DROPDOWN).isEmpty()) return false;
        return "true".equals(attr(required(dropdown.locator, dropdown.label + " dropdown", 10), "clickable"));
    }

    public String reasonName() {
        List<WebElement> field = findAll(NAME_FIELD);
        if (!field.isEmpty()) return attr(field.get(0), "text").trim();
        List<WebElement> dropdown = findAll(NAME_DROPDOWN);
        if (dropdown.isEmpty()) return "";
        String[] lines = attr(dropdown.get(0), "content-desc").split("\n");
        return lines.length > 1 ? lines[1].replace(", This field is required", "").trim() : "";
    }

    public boolean isReasonNameReadOnly() {
        List<WebElement> field = findAll(NAME_FIELD);
        if (field.isEmpty()) return false;
        return !field.get(0).isEnabled() && !"android.widget.EditText".equals(attr(field.get(0), "className"));
    }

    public void tapReasonNameField() {
        tapRealistic(NAME_FIELD, "Reason Name field", 5);
    }

    public boolean isKeyboardOpenWithin(int timeoutSecs) {
        return poll(timeoutSecs, keyboardUtils::isKeyboardVisible, Boolean::booleanValue);
    }

    public boolean isTextShown(String text) {
        return elementUtils.waitForPresence(AppiumBy.accessibilityId(text), 5);
    }

    public String popupReasonId() {
        WebElement id = elementUtils.waitForFirst(REASON_ID, 10);
        return id == null ? null : id.getAttribute("content-desc");
    }

    public boolean offersStatusControl() {
        return !findAll(STATUS_CONTROL).isEmpty() || !findAll(AppiumBy.accessibilityId("Status")).isEmpty();
    }

    public boolean isImageTileShown() { return elementUtils.waitForPresence(IMAGE_TILE, 5); }

    public String timeoutNote() {
        WebElement tile = required(TIMEOUT_TILE, "the Timeout row", 5);
        String[] lines = attr(tile, "content-desc").split("\n");
        return lines.length > 1 ? lines[1].trim() : "";
    }

    // ═══════════════════════════════════════════════════════════
    //  POPUP — DROPDOWN MENUS
    // ═══════════════════════════════════════════════════════════

    public boolean waitForDropdownClickable(Dropdown dropdown, int timeoutSecs) {
        return poll(timeoutSecs, () -> isDropdownClickable(dropdown), Boolean::booleanValue);
    }

    public void openDropdown(Dropdown dropdown) {
        closeKeyboard();
        if (dropdown == Dropdown.GROUP && !waitForDropdownClickable(Dropdown.GROUP, 10)) {
            throw new IllegalStateException("The Reason Group dropdown never became clickable. It reads '"
                    + dropdownLabel(Dropdown.GROUP).replace("\n", " / ") + "'");
        }
        tapRealistic(dropdown.locator, dropdown.label + " dropdown", 10);
        if (!elementUtils.waitForPresence(MENU_BARRIER, 8)) {
            throw new IllegalStateException("The " + dropdown.label + " dropdown did not open. On screen: " + labelsOnScreen());
        }
    }

    public boolean isMenuOpen() { return elementUtils.waitForPresence(MENU_BARRIER, 3); }

    public boolean isMenuOpenNow() { return !findAll(MENU_BARRIER).isEmpty(); }

    public boolean menuHasSearch() { return !findAll(MENU_SEARCH).isEmpty(); }

    public List<String> menuOptionsShown() {
        List<String> options = new ArrayList<>();
        for (WebElement o : findAll(MENU_OPTIONS)) {
            try {
                String d = attr(o, "content-desc");
                if (!isFormControl(d)) options.add(d.replace("\n", " / "));
            } catch (Exception rebuilt) {
                return options;
            }
        }
        return options;
    }

    protected static boolean isFormControl(String desc) {
        return desc.isEmpty() || desc.equals("Dismiss") || desc.startsWith("Reason Name") || desc.startsWith("Reason Group")
                || desc.equals("Submit") || desc.equals("Save") || desc.equals("Add Image");
    }

    public boolean isOptionOffered(String option) {
        if (!menuHasSearch()) return allMenuOptions().contains(option);
        WebElement field = searchMenu(option);
        boolean offered = poll(5, () -> menuOptionsShown().contains(option), Boolean::booleanValue);
        keyboardUtils.clearField(field);
        closeKeyboard();
        if (!poll(3, () -> !findAll(MENU_SEARCH).isEmpty(), Boolean::booleanValue)) {
            String quoted = option.replace("\\", "\\\\").replace("\"", "\\\"");
            List<WebElement> typed = findAll(AppiumBy.androidUIAutomator(
                    "new UiSelector().className(\"android.widget.EditText\").text(\"" + quoted + "\")"));
            if (!typed.isEmpty()) keyboardUtils.clearField(typed.get(0));
            closeKeyboard();
        }
        if (!poll(5, () -> !findAll(MENU_SEARCH).isEmpty(), Boolean::booleanValue)) {
            throw new IllegalStateException("The dropdown's search still holds '" + option + "' after being cleared");
        }
        return offered;
    }

    protected void scrollMenuToTop() {
        for (int drag = 0; drag < 20; drag++) {
            List<WebElement> options = menuOptionElements();
            if (options.size() < 2) return;
            String firstBefore = attr(options.get(0), "content-desc");
            Rectangle first = options.get(0).getRect();
            Rectangle last = options.get(options.size() - 1).getRect();
            dragFromTo(first.getX() + first.getWidth() / 2, first.getY() + 10, last.getX() + last.getWidth() / 2, last.getY() - 10);
            List<WebElement> now = poll(2, this::menuOptionElements, o -> !o.isEmpty());
            if (now.isEmpty() || attr(now.get(0), "content-desc").equals(firstBefore)) return;
        }
    }

    public List<String> allMenuOptions() {
        scrollMenuToTop();
        Set<String> seen = new LinkedHashSet<>(menuOptionsShown());
        for (int drag = 0; drag < 20; drag++) {
            List<WebElement> options = menuOptionElements();
            if (options.size() < 2) break;
            Rectangle last = options.get(options.size() - 1).getRect();
            Rectangle first = options.get(0).getRect();
            dragFromTo(last.getX() + last.getWidth() / 2, last.getY() - 10, first.getX() + first.getWidth() / 2, first.getY() + 10);
            List<String> now = poll(2, this::menuOptionsShown, shown -> !seen.containsAll(shown));
            if (!seen.addAll(now)) break;
        }
        return new ArrayList<>(seen);
    }

    protected List<WebElement> menuOptionElements() {
        List<WebElement> options = new ArrayList<>();
        for (WebElement o : findAll(MENU_OPTIONS)) {
            try {
                if (!isFormControl(attr(o, "content-desc"))) options.add(o);
            } catch (Exception rebuilt) {
                return options;
            }
        }
        return options;
    }

    public WebElement searchMenu(String term) {
        WebElement field = required(MENU_SEARCH, "the dropdown's Search field", 5);
        keyboardUtils.clearAndType(field, term);
        closeKeyboard();
        return field;
    }

    public void chooseOption(Dropdown dropdown, String option) {
        if (!isMenuOpenNow()) openDropdown(dropdown);
        WebElement target = poll(1, () -> fullyShownOption(option), o -> o != null);
        if (target == null && menuHasSearch()) {
            searchMenu(option);
            target = poll(8, () -> fullyShownOption(option), o -> o != null);
        }
        for (int drag = 0; target == null && drag < 20; drag++) {
            List<WebElement> options = menuOptionElements();
            if (options.size() < 2) break;
            Rectangle last = options.get(options.size() - 1).getRect();
            Rectangle first = options.get(0).getRect();
            dragFromTo(last.getX() + last.getWidth() / 2, last.getY() - 10, first.getX() + first.getWidth() / 2, first.getY() + 10);
            target = poll(2, () -> fullyShownOption(option), o -> o != null);
        }
        if (target == null) {
            throw new NoSuchElementException("The " + dropdown.label + " dropdown offers no '" + option + "'. Shown: " + menuOptionsShown());
        }
        actionHelper.tapElementRealistic(target);
        if (!poll(8, () -> !isMenuOpenNow() && option.equals(dropdownValue(dropdown)), Boolean::booleanValue)) {
            throw new IllegalStateException("Chose '" + option + "' but " + dropdown.label + " reads '"
                    + dropdownLabel(dropdown).replace("\n", " / ") + "'");
        }
    }

    protected WebElement fullyShownOption(String option) {
        for (WebElement o : findAll(MENU_OPTIONS)) {
            try {
                if (option.equals(attr(o, "content-desc")) && o.getRect().getHeight() >= 40) return o;
            } catch (Exception rebuilt) {
                return null;
            }
        }
        return null;
    }

    public void dismissMenu() {
        closeKeyboard();
        if (!isMenuOpenNow()) return;
        actionHelper.tapAtRealistic(screenSize().getWidth() / 2, statusBarHeight() + 60);
        if (!elementUtils.waitForAbsence(MENU_BARRIER, 6)) {
            throw new IllegalStateException("The dropdown stayed open after tapping outside it");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  POPUP — REASON TYPES ON THE FORM
    // ═══════════════════════════════════════════════════════════

    public int reasonTypesCount() {
        Rectangle label = required(TYPES_LABEL, "the Reason Types label", 10).getRect();
        for (WebElement badge : findAll(COUNT_BADGES)) {
            Rectangle b = badge.getRect();
            int centre = b.getY() + b.getHeight() / 2;
            if (centre >= label.getY() && centre <= label.getY() + label.getHeight()) {
                return Integer.parseInt(attr(badge, "content-desc").trim());
            }
        }
        throw new NoSuchElementException("The Reason Types label shows no count");
    }

    public String reasonTypesNote() {
        return attr(required(TYPES_NOTE, "the note under Reason Types", 5), "content-desc");
    }

    public List<String> shownReasonTypes() {
        return poll(3, this::readTypeChips, chips -> chips != null);
    }

    public List<String> pickedReasonTypes() {
        if (showMoreCaption().startsWith("Show More")) tapShowMore();
        return shownReasonTypes();
    }

    public String showMoreCaption() {
        List<WebElement> button = findAll(TYPES_SHOW_MORE);
        return button.isEmpty() ? "" : attr(button.get(0), "content-desc");
    }

    public void tapShowMore() {
        String before = showMoreCaption();
        tapRealistic(TYPES_SHOW_MORE, "the Show More / Show Less button under Reason Types", 5);
        if (poll(5, this::showMoreCaption, caption -> !caption.equals(before)).equals(before)) {
            throw new IllegalStateException("'" + before + "' under Reason Types did not change after a tap");
        }
    }

    public boolean canChangeReasonTypes() {
        return offersAddTypeButton() || typeRemoveButtonCount() > 0;
    }

    public boolean offersAddTypeButton() { return !findAll(TYPES_ADD_BTN).isEmpty(); }

    public int typeRemoveButtonCount() { return findAll(TYPE_REMOVE_BTN).size(); }

    public void removeReasonType(String type) {
        if (!shownReasonTypes().contains(type) && showMoreCaption().startsWith("Show More")) tapShowMore();
        Rectangle chip = typeChip(type).getRect();
        actionHelper.tapElementRealistic(removeButtonInside(chip, type));
        if (poll(5, () -> shownReasonTypes().contains(type), shown -> !shown)) {
            throw new IllegalStateException("Reason Type '" + type + "' is still picked after its remove button. Picked: " + shownReasonTypes());
        }
    }

    public void setReasonTypes(List<String> wanted) {
        openReasonTypesSheet();
        for (String type : wanted) {
            if (!isReasonTypeTicked(type)) tickReasonType(type);
        }
        for (String type : reasonTypesOffered()) {
            if (!wanted.contains(type) && isReasonTypeTicked(type)) tickReasonType(type);
        }
        submitReasonTypesSheet();
        List<String> picked = pickedReasonTypes();
        if (!typesText(picked).equals(typesText(wanted))) {
            throw new IllegalStateException("Picked the Reason Types " + wanted + " but the form lists " + picked);
        }
    }

    protected List<String> readTypeChips() {
        List<String> types = new ArrayList<>();
        try {
            for (WebElement chip : typeChips()) types.add(attr(chip, "content-desc"));
        } catch (org.openqa.selenium.StaleElementReferenceException rebuilt) {
            return null;
        }
        return types;
    }

    protected List<WebElement> typeChips() {
        int top = required(TYPES_LABEL, "the Reason Types label", 10).getRect().getY();
        int bottom = required(GROUP_DROPDOWN, "Reason Group dropdown", 5).getRect().getY();
        List<WebElement> chips = new ArrayList<>();
        for (WebElement button : findAll(LABELLED_BUTTONS)) {
            Rectangle r = button.getRect();
            if (attr(button, "resource-id").isEmpty() && r.getY() > top && r.getY() + r.getHeight() <= bottom) chips.add(button);
        }
        return chips;
    }

    protected WebElement typeChip(String type) {
        for (WebElement chip : typeChips()) {
            if (type.equals(attr(chip, "content-desc"))) return chip;
        }
        throw new NoSuchElementException("Reason Type '" + type + "' is not picked. Picked: " + shownReasonTypes());
    }

    protected WebElement removeButtonInside(Rectangle chip, String type) {
        for (WebElement remove : findAll(TYPE_REMOVE_BTN)) {
            Rectangle r = remove.getRect();
            int centre = r.getY() + r.getHeight() / 2;
            if (centre > chip.getY() && centre < chip.getY() + chip.getHeight()) return remove;
        }
        throw new NoSuchElementException("Reason Type '" + type + "' has no remove button");
    }

    // ═══════════════════════════════════════════════════════════
    //  POPUP — SELECT REASON TYPES SHEET
    // ═══════════════════════════════════════════════════════════

    public void openReasonTypesSheet() {
        closeKeyboard();
        tapRealistic(TYPES_ADD_BTN, "the + button beside Reason Types", 10);
        if (!elementUtils.waitForPresence(TYPE_SHEET_ITEMS, 8)) {
            throw new IllegalStateException("Select Reason Types did not open. On screen: " + labelsOnScreen());
        }
    }

    public boolean waitForReasonTypesSheet(int timeoutSecs) { return elementUtils.waitForPresence(TYPE_SHEET, timeoutSecs); }

    public boolean waitForReasonTypesSheetClosed(int timeoutSecs) { return elementUtils.waitForAbsence(TYPE_SHEET, timeoutSecs); }

    public String reasonTypesSheetTitle() {
        return attr(required(TYPE_SHEET, "Select Reason Types", 5), "content-desc").replace("\n", " / ");
    }

    public boolean reasonTypesSheetHasSearch() { return elementUtils.isPresent(TYPE_SHEET_SEARCH); }

    public List<String> reasonTypesOffered() {
        List<String> types = new ArrayList<>();
        for (WebElement item : findAll(TYPE_SHEET_ITEMS)) types.add(attr(item, "content-desc"));
        return types;
    }

    public boolean isReasonTypeTicked(String type) {
        return "true".equals(attr(checkboxOf(sheetItemElement(type)), "checked"));
    }

    public List<String> tickedReasonTypes() {
        List<String> ticked = new ArrayList<>();
        for (String type : reasonTypesOffered()) {
            if (isReasonTypeTicked(type)) ticked.add(type);
        }
        return ticked;
    }

    public void tickReasonType(String type) {
        boolean before = isReasonTypeTicked(type);
        actionHelper.tapElementRealistic(sheetItemElement(type));
        if (poll(5, () -> isReasonTypeTicked(type), ticked -> ticked != before) == before) {
            throw new IllegalStateException("Tapping '" + type + "' in Select Reason Types did not " + (before ? "untick" : "tick") + " it");
        }
    }

    public String selectAllCaption() {
        return attr(required(TYPE_SHEET_ALL, "Select All in Select Reason Types", 5), "content-desc");
    }

    public void tapSheetButton(String caption) {
        if (caption.equals("Clear")) {
            tapRealistic(SHEET_CLEAR, "Clear in Select Reason Types", 5);
            return;
        }
        if (!selectAllCaption().equals(caption)) {
            throw new IllegalStateException("Select Reason Types shows '" + selectAllCaption() + "', not '" + caption + "'");
        }
        tapRealistic(TYPE_SHEET_ALL, caption + " in Select Reason Types", 5);
        if (poll(5, this::selectAllCaption, shown -> !shown.equals(caption)).equals(caption)) {
            throw new IllegalStateException("'" + caption + "' in Select Reason Types did not change after a tap");
        }
    }

    public boolean isReasonTypesSubmitEnabled() {
        return required(TYPE_SHEET_SUBMIT, "Submit in Select Reason Types", 5).isEnabled();
    }

    public void submitReasonTypesSheet() {
        tapRealistic(TYPE_SHEET_SUBMIT, "Submit in Select Reason Types", 5);
        if (!waitForReasonTypesSheetClosed(8)) throw new IllegalStateException("Select Reason Types stayed open after Submit");
    }

    public void dismissReasonTypesSheet() {
        actionHelper.tapAtRealistic(screenSize().getWidth() / 2, statusBarHeight() + 60);
        if (!waitForReasonTypesSheetClosed(6)) throw new IllegalStateException("Select Reason Types stayed open after tapping outside it");
    }

    protected WebElement sheetItemElement(String type) {
        WebElement item = elementUtils.waitForFirst(sheetItem(type), 5);
        if (item == null) {
            throw new NoSuchElementException("Select Reason Types offers no '" + type + "'. Offered: " + reasonTypesOffered());
        }
        return item;
    }

    protected WebElement checkboxOf(WebElement item) {
        String checkboxId = attr(item, "resource-id").replace("_typeItem_", "_typeCheckbox_");
        return required(Locators.id(checkboxId), "the checkbox of '" + attr(item, "content-desc") + "'", 3);
    }

    // ═══════════════════════════════════════════════════════════
    //  POPUP — TIMEOUT AND SELECT DURATION
    // ═══════════════════════════════════════════════════════════

    public boolean isTimeoutOn() {
        closeKeyboard();
        return !findAll(STOP_TRIGGER).isEmpty();
    }

    public void setTimeout(boolean on) {
        if (isTimeoutOn() == on) throw new IllegalStateException("Timeout is already " + (on ? "on" : "off"));
        tapRealistic(TIMEOUT_SWITCH, "the Timeout switch", 5);
        boolean reached = on ? elementUtils.waitForPresence(STOP_TRIGGER, 5) : elementUtils.waitForAbsence(STOP_TRIGGER, 5);
        if (!reached) throw new IllegalStateException("Tapping Timeout did not switch it " + (on ? "on" : "off"));
    }

    public String stopTrigger() {
        return attr(required(STOP_TRIGGER, "Stop Trigger field", 5), "text").trim();
    }

    public String stopTriggerHint() {
        return attr(required(STOP_TRIGGER, "Stop Trigger field", 5), "hint");
    }

    public String waitForStopTriggerHint(Predicate<String> done, int timeoutSecs) {
        return poll(timeoutSecs, this::stopTriggerHint, done);
    }

    public boolean isStopTriggerEnabled() {
        return required(STOP_TRIGGER, "Stop Trigger field", 5).isEnabled();
    }

    public void openDuration() {
        tapRealistic(STOP_TRIGGER, "Stop Trigger field", 5);
        if (!elementUtils.waitForPresence(DURATION, 6)) throw new IllegalStateException("Select Duration did not open");
    }

    public boolean isDurationOpen(int timeoutSecs) { return elementUtils.waitForPresence(DURATION, timeoutSecs); }

    public boolean waitForDurationClosed(int timeoutSecs) { return elementUtils.waitForAbsence(DURATION, timeoutSecs); }

    public String durationTitle() {
        String[] lines = attr(required(DURATION, "Select Duration", 5), "content-desc").split("\n");
        return lines.length > 1 ? lines[1].trim() : "";
    }

    public String wheel(String unit) {
        WebElement wheel = elementUtils.firstOrNull(Locators.descriptionMatching("[0-9]+ " + unit));
        return wheel == null ? "" : attr(wheel, "content-desc");
    }

    public void setWheel(String unit, int target) {
        for (int attempt = 0; attempt < 80 && wheelValue(unit) != target; attempt++) {
            int current = wheelValue(unit);
            int notches = Math.max(-6, Math.min(6, target - current));
            dragWheel(unit, notches);
            poll(2, () -> wheelValue(unit), v -> v != current);
        }
        if (wheelValue(unit) != target) throw new IllegalStateException("The " + unit + " wheel stopped at " + wheel(unit) + ", not " + target);
    }

    protected void dragWheel(String unit, int notches) {
        Rectangle r = required(Locators.descriptionMatching("[0-9]+ " + unit), "the " + unit + " wheel", 5).getRect();
        int x = r.getX() + r.getWidth() / 2;
        int y = r.getY() + r.getHeight() / 2;
        driver.executeScript("mobile: dragGesture", Map.of("startX", x, "startY", y, "endX", x, "endY", y - notches * 50, "speed", 300));
    }

    protected int wheelValue(String unit) {
        String text = wheel(unit);
        if (text.isEmpty()) throw new NoSuchElementException("Select Duration shows no " + unit + " wheel");
        return Integer.parseInt(text.split(" ")[0]);
    }

    public void setDuration(String hhmmss) {
        String[] parts = hhmmss.split(":");
        if (parts.length != 3) throw new IllegalArgumentException("A duration is HH:MM:SS, not '" + hhmmss + "'");
        setWheel("hour", Integer.parseInt(parts[0]));
        setWheel("min", Integer.parseInt(parts[1]));
        setWheel("sec", Integer.parseInt(parts[2]));
    }

    public void closeDuration() {
        if (!elementUtils.waitForAbsence(BANNER_TITLES, 15)) throw new IllegalStateException("A banner stayed over Select Duration for 15 s");
        tapRealistic(DURATION_CLOSE, "Select Duration's X", 5);
        if (!waitForDurationClosed(5)) throw new IllegalStateException("Select Duration stayed open after its X");
    }

    public void saveDuration() {
        tapRealistic(DURATION_SAVE, "Select Duration's Save", 5);
    }

    // ═══════════════════════════════════════════════════════════
    //  SUBMIT / CLOSE / BANNERS
    // ═══════════════════════════════════════════════════════════

    public void clickSubmitButton() {
        closeKeyboard();
        tapRealistic(SUBMIT_BTN, "Submit/Save button", 10);
    }

    public void clickSubmitButtonMultipleTimes() {
        closeKeyboard();
        doubleClickGestureElement(required(SUBMIT_BTN, "Submit/Save button", 10));
    }

    public String formButtonCaption() {
        WebElement button = elementUtils.waitForFirst(SUBMIT_BTN, 5);
        return button == null ? null : button.getAttribute("content-desc");
    }

    public boolean hasFormButton() {
        return !findAll(SUBMIT_BTN).isEmpty() || !findAll(AppiumBy.accessibilityId("Save")).isEmpty()
                || !findAll(AppiumBy.accessibilityId("Submit")).isEmpty();
    }

    public boolean isCloseButtonVisible() { return elementUtils.waitForPresence(CLOSE_BTN, 5); }

    public void clickCloseButton() {
        closeKeyboard();
        if (elementUtils.isPresent(BANNER_TITLES) && !elementUtils.waitForAbsence(BANNER_TITLES, 15)) {
            throw new IllegalStateException("A banner stayed over the popup for 15 s, so its Close X could not be reached");
        }
        for (int attempt = 1; attempt <= 2; attempt++) {
            tapCloseX("popup Close (X)");
            if (poll(4, () -> isExitAlertPresentNow() || !isAnyPopupOpenNow(), Boolean::booleanValue)) return;
        }
        throw new IllegalStateException("Two taps on the popup's Close X neither closed it nor raised the Confirmation Alert");
    }

    private static final Set<String> BANNER_SNAPSHOT = new LinkedHashSet<>();
    private static long bannerSnapshotAt;

    public boolean isBannerShown(String message) {
        if (System.currentTimeMillis() - bannerSnapshotAt < 10_000 && BANNER_SNAPSHOT.remove(message)) return true;
        return elementUtils.waitUntilTrue("banner " + message, 8, () -> {
            List<String> labels = labelsInPageSource();
            if (labels.contains(message)) {
                BANNER_SNAPSHOT.clear();
                BANNER_SNAPSHOT.addAll(labels);
                BANNER_SNAPSHOT.remove(message);
                bannerSnapshotAt = System.currentTimeMillis();
                return true;
            }
            return false;
        });
    }

    private static final java.util.regex.Pattern CONTENT_DESC = java.util.regex.Pattern.compile("content-desc=\"([^\"]+)\"");

    private List<String> labelsInPageSource() {
        List<String> labels = new ArrayList<>();
        java.util.regex.Matcher m = CONTENT_DESC.matcher(driver.getPageSource());
        while (m.find()) {
            String label = m.group(1).replace("&#10;", "\n").replace("&quot;", "\"").replace("&apos;", "'")
                    .replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&");
            labels.add(label);
            // Build 1.0.25 draws a banner as one node, title over message ("Success\nRecord updated successfully"),
            // so each line counts as a label too - the title and the message are checked one by one.
            if (label.contains("\n")) {
                for (String line : label.split("\n")) labels.add(line.trim());
            }
        }
        return labels;
    }

    public String lastBannerSnapshot() {
        return String.join(" | ", BANNER_SNAPSHOT).replace("\n", " / ");
    }

    // ═══════════════════════════════════════════════════════════
    //  EXIT CONFIRMATION
    // ═══════════════════════════════════════════════════════════

    public boolean isExitAlertDisplayed(int timeoutSecs)  { return elementUtils.waitForPresence(EXIT_ALERT, timeoutSecs); }
    public boolean isExitAlertPresentNow()               { return elementUtils.isPresent(EXIT_ALERT); }
    public boolean waitForExitAlertGone(int timeoutSecs) { return elementUtils.waitForAbsence(EXIT_ALERT, timeoutSecs); }

    public void confirmExit() {
        tapRealistic(EXIT_CONFIRM, "'Yes, Exit' on the Confirmation Alert", 5);
        if (!elementUtils.waitForAbsence(EXIT_ALERT, 8)) {
            throw new IllegalStateException("The Confirmation Alert stayed open after 'Yes, Exit'");
        }
    }

    public void dismissExitAlert() {
        tapRealistic(EXIT_DISMISS, "the Confirmation Alert's close button", 5);
    }

    // ═══════════════════════════════════════════════════════════
    //  DELETE CONFIRMATION
    // ═══════════════════════════════════════════════════════════

    public boolean isDeleteConfirmationDisplayed(int timeoutSecs) { return elementUtils.waitForPresence(DELETE_POPUP, timeoutSecs); }

    public boolean waitForDeleteConfirmationClosed(int timeoutSecs) { return elementUtils.waitForAbsence(DELETE_POPUP, timeoutSecs); }

    public void confirmDelete() {
        tapRealistic(DELETE_CONFIRM, "Delete on the Delete Confirmation", 5);
        if (!elementUtils.waitForPresence(REVIEW_POPUP, 10)) {
            throw new IllegalStateException("Delete on the Delete Confirmation did not open Review Deletion. On screen: " + labelsOnScreen());
        }
    }

    public void closeDeleteConfirmation() {
        tapRealistic(DELETE_CLOSE, "the Delete Confirmation's X", 5);
        if (!waitForDeleteConfirmationClosed(5)) throw new IllegalStateException("The Delete Confirmation stayed open after its X");
    }

    public boolean isReviewDeletionDisplayed(int timeoutSecs) { return elementUtils.waitForPresence(REVIEW_POPUP, timeoutSecs); }

    public String reviewDeletionNote() {
        return attr(required(REVIEW_NOTE, "the Review Deletion note", 5), "content-desc");
    }

    public void confirmReviewDeletion() {
        tapRealistic(REVIEW_DELETE, "Delete on Review Deletion", 5);
        if (elementUtils.waitForAbsence(REVIEW_POPUP, 10)) return;
        tapRealistic(REVIEW_DELETE, "Delete on Review Deletion (second tap)", 5);
        if (!elementUtils.waitForAbsence(REVIEW_POPUP, 10)) {
            throw new IllegalStateException("Review Deletion stayed open after two taps on Delete. On screen: " + labelsOnScreen());
        }
    }

    public void cancelReviewDeletion() {
        tapRealistic(REVIEW_CANCEL, "Cancel on Review Deletion", 5);
        if (!elementUtils.waitForAbsence(REVIEW_POPUP, 8)) throw new IllegalStateException("Review Deletion stayed open after Cancel");
    }

    public boolean waitForDeletionProcessed(String name, String id, int timeoutSecs) {
        String term = name.toLowerCase(java.util.Locale.ROOT);
        Predicate<List<ReasonRow>> filtered = r -> !r.isEmpty() && r.stream().allMatch(x -> x.name().toLowerCase(java.util.Locale.ROOT).contains(term));
        Predicate<List<ReasonRow>> processed = r -> r.stream().noneMatch(x -> id.equals(x.id()) && DELETE_PENDING.equals(x.status()));
        RuntimeException[] searchFailed = { null };
        Boolean done = elementUtils.waitUntil("Reason " + id + " delete processed", timeoutSecs, java.time.Duration.ZERO, d -> {
            try {
                searchFor(name);
            } catch (RuntimeException e) {
                searchFailed[0] = e;                     // a search that cannot run is a failure, not "still pending"
                return Boolean.TRUE;
            }
            List<ReasonRow> rows = waitForRows(r -> (r.isEmpty() && isNoResultsShown()) || (filtered.test(r) && processed.test(r)), 15);
            return (rows.isEmpty() ? isNoResultsShown() : filtered.test(rows) && processed.test(rows)) ? Boolean.TRUE : null;
        });
        if (searchFailed[0] != null) throw searchFailed[0];
        return done != null;
    }

    public boolean waitForDeleteDialogsClosed(int timeoutSecs) {
        return poll(timeoutSecs, () -> findAll(REVIEW_POPUP).isEmpty() && findAll(DELETE_POPUP).isEmpty(), Boolean::booleanValue);
    }

    // ═══════════════════════════════════════════════════════════
    //  POPUP PRESENCE + SUCCESS SIGNALS
    // ═══════════════════════════════════════════════════════════

    protected List<By> popups() {
        return List.of(ADD_POPUP, EDIT_POPUP, VIEW_POPUP);
    }

    protected static final By POPUP_FIELDS = Locators.idMatching("addNewPage_.+");

    protected boolean isAnyPopupOpenNow() {
        for (By popup : popups()) if (!findAll(popup).isEmpty()) return true;
        return !findAll(POPUP_FIELDS).isEmpty();
    }

    public boolean isAnyPopupOpen() {
        return isAnyPopupOpenNow();
    }

    public boolean waitForAllPopupsClosed(int timeoutSecs) {
        return !poll(timeoutSecs, this::isAnyPopupOpenNow, open -> !open);
    }

    public boolean waitForCreateSuccess(int timeoutSecs) {
        return waitForPopupToGiveWayToList(ADD_POPUP, SUBMIT_BTN, timeoutSecs);
    }

    protected boolean waitForPopupToGiveWayToList(By popup, By button, int timeoutSecs) {
        boolean gone = poll(timeoutSecs, () -> findAll(popup).isEmpty() && findAll(button).isEmpty(), Boolean::booleanValue);
        if (!gone) return false;
        closeKeyboard();
        return verifyReturnedToList();
    }

    // ═══════════════════════════════════════════════════════════
    //  SORT POPUP
    // ═══════════════════════════════════════════════════════════

    public void openSortPopup() {
        tapRealistic(SORT_BTN, "Sort button on the Reasons list", 10);
        if (!elementUtils.waitForPresence(SORT_APPLY, 10)) {
            throw new IllegalStateException("The Reason Sort popup did not open");
        }
    }

    public boolean isSortPopupDisplayed() { return elementUtils.waitForPresence(SORT_APPLY, 10); }

    public boolean waitForSortPopupClosed(int timeoutSecs) { return elementUtils.waitForAbsence(SORT_APPLY, timeoutSecs); }

    protected static String sortKey(String label) {
        String key = SORT_KEYS.get(label);
        if (key == null) throw new IllegalArgumentException("No Reason sort option is called '" + label + "'");
        return key;
    }

    public boolean isSortOptionOffered(String label) {
        String key = sortKey(label);
        WebElement option = elementUtils.waitForFirst(Locators.id("sortWidget_option_" + key), 5);
        return option != null && label.equals(option.getAttribute("content-desc"))
                && elementUtils.isPresent(Locators.id("sortWidget_ascBtn_" + key))
                && elementUtils.isPresent(Locators.id("sortWidget_descBtn_" + key));
    }

    public void chooseSort(String label, String direction) {
        String key = sortKey(label);
        String dir = direction.equalsIgnoreCase("asc") ? "asc" : "desc";
        tapRealistic(Locators.id("sortWidget_option_" + key), label + " sort option", 5);
        tapRealistic(Locators.id("sortWidget_" + dir + "Btn_" + key), label + " " + direction, 5);
    }

    public void applySort() {
        tapRealistic(SORT_APPLY, "Apply in the Sort popup", 5);
        if (!elementUtils.waitForAbsence(SORT_APPLY, 10)) {
            throw new IllegalStateException("The Reason Sort popup stayed open after Apply");
        }
    }

    public void closeSortOrFilterPopup() {
        tapCloseX("Close X of the Sort/Filter popup");
    }

    // ═══════════════════════════════════════════════════════════
    //  FILTER POPUP
    // ═══════════════════════════════════════════════════════════

    public void openFilterPopup() {
        tapRealistic(FILTER_BTN, "Filter button on the Reasons list", 10);
        if (!elementUtils.waitForPresence(FILTER_APPLY, 10)) {
            throw new IllegalStateException("The Reason Filter popup did not open");
        }
    }

    public boolean isFilterPopupDisplayed() { return elementUtils.waitForPresence(FILTER_APPLY, 10); }

    public boolean waitForFilterPopupClosed(int timeoutSecs) { return elementUtils.waitForAbsence(FILTER_APPLY, timeoutSecs); }

    public List<String> filterChipsUnderGroup(String group) {
        Rectangle g = required(AppiumBy.accessibilityId(group), "'" + group + "' in the Filter popup", 5).getRect();
        List<String> chips = new ArrayList<>();
        for (WebElement chip : findAll(Locators.idMatching("filterWidget_filterChip_[0-9]+"))) {
            Rectangle c = chip.getRect();
            if (c.getY() >= g.getY() && c.getY() + c.getHeight() <= g.getY() + g.getHeight()) {
                chips.add(attr(chip, "content-desc"));
            }
        }
        return chips;
    }

    public void selectFilterChip(String chip, String group) {
        Rectangle g = required(AppiumBy.accessibilityId(group), "'" + group + "' in the Filter popup", 5).getRect();
        for (WebElement c : findAll(Locators.idMatching("filterWidget_filterChip_[0-9]+"))) {
            Rectangle r = c.getRect();
            if (chip.equals(attr(c, "content-desc")) && r.getY() >= g.getY() && r.getY() + r.getHeight() <= g.getY() + g.getHeight()) {
                actionHelper.tapElementRealistic(c);
                return;
            }
        }
        throw new NoSuchElementException("No '" + chip + "' chip under '" + group + "'. Offered: " + filterChipsUnderGroup(group));
    }

    public void applyFilter() {
        tapRealistic(FILTER_APPLY, "Apply in the Filter popup", 5);
        if (!elementUtils.waitForAbsence(FILTER_APPLY, 10)) {
            throw new IllegalStateException("The Reason Filter popup stayed open after Apply");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  COMPOSITE — SETUP AND CLEANUP
    // ═══════════════════════════════════════════════════════════

    public static boolean isPlainName(String name) {
        return name.matches("[A-Za-z0-9 ]{4,}");
    }

    public String firstPlainFreeName() {
        java.util.Collection<String> queued = ReasonLedger.queuedDeletes().values();
        for (int drag = 0; drag < 20; drag++) {
            for (WebElement o : menuOptionElements()) {
                String name = attr(o, "content-desc");
                if (isPlainName(name) && !queued.contains(name) && o.getRect().getHeight() >= 40) return name;
            }
            List<WebElement> options = menuOptionElements();
            if (options.size() < 2) break;
            Rectangle last = options.get(options.size() - 1).getRect();
            Rectangle first = options.get(0).getRect();
            dragFromTo(last.getX() + last.getWidth() / 2, last.getY() - 10, first.getX() + first.getWidth() / 2, first.getY() + 10);
        }
        throw new NoSuchElementException("The Reason Name dropdown offers no free name of letters and digits. Shown: " + menuOptionsShown());
    }

    public record Created(String id, String name) {
    }

    public Created createReason(List<String> types, String group) {
        clickAddButton();
        openDropdown(Dropdown.NAME);
        String name = firstPlainFreeName();
        chooseOption(Dropdown.NAME, name);
        setReasonTypes(types);
        chooseOption(Dropdown.GROUP, group);
        ReasonLedger.claim(name);
        clickSubmitButton();
        if (!waitForCreateSuccess(30)) {
            throw new IllegalStateException("Setup failed: Reason '" + name + "' was not created. On screen: " + labelsOnScreen());
        }
        searchFor(name);
        List<ReasonRow> rows = waitForRows(r -> r.stream().anyMatch(x -> name.equals(x.name())), 15);
        ReasonRow row = rows.stream().filter(x -> name.equals(x.name())).findFirst()
                .orElseThrow(() -> new IllegalStateException("Setup created Reason '" + name + "' but cannot find it. Listed: " + rows));
        ReasonLedger.record(row.id(), name);
        closeSearch();
        return new Created(row.id(), name);
    }

    public void recordClaimedReasons(String name) {
        searchFor(name);
        for (ReasonRow row : waitForRows(r -> !r.isEmpty(), 8)) {
            if (row.name().equals(name)) ReasonLedger.record(row.id(), name);
        }
        ReasonLedger.forgetClaim(name);
        closeSearch();
    }

    public boolean deleteOwnReason(String id, String name) {
        if (!ReasonLedger.owns(id)) throw new IllegalStateException("Refusing to delete " + id + " '" + name + "': this suite did not create it");
        searchFor(name);
        Predicate<ReasonRow> live = x -> id.equals(x.id()) && !x.status().equals(DELETE_PENDING);
        List<ReasonRow> rows = waitForRows(r -> r.stream().anyMatch(live), 10);
        if (rows.stream().noneMatch(live)) {
            ReasonLedger.forget(id);
            closeSearch();
            return false;
        }
        swipeRecord(name, id);
        clickRowDelete();
        confirmDelete();
        confirmReviewDeletion();
        if (!poll(15, () -> renderedRows().stream().noneMatch(live), Boolean::booleanValue)) {
            throw new IllegalStateException("Reason " + id + " '" + name + "' is neither Delete Pending nor gone after its delete was confirmed");
        }
        ReasonLedger.deleteQueued(id, name);
        closeSearch();
        return true;
    }

    public static final String DELETE_PENDING = "Delete Pending";

    // ═══════════════════════════════════════════════════════════
    //  NAVIGATION
    // ═══════════════════════════════════════════════════════════

    public void goBackToAccountPreferences() {
        if (!elementUtils.waitForAbsence(BANNER_TITLES, 15)) {
            throw new IllegalStateException("A banner stayed over the back arrow for 15 s");
        }
        tapRealistic(BACK_ARROW, "the list's back arrow", 10);
        if (elementUtils.waitForPresence(ACCOUNT_PREFERENCES, 6)) return;
        if (elementUtils.isPresent(BACK_ARROW)) {
            tapRealistic(BACK_ARROW, "the list's back arrow (second tap)", 5);
            if (elementUtils.waitForPresence(ACCOUNT_PREFERENCES, 10)) return;
        }
        throw new IllegalStateException("The back arrow did not return to Account Preferences. On screen: " + labelsOnScreen());
    }
}
