package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;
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
 *   mvn test -Dtest=ProbeProductGroupRules -Dudid=emulator-5554 -DdevicePin=1234 [-Dsections=a,b]
 *
 * Product Group screens and rules on the current build. Saves only groups named PG_Probe…; edits only those.
 * Sections: screens, create, rules, dup, exit, sort, filter, search, edit.
 */
public class ProbeProductGroupRules {

    private static final String SECTIONS = System.getProperty("sections", "all");
    private static final String PREFIX = "PG_Probe";

    private static final List<By> ADD_CANDIDATES = List.of(Locators.BOTTOM_BAR_ADD, Locators.id("productGroup_addBtn"),
            Locators.id("productGroupPage_addBtn"));
    private static final List<By> SORT_CANDIDATES = List.of(Locators.BOTTOM_BAR_SORT, Locators.id("productGroup_sortBtn"),
            Locators.id("productGroupPage_sortBtn"));
    private static final List<By> FILTER_CANDIDATES = List.of(Locators.BOTTOM_BAR_FILTER, Locators.id("productGroup_filterBtn"),
            Locators.id("productGroupPage_filterBtn"));
    private static final List<By> CLOSE_CANDIDATES = List.of(Locators.id("popupTitle_close"), Locators.id("popupTitle_close"),
            Locators.id("popupTitleMain_close"), Locators.id("popupTitleMain_close"));
    private static final List<By> SUBMIT_CANDIDATES = List.of(Locators.id("addProductGroup_submitBtn"),
            Locators.id("addProductGroup_submitBtn"));

    private static final By NAME = Locators.id("addProductGroup_nameField");
    private static final By CODE = Locators.id("addProductGroup_codeField");
    private static final By DESC = Locators.id("addProductGroup_descField");
    private static final By ROWS = Locators.idMatching("productGroupWidget_card_[0-9]+");

    private AndroidDriver driver;
    private ActionHelper act;
    private int dumpNo = 0;
    private final long run = System.currentTimeMillis() % 100000;

