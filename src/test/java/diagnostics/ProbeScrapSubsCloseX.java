package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.scraps.ScrapProductSubscriptionPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.DataGenerator;

/**
 * Closing the Product Subscription popup while it holds a product that has not been submitted:
 * sometimes a Confirmation Alert appears, sometimes the X does nothing at all. The Product ->
 * Scrap direction has a documented defect where that X is inert with unsaved changes.
 *
 * Taps the X three times on a popup holding one unsaved product and reports after each, so
 * "inert" can be told from "slow" and from "it worked".
 *
 *   mvn -o test -Dtest=ProbeScrapSubsCloseX -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeScrapSubsCloseX {

    private AndroidDriver driver;
    private ScrapProductSubscriptionPage page;

    @Test
    public void isTheCloseXInert() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login();

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Scraps");
            page = new ScrapProductSubscriptionPage(driver);

            String scrap = DataGenerator.randomScrapName();
            page.clickAdd();
            page.enterName(scrap);
            page.selectOption(ScrapProductSubscriptionPage.SCRAP_TYPE, "Process");
            page.selectOption(ScrapProductSubscriptionPage.MATRICS, "Length");
            page.clickSubmit();
            say("created " + scrap + ", saved: " + page.waitForCreateSaved());

            page.openSubscriptionFor(scrap);
            say("subscribed at the start: " + page.subscribedCount());
            page.clickAddProduct();
            say("ticked: " + page.tickProducts(1));
            page.clickSheetSubmit();
            say("the popup now holds " + page.subscribedCount()
                    + " product(s), none of them submitted");

            for (int tap = 1; tap <= 3; tap++) {
                page.closeSubscriptionPopup();
                say("tap " + tap + " -> popup still open: " + page.isSubscriptionPopupStillOpen()
                        + ", Confirmation Alert: " + page.isConfirmationAlertDisplayed()
                        + ", on screen: " + page.onScreen());
                if (page.isConfirmationAlertDisplayed()) {
                    say("the alert appeared on tap " + tap);
                    page.clickYesExit();
                    break;
                }
                if (!page.isSubscriptionPopupStillOpen()) {
                    say("the popup closed outright on tap " + tap + ", with no alert");
                    break;
                }
            }
            page.closeSearch();
        } finally {
            base.quitDriver();
        }
    }

    private void say(String line) { System.out.println("[CloseX] " + line); }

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
