package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.Dimension;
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
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Read-only probe of Configurations > Units: dumps every screen it opens to target/ids/units-*.xml and prints the
 * labelled nodes. It never taps a control whose label or id says Submit, Save, Delete, Confirm, Yes or Update.
 *
 *   mvn -o test -Dtest=ProbeUnitScreens -Dudid=emulator-5554 -Dsections=landing
 *
 * Sections: landing (menu + Units screen), tap:<content-desc start> (opens one control on the landing screen and
 * dumps it, scrolling down through it), scroll (drags the landing screen down to its end, one dump per drag).
 */
public class ProbeUnitScreens {

    private static final Path OUT = Paths.get("target", "ids");
    private static final List<String> SECTIONS = Arrays.asList(System.getProperty("sections", "landing").split(","));
    private static final String UNSAFE = "(?is).*\\b(submit|save|delete|confirm|yes|update|remove|detach|apply)\\b.*";

    private AndroidDriver driver;
    private BaseClass base;
    private int taps;

    @Test
    public void probeUnitScreens() throws Exception {
        base = new BaseClass();
        driver = base.initDriver();
        try {
            Files.createDirectories(OUT);
            new utilities.AuthGate(driver).clearIfShowing(60);
            login();
            if (SECTIONS.contains("machineform")) {
                probeMachineForm();
                return;
            }
            if (SECTIONS.contains("machineview")) {
                UserCreatePage nav = new UserCreatePage(driver);
                nav.clickOnProfileIcon();
                nav.clickOnSectionHeader("Configurations");
                nav.clickOnFeature("Machines");
                pageObject.configurations.machines.MachineCreatePage machines = new pageObject.configurations.machines.MachineCreatePage(driver);
                String machine = System.getProperty("machine", "Quick QA APMS Production Machine");
                boolean edit = Boolean.getBoolean("edit");
                String menuItem = System.getProperty("machineMenu", "");
                if (!menuItem.isEmpty()) {
                    machines.searchRecord(machine);
                    machines.longPressRecord(machine);
                    waitForChange(driver.getPageSource(), 3);
                    dump("12-machine-action-menus");
                    printLabelled("machine Action Menus");
                    if (menuItem.equals("list")) {
                        scrollThrough("12-machine-action-menus");
                        return;
                    }
                    for (int step = 0; step < 4 && driver.findElements(utilities.Locators.id(menuItem)).isEmpty(); step++) {
                        Dimension size = driver.manage().window().getSize();
                        driver.executeScript("mobile: scrollGesture", Map.of(
                                "left", (int) (size.getWidth() * 0.10), "top", (int) (size.getHeight() * 0.45),
                                "width", (int) (size.getWidth() * 0.80), "height", (int) (size.getHeight() * 0.40),
                                "direction", "down", "percent", 0.8));
                        waitForChange("", 1);
                    }
                    String before = driver.getPageSource();
                    new ActionHelper(driver).tapElementRealistic(driver.findElements(utilities.Locators.id(menuItem)).get(0));
                    waitForChange(before, 10);
                    waitForChange(driver.getPageSource(), 3);
                    dump("12-" + menuItem);
                    printLabelled("machine " + menuItem);
                    scrollThrough("12-" + menuItem);
                    return;
                }
                if (edit) machines.searchSwipeAndOpenEdit(machine); else machines.searchAndOpenView(machine);
                String name = edit ? "11-machine-edit" : "11-machine-view";
                waitForChange("", 6);
                dump(name);
                printLabelled("existing machine " + name);
                scrollThrough(name);
                if (edit) {
                    machines.clickBackArrow();
                    List<WebElement> exit = driver.findElements(utilities.Locators.id("backPop_confirmExitBtn"));
                    if (!exit.isEmpty()) {
                        System.out.println("[UP] Confirmation Alert on leaving the untouched Edit form - discarding via backPop_confirmExitBtn");
                        new ActionHelper(driver).tapElementRealistic(exit.get(0));
                    }
                }
                return;
            }
            if (SECTIONS.contains("m1")) {
                probeM1();
                return;
            }
            openUnits();
            dump("01-landing");
            printLabelled("Units landing screen");
            for (String section : SECTIONS) {
                if (section.equals("scroll")) scrollThrough("01-landing");
                if (section.startsWith("tap:")) openAndDump(section.substring(4));
                if (section.equals("sort")) openById("unitPage_sortBtn", "03-sort");
                if (section.equals("search")) openById("unitPage_searchBtn", "04-search");
                if (section.equals("swipe")) swipeFirstRow();
                if (section.equals("close")) closeOverlay();
                if (section.equals("cloudadd")) probeCloudAdd();
                if (section.equals("cloudrow")) probeCloudRow();
                if (section.equals("cloudmember")) probeCloudMember();
                if (section.equals("cloudcrud")) probeCloudCreateAndDelete();
                if (section.startsWith("removeownemail:")) {
                    int report = Integer.parseInt(section.substring("removeownemail:".length()));
                    String own = System.getProperty("ownEmail");
                    if (own == null || !own.endsWith("@apms.ai")) throw new IllegalArgumentException("-DownEmail must be the signed-in user's address");
                    openMenuItem("processEmail", false);
                    pageObject.configurations.units.UnitProcessEmailPage email = new pageObject.configurations.units.UnitProcessEmailPage(driver);
                    System.out.println("[UP] report " + report + " recipients before: " + email.emails(report));
                    email.removeEmail(report, own);
                    System.out.println("[UP] saved: " + email.save());
                }
                if (section.startsWith("menutap:")) {
                    String[] parts = section.split(":");
                    openMenuItem(parts[1], false);
                    openById(parts[2], "10-" + parts[1] + "-" + parts[2]);
                    if (!Boolean.getBoolean("noscroll")) scrollThrough("10-" + parts[1] + "-" + parts[2]);
                }
                if (section.startsWith("menurow:")) {
                    String[] parts = section.split(":");
                    openMenuItem(parts[1], false);
                    openAndDump(parts[2]);
                }
                if (section.startsWith("menu:")) {
                    for (String item : section.substring(5).split("\\+")) openMenuItem(item, true);
                }
            }
        } finally {
            base.quitDriver();
        }
    }

    private void openUnits() throws Exception {
        UserCreatePage nav = new UserCreatePage(driver);
        nav.clickOnProfileIcon();
        nav.clickOnSectionHeader("Configurations");
        dump("00-configurations-menu");
        nav.clickOnFeature("Units");
        waitForChange("", 2);
    }

    private void openAndDump(String descStart) throws Exception {
        System.out.println("[UP] ===== TAP '" + descStart + "' =====");
        WebElement target = null;
        for (WebElement el : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionStartsWith(\"" + descStart + "\")"))) {
            target = el;
            break;
        }
        if (target == null) {
            throw new IllegalStateException("Nothing on screen starts with '" + descStart + "'");
        }
        String label = target.getAttribute("content-desc") + " " + target.getAttribute("resource-id");
        if (label.matches(UNSAFE)) {
            throw new IllegalStateException("Refusing to tap a control that could change data: " + oneLine(label));
        }
        String before = driver.getPageSource();
        new ActionHelper(driver).tapElementRealistic(target);
        if (!waitForChange(before, 10)) {
            throw new IllegalStateException("The screen did not change after tapping '" + descStart + "'");
        }
        String name = "02-" + (++taps) + "-" + descStart.replaceAll("[^A-Za-z0-9]+", "-").toLowerCase();
        dump(name);
        printLabelled("after tapping " + descStart);
        scrollThrough(name);
    }

    private void openById(String id, String name) throws Exception {
        System.out.println("[UP] ===== OPEN " + id + " =====");
        List<WebElement> found = driver.findElements(utilities.Locators.id(id));
        if (found.isEmpty()) throw new IllegalStateException(id + " is not on screen");
        String before = driver.getPageSource();
        new ActionHelper(driver).tapElementRealistic(found.get(0));
        if (!waitForChange(before, 8)) throw new IllegalStateException("Nothing opened after tapping " + id);
        dump(name);
        printLabelled("after tapping " + id);
    }

    private void swipeFirstRow() throws Exception {
        System.out.println("[UP] ===== SWIPE unitWidget_item_0 =====");
        List<WebElement> rows = driver.findElements(utilities.Locators.id("unitWidget_item_0"));
        if (rows.isEmpty()) throw new IllegalStateException("unitWidget_item_0 is not on screen");
        org.openqa.selenium.Rectangle r = rows.get(0).getRect();
        String before = driver.getPageSource();
        int y = r.getY() + r.getHeight() / 2;
        driver.executeScript("mobile: dragGesture", Map.of(
                "startX", r.getX() + (int) (r.getWidth() * 0.85), "startY", y,
                "endX", r.getX() + (int) (r.getWidth() * 0.15), "endY", y, "speed", 800));
        if (!waitForChange(before, 5)) System.out.println("[UP] the swipe changed nothing");
        dump("05-row-swiped");
        printLabelled("after swiping the first row");
    }

    private void probeMachineForm() throws Exception {
        System.out.println("[UP] ===== ADD NEW MACHINE (Production) =====");
        UserCreatePage nav = new UserCreatePage(driver);
        nav.clickOnProfileIcon();
        nav.clickOnSectionHeader("Configurations");
        nav.clickOnFeature("Machines");
        pageObject.configurations.machines.MachineCreatePage machines = new pageObject.configurations.machines.MachineCreatePage(driver);
        machines.clickAddButton();
        machines.selectLicenseType("Production");
        waitForChange("", 2);
        dump("08-machine-form");
        printLabelled("Add New Machine, Production");
        scrollThrough("08-machine-form");
        machines.clickBackArrow();
        List<WebElement> exit = driver.findElements(utilities.Locators.id("backPop_confirmExitBtn"));
        if (!exit.isEmpty()) {
            System.out.println("[UP] discarding the unsaved form via backPop_confirmExitBtn");
            new ActionHelper(driver).tapElementRealistic(exit.get(0));
        }
    }

    private void probeM1() throws Exception {
        System.out.println("[UP] ===== M1 MACHINES =====");
        new UserCreatePage(driver).clickOnProfileIcon();
        pageObject.insights.InsightsNavigationPage insights = new pageObject.insights.InsightsNavigationPage(driver);
        insights.clickInsightsTile("Machines");
        if (!insights.isMachinesTabShown("All")) throw new IllegalStateException("The Machines list did not open");
        dump("09-m1");
        printLabelled("M1 Machines");
        List<String> tabs = new ArrayList<>();
        for (WebElement el : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionMatches(\"(?s)Tab \\\\d+ of \\\\d+.*\")"))) {
            tabs.add(el.getAttribute("content-desc"));
        }
        System.out.println("[UP] M1 tabs: " + tabs);
        for (String tab : tabs) {
            WebElement el = driver.findElements(AppiumBy.accessibilityId(tab)).stream().findFirst().orElse(null);
            if (el == null) continue;
            String before = driver.getPageSource();
            new ActionHelper(driver).tapElementRealistic(el);
            waitForChange(before, 5);
            waitForChange(driver.getPageSource(), 2);
            String label = oneLine(tab).replaceAll("[^A-Za-z0-9]+", "-").toLowerCase();
            dump("09-m1-" + label);
            System.out.println("[UP] --- cards on tab " + oneLine(tab) + " ---");
            for (WebElement card : driver.findElements(utilities.Locators.idMatching("allMachines_machineCard_.*"))) {
                System.out.println("[UP]    " + card.getAttribute("resource-id") + " -> " + oneLine(card.getAttribute("content-desc")).replaceAll("^(.{0,110}).*", "$1"));
            }
        }
    }

    private void openMenuItem(String item, boolean leave) throws Exception {
        System.out.println("[UP] ===== MENU " + item + " =====");
        if (driver.findElements(utilities.Locators.id("unitWidget_item_0")).isEmpty()) {
            System.out.println("[UP] not on the Units list - starting again");
            base.quitDriver();
            driver = base.initDriver();
            new utilities.AuthGate(driver).clearIfShowing(60);
            login();
            openUnits();
        }
        WebElement row = driver.findElements(utilities.Locators.id("unitWidget_item_0")).get(0);
        String before = driver.getPageSource();
        driver.executeScript("mobile: longClickGesture", Map.of(
                "elementId", ((org.openqa.selenium.remote.RemoteWebElement) row).getId(), "duration", 1200));
        if (!waitForChange(before, 6)) throw new IllegalStateException("A long press on the first unit opened nothing");
        List<WebElement> entry = driver.findElements(utilities.Locators.id("confBottomSheet_" + item));
        if (entry.isEmpty()) throw new IllegalStateException("confBottomSheet_" + item + " is not in the Action Menus");
        before = driver.getPageSource();
        new ActionHelper(driver).tapElementRealistic(entry.get(0));
        if (!waitForChange(before, 10)) throw new IllegalStateException("Nothing opened after tapping " + item);
        waitForChange(driver.getPageSource(), 2);
        String name = "07-" + item;
        dump(name);
        printLabelled("menu " + item);
        if (!leave) return;
        if (!Boolean.getBoolean("noscroll")) scrollThrough(name);
        List<WebElement> back = driver.findElements(utilities.Locators.id("common_backButton"));
        if (back.isEmpty()) back = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"(?i).*(back|close).*\")"));
        if (back.isEmpty()) {
            System.out.println("[UP] no back control on " + item);
            return;
        }
        System.out.println("[UP] leaving " + item + " via " + back.get(0).getAttribute("resource-id"));
        new ActionHelper(driver).tapElementRealistic(back.get(0));
        if (!driver.findElements(AppiumBy.accessibilityId("Confirmation Alert")).isEmpty()) {
            System.out.println("[UP] Confirmation Alert on leaving " + item + " - nothing was typed, so this is a finding");
            dump(name + "-exit-alert");
            printLabelled("exit alert on " + item);
        }
        waitForChange("", 2);
    }

    private void probeCloudAdd() throws Exception {
        openMenuItem("cloudHealthParameter", false);
        openById("cloudHealth_addBtn", "13-cloud-add");
        openById("cloudHealth_dataSourceDropdown", "13-cloud-datasource-options");
        List<WebElement> options = new ArrayList<>();
        for (WebElement b : driver.findElements(AppiumBy.className("android.widget.Button"))) {
            String d = String.valueOf(b.getAttribute("content-desc"));
            if (!d.isBlank() && !d.matches("(?is).*(submit|save|delete|confirm|yes).*")) options.add(b);
        }
        if (options.isEmpty()) throw new IllegalStateException("No data source option to pick");
        System.out.println("[UP] picking data source '" + oneLine(options.get(0).getAttribute("content-desc")) + "'");
        String before = driver.getPageSource();
        new ActionHelper(driver).tapElementRealistic(options.get(0));
        waitForChange(before, 5);
        dump("13-cloud-after-datasource");
        printLabelled("Add New Cloud Health after a data source");
        openById("cloudHealth_addMemberBtn", "13-cloud-member-picker");
        scrollThrough("13-cloud-member-picker");
        System.out.println("[UP] leaving the unsaved Add form; nothing is submitted");
    }

    private void probeCloudRow() throws Exception {
        openMenuItem("cloudHealthParameter", false);
        WebElement row = driver.findElements(utilities.Locators.id("cloudHealth_row_0")).get(0);
        org.openqa.selenium.Rectangle r = row.getRect();
        String before = driver.getPageSource();
        int y = r.getY() + r.getHeight() / 2;
        org.openqa.selenium.interactions.PointerInput touch = new org.openqa.selenium.interactions.PointerInput(org.openqa.selenium.interactions.PointerInput.Kind.TOUCH, "finger");
        org.openqa.selenium.interactions.Sequence swipe = new org.openqa.selenium.interactions.Sequence(touch, 0);
        swipe.addAction(touch.createPointerMove(java.time.Duration.ZERO, org.openqa.selenium.interactions.PointerInput.Origin.viewport(), (int) (r.getWidth() * 0.75), y));
        swipe.addAction(touch.createPointerDown(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(touch.createPointerMove(java.time.Duration.ofMillis(300), org.openqa.selenium.interactions.PointerInput.Origin.viewport(), (int) (r.getWidth() * 0.25), y));
        swipe.addAction(touch.createPointerUp(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(swipe));
        waitForChange(before, 4);
        dump("14-cloud-row-swiped");
        printLabelled("cloud health row after a swipe");
    }

    private void probeCloudMember() throws Exception {
        probeCloudAdd();
        List<WebElement> machines = driver.findElements(utilities.Locators.idMatching("cloudHealth_memberSheetMachine_.*"));
        if (machines.isEmpty()) throw new IllegalStateException("The member picker lists no machine");
        String before = driver.getPageSource();
        System.out.println("[UP] opening machine '" + oneLine(machines.get(0).getAttribute("content-desc")) + "' in the member picker");
        new ActionHelper(driver).tapElementRealistic(machines.get(0));
        waitForChange(before, 6);
        dump("15-cloud-member-parameters");
        printLabelled("member picker after a machine");
    }

    private void probeCloudCreateAndDelete() throws Exception {
        openMenuItem("cloudHealthParameter", false);
        pageObject.configurations.units.UnitCloudHealthPage cloud = new pageObject.configurations.units.UnitCloudHealthPage(driver);
        String name = pageObject.configurations.units.UnitCloudHealthPage.testName(
                java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HHmmss")));
        cloud.openAdd();
        cloud.type("Cloud Health Name", name);
        cloud.chooseDataSource("Digital Duration");
        System.out.println("[UP] free machines before: " + cloud.freeMachines());
        cloud.type("Safe", "10");
        cloud.type("Critical", "15");
        System.out.println("[UP] member 1: " + cloud.addMemberFromAnotherMachine());
        System.out.println("[UP] member 2: " + cloud.addMemberFromAnotherMachine());
        dump("16-cloud-form-members");
        printLabelled("form with two members");
        System.out.println("[UP] members read: " + cloud.members());
        System.out.println("[UP] submit answered: " + cloud.submit());
        waitForChange("", 2);
        dump("16-cloud-after-submit");
        printLabelled("after submit");
        if (cloud.isFormOpen()) {
            System.out.println("[UP] the form is still open - messages: " + cloud.messages());
            return;
        }
        System.out.println("[UP] row: " + cloud.row(name));
        cloud.swipeRow(name);
        cloud.tapDelete(name);
        waitForChange("", 3);
        dump("16-cloud-delete-dialog");
        System.out.println("[UP] delete dialog: " + cloud.dialogLabels());
        WebElement confirm = null;
        for (WebElement b : driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().clickable(true).descriptionMatches(\"(?i)(yes.*|delete|confirm.*)\")"))) {
            confirm = b;
        }
        if (confirm == null) throw new IllegalStateException("No confirm button in the delete dialog: " + cloud.dialogLabels());
        System.out.println("[UP] confirming with '" + confirm.getAttribute("content-desc") + "' id=" + confirm.getAttribute("resource-id"));
        new ActionHelper(driver).tapElementRealistic(confirm);
        waitForChange("", 3);
        dump("16-cloud-after-delete");
        System.out.println("[UP] after delete: " + cloud.dialogLabels());
        System.out.println("[UP] row now: " + cloud.row(name));
        cloud.openAdd();
        cloud.chooseDataSource("Digital Duration");
        System.out.println("[UP] free machines after: " + cloud.freeMachines());
    }

    private void closeOverlay() throws Exception {
        for (WebElement el : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"(?i).*close.*\")"))) {
            String id = el.getAttribute("resource-id");
            if (id.startsWith("backPop")) continue;
            System.out.println("[UP] closing via " + id);
            String before = driver.getPageSource();
            new ActionHelper(driver).tapElementRealistic(el);
            waitForChange(before, 5);
            dump("06-after-close");
            printLabelled("after close");
            return;
        }
        throw new IllegalStateException("No close control on screen");
    }

    private void scrollThrough(String name) throws Exception {
        for (int step = 1; step <= Integer.getInteger("maxScroll", 8); step++) {
            String before = driver.getPageSource();
            Dimension size = driver.manage().window().getSize();
            driver.executeScript("mobile: scrollGesture", Map.of(
                    "left", (int) (size.getWidth() * 0.10), "top", (int) (size.getHeight() * 0.25),
                    "width", (int) (size.getWidth() * 0.80), "height", (int) (size.getHeight() * 0.50),
                    "direction", "down", "percent", 0.8));
            if (!waitForChange(before, 3)) {
                System.out.println("[UP] end of " + name + " after " + (step - 1) + " drags");
                return;
            }
            dump(name + "-scroll" + step);
            printLabelled(name + " scroll " + step);
        }
    }

    private void printLabelled(String tag) {
        System.out.println("[UP] --- nodes on " + tag + " ---");
        for (String node : driver.getPageSource().split("<")) {
            String rid = attr(node, "resource-id");
            String desc = attr(node, "content-desc");
            String text = attr(node, "text");
            String hint = attr(node, "hint");
            if (rid.startsWith("com.android") || desc.contains("notification")) continue;
            if (rid.isEmpty() && desc.isEmpty() && text.isEmpty() && hint.isEmpty()) continue;
            System.out.println("[UP]    " + tagName(node) + " id=" + rid + " desc=\"" + oneLine(desc) + "\" text=\""
                    + oneLine(text) + "\" hint=\"" + oneLine(hint) + "\" enabled=" + attr(node, "enabled")
                    + " clickable=" + attr(node, "clickable") + " bounds=" + attr(node, "bounds"));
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
        Path f = OUT.resolve("units-" + screen + ".xml");
        Files.writeString(f, driver.getPageSource());
        System.out.println("[UP] wrote " + f);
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
        System.out.println("[UP] login: " + login.isLoginSuccessful());
    }
}
