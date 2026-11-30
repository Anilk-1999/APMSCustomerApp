package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import pageObject.configurations.users.UserCreatePage;
import pageObject.configurations.login.LoginPage;
import testBase.BaseClass;
import utilities.Locators;

import java.time.Duration;
import java.util.List;

/**
 * Diagnostic — why does Submit do nothing once the Activity Checklist is long (Select All)?
 *
 * Two taps (instant, then held) both left the popup open for a full minute. This prints where the
 * Submit control actually is, whether it is inside the visible viewport, and which gesture — if
 * any — closes the popup.
 *
 *   mvn test -Dtest=ProbeSubmitWithLongChecklist -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeSubmitWithLongChecklist {

    private static final By ADD_POPUP    = AppiumBy.xpath(
            "//android.view.View[@content-desc='Add Activity Group']");
    private static final By SUBMIT_BTN   = Locators.id("addForms_submitBtn");
    private static final By SUBMIT_LABEL = AppiumBy.accessibilityId("Submit");
    private static final By REMOVE_ANY   = Locators.idStartingWith("addForms_removeActivityBtn");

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
            nav.clickOnFeature("Activity Groups");

            pageObject.configurations.activitygroups.ActivityGroupCreatePage page =
                    new pageObject.configurations.activitygroups.ActivityGroupCreatePage(driver);
            page.clickAddButton();
            page.enterFormName("ProbeAll_" + (System.currentTimeMillis() % 10000));
            page.clickChecklistAddButton();
            page.clickSelectAllInBottomSheet();
            page.clickBottomSheetSubmit();
            System.out.println("[Probe] checklist rows: " + driver.findElements(REMOVE_ANY).size());

            int height = driver.manage().window().getSize().getHeight();
            report(driver, height, "before any tap");

            tapAndReport(driver, height, "instant tap at centre", el ->
                    driver.executeScript("mobile: clickGesture", java.util.Map.of(
                            "elementId", ((org.openqa.selenium.remote.RemoteWebElement) el).getId())));

            tapAndReport(driver, height, "element.click()", WebElement::click);

            tapAndReport(driver, height, "after scrolling the form down", el -> {
                driver.executeScript("mobile: swipeGesture", java.util.Map.of(
                        "left", 100, "top", 400, "width", 500, "height", 800,
                        "direction", "up", "percent", 0.8));
                WebElement fresh = first(driver, SUBMIT_BTN);
                if (fresh != null) fresh.click();
            });

            System.out.println("[Probe] popup still open at the end: "
                    + !driver.findElements(ADD_POPUP).isEmpty());

            System.out.println("[Probe] --- clickable controls while the alert is up ---");
            for (WebElement e : driver.findElements(AppiumBy.xpath("//*[@clickable='true']"))) {
                try {
                    String id = e.getAttribute("resource-id");
                    if (id != null && id.startsWith("com.android")) continue;
                    System.out.println("[Probe]    class=" + e.getAttribute("className")
                            + " id=" + id + " desc=" + e.getAttribute("contentDescription")
                            + " bounds=" + e.getAttribute("bounds"));
                } catch (Exception ignored) { /* stale */ }
            }

            // If the app is REFUSING the submit, it should be saying so somewhere on screen.
            System.out.println("[Probe] --- every text / content-desc on screen ---");
            for (WebElement e : driver.findElements(AppiumBy.xpath(
                    "//*[string-length(@content-desc)>0 or string-length(@text)>0]"))) {
                try {
                    String desc = e.getAttribute("contentDescription");
                    String text = e.getText();
                    String shown = (desc != null && !desc.isBlank()) ? desc : text;
                    if (shown != null && !shown.isBlank() && !shown.startsWith("com.android")) {
                        System.out.println("[Probe]    " + shown.replaceAll("\s+", " ").trim());
                    }
                } catch (Exception ignored) { /* stale */ }
            }
        } finally {
            base.quitDriver();
        }
    }

    private interface TapAction { void run(WebElement element); }

    private void tapAndReport(AndroidDriver driver, int height, String how, TapAction action) {
        WebElement submit = first(driver, SUBMIT_BTN);
        if (submit == null) { System.out.println("[Probe] " + how + ": submit not in tree"); return; }
        if (driver.findElements(ADD_POPUP).isEmpty()) {
            System.out.println("[Probe] " + how + ": skipped, popup already closed");
            return;
        }
        try { action.run(submit); } catch (Exception e) {
            System.out.println("[Probe] " + how + " threw: " + e.getMessage());
            return;
        }
        boolean closed = waitGone(driver, ADD_POPUP, 6);
        System.out.println("[Probe] " + how + " -> popup " + (closed ? "CLOSED" : "still open"));
    }

    private void report(AndroidDriver driver, int height, String when) {
        WebElement byId    = first(driver, SUBMIT_BTN);
        WebElement byLabel = first(driver, SUBMIT_LABEL);
        System.out.println("[Probe] " + when + " — screen height=" + height);
        print(byId, "addForms_submitBtn");
        print(byLabel, "accessibilityId Submit");
    }

    private void print(WebElement e, String what) {
        if (e == null) { System.out.println("[Probe]    " + what + ": absent"); return; }
        try {
            System.out.println("[Probe]    " + what + ": bounds=" + e.getAttribute("bounds")
                    + " displayed=" + e.isDisplayed() + " enabled=" + e.isEnabled()
                    + " desc=" + e.getAttribute("contentDescription"));
        } catch (Exception stale) {
            System.out.println("[Probe]    " + what + ": stale");
        }
    }

    private WebElement first(AndroidDriver driver, By locator) {
        List<WebElement> found = driver.findElements(locator);
        return found.isEmpty() ? null : found.get(0);
    }

    private boolean waitGone(AndroidDriver driver, By locator, int secs) {
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(secs))
                    .pollingEvery(Duration.ofMillis(300))
                    .until(d -> d.findElements(locator).isEmpty() ? Boolean.TRUE : null);
            return true;
        } catch (Exception stillThere) {
            return false;
        }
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
