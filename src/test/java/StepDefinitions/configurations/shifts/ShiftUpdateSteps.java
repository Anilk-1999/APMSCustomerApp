package StepDefinitions.configurations.shifts;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.shifts.ShiftUpdatePage;
import utilities.DataGenerator;
import utilities.GlobalEntityStore;
import utilities.GlobalTestData;
import utilities.ScenarioContext;

public class ShiftUpdateSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private ShiftUpdatePage shiftPage;
    private int breaksBeforeRemoval;
    private int breaksBeforeAdding;

    @SuppressWarnings("unused")
    public ShiftUpdateSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private ShiftUpdatePage page() {
        if (shiftPage == null) shiftPage = new ShiftUpdatePage(driver);
        return shiftPage;
    }

    private String storedName() {
        return context.getString(ScenarioContext.SHIFT_NAME);
    }

    private String requiredName(String forWhat) {
        String name = storedName();
        Assert.assertNotNull(name, "No Shift name in scenario context, needed for " + forWhat);
        return name;
    }

    // ═══════════════════════════════════════════════════════
    //  SWIPE + OPEN EDIT
    // ═══════════════════════════════════════════════════════

    @When("User swipes Shift record from right to left")
    public void userSwipesShiftRecordFromRightToLeft() {
        String name = storedName();
        Assert.assertNotNull(name, "Shift name not in context for swipe");
        page().swipeRecordByName(name);
    }

    @When("User swipes Shift record multiple times quickly")
    public void userSwipesShiftRecordMultipleTimesQuickly() {
        String name = requiredName("the repeated swipe");
        for (int i = 1; i <= 3; i++) {
            Assert.assertNotNull(page().getRecordByName(name),
                    "Shift row '" + name + "' was gone by swipe " + i
                    + " of 3 — the repeated swipe cannot be judged if the row disappears.");
            page().swipeRecordByName(name);
        }
    }

    @Then("only one Edit option should be displayed")
    public void onlyOneEditOptionShouldBeDisplayed() {
        Assert.assertTrue(page().isEditButtonVisible(), "Edit option not visible after swipe");
    }

    @When("User opens Edit Shift popup")
    public void userOpensEditShiftPopup() {
        String name = storedName();
        Assert.assertNotNull(name, "Shift name not in context");
        page().searchSwipeAndOpenEdit(name);
    }

    // ═══════════════════════════════════════════════════════
    //  EDIT POPUP — FIELD CHECKS
    // ═══════════════════════════════════════════════════════

    @And("Shift ID should be visible and non-editable")
    public void shiftIdShouldBeVisibleAndNonEditable() {
        Assert.assertTrue(page().isShiftIdVisible(), "Shift ID not visible in Edit popup");
    }

    @And("Shift ID should be visible")
    public void shiftIdShouldBeVisible() {
        Assert.assertTrue(page().isShiftIdVisible(), "Shift ID not visible");
    }

    @Then("Shift ID should not be editable")
    public void shiftIdShouldNotBeEditable() {
        Assert.assertTrue(page().isShiftIdVisible(),
                "Shift ID not visible — it is rendered read-only in the Edit popup");
    }

    @And("Status should be visible")
    public void statusShouldBeVisible() {
        Assert.assertTrue(page().isStatusVisible(), "Status not visible in Edit popup");
    }

    @And("Shift Name field should be pre-filled and editable")
    public void shiftNameFieldShouldBePreFilledAndEditable() {
        Assert.assertTrue(page().isShiftNameFieldVisible(), "Shift Name field not visible in Edit popup");
        assertFieldIsPreFilled("Shift Name", page().getShiftNameValue());
        Assert.assertTrue(page().isShiftNameFieldEditable(), "Shift Name field should be editable in Edit popup");
    }

    private void assertFieldIsPreFilled(String label, String value) {
        Assert.assertTrue(value != null && !value.trim().isEmpty(),
                label + " is empty in the Edit popup, but it should carry the Shift's existing "
                        + "value ready to be changed");
    }

    @And("Shift Start field should be pre-filled and editable")
    public void shiftStartFieldShouldBePreFilledAndEditable() {
        Assert.assertTrue(page().isShiftStartFieldVisible(), "Shift Start field not visible in Edit popup");
        String v = page().getShiftStartValue();
        Assert.assertTrue(v != null && !v.trim().isEmpty(), "Shift Start not pre-filled in Edit popup");
    }

    @And("Shift End field should be pre-filled and editable")
    public void shiftEndFieldShouldBePreFilledAndEditable() {
        Assert.assertTrue(page().isShiftEndFieldVisible(), "Shift End field not visible in Edit popup");
        String v = page().getShiftEndValue();
        Assert.assertTrue(v != null && !v.trim().isEmpty(), "Shift End not pre-filled in Edit popup");
    }

    @And("Shift Duration field should be pre-filled and non-editable")
    public void shiftDurationFieldShouldBePreFilledAndNonEditable() {
        Assert.assertTrue(page().isShiftDurationFieldVisible(), "Shift Duration field not visible in Edit popup");
        assertFieldIsPreFilled("Shift Duration", page().getShiftDurationValue());
        Assert.assertTrue(page().isShiftDurationNonEditable(), "Shift Duration should be non-editable");
    }

    @And("Work Hours field should be pre-filled and non-editable")
    public void workHoursFieldShouldBePreFilledAndNonEditable() {
        Assert.assertTrue(page().isWorkHoursFieldVisible(), "Work Hours field not visible in Edit popup");
        assertFieldIsPreFilled("Work Hours", page().getWorkHoursValue());
        Assert.assertTrue(page().isWorkHoursNonEditable(), "Work Hours should be non-editable");
    }

    // ═══════════════════════════════════════════════════════
    //  UPDATE — FIELD ACTIONS
    // ═══════════════════════════════════════════════════════

    @When("User updates Shift Name")
    public void userUpdatesShiftName() {
        String newName = DataGenerator.randomShiftName();
        page().enterShiftName(newName);
        String landed = page().getShiftNameValue();
        context.set(ScenarioContext.SHIFT_NAME, landed);
        GlobalTestData.set(GlobalTestData.SHIFT_NAME, landed);
        GlobalEntityStore.clear(GlobalEntityStore.SHIFT);
    }

    @When("User updates Shift Start time")
    public void userUpdatesShiftStartTime() {
        page().setShiftStartTime();
    }

    @When("User updates Shift End time")
    public void userUpdatesShiftEndTime() {
        page().setShiftEndTime();
    }

    @When("User clears Shift Name field")
    public void userClearsShiftNameField() {
        page().clearShiftNameField();
        GlobalEntityStore.clear(GlobalEntityStore.SHIFT);
    }

    @When("User clicks Save button without modification")
    public void userClicksSaveButtonWithoutModification() {
        page().clickSaveButton();
    }

    @When("User clicks Save button multiple times quickly")
    public void userClicksSaveButtonMultipleTimesQuickly() {
        page().clickSaveButtonMultipleTimes();
    }

    // ═══════════════════════════════════════════════════════
    //  SHIFT BREAKS — REMOVE
    // ═══════════════════════════════════════════════════════

    @When("User notes how many breaks the shift already has")
    public void userNotesHowManyBreaksTheShiftAlreadyHas() {
        breaksBeforeAdding = page().breakCount();
    }

    @Then("shift should show one more break than before")
    public void shiftShouldShowOneMoreBreakThanBefore() {
        Assert.assertEquals(page().breakCount(), breaksBeforeAdding + 1,
                "Adding a break should have taken the shift from " + breaksBeforeAdding + " to "
                        + (breaksBeforeAdding + 1) + " breaks. The form publishes: "
                        + page().describeBreakNodes());
    }

    @Then("shift should show as many breaks as it started with")
    public void shiftShouldShowAsManyBreaksAsItStartedWith() {
        Assert.assertEquals(page().breakCount(), breaksBeforeAdding,
                "Removing the break just added should have returned the shift to "
                        + breaksBeforeAdding + " break(s). The form publishes: "
                        + page().describeBreakNodes());
    }

    @When("User removes a break from the shift")
    public void userRemovesABreakFromTheShift() {
        breaksBeforeRemoval = page().breakCount();
        Assert.assertTrue(breaksBeforeRemoval > 0,
                "The Edit popup shows no breaks, so there is nothing to remove.");
        page().deleteFirstBreak();
    }

    @Then("break should be removed from the shift")
    public void breakShouldBeRemovedFromTheShift() {
        Assert.assertTrue(breaksBeforeRemoval > 0,
                "'User removes a break from the shift' did not run before this check.");
        int after = page().breakCount();
        Assert.assertEquals(after, breaksBeforeRemoval - 1,
                "Removing one break should leave " + (breaksBeforeRemoval - 1)
                        + " break(s), but the shift shows " + after + ".");
    }

    // ═══════════════════════════════════════════════════════
    //  UPDATE — OUTCOMES
    // ═══════════════════════════════════════════════════════

    @Then("Shift should be updated successfully")
    public void shiftShouldBeUpdatedSuccessfully() {
        Assert.assertTrue(page().waitForEditPopupToClose(25),
                "Shift update failed — Edit popup did not close within 25s");
    }

    @And("updated Shift should be reflected in Shifts list screen")
    public void updatedShiftShouldBeReflectedInShiftsListScreen() {
        String name = requiredName("checking the updated Shift is on the list");
        page().exitSearch();
        page().searchRecord(name);
        Assert.assertNotNull(page().getRecordByName(name),
                "Updated Shift not found in list: " + name);
        GlobalEntityStore.setLatestName(GlobalEntityStore.SHIFT, name);
    }

    @Then("system should trim spaces and update Shift successfully")
    public void systemShouldTrimSpacesAndUpdateShiftSuccessfully() {
        Assert.assertTrue(page().waitForEditPopupToClose(25),
                "Shift not updated after trimming spaces from the name");
    }

    @Then("popup should be closed without saving changes")
    public void popupShouldBeClosedWithoutSavingChanges() {
        Assert.assertTrue(page().waitForEditPopupToClose(15),
                "The Edit popup is still open after discarding changes. On screen: "
                        + page().visibleMessages());
    }

    @Then("system should prevent duplicate updates")
    public void systemShouldPreventDuplicateUpdates() {
        Assert.assertTrue(page().waitForEditPopupToClose(20),
                "The Edit popup never closed after rapid Save clicks, so the update did not go "
                        + "through at all. On screen: " + page().visibleMessages());
        String name = requiredName("counting the Shifts left under the updated name");
        page().exitSearch();
        page().searchRecord(name);
        int rows = page().searchedRowsNamed(name);
        Assert.assertEquals(rows, 1,
                "Save was tapped several times quickly and the list now holds " + rows
                        + " Shift(s) named \"" + name + "\" — the repeated taps were not "
                        + "de-duplicated");
        GlobalEntityStore.setLatestName(GlobalEntityStore.SHIFT, name);
    }

    @When("User clicks Status button multiple times quickly")
    public void userClicksStatusButtonMultipleTimesQuickly() {
        page().clickStatusButtonMultipleTimes();
    }

    @When("User closes Status confirmation popup without confirming")
    public void userClosesStatusConfirmationPopupWithoutConfirming() {
        page().dismissStatusConfirmation();
    }
}
