package pageObject.configurations.spares;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;

public class SpareViewPage extends SpareCreatePage {

    public SpareViewPage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════════
    //  VIEW POPUP
    // ═══════════════════════════════════════════════════════════

    public boolean isViewPopupDisplayed() { return elementUtils.waitForPresence(VIEW_POPUP, 10); }

    public int getViewPopupCount() { return findAll(VIEW_POPUP).size(); }

    public void doubleTapRecord(String name, String id) {
        WebElement row = rowElement(name, id, 10);
        if (row == null) throw new NoSuchElementException("Spare " + name + " " + id + " not found in the list");
        doubleClickGestureElement(row);
    }

    // ═══════════════════════════════════════════════════════════
    //  READ-ONLY CHECKS
    // ═══════════════════════════════════════════════════════════

    public boolean isFormButtonPresent() {
        return elementUtils.isPresent(SUBMIT_BTN) || !findAll(AppiumBy.accessibilityId("Save")).isEmpty()
                || !findAll(AppiumBy.accessibilityId("Submit")).isEmpty();
    }
}
