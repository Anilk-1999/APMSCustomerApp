package pageObject.configurations.operators;

import io.appium.java_client.android.AndroidDriver;
import utilities.Locators;

/** The Operator list and the read-only View Operator screen. */
public class OperatorViewPage extends OperatorCreatePage {

    public OperatorViewPage(AndroidDriver driver) { super(driver); }

    /** Creates an Operator and waits for the LIST before returning — creation returns as soon as
     *  the success banner fires, while the app is still on the form. */
    public String createOperatorAndConfirmSearchable() {
        String name = createOperatorAndReturnName();
        elementUtils.waitForPresence(Locators.BOTTOM_BAR_SEARCH, 15);
        return name;
    }
}
