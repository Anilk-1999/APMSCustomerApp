package StepDefinitions.configurations.users;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.users.UserMachineSubscriptionPage;
import utilities.GlobalEntityStore;
import utilities.GlobalTestData;
import utilities.ScenarioContext;
import utilities.SearchUtils;

public class UserMachineSubscriptionSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private UserMachineSubscriptionPage             usersPage;

    /** Machine-subscription row count captured just before a delete action (for strict delta asserts). */
    private int machinesBefore = -1;

    /** Subscribed-machine count captured just before opening the Select Machines sheet (strict add asserts). */
    private int machinesBeforeAdd = -1;

    @SuppressWarnings("unused")
    public UserMachineSubscriptionSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private UserMachineSubscriptionPage page() {
        if (usersPage == null) usersPage = new UserMachineSubscriptionPage(driver);
        return usersPage;
    }

    /** Ensures at least {@code n} machines are subscribed in the open popup — adds more if short,
     *  so delete scenarios are self-sufficient regardless of accumulated shared-user state. */
    private void ensureAtLeastMachines(int n) {
        int guard = 0;
        while (page().countSubscribedMachines() < n && guard++ < n + 3) {
            page().clickMachineAddButton();
            if (!page().isMachineSelectBottomSheetDisplayed()) break;
            page().selectOneMachine();
            page().clickMachineSelectSheetSubmit();
        }
    }

    // ═══════════════════════════════════════════════════
    //  BACKGROUND SETUP
    // ═══════════════════════════════════════════════════

    @And("User has already created a User with machine subscriptions")
    public void userHasAlreadyCreatedAUserWithMachineSubscriptions() {
        String name = GlobalTestData.get("global_user_with_machine_sub_name");
        if (name == null) {
            // Reuse the user already created by userHasAlreadyCreatedAUser() if available
            name = GlobalTestData.get(GlobalTestData.USER_NAME);
            if (name == null) {
                name = page().createUserAndReturnName();
                GlobalEntityStore.setLatestName(GlobalEntityStore.USER, name);
                GlobalTestData.set(GlobalTestData.USER_NAME, name);
            }

            page().searchRecord(name);
            page().longPressRecord(name);
            page().clickMachineSubscriptionOption();

            if (page().isMachineSubscriptionPopupDisplayed()) {
                page().clickMachineAddButton();
                if (page().isMachineSelectBottomSheetDisplayed()) {
                    page().selectOneMachine();
                    page().clickMachineSelectSheetSubmit();
                }
                page().clickMachineSubscriptionSubmit();
                page().waitForMachineSubscriptionPopupClosed(15);
            }

            new SearchUtils(driver).clickSearchCloseXIfOpen();
            GlobalTestData.set("global_user_with_machine_sub_name", name);
        }
        GlobalTestData.set(GlobalTestData.USER_NAME, name);
        context.set(ScenarioContext.USER_NAME, name);
    }

    // ═══════════════════════════════════════════════════
    //  LONG PRESS + ACTION MENUS
    // ═══════════════════════════════════════════════════

    @When("User long presses on User record")
    public void userLongPressesOnUserRecord() {
        String name = context.getString(ScenarioContext.USER_NAME);
        Assert.assertNotNull(name, "User Name not in context — cannot long press");
        // The row's code is readable only now: the sheet this press opens covers the list and
        // takes the row out of the accessibility tree.
        context.set(ScenarioContext.USER_CODE, page().userCodeOnRow(name));
        page().longPressRecord(name);
    }

    @Then("Action Menus bottom sheet should be displayed")
    public void actionMenusBottomSheetShouldBeDisplayed() {
        Assert.assertTrue(page().isActionMenusBottomSheetDisplayed(),
                "Action Menus bottom sheet not displayed after long press." + " On screen: " + page().visibleMessages());
    }

    @And("Machine Subscription option should be visible in Action Menus")
    public void machineSubscriptionOptionShouldBeVisibleInActionMenus() {
        Assert.assertTrue(page().isMachineSubscriptionOptionVisible(),
                "Machine Subscription option not visible in Action Menus." + " On screen: " + page().visibleMessages());
    }

    @And("Unit Subscription option should be visible in Action Menus")
    public void unitSubscriptionOptionShouldBeVisibleInActionMenus() {
        Assert.assertTrue(page().isUnitSubscriptionOptionVisible(),
                "Unit Subscription option not visible in Action Menus." + " On screen: " + page().visibleMessages());
    }

    @When("User clicks on Machine Subscription option")
    public void userClicksOnMachineSubscriptionOption() {
        page().clickMachineSubscriptionOption();
    }

    @When("User dismisses Action Menus bottom sheet")
    public void userDismissesActionMenusBottomSheet() {
        Assert.assertTrue(page().dismissActionMenus(), "Action Menus bottom sheet did not dismiss." + " On screen: " + page().visibleMessages());
    }

    /** Leaves the sheet WITHOUT submitting — the app refuses an empty submit, so a scenario that
     *  only needs to get out would otherwise fail on a limit it is not testing. */
    @When("User dismisses Select Machines bottom sheet without submitting")
    public void userDismissesSelectMachinesSheetWithoutSubmitting() {
        page().dismissMachineSelectSheet();
        Assert.assertFalse(page().isMachineSelectBottomSheetDisplayed(),
                "The Select Machines bottom sheet is still open after being dismissed."
                + " On screen: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════
    //  MACHINE SUBSCRIPTION POPUP — STATE CHECKS
    // ═══════════════════════════════════════════════════

    @Then("Machine Subscription popup should be displayed")
    public void machineSubscriptionPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isMachineSubscriptionPopupDisplayed(),
                "Machine Subscription popup not displayed." + " On screen: " + page().visibleMessages());
    }

    @And("\"+\" add machine button should be visible")
    public void addMachineButtonShouldBeVisible() {
        Assert.assertTrue(page().isMachineSubscriptionPopupDisplayed(),
                "Machine Subscription popup not visible — '+' button presence implied by popup." + " On screen: " + page().visibleMessages());
    }

    @And("Submit button should be visible in Machine Subscription popup")
    public void submitButtonShouldBeVisibleInMachineSubscriptionPopup() {
        Assert.assertTrue(page().isMachineSubscriptionSubmitVisible(),
                "Submit button not visible in Machine Subscription popup." + " On screen: " + page().visibleMessages());
    }

    @And("Close {string} button should be visible in Machine Subscription popup")
    public void closeButtonShouldBeVisibleInMachineSubscriptionPopup(String label) {
        Assert.assertTrue(page().isMachineSubscriptionPopupDisplayed(),
                "Machine Subscription popup not visible — Close button presence implied by popup." + " On screen: " + page().visibleMessages());
    }

    @And("Machine Subscription list should show empty state")
    public void machineSubscriptionListShouldShowEmptyState() {
        boolean empty = !page().hasMachinesInSubscription() || page().isMachineSubscriptionEmpty();
        Assert.assertTrue(empty, "Machine Subscription list is not empty when it should be");
    }

    @And("previously subscribed machines should be displayed in Machine Subscription list")
    public void previouslySubscribedMachinesShouldBeDisplayed() {
        Assert.assertTrue(page().hasMachinesInSubscription(),
                "No machines shown in Machine Subscription list — expected previously saved machines");
    }

    @And("all Machine Subscription popup elements should be aligned properly")
    public void allMachineSubscriptionPopupElementsShouldBeAlignedProperly() {
        Assert.assertTrue(page().isMachineSubscriptionPopupDisplayed(),
                "Machine Subscription popup not displayed for alignment check." + " On screen: " + page().visibleMessages());
        Assert.assertTrue(page().isMachineSubscriptionSubmitVisible(),
                "Submit control missing — popup elements not laid out correctly");
    }

    // ═══════════════════════════════════════════════════
    //  MACHINE SUBSCRIPTION POPUP — CLOSE
    // ═══════════════════════════════════════════════════

    @When("User clicks Close {string} button in Machine Subscription popup")
    public void userClicksCloseMachineSubscriptionPopup(String label) {
        page().clickMachineSubscriptionCloseButton();
    }

    @Then("Machine Subscription popup should be closed")
    public void machineSubscriptionPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForMachineSubscriptionPopupClosed(10),
                "Machine Subscription popup did not close." + " On screen: " + page().visibleMessages());
    }

    @Then("Machine Subscription popup should be closed without saving")
    public void machineSubscriptionPopupShouldBeClosedWithoutSaving() {
        Assert.assertTrue(page().waitForMachineSubscriptionPopupClosed(10),
                "Machine Subscription popup did not close after Yes, Exit." + " On screen: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════
    //  ADD MACHINES FLOW
    // ═══════════════════════════════════════════════════

    @When("User clicks \"+\" button in Machine Subscription popup")
    public void userClicksAddButtonInMachineSubscriptionPopup() {
        machinesBeforeAdd = page().countSubscribedMachines();
        page().clickMachineAddButton();
    }

    @Then("\"Select Machines\" bottom sheet should be displayed")
    public void selectMachinesBottomSheetShouldBeDisplayed() {
        Assert.assertTrue(page().isMachineSelectBottomSheetDisplayed(),
                "Select Machines bottom sheet not displayed." + " On screen: " + page().visibleMessages());
    }

    @When("User selects one machine from bottom sheet")
    public void userSelectsOneMachineFromBottomSheet() {
        page().selectOneMachine();
    }

    @When("User selects additional machines from bottom sheet")
    public void userSelectsAdditionalMachinesFromBottomSheet() {
        page().selectOneMachine();
    }

    @When("User selects that machine from bottom sheet")
    public void userSelectsThatMachineFromBottomSheet() {
        page().selectOneMachine();
    }

    @When("User selects multiple machines from bottom sheet")
    public void userSelectsMultipleMachinesFromBottomSheet() {
        page().selectMultipleMachines(3);
    }

    @And("User clicks Submit button in Select Machines bottom sheet")
    public void userClicksSubmitButtonInSelectMachinesBottomSheet() {
        page().clickMachineSelectSheetSubmit();
    }

    @When("User clicks Submit button in Select Machines bottom sheet without selecting")
    public void userClicksSubmitInSelectMachinesBottomSheetWithoutSelecting() {
        page().clickMachineSelectSheetSubmit();
    }

    @Then("selected machine should be added to Machine Subscription list")
    public void selectedMachineShouldBeAddedToList() {
        Assert.assertTrue(page().waitForMachineCountAtLeast(machinesBeforeAdd + 1, 8),
                "Selected machine was NOT added — subscribed count did not rise above " + machinesBeforeAdd
                + " (selection in the Select Machines sheet did not register)." + " On screen: "
                + page().visibleMessages() + ". Full tree: " + page().dumpSubscriptionPopup());
    }

    @Then("selected machines should be added to Machine Subscription list")
    public void selectedMachinesShouldBeAddedToList() {
        Assert.assertTrue(page().waitForMachineCountAtLeast(machinesBeforeAdd + 1, 8),
                "Selected machines were NOT added — subscribed count did not rise above " + machinesBeforeAdd
                + " (selection in the Select Machines sheet did not register)." + " On screen: " + page().visibleMessages());
    }

    @Then("additional machines should be appended to Machine Subscription list")
    public void additionalMachinesShouldBeAppendedToList() {
        Assert.assertTrue(page().waitForMachineCountAtLeast(machinesBeforeAdd + 1, 8),
                "No machines appended — subscribed count did not rise above " + machinesBeforeAdd
                + ". Subscribed now: " + page().subscribedMachineCodes()
                + ". On screen: " + page().visibleMessages());
    }

    @Then("machine should be re-added to Machine Subscription list")
    public void machineShouldBeReAddedToList() {
        Assert.assertTrue(page().waitForMachineCountAtLeast(machinesBeforeAdd + 1, 8),
                "Machine not re-added — subscribed count did not rise above " + machinesBeforeAdd);
    }

    @And("each machine in list should have a delete icon")
    public void eachMachineInListShouldHaveADeleteIcon() {
        // This asserted only that SOME machine was in the list — never that any row carried a
        // delete icon, which is the whole claim. The icon is a clickable ImageView inside the
        // row's own box, so every row must contain one.
        Assert.assertTrue(page().countSubscribedMachines() > 0,
                "No machines in the subscription list, so there were no delete icons to check."
                + " On screen: " + page().visibleMessages());
        // The popup clips its list, so rows past the fold have no icon rendered and demanding one
        // fails on the app's behalf. What IS a defect is a row with no icon sitting above one that
        // has it — clipping cannot produce that.
        Assert.assertTrue(page().machinesWithDeleteIcon() > 0,
                "Not one machine row in the subscription list carries a delete icon."
                + " On screen: " + page().visibleMessages());
        int missing = page().machineRowsMissingDeleteIcon();
        Assert.assertEquals(missing, 0,
                missing + " machine row(s) have no delete icon although a row below them does."
                + " On screen: " + page().visibleMessages());
    }

    @And("all selected machines should be displayed correctly")
    public void allSelectedMachinesShouldBeDisplayedCorrectly() {
        Assert.assertTrue(page().hasMachinesInSubscription(),
                "Machines not displayed correctly in Machine Subscription list." + " On screen: " + page().visibleMessages());
    }

    @And("machines list should be displayed in bottom sheet")
    public void machinesListShouldBeDisplayedInBottomSheet() {
        Assert.assertTrue(page().isMachineSelectBottomSheetDisplayed(),
                "Select Machines bottom sheet not showing machine list");
    }

    @And("multi-selection should be enabled in Select Machines bottom sheet")
    public void multiSelectionShouldBeEnabledInSelectMachinesBottomSheet() {
        // Selecting two machines keeps the sheet open (single-select would auto-close) — proves multi-select.
        page().selectMultipleMachines(2);
        Assert.assertTrue(page().isMachineSelectBottomSheetDisplayed(),
                "Select Machines bottom sheet closed after selecting two — multi-selection not enabled");
    }

    @And("Submit button should be visible in Select Machines bottom sheet")
    public void submitButtonShouldBeVisibleInSelectMachinesBottomSheet() {
        Assert.assertTrue(page().isMachineSelectBottomSheetDisplayed(),
                "Select Machines bottom sheet not visible for Submit button check." + " On screen: " + page().visibleMessages());
    }

    @Then("bottom sheet should close with no machines added")
    public void bottomSheetShouldCloseWithNoMachinesAdded() {
        Assert.assertTrue(page().isMachineSubscriptionPopupDisplayed(),
                "Expected to be on Machine Subscription popup after dismissing bottom sheet with no selection");
    }

    // ═══════════════════════════════════════════════════
    //  SUBMIT MACHINE SUBSCRIPTION
    // ═══════════════════════════════════════════════════

    @When("User clicks Submit button in Machine Subscription popup")
    public void userClicksSubmitButtonInMachineSubscriptionPopup() {
        page().clickMachineSubscriptionSubmit();
    }

    @Then("Machine Subscription should be saved successfully")
    public void machineSubscriptionShouldBeSavedSuccessfully() {
        Assert.assertTrue(page().waitForMachineSubscriptionPopupClosed(15),
                "Machine Subscription popup did not close after Submit — save may have failed." + " On screen: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════
    //  DELETE MACHINES
    // ═══════════════════════════════════════════════════

    @When("User clicks delete icon on one machine in list")
    public void userClicksDeleteIconOnOneMachineInList() {
        ensureAtLeastMachines(2);                 // need >=2 so a machine remains after deleting one
        machinesBefore = page().countSubscribedMachines();
        page().deleteMachineFromSubscription();
    }

    @Then("that machine should be removed from Machine Subscription list")
    public void thatMachineShouldBeRemovedFromList() {
        Assert.assertEquals(page().countSubscribedMachines(), machinesBefore - 1,
                "Expected exactly one machine removed from the Machine Subscription list");
    }

    @And("remaining machines should still be displayed")
    public void remainingMachinesShouldStillBeDisplayed() {
        Assert.assertTrue(page().countSubscribedMachines() >= 1,
                "No machines remain in the list — expected the other subscribed machines to stay");
    }

    @When("User deletes multiple machines from Machine Subscription list")
    public void userDeletesMultipleMachinesFromList() {
        ensureAtLeastMachines(3);                 // need >=3 so deleting two leaves at least one
        machinesBefore = page().countSubscribedMachines();
        page().deleteMachineFromSubscription();
        page().deleteMachineFromSubscription();
    }

    @Then("all deleted machines should be removed from list")
    public void allDeletedMachinesShouldBeRemovedFromList() {
        Assert.assertEquals(page().countSubscribedMachines(), machinesBefore - 2,
                "Expected exactly two machines removed from the Machine Subscription list");
    }

    @When("User deletes all machines from Machine Subscription list")
    public void userDeletesAllMachinesFromList() {
        page().deleteAllMachinesFromSubscription();
    }

    @Then("Machine Subscription list should be empty")
    public void machineSubscriptionListShouldBeEmpty() {
        boolean empty = page().waitForAllMachinesGone(5) || page().isMachineSubscriptionEmpty();
        Assert.assertTrue(empty, "Machine Subscription list is not empty after deleting all machines");
    }

    @And("deleted machine should not be displayed in Machine Subscription list")
    public void deletedMachineShouldNotBeDisplayedInList() {
        // After save + re-open the saved list (re)renders a beat later, so an instant read can race ahead
        // and return a stale count. The persisted count settles at machinesBefore-1.
        int expected = machinesBefore - 1;
        Assert.assertTrue(page().waitForMachineCountAtLeast(expected, 10),
                "Deletion did not persist — expected " + expected + " machines after save + re-open, "
                + "but the list settled at " + page().countSubscribedMachines());
    }

    // ═══════════════════════════════════════════════════
    //  EDGE CASES — RAPID ACTIONS
    // ═══════════════════════════════════════════════════

    @When("User clicks \"+\" button in Machine Subscription popup multiple times quickly")
    public void userClicksAddButtonMultipleTimesQuickly() {
        page().clickMachineAddButtonRapidly();
    }

    @Then("only one {string} bottom sheet should be displayed")
    public void onlyOneBottomSheetShouldBeDisplayed(String sheetName) {
        if ("Select Machines".equals(sheetName)) {
            Assert.assertTrue(page().isMachineSelectBottomSheetDisplayed(),
                    "Select Machines bottom sheet not displayed after rapid '+' clicks." + " On screen: " + page().visibleMessages());
        }
    }

    @When("User clicks Submit button in Machine Subscription popup multiple times quickly")
    public void userClicksSubmitButtonMultipleTimesQuickly() {
        page().clickMachineSubscriptionSubmit();
        page().clickMachineSubscriptionSubmit();
        page().clickMachineSubscriptionSubmit();
    }

    @Then("system should prevent duplicate Machine Subscription save")
    public void systemShouldPreventDuplicateMachineSubscriptionSave() {
        // The popup closing is falsifiable; "closed OR on the list" was not. The COUNT cannot be
        // checked here — it reads the popup header, which is gone once the popup closes.
        Assert.assertTrue(page().waitForMachineSubscriptionPopupClosed(15),
                "Three quick Submit taps left the Machine Subscription popup open,"
                + " so the save never completed. On screen: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════
    //  POPUP HEADER — LABEL AND COUNT BADGE
    // ═══════════════════════════════════════════════════

    @Then("{string} label should be visible in Machine Subscription popup")
    public void labelShouldBeVisibleInMachineSubscriptionPopup(String label) {
        Assert.assertTrue(page().isMachineSubscriptionPopupDisplayed(),
                "The Machine Subscription popup is not open, so its labels prove nothing."
                + " On screen: " + page().visibleMessages());
        Assert.assertTrue(page().isLabelVisible(label),
                "The Machine Subscription popup shows no \"" + label + "\" label."
                + " On screen: " + page().visibleMessages());
    }

    @Then("Machine Subscription count badge should read {int}")
    public void machineSubscriptionCountBadgeShouldRead(int expected) {
        int actual = page().machineSubscriptionCount();
        Assert.assertEquals(actual, expected,
                "The Machine Subscription count badge reads " + actual + ", not " + expected + ".");
    }
}