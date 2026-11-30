package utilities;

import utilities.Locators;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.List;

/**
 * Centralized popup synchronization and interaction utilities.
 *
 * PERFORMANCE: Every polling loop runs through ElementUtils.waitUntil, which keeps
 * implicit wait at zero for the whole poll, so each findElements() call inside
 * the lambda returns in ~50 ms instead of waiting up to 10 s.
 * Per-poll results are cached in local variables — never re-queried.
 */
public class PopupUtils {

    private final ElementUtils  elementUtils;

    private static final Duration POLL = Duration.ofMillis(400);

    public PopupUtils(AndroidDriver driver) {
        this.elementUtils = new ElementUtils(driver);
    }

    // ═══════════════════════════════════════════════════════
    //  POPUP STATE DETECTION (instant)
    // ═══════════════════════════════════════════════════════

    public boolean isPopupOpen(String contentDesc) {
        return elementUtils.isPresentByUIAutomator(
                "new UiSelector().descriptionContains(\"" + contentDesc + "\")");
    }

    public boolean isAddActivityPopupOpen()  { return isPopupOpen("Add New Activity"); }
    public boolean isEditActivityPopupOpen() { return isPopupOpen("Edit Activity"); }
    public boolean isViewActivityPopupOpen() { return isPopupOpen("View Activity"); }

    // ═══════════════════════════════════════════════════════
    //  POLLING WAIT — OPEN
    // ═══════════════════════════════════════════════════════

    public boolean waitForPopupOpen(String contentDesc, int timeoutSecs) {
        return elementUtils.waitForPresence(
                AppiumBy.androidUIAutomator(
                        "new UiSelector().descriptionContains(\"" + contentDesc + "\")"),
                timeoutSecs);
    }

    // ═══════════════════════════════════════════════════════
    //  POLLING WAIT — CLOSE
    // ═══════════════════════════════════════════════════════

    public boolean waitForViewPopupClose(int timeoutSecs) {
        return elementUtils.waitForAbsenceByXPath(
                "//android.view.View[@content-desc='View Activity']", timeoutSecs);
    }

    public boolean waitForEditPopupClose(int timeoutSecs) {
        return elementUtils.waitForAbsenceByAccessibility("Save", timeoutSecs);
    }

    // ═══════════════════════════════════════════════════════
    //  CLOSE ACTIONS
    // ═══════════════════════════════════════════════════════

    /**
     * Clicks the X button inside any Activity popup header.
     * Zero implicit wait for the entire polling duration.
     */
    public void clickCloseX(int timeoutSecs) {
        // On timeout the popup is already gone or its X was never found.
        elementUtils.waitUntil("Activity Group popup X", timeoutSecs, Duration.ofMillis(500), d -> {
            // Only look inside Activity popups — NOT inside Confirmation Alert or
            // Status Update, because those views also contain unlabelled Buttons and
            // clicking them would silently dismiss the dialog before the test verifies it.
            List<WebElement> btns = d.findElements(AppiumBy.xpath(
                    "//android.view.View[@content-desc='Add Activity Group'" +
                    " or @content-desc='Edit Activity Group'" +
                    " or @content-desc='View Activity Group']" +
                    "//android.widget.Button[not(@content-desc)]"));
            if (!btns.isEmpty()) {
                btns.get(0).click();
                return Boolean.TRUE;
            }
            // X not found — check if the popup itself is already gone
            List<WebElement> popups = d.findElements(AppiumBy.xpath(
                    "//android.view.View[@content-desc='Add Activity Group'" +
                    " or @content-desc='Edit Activity Group'" +
                    " or @content-desc='View Activity Group']"));
            return popups.isEmpty() ? Boolean.TRUE : null;
        });
    }

