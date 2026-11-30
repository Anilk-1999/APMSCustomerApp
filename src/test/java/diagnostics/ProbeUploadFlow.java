package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.products.ProductCreatePage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Diagnostic (not a test) — walks the two upload flows all the way through, so the scenarios can
 * describe a real upload rather than stopping at the handover.
 *
 * Needs a file on the device first:
 *   adb push apms-test.pdf /sdcard/Download/
 *   adb push apms-test.png /sdcard/Pictures/
 *
 *   mvn -o test -Dtest=ProbeUploadFlow -Dudid=emulator-5554
 */
public class ProbeUploadFlow {

    private static final Path OUT_DIR = Paths.get("target", "ids");

    @Test
    public void probePdfUpload() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.createDirectories(OUT_DIR);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Products");

            ProductCreatePage page = new ProductCreatePage(driver);
            page.clickAddButton();
            page.clickUploadPDF();
            System.out.println("[Probe] file picker up: " + page.isSystemFilePickerDisplayed());
            capture(driver, "pdf-01-picker");
            listClickables(driver, "picker");

            // No navigation: the picker opens on Recent, which already lists the file. Walking
            // the roots drawer to Downloads moved AWAY from it.
            capture(driver, "pdf-02-downloads");

            // The whole tile is item_root. Its preview icon sits TOP-RIGHT and only previews, and
            // the title sits at the very bottom edge — so the tap goes to the tile's middle.
            // Folders are listed first and the files come after them, so the file is usually
            // below the fold — scroll until its tile is on screen.
            WebElement tile = null;
            for (int scroll = 0; scroll < 8 && tile == null; scroll++) {
                for (WebElement candidate : driver.findElements(AppiumBy.androidUIAutomator(
                        "new UiSelector().resourceId(\"com.google.android.documentsui:id/item_root\")"))) {
                    try {
                        candidate.findElement(AppiumBy.androidUIAutomator(
                                "new UiSelector().textContains(\"apms-test\")"));
                        tile = candidate;
                        break;
                    } catch (Exception notThisOne) { /* next tile */ }
                }
                if (tile == null) {
                    org.openqa.selenium.Dimension screen = driver.manage().window().getSize();
                    driver.executeScript("mobile: dragGesture", java.util.Map.of(
                            "startX", screen.getWidth() / 2, "startY", (int) (screen.getHeight() * 0.75),
                            "endX", screen.getWidth() / 2, "endY", (int) (screen.getHeight() * 0.30),
                            "speed", 1500));
                }
            }
            if (tile == null) {
                System.out.println("[Probe] no tile for the file");
            } else {
                org.openqa.selenium.Point at = tile.getLocation();
                org.openqa.selenium.Dimension size = tile.getSize();
                new utilities.ActionHelper(driver).tapAtRealistic(
                        at.getX() + size.getWidth() / 2, at.getY() + size.getHeight() / 2);
                System.out.println("[Probe] tapped the tile at " + at + " size " + size);
            }
            System.out.println("[Probe] back in the app: " + page.isAddPopupDisplayed());
            page.scrollPopupToBottom();
            capture(driver, "pdf-03-after-pick");
            System.out.println("[Probe] a PDF is listed on the form: " + page.hasUploadedPdf());
            System.out.println("[Probe] form mentions the file: "
                    + driver.getPageSource().contains("apms-test"));
            listClickables(driver, "form after pick");
        } finally {
            base.quitDriver();
        }
    }

    private void tapIfPresent(AndroidDriver driver, String label) {
        List<WebElement> found = driver.findElements(
                AppiumBy.androidUIAutomator("new UiSelector().textContains(\"" + label + "\")"));
        if (found.isEmpty()) {
            found = driver.findElements(
                    AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"" + label + "\")"));
        }
        if (found.isEmpty()) {
            System.out.println("[Probe] \"" + label + "\" not on screen — skipped");
            return;
        }
        found.get(0).click();
        System.out.println("[Probe] tapped \"" + label + "\"");
    }

    /** Prints what can be tapped, so the picker's own controls can be named in the page object. */
    private void listClickables(AndroidDriver driver, String where) {
        System.out.println("[Probe] --- clickable on " + where + " ---");
        for (WebElement e : driver.findElements(
                AppiumBy.androidUIAutomator("new UiSelector().clickable(true)"))) {
            try {
                String text = e.getAttribute("text");
                String desc = e.getAttribute("content-desc");
                String id = e.getAttribute("resource-id");
                if ((text == null || text.isEmpty()) && (desc == null || desc.isEmpty())) continue;
                System.out.println("[Probe]    id=" + id + " text=" + text + " desc=" + desc);
            } catch (Exception stale) { /* next */ }
        }
    }

    private void capture(AndroidDriver driver, String step) throws Exception {
        Files.write(OUT_DIR.resolve("upload-" + step + ".png"), driver.getScreenshotAs(OutputType.BYTES));
        Files.writeString(OUT_DIR.resolve("upload-" + step + ".xml"), driver.getPageSource());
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
