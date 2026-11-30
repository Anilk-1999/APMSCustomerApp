package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import pageObject.configurations.login.LoginPage;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.ProductionPlanControlPlanPage;
import pageObject.insights.machines.ProductionPlanCreatePage;
import pageObject.insights.machines.ProductionPlanTestData;
import pageObject.insights.machines.ProductionPlanViewPage;
import testBase.BaseClass;
import utilities.Locators;

import java.io.File;
import java.nio.file.Files;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Diagnostic — read-only: why does a tap on a freshly added product's Control Plan (Reminder) row sometimes open
 * nothing (5 of ~80 opens on 2026-11-05)? Repeats the scenario sequence — add the product, Submit the sheet, tap the
 * row the way the suite does — and polls what the screen does after every tap. When a tap opens nothing it saves a
 * screenshot to target/probe-cp-tap and tries a clickGesture at the same point. Half the rounds reuse the form (remove
 * the product, add it again), half leave and open a fresh form. The plan is never submitted.
 *
 *   mvn test -Dtest=ProbeCpRowTap -Dudid=emulator-5554 -DdevicePin=1234 -Drounds=16
 */
public class ProbeCpRowTap {

    private static final String PRODUCT = "10*10 Products";
    private static final By ROW = Locators.idMatching("jsCp_row_.*");
    private static final By OPENED = Locators.idMatching("jsCp_section_.*|jsCp_machine");

    private AndroidDriver driver;

    @Test
    public void tapRow() throws Exception {
        int rounds = Integer.getInteger("rounds", 16);
        File out = new File("target/probe-cp-tap");
        out.mkdirs();
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            LoginPage login = new LoginPage(driver);
            if (login.isOnboardingScreenDisplayed("Digitization")) { login.clickOnNextButton(); login.clickOnNextButton(); login.clickOnFinishButton(); }
            By loggedIn = Locators.descriptionStartingWith("Talk & Go");
            if (!new utilities.ElementUtils(driver).waitUntilTrue("app ready", 30, () -> login.isLoginScreenVisible() || !driver.findElements(loggedIn).isEmpty())) {
                throw new IllegalStateException("Neither Login nor a logged-in screen appeared");
            }
            if (driver.findElements(loggedIn).isEmpty()) {
                login.switchToTestEnvIfNeeded();
                login.enterEmail("anilkumar.m@apms.ai");
                login.enterPassword("1234");
                login.clickLogin();
            }
            InsightsNavigationPage nav = new InsightsNavigationPage(driver);
            ProductionPlanViewPage view = new ProductionPlanViewPage(driver);
            ProductionPlanCreatePage form = new ProductionPlanCreatePage(driver);
            ProductionPlanControlPlanPage cp = new ProductionPlanControlPlanPage(driver);
            int missed = 0;
            for (int round = 1; round <= rounds; round++) {
                boolean fresh = true;
                if (round > 1) cp.returnToMachineView();
                nav.openMachineView(ProductionPlanTestData.MACHINE);
                view.ensureBelowLimit();
                view.clickSectionAdd();
                form.openProductSheet();
                form.tickProduct(PRODUCT);
                form.submitProductSheet();
                long sheetClosed = System.currentTimeMillis();
                cp.rowText(PRODUCT);
                Rectangle row = driver.findElement(ROW).getRect();
                int x = row.getX() + row.getWidth() / 2, y = row.getY() + row.getHeight() / 2;
                long beforeTap = System.currentTimeMillis();
                realisticTap(x, y);
                long openedAfter = waitOpened(8000);
                String line = "[CT] round " + round + (fresh ? " fresh form" : " same form") + " | row " + row.getY() + ".." + (row.getY() + row.getHeight())
                        + " | tap " + (beforeTap - sheetClosed) + " ms after the sheet closed | ";
                if (openedAfter >= 0) {
                    System.out.println(line + "opened in " + openedAfter + " ms");
                } else {
                    missed++;
                    Files.write(new File(out, "round" + round + "-missed.png").toPath(), driver.getScreenshotAs(OutputType.BYTES));
                    System.out.println(line + "OPENED NOTHING. On screen: " + view.visibleMessages());
                    Rectangle again = driver.findElement(ROW).getRect();
                    System.out.println("[CT]   row now " + again.getY() + ".." + (again.getY() + again.getHeight()) + ", enabled=" + driver.findElement(ROW).getAttribute("enabled"));
                    realisticTap(x, y);
                    long second = waitOpened(8000);
                    System.out.println("[CT]   second realistic tap: " + (second >= 0 ? "opened in " + second + " ms" : "nothing"));
                    if (second < 0) {
                        driver.executeScript("mobile: clickGesture", Map.of("x", x, "y", y));
                        long gesture = waitOpened(8000);
                        System.out.println("[CT]   clickGesture: " + (gesture >= 0 ? "opened in " + gesture + " ms" : "nothing"));
                        if (gesture < 0) {
                            driver.findElement(ROW).click();
                            long click = waitOpened(8000);
                            System.out.println("[CT]   element click: " + (click >= 0 ? "opened in " + click + " ms" : "nothing"));
                            if (click < 0) {
                                Files.write(new File(out, "round" + round + "-dead.png").toPath(), driver.getScreenshotAs(OutputType.BYTES));
                                Files.writeString(new File(out, "round" + round + "-dead.xml").toPath(), driver.getPageSource());
                                System.out.println("[CT]   row stays dead - stopping");
                                break;
                            }
                        }
                    }
                }
                cp.clickBack();
            }
            System.out.println("[CT] missed " + missed + " of " + rounds);
            cp.returnToMachineView();
        } finally {
            base.quitDriver();
        }
    }

    private long waitOpened(long millis) {
        long start = System.currentTimeMillis();
        while (System.currentTimeMillis() - start < millis) {
            if (!driver.findElements(OPENED).isEmpty()) return System.currentTimeMillis() - start;
        }
        return -1;
    }

    private void realisticTap(int x, int y) {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 1);
        tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
        tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        tap.addAction(finger.createPointerMove(Duration.ofMillis(120), PointerInput.Origin.viewport(), x, y));
        tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(tap));
    }
}
