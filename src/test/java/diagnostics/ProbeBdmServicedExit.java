package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.insights.maintenance.BdmCreatePage;
import testBase.BaseClass;

/**
 * Diagnostic — does leaving a BDM Request Form switched to Serviced ask "Confirmation Alert" because the form fills
 * something in by itself? Full run of 2026-11-07 (qa.61): leaving after "Serviced" asked, leaving the default Schedule
 * form and leaving after Serviced > Schedule did not. Prints every field each time; nothing is typed or saved.
 *
 *   mvn test -Dtest=ProbeBdmServicedExit -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeBdmServicedExit {

    private static final String[] SCHEDULE = {"Reporting Date&Time *", "Schedule Date&Time *", "Duration *",
            "Maintenance Stop Date & Time *", "Cause *", "Instructions"};
    private static final String[] SERVICED = {"Reporting Date&Time *", "Start Date&Time *", "End Date&Time *", "Cause *",
            "Instructions", "Remarks", "Corrective Measure"};

    @Test
    public void doesServicedFillItselfIn() throws Exception {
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

            for (String how : new String[] {"Schedule, untouched", "switched to Serviced", "Serviced, then back to Schedule"}) {
                page.clickTrackerAdd();
                page.chooseRequestForm("Breakdown (BDM)");
                page.isBdmFormDisplayed();
                if (!how.startsWith("Schedule")) page.selectMode("Serviced");
                if (how.endsWith("back to Schedule")) page.selectMode("Schedule");
                boolean serviced = how.equals("switched to Serviced");
                System.out.println("[SVX] " + how + ": machine '" + page.machineDropdownText() + "'");
                for (String label : serviced ? SERVICED : SCHEDULE) {
                    System.out.println("[SVX] " + how + ": " + label + " = '" + page.fieldText(label) + "'");
                }
                page.clickFormBack();
                boolean asked = page.isConfirmationDisplayed();
                System.out.println("[SVX] leaving " + how + ": Confirmation Alert " + (asked ? "ASKED" : "not asked"));
                if (asked) page.confirmYesExit();
                if (!page.isTrackerDisplayed()) throw new IllegalStateException("not back on the tracker after: " + how);
            }
        } finally {
            base.quitDriver();
        }
    }

    /** Serviced End one hour before its Start (both today, the calendars offer no later day): which error does each field show? */
    @Test
    public void servicedEndBeforeStart() throws Exception {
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
            page.clickTrackerAdd();
            page.chooseRequestForm("Breakdown (BDM)");
            page.isBdmFormDisplayed();
            page.selectMode("Serviced");
            page.selectMachine("automation testing monitor machine");
            java.time.LocalDate today = java.time.LocalDate.now();
            for (String label : new String[] {"Start Date&Time *", "End Date&Time *"}) {
                page.openPickerOf(label);
                System.out.println("[SVE] " + label + " calendar: yesterday " + page.isDayEnabled(today.minusDays(1)) + ", today "
                        + page.isDayEnabled(today) + ", tomorrow " + page.isDayEnabled(today.plusDays(1)));
                page.cancelCalendar();
            }
            java.time.LocalDateTime start = pageObject.insights.maintenance.BdmTestData.earlierToday();
            page.pickDateTimeOf("Start Date&Time *", start);
            page.pickDateTimeOf("End Date&Time *", start.minusHours(1));
            System.out.println("[SVE] before Submit: Start '" + page.fieldText("Start Date&Time *") + "' error '" + page.fieldErrorOnScreen("Start Date&Time *")
                    + "' | End '" + page.fieldText("End Date&Time *") + "' error '" + page.fieldErrorOnScreen("End Date&Time *") + "'");
            page.clickSubmit();
            System.out.println("[SVE] after Submit: Start '" + page.fieldText("Start Date&Time *") + "' error '" + page.fieldErrorOnScreen("Start Date&Time *")
                    + "' | End '" + page.fieldText("End Date&Time *") + "' error '" + page.fieldErrorOnScreen("End Date&Time *") + "'");
            System.out.println("[SVE] on screen: " + page.visibleMessages());
            page.clickFormBack();
            if (page.isConfirmationDisplayed()) page.confirmYesExit();
            page.isTrackerDisplayed();
        } finally {
            base.quitDriver();
        }
    }
}
