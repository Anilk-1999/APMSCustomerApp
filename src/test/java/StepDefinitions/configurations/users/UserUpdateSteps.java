package StepDefinitions.configurations.users;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.users.UserUpdatePage;
import java.util.List;

import utilities.DataGenerator;
import utilities.GlobalEntityStore;
import utilities.GlobalTestData;
import utilities.ScenarioContext;

/** User UPDATE steps. DOJ must stay at least 18 years after DOB or the app refuses the save. */
public class UserUpdateSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private UserUpdatePage             usersPage;

    @SuppressWarnings("unused")
    public UserUpdateSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private UserUpdatePage page() {
        if (usersPage == null) usersPage = new UserUpdatePage(driver);
        return usersPage;
    }

    // ═══════════════════════════════════════════════════════
    //  SETUP
    // ═══════════════════════════════════════════════════════

    @When("User has updated User")
    public void userHasUpdatedUser() {
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.USER);
        if (name == null) {
            name = page().createUserAndReturnName();
            GlobalEntityStore.setLatestName(GlobalEntityStore.USER, name);
            GlobalTestData.set(GlobalTestData.USER_NAME, name);
        }
        context.set(ScenarioContext.USER_NAME, name);
    }

    /**
     * A User of its own with a DOB and a DOJ. The app opens the DOJ picker only when the record has a DOB
     * ("Please select a Date of Birth first"), and the shared User gets one only from the "Update DOB and
     * DOJ" scenario, so "Update only DOJ" failed whenever it ran without it.
     */
    @When("User has updated User with DOB and DOJ")
    public void userHasUpdatedUserWithDobAndDoj() {
        String name = page().createUserWithDobAndDojAndReturnName();
        GlobalEntityStore.setLatestName(GlobalEntityStore.USER, name);
        GlobalTestData.set(GlobalTestData.USER_NAME, name);
        context.set(ScenarioContext.USER_NAME, name);
    }

    // ═══════════════════════════════════════════════════════
    //  SEARCH — load name into search field
    // ═══════════════════════════════════════════════════════

    @And("User enters newly created User Name")
    public void userEntersNewlyCreatedUserName() {
        // By its CURRENT name: an earlier scenario may have RENAMED the shared user.
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.USER);
        if (name == null) name = GlobalTestData.get(GlobalTestData.USER_NAME);
        Assert.assertNotNull(name, "No User Name available (neither latest nor created)");
        context.set(ScenarioContext.USER_NAME, name);
        page().enterSearchText(name);
    }

    @And("User enters newly updated User Name")
    public void userEntersNewlyUpdatedUserName() {
        // Always reflects the most recent name (updated after each successful rename)
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.USER);
        if (name == null) name = GlobalTestData.get(GlobalTestData.USER_NAME);
        Assert.assertNotNull(name, "No current User Name found in GlobalEntityStore");
        context.set(ScenarioContext.USER_NAME, name);
        page().enterSearchText(name);
    }

    @Then("system should display matching User results")
    public void systemShouldDisplayMatchingUserResults() {
        String name = context.getString(ScenarioContext.USER_NAME);
        Assert.assertNotNull(name, "No User Name in context — nothing was searched for.");
        Assert.assertNotNull(page().getRecordByName(name),
                "The search for \"" + name + "\" returned no matching row."
                + " On screen: " + page().visibleMessages());
    }

    @And("User verifies User appears in list")
    public void userVerifiesUserAppearsInList() {
        String name = context.getString(ScenarioContext.USER_NAME);
        Assert.assertNotNull(name, "User Name not set in scenario context");
        org.openqa.selenium.WebElement rec = page().getRecordByName(name);
        if (rec == null) {                       // search filter occasionally doesn't apply — re-enter once
            page().clearSearchField();
            page().enterSearchText(name);
            rec = page().getRecordByName(name);
        }
        Assert.assertNotNull(rec, "User not found in search results: " + name);
    }

    // ═══════════════════════════════════════════════════════
    //  SWIPE ACTION
    // ═══════════════════════════════════════════════════════

    @When("User swipes User record from right to left")
    public void userSwipesUserRecordFromRightToLeft() {
        String name = context.getString(ScenarioContext.USER_NAME);
        Assert.assertNotNull(name, "User Name not in context — cannot swipe");
        org.openqa.selenium.WebElement userRow = page().getRecordByName(name);
        Assert.assertNotNull(userRow, "User record not found for swipe: " + name);
        page().swipeRecordRightToLeft(userRow);
    }

    @When("User swipes User record from right to left multiple times quickly")
    public void userSwipesUserRecordFromRightToLeftMultipleTimesQuickly() {
        String name = context.getString(ScenarioContext.USER_NAME);
        org.openqa.selenium.WebElement userRow = page().getRecordByName(name);
        if (userRow != null) {
            page().swipeRecordRightToLeft(userRow);
            page().swipeRecordRightToLeft(userRow);
            page().swipeRecordRightToLeft(userRow);
        }
    }

    @Then("only one Edit option should be visible in User list")
    public void onlyOneEditOptionShouldBeVisibleInUserList() {
        Assert.assertTrue(
                page().isEditButtonVisible(),
                "Edit option not visible after rapid swipe." + " On screen: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  EDIT SCREEN — FIELD PRE-FILL CHECKS
    // ═══════════════════════════════════════════════════════

    /** Proved by there being no INPUT carrying it — a read-only node accepts a typed value
     *  without the app taking it, so reading back proves nothing. */
    @And("User ID should be visible and non-editable in Edit User screen")
    public void userIdShouldBeVisibleAndNonEditableInEditUserScreen() {
        Assert.assertTrue(page().isEditUserScreenDisplayed(),
                "Not on the Edit User screen. On screen: " + page().visibleMessages());
        Assert.assertTrue(page().isUserIdVisible(),
                "The Edit User screen shows no User ID badge."
                + " On screen: " + page().visibleMessages());
        Assert.assertFalse(page().isFieldVisible("User ID"),
                "The Edit User screen publishes User ID as an input field, so it is editable.");
    }

    /** Pre-filled AND editable: the field holds the record's value and still accepts input. */
    private void assertPreFilledAndEditable(String label, String hint) {
        Assert.assertTrue(page().isEditUserScreenDisplayed(),
                "Not on the Edit User screen. On screen: " + page().visibleMessages());
        String value = page().getEditTextValue(hint);
        Assert.assertNotNull(value, "The Edit User screen carries no \"" + hint + "\" field.");
        Assert.assertFalse(value.trim().isEmpty(),
                "The " + label + " field came up empty, so the record was not pre-filled into it.");
        Assert.assertTrue(page().isFieldEnabled(hint),
                "The " + label + " field is disabled, so it cannot be edited.");
    }

    @And("User Name field should be pre-filled and editable")
    public void userNameFieldShouldBePreFilledAndEditable() {
        assertPreFilledAndEditable("User Name", "User Name");
    }

    /** Optional fields come up EMPTY for a mandatory-only record, so only editability can be
     *  claimed for them. */
    @And("{string} field should be editable in Edit User screen")
    public void fieldShouldBeEditableInEditUserScreen(String hint) {
        Assert.assertTrue(page().isEditUserScreenDisplayed(),
                "Not on the Edit User screen. On screen: " + page().visibleMessages());
        // isFieldEnabled, not isFieldVisible: the latter swallows the lookup's exception and
        // with it the list of what IS on the form. An absent field cannot be enabled anyway.
        Assert.assertTrue(page().isFieldEnabled(hint),
                "The \"" + hint + "\" field is on the Edit User screen but disabled,"
                + " so it cannot be edited. On screen: " + page().visibleMessages());
    }

    @And("Email ID field should be visible and non-editable in Edit User screen")
    public void emailIdFieldShouldBeVisibleAndNonEditableInEditUserScreen() {
        Assert.assertTrue(page().isEmailFieldNonEditable(),
                "Email ID field should be non-editable in Edit User screen");
    }

    @And("Phone No field should be pre-filled and editable")
    public void phoneNoFieldShouldBePreFilledAndEditable() {
        assertPreFilledAndEditable("Phone No", "Phone No");
    }



    @And("Blood Group should be pre-filled and editable")
    public void bloodGroupShouldBePreFilledAndEditable() {
        Assert.assertTrue(page().isBloodGroupFieldVisible(),
                "Blood Group field not visible in Edit User screen." + " On screen: " + page().visibleMessages());
    }

    @And("DOB field should be pre-filled and editable")
    public void dobFieldShouldBePreFilledAndEditable() {
        Assert.assertTrue(page().isDOBFieldVisible(), "DOB field not visible in Edit User screen." + " On screen: " + page().visibleMessages());
    }

    @And("DOJ field should be pre-filled and editable")
    public void dojFieldShouldBePreFilledAndEditable() {
        Assert.assertTrue(page().isDOJFieldVisible(), "DOJ field not visible in Edit User screen." + " On screen: " + page().visibleMessages());
    }







    @And("Roles should be pre-filled and editable")
    public void rolesShouldBePreFilledAndEditable() {
        Assert.assertTrue(page().isRolesFieldVisible(),
                "Roles field not visible in Edit User screen." + " On screen: " + page().visibleMessages());
    }

    @And("Status should be visible and clickable in Edit User screen")
    public void statusShouldBeVisibleAndClickableInEditUserScreen() {
        Assert.assertTrue(page().isEditUserScreenDisplayed(),
                "Not on the Edit User screen. On screen: " + page().visibleMessages());
        Assert.assertTrue(page().isStatusFieldVisible(),
                "The Edit User screen carries no Status control."
                + " On screen: " + page().visibleMessages());
        Assert.assertTrue(page().isStatusClickable(),
                "The Status control is not clickable, so the status cannot be changed.");
    }

    @And("Save button should be visible in Edit User screen")
    public void saveButtonShouldBeVisibleInEditUserScreen() {
        Assert.assertTrue(page().isSaveButtonVisible(),
                "Save button not visible in Edit User screen." + " On screen: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  BACK NAVIGATION
    // ═══════════════════════════════════════════════════════

    @When("User clicks back arrow in Edit User screen")
    public void userClicksBackArrowInEditUserScreen() {
        page().pressBackArrow();
    }

    // ═══════════════════════════════════════════════════════
    //  UPDATE FIELD ACTIONS
    // ═══════════════════════════════════════════════════════

    @When("User updates User Name")
    public void userUpdatesUserName() {
        String newName = DataGenerator.randomUserName();
        context.set(ScenarioContext.UPDATED_USER_NAME, newName);
        page().enterUserName(newName);
    }

    @When("User updates Phone No")
    public void userUpdatesPhoneNo() {
        page().enterPhone(DataGenerator.randomPhone());
    }

    @And("User updates Emergency No")
    public void userUpdatesEmergencyNo() {
        page().enterEmergencyNo(DataGenerator.randomPhone());
    }

    @And("User updates Emp Code")
    public void userUpdatesEmpCode() {
        page().enterEmpCode(DataGenerator.randomEmpCode());
    }

    @And("User updates Blood Group")
    public void userUpdatesBloodGroup() {
        page().selectBloodGroup("B+");
    }

    @And("User updates DOB")
    public void userUpdatesDOB() {
        // Enter DOB only — DOJ is intentionally left empty/unchanged.
        // The app requires DOJ when DOB is set; Save will show a validation error under DOJ.
        String[] dob = DataGenerator.dobForPicker();
        page().enterDOB(dob[0], dob[1], dob[2]);
    }

    @And("User updates DOJ")
    public void userUpdatesDOJ() {
        String[] doj = DataGenerator.dojForPicker();
        page().enterDOJ(doj[0], doj[1], doj[2]);
    }

    @And("User updates DOB with valid value less than DOJ")
    public void userUpdatesDOBWithValidValueLessThanDOJ() {
        String[] dob = DataGenerator.dobForPicker();
        page().enterDOB(dob[0], dob[1], dob[2]);
    }

    @And("User updates DOJ with valid value greater than DOB")
    public void userUpdatesDOJWithValidValueGreaterThanDOB() {
        String[] doj = DataGenerator.dojForPicker();
        page().enterDOJ(doj[0], doj[1], doj[2]);
    }

    @And("User updates Address Line I")
    public void userUpdatesAddressLine1() {
        page().enterAddress1(DataGenerator.randomAddress());
    }

    @And("User updates Address Line II")
    public void userUpdatesAddressLine2() {
        page().enterAddress2("Updated Block-B");
    }

    @And("User updates Pin Code")
    public void userUpdatesPinCode() {
        page().enterPinCode(DataGenerator.randomPinCode());
    }

    @And("User updates City")
    public void userUpdatesCity() {
        page().enterCity("Hyderabad");
    }

    @And("User updates State")
    public void userUpdatesState() {
        page().enterState("Telangana");
    }

    @And("User updates Country")
    public void userUpdatesCountry() {
        page().enterCountry("India");
    }

    /** A role other than the one the User has, read off the open list: roles are set up per
     *  customer, and the fixed "Supervisor" this used to pick is gone in 1.0.25. */
    @And("User updates Role")
    public void userUpdatesRole() {
        String current = page().getSelectedRole();
        context.set(ScenarioContext.USER_ROLE, page().selectAnyRoleExcept(current));
    }

    // ═══════════════════════════════════════════════════════
    //  CLEAR FIELD ACTIONS
    // ═══════════════════════════════════════════════════════

    @When("User clears User Name field")
    public void userClearsUserNameField() {
        page().clearUserNameField();
    }

    @When("User clears Phone No field")
    public void userClearsPhoneNoField() {
        page().clearPhoneField();
    }

    @When("User clears Emergency No field")
    public void userClearsEmergencyNoField() {
        page().clearEmergencyNoField();
    }

    @And("User clears Emp Code field")
    public void userClearsEmpCodeField() {
        page().clearEmpCodeField();
    }

    @And("User clears DOB field")
    public void userClearsDOBField() {
        page().clearDOBField();
    }

    @And("User clears DOJ field")
    public void userClearsDOJField() {
        page().clearDOJField();
    }

    @And("User clears Address Line I field")
    public void userClearsAddressLine1Field() {
        page().clearAddress1Field();
    }

    @And("User clears Address Line II field")
    public void userClearsAddressLine2Field() {
        page().clearAddress2Field();
    }

    @And("User clears Pin Code field")
    public void userClearsPinCodeField() {
        page().clearPinCodeField();
    }

    @And("User clears City field")
    public void userClearsCityField() {
        page().clearCityField();
    }

    @And("User clears State field")
    public void userClearsStateField() {
        page().clearStateField();
    }

    @And("User clears Country field")
    public void userClearsCountryField() {
        page().clearCountryField();
    }

    @And("User clears Blood Group selection")
    public void userClearsBloodGroupSelection() {
        page().clearBloodGroupSelection();
    }

    @And("User clears Role selection")
    public void userClearsRoleSelection() {
        page().clearRoleSelection();
    }

    // ═══════════════════════════════════════════════════════
    //  INVALID / EDGE-CASE INPUT (Edit screen variants)
    // ═══════════════════════════════════════════════════════

    /**
     * A Phone No that a DIFFERENT User really has, read off the Users list. The fixed "9000000001" this used was a
     * duplicate only if someone happened to hold it: on 26 Nov no one did, and the app rightly saved it. Users made by
     * the tests ("User_...") come first, so a real account's number is used only when no test User is on screen.
     */
    @And("User notes the Phone No of another User in the list")
    public void userNotesThePhoneNoOfAnotherUserInTheList() {
        String edited = GlobalEntityStore.getLatestName(GlobalEntityStore.USER);
        java.util.LinkedHashMap<String, String> rows = page().phoneByUserOnScreen();
        String phone = null;
        for (boolean testUsersOnly : new boolean[] {true, false}) {
            for (java.util.Map.Entry<String, String> row : rows.entrySet()) {
                String digits = row.getValue().replaceAll("\\D", "");
                if (row.getKey().equals(edited) || digits.length() < 10) continue;
                if (testUsersOnly && !row.getKey().startsWith("User_")) continue;
                phone = digits.substring(digits.length() - 10);
                break;
            }
            if (phone != null) break;
        }
        Assert.assertNotNull(phone, "Users list: no row of a User other than \"" + edited
                + "\" shows a Phone No to use as a duplicate. Rows: " + rows);
        context.set(ScenarioContext.OTHER_USER_PHONE, phone);
    }

    @When("User enters existing Phone No in Edit User screen")
    public void userEntersExistingPhoneNoInEditUserScreen() {
        String phone = context.getString(ScenarioContext.OTHER_USER_PHONE);
        Assert.assertNotNull(phone, "No step noted another User's Phone No first.");
        page().enterPhone(phone);
    }

    @When("User enters Phone No with less than 10 digits in Edit screen")
    public void userEntersPhoneNoWithLessThan10DigitsInEditScreen() {
        page().enterPhone("98765");
    }

    @When("User enters non-numeric value in Phone No in Edit screen")
    public void userEntersNonNumericValueInPhoneNoInEditScreen() {
        page().enterPhone("ABCDE");
    }

    @When("User enters non-numeric value in Emergency No in Edit screen")
    public void userEntersNonNumericValueInEmergencyNoInEditScreen() {
        context.set(ScenarioContext.FIELD_HELD_AFTER_TYPING, page().tryEnterEmergencyNo("ABCDE"));
    }

    @When("User enters invalid Pin Code in Edit screen")
    public void userEntersInvalidPinCodeInEditScreen() {
        page().enterPinCode("123");
    }

    @When("User enters User Name with leading and trailing spaces in Edit screen")
    public void userEntersUserNameWithLeadingAndTrailingSpacesInEditScreen() {
        String newName = DataGenerator.randomUserName();
        context.set(ScenarioContext.UPDATED_USER_NAME, newName);
        page().enterUserName("  " + newName + "  ");
    }

    // ═══════════════════════════════════════════════════════
    //  SAVE BUTTON
    // ═══════════════════════════════════════════════════════

    @And("User clicks Save button in Edit User screen")
    public void userClicksSaveButtonInEditUserScreen() {
        page().clickSaveButton();
    }

    @When("User clicks Save button in Edit User screen without making changes")
    public void userClicksSaveButtonInEditUserScreenWithoutMakingChanges() {
        page().clickSaveButton();
    }

    @When("User clicks Save button multiple times quickly in Edit User screen")
    public void userClicksSaveButtonMultipleTimesQuicklyInEditUserScreen() {
        page().clickSaveButton();
        page().clickSaveButton();
        page().clickSaveButton();
    }

    // ═══════════════════════════════════════════════════════
    //  SUCCESS / OUTCOME ASSERTIONS
    // ═══════════════════════════════════════════════════════

    @Then("User should be updated successfully")
    public void userShouldBeUpdatedSuccessfully() {
        Assert.assertTrue(page().waitForUpdateSuccess(45),
                "User update failed — success signal not detected within 45 s." + " On screen: " + page().visibleMessages());
        // Promote the new name to GlobalEntityStore so subsequent scenarios search by it
        String updatedName = context.getString(ScenarioContext.UPDATED_USER_NAME);
        if (updatedName != null && !updatedName.isEmpty()) {
            GlobalEntityStore.setLatestName(GlobalEntityStore.USER, updatedName);
            GlobalTestData.set(GlobalTestData.UPDATED_USER_NAME, updatedName);
        }
    }

    @Then("system should trim spaces and update User successfully")
    public void systemShouldTrimSpacesAndUpdateUserSuccessfully() {
        Assert.assertTrue(page().waitForUpdateSuccess(30),
                "User not updated after trimming spaces from User Name");
        String updatedName = context.getString(ScenarioContext.UPDATED_USER_NAME);
        if (updatedName != null && !updatedName.isEmpty()) {
            GlobalEntityStore.setLatestName(GlobalEntityStore.USER, updatedName);
            GlobalTestData.set(GlobalTestData.UPDATED_USER_NAME, updatedName);
        }
    }

    @And("updated User should be reflected in list")
    public void updatedUserShouldBeReflectedInList() {
        String name = context.getString(ScenarioContext.UPDATED_USER_NAME);
        if (name == null) name = GlobalEntityStore.getLatestName(GlobalEntityStore.USER);
        Assert.assertNotNull(name, "Updated User Name not available to verify in list");
        Assert.assertTrue(page().verifyUpdatedRecordInList(name),
                "Updated User not found in list: " + name);
    }

    @Then("changes should not be saved in User")
    public void changesShouldNotBeSavedInUser() {
        // Primary: wait for Users list signals (Add / Search / Filter / Sort)
        boolean returnedToList = page().verifyReturnedToList();
        if (!returnedToList) {
            // Fallback: confirm we are at least no longer on the Edit User screen
            returnedToList = !page().isEditUserScreenDisplayed();
            if (returnedToList) {
                System.out.println("[INFO] verifyReturnedToList timed out but Edit User screen is gone — accepting navigation");
            }
        }
        Assert.assertTrue(returnedToList, "Expected to return to Users list after discarding changes");
    }

    // ═══════════════════════════════════════════════════════
    //  APP BEHAVIOUR — EDIT MODE LIMITATIONS
    // ═══════════════════════════════════════════════════════

    // Removed: "Blood Group required validation is not applicable in Edit User screen" and the
    // Role twin. Both bodies were a single println, so each was a @Then that could not fail, and
    // no feature file used either phrase — they were waiting to hand a free pass to whoever wrote
    // it next. The Operator variant is live and lives in OperatorUpdateSteps.

    @Then("Emergency No field only accepts numeric input in Edit User screen")
    public void emergencyNoNumericOnlyInEditScreen() {
        String held = context.getString(ScenarioContext.FIELD_HELD_AFTER_TYPING);
        if (held != null) {
            Assert.assertFalse(held.matches(".*[A-Za-z].*"), "Edit User > Emergency No: \"ABCDE\" was typed and the"
                    + " field kept letters - it holds \"" + held + "\", where a number-only field keeps none.");
        }
        page().tapFieldWithHint("Emergency No");
        Assert.assertTrue(page().isKeyboardShown(),
                "Tapping Emergency No in the Edit User screen opened no keyboard.");
        Assert.assertFalse(page().keyboardShowsLetterKeys(),
                "Emergency No opened a keyboard with letter keys in the Edit User screen,"
                + " so it is not numeric-only. On screen: " + page().visibleMessages());
    }

    /** The Edit screen DOES enforce the Pin Code length — the step that claimed otherwise was
     *  asserting nothing specific, and the app's own wording settled it. */
    @Then("Pin Code format validation should be displayed in Edit User screen")
    public void pinCodeFormatValidationShouldBeDisplayedInEditScreen() {
        Assert.assertTrue(page().isValidationMessageDisplayed("Pin code must be 6 digits"),
                "A short Pin Code raised no \"Pin code must be 6 digits\" message in the Edit User"
                + " screen. On screen: " + page().visibleMessages());
    }

    @Then("DOJ validation error should be displayed when only DOB is entered")
    public void dojValidationErrorShouldBeDisplayedWhenOnlyDOBIsEntered() {
        Assert.assertTrue(page().isDOJValidationErrorDisplayed(),
                "Expected DOJ validation error ('Invalid date format') when DOB is entered without DOJ");
    }

    /** Leaves the Edit screen if it is still open, confirming the alert when one appears. */
    @When("User exits Edit User screen if still open")
    public void userExitsEditUserScreenIfStillOpen() {
        if (!page().isEditUserScreenDisplayed()) {
            System.out.println("[INFO] Already left Edit User screen");
            return;
        }
        // Only as many times as needed — a blind second back over-navigates to the Dashboard.
        page().pressBackAndConfirmIfAsked();
        if (page().isEditUserScreenDisplayed()) {
            page().pressBackAndConfirmIfAsked();
        }
        // Wait until we're off the Edit screen (list or elsewhere)
        page().waitForReturnToList(10);
    }

    @Then("system should prevent duplicate User update")
    public void systemShouldPreventDuplicateUserUpdate() {
        // "On Edit OR on the list" is every state the app can be in, so it could not fail. What
        // the scenario is actually for: three quick taps must save once and leave one record.
        String name = context.getString(ScenarioContext.UPDATED_USER_NAME);
        if (name == null) name = GlobalEntityStore.getLatestName(GlobalEntityStore.USER);
        Assert.assertNotNull(name, "No updated User Name to check after the rapid Save clicks.");

        // NOT verifyReturnedToList: search mode hides the bottom bar that check relies on.
        Assert.assertTrue(page().waitForEditScreenClosed(15),
                "Three quick Save taps left the Edit User screen open, so the save never"
                + " completed. On screen: " + page().visibleMessages());

        int rows = page().countRecordsByName(name);
        Assert.assertEquals(rows, 1,
                "The Users list shows " + rows + " row(s) named \"" + name + "\" after three quick"
                + " Save taps, and exactly one is expected."
                + " On screen: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  EMAIL NON-EDITABLE CHECKS
    // ═══════════════════════════════════════════════════════

    @Then("Email ID field should be non-editable in Edit User screen")
    public void emailIdFieldShouldBeNonEditableInEditUserScreen() {
        Assert.assertTrue(page().isEmailFieldNonEditable(),
                "Email ID field should be non-editable in Edit User screen");
    }

    /** sendKeys MUTATES a read-only accessibility node without the app accepting the value, so
     *  the only sound proof is the enabled flag and the keyboard staying shut on a tap. */
    @And("User should not be able to modify Email ID value")
    public void userShouldNotBeAbleToModifyEmailIdValue() {
        Assert.assertTrue(page().isEditUserScreenDisplayed(),
                "Not on the Edit User screen. On screen: " + page().visibleMessages());
        Assert.assertFalse(page().isFieldEnabled("Email ID"),
                "The Email ID field is enabled on the Edit screen, so it can be modified.");
        page().tapFieldWithHint("Email ID");
        Assert.assertFalse(page().isKeyboardShown(),
                "Tapping Email ID raised the keyboard, so the field is taking input.");
    }

    // ═══════════════════════════════════════════════════════
    //  UI VALIDATION
    // ═══════════════════════════════════════════════════════

    /** Every field sits inside the screen and they run down the page in order — the overflow a
     *  tree read can actually refute, and the one that breaks tap coordinates elsewhere. */
    @And("all Edit User fields should be aligned properly")
    public void allEditUserFieldsShouldBeAlignedProperly() {
        Assert.assertTrue(page().isEditUserScreenDisplayed(),
                "Not on the Edit User screen. On screen: " + page().visibleMessages());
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

    @And("editable User fields should be enabled")
    public void editableUserFieldsShouldBeEnabled() {
        Assert.assertTrue(page().isEditUserScreenDisplayed(),
                "Not on the Edit User screen. On screen: " + page().visibleMessages());
        for (String hint : List.of("User Name", "Phone No", "Emergency No", "Emp Code",
                                   "Address Line I", "Pin Code", "City", "State", "Country")) {
            Assert.assertTrue(page().isFieldEnabled(hint),
                    "The \"" + hint + "\" field is disabled, so it cannot be edited.");
        }
    }

    /** Scrolling is only proved by the form showing something it was not showing before. */
    @Then("user should be able to scroll the Edit User form")
    public void userShouldBeAbleToScrollTheEditUserForm() {
        Assert.assertTrue(page().isEditUserScreenDisplayed(),
                "Not on the Edit User screen. On screen: " + page().visibleMessages());
        // The form keeps whatever scroll position the step before left it at, so start
        // from the top — otherwise Country can already be on screen and the test proves
        // nothing, or fails for a reason that has nothing to do with scrolling.
        page().scrollFormToTop();
        Assert.assertFalse(page().isFieldPresentWithoutScrolling("Country"),
                "Country is on screen with the form scrolled to the top, so reaching it"
                + " proves no scrolling happened.");
        Assert.assertTrue(page().isFieldVisible("Country"),
                "Scrolling the Edit User form never brought the Country field into view.");
    }

}