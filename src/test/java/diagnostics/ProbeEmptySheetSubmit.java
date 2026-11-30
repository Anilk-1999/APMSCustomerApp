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

import java.time.Duration;
import java.util.List;

/**
 * Diagnostic — what does the "Select Activities" bottom sheet do when Submit is tapped with
 * NOTHING selected?
 *
 * The suite asserted "bottom sheet should close with no activities added"; against the live app
 * the sheet stayed open. This records the real behaviour instead of guessing at it:
 *   - is the sheet still present after the tap?
 *   - is any validation message shown?
 *   - does a scrim tap close it, so the scenario can still return to the popup?
 *
 *   mvn test -Dtest=ProbeEmptySheetSubmit -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeEmptySheetSubmit {

    private static final By ADD_BTN      = Locators.id("activityGroup_addBtn");
    private static final By ADD_ACTIVITY = Locators.id("addForms_addActivityBtn");
    private static final By SHEET        = AppiumBy.xpath(
            "//android.view.View[@content-desc='Select Activities']");
    private static final By SHEET_SUBMIT = Locators.id("actGrpBottomList_submitBtn");

    @Test
    public void probe() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Activity Groups");

            tap(driver, ADD_BTN, "Add");
            tap(driver, ADD_ACTIVITY, "Activity Checklist +");
            System.out.println("[Probe] sheet open before submit: " + present(driver, SHEET));

            tap(driver, SHEET_SUBMIT, "sheet Submit (nothing selected)");
            System.out.println("[Probe] sheet still open 1 s after submit: " + present(driver, SHEET));
            System.out.println("[Probe] sheet still open after 5 s poll : " + waitGone(driver, SHEET, 5));
            printMessages(driver);

            // How CAN a user leave the sheet without selecting anything? Try each exit in turn.
            int width  = driver.manage().window().getSize().getWidth();
            int height = driver.manage().window().getSize().getHeight();
            int sheetTop = sheetTop(driver, height);
            System.out.println("[Probe] screen " + width + "x" + height + ", sheet top y=" + sheetTop);

            System.out.println("[Probe] exit 1 — tap scrim well above the sheet: "
                    + tapAndCheck(driver, width / 2, Math.max(40, sheetTop / 2)));
            System.out.println("[Probe] exit 2 — click the \"Dismiss\" node: "
                    + clickAndCheck(driver, AppiumBy.accessibilityId("Dismiss")));
            System.out.println("[Probe] exit 3 — swipe the sheet down: "
                    + swipeDownAndCheck(driver, width / 2, sheetTop + 30, height - 80));
            System.out.println("[Probe] sheet finally gone: " + !present(driver, SHEET));
        } finally {
            base.quitDriver();
        }
    }

    private int sheetTop(AndroidDriver driver, int fallbackHeight) {
        List<WebElement> sheets = driver.findElements(SHEET);
        return sheets.isEmpty() ? fallbackHeight / 2 : sheets.get(0).getLocation().getY();
    }

    private String tapAndCheck(AndroidDriver driver, int x, int y) {
        if (!present(driver, SHEET)) return "skipped (already closed)";
        driver.executeScript("mobile: clickGesture", java.util.Map.of("x", x, "y", y));
        return waitGone(driver, SHEET, 4) ? "CLOSED" : "still open";
    }

    private String clickAndCheck(AndroidDriver driver, By locator) {
        if (!present(driver, SHEET)) return "skipped (already closed)";
        List<WebElement> found = driver.findElements(locator);
        if (found.isEmpty()) return "node not found";
        try { found.get(0).click(); } catch (Exception e) { return "click threw: " + e.getMessage(); }
        return waitGone(driver, SHEET, 4) ? "CLOSED" : "still open";
    }

    private String swipeDownAndCheck(AndroidDriver driver, int x, int fromY, int toY) {
        if (!present(driver, SHEET)) return "skipped (already closed)";
        driver.executeScript("mobile: swipeGesture", java.util.Map.of(
                "left", x - 100, "top", fromY, "width", 200, "height", Math.max(100, toY - fromY),
                "direction", "down", "percent", 0.9));
        return waitGone(driver, SHEET, 4) ? "CLOSED" : "still open";
    }

    private boolean present(AndroidDriver driver, By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    /** true when the element disappeared within the timeout. */
    private boolean waitGone(AndroidDriver driver, By locator, int secs) {
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(secs))
                    .pollingEvery(Duration.ofMillis(300))
                    .until(d -> d.findElements(locator).isEmpty() ? Boolean.TRUE : null);
            return true;
        } catch (Exception stillThere) {
            return false;
        }
    }

    private void printMessages(AndroidDriver driver) {
        System.out.println("[Probe] --- on-screen messages ---");
        for (WebElement e : driver.findElements(AppiumBy.xpath("//*[string-length(@content-desc)>0]"))) {
            try {
                String desc = e.getAttribute("content-desc");
                if (desc != null && (desc.toLowerCase().contains("select")
                        || desc.toLowerCase().contains("please")
                        || desc.toLowerCase().contains("activity"))) {
                    System.out.println("[Probe]    " + desc);
                }
            } catch (Exception ignored) { /* stale */ }
        }
    }

    private void tap(AndroidDriver driver, By locator, String what) {
        List<WebElement> found = driver.findElements(locator);
        if (found.isEmpty()) {
            System.out.println("[Probe] NOT FOUND: " + what);
            return;
        }
        found.get(0).click();
        System.out.println("[Probe] tapped " + what);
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
        System.out.println("[Probe] login ok: " + login.isLoginSuccessful());
    }
}
