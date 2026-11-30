package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.operators.OperatorMachineSubscriptionPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.Locators;

import java.time.Duration;
import java.util.List;

/**
 * Captures the ids of an Operator's Machine Subscription popup on the current build: empty, with the
 * Select Machines sheet open, and with one machine added (closed without saving).
 *
 * Build 1.0.21 moved the popup's "+" and Submit out of the title View, so every locator scoped under
 * "Machine Subscription" found nothing (18 scenarios, 2026-10-28). The page source of those failures
 * shows operatorMcPopup_addBtn and operatorMcPopup_submitBtn; this collects the row ids as well.
 *
 *   mvn -o test -Dtest=InspectOperatorMachineSubscription -Dudid=emulator-5554 -DdevicePin=1234
 */
public class InspectOperatorMachineSubscription {

    private static final By ANY_ID = AppiumBy.xpath("//*[string-length(@resource-id)>0]");
    private static final By LABELLED = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\".+\")");

    @Test
    public void dumpOperatorMachineSubscription() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Operators");

            OperatorMachineSubscriptionPage page = new OperatorMachineSubscriptionPage(driver);
            String name = page.createOperatorAndReturnName();
            System.out.println("[OPMC] operator under test: " + name);
            page.searchRecord(name);
            page.longPressRecord(name);
            page.clickMachineSubscriptionOption();
            System.out.println("[OPMC] popup body rendered: "
                    + waitFor(driver, Locators.idMatching("operatorMcPopup_.*"), 15));
            report(driver, "opmc-01-empty");

            tap(driver, Locators.id("operatorMcPopup_addBtn"), "the popup's +");
            // 1.0.21 renamed this sheet from machineSubsList_* to operatorSubsSheet_*.
            System.out.println("[OPMC] sheet open: "
                    + waitFor(driver, Locators.id("operatorSubsSheet_submitBtn"), 12));
            report(driver, "opmc-02-sheet");

            List<WebElement> boxes = driver.findElements(Locators.idMatching("operatorSubsSheet_machineCheckbox_.*"));
            System.out.println("[OPMC] checkboxes: " + boxes.size());
            // Three machines, so the delete check below runs on a popup that grew.
            for (int i = 0; i < Math.min(3, boxes.size()); i++) {
                driver.findElements(Locators.idMatching("operatorSubsSheet_machineCheckbox_.*")).get(i).click();
            }
            report(driver, "opmc-02b-sheet-ticked");
            tap(driver, Locators.id("operatorSubsSheet_submitBtn"), "the sheet's Submit");
            System.out.println("[OPMC] sheet gone: "
                    + waitForAbsence(driver, Locators.id("operatorSubsSheet_submitBtn"), 8));
            waitFor(driver, Locators.idMatching("operatorMcPopup_.*"), 8);
            report(driver, "opmc-03-one-machine");

            // Delete: the trash icons found by colour, then each way of tapping the first one.
            utilities.ActionHelper look = new utilities.ActionHelper(driver);
            By rows = Locators.idMatching("operatorMcPopup_removeBtn_.*");
            List<org.openqa.selenium.Point> trash = look.findPaintedIcons(new int[]{239, 154, 154}, 0.75);
            System.out.println("[OPMC] rows=" + driver.findElements(rows).size() + " painted trash icons: " + trash);
            for (WebElement r : driver.findElements(rows)) System.out.println("[OPMC]   reported " + r.getAttribute("resource-id") + " " + r.getRect().getY() + ".." + (r.getRect().getY() + r.getRect().getHeight()));
            if (!trash.isEmpty()) {
                org.openqa.selenium.Point p = trash.get(0);
                int before = driver.findElements(rows).size();
                look.tapAt(p.getX(), p.getY());
                Thread.sleep(2500);   // probe only
                System.out.println("[OPMC] clickGesture at " + p + ": rows " + before + " -> " + driver.findElements(rows).size());
                report(driver, "opmc-03b-after-delete-tap");
                if (driver.findElements(rows).size() == before) {
                    look.tapAtRealistic(p.getX(), p.getY());
                    Thread.sleep(2500);   // probe only
                    System.out.println("[OPMC] realistic tap at " + p + ": rows " + before + " -> " + driver.findElements(rows).size());
                    report(driver, "opmc-03c-after-realistic");
                }
            }

            // Save it (a test operator). A plain click() on Submit changed nothing for 10 s and sent no API
            // call, so try each way of tapping until one closes the popup.
            By submit = Locators.id("operatorMcPopup_submitBtn");
            By popupIds = Locators.idMatching("operatorMcPopup_.*");
            utilities.ActionHelper actions = new utilities.ActionHelper(driver);
            // 2026-10-28: the four box-derived ways all missed (the dialog reports pre-resize bounds); the
            // painted navy bar is what the page object taps now.
            String[] ways = {"click()", "realistic press-hold-release", "mobile: clickGesture", "adb input tap",
                             "painted action bar"};
            for (String way : ways) {
                List<WebElement> found = driver.findElements(submit);
                if (found.isEmpty()) { System.out.println("[OPMC] Submit gone before trying " + way); break; }
                WebElement button = found.get(0);
                org.openqa.selenium.Rectangle r = button.getRect();
                switch (way) {
                    case "click()" -> button.click();
                    case "realistic press-hold-release" -> actions.tapElementRealistic(button);
                    case "mobile: clickGesture" -> actions.clickGestureElement(button);
                    case "painted action bar" -> {
                        org.openqa.selenium.Point painted = actions.findPaintedActionBar();
                        System.out.println("[OPMC] painted action bar at " + painted + ", reported Submit box " + r.getY()
                                + ".." + (r.getY() + r.getHeight()));
                        actions.tapAt(painted.getX(), painted.getY());
                    }
                    default -> driver.executeScript("mobile: shell", java.util.Map.of("command", "input",
                            "args", List.of("tap", String.valueOf(r.getX() + r.getWidth() / 2),
                                    String.valueOf(r.getY() + r.getHeight() / 2))));
                }
                boolean closed = waitForAbsence(driver, popupIds, 6);
                StringBuilder labels = new StringBuilder();
                for (WebElement e : driver.findElements(LABELLED)) {
                    try {
                        String d = str(e.getAttribute("content-desc")).replace("\n", " / ");
                        if (!d.matches("(?s).*(Wifi|Battery|Phone|notification|[0-9]{1,2}:[0-9]{2}).*")) labels.append(" | ").append(d);
                    } catch (Exception stale) { /* skip */ }
                }
                System.out.println("[OPMC] Submit by " + way + " at " + r + ": popup closed=" + closed + labels);
                if (closed) break;
            }
            report(driver, "opmc-04-after-submit");

            // Reopen with the machines saved: the suite's delete missed only on a popup that opened with rows.
            page.longPressRecord(name);
            page.clickMachineSubscriptionOption();
            System.out.println("[OPMC] reopened, rows rendered: " + waitFor(driver, rows, 15));
            for (int look2 = 0; look2 < 4; look2++) {
                System.out.println("[OPMC] reopened +" + look2 + "s painted trash icons: "
                        + look.findPaintedIcons(new int[]{239, 154, 154}, 0.75));
                Thread.sleep(1000);   // probe only: does the paint still move?
            }
            for (WebElement r : driver.findElements(rows)) System.out.println("[OPMC]   reported " + r.getAttribute("resource-id") + " " + r.getRect().getY() + ".." + (r.getRect().getY() + r.getRect().getHeight()));
            report(driver, "opmc-05-reopened");
            List<org.openqa.selenium.Point> again = look.findPaintedIcons(new int[]{239, 154, 154}, 0.75);
            if (!again.isEmpty()) {
                int before = driver.findElements(rows).size();
                look.tapAt(again.get(0).getX(), again.get(0).getY());
                Thread.sleep(2500);   // probe only
                System.out.println("[OPMC] reopened delete at " + again.get(0) + ": rows " + before + " -> " + driver.findElements(rows).size());
                report(driver, "opmc-05b-reopened-after-delete");
            }
        } finally {
            base.quitDriver();
        }
    }

    private void report(AndroidDriver driver, String tag) throws Exception {
        System.out.println("[OPMC] ================= " + tag + " =================");
        for (WebElement e : driver.findElements(ANY_ID)) {
            try {
                String id = e.getAttribute("resource-id");
                if (id == null || id.startsWith("android") || id.startsWith("com.android")) continue;
                System.out.printf("[OPMC]   id=%-40s class=%-14s desc=%s%n", id,
                        String.valueOf(e.getAttribute("className")).replaceAll(".*\\.", ""),
                        str(e.getAttribute("content-desc")).replace("\n", " / "));
            } catch (Exception stale) { /* skip */ }
        }
        for (WebElement e : driver.findElements(LABELLED)) {
            try {
                String desc = str(e.getAttribute("content-desc"));
                if (desc.matches("(?s).*(Wifi|Battery|Phone|notification|[0-9]{1,2}:[0-9]{2}).*")) continue;
                System.out.println("[OPMC]   \"" + desc.replace("\n", " / ") + "\"  "
                        + String.valueOf(e.getAttribute("className")).replaceAll(".*\\.", ""));
            } catch (Exception stale) { /* skip */ }
        }
        java.nio.file.Path out = java.nio.file.Paths.get("target", "ids", tag + ".xml");
        java.nio.file.Files.createDirectories(out.getParent());
        java.nio.file.Files.writeString(out, driver.getPageSource());
        java.nio.file.Files.write(out.resolveSibling(tag + ".png"),
                driver.getScreenshotAs(org.openqa.selenium.OutputType.BYTES));
    }

    private void tap(AndroidDriver driver, By locator, String what) {
        List<WebElement> found = driver.findElements(locator);
        if (found.isEmpty()) throw new IllegalStateException(what + " is not on screen: " + locator);
        found.get(0).click();
    }

    private boolean waitFor(AndroidDriver driver, By locator, int seconds) {
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .pollingEvery(Duration.ofMillis(300))
                    .until(d -> !d.findElements(locator).isEmpty());
            return true;
        } catch (Exception notThere) { return false; }
    }

    private boolean waitForAbsence(AndroidDriver driver, By locator, int seconds) {
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .pollingEvery(Duration.ofMillis(300))
                    .until(d -> d.findElements(locator).isEmpty());
            return true;
        } catch (Exception stillThere) { return false; }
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
        System.out.println("[OPMC] login ok: " + login.isLoginSuccessful());
    }
}
