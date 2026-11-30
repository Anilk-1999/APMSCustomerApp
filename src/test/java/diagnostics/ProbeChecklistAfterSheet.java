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
 * Diagnostic — why does the Activity Checklist read as EMPTY right after the bottom sheet closes,
 * when the very next step finds its rows?
 *
 * Suspicion: UiAutomator2 keeps answering from the snapshot it captured while the sheet was still
 * covering the popup. This reads the checklist repeatedly WITHOUT a refresh, then again WITH a
 * getPageSource() between reads, and prints both — so the fix is chosen on evidence.
 *
 *   mvn test -Dtest=ProbeChecklistAfterSheet -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeChecklistAfterSheet {

    private static final By ADD_BTN      = Locators.id("activityGroup_addBtn");
    private static final By NAME_FIELD   = Locators.id("addForms_nameField");
    private static final By ADD_ACTIVITY = Locators.id("addForms_addActivityBtn");
    private static final By SHEET        = AppiumBy.xpath(
            "//android.view.View[@content-desc='Select Activities']");
    private static final By SHEET_TILES  = Locators.idStartingWith("actGrpBottomList_activityTile");
    private static final By SHEET_SUBMIT = Locators.id("actGrpBottomList_submitBtn");
    private static final By REMOVE_ANY   = Locators.idStartingWith("addForms_removeActivityBtn");
    private static final By ADD_POPUP    = AppiumBy.xpath(
            "//android.view.View[@content-desc='Add Activity Group']");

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

            // Drive it through the PAGE OBJECT, exactly as the failing scenario does — including
            // the Form Description, which the first version of this probe skipped.
            pageObject.configurations.activitygroups.ActivityGroupCreatePage page =
                    new pageObject.configurations.activitygroups.ActivityGroupCreatePage(driver);
            page.clickAddButton();
            System.out.println("[Probe] after Add          — popup=" + popup(driver));
            page.enterFormName("ProbeGroup_" + (System.currentTimeMillis() % 10000));
            System.out.println("[Probe] after Form Name    — popup=" + popup(driver));
            page.enterFormDescription("Probe description");
            System.out.println("[Probe] after Description  — popup=" + popup(driver)
                    + ", keyboard=" + driver.isKeyboardShown());
            page.hideKeyboard();
            System.out.println("[Probe] after blur         — popup=" + popup(driver)
                    + ", keyboard=" + driver.isKeyboardShown());
            page.clickChecklistAddButton();
            System.out.println("[Probe] sheet open: " + !driver.findElements(SHEET).isEmpty()
                    + ", popup open: " + !driver.findElements(ADD_POPUP).isEmpty());

            List<String> ids = page.getSheetActivityIds();
            System.out.println("[Probe] sheet ids: " + ids);
            for (int i = 0; i < Math.min(2, ids.size()); i++) {
                page.selectSheetActivity(ids.get(i));
                System.out.println("[Probe] after tapping tile " + ids.get(i)
                        + " — sheet=" + !driver.findElements(SHEET).isEmpty()
                        + ", rows=" + driver.findElements(REMOVE_ANY).size());
            }
            List<String> picked = ids.subList(0, Math.min(2, ids.size()));
            System.out.println("[Probe] picked: " + picked
                    + " | sheet=" + !driver.findElements(SHEET).isEmpty()
                    + ", popup=" + popup(driver));
            page.clickBottomSheetSubmit();     // back to the page object, now marker-based
            System.out.println("[Probe] after sheet submit — checklist ids: "
                    + page.getChecklistActivityIds());

            System.out.println("[Probe] --- reads WITHOUT a refresh ---");
            for (int i = 1; i <= 6; i++) {
                System.out.println("[Probe]   read " + i
                        + ": rows=" + driver.findElements(REMOVE_ANY).size()
                        + ", sheet=" + !driver.findElements(SHEET).isEmpty()
                        + ", popup=" + !driver.findElements(ADD_POPUP).isEmpty());
            }

            System.out.println("[Probe] --- reads WITH getPageSource() between them ---");
            for (int i = 1; i <= 6; i++) {
                driver.getPageSource();
                System.out.println("[Probe]   read " + i
                        + ": rows=" + driver.findElements(REMOVE_ANY).size()
                        + ", sheet=" + !driver.findElements(SHEET).isEmpty()
                        + ", popup=" + !driver.findElements(ADD_POPUP).isEmpty());
            }
        } finally {
            base.quitDriver();
        }
    }

    private boolean popup(AndroidDriver driver) {
        return !driver.findElements(ADD_POPUP).isEmpty();
    }

    private void tap(AndroidDriver driver, By locator, String what) {
        List<WebElement> found = driver.findElements(locator);
        if (found.isEmpty()) { System.out.println("[Probe] NOT FOUND: " + what); return; }
        found.get(0).click();
        System.out.println("[Probe] tapped " + what);
    }

    private void type(AndroidDriver driver, By locator, String text) {
        List<WebElement> found = driver.findElements(locator);
        if (found.isEmpty()) { System.out.println("[Probe] NOT FOUND: field"); return; }
        found.get(0).click();
        found.get(0).sendKeys(text);
        System.out.println("[Probe] typed " + text);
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
