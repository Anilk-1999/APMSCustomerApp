package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.ProductionPlanTestData;
import pageObject.insights.machines.ProductionPlanViewPage;
import testBase.BaseClass;
import utilities.Locators;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Diagnostic — read-only: the Cancelled list and the Cancelled Plan Details popup of #JS26A0159 (cancelled by
 * ProbePlanCancel). Prints every node's desc and id on both screens and saves them as
 * target/ids/production-plan/probe-cancelled-*.xml.
 *
 *   mvn test -Dtest=ProbeCancelledDetails -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeCancelledDetails {

    private static final String PLAN = "#JS26A0159";
    private static final Pattern NODE = Pattern.compile("<[^>]*content-desc=\"([^\"]*)\"[^>]*resource-id=\"([^\"]*)\"[^>]*bounds=\"([^\"]*)\"");

    @Test
    public void cancelledDetails() throws Exception {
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
            new UserCreatePage(driver).clickOnProfileIcon();
            new InsightsNavigationPage(driver).clickInsightsTile("Machines");
            new InsightsNavigationPage(driver).openMachineCard(ProductionPlanTestData.MACHINE);
            new ProductionPlanViewPage(driver).clickCell("Cancelled");
            List<WebElement> card = List.of();
            for (int i = 0; i < 20 && card.isEmpty(); i++) {
                card = driver.findElements(Locators.descriptionStartingWith(PLAN + "\n"));
                if (card.isEmpty()) driver.executeScript("mobile: dragGesture", Map.of("startX", 12, "startY", 1200, "endX", 12, "endY", 900, "speed", 1200));
            }
            dump(driver, "probe-cancelled-list");
            if (card.isEmpty()) throw new IllegalStateException(PLAN + " is not in the Cancelled list");
            Rectangle r = card.get(0).getRect();
            driver.executeScript("mobile: clickGesture", Map.of("x", r.getX() + 90, "y", r.getY() + r.getHeight() / 2));
            for (int i = 0; i < 10 && driver.findElements(Locators.description("Cancelled Plan Details")).isEmpty(); i++) {
                driver.findElements(Locators.descriptionStartingWith("Cancelled Plan Details"));
            }
            dump(driver, "probe-cancelled-details");
        } finally {
            base.quitDriver();
        }
    }

    private static void dump(AndroidDriver driver, String name) throws Exception {
        String source = driver.getPageSource();
        Files.writeString(Path.of("target", "ids", "production-plan", name + ".xml"), source);
        StringBuilder seen = new StringBuilder();
        Matcher m = NODE.matcher(source);
        while (m.find()) {
            if (m.group(1).isEmpty() && m.group(2).isEmpty()) continue;
            if (m.group(2).startsWith("com.android")) continue;
            seen.append("\n    '").append(m.group(1).replace("&#10;", "/")).append("' [").append(m.group(2)).append("] ").append(m.group(3));
        }
        System.out.println("[CD] " + name + ":" + seen);
    }
}
