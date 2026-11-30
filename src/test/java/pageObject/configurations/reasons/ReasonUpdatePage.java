package pageObject.configurations.reasons;

import io.appium.java_client.android.AndroidDriver;

public class ReasonUpdatePage extends ReasonCreatePage {

    public ReasonUpdatePage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════════
    //  EDIT POPUP
    // ═══════════════════════════════════════════════════════════

    public boolean isEditPopupDisplayed() { return elementUtils.waitForPresence(EDIT_POPUP, 10); }

    public boolean waitForUpdateSuccess(int timeoutSecs) {
        return waitForPopupToGiveWayToList(EDIT_POPUP, SUBMIT_BTN, timeoutSecs);
    }
}
