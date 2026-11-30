package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.productsetuptypes.ProductSetupTypeCreatePage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Diagnostic (not a test) — settles where the app paints "This field is required" relative to
 * the field it belongs to.
 *
 * Four Product Setup Type scenarios assert that each message sits under its own field. Both a
 * fixed band under the field and "the nearest field above the message" failed, and the failure
 * text proves the messages ARE on screen, so what is needed is their actual geometry.
 *
 *   mvn -o test -Dtest=ProbeSetupValidation -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeSetupValidation {

    private static final Path OUT_DIR = Paths.get("target", "ids");

    @Test
    public void probeValidationLayout() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.createDirectories(OUT_DIR);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Product Setup Types");

            ProductSetupTypeCreatePage page = new ProductSetupTypeCreatePage(driver);
            page.clickAddButton();
            page.clickSubmit();
            Thread.yield();
            page.isAddPopupDisplayed();

            System.out.println("[Validation] ---- every node with text or a description ----");
            for (WebElement node : driver.findElements(AppiumBy.xpath("//*"))) {
                try {
                    if (!testBase.BaseClass.APP_PACKAGE.equals(node.getAttribute("package"))) {
                        continue;
                    }
                    String desc = node.getAttribute("content-desc");
                    String text = node.getAttribute("text");
                    String id   = node.getAttribute("resource-id");
                    boolean interesting = (desc != null && !desc.isBlank())
                            || (text != null && !text.isBlank())
                            || (id != null && !id.isBlank());
                    if (!interesting) {
                        continue;
                    }
                    System.out.println("[Validation]   cls=" + shortName(node.getAttribute("class"))
                            + " | id=" + shortName(id)
                            + " | desc=" + (desc == null ? "" : desc.replace("\n", "/"))
                            + " | text=" + (text == null ? "" : text)
                            + " | bounds=" + node.getAttribute("bounds"));
                } catch (Exception moved) {
                    // the tree shifted; the rest of the list still answers the question
                }
            }

            Files.writeString(OUT_DIR.resolve("pstype-validation.xml"), driver.getPageSource());
            Files.write(OUT_DIR.resolve("pstype-validation.png"), driver.getScreenshotAs(OutputType.BYTES));
            System.out.println("[Validation] captured pstype-validation");
        } finally {
            base.quitDriver();
        }
    }

    private String shortName(String value) {
        if (value == null) {
            return "";
        }
        int slash = value.lastIndexOf('/');
        int dot   = value.lastIndexOf('.');
        return value.substring(Math.max(slash, dot) + 1);
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) {
            System.out.println("[Validation] already logged in");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[Validation] login successful: " + login.isLoginSuccessful());
    }
}
