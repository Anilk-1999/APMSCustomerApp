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
import utilities.ActionHelper;
import utilities.ElementUtils;
import utilities.KeyboardUtils;
import utilities.Locators;

import java.util.Map;

/**
 * Diagnostic — which way of closing the keyboard after typing on the BDM Request Form is fast AND drops the field's
 * focus. Create run 3: KeyboardUtils' tap on plain text left the keyboard up 3 times in 4 (the 2 s wait timed out and
 * the 5.3 s hideKeyboard ran), and Cause kept its focus, so the keyboard rose again each time a sheet closed.
 *
 * Nothing is saved: Cause is typed on a new form, and the form is left with "Yes, Exit".
 *
 *   mvn test -Dtest=ProbeBdmKeyboardClose -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeBdmKeyboardClose {

    private static final By CAUSE = Locators.id("newRequestForm_scheduleCauseField");
    private static final By FOCUSED = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.EditText\").focused(true)");

    private AndroidDriver driver;
    private ElementUtils wait;
    private KeyboardUtils keyboard;
    private ActionHelper action;

    @Test
    public void probe() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        try {
            wait = new ElementUtils(driver);
            keyboard = new KeyboardUtils(driver);
            action = new ActionHelper(driver);
            new utilities.AuthGate(driver).clearIfShowing(60);
            login();
            BdmCreatePage page = new BdmCreatePage(driver);
            new pageObject.configurations.users.UserCreatePage(driver).clickOnProfileIcon();
            page.clickInsightsTile("Maintenance");
            if (!page.isTrackerDisplayed()) throw new IllegalStateException("tracker did not show");
            page.clickTrackerAdd();
            page.chooseRequestForm("Breakdown (BDM)");
            if (!page.isBdmFormDisplayed()) throw new IllegalStateException("BDM form did not open");
            page.fieldText("Cause *");   // gutter reveal: Cause on screen without a mid-screen drag

            attempt("tap the form title", () -> tapCentre(Locators.description("BDM Request Form")));
            attempt("tap the gutter beside Cause", () -> {
                Rectangle r = driver.findElement(CAUSE).getRect();
                action.tapAtRealistic(6, r.getY() + r.getHeight() / 2);
            });
            attempt("performEditorAction done", () -> driver.executeScript("mobile: performEditorAction", Map.of("action", "done")));
            attempt("pressKey ESCAPE (111)", () -> driver.executeScript("mobile: pressKey", Map.of("keycode", 111)));
            attempt("KeyboardUtils.dismissKeyboardWithoutBack", keyboard::dismissKeyboardWithoutBack);

            // Does a sheet that closes over a still-focused Cause raise the keyboard again? (create run 3's 28 s steps)
            attempt("tap the gutter beside Cause (before a sheet)", () -> {
                Rectangle r = driver.findElement(CAUSE).getRect();
                action.tapAtRealistic(6, r.getY() + r.getHeight() / 2);
            });
            long t0 = System.currentTimeMillis();
            page.openMembersSheet();
            long opened = System.currentTimeMillis() - t0;
            page.tickInSheet("Anil Kumar M");
            long ticked = System.currentTimeMillis() - t0;
            action.tapElementRealistic(wait.waitForFirst(Locators.id("addFormsNActivities_submitBtn"), 5));
            wait.waitUntilTrue("sheet closed", 8, () -> !wait.isPresent(Locators.id("addFormsNActivities_submitBtn")));
            long closed = System.currentTimeMillis() - t0;
            boolean rose = wait.waitUntilTrue("KEYBOARD up", 3, keyboard::isKeyboardVisible);
            System.out.printf("[KB] members sheet: opened %d ms, ticked %d ms, closed %d ms | keyboard rose again after close: %s | field focused: %s%n",
                    opened, ticked, closed, rose, !driver.findElements(FOCUSED).isEmpty());
            if (rose) keyboard.dismissKeyboardWithoutBack();

            long t1 = System.currentTimeMillis();
            String reporting = page.fieldText("Reporting Date&Time *");
            System.out.printf("[KB] fieldText(Reporting) from the members section: %d ms ('%s')%n", System.currentTimeMillis() - t1, reporting);
            long t2 = System.currentTimeMillis();
            page.fieldText("Cause *");
            System.out.printf("[KB] fieldText(Cause) back down: %d ms%n", System.currentTimeMillis() - t2);

            page.clickFormBack();
            if (page.isConfirmationDisplayed()) tapCentre(Locators.id("backPop_confirmExitBtn"));
            System.out.println("[KB] left the form without saving: tracker " + page.isTrackerDisplayed());
        } finally {
            base.quitDriver();
        }
    }

    private void attempt(String how, Runnable close) {
        WebElement cause = wait.waitForFirst(CAUSE, 5);
        action.tapElementRealistic(cause);
        boolean up = wait.waitUntilTrue("KEYBOARD up", 4, keyboard::isKeyboardVisible);
        new org.openqa.selenium.interactions.Actions(driver).sendKeys("probe ").perform();
        long start = System.currentTimeMillis();
        try { close.run(); } catch (Exception e) { System.out.println("[KB] " + how + " threw " + e.getClass().getSimpleName()); }
        long called = System.currentTimeMillis() - start;
        boolean gone = wait.waitUntilTrue("KEYBOARD gone", 3, () -> !keyboard.isKeyboardVisible());
        long took = System.currentTimeMillis() - start;
        boolean focused = !driver.findElements(FOCUSED).isEmpty();
        boolean formStillOpen = wait.isPresent(Locators.description("BDM Request Form"));
        System.out.printf("[KB] %-40s keyboard up first %-5s | call %5d ms | gone %-5s after %5d ms | field still focused %-5s | form open %s%n",
                how, up, called, gone, took, focused, formStillOpen);
        if (!formStillOpen) throw new IllegalStateException(how + " left the BDM form");
        if (!gone) keyboard.dismissKeyboardWithoutBack();
    }

    private void tapCentre(By by) {
        WebElement e = wait.waitForFirst(by, 5);
        if (e == null) throw new IllegalStateException("not on screen: " + by);
        action.tapElementRealistic(e);
    }

    private void login() {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton(); login.clickOnNextButton(); login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) return;
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[KB] login ok: " + login.isLoginSuccessful());
    }
}
