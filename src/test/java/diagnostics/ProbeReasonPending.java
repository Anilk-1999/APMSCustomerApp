package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;
import utilities.DeviceMetrics;
import utilities.KeyboardUtils;
import utilities.Locators;
import utilities.SearchUtils;
import utilities.SwipeHelper;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 *   mvn test -Dtest=ProbeReasonPending -DreasonName="alarm name ftc" -Dudid=emulator-5554 -DdevicePin=1234
 *
 * Read-only: what a Reason in "Delete Pending" still offers - its row, a tap, a swipe, a long press - and whether its
 * name is back in the Reason Name dropdown. Every popup it opens is closed without saving or deleting.
 */
public class ProbeReasonPending {

    private static final String NAME = System.getProperty("reasonName", "");

    private static final By ROWS = Locators.idMatching("reasonWidget_row_[0-9]+");
    private static final By ADD = Locators.id("reason_addBtn");
    private static final By NAME_DD = Locators.id("addNewPage_reasonNameDropdown");
    private static final By CLOSE = Locators.id("popupTitle_close");
    private static final By BARRIER = AppiumBy.accessibilityId("Dismiss");
    private static final By MENU_SEARCH = AppiumBy.xpath("//android.widget.EditText[@hint='Search...']");

    private AndroidDriver driver;
    private ActionHelper act;

    @Test
    public void probePendingReason() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        act = new ActionHelper(driver);
        try {
            start();
            SearchUtils search = new SearchUtils(driver);
            search.ensureSearchClosed();
            search.searchRecord(NAME);
            new KeyboardUtils(driver).dismissKeyboardWithoutBack();
            watch("search '" + NAME + "'", 2);
            if (System.getProperty("rowChecks", "true").equals("true")) rowChecks(search);
            search.ensureSearchClosed();
            act.tapElementRealistic(waitFor(ADD, 10));
            waitFor(NAME_DD, 10);
            act.tapElementRealistic(waitFor(NAME_DD, 5));
            waitFor(BARRIER, 5);
            new KeyboardUtils(driver).clearAndType(waitFor(MENU_SEARCH, 5), NAME);
            new KeyboardUtils(driver).dismissKeyboardWithoutBack();
            watch("Reason Name dropdown searched for '" + NAME + "'", 2);
            act.tapAtRealistic(DeviceMetrics.screenSize(driver).getWidth() / 2, DeviceMetrics.statusBarHeight(driver) + 60);
            closeIfOpen("Add");
        } finally {
            base.quitDriver();
        }
    }

    private void rowChecks(SearchUtils search) {
        {
            WebElement row = ownRow();
            System.out.println("[RP] row: " + row.getAttribute("content-desc").replace("\n", " / "));
            act.tapElementRealistic(row);
            watch("after tapping the pending row", 3);
            closeIfOpen("View of a pending Reason");
            new SwipeHelper(driver).swipeRightToLeft(ownRow());
            watch("after swiping the pending row", 2);
            System.out.println("[RP] swipe shows Edit: " + !driver.findElements(Locators.idMatching("reasonWidget_row_[0-9]+_edit")).isEmpty()
                    + " Delete: " + !driver.findElements(Locators.idMatching("reasonWidget_row_[0-9]+_delete")).isEmpty());
            act.tapAtRealistic(DeviceMetrics.screenSize(driver).getWidth() / 2, DeviceMetrics.statusBarHeight(driver) + 200);
            new SwipeHelper(driver).longPress(ownRow());
            watch("after long-pressing the pending row", 2);
            act.tapAtRealistic(DeviceMetrics.screenSize(driver).getWidth() / 2, DeviceMetrics.statusBarHeight(driver) + 60);
            watch("after the scrim tap", 1);
        }
    }

    private WebElement ownRow() {
        long end = System.currentTimeMillis() + 10_000;
        while (System.currentTimeMillis() < end) {
            for (WebElement r : driver.findElements(ROWS)) {
                String d = r.getAttribute("content-desc");
                if (d != null && d.split("\n").length > 1 && d.split("\n")[1].trim().equals(NAME)) return r;
            }
        }
        throw new IllegalStateException("'" + NAME + "' is not listed");
    }

    private void closeIfOpen(String what) {
        List<WebElement> close = driver.findElements(CLOSE);
        if (close.isEmpty()) return;
        Rectangle r = close.get(0).getRect();
        int y = Math.min(Math.max(r.getY() + r.getHeight() / 2, DeviceMetrics.statusBarHeight(driver) + 12), r.getY() + r.getHeight() - 4);
        act.tapAtRealistic(r.getX() + r.getWidth() / 2, y);
        watch("after closing " + what, 2);
        List<WebElement> exit = driver.findElements(Locators.id("backPop_confirmExitBtn"));
        if (!exit.isEmpty()) act.tapElementRealistic(exit.get(0));
    }

    private void watch(String tag, int secs) {
        System.out.println("[RP] --- " + tag + " ---");
        Set<String> seen = new LinkedHashSet<>();
        long end = System.currentTimeMillis() + secs * 1000L;
        while (System.currentTimeMillis() < end) {
            for (WebElement n : driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().descriptionMatches(\".+\")"))) {
                try {
                    String d = n.getAttribute("content-desc");
                    if (d.contains("notification") || d.matches("[0-9]{1,2}:[0-9]{2}.*")) continue;
                    if (seen.add(d)) System.out.println("[RP]    \"" + d.replace("\n", " / ") + "\"");
                } catch (Exception stale) {
                    System.out.println("[RP]    <stale node>");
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
