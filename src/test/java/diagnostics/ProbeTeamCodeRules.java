package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.operatorteams.OperatorTeamPage;
import pageObject.configurations.operatorteams.OperatorTeamPage.Field;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;

/**
 *   mvn test -Dtest=ProbeTeamCodeRules -Dudid=emulator-5554 -DdevicePin=1234
 *
 * Team Code minimum / maximum validation. Submits only with an invalid code, which must be refused.
 */
public class ProbeTeamCodeRules {

    private AndroidDriver driver;
    private OperatorTeamPage page;

    @Test
    public void probeTeamCodeRules() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            LoginPage login = new LoginPage(driver);
            if (login.isOnboardingScreenDisplayed("Digitization")) {
                login.clickOnNextButton();
                login.clickOnNextButton();
                login.clickOnFinishButton();
            }
            if (login.isLoginScreenVisible()) {
                login.switchToTestEnvIfNeeded();
                login.enterEmail("anilkumar.m@apms.ai");
                login.enterPassword("1234");
                login.clickLogin();
            }
            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Operator Team");
            page = new OperatorTeamPage(driver);
            System.out.println("[TC] header before: " + page.headerText().replace("\n", " / "));

            page.clickAddButton();
            for (int length : new int[]{1, 2, 49, 50, 51, 60}) {
                String kept = page.type(Field.CODE, "C".repeat(length));
                report("typed " + length + " (field holds " + kept.length() + ")");
            }

            page.type(Field.CODE, "C");
            page.type(Field.NAME, "ProbeCode" + (System.currentTimeMillis() % 10000));
            page.clickAddMember();
            page.pickMenuOption("memberOperatorField", 0, 0);
            page.pickMenuOption("memberLevelField", 0, 0);
            page.clickSubmitButton();
            report("Submit with a 1-character code");
            System.out.println("[TC] popup still open after Submit with 1 char: " + page.isAnyPopupOpen());

            if (page.isAnyPopupOpen()) {
                page.type(Field.CODE, "C".repeat(51));
                page.clickSubmitButton();
                report("Submit with a 51-character code");
                System.out.println("[TC] popup still open after Submit with 51 chars: " + page.isAnyPopupOpen());
            }
            if (page.isAnyPopupOpen()) {
                page.clickCloseButton();
                if (page.isExitAlertDisplayed(4)) page.confirmExit();
            }
            System.out.println("[TC] header after: " + page.headerText().replace("\n", " / "));
        } finally {
            base.quitDriver();
        }
    }

    private void report(String tag) {
        System.out.println("[TC] --- " + tag + " ---");
        System.out.println("[TC]    code hint = '" + page.hint(Field.CODE) + "'");
        for (WebElement n : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionMatches(\"(?i).*(character|maximum|minimum|least|required|invalid|code).*\")"))) {
            try {
                System.out.println("[TC]    node desc='" + n.getAttribute("content-desc").replace("\n", " / ") + "' bounds=" + n.getRect().getY());
            } catch (Exception stale) { /* next */ }
        }
    }
}