    @Test
    public void probeProductGroupRules() throws Exception {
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
            section("sort", this::sortOptions);
            section("filter", this::filterOptions);
            section("search", this::searchRules);
            section("edit", this::editRules);
            section("sortcheck", this::sortCheck);
        } finally {
            base.quitDriver();
        }
    }

    private interface Section { void run() throws Exception; }

    private void section(String name, Section body) {
        if (!"all".equals(SECTIONS) && !List.of(SECTIONS.split(",")).contains(name)) return;
        System.out.println("[PG] ===== " + name.toUpperCase() + " =====");
        try {
            body.run();
        } catch (Exception | AssertionError e) {
            System.out.println("[PG] SECTION " + name + " FAILED: " + e);
            dumpQuietly("failed-" + name);
            recoverToList();
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  SECTIONS
    // ═══════════════════════════════════════════════════════════

    private void screens() throws Exception {
        dump("list");
        System.out.println("[PG] header: " + descStartingWith("Product Groups"));
        System.out.println("[PG] first rows: " + rowDescs(4));
        openAdd();
        dump("add");
        close("Add, untouched");
        WebElement row = waitFor(ROWS, 10);
        act.tapElementRealistic(row);
        watch("after tapping the first row", 3);
        dump("view");
        close("View");
        swipe(waitFor(ROWS, 10));
        dump("row-swiped");
        tapFirst(List.of(Locators.idMatching("productGroupWidget_editBtn_.*"), AppiumBy.accessibilityId("Edit")), "Edit");
        watch("after Edit", 3);
        dump("edit");
        close("Edit, untouched");
        tapFirst(SORT_CANDIDATES, "Sort");
        watch("Sort popup", 2);
        dump("sort");
        tapFirst(CLOSE_CANDIDATES, "Close Sort");
        tapFirst(FILTER_CANDIDATES, "Filter");
        watch("Filter popup", 2);
        dump("filter");
        tapFirst(CLOSE_CANDIDATES, "Close Filter");
    }

    private void createAndRead() throws Exception {
        String name = PREFIX + run, code = "PGP" + run;
        System.out.println("[PG] header before: " + descStartingWith("Product Groups"));
        openAdd();
        type(NAME, name);
        type(CODE, code);
        type(DESC, "Probe description " + run);
        printFields("Add, filled");
        tapFirst(SUBMIT_CANDIDATES, "Submit");
        watch("after Submit", 6);
        System.out.println("[PG] header after: " + descStartingWith("Product Groups"));
        search(name);
        System.out.println("[PG] rows for '" + name + "': " + rowDescs(5));
        act.tapElementRealistic(waitFor(ROWS, 10));
        watch("View of the new group", 3);
        dump("view-created");
        printFields("View");
        close("View of the new group");
        swipe(waitFor(ROWS, 10));
        tapFirst(List.of(Locators.idMatching("productGroupWidget_editBtn_.*"), AppiumBy.accessibilityId("Edit")), "Edit");
        watch("Edit of the new group", 3);
        dump("edit-created");
        printFields("Edit");
        tapFirst(SUBMIT_CANDIDATES, "Save without changes");
        watch("after Save without changes", 5);
        if (anyPresent(List.of(NAME))) close("Edit after Save without changes");
        new SearchUtils(driver).ensureSearchClosed();
    }

    private void fieldRules() throws Exception {
        openAdd();
        tapFirst(SUBMIT_CANDIDATES, "Submit, empty");
        watch("after an empty Submit", 3);
        printFields("after an empty Submit");
        type(NAME, "     ");
        type(CODE, "     ");
        tapFirst(SUBMIT_CANDIDATES, "Submit, spaces only");
        watch("after a spaces-only Submit", 3);
        printFields("after a spaces-only Submit");
        type(NAME, "N".repeat(300));
        type(CODE, "C".repeat(300));
        type(DESC, "D".repeat(600));
        System.out.println("[PG] kept: name " + text(NAME).length() + ", code " + text(CODE).length() + ", description " + text(DESC).length());
        close("Add, long values");
        String special = PREFIX + "Sp" + run + "@#&*";
        openAdd();
        type(NAME, special);
        type(CODE, "PGS" + run + "@#-_ x");
        printFields("special characters typed");
        tapFirst(SUBMIT_CANDIDATES, "Submit, special characters");
        watch("after Submit with special characters", 6);
        if (anyPresent(List.of(NAME))) close("Add, special characters refused");
        String trimmed = PREFIX + "Trim" + run;
        openAdd();
        type(NAME, "  " + trimmed + "  ");
        type(CODE, "  PGT" + run + "  ");
        tapFirst(SUBMIT_CANDIDATES, "Submit, padded values");
        watch("after Submit with padded values", 6);
        if (anyPresent(List.of(NAME))) close("Add, padded values refused");
        search(trimmed);
        System.out.println("[PG] rows for '" + trimmed + "': " + rowDescs(3));
        new SearchUtils(driver).ensureSearchClosed();
    }

    private void duplicates() throws Exception {
        String name = PREFIX + "Dup" + run, code = "PGD" + run;
        create(name, code, "first");
        openAdd();
        type(NAME, name);
        type(CODE, "PGE" + run);
        tapFirst(SUBMIT_CANDIDATES, "Submit, same name, other code");
        watch("after Submit with a duplicate name", 6);
        if (anyPresent(List.of(NAME))) close("Add, duplicate name");
        openAdd();
        type(NAME, PREFIX + "Dup2" + run);
        type(CODE, code);
        tapFirst(SUBMIT_CANDIDATES, "Submit, other name, same code");
        watch("after Submit with a duplicate code", 6);
        if (anyPresent(List.of(NAME))) close("Add, duplicate code");
        openAdd();
        type(NAME, PREFIX + "Dup3" + run);
        type(CODE, code.toLowerCase());
        tapFirst(SUBMIT_CANDIDATES, "Submit, other name, same code in lower case");
        watch("after Submit with a lower-case duplicate code", 6);
        if (anyPresent(List.of(NAME))) close("Add, lower-case duplicate code");
        search(name);
        System.out.println("[PG] rows for '" + name + "': " + rowDescs(5));
        new SearchUtils(driver).ensureSearchClosed();
    }

    private void exitRules() throws Exception {
        openAdd();
        close("Add, nothing touched");
        openAdd();
        type(NAME, PREFIX + "Exit");
        close("Add, name typed");
        openAdd();
        type(CODE, "PGX" + run);
        close("Add, code typed");
        openAdd();
        type(DESC, "typed");
        close("Add, description typed");
        openAdd();
        type(NAME, PREFIX + "Exit");
        type(NAME, "");
        close("Add, name typed then cleared");
    }

    private void sortOptions() throws Exception {
        tapFirst(SORT_CANDIDATES, "Sort");
        watch("Sort popup", 2);
        printLabelled("Sort popup");
        By nameOption = Locators.id("sortWidget_option_product_group_name");
        if (anyPresent(List.of(nameOption))) {
            tap(nameOption, "Name option");
            tapFirst(List.of(Locators.id("sortWidget_ascBtn_product_group_name")), "Name Asc");
            tapFirst(List.of(Locators.id("productGroupSort_applyBtn"), Locators.id("productGroupSort_applyBtn")), "Apply");
            watch("after Name Asc", 3);
            System.out.println("[PG] rows by Name Asc: " + rowDescs(8));
        } else {
            tapFirst(CLOSE_CANDIDATES, "Close Sort");
        }
    }

    private void filterOptions() throws Exception {
        tapFirst(FILTER_CANDIDATES, "Filter");
        watch("Filter popup", 2);
        printLabelled("Filter popup");
        tapFirst(CLOSE_CANDIDATES, "Close Filter");
    }

    private void searchRules() throws Exception {
        String name = PREFIX + run, code = "PGP" + run;
        search(name.toUpperCase());
        System.out.println("[PG] rows for the upper-case name: " + rowDescs(3));
        new SearchUtils(driver).ensureSearchClosed();
        search(code);
        System.out.println("[PG] rows for the code '" + code + "': " + rowDescs(3));
        new SearchUtils(driver).ensureSearchClosed();
        search("NoSuchGroup" + run);
        watch("search with no match", 3);
        System.out.println("[PG] rows for no match: " + rowDescs(3));
        new SearchUtils(driver).ensureSearchClosed();
    }

    private void editRules() throws Exception {
        String name = PREFIX + run;
        search(name);
        WebElement row = waitFor(ROWS, 10);
        String desc = row.getAttribute("content-desc");
        if (desc == null || !desc.contains(PREFIX)) {
            throw new IllegalStateException("The first row is not a probe record, refusing to edit it: " + desc);
        }
        swipe(row);
        tapFirst(List.of(Locators.idMatching("productGroupWidget_editBtn_.*"), AppiumBy.accessibilityId("Edit")), "Edit");
        watch("Edit", 3);
        printFields("Edit, as loaded");
        type(NAME, name);
        close("Edit, name retyped unchanged");
        swipe(waitFor(ROWS, 10));
        tapFirst(List.of(Locators.idMatching("productGroupWidget_editBtn_.*"), AppiumBy.accessibilityId("Edit")), "Edit");
        watch("Edit again", 3);
        type(CODE, "PGQ" + run);
        type(NAME, name + "R");
        type(DESC, "Probe description changed " + run);
        tapFirst(SUBMIT_CANDIDATES, "Save after changing every field");
        watch("after Save with changes", 6);
        if (anyPresent(List.of(NAME))) close("Edit, refused save");
        new SearchUtils(driver).ensureSearchClosed();
        search(name + "R");
        System.out.println("[PG] rows after the rename: " + rowDescs(3));
        act.tapElementRealistic(waitFor(ROWS, 10));
        watch("View after the edit", 3);
        printFields("View after the edit");
        close("View after the edit");
        new SearchUtils(driver).ensureSearchClosed();
    }

    private void sortCheck() throws Exception {
        System.out.println("[PG] default order: " + rowDescs(8));
        for (String dir : List.of("desc", "asc")) {
            tapFirst(SORT_CANDIDATES, "Sort");
            tap(Locators.id("sortWidget_option_product_grp_name"), "Name option");
            tap(Locators.id("sortWidget_" + dir + "Btn_product_grp_name"), "Name " + dir);
            tapFirst(List.of(Locators.id("productGroupSort_applyBtn"), Locators.id("productGroupSort_applyBtn")), "Apply");
            watch("after Name " + dir, 3);
            System.out.println("[PG] rows by Name " + dir + ": " + rowDescs(8));
        }
        new SearchUtils(driver).searchRecord("PG_");
        watch("search 'PG_' with Name Asc applied", 3);
        System.out.println("[PG] header: " + descStartingWith("Product Groups"));
        System.out.println("[PG] rows for 'PG_' with Name Asc applied: " + rowDescs(8));
        new SearchUtils(driver).ensureSearchClosed();
        watch("search closed", 2);
        System.out.println("[PG] rows after closing the search: " + rowDescs(8));
    }

    // ═══════════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════════

    private void create(String name, String code, String what) {
        openAdd();
        type(NAME, name);
        type(CODE, code);
        tapFirst(SUBMIT_CANDIDATES, "Submit (" + what + ")");
        watch("after Submit (" + what + ")", 6);
        if (anyPresent(List.of(NAME))) close("Add (" + what + ") still open");
    }

    private void openAdd() {
        tapFirst(ADD_CANDIDATES, "Add");
        waitFor(NAME, 10);
        System.out.println("[PG] Add form title: " + descStartingWith("Add"));
    }

    private void close(String label) {
        new KeyboardUtils(driver).dismissKeyboardWithoutBack();
        tapFirst(CLOSE_CANDIDATES, "Close X (" + label + ")");
        boolean alert = waitPresent(AppiumBy.accessibilityId("Confirmation Alert"), 3);
        System.out.println("[PG] EXIT CASE '" + label + "' -> Confirmation Alert: " + alert);
        if (alert) {
            printLabelled("Confirmation Alert");
            tapFirst(List.of(Locators.id("backPop_confirmExitBtn"), Locators.id("backPop_confirmExitBtn"),
                    AppiumBy.accessibilityId("Yes, Exit")), "Yes, Exit");
        }
        waitAbsent(NAME, 8);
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

    private void type(By field, String value) {
        WebElement f = waitFor(field, 8);
        new KeyboardUtils(driver).clearAndType(f, value);
        new KeyboardUtils(driver).dismissKeyboardWithoutBack();
    }

    private String text(By field) {
        String t = waitFor(field, 5).getText();
        return t == null ? "" : t;
    }

    private void printFields(String when) {
        for (By f : List.of(NAME, CODE, DESC)) {
            List<WebElement> found = driver.findElements(f);
            if (found.isEmpty()) {
                System.out.println("[PG] " + when + ": " + f + " ABSENT");
                continue;
            }
            WebElement e = found.get(0);
            System.out.println("[PG] " + when + ": " + e.getAttribute("resource-id") + " class=" + e.getAttribute("className")
                    + " text='" + e.getText() + "' hint='" + e.getAttribute("hint") + "' enabled=" + e.isEnabled());
        }
    }

    private void tap(By by, String what) {
        act.tapElementRealistic(waitFor(by, 8));
        System.out.println("[PG] tapped " + what);
    }

    private void tapFirst(List<By> candidates, String what) {
        long end = System.currentTimeMillis() + 10_000L;
        while (System.currentTimeMillis() < end) {
            for (By by : candidates) {
                List<WebElement> found = driver.findElements(by);
                if (!found.isEmpty()) {
                    act.tapElementRealistic(found.get(0));
                    System.out.println("[PG] tapped " + what + " via " + by);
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
        System.out.println("[PG] still present after " + secs + " s: " + by);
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
        System.out.println("[PG] --- " + tag + " ---");
        Set<String> seen = new LinkedHashSet<>();
        long end = System.currentTimeMillis() + secs * 1000L;
        while (System.currentTimeMillis() < end) {
            for (WebElement n : driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().descriptionMatches(\".+\")"))) {
                try {
                    String d = n.getAttribute("content-desc");
                    if (d.contains("notification") || d.matches("[0-9]{1,2}:[0-9]{2}.*")) continue;
                    if (seen.add(d)) System.out.println("[PG]    \"" + d.replace("\n", " / ") + "\"");
                } catch (Exception stale) {
                    System.out.println("[PG]    <stale node>");
                }
            }
        }
    }

    private void printLabelled(String tag) {
        System.out.println("[PG] --- nodes on " + tag + " ---");
        for (String node : driver.getPageSource().split("<")) {
            if (!node.contains("package=\"" + testBase.BaseClass.APP_PACKAGE + "\"")) continue;
            String id = attr(node, "resource-id"), desc = attr(node, "content-desc"), text = attr(node, "text"), hint = attr(node, "hint");
            if (id.isEmpty() && desc.isEmpty() && text.isEmpty() && hint.isEmpty()) continue;
            System.out.println("[PG]    " + attr(node, "class").replaceAll(".*\\.", "") + " id=" + id + " desc=\"" + desc.replace("&#10;", " / ")
                    + "\" text=\"" + text + "\" hint=\"" + hint + "\" enabled=" + attr(node, "enabled") + " checked=" + attr(node, "checked"));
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
        Path out = Paths.get("target", "ids", String.format("pgroups-%02d-%s.xml", ++dumpNo, screen));
        Files.createDirectories(out.getParent());
        Files.writeString(out, driver.getPageSource());
        System.out.println("[PG] dumped " + out);
        printLabelled(screen);
    }

    private void dumpQuietly(String screen) {
        try {
            dump(screen);
        } catch (Exception e) {
            System.out.println("[PG] could not dump " + screen + ": " + e);
        }
    }

    private void recoverToList() {
        for (int i = 0; i < 3 && anyPresent(CLOSE_CANDIDATES); i++) {
            try {
                close("recovery");
            } catch (Exception e) {
                System.out.println("[PG] recovery close failed: " + e);
            }
        }
        try {
            new SearchUtils(driver).ensureSearchClosed();
        } catch (Exception e) {
            System.out.println("[PG] recovery search close failed: " + e);
        }
    }

    private void start() {
        new utilities.AuthGate(driver).clearIfShowing(60);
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
        nav.clickOnFeature("Product Groups");
        waitFor(ROWS, 20);
    }
}
