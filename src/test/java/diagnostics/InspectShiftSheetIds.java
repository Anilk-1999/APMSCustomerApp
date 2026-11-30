package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import pageObject.configurations.users.UserCreatePage;
import pageObject.configurations.login.LoginPage;
import testBase.BaseClass;
import utilities.Locators;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;

/**
 * Captures the resource-ids of the "Select Shifts" bottom sheet.
 *
 * The sheet rows are currently matched with //android.widget.Button[.//android.widget.CheckBox] —
 * a whole-tree xpath with a nested predicate, which is the heaviest thing UiAutomator2 can be
 * asked for and has twice wedged the server mid-run. Real ids replace it.
 *
 *   mvn test -Dtest=InspectShiftSheetIds -Dudid=emulator-5554 -DdevicePin=1234
 */
public class InspectShiftSheetIds {

    private static final By ANY_ID = AppiumBy.xpath("//*[string-length(@resource-id)>0]");

    @Test
    public void dumpShiftSheet() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.createDirectories(Paths.get("target", "ids"));
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Machines");

            click(driver, Locators.BOTTOM_BAR_ADD, "+ Add");
            waitFor(driver, AppiumBy.accessibilityId("Add New Machine"), 15);

            // "Add Shift" sits below the fold on a fresh form — scroll until its id is rendered.
            for (int i = 0; i < 10 && driver.findElements(
                    Locators.id("addMachine_addShiftBtn")).isEmpty(); i++) {
                org.openqa.selenium.Dimension size = driver.manage().window().getSize();
                driver.executeScript("mobile: dragGesture", java.util.Map.of(
                        "startX", size.getWidth() / 2, "startY", (int) (size.getHeight() * 0.75),
                        "endX", size.getWidth() / 2, "endY", (int) (size.getHeight() * 0.30),
                        "speed", 1200));
            }
            click(driver, Locators.id("addMachine_addShiftBtn"), "Add Shift '+'");
            if (!waitFor(driver, AppiumBy.androidUIAutomator(
                    "new UiSelector().descriptionContains(\"Select Shifts\")"), 15)) {
                System.out.println("[SH] Select Shifts sheet did not open");
            }

            Files.writeString(Paths.get("target", "ids", "shift-sheet.xml"), driver.getPageSource());
            System.out.println("[SH] ===== ids on the Select Shifts sheet =====");
            report(driver);

            System.out.println("[SH] ===== checkboxes and their owners =====");
            for (WebElement box : driver.findElements(
                    AppiumBy.androidUIAutomator("new UiSelector().className(\"android.widget.CheckBox\")"))) {
                try {
                    System.out.println("[SH]   CheckBox id=" + box.getAttribute("resource-id")
                            + " checked=" + box.getAttribute("checked")
                            + " bounds=" + box.getAttribute("bounds"));
                } catch (Exception stale) { /* skip */ }
            }
        } finally {
            base.quitDriver();
        }
    }

    private void report(AndroidDriver driver) {
        for (WebElement e : driver.findElements(ANY_ID)) {
            try {
                String id = e.getAttribute("resource-id");
                if (id == null || id.startsWith("com.android") || id.startsWith("android")) continue;
                System.out.println("[SH]   " + id
                        + "  class=" + e.getAttribute("className")
                        + "  desc=" + e.getAttribute("content-desc"));
            } catch (Exception stale) { /* skip */ }
        }
    }

    private void click(AndroidDriver driver, By locator, String what) {
        List<WebElement> found = driver.findElements(locator);
        if (found.isEmpty()) { System.out.println("[SH] not found: " + what); return; }
        found.get(0).click();
        System.out.println("[SH] clicked " + what);
    }

    private boolean waitFor(AndroidDriver driver, By locator, int seconds) {
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .pollingEvery(Duration.ofMillis(300))
                    .until(d -> !d.findElements(locator).isEmpty());
            return true;
        } catch (Exception notThere) {
            return false;
        }
    }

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
        System.out.println("[SH] login ok: " + login.isLoginSuccessful());
    }
}
