package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.ProductionPlanControlPlanPage;
import pageObject.insights.machines.ProductionPlanCreatePage;
import pageObject.insights.machines.ProductionPlanTestData;
import pageObject.insights.machines.ProductionPlanViewPage;
import testBase.BaseClass;
import utilities.Locators;

/**
 * Diagnostic — read-only: does leaving a plan's Control Plan with its back arrow after an edit ask first? Changes
 * In-Process Quality Check's Remind At on an unsaved plan form, taps the back arrow and prints whether the
 * Confirmation Alert appears and what Remind At reads when the Control Plan is opened again. Never submits the form.
 *
 *   mvn test -Dtest=ProbeControlPlanLeaveAlert -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeControlPlanLeaveAlert {

    @Test
    public void leaveAlert() throws Exception {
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
            new InsightsNavigationPage(driver).openMachineView(ProductionPlanTestData.MACHINE);
            ProductionPlanViewPage view = new ProductionPlanViewPage(driver);
            ProductionPlanCreatePage form = new ProductionPlanCreatePage(driver);
            ProductionPlanControlPlanPage plan = new ProductionPlanControlPlanPage(driver);
            view.ensureBelowLimit();
            view.clickSectionAdd();
            form.openProductSheet();
            form.tickProduct("10*10 Products");
            form.submitProductSheet();
            plan.open("10*10 Products");
            plan.expand("In-Process Quality Check");
            System.out.println("[LA] Remind At before: " + plan.fieldValue("In-Process Quality Check", "Remind At (Pcs)"));
            plan.typeField("In-Process Quality Check", "Remind At (Pcs)", "45");
            plan.clickBack();
            boolean alert = new utilities.ElementUtils(driver).waitForPresence(Locators.EXIT_CONFIRM, 5);
            System.out.println("[LA] Confirmation Alert after the back arrow: " + alert + " | form shown: "
                    + !driver.findElements(Locators.id("addNewPlan_submitBtn")).isEmpty() + " | " + plan.visibleMessages());
            plan.confirmLeaveIfAsked();
            plan.open("10*10 Products");
            plan.expand("In-Process Quality Check");
            System.out.println("[LA] Remind At after leaving: " + plan.fieldValue("In-Process Quality Check", "Remind At (Pcs)"));
            plan.returnToMachineView();
        } finally {
            base.quitDriver();
        }
    }
}
