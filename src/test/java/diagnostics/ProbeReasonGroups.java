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
import utilities.SwipeHelper;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 *   mvn test -Dtest=ProbeReasonGroups -Dudid=emulator-5554 -DdevicePin=1234
 *
 * Read-only tour of Reason Groups: the list, its buttons, search, the Sort popup, a swipe and a long press on a row, and
 * the View popup. Prints every label with its resource-id and saves each screen to target/ids/reasongroups-*.xml. It
 * saves nothing in the app: popups are left with their close X. Filter is not implemented in the app (button only).
 */
public class ProbeReasonGroups {

    private static final Pattern NODE = Pattern.compile("<([\\w.]+) [^>]*?>");
    private static final Pattern ATTR = Pattern.compile("(text|content-desc|resource-id|hint|clickable|enabled|bounds|checked)=\"([^\"]*)\"");

    private AndroidDriver driver;
    private ActionHelper act;

    @Test
    public void tour() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        act = new ActionHelper(driver);
        try {
            start();
            dump("list");
            step("tap opens view", () -> {
                WebElement row = firstRow();
                System.out.println("[RG] tapping row: " + row.getAttribute("content-desc").replace("\n", " / "));
                act.tapElementRealistic(row);
                waitForLabel("View Reason Group", 10);
                dump("view-by-tap");
                closeX();
                dump("after-view-close");
            });
            for (String[] sort : new String[][] {{"algroup_id", "desc"}, {"algroup_name", "asc"}, {"algroup_name", "desc"}, {"algroup_id", "asc"}}) {
                step("sort " + sort[0] + " " + sort[1], () -> {
                    tapById("Sort", "sort");
                    act.tapElementRealistic(waitFor(utilities.Locators.id("sortWidget_option_" + sort[0]), 5));
                    act.tapElementRealistic(waitFor(utilities.Locators.id("sortWidget_" + sort[1] + "Btn_" + sort[0]), 5));
                    act.tapElementRealistic(waitFor(utilities.Locators.id("reasonGroupSort_applyBtn"), 5));
                    dump("sorted-" + sort[0] + "-" + sort[1]);
                });
            }
            step("back arrow", () -> {
                act.tapElementRealistic(waitFor(utilities.Locators.id("common_backButton"), 5));
                dump("after-back");
            });
        } finally {
            base.quitDriver();
        }
    }

    private interface Body { void run() throws Exception; }

    private void step(String name, Body body) {
        System.out.println("[RG] ===== " + name.toUpperCase() + " =====");
        try {
            body.run();
        } catch (Exception | AssertionError e) {
            System.out.println("[RG] STEP " + name + " FAILED: " + e);
            try { closeX(); } catch (Exception ignored) { }
        }
    }

    private void dump(String screen) throws Exception {
        long end = System.currentTimeMillis() + 1500;
        String src = driver.getPageSource();
        while (System.currentTimeMillis() < end) src = driver.getPageSource();
        Path out = Paths.get("target", "ids", "reasongroups-" + screen + ".xml");
        Files.createDirectories(out.getParent());
        Files.write(out, src.getBytes(StandardCharsets.UTF_8));
        System.out.println("[RG] --- " + screen + " ---");
        Set<String> seen = new LinkedHashSet<>();
        Matcher m = NODE.matcher(src);
        while (m.find()) {
            String node = m.group(0);
            String cls = m.group(1);
            String id = "", desc = "", text = "", hint = "", click = "", bounds = "", checked = "";
            Matcher a = ATTR.matcher(node);
            while (a.find()) {
                switch (a.group(1)) {
                    case "resource-id" -> id = a.group(2);
                    case "content-desc" -> desc = a.group(2);
                    case "text" -> text = a.group(2);
                    case "hint" -> hint = a.group(2);
                    case "clickable" -> click = a.group(2);
                    case "bounds" -> bounds = a.group(2);
                    case "checked" -> checked = a.group(2);
                    default -> { }
                }
            }
            if (id.isEmpty() && desc.isEmpty() && text.isEmpty()) continue;
            if (desc.contains("notification") || desc.matches("[0-9]{1,2}:[0-9]{2}.*")) continue;
            String line = cls.replace("android.widget.", "") + " id=" + id + " desc=\"" + desc.replace("&#10;", " / ")
                    + "\" text=\"" + text + "\"" + (hint.isEmpty() || hint.equals("false") ? "" : " hint=\"" + hint + "\"")
                    + (click.equals("true") ? " clickable" : "") + (checked.equals("true") ? " checked" : "") + " " + bounds;
            if (seen.add(line)) System.out.println("[RG]    " + line);
        }
    }

    private WebElement firstRow() {
        long end = System.currentTimeMillis() + 15_000;
        while (System.currentTimeMillis() < end) {
            for (WebElement e : driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().descriptionMatches(\"(?s)#.+\")"))) {
                if (e.getRect().getHeight() > 60) return e;
            }
        }
        throw new IllegalStateException("No Reason Group row found");
    }

    private void tapById(String label, String what) {
        List<WebElement> byDesc = driver.findElements(AppiumBy.accessibilityId(label));
        if (byDesc.isEmpty()) throw new IllegalStateException("No '" + label + "' control for " + what);
        act.tapElementRealistic(byDesc.get(0));
        System.out.println("[RG] tapped " + what);
    }

    private void closeX() {
        List<WebElement> close = driver.findElements(utilities.Locators.id("popupTitle_close"));
        if (close.isEmpty()) return;
        Rectangle r = close.get(0).getRect();
        int y = Math.min(Math.max(r.getY() + r.getHeight() / 2, DeviceMetrics.statusBarHeight(driver) + 12), r.getY() + r.getHeight() - 4);
        act.tapAtRealistic(r.getX() + r.getWidth() / 2, y);
        long end = System.currentTimeMillis() + 5000;
        while (System.currentTimeMillis() < end && !driver.findElements(utilities.Locators.id("popupTitle_close")).isEmpty()) { }
    }

    private void tapNeutral() {
        act.tapAtRealistic(DeviceMetrics.screenSize(driver).getWidth() / 2, DeviceMetrics.statusBarHeight(driver) + 250);
    }

    private void waitForLabel(String part, int secs) {
        waitFor(AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"" + part + "\")"), secs);
    }

    private WebElement waitFor(By by, int secs) {
        long end = System.currentTimeMillis() + secs * 1000L;
        while (System.currentTimeMillis() < end) {
            List<WebElement> found = driver.findElements(by);
            if (!found.isEmpty()) return found.get(0);
        }
        throw new IllegalStateException("Not found within " + secs + " s: " + by);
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
        nav.clickOnFeature("Reason Groups");
        firstRow();
    }
}
