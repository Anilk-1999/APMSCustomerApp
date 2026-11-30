package pageObject.configurations.machines;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import java.util.List;
import org.openqa.selenium.WebElement;
import utilities.ElementUtils;

/**
 * The operator subscription for a machine, reached by long-pressing its row in the
 * list and picking the subscription from the action menu.
 */
public class MachineOperatorSubscriptionPage extends MachineViewPage {

    public MachineOperatorSubscriptionPage(AndroidDriver driver) { super(driver); }


    public boolean isOperatorSubscriptionOptionVisible() {
        scrollActionMenuTo(OPERATOR_SUB_OPTION, "Operator");
        return elementUtils.waitForPresence(OPERATOR_SUB_OPTION, 6);
    }
    // Submit rendered outside the popup subtree (a11y quirk) — fall back to the global Submit.
    public boolean isOperatorSubscriptionSubmitVisible() {
        return elementUtils.waitForPresence(OPERATOR_SUB_SUBMIT, 6) || elementUtils.isPresentByAccessibility("Submit");
    }

    /** The rapid "+" burst: only the first click is required. */
    public void clickOperatorSubAddButtonRapidly() {
        clickAddButtonRapidly(OPERATOR_SUB_ADD, "The Operator Subscription \"+\" button");
    }

    public void clickOperatorSubscriptionClose() {
        closeSubscriptionPopup(OPERATOR_SUB_CLOSE, OPERATOR_SUB_SUBMIT);
    }

    // ── Operator Subscription list state (strict, mirrors User Subscription) ──
    public boolean hasOperatorsInSubscription() { return elementUtils.waitForPresence(OPERATOR_ITEMS_IN_POPUP, 5); }
    /** "+" add button present in the open Operator Subscription popup. */
    public boolean isOperatorSubAddVisible()   { return elementUtils.waitForPresence(OPERATOR_SUB_ADD, 6); }
    /** Close "X" button present in the open Operator Subscription popup. */
    public boolean isOperatorSubCloseVisible() { return elementUtils.waitForPresence(OPERATOR_SUB_CLOSE, 6); }
    /** Number of per-row delete (trash) icons in the Operator Subscription popup list. */
    public int countOperatorDeleteIcons() {
        elementUtils.disableImplicitWait();
        try { return driver.findElements(OPERATOR_DELETE_ICONS).size(); }
        catch (Exception e) { return 0; }
        finally { elementUtils.restoreImplicitWait(); }
    }

    public boolean waitForOperatorCountAtLeast(int n, int timeoutSecs) {
        return elementUtils.waitUntilTrue("subscribed operator count", timeoutSecs, ElementUtils.POLL_STD,
                () -> countSubscribedOperators() >= n)
                || countSubscribedOperators() >= n;
    }

    public void deleteOperatorFromSubscription() {
        int before = countSubscribedOperators();
        WebElement icon;
        elementUtils.disableImplicitWait();
        try {
            List<WebElement> icons = driver.findElements(OPERATOR_DELETE_ICONS);
            icon = icons.isEmpty() ? null : icons.get(0);
        } finally { elementUtils.restoreImplicitWait(); }
        if (icon == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "No operator delete icon in the popup, so nothing was deleted (the list "
                    + "holds " + before + ").");
        }
        if (!tapInPopupUntil(icon, () -> countSubscribedOperators() < before)) {
            throw new IllegalStateException(
                    "The operator count stayed at " + before + " - the delete icon was tapped but "
                    + "no row was removed.");
        }
    }

    /**
     * Deletes every operator, looping on the DELETE ICONS until none remain.
     * Waits for the "+" first (the rows load after the shell) and flings to the top to reveal
     * virtualized rows. Coordinate taps throughout — Flutter ignores .click() on these.
     */
    public void deleteAllOperatorsFromSubscription() {
        elementUtils.waitForPresence(OPERATOR_SUB_ADD, 10);   // popup content loaded
        int stuck = 0;
        for (int i = 0; i < 80 && stuck < 3; i++) {
            elementUtils.disableImplicitWait();
            List<WebElement> icons;
            try { icons = driver.findElements(OPERATOR_DELETE_ICONS); }
            finally { elementUtils.restoreImplicitWait(); }
            if (icons.isEmpty()) {
                scrollToTopByGesture();
                if (!elementUtils.waitForPresence(OPERATOR_DELETE_ICONS, 2)) break;   // genuinely empty
                stuck++;
                continue;
            }
            int before = icons.size();
            tapCenter(icons.get(0));
            stuck = waitForOperatorIconsBelowOrGone(before, 5) ? 0 : stuck + 1;
        }
    }

    /** STRICT empty check: no delete icons AND no operator rows, after flinging to the top. */
    public boolean waitForOperatorSubscriptionEmpty(int timeoutSecs) {
        scrollToTopByGesture();
        return elementUtils.waitUntilTrue("operators gone", timeoutSecs, ElementUtils.POLL_STD,
                () -> driver.findElements(OPERATOR_DELETE_ICONS).isEmpty()
                   && driver.findElements(OPERATOR_ITEMS_IN_POPUP).isEmpty());
    }

    public boolean isOperatorSubscriptionEmpty() {
        return elementUtils.waitForPresence(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionMatches(\"(?i).*(no operator|empty|no data|not subscribed).*\")"), 5);
    }

    /** Generic "Select <X>" bottom-sheet presence check (e.g. "Select Operators" / "Select Users"). */
    public boolean isSelectSheetDisplayed(String label) {
        return elementUtils.waitForPresence(AppiumBy.xpath(
                "//android.view.View[@content-desc='" + label + "']"), 8);
    }
}
