package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import pageObject.configurations.login.LoginPage;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.ProductionPlanTestData;
import pageObject.insights.machines.ProductionPlanViewPage;
import testBase.BaseClass;
import utilities.ElementUtils;
import utilities.Locators;

import java.time.Duration;
import java.util.List;

/**
 * Diagnostic - read-only: how far does one fling travel on the Cancelled list (120 plans, numbered in order, oldest
 * first)? From the top, flings three times with each stroke shape and prints the first plan number on screen after each
 * - the jump in plan numbers is the distance in cards. A: one 120 ms move then up. B: six 16 ms moves then up.
 *
 *   mvn test -Dtest=ProbeFlingDistance -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeFlingDistance {

    private AndroidDriver driver;

    @Test
    public void fling() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            LoginPage login = new LoginPage(driver);
            if (login.isOnboardingScreenDisplayed("Digitization")) { login.clickOnNextButton(); login.clickOnNextButton(); login.clickOnFinishButton(); }
            By loggedIn = Locators.descriptionStartingWith("Talk & Go");
            ElementUtils wait = new ElementUtils(driver);
            if (!wait.waitUntilTrue("app ready", 30, () -> login.isLoginScreenVisible() || !driver.findElements(loggedIn).isEmpty())) {
                throw new IllegalStateException("Neither Login nor a logged-in screen appeared");
            }
            if (driver.findElements(loggedIn).isEmpty()) {
                login.switchToTestEnvIfNeeded();
                login.enterEmail("anilkumar.m@apms.ai");
                login.enterPassword("1234");
                login.clickLogin();
            }
            new InsightsNavigationPage(driver).openMachineView(ProductionPlanTestData.MACHINE);
            ProductionPlanViewPage view = new ProductionPlanViewPage(driver);
            view.scrollToSection();
            view.clickCell("Cancelled");
            wait.waitForPresence(Locators.id("cancelledJob_filterTile"), 20);
            System.out.println("[FL] top: " + firstPlan());
            for (int i = 1; i <= 3; i++) { strokeA(); System.out.println("[FL] after A" + i + ": " + firstPlan() + " / settled " + firstPlan()); }
            for (int i = 1; i <= 3; i++) { strokeB(); System.out.println("[FL] after B" + i + ": " + firstPlan() + " / settled " + firstPlan()); }
        } finally {
            base.quitDriver();
        }
    }

    private String firstPlan() {
        String first = "-";
        int top = Integer.MAX_VALUE;
        for (WebElement e : driver.findElements(Locators.descriptionMatching("(?s)(#JS.*|End Of List)"))) {
            int y = e.getRect().getY();
            if (y < top) { top = y; first = e.getAttribute("content-desc").split("\n")[0]; }
        }
        return first;
    }

    private void strokeA() {
        int h = driver.manage().window().getSize().getHeight();
        PointerInput f = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence s = new Sequence(f, 0);
        s.addAction(f.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), 12, (int) (h * 0.85)));
        s.addAction(f.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        s.addAction(f.createPointerMove(Duration.ofMillis(120), PointerInput.Origin.viewport(), 12, (int) (h * 0.15)));
        s.addAction(f.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(s));
    }

    private void strokeB() {
        int h = driver.manage().window().getSize().getHeight();
        int from = (int) (h * 0.85), to = (int) (h * 0.15);
        PointerInput f = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence s = new Sequence(f, 0);
        s.addAction(f.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), 12, from));
        s.addAction(f.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        for (int step = 1; step <= 6; step++) {
            s.addAction(f.createPointerMove(Duration.ofMillis(16), PointerInput.Origin.viewport(), 12, from - (from - to) * step / 6));
        }
        s.addAction(f.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(s));
    }
}
