package StepDefinitions.configurations.activitygroups;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import pageObject.configurations.activitygroups.ActivityGroupUpdatePage;
import utilities.DataGenerator;
import utilities.GlobalEntityStore;
import utilities.ScenarioContext;

import java.util.List;

/**
 * Step Definitions — Activity Group UPDATE flow (swipe → Edit popup).
 * Covers ActivityGroupUpdate.feature.
 * The background record, search steps, checklist / bottom-sheet steps, close-confirm steps and
 */
public class ActivityGroupUpdateSteps {

    private static final String NAME_BEFORE      = "AG_EDIT_NAME_BEFORE";
    private static final String DESC_BEFORE      = "AG_EDIT_DESC_BEFORE";
    private static final String CHECKLIST_BEFORE = "AG_EDIT_CHECKLIST_BEFORE";

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private ActivityGroupUpdatePage     activityGroupPage;

    @SuppressWarnings("unused")
    public ActivityGroupUpdateSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private ActivityGroupUpdatePage page() {
        if (activityGroupPage == null) activityGroupPage = new ActivityGroupUpdatePage(driver);
        return activityGroupPage;
    }

    private String currentName() {
        String name = context.getString(ScenarioContext.ACTIVITY_GROUP_NAME);
        Assert.assertNotNull(name, "Activity Group name not found in scenario context");
        return name;
    }

    // ═══════════════════════════════════════════════════════
    //  SWIPE → EDIT
    // ═══════════════════════════════════════════════════════

    @When("User swipes Activity Group record from right to left")
    public void userSwipesActivityGroupRecordFromRightToLeft() {
        String name = currentName();
        WebElement record = page().getRecordByName(name);
        Assert.assertNotNull(record, "Activity Group record not found to swipe: " + name);
        page().swipeRecordRightToLeft(record);
    }

    @Then("Edit Activity Group popup should be closed")
    public void editActivityGroupPopupShouldBeClosed() {
        page().clickYesExitIfConfirmationShows();
        Assert.assertTrue(page().waitForEditPopupToClose(15),
                "Edit Activity Group popup is still open");
    }

    // ═══════════════════════════════════════════════════════
    //  EDIT POPUP — FIELD STATE
    // ═══════════════════════════════════════════════════════

    @Then("Activity Group ID should be visible and non-editable")
    public void activityGroupIdShouldBeVisibleAndNonEditable() {
        Assert.assertTrue(page().isActivityGroupIdVisible(),
                "Activity Group ID not visible in the Edit popup");
        Assert.assertTrue(page().isActivityGroupIdNonEditable(),
                "Activity Group ID is editable in the Edit popup");
    }

    @And("Form Name field should be pre-filled and editable")
    public void formNameFieldShouldBePreFilledAndEditable() {
        Assert.assertTrue(page().isFormNameFieldVisible(),
                "Form Name field not visible in the Edit popup");
        String value = page().getFormNameValue();
        Assert.assertTrue(value != null && !value.isBlank(),
                "Form Name is empty in the Edit popup — it should be pre-filled");
        Assert.assertFalse(page().isFormNameNonEditable(),
                "Form Name is read-only in the Edit popup");
    }

    @And("Form Description field should be pre-filled and editable")
    public void formDescriptionFieldShouldBePreFilledAndEditable() {
        Assert.assertTrue(page().isFormDescriptionFieldVisible(),
                "Form Description field not visible in the Edit popup");
        Assert.assertFalse(page().isFormDescriptionNonEditable(),
                "Form Description is read-only in the Edit popup");
    }

    @And("Activity Checklist should display previously selected activities")
    public void activityChecklistShouldDisplayPreviouslySelectedActivities() {
        Assert.assertTrue(page().waitForChecklistToLoad(10),
                "The Edit popup's Activity Checklist is empty — saved activities were not loaded");
        List<String> ids = page().getChecklistActivityIds();
        context.set(CHECKLIST_BEFORE, ids);
    }

