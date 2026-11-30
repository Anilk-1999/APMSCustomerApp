package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import pageObject.configurations.users.UserCreatePage;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.machines.MachineCreatePage;
import testBase.BaseClass;
import utilities.Locators;

import java.time.Duration;
import java.util.List;

/**
 * Answers whether leaving the Add New Machine form still raises the "Confirmation Alert".
 *
 * Eleven creation scenarios end with back-arrow -> Confirmation Alert, and they now fail with the
 * alert absent. In most of them the tap clearly registered (the form was left), so the question
 * is whether the app still shows the alert at all — and if so, under what conditions. Checked
 * three ways: an empty form, a form with just a name, and a fully filled one.
 *
 *   mvn test -Dtest=ProbeBackConfirm -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeBackConfirm {

    private static final By CONFIRM_ALERT = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"Confirmation Alert\")");
    private static final By ADD_SCREEN = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"Add New Machine\")");

    @Test
    public void probeBackBehaviour() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);
            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Machines");
            MachineCreatePage page = new MachineCreatePage(driver);

            check(driver, page, "EMPTY form", false, false);
            check(driver, page, "form with a NAME only", true, false);
            check(driver, page, "form with NAME + LICENSE", true, true);
        } finally {
            base.quitDriver();
        }
    }

    private void check(AndroidDriver driver, MachineCreatePage page, String what,
                       boolean withName, boolean withLicense) {
        System.out.println();
        System.out.println("[BACK] ===== " + what + " =====");
        page.ensureModuleListReady();
        page.clickAddButton();
        if (!page.isAddScreenDisplayed()) {
            System.out.println("[BACK]   could not open the Add screen");
            return;
        }
        if (withName) page.enterMachineName(utilities.DataGenerator.randomMachineName());
        if (withLicense) page.selectLicenseType("Production");

        List<WebElement> arrow = driver.findElements(Locators.id("addMachine_backBtn"));
        if (arrow.isEmpty()) arrow = driver.findElements(Locators.id("addMachine_backBtn"));
        System.out.println("[BACK]   back arrow found: " + !arrow.isEmpty());
        if (arrow.isEmpty()) return;
        try { arrow.get(0).click(); } catch (Exception stale) {
            System.out.println("[BACK]   click threw " + stale.getClass().getSimpleName());
        }

        boolean alert = waitFor(driver, CONFIRM_ALERT, 8);
        boolean stillOnForm = !driver.findElements(ADD_SCREEN).isEmpty();
        System.out.println("[BACK]   confirmation alert: " + alert);
        System.out.println("[BACK]   still on Add form  : " + stillOnForm);
        System.out.println("[BACK]   VERDICT: " + (alert ? "alert shown"
                : stillOnForm ? "no alert and still on the form — the tap did nothing"
                              : "NO ALERT — the app just left the form"));
        if (alert) {
            for (WebElement b : driver.findElements(AppiumBy.className("android.widget.Button"))) {
                try {
                    String d = b.getAttribute("content-desc");
                    if (d != null && !d.isBlank()) System.out.println("[BACK]     button: " + d);
                } catch (Exception stale) { /* skip */ }
            }
            List<WebElement> exit = driver.findElements(AppiumBy.accessibilityId("Yes, Exit"));
            if (!exit.isEmpty()) {
                try { exit.get(0).click(); } catch (Exception ignored) { /* best effort */ }
            }
        }
    }

    private boolean waitFor(AndroidDriver driver, By locator, int seconds) {
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .pollingEvery(Duration.ofMillis(300))
                    .until(d -> !d.findElements(locator).isEmpty());
            return true;
        } catch (Exception notThere) { return false; }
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
        System.out.println("[BACK] login ok: " + login.isLoginSuccessful());
    }
}
