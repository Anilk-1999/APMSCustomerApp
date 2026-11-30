package hooks;

import StepDefinitions.insights.machines.HmiSetupSteps;
import StepDefinitions.insights.machines.ProductSetupSteps;
import hmi.HmiDevice;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Scenario;
import pageObject.hmi.HmiLoginPage;
import pageObject.insights.machines.MachineInformationPage;
import pageObject.insights.machines.MachineNotificationsPage;

public class HmiHooks {

    /** Where every HMI scenario leaves its run data, for a resume from the step it stopped at. */
    public static final java.nio.file.Path RUN_DATA = java.nio.file.Paths.get("target", "hmi-run-data.properties");

    /** Runs before the clean-up below (higher order first): the run data is kept even when the scenario failed. */
    @After(value = "@hmi", order = 20001)
    public void keepTheRunData(Scenario scenario) {
        try {
            hmi.HmiRunData.saveTo(RUN_DATA);
            System.out.println("[HMI] run data kept in " + RUN_DATA.toAbsolutePath() + (scenario.isFailed() ? " - to resume this scenario from the step it stopped at" : ""));
        } catch (java.io.IOException e) {
            System.out.println("[HMI] could not keep the run data: " + e.getMessage());
        }
    }

    @After(value = "@hmi", order = 20000)
    public void leaveBothDevicesReadyForTheNextScenario(Scenario scenario) {
        HmiDevice hmi = HmiDevice.ifUsed();
        if (hmi != null && !Boolean.getBoolean("hmi.keepScreen")) {
            // User, 2026-11-11: never restart the HMI app here (a restart costs a login); the next scenario's Background
            // tries the walk back again and fails with the screen it found.
            try {
                HmiLoginPage login = new HmiLoginPage();
                boolean back;
                if (AppHooks.getDriver() != null) {
                    // a step that failed inside Android's photo picker leaves it over the app, and the clean-up needs the app
                    AppHooks.closeLeftoverPicker();
                    ProductSetupSteps steps = new ProductSetupSteps();
                    // past the setup verification approval the clean-up goes forward (through WAITING), never back
                    try {
                        steps.finishCycleIfPastApproval();
                    } catch (RuntimeException | AssertionError e) {
                        System.out.println("[HMI] the forward clean-up stopped (" + e.getMessage() + "); walking back instead");
                    }
                    // SETUP and WAITING cannot be left on the HMI while a Control Plan evidence is pending: it is sent first
                    back = steps.returnHmiToLogoff();
                } else {
                    back = login.returnToLogoff(12);
                }
                if (!back) {
                    System.out.println("[HMI] its own controls did not reach the LOGOFF screen; left as it is: " + login.visibleTexts());
                }
            } catch (RuntimeException e) {
                System.out.println("[HMI] could not walk back to the LOGOFF screen (" + e.getMessage() + "); left as it is");
            }
        }
        try {
            if (AppHooks.getDriver() != null) {
                if (new MachineNotificationsPage(AppHooks.getDriver()).isOpen()) {
                    AppHooks.keepScreenForNextScenario();
                } else if (scenario.getSourceTagNames().contains("@hmiproductionflow")
                        && new MachineInformationPage(AppHooks.getDriver()).returnToMachineView()) {
                    AppHooks.keepScreenForNextScenario();
                }
            }
        } catch (RuntimeException e) {
            System.out.println("[HMI] customer app screen check failed: " + e.getMessage());
        }
    }

    @AfterAll(order = 20000)
    public static void leaveTheHmiRegistered() {
        if (HmiDevice.ifUsed() == null) {
            return;
        }
        if (Boolean.getBoolean("hmi.keepScreen")) {
            System.out.println("[HMI] -Dhmi.keepScreen: the HMI is left on the screen the run ended on");
            return;
        }
        try {
            new HmiSetupSteps().registerTheHmiIfNeeded();
            System.out.println("[HMI] left registered on its operator login");
        } catch (RuntimeException | AssertionError e) {
            System.out.println("[HMI] could NOT leave the HMI registered: " + e.getMessage());
        }
    }
}
