package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.productsetuptypes.ProductSetupTypeMachineSubscriptionPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;
import utilities.SwipeHelper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Answers one question: where does the Select Machines sheet keep a tile's TICK?
 *
 * tickedCount() reads {@code checked} off the node that carries
 * prodSetMcList_machineTile_&lt;id&gt;, and it came back 0 both after tapping a tile and after
 * Select All — so either the taps do nothing, or the flag lives on another node. One tap, with
 * the tree written out either side of it, tells the two apart.
 *
 *   mvn -o test -Dtest=ProbeMachineTileTick -DdevicePin=1234
 *
 * Output: target/ids/mctile-&lt;step&gt;.xml
 */
public class ProbeMachineTileTick {

    private static final Path OUT_DIR = Paths.get("target", "ids");

    @Test
    public void whereDoesTheTickLive() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.createDirectories(OUT_DIR);
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Product Setup Types");

            WebElement card = driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiSelector().resourceIdMatches(\"productSetupWidget_card_.*\")"));
            new SwipeHelper(driver).longPress(card);

            ProductSetupTypeMachineSubscriptionPage page =
                    new ProductSetupTypeMachineSubscriptionPage(driver);
            page.clickSubscriptionOption();
            page.clickPopupAdd();
            System.out.println("[Tick] sheet open: " + page.isSheetDisplayed());

            dump(driver, "01-sheet-open");
            report(page, "before any tap");

            List<WebElement> tiles = driver.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().resourceIdMatches(\"prodSetMcList_machineTile_.*\")"));
            System.out.println("[Tick] tiles on screen: " + tiles.size());
            WebElement first = tiles.get(0);
            System.out.println("[Tick] tile[0] desc=" + first.getAttribute("content-desc")
                    + " class=" + first.getAttribute("class")
                    + " checked=" + first.getAttribute("checked")
                    + " selected=" + first.getAttribute("selected")
                    + " bounds=" + first.getAttribute("bounds"));

            new ActionHelper(driver).tapElementRealistic(first);
            dump(driver, "02-after-one-tap");
            report(page, "after ONE tap on tile[0]");

            page.clickSelectAll();
            dump(driver, "03-after-select-all");
            report(page, "after Select All");
            System.out.println("[Tick] select-all label now: " + page.selectAllLabel());
        } finally {
            base.quitDriver();
        }
    }

    /** What the page object sees, next to what the raw tree holds. */
    private void report(ProductSetupTypeMachineSubscriptionPage page, String when) {
        System.out.println("[Tick] " + when + " -> tickedCount=" + page.tickedCount()
                + " selectedCount=" + page.selectedCount()
                + " ticked=" + page.tickedNames());
    }

    private void dump(AndroidDriver driver, String step) throws Exception {
        Path file = OUT_DIR.resolve("mctile-" + step + ".xml");
        Files.writeString(file, driver.getPageSource());
        System.out.println("[Tick] wrote " + file.getFileName());
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) {
            System.out.println("[Tick] already logged in");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[Tick] login: " + login.isLoginSuccessful());
    }
}
