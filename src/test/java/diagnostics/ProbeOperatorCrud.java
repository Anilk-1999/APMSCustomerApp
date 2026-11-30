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
 * Walks the Operator Subscription CRUD one action at a time and prints the state after each, so the
 * failing gesture is obvious instead of inferred from a suite run.
 *
 * Open questions this answers:
 *   - does selecting a second row in the sheet really close it (multi-select broken)?
 *   - does the popup Submit actually close the popup?
 *   - does tapping a row's delete control remove the row?
 *
 *   mvn test -Dtest=ProbeOperatorCrud -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeOperatorCrud {

    private static final By SHEET_TILES = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\"machineSubsList_itemTile_.*\")");
    private static final By SHEET_CHECKED = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\"machineSubsList_itemTile_.*\")"
            + ".childSelector(new UiSelector().className(\"android.widget.CheckBox\").checked(true))");
    private static final By POPUP_ROWS = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\"operatorPopup_removeBtn_.*\")");
    private static final By OPERATOR_OPTION = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\"confBottomSheet_operator(Team)?\")");

    @Test
    public void probe() throws Exception {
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
            System.out.println("[CRUD] machine: " + name);

            page.ensureModuleListReady();
            page.searchRecord(name);
            page.longPressRecord(name);
            System.out.println("[CRUD] action menus: " + page.isActionMenusBottomSheetDisplayed());
            List<WebElement> opt = driver.findElements(OPERATOR_OPTION);
            if (opt.isEmpty()) { System.out.println("[CRUD] no Operator option"); return; }
            opt.get(0).click();
            System.out.println("[CRUD] popup displayed: " + page.isOperatorSubscriptionPopupDisplayed());
            System.out.println("[CRUD] rows at start: " + count(driver, POPUP_ROWS));

            // ── open the sheet ──
            page.clickOperatorSubAddButton();
            System.out.println("[CRUD] sheet displayed: " + page.isSelectOperatorsSheetDisplayed()
                    + "  tiles=" + count(driver, SHEET_TILES));

            // ── select one, then a second, reporting the sheet after each ──
            page.selectOneOperator();
            System.out.println("[CRUD] after select #1: checked=" + count(driver, SHEET_CHECKED)
                    + "  sheetStillOpen=" + (count(driver, SHEET_TILES) > 0)
                    + "  reported=" + page.countSelectedInSheet("Select Operators"));

            page.selectOneOperator();
            System.out.println("[CRUD] after select #2: checked=" + count(driver, SHEET_CHECKED)
                    + "  sheetStillOpen=" + (count(driver, SHEET_TILES) > 0)
                    + "  reported=" + page.countSelectedInSheet("Select Operators"));

            // ── submit the sheet ──
            page.clickSelectOperatorsSubmit();
            System.out.println("[CRUD] after sheet Submit: sheetOpen=" + (count(driver, SHEET_TILES) > 0)
                    + "  popupRows=" + count(driver, POPUP_ROWS)
                    + "  popupOpen=" + present(driver, Locators.id("operatorPopup_addBtn")));
            listIds(driver);

            // ── add a third so a single delete is unambiguous ──
            page.clickOperatorSubAddButton();
            page.isSelectOperatorsSheetDisplayed();
            page.selectOneOperator();
            page.clickSelectOperatorsSubmit();
            System.out.println("[CRUD] rows after adding a third: " + count(driver, POPUP_ROWS));

            // ── delete exactly ONE row, watching the list settle ──
            int before = count(driver, POPUP_ROWS);
            List<WebElement> del = driver.findElements(
                    Locators.idMatching("operatorPopup_removeBtn_.*"));
            System.out.println("[CRUD] delete targets found: " + del.size());
            String targetRow = rowIds(driver);
            System.out.println("[CRUD] rows before delete: " + targetRow);
            if (!del.isEmpty()) {
                try { del.get(0).click(); } catch (Exception stale) {
                    System.out.println("[CRUD]   delete click threw: " + stale.getClass().getSimpleName());
                }
            }
            for (int t = 1; t <= 4; t++) {
                waitFor(driver, POPUP_ROWS, 2);
                System.out.println("[CRUD]   +" + t + "s rows=" + count(driver, POPUP_ROWS)
                        + "  " + rowIds(driver)
                        + "  confirmAlert=" + present(driver,
                              AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"Confirm\")")));
            }
            System.out.println("[CRUD] rows before=" + before + " after delete=" + count(driver, POPUP_ROWS));

            // ── submit the popup ──
            page.clickOperatorSubscriptionSubmit();
            System.out.println("[CRUD] popup closed after Submit: "
                    + page.waitForOperatorSubscriptionPopupClosed(12));
            listIds(driver);
        } finally {
            base.quitDriver();
        }
    }

    /** The ids of the rows currently in the popup. */
    private String rowIds(AndroidDriver driver) {
        StringBuilder sb = new StringBuilder("[");
        for (WebElement e : driver.findElements(POPUP_ROWS)) {
            try { sb.append(e.getAttribute("resource-id")).append(' '); }
            catch (Exception stale) { /* skip */ }
        }
        return sb.append(']').toString();
    }

    private int count(AndroidDriver driver, By locator) {
        try { return driver.findElements(locator).size(); } catch (Exception e) { return -1; }
    }

    private boolean present(AndroidDriver driver, By locator) {
        return count(driver, locator) > 0;
    }

    private void listIds(AndroidDriver driver) {
        for (WebElement e : driver.findElements(AppiumBy.xpath("//*[string-length(@resource-id)>0]"))) {
            try {
                String id = e.getAttribute("resource-id");
                if (id == null || id.startsWith("android") || id.startsWith("com.android")) continue;
                System.out.println("[CRUD]     " + id);
            } catch (Exception stale) { /* skip */ }
        }
    }

    private boolean waitFor(AndroidDriver driver, By locator, int seconds) {
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .pollingEvery(Duration.ofMillis(300))
                    .until(d -> !d.findElements(locator).isEmpty());
            return true;
        } catch (Exception notThere) { return false; }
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
        System.out.println("[CRUD] login ok: " + login.isLoginSuccessful());
    }
}
