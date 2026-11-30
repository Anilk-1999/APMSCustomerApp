package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;
import utilities.DeviceMetrics;
import utilities.KeyboardUtils;
import utilities.Locators;
import utilities.SearchUtils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 *   mvn test -Dtest=ProbeSpareRules -Dudid=emulator-5554 -DdevicePin=1234 [-Dsections=a,b]
 *
 * Spare screens and rules on the current build. Saves only spares named Spare_Probe…; edits only those.
 * Sections: screens, create, rules, dup, exit, stock, search, edit.
 */
public class ProbeSpareRules {

    private static final String SECTIONS = System.getProperty("sections", "all");
    private static final String PREFIX = "Spare_Probe";

    private static final List<By> ADD = List.of(Locators.BOTTOM_BAR_ADD, Locators.id("spare_addBtn"));
    private static final List<By> SORT = List.of(Locators.BOTTOM_BAR_SORT, Locators.id("spare_sortBtn"));
    private static final List<By> FILTER = List.of(Locators.BOTTOM_BAR_FILTER, Locators.id("spare_filterBtn"));
    private static final List<By> CLOSE = List.of(Locators.id("popupTitleMain_close"), Locators.id("popupTitleMain_close"),
            Locators.id("popupTitle_close"), Locators.id("popupTitle_close"));
    private static final List<By> SUBMIT = List.of(Locators.id("addSpare_submitBtn"), Locators.id("addSpare_submitBtn"));
    private static final List<By> STOCK_SAVE = List.of(Locators.id("stockUpdate_saveBtn"), Locators.id("stockUpdate_saveBtn"));
    private static final List<By> EDIT = List.of(Locators.idMatching("spareWidget_editBtn_.*"), Locators.idMatching(".*_edit"),
            AppiumBy.accessibilityId("Edit"));

    private static final By NAME = Locators.id("addSpare_spareNameField");
    private static final By PART = Locators.id("addSpare_partNoField");
    private static final By DESC = Locators.id("addSpare_descriptionField");
    private static final By STOCK = Locators.id("addSpare_currentStockField");
    private static final By UOM = Locators.id("addSpare_uomDropdown");
    private static final By ROWS = Locators.idMatching("spareWidget_item_[0-9]+");
    private static final By NEW_STOCK = Locators.id("stockUpdate_updateStockField");
    private static final By REMARKS = Locators.id("stockUpdate_remarksField");

    private AndroidDriver driver;
    private ActionHelper act;
    private int dumpNo = 0;
    private final long run = System.currentTimeMillis() % 100000;

