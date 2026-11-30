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
 * Diagnostic (not a test) — dumps the Add New Product form before and after raw materials and
 * machines are subscribed to it.
 *
 * The two steps that check these ("selected raw materials should be added to product") assert only
 * that the popup is still open, which is true whether anything was added or not. Writing a real
 * check needs to know what the form shows once a row is on it, and that is not in any dump yet.
 *
 *   mvn -o test -Dtest=InspectProductSections -Dudid=emulator-5554
 */
public class InspectProductSections {

    private static final Path OUT_DIR = Paths.get("target", "ids");

    @Test
    public void dumpSectionRows() throws Exception {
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
            dump(driver, "sections-01-empty-form");

            page.clickRawMaterialsAddButton();
            System.out.println("[Probe] Raw material sheet open: "
                    + page.isSelectBottomSheetDisplayed());
            dump(driver, "sections-02-rawmaterial-sheet");

            page.selectItemsInBottomSheet(2);
            page.clickBottomSheetSubmit();
            dump(driver, "sections-03-rawmaterials-added");

            page.clickMachineSubscriptionAddButton();
            System.out.println("[Probe] Machine sheet open: "
                    + page.isSelectBottomSheetDisplayed());
            dump(driver, "sections-05-machine-sheet");
            page.selectItemsInBottomSheet(1);
            page.clickBottomSheetSubmit();
            dump(driver, "sections-04-machines-added");
        } finally {
            base.quitDriver();
        }
    }

    private void dump(AndroidDriver driver, String screen) throws Exception {
        Path file = OUT_DIR.resolve("product" + screen + ".xml");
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
