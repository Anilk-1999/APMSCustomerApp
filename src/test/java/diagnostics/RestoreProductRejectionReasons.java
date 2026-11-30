package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.ProductionPlanControlPlanPage;
import pageObject.insights.machines.ProductionPlanCreatePage;
import pageObject.insights.machines.ProductionPlanTestData;
import pageObject.insights.machines.ProductionPlanViewPage;
import testBase.BaseClass;

import java.util.List;

/**
 * One-off repair — puts the rejection reasons of 10*10 Products back to the user's configuration (#RJRA0002 only).
 * "Adding a second rejection reason in a plan" (2026-11-05 06:32) added #RJRA0007 through a plan's Rejection
 * Subscription popup, and that popup writes the product's own subscription (productToRejectionSubs_*). Guard: it
 * removes #RJRA0007 only when the popup lists exactly #RJRA0002 and #RJRA0007. The plan form is left without Submit.
 *
 *   mvn test -Dtest=RestoreProductRejectionReasons -Dudid=emulator-5554 -DdevicePin=1234
 */
public class RestoreProductRejectionReasons {

    @Test
    public void restore() throws Exception {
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
            ProductionPlanCreatePage form = new ProductionPlanCreatePage(driver);
            ProductionPlanControlPlanPage plan = new ProductionPlanControlPlanPage(driver);
            new UserCreatePage(driver).clickOnProfileIcon();
            nav.clickInsightsTile("Machines");
            nav.openMachineCard(ProductionPlanTestData.MACHINE);
            view.ensureBelowLimit();
            view.clickSectionAdd();
            form.openProductSheet();
            form.tickProduct("10*10 Products");
            form.submitProductSheet();
            plan.open("10*10 Products");
            plan.expand("Rejection Entry");
            plan.openReasons("Rejection Entry");
            List<String> rows = plan.popupRowCodes();
            System.out.println("[RR] before: " + rows);
            if (rows.size() != 2 || !rows.contains("#RJRA0002") || !rows.contains("#RJRA0007")) {
                throw new IllegalStateException("Not the state this repair expects - nothing changed. Rows: " + rows);
            }
            plan.removePopupRow("#RJRA0007");
            System.out.println("[RR] after removing: " + plan.popupRowCodes());
            plan.submitPopup();
            plan.openReasons("Rejection Entry");
            System.out.println("[RR] reopened: " + plan.popupRowCodes());
            plan.closePopup();
            plan.leaveToDashboard();

            new UserCreatePage(driver).clickOnProfileIcon();
            nav.clickInsightsTile("Machines");
            nav.openMachineCard(ProductionPlanTestData.MACHINE);
            view.clickSectionAdd();
            form.openProductSheet();
            form.tickProduct("10*10 Products");
            form.submitProductSheet();
            plan.open("10*10 Products");
            plan.expand("Rejection Entry");
            System.out.println("[RR] a fresh plan now starts with " + plan.reasonsCount("Rejection Entry") + " rejection reason(s)");
            plan.leaveToDashboard();
        } finally {
            base.quitDriver();
        }
    }
}
