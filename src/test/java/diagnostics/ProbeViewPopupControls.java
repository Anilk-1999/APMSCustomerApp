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

import java.util.List;

/**
 * Diagnostic — does the read-only "View Activity Group" popup really render a Submit control?
 *
 * The suite asserts it does not, and the assertion keeps failing. Either the app ships a Submit
 * on a read-only popup (an app defect worth reporting) or the node is only present in the tree
 * without being drawn (a test problem). This prints the node's geometry and every clickable
 * control in the popup, so the answer is evidence rather than argument.
 *
 *   mvn test -Dtest=ProbeViewPopupControls -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeViewPopupControls {

    private static final By ROW_ANY    = Locators.idStartingWith("actGrp_row");
    private static final By VIEW_POPUP = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"View Activity Group\")");
    private static final By SUBMIT_BTN = Locators.id("addForms_submitBtn");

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

            List<WebElement> rows = driver.findElements(ROW_ANY);
            System.out.println("[Probe] rows on list: " + rows.size());
            if (rows.isEmpty()) return;
            rows.get(0).click();
            System.out.println("[Probe] View popup open: " + !driver.findElements(VIEW_POPUP).isEmpty());

            for (WebElement submit : driver.findElements(SUBMIT_BTN)) {
                System.out.println("[Probe] addForms_submitBtn"
                        + " displayed=" + submit.isDisplayed()
                        + " enabled=" + submit.isEnabled()
                        + " bounds=" + submit.getAttribute("bounds")
                        + " desc=" + submit.getAttribute("contentDescription")
                        + " size=" + submit.getSize());
            }
            if (driver.findElements(SUBMIT_BTN).isEmpty()) {
                System.out.println("[Probe] addForms_submitBtn is NOT in the tree");
            }

            System.out.println("[Probe] --- clickable controls in the popup ---");
            for (WebElement e : driver.findElements(AppiumBy.xpath("//*[@clickable='true']"))) {
                try {
                    String id = e.getAttribute("resource-id");
                    if (id != null && id.startsWith("com.android")) continue;
                    System.out.println("[Probe]    class=" + e.getAttribute("className")
                            + " id=" + id
                            + " desc=" + e.getAttribute("contentDescription")
                            + " bounds=" + e.getAttribute("bounds"));
                } catch (Exception ignored) { /* stale */ }
            }
        } finally {
            base.quitDriver();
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
