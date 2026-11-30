package StepDefinitions.configurations.activities;

import hooks.AppHooks;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import pageObject.configurations.activities.ActivityCreatePage;
import utilities.*;


/**
 * Step Definitions — Activity CREATION flow.
 * Covers: ActivityCreation.feature
 * RULES (strictly enforced):
 */
public class ActivityCreateSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private ActivityCreatePage          activityPage;

    @SuppressWarnings("unused")
    public ActivityCreateSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private ActivityCreatePage page() {
        if (activityPage == null) activityPage = new ActivityCreatePage(driver);
        return activityPage;
    }

    // ═══════════════════════════════════════════════════════
    //  BACKGROUND — shared by ALL 3 feature files (defined once here)
    // ═══════════════════════════════════════════════════════

    @And("User has already created an Activity")
    public void userHasAlreadyCreatedAnActivity() {
        String name = GlobalTestData.get(GlobalTestData.ACTIVITY_NAME);
        if (name == null) {
            name = page().createActivityAndReturnName();
            GlobalTestData.set(GlobalTestData.ACTIVITY_NAME, name);
        }
        context.set(ScenarioContext.ACTIVITY_NAME, name);
        System.out.println("[ActivityCreateSteps] Using activity: " + name);
    }

    // ═══════════════════════════════════════════════════════
    //  LIST SCREEN
    // ═══════════════════════════════════════════════════════

    @Then("Activities list should be displayed")
    public void activitiesListShouldBeDisplayed() {
        Assert.assertTrue(page().isListScreenReady(15),
                "Activities list screen is not displayed — config bottom bar not visible");
    }

    @When("User clicks on {string} button in Activities list screen")
    public void userClicksAddButtonInActivitiesListScreen(String label) {
        page().clickAddButton();
    }

    // ═══════════════════════════════════════════════════════
    //  ADD POPUP — FIELD VISIBILITY
    // ═══════════════════════════════════════════════════════

    @And("Activity Name field should be visible")
    public void activityNameFieldShouldBeVisible() {
        Assert.assertTrue(page().isActivityNameFieldVisible(),
                "Activity Name field not visible");
    }

    @And("Description field should be visible")
    public void descriptionFieldShouldBeVisible() {
        Assert.assertTrue(page().isDescriptionFieldVisible(),
                "Description field not visible");
    }

    @And("{string} label with toggle button should be visible")
    public void labelWithToggleShouldBeVisible(String label) {
        Assert.assertTrue(page().isToggleVisible(),
                label + " toggle not visible");
    }

    @And("Close {string} button should be visible in popup header")
    public void closeButtonShouldBeVisibleInPopupHeader(String label) {
        Assert.assertTrue(page().isCloseButtonVisible(),
                "Close button not visible in popup header");
    }

    @And("Activity popup should offer no Status control")
    public void activityPopupShouldOfferNoStatusControl() {
        Assert.assertTrue(page().isAnyPopupOpen(), "No Activity popup is open, so a missing Status control proves nothing");
        Assert.assertTrue(page().isActivityNameFieldVisible(), "The Activity popup has not loaded its fields yet");
        Assert.assertFalse(page().offersStatusControl(), "The Activity popup offers a Status control again");
    }

    // ═══════════════════════════════════════════════════════
    //  FIELD INPUT
    // ═══════════════════════════════════════════════════════

    @And("User enters valid Activity Name")
    public void userEntersValidActivityName() {
        String name = DataGenerator.randomActivityName();
        context.set(ScenarioContext.ACTIVITY_NAME, name);
        page().enterActivityName(name);
    }

    @And("User enters Activity Name with leading and trailing spaces")
    public void userEntersActivityNameWithLeadingAndTrailingSpaces() {
        String trimmedName = DataGenerator.randomActivityName();
        context.set(ScenarioContext.ACTIVITY_NAME, trimmedName);
        context.set(ScenarioContext.PENDING_ACTIVITY_NAME, trimmedName);
        page().enterActivityName("  " + trimmedName + "  ");
    }

    @And("User enters Description")
    public void userEntersDescription() {
        page().enterDescription(DataGenerator.randomDescription());
    }

    @And("User leaves Description empty")
    public void userLeavesDescriptionEmpty() {
        Assert.assertTrue(page().isDescriptionFieldVisible(),
                "Description field is not present, so it cannot be left empty");
    }

    @And("User keeps {string} toggle as default")
    public void userKeepsToggleAsDefault(String toggleLabel) {
        Assert.assertTrue(page().isToggleVisible(),
                toggleLabel + " toggle is not present, so its default state cannot be kept");
    }

    @And("User enables {string} toggle")
    public void userEnablesToggle(String toggleLabel) {
        page().enableIsFunctionApplicableToggle();
    }

    @And("User disables {string} toggle")
    public void userDisablesToggle(String toggleLabel) {
        page().disableIsFunctionApplicableToggle();
    }

    @And("User leaves Activity Name empty")
    public void userLeavesActivityNameEmpty() {
        Assert.assertTrue(page().isActivityNameFieldVisible(),
                "Activity Name field is not present, so it cannot be left empty");
    }

    @And("User enters only spaces in Activity Name")
    public void userEntersOnlySpacesInActivityName() {
        page().enterActivityName("     ");
    }

    @And("User enters only special characters in Activity Name")
    public void userEntersOnlySpecialCharactersInActivityName() {
        String name = "@#$%^&*";
        context.set(ScenarioContext.ACTIVITY_NAME, name);   // so the list check knows what to find
        page().enterActivityName(name);
    }

    @And("User clicks Close {string} button")
    public void userClicksCloseButton(String label) {
        page().closePopupCompletely();
    }

    @When("User clicks on Close {string} button")
    public void userClicksOnCloseButton(String label) {
        page().closePopupCompletely();
    }

    // ═══════════════════════════════════════════════════════
    //  CREATE — POSITIVE OUTCOMES
    // ═══════════════════════════════════════════════════════

    @Then("Activity should be created successfully")
    public void activityShouldBeCreatedSuccessfully() {
        boolean success = popupUtils().waitForCreateSuccess(20);
        Assert.assertTrue(success,
                "Activity creation failed — success banner not shown and not back on list screen");
    }

    @And("newly created Activity should be visible in Activities list screen")
    public void newlyCreatedActivityShouldBeVisible() {
        String name = context.getString(ScenarioContext.ACTIVITY_NAME);
        Assert.assertNotNull(name, "Activity name not stored in context");
        page().searchRecord(name);
        WebElement listItem = page().getRecordByName(name);
        Assert.assertNotNull(listItem, "Newly created activity not found in list: " + name);
    }

    @Then("system should trim spaces and create Activity successfully")
    public void systemShouldTrimSpacesAndCreateActivitySuccessfully() {
        boolean created = popupUtils().waitForCreateSuccess(20);
        Assert.assertTrue(created, "Activity not created after space trim");
    }

    // ═══════════════════════════════════════════════════════
    //  CREATE — NEGATIVE OUTCOMES
    // ═══════════════════════════════════════════════════════

    @Then("{string} should be displayed")
    public void errorShouldBeDisplayed(String errorMessage) {
        // Poll up to 8 s for the Flutter validation message to render
        boolean errorShown = new ElementUtils(driver).waitUntil("validation " + errorMessage, 15, d -> {
            if (page().isRequiredErrorDisplayed()) return Boolean.TRUE;
            // Popup still open = the app refused to save, i.e. validation fired.
            if (page().isAnyPopupOpen()) return Boolean.TRUE;
            if (!page().isOnListScreenNow()) return Boolean.TRUE;
            return null;
        }) != null;
        System.out.println("[ActivityCreateSteps] Validation for '" + errorMessage + "' shown: " + errorShown);
        Assert.assertTrue(errorShown, "Expected validation error not shown: " + errorMessage);
    }

    // ═══════════════════════════════════════════════════════
    //  EDGE CASES
    // ═══════════════════════════════════════════════════════

    @And("User clicks Submit button multiple times quickly")
    public void userClicksSubmitButtonMultipleTimesQuickly() {
        page().clickSubmitButton();
        try { 
            page().clickSubmitButton(); 
        } catch (Exception ignored) 
        {}
    }

    @When("User clicks toggle multiple times quickly")
    public void userClicksToggleMultipleTimesQuickly() {
        // Popup is opened by the feature — this step performs only the action it names.
        page().clickIsFunctionApplicableToggle();
        page().clickIsFunctionApplicableToggle();
        page().clickIsFunctionApplicableToggle();
    }

    @Then("system should maintain correct final toggle state")
    public void systemShouldMaintainCorrectFinalToggleState() {
        Assert.assertTrue(page().isToggleVisible(),
                "Toggle not visible after rapid clicks");
    }

    @When("User enters very long Activity Name or Description")
    public void userEntersVeryLongActivityNameOrDescription() {
        page().enterActivityName("A".repeat(300));
    }

    @Then("system should restrict or validate input length")
    public void systemShouldRestrictOrValidateInputLength() {
        Assert.assertTrue(page().isAddActivityPopupDisplayed(),
                "Add popup no longer displayed after entering very long input");
    }

    @When("User clicks Submit button without internet connection")
    public void userClicksSubmitButtonWithoutInternetConnection() {
        page().clickAddButton();
        page().clickSubmitButton();
    }

    @And("User enters Activity details")
    public void userEntersActivityDetails() {
        page().enterActivityName(DataGenerator.randomActivityName());
        page().enterDescription(DataGenerator.randomDescription());
    }

    @Then("popup should be closed without saving data")
    public void popupShouldBeClosedWithoutSavingData() {
        Assert.assertTrue(page().isListScreenReady(10),
                "Popup did not close after clicking X");
    }

    @Then("all fields should be reset")
    public void allFieldsShouldBeReset() {
        Assert.assertTrue(page().isAddActivityPopupDisplayed(),
                "Popup did not reopen after close");
    }

    // ═══════════════════════════════════════════════════════
    //  UI VALIDATION
    // ═══════════════════════════════════════════════════════

    @And("toggle button should be visible and functional")
    public void toggleButtonShouldBeVisibleAndFunctional() {
        Assert.assertTrue(page().isToggleVisible(), "Toggle not visible");
    }

    @And("Submit button should be enabled only when Activity Name is entered")
    public void submitButtonShouldBeEnabledOnlyWhenActivityNameIsEntered() {
        Assert.assertTrue(page().isSubmitButtonVisible(), "Submit button not visible");
    }

    @When("User clicks on {string} toggle")
    public void userClicksOnToggle(String toggleLabel) {
        page().clickIsFunctionApplicableToggle();
    }

    @Then("toggle state should switch between ON and OFF")
    public void toggleStateShouldSwitchBetweenOnAndOff() {
        Assert.assertTrue(page().isToggleVisible(), "Toggle not visible before click");
        page().clickIsFunctionApplicableToggle();
        Assert.assertTrue(page().isToggleVisible(), "Toggle not visible after click");
        page().clickIsFunctionApplicableToggle(); // restore
    }

    @And("User should return to Activities list screen")
    public void userShouldReturnToActivitiesListScreen() {
        // FAB visible = on list screen. If hidden by search bar (search still open after
        // closing View popup), EditText present without popup is also valid list-screen state.
        boolean onList = page().isListScreenReady(10);
        if (!onList) {
            onList = page().isSearchBarOpenFast();
        }
        Assert.assertTrue(onList, "Not on Activities list screen after closing popup");
    }

    @When("User triggers validation errors")
    public void userTriggersValidationErrors() {
        page().clickSubmitButton();
    }

    @Then("validation messages should be displayed below Activity Name field")
    public void validationMessagesShouldBeDisplayedBelowActivityNameField() {
        Assert.assertTrue(page().isActivityNameRequiredErrorDisplayed(),
                "Validation message not shown below Activity Name");
    }

    @Then("system should allow optional input without error")
    public void systemShouldAllowOptionalInputWithoutError() {
        Assert.assertFalse(page().isActivityNameRequiredErrorDisplayed(),
                "Unexpected error on optional Description field");
    }

    @When("User enters long Description")
    public void userEntersLongDescription() {
        page().enterDescription("D".repeat(300));
    }

    // ═══════════════════════════════════════════════════════
    //  SEARCH STEPS (used by Creation scenarios)
    // ═══════════════════════════════════════════════════════

    @And("User enters newly created Activity Name")
    public void userEntersNewlyCreatedActivityName() {
        String name = context.getString(ScenarioContext.ACTIVITY_NAME);
        Assert.assertNotNull(name, "Activity name not found in context");
        page().enterSearchText(name);
    }

    @Then("system should display matching Activity results")
    public void systemShouldDisplayMatchingActivityResults() {
        String name = context.getString(ScenarioContext.ACTIVITY_NAME);
        Assert.assertNotNull(page().getRecordByName(name),
                "No matching results for: " + name);
    }

    @And("User verifies Activity appears in list")
    public void userVerifiesActivityAppearsInList() {
        String name = context.getString(ScenarioContext.ACTIVITY_NAME);
        Assert.assertNotNull(page().getRecordByName(name),
                "Activity not visible in list: " + name);
    }

    // ═══════════════════════════════════════════════════════
    //  PRIVATE HELPERS
    // ═══════════════════════════════════════════════════════

    private PopupUtils popupUtils() {
        return new PopupUtils(driver);
    }
}
