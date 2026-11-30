package pageObject.configurations.productgroups;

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
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class ProductGroupCreatePage extends BasePage {

    public ProductGroupCreatePage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — LIST SCREEN
    // ═══════════════════════════════════════════════════════════

    protected static final By ADD_BTN     = Locators.BOTTOM_BAR_ADD;
    protected static final By SEARCH_BTN  = Locators.BOTTOM_BAR_SEARCH;
    protected static final By SORT_BTN    = Locators.BOTTOM_BAR_SORT;
    protected static final By FILTER_BTN  = Locators.BOTTOM_BAR_FILTER;
    protected static final By ROWS        = Locators.idMatching("productGroupWidget_card_[0-9]+");
    protected static final By ROW_EDIT    = Locators.idMatching("productGroupWidget_card_[0-9]+_edit");
    protected static final By ROW_DELETE  = Locators.idMatching("productGroupWidget_card_[0-9]+_delete");
    protected static final By LIST_HEADER = Locators.descriptionContaining("All Product Groups Information In The Unit");
    protected static final By NO_RESULTS  = Locators.NO_RESULTS;
    protected static final By EDIT_TEXT   = By.className("android.widget.EditText");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — ADD / EDIT / VIEW POPUP
    // ═══════════════════════════════════════════════════════════

    protected static final By ADD_POPUP  = AppiumBy.accessibilityId("Add Product Group");
    protected static final By EDIT_POPUP = AppiumBy.accessibilityId("Edit Product Group");
    protected static final By VIEW_POPUP = AppiumBy.accessibilityId("View Product Group");

    protected static final By CLOSE_BTN      = Locators.POPUP_CLOSE;
    protected static final By SUBMIT_BTN     = Locators.id("addProductGroup_submitBtn");
    protected static final By GROUP_ID       = Locators.descriptionMatching("#PGA[0-9]+");
    protected static final By STATUS_CONTROL = Locators.idMatching("addProductGroup_status.*");

    public enum Field {
        NAME("Product Group Name", Locators.id("addProductGroup_nameField")),
        CODE("Product Group Code", Locators.id("addProductGroup_codeField")),
        DESCRIPTION("Description", Locators.id("addProductGroup_descField"));

        public final String label;
        final By locator;

        Field(String label, By locator) {
            this.label = label;
            this.locator = locator;
        }

        public static Field of(String label) {
            return Arrays.stream(values()).filter(f -> f.label.equals(label)).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("No Product Group field is called '" + label + "'"));
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — BANNERS, EXIT CONFIRMATION, SORT, FILTER, NAVIGATION
    // ═══════════════════════════════════════════════════════════

    protected static final By BANNER_TITLES = Locators.descriptionMatching("(?s)(Success|Invalid|Alert).*");

    protected static final By EXIT_ALERT       = Locators.EXIT_ALERT;
    protected static final By EXIT_ALERT_TEXT  = AppiumBy.accessibilityId("Are you sure you want to exit? Any unsaved changes will be lost.");
    protected static final By EXIT_CONFIRM     = Locators.EXIT_CONFIRM;
    protected static final By EXIT_DISMISS     = Locators.EXIT_ALERT_CLOSE;

    protected static final By SORT_APPLY       = Locators.id("productGroupSort_applyBtn");
    protected static final By FILTER_APPLY     = Locators.FILTER_APPLY;

    protected static final Map<String, String> SORT_KEYS = Map.of(
            "Id", "ps_product_grp_gid",
            "Name", "product_grp_name",
            "Status", "status");

    protected static final By BACK_ARROW          = Locators.BACK_BUTTON;
    protected static final By ACCOUNT_PREFERENCES = Locators.ACCOUNT_PREFERENCES_HEADER;

    // ═══════════════════════════════════════════════════════════
    //  THE ROW MODEL
    // ═══════════════════════════════════════════════════════════

    public record GroupRow(String id, String name, String status, String description, String code) {

        static final String CODE_LABEL = "Product Group Code";

        static GroupRow parse(String desc) {
            if (desc == null) return null;
            String[] lines = desc.split("\n");
            int n = lines.length;
            if (n < 3 || !lines[0].trim().matches("#PGA[0-9]+")) return null;
            boolean hasCode = lines[n - 1].trim().equals(CODE_LABEL);
            int descriptionEnd = hasCode ? n - 2 : n;
            String code = hasCode ? lines[n - 2].trim() : "";
            String description = String.join("\n", Arrays.asList(lines).subList(3, Math.max(3, descriptionEnd))).trim();
            return new GroupRow(lines[0].trim(), lines[1].trim(), lines[2].trim(), description, code);
        }

        public int idNumber() {
            return Integer.parseInt(id.replaceAll("[^0-9]", ""));
        }

        public boolean hasIdAndStatus() {
            return id.matches("#PGA[0-9]+") && (status.equals("Active") || status.equals("Inactive"));
        }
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
        return elementUtils.waitForValue("Product Groups poll", timeoutSecs, ElementUtils.POLL_STD, read, done);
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

    // ═══════════════════════════════════════════════════════════
    //  LIST SCREEN
    // ═══════════════════════════════════════════════════════════

    public void clickAddButton() {
        tapRealistic(ADD_BTN, "Add button on the Product Groups list", 10);
        if (!elementUtils.waitForPresence(ADD_POPUP, 15)) {
            throw new IllegalStateException("Add Product Group popup did not open. On screen: " + labelsOnScreen());
        }
    }

    public void clickAddButtonTwiceQuickly() {
        doubleClickGestureElement(required(ADD_BTN, "Add button on the Product Groups list", 10));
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
            default -> throw new IllegalArgumentException("The Product Groups list has no '" + which + "' button");
        };
        return elementUtils.waitForPresence(button, 5);
    }

    public boolean verifyReturnedToList() {
        return poll(15, this::isOnGroupList, Boolean::booleanValue);
    }

    protected boolean isOnGroupList() {
        if (!findAll(ADD_POPUP).isEmpty() || !findAll(EDIT_POPUP).isEmpty()
                || !findAll(VIEW_POPUP).isEmpty() || !findAll(EXIT_ALERT).isEmpty()) {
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
        return settledHeaderCount("Product Groups", this::headerCount, ROWS, 10);
    }

    public boolean isNoResultsShown() { return elementUtils.isPresent(NO_RESULTS); }

    public List<GroupRow> renderedRows() {
        List<GroupRow> rows = new ArrayList<>();
        for (WebElement row : findAll(ROWS)) {
            try {
                GroupRow parsed = GroupRow.parse(row.getAttribute("content-desc"));
                if (parsed != null) rows.add(parsed);
            } catch (Exception rebuilt) {
                return poll(3, this::renderedRowsStrict, r -> true);
            }
        }
        return rows;
    }

    protected List<GroupRow> renderedRowsStrict() {
        List<GroupRow> rows = new ArrayList<>();
        for (WebElement row : findAll(ROWS)) {
            try {
                GroupRow parsed = GroupRow.parse(row.getAttribute("content-desc"));
                if (parsed != null) rows.add(parsed);
            } catch (Exception rebuiltAgain) {
                throw new IllegalStateException("The Product Groups list kept rebuilding while it was being read");
            }
        }
        return rows;
    }

    public List<GroupRow> waitForRows(Predicate<List<GroupRow>> done, int timeoutSecs) {
        return poll(timeoutSecs, this::renderedRows, done);
    }

    protected WebElement rowElement(String name, String id, int timeoutSecs) {
        return poll(timeoutSecs, () -> {
            for (WebElement row : findAll(ROWS)) {
                try {
                    GroupRow parsed = GroupRow.parse(row.getAttribute("content-desc"));
                    if (parsed != null && name.equals(parsed.name()) && (id == null || id.equals(parsed.id()))) return row;
                } catch (Exception rebuilt) {
                    return null;
                }
            }
            return null;
        }, row -> row != null);
    }

    // ═══════════════════════════════════════════════════════════
    //  SEARCH + OPENING A RECORD
    // ═══════════════════════════════════════════════════════════

    public void enterSearchText(String text) { searchUtils.typeSearchText(text); }

    public boolean recordExists(String name) {
        searchUtils.ensureSearchClosed();
        searchUtils.searchRecord(name);
        boolean found = rowElement(name, null, 15) != null;
        searchUtils.ensureSearchClosed();
        return found;
    }

    public void clickRecord(String name, String id) {
        WebElement row = rowElement(name, id, 10);
        if (row == null) throw new NoSuchElementException("Product Group " + name + " " + id + " not found in the list");
        actionHelper.tapElementRealistic(row);
        if (!elementUtils.waitForPresence(VIEW_POPUP, 15)) {
            throw new IllegalStateException("View Product Group did not open after tapping '" + name + "'");
        }
        waitForValuesLoaded();
    }

    protected void waitForValuesLoaded() {
        if (poll(10, () -> value(Field.NAME), v -> !v.isEmpty()).isEmpty()) {
            throw new IllegalStateException("The Product Group popup opened but its Name never loaded. On screen: " + labelsOnScreen());
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  POPUP — FIELDS
    // ═══════════════════════════════════════════════════════════

    public String typeInto(Field field, String value) {
        keyboardUtils.clearAndType(required(field.locator, field.label + " field", 10), value);
        return value(field);
    }

    public void clear(Field field) {
        keyboardUtils.clearField(required(field.locator, field.label + " field", 10));
        String left = value(field);
        if (!left.isEmpty()) {
            throw new IllegalStateException(field.label + " could not be cleared, it still holds: " + left);
        }
    }

    public String value(Field field) {
        String text = required(field.locator, field.label + " field", 10).getText();
        return text == null ? "" : text;
    }

    public String hint(Field field) {
        return required(field.locator, field.label + " field", 10).getAttribute("hint");
    }

    public String waitForHint(Field field, Predicate<String> done, int timeoutSecs) {
        String hint = poll(timeoutSecs, () -> hint(field), done);
        if (done.test(hint)) return hint;
        closeKeyboard();
        return poll(3, () -> hint(field), done);
    }

    public String popupGroupId() {
        WebElement id = elementUtils.waitForFirst(GROUP_ID, 10);
        return id == null ? null : id.getAttribute("content-desc");
    }

    public boolean offersStatusControl() {
        return !findAll(STATUS_CONTROL).isEmpty() || !findAll(AppiumBy.accessibilityId("Status")).isEmpty();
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
        WebElement button = elementUtils.waitForFirst(SUBMIT_BTN, 10);
        if (button == null) button = required(SUBMIT_BTN, "Submit/Save button", 2);
        doubleClickGestureElement(button);
    }

    public String formButtonCaption() {
        WebElement button = elementUtils.waitForFirst(SUBMIT_BTN, 10);
        return button == null ? null : button.getAttribute("content-desc");
    }

    public boolean isCloseButtonVisible() { return elementUtils.waitForPresence(CLOSE_BTN, 5); }

    public void clickCloseButton() {
        closeKeyboard();
        if (elementUtils.isPresent(BANNER_TITLES) && !elementUtils.waitForAbsence(BANNER_TITLES, 15)) {
            throw new IllegalStateException("A banner stayed over the popup for 15 s, so its Close X could not be reached");
        }
        for (int attempt = 1; attempt <= 2; attempt++) {
            tapRealistic(CLOSE_BTN, "popup Close (X)", 10);
            if (poll(4, () -> isExitAlertPresentNow() || !isAnyPopupOpen(), Boolean::booleanValue)) return;
        }
        throw new IllegalStateException("Two taps on the popup's Close X neither closed it nor raised the Confirmation Alert");
    }

    public boolean isBannerShown(String message) {
        return elementUtils.waitForPresence(Locators.descriptionContaining(message), 8);
    }

    // ═══════════════════════════════════════════════════════════
    //  EXIT CONFIRMATION
    // ═══════════════════════════════════════════════════════════

    public boolean isExitAlertDisplayed(int timeoutSecs)  { return elementUtils.waitForPresence(EXIT_ALERT, timeoutSecs); }
    public boolean isExitAlertMessageShown()             { return elementUtils.isPresent(EXIT_ALERT_TEXT); }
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
    //  POPUP PRESENCE + SUCCESS SIGNALS
    // ═══════════════════════════════════════════════════════════

    public boolean isAnyPopupOpen() {
        return elementUtils.isPresent(ADD_POPUP) || elementUtils.isPresent(EDIT_POPUP) || elementUtils.isPresent(VIEW_POPUP);
    }

    public boolean waitForAllPopupsClosed(int timeoutSecs) {
        return !poll(timeoutSecs, this::isAnyPopupOpen, open -> !open);
    }

    public boolean waitForCreateSuccess(int timeoutSecs) {
        return waitForPopupToGiveWayToList(ADD_POPUP, timeoutSecs);
    }

    protected boolean waitForPopupToGiveWayToList(By popup, int timeoutSecs) {
        boolean gone = poll(timeoutSecs, () -> findAll(popup).isEmpty() && findAll(SUBMIT_BTN).isEmpty(),
                Boolean::booleanValue);
        if (!gone) return false;
        closeKeyboard();
        return verifyReturnedToList();
    }

    // ═══════════════════════════════════════════════════════════
    //  SORT POPUP
    // ═══════════════════════════════════════════════════════════

    public void openSortPopup() {
        tapRealistic(SORT_BTN, "Sort button on the Product Groups list", 10);
        if (!elementUtils.waitForPresence(SORT_APPLY, 10)) {
            throw new IllegalStateException("The Product Group Sort popup did not open");
        }
    }

    public boolean isSortPopupDisplayed() { return elementUtils.waitForPresence(SORT_APPLY, 10); }

    public boolean waitForSortPopupClosed(int timeoutSecs) { return elementUtils.waitForAbsence(SORT_APPLY, timeoutSecs); }

    protected static String sortKey(String label) {
        String key = SORT_KEYS.get(label);
        if (key == null) throw new IllegalArgumentException("No Product Group sort option is called '" + label + "'");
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
            throw new IllegalStateException("The Product Group Sort popup stayed open after Apply");
        }
    }

    public void closeSortOrFilterPopup() {
        tapRealistic(CLOSE_BTN, "Close X of the Sort/Filter popup", 5);
    }

    // ═══════════════════════════════════════════════════════════
    //  FILTER POPUP
    // ═══════════════════════════════════════════════════════════

    public void openFilterPopup() {
        tapRealistic(FILTER_BTN, "Filter button on the Product Groups list", 10);
        if (!elementUtils.waitForPresence(FILTER_APPLY, 10)) {
            throw new IllegalStateException("The Product Group Filter popup did not open");
        }
    }

    public boolean isFilterPopupDisplayed() { return elementUtils.waitForPresence(FILTER_APPLY, 10); }

    public boolean waitForFilterPopupClosed(int timeoutSecs) { return elementUtils.waitForAbsence(FILTER_APPLY, timeoutSecs); }

    protected static By filterChip(String label) {
        return AppiumBy.androidUIAutomator("new UiSelector().resourceIdMatches(\"filterWidget_filterChip_[0-9]+\")"
                + ".description(\"" + label + "\")");
    }

    public boolean isFilterChipUnderGroup(String chip, String group) {
        WebElement chipEl = elementUtils.waitForFirst(filterChip(chip), 5);
        WebElement groupEl = elementUtils.waitForFirst(AppiumBy.accessibilityId(group), 5);
        if (chipEl == null || groupEl == null) return false;
        Rectangle c = chipEl.getRect();
        Rectangle g = groupEl.getRect();
        return c.getY() >= g.getY() && c.getY() + c.getHeight() <= g.getY() + g.getHeight();
    }

    public int filterChipCount() {
        return findAll(Locators.idMatching("filterWidget_filterChip_[0-9]+")).size();
    }

    public void selectFilterChip(String label) {
        tapRealistic(filterChip(label), "'" + label + "' filter chip", 5);
    }

    public void applyFilter() {
        tapRealistic(FILTER_APPLY, "Apply in the Filter popup", 5);
        if (!elementUtils.waitForAbsence(FILTER_APPLY, 10)) {
            throw new IllegalStateException("The Product Group Filter popup stayed open after Apply");
        }
    }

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

    // ═══════════════════════════════════════════════════════════
    //  COMPOSITE — SETUP
    // ═══════════════════════════════════════════════════════════

    public void createGroup(String name, String code, String description) {
        clickAddButton();
        for (Map.Entry<Field, String> entry : Map.of(Field.NAME, name, Field.CODE, code, Field.DESCRIPTION, description).entrySet()) {
            String landed = typeInto(entry.getKey(), entry.getValue());
            if (!entry.getValue().equals(landed)) {
                throw new IllegalStateException("Setup typed '" + entry.getValue() + "' but " + entry.getKey().label + " holds '" + landed + "'");
            }
        }
        clickSubmitButton();
        if (!waitForCreateSuccess(30)) {
            throw new IllegalStateException("Setup failed: Product Group '" + name + "' was not created. On screen: " + labelsOnScreen());
        }
    }
}
