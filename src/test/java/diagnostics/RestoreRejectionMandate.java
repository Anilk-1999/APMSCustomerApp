package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.ProductionPlanMachineControlPlanPage;
import pageObject.insights.machines.ProductionPlanTestData;
import testBase.BaseClass;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * One-off repair — ProbeMachineCpToPlan (2026-11-05 16:5x) restored Rejection Entry's "Product Change" Mandate Entry to
 * off although it had been on ("7 of 7 events · 1 mandatory" before, "0 mandatory" after). Guard: acts only when the
 * summary reads "7 of 7 events · 0 mandatory" and only that one switch is changed; prints the summary after.
 *
 *   mvn test -Dtest=RestoreRejectionMandate -Dudid=emulator-5554 -DdevicePin=1234
 */
public class RestoreRejectionMandate {

    private static final String ID = "controlPlan_mandateToggle_REJ_product_change";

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
            ProductionPlanMachineControlPlanPage mcp = new ProductionPlanMachineControlPlanPage(driver);
            new InsightsNavigationPage(driver).openMachineView(ProductionPlanTestData.MACHINE);
            mcp.openMachineControlPlan();
            String before = mcp.machineSummary("Rejection Entry");
            System.out.println("[RM] before: " + before);
            if (!before.matches("7 of 7 events . 0 mandatory .*")) throw new IllegalStateException("Not the state this repair expects - nothing changed");
            mcp.openEvents("Rejection Entry");
            Map<String, Boolean> states = mcp.eventStates("Rejection Entry");
            if (!Boolean.FALSE.equals(states.get(ID))) throw new IllegalStateException("Product Change Mandate Entry is not off - nothing changed: " + states);
            Map<String, Boolean> want = new LinkedHashMap<>();
            want.put(ID, true);
            mcp.restoreEvents("Rejection Entry", want);
            mcp.closeEvents();
            System.out.println("[RM] after: " + mcp.machineSummary("Rejection Entry"));
            mcp.save();
        } finally {
            base.quitDriver();
        }
    }
}
