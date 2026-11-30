package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.products.ProductCreatePage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Diagnostic (not a test) — dumps an OPEN dropdown on the Add New Product form.
 *
 * The module's one remaining xpath, DROPDOWN_OPTIONS, is built on the assumption that a dropdown
 * opens as a plain popup menu of labelled Buttons. A screenshot taken mid-run shows otherwise: it
 * is an overlay panel with its own Search box and a scrolling list. So the locator picks whatever
 * the tree happens to offer first, which is not necessarily the first value in the list — and a
 * product created that way reached Submit and was refused.
 *
 *   mvn -o test -Dtest=InspectProductDropdown -Dudid=emulator-5554
 */
public class InspectProductDropdown {

    private static final Path OUT_DIR = Paths.get("target", "ids");

    @Test
    public void dumpOpenDropdowns() throws Exception {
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

            page.openProductGroupDropdown();
            dump(driver, "01-product-group-open");

            page.tapScrimToDismissOverlay();
            page.openProductUOMDropdown();
            dump(driver, "02-product-uom-open");
        } finally {
            base.quitDriver();
        }
    }

    private void dump(AndroidDriver driver, String screen) throws Exception {
        Path file = OUT_DIR.resolve("productdropdown-" + screen + ".xml");
        Files.writeString(file, driver.getPageSource());
        System.out.println("[Probe] Wrote " + file.getFileName());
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
