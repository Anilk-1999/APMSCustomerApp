package pageObject.configurations.scraps;

import io.appium.java_client.android.AndroidDriver;

public class ScrapUpdatePage extends ScrapCreatePage {

    public ScrapUpdatePage(AndroidDriver driver) { super(driver); }

    public boolean isScrapIdVisible() { return elementUtils.waitForPresence(RECORD_ID, 10); }

    public boolean isScrapIdNonEditable() {
        return !"android.widget.EditText".equals(
                attribute(elementUtils.waitForFirst(RECORD_ID, 10), "class"));
    }

    public boolean isMatricsFixed()       { return doesDropdownStayShut(MATRICS); }

    public boolean isUomFixed()           { return doesDropdownStayShut(UOM); }
}
