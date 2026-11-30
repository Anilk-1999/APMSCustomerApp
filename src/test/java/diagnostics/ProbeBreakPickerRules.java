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
 * Every open question about the Add Break time picker, answered in ONE device round.
 *
 * Guessing at this picker has cost several runs: whether a column that cannot be used renders
 * empty or merely refuses to move, which direction each column will travel, and whether the End
 * picker is clamped so that an end before the start cannot be chosen at all. Each guess was wrong
 * in a different way, so this measures all of it instead.
 *
 * For a LONG shift and then a SHORT one it reports, per column:
 *   - the value it shows (or none)
 *   - whether dragging it UP changes that value
 *   - whether dragging it DOWN changes that value
 *
 *   mvn -o test -Dtest=ProbeBreakPickerRules -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeBreakPickerRules {

    private static final int ROW_PX = 70;
    private static final String[] COLUMNS = {"Hour", "Minute", "Second"};

    @Test
    public void whatDoesTheBreakPickerAllow() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Shifts");

            probeWithShift(driver, "LONG SHIFT (end pushed on by 3 hours)", 3, 0);
            probeWithShift(driver, "SHORT SHIFT (end pushed on by 20 minutes)", 0, 20);
        } finally {
            base.quitDriver();
        }
    }

    // ═══════════════════════════════════════════════════════════

    private void probeWithShift(AndroidDriver driver, String title, int hourRows, int minuteRows) {
        System.out.println("[BP] ==================== " + title + " ====================");

        tap(driver, "shiftPage_addBtn", "the Add button");
        waitForDesc(driver, "Add New Shift");

        type(driver, "addNewShift_shiftNameField", "Probe_" + System.currentTimeMillis() % 100000);

        // Shift Start: accept the default. Shift End: push it on so the shift has a known span.
        tap(driver, "addNewShift_shiftStartField", "the Shift Start field");
        waitFor(driver, "addNewShift_saveTimeBtn");
        tap(driver, "addNewShift_saveTimeBtn", "the picker's Save");
        tap(driver, "addNewShift_shiftEndField", "the Shift End field");
        waitFor(driver, "addNewShift_saveTimeBtn");
        if (hourRows != 0)   dragShiftWheel(driver, "Hour", -hourRows * 52);
        if (minuteRows != 0) dragShiftWheel(driver, "Minute", -minuteRows * 52);
        tap(driver, "addNewShift_saveTimeBtn", "the picker's Save");

        System.out.println("[BP] shift start=" + attr(driver, "addNewShift_shiftStartField")
                + " end=" + attr(driver, "addNewShift_shiftEndField")
                + " duration=" + attr(driver, "addNewShift_shiftHoursField"));

        tap(driver, "addNewShift_addBreakBtn", "the Add Break +");
        waitFor(driver, "customAddBreak_breakNameField");
        type(driver, "customAddBreak_breakNameField", "ProbeBreak");

        System.out.println("[BP] --- BREAK START picker ---");
        tap(driver, "customAddBreak_breakStartField", "the Break Start field");
        waitFor(driver, "timeRangePicker_saveBtn");
        reportColumns(driver);
        tap(driver, "timeRangePicker_saveBtn", "the break picker's Save");
        String breakStart = attr(driver, "customAddBreak_breakStartField");
        System.out.println("[BP] break start saved as: " + breakStart);

        System.out.println("[BP] --- BREAK END picker (start is " + breakStart + ") ---");
        tap(driver, "customAddBreak_breakEndField", "the Break End field");
        waitFor(driver, "timeRangePicker_saveBtn");
        reportColumns(driver);
        tap(driver, "timeRangePicker_saveBtn", "the break picker's Save");
        System.out.println("[BP] break end saved as: " + attr(driver, "customAddBreak_breakEndField"));

        // Leave the form clean for the next pass.
        closeTopMost(driver);
        closeTopMost(driver);
        confirmExitIfAsked(driver);
    }

    /**
     * For each column: what it shows, and whether it will move up and/or down.
     *
     * Reads the whole page source once per look and parses it here. The first cut asked the
     * device for every short numeric node, three columns deep, twice per column — and the extra
     * tree scans crashed the UiAutomator2 instrumentation with "socket hang up" before the first
     * column was reported.
     */
    private void reportColumns(AndroidDriver driver) {
        for (String column : COLUMNS) {
            Integer start = valueIn(driver.getPageSource(), column);
            if (start == null) {
                System.out.println("[BP]   " + column + ": NO VALUE RENDERED");
                continue;
            }
            dragColumn(driver, column, -ROW_PX * 3);
            Integer afterUp = valueIn(driver.getPageSource(), column);
            boolean movedUp = afterUp != null && !afterUp.equals(start);

            Integer beforeDown = afterUp != null ? afterUp : start;
            dragColumn(driver, column, ROW_PX * 3);
            Integer afterDown = valueIn(driver.getPageSource(), column);
            boolean movedDown = afterDown != null && !afterDown.equals(beforeDown);

            System.out.println("[BP]   " + column + ": shows " + start
                    + " | up -> " + afterUp + (movedUp ? " (MOVES)" : " (STUCK)")
                    + " | down -> " + afterDown + (movedDown ? " (MOVES)" : " (STUCK)"));
        }
    }

    /** The number painted inside this column's own x-range, nearest its middle. */
    private Integer valueIn(String pageSource, String column) {
        int[] columnBox = boundsOf(pageSource, "timeRangePicker_" + column.toLowerCase() + "Spinner");
        if (columnBox == null) return null;
        int centreY = (columnBox[1] + columnBox[3]) / 2;
        Integer best = null;
        int bestDistance = Integer.MAX_VALUE;
        java.util.regex.Matcher node = java.util.regex.Pattern
                .compile("content-desc=\"([0-9]{1,2})\"[^>]*bounds=\"\\[(\\d+),(\\d+)\\]\\[(\\d+),(\\d+)\\]\"")
                .matcher(pageSource);
        while (node.find()) {
            int x1 = Integer.parseInt(node.group(2)), y1 = Integer.parseInt(node.group(3));
            int x2 = Integer.parseInt(node.group(4)), y2 = Integer.parseInt(node.group(5));
            int centreX = (x1 + x2) / 2;
            if (centreX < columnBox[0] || centreX > columnBox[2]) continue;
            int distance = Math.abs((y1 + y2) / 2 - centreY);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = Integer.valueOf(node.group(1));
            }
        }
        return best;
    }

    /** [x1,y1,x2,y2] of the node carrying this resource-id, or null. */
    private int[] boundsOf(String pageSource, String resourceId) {
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("resource-id=\"" + resourceId + "\"[^>]*bounds=\"\\[(\\d+),(\\d+)\\]\\[(\\d+),(\\d+)\\]\"")
                .matcher(pageSource);
        if (!m.find()) return null;
        return new int[] {Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)),
                          Integer.parseInt(m.group(3)), Integer.parseInt(m.group(4))};
    }

    private void dragColumn(AndroidDriver driver, String column, int deltaY) {
        WebElement spinner = first(driver, "timeRangePicker_" + column.toLowerCase() + "Spinner");
        if (spinner == null) return;
        Rectangle box = spinner.getRect();
        int x = box.getX() + box.getWidth() / 2;
        int y = box.getY() + box.getHeight() / 2;
        driver.executeScript("mobile: dragGesture", Map.of(
                "startX", x, "startY", y, "endX", x, "endY", y + deltaY, "speed", 400));
    }

    /** The Shift form's own wheel labels its columns separately, below the values. */
    private void dragShiftWheel(AndroidDriver driver, String label, int deltaY) {
        List<WebElement> found = driver.findElements(AppiumBy.accessibilityId(label));
        if (found.isEmpty()) return;
        Rectangle box = found.get(0).getRect();
        int x = box.getX() + box.getWidth() / 2;
        int y = box.getY() - 50;
        driver.executeScript("mobile: dragGesture", Map.of(
                "startX", x, "startY", y, "endX", x, "endY", y + deltaY, "speed", 400));
    }

    // ═══════════════════════════════════════════════════════════

    private void closeTopMost(AndroidDriver driver) {
        List<WebElement> closes = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceId(\"popupTitleShift_close\")"));
        WebElement lowest = null;
        for (WebElement c : closes) {
            if (lowest == null || c.getRect().getY() > lowest.getRect().getY()) lowest = c;
        }
        if (lowest != null) new ActionHelper(driver).tapElementRealistic(lowest);
    }

    private void confirmExitIfAsked(AndroidDriver driver) {
        List<WebElement> yes = driver.findElements(AppiumBy.accessibilityId("Yes, Exit"));
        if (!yes.isEmpty()) new ActionHelper(driver).tapElementRealistic(yes.get(0));
    }

    private WebElement first(AndroidDriver driver, String id) {
        List<WebElement> found = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceId(\"" + id + "\")"));
        return found.isEmpty() ? null : found.get(0);
    }

    private String attr(AndroidDriver driver, String id) {
        WebElement el = first(driver, id);
        return el == null ? "<absent>" : String.valueOf(el.getAttribute("text"));
    }

    private void type(AndroidDriver driver, String id, String text) {
        WebElement el = first(driver, id);
        if (el == null) throw new IllegalStateException("No field " + id);
        new ActionHelper(driver).tapElementRealistic(el);
        el.sendKeys(text);
        new utilities.KeyboardUtils(driver).dismissKeyboardWithoutBack();
    }

    private void tap(AndroidDriver driver, String id, String label) {
        WebElement el = first(driver, id);
        if (el == null) throw new IllegalStateException("No " + label + " on screen.");
        new ActionHelper(driver).tapElementRealistic(el);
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

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) return;
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[BP] login: " + login.isLoginSuccessful());
    }
}
