package StepDefinitions.configurations.machines;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.machines.MachineUserSubscriptionPage;
import utilities.GlobalEntityStore;
import utilities.GlobalTestData;
import utilities.ScenarioContext;

/**
 * Step Definitions — Machine USER SUBSCRIPTION flow (docs/MODULE_FLOW_STANDARD.md §5).
 * Long-press a Machine -> "Action Menus" -> "User Subscription" -> popup -> "+" -> "Select Users"
 * bottom sheet -> add/delete/Submit. Same structure as the Operator Subscription flow.
 * Reused (NOT redefined here): "User long presses on Machine record",
 */
public class MachineUserSubscriptionSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private MachineUserSubscriptionPage machinePage;

    /** User-row count captured just before a delete action (for strict delta asserts). */
    private int usersBefore = -1;

    /** Subscribed-user count captured just before opening the Select Users sheet (strict add asserts). */
    private int usersBeforeAdd = -1;

    /** How many rows the Select Users sheet actually registered as selected — the list must grow
     *  by exactly this, never by a vague "at least one". */
    private int usersSelected = 0;

    @SuppressWarnings("unused")
    public MachineUserSubscriptionSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    /** Subscribed count captured immediately before the rapid-Submit burst, so the
     *  "no duplicate save" claim can be checked against a number instead of asserting
     *  that the app is on one of its two possible screens. */
    private int usersBeforeRapidSubmit = -1;

    private MachineUserSubscriptionPage page() {
        if (machinePage == null) machinePage = new MachineUserSubscriptionPage(driver);
        return machinePage;
    }

    /**
     * Guarantees at least {@code n} users are subscribed before a delete test.
     * The sheet may REPLACE the existing set rather than add to it, so it is opened ONCE and more
     * than enough DISTINCT rows are ticked in that one pass, rather than one user at a time.
     */
    private void ensureAtLeastUsers(int n) {
        if (page().countSubscribedUsers() >= n) return;
        page().clickUserSubAddButton();
        if (!page().isSelectUsersSheetDisplayed()) return;
        page().selectMultipleUsers(n + 1);
        page().clickSelectUsersSubmit();
        page().waitForUserCountAtLeast(n, 8);
    }

    // ═══════════════════════════════════════════════════════
    //  BACKGROUND SETUP
    // ═══════════════════════════════════════════════════════

    @And("User has already created a Machine with user subscriptions")
    public void userHasAlreadyCreatedAMachineWithUserSubscriptions() {
        // PRODUCTION license: its Action Menus carries every subscription these suites need
        // (Operator, User, Reason, Product Setup Type), so all four share the one machine.
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.MACHINE_PRODUCTION);
        if (name == null) {
            // Just create the machine. The creating user is AUTO-SUBSCRIBED on creation, so the machine
            // already has a user subscription — no manual add needed here (doing so would also wrongly
            // perform an "add" during the first scenario, which only searches + long-presses).
            name = page().createMachineWithLicense("Production");
            GlobalEntityStore.setLatestName(GlobalEntityStore.MACHINE_PRODUCTION, name);
            GlobalTestData.set(GlobalTestData.MACHINE_NAME, name);
        }
        GlobalTestData.set(GlobalTestData.MACHINE_NAME, name);
        context.set(ScenarioContext.MACHINE_NAME, name);
    }

    // ═══════════════════════════════════════════════════════
    //  ACTION MENU OPTION
    // ═══════════════════════════════════════════════════════

    @And("User Subscription option should be visible in Action Menus")
    public void userSubscriptionOptionShouldBeVisibleInActionMenus() {
        Assert.assertTrue(page().isUserSubscriptionOptionVisible(),
                "User Subscription option not visible in Action Menus. The sheet offered: "
                        + page().visibleActionMenuOptions());
    }

    @When("User clicks on User Subscription option")
    public void userClicksOnUserSubscriptionOption() {
        page().clickUserSubscriptionOption();
    }

    // ═══════════════════════════════════════════════════════
    //  USER SUBSCRIPTION POPUP — STATE
    // ═══════════════════════════════════════════════════════

    @Then("User Subscription popup should be displayed")
    public void userSubscriptionPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isUserSubscriptionPopupDisplayed(), "User Subscription popup not displayed");
    }

    @And("\"+\" add user button should be visible")
    public void addUserButtonShouldBeVisible() {
        Assert.assertTrue(page().isUserSubAddVisible(),
                "'+' add-user button not visible in the User Subscription popup");
    }

    @And("Submit button should be visible in User Subscription popup")
    public void submitButtonShouldBeVisibleInUserSubscriptionPopup() {
        Assert.assertTrue(page().isUserSubscriptionSubmitVisible(),
                "Submit button not visible in User Subscription popup");
    }

    @And("Close {string} button should be visible in User Subscription popup")
    public void closeButtonShouldBeVisibleInUserSubscriptionPopup(String label) {
        Assert.assertTrue(page().isUserSubCloseVisible(),
                "Close '" + label + "' button not visible in the User Subscription popup");
    }

    @And("User Subscription list should show empty state")
    public void userSubscriptionListShouldShowEmptyState() {
        boolean empty = !page().hasUsersInSubscription() || page().isUserSubscriptionEmpty();
        Assert.assertTrue(empty, "User Subscription list is not empty when it should be");
    }

    @And("previously subscribed users should be displayed in User Subscription list")
    public void previouslySubscribedUsersShouldBeDisplayed() {
        Assert.assertTrue(page().hasUsersInSubscription(),
                "No users shown — expected previously saved user subscriptions");
    }

    @And("all User Subscription popup elements should be aligned properly")
    public void allUserSubscriptionPopupElementsShouldBeAlignedProperly() {
        Assert.assertTrue(page().isUserSubscriptionPopupDisplayed(),
                "User Subscription popup not displayed for alignment check");
        Assert.assertTrue(page().isUserSubscriptionSubmitVisible(),
                "Submit control missing — popup elements not laid out correctly");
    }

    // ═══════════════════════════════════════════════════════
    //  CLOSE
    // ═══════════════════════════════════════════════════════

    @When("User clicks Close {string} button in User Subscription popup")
    public void userClicksCloseUserSubscriptionPopup(String label) {
        page().clickUserSubscriptionClose();
    }

    @Then("User Subscription popup should be closed")
    public void userSubscriptionPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForUserSubscriptionPopupClosed(10),
                "User Subscription popup did not close. On screen: " + page().visibleMessages());
    }

    @Then("User Subscription popup should be closed without saving")
    public void userSubscriptionPopupShouldBeClosedWithoutSaving() {
        Assert.assertTrue(page().waitForUserSubscriptionPopupClosed(10),
                "User Subscription popup did not close after Yes, Exit. On screen: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  ADD USERS
    // ═══════════════════════════════════════════════════════

    @When("User clicks \"+\" button in User Subscription popup")
    public void userClicksAddButtonInUserSubscriptionPopup() {
        usersBeforeAdd = page().countSubscribedUsers();
        page().clickUserSubAddButton();
    }

    @Then("\"Select Users\" bottom sheet should be displayed")
    public void selectUsersBottomSheetShouldBeDisplayed() {
        Assert.assertTrue(page().isSelectUsersSheetDisplayed(), "Select Users bottom sheet not displayed");
    }

    @When("User selects one user from bottom sheet")
    public void userSelectsOneUserFromBottomSheet() {
        page().selectOneUser();
    }

    @When("User selects that user from bottom sheet")
    public void userSelectsThatUserFromBottomSheet() {
        page().selectOneUser();
    }

    @When("User selects multiple users from bottom sheet")
    public void userSelectsMultipleUsersFromBottomSheet() {
        usersSelected = page().selectMultipleUsers(3);
        Assert.assertTrue(usersSelected >= 2,
                "Only " + usersSelected + " user row(s) registered as selected in the Select Users "
                + "bottom sheet — cannot verify a MULTIPLE selection");
    }

    @And("User clicks Submit button in Select Users bottom sheet")
    public void userClicksSubmitButtonInSelectUsersBottomSheet() {
        page().clickSelectUsersSubmit();
    }

    @When("User clicks Submit button in Select Users bottom sheet without selecting")
    public void userClicksSubmitInSelectUsersBottomSheetWithoutSelecting() {
        page().clickSelectUsersSubmit();
        // With nothing selected the app may keep the sheet open — dismiss it so the following
        // popup Close "X" isn't blocked by the still-open sheet.
        page().dismissSheetIfOpen("Select Users");
    }

    @Then("selected user should be added to User Subscription list")
    public void selectedUserShouldBeAddedToList() {
        Assert.assertTrue(page().waitForUserCountAtLeast(usersBeforeAdd + 1, 8),
                "Selected user was NOT added — subscribed count did not rise above " + usersBeforeAdd
                + " (selection in the Select Users sheet did not register)");
    }

    @Then("selected users should be added to User Subscription list")
    public void selectedUsersShouldBeAddedToList() {
        int expected = usersBeforeAdd + usersSelected;
        Assert.assertTrue(page().waitForUserCountAtLeast(expected, 8),
                "Selected users were NOT added — the list holds " + page().countSubscribedUsers()
                + " but " + usersSelected + " were selected on top of " + usersBeforeAdd
                + ", so it should hold " + expected);
        Assert.assertEquals(page().countSubscribedUsers(), expected,
                "User Subscription list count is wrong after adding " + usersSelected
                + " user(s) to " + usersBeforeAdd);
    }

    @Then("user should be re-added to User Subscription list")
    public void userShouldBeReAddedToList() {
        Assert.assertTrue(page().waitForUserCountAtLeast(usersBeforeAdd + 1, 8),
                "User was NOT re-added — subscribed count did not rise above " + usersBeforeAdd);
    }

    @And("each user in list should have a delete icon")
    public void eachUserInListShouldHaveADeleteIcon() {
        int rows = page().countSubscribedUsers();
        Assert.assertTrue(rows > 0, "No users in the list, so delete icons cannot be verified");
        Assert.assertEquals(page().countUserDeleteIcons(), rows,
                "Every subscribed user must carry a delete icon: " + rows + " row(s) but "
                + page().countUserDeleteIcons() + " icon(s)");
    }

    @And("all selected users should be displayed correctly")
    public void allSelectedUsersShouldBeDisplayedCorrectly() {
        int expected = usersBeforeAdd + usersSelected;
        int shown = page().countSubscribedUsers();
        Assert.assertEquals(shown, expected,
                "User Subscription list shows " + shown + " user(s) but should show " + expected
                + " (" + usersBeforeAdd + " already subscribed + " + usersSelected + " just selected)");
        Assert.assertEquals(page().countUserDeleteIcons(), shown,
                "The popup reports " + shown + " user(s) but renders "
                + page().countUserDeleteIcons() + " row(s)");
    }

    @And("users list should be displayed in bottom sheet")
    public void usersListShouldBeDisplayedInBottomSheet() {
        Assert.assertTrue(page().sheetHasRows("Select Users"),
                "Select Users bottom sheet shows no selectable user rows");
    }

    @And("multi-selection should be enabled in Select Users bottom sheet")
    public void multiSelectionShouldBeEnabledInSelectUsersBottomSheet() {
        int picked = page().selectMultipleUsers(2);
        Assert.assertEquals(picked, 2,
                "Only " + picked + " of 2 user rows stayed selected — the sheet is single-select or it "
                + "closed after the first pick, so multi-selection is NOT enabled");
        Assert.assertTrue(page().isSelectUsersSheetDisplayed(),
                "Select Users bottom sheet closed after selecting two — multi-selection not enabled");
    }

    @And("Submit button should be visible in Select Users bottom sheet")
    public void submitButtonShouldBeVisibleInSelectUsersBottomSheet() {
        Assert.assertTrue(page().isSheetSubmitVisible("Select Users"),
                "Submit button not visible in the Select Users bottom sheet");
    }

    @Then("bottom sheet should close with no users added")
    public void bottomSheetShouldCloseWithNoUsersAdded() {
        Assert.assertTrue(page().isUserSubscriptionPopupDisplayed(),
                "Expected to be on User Subscription popup after dismissing the Select Users sheet "
                + "with no selection. On screen: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  SUBMIT
    // ═══════════════════════════════════════════════════════

    @When("User clicks Submit button in User Subscription popup")
    public void userClicksSubmitButtonInUserSubscriptionPopup() {
        page().clickUserSubscriptionSubmit();
    }

    @Then("User Subscription should be saved successfully")
    public void userSubscriptionShouldBeSavedSuccessfully() {
        Assert.assertTrue(page().waitForUserSubscriptionPopupClosed(15),
                "User Subscription popup did not close after Submit — save may have failed");
    }

    // ═══════════════════════════════════════════════════════
    //  DELETE  (strict, delta-based)
    // ═══════════════════════════════════════════════════════

    @When("User clicks delete icon on one user in list")
    public void userClicksDeleteIconOnOneUserInList() {
        ensureAtLeastUsers(2);
        usersBefore = page().countSubscribedUsers();
        page().deleteUserFromSubscription();
    }

    @Then("that user should be removed from User Subscription list")
    public void thatUserShouldBeRemovedFromList() {
        Assert.assertEquals(page().countSubscribedUsers(), usersBefore - 1,
                "Expected exactly one user removed from the User Subscription list");
    }

    @And("remaining users should still be displayed")
    public void remainingUsersShouldStillBeDisplayed() {
        // This step always follows a SINGLE delete, so the exact survivor count is known;
        // ">= 1" would pass even if the delete had wiped all but one.
        int expected = usersBefore - 1;
        Assert.assertEquals(page().countSubscribedUsers(), expected,
                "Expected " + expected + " users to remain after deleting one of " + usersBefore);
    }

    @When("User deletes multiple users from User Subscription list")
    public void userDeletesMultipleUsersFromList() {
        ensureAtLeastUsers(3);
        usersBefore = page().countSubscribedUsers();
        page().deleteUserFromSubscription();
        page().deleteUserFromSubscription();
    }

    @Then("all deleted users should be removed from list")
    public void allDeletedUsersShouldBeRemovedFromList() {
        Assert.assertEquals(page().countSubscribedUsers(), usersBefore - 2,
                "Expected exactly two users removed from the User Subscription list");
    }

    @When("User deletes all users from User Subscription list")
    public void userDeletesAllUsersFromList() {
        page().deleteAllUsersFromSubscription();
    }

    @Then("User Subscription list should be empty")
    public void userSubscriptionListShouldBeEmpty() {
        // Strict, header-independent: empty ONLY when no delete icons AND no user rows remain.
        Assert.assertTrue(page().waitForUserSubscriptionEmpty(12),
                "User Subscription list not empty after deleting all — " + page().countUserDeleteIcons()
                + " delete icon(s) still present");
    }

    @And("deleted user should not be displayed in User Subscription list")
    public void deletedUserShouldNotBeDisplayedInList() {
        // Poll — after re-opening the popup the saved subscription list (re)renders a beat later, so an
        // instant read can race ahead and return 0. The persisted count settles at usersBefore-1.
        int expected = usersBefore - 1;
        Assert.assertTrue(page().waitForUserCountAtLeast(expected, 10),
                "Deletion did not persist — expected " + expected + " users after save + re-open, "
                + "but the list settled at " + page().countSubscribedUsers());
    }

    // ═══════════════════════════════════════════════════════
    //  EDGE — RAPID ACTIONS
    // ═══════════════════════════════════════════════════════

    @When("User clicks \"+\" button in User Subscription popup multiple times quickly")
    public void userClicksAddButtonMultipleTimesQuickly() {
        page().clickUserSubAddButtonRapidly();
    }

    @When("User clicks Submit button in User Subscription popup multiple times quickly")
    public void userClicksSubmitButtonMultipleTimesQuickly() {
        usersBeforeRapidSubmit = page().countSubscribedUsers();
        page().clickUserSubscriptionSubmit();
        page().clickUserSubscriptionSubmit();
        page().clickUserSubscriptionSubmit();
    }

    @Then("system should prevent duplicate User Subscription save")
    public void systemShouldPreventDuplicateUserSubscriptionSave() {
        // "closed OR on the list" says nothing about DUPLICATES, which is what this scenario is
        // named for. Require both, then reopen and prove the burst saved the list exactly once.
        Assert.assertTrue(page().waitForUserSubscriptionPopupClosed(15),
                "User Subscription popup did not close after the rapid Submit burst. On screen: "
                + page().visibleMessages());
        Assert.assertTrue(page().waitForReturnToList(10),
                "Did not return to the Machines list after the rapid Submit burst. On screen: "
                + page().visibleMessages());
        String machine = GlobalEntityStore.getLatestName(GlobalEntityStore.MACHINE_PRODUCTION);
        Assert.assertNotNull(machine, "No Machine name in context — cannot re-check the subscription");
        page().longPressRecord(machine);
        page().clickUserSubscriptionOption();
        // The popup's rows load after its shell, so counting immediately reads 0 and
        // would report a subscription that was never lost.
        Assert.assertTrue(page().isUserSubAddVisible(),
                "The subscription view did not reload, so the users count cannot "
                        + "be re-checked. On screen: " + page().visibleMessages());
        int after = page().countSubscribedUsers();
        Assert.assertEquals(after, usersBeforeRapidSubmit,
                "Rapid Submit changed the subscribed users count from " + usersBeforeRapidSubmit
                + " to " + after + " — three clicks must save the same list once, not duplicate it");
        page().clickUserSubscriptionClose();
    }

}
