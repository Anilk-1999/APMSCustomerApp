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

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/**
 *   mvn test -Dtest=ProbeTeamRules -Dudid=emulator-5554 -DdevicePin=1234
 *
 * Field caps, member validation, spaces-only name, duplicate operator offer. Never saves a team.
 */
public class ProbeTeamRules {

    @Test
    public void probeTeamRules() throws Exception {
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

            page.clickAddButton();
            for (Field f : Field.values()) {
                String kept = page.type(f, "A".repeat(300));
                System.out.println("[TR] " + f + " kept " + kept.length() + " of 300 characters");
            }
            page.type(Field.CODE, "");
            page.type(Field.DESCRIPTION, "");

            page.type(Field.NAME, "     ");
            page.clickAddMember();
            page.clickSubmitButton();
            System.out.println("[TR] after Submit with spaces-only name and an empty member:");
            System.out.println("[TR]    name hint = " + page.waitForHint(Field.NAME, h -> h.contains("required"), 6));
            System.out.println("[TR]    member 1 Operator error = " + page.waitForMemberFieldError("memberOperatorField", 0, 6));
            System.out.println("[TR]    member 1 Level error    = " + page.waitForMemberFieldError("memberLevelField", 0, 3));
            for (WebElement n : driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"required\")"))) {
                System.out.println("[TR]    message node desc='" + n.getAttribute("content-desc") + "' bounds=" + n.getRect());
            }
            WebElement op = driver.findElement(AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"addPrrOperatorTeam_memberOperatorField_0\")"));
            System.out.println("[TR]    operator field desc after submit = '" + op.getAttribute("content-desc") + "' bounds=" + op.getRect());
            Files.writeString(Paths.get("target", "ids", "teams-20-member-errors.xml"), driver.getPageSource());

            String first = page.pickMenuOption("memberOperatorField", 0, 0);
            page.clickAddMember();
            List<String> offered = page.openMemberMenu("memberOperatorField", 1);
            System.out.println("[TR] member 1 operator = '" + first + "'; member 2's menu offers it again: " + offered.contains(first)
                    + " (" + offered.size() + " options)");
            List<WebElement> scrim = driver.findElements(AppiumBy.accessibilityId("Dismiss"));
            if (!scrim.isEmpty()) {
                org.openqa.selenium.Rectangle r = scrim.get(0).getRect();
                driver.executeScript("mobile: clickGesture", java.util.Map.of("x", r.getWidth() / 2, "y", 40));
            }
            page.clickCloseButton();
            if (page.isExitAlertDisplayed(4)) page.confirmExit();
        } finally {
            base.quitDriver();
        }
    }
}
