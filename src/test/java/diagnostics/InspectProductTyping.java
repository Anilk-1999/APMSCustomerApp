package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.products.ProductCreatePage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Diagnostic (not a test) — answers one question: why does Conversion Value read back empty after
 * sendKeys, while Product Name on the same form types fine?
 *
 * It prints the field's own state at each step (focused, bounds, text) instead of inferring it, so
 * the difference between "never focused" and "focused but the keystrokes went elsewhere" is
 * visible rather than guessed at.
 *
 *   mvn -o test -Dtest=InspectProductTyping -Dudid=emulator-5554
 */
public class InspectProductTyping {

    private static final By NAME = utilities.Locators.id("addProduct_productNameField");
    private static final By CONVERSION = utilities.Locators.id("addProduct_conversionValueField");
    private static final Path OUT = Paths.get("target", "ids", "producttyping.xml");

    @Test
    public void probeConversionValueTyping() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Products");

            ProductCreatePage page = new ProductCreatePage(driver);
            page.clickAddButton();
            System.out.println("[Probe] Add popup open: " + page.isAddPopupDisplayed());

            report(driver, "before typing Name", CONVERSION);

            page.enterProductName("Probe_" + System.currentTimeMillis() % 100000);
            report(driver, "after typing Name", CONVERSION);

            new utilities.KeyboardUtils(driver).dismissKeyboardWithoutBack();
            report(driver, "after dismissing the keyboard", CONVERSION);

            // Scroll until the field is clear of where the keyboard will reopen, not merely until
            // it is in the tree: at y=1209 on a 1600px screen the keyboard covers it, so tapping
            // it opens the keyboard and hides the very field being tapped.
            int aboveKeyboard = (int) (driver.manage().window().getSize().getHeight() * 0.55);
            for (int i = 0; i < 5; i++) {
                java.util.List<WebElement> here = driver.findElements(CONVERSION);
                if (!here.isEmpty() && here.get(0).getLocation().getY() <= aboveKeyboard) {
                    break;
                }
                dragUp(driver);
                report(driver, "after scroll " + (i + 1), CONVERSION);
                dump(driver, "scroll" + (i + 1));
            }

            WebElement field = driver.findElement(CONVERSION);
            System.out.println("[Probe] tapping Conversion Value at " + field.getLocation());
            tapCentre(driver, field);
            report(driver, "after realistic tap", CONVERSION);

            driver.findElement(CONVERSION).sendKeys("1.00");
            report(driver, "after sendKeys(\"1.00\")", CONVERSION);

            Files.createDirectories(OUT.getParent());
            Files.writeString(OUT, driver.getPageSource());
            System.out.println("[Probe] Wrote " + OUT);
        } finally {
            base.quitDriver();
        }
    }

    /** Writes the screen so a step that lost the field can be looked at rather than guessed about. */
    private void dump(AndroidDriver driver, String step) {
        try {
            Path file = OUT.getParent().resolve("producttyping-" + step + ".xml");
            Files.createDirectories(file.getParent());
            Files.writeString(file, driver.getPageSource());
            System.out.println("[Probe] wrote " + file.getFileName());
        } catch (Exception unwritable) {
            System.out.println("[Probe] could not write the " + step + " dump: " + unwritable);
        }
    }

    /** Scrolls the form up by a drag — UiScrollable crashes the UiAutomator2 instrumentation. */
    private void dragUp(AndroidDriver driver) {
        org.openqa.selenium.Dimension screen = driver.manage().window().getSize();
        driver.executeScript("mobile: dragGesture", java.util.Map.of(
                "startX", screen.getWidth() / 2,
                "startY", (int) (screen.getHeight() * 0.60),
                "endX", screen.getWidth() / 2,
                "endY", (int) (screen.getHeight() * 0.30),
                "speed", 800));
    }

    /** A press-hold-release at the element's centre — what Flutter accepts where click() is dropped. */
    private void tapCentre(AndroidDriver driver, WebElement element) {
        org.openqa.selenium.Point at = element.getLocation();
        org.openqa.selenium.Dimension size = element.getSize();
        driver.executeScript("mobile: clickGesture", java.util.Map.of(
                "x", at.getX() + size.getWidth() / 2,
                "y", at.getY() + size.getHeight() / 2));
    }

    private void report(AndroidDriver driver, String when, By locator) {
        java.util.List<WebElement> found = driver.findElements(locator);
        if (found.isEmpty()) {
            System.out.println("[Probe] " + when + ": NOT IN THE TREE");
            return;
        }
        WebElement field = found.get(0);
        System.out.println("[Probe] " + when
                + ": text=\"" + field.getAttribute("text") + "\""
                + " focused=" + field.getAttribute("focused")
                + " enabled=" + field.getAttribute("enabled")
                + " displayed=" + field.getAttribute("displayed")
                + " at=" + field.getLocation() + " size=" + field.getSize()
                + " keyboard=" + keyboardUp(driver));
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
        if (!login.isLoginScreenVisible()) {
            System.out.println("[Probe] Login screen not visible — assuming already logged in.");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[Probe] Login successful: " + login.isLoginSuccessful());
    }
}
