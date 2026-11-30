package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.scraps.ScrapCreatePage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;

import java.util.List;

/**
 * Dismissing the Confirmation Alert leaves the ADD form open but takes the EDIT form down with
 * it. Either the app behaves differently on the two forms, or the tap this suite computes lands
 * on the Edit popup's close X instead of the alert's.
 *
 * This prints, for both forms, the alert's bounds, the close X bounds, the computed tap point,
 * and whether that point falls inside the close X — then taps and reports what survived.
 *
 *   mvn -o test -Dtest=ProbeScrapAlertDismiss -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeScrapAlertDismiss {

    private AndroidDriver driver;
    private ActionHelper act;
    private ScrapCreatePage page;

    @Test
    public void whereDoesTheDismissTapLand() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        act = new ActionHelper(driver);
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login();

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Scraps");
            page = new ScrapCreatePage(driver);

            onTheAddForm();
            onTheEditForm();
        } finally {
            base.quitDriver();
        }
    }

    private void onTheAddForm() {
        say("================ ADD FORM ================");
        try {
            page.clickAdd();
            page.enterName("AlertProbe_" + (System.nanoTime() % 10000));
            page.clickClose();
            measureAndTap("Add New Scrap Item");
        } catch (RuntimeException e) {
            say("!! " + e.getClass().getSimpleName() + " " + firstLine(e));
        }
        recover();
    }

    private void onTheEditForm() {
        say("================ EDIT FORM ================");
        try {
            WebElement row = driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiSelector().resourceIdMatches(\"scrapCard_item_.*\")"));
            new utilities.SwipeHelper(driver).swipeRightToLeft(row);
            if (driver.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().resourceId(\"scrapCard_editBtn_null\")")).isEmpty()) {
                new utilities.SwipeHelper(driver).swipeRightToLeft(row);
            }
            page.clickRowEdit();
            page.enterDescription("changed " + System.nanoTime());
            page.clickClose();
            measureAndTap("Edit Scrap Item");
        } catch (RuntimeException e) {
            say("!! " + e.getClass().getSimpleName() + " " + firstLine(e));
        }
        recover();
    }

    private void measureAndTap(String formTitle) {
        WebElement alert = first("new UiSelector().descriptionContains(\"Confirmation Alert\")");
        if (alert == null) {
            say("no Confirmation Alert appeared at all; screen: " + shortDescs());
            return;
        }
        Rectangle a = alert.getRect();
        say("alert bounds      x " + a.getX() + ".." + (a.getX() + a.getWidth())
                + "  y " + a.getY() + ".." + (a.getY() + a.getHeight()));

        int tapX = a.getX() + a.getWidth() - a.getHeight() / 2;
        int tapY = a.getY() + a.getHeight() / 2;
        say("computed tap      " + tapX + "," + tapY);

        for (WebElement x : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceId(\"popupTitle_close\")"))) {
            Rectangle c = x.getRect();
            boolean hit = tapX >= c.getX() && tapX <= c.getX() + c.getWidth()
                       && tapY >= c.getY() && tapY <= c.getY() + c.getHeight();
            say("popupTitle_close  x " + c.getX() + ".." + (c.getX() + c.getWidth())
                    + "  y " + c.getY() + ".." + (c.getY() + c.getHeight())
                    + (hit ? "   <-- THE COMPUTED TAP LANDS ON THIS" : ""));
        }
        say("close X nodes on screen: " + driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceId(\"popupTitle_close\")")).size());

        act.tapAtRealistic(tapX, tapY);
        say("after the tap -> alert gone: " + (first("new UiSelector().descriptionContains(\"Confirmation Alert\")") == null)
                + ", \"" + formTitle + "\" still open: " + driver.getPageSource().contains(formTitle));
        say("screen now: " + shortDescs());
    }

    private void recover() {
        for (int i = 0; i < 4; i++) {
            if (driver.getPageSource().contains("All Scraps In The Unit")
                    && first("new UiSelector().descriptionContains(\"Confirmation Alert\")") == null
                    && !driver.getPageSource().contains("Scrap Item")) {
                return;
            }
            WebElement yes = first("new UiSelector().description(\"Yes, Exit\")");
            if (yes != null) { act.tapElementRealistic(yes); continue; }
            WebElement close = first("new UiSelector().resourceId(\"popupTitle_close\")");
            if (close != null) { act.tapElementRealistic(close); continue; }
            return;
        }
    }

    private WebElement first(String selector) {
        List<WebElement> found = driver.findElements(AppiumBy.androidUIAutomator(selector));
        return found.isEmpty() ? null : found.get(0);
    }

    private String shortDescs() {
        StringBuilder out = new StringBuilder();
        for (String node : driver.getPageSource().split("<")) {
            int a = node.indexOf("content-desc=\"");
            if (a < 0) continue;
            int b = node.indexOf("\"", a + 14);
            if (b < 0) continue;
            String desc = node.substring(a + 14, b);
            if (desc.isEmpty() || desc.length() > 60) continue;
            if (desc.startsWith("Appium") || desc.startsWith("Android System")) continue;
            out.append(" | ").append(desc.replace("\n", " ~ "));
        }
        return out.toString();
    }

    private String firstLine(Throwable e) {
        String m = e.getMessage();
        return m == null ? "" : m.split("\n")[0];
    }

    private void say(String line) { System.out.println("[Alert] " + line); }

    private void login() {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) {
            say("already logged in");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        say("login: " + login.isLoginSuccessful());
    }
}
