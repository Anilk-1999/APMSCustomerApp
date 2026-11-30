package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.users.UserCreatePage;
import pageObject.configurations.login.LoginPage;
import testBase.BaseClass;
import org.openqa.selenium.By;
import utilities.Locators;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Diagnostic — captures the Activity Groups screens the generic inspector could not reach.
 *
 * The generic tool opens rows by the Activities id pattern (activityWidget_item_0); Activity
 * Groups names its rows actGrp_row_<recordId>, so View/Edit were never opened and those dumps
 * only contained the list. This walks the module with its own ids.
 *
 *   mvn test -Dtest=InspectActivityGroupIds -Dudid=emulator-5554 -DdevicePin=1234
 */
public class InspectActivityGroupIds {

    private static final Path OUT = Paths.get("target", "ids");

    private static final By ADD_BTN        = Locators.id("activityGroup_addBtn");
    private static final By ADD_ACTIVITY   = Locators.id("addForms_addActivityBtn");
    private static final By POPUP_CLOSE    = Locators.POPUP_CLOSE;
    private static final By ROW_ANY        = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\".*actGrp_row_.*\")");
    private static final By SHEET_TILES    = Locators.idStartingWith("actGrpBottomList_activityTile");
    private static final By SHEET_SUBMIT   = Locators.id("actGrpBottomList_submitBtn");

    @Test
    public void dumpActivityGroupScreens() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.createDirectories(OUT);
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Activity Groups");
            System.out.println("[AG] on Activity Groups list");

            // Add popup -> Activity Checklist "+" -> Select Activities bottom sheet
            click(driver, ADD_BTN, "Add");
            dump(driver, "ag-add-popup");
            click(driver, ADD_ACTIVITY, "Activity Checklist +");
            dump(driver, "ag-select-activities-sheet");
            report(driver, "select-activities sheet");

            // Select two activities and submit the sheet, so the popup renders a POPULATED
            // Activity Checklist — the delete icons only exist in that state, and their ids are
            // what the page object needs (the old generic ImageView xpath also matched the system
            // navigation bar).
            List<WebElement> tiles = driver.findElements(SHEET_TILES);
            System.out.println("[AG] sheet tiles: " + tiles.size());
            for (int i = 0; i < Math.min(2, tiles.size()); i++) tiles.get(i).click();
            click(driver, SHEET_SUBMIT, "sheet Submit");
            dump(driver, "ag-add-popup-with-checklist");
            report(driver, "add popup WITH checklist items");
            listClickables(driver, "add popup WITH checklist items");

            click(driver, POPUP_CLOSE, "close Add popup");

            // View popup — open the first real row by its own id pattern
            List<WebElement> rows = driver.findElements(ROW_ANY);
            System.out.println("[AG] rows found: " + rows.size());
            if (!rows.isEmpty()) {
                rows.get(0).click();
                dump(driver, "ag-view-popup");
                report(driver, "view popup");
            }
        } finally {
            base.quitDriver();
        }
    }

    private void click(AndroidDriver driver, By locator, String what) {
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(15))
                    .pollingEvery(java.time.Duration.ofMillis(400))
                    .until(d -> d.findElements(locator).isEmpty() ? null : d.findElements(locator).get(0))
                    .click();
            System.out.println("[AG] clicked " + what);
        } catch (Exception e) {
            System.out.println("[AG] could not click " + what + ": " + e.getMessage());
        }
    }

    private void report(AndroidDriver driver, String tag) {
        System.out.println("[AG] --- ids on " + tag + " ---");
        for (WebElement e : driver.findElements(AppiumBy.xpath("//*[string-length(@resource-id)>0]"))) {
            try {
                String id = e.getAttribute("resource-id");
                if (id != null && !id.startsWith("android:") && !id.startsWith("com.android")) {
                    System.out.println("[AG]    " + id + "   class=" + e.getAttribute("className"));
                }
            } catch (Exception ignored) { /* stale */ }
        }
    }

    /** Every clickable node with its class, id and bounds — exposes which window each belongs to. */
    private void listClickables(AndroidDriver driver, String tag) {
        System.out.println("[AG] --- clickable nodes on " + tag + " ---");
        for (WebElement e : driver.findElements(AppiumBy.xpath("//*[@clickable='true']"))) {
            try {
                System.out.println("[AG]    class=" + e.getAttribute("className")
                        + " id=" + e.getAttribute("resource-id")
                        + " desc=" + e.getAttribute("contentDescription")
                        + " bounds=" + e.getAttribute("bounds"));
            } catch (Exception ignored) { /* stale */ }
        }
    }

    private void dump(AndroidDriver driver, String tag) throws Exception {
        Path f = OUT.resolve(tag + ".xml");
        Files.writeString(f, driver.getPageSource());
        System.out.println("[AG] wrote " + f);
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
        System.out.println("[AG] login ok: " + login.isLoginSuccessful());
    }
}
