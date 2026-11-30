package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import pageObject.configurations.login.LoginPage;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.ProductionPlanControlPlanPage;
import pageObject.insights.machines.ProductionPlanCreatePage;
import pageObject.insights.machines.ProductionPlanTestData;
import pageObject.insights.machines.ProductionPlanViewPage;
import testBase.BaseClass;
import utilities.ElementUtils;
import utilities.Locators;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Diagnostic — read-only: does the floating "Talk & Go" mic bubble swallow taps across its whole height band? On a plan
 * form whose Control Plan (Reminder) row sits at the bubble's height, taps the row at its middle, near its bottom edge
 * and at its far left, printing which tap opened the Control Plan; then tries to drag the bubble up the screen. The
 * form is never submitted.
 *
 *   mvn test -Dtest=ProbeMicBubbleBand -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeMicBubbleBand {

    private static final By ROW = Locators.idMatching("jsCp_row_.*");
    private static final By OPENED = Locators.idMatching("jsCp_section_.*|jsCp_machine");
    private static final By BACK = Locators.id("jsCp_backBtn");

    private AndroidDriver driver;

    @Test
    public void band() throws Exception {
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
            new InsightsNavigationPage(driver).openMachineView(ProductionPlanTestData.MACHINE);
            ProductionPlanViewPage view = new ProductionPlanViewPage(driver);
            ProductionPlanCreatePage form = new ProductionPlanCreatePage(driver);
            view.ensureBelowLimit();
            view.clickSectionAdd();
            form.openProductSheet();
            form.tickProduct("10*10 Products");
            form.submitProductSheet();
            for (int i = 0; i < 4; i++) drag(12, 1200, 600);
            Rectangle row = driver.findElement(ROW).getRect();
            System.out.println("[MB] row " + row.getY() + ".." + (row.getY() + row.getHeight()) + " | mic pixel at (697,1365): " + color(697, 1365));
            int mid = row.getY() + row.getHeight() / 2;
            tryTap("middle x=360 y=" + mid, 360, mid);
            tryTap("bottom edge x=360 y=" + (row.getY() + row.getHeight() - 6), 360, row.getY() + row.getHeight() - 6);
            tryTap("far left x=60 y=" + mid, 60, mid);
            drag(697, 1365, 600);
            System.out.println("[MB] after dragging the bubble: pixel at (697,1365) " + color(697, 1365) + ", at (697,600) " + color(697, 600));
            tryTap("middle again x=360 y=" + mid, 360, mid);
            new ProductionPlanControlPlanPage(driver).returnToMachineView();
        } finally {
            base.quitDriver();
        }
    }

    private void tryTap(String what, int x, int y) {
        driver.executeScript("mobile: clickGesture", Map.of("x", x, "y", y));
        boolean opened = new ElementUtils(driver).waitForPresence(OPENED, 6);
        System.out.println("[MB] tap " + what + " -> Control Plan opened: " + opened);
        if (opened) {
            driver.findElement(BACK).click();
            new ElementUtils(driver).waitForPresence(Locators.id("addNewPlan_submitBtn"), 10);
        }
    }

    private void drag(int x, int fromY, int toY) {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence s = new Sequence(finger, 0);
        s.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, fromY));
        s.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        s.addAction(new Pause(finger, Duration.ofMillis(300)));
        s.addAction(finger.createPointerMove(Duration.ofMillis(600), PointerInput.Origin.viewport(), x, toY));
        s.addAction(new Pause(finger, Duration.ofMillis(100)));
        s.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(s));
    }

    private String color(int x, int y) throws Exception {
        java.awt.image.BufferedImage shot = javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(driver.getScreenshotAs(OutputType.BYTES)));
        return String.format("#%06X", shot.getRGB(x, y) & 0xFFFFFF);
    }
}
