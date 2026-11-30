package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.users.UserCreatePage;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.machines.MachineCreatePage;
import testBase.BaseClass;

/**
 * Reproduces what leaves the Machines list without its bottom toolbar.
 *
 * Every subscription suite ends its first scenario on "module list should be in normal state" and
 * fails there with bottomBarIds=0, even though the list itself is plainly on screen (358 machines,
 * MCA0003). The check already waits ten seconds, so this is not slowness — the app is in some
 * other state. This walks the same path and dumps the tree after each move, so the step that
 * loses the toolbar is visible rather than guessed at.
 *
 *   mvn test -Dtest=ProbeSubscriptionListState -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeSubscriptionListState {

    @Test
    public void walkTheSubscriptionPath() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);
            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Machines");

            MachineCreatePage page = new MachineCreatePage(driver);
            page.ensureModuleListReady();
            dump(driver, "LIST READY");

            // The scenario CREATES a machine first and then searches for it. The probe's earlier
            // run skipped that and the whole path worked, so the creation is the difference worth
            // reproducing — not the search itself.
            String name = page.createMachineWithLicense("Production");
            System.out.println("[SUB] created: " + name);
            dump(driver, "AFTER CREATING A MACHINE");

            page.searchRecord(name);
            dump(driver, "AFTER SEARCH");

            WebElement row = page.getRecordByName(name);
            System.out.println("[SUB] row found: " + (row != null));
            if (row != null) {
                page.longPressRecord(name);
                dump(driver, "AFTER LONG PRESS");
                // The sheet publishes its own barrier as a node: android.view.View desc="Scrim".
                // Dismiss by clicking THAT instead of guessing a coordinate at 16% of the height —
                // a blind tap can land on the app header instead of the barrier, and the theory is
                // that it is what leaves the toolbar's semantics unpublished afterwards.
                java.util.List<WebElement> scrim = driver.findElements(
                        AppiumBy.androidUIAutomator("new UiSelector().description(\"Scrim\")"));
                System.out.println("[SUB] scrim node present: " + !scrim.isEmpty());
                if (!scrim.isEmpty()) {
                    scrim.get(0).click();
                } else {
                    page.dismissActionMenus();
                }
                dump(driver, "AFTER DISMISSING ACTION MENUS");
            }

            utilities.SearchUtils su = new utilities.SearchUtils(driver);
            System.out.println("[SUB] bars right after the scrim dismiss = " + bars(driver));
            su.clickSearchCloseXIfOpen();
            System.out.println("[SUB] bars after closing the search      = " + bars(driver));
            System.out.println("[SUB] normal state? " + su.verifyModuleListNormalState());
            shoot(driver, "after-scrim-dismiss");
        } finally {
            base.quitDriver();
        }
    }

    private int bars(AndroidDriver driver) {
        return driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"bottomBarConf_.*\")")).size();
    }

    /** Saves a screenshot next to the run logs so the stuck state can actually be looked at. */
    private void shoot(AndroidDriver driver, String name) {
        try {
            byte[] png = driver.getScreenshotAs(org.openqa.selenium.OutputType.BYTES);
            java.nio.file.Path out = java.nio.file.Paths.get(
                    System.getProperty("java.io.tmpdir"), name + ".png");
            java.nio.file.Files.write(out, png);
            System.out.println("[SUB] screenshot -> " + out);
        } catch (Exception e) {
            System.out.println("[SUB] screenshot failed: " + e.getClass().getSimpleName());
        }
    }

    private void dump(AndroidDriver driver, String what) {
        System.out.println();
        System.out.println("[SUB] ===== " + what + " =====");
        int bars = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"bottomBarConf_.*\")")).size();
        System.out.println("[SUB]   bottomBarConf_* count = " + bars);
        for (WebElement e : driver.findElements(AppiumBy.xpath("//*"))) {
            try {
                String id = String.valueOf(e.getAttribute("resource-id"));
                String cd = String.valueOf(e.getAttribute("content-desc"));
                if ("null".equals(cd) && "null".equals(id)) continue;
                if (id.startsWith("com.google.android.inputmethod")) continue;
                System.out.println("[SUB]   " + e.getAttribute("class") + " | id=" + id
                        + " | desc=" + cd.replace(System.lineSeparator(), " / "));
            } catch (Exception stale) { /* skip */ }
        }
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton(); login.clickOnNextButton(); login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) return;
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[SUB] login ok: " + login.isLoginSuccessful());
    }
}
