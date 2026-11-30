package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;

import java.util.List;
import java.util.function.Supplier;

/**
 * What a single Appium call actually costs on this app, measured rather than assumed.
 *
 * Steps in this suite cost about six seconds each whatever they do, including ones that only
 * check a title. That uniformity says the cost is per-CALL, not per-element-search — but which
 * call, and how much, has to be measured before anything is optimised. Two guesses have already
 * been wrong.
 *
 *   mvn -o test -Dtest=ProbeAppiumCallCost -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeAppiumCallCost {

    private AndroidDriver driver;

    @Test
    public void callCosts() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login();

            UserCreatePage page = new UserCreatePage(driver);
            page.clickOnProfileIcon();
            page.clickOnSectionHeader("Configurations");
            page.clickOnFeature("Users");

            say("──────── ON THE USERS LIST ────────");
            measureAll();

            page.clickAddButton();
            if (!page.isAddNewUserScreenDisplayed()) {
                throw new IllegalStateException("Add New User never opened.");
            }
            say("──────── ON THE ADD NEW USER FORM ────────");
            measureAll();
            time("page.visibleMessages()", () -> page.visibleMessages().length());
            time("page.isFieldVisible(\"City\")", () -> page.isFieldVisible("City"));
        } finally {
            base.quitDriver();
        }
    }

    private void measureAll() {
        time("getPageSource()", () -> driver.getPageSource().length());
        time("isKeyboardShown()", () -> driver.isKeyboardShown());
        time("findElements xpath //*[@hint]", () -> count(AppiumBy.xpath("//*[@hint]")));
        time("findElements xpath EditText[starts-with(@hint)]",
             () -> count(AppiumBy.xpath("//android.widget.EditText[starts-with(@hint,'User Name')]")));
        time("findElements xpath //android.view.View[@content-desc='x']",
             () -> count(AppiumBy.xpath("//android.view.View[@content-desc='Add New User']")));
        time("findElements uiautomator resourceId",
             () -> count(AppiumBy.androidUIAutomator(
                     "new UiSelector().resourceIdMatches(\"userCard_item_.*\")")));
        time("findElements uiautomator description",
             () -> count(AppiumBy.androidUIAutomator(
                     "new UiSelector().description(\"Submit\")")));
        time("findElements uiautomator descriptionMatches(\".+\")",
             () -> count(AppiumBy.androidUIAutomator(
                     "new UiSelector().descriptionMatches(\".+\")")));
        timeAttributeSweep();
    }

    /** The old visibleMessages() shape: find many, then read each one's attribute separately. */
    private void timeAttributeSweep() {
        long t0 = System.currentTimeMillis();
        List<WebElement> all = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionMatches(\".+\")"));
        long found = System.currentTimeMillis();
        int read = 0;
        for (WebElement e : all) {
            try { e.getAttribute("content-desc"); read++; } catch (Exception ignored) { }
        }
        long done = System.currentTimeMillis();
        say(String.format("%-52s find %4d ms for %d el, then %d getAttribute = %d ms  (TOTAL %d ms)",
                "find-then-getAttribute-each", found - t0, all.size(), read, done - found, done - t0));
    }

    private int count(By by) {
        return driver.findElements(by).size();
    }

    private void time(String what, Supplier<Object> call) {
        long t0 = System.currentTimeMillis();
        Object result;
        try { result = call.get(); }
        catch (RuntimeException e) { result = e.getClass().getSimpleName(); }
        long ms = System.currentTimeMillis() - t0;
        say(String.format("%-52s %5d ms   -> %s", what, ms, result));
    }

    private void say(String line) { System.out.println("[CallCost] " + line); }

    private void login() {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) { say("already logged in"); return; }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        say("login: " + login.isLoginSuccessful());
    }
}
