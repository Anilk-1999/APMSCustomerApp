package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * What the Sort and Filter sheets really hold, and how either of them closes.
 *
 * The suite's marker for "the sheet is open" was wrong — Sort carries no "Sort By" caption and no
 * "Dismiss" scrim — which also made the matching "is closed" check unable to fail. Both need a
 * marker read off the real screen, and a way out that can be proved.
 *
 *   mvn -o test -Dtest=ProbeRawMaterialSortFilter -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeRawMaterialSortFilter {

    private static final Path OUT_DIR = Paths.get("target", "ids");

    @Test
    public void whatDoTheSheetsHold() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.createDirectories(OUT_DIR);
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Raw Materials");

            probeSheet(driver, "Sort", "rawMaterialPage_sortBtn");
            probeSheet(driver, "Filter", "rawMaterialPage_filterBtn");
        } finally {
            base.quitDriver();
        }
    }

    private void probeSheet(AndroidDriver driver, String kind, String buttonId) throws Exception {
        tap(driver, buttonId, "the " + kind + " button");
        dump(driver, "rawmat-" + kind.toLowerCase() + "-open");
        System.out.println("[SF] " + kind + " sheet, every node that carries an id or a label:");
        print(driver);

        // Way out 1: the scrim strip above the sheet.
        org.openqa.selenium.Dimension screen = driver.manage().window().getSize();
        new ActionHelper(driver).tapAtRealistic(screen.getWidth() / 2, (int) (screen.getHeight() * 0.12));
        boolean goneByScrim = !driver.getPageSource().contains("Apply");
        System.out.println("[SF] " + kind + " closed by a tap above it: " + goneByScrim);

        if (!goneByScrim) {
            // Way out 2: whatever close control it carries.
            for (String id : List.of("popupTitle_close", "bottomSheet_close")) {
                List<WebElement> close = driver.findElements(AppiumBy.androidUIAutomator(
                        "new UiSelector().resourceId(\"" + id + "\")"));
                if (!close.isEmpty()) {
                    new ActionHelper(driver).tapElementRealistic(close.get(0));
                    System.out.println("[SF] " + kind + " closed by " + id + ": "
                            + !driver.getPageSource().contains("Apply"));
                    break;
                }
            }
        }
        System.out.println("[SF] back on the list: "
                + driver.getPageSource().contains("All Raw Materials In The Unit"));
    }

    private void print(AndroidDriver driver) {
        for (String node : driver.getPageSource().split("<")) {
            String desc = between(node, "content-desc=\"", "\"");
            String rid  = between(node, "resource-id=\"", "\"");
            if ((desc.isEmpty() && rid.isEmpty()) || rid.startsWith("com.android.systemui")) {
                continue;
            }
            System.out.println("[SF]     id=" + rid.replaceAll(".*/", "")
                    + " desc=\"" + desc.replace("\n", " | ") + "\""
                    + " class=" + between(node, "class=\"", "\"")
                    + " bounds=" + between(node, "bounds=\"", "\""));
        }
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
        System.out.println("[SF] tapped " + label);
    }

    private void dump(AndroidDriver driver, String name) throws Exception {
        Path file = OUT_DIR.resolve(name + ".xml");
        Files.writeString(file, driver.getPageSource());
        System.out.println("[SF] wrote " + file.getFileName());
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) {
            System.out.println("[SF] already logged in");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[SF] login: " + login.isLoginSuccessful());
    }
}
