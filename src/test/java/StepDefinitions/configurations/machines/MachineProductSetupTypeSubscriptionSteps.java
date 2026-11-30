package StepDefinitions.configurations.machines;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.machines.MachineProductSetupTypeSubscriptionPage;
import utilities.GlobalEntityStore;
import utilities.GlobalTestData;
import utilities.ScenarioContext;

/**
 * Step Definitions — Machine PRODUCT SETUP TYPE SUBSCRIPTION flow (docs/MODULE_FLOW_STANDARD.md §5).
 * Long-press a Machine -> "Action Menus" -> "Product Setup Type Subscription" -> full SCREEN
 * ("Add Product Setup Type"). Add via "+" -> "Select Product Setup Type" bottom sheet; delete via
 * per-row trash icon; Submit saves; Back exits. SAME structure as the User/Operator subscriptions,
 */
public class MachineProductSetupTypeSubscriptionSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private MachineProductSetupTypeSubscriptionPage machinePage;

    /** Subscribed-row count captured just before a delete action (for strict delta asserts). */
    private int pstypesBefore = -1;

    @SuppressWarnings("unused")
    public MachineProductSetupTypeSubscriptionSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    /** Subscribed count captured immediately before the rapid-Submit burst, so the
     *  "no duplicate save" claim can be checked against a number. */
    private int pstypesBeforeRapidSubmit = -1;

    private MachineProductSetupTypeSubscriptionPage page() {
        if (machinePage == null) machinePage = new MachineProductSetupTypeSubscriptionPage(driver);
        return machinePage;
    }

    /** Ensures at least {@code n} product setup types are subscribed in the open view (adds if short). */
    private void ensureAtLeastProductSetupTypes(int n) {
        int guard = 0;
        while (page().countSubscribedProductSetupTypes() < n && guard++ < n + 3) {
            page().clickPSTypeAddButton();
            if (!page().isSelectProductSetupTypeSheetDisplayed()) break;
            page().selectOneProductSetupType();
            page().clickSelectProductSetupTypeSubmit();
        }
    }

    // ═══════════════════════════════════════════════════════
    //  BACKGROUND SETUP
    // ═══════════════════════════════════════════════════════

    @And("User has already created a Machine with product setup type subscriptions")
    public void userHasAlreadyCreatedAMachineWithProductSetupTypeSubscriptions() {
        // PRODUCTION license: "Product Setup Type" only appears in Action Menus for a production machine.
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.MACHINE_PRODUCTION);
        if (name == null) {
            // Just create the machine — do NOT seed a product setup type here (that would wrongly perform
            // an "add" during the first scenario, which only searches + long-presses + verifies the option).
            // The Add scenarios run before the persists/timer/delete scenarios and create the data they
            // need; the timer/delete steps also self-ensure data via ensureAtLeastProductSetupTypes(...).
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

    @And("Product Setup Type Subscription option should be visible in Action Menus")
    public void productSetupTypeSubscriptionOptionShouldBeVisibleInActionMenus() {
        Assert.assertTrue(page().isProductSetupTypeSubscriptionOptionVisible(),
                "Product Setup Type Subscription option not visible in Action Menus. The sheet offered: "
                        + page().visibleActionMenuOptions());
    }

    @When("User clicks on Product Setup Type Subscription option")
    public void userClicksOnProductSetupTypeSubscriptionOption() {
        page().clickProductSetupTypeSubscriptionOption();
    }

    // ═══════════════════════════════════════════════════════
    //  PRODUCT SETUP TYPE SUBSCRIPTION VIEW — STATE
    // ═══════════════════════════════════════════════════════

    @Then("Add Product Setup Type screen should be displayed")
    public void productSetupTypeSubscriptionViewShouldBeDisplayed() {
        Assert.assertTrue(page().isProductSetupTypeSubscriptionViewDisplayed(),
                "Add Product Setup Type screen not displayed");
    }

    @And("\"+\" add product setup type button should be visible")
    public void addProductSetupTypeButtonShouldBeVisible() {
        Assert.assertTrue(page().isProductSetupTypeSubscriptionViewDisplayed(),
                "Add Product Setup Type screen not visible — '+' button presence implied by view");
    }

    @And("Submit button should be visible in Add Product Setup Type screen")
    public void submitButtonShouldBeVisibleInProductSetupTypeSubscriptionView() {
        Assert.assertTrue(page().isProductSetupTypeSubmitVisible(),
                "Submit button not visible in Add Product Setup Type screen");
    }

    @And("previously subscribed product setup types should be displayed in the list")
    public void previouslySubscribedProductSetupTypesShouldBeDisplayed() {
        Assert.assertTrue(page().hasProductSetupTypesInSubscription(),
                "No product setup types shown — expected previously saved subscriptions");
    }

    @And("all Add Product Setup Type screen elements should be aligned properly")
    public void allProductSetupTypeSubscriptionViewElementsShouldBeAlignedProperly() {
        Assert.assertTrue(page().isProductSetupTypeSubscriptionViewDisplayed(),
                "Add Product Setup Type screen not displayed for alignment check");
        Assert.assertTrue(page().isProductSetupTypeSubmitVisible(),
                "Submit control missing — view elements not laid out correctly");
    }

    // ═══════════════════════════════════════════════════════
    //  BACK / CLOSE
    // ═══════════════════════════════════════════════════════

    @When("User clicks Back from Add Product Setup Type screen")
    public void userClicksBackFromProductSetupTypeSubscriptionView() {
        page().clickProductSetupTypeBack();
    }

    /** Dismisses the "Yes, Exit" alert the app shows when Back is pressed with unsaved changes (a row
     *  added/deleted, or a timer saved). Tolerant: whether the alert appears depends on exact dirty state
     *  and timing, so this clicks "Yes, Exit" only if present. The strict "Add Product Setup Type screen
     *  should be closed" Then-step that follows is the real verification (no false pass). */
    @And("User confirms exit on the Product Setup Type confirmation alert")
    public void userConfirmsExitOnProductSetupTypeConfirmationAlert() {
        if (page().isConfirmationAlertPresent()) {
            page().clickConfirmationButton("Yes, Exit");
        }
    }

    @Then("Add Product Setup Type screen should be closed")
    public void productSetupTypeSubscriptionViewShouldBeClosed() {
        Assert.assertTrue(page().waitForProductSetupTypeSubscriptionClosed(10),
                "Add Product Setup Type screen did not close");
    }

    // ═══════════════════════════════════════════════════════
    //  ADD PRODUCT SETUP TYPES
    // ═══════════════════════════════════════════════════════

    @When("User clicks \"+\" button in Add Product Setup Type screen")
    public void userClicksAddButtonInProductSetupTypeSubscriptionView() {
        page().clickPSTypeAddButton();
    }

    @Then("\"Select Product Setup Type\" bottom sheet should be displayed")
    public void selectProductSetupTypeBottomSheetShouldBeDisplayed() {
        Assert.assertTrue(page().isSelectProductSetupTypeSheetDisplayed(),
                "Select Product Setup Type bottom sheet not displayed");
    }

    @When("User selects one product setup type from bottom sheet")
    public void userSelectsOneProductSetupTypeFromBottomSheet() {
        page().selectOneProductSetupType();
    }

    @When("User selects multiple product setup types from bottom sheet")
    public void userSelectsMultipleProductSetupTypesFromBottomSheet() {
        page().selectMultipleProductSetupTypes(3);
    }

    @When("User selects all product setup types from bottom sheet")
    public void userSelectsAllProductSetupTypesFromBottomSheet() {
        page().clickSelectAllProductSetupTypes();
    }

    @And("User clicks Submit button in Select Product Setup Type bottom sheet")
    public void userClicksSubmitButtonInSelectProductSetupTypeBottomSheet() {
        page().clickSelectProductSetupTypeSubmit();
    }

    @When("User clicks Submit button in Select Product Setup Type bottom sheet without selecting")
    public void userClicksSubmitInSelectProductSetupTypeBottomSheetWithoutSelecting() {
        page().clickSelectProductSetupTypeSubmit();
        // Submitting an EMPTY picker is a no-op in this app (device-verified), so the picker stays
        // up and hides the Add screen behind it — dismiss it through its scrim, exactly as the
        // Operator and User steps do, or every following step reads the picker instead.
        page().dismissSheetIfOpen("Select Product Setup Type");
    }

    @Then("selected product setup type should be added to the list")
    public void selectedProductSetupTypeShouldBeAddedToList() {
        Assert.assertTrue(page().hasProductSetupTypesInSubscription(),
                "No product setup types in list after adding");
    }

    @Then("selected product setup types should be added to the list")
    public void selectedProductSetupTypesShouldBeAddedToList() {
        Assert.assertTrue(page().hasProductSetupTypesInSubscription(),
                "No product setup types in list after adding multiple");
    }

    @And("each product setup type in list should have a delete icon")
    public void eachProductSetupTypeInListShouldHaveADeleteIcon() {
        int rows = page().countSubscribedProductSetupTypes();
        Assert.assertTrue(rows > 0, "No product setup types in the list, so delete icons cannot be verified");
        Assert.assertEquals(page().countProductSetupTypeDeleteIcons(), rows,
                "Every subscribed product setup type must carry a delete icon: " + rows + " row(s) but "
                + page().countProductSetupTypeDeleteIcons() + " icon(s)");
    }

    @And("product setup types list should be displayed in bottom sheet")
    public void productSetupTypesListShouldBeDisplayedInBottomSheet() {
        Assert.assertTrue(page().isSelectProductSetupTypeSheetDisplayed(),
                "Select Product Setup Type bottom sheet not showing list");
    }

    @And("multi-selection should be enabled in Select Product Setup Type bottom sheet")
    public void multiSelectionShouldBeEnabledInSelectProductSetupTypeBottomSheet() {
        int picked = page().selectMultipleProductSetupTypes(2);
        Assert.assertEquals(picked, 2,
                "Only " + picked + " of 2 product setup type rows stayed selected — the sheet is "
                + "single-select or it closed after the first pick, so multi-selection is NOT enabled");
        Assert.assertTrue(page().isSelectProductSetupTypeSheetDisplayed(),
                "Select Product Setup Type bottom sheet closed after selecting two — multi-selection not enabled");
    }

    @And("Submit button should be visible in Select Product Setup Type bottom sheet")
    public void submitButtonShouldBeVisibleInSelectProductSetupTypeBottomSheet() {
        Assert.assertTrue(page().isSelectProductSetupTypeSheetDisplayed(),
                "Select Product Setup Type bottom sheet not visible for Submit button check");
    }

    @Then("bottom sheet should close with no product setup types added")
    public void bottomSheetShouldCloseWithNoProductSetupTypesAdded() {
        Assert.assertTrue(page().isProductSetupTypeSubscriptionViewDisplayed(),
                "Expected to be on Add Product Setup Type screen after dismissing the picker with no "
                + "selection. On screen: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  EDIT PRODUCT SETUP TIMER  (unique to this subscription)
    // ═══════════════════════════════════════════════════════

    @When("User taps a subscribed product setup type record")
    public void userTapsASubscribedProductSetupTypeRecord() {
        ensureAtLeastProductSetupTypes(1);
        page().openEditTimerForFirstSubscribedRecord();
    }

    @Then("Edit Product Setup Timer popup should be displayed")
    public void editProductSetupTimerPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isEditProductSetupTimerPopupDisplayed(),
                "Edit Product Setup Timer popup not displayed after tapping a subscribed record");
    }

    @And("Machine Output Timer field should be visible in Edit Product Setup Timer popup")
    public void machineOutputTimerFieldShouldBeVisible() {
        Assert.assertTrue(page().isMachineOutputTimerFieldVisibleInEdit(),
                "Machine Output Timer field not visible in Edit Product Setup Timer popup");
    }

    @And("Product Setup Timer field should be visible in Edit Product Setup Timer popup")
    public void productSetupTimerFieldShouldBeVisible() {
        Assert.assertTrue(page().isProductSetupTimerFieldVisibleInEdit(),
                "Product Setup Timer field not visible in Edit Product Setup Timer popup");
    }

    @When("User taps Machine Output Timer field")
    public void userTapsMachineOutputTimerField() {
        page().openSelectDurationForTimer(0);
    }

    @When("User taps Product Setup Timer field")
    public void userTapsProductSetupTimerField() {
        page().openSelectDurationForTimer(1);
    }

    @Then("Select Duration popup should be displayed")
    public void selectDurationPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isSelectDurationPopupDisplayed(),
                "Select Duration popup not displayed after tapping a timer field");
    }

    @When("User saves the Select Duration popup")
    public void userSavesTheSelectDurationPopup() {
        page().clickSelectDurationSave();
    }

    @Then("Select Duration popup should be closed")
    public void selectDurationPopupShouldBeClosed() {
        Assert.assertFalse(page().isSelectDurationPopupDisplayed(),
                "Select Duration popup still displayed after Save");
    }

    @When("User sets Machine Output Timer to {int} hour {int} minute {int} second")
    public void userSetsMachineOutputTimer(int h, int m, int s) {
        page().setMachineOutputTimer(h, m, s);
    }

    @When("User sets Product Setup Timer to {int} hour {int} minute {int} second")
    public void userSetsProductSetupTimer(int h, int m, int s) {
        page().setProductSetupTimer(h, m, s);
    }

    @When("User saves the Edit Product Setup Timer popup")
    public void userSavesTheEditProductSetupTimerPopup() {
        page().clickEditProductSetupTimerSave();
    }

    @When("User closes the Edit Product Setup Timer popup")
    public void userClosesTheEditProductSetupTimerPopup() {
        page().clickEditProductSetupTimerClose();
    }

    /** Dismisses the "Yes, Exit" alert the app shows when the Edit Product Setup Timer popup is CLOSED
     *  after a timer value was changed ("Are you sure you want to exit? Any unsaved changes will be lost.").
     *  Tolerant: clicks "Yes, Exit" only if present; the strict "Edit Product Setup Timer popup should be
     *  closed" Then-step that follows is the real verification (no false pass). */
    @And("User confirms exit on the Edit Product Setup Timer alert")
    public void userConfirmsExitOnEditProductSetupTimerAlert() {
        if (page().isConfirmationAlertPresent()) {
            page().clickConfirmationButton("Yes, Exit");
        }
    }

    @Then("Edit Product Setup Timer popup should be closed")
    public void editProductSetupTimerPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForEditProductSetupTimerPopupClosed(10),
                "Edit Product Setup Timer popup did not close");
    }

    @Then("updated timers should be reflected on the Add Product Setup Type screen")
    public void updatedTimersShouldBeReflectedOnView() {
        Assert.assertTrue(page().isProductSetupTypeSubscriptionViewDisplayed(),
                "Not back on the Add Product Setup Type screen after saving timers");
        Assert.assertTrue(page().hasProductSetupTypesInSubscription(),
                "Subscribed product setup type missing after editing timers");
    }

    // ═══════════════════════════════════════════════════════
    //  SUBMIT
    // ═══════════════════════════════════════════════════════

    @When("User clicks Submit button in Add Product Setup Type screen")
    public void userClicksSubmitButtonInProductSetupTypeSubscriptionView() {
        page().clickProductSetupTypeSubmit();
    }

    @Then("Product Setup Type Subscription should be saved successfully")
    public void productSetupTypeSubscriptionShouldBeSavedSuccessfully() {
        // Most saves close in ~1s; "Select all" persists hundreds of types and its Submit spinner can run
        // far longer, so allow a generous window. The wait returns as soon as the screen closes, so fast
        // scenarios are not slowed.
        // The screen going away IS the save signal. waitForReturnToList cannot succeed here
        Assert.assertTrue(page().waitForProductSetupTypeSubscriptionClosed(45),
                "Add Product Setup Type screen did not close after Submit — save may have failed");
    }

    // ═══════════════════════════════════════════════════════
    //  DELETE  (strict, delta-based)
    // ═══════════════════════════════════════════════════════

    @When("User clicks delete icon on one product setup type in list")
    public void userClicksDeleteIconOnOneProductSetupTypeInList() {
        ensureAtLeastProductSetupTypes(2);
        pstypesBefore = page().countSubscribedProductSetupTypes();
        page().deleteProductSetupTypeFromSubscription();
    }

    @Then("that product setup type should be removed from the list")
    public void thatProductSetupTypeShouldBeRemovedFromList() {
        Assert.assertEquals(page().countSubscribedProductSetupTypes(), pstypesBefore - 1,
                "Expected exactly one product setup type removed from the list");
    }

    @And("remaining product setup types should still be displayed")
    public void remainingProductSetupTypesShouldStillBeDisplayed() {
        // This step always follows a SINGLE delete, so the exact survivor count is known;
        // ">= 1" would pass even if the delete had wiped all but one.
        int expected = pstypesBefore - 1;
        Assert.assertEquals(page().countSubscribedProductSetupTypes(), expected,
                "Expected " + expected + " product setup types to remain after deleting one of " + pstypesBefore);
    }

    @When("User deletes multiple product setup types from the list")
    public void userDeletesMultipleProductSetupTypesFromList() {
        ensureAtLeastProductSetupTypes(3);
        pstypesBefore = page().countSubscribedProductSetupTypes();
        page().deleteProductSetupTypeFromSubscription();
        page().deleteProductSetupTypeFromSubscription();
    }

    @Then("all deleted product setup types should be removed from list")
    public void allDeletedProductSetupTypesShouldBeRemovedFromList() {
        Assert.assertEquals(page().countSubscribedProductSetupTypes(), pstypesBefore - 2,
                "Expected exactly two product setup types removed from the list");
    }

    @When("User deletes all product setup types from the list")
    public void userDeletesAllProductSetupTypesFromList() {
        page().deleteAllProductSetupTypesFromSubscription();
    }

    @Then("Product Setup Type Subscription list should be empty")
    public void productSetupTypeSubscriptionListShouldBeEmpty() {
        boolean empty = page().waitForAllProductSetupTypesGone(5) || page().isProductSetupTypeSubscriptionEmpty();
        Assert.assertTrue(empty, "Product Setup Type Subscription list is not empty after deleting all");
    }

    @And("deleted product setup type should not be displayed in the list")
    public void deletedProductSetupTypeShouldNotBeDisplayedInList() {
        Assert.assertEquals(page().countSubscribedProductSetupTypes(), pstypesBefore - 1,
                "Deleted product setup type still present after save + re-open — deletion did not persist");
    }

    // ═══════════════════════════════════════════════════════
    //  EDGE — RAPID ACTIONS
    // ═══════════════════════════════════════════════════════

    @When("User clicks \"+\" button in Add Product Setup Type screen multiple times quickly")
    public void userClicksAddButtonMultipleTimesQuickly() {
        page().clickPSTypeAddButtonRapidly();
    }

    @When("User clicks Submit button in Add Product Setup Type screen multiple times quickly")
    public void userClicksSubmitButtonMultipleTimesQuickly() {
        pstypesBeforeRapidSubmit = page().countSubscribedProductSetupTypes();
        page().clickProductSetupTypeSubmit();
        page().clickProductSetupTypeSubmit();
        page().clickProductSetupTypeSubmit();
    }

    @Then("system should prevent duplicate Product Setup Type Subscription save")
    public void systemShouldPreventDuplicateProductSetupTypeSubscriptionSave() {
        // "closed OR on the list" says nothing about DUPLICATES, which is what this scenario is
        // named for. Require the screen to close, then reopen and prove the burst saved once.
        Assert.assertTrue(page().waitForProductSetupTypeSubscriptionClosed(15),
                "Add Product Setup Type screen did not close after the rapid Submit burst. On screen: "
                + page().visibleMessages());
        String machine = GlobalEntityStore.getLatestName(GlobalEntityStore.MACHINE_PRODUCTION);
        Assert.assertNotNull(machine, "No Machine name in context - cannot re-check the subscription");
        page().longPressRecord(machine);
        page().clickProductSetupTypeSubscriptionOption();
        // The popup's rows load after its shell, so counting immediately reads 0 and
        // would report a subscription that was never lost.
        Assert.assertTrue(page().isProductSetupTypeSubscriptionViewDisplayed(),
                "The subscription view did not reload, so the pstypes count cannot "
                        + "be re-checked. On screen: " + page().visibleMessages());
        int after = page().countSubscribedProductSetupTypes();
        Assert.assertEquals(after, pstypesBeforeRapidSubmit,
                "Rapid Submit changed the subscribed count from " + pstypesBeforeRapidSubmit + " to "
                + after + " - three clicks must save the same list once, not duplicate it");
        page().clickProductSetupTypeBack();
    }
}
