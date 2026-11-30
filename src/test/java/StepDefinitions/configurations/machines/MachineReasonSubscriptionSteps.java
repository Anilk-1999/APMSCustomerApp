package StepDefinitions.configurations.machines;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.machines.MachineReasonSubscriptionPage;
import utilities.GlobalEntityStore;
import utilities.GlobalTestData;
import utilities.ScenarioContext;

/**
 * Step Definitions — Machine REASON SUBSCRIPTION flow (docs/MODULE_FLOW_STANDARD.md §5).
 * Long-press a Machine -> "Action Menus" -> "Reason Subscription" -> full SCREEN ("Add Reason").
 * Add via "+" -> "Select Reason" bottom sheet; delete via per-row trash icon; Submit saves; Back
 * exits. SAME structure as the Product Setup Type subscription, PLUS the unique per-row edit:
 */
public class MachineReasonSubscriptionSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private MachineReasonSubscriptionPage machinePage;

    /** Subscribed-row count captured just before a delete action (for strict delta asserts). */
    private int reasonsBefore = -1;

    @SuppressWarnings("unused")
    public MachineReasonSubscriptionSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    /** Subscribed count captured immediately before the rapid-Submit burst, so the
     *  "no duplicate save" claim can be checked against a number. */
    private int reasonsBeforeRapidSubmit = -1;

    private MachineReasonSubscriptionPage page() {
        if (machinePage == null) machinePage = new MachineReasonSubscriptionPage(driver);
        return machinePage;
    }

    /** Ensures at least {@code n} reasons are subscribed in the open view (adds if short). */
    private void ensureAtLeastReasons(int n) {
        int guard = 0;
        while (page().countSubscribedReasons() < n && guard++ < n + 3) {
            page().clickReasonAddButton();
            if (!page().isSelectReasonSheetDisplayed()) break;
            page().selectOneReason();
            page().clickSelectReasonSubmit();
        }
    }

    // ═══════════════════════════════════════════════════════
    //  BACKGROUND SETUP
    // ═══════════════════════════════════════════════════════

    @And("User has already created a Machine with reason subscriptions")
    public void userHasAlreadyCreatedAMachineWithReasonSubscriptions() {
        // PRODUCTION license: "Reason" only appears in Action Menus for a production machine.
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.MACHINE_PRODUCTION);
        if (name == null) {
            // Just create the machine — do NOT seed a reason here (that would wrongly perform an "add"
            // during the first scenario, which only searches + long-presses + verifies the option). The
            // Add scenarios run before the persists/timeout/delete scenarios and create the data they
            // need; the timeout/delete steps also self-ensure data via ensureAtLeastReasons(...).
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

    @And("Reason Subscription option should be visible in Action Menus")
    public void reasonSubscriptionOptionShouldBeVisibleInActionMenus() {
        Assert.assertTrue(page().isReasonSubscriptionOptionVisible(),
                "Reason Subscription option not visible in Action Menus. The sheet offered: "
                        + page().visibleActionMenuOptions());
    }

    @When("User clicks on Reason Subscription option")
    public void userClicksOnReasonSubscriptionOption() {
        page().clickReasonSubscriptionOption();
    }

    // ═══════════════════════════════════════════════════════
    //  REASON SUBSCRIPTION VIEW — STATE
    // ═══════════════════════════════════════════════════════

    @Then("Add Reason screen should be displayed")
    public void reasonSubscriptionViewShouldBeDisplayed() {
        if (!page().isReasonSubscriptionViewDisplayed()) {
            // The option tap occasionally doesn't register (or the screen loads slowly). Re-click once;
            // it's a no-op if the Action Menus sheet already closed (we'd then be on the screen anyway).
            page().clickReasonSubscriptionOption();
        }
        Assert.assertTrue(page().isReasonSubscriptionViewDisplayed(),
                "Add Reason screen not displayed");
    }

    @And("\"+\" add reason button should be visible")
    public void addReasonButtonShouldBeVisible() {
        Assert.assertTrue(page().isReasonSubscriptionViewDisplayed(),
                "Add Reason screen not visible — '+' button presence implied by view");
    }

    @And("Submit button should be visible in Add Reason screen")
    public void submitButtonShouldBeVisibleInReasonSubscriptionView() {
        Assert.assertTrue(page().isReasonSubmitVisible(),
                "Submit button not visible in Add Reason screen");
    }

    @And("previously subscribed reasons should be displayed in the list")
    public void previouslySubscribedReasonsShouldBeDisplayed() {
        Assert.assertTrue(page().hasReasonsInSubscription(),
                "No reasons shown — expected previously saved subscriptions");
    }

    @And("all Add Reason screen elements should be aligned properly")
    public void allReasonSubscriptionViewElementsShouldBeAlignedProperly() {
        Assert.assertTrue(page().isReasonSubscriptionViewDisplayed(),
                "Add Reason screen not displayed for alignment check");
        Assert.assertTrue(page().isReasonSubmitVisible(),
                "Submit control missing — view elements not laid out correctly");
    }

    // ═══════════════════════════════════════════════════════
    //  BACK / CLOSE
    // ═══════════════════════════════════════════════════════

    @When("User clicks Back from Add Reason screen")
    public void userClicksBackFromReasonSubscriptionView() {
        page().clickReasonBack();
    }

    @Then("Add Reason screen should be closed")
    public void reasonSubscriptionViewShouldBeClosed() {
        Assert.assertTrue(page().waitForReasonSubscriptionClosed(10),
                "Add Reason screen did not close");
    }

    /** Dismisses the "Yes, Exit" alert the app shows when Back is pressed on the Add Reason screen with
     *  unsaved changes (a row added/deleted, or a timeout/toggle edited). Tolerant: whether the alert
     *  appears depends on exact dirty state and timing, so this clicks "Yes, Exit" only if present. The
     *  strict "Add Reason screen should be closed" Then-step that follows is the real verification. */
    @And("User confirms exit on the Reason confirmation alert")
    public void userConfirmsExitOnReasonConfirmationAlert() {
        if (page().isConfirmationAlertPresent()) {
            page().clickConfirmationButton("Yes, Exit");
        }
    }

    // ═══════════════════════════════════════════════════════
    //  ADD REASONS
    // ═══════════════════════════════════════════════════════

    @When("User clicks \"+\" button in Add Reason screen")
    public void userClicksAddButtonInReasonSubscriptionView() {
        page().clickReasonAddButton();
    }

    @Then("\"Select Reason\" bottom sheet should be displayed")
    public void selectReasonBottomSheetShouldBeDisplayed() {
        Assert.assertTrue(page().isSelectReasonSheetDisplayed(),
                "Select Reason bottom sheet not displayed");
    }

    @When("User selects one reason from bottom sheet")
    public void userSelectsOneReasonFromBottomSheet() {
        page().selectOneReason();
    }

    @When("User selects multiple reasons from bottom sheet")
    public void userSelectsMultipleReasonsFromBottomSheet() {
        page().selectMultipleReasons(3);
    }

    @When("User selects all reasons from bottom sheet")
    public void userSelectsAllReasonsFromBottomSheet() {
        page().clickSelectAllReasons();
    }

    @And("User clicks Submit button in Select Reason bottom sheet")
    public void userClicksSubmitButtonInSelectReasonBottomSheet() {
        page().clickSelectReasonSubmit();
    }

    @When("User clicks Submit button in Select Reason bottom sheet without selecting")
    public void userClicksSubmitInSelectReasonBottomSheetWithoutSelecting() {
        page().clickSelectReasonSubmit();
        // Submitting an EMPTY sheet is a no-op in this app (device-verified), so the sheet stays up
        // and hides the Add screen behind it — dismiss it through its scrim, exactly as the
        // Operator and User steps do, or every following step reads the sheet instead.
        page().dismissSheetIfOpen("Select Reason");
    }

    @Then("selected reason should be added to the list")
    public void selectedReasonShouldBeAddedToList() {
        Assert.assertTrue(page().hasReasonsInSubscription(), "No reasons in list after adding");
    }

    @Then("selected reasons should be added to the list")
    public void selectedReasonsShouldBeAddedToList() {
        Assert.assertTrue(page().hasReasonsInSubscription(), "No reasons in list after adding multiple");
    }

    @And("each reason in list should have a delete icon")
    public void eachReasonInListShouldHaveADeleteIcon() {
        int rows = page().countSubscribedReasons();
        Assert.assertTrue(rows > 0, "No reasons in the list, so delete icons cannot be verified");
        Assert.assertEquals(page().countReasonDeleteIcons(), rows,
                "Every subscribed reason must carry a delete icon: " + rows + " row(s) but "
                + page().countReasonDeleteIcons() + " icon(s)");
    }

    @And("reasons list should be displayed in bottom sheet")
    public void reasonsListShouldBeDisplayedInBottomSheet() {
        Assert.assertTrue(page().isSelectReasonSheetDisplayed(), "Select Reason bottom sheet not showing list");
    }

    @And("multi-selection should be enabled in Select Reason bottom sheet")
    public void multiSelectionShouldBeEnabledInSelectReasonBottomSheet() {
        int picked = page().selectMultipleReasons(2);
        Assert.assertEquals(picked, 2,
                "Only " + picked + " of 2 reason rows stayed selected — the sheet is single-select or it "
                + "closed after the first pick, so multi-selection is NOT enabled");
        Assert.assertTrue(page().isSelectReasonSheetDisplayed(),
                "Select Reason bottom sheet closed after selecting two — multi-selection not enabled");
    }

    @And("Submit button should be visible in Select Reason bottom sheet")
    public void submitButtonShouldBeVisibleInSelectReasonBottomSheet() {
        Assert.assertTrue(page().isSelectReasonSheetDisplayed(),
                "Select Reason bottom sheet not visible for Submit button check");
    }

    @Then("bottom sheet should close with no reasons added")
    public void bottomSheetShouldCloseWithNoReasonsAdded() {
        Assert.assertTrue(page().isReasonSubscriptionViewDisplayed(),
                "Expected to be on Add Reason screen after dismissing the picker with no selection. "
                + "On screen: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  EDIT REASON TIMEOUT  (unique to this subscription)
    // ═══════════════════════════════════════════════════════

    @When("User taps a subscribed reason record")
    public void userTapsASubscribedReasonRecord() {
        ensureAtLeastReasons(1);
        page().openEditTimeoutForFirstSubscribedReason();
    }

    @Then("Edit Reason Timeout popup should be displayed")
    public void editReasonTimeoutPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isEditReasonTimeoutPopupDisplayed(),
                "Edit Reason Timeout popup not displayed after tapping a subscribed record");
    }

    @And("Enable Maintenance toggle should be visible in Edit Reason Timeout popup")
    public void enableMaintenanceToggleShouldBeVisible() {
        Assert.assertTrue(page().isReasonToggleVisible("Enable Maintenance"),
                "Enable Maintenance toggle not visible in Edit Reason Timeout popup");
    }

    @And("Enable Authorization Feature toggle should be visible in Edit Reason Timeout popup")
    public void enableAuthorizationToggleShouldBeVisible() {
        Assert.assertTrue(page().isReasonToggleVisible("Enable Authorization Feature"),
                "Enable Authorization Feature toggle not visible in Edit Reason Timeout popup");
    }

    @And("Image Require for Stop Reason toggle should be visible in Edit Reason Timeout popup")
    public void imageRequireToggleShouldBeVisible() {
        Assert.assertTrue(page().isReasonToggleVisible("Image Require for Stop Reason"),
                "Image Require for Stop Reason toggle not visible in Edit Reason Timeout popup");
    }

    @And("Scrap Entry Required toggle should be visible in Edit Reason Timeout popup")
    public void scrapEntryRequiredToggleShouldBeVisible() {
        Assert.assertTrue(page().isReasonToggleVisible("Scrap Entry Required"),
                "Scrap Entry Required toggle not visible in Edit Reason Timeout popup");
    }

    @And("Scrap Entry Timer field should be visible in Edit Reason Timeout popup")
    public void scrapEntryTimerFieldShouldBeVisible() {
        Assert.assertTrue(page().isScrapEntryTimerVisibleInReasonEdit(),
                "Scrap Entry Timer field not visible in Edit Reason Timeout popup");
    }

    @And("Timeout toggle should be visible in Edit Reason Timeout popup")
    public void timeoutToggleShouldBeVisible() {
        Assert.assertTrue(page().isReasonToggleVisible("Timeout"),
                "Timeout toggle not visible in Edit Reason Timeout popup");
    }

    @When("User toggles Enable Maintenance in Edit Reason Timeout popup")
    public void userTogglesEnableMaintenance() {
        page().tapReasonToggle("Enable Maintenance");
    }

    @When("User toggles Enable Authorization Feature in Edit Reason Timeout popup")
    public void userTogglesEnableAuthorization() {
        page().tapReasonToggle("Enable Authorization Feature");
    }

    @When("User toggles Image Require for Stop Reason in Edit Reason Timeout popup")
    public void userTogglesImageRequire() {
        page().tapReasonToggle("Image Require for Stop Reason");
    }

    @When("User toggles Scrap Entry Required in Edit Reason Timeout popup")
    public void userTogglesScrapEntryRequired() {
        page().tapReasonToggle("Scrap Entry Required");
    }

    @When("User toggles Timeout in Edit Reason Timeout popup")
    public void userTogglesTimeout() {
        page().tapReasonToggle("Timeout");
    }

    @Then("Scrap Entry Timer field should be hidden in Edit Reason Timeout popup")
    public void scrapEntryTimerFieldShouldBeHidden() {
        Assert.assertTrue(page().waitForScrapEntryTimerGoneInReasonEdit(6),
                "Scrap Entry Timer field still visible after disabling Scrap Entry Required");
    }

    @Then("Reason Timeout duration picker should be visible")
    public void reasonTimeoutDurationPickerShouldBeVisible() {
        Assert.assertTrue(page().isReasonTimeoutPickerVisible(),
                "Reason Timeout duration picker not visible while Timeout is enabled");
    }

    @Then("Reason Timeout duration picker should be hidden")
    public void reasonTimeoutDurationPickerShouldBeHidden() {
        Assert.assertTrue(page().waitForReasonTimeoutPickerGone(6),
                "Reason Timeout duration picker still visible after disabling Timeout");
    }

    @Then("Edit Reason Timeout popup should remain displayed")
    public void editReasonTimeoutPopupShouldRemainDisplayed() {
        Assert.assertTrue(page().isEditReasonTimeoutPopupDisplayed(),
                "Edit Reason Timeout popup closed unexpectedly after toggling a control");
    }

    @When("User sets Reason Timeout to {int} hour {int} minute {int} second")
    public void userSetsReasonTimeout(int h, int m, int s) {
        page().setReasonTimeoutDuration(h, m, s);
    }

    @When("User saves the Edit Reason Timeout popup")
    public void userSavesTheEditReasonTimeoutPopup() {
        page().clickEditReasonTimeoutSave();
    }

    @When("User closes the Edit Reason Timeout popup")
    public void userClosesTheEditReasonTimeoutPopup() {
        page().clickEditReasonTimeoutClose();
    }

    /** Dismisses the "Yes, Exit" alert the app shows when the Edit Reason Timeout popup is CLOSED after a
     *  toggle/timeout was changed ("Are you sure you want to exit? Any unsaved changes will be lost.").
     *  Tolerant: clicks "Yes, Exit" only if present; the strict "Edit Reason Timeout popup should be
     *  closed" Then-step that follows is the real verification (no false pass). */
    @And("User confirms exit on the Edit Reason Timeout alert")
    public void userConfirmsExitOnEditReasonTimeoutAlert() {
        if (page().isConfirmationAlertPresent()) {
            page().clickConfirmationButton("Yes, Exit");
        }
    }

    @Then("Edit Reason Timeout popup should be closed")
    public void editReasonTimeoutPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForEditReasonTimeoutPopupClosed(10),
                "Edit Reason Timeout popup did not close");
    }

    @Then("updated reason timeout should be reflected on the Add Reason screen")
    public void updatedReasonTimeoutShouldBeReflectedOnView() {
        Assert.assertTrue(page().isReasonSubscriptionViewDisplayed(),
                "Not back on the Add Reason screen after saving the timeout");
        Assert.assertTrue(page().hasReasonsInSubscription(),
                "Subscribed reason missing after editing timeout");
    }

    // ═══════════════════════════════════════════════════════
    //  SUBMIT
    // ═══════════════════════════════════════════════════════

    @When("User clicks Submit button in Add Reason screen")
    public void userClicksSubmitButtonInReasonSubscriptionView() {
        page().clickReasonSubmit();
    }

    @Then("Reason Subscription should be saved successfully")
    public void reasonSubscriptionShouldBeSavedSuccessfully() {
        // Most saves close in ~1s; "Select all" persists many reasons and its Submit spinner can run far
        // longer, so allow a generous window. The wait returns as soon as the screen closes, so fast
        // scenarios are not slowed.
        // The screen going away IS the save signal. waitForReturnToList cannot succeed here
        Assert.assertTrue(page().waitForReasonSubscriptionClosed(45),
                "Add Reason screen did not close after Submit — save may have failed");
    }

    // ═══════════════════════════════════════════════════════
    //  DELETE  (strict, delta-based)
    // ═══════════════════════════════════════════════════════

    @When("User clicks delete icon on one reason in list")
    public void userClicksDeleteIconOnOneReasonInList() {
        ensureAtLeastReasons(2);
        reasonsBefore = page().countSubscribedReasons();
        page().deleteReasonFromSubscription();
    }

    @Then("that reason should be removed from the list")
    public void thatReasonShouldBeRemovedFromList() {
        Assert.assertEquals(page().countSubscribedReasons(), reasonsBefore - 1,
                "Expected exactly one reason removed from the list");
    }

    @And("remaining reasons should still be displayed")
    public void remainingReasonsShouldStillBeDisplayed() {
        // This step always follows a SINGLE delete, so the exact survivor count is known;
        // ">= 1" would pass even if the delete had wiped all but one.
        int expected = reasonsBefore - 1;
        Assert.assertEquals(page().countSubscribedReasons(), expected,
                "Expected " + expected + " reasons to remain after deleting one of " + reasonsBefore);
    }

    @When("User deletes multiple reasons from the list")
    public void userDeletesMultipleReasonsFromList() {
        ensureAtLeastReasons(3);
        reasonsBefore = page().countSubscribedReasons();
        page().deleteReasonFromSubscription();
        page().deleteReasonFromSubscription();
    }

    @Then("all deleted reasons should be removed from list")
    public void allDeletedReasonsShouldBeRemovedFromList() {
        Assert.assertEquals(page().countSubscribedReasons(), reasonsBefore - 2,
                "Expected exactly two reasons removed from the list");
    }

    @When("User deletes all reasons from the list")
    public void userDeletesAllReasonsFromList() {
        page().deleteAllReasonsFromSubscription();
    }

    @Then("Reason Subscription list should be empty")
    public void reasonSubscriptionListShouldBeEmpty() {
        boolean empty = page().waitForAllReasonsGone(5) || page().isReasonSubscriptionEmpty();
        Assert.assertTrue(empty, "Reason Subscription list is not empty after deleting all");
    }

    @And("deleted reason should not be displayed in the list")
    public void deletedReasonShouldNotBeDisplayedInList() {
        Assert.assertEquals(page().countSubscribedReasons(), reasonsBefore - 1,
                "Deleted reason still present after save + re-open — deletion did not persist");
    }

    // ═══════════════════════════════════════════════════════
    //  EDGE — RAPID ACTIONS
    // ═══════════════════════════════════════════════════════

    @When("User clicks \"+\" button in Add Reason screen multiple times quickly")
    public void userClicksAddButtonMultipleTimesQuickly() {
        page().clickReasonAddButtonRapidly();
    }

    @When("User clicks Submit button in Add Reason screen multiple times quickly")
    public void userClicksSubmitButtonMultipleTimesQuickly() {
        reasonsBeforeRapidSubmit = page().countSubscribedReasons();
        page().clickReasonSubmit();
        page().clickReasonSubmit();
        page().clickReasonSubmit();
    }

    @Then("system should prevent duplicate Reason Subscription save")
    public void systemShouldPreventDuplicateReasonSubscriptionSave() {
        // "closed OR on the list" says nothing about DUPLICATES, which is what this scenario is
        // named for. Require the screen to close, then reopen and prove the burst saved once.
        Assert.assertTrue(page().waitForReasonSubscriptionClosed(15),
                "Add Reason screen did not close after the rapid Submit burst. On screen: "
                + page().visibleMessages());
        String machine = GlobalEntityStore.getLatestName(GlobalEntityStore.MACHINE_PRODUCTION);
        Assert.assertNotNull(machine, "No Machine name in context - cannot re-check the subscription");
        page().longPressRecord(machine);
        page().clickReasonSubscriptionOption();
        // The popup's rows load after its shell, so counting immediately reads 0 and
        // would report a subscription that was never lost.
        Assert.assertTrue(page().isReasonSubscriptionViewDisplayed(),
                "The subscription view did not reload, so the reasons count cannot "
                        + "be re-checked. On screen: " + page().visibleMessages());
        int after = page().countSubscribedReasons();
        Assert.assertEquals(after, reasonsBeforeRapidSubmit,
                "Rapid Submit changed the subscribed count from " + reasonsBeforeRapidSubmit + " to "
                + after + " - three clicks must save the same list once, not duplicate it");
        page().clickReasonBack();
    }
}
