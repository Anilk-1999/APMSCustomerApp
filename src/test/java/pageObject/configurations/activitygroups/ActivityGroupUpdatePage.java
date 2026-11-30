package pageObject.configurations.activitygroups;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.WebElement;

/**
 * The Edit activity group screen. Editing reuses the Add form, so this extends
 * {@link ActivityGroupCreatePage} and holds only what editing adds.
 */
public class ActivityGroupUpdatePage extends ActivityGroupCreatePage {

    public ActivityGroupUpdatePage(AndroidDriver driver) { super(driver); }


    public void clearFormNameField() {
        keyboardUtils.clearField(requiredField(FORM_NAME_FIELD, "Form Name field", 10));
    }

    public void replaceFormDescription(String description) {
        WebElement field = requiredField(FORM_DESC_FIELD, "Form Description field", 10);
        keyboardUtils.clearAndType(field, description);
    }
}
