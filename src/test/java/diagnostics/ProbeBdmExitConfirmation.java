package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.insights.maintenance.BdmCreatePage;
import testBase.BaseClass;
import utilities.ElementUtils;
import utilities.Locators;

import java.util.Map;

/**
 * Diagnostic — when does leaving an untouched BDM Request Form ask "Confirmation Alert"? Sanity confirmation of
 * 2026-11-04: "Open the BDM Request Form - every field is shown" typed nothing and still got the alert. Three exits:
 * straight away, after gutter drags to the bottom, after the scenario's field reads. Nothing is typed or saved.
 *
 *   mvn test -Dtest=ProbeBdmExitConfirmation -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeBdmExitConfirmation {

    @Test
    public void whenDoesLeavingAsk() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            ElementUtils wait = new ElementUtils(driver);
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

            for (String how : new String[] {"straight away", "after gutter drags to the bottom", "after the field reads"}) {
                page.clickTrackerAdd();
                page.chooseRequestForm("Breakdown (BDM)");
                page.isBdmFormDisplayed();
                if (how.startsWith("after gutter")) {
                    for (int i = 0; i < 8; i++) {
                        driver.executeScript("mobile: dragGesture", Map.of("startX", 12, "startY", 1120, "endX", 12, "endY", 560, "speed", 1200));
                    }
                } else if (how.startsWith("after the field")) {
                    for (String label : new String[] {"Reporting Date&Time *", "Schedule Date&Time *", "Duration *",
                            "Maintenance Stop Date & Time *", "Cause *", "Instructions"}) {
                        page.isFieldVisible(label);
                    }
                    page.imageCounter();
                    page.isSubmitVisible();
                }
                page.clickFormBack();
                boolean asked = page.isConfirmationDisplayed();
                System.out.println("[EXIT] leaving " + how + ": Confirmation Alert " + (asked ? "ASKED" : "not asked"));
                if (asked) page.confirmYesExit();
                if (!page.isTrackerDisplayed()) throw new IllegalStateException("not back on the tracker after: " + how);
                wait.waitForPresence(Locators.id("maintenanceAnalysis_addBtn"), 5);
            }
        } finally {
            base.quitDriver();
        }
    }
}
