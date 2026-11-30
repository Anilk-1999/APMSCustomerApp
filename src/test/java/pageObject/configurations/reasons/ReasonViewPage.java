package pageObject.configurations.reasons;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;

import java.util.List;

public class ReasonViewPage extends ReasonCreatePage {

    public ReasonViewPage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════════
    //  VIEW POPUP
    // ═══════════════════════════════════════════════════════════

    public boolean isViewPopupDisplayed() { return elementUtils.waitForPresence(VIEW_POPUP, 10); }

    public boolean isDropdownReadOnly(Dropdown dropdown) {
        return !isDropdownClickable(dropdown);
    }

    public boolean isStopTriggerReadOnly() {
        return !isStopTriggerEnabled();
    }

    public void tapDropdownWithoutExpectingMenu(Dropdown dropdown) {
        tapRealistic(dropdown.locator, dropdown.label + " in View", 5);
    }

    public void tapFirstReasonType() {
        List<WebElement> chips = typeChips();
        if (chips.isEmpty()) throw new NoSuchElementException("View Reason lists no Reason Type to tap");
        actionHelper.tapElementRealistic(chips.get(0));
    }

    public void tapTimeoutSwitchInView() {
        boolean before = isTimeoutOn();
        tapRealistic(TIMEOUT_SWITCH, "the Timeout switch in View", 5);
        poll(3, this::isTimeoutOn, on -> on != before);
    }
}
