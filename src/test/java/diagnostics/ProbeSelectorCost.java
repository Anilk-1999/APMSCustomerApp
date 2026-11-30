package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;

/**
 * Every Background step calls alreadyOnListScreen(), and on a module list screen that is the only
 * thing those steps do. Measured at 6-12 s each, 25 s a scenario, about 70 minutes across a full
 * suite spent deciding not to navigate.
 *
 * The suspect is the selector: resourceIdMatches is a REGEX, matched against every node in the
 * tree, where resourceId is a plain lookup. This times both against the same screen.
 *
 *   mvn -o test -Dtest=ProbeSelectorCost -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeSelectorCost {

    private static final String REGEX =
            "new UiSelector().resourceIdMatches(\"bottomBarConf_(Add|Search|Filter|Sort)\")";

    private static final String EXACT = "new UiSelector().resourceId(\"bottomBarConf_Add\")";

    private AndroidDriver driver;

    @Test
    public void whatDoesEachSelectorCost() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login();

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Scraps");

            driver.manage().timeouts().implicitlyWait(java.time.Duration.ZERO);

            say("warming up");
            time(EXACT, 1);
            time(REGEX, 1);

            say("--- on the Scraps LIST screen (the case every Background hits) ---");
            time(EXACT, 5);
            time(REGEX, 5);

            say("--- the OTHER two queries the guard makes on every poll ---");
            timeBy("accessibilityId(\"Login to your account\")",
                   AppiumBy.accessibilityId("Login to your account"), 5);
            timeBy("AppiumBy.id(com.android.systemui:id/notification_stack_scroller)",
                   AppiumBy.id("com.android.systemui:id/notification_stack_scroller"), 5);
            timeBy("uiautomator resourceId(notification_stack_scroller)",
                   AppiumBy.androidUIAutomator(
                       "new UiSelector().resourceId(\"com.android.systemui:id/notification_stack_scroller\")"), 5);

            say("--- the whole guard, as the step actually runs it ---");
            long began = System.currentTimeMillis();
            for (int i = 0; i < 3; i++) {
                driver.findElements(AppiumBy.accessibilityId("Login to your account"));
                driver.findElements(AppiumBy.id("com.android.systemui:id/notification_stack_scroller"));
                driver.findElements(AppiumBy.androidUIAutomator(REGEX));
            }
            say("one full guard poll costs " + (System.currentTimeMillis() - began) / 3 + " ms");
        } finally {
            base.quitDriver();
        }
    }

    private void time(String selector, int runs) {
        long began = System.currentTimeMillis();
        int found = 0;
        for (int i = 0; i < runs; i++) {
            found = driver.findElements(AppiumBy.androidUIAutomator(selector)).size();
        }
        long each = (System.currentTimeMillis() - began) / runs;
        say(String.format("%-5s %4d ms per call  (found %d)  %s",
                selector.contains("Matches") ? "REGEX" : "EXACT", each, found,
                selector.replace("new UiSelector().", "")));
    }

    private void timeBy(String label, org.openqa.selenium.By by, int runs) {
        long began = System.currentTimeMillis();
        int found = 0;
        for (int i = 0; i < runs; i++) {
            found = driver.findElements(by).size();
        }
        say(String.format("%5d ms per call  (found %d)  %s",
                (System.currentTimeMillis() - began) / runs, found, label));
    }

    private void say(String line) { System.out.println("[Cost] " + line); }

    private void login() {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) {
            say("already logged in");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        say("login: " + login.isLoginSuccessful());
    }
}
