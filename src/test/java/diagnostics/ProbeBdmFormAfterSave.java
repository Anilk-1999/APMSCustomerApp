package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.insights.maintenance.BdmCreatePage;
import testBase.BaseClass;

/**
 * Diagnostic — does a new BDM Request Form come back filled after a BDM was saved in the same session? Sanity runs of
 * 2026-11-04: "every field is shown" typed nothing yet its exit asked "Confirmation Alert", always after other
 * scenarios had saved BDMs; a fresh session never asked (ProbeBdmExitConfirmation). One BDM is saved on the
 * automation machine (test data, "AUTO BDM" Cause); the second form is only read and left.
 *
 *   mvn test -Dtest=ProbeBdmFormAfterSave -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeBdmFormAfterSave {

    @Test
    public void formAfterASave() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            BdmCreatePage page = new BdmCreatePage(driver);
            new utilities.AuthGate(driver).clearIfShowing(60);
            LoginPage login = new LoginPage(driver);
            if (login.isOnboardingScreenDisplayed("Digitization")) {
                login.clickOnNextButton(); login.clickOnNextButton(); login.clickOnFinishButton();
            }
            if (login.isLoginScreenVisible()) {
                login.switchToTestEnvIfNeeded();
                login.enterEmail("anilkumar.m@apms.ai");
                login.enterPassword("1234");
                login.clickLogin();
                login.isLoginSuccessful();
            }
            new pageObject.configurations.users.UserCreatePage(driver).clickOnProfileIcon();
            page.clickInsightsTile("Maintenance");
            page.isTrackerDisplayed();

            String cause = "AUTO BDM " + System.currentTimeMillis() % 100000000;
            page.createScheduleBdm(BdmCreatePage.AUTOMATION_MACHINE, "Anil Kumar M", "act grp 123", cause);
            System.out.println("[AFTER] saved " + cause);

            page.clickTrackerAdd();
            page.chooseRequestForm("Breakdown (BDM)");
            page.isBdmFormDisplayed();
            System.out.println("[AFTER] machine: " + page.machineDropdownText());
            for (String label : new String[] {"Reporting Date&Time *", "Schedule Date&Time *", "Duration *",
                    "Maintenance Stop Date & Time *", "Cause *", "Instructions"}) {
                System.out.println("[AFTER] " + label + " = '" + page.fieldText(label) + "'");
            }
            System.out.println("[AFTER] member listed: " + page.isListedOnForm("Anil Kumar M") + ", group listed: " + page.isListedOnForm("act grp 123"));
            page.clickFormBack();
            boolean asked = page.isConfirmationDisplayed();
            System.out.println("[AFTER] leaving the second form: Confirmation Alert " + (asked ? "ASKED" : "not asked"));
            if (asked) page.confirmYesExit();
        } finally {
            base.quitDriver();
        }
    }
}
