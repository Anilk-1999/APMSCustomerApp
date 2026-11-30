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
 * Captures the resource-ids of ALL FOUR machine subscription flows in one pass, on one freshly
 * created Production machine.
 *
 * The build renamed the Action Menus options and gave every control a real id, which broke all 79
 * subscription scenarios. Operator is already mapped (operatorPopup_* + the shared
 * machineSubsList_* sheet); this collects the same for User, Reason and Product Setup Type so the
 * page object can be pointed at ids in one edit instead of one device round-trip per flow.
 *
 *   mvn test -Dtest=InspectAllSubscriptions -Dudid=emulator-5554 -DdevicePin=1234
 */
public class InspectAllSubscriptions {

    private static final By ANY_ID = AppiumBy.xpath("//*[string-length(@resource-id)>0]");
    private static final By LABELLED = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\".+\")");
    private static final By SCRIM = AppiumBy.accessibilityId("Scrim");

    @Test
    public void dumpEverySubscription() throws Exception {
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
            System.out.println("[SUB] machine under test: " + name);

            for (String option : List.of("confBottomSheet_user",
                                         "confBottomSheet_reason",
                                         "confBottomSheet_productSetupType")) {
                System.out.println();
                System.out.println("[SUB] ================= " + option + " =================");
                if (!openOption(driver, page, name, option)) continue;

                System.out.println("[SUB] -- what opened --");
                printLabels(driver);
                printIds(driver);
                dump(driver, option + "-01");

                // The "+" control: whatever id ends in addBtn on this screen.
                WebElement add = firstIdEndingWith(driver, "addBtn");
                if (add == null) {
                    System.out.println("[SUB]   no *addBtn on this screen");
                } else {
                    System.out.println("[SUB] -- tapping " + add.getAttribute("resource-id") + " --");
                    clickInside(driver, add);
                    waitFor(driver, Locators.id("machineSubsList_submitBtn"), 12);
                    printIds(driver);
                    dump(driver, option + "-02-sheet");

                    List<WebElement> boxes = driver.findElements(
                            AppiumBy.className("android.widget.CheckBox"));
                    System.out.println("[SUB]   checkboxes: " + boxes.size());
                    if (!boxes.isEmpty()) {
                        try { boxes.get(0).click(); } catch (Exception stale) { /* reported below */ }
                    }
                    clickInside(driver, firstIdEndingWith(driver, "machineSubsList_submitBtn"));
                    waitFor(driver, ANY_ID, 8);
                    System.out.println("[SUB] -- after subscribing one --");
                    printIds(driver);
                    dump(driver, option + "-03-row");
                }
                leaveSubscription(driver, page);
            }
        } finally {
            base.quitDriver();
        }
    }

    /** Long-presses the machine and taps one Action Menus option. */
    private boolean openOption(AndroidDriver driver, MachineCreatePage page, String name, String optionId) {
        page.ensureModuleListReady();
        page.searchRecord(name);
        page.longPressRecord(name);
        if (!page.isActionMenusBottomSheetDisplayed()) {
            System.out.println("[SUB]   Action Menus did not open");
            return false;
        }
        // The sheet is scrollable and virtualizes: User and Shift only enter the tree once
        // scrolled into view, which is why an unscrolled look reported them missing.
        for (int swipe = 0; swipe < 6 && driver.findElements(Locators.id(optionId)).isEmpty(); swipe++) {
            scrollSheet(driver);
        }
        List<WebElement> option = driver.findElements(Locators.id(optionId));
        if (option.isEmpty()) {
            System.out.println("[SUB]   option absent even after scrolling. The sheet offered: "
                    + page.visibleActionMenuOptions());
            dismissSheet(driver);
            return false;
        }
        try { option.get(0).click(); } catch (Exception stale) {
            System.out.println("[SUB]   could not tap the option");
            return false;
        }
        waitFor(driver, ANY_ID, 12);
        return true;
    }

    /** Closes the popup or leaves the screen, then settles back on the list. */
    private void leaveSubscription(AndroidDriver driver, MachineCreatePage page) {
        for (By exit : List.of(Locators.id("popupTitle_close"),
                               Locators.id("common_backButton"),
                               AppiumBy.accessibilityId("Back"))) {
            List<WebElement> found = driver.findElements(exit);
            if (found.isEmpty()) continue;
            try { found.get(0).click(); } catch (Exception stale) { /* try the next */ }
            break;
        }
        List<WebElement> confirm = driver.findElements(AppiumBy.accessibilityId("Yes, Exit"));
        if (!confirm.isEmpty()) {
            try { confirm.get(0).click(); } catch (Exception stale) { /* best effort */ }
        }
        dismissSheet(driver);
        // Prove we are back on the list; otherwise the next option never gets its long-press.
        for (int attempt = 0; attempt < 3 && !onList(driver); attempt++) {
            List<WebElement> back = driver.findElements(Locators.id("common_backButton"));
            if (back.isEmpty()) break;
            try { back.get(0).click(); } catch (Exception stale) { /* retry */ }
            waitFor(driver, Locators.BOTTOM_BAR_ADD, 4);
        }
        if (!onList(driver)) {
            System.out.println("[SUB]   lost the list — restarting the app");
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

    private boolean onList(AndroidDriver driver) {
        return !driver.findElements(Locators.BOTTOM_BAR_ADD).isEmpty();
    }

    /** Drags the Action Menus sheet up so the options below the fold render. */
    private void scrollSheet(AndroidDriver driver) {
        Dimension size = driver.manage().window().getSize();
        int x = size.getWidth() / 2;
        driver.executeScript("mobile: dragGesture", Map.of(
                "startX", x, "startY", (int) (size.getHeight() * 0.80),
                "endX", x, "endY", (int) (size.getHeight() * 0.45),
                "speed", 900));
    }

    private void dismissSheet(AndroidDriver driver) {
        List<WebElement> scrim = driver.findElements(SCRIM);
        if (scrim.isEmpty()) return;
        try { scrim.get(0).click(); } catch (Exception stale) { /* best effort */ }
    }

    /** The app wraps each tappable control in an id'd View with a Button child. */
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
            } catch (Exception gone) { System.out.println("[SUB]   could not tap " + id); }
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
                System.out.printf("[SUB]   id=%-38s class=%-20s desc=%s%n", id,
                        String.valueOf(e.getAttribute("className"))
                                .replace("android.widget.", "w.").replace("android.view.", "v."),
                        str(e.getAttribute("content-desc")).replace(System.lineSeparator(), " / "));
            } catch (Exception stale) { /* skip */ }
        }
    }

    private void printLabels(AndroidDriver driver) {
        for (WebElement e : driver.findElements(LABELLED)) {
            try {
                String desc = e.getAttribute("content-desc");
                if (desc == null || desc.isBlank()) continue;
                if (desc.matches(".*(Wifi|Battery|Phone|notification|[0-9]{1,2}:[0-9]{2}).*")) continue;
                System.out.println("[SUB]   \"" + desc.replace(System.lineSeparator(), " / ")
                        + "\"  " + String.valueOf(e.getAttribute("className"))
                        .replace("android.widget.", "w.").replace("android.view.", "v."));
            } catch (Exception stale) { /* skip */ }
        }
    }

    private void dump(AndroidDriver driver, String tag) throws Exception {
        java.nio.file.Path out = java.nio.file.Paths.get("target", "ids", "sub-" + tag + ".xml");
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
        System.out.println("[SUB] login ok: " + login.isLoginSuccessful());
    }
}
