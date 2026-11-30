package pageObject.configurations.operators;

import io.appium.java_client.android.AndroidDriver;

/** The Edit Operator screen. Editing reuses the Add form, so this holds only what editing adds. */
public class OperatorUpdatePage extends OperatorCreatePage {

    public OperatorUpdatePage(AndroidDriver driver) { super(driver); }

    public void clearOperatorCodeField() {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Operator Code");
        clearFieldOrFail(OPERATOR_CODE_INPUT, "Operator Code");
    }
}
