package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.operatorteams.OperatorTeamPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;

import java.nio.file.Files;
import java.nio.file.Paths;

/**
 *   mvn test -Dtest=ProbeTeamExitAlert -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeTeamExitAlert {

    @Test
    public void probeTeamExitAlert() throws Exception {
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
            page.clickAddMember();
            page.clickCloseButton();
            System.out.println("[EA] alert shown: " + page.isExitAlertDisplayed(5));
            String src = driver.getPageSource();
            Files.writeString(Paths.get("target", "ids", "teams-30-exit-alert.xml"), src);
            for (String node : src.split("<")) {
                if (!node.contains("package=\"" + testBase.BaseClass.APP_PACKAGE + "\"")) continue;
                String id = attr(node, "resource-id"), desc = attr(node, "content-desc"), cls = attr(node, "class");
                if (id.isEmpty() && desc.isEmpty()) continue;
                System.out.println("[EA]    " + cls.substring(cls.lastIndexOf('.') + 1) + " id=" + id + " desc=\"" + desc + "\" clickable="
                        + attr(node, "clickable") + " bounds=" + attr(node, "bounds"));
            }
        } finally {
            base.quitDriver();
        }
    }

    private static String attr(String node, String name) {
        String open = " " + name + "=\"";
        int a = node.indexOf(open);
        if (a < 0) return "";
        int b = node.indexOf('"', a + open.length());
        return b < 0 ? "" : node.substring(a + open.length(), b);
    }
}
