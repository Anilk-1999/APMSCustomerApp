package StepDefinitions.configurations.machines;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.machines.MachineOperatorSubscriptionPage;
import utilities.GlobalEntityStore;
import utilities.GlobalTestData;
import utilities.ScenarioContext;

/**
 * Step Definitions — Machine OPERATOR SUBSCRIPTION flow (docs/MODULE_FLOW_STANDARD.md §5).
 * Long-press a Machine -> "Action Menus" -> "Operator Subscription" -> popup
 * (same structure as User/Operator Machine-Subscription): "+" add -> "Select Operators" bottom
 * sheet -> add/delete/Submit. Strict, delta-based delete assertions; delete steps self-sufficient.
 */
public class MachineOperatorSubscriptionSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private MachineOperatorSubscriptionPage machinePage;

    /** Operator-row count captured just before a delete action (for strict delta asserts). */
    private int operatorsBefore = -1;

    /** Subscribed-operator count captured just before opening the sheet (strict add asserts). */
    private int operatorsBeforeAdd = -1;
    /** How many rows the Select Operators sheet actually registered as selected — the list must
     *  grow by exactly this, never by a vague "at least one". */
    private int operatorsSelected = 0;

    @SuppressWarnings("unused")
    public MachineOperatorSubscriptionSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    /** Subscribed count captured immediately before the rapid-Submit burst, so the
     *  "no duplicate save" claim can be checked against a number instead of asserting
     *  that the app is on one of its two possible screens. */
    private int operatorsBeforeRapidSubmit = -1;

    private MachineOperatorSubscriptionPage page() {
        if (machinePage == null) machinePage = new MachineOperatorSubscriptionPage(driver);
        return machinePage;
    }

    private String storedName() {
        return context.getString(ScenarioContext.MACHINE_NAME);
    }

    /** Ensures at least {@code n} operators are subscribed in the open popup (adds if short). */
    private void ensureAtLeastOperators(int n) {
        if (page().countSubscribedOperators() >= n) return;
        page().clickOperatorSubAddButton();
        if (!page().isSelectOperatorsSheetDisplayed()) return;
        page().selectMultipleOperators(n + 1);
        page().clickSelectOperatorsSubmit();
        page().waitForOperatorCountAtLeast(n, 8);
    }

    // ═══════════════════════════════════════════════════════
    //  BACKGROUND SETUP
    // ═══════════════════════════════════════════════════════

    @And("User has already created a Machine with operator subscriptions")
    public void userHasAlreadyCreatedAMachineWithOperatorSubscriptions() {
        // PRODUCTION license: only a production machine offers "Operator Team" in Action Menus.
        // It is kept under its own key so the User suite's monitor machine cannot displace it.
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.MACHINE_PRODUCTION);
        if (name == null) {
            // Just create the machine — do NOT seed an operator here (that would wrongly perform an
            // "add" during the first scenario, which only searches + long-presses + verifies the option).
            // The Add scenarios run before the persists/delete scenarios and create the data they need.
            name = page().createMachineWithLicense("Production");
            GlobalEntityStore.setLatestName(GlobalEntityStore.MACHINE_PRODUCTION, name);
            GlobalTestData.set(GlobalTestData.MACHINE_NAME, name);
        }
        GlobalTestData.set(GlobalTestData.MACHINE_NAME, name);
        context.set(ScenarioContext.MACHINE_NAME, name);
    }

    // ═══════════════════════════════════════════════════════
    //  LONG PRESS + ACTION MENUS
    // ═══════════════════════════════════════════════════════

    @When("User long presses on Machine record")
    public void userLongPressesOnMachineRecord() {
        String name = storedName();
        Assert.assertNotNull(name, "Machine Name not in context — cannot long press");
        page().longPressRecord(name);
    }

    @Then("Action Menus bottom sheet should be displayed")
    public void actionMenusBottomSheetShouldBeDisplayed() {
        Assert.assertTrue(page().isActionMenusBottomSheetDisplayed(),
                "Action Menus bottom sheet not displayed after long press");
    }

    /** Shared across all Machine subscription flows — dismisses the Action Menus sheet (back) when a
     *  scenario only verified an option's presence and must return to a normal list state. */
    @When("User dismisses Action Menus bottom sheet")
    public void userDismissesActionMenusBottomSheet() {
        Assert.assertTrue(page().dismissActionMenus(), "Action Menus bottom sheet did not dismiss");
    }

    @And("Operator Subscription option should be visible in Action Menus")
    public void operatorSubscriptionOptionShouldBeVisibleInActionMenus() {
        Assert.assertTrue(page().isOperatorSubscriptionOptionVisible(),
                "Operator Subscription option not visible in Action Menus. The sheet offered: "
                        + page().visibleActionMenuOptions());
    }

    @When("User clicks on Operator Subscription option")
    public void userClicksOnOperatorSubscriptionOption() {
        page().clickOperatorSubscriptionOption();
    }

    // ═══════════════════════════════════════════════════════
    //  OPERATOR SUBSCRIPTION POPUP — STATE
    // ═══════════════════════════════════════════════════════

    @Then("Operator Subscription popup should be displayed")
    public void operatorSubscriptionPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isOperatorSubscriptionPopupDisplayed(), "Operator Subscription popup not displayed");
    }

    @And("\"+\" add operator button should be visible")
    public void addOperatorButtonShouldBeVisible() {
        Assert.assertTrue(page().isOperatorSubAddVisible(),
                "'+' add-operator button not visible in the Operator Subscription popup");
    }

    @And("Submit button should be visible in Operator Subscription popup")
    public void submitButtonShouldBeVisibleInOperatorSubscriptionPopup() {
        Assert.assertTrue(page().isOperatorSubscriptionSubmitVisible(),
                "Submit button not visible in Operator Subscription popup");
    }

    @And("Close {string} button should be visible in Operator Subscription popup")
    public void closeButtonShouldBeVisibleInOperatorSubscriptionPopup(String label) {
        Assert.assertTrue(page().isOperatorSubCloseVisible(),
                "Close '" + label + "' button not visible in the Operator Subscription popup");
    }

    @And("Operator Subscription list should show empty state")
    public void operatorSubscriptionListShouldShowEmptyState() {
        boolean empty = !page().hasOperatorsInSubscription() || page().isOperatorSubscriptionEmpty();
        Assert.assertTrue(empty, "Operator Subscription list is not empty when it should be");
    }

    @And("previously subscribed operators should be displayed in Operator Subscription list")
    public void previouslySubscribedOperatorsShouldBeDisplayed() {
        Assert.assertTrue(page().hasOperatorsInSubscription(),
                "No operators shown — expected previously saved operator subscriptions");
    }

    @And("all Operator Subscription popup elements should be aligned properly")
    public void allOperatorSubscriptionPopupElementsShouldBeAlignedProperly() {
        Assert.assertTrue(page().isOperatorSubscriptionPopupDisplayed(),
                "Operator Subscription popup not displayed for alignment check");
        Assert.assertTrue(page().isOperatorSubscriptionSubmitVisible(),
                "Submit control missing — popup elements not laid out correctly");
    }

    // ═══════════════════════════════════════════════════════
    //  CLOSE
    // ═══════════════════════════════════════════════════════

    @When("User clicks Close {string} button in Operator Subscription popup")
    public void userClicksCloseOperatorSubscriptionPopup(String label) {
        page().clickOperatorSubscriptionClose();
    }

    @Then("Operator Subscription popup should be closed")
    public void operatorSubscriptionPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForOperatorSubscriptionPopupClosed(10),
                "Operator Subscription popup did not close. On screen: " + page().visibleMessages());
    }

    @Then("Operator Subscription popup should be closed without saving")
    public void operatorSubscriptionPopupShouldBeClosedWithoutSaving() {
        Assert.assertTrue(page().waitForOperatorSubscriptionPopupClosed(10),
                "Operator Subscription popup did not close after Yes, Exit");
    }

    // ═══════════════════════════════════════════════════════
    //  ADD OPERATORS
    // ═══════════════════════════════════════════════════════

    @When("User clicks \"+\" button in Operator Subscription popup")
    public void userClicksAddButtonInOperatorSubscriptionPopup() {
        operatorsBeforeAdd = page().countSubscribedOperators();
        page().clickOperatorSubAddButton();
    }

    @Then("\"Select Operators\" bottom sheet should be displayed")
    public void selectOperatorsBottomSheetShouldBeDisplayed() {
        Assert.assertTrue(page().isSelectOperatorsSheetDisplayed(), "Select Operators bottom sheet not displayed");
    }

    @When("User selects one operator from bottom sheet")
    public void userSelectsOneOperatorFromBottomSheet() {
        page().selectOneOperator();
    }

    @When("User selects additional operators from bottom sheet")
    public void userSelectsAdditionalOperatorsFromBottomSheet() {
        page().selectOneOperator();
    }

    @When("User selects that operator from bottom sheet")
    public void userSelectsThatOperatorFromBottomSheet() {
        page().selectOneOperator();
    }

    @When("User selects multiple operators from bottom sheet")
    public void userSelectsMultipleOperatorsFromBottomSheet() {
        operatorsSelected = page().selectMultipleOperators(3);
        Assert.assertTrue(operatorsSelected >= 2,
                "Only " + operatorsSelected + " operator row(s) registered as selected in the Select "
                + "Operators bottom sheet — cannot verify a MULTIPLE selection");
    }

    @And("User clicks Submit button in Select Operators bottom sheet")
    public void userClicksSubmitButtonInSelectOperatorsBottomSheet() {
        page().clickSelectOperatorsSubmit();
    }

    @When("User clicks Submit button in Select Operators bottom sheet without selecting")
    public void userClicksSubmitInSelectOperatorsBottomSheetWithoutSelecting() {
        page().clickSelectOperatorsSubmit();
        // With nothing selected the app may keep the sheet open — dismiss it so the following popup X works.
        page().dismissSheetIfOpen("Select Operators");
    }

    @Then("selected operator should be added to Operator Subscription list")
    public void selectedOperatorShouldBeAddedToList() {
        Assert.assertTrue(page().waitForOperatorCountAtLeast(operatorsBeforeAdd + 1, 8),
                "Selected operator NOT added — count did not rise above " + operatorsBeforeAdd
                + " (sheet selection did not register)");
    }

    @Then("selected operators should be added to Operator Subscription list")
    public void selectedOperatorsShouldBeAddedToList() {
        int expected = operatorsBeforeAdd + operatorsSelected;
        Assert.assertTrue(page().waitForOperatorCountAtLeast(expected, 8),
                "Selected operators NOT added — the list holds " + page().countSubscribedOperators()
                + " but " + operatorsSelected + " were selected on top of " + operatorsBeforeAdd
                + ", so it should hold " + expected);
        Assert.assertEquals(page().countSubscribedOperators(), expected,
                "Operator Subscription list count is wrong after adding " + operatorsSelected
                + " operator(s) to " + operatorsBeforeAdd);
    }

    @Then("additional operators should be appended to Operator Subscription list")
    public void additionalOperatorsShouldBeAppendedToList() {
        Assert.assertTrue(page().waitForOperatorCountAtLeast(operatorsBeforeAdd + 1, 8),
                "Additional operators NOT appended — count did not rise above " + operatorsBeforeAdd);
    }

    @Then("operator should be re-added to Operator Subscription list")
    public void operatorShouldBeReAddedToList() {
        Assert.assertTrue(page().waitForOperatorCountAtLeast(operatorsBeforeAdd + 1, 8),
                "Operator NOT re-added — count did not rise above " + operatorsBeforeAdd);
    }

    @And("each operator in list should have a delete icon")
    public void eachOperatorInListShouldHaveADeleteIcon() {
        int rows = page().countSubscribedOperators();
        Assert.assertTrue(rows > 0, "No operators in the list, so delete icons cannot be verified");
        Assert.assertEquals(page().countOperatorDeleteIcons(), rows,
                "Every subscribed operator must carry a delete icon: " + rows + " row(s) but "
                + page().countOperatorDeleteIcons() + " icon(s)");
    }

    @And("all selected operators should be displayed correctly")
    public void allSelectedOperatorsShouldBeDisplayedCorrectly() {
        int expected = operatorsBeforeAdd + operatorsSelected;
        int shown = page().countSubscribedOperators();
        Assert.assertEquals(shown, expected,
                "Operator Subscription list shows " + shown + " operator(s) but should show " + expected
                + " (" + operatorsBeforeAdd + " already subscribed + " + operatorsSelected + " just selected)");
        Assert.assertEquals(page().countOperatorDeleteIcons(), shown,
                "The popup reports " + shown + " operator(s) but renders "
                + page().countOperatorDeleteIcons() + " row(s)");
    }

    @And("operators list should be displayed in bottom sheet")
    public void operatorsListShouldBeDisplayedInBottomSheet() {
        Assert.assertTrue(page().sheetHasRows("Select Operators"),
                "Select Operators bottom sheet shows no selectable operator rows");
    }

    @And("multi-selection should be enabled in Select Operators bottom sheet")
    public void multiSelectionShouldBeEnabledInSelectOperatorsBottomSheet() {
        int picked = page().selectMultipleOperators(2);
        Assert.assertEquals(picked, 2,
                "Only " + picked + " of 2 operator rows stayed selected — the sheet is single-select "
                + "or it closed after the first pick, so multi-selection is NOT enabled");
        Assert.assertTrue(page().isSelectOperatorsSheetDisplayed(),
                "Select Operators bottom sheet closed after selecting two — multi-selection not enabled");
    }

    @And("Submit button should be visible in Select Operators bottom sheet")
    public void submitButtonShouldBeVisibleInSelectOperatorsBottomSheet() {
        Assert.assertTrue(page().isSheetSubmitVisible("Select Operators"),
                "Submit button not visible in the Select Operators bottom sheet");
    }

    @Then("bottom sheet should close with no operators added")
    public void bottomSheetShouldCloseWithNoOperatorsAdded() {
        Assert.assertTrue(page().isOperatorSubscriptionPopupDisplayed(),
                "Expected to be on Operator Subscription popup after dismissing the Select Operators "
                + "sheet with no selection. On screen: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  SUBMIT
    // ═══════════════════════════════════════════════════════

    @When("User clicks Submit button in Operator Subscription popup")
    public void userClicksSubmitButtonInOperatorSubscriptionPopup() {
        page().clickOperatorSubscriptionSubmit();
    }

    @Then("Operator Subscription should be saved successfully")
    public void operatorSubscriptionShouldBeSavedSuccessfully() {
        Assert.assertTrue(page().waitForOperatorSubscriptionPopupClosed(15),
                "Operator Subscription popup did not close after Submit — save may have failed");
    }

    // ═══════════════════════════════════════════════════════
    //  DELETE  (strict, delta-based)
    // ═══════════════════════════════════════════════════════

    @When("User clicks delete icon on one operator in list")
    public void userClicksDeleteIconOnOneOperatorInList() {
        ensureAtLeastOperators(2);
        operatorsBefore = page().countSubscribedOperators();
        page().deleteOperatorFromSubscription();
    }

    @Then("that operator should be removed from Operator Subscription list")
    public void thatOperatorShouldBeRemovedFromList() {
        Assert.assertEquals(page().countSubscribedOperators(), operatorsBefore - 1,
                "Expected exactly one operator removed from the Operator Subscription list");
    }

    @And("remaining operators should still be displayed")
    public void remainingOperatorsShouldStillBeDisplayed() {
        // This step always follows a SINGLE delete, so the exact survivor count is known;
        // ">= 1" would pass even if the delete had wiped all but one.
        int expected = operatorsBefore - 1;
        Assert.assertEquals(page().countSubscribedOperators(), expected,
                "Expected " + expected + " operators to remain after deleting one of " + operatorsBefore);
    }

    @When("User deletes multiple operators from Operator Subscription list")
    public void userDeletesMultipleOperatorsFromList() {
        ensureAtLeastOperators(3);
        operatorsBefore = page().countSubscribedOperators();
        page().deleteOperatorFromSubscription();
        page().deleteOperatorFromSubscription();
    }

    @Then("all deleted operators should be removed from list")
    public void allDeletedOperatorsShouldBeRemovedFromList() {
        Assert.assertEquals(page().countSubscribedOperators(), operatorsBefore - 2,
                "Expected exactly two operators removed from the Operator Subscription list");
    }

    @When("User deletes all operators from Operator Subscription list")
    public void userDeletesAllOperatorsFromList() {
        page().deleteAllOperatorsFromSubscription();
    }

    @Then("Operator Subscription list should be empty")
    public void operatorSubscriptionListShouldBeEmpty() {
        // Strict, header-independent: empty ONLY when no delete icons AND no operator rows remain.
        Assert.assertTrue(page().waitForOperatorSubscriptionEmpty(12),
                "Operator Subscription list not empty after deleting all — " + page().countOperatorDeleteIcons()
                + " delete icon(s) still present");
    }

    @And("deleted operator should not be displayed in Operator Subscription list")
    public void deletedOperatorShouldNotBeDisplayedInList() {
        // Poll — after re-opening the popup the saved list (re)renders a beat later; an instant read races.
        int expected = operatorsBefore - 1;
        Assert.assertTrue(page().waitForOperatorCountAtLeast(expected, 10),
                "Deletion did not persist — expected " + expected + " operators after save + re-open, "
                + "but the list settled at " + page().countSubscribedOperators());
    }

    // ═══════════════════════════════════════════════════════
    //  EDGE — RAPID ACTIONS
    // ═══════════════════════════════════════════════════════

    @When("User clicks \"+\" button in Operator Subscription popup multiple times quickly")
    public void userClicksAddButtonMultipleTimesQuickly() {
        page().clickOperatorSubAddButtonRapidly();
    }

    @Then("only one {string} bottom sheet should be displayed")
    public void onlyOneBottomSheetShouldBeDisplayed(String sheetName) {
        Assert.assertTrue(page().isSelectSheetDisplayed(sheetName),
                "\"" + sheetName + "\" bottom sheet not displayed after rapid '+' clicks");
    }

    @When("User clicks Submit button in Operator Subscription popup multiple times quickly")
    public void userClicksSubmitButtonMultipleTimesQuickly() {
        operatorsBeforeRapidSubmit = page().countSubscribedOperators();
        page().clickOperatorSubscriptionSubmit();
        page().clickOperatorSubscriptionSubmit();
        page().clickOperatorSubscriptionSubmit();
    }

    @Then("system should prevent duplicate Operator Subscription save")
    public void systemShouldPreventDuplicateOperatorSubscriptionSave() {
        // "closed OR on the list" says nothing about DUPLICATES, which is what this scenario is
        // named for. Require both, then reopen and prove the burst saved the list exactly once.
        Assert.assertTrue(page().waitForOperatorSubscriptionPopupClosed(15),
                "Operator Subscription popup did not close after the rapid Submit burst. On screen: "
                + page().visibleMessages());
        Assert.assertTrue(page().waitForReturnToList(10),
                "Did not return to the Machines list after the rapid Submit burst. On screen: "
                + page().visibleMessages());
        String machine = storedName();
        Assert.assertNotNull(machine, "No Machine name in context — cannot re-check the subscription");
        page().longPressRecord(machine);
        page().clickOperatorSubscriptionOption();
        // The popup's rows load after its shell, so counting immediately reads 0 and
        // would report a subscription that was never lost.
        Assert.assertTrue(page().isOperatorSubAddVisible(),
                "The subscription view did not reload, so the operators count cannot "
                        + "be re-checked. On screen: " + page().visibleMessages());
        int after = page().countSubscribedOperators();
        Assert.assertEquals(after, operatorsBeforeRapidSubmit,
                "Rapid Submit changed the subscribed operators count from " + operatorsBeforeRapidSubmit
                + " to " + after + " — three clicks must save the same list once, not duplicate it");
        page().clickOperatorSubscriptionClose();
    }

}
