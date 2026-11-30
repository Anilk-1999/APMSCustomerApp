package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.rawmaterials.RawMaterialUpdatePage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.SwipeHelper;

/**
 * Does the UOM dropdown open on the EDIT popup?
 *
 * Three taps derived from its reported bounds opened nothing, and unlike the row delete icons
 * the tree never corrected itself — so those taps reach no part of the app. The page object now
 * measures the dialog's paint offset from its navy action bar and corrects the tap by it. This
 * proves whether that works before another full suite is spent finding out.
 *
 *   mvn -o test -Dtest=ProbeEditUomTap -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeEditUomTap {

    @Test
    public void doesTheDropdownOpenOnEdit() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Raw Materials");

            WebElement row = driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiSelector().resourceIdMatches(\"rawMaterialCard_item_.*\")"));
            System.out.println("[Uom] editing: " + row.getAttribute("content-desc").replace("\n", " | "));
            new SwipeHelper(driver).swipeRightToLeft(row);

            RawMaterialUpdatePage page = new RawMaterialUpdatePage(driver);
            page.clickRowEdit();
            System.out.println("[Uom] Edit form open: " + page.isEditFormDisplayed());

            // The screen first, before any lookup can fail and hide it.
            java.nio.file.Path shot = java.nio.file.Paths.get("target", "ids", "rawmat-edit-form.png");
            java.nio.file.Files.createDirectories(shot.getParent());
            java.nio.file.Files.write(shot,
                    ((org.openqa.selenium.TakesScreenshot) driver)
                            .getScreenshotAs(org.openqa.selenium.OutputType.BYTES));
            java.nio.file.Files.writeString(
                    java.nio.file.Paths.get("target", "ids", "rawmat-edit-form.xml"),
                    driver.getPageSource());
            System.out.println("[Uom] captured the Edit form");

            for (WebElement node : driver.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().descriptionContains(\"UOM\")"))) {
                System.out.println("[Uom] UOM node: desc=" + node.getAttribute("content-desc")
                        + "\" class=" + node.getAttribute("class")
                        + " enabled=" + node.getAttribute("enabled")
                        + " clickable=" + node.getAttribute("clickable")
                        + " bounds=" + node.getAttribute("bounds"));
            }

            int x = 360;
            int reported = 681;
            for (int dy : new int[] {0, 120, 229, -120, 60, 180}) {
                new utilities.ActionHelper(driver).tapAtRealistic(x, reported + dy);
                boolean opened = page.isUomSheetDisplayed();
                System.out.println("[Uom] tap at y=" + (reported + dy) + " -> opened: " + opened);
                if (opened) {
                    return;
                }
            }
            System.out.println("[Uom] nothing near the control opened it");
        } finally {
            base.quitDriver();
        }
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) {
            System.out.println("[Uom] already logged in");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[Uom] login: " + login.isLoginSuccessful());
    }
}
