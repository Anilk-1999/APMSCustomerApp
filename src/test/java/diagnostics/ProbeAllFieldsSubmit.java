package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.OutputType;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.products.ProductCreatePage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.DataGenerator;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Diagnostic (not a test) — walks the "Create Product with all fields" scenario by hand and
 * captures the screen at each step, so the reason Submit does not create the product can be read
 * rather than guessed at.
 *
 * The scenario that fills ONLY the mandatory fields passes; this one, which also picks all three
 * dropdowns, reaches Submit and the app stays on the form. Everything the step log shows is green
 * up to that point, so whatever is wrong is visible on the form and nowhere else.
 *
 *   mvn -o test -Dtest=ProbeAllFieldsSubmit -Dudid=emulator-5554
 */
public class ProbeAllFieldsSubmit {

    private static final Path OUT_DIR = Paths.get("target", "ids");

    @Test
    public void probeAllFieldsSubmit() throws Exception {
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
            for (int attempt = 1; attempt <= 4; attempt++) {
                page.clickAddButton();
                page.enterProductName(DataGenerator.randomProductName());
                page.enterProductCode("PRB" + System.currentTimeMillis() % 100000);
                page.selectProductGroup();
                page.enterDescription("probe");
                page.selectProductUOM();
                page.enterConversionValue("1.00");
                page.selectConversionUOM();
                System.out.println("[Probe] attempt " + attempt + " UOM=" + page.productUomValue()
                        + " conversionUOM=" + page.conversionUomValue());

                page.clickSubmitButton();
                boolean created = page.waitForCreateSuccess(20);
                System.out.println("[Probe] attempt " + attempt + " created: " + created);
                if (!created) {
                    capture(driver, "refused-" + attempt);
                    return;
                }
            }
            System.out.println("[Probe] every attempt created a product — no refusal seen");
        } finally {
            base.quitDriver();
        }
    }

    /** Screen and tree together, so what is painted can be matched with what the tree reports. */
    private void capture(AndroidDriver driver, String step) throws Exception {
        Files.write(OUT_DIR.resolve("allfields-" + step + ".png"),
                driver.getScreenshotAs(OutputType.BYTES));
        Files.writeString(OUT_DIR.resolve("allfields-" + step + ".xml"), driver.getPageSource());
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
