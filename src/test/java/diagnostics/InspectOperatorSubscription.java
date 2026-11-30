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
import utilities.Locators;

import java.time.Duration;
import java.util.List;

/**
 * Shows exactly what the "Operator" Action Menus option opens on a freshly created PRODUCTION
 * machine.
 *
 * The suite now finds the option but then reports "Operator Subscription popup not displayed", so
 * either the popup is titled differently or it is a full screen rather than an overlay. This taps
 * it and prints every labelled node plus the page source.
 *
 *   mvn test -Dtest=InspectOperatorSubscription -Dudid=emulator-5554 -DdevicePin=1234
 */
public class InspectOperatorSubscription {

    private static final By OPERATOR_OPTION = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\"confBottomSheet_operator(Team)?\")");
    private static final By LABELLED = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\".+\")");

    @Test
    public void dumpOperatorSubscription() throws Exception {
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
            System.out.println("[OP] created " + name);

            page.searchRecord(name);
            page.longPressRecord(name);
            System.out.println("[OP] Action Menus open: " + page.isActionMenusBottomSheetDisplayed());

            List<WebElement> option = driver.findElements(OPERATOR_OPTION);
            if (option.isEmpty()) {
                System.out.println("[OP] the Operator option is not in the sheet: "
                        + page.visibleActionMenuOptions());
                return;
            }
            System.out.println("[OP] tapping " + option.get(0).getAttribute("resource-id")
                    + " (" + option.get(0).getAttribute("content-desc") + ")");
            option.get(0).click();

            // Give whatever it opens a chance to paint.
            waitFor(driver, AppiumBy.androidUIAutomator(
                    "new UiSelector().descriptionContains(\"Subscription\")"), 12);

            System.out.println("[OP] ---------------- what opened ----------------");
            for (WebElement e : driver.findElements(LABELLED)) {
                try {
                    String desc = e.getAttribute("content-desc");
                    if (desc == null || desc.isBlank()) continue;
                    if (desc.matches(".*(Wifi|Battery|Phone|notification|[0-9]{1,2}:[0-9]{2}).*")) continue;
                    System.out.printf("[OP]   %-44s id=%-30s class=%s%n",
                            desc.replace("\n", " / "),
                            str(e.getAttribute("resource-id")),
                            String.valueOf(e.getAttribute("className"))
                                    .replace("android.widget.", "w.").replace("android.view.", "v."));
                } catch (Exception stale) { /* skip */ }
            }
            dumpTree(driver, "operator-01-popup");

            // ── the "+" opens the Select Operators sheet ──
            System.out.println("[OP] ---------------- Select Operators sheet ----------------");
            click(driver, Locators.id("operatorPopup_addBtn"));
            waitFor(driver, AppiumBy.androidUIAutomator(
                    "new UiSelector().descriptionContains(\"Select Operator\")"), 12);
            dumpTree(driver, "operator-02-sheet");
            printIds(driver);

            // ── pick the first selectable row, submit the sheet, and see the popup with a row ──
            List<WebElement> boxes = driver.findElements(
                    AppiumBy.className("android.widget.CheckBox"));
            System.out.println("[OP] checkboxes in the sheet: " + boxes.size());
            if (!boxes.isEmpty()) {
                try { boxes.get(0).click(); } catch (Exception stale) { /* report below */ }
            }
            click(driver, AppiumBy.accessibilityId("Submit"));
            waitFor(driver, AppiumBy.androidUIAutomator(
                    "new UiSelector().resourceIdMatches(\"operatorPopup_.*\")"), 12);
            System.out.println("[OP] ---------------- popup with a subscribed row ----------------");
            dumpTree(driver, "operator-03-row");
            printIds(driver);
        } finally {
            base.quitDriver();
        }
    }

    private void click(AndroidDriver driver, By locator) {
        List<WebElement> found = driver.findElements(locator);
        if (found.isEmpty()) {
            System.out.println("[OP]   nothing to click for " + locator);
            return;
        }
        try { found.get(0).click(); } catch (Exception stale) {
            System.out.println("[OP]   click failed: " + stale.getClass().getSimpleName());
        }
    }

    /** Every element on screen that carries a resource-id. */
    private void printIds(AndroidDriver driver) {
        for (WebElement e : driver.findElements(AppiumBy.xpath("//*[string-length(@resource-id)>0]"))) {
            try {
                String id = e.getAttribute("resource-id");
                if (id == null || id.startsWith("android") || id.startsWith("com.android")) continue;
                System.out.printf("[OP]   id=%-34s class=%-22s desc=%s%n", id,
                        String.valueOf(e.getAttribute("className"))
                                .replace("android.widget.", "w.").replace("android.view.", "v."),
                        str(e.getAttribute("content-desc"))
                                .replace(System.lineSeparator(), " / "));
            } catch (Exception stale) { /* skip */ }
        }
    }

    private void dumpTree(AndroidDriver driver, String tag) throws Exception {
        java.nio.file.Path out = java.nio.file.Paths.get("target", "ids", tag + ".xml");
        java.nio.file.Files.createDirectories(out.getParent());
        java.nio.file.Files.writeString(out, driver.getPageSource());
        System.out.println("[OP] tree -> " + out);
    }

    private boolean waitFor(AndroidDriver driver, By locator, int seconds) {
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .pollingEvery(Duration.ofMillis(300))
                    .until(d -> !d.findElements(locator).isEmpty());
            return true;
        } catch (Exception notThere) { return false; }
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
        System.out.println("[OP] login ok: " + login.isLoginSuccessful());
    }
}
