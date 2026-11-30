package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.ProductionPlanControlPlanPage;
import pageObject.insights.machines.ProductionPlanMachineControlPlanPage;
import pageObject.insights.machines.ProductionPlanTestData;
import testBase.BaseClass;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Diagnostic - read-only: on the automation machine's Control Plan (Machine > Action Menus > Control Plan), which cards
 * sit under the Entries header, and every id and label in the Edit popup of the first approval (to find its evidence
 * switch). Nothing is switched or saved: the popup is left with its close X and the Control Plan with its back arrow.
 * Needs a customer app that is logged in (run after a journey run).
 *
 *   mvn test -o -Dtest=ProbeMachineControlPlanPopupIds -Dudid=emulator-5554
 */
public class ProbeMachineControlPlanPopupIds {

    private static final Pattern NODE = Pattern.compile("resource-id=\"([^\"]*)\"[^>]*?content-desc=\"([^\"]*)\"|content-desc=\"([^\"]*)\"[^>]*?resource-id=\"([^\"]*)\"");

    @Test
    public void printIds() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            pageObject.configurations.login.LoginPage login = new pageObject.configurations.login.LoginPage(driver);
            if (login.isOnboardingScreenDisplayed("Digitization")) { login.clickOnNextButton(); login.clickOnNextButton(); login.clickOnFinishButton(); }
            if (login.isLoginScreenVisible()) {
                login.switchToRunEnvironmentIfNeeded();
                login.enterEmail(hooks.AppHooks.LOGIN_EMAIL);
                login.enterPassword("1234");
                login.clickLogin();
            }
            ProductionPlanMachineControlPlanPage mcp = new ProductionPlanMachineControlPlanPage(driver);
            new InsightsNavigationPage(driver).openMachineView(ProductionPlanTestData.MACHINE);
            mcp.openMachineControlPlan();
            ProductionPlanControlPlanPage.MachineControlPlan read = mcp.machineControlPlanAll();
            for (String check : read.on().keySet()) {
                System.out.println("[CP] " + check + (ProductionPlanControlPlanPage.isEntry(check) ? " ENTRY" : " APPROVAL")
                        + " on=" + read.on().get(check) + " | " + read.summaries().get(check));
            }
            String approval = read.on().keySet().stream().filter(c -> !ProductionPlanControlPlanPage.isEntry(c)).findFirst().orElseThrow();
            mcp.openEvents(approval);
            dump(driver.getPageSource(), "popup of " + approval);
            Files.writeString(Paths.get("target", "cp-popup-" + approval.replace(' ', '_') + ".xml"), driver.getPageSource());
            for (int i = 0; i < 3; i++) {
                drag(driver, 0.75, 0.40);
                dump(driver.getPageSource(), "popup of " + approval + " after drag " + (i + 1));
            }
        } finally {
            base.quitDriver();
        }
    }

    /** A finger drag at x=100 inside the popup (x=12 would be the scrim). */
    private static void drag(AndroidDriver driver, double from, double to) {
        int h = driver.manage().window().getSize().getHeight();
        org.openqa.selenium.interactions.PointerInput finger = new org.openqa.selenium.interactions.PointerInput(
                org.openqa.selenium.interactions.PointerInput.Kind.TOUCH, "finger");
        org.openqa.selenium.interactions.Sequence s = new org.openqa.selenium.interactions.Sequence(finger, 0);
        s.addAction(finger.createPointerMove(java.time.Duration.ZERO, org.openqa.selenium.interactions.PointerInput.Origin.viewport(), 100, (int) (h * from)));
        s.addAction(finger.createPointerDown(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
        s.addAction(finger.createPointerMove(java.time.Duration.ofMillis(300), org.openqa.selenium.interactions.PointerInput.Origin.viewport(), 100, (int) (h * to)));
        s.addAction(finger.createPointerUp(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(java.util.List.of(s));
    }

    private static void dump(String source, String where) {
        System.out.println("[CP] ---- " + where);
        Matcher m = NODE.matcher(source);
        while (m.find()) {
            String id = m.group(1) != null ? m.group(1) : m.group(4);
            String desc = m.group(2) != null ? m.group(2) : m.group(3);
            if (!id.isEmpty() || !desc.isEmpty()) System.out.println("[CP] id=" + id + " desc=" + desc.replace("&#10;", " / "));
        }
    }
}
