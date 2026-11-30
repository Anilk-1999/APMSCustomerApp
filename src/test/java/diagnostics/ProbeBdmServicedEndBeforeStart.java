package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.insights.maintenance.BdmCreatePage;
import pageObject.insights.maintenance.BdmTestData;
import testBase.BaseClass;
import utilities.ElementUtils;
import utilities.ScreenSnapshot;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Diagnostic - what does qa.61 do with a Serviced End Date&Time one hour BEFORE the Start? Rerun 6 of 2026-11-07: after
 * the pick the field was empty and Submit said "This Field Is Required" under it. Picks Start = earlier today and End =
 * Start - 1 h, then for 5 s records every text the screen shows (a refusal banner is gone in seconds) and the End
 * field's value. Leaves with "Yes, Exit": nothing is saved.
 *
 *   mvn test -Dtest=ProbeBdmServicedEndBeforeStart -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeBdmServicedEndBeforeStart {

    @Test
    public void whatHappensToAnEndBeforeTheStart() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            BdmCreatePage page = new BdmCreatePage(driver);
            ElementUtils wait = new ElementUtils(driver);
            new utilities.AuthGate(driver).clearIfShowing(60);
            LoginPage login = new LoginPage(driver);
            if (login.isOnboardingScreenDisplayed("Digitization")) {
                login.clickOnNextButton(); login.clickOnNextButton(); login.clickOnFinishButton();
            }
            if (login.isLoginScreenVisible()) {
                login.switchToTestEnvIfNeeded();
                login.enterEmail("anilkumar.m@apms.ai");
                login.enterPassword("1234");
                login.clickLogin();
                login.isLoginSuccessful();
            }
            new pageObject.configurations.users.UserCreatePage(driver).clickOnProfileIcon();
            page.clickInsightsTile("Maintenance");
            page.isTrackerDisplayed();
            page.clickTrackerAdd();
            page.chooseRequestForm("Breakdown (BDM)");
            page.isBdmFormDisplayed();
            page.selectMode("Serviced");
            page.selectMachine("automation testing monitor machine");

            LocalDateTime start = BdmTestData.earlierToday();
            page.pickDateTimeOf("Start Date&Time *", start);
            System.out.println("[EBS] Start reads '" + page.fieldText("Start Date&Time *") + "', End reads '" + page.fieldText("End Date&Time *") + "'");
            page.pickDateTimeOf("End Date&Time *", start.minusHours(1));
            Set<String> seen = new LinkedHashSet<>();
            long until = System.currentTimeMillis() + 5000;
            wait.waitUntilTrue("5 s of reading", 6, () -> {
                for (ScreenSnapshot.Node n : ScreenSnapshot.read(driver)) {
                    if (n.pkg().startsWith("com.apms") && !n.value().isEmpty()) seen.add(n.value().replace('\n', '/'));
                }
                return System.currentTimeMillis() > until;
            });
            System.out.println("[EBS] texts after the End pick: " + seen);
            System.out.println("[EBS] End reads '" + page.fieldText("End Date&Time *") + "', its error: '" + page.fieldError("End Date&Time *") + "'");

            page.clickFormBack();
            if (page.isConfirmationDisplayed()) page.confirmYesExit();
            System.out.println("[EBS] tracker after leaving: " + page.isTrackerDisplayed());
        } finally {
            base.quitDriver();
        }
    }
}
