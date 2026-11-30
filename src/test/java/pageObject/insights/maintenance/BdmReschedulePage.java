package pageObject.insights.maintenance;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import utilities.Locators;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Reschedule a Breakdown (BDM): the card's Reschedule action, the "BDM Reschedule" popup, and the Reschedule History
 * of a rescheduled BDM's view (Maintenance > Rescheduled > BDM).
 */
public class BdmReschedulePage extends BdmCreatePage {

    public BdmReschedulePage(AndroidDriver driver) { super(driver); }

    // ═══════════════════════════════════════════════════════
    //  LOCATORS
    // ═══════════════════════════════════════════════════════

    private static final By REMARKS = Locators.id("reschedulePop_remarksField");
    private static final By UPDATE = Locators.id("reschedulePop_submitBtn");
    private static final By CLOSE = Locators.id("reschedulePop_closeBtn");
    private static final By HISTORY_ENTRY = Locators.descriptionContaining("Rescheduled To");

    // ═══════════════════════════════════════════════════════
    //  BDM RESCHEDULE POPUP
    // ═══════════════════════════════════════════════════════

    public void openReschedulePopup(String cause) { openCardAction(cause, "Reschedule"); }

    public boolean isPopupClosed() {
        return elementUtils.waitUntilTrue("BDM Reschedule closed", 10, () -> !elementUtils.isPresent(RESCHEDULE_POPUP));
    }

    public boolean showsRequestNumber(String requestNumber) {
        return elementUtils.waitForPresence(Locators.description("#" + requestNumber), 5);
    }

    public boolean isCloseShown() { return elementUtils.waitForPresence(CLOSE, 5); }

    public void typeRemarks(String text) { typeInto(REMARKS, "Remarks *", text); }

    public List<String> update() {
        return submitAndRead(UPDATE, "Update", RESCHEDULE_POPUP);
    }

    public void doubleTapUpdate() {
        WebElement update = elementUtils.waitForFirst(UPDATE, 5);
        if (update == null) throw new org.openqa.selenium.NoSuchElementException("Update is not on screen. On screen: " + visibleMessages());
        doubleClickGestureElement(update);
    }

    public void closePopup() { tapRequired(CLOSE, "the BDM Reschedule X"); }

    public void tapOutsidePopup() {
        WebElement title = elementUtils.waitForFirst(RESCHEDULE_POPUP, 5);
        if (title == null) throw new IllegalStateException("The BDM Reschedule popup is not open. On screen: " + visibleMessages());
        tapAtRealistic(screenSize().getWidth() / 2, Math.max(utilities.DeviceMetrics.statusBarHeight(driver) + 40, title.getRect().getY() / 2));
    }

    /**
     * Closes the keyboard with ESC alone, then proves the popup is still open with no exit Confirmation. qa.61 asks "Are
     * you sure you want to exit?" for a tap outside the popup with data in it, and for a Back key that reaches it: the
     * shared helper's outside tap / hideKeyboard's ESC-then-Back did that on the 4th reschedule (rerun 4); a tap on the
     * popup's own captions does not take the focus off the field (rerun 5b). ESC is what closed it in moves 1-3.
     */
    @Override
    protected void closeKeyboardBeforeReadBack(String about) {
        if (!keyboardUtils.isKeyboardVisible()) return;
        driver.executeScript("mobile: pressKey", java.util.Map.of("keycode", 111));
        boolean gone = keyboardUtils.waitForKeyboardGone(3);
        if (elementUtils.isPresent(CONFIRMATION) || !elementUtils.isPresent(RESCHEDULE_POPUP)) {
            throw new IllegalStateException("ESC to close the keyboard " + (elementUtils.isPresent(CONFIRMATION) ? "raised the exit Confirmation"
                    : "closed the BDM Reschedule popup") + " before " + about + ". On screen: " + visibleMessages());
        }
        if (!gone) {
            throw new IllegalStateException("The keyboard stayed up 3 s after ESC in the BDM Reschedule popup, before " + about
                    + "; while it is up the widgets beneath it are missing from the accessibility tree. On screen: " + visibleMessages());
        }
    }

    @Override
    protected boolean revealAfterTyping(By locator) { return elementUtils.waitForPresence(locator, 5); }

