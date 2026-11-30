package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.users.UserCreatePage;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.machines.MachineCreatePage;
import testBase.BaseClass;

/**
 * Prints the hint and class of every field on a PRODUCTION Add New Machine form.
 *
 * '"Timeout Duration" should be visible on the form' fails while "Idle Timeout Duration", the
 * row right below it, passes — so the sweep reaches the area and the locator is what disagrees.
 * TIMEOUT_DURATION_FIELD matches @hint EXACTLY ('Timeout Duration *'), and this app is known to
 * APPEND error text to hints, so an exact match is fragile by construction. This says what the
 * hint really is instead of guessing at the punctuation.
 *
 *   mvn test -Dtest=ProbeTimeoutDurationHint -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeTimeoutDurationHint {

    @Test
    public void dumpHints() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);
            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Machines");

            MachineCreatePage page = new MachineCreatePage(driver);
            page.ensureModuleListReady();
            page.clickAddButton();
            page.isAddScreenDisplayed();
            page.enterMachineName(utilities.DataGenerator.randomMachineName());
            page.selectLicenseType("Production");

            // Park at each section the Production form is known to have, using the PAGE
            // OBJECT's guarded scrolling, and print every node seen along the way. Raw drags
            // land on the Downtime EditText and raise the "Paste / Select all" menu, which
            // freezes all further scrolling - that is why the earlier attempts saw nothing.
            java.util.Set<String> seen = new java.util.LinkedHashSet<>();
            for (String stop : java.util.List.of(
                    "Access & General", "HMI Login Type", "Health", "Maintenance Login",
                    "Production", "Stop Machine on Target Quantity", "Target Quantity Tolerance (%)",
                    "Quality", "Stoppage Timer (Min)", "Raw Material", "Raw Material Load Alert",
                    "Maintenance", "Enable Maintenance", "Setup", "Setup Approval")) {
                System.out.println("[HINT] --> " + stop + " visible? " + page.isFormFieldVisible(stop));
                collect(driver, seen);
            }
            System.out.println();
            System.out.println("[HINT] ===== EVERY FORM ROW SEEN =====");
            for (String row : seen) System.out.println("[HINT]   " + row);
        } finally {
            base.quitDriver();
        }
    }

    private void collect(AndroidDriver driver, java.util.Set<String> into) {
        for (WebElement e : driver.findElements(AppiumBy.xpath("//*"))) {
            try {
                String hint = String.valueOf(e.getAttribute("hint"));
                String cd   = String.valueOf(e.getAttribute("content-desc"));
                String id   = String.valueOf(e.getAttribute("resource-id"));
                if ("null".equals(hint) && "null".equals(cd)) continue;
                if (id.startsWith("com.android") || id.startsWith("android:")
                        || id.startsWith("com.google.android.inputmethod")) continue;
                String firstLine = cd.replace(System.lineSeparator(), " / ");
                into.add(e.getAttribute("class") + " | id=" + id
                        + " | hint=[" + hint + "] | desc=[" + firstLine + "]");
            } catch (Exception stale) { /* skip */ }
        }
    }

    private void dump(AndroidDriver driver, String what) {
        System.out.println();
        System.out.println("[HINT] ===== " + what + " =====");
        for (WebElement e : driver.findElements(AppiumBy.xpath("//*"))) {
            try {
                String hint = String.valueOf(e.getAttribute("hint"));
                String cd   = String.valueOf(e.getAttribute("content-desc"));
                String id   = String.valueOf(e.getAttribute("resource-id"));
                if ("null".equals(hint) && "null".equals(cd)) continue;
                if (id.startsWith("com.android") || id.startsWith("android:")
                        || id.startsWith("com.google.android.inputmethod")) continue;
                System.out.println("[HINT]   class=" + e.getAttribute("class")
                        + " | id=" + id + " | hint=[" + hint + "]"
                        + " | desc=[" + cd.replace(System.lineSeparator(), " / ") + "]");
            } catch (Exception stale) { /* skip */ }
        }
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
        System.out.println("[HINT] login ok: " + login.isLoginSuccessful());
    }
}
