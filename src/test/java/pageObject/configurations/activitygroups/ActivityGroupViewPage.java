package pageObject.configurations.activitygroups;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/**
 * The activity group list and the read-only View activity group screen.
 */
public class ActivityGroupViewPage extends ActivityGroupCreatePage {

    public ActivityGroupViewPage(AndroidDriver driver) { super(driver); }


    public void tapFormNameField() {
        requiredField(FORM_NAME_FIELD, "Form Name field", 10).click();
    }

    public void tapFormDescriptionField() {
        requiredField(FORM_DESC_FIELD, "Form Description field", 10).click();
    }

    public String getPopupActionLabel() {
        WebElement action = elementUtils.firstOrNull(SUBMIT_BTN);
        if (action == null) return null;
        try {
            String desc = action.getAttribute("content-desc");
            if (desc != null && !desc.isBlank()) return desc.trim();
            WebElement inner = action.findElement(By.className("android.widget.Button"));
            desc = inner.getAttribute("content-desc");
            return (desc == null || desc.isBlank()) ? null : desc.trim();
        } catch (Exception gone) {
            return null;
        }
    }

    public boolean isViewActivityGroupPopupDisplayed() {
        return elementUtils.waitForPresence(VIEW_POPUP, 10);
    }

    public boolean isPopupSubmitPresent() {
        String label = getPopupActionLabel();
        return "Submit".equalsIgnoreCase(label) || "Save".equalsIgnoreCase(label);
    }
}
