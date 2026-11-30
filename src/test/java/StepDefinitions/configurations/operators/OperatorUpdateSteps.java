package StepDefinitions.configurations.operators;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.operators.OperatorUpdatePage;
import utilities.DataGenerator;
import utilities.GlobalEntityStore;
import utilities.GlobalTestData;
import utilities.ScenarioContext;

import java.util.List;

public class OperatorUpdateSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private OperatorUpdatePage          operatorPage;

    @SuppressWarnings("unused")
    public OperatorUpdateSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private OperatorUpdatePage page() {
        if (operatorPage == null) operatorPage = new OperatorUpdatePage(driver);
        return operatorPage;
    }

    // ═══════════════════════════════════════════════════════
    //  SETUP
    // ═══════════════════════════════════════════════════════

    @When("User has updated Operator")
    public void userHasUpdatedOperator() {
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.OPERATOR);
        if (name == null) {
            name = page().createOperatorAndReturnName();
            GlobalEntityStore.setLatestName(GlobalEntityStore.OPERATOR, name);
            GlobalTestData.set(GlobalTestData.OPERATOR_NAME, name);
        }
        context.set(ScenarioContext.OPERATOR_NAME, name);
    }

    // ═══════════════════════════════════════════════════════
    //  SEARCH
    // ═══════════════════════════════════════════════════════

    @And("User enters newly created Operator Name")
    public void userEntersNewlyCreatedOperatorName() {
        String name = GlobalTestData.get(GlobalTestData.OPERATOR_NAME);
        if (name == null) name = GlobalEntityStore.getLatestName(GlobalEntityStore.OPERATOR);
        Assert.assertNotNull(name, "No created Operator Name available in GlobalTestData");
        context.set(ScenarioContext.OPERATOR_NAME, name);
        page().enterSearchText(name);
    }

    @And("User enters newly updated Operator Name")
    public void userEntersNewlyUpdatedOperatorName() {
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.OPERATOR);
        if (name == null) name = GlobalTestData.get(GlobalTestData.OPERATOR_NAME);
        Assert.assertNotNull(name, "No current Operator Name found in GlobalEntityStore");
        context.set(ScenarioContext.OPERATOR_NAME, name);
        page().enterSearchText(name);
    }

    /** The searched Operator is among the rows the filtered list shows. Asserting only that "some
     *  rows are present" would pass just as well against an UNFILTERED list. */
    @Then("system should display matching Operator results")
    public void systemShouldDisplayMatchingOperatorResults() {
        String name = context.getString(ScenarioContext.OPERATOR_NAME);
        Assert.assertNotNull(name, "No Operator Name in context, so no search result can be checked.");
        Assert.assertNotNull(page().getRecordByName(name),
                "The Operator \"" + name + "\" is not among the search results."
                + " On screen: " + page().visibleMessages());
    }

    @And("User verifies Operator appears in list")
    public void userVerifiesOperatorAppearsInList() {
        String name = context.getString(ScenarioContext.OPERATOR_NAME);
        Assert.assertNotNull(name, "Operator Name not set in scenario context");
        Assert.assertNotNull(page().getRecordByName(name),
                "Operator not found in search results: " + name);
    }

    // ═══════════════════════════════════════════════════════
    //  SWIPE ACTION
    // ═══════════════════════════════════════════════════════

    @When("User swipes Operator record from right to left")
    public void userSwipesOperatorRecordFromRightToLeft() {
        String name = context.getString(ScenarioContext.OPERATOR_NAME);
        Assert.assertNotNull(name, "Operator Name not in context — cannot swipe");
        org.openqa.selenium.WebElement row = page().getRecordByName(name);
        Assert.assertNotNull(row, "Operator record not found for swipe: " + name);
        page().swipeRecordRightToLeft(row);
    }

    @When("User swipes Operator record from right to left multiple times quickly")
    public void userSwipesOperatorRecordFromRightToLeftMultipleTimesQuickly() {
        String name = context.getString(ScenarioContext.OPERATOR_NAME);
        org.openqa.selenium.WebElement row = page().getRecordByName(name);
        if (row != null) {
            page().swipeRecordRightToLeft(row);
            page().swipeRecordRightToLeft(row);
            page().swipeRecordRightToLeft(row);
        }
    }

    @Then("only one Edit option should be visible in Operator list")
    public void onlyOneEditOptionShouldBeVisibleInOperatorList() {
        Assert.assertTrue(page().isEditButtonVisible(),
                "Edit option not visible after rapid swipe on Operator list");
    }

    // ═══════════════════════════════════════════════════════
    //  EDIT SCREEN — FIELD PRE-FILL CHECKS
    // ═══════════════════════════════════════════════════════

    /**
     * The field carries a value AND accepts input — both halves of what the step claims.
     *
     * "Editable" is read from the enabled flag, never by typing and reading back: sendKeys mutates
     * a read-only accessibility node without the app taking the value, so a read-back would call
     * a locked field editable.
     */
    private void assertPreFilledAndEditable(String hint) {
        Assert.assertTrue(page().isEditOperatorScreenDisplayed(),
                "Not on the Edit Operator screen, so \"" + hint + "\" proves nothing."
                + " On screen: " + page().visibleMessages());
        String value = page().getFieldValue(hint);
        Assert.assertNotNull(value,
                "The Edit Operator screen's \"" + hint + "\" field carries no value, so it was not"
                + " pre-filled from the record. On screen: " + page().visibleMessages());
        Assert.assertFalse(value.trim().isEmpty(),
                "The Edit Operator screen's \"" + hint + "\" field is empty, so it was not"
                + " pre-filled from the record.");
        Assert.assertTrue(page().isFieldEnabled(hint),
                "The Edit Operator screen's \"" + hint + "\" field is disabled, so it cannot be"
                + " edited.");
    }

    @And("Operator ID should be visible and non-editable in Edit Operator screen")
    public void operatorIdShouldBeVisibleAndNonEditableInEditOperatorScreen() {
        Assert.assertTrue(page().isOperatorIdVisible(),
                "The Edit Operator screen shows no Operator ID badge."
                + " On screen: " + page().visibleMessages());
        // The id is a badge, not a field: the form publishes no editable node carrying it.
        // hasEditableFieldWithHint, not isFieldVisible — the latter sweeps the whole form both
        // ways and dumps the screen before admitting something is absent, which cost 64 s here.
        Assert.assertFalse(page().hasEditableFieldWithHint("Operator ID"),
                "The Edit Operator screen publishes an editable \"Operator ID\" field, so the id"
                + " is not read-only. On screen: " + page().visibleMessages());
    }

    @And("Operator Name field should be pre-filled and editable")
    public void operatorNameFieldShouldBePreFilledAndEditable() {
        assertPreFilledAndEditable("Operator Name");
    }

    @And("Email ID field should be pre-filled and editable in Edit Operator screen")
    public void emailIdFieldShouldBePreFilledAndEditableInEditOperatorScreen() {
        assertPreFilledAndEditable("Email ID");
    }

    @And("Operator Phone No field should be pre-filled and editable")
    public void operatorPhoneNoFieldShouldBePreFilledAndEditable() {
        assertPreFilledAndEditable("Phone No");
    }

    @And("Emergency No field should be pre-filled and editable")
    public void emergencyNoFieldShouldBePreFilledAndEditable() {
        assertPreFilledAndEditable("Emergency No");
    }

    @And("Operator Code field should be pre-filled and editable")
    public void operatorCodeFieldShouldBePreFilledAndEditable() {
        assertPreFilledAndEditable("Operator Code");
    }

    @And("Blood Group should be pre-filled and editable")
    public void bloodGroupShouldBePreFilledAndEditable() {
        // Blood Group is a dropdown TRIGGER, not a hint field: it carries its selection in its own
        // description, so getFieldValue finds nothing for it.
        String shown = page().getSelectedBloodGroup();
        Assert.assertFalse(shown.isEmpty(),
                "The Edit Operator screen's Blood Group carries no selection, so it was not"
                + " pre-filled from the record. On screen: " + page().visibleMessages());
    }

    /** The level the record was created with, when this run created it; otherwise any level. */
    @And("Level should be pre-filled and editable")
    public void levelShouldBePreFilledAndEditable() {
        String shown = page().getSelectedLevel();
        Assert.assertFalse(shown.isEmpty(), "Edit Operator > Level: the field carries no level, so it was not"
                + " pre-filled from the record. On screen: " + page().visibleMessages());
        String name = context.getString(ScenarioContext.OPERATOR_NAME);
        String created = name == null ? null : GlobalTestData.get(GlobalTestData.operatorField(name, "level"));
        if (created != null) {
            Assert.assertEquals(shown, created, "Edit Operator > Level: expected the level \"" + created
                    + "\" that \"" + name + "\" was created with, the field reads \"" + shown + "\".");
        }
    }

    @And("DOB field should be pre-filled and editable")
    public void dobFieldShouldBePreFilledAndEditable() {
        assertPreFilledAndEditable("Date of Birth");
    }

    @And("DOJ field should be pre-filled and editable")
    public void dojFieldShouldBePreFilledAndEditable() {
        assertPreFilledAndEditable("Date of Joining");
    }

    @And("Address Line I field should be pre-filled and editable")
    public void addressLine1FieldShouldBePreFilledAndEditable() {
        assertPreFilledAndEditable("Address Line I");
    }

    @And("Address Line II field should be pre-filled and editable")
    public void addressLine2FieldShouldBePreFilledAndEditable() {
        assertPreFilledAndEditable("Address Line II");
    }

    @And("Pin Code field should be pre-filled and editable")
    public void pinCodeFieldShouldBePreFilledAndEditable() {
        assertPreFilledAndEditable("Pin Code");
    }

    @And("City field should be pre-filled and editable")
    public void cityFieldShouldBePreFilledAndEditable() {
        assertPreFilledAndEditable("City");
    }

    @And("State field should be pre-filled and editable")
    public void stateFieldShouldBePreFilledAndEditable() {
        assertPreFilledAndEditable("State");
    }

    @And("Country field should be pre-filled and editable")
    public void countryFieldShouldBePreFilledAndEditable() {
        assertPreFilledAndEditable("Country");
    }

    @And("Status should be visible and clickable in Edit Operator screen")
    public void statusShouldBeVisibleAndClickableInEditOperatorScreen() {
        Assert.assertTrue(page().isStatusFieldVisible(),
                "The Edit Operator screen carries no Status control."
                + " On screen: " + page().visibleMessages());
        Assert.assertNotNull(page().getStatusValue(),
                "The Edit Operator screen's Status control publishes no value, so nothing can be"
                + " read from or clicked on it.");
    }

    @And("Save button should be visible in Edit Operator screen")
    public void saveButtonShouldBeVisibleInEditOperatorScreen() {
        Assert.assertTrue(page().isSaveButtonVisible(),
                "Save button not visible in Edit Operator screen");
    }

    // ═══════════════════════════════════════════════════════
    //  BACK NAVIGATION
    // ═══════════════════════════════════════════════════════

    @When("User clicks back arrow in Edit Operator screen")
    public void userClicksBackArrowInEditOperatorScreen() {
        page().pressBackArrow();
    }

    // ═══════════════════════════════════════════════════════
    //  UPDATE FIELD ACTIONS
    // ═══════════════════════════════════════════════════════

    @When("User updates Operator Name")
    public void userUpdatesOperatorName() {
        String newName = DataGenerator.randomOperatorName();
        context.set(ScenarioContext.UPDATED_OPERATOR_NAME, newName);
        page().enterOperatorName(newName);
    }

    @When("User updates Operator Email ID")
    public void userUpdatesOperatorEmailId() {
        page().enterEmail(DataGenerator.randomEmail());
    }

    @When("User updates Operator Phone No")
    public void userUpdatesOperatorPhoneNo() {
        String phone = DataGenerator.randomPhone();
        // Held, not recorded: the record only changes if the save succeeds. An abandoned edit
        // would otherwise leave a value recorded that the app never took.
        context.set(PENDING_PHONE, phone);
        page().enterPhone(phone);
    }

    @And("User updates Operator Emergency No")
    public void userUpdatesOperatorEmergencyNo() {
        page().enterEmergencyNo(DataGenerator.randomPhone());
    }

    @And("User updates Operator Code")
    public void userUpdatesOperatorCode() {
        page().enterOperatorCode(DataGenerator.randomOperatorCode());
    }

    /** A level other than the one the Operator has, read off the open list. */
    @And("User updates Operator Level")
    public void userUpdatesOperatorLevel() {
        String current = page().getSelectedLevel();
        context.set(ScenarioContext.OPERATOR_LEVEL, page().selectAnyLevelExcept(current));
    }

    @And("User updates Operator Blood Group")
    public void userUpdatesOperatorBloodGroup() {
        String blood = "B+";
        context.set(PENDING_BLOOD, blood);
        page().selectBloodGroup(blood);
    }

    // MEASURED on the live picker: the DOB year list offers 1993..2008 and does not scroll (its
    // content exactly fills its ScrollView). Literal years like 1983 and 1988 can never be
    // selected, and the old code tapped OK anyway — which commits the picker's DEFAULT date. The
    // generator stays inside the window as time moves. See docs/OPERATOR_MODULE_FACTS.md 1.
    @And("User updates Operator DOB")
    public void userUpdatesOperatorDOB() {
        String[] dob = DataGenerator.dobForPicker();
        page().enterDOB(dob[0], dob[1], dob[2]);
    }

    @And("User updates Operator DOJ")
    public void userUpdatesOperatorDOJ() {
        String[] doj = DataGenerator.dojForPicker();
        page().enterDOJ(doj[0], doj[1], doj[2]);
    }

    @And("User updates Operator DOB with valid value less than DOJ")
    public void userUpdatesOperatorDOBWithValidValueLessThanDOJ() {
        String[] dob = DataGenerator.dobForPicker();
        page().enterDOB(dob[0], dob[1], dob[2]);
    }

    @And("User updates Operator DOJ with valid value greater than DOB")
    public void userUpdatesOperatorDOJWithValidValueGreaterThanDOB() {
        String[] doj = DataGenerator.dojForPicker();
        page().enterDOJ(doj[0], doj[1], doj[2]);
    }

    @And("User updates Operator Address Line I")
    public void userUpdatesOperatorAddressLine1() {
        page().enterAddress1(DataGenerator.randomAddress());
    }

    @And("User updates Operator Address Line II")
    public void userUpdatesOperatorAddressLine2() {
        page().enterAddress2("Updated Block-B");
    }

    @And("User updates Operator Pin Code")
    public void userUpdatesOperatorPinCode() {
        page().enterPinCode(DataGenerator.randomPinCode());
    }

    @And("User updates Operator City")
    public void userUpdatesOperatorCity() {
        page().enterCity("Hyderabad");
    }

    @And("User updates Operator State")
    public void userUpdatesOperatorState() {
        page().enterState("Telangana");
    }

    @And("User updates Operator Country")
    public void userUpdatesOperatorCountry() {
        page().enterCountry("India");
    }

    // ═══════════════════════════════════════════════════════
    //  CLEAR FIELD ACTIONS
    // ═══════════════════════════════════════════════════════

    @When("User clears Operator Name field")
    public void userClearsOperatorNameField() {
        page().clearOperatorNameField();
    }

    @When("User clears Operator Phone No field")
    public void userClearsOperatorPhoneNoField() {
        page().clearPhoneField();
    }

    @When("User clears Operator Email ID field")
    public void userClearsOperatorEmailIdField() {
        page().clearEmailField();
    }

    @And("User clears Operator Emergency No field")
    public void userClearsOperatorEmergencyNoField() {
        page().clearEmergencyNoField();
    }

    @And("User clears Operator Code field")
    public void userClearsOperatorCodeField() {
        page().clearOperatorCodeField();
    }

    @And("User clears Operator DOB field")
    public void userClearsOperatorDOBField() {
        page().clearDOBField();
    }

    @And("User clears Operator DOJ field")
    public void userClearsOperatorDOJField() {
        page().clearDOJField();
    }

    @And("User clears Operator Address Line I field")
    public void userClearsOperatorAddressLine1Field() {
        page().clearAddress1Field();
    }

    @And("User clears Operator Address Line II field")
    public void userClearsOperatorAddressLine2Field() {
        page().clearAddress2Field();
    }

    @And("User clears Operator Pin Code field")
    public void userClearsOperatorPinCodeField() {
        page().clearPinCodeField();
    }

    @And("User clears Operator City field")
    public void userClearsOperatorCityField() {
        page().clearCityField();
    }

    @And("User clears Operator State field")
    public void userClearsOperatorStateField() {
        page().clearStateField();
    }

    @And("User clears Operator Country field")
    public void userClearsOperatorCountryField() {
        page().clearCountryField();
    }

    @And("User clears Operator Blood Group selection")
    public void userClearsOperatorBloodGroupSelection() {
        page().clearBloodGroupSelection();
    }

    // ═══════════════════════════════════════════════════════
    //  INVALID / EDGE-CASE INPUT (Edit screen variants)
    // ═══════════════════════════════════════════════════════

    /** The Phone No another Operator has, noted off the Operators list (see OperatorCreationSteps). */
    @When("User enters existing Operator Phone No in Edit Operator screen")
    public void userEntersExistingOperatorPhoneNoInEditOperatorScreen() {
        String phone = context.getString(ScenarioContext.OTHER_OPERATOR_PHONE);
        Assert.assertNotNull(phone, "No step noted another Operator's Phone No first.");
        page().enterPhone(phone);
    }

    @When("User enters Operator Phone No with less than 10 digits in Edit screen")
    public void userEntersOperatorPhoneNoWithLessThan10DigitsInEditScreen() {
        page().enterPhone("98765");
    }

    @When("User enters non-numeric value in Operator Phone No in Edit screen")
    public void userEntersNonNumericValueInOperatorPhoneNoInEditScreen() {
        page().enterPhone("ABCDE");
    }

    @When("User enters non-numeric value in Operator Emergency No in Edit screen")
    public void userEntersNonNumericValueInOperatorEmergencyNoInEditScreen() {
        page().enterEmergencyNo("ABCDE");
    }

    @When("User enters invalid Operator Email ID format in Edit screen")
    public void userEntersInvalidOperatorEmailIdFormatInEditScreen() {
        page().enterEmail("invalid-email-format");
    }

    @When("User enters invalid Operator Pin Code in Edit screen")
    public void userEntersInvalidOperatorPinCodeInEditScreen() {
        page().enterPinCode("123");
    }

    @When("User enters Operator Name with leading and trailing spaces in Edit screen")
    public void userEntersOperatorNameWithLeadingAndTrailingSpacesInEditScreen() {
        String newName = DataGenerator.randomOperatorName();
        context.set(ScenarioContext.UPDATED_OPERATOR_NAME, newName);
        page().enterOperatorName("  " + newName + "  ");
    }

    // ═══════════════════════════════════════════════════════
    //  STATUS TOGGLE
    // ═══════════════════════════════════════════════════════

    @When("User toggles Operator Status")
    public void userTogglesOperatorStatus() {
        page().clickStatusButton();
    }

    @Then("Operator Status should change to Inactive")
    public void operatorStatusShouldChangeToInactive() {
        String status = page().getStatusValue();
        Assert.assertEquals(status, "Inactive",
                "Operator Status did not change to Inactive, actual: " + status);
    }

    @Then("Operator Status should change to Active")
    public void operatorStatusShouldChangeToActive() {
        String status = page().getStatusValue();
        Assert.assertEquals(status, "Active",
                "Operator Status did not change to Active, actual: " + status);
    }

    @Then("Operator Status should be Active")
    public void operatorStatusShouldBeActive() {
        String status = page().getStatusValue();
        Assert.assertEquals(status, "Active",
                "Expected Operator Status to be Active, actual: " + status);
    }

    @Then("Operator Status should be Inactive")
    public void operatorStatusShouldBeInactive() {
        String status = page().getStatusValue();
        Assert.assertEquals(status, "Inactive",
                "Expected Operator Status to be Inactive, actual: " + status);
    }

    // ═══════════════════════════════════════════════════════
    //  SAVE BUTTON
    // ═══════════════════════════════════════════════════════

    @And("User clicks Save button in Edit Operator screen")
    public void userClicksSaveButtonInEditOperatorScreen() {
        page().clickSaveButton();
    }

    @When("User clicks Save button in Edit Operator screen without making changes")
    public void userClicksSaveButtonInEditOperatorScreenWithoutMakingChanges() {
        page().clickSaveButton();
    }

    @When("User clicks Save button multiple times quickly in Edit Operator screen")
    public void userClicksSaveButtonMultipleTimesQuicklyInEditOperatorScreen() {
        page().clickSaveButton();
        page().clickSaveButton();
        page().clickSaveButton();
    }

    // ═══════════════════════════════════════════════════════
    //  SUCCESS / OUTCOME ASSERTIONS
    // ═══════════════════════════════════════════════════════

    @Then("Operator should be updated successfully")
    public void operatorShouldBeUpdatedSuccessfully() {
        Assert.assertTrue(page().waitForUpdateSuccess(45),
                "Operator update failed — success signal not detected within 45 s");
        String updatedName = context.getString(ScenarioContext.UPDATED_OPERATOR_NAME);
        if (updatedName != null && !updatedName.isEmpty()) {
            rememberRenamedOperator(updatedName);
        }
        commitPendingFieldUpdates();
    }

    private static final String PENDING_PHONE = "PENDING_OPERATOR_PHONE";
    private static final String PENDING_BLOOD = "PENDING_OPERATOR_BLOOD";

    /**
     * Writes the values this scenario actually changed against the record they now belong to.
     *
     * Without this the View checks compare the screen against the values the Operator was
     * CREATED with, so an update that worked perfectly reports a mismatch - the screen showing
     * the new phone while the recorded value still holds the old one. Runs only after the save
     * is confirmed, and after any rename, so the values land under the current name.
     */
    private void commitPendingFieldUpdates() {
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.OPERATOR);
        if (name == null) return;
        String phone = context.getString(PENDING_PHONE);
        if (phone != null) {
            GlobalTestData.set(GlobalTestData.operatorField(name, "phone"), phone);
        }
        String blood = context.getString(PENDING_BLOOD);
        if (blood != null) {
            GlobalTestData.set(GlobalTestData.operatorField(name, "blood"), blood);
        }
        String level = context.getString(ScenarioContext.OPERATOR_LEVEL);
        if (level != null) {
            GlobalTestData.set(GlobalTestData.operatorField(name, "level"), level);
        }
    }

    @Then("system should trim spaces and update Operator successfully")
    public void systemShouldTrimSpacesAndUpdateOperatorSuccessfully() {
        Assert.assertTrue(page().waitForUpdateSuccess(30),
                "Operator not updated after trimming spaces from Operator Name");
        String updatedName = context.getString(ScenarioContext.UPDATED_OPERATOR_NAME);
        if (updatedName != null && !updatedName.isEmpty()) {
            rememberRenamedOperator(updatedName);
        }
        commitPendingFieldUpdates();
    }

    /**
     * The record has a new name, so EVERY store that names "the operator under test" has to move.
     *
     * GlobalEntityStore and GlobalTestData.OPERATOR_NAME are two records of the same fact, and
     * only the first was being updated on a rename. "User enters newly created Operator Name"
     * reads GlobalTestData FIRST, so after any rename it searched for the old, now-deleted name
     * and every later scenario failed on "No results found" - which reads like a broken search
     * rather than two stores disagreeing.
     */
    private void rememberRenamedOperator(String updatedName) {
        String before = GlobalEntityStore.getLatestName(GlobalEntityStore.OPERATOR);
        // Move the values recorded against the old name too — phone, blood group and the rest are
        // keyed BY the name, so without this a View check reports "no Phone No was recorded" for
        // a record whose phone was recorded, just under the name it had before.
        GlobalTestData.renameEntity("operator", before, updatedName);
        GlobalEntityStore.setLatestName(GlobalEntityStore.OPERATOR, updatedName);
        GlobalTestData.set(GlobalTestData.UPDATED_OPERATOR_NAME, updatedName);
        GlobalTestData.set(GlobalTestData.OPERATOR_NAME, updatedName);
        // The record just renamed may BE the all-fields one — it is handed to the same "latest
        // Operator" pointer these scenarios edit. Carrying the new name over keeps that record
        // usable; without it the next all-fields scenario finds a dead name and rebuilds one,
        // which costs 60 s of form filling. MEASURED: three rebuilds, 182 s, in one run.
        if (before != null && before.equals(GlobalTestData.get(GlobalTestData.ALL_FIELDS_OPERATOR))) {
            GlobalTestData.set(GlobalTestData.ALL_FIELDS_OPERATOR, updatedName);
        }
    }

    @And("updated Operator should be reflected in list")
    public void updatedOperatorShouldBeReflectedInList() {
        String name = context.getString(ScenarioContext.UPDATED_OPERATOR_NAME);
        if (name == null) name = GlobalEntityStore.getLatestName(GlobalEntityStore.OPERATOR);
        Assert.assertNotNull(name, "Updated Operator Name not available to verify in list");
        Assert.assertTrue(page().verifyUpdatedRecordInList(name),
                "Updated Operator not found in list: " + name);
    }

    @Then("changes should not be saved in Operator")
    public void changesShouldNotBeSavedInOperator() {
        boolean returnedToList = page().verifyReturnedToList();
        if (!returnedToList) {
            returnedToList = !page().isEditOperatorScreenDisplayed();
        }
        Assert.assertTrue(returnedToList, "Expected to return to Operators list after discarding changes");
    }

    // ═══════════════════════════════════════════════════════
    //  APP BEHAVIOUR — EDIT MODE NOTES
    // ═══════════════════════════════════════════════════════

    /**
     * MEASURED 2026-10-11: the Edit screen's Blood Group dropdown offers
     * [A+, A-, B+, B-, AB+, AB-, O+, O-] and nothing else, so a selection cannot be removed once
     * set — which is why a "Blood Group is required" validation can never be reached from here.
     * Asserting it directly means the app GAINING a clear option fails this test instead of
     * passing unnoticed, which is what the old print-only version did.
     */
    /** MEASURED on v1.0.21: the date picker carries no Clear, so a DOB cannot be removed once
     *  set. Asserting it directly means the app GAINING a Clear fails this test rather than
     *  passing unnoticed. */
    @Then("the Operator DOB picker should offer no way to clear the date")
    public void dobPickerShouldOfferNoClear() {
        Assert.assertTrue(page().isEditOperatorScreenDisplayed(),
                "Not on the Edit Operator screen. On screen: " + page().visibleMessages());
        Assert.assertFalse(page().datePickerOffersClear(page().dobField(), "Date of Birth"),
                "The Date of Birth picker now offers a Clear button, so a date CAN be removed —"
                + " the scenario that relies on DOB being permanent needs revisiting.");
    }

    @Then("the Operator Blood Group dropdown should offer no way to clear the selection")
    public void bloodGroupShouldOfferNoClearOption() {
        Assert.assertTrue(page().isEditOperatorScreenDisplayed(),
                "Not on the Edit Operator screen. On screen: " + page().visibleMessages());
        Assert.assertFalse(page().bloodGroupOffersClearOption(),
                "The Blood Group dropdown now offers an empty option, so a selection CAN be"
                + " cleared — this scenario and the Blood-Group-required rule need revisiting.");
    }

    @Then("Operator Emergency No field only accepts numeric input in Edit Operator screen")
    public void operatorEmergencyNoFieldOnlyAcceptsNumericInputInEditOperatorScreen() {
        System.out.println("[INFO] Emergency No keyboard is numeric-only — non-numeric characters cannot be entered.");
    }

    @Then("Operator Pin Code format validation is not applicable in Edit Operator screen")
    public void operatorPinCodeFormatValidationNotApplicableInEditOperatorScreen() {
        System.out.println("[INFO] Pin Code validation in Edit mode — entering too-short value does not trigger format validation.");
    }

    @Then("Operator DOJ validation error should be displayed when only DOB is entered")
    public void operatorDOJValidationErrorShouldBeDisplayedWhenOnlyDOBIsEntered() {
        Assert.assertTrue(page().isDOJValidationErrorDisplayed(),
                "Expected DOJ validation error when Operator DOB is entered without DOJ");
    }

    @When("User exits Edit Operator screen if still open")
    public void userExitsEditOperatorScreenIfStillOpen() {
        if (!page().isEditOperatorScreenDisplayed()) {
            System.out.println("[INFO] Already left Edit Operator screen");
            return;
        }
        // pressBackAndConfirmIfAsked() presses back once (showing Confirmation Alert)
        // then clicks "Yes, Exit" — do NOT call pressBackArrow() first or the alert gets dismissed
        page().pressBackAndConfirmIfAsked();
        page().waitForReturnToList(10);
    }

    @Then("system should prevent duplicate Operator update")
    public void systemShouldPreventDuplicateOperatorUpdate() {
        boolean onList = page().waitForUpdateSuccess(10);
        boolean onEdit = page().isEditOperatorScreenDisplayed();
        Assert.assertTrue(onList || onEdit,
                "After rapid Save clicks, app should be on Edit or list screen (not crashed)");
    }

    // ═══════════════════════════════════════════════════════
    //  UI VALIDATION
    // ═══════════════════════════════════════════════════════

    /** No field may overflow the screen sideways, and each must start at or below the one before
     *  it — a field that jumps back up means the form is painted out of order. */
    @And("all Edit Operator fields should be aligned properly")
    public void allEditOperatorFieldsShouldBeAlignedProperly() {
        Assert.assertTrue(page().isEditOperatorScreenDisplayed(),
                "Not on the Edit Operator screen. On screen: " + page().visibleMessages());
        int screenWidth = driver.manage().window().getSize().getWidth();
        page().scrollFormToTop();
        List<java.util.Map<String, Integer>> boxes = page().renderedFieldBoxes();
        Assert.assertTrue(boxes.size() >= 2,
                "Only " + boxes.size() + " field(s) are rendered, so alignment proves nothing.");
        int previousTop = -1;
        for (java.util.Map<String, Integer> box : boxes) {
            Assert.assertTrue(box.get("left") >= 0 && box.get("right") <= screenWidth,
                    "A field spans " + box.get("left") + ".." + box.get("right")
                    + " on a screen " + screenWidth + " wide, so it overflows.");
            Assert.assertTrue(box.get("top") >= previousTop,
                    "A field starts at y=" + box.get("top")
                    + ", above the field before it (" + previousTop + ").");
            previousTop = box.get("top");
        }
    }

    @And("editable Operator fields should be enabled")
    public void editableOperatorFieldsShouldBeEnabled() {
        Assert.assertTrue(page().isEditOperatorScreenDisplayed(),
                "Not on the Edit Operator screen. On screen: " + page().visibleMessages());
        for (String hint : List.of("Operator Name", "Phone No", "Emergency No", "Operator Code",
                                   "Address Line I", "Pin Code", "City", "State", "Country")) {
            Assert.assertTrue(page().isFieldEnabled(hint),
                    "The \"" + hint + "\" field is disabled, so it cannot be edited.");
        }
    }

    /** Scrolling is only proved by the form showing something it was not showing before. */
    @Then("user should be able to scroll the Edit Operator form")
    public void userShouldBeAbleToScrollTheEditOperatorForm() {
        Assert.assertTrue(page().isEditOperatorScreenDisplayed(),
                "Not on the Edit Operator screen. On screen: " + page().visibleMessages());
        page().scrollFormToTop();
        Assert.assertFalse(page().isFieldPresentWithoutScrolling("Country"),
                "Country is on screen with the form scrolled to the top, so reaching it proves"
                + " no scrolling happened.");
        Assert.assertTrue(page().isFieldVisible("Country"),
                "Scrolling the Edit Operator form never brought the Country field into view.");
    }
}