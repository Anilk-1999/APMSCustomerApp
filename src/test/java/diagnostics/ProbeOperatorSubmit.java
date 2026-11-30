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
 * Shows what the tree holds the instant the Operator Subscription popup is submitted.
 *
 * "popup did not close after Submit" survives every signal tried so far — the popup's own ids,
 * and the list header's unit selector as a positive signal. Every step AFTER that assertion
 * passes on the list screen, so the save works and the popup does go; the tree simply does not
 * say so. Rather than invent a third signal, print what IS there at that moment.
 *
 *   mvn test -Dtest=ProbeOperatorSubmit -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeOperatorSubmit {

    @Test
    public void whatIsThereAfterSubmit() throws Exception {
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
            System.out.println("[OP] created " + name);

            page.searchRecord(name);
            page.longPressRecord(name);
            System.out.println("[OP] action menus: " + page.isActionMenusBottomSheetDisplayed());
            page.clickOperatorSubscriptionOption();
            System.out.println("[OP] popup: " + page.isOperatorSubscriptionPopupDisplayed());

            // Submit's height BEFORE any operator row exists. Adding a row pushes Submit DOWN,
            // so if this reading matches the one taken afterwards the bounds are simply stale
            // from the pre-insert layout — which is exactly the 229 px the taps are missing by.
            for (WebElement e : driver.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().resourceId(\"operatorPopup_submitBtn\")"))) {
                System.out.println("[OP] Submit y BEFORE adding an operator = " + e.getRect().getY());
            }
            for (WebElement e : driver.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().description(\"Dismiss\")"))) {
                org.openqa.selenium.Rectangle r = e.getRect();
                System.out.println("[OP] Dismiss/scrim box y=" + r.getY() + " h=" + r.getHeight()
                        + " x=" + r.getX() + " w=" + r.getWidth());
            }

            page.clickOperatorSubAddButton();
            System.out.println("[OP] select sheet: " + page.isSelectOperatorsSheetDisplayed());
            page.selectOneOperator();
            page.clickSelectOperatorsSubmit();
            System.out.println("[OP] subscribed count: " + page.countSubscribedOperators());

            dump(driver, "BEFORE THE POPUP SUBMIT");
            shoot(driver, "op-popup-open");

            // Is every node in the popup reported at the wrong height, or only Submit? That
            // decides the shape of the fix: a whole-popup offset can be measured once from any
            // node, a Submit-only one cannot.
            for (String sel : new String[]{
                    "new UiSelector().resourceId(\"popupTitle_close\")",
                    "new UiSelector().resourceId(\"operatorPopup_addBtn\")",
                    "new UiSelector().description(\"Operator Subscription\")",
                    "new UiSelector().descriptionStartsWith(\"#OPA\")",
                    "new UiSelector().resourceIdMatches(\"operatorPopup_removeBtn_.*\")",
                    "new UiSelector().resourceId(\"operatorPopup_submitBtn\")"}) {
                for (WebElement e : driver.findElements(AppiumBy.androidUIAutomator(sel))) {
                    try {
                        org.openqa.selenium.Rectangle r = e.getRect();
                        System.out.println("[OP] RECT " + sel
                                + "  y=" + r.getY() + " h=" + r.getHeight() + " x=" + r.getX());
                    } catch (Exception stale) { /* skip */ }
                }
            }

            // What does the driver think the Submit button's box is? The screenshot puts the blue
            // bar at roughly y=975..1040 on this 720x1600 screen. If the tree reports something
            // else, the tap is landing on a stale layout — which is the same semantics staleness
            // this app shows everywhere else, and it would explain a Submit that never fires.
            for (String sel : new String[]{
                    "new UiSelector().resourceId(\"operatorPopup_submitBtn\")",
                    "new UiSelector().resourceId(\"operatorPopup_submitBtn\").childSelector(new UiSelector().className(\"android.widget.Button\"))",
                    "new UiSelector().className(\"android.widget.Button\").description(\"Submit\")"}) {
                java.util.List<WebElement> found = driver.findElements(AppiumBy.androidUIAutomator(sel));
                System.out.println("[OP] " + sel);
                for (WebElement e : found) {
                    try {
                        org.openqa.selenium.Rectangle r = e.getRect();
                        System.out.println("[OP]      x=" + r.getX() + " y=" + r.getY()
                                + " w=" + r.getWidth() + " h=" + r.getHeight()
                                + " enabled=" + e.getAttribute("enabled")
                                + " clickable=" + e.getAttribute("clickable")
                                + " displayed=" + e.isDisplayed());
                    } catch (Exception stale) { System.out.println("[OP]      <stale>"); }
                }
                if (found.isEmpty()) System.out.println("[OP]      (none)");
            }

            // Every node in the popup is reported exactly 229 px above where it is painted, so
            // this is a whole-WINDOW offset, not a Submit-specific bug. Appium is asked for
            // enableMultiWindows, which merges the dialog's own window into the tree — the
            // suspicion is that it does not translate that window's origin. Turn it off and
            // measure again.
            try {
                driver.setSetting("enableMultiWindows", false);
                for (WebElement e : driver.findElements(AppiumBy.androidUIAutomator(
                        "new UiSelector().className(\"android.widget.Button\").description(\"Submit\")"))) {
                    org.openqa.selenium.Rectangle r = e.getRect();
                    System.out.println("[OP] multiWindows OFF -> Submit y=" + r.getY()
                            + " h=" + r.getHeight() + " (centre " + (r.getY() + r.getHeight() / 2) + ")");
                }
                System.out.println("[OP] popup still found with multiWindows OFF: "
                        + !driver.findElements(AppiumBy.androidUIAutomator(
                            "new UiSelector().resourceId(\"operatorPopup_submitBtn\")")).isEmpty());
            } catch (Exception e) {
                System.out.println("[OP] setSetting failed: " + e.getClass().getSimpleName());
            }

            // Try the plain element click first — UiAutomator2 resolves the target itself.
            java.util.List<WebElement> submit = driver.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().className(\"android.widget.Button\").description(\"Submit\")"));
            // elementId-anchored clickGesture: Appium resolves the target on the server from the
            // live node, instead of us computing a point from bounds we have already proved wrong.
            java.util.List<WebElement> byId = driver.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().resourceId(\"operatorPopup_submitBtn\").childSelector(new UiSelector().className(\"android.widget.Button\"))"));
            if (!byId.isEmpty()) {
                new utilities.ActionHelper(driver).clickGestureElement(byId.get(0));
                System.out.println("[OP] clickGestureElement on the Submit button");
                Thread.sleep(2000);
                System.out.println("[OP] popup gone after elementId click? "
                        + driver.findElements(AppiumBy.androidUIAutomator(
                            "new UiSelector().resourceId(\"operatorPopup_submitBtn\")")).isEmpty());
            }

            if (!submit.isEmpty()) {
                // A realistic tap: press, brief hold, release. The app sends NO request at all on
                // an instant click (checked in logcat: only GETs, never a POST to mc-operator-sub),
                // which is the same Flutter GestureDetector behaviour already seen on the Reason
                // subscription rows and the User view records.
                new utilities.ActionHelper(driver).tapElementRealistic(submit.get(0));
                System.out.println("[OP] tapped Submit REALISTICALLY");
            }
            Thread.sleep(1500);
            dump(driver, "AFTER THE REALISTIC TAP");

            // Neither an instant click nor a realistic tap makes the app send anything. Tap the
            // point the SCREENSHOT shows the blue Submit bar at, to separate "the gesture is
            // landing somewhere else" from "the button genuinely does nothing".
            org.openqa.selenium.Dimension size = driver.manage().window().getSize();
            int x = size.getWidth() / 2;
            int y = (int) (size.getHeight() * 0.63);      // ~1007 of 1600 in the screenshot
            System.out.println("[OP] tapping the painted Submit bar at " + x + "," + y);
            new utilities.ActionHelper(driver).tapAtRealistic(x, y);
            Thread.sleep(2000);
            dump(driver, "AFTER TAPPING THE PAINTED BAR");
            shoot(driver, "op-after-painted-tap");
        } finally {
            base.quitDriver();
        }
    }

    private void dump(AndroidDriver driver, String what) {
        System.out.println();
        System.out.println("[OP] ===== " + what + " =====");
        for (WebElement e : driver.findElements(AppiumBy.xpath("//*"))) {
            try {
                String id = String.valueOf(e.getAttribute("resource-id"));
                String cd = String.valueOf(e.getAttribute("content-desc"));
                if ("null".equals(cd) && "null".equals(id)) continue;
                if (id.startsWith("com.android") || id.startsWith("android:")
                        || id.startsWith("com.google.android.inputmethod")) continue;
                if ("null".equals(cd) && id.isEmpty()) continue;
                System.out.println("[OP]   " + e.getAttribute("class") + " | id=" + id
                        + " | desc=" + cd.replace(System.lineSeparator(), " / "));
            } catch (Exception stale) { /* skip */ }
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
        System.out.println("[OP] login ok: " + login.isLoginSuccessful());
    }
}
