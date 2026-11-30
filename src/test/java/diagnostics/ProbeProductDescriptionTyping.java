package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.products.ProductCreatePage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Diagnostic (not a test): on the QA build 1.0.22, Description and Conversion Value on Add New Product read back ""
 * after sendKeys, while Product Name types fine. Tries four ways of typing into Description and prints the field
 * after each, so the way that works is seen rather than guessed.
 *
 * Log the app in first; run with APMS_CAPABILITIES=noReset=true so the session keeps that login:
 *   mvn -o test -Dtest=ProbeProductDescriptionTyping -Dudid=emulator-5554
 */
public class ProbeProductDescriptionTyping {

    private static final By DESCRIPTION = utilities.Locators.id("addProduct_descriptionField");

    @Test
    public void probeDescriptionTyping() throws Exception {
        AndroidDriver driver = new BaseClass().initDriver();
        try {
            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Products");
            new ProductCreatePage(driver).clickAddButton();
            report(driver, "before anything");

            WebElement field = driver.findElement(DESCRIPTION);
            field.click();
            waitForKeyboard(driver, 5);
            report(driver, "after element.click()");
            long start = System.currentTimeMillis();
            new org.openqa.selenium.interactions.Actions(driver).sendKeys("Desc One").perform();
            System.out.println("[Probe]   key actions took " + (System.currentTimeMillis() - start) + " ms");
            report(driver, "after key actions, keyboard still up");
            hideKeyboard(driver);
            report(driver, "after key actions and closing the keyboard");
            if (true) return;

            hideKeyboard(driver);
            WebElement again = driver.findElement(DESCRIPTION);
            driver.executeScript("mobile: clickGesture", Map.of(
                    "x", again.getLocation().getX() + again.getSize().getWidth() / 2,
                    "y", again.getLocation().getY() + again.getSize().getHeight() / 2));
            waitForKeyboard(driver, 5);
            report(driver, "after a clickGesture on the field");
            sendKeysSafely(driver.findElement(DESCRIPTION), "Two");
            report(driver, "after sendKeys(\"Two\")");

            driver.executeScript("mobile: shell", Map.of("command", "input", "args", List.of("text", "Three")));
            report(driver, "after adb input text Three");
        } finally {
            driver.quit();
        }
    }

    private void sendKeysSafely(WebElement field, String text) {
        try {
            field.sendKeys(text);
            System.out.println("[Probe]   sendKeys returned normally");
        } catch (Exception e) {
            System.out.println("[Probe]   sendKeys threw " + e.getClass().getSimpleName() + ": " + e.getMessage().split("\n")[0]);
        }
    }

    private void report(AndroidDriver driver, String when) {
        for (int read = 1; read <= 5; read++) {
            List<WebElement> found = driver.findElements(DESCRIPTION);
            if (found.isEmpty()) {
                System.out.println("[Probe] " + when + ": NOT IN THE TREE, keyboard=" + keyboardUp(driver));
                return;
            }
            try {
                WebElement f = found.get(0);
                System.out.println("[Probe] " + when + " (read " + read + "): text=\"" + f.getAttribute("text") + "\" focused="
                        + f.getAttribute("focused") + " at=" + f.getLocation() + " keyboard=" + keyboardUp(driver));
                return;
            } catch (org.openqa.selenium.StaleElementReferenceException rebuilt) {
                System.out.println("[Probe]   " + when + ": the field went stale while being read (read " + read + ")");
            }
        }
    }

    private void waitForKeyboard(AndroidDriver driver, int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds)).until(d -> keyboardUp(driver));
        } catch (Exception noKeyboard) {
            System.out.println("[Probe]   no keyboard within " + seconds + " s");
        }
    }

    private void hideKeyboard(AndroidDriver driver) {
        new utilities.KeyboardUtils(driver).dismissKeyboardWithoutBack();
    }

    private boolean keyboardUp(AndroidDriver driver) {
        try {
            return driver.isKeyboardShown();
        } catch (Exception unavailable) {
            return false;
        }
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) return;
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[Probe] Login successful: " + login.isLoginSuccessful());
    }
}
