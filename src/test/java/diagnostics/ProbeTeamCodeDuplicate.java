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

import java.util.LinkedHashSet;
import java.util.Set;

/**
 *   mvn test -Dtest=ProbeTeamCodeDuplicate -Dudid=emulator-5554 -DdevicePin=1234
 *
 * Submits a valid team that reuses an existing team's code. Creates one team if duplicates are allowed.
 */
public class ProbeTeamCodeDuplicate {

    @Test
    public void probeDuplicateCode() throws Exception {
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

            String existing = page.waitForRows(r -> r.stream().anyMatch(t -> t.code().length() >= 2), 10)
                    .stream().filter(t -> t.code().length() >= 2).findFirst().orElseThrow().code();
            int before = page.headerCount();
            String name = "ProbeDupCode" + (System.currentTimeMillis() % 10000);
            System.out.println("[DC] reusing existing code '" + existing + "' for '" + name + "'; count before " + before);

            page.clickAddButton();
            page.type(Field.CODE, existing);
            page.type(Field.NAME, name);
            page.clickAddMember();
            page.pickMenuOption("memberOperatorField", 0, 0);
            page.pickMenuOption("memberLevelField", 0, 0);
            page.clickSubmitButton();

            Set<String> seen = new LinkedHashSet<>();
            long end = System.currentTimeMillis() + 8000;
            while (System.currentTimeMillis() < end) {
                for (WebElement n : driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().descriptionMatches(\".+\")"))) {
                    try {
                        String d = n.getAttribute("content-desc");
                        if (d.contains("notification") || d.matches("[0-9]{1,2}:[0-9]{2}.*")) continue;
                        if (seen.add(d)) System.out.println("[DC]    \"" + d.replace("\n", " / ") + "\"");
                    } catch (Exception stale) { /* next */ }
                }
            }
            boolean open = page.isAnyPopupOpen();
            System.out.println("[DC] popup still open: " + open + "; code hint = '" + (open ? page.hint(Field.CODE) : "-") + "'");
            if (open) {
                page.clickCloseButton();
                if (page.isExitAlertDisplayed(4)) page.confirmExit();
            }
            System.out.println("[DC] count after: " + page.waitForHeaderCount(n -> n >= 0, 10) + " (before " + before + ")");
        } finally {
            base.quitDriver();
        }
    }
}