    /**
     * Clicks "Yes, Exit" if the Confirmation Alert appears after closing a popup.
     * Zero implicit wait — result cached per poll in local list.
     */
    public void confirmExitIfAlertShows(int timeoutSecs) {
        int[] polls = {0};
        // On timeout no exit alert was shown within the window.
        elementUtils.waitUntil("Yes, Exit", timeoutSecs, POLL, d -> {
            List<WebElement> exits = d.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().description(\"Yes, Exit\")"));
            if (!exits.isEmpty()) {
                exits.get(0).click();
                return Boolean.TRUE;
            }
            // Wait at least 2 polls (~800 ms) before concluding no alert will appear
            polls[0]++;
            return polls[0] >= 2 ? Boolean.TRUE : null;
        });
    }

    // ═══════════════════════════════════════════════════════
    //  SUCCESS SIGNALS
    // ═══════════════════════════════════════════════════════

    /**
     * Waits until FAB OR success toast appears.
     *
     * PERFORMANCE: each poll checks three conditions with zero wait per findElements().
     * Per-poll results cached in local lists — no repeated lookups for the same locator
     * within one poll.
     */
    public boolean waitForSuccessSignal(String successMsg, int timeoutSecs) {
        return elementUtils.waitUntil("success signal " + successMsg, timeoutSecs, POLL, d -> {
            // Bottom-bar id first: the dependable list-screen signal after the id
            // migration. The description lookups below are legacy fallbacks.
            if (!d.findElements(utilities.Locators.BOTTOM_BAR_ADD).isEmpty()) return Boolean.TRUE;

            // Cache FAB check result — two locators, one cached each
            List<WebElement> fab = d.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().description(\"+ Add\")"));
            if (!fab.isEmpty()) return Boolean.TRUE;

            List<WebElement> fabFallback = d.findElements(io.appium.java_client.AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"Add\").clickable(true)"));
            if (!fabFallback.isEmpty()) return Boolean.TRUE;

            // Cache toast check result
            List<WebElement> toast = d.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().descriptionContains(\"" + successMsg + "\")"));
            return toast.isEmpty() ? null : Boolean.TRUE;
        }) != null;
    }

    public boolean waitForCreateSuccess(int timeoutSecs) {
        return elementUtils.waitUntil("create success", timeoutSecs, POLL, d -> {
            // Submit present = Add popup still open — Flutter overlays expose list
            // elements even while a popup is open, so we must gate on Submit being
            // absent before trusting any list-screen signal.
            if (!d.findElements(AppiumBy.accessibilityId("Submit")).isEmpty()) return null;

            // Submit gone = popup closed. Now confirm list screen is ready.
            // The config bottom-bar ids are the dependable signal; the description and
            // label lookups below are legacy fallbacks that miss on this app (the FAB's
            // description is "Add" on a non-clickable wrapper), which made a successful
            // create report as a failure while the very next step found the new record.
            if (!d.findElements(utilities.Locators.BOTTOM_BAR_ADD).isEmpty())    return Boolean.TRUE;
            if (!d.findElements(utilities.Locators.BOTTOM_BAR_SEARCH).isEmpty()) return Boolean.TRUE;
            if (!d.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().description(\"+ Add\")")).isEmpty()) return Boolean.TRUE;
            if (!d.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().description(\"Add\")")).isEmpty()) return Boolean.TRUE;
            if (!d.findElements(Locators.BOTTOM_BAR_SEARCH).isEmpty()) return Boolean.TRUE;
            if (!d.findElements(Locators.BOTTOM_BAR_FILTER).isEmpty()) return Boolean.TRUE;
            if (!d.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().descriptionContains(\"Created Successfully\")")).isEmpty())
                return Boolean.TRUE;
            if (!d.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().textContains(\"Created Successfully\")")).isEmpty())
                return Boolean.TRUE;
            return null;
        }) != null;
    }

    public boolean waitForUpdateSuccess(int timeoutSecs) {
        return elementUtils.waitUntil("update success", timeoutSecs, POLL, d -> {
            // 0. Config bottom bar by id — dependable; the label lookups below are legacy
            if (!d.findElements(utilities.Locators.BOTTOM_BAR_ADD).isEmpty())    return Boolean.TRUE;
            if (!d.findElements(utilities.Locators.BOTTOM_BAR_SEARCH).isEmpty()) return Boolean.TRUE;

            // 1. Bottom toolbar "Add" button (Users list)
            if (!d.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().description(\"Add\")")).isEmpty()) return Boolean.TRUE;

            // 2. FAB exact "+" Add
            if (!d.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().description(\"+ Add\")")).isEmpty()) return Boolean.TRUE;

            // 3. List screen Search / Filter toolbar icon
            if (!d.findElements(Locators.BOTTOM_BAR_SEARCH).isEmpty()) return Boolean.TRUE;
            if (!d.findElements(Locators.BOTTOM_BAR_FILTER).isEmpty()) return Boolean.TRUE;

            // 4. Success banner — content-desc (Flutter semantic label)
            if (!d.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().descriptionContains(\"Updated Successfully\")")).isEmpty())
                return Boolean.TRUE;

            // 5. Success banner — text attribute (some Flutter toast implementations)
            if (!d.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().textContains(\"Updated Successfully\")")).isEmpty())
                return Boolean.TRUE;

            // 6. List in SEARCH MODE with the KEYBOARD OPEN: after saving, the app returns
            //    to the list and re-focuses the search field — the keyboard then hides the
            //    whole bottom toolbar (Add/Search/Filter) so none of the signals above ever
            //    appear (false "update failed"). A search EditText with NO Save/Submit is a
            //    list screen, never a form (forms always carry Save or Submit).
            if (!d.findElements(org.openqa.selenium.By.className("android.widget.EditText")).isEmpty()
                    && d.findElements(AppiumBy.accessibilityId("Save")).isEmpty()
                    && d.findElements(AppiumBy.accessibilityId("Submit")).isEmpty())
                return Boolean.TRUE;

            return null;
        }) != null;
    }

    // ═══════════════════════════════════════════════════════
    //  STATUS POPUP
    // ═══════════════════════════════════════════════════════

    public boolean isStatusConfirmationOpen() {
        return elementUtils.isPresentByUIAutomator(
                "new UiSelector().description(\"Yes, Change\")");
    }

    public boolean waitForStatusConfirmation(int timeoutSecs) {
        return elementUtils.waitForPresenceByUIAutomator(
                "new UiSelector().description(\"Yes, Change\")", timeoutSecs);
    }
}
