package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.insights.maintenance.BdmCreatePage;
import testBase.BaseClass;
import utilities.ScreenSnapshot;

import java.util.Map;

/**
 * Diagnostic — how does the qa.61 BDM Request Form list a custom activity? Full run of 2026-11-07: after "Submit" in
 * the custom activity dialog the form did not show the name in any content-desc. Adds one, sweeps the form and prints
 * every node that carries the name (class, id, desc, text, hint), then leaves with "Yes, Exit" - nothing is saved.
 *
 *   mvn test -Dtest=ProbeBdmCustomActivityRow -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeBdmCustomActivityRow {

    private static final String NAME = "Probe custom activity";

    @Test
    public void howIsACustomActivityListed() throws Exception {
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

            page.addCustomActivity(NAME);
            System.out.println("[CAR] dialog still open after Submit: " + page.isPopupDisplayed("Custom Activity"));
            for (int drag = 0; drag <= 10; drag++) {
                for (ScreenSnapshot.Node n : ScreenSnapshot.read(driver)) {
                    if ((n.desc() + "|" + n.text() + "|" + n.hint()).contains("Probe custom") || n.id().contains("ustom")) {
                        System.out.println("[CAR] drag " + drag + ": " + n.cls() + " id=" + n.id() + " desc='" + n.desc().replace('\n', '/')
                                + "' text='" + n.text() + "' hint='" + n.hint() + "' top=" + n.top());
                    }
                }
                driver.executeScript("mobile: dragGesture", Map.of("startX", 12, "startY", 1120, "endX", 12, "endY", 640, "speed", 1200));
            }
            page.clickFormBack();
            if (page.isConfirmationDisplayed()) page.confirmYesExit();
            page.isTrackerDisplayed();
        } finally {
            base.quitDriver();
        }
    }
}
