package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.users.UserCreatePage;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.machines.MachineCreatePage;
import testBase.BaseClass;

/**
 * The three MachineCreation failures from the 97-scenario run, in one device trip.
 *
 *  A) "Enabling Default Machine Status..." reported the machine as created and then could not find
 *     it in the list. Was it saved at all? Search for the exact name the run printed.
 *  B) "Setting row \"Default Machine Status\" is not on the form" — the row IS on the Monitor form
 *     (an earlier scenario toggled it successfully), so print every setting row the form exposes
 *     for a Monitor machine, with its position, and see what the lookup is missing.
 *  C) "Machine Offline Timeout (Days)" stayed at 7 when asked for 1. Read the wheel before and
 *     after every nudge so a wheel that never moves is told apart from one that overshoots.
 *
 *   mvn test -Dtest=ProbeCreationFailures -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeCreationFailures {

    /** The name the failing run created and then could not find. */
    private static final String MISSING = "Machine_9563";

    @Test
    public void whyDidTheThreeCreationScenariosFail() throws Exception {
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
            page.ensureModuleListReady();

            // ---- A) was the "missing" machine actually saved? ----
            System.out.println();
            System.out.println("[CF] ===== A: is " + MISSING + " in the list at all? =====");
            page.searchRecord(MISSING);
            System.out.println("[CF] countRecordsByName = " + page.countRecordsByName(MISSING));
            System.out.println("[CF] getRecordByName    = " + (page.getRecordByName(MISSING) != null));
            System.out.println("[CF] on screen: " + page.visibleMessages());
            page.exitSearch();

            // ---- B) what setting rows does a Monitor form actually expose? ----
            System.out.println();
            System.out.println("[CF] ===== B: setting rows on a Monitor form =====");
            page.clickAddButton();
            System.out.println("[CF] add screen: " + page.isAddScreenDisplayed());
            page.enterMachineName("Probe_" + System.currentTimeMillis() % 100000);
            page.selectLicenseType("Monitor");
            dumpSettingRows(driver, "Monitor form, before any scrolling");

            System.out.println("[CF] isFormFieldAbsent(\"Default Machine Status\") = "
                    + page.isFormFieldAbsent("Default Machine Status"));
            try {
                page.toggleFormSetting("Default Machine Status");
                System.out.println("[CF] toggleFormSetting succeeded");
            } catch (Exception e) {
                System.out.println("[CF] toggleFormSetting FAILED: " + e.getMessage());
            }
            dumpSettingRows(driver, "after toggling Default Machine Status");
            shoot(driver, "cf-monitor-form");

            // ---- C) the Offline Timeout wheel ----
            System.out.println();
            System.out.println("[CF] ===== C: Machine Offline Timeout (Days) wheel =====");
            System.out.println("[CF] isFormFieldAbsent = " + page.isFormFieldAbsent("Machine Offline Timeout (Days)"));
            try {
                System.out.println("[CF] value before   = " + page.getNumberFieldValue("Machine Offline Timeout (Days)"));
                page.setNumberField("Machine Offline Timeout (Days)", 1);
                System.out.println("[CF] value after (1) = " + page.getNumberFieldValue("Machine Offline Timeout (Days)"));
                page.setNumberField("Machine Offline Timeout (Days)", 7);
                System.out.println("[CF] value after (7) = " + page.getNumberFieldValue("Machine Offline Timeout (Days)"));
                page.setNumberField("Machine Offline Timeout (Days)", 1);
                System.out.println("[CF] value after (1 again) = "
                        + page.getNumberFieldValue("Machine Offline Timeout (Days)"));
            } catch (Exception e) {
                System.out.println("[CF] wheel FAILED: " + e.getMessage());
            }
            shoot(driver, "cf-offline-timeout");
        } finally {
            base.quitDriver();
        }
    }

    private void dumpSettingRows(AndroidDriver driver, String when) {
        System.out.println("[CF] --- setting rows (" + when + ") ---");
        for (WebElement e : driver.findElements(AppiumBy.className("android.view.View"))) {
            try {
                String desc = e.getAttribute("content-desc");
                if (desc == null || desc.isBlank()) continue;
                org.openqa.selenium.Rectangle r = e.getRect();
                String first = desc.contains("\n") ? desc.substring(0, desc.indexOf('\n')) : desc;
                if (first.length() > 60) continue;
                System.out.println("[CF]   y=" + r.getY() + " h=" + r.getHeight() + "  [" + first + "]");
            } catch (Exception stale) { /* skip */ }
        }
    }

    private void shoot(AndroidDriver driver, String name) {
        try {
            byte[] png = driver.getScreenshotAs(org.openqa.selenium.OutputType.BYTES);
            java.nio.file.Files.write(java.nio.file.Paths.get(
                    System.getProperty("java.io.tmpdir"), name + ".png"), png);
        } catch (Exception ignored) { /* best effort */ }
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
        System.out.println("[CF] login ok: " + login.isLoginSuccessful());
    }
}
