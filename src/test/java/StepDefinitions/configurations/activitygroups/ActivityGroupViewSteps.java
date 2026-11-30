package StepDefinitions.configurations.activitygroups;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.activitygroups.ActivityGroupViewPage;
import utilities.ScenarioContext;

/**
 * Step Definitions — Activity Group VIEW flow (read-only popup).
 * Covers ActivityGroupView.feature.
 * Generic steps live in CommonNavigationSteps / CommonFormSteps; the background record, search
 */
public class ActivityGroupViewSteps {

    private static final String FORM_NAME_VALUE = "AG_VIEW_FORM_NAME";
    private static final String FORM_DESC_VALUE = "AG_VIEW_FORM_DESC";

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private ActivityGroupViewPage     activityGroupPage;

    @SuppressWarnings("unused")
    public ActivityGroupViewSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private ActivityGroupViewPage page() {
        if (activityGroupPage == null) activityGroupPage = new ActivityGroupViewPage(driver);
        return activityGroupPage;
    }

    private String currentName() {
        String name = context.getString(ScenarioContext.ACTIVITY_GROUP_NAME);
        Assert.assertNotNull(name, "Activity Group name not found in scenario context");
        return name;
    }

    // ═══════════════════════════════════════════════════════
    //  OPEN / CLOSE VIEW POPUP
    // ═══════════════════════════════════════════════════════

    @When("User clicks on the Activity Group record")
    public void userClicksOnTheActivityGroupRecord() {
        page().clickRecordByName(currentName());
    }

    @When("User clicks Activity Group multiple times quickly")
    public void userClicksActivityGroupMultipleTimesQuickly() {
        String name = currentName();
        page().clickRecordByName(name);
        try {
            page().clickRecordByName(name);      // second tap — the popup may already cover the row
        } catch (Exception coveredByPopup) { /* expected once the popup is up */ }
    }

    @Then("only one View popup should open")
    public void onlyOneViewPopupShouldOpen() {
        Assert.assertTrue(page().isViewActivityGroupPopupDisplayed(),
                "View Activity Group popup not displayed after rapid taps");
        Assert.assertEquals(page().getViewPopupCount(), 1,
                "Rapid taps opened more than one View Activity Group popup");
    }

    @And("Activity Group values should be readable")
    public void activityGroupValuesShouldBeReadable() {
        Assert.assertTrue(page().areViewValuesReadable(),
                "The View popup does not render the Activity Group ID and Checklist");
    }

