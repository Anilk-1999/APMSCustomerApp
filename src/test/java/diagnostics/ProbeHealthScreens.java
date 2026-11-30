package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.machines.MachineCreatePage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;
import utilities.Locators;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 *   mvn test -Dtest=ProbeHealthScreens -Dudid=emulator-5554 -DdevicePin=1234 [-Dmachine=...] [-Dsections=a,b]
 *
 * Read-only: opens a machine's Health Parameters and dumps the list, the Add New Health form for every
 * Data Source, the empty-submit errors, the exit alert, View and Edit. Never submits a valid form.
 */
public class ProbeHealthScreens {

    private static final Path OUT = Paths.get("target", "ids");
    private static final String MACHINE = System.getProperty("machine", "Quick QA APMS Machine");
    private static final String SECTIONS = System.getProperty("sections", "all");
    private static final List<String> SOURCES = List.of(
            "Analog", "Digital Duration", "Digital Counter", "Digital Status", "Digital Meter", "Manual");

    private AndroidDriver driver;
    private ActionHelper act;

    @Test
    public void probeHealthScreens() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        act = new ActionHelper(driver);
        try {
            Files.createDirectories(OUT);
            new utilities.AuthGate(driver).clearIfShowing(60);
            login();
            openHealthList();
            if (wants("list")) listScreen();
            if (wants("add")) addScreen();
            if (wants("view")) viewScreen();
            if (wants("edit")) editScreen();
        } finally {
            base.quitDriver();
        }
    }

    private boolean wants(String section) {
        return SECTIONS.equals("all") || List.of(SECTIONS.split(",")).contains(section);
    }

    // ═══════════════════════════════════════════════════════════
    //  NAVIGATION
    // ═══════════════════════════════════════════════════════════

    private void openHealthList() throws Exception {
        UserCreatePage nav = new UserCreatePage(driver);
        nav.clickOnProfileIcon();
        nav.clickOnSectionHeader("Configurations");
        nav.clickOnFeature("Machines");
        MachineCreatePage machines = new MachineCreatePage(driver);
        machines.ensureModuleListReady();
        System.out.println("[HP] machine list header: " + headerText());
        machines.searchRecord(MACHINE);
        waitFor(d -> !rows().isEmpty(), 10);
        printRows("machine search '" + MACHINE + "'");
        machines.longPressRecord(MACHINE);
        System.out.println("[HP] Action Menus shown: " + machines.isActionMenusBottomSheetDisplayed());
        printLabelled("Action Menus");
        dump("00-action-menus");
        WebElement option = null;
        for (WebElement e : driver.findElements(Locators.idMatching("confBottomSheet_.*"))) {
            String desc = e.getAttribute("content-desc");
            System.out.println("[HP] option id=" + e.getAttribute("resource-id") + " desc=\"" + oneLine(desc) + "\"");
            if (desc != null && desc.trim().equals("Health Parameters")) option = e;
        }
        if (option == null) {
            List<WebElement> byDesc = driver.findElements(AppiumBy.accessibilityId("Health Parameters"));
            if (byDesc.isEmpty()) throw new IllegalStateException("No Health Parameters option in Action Menus");
            option = byDesc.get(0);
        }
        act.tapElementRealistic(option);
        if (!waitFor(d -> !d.findElements(Locators.descriptionContaining("All Health Parameter")).isEmpty(), 15)) {
            printLabelled("after tapping Health Parameters");
            throw new IllegalStateException("The Health Parameters list did not open");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  SCREENS
    // ═══════════════════════════════════════════════════════════

    private void listScreen() throws Exception {
        System.out.println("[HP] ===== LIST =====");
        dump("01-list");
        printLabelled("health list");
        printRows("health list");
    }

    private void addScreen() throws Exception {
        System.out.println("[HP] ===== ADD =====");
        tapAdd();
        if (!waitFor(d -> !d.findElements(AppiumBy.accessibilityId("Add New Health")).isEmpty(), 15)) {
            printLabelled("after Add");
            throw new IllegalStateException("Add New Health did not open");
        }
        waitForChange(driver.getPageSource(), 2);
        sweepForm("02-add-initial");

        if (wants("submit") || SECTIONS.equals("all")) {
            System.out.println("[HP] ===== EMPTY SUBMIT =====");
            tapFirst(Locators.idMatching("(?i).*submit.*"), "Submit");
            waitForChange(driver.getPageSource(), 4);
            printMessages("empty submit");
            sweepForm("03-add-empty-submit");
        }

        scrollToTop();
        WebElement dataSource = dataSourceField();
        act.tapElementRealistic(dataSource);
        waitForChange(driver.getPageSource(), 4);
        printLabelled("Data Source options");
        dump("04-data-source-options");
        tapOption(SOURCES.get(0));

        for (String source : SOURCES) {
            System.out.println("[HP] ===== DATA SOURCE " + source.toUpperCase() + " =====");
            scrollToTop();
            if (!source.equals(SOURCES.get(0))) {
                act.tapElementRealistic(dataSourceField());
                waitForChange(driver.getPageSource(), 4);
                tapOption(source);
            }
            waitForChange(driver.getPageSource(), 3);
            sweepForm("05-add-" + source.toLowerCase().replace(' ', '-'));
        }

        System.out.println("[HP] ===== EXIT =====");
        scrollToTop();
        tapFirst(Locators.id("common_backButton"), "the back arrow");
        waitForChange(driver.getPageSource(), 4);
        printLabelled("after the back arrow");
        dump("06-exit-alert");
        List<WebElement> yes = driver.findElements(Locators.id("backPop_confirmExitBtn"));
        if (yes.isEmpty()) yes = driver.findElements(AppiumBy.accessibilityId("Yes, Exit"));
        if (!yes.isEmpty()) act.tapElementRealistic(yes.get(0));
        waitFor(d -> !d.findElements(Locators.descriptionContaining("All Health Parameter")).isEmpty(), 10);
    }

    private void viewScreen() throws Exception {
        System.out.println("[HP] ===== VIEW =====");
        List<WebElement> rows = rows();
        if (rows.isEmpty()) { System.out.println("[HP] no health rows to view"); return; }
        act.tapElementRealistic(rows.get(0));
        if (!waitFor(d -> !d.findElements(AppiumBy.accessibilityId("View Health")).isEmpty(), 15)) {
            printLabelled("after tapping a row");
            throw new IllegalStateException("View Health did not open");
        }
        waitForChange(driver.getPageSource(), 2);
        sweepForm("07-view");
        scrollToTop();
        tapFirst(Locators.id("common_backButton"), "the back arrow");
        waitFor(d -> !d.findElements(Locators.descriptionContaining("All Health Parameter")).isEmpty(), 10);
    }

    private void editScreen() throws Exception {
        System.out.println("[HP] ===== EDIT =====");
        List<WebElement> rows = rows();
        if (rows.isEmpty()) { System.out.println("[HP] no health rows to edit"); return; }
        WebElement row = rows.get(0);
        driver.executeScript("mobile: swipeGesture", Map.of(
                "elementId", ((org.openqa.selenium.remote.RemoteWebElement) row).getId(),
                "direction", "left", "percent", 0.75));
        waitForChange(driver.getPageSource(), 4);
        printLabelled("after swipe");
        dump("08-swiped-row");
        List<WebElement> edit = driver.findElements(Locators.idMatching("(?i).*edit.*"));
        if (edit.isEmpty()) edit = driver.findElements(AppiumBy.accessibilityId("Edit"));
        if (edit.isEmpty()) throw new IllegalStateException("No Edit action after the swipe");
        act.tapElementRealistic(edit.get(0));
        if (!waitFor(d -> !d.findElements(AppiumBy.accessibilityId("Edit Health")).isEmpty(), 15)) {
            printLabelled("after Edit");
            throw new IllegalStateException("Edit Health did not open");
        }
        waitForChange(driver.getPageSource(), 2);
        sweepForm("09-edit");
        scrollToTop();
        tapFirst(Locators.id("common_backButton"), "the back arrow");
        waitForChange(driver.getPageSource(), 4);
        printLabelled("after leaving Edit");
        List<WebElement> yes = driver.findElements(Locators.id("backPop_confirmExitBtn"));
        if (!yes.isEmpty()) act.tapElementRealistic(yes.get(0));
    }

    // ═══════════════════════════════════════════════════════════
    //  FORM HELPERS
    // ═══════════════════════════════════════════════════════════

    private WebElement dataSourceField() {
        List<WebElement> found = driver.findElements(Locators.idMatching("(?i).*data.?source.*"));
        if (found.isEmpty()) found = driver.findElements(Locators.descriptionContaining("Data Source"));
        if (found.isEmpty()) {
            found = driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().textContains(\"Data Source\")"));
        }
        if (found.isEmpty()) throw new IllegalStateException("No Data Source field on screen");
        System.out.println("[HP] Data Source field: id=" + found.get(0).getAttribute("resource-id")
                + " class=" + found.get(0).getAttribute("className") + " desc=\"" + oneLine(found.get(0).getAttribute("content-desc")) + "\"");
        return found.get(0);
    }

    private void tapOption(String label) {
        List<WebElement> found = driver.findElements(AppiumBy.accessibilityId(label));
        if (found.isEmpty()) {
            found = driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().text(\"" + label + "\")"));
        }
        if (found.isEmpty()) throw new IllegalStateException("No option '" + label + "' on screen");
        WebElement pick = found.get(found.size() - 1);
        System.out.println("[HP] tapping option '" + label + "' id=" + pick.getAttribute("resource-id") + " bounds=" + pick.getAttribute("bounds"));
        act.tapElementRealistic(pick);
        waitForChange(driver.getPageSource(), 3);
    }

    private void tapAdd() {
        List<WebElement> add = driver.findElements(Locators.BOTTOM_BAR_ADD);
        if (add.isEmpty()) add = driver.findElements(Locators.idMatching("(?i).*_addBtn"));
        if (add.isEmpty()) add = driver.findElements(AppiumBy.accessibilityId("Add"));
        if (add.isEmpty()) throw new IllegalStateException("No Add button on the health list");
        System.out.println("[HP] Add button id=" + add.get(0).getAttribute("resource-id"));
        act.tapElementRealistic(add.get(0));
    }

    private void tapFirst(By locator, String what) {
        List<WebElement> found = driver.findElements(locator);
        if (found.isEmpty()) throw new IllegalStateException("No " + what + " on screen");
        System.out.println("[HP] tapping " + what + " id=" + found.get(0).getAttribute("resource-id"));
        act.tapElementRealistic(found.get(0));
    }

    private void sweepForm(String screen) throws Exception {
        Set<String> seen = new LinkedHashSet<>();
        System.out.println("[HP] --- form sweep " + screen + " ---");
        String last = "";
        for (int step = 0; step < 10; step++) {
            String source = driver.getPageSource();
            if (step == 0) Files.writeString(OUT.resolve("health-" + screen + ".xml"), source);
            for (String node : source.split("<")) {
                String line = describe(node);
                if (line != null && seen.add(line.replaceAll(" bounds=.*", ""))) System.out.println("[HP]    " + line);
            }
            if (source.equals(last)) break;
            last = source;
            dragUp();
        }
    }

    private void scrollToTop() {
        for (int step = 0; step < 10; step++) {
            String before = driver.getPageSource();
            Dimension size = driver.manage().window().getSize();
            int x = size.getWidth() / 2;
            driver.executeScript("mobile: dragGesture", Map.of(
                    "startX", x, "startY", (int) (size.getHeight() * 0.30),
                    "endX", x, "endY", (int) (size.getHeight() * 0.80), "speed", 2500));
            if (!waitForChange(before, 2)) return;
        }
    }

    private void dragUp() {
        Dimension size = driver.manage().window().getSize();
        int x = size.getWidth() / 2;
        String before = driver.getPageSource();
        driver.executeScript("mobile: dragGesture", Map.of(
                "startX", x, "startY", (int) (size.getHeight() * 0.75),
                "endX", x, "endY", (int) (size.getHeight() * 0.40), "speed", 1500));
        waitForChange(before, 2);
    }

    // ═══════════════════════════════════════════════════════════
    //  READERS
    // ═══════════════════════════════════════════════════════════

    private String headerText() {
        List<String> out = new ArrayList<>();
        for (WebElement e : driver.findElements(Locators.descriptionContaining("In The Unit"))) out.add(oneLine(e.getAttribute("content-desc")));
        for (WebElement e : driver.findElements(Locators.id("changeUnit_selectorBtn"))) out.add("unit=" + oneLine(e.getAttribute("content-desc")));
        return out.toString();
    }

    private List<WebElement> rows() {
        return driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().descriptionMatches(\"(?s)#[A-Z]+[0-9]+.*\")"));
    }

    private void printRows(String tag) {
        System.out.println("[HP] --- rows on " + tag + " ---");
        for (WebElement row : rows()) {
            System.out.println("[HP]    id=" + row.getAttribute("resource-id") + " class=" + row.getAttribute("className")
                    + " -> \"" + oneLine(row.getAttribute("content-desc")) + "\"");
        }
    }

    private void printLabelled(String tag) {
        System.out.println("[HP] --- nodes on " + tag + " ---");
        for (String node : driver.getPageSource().split("<")) {
            String line = describe(node);
            if (line != null) System.out.println("[HP]    " + line);
        }
    }

    private void printMessages(String tag) {
        System.out.println("[HP] --- messages after " + tag + " ---");
        for (String node : driver.getPageSource().split("<")) {
            String all = attr(node, "content-desc") + " | " + attr(node, "text") + " | " + attr(node, "hint");
            if (all.toLowerCase().matches("(?s).*(required|invalid|please|error|must|alert|limit|least).*")) {
                System.out.println("[HP]    " + tagName(node) + " id=" + attr(node, "resource-id") + " -> " + oneLine(all));
            }
        }
    }

    private static String describe(String node) {
        String rid = attr(node, "resource-id");
        String desc = attr(node, "content-desc");
        String text = attr(node, "text");
        String hint = attr(node, "hint");
        if (rid.startsWith("com.android") || desc.contains("notification")) return null;
        if (rid.isEmpty() && desc.isEmpty() && text.isEmpty() && hint.isEmpty()) return null;
        return tagName(node) + " id=" + rid + " desc=\"" + oneLine(desc) + "\" text=\"" + oneLine(text)
                + "\" hint=\"" + oneLine(hint) + "\" enabled=" + attr(node, "enabled") + " clickable=" + attr(node, "clickable")
                + " checked=" + attr(node, "checked") + " bounds=" + attr(node, "bounds");
    }

    // ═══════════════════════════════════════════════════════════
    //  WAITS / IO
    // ═══════════════════════════════════════════════════════════

    private boolean waitFor(java.util.function.Function<AndroidDriver, Boolean> condition, int secs) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(secs)).pollingEvery(Duration.ofMillis(300))
                    .until(d -> condition.apply((AndroidDriver) d));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean waitForChange(String before, int secs) {
        return waitFor(d -> !d.getPageSource().equals(before), secs);
    }

    private void dump(String screen) throws Exception {
        Files.writeString(OUT.resolve("health-" + screen + ".xml"), driver.getPageSource());
    }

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
        if (!login.isLoginScreenVisible()) return;
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[HP] login: " + login.isLoginSuccessful());
    }
}
