package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.users.UserCreatePage;
import pageObject.configurations.login.LoginPage;
import testBase.BaseClass;
import utilities.Locators;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Diagnostic — what is actually on screen after tapping Add?
 *
 * Four fixes for "Add popup is not displayed" were based on plausible readings that the evidence
 * later contradicted. This stops the guessing: tap Add, then sample the tree every 2 s and report
 * exactly which markers exist at each moment, dumping the source when it first looks wrong.
 *
 *   mvn test -Dtest=DiagnoseAddPopup -DdevicePin=1234
 */
public class DiagnoseAddPopup {

    private static final Path OUT = Paths.get("target", "ids");

    @Test
    public void watchAddPopup() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.createDirectories(OUT);
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            // How long after login does the dashboard actually become usable? Measure it.
            long t0 = System.currentTimeMillis();
            boolean ready = false;
            for (int i = 0; i < 120 && !ready; i++) {
                ready = !driver.findElements(Locators.PROFILE_BUTTON).isEmpty();
                if (!ready) Thread.sleep(2000);   // gentle: tree dumps are what kill the server here
            }
            System.out.println("[Add] dashboard profile button ready after "
                    + (System.currentTimeMillis() - t0) + " ms (found=" + ready + ")");
            if (!ready) { report(driver, "dashboard never ready"); 
                Files.writeString(OUT.resolve("dashboard-not-ready.xml"), driver.getPageSource());
                return; }

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Activities");
            System.out.println("[Add] on Activities list");

            report(driver, "before tap");
            driver.findElement(Locators.BOTTOM_BAR_ADD).click();
            System.out.println("[Add] tapped Add");

            for (int i = 1; i <= 12; i++) {
                Thread.sleep(2000);
                String state = report(driver, "t+" + (i * 2) + "s");
                if (i == 2 || i == 6) {
                    Path f = OUT.resolve("addpopup-t" + (i * 2) + ".xml");
                    Files.writeString(f, driver.getPageSource());
                    System.out.println("[Add]   dumped " + f);
                }
                if (state.contains("title=true")) { System.out.println("[Add] popup fully visible"); break; }
            }
        } finally {
            base.quitDriver();
        }
    }

    private String report(AndroidDriver driver, String tag) {
        boolean title  = !driver.findElements(AppiumBy.accessibilityId("Add New Activity")).isEmpty();
        boolean name   = !driver.findElements(Locators.id("addActivity_nameField")).isEmpty();
        boolean addBtn = !driver.findElements(Locators.BOTTOM_BAR_ADD).isEmpty();
        boolean submit = !driver.findElements(AppiumBy.accessibilityId("Submit")).isEmpty();
        int edits = driver.findElements(AppiumBy.className("android.widget.EditText")).size();
        int all   = driver.findElements(AppiumBy.xpath("//*")).size();
        String s = "title=" + title + " nameField=" + name + " addBtn=" + addBtn
                 + " submit=" + submit + " editTexts=" + edits + " nodes=" + all;
        System.out.println("[Add] " + tag + ": " + s);
        return s;
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton(); login.clickOnNextButton(); login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) return;
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[Add] login ok: " + login.isLoginSuccessful());
    }
}
