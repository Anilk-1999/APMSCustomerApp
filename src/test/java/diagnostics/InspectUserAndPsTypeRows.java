package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import pageObject.configurations.users.UserCreatePage;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.machines.MachineCreatePage;
import testBase.BaseClass;
import utilities.Locators;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Fills the last two gaps in the subscription id map: the User Subscription popup's controls
 * (the previous pass read the popup before its body painted and saw only popupTitle_close) and
 * the Product Setup Type screen's subscribed-row ids.
 *
 *   mvn test -Dtest=InspectUserAndPsTypeRows -Dudid=emulator-5554 -DdevicePin=1234
 */
public class InspectUserAndPsTypeRows {

    private static final By ANY_ID = AppiumBy.xpath("//*[string-length(@resource-id)>0]");
    private static final By SCRIM = AppiumBy.accessibilityId("Scrim");
    private static final By USER_CONTROLS = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\"userPopup_.*\")");
    private static final By PSTYPE_ROWS = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\"mcProdset_.*\")");

    @Test
    public void dumpUserPopupAndPsTypeRows() throws Exception {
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
            String name = page.createMachineWithLicense("Production");
            System.out.println("[UP] machine: " + name);

            // ── 1. the User Subscription popup, read AFTER its body paints ──
            if (openOption(driver, page, name, "confBottomSheet_user")) {
                waitFor(driver, USER_CONTROLS, 15);
                System.out.println("[UP] ---- User Subscription popup ----");
                printIds(driver);
                dump(driver, "user-popup");

                WebElement add = firstIdEndingWith(driver, "addBtn");
                if (add != null) {
                    System.out.println("[UP] tapping " + add.getAttribute("resource-id"));
                    clickInside(driver, add);
                    waitFor(driver, Locators.id("machineSubsList_submitBtn"), 12);
                    System.out.println("[UP] ---- Select Users sheet ----");
                    printIds(driver);
                    List<WebElement> boxes = driver.findElements(
                            AppiumBy.className("android.widget.CheckBox"));
                    System.out.println("[UP]   checkboxes: " + boxes.size());
                    if (!boxes.isEmpty()) {
                        try { boxes.get(0).click(); } catch (Exception stale) { /* below */ }
                    }
                    clickInside(driver, firstIdEndingWith(driver, "machineSubsList_submitBtn"));
                    waitFor(driver, USER_CONTROLS, 12);
                    System.out.println("[UP] ---- User popup with a subscribed row ----");
                    printIds(driver);
                    dump(driver, "user-popup-row");
                }
            }
            backToList(driver, page);

            // ── 2. the Product Setup Type screen WITH a subscribed row ──
            if (openOption(driver, page, name, "confBottomSheet_productSetupType")) {
                WebElement add = firstIdEndingWith(driver, "mcProdset_addBtn");
                if (add != null) {
                    clickInside(driver, add);
                    waitFor(driver, Locators.id("mcProdSetupList_submitBtn"), 12);
                    List<WebElement> boxes = driver.findElements(
                            AppiumBy.className("android.widget.CheckBox"));
                    System.out.println("[UP]   psType checkboxes: " + boxes.size());
                    if (!boxes.isEmpty()) {
                        try { boxes.get(0).click(); } catch (Exception stale) { /* below */ }
                    }
                    clickInside(driver, firstIdEndingWith(driver, "mcProdSetupList_submitBtn"));
                    // wait for the sheet to close and the screen to show the row
                    waitForAbsence(driver, Locators.id("mcProdSetupList_submitBtn"), 12);
                    waitFor(driver, PSTYPE_ROWS, 12);
                }
                System.out.println("[UP] ---- Add Product Setup Type screen with a row ----");
                printIds(driver);
                dump(driver, "pstype-row");
            }
        } finally {
            base.quitDriver();
        }
    }

    private boolean openOption(AndroidDriver driver, MachineCreatePage page, String name, String optionId) {
        page.ensureModuleListReady();
        page.searchRecord(name);
        page.longPressRecord(name);
        if (!page.isActionMenusBottomSheetDisplayed()) {
            System.out.println("[UP]   Action Menus did not open for " + optionId);
            return false;
        }
        for (int swipe = 0; swipe < 6 && driver.findElements(Locators.id(optionId)).isEmpty(); swipe++) {
            scrollSheet(driver);
        }
        List<WebElement> option = driver.findElements(Locators.id(optionId));
        if (option.isEmpty()) {
            System.out.println("[UP]   " + optionId + " absent. Sheet: "
                    + page.visibleActionMenuOptions());
            dismissSheet(driver);
            return false;
        }
        try { option.get(0).click(); } catch (Exception stale) { return false; }
        waitFor(driver, ANY_ID, 12);
        return true;
    }

    private void backToList(AndroidDriver driver, MachineCreatePage page) {
        for (By exit : List.of(Locators.id("popupTitle_close"),
                               Locators.id("common_backButton"))) {
            List<WebElement> found = driver.findElements(exit);
            if (found.isEmpty()) continue;
            try { found.get(0).click(); } catch (Exception stale) { /* next */ }
            break;
        }
        List<WebElement> confirm = driver.findElements(AppiumBy.accessibilityId("Yes, Exit"));
        if (!confirm.isEmpty()) {
            try { confirm.get(0).click(); } catch (Exception stale) { /* best effort */ }
        }
        dismissSheet(driver);
        if (driver.findElements(Locators.BOTTOM_BAR_ADD).isEmpty()) {
            driver.terminateApp(testBase.BaseClass.APP_PACKAGE);
            driver.activateApp(testBase.BaseClass.APP_PACKAGE);
            login(driver);
            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Machines");
        }
        page.ensureModuleListReady();
    }

    private void dismissSheet(AndroidDriver driver) {
        List<WebElement> scrim = driver.findElements(SCRIM);
        if (scrim.isEmpty()) return;
        try { scrim.get(0).click(); } catch (Exception stale) { /* best effort */ }
    }

    private void scrollSheet(AndroidDriver driver) {
        Dimension size = driver.manage().window().getSize();
        int x = size.getWidth() / 2;
        driver.executeScript("mobile: dragGesture", Map.of(
                "startX", x, "startY", (int) (size.getHeight() * 0.80),
                "endX", x, "endY", (int) (size.getHeight() * 0.45), "speed", 900));
    }

    private void clickInside(AndroidDriver driver, WebElement holder) {
        if (holder == null) return;
        String id = holder.getAttribute("resource-id");
        List<WebElement> button = driver.findElements(Locators.id(id));
        WebElement target = button.isEmpty() ? holder : button.get(0);
        try { target.click(); } catch (Exception stale) {
            try {
                org.openqa.selenium.Rectangle r = holder.getRect();
                driver.executeScript("mobile: clickGesture", Map.of(
                        "x", r.getX() + r.getWidth() / 2, "y", r.getY() + r.getHeight() / 2));
            } catch (Exception gone) { System.out.println("[UP]   could not tap " + id); }
        }
    }

    private WebElement firstIdEndingWith(AndroidDriver driver, String suffix) {
        for (WebElement e : driver.findElements(ANY_ID)) {
            try {
                String id = e.getAttribute("resource-id");
                if (id != null && id.endsWith(suffix)) return e;
            } catch (Exception stale) { /* skip */ }
        }
        return null;
    }

    private void printIds(AndroidDriver driver) {
        for (WebElement e : driver.findElements(ANY_ID)) {
            try {
                String id = e.getAttribute("resource-id");
                if (id == null || id.startsWith("android") || id.startsWith("com.android")) continue;
                System.out.printf("[UP]   id=%-40s class=%-18s desc=%s%n", id,
                        String.valueOf(e.getAttribute("className"))
                                .replace("android.widget.", "w.").replace("android.view.", "v."),
                        str(e.getAttribute("content-desc")).replace(System.lineSeparator(), " / "));
            } catch (Exception stale) { /* skip */ }
        }
    }

    private void dump(AndroidDriver driver, String tag) throws Exception {
        java.nio.file.Path out = java.nio.file.Paths.get("target", "ids", tag + ".xml");
        java.nio.file.Files.createDirectories(out.getParent());
        java.nio.file.Files.writeString(out, driver.getPageSource());
    }

    private boolean waitFor(AndroidDriver driver, By locator, int seconds) {
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .pollingEvery(Duration.ofMillis(300))
                    .until(d -> !d.findElements(locator).isEmpty());
            return true;
        } catch (Exception notThere) { return false; }
    }

    private void waitForAbsence(AndroidDriver driver, By locator, int seconds) {
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .pollingEvery(Duration.ofMillis(300))
                    .until(d -> d.findElements(locator).isEmpty());
        } catch (Exception stillThere) { /* the dump shows it */ }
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
        System.out.println("[UP] login ok: " + login.isLoginSuccessful());
    }
}
