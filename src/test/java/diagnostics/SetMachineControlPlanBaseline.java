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
 * One-off — the user chose (2026-11-05) to put the automation machine's Control Plan back to its baseline: all five
 * checks on. Switches on only the checks that are off, saves, and prints every check's switch and summary after.
 *
 *   mvn test -Dtest=SetMachineControlPlanBaseline -Dudid=emulator-5554 -DdevicePin=1234
 */
public class SetMachineControlPlanBaseline {

    @Test
    public void allChecksOn() throws Exception {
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
            Map<String, Boolean> changed = new LinkedHashMap<>();
            for (String check : mcp.checks()) mcp.setMachineSwitch(check, true, changed);
            System.out.println("[MB] switched on: " + changed.keySet());
            if (changed.isEmpty()) mcp.leaveMachineControlPlan();
            else mcp.save();
            mcp.openMachineControlPlan();
            for (String check : mcp.checks()) {
                System.out.println("[MB] " + check + " on = " + mcp.machineSwitchOn(check) + " | " + mcp.machineSummary(check));
            }
            mcp.leaveMachineControlPlan();
        } finally {
            base.quitDriver();
        }
    }
}
