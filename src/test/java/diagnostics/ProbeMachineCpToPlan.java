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

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Diagnostic — how the machine's Control Plan reaches a new plan. CHANGES the automation machine's Control Plan and
 * restores every switch it changed in a finally block (ProductionPlanMachineControlPlanPage.restore), printing the
 * states before and after. (A) every check off; (B) Rejection Entry on with no events; (C) every Rejection event on
 * and mandatory. After each, a new plan form (never submitted) shows its product card and Control Plan
 * (target/ids/production-plan/mcp-*.xml).
 *
 *   mvn test -Dtest=ProbeMachineCpToPlan -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeMachineCpToPlan {

    private static final Pattern DESC = Pattern.compile("content-desc=\"([^\"]+)\"[^>]*resource-id=\"([^\"]*)\"");

    private AndroidDriver driver;

    @Test
    public void machineConfigToPlan() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        Map<String, Boolean> record = new LinkedHashMap<>();
        ProductionPlanMachineControlPlanPage mcp = null;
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
            mcp = new ProductionPlanMachineControlPlanPage(driver);
            new InsightsNavigationPage(driver).openMachineView(ProductionPlanTestData.MACHINE);

            mcp.openMachineControlPlan();
            states(mcp, "start");
            mcp.openEvents("Rejection Entry");
            System.out.println("[MP] Rejection events at the start: " + mcp.eventStates("Rejection Entry"));
            mcp.closeEvents();

            for (String check : mcp.checks()) mcp.setMachineSwitch(check, false, record);
            dump("mcp-all-off-machine");
            mcp.save();
            planDump("mcp-all-off");

            mcp.openMachineControlPlan();
            mcp.setMachineSwitch("Rejection Entry", true, record);
            mcp.openEvents("Rejection Entry");
            mcp.setAllEvents("Rejection Entry", false, null, record);
            dump("mcp-rej-no-events-popup");
            mcp.closeEvents();
            System.out.println("[MP] Rejection summary with no events: " + mcp.machineSummary("Rejection Entry"));
            mcp.save();
            planDump("mcp-rej-no-events");

            mcp.openMachineControlPlan();
            mcp.openEvents("Rejection Entry");
            mcp.setAllEvents("Rejection Entry", true, true, record);
            System.out.println("[MP] Rejection events all on + mandatory: " + mcp.eventStates("Rejection Entry"));
            mcp.closeEvents();
            System.out.println("[MP] Rejection summary all mandatory: " + mcp.machineSummary("Rejection Entry"));
            mcp.save();
            planDump("mcp-rej-mandatory");
        } finally {
            try {
                if (mcp != null && !record.isEmpty()) {
                    System.out.println("[MP] restoring " + record);
                    mcp.restore(record);
                    mcp.openMachineControlPlan();
                    states(mcp, "after restore");
                    mcp.openEvents("Rejection Entry");
                    System.out.println("[MP] Rejection events after restore: " + mcp.eventStates("Rejection Entry"));
                    mcp.closeEvents();
                    mcp.leaveMachineControlPlan();
                }
            } finally {
                base.quitDriver();
            }
        }
    }

    private void states(ProductionPlanMachineControlPlanPage mcp, String when) {
        for (String check : mcp.checks()) {
            System.out.println("[MP] " + when + ": " + check + " on = " + mcp.machineSwitchOn(check) + " | " + mcp.machineSummary(check));
        }
    }

    private void planDump(String name) throws Exception {
        ProductionPlanViewPage view = new ProductionPlanViewPage(driver);
        ProductionPlanCreatePage form = new ProductionPlanCreatePage(driver);
        ProductionPlanMachineControlPlanPage plan = new ProductionPlanMachineControlPlanPage(driver);
        view.ensureBelowLimit();
        view.clickSectionAdd();
        form.openProductSheet();
        form.tickProduct("10*10 Products");
        form.submitProductSheet();
        dump(name + "-form");
        try {
            plan.open("10*10 Products");
            dump(name + "-plan-cp");
        } catch (RuntimeException e) {
            System.out.println("[MP] " + name + ": the plan's Control Plan did not open - " + e.getMessage().substring(0, Math.min(200, e.getMessage().length())));
        }
        plan.returnToMachineView();
    }

    private void dump(String name) throws Exception {
        String source = driver.getPageSource();
        Files.writeString(Path.of("target", "ids", "production-plan", name + ".xml"), source);
        StringBuilder seen = new StringBuilder();
        Matcher m = DESC.matcher(source);
        while (m.find()) if (!m.group(2).startsWith("com.android")) seen.append(" | ").append(m.group(1).replace("&#10;", "/"));
        System.out.println("[MP] " + name + ":" + seen);
    }
}
