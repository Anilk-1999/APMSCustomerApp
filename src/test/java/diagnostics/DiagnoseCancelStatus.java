package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.users.UserCreatePage;
import pageObject.configurations.activities.ActivityCreatePage;
import pageObject.configurations.login.LoginPage;
import testBase.BaseClass;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Diagnostic (not a test) — walks the "Cancel status change" flow one step at a time and dumps
 * the page source after each, so the state the assertion actually sees can be read off instead
 * of inferred. Output: target/ids/cancel-*.xml
 *
 *   mvn test -Dtest=DiagnoseCancelStatus
 */
public class DiagnoseCancelStatus {

    private static final Path OUT = Paths.get("target", "ids");

    @Test
    public void walkCancelStatusFlow() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.createDirectories(OUT);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Activities");

            ActivityCreatePage page = new ActivityCreatePage(driver);
            String name = page.createActivityAndReturnName();
            System.out.println("[Diag] created: " + name);

            page.searchSwipeAndOpenEdit(name);
            dump(driver, "01-edit-open");
            System.out.println("[Diag] status value in edit popup: " + page.getStatusValue());

            page.clickStatusButton();
            dump(driver, "02-after-status-click");
            System.out.println("[Diag] confirmation shown: " + page.isYesChangeButtonVisible());

            page.closeStatusConfirmation();
            dump(driver, "03-after-cancel");
            System.out.println("[Diag] status after cancel: " + page.getStatusValue());
            System.out.println("[Diag] edit popup still open: " + page.isEditActivityPopupDisplayed());
            System.out.println("[Diag] confirmation still open: " + page.isYesChangeButtonVisible());
        } finally {
            base.quitDriver();
        }
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) return;
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[Diag] login ok: " + login.isLoginSuccessful());
    }

    private void dump(AndroidDriver driver, String tag) throws Exception {
        Path f = OUT.resolve("cancel-" + tag + ".xml");
        Files.writeString(f, driver.getPageSource());
        System.out.println("[Diag] wrote " + f);
    }
}
