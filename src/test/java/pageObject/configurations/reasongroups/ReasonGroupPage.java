package pageObject.configurations.reasongroups;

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
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class ReasonGroupPage extends BasePage {

    public ReasonGroupPage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS
    // ═══════════════════════════════════════════════════════════

    protected static final By SEARCH_BTN  = Locators.BOTTOM_BAR_SEARCH;
    protected static final By SORT_BTN    = Locators.BOTTOM_BAR_SORT;
    protected static final By ROWS        = Locators.idMatching("alarmGroupWidget_item_[0-9]+");
    protected static final By LIST_HEADER = Locators.descriptionContaining("All Reason Groups In The Unit");
    protected static final By NO_RESULTS  = Locators.NO_RESULTS;
    protected static final By BACK_ARROW  = Locators.BACK_BUTTON;

    protected static final By SORT_APPLY     = Locators.id("reasonGroupSort_applyBtn");

    protected static final By VIEW_POPUP = AppiumBy.accessibilityId("View Reason Group");
    protected static final By CLOSE_BTN  = Locators.POPUP_TITLE_CLOSE;

    protected static final Map<String, String> SORT_KEYS = Map.of(
            "Reason Group Id", "algroup_id",
            "Name", "algroup_name");

    // ═══════════════════════════════════════════════════════════
    //  THE ROW MODEL
    // ═══════════════════════════════════════════════════════════

    public record ReasonGroupRow(String id, String name, String status, String description) {

        static ReasonGroupRow parse(String desc) {
            if (desc == null) return null;
            String[] lines = desc.split("\n");
            if (lines.length < 3 || !lines[0].trim().matches("#AGA[0-9]+")) return null;
            String description = lines.length >= 5 && lines[4].trim().equals("Description") ? lines[3].trim() : "";
            return new ReasonGroupRow(lines[0].trim(), lines[1].trim(), lines[2].trim(), description);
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
        if (element == null) throw new NoSuchElementException(what + " not found (" + locator + ")");
        return element;
    }

    protected <T> T poll(int timeoutSecs, Supplier<T> read, Predicate<T> done) {
        T first = read.get();
        if (done.test(first)) return first;
        return elementUtils.waitForValue("Reason Groups poll", timeoutSecs, ElementUtils.POLL_STD, read, done);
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
        Rectangle r = required(CLOSE_BTN, what, 10).getRect();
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
            default -> throw new IllegalArgumentException("The Reason Groups list has no '" + which + "' button under test");
        };
        return elementUtils.waitForPresence(button, 5);
    }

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

    public boolean isNoResultsShown() { return elementUtils.isPresent(NO_RESULTS); }

    public List<ReasonGroupRow> renderedRows() {
        List<ReasonGroupRow> rows = new ArrayList<>();
        for (WebElement row : findAll(ROWS)) {
            try {
                ReasonGroupRow parsed = ReasonGroupRow.parse(row.getAttribute("content-desc"));
                if (parsed != null) rows.add(parsed);
            } catch (Exception rebuilt) {
                return new ArrayList<>();
            }
        }
        return rows;
    }

    public List<ReasonGroupRow> waitForRows(Predicate<List<ReasonGroupRow>> done, int timeoutSecs) {
        return poll(timeoutSecs, this::renderedRows, done);
    }

    protected WebElement requiredRow(String id) {
        WebElement found = poll(10, () -> {
            for (WebElement row : findAll(ROWS)) {
                try {
                    ReasonGroupRow parsed = ReasonGroupRow.parse(row.getAttribute("content-desc"));
                    if (parsed != null && parsed.id().equals(id)) return row;
                } catch (Exception rebuilt) {
                    return null;
                }
            }
            return null;
        }, row -> row != null);
        if (found == null) throw new NoSuchElementException("Reason Group " + id + " is not listed. Listed: " + renderedRows());
        return found;
    }

    public void enterSearchText(String text) { searchUtils.typeSearchText(text); }

    public boolean isSearchOpen() { return searchUtils.isSearchOpen(); }

    // ═══════════════════════════════════════════════════════════
    //  OPENING A RECORD
    // ═══════════════════════════════════════════════════════════

    public void clickRow(String id) {
        keyboardUtils.dismissKeyboardWithoutBack();
        actionHelper.tapElementRealistic(requiredRow(id));
        if (!elementUtils.waitForPresence(VIEW_POPUP, 15)) {
            throw new IllegalStateException("View Reason Group did not open after tapping " + id + ". On screen: " + labelsOnScreen());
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

    // ═══════════════════════════════════════════════════════════
    //  SORT
    // ═══════════════════════════════════════════════════════════

    public void openSortPopup() {
        actionHelper.tapElementRealistic(required(SORT_BTN, "Sort on the Reason Groups list", 10));
        if (!elementUtils.waitForPresence(SORT_APPLY, 10)) throw new IllegalStateException("The Reason Group Sort popup did not open");
    }

    public boolean isSortPopupDisplayed() { return elementUtils.waitForPresence(SORT_APPLY, 10); }

    protected static String sortKey(String label) {
        String key = SORT_KEYS.get(label);
        if (key == null) throw new IllegalArgumentException("No Reason Group sort option is called '" + label + "'");
        return key;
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
        WebElement apply = elementUtils.waitForFirst(SORT_APPLY, 5);
        actionHelper.tapElementRealistic(apply != null ? apply : required(SORT_APPLY, "Apply in the Sort popup", 5));
        if (!elementUtils.waitForAbsence(SORT_APPLY, 10)) throw new IllegalStateException("The Reason Group Sort popup stayed open after Apply");
    }

    // ═══════════════════════════════════════════════════════════
    //  NAVIGATION
    // ═══════════════════════════════════════════════════════════

    public void goBack() {
        actionHelper.tapElementRealistic(required(BACK_ARROW, "the list's back arrow", 10));
    }
}
