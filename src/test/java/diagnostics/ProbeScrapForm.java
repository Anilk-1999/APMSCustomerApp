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

import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The Scrap form facts a feature file cannot be written without:
 *
 *  1. what Scrap Type, Matrics and UOM offer, and whether UOM depends on Matrics;
 *  2. whether choosing an option closes the menu, and what dismisses it otherwise;
 *  3. how many characters Name and Description keep;
 *  4. what an empty submit says, and whether a duplicate name is refused.
 *
 * An open dropdown replaces the whole accessibility tree with its own options plus a full-screen
 * "Dismiss" barrier, so every step here leaves the menu closed before the next one starts.
 *
 *   mvn -o test -Dtest=ProbeScrapForm -Dudid=emulator-5554 -DdevicePin=1234 [-Donly=dropdowns]
 */
public class ProbeScrapForm {

    private static final String LONG_TEXT =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
          + "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
          + "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
          + "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
          + "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private AndroidDriver driver;
    private ActionHelper act;

    @Test
    public void formFacts() throws Exception {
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

            String existing = firstRecordName();
            say("an existing record is named: \"" + existing + "\"");
            say("list header: " + flat(countLine()));

            openAdd();
            labels("on a fresh form");

            step("UOM opened BEFORE any Matrics", () -> {
                List<String> options = openMenu("UOM *");
                say("UOM offers with no Matrics chosen: " + String.join(", ", options));
                dismissMenu();
                labels("after dismissing the UOM menu");
            });

            step("Scrap Type", () -> {
                List<String> options = openMenu("Scrap Type *");
                say("Scrap Type offers: " + String.join(", ", options));
                pick(options.get(0));
                say("menu still open after choosing: " + menuIsOpen());
                dismissIfOpen();
                labels("after choosing Scrap Type " + quote(options.get(0)));
            });

            step("Matrics", () -> {
                List<String> options = openMenu("Matrics");
                say("Matrics offers: " + String.join(", ", options));
                dismissMenu();
            });

            step("UOM after Matrics = Length", () -> {
                choose("Matrics", "Length");
                labels("straight after choosing Matrics Length");
                List<String> options = openMenu("UOM *");
                say("UOM offers for Length: " + String.join(", ", options));
                pick(options.get(0));
                dismissIfOpen();
                labels("after choosing UOM " + quote(options.get(0)));
            });

            step("UOM after switching Matrics to Weight", () -> {
                choose("Matrics", "Weight");
                labels("straight after switching Matrics to Weight");
                List<String> options = openMenu("UOM *");
                say("UOM offers for Weight: " + String.join(", ", options));
                pick(options.get(0));
                dismissIfOpen();
                labels("after choosing UOM " + quote(options.get(0)));
            });

            step("UOM after switching Matrics to Scraps", () -> {
                choose("Matrics", "Scraps");
                labels("straight after switching Matrics to Scraps");
                List<String> options = openMenu("UOM *");
                say("UOM offers for Scraps: " + String.join(", ", options));
                dismissMenu();
            });

            step("UOM after switching Matrics back to None", () -> {
                choose("Matrics", "None");
                List<String> options = openMenu("UOM *");
                say("UOM offers for None: " + options.size() + " -> " + String.join(", ", options));
                dismissMenu();
            });

            if ("dropdowns".equals(System.getProperty("only"))) return;

            step("field caps", () -> {
                type("addScrap_nameField", LONG_TEXT);
                say("Name kept " + read("addScrap_nameField").length() + " of " + LONG_TEXT.length());
                type("addScrap_descriptionField", LONG_TEXT);
                say("Description kept " + read("addScrap_descriptionField").length()
                        + " of " + LONG_TEXT.length());
            });

            step("empty submit", () -> {
                clear("addScrap_nameField");
                clear("addScrap_descriptionField");
                tapStartsWith("Submit");
                dump("probe-scrap-empty-submit");
                say("empty name submitted -> " + shortDescs());
            });

            step("duplicate name", () -> {
                type("addScrap_nameField", existing);
                labels("before submitting a duplicate");
                tapStartsWith("Submit");
                dump("probe-scrap-duplicate-submit");
                say("duplicate submitted -> " + shortDescs());
                say("form still open: " + driver.getPageSource().contains("Add New Scrap Item"));
                say("list header now: " + flat(countLine()));
            });
        } finally {
            base.quitDriver();
        }
    }

    // ----- the dropdown menus -----

    /** Opens the control whose caption starts with the prefix and reads every option it offers. */
    private List<String> openMenu(String prefix) {
        tapStartsWith(prefix);
        if (!menuIsOpen()) {
            throw new IllegalStateException("No menu opened for \"" + prefix + "\".");
        }
        dump("probe-scrap-menu-" + prefix.replaceAll("[^A-Za-z]", "").toLowerCase());
        Set<String> options = new LinkedHashSet<>(visibleOptions());
        Rectangle box = menuBox();
        for (int drag = 0; drag < 6; drag++) {
            int size = options.size();
            act.dragFromTo(box.getX() + box.getWidth() / 2, box.getY() + box.getHeight() - 30,
                           box.getX() + box.getWidth() / 2, box.getY() + 30);
            options.addAll(visibleOptions());
            if (options.size() == size) break;
        }
        return new ArrayList<>(options);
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

    private Rectangle menuBox() {
        List<WebElement> buttons = driver.findElements(
                AppiumBy.androidUIAutomator("new UiSelector().className(\"android.widget.Button\")"));
        int left = 9999, right = 0, top = 9999, bottom = 0;
        for (WebElement b : buttons) {
            if ("Dismiss".equals(b.getAttribute("content-desc"))) continue;
            Rectangle r = b.getRect();
            left = Math.min(left, r.getX());
            right = Math.max(right, r.getX() + r.getWidth());
            top = Math.min(top, r.getY());
            bottom = Math.max(bottom, r.getY() + r.getHeight());
        }
        return new Rectangle(left, top, bottom - top, right - left);
    }

    private boolean menuIsOpen() {
        return !driver.findElements(
                AppiumBy.androidUIAutomator("new UiSelector().description(\"Dismiss\")")).isEmpty();
    }

    /** The barrier covers the screen, so it has to be tapped where the menu is not. */
    private void dismissMenu() {
        Rectangle box = menuBox();
        int x = box.getX() > 60 ? box.getX() / 2 : 30;
        int y = box.getY() > 200 ? box.getY() / 2 : 200;
        act.tapAtRealistic(x, y);
        say("dismissed the menu with a tap at " + x + "," + y + "; still open: " + menuIsOpen());
    }

    private void dismissIfOpen() {
        if (menuIsOpen()) dismissMenu();
    }

    private void pick(String option) {
        tapExact(option);
    }

    private void choose(String prefix, String option) {
        List<String> offered = openMenu(prefix);
        if (!offered.contains(option)) {
            throw new IllegalStateException(prefix + " does not offer \"" + option
                    + "\"; it offers " + offered);
        }
        pick(option);
        dismissIfOpen();
    }

    // ----- reading the screen -----

    private void step(String what, Runnable body) {
        say("---- " + what + " ----");
        try {
            body.run();
        } catch (RuntimeException e) {
            say("!! " + what + " stopped: " + e.getClass().getSimpleName() + " " + firstLine(e));
            try {
                dismissIfOpen();
            } catch (RuntimeException ignored) {
                say("   and the screen could not be put back");
            }
        }
    }

    private String firstLine(Throwable e) {
        String m = e.getMessage();
        return m == null ? "" : m.split("\n")[0];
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

    private String shortDescs() {
        List<String> seen = new ArrayList<>();
        for (String node : driver.getPageSource().split("<")) {
            String desc = between(node, "content-desc=\"", "\"");
            if (desc.isEmpty() || desc.length() > 60) continue;
            if (desc.startsWith("Appium") || desc.startsWith("Android System")) continue;
            String flat = flat(desc);
            if (!seen.contains(flat)) seen.add(flat);
        }
        return String.join(" | ", seen);
    }

    private String countLine() {
        for (String node : driver.getPageSource().split("<")) {
            String desc = between(node, "content-desc=\"", "\"");
            if (desc.contains("All Scraps In The Unit")) return desc;
        }
        return "(not on the list screen)";
    }

    private String firstRecordName() {
        WebElement row = driver.findElement(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"scrapWidget_scrapCard_.*\")"));
        String[] lines = row.getAttribute("content-desc").split("\n");
        return lines.length > 1 ? lines[1] : "";
    }

    private void openAdd() {
        tapId("scrapPage_addBtn");
        long deadline = System.currentTimeMillis() + 10_000;
        while (System.currentTimeMillis() < deadline) {
            if (driver.getPageSource().contains("Add New Scrap Item")) {
                say("Add form open");
                return;
            }
        }
        throw new IllegalStateException("The Add form never opened.");
    }

    private void dump(String name) {
        try {
            Files.createDirectories(Paths.get("target", "ids"));
            try (PrintWriter out = new PrintWriter(
                    Paths.get("target", "ids", name + ".xml").toFile(), "UTF-8")) {
                out.print(driver.getPageSource());
            }
        } catch (Exception e) {
            say("could not write " + name + ": " + e);
        }
    }

    private String between(String s, String open, String close) {
        int a = s.indexOf(open);
        if (a < 0) return "";
        int b = s.indexOf(close, a + open.length());
        return b < 0 ? "" : s.substring(a + open.length(), b);
    }

    private String flat(String v) {
        return v == null ? "(null)" : v.replace("\n", " ~ ").replace("&#10;", " ~ ");
    }

    private String quote(String v) { return "\"" + flat(v) + "\""; }

    private WebElement byId(String id) {
        return driver.findElement(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceId(\"" + id + "\")"));
    }

    private void type(String id, String value) {
        WebElement field = byId(id);
        act.tapElementRealistic(field);
        field.sendKeys(value);
        new utilities.KeyboardUtils(driver).dismissKeyboardWithoutBack();
    }

    private void clear(String id) {
        WebElement field = byId(id);
        act.tapElementRealistic(field);
        field.clear();
        new utilities.KeyboardUtils(driver).dismissKeyboardWithoutBack();
    }

    private String read(String id) {
        String text = byId(id).getAttribute("text");
        return text == null || text.equals("null") ? "" : text;
    }

    private void tapId(String id) {
        act.tapElementRealistic(byId(id));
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

    private void tapExact(String desc) {
        List<WebElement> found = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().description(\"" + desc + "\")"));
        if (found.isEmpty()) {
            throw new IllegalStateException("Nothing on screen reads exactly \"" + desc + "\".");
        }
        act.tapElementRealistic(found.get(0));
        say("tapped " + quote(desc));
    }

    private void say(String line) { System.out.println("[Scrap] " + line); }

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
