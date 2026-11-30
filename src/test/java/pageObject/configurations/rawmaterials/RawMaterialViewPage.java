package pageObject.configurations.rawmaterials;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.WebElement;

public class RawMaterialViewPage extends RawMaterialCreatePage {

    public RawMaterialViewPage(AndroidDriver driver) { super(driver); }

    public boolean isNameEditable()        { return isEditable(NAME_INPUT); }

    public boolean isDescriptionEditable() { return isEditable(DESC_INPUT); }

    private boolean isEditable(org.openqa.selenium.By field) {
        WebElement node = elementUtils.waitForFirst(field, 8);
        if (node == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "The field is not on the View popup. On screen: " + visibleMessages());
        }
        return "android.widget.EditText".equals(attribute(node, "class"))
            && "true".equals(attribute(node, "enabled"));
    }
}
