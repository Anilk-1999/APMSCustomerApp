package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.operatorteams.OperatorTeamPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 *   mvn test -Dtest=ProbeTeamNoChangeSave -Dudid=emulator-5554 -DdevicePin=1234
 *
 * Opens Edit on the first team and taps Save without changing anything. Saves nothing new.
 */
public class ProbeTeamNoChangeSave {

    @Test
    public void probeNoChangeSave() throws Exception {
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
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Operator Team");
            OperatorTeamPage page = new OperatorTeamPage(driver);

            List<OperatorTeamPage.TeamRow> rows = page.waitForRows(r -> !r.isEmpty(), 10);
            String name = rows.get(0).name();
            System.out.println("[NS] opening Edit on '" + name + "'");
            page.swipeRecordRightToLeft(name);
            page.clickEditOnSwipedRow();
            page.clickSubmitButton();

            Set<String> seen = new LinkedHashSet<>();
            long end = System.currentTimeMillis() + 8000;
            while (System.currentTimeMillis() < end) {
                for (WebElement n : driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().descriptionMatches(\".+\")"))) {
                    try {
                        String d = n.getAttribute("content-desc");
                        if (d.contains("notification") || d.matches("[0-9]{1,2}:[0-9]{2} [AP]M")) continue;
                        if (seen.add(d)) System.out.println("[NS] +" + (8000 - (end - System.currentTimeMillis())) + "ms  \"" + d.replace("\n", " / ") + "\"");
                    } catch (Exception stale) { /* next */ }
                }
            }
            System.out.println("[NS] Edit popup still open after 8 s: " + page.isEditPopupOpenNow());
            Files.writeString(Paths.get("target", "ids", "teams-31-no-change-save.xml"), driver.getPageSource());
            if (page.isEditPopupOpenNow()) {
                page.clickCloseButton();
                if (page.isExitAlertDisplayed(3)) page.confirmExit();
            }
        } finally {
            base.quitDriver();
        }
    }
}
