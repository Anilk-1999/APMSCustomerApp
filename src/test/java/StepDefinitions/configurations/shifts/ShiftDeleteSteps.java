package StepDefinitions.configurations.shifts;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.shifts.ShiftViewPage;
import utilities.GlobalEntityStore;
import utilities.GlobalTestData;
import utilities.ScenarioContext;

public class ShiftDeleteSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private ShiftViewPage shiftPage;

    @SuppressWarnings("unused")
    public ShiftDeleteSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private ShiftViewPage page() {
        if (shiftPage == null) shiftPage = new ShiftViewPage(driver);
        return shiftPage;
    }

    private String storedName() {
        return context.getString(ScenarioContext.SHIFT_NAME);
    }

    // ═══════════════════════════════════════════════════════
    //  BACKGROUND SETUP — DELETE FLOW
    // ═══════════════════════════════════════════════════════

    @And("User has already created a Shift for delete")
    public void userHasAlreadyCreatedAShiftForDelete() {
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.SHIFT);
        if (name == null) {
            name = page().createShiftAndReturnName();
            GlobalEntityStore.setLatestName(GlobalEntityStore.SHIFT, name);
            GlobalTestData.set(GlobalTestData.SHIFT_NAME, name);
        }
        context.set(ScenarioContext.SHIFT_NAME, name);
    }

    // ═══════════════════════════════════════════════════════
    //  SWIPE — DELETE VISIBILITY
    // ═══════════════════════════════════════════════════════

    @Then("delete icon should be clearly visible after swipe")
    public void deleteIconShouldBeClearlyVisibleAfterSwipe() {
        Assert.assertTrue(page().isDeleteButtonVisible(), "Delete icon not visible after swipe");
    }

    // ═══════════════════════════════════════════════════════
    //  DELETE CONFIRMATION POPUP — STATE CHECKS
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

    @When("User confirms Shift deletion")
    public void userConfirmsShiftDeletion() {
        page().confirmDeleteInPopup();
    }

    @When("User closes Delete Confirmation popup without deleting")
    public void userClosesDeleteConfirmationPopupWithoutDeleting() {
        page().closeDeleteConfirmationPopup();
    }

    // ═══════════════════════════════════════════════════════
    //  POST-DELETE ASSERTIONS
    // ═══════════════════════════════════════════════════════

    @Then("Shift should be deleted successfully")
    public void shiftShouldBeDeletedSuccessfully() {
        String deleted = context.getString(ScenarioContext.SHIFT_NAME);
        Assert.assertNotNull(deleted, "No Shift name in context, so the delete cannot be proved");
        Assert.assertTrue(page().isDeleteSuccessMessageDisplayed(deleted),
                "Shift \"" + deleted + "\" was not deleted: no success message, and the record is "
                        + "still in the list");
        GlobalEntityStore.clear(GlobalEntityStore.SHIFT);
    }

    @Then("no results should be displayed")
    public void noResultsShouldBeDisplayed() {
        String name = deletedName();
        Assert.assertNull(page().getRecordByName(name),
                "The deleted Shift '" + name + "' still appears in the search results");
    }

    @Then("deleted Shift should not be present")
    public void deletedShiftShouldNotBePresent() {
        String name = deletedName();
        page().exitSearch();
        page().searchRecord(name);
        Assert.assertNull(page().getRecordByName(name),
                "The deleted Shift '" + name + "' came back on a fresh search");
    }

    @Then("Shift should not be deleted")
    public void shiftShouldNotBeDeleted() {
        String name = deletedName();
        Assert.assertNotNull(page().getRecordByName(name),
                "Shift '" + name + "' was deleted when cancelling should have kept it");
    }

    @And("Shift record should be displayed in list")
    public void shiftRecordShouldBeDisplayedInList() {
        String name = deletedName();
        Assert.assertNotNull(page().getRecordByName(name),
                "Shift record not displayed in list after cancelling deletion: " + name);
    }

    @Then("list UI should update immediately")
    public void listUiShouldUpdateImmediately() {
        String name = deletedName();
        Assert.assertNull(page().getRecordByName(name),
                "The list still shows '" + name + "' straight after the delete — "
                        + "it should drop the row without a manual refresh");
    }

    private String deletedName() {
        String name = storedName();
        Assert.assertNotNull(name, "No Shift name in scenario context to check the delete against");
        return name;
    }

    // ═══════════════════════════════════════════════════════
    //  EDGE CASES
    // ═══════════════════════════════════════════════════════

    @When("user performs partial swipe")
    public void userPerformsPartialSwipe() {
        page().partialSwipeOnRecord(deletedName());
    }

    @Then("delete option should not trigger incorrectly")
    public void deleteOptionShouldNotTriggerIncorrectly() {
        Assert.assertFalse(page().isDeleteActionRevealed(),
                "A partial swipe revealed the Delete action — it should need a full swipe");
        Assert.assertNotNull(page().getRecordByName(deletedName()),
                "The Shift row disappeared after a partial swipe");
    }

    @And("delete success message should be displayed")
    public void deleteSuccessMessageShouldBeDisplayed() {
        String deleted = context.getString(ScenarioContext.SHIFT_NAME);
        Assert.assertNotNull(deleted, "No Shift name in context, so the delete cannot be proved");
        Assert.assertTrue(page().isDeleteSuccessMessageDisplayed(deleted),
                "No delete success message, and \"" + deleted + "\" is still in the list");
    }
}
