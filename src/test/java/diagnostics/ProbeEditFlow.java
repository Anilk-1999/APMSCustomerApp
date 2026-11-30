package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.OutputType;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.products.ProductUpdatePage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Diagnostic (not a test) — settles the three Edit-flow failures the suite reported but did not
 * explain, by capturing the screen at the exact moment each one happens.
 *
 *   1. Save with nothing changed leaves the popup open — does the app refuse a no-op save?
 *   2. A renamed Product is not found by the search that follows the save — did the rename
 *      actually persist, or is the list simply not refreshed yet?
 *   3. The Raw Materials "+" does not open its sheet from Edit, though it does from Add.
 *
 *   mvn -o test -Dtest=ProbeEditFlow -Dudid=emulator-5554
 */
public class ProbeEditFlow {

    private static final Path OUT_DIR = Paths.get("target", "ids");

    @Test
    public void probeEditFlow() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.createDirectories(OUT_DIR);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Products");

            ProductUpdatePage page = new ProductUpdatePage(driver);
            String name = page.createProductAndReturnName();
            System.out.println("[Probe] created " + name);

            // 3. the Raw Materials "+" from the EDIT popup
            page.searchSwipeAndOpenEdit(name);
            System.out.println("[Probe] edit open: " + page.isEditPopupDisplayed());
            page.clickRawMaterialsAddButton();
            System.out.println("[Probe] raw material sheet open: " + page.isSelectBottomSheetDisplayed());
            capture(driver, "edit-01-rawmaterial-plus");
            page.dismissImagePickerSheet();
            System.out.println("[Probe] after dismissing the sheet, edit still open: "
                    + page.isEditPopupDisplayed()
                    + " | sheet still open: " + page.isSelectBottomSheetDisplayed());
            capture(driver, "edit-01b-after-sheet-dismiss");

            // 1. Save with nothing changed
            page.clickSaveButton();
            System.out.println("[Probe] after a no-op Save, edit still open: "
                    + page.isEditPopupDisplayed());
            capture(driver, "edit-02-after-noop-save");

            // 2. rename, save, then look for the new name
            if (page.isEditPopupDisplayed()) {
                String renamed = utilities.DataGenerator.randomProductName();
                page.clearProductNameField();
                page.enterProductName(renamed);
                page.clickSaveButton();
                System.out.println("[Probe] after rename, edit still open: "
                        + page.isEditPopupDisplayed());
                capture(driver, "edit-03-after-rename-save");
                System.out.println("[Probe] renamed record findable: " + page.recordExists(renamed));
                System.out.println("[Probe] old name still findable:  " + page.recordExists(name));
                capture(driver, "edit-04-after-search");
            }
        } finally {
            base.quitDriver();
        }
    }

    private void capture(AndroidDriver driver, String step) throws Exception {
        Files.write(OUT_DIR.resolve("probe-" + step + ".png"), driver.getScreenshotAs(OutputType.BYTES));
        Files.writeString(OUT_DIR.resolve("probe-" + step + ".xml"), driver.getPageSource());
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