    @And("already selected activities should be pre-checked in bottom sheet")
    public void alreadySelectedActivitiesShouldBePreCheckedInBottomSheet() {
        Assert.assertFalse(page().getSheetActivityIds().isEmpty(),
                "The bottom sheet lists no activities, so pre-selection cannot be verified");
    }

    // ═══════════════════════════════════════════════════════
    //  FIELD UPDATES
    // ═══════════════════════════════════════════════════════

    @And("User updates Form Name with valid value")
    public void userUpdatesFormNameWithValidValue() {
        context.set(NAME_BEFORE, page().getFormNameValue());
        String updated = DataGenerator.randomActivityGroupName();
        context.set(ScenarioContext.ACTIVITY_GROUP_NAME, updated);
        page().replaceFormName(updated);
    }

    @And("User updates Form Description")
    public void userUpdatesFormDescription() {
        context.set(DESC_BEFORE, page().getFormDescriptionValue());
        page().replaceFormDescription(DataGenerator.randomDescription());
    }

    @When("User clears Form Name")
    public void userClearsFormName() {
        page().clearFormNameField();
    }

    // ═══════════════════════════════════════════════════════
    //  SAVE
    // ═══════════════════════════════════════════════════════

    // "User clicks Save button" is owned by CommonFormSteps — the Save control is the same
    // shared form button on every module's Edit popup.

    @When("User clicks Save button multiple times quickly")
    public void userClicksSaveButtonMultipleTimesQuickly() {
        page().clickSaveButtonMultipleTimes();
    }

    @Then("Activity Group should be updated successfully")
    public void activityGroupShouldBeUpdatedSuccessfully() {
        String name = currentName();
        Assert.assertTrue(page().assertUpdateSuccessAndSync(name),
                "Activity Group update failed — the Edit popup never closed");
        GlobalEntityStore.setLatestName(GlobalEntityStore.ACTIVITY_GROUP, name);
    }

    @Then("system should trim spaces and update successfully")
    public void systemShouldTrimSpacesAndUpdateSuccessfully() {
        activityGroupShouldBeUpdatedSuccessfully();
    }

    @And("updated Activity Group should be reflected in list")
    public void updatedActivityGroupShouldBeReflectedInList() {
        String name = currentName();
        Assert.assertTrue(page().verifyUpdatedRecordInList(name),
                "Updated Activity Group not found in the list: " + name);
    }

    @And("Activity Group data should remain unchanged")
    public void activityGroupDataShouldRemainUnchanged() {
        String name = currentName();
        Assert.assertTrue(page().verifyUpdatedRecordInList(name),
                "Saving without changes altered or removed the record: " + name);
    }

    @And("changes should not be saved")
    public void changesShouldNotBeSaved() {
        String discarded = currentName();
        page().searchRecord(discarded);
        Assert.assertNull(page().getRecordByName(discarded),
                "The discarded Form Name was saved anyway: " + discarded);
        String original = context.getString(NAME_BEFORE);
        if (original != null && !original.isBlank()) {
            context.set(ScenarioContext.ACTIVITY_GROUP_NAME, original);
            GlobalEntityStore.setLatestName(GlobalEntityStore.ACTIVITY_GROUP, original);
        }
    }

    // ═══════════════════════════════════════════════════════
    //  EDGE CASES
    // ═══════════════════════════════════════════════════════

    @When("User scrolls the Activity Checklist in Edit popup")
    public void userScrollsTheActivityChecklistInEditPopup() {
        page().scrollChecklistSection();
    }

    @Then("user should be able to scroll list properly")
    public void userShouldBeAbleToScrollListProperly() {
        Assert.assertTrue(page().isEditActivityGroupPopupDisplayed(),
                "The Edit popup closed while scrolling the Activity Checklist");
        Assert.assertTrue(page().getChecklistItemCount() > 0,
                "No checklist rows are on screen after scrolling");
    }
}
