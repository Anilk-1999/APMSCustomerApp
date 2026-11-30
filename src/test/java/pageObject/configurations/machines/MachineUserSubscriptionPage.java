package pageObject.configurations.machines;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import java.util.List;
import org.openqa.selenium.WebElement;
import utilities.ElementUtils;

/**
 * The user subscription for a machine, reached by long-pressing its row in the
 * list and picking the subscription from the action menu.
 */
public class MachineUserSubscriptionPage extends MachineViewPage {

    public MachineUserSubscriptionPage(AndroidDriver driver) { super(driver); }


    // ═══════════════════════════════════════════════════════════
    //  USER SUBSCRIPTION  (long-press Machine -> Action Menus -> User Subscription)
    // ═══════════════════════════════════════════════════════════

    /** "+" add button present in the open User Subscription popup. */
    public boolean isUserSubAddVisible()   { return elementUtils.waitForPresence(USER_SUB_ADD, 6); }
    /** Close "X" button present in the open User Subscription popup. */
    public boolean isUserSubCloseVisible() { return elementUtils.waitForPresence(USER_SUB_CLOSE, 6); }

    public int countUserDeleteIcons() {
        elementUtils.disableImplicitWait();
        try { return driver.findElements(USER_DELETE_ICONS).size(); }
        catch (Exception e) { return 0; }
        finally { elementUtils.restoreImplicitWait(); }
    }

    public boolean isUserSubscriptionOptionVisible() {
        scrollActionMenuTo(USER_SUB_OPTION, "User Subscription");
        return elementUtils.waitForPresence(USER_SUB_OPTION, 6);
    }

    public void clickUserSubscriptionOption() {
        openSubscriptionFromActionMenus(USER_SUB_OPTION, "User Subscription", USER_SUB_ADD);
    }

    /** Wait for the popup CONTENT (the "+") — the shell renders before the user list loads async. */
    public boolean isUserSubscriptionPopupDisplayed() {
        return elementUtils.waitForPresence(USER_SUB_POPUP, 10)
                && elementUtils.waitForPresence(USER_SUB_ADD, 10);
    }
    // The popup's Submit is rendered OUTSIDE the popup's content-desc subtree (see
    // project-subscription-popup-locator-issue), so fall back to the global Submit.
    public boolean isUserSubscriptionSubmitVisible() {
        return elementUtils.waitForPresence(USER_SUB_SUBMIT, 6) || elementUtils.isPresentByAccessibility("Submit");
    }

    public void clickUserSubAddButton() {
        clickRequired(USER_SUB_ADD, "The User Subscription \"+\" button", 10);
    }

    /** The rapid "+" burst: only the first click is required. */
    public void clickUserSubAddButtonRapidly() {
        clickAddButtonRapidly(USER_SUB_ADD, "The User Subscription \"+\" button");
    }

    /** Same dialog and same bounds defect as the Operator popup: aim at the painted action bar. */
    public void clickUserSubscriptionSubmit() {
        submitSubscriptionPopup(USER_SUB_SUBMIT, USER_SUB_POPUP);
    }

    public void clickUserSubscriptionClose() {
        closeSubscriptionPopup(USER_SUB_CLOSE, USER_SUB_SUBMIT);
    }

    public boolean waitForUserSubscriptionPopupClosed(int timeoutSecs) {
        return waitForSubscriptionPopupClosed(USER_SUB_POPUP, timeoutSecs);
    }

    // ── Select Users bottom sheet (delegates to the shared sheet helpers) ──
    public boolean isSelectUsersSheetDisplayed() { return isSheetDisplayed("Select Users"); }
    public void selectOneUser()                  { selectOneInSheet("Select Users"); }
    public int selectMultipleUsers(int count)    { return selectMultipleInSheet("Select Users", count); }
    public void clickSelectUsersSubmit()         { clickSheetSubmit("Select Users"); }

    public boolean hasUsersInSubscription() { return elementUtils.waitForPresence(USER_ITEMS_IN_POPUP, 5); }


    /** Polls until the subscribed-user count drops to {@code n} or fewer (deletions register async). */
    public boolean waitForUserCountAtMost(int n, int timeoutSecs) {
        return elementUtils.waitUntilTrue("subscribed User count", timeoutSecs, ElementUtils.POLL_STD,
                () -> countSubscribedUsers() <= n)
                || countSubscribedUsers() <= n;
    }
    public int countSubscribedUsers() {
        int header = parseHeaderCount(USER_SUB_HEADER);
        if (header >= 0) return header;
        elementUtils.disableImplicitWait();
        try { return driver.findElements(USER_ITEMS_IN_POPUP).size(); }
        catch (Exception e) { return 0; }
        finally { elementUtils.restoreImplicitWait(); }
    }

    /** Polls until the subscribed-user count reaches {@code n}; the popup header updates asynchronously. */
    public boolean waitForUserCountAtLeast(int n, int timeoutSecs) {
        return elementUtils.waitUntilTrue("subscribed User count", timeoutSecs, ElementUtils.POLL_STD,
                () -> countSubscribedUsers() >= n)
                || countSubscribedUsers() >= n;
    }

    public void deleteUserFromSubscription() {
        int before = countSubscribedUsers();
        WebElement icon;
        elementUtils.disableImplicitWait();
        try {
            List<WebElement> icons = driver.findElements(USER_DELETE_ICONS);
            icon = icons.isEmpty() ? null : icons.get(0);
        } finally { elementUtils.restoreImplicitWait(); }
        if (icon == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "No user delete icon in the popup, so nothing was deleted (the list "
                    + "holds " + before + ").");
        }
        if (!tapInPopupUntil(icon, () -> countSubscribedUsers() < before)) {
            throw new IllegalStateException(
                    "The user count stayed at " + before + " - the delete icon was tapped but "
                    + "no row was removed.");
        }
    }

    /**
     * Deletes every user, driven by the popup header count ("Add Users N").
     * The header is authoritative even when the list is VIRTUALIZED and only the top rows render.
     * Each pass taps a rendered delete icon by coordinates — Flutter ignores .click().
     */
    public void deleteAllUsersFromSubscription() {
        int stuck = 0;
        for (int i = 0; i < 80 && stuck < 4; i++) {
            int before = countSubscribedUsers();
            if (before <= 0) break;
            elementUtils.disableImplicitWait();
            List<WebElement> icons;
            try { icons = driver.findElements(USER_DELETE_ICONS); }
            finally { elementUtils.restoreImplicitWait(); }
            if (icons.isEmpty()) {
                scrollToTopByGesture();
                stuck++;
                continue;
            }
            tapCenter(icons.get(0));
            stuck = waitForUserCountAtMost(before - 1, 5) ? 0 : stuck + 1;
        }
    }

    /**
     * STRICT empty check via the popup header count ("Add Users 0").
     * Row and icon absence cannot be trusted: the list virtualizes, so off-screen users render nothing.
     */
    public boolean waitForUserSubscriptionEmpty(int timeoutSecs) {
        return waitForUserCountAtMost(0, timeoutSecs);
    }

    public boolean isUserSubscriptionEmpty() {
        return elementUtils.waitForPresence(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionMatches(\"(?i).*(no user|empty|no data|not subscribed).*\")"), 5);
    }
}
