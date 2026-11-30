package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import pageObject.configurations.login.LoginPage;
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
 *   mvn test -Dtest=ProbeModuleScreens -Dmatch=team -Dprefix=teams -Dudid=emulator-5554 -DdevicePin=1234
 *
 * Opens the first Configurations entry whose label contains -Dmatch and dumps its screens to
 * target/ids/<prefix>-*.xml. Creates no records.
 */
public class ProbeModuleScreens {

    private static final Path OUT = Paths.get("target", "ids");
    private static final String MATCH = System.getProperty("match", "team").toLowerCase();
    private static final String PREFIX = System.getProperty("prefix", "teams");

    private final List<String> missed = new ArrayList<>();
    private AndroidDriver driver;
    private BaseClass base;
    private String featureLabel;

    @Test
    public void probeModuleScreens() throws Exception {
        base = new BaseClass();
        driver = base.initDriver();
        try {
            Files.createDirectories(OUT);
            new utilities.AuthGate(driver).clearIfShowing(60);
            login();
            findAndOpenTeams();

            dump("01-list");
            printLabelled("list");
            printRows();

            probeListPopup("Sort", "02-sort", Locators.BOTTOM_BAR_SORT);
            probeListPopup("Filter", "03-filter", Locators.BOTTOM_BAR_FILTER);
            probeAdd();
            probeView();
            probeEdit();
        } finally {
            base.quitDriver();
        }
        if (!missed.isEmpty()) {
            throw new AssertionError("Screens never reached: " + missed);
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  FINDING THE MODULE
    // ═══════════════════════════════════════════════════════════

    private void findAndOpenTeams() throws Exception {
        UserCreatePage nav = new UserCreatePage(driver);
        nav.clickOnProfileIcon();
        nav.clickOnSectionHeader("Configurations");
        Set<String> entries = new LinkedHashSet<>();
        for (int sweep = 0; sweep < 6 && featureLabel == null; sweep++) {
            for (String node : driver.getPageSource().split("<")) {
                String desc = attr(node, "content-desc");
                if (desc.isEmpty() || desc.contains("notification")) continue;
                entries.add(oneLine(desc));
                if (featureLabel == null && desc.toLowerCase().contains(MATCH) && !desc.contains("\n")
                        && !desc.contains("&#10;")) {
                    featureLabel = desc;
                }
            }
            if (featureLabel == null) dragUp();
        }
        dump("00-configurations-menu");
        System.out.println("[TP] Configurations entries seen: " + entries);
        if (featureLabel == null) {
            throw new IllegalStateException("No Configurations entry mentions '" + MATCH + "'. Entries: " + entries);
        }
        System.out.println("[TP] opening '" + featureLabel + "'");
        nav.clickOnFeature(featureLabel);
    }

    private void dragUp() {
        Dimension size = driver.manage().window().getSize();
        int x = size.getWidth() / 2;
        driver.executeScript("mobile: dragGesture", Map.of(
                "startX", x, "startY", (int) (size.getHeight() * 0.75),
                "endX", x, "endY", (int) (size.getHeight() * 0.40), "speed", 1500));
        waitForChange(driver.getPageSource(), 3);
    }

    // ═══════════════════════════════════════════════════════════
    //  SCREENS
    // ═══════════════════════════════════════════════════════════

    private void probeListPopup(String what, String screen, By button) throws Exception {
        System.out.println("[TP] ===== " + what.toUpperCase() + " =====");
        String before = driver.getPageSource();
        List<WebElement> found = driver.findElements(button);
        if (found.isEmpty()) {
            System.out.println("[TP] no " + what + " button");
            missed.add(screen);
            return;
        }
        new ActionHelper(driver).tapElementRealistic(found.get(0));
        if (!waitForChange(before, 8)) {
            missed.add(screen);
            return;
        }
        dump(screen);
        printLabelled(what + " popup");
        closeOverlay(what + " popup");
    }

    private void probeAdd() throws Exception {
        System.out.println("[TP] ===== ADD =====");
        String before = driver.getPageSource();
        new ActionHelper(driver).tapElementRealistic(byLocator(Locators.BOTTOM_BAR_ADD, "Add"));
        if (!waitForChange(before, 10)) {
            missed.add("04-add");
            return;
        }
        dump("04-add");
        printLabelled("Add popup");

        WebElement submit = firstClickableWithDesc("Submit");
        if (submit != null) {
            before = driver.getPageSource();
            new ActionHelper(driver).tapElementRealistic(submit);
            waitForChange(before, 5);
            dump("05-add-empty-submit");
            printMessages("empty submit");
        } else {
            System.out.println("[TP] no Submit button on the Add popup");
        }
        try {
            probeMembers();
        } catch (Exception memberProbeFailed) {
            System.out.println("[TP] member probe stopped: " + memberProbeFailed.getMessage());
            dump("05z-member-probe-stopped");
            printLabelled("where the member probe stopped");
        }
        closeOverlay("Add popup");
    }

    private void probeMembers() throws Exception {
        System.out.println("[TP] ===== MEMBERS =====");
        WebElement plus = firstIdMatching("(?i).*(member|add).*(btn|button|plus).*", "(?i).*(close|submit|bottomBar).*");
        if (plus == null) {
            System.out.println("[TP] no add-member control found by id");
            return;
        }
        System.out.println("[TP] add-member control: " + plus.getAttribute("resource-id"));
        String before = driver.getPageSource();
        new ActionHelper(driver).tapElementRealistic(plus);
        waitForChange(before, 5);
        dump("05b-member-added");
        printLabelled("after adding a member");

        WebElement operator = firstIdMatching("(?i).*operator.*", "(?i).*(close|submit|bottomBar|level).*");
        if (operator != null) {
            System.out.println("[TP] operator dropdown: " + operator.getAttribute("resource-id"));
            before = driver.getPageSource();
            new ActionHelper(driver).tapElementRealistic(operator);
            waitForChange(before, 5);
            dump("05c-operator-dropdown");
            printLabelled("operator dropdown open");
            dismissSheetOrPick();
        }
        WebElement level = firstIdMatching("(?i).*level.*", "(?i).*(close|submit|bottomBar).*");
        if (level != null) {
            System.out.println("[TP] level dropdown: " + level.getAttribute("resource-id"));
            before = driver.getPageSource();
            new ActionHelper(driver).tapElementRealistic(level);
            waitForChange(before, 5);
            dump("05d-level-dropdown");
            printLabelled("level dropdown open");
            dismissSheetOrPick();
        }
        dump("05e-member-filled");
        printLabelled("member after both dropdowns");

        plus = firstIdMatching("(?i).*(member|add).*(btn|button|plus).*", "(?i).*(close|submit|bottomBar).*");
        if (plus != null) {
            before = driver.getPageSource();
            new ActionHelper(driver).tapElementRealistic(plus);
            waitForChange(before, 5);
            dump("05f-second-member");
            printLabelled("after adding a second member");
        }
    }

    private void dismissSheetOrPick() {
        List<WebElement> options = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().clickable(true).descriptionMatches(\".+\")"));
        for (WebElement option : options) {
            String desc = option.getAttribute("content-desc");
            String id = option.getAttribute("resource-id");
            if (desc == null || id.startsWith("com.android") || id.startsWith("bottomBar") || desc.matches("(?i)submit|save|search|add")) continue;
            System.out.println("[TP] picking option '" + oneLine(desc) + "' id=" + id);
            String before = driver.getPageSource();
            new ActionHelper(driver).tapElementRealistic(option);
            waitForChange(before, 4);
            return;
        }
        System.out.println("[TP] no option to pick");
    }

    private WebElement firstIdMatching(String pattern, String exclude) {
        for (WebElement el : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\".+\")"))) {
            String id = el.getAttribute("resource-id");
            if (id == null || id.startsWith("com.android") || id.startsWith("android")) continue;
            if (id.matches(pattern) && !id.matches(exclude)) return el;
        }
        return null;
    }

    private void probeView() throws Exception {
        System.out.println("[TP] ===== VIEW =====");
        WebElement row = firstRow();
        if (row == null) {
            missed.add("06-view");
            return;
        }
        String before = driver.getPageSource();
        new ActionHelper(driver).tapElementRealistic(row);
        if (!waitForChange(before, 10)) {
            missed.add("06-view");
            return;
        }
        dump("06-view");
        printLabelled("View");
        closeOverlay("View");
    }

    private void probeEdit() throws Exception {
        System.out.println("[TP] ===== EDIT =====");
        WebElement row = firstRow();
        if (row == null) {
            missed.add("07-edit");
            return;
        }
        driver.executeScript("mobile: swipeGesture", Map.of(
                "elementId", ((org.openqa.selenium.remote.RemoteWebElement) row).getId(),
                "direction", "left", "percent", 0.75));
        if (!waitForDesc("Edit", 6)) {
            dump("07a-row-swiped-no-edit");
            printLabelled("after swipe");
            missed.add("07-edit");
            return;
        }
        dump("07a-row-swiped");
        printLabelled("row actions after swipe");
        String before = driver.getPageSource();
        new ActionHelper(driver).tapElementRealistic(driver.findElements(AppiumBy.accessibilityId("Edit")).get(0));
        if (!waitForChange(before, 10)) {
            missed.add("07-edit");
            return;
        }
        dump("07-edit");
        printLabelled("Edit");
        closeOverlay("Edit");
    }

    // ═══════════════════════════════════════════════════════════
    //  CLOSING
    // ═══════════════════════════════════════════════════════════

    private void closeOverlay(String what) throws Exception {
        for (WebElement el : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"(?i).*close.*\")"))) {
            String id = el.getAttribute("resource-id");
            if (id.startsWith("backPop")) continue;
            System.out.println("[TP] closing " + what + " via " + id);
            new ActionHelper(driver).tapElementRealistic(el);
            if (waitForDesc("Confirmation Alert", 2)) {
                System.out.println("[TP] Confirmation Alert on closing " + what);
                new ActionHelper(driver).tapElementRealistic(driver.findElements(AppiumBy.accessibilityId("Yes, Exit")).get(0));
            }
            if (waitForList()) return;
        }
        System.out.println("[TP] could not close " + what + " — restarting on the list");
        base.quitDriver();
        driver = base.initDriver();
        new utilities.AuthGate(driver).clearIfShowing(60);
        login();
        UserCreatePage nav = new UserCreatePage(driver);
        nav.clickOnProfileIcon();
        nav.clickOnSectionHeader("Configurations");
        nav.clickOnFeature(featureLabel);
    }

    private boolean waitForList() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10)).pollingEvery(Duration.ofMillis(300))
                    .until(d -> !d.findElements(Locators.BOTTOM_BAR_ADD).isEmpty());
            return true;
        } catch (Exception notBack) {
            return false;
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  READERS
    // ═══════════════════════════════════════════════════════════

    private List<WebElement> rows() {
        List<WebElement> out = new ArrayList<>();
        for (WebElement el : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionMatches(\"(?s)#[A-Z]+[0-9]+.*\")"))) {
            out.add(el);
        }
        return out;
    }

    private WebElement firstRow() {
        List<WebElement> rows = rows();
        return rows.isEmpty() ? null : rows.get(0);
    }

    private void printRows() {
        System.out.println("[TP] --- rows (id-prefixed content-desc) ---");
        int n = 0;
        for (WebElement row : rows()) {
            if (n++ >= 6) break;
            System.out.println("[TP]    id=" + row.getAttribute("resource-id") + " -> \"" + oneLine(row.getAttribute("content-desc")) + "\"");
        }
    }

    private void printLabelled(String tag) {
        System.out.println("[TP] --- nodes on " + tag + " ---");
        for (String node : driver.getPageSource().split("<")) {
            String rid = attr(node, "resource-id");
            String desc = attr(node, "content-desc");
            String text = attr(node, "text");
            String hint = attr(node, "hint");
            if (rid.startsWith("com.android") || desc.contains("notification")) continue;
            if (rid.isEmpty() && desc.isEmpty() && text.isEmpty() && hint.isEmpty()) continue;
            System.out.println("[TP]    " + tagName(node) + " id=" + rid + " desc=\"" + oneLine(desc) + "\" text=\"" + oneLine(text)
                    + "\" hint=\"" + oneLine(hint) + "\" enabled=" + attr(node, "enabled") + " clickable=" + attr(node, "clickable")
                    + " bounds=" + attr(node, "bounds"));
        }
    }

    private void printMessages(String tag) {
        System.out.println("[TP] --- messages after " + tag + " ---");
        for (String node : driver.getPageSource().split("<")) {
            String all = attr(node, "content-desc") + " | " + attr(node, "text") + " | " + attr(node, "hint");
            if (all.toLowerCase().matches(".*(required|invalid|please|error|must|select).*")) {
                System.out.println("[TP]    " + tagName(node) + " id=" + attr(node, "resource-id") + " -> " + oneLine(all));
            }
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  WAITS / LOOKUPS
    // ═══════════════════════════════════════════════════════════

    private WebElement byLocator(By locator, String what) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(10)).pollingEvery(Duration.ofMillis(300))
                    .until(d -> d.findElements(locator).isEmpty() ? null : d.findElements(locator).get(0));
        } catch (Exception e) {
            throw new IllegalStateException(what + " not on screen");
        }
    }

    private WebElement firstClickableWithDesc(String desc) {
        List<WebElement> found = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().description(\"" + desc + "\").clickable(true)"));
        return found.isEmpty() ? null : found.get(0);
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
        Path f = OUT.resolve(PREFIX + "-" + screen + ".xml");
        Files.writeString(f, driver.getPageSource());
        System.out.println("[TP] wrote " + f);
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
        System.out.println("[TP] login: " + login.isLoginSuccessful());
    }
}
