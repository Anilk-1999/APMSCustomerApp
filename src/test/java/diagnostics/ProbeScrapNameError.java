package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;

import java.util.List;

/**
 * Which signal tells the Scrap Name field's OWN validation error apart from a dropdown's?
 *
 * A standalone "This field is required" node turns out to appear whenever a DROPDOWN errors, so
 * its presence says nothing about the Name field. This measures three submits — nothing filled,
 * name only, and name missing while the dropdowns are filled — printing the Name field's hint and
 * the bounds of every error node each time, so the right signal can be chosen from evidence.
 *
 *   mvn -o test -Dtest=ProbeScrapNameError -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeScrapNameError {

    private AndroidDriver driver;
    private ActionHelper act;

    @Test
    public void whichSignalBelongsToTheName() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        act = new ActionHelper(driver);
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login();

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Scraps");

            probe("nothing filled", false, false);
            probe("name filled, dropdowns empty", true, false);
            probe("name empty, dropdowns filled", false, true);
        } finally {
            base.quitDriver();
        }
    }

    private void probe(String what, boolean withName, boolean withDropdowns) {
        say("---- submit with " + what + " ----");
        try {
            openAdd();
            if (withName) {
                type("scrapForm_nameField", "NameProbe");
            }
            if (withDropdowns) {
                choose("Scrap Type *", "Process");
                choose("Matrics", "Length");
            }
            tapStartsWith("Submit");
            report();
            leave();
        } catch (RuntimeException e) {
            String m = e.getMessage();
            say("!! stopped: " + e.getClass().getSimpleName() + " " + (m == null ? "" : m.split("\n")[0]));
            leaveQuietly();
        }
    }

    private void report() {
        WebElement name = first("new UiSelector().resourceId(\"scrapForm_nameField\")");
        if (name == null) {
            say("the Name field is not on screen");
        } else {
            Rectangle box = name.getRect();
            say("Name field bounds y " + box.getY() + ".." + (box.getY() + box.getHeight())
                    + "  hint=" + quote(name.getAttribute("hint"))
                    + "  text=" + quote(name.getAttribute("text")));
        }
        WebElement desc = first("new UiSelector().resourceId(\"scrapForm_descriptionField\")");
        if (desc != null) {
            Rectangle box = desc.getRect();
            say("Description bounds y " + box.getY() + ".." + (box.getY() + box.getHeight())
                    + "  hint=" + quote(desc.getAttribute("hint")));
        }
        List<WebElement> errors = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().description(\"This field is required\")"));
        say("standalone error nodes: " + errors.size());
        for (WebElement error : errors) {
            Rectangle box = error.getRect();
            say("   one at y " + box.getY() + ".." + (box.getY() + box.getHeight())
                    + " x " + box.getX() + ".." + (box.getX() + box.getWidth()));
        }
        for (String prefix : new String[] {"Scrap Type", "Matrics", "UOM"}) {
            WebElement control = first("new UiSelector().descriptionStartsWith(\"" + prefix + "\")");
            if (control == null) {
                say(prefix + ": absent");
                continue;
            }
            Rectangle box = control.getRect();
            say(prefix + " y " + box.getY() + ".." + (box.getY() + box.getHeight())
                    + " desc=" + quote(control.getAttribute("content-desc")));
        }
    }

    private void leave() {
        tapId("popupTitle_close");
        if (!driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().description(\"Yes, Exit\")")).isEmpty()) {
            tapStartsWith("Yes, Exit");
        }
        awaitText("All Scraps In The Unit", 15);
    }

    private void leaveQuietly() {
        try {
            leave();
        } catch (RuntimeException ignored) {
            say("   and the screen could not be put back");
        }
    }

    private void openAdd() {
        tapId("scrapPage_addBtn");
        awaitText("Add New Scrap Item", 15);
    }

    private void choose(String prefix, String option) {
        tapStartsWith(prefix);
        tapExact(option);
    }

    private WebElement first(String selector) {
        List<WebElement> found = driver.findElements(AppiumBy.androidUIAutomator(selector));
        return found.isEmpty() ? null : found.get(0);
    }

    private void awaitText(String needle, int seconds) {
        long deadline = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < deadline) {
            if (driver.getPageSource().contains(needle)) {
                return;
            }
        }
        throw new IllegalStateException("\"" + needle + "\" never appeared.");
    }

    private void type(String id, String value) {
        WebElement field = first("new UiSelector().resourceId(\"" + id + "\")");
        if (field == null) {
            throw new IllegalStateException("No field " + id + " on screen.");
        }
        act.tapElementRealistic(field);
        field.sendKeys(value);
        new utilities.KeyboardUtils(driver).dismissKeyboardWithoutBack();
    }

    private void tapId(String id) {
        WebElement element = first("new UiSelector().resourceId(\"" + id + "\")");
        if (element == null) {
            throw new IllegalStateException("No " + id + " on screen.");
        }
        act.tapElementRealistic(element);
    }

    private void tapStartsWith(String desc) {
        WebElement element = first("new UiSelector().descriptionStartsWith(\"" + desc + "\")");
        if (element == null) {
            throw new IllegalStateException("Nothing starts with \"" + desc + "\".");
        }
        act.tapElementRealistic(element);
    }

    private void tapExact(String desc) {
        WebElement element = first("new UiSelector().description(\"" + desc + "\")");
        if (element == null) {
            throw new IllegalStateException("Nothing reads exactly \"" + desc + "\".");
        }
        act.tapElementRealistic(element);
    }

    private String quote(String v) {
        return v == null || v.equals("null") ? "(none)" : "\"" + v.replace("\n", " / ") + "\"";
    }

    private void say(String line) { System.out.println("[Err] " + line); }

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
