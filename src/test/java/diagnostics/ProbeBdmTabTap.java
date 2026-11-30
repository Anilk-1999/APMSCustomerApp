package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.insights.maintenance.BdmCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;
import utilities.Locators;
import utilities.ScreenSnapshot;

import java.util.List;

/**
 * Diagnostic — why is the first "Breakdown (BDM)" tab tap after opening Upcoming dropped? Sanity run of 2026-11-04:
 * "User opens the Breakdown (BDM) tab" took 10-11 s in 9 of 10 scenarios (first tap dropped, 3 s wait, second tap).
 * Opens Upcoming three times and samples the screen until the tab is tapped and after: once tapping at once, twice
 * after the list has loaded. Read-only: nothing is typed or saved.
 *
 *   mvn test -Dtest=ProbeBdmTabTap -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeBdmTabTap {

    @Test
    public void whenDoesTheTabTapTake() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            BdmCreatePage page = new BdmCreatePage(driver);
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

            for (String how : new String[] {"at once", "after the list loads", "after the list loads"}) {
                page.clickTrackerTile("Upcoming");
                long opened = System.currentTimeMillis();
                if (how.startsWith("after")) {
                    while (System.currentTimeMillis() - opened < 10000) {
                        String state = sample(driver, opened);
                        if (state.contains("cards=") && !state.contains("cards=0") || state.contains("noResults")) break;
                    }
                }
                long tapAt = System.currentTimeMillis() - opened;
                new ActionHelper(driver).tapElementRealistic(driver.findElement(Locators.id("upcomingPage_bdmTab")));
                System.out.println("[TAB] " + how + ": tapped at +" + tapAt + " ms");
                long tapped = System.currentTimeMillis();
                while (System.currentTimeMillis() - tapped < 4000) sample(driver, opened);
                page.clickListBack();
                page.isTrackerDisplayed();
            }
        } finally {
            base.quitDriver();
        }
    }

    private static String sample(AndroidDriver driver, long since) {
        List<ScreenSnapshot.Node> screen = ScreenSnapshot.read(driver);
        String pm = "-", bdm = "-";
        int cards = 0;
        boolean noResults = false;
        for (ScreenSnapshot.Node n : screen) {
            if (n.id().equals("upcomingPage_pmTab")) pm = n.desc().replace('\n', '/') + (n.selected() ? " [SEL]" : "");
            if (n.id().equals("upcomingPage_bdmTab")) bdm = n.desc().replace('\n', '/') + (n.selected() ? " [SEL]" : "");
            if (n.desc().matches("(?s)# ?RQ.*")) cards++;
            if (n.desc().equals("No results found")) noResults = true;
        }
        String state = "pm=" + pm + " | bdm=" + bdm + " | cards=" + cards + (noResults ? " | noResults" : "");
        System.out.println("[TAB]   +" + (System.currentTimeMillis() - since) + " ms  " + state);
        return state;
    }
}
