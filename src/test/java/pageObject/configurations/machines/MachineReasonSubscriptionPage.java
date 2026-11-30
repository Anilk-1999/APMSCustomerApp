package pageObject.configurations.machines;

import io.appium.java_client.android.AndroidDriver;
import java.util.List;
import org.openqa.selenium.WebElement;
import utilities.ElementUtils;

/**
 * The reason subscription for a machine, reached by long-pressing its row in the
 * list and picking the subscription from the action menu.
 */
public class MachineReasonSubscriptionPage extends MachineViewPage {

    public MachineReasonSubscriptionPage(AndroidDriver driver) { super(driver); }

    /**
     * Per-row delete icons on the Add Reason screen — proves every reason has one, rather than
     * merely proving the list is not empty.
     */
    public int countReasonDeleteIcons() {
        elementUtils.disableImplicitWait();
        try { return driver.findElements(REASON_DELETE_ICONS).size(); }
        catch (Exception e) { return 0; }
        finally { elementUtils.restoreImplicitWait(); }
    }

    // ═══════════════════════════════════════════════════════════
    //  REASON SUBSCRIPTION
    //  Long-press a Machine -> Action Menus -> Reason Subscription -> full screen "Add Reason".
    //  Same structure as PSType; the per-row "Edit Reason Timeout" popup adds five toggles, a
    //  Scrap Entry Timer number picker and an INLINE hour/min/sec drum picker.
    // ═══════════════════════════════════════════════════════════

    public boolean isReasonSubscriptionOptionVisible() {
        scrollActionMenuTo(REASON_SUB_OPTION, "Reason Subscription");
        return elementUtils.waitForPresence(REASON_SUB_OPTION, 6);
    }

    public void clickReasonSubscriptionOption() {
        openSubscriptionFromActionMenus(REASON_SUB_OPTION, "Reason Subscription", REASON_ADD);
    }

    public boolean isReasonSubscriptionViewDisplayed() {
        // Content loads async: gate on the "+" so callers never act on a bare shell.
        return elementUtils.waitForPresence(REASON_SUB_VIEW, 10)
            && elementUtils.waitForPresence(REASON_ADD, 10);
    }

    public boolean isReasonSubmitVisible() {
        return elementUtils.isPresent(REASON_SUBMIT);
    }

    public void clickReasonAddButton() {
        clickRequired(REASON_ADD, "The Reason Subscription \"+\" button", 10);
    }

    /** The rapid "+" burst: only the first click is required. */
    public void clickReasonAddButtonRapidly() {
        clickAddButtonRapidly(REASON_ADD, "The Reason Subscription \"+\" button");
    }

    public void clickReasonSubmit() {
        elementUtils.disableImplicitWait();
        try {
            List<WebElement> btns = driver.findElements(REASON_SUBMIT);
            if (!btns.isEmpty()) { tapCenter(btns.get(0)); return; }
        } catch (Exception ignored) { /* NOSONAR */ }
        finally { elementUtils.restoreImplicitWait(); }
        elementUtils.clickWhenFoundByAccessibility("Submit", 5);
    }

    public void clickReasonBack() {
        clickRequired(REASON_BACK, "The Add Reason back arrow", 8);
    }

    public boolean waitForReasonSubscriptionClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(REASON_SUB_VIEW, timeoutSecs)
                || !elementUtils.isPresent(REASON_SUB_VIEW);
    }

    // ── Select Reason bottom sheet (delegates to the shared sheet helpers) ──
    public boolean isSelectReasonSheetDisplayed() { return isSheetDisplayed("Select Reason"); }
    public void selectOneReason()                 { selectOneInSheet("Select Reason"); }
    public int selectMultipleReasons(int count)   { return selectMultipleInSheet("Select Reason", count); }
    public void clickSelectAllReasons()           { clickSelectAllInSheet("Select Reason"); }
    public void clickSelectReasonSubmit()         { clickSheetSubmit("Select Reason"); }

    // ── Subscribed list state ──
    public boolean hasReasonsInSubscription() {
        return elementUtils.waitForPresence(REASON_ITEMS, 5);
    }


    /** True once the subscribed count drops below {@code n} (or reaches 0). */
    protected boolean waitForReasonCountBelowOrGone(int n, int timeoutSecs) {
        return elementUtils.waitUntilTrue("subscribed Reason count", timeoutSecs,
                () -> { int s = countSubscribedReasons(); return s < n || s == 0; });
    }
    public int countSubscribedReasons() {
        int badge = parseBadgeCount(REASON_COUNT_BADGE);
        if (badge >= 0) return badge;
        elementUtils.disableImplicitWait();
        try { return driver.findElements(REASON_ITEMS).size(); }
        catch (Exception e) { return 0; }
        finally { elementUtils.restoreImplicitWait(); }
    }

    public void deleteReasonFromSubscription() {
        elementUtils.disableImplicitWait();
        try {
            List<WebElement> icons = driver.findElements(REASON_DELETE_ICONS);
            // Realistic press-hold — Flutter intermittently ignores the instantaneous tap on the trash icon.
            if (!icons.isEmpty()) tapElementRealistic(icons.get(0));
        } finally { elementUtils.restoreImplicitWait(); }
    }

    /**
     * Deletes every reason, looping on the DELETE ICONS until the badge reads 0.
     * Waits for the "+" first (rows load after the shell) and flings to the top to reveal
     * virtualized rows. Coordinate taps throughout — Flutter ignores .click().
     */
    public void deleteAllReasonsFromSubscription() {
        elementUtils.waitForPresence(REASON_ADD, 10);   // view shell loaded
        // The rows load a beat AFTER the "+": wait for painted rows or a genuine empty state, so the
        // loop never breaks on a transient badge==0 read.
        if (!elementUtils.waitForPresence(REASON_DELETE_ICONS, 8)) {
            if (elementUtils.isPresent(REASON_NO_RESULTS)) return;   // genuinely empty
        }
        int stuck = 0;
        for (int i = 0; i < 80 && stuck < 3; i++) {
            elementUtils.disableImplicitWait();
            List<WebElement> icons;
            try { icons = driver.findElements(REASON_DELETE_ICONS); }
            finally { elementUtils.restoreImplicitWait(); }
            if (icons.isEmpty()) {
                // Placeholder confirms empty — done, skip the expensive fling.
                if (elementUtils.isPresent(REASON_NO_RESULTS)) break;
                // Else maybe virtualized rows off-screen — fling to reveal, then re-check once.
                scrollToTopByGesture();
                if (!elementUtils.waitForPresence(REASON_DELETE_ICONS, 2)) break;   // genuinely empty
                stuck++;
                continue;
            }
            int before = countSubscribedReasons();
            // Flutter intermittently ignores an instantaneous tap on the trash icon; the realistic
            // press-hold-release fires the delete gesture reliably.
            tapElementRealistic(icons.get(0));
            stuck = waitForReasonCountBelowOrGone(before, 6) ? 0 : stuck + 1;
        }
    }

    /**
     * STRICT empty check: the "No results found" placeholder, or no delete icons left.
     * The fling is skipped on the common already-empty case, which is the dominant cost here.
     */
    public boolean waitForAllReasonsGone(int timeoutSecs) {
        elementUtils.disableImplicitWait();
        try {
            if (isReasonsEmptyQuick()) return true;            // already empty — no fling, no polling
            scrollToTopByGesture();
            return elementUtils.waitUntilTrue("Reasons gone", timeoutSecs, ElementUtils.POLL_STD,
                    this::isReasonsEmptyQuick);
        } catch (Exception e) { return false; }
        finally { elementUtils.restoreImplicitWait(); }
    }

    public boolean isReasonSubscriptionEmpty() {
        // "No results found" is the most reliable empty signal; fall back to the badge and row count.
        if (elementUtils.isPresent(REASON_NO_RESULTS)) return true;
        return countSubscribedReasons() == 0
            && !elementUtils.isPresent(REASON_DELETE_ICONS);
    }

    /**
     * Taps the first subscribed reason row — its centre, clear of the right-edge trash icon —
     * to open the "Edit Reason Timeout" popup.
     */
    public void openEditTimeoutForFirstSubscribedReason() {
        WebElement row = firstReasonRow();
        if (row == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "No subscribed reason row to open the Edit Reason Timeout popup from. "
                    + "On screen: " + visibleMessages());
        }
        // Flutter ignores .click()/clickGesture on the row; press-hold-release opens the popup.
        tapElementRealistic(row);
        if (!elementUtils.waitForPresence(REASON_EDIT_POPUP, 6)) {
            WebElement retry = firstReasonRow();
            if (retry != null) tapElementRealistic(retry);
        }
        if (!elementUtils.waitForPresence(REASON_EDIT_POPUP, 6)) {
            throw new IllegalStateException(
                    "The Edit Reason Timeout popup did not open after two taps on the reason "
                    + "row. On screen: " + visibleMessages());
        }
    }

    public boolean isEditReasonTimeoutPopupDisplayed() {
        return elementUtils.waitForPresence(REASON_EDIT_POPUP, 10);
    }

    public boolean isScrapEntryTimerVisibleInReasonEdit() {
        return elementUtils.waitForPresence(REASON_SCRAP_TIMER_LABEL, 6);
    }

    /** Scrap Entry Timer field gone (Scrap Entry Required toggled OFF). */
    public boolean waitForScrapEntryTimerGoneInReasonEdit(int timeoutSecs) {
        return elementUtils.waitForAbsence(REASON_SCRAP_TIMER_LABEL, timeoutSecs);
    }

    /** The inline Timeout drum picker exists ONLY while the Timeout toggle is ON — an observable proxy. */
    public boolean isReasonTimeoutPickerVisible() {
        return elementUtils.waitForPresence(REASON_TIMEOUT_PICKER, 5);
    }

    public boolean waitForReasonTimeoutPickerGone(int timeoutSecs) {
        return elementUtils.waitForAbsence(REASON_TIMEOUT_PICKER, timeoutSecs);
    }

    /** True when a given toggle row is present in the Edit Reason Timeout popup. */
    public boolean isReasonToggleVisible(String label) {
        return elementUtils.waitForPresence(reasonToggleLocator(label), 6);
    }

    /**
     * Taps a toggle row in the Edit Reason Timeout popup (e.g. "Enable Maintenance", "Timeout").
     * Flutter ignores .click()/clickGesture on it, so use the realistic press-hold-release.
     */
    public void tapReasonToggle(String label) {
        WebElement t = elementUtils.waitForFirst(reasonToggleLocator(label), 8);
        if (t == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "Toggle \"" + label + "\" is not on screen, so it was never tapped. "
                    + "On screen: " + visibleMessages());
        }
        // Only the trailing Switch carries the onChanged gesture: a centre tap lands on the text
        // and is a no-op, though the merged a11y node reports the whole tile clickable.
        org.openqa.selenium.Point loc = t.getLocation();
        org.openqa.selenium.Dimension sz = t.getSize();
        int x = loc.getX() + sz.getWidth() - 32;
        int y = loc.getY() + sz.getHeight() / 2;
        tapAtRealistic(x, y);
    }

    /**
     * Sets the inline Timeout drum picker (hour/min/sec SeekBars) in the Edit Reason Timeout popup.
     * The picker is embedded near the bottom, often below the fold, so scroll it on screen first.
     */
    public void setReasonTimeoutDuration(int hours, int minutes, int seconds) {
        scrollReasonTimeoutPickerIntoView();
        setDurationSeekBar("hour", hours);
        setDurationSeekBar("min",  minutes);
        setDurationSeekBar("sec",  seconds);
    }

    public void clickEditReasonTimeoutSave() {
        clickRequired(REASON_EDIT_SAVE, "The Edit Reason Timeout Save button", 8);
    }

    public void clickEditReasonTimeoutClose() {
        clickRequired(REASON_EDIT_CLOSE, "The Edit Reason Timeout close button", 8);
    }

    public boolean waitForEditReasonTimeoutPopupClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(REASON_EDIT_POPUP, timeoutSecs);
    }
}
