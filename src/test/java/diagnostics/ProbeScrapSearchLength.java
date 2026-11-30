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
 * A Scrap renamed to a single character "A" saves, and then searching for "A" returns nothing.
 * Does the search ignore a one-character term, or did the rename not take?
 *
 * Creates a record with a known short name and searches for it one character at a time.
 *
 *   mvn -o test -Dtest=ProbeScrapSearchLength -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeScrapSearchLength {

    private AndroidDriver driver;
    private ScrapCreatePage page;

    @Test
    public void whatIsTheShortestSearchThatWorks() throws Exception {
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

            String name = "Zq7";
            say("creating a Scrap named \"" + name + "\"");
            page.clickAdd();
            page.enterName(name);
            page.selectOption(ScrapCreatePage.SCRAP_TYPE, "Process");
            page.selectOption(ScrapCreatePage.MATRICS, "Length");
            page.clickSubmit();
            say("saved: " + page.waitForCreateSaved());

            for (String term : new String[] {"Z", "Zq", "Zq7"}) {
                page.closeSearch();
                page.searchRecord(term);
                settle();
                say(String.format("search %-4s -> %d row(s) %s   header %s",
                        "\"" + term + "\"", page.rowCount(),
                        page.rowDescriptionNamed(name) != null ? "(OUR record is there)" : "",
                        headerLine()));
            }

            page.closeSearch();
            say("--- and a single character that many records share ---");
            page.searchRecord("a");
            settle();
            say("search \"a\" -> " + page.rowCount() + " row(s)   header " + headerLine());
            page.closeSearch();
        } finally {
            base.quitDriver();
        }
    }

    private void settle() {
        long deadline = System.currentTimeMillis() + 6_000;
        while (System.currentTimeMillis() < deadline) {
            if (page.rowCount() > 0) return;
        }
    }

    private String headerLine() {
        List<WebElement> header = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionContains(\"All Scraps In The Unit\")"));
        if (header.isEmpty()) return "(no header)";
        return "\"" + String.valueOf(header.get(0).getAttribute("content-desc")).replace("\n", " / ") + "\"";
    }

    private void say(String line) { System.out.println("[Len] " + line); }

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
