package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.ProductionPlanTestData;
import testBase.BaseClass;
import utilities.Locators;

import java.util.Map;
import java.util.function.Supplier;

/**
 * Diagnostic — read-only: what one Appium call costs on the automation machine's view (M2) while the machine runs, and
 * how the session settings change it. Times getPageSource, an id lookup, a description lookup and a gutter drag, first
 * with the suite's settings (enableMultiWindows on), then with enableMultiWindows off, then with snapshotMaxDepth 30.
 * Also prints the page source size, which is what every snapshot of this screen has to serialise.
 *
 *   mvn test -Dtest=ProbeMachineViewCallCost -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeMachineViewCallCost {

    private static final By FAB = Locators.id("machine2Page_addFabBtn");
    private static final By TITLE = Locators.id("machineAppTitle_selectorBtn");
    private static final By SECTION = Locators.descriptionStartingWith("Production Plan\n");

    private AndroidDriver driver;

    @Test
    public void callCost() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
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
            new UserCreatePage(driver).clickOnProfileIcon();
            new InsightsNavigationPage(driver).clickInsightsTile("Machines");
            long opened = System.currentTimeMillis();
            new InsightsNavigationPage(driver).openMachineCard(ProductionPlanTestData.MACHINE);
            while (driver.findElements(FAB).isEmpty() && System.currentTimeMillis() - opened < 60000) { }
            System.out.println("[MC] machine card tap -> FAB present: " + (System.currentTimeMillis() - opened) + " ms");

            measure("suite settings (enableMultiWindows on)");
            driver.setSetting("enableMultiWindows", false);
            measure("enableMultiWindows off");
            driver.setSetting("snapshotMaxDepth", 30);
            measure("enableMultiWindows off + snapshotMaxDepth 30");
            System.out.println("[MC] title with depth 30: " + driver.findElements(TITLE).size() + " found, section: " + driver.findElements(SECTION).size());
        } finally {
            base.quitDriver();
        }
    }

    private void measure(String label) {
        System.out.println("[MC] ---- " + label);
        for (int i = 0; i < 3; i++) {
            final String[] source = {""};
            time("getPageSource", () -> { source[0] = driver.getPageSource(); return source[0].length(); });
            if (i == 0) System.out.println("[MC]   page source " + source[0].length() / 1024 + " KB, " + source[0].split("<", -1).length + " nodes");
            time("findElements(id FAB)", () -> driver.findElements(FAB).size());
            time("findElements(id title)", () -> driver.findElements(TITLE).size());
            time("findElements(desc section)", () -> driver.findElements(SECTION).size());
        }
        time("dragGesture", () -> {
            driver.executeScript("mobile: dragGesture", Map.of("startX", 12, "startY", 1100, "endX", 12, "endY", 900, "speed", 1200));
            return 0;
        });
    }

    private void time(String what, Supplier<Object> call) {
        long t = System.currentTimeMillis();
        Object result = call.get();
        System.out.println("[MC]   " + what + ": " + (System.currentTimeMillis() - t) + " ms (" + result + ")");
    }
}
