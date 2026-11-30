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
import utilities.KeyboardUtils;
import utilities.Locators;
import utilities.SearchUtils;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 *   mvn test -Dtest=ProbeMachineGroupRules -Dudid=emulator-5554 -DdevicePin=1234 [-Dsections=a,b]
 *
 * Machine Group behaviour on the current build. Saves only groups named MchGrp_Probe…; edits only those.
 */
public class ProbeMachineGroupRules {

    private static final String SECTIONS = System.getProperty("sections", "all");
    private static final By ADD_BTN = Locators.id("machineGroup_addBtn");
    private static final By NAME = Locators.id("addMcGroup_nameField");
    private static final By ADD_MACHINE = Locators.id("addMcGroup_addMachineBtn");
    private static final By SUBMIT = Locators.id("addMcGroup_submitBtn");
    private static final By CLOSE = Locators.id("popupTitle_close");
    private static final By SHEET_SUBMIT = Locators.id("mcGroupBottomList_submitBtn");
    private static final By TILES = Locators.idMatching("mcGroupBottomList_machineTile_[0-9]+");
    private static final By ROWS = Locators.idMatching("mcGroup_row_[0-9]+");

    private AndroidDriver driver;
    private ActionHelper act;

    @Test
    public void probeMachineGroupRules() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        act = new ActionHelper(driver);
        try {
            start();
            if (wants("exit")) exitRules();
            if (wants("create")) createAndRead();
            if (wants("rules")) nameRules();
            if (wants("sort")) sortOrders();
            if (wants("filter")) filterCounts();
            if (wants("search")) searchCase();
            if (wants("sheet")) sheetBehaviour();
            if (wants("alert")) alertIds();
            if (wants("sheetui")) sheetControls();
            if (wants("editrules")) editRules();
            if (wants("searchtree")) searchTree();
        } finally {
            base.quitDriver();
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  SECTIONS
    // ═══════════════════════════════════════════════════════════

    private void exitRules() {
        System.out.println("[MG] ===== EXIT ALERT RULES =====");
        openAdd();
        closeAndReport("Add, nothing touched");
        openAdd();
        type(NAME, "MchGrp_ProbeExit");
        closeAndReport("Add, name typed");
        openAdd();
        pickMachines(1);
        closeAndReport("Add, one machine added only");
        openAdd();
        pickMachines(1);
        removeAllChecklist();
        closeAndReport("Add, machine added then removed");
    }

    private void createAndRead() throws Exception {
        System.out.println("[MG] ===== CREATE + READ BACK =====");
        String name = "MchGrp_Probe" + (System.currentTimeMillis() % 100000);
        int before = headerCount();
        openAdd();
        type(NAME, name);
        List<String> picked = pickMachines(2);
        System.out.println("[MG] picked " + picked);
        printLabelled("Add popup with 2 machines");
        Files.writeString(Paths.get("target", "ids", "mgroups-10-add-two-machines.xml"), driver.getPageSource());
        tap(SUBMIT, "Submit");
        watch("after Submit", 6);
        System.out.println("[MG] count " + before + " -> " + headerCount());
        new SearchUtils(driver).searchRecord(name);
        System.out.println("[MG] row: " + rowDescs());
        WebElement row = waitFor(ROWS, 10);
        act.tapElementRealistic(row);
        waitDesc("View Machine Group", 10);
        printLabelled("View of a named group");
        Files.writeString(Paths.get("target", "ids", "mgroups-11-view-named.xml"), driver.getPageSource());
        tap(CLOSE, "Close View");
        waitGone("View Machine Group", 8);
        WebElement again = waitFor(ROWS, 10);
        driver.executeScript("mobile: swipeGesture", Map.of("elementId", ((org.openqa.selenium.remote.RemoteWebElement) again).getId(),
                "direction", "left", "percent", 0.75));
        tap(Locators.idMatching("mcGroup_editBtn_[0-9]+"), "Edit");
        waitDesc("Edit Machine Group", 10);
        printLabelled("Edit of a named group");
        Files.writeString(Paths.get("target", "ids", "mgroups-12-edit-named.xml"), driver.getPageSource());
        tap(SUBMIT, "Save without changes");
        watch("after Save without changes", 5);
        if (present(Locators.descriptionStartingWith("Edit Machine Group"))) {
            type(NAME, name + "R");
            tap(SUBMIT, "Save after rename");
            watch("after Save with a rename", 6);
        }
        new SearchUtils(driver).ensureSearchClosed();
    }

    private void nameRules() {
        System.out.println("[MG] ===== NAME RULES =====");
        openAdd();
        WebElement name = waitFor(NAME, 8);
        new KeyboardUtils(driver).clearAndType(name, "N".repeat(300));
        System.out.println("[MG] typed 300, kept " + waitFor(NAME, 5).getText().length());
        new KeyboardUtils(driver).clearAndType(waitFor(NAME, 5), "     ");
        pickMachines(1);
        tap(SUBMIT, "Submit with a spaces-only name");
        watch("after spaces-only Submit", 4);
        System.out.println("[MG] name hint: " + waitFor(NAME, 5).getAttribute("hint"));
        new KeyboardUtils(driver).clearAndType(waitFor(NAME, 5), "MchGrp_ProbeNoMachine");
        removeAllChecklist();
        tap(SUBMIT, "Submit with no machines");
        watch("after Submit with no machines", 5);
        closeAnyway();

        new SearchUtils(driver).searchRecord("MchGrp_Probe");
        new WebDriverWait(driver, Duration.ofSeconds(4)).until(d -> true);
        String existing = null;
        for (String d : rowDescs()) {
            String[] l = d.split(" / ");
            if (l.length > 2 && l[1].trim().startsWith("MchGrp_Probe")) { existing = l[1].trim(); break; }
        }
        new SearchUtils(driver).ensureSearchClosed();
        if (existing == null) { System.out.println("[MG] no MchGrp_Probe group found for the duplicate test"); return; }
        int before = headerCount();
        openAdd();
        type(NAME, existing);
        pickMachines(1);
        tap(SUBMIT, "Submit a duplicate name '" + existing + "'");
        watch("after duplicate-name Submit", 6);
        System.out.println("[MG] popup still open: " + present(Locators.descriptionStartingWith("Add New Machine Group")) + "; count " + before + " -> " + headerCount());
        closeAnyway();

        openAdd();
        type(NAME, "  MchGrp_ProbeTrim" + (System.currentTimeMillis() % 10000) + "  ");
        pickMachines(1);
        tap(SUBMIT, "Submit a padded name");
        watch("after padded-name Submit", 5);
        closeAnyway();
    }

    private void sortOrders() {
        System.out.println("[MG] ===== SORT ORDERS =====");
        String[][] runs = {{"mc_group_name", "asc"}, {"mc_group_name", "desc"}, {"mc_group_gid", "asc"}, {"mc_group_gid", "desc"},
                {"status", "asc"}, {"status", "desc"}};
        for (String[] run : runs) {
            tap(Locators.id("machineGroup_sortBtn"), "Sort");
            waitFor(Locators.id("mcGroupSort_applyBtn"), 8);
            tap(Locators.id("sortWidget_option_" + run[0]), run[0]);
            tap(Locators.id("sortWidget_" + run[1] + "Btn_" + run[0]), run[1]);
            tap(Locators.id("mcGroupSort_applyBtn"), "Apply");
            waitGoneId("mcGroupSort_applyBtn", 8);
            waitFor(ROWS, 10);
            System.out.println("[MG] " + run[0] + " " + run[1] + " -> " + rowDescs());
        }
    }

    private void filterCounts() {
        System.out.println("[MG] ===== FILTER =====");
        System.out.println("[MG] total " + headerCount());
        for (String chip : new String[]{"Active", "Inactive"}) {
            tap(Locators.id("machineGroup_filterBtn"), "Filter");
            waitFor(Locators.id("filterWidget_applyBtn"), 8);
            tap(AppiumBy.accessibilityId(chip), chip);
            tap(Locators.id("filterWidget_applyBtn"), "Apply");
            waitGoneId("filterWidget_applyBtn", 8);
            new WebDriverWait(driver, Duration.ofSeconds(8)).until(d -> true);
            System.out.println("[MG] " + chip + " -> header " + headerCount() + " rows " + rowDescs());
            tap(Locators.id("machineGroup_filterBtn"), "Filter");
            waitFor(Locators.id("filterWidget_applyBtn"), 8);
            tap(AppiumBy.accessibilityId(chip), chip + " again");
            tap(Locators.id("filterWidget_applyBtn"), "Apply");
            waitGoneId("filterWidget_applyBtn", 8);
            System.out.println("[MG] cleared -> header " + headerCount());
        }
    }

    private void searchCase() {
        System.out.println("[MG] ===== SEARCH CASE =====");
        for (String term : new String[]{"mchgrp_", "MCHGRP_", "MchGrp_"}) {
            new SearchUtils(driver).ensureSearchClosed();
            new SearchUtils(driver).searchRecord(term);
            new WebDriverWait(driver, Duration.ofSeconds(4)).until(d -> true);
            System.out.println("[MG] search '" + term + "' -> " + rowDescs().size() + " rows " + rowDescs());
        }
        new SearchUtils(driver).ensureSearchClosed();
    }

    private void sheetBehaviour() throws Exception {
        System.out.println("[MG] ===== SHEET BEHAVIOUR =====");
        openAdd();
        List<String> first = pickMachines(1);
        System.out.println("[MG] checklist after one pick: " + first);
        printLabelled("Add popup after the first pick");
        waitForPlusToSettle();
        for (WebElement n : driver.findElements(Locators.idMatching("addMcGroup_(addMachineBtn|removeMachineBtn_.*)"))) {
            org.openqa.selenium.Rectangle r = n.getRect();
            System.out.println("[MG] bounds " + n.getAttribute("resource-id") + " x=" + r.getX() + " y=" + r.getY() + " w=" + r.getWidth() + " h=" + r.getHeight());
        }
        for (WebElement n : driver.findElements(Locators.id("addMcGroup_addMachineBtn"))) {
            org.openqa.selenium.Rectangle r = n.getRect();
            System.out.println("[MG] bounds '+' inner Button x=" + r.getX() + " y=" + r.getY() + " w=" + r.getWidth() + " h=" + r.getHeight());
        }
        Files.writeString(Paths.get("target", "ids", "mgroups-13a-one-machine-settled.xml"), driver.getPageSource());
        Files.write(Paths.get("target", "ids", "mgroups-13a-one-machine-settled.png"),
                driver.getScreenshotAs(org.openqa.selenium.OutputType.BYTES));
        // A sideways drag is not a tap for any control, but it is a touch that reaches the app.
        org.openqa.selenium.Rectangle label = waitFor(AppiumBy.accessibilityId("Add Machines"), 5).getRect();
        int y = label.getY() + label.getHeight() / 2;
        driver.executeScript("mobile: dragGesture", Map.of("startX", label.getX() + 10, "startY", y, "endX", label.getX() + 130, "endY", y, "speed", 800));
        new WebDriverWait(driver, Duration.ofSeconds(2)).until(d -> true);
        for (WebElement n : driver.findElements(Locators.idMatching("addMcGroup_(addMachineBtn|removeMachineBtn_.*)"))) {
            org.openqa.selenium.Rectangle r = n.getRect();
            System.out.println("[MG] after drag: bounds " + n.getAttribute("resource-id") + " y=" + r.getY());
        }
        System.out.println("[MG] after drag: count label " + driver.findElements(AppiumBy.accessibilityId("1")).size()
                + " checklist '. dup prod.' " + driver.findElements(AppiumBy.accessibilityId(". dup prod.")).size()
                + " keyboard " + new KeyboardUtils(driver).isKeyboardVisible());
        org.openqa.selenium.Point painted = act.findPaintedActionBar();
        org.openqa.selenium.Rectangle submit = waitFor(SUBMIT, 5).getRect();
        int offset = painted.getY() - (submit.getY() + submit.getHeight() / 2);
        org.openqa.selenium.Rectangle plus = waitFor(ADD_MACHINE, 5).getRect();
        System.out.println("[MG] Submit painted y=" + painted.getY() + " reported centre " + (submit.getY() + submit.getHeight() / 2)
                + " -> body offset " + (-offset) + "; tapping '+' at y=" + (plus.getY() + plus.getHeight() / 2 - offset));
        act.tapAtRealistic(plus.getX() + plus.getWidth() / 2, plus.getY() + plus.getHeight() / 2 - offset);
        try {
            waitFor(TILES, 10);
        } catch (IllegalStateException noTiles) {
            printLabelled("after the second '+' (no tiles found)");
            Files.writeString(Paths.get("target", "ids", "mgroups-13-second-plus.xml"), driver.getPageSource());
            return;
        }
        for (WebElement tile : driver.findElements(TILES)) {
            String id = tile.getAttribute("resource-id").replaceAll(".*_", "");
            List<WebElement> box = driver.findElements(Locators.id("mcGroupBottomList_machineCheckbox_" + id));
            System.out.println("[MG]    tile '" + tile.getAttribute("content-desc") + "' checked=" + (box.isEmpty() ? "?" : box.get(0).getAttribute("checked")));
        }
        Set<String> ids = new LinkedHashSet<>();
        for (int i = 0; i < 40; i++) {
            int before = ids.size();
            for (WebElement t : driver.findElements(TILES)) {
                try { ids.add(t.getAttribute("resource-id")); } catch (Exception stale) { /* next */ }
            }
            if (i > 0 && ids.size() == before) break;
            List<WebElement> tiles = driver.findElements(TILES);
            org.openqa.selenium.Rectangle top = tiles.get(0).getRect(), bottom = tiles.get(tiles.size() - 1).getRect();
            driver.executeScript("mobile: dragGesture", Map.of("startX", 360, "startY", bottom.getY(), "endX", 360, "endY", top.getY() + 10, "speed", 1500));
        }
        System.out.println("[MG] distinct machine tiles in the sheet: " + ids.size());
        tap(Locators.id("mcGroupBottomList_selectAllBtn"), "Select All");
        tap(SHEET_SUBMIT, "sheet Submit");
        waitGoneId("mcGroupBottomList_submitBtn", 8);
        printLabelled("checklist after Select All");
        closeAnyway();
    }

    private void alertIds() throws Exception {
        System.out.println("[MG] ===== EXIT ALERT IDS =====");
        openAdd();
        type(NAME, "MchGrp_ProbeAlert");
        tap(CLOSE, "Close X");
        waitDesc("Confirmation Alert", 5);
        printLabelled("Confirmation Alert");
        Files.writeString(Paths.get("target", "ids", "mgroups-14-exit-alert.xml"), driver.getPageSource());
        List<WebElement> alertClose = driver.findElements(Locators.idMatching("(?i).*(exit|back).*close.*"));
        System.out.println("[MG] alert close candidates: " + alertClose.size());
        if (!alertClose.isEmpty()) {
            act.tapElementRealistic(alertClose.get(0));
            System.out.println("[MG] after alert close: alert " + present(Locators.descriptionStartingWith("Confirmation Alert"))
                    + " popup " + present(Locators.descriptionStartingWith("Add New Machine Group"))
                    + " name='" + waitFor(NAME, 5).getText() + "'");
            tap(CLOSE, "Close X again");
            waitDesc("Confirmation Alert", 5);
        }
        tap(AppiumBy.accessibilityId("Yes, Exit"), "Yes, Exit");
        waitFor(ADD_BTN, 10);
    }

    private void sheetControls() {
        System.out.println("[MG] ===== SHEET CONTROLS =====");
        openAdd();
        tap(ADD_MACHINE, "Add Machines +");
        List<WebElement> tiles = waitForAll(TILES, 10);
        System.out.println("[MG] sheet Submit enabled before any tick: " + waitFor(SHEET_SUBMIT, 5).isEnabled());
        String firstId = tiles.get(0).getAttribute("resource-id").replaceAll(".*_", "");
        String firstName = tiles.get(0).getAttribute("content-desc");
        By box = Locators.id("mcGroupBottomList_machineCheckbox_" + firstId);
        act.tapElementRealistic(tiles.get(0));
        new WebDriverWait(driver, Duration.ofSeconds(3)).until(d -> true);
        System.out.println("[MG] after tick: checked=" + waitFor(box, 5).getAttribute("checked") + " submit enabled=" + waitFor(SHEET_SUBMIT, 5).isEnabled());
        act.tapElementRealistic(waitFor(Locators.id("mcGroupBottomList_machineTile_" + firstId), 5));
        new WebDriverWait(driver, Duration.ofSeconds(3)).until(d -> true);
        System.out.println("[MG] after untick: checked=" + waitFor(box, 5).getAttribute("checked") + " submit enabled=" + waitFor(SHEET_SUBMIT, 5).isEnabled());
        printLabelled("sheet after tick and untick");
        String word = firstName.trim().replaceAll("^[^A-Za-z]+", "");
        for (String term : new String[]{word, word.toUpperCase(), "zzNoSuchMachine"}) {
            WebElement search = waitFor(Locators.id("mcGroupBottomList_searchField"), 5);
            new KeyboardUtils(driver).clearAndType(search, term);
            new WebDriverWait(driver, Duration.ofSeconds(3)).until(d -> true);
            List<String> names = new ArrayList<>();
            for (WebElement t : driver.findElements(TILES)) names.add(t.getAttribute("content-desc"));
            System.out.println("[MG] sheet search '" + term + "' -> " + names.size() + " tiles " + names);
        }
        printLabelled("sheet after a search with no match");
        new KeyboardUtils(driver).dismissKeyboardWithoutBack();
        new KeyboardUtils(driver).clearAndType(waitFor(Locators.id("mcGroupBottomList_searchField"), 5), word);
        new KeyboardUtils(driver).dismissKeyboardWithoutBack();
        act.tapElementRealistic(waitForAll(TILES, 5).get(0));
        new KeyboardUtils(driver).clearAndType(waitFor(Locators.id("mcGroupBottomList_searchField"), 5), "");
        new KeyboardUtils(driver).dismissKeyboardWithoutBack();
        new WebDriverWait(driver, Duration.ofSeconds(3)).until(d -> true);
        int ticked = 0;
        for (WebElement b : driver.findElements(Locators.idMatching("mcGroupBottomList_machineCheckbox_[0-9]+"))) {
            if ("true".equals(b.getAttribute("checked"))) ticked++;
        }
        System.out.println("[MG] after clearing the search: tiles " + driver.findElements(TILES).size() + " ticked " + ticked);
        WebElement title = waitFor(Locators.descriptionStartingWith("Select Machines"), 5);
        act.tapAtRealistic(360, Math.max(200, title.getRect().getY() - 80));
        new WebDriverWait(driver, Duration.ofSeconds(3)).until(d -> true);
        System.out.println("[MG] after scrim: sheet open " + present(TILES) + " checklist rows "
                + driver.findElements(Locators.idMatching("addMcGroup_removeMachineBtn_.*")).size());
        printLabelled("Add popup after dismissing a sheet with one tick");
        closeAnyway();
    }

    private void editRules() {
        System.out.println("[MG] ===== EDIT RULES =====");
        new SearchUtils(driver).searchRecord("MchGrp_Probe");
        WebElement row = waitFor(ROWS, 10);
        System.out.println("[MG] editing " + row.getAttribute("content-desc").replace("\n", " / "));
        driver.executeScript("mobile: swipeGesture", Map.of("elementId", ((org.openqa.selenium.remote.RemoteWebElement) row).getId(),
                "direction", "left", "percent", 0.75));
        tap(Locators.idMatching("mcGroup_editBtn_[0-9]+"), "Edit");
        waitDesc("Edit Machine Group", 10);
        waitFor(Locators.idMatching("addMcGroup_removeMachineBtn_.*"), 10);
        String name = waitFor(NAME, 5).getText();
        type(NAME, name + "x");
        tap(CLOSE, "Close X after a rename");
        System.out.println("[MG] EDIT rename -> Confirmation Alert: " + waitDescStartsWith("Confirmation Alert", 4));
        List<WebElement> alertClose = driver.findElements(Locators.idMatching("(?i).*(exit|back).*close.*"));
        if (alertClose.isEmpty()) {
            System.out.println("[MG] the alert has no close id — leaving through Yes, Exit");
            tap(AppiumBy.accessibilityId("Yes, Exit"), "Yes, Exit");
        } else {
            act.tapElementRealistic(alertClose.get(0));
            new WebDriverWait(driver, Duration.ofSeconds(2)).until(d -> true);
            type(NAME, name);
            tap(CLOSE, "Close X after renaming back");
            boolean alert = waitDescStartsWith("Confirmation Alert", 4);
            System.out.println("[MG] EDIT renamed back -> Confirmation Alert: " + alert);
            if (alert) tap(AppiumBy.accessibilityId("Yes, Exit"), "Yes, Exit");
        }
        waitFor(Locators.idMatching("mcGroup_row_[0-9]+"), 10);
        WebElement again = waitFor(ROWS, 10);
        driver.executeScript("mobile: swipeGesture", Map.of("elementId", ((org.openqa.selenium.remote.RemoteWebElement) again).getId(),
                "direction", "left", "percent", 0.75));
        tap(Locators.idMatching("mcGroup_editBtn_[0-9]+"), "Edit");
        waitDesc("Edit Machine Group", 10);
        waitFor(Locators.idMatching("addMcGroup_removeMachineBtn_.*"), 10);
        for (int i = 0; i < 6; i++) {
            List<WebElement> rm = driver.findElements(Locators.idMatching("addMcGroup_removeMachineBtn_.*"));
            if (rm.isEmpty()) break;
            int before = rm.size();
            tapBody(rm.get(0));
            new WebDriverWait(driver, Duration.ofSeconds(3)).until(d -> true);
            System.out.println("[MG] remove tap " + (i + 1) + ": rows " + before + " -> "
                    + driver.findElements(Locators.idMatching("addMcGroup_removeMachineBtn_.*")).size());
        }
        tap(SUBMIT, "Save with no machines");
        watch("after Save with no machines", 6);
        System.out.println("[MG] Edit still open: " + present(Locators.descriptionStartingWith("Edit Machine Group")));
        closeAnyway();
        new SearchUtils(driver).ensureSearchClosed();
    }

    private void searchTree() throws Exception {
        System.out.println("[MG] ===== SHEET TREE WHILE SEARCHING =====");
        openAdd();
        tap(ADD_MACHINE, "Add Machines +");
        List<WebElement> tiles = waitForAll(TILES, 10);
        String name = tiles.get(1).getAttribute("content-desc");
        printCheckBoxes("before the search");
        new KeyboardUtils(driver).clearAndType(waitFor(Locators.id("mcGroupBottomList_searchField"), 5), name);
        new KeyboardUtils(driver).dismissKeyboardWithoutBack();
        waitFor(TILES, 5);
        printCheckBoxes("searching '" + name + "'");
        Files.writeString(Paths.get("target", "ids", "mgroups-15-sheet-searching.xml"), driver.getPageSource());
        act.tapElementRealistic(waitFor(TILES, 5));
        new WebDriverWait(driver, Duration.ofSeconds(3)).until(d -> true);
        printCheckBoxes("searching, after tapping the tile");
        act.tapElementRealistic(waitFor(Locators.id("mcGroupBottomList_clearSearchBtn"), 5));
        new KeyboardUtils(driver).dismissKeyboardWithoutBack();
        waitFor(TILES, 5);
        printCheckBoxes("after clearing the search");
        WebElement title = waitFor(Locators.descriptionStartingWith("Select Machines"), 5);
        act.tapAtRealistic(360, Math.max(200, title.getRect().getY() - 80));
        closeAnyway();
    }

    private void printCheckBoxes(String when) {
        List<String> out = new ArrayList<>();
        for (WebElement box : driver.findElements(By.className("android.widget.CheckBox"))) {
            out.add("'" + box.getAttribute("resource-id") + "' checked=" + box.getAttribute("checked"));
        }
        System.out.println("[MG] check boxes " + when + ": " + out.size() + " " + out.subList(0, Math.min(4, out.size())));
    }

    /** Taps a popup BODY node where it is painted: the tree keeps the layout from before the last resize. */
    private void tapBody(WebElement node) {
        org.openqa.selenium.Point painted = act.findPaintedActionBar();
        org.openqa.selenium.Rectangle submit = waitFor(SUBMIT, 5).getRect();
        int offset = painted == null ? 0 : painted.getY() - (submit.getY() + submit.getHeight() / 2);
        org.openqa.selenium.Rectangle r = node.getRect();
        System.out.println("[MG]    body tap: reported centre " + (r.getY() + r.getHeight() / 2) + " offset " + offset);
        act.tapAtRealistic(r.getX() + r.getWidth() / 2, r.getY() + r.getHeight() / 2 - offset);
    }

    private List<WebElement> waitForAll(By by, int secs) {
        waitFor(by, secs);
        return driver.findElements(by);
    }

    // ═══════════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════════

    private void openAdd() {
        tap(ADD_BTN, "Add");
        waitDesc("Add New Machine Group", 10);
    }

    private List<String> pickMachines(int count) {
        tap(ADD_MACHINE, "Add Machines +");
        waitFor(TILES, 10);
        List<String> picked = new ArrayList<>();
        List<WebElement> tiles = driver.findElements(TILES);
        for (int i = 0; i < count && i < tiles.size(); i++) {
            picked.add(tiles.get(i).getAttribute("content-desc"));
            act.tapElementRealistic(tiles.get(i));
        }
        System.out.println("[MG] sheet Submit enabled after picking: " + waitFor(SHEET_SUBMIT, 5).isEnabled());
        tap(SHEET_SUBMIT, "sheet Submit");
        waitGoneId("mcGroupBottomList_submitBtn", 8);
        return picked;
    }

    /** The popup re-centres after the sheet closes; a tap before it stops lands on a remove X. */
    private void waitForPlusToSettle() {
        String[] last = {null};
        long t0 = System.currentTimeMillis();
        new WebDriverWait(driver, Duration.ofSeconds(8)).pollingEvery(Duration.ofMillis(300)).until(d -> {
            String now = waitFor(ADD_MACHINE, 4).getRect().toString();
            boolean stable = now.equals(last[0]);
            last[0] = now;
            return stable;
        });
        System.out.println("[MG] '+' settled at " + last[0] + " after " + (System.currentTimeMillis() - t0) + " ms");
    }

    private void removeAllChecklist() {
        for (int i = 0; i < 10; i++) {
            List<WebElement> rm = driver.findElements(Locators.idMatching("addMcGroup_removeMachineBtn_.*"));
            if (rm.isEmpty()) rm = driver.findElements(Locators.idMatching("addMcGroup_removeMachineBtn_.*"));
            if (rm.isEmpty()) return;
            act.tapElementRealistic(rm.get(0));
            new WebDriverWait(driver, Duration.ofSeconds(2)).until(d -> true);
        }
    }

    private void closeAndReport(String label) {
        tap(CLOSE, "Close X (" + label + ")");
        boolean alert = waitDescStartsWith("Confirmation Alert", 3);
        System.out.println("[MG] EXIT CASE '" + label + "' -> Confirmation Alert: " + alert);
        if (alert) tap(AppiumBy.accessibilityId("Yes, Exit"), "Yes, Exit");
        waitFor(ADD_BTN, 10);
    }

    private void closeAnyway() {
        if (!present(Locators.descriptionStartingWith("Add New Machine Group")) && !present(Locators.descriptionStartingWith("Edit Machine Group"))) return;
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(d -> d.findElements(AppiumBy.accessibilityId("Alert")).isEmpty());
        tap(CLOSE, "Close X");
        if (waitDescStartsWith("Confirmation Alert", 3)) tap(AppiumBy.accessibilityId("Yes, Exit"), "Yes, Exit");
        waitFor(ADD_BTN, 10);
    }

    private void type(By field, String value) {
        WebElement f = waitFor(field, 8);
        new KeyboardUtils(driver).clearAndType(f, value);
        new KeyboardUtils(driver).dismissKeyboardWithoutBack();
    }

    private void tap(By by, String what) {
        act.tapElementRealistic(waitFor(by, 8));
        System.out.println("[MG] tapped " + what);
    }

    private WebElement waitFor(By by, int secs) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(secs)).pollingEvery(Duration.ofMillis(300))
                    .until(d -> d.findElements(by).isEmpty() ? null : d.findElements(by).get(0));
        } catch (Exception e) {
            throw new IllegalStateException("Not on screen: " + by);
        }
    }

    private boolean present(By by) {
        return !driver.findElements(by).isEmpty();
    }

    private void waitDesc(String desc, int secs) {
        waitFor(Locators.descriptionStartingWith(desc), secs);
    }

    private boolean waitDescStartsWith(String desc, int secs) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(secs)).until(d -> !d.findElements(Locators.descriptionStartingWith(desc)).isEmpty());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void waitGone(String desc, int secs) {
        new WebDriverWait(driver, Duration.ofSeconds(secs)).until(d -> d.findElements(Locators.descriptionStartingWith(desc)).isEmpty());
    }

    private void waitGoneId(String id, int secs) {
        new WebDriverWait(driver, Duration.ofSeconds(secs)).until(d -> d.findElements(Locators.id(id)).isEmpty());
    }

    private int headerCount() {
        List<WebElement> h = driver.findElements(Locators.descriptionContaining("All Machine Groups In The Unit"));
        if (h.isEmpty()) return -1;
        String[] lines = h.get(0).getAttribute("content-desc").split("\n");
        try { return Integer.parseInt(lines[1].trim()); } catch (Exception e) { return -1; }
    }

    private List<String> rowDescs() {
        List<String> out = new ArrayList<>();
        for (WebElement r : driver.findElements(ROWS)) {
            try { out.add(r.getAttribute("content-desc").replace("\n", " / ")); } catch (Exception stale) { out.add("<stale>"); }
        }
        return out;
    }

    private void watch(String tag, int secs) {
        System.out.println("[MG] --- " + tag + " ---");
        Set<String> seen = new LinkedHashSet<>();
        long end = System.currentTimeMillis() + secs * 1000L;
        while (System.currentTimeMillis() < end) {
            for (WebElement n : driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().descriptionMatches(\".+\")"))) {
                try {
                    String d = n.getAttribute("content-desc");
                    if (d.contains("notification") || d.matches("[0-9]{1,2}:[0-9]{2}.*") || d.startsWith("#MGA")) continue;
                    if (seen.add(d)) System.out.println("[MG]    \"" + d.replace("\n", " / ") + "\"");
                } catch (Exception stale) { /* next */ }
            }
        }
    }

    private void printLabelled(String tag) {
        System.out.println("[MG] --- nodes on " + tag + " ---");
        for (String node : driver.getPageSource().split("<")) {
            if (!node.contains("package=\"" + testBase.BaseClass.APP_PACKAGE + "\"")) continue;
            String id = attr(node, "resource-id"), desc = attr(node, "content-desc"), text = attr(node, "text"), hint = attr(node, "hint");
            if (id.isEmpty() && desc.isEmpty() && text.isEmpty() && hint.isEmpty()) continue;
            System.out.println("[MG]    " + attr(node, "class").replaceAll(".*\\.", "") + " id=" + id + " desc=\"" + desc.replace("&#10;", " / ")
                    + "\" text=\"" + text + "\" hint=\"" + hint + "\" enabled=" + attr(node, "enabled"));
        }
    }

    private static String attr(String node, String name) {
        String open = " " + name + "=\"";
        int a = node.indexOf(open);
        if (a < 0) return "";
        int b = node.indexOf('"', a + open.length());
        return b < 0 ? "" : node.substring(a + open.length(), b);
    }

    private boolean wants(String section) {
        return "all".equals(SECTIONS) || List.of(SECTIONS.split(",")).contains(section);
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
        nav.clickOnFeature("Machine Groups");
        waitFor(ADD_BTN, 15);
    }
}
