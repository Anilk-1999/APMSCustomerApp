package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 *   mvn test -Dtest=ProbeHolidayScreens -Dudid=emulator-5554 -DdevicePin=1234
 *
 * Output: target/ids/holidays-*.xml plus [HP] lines on the console. Creates no records.
 */
public class ProbeHolidayScreens {

    private static final Path OUT = Paths.get("target", "ids");
    private static final String ROW_PREFIX = "holidayWidget_item";

    private static final String SECTIONS = System.getProperty("sections", "all");

    private final List<String> missed = new ArrayList<>();
    private AndroidDriver driver;
    private BaseClass base;

    @Test
    public void probeHolidayScreens() throws Exception {
        base = new BaseClass();
        driver = base.initDriver();
        try {
            Files.createDirectories(OUT);
            new utilities.AuthGate(driver).clearIfShowing(60);
            login();
            openHolidays();

            dump("01-list");
            printIds("list");
            printRows();

            if (wants("popups")) {
                probeListPopup("Sort", "02-sort", "holiday_sortBtn", "bottomBarConf_Sort");
                probeListPopup("Filter", "03-filter", "holiday_filterBtn", "bottomBarConf_Filter");
            }
            if (wants("add")) probeAddPopup();
            if (wants("picker")) probeDatePicker();
            if (wants("viewedit")) probeViewAndEdit();
            if (wants("sortorder")) probeSortOrder();
            if (wants("filterapply")) probeFilterApply();
            if (wants("search")) probeSearchCase();
            if (wants("exitconfirm")) probeExitConfirm();
        } finally {
            base.quitDriver();
        }
        if (!missed.isEmpty()) {
            throw new AssertionError("Screens never reached: " + missed);
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  LIST POPUPS
    // ═══════════════════════════════════════════════════════════

    private void probeListPopup(String what, String screen, String moduleId, String barId) throws Exception {
        System.out.println("[HP] ===== " + what.toUpperCase() + " =====");
        String before = driver.getPageSource();
        if (!tapFirstPresent(what + " button", moduleId, barId)) {
            missed.add(screen);
            return;
        }
        if (!waitForChange(before, 8)) {
            System.out.println("[HP] the screen did not change after tapping " + what);
            missed.add(screen);
            return;
        }
        dump(screen);
        printLabelled(what + " popup");
        closeOverlay(what + " popup");
    }

    // ═══════════════════════════════════════════════════════════
    //  ADD POPUP
    // ═══════════════════════════════════════════════════════════

    private void probeAddPopup() throws Exception {
        System.out.println("[HP] ===== ADD POPUP =====");
        openAdd();
        dump("04-add");
        printLabelled("Add popup");

        System.out.println("[HP] --- National switch BEFORE tap ---");
        printNode(driver.getPageSource(), "addHoliday_nationalSwitch");
        String before = driver.getPageSource();
        tapId("addHoliday_nationalSwitch", "National switch");
        boolean changed = waitForChange(before, 4);
        System.out.println("[HP] page source changed after the switch tap: " + changed);
        dump("05-add-switch-tapped");
        System.out.println("[HP] --- National switch AFTER tap ---");
        printNode(driver.getPageSource(), "addHoliday_nationalSwitch");

        before = driver.getPageSource();
        tapId("addHoliday_submitBtn", "Submit on an empty form");
        waitForChange(before, 5);
        dump("06-add-empty-submit");
        printMessages("empty submit");

        WebElement name = byId("addHoliday_nameField");
        typeInto(name, "ProbeName");
        before = driver.getPageSource();
        tapId("addHoliday_submitBtn", "Submit with a name but no date");
        waitForChange(before, 5);
        dump("07-add-name-only-submit");
        printMessages("name-only submit");

        typeInto(byId("addHoliday_nameField"), "H".repeat(300));
        String kept = byId("addHoliday_nameField").getText();
        System.out.println("[HP] typed 300 chars, the field kept " + (kept == null ? 0 : kept.length()));

        typeInto(byId("addHoliday_nameField"), "   ");
        before = driver.getPageSource();
        tapId("addHoliday_submitBtn", "Submit with only spaces");
        waitForChange(before, 5);
        printMessages("spaces-only submit");

        typeInto(byId("addHoliday_nameField"), "ProbeExit");
        blur("Add New Holiday");
        before = driver.getPageSource();
        tapInside("popupTitle_close", "Close X with text typed");
        waitForChange(before, 5);
        dump("08-add-close-with-text");
        printLabelled("after X with text typed");
        tapDescIfPresent("Yes, Exit");
        waitForList();
    }

    // ═══════════════════════════════════════════════════════════
    //  DATE PICKER
    // ═══════════════════════════════════════════════════════════

    private void probeDatePicker() throws Exception {
        System.out.println("[HP] ===== DATE PICKER =====");
        openAdd();
        String before = driver.getPageSource();
        tapInside("addHoliday_dateField", "Holiday Date field");
        if (!waitForDesc("OK", 10)) {
            missed.add("09-date-picker");
            return;
        }
        dump("09-date-picker");
        printPickerChrome("picker opened");

        WebElement today = firstByDescContaining("Today");
        String todayDesc = today == null ? null : today.getAttribute("content-desc");
        System.out.println("[HP] today cell: " + todayDesc + "  enabled=" + (today == null ? "-" : today.getAttribute("enabled")));
        int day = dayOf(todayDesc);
        if (day > 1) {
            WebElement past = firstByDescStartingWith((day - 1) + ",");
            System.out.println("[HP] yesterday cell: " + (past == null ? "NOT FOUND"
                    : past.getAttribute("content-desc") + "  enabled=" + past.getAttribute("enabled")
                    + " clickable=" + past.getAttribute("clickable")));
            if (past != null) {
                new ActionHelper(driver).tapElementRealistic(past);
                waitForChange(driver.getPageSource(), 3);
                printPickerChrome("after tapping YESTERDAY");
            }
        }
        WebElement future = firstByDescStartingWith(Math.min(day + 2, 28) + ",");
        if (future != null) {
            new ActionHelper(driver).tapElementRealistic(future);
            waitForChange(driver.getPageSource(), 3);
            printPickerChrome("after tapping a FUTURE day");
        }
        tapDesc("OK");
        waitForGone("OK", 8);
        System.out.println("[HP] date field after OK:");
        printNode(driver.getPageSource(), "addHoliday_dateField");
        dump("10-add-date-picked");
        tapInside("popupTitle_close", "Close X");
        tapDescIfPresent("Yes, Exit");
        waitForList();
    }

    // ═══════════════════════════════════════════════════════════
    //  VIEW / EDIT
    // ═══════════════════════════════════════════════════════════

    private void probeViewAndEdit() throws Exception {
        System.out.println("[HP] ===== VIEW =====");
        WebElement row = firstRow();
        if (row == null) {
            missed.add("11-view");
            return;
        }
        new ActionHelper(driver).tapElementRealistic(row);
        if (!waitForDesc("View Holiday", 10)) {
            missed.add("11-view");
        } else {
            dump("11-view");
            printLabelled("View popup");
            printNode(driver.getPageSource(), "addHoliday_nationalSwitch");
            tapInside("popupTitle_close", "Close X on View");
            waitForGone("View Holiday", 8);
        }

        System.out.println("[HP] ===== EDIT =====");
        row = firstRow();
        if (row == null) {
            missed.add("12-edit");
            return;
        }
        driver.executeScript("mobile: swipeGesture", Map.of(
                "elementId", ((org.openqa.selenium.remote.RemoteWebElement) row).getId(),
                "direction", "left", "percent", 0.75));
        if (!waitForDesc("Edit", 6)) {
            missed.add("12-row-swiped");
            return;
        }
        dump("12-row-swiped");
        printLabelled("row actions after swipe");
        tapDesc("Edit");
        if (!waitForDesc("Edit Holiday", 10)) {
            missed.add("13-edit");
            return;
        }
        dump("13-edit");
        printLabelled("Edit popup");
        printNode(driver.getPageSource(), "addHoliday_statusToggle");
        printNode(driver.getPageSource(), "addHoliday_nationalSwitch");
        tapInside("popupTitle_close", "Close X on Edit");
        tapDescIfPresent("Yes, Exit");
        waitForList();
    }

    // ═══════════════════════════════════════════════════════════
    //  SORT ORDER / FILTER APPLY
    // ═══════════════════════════════════════════════════════════

    private void probeSortOrder() {
        System.out.println("[HP] ===== SORT ORDER =====");
        System.out.println("[HP] before any sort: " + rowNames());
        String[][] runs = {
                {"holiday_name", "asc"}, {"holiday_name", "desc"},
                {"holiday_date", "asc"}, {"holiday_date", "desc"},
                {"holiday_id", "asc"}, {"holiday_id", "desc"},
                {"is_national", "asc"}, {"is_national", "desc"}};
        for (String[] run : runs) {
            tapFirstPresent("Sort button", "holiday_sortBtn", "bottomBarConf_Sort");
            byId("holidaySort_applyBtn");
            tapId("sortWidget_option_" + run[0], run[0] + " option");
            tapId("sortWidget_" + run[1] + "Btn_" + run[0], run[0] + " " + run[1]);
            tapInside("holidaySort_applyBtn", "Apply");
            waitForGoneId("holidaySort_applyBtn", 8);
            waitForList();
            System.out.println("[HP] after " + run[0] + " " + run[1] + ": " + rowNames());
        }
    }

    private void probeFilterApply() {
        System.out.println("[HP] ===== FILTER APPLY =====");
        System.out.println("[HP] header before: " + headerCount() + "  rows: " + rowNames());
        tapFirstPresent("Filter button", "holiday_filterBtn", "bottomBarConf_Filter");
        byId("filterWidget_applyBtn");
        tapDesc("National");
        printChipStates("after tapping National");
        tapInside("filterWidget_applyBtn", "Apply");
        waitForGoneId("filterWidget_applyBtn", 8);
        waitForList();
        System.out.println("[HP] header after National: " + headerCount() + "  rows: " + rowNames());

        tapFirstPresent("Filter button", "holiday_filterBtn", "bottomBarConf_Filter");
        byId("filterWidget_applyBtn");
        printChipStates("reopened after applying National");
        tapDesc("National");
        printChipStates("after tapping National again");
        tapInside("filterWidget_applyBtn", "Apply");
        waitForGoneId("filterWidget_applyBtn", 8);
        waitForList();
        System.out.println("[HP] header after clearing: " + headerCount() + "  rows: " + rowNames());

        tapFirstPresent("Filter button", "holiday_filterBtn", "bottomBarConf_Filter");
        byId("filterWidget_applyBtn");
        tapDesc("Inactive");
        tapInside("filterWidget_applyBtn", "Apply");
        waitForGoneId("filterWidget_applyBtn", 8);
        waitForList();
        System.out.println("[HP] header after Inactive: " + headerCount() + "  rows: " + rowNames());
    }

    private void printChipStates(String tag) {
        System.out.println("[HP] --- filter chips " + tag + " ---");
        for (String node : driver.getPageSource().split("<")) {
            if (!attr(node, "resource-id").startsWith("filterWidget_filterChip")) continue;
            System.out.println("[HP]    " + attr(node, "resource-id") + " desc=\"" + oneLine(attr(node, "content-desc"))
                    + "\" checked=" + attr(node, "checked") + " selected=" + attr(node, "selected")
                    + " checkable=" + attr(node, "checkable") + " bounds=" + attr(node, "bounds"));
        }
    }

    private String headerCount() {
        WebElement h = firstByDescContaining("All Holidays In The Unit");
        return h == null ? "<no header>" : oneLine(h.getAttribute("content-desc"));
    }

    private boolean waitForGoneId(String id, int secs) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(secs)).pollingEvery(Duration.ofMillis(300))
                    .until(d -> d.findElements(rid(id)).isEmpty());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  EXIT CONFIRMATION
    // ═══════════════════════════════════════════════════════════

    private void probeExitConfirm() {
        System.out.println("[HP] ===== EXIT CONFIRMATION =====");

        openAdd();
        closeAndReport("Add, nothing touched");

        openAdd();
        pickDateInPicker(20);
        closeAndReport("Add, date only");

        openAdd();
        tapId("addHoliday_nationalSwitch", "National switch");
        closeAndReport("Add, National switch only");

        openAdd();
        typeInto(byId("addHoliday_nameField"), "ProbeExit");
        blur("Add New Holiday");
        closeAndReport("Add, name typed");

        openEditOnFirstRow();
        closeAndReport("Edit, nothing touched");

        openEditOnFirstRow();
        pickDateInPicker(22);
        closeAndReport("Edit, date changed only");

        openEditOnFirstRow();
        tapId("addHoliday_nationalSwitch", "National switch");
        closeAndReport("Edit, National switch only");

        openEditOnFirstRow();
        typeInto(byId("addHoliday_nameField"), "ProbeRename");
        blur("Edit Holiday");
        closeAndReport("Edit, name changed");

        openEditOnFirstRow();
        WebElement name = byId("addHoliday_nameField");
        new ActionHelper(driver).tapElementRealistic(name);
        name.clear();
        blur("Edit Holiday");
        tapInside("addHoliday_submitBtn", "Save with the name cleared");
        waitForChange(driver.getPageSource(), 4);
        printMessages("Save with the name cleared");
        closeAndReport("Edit, name cleared and Save refused");

        openEditOnFirstRow();
        String before = driver.getPageSource();
        tapInside("popupTitle_close", "Close X");
        if (waitForDesc("Confirmation Alert", 3)) {
            tapId("backPop_closeBtn", "the alert's own close (backPop_closeBtn)");
            waitForGone("Confirmation Alert", 5);
            System.out.println("[HP] after backPop_closeBtn: Edit popup still open = " + waitForDesc("Edit Holiday", 3));
            tapInside("popupTitle_close", "Close X again");
            tapDescIfPresent("Yes, Exit");
        }
        waitForList();
    }

    private void openEditOnFirstRow() {
        WebElement row = firstRow();
        if (row == null) throw new IllegalStateException("No row to open Edit on");
        driver.executeScript("mobile: swipeGesture", Map.of(
                "elementId", ((org.openqa.selenium.remote.RemoteWebElement) row).getId(),
                "direction", "left", "percent", 0.75));
        if (!waitForDesc("Edit", 6)) throw new IllegalStateException("Edit action did not appear");
        tapDesc("Edit");
        if (!waitForDesc("Edit Holiday", 10)) throw new IllegalStateException("Edit Holiday did not open");
    }

    private void pickDateInPicker(int day) {
        tapInside("addHoliday_dateField", "Holiday Date field");
        if (!waitForDesc("OK", 10)) throw new IllegalStateException("Date picker did not open");
        tapDesc("Next month");
        WebElement cell = null;
        try {
            cell = new WebDriverWait(driver, Duration.ofSeconds(5)).pollingEvery(Duration.ofMillis(300))
                    .until(d -> {
                        List<WebElement> c = d.findElements(AppiumBy.androidUIAutomator(
                                "new UiSelector().descriptionStartsWith(\"" + day + ",\")"));
                        return c.isEmpty() ? null : c.get(0);
                    });
        } catch (Exception none) {
            throw new IllegalStateException("No day " + day + " in the next month");
        }
        new ActionHelper(driver).tapElementRealistic(cell);
        tapDesc("OK");
        waitForGone("OK", 8);
        System.out.println("[HP] date field now: " + byId("addHoliday_dateField").getAttribute("text"));
    }

    private void closeAndReport(String label) {
        tapInside("popupTitle_close", "Close X (" + label + ")");
        boolean alert = waitForDesc("Confirmation Alert", 3);
        System.out.println("[HP] EXIT CASE '" + label + "' -> Confirmation Alert shown: " + alert);
        if (alert) tapDesc("Yes, Exit");
        if (!waitForList()) throw new IllegalStateException("List did not come back after '" + label + "'");
    }

    private boolean wants(String section) {
        return "all".equals(SECTIONS) || List.of(SECTIONS.split(",")).contains(section);
    }

    // ═══════════════════════════════════════════════════════════
    //  SEARCH CASE
    // ═══════════════════════════════════════════════════════════

    private void probeSearchCase() {
        System.out.println("[HP] ===== SEARCH CASE =====");
        String name = firstRowName();
        if (name == null || name.isBlank()) {
            System.out.println("[HP] no row name readable; skipping the case probe");
            return;
        }
        String probe = name.length() > 6 ? name.substring(0, 6) : name;
        tapFirstPresent("Search button", "holiday_searchBtn", "bottomBarConf_Search");
        for (String term : new String[]{probe, probe.toUpperCase(), probe.toLowerCase()}) {
            WebElement input = waitForClass("android.widget.EditText", 8);
            if (input == null) {
                System.out.println("[HP] no search input");
                return;
            }
            String before = driver.getPageSource();
            input.clear();
            input.sendKeys(term);
            waitForChange(before, 5);
            System.out.println("[HP] search '" + term + "' -> " + rowCount() + " rows: " + rowNames());
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  NAVIGATION
    // ═══════════════════════════════════════════════════════════

    private void openHolidays() {
        UserCreatePage nav = new UserCreatePage(driver);
        nav.clickOnProfileIcon();
        nav.clickOnSectionHeader("Configurations");
        nav.clickOnFeature("Holidays");
        waitForList();
    }

    private void restartOnList() throws Exception {
        base.quitDriver();
        driver = base.initDriver();
        new utilities.AuthGate(driver).clearIfShowing(60);
        login();
        openHolidays();
    }

    private void openAdd() {
        tapFirstPresent("Add button", "holiday_addBtn", "bottomBarConf_Add");
        if (!waitForDesc("Add New Holiday", 10)) {
            throw new IllegalStateException("Add New Holiday popup did not open");
        }
    }

    private void closeOverlay(String what) throws Exception {
        for (WebElement el : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"(?i).*close.*\")"))) {
            System.out.println("[HP] closing " + what + " via " + el.getAttribute("resource-id"));
            new ActionHelper(driver).tapElementRealistic(el);
            if (waitForList()) return;
        }
        System.out.println("[HP] no close control on " + what + " — restarting the session");
        restartOnList();
    }

    private boolean waitForList() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15)).pollingEvery(Duration.ofMillis(300))
                    .until(d -> !d.findElements(AppiumBy.androidUIAutomator(
                            "new UiSelector().resourceIdMatches(\"" + ROW_PREFIX + "_[0-9]+\")")).isEmpty()
                            && d.findElements(AppiumBy.accessibilityId("Add New Holiday")).isEmpty()
                            && d.findElements(AppiumBy.accessibilityId("Edit Holiday")).isEmpty()
                            && d.findElements(AppiumBy.accessibilityId("View Holiday")).isEmpty());
            return true;
        } catch (Exception notBack) {
            System.out.println("[HP] list did not come back");
            return false;
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  READERS
    // ═══════════════════════════════════════════════════════════

    private void printIds(String tag) {
        System.out.println("[HP] --- ids on " + tag + " ---");
        for (String node : driver.getPageSource().split("<")) {
            String rid = attr(node, "resource-id");
            if (rid.isEmpty() || rid.startsWith("com.android") || rid.startsWith("android")) continue;
            System.out.println("[HP]    " + rid + "  class=" + tagName(node) + "  desc=\"" + oneLine(attr(node, "content-desc")) + "\"");
        }
    }

    private void printRows() {
        System.out.println("[HP] --- first rows (content-desc) ---");
        int n = 0;
        for (WebElement row : rows()) {
            if (n++ >= 6) break;
            System.out.println("[HP]    " + row.getAttribute("resource-id") + " -> \"" + oneLine(row.getAttribute("content-desc")) + "\"");
        }
    }

    private void printLabelled(String tag) {
        System.out.println("[HP] --- nodes on " + tag + " ---");
        for (String node : driver.getPageSource().split("<")) {
            String rid = attr(node, "resource-id");
            String desc = attr(node, "content-desc");
            String text = attr(node, "text");
            String hint = attr(node, "hint");
            if (rid.startsWith("com.android.systemui")) continue;
            if (rid.isEmpty() && desc.isEmpty() && text.isEmpty() && hint.isEmpty()) continue;
            System.out.println("[HP]    " + tagName(node) + " id=" + rid + " desc=\"" + oneLine(desc) + "\" text=\"" + oneLine(text)
                    + "\" hint=\"" + oneLine(hint) + "\" checkable=" + attr(node, "checkable") + " checked=" + attr(node, "checked")
                    + " selected=" + attr(node, "selected") + " enabled=" + attr(node, "enabled") + " clickable=" + attr(node, "clickable"));
        }
    }

    private void printMessages(String tag) {
        System.out.println("[HP] --- messages after " + tag + " ---");
        for (String node : driver.getPageSource().split("<")) {
            String all = attr(node, "content-desc") + " | " + attr(node, "text") + " | " + attr(node, "hint");
            if (all.toLowerCase().matches(".*(required|invalid|please|error|must|select).*")) {
                System.out.println("[HP]    " + tagName(node) + " id=" + attr(node, "resource-id") + " -> " + oneLine(all));
            }
        }
    }

    private void printPickerChrome(String tag) {
        System.out.println("[HP] --- picker after " + tag + " ---");
        for (String node : driver.getPageSource().split("<")) {
            String desc = attr(node, "content-desc");
            if (desc.isEmpty() || desc.matches("[0-9]{1,2}, .*")) continue;
            System.out.println("[HP]    " + tagName(node) + " desc=\"" + oneLine(desc) + "\" selected=" + attr(node, "selected")
                    + " checked=" + attr(node, "checked"));
        }
    }

    private void printNode(String source, String resourceId) {
        int at = source.indexOf("resource-id=\"" + resourceId + "\"");
        if (at < 0) {
            System.out.println("[HP]    " + resourceId + " NOT IN TREE");
            return;
        }
        int start = source.lastIndexOf('<', at);
        int end = Math.min(source.length(), start + 1400);
        System.out.println("[HP]    " + source.substring(start, end).replace("\n", " "));
    }

    private List<WebElement> rows() {
        return driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"" + ROW_PREFIX + "_[0-9]+\")"));
    }

    private int rowCount() { return rows().size(); }

    private String rowNames() {
        List<String> out = new ArrayList<>();
        for (WebElement row : rows()) {
            try { out.add(oneLine(row.getAttribute("content-desc"))); } catch (Exception stale) { out.add("<stale>"); }
        }
        return out.toString();
    }

    private WebElement firstRow() {
        List<WebElement> rows = rows();
        return rows.isEmpty() ? null : rows.get(0);
    }

    private String firstRowName() {
        WebElement row = firstRow();
        if (row == null) return null;
        String[] lines = String.valueOf(row.getAttribute("content-desc")).split("\n");
        for (String line : lines) {
            String l = line.trim();
            if (!l.isEmpty() && !l.startsWith("#") && !l.matches("(?i)active|inactive") && !l.matches(".*[0-9]{4}.*")) return l;
        }
        return null;
    }

    private int dayOf(String todayDesc) {
        if (todayDesc == null) return -1;
        Matcher m = Pattern.compile("([0-9]{1,2}), [0-9]{4}").matcher(todayDesc);
        return m.find() ? Integer.parseInt(m.group(1)) : -1;
    }

    // ═══════════════════════════════════════════════════════════
    //  ACTIONS
    // ═══════════════════════════════════════════════════════════

    private boolean tapFirstPresent(String what, String... ids) {
        for (String id : ids) {
            List<WebElement> found = driver.findElements(rid(id));
            if (!found.isEmpty()) {
                new ActionHelper(driver).tapElementRealistic(found.get(0));
                System.out.println("[HP] tapped " + what + " (" + id + ")");
                return true;
            }
        }
        System.out.println("[HP] NO " + what + " among " + String.join(", ", ids));
        return false;
    }

    private void tapId(String id, String what) {
        new ActionHelper(driver).tapElementRealistic(byId(id));
        System.out.println("[HP] tapped " + what);
    }

    private void tapInside(String id, String what) {
        List<WebElement> inner = driver.findElements(utilities.Locators.id(id));
        WebElement target = inner.isEmpty() ? byId(id) : inner.get(0);
        new ActionHelper(driver).tapElementRealistic(target);
        System.out.println("[HP] tapped " + what);
    }

    private void tapDesc(String desc) {
        List<WebElement> found = driver.findElements(AppiumBy.accessibilityId(desc));
        if (found.isEmpty()) throw new IllegalStateException("No '" + desc + "' on screen");
        new ActionHelper(driver).tapElementRealistic(found.get(0));
        System.out.println("[HP] tapped '" + desc + "'");
    }

    private boolean tapDescIfPresent(String desc) {
        if (!waitForDesc(desc, 2)) return false;
        tapDesc(desc);
        return true;
    }

    private void typeInto(WebElement field, String value) {
        new ActionHelper(driver).tapElementRealistic(field);
        field.clear();
        field.sendKeys(value);
    }

    private void blur(String titleDesc) {
        List<WebElement> title = driver.findElements(AppiumBy.accessibilityId(titleDesc));
        if (!title.isEmpty()) new ActionHelper(driver).tapElementRealistic(title.get(0));
    }

    // ═══════════════════════════════════════════════════════════
    //  WAITS / LOOKUPS
    // ═══════════════════════════════════════════════════════════

    private By rid(String id) {
        return AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"" + id + "\")");
    }

    private WebElement byId(String id) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(10)).pollingEvery(Duration.ofMillis(300))
                    .until(d -> d.findElements(rid(id)).isEmpty() ? null : d.findElements(rid(id)).get(0));
        } catch (Exception e) {
            throw new IllegalStateException(id + " not on screen");
        }
    }

    private WebElement firstByDescContaining(String value) {
        List<WebElement> found = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionContains(\"" + value + "\")"));
        return found.isEmpty() ? null : found.get(0);
    }

    private WebElement firstByDescStartingWith(String value) {
        List<WebElement> found = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionStartsWith(\"" + value + "\")"));
        return found.isEmpty() ? null : found.get(0);
    }

    private WebElement waitForClass(String cls, int secs) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(secs)).pollingEvery(Duration.ofMillis(300))
                    .until(d -> d.findElements(By.className(cls)).isEmpty() ? null : d.findElements(By.className(cls)).get(0));
        } catch (Exception e) {
            return null;
        }
    }

    private boolean waitForDesc(String desc, int secs) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(secs)).pollingEvery(Duration.ofMillis(300))
                    .until(d -> !d.findElements(AppiumBy.accessibilityId(desc)).isEmpty());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean waitForGone(String desc, int secs) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(secs)).pollingEvery(Duration.ofMillis(300))
                    .until(d -> d.findElements(AppiumBy.accessibilityId(desc)).isEmpty());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean waitForChange(String before, int secs) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(secs)).pollingEvery(Duration.ofMillis(300))
                    .until(d -> !d.getPageSource().equals(before));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void dump(String screen) throws Exception {
        Path f = OUT.resolve("holidays-" + screen + ".xml");
        Files.writeString(f, driver.getPageSource());
        System.out.println("[HP] wrote " + f);
    }

    // ═══════════════════════════════════════════════════════════
    //  XML HELPERS
    // ═══════════════════════════════════════════════════════════

    private static String attr(String node, String name) {
        String open = " " + name + "=\"";
        int a = node.indexOf(open);
        if (a < 0) return "";
        int b = node.indexOf('"', a + open.length());
        return b < 0 ? "" : node.substring(a + open.length(), b);
    }

    private static String tagName(String node) {
        int sp = node.indexOf(' ');
        String t = sp < 0 ? node : node.substring(0, sp);
        return t.substring(t.lastIndexOf('.') + 1);
    }

    private static String oneLine(String s) {
        return s == null ? "" : s.replace("&#10;", " / ").replace("\n", " / ").trim();
    }

    private void login() {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) {
            System.out.println("[HP] already logged in");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[HP] login: " + login.isLoginSuccessful());
    }
}
