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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Captures the long-press "Action Menus" sheet for EVERY machine on the list.
 *
 * The four subscription suites all fail at the same step — the option they look for is not in the
 * sheet. The sheet now gives each option a resource-id (confBottomSheet_*) and a SHORT caption
 * ("User", "License"), not the "User Subscription" wording the locators expect, and which options
 * appear at all depends on the machine's license type. This prints the real contents per machine
 * so the page object can be pointed at ids.
 *
 *   mvn test -Dtest=InspectActionMenusOptions -Dudid=emulator-5554 -DdevicePin=1234
 */
public class InspectActionMenusOptions {

    private static final By SHEET = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"Action Menus\")");
    private static final By LABELLED = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\".+\")");
    private static final By SCRIM = AppiumBy.accessibilityId("Scrim");

    @Test
    public void dumpActionMenus() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            openConfigurationsMachines(driver, nav);

            waitFor(driver, LABELLED, 20);
            int rowCount = listRows(driver).size();
            System.out.println("[AM] rows on the list: " + rowCount);

            for (int i = 0; i < rowCount && i < 6; i++) {
                List<WebElement> rows = listRows(driver);
                if (i >= rows.size()) break;
                Rectangle r;
                String label;
                try {
                    r = rows.get(i).getRect();
                    label = str(rows.get(i).getAttribute("content-desc")).replace("\n", " / ");
                } catch (Exception stale) { continue; }

                System.out.println();
                System.out.println("[AM] ===== row " + i + ": " + trim(label) + " =====");
                driver.executeScript("mobile: longClickGesture", Map.of(
                        "x", r.getX() + r.getWidth() / 2,
                        "y", r.getY() + r.getHeight() / 2,
                        "duration", 1200));
                if (!waitFor(driver, SHEET, 8)) {
                    System.out.println("[AM]   Action Menus did not open");
                    continue;
                }
                printSheet(driver);
                List<String> options = optionIdsInSheet(driver);
                closeSheet(driver);

                for (String optionId : options) {
                    System.out.println();
                    System.out.println("[AM] ----- row " + i + " -> " + optionId + " -----");
                    List<WebElement> again = listRows(driver);
                    if (i >= again.size()) break;
                    Rectangle rr = again.get(i).getRect();
                    driver.executeScript("mobile: longClickGesture", Map.of(
                            "x", rr.getX() + rr.getWidth() / 2,
                            "y", rr.getY() + rr.getHeight() / 2,
                            "duration", 1200));
                    if (!waitFor(driver, SHEET, 8)) {
                        System.out.println("[AM]   sheet did not reopen");
                        break;
                    }
                    List<WebElement> option = driver.findElements(Locators.id(optionId));
                    if (option.isEmpty()) {
                        System.out.println("[AM]   option vanished");
                        closeSheet(driver);
                        continue;
                    }
                    option.get(0).click();
                    waitForAbsence(driver, SHEET, 6);
                    waitFor(driver, LABELLED, 10);
                    printSheet(driver);
                    java.nio.file.Path out = java.nio.file.Paths.get(
                            "target", "ids", "sub-" + i + "-" + optionId + ".xml");
                    java.nio.file.Files.createDirectories(out.getParent());
                    java.nio.file.Files.writeString(out, driver.getPageSource());
                    backToList(driver, nav);
                }
            }
        } finally {
            base.quitDriver();
        }
    }

    /** Only the four options the subscription suites drive — the rest open unrelated screens. */
    private static final List<String> WANTED = List.of(
            "confBottomSheet_operatorTeam", "confBottomSheet_user",
            "confBottomSheet_reason", "confBottomSheet_productSetupType");

    /** The wanted subscription options actually present in the sheet. */
    private List<String> optionIdsInSheet(AndroidDriver driver) {
        List<String> ids = new ArrayList<>();
        for (String id : WANTED) {
            if (!driver.findElements(Locators.id(id)).isEmpty()) ids.add(id);
        }
        return ids;
    }

    /** Returns to the Configurations Machines list from wherever an option led. */
    private void backToList(AndroidDriver driver, UserCreatePage nav) {
        for (int attempt = 0; attempt < 8 && !onConfigMachinesList(driver); attempt++) {
            List<WebElement> back = driver.findElements(Locators.id("common_backButton"));
            if (back.isEmpty()) back = driver.findElements(AppiumBy.accessibilityId("Back"));
            if (back.isEmpty()) back = driver.findElements(AppiumBy.accessibilityId("Close"));
            if (back.isEmpty()) back = driver.findElements(SCRIM);
            if (back.isEmpty()) break;
            try { back.get(0).click(); } catch (Exception stale) { /* retry */ }
            // Leaving an edited screen raises a confirmation — take the exit.
            List<WebElement> exit = driver.findElements(AppiumBy.accessibilityId("Yes, Exit"));
            if (!exit.isEmpty()) {
                try { exit.get(0).click(); } catch (Exception stale) { /* retry */ }
            }
            waitFor(driver, Locators.BOTTOM_BAR_ADD, 4);
        }
        if (onConfigMachinesList(driver)) return;
        System.out.println("[AM]   could not get back to the list — restarting the app");
        driver.terminateApp(testBase.BaseClass.APP_PACKAGE);
        driver.activateApp(testBase.BaseClass.APP_PACKAGE);
        login(driver);
        nav.clickOnProfileIcon();
        nav.clickOnSectionHeader("Configurations");
        openConfigurationsMachines(driver, nav);
    }

    private void printSheet(AndroidDriver driver) {
        for (WebElement e : driver.findElements(LABELLED)) {
            try {
                String desc = e.getAttribute("content-desc");
                if (desc == null || desc.isBlank()) continue;
                if (desc.matches(".*(Wifi|Battery|Phone|notification|[0-9]{1,2}:[0-9]{2}).*")) continue;
                System.out.printf("[AM]   %-34s id=%-38s class=%s%n",
                        trim(desc.replace("\n", " / ")),
                        str(e.getAttribute("resource-id")),
                        String.valueOf(e.getAttribute("className")).replace("android.widget.", "w.")
                                .replace("android.view.", "v."));
            } catch (Exception stale) { /* skip */ }
        }
    }

    private void closeSheet(AndroidDriver driver) {
        List<WebElement> scrim = driver.findElements(SCRIM);
        if (!scrim.isEmpty()) {
            try { scrim.get(0).click(); } catch (Exception ignored) { /* fall through */ }
        }
        if (driver.findElements(SHEET).isEmpty()) return;
        // Tap well above the sheet — the scrim covers the top of the screen.
        Dimension size = driver.manage().window().getSize();
        driver.executeScript("mobile: clickGesture", Map.of(
                "x", size.getWidth() / 2, "y", (int) (size.getHeight() * 0.10)));
        waitForAbsence(driver, SHEET, 5);
    }

    /** The record rows: tall clickable nodes between the header and the bottom bar. */
    private List<WebElement> listRows(AndroidDriver driver) {
        List<WebElement> rows = new ArrayList<>();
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

    private void waitForAbsence(AndroidDriver driver, By locator, int seconds) {
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .pollingEvery(Duration.ofMillis(300))
                    .until(d -> d.findElements(locator).isEmpty());
        } catch (Exception stillThere) { /* the caller reports it */ }
    }

    private String trim(String v) {
        if (v == null) return "";
        return v.length() > 32 ? v.substring(0, 32) + "…" : v;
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
        System.out.println("[AM] login ok: " + login.isLoginSuccessful());
    }
}
