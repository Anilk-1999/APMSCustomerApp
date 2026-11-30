package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.insights.maintenance.BdmCreatePage;
import pageObject.insights.maintenance.BdmTestData;
import testBase.BaseClass;

/**
 * Diagnostic — the empty BDM Request Form asks "Confirmation Alert" once a record's View Form was opened (app defect,
 * ProbeBdmFormAfterStart). Does it keep asking after the alert was answered, and does an app restart clear it? Opens one
 * "AUTO BDM" record on the automation machine; nothing is typed or saved.
 *
 *   mvn test -Dtest=ProbeBdmAlertAfterRestart -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeBdmAlertAfterRestart {

    @Test
    public void doesARestartClearIt() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            BdmCreatePage page = new BdmCreatePage(driver);
            signIn(driver);
            toTracker(driver, page);

            String cause = BdmTestData.upcoming(page, BdmCreatePage.AUTOMATION_MACHINE);
            page.clickTrackerTile("Upcoming");
            page.openTab("Upcoming", "Breakdown (BDM)");
            page.openBdmCard(cause);
            page.clickViewBack();
            page.clickListBackIfShown();
            page.isTrackerDisplayed();

            leaveNewForm(page, "after the View Form");
            leaveNewForm(page, "once more, after answering the alert");

            long start = System.currentTimeMillis();
            driver.terminateApp(BaseClass.APP_PACKAGE);
            driver.activateApp(BaseClass.APP_PACKAGE);
            signIn(driver);
            toTracker(driver, page);
            System.out.println("[RESTART] app restart back to the tracker: " + (System.currentTimeMillis() - start) / 1000.0 + " s");

            leaveNewForm(page, "after an app restart");
        } finally {
            base.quitDriver();
        }
    }

    private static void signIn(AndroidDriver driver) {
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
    }

    private static void toTracker(AndroidDriver driver, BdmCreatePage page) {
        new pageObject.configurations.users.UserCreatePage(driver).clickOnProfileIcon();
        page.clickInsightsTile("Maintenance");
        if (!page.isTrackerDisplayed()) throw new IllegalStateException("no Maintenance Tracker");
    }

    private static void leaveNewForm(BdmCreatePage page, String when) {
        page.clickTrackerAdd();
        page.chooseRequestForm("Breakdown (BDM)");
        page.isBdmFormDisplayed();
        page.clickFormBack();
        boolean asked = page.isConfirmationDisplayed();
        System.out.println("[RESTART] leaving an empty new form " + when + ": Confirmation Alert " + (asked ? "ASKED" : "not asked"));
        if (asked) page.confirmYesExit();
        if (!page.isTrackerDisplayed()) throw new IllegalStateException("not back on the tracker " + when);
    }
}
