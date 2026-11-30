package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.machines.MachineCreatePage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;
import utilities.DataGenerator;
import utilities.Locators;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/**
 *   mvn test -Dtest=ProbeTeamMachine -Dudid=emulator-5554 -DdevicePin=1234 [-Dmachine=Machine_8989]
 *
 * Opens (or first creates) a Production machine operated by a team and dumps its Operator Team
 * subscription popup and selection sheet. Subscribes nothing.
 */
public class ProbeTeamMachine {

    private AndroidDriver driver;

    @Test
    public void probeTeamMachine() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            LoginPage login = new LoginPage(driver);
            if (login.isOnboardingScreenDisplayed("Digitization")) {
                login.clickOnNextButton();
                login.clickOnNextButton();
                login.clickOnFinishButton();
            }
            if (login.isLoginScreenVisible()) {
                login.switchToTestEnvIfNeeded();
                login.enterEmail("anilkumar.m@apms.ai");
                login.enterPassword("1234");
                login.clickLogin();
            }
            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Machines");

            MachineCreatePage machines = new MachineCreatePage(driver);
            String name = System.getProperty("machine");
            if (name == null) {
                name = DataGenerator.randomMachineName();
                machines.ensureModuleListReady();
                machines.clickAddButton();
                if (!machines.isAddScreenDisplayed()) throw new IllegalStateException("Add New Machine did not open");
                machines.enterMachineName(name);
                machines.addNonOverlappingShifts(2);
                machines.selectLicenseType("Production");
                machines.setFormSetting("Machine Operated By Team", true);
                machines.clickSubmitButton();
                if (!machines.waitForReturnToList(25)) throw new IllegalStateException("Team machine " + name + " was not saved");
                System.out.println("[MT] created team-operated machine " + name);
            }

            machines.searchRecord(name);
            machines.longPressRecord(name);
            System.out.println("[MT] Action Menus shown: " + machines.isActionMenusBottomSheetDisplayed());
            nodes("Action Menus");
            List<WebElement> option = driver.findElements(Locators.idMatching("confBottomSheet_operator.*"));
            if (option.isEmpty()) option = driver.findElements(AppiumBy.accessibilityId("Operator Team"));
            System.out.println("[MT] Operator Team option: " + (option.isEmpty() ? "NONE" : option.get(0).getAttribute("resource-id")));
            new ActionHelper(driver).tapElementRealistic(option.get(0));
            long t0 = System.currentTimeMillis();
            for (int i = 0; i < 12; i++) {
                int title = driver.findElements(AppiumBy.accessibilityId("Operator Team Subscription")).size();
                int titleContains = driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"Operator Team Subscription\")")).size();
                int add = driver.findElements(Locators.id("operatorTeamPopup_addBtn")).size();
                List<String> ids = new java.util.ArrayList<>();
                for (WebElement e : driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().resourceIdMatches(\"(operatorTeamPopup|popupTitle).*\")"))) {
                    try { ids.add(e.getAttribute("resource-id")); } catch (Exception stale) { ids.add("<stale>"); }
                }
                System.out.println("[MT] +" + (System.currentTimeMillis() - t0) + "ms title=" + title + " titleContains=" + titleContains + " add=" + add + " ids=" + ids);
                new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(1)).until(d -> true);
                try { Thread.sleep(800); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            }
            nodes("Operator Team Subscription popup after 12 polls");
            dump("51-team-machine-subscription");

            List<WebElement> add = driver.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().resourceIdMatches(\"(?i).*(team|operator).*(add|plus).*\")"));
            System.out.println("[MT] add control: " + (add.isEmpty() ? "NONE by id" : add.get(0).getAttribute("resource-id")));
            if (!add.isEmpty()) {
                String before = driver.getPageSource();
                new ActionHelper(driver).tapElementRealistic(add.get(0));
                new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(8))
                        .until(d -> !d.getPageSource().equals(before));
                nodes("after tapping add");
                dump("52-team-machine-select-sheet");
            }
        } finally {
            base.quitDriver();
        }
    }

    private void nodes(String tag) {
        System.out.println("[MT] --- " + tag + " ---");
        for (String node : driver.getPageSource().split("<")) {
            if (!node.contains("package=\"" + testBase.BaseClass.APP_PACKAGE + "\"")) continue;
            String id = attr(node, "resource-id"), desc = attr(node, "content-desc"), hint = attr(node, "hint");
            if (id.isEmpty() && desc.isEmpty() && hint.isEmpty()) continue;
            System.out.println("[MT]    id=" + id + " desc=\"" + desc.replace("&#10;", " / ") + "\" hint=\"" + hint
                    + "\" clickable=" + attr(node, "clickable") + " checked=" + attr(node, "checked"));
        }
    }

    private void dump(String screen) throws Exception {
        Files.writeString(Paths.get("target", "ids", "teams-" + screen + ".xml"), driver.getPageSource());
    }

    private static String attr(String node, String name) {
        String open = " " + name + "=\"";
        int a = node.indexOf(open);
        if (a < 0) return "";
        int b = node.indexOf('"', a + open.length());
        return b < 0 ? "" : node.substring(a + open.length(), b);
    }
}
