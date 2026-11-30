package StepDefinitions.configurations.holidays;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.holidays.HolidayPage;
import pageObject.configurations.holidays.HolidayPage.HolidayRow;
import utilities.DataGenerator;
import utilities.GlobalEntityStore;
import utilities.GlobalTestData;
import utilities.ScenarioContext;

import java.time.LocalDate;
import java.util.List;

public class HolidaySteps {

    static final String TYPED_NAME   = "HOLIDAY_TYPED_NAME";
    static final String NAME_PENDING = "HOLIDAY_NAME_PENDING";
    static final String PICKED_DATE  = "HOLIDAY_PICKED_DATE";
    static final String OTHER_DATE   = "HOLIDAY_OTHER_DATE";
    static final String ROW_CURRENT  = "HOLIDAY_ROW_CURRENT";
    static final String ROW_PREVIOUS = "HOLIDAY_ROW_PREVIOUS";
    static final String COUNT_NOTED  = "HOLIDAY_COUNT_NOTED";
    static final String SEARCH_TERM  = "HOLIDAY_SEARCH_TERM";
    static final String SHARED       = "HOLIDAY_SHARED";

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private HolidayPage           holidayPage;

    @SuppressWarnings("unused")
    public HolidaySteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private HolidayPage page() {
        if (holidayPage == null) holidayPage = new HolidayPage(driver);
        return holidayPage;
    }

    private String currentName() {
        String name = context.getString(ScenarioContext.HOLIDAY_NAME);
        Assert.assertNotNull(name, "No Holiday name is known in this scenario");
        return name;
    }

    private HolidayRow row(String key, String what) {
        Object row = context.get(key);
        Assert.assertNotNull(row, "No " + what + " Holiday row was recorded — the search block must run first");
        return (HolidayRow) row;
    }

    private LocalDate pickedDate() {
        Object date = context.get(PICKED_DATE);
        Assert.assertNotNull(date, "No Holiday Date was picked in this scenario");
        return (LocalDate) date;
    }

    private static LocalDate randomFutureDate() {
        return LocalDate.now().plusDays(1 + (int) (System.nanoTime() % 21));
    }

    private void typeName(String value) {
        String landed = page().enterHolidayName(value);
        for (int attempt = 2; attempt <= 3 && !value.equals(landed); attempt++) {
            landed = page().enterHolidayName(value);
        }
        if (!value.equals(landed)) {
            throw new IllegalStateException("Typed '" + value + "' into Holiday Name three times but the field holds '" + landed + "'");
        }
        context.set(TYPED_NAME, value);
        String saved = value.trim();
        if (page().isEditPopupOpenNow()) {
            context.set(NAME_PENDING, saved);
        } else {
            context.set(ScenarioContext.HOLIDAY_NAME, saved);
        }
    }

    private void clearSharedIfRenaming() {
        if (context.get(NAME_PENDING) != null && Boolean.TRUE.equals(context.get(SHARED))) {
            GlobalEntityStore.clear(GlobalEntityStore.HOLIDAY);
        }
    }

    // ═══════════════════════════════════════════════════════
    //  BACKGROUND
    // ═══════════════════════════════════════════════════════