    @Test
    public void probeSpareRules() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        act = new ActionHelper(driver);
        try {
            start();
            section("screens", this::screens);
            section("create", this::createAndRead);
            section("rules", this::fieldRules);
            section("dup", this::duplicates);
            section("exit", this::exitRules);
            section("stock", this::stockUpdate);
            section("search", this::searchRules);
            section("edit", this::editRules);
        } finally {
            base.quitDriver();
        }
    }

    private interface Section { void run() throws Exception; }

    private void section(String name, Section body) {
        if (!"all".equals(SECTIONS) && !List.of(SECTIONS.split(",")).contains(name)) return;
        System.out.println("[SP] ===== " + name.toUpperCase() + " =====");
        try {
            body.run();
        } catch (Exception | AssertionError e) {
            System.out.println("[SP] SECTION " + name + " FAILED: " + e);
            dumpQuietly("failed-" + name);
            recoverToList();
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  SECTIONS
    // ═══════════════════════════════════════════════════════════

    private void screens() throws Exception {
        dump("list");
        System.out.println("[SP] first rows: " + rowDescs(4));
        openAdd();
        dump("add");
        printFields("Add, fresh");
        openUom("Add");
        close("Add, untouched");
        act.tapElementRealistic(waitFor(ROWS, 10));
        watch("after tapping the first row", 3);
        dump("view");
        printFields("View");
        close("View");
        swipe(waitFor(ROWS, 10));
        dump("row-swiped");
        tapFirst(EDIT, "Edit");
        watch("after Edit", 3);
        dump("edit");
        printFields("Edit");
        close("Edit, untouched");
        longPress(waitFor(ROWS, 10));
        watch("after a long press", 3);
        dump("action-menu");
        tapFirst(List.of(Locators.id("mainBottomSheet_stockUpdate"), Locators.id("action_stockupdate"),
                AppiumBy.accessibilityId("Stock Update")), "Stock Update");
        watch("Stock Update popup", 3);
        dump("stock-update");
        printStockFields("Stock Update, fresh");
        close("Stock Update, untouched");
        tapFirst(SORT, "Sort");
        watch("Sort popup", 2);
        dump("sort");
        tapFirst(CLOSE, "Close Sort");
        tapFirst(FILTER, "Filter");
        watch("Filter popup", 2);
        dump("filter");
        tapFirst(CLOSE, "Close Filter");
    }

    private void createAndRead() throws Exception {
        String name = PREFIX + run;
        openAdd();
        type(NAME, name);
        type(PART, "SPP" + run);
        type(DESC, "Probe description " + run);
        type(STOCK, "10");
        pickFirstUom();
        printFields("Add, filled");
        tapFirst(SUBMIT, "Submit");
        watch("after Submit", 6);
        if (anyPresent(List.of(NAME))) close("Add still open after Submit");
        search(name);
        System.out.println("[SP] rows for '" + name + "': " + rowDescs(3));
        act.tapElementRealistic(waitFor(ROWS, 10));
        watch("View of the new spare", 3);
        dump("view-created");
        printFields("View of the new spare");
        close("View of the new spare");
        new SearchUtils(driver).ensureSearchClosed();
    }

    private void fieldRules() throws Exception {
        openAdd();
        tapFirst(SUBMIT, "Submit, empty");
        watch("after an empty Submit", 3);
        printFields("after an empty Submit");
        dump("empty-submit");
        type(NAME, "     ");
        type(PART, "     ");
        type(STOCK, "     ");
        tapFirst(SUBMIT, "Submit, spaces only");
        watch("after a spaces-only Submit", 3);
        printFields("after a spaces-only Submit");
        type(NAME, "N".repeat(300));
        type(PART, "P".repeat(300));
        type(DESC, "D".repeat(600));
        System.out.println("[SP] kept: name " + text(NAME).length() + ", part no " + text(PART).length()
                + ", description " + text(DESC).length());
        // Only what the number keypad can produce: digits, '.', ',' and '-'. UOM stays empty, so no Submit saves.
        String longestAccepted = null;
        for (String stock : List.of("-5", "1.2.3", "1,5", ".5", "5.", "12345678901", "1234567.123", "1.555", "1.55", "0", "00")) {
            type(STOCK, stock);
            tapFirst(SUBMIT, "Submit with Current Stock '" + stock + "'");
            watch("Current Stock '" + stock + "'", 2);
            String hint = hint(STOCK);
            System.out.println("[SP] Current Stock typed '" + stock + "' -> holds '" + text(STOCK) + "', hint '" + hint + "'");
            if (hint.equals("Current Stock *") && (longestAccepted == null || stock.length() > longestAccepted.length())) {
                longestAccepted = stock;
            }
        }
        close("Add, rule values");
        if (longestAccepted != null) {
            String big = PREFIX + "Big" + run;
            openAdd();
            type(NAME, big);
            type(PART, "SPB" + run);
            type(STOCK, longestAccepted);
            pickFirstUom();
            tapFirst(SUBMIT, "Submit, Current Stock " + longestAccepted);
            watch("after Submit with Current Stock " + longestAccepted, 6);
            if (anyPresent(List.of(NAME))) close("Add, big stock refused");
            search(big);
            System.out.println("[SP] rows for '" + big + "': " + rowDescs(3));
            new SearchUtils(driver).ensureSearchClosed();
        }
        String trimmed = PREFIX + "Trim" + run;
        openAdd();
        type(NAME, "  " + trimmed + "  ");
        type(PART, "  SPT" + run + "  ");
        type(STOCK, "3");
        pickFirstUom();
        tapFirst(SUBMIT, "Submit, padded values");
        watch("after Submit with padded values", 6);
        if (anyPresent(List.of(NAME))) close("Add, padded values refused");
        search(trimmed);
        System.out.println("[SP] rows for '" + trimmed + "': " + rowDescs(3));
        new SearchUtils(driver).ensureSearchClosed();
    }

    private void duplicates() throws Exception {
        String name = PREFIX + "Dup" + run, part = "SPD" + run;
        create(name, part, "first");
        create(name, "SPE" + run, "same name, other part no");
        create(PREFIX + "Dup2" + run, part, "other name, same part no");
        search(name);
        System.out.println("[SP] rows for '" + name + "': " + rowDescs(5));
        new SearchUtils(driver).ensureSearchClosed();
    }

    private void exitRules() throws Exception {
        openAdd();
        close("Add, nothing touched");
        openAdd();
        type(NAME, PREFIX + "Exit");
        close("Add, name typed");
        openAdd();
        type(STOCK, "4");
        close("Add, stock typed");
        openAdd();
        pickFirstUom();
        close("Add, UOM picked only");
    }

    private void stockUpdate() throws Exception {
        String name = PREFIX + run;
        search(name);
        WebElement row = waitFor(ROWS, 10);
        requireProbe(row);
        longPress(row);
        tapFirst(List.of(Locators.id("mainBottomSheet_stockUpdate"), Locators.id("action_stockupdate"),
                AppiumBy.accessibilityId("Stock Update")), "Stock Update");
        watch("Stock Update", 3);
        printStockFields("Stock Update, as loaded");
        tap(Locators.id("stockUpdate_uomDropdown"), "Stock Update UOM");
        watch("after tapping the Stock Update UOM", 2);
        dismissMenu();
        tapFirst(STOCK_SAVE, "Save, empty");
        watch("after an empty Save", 3);
        printStockFields("after an empty Save");
        dump("stock-empty-save");
        // Remarks stays empty, so a Save that passes the stock check is still refused on Remarks.
        for (String v : List.of("-3", "1.2.3", "1,5", "12345678901", "1234567.123", "12.345", "12.34", "0")) {
            type(NEW_STOCK, v);
            tapFirst(STOCK_SAVE, "Save with New Update Stock '" + v + "'");
            watch("New Update Stock '" + v + "'", 2);
            if (!anyPresent(List.of(NEW_STOCK))) {
                System.out.println("[SP] New Update Stock '" + v + "' with empty remarks was SAVED");
                return;
            }
            System.out.println("[SP] New Update Stock typed '" + v + "' -> holds '" + text(NEW_STOCK) + "', hint '"
                    + hint(NEW_STOCK) + "', remarks hint '" + hint(REMARKS) + "'");
        }
        type(NEW_STOCK, "5");
        type(REMARKS, "     ");
        tapFirst(STOCK_SAVE, "Save, remarks spaces only");
        watch("after Save with blank remarks", 4);
        printStockFields("after Save with blank remarks");
        if (!anyPresent(List.of(NEW_STOCK))) {
            System.out.println("[SP] blank remarks were ACCEPTED");
        } else {
            type(REMARKS, "R".repeat(400));
            System.out.println("[SP] remarks kept " + text(REMARKS).length());
            type(REMARKS, "Probe remark " + run);
            tapFirst(STOCK_SAVE, "Save, 5 with remarks");
            watch("after Save 5", 6);
        }
        if (anyPresent(List.of(NEW_STOCK))) close("Stock Update still open");
        new SearchUtils(driver).ensureSearchClosed();
        search(name);
        System.out.println("[SP] row after stock update 5: " + rowDescs(2));
        act.tapElementRealistic(waitFor(ROWS, 10));
        watch("View after stock update", 3);
        printFields("View after stock update");
        close("View after stock update");
        WebElement again = waitFor(ROWS, 10);
        longPress(again);
        tapFirst(List.of(Locators.id("mainBottomSheet_stockUpdate"), Locators.id("action_stockupdate"),
                AppiumBy.accessibilityId("Stock Update")), "Stock Update");
        watch("Stock Update again", 3);
        printStockFields("Stock Update after the first update");
        type(NEW_STOCK, "2.25");
        type(REMARKS, "Probe decimal " + run);
        tapFirst(STOCK_SAVE, "Save, 2.25");
        watch("after Save 2.25", 6);
        if (anyPresent(List.of(NEW_STOCK))) close("Stock Update still open (decimal)");
        new SearchUtils(driver).ensureSearchClosed();
        search(name);
        System.out.println("[SP] row after stock update 2.25: " + rowDescs(2));
        new SearchUtils(driver).ensureSearchClosed();
    }

    private void searchRules() throws Exception {
        String name = PREFIX + run;
        search(name.toUpperCase());
        System.out.println("[SP] rows for the upper-case name: " + rowDescs(3));
        new SearchUtils(driver).ensureSearchClosed();
        search("SPP" + run);
        System.out.println("[SP] rows for the part no: " + rowDescs(3));
        new SearchUtils(driver).ensureSearchClosed();
        search("spp" + run);
        System.out.println("[SP] rows for the lower-case part no: " + rowDescs(3));
        new SearchUtils(driver).ensureSearchClosed();
        search("NoSuchSpare" + run);
        System.out.println("[SP] rows for no match: " + rowDescs(3));
        new SearchUtils(driver).ensureSearchClosed();
    }

    private void editRules() throws Exception {
        String name = PREFIX + run;
        search(name);
        WebElement row = waitFor(ROWS, 10);
        requireProbe(row);
        swipe(row);
        tapFirst(EDIT, "Edit");
        watch("Edit", 3);
        printFields("Edit, as loaded");
        type(NAME, name);
        close("Edit, name retyped unchanged");
        swipe(waitFor(ROWS, 10));
        tapFirst(EDIT, "Edit");
        watch("Edit again", 3);
        type(NAME, name + "R");
        type(PART, "SPQ" + run);
        type(DESC, "Probe description changed " + run);
        System.out.println("[SP] Current Stock in Edit before typing: '" + text(STOCK) + "' enabled="
                + waitFor(STOCK, 5).isEnabled());
        tapFirst(SUBMIT, "Save after changing name, part no, description");
        watch("after Save with changes", 6);
        if (anyPresent(List.of(NAME))) close("Edit, refused save");
        new SearchUtils(driver).ensureSearchClosed();
        search(name + "R");
        System.out.println("[SP] rows after the rename: " + rowDescs(3));
        new SearchUtils(driver).ensureSearchClosed();
    }

    // ═══════════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════════

    private void requireProbe(WebElement row) {
        String desc = row.getAttribute("content-desc");
        if (desc == null || !desc.contains(PREFIX)) {
            throw new IllegalStateException("The first row is not a probe record, refusing to change it: " + desc);
        }
    }

    private void create(String name, String part, String what) {
        openAdd();
        type(NAME, name);
        type(PART, part);
        type(STOCK, "1");
        pickFirstUom();
        tapFirst(SUBMIT, "Submit (" + what + ")");
        watch("after Submit (" + what + ")", 6);
        if (anyPresent(List.of(NAME))) close("Add (" + what + ") still open");
    }

    private void openUom(String where) throws Exception {
        tap(UOM, "UOM dropdown (" + where + ")");
        watch("UOM options (" + where + ")", 2);
        dump("uom-options");
        printLabelled("UOM options");
        dismissMenu();
    }

    private void pickFirstUom() {
        tap(UOM, "UOM dropdown");
        waitPresent(AppiumBy.accessibilityId("Dismiss"), 5);
        long end = System.currentTimeMillis() + 5_000L;
        while (System.currentTimeMillis() < end) {
            for (WebElement o : driver.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().className(\"android.widget.Button\").descriptionMatches(\".+\")"))) {
                String d = o.getAttribute("content-desc");
                if (d != null && !d.equals("Dismiss") && !d.startsWith("UOM") && !d.startsWith("Submit") && !d.startsWith("Save")) {
                    act.tapElementRealistic(o);
                    waitAbsent(AppiumBy.accessibilityId("Dismiss"), 4);
                    System.out.println("[SP] picked UOM '" + d + "', the dropdown now reads '"
                            + waitFor(UOM, 5).getAttribute("content-desc").replace("\n", " / ") + "'");
                    return;
                }
            }
        }
        System.out.println("[SP] no UOM option found to pick");
        dismissMenu();
    }

    private void dismissMenu() {
        List<WebElement> barrier = driver.findElements(AppiumBy.accessibilityId("Dismiss"));
        if (barrier.isEmpty()) return;
        act.tapAtRealistic(30, 250);
        waitAbsent(AppiumBy.accessibilityId("Dismiss"), 4);
    }

    private void openAdd() {
        tapFirst(ADD, "Add");
        waitFor(NAME, 10);
        System.out.println("[SP] Add form title: " + descStartingWith("Add"));
    }

    private void close(String label) {
        new KeyboardUtils(driver).dismissKeyboardWithoutBack();
        tapClose("Close X (" + label + ")");
        boolean alert = waitPresent(AppiumBy.accessibilityId("Confirmation Alert"), 3);
        System.out.println("[SP] EXIT CASE '" + label + "' -> Confirmation Alert: " + alert);
        if (alert) {
            tapFirst(List.of(Locators.id("backPop_confirmExitBtn"), Locators.id("backPop_confirmExitBtn"),
                    AppiumBy.accessibilityId("Yes, Exit")), "Yes, Exit");
        }
        waitAbsent(NAME, 8);
        waitAbsent(NEW_STOCK, 4);
    }

    /**
     * A popup grown to full height (a 250-character description does it) puts the close X at
     * y 94-178, under a 145 px status bar: a tap at its centre reaches the status bar, not the app.
     * So tap inside the X but below the status bar.
     */
    private void tapClose(String what) {
        WebElement x = null;
        long end = System.currentTimeMillis() + 10_000L;
        while (x == null && System.currentTimeMillis() < end) {
            for (By by : CLOSE) {
                List<WebElement> found = driver.findElements(by);
                if (!found.isEmpty()) { x = found.get(0); break; }
            }
        }
        if (x == null) throw new IllegalStateException(what + " not found by any of " + CLOSE);
        Rectangle r = x.getRect();
        int y = Math.min(Math.max(r.getY() + r.getHeight() / 2, DeviceMetrics.statusBarHeight(driver) + 12),
                r.getY() + r.getHeight() - 4);
        act.tapAtRealistic(r.getX() + r.getWidth() / 2, y);
        System.out.println("[SP] tapped " + what + " at y " + y + " (X spans " + r.getY() + "-" + (r.getY() + r.getHeight()) + ")");
    }

    private void search(String text) {
        new SearchUtils(driver).ensureSearchClosed();
        new SearchUtils(driver).searchRecord(text);
        watch("search '" + text + "'", 3);
    }

    private void swipe(WebElement row) {
        driver.executeScript("mobile: swipeGesture", Map.of("elementId", ((org.openqa.selenium.remote.RemoteWebElement) row).getId(),
                "direction", "left", "percent", 0.75));
        watch("after the swipe", 2);
    }

    private void longPress(WebElement row) {
        driver.executeScript("mobile: longClickGesture", Map.of("elementId", ((org.openqa.selenium.remote.RemoteWebElement) row).getId(),
                "duration", 1200));
        watch("after the long press", 2);
    }

    private void type(By field, String value) {
        WebElement f = waitFor(field, 8);
        new KeyboardUtils(driver).clearAndType(f, value);
        new KeyboardUtils(driver).dismissKeyboardWithoutBack();
    }

    private String text(By field) {
        String t = waitFor(field, 5).getText();
        return t == null ? "" : t;
    }

    private String hint(By field) {
        String h = waitFor(field, 5).getAttribute("hint");
        return h == null ? "" : h;
    }

    private void printFields(String when) {
        for (By f : List.of(NAME, PART, DESC, STOCK, UOM)) printField(when, f);
    }

    private void printStockFields(String when) {
        for (By f : List.of(Locators.id("stockUpdate_spareNameField"), Locators.id("stockUpdate_partNoField"),
                Locators.id("stockUpdate_uomDropdown"), Locators.id("stockUpdate_currentStockField"), NEW_STOCK, REMARKS)) {
            printField(when, f);
        }
    }

    private void printField(String when, By f) {
        List<WebElement> found = driver.findElements(f);
        if (found.isEmpty()) {
            System.out.println("[SP] " + when + ": " + f + " ABSENT");
            return;
        }
        WebElement e = found.get(0);
        System.out.println("[SP] " + when + ": " + e.getAttribute("resource-id") + " class=" + e.getAttribute("className")
                + " text='" + e.getText() + "' desc='" + e.getAttribute("content-desc") + "' hint='" + e.getAttribute("hint")
                + "' enabled=" + e.isEnabled());
    }

    private void tap(By by, String what) {
        act.tapElementRealistic(waitFor(by, 8));
        System.out.println("[SP] tapped " + what);
    }

    private void tapFirst(List<By> candidates, String what) {
        long end = System.currentTimeMillis() + 10_000L;
        while (System.currentTimeMillis() < end) {
            for (By by : candidates) {
                List<WebElement> found = driver.findElements(by);
                if (!found.isEmpty()) {
                    act.tapElementRealistic(found.get(0));
                    System.out.println("[SP] tapped " + what + " via " + by);
                    return;
                }
            }
        }
        throw new IllegalStateException(what + " not found by any of " + candidates);
    }

    private boolean anyPresent(List<By> candidates) {
        for (By by : candidates) if (!driver.findElements(by).isEmpty()) return true;
        return false;
    }

    private WebElement waitFor(By by, int secs) {
        long end = System.currentTimeMillis() + secs * 1000L;
        while (System.currentTimeMillis() < end) {
            List<WebElement> found = driver.findElements(by);
            if (!found.isEmpty()) return found.get(0);
        }
        throw new IllegalStateException("Not found within " + secs + " s: " + by);
    }

    private boolean waitPresent(By by, int secs) {
        long end = System.currentTimeMillis() + secs * 1000L;
        while (System.currentTimeMillis() < end) {
            if (!driver.findElements(by).isEmpty()) return true;
        }
        return false;
    }

    private void waitAbsent(By by, int secs) {
        long end = System.currentTimeMillis() + secs * 1000L;
        while (System.currentTimeMillis() < end) {
            if (driver.findElements(by).isEmpty()) return;
        }
        System.out.println("[SP] still present after " + secs + " s: " + by);
    }

    private String descStartingWith(String start) {
        List<WebElement> found = driver.findElements(Locators.descriptionStartingWith(start));
        return found.isEmpty() ? "<none>" : found.get(0).getAttribute("content-desc").replace("\n", " / ");
    }

    private List<String> rowDescs(int max) {
        List<String> out = new ArrayList<>();
        for (WebElement r : driver.findElements(ROWS)) {
            if (out.size() >= max) break;
            try {
                out.add(r.getAttribute("resource-id") + " = \"" + String.valueOf(r.getAttribute("content-desc")).replace("\n", " / ") + "\"");
            } catch (Exception stale) {
                out.add("<stale>");
            }
        }
        return out;
    }

    private void watch(String tag, int secs) {
        System.out.println("[SP] --- " + tag + " ---");
        Set<String> seen = new LinkedHashSet<>();
        long end = System.currentTimeMillis() + secs * 1000L;
        while (System.currentTimeMillis() < end) {
            for (WebElement n : driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().descriptionMatches(\".+\")"))) {
                try {
                    String d = n.getAttribute("content-desc");
                    if (d.contains("notification") || d.matches("[0-9]{1,2}:[0-9]{2}.*")) continue;
                    if (seen.add(d)) System.out.println("[SP]    \"" + d.replace("\n", " / ") + "\"");
                } catch (Exception stale) {
                    System.out.println("[SP]    <stale node>");
                }
            }
        }
    }

    private void printLabelled(String tag) {
        System.out.println("[SP] --- nodes on " + tag + " ---");
        for (String node : driver.getPageSource().split("<")) {
            if (!node.contains("package=\"" + testBase.BaseClass.APP_PACKAGE + "\"")) continue;
            String id = attr(node, "resource-id"), desc = attr(node, "content-desc"), text = attr(node, "text"), hint = attr(node, "hint");
            if (id.isEmpty() && desc.isEmpty() && text.isEmpty() && hint.isEmpty()) continue;
            System.out.println("[SP]    " + attr(node, "class").replaceAll(".*\\.", "") + " id=" + id + " desc=\"" + desc.replace("&#10;", " / ")
                    + "\" text=\"" + text + "\" hint=\"" + hint + "\" enabled=" + attr(node, "enabled"));
        }
    }

    private static String attr(String node, String name) {
        int i = node.indexOf(" " + name + "=\"");
        if (i < 0) return "";
        int start = i + name.length() + 3;
        int end = node.indexOf('"', start);
        return end < 0 ? "" : node.substring(start, end);
    }

    private void dump(String screen) throws Exception {
        Path out = Paths.get("target", "ids", String.format("spares-%02d-%s.xml", ++dumpNo, screen));
        Files.createDirectories(out.getParent());
        Files.writeString(out, driver.getPageSource());
        System.out.println("[SP] dumped " + out);
        printLabelled(screen);
    }

    private void dumpQuietly(String screen) {
        try {
            dump(screen);
        } catch (Exception e) {
            System.out.println("[SP] could not dump " + screen + ": " + e);
        }
    }

    private void recoverToList() {
        dismissMenu();
        for (int i = 0; i < 3 && anyPresent(CLOSE); i++) {
            try {
                close("recovery");
            } catch (Exception e) {
                System.out.println("[SP] recovery close failed: " + e);
            }
        }
        try {
            new SearchUtils(driver).ensureSearchClosed();
        } catch (Exception e) {
            System.out.println("[SP] recovery search close failed: " + e);
        }
    }

    private void start() {
        new utilities.AuthGate(driver).clearIfShowing(60);
        if (anyPresent(List.of(NAME, NEW_STOCK))) close("left open by an earlier run");
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (login.isLoginScreenVisible()) {
            login.switchToTestEnvIfNeeded();
            login.enterEmail("anilkumar.m@apms.ai");
            login.enterPassword("1234");
            login.clickLogin();
        }
        UserCreatePage nav = new UserCreatePage(driver);
        nav.clickOnProfileIcon();
        nav.clickOnSectionHeader("Configurations");
        nav.clickOnFeature("Spares");
        waitFor(ROWS, 20);
    }
}