    public void rescheduleFromTracker(String cause, String remarks) {
        clickTrackerTile("Upcoming");
        openTab("Upcoming", "Breakdown (BDM)");
        swipeCard(cause, true);
        openReschedulePopup(cause);
        pickDateOf("Reschedule Date *", LocalDate.now().plusDays(2));
        pickDateOf("Maintenance Stop Date & Time *", LocalDate.now().plusDays(3));
        typeRemarks(remarks);
        update();
        if (!isPopupClosed()) throw new IllegalStateException("Rescheduling \"" + cause + "\" left the popup open. On screen: " + visibleMessages());
        clickListBack();
        if (!isTrackerDisplayed()) throw new IllegalStateException("Back from Upcoming did not reach the tracker. On screen: " + visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  RESCHEDULE HISTORY OF THE VIEW
    // ═══════════════════════════════════════════════════════

    /**
     * Build 1.0.25 (emulator, 27 Nov): each Reschedule History entry is separate lines with no captions - when it was
     * moved ("27 Nov 2026 14:18"), who ("Anil Kumar M"), the old date, "----", the new date, then the remarks. Read under
     * the "Reschedule History" heading and returned in the older one-block order (old date, "Scheduled", new date,
     * "Rescheduled To", who, when, remarks), so the steps read it the same way. The newest entry wins; null when none.
     */
    private HistoryEntry latestSplitEntry() {
        List<utilities.ScreenSnapshot.Node> nodes = utilities.ScreenSnapshot.read(driver);
        int start = -1;
        for (int i = 0; i < nodes.size(); i++) if (nodes.get(i).desc().trim().equals("Reschedule History")) start = i;
        if (start < 0) return null;
        List<String> labels = new ArrayList<>();
        for (int i = start + 1; i < nodes.size(); i++) {
            utilities.ScreenSnapshot.Node n = nodes.get(i);
            String d = n.desc().trim();
            if (n.id().endsWith("startBtn") || d.equals("Start")) break;
            if (d.isEmpty() || !n.id().isEmpty() || d.matches("\\d+")) continue;   // the count badge, the toggle
            labels.add(d);
        }
        HistoryEntry latest = null;
        LocalDateTime newest = null;
        for (int i = 0; i + 4 < labels.size(); i++) {
            if (!labels.get(i + 3).matches("-+")) continue;
            LocalDateTime when;
            try {
                when = LocalDateTime.parse(labels.get(i), BdmTestData.STAMP);
            } catch (java.time.format.DateTimeParseException notAnEntry) {
                continue;
            }
            String remarks = "";
            if (i + 5 < labels.size()) {
                try {
                    LocalDateTime.parse(labels.get(i + 5), BdmTestData.STAMP);   // the next entry starts here
                } catch (java.time.format.DateTimeParseException text) {
                    remarks = labels.get(i + 5);
                }
            }
            if (newest == null || when.isAfter(newest)) {
                newest = when;
                latest = new HistoryEntry(List.of(labels.get(i + 2), "Scheduled", labels.get(i + 4), "Rescheduled To",
                        labels.get(i + 1), labels.get(i), remarks));
            }
        }
        return latest;
    }

    public record HistoryEntry(List<String> lines) {
        public String valueAbove(String caption) {
            int at = lines.indexOf(caption);
            return at > 0 ? lines.get(at - 1) : "";
        }
        public String by() { return lines.get(4); }
        public String when() { return lines.get(5); }
        public String remarks() { return String.join("\n", lines.subList(6, lines.size())); }
    }

    public HistoryEntry latestHistoryEntry() {
        // build 1.0.25 draws an entry as separate lines without captions (see latestSplitEntry)
        if (!elementUtils.waitForPresence(HISTORY_ENTRY, 3)) {
            HistoryEntry split = latestSplitEntry();
            if (split != null) return split;
        }
        List<String> latest = List.of();
        LocalDateTime newest = null;
        for (WebElement e : elementUtils.waitForAll(HISTORY_ENTRY, 8)) {
            List<String> lines = new ArrayList<>();
            for (String line : String.valueOf(e.getAttribute("content-desc")).split("\n")) lines.add(line.trim());
            if (lines.size() < 6) continue;
            LocalDateTime when = LocalDateTime.parse(lines.get(5), BdmTestData.STAMP);
            if (newest == null || when.isAfter(newest)) {
                newest = when;
                latest = lines;
            }
        }
        return latest.size() >= 7 ? new HistoryEntry(latest) : null;
    }
}
