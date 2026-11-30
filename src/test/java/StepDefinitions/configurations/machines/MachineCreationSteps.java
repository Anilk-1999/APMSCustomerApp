package StepDefinitions.configurations.machines;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.machines.MachineCreatePage;
import utilities.DataGenerator;
import utilities.GlobalTestData;
import utilities.ScenarioContext;

/**
 * Step Definitions — Machine CREATION flow (phrasing aligned to UserCreation.feature).
 * Add New Machine is a full SCREEN with a bottom "Submit" button. Leaving the screen WITH
 * unsaved data raises a "Confirmation Alert" → "Yes, Exit" (same as the User module).
 * Mandatory: Machine Name, Machine License Type (Production/Monitor/Maintenance), Add Shift (2-4).
 */
public class MachineCreationSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private MachineCreatePage machinePage;

    // Exact text last typed into each field — used for strict "field retains value" assertions.
    private String lastTypedName;
    private String lastTypedLocation;
    private String lastTypedCode;

    @SuppressWarnings("unused")
    public MachineCreationSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    /** Remembered so "shift options should be filtered" can check what was actually searched
     *  for, instead of asserting a row count is >= 0 (which can never fail). */
    private String shiftSearchText = "";
    private int shiftRowsBeforeSearch = 0;

    private MachineCreatePage page() {
        if (machinePage == null) machinePage = new MachineCreatePage(driver);
        return machinePage;
    }

    private void rememberName(String name) {
        context.set(ScenarioContext.MACHINE_NAME, name);
        GlobalTestData.set(GlobalTestData.MACHINE_NAME, name);
    }

    private String storedName() {
        return context.getString(ScenarioContext.MACHINE_NAME);
    }

    // ═══════════════════════════════════════════════════════
    //  NAVIGATION — OPEN ADD MACHINE SCREEN
    // ═══════════════════════════════════════════════════════

    @When("User clicks on {string} button in Machines list screen")
    public void userClicksOnButtonInMachinesListScreen(String label) {
        page().clickAddButton();
    }

    @Then("{string} screen should be displayed")
    public void screenShouldBeDisplayed(String title) {
        Assert.assertTrue(page().isScreenDisplayed(title), "\"" + title + "\" screen not displayed");
    }

    // ═══════════════════════════════════════════════════════
    //  FIELD VISIBILITY — ADD SCREEN
    // ═══════════════════════════════════════════════════════

    @And("Machine Name field should be visible")
    public void machineNameFieldShouldBeVisible() {
        Assert.assertTrue(page().isMachineNameFieldVisible(), "Machine Name field not visible");
    }

    @And("Location field should be visible")
    public void locationFieldShouldBeVisible() {
        Assert.assertTrue(page().isLocationFieldVisible(), "Location field not visible");
    }

    @And("Machine Code field should be visible")
    public void machineCodeFieldShouldBeVisible() {
        Assert.assertTrue(page().isMachineCodeFieldVisible(), "Machine Code field not visible");
    }

    @And("Machine Brand dropdown should be visible")
    public void machineBrandDropdownShouldBeVisible() {
        Assert.assertTrue(page().isBrandDropdownVisible(), "Machine Brand dropdown not visible");
    }

    @And("Machine Type dropdown should be visible")
    public void machineTypeDropdownShouldBeVisible() {
        Assert.assertTrue(page().isTypeDropdownVisible(), "Machine Type dropdown not visible");
    }

    @And("Machine License Type dropdown should be visible")
    public void machineLicenseTypeDropdownShouldBeVisible() {
        Assert.assertTrue(page().isLicenseDropdownVisible(), "Machine License Type dropdown not visible");
    }

    @And("IoT Device Type dropdown should be visible")
    public void iotDeviceTypeDropdownShouldBeVisible() {
        Assert.assertTrue(page().isIotDropdownVisible(), "IoT Device Type dropdown not visible");
    }

    @And("Add Shift section should be visible")
    public void addShiftSectionShouldBeVisible() {
        Assert.assertTrue(page().isAddShiftSectionVisible(), "Add Shift section not visible");
    }

    @And("Submit button should be visible in Add New Machine screen")
    public void submitButtonShouldBeVisibleInAddNewMachineScreen() {
        Assert.assertTrue(page().isSubmitVisible(), "Submit button not visible in Add New Machine screen");
    }

    // ═══════════════════════════════════════════════════════
    //  FIELD INPUT
    // ═══════════════════════════════════════════════════════

    private void typeName(String value) {
        lastTypedName = value;
        rememberName(value.trim());
        page().enterMachineName(value);
    }

    @When("User enters Machine Name")
    public void userEntersMachineName() {
        typeName(DataGenerator.randomMachineName());
    }

    @When("User enters valid Machine Name")
    public void userEntersValidMachineName() {
        userEntersMachineName();
    }

    @When("User enters Location")
    public void userEntersLocation() {
        lastTypedLocation = "Test Location";
        page().enterLocation(lastTypedLocation);
    }

    @When("User enters Machine Code")
    public void userEntersMachineCode() {
        lastTypedCode = DataGenerator.randomMachineCode();
        page().enterMachineCode(lastTypedCode);
    }

    @When("User leaves Machine Name empty")
    public void userLeavesMachineNameEmpty() {
        page().clearMachineNameField();
    }

    @When("User enters maximum length Machine Name")
    public void userEntersMaximumLengthMachineName() {
        typeName("Machine_" + "A".repeat(60));
    }

    @When("User enters special characters in Machine Name field")
    public void userEntersSpecialCharactersInMachineNameField() {
        typeName("Mch_@#$%&*()_+");
    }

    @When("User enters numeric Machine Name")
    public void userEntersNumericMachineName() {
        typeName("1234567890");
    }

    @When("User enters single character Machine Name")
    public void userEntersSingleCharacterMachineName() {
        typeName("M");
    }

    @When("User enters Machine Name with leading and trailing spaces")
    public void userEntersMachineNameWithLeadingAndTrailingSpaces() {
        typeName("  " + DataGenerator.randomMachineName() + "  ");
    }

    @When("User enters only spaces in Machine Name field")
    public void userEntersOnlySpacesInMachineNameField() {
        lastTypedName = "     ";
        page().enterMachineName(lastTypedName);
    }

    // ── STRICT field-value assertions ──

    @Then("Machine Name field should retain the entered value")
    public void machineNameFieldShouldRetainTheEnteredValue() {
        Assert.assertTrue(page().fieldRetains(page().getMachineNameValue(), lastTypedName),
                "Machine Name did not retain the entered value. Shown: '" + page().getMachineNameValue()
                        + "', typed: '" + lastTypedName + "'");
    }

    @Then("Location field should retain the entered value")
    public void locationFieldShouldRetainTheEnteredValue() {
        Assert.assertTrue(page().fieldRetains(page().getLocationValue(), lastTypedLocation),
                "Location did not retain the entered value. Shown: '" + page().getLocationValue()
                        + "', typed: '" + lastTypedLocation + "'");
    }

    @Then("Machine Code field should retain the entered value")
    public void machineCodeFieldShouldRetainTheEnteredValue() {
        Assert.assertTrue(page().fieldRetains(page().getMachineCodeValue(), lastTypedCode),
                "Machine Code did not retain the entered value. Shown: '" + page().getMachineCodeValue()
                        + "', typed: '" + lastTypedCode + "'");
    }

    // ═══════════════════════════════════════════════════════
    //  LICENSE TYPE  (Production / Monitor / Maintenance)
    // ═══════════════════════════════════════════════════════

    @When("User opens Machine License Type dropdown")
    public void userOpensMachineLicenseTypeDropdown() {
        page().openLicenseDropdown();
    }

    @Then("License Type options should be displayed")
    public void licenseTypeOptionsShouldBeDisplayed() {
        for (String license : new String[] {"Production", "Monitor", "Maintenance"}) {
            Assert.assertTrue(page().isDropdownOptionVisible(license),
                    "Add New Machine > Machine License Type: the open list shows no \"" + license
                    + "\" option. On screen: " + page().visibleMessages());
        }
    }

    @When("User selects {string} license type")
    public void userSelectsLicenseType(String value) {
        page().selectLicenseType(value);
    }

    @Then("{string} license type should be selected")
    public void licenseTypeShouldBeSelected(String value) {
        Assert.assertTrue(page().isLicenseSelected(value),
                "License type '" + value + "' not reflected as selected");
    }

    @When("User dismisses the dropdown menu")
    public void userDismissesTheDropdownMenu() {
        page().dismissPopupMenu();
    }

    // ── Optional dropdowns: Machine Brand / Machine Type / IoT Device Type ──

    @When("User selects Machine Brand")
    public void userSelectsMachineBrand() {
        page().selectMachineBrand();
    }

    @Then("Machine Brand should be selected")
    public void machineBrandShouldBeSelected() {
        Assert.assertTrue(page().isBrandSelected(), "Machine Brand was not selected");
    }

    @When("User selects Machine Type")
    public void userSelectsMachineType() {
        page().selectMachineType();
    }

    @Then("Machine Type should be selected")
    public void machineTypeShouldBeSelected() {
        Assert.assertTrue(page().isTypeSelected(), "Machine Type was not selected");
    }

    @When("User selects IoT Device Type")
    public void userSelectsIoTDeviceType() {
        page().selectIotDeviceType();
    }

    @Then("IoT Device Type should be selected")
    public void iotDeviceTypeShouldBeSelected() {
        Assert.assertTrue(page().isIotSelected(), "IoT Device Type was not selected");
    }

    // ═══════════════════════════════════════════════════════
    //  ADD SHIFT  (Select Shifts bottom sheet — 2 to 4)
    // ═══════════════════════════════════════════════════════

    @When("User clicks Add Shift button")
    public void userClicksAddShiftButton() {
        page().clickAddShiftButton();
    }

    @Then("Select Shifts bottom sheet should be displayed")
    public void selectShiftsBottomSheetShouldBeDisplayed() {
        Assert.assertTrue(page().isSelectShiftsSheetDisplayed(), "Select Shifts bottom sheet not displayed");
    }

    @And("Select Shifts sheet should show shift options")
    public void selectShiftsSheetShouldShowShiftOptions() {
        Assert.assertTrue(page().getShiftRowCount() > 0, "No shift rows displayed in Select Shifts sheet");
    }

    @When("User selects {int} shifts")
    public void userSelectsShifts(int count) {
        page().selectShifts(count);
    }

    @Then("{int} shifts should be selected")
    public void shiftsShouldBeSelected(int count) {
        Assert.assertEquals(page().getSelectedShiftCount(), count, "Selected-shift count mismatch");
    }

    @When("User clicks Select All shifts")
    public void userClicksSelectAllShifts() {
        page().clickSelectAllShifts();
    }

    @Then("all available shifts should be selected")
    public void allAvailableShiftsShouldBeSelected() {
        int total = page().getShiftRowCount();
        int selected = page().getSelectedShiftCount();
        Assert.assertTrue(total > 0 && selected == total,
                "Select All did not select every shift. total=" + total + ", selected=" + selected);
    }

    @When("User submits the Select Shifts sheet")
    public void userSubmitsTheSelectShiftsSheet() {
        page().submitShiftSheet();
    }

    @When("User dismisses the Select Shifts sheet")
    public void userDismissesTheSelectShiftsSheet() {
        page().dismissShiftSheet();
    }

    @When("User deselects {int} shifts")
    public void userDeselectsShifts(int count) {
        page().selectShifts(count); // re-tapping the same rows toggles them off
    }

    @When("User searches {string} in shift sheet")
    public void userSearchesInShiftSheet(String text) {
        shiftSearchText = text;
        shiftRowsBeforeSearch = page().getShiftRowCount();
        page().searchShiftInSheet(text);
    }

    @Then("shift options should be filtered")
    public void shiftOptionsShouldBeFiltered() {
        java.util.List<String> labels = page().getShiftRowLabels();
        Assert.assertFalse(labels.isEmpty(),
                "Searching \"" + shiftSearchText + "\" left NO shift rows, so the filter cannot be "
                + "verified (" + shiftRowsBeforeSearch + " rows were listed before the search)");
        Assert.assertTrue(labels.size() <= shiftRowsBeforeSearch,
                "Searching \"" + shiftSearchText + "\" returned MORE rows (" + labels.size()
                + ") than the unfiltered sheet held (" + shiftRowsBeforeSearch + ")");
        for (String label : labels) {
            Assert.assertTrue(label.toLowerCase().contains(shiftSearchText.toLowerCase()),
                    "Shift row \"" + label.replace(System.lineSeparator(), " / ")
                    + "\" does not match the search \"" + shiftSearchText + "\" — the sheet is not filtered");
        }
    }

    // ═══════════════════════════════════════════════════════
    //  SUBMIT
    // ═══════════════════════════════════════════════════════

    @When("User clicks Submit button in Add New Machine screen")
    public void userClicksSubmitButtonInAddNewMachineScreen() {
        page().clickSubmitButton();
    }

    @When("User clicks Submit button multiple times quickly in Add New Machine screen")
    public void userClicksSubmitButtonMultipleTimesQuicklyInAddNewMachineScreen() {
        page().clickSubmitButtonMultipleTimes();
    }

    // ═══════════════════════════════════════════════════════
    //  OUTCOMES / VALIDATION
    // ═══════════════════════════════════════════════════════

    @Then("Machine should be created successfully")
    public void machineShouldBeCreatedSuccessfully() {
        Assert.assertTrue(page().waitForReturnToList(20) || page().isToastDisplayed("success"),
                "Machine was not created — did not return to the Machines list screen."
                        + " Machine Name holds \"" + page().getMachineNameValue() + "\"."
                        + " On screen: " + page().visibleMessages());
    }

    @And("newly created Machine should be visible in Machines list screen")
    public void newlyCreatedMachineShouldBeVisibleInMachinesListScreen() {
        String name = storedName();
        Assert.assertNotNull(name,
                "No Machine name was captured during creation, so \"is it in the list?\" cannot be "
                + "answered — the check must fail rather than pass vacuously");
        Assert.assertTrue(page().isRecordVisibleInList(name),
                "Newly created Machine not visible in list: " + name);
    }

    @Then("Machine Name required error should be displayed")
    public void machineNameRequiredErrorShouldBeDisplayed() {
        Assert.assertTrue(page().isMachineNameRequiredErrorDisplayed(),
                "Machine Name required error not displayed when submitting without a name");
    }

    @Then("Machine License Type required error should be displayed")
    public void machineLicenseTypeRequiredErrorShouldBeDisplayed() {
        Assert.assertTrue(page().isFieldRequiredErrorDisplayed(),
                "Required error not displayed when submitting without a License Type");
    }

    @Then("Add Shift required error should be displayed")
    public void addShiftRequiredErrorShouldBeDisplayed() {
        Assert.assertTrue(page().isFieldRequiredErrorDisplayed(),
                "Required error not displayed when submitting without any shift");
    }

    @Then("system should handle the input safely")
    public void systemShouldHandleTheInputSafely() {
        // The scenario is "Rapid multiple Submit clicks should prevent duplicate Machine creation",
        // so the thing to prove is that the burst produced ONE record — not merely that the app is
        // on one of its two possible screens, which cannot fail short of a crash.
        String name = storedName();
        Assert.assertNotNull(name, "No Machine name in context — cannot check for a duplicate");
        Assert.assertTrue(page().waitForReturnToList(20),
                "Add New Machine screen never closed after the rapid Submit burst, so the machine "
                + "was not saved at all");
        int rows = page().searchAndCountRecords(name, 12);
        Assert.assertEquals(rows, 1, rows == 0
                ? "After the rapid Submit burst there is NO record named \"" + name + "\" — the form "
                  + "closed but nothing was saved"
                : "Rapid Submit created " + rows + " records named \"" + name + "\" — exactly one expected");
    }

    @Then("Machine should not be created")
    public void machineShouldNotBeCreated() {
        Assert.assertTrue(page().isStillOnAddScreen(),
                "Machine appears to have been created — still expected on the Add New Machine screen");
    }

    @Then("Machine should remain on Add New Machine screen")
    public void machineShouldRemainOnAddNewMachineScreen() {
        Assert.assertTrue(page().isStillOnAddScreen(),
                "Add New Machine screen was dismissed unexpectedly");
    }

    // ═══════════════════════════════════════════════════════
    //  BACK / CANCEL  (Confirmation Alert when data is present)
    // ═══════════════════════════════════════════════════════

    @When("User clicks back arrow in Add New Machine screen")
    public void userClicksBackArrowInAddNewMachineScreen() {
        page().clickBackArrow();
    }

    @When("User clicks on {string} button on the confirmation popup")
    public void userClicksOnButtonOnTheConfirmationPopup(String label) {
        page().clickConfirmationButton(label);
    }

    @Then("screen should be closed without saving Machine data")
    public void screenShouldBeClosedWithoutSavingMachineData() {
        Assert.assertTrue(page().waitForReturnToList(12),
                "Add New Machine screen did not close after discarding data");
    }

    @Then("no Confirmation Alert should be raised by the machine form")
    public void noConfirmationAlertShouldBeRaisedByTheMachineForm() {
        Assert.assertFalse(page().confirmationAlertAppearsWithin(2), "Add New Machine: leaving the form with nothing entered"
                + " should not ask to confirm, but a Confirmation Alert appeared. On screen: " + page().visibleMessages());
    }

    @Then("Machine should be navigate into {string} list")
    public void machineShouldBeNavigateIntoList(String listName) {
        // Leaving a form with data raises a "Confirmation Alert" (qa.61: an EMPTY Add form leaves without one),
        // so dismiss a lingering one before verifying the list. Scenarios that test the alert
        // explicitly click "Yes, Exit" earlier, so nothing remains for them to dismiss here.
        if (page().isConfirmationAlertPresent()) page().clickConfirmationButton("Yes, Exit");
        page().ensureModuleListReady();
        Assert.assertTrue(page().isAddButtonVisible(),
                "Not on the " + listName + " list screen (Add control missing)");
    }

    // ═══════════════════════════════════════════════════════
    //  SHIFTS — NON-OVERLAPPING ADD / FORM CHIP COUNT / DELETE / OVERLAP
    // ═══════════════════════════════════════════════════════

    @When("User adds {int} non-overlapping shifts")
    public void userAddsNonOverlappingShifts(int count) {
        page().addNonOverlappingShifts(count);
    }

    @Then("shift count in form should be {int}")
    public void shiftCountInFormShouldBe(int expected) {
        Assert.assertEquals(page().getShiftChipCount(), expected,
                "Unexpected number of shift chips on the Add New Machine form");
    }

    @When("User deletes one shift from the form")
    public void userDeletesOneShiftFromForm() {
        page().deleteOneShiftFromForm();
    }

    @Then("shift overlap alert should be displayed")
    public void shiftOverlapAlertShouldBeDisplayed() {
        Assert.assertTrue(page().isShiftOverlapAlertDisplayed(),
                "Expected the 'Selected shifts overlap' alert");
    }

    @When("User tries to select {int} shifts in the sheet")
    public void userTriesToSelectShiftsInTheSheet(int n) {
        page().selectShiftsForValidation(n);
    }

    @Then("invalid shift selection alert should be displayed")
    public void invalidShiftSelectionAlertShouldBeDisplayed() {
        Assert.assertTrue(page().isInvalidShiftSelectionAlertDisplayed(),
                "Expected the 'Please select between 2 and 4 shifts' alert");
    }

    // ═══════════════════════════════════════════════════════
    //  GENERIC FIELD VISIBILITY / TOGGLES / ENABLED-STATE
    // ═══════════════════════════════════════════════════════

    @Then("{string} should be visible on the form")
    public void shouldBeVisibleOnTheForm(String label) {
        Assert.assertTrue(page().isFormFieldVisible(label), "\"" + label + "\" is not visible on the form");
    }

    @Then("{string} should not be visible on the form")
    public void shouldNotBeVisibleOnTheForm(String label) {
        Assert.assertTrue(page().isFormFieldAbsent(label), "\"" + label + "\" is unexpectedly visible on the form");
    }

    @When("User toggles {string}")
    public void userTogglesSetting(String label) {
        page().toggleFormSetting(label);
    }

    /**
     * Works for both kinds of control: a number picker reports its own usability, while a switch
     * has to be read through whatever it governs, because no switch on this form publishes a
     * state of its own.
     */
    @Then("{string} should be enabled")
    public void shouldBeEnabled(String label) {
        boolean on = page().isSwitchStateReadable(label)
                ? page().isFormSettingOn(label)
                : page().isFormControlEnabled(label);
        Assert.assertTrue(on, "\"" + label + "\" is not enabled");
    }

    @Then("{string} should be disabled")
    public void shouldBeDisabled(String label) {
        boolean on = page().isSwitchStateReadable(label)
                ? page().isFormSettingOn(label)
                : page().isFormControlEnabled(label);
        Assert.assertFalse(on, "\"" + label + "\" is unexpectedly enabled");
    }

    // ═══════════════════════════════════════════════════════
    //  SETTING SWITCHES — DRIVEN TO A STATE, NEVER BLIND-FLIPPED
    // ═══════════════════════════════════════════════════════

    @When("User enables {string}")
    public void userEnablesSetting(String label) {
        page().setFormSetting(label, true);
    }

    @When("User disables {string}")
    public void userDisablesSetting(String label) {
        page().setFormSetting(label, false);
    }

    @Then("{string} section should be visible on the form")
    public void sectionShouldBeVisible(String section) {
        Assert.assertTrue(page().isSectionVisible(section),
                "The \"" + section + "\" section is not on the Add New Machine form");
    }

    /** Sweeps the whole form once; each table row is one caption that must be nowhere on it. */
    @Then("no caption on the whole form should be one of:")
    public void noCaptionOnTheWholeFormShouldBe(io.cucumber.datatable.DataTable removed) {
        java.util.Set<String> captions = page().captionsOnWholeForm();
        // The sweep must have covered the form, or an absent caption proves nothing.
        Assert.assertTrue(captions.contains("Machine Name") && captions.contains("Machine Offline Timeout (Days)"),
                "The sweep did not cover the whole form, top to bottom. It saw: " + captions);
        java.util.List<String> stillThere = new java.util.ArrayList<>();
        for (String caption : removed.asList()) {
            if (captions.contains(caption)) stillThere.add(caption);
        }
        Assert.assertTrue(stillThere.isEmpty(), "Still on the form: " + stillThere + ". The form showed: " + captions);
    }

    @Then("{string} value should be {int}")
    public void numberFieldValueShouldBe(String label, int expected) {
        Assert.assertEquals(page().getNumberFieldValue(label), expected,
                "\"" + label + "\" does not hold the selected value");
    }

    @Then("{string} duration should be {int} hour {int} minute {int} second")
    public void durationShouldBe(String label, int hours, int minutes, int seconds) {
        int expected = hours * 3600 + minutes * 60 + seconds;
        int actual = page().getDurationSeconds(label);
        Assert.assertEquals(actual, expected,
                "\"" + label + "\" reads \"" + page().getDurationText(label)
                        + "\" instead of " + hours + "h " + minutes + "m " + seconds + "s");
    }

    @When("User enters maximum length Machine Code")
    public void userEntersMaximumLengthMachineCode() {
        // Remember what was typed: the retain check compares against this, and leaving it unset
        // made the assertion measure the code from an earlier step instead.
        lastTypedCode = page().enterMaxLengthMachineCode();
    }

    @When("User sets {string} to {int}")
    public void userSetsNumberField(String label, int value) {
        page().setNumberField(label, value);
    }

    // ═══════════════════════════════════════════════════════
    //  ENABLE AUTHORIZATION -> DOWNTIME (Days) 1-30
    // ═══════════════════════════════════════════════════════

    @When("User enters {int} in Downtime Days field")
    public void userEntersInDowntimeDaysField(int value) {
        page().enterDowntimeDays(value);
    }

    @When("User enters more digits than Downtime Days allows")
    public void userEntersMoreDigitsThanDowntimeAllows() {
        downtimeAfterOverlongEntry = page().enterOverlongDowntimeDays();
    }

    /** What the Downtime field kept after being given more digits than it allows. */
    private String downtimeAfterOverlongEntry;

    @Then("Downtime Days field should keep only the digits it allows")
    public void downtimeDaysFieldShouldKeepOnlyTheDigitsItAllows() {
        Assert.assertNotNull(downtimeAfterOverlongEntry,
                "No Downtime value was captured — the overlong-entry step did not run");
        Assert.assertEquals(downtimeAfterOverlongEntry.length(), page().downtimeMaxDigits(),
                "Downtime (Days) should cap at " + page().downtimeMaxDigits()
                        + " digits but holds \"" + downtimeAfterOverlongEntry + "\"");
    }

    @Then("Downtime range alert should be displayed")
    public void downtimeRangeAlertShouldBeDisplayed() {
        Assert.assertTrue(page().isDowntimeAlertDisplayed(),
                "Expected the Downtime 'between 1 and 30' range alert");
    }

    // ═══════════════════════════════════════════════════════
    //  DURATION PICKERS (Timeout / Idle Timeout)
    // ═══════════════════════════════════════════════════════

    @When("User opens {string} duration picker")
    public void userOpensDurationPicker(String label) {
        page().openDurationField(label);
    }

    @When("User sets {string} duration to {int} hour {int} minute {int} second")
    public void userSetsDuration(String label, int h, int m, int s) {
        page().setDurationField(label, h, m, s);
    }

    // "Select Duration popup should be displayed/closed" and "User saves the Select Duration popup"
    // are defined once in MachineProductSetupTypeSubscriptionSteps (same glue package) — reused here.

    @When("User closes the Select Duration popup")
    public void userClosesTheSelectDurationPopup() {
        page().closeSelectDurationPopup();
    }

    // ═══════════════════════════════════════════════════════
    //  HMI LOGIN TYPE (No Login / Password / QR Code)
    // ═══════════════════════════════════════════════════════

    @When("User opens HMI Login Type dropdown")
    public void userOpensHmiLoginTypeDropdown() {
        page().openLoginTypeDropdown();
    }

    @Then("HMI Login Type options should be displayed")
    public void hmiLoginTypeOptionsShouldBeDisplayed() {
        Assert.assertTrue(page().isLoginTypeOptionsDisplayed(), "HMI Login Type options not displayed");
    }

    @When("User selects {string} HMI Login Type")
    public void userSelectsHmiLoginType(String option) {
        page().selectLoginType(option);
    }

    @Then("HMI Login Type should show {string}")
    public void hmiLoginTypeShouldShow(String option) {
        Assert.assertTrue(page().isLoginTypeSelected(option),
                "HMI Login Type does not show \"" + option + "\"");
    }

    // ═══════════════════════════════════════════════════════
    //  MONITOR — OPERATOR & DEFAULT REASON
    // ═══════════════════════════════════════════════════════

    @When("User opens the Operator dropdown")
    public void userOpensTheOperatorDropdown() {
        page().openOperatorDropdown();
    }

    @Then("Select Operator bottom sheet should be displayed")
    public void selectOperatorBottomSheetShouldBeDisplayed() {
        Assert.assertTrue(page().isSelectOperatorSheetDisplayed(), "Select Operator bottom sheet not displayed");
    }

    @When("User selects the first Operator from the sheet")
    public void userSelectsTheFirstOperatorFromTheSheet() {
        page().selectFirstOperator();
    }

    @When("User selects default Operator")
    public void userSelectsDefaultOperator() {
        page().selectDefaultOperator();
    }

    @Then("default Operator should be selected")
    public void defaultOperatorShouldBeSelected() {
        Assert.assertTrue(page().isDefaultOperatorSelected(), "Default Operator was not selected");
    }

    @When("User selects default Reason")
    public void userSelectsDefaultReason() {
        page().selectDefaultReason();
    }

    @Then("default Reason should be selected")
    public void defaultReasonShouldBeSelected() {
        Assert.assertTrue(page().isDefaultReasonSelected(), "Default Reason was not selected");
    }
}
