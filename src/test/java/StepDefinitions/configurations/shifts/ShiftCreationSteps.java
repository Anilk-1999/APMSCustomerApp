package StepDefinitions.configurations.shifts;

import utilities.Locators;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.shifts.ShiftCreatePage;
import utilities.DataGenerator;
import utilities.ElementUtils;
import utilities.GlobalEntityStore;
import utilities.GlobalTestData;
import utilities.ScenarioContext;

public class ShiftCreationSteps {

    protected final AndroidDriver   driver;
    protected final ScenarioContext context;
    protected final ElementUtils    elementUtils;
    protected ShiftCreatePage shiftPage;

    @SuppressWarnings("unused")
    public ShiftCreationSteps(AppHooks hooks, ScenarioContext context) {
        this.driver       = AppHooks.getDriver();
        this.context      = context;
        this.elementUtils = new ElementUtils(driver);
    }

    protected ShiftCreatePage page() {
        if (shiftPage == null) shiftPage = new ShiftCreatePage(driver);
        return shiftPage;
    }

    protected String storedName() {
        return context.getString(ScenarioContext.SHIFT_NAME);
    }

    // ═══════════════════════════════════════════════════════
    //  BACKGROUND — shared by all Shift feature files
    // ═══════════════════════════════════════════════════════

