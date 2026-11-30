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
 * Why does the Machine Subscription popup stay open after its Submit?
 *
 * The sheet's Submit works — the machine lands on the popup's list — but the popup's own Submit
 * leaves it on screen for the full 20 s the save is waited for. Either the tap never reaches the
 * app, or the app refuses the save and says so somewhere on the screen.
 *
 * Taps the id wrapper first, exactly as the page object does, and watches the screen for 25 s.
 * Only if that changes nothing does it try the Button inside the wrapper, which is the node the
 * tree marks clickable.
 *
 *   mvn -o test -Dtest=ProbePopupSubmitSave -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbePopupSubmitSave {

    private static final Path OUT_DIR = Paths.get("target", "ids");

    @Test
    public void whyDoesTheSaveNotClose() throws Exception {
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
            String cardDesc = card.getAttribute("content-desc");
            System.out.println("[Save] record: " + cardDesc.replace(System.lineSeparator(), " | "));
            new SwipeHelper(driver).longPress(card);

            ProductSetupTypeMachineSubscriptionPage page =
                    new ProductSetupTypeMachineSubscriptionPage(driver);
            page.clickSubscriptionOption();
            System.out.println("[Save] subscribed before: " + page.subscribedCodes());

            page.clickPopupAdd();
            System.out.println("[Save] sheet open: " + page.isSheetDisplayed());
            page.selectMachines(1);
            page.clickSheetSubmit();
            System.out.println("[Save] sheet closed: " + page.waitForSheetClosed(10));
            System.out.println("[Save] on the popup now: " + page.subscribedCodes());
            dump(driver, "submit-01-before-tap");

            page.clickPopupSubmit();
            System.out.println("[Save] saved: " + page.waitForSubscriptionSaved(20));
            dump(driver, "submit-02-after-page-object-submit");

            new SwipeHelper(driver).longPress(cardNamed(driver, cardDesc));
            page.clickSubscriptionOption();
            System.out.println("[Save] reopened, subscribed now: " + page.subscribedCodes());
            page.leaveSubscription();
        } finally {
            base.quitDriver();
        }
    }

    /** The same record again, found by the description the first read took off it. */
    private WebElement cardNamed(AndroidDriver driver, String desc) {
        for (WebElement card : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"productSetupWidget_card_.*\")"))) {
            if (desc.equals(card.getAttribute("content-desc"))) {
                return card;
            }
        }
        throw new IllegalStateException("The record probed is no longer on the list: " + desc);
    }

    private WebElement submitNode(AndroidDriver driver) {
        return driver.findElement(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceId(\"mcSubsPopup_submitBtn\")"));
    }

    /** Reports what the screen holds every two seconds, so a late save or a message is seen. */
    private void watch(AndroidDriver driver, ProductSetupTypeMachineSubscriptionPage page, String what) {
        System.out.println("[Save] watching 20s " + what);
        long deadline = System.currentTimeMillis() + 20_000;
        String last = "";
        while (System.currentTimeMillis() < deadline) {
            String source = driver.getPageSource();
            String state = "popup=" + source.contains("Add Machines")
                    + " alert=" + source.contains("Confirmation")
                    + " list=" + source.contains("All Product Setup Types In This Unit");
            if (!state.equals(last)) {
                System.out.println("[Save]   " + ((System.currentTimeMillis() - deadline + 20_000) / 1000)
                        + "s " + state);
                last = state;
            }
            if (!source.contains("Add Machines")) {
                System.out.println("[Save] popup CLOSED " + what);
                return;
            }
        }
        System.out.println("[Save] popup STILL OPEN " + what
                + "; rows now " + page.subscribedCodes());
    }

    private void dump(AndroidDriver driver, String step) throws Exception {
        Path file = OUT_DIR.resolve("mcsub-" + step + ".xml");
        Files.writeString(file, driver.getPageSource());
        System.out.println("[Save] wrote " + file.getFileName());
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) {
            System.out.println("[Save] already logged in");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[Save] login: " + login.isLoginSuccessful());
    }
}
