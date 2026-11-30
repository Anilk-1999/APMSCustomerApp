package pageObject.configurations.productgroups;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;

public class ProductGroupViewPage extends ProductGroupCreatePage {

    public ProductGroupViewPage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════════
    //  VIEW POPUP
    // ═══════════════════════════════════════════════════════════

    public boolean isViewPopupDisplayed() { return elementUtils.waitForPresence(VIEW_POPUP, 10); }

    public int getViewPopupCount() { return findAll(VIEW_POPUP).size(); }

    public void doubleTapRecord(String name, String id) {
        WebElement row = rowElement(name, id, 10);
        if (row == null) throw new NoSuchElementException("Product Group " + name + " " + id + " not found in the list");
        doubleClickGestureElement(row);
    }

    // ═══════════════════════════════════════════════════════════
    //  READ-ONLY CHECKS
    // ═══════════════════════════════════════════════════════════

    public boolean isReadOnly(Field field) {
        WebElement node = required(field.locator, field.label + " field", 10);
        return !node.isEnabled() && !"android.widget.EditText".equals(node.getAttribute("className"));
    }

    public void tapField(Field field) {
        tapRealistic(field.locator, field.label + " field", 10);
    }

    public boolean isKeyboardShownWithin(int timeoutSecs) {
        return poll(timeoutSecs, keyboardUtils::isKeyboardVisible, Boolean::booleanValue);
    }

    public boolean isFormButtonPresent() {
        return elementUtils.isPresent(SUBMIT_BTN) || !findAll(AppiumBy.accessibilityId("Save")).isEmpty()
                || !findAll(AppiumBy.accessibilityId("Submit")).isEmpty();
    }
}
