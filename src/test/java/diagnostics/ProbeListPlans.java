package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.ProductionPlanTestData;
import pageObject.insights.machines.ProductionPlanViewPage;
import testBase.BaseClass;

/**
 * Diagnostic — read-only: prints every open production plan on the automation machine (number, status, schedule,
 * duration), so plans saved by the night runs can be told apart and checked.
 *
 *   mvn test -Dtest=ProbeListPlans -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeListPlans {

    @Test
    public void listOpenPlans() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            LoginPage login = new LoginPage(driver);
            if (login.isOnboardingScreenDisplayed("Digitization")) { login.clickOnNextButton(); login.clickOnNextButton(); login.clickOnFinishButton(); }
            if (login.isLoginScreenVisible()) {
                login.switchToTestEnvIfNeeded();
                login.enterEmail("anilkumar.m@apms.ai");
                login.enterPassword("1234");
                login.clickLogin();
            }
            InsightsNavigationPage nav = new InsightsNavigationPage(driver);
            ProductionPlanViewPage view = new ProductionPlanViewPage(driver);
            new UserCreatePage(driver).clickOnProfileIcon();
            nav.clickInsightsTile("Machines");
            nav.openMachineCard(ProductionPlanTestData.MACHINE);
            view.clickCell("New");
            for (ProductionPlanViewPage.Card c : view.cards()) {
                System.out.println("[PL] " + c.number() + " | " + c.status() + " | " + c.schedule() + " | " + c.duration());
            }
            System.out.println("[PL] header " + view.listHeaderCount());
        } finally {
            base.quitDriver();
        }
    }
}
