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
 * Answers the three open Product Setup Type questions in ONE device trip.
 *
 *  1. countSubscribedProductSetupTypes() stays 0 even though rows are clearly added
 *     ("Delete multiple" failed with expected [-2], i.e. the before-count was 0). Is the count
 *     badge reading "0", or is the mcProdset_itemTile_* row locator finding nothing?
 *  2. "Submit ... bottom sheet without selecting any" leaves the picker up, so dismissSheetIfOpen
 *     does not close THIS picker. Is it a bottom sheet with a scrim above it at all, or a
 *     full-screen page with its own back/close control?
 *  3. Does the empty Submit close the picker by itself here (it does not for the shared sheet)?
 *
 *   mvn test -Dtest=ProbePsTypeScreenState -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbePsTypeScreenState {

    @Test
    public void countBadgeAndPickerShape() throws Exception {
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
            String name = page.createMachineWithLicense("Production");
            System.out.println("[PT] created " + name);

            page.searchRecord(name);
            page.longPressRecord(name);
            page.clickProductSetupTypeSubscriptionOption();
            System.out.println("[PT] screen: " + page.isProductSetupTypeSubscriptionViewDisplayed());
            screenState(driver, page, "EMPTY SCREEN, NOTHING ADDED");

            // ---- Q3: does an EMPTY submit close this picker? ----
            page.clickPSTypeAddButton();
            System.out.println("[PT] picker open: " + page.isSelectProductSetupTypeSheetDisplayed());
            pickerShape(driver, "picker open, nothing selected");
            page.clickSelectProductSetupTypeSubmit();
            System.out.println("[PT] after EMPTY submit, picker still open: "
                    + page.isSelectProductSetupTypeSheetDisplayed());
            page.dismissSheetIfOpen("Select Product Setup Type");
            System.out.println("[PT] after dismissSheetIfOpen, picker open: "
                    + page.isSelectProductSetupTypeSheetDisplayed());
            System.out.println("[PT] back on the Add screen: "
                    + page.isProductSetupTypeSubscriptionViewDisplayed());
            shoot(driver, "pt-after-empty-submit");

            // ---- Q1: add rows, then read every counting route ----
            if (!page.isSelectProductSetupTypeSheetDisplayed()) page.clickPSTypeAddButton();
            System.out.println("[PT] picker reopened: " + page.isSelectProductSetupTypeSheetDisplayed());
            int picked = page.selectMultipleProductSetupTypes(2);
            System.out.println("[PT] picked " + picked);
            page.clickSelectProductSetupTypeSubmit();
            screenState(driver, page, "AFTER ADDING " + picked);
            shoot(driver, "pt-after-adding");

            // The suite still fails this dismiss on a machine that ALREADY has subscriptions, and a
            // taller picker is the obvious difference: scrimYAboveSheet aims at half the sheet's top
            // edge, which only exists if the sheet leaves a strip of scrim above it.
            page.clickPSTypeAddButton();
            System.out.println("[PT] picker open again (machine now has " + picked + " rows): "
                    + page.isSelectProductSetupTypeSheetDisplayed());
            pickerShape(driver, "picker over a SUBSCRIBED screen");
            page.clickSelectProductSetupTypeSubmit();
            System.out.println("[PT] after EMPTY submit, picker open: "
                    + page.isSelectProductSetupTypeSheetDisplayed());
            page.dismissSheetIfOpen("Select Product Setup Type");
            System.out.println("[PT] after dismissSheetIfOpen, picker open: "
                    + page.isSelectProductSetupTypeSheetDisplayed());
            System.out.println("[PT] back on the Add screen: "
                    + page.isProductSetupTypeSubscriptionViewDisplayed());
            System.out.println("[PT] visibleMessages: " + page.visibleMessages());
            shoot(driver, "pt-subscribed-after-dismiss");
        } finally {
            base.quitDriver();
        }
    }

    private void screenState(AndroidDriver driver, MachineCreatePage page, String when) {
        System.out.println();
        System.out.println("[PT] ===== " + when + " =====");
        System.out.println("[PT] countSubscribedProductSetupTypes() = " + page.countSubscribedProductSetupTypes());
        System.out.println("[PT] hasProductSetupTypesInSubscription() = " + page.hasProductSetupTypesInSubscription());
        count(driver, "mcProdset_itemTile_.*");
        count(driver, "mcProdset_removeBtn_.*");
        System.out.println("[PT] --- every digits-only View after the heading (the badge candidates) ---");
        for (WebElement e : driver.findElements(AppiumBy.xpath(
                "//android.view.View[@content-desc='Add Product Setup Type']/following-sibling::android.view.View"))) {
            try {
                System.out.println("[PT]   sibling desc=[" + e.getAttribute("content-desc") + "]");
            } catch (Exception stale) { /* skip */ }
        }
        System.out.println("[PT] visibleMessages: " + page.visibleMessages());
    }

    private void pickerShape(AndroidDriver driver, String when) {
        System.out.println("[PT] --- picker shape (" + when + ") ---");
        org.openqa.selenium.Dimension size = driver.manage().window().getSize();
        System.out.println("[PT] screen " + size.getWidth() + "x" + size.getHeight());
        for (String sel : new String[]{
                "new UiSelector().description(\"Dismiss\")",
                "new UiSelector().description(\"Scrim\")",
                "new UiSelector().descriptionStartsWith(\"Select Product Setup Type\")",
                "new UiSelector().resourceId(\"mcProdSetupList_submitBtn\")",
                "new UiSelector().resourceId(\"mcProdset_backBtn\")"}) {
            java.util.List<WebElement> found = driver.findElements(AppiumBy.androidUIAutomator(sel));
            System.out.println("[PT]   " + found.size() + "  <- " + sel);
            for (WebElement e : found) {
                try {
                    org.openqa.selenium.Rectangle r = e.getRect();
                    System.out.println("[PT]        x=" + r.getX() + " y=" + r.getY()
                            + " w=" + r.getWidth() + " h=" + r.getHeight());
                } catch (Exception stale) { /* skip */ }
            }
        }
    }

    private void count(AndroidDriver driver, String idRegex) {
        int n = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"" + idRegex + "\")")).size();
        System.out.println("[PT] " + n + "  <- " + idRegex);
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
        System.out.println("[PT] login ok: " + login.isLoginSuccessful());
    }
}
