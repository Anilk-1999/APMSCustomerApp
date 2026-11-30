package pageObject.configurations.rawmaterials;

import io.appium.java_client.android.AndroidDriver;

public class RawMaterialUpdatePage extends RawMaterialViewPage {

    public RawMaterialUpdatePage(AndroidDriver driver) { super(driver); }

    public void openEditFor(String name) {
        searchRecord(name);
        swipeRowOpen(name);
        if (!isRowEditVisible()) {
            throw new IllegalStateException(
                    "Swiping \"" + name + "\" revealed no Edit button. On screen: " + visibleMessages());
        }
        clickRowEdit();
    }

    public boolean waitForUpdateSaved() { return waitForSaved(EDIT_POPUP); }
}
