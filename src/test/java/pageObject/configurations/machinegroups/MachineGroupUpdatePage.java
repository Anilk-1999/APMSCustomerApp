package pageObject.configurations.machinegroups;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;

import java.util.List;

public class MachineGroupUpdatePage extends MachineGroupCreatePage {

    public MachineGroupUpdatePage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════════
    //  SWIPE + EDIT
    // ═══════════════════════════════════════════════════════════

    public void swipeRecordRightToLeft(String name) {
        WebElement row = rowElementByName(name, 10);
        if (row == null) throw new NoSuchElementException("Machine Group not found to swipe: " + name);
        swipeRightToLeft(row);
        if (elementUtils.waitForPresence(ROW_EDIT, 3)) return;
        WebElement again = rowElementByName(name, 5);
        if (again == null) throw new IllegalStateException("Machine Group row '" + name + "' vanished after the first swipe");
        swipeRightToLeft(again);
        if (!elementUtils.waitForPresence(ROW_EDIT, 3)) {
            throw new IllegalStateException("Two swipes on '" + name + "' did not reveal Edit");
        }
    }

    public boolean areSwipeActionsShown() {
        return elementUtils.waitForPresence(ROW_EDIT, 3) && elementUtils.isPresent(ROW_DELETE);
    }

    public void clickEditOnSwipedRow() {
        tapRealistic(ROW_EDIT, "Edit action on the swiped Machine Group row", 10);
        if (!elementUtils.waitForPresence(EDIT_POPUP, 15)) {
            throw new IllegalStateException("Edit Machine Group popup did not open after tapping Edit");
        }
        waitForSavedMachinesToLoad();
    }

    protected void waitForSavedMachinesToLoad() {
        int count = poll(10, this::machineCountLabel, n -> n > 0);
        if (count <= 0) return;
        List<String> ids = poll(10, this::checklistMachineIds, l -> l.size() == count);
        if (ids.size() != count) {
            throw new IllegalStateException("Edit says " + count + " machines but lists " + ids.size() + ": " + ids);
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  EDITING THE SAVED VALUES
    // ═══════════════════════════════════════════════════════════

    public void clearName() {
        keyboardUtils.clearField(required(NAME_FIELD, "Machine Group Name field", 10));
        String left = nameValue();
        if (!left.isEmpty()) {
            throw new IllegalStateException("Machine Group Name could not be cleared, it still holds: " + left);
        }
    }

    public void removeEveryMachine() {
        for (int guard = 0; guard < 20; guard++) {
            List<String> ids = checklistMachineIds();
            if (ids.isEmpty()) break;
            removeMachine(ids.get(0));
        }
        if (!checklistMachineIds().isEmpty()) {
            throw new IllegalStateException("Machines are still listed after removing them all: " + checklistMachineIds());
        }
    }

    public boolean waitForUpdateSuccess(int timeoutSecs) {
        return waitForPopupToGiveWayToList(EDIT_POPUP, timeoutSecs);
    }
}
