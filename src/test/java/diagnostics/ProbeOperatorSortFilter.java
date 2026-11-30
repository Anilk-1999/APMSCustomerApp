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
 * What the Operators list's Sort and Filter popups really hold.
 *
 * The list screen publishes operatorPage_sortBtn and operatorPage_filterBtn, but no scenario has
 * ever opened either, so the sortable fields and the filter chips are unknown. The equivalent
 * Users popups are built from SHARED widget ids (filterWidget_applyBtn, filterWidget_filterChip_*,
 * popupTitle_close) and only their LABELS differ per module — this reads Operator's labels off the
 * real screen so the scenarios can name them instead of guessing.
 *
 *   mvn -o test -Dtest=ProbeOperatorSortFilter -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeOperatorSortFilter {

    private static final Path OUT_DIR = Paths.get("target", "ids");

    @Test
    public void whatDoTheOperatorPopupsHold() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.createDirectories(OUT_DIR);
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Operators");

            probePopup(driver, "Sort", "operatorPage_sortBtn");
            probePopup(driver, "Filter", "operatorPage_filterBtn");
        } finally {
            base.quitDriver();
        }
    }

    private void probePopup(AndroidDriver driver, String kind, String buttonId) throws Exception {
        tap(driver, buttonId, "the " + kind + " button");
        dump(driver, "operators-" + kind.toLowerCase() + "-open");
        System.out.println("[SF] " + kind + " popup, every node that carries an id or a label:");
        print(driver);

        System.out.println("[SF] --- " + kind + " chips by id ---");
        for (WebElement chip : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"filterWidget_filterChip_.*\")"))) {
            System.out.println("[SF]     chip desc=\"" + chip.getAttribute("content-desc")
                    + "\" selected=" + chip.getAttribute("selected")
                    + " checked=" + chip.getAttribute("checked"));
        }

        // How it closes: the shared close X first, then the scrim above it.
        boolean closed = false;
        for (String id : List.of("popupTitle_close", "popupTitleMain_close", "bottomSheet_close")) {
            List<WebElement> close = driver.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().resourceId(\"" + id + "\")"));
            if (!close.isEmpty()) {
                new ActionHelper(driver).tapElementRealistic(close.get(0));
                closed = !driver.getPageSource().contains("Apply");
                System.out.println("[SF] " + kind + " closed by " + id + ": " + closed);
                break;
            }
        }
        if (!closed) {
            org.openqa.selenium.Dimension screen = driver.manage().window().getSize();
            new ActionHelper(driver).tapAtRealistic(screen.getWidth() / 2,
                    (int) (screen.getHeight() * 0.12));
            closed = !driver.getPageSource().contains("Apply");
            System.out.println("[SF] " + kind + " closed by a tap above it: " + closed);
        }
        System.out.println("[SF] back on the Operators list: "
                + !driver.findElements(AppiumBy.androidUIAutomator(
                        "new UiSelector().resourceIdMatches(\"operatorCard_item_.*\")")).isEmpty());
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
