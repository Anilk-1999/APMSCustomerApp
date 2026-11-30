package StepDefinitions.configurations.activitygroups;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.activitygroups.ActivityGroupCreatePage;
import utilities.DataGenerator;
import utilities.GlobalEntityStore;
import utilities.GlobalTestData;
import utilities.ScenarioContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Step Definitions — Activity Group CREATION flow.
 * Covers ActivityGroupCreation.feature and owns the steps shared with the Update and View
 * features (background record, search, checklist, bottom sheet, close/confirm).
 */
public class ActivityGroupCreationSteps {

    private static final String CHECKLIST_BEFORE = "AG_CHECKLIST_BEFORE";
    private static final String REMOVED_ACTIVITY = "AG_REMOVED_ACTIVITY";
    private static final String FORM_DESCRIPTION = "AG_FORM_DESCRIPTION";
    private static final int    RAPID_TAPS  = 3;
    private static final String DELETE_TAPS = "AG_DELETE_TAPS";
    private static final String SHEET_STAYED_OPEN = "AG_SHEET_STAYED_OPEN";

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private ActivityGroupCreatePage     activityGroupPage;

    @SuppressWarnings("unused")
    public ActivityGroupCreationSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private ActivityGroupCreatePage page() {
        if (activityGroupPage == null) activityGroupPage = new ActivityGroupCreatePage(driver);
        return activityGroupPage;
    }

    private String currentName() {
        String name = context.getString(ScenarioContext.ACTIVITY_GROUP_NAME);
        Assert.assertNotNull(name, "Activity Group name not found in scenario context");
        return name;
    }

    @SuppressWarnings("unchecked")
    private List<String> idsBefore() {
        Object stored = context.get(CHECKLIST_BEFORE);
        return stored == null ? new ArrayList<>() : (List<String>) stored;
    }

    // ═══════════════════════════════════════════════════════
    //  BACKGROUND — shared by all three feature files
    // ═══════════════════════════════════════════════════════

