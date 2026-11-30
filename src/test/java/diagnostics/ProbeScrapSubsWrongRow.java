package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.scraps.ScrapProductSubscriptionPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.DataGenerator;

import java.util.List;

/**
 * Removing a product from the Scrap's subscription leaves the one that was removed on screen and
 * takes a different one off. Each remove button's id names its own product, so there is no doubt
 * which was tapped.
 *
 * The question this answers: does the SAVE follow the display, or does it do what was asked? The
 * Product -> Scrap direction has the same defect and saves correctly, which decides how the
 * scenarios can assert.
 *
 *   mvn -o test -Dtest=ProbeScrapSubsWrongRow -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeScrapSubsWrongRow {

    private AndroidDriver driver;
    private ScrapProductSubscriptionPage page;

    @Test
    public void doesTheSaveFollowTheDisplay() throws Exception {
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
            say("creating the Scrap " + scrap);
            page.clickAdd();
            page.enterName(scrap);
            page.selectOption(ScrapProductSubscriptionPage.SCRAP_TYPE, "Process");
            page.selectOption(ScrapProductSubscriptionPage.MATRICS, "Length");
            page.clickSubmit();
            say("saved: " + page.waitForCreateSaved());

            page.openSubscriptionFor(scrap);
            page.clickAddProduct();
            List<String> ticked = page.tickProducts(2);
            say("ticked " + ticked);
            page.clickSheetSubmit();
            page.clickSubscriptionSubmit();
            say("subscription saved: " + page.waitForSubscriptionSaved());

            page.openSubscriptionFor(scrap);
            List<String> before = page.subscribedProductCodes();
            say("subscribed before the removal: " + before);

            String target = before.get(0);
            say("tapping the remove button named " + target
                    + " (id scrapToProductSubs_removeBtn_" + target + ")");
            page.removeProduct(target);

            List<String> shown = page.subscribedProductCodes();
            say("the popup now DISPLAYS:  " + shown
                    + (shown.contains(target) ? "   <-- the removed one is STILL THERE" : "   (correct)"));

            page.clickSubscriptionSubmit();
            say("submitted: " + page.waitForSubscriptionSaved());

            page.openSubscriptionFor(scrap);
            List<String> saved = page.subscribedProductCodes();
            say("after reopening, SAVED:  " + saved
                    + (saved.contains(target) ? "   <-- the save kept the removed one" : "   (the save is correct)"));
            page.closeSubscriptionPopup();
            page.closeSearch();
        } finally {
            base.quitDriver();
        }
    }

    private void say(String line) { System.out.println("[Wrong] " + line); }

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
