package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.ProductionPlanCreatePage;
import pageObject.insights.machines.ProductionPlanTestData;
import pageObject.insights.machines.ProductionPlanViewPage;
import testBase.BaseClass;
import utilities.ElementUtils;
import utilities.Locators;

import java.io.File;
import java.nio.file.Files;

/**
 * Diagnostic - read-only: "The Add New Product popup keeps the Product Creation rules" lost the popup and the product
 * sheet while looking for Conversion Value (pp-full-5 and pp-rerun-1, 2026-11-06). Opens the popup the way the scenario
 * does and, before anything is dragged, saves its layout and a screenshot and prints every addProduct_ field with its
 * bounds, plus whether the keyboard is up. Nothing is typed or submitted.
 *
 *   mvn test -Dtest=ProbeAddNewProductPopup -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeAddNewProductPopup {

    @Test
    public void popup() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        File out = new File("target/probe-newproduct");
        out.mkdirs();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            LoginPage login = new LoginPage(driver);
            if (login.isOnboardingScreenDisplayed("Digitization")) { login.clickOnNextButton(); login.clickOnNextButton(); login.clickOnFinishButton(); }
            By loggedIn = Locators.descriptionStartingWith("Talk & Go");
            ElementUtils wait = new ElementUtils(driver);
            if (!wait.waitUntilTrue("app ready", 30, () -> login.isLoginScreenVisible() || !driver.findElements(loggedIn).isEmpty())) {
                throw new IllegalStateException("Neither Login nor a logged-in screen appeared");
            }
            if (driver.findElements(loggedIn).isEmpty()) {
                login.switchToTestEnvIfNeeded();
                login.enterEmail("anilkumar.m@apms.ai");
                login.enterPassword("1234");
                login.clickLogin();
            }
            new InsightsNavigationPage(driver).openMachineView(ProductionPlanTestData.MACHINE);
            ProductionPlanViewPage view = new ProductionPlanViewPage(driver);
            ProductionPlanCreatePage form = new ProductionPlanCreatePage(driver);
            view.ensureBelowLimit();
            view.clickSectionAdd();
            form.openProductSheet();
            long opened = System.currentTimeMillis();
            form.openNewProductPopup();
            System.out.println("[NP] popup title after " + (System.currentTimeMillis() - opened) + " ms");
            for (int look = 0; look < 4; look++) {
                long t = System.currentTimeMillis();
                StringBuilder fields = new StringBuilder();
                for (WebElement e : driver.findElements(Locators.idMatching("addProduct_.*"))) {
                    fields.append(e.getAttribute("resource-id")).append(' ').append(e.getAttribute("bounds")).append(" | ");
                }
                System.out.println("[NP] look " + look + " (+" + (t - opened) + " ms) keyboard=" + driver.isKeyboardShown() + " fields: " + fields);
                Files.writeString(new File(out, "look" + look + ".xml").toPath(), driver.getPageSource());
                Files.write(new File(out, "look" + look + ".png").toPath(), driver.getScreenshotAs(OutputType.BYTES));
            }
        } finally {
            base.quitDriver();
        }
    }
}
