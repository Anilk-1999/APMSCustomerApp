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
 * Diagnostic (not a test) — dumps the Edit Product and View Product screens with their sections
 * POPULATED, so the ids of the row controls can be read.
 *
 * The dumps taken earlier caught both screens empty, which is why they show nothing but the
 * popup close X. What is still unknown: the ids of the per-row delete icons in Edit, the Upload
 * PDF row, and whether View publishes anything for the values it displays.
 *
 *   mvn -o test -Dtest=InspectProductEditView -Dudid=emulator-5554
 */
public class InspectProductEditView {

    private static final Path OUT_DIR = Paths.get("target", "ids");

    @Test
    public void dumpEditAndView() throws Exception {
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
            String name = createProductWithSections(page);
            System.out.println("[Probe] created: " + name);

            page.searchSwipeAndOpenEdit(name);
            System.out.println("[Probe] Edit open: " + page.isEditPopupDisplayed());
            dumpScrolled(driver, page, "edit");

            page.clickCloseButton();
            page.searchAndOpenView(name);
            System.out.println("[Probe] View open: " + page.isViewPopupDisplayed());
            dumpScrolled(driver, page, "view");
        } finally {
            base.quitDriver();
        }
    }

    /** A Product carrying a raw material and a machine, so both sections have rows to inspect. */
    private String createProductWithSections(ProductCreatePage page) {
        page.clickAddButton();
        String name = utilities.DataGenerator.randomProductName();
        page.enterProductName(name);
        page.enterConversionValue("1.00");
        page.clickRawMaterialsAddButton();
        page.selectRawMaterialsInSheet(1);
        page.clickBottomSheetSubmit();
        page.clickMachineSubscriptionAddButton();
        page.selectMachinesInSheet(1);
        page.clickBottomSheetSubmit();
        page.clickSubmitButton();
        System.out.println("[Probe] create succeeded: " + page.waitForCreateSuccess(30));
        return name;
    }

    /** Dumps the popup at the top and again at each scroll step, so no section is missed. */
    private void dumpScrolled(AndroidDriver driver, ProductCreatePage page, String screen)
            throws Exception {
        for (int step = 0; step < 4; step++) {
            Path file = OUT_DIR.resolve("productedit-" + screen + "-" + step + ".xml");
            Files.writeString(file, driver.getPageSource());
            System.out.println("[Probe] wrote " + file.getFileName());
            page.scrollPopupDown();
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
