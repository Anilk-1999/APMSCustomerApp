package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;

import java.util.List;
import java.util.Map;

/**
 * Two open questions in one device round.
 *
 * 1. The Start/End time picker is a WHEEL. Scenarios currently open it and press Save, taking
 *    whatever time it happened to offer, so no scenario ever chooses a time. Driving a wheel
 *    needs its row height and direction, which can only be measured on the real widget.
 *
 * 2. "Sort by name ascending" left the list in an order that is not ascending by any collation
 *    (@#$..4148, @#$..9715, ##, 12345..). Either the Asc tap does not register, the Apply does
 *    not, or the app sorts on something other than the displayed name. This reads the order
 *    before and after, and whether the Asc control reports itself selected.
 *
 *   mvn -o test -Dtest=ProbeShiftWheelAndSort -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeShiftWheelAndSort {

    @Test
    public void probeWheelAndSort() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Shifts");

            probeSort(driver);
            probeWheel(driver);
        } finally {
            base.quitDriver();
        }
    }

    // ═══════════════════════════════════════════════════════════

    private void probeSort(AndroidDriver driver) {
        System.out.println("[WS] ===== SORT =====");
        System.out.println("[WS] order BEFORE any sort: " + rowNames(driver));

        tap(driver, "shiftPage_sortBtn", "the Sort button");
        waitFor(driver, "shiftSort_applyBtn");

        System.out.println("[WS] --- sort rows as published ---");
        for (WebElement el : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"sortWidget_.*\")"))) {
            System.out.println("[WS]    id=" + el.getAttribute("resource-id")
                    + " desc=\"" + el.getAttribute("content-desc") + "\""
                    + " selected=" + el.getAttribute("selected")
                    + " checked=" + el.getAttribute("checked")
                    + " clickable=" + el.getAttribute("clickable")
                    + " bounds=" + el.getRect());
        }

        // Try the field row FIRST, then the direction — the earlier attempt tapped only Asc and
        // the list did not move, so the control may need the sort field chosen before it counts.
        tap(driver, "sortWidget_option_shift_name", "the Name sort option");
        tap(driver, "sortWidget_ascBtn_shift_name", "Name / Asc");
        System.out.println("[WS] after tapping Asc:");
        for (WebElement el : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"sortWidget_(asc|desc)Btn_shift_name\")"))) {
            System.out.println("[WS]    id=" + el.getAttribute("resource-id")
                    + " selected=" + el.getAttribute("selected")
                    + " checked=" + el.getAttribute("checked"));
        }

        tap(driver, "shiftSort_applyBtn", "Apply");
        sleepForRepaint(driver);
        System.out.println("[WS] order AFTER name/asc: " + rowNames(driver));

        // Desc is the decisive test: if the control works at all, this must reverse the list.
        tap(driver, "shiftPage_sortBtn", "the Sort button");
        waitFor(driver, "shiftSort_applyBtn");
        tap(driver, "sortWidget_option_shift_name", "the Name sort option");
        tap(driver, "sortWidget_descBtn_shift_name", "Name / Desc");
        tap(driver, "shiftSort_applyBtn", "Apply");
        sleepForRepaint(driver);
        System.out.println("[WS] order AFTER name/desc: " + rowNames(driver));

        // And Id/Desc, in case only the name field is ignored.
        tap(driver, "shiftPage_sortBtn", "the Sort button");
        waitFor(driver, "shiftSort_applyBtn");
        tap(driver, "sortWidget_option_shift_gid", "the Id sort option");
        tap(driver, "sortWidget_descBtn_shift_gid", "Id / Desc");
        tap(driver, "shiftSort_applyBtn", "Apply");
        sleepForRepaint(driver);
        System.out.println("[WS] order AFTER id/desc: " + rowIds(driver));
    }

    /** The "#SHA..." id on each rendered row — the first line of its content-desc. */
    private String rowIds(AndroidDriver driver) {
        StringBuilder sb = new StringBuilder("[");
        for (WebElement row : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"shiftWidget_shiftCard_[^_]+\")"))) {
            try {
                sb.append(String.valueOf(row.getAttribute("content-desc")).split("\n")[0].trim())
                  .append(", ");
            } catch (Exception stale) { /* next */ }
        }
        return sb.append("]").toString();
    }

    // ═══════════════════════════════════════════════════════════

    private void probeWheel(AndroidDriver driver) {
        System.out.println("[WS] ===== TIME WHEEL =====");
        tap(driver, "shiftPage_addBtn", "the Add button");
        waitForDesc(driver, "Add New Shift");
        tap(driver, "addNewShift_shiftStartField", "the Shift Start field");
        waitFor(driver, "addNewShift_saveTimeBtn");

        System.out.println("[WS] picker nodes with bounds:");
        Rectangle hourColumn = null;
        for (String node : driver.getPageSource().split("<")) {
            String desc = between(node, "content-desc=\"", "\"");
            String rid = between(node, "resource-id=\"", "\"");
            String bounds = between(node, "bounds=\"", "\"");
            if (desc.isEmpty() && rid.isEmpty()) continue;
            if (rid.startsWith("com.android.systemui")) continue;
            System.out.println("[WS]    id=" + rid + " desc=\"" + desc + "\" bounds=" + bounds);
        }

        System.out.println("[WS] values before the drag: " + wheelValues(driver));

        // Drag the HOUR column downward by roughly one row and see how far one row is.
        List<WebElement> hourLabel = driver.findElements(AppiumBy.accessibilityId("Hour"));
        if (hourLabel.isEmpty()) {
            System.out.println("[WS] no 'Hour' label — cannot locate the hour column");
            return;
        }
        Rectangle label = hourLabel.get(0).getRect();
        int x = label.getX() + label.getWidth() / 2;
        // The values sit ABOVE their label; drag within that band.
        int yCentre = label.getY() - 50;
        for (int step : new int[] {40, 70, 100}) {
            driver.executeScript("mobile: dragGesture", Map.of(
                    "startX", x, "startY", yCentre,
                    "endX", x, "endY", yCentre + step, "speed", 800));
            System.out.println("[WS] after dragging the hour column +" + step + "px: "
                    + wheelValues(driver));
        }
    }

    /** Whatever short numeric strings the picker is showing — the wheel's current values. */
    private String wheelValues(AndroidDriver driver) {
        StringBuilder sb = new StringBuilder();
        // [0-9] rather than \d: the backslashes have to survive Java AND the UiSelector parser,
        // and the previous double-escaped form matched nothing at all.
        for (WebElement el : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionMatches(\"[0-9]{1,2}\")"))) {
            try {
                sb.append(el.getAttribute("content-desc")).append("@")
                  .append(el.getRect().getY()).append(" ");
            } catch (Exception stale) { /* next */ }
        }
        return sb.length() == 0 ? "<none>" : sb.toString().trim();
    }

    private String rowNames(AndroidDriver driver) {
        StringBuilder sb = new StringBuilder("[");
        for (WebElement row : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"shiftWidget_shiftCard_[^_]+\")"))) {
            try {
                String[] lines = String.valueOf(row.getAttribute("content-desc")).split("\n");
                if (lines.length >= 2) sb.append(lines[1].trim()).append(", ");
            } catch (Exception stale) { /* next */ }
        }
        return sb.append("]").toString();
    }

    // ═══════════════════════════════════════════════════════════

    private void sleepForRepaint(AndroidDriver driver) {
        new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(10))
                .until(d -> d.findElements(AppiumBy.androidUIAutomator(
                        "new UiSelector().resourceId(\"shiftSort_applyBtn\")")).isEmpty());
    }

    private void waitFor(AndroidDriver driver, String id) {
        new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(15))
                .until(d -> !d.findElements(AppiumBy.androidUIAutomator(
                        "new UiSelector().resourceId(\"" + id + "\")")).isEmpty());
    }

    private void waitForDesc(AndroidDriver driver, String desc) {
        new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(15))
                .until(d -> !d.findElements(AppiumBy.androidUIAutomator(
                        "new UiSelector().descriptionContains(\"" + desc + "\")")).isEmpty());
    }

    private String between(String s, String open, String close) {
        int a = s.indexOf(open);
        if (a < 0) return "";
        int b = s.indexOf(close, a + open.length());
        return b < 0 ? "" : s.substring(a + open.length(), b);
    }

    private void tap(AndroidDriver driver, String id, String label) {
        List<WebElement> found = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceId(\"" + id + "\")"));
        if (found.isEmpty()) throw new IllegalStateException("No " + label + " on screen.");
        new ActionHelper(driver).tapElementRealistic(found.get(0));
        System.out.println("[WS] tapped " + label);
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) {
            System.out.println("[WS] already logged in");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[WS] login: " + login.isLoginSuccessful());
    }
}
