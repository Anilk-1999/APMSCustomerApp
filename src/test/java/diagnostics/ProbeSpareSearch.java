package diagnostics;

import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;
import utilities.Locators;
import utilities.SearchUtils;

import io.appium.java_client.android.AndroidDriver;

import java.util.List;

/**
 *   mvn test -Dtest=ProbeSpareSearch -Dterms=Spare_663048,Spare_66 -Dudid=emulator-5554 -DdevicePin=1234
 *
 * Read-only: searches the Spares list for each term and prints the header and the rows, then the newest spares by
 * Spare Id (Sort Desc). Creates and changes nothing.
 */
public class ProbeSpareSearch {

    @Test
    public void probeSpareSearch() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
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
            try {
                nav.clickOnProfileIcon();
                nav.clickOnSectionHeader("Configurations");
                nav.clickOnFeature("Spares");
            } catch (RuntimeException navigationFailed) {
                java.nio.file.Files.write(java.nio.file.Paths.get("target", "ids", "sparesearch-nav-failed.png"),
                        driver.getScreenshotAs(org.openqa.selenium.OutputType.BYTES));
                for (WebElement e : driver.findElements(io.appium.java_client.AppiumBy.androidUIAutomator(
                        "new UiSelector().descriptionMatches(\".+\")"))) {
                    System.out.println("[SS] on screen: " + e.getAttribute("content-desc").replace("\n", " / ")
                            + " id=" + e.getAttribute("resource-id"));
                }
                throw navigationFailed;
            }
            waitRows(driver, 20);
            print(driver, "list, unsearched");
            SearchUtils search = new SearchUtils(driver);
            for (String term : System.getProperty("terms", "Spare_663048").split(",")) {
                search.ensureSearchClosed();
                search.searchRecord(term);
                long end = System.currentTimeMillis() + 8000;
                while (System.currentTimeMillis() < end && driver.findElements(Locators.idMatching("spareWidget_item_[0-9]+")).isEmpty()) { }
                print(driver, "search '" + term + "'");
            }
            search.ensureSearchClosed();
            ActionHelper act = new ActionHelper(driver);
            act.tapElementRealistic(driver.findElement(Locators.id("sparePage_sortBtn")));
            act.tapElementRealistic(waitFor(driver, "sortWidget_option_ms_spare_gid"));
            act.tapElementRealistic(waitFor(driver, "sortWidget_descBtn_ms_spare_gid"));
            act.tapElementRealistic(driver.findElement(Locators.id("spareSort_applyBtn")));
            long end = System.currentTimeMillis() + 6000;
            while (System.currentTimeMillis() < end && !driver.findElements(Locators.id("spareSort_applyBtn")).isEmpty()) { }
            waitRows(driver, 10);
            print(driver, "sorted by Spare Id, newest first");
        } finally {
            base.quitDriver();
        }
    }

    private static WebElement waitFor(AndroidDriver driver, String id) {
        long end = System.currentTimeMillis() + 8000;
        while (System.currentTimeMillis() < end) {
            List<WebElement> found = driver.findElements(Locators.id(id));
            if (!found.isEmpty()) return found.get(0);
        }
        throw new IllegalStateException(id + " not found");
    }

    private static void waitRows(AndroidDriver driver, int secs) {
        long end = System.currentTimeMillis() + secs * 1000L;
        while (System.currentTimeMillis() < end && driver.findElements(Locators.idMatching("spareWidget_item_[0-9]+")).isEmpty()) { }
    }

    private static void print(AndroidDriver driver, String tag) {
        System.out.println("[SS] --- " + tag + " ---");
        for (WebElement e : driver.findElements(Locators.descriptionContaining("All spares information in the unit"))) {
            System.out.println("[SS] header: " + e.getAttribute("content-desc").replace("\n", " / "));
        }
        for (WebElement r : driver.findElements(Locators.idMatching("spareWidget_item_[0-9]+"))) {
            try {
                System.out.println("[SS] row: " + r.getAttribute("content-desc").replace("\n", " / "));
            } catch (Exception stale) {
                System.out.println("[SS] row: <stale>");
            }
        }
        System.out.println("[SS] 'No results found' shown: " + !driver.findElements(
                io.appium.java_client.AppiumBy.accessibilityId("No results found")).isEmpty());
    }
}
