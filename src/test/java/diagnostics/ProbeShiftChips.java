package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import pageObject.configurations.users.UserCreatePage;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.machines.MachineCreatePage;
import testBase.BaseClass;

/**
 * Shows how the Add New Machine form renders SHIFT CHIPS after two shifts are added.
 *
 * getShiftChipCount() counts Buttons whose content-desc contains " To " (e.g. "09:00 To 17:00").
 * That now returns 0, and this build gave every other control a resource-id, so the chips have
 * most likely been re-rendered too. This adds two shifts and prints everything around them.
 *
 *   mvn test -Dtest=ProbeShiftChips -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeShiftChips {

    private static final By ANY_ID = AppiumBy.xpath("//*[string-length(@resource-id)>0]");
    private static final By ANY_DESC = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\".+\")");

    @Test
    public void probeChips() throws Exception {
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
            System.out.println("[CHIP] add screen: " + page.isAddScreenDisplayed());
            page.enterMachineName(utilities.DataGenerator.randomMachineName());
            page.selectLicenseType("Production");

            System.out.println("[CHIP] chips before adding: " + page.getShiftChipCount());
            page.addNonOverlappingShifts(2);
            System.out.println("[CHIP] chips after adding (page object says): "
                    + page.getShiftChipCount());

            System.out.println("[CHIP] ---------------- ids on the form ----------------");
            for (WebElement e : driver.findElements(ANY_ID)) {
                try {
                    String id = e.getAttribute("resource-id");
                    if (id == null || id.startsWith("android") || id.startsWith("com.android")) continue;
                    System.out.printf("[CHIP]   id=%-40s class=%-20s desc=%s%n", id,
                            String.valueOf(e.getAttribute("className"))
                                    .replace("android.widget.", "w.").replace("android.view.", "v."),
                            str(e.getAttribute("content-desc")).replace(System.lineSeparator(), " / "));
                } catch (Exception stale) { /* skip */ }
            }

            System.out.println("[CHIP] ---------------- labels on the form ----------------");
            for (WebElement e : driver.findElements(ANY_DESC)) {
                try {
                    String desc = e.getAttribute("content-desc");
                    if (desc == null || desc.isBlank()) continue;
                    if (desc.matches(".*(Wifi|Battery|Phone|notification|[0-9]{1,2}:[0-9]{2} [AP]M).*")) continue;
                    System.out.println("[CHIP]   \"" + desc.replace(System.lineSeparator(), " / ")
                            + "\"  " + String.valueOf(e.getAttribute("className"))
                            .replace("android.widget.", "w.").replace("android.view.", "v."));
                } catch (Exception stale) { /* skip */ }
            }

            java.nio.file.Path out = java.nio.file.Paths.get("target", "ids", "shift-chips.xml");
            java.nio.file.Files.createDirectories(out.getParent());
            java.nio.file.Files.writeString(out, driver.getPageSource());
            System.out.println("[CHIP] page source -> " + out.toAbsolutePath());
        } finally {
            base.quitDriver();
        }
    }

    private String str(String v) { return v == null ? "" : v; }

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
        System.out.println("[CHIP] login ok: " + login.isLoginSuccessful());
    }
}
