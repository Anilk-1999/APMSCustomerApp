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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Diagnostic — how does the "Is National Holiday" toggle report its state?
 *
 * The app keeps checked="false" / checkable="false" on the switch whether it is on or off, so
 * the automation cannot read the state that way. This prints every attribute before and after a
 * tap, plus the toggle's neighbours, to find what actually changes.
 *
 *   mvn test -Dtest=ProbeNationalToggle -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeNationalToggle {

    private static final By ADD_BTN  = Locators.id("holiday_addBtn");
    private static final By TOGGLE   = Locators.id("addHoliday_nationalSwitch");
    private static final String[] ATTRS = {
            "class", "content-desc", "checked", "checkable", "clickable", "enabled",
            "selected", "focused", "bounds", "text", "displayed"
    };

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
            nav.clickOnFeature("Holidays");

            tap(driver, ADD_BTN, "Add");
            Map<String, String> before = snapshot(driver);
            System.out.println("[Toggle] --- BEFORE tap ---");
            before.forEach((k, v) -> System.out.println("[Toggle]    " + k + " = " + v));
            System.out.println("[Toggle] neighbours before:");
            printNeighbours(driver);

            tap(driver, TOGGLE, "national toggle");

            Map<String, String> after = snapshot(driver);
            System.out.println("[Toggle] --- AFTER tap ---");
            after.forEach((k, v) -> System.out.println("[Toggle]    " + k + " = " + v));
            System.out.println("[Toggle] --- WHAT CHANGED ---");
            boolean any = false;
            for (String k : before.keySet()) {
                if (!java.util.Objects.equals(before.get(k), after.get(k))) {
                    System.out.println("[Toggle]    " + k + ": " + before.get(k) + "  ->  " + after.get(k));
                    any = true;
                }
            }
            if (!any) System.out.println("[Toggle]    nothing on the switch node changed");
            System.out.println("[Toggle] neighbours after:");
            printNeighbours(driver);
        } finally {
            base.quitDriver();
        }
    }

    private Map<String, String> snapshot(AndroidDriver driver) {
        Map<String, String> values = new LinkedHashMap<>();
        List<WebElement> found = driver.findElements(TOGGLE);
        if (found.isEmpty()) {
            values.put("toggle", "NOT FOUND");
            return values;
        }
        WebElement toggle = found.get(0);
        for (String a : ATTRS) {
            try {
                values.put(a, toggle.getAttribute(a));
            } catch (Exception e) {
                values.put(a, "<error>");
            }
        }
        return values;
    }

    /** Anything drawn next to the switch — a Flutter switch often shows state on a sibling. */
    private void printNeighbours(AndroidDriver driver) {
        for (WebElement e : driver.findElements(AppiumBy.xpath(
                "//android.view.View[@resource-id='addHoliday_nationalSwitch']/*"
                + " | //android.view.View[@resource-id='addHoliday_nationalSwitch']/../*"))) {
            try {
                System.out.println("[Toggle]      class=" + e.getAttribute("className")
                        + " id=" + e.getAttribute("resource-id")
                        + " desc=" + e.getAttribute("contentDescription")
                        + " checked=" + e.getAttribute("checked")
                        + " bounds=" + e.getAttribute("bounds"));
            } catch (Exception ignored) { /* stale */ }
        }
    }

    private void tap(AndroidDriver driver, By locator, String what) {
        List<WebElement> found = driver.findElements(locator);
        if (found.isEmpty()) { System.out.println("[Toggle] NOT FOUND: " + what); return; }
        found.get(0).click();
        System.out.println("[Toggle] tapped " + what);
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
        System.out.println("[Toggle] login ok: " + login.isLoginSuccessful());
    }
}