    @And("User has already created a Shift")
    public void userHasAlreadyCreatedAShift() {
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.SHIFT);
        if (name == null) {
            name = page().createShiftAndReturnName();
            elementUtils.waitForPresence(Locators.BOTTOM_BAR_SEARCH, 15);
            GlobalEntityStore.setLatestName(GlobalEntityStore.SHIFT, name);
            GlobalTestData.set(GlobalTestData.SHIFT_NAME, name);
        }
        context.set(ScenarioContext.SHIFT_NAME, name);
    }

    // ═══════════════════════════════════════════════════════
    //  LIST SCREEN + NAVIGATION
    // ═══════════════════════════════════════════════════════

    @Then("Shifts list should be displayed")
    public void shiftsListShouldBeDisplayed() {
        Assert.assertTrue(page().waitForReturnToList(15), "Shifts list not displayed");
    }

    @Then("Add {string} button should be visible in Shifts list")
    public void addButtonShouldBeVisibleInShiftsList(String label) {
        Assert.assertTrue(page().isAddButtonVisible(),
                "Add \"" + label + "\" button not visible in Shifts list");
    }

    @When("User clicks on {string} button in Shifts list screen")
    public void userClicksButtonInShiftsListScreen(String label) {
        page().clickAddButton();
    }

    @Then("Shift should be navigate into {string} list")
    public void shiftShouldBeNavigateIntoList(String listName) {
        Assert.assertTrue(page().waitForReturnToList(15),
                "Not navigated back to " + listName + " list");
    }

    @And("Sort control should be available")
    public void sortControlShouldBeAvailable() {
        Assert.assertTrue(page().isSortControlVisible(), "Sort control not available on Shifts list");
    }

    @And("Filter control should be available")
    public void filterControlShouldBeAvailable() {
        Assert.assertTrue(page().isFilterControlVisible(), "Filter control not available on Shifts list");
    }

    // ═══════════════════════════════════════════════════════
    //  SEARCH SHORTHAND
    // ═══════════════════════════════════════════════════════

    @When("User enters newly created Shift Name")
    public void userEntersNewlyCreatedShiftName() {
        String name = storedName();
        Assert.assertNotNull(name, "Shift name not in ScenarioContext");
        page().enterSearchText(name);
    }

    @Then("system should display matching Shift results")
    public void systemShouldDisplayMatchingShiftResults() {
        String name = storedName();
        Assert.assertNotNull(name, "No Shift name in scenario context to match search results against");
        Assert.assertNotNull(page().getRecordByName(name),
                "No matching Shift result for: " + name);
    }

    @And("User verifies Shift appears in list")
    public void userVerifiesShiftAppearsInList() {
        systemShouldDisplayMatchingShiftResults();
    }

    // ═══════════════════════════════════════════════════════
    //  POPUP FIELD VISIBILITY
    // ═══════════════════════════════════════════════════════

    @And("Shift Name field should be visible")
    public void shiftNameFieldShouldBeVisible() {
        Assert.assertTrue(page().isShiftNameFieldVisible(), "Shift Name field not visible in popup");
    }

    @And("Shift Start field should be visible")
    public void shiftStartFieldShouldBeVisible() {
        Assert.assertTrue(page().isShiftStartFieldVisible(), "Shift Start field not visible in popup");
    }

    @And("Shift End field should be visible")
    public void shiftEndFieldShouldBeVisible() {
        Assert.assertTrue(page().isShiftEndFieldVisible(), "Shift End field not visible in popup");
    }

    @And("Shift Duration field should be visible")
    public void shiftDurationFieldShouldBeVisible() {
        Assert.assertTrue(page().isShiftDurationFieldVisible(), "Shift Duration field not visible in popup");
    }

    @And("Work Hours field should be visible")
    public void workHoursFieldShouldBeVisible() {
        Assert.assertTrue(page().isWorkHoursFieldVisible(), "Work Hours field not visible in popup");
    }

    @And("Shift Breaks section should be visible")
    public void shiftBreaksSectionShouldBeVisible() {
        Assert.assertTrue(page().isShiftBreaksSectionVisible(), "Shift Breaks section not visible in popup");
    }

    @And("Shift Duration field should be non-editable")
    public void shiftDurationFieldShouldBeNonEditable() {
        Assert.assertTrue(page().isShiftDurationNonEditable(),
                "Shift Duration should be non-editable (auto-computed)");
    }

    @And("Work Hours field should be non-editable")
    public void workHoursFieldShouldBeNonEditable() {
        Assert.assertTrue(page().isWorkHoursNonEditable(),
                "Work Hours should be non-editable (auto-computed)");
    }

    // ═══════════════════════════════════════════════════════
    //  FIELD INPUT — CREATE
    // ═══════════════════════════════════════════════════════

    @When("User enters valid Shift Name")
    public void userEntersValidShiftName() {
        enterNameAndRecordWhatLanded(DataGenerator.randomShiftName());
    }

    @When("User sets Shift Start time")
    public void userSetsShiftStartTime() {
        page().setShiftStartTime();
    }

    @When("User sets Shift End time")
    public void userSetsShiftEndTime() {
        page().setShiftEndTime();
    }

    @When("User leaves Shift Name empty")
    public void userLeavesShiftNameEmpty() {
        page().clearShiftNameField();
    }

    @When("User does not set Shift Start time")
    public void userDoesNotSetShiftStartTime() {
        String value = page().getShiftStartValue();
        Assert.assertTrue(value == null || value.trim().isEmpty(),
                "Shift Start was meant to be left unset but already reads '" + value + "'");
    }

    @When("User does not set Shift End time")
    public void userDoesNotSetShiftEndTime() {
        String value = page().getShiftEndValue();
        Assert.assertTrue(value == null || value.trim().isEmpty(),
                "Shift End was meant to be left unset but already reads '" + value + "'");
    }

    @When("User enters Shift Name with leading and trailing spaces")
    public void userEntersShiftNameWithLeadingAndTrailingSpaces() {
        enterNameAndRecordWhatLanded("  " + DataGenerator.randomShiftName() + "  ");
    }

    @When("User enters only spaces in Shift Name field")
    public void userEntersOnlySpacesInShiftNameField() {
        enterNameExpectingItToBeDropped("   ");
    }

    private int breakStartMinute = -1;
    private int lowestBreakEndMinuteOffered = -1;

    private void enterNameAndRecordWhatLanded(String typed) {
        page().enterShiftName(typed);
        String landed = page().getShiftNameValue();
        Assert.assertNotNull(landed, "The Shift Name field reads nothing after typing into it");
        Assert.assertFalse(landed.trim().isEmpty(),
                "The Shift Name field is empty after typing \"" + typed + "\" into it");
        context.set(ScenarioContext.SHIFT_NAME, landed);
        GlobalEntityStore.clear(GlobalEntityStore.SHIFT);
    }

    private void enterNameExpectingItToBeDropped(String typed) {
        context.set(ScenarioContext.SHIFT_NAME, typed);
        page().enterShiftName(typed);
        GlobalEntityStore.clear(GlobalEntityStore.SHIFT);
    }

    @When("User enters special characters in Shift Name field")
    public void userEntersSpecialCharactersInShiftNameField() {
        enterNameAndRecordWhatLanded("@#$%&*" + DataGenerator.randomShiftName());
    }

    // ═══════════════════════════════════════════════════════
    //  TIME PICKER INTERACTION
    // ═══════════════════════════════════════════════════════

    @When("User clicks on Shift Start field")
    public void userClicksOnShiftStartField() {
        page().openShiftStartPicker();
    }

    @Then("Start Time picker should be displayed")
    public void startTimePickerShouldBeDisplayed() {
        Assert.assertTrue(page().isStartTimePickerDisplayed(), "Start Time picker not displayed");
    }

    @When("User clicks on Shift End field")
    public void userClicksOnShiftEndField() {
        page().openShiftEndPicker();
    }

    @Then("End Time picker should be displayed")
    public void endTimePickerShouldBeDisplayed() {
        Assert.assertTrue(page().isEndTimePickerDisplayed(), "End Time picker not displayed");
    }

    @When("User saves the time picker")
    public void userSavesTheTimePicker() {
        page().clickTimePickerSave();
    }

    // ═══════════════════════════════════════════════════════
    //  SHIFT BREAKS
    // ═══════════════════════════════════════════════════════

    @When("User clicks Shift Breaks {string} button")
    public void userClicksShiftBreaksButton(String label) {
        page().clickAddBreak();
    }

    @Then("Add Break bottom sheet should be displayed")
    public void addBreakBottomSheetShouldBeDisplayed() {
        Assert.assertTrue(page().isAddBreakSheetDisplayed(),
                "Add Break bottom sheet not displayed. On screen: " + page().visibleMessages());
    }

    @When("User enters valid Break Name")
    public void userEntersValidBreakName() {
        page().enterBreakName("Break_" + DataGenerator.randomShiftName());
    }

    @When("User sets Break Start time")
    public void userSetsBreakStartTime() {
        assertTimeValue(page().setBreakStartTime(), "Break Start");
    }

    @When("User sets Break End time")
    public void userSetsBreakEndTime() {
        String end   = page().setBreakEndTime();
        String start = page().getBreakStartValue();
        assertTimeValue(end, "Break End");
        Assert.assertTrue(page().secondsBetween(start, end) >= 60,
                "A break has to run for at least a minute, but Break Start (" + start + ") to "
                        + "Break End (" + end + ") is only " + page().secondsBetween(start, end)
                        + "s — the app refuses this and clears the field");
    }

    // ═════════════════════════════════════════════════════
    //  BREAKS — THE RULES THE APP ENFORCES
    // ═════════════════════════════════════════════════════

    @Then("Break Start should show the selected time")
    public void breakStartShouldShowTheSelectedTime() {
        assertTimeValue(page().getSettledBreakStartValue(), "Break Start");
    }

    @When("User sets Break End earlier than Break Start")
    public void userSetsBreakEndEarlierThanBreakStart() {
        page().setBreakEndBeforeStart();
    }

    @When("User tries to set Break End inside the same minute as Break Start")
    public void userTriesToSetBreakEndInsideTheSameMinuteAsBreakStart() {
        lowestBreakEndMinuteOffered = page().lowestBreakEndMinuteOffered();
        breakStartMinute = page().breakStartMinuteAtEndPicker();
    }

    @Then("Break End picker should offer no minute earlier than one minute after Break Start")
    public void breakEndPickerShouldOfferNoMinuteEarlierThanOneMinuteAfterBreakStart() {
        Assert.assertNotEquals(lowestBreakEndMinuteOffered, breakStartMinute,
                "The Break End picker accepted minute " + breakStartMinute
                        + ", the same minute Break Start sits in, so a break shorter than a "
                        + "minute can be selected.");
        Assert.assertEquals(lowestBreakEndMinuteOffered, (breakStartMinute + 1) % 60,
                "Break Start sits in minute " + breakStartMinute + ", so the earliest Break End "
                        + "the picker should offer is minute " + ((breakStartMinute + 1) % 60)
                        + ", but the lowest it would go is " + lowestBreakEndMinuteOffered);
    }

    @When("User sets Break times overlapping the existing break")
    public void userSetsBreakTimesOverlappingTheExistingBreak() {
        page().setBreakTimesOverlappingExisting();
    }

    @Then("{string} message should be displayed")
    public void messageShouldBeDisplayed(String message) {
        Assert.assertTrue(page().isBreakEndBeforeStartMessageDisplayed(),
                "\"" + message + "\" was not shown. On screen: " + page().visibleMessages());
    }

    @Then("Break End field should be empty")
    public void breakEndFieldShouldBeEmpty() {
        Assert.assertTrue(page().isBreakEndEmpty(),
                "Break End still holds \"" + page().getBreakEndValue() + "\"; the app was expected "
                        + "to refuse the time and clear the field");
    }

    @Then("Add Break bottom sheet should still be open")
    public void addBreakBottomSheetShouldStillBeOpen() {
        Assert.assertTrue(page().isAddBreakSheetDisplayed(),
                "The Add Break sheet closed, so the break was accepted when it should have been "
                        + "refused. On screen: " + page().visibleMessages());
    }

    @When("User closes the Add Break bottom sheet")
    public void userClosesTheAddBreakBottomSheet() {
        page().closeAddBreakSheet();
    }

    @When("User sets a Shift shorter than an hour")
    public void userSetsAShiftShorterThanAnHour() {
        page().setShiftShorterThanAnHour();
    }

    @When("User sets Break Start well into the shift")
    public void userSetsBreakStartWellIntoTheShift() {
        assertTimeValue(page().setBreakStartWellIntoShift(), "Break Start");
    }

    @Then("Shift Duration should be under an hour")
    public void shiftDurationShouldBeUnderAnHour() {
        String duration = page().getSettledShiftDurationValue();
        assertTimeValue(duration, "Shift Duration");
        long seconds = page().secondsOfDayPublic(duration);
        Assert.assertTrue(seconds > 0 && seconds < 3600,
                "This scenario needs a shift shorter than an hour so the break picker has no whole "
                        + "hour to offer, but Shift Duration reads " + duration);
    }

    @When("User opens the Break Start picker")
    public void userOpensTheBreakStartPicker() {
        page().openBreakStartPicker();
    }

    @When("User saves the break time picker")
    public void userSavesTheBreakTimePicker() {
        page().saveBreakTimePicker();
    }

    @Then("break picker column {string} should be adjustable")
    public void breakPickerColumnShouldBeAdjustable(String column) {
        Assert.assertTrue(page().isBreakColumnAdjustable(column),
                "The break picker's " + column + " column will not move, but this shift is long "
                        + "enough to contain it");
    }

    @Then("break picker column {string} should not be adjustable")
    public void breakPickerColumnShouldNotBeAdjustable(String column) {
        Assert.assertFalse(page().isBreakColumnAdjustable(column),
                "The break picker's " + column + " column still moves, but this shift is shorter than "
                        + "an hour so there is no whole hour to choose");
    }

    @When("User clicks Add button in Add Break bottom sheet")
    public void userClicksAddButtonInAddBreakBottomSheet() {
        page().clickAddBreakSubmit();
    }

    @Then("break should be added to the shift")
    public void breakShouldBeAddedToTheShift() {
        Assert.assertTrue(page().breakCount() > 0,
                "No break row appeared under Shift Breaks after adding one");
    }

    @Then("invalid breaks message should be displayed")
    public void invalidBreaksMessageShouldBeDisplayed() {
        Assert.assertTrue(page().isBreaksBeforeTimesToastDisplayed(),
                "Expected the 'Start and End Time must be set before adding breaks' message, "
                        + "but the screen showed: " + page().visibleMessages());
        Assert.assertFalse(page().isAddBreakSheetDisplayed(),
                "The Add Break sheet opened even though Shift Start and Shift End were not set");
    }

    // ═══════════════════════════════════════════════════════
    //  CREATE — OUTCOMES
    // ═══════════════════════════════════════════════════════

    @Then("Shift should be created successfully")
    public void shiftShouldBeCreatedSuccessfully() {
        Assert.assertTrue(page().waitForCreateSuccess(30),
                "Shift not created — did not return to list screen within 30s. On screen: "
                        + page().visibleMessages());
    }

    @And("newly created Shift should be visible in Shifts list screen")
    public void newlyCreatedShiftShouldBeVisibleInShiftsListScreen() {
        String name = storedName();
        Assert.assertNotNull(name, "No Shift name in scenario context — creation never recorded one");
        page().searchRecord(name);
        Assert.assertNotNull(page().getRecordByName(name),
                "Shift not found in list after creation: " + name);
        page().exitSearch();
        rememberShiftForLaterScenarios(name);
    }

    private void rememberShiftForLaterScenarios(String name) {
        if (name == null || name.trim().isEmpty()) return;
        GlobalEntityStore.setLatestName(GlobalEntityStore.SHIFT, name);
        GlobalTestData.set(GlobalTestData.SHIFT_NAME, name);
    }

    @Then("system should trim spaces and create Shift successfully")
    public void systemShouldTrimSpacesAndCreateShiftSuccessfully() {
        Assert.assertTrue(page().waitForCreateSuccess(30),
                "Shift not created after entering spaces around the name");
    }

    @Then("exactly one Shift should exist with that name")
    public void exactlyOneShiftShouldExistWithThatName() {
        String name = storedName();
        Assert.assertNotNull(name, "No Shift name in context, so nothing can be counted");
        int rows = page().searchedRowsNamed(name);
        Assert.assertEquals(rows, 1,
                "Submit was tapped several times quickly and the list now holds " + rows
                        + " Shift(s) named \"" + name + "\" — the repeated taps were not de-duplicated");
    }

    @Then("system should prevent duplicate Shift creation")
    public void systemShouldPreventDuplicateShiftCreation() {
        Assert.assertTrue(page().waitForReturnToList(15),
                "Rapid Submit did not return to list — duplicate creation may have hung");
    }

    // ═══════════════════════════════════════════════════════
    //  VALIDATION ERRORS
    // ═══════════════════════════════════════════════════════

    @Then("{string} error should be displayed for Shift Name")
    public void errorShouldBeDisplayedForShiftName(String message) {
        Assert.assertTrue(page().isShiftNameRequiredErrorDisplayed(),
                "\"" + message + "\" not displayed below Shift Name field");
    }

    @Then("{string} error should be displayed for Shift Start")
    public void errorShouldBeDisplayedForShiftStart(String message) {
        Assert.assertTrue(page().isShiftStartRequiredErrorDisplayed(),
                "\"" + message + "\" not displayed below Shift Start field");
    }

    @Then("{string} error should be displayed for Shift End")
    public void errorShouldBeDisplayedForShiftEnd(String message) {
        Assert.assertTrue(page().isShiftEndRequiredErrorDisplayed(),
                "\"" + message + "\" not displayed below Shift End field");
    }

    // ═══════════════════════════════════════════════════════
    //  POPUP CLOSE / REOPEN / RAPID SUBMIT
    // ═══════════════════════════════════════════════════════

    @When("User clicks Close {string} button")
    public void userClicksCloseButton(String label) {
        page().clickCloseButton();
    }

    @Then("popup should be closed without saving data")
    public void popupShouldBeClosedWithoutSavingData() {
        Assert.assertTrue(page().waitForReturnToList(10),
                "Popup did not close — the Shifts list is not back. On screen: "
                        + page().visibleMessages());
    }

    @When("User reopens Add New Shift popup")
    public void userReopensAddNewShiftPopup() {
        page().clickAddButton();
    }

    @Then("all fields should be reset")
    public void allFieldsShouldBeReset() {
        assertFieldIsEmpty("Shift Name", page().getShiftNameValue());
        assertFieldIsEmpty("Shift Start", page().getShiftStartValue());
        assertFieldIsEmpty("Shift End", page().getShiftEndValue());
        assertFieldIsEmpty("Shift Duration", page().getShiftDurationValue());
        assertFieldIsEmpty("Work Hours", page().getWorkHoursValue());
        Assert.assertEquals(page().breakCount(), 0,
                "The reopened Add New Shift popup still lists breaks from the previous shift");
    }

    private void assertFieldIsEmpty(String label, String value) {
        Assert.assertTrue(value == null || value.trim().isEmpty(),
                label + " should be empty on a reopened Add New Shift popup, but reads '"
                        + value + "'");
    }

    @When("User clicks Submit button multiple times quickly")
    public void userClicksSubmitButtonMultipleTimesQuickly() {
        page().clickSubmitButtonMultipleTimes();
    }

    @When("User clicks on {string} button on the confirmation popup")
    public void userClicksOnButtonOnTheConfirmationPopup(String label) {
        page().clickYesExitButton();
    }

    // ═══════════════════════════════════════════════════════
    //  BOUNDARY / INVALID-DATA NAME INPUT
    // ═══════════════════════════════════════════════════════

    @When("User enters maximum length Shift Name")
    public void userEntersMaximumLengthShiftName() {
        enterNameAndRecordWhatLanded("Shft" + DataGenerator.randomShiftName() + "X".repeat(100));
    }

    @When("User enters long Shift Name")
    public void userEntersLongShiftName() {
        enterNameAndRecordWhatLanded("Shift " + "Long".repeat(20) + DataGenerator.randomShiftName());
    }

    @When("User enters numeric Shift Name")
    public void userEntersNumericShiftName() {
        enterNameAndRecordWhatLanded("12345" + DataGenerator.randomShiftName());
    }

    @When("User enters single character Shift Name")
    public void userEntersSingleCharacterShiftName() {
        enterNameAndRecordWhatLanded("S");
    }

    // ═══════════════════════════════════════════════════════
    //  TIME PICKER — CANCEL + AUTO-COMPUTE (shared with Update)
    // ═══════════════════════════════════════════════════════

    @When("User closes the time picker without saving")
    public void userClosesTheTimePickerWithoutSaving() {
        page().clickTimePickerClose();
    }

    @Then("Shift Start should remain unset")
    public void shiftStartShouldRemainUnset() {
        String v = page().getShiftStartValue();
        Assert.assertTrue(v == null || v.trim().isEmpty(),
                "Shift Start should remain unset after cancelling the picker, but was: '" + v + "'");
    }

    @Then("Shift Duration should be auto-calculated")
    public void shiftDurationShouldBeAutoCalculated() {
        assertTimeValue(page().getSettledShiftDurationValue(), "Shift Duration");
    }

    @Then("Work Hours should be auto-calculated")
    public void workHoursShouldBeAutoCalculated() {
        assertTimeValue(page().getSettledWorkHoursValue(), "Work Hours");
    }

    @Then("Shift Start should show the selected time")
    public void shiftStartShouldShowTheSelectedTime() {
        assertTimeValue(page().getSettledShiftStartValue(), "Shift Start");
    }

    @Then("Shift End should show the selected time")
    public void shiftEndShouldShowTheSelectedTime() {
        assertTimeValue(page().getSettledShiftEndValue(), "Shift End");
    }

    // ═══════════════════════════════════════════════════════
    //  TIME WHEEL — CHOOSING AN EXACT TIME
    // ═══════════════════════════════════════════════════════

    @When("User picks a Shift Start time on the wheel")
    public void userPicksAShiftStartTimeOnTheWheel() {
        String chosen = page().setShiftStartTimeOnWheel(4, 10);
        Assert.assertTrue(chosen.matches("\\d{1,2}:\\d{2}:\\d{2}"),
                "Shift Start does not hold a time after using the wheel: '" + chosen + "'");
        context.set(ScenarioContext.SHIFT_START_TIME, chosen);
    }

    @When("User picks a Shift End time on the wheel")
    public void userPicksAShiftEndTimeOnTheWheel() {
        String chosen = page().setShiftEndTimeOnWheel(-3, -20);
        Assert.assertTrue(chosen.matches("\\d{1,2}:\\d{2}:\\d{2}"),
                "Shift End does not hold a time after using the wheel: '" + chosen + "'");
        context.set(ScenarioContext.SHIFT_END_TIME, chosen);
    }

    @Then("Shift Start should differ from the time the picker opened on")
    public void shiftStartShouldDifferFromTheDefault() {
        String chosen = context.getString(ScenarioContext.SHIFT_START_TIME);
        Assert.assertNotNull(chosen, "No Shift Start was chosen on the wheel");
        Assert.assertEquals(page().getShiftStartValue().trim(), chosen,
                "Shift Start no longer holds the time that was chosen on the wheel");
    }

    @Then("Shift Duration should equal the difference between the chosen times")
    public void shiftDurationShouldEqualTheDifference() {
        int start = seconds(page().getShiftStartValue(), "Shift Start");
        int end = seconds(page().getShiftEndValue(), "Shift End");
        int expected = Math.floorMod(end - start, 24 * 60 * 60);
        Assert.assertEquals(page().getShiftDurationValue().trim(), asHms(expected),
                "Shift Duration does not match End minus Start ("
                        + page().getShiftEndValue() + " - " + page().getShiftStartValue() + ")");
    }

    private int seconds(String time, String label) {
        String value = time == null ? "" : time.trim();
        Assert.assertTrue(value.matches("\\d{1,2}:\\d{2}:\\d{2}"),
                label + " does not hold a time: '" + value + "'");
        String[] parts = value.split(":");
        return Integer.parseInt(parts[0]) * 3600 + Integer.parseInt(parts[1]) * 60
                + Integer.parseInt(parts[2]);
    }

    private String asHms(int total) {
        return String.format("%02d:%02d:%02d", total / 3600, (total % 3600) / 60, total % 60);
    }

    private void assertTimeValue(String value, String label) {
        Assert.assertTrue(value != null && value.matches("\\d{1,2}:\\d{2}:\\d{2}"),
                label + " does not hold a time — expected HH:MM:SS but the field reads '" + value + "'");
    }

    @Then("Shift Name field should contain the entered Shift Name")
    public void shiftNameFieldShouldContainTheEnteredShiftName() {
        String expected = storedName();
        Assert.assertNotNull(expected, "No Shift name was recorded to compare the field against");
        Assert.assertEquals(page().getShiftNameValue().trim(), expected.trim(),
                "Shift Name field does not hold what was typed into it");
    }

    @Then("Add Break bottom sheet should be closed")
    public void addBreakBottomSheetShouldBeClosed() {
        Assert.assertTrue(page().waitForAddBreakSheetClosed(8),
                "The Add Break bottom sheet is still open after adding the break");
    }

    @Then("shift should show {int} break")
    public void shiftShouldShowBreaks(int expected) {
        Assert.assertFalse(page().isAddBreakSheetDisplayed(),
                "The Add Break sheet is still open, and its rows hide the form's break list from "
                        + "the accessibility tree — any count taken now reads zero whatever the "
                        + "shift holds. Close the sheet before counting.");
        Assert.assertTrue(page().isShiftFormOpen(),
                "The Shift form is not open, so its break list cannot be counted — a count of zero "
                        + "here would only mean the form had gone. On screen: "
                        + page().visibleMessages());

        Assert.assertEquals(page().breakCount(), expected,
                "The shift does not show " + expected + " break(s) under Shift Breaks. The form "
                        + "publishes: " + page().describeBreakNodes());
    }

    @Then("shift should show {int} breaks")
    public void shiftShouldShowBreaksPlural(int expected) {
        shiftShouldShowBreaks(expected);
    }
}
