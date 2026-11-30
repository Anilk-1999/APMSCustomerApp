package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;
import utilities.KeyboardUtils;
import utilities.Locators;
import utilities.SearchUtils;
import utilities.SwipeHelper;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 *   mvn test -Dtest=ProbeReasonCleanup -Dreason=#ALA0117 -DreasonName="alarm name ftc" -Dudid=emulator-5554 -DdevicePin=1234
 *
 * Deletes ONE Reason a probe created, named by its #ID and name, and prints both delete dialogs and what follows. It
 * refuses to touch a row whose #ID is not the one given.
 */
public class ProbeReasonCleanup {

    private static final String ID = System.getProperty("reason", "");
    private static final String NAME = System.getProperty("reasonName", "");

    private static final By ROWS = Locators.idMatching("reasonWidget_row_[0-9]+");
    private static final By REVIEW = AppiumBy.accessibilityId("Review Deletion");
    private static final By REVIEW_DELETE = Locators.id("configDeletion_deleteBtn");
    private static final By CONFIRM_DELETE = Locators.id("deletePopup_deleteBtn");

    private AndroidDriver driver;
    private ActionHelper act;

    @Test
    public void deleteProbeReason() throws Exception {
        if (!ID.matches("#ALA[0-9]+") || NAME.isBlank()) throw new IllegalArgumentException("Give -Dreason=#ALA... and -DreasonName=...");
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        act = new ActionHelper(driver);
        try {
            if (!driver.findElements(REVIEW).isEmpty()) {
                List<WebElement> id = driver.findElements(AppiumBy.accessibilityId(ID));
                if (id.isEmpty()) throw new IllegalStateException("Review Deletion is open for another Reason: refusing");
                printReviewText();
                act.tapElementRealistic(waitFor(REVIEW_DELETE, 5));
                watch("after Review Deletion's Delete", 5);
                return;
            }
            for (int i = 0; i < 3 && !driver.findElements(Locators.id("popupTitle_close")).isEmpty(); i++) {
                org.openqa.selenium.Rectangle r = driver.findElements(Locators.id("popupTitle_close")).get(0).getRect();
                int y = Math.min(Math.max(r.getY() + r.getHeight() / 2, utilities.DeviceMetrics.statusBarHeight(driver) + 12), r.getY() + r.getHeight() - 4);
                act.tapAtRealistic(r.getX() + r.getWidth() / 2, y);
                watch("after closing a popup left open", 2);
                List<WebElement> exit = driver.findElements(Locators.id("backPop_confirmExitBtn"));
                if (!exit.isEmpty()) act.tapElementRealistic(exit.get(0));
            }
            start();
            new SearchUtils(driver).ensureSearchClosed();
            new SearchUtils(driver).searchRecord(NAME);
            new KeyboardUtils(driver).dismissKeyboardWithoutBack();
            WebElement row = null;
            long end = System.currentTimeMillis() + 10_000;
            while (row == null && System.currentTimeMillis() < end) {
                for (WebElement r : driver.findElements(ROWS)) {
                    if (r.getAttribute("content-desc").startsWith(ID + "\n")) row = r;
                }
            }
            if (row == null) {
                System.out.println("[RC] " + ID + " '" + NAME + "' is not listed: nothing to delete");
                return;
            }
            new SwipeHelper(driver).swipeRightToLeft(row);
            act.tapElementRealistic(waitFor(Locators.idMatching("reasonWidget_row_[0-9]+_delete"), 5));
            watch("Delete Confirmation", 2);
            act.tapElementRealistic(waitFor(CONFIRM_DELETE, 5));
            watch("after the first Delete", 3);
            if (driver.findElements(REVIEW).isEmpty()) {
                System.out.println("[RC] no Review Deletion came");
                return;
            }
            printReviewText();
            act.tapElementRealistic(waitFor(REVIEW_DELETE, 5));
            watch("after Review Deletion's Delete", 5);
        } finally {
            base.quitDriver();
        }
    }

    private void printReviewText() {
        for (WebElement n : driver.findElements(Locators.descriptionContaining("can be deleted"))) {
            String d = n.getAttribute("content-desc");
            StringBuilder codes = new StringBuilder();
            d.chars().filter(c -> c > 127).forEach(c -> codes.append(String.format(" U+%04X", c)));
            System.out.println("[RC] review text: '" + d + "' non-ASCII:" + codes);
        }
    }

    private void watch(String tag, int secs) {
        System.out.println("[RC] --- " + tag + " ---");
        Set<String> seen = new LinkedHashSet<>();
        long end = System.currentTimeMillis() + secs * 1000L;
        while (System.currentTimeMillis() < end) {
            for (WebElement n : driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().descriptionMatches(\".+\")"))) {
                try {
                    String d = n.getAttribute("content-desc");
                    if (d.contains("notification") || d.matches("[0-9]{1,2}:[0-9]{2}.*")) continue;
                    if (seen.add(d)) System.out.println("[RC]    \"" + d.replace("\n", " / ") + "\"");
                } catch (Exception stale) {
                    System.out.println("[RC]    <stale node>");
                }
            }
        }
    }

    private WebElement waitFor(By by, int secs) {
        long end = System.currentTimeMillis() + secs * 1000L;
        while (System.currentTimeMillis() < end) {
            List<WebElement> found = driver.findElements(by);
            if (!found.isEmpty()) return found.get(0);
        }
        throw new IllegalStateException("Not found within " + secs + " s: " + by);
    }

    private void start() {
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
        if (!driver.findElements(ROWS).isEmpty()) return;
        UserCreatePage nav = new UserCreatePage(driver);
        nav.clickOnProfileIcon();
        nav.clickOnSectionHeader("Configurations");
        nav.clickOnFeature("Reasons");
        waitFor(ROWS, 20);
    }
}