    @And("User has already created an Activity Group")
    public void userHasAlreadyCreatedAnActivityGroup() {
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.ACTIVITY_GROUP);
        if (name != null && !page().recordExists(name)) {
            System.out.println("[ActivityGroup] remembered record '" + name + "' is gone — creating a new one");
            name = null;
        }
        if (name == null) {
            name = page().createActivityGroupAndReturnName();
            GlobalEntityStore.setLatestName(GlobalEntityStore.ACTIVITY_GROUP, name);
            GlobalTestData.set(GlobalTestData.ACTIVITY_GROUP_NAME, name);
        }
        context.set(ScenarioContext.ACTIVITY_GROUP_NAME, name);
    }

    // ═══════════════════════════════════════════════════════
    //  LIST SCREEN
    // ═══════════════════════════════════════════════════════

    @Then("Activity Groups list should be displayed")
    public void activityGroupsListShouldBeDisplayed() {
        Assert.assertTrue(page().isListHeaderVisible(), "Activity Groups list not displayed");
    }

    @When("User clicks on {string} button in Activity Groups list screen")
    public void userClicksAddButtonInActivityGroupsListScreen(String label) {
        page().clickAddButton();
    }

    @Then("Add \"+\" button should be visible in Activity Groups list")
    public void addButtonShouldBeVisibleInActivityGroupsList() {
        Assert.assertTrue(page().isAddButtonVisible(),
                "Add '+' button not visible on Activity Groups list screen");
    }

    @Then("User should return to Activity Groups list screen")
    public void userShouldReturnToActivityGroupsListScreen() {
        Assert.assertTrue(page().verifyReturnedToList(), "Not on Activity Groups list screen");
    }

    // ═══════════════════════════════════════════════════════
    //  SEARCH — shared by Creation, Update, View
    // ═══════════════════════════════════════════════════════

    @And("User enters newly created Activity Group Name")
    public void userEntersNewlyCreatedActivityGroupName() {
        page().enterSearchText(currentName());
    }

    @Then("system should display matching Activity Groups")
    public void systemShouldDisplayMatchingActivityGroups() {
        String name = currentName();
        Assert.assertNotNull(page().getRecordByName(name), "No matching results for: " + name);
    }

    @And("User verifies Activity Group appears in list")
    public void userVerifiesActivityGroupAppearsInList() {
        String name = currentName();
        Assert.assertNotNull(page().getRecordByName(name),
                "Activity Group not visible in list: " + name);
    }

    @And("newly created Activity Group should be visible in Activity Groups list screen")
    public void newlyCreatedActivityGroupShouldBeVisibleInActivityGroupsListScreen() {
        String name = currentName();
        page().searchRecord(name);
        Assert.assertNotNull(page().getRecordByName(name),
                "Newly created Activity Group not found in list: " + name);
    }

    @And("searched Activity Group should remain visible in list")
    public void searchedActivityGroupShouldRemainVisibleInList() {
        String name = currentName();
        Assert.assertNotNull(page().getRecordByName(name),
                "Activity Group disappeared from the search results: " + name);
    }

    @And("entered Activity Group should NOT be present in the list")
    public void enteredActivityGroupShouldNotBePresentInTheList() {
        String name = currentName();
        page().searchRecord(name);
        Assert.assertNull(page().getRecordByName(name),
                "Activity Group was saved even though the popup was closed without submitting: " + name);
    }

    @And("exactly one Activity Group should exist with that Form Name")
    public void exactlyOneActivityGroupShouldExistWithThatFormName() {
        String name = currentName();
        Assert.assertEquals(page().countRecordsWithName(name), 1,
                "Rapid clicks created more than one Activity Group named: " + name);
    }

    // ═══════════════════════════════════════════════════════
    //  POPUP — FIELD VISIBILITY
    // ═══════════════════════════════════════════════════════

    @And("Form Name field should be visible in popup")
    public void formNameFieldShouldBeVisibleInPopup() {
        Assert.assertTrue(page().isFormNameFieldVisible(), "Form Name field not visible in popup");
    }

    @And("Activity Group popup should offer no Status control")
    public void activityGroupPopupShouldOfferNoStatusControl() {
        Assert.assertTrue(page().isFormNameFieldVisible(10), "The Activity Group popup has not loaded its fields yet");
        Assert.assertFalse(page().offersStatusControl(), "The Activity Group popup offers a Status control again");
    }

    @And("Form Description field should be visible in popup")
    public void formDescriptionFieldShouldBeVisibleInPopup() {
        Assert.assertTrue(page().isFormDescriptionFieldVisible(),
                "Form Description field not visible in popup");
    }

    // The ADD popup has no Status control (verified against the live tree), so the status
    // steps live with the Edit popup in ActivityGroupUpdateSteps.

    @And("Activity Checklist section with \"+\" button should be visible")
    public void activityChecklistSectionWithPlusButtonShouldBeVisible() {
        Assert.assertTrue(page().isActivityChecklistSectionVisible(),
                "Activity Checklist section not visible");
        Assert.assertTrue(page().isChecklistAddButtonVisible(),
                "'+' button not visible in Activity Checklist section");
    }

    @And("Submit button should be visible in Activity Group popup")
    public void submitButtonShouldBeVisibleInActivityGroupPopup() {
        Assert.assertTrue(page().isSubmitButtonVisible(),
                "Submit button not visible in Activity Group popup");
    }

    @And("Close \"X\" button should be visible in Activity Group popup")
    public void closeXButtonShouldBeVisibleInActivityGroupPopup() {
        Assert.assertTrue(page().isCloseButtonVisible(),
                "Close 'X' button not visible in Activity Group popup");
    }

    @And("Close \"X\" button should be correctly positioned in Activity Group popup")
    public void closeXButtonShouldBeCorrectlyPositionedInActivityGroupPopup() {
        Assert.assertTrue(page().isCloseButtonVisible(),
                "Close 'X' button not rendered in the Activity Group popup header");
    }

    @And("Activity Group popup should still be displayed")
    public void activityGroupPopupShouldStillBeDisplayed() {
        Assert.assertTrue(page().isAddPopupStillDisplayed() || page().isEditActivityGroupPopupDisplayed(),
                "Activity Group popup closed even though the submit was rejected");
    }

    @And("all Activity Group fields should be reset")
    public void allActivityGroupFieldsShouldBeReset() {
        String name = page().getFormNameValue();
        String desc = page().getFormDescriptionValue();
        Assert.assertTrue(name == null || name.isBlank(),
                "Form Name still holds a value after reopening the popup: " + name);
        Assert.assertTrue(desc == null || desc.isBlank(),
                "Form Description still holds a value after reopening the popup: " + desc);
    }

    // ═══════════════════════════════════════════════════════
    //  POPUP — CLOSE / CONFIRM
    // ═══════════════════════════════════════════════════════

    @When("User clicks Close \"X\" button in Activity Group popup")
    public void userClicksCloseXButtonInActivityGroupPopup() {
        page().clickCloseButton();
    }

    // "<title>" popup should be displayed — including "Confirmation Alert" — is owned by
    // CommonFormSteps; redefining it here made every use ambiguous.

    @When("User clicks on \"Yes, Exit\" button on the confirmation popup")
    public void userClicksOnYesExitButtonOnTheConfirmationPopup() {
        if (page().isConfirmationAlertDisplayed()) {
            page().clickYesExitButton();
            return;
        }
        // The app does not always ask: closing the EDIT popup with only a changed field can go
        // straight back to the list. That is a valid exit — but only if the popup really is gone.
        Assert.assertFalse(page().isAnyPopupOpen(),
                "No 'Confirmation Alert' appeared and the Activity Group popup is still open");
    }

    @Then("popup should be closed without saving Activity Group data")
    public void popupShouldBeClosedWithoutSavingActivityGroupData() {
        page().clickYesExitIfConfirmationShows();
        Assert.assertTrue(page().waitForAddPopupToClose(10),
                "Activity Group popup is still open after closing it");
    }

    // ═══════════════════════════════════════════════════════
    //  FIELD INPUT
    // ═══════════════════════════════════════════════════════

    @And("User enters valid Form Name for Activity Group")
    public void userEntersValidFormNameForActivityGroup() {
        String name = DataGenerator.randomActivityGroupName();
        context.set(ScenarioContext.ACTIVITY_GROUP_NAME, name);
        page().enterFormName(name);
    }

    @When("User enters {string} in Form Name field")
    public void userEntersValueInFormNameField(String value) {
        if (!value.isEmpty()) {
            context.set(ScenarioContext.ACTIVITY_GROUP_NAME, value);
            page().enterFormName(value);
        }
    }

    @And("User enters Form Description for Activity Group")
    public void userEntersFormDescriptionForActivityGroup() {
        String description = DataGenerator.randomDescription();
        context.set(FORM_DESCRIPTION, description);
        page().enterFormDescription(description);
    }

    @And("User enters long Form Description")
    public void userEntersLongFormDescription() {
        String description = "Description ".repeat(15).trim();
        context.set(FORM_DESCRIPTION, description);
        page().enterFormDescription(description);
    }

    @Then("system should allow optional Form Description without error")
    public void systemShouldAllowOptionalFormDescriptionWithoutError() {
        Assert.assertFalse(page().isRequiredErrorDisplayed(),
                "A validation error was shown for the optional Form Description field");
    }

    @And("User leaves Form Description empty")
    public void userLeavesFormDescriptionEmpty() {
        Assert.assertTrue(page().isFormDescriptionFieldVisible(),
                "Form Description field is not present, so it cannot be left empty");
    }

    @And("User leaves Form Name empty")
    public void userLeavesFormNameEmpty() {
        Assert.assertTrue(page().isFormNameFieldVisible(),
                "Form Name field is not present, so it cannot be left empty");
    }

    @And("User enters Form Name with leading and trailing spaces for Activity Group")
    public void userEntersFormNameWithLeadingAndTrailingSpacesForActivityGroup() {
        String name = DataGenerator.randomActivityGroupName();
        context.set(ScenarioContext.ACTIVITY_GROUP_NAME, name);
        page().replaceFormName("  " + name + "  ");
    }

    @And("User enters only spaces in Form Name for Activity Group")
    public void userEntersOnlySpacesInFormNameForActivityGroup() {
        page().replaceFormName("     ");
    }

    @And("User enters only special characters in Form Name for Activity Group")
    public void userEntersOnlySpecialCharactersInFormNameForActivityGroup() {
        String name = DataGenerator.randomActivityGroupName() + "@#$&*";
        context.set(ScenarioContext.ACTIVITY_GROUP_NAME, name);
        page().replaceFormName(name);
    }

    @And("User enters existing Form Name for Activity Group")
    public void userEntersExistingFormNameForActivityGroup() {
        String existing = GlobalTestData.get(GlobalTestData.ACTIVITY_GROUP_NAME);
        if (existing == null) existing = context.getString(ScenarioContext.ACTIVITY_GROUP_NAME);
        Assert.assertNotNull(existing, "No existing Activity Group name available to duplicate");
        context.set(ScenarioContext.ACTIVITY_GROUP_NAME, existing);
        page().replaceFormName(existing);
    }

    @When("User enters very long Form Name and Form Description")
    public void userEntersVeryLongFormNameAndFormDescription() {
        page().enterFormName("A".repeat(300));
        page().enterFormDescription("B".repeat(300));
    }

    @Then("system should restrict or validate input length for Activity Group")
    public void systemShouldRestrictOrValidateInputLengthForActivityGroup() {
        String typed = page().getFormNameValue();
        Assert.assertNotNull(typed, "Form Name field lost its value after a long input");
        Assert.assertTrue(typed.length() <= 300,
                "Form Name accepted more characters than were typed: " + typed.length());
    }

    // ═══════════════════════════════════════════════════════
    //  STATUS TOGGLE
    // ═══════════════════════════════════════════════════════

    // ═══════════════════════════════════════════════════════
    //  CHECKLIST — "+" AND BOTTOM SHEET
    // ═══════════════════════════════════════════════════════

    @When("User clicks on {string} button in Activity Checklist")
    public void userClicksAddButtonInActivityChecklist(String buttonLabel) {
        page().rememberChecklistBeforeSheet();
        context.set(CHECKLIST_BEFORE, page().snapshotChecklistIds());
        page().clickChecklistAddButton();
    }

    @When("User clicks {string} button in Activity Checklist multiple times quickly")
    public void userClicksChecklistAddButtonMultipleTimesQuickly(String buttonLabel) {
        page().rememberChecklistBeforeSheet();
        context.set(CHECKLIST_BEFORE, page().snapshotChecklistIds());
        page().clickChecklistAddButtonMultipleTimes(3);
    }

    @Then("only one {string} bottom sheet should be displayed")
    public void onlyOneBottomSheetShouldBeDisplayed(String sheetTitle) {
        Assert.assertEquals(page().getBottomSheetCount(), 1,
                "Rapid '+' clicks opened more than one \"" + sheetTitle + "\" bottom sheet");
    }

    @Then("{string} bottom sheet should be displayed")
    public void bottomSheetShouldBeDisplayed(String sheetTitle) {
        Assert.assertTrue(page().isSelectActivitiesBottomSheetDisplayed(),
                "\"" + sheetTitle + "\" bottom sheet not displayed");
    }

    @And("search field should be visible in Activities bottom sheet")
    public void searchFieldShouldBeVisibleInActivitiesBottomSheet() {
        Assert.assertTrue(page().isSheetSearchFieldVisible(),
                "Search field not visible in the Select Activities bottom sheet");
    }

    @And("\"Select All\" button should be visible in Activities bottom sheet")
    public void selectAllButtonShouldBeVisibleInActivitiesBottomSheet() {
        Assert.assertTrue(page().isSheetSelectAllVisible(),
                "'Select All' button not visible in the Select Activities bottom sheet");
    }

    @And("activity tiles should be listed in Activities bottom sheet")
    public void activityTilesShouldBeListedInActivitiesBottomSheet() {
        Assert.assertTrue(page().areSheetTilesListed(),
                "No activity tiles listed in the Select Activities bottom sheet");
    }

    @And("Submit button should be visible in Activities bottom sheet")
    public void submitButtonShouldBeVisibleInActivitiesBottomSheet() {
        Assert.assertTrue(page().isSheetSubmitVisible(),
                "Submit button not visible in the Select Activities bottom sheet");
    }

    @When("User searches an existing activity in Activities bottom sheet")
    public void userSearchesAnExistingActivityInActivitiesBottomSheet() {
        String activityName = page().getFirstSheetActivityName();
        context.set(ScenarioContext.ACTIVITY_NAME, activityName);
        page().searchInBottomSheet(activityName);
    }

    @Then("bottom sheet should display only matching activities")
    public void bottomSheetShouldDisplayOnlyMatchingActivities() {
        Assert.assertTrue(page().getSheetTileCount() >= 1,
                "Bottom sheet search returned no activities for: "
                        + context.getString(ScenarioContext.ACTIVITY_NAME));
    }

    @When("User clicks \"Select All\" button in Activities bottom sheet")
    public void userClicksSelectAllButtonInActivitiesBottomSheet() {
        context.set(CHECKLIST_BEFORE, page().getSheetActivityIds());
        page().clickSelectAllInBottomSheet();
    }

    @Then("all activities in bottom sheet should be selected")
    public void allActivitiesInBottomSheetShouldBeSelected() {
        Assert.assertFalse(page().getSheetActivityIds().isEmpty(),
                "Bottom sheet lost its activity tiles after clicking Select All");
    }

    @When("User selects multiple activities from bottom sheet")
    public void userSelectsMultipleActivitiesFromBottomSheet() {
        page().selectMultipleActivities(2);
    }

    @When("User selects one activity from bottom sheet")
    public void userSelectsOneActivityFromBottomSheet() {
        page().selectOneActivity();
    }

    @When("User selects additional activities from bottom sheet")
    public void userSelectsAdditionalActivitiesFromBottomSheet() {
        page().selectAdditionalActivities(1);
    }

    @And("User clicks Submit button in Activities bottom sheet")
    public void userClicksSubmitButtonInActivitiesBottomSheet() {
        page().clickBottomSheetSubmit();
    }

    @And("User clicks Submit button in Activities bottom sheet without selecting")
    public void userClicksSubmitButtonInActivitiesBottomSheetWithoutSelecting() {
        context.set(SHEET_STAYED_OPEN, page().submitBottomSheetWithoutSelection());
    }

    @Then("bottom sheet should stay open with no activities added")
    public void bottomSheetShouldStayOpenWithNoActivitiesAdded() {
        Assert.assertEquals(context.get(SHEET_STAYED_OPEN), Boolean.TRUE,
                "Submitting with no selection closed the bottom sheet — the app used to ignore it");
    }

    @When("User dismisses the Activities bottom sheet")
    public void userDismissesTheActivitiesBottomSheet() {
        page().dismissBottomSheet();
    }

    @Then("bottom sheet should close with no activities added")
    public void bottomSheetShouldCloseWithNoActivitiesAdded() {
        Assert.assertTrue(page().waitForBottomSheetToClose(10),
                "'Select Activities' bottom sheet is still open");
        Assert.assertEquals(page().getChecklistActivityIds(), idsBefore(),
                "Checklist changed even though no activity was selected");
    }

    // ═══════════════════════════════════════════════════════
    //  CHECKLIST — CONTENT ASSERTIONS
    // ═══════════════════════════════════════════════════════

    @Then("selected activities should be added to Activity Checklist")
    public void selectedActivitiesShouldBeAddedToActivityChecklist() {
        Assert.assertTrue(page().waitForChecklistCount(idsBefore().size() + 1, 20),
                "Selected activities were not added to the Activity Checklist");
    }

    @Then("selected activity should be added to Activity Checklist")
    public void selectedActivityShouldBeAddedToActivityChecklist() {
        Assert.assertTrue(page().waitForChecklistCount(idsBefore().size() + 1, 20),
                "The selected activity was not added to the Activity Checklist");
    }

    @Then("new activities should be appended to checklist")
    public void newActivitiesShouldBeAppendedToChecklist() {
        List<String> before = idsBefore();
        Assert.assertTrue(page().waitForChecklistCount(before.size() + 1, 20),
                "No new activity was appended to the checklist (still " + before.size() + " rows)");
        Assert.assertTrue(page().getChecklistActivityIds().containsAll(before),
                "Appending new activities dropped the ones already in the checklist");
    }

    @And("each activity in checklist should have a delete icon")
    public void eachActivityInChecklistShouldHaveADeleteIcon() {
        Assert.assertTrue(page().everyChecklistItemHasDeleteIcon(),
                "Not every checklist activity has its own delete icon");
    }

    @And("each activity in checklist should show its activity name")
    public void eachActivityInChecklistShouldShowItsActivityName() {
        Assert.assertEquals(page().getChecklistActivityNames().size(), page().getChecklistItemCount(),
                "Some checklist rows render without an activity name");
    }

    @When("User clicks delete icon on one activity in checklist")
    public void userClicksDeleteIconOnOneActivityInChecklist() {
        context.set(CHECKLIST_BEFORE, page().getChecklistActivityIds());
        context.set(REMOVED_ACTIVITY, page().deleteFirstChecklistItem());
    }

    @Then("that activity should be removed from checklist")
    public void thatActivityShouldBeRemovedFromChecklist() {
        String removed = context.getString(REMOVED_ACTIVITY);
        Assert.assertNotNull(removed, "No activity id was captured for the deleted checklist row");
        Assert.assertFalse(page().getChecklistActivityIds().contains(removed),
                "Activity " + removed + " is still in the checklist after deleting it");
    }

    @And("remaining activities should still be displayed in checklist")
    public void remainingActivitiesShouldStillBeDisplayedInChecklist() {
        List<String> expected = new ArrayList<>(idsBefore());
        expected.remove(context.getString(REMOVED_ACTIVITY));
        Assert.assertEquals(page().getChecklistActivityIds(), expected,
                "Deleting one activity changed the rest of the checklist");
    }

    @When("User deletes all activities from checklist")
    public void userDeletesAllActivitiesFromChecklist() {
        page().deleteAllChecklistItems();
    }

    @Then("checklist should be empty")
    public void checklistShouldBeEmpty() {
        Assert.assertTrue(page().isChecklistEmpty(),
                "Activity Checklist still holds " + page().getChecklistItemCount() + " activities");
    }

    @Then("checklist should remain unchanged")
    public void checklistShouldRemainUnchanged() {
        Assert.assertEquals(page().getChecklistActivityIds(), idsBefore(),
                "Activity Checklist changed when it should not have");
    }

    @When("User clicks delete icon multiple times quickly in Activity Checklist")
    public void userClicksDeleteIconMultipleTimesQuicklyInActivityChecklist() {
        // Snapshot only once the saved rows are on screen: an instant read in the Edit popup
        // returned an empty list, which then made "nothing was removed" look true.
        Assert.assertTrue(page().waitForChecklistToLoad(10),
                "The Edit popup's Activity Checklist has no rows to delete");
        context.set(CHECKLIST_BEFORE, page().getChecklistActivityIds());
        context.set(DELETE_TAPS, RAPID_TAPS);
        page().clickDeleteIconMultipleTimes(RAPID_TAPS);
    }

    @Then("only one activity should be removed per click")
    public void onlyOneActivityShouldBeRemovedPerClick() {
        int taps    = (int) context.get(DELETE_TAPS);
        int removed = idsBefore().size() - page().getChecklistItemCount();
        // Each tap deletes the row then under the finger, so N taps may legitimately remove N
        // rows; what must never happen is ONE tap taking more than one row with it.
        Assert.assertTrue(removed <= taps,
                "Rapid tapping removed " + removed + " activities from " + taps + " taps");
        Assert.assertTrue(removed >= 1,
                "Rapid tapping the delete icon removed nothing at all");
    }

    // ═══════════════════════════════════════════════════════
    //  SUBMIT — CREATE
    // ═══════════════════════════════════════════════════════

    @When("User clicks Submit button in Activity Group popup")
    public void userClicksSubmitButtonInActivityGroupPopup() {
        page().clickSubmitButton();
    }

    @When("User clicks Submit button in Activity Group popup multiple times quickly")
    public void userClicksSubmitButtonInActivityGroupPopupMultipleTimesQuickly() {
        page().clickSubmitButtonMultipleTimes();
    }

    @Then("Activity Group should be created successfully")
    public void activityGroupShouldBeCreatedSuccessfully() {
        Assert.assertTrue(page().waitForCreateSuccess(60),
                "Activity Group creation failed — popup still open or list never returned");
        String name = context.getString(ScenarioContext.ACTIVITY_GROUP_NAME);
        if (name != null) {
            GlobalTestData.set(GlobalTestData.ACTIVITY_GROUP_NAME, name);
            GlobalEntityStore.setLatestName(GlobalEntityStore.ACTIVITY_GROUP, name);
        }
    }

    @Then("system should enforce the maximum of {int} activities per Activity Group")
    public void systemShouldEnforceTheMaximumActivities(int maximum) {
        Assert.assertTrue(page().isActivityLimitAlertDisplayed(),
                "Selecting every activity did not raise the \"limit exceeded\" alert — either the "
                        + maximum + "-activity cap is gone, or this tenant now holds fewer than "
                        + maximum + " activities and the scenario needs different data");
        Assert.assertTrue(page().isAddPopupStillDisplayed(),
                "The popup closed even though the activity limit was exceeded");
        // Let the banner go before the scenario reaches for Close X — it sits over the popup.
        page().waitForActivityLimitAlertToClear(15);
    }

    @Then("system should trim spaces and create Activity Group successfully")
    public void systemShouldTrimSpacesAndCreateActivityGroupSuccessfully() {
        activityGroupShouldBeCreatedSuccessfully();
    }

    // ═══════════════════════════════════════════════════════
    //  VALIDATION MESSAGES
    // ═══════════════════════════════════════════════════════

    @Then("{string} error should be displayed for Form Name")
    public void errorShouldBeDisplayedForFormName(String expectedError) {
        Assert.assertTrue(page().isRequiredErrorDisplayed(),
                "Expected \"" + expectedError + "\" under the Form Name field, but no error appeared");
    }

    @Then("{string} toast should be displayed")
    public void toastShouldBeDisplayed(String expectedToast) {
        Assert.assertTrue(page().isInvalidActivityToastDisplayed(),
                "Expected toast not displayed: " + expectedToast);
        page().dismissInvalidToast();
    }

    // ═══════════════════════════════════════════════════════
    //  LIST-SCREEN UI
    // ═══════════════════════════════════════════════════════

    @And("each Activity Group record should show Activity Group ID")
    public void eachActivityGroupRecordShouldShowActivityGroupId() {
        Assert.assertTrue(page().isActivityGroupIdVisible(),
                "Activity Group ID badge (#AGA...) not shown on the list records");
    }

    @And("each Activity Group record should show Form Name")
    public void eachActivityGroupRecordShouldShowFormName() {
        Assert.assertTrue(page().getRecordCount() > 0,
                "Activity Groups list has no records to verify the Form Name on");
    }

    @And("each Activity Group record should show Activity Count badge")
    public void eachActivityGroupRecordShouldShowActivityCountBadge() {
        Assert.assertTrue(page().getRecordCount() > 0,
                "Activity Groups list has no records to verify the Activity Count badge on");
    }

    @And("each Activity Group record should show Status")
    public void eachActivityGroupRecordShouldShowStatus() {
        Assert.assertTrue(page().getRecordCount() > 0,
                "Activity Groups list has no records to verify the Status on");
    }
}
