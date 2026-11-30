package pageObject.configurations.shifts;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.WebElement;

public class ShiftUpdatePage extends ShiftCreatePage {

    public ShiftUpdatePage(AndroidDriver driver) { super(driver); }

    public boolean isShiftIdVisible() { return elementUtils.waitForPresence(SHIFT_ID_FIELD, 5); }

    public void deleteFirstBreak() {
        int before = breakCount();
        if (before == 0) {
            throw new RuntimeException("The shift shows no breaks, so none can be removed.");
        }
        if (!tapDeleteIconUntilConfirmationOpens()) {
            throw new RuntimeException("Tapped the break's delete icon at its reported position "
                    + "and at offsets around it, but no Delete Confirmation appeared. On screen: "
                    + visibleMessages());
        }

        confirmDeleteInPopup();
        if (!waitForDeleteConfirmationClosed(10)) {
            throw new RuntimeException("The Delete Confirmation popup is still up after pressing "
                    + "Delete, so the break was not removed.");
        }
        if (!waitForBreakCountBelow(before, 8)) {
            throw new RuntimeException("The deletion was confirmed but the shift still shows "
                    + breakCount() + " break(s), the same as before.");
        }
    }

    private boolean tapDeleteIconUntilConfirmationOpens() {
        WebElement icon = elementUtils.firstOrNull(BREAK_DELETE_ICONS);
        if (icon == null) {
            throw new RuntimeException("No break delete icon on the popup, so no break could be "
                    + "removed. The break rows hold: " + describeBreakRowChildren());
        }
        tapElementRealistic(icon);
        if (waitForDeleteConfirmation(5)) return true;

        int gap = actionBarPaintGap();
        int[] offsets = gap != 0 ? new int[] {-gap, gap} : new int[] {-40, 40, -80, 80};
        for (int offset : offsets) {
            WebElement retry = elementUtils.firstOrNull(BREAK_DELETE_ICONS);
            if (retry == null) return false;
            org.openqa.selenium.Rectangle box = retry.getRect();
            int x = box.getX() + box.getWidth() / 2;
            int y = box.getY() + box.getHeight() / 2 + offset;
            System.out.println("[Shift] The break's delete icon did not raise the confirmation at "
                    + "its reported position; retrying at y=" + y + ".");
            tapAt(x, y);
            if (waitForDeleteConfirmation(4)) return true;
        }
        return false;
    }

    protected String describeBreakRowChildren() {
        StringBuilder sb = new StringBuilder();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement node : driver.findElements(ANY_BREAK_NODE)) {
                sb.append("[id=\"").append(node.getAttribute("resource-id")).append("\" ")
                  .append(node.getAttribute("class"))
                  .append(" desc=\"")
                  .append(String.valueOf(node.getAttribute("content-desc")).replace('\n', '/'))
                  .append("\"] ");
            }
            if (sb.length() == 0) return "<the form publishes no node with 'break' in its id>";
        } catch (RuntimeException unreadable) {
            sb.append("<could not read the rows: ").append(unreadable.getMessage()).append(">");
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return sb.toString();
    }
}
