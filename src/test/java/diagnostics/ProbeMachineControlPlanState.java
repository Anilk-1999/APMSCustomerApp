package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.ProductionPlanCreatePage;
import pageObject.insights.machines.ProductionPlanMachineControlPlanPage;
import pageObject.insights.machines.ProductionPlanTestData;
import pageObject.insights.machines.ProductionPlanViewPage;
import testBase.BaseClass;

/**
 * Diagnostic — read-only: the automation machine's whole Control Plan (each check's switch and summary, every
 * Rejection and Scrap event and Mandate Entry switch) and the reason and scrap counts a new plan for 10*10 Products
 * starts with. The plan form is never submitted.
 *
 *   mvn test -Dtest=ProbeMachineControlPlanState -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeMachineControlPlanState {

    @Test
    public void printState() throws Exception {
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
            ProductionPlanMachineControlPlanPage mcp = new ProductionPlanMachineControlPlanPage(driver);
            new InsightsNavigationPage(driver).openMachineView(ProductionPlanTestData.MACHINE);
            mcp.openMachineControlPlan();
            for (String check : mcp.checks()) {
                System.out.println("[MC] " + check + " on = " + mcp.machineSwitchOn(check) + " | " + mcp.machineSummary(check));
            }
            for (String check : new String[] {"Rejection Entry", "Scrap Entry"}) {
                mcp.openEvents(check);
                System.out.println("[MC] " + check + " events: " + mcp.eventStates(check));
                mcp.closeEvents();
            }
            mcp.leaveMachineControlPlan();

            ProductionPlanViewPage view = new ProductionPlanViewPage(driver);
            ProductionPlanCreatePage form = new ProductionPlanCreatePage(driver);
            view.ensureBelowLimit();
            view.clickSectionAdd();
            form.openProductSheet();
            form.tickProduct("10*10 Products");
            form.submitProductSheet();
            mcp.open("10*10 Products");
            for (String check : new String[] {"Rejection Entry", "Scrap Entry"}) {
                if (!mcp.listsCheck(check)) { System.out.println("[MC] new plan: no " + check); continue; }
                mcp.expand(check);
                System.out.println("[MC] new plan " + check + " count = " + mcp.reasonsCount(check));
            }
            mcp.returnToMachineView();
        } finally {
            base.quitDriver();
        }
    }
}
