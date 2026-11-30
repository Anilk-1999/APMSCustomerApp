package utilities;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.List;

/**
 * Flutter-specific stability utilities for Appium on Android.
 *
 * PERFORMANCE: Every polling loop runs through ElementUtils.waitUntil, which keeps
 * implicit wait at zero for the whole poll. This ensures each findElements()
 * call inside a lambda returns in ~50 ms regardless of element absence,
 * instead of waiting up to 10 s per call.
 *
 * Per-poll results are cached in local variables — no repeated findElements()
 * for the same locator within one poll cycle.
 */
public class FlutterUtils {

    private final AndroidDriver driver;
    private final ElementUtils  elementUtils;

    // "Add is available" now means the Configuration bottom toolbar is on screen. The legacy
    // locators below no longer match this build: the control's content-desc is "Add" (not "+ Add")
    // and it reports clickable="false" (the clickable child is an unnamed Button), so both the
    // description and the clickable-filtered xpath silently returned false on a perfectly good
    // list screen — which made "popup closed?" style assertions fail even though the popup closed.
    // They are kept as a fallback for any screen that predates the id rollout.
    private static final String FAB_UIAUTOMATOR = "new UiSelector().description(\"+ Add\")";
    private static final String FAB_XPATH       = "//*[contains(@content-desc,'Add') and @clickable='true']";

    private static final Duration POLL = Duration.ofMillis(400);

    public FlutterUtils(AndroidDriver driver) {
        this.driver       = driver;
        this.elementUtils = new ElementUtils(driver);
    }

    // ═══════════════════════════════════════════════════════
    //  ADD FAB
    // ═══════════════════════════════════════════════════════

    /**
     * Instant FAB presence check.
     * BATCH: both locators checked under one disable/restore pair.
     */
    public boolean isFabVisible() {
        elementUtils.disableImplicitWait();
        try {
            // Preferred: the toolbar Add's own id.
            if (!driver.findElements(Locators.BOTTOM_BAR_ADD).isEmpty())
                return true;
            // Cache UIAutomator result — if found, skip XPath call entirely
            if (!driver.findElements(AppiumBy.androidUIAutomator(FAB_UIAUTOMATOR)).isEmpty())
                return true;
            return !driver.findElements(AppiumBy.xpath(FAB_XPATH)).isEmpty();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /**
     * Polls until the Add FAB appears.
     * Implicit wait disabled for the entire polling duration.
     */
    public boolean waitForFab(int timeoutSecs) {
        return elementUtils.waitUntil("Add FAB", timeoutSecs, POLL, d -> {
            // Cache per-poll results
            if (!d.findElements(Locators.BOTTOM_BAR_ADD).isEmpty()) return Boolean.TRUE;
            List<WebElement> fab = d.findElements(
                    AppiumBy.androidUIAutomator(FAB_UIAUTOMATOR));
            if (!fab.isEmpty()) return Boolean.TRUE;
            List<WebElement> fallback = d.findElements(AppiumBy.xpath(FAB_XPATH));
            return fallback.isEmpty() ? null : Boolean.TRUE;
        }) != null;
    }

    /**
     * Clicks the Add FAB, polling until it appears and responds.
     * Implicit wait disabled for the entire polling duration.
     */
    public void clickFab(int timeoutSecs) {
        elementUtils.require("CLICK Add FAB", timeoutSecs, d -> {
            List<WebElement> toolbarAdd = d.findElements(Locators.BOTTOM_BAR_ADD);
            if (!toolbarAdd.isEmpty()) { toolbarAdd.get(0).click(); return Boolean.TRUE; }
            // Cache UIAutomator result first (faster than XPath)
            List<WebElement> fab = d.findElements(
                    AppiumBy.androidUIAutomator(FAB_UIAUTOMATOR));
            if (!fab.isEmpty()) { fab.get(0).click(); return Boolean.TRUE; }
            List<WebElement> fallback = d.findElements(AppiumBy.xpath(FAB_XPATH));
            if (!fallback.isEmpty()) { fallback.get(0).click(); return Boolean.TRUE; }
            return null;
        });
    }

    // ═══════════════════════════════════════════════════════
    //  FLUTTER ELEMENT INTERACTION
    // ═══════════════════════════════════════════════════════

    public void clickFlutterElement(String accessibilityId, int timeoutSecs) {
        elementUtils.clickWhenFoundByAccessibility(accessibilityId, timeoutSecs);
    }

    public WebElement getFreshToggle(String xpath) {
        return elementUtils.waitForFirst(AppiumBy.xpath(xpath), 10);
    }

    // ═══════════════════════════════════════════════════════
    //  TOGGLE STATE
    // ═══════════════════════════════════════════════════════

    public boolean getToggleState(WebElement toggleSwitch) {
        try {
            String checked = toggleSwitch.getAttribute("checked");
            if (checked != null) return Boolean.parseBoolean(checked);
            String desc = toggleSwitch.getAttribute("content-desc");
            return desc != null && (desc.contains("true") || desc.equalsIgnoreCase("on"));
        } catch (Exception e) {
            return false;
        }
    }

    public void enableToggle(WebElement toggle) {
        if (!getToggleState(toggle)) toggle.click();
    }

    public void disableToggle(WebElement toggle) {
        if (getToggleState(toggle)) toggle.click();
    }

    // ═══════════════════════════════════════════════════════
    //  RETURN-TO-LIST DETECTION
    // ═══════════════════════════════════════════════════════

    /**
     * Waits for FAB OR success toast — accepts either as "returned to list" signal.
     *
     * PERFORMANCE: each poll caches its findElements() results in local
     * variables — no repeated server calls for the same locator within one poll cycle.
     */
    public boolean waitForReturnToList(String successToastContains, int timeoutSecs) {
        return elementUtils.waitUntil("list or " + successToastContains, timeoutSecs, POLL, d -> {
            // Bottom-bar id first — the only dependable list-screen signal
            if (!d.findElements(Locators.BOTTOM_BAR_ADD).isEmpty()) return Boolean.TRUE;

            // Cache FAB check — UIAutomator first (faster than XPath)
            List<WebElement> fab = d.findElements(
                    AppiumBy.androidUIAutomator(FAB_UIAUTOMATOR));
            if (!fab.isEmpty()) return Boolean.TRUE;

            List<WebElement> fabFallback = d.findElements(AppiumBy.xpath(FAB_XPATH));
            if (!fabFallback.isEmpty()) return Boolean.TRUE;

            // Cache toast check
            List<WebElement> toast = d.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().descriptionContains(\""
                            + successToastContains + "\")"));
            return toast.isEmpty() ? null : Boolean.TRUE;
        }) != null;
    }

    // ═══════════════════════════════════════════════════════
    //  VIEW-POPUP DETECTION
    // ═══════════════════════════════════════════════════════

    public boolean isViewField(By locator) {
        elementUtils.disableImplicitWait();
        try {
            List<WebElement> fields = driver.findElements(locator);
            return !fields.isEmpty() && !fields.get(0).isEnabled();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    public boolean isViewPopupContext() {
        elementUtils.disableImplicitWait();
        try {
            // Both checks in one zero-wait block — 2 toggle calls, not 4
            boolean savePresent   = !driver.findElements(AppiumBy.accessibilityId("Save")).isEmpty();
            boolean submitPresent = !driver.findElements(AppiumBy.accessibilityId("Submit")).isEmpty();
            return !savePresent && !submitPresent;
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }
}
