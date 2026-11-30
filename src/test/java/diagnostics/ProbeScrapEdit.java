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
import java.util.List;

/**
 * What is mandatory on the Add form, what the Edit form lets a user change, and what Sort, Filter
 * and Search are made of.
 *
 *   mvn -o test -Dtest=ProbeScrapEdit -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeScrapEdit {

    private AndroidDriver driver;
    private ActionHelper act;

    @Test
    public void editAndListControls() throws Exception {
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

            step("what the list row carries", () -> {
                WebElement row = firstRow();
                say("row id=" + row.getAttribute("resource-id")
                        + " desc=" + quote(row.getAttribute("content-desc")));
                say("anything mentioning a status: " + descsContaining("ctive"));
                say("list header: " + quote(countLine()));
            });

            step("submit with a name only", () -> {
                tapId("scrapPage_addBtn");
                awaitText("Add New Scrap Item", 15);
                type("scrapForm_nameField", "MandatoryProbe");
                tapStartsWith("Submit");
                dump("probe-scrap-name-only-submit");
                say("name only -> " + shortDescs());
            });

            step("close the form with unsaved changes", () -> {
                tapId("popupTitle_close");
                dump("probe-scrap-close-unsaved");
                say("after the close X -> " + shortDescs());
                tapStartsWith("Yes, Exit");
                awaitText("All Scraps In The Unit", 15);
                say("back on the list: " + quote(countLine()));
            });

            step("swipe reveals the row actions", () -> {
                swipeRowOpen(firstRow());
                dismissActionMenusIfOpen();
                if (!present("scrapCard_editBtn_null")) {
                    say("no Edit button yet; swiping once more");
                    swipeRowOpen(firstRow());
                    dismissActionMenusIfOpen();
                }
                dump("probe-scrap-row-actions");
                say("after the swipe: " + shortDescs());
                say("row action ids: " + idsMatching("scrapCard_(edit|delete)Btn.*"));
            });

            step("Edit form", () -> {
                tapId("scrapCard_editBtn_null");
                awaitText("Edit Scrap Item", 20);
                dump("probe-scrap-edit-open");
                labels("as Edit opens");
                say("record id on the form: " + quote(recordId()));
                say("name field class=" + attr("scrapForm_nameField", "class")
                        + " enabled=" + attr("scrapForm_nameField", "enabled"));
            });

            step("is Scrap Type live on Edit", () -> probeDropdown("Scrap Type"));
            step("is Matrics live on Edit", () -> probeDropdown("Matrics"));
            step("is UOM live on Edit", () -> probeDropdown("UOM"));

            step("leave Edit", () -> {
                tapId("popupTitle_close");
                dump("probe-scrap-edit-closed");
                say("after the close X: " + shortDescs());
            });

            step("Sort", () -> {
                tapId("scrapPage_sortBtn");
                dump("probe-scrap-sort");
                say("Sort shows: " + shortDescs());
                say("has popupTitle_close: " + present("popupTitle_close"));
                closeWhateverIsOpen();
            });

            step("Filter", () -> {
                tapId("scrapPage_filterBtn");
                dump("probe-scrap-filter");
                say("Filter shows: " + shortDescs());
                say("has popupTitle_close: " + present("popupTitle_close"));
                say("filter widgets: " + idsMatching("filterWidget_.*"));
                closeWhateverIsOpen();
            });

            step("Search", () -> {
                tapId("scrapPage_searchBtn");
                dump("probe-scrap-search");
                say("Search shows: " + shortDescs());
                say("search ids: " + idsMatching(".*[sS]earch.*"));
            });
        } finally {
            base.quitDriver();
        }
    }

    /** A dropdown is live when tapping it raises the menu's full-screen Dismiss barrier. */
    private void probeDropdown(String prefix) {
        String before = labelOf(prefix);
        tapStartsWith(prefix);
        boolean opened = menuIsOpen();
        say(prefix + " reads " + quote(before) + "; a menu opened: " + opened);
        if (opened) {
            say(prefix + " offers: " + String.join(", ", visibleOptions()));
            dump("probe-scrap-edit-" + prefix.replaceAll("[^A-Za-z]", "").toLowerCase());
            dismissMenu();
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

    private boolean menuIsOpen() {
        return !driver.findElements(
                AppiumBy.androidUIAutomator("new UiSelector().description(\"Dismiss\")")).isEmpty();
    }

    private void dismissMenu() {
        Rectangle box = menuBox();
        int x = box.getX() > 60 ? box.getX() / 2 : 30;
        int y = box.getY() > 200 ? box.getY() / 2 : 200;
        act.tapAtRealistic(x, y);
        say("dismissed with a tap at " + x + "," + y + "; still open: " + menuIsOpen());
    }

    private Rectangle menuBox() {
        int left = 9999, right = 0, top = 9999, bottom = 0;
        for (WebElement b : driver.findElements(
                AppiumBy.androidUIAutomator("new UiSelector().className(\"android.widget.Button\")"))) {
            if ("Dismiss".equals(b.getAttribute("content-desc"))) continue;
            Rectangle r = b.getRect();
            left = Math.min(left, r.getX());
            right = Math.max(right, r.getX() + r.getWidth());
            top = Math.min(top, r.getY());
            bottom = Math.max(bottom, r.getY() + r.getHeight());
        }
        return new Rectangle(left, top, bottom - top, right - left);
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

    private String idsMatching(String pattern) {
        List<String> out = new ArrayList<>();
        for (WebElement e : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"" + pattern + "\")"))) {
            String desc = e.getAttribute("content-desc");
            out.add(e.getAttribute("resource-id")
                    + (desc == null || desc.isEmpty() ? "" : "=" + quote(desc))
                    + " selected=" + e.getAttribute("selected"));
        }
        return out.isEmpty() ? "(none)" : String.join(" | ", out);
    }

    private String descsContaining(String needle) {
        List<String> out = new ArrayList<>();
        for (String node : driver.getPageSource().split("<")) {
            String desc = between(node, "content-desc=\"", "\"");
            if (desc.contains(needle) && !out.contains(desc)) out.add(flat(desc));
        }
        return out.isEmpty() ? "(nothing)" : String.join(" | ", out);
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

    private String countLine() {
        for (String node : driver.getPageSource().split("<")) {
            String desc = between(node, "content-desc=\"", "\"");
            if (desc.contains("All Scraps In The Unit")) return desc;
        }
        return "(not on the list screen)";
    }

    private WebElement firstRow() {
        return driver.findElement(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"scrapCard_item_.*\")"));
    }

    private void swipeRowOpen(WebElement row) {
        new utilities.SwipeHelper(driver).swipeRightToLeft(row);
        say("swiped the row right to left");
    }

    /** A long press lands on the Action Menus sheet instead; its Scrim is how to leave. */
    private void dismissActionMenusIfOpen() {
        List<WebElement> scrim = driver.findElements(
                AppiumBy.androidUIAutomator("new UiSelector().description(\"Scrim\")"));
        if (scrim.isEmpty()) return;
        say("the Action Menus sheet opened instead; tapping the Scrim at the top");
        act.tapAtRealistic(360, 120);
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

    private void closeWhateverIsOpen() {
        if (present("popupTitle_close")) {
            tapId("popupTitle_close");
            say("closed with popupTitle_close");
            return;
        }
        say("no popupTitle_close; screen reads: " + shortDescs());
    }

    private boolean present(String id) {
        return !driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceId(\"" + id + "\")")).isEmpty();
    }

    private String attr(String id, String name) { return byId(id).getAttribute(name); }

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

    private String flat(String v) { return v == null ? "(null)" : v.replace("\n", " ~ "); }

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

    private void tapId(String id) {
        act.tapElementRealistic(byId(id));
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

    private void say(String line) { System.out.println("[Edit] " + line); }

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
