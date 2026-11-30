package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.insights.maintenance.BdmCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;
import utilities.ElementUtils;
import utilities.Locators;

/**
 * Diagnostic — what the BDM Request Form's Machine Name dropdown offers right now. Sanity run of 2026-11-03 20:07:
 * three creates in a row found no "Quick QA APMS Production Machine" option, where 18:00 found it. Nothing is
 * saved: the form is left with its back arrow.
 *
 *   mvn test -Dtest=ProbeBdmMachineDropdown -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeBdmMachineDropdown {

    @Test
    public void listMachineOptions() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            ElementUtils wait = new ElementUtils(driver);
            ActionHelper action = new ActionHelper(driver);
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
                System.out.println("[MD] login ok: " + login.isLoginSuccessful());
            }
            new pageObject.configurations.users.UserCreatePage(driver).clickOnProfileIcon();
            page.clickInsightsTile("Maintenance");
            System.out.println("[MD] tracker: " + page.isTrackerDisplayed());
            page.clickTrackerAdd();
            page.chooseRequestForm("Breakdown (BDM)");
            System.out.println("[MD] form: " + page.isBdmFormDisplayed());
            WebElement dropdown = wait.waitForFirst(Locators.id("newRequestForm_scheduleMachineDropdown"), 10);
            System.out.println("[MD] dropdown: " + (dropdown == null ? "none" : dropdown.getAttribute("content-desc").replace('\n', '|')));
            action.tapElementRealistic(dropdown);
            for (int second = 0; second < 15; second++) {
                java.util.List<WebElement> buttons = driver.findElements(AppiumBy.className("android.widget.Button"));
                StringBuilder seen = new StringBuilder();
                for (WebElement b : buttons) seen.append(String.valueOf(b.getAttribute("content-desc")).replace('\n', '|')).append(" ; ");
                System.out.println("[MD] t+" + second + "s buttons: " + seen);
                if (seen.toString().contains("Quick QA APMS Production Machine")) break;
                wait.waitUntilTrue("tick", 1, () -> false);
            }
            java.nio.file.Files.writeString(java.nio.file.Paths.get("target", "machine-dropdown.xml"), driver.getPageSource());
        } finally {
            base.quitDriver();
        }
    }
}
