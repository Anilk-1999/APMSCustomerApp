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
import java.util.ArrayList;
import java.util.List;

/**
 * Tapping the FIRST machine's delete icon drops the SECOND machine from the popup. Is the app
 * removing the wrong row — the defect already proved in the Products scrap popup — or is the tap
 * landing on the wrong icon because this popup's nodes report the wrong bounds?
 *
 * Three things tell them apart:
 *   1. the icons' reported geometry next to the popup's, read twice to catch a stale layout;
 *   2. which row disappears when the FIRST icon is tapped, and which when the SECOND is;
 *   3. which machine the SAVE actually drops — in the scrap popup the backend removed the one
 *      that was tapped while the screen had removed a different one.
 *
 *   mvn -o test -Dtest=ProbeDeleteWrongRow -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeDeleteWrongRow {

    private static final Path OUT_DIR = Paths.get("target", "ids");

    @Test
    public void whichRowDoesTheAppRemove() throws Exception {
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
            new SwipeHelper(driver).longPress(card);

            ProductSetupTypeMachineSubscriptionPage page =
                    new ProductSetupTypeMachineSubscriptionPage(driver);
            page.clickSubscriptionOption();
            stockUpTo(page, 3);
            System.out.println("[Del] subscribed: " + page.subscribedCodes());

            geometry(driver, "first read");
            geometry(driver, "second read");
            dump(driver, "del-01-before");

            List<String> before = page.subscribedCodes();
            String firstIcon = tapIcon(driver, 0);
            System.out.println("[Del] tapped icon 0 = " + firstIcon);
            System.out.println("[Del] list now  : " + page.subscribedCodes());
            System.out.println("[Del] disappeared: " + missing(before, page.subscribedCodes()));
            dump(driver, "del-02-after-first-icon");

            List<String> mid = page.subscribedCodes();
            if (mid.size() > 1) {
                String secondIcon = tapIcon(driver, 1);
                System.out.println("[Del] tapped icon 1 = " + secondIcon);
                System.out.println("[Del] disappeared: " + missing(mid, page.subscribedCodes()));
            }

            List<String> onScreen = page.subscribedCodes();
            page.clickPopupSubmit();
            System.out.println("[Del] saved: " + page.waitForSubscriptionSaved(20));

            new SwipeHelper(driver).longPress(cardNamed(driver, cardDesc));
            page.clickSubscriptionOption();
            List<String> afterSave = page.subscribedCodes();
            System.out.println("[Del] popup showed " + onScreen + " at save time");
            System.out.println("[Del] backend kept " + afterSave);
            System.out.println("[Del] VERDICT: screen and backend "
                    + (onScreen.equals(afterSave) ? "AGREE - the taps hit the wrong icons"
                                                  : "DISAGREE - the app removes the wrong row"));
            page.leaveSubscription();
        } finally {
            base.quitDriver();
        }
    }

    /** Adds machines until the popup holds {@code wanted}, so the taps have rows to work on. */
    private void stockUpTo(ProductSetupTypeMachineSubscriptionPage page, int wanted) {
        int missing = wanted - page.subscribedCodes().size();
        if (missing <= 0) {
            return;
        }
        page.clickPopupAdd();
        page.isSheetDisplayed();
        page.selectMachines(missing);
        page.clickSheetSubmit();
        page.waitForSheetClosed(10);
    }

    /** Taps the remove icon at {@code index} and says which machine it belonged to. */
    private String tapIcon(AndroidDriver driver, int index) {
        List<WebElement> icons = removeIcons(driver);
        WebElement icon = icons.get(index);
        String id = icon.getAttribute("resource-id");
        System.out.println("[Del] icon[" + index + "] " + id + " at " + icon.getAttribute("bounds"));
        new ActionHelper(driver).tapElementRealistic(icon);
        return id.substring(id.lastIndexOf("removeBtn_") + "removeBtn_".length());
    }

    private List<WebElement> removeIcons(AndroidDriver driver) {
        return driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"mcSubsPopup_removeBtn_.*\")"));
    }

    /** The popup's box next to each icon's, to show whether the tree is reporting a stale layout. */
    private void geometry(AndroidDriver driver, String when) {
        WebElement popup = driver.findElement(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionContains(\"Add Machines\")"));
        System.out.println("[Del] " + when + ": popup " + popup.getAttribute("bounds"));
        for (WebElement icon : removeIcons(driver)) {
            System.out.println("[Del]     " + icon.getAttribute("resource-id").replaceAll(".*/", "")
                    + " " + icon.getAttribute("bounds"));
        }
    }

    private List<String> missing(List<String> before, List<String> after) {
        List<String> gone = new ArrayList<>();
        for (String code : before) {
            if (!after.contains(code)) {
                gone.add(code);
            }
        }
        return gone;
    }

    private WebElement cardNamed(AndroidDriver driver, String desc) {
        for (WebElement card : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"productSetupWidget_card_.*\")"))) {
            if (desc.equals(card.getAttribute("content-desc"))) {
                return card;
            }
        }
        throw new IllegalStateException("The record probed is no longer on the list: " + desc);
    }

    private void dump(AndroidDriver driver, String step) throws Exception {
        Path file = OUT_DIR.resolve(step + ".xml");
        Files.writeString(file, driver.getPageSource());
        System.out.println("[Del] wrote " + file.getFileName());
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) {
            System.out.println("[Del] already logged in");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[Del] login: " + login.isLoginSuccessful());
    }
}
