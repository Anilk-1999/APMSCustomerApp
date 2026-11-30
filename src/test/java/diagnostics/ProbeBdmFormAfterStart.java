package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.insights.maintenance.BdmCompletionPage;
import pageObject.insights.maintenance.BdmCreatePage;
import pageObject.insights.maintenance.BdmTestData;
import testBase.BaseClass;

/**
 * Diagnostic — what makes an untouched BDM Request Form ask "Confirmation Alert" on the way out? Speed sanity of
 * 2026-11-04: both form-exit scenarios got the alert when the Creation feature ran after the Completion feature; alone
 * they never do. Leaves a new form three times: first thing, after a BDM View Form visit, after a Start screen visit,
 * and reads what the new form holds each time. Nothing is typed or saved; the Upcoming record opened is an "AUTO BDM"
 * one on the automation machine (BdmTestData.upcoming).
 *
 *   mvn test -Dtest=ProbeBdmFormAfterStart -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeBdmFormAfterStart {

    @Test
    public void whatMakesTheFormAsk() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            BdmCompletionPage page = new BdmCompletionPage(driver);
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

            leaveNewForm(page, "first thing");

            String cause = BdmTestData.upcoming(page, BdmCreatePage.AUTOMATION_MACHINE);
            System.out.println("[START] record: " + cause);
            openRecord(page, cause);
            page.clickViewBack();
            backToTracker(page);
            leaveNewForm(page, "after a View Form visit");

            openRecord(page, cause);
            page.clickViewFormStart();
            System.out.println("[START] Start screen open: " + page.isViewDisplayed("Breakdown Maintenance(BDM)"));
            page.clickStartBack();
            System.out.println("[START] leaving the Start screen asked: " + page.isConfirmationDisplayed());
            if (page.isConfirmationDisplayed()) page.confirmYesExit();
            System.out.println("[START] back on the View Form: " + page.isViewFormStartShown());
            if (page.isViewFormStartShown()) page.clickViewBack();
            backToTracker(page);
            leaveNewForm(page, "after a Start screen visit");
        } finally {
            base.quitDriver();
        }
    }

    private static void openRecord(BdmCompletionPage page, String cause) {
        page.clickTrackerTile("Upcoming");
        page.openTab("Upcoming", "Breakdown (BDM)");
        page.openBdmCard(cause);
        System.out.println("[START] View Form open: " + page.isViewFormStartShown());
    }

    private static void backToTracker(BdmCompletionPage page) {
        page.clickListBackIfShown();
        if (!page.isTrackerDisplayed()) throw new IllegalStateException("not back on the tracker");
    }

    private static void leaveNewForm(BdmCompletionPage page, String when) {
        page.clickTrackerAdd();
        page.chooseRequestForm("Breakdown (BDM)");
        page.isBdmFormDisplayed();
        System.out.println("[START] " + when + ": machine '" + page.machineDropdownText() + "', member listed "
                + page.isListedOnForm(BdmTestData.MEMBER) + ", group listed " + page.isListedOnForm(BdmTestData.ACTIVITY_GROUP)
                + ", Cause '" + page.fieldText("Cause *") + "'");
        page.clickFormBack();
        boolean asked = page.isConfirmationDisplayed();
        System.out.println("[START] leaving the new form " + when + ": Confirmation Alert " + (asked ? "ASKED" : "not asked"));
        if (asked) page.confirmYesExit();
        if (!page.isTrackerDisplayed()) throw new IllegalStateException("not back on the tracker after the form " + when);
    }
}
