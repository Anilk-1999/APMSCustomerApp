package pageObject.configurations.productgroups;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;

public class ProductGroupUpdatePage extends ProductGroupCreatePage {

    public ProductGroupUpdatePage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════════
    //  SWIPE + EDIT
    // ═══════════════════════════════════════════════════════════

    public void swipeRecordRightToLeft(String name, String id) {
        WebElement row = rowElement(name, id, 10);
        if (row == null) throw new NoSuchElementException("Product Group " + name + " " + id + " not found to swipe");
        swipeRightToLeft(row);
        if (elementUtils.waitForPresence(ROW_EDIT, 3)) return;
        WebElement again = rowElement(name, id, 5);
        if (again == null) throw new IllegalStateException("Product Group row '" + name + "' vanished after the first swipe");
        swipeRightToLeft(again);
        if (!elementUtils.waitForPresence(ROW_EDIT, 3)) {
            throw new IllegalStateException("Two swipes on '" + name + "' did not reveal Edit");
        }
    }

    public boolean areSwipeActionsShown() {
        return elementUtils.waitForPresence(ROW_EDIT, 3) && elementUtils.isPresent(ROW_DELETE);
    }

    public void clickEditOnSwipedRow() {
        tapRealistic(ROW_EDIT, "Edit action on the swiped Product Group row", 10);
        if (!elementUtils.waitForPresence(EDIT_POPUP, 15)) {
            throw new IllegalStateException("Edit Product Group popup did not open after tapping Edit");
        }
        waitForValuesLoaded();
    }

    public boolean waitForUpdateSuccess(int timeoutSecs) {
        return waitForPopupToGiveWayToList(EDIT_POPUP, timeoutSecs);
    }
}
