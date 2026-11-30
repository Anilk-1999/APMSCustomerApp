package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.ProductionPlanCreatePage;
import pageObject.insights.machines.ProductionPlanTestData;
import pageObject.insights.machines.ProductionPlanViewPage;
import testBase.BaseClass;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Diagnostic — how the Add Production Plan form shows two product cards. Repeats the "every field filled" scenario up to
 * its Raw Materials "+" step (template on, 10*10 Products and 20*20 Products, a Target Quantity and an Instruction for
 * each), saving the page source and printing every product node (desc, bounds, clickable) after each step. Read-only:
 * the form is never submitted.
 *
 *   mvn test -Dtest=ProbeTwoProductCards -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeTwoProductCards {

    private static final Pattern NODE = Pattern.compile("<[^>]*content-desc=\"([^\"]*)\"[^>]*>");
    private static final Pattern ATTR = Pattern.compile("(resource-id|clickable|bounds)=\"([^\"]*)\"");

    @Test
    public void twoProductCards() throws Exception {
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
            form.switchTemplate(true);
            form.typeField("Template Name *", "PROBE TPL never saved");
            form.typeField("Description *", "Probe description");
            form.openProductSheet();
            form.tickProduct("10*10 Products");
            form.tickProduct("20*20 Products");
            form.submitProductSheet();
            dump(driver, "every-field-0");
            form.typeTarget("10*10 Products", "500");
            dump(driver, "every-field-1-target-10");
            form.typeProductInstruction("10*10 Products", "First product instruction");
            dump(driver, "every-field-2-instruction-10");
            form.typeTarget("20*20 Products", "750.5");
            dump(driver, "every-field-3-target-20");
            form.typeProductInstruction("20*20 Products", "Second product instruction");
            dump(driver, "every-field-4-instruction-20");
        } finally {
            base.quitDriver();
        }
    }

    private static void dump(AndroidDriver driver, String name) throws Exception {
        String source = driver.getPageSource();
        Path out = Path.of("target", "ids", "production-plan", name + ".xml");
        Files.createDirectories(out.getParent());
        Files.writeString(out, source);
        System.out.println("[TP] " + name + " -> " + out);
        Matcher m = NODE.matcher(source);
        while (m.find()) {
            String desc = m.group(1).replace("&#10;", "/");
            String tag = m.group(0);
            if (!(desc.contains("Products") || tag.contains("addNewPlan_") || desc.contains("Raw Materials") || desc.contains("Note"))) continue;
            StringBuilder line = new StringBuilder("[TP]   \"").append(desc).append('"');
            Matcher a = ATTR.matcher(tag);
            while (a.find()) line.append(' ').append(a.group(1)).append('=').append(a.group(2));
            System.out.println(line);
        }
    }
}
