package pageObject.configurations.users;

import io.appium.java_client.android.AndroidDriver;
import java.util.List;
import org.openqa.selenium.WebElement;
import utilities.ElementUtils;

/** Machine subscription, opened from a row's action menu. See docs/USER_MODULE_FACTS.md §3-4. */
public class UserMachineSubscriptionPage extends UserViewPage {

    public UserMachineSubscriptionPage(AndroidDriver driver) { super(driver); }


    public boolean isUnitSubscriptionOptionVisible() {
        return elementUtils.waitForPresence(UNIT_SUBSCRIPTION_OPTION, 5);
    }

    /** The rapid "+" burst. Only the first click must land — the sheet then covers the popup and
     *  the follow-up clicks are MEANT to find nothing. */
    public void clickMachineAddButtonRapidly() {
        clickMachineAddButton();
        for (int i = 0; i < 2; i++) {
            WebElement again = elementUtils.firstOrNull(MACHINE_ADD_BTN);
            if (again == null) return;
            try { again.click(); } catch (Exception ignored) { }
        }
    }

    /** Nothing readable, as distinct from a readable zero. docs/USER_MODULE_FACTS.md §4. */
    private static final int COUNT_UNKNOWN = -1;

    private int subscribedCountOrUnknown() {
        elementUtils.disableImplicitWait();
        try {
            if (driver.findElements(MACHINE_SUBSCRIPTION_POPUP).isEmpty()) return COUNT_UNKNOWN;

            // The badge is authoritative — the row list is clipped by the popup.
            java.util.List<WebElement> badge = driver.findElements(MACHINE_COUNT_BADGE);
            if (!badge.isEmpty()) {
                String shown = String.valueOf(badge.get(0).getAttribute("content-desc")).trim();
                if (shown.matches("\\d+")) return Integer.parseInt(shown);
            }
            return driver.findElements(MACHINE_ROWS_IN_POPUP).size();
        } catch (Exception unreadable) {
            return COUNT_UNKNOWN;
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    public int countSubscribedMachines() {
        int count = subscribedCountOrUnknown();
        if (count == COUNT_UNKNOWN) {
            throw new IllegalStateException(
                    "The Machine Subscription popup is not on screen, so the subscribed machine"
                    + " count cannot be read. On screen: " + visibleMessages());
        }
        return count;
    }

    private static final org.openqa.selenium.By POPUP_ICON_BUTTONS =
            io.appium.java_client.AppiumBy.androidUIAutomator("new UiSelector().className(\"android.widget.ImageView\").clickable(true)");

    /** Rows missing a delete icon although a row BELOW them has one — clipping explains the
     *  former, nothing explains the latter. Uses row ORDER only: these dialogs report positions
     *  that are wrong, so arithmetic on them is unsafe. docs/USER_MODULE_FACTS.md §1. */
    public int machineRowsMissingDeleteIcon() {
        elementUtils.disableImplicitWait();
        try {
            java.util.List<WebElement> rows = driver.findElements(MACHINE_ROWS_IN_POPUP);
            java.util.List<WebElement> icons = driver.findElements(POPUP_ICON_BUTTONS);
            java.util.List<Boolean> hasIcon = new java.util.ArrayList<>();
            for (WebElement row : rows) hasIcon.add(rowCarriesIcon(row, icons));

            int lastWithIcon = hasIcon.lastIndexOf(Boolean.TRUE);
            int missing = 0;
            for (int i = 0; i < lastWithIcon; i++) {
                if (!hasIcon.get(i)) missing++;
            }
            return missing;
        } catch (Exception unreadable) {
            return 0;
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /** Whether any of {@code icons} is painted inside this row's box. */
    private boolean rowCarriesIcon(WebElement row, java.util.List<WebElement> icons) {
        return iconInsideRow(row, icons) != null;
    }

    /** The icon painted inside this row's box, or null when the row has none. */
    private WebElement iconInsideRow(WebElement row, java.util.List<WebElement> icons) {
        try {
            org.openqa.selenium.Point at = row.getLocation();
            org.openqa.selenium.Dimension box = row.getSize();
            for (WebElement icon : icons) {
                org.openqa.selenium.Point ic = icon.getLocation();
                org.openqa.selenium.Dimension ib = icon.getSize();
                int cx = ic.getX() + ib.getWidth() / 2;
                int cy = ic.getY() + ib.getHeight() / 2;
                if (cx >= at.getX() && cx <= at.getX() + box.getWidth()
                        && cy >= at.getY() && cy <= at.getY() + box.getHeight()) {
                    return icon;
                }
            }
            return null;
        } catch (Exception stale) {
            return null;
        }
    }

    /** The first row's own delete icon. Anchored to a row it is painted inside: the unscoped
     *  match can return an icon outside the popup, and tapping that wiped a whole subscription. */
    private WebElement firstRowDeleteIcon() {
        java.util.List<WebElement> icons = driver.findElements(MACHINE_DELETE_ICONS);
        for (WebElement row : driver.findElements(MACHINE_ROWS_IN_POPUP)) {
            WebElement icon = iconInsideRow(row, icons);
            if (icon != null) return icon;
        }
        return null;
    }

    public int machinesWithDeleteIcon() {
        elementUtils.disableImplicitWait();
        try {
            java.util.List<WebElement> rows = driver.findElements(MACHINE_ROWS_IN_POPUP);
            java.util.List<WebElement> icons = driver.findElements(POPUP_ICON_BUTTONS);
            int withIcon = 0;
            for (WebElement row : rows) {
                org.openqa.selenium.Point at = row.getLocation();
                org.openqa.selenium.Dimension box = row.getSize();
                for (WebElement icon : icons) {
                    org.openqa.selenium.Point ic = icon.getLocation();
                    org.openqa.selenium.Dimension ib = icon.getSize();
                    int cx = ic.getX() + ib.getWidth() / 2;
                    int cy = ic.getY() + ib.getHeight() / 2;
                    if (cx >= at.getX() && cx <= at.getX() + box.getWidth()
                            && cy >= at.getY() && cy <= at.getY() + box.getHeight()) {
                        withIcon++;
                        break;
                    }
                }
            }
            return withIcon;
        } catch (Exception unreadable) {
            return 0;
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /** The "#CODE" of every machine currently listed in the subscription popup. */
    public java.util.List<String> subscribedMachineCodes() {
        elementUtils.disableImplicitWait();
        try {
            java.util.LinkedHashSet<String> codes = new java.util.LinkedHashSet<>();
            for (WebElement row : driver.findElements(MACHINE_ROWS_IN_POPUP)) {
                String desc = String.valueOf(row.getAttribute("content-desc"));
                codes.add(desc.split("\n")[0].trim());
            }
            return new java.util.ArrayList<>(codes);
        } catch (Exception unreadable) {
            return java.util.Collections.emptyList();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /** Writes the popup's accessibility tree for a count that disagrees with the screen. */
    public String dumpSubscriptionPopup() {
        return dumpScreen("machine-subscription-count");
    }

    public boolean waitForMachineCountAtLeast(int n, int timeoutSecs) {
        return elementUtils.waitUntil("subscribed machine count", timeoutSecs, ElementUtils.POLL_STD,
                d -> readableCountAtLeast(n)) != null
                || Boolean.TRUE.equals(readableCountAtLeast(n));
    }

    /** Taps and VERIFIES the count drops — a delete that never happened must not report done. */
    public void deleteMachineFromSubscription() {
        int before = countSubscribedMachines();
        if (before <= 0) {
            throw new IllegalStateException(
                    "There are no machines in the subscription list to delete."
                    + " On screen: " + visibleMessages());
        }
        for (int attempt = 0; attempt < 3; attempt++) {
            WebElement icon;
            elementUtils.disableImplicitWait();
            try {
                icon = firstRowDeleteIcon();                       // re-find fresh each attempt
            } finally {
                elementUtils.restoreImplicitWait();
            }
            if (icon == null) {
                throw new org.openqa.selenium.NoSuchElementException(
                        "No delete icon on any subscribed machine row, so nothing could be"
                        + " removed. On screen: " + visibleMessages());
            }
            // Box first: a correction applied to a tap that was not mis-aimed is destructive here.
            try { tapElementRealistic(icon); } catch (Exception stale) { }
            if (waitForMachineCountAtMost(before - 1, 4)) return;

            // Only now does the paint correction apply. Guarded: if the popup goes, say so loudly.
            try { tapPaintCorrected(icon); } catch (Exception stale) { }
            if (!elementUtils.isPresent(MACHINE_SUBSCRIPTION_POPUP)) {
                throw new IllegalStateException(
                        "The delete tap closed the Machine Subscription popup instead of removing"
                        + " a row, so the subscription was discarded rather than edited."
                        + " On screen: " + visibleMessages());
            }
            if (waitForMachineCountAtMost(before - 1, 4)) return;      // tap registered
        }
        throw new IllegalStateException(
                "The subscribed machine count is still " + countSubscribedMachines()
                + " after three taps on the delete icon, so no machine was removed."
                + " On screen: " + visibleMessages());
    }

    /** Empties the subscription one row at a time. The tap follows the popup's paint gap, which
     *  GROWS as the list shrinks — docs/USER_MODULE_FACTS.md §1. */
    public void deleteAllMachinesFromSubscription() {
        int stuck = 0;
        for (int i = 0; i < 80 && stuck < 4; i++) {
            int before = subscribedCountOrUnknown();
            if (before == COUNT_UNKNOWN) {      // mid-render: look again, never call it finished
                stuck++;
                continue;
            }
            if (before == 0) {
                if (confirmedEmpty()) return;
                stuck++;                        // a blink, not an empty list — look again
                continue;
            }
            // ROW-ANCHORED, like deleteMachineFromSubscription. The raw locator is unscoped, so
            // with the popup's own rows gone it can return a clickable ImageView from the screen
            // behind — the search field's, which opens the KEYBOARD and takes the whole popup out
            // of the accessibility tree.
            WebElement icon;
            elementUtils.disableImplicitWait();
            try { icon = firstRowDeleteIcon(); }
            catch (Exception unreadable) { icon = null; }
            finally { elementUtils.restoreImplicitWait(); }
            if (icon == null) {
                keyboardUtils.dismissKeyboardWithoutBack();   // it hides the rows from the tree
                scrollToTopByGesture(6);
                stuck++;
                continue;
            }
            boolean boxIsTrustworthy;
            try {
                boxIsTrustworthy = Math.abs(dialogPaintOffsetY()) < icon.getSize().getHeight() / 2;
            } catch (Exception gone) {
                stuck++;
                continue;
            }
            if (!tapDeleteIcon(icon, boxIsTrustworthy)
                    && !tapDeleteIcon(icon, !boxIsTrustworthy)) {
                stuck++;
                continue;
            }
            stuck = 0;
        }
        keyboardUtils.dismissKeyboardWithoutBack();
        int left = countSubscribedMachines();
        if (left > 0) {
            throw new IllegalStateException(
                    "Deleting every machine stalled with " + left + " still subscribed, after"
                    + " four rounds that moved nothing. On screen: " + visibleMessages());
        }
    }

    /**
     * A zero backed by a SECOND, independent signal: no rows rendered either.
     *
     * The badge blinks to 0 while the popup re-renders after a deletion, with rows still listed.
     * deleteAll stopped on that blink and reported success, and the assertion that followed found
     * the list still populated — passing on some runs and failing on others.
     */
    private boolean confirmedEmpty() {
        elementUtils.disableImplicitWait();
        try {
            if (!driver.findElements(MACHINE_ROWS_IN_POPUP).isEmpty()) return false;
        } catch (Exception unreadable) {
            return false;
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return subscribedCountOrUnknown() == 0;
    }

    /** One delete tap, at the box or at the painted position, answered by the count dropping. */
    private boolean tapDeleteIcon(WebElement icon, boolean atTheBox) {
        int before = subscribedCountOrUnknown();
        if (before == COUNT_UNKNOWN) return false;
        try {
            if (atTheBox) tapCenter(icon); else tapPaintCorrected(icon);
        } catch (Exception gone) {
            return false;
        }
        return waitForMachineCountAtMost(before - 1, 5);
    }

    /** Polls until the subscribed-machine count drops to {@code n} or fewer (deletions register async). */
    public boolean waitForMachineCountAtMost(int n, int timeoutSecs) {
        return elementUtils.waitUntil("subscribed machine count", timeoutSecs, ElementUtils.POLL_STD,
                d -> readableCountAtMost(n)) != null
                || Boolean.TRUE.equals(readableCountAtMost(n));
    }

    /** Waits up to timeoutSecs for all machine rows to disappear — use after deleteAll. */
    public boolean waitForAllMachinesGone(int timeoutSecs) {
        return waitForMachineCountAtMost(0, timeoutSecs);
    }

    /** null while the count cannot be read, so a poll keeps waiting instead of calling it met. */
    private Boolean readableCountAtLeast(int n) {
        int count = subscribedCountOrUnknown();
        if (count == COUNT_UNKNOWN) return null;
        return count >= n ? Boolean.TRUE : null;
    }

    private Boolean readableCountAtMost(int n) {
        int count = subscribedCountOrUnknown();
        if (count == COUNT_UNKNOWN) return null;
        return count <= n ? Boolean.TRUE : null;
    }
}
