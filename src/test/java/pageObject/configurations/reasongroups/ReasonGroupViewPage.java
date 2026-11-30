package pageObject.configurations.reasongroups;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import utilities.Locators;

public class ReasonGroupViewPage extends ReasonGroupPage {

    public ReasonGroupViewPage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS
    // ═══════════════════════════════════════════════════════════

    protected static final By NAME_FIELD     = Locators.id("addAlarmGroup_nameField");
    protected static final By DESC_FIELD     = Locators.id("addAlarmGroup_descField");
    protected static final By GROUP_ID       = Locators.descriptionMatching("#AGA[0-9]+");
    protected static final By CREATED_AT     = Locators.descriptionMatching("[0-9]{2}-[0-9]{2}-[0-9]{4} [0-9]{2}:[0-9]{2}");
    protected static final By FORM_BUTTONS   = Locators.descriptionMatching("(Save|Submit)");

    public enum Field {
        NAME(NAME_FIELD, "Reason Group name"),
        DESCRIPTION(DESC_FIELD, "Reason Group description");

        final By locator;
        final String label;

        Field(By locator, String label) {
            this.locator = locator;
            this.label = label;
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  VIEW POPUP
    // ═══════════════════════════════════════════════════════════

    public boolean isViewPopupDisplayed() { return elementUtils.waitForPresence(VIEW_POPUP, 10); }

    public String popupGroupId() {
        WebElement id = elementUtils.waitForFirst(GROUP_ID, 10);
        return id == null ? null : attr(id, "content-desc");
    }

    public String waitForValue(Field field, String expected) {
        return poll(10, () -> attr(required(field.locator, field.label + " field", 10), "text").trim(), expected::equals);
    }

    public String hint(Field field) {
        return attr(required(field.locator, field.label + " field", 10), "hint");
    }

    public boolean isReadOnly(Field field) {
        WebElement node = required(field.locator, field.label + " field", 10);
        return !node.isEnabled() && !"android.widget.EditText".equals(attr(node, "className"));
    }

    public void tapField(Field field) {
        actionHelper.tapElementRealistic(required(field.locator, field.label + " field", 10));
    }

    public boolean isKeyboardOpenWithin(int timeoutSecs) {
        return poll(timeoutSecs, keyboardUtils::isKeyboardVisible, Boolean::booleanValue);
    }

    public boolean isLabelShown(String label) {
        return elementUtils.waitForPresence(AppiumBy.accessibilityId(label), 5);
    }

    public boolean isCreationDateShown() {
        return elementUtils.waitForPresence(CREATED_AT, 5);
    }

    public boolean hasFormButton() {
        return !findAll(FORM_BUTTONS).isEmpty();
    }

    public void closeViewPopup() {
        tapCloseX("the View Reason Group close X");
    }

    public boolean waitForViewPopupClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(VIEW_POPUP, timeoutSecs);
    }
}
