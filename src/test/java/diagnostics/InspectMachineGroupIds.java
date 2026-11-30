package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import pageObject.configurations.users.UserCreatePage;
import pageObject.configurations.login.LoginPage;
import testBase.BaseClass;
import utilities.Locators;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;

/**
 * Captures the real resource-ids of the Machine Groups module: list, Add popup, the machine
 * selection sheet, the populated checklist, and the View / Edit popups.
 *
 *   mvn test -Dtest=InspectMachineGroupIds -Dudid=emulator-5554 -DdevicePin=1234
 */
public class InspectMachineGroupIds {

    private static final Path OUT = Paths.get("target", "ids");
    private static final By BOTTOM_BAR_ADD = Locators.BOTTOM_BAR_ADD;
    private static final By EDIT_ACTION    = AppiumBy.accessibilityId("Edit");
    private static final By ADD_MACHINE    = Locators.id("addMcGroup_addMachineBtn");
    private static final By ROW_ANY        = Locators.idStartingWith("mcGroup_row");
    private static final By POPUP_CLOSE    = Locators.id("popupTitle_close");

    @Test
    public void dumpMachineGroupScreens() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.createDirectories(OUT);
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Machine Groups");
            System.out.println("[MG] on Machine Groups list");
            dump(driver, "mg-01-list");
            report(driver, "list screen");

            click(driver, BOTTOM_BAR_ADD, "bottom-bar Add");
            dump(driver, "mg-02-add-popup");
            report(driver, "Add popup");
            listClickables(driver, "Add popup");

            click(driver, ADD_MACHINE, "checklist '+'");
            dump(driver, "mg-03-select-machines");
            report(driver, "Select Machines sheet");
            listClickables(driver, "Select Machines sheet");

            // select two machines and submit the sheet, so the popup shows a populated checklist
            List<WebElement> tiles = driver.findElements(
                    Locators.idStartingWith("mcGroupBottomList_machineTile"));
            if (tiles.isEmpty()) {
                tiles = driver.findElements(AppiumBy.xpath(
                        "//android.widget.Button[.//android.widget.CheckBox]"));
            }
            System.out.println("[MG] sheet tiles: " + tiles.size());
            for (int i = 0; i < Math.min(2, tiles.size()); i++) tiles.get(i).click();
            click(driver, Locators.id("mcGroupBottomList_submitBtn"), "sheet Submit");
            dump(driver, "mg-04-popup-with-checklist");
            report(driver, "Add popup WITH checklist");

            // Fresh session for the read-only screens: closing a dirty Add popup leaves a
            // confirmation alert behind and the list never comes back in this one.
            base.quitDriver();
            driver = base.initDriver();
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);
            nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Machine Groups");

            List<WebElement> rows = waitForRows(driver);
            System.out.println("[MG] rows: " + rows.size());
            if (!rows.isEmpty()) {
                rows.get(0).click();
                dump(driver, "mg-05-view-popup");
                report(driver, "View popup");
                click(driver, POPUP_CLOSE, "close View popup");
            }

            rows = waitForRows(driver);
            if (!rows.isEmpty()) {
                driver.executeScript("mobile: swipeGesture", java.util.Map.of(
                        "elementId", ((org.openqa.selenium.remote.RemoteWebElement) rows.get(0)).getId(),
                        "direction", "left", "percent", 0.75));
                click(driver, EDIT_ACTION, "Edit");
                dump(driver, "mg-06-edit-popup");
                report(driver, "Edit popup");
            }
        } finally {
            base.quitDriver();
        }
    }

    /** The list re-renders after a popup closes; give the rows a moment to come back. */
    private List<WebElement> waitForRows(AndroidDriver driver) {
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(15))
                    .pollingEvery(Duration.ofMillis(400))
                    .until(d -> d.findElements(ROW_ANY).isEmpty() ? null : Boolean.TRUE);
        } catch (Exception stillEmpty) { /* reported by the caller */ }
        return driver.findElements(ROW_ANY);
    }

    /** The Add popup's "+" — matched by id pattern first, then by an unlabelled small button. */
    private WebElement firstAddControl(AndroidDriver driver) {
        for (By candidate : List.of(
                Locators.idStartingWith("addForms_addMachine"),
                Locators.id("addForms_addMachineBtn"),
                Locators.id("addForms_addActivityBtn"))) {
            List<WebElement> found = driver.findElements(candidate);
            if (!found.isEmpty()) return found.get(0);
        }
        for (WebElement e : driver.findElements(AppiumBy.xpath("//android.widget.Button"))) {
            try {
                String desc = e.getAttribute("contentDescription");
                if (desc == null || desc.isBlank()) {
                    org.openqa.selenium.Dimension size = e.getSize();
                    if (size.getWidth() < 120 && size.getHeight() < 120) return e;
                }
            } catch (Exception ignored) { /* stale */ }
        }
        return null;
    }

    private void listClickables(AndroidDriver driver, String tag) {
        System.out.println("[MG] --- clickable controls on " + tag + " ---");
        for (WebElement e : driver.findElements(AppiumBy.xpath("//*[@clickable='true']"))) {
            try {
                String id = e.getAttribute("resource-id");
                if (id != null && id.startsWith("com.android")) continue;
                System.out.println("[MG]    class=" + e.getAttribute("className")
                        + " id=" + id
                        + " desc=" + e.getAttribute("contentDescription")
                        + " bounds=" + e.getAttribute("bounds"));
            } catch (Exception ignored) { /* stale */ }
        }
    }

    private void report(AndroidDriver driver, String tag) {
        System.out.println("[MG] --- ids on " + tag + " ---");
        for (WebElement e : driver.findElements(AppiumBy.xpath("//*[string-length(@resource-id)>0]"))) {
            try {
                String id = e.getAttribute("resource-id");
                if (id != null && !id.startsWith("android") && !id.startsWith("com.android")) {
                    System.out.println("[MG]    " + id + "   class=" + e.getAttribute("className")
                            + "   desc=" + e.getAttribute("contentDescription"));
                }
            } catch (Exception ignored) { /* stale */ }
        }
    }

    private void dump(AndroidDriver driver, String tag) throws Exception {
        Path f = OUT.resolve(tag + ".xml");
        Files.writeString(f, driver.getPageSource());
        System.out.println("[MG] wrote " + f);
    }

    private void click(AndroidDriver driver, By locator, String what) {
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(15))
                    .pollingEvery(Duration.ofMillis(400))
                    .until(d -> d.findElements(locator).isEmpty() ? null : d.findElements(locator).get(0))
                    .click();
            System.out.println("[MG] clicked " + what);
        } catch (Exception e) {
            System.out.println("[MG] could not click " + what + ": " + e.getMessage());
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
        System.out.println("[MG] login ok: " + login.isLoginSuccessful());
    }
}
