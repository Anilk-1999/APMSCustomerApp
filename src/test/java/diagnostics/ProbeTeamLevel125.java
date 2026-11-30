package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;
import utilities.Locators;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;

/**
 * Build 1.0.25: what a team member's Level is now (the help text says "The level shown is the operator's own, set on
 * the Operator form"). Opens Add New Operator Team, adds a member, picks an operator, shows the member's Level, taps
 * the Level, and closes the popup with its X. Never taps Submit, so no team is saved.
 * The password is the one the login feature uses, unless -DloginPassword is given.
 *
 *   mvn surefire:test -Dtest=ProbeTeamLevel125 -Dudid=<serial> -DloginEmail=<account>
 *
 * Output: [TL] lines plus target/ids/teams125-*.xml.
 */
public class ProbeTeamLevel125 {

    private static final Path OUT = Paths.get("target", "ids");
    private static final String P = "addPrrOperatorTeam_";

    private AndroidDriver driver;

    @Test
    public void probeTeamLevel() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        try {
            Files.createDirectories(OUT);
            new utilities.AuthGate(driver).clearIfShowing(60);
            login();
            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Operator Team");

            tap(Locators.id("prrOperatorTeams_addBtn"), "Add");
            waitDesc("Add New Operator Team", 10);
            settle();
            dump("1-add-popup");
            nodes("Add popup open");

            tap(Locators.id(P + "addMemberBtn"), "add member");
            waitId(P + "memberOperatorField_0", 5);
            dump("2-member-0-added");
            nodes("member 0 added (no operator yet)");

            tap(Locators.id(P + "memberLevelField_0"), "Level of member 0 before an operator is picked");
            settle();
            dump("3-level-tapped-empty");
            nodes("after tapping Level with no operator");
            closeMenuIfOpen();

            // Which member fields complain when the member is empty. Team Name is required, so with it empty the
            // app cannot save - checked first, and skipped if the name field holds anything.
            String name = driver.findElement(Locators.id(P + "nameField")).getAttribute("text");
            if (name == null || name.isEmpty() || name.startsWith("Team Name")) {
                tap(Locators.id(P + "submitBtn"), "Submit with an empty Team Name and an empty member");
                settle();
                dump("3b-submit-empty");
                nodes("after Submit with an empty name and an empty member");
            } else {
                System.out.println("[TL] Team Name holds '" + name + "' - Submit skipped");
            }

            tap(Locators.id(P + "memberOperatorField_0"), "Operator dropdown 0");
            settle();
            dump("4-operator-menu");
            nodes("Operator menu open");
            String operator = pickFirstOption();
            System.out.println("[TL] picked operator: " + operator);
            dump("5-member-0-filled");
            nodes("member 0 after picking an operator");

            tap(Locators.id(P + "memberLevelField_0"), "Level of member 0 after the operator");
            settle();
            dump("6-level-tapped-filled");
            nodes("after tapping Level with an operator");
            closeMenuIfOpen();
        } finally {
            try {
                if (!driver.findElements(AppiumBy.accessibilityId("Add New Operator Team")).isEmpty()) {
                    tap(Locators.id("prrOperatorTeamTitle_closeBtn"), "Close X");
                    settle();
                    List<WebElement> exit = driver.findElements(Locators.id("backPop_confirmExitBtn"));
                    if (!exit.isEmpty()) new ActionHelper(driver).tapElementRealistic(exit.get(0));
                    settle();
                    System.out.println("[TL] popup closed: "
                            + driver.findElements(AppiumBy.accessibilityId("Add New Operator Team")).isEmpty());
                } else {
                    System.out.println("[TL] WARNING: the Add popup was not open at the end - check the team list");
                }
            } finally {
                base.quitDriver();
            }
        }
    }

    /** A menu over the popup leaves a Dismiss scrim; tap outside it (above the menu) to close it. */
    private void closeMenuIfOpen() {
        if (driver.findElements(Locators.SCRIM_DISMISS).isEmpty()) {
            System.out.println("[TL] no menu opened");
            return;
        }
        System.out.println("[TL] a menu opened");
        int w = driver.manage().window().getSize().getWidth();
        new ActionHelper(driver).tapAtRealistic(w / 2, 250);
        settle();
        System.out.println("[TL] menu closed: " + driver.findElements(Locators.SCRIM_DISMISS).isEmpty());
    }

    private String pickFirstOption() {
        for (WebElement b : driver.findElements(By.className("android.widget.Button"))) {
            String desc = b.getAttribute("content-desc");
            if (desc == null || desc.isEmpty() || desc.matches("(?s)(Dismiss|Submit|Lead|Collapse|Expand|Remove|Add.*)")) continue;
            System.out.println("[TL] picking option: '" + desc.replace("\n", " / ") + "'");
            new ActionHelper(driver).tapElementRealistic(b);
            settle();
            return desc;
        }
        System.out.println("[TL] no option found");
        return null;
    }

    private void tap(By locator, String what) {
        List<WebElement> found;
        try {
            found = new WebDriverWait(driver, Duration.ofSeconds(8)).pollingEvery(Duration.ofMillis(300))
                    .until(d -> d.findElements(locator).isEmpty() ? null : d.findElements(locator));
        } catch (Exception e) {
            System.out.println("[TL] No " + what + " on screen (" + locator + ")");
            return;
        }
        new ActionHelper(driver).tapElementRealistic(found.get(0));
        System.out.println("[TL] tapped " + what);
    }

    private void settle() {
        String before = driver.getPageSource();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3)).pollingEvery(Duration.ofMillis(300))
                    .until(d -> !d.getPageSource().equals(before));
        } catch (Exception unchanged) {
            System.out.println("[TL] (screen did not change)");
        }
    }

    private void waitDesc(String desc, int secs) {
        new WebDriverWait(driver, Duration.ofSeconds(secs)).until(d -> !d.findElements(AppiumBy.accessibilityId(desc)).isEmpty());
    }

    private void waitId(String id, int secs) {
        new WebDriverWait(driver, Duration.ofSeconds(secs)).until(d -> !d.findElements(Locators.id(id)).isEmpty());
    }

    private void nodes(String tag) {
        System.out.println("[TL] --- " + tag + " ---");
        for (String node : driver.getPageSource().split("<")) {
            String rid = attr(node, "resource-id");
            String desc = attr(node, "content-desc");
            String text = attr(node, "text");
            String hint = attr(node, "hint");
            if (rid.startsWith("com.android") || rid.startsWith("android:") || desc.contains("notification")) continue;
            if (rid.isEmpty() && desc.isEmpty() && text.isEmpty() && hint.isEmpty()) continue;
            System.out.println("[TL]    " + tagName(node) + " id=" + rid + " desc=\"" + desc.replace("&#10;", " / ")
                    + "\" text=\"" + text + "\" hint=\"" + hint + "\" enabled=" + attr(node, "enabled")
                    + " clickable=" + attr(node, "clickable") + " bounds=" + attr(node, "bounds"));
        }
    }

    private void dump(String screen) throws Exception {
        Files.writeString(OUT.resolve("teams125-" + screen + ".xml"), driver.getPageSource());
    }

    private static String attr(String node, String name) {
        String open = " " + name + "=\"";
        int a = node.indexOf(open);
        if (a < 0) return "";
        int b = node.indexOf('"', a + open.length());
        return b < 0 ? "" : node.substring(a + open.length(), b);
    }

    private static String tagName(String node) {
        int sp = node.indexOf(' ');
        String t = sp < 0 ? node : node.substring(0, sp);
        return t.substring(t.lastIndexOf('.') + 1);
    }

    private void login() {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) return;
        login.prepareLoginForm();
        login.enterEmail(hooks.AppHooks.LOGIN_EMAIL);
        login.enterPassword(System.getProperty("loginPassword", "1234"));
        login.clickLogin();
        System.out.println("[TL] login: " + login.isLoginSuccessful());
    }
}
