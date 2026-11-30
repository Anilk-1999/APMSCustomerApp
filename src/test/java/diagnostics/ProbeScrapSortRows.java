package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.scraps.ScrapCreatePage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;

import java.util.ArrayList;
import java.util.List;

/**
 * Filtering already empties the Scraps list (SCRAP_DEFECTS item 6). Does merely OPENING and
 * CLOSING the Sort popup do the same, or does the list come back?
 *
 * Counts rows and reads the header before the popup, while it is open, after a plain close, and
 * after an Apply — so "the list is empty" can be told from "the list is still rendering".
 *
 *   mvn -o test -Dtest=ProbeScrapSortRows -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeScrapSortRows {

    private AndroidDriver driver;
    private ScrapCreatePage page;

    @Test
    public void doesSortEmptyTheList() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login();

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Scraps");
            page = new ScrapCreatePage(driver);

            report("before touching Sort");

            page.clickSort();
            say("Sort popup open: " + page.isSortPopupDisplayed());
            report("with the Sort popup open");

            page.dismissPopup();
            say("Sort popup closed: " + page.isSortPopupClosed());
            for (int i = 0; i < 6; i++) {
                report("after the close X, read " + (i + 1));
                if (page.rowCount() > 0) break;
            }

            say("--- now an Apply ---");
            page.clickSort();
            say("Sort popup open: " + page.isSortPopupDisplayed());
            page.sortBy("Name", true);
            page.applySort();
            for (int i = 0; i < 6; i++) {
                report("after Apply Asc, read " + (i + 1));
                if (page.rowCount() > 0) break;
            }

            say("--- Desc, then open and close WITHOUT applying (the suite's sequence) ---");
            page.clickSort();
            page.sortBy("Name", false);
            page.applySort();
            for (int i = 0; i < 6; i++) {
                report("after Apply Desc, read " + (i + 1));
                if (page.rowCount() > 0) break;
            }
            page.clickSort();
            say("Sort popup open again: " + page.isSortPopupDisplayed());
            page.dismissPopup();
            say("Sort popup closed: " + page.isSortPopupClosed());
            for (int i = 0; i < 4; i++) {
                report("after the close X on a sorted list, read " + (i + 1));
                if (page.rowCount() > 0) break;
            }
            say("what the user is looking at: " + page.onScreen());
            say("Sort popup still up: " + page.isSortPopupDisplayed()
                    + "; Add button present: " + page.isAddButtonVisible());
        } finally {
            base.quitDriver();
        }
    }

    private void report(String when) {
        say(String.format("%-32s rows=%-3d header=%s", when, page.rowCount(), header()));
    }

    private String header() {
        List<WebElement> h = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionContains(\"All Scraps In The Unit\")"));
        if (h.isEmpty()) return "(no header)";
        return "\"" + String.valueOf(h.get(0).getAttribute("content-desc")).replace("\n", " / ") + "\"";
    }

    private void say(String line) { System.out.println("[Sort] " + line); }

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