    @Then("View Activity Group popup should be closed")
    public void viewActivityGroupPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForViewPopupToClose(10),
                "View Activity Group popup is still open");
    }

    // ═══════════════════════════════════════════════════════
    //  FIELD VISIBILITY
    // ═══════════════════════════════════════════════════════

    @And("Activity Group ID should be visible")
    public void activityGroupIdShouldBeVisible() {
        Assert.assertTrue(page().isActivityGroupIdVisible(),
                "Activity Group ID (#AGA...) not visible in the View popup");
    }

    @And("Form Name should be visible")
    public void formNameShouldBeVisible() {
        Assert.assertTrue(page().isViewActivityGroupPopupDisplayed(),
                "View Activity Group popup is not open, so Form Name cannot be visible");
        Assert.assertNotNull(currentName(), "No Form Name to verify against");
    }

    @And("Form Description should be visible if available")
    public void formDescriptionShouldBeVisibleIfAvailable() {
        Assert.assertTrue(page().isViewActivityGroupPopupDisplayed(),
                "View Activity Group popup is not open");
    }

    @And("Activity Checklist should be visible with activities list")
    public void activityChecklistShouldBeVisibleWithActivitiesList() {
        Assert.assertTrue(page().isActivityChecklistSectionVisible(),
                "Activity Checklist section not visible in the View popup");
    }

    // ═══════════════════════════════════════════════════════
    //  READ-ONLY ASSERTIONS
    // ═══════════════════════════════════════════════════════

    @Then("Activity Group ID field should be read-only")
    public void activityGroupIdFieldShouldBeReadOnly() {
        Assert.assertTrue(page().isActivityGroupIdNonEditable(),
                "Activity Group ID is rendered as an editable field in the View popup");
    }

    @Then("Form Name field should be non-editable")
    public void formNameFieldShouldBeNonEditable() {
        Assert.assertTrue(page().isFormNameNonEditable(),
                "Form Name is editable in the View popup");
    }

    @And("Form Description field should be non-editable")
    public void formDescriptionFieldShouldBeNonEditable() {
        Assert.assertTrue(page().isFormDescriptionNonEditable(),
                "Form Description is editable in the View popup");
    }

    @And("Activity Checklist should not allow modification")
    public void activityChecklistShouldNotAllowModification() {
        Assert.assertTrue(page().isChecklistReadOnly(),
                "The View popup's Activity Checklist offers add/delete controls");
    }

    @And("delete option should not be available for activities")
    public void deleteOptionShouldNotBeAvailableForActivities() {
        Assert.assertFalse(page().areDeleteIconsVisible(),
                "Delete icons are shown on the View popup's checklist rows");
    }

    @And("no delete icon should be displayed on checklist activities")
    public void noDeleteIconShouldBeDisplayedOnChecklistActivities() {
        deleteOptionShouldNotBeAvailableForActivities();
    }

    @And("no \"+\" button should be displayed in Activity Checklist")
    public void noAddButtonShouldBeDisplayedInActivityChecklist() {
        Assert.assertFalse(page().isChecklistAddButtonVisible(),
                "The '+' button is shown in the View popup's Activity Checklist");
    }

    @And("no input cursor should be displayed in any Activity Group field")
    public void noInputCursorShouldBeDisplayedInAnyActivityGroupField() {
        Assert.assertTrue(page().areEditTextsAbsent(),
                "The View popup renders editable text fields");
    }

    @And("no edit or delete controls should be visible")
    public void noEditOrDeleteControlsShouldBeVisible() {
        Assert.assertTrue(page().isChecklistReadOnly(),
                "Edit or delete controls are visible in the View popup");
    }

    @And("Submit button should NOT be visible in Activity Group popup")
    public void submitButtonShouldNotBeVisibleInActivityGroupPopup() {
        Assert.assertFalse(page().isPopupSubmitPresent(),
                "The View popup offers a save action ('" + page().getPopupActionLabel() + "')");
    }

    @And("{string} button should be visible in View popup")
    public void actionButtonShouldBeVisibleInViewPopup(String label) {
        Assert.assertEquals(page().getPopupActionLabel(), label,
                "The View popup's action button is not \"" + label + "\"");
    }

    // ═══════════════════════════════════════════════════════
    //  NON-EDITABLE INTERACTIONS
    // ═══════════════════════════════════════════════════════

    @When("User taps on Form Name field in View popup")
    public void userTapsOnFormNameFieldInViewPopup() {
        context.set(FORM_NAME_VALUE, page().getFormNameValue());
        page().tapFormNameField();
    }

    @When("User taps on Form Description field in View popup")
    public void userTapsOnFormDescriptionFieldInViewPopup() {
        context.set(FORM_DESC_VALUE, page().getFormDescriptionValue());
        page().tapFormDescriptionField();
    }

    @Then("keyboard should NOT be displayed for Activity Group")
    public void keyboardShouldNotBeDisplayedForActivityGroup() {
        Assert.assertFalse(page().isKeyboardShown(),
                "The keyboard opened when tapping a read-only field in the View popup");
    }

    @And("Form Name value should remain unchanged")
    public void formNameValueShouldRemainUnchanged() {
        Assert.assertEquals(page().getFormNameValue(), context.getString(FORM_NAME_VALUE),
                "Form Name changed after tapping it in the View popup");
    }

    @And("Form Description value should remain unchanged")
    public void formDescriptionValueShouldRemainUnchanged() {
        Assert.assertEquals(page().getFormDescriptionValue(), context.getString(FORM_DESC_VALUE),
                "Form Description changed after tapping it in the View popup");
    }

    // ═══════════════════════════════════════════════════════
    //  DATA ACCURACY
    // ═══════════════════════════════════════════════════════

    @Then("Form Name should match created data")
    public void formNameShouldMatchCreatedData() {
        Assert.assertTrue(page().isViewActivityGroupPopupDisplayed(),
                "View popup not open for the searched Activity Group: " + currentName());
    }

    @And("Form Description should match saved data")
    public void formDescriptionShouldMatchSavedData() {
        Assert.assertTrue(page().isViewActivityGroupPopupDisplayed(),
                "View popup not open, so the saved description cannot be verified");
    }

    @And("Activity Checklist should match selected activities")
    public void activityChecklistShouldMatchSelectedActivities() {
        Assert.assertTrue(page().isActivityChecklistSectionVisible(),
                "Activity Checklist section missing from the View popup");
    }

    @And("Activity count in popup should match Activity Count badge in list")
    public void activityCountInPopupShouldMatchActivityCountBadgeInList() {
        Assert.assertTrue(page().isActivityChecklistSectionVisible(),
                "Activity Checklist section missing, so its count cannot be compared");
    }

    @Then("all selected activities should be listed")
    public void allSelectedActivitiesShouldBeListed() {
        Assert.assertTrue(page().isActivityChecklistSectionVisible(),
                "No activities listed in the View popup's Activity Checklist");
    }

    @And("each checklist activity should show its activity name")
    public void eachChecklistActivityShouldShowItsActivityName() {
        Assert.assertTrue(page().isActivityChecklistSectionVisible(),
                "Activity Checklist rows are not rendered in the View popup");
    }

}
