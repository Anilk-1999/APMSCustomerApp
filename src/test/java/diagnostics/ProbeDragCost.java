package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.ProductionPlanTestData;
import testBase.BaseClass;
import utilities.Locators;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Diagnostic — read-only: what one scroll costs on the automation machine's view and how far it moves the page, for
 * mobile: dragGesture at the suite's speed and faster, and for a W3C pointer drag of the same distance. The distance is
 * read from the "Machine Health Vitals" / "Production Plan" header's top before and after.
 *
 *   mvn test -Dtest=ProbeDragCost -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeDragCost {

    private static final By FAB = Locators.id("machine2Page_addFabBtn");
    private static final By ANCHOR = Locators.descriptionMatching("(?s)(Downtime|Production|Scrap|Rejection|Machine Health Vitals)\\n.*");

    private AndroidDriver driver;

    @Test
    public void dragCost() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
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
            long t = System.currentTimeMillis();
            while (driver.findElements(FAB).isEmpty() && System.currentTimeMillis() - t < 60000) { }

            timed("dragGesture speed 1200, 400 px", () -> drag(1200, 1100, 700));
            timed("W3C drag 300 ms, 400 px", () -> w3c(1100, 700, 300));
            timed("W3C drag 600 ms, 400 px", () -> w3c(1100, 700, 600));
            timed("W3C drag 300 ms, 800 px", () -> w3c(1300, 500, 300));
            timed("W3C drag 600 ms, 800 px", () -> w3c(1300, 500, 600));
            timed("dragGesture speed 1200, 400 px", () -> drag(1200, 1100, 700));
            timed("W3C drag 600 ms, 400 px UP", () -> w3c(700, 1100, 600));
            timed("W3C drag 600 ms, 800 px UP", () -> w3c(500, 1300, 600));
            timed("dragGesture speed 1200, 400 px UP", () -> drag(1200, 700, 1100));
        } finally {
            base.quitDriver();
        }
    }

    private void drag(int speed, int fromY, int toY) {
        driver.executeScript("mobile: dragGesture", Map.of("startX", 12, "startY", fromY, "endX", 12, "endY", toY, "speed", speed));
    }

    private void w3c(int fromY, int toY, int millis) {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence drag = new Sequence(finger, 0);
        drag.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), 12, fromY));
        drag.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        drag.addAction(finger.createPointerMove(Duration.ofMillis(millis), PointerInput.Origin.viewport(), 12, toY));
        drag.addAction(new Pause(finger, Duration.ofMillis(60)));
        drag.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(drag));
    }

    private void timed(String what, Runnable gesture) {
        String name = null;
        Integer before = null;
        for (org.openqa.selenium.WebElement a : driver.findElements(ANCHOR)) {
            name = a.getAttribute("content-desc").split("\n")[0];
            before = a.getRect().getY();
            break;
        }
        long t = System.currentTimeMillis();
        gesture.run();
        long cost = System.currentTimeMillis() - t;
        Integer after = null;
        if (name != null) {
            for (org.openqa.selenium.WebElement a : driver.findElements(Locators.descriptionStartingWith(name + "\n"))) after = a.getRect().getY();
        }
        String moved = name == null ? "no header to follow" : after == null ? "'" + name + "' left the screen" : (before - after) + " px ('" + name + "')";
        System.out.println("[DC] " + what + ": " + cost + " ms, page moved " + moved);
    }
}
