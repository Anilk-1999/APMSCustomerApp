package StepDefinitions.configurations.machines;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import pageObject.configurations.machines.MachineViewPage;
import utilities.GlobalEntityStore;
import utilities.GlobalTestData;
import utilities.ScenarioContext;

/**
 * Step Definitions — Machine DELETE flow (aligned to docs/MODULE_FLOW_STANDARD.md §4).
 * Flow: search -> swipe right-to-left -> "Delete" -> Delete Confirmation popup -> confirm -> success.
 * Delete locators/handling are identical to the Scrap/Shift modules.
 * Reused from CommonFormSteps: search shorthand, "Edit option should be visible",
 */
public class MachineDeleteSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private MachineViewPage machinePage;

    @SuppressWarnings("unused")
    public MachineDeleteSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private MachineViewPage page() {
        if (machinePage == null) machinePage = new MachineViewPage(driver);
        return machinePage;
    }

    private String storedName() {
        return context.getString(ScenarioContext.MACHINE_NAME);
    }

    // ═══════════════════════════════════════════════════════
    //  BACKGROUND SETUP — DELETE FLOW
    // ═══════════════════════════════════════════════════════

    @And("User has already created a Machine for delete")
    public void userHasAlreadyCreatedAMachineForDelete() {
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.MACHINE);
        if (name == null) {
            name = page().createMachineAndReturnName();
            GlobalEntityStore.setLatestName(GlobalEntityStore.MACHINE, name);
            GlobalTestData.set(GlobalTestData.MACHINE_NAME, name);
        }
        context.set(ScenarioContext.MACHINE_NAME, name);
    }

    // ═══════════════════════════════════════════════════════
    //  SWIPE — DELETE VISIBILITY
    // ═══════════════════════════════════════════════════════

    @Then("delete icon should be clearly visible after swipe")
    public void deleteIconShouldBeClearlyVisibleAfterSwipe() {
        Assert.assertTrue(page().isDeleteButtonVisible(),
                "Delete icon not visible after swipe. On screen: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  DELETE CONFIRMATION POPUP
    // ═══════════════════════════════════════════════════════

    @Then("Delete Confirmation popup should be displayed")
    public void deleteConfirmationPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isDeleteConfirmationPopupDisplayed(),
                "Delete Confirmation popup not displayed after clicking Delete");
    }

    @And("delete confirmation message should be displayed")
    public void deleteConfirmationMessageShouldBeDisplayed() {
        Assert.assertTrue(page().isDeleteConfirmationMessageDisplayed(),
                "Delete confirmation message not displayed");
    }

    @And("{string} button should be visible in Delete Confirmation popup")
    public void buttonShouldBeVisibleInDeleteConfirmationPopup(String label) {
        Assert.assertTrue(page().isDeleteButtonVisible(),
                "\"" + label + "\" button not visible in Delete Confirmation popup");
    }

    @And("X close button should be visible in Delete Confirmation popup")
    public void xCloseButtonShouldBeVisibleInDeleteConfirmationPopup() {
        Assert.assertTrue(page().isDeleteConfirmationCloseButtonVisible(),
                "X close button not visible in Delete Confirmation popup");
    }

    // ═══════════════════════════════════════════════════════
    //  DELETE ACTIONS
    // ═══════════════════════════════════════════════════════

    @When("User confirms Machine deletion")
    public void userConfirmsMachineDeletion() {
        page().confirmDeleteInPopup();
    }

    @When("User closes Delete Confirmation popup without deleting")
    public void userClosesDeleteConfirmationPopupWithoutDeleting() {
        page().closeDeleteConfirmationPopup();
    }

    // ═══════════════════════════════════════════════════════
    //  POST-DELETE ASSERTIONS
    // ═══════════════════════════════════════════════════════

    @Then("Machine should be deleted successfully")
    public void machineShouldBeDeletedSuccessfully() {
        Assert.assertTrue(page().isDeleteSuccessMessageDisplayed(),
                "Machine delete failed — no success message and did not return to Machines list");
        GlobalEntityStore.clear(GlobalEntityStore.MACHINE);
    }

    @And("delete success message should be displayed")
    public void deleteSuccessMessageShouldBeDisplayed() {
        Assert.assertTrue(page().isDeleteSuccessMessageDisplayed(),
                "Delete success message not displayed and did not return to the Machines list");
    }

    @Then("Machine should not be deleted")
    public void machineShouldNotBeDeleted() {
        String name = storedName();
        if (name != null) {
            Assert.assertNotNull(page().getRecordByName(name),
                    "Machine was deleted when it should have been retained after cancel");
        }
    }

    @And("Machine record should be displayed in list")
    public void machineRecordShouldBeDisplayedInList() {
        String name = storedName();
        if (name != null) {
            Assert.assertNotNull(page().getRecordByName(name),
                    "Machine record not displayed in list after cancelling deletion: " + name);
        }
    }

    @Then("no results should be displayed")
    public void noResultsShouldBeDisplayed() {
        String name = storedName();
        Assert.assertNotNull(name, "No Machine name in scenario context to search for");
        Assert.assertTrue(page().isRecordGoneFromList(name),
                "The deleted Machine is still listed in the search results: " + name);
    }

    @Then("deleted Machine should not be present")
    public void deletedMachineShouldNotBePresent() {
        String name = storedName();
        Assert.assertNotNull(name, "No Machine name in scenario context to search for");
        page().searchRecord(name);
        Assert.assertTrue(page().isRecordGoneFromList(name),
                "The Machine came back after re-searching, so the delete did not persist: " + name);
    }

    @Then("list UI should update immediately")
    public void listUiShouldUpdateImmediately() {
        String name = storedName();
        Assert.assertNotNull(name, "No Machine name in scenario context to check the list against");
        // No re-search and no refresh: the row must already be gone from the list on screen.
        Assert.assertTrue(page().isRecordGoneFromList(name),
                "The deleted Machine is still on the list — it did not disappear without a refresh: "
                        + name);
    }

    // ═══════════════════════════════════════════════════════
    //  EDGE CASES
    // ═══════════════════════════════════════════════════════

    @When("user performs partial swipe")
    public void userPerformsPartialSwipe() {
        String name = storedName();
        WebElement row = page().getRecordByName(name);
        Assert.assertNotNull(row, "Machine record not found to swipe: " + name);
        page().partiallySwipeRecord(row);
    }

    @Then("delete option should not trigger incorrectly")
    public void deleteOptionShouldNotTriggerIncorrectly() {
        Assert.assertFalse(page().isDeleteActionRevealed(),
                "A partial swipe revealed the Delete action — it should need a full swipe");
        Assert.assertFalse(page().isDeleteConfirmationPopupDisplayed(),
                "A partial swipe opened the Delete Confirmation popup");
    }
}
