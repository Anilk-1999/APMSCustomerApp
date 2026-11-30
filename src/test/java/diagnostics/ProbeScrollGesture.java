package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import pageObject.configurations.users.UserCreatePage;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.machines.MachineCreatePage;
import testBase.BaseClass;
import utilities.Locators;

import java.util.List;
import java.util.Map;

/**
 * Compares the two ways of scrolling the Add New Machine form.
 *
 * "mobile: scrollGesture" reports whether the content can scroll further, which is exactly the
 * bottom detection the sweeps need — but only if it actually scrolls THIS form. The shift chips
 * started reading 0 again after switching to it, and the scenarios got faster, which is what a
 * scroll that never moves anything looks like. This prints, step by step, what each gesture does.
 *
 *   mvn test -Dtest=ProbeScrollGesture -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeScrollGesture {

    @Test
    public void compareGestures() throws Exception {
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
            System.out.println("[SG] add screen: " + page.isAddScreenDisplayed());
            page.enterMachineName(utilities.DataGenerator.randomMachineName());
            page.selectLicenseType("Production");

            Dimension size = driver.manage().window().getSize();
            System.out.println("[SG] viewport " + size.getWidth() + "x" + size.getHeight());

            System.out.println("[SG] ---------- mobile: scrollGesture ----------");
            for (int i = 1; i <= 8; i++) {
                Object more;
                try {
                    more = driver.executeScript("mobile: scrollGesture", Map.of(
                            "left", 20,
                            "top", (int) (size.getHeight() * 0.20),
                            "width", size.getWidth() - 40,
                            "height", (int) (size.getHeight() * 0.68),
                            "direction", "down",
                            "percent", 1.0));
                } catch (Exception e) {
                    more = "THREW " + e.getClass().getSimpleName();
                }
                System.out.println("[SG]   step " + i + " canScrollMore=" + more
                        + "  anchor=" + anchor(driver)
                        + "  addShiftVisible=" + present(driver, Locators.id("addMachine_addShiftBtn")));
            }

            System.out.println("[SG] ---------- mobile: dragGesture ----------");
            for (int i = 1; i <= 8; i++) {
                driver.executeScript("mobile: dragGesture", Map.of(
                        "startX", size.getWidth() / 2, "startY", (int) (size.getHeight() * 0.82),
                        "endX", size.getWidth() / 2, "endY", (int) (size.getHeight() * 0.22),
                        "speed", 2200));
                System.out.println("[SG]   step " + i
                        + "  anchor=" + anchor(driver)
                        + "  addShiftVisible=" + present(driver, Locators.id("addMachine_addShiftBtn")));
            }
        } finally {
            base.quitDriver();
        }
    }

    /** Where the Machine Name field sits, as a cheap "did anything move" reading. */
    private String anchor(AndroidDriver driver) {
        List<WebElement> f = driver.findElements(Locators.id("addMachine_nameField"));
        if (f.isEmpty()) return "nameField:gone";
        try { return "nameField@" + f.get(0).getRect().getY(); }
        catch (Exception stale) { return "nameField:stale"; }
    }

    private boolean present(AndroidDriver driver, org.openqa.selenium.By by) {
        return !driver.findElements(by).isEmpty();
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
        System.out.println("[SG] login ok: " + login.isLoginSuccessful());
    }
}
