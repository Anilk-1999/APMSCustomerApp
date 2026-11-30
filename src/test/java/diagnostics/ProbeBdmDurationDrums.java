package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.insights.maintenance.BdmCreatePage;
import testBase.BaseClass;
import utilities.ElementUtils;
import utilities.Locators;

import java.util.List;
import java.util.Map;

/**
 * Diagnostic - why does "User sets the Duration to 2 day 2 hour 2 min" take 62 s on average (run 2: 1420 s over 23
 * uses)? Opens the Select Duration popup and measures, on the day drum, what one slow drag of 70 px (the page object's
 * DRUM_STEP_PX) and of 140 px from the drum's CENTRE move it by, how long each takes to settle, and whether a plain
 * "mobile: scrollGesture" on the drum element moves it. Closes the popup with its X and leaves with "Yes, Exit" if asked:
 * nothing is saved.
 *
 *   mvn test -Dtest=ProbeBdmDurationDrums -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeBdmDurationDrums {

    private static final By DRUMS = AppiumBy.className("android.widget.SeekBar");

    @Test
    public void howDoTheDrumsMove() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            BdmCreatePage page = new BdmCreatePage(driver);
            ElementUtils wait = new ElementUtils(driver);
            new utilities.AuthGate(driver).clearIfShowing(60);
            LoginPage login = new LoginPage(driver);
            if (login.isOnboardingScreenDisplayed("Digitization")) {
                login.clickOnNextButton(); login.clickOnNextButton(); login.clickOnFinishButton();
            }
            if (login.isLoginScreenVisible()) {
                login.switchToTestEnvIfNeeded();
                login.enterEmail("anilkumar.m@apms.ai");
                login.enterPassword("1234");
                login.clickLogin();
                login.isLoginSuccessful();
            }
            new pageObject.configurations.users.UserCreatePage(driver).clickOnProfileIcon();
            page.clickInsightsTile("Maintenance");
            page.isTrackerDisplayed();
            page.clickTrackerAdd();
            page.chooseRequestForm("Breakdown (BDM)");
            page.isBdmFormDisplayed();
            page.openDurationPopup();

            Rectangle r = driver.findElements(DRUMS).get(0).getRect();
            int x = r.getX() + r.getWidth() / 2;
            int mid = r.getY() + r.getHeight() / 2;
            System.out.println("[DUR] day drum box y=" + r.getY() + ".." + (r.getY() + r.getHeight()) + " reads '" + reading(driver) + "'");
            for (int px : new int[] {70, 140, 70}) {
                long t0 = System.currentTimeMillis();
                driver.executeScript("mobile: dragGesture", Map.of("startX", x, "startY", mid + px / 2, "endX", x, "endY", mid - px / 2, "speed", 300));
                long dragged = System.currentTimeMillis() - t0;
                String[] last = {reading(driver)};
                long[] stableSince = {System.currentTimeMillis()};
                wait.waitUntilTrue("drum settled", 4, () -> {
                    String now = reading(driver);
                    if (!now.equals(last[0])) { last[0] = now; stableSince[0] = System.currentTimeMillis(); return false; }
                    return System.currentTimeMillis() - stableSince[0] >= 700;
                });
                System.out.println("[DUR] drag " + px + " px from the centre: drag call " + dragged + " ms, settled after "
                        + (System.currentTimeMillis() - t0) + " ms, reads '" + last[0] + "'");
            }
            long t1 = System.currentTimeMillis();
            WebElement drum = driver.findElements(DRUMS).get(1);
            driver.executeScript("mobile: scrollGesture", Map.of("elementId", ((org.openqa.selenium.remote.RemoteWebElement) drum).getId(),
                    "direction", "down", "percent", 0.25, "speed", 300));
            wait.waitUntilTrue("hour drum moved", 3, () -> !readings(driver).get(1).startsWith("0 "));
            System.out.println("[DUR] scrollGesture down 25% on the hour drum: " + (System.currentTimeMillis() - t1) + " ms, reads '" + readings(driver).get(1) + "'");

            driver.findElement(Locators.id("durationSelector_closeButton")).click();
            wait.waitUntilTrue("popup closed", 5, () -> !wait.isPresent(Locators.id("durationSelector_applyButton")));
            page.clickFormBack();
            if (page.isConfirmationDisplayed()) page.confirmYesExit();
            System.out.println("[DUR] tracker after leaving: " + page.isTrackerDisplayed());
        } finally {
            base.quitDriver();
        }
    }

    private static String reading(AndroidDriver driver) { return readings(driver).get(0); }

    private static List<String> readings(AndroidDriver driver) {
        return driver.findElements(DRUMS).stream().map(e -> String.valueOf(e.getAttribute("content-desc"))).toList();
    }
}