    @And("User has already created a Holiday")
    public void userHasAlreadyCreatedAHoliday() {
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.HOLIDAY);
        if (name == null) {
            name = page().createHoliday().name();
            Assert.assertTrue(page().recordExists(name), "The shared Holiday '" + name + "' was not found after creating it");
            GlobalEntityStore.setLatestName(GlobalEntityStore.HOLIDAY, name);
            GlobalTestData.set(GlobalTestData.HOLIDAY_NAME, name);
        }
        context.set(ScenarioContext.HOLIDAY_NAME, name);
        context.set(SHARED, Boolean.TRUE);
    }

    @Given("another Holiday already exists on a known date")
    public void anotherHolidayAlreadyExistsOnAKnownDate() {
        context.set(OTHER_DATE, page().createHoliday().date());
    }

    // ═══════════════════════════════════════════════════════
    //  LIST SCREEN
    // ═══════════════════════════════════════════════════════

    @Then("Holidays list should be displayed")
    public void holidaysListShouldBeDisplayed() {
        Assert.assertTrue(page().isListScreenDisplayed(), "Holidays list not displayed");
    }

    @And("Holidays header should show the number of Holidays")
    public void holidaysHeaderShouldShowTheNumberOfHolidays() {
        String header = page().headerText();
        Assert.assertNotNull(header, "The Holidays header is not on screen");
        Assert.assertTrue(header.matches("Holidays\n[0-9]+\nAll Holidays In The Unit"),
                "The Holidays header does not read 'Holidays / <count> / All Holidays In The Unit': " + header);
        int rendered = page().renderedRows().size();
        Assert.assertTrue(page().headerCount() >= rendered,
                "The header counts " + page().headerCount() + " Holidays but " + rendered + " rows are rendered");
    }

    @And("every rendered Holiday row should show an id, a name, a status, a date and a Holiday Type")
    public void everyRenderedHolidayRowShouldShowAllColumns() {
        List<HolidayRow> rows = page().waitForRows(r -> !r.isEmpty(), 10);
        Assert.assertFalse(rows.isEmpty(), "The Holidays list renders no rows");
        for (HolidayRow r : rows) {
            Assert.assertTrue(r.isComplete(), "A Holiday row is missing a column: " + r);
            Assert.assertTrue(r.id().matches("#HDA[0-9]+"), "Holiday id is not in the #HDA<number> form: " + r);
        }
    }

    @And("Add \"+\" button should be visible in Holidays list")
    public void addButtonShouldBeVisibleInHolidaysList() {
        Assert.assertTrue(page().isAddButtonVisible(), "Add '+' button not visible on the Holidays list");
    }

    @And("Search button should be visible in Holidays list")
    public void searchButtonShouldBeVisibleInHolidaysList() {
        Assert.assertTrue(page().isSearchButtonVisible(), "Search button not visible on the Holidays list");
    }

    @And("Sort button should be visible in Holidays list")
    public void sortButtonShouldBeVisibleInHolidaysList() {
        Assert.assertTrue(page().isSortButtonVisible(), "Sort button not visible on the Holidays list");
    }

    @And("Filter button should be visible in Holidays list")
    public void filterButtonShouldBeVisibleInHolidaysList() {
        Assert.assertTrue(page().isFilterButtonVisible(), "Filter button not visible on the Holidays list");
    }

    @When("User clicks on {string} button in Holidays list screen")
    public void userClicksAddButtonInHolidaysListScreen(String label) {
        page().clickAddButton();
    }

    @Then("User should return to Holidays list screen")
    public void userShouldReturnToHolidaysListScreen() {
        Assert.assertTrue(page().verifyReturnedToList(), "Not on the Holidays list screen");
    }

    @When("User notes the Holidays count")
    public void userNotesTheHolidaysCount() {
        int count = page().settledCount();
        Assert.assertTrue(count >= 0, "The Holidays header shows no count");
        context.set(COUNT_NOTED, count);
    }

    @And("Holidays count should increase by 1")
    public void holidaysCountShouldIncreaseBy1() {
        int expected = (Integer) context.get(COUNT_NOTED) + 1;
        Assert.assertEquals(page().waitForHeaderCount(n -> n == expected, 15), expected,
                "The Holidays count did not rise by exactly one");
    }

    @And("Holidays count should be unchanged")
    public void holidaysCountShouldBeUnchanged() {
        Object noted = context.get(COUNT_NOTED);
        Assert.assertNotNull(noted, "The Holidays count was never noted in this scenario");
        int expected = (Integer) noted;
        Assert.assertEquals(page().waitForHeaderCount(n -> n == expected, 10), expected,
                "The Holidays count changed");
    }

    // ═══════════════════════════════════════════════════════
    //  SEARCH RESULTS
    // ═══════════════════════════════════════════════════════

    @And("User enters newly created Holiday Name")
    public void userEntersNewlyCreatedHolidayName() {
        String name = currentName();
        page().enterSearchText(name);
        context.set(SEARCH_TERM, name);
    }

    @And("User enters the discarded Holiday Name")
    public void userEntersTheDiscardedHolidayName() {
        String discarded = context.getString(NAME_PENDING);
        Assert.assertNotNull(discarded, "No discarded Holiday Name was typed in this scenario");
        page().enterSearchText(discarded);
        context.set(SEARCH_TERM, discarded);
    }

    @Then("system should display matching Holidays")
    public void systemShouldDisplayMatchingHolidays() {
        String term = context.getString(SEARCH_TERM).toLowerCase();
        List<HolidayRow> rows = page().waitForRows(r -> !r.isEmpty()
                && r.stream().allMatch(h -> h.name() != null && h.name().toLowerCase().contains(term)), 15);
        Assert.assertFalse(rows.isEmpty(), "No Holidays were listed for the search '" + term + "'");
        for (HolidayRow r : rows) {
            Assert.assertTrue(r.name() != null && r.name().toLowerCase().contains(term),
                    "Search '" + term + "' listed a Holiday that does not match it: " + r);
        }
    }

    @And("User verifies Holiday appears in list")
    public void userVerifiesHolidayAppearsInList() {
        String name = currentName();
        List<HolidayRow> rows = page().waitForRows(r -> r.stream().anyMatch(h -> name.equals(h.name())), 15);
        HolidayRow found = rows.stream().filter(h -> name.equals(h.name())).findFirst().orElse(null);
        Assert.assertNotNull(found, "Holiday '" + name + "' is not in the list. Listed: " + rows);
        Assert.assertTrue(found.isComplete(), "The Holiday row is missing a column: " + found);
        if (context.get(ROW_CURRENT) != null) context.set(ROW_PREVIOUS, context.get(ROW_CURRENT));
        context.set(ROW_CURRENT, found);
        if (Boolean.TRUE.equals(context.get(SHARED))) {
            GlobalEntityStore.setLatestName(GlobalEntityStore.HOLIDAY, name);
        }
    }

    @Then("no Holiday should be listed")
    public void noHolidayShouldBeListed() {
        List<HolidayRow> rows = page().waitForRows(List::isEmpty, 10);
        Assert.assertTrue(rows.isEmpty(), "Holidays are listed for '" + context.getString(SEARCH_TERM) + "': " + rows);
    }

    @And("exactly one Holiday should be listed with the entered Holiday Name")
    public void exactlyOneHolidayShouldBeListedWithTheEnteredHolidayName() {
        String name = currentName();
        long matches = page().renderedRows().stream().filter(h -> name.equals(h.name())).count();
        Assert.assertEquals(matches, 1L, "Holidays named '" + name + "' in the list");
    }

    @And("searched Holiday should remain visible in list")
    public void searchedHolidayShouldRemainVisibleInList() {
        Assert.assertNotNull(page().rowElementByName(currentName(), 5),
                "Holiday disappeared from the search results: " + currentName());
    }

    // ═══════════════════════════════════════════════════════
    //  ROW CONTENT
    // ═══════════════════════════════════════════════════════

    @And("Holiday row should show the selected Holiday Date")
    public void holidayRowShouldShowTheSelectedHolidayDate() {
        Assert.assertEquals(row(ROW_CURRENT, "current").date(), pickedDate().format(HolidayPage.FIELD_DATE),
                "The Holiday row shows the wrong date");
    }

    @And("Holiday row should show Status {string}")
    public void holidayRowShouldShowStatus(String status) {
        Assert.assertEquals(row(ROW_CURRENT, "current").status(), status, "The Holiday row shows the wrong Status");
    }

    @And("Holiday row should show Holiday Type {string}")
    public void holidayRowShouldShowHolidayType(String type) {
        Assert.assertEquals(row(ROW_CURRENT, "current").type(), type, "The Holiday row shows the wrong Holiday Type");
    }

    @And("Holiday row should keep the Holiday ID it had before")
    public void holidayRowShouldKeepTheHolidayIdItHadBefore() {
        Assert.assertEquals(row(ROW_CURRENT, "current").id(), row(ROW_PREVIOUS, "earlier").id(),
                "The Holiday found now is a different record from the one opened");
    }

    @And("Holiday row should show the Holiday Date it had before")
    public void holidayRowShouldShowTheHolidayDateItHadBefore() {
        Assert.assertEquals(row(ROW_CURRENT, "current").date(), row(ROW_PREVIOUS, "earlier").date(),
                "The Holiday Date changed");
    }

    @And("Holiday row should show the Holiday Type it had before")
    public void holidayRowShouldShowTheHolidayTypeItHadBefore() {
        Assert.assertEquals(row(ROW_CURRENT, "current").type(), row(ROW_PREVIOUS, "earlier").type(),
                "The Holiday Type changed");
    }

    @And("Holiday row should show the opposite Holiday Type to before")
    public void holidayRowShouldShowTheOppositeHolidayTypeToBefore() {
        String before = row(ROW_PREVIOUS, "earlier").type();
        String expected = "National".equals(before) ? "State" : "National";
        Assert.assertEquals(row(ROW_CURRENT, "current").type(), expected,
                "The Holiday Type did not flip from " + before);
    }

    // ═══════════════════════════════════════════════════════
    //  POPUP FIELDS
    // ═══════════════════════════════════════════════════════

    @And("Holiday Name field should show the hint {string}")
    public void holidayNameFieldShouldShowTheHint(String hint) {
        Assert.assertEquals(page().getNameHint(), hint, "Holiday Name hint");
    }

    @And("Holiday Date field should show the hint {string}")
    public void holidayDateFieldShouldShowTheHint(String hint) {
        Assert.assertEquals(page().getDateHint(), hint, "Holiday Date hint");
    }

    @And("Holiday Name field should be empty")
    public void holidayNameFieldShouldBeEmpty() {
        Assert.assertEquals(page().getHolidayNameValue(), "", "Holiday Name should be empty");
    }

    @And("Holiday Date field should remain empty")
    public void holidayDateFieldShouldRemainEmpty() {
        Assert.assertEquals(page().getHolidayDateValue(), "", "Holiday Date should be empty");
    }

    @And("National Holiday switch should be labelled {string}")
    public void nationalHolidaySwitchShouldBeLabelled(String label) {
        Assert.assertTrue(page().isNationalSwitchLabelledAs(label),
                "The National Holiday switch is not on the same line as the label '" + label + "'");
    }

    @And("Holiday popup button should read {string}")
    public void holidayPopupButtonShouldRead(String caption) {
        Assert.assertEquals(page().formButtonCaption(), caption, "Holiday popup button caption");
    }

    @And("Close \"X\" button should be visible in Holiday popup")
    public void closeButtonShouldBeVisibleInHolidayPopup() {
        Assert.assertTrue(page().isCloseButtonVisible(), "Close 'X' button not visible in the Holiday popup");
    }

    @And("Submit button should NOT be visible in Holiday popup")
    public void submitButtonShouldNotBeVisibleInHolidayPopup() {
        Assert.assertFalse(page().isFormButtonPresent(), "A Submit button is shown in the read-only View popup");
    }

    @And("Save button should NOT be visible in Holiday popup")
    public void saveButtonShouldNotBeVisibleInHolidayPopup() {
        Assert.assertFalse(page().isFormButtonPresent(), "A Save button is shown in the read-only View popup");
    }

    @And("Holiday ID in the popup should match the Holiday row")
    public void holidayIdInThePopupShouldMatchTheHolidayRow() {
        Assert.assertEquals(page().popupHolidayId(), row(ROW_CURRENT, "current").id(), "Holiday ID in the popup");
    }

    @And("Holiday Name in the popup should match the Holiday row")
    public void holidayNameInThePopupShouldMatchTheHolidayRow() {
        Assert.assertEquals(page().getHolidayNameValue(), row(ROW_CURRENT, "current").name(), "Holiday Name in the popup");
    }

    @And("Holiday Date in the popup should match the Holiday row")
    public void holidayDateInThePopupShouldMatchTheHolidayRow() {
        Assert.assertEquals(page().getHolidayDateValue(), row(ROW_CURRENT, "current").date(), "Holiday Date in the popup");
    }

    @And("Holiday Name in the popup should equal the entered Holiday Name")
    public void holidayNameInThePopupShouldEqualTheEnteredHolidayName() {
        Assert.assertEquals(page().getHolidayNameValue(), currentName(), "Holiday Name in the popup");
    }

    // ═══════════════════════════════════════════════════════
    //  HOLIDAY NAME
    // ═══════════════════════════════════════════════════════

    @When("User enters valid Holiday Name")
    public void userEntersValidHolidayName() {
        typeName(DataGenerator.randomHolidayName());
    }

    @When("User enters Holiday Name with leading and trailing spaces")
    public void userEntersHolidayNameWithLeadingAndTrailingSpaces() {
        typeName("  " + DataGenerator.randomHolidayName() + "  ");
    }

    @When("User enters Holiday Name with special characters")
    public void userEntersHolidayNameWithSpecialCharacters() {
        typeName(DataGenerator.randomHolidayName() + "@#$&*");
    }

    @When("User enters a Holiday Name of {int} characters")
    public void userEntersAHolidayNameOfCharacters(int length) {
        String base = DataGenerator.randomHolidayName();
        typeName(base + "x".repeat(length - base.length()));
    }

    @When("User updates Holiday Name with a valid value")
    public void userUpdatesHolidayNameWithAValidValue() {
        typeName(DataGenerator.randomHolidayName());
    }

    @When("User enters only spaces in Holiday Name")
    public void userEntersOnlySpacesInHolidayName() {
        String landed = page().enterHolidayName("     ");
        if (!"     ".equals(landed)) {
            throw new IllegalStateException("Typed five spaces into Holiday Name but the field holds '" + landed + "'");
        }
    }

    @When("User types {int} characters into Holiday Name")
    public void userTypesCharactersIntoHolidayName(int length) {
        page().enterHolidayName("H".repeat(length));
    }

    @Then("Holiday Name field should hold exactly {int} characters")
    public void holidayNameFieldShouldHoldExactlyCharacters(int length) {
        Assert.assertEquals(page().getHolidayNameValue().length(), length, "Characters kept by Holiday Name");
    }

    @When("User clears Holiday Name")
    public void userClearsHolidayName() {
        page().clearHolidayName();
    }

    @Then("Holiday Name field should contain the entered Holiday Name")
    public void holidayNameFieldShouldContainTheEnteredHolidayName() {
        Assert.assertEquals(page().getHolidayNameValue(), context.getString(TYPED_NAME), "Holiday Name field");
    }

    @Then("Holiday Name field should show {string}")
    public void holidayNameFieldShouldShow(String message) {
        String expected = HolidayPage.NAME_HINT + ", " + message;
        Assert.assertEquals(page().waitForNameHint(expected::equals, 8), expected, "Holiday Name validation");
    }

    @And("Holiday Name field should not show an error")
    public void holidayNameFieldShouldNotShowAnError() {
        Assert.assertEquals(page().getNameHint(), HolidayPage.NAME_HINT, "Holiday Name shows an error");
    }

    @When("User taps on Holiday Name field in View popup")
    public void userTapsOnHolidayNameFieldInViewPopup() {
        page().tapHolidayNameField();
    }

    @Then("keyboard should NOT be displayed for Holiday")
    public void keyboardShouldNotBeDisplayedForHoliday() {
        Assert.assertFalse(page().isKeyboardShownWithin(2),
                "The keyboard opened when tapping a read-only field in the View popup");
    }

    @And("Holiday Name field should be non-editable")
    public void holidayNameFieldShouldBeNonEditable() {
        Assert.assertTrue(page().isHolidayNameReadOnly(), "Holiday Name is editable in the View popup");
    }

    @Then("Holiday ID should be non-editable")
    public void holidayIdShouldBeNonEditable() {
        Assert.assertTrue(page().isHolidayIdReadOnly(), "Holiday ID is missing or editable in the View popup");
    }

    @And("no input cursor should be displayed in any Holiday field")
    public void noInputCursorShouldBeDisplayedInAnyHolidayField() {
        Assert.assertTrue(page().areEditTextsAbsent(), "The View popup renders editable text fields");
    }

    // ═══════════════════════════════════════════════════════
    //  HOLIDAY DATE + PICKER
    // ═══════════════════════════════════════════════════════

    @When("User clicks Holiday Date field")
    public void userClicksHolidayDateField() {
        page().clickHolidayDateField();
    }

    @When("User clicks Holiday Date field multiple times quickly")
    public void userClicksHolidayDateFieldMultipleTimesQuickly() {
        page().doubleTapHolidayDateField();
    }

    @Then("Holiday date picker should be displayed")
    public void holidayDatePickerShouldBeDisplayed() {
        Assert.assertTrue(page().isDatePickerDisplayed(), "Date picker not displayed");
    }

    @Then("Holiday date picker should be closed")
    public void holidayDatePickerShouldBeClosed() {
        Assert.assertTrue(page().isDatePickerClosed(10), "Date picker is still open");
    }

    @Then("only one Holiday date picker should be displayed")
    public void onlyOneHolidayDatePickerShouldBeDisplayed() {
        Assert.assertEquals(page().getDatePickerCount(), 1, "Date pickers open");
    }

    @And("date picker should open on today's date")
    public void datePickerShouldOpenOnTodaysDate() {
        Assert.assertEquals(page().pickerHeaderDate(), HolidayPage.headerFormat(LocalDate.now()),
                "The date picker did not open on today");
    }

    @And("date picker should open on the Holiday's saved date")
    public void datePickerShouldOpenOnTheHolidaysSavedDate() {
        Assert.assertEquals(page().pickerHeaderDate(), HolidayPage.headerFormat(row(ROW_CURRENT, "current").localDate()),
                "The date picker did not open on the saved Holiday Date");
    }

    @And("calendar grid should be visible in date picker")
    public void calendarGridShouldBeVisibleInDatePicker() {
        Assert.assertTrue(page().isCalendarVisible(), "Calendar grid not visible in the date picker");
    }

    @And("date picker OK button should be visible")
    public void datePickerOkButtonShouldBeVisible() {
        Assert.assertTrue(page().isDatePickerOkVisible(), "Date picker OK button not visible");
    }

    @And("date picker Cancel button should be visible")
    public void datePickerCancelButtonShouldBeVisible() {
        Assert.assertTrue(page().isDatePickerCancelVisible(), "Date picker Cancel button not visible");
    }

    @And("today should be selectable in the date picker")
    public void todayShouldBeSelectableInTheDatePicker() {
        Assert.assertEquals(page().dateCellEnabled(LocalDate.now()), Boolean.TRUE, "Today is not selectable");
    }

    @And("yesterday should not be selectable in the date picker")
    public void yesterdayShouldNotBeSelectableInTheDatePicker() {
        Boolean enabled = page().dateCellEnabled(LocalDate.now().minusDays(1));
        Assert.assertNotEquals(enabled, Boolean.TRUE, "Yesterday can be picked as a Holiday Date");
    }

    @When("User selects a future Holiday Date")
    public void userSelectsAFutureHolidayDate() {
        LocalDate date = randomFutureDate();
        page().selectDate(date);
        context.set(PICKED_DATE, date);
    }

    @When("User selects a different future Holiday Date")
    public void userSelectsADifferentFutureHolidayDate() {
        LocalDate saved = row(ROW_CURRENT, "current").localDate();
        LocalDate date = randomFutureDate();
        if (date.equals(saved)) date = date.plusDays(1);
        page().selectDate(date);
        context.set(PICKED_DATE, date);
    }

    @When("User selects the date of the other Holiday")
    public void userSelectsTheDateOfTheOtherHoliday() {
        Object other = context.get(OTHER_DATE);
        Assert.assertNotNull(other, "No other Holiday was created in this scenario");
        page().selectDate((LocalDate) other);
        context.set(PICKED_DATE, other);
    }

    @When("User clicks date picker OK button")
    public void userClicksDatePickerOkButton() {
        page().clickDatePickerOk();
    }

    @When("User clicks date picker Cancel button")
    public void userClicksDatePickerCancelButton() {
        page().clickDatePickerCancel();
    }

    @And("Holiday Date field should show the selected date")
    public void holidayDateFieldShouldShowTheSelectedDate() {
        Assert.assertEquals(page().getHolidayDateValue(), pickedDate().format(HolidayPage.FIELD_DATE), "Holiday Date field");
    }

    @Then("Holiday Date field should show {string}")
    public void holidayDateFieldShouldShow(String message) {
        String expected = HolidayPage.DATE_HINT + ", " + message;
        Assert.assertEquals(page().waitForDateHint(expected::equals, 8), expected, "Holiday Date validation");
    }

    @And("Holiday Date field should not show an error")
    public void holidayDateFieldShouldNotShowAnError() {
        Assert.assertEquals(page().getDateHint(), HolidayPage.DATE_HINT, "Holiday Date shows an error");
    }

    @And("Holiday Date field should be non-editable")
    public void holidayDateFieldShouldBeNonEditable() {
        Assert.assertTrue(page().isHolidayDateReadOnly(), "Holiday Date is editable in the View popup");
    }

    // ═══════════════════════════════════════════════════════
    //  NATIONAL HOLIDAY SWITCH + STATUS
    // ═══════════════════════════════════════════════════════

    @When("User taps the National Holiday switch")
    public void userTapsTheNationalHolidaySwitch() {
        page().clickNationalHolidayToggle();
    }

    @And("current Holiday status is Active")
    public void currentHolidayStatusIsActive() {
        bringStatusTo("Active");
    }

    @And("current Holiday status is Inactive")
    public void currentHolidayStatusIsInactive() {
        bringStatusTo("Inactive");
    }

    private void bringStatusTo(String wanted) {
        String status = page().getStatusValue();
        Assert.assertNotNull(status, "The Edit Holiday popup has no Status control");
        if (!wanted.equals(status)) {
            page().clickStatusButton();
            page().clickYesChangeButton();
        }
        Assert.assertEquals(page().getStatusValue(), wanted, "Could not bring the Holiday to " + wanted);
        context.set(ScenarioContext.CURRENT_STATUS, wanted);
    }

    // ═══════════════════════════════════════════════════════
    //  SUBMIT / SAVE / CLOSE
    // ═══════════════════════════════════════════════════════

    @When("User clicks Submit button in Holiday popup")
    public void userClicksSubmitButtonInHolidayPopup() {
        page().clickSubmitButton();
    }

    @When("User clicks Submit button multiple times")
    public void userClicksSubmitButtonMultipleTimes() {
        page().clickSubmitButtonMultipleTimes();
    }

    @When("User clicks Save button in Holiday popup")
    public void userClicksSaveButtonInHolidayPopup() {
        clearSharedIfRenaming();
        page().clickSubmitButton();
    }

    @When("User clicks Save button multiple times quickly in Holiday popup")
    public void userClicksSaveButtonMultipleTimesQuicklyInHolidayPopup() {
        clearSharedIfRenaming();
        page().clickSubmitButtonMultipleTimes();
    }

    @Then("Holiday should be created successfully")
    public void holidayShouldBeCreatedSuccessfully() {
        Assert.assertTrue(page().waitForCreateSuccess(45),
                "Holiday was not created — the Add popup is still open or the list never returned");
    }

    @Then("Holiday should be updated successfully")
    public void holidayShouldBeUpdatedSuccessfully() {
        Assert.assertTrue(page().waitForUpdateSuccess(45),
                "Holiday was not updated — the Edit popup is still open or the list never returned");
        String pending = context.getString(NAME_PENDING);
        if (pending != null) {
            context.set(ScenarioContext.HOLIDAY_NAME, pending);
            context.set(NAME_PENDING, null);
        }
    }

    @When("User clicks Close \"X\" button in Holiday popup")
    public void userClicksCloseButtonInHolidayPopup() {
        page().clickCloseButton();
    }

    @Then("Holiday popup should be closed")
    public void holidayPopupShouldBeClosed() {
        boolean closed = page().waitForAllPopupsClosed(10);
        Assert.assertTrue(closed, page().isExitAlertPresentNow()
                ? "The Confirmation Alert appeared instead of the popup closing"
                : "A Holiday popup is still open");
    }

    @And("Holiday popup should still be displayed")
    public void holidayPopupShouldStillBeDisplayed() {
        Assert.assertTrue(page().isAnyPopupOpen(), "The Holiday popup closed even though the save was rejected");
    }

    // ═══════════════════════════════════════════════════════
    //  EXIT CONFIRMATION
    // ═══════════════════════════════════════════════════════

    @Then("exit Confirmation Alert should be displayed")
    public void exitConfirmationAlertShouldBeDisplayed() {
        Assert.assertTrue(page().isExitAlertDisplayed(5), "The exit Confirmation Alert did not appear");
        Assert.assertTrue(page().isExitAlertMessageShown(),
                "The Confirmation Alert does not read '" + HolidayPage.EXIT_MESSAGE + "'");
    }

    @When("User clicks \"Yes, Exit\" on the Confirmation Alert")
    public void userClicksYesExitOnTheConfirmationAlert() {
        page().confirmExit();
    }

    @When("User dismisses the Confirmation Alert")
    public void userDismissesTheConfirmationAlert() {
        page().dismissExitAlert();
    }

    @Then("the Confirmation Alert should be closed")
    public void theConfirmationAlertShouldBeClosed() {
        Assert.assertTrue(page().waitForExitAlertGone(5), "The Confirmation Alert is still open");
    }

    // ═══════════════════════════════════════════════════════
    //  RECORD INTERACTIONS
    // ═══════════════════════════════════════════════════════

    @When("User clicks on the Holiday record")
    public void userClicksOnTheHolidayRecord() {
        page().clickRecordByName(currentName());
    }

    @When("User clicks Holiday record multiple times quickly")
    public void userClicksHolidayRecordMultipleTimesQuickly() {
        page().doubleTapRecordByName(currentName());
    }

    @Then("only one Holiday View popup should open")
    public void onlyOneHolidayViewPopupShouldOpen() {
        Assert.assertTrue(page().isViewHolidayPopupDisplayed(), "View Holiday popup not displayed");
        Assert.assertEquals(page().getViewPopupCount(), 1, "View Holiday popups open");
    }

    @When("User swipes Holiday record from right to left")
    public void userSwipesHolidayRecordFromRightToLeft() {
        page().swipeRecordRightToLeft(currentName());
    }

    @When("User clicks Edit on the swiped Holiday record")
    public void userClicksEditOnTheSwipedHolidayRecord() {
        page().clickEditOnSwipedRow();
    }
}
