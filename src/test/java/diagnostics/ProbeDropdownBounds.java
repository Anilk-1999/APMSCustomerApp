package diagnostics;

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
 * Diagnostic (not a test) — takes the screenshot and the bounds of an open dropdown at the SAME
 * moment, so where each value is painted can be compared with where the tree says it is.
 *
 * The suspicion: this app's overlays report bounds that are offset from the paint (the defect
 * already proved for subscription dialogs). The Product UOM dropdown lists values the tree places
 * at y 1079-1516 while the screenshot shows them around y 500-900 — if that holds, every tap
 * computed from an option's box lands below the list, nothing is selected, and the overlay stays
 * up over the form.
 *
 *   mvn -o test -Dtest=ProbeDropdownBounds -Dudid=emulator-5554
 */
public class ProbeDropdownBounds {

    private static final Path OUT_DIR = Paths.get("target", "ids");

    @Test
    public void compareBoundsWithPaint() throws Exception {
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
            page.openProductUOMDropdown();

            System.out.println("[Probe] screen = " + driver.manage().window().getSize());
            List<WebElement> options = driver.findElements(
                    utilities.Locators.clickableOfClass("android.widget.Button"));
            System.out.println("[Probe] options in the tree: " + options.size());
            for (WebElement option : options) {
                System.out.println("[Probe]   \"" + option.getAttribute("content-desc") + "\""
                        + " at " + option.getLocation() + " size " + option.getSize());
            }

            Files.write(OUT_DIR.resolve("dropdown-paint.png"),
                    driver.getScreenshotAs(OutputType.BYTES));
            Files.writeString(OUT_DIR.resolve("dropdown-paint.xml"), driver.getPageSource());
            System.out.println("[Probe] Wrote dropdown-paint.png and .xml from the same moment");
        } finally {
            base.quitDriver();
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
