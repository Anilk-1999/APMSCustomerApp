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
 * "Expected to be on Operator Subscription popup after dismissing sheet with no selection".
 *
 * Three explanations fit that failure and they need opposite fixes, so guessing is worthless:
 *   (A) submitting the EMPTY Select Operators sheet tears down the popup too — app behaviour,
 *       the scenario's expectation is simply wrong;
 *   (B) the "Dismiss" we click is the scrim, and it closes the popup underneath as well;
 *   (C) the popup is still painted but its nodes are not re-published to the a11y tree once the
 *       sheet closes — the defect already proven for the module list's bottom toolbar.
 *
 * (A)/(B) leave a list screen behind; (C) leaves the popup on the SCREENSHOT while the tree says
 * it is gone, and a neutral tap brings it back. So: read the tree after each step, save a
 * screenshot at each point, and finish with a poke.
 *
 *   mvn test -Dtest=ProbeSheetDismissLeavesPopup -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeSheetDismissLeavesPopup {

    @Test
    public void whereDoWeLandAfterAnEmptySheetSubmit() throws Exception {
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
            String name = page.createMachineWithLicense("Production");
            System.out.println("[SD] created " + name);

            page.searchRecord(name);
            page.longPressRecord(name);
            page.clickOperatorSubscriptionOption();
            System.out.println("[SD] popup open: " + page.isOperatorSubscriptionPopupDisplayed());

            page.clickOperatorSubAddButton();
            System.out.println("[SD] sheet open: " + page.isSelectOperatorsSheetDisplayed());
            census(driver, page, "sheet just opened, nothing selected");
            rects(driver, "sheet open over popup");
            state(driver, page, "1 - SHEET OPEN OVER POPUP, NOTHING SELECTED");
            shoot(driver, "sd-1-sheet-open");

            // THE scenario under test: submit with nothing ticked.
            page.clickSelectOperatorsSubmit();
            state(driver, page, "2 - RIGHT AFTER THE EMPTY SHEET SUBMIT");
            rects(driver, "after empty submit");
            shoot(driver, "sd-2-after-empty-submit");

            page.dismissSheetIfOpen("Select Operators");
            state(driver, page, "3 - AFTER dismissSheetIfOpen");
            shoot(driver, "sd-3-after-dismiss");

            // Distinguishes a popup that is GONE from one that is merely absent from the tree.
            org.openqa.selenium.Dimension size = driver.manage().window().getSize();
            tap(driver, size.getWidth() / 2, (int) (size.getHeight() * 0.45));
            state(driver, page, "4 - AFTER A NEUTRAL TAP IN THE POPUP AREA");
            shoot(driver, "sd-4-after-poke");

            // Second question: does the sheet really close once rows are ticked, or does only its
            // TITLE change (\"Select Operators\" -> \"Select Operators / N selected\") so that an
            // exact-match locator stops finding it?
            if (page.isOperatorSubscriptionPopupDisplayed()) {
                page.clickOperatorSubAddButton();
                census(driver, page, "second sheet, before ticking");
                int picked = page.selectMultipleOperators(2);
                System.out.println("[SD] selectMultipleOperators(2) actually picked: " + picked);
                System.out.println("[SD] isSelectOperatorsSheetDisplayed() says: "
                        + page.isSelectOperatorsSheetDisplayed());
                census(driver, page, "second sheet, after ticking 2");
                for (WebElement e : driver.findElements(AppiumBy.androidUIAutomator(
                        "new UiSelector().descriptionStartsWith(\"Select Operators\")"))) {
                    System.out.println("[SD] TITLE NODE desc=["
                            + String.valueOf(e.getAttribute("content-desc")).replace(System.lineSeparator(), " / ")
                            + "]");
                }
                shoot(driver, "sd-5-title-after-ticking");
            } else {
                System.out.println("[SD] popup was gone - skipping the title check");
            }

            System.out.println("[SD] screenshots in " + System.getProperty("java.io.tmpdir"));
        } finally {
            base.quitDriver();
        }
    }

    /** The scrim's reported box next to the real screen, to see whether a tap computed from it
     *  can land outside the sheet and take the popup underneath with it. */
    private void rects(AndroidDriver driver, String when) {
        org.openqa.selenium.Dimension size = driver.manage().window().getSize();
        System.out.println("[SD] screen " + size.getWidth() + "x" + size.getHeight() + " (" + when + ")");
        for (String sel : new String[]{
                "new UiSelector().description(\"Dismiss\")",
                "new UiSelector().resourceId(\"machineSubsList_submitBtn\")",
                "new UiSelector().resourceId(\"operatorPopup_addBtn\")"}) {
            for (WebElement e : driver.findElements(AppiumBy.androidUIAutomator(sel))) {
                try {
                    org.openqa.selenium.Rectangle r = e.getRect();
                    System.out.println("[SD]   RECT " + sel + " x=" + r.getX() + " y=" + r.getY()
                            + " w=" + r.getWidth() + " h=" + r.getHeight()
                            + "  -> centre " + (r.getX() + r.getWidth() / 2) + "," + (r.getY() + r.getHeight() / 2));
                } catch (Exception stale) { /* skip */ }
            }
        }
    }

    private void census(AndroidDriver driver, MachineCreatePage page, String when) {
        int rows = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"machineSubsList_itemTile_.*\")")).size();
        int unchecked = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"machineSubsList_itemTile_.*\")"
                + ".childSelector(new UiSelector().className(\"android.widget.CheckBox\").checked(false))")).size();
        System.out.println("[SD] census (" + when + "): rows=" + rows + " unchecked=" + unchecked
                + " selected=" + page.countSelectedInSheet("Select Operators"));
    }

    private void state(AndroidDriver driver, MachineCreatePage page, String what) {
        System.out.println();
        System.out.println("[SD] ===== " + what + " =====");
        System.out.println("[SD] operator popup displayed : " + page.isOperatorSubscriptionPopupDisplayed());
        System.out.println("[SD] select sheet displayed   : " + page.isSelectOperatorsSheetDisplayed());
        System.out.println("[SD] visibleMessages          : " + page.visibleMessages());
        for (String sel : new String[]{
                "new UiSelector().resourceIdMatches(\"operatorPopup_.*\")",
                "new UiSelector().resourceId(\"operatorPopup_addBtn\")",
                "new UiSelector().description(\"Select Operators\")",
                "new UiSelector().description(\"Dismiss\")",
                "new UiSelector().resourceId(\"changeUnit_selectorBtn\")"}) {
            int n = driver.findElements(AppiumBy.androidUIAutomator(sel)).size();
            System.out.println("[SD]   " + n + "  <- " + sel);
        }
        for (WebElement e : driver.findElements(AppiumBy.xpath("//*"))) {
            try {
                String id = String.valueOf(e.getAttribute("resource-id"));
                String cd = String.valueOf(e.getAttribute("content-desc"));
                if ("null".equals(cd) && ("null".equals(id) || id.isEmpty())) continue;
                if (id.startsWith("com.android") || id.startsWith("android:")) continue;
                System.out.println("[SD]   " + e.getAttribute("class") + " | id=" + id
                        + " | desc=" + cd.replace(System.lineSeparator(), " / "));
            } catch (Exception stale) { /* skip */ }
        }
    }

    private void tap(AndroidDriver driver, int x, int y) {
        try {
            java.util.Map<String, Object> args = new java.util.HashMap<>();
            args.put("x", x);
            args.put("y", y);
            driver.executeScript("mobile: clickGesture", args);
            System.out.println("[SD] poked at " + x + "," + y);
        } catch (Exception e) {
            System.out.println("[SD] poke failed: " + e.getMessage());
        }
    }

    private void shoot(AndroidDriver driver, String name) {
        try {
            byte[] png = driver.getScreenshotAs(org.openqa.selenium.OutputType.BYTES);
            java.nio.file.Files.write(java.nio.file.Paths.get(
                    System.getProperty("java.io.tmpdir"), name + ".png"), png);
        } catch (Exception ignored) { /* best effort */ }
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
        System.out.println("[SD] login ok: " + login.isLoginSuccessful());
    }
}
