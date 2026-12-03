package pageObject.configurations.units;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebElement;
import pageObject.BasePage;
import utilities.ElementUtils;
import utilities.Locators;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class UnitPage extends BasePage {

    public UnitPage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS
    // ═══════════════════════════════════════════════════════════

    protected static final By SEARCH_BTN  = Locators.id("unitPage_searchBtn");
    protected static final By SORT_BTN    = Locators.id("unitPage_sortBtn");
    protected static final By ADD_BTN     = Locators.BOTTOM_BAR_ADD;
    protected static final By ROWS        = Locators.idMatching("unitWidget_item_[0-9]+");
    protected static final By LIST_HEADER = Locators.descriptionContaining("List of available units");
    protected static final By NO_RESULTS  = Locators.NO_RESULTS;
    protected static final By BACK_ARROW  = Locators.BACK_BUTTON;

    protected static final By SORT_APPLY  = Locators.id("unitSort_applyBtn");
    protected static final By EXIT_YES    = Locators.id("backPop_confirmExitBtn");
    protected static final By POPUP_CLOSE = Locators.POPUP_TITLE_CLOSE;

    protected static final By VIEW_POPUP   = AppiumBy.accessibilityId("View Unit");
    protected static final By ACTION_MENUS = AppiumBy.accessibilityId("Action Menus");
    protected static final By SCRIM        = AppiumBy.accessibilityId("Scrim");

    protected static final Map<String, String> SORT_KEYS = Map.of(
            "Unit Id", "unit_id",
            "Name", "unit_name",
            "Alias Name", "alias_name");

    protected static final Map<String, String> ACTION_MENU_IDS = Map.of(
            "Cloud Health Parameter", "confBottomSheet_cloudHealthParameter",
            "Machine Sort", "confBottomSheet_machineSort",
            "Notification", "confBottomSheet_notification",
            "Process Email", "confBottomSheet_processEmail",
            "Unit", "confBottomSheet_unit");

    // ═══════════════════════════════════════════════════════════
    //  THE ROW MODEL
    // ═══════════════════════════════════════════════════════════

    public record UnitRow(String id, String name, Map<String, String> details) {

        static UnitRow parse(String desc) {
            if (desc == null) return null;
            String[] lines = desc.split("\n");
            if (lines.length < 2 || !lines[0].trim().matches("#UTA[0-9]+")) return null;
            Map<String, String> details = new LinkedHashMap<>();
            for (int i = 2; i + 1 < lines.length; i += 2) details.put(lines[i + 1].trim(), lines[i].trim());
            return new UnitRow(lines[0].trim(), lines[1].trim(), details);
        }

        public String detail(String label) {
            String value = details.get(label);
            if (value == null) throw new IllegalStateException("Unit " + id + " card shows no \"" + label + "\". It shows " + details.keySet());
            return value;
        }

        public int idNumber() {
            return Integer.parseInt(id.replaceAll("[^0-9]", ""));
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
        if (element == null) throw new NoSuchElementException(what + " is not on screen. On screen: " + labelsOnScreen());
        return element;
    }

    protected <T> T poll(int timeoutSecs, Supplier<T> read, Predicate<T> done) {
        T first = read.get();
        if (done.test(first)) return first;
        return elementUtils.waitForValue("Units poll", timeoutSecs, ElementUtils.POLL_STD, read, done);
    }

    protected static String attr(WebElement element, String name) {
        String value = element.getAttribute(name);
        return value == null ? "" : value;
    }

    protected String labelsOnScreen() {
        List<String> labels = new ArrayList<>();
        for (WebElement e : findAll(Locators.descriptionMatching(".+"))) {
            try {
                String d = attr(e, "content-desc");
                if (!d.contains("notification") && labels.size() < 15) labels.add(d.replace("\n", " / "));
            } catch (Exception stale) {
                break;
            }
        }
        return String.join(" | ", labels);
    }

    protected void tapCloseX(String what) {
        Rectangle r = required(POPUP_CLOSE, what, 10).getRect();
        int y = Math.min(Math.max(r.getY() + r.getHeight() / 2, statusBarHeight() + 12), r.getY() + r.getHeight() - 4);
        actionHelper.tapAtRealistic(r.getX() + r.getWidth() / 2, y);
    }

    // ═══════════════════════════════════════════════════════════
    //  THE LIST
    // ═══════════════════════════════════════════════════════════

    public boolean isListScreenDisplayed() { return elementUtils.waitForPresence(LIST_HEADER, 15); }

    public boolean isListButtonVisible(String which) {
        By button = switch (which) {
            case "Search" -> SEARCH_BTN;
            case "Sort"   -> SORT_BTN;
            default -> throw new IllegalArgumentException("The Units list has no '" + which + "' button under test");
        };
        return elementUtils.waitForPresence(button, 5);
    }

    public boolean isAddButtonShown() { return elementUtils.isPresent(ADD_BTN); }

    public String headerText() {
        WebElement header = elementUtils.waitForFirst(LIST_HEADER, 10);
        return header == null ? null : attr(header, "content-desc");
    }

    public int headerCount() {
        WebElement header = elementUtils.firstOrNull(LIST_HEADER);
        if (header == null) return -1;
        try {
            String[] lines = attr(header, "content-desc").split("\n");
            return lines.length > 1 ? Integer.parseInt(lines[1].trim()) : -1;
        } catch (Exception unreadable) {
            return -1;
        }
    }

    public int waitForHeaderCount(Predicate<Integer> done, int timeoutSecs) {
        return poll(timeoutSecs, this::headerCount, done);
    }

    public boolean isNoResultsShown() { return elementUtils.waitForPresence(NO_RESULTS, 5); }

    public List<UnitRow> renderedRows() {
        List<UnitRow> rows = new ArrayList<>();
        for (WebElement row : findAll(ROWS)) {
            try {
                UnitRow parsed = UnitRow.parse(row.getAttribute("content-desc"));
                if (parsed != null) rows.add(parsed);
            } catch (Exception rebuilt) {
                return new ArrayList<>();
            }
        }
        return rows;
    }

    public List<UnitRow> waitForRows(Predicate<List<UnitRow>> done, int timeoutSecs) {
        return poll(timeoutSecs, this::renderedRows, done);
    }

    protected WebElement requiredRow(String id) {
        WebElement found = poll(10, () -> {
            for (WebElement row : findAll(ROWS)) {
                try {
                    UnitRow parsed = UnitRow.parse(row.getAttribute("content-desc"));
                    if (parsed != null && parsed.id().equals(id)) return row;
                } catch (Exception rebuilt) {
                    return null;
                }
            }
            return null;
        }, row -> row != null);
        if (found == null) throw new NoSuchElementException("Unit " + id + " is not listed. Listed: " + renderedRows());
        return found;
    }

    public void enterSearchText(String text) { searchUtils.typeSearchText(text); }

    public boolean isSearchOpen() { return searchUtils.isSearchOpen(); }

    // ═══════════════════════════════════════════════════════════
    //  VIEW UNIT
    // ═══════════════════════════════════════════════════════════

    public void clickRow(String id) {
        keyboardUtils.dismissKeyboardWithoutBack();
        actionHelper.tapElementRealistic(requiredRow(id));
        if (!elementUtils.waitForPresence(VIEW_POPUP, 15)) {
            throw new IllegalStateException("View Unit did not open after tapping " + id + ". On screen: " + labelsOnScreen());
        }
    }

    public void clickRowTwiceQuickly(String id) {
        keyboardUtils.dismissKeyboardWithoutBack();
        doubleClickGestureElement(requiredRow(id));
    }

    public int viewPopupCount() {
        elementUtils.waitForPresence(VIEW_POPUP, 15);
        return findAll(VIEW_POPUP).size();
    }

    public boolean isViewPopupDisplayed() { return elementUtils.waitForPresence(VIEW_POPUP, 10); }

    public void closeViewPopup() {
        tapCloseX("the View Unit close button");
        if (!elementUtils.waitForAbsence(VIEW_POPUP, 10)) throw new IllegalStateException("View Unit stayed open after its close button");
    }

    public boolean isViewPopupClosed() { return elementUtils.waitForAbsence(VIEW_POPUP, 10); }

    protected static final Map<String, String> VIEW_FIELDS = Map.ofEntries(
            Map.entry("Unit Name", "addUnits_unitNameField"),
            Map.entry("Alias Name", "addUnits_aliasNameField"),
            Map.entry("Email ID", "addUnits_emailIdField"),
            Map.entry("Phone No", "addUnits_phoneNoField"),
            Map.entry("Contact Name", "addUnits_contactNameField"),
            Map.entry("Contact Email", "addUnits_contactEmailField"),
            Map.entry("Contact No", "addUnits_contactNoField"),
            Map.entry("Address Line 1", "addUnits_addressLine1Field"),
            Map.entry("Address Line 2", "addUnits_addressLine2Field"),
            Map.entry("Pin Code", "addUnits_pinCodeField"),
            Map.entry("City", "addUnits_cityField"),
            Map.entry("State", "addUnits_stateField"),
            Map.entry("Country", "addUnits_countryField"));

    protected static final Map<String, String> VIEW_PAGES = Map.of(
            "Unit Info", "addUnits_unitNameField",
            "Contact Info", "addUnits_contactNameField",
            "Address", "addUnits_addressLine1Field");

    protected static final By VIEW_NEXT = Locators.id("addUnits_nextBtn");
    protected static final By VIEW_BACK = Locators.id("addUnits_backBtn");

    public WebElement viewField(String field) {
        String id = VIEW_FIELDS.get(field);
        if (id == null) throw new IllegalArgumentException("View Unit has no field \"" + field + "\" under test");
        return required(Locators.id(id), "View Unit \"" + field + "\"", 10);
    }

    public boolean isViewPageShown(String pageName) {
        String id = VIEW_PAGES.get(pageName);
        if (id == null) throw new IllegalArgumentException("View Unit has no page \"" + pageName + "\"");
        return elementUtils.waitForPresence(Locators.id(id), 10);
    }

    public boolean isViewTabShown(String tab) { return elementUtils.waitForPresence(AppiumBy.accessibilityId(tab), 8); }

    public boolean isViewUnitIdShown(String id) { return elementUtils.waitForPresence(AppiumBy.accessibilityId(id), 10); }

    public boolean isViewNextShown() { return elementUtils.isPresent(VIEW_NEXT); }

    public boolean isViewBackShown() { return elementUtils.isPresent(VIEW_BACK); }

    public void tapViewNext() {
        String before = driver.getPageSource();
        actionHelper.tapElementRealistic(required(VIEW_NEXT, "View Unit's Next button", 10));
        if (!elementUtils.waitUntilTrue("View Unit to move on", 8, () -> !driver.getPageSource().equals(before))) {
            throw new IllegalStateException("View Unit did not move on after Next");
        }
    }

    public void tapViewBack() {
        String before = driver.getPageSource();
        actionHelper.tapElementRealistic(required(VIEW_BACK, "View Unit's Back button", 10));
        if (!elementUtils.waitUntilTrue("View Unit to move back", 8, () -> !driver.getPageSource().equals(before))) {
            throw new IllegalStateException("View Unit did not move back after Back");
        }
    }

    public boolean isSaveOrSubmitInView() {
        return elementUtils.isPresent(AppiumBy.accessibilityId("Save")) || elementUtils.isPresent(AppiumBy.accessibilityId("Submit"));
    }

    // ═══════════════════════════════════════════════════════════
    //  ACTION MENUS
    // ═══════════════════════════════════════════════════════════

    public void longPressRow(String id) {
        keyboardUtils.dismissKeyboardWithoutBack();
        WebElement row = requiredRow(id);
        driver.executeScript("mobile: longClickGesture", Map.of("elementId", ((RemoteWebElement) row).getId(), "duration", 1200));
        if (!elementUtils.waitForPresence(ACTION_MENUS, 10)) {
            throw new IllegalStateException("A long press on unit " + id + " did not open Action Menus. On screen: " + labelsOnScreen());
        }
    }

    public boolean isActionMenusDisplayed() { return elementUtils.waitForPresence(ACTION_MENUS, 10); }

    public boolean isActionMenuOptionShown(String option) {
        String id = ACTION_MENU_IDS.get(option);
        if (id == null) throw new IllegalArgumentException("No Units Action Menus option is called '" + option + "'");
        WebElement el = elementUtils.waitForFirst(Locators.id(id), 5);
        return el != null && attr(el, "content-desc").split("\n")[0].trim().equals(option);
    }

    public void openActionMenuOption(String option) {
        String id = ACTION_MENU_IDS.get(option);
        if (id == null) throw new IllegalArgumentException("No Units Action Menus option is called '" + option + "'");
        actionHelper.tapElementRealistic(required(Locators.id(id), "Action Menus option \"" + option + "\"", 10));
        if (!elementUtils.waitForAbsence(ACTION_MENUS, 10)) {
            throw new IllegalStateException("Action Menus stayed open after tapping \"" + option + "\"");
        }
    }

    public void dismissActionMenus() {
        WebElement scrim = required(SCRIM, "the Action Menus scrim", 5);
        Rectangle r = scrim.getRect();
        actionHelper.tapAtRealistic(r.getX() + r.getWidth() / 2, r.getY() + r.getHeight() / 2);
        if (!elementUtils.waitForAbsence(ACTION_MENUS, 10)) throw new IllegalStateException("Action Menus stayed open after a tap on its scrim");
    }

    // ═══════════════════════════════════════════════════════════
    //  SORT
    // ═══════════════════════════════════════════════════════════

    public void openSortPopup() {
        actionHelper.tapElementRealistic(required(SORT_BTN, "Sort on the Units list", 10));
        if (!elementUtils.waitForPresence(SORT_APPLY, 10)) throw new IllegalStateException("The Unit Sort popup did not open");
    }

    public boolean isSortPopupDisplayed() { return elementUtils.waitForPresence(SORT_APPLY, 10); }

    protected static String sortKey(String label) {
        String key = SORT_KEYS.get(label);
        if (key == null) throw new IllegalArgumentException("No Unit sort option is called '" + label + "'");
        return key;
    }

    public List<String> sortOptionsOffered() {
        List<String> options = new ArrayList<>();
        for (WebElement option : findAll(Locators.idMatching("sortWidget_option_.+"))) options.add(attr(option, "content-desc"));
        return options;
    }

    public boolean isSortOptionOffered(String label) {
        String key = sortKey(label);
        WebElement option = elementUtils.waitForFirst(Locators.id("sortWidget_option_" + key), 5);
        return option != null && label.equals(attr(option, "content-desc"))
                && elementUtils.isPresent(Locators.id("sortWidget_ascBtn_" + key))
                && elementUtils.isPresent(Locators.id("sortWidget_descBtn_" + key));
    }

    public void chooseSort(String label, String direction) {
        String key = sortKey(label);
        String dir = direction.equalsIgnoreCase("asc") ? "asc" : "desc";
        actionHelper.tapElementRealistic(required(Locators.id("sortWidget_option_" + key), label + " sort option", 5));
        actionHelper.tapElementRealistic(required(Locators.id("sortWidget_" + dir + "Btn_" + key), label + " " + direction, 5));
    }

    public void applySort() {
        actionHelper.tapElementRealistic(required(SORT_APPLY, "Apply in the Unit Sort popup", 5));
        if (!elementUtils.waitForAbsence(SORT_APPLY, 10)) throw new IllegalStateException("The Unit Sort popup stayed open after Apply");
    }

    public void tapSortClose() {
        tapCloseX("the Unit Sort popup close button");
    }

    public boolean isSortPopupClosed() { return elementUtils.waitForAbsence(SORT_APPLY, 10); }

    public boolean isExitAlertShown() { return elementUtils.waitForPresence(EXIT_YES, 5); }

    public void confirmExitAlert() {
        actionHelper.tapElementRealistic(required(EXIT_YES, "\"Yes, Exit\" on the Confirmation Alert", 5));
        if (!elementUtils.waitForAbsence(EXIT_YES, 8)) throw new IllegalStateException("The Confirmation Alert stayed open after \"Yes, Exit\"");
    }

    // ═══════════════════════════════════════════════════════════
    //  NAVIGATION
    // ═══════════════════════════════════════════════════════════

    public void goBack() {
        actionHelper.tapElementRealistic(required(BACK_ARROW, "the Units list back arrow", 10));
    }

    public WebElement profileTile() {
        return required(Locators.id("drawer_profileTile"), "the profile tile on Account Preferences", 10);
    }

    public void backToAccountPreferences() {
        keyboardUtils.dismissKeyboardWithoutBack();
        actionHelper.tapElementRealistic(required(BACK_ARROW, "the list's back arrow", 10));
        if (!elementUtils.waitForPresence(Locators.ACCOUNT_PREFERENCES_HEADER, 10)) {
            throw new IllegalStateException("Account Preferences did not show after the list's back arrow. On screen: " + labelsOnScreen());
        }
    }

    public void backOutToAccountPreferences() {
        By[] backs = {Locators.id("backPop_confirmExitBtn"), Locators.id("unitSettings_backBtn"), Locators.id("mcSettings_backBtn"),
                Locators.id("addMachine_backBtn"), Locators.id("emailReportSettings_backBtn"), Locators.id("faultsPage_backBtn"),
                Locators.id("machineSubscription_backBtn"), POPUP_CLOSE, BACK_ARROW};
        for (int step = 0; step < 10; step++) {
            keyboardUtils.dismissKeyboardWithoutBack();
            if (elementUtils.isPresent(Locators.ACCOUNT_PREFERENCES_HEADER)) return;
            if (elementUtils.isPresent(ACTION_MENUS)) {
                dismissActionMenus();
                continue;
            }
            boolean tapped = false;
            for (By back : backs) {
                WebElement el = elementUtils.firstOrNull(back);
                if (el == null) continue;
                actionHelper.tapElementRealistic(el);
                elementUtils.waitUntilTrue("the screen to change", 3, () -> !elementUtils.isPresent(back));
                tapped = true;
                break;
            }
            if (!tapped) break;
        }
        if (elementUtils.isPresent(Locators.ACCOUNT_PREFERENCES_HEADER)) return;
        new pageObject.configurations.users.UserCreatePage(driver).clickOnProfileIcon();
        if (!elementUtils.waitForPresence(Locators.ACCOUNT_PREFERENCES_HEADER, 10)) {
            throw new IllegalStateException("Could not get back to Account Preferences. On screen: " + labelsOnScreen());
        }
    }
}
