package pageObject.configurations.operators;

import io.appium.java_client.android.AndroidDriver;

/** An Operator's machine subscription, reached by long-pressing its row and picking the
 *  subscription from the action menu. */
public class OperatorMachineSubscriptionPage extends OperatorViewPage {

    public OperatorMachineSubscriptionPage(AndroidDriver driver) { super(driver); }

    /** The delete scenarios remove up to two machines and then expect some left. */
    private static final int MACHINES_FOR_DELETE_SCENARIOS = 3;

    /**
     * Leaves the Operator holding at least three machines, with the popup and search closed. Every step
     * is required: a setup that quietly did nothing made the scenarios after it fail on a symptom.
     * Three, not one: on its own (a rerun) "Delete single machine" deleted the only machine and then
     * found none remaining; in a full run the add scenarios before it had left five.
     */
    public void ensureOperatorHasMachineSubscription(String name) {
        searchRecord(name);
        longPressRecord(name);
        clickMachineSubscriptionOption();
        if (!isMachineSubscriptionPopupDisplayed()) {
            throw new IllegalStateException("The Machine Subscription popup of \"" + name + "\" did not open."
                    + " On screen: " + visibleMessages());
        }

        int missing = MACHINES_FOR_DELETE_SCENARIOS - (hasMachinesInSubscription() ? getMachineCount() : 0);
        if (missing > 0) {
            clickMachineAddButton();
            if (!isMachineSelectBottomSheetDisplayed()) {
                throw new IllegalStateException("The \"+\" did not open the Select Machines sheet."
                        + " On screen: " + visibleMessages());
            }
            selectMultipleMachines(missing);
            clickMachineSelectSheetSubmit();
            clickMachineSubscriptionSubmit();
            if (!waitForMachineSubscriptionPopupClosed(15)) {
                throw new IllegalStateException("The Machine Subscription popup stayed open after Submit, so the"
                        + " machine was not saved. On screen: " + visibleMessages());
            }
        } else {
            clickMachineSubscriptionCloseButton();
            if (!waitForMachineSubscriptionPopupClosed(5)) {
                throw new IllegalStateException("The Machine Subscription popup did not close."
                        + " On screen: " + visibleMessages());
            }
        }
    }
}
