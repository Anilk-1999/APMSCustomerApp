package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.scraps.ScrapCreatePage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;

import java.util.List;

/**
 * A Scrap is created and saved, and then cannot be found by searching for it. Is the search slow,
 * is the row half-rendered when it arrives, or does the search return nothing at all?
 *
 *   mvn -o test -Dtest=ProbeScrapFindAfterCreate -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeScrapFindAfterCreate {

    @Test
    public void howLongUntilTheNewRecordIsFindable() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Scraps");

            ScrapCreatePage page = new ScrapCreatePage(driver);
            String name = "FindProbe_" + (System.nanoTime() % 100000);

            say("creating " + name);
            page.clickAdd();
            page.enterName(name);
            page.selectOption(ScrapCreatePage.SCRAP_TYPE, "Process");
            page.selectOption(ScrapCreatePage.MATRICS, "Length");
            page.clickSubmit();
            say("saved onto the list: " + page.waitForCreateSaved());

            say("rows rendered with no search: " + page.rowCount());
            say("is it there without searching: " + (page.rowDescriptionNamed(name) != null));

            say("--- searching for it ---");
            long began = System.currentTimeMillis();
            page.searchRecord(name);
            say("searchRecord returned after " + ms(began) + " ms");

            long deadline = System.currentTimeMillis() + 20_000;
            boolean found = false;
            int reads = 0;
            while (System.currentTimeMillis() < deadline) {
                reads++;
                String row = page.rowDescriptionNamed(name);
                if (row != null) {
                    say("FOUND after " + ms(began) + " ms and " + reads + " reads");
                    say("the row reads: " + row.replace("\n", " ~ "));
                    found = true;
                    break;
                }
            }
            if (!found) {
                say("NOT FOUND after " + ms(began) + " ms and " + reads + " reads");
                say("rows the list is showing: " + page.rowDescriptions());
                say("raw scrapCard nodes on screen: " + rawRows(driver));
                say("search field present: " + !driver.findElements(AppiumBy.androidUIAutomator(
                        "new UiSelector().resourceId(\"scrapPage_searchField\")")).isEmpty());
                say("search field text: " + searchText(driver));
            }
        } finally {
            base.quitDriver();
        }
    }

    private String searchText(AndroidDriver driver) {
        List<WebElement> field = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceId(\"scrapPage_searchField\")"));
        return field.isEmpty() ? "(no search field)" : "\"" + field.get(0).getAttribute("text") + "\"";
    }

    private String rawRows(AndroidDriver driver) {
        StringBuilder out = new StringBuilder();
        for (WebElement row : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"scrapCard_item_.*\")"))) {
            out.append(" | ").append(String.valueOf(row.getAttribute("content-desc")).replace("\n", " ~ "));
        }
        return out.length() == 0 ? "(none)" : out.toString();
    }

    private long ms(long began) { return System.currentTimeMillis() - began; }

    private void say(String line) { System.out.println("[Find] " + line); }

    private void login(AndroidDriver driver) {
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
