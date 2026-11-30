package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.insights.maintenance.BdmCreatePage;
import testBase.BaseClass;
import utilities.ElementUtils;
import utilities.Locators;

/**
 * Diagnostic — when does leaving the qa.61 BDM Request Form ask "Confirmation Alert"? Full run of 2026-11-07: a typed
 * Cause left WITHOUT asking, a refused Submit (dates, member, activity entered) neither asked nor left on one tap.
 * Each case taps the back arrow once, records what happened within 3 s, taps once more if the form is still there,
 * and records again. Nothing is saved: the one Submit has a Schedule time before Reporting, which the app refuses.
 *
 *   mvn test -Dtest=ProbeBdmExitRules -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeBdmExitRules {

    private static final String MACHINE = "Quick QA APMS Production Machine";

    @Test
    public void whenDoesTheFormAsk() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            BdmCreatePage page = new BdmCreatePage(driver);
            ElementUtils wait = new ElementUtils(driver);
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

            utilities.ActionHelper action = new utilities.ActionHelper(driver);
            for (String how : new String[] {"Cause typed", "machine chosen", "member added", "everything entered, Submit refused"}) {
                page.clickTrackerAdd();
                page.chooseRequestForm("Breakdown (BDM)");
                page.isBdmFormDisplayed();
                switch (how) {
                    case "Cause typed" -> page.typeInField("Cause *", "Probe cause");
                    case "machine chosen" -> page.selectMachine(MACHINE);
                    case "member added" -> page.addMember("Anil Kumar M");
                    default -> {
                        page.selectMachine(MACHINE);
                        page.setDateTimeOnScreen("Reporting Date&Time *", java.time.LocalDate.now());
                        page.setTodayOneHourBefore("Schedule Date&Time *", "Reporting Date&Time *");
                        page.typeInField("Cause *", "Probe cause");
                        page.addMember("Anil Kumar M");
                        page.clickSubmit();
                        System.out.println("[EXR] " + how + ": after Submit on screen: " + page.visibleMessages());
                    }
                }
                System.out.println("[EXR] " + how + ": Cause holds '" + page.fieldText("Cause *") + "', machine '" + page.machineDropdownText() + "'");
                for (int tap = 1; tap <= 2; tap++) {
                    action.tapElementRealistic(wait.waitForFirst(Locators.id("newRequestForm_backBtn"), 5));
                    boolean asked = wait.waitForPresence(Locators.description("Confirmation Alert"), 3);
                    boolean formGone = !wait.isPresent(Locators.description("BDM Request Form"));
                    System.out.println("[EXR] " + how + ", back tap " + tap + ": " + (asked ? "ASKED" : formGone ? "left without asking" : "nothing happened"));
                    if (asked) { page.confirmYesExit(); break; }
                    if (formGone) break;
                }
                if (!page.isTrackerDisplayed()) throw new IllegalStateException("not back on the tracker after: " + how);
            }
        } finally {
            base.quitDriver();
        }
    }
}
