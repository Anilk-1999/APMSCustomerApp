package pageObject.configurations.machines;

import io.appium.java_client.android.AndroidDriver;

/**
 * The Edit machine screen. Editing reuses the Add form, so this extends
 * {@link MachineCreatePage} and holds only what editing adds.
 */
public class MachineUpdatePage extends MachineCreatePage {

    public MachineUpdatePage(AndroidDriver driver) { super(driver); }

    public boolean isEditScreenDisplayed() { return elementUtils.waitForPresence(EDIT_SCREEN, 12); }
    public String getLicenseValue() { return dropdownValue(LICENSE_DROPDOWN); }

    /**
     * True once the Edit Machine screen has closed — the reliable "save accepted" signal.
     * After Save the app often returns to the list in SEARCH mode, where checking list controls lies.
     */
    public boolean waitForEditScreenClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(EDIT_SCREEN, timeoutSecs);
    }

    /** True once the Edit form has LOADED its record — the #MCA id renders only after it arrives. */
    public boolean waitForEditFormLoaded(int timeoutSecs) {
        return elementUtils.waitForPresence(MACHINE_ID, timeoutSecs);
    }
    public boolean isSaveVisible()   { return elementUtils.isPresent(SAVE_BTN); }
    public boolean isLocationFieldEditable()    { return isEditTextEditable(LOCATION_INPUT); }
    public boolean isMachineCodeFieldEditable() { return isEditTextEditable(CODE_INPUT); }
}
