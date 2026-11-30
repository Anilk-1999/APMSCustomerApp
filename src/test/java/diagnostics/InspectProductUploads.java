package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.OutputType;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.products.ProductCreatePage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Diagnostic (not a test) — finds out what the Add New Product popup's two upload controls
 * actually open, so their scenarios can describe the real app instead of a guess.
 *
 * The popup shows an avatar circle with a pencil button ({@code addProduct_editImageBtn}) above
 * Product Name, and an "Upload PDF" row further down that carries no id. Nothing in the suite
 * covers either flow today.
 *
 * What matters is which PACKAGE owns whatever comes up: a system file/photo picker belongs to a
 * different package, and that decides whether these flows can be asserted in the app's own
 * accessibility tree at all.
 *
 *   mvn -o test -Dtest=InspectProductUploads -Dudid=emulator-5554
 */
public class InspectProductUploads {

    private static final Path OUT_DIR = Paths.get("target", "ids");

    @Test
    public void probeUploadControls() throws Exception {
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
            System.out.println("[Probe] Add popup open: " + page.isAddPopupDisplayed());

            page.clickEditImageButton();
            capture(driver, "01-after-image-pencil");
            reportOwner(driver, "image pencil");

            base.quitDriver();
            driver = base.initDriver();
            login(driver);
            nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Products");
            page = new ProductCreatePage(driver);
            page.clickAddButton();

            page.clickUploadPDF();
            capture(driver, "02-after-upload-pdf");
            reportOwner(driver, "Upload PDF");
        } finally {
            base.quitDriver();
        }
    }

    /** Names the packages on screen — a system picker shows up here as a different package. */
    private void reportOwner(AndroidDriver driver, String control) {
        java.util.Set<String> packages = new java.util.TreeSet<>();
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("package=\"([^\"]+)\"").matcher(driver.getPageSource());
        while (m.find()) {
            packages.add(m.group(1));
        }
        System.out.println("[Probe] after tapping the " + control + ", packages on screen: " + packages);
    }

    private void capture(AndroidDriver driver, String step) throws Exception {
        Files.write(OUT_DIR.resolve("productupload-" + step + ".png"),
                driver.getScreenshotAs(OutputType.BYTES));
        Files.writeString(OUT_DIR.resolve("productupload-" + step + ".xml"), driver.getPageSource());
        System.out.println("[Probe] captured " + step);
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
