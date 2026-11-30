package pageObject.configurations.machinegroups;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;

public class MachineGroupViewPage extends MachineGroupCreatePage {

    public MachineGroupViewPage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════════
    //  VIEW POPUP
    // ═══════════════════════════════════════════════════════════

    public boolean isViewPopupDisplayed() { return elementUtils.waitForPresence(VIEW_POPUP, 10); }

    public int getViewPopupCount() { return findAll(VIEW_POPUP).size(); }

    public void doubleTapRecordByName(String name) {
        WebElement row = rowElementByName(name, 10);
        if (row == null) throw new NoSuchElementException("Machine Group not found in list: " + name);
        doubleClickGestureElement(row);
    }

    public boolean isTextShown(String text) {
        return elementUtils.waitForPresence(AppiumBy.accessibilityId(text), 5);
    }

    // ═══════════════════════════════════════════════════════════
    //  READ-ONLY CHECKS
    // ═══════════════════════════════════════════════════════════

    public boolean isNameReadOnly() {
        WebElement field = required(NAME_FIELD, "Machine Group Name field", 10);
        return !field.isEnabled() && !"android.widget.EditText".equals(field.getAttribute("className"));
    }

    public void tapName() {
        tapRealistic(NAME_FIELD, "Machine Group Name field", 10);
    }

    public boolean isKeyboardShownWithin(int timeoutSecs) {
        return poll(timeoutSecs, keyboardUtils::isKeyboardVisible, Boolean::booleanValue);
    }

    public boolean isAddMachinesButtonPresent() { return !findAll(ADD_MACHINE).isEmpty(); }

    public boolean anyRemoveButton() { return !findAll(REMOVE_BUTTONS).isEmpty(); }

    public boolean isFormButtonPresent() {
        return elementUtils.isPresent(SUBMIT_BTN) || !findAll(AppiumBy.accessibilityId("Save")).isEmpty()
                || !findAll(AppiumBy.accessibilityId("Submit")).isEmpty();
    }
}
