package StepDefinitions.configurations.users;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.util.List;

import pageObject.configurations.users.UserCreatePage;
import utilities.DataGenerator;
import utilities.GlobalEntityStore;
import utilities.GlobalTestData;
import utilities.ScenarioContext;

/** User CREATION steps. Its background step is shared by every other User feature. */
public class UserCreationSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private UserCreatePage             usersPage;

    @SuppressWarnings("unused")
    public UserCreationSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private UserCreatePage page() {
        if (usersPage == null) usersPage = new UserCreatePage(driver);
        return usersPage;
    }

    // ═══════════════════════════════════════════════════
    //  BACKGROUND — shared by ALL User feature files
    // ═══════════════════════════════════════════════════

    @And("User has already created a User")
    public void userHasAlreadyCreatedAUser() {
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.USER);
        if (name == null) {
            name = page().createUserAndReturnName();
            GlobalEntityStore.setLatestName(GlobalEntityStore.USER, name);
            GlobalTestData.set(GlobalTestData.USER_NAME, name);
        }
        context.set(ScenarioContext.USER_NAME, name);
    }

    // ═══════════════════════════════════════════════════
    //  LIST SCREEN
    // ═══════════════════════════════════════════════════

    @Then("Users list should be displayed")
    public void usersListShouldBeDisplayed() {
        Assert.assertTrue(page().waitForReturnToList(10), "Users list not displayed." + " On screen: " + page().visibleMessages());
    }

    @Then("Add \"+\" button should be visible in Users list")
    public void addButtonShouldBeVisibleInUsersList() {
        Assert.assertTrue(page().isAddButtonVisible(), "Add '+' button not visible in Users list." + " On screen: " + page().visibleMessages());
    }

    @When("User clicks on {string} button in Users list screen")
    public void userClicksButtonInUsersListScreen(String label) {
        // Opens the Add form and recovers if the app shows STALE validation errors from a previous
        // scenario's submission (form not reset by the app — see UserCreatePage.openAddUserFormFresh).
        page().openAddUserFormFresh();
    }

    // ═══════════════════════════════════════════════════
    //  SCREEN PRESENCE
    // ═══════════════════════════════════════════════════

    @Then("{string} screen should be displayed")
    public void screenShouldBeDisplayed(String screenName) {
        switch (screenName) {
            case "Add New User" -> Assert.assertTrue(page().isAddNewUserScreenDisplayed(),
                    "Add New User screen not displayed." + " On screen: " + page().visibleMessages());
            case "Edit User" -> Assert.assertTrue(page().isEditUserScreenDisplayed(),
                    "Edit User screen not displayed." + " On screen: " + page().visibleMessages());
            case "View User" -> Assert.assertTrue(page().isViewUserScreenDisplayed(),
                    "View User screen not displayed." + " On screen: " + page().visibleMessages());
            case "Duplicate User" -> Assert.assertTrue(page().isDuplicateUserScreenDisplayed(),
                    "Duplicate User screen not displayed." + " On screen: " + page().visibleMessages());
            default -> System.out.println("[INFO] Screen check: " + screenName);
        }
    }

    // ═══════════════════════════════════════════════════
    //  FIELD VISIBILITY
    // ═══════════════════════════════════════════════════

    @And("User Name field should be visible")
    public void userNameFieldShouldBeVisible() {
        Assert.assertTrue(page().isUserNameFieldVisible(), "User Name field not visible." + " On screen: " + page().visibleMessages());
    }

    @And("Email ID field should be visible")
    public void emailIdFieldShouldBeVisible() {
        Assert.assertTrue(page().isEmailFieldVisible(), "Email ID field not visible." + " On screen: " + page().visibleMessages());
    }

    @And("Phone No field should be visible")
    public void phoneNoFieldShouldBeVisible() {
        Assert.assertTrue(page().isPhoneFieldVisible(), "Phone No field not visible." + " On screen: " + page().visibleMessages());
    }

    /** These five printed a line and passed whatever the form held. The hint is the only thing
     *  these screens publish, so presence is checked by hint. */
    private void assertFieldOnAddForm(String hint) {
        Assert.assertTrue(page().isAddNewUserScreenDisplayed(),
                "Not on the Add New User screen, so \"" + hint + "\" proves nothing."
                + " On screen: " + page().visibleMessages());
        Assert.assertTrue(page().isFieldVisible(hint),
                "The Add New User form carries no \"" + hint + "\" field."
                + " On screen: " + page().visibleMessages());
    }

    @And("Emergency No field should be visible")
    public void emergencyNoFieldShouldBeVisible() {
        assertFieldOnAddForm("Emergency No");
    }

    @And("Emp Code field should be visible")
    public void empCodeFieldShouldBeVisible() {
        assertFieldOnAddForm("Emp Code");
    }

    @And("Blood Group dropdown should be visible")
    public void bloodGroupDropdownShouldBeVisible() {
        Assert.assertTrue(page().isBloodGroupFieldVisible(), "Blood Group dropdown not visible." + " On screen: " + page().visibleMessages());
    }

    @And("DOB field should be visible")
    public void dobFieldShouldBeVisible() {
        Assert.assertTrue(page().isDOBFieldVisible(), "DOB field not visible." + " On screen: " + page().visibleMessages());
    }

    @And("DOJ field should be visible")
    public void dojFieldShouldBeVisible() {
        Assert.assertTrue(page().isDOJFieldVisible(), "DOJ field not visible." + " On screen: " + page().visibleMessages());
    }

    @And("Address Line I field should be visible")
    public void addressLine1FieldShouldBeVisible() {
        assertFieldOnAddForm("Address Line I");
    }

    @And("Address Line II field should be visible")
    public void addressLine2FieldShouldBeVisible() {
        assertFieldOnAddForm("Address Line II");
    }

    @And("Pin Code field should be visible")
    public void pinCodeFieldShouldBeVisible() {
        assertFieldOnAddForm("Pin Code");
    }

    @And("City field should be visible")
    public void cityFieldShouldBeVisible() {
        Assert.assertTrue(page().isCityFieldVisible(),
                "City field not visible on the Add New User form."
                        + " On screen: " + page().visibleMessages());
    }

    @And("State field should be visible")
    public void stateFieldShouldBeVisible() {
        Assert.assertTrue(page().isStateFieldVisible(),
                "State field not visible on the Add New User form."
                        + " On screen: " + page().visibleMessages());
    }

    @And("Country field should be visible")
    public void countryFieldShouldBeVisible() {
        Assert.assertTrue(page().isCountryFieldVisible(),
                "Country field not visible on the Add New User form."
                        + " On screen: " + page().visibleMessages());
    }

    @And("Roles dropdown should be visible")
    public void rolesDropdownShouldBeVisible() {
        Assert.assertTrue(page().isRolesFieldVisible(), "Roles dropdown not visible." + " On screen: " + page().visibleMessages());
    }

    @And("Submit button should be visible in Add New User screen")
    public void submitButtonShouldBeVisibleInAddNewUserScreen() {
        Assert.assertTrue(page().isSubmitButtonVisible(),
                "Submit button not visible in Add New User screen." + " On screen: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════
    //  MANDATORY FIELD INPUT
    // ═══════════════════════════════════════════════════

    @When("User enters valid User Name")
    public void userEntersValidUserName() {
        String name = DataGenerator.randomUserName();
        context.set(ScenarioContext.USER_NAME, name);
        page().enterUserName(name);
    }

    @When("User enters valid Email ID")
    public void userEntersValidEmailId() {
        String email = DataGenerator.randomEmail();
        GlobalTestData.set(GlobalTestData.USER_EMAIL, email);
        page().enterEmail(email);
    }

    @When("User enters valid Phone No")
    public void userEntersValidPhoneNo() {
        String phone = DataGenerator.randomPhone();
        context.set(ScenarioContext.USER_PHONE, phone);
        GlobalTestData.set(GlobalTestData.USER_PHONE, phone);
        page().enterPhone(phone);
    }

    @When("User selects Blood Group from dropdown")
    public void userSelectsBloodGroupFromDropdown() {
        String group = DataGenerator.randomBloodGroup();
        context.set(ScenarioContext.USER_BLOOD_GROUP, group);
        page().selectBloodGroup(group);
    }

    /** Any role the open list draws, read from the app: roles are set up per customer, and 1.0.25
     *  dropped "Supervisor". The role picked is kept for the View screen's read-back. */
    @When("User selects Role from dropdown")
    public void userSelectsRoleFromDropdown() {
        context.set(ScenarioContext.USER_ROLE, page().selectAnyRoleExcept(null));
    }

    // ═══════════════════════════════════════════════════
    //  OPTIONAL FIELD INPUT
    // ═══════════════════════════════════════════════════

    @And("User enters Emergency No")
    public void userEntersEmergencyNo() {
        page().enterEmergencyNo(DataGenerator.randomPhone());
    }

    @And("User enters valid 10-digit Emergency No")
    public void userEntersValid10DigitEmergencyNo() {
        page().enterEmergencyNo(DataGenerator.randomPhone());
    }

    @And("User enters Emp Code")
    public void userEntersEmpCode() {
        page().enterEmpCode(DataGenerator.randomEmpCode());
    }

    @And("User enters DOB")
    public void userEntersDOB() {
        String[] dob = DataGenerator.dobForPicker();
        page().enterDOB(dob[0], dob[1], dob[2]);
        context.set("DOB_ENTERED", "true");
    }

    @And("User enters DOJ")
    public void userEntersDOJ() {
        String[] doj = DataGenerator.dojForPicker();
        page().enterDOJ(doj[0], doj[1], doj[2]);
    }

    @And("User enters valid DOB less than DOJ")
    public void userEntersValidDOBLessThanDOJ() {
        String[] dob = DataGenerator.dobForPicker();
        page().enterDOB(dob[0], dob[1], dob[2]);
        context.set("DOB_ENTERED", "true");
    }

    @And("User enters valid DOJ greater than DOB")
    public void userEntersValidDOJGreaterThanDOB() {
        String[] doj = DataGenerator.dojForPicker();
        page().enterDOJ(doj[0], doj[1], doj[2]);
    }

    @And("User enters Address Line I")
    public void userEntersAddressLine1() {
        page().enterAddress1(DataGenerator.randomAddress());
    }

    @And("User enters Address Line II")
    public void userEntersAddressLine2() {
        page().enterAddress2("Near Main Road");
    }

    @And("User enters valid 6-digit Pin Code")
    public void userEntersValid6DigitPinCode() {
        page().enterPinCode(DataGenerator.randomPinCode());
    }

    @And("User enters Pin Code")
    public void userEntersPinCode() {
        page().enterPinCode(DataGenerator.randomPinCode());
    }

    @And("User enters City")
    public void userEntersCity() {
        page().enterCity("Bangalore");
    }

    @And("User enters State")
    public void userEntersState() {
        page().enterState("Karnataka");
    }

    @And("User enters Country")
    public void userEntersCountry() {
        page().enterCountry("India");
    }

    // ═══════════════════════════════════════════════════
    //  LEAVE EMPTY (no-ops — fields are optional)
    // ═══════════════════════════════════════════════════

    @When("User leaves User Name empty")
    public void userLeavesUserNameEmpty() { /* intentional no-op */ }

    @When("User leaves Email ID empty")
    public void userLeavesEmailIdEmpty() { /* intentional no-op */ }

    @When("User leaves Phone No empty")
    public void userLeavesPhoneNoEmpty() { /* intentional no-op */ }

    @And("User does not select Blood Group")
    public void userDoesNotSelectBloodGroup() { /* intentional no-op */ }

    @And("User does not select Role")
    public void userDoesNotSelectRole() { /* intentional no-op */ }

    @And("User leaves Emergency No empty")
    public void userLeavesEmergencyNoEmpty() { /* intentional no-op */ }

    @And("User leaves Emp Code empty")
    public void userLeavesEmpCodeEmpty() { /* intentional no-op */ }

    @And("User leaves DOB empty")
    public void userLeavesDOBEmpty() { /* intentional no-op */ }

    @And("User leaves DOJ empty")
    public void userLeavesDOJEmpty() { /* intentional no-op */ }

    @And("User leaves Address Line I empty")
    public void userLeavesAddressLine1Empty() { /* intentional no-op */ }

    @And("User leaves Address Line II empty")
    public void userLeavesAddressLine2Empty() { /* intentional no-op */ }

    @And("User leaves Pin Code empty")
    public void userLeavesPinCodeEmpty() { /* intentional no-op */ }

    @And("User leaves City empty")
    public void userLeavesCityEmpty() { /* intentional no-op */ }

    @And("User leaves State empty")
    public void userLeavesStateEmpty() { /* intentional no-op */ }

    @And("User leaves Country empty")
    public void userLeavesCountryEmpty() { /* intentional no-op */ }

    // ═══════════════════════════════════════════════════
    //  INVALID / EDGE-CASE INPUT
    // ═══════════════════════════════════════════════════

    @When("User enters User Name with leading and trailing spaces")
    public void userEntersUserNameWithLeadingAndTrailingSpaces() {
        String name = DataGenerator.randomUserName();
        context.set(ScenarioContext.USER_NAME, name);
        page().enterUserName("  " + name + "  ");
    }

    @When("User enters only spaces in User Name field")
    public void userEntersOnlySpacesInUserNameField() {
        page().enterUserName("     ");
    }

    @When("User enters invalid Email ID format")
    public void userEntersInvalidEmailIdFormat() {
        page().enterEmail("invalid-email-format");
    }

    @When("User enters existing Email ID")
    public void userEntersExistingEmailId() {
        // Use the email from the most recently CREATED user (set only on success, not on validation failures)
        String email = GlobalTestData.get(GlobalTestData.CONFIRMED_USER_EMAIL);
        // No fallback address. "existing@apms.ai" is a duplicate only if someone happens to hold
        // it; when nobody does, the app accepts the form and the scenario passes on a creation.
        Assert.assertNotNull(email,
                "No User has been created in this run, so there is no Email ID known to exist and"
                + " nothing for the app to reject as a duplicate. Run a creation scenario first.");
        page().enterEmail(email);
    }

    @When("User enters only spaces in Email ID field")
    public void userEntersOnlySpacesInEmailIdField() {
        page().enterEmail("     ");
    }

    @When("User enters existing Phone No")
    public void userEntersExistingPhoneNo() {
        // The number of the most recently CREATED user, exactly as the duplicate-email step takes
        // its address. This was the literal "9000000001", which is a duplicate only if some user
        // happens to hold it — so the scenario proved nothing whenever no one did.
        String phone = GlobalTestData.get(GlobalTestData.CONFIRMED_USER_PHONE);
        Assert.assertNotNull(phone,
                "No User has been created in this run, so there is no Phone No known to exist and"
                + " nothing for the app to reject as a duplicate. Run a creation scenario first.");
        page().enterPhone(phone);
    }

    @When("User enters Phone No with less than 10 digits")
    public void userEntersPhoneNoWithLessThan10Digits() {
        page().enterPhone("98765");
    }

    @When("User enters non-numeric value in Phone No field")
    public void userEntersNonNumericValueInPhoneNoField() {
        // Numeric keyboard is enforced — attempt non-numeric entry will result in empty field
        page().enterPhone("ABCDE");
    }

    @When("User enters only spaces in Phone No field")
    public void userEntersOnlySpacesInPhoneNoField() {
        page().enterPhone("     ");
    }

    // ═══════════════════════════════════════════════════
    //  PHONE NO — FIELD CONSTRAINT
    // ═══════════════════════════════════════════════════

    @When("User attempts to enter more than 10 digits in Phone No field")
    public void userAttemptsToEnterMoreThan10DigitsInPhoneNoField() {
        page().enterPhone("12345678901234"); // 14 digits — field should cap at 10
    }

    @Then("Phone No field should not accept more than 10 digits")
    public void phoneNoFieldShouldNotAcceptMoreThan10Digits() {
        // Two ways this used to pass without proving anything: a null value — the field
        // could not even be read — counted as success, and so did a field that kept
        // NOTHING, because 0 is also "no more than 10". The cap means exactly 10 survive.
        String value = page().getEditTextValue("Phone No *");
        Assert.assertNotNull(value,
                "Phone No could not be read after typing 14 digits, so its cap was never tested."
                + " On screen: " + page().visibleMessages());
        Assert.assertEquals(value.length(), 10,
                "Phone No holds \"" + value + "\" (" + value.length() + " characters) after 14 digits"
                + " were typed; the field caps at 10.");
    }

    @Then("Phone No field should contain exactly 10 digits")
    public void phoneNoFieldShouldContainExactly10Digits() {
        // "Treat null as constraint enforced" skipped the assertion whenever the field could not
        // be read, so an empty Phone No passed a step that exists to prove it holds ten digits.
        // The cap step above reads this same field and asserts on its length.
        String value = page().getEditTextValue("Phone No *");
        Assert.assertNotNull(value,
                "Phone No could not be read, so its contents were never checked."
                + " On screen: " + page().visibleMessages());
        Assert.assertEquals(value.length(), 10,
                "Phone No holds \"" + value + "\" (" + value.length()
                + " characters); exactly 10 were expected.");
    }

    // ═══════════════════════════════════════════════════
    //  EMERGENCY NO — FIELD CONSTRAINT
    // ═══════════════════════════════════════════════════

    @When("User taps on Emergency No field")
    public void userTapsOnEmergencyNoField() {
        page().tapEmergencyNoField();
    }

    @When("User enters Emergency No with less than 10 digits")
    public void userEntersEmergencyNoWithLessThan10Digits() {
        page().enterEmergencyNo("98765");
    }

    @When("User attempts to enter more than 10 digits in Emergency No field")
    public void userAttemptsToEnterMoreThan10DigitsInEmergencyNoField() {
        page().enterEmergencyNo("12345678901234"); // field should cap at 10
    }

    /** The keyboard's type cannot be read, but what the field KEEPS can: a numeric-only field
     *  drops the letters out of a mixed string. */
    @Then("Emergency No field should show numeric keyboard only")
    public void emergencyNoFieldShouldShowNumericKeyboardOnly() {
        assertNumericOnly("Emergency No");
    }

    @Then("Emergency No field should not accept more than 10 digits")
    public void emergencyNoFieldShouldNotAcceptMoreThan10Digits() {
        // Two ways this used to pass without proving anything: a null value — the field
        // could not even be read — counted as success, and so did a field that kept
        // NOTHING, because 0 is also "no more than 10". The cap means exactly 10 survive.
        String value = page().getEditTextValue("Emergency No");
        Assert.assertNotNull(value,
                "Emergency No could not be read after typing 14 digits, so its cap was never tested."
                + " On screen: " + page().visibleMessages());
        Assert.assertEquals(value.length(), 10,
                "Emergency No holds \"" + value + "\" (" + value.length() + " characters) after 14 digits"
                + " were typed; the field caps at 10.");
    }

    @Then("Emergency No field should contain exactly 10 digits")
    public void emergencyNoFieldShouldContainExactly10Digits() {
        // The early return here — "treat null as constraint enforced" — meant an unreadable or
        // empty field passed this step without the assertion ever running. The step above reads
        // the same field and asserts on its length, so the value is plainly readable.
        String value = page().getEditTextValue("Emergency No");
        Assert.assertNotNull(value,
                "Emergency No could not be read, so its contents were never checked."
                + " On screen: " + page().visibleMessages());
        Assert.assertEquals(value.length(), 10,
                "Emergency No holds \"" + value + "\" (" + value.length()
                + " characters); exactly 10 were expected.");
    }

    @Then("emergency number format validation error should be displayed")
    public void emergencyNumberFormatValidationErrorShouldBeDisplayed() {
        // The message has to name THIS field — a broad match lets another field's complaint
        // satisfy this step.
        Assert.assertTrue(page().isValidationMessageDisplayed("Emergency"),
                "No validation message naming Emergency No is on the form. The app is showing: \""
                + page().firstValidationMessage() + "\". On screen: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════
    //  PIN CODE — FIELD CONSTRAINT
    // ═══════════════════════════════════════════════════

    @When("User taps on Pin Code field")
    public void userTapsOnPinCodeField() {
        page().tapPinCodeField();
    }

    @When("User enters Pin Code with less than 6 digits")
    public void userEntersPinCodeWithLessThan6Digits() {
        page().enterPinCode("123");
    }

    @When("User attempts to enter more than 6 digits in Pin Code field")
    public void userAttemptsToEnterMoreThan6DigitsInPinCodeField() {
        page().enterPinCode("1234567890"); // 10 digits — field should cap at 6
    }

    @Then("Pin Code field should not accept more than 6 digits")
    public void pinCodeFieldShouldNotAcceptMoreThan6Digits() {
        // Two ways this used to pass without proving anything: a null value — the field
        // could not even be read — counted as success, and so did a field that kept
        // NOTHING, because 0 is also "no more than 6". The cap means exactly 6 survive.
        String value = page().getEditTextValue("Pin Code");
        Assert.assertNotNull(value,
                "Pin Code could not be read after typing 10 digits, so its cap was never tested."
                + " On screen: " + page().visibleMessages());
        Assert.assertEquals(value.length(), 6,
                "Pin Code holds \"" + value + "\" (" + value.length() + " characters) after 10 digits"
                + " were typed; the field caps at 6.");
    }

    @Then("Pin Code field should contain exactly 6 digits")
    public void pinCodeFieldShouldContainExactly6Digits() {
        // Same skipped assertion as Phone No: an unreadable or empty field returned early and
        // the step passed. "The previous step already confirmed it" is not true either — that
        // step checked an upper bound, which an empty field also satisfies.
        String value = page().getEditTextValue("Pin Code");
        Assert.assertNotNull(value,
                "Pin Code could not be read, so its contents were never checked."
                + " On screen: " + page().visibleMessages());
        Assert.assertEquals(value.length(), 6,
                "Pin Code holds \"" + value + "\" (" + value.length()
                + " characters); exactly 6 were expected.");
    }

    @Then("Pin Code field should show numeric keyboard only")
    public void pinCodeFieldShouldShowNumericKeyboardOnly() {
        assertNumericOnly("Pin Code");
    }

    @Then("pin code format validation error should be displayed")
    public void pinCodeFormatValidationErrorShouldBeDisplayed() {
        // The Edit screen answers a short Pin Code with "Pin code must be 6 digits"; the Add form
        // uses the same field. Matching on the field name keeps this strict without pinning the
        // exact sentence, and the failure prints whatever the app did say.
        Assert.assertTrue(page().isValidationMessageDisplayed("Pin code"),
                "No validation message naming Pin Code is on the form. The app is showing: \""
                + page().firstValidationMessage() + "\". On screen: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════
    //  DATE FIELDS
    // ═══════════════════════════════════════════════════

    @When("User clicks on DOB field")
    public void userClicksOnDOBField() {
        page().clickDOBField();
    }

    @When("User clicks on DOJ field without selecting DOB first")
    public void userClicksOnDOJFieldWithoutSelectingDOBFirst() {
        page().clickDOJField();
    }

    @Then("date picker should be displayed for DOB")
    public void datePickerShouldBeDisplayedForDOB() {
        Assert.assertTrue(page().isDatePickerVisible(),
                "Date picker not displayed after clicking DOB field." + " On screen: " + page().visibleMessages());
    }

    @Then("date picker should not be displayed for DOJ")
    public void datePickerShouldNotBeDisplayedForDOJ() {
        Assert.assertFalse(page().isDatePickerVisible(),
                "Date picker appeared for DOJ without DOB — expected toast instead");
    }

    @Then("{string} toast should be displayed")
    public void toastShouldBeDisplayed(String toastMessage) {
        Assert.assertTrue(page().isToastDisplayed(toastMessage),
                "Toast not displayed: " + toastMessage);
        // Wait for toast to auto-dismiss before next step — toast overlaps the back arrow button
        page().waitForToastGone(toastMessage);
    }

    @Then("DOJ date picker should not open")
    public void dojDatePickerShouldNotOpen() {
        Assert.assertFalse(page().isDatePickerVisible(),
                "DOJ date picker should not open when DOB is not selected");
    }

    @Then("DOJ validation error should be displayed below DOJ field")
    public void dojValidationErrorShouldBeDisplayedBelowDOJField() {
        Assert.assertTrue(page().isDOJValidationErrorDisplayed(),
                "DOJ validation error not shown below DOJ field after submitting DOB without DOJ." + " On screen: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════
    //  DROPDOWN INTERACTION
    // ═══════════════════════════════════════════════════

    @When("User clicks on Blood Group dropdown")
    public void userClicksOnBloodGroupDropdown() {
        page().clickBloodGroupDropdown();
    }

    @Then("Blood Group options list should be displayed")
    public void bloodGroupOptionsListShouldBeDisplayed() {
        Assert.assertTrue(page().isDropdownOptionsVisible(),
                "Blood Group options list not displayed." + " On screen: " + page().visibleMessages());
    }

    @Then("User should be able to select one Blood Group value")
    public void userShouldBeAbleToSelectOneBloodGroupValue() {
        // Dropdown is already open from the previous step — select directly without re-clicking trigger
        page().selectFromOpenDropdown("A+");
        Assert.assertEquals(page().getSelectedBloodGroup(), "A+",
                "The Blood Group control did not take the selection.");
    }

    @When("User clicks on Roles dropdown")
    public void userClicksOnRolesDropdown() {
        page().clickRolesDropdown();
    }

    @Then("Roles options list should be displayed")
    public void rolesOptionsListShouldBeDisplayed() {
        Assert.assertTrue(page().isDropdownOptionsVisible(), "Roles options list not displayed." + " On screen: " + page().visibleMessages());
    }

    /** The roles are read off the open list, dragged to its end (1.0.25: 9 roles, about five drawn). */
    @And("User reads every role in the Roles list, scrolling to its end")
    public void userReadsEveryRoleInTheRolesList() {
        List<String> roles = page().roleOptionLabels();
        Assert.assertFalse(roles.isEmpty(), "Add New User > Roles: the list opened with no role in it."
                + " On screen: " + page().visibleMessages());
        context.set(ScenarioContext.USER_ROLES_OFFERED, roles);
    }

    @SuppressWarnings("unchecked")
    private List<String> rolesOffered() {
        Object roles = context.get(ScenarioContext.USER_ROLES_OFFERED);
        Assert.assertNotNull(roles, "No step read the roles of the Roles list first.");
        return (List<String>) roles;
    }

    @When("User selects the last role of the Roles list")
    public void userSelectsTheLastRoleOfTheRolesList() {
        List<String> roles = rolesOffered();
        String last = roles.get(roles.size() - 1);
        page().pickRoleInOpenList(last);
        context.set(ScenarioContext.USER_ROLE, last);
    }

    @When("User selects the first role of the Roles list")
    public void userSelectsTheFirstRoleOfTheRolesList() {
        String first = rolesOffered().get(0);
        page().pickRoleInOpenList(first);
        context.set(ScenarioContext.USER_ROLE, first);
    }

    @Then("the Roles field should show only the role selected")
    public void theRolesFieldShouldShowOnlyTheRoleSelected() {
        String expected = context.getString(ScenarioContext.USER_ROLE);
        String shown = page().getSelectedRole();
        Assert.assertEquals(shown, expected, "Add New User > Roles: expected the field to read \"" + expected
                + "\" (one role: the list takes a single choice), the field reads \"" + shown + "\".");
    }

    @And("User closes the Roles list without picking a role")
    public void userClosesTheRolesListWithoutPickingARole() {
        page().closeRolesListWithoutPicking();
    }

    /** The Filter lists the roles the Users have (1.0.25: 6 of the 9 roles), so each chip is checked
     *  against the Roles list of the Add New User form rather than against fixed names. */
    @Then("every Role chip of the Users Filter should be a role the Roles list offers")
    public void everyRoleChipShouldBeARoleTheRolesListOffers() {
        List<String> roles = rolesOffered();
        List<String> chips = page().userFilterChipLabelsOf("Role");
        Assert.assertFalse(chips.isEmpty(), "Users > Filter: the \"Role\" group holds no chip."
                + " On screen: " + page().visibleMessages());
        List<String> unknown = new java.util.ArrayList<>(chips);
        unknown.removeAll(roles);
        Assert.assertTrue(unknown.isEmpty(), "Users > Filter: the Role chips " + unknown
                + " are not roles the Add New User form offers " + roles + ". All Role chips: " + chips);
    }

    // ═══════════════════════════════════════════════════
    //  SUBMIT / BACK NAVIGATION
    // ═══════════════════════════════════════════════════

    @When("User clicks Submit button in Add New User screen")
    public void userClicksSubmitButtonInAddNewUserScreen() {
        page().clickSubmitButton();
    }

    @When("User clicks Submit button multiple times quickly in Add New User screen")
    public void userClicksSubmitButtonMultipleTimesQuicklyInAddNewUserScreen() {
        page().clickSubmitButton();
        page().clickSubmitButton();
        page().clickSubmitButton();
    }

    @When("User clicks back arrow in Add New User screen")
    public void userClicksBackArrowInAddNewUserScreen() {
        page().pressBackArrow();
    }

    @When("User clicks on \"Yes, Exit\" button on the confirmation popup")
    public void userClicksOnYesExitButtonOnTheConfirmationPopup() {
        page().clickYesExitButton();
    }

    // ═══════════════════════════════════════════════════
    //  SUCCESS / NAVIGATION OUTCOMES
    // ═══════════════════════════════════════════════════

    @Then("User should be created successfully")
    public void userShouldBeCreatedSuccessfully() {
        Assert.assertTrue(page().waitForCreateSuccess(45),
                "User creation failed — still on Add New User screen or no success indicator."
                        + " On screen: " + page().visibleMessages());
        String name = context.getString(ScenarioContext.USER_NAME);
        if (name != null) {
            GlobalEntityStore.setLatestName(GlobalEntityStore.USER, name);
            GlobalTestData.set(GlobalTestData.USER_NAME, name);
        }
        // Promote current email to CONFIRMED only when user is actually created —
        // prevents validation-error scenarios from overwriting the usable duplicate-check email
        String email = GlobalTestData.get(GlobalTestData.USER_EMAIL);
        if (email != null) GlobalTestData.set(GlobalTestData.CONFIRMED_USER_EMAIL, email);
        String phone = GlobalTestData.get(GlobalTestData.USER_PHONE);
        if (phone != null) GlobalTestData.set(GlobalTestData.CONFIRMED_USER_PHONE, phone);
    }

    @And("newly created User should be visible in Users list screen")
    public void newlyCreatedUserShouldBeVisibleInUsersListScreen() {
        String name = context.getString(ScenarioContext.USER_NAME);
        Assert.assertNotNull(name, "User name not found in scenario context." + " On screen: " + page().visibleMessages());
        page().searchRecord(name);
        Assert.assertNotNull(page().getRecordByName(name),
                "Newly created User not found in list: " + name);
        page().exitSearch();
    }

    @Then("User should be navigate into {string} list")
    public void userShouldBeNavigateIntoList(String listName) {
        Assert.assertTrue(page().verifyReturnedToList(),
                "Not navigated back to " + listName + " list");
    }

    @Then("screen should be closed without saving User data")
    public void screenShouldBeClosedWithoutSavingUserData() {
        Assert.assertTrue(page().verifyReturnedToList(),
                "Add New User screen not closed after tapping Yes, Exit");
    }

    // ═══════════════════════════════════════════════════
    //  VALIDATION ERROR ASSERTIONS
    // ═══════════════════════════════════════════════════

    /** Checks for THE named message. This used to assert only that SOME validation-shaped text
     *  was on screen, so "Email ID is required" passed while the app complained about the phone. */
    @Then("{string} should be displayed")
    public void validationMessageShouldBeDisplayed(String message) {
        Assert.assertTrue(page().isValidationMessageDisplayed(message),
                "Expected validation message not displayed: \"" + message + "\"."
                        + " On screen: " + page().visibleMessages());
    }

    @Then("email format validation error should be displayed")
    public void emailFormatValidationErrorShouldBeDisplayed() {
        Assert.assertTrue(page().isInvalidEmailErrorDisplayed(),
                "Email format validation error not displayed." + " On screen: " + page().visibleMessages());
    }

    @Then("duplicate Email ID error should be displayed")
    public void duplicateEmailIdErrorShouldBeDisplayed() {
        Assert.assertTrue(page().isDuplicateEmailErrorDisplayed(),
                "Duplicate Email ID error not displayed. The app answered the Submit with: "
                + page().submitAnswer() + ". On screen now: " + page().visibleMessages());
    }

    @Then("duplicate Phone No error should be displayed")
    public void duplicatePhoneNoErrorShouldBeDisplayed() {
        Assert.assertTrue(page().isDuplicatePhoneErrorDisplayed(),
                "Duplicate Phone No error not displayed. The app answered the Submit with: "
                + page().submitAnswer() + ". On screen now: " + page().visibleMessages());
    }

    @Then("phone number format validation error should be displayed")
    public void phoneNumberFormatValidationErrorShouldBeDisplayed() {
        Assert.assertTrue(page().isPhoneValidationErrorDisplayed(),
                "Phone number format validation error not displayed." + " On screen: " + page().visibleMessages());
    }

    @Then("system should trim spaces and create User successfully")
    public void systemShouldTrimSpacesAndCreateUserSuccessfully() {
        Assert.assertTrue(page().waitForCreateSuccess(30),
                "User not created after trimming spaces from User Name." + " On screen: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════
    //  EDGE CASES
    // ═══════════════════════════════════════════════════

    @Then("system should prevent duplicate User creation")
    public void systemShouldPreventDuplicateUserCreation() {
        Assert.assertTrue(page().waitForReturnToList(20),
                "Duplicate User may have been created — check list");
    }

    /** Scrolling is only proved by the form showing something it was not showing before. */
    @Then("user should be able to scroll the Add New User form")
    public void userShouldBeAbleToScrollTheAddNewUserForm() {
        Assert.assertTrue(page().isAddNewUserScreenDisplayed(),
                "Not on the Add New User screen. On screen: " + page().visibleMessages());
        // The form keeps whatever scroll position the step before left it at, so start
        // from the top — otherwise Country can already be on screen and the test proves
        // nothing, or fails for a reason that has nothing to do with scrolling.
        page().scrollFormToTop();
        Assert.assertFalse(page().isFieldPresentWithoutScrolling("Country"),
                "Country is on screen with the form scrolled to the top, so reaching it"
                + " proves no scrolling happened.");
        Assert.assertTrue(page().isFieldVisible("Country"),
                "Scrolling the Add New User form never brought the Country field into view.");
    }

    // ═══════════════════════════════════════════════════
    //  UI VALIDATION
    // ═══════════════════════════════════════════════════

    /** Every field sits inside the screen and they run down the page in order — the overflow a
     *  tree read can actually refute, and the one that breaks tap coordinates elsewhere. */
    @And("all Add New User fields should be aligned properly")
    public void allAddNewUserFieldsShouldBeAlignedProperly() {
        Assert.assertTrue(page().isAddNewUserScreenDisplayed(),
                "Not on the Add New User screen. On screen: " + page().visibleMessages());
        int screenWidth = driver.manage().window().getSize().getWidth();
        page().scrollFormToTop();
        java.util.List<java.util.Map<String, Integer>> boxes = page().renderedFieldBoxes();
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

    /** Proves a field is numeric-only by the KEYPAD it opens — sendKeys bypasses the IME, so
     *  typing letters into it proves nothing about what a user can do. */
    private void assertNumericOnly(String hint) {
        // Tapped only when its keyboard is not up yet: a second tap on a focused field raises the "Paste" bubble.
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

    /** Checks the value carried against a label on EVERY rendered row, not just the first. */
    private void assertEveryRowCarries(String label) {
        Assert.assertTrue(page().waitForUserRows(),
                "The Users list rendered no rows. On screen: " + page().visibleMessages());
        List<String> values = page().valuesLabelled(label);
        for (int i = 0; i < values.size(); i++) {
            Assert.assertFalse(values.get(i).isEmpty(),
                    "Row " + (i + 1) + " carries no \"" + label + "\". All rows: " + values);
        }
    }

    @And("each User record should show User ID")
    public void eachUserRecordShouldShowUserId() {
        Assert.assertTrue(page().waitForUserRows(),
                "The Users list rendered no rows. On screen: " + page().visibleMessages());
        List<String> codes = page().renderedUserCodes();
        for (String code : codes) {
            Assert.assertTrue(code.matches("#[A-Z]+[0-9]+"),
                    "A row leads with \"" + code + "\", which is not a User ID. All: " + codes);
        }
    }

    @And("each User record should show User Name")
    public void eachUserRecordShouldShowUserName() {
        Assert.assertTrue(page().waitForUserRows(),
                "The Users list rendered no rows. On screen: " + page().visibleMessages());
        List<String> names = page().renderedUserNames();
        Assert.assertEquals(names.size(), page().renderedUserRowCount(),
                "Only " + names.size() + " of " + page().renderedUserRowCount()
                + " rendered rows carry a name: " + names);
    }

    @And("each User record should show Email ID")
    public void eachUserRecordShouldShowEmailId() { assertEveryRowCarries("Email"); }

    @And("each User record should show Phone No")
    public void eachUserRecordShouldShowPhoneNo() { assertEveryRowCarries("Phone No"); }

    @And("each User record should show Role")
    public void eachUserRecordShouldShowRole() { assertEveryRowCarries("Role"); }

    /** A row publishes its status as the bare word Active or Inactive, with no "Status" label in
     *  front of it the way the phone, email and role have. */
    @And("each User record should show Status")
    public void eachUserRecordShouldShowStatus() {
        Assert.assertTrue(page().waitForUserRows(),
                "The Users list rendered no rows. On screen: " + page().visibleMessages());
        List<String> statuses = page().statusOnEachRow();
        for (int i = 0; i < statuses.size(); i++) {
            Assert.assertFalse(statuses.get(i).isEmpty(),
                    "Row " + (i + 1) + " shows neither Active nor Inactive. All rows: " + statuses);
        }
    }
}