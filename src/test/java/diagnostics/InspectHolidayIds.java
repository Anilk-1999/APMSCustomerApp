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

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;

/**
 * Captures the real resource-ids of the Holidays module: list, Add popup, date picker,
 * View popup and Edit popup.
 *
 *   mvn test -Dtest=InspectHolidayIds -Dudid=emulator-5554 -DdevicePin=1234
 */
public class InspectHolidayIds {

    private static final Path OUT = Paths.get("target", "ids");

    private static final By BOTTOM_BAR_ADD = Locators.BOTTOM_BAR_ADD;
    /** Holidays uses popupTitle_close, NOT the app-wide popupTitleMain_close. */
    private static final By POPUP_CLOSE    = Locators.id("popupTitle_close");
    private static final By EDIT_ACTION    = AppiumBy.accessibilityId("Edit");
    /** The date field's id sits on a View; the tap has to go to the Button inside it. */
    private static final By DATE_FIELD     = Locators.id("addHoliday_dateField");
    private static final By ROW_FIRST      = Locators.id("holidayWidget_item_0");

    @Test
    public void dumpHolidayScreens() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.createDirectories(OUT);
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Holidays");
            System.out.println("[Holiday] on Holidays list");
            dump(driver, "holiday-01-list");
            report(driver, "list screen");
            listRows(driver);

            click(driver, BOTTOM_BAR_ADD, "bottom-bar Add");
            dump(driver, "holiday-02-add-popup");
            report(driver, "Add popup");
            listFields(driver, "Add popup");

            click(driver, DATE_FIELD, "Holiday Date field");
            dump(driver, "holiday-03-date-picker");
            report(driver, "date picker");
            listClickables(driver, "date picker");

            base.quitDriver();
            driver = base.initDriver();     // clean slate for the read-only screens
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);
            nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Holidays");

            List<WebElement> rows = driver.findElements(ROW_FIRST);
            System.out.println("[Holiday] first row present: " + !rows.isEmpty());
            if (!rows.isEmpty()) {
                rows.get(0).click();
                dump(driver, "holiday-04-view-popup");
                report(driver, "View popup");
                listClickables(driver, "View popup");
                click(driver, POPUP_CLOSE, "close View popup");
            }

            rows = waitForRows(driver);
            System.out.println("[Holiday] rows back after closing View: " + rows.size());
            if (!rows.isEmpty()) {
                swipeLeft(driver, rows.get(0));
                click(driver, EDIT_ACTION, "Edit");
                dump(driver, "holiday-05-edit-popup");
                report(driver, "Edit popup");
                listFields(driver, "Edit popup");
            }
        } finally {
            base.quitDriver();
        }
    }

    /** The list re-renders after a popup closes, so give the rows a moment to come back. */
    private List<WebElement> waitForRows(AndroidDriver driver) {
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(15))
                    .pollingEvery(Duration.ofMillis(400))
                    .until(d -> d.findElements(ROW_FIRST).isEmpty() ? null : Boolean.TRUE);
        } catch (Exception stillEmpty) { /* reported by the caller */ }
        return driver.findElements(ROW_FIRST);
    }

    private void listRows(AndroidDriver driver) {
        System.out.println("[Holiday] --- list rows ---");
        for (WebElement e : driver.findElements(AppiumBy.xpath("//*[string-length(@resource-id)>0]"))) {
            try {
                String id = e.getAttribute("resource-id");
                if (id != null && !id.startsWith("android") && !id.startsWith("com.android")) {
                    System.out.println("[Holiday]    " + id + "  desc=" + e.getAttribute("contentDescription"));
                }
            } catch (Exception ignored) { /* stale */ }
        }
    }

    private void listFields(AndroidDriver driver, String tag) {
        System.out.println("[Holiday] --- input fields on " + tag + " ---");
        for (WebElement e : driver.findElements(By.className("android.widget.EditText"))) {
            try {
                System.out.println("[Holiday]    EditText id=" + e.getAttribute("resource-id")
                        + " hint=" + e.getAttribute("hint")
                        + " text=" + e.getText()
                        + " bounds=" + e.getAttribute("bounds"));
            } catch (Exception ignored) { /* stale */ }
        }
    }

    private void listClickables(AndroidDriver driver, String tag) {
        System.out.println("[Holiday] --- clickable controls on " + tag + " ---");
        for (WebElement e : driver.findElements(AppiumBy.xpath("//*[@clickable='true']"))) {
            try {
                String id = e.getAttribute("resource-id");
                if (id != null && id.startsWith("com.android")) continue;
                System.out.println("[Holiday]    class=" + e.getAttribute("className")
                        + " id=" + id
                        + " desc=" + e.getAttribute("contentDescription")
                        + " bounds=" + e.getAttribute("bounds"));
            } catch (Exception ignored) { /* stale */ }
        }
    }

    private WebElement firstEditTextAfter(AndroidDriver driver, int index) {
        List<WebElement> fields = driver.findElements(By.className("android.widget.EditText"));
        return fields.size() > index ? fields.get(index) : null;
    }

    private void swipeLeft(AndroidDriver driver, WebElement row) {
        try {
            driver.executeScript("mobile: swipeGesture", java.util.Map.of(
                    "elementId", ((org.openqa.selenium.remote.RemoteWebElement) row).getId(),
                    "direction", "left", "percent", 0.75));
            System.out.println("[Holiday] swiped the first row");
        } catch (Exception e) {
            System.out.println("[Holiday] swipe failed: " + e.getMessage());
        }
    }

    private void report(AndroidDriver driver, String tag) {
        System.out.println("[Holiday] --- ids on " + tag + " ---");
        for (WebElement e : driver.findElements(AppiumBy.xpath("//*[string-length(@resource-id)>0]"))) {
            try {
                String id = e.getAttribute("resource-id");
                if (id != null && !id.startsWith("android") && !id.startsWith("com.android")) {
                    System.out.println("[Holiday]    " + id + "   class=" + e.getAttribute("className"));
                }
            } catch (Exception ignored) { /* stale */ }
        }
    }

    private void dump(AndroidDriver driver, String tag) throws Exception {
        Path f = OUT.resolve(tag + ".xml");
        Files.writeString(f, driver.getPageSource());
        System.out.println("[Holiday] wrote " + f);
    }

    private void click(AndroidDriver driver, By locator, String what) {
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(15))
                    .pollingEvery(Duration.ofMillis(400))
                    .until(d -> d.findElements(locator).isEmpty() ? null : d.findElements(locator).get(0))
                    .click();
            System.out.println("[Holiday] clicked " + what);
        } catch (Exception e) {
            System.out.println("[Holiday] could not click " + what + ": " + e.getMessage());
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
        System.out.println("[Holiday] login ok: " + login.isLoginSuccessful());
    }
}
