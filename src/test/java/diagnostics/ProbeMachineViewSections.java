package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.ProductionPlanTestData;
import testBase.BaseClass;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Diagnostic — read-only: the order of the sections on the automation machine's view while it runs. Drags down in the
 * screen gutter 12 times and prints the first line, id and bounds of every section header and Production Plan cell on
 * screen after each drag (page sources in target/ids/production-plan/m2-sections-*.xml).
 *
 *   mvn test -Dtest=ProbeMachineViewSections -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeMachineViewSections {

    private static final Pattern NODE = Pattern.compile("<[^>]*content-desc=\"([^\"]*)\"[^>]*resource-id=\"([^\"]*)\"[^>]*bounds=\"([^\"]*)\"");

    @Test
    public void sections() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            LoginPage login = new LoginPage(driver);
            if (login.isOnboardingScreenDisplayed("Digitization")) { login.clickOnNextButton(); login.clickOnNextButton(); login.clickOnFinishButton(); }
            if (login.isLoginScreenVisible()) {
                login.switchToTestEnvIfNeeded();
                login.enterEmail("anilkumar.m@apms.ai");
                login.enterPassword("1234");
                login.clickLogin();
            }
            InsightsNavigationPage nav = new InsightsNavigationPage(driver);
            new UserCreatePage(driver).clickOnProfileIcon();
            nav.clickInsightsTile("Machines");
            nav.openMachineCard(ProductionPlanTestData.MACHINE);
            for (int i = 0; i <= 12; i++) {
                String source = driver.getPageSource();
                Files.writeString(Path.of("target", "ids", "production-plan", "m2-sections-" + i + ".xml"), source);
                StringBuilder seen = new StringBuilder();
                Matcher m = NODE.matcher(source);
                while (m.find()) {
                    String desc = m.group(1), id = m.group(2);
                    boolean section = desc.contains("&#10;") && desc.split("&#10;").length >= 2 && !desc.startsWith("#") && id.isEmpty() && desc.length() < 120;
                    if (section || id.startsWith("m2ProductionPlan_")) seen.append("\n    ").append(desc.split("&#10;")[0]).append(" [").append(id).append("] ").append(m.group(3));
                }
                System.out.println("[MS] after " + i + " drags:" + seen);
                driver.executeScript("mobile: dragGesture", Map.of("startX", 12, "startY", 1100, "endX", 12, "endY", 700, "speed", 1200));
            }
        } finally {
            base.quitDriver();
        }
    }
}
