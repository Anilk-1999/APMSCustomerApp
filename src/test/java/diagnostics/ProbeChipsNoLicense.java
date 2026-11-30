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
 * Dumps what the Add New Machine form holds after shifts are chosen but BEFORE a licence is.
 *
 * The scenarios now add shifts first, and in that order the run selects four tiles, submits the
 * sheet, and then reads zero chips — while the same code read chips fine when a licence had been
 * chosen first. So either the chips are not drawn on a licence-less form, or they are drawn with
 * a different class/description than the "Button whose description contains ' To '" locator
 * expects. This prints every node in the form so the answer is read, not guessed.
 *
 *   mvn test -Dtest=ProbeChipsNoLicense -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeChipsNoLicense {

    @Test
    public void dumpChips() throws Exception {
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
            System.out.println("[CHIP] add screen: " + page.isAddScreenDisplayed());
            page.enterMachineName(utilities.DataGenerator.randomMachineName());

            page.clickAddShiftButton();
            System.out.println("[CHIP] sheet open: " + page.isSelectShiftsSheetDisplayed());
            dump(driver, "SHEET OPEN");

            page.selectShifts(2);
            page.submitShiftSheet();
            System.out.println("[CHIP] sheet closed: " + !page.isSelectShiftsSheetDisplayed());
            dump(driver, "AFTER SHEET SUBMIT, NO LICENCE");

            page.selectLicenseType("Maintenance");
            dump(driver, "AFTER MAINTENANCE LICENCE");
        } finally {
            base.quitDriver();
        }
    }

    private void dump(AndroidDriver driver, String what) {
        System.out.println();
        System.out.println("[CHIP] ===== " + what + " =====");
        for (WebElement e : driver.findElements(AppiumBy.xpath("//*"))) {
            try {
                String id  = String.valueOf(e.getAttribute("resource-id"));
                String cls = String.valueOf(e.getAttribute("class"));
                String cd  = String.valueOf(e.getAttribute("content-desc"));
                if ("null".equals(id) && "null".equals(cd)) continue;
                System.out.println("[CHIP]   " + cls + " | id=" + id + " | desc="
                        + cd.replace(System.lineSeparator(), " / "));
            } catch (Exception stale) { /* skip */ }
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
        System.out.println("[CHIP] login ok: " + login.isLoginSuccessful());
    }
}
