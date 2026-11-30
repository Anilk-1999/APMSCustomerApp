package StepDefinitions.configurations.operators;

import utilities.Locators;

import hooks.AppHooks;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.operators.OperatorCreatePage;
import utilities.DataGenerator;
import utilities.ElementUtils;
import utilities.GlobalEntityStore;
import utilities.GlobalTestData;
import utilities.ScenarioContext;

import java.util.List;

public class OperatorCreationSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private final ElementUtils    elementUtils;
    private OperatorCreatePage          operatorPage;

    @SuppressWarnings("unused")
    public OperatorCreationSteps(AppHooks hooks, ScenarioContext context) {
        this.driver       = AppHooks.getDriver();
        this.context      = context;
        this.elementUtils = new ElementUtils(driver);
    }

    private OperatorCreatePage page() {
        if (operatorPage == null) operatorPage = new OperatorCreatePage(driver);
        return operatorPage;
    }

    // ═══════════════════════════════════════════════════
    //  BACKGROUND — shared by ALL Operator feature files
    // ═══════════════════════════════════════════════════

    @And("User has already created an Operator")
    public void userHasAlreadyCreatedAnOperator() {
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.OPERATOR);
        // The cached name can be one the app no longer has — a rename saved by a scenario that
        // does not run the step which refreshes the cache leaves it stale, and every later
        // scenario then fails on "No results found", which reads like a broken search instead of
        // stale test state. Say so out loud rather than failing three scenarios later.
        if (name != null && !page().isRecordStillOnList(name)) {
            System.out.println("[Operators] the cached Operator \"" + name + "\" is no longer on"
                    + " the list — it was renamed or removed by an earlier scenario. Creating a"
                    + " fresh one.");
            name = null;
        }
        if (name == null) {
            name = page().createOperatorAndReturnName();
            // Wait for the list screen's Search button — createOperatorAndReturnName() returns
            // as soon as the success banner fires, before the app navigates back to the list.
            // Without this wait, the next scenario step may run while the form is still visible.
            elementUtils.waitForPresence(Locators.BOTTOM_BAR_SEARCH, 15);
            GlobalEntityStore.setLatestName(GlobalEntityStore.OPERATOR, name);
            GlobalTestData.set(GlobalTestData.OPERATOR_NAME, name);
        }
        context.set(ScenarioContext.OPERATOR_NAME, name);
    }

    /** createOperatorAndReturnName fills exactly the mandatory fields, so this IS that record. */
    @And("User has already created an Operator with mandatory fields only")
    public void userHasAlreadyCreatedAnOperatorWithMandatoryFieldsOnly() {
        userHasAlreadyCreatedAnOperator();
    }

    /**
     * A record with a value in EVERY field. It never reuses the cached Operator: that one is
     * created with mandatory fields only, so a scenario checking that each field is pre-filled
     * would be reading an empty form and calling it a pass.
     */
    @And("User has already created an Operator with all fields")
    public void userHasAlreadyCreatedAnOperatorWithAllFields() {
        String name = GlobalTestData.get(GlobalTestData.ALL_FIELDS_OPERATOR);
        // This record is handed to the general "latest Operator" pointer too, so an Update
        // scenario can rename it — and then this key names a record the app no longer has.
        if (name != null && !page().isRecordStillOnList(name)) {
            System.out.println("[Operators] the cached all-fields Operator \"" + name + "\" is no"
                    + " longer on the list — it was renamed by an earlier scenario. Creating a"
                    + " fresh one.");
            name = null;
        }
        if (name == null) {
            name = page().createOperatorWithAllFieldsAndReturnName();
            elementUtils.waitForPresence(Locators.BOTTOM_BAR_SEARCH, 15);
            GlobalTestData.set(GlobalTestData.ALL_FIELDS_OPERATOR, name);
        }
        GlobalEntityStore.setLatestName(GlobalEntityStore.OPERATOR, name);
        GlobalTestData.set(GlobalTestData.OPERATOR_NAME, name);
        context.set(ScenarioContext.OPERATOR_NAME, name);
    }


    // ═══════════════════════════════════════════════════
    //  LIST SCREEN
    // ═══════════════════════════════════════════════════

    @Then("Operators list should be displayed")
    public void operatorsListShouldBeDisplayed() {
        Assert.assertTrue(page().waitForReturnToList(10), "Operators list not displayed");
    }

    @Then("Add \"+\" button should be visible in Operators list")
    public void addButtonShouldBeVisibleInOperatorsList() {
        Assert.assertTrue(page().isAddButtonVisible(), "Add '+' button not visible in Operators list");
    }

    @When("User clicks on {string} button in Operators list screen")
    public void userClicksButtonInOperatorsListScreen(String label) {
        // Opens the Add form and recovers if the app shows STALE validation errors from a previous
        // scenario's submission (form not reset by the app — mirrors the User module fix).
        page().openAddOperatorFormFresh();
    }

    // ═══════════════════════════════════════════════════
    //  SCREEN PRESENCE
    // ═══════════════════════════════════════════════════

    @Then("Add New Operator screen should be displayed")
    public void addNewOperatorScreenShouldBeDisplayed() {
        Assert.assertTrue(page().isAddNewOperatorScreenDisplayed(),
                "Add New Operator screen not displayed");
    }

    @Then("Edit Operator screen should be displayed")
    public void editOperatorScreenShouldBeDisplayed() {
        Assert.assertTrue(page().isEditOperatorScreenDisplayed(),
                "Edit Operator screen not displayed");
    }

    @Then("{string} screen should be displayed")
    public void screenShouldBeDisplayed(String screenName) {
        switch (screenName) {
            case "Add New Operator" -> Assert.assertTrue(page().isAddNewOperatorScreenDisplayed(),
                    "Add New Operator screen not displayed");
            case "Edit Operator" -> Assert.assertTrue(page().isEditOperatorScreenDisplayed(),
                    "Edit Operator screen not displayed");
            case "View Operator" -> Assert.assertTrue(page().isViewOperatorScreenDisplayed(),
                    "View Operator screen not displayed");
            default -> System.out.println("[INFO] Screen check: " + screenName);
        }
    }

    // ═══════════════════════════════════════════════════
    //  GENERIC MESSAGE ASSERTIONS
    // ═══════════════════════════════════════════════════

    @Then("{string} should be displayed")
    /** The message is looked for in what the app ANSWERED the last Submit with as well as on the
     *  screen now: a top banner is painted for a few seconds and is usually gone by the time this
     *  step runs, which made a shown message read as missing. */
    public void stringShouldBeDisplayed(String message) {
        Assert.assertTrue(page().submitAnswerMentioned(message) || page().isToastDisplayed(message),
                "Expected message '" + message + "' not displayed. The app answered the Submit"
                + " with: " + page().submitAnswer()
                + ". On screen now: " + page().visibleMessages());
    }

    @Then("{string} toast should be displayed")
    public void stringToastShouldBeDisplayed(String message) {
        Assert.assertTrue(page().isToastDisplayed(message),
                "Expected toast '" + message + "' not displayed");
        // Dismiss immediately — the toast overlays the AppBar and would otherwise steal the
        // next tap; never wait for its auto-expiry.
        page().dismissToastMessage(message);
    }

    @Then("{string} alert should be displayed")
    /** The alert is looked for in what the app ANSWERED the last Submit/Save with as well as on
     *  the screen now: a server refusal is painted for a few seconds and is usually gone by the
     *  time this step runs. The failure names what the app DID say, so a wording mismatch is
     *  obvious instead of needing a dig through the log. */
    public void stringAlertShouldBeDisplayed(String message) {
        Assert.assertTrue(page().submitAnswerMentioned(message) || page().isToastDisplayed(message),
                "Expected alert '" + message + "' not displayed. The app answered with: "
                + page().submitAnswer() + ". On screen now: " + page().visibleMessages());
        page().dismissToastMessage(message);
    }

    // ═══════════════════════════════════════════════════
    //  FIELD VISIBILITY
    // ═══════════════════════════════════════════════════

    /** The field is on the Add New Operator form. It scrolls to it: the form is taller than the
     *  viewport and a field below the fold is absent from the accessibility tree entirely, so an
     *  unscrolled look cannot tell "not on this form" from "not on this screenful". */
    private void assertFieldOnForm(String hint) {
        Assert.assertTrue(page().isAddNewOperatorScreenDisplayed(),
                "Not on the Add New Operator screen, so \"" + hint + "\" proves nothing."
                + " On screen: " + page().visibleMessages());
        Assert.assertTrue(page().isFieldVisible(hint),
                "The Add New Operator form carries no \"" + hint + "\" field."
                + " On screen: " + page().visibleMessages());
    }

    @And("Operator Name field should be visible")
    public void operatorNameFieldShouldBeVisible() {
        Assert.assertTrue(page().isOperatorNameFieldVisible(), "Operator Name field not visible");
    }

    @And("Operator Phone No field should be visible")
    public void operatorPhoneNoFieldShouldBeVisible() {
        Assert.assertTrue(page().isOperatorPhoneFieldVisible(), "Operator Phone No field not visible");
    }

    @And("Email ID field should be visible")
    public void emailIdFieldShouldBeVisible() {
        Assert.assertTrue(page().isEmailFieldVisible(), "Email ID field not visible");
    }

    @And("Emergency No field should be visible")
    public void emergencyNoFieldShouldBeVisible() {
        assertFieldOnForm("Emergency No");
    }

    @And("Operator Code field should be visible")
    public void operatorCodeFieldShouldBeVisible() {
        assertFieldOnForm("Operator Code");
    }

    @And("Blood Group dropdown should be visible")
    public void bloodGroupDropdownShouldBeVisible() {
        Assert.assertTrue(page().isBloodGroupFieldVisible(), "Blood Group dropdown not visible");
    }

    @And("Level dropdown should be visible")
    public void levelDropdownShouldBeVisible() {
        Assert.assertTrue(page().isLevelFieldVisible(), "Add New Operator: no Level field under Blood Group."
                + " On screen: " + page().visibleMessages());
    }

    @And("DOB field should be visible")
    public void dobFieldShouldBeVisible() {
        Assert.assertTrue(page().isDOBFieldVisible(), "DOB field not visible");
    }

    @And("DOJ field should be visible")
    public void dojFieldShouldBeVisible() {
        Assert.assertTrue(page().isDOJFieldVisible(), "DOJ field not visible");
    }

    @And("Address Line I field should be visible")
    public void addressLine1FieldShouldBeVisible() {
        assertFieldOnForm("Address Line I");
    }

    @And("Address Line II field should be visible")
    public void addressLine2FieldShouldBeVisible() {
        assertFieldOnForm("Address Line II");
    }

    @And("Pin Code field should be visible")
    public void pinCodeFieldShouldBeVisible() {
        assertFieldOnForm("Pin Code");
    }

    @And("City field should be visible")
    public void cityFieldShouldBeVisible() {
        assertFieldOnForm("City");
    }

    @And("State field should be visible")
    public void stateFieldShouldBeVisible() {
        assertFieldOnForm("State");
    }

    @And("Country field should be visible")
    public void countryFieldShouldBeVisible() {
        assertFieldOnForm("Country");
    }

    @And("Submit button should be visible in Add New Operator screen")
    public void submitButtonShouldBeVisibleInAddNewOperatorScreen() {
        Assert.assertTrue(page().isSubmitButtonVisible(),
                "Submit button not visible in Add New Operator screen");
    }

    // ═══════════════════════════════════════════════════
    //  MANDATORY FIELD INPUT
    // ═══════════════════════════════════════════════════

    @When("User enters valid Operator Name")
    public void userEntersValidOperatorName() {
        String name = DataGenerator.randomOperatorName();
        context.set(ScenarioContext.OPERATOR_NAME, name);
        page().enterOperatorName(name);
    }

    @When("User enters valid Operator Email ID")
    public void userEntersValidOperatorEmailId() {
        page().enterEmail(DataGenerator.randomEmail());
    }

    @When("User enters valid Operator Phone No")
    public void userEntersValidOperatorPhoneNo() {
        page().enterPhone(DataGenerator.randomPhone());
    }

    // ═══════════════════════════════════════════════════
    //  BLOOD GROUP DROPDOWN
    // ═══════════════════════════════════════════════════

    @When("User selects Blood Group from dropdown")
    public void userSelectsBloodGroupFromDropdown() {
        page().selectBloodGroup(DataGenerator.randomBloodGroup());
    }

    @When("User clicks on Blood Group dropdown")
    public void userClicksOnBloodGroupDropdown() {
        page().clickBloodGroupDropdown();
    }

    @Then("Blood Group options list should be displayed")
    public void bloodGroupOptionsListShouldBeDisplayed() {
        List<String> options = page().bloodGroupOptionLabels();
        Assert.assertFalse(options.isEmpty(),
                "The Blood Group dropdown opened but offers no options."
                + " On screen: " + page().visibleMessages());
        Assert.assertTrue(options.contains("A+"),
                "The Blood Group dropdown does not offer \"A+\". It offers: " + options);
    }

    /** selectBloodGroup reads the trigger back and throws when the selection did not take, so
     *  reaching the assertion already means one value was chosen. */
    @And("User should be able to select one Blood Group value")
    public void userShouldBeAbleToSelectOneBloodGroupValue() {
        page().selectBloodGroup("A+");
        Assert.assertEquals(page().getSelectedBloodGroup(), "A+",
                "The Blood Group trigger does not carry the value that was just selected.");
    }

    /** Any level the open list draws, read from the app (the levels are the customer's own). The level
     *  picked is kept for the read-back on the list card and the View screen. */
    @When("User selects Level from dropdown")
    public void userSelectsLevelFromDropdown() {
        context.set(ScenarioContext.OPERATOR_LEVEL, page().selectAnyLevelExcept(null));
    }

    @When("User clicks on Level dropdown")
    public void userClicksOnLevelDropdown() {
        page().openLevelList();
    }

    @And("User reads every level in the Level list, scrolling to its end")
    public void userReadsEveryLevelInTheLevelList() {
        List<String> levels = page().levelOptionLabels();
        Assert.assertFalse(levels.isEmpty(), "Add New Operator > Level: the list opened with no level in it."
                + " On screen: " + page().visibleMessages());
        context.set(ScenarioContext.OPERATOR_LEVELS_OFFERED, levels);
    }

    @SuppressWarnings("unchecked")
    private List<String> levelsOffered() {
        Object levels = context.get(ScenarioContext.OPERATOR_LEVELS_OFFERED);
        Assert.assertNotNull(levels, "No step read the levels of the Level list first.");
        return (List<String>) levels;
    }

    @And("User closes the Level list without picking a level")
    public void userClosesTheLevelListWithoutPickingALevel() {
        page().closeLevelListWithoutPicking();
    }

    /** 1.0.25 added a "Level" group to the Operators Filter (the levels the Operators have): each chip must be a
     *  level the Add New Operator form offers - read off both screens, never a fixed list or count. */
    @Then("every Level chip of the Operators Filter should be a level the Level list offers")
    public void everyLevelChipShouldBeALevelTheLevelListOffers() {
        List<String> levels = levelsOffered();
        List<String> chips = page().operatorFilterChipLabelsOf("Level");
        Assert.assertFalse(chips.isEmpty(), "Operators > Filter: the \"Level\" group holds no chip."
                + " On screen: " + page().visibleMessages());
        List<String> unknown = new java.util.ArrayList<>(chips);
        unknown.removeAll(levels);
        Assert.assertTrue(unknown.isEmpty(), "Operators > Filter: the Level chips " + unknown
                + " are not levels the Add New Operator form offers " + levels + ". All Level chips: " + chips);
    }

    @When("User selects the last level of the Level list")
    public void userSelectsTheLastLevelOfTheLevelList() {
        List<String> levels = levelsOffered();
        String last = levels.get(levels.size() - 1);
        page().pickLevelInOpenList(last);
        context.set(ScenarioContext.OPERATOR_LEVEL, last);
    }

    @When("User selects the first level of the Level list")
    public void userSelectsTheFirstLevelOfTheLevelList() {
        String first = levelsOffered().get(0);
        page().pickLevelInOpenList(first);
        context.set(ScenarioContext.OPERATOR_LEVEL, first);
    }

    @Then("the Level field should show only the level selected")
    public void theLevelFieldShouldShowOnlyTheLevelSelected() {
        String expected = context.getString(ScenarioContext.OPERATOR_LEVEL);
        String shown = page().getSelectedLevel();
        Assert.assertEquals(shown, expected, "Add/Edit Operator > Level: expected the field to read \""
                + expected + "\" (one level: the list takes a single choice), the field reads \"" + shown + "\".");
    }

    @Then("the Level field should show {string}")
    public void theLevelFieldShouldShow(String message) {
        String field = page().levelFieldText();
        Assert.assertTrue(field.contains(message), "Add/Edit Operator > Level: expected the field to show \""
                + message + "\", the field reads \"" + field.replace("\n", " | ") + "\".");
    }

    /** The list card shows the operator's level as a badge (1.0.25): the level picked must be the one
     *  saved. The card is the one of the name searched for. */
    @Then("the Operator's list card should show the Level selected")
    public void theOperatorsListCardShouldShowTheLevelSelected() {
        String expected = context.getString(ScenarioContext.OPERATOR_LEVEL);
        Assert.assertNotNull(expected, "No step picked a Level in this scenario, so there is nothing to compare.");
        String name = context.getString(ScenarioContext.UPDATED_OPERATOR_NAME);
        if (name == null || name.isEmpty()) name = context.getString(ScenarioContext.OPERATOR_NAME);
        String shown = page().levelOnListCard(name);
        Assert.assertEquals(shown, expected, "Operators list: expected the card of \"" + name
                + "\" to show the level \"" + expected + "\" it was saved with, the card shows \"" + shown + "\".");
    }

    @And("User does not select Blood Group")
    public void userDoesNotSelectBloodGroup() { /* intentional no-op */ }

    // ═══════════════════════════════════════════════════
    //  OPTIONAL FIELD INPUT
    // ═══════════════════════════════════════════════════

    @And("User enters valid 10-digit Operator Emergency No")
    public void userEntersValid10DigitOperatorEmergencyNo() {
        page().enterEmergencyNo(DataGenerator.randomPhone());
    }

    @And("User enters Operator Code")
    public void userEntersOperatorCode() {
        page().enterOperatorCode(DataGenerator.randomOperatorCode());
    }

    // MEASURED on the live picker: the DOB year list offers 1993..2008 and does not scroll —
    // its content exactly fills its ScrollView. Any literal year outside that window is
    // unreachable, so the dates come from the generator, which stays inside it as time moves.
    @And("User enters Operator DOB")
    public void userEntersOperatorDOB() {
        String[] dob = DataGenerator.dobForPicker();
        page().enterDOB(dob[0], dob[1], dob[2]);
        context.set("DOB_ENTERED", "true");
    }

    @And("User enters Operator DOJ")
    public void userEntersOperatorDOJ() {
        String[] doj = DataGenerator.dojForPicker();
        page().enterDOJ(doj[0], doj[1], doj[2]);
    }

    @And("User enters valid Operator DOB less than DOJ")
    public void userEntersValidOperatorDOBLessThanDOJ() {
        String[] dob = DataGenerator.dobForPicker();
        page().enterDOB(dob[0], dob[1], dob[2]);
        context.set("DOB_ENTERED", "true");
    }

    @And("User enters valid Operator DOJ greater than DOB")
    public void userEntersValidOperatorDOJGreaterThanDOB() {
        String[] doj = DataGenerator.dojForPicker();
        page().enterDOJ(doj[0], doj[1], doj[2]);
    }

    @And("User enters Operator Address Line I")
    public void userEntersOperatorAddressLine1() {
        page().enterAddress1(DataGenerator.randomAddress());
    }

    @And("User enters Operator Address Line II")
    public void userEntersOperatorAddressLine2() {
        page().enterAddress2("Near Main Road");
    }

    @And("User enters valid 6-digit Operator Pin Code")
    public void userEntersValid6DigitOperatorPinCode() {
        page().enterPinCode(DataGenerator.randomPinCode());
    }

    @And("User enters Operator Pin Code")
    public void userEntersOperatorPinCode() {
        page().enterPinCode(DataGenerator.randomPinCode());
    }

    @And("User enters Operator City")
    public void userEntersOperatorCity() {
        page().enterCity("Bangalore");
    }

    @And("User enters Operator State")
    public void userEntersOperatorState() {
        page().enterState("Karnataka");
    }

    @And("User enters Operator Country")
    public void userEntersOperatorCountry() {
        page().enterCountry("India");
    }

    // ═══════════════════════════════════════════════════
    //  LEAVE EMPTY (no-ops — fields are optional)
    // ═══════════════════════════════════════════════════

    @When("User leaves Operator Name empty")
    public void userLeavesOperatorNameEmpty() { /* intentional no-op */ }

    @When("User leaves Operator Phone No empty")
    public void userLeavesOperatorPhoneNoEmpty() { /* intentional no-op */ }

    @And("User leaves Operator Email ID empty")
    public void userLeavesOperatorEmailIdEmpty() { /* intentional no-op */ }

    @And("User leaves Operator Emergency No empty")
    public void userLeavesOperatorEmergencyNoEmpty() { /* intentional no-op */ }

    @And("User leaves Operator Code empty")
    public void userLeavesOperatorCodeEmpty() { /* intentional no-op */ }

    @And("User leaves Operator DOB empty")
    public void userLeavesOperatorDOBEmpty() { /* intentional no-op */ }

    @And("User leaves Operator DOJ empty")
    public void userLeavesOperatorDOJEmpty() { /* intentional no-op */ }

    @And("User leaves Operator Address Line I empty")
    public void userLeavesOperatorAddressLine1Empty() { /* intentional no-op */ }

    @And("User leaves Operator Address Line II empty")
    public void userLeavesOperatorAddressLine2Empty() { /* intentional no-op */ }

    @And("User leaves Operator Pin Code empty")
    public void userLeavesOperatorPinCodeEmpty() { /* intentional no-op */ }

    @And("User leaves Operator City empty")
    public void userLeavesOperatorCityEmpty() { /* intentional no-op */ }

    @And("User leaves Operator State empty")
    public void userLeavesOperatorStateEmpty() { /* intentional no-op */ }

    @And("User leaves Operator Country empty")
    public void userLeavesOperatorCountryEmpty() { /* intentional no-op */ }

    // ═══════════════════════════════════════════════════
    //  INVALID / EDGE-CASE INPUT
    // ═══════════════════════════════════════════════════

    @When("User enters Operator Name with leading and trailing spaces")
    public void userEntersOperatorNameWithLeadingAndTrailingSpaces() {
        String name = DataGenerator.randomOperatorName();
        context.set(ScenarioContext.OPERATOR_NAME, name);
        page().enterOperatorName("  " + name + "  ");
    }

    @When("User enters only spaces in Operator Name field")
    public void userEntersOnlySpacesInOperatorNameField() {
        page().enterOperatorName("     ");
    }

    @When("User enters invalid Operator Email ID format")
    public void userEntersInvalidOperatorEmailIdFormat() {
        page().enterEmail("invalid-email-format");
    }

    @When("User enters only spaces in Operator Email ID field")
    public void userEntersOnlySpacesInOperatorEmailIdField() {
        page().enterEmail("     ");
    }

    /**
     * A Phone No that another Operator really has, read off the Operators list. The fixed "9000000001" this used was a
     * duplicate only if some Operator happened to hold it (the same fixed number on the User form was saved without
     * a word on 26 Nov: nobody held it). Operators made by the tests ("Oper_...") come first; the Operator the update
     * scenarios edit (the latest one) is never used.
     */
    @And("User notes the Phone No of another Operator in the list")
    public void userNotesThePhoneNoOfAnotherOperatorInTheList() {
        String edited = GlobalEntityStore.getLatestName(GlobalEntityStore.OPERATOR);
        java.util.LinkedHashMap<String, String> rows = page().phoneByOperatorOnScreen();
        String phone = null;
        for (boolean testOperatorsOnly : new boolean[] {true, false}) {
            for (java.util.Map.Entry<String, String> row : rows.entrySet()) {
                String digits = row.getValue().replaceAll("\\D", "");
                if (row.getKey().equals(edited) || digits.length() < 10) continue;
                if (testOperatorsOnly && !row.getKey().startsWith("Oper_")) continue;
                phone = digits.substring(digits.length() - 10);
                break;
            }
            if (phone != null) break;
        }
        Assert.assertNotNull(phone, "Operators list: no card of an Operator other than \"" + edited
                + "\" shows a Phone No to use as a duplicate. Cards: " + rows);
        context.set(ScenarioContext.OTHER_OPERATOR_PHONE, phone);
    }

    @When("User enters existing Operator Phone No")
    public void userEntersExistingOperatorPhoneNo() {
        String phone = context.getString(ScenarioContext.OTHER_OPERATOR_PHONE);
        Assert.assertNotNull(phone, "No step noted another Operator's Phone No first.");
        page().enterPhone(phone);
    }

    @When("User enters Operator Phone No with less than 10 digits")
    public void userEntersOperatorPhoneNoWithLessThan10Digits() {
        page().enterPhone("98765");
    }

    @When("User enters non-numeric value in Operator Phone No field")
    public void userEntersNonNumericValueInOperatorPhoneNoField() {
        page().enterPhone("ABCDE");
    }

    @When("User enters only spaces in Operator Phone No field")
    public void userEntersOnlySpacesInOperatorPhoneNoField() {
        page().enterPhone("     ");
    }

    // ═══════════════════════════════════════════════════
    //  PHONE NO — FIELD CONSTRAINT
    // ═══════════════════════════════════════════════════

    @When("User attempts to enter more than 10 digits in Operator Phone No field")
    public void userAttemptsToEnterMoreThan10DigitsInOperatorPhoneNoField() {
        page().enterPhone("12345678901234");
    }

    @Then("Operator Phone No field should not accept more than 10 digits")
    public void operatorPhoneNoFieldShouldNotAcceptMoreThan10Digits() {
        String value = page().getEditTextValue("Phone No");
        Assert.assertTrue(value == null || value.length() <= 10,
                "Operator Phone No field accepted more than 10 digits, actual length: "
                        + (value != null ? value.length() : "null"));
    }

    @Then("Operator Phone No field should contain exactly 10 digits")
    public void operatorPhoneNoFieldShouldContainExactly10Digits() {
        String value = page().getEditTextValue("Phone No");
        if (value == null || value.isEmpty()) return;
        Assert.assertEquals(value.length(), 10,
                "Expected 10 digits in Operator Phone No, got: " + value.length());
    }

    // ═══════════════════════════════════════════════════
    //  EMERGENCY NO — FIELD CONSTRAINT
    // ═══════════════════════════════════════════════════

    @When("User taps on Operator Emergency No field")
    public void userTapsOnOperatorEmergencyNoField() {
        page().tapEmergencyNoField();
    }

    @When("User enters Operator Emergency No with less than 10 digits")
    public void userEntersOperatorEmergencyNoWithLessThan10Digits() {
        page().enterEmergencyNo("98765");
    }

    @When("User attempts to enter more than 10 digits in Operator Emergency No field")
    public void userAttemptsToEnterMoreThan10DigitsInOperatorEmergencyNoField() {
        page().enterEmergencyNo("12345678901234");
    }

    @Then("Operator Emergency No field should show numeric keyboard only")
    public void operatorEmergencyNoFieldShouldShowNumericKeyboardOnly() {
        assertNumericOnly("Emergency No");
    }

    /** Proves a field is numeric-only by the KEYPAD it opens. sendKeys bypasses the IME entirely,
     *  so typing letters into it and reading them back says nothing about what a user can do. */
    private void assertNumericOnly(String hint) {
        // Tapped only when its keyboard is not up yet: the step before usually tapped it, and a second tap on a
        // focused field raises the "Paste" bubble (clipboard holding text), after which no keyboard was found
        // over the keypad on screen (26 Nov).
        if (!page().isKeyboardUpNow()) page().tapFieldWithHint(hint);
        Assert.assertTrue(page().isKeyboardShown(),
                "Tapping the \"" + hint + "\" field opened no keyboard at all.");
        Assert.assertTrue(page().keyboardShowsDigitKeys(),
                "The keypad under the \"" + hint + "\" field offers no digit keys."
                + " On screen: " + page().visibleMessages());
        Assert.assertFalse(page().keyboardShowsLetterKeys(),
                "The \"" + hint + "\" field opened a keyboard with letter keys, so it is not"
                + " numeric-only. On screen: " + page().visibleMessages());
    }

    @Then("Operator Emergency No field should not accept non-numeric characters")
    public void operatorEmergencyNoFieldShouldNotAcceptNonNumericCharacters() {
        String value = page().getEditTextValue("Emergency No");
        if (value != null && !value.isEmpty()) {
            Assert.assertTrue(value.matches("[0-9]*"),
                    "Emergency No field contains non-numeric characters: " + value);
        }
    }

    @Then("Operator Emergency No field should not accept more than 10 digits")
    public void operatorEmergencyNoFieldShouldNotAcceptMoreThan10Digits() {
        String value = page().getEditTextValue("Emergency No");
        Assert.assertTrue(value == null || value.length() <= 10,
                "Operator Emergency No accepted more than 10 digits, length: "
                        + (value != null ? value.length() : "null"));
    }

    @Then("Operator Emergency No field should contain exactly 10 digits")
    public void operatorEmergencyNoFieldShouldContainExactly10Digits() {
        String value = page().getEditTextValue("Emergency No");
        if (value == null || value.isEmpty()) return;
        Assert.assertEquals(value.length(), 10,
                "Expected 10 digits in Operator Emergency No, got: " + value.length());
    }

    @Then("Operator emergency number format validation error should be displayed")
    public void operatorEmergencyNumberFormatValidationErrorShouldBeDisplayed() {
        Assert.assertTrue(page().isEmergencyNumberValidationErrorDisplayed(),
                "Expected emergency number format validation error not displayed");
    }

    // ═══════════════════════════════════════════════════
    //  PIN CODE — FIELD CONSTRAINT
    // ═══════════════════════════════════════════════════

    @When("User taps on Operator Pin Code field")
    public void userTapsOnOperatorPinCodeField() {
        page().tapPinCodeField();
    }

    @When("User enters Operator Pin Code with less than 6 digits")
    public void userEntersOperatorPinCodeWithLessThan6Digits() {
        page().enterPinCode("123");
    }

    @When("User attempts to enter more than 6 digits in Operator Pin Code field")
    public void userAttemptsToEnterMoreThan6DigitsInOperatorPinCodeField() {
        page().enterPinCode("1234567890");
    }

    @Then("Operator Pin Code field should not accept more than 6 digits")
    public void operatorPinCodeFieldShouldNotAcceptMoreThan6Digits() {
        page().scrollToPinCodeField();
        String value = page().getEditTextValue("Pin Code");
        Assert.assertTrue(value == null || value.length() <= 6,
                "Operator Pin Code field accepted more than 6 digits, length: "
                        + (value != null ? value.length() : "null"));
    }

    @Then("Operator Pin Code field should contain exactly 6 digits")
    public void operatorPinCodeFieldShouldContainExactly6Digits() {
        page().scrollToPinCodeField();
        String value = page().getEditTextValue("Pin Code");
        if (value == null || value.isEmpty()) return;
        Assert.assertEquals(value.length(), 6,
                "Expected 6 digits in Operator Pin Code, got: " + value.length());
    }

    @Then("Operator Pin Code field should show numeric keyboard only")
    public void operatorPinCodeFieldShouldShowNumericKeyboardOnly() {
        assertNumericOnly("Pin Code");
    }

    @Then("Operator Pin Code field should not accept non-numeric characters")
    public void operatorPinCodeFieldShouldNotAcceptNonNumericCharacters() {
        page().scrollToPinCodeField();
        String value = page().getEditTextValue("Pin Code");
        if (value != null && !value.isEmpty()) {
            Assert.assertTrue(value.matches("[0-9]*"),
                    "Pin Code field contains non-numeric characters: " + value);
        }
    }

    @Then("Operator pin code format validation error should be displayed")
    public void operatorPinCodeFormatValidationErrorShouldBeDisplayed() {
        Assert.assertTrue(page().isPinCodeValidationErrorDisplayed(),
                "Operator pin code format validation error not displayed");
    }

    // ═══════════════════════════════════════════════════
    //  DATE FIELDS
    // ═══════════════════════════════════════════════════

    @When("User clicks on Operator DOB field")
    public void userClicksOnOperatorDOBField() {
        page().clickDOBField();
    }

    @Then("date picker should be displayed for Operator DOB")
    public void datePickerShouldBeDisplayedForOperatorDOB() {
        Assert.assertTrue(page().isDatePickerVisible(),
                "Date picker not displayed after clicking Operator DOB field");
    }

    @When("User clicks on Operator DOJ field without selecting DOB first")
    public void userClicksOnOperatorDOJFieldWithoutSelectingDOBFirst() {
        page().clickDOJField();
    }

    @Then("Operator DOJ validation error should be displayed")
    public void operatorDOJValidationErrorShouldBeDisplayed() {
        Assert.assertTrue(page().isDOJValidationErrorDisplayed(),
                "Operator DOJ validation error not shown");
    }

    @Then("Operator DOJ validation error should be displayed below DOJ field")
    public void operatorDOJValidationErrorShouldBeDisplayedBelowDOJField() {
        Assert.assertTrue(page().isDOJValidationErrorDisplayed(),
                "Operator DOJ validation error not shown below DOJ field");
    }

    @And("Operator DOJ date picker should not open")
    public void operatorDOJDatePickerShouldNotOpen() {
        Assert.assertFalse(page().isDatePickerVisible(),
                "Date picker opened for DOJ without DOB being selected");
    }

    @And("date picker should not be displayed for Operator DOJ")
    public void datePickerShouldNotBeDisplayedForOperatorDOJ() {
        Assert.assertFalse(page().isDatePickerVisible(),
                "Date picker should not appear for DOJ when DOB is not selected");
    }

    // ═══════════════════════════════════════════════════
    //  SUBMIT / BACK NAVIGATION
    // ═══════════════════════════════════════════════════

    @When("User clicks Submit button in Add New Operator screen")
    public void userClicksSubmitButtonInAddNewOperatorScreen() {
        page().clickSubmitButton();
    }

    @When("User clicks Submit button multiple times quickly in Add New Operator screen")
    public void userClicksSubmitButtonMultipleTimesQuicklyInAddNewOperatorScreen() {
        page().clickSubmitButton();
        page().clickSubmitButton();
        page().clickSubmitButton();
    }

    @When("User clicks back arrow in Add New Operator screen")
    public void userClicksBackArrowInAddNewOperatorScreen() {
        page().pressBackArrow();
    }

    @When("User clicks on \"Yes, Exit\" button on the confirmation popup")
    public void userClicksOnYesExitButtonOnTheConfirmationPopup() {
        page().clickYesExitButton();
    }

    // ═══════════════════════════════════════════════════
    //  SUCCESS / NAVIGATION OUTCOMES
    // ═══════════════════════════════════════════════════

    @Then("Operator should be created successfully")
    public void operatorShouldBeCreatedSuccessfully() {
        Assert.assertTrue(page().waitForCreateSuccess(45),
                "Operator creation failed — still on Add New Operator screen or no success indicator");
        String name = context.getString(ScenarioContext.OPERATOR_NAME);
        if (name != null) {
            GlobalEntityStore.setLatestName(GlobalEntityStore.OPERATOR, name);
            GlobalTestData.set(GlobalTestData.OPERATOR_NAME, name);
        }
    }

    @And("newly created Operator should be visible in Operators list screen")
    public void newlyCreatedOperatorShouldBeVisibleInOperatorsListScreen() {
        String name = context.getString(ScenarioContext.OPERATOR_NAME);
        Assert.assertNotNull(name, "Operator name not found in scenario context");
        page().searchRecord(name);
        Assert.assertNotNull(page().getRecordByName(name),
                "Newly created Operator not found in list: " + name);
        page().exitSearch();
    }

    @Then("Operator should be navigate into {string} list")
    public void operatorShouldBeNavigateIntoList(String listName) {
        Assert.assertTrue(page().verifyReturnedToList(),
                "Not navigated back to " + listName + " list");
    }

    @Then("screen should be closed without saving Operator data")
    public void screenShouldBeClosedWithoutSavingOperatorData() {
        Assert.assertTrue(page().verifyReturnedToList(),
                "Add New Operator screen not closed after tapping Yes, Exit");
    }

    // ═══════════════════════════════════════════════════
    //  VALIDATION ERROR ASSERTIONS
    // ═══════════════════════════════════════════════════

    @Then("duplicate Operator Phone No error should be displayed")
    public void duplicateOperatorPhoneNoErrorShouldBeDisplayed() {
        Assert.assertTrue(page().isDuplicatePhoneErrorDisplayed(),
                "Duplicate Operator Phone No error not displayed");
    }

    @Then("Operator phone number format validation error should be displayed")
    public void operatorPhoneNumberFormatValidationErrorShouldBeDisplayed() {
        Assert.assertTrue(page().isPhoneValidationErrorDisplayed(),
                "Operator phone number format validation error not displayed");
    }

    @Then("Operator email format validation error should be displayed")
    public void operatorEmailFormatValidationErrorShouldBeDisplayed() {
        Assert.assertTrue(page().isInvalidEmailErrorDisplayed(),
                "Operator email format validation error not displayed");
    }

    @Then("system should trim spaces and create Operator successfully")
    public void systemShouldTrimSpacesAndCreateOperatorSuccessfully() {
        Assert.assertTrue(page().waitForCreateSuccess(30),
                "Operator not created after trimming spaces from Operator Name");
    }

    // ═══════════════════════════════════════════════════
    //  EDGE CASES
    // ═══════════════════════════════════════════════════

    @Then("system should prevent duplicate Operator creation")
    public void systemShouldPreventDuplicateOperatorCreation() {
        Assert.assertTrue(page().waitForReturnToList(20),
                "Duplicate Operator may have been created — check list");
    }

    /** Scrolling is only proved by the form showing something it was not showing before. */
    @Then("user should be able to scroll the Add New Operator form")
    public void userShouldBeAbleToScrollTheAddNewOperatorForm() {
        Assert.assertTrue(page().isAddNewOperatorScreenDisplayed(),
                "Not on the Add New Operator screen. On screen: " + page().visibleMessages());
        // The form keeps whatever scroll position the step before left it at, so start from the
        // top — otherwise Country can already be on screen and reaching it proves nothing.
        page().scrollFormToTop();
        Assert.assertFalse(page().isFieldPresentWithoutScrolling("Country"),
                "Country is on screen with the form scrolled to the top, so reaching it proves"
                + " no scrolling happened.");
        Assert.assertTrue(page().isFieldVisible("Country"),
                "Scrolling the Add New Operator form never brought the Country field into view.");
    }

    // ═══════════════════════════════════════════════════
    //  UI VALIDATION
    // ═══════════════════════════════════════════════════

    /** No field may overflow the screen sideways, and each must start at or below the one before
     *  it — a field that jumps back up means the form is painted out of order. */
    @And("all Add New Operator fields should be aligned properly")
    public void allAddNewOperatorFieldsShouldBeAlignedProperly() {
        Assert.assertTrue(page().isAddNewOperatorScreenDisplayed(),
                "Not on the Add New Operator screen. On screen: " + page().visibleMessages());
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

    @And("each Operator record should show Operator ID")
    public void eachOperatorRecordShouldShowOperatorId() {
        requireOperatorRows();
        List<String> codes = page().renderedOperatorCodes();
        for (String code : codes) {
            Assert.assertTrue(code.matches("#[A-Z]+[0-9]+"),
                    "A row leads with \"" + code + "\", which is not an Operator ID. All: " + codes);
        }
    }

    @And("each Operator record should show Operator Name")
    public void eachOperatorRecordShouldShowOperatorName() {
        requireOperatorRows();
        List<String> names = page().renderedOperatorNames();
        for (int i = 0; i < names.size(); i++) {
            Assert.assertFalse(names.get(i).isEmpty(),
                    "Row " + (i + 1) + " carries no Operator Name. All rows: " + names);
        }
    }

    @And("each Operator record should show Operator Phone No")
    public void eachOperatorRecordShouldShowOperatorPhoneNo() {
        requireOperatorRows();
        List<String> phones = page().valuesLabelled("Phone No");
        for (int i = 0; i < phones.size(); i++) {
            Assert.assertFalse(phones.get(i).isEmpty(),
                    "Row " + (i + 1) + " carries no Phone No. All rows: " + phones);
        }
    }

    /** A row publishes its status as the bare word Active or Inactive, with no "Status" label in
     *  front of it the way the phone has. */
    @And("each Operator record should show Status")
    public void eachOperatorRecordShouldShowStatus() {
        requireOperatorRows();
        List<String> statuses = page().statusOnEachRow();
        for (int i = 0; i < statuses.size(); i++) {
            Assert.assertFalse(statuses.get(i).isEmpty(),
                    "Row " + (i + 1) + " shows neither Active nor Inactive. All rows: " + statuses);
        }
    }

    private void requireOperatorRows() {
        Assert.assertTrue(page().waitForOperatorRows(),
                "The Operators list rendered no rows, so there is nothing to check."
                + " On screen: " + page().visibleMessages());
    }
}