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
 * Answers which Action Menus subscriptions a PRODUCTION machine exposes with "Machine Operated By
 * Team" ON versus OFF.
 *
 * The existing machines on the list only showed the two extremes — a team-operated production
 * machine (Operator Team / Reason / Product Setup Type, no User) and non-production machines
 * (User / Shift, no Reason). The User Subscription suite needs to know which machine to create.
 *
 *   mvn test -Dtest=InspectTeamVsUserMachine -Dudid=emulator-5554 -DdevicePin=1234
 */
public class InspectTeamVsUserMachine {

    private static final By SHEET = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"Action Menus\")");
    private static final By OPTIONS = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\"confBottomSheet_.*\")");
    private static final By SCRIM = AppiumBy.accessibilityId("Scrim");

    @Test
    public void compareTeamAndUserMachines() throws Exception {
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
            for (boolean team : List.of(false)) {
                String name = createProductionMachine(page, team);
                System.out.println();
                System.out.println("[TU] ===== Machine Operated By Team = " + team
                        + "  (" + name + ") =====");
                page.searchRecord(name);
                page.longPressRecord(name);
                if (!page.isActionMenusBottomSheetDisplayed()) {
                    System.out.println("[TU]   Action Menus did not open");
                    continue;
                }
                printOptions(driver);
                closeSheet(driver);
                page.ensureModuleListReady();
            }
        } finally {
            base.quitDriver();
        }
    }

    private String createProductionMachine(MachineCreatePage page, boolean operatedByTeam) {
        String name = utilities.DataGenerator.randomMachineName();
        page.ensureModuleListReady();
        page.clickAddButton();
        if (!page.isAddScreenDisplayed()) {
            page.ensureModuleListReady();
            page.clickAddButton();
            page.isAddScreenDisplayed();
        }
        page.enterMachineName(name);
        page.selectLicenseType("Production");
        page.setFormSetting("Machine Operated By Team", operatedByTeam);
        page.addNonOverlappingShifts(2);
        page.clickSubmitButton();
        page.waitForReturnToList(20);
        return name;
    }

    private void printOptions(AndroidDriver driver) {
        for (WebElement e : driver.findElements(OPTIONS)) {
            try {
                System.out.printf("[TU]   %-34s id=%s%n",
                        str(e.getAttribute("content-desc")).replace("\n", " / "),
                        str(e.getAttribute("resource-id")));
            } catch (Exception stale) { /* skip */ }
        }
    }

    private void closeSheet(AndroidDriver driver) {
        List<WebElement> scrim = driver.findElements(SCRIM);
        if (!scrim.isEmpty()) {
            try { scrim.get(0).click(); } catch (Exception ignored) { /* fall through */ }
        }
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(6))
                    .pollingEvery(Duration.ofMillis(300))
                    .until(d -> d.findElements(SHEET).isEmpty());
        } catch (Exception stillThere) {
            System.out.println("[TU]   Action Menus stayed open");
        }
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
        System.out.println("[TU] login ok: " + login.isLoginSuccessful());
    }
}
