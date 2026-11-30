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
 * Which ids does the "Select Product Setup Type" picker actually carry?
 *
 * MachineCreatePage contradicts itself about this. The shared-sheet comment block claims all four
 * pickers were verified identical (machineSubsList_*), while PSTYPE_SHEET_ROWS/SUBMIT/SEARCH
 * declare mcProdSetupList_* ids "unlike the shared sheet" — and those constants are referenced
 * nowhere, so the PSType wrappers delegate to the shared machineSubsList_* helpers. If the
 * picker really uses mcProdSetupList_*, selectOneInSheet matches nothing, which is exactly the
 * observed "No product setup types in list after adding".
 *
 *   mvn test -Dtest=ProbePsTypePicker -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbePsTypePicker {

    @Test
    public void whichIdsDoesThePickerCarry() throws Exception {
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
            System.out.println("[PS] created " + name);

            page.searchRecord(name);
            page.longPressRecord(name);
            System.out.println("[PS] action menus: " + page.isActionMenusBottomSheetDisplayed());
            page.clickProductSetupTypeSubscriptionOption();
            System.out.println("[PS] screen: " + page.isProductSetupTypeSubscriptionViewDisplayed());

            page.clickPSTypeAddButton();
            System.out.println("[PS] picker open (shared-title check): "
                    + page.isSelectProductSetupTypeSheetDisplayed());

            count(driver, "machineSubsList_itemTile_.*");
            count(driver, "machineSubsList_submitBtn");
            count(driver, "machineSubsList_selectAllBtn");
            count(driver, "mcProdSetupList_itemTile_.*");
            count(driver, "mcProdSetupList_submitBtn");
            count(driver, "mcProdSetupList_selectAllBtn");

            System.out.println();
            System.out.println("[PS] ===== EVERY id ON SCREEN WITH THE PICKER OPEN =====");
            for (WebElement e : driver.findElements(AppiumBy.xpath("//*[string-length(@resource-id)>0]"))) {
                try {
                    System.out.println("[PS]   " + e.getAttribute("resource-id")
                            + "   [" + e.getAttribute("class") + "]  desc="
                            + String.valueOf(e.getAttribute("content-desc"))
                                    .replace(System.lineSeparator(), " / "));
                } catch (Exception stale) { /* skip */ }
            }
        } finally {
            base.quitDriver();
        }
    }

    private void count(AndroidDriver driver, String idRegex) {
        int n = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"" + idRegex + "\")")).size();
        System.out.println("[PS] " + n + "  <- " + idRegex);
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
        System.out.println("[PS] login ok: " + login.isLoginSuccessful());
    }
}
