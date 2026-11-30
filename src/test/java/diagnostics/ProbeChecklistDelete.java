package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import pageObject.configurations.users.UserCreatePage;
import pageObject.configurations.login.LoginPage;
import testBase.BaseClass;
import utilities.Locators;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Diagnostic — why does tapping the delete icon of machine X remove the machine BELOW it?
 *
 * The ids are correct (verified against the captured dumps), so this prints each remove button's
 * id together with its screen rectangle, taps the first one, and reports which machine actually
 * left the checklist.
 *
 *   mvn test -Dtest=ProbeChecklistDelete -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeChecklistDelete {

    private static final String REMOVE_PREFIX = "addMcGroup_removeMachineBtn";
    private static final By REMOVE_ANY   = Locators.idStartingWith(REMOVE_PREFIX);
    private static final By ROW_ANY      = Locators.idStartingWith("mcGroup_row");
    private static final By EDIT_ACTION  = AppiumBy.accessibilityId("Edit");
    private static final By EDIT_POPUP   = AppiumBy.accessibilityId("Edit Machine Group");

    @Test
    public void probe() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Machine Groups");

            // Open the first record that actually has more than one machine in it.
            List<WebElement> rows = driver.findElements(ROW_ANY);
            System.out.println("[Probe] list rows: " + rows.size());
            for (int i = 0; i < rows.size() && i < 6; i++) {
                openEditFor(driver, i);
                if (driver.findElements(REMOVE_ANY).size() >= 2) break;
                closePopup(driver);
            }
            if (driver.findElements(REMOVE_ANY).size() < 2) {
                System.out.println("[Probe] no record with 2+ machines — nothing to measure");
                return;
            }

            // Grow the checklist the way the failing scenario does: the popup then outgrows the
            // screen and its header slides under the status bar.
            addEveryMachine(driver);

            System.out.println("[Probe] screen = " + driver.manage().window().getSize());
            List<String> before = report(driver, "BEFORE");

            WebElement first = driver.findElements(REMOVE_ANY).get(0);
            String targetId  = idOf(first);
            Rectangle box    = first.getRect();
            int tapX = box.getX() + box.getWidth() / 2;
            int tapY = box.getY() + box.getHeight() / 2;
            System.out.println("[Probe] tapping " + targetId + " at (" + tapX + "," + tapY + ")");

            // Exactly what the page object does today
            driver.executeScript("mobile: clickGesture", java.util.Map.of("x", tapX, "y", tapY));
            new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(8))
                    .pollingEvery(Duration.ofMillis(300))
                    .ignoring(Exception.class)
                    .until(d -> d.findElements(REMOVE_ANY).size() < before.size());

            List<String> after = report(driver, "AFTER");
            List<String> lost = new ArrayList<>(before);
            lost.removeAll(after);
            System.out.println("[Probe] asked to remove " + targetId + " — actually removed " + lost);
        } finally {
            base.quitDriver();
        }
    }

    /** Opens the Select Machines sheet, taps Select All, and submits. */
    private void addEveryMachine(AndroidDriver driver) {
        List<WebElement> plus = driver.findElements(Locators.id("addMcGroup_addMachineBtn"));
        if (plus.isEmpty()) { System.out.println("[Probe] no '+' button"); return; }
        plus.get(0).click();
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(d -> !d.findElements(Locators.id("mcGroupBottomList_submitBtn")).isEmpty());
        } catch (Exception noSheet) { System.out.println("[Probe] sheet did not open"); return; }
        List<WebElement> all = driver.findElements(Locators.id("mcGroupBottomList_selectAllBtn"));
        if (!all.isEmpty()) all.get(0).click();
        List<WebElement> submit = driver.findElements(Locators.id("mcGroupBottomList_submitBtn"));
        if (!submit.isEmpty()) submit.get(0).click();
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(d -> d.findElements(Locators.id("mcGroupBottomList_submitBtn")).isEmpty());
        } catch (Exception stillOpen) { System.out.println("[Probe] sheet did not close"); }
        System.out.println("[Probe] checklist now has " + driver.findElements(REMOVE_ANY).size() + " rows");
    }

    private List<String> report(AndroidDriver driver, String tag) {
        List<String> ids = new ArrayList<>();
        System.out.println("[Probe] --- " + tag + " ---");
        for (WebElement e : driver.findElements(REMOVE_ANY)) {
            try {
                Rectangle r = e.getRect();
                String id = idOf(e);
                ids.add(id);
                System.out.println("[Probe]    " + id
                        + "  x=" + r.getX() + " y=" + r.getY()
                        + " w=" + r.getWidth() + " h=" + r.getHeight()
                        + "  centreY=" + (r.getY() + r.getHeight() / 2));
            } catch (Exception stale) { /* skip */ }
        }
        // the rows themselves, to compare the layout the user sees
        for (WebElement e : driver.findElements(AppiumBy.xpath(
                "//android.view.View[string-length(@content-desc)>0]"
                + "[android.view.View[starts-with(@resource-id,'" + REMOVE_PREFIX + "_')]]"))) {
            try {
                Rectangle r = e.getRect();
                System.out.println("[Probe]    ROW \"" + e.getAttribute("content-desc") + "\""
                        + "  y=" + r.getY() + " h=" + r.getHeight());
            } catch (Exception stale) { /* skip */ }
        }
        return ids;
    }

    private String idOf(WebElement e) {
        String id = e.getAttribute("resource-id");
        int at = id == null ? -1 : id.indexOf(REMOVE_PREFIX + "_");
        return at < 0 ? "?" : id.substring(at + REMOVE_PREFIX.length() + 1);
    }

    private void openEditFor(AndroidDriver driver, int index) {
        List<WebElement> rows = driver.findElements(ROW_ANY);
        if (index >= rows.size()) return;
        driver.executeScript("mobile: swipeGesture", java.util.Map.of(
                "elementId", ((org.openqa.selenium.remote.RemoteWebElement) rows.get(index)).getId(),
                "direction", "left", "percent", 0.75));
        List<WebElement> edit = driver.findElements(EDIT_ACTION);
        if (!edit.isEmpty()) edit.get(0).click();
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(d -> !d.findElements(EDIT_POPUP).isEmpty());
        } catch (Exception notOpen) { /* reported by the caller */ }
    }

    private void closePopup(AndroidDriver driver) {
        List<WebElement> close = driver.findElements(Locators.id("popupTitle_close"));
        if (!close.isEmpty()) close.get(0).click();
        List<WebElement> exit = driver.findElements(AppiumBy.accessibilityId("Yes, Exit"));
        if (!exit.isEmpty()) exit.get(0).click();
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton(); login.clickOnNextButton(); login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) return;
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[Probe] login ok: " + login.isLoginSuccessful());
    }
}
