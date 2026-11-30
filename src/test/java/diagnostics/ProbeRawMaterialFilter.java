package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;

import java.util.List;

/**
 * What does the Active chip mean, and what does Apply do with it?
 *
 * A scenario tapped the chip and left the list showing zero records for every scenario after
 * it. Either the chip was already selected and the tap turned it OFF, or an empty selection
 * means "show nothing" rather than "show everything". The suite cannot filter safely — or clean
 * up after itself — until that is known.
 *
 *   mvn -o test -Dtest=ProbeRawMaterialFilter -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeRawMaterialFilter {

    @Test
    public void whatDoesTheChipDo() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Raw Materials");
            System.out.println("[Flt] count with no filter: " + countLine(driver));

            tap(driver, "rawMaterialPage_filterBtn", "Filter");
            describeChip(driver, "as the sheet opens");

            tapDesc(driver, "Active");
            describeChip(driver, "after one tap");

            tapDesc(driver, "Apply");
            System.out.println("[Flt] count after applying that: " + countLine(driver));

            // Put it back the way it was, and see which state shows every record again.
            tap(driver, "rawMaterialPage_filterBtn", "Filter");
            describeChip(driver, "reopened");
            tapDesc(driver, "Active");
            describeChip(driver, "after tapping it again");
            tapDesc(driver, "Apply");
            System.out.println("[Flt] count after tapping it back: " + countLine(driver));
        } finally {
            base.quitDriver();
        }
    }

    private void describeChip(AndroidDriver driver, String when) {
        List<WebElement> chips = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"filterWidget_filterChip_.*\")"));
        if (chips.isEmpty()) {
            System.out.println("[Flt] " + when + ": no chips on screen");
            return;
        }
        for (WebElement chip : chips) {
            System.out.println("[Flt] " + when + ": id=" + chip.getAttribute("resource-id").replaceAll(".*/", "")
                    + " desc=" + chip.getAttribute("content-desc")
                    + " selected=" + chip.getAttribute("selected")
                    + " checked=" + chip.getAttribute("checked")
                    + " class=" + chip.getAttribute("class"));
        }
    }

    private String countLine(AndroidDriver driver) {
        for (String node : driver.getPageSource().split("<")) {
            String desc = between(node, "content-desc=\"", "\"");
            if (desc.contains("All Raw Materials In The Unit")) {
                return desc.replace("\n", " / ");
            }
        }
        return "(not on the list screen)";
    }

    private String between(String s, String open, String close) {
        int a = s.indexOf(open);
        if (a < 0) return "";
        int b = s.indexOf(close, a + open.length());
        return b < 0 ? "" : s.substring(a + open.length(), b);
    }

    private void tap(AndroidDriver driver, String id, String label) {
        List<WebElement> found = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceId(\"" + id + "\")"));
        if (found.isEmpty()) {
            throw new IllegalStateException("No " + label + " on screen.");
        }
        new ActionHelper(driver).tapElementRealistic(found.get(0));
        System.out.println("[Flt] tapped " + label);
    }

    private void tapDesc(AndroidDriver driver, String desc) {
        List<WebElement> found = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().description(\"" + desc + "\")"));
        if (found.isEmpty()) {
            throw new IllegalStateException("Nothing on screen reads \"" + desc + "\".");
        }
        new ActionHelper(driver).tapElementRealistic(found.get(0));
        System.out.println("[Flt] tapped \"" + desc + "\"");
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) {
            System.out.println("[Flt] already logged in");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[Flt] login: " + login.isLoginSuccessful());
    }
}
