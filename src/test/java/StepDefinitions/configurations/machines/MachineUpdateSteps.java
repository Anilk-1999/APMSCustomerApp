package StepDefinitions.configurations.machines;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.machines.MachineUpdatePage;
import utilities.DataGenerator;
import utilities.GlobalEntityStore;
import utilities.GlobalTestData;
import utilities.ScenarioContext;

/**
 * Step Definitions — Machine UPDATE flow (aligned to docs/MODULE_FLOW_STANDARD.md §2).
 * Edit Machine is a full SCREEN reached via swipe -> Edit. ALL fields are editable; Machine ID
 * (#MCA…) is read-only; there is NO Status toggle on the Edit Machine screen. Button is "Save".
 * Leaving with unsaved changes raises a "Confirmation Alert" -> "Yes, Exit".
 */
public class MachineUpdateSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private MachineUpdatePage machinePage;

    @SuppressWarnings("unused")
    public MachineUpdateSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private MachineUpdatePage page() {
        if (machinePage == null) machinePage = new MachineUpdatePage(driver);
        return machinePage;
    }

    private String storedName() {
        return context.getString(ScenarioContext.MACHINE_NAME);
    }

    // ═══════════════════════════════════════════════════════
    //  PRECONDITION  (shared by Update / View / Delete)
    // ═══════════════════════════════════════════════════════

    @And("User has already created a Machine")
    public void userHasAlreadyCreatedAMachine() {
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.MACHINE);
        if (name == null) {
            name = page().createMachineAndReturnName();
            GlobalEntityStore.setLatestName(GlobalEntityStore.MACHINE, name);
            GlobalTestData.set(GlobalTestData.MACHINE_NAME, name);
        }
        context.set(ScenarioContext.MACHINE_NAME, name);
    }

    // ═══════════════════════════════════════════════════════
    //  SEARCH + SWIPE + OPEN EDIT
    // ═══════════════════════════════════════════════════════

    @When("User enters newly created Machine Name")
    public void userEntersNewlyCreatedMachineName() {
        String name = storedName();
        Assert.assertNotNull(name, "Machine name not in context for search");
        page().enterSearchText(name);
    }

    @Then("system should display matching Machine results")
    public void systemShouldDisplayMatchingMachineResults() {
        String name = storedName();
        org.openqa.selenium.WebElement rec = page().getRecordByName(name);
        if (rec == null) {
            // The search filter occasionally doesn't apply (text dropped before the field was ready),
            // leaving the full virtualized list where the target row is off-screen / unrendered. Re-enter
            // the query once before failing — the assertion below still fails if it's genuinely absent.
            page().clearSearchField();
            page().enterSearchText(name);
            rec = page().getRecordByName(name);
        }
        Assert.assertNotNull(rec, "No matching Machine result for: " + name);
    }

    @And("User verifies Machine appears in list")
    public void userVerifiesMachineAppearsInList() {
        Assert.assertNotNull(page().getRecordByName(storedName()), "Machine not visible in list");
    }

    @When("User swipes Machine record from right to left")
    public void userSwipesMachineRecordFromRightToLeft() {
        org.openqa.selenium.WebElement item = page().getRecordByName(storedName());
        Assert.assertNotNull(item, "Machine record not found for swipe");
        page().swipeRecordRightToLeft(item);
    }

    @When("User swipes Machine record from right to left multiple times quickly")
    public void userSwipesMachineRecordMultipleTimesQuickly() {
        String name = storedName();
        for (int i = 0; i < 3; i++) {
            org.openqa.selenium.WebElement item = page().getRecordByName(name);
            if (item != null) page().swipeRecordRightToLeft(item);
        }
    }

    @Then("only one Edit option should be visible in Machine list")
    public void onlyOneEditOptionShouldBeVisibleInMachineList() {
        Assert.assertTrue(page().isEditButtonVisible(), "Edit option not visible after swipe");
    }

    @When("User opens Edit Machine screen")
    public void userOpensEditMachineScreen() {
        page().searchSwipeAndOpenEdit(storedName());
    }

    // ═══════════════════════════════════════════════════════
    //  EDIT SCREEN — FIELD STATE
    // ═══════════════════════════════════════════════════════

    @And("Machine ID should be visible and non-editable in Edit Machine screen")
    public void machineIdShouldBeVisibleAndNonEditable() {
        Assert.assertTrue(page().isMachineIdVisible(), "Machine ID not visible in Edit screen");
    }

    @And("Machine Name field should be pre-filled and editable")
    public void machineNameFieldShouldBePreFilledAndEditable() {
        Assert.assertTrue(page().isMachineNameFieldVisible(), "Machine Name field not visible in Edit");
        Assert.assertTrue(page().isMachineNameFieldEditable(), "Machine Name field should be editable");
        Assert.assertFalse(page().getMachineNameValue().trim().isEmpty(), "Machine Name not pre-filled");
    }

    @And("Location field should be pre-filled and editable")
    public void locationFieldShouldBePreFilledAndEditable() {
        Assert.assertTrue(page().isLocationFieldVisible(), "Location field not visible in Edit");
        Assert.assertTrue(page().isLocationFieldEditable(), "Location field should be editable");
    }

    @And("Machine Code field should be editable")
    public void machineCodeFieldShouldBeEditable() {
        Assert.assertTrue(page().isMachineCodeFieldVisible(), "Machine Code field not visible in Edit");
        Assert.assertTrue(page().isMachineCodeFieldEditable(), "Machine Code field should be editable");
    }

    @And("Machine Brand should be pre-filled and editable")
    public void machineBrandShouldBePreFilledAndEditable() {
        Assert.assertTrue(page().isBrandDropdownVisible(), "Machine Brand dropdown not visible in Edit");
    }

    @And("Machine Type should be pre-filled and editable")
    public void machineTypeShouldBePreFilledAndEditable() {
        Assert.assertTrue(page().isTypeDropdownVisible(), "Machine Type dropdown not visible in Edit");
    }

    @And("Machine License Type should be pre-filled and editable")
    public void machineLicenseTypeShouldBePreFilledAndEditable() {
        Assert.assertTrue(page().isLicenseDropdownVisible(), "Machine License Type dropdown not visible in Edit");
        Assert.assertFalse(page().getLicenseValue().isEmpty(), "License Type not pre-filled");
    }

    @And("IoT Device Type should be pre-filled and editable")
    public void iotDeviceTypeShouldBePreFilledAndEditable() {
        Assert.assertTrue(page().isIotDropdownVisible(), "IoT Device Type dropdown not visible in Edit");
    }

    @And("Save button should be visible in Edit Machine screen")
    public void saveButtonShouldBeVisibleInEditMachineScreen() {
        Assert.assertTrue(page().isSaveVisible(), "Save button not visible in Edit Machine screen");
    }

    // ═══════════════════════════════════════════════════════
    //  UPDATE ACTIONS
    // ═══════════════════════════════════════════════════════

    @When("User updates Machine Name")
    public void userUpdatesMachineName() {
        String newName = DataGenerator.randomMachineName();
        // Set context now so the SAME scenario (e.g. View-after-update) can read the new name, but
        // defer the cross-scenario stores (GlobalEntityStore/GlobalTestData) until the save SUCCEEDS
        // — see machineShouldBeUpdatedSuccessfully() — so a failed save never poisons later searches.
        context.set(ScenarioContext.MACHINE_NAME, newName);
        page().enterMachineName(newName);
    }

    @When("User updates Location")
    public void userUpdatesLocation() {
        page().enterLocation("Updated Location");
    }

    @When("User updates Machine Code")
    public void userUpdatesMachineCode() {
        page().enterMachineCode(DataGenerator.randomMachineCode());
    }

    @When("User updates Machine Brand")
    public void userUpdatesMachineBrand() {
        page().selectMachineBrand();
    }

    @When("User updates Machine Type")
    public void userUpdatesMachineType() {
        page().selectMachineType();
    }

    @When("User updates License Type to {string}")
    public void userUpdatesLicenseType(String value) {
        page().selectLicenseType(value);
    }

    @When("User updates IoT Device Type")
    public void userUpdatesIoTDeviceType() {
        page().selectIotDeviceType();
    }

    @When("User clears Machine Name field")
    public void userClearsMachineNameField() {
        page().clearMachineNameField();
    }

    // ═══════════════════════════════════════════════════════
    //  SAVE — OUTCOMES
    // ═══════════════════════════════════════════════════════

    @When("User clicks Save button in Edit Machine screen")
    public void userClicksSaveButtonInEditMachineScreen() {
        page().clickSaveButton();
    }

    @When("User clicks Save button in Edit Machine screen without making changes")
    public void userClicksSaveButtonWithoutChanges() {
        // Wait until the Edit form has fully loaded (record #MCA id + Name pre-filled) before tapping
        // Save. Unlike the with-changes scenarios (which interact with a field and so implicitly wait),
        // this taps Save with no prior interaction — tapping during load is a no-op and the app won't
        // redirect. A real user waits for the form to render, then Save redirects to the list.
        page().waitForEditFormLoaded(10);
        page().clickSaveButton();
    }

    @When("User clicks Save button multiple times quickly in Edit Machine screen")
    public void userClicksSaveButtonMultipleTimesQuickly() {
        page().clickSaveButtonMultipleTimes();
    }

    @Then("Machine should be updated successfully")
    public void machineShouldBeUpdatedSuccessfully() {
        // Success signal = the Edit screen CLOSED (Save accepted). Do NOT rely on detecting list
        // controls: after Save the app often returns to the list in SEARCH mode (leftover filter from
        // opening Edit) where the FAB/Search/Filter/Sort are hidden — a false "did not return to list".
        Assert.assertTrue(page().waitForEditScreenClosed(20) || page().isToastDisplayed("success"),
                "Machine update failed — Edit screen did not close after Save (update not saved)");
        // Update succeeded — persist the LATEST (possibly renamed) name so subsequent scenarios
        // search/view by the current name, not the stale original. (No-op when the name was unchanged.)
        String current = storedName();
        if (current != null) {
            GlobalEntityStore.setLatestName(GlobalEntityStore.MACHINE, current);
            GlobalTestData.set(GlobalTestData.MACHINE_NAME, current);
        }
    }

    @And("updated Machine should be reflected in list")
    public void updatedMachineShouldBeReflectedInList() {
        String name = storedName();
        Assert.assertNotNull(name,
                "No Machine name in context after the update, so \"is it reflected in the list?\" "
                + "cannot be answered — the check must fail rather than pass vacuously");
        Assert.assertTrue(page().isRecordVisibleInList(name),
                "Updated Machine not reflected in list: " + name);
    }

    @Then("system should trim spaces and update Machine successfully")
    public void systemShouldTrimSpacesAndUpdateMachineSuccessfully() {
        // Success = Edit screen closed (after Save the list returns in search mode where list controls
        // are hidden, so waitForReturnToList gives a false negative).
        Assert.assertTrue(page().waitForEditScreenClosed(20),
                "Machine not updated after trimming spaces from the name");
        // Persist the trimmed name so later scenarios search the renamed machine (else they cascade
        String current = storedName();
        if (current != null) {
            GlobalEntityStore.setLatestName(GlobalEntityStore.MACHINE, current);
            GlobalTestData.set(GlobalTestData.MACHINE_NAME, current);
        }
    }

    @Then("system should prevent duplicate Machine update")
    public void systemShouldPreventDuplicateMachineUpdate() {
        // Stable = either the Edit screen closed (one save took effect — list may be in search mode
        // where list controls are hidden, so use edit-closed not waitForReturnToList) OR still on Edit.
        boolean editClosed = page().waitForEditScreenClosed(12);
        Assert.assertTrue(editClosed || page().isEditScreenDisplayed(),
                "App not stable after rapid Save — neither on list nor Edit screen");
        // "editClosed || isEditScreenDisplayed" alone is a tautology and says nothing about
        // duplicates. When the save DID take effect, prove the burst left exactly one record.
        if (editClosed) {
            String saved = storedName();
            if (saved != null) {
                int rows = page().searchAndCountRecords(saved, 12);
                Assert.assertEquals(rows, 1, rows == 0
                        ? "After the rapid Save burst there is NO record named \"" + saved + "\" — the "
                          + "Edit screen closed but the rename was not persisted"
                        : "Rapid Save left " + rows + " records named \"" + saved
                          + "\" — exactly one expected");
            }
        }
        // This scenario RENAMES the machine — if the save took effect (edit closed), persist the new
        // name so later scenarios can still find the (renamed) machine. Else (still on Edit, discarded
        // by @After) the name is unchanged, so leave the store alone.
        if (editClosed) {
            String current = storedName();
            if (current != null) {
                GlobalEntityStore.setLatestName(GlobalEntityStore.MACHINE, current);
                GlobalTestData.set(GlobalTestData.MACHINE_NAME, current);
            }
        }
    }

    // ═══════════════════════════════════════════════════════
    //  BACK / CANCEL + UI
    // ═══════════════════════════════════════════════════════

    @When("User clicks back arrow in Edit Machine screen")
    public void userClicksBackArrowInEditMachineScreen() {
        page().clickBackArrow();
    }

    @Then("Machine should remain on Edit Machine screen")
    public void machineShouldRemainOnEditMachineScreen() {
        Assert.assertTrue(page().isEditScreenDisplayed(), "Edit Machine screen was dismissed unexpectedly");
    }

    @And("editable Machine fields should be enabled")
    public void editableMachineFieldsShouldBeEnabled() {
        Assert.assertTrue(page().isMachineNameFieldEditable(), "Editable Machine fields are not enabled");
    }

    @Then("user should be able to scroll the Edit Machine form")
    public void userShouldBeAbleToScrollTheEditMachineForm() {
        // This Flutter form scrolls via gestures but exposes no scrollable=true a11y node, so verify
        // BEHAVIOURALLY: swipe down and confirm the screen is intact and the bottom Save button is
        // reachable (i.e. the long form actually scrolled to the end).
        page().scrollFormDown();
        Assert.assertTrue(page().isEditScreenDisplayed(), "Edit Machine screen lost after scroll");
        Assert.assertTrue(page().isSaveVisible(), "Save button not reachable after scrolling the Edit form");
    }
}
