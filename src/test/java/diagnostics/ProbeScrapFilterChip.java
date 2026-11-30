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
 * A filter chip reports selected=false after it is tapped. Either the tap does nothing, or only
 * the attribute lies and the filter still applies. Apply it and read the list to tell them apart.
 *
 *   mvn -o test -Dtest=ProbeScrapFilterChip -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeScrapFilterChip {

    private AndroidDriver driver;
    private ActionHelper act;

    @Test
    public void doesTheChipDoAnything() throws Exception {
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

            say("unfiltered header: " + countLine());
            say("unfiltered rows: " + metrics());

            tapId("scrapPage_filterBtn");
            say("chips as the popup opens: " + chips());

            WebElement length = chipLabelled("Length");
            if (length == null) {
                say("there is no Length chip; the popup offers " + chips());
                return;
            }
            say("Length chip bounds " + length.getRect() + " class=" + length.getAttribute("class")
                    + " clickable=" + length.getAttribute("clickable"));
            act.tapElementRealistic(length);
            say("chips after one tap: " + chips());

            WebElement again = chipLabelled("Length");
            if (again != null) {
                org.openqa.selenium.Rectangle box = again.getRect();
                act.tapAtRealistic(box.getX() + box.getWidth() / 2, box.getY() + box.getHeight() / 2);
                say("chips after a centre tap too: " + chips());
            }

            tapId("filterWidget_applyBtn");
            say("header after Apply: " + countLine());
            say("rows after Apply: " + metrics());
        } finally {
            base.quitDriver();
        }
    }

    private List<String> metrics() {
        List<String> out = new ArrayList<>();
        for (WebElement row : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"scrapCard_item_.*\")"))) {
            String[] lines = row.getAttribute("content-desc").split("\n");
            out.add(lines.length > 4 ? lines[1] + "=" + lines[4] : "(short row)");
        }
        return out;
    }

    private String chips() {
        List<String> out = new ArrayList<>();
        for (WebElement chip : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"filterWidget_filterChip_.*\")"))) {
            out.add(chip.getAttribute("content-desc")
                    + " selected=" + chip.getAttribute("selected")
                    + " checked=" + chip.getAttribute("checked"));
        }
        return String.join(" | ", out);
    }

    private WebElement chipLabelled(String label) {
        for (WebElement chip : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"filterWidget_filterChip_.*\")"))) {
            if (label.equals(chip.getAttribute("content-desc"))) {
                return chip;
            }
        }
        return null;
    }

    private String countLine() {
        for (String node : driver.getPageSource().split("<")) {
            int a = node.indexOf("content-desc=\"");
            if (a < 0) continue;
            int b = node.indexOf("\"", a + 14);
            if (b < 0) continue;
            String desc = node.substring(a + 14, b);
            if (desc.contains("All Scraps In The Unit")) return desc.replace("\n", " ~ ");
        }
        return "(not on the list screen)";
    }

    private void tapId(String id) {
        List<WebElement> found = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceId(\"" + id + "\")"));
        if (found.isEmpty()) {
            throw new IllegalStateException("No " + id + " on screen.");
        }
        act.tapElementRealistic(found.get(0));
        say("tapped " + id);
    }

    private void say(String line) { System.out.println("[Chip] " + line); }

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
