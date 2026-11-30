package pageObject.configurations.healthparameters;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;

/** Edit Health: opened from a swiped row; the record id, the status chip and its Status Update confirmation. */
public class HealthParameterUpdatePage extends HealthParameterCreatePage {

    public HealthParameterUpdatePage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════════
    //  OPENING EDIT HEALTH
    // ═══════════════════════════════════════════════════════════

    public void swipeRow(String name) {
        WebElement row = rowElementAnywhere(name);
        if (row == null) throw new NoSuchElementException("Health Parameter '" + name + "' is not listed to swipe. Rows: " + renderedRows());
        swipeRightToLeft(row);
        if (elementUtils.waitForPresence(ROW_EDIT, 3)) return;
        WebElement again = rowElement(name, 5);
        if (again == null) throw new IllegalStateException("Row '" + name + "' vanished after the first swipe");
        swipeRightToLeft(again);
        if (!elementUtils.waitForPresence(ROW_EDIT, 3)) throw new IllegalStateException("Two swipes on '" + name + "' did not reveal Edit");
    }

    public boolean areSwipeActionsShown() {
        return elementUtils.waitForPresence(ROW_EDIT, 3) && present(ROW_DELETE)
                && attrOf(ROW_EDIT, "content-desc").equals("Edit") && attrOf(ROW_DELETE, "content-desc").equals("Delete");
    }

    public void clickEditOnSwipedRow() {
        tapRealistic(ROW_EDIT, "Edit on the swiped Health row", 8);
        if (!isScreenDisplayed("Edit Health")) {
            throw new IllegalStateException("Edit Health did not open. On screen: " + labelsOnScreen());
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  RECORD ID AND STATUS CHIP
    // ═══════════════════════════════════════════════════════════

    public String recordIdOnForm() {
        if (!present(RECORD_ID)) scrollFormToTop();
        WebElement id = elementUtils.waitForFirst(RECORD_ID, 8);
        return id == null ? "" : attr(id, "content-desc");
    }

    public String statusChip() {
        if (!present(STATUS_TOGGLE)) scrollFormToTop();
        WebElement chip = elementUtils.waitForFirst(STATUS_TOGGLE, 8);
        return chip == null ? "" : attr(chip, "content-desc");
    }

    public void tapStatusChip() {
        if (!present(STATUS_TOGGLE)) scrollFormToTop();
        tapRealistic(STATUS_TOGGLE, "the status chip", 8);
    }

    public boolean isStatusUpdateMessageShown(String message) {
        return present(utilities.Locators.descriptionContaining(message));
    }

    public void closeStatusUpdate() {
        tapRealistic(STATUS_UPDATE_CLOSE, "the Status Update X", 5);
        if (!elementUtils.waitForAbsence(STATUS_UPDATE, 5)) throw new IllegalStateException("Status Update stayed open after its X");
    }

    public void confirmStatusUpdate() {
        tapRealistic(STATUS_UPDATE_YES, "Yes, Change on Status Update", 5);
        if (!elementUtils.waitForAbsence(STATUS_UPDATE, 8)) throw new IllegalStateException("Status Update stayed open after Yes, Change");
    }
}
