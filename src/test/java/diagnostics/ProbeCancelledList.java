package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Pause;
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
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Diagnostic - read-only: the Cancel scenario could not find a plan it had just cancelled in the Cancelled list (120
 * plans in today's range, 2026-11-06 01:54). Opens the Cancelled list and walks it top to bottom with slow drags,
 * printing the order of the plan numbers, where "End Of List" appears, and whether -Dplan is listed.
 *
 *   mvn test -Dtest=ProbeCancelledList -Dplan=#JS26A0276 -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeCancelledList {

    @Test
    public void walk() throws Exception {
        String wanted = System.getProperty("plan", "");
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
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
            for (WebElement e : driver.findElements(Locators.id("cancelledJob_filterTile"))) System.out.println("[CL] range tile: " + e.getAttribute("content-desc").replace('\n', '/'));
            Set<String> seen = new LinkedHashSet<>();
            List<String> times = new ArrayList<>();
            int still = 0;
            for (int drag = 0; drag < 80 && still < 2; drag++) {
                int before = seen.size();
                boolean end = false;
                for (WebElement e : driver.findElements(Locators.descriptionMatching("(?s)(#JS.*|End Of List)"))) {
                    String d = e.getAttribute("content-desc");
                    if (d.startsWith("End Of List")) { end = true; continue; }
                    String[] l = d.split("\n");
                    if (seen.add(l[0].trim()) && l.length > 2) times.add(l[0].trim() + "@" + l[2].trim());
                }
                if (end) System.out.println("[CL] End Of List seen after " + drag + " drags, " + seen.size() + " plans");
                still = seen.size() == before ? still + 1 : 0;
                if (end && still > 0) break;
                slowDrag(driver);
            }
            List<String> all = new ArrayList<>(seen);
            System.out.println("[CL] plans seen: " + all.size() + ", first " + (all.isEmpty() ? "-" : all.get(0)) + ", last " + (all.isEmpty() ? "-" : all.get(all.size() - 1)));
            System.out.println("[CL] first five: " + times.subList(0, Math.min(5, times.size())));
            System.out.println("[CL] last five: " + times.subList(Math.max(0, times.size() - 5), times.size()));
            System.out.println("[CL] " + wanted + " listed: " + seen.contains(wanted));
        } finally {
            base.quitDriver();
        }
    }

    private static void slowDrag(AndroidDriver driver) {
        int h = driver.manage().window().getSize().getHeight();
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence s = new Sequence(finger, 0);
        s.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), 12, (int) (h * 0.80)));
        s.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        s.addAction(finger.createPointerMove(Duration.ofMillis(300), PointerInput.Origin.viewport(), 12, (int) (h * 0.30)));
        s.addAction(new Pause(finger, Duration.ofMillis(60)));
        s.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(s));
    }
}
