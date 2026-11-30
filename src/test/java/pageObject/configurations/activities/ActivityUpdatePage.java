package pageObject.configurations.activities;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.WebElement;

/**
 * The Edit activity screen. Editing reuses the Add form, so this extends
 * {@link ActivityCreatePage} and holds only what editing adds.
 */
public class ActivityUpdatePage extends ActivityCreatePage {

    public ActivityUpdatePage(AndroidDriver driver) { super(driver); }


    public void clearActivityNameField() {
        WebElement field = popupField(ACTIVITY_NAME_FIELD, 0);
        if (field == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "Activity Name field not found to clear — the popup is not exposing its fields");
        }
        keyboardUtils.clearField(field);   // click + clear + backspace what clear() leaves behind
    }
}
