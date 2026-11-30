package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.Dimension;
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
 * The four Shift screens InspectModuleIds cannot reach: Sort, Filter, the time picker and the
 * Add Break sheet.
 *
 * v1.0.21 gave the Shifts list and the Add/Edit/View popups real ids. These four are opened from
 * inside those screens, so the dump tool never sees them, and the suite still matches every one
 * of them by caption or by hint.
 *
 *   mvn -o test -Dtest=ProbeShiftExtras -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeShiftExtras {

    private static final Path OUT_DIR = Paths.get("target", "ids");

    @Test
    public void whatDoTheShiftExtrasHold() throws Exception {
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

            probePopup(driver, "Sort", "shiftPage_sortBtn");
            probePopup(driver, "Filter", "shiftPage_filterBtn");
            probeTimePickerAndBreakSheet(driver);
        } finally {
            base.quitDriver();
        }
    }

    // ═══════════════════════════════════════════════════════════

    private void probePopup(AndroidDriver driver, String kind, String buttonId) throws Exception {
        tap(driver, buttonId, "the " + kind + " button");
        dump(driver, "shifts-" + kind.toLowerCase() + "-open");
        System.out.println("[SX] ===== " + kind + " popup =====");
        print(driver);

        System.out.println("[SX] --- chips carrying filterWidget_filterChip_* ---");
        for (WebElement chip : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"filterWidget_filterChip_.*\")"))) {
            System.out.println("[SX]     chip desc=\"" + chip.getAttribute("content-desc")
                    + "\" selected=" + chip.getAttribute("selected")
                    + " checked=" + chip.getAttribute("checked"));
        }
        close(driver, kind);
    }

    private void probeTimePickerAndBreakSheet(AndroidDriver driver) throws Exception {
        tap(driver, "shiftPage_addBtn", "the Add button");
        waitFor(driver, "Add New Shift");

        tap(driver, "addNewShift_shiftStartField", "the Shift Start field");
        dump(driver, "shifts-time-picker-open");
        System.out.println("[SX] ===== Shift Start time picker =====");
        print(driver);
        close(driver, "time picker");

        tap(driver, "addNewShift_addBreakBtn", "the Add Break +");
        dump(driver, "shifts-add-break-sheet");
        System.out.println("[SX] ===== Add Break sheet =====");
        print(driver);

        System.out.println("[SX] Add Break sheet still open after the dump: "
                + driver.getPageSource().contains("Break Name"));
    }

    // ═══════════════════════════════════════════════════════════

    /** Tries every close id this app uses, then the scrim strip above the sheet. */
    private void close(AndroidDriver driver, String what) {
        for (String id : List.of("popupTitleShift_close", "popupTitle_close",
                                 "popupTitleMain_close", "bottomSheet_close")) {
            List<WebElement> close = driver.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().resourceId(\"" + id + "\")"));
            if (!close.isEmpty()) {
                new ActionHelper(driver).tapElementRealistic(close.get(0));
                System.out.println("[SX] " + what + " closed by " + id);
                return;
            }
        }
        Dimension screen = driver.manage().window().getSize();
        new ActionHelper(driver).tapAtRealistic(screen.getWidth() / 2,
                (int) (screen.getHeight() * 0.12));
        System.out.println("[SX] " + what + " closed by a tap above it");
    }

    private void waitFor(AndroidDriver driver, String desc) {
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
            System.out.println("[SX]     id=" + rid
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
        System.out.println("[SX] tapped " + label);
    }

    private void dump(AndroidDriver driver, String name) throws Exception {
        Path file = OUT_DIR.resolve(name + ".xml");
        Files.writeString(file, driver.getPageSource());
        System.out.println("[SX] wrote " + file.getFileName());
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) {
            System.out.println("[SX] already logged in");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[SX] login: " + login.isLoginSuccessful());
    }
}
