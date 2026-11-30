package pageObject.configurations.machines;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;

/**
 * The machine list and the read-only View machine screen.
 */
public class MachineViewPage extends MachineCreatePage {

    public MachineViewPage(AndroidDriver driver) { super(driver); }


    /** Drags a row a SHORT way left — not far enough to reveal the row actions. */
    public void partiallySwipeRecord(WebElement row) {
        org.openqa.selenium.Rectangle r = row.getRect();
        int y = r.getY() + r.getHeight() / 2;
        int startX = r.getX() + (int) (r.getWidth() * 0.85);
        int endX = startX - (int) (r.getWidth() * 0.15);     // a sixth of the row: below the threshold
        driver.executeScript("mobile: dragGesture", java.util.Map.of(
                "startX", startX, "startY", y, "endX", endX, "endY", y, "speed", 800));
    }

    /** True while the swipe-revealed Delete action is on screen. */
    public boolean isDeleteActionRevealed() {
        return elementUtils.isPresent(AppiumBy.accessibilityId("Delete"));
    }

    /** True once the named record is no longer listed — the search must already be showing. */
    public boolean isRecordGoneFromList(String name) {
        return !isRecordVisibleInList(name);
    }
    public boolean isViewScreenDisplayed() { return elementUtils.waitForPresence(VIEW_SCREEN, 12); }

    /**
     * Taps Machine Name and tries to type. On the read-only View screen the proof is the KEYBOARD:
     * UiAutomator2 writes straight into the accessibility node, so the field's text is not evidence.
     */
    public void tryToEditMachineName(String attempt) {
        // Wait: the View screen paints its header before its body.
        WebElement field = elementUtils.waitForFirst(NAME_ANY, 15);
        if (field == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "Machine Name field is not on the View screen. On screen: " + visibleMessages());
        }
        editAttemptOpenedKeyboard = false;
        try {
            tapCenter(field);
            editAttemptOpenedKeyboard = keyboardUtils.isKeyboardVisible();
            field.sendKeys(attempt);
        } catch (Exception readOnly) {
            // A read-only field refusing keystrokes is exactly the wanted behaviour.
        }
        // The flag is captured, so clear the keyboard before the next step has to read the screen.
        keyboardUtils.dismissKeyboardWithoutBack();
    }

    /** True when the last {@link #tryToEditMachineName} tap put the field into edit mode. */
    public boolean didEditAttemptOpenKeyboard() { return editAttemptOpenedKeyboard; }

    /** True when {@code value} appears on the read-only View Machine screen, as @text or content-desc. */
    public boolean isValueShownOnView(String value) {
        if (value == null || value.trim().isEmpty()) return false;
        String v = value.trim();
        return elementUtils.waitForPresence(AppiumBy.androidUIAutomator(
                    "new UiSelector().textContains(\"" + v + "\")"), 10)
            || elementUtils.isPresentByUIAutomator("new UiSelector().descriptionContains(\"" + v + "\")");
    }
    public String getMachineIdText() {
        WebElement el = elementUtils.firstOrNull(MACHINE_ID);
        try { return el != null ? el.getAttribute("content-desc") : ""; } catch (Exception e) { return ""; }
    }

    public boolean isFormScrollable() {
        // The scroll container is not always an android.widget.ScrollView; accept any scrollable=true.
        return elementUtils.isPresent(FORM_SCROLLVIEW)
            || elementUtils.isPresentByUIAutomator("new UiSelector().scrollable(true)");
    }

    public boolean waitForViewScreenClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(AppiumBy.androidUIAutomator(
                        "new UiSelector().descriptionContains(\"View Machine\")"), timeoutSecs)
                || !elementUtils.isPresent(VIEW_SCREEN);
    }

    /** True if the open sheet has at least one selectable row rendered. */
    public boolean sheetHasRows(String title) { return elementUtils.waitForPresence(sheetRows(title), 6); }
}
