package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Which controls accept a change once the record exists.
 *
 * The Edit popup publishes its title before its body, so every read here waits for the Save
 * button first — a tap taken during the spinner lands on nothing and proves nothing.
 *
 *   mvn -o test -Dtest=ProbeScrapEditable -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeScrapEditable {

    private AndroidDriver driver;
    private ActionHelper act;

    @Test
    public void whatAcceptsAChange() throws Exception {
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

            step("the Edit form, once its body has arrived", () -> {
                openEditOnFirstRow();
                awaitDesc("Save", 20);
                say("record id: " + quote(recordId()));
                labels("with Save on screen");
                say("name field class=" + attr("scrapForm_nameField", "class")
                        + " enabled=" + attr("scrapForm_nameField", "enabled"));
                say("description class=" + attr("scrapForm_descriptionField", "class")
                        + " enabled=" + attr("scrapForm_descriptionField", "enabled"));
                say("Add Image tile present: " + present("addImageTile_addBtn"));
            });

            step("Scrap Type on Edit", () -> probeDropdown("Scrap Type"));
            step("Matrics on Edit", () -> probeDropdown("Matrics"));
            step("UOM on Edit", () -> probeDropdown("UOM"));

            step("close Edit without changing anything", () -> {
                tapId("popupTitle_close");
                say("after the X: " + shortDescs());
                if (hasDesc("Yes, Exit")) {
                    say("a Confirmation Alert appeared even though nothing was changed");
                    tapStartsWith("Yes, Exit");
                }
                awaitDesc("Add", 15);
            });

            step("the View popup", () -> {
                act.tapElementRealistic(firstRow());
                awaitText("View Scrap Item", 20);
                labels("on the View popup");
                say("name field class=" + attr("scrapForm_nameField", "class")
                        + " enabled=" + attr("scrapForm_nameField", "enabled")
                        + " text=" + quote(attr("scrapForm_nameField", "text")));
                say("Add Image tile present: " + present("addImageTile_addBtn"));
                say("Save present: " + hasDesc("Save") + "; Submit present: " + hasDesc("Submit"));
            });

            step("Scrap Type on View", () -> probeDropdown("Scrap Type"));
            step("Matrics on View", () -> probeDropdown("Matrics"));
            step("UOM on View", () -> probeDropdown("UOM"));
        } finally {
            base.quitDriver();
        }
    }

    private void openEditOnFirstRow() {
        new utilities.SwipeHelper(driver).swipeRightToLeft(firstRow());
        if (!present("scrapCard_editBtn_null")) {
            say("no Edit button after the first swipe; swiping again");
            new utilities.SwipeHelper(driver).swipeRightToLeft(firstRow());
        }
        tapId("scrapCard_editBtn_null");
        awaitText("Edit Scrap Item", 20);
    }

    private void probeDropdown(String prefix) {
        String before = labelOf(prefix);
        tapStartsWith(prefix);
        boolean opened = hasDesc("Dismiss");
        say(prefix + " reads " + quote(before) + "; its options opened: " + opened);
        if (opened) {
            say(prefix + " offers: " + String.join(", ", visibleOptions()));
            act.tapAtRealistic(30, 200);
            say("dismissed; still open: " + hasDesc("Dismiss"));
        }
    }

    private List<String> visibleOptions() {
        List<String> out = new ArrayList<>();
        for (WebElement button : driver.findElements(
                AppiumBy.androidUIAutomator("new UiSelector().className(\"android.widget.Button\")"))) {
            String desc = button.getAttribute("content-desc");
            if (desc == null || desc.isEmpty() || desc.equals("Dismiss")) continue;
            out.add(desc);
        }
        return out;
    }

    private void step(String what, Runnable body) {
        say("---- " + what + " ----");
        try {
            body.run();
        } catch (RuntimeException e) {
            String m = e.getMessage();
            say("!! " + what + " stopped: " + e.getClass().getSimpleName()
                    + " " + (m == null ? "" : m.split("\n")[0]));
        }
    }

    private void labels(String when) {
        say(when + ": ScrapType=" + quote(labelOf("Scrap Type"))
                + " Matrics=" + quote(labelOf("Matrics"))
                + " UOM=" + quote(labelOf("UOM")));
    }

    private String labelOf(String prefix) {
        List<WebElement> found = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionStartsWith(\"" + prefix + "\")"));
        return found.isEmpty() ? "(absent)" : found.get(0).getAttribute("content-desc");
    }

    private String recordId() {
        for (String node : driver.getPageSource().split("<")) {
            String desc = between(node, "content-desc=\"", "\"");
            if (desc.startsWith("#SCA")) return desc;
            String text = between(node, "text=\"", "\"");
            if (text.startsWith("#SCA")) return text;
        }
        return "(none)";
    }

    private String shortDescs() {
        List<String> seen = new ArrayList<>();
        for (String node : driver.getPageSource().split("<")) {
            String desc = between(node, "content-desc=\"", "\"");
            if (desc.isEmpty() || desc.length() > 70) continue;
            if (desc.startsWith("Appium") || desc.startsWith("Android System")) continue;
            String flat = flat(desc);
            if (!seen.contains(flat)) seen.add(flat);
        }
        return String.join(" | ", seen);
    }

    private WebElement firstRow() {
        return driver.findElement(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"scrapCard_item_.*\")"));
    }

    private boolean hasDesc(String desc) {
        return !driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().description(\"" + desc + "\")")).isEmpty();
    }

    private void awaitDesc(String desc, int seconds) {
        long deadline = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < deadline) {
            if (hasDesc(desc)) {
                say("\"" + desc + "\" is on screen");
                return;
            }
        }
        throw new IllegalStateException("\"" + desc + "\" never appeared.");
    }

    private void awaitText(String needle, int seconds) {
        long deadline = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < deadline) {
            if (driver.getPageSource().contains(needle)) {
                say("\"" + needle + "\" is on screen");
                return;
            }
        }
        throw new IllegalStateException("\"" + needle + "\" never appeared.");
    }

    private boolean present(String id) {
        return !driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceId(\"" + id + "\")")).isEmpty();
    }

    private String attr(String id, String name) {
        return driver.findElement(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceId(\"" + id + "\")")).getAttribute(name);
    }

    private String between(String s, String open, String close) {
        int a = s.indexOf(open);
        if (a < 0) return "";
        int b = s.indexOf(close, a + open.length());
        return b < 0 ? "" : s.substring(a + open.length(), b);
    }

    private String flat(String v) { return v == null ? "(null)" : v.replace("\n", " ~ "); }

    private String quote(String v) { return "\"" + flat(v) + "\""; }

    private void tapId(String id) {
        act.tapElementRealistic(driver.findElement(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceId(\"" + id + "\")")));
        say("tapped " + id);
    }

    private void tapStartsWith(String desc) {
        List<WebElement> found = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionStartsWith(\"" + desc + "\")"));
        if (found.isEmpty()) {
            throw new IllegalStateException("Nothing on screen starts with \"" + desc + "\".");
        }
        act.tapElementRealistic(found.get(0));
        say("tapped " + quote(desc));
    }

    private void say(String line) { System.out.println("[Able] " + line); }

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
