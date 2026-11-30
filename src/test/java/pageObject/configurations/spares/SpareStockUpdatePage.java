package pageObject.configurations.spares;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import utilities.Locators;

import java.util.Arrays;

/**
 * The Spare Stock Update popup: a long press on a row opens the "Action Menus" sheet, whose one action opens it.
 * Spare Name, Part No and Current Stock are shown disabled; New Update Stock and Remarks are the only inputs.
 */
public class SpareStockUpdatePage extends SpareCreatePage {

    public SpareStockUpdatePage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS
    // ═══════════════════════════════════════════════════════════

    protected static final By ACTION_MENU         = AppiumBy.accessibilityId("Action Menus");
    protected static final By ACTION_MENU_SCRIM   = Locators.SCRIM;
    protected static final By STOCK_UPDATE_ACTION = Locators.id("mainBottomSheet_stockUpdate");

    static final By STOCK_POPUP = AppiumBy.accessibilityId("Spare Stock Update");

    protected static final By STOCK_UOM      = Locators.id("stockUpdate_uomDropdown");
    protected static final By STOCK_SAVE     = Locators.id("stockUpdate_saveBtn");

    public enum StockField {
        SPARE_NAME("Spare Name", Locators.id("stockUpdate_spareNameField")),
        PART_NO("Part No", Locators.id("stockUpdate_partNoField")),
        CURRENT_STOCK("Current Stock", Locators.id("stockUpdate_currentStockField")),
        NEW_STOCK("New Update Stock", Locators.id("stockUpdate_updateStockField")),
        REMARKS("Remarks", Locators.id("stockUpdate_remarksField"));

        public final String label;
        final By locator;

        StockField(String label, By locator) {
            this.label = label;
            this.locator = locator;
        }

        public static StockField of(String label) {
            return Arrays.stream(values()).filter(f -> f.label.equals(label)).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("No Stock Update field is called '" + label + "'"));
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  LONG PRESS + ACTION MENU
    // ═══════════════════════════════════════════════════════════

    public void longPressRecord(String name, String id) {
        WebElement row = rowElement(name, id, 10);
        if (row == null) throw new NoSuchElementException("Spare " + name + " " + id + " not found to long-press");
        longPress(row);
        if (elementUtils.waitForPresence(STOCK_UPDATE_ACTION, 4)) return;
        WebElement again = rowElement(name, id, 5);
        if (again == null) throw new IllegalStateException("Spare row '" + name + "' vanished after the first long press");
        longPress(again);
        if (!elementUtils.waitForPresence(STOCK_UPDATE_ACTION, 4)) {
            throw new IllegalStateException("Two long presses on '" + name + "' did not open the Action Menus. On screen: " + labelsOnScreen());
        }
    }

    public boolean isActionMenuDisplayed() {
        return elementUtils.waitForPresence(ACTION_MENU, 5) && elementUtils.isPresent(STOCK_UPDATE_ACTION);
    }

    public String stockUpdateActionLabel() {
        WebElement action = elementUtils.waitForFirst(STOCK_UPDATE_ACTION, 5);
        return action == null ? null : action.getAttribute("content-desc");
    }

    public void clickStockUpdateAction() {
        tapRealistic(STOCK_UPDATE_ACTION, "Stock Update in the Action Menus", 5);
        if (!elementUtils.waitForPresence(STOCK_POPUP, 15)) {
            throw new IllegalStateException("Spare Stock Update did not open from the Action Menus. On screen: " + labelsOnScreen());
        }
        if (poll(10, () -> value(StockField.SPARE_NAME), v -> !v.isEmpty()).isEmpty()) {
            throw new IllegalStateException("Spare Stock Update opened but its Spare Name never loaded");
        }
    }

    /** The scrim is the sheet's only exit; tap it above the sheet, below the status bar. */
    public void dismissActionMenu() {
        WebElement sheetTitle = required(ACTION_MENU, "the Action Menus sheet", 5);
        int y = Math.max(statusBarHeight() + 40, sheetTitle.getRect().getY() - 200);
        actionHelper.tapAtRealistic(screenSize().getWidth() / 2, y);
        if (!elementUtils.waitForAbsence(ACTION_MENU, 6)) {
            throw new IllegalStateException("The Action Menus sheet stayed open after tapping the scrim above it");
        }
    }

    public boolean waitForActionMenuClosed(int timeoutSecs) { return elementUtils.waitForAbsence(ACTION_MENU, timeoutSecs); }

    // ═══════════════════════════════════════════════════════════
    //  STOCK UPDATE POPUP
    // ═══════════════════════════════════════════════════════════

    public String value(StockField field) {
        String text = required(field.locator, field.label + " field", 10).getText();
        return text == null ? "" : text;
    }

    public String hint(StockField field) {
        return required(field.locator, field.label + " field", 10).getAttribute("hint");
    }

    public String waitForHint(StockField field, java.util.function.Predicate<String> done, int timeoutSecs) {
        String hint = poll(timeoutSecs, () -> hint(field), done);
        if (done.test(hint)) return hint;
        closeKeyboard();
        return poll(3, () -> hint(field), done);
    }

    public String typeInto(StockField field, String value) {
        keyboardUtils.clearAndType(required(field.locator, field.label + " field", 10), value);
        return value(field);
    }

    public void clear(StockField field) {
        keyboardUtils.clearField(required(field.locator, field.label + " field", 10));
        String left = value(field);
        if (!left.isEmpty()) {
            throw new IllegalStateException(field.label + " could not be cleared, it still holds: " + left);
        }
    }

    public boolean isEditable(StockField field) {
        WebElement node = required(field.locator, field.label + " field", 10);
        return node.isEnabled() && "android.widget.EditText".equals(node.getAttribute("className"));
    }

    public boolean isReadOnly(StockField field) {
        WebElement node = required(field.locator, field.label + " field", 10);
        return !node.isEnabled() && !"android.widget.EditText".equals(node.getAttribute("className"));
    }

    /** The Stock Update UOM is a Button left enabled but not clickable, so it opens no dropdown. */
    public boolean isStockUomReadOnly() {
        return !"true".equals(required(STOCK_UOM, "the Stock Update UOM", 10).getAttribute("clickable"));
    }

    public void tapField(StockField field) {
        tapRealistic(field.locator, field.label + " field", 10);
    }

    /** "UOM\nKilo grams". */
    public String stockUomValue() {
        String desc = required(STOCK_UOM, "the Stock Update UOM", 10).getAttribute("content-desc");
        String[] lines = desc == null ? new String[0] : desc.split("\n");
        return lines.length > 1 ? lines[1].trim() : "";
    }

    public void clickSaveButton() {
        closeKeyboard();
        tapRealistic(STOCK_SAVE, "Save in Spare Stock Update", 10);
    }

    public void clickSaveButtonMultipleTimes() {
        closeKeyboard();
        WebElement button = elementUtils.waitForFirst(STOCK_SAVE, 10);
        if (button == null) button = required(STOCK_SAVE, "Save in Spare Stock Update", 2);
        doubleClickGestureElement(button);
    }

    public String saveButtonCaption() {
        WebElement button = elementUtils.waitForFirst(STOCK_SAVE, 10);
        return button == null ? null : button.getAttribute("content-desc");
    }

    public boolean waitForStockUpdateSuccess(int timeoutSecs) {
        return waitForPopupToGiveWayToList(STOCK_POPUP, STOCK_SAVE, timeoutSecs);
    }
}
