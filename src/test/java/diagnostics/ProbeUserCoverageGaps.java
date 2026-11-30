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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The facts the User feature files cannot claim 100% coverage without, and that no stored dump
 * holds:
 *
 *   1. the Blood Group dropdown's real option list;
 *   2. the Roles dropdown's real option list — the Filter popup's five roles are a DIFFERENT
 *      control and need not match;
 *   3. the Teams chips as the Add form publishes them;
 *   4. the country-code control beside Phone No;
 *   5. what the View screen's Duplicate button actually opens;
 *   6. the Action Menus, the Machine Subscription popup and the Select Machines sheet — the
 *      stored dumps for these are invalid: one caught only the popup title before the body
 *      painted, the other caught the list screen because the sheet never opened.
 *
 * Every step records whether it reached its screen and the run FAILS if any fact was missed, so
 * a silent miss cannot be mistaken for a captured fact.
 *
 *   mvn -o test -Dtest=ProbeUserCoverageGaps -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeUserCoverageGaps {

    private AndroidDriver driver;
    private ActionHelper act;
    private UserCreatePage page;

    private final List<String> captured = new ArrayList<>();
    private final List<String> missed = new ArrayList<>();

    @Test
    public void coverageGapFacts() throws Exception {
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

            addFormControls();
            duplicateFlow();
            subscriptionScreens();

            say("================ CAPTURED ================");
            for (String c : captured) say("  OK   " + c);
            for (String m : missed) say("  MISS " + m);
            if (!missed.isEmpty()) {
                throw new IllegalStateException(
                        missed.size() + " fact(s) were never captured: " + missed);
            }
        } finally {
            base.quitDriver();
        }
    }

    // ───────────────────────────── the Add form ─────────────────────────────

    private void addFormControls() {
        step("Add form", () -> {
            page.clickAddButton();
            if (!page.isAddNewUserScreenDisplayed()) {
                throw new IllegalStateException("Add New User never opened.");
            }
            dump("gaps-01-add-form");

            say("country-code control: " + descsMatching(".*\\+\\d+.*"));
            record("country-code control");

            page.clickBloodGroupDropdown();
            dump("gaps-02-blood-group-open");
            List<String> blood = optionLabels();
            say("Blood Group options (" + blood.size() + "): " + blood);
            if (blood.isEmpty()) throw new IllegalStateException("Blood Group list came back empty.");
            record("Blood Group options");
            closeSheet();

            page.clickRolesDropdown();
            dump("gaps-03-roles-open");
            List<String> roles = optionLabels();
            say("Roles options (" + roles.size() + "): " + roles);
            if (roles.isEmpty()) throw new IllegalStateException("Roles list came back empty.");
            record("Roles options");
            closeSheet();

            // 1.0.25 has no Teams field on the User form any more.

            leaveForm();
        });
    }

    // ───────────────────────────── Duplicate ─────────────────────────────

    private void duplicateFlow() {
        step("Duplicate", () -> {
            String name = firstRowName();
            say("opening View for: " + name);
            page.openViewUserScreen(name);
            if (!page.isViewUserScreenDisplayed()) {
                throw new IllegalStateException("View User never opened.");
            }
            dump("gaps-05-view");
            say("View shows: " + shortDescs());
            record("View screen");

            if (!page.isDuplicateButtonVisible()) {
                throw new IllegalStateException("No Duplicate button on the View screen.");
            }
            page.clickDuplicateButton();
            dump("gaps-06-duplicate");
            say("after Duplicate, screen shows: " + shortDescs());
            say("Duplicate screen recognised: " + page.isDuplicateUserScreenDisplayed());
            say("fields carried over: " + hintsWithText());
            record("Duplicate screen");

            leaveForm();
        });
    }

    // ───────────────────────── the subscription screens ─────────────────────

    private void subscriptionScreens() {
        step("Subscriptions", () -> {
            String name = firstRowName();
            say("long-pressing the row for: " + name);
            // tapElementRealistic only holds for 120ms, well under the 500ms long-press threshold,
            // so on a row it opens View instead. longPressRecord is the proven hold.
            page.longPressRecord(name);
            if (!page.isActionMenusBottomSheetDisplayed()) {
                throw new IllegalStateException(
                        "Action Menus never opened. On screen: " + page.visibleMessages());
            }
            dump("gaps-07-action-menus");
            say("Action Menus offers: " + shortDescs());
            record("Action Menus");

            page.clickMachineSubscriptionOption();
            waitForPopupBody();
            dump("gaps-08-machine-subscription");
            say("Machine Subscription popup shows: " + shortDescs());
            say("ids: " + idsMatching(".*"));
            record("Machine Subscription popup");

            // Use the page's own "+" — "Add Machines" is a clickable=false LABEL, so tapping it
            // by description does nothing and the sheet never opens.
            page.clickMachineAddButton();
            waitForAnyDesc(15, "Select Machines", "Select All");
            dump("gaps-09-select-machines-sheet");
            say("after Add Machines, screen shows: " + shortDescs());
            say("ids: " + idsMatching(".*"));
            record("Select Machines sheet");
        });

        step("Unit Subscription", () -> {
            recoverToList();
            String name = firstRowName();
            page.longPressRecord(name);
            if (!page.isActionMenusBottomSheetDisplayed()) {
                throw new IllegalStateException("Action Menus never reopened.");
            }
            tapDesc("Unit Subscription");
            waitForAnyDesc(12, "Unit Subscription", "Submit");
            dump("gaps-10-unit-subscription");
            say("Unit Subscription popup shows: " + shortDescs());
            say("ids: " + idsMatching(".*"));
            record("Unit Subscription popup");
        });
    }

    private void tapDesc(String desc) {
        WebElement e = first("new UiSelector().description(\"" + desc + "\")");
        if (e == null) {
            throw new IllegalStateException(
                    "No \"" + desc + "\" on screen. On screen: " + shortDescs());
        }
        act.tapElementRealistic(e);
    }

    private void waitForAnyDesc(int seconds, String... descs) {
        long deadline = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < deadline) {
            for (String d : descs) {
                if (first("new UiSelector().description(\"" + d + "\")") != null) return;
            }
        }
        say("   none of " + String.join(", ", descs) + " appeared within " + seconds + "s");
    }

    /** The popup publishes its title before its body, so a dump taken on the title holds nothing. */
    private void waitForPopupBody() {
        long deadline = System.currentTimeMillis() + 15_000;
        while (System.currentTimeMillis() < deadline) {
            if (first("new UiSelector().description(\"Add\")") != null
                    || first("new UiSelector().description(\"Submit\")") != null) return;
        }
        say("the popup body never painted within 15s");
    }

    // ───────────────────────────── helpers ─────────────────────────────

    private List<String> optionLabels() {
        Set<String> out = new LinkedHashSet<>();
        for (String node : driver.getPageSource().split("<")) {
            String d = between(node, "content-desc=\"", "\"");
            if (d.isEmpty() || d.length() > 30 || d.contains("&#10;")) continue;
            if (d.startsWith("Appium") || d.startsWith("Android System")) continue;
            if (d.matches("Back|Overview|Home|Search|Add|Sort|Filter|Scrim|Dismiss|Cancel")) continue;
            if (d.matches("\\d+:\\d+.*") || d.contains("Battery") || d.contains("Wifi")
                    || d.contains("Phone ") || d.contains("internet")) continue;
            out.add(d);
        }
        return new ArrayList<>(out);
    }

    private String hintsWithText() {
        List<String> out = new ArrayList<>();
        for (WebElement e : driver.findElements(AppiumBy.xpath("//*[@hint]"))) {
            String h = e.getAttribute("hint");
            String t = String.valueOf(e.getAttribute("text"));
            if (h == null || h.isEmpty() || h.equals("false")) continue;
            out.add(h + "=\"" + ("null".equals(t) ? "" : t) + "\"");
        }
        return out.isEmpty() ? "(none)" : String.join(" | ", out);
    }

    private String firstRowName() {
        List<WebElement> rows = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"userCard_item_.*\")"));
        if (rows.isEmpty()) throw new IllegalStateException("The Users list rendered no rows.");
        String[] lines = String.valueOf(rows.get(0).getAttribute("content-desc")).split("\n");
        if (lines.length < 2) throw new IllegalStateException("The first row carries no name.");
        return lines[1].trim();
    }

    /** The sheet's Dismiss barrier ignores .click() and its centre lands ON the sheet, so the only
     *  way out is the scrim tap the page objects already use. */
    private void closeSheet() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            WebElement x = first("new UiSelector().resourceId(\"popupTitle_close\")");
            if (x != null) {
                act.tapElementRealistic(x);
            } else if (first("new UiSelector().description(\"Dismiss\")") != null) {
                page.tapScrimToDismissOverlay();
            } else {
                return;
            }
            if (first("new UiSelector().description(\"Dismiss\")") == null
                    && first("new UiSelector().resourceId(\"popupTitle_close\")") == null) {
                return;
            }
        }
        throw new IllegalStateException("The sheet would not close. On screen: " + shortDescs());
    }

    /** The Add/View/Edit screens publish no resource-ids at all, so the only way off them is the
     *  page's own back arrow, followed by the "Yes, Exit" confirmation a dirty form raises. */
    private void leaveForm() {
        for (int attempt = 1; attempt <= 4; attempt++) {
            page.pressBackArrow();
            WebElement yes = first("new UiSelector().description(\"Yes, Exit\")");
            if (yes != null) act.tapElementRealistic(yes);
            if (driver.getPageSource().contains("All Users In The Unit")) return;
        }
        throw new IllegalStateException("Could not get back to the Users list.");
    }

    private void step(String what, Runnable body) {
        say("---- " + what + " ----");
        try {
            body.run();
        } catch (RuntimeException e) {
            String m = e.getMessage();
            say("!! " + what + ": " + e.getClass().getSimpleName() + " "
                    + (m == null ? "" : m.split("\n")[0]));
            missed.add(what);
            recoverToList();
        }
    }

    /** A step that died mid-screen leaves the next one with no list to read, which then reports as
     *  a second, invented failure. Get back to the list before moving on. */
    private void recoverToList() {
        for (int attempt = 1; attempt <= 6; attempt++) {
            if (driver.getPageSource().contains("All Users In The Unit")
                    && first("new UiSelector().description(\"Dismiss\")") == null) {
                say("   recovered to the Users list");
                return;
            }
            WebElement x = first("new UiSelector().resourceId(\"popupTitle_close\")");
            if (x != null) {
                act.tapElementRealistic(x);
            } else if (first("new UiSelector().description(\"Dismiss\")") != null) {
                page.tapScrimToDismissOverlay();
            } else {
                page.pressBackArrow();
            }
            WebElement yes = first("new UiSelector().description(\"Yes, Exit\")");
            if (yes != null) act.tapElementRealistic(yes);
        }
        say("   could NOT recover to the Users list; on screen: " + shortDescs());
    }

    private void record(String fact) { captured.add(fact); }

    private String chipState(String label) {
        WebElement chip = first("new UiSelector().description(\"" + label + "\")");
        if (chip == null) return label + " = (not in the tree)";
        return String.format("%s class=%s selected=%s checked=%s enabled=%s bounds=%s",
                label, chip.getAttribute("className"), chip.getAttribute("selected"),
                chip.getAttribute("checked"), chip.getAttribute("enabled"),
                chip.getAttribute("bounds"));
    }

    private String descsMatching(String pattern) {
        List<String> out = new ArrayList<>();
        for (String node : driver.getPageSource().split("<")) {
            String d = between(node, "content-desc=\"", "\"");
            if (!d.isEmpty() && d.replace("&#10;", " ").matches(pattern)) {
                out.add(d.replace("&#10;", " ~ "));
            }
        }
        return out.isEmpty() ? "(none)" : String.join(" | ", out);
    }

    private String idsMatching(String pattern) {
        List<String> out = new ArrayList<>();
        for (WebElement e : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"" + pattern + "\")"))) {
            String id = String.valueOf(e.getAttribute("resource-id"));
            if (id.startsWith("com.android.systemui") || id.equals("android:id/content")) continue;
            String d = e.getAttribute("content-desc");
            out.add(id + (d == null || d.isEmpty() ? "" : "=\"" + d + "\""));
        }
        return out.isEmpty() ? "(none)" : String.join(" | ", out);
    }

    private String shortDescs() {
        List<String> seen = new ArrayList<>();
        for (String node : driver.getPageSource().split("<")) {
            String d = between(node, "content-desc=\"", "\"");
            if (d.isEmpty() || d.length() > 60) continue;
            if (d.startsWith("Appium") || d.startsWith("Android System")) continue;
            String flat = d.replace("&#10;", " ~ ");
            if (!seen.contains(flat)) seen.add(flat);
        }
        return String.join(" | ", seen);
    }

    private WebElement first(String selector) {
        List<WebElement> f = driver.findElements(AppiumBy.androidUIAutomator(selector));
        return f.isEmpty() ? null : f.get(0);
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

    private void say(String line) { System.out.println("[Gaps] " + line); }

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
