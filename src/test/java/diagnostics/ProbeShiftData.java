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

/**
 * Lists the shifts the tenant actually offers, with their time ranges.
 *
 * addNonOverlappingShifts() keeps only non-overlapping chips, and it is now ending with one
 * instead of two. Either the pruning is wrong or the tenant simply has no two shifts that do not
 * overlap — this says which, instead of guessing.
 *
 *   mvn test -Dtest=ProbeShiftData -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeShiftData {

    private static final By SHEET_TILES = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\"machineSubsList_itemTile_.*\")");

    @Test
    public void listShifts() throws Exception {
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
            page.clickAddButton();
            page.isAddScreenDisplayed();
            page.enterMachineName(utilities.DataGenerator.randomMachineName());
            page.selectLicenseType("Production");
            page.clickAddShiftButton();
            System.out.println("[SHIFT] sheet open: " + page.isSelectShiftsSheetDisplayed());

            int seen = 0;
            for (int pass = 0; pass < 6; pass++) {
                for (WebElement tile : driver.findElements(SHEET_TILES)) {
                    try {
                        System.out.println("[SHIFT]   " + tile.getAttribute("resource-id")
                                + "  ->  " + String.valueOf(tile.getAttribute("content-desc"))
                                .replace(System.lineSeparator(), " | "));
                        seen++;
                    } catch (Exception stale) { /* skip */ }
                }
                System.out.println("[SHIFT] --- pass " + pass + " saw " + seen + " tiles ---");
                seen = 0;
                org.openqa.selenium.Dimension size = driver.manage().window().getSize();
                int x = size.getWidth() / 2;
                driver.executeScript("mobile: dragGesture", java.util.Map.of(
                        "startX", x, "startY", (int) (size.getHeight() * 0.75),
                        "endX", x, "endY", (int) (size.getHeight() * 0.35), "speed", 1500));
            }
        } finally {
            base.quitDriver();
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
        System.out.println("[SHIFT] login ok: " + login.isLoginSuccessful());
    }
}
