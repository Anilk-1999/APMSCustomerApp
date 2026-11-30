package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.ProductionPlanCreatePage;
import pageObject.insights.machines.ProductionPlanTestData;
import pageObject.insights.machines.ProductionPlanViewPage;
import testBase.BaseClass;
import utilities.Locators;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Diagnostic — what the app shows after a raw material PDF is chosen in the system file picker. Opens a form, adds a
 * product and a raw material, taps Upload PDF, picks pp-rm-1mb.pdf, then prints the foreground package and the screen
 * labels every second for 20 s. Read-only: the form is never submitted.
 *
 *   mvn test -Dtest=ProbePdfReturn -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbePdfReturn {

    private static final Pattern DESC = Pattern.compile("content-desc=\"([^\"]+)\"");

    @Test
    public void screenAfterPickingAPdf() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            LoginPage login = new LoginPage(driver);
            if (login.isOnboardingScreenDisplayed("Digitization")) { login.clickOnNextButton(); login.clickOnNextButton(); login.clickOnFinishButton(); }
            if (login.isLoginScreenVisible()) {
                login.switchToTestEnvIfNeeded();
                login.enterEmail("anilkumar.m@apms.ai");
                login.enterPassword("1234");
                login.clickLogin();
            }
            InsightsNavigationPage nav = new InsightsNavigationPage(driver);
            ProductionPlanViewPage view = new ProductionPlanViewPage(driver);
            ProductionPlanCreatePage form = new ProductionPlanCreatePage(driver);
            new UserCreatePage(driver).clickOnProfileIcon();
            nav.clickInsightsTile("Machines");
            nav.openMachineCard(ProductionPlanTestData.MACHINE);
            view.ensureBelowLimit();
            view.clickSectionAdd();
            form.openProductSheet();
            form.tickProduct("10*10 Products");
            form.submitProductSheet();
            form.openRawMaterialSheet("10*10 Products");
            form.tickFirstRawMaterial();
            form.submitRawMaterialSheet();
            form.openPdfPicker();
            System.out.println("[PR] picker open: package " + driver.getCurrentPackage() + ", activity " + driver.currentActivity());
            WebElement tile = null;
            for (WebElement t : driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"com.google.android.documentsui:id/item_root\")"))) {
                if (!t.findElements(AppiumBy.androidUIAutomator("new UiSelector().textContains(\"pp-rm-1mb.pdf\")")).isEmpty()) tile = t;
            }
            if (tile == null) throw new IllegalStateException("pp-rm-1mb.pdf is not offered in the picker");
            Rectangle r = tile.getRect();
            driver.executeScript("mobile: clickGesture", java.util.Map.of("x", r.getX() + r.getWidth() / 2, "y", r.getY() + r.getHeight() / 2));
            long tapped = System.currentTimeMillis();
            while (System.currentTimeMillis() - tapped < 20_000) {
                String source = driver.getPageSource();
                List<String> labels = new ArrayList<>();
                Matcher m = DESC.matcher(source);
                while (m.find() && labels.size() < 12) labels.add(m.group(1).replace("&#10;", "/"));
                System.out.println("[PR] +" + (System.currentTimeMillis() - tapped) / 1000 + " s " + driver.getCurrentPackage() + " "
                        + driver.currentActivity() + " " + labels);
            }
            System.out.println("[PR] Upload PDF row still shown: " + !driver.findElements(Locators.description("Upload PDF")).isEmpty());
        } finally {
            base.quitDriver();
        }
    }
}
