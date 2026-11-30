package pageObject.configurations.spares;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;

public class SpareUpdatePage extends SpareCreatePage {

    public SpareUpdatePage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════════
    //  SWIPE + EDIT
    // ═══════════════════════════════════════════════════════════

    public void swipeRecordRightToLeft(String name, String id) {
        WebElement row = rowElement(name, id, 10);
        if (row == null) throw new NoSuchElementException("Spare " + name + " " + id + " not found to swipe");
        swipeRightToLeft(row);
        if (elementUtils.waitForPresence(ROW_EDIT, 3)) return;
        WebElement again = rowElement(name, id, 5);
        if (again == null) throw new IllegalStateException("Spare row '" + name + "' vanished after the first swipe");
        swipeRightToLeft(again);
        if (!elementUtils.waitForPresence(ROW_EDIT, 3)) {
            throw new IllegalStateException("Two swipes on '" + name + "' did not reveal Edit");
        }
    }

    public boolean isRowEditShown()   { return elementUtils.waitForPresence(ROW_EDIT, 3); }
    public boolean isRowDeleteShown() { return elementUtils.waitForPresence(ROW_DELETE, 3); }

    public void clickEditOnSwipedRow() {
        tapRealistic(ROW_EDIT, "Edit action on the swiped Spare row", 10);
        if (!elementUtils.waitForPresence(EDIT_POPUP, 15)) {
            throw new IllegalStateException("Edit Spare popup did not open after tapping Edit");
        }
        waitForValuesLoaded();
    }

    public boolean waitForUpdateSuccess(int timeoutSecs) {
        return waitForPopupToGiveWayToList(EDIT_POPUP, SUBMIT_BTN, timeoutSecs);
    }
}
