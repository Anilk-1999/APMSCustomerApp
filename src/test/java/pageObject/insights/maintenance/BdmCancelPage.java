package pageObject.insights.maintenance;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import utilities.Locators;

import java.util.List;

/**
 * Cancel a Breakdown (BDM): the card's Cancel action, the "Cancel Record" popup, and the "Cancelled" section of a
 * cancelled BDM's view (Maintenance > Cancelled > View).
 */
public class BdmCancelPage extends BdmCreatePage {

    public BdmCancelPage(AndroidDriver driver) { super(driver); }

    // ═══════════════════════════════════════════════════════
    //  LOCATORS
    // ═══════════════════════════════════════════════════════

    private static final By YES_CANCEL = Locators.id("formCancel_confirmCancelBtn");
    private static final By CLOSE = Locators.id("formCancel_closeBtn");

    // ═══════════════════════════════════════════════════════
    //  CANCEL RECORD POPUP
    // ═══════════════════════════════════════════════════════

    public void openCancelPopup(String cause) { openCardAction(cause, "Cancel"); }

    public boolean isPopupClosed() {
        return elementUtils.waitUntilTrue("Cancel Record closed", 10, () -> !elementUtils.isPresent(CANCEL_POPUP));
    }

    public boolean showsRequestNumber(String requestNumber) {
        return elementUtils.waitForPresence(Locators.description("#:" + requestNumber), 5);
    }

    public boolean popupReads(String text) { return elementUtils.waitForPresence(Locators.description(text), 5); }

    public boolean isCloseShown() { return elementUtils.waitForPresence(CLOSE, 5); }

    public void typeReason(String text) { typeInto(CANCEL_REASON, "Reason to cancel *", text); }

    public List<String> yesCancel() {
        return submitAndRead(YES_CANCEL, "\"Yes, Cancel\"", CANCEL_POPUP);
    }

    public void doubleTapYesCancel() {
        WebElement yes = elementUtils.waitForFirst(YES_CANCEL, 5);
        if (yes == null) throw new org.openqa.selenium.NoSuchElementException("\"Yes, Cancel\" is not on screen. On screen: " + visibleMessages());
        doubleClickGestureElement(yes);
    }

    public void closePopup() { tapRequired(CLOSE, "the Cancel Record X"); }

    public void tapOutsidePopup() {
        WebElement title = elementUtils.waitForFirst(CANCEL_POPUP, 5);
        if (title == null) throw new IllegalStateException("The Cancel Record popup is not open. On screen: " + visibleMessages());
        tapAtRealistic(screenSize().getWidth() / 2, Math.max(utilities.DeviceMetrics.statusBarHeight(driver) + 40, title.getRect().getY() / 2));
    }

    @Override
    protected void closeKeyboardBeforeReadBack(String about) { keyboardUtils.requireKeyboardClosed(about); }

    @Override
    protected boolean revealAfterTyping(By locator) { return elementUtils.waitForPresence(locator, 5); }

    // ═══════════════════════════════════════════════════════
    //  CANCELLED SECTION OF THE VIEW
    // ═══════════════════════════════════════════════════════

    public List<String> cancelledSection() {
        List<String> lines = screenLines();
        for (int i = 0; i + 2 < lines.size(); i++) {
            if (lines.get(i).equals("Cancelled") && lines.get(i + 1).matches("\\d{2} \\w{3} \\d{4} \\d{2}:\\d{2}")) {
                int end = lines.indexOf("Activity Groups");
                return lines.subList(i + 1, end > i ? end : lines.size());
            }
        }
        return List.of();
    }

    public void cancelFromTracker(String cause, String reason) {
        clickTrackerTile("Upcoming");
        openTab("Upcoming", "Breakdown (BDM)");
        swipeCard(cause, true);
        openCancelPopup(cause);
        typeReason(reason);
        yesCancel();
        if (!isPopupClosed()) throw new IllegalStateException("Cancelling \"" + cause + "\" left the popup open. On screen: " + visibleMessages());
        clickListBack();
        if (!isTrackerDisplayed()) throw new IllegalStateException("Back from Upcoming did not reach the tracker. On screen: " + visibleMessages());
    }
}
