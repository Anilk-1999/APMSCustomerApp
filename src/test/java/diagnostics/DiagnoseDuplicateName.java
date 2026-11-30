package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.users.UserCreatePage;
import pageObject.configurations.activities.ActivityCreatePage;
import pageObject.configurations.login.LoginPage;
import testBase.BaseClass;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Diagnostic (not a test) — answers one question with evidence instead of assumption:
 * when an Activity is submitted with a name that already exists, does the app reject it?
 *
 * "system should prevent duplicate Activity creation" currently asserts only that the list
 * screen is ready, which is also what happens on a SUCCESSFUL create — so it passes either way.
 * Before tightening it, establish what the app actually does.
 *
 *   mvn test -Dtest=DiagnoseDuplicateName
 */
public class DiagnoseDuplicateName {

    private static final Path OUT = Paths.get("target", "ids");

    @Test
    public void duplicateNameBehaviour() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.createDirectories(OUT);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Activities");

            ActivityCreatePage page = new ActivityCreatePage(driver);
            String name = page.createActivityAndReturnName();
            System.out.println("[Dup] created original: " + name);

            // Prove the original really is in the list, so the second submit is a true duplicate.
            page.searchRecord(name);
            System.out.println("[Dup] original found in list: " + (page.getRecordByName(name) != null));
            new utilities.SearchUtils(driver).ensureSearchClosed();

            page.clickAddButton();
            page.enterActivityName(name);
            page.hideKeyboard();          // Submit can sit under the keyboard
            page.clickSubmitButton();

            // Watch the outcome instead of sampling once — the server reply takes a moment.
            for (int second = 1; second <= 12; second++) {
                boolean open = page.isAddActivityPopupDisplayed();
                System.out.println("[Dup] t+" + second + "s popupOpen=" + open
                        + " dupError=" + page.isDuplicateErrorDisplayed()
                        + " banner=" + firstBanner(driver));
                if (!open) break;
            }
            dump(driver, "after-duplicate-submit");

            // How many elements does ONE record match? Needed before any count-based assertion.
            page.searchRecord(name);
            report(driver, "after duplicate create", name);
            new utilities.SearchUtils(driver).ensureSearchClosed();

            // Does a rapid double-Submit create one record or two?
            String rapid = "Rapid_" + System.currentTimeMillis() % 100000;
            page.clickAddButton();
            page.enterActivityName(rapid);
            page.hideKeyboard();
            page.clickSubmitButton();
            try { page.clickSubmitButton(); } catch (Exception ignored) { /* popup already closed */ }
            page.searchRecord(rapid);
            report(driver, "after rapid double-submit", rapid);
        } finally {
            base.quitDriver();
        }
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) return;
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[Dup] login ok: " + login.isLoginSuccessful());
    }

    /** Prints every element whose content-desc carries the name, so row counting can be trusted. */
    private void report(AndroidDriver driver, String stage, String name) {
        List<WebElement> matches = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionContains(\"" + name + "\")"));
        System.out.println("[Dup] " + stage + " — elements matching \"" + name + "\": " + matches.size());
        for (WebElement match : matches) {
            System.out.println("[Dup]    class=" + match.getAttribute("className")
                    + " desc=" + match.getAttribute("content-desc"));
        }
    }

    /** Any short on-screen message — the app surfaces errors as a banner, not a field error. */
    private String firstBanner(AndroidDriver driver) {
        List<WebElement> labels = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionMatches(\".*(exist|Exist|duplicate|Duplicate|success|Success|already).*\")"));
        return labels.isEmpty() ? "-" : labels.get(0).getAttribute("content-desc");
    }

    private void dump(AndroidDriver driver, String tag) throws Exception {
        Path f = OUT.resolve("duplicate-" + tag + ".xml");
        Files.writeString(f, driver.getPageSource());
        System.out.println("[Dup] wrote " + f);
    }
}
