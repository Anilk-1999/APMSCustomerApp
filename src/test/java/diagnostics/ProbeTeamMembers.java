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
import java.util.Set;

/**
 *   mvn test -Dtest=ProbeTeamMembers -Dudid=emulator-5554 -DdevicePin=1234
 *
 * Output: target/ids/teams-1*.xml plus [TM] lines. Never saves a team.
 */
public class ProbeTeamMembers {

    private static final Path OUT = Paths.get("target", "ids");
    private static final String P = "addPrrOperatorTeam_";
    private static final Set<String> KNOWN = Set.of("Add New Operator Team", "Submit", "Lead", "Collapse", "Expand",
            "Remove", "Operator *", "Level *", "Add Team Members", "*", "Search", "Add", "Configuration", "Operator Team");

    private AndroidDriver driver;

    @Test
    public void probeTeamMembers() throws Exception {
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
            tap(Locators.id(P + "addMemberBtn"), "add member");
            waitId(P + "memberOperatorField_0", 5);
            dump("10-member-0");
            nodes("member 0 added");

            tap(Locators.id(P + "memberOperatorField_0"), "Operator dropdown 0");
            settle();
            dump("11-operator-sheet");
            nodes("Operator dropdown open");
            String operator = pickFirstOption("operator");

            tap(Locators.id(P + "memberLevelField_0"), "Level dropdown 0");
            settle();
            dump("12-level-sheet");
            nodes("Level dropdown open");
            String level = pickFirstOption("level");
            System.out.println("[TM] picked operator=" + operator + " level=" + level);
            dump("13-member-0-filled");
            nodes("member 0 filled");

            tap(Locators.id(P + "addMemberBtn"), "add member 2");
            waitId(P + "memberHeader_1", 5);
            dump("14-member-1-added");
            nodes("member 1 added");

            tap(Locators.id(P + "memberLeadBtn_1"), "Lead on member 1");
            settle();
            dump("15-lead-moved");
            nodes("after tapping Lead on member 1");

            tap(Locators.id(P + "memberRemoveBtn_1"), "Remove member 1");
            settle();
            dump("16-member-1-removed");
            nodes("after removing member 1");

            tap(Locators.id(P + "memberRemoveBtn_0"), "Remove member 0");
            settle();
            WebElement name = driver.findElement(Locators.id(P + "nameField"));
            new ActionHelper(driver).tapElementRealistic(name);
            name.sendKeys("ProbeTeamNoMembers");
            new ActionHelper(driver).tapElementRealistic(driver.findElement(AppiumBy.accessibilityId("Add New Operator Team")));
            settle();
            tap(Locators.id(P + "submitBtn"), "Submit with a name and no members");
            settle();
            dump("17-no-members-submit");
            nodes("Submit with a name and no members");

            System.out.println("[TM] Add popup still open: " + !driver.findElements(AppiumBy.accessibilityId("Add New Operator Team")).isEmpty());
            if (!driver.findElements(AppiumBy.accessibilityId("Add New Operator Team")).isEmpty()) {
                tap(Locators.id("prrOperatorTeamTitle_closeBtn"), "Close X");
                settle();
                nodes("after Close X");
                List<WebElement> exit = driver.findElements(Locators.id("backPop_confirmExitBtn"));
                if (!exit.isEmpty()) new ActionHelper(driver).tapElementRealistic(exit.get(0));
            } else {
                System.out.println("[TM] WARNING: the popup closed — a team named ProbeTeamNoMembers may have been saved");
            }
        } finally {
            base.quitDriver();
        }
    }

    private String pickFirstOption(String what) {
        for (String node : driver.getPageSource().split("<")) {
            String desc = attr(node, "content-desc");
            String id = attr(node, "resource-id");
            if (!"true".equals(attr(node, "clickable")) || desc.isEmpty() || KNOWN.contains(desc)) continue;
            if (id.startsWith("com.android") || id.startsWith(P) || id.startsWith("prrOperatorTeam") || id.startsWith("bottomBar")) continue;
            if (desc.contains("notification") || desc.matches("(?i)back|home|overview")) continue;
            System.out.println("[TM] picking " + what + " option: '" + desc.replace("&#10;", " / ") + "' id=" + id);
            List<WebElement> found = driver.findElements(AppiumBy.accessibilityId(desc.replace("&#10;", "\n").replace("&amp;", "&")));
            if (found.isEmpty()) {
                System.out.println("[TM] could not re-find that option");
                return null;
            }
            new ActionHelper(driver).tapElementRealistic(found.get(0));
            settle();
            return desc;
        }
        System.out.println("[TM] no " + what + " option found");
        return null;
    }

    private void tap(By locator, String what) {
        List<WebElement> found;
        try {
            found = new WebDriverWait(driver, Duration.ofSeconds(8)).pollingEvery(Duration.ofMillis(300))
                    .until(d -> d.findElements(locator).isEmpty() ? null : d.findElements(locator));
        } catch (Exception e) {
            throw new IllegalStateException("No " + what + " on screen (" + locator + ")");
        }
        new ActionHelper(driver).tapElementRealistic(found.get(0));
        System.out.println("[TM] tapped " + what);
    }

    private void settle() {
        String before = driver.getPageSource();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3)).pollingEvery(Duration.ofMillis(300))
                    .until(d -> !d.getPageSource().equals(before));
        } catch (Exception unchanged) {
            System.out.println("[TM] (screen did not change)");
        }
    }

    private void waitDesc(String desc, int secs) {
        new WebDriverWait(driver, Duration.ofSeconds(secs)).until(d -> !d.findElements(AppiumBy.accessibilityId(desc)).isEmpty());
    }

    private void waitId(String id, int secs) {
        new WebDriverWait(driver, Duration.ofSeconds(secs)).until(d -> !d.findElements(Locators.id(id)).isEmpty());
    }

    private void nodes(String tag) {
        System.out.println("[TM] --- " + tag + " ---");
        for (String node : driver.getPageSource().split("<")) {
            String rid = attr(node, "resource-id");
            String desc = attr(node, "content-desc");
            String text = attr(node, "text");
            String hint = attr(node, "hint");
            if (rid.startsWith("com.android") || rid.startsWith("com.google") || rid.startsWith("android:") || desc.contains("notification")) continue;
            if (rid.isEmpty() && desc.isEmpty() && text.isEmpty() && hint.isEmpty()) continue;
            System.out.println("[TM]    " + tagName(node) + " id=" + rid + " desc=\"" + desc.replace("&#10;", " / ") + "\" text=\"" + text
                    + "\" hint=\"" + hint + "\" enabled=" + attr(node, "enabled") + " clickable=" + attr(node, "clickable")
                    + " selected=" + attr(node, "selected") + " checked=" + attr(node, "checked") + " bounds=" + attr(node, "bounds"));
        }
    }

    private void dump(String screen) throws Exception {
        Files.writeString(OUT.resolve("teams-" + screen + ".xml"), driver.getPageSource());
        System.out.println("[TM] wrote teams-" + screen + ".xml");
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
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[TM] login: " + login.isLoginSuccessful());
    }
}
