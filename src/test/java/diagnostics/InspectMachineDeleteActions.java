package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import pageObject.configurations.users.UserCreatePage;
import pageObject.configurations.login.LoginPage;
import testBase.BaseClass;
import utilities.Locators;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Settles one question: is the View Machine screen actually read-only?
 *
 * A scenario asserted it is, then typing into the Machine Name field changed the value anyway —
 * so either the field really is editable (an app defect) or the "not editable" check was looking
 * at the wrong node. This dumps every field on the View screen with its class, id, enabled and
 * focusable flags, then types into the Name field and reports whether the text stuck.
 *
 *   mvn test -Dtest=InspectViewMachineFields -Dudid=emulator-5554 -DdevicePin=1234
 */
public class InspectMachineDeleteActions {

    private static final By ANY_FIELD = AppiumBy.xpath("//*[string-length(@hint)>0]");
    private static final By VIEW_SCREEN = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"View Machine\")");
    private static final By NAME_FIELD = AppiumBy.xpath("//*[starts-with(@hint,'Machine Name')]");
    private static final By LIST_ROWS = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\".*machineConf_row.*\")");

    @Test
    public void dumpDeleteActions() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            openConfigurationsMachines(driver, nav);

            java.util.List<WebElement> rows = listRows(driver);
            System.out.println("[DEL] rows on the list: " + rows.size());
            if (rows.isEmpty()) {
                System.out.println("[DEL] no records to act on");
                return;
            }
            Rectangle r = rows.get(0).getRect();

            System.out.println("[DEL] ---------------- full swipe right-to-left ----------------");
            int y = r.getY() + r.getHeight() / 2;
            driver.executeScript("mobile: dragGesture", Map.of(
                    "startX", r.getX() + (int) (r.getWidth() * 0.90), "startY", y,
                    "endX", r.getX() + (int) (r.getWidth() * 0.05), "endY", y, "speed", 900));
            waitFor(driver, AppiumBy.accessibilityId("Edit"), 5);
            listActions(driver);

            System.out.println("[DEL] ---------------- long press on the row ----------------");
            rows = listRows(driver);
            if (!rows.isEmpty()) {
                Rectangle lr = rows.get(0).getRect();
                driver.executeScript("mobile: longClickGesture", Map.of(
                        "x", lr.getX() + lr.getWidth() / 2,
                        "y", lr.getY() + lr.getHeight() / 2,
                        "duration", 1200));
            }
            waitFor(driver, AppiumBy.androidUIAutomator(
                    "new UiSelector().descriptionContains(\"Action\")"), 8);
            listActions(driver);
            java.nio.file.Path out = java.nio.file.Paths.get("target", "ids", "machine-actions.xml");
            java.nio.file.Files.createDirectories(out.getParent());
            java.nio.file.Files.writeString(out, driver.getPageSource());
            System.out.println("[DEL] page source written to " + out.toAbsolutePath());
        } finally {
            base.quitDriver();
        }
    }

    /** Every labelled, tappable thing currently on screen. */
    private void listActions(AndroidDriver driver) {
        for (WebElement e : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionMatches(\".+\")"))) {
            try {
                String desc = e.getAttribute("content-desc");
                if (desc == null || desc.isBlank()) continue;
                if (desc.matches(".*(Wifi|Battery|Phone|notification|[0-9]{1,2}:[0-9]{2}).*")) continue;
                System.out.println("[DEL]   " + desc.replace(System.lineSeparator(), "/")
                        + "   id=" + str(e.getAttribute("resource-id")) + "  " + e.getRect());
            } catch (Exception stale) { /* skip */ }
        }
    }

    private void listFields(AndroidDriver driver) {
        for (WebElement e : driver.findElements(ANY_FIELD)) {
            try {
                System.out.printf("[DEL] %-28s class=%-24s id=%-34s enabled=%-5s focusable=%-5s text=%s%n",
                        str(e.getAttribute("hint")),
                        String.valueOf(e.getAttribute("className")).replace("android.widget.", "w."),
                        str(e.getAttribute("resource-id")),
                        e.getAttribute("enabled"),
                        e.getAttribute("focusable"),
                        str(e.getAttribute("text")));
            } catch (Exception stale) { /* skip */ }
        }
    }

    private boolean openFirstRecord(AndroidDriver driver) {
        // The list paints its toolbar before the rows arrive from the server, so wait for a row.
        waitFor(driver, AppiumBy.androidUIAutomator(
                "new UiSelector().className(\"android.view.View\").clickable(true)"), 25);
        for (int settle = 0; settle < 20 && listRows(driver).isEmpty(); settle++) {
            waitFor(driver, LIST_ROWS, 1);
        }
        System.out.println("[DEL] rows on the list: " + listRows(driver).size());
        for (WebElement row : driver.findElements(LIST_ROWS)) {
            try {
                row.click();
                if (waitFor(driver, VIEW_SCREEN, 15)) return true;
            } catch (Exception stale) { /* try the next */ }
        }
        // No id on the rows in this build — take the topmost tall row in the list area.
        WebElement best = null;
        for (WebElement b : listRows(driver)) {
            try {
                Rectangle r = b.getRect();
                if (best == null || r.getY() < best.getRect().getY()) best = b;
            } catch (Exception stale) { /* skip */ }
        }
        if (best == null) return false;
        best.click();
        return waitFor(driver, VIEW_SCREEN, 15);
    }

    /** The record rows: tall clickable nodes between the header and the bottom bar. */
    private List<WebElement> listRows(AndroidDriver driver) {
        List<WebElement> rows = new java.util.ArrayList<>();
        for (WebElement e : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().clickable(true)"))) {
            try {
                Rectangle r = e.getRect();
                if (r.getY() >= 420 && r.getY() + r.getHeight() <= 1420 && r.getHeight() >= 90) {
                    rows.add(e);
                }
            } catch (Exception stale) { /* skip */ }
        }
        return rows;
    }

    private void openConfigurationsMachines(AndroidDriver driver, UserCreatePage nav) {
        nav.clickOnFeature("Machines");
        if (onConfigMachinesList(driver)) return;
        nav.clickOnProfileIcon();
        nav.clickOnSectionHeader("Configurations");
        try {
            driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiScrollable(new UiSelector().scrollable(true))"
                    + ".scrollIntoView(new UiSelector().description(\"Machine\"))"));
        } catch (Exception noDivider) { /* keep going */ }
        for (int attempt = 0; attempt < 5; attempt++) {
            WebElement lowest = null;
            for (WebElement row : driver.findElements(AppiumBy.accessibilityId("Machines"))) {
                try {
                    if (lowest == null || row.getLocation().getY() > lowest.getLocation().getY()) {
                        lowest = row;
                    }
                } catch (Exception stale) { /* skip */ }
            }
            if (lowest != null) {
                lowest.click();
                if (onConfigMachinesList(driver)) return;
            }
            swipe(driver, 0.75, 0.40);
        }
    }

    /** The configuration list carries the shared bottom bar; the Insights dashboard has tabs. */
    private boolean onConfigMachinesList(AndroidDriver driver) {
        boolean tabs = !driver.findElements(Locators.id("machinePage_tab_all")).isEmpty();
        boolean bar = !driver.findElements(Locators.BOTTOM_BAR_ADD).isEmpty()
                || !driver.findElements(Locators.BOTTOM_BAR_SEARCH).isEmpty();
        return bar && !tabs;
    }

    private void swipe(AndroidDriver driver, double fromRatio, double toRatio) {
        Dimension size = driver.manage().window().getSize();
        int x = size.getWidth() / 2;
        driver.executeScript("mobile: dragGesture", Map.of(
                "startX", x, "startY", (int) (size.getHeight() * fromRatio),
                "endX", x, "endY", (int) (size.getHeight() * toRatio),
                "speed", 1200));
    }

    private boolean waitFor(AndroidDriver driver, By locator, int seconds) {
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .pollingEvery(Duration.ofMillis(300))
                    .until(d -> !d.findElements(locator).isEmpty());
            return true;
        } catch (Exception notThere) { return false; }
    }

    private WebElement firstOrNull(AndroidDriver driver, By locator) {
        List<WebElement> found = driver.findElements(locator);
        return found.isEmpty() ? null : found.get(0);
    }

    private String text(WebElement e) {
        try { String t = e.getText(); return t == null ? "" : t; }
        catch (Exception stale) { return ""; }
    }

    private String str(String v) { return v == null ? "" : v; }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton(); login.clickOnNextButton(); login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) return;
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[DEL] login ok: " + login.isLoginSuccessful());
    }
}
