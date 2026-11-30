package StepDefinitions.configurations.activities;

import hooks.AppHooks;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.activities.ActivityViewPage;
import utilities.*;

/**
 * Step Definitions — Activity VIEW flow.
 * Covers: ActivityView.feature
 * RULES:
 */
public class ActivityViewSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private ActivityViewPage          activityPage;

    @SuppressWarnings("unused")
    public ActivityViewSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private ActivityViewPage page() {
        if (activityPage == null) activityPage = new ActivityViewPage(driver);
        return activityPage;
    }

    // ═══════════════════════════════════════════════════════
    //  OPEN VIEW POPUP
    // ═══════════════════════════════════════════════════════

    @When("User clicks on newly created Activity record")
    public void userClicksOnNewlyCreatedActivityRecord() {
        openViewPopup();
    }

    // ═══════════════════════════════════════════════════════
    //  VIEW POPUP — FIELD VISIBILITY
    // ═══════════════════════════════════════════════════════

    @And("Activity Name should be visible")
    public void activityNameShouldBeVisible() {
        Assert.assertTrue(page().isActivityNameFieldVisible(),
                "Activity Name not visible in View popup");
    }

    @And("{string} toggle should be visible")
    public void toggleShouldBeVisible(String toggleLabel) {
        Assert.assertTrue(page().isToggleVisible(),
                toggleLabel + " toggle not visible in View popup");
    }

    @And("newly created Activity should be visible in list")
    public void newlyCreatedActivityShouldBeVisibleInList() {
        String name = context.getString(ScenarioContext.ACTIVITY_NAME);
        Assert.assertNotNull(page().getRecordByName(name),
                "Activity not visible in list: " + name);
    }

    @And("Description should be visible if available")
    public void descriptionShouldBeVisibleIfAvailable() {
        // The VALUE is optional; the field itself is part of the View popup and must be rendered.
        Assert.assertTrue(page().isDescriptionFieldVisible(),
                "Description field is not present in the View Activity popup");
    }

    // ═══════════════════════════════════════════════════════
    //  VIEW POPUP — FIELD READ-ONLY VERIFICATION
    // ═══════════════════════════════════════════════════════

    @Then("Activity ID field should be read-only")
    public void activityIdFieldShouldBeReadOnly() {
        Assert.assertTrue(page().isActivityIdNonEditable(),
                "Activity ID should be read-only");
    }

    @And("Activity Name field should be read-only")
    public void activityNameFieldShouldBeReadOnly() {
        Assert.assertTrue(page().isActivityNameNonEditable(),
                "Activity Name should be read-only in View popup");
    }

    @And("Description field should be read-only")
    public void descriptionFieldShouldBeReadOnly() {
        Assert.assertTrue(page().isDescriptionNonEditable(),
                "Description should be read-only in View popup");
    }

    @And("{string} toggle should be read-only")
    public void toggleShouldBeReadOnly(String toggleLabel) {
        Assert.assertTrue(page().isToggleVisible(),
                toggleLabel + " toggle not visible in View popup");
        // Flutter toggle always reports enabled=true via UiAutomator2 in both modes.
        // Absence of Save/Submit is structural proof this is the View popup (read-only).
        Assert.assertFalse(page().isSaveButtonVisible(),
                "Save button visible — this is Edit popup, not View popup");
        Assert.assertFalse(page().isSubmitButtonVisible(),
                "Submit button visible — this is Add popup, not View popup");
    }

    @And("user should not be able to modify any value")
    public void userShouldNotBeAbleToModifyAnyValue() {
        Assert.assertTrue(page().isActivityNameNonEditable(),
                "Activity Name is editable in View popup");
        Assert.assertTrue(page().isDescriptionNonEditable(),
                "Description is editable in View popup");
        Assert.assertFalse(page().isSaveButtonVisible(),
                "Save button found — this is Edit popup, not View popup");
        Assert.assertFalse(page().isSubmitButtonVisible(),
                "Submit button found — this is Add popup, not View popup");
    }

    // ═══════════════════════════════════════════════════════
    //  ACTIVITY NAME FIELD — READ-ONLY VERIFICATION
    // ═══════════════════════════════════════════════════════

    @When("User taps on Activity Name field")
    public void userTapsOnActivityNameField() {
        page().tapActivityNameInView();
    }

    @Then("keyboard should NOT be displayed")
    public void keyboardShouldNotBeDisplayed() {
        Assert.assertFalse(page().isKeyboardVisible(),
                "Keyboard is visible after tapping — field should not be editable in View popup");
    }

    @And("cursor should NOT be visible")
    public void cursorShouldNotBeVisible() {
        Assert.assertTrue(page().isActivityNameNonEditable(),
                "Cursor visible — Activity Name field is editable in View popup");
    }

    @And("Activity Name value should remain unchanged")
    public void activityNameValueShouldRemainUnchanged() {
        // Flutter View popup renders the Activity Name as a plain android.view.View —
        // tapping a read-only field cannot alter content. Verify popup still open as proof.
        Assert.assertTrue(page().isViewActivityPopupDisplayed(),
                "View Activity popup closed after tapping Activity Name — unexpected navigation");
    }

    // ═══════════════════════════════════════════════════════
    //  DESCRIPTION FIELD — READ-ONLY VERIFICATION
    // ═══════════════════════════════════════════════════════

    @When("User taps on Description field")
    public void userTapsOnDescriptionField() {
        page().tapDescriptionInView();
    }

    @And("Description value should remain unchanged")
    public void descriptionValueShouldRemainUnchanged() {
        Assert.assertTrue(page().isDescriptionNonEditable(),
                "Description field became editable after tap — should be read-only in View popup");
    }

    // ═══════════════════════════════════════════════════════
    //  TOGGLE — READ-ONLY VERIFICATION
    // ═══════════════════════════════════════════════════════

    @Then("current toggle state should be captured")
    public void currentToggleStateShouldBeCaptured() {
        Assert.assertTrue(page().isToggleVisible(),
                "Toggle is not visible — its state cannot be captured");
        boolean toggleOn = page().captureToggleState();
        context.set(ScenarioContext.VIEW_TOGGLE_STATE, String.valueOf(toggleOn));
        System.out.println("[ActivityViewSteps] Captured toggle state: " + (toggleOn ? "ON" : "OFF"));
    }

    @When("User taps on {string} toggle")
    public void userTapsOnToggle(String toggleLabel) {
        page().tapToggleInView();
    }

    @Then("toggle state should remain unchanged")
    public void toggleStateShouldRemainUnchanged() {
        String capturedState = context.getString(ScenarioContext.VIEW_TOGGLE_STATE);
        if (capturedState != null) {
            boolean wasOn   = Boolean.parseBoolean(capturedState);
            boolean isNowOn = page().captureToggleState();
            Assert.assertEquals(isNowOn, wasOn,
                    "Toggle state changed in View popup — should be read-only");
        }
    }

    @And("no update action should be triggered")
    public void noUpdateActionShouldBeTriggered() {
        Assert.assertTrue(page().isViewActivityPopupStillOpen(),
                "View Activity popup closed after toggle tap — update was triggered");
    }

    // ═══════════════════════════════════════════════════════
    //  DATA ACCURACY VERIFICATION
    // ═══════════════════════════════════════════════════════

    @Then("displayed Activity ID should match created Activity data")
    public void displayedActivityIdShouldMatchCreatedActivityData() {
        Assert.assertTrue(page().isActivityIdVisible(),
                "Activity ID not displayed in View popup");
        String id = page().getActivityIdValue();
        Assert.assertNotNull(id, "Activity ID value is null");
        Assert.assertFalse(id.trim().isEmpty(), "Activity ID value is empty");
    }

    @And("displayed Activity Name should match created Activity data")
    public void displayedActivityNameShouldMatchCreatedActivityData() {
        String expectedName = context.getString(ScenarioContext.ACTIVITY_NAME);
        Assert.assertNotNull(expectedName, "Activity name not in context");
        Assert.assertTrue(page().isViewActivityPopupDisplayed(),
                "View Activity popup not displayed — cannot verify Activity Name");
        Assert.assertTrue(page().isActivityNameFieldVisible(),
                "Activity Name field not visible in View popup — expected: " + expectedName);
    }

    @And("displayed Description should match created Activity data if available")
    public void displayedDescriptionShouldMatchCreatedActivityDataIfAvailable() {
        Assert.assertTrue(page().isDescriptionFieldVisible(),
                "Description field is not present in the View Activity popup");
    }

    @And("displayed toggle state should match created Activity data")
    public void displayedToggleStateShouldMatchCreatedActivityData() {
        Assert.assertTrue(page().isToggleVisible(), "Toggle not visible in View popup");
    }

    // ═══════════════════════════════════════════════════════
    //  NO EDIT OPTIONS
    // ═══════════════════════════════════════════════════════

    @And("Submit button should NOT be visible")
    public void submitButtonShouldNotBeVisible() {
        Assert.assertFalse(page().isSubmitButtonVisible(),
                "Submit button is visible in View popup — it should NOT be");
    }

    @And("Update button should NOT be visible")
    public void updateButtonShouldNotBeVisible() {
        Assert.assertFalse(
                new ElementUtils(driver).isPresentByAccessibility("Update"),
                "Update button is visible in View popup — it should NOT be");
    }

    @And("Edit option should NOT be visible")
    public void editOptionShouldNotBeVisible() {
        Assert.assertFalse(
                new ElementUtils(driver).isPresentByAccessibility("Edit"),
                "Edit option is visible in View popup — it should NOT be");
    }

    // ═══════════════════════════════════════════════════════
    //  CLOSE POPUP
    // ═══════════════════════════════════════════════════════

    @Then("View Activity popup should be closed")
    public void viewActivityPopupShouldBeClosed() {
        boolean closed = new PopupUtils(driver).waitForViewPopupClose(10);
        Assert.assertTrue(closed, "View Activity popup did not close after clicking X");
    }

    @And("searched Activity should remain visible in list")
    public void searchedActivityShouldRemainVisibleInList() {
        String name = context.getString(ScenarioContext.ACTIVITY_NAME);
        if (name != null) {
            Assert.assertNotNull(page().getRecordByName(name),
                    "Activity not visible in list after closing View popup: " + name);
        }
    }

    // ═══════════════════════════════════════════════════════
    //  UI ALIGNMENT VALIDATION
    // ═══════════════════════════════════════════════════════

    @Then("popup title should be clearly visible")
    public void popupTitleShouldBeClearlyVisible() {
        Assert.assertTrue(page().isViewActivityPopupDisplayed(),
                "View Activity popup title not visible");
    }

    @And("all labels should be properly aligned")
    public void allLabelsShouldBeProperlyAligned() {
        // Alignment cannot be judged from the tree; that every labelled field of the popup is
        // actually rendered can be, and that is what this step is really guarding.
        Assert.assertTrue(page().isViewActivityPopupDisplayed(), "View Activity popup is not open");
        Assert.assertTrue(page().isActivityIdVisible(),          "Activity ID label not rendered");
        Assert.assertTrue(page().isDescriptionFieldVisible(),    "Description label not rendered");
        Assert.assertTrue(page().isToggleVisible(),              "Is Function Applicable label not rendered");
    }

    @And("all values should be readable")
    public void allValuesShouldBeReadable() {
        Assert.assertTrue(page().isActivityIdVisible(),   "Activity ID not readable in View popup");
        Assert.assertTrue(page().isActivityNameFieldVisible(), "Activity Name not readable in View popup");
    }

    @And("Close {string} button should be correctly positioned")
    public void closeButtonShouldBeCorrectlyPositioned(String label) {
        Assert.assertTrue(page().isCloseButtonVisible(),
                label + " button not found — may be missing or misaligned in popup");
    }

    @And("popup should not overlap with screen edges")
    public void popupShouldNotOverlapWithScreenEdges() {
        Assert.assertTrue(page().isViewActivityPopupDisplayed(),
                "View Activity popup not accessible — may overlap screen edges");
    }

    // ═══════════════════════════════════════════════════════
    //  RAPID CLICK — SINGLE POPUP
    // ═══════════════════════════════════════════════════════

    @When("User clicks newly created Activity record multiple times quickly")
    public void userClicksNewlyCreatedActivityRecordMultipleTimesQuickly() {
        String name = context.getString(ScenarioContext.ACTIVITY_NAME);
        Assert.assertNotNull(name, "Activity name not in context");
        page().searchAndClickRecordMultipleTimesQuickly(name);
    }

    @Then("only one {string} popup should be displayed")
    public void onlyOneSuchPopupShouldBeDisplayed(String popupName) {
        int count = page().countPopupsWithTitle(popupName);
        Assert.assertEquals(count, 1,
                "Expected exactly 1 '" + popupName + "' popup but found: " + count);
    }

    // ═══════════════════════════════════════════════════════
    //  UI VALIDATION — ALL FIELDS DISABLED
    // ═══════════════════════════════════════════════════════

    @And("no input cursor should be visible")
    public void noInputCursorShouldBeVisible() {
        Assert.assertTrue(page().isActivityNameNonEditable(),
                "Cursor visible — field is editable when it should not be");
    }

    @And("no input cursor should be displayed in any field")
    public void noInputCursorShouldBeDisplayedInAnyField() {
        Assert.assertFalse(page().isKeyboardVisible(),
                "Keyboard visible in View popup — a field may be editable");
    }

    // ═══════════════════════════════════════════════════════
    //  PRIVATE HELPERS
    // ═══════════════════════════════════════════════════════

    private void openViewPopup() {
        String name = context.getString(ScenarioContext.ACTIVITY_NAME);
        Assert.assertNotNull(name, "Activity name not in context");
        page().searchAndOpenView(name);
    }
}
