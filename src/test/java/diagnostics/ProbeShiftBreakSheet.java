package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * The Add Break sheet and the break row it leaves behind.
 *
 * {@link ProbeShiftExtras} proved the "+" is refused until Shift Start and Shift End are set
 * ("Start and End Time must be set before adding breaks."), so the sheet was never reached. This
 * sets both times from the picker first, then opens the sheet, fills it, saves it, and dumps the
 * row that appears under Shift Breaks — the last Shift screens still matched by hint.
 *
 *   mvn -o test -Dtest=ProbeShiftBreakSheet -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeShiftBreakSheet {

    private static final Path OUT_DIR = Paths.get("target", "ids");

    @Test
    public void whatDoesTheBreakSheetHold() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.createDirectories(OUT_DIR);
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Shifts");

            tap(driver, "shiftPage_addBtn", "the Add button");
            waitForDesc(driver, "Add New Shift");

            setTime(driver, "addNewShift_shiftStartField", "Shift Start");
            setTime(driver, "addNewShift_shiftEndField", "Shift End");
            System.out.println("[BS] after both times — start=\""
                    + attr(driver, "addNewShift_shiftStartField")
                    + "\" end=\"" + attr(driver, "addNewShift_shiftEndField")
                    + "\" duration=\"" + attr(driver, "addNewShift_shiftHoursField")
                    + "\" work=\"" + attr(driver, "addNewShift_workHoursField") + "\"");

            tap(driver, "addNewShift_addBreakBtn", "the Add Break +");
            dump(driver, "shifts-break-sheet-open");
            System.out.println("[BS] ===== Add Break sheet =====");
            print(driver);

            fillBreak(driver);
            dump(driver, "shifts-break-row");
            System.out.println("[BS] ===== the form with one break on it =====");
            print(driver);
        } finally {
            base.quitDriver();
        }
    }

    // ═══════════════════════════════════════════════════════════

    /** Opens the picker on a time field and accepts whatever it offers, via its Save id. */
    private void setTime(AndroidDriver driver, String fieldId, String label) {
        tap(driver, fieldId, "the " + label + " field");
        waitForDesc(driver, "Time");
        tap(driver, "addNewShift_saveTimeBtn", "the picker's Save");
        System.out.println("[BS] " + label + " now reads \"" + attr(driver, fieldId) + "\"");
    }

    /**
     * Fills the sheet the way a scenario would and saves it. Everything here is still matched by
     * hint and caption on purpose — that is what this probe exists to replace.
     */
    private void fillBreak(AndroidDriver driver) throws Exception {
        List<WebElement> name = driver.findElements(
                AppiumBy.xpath("//android.widget.EditText[starts-with(@hint,'Break Name')]"));
        if (name.isEmpty()) {
            System.out.println("[BS] no Break Name field — the sheet did not open");
            return;
        }
        name.get(0).sendKeys("Probe Break");

        for (String hint : List.of("Break Start", "Break End")) {
            List<WebElement> field = driver.findElements(
                    AppiumBy.xpath("//*[starts-with(@hint,'" + hint + "')]"));
            if (field.isEmpty()) {
                System.out.println("[BS] no " + hint + " field on the sheet");
                return;
            }
            new ActionHelper(driver).tapElementRealistic(field.get(0));
            waitForDesc(driver, "Time");
            dump(driver, "shifts-break-time-picker");
            tap(driver, "addNewShift_saveTimeBtn", "the break picker's Save");
        }

        List<WebElement> save = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionMatches(\"(?i)save|add|submit\")"));
        if (save.isEmpty()) {
            System.out.println("[BS] the sheet carries no Save/Add/Submit caption");
            return;
        }
        System.out.println("[BS] saving the break with \"" + save.get(0).getAttribute("content-desc") + "\"");
        new ActionHelper(driver).tapElementRealistic(save.get(0));
    }

    // ═══════════════════════════════════════════════════════════

    private String attr(AndroidDriver driver, String id) {
        List<WebElement> found = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceId(\"" + id + "\")"));
        return found.isEmpty() ? "<absent>" : String.valueOf(found.get(0).getAttribute("text"));
    }

    private void waitForDesc(AndroidDriver driver, String desc) {
        new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(15))
                .until(d -> !d.findElements(AppiumBy.androidUIAutomator(
                        "new UiSelector().descriptionContains(\"" + desc + "\")")).isEmpty());
    }

    private void print(AndroidDriver driver) {
        for (String node : driver.getPageSource().split("<")) {
            String rid = between(node, "resource-id=\"", "\"");
            if (rid.startsWith("com.android.systemui") || rid.startsWith("android:id/")) {
                continue;
            }
            String desc = between(node, "content-desc=\"", "\"");
            String hint = between(node, "hint=\"", "\"");
            String text = between(node, "text=\"", "\"");
            if (rid.isEmpty() && desc.isEmpty() && text.isEmpty()
                    && (hint.isEmpty() || "false".equals(hint))) {
                continue;
            }
            System.out.println("[BS]     id=" + rid
                    + " | hint=" + ("false".equals(hint) ? "" : hint)
                    + " | text=" + text
                    + " | desc=\"" + desc.replace("\n", " / ") + "\""
                    + " | " + between(node, "class=\"", "\"")
                    + " " + between(node, "bounds=\"", "\""));
        }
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
        if (found.isEmpty()) {
            throw new IllegalStateException("No " + label + " on screen.");
        }
        new ActionHelper(driver).tapElementRealistic(found.get(0));
        System.out.println("[BS] tapped " + label);
    }

    private void dump(AndroidDriver driver, String name) throws Exception {
        Path file = OUT_DIR.resolve(name + ".xml");
        Files.writeString(file, driver.getPageSource());
        System.out.println("[BS] wrote " + file.getFileName());
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) {
            System.out.println("[BS] already logged in");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[BS] login: " + login.isLoginSuccessful());
    }
}
