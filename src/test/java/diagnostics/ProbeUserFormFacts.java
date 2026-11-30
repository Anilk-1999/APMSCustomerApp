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
import java.util.ArrayList;
import java.util.List;

/**
 * The User facts a feature file cannot be written without, and that no screenshot shows:
 *
 *  1. how many characters each text field actually keeps;
 *  2. what Sort and Filter are made of — the list grew userPage_sortBtn / userPage_filterBtn in
 *     this build and no scenario touches either;
 *  3. what the list header's count badge reads.
 *
 *   mvn -o test -Dtest=ProbeUserFormFacts -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeUserFormFacts {

    private static final String LONG_TEXT =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
          + "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
          + "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
          + "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
          + "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private static final String LONG_DIGITS = "12345678901234567890123456789012345678901234567890";

    private AndroidDriver driver;
    private ActionHelper act;
    private UserCreatePage page;

    @Test
    public void formAndListFacts() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        act = new ActionHelper(driver);
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login();

            page = new UserCreatePage(driver);
            page.clickOnProfileIcon();
            page.clickOnSectionHeader("Configurations");
            page.clickOnFeature("Users");

            say("list header: " + headerLine());
            say("rows rendered: " + countOf("new UiSelector().resourceIdMatches(\"userCard_item_.*\")"));

            step("Sort", () -> {
                tapId("userPage_sortBtn");
                dump("userprobe-sort");
                say("Sort shows: " + shortDescs());
                say("ids: " + idsMatching(".*"));
                closeOverlay();
            });

            step("Filter", () -> {
                tapId("userPage_filterBtn");
                dump("userprobe-filter");
                say("Filter shows: " + shortDescs());
                say("filter widgets: " + idsMatching("filterWidget_.*"));
                closeOverlay();
            });

            step("field caps on the Add form", () -> {
                page.clickAddButton();
                for (String[] field : new String[][] {
                        {"User Name *", LONG_TEXT},
                        {"Email ID *", LONG_TEXT},
                        {"Phone No *", LONG_DIGITS},
                        {"Emergency No", LONG_DIGITS},
                        {"Emp Code", LONG_TEXT},
                        {"Address Line I", LONG_TEXT},
                        {"Address Line II", LONG_TEXT},
                        {"Pin Code", LONG_DIGITS},
                        {"City", LONG_TEXT},
                        {"State", LONG_TEXT},
                        {"Country", LONG_TEXT}}) {
                    capOf(field[0], field[1]);
                }
            });
        } finally {
            base.quitDriver();
        }
    }

    private void capOf(String hint, String text) {
        try {
            List<WebElement> all = driver.findElements(AppiumBy.xpath(
                    "//*[starts-with(@hint,'" + hint + "')]"));
            for (int drag = 0; drag < 6 && all.isEmpty(); drag++) {
                act.dragFromTo(360, 1150, 360, 600);
                all = driver.findElements(AppiumBy.xpath(
                        "//*[starts-with(@hint,'" + hint + "')]"));
            }
            if (all.isEmpty()) {
                say(String.format("%-18s (not on the form)", hint));
                return;
            }
            WebElement f = all.get(0);
            act.tapElementRealistic(f);
            f.sendKeys(text);
            new utilities.KeyboardUtils(driver).dismissKeyboardWithoutBack();
            String got = String.valueOf(f.getAttribute("text"));
            if (got.equals("null")) got = "";
            say(String.format("%-18s keeps %3d of %3d", hint, got.length(), text.length()));
        } catch (RuntimeException e) {
            say(String.format("%-18s !! %s", hint, e.getClass().getSimpleName()));
        }
    }

    private void closeOverlay() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            WebElement x = first("new UiSelector().resourceId(\"popupTitle_close\")");
            if (x != null) {
                act.tapElementRealistic(x);
            } else if (first("new UiSelector().description(\"Dismiss\")") != null
                    || first("new UiSelector().description(\"Scrim\")") != null) {
                act.tapAtRealistic(360, 120);
            }
            WebElement yes = first("new UiSelector().description(\"Yes, Exit\")");
            if (yes != null) act.tapElementRealistic(yes);
            if (driver.getPageSource().contains("All Users In The Unit")
                    && first("new UiSelector().resourceId(\"popupTitle_close\")") == null) {
                say("   back on the list");
                return;
            }
        }
        say("   could not get back to the list; on screen: " + shortDescs());
    }

    private void step(String what, Runnable body) {
        say("---- " + what + " ----");
        try {
            body.run();
        } catch (RuntimeException e) {
            String m = e.getMessage();
            say("!! " + what + ": " + e.getClass().getSimpleName() + " " + (m == null ? "" : m.split("\n")[0]));
        }
    }

    private String headerLine() {
        for (String node : driver.getPageSource().split("<")) {
            String d = between(node, "content-desc=\"", "\"");
            if (d.contains("All Users In The Unit")) return d.replace("\n", " / ");
        }
        return "(no header)";
    }

    private int countOf(String selector) {
        return driver.findElements(AppiumBy.androidUIAutomator(selector)).size();
    }

    private String idsMatching(String pattern) {
        List<String> out = new ArrayList<>();
        for (WebElement e : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"" + pattern + "\")"))) {
            String d = e.getAttribute("content-desc");
            out.add(e.getAttribute("resource-id") + (d == null || d.isEmpty() ? "" : "=\"" + d + "\""));
        }
        return out.isEmpty() ? "(none)" : String.join(" | ", out);
    }

    private String shortDescs() {
        List<String> seen = new ArrayList<>();
        for (String node : driver.getPageSource().split("<")) {
            String d = between(node, "content-desc=\"", "\"");
            if (d.isEmpty() || d.length() > 60) continue;
            if (d.startsWith("Appium") || d.startsWith("Android System")) continue;
            String flat = d.replace("\n", " ~ ");
            if (!seen.contains(flat)) seen.add(flat);
        }
        return String.join(" | ", seen);
    }

    private WebElement first(String selector) {
        List<WebElement> f = driver.findElements(AppiumBy.androidUIAutomator(selector));
        return f.isEmpty() ? null : f.get(0);
    }

    private void tapId(String id) {
        WebElement e = first("new UiSelector().resourceId(\"" + id + "\")");
        if (e == null) throw new IllegalStateException("No " + id + " on screen.");
        act.tapElementRealistic(e);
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

    private String between(String s, String open, String close) {
        int a = s.indexOf(open);
        if (a < 0) return "";
        int b = s.indexOf(close, a + open.length());
        return b < 0 ? "" : s.substring(a + open.length(), b);
    }

    private void say(String line) { System.out.println("[UserFacts] " + line); }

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
