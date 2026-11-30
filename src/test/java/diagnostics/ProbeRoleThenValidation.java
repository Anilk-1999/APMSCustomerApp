package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;

import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Reproduces "Create User without User Name" and watches the validation sweep step by step.
 *
 * The scenario fills everything but User Name, submits, and asserts "This field is required".
 * The sweep reports it absent, on a screen listing Maintenance / Production Approval / Quality
 * analyst / Product Setup Approver — names that appear NOWHERE in a dump of the same form
 * submitted empty, and with no "Dismiss" scrim, so they are not an overlay dropdown.
 *
 * Rather than theorise about what they are, this walks the form the way the sweep does and prints,
 * at every step, where the form is standing and every message it can see.
 *
 *   mvn -o test -Dtest=ProbeRoleThenValidation -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeRoleThenValidation {

    private AndroidDriver driver;
    private Form form;

    private static class Form extends UserCreatePage {
        Form(AndroidDriver d) { super(d); }
        void toTop(int steps) { scrollToTopByGesture(steps); }
        void stepDown()       { scrollDownStep(); }
    }

    @Test
    public void whereIsTheUserNameError() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login();

            form = new Form(driver);
            form.clickOnProfileIcon();
            form.clickOnSectionHeader("Configurations");
            form.clickOnFeature("Users");
            form.clickAddButton();

            // Everything the scenario fills, with User Name deliberately left empty.
            form.enterEmail("probe" + System.currentTimeMillis() + "@apms.ai");
            form.enterPhone("9" + (100000000L + System.currentTimeMillis() % 899999999L));
            say("filled Email and Phone");

            form.selectBloodGroup("A+");
            say("blood group chosen");
            dump("role-0-before-role");

            form.selectRole("Admin");
            say("role chosen");
            dump("role-1-after-role");
            report("straight after choosing the Role");

            form.clickSubmitButton();
            say("submit tapped");
            dump("role-2-after-submit");
            report("straight after Submit");

            say("──────── walking the form the way the sweep does ────────");
            form.toTop(10);
            for (int step = 0; step < 10; step++) {
                new utilities.KeyboardUtils(driver).dismissKeyboardWithoutBack();
                dump("role-sweep-" + step);
                report("sweep step " + step);
                form.stepDown();
            }
        } finally {
            base.quitDriver();
        }
    }

    /** Where the form is standing, and every message on it. */
    private void report(String when) {
        say("──── " + when + " ────");
        say("  scrim present: " + !driver.findElements(
                AppiumBy.androidUIAutomator("new UiSelector().description(\"Dismiss\")")).isEmpty());
        int shown = 0;
        for (WebElement node : driver.findElements(AppiumBy.xpath(
                "//*[@hint!='' or @content-desc!='']"))) {
            try {
                String hint = attr(node, "hint");
                String desc = attr(node, "content-desc");
                if (hint.isEmpty() && desc.isEmpty()) continue;
                if (shown++ > 25) break;
                say("    " + node.getAttribute("class")
                        + " hint=\"" + hint + "\" desc=\"" + desc + "\""
                        + " y=" + node.getLocation().getY());
            } catch (Exception gone) { /* the dump still holds it */ }
        }
        boolean found = !driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionContains(\"This field is required\")")).isEmpty()
                || !driver.findElements(AppiumBy.xpath(
                        "//*[contains(@hint,'This field is required')]")).isEmpty();
        say("  >>> \"This field is required\" visible here: " + found);
    }

    private String attr(WebElement node, String name) {
        try {
            String v = node.getAttribute(name);
            return v == null || v.equals("null") ? "" : v;
        } catch (Exception gone) {
            return "";
        }
    }

    private void dump(String name) {
        try {
            Files.createDirectories(Paths.get("target", "ids"));
            try (PrintWriter out = new PrintWriter(
                    Paths.get("target", "ids", name + ".xml").toFile(), "UTF-8")) {
                out.print(driver.getPageSource());
            }
        } catch (Exception e) {
            say("could not write " + name);
        }
    }

    private void say(String line) { System.out.println("[Role] " + line); }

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
