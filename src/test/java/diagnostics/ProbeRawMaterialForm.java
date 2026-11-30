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
 * The two things the screen dumps could not answer about Raw Materials.
 *
 *  1. The UOM dropdown: what opens, what the options are, and whether they carry ids.
 *  2. The View popup: its Name and Description nodes report no text and no content-desc in a
 *     plain dump, so either the values are not exposed at all — which would make "the view shows
 *     what was saved" unprovable — or the dump was taken before they arrived.
 *
 *   mvn -o test -Dtest=ProbeRawMaterialForm -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeRawMaterialForm {

    private static final Path OUT_DIR = Paths.get("target", "ids");

    @Test
    public void uomOptionsAndViewValues() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.createDirectories(OUT_DIR);
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Raw Materials");

            // ---- 1. the UOM dropdown ----
            tap(driver, byId("rawMaterialPage_addBtn"), "the Add button");
            waitFor(driver, "Add New Raw Material");
            tap(driver, byDesc("UOM *"), "the UOM dropdown");
            dump(driver, "rawmat-01-uom-open");
            System.out.println("[RM] after tapping UOM, these nodes are on screen:");
            print(driver, 40);

            // How far the options list scrolls: the dump cut off at "Meters".
            scrollSheet(driver);
            dump(driver, "rawmat-01b-uom-scrolled");
            System.out.println("[RM] after scrolling the options:");
            print(driver, 20);

            // ---- 2. what the View popup exposes ----
            // No system Back. The sheet's scrim covers the whole screen, so its centre lands ON
            // the sheet; the strip above it is the only part that dismisses anything.
            org.openqa.selenium.Dimension screen = driver.manage().window().getSize();
            new ActionHelper(driver).tapAtRealistic(screen.getWidth() / 2, (int) (screen.getHeight() * 0.12));
            System.out.println("[RM] dropdown dismissed: "
                    + !driver.getPageSource().contains("Kilo grams"));
            for (int attempt = 0; attempt < 3 && driver.getPageSource().contains("Add New Raw Material"); attempt++) {
                List<WebElement> close = driver.findElements(byId("popupTitle_close"));
                if (close.isEmpty()) {
                    break;
                }
                new ActionHelper(driver).tapElementRealistic(close.get(0));
            }
            System.out.println("[RM] back on the list: "
                    + driver.getPageSource().contains("All Raw Materials In The Unit"));
            WebElement row = driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiSelector().resourceIdMatches(\"rawMaterialCard_item_.*\")"));
            System.out.println("[RM] opening row: " + row.getAttribute("content-desc").replace("\n", " | "));
            new ActionHelper(driver).tapElementRealistic(row);
            waitFor(driver, "View Raw Material");
            dump(driver, "rawmat-02-view-values");
            for (String id : List.of("rawMaterialForm_nameField", "rawMaterialForm_descriptionField")) {
                for (WebElement node : driver.findElements(byId(id))) {
                    System.out.println("[RM] " + id
                            + " class=" + node.getAttribute("class")
                            + " enabled=" + node.getAttribute("enabled")
                            + " text=" + quote(node.getAttribute("text"))
                            + " desc=" + quote(node.getAttribute("content-desc"))
                            + " hint=" + quote(node.getAttribute("hint")));
                }
            }
            System.out.println("[RM] everything the View popup holds:");
            print(driver, 30);
        } finally {
            base.quitDriver();
        }
    }

    /** Drags the options list up, to see whether the sheet holds more UOMs than one screen. */
    private void scrollSheet(AndroidDriver driver) {
        org.openqa.selenium.Dimension screen = driver.manage().window().getSize();
        new ActionHelper(driver).dragFromTo(
                screen.getWidth() / 2, (int) (screen.getHeight() * 0.72),
                screen.getWidth() / 2, (int) (screen.getHeight() * 0.52));
    }

    private void print(AndroidDriver driver, int limit) {
        int shown = 0;
        for (String node : driver.getPageSource().split("<")) {
            if (!node.contains("content-desc") || node.contains("resource-id=\"com.android.systemui")) {
                continue;
            }
            String desc = between(node, "content-desc=\"", "\"");
            String rid  = between(node, "resource-id=\"", "\"");
            String hint = between(node, "hint=\"", "\"");
            if (desc.isEmpty() && rid.isEmpty() && hint.isEmpty()) {
                continue;
            }
            System.out.println("[RM]     id=" + rid.replaceAll(".*/", "")
                    + " desc=" + quote(desc) + " hint=" + quote(hint)
                    + " bounds=" + between(node, "bounds=\"", "\""));
            if (++shown >= limit) {
                return;
            }
        }
    }

    private String between(String s, String open, String close) {
        int a = s.indexOf(open);
        if (a < 0) return "";
        int b = s.indexOf(close, a + open.length());
        return b < 0 ? "" : s.substring(a + open.length(), b);
    }

    private String quote(String value) { return "\"" + (value == null ? "" : value.replace("\n", " | ")) + "\""; }

    private AppiumBy byId(String id) {
        return (AppiumBy) AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"" + id + "\")");
    }

    private AppiumBy byDesc(String desc) {
        return (AppiumBy) AppiumBy.androidUIAutomator("new UiSelector().description(\"" + desc + "\")");
    }

    private void tap(AndroidDriver driver, AppiumBy what, String label) {
        List<WebElement> found = driver.findElements(what);
        if (found.isEmpty()) {
            throw new IllegalStateException("No " + label + " on screen.");
        }
        new ActionHelper(driver).tapElementRealistic(found.get(0));
        System.out.println("[RM] tapped " + label);
    }

    private void waitFor(AndroidDriver driver, String title) {
        long deadline = System.currentTimeMillis() + 10_000;
        while (System.currentTimeMillis() < deadline) {
            if (driver.getPageSource().contains(title)) {
                System.out.println("[RM] \"" + title + "\" is on screen");
                return;
            }
        }
        System.out.println("[RM] \"" + title + "\" never appeared");
    }

    private void dump(AndroidDriver driver, String name) throws Exception {
        Path file = OUT_DIR.resolve(name + ".xml");
        Files.writeString(file, driver.getPageSource());
        System.out.println("[RM] wrote " + file.getFileName());
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) {
            System.out.println("[RM] already logged in");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[RM] login: " + login.isLoginSuccessful());
    }
}
