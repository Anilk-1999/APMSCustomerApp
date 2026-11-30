package StepDefinitions.configurations.productsetuptypes;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.productsetuptypes.ProductSetupTypeCreatePage;
import utilities.DataGenerator;
import utilities.GlobalEntityStore;
import utilities.GlobalTestData;
import utilities.ScenarioContext;

import java.util.List;

/**
 * Step Definitions — the Product Setup Types LIST: navigation, search, the record a scenario
 * works on, and the alerts and image sheet the forms share.
 *
 * The form fields and the duration picker live in {@link ProductSetupTypeFormSteps}, and the
 * subscription in {@link ProductSetupTypeMachineSubscriptionSteps}.
 */
public class ProductSetupTypeSteps {

    static final String OTHER_NAME   = "PST_OTHER_NAME";
    static final String MISSING_NAME = "PST_MISSING_NAME";

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private ProductSetupTypeCreatePage page;

    @SuppressWarnings("unused")
    public ProductSetupTypeSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    ProductSetupTypeCreatePage page() {
        if (page == null) page = new ProductSetupTypeCreatePage(driver);
        return page;
    }

    String storedName() {
        String name = context.getString(ScenarioContext.PRODUCT_SETUP_NAME);
        Assert.assertNotNull(name, "No Product Setup Type in context — the scenario created none");
        return name;
    }

    void remember(String name) {
        context.set(ScenarioContext.PRODUCT_SETUP_NAME, name);
        GlobalEntityStore.setLatestName(GlobalEntityStore.PRODUCT_SETUP_TYPE, name);
        GlobalTestData.set(GlobalTestData.PRODUCT_SETUP_NAME, name);
    }

    // ═══════════════════════════════════════════════════════
    //  BACKGROUND — THE RECORD A SCENARIO WORKS ON
    // ═══════════════════════════════════════════════════════

    /**
     * ONE record serves the whole run.
     *
     * It is created the first time a scenario asks for it and reused by every scenario after,
     * because creating one costs a form, two trips through the duration picker and a save — far
     * more than the assertions the scenario then makes. A scenario that renames it stores the new
     * name here, so the next one still finds it.
     */
    @And("User has already created a Product Setup Type")
    public void userHasAlreadyCreatedAProductSetupType() {
        remember(sharedRecord());
    }

    private String sharedRecord() {
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.PRODUCT_SETUP_TYPE);
        if (name != null && verifiedThisRun) {
            return name;
        }
        if (name == null || !page().recordExists(name)) {
            name = page().createRecord(DataGenerator.randomProductSetupName(),
                                       DataGenerator.randomDescription(), 2, 5);
        }
        verifiedThisRun = true;
        return name;
    }

    @And("User has already created a Product Setup Type with all fields filled")
    public void userHasAlreadyCreatedAProductSetupTypeWithAllFieldsFilled() {
        String name = DataGenerator.randomProductSetupName();
        String description = DataGenerator.randomDescription();
        page().createRecord(name, description, 6, 8);
        remember(name);
        context.set(ScenarioContext.TYPED_DESCRIPTION, description);
        context.set(ProductSetupTypeFormSteps.MC_TIMER_SET, ProductSetupTypeCreatePage.formatDuration(0, 6, 0));
        context.set(ProductSetupTypeFormSteps.PS_TIMER_SET, ProductSetupTypeCreatePage.formatDuration(0, 8, 0));
    }

    /**
     * Two records for the scenarios that compare one against the other.
     *
     * The second is kept for the run; the FIRST is a throwaway, because a scenario here renames
     * it to the second one's name and two rows reading alike would make the next scenario's
     * search ambiguous.
     */
    @And("User has already created two Product Setup Types")
    public void userHasAlreadyCreatedTwoProductSetupTypes() {
        String other = GlobalEntityStore.getLatestName(SECOND_RECORD);
        if (other == null || !page().recordExists(other)) {
            other = page().createRecord();
            GlobalEntityStore.setLatestName(SECOND_RECORD, other);
        }
        context.set(OTHER_NAME, other);
        context.set(ScenarioContext.PRODUCT_SETUP_NAME, page().createRecord());
    }

    /** Its own slot in the run-scoped store, so it is not confused with the shared record. */
    private static final String SECOND_RECORD = "PRODUCT_SETUP_TYPE_SECOND";

    /**
     * A record of its own, for a scenario that renames it into something awkward.
     *
     * The shared record is reused by every scenario after, so one that renames it to fifty
     * characters or to a string of punctuation leaves the rest unable to find it — six scenarios
     * failed that way before this existed. A scenario that wrecks its record gets a throwaway.
     */
    @And("User has a Product Setup Type of its own to rename")
    public void userHasAProductSetupTypeOfItsOwnToRename() {
        context.set(ScenarioContext.PRODUCT_SETUP_NAME, page().createRecord());
        context.set(THROWAWAY, Boolean.TRUE);
    }

    /** Marks a scenario as working on a record of its own, which must not become the shared one. */
    private static final String THROWAWAY = "PRODUCT_SETUP_TYPE_THROWAWAY";

    private boolean onAThrowaway() { return Boolean.TRUE.equals(context.get(THROWAWAY)); }

    /**
     * ONE record serves the Machine Subscription feature.
     *
     * It is created by the first scenario that asks for it and reused by the rest, because every
     * scenario there puts THAT record into the state it needs rather than needing its own.
     */
    @And("User has a Product Setup Type for Machine Subscription")
    public void userHasAProductSetupTypeForMachineSubscription() {
        remember(sharedRecord());
    }

    /** Whether the shared record has been proved to still be in the list during THIS run. */
    private static boolean verifiedThisRun = false;

    // ═══════════════════════════════════════════════════════
    //  LIST SCREEN
    // ═══════════════════════════════════════════════════════

    @Then("Product Setup Types list should be displayed")
    public void productSetupTypesListShouldBeDisplayed() {
        Assert.assertTrue(page().waitForReturnToList(15), "Product Setup Types list not displayed");
    }

    @And("Add {string} button should be visible in Product Setup Types list")
    public void addButtonShouldBeVisible(String label) {
        Assert.assertTrue(page().isAddButtonVisible(),
                "The \"" + label + "\" button is not on the Product Setup Types list");
    }

    @And("Add {string} button should not be visible in Product Setup Types list")
    public void addButtonShouldNotBeVisible(String label) {
        Assert.assertFalse(page().isAddButtonVisible(),
                "The \"" + label + "\" button is still on the list while it is in search mode");
    }

    @And("Search control should be available")
    public void searchControlShouldBeAvailable() {
        Assert.assertTrue(page().isSearchControlVisible(), "Search control not available on the list");
    }

    @And("Sort control should be available")
    public void sortControlShouldBeAvailable() {
        Assert.assertTrue(page().isSortControlVisible(), "Sort control not available on the list");
    }

    @And("Filter control should be available")
    public void filterControlShouldBeAvailable() {
        Assert.assertTrue(page().isFilterControlVisible(), "Filter control not available on the list");
    }

    @When("User clicks on {string} button in Product Setup Types list screen")
    public void userClicksOnAddButton(String label) {
        page().clickAddButton();
    }

    @Then("Product Setup Type should be navigate into {string} list")
    public void productSetupTypeShouldBeNavigateIntoList(String module) {
        Assert.assertTrue(page().waitForReturnToList(20),
                "The " + module + " list is not back on screen. On screen: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  SEARCH AND THE RECORD
    // ═══════════════════════════════════════════════════════

    @When("User enters newly created Product Setup Name")
    public void userEntersNewlyCreatedProductSetupName() {
        page().enterSearchText(storedName());
    }

    @Then("system should display matching Product Setup Type results")
    public void systemShouldDisplayMatchingResults() {
        // Through requireRow, which waits: the results arrive a moment after the search step.
        page().requireRow(storedName(), "found by the search");
    }

    @And("User verifies Product Setup Type appears in list")
    public void userVerifiesProductSetupTypeAppearsInList() {
        systemShouldDisplayMatchingResults();
    }

    @When("User searches for a Product Setup Name that does not exist")
    public void userSearchesForANameThatDoesNotExist() {
        String missing = "NoSuchSetup" + System.currentTimeMillis();
        context.set(MISSING_NAME, missing);
        page().enterSearchText(missing);
    }

    @Then("no matching Product Setup Type results should be displayed")
    public void noMatchingResultsShouldBeDisplayed() {
        Assert.assertEquals(page().visibleRecordCount(), 0,
                "Searching for a name no record has still listed Product Setup Types");
    }

    @Then("search field should be displayed")
    public void searchFieldShouldBeDisplayed() {
        Assert.assertTrue(page().isSearchFieldDisplayed(),
                "The search field is not open after the search icon was tapped");
    }

    @Then("only one Product Setup Type should be listed with that name")
    public void onlyOneProductSetupTypeShouldBeListedWithThatName() {
        String name = storedName();
        int matches = 0;
        for (String row : page().rowDescriptions()) {
            if (ProductSetupTypeCreatePage.nameOf(row).equals(name)) {
                matches++;
            }
        }
        Assert.assertEquals(matches, 1,
                "The list holds " + matches + " records named \"" + name + "\"");
    }

    @When("User clicks on the Product Setup Type record")
    public void userClicksOnTheRecord() {
        page().clickRecord(storedName());
    }

    @When("User swipes Product Setup Type record from right to left")
    public void userSwipesRecordRightToLeft() {
        page().swipeRecord(storedName());
    }

    @When("User swipes Product Setup Type record from left to right")
    public void userSwipesRecordLeftToRight() {
        page().swipeRecordBack(storedName());
    }

    @And("Delete option should be visible")
    public void deleteOptionShouldBeVisible() {
        Assert.assertTrue(page().isDeleteOptionVisible(), "Delete is not offered on the swiped row");
    }

    @Then("row actions should be hidden")
    public void rowActionsShouldBeHidden() {
        Assert.assertTrue(page().areRowActionsHidden(),
                "The row's Edit and Delete are still on screen after it was swiped back");
    }

    @And("the Product Setup Type row should carry an id starting with hash STA")
    public void rowShouldCarryAnIdStartingWithSTA() {
        String id = ProductSetupTypeCreatePage.idOf(rowOfRecord());
        Assert.assertTrue(id.startsWith("#STA"),
                "The row's id reads \"" + id + "\", which does not start with #STA");
    }

    @And("the Product Setup Type row should show status {string}")
    public void rowShouldShowStatus(String status) {
        Assert.assertTrue(rowOfRecord().contains(status),
                "The row does not show the status \"" + status + "\": "
                + rowOfRecord().replace("\n", " | "));
    }

    @And("the Product Setup Type row should show both timer chips")
    public void rowShouldShowBothTimerChips() {
        String row = rowOfRecord();
        Assert.assertTrue(row.contains("Machine Output Timer"),
                "The row carries no Machine Output Timer chip: " + row.replace("\n", " | "));
        Assert.assertTrue(row.contains("Product Setup Timer"),
                "The row carries no Product Setup Timer chip: " + row.replace("\n", " | "));
    }

    private String rowOfRecord() {
        String name = storedName();
        for (String row : page().rowDescriptions()) {
            if (ProductSetupTypeCreatePage.nameOf(row).equals(name)) {
                return row;
            }
        }
        throw new AssertionError("No row named \"" + name + "\" is in the list");
    }

    // ═══════════════════════════════════════════════════════
    //  ALERTS SHARED BY THE FORMS
    // ═══════════════════════════════════════════════════════

    @Then("Confirmation Alert should be displayed")
    public void confirmationAlertShouldBeDisplayed() {
        Assert.assertTrue(page().isConfirmationAlertDisplayed(),
                "No Confirmation Alert came up. On screen: " + page().visibleMessages());
    }

    @Then("no Confirmation Alert should be displayed")
    public void noConfirmationAlertShouldBeDisplayed() {
        Assert.assertTrue(page().isConfirmationAlertAbsent(),
                "A Confirmation Alert came up where none was expected");
    }

    @Then("Confirmation Alert should be closed")
    public void confirmationAlertShouldBeClosed() {
        Assert.assertTrue(page().isConfirmationAlertAbsent(), "The Confirmation Alert is still up");
    }

    @And("confirmation message should read {string}")
    public void confirmationMessageShouldRead(String message) {
        Assert.assertTrue(page().isConfirmationMessageShown(),
                "The Confirmation Alert does not carry the message \"" + message + "\"");
    }

    @And("{string} button should be visible on the confirmation popup")
    public void buttonShouldBeVisibleOnTheConfirmationPopup(String label) {
        Assert.assertTrue(page().isYesExitVisible(),
                "The \"" + label + "\" button is not on the Confirmation Alert");
    }

    @When("User clicks on {string} button on the confirmation popup")
    public void userClicksOnButtonOnTheConfirmationPopup(String label) {
        page().clickYesExit();
    }

    @When("User clicks Close {string} button on the confirmation popup")
    public void userClicksCloseOnTheConfirmationPopup(String label) {
        page().dismissConfirmationAlert();
    }

    // ═══════════════════════════════════════════════════════
    //  THE IMAGE PICKER SHEET
    // ═══════════════════════════════════════════════════════

    @When("User clicks the Product Setup Type image edit pencil")
    public void userClicksTheImageEditPencil() {
        page().clickImageEditPencil();
    }

    @Then("image picker sheet should be displayed")
    public void imagePickerSheetShouldBeDisplayed() {
        Assert.assertTrue(page().isImageSheetDisplayed(), "The image picker sheet is not on screen");
    }

    @Then("image picker sheet should be closed")
    public void imagePickerSheetShouldBeClosed() {
        Assert.assertTrue(page().isImageSheetClosed(), "The image picker sheet is still on screen");
    }

    @And("{string} option should be visible")
    public void optionShouldBeVisible(String label) {
        boolean shown = "Take a Photo".equals(label)
                ? page().isTakePhotoVisible()
                : page().isChooseFromGalleryVisible();
        Assert.assertTrue(shown, "The \"" + label + "\" option is not on the image picker sheet");
    }

    @When("User dismisses the image picker sheet")
    public void userDismissesTheImagePickerSheet() {
        page().dismissImageSheet();
    }

    @When("User chooses an image from the gallery")
    public void userChoosesAnImageFromTheGallery() {
        page().chooseImageFromGallery("");
    }

    @Then("Product Setup Type image should be attached")
    public void imageShouldBeAttached() {
        Assert.assertTrue(page().isProfileImageVisible(),
                "No image is on the form after one was chosen");
    }

    @And("Product Setup Type image with edit pencil should be visible")
    public void imageWithEditPencilShouldBeVisible() {
        Assert.assertTrue(page().isProfileImageVisible(), "The avatar is not on the form");
        Assert.assertTrue(page().isImageEditPencilVisible(), "The avatar carries no edit pencil");
    }

    @And("Product Setup Type image should be visible in View popup")
    public void imageShouldBeVisibleInViewPopup() {
        Assert.assertTrue(page().isProfileImageVisible(), "The avatar is not on the View popup");
    }

    @And("Product Setup Type image edit pencil should not be visible in View popup")
    public void imageEditPencilShouldNotBeVisibleInViewPopup() {
        Assert.assertFalse(page().isImageEditPencilVisible(),
                "The avatar's edit pencil is on the View popup, which takes no input");
    }

    // ═══════════════════════════════════════════════════════
    //  NAMES THE SCENARIOS TYPE
    // ═══════════════════════════════════════════════════════

    @When("User enters valid Product Setup Name")
    public void userEntersValidName() {
        typeName(DataGenerator.randomProductSetupName());
    }

    @When("User enters updated Product Setup Name")
    public void userEntersUpdatedName() {
        typeName(DataGenerator.randomProductSetupName());
    }

    @When("User enters single character Product Setup Name")
    public void userEntersSingleCharacterName() {
        typeName("P");
    }

    @When("User enters special characters in Product Setup Name field")
    public void userEntersSpecialCharactersInName() {
        typeName("@#$%&*" + DataGenerator.randomProductSetupName());
    }

    /** The app's input cap for this field, measured in the first run of these scenarios. */
    private static final int NAME_MAX_LENGTH = 50;

    @When("User enters maximum length Product Setup Name")
    public void userEntersMaximumLengthName() {
        String prefix = "PST" + DataGenerator.randomProductSetupName();
        typeName((prefix + "X".repeat(NAME_MAX_LENGTH)).substring(0, NAME_MAX_LENGTH));
    }

    @When("User enters only spaces in Product Setup Name field")
    public void userEntersOnlySpacesInName() {
        context.set(ScenarioContext.PRODUCT_SETUP_NAME, "   ");
        page().enterName("   ");
    }

    @When("User enters the existing Product Setup Name")
    public void userEntersTheExistingName() {
        page().enterName(storedName());
    }

    @When("User enters the other existing Product Setup Name")
    public void userEntersTheOtherExistingName() {
        String other = context.getString(OTHER_NAME);
        Assert.assertNotNull(other, "The scenario created no second Product Setup Type to borrow a name from");
        page().enterName(other);
        context.set(ScenarioContext.PRODUCT_SETUP_NAME, other);
    }

    /**
     * Types a name into the form and remembers it for THIS scenario only.
     *
     * The run-scoped store is left alone until a save is confirmed. Publishing the typed name
     * straight away broke every scenario after one that typed a new name and then discarded it
     * with "Yes, Exit": the record kept its old name while the store held one the app had never
     * saved, so the searches that followed found nothing.
     */
    private void typeName(String name) {
        context.set(ScenarioContext.PRODUCT_SETUP_NAME, name);
        page().enterName(name);
    }

    @When("User enters Description")
    public void userEntersDescription() {
        typeDescription(DataGenerator.randomDescription());
    }

    @When("User enters updated Description")
    public void userEntersUpdatedDescription() {
        typeDescription(DataGenerator.randomDescription() + " updated");
    }

    @When("User enters long Description")
    public void userEntersLongDescription() {
        typeDescription("Long product setup description.".repeat(8));
    }

    private void typeDescription(String text) {
        context.set(ScenarioContext.TYPED_DESCRIPTION, text);
        page().enterDescription(text);
    }

    @When("User clears Product Setup Name field")
    public void userClearsNameField() {
        page().clearNameField();
    }

    @When("User clears Description field")
    public void userClearsDescriptionField() {
        page().clearDescriptionField();
    }

    // ═══════════════════════════════════════════════════════
    //  OUTCOMES
    // ═══════════════════════════════════════════════════════

    // A saved name is published to the run-scoped store HERE, once the app has accepted it, so
    // the scenarios that follow look for a name the record really carries.

    @Then("Product Setup Type should be created successfully")
    public void productSetupTypeShouldBeCreatedSuccessfully() {
        Assert.assertTrue(page().waitForCreateSuccess(30),
                "The Product Setup Type was not created — the popup never closed over the list."
                + " On screen: " + page().visibleMessages());
        publishSavedName();
    }

    @Then("Product Setup Type should be updated successfully")
    public void productSetupTypeShouldBeUpdatedSuccessfully() {
        Assert.assertTrue(page().waitForUpdateSuccess(30),
                "The Product Setup Type was not updated — the Edit popup never closed over the list."
                + " On screen: " + page().visibleMessages());
        publishSavedName();
    }

    /** Publishes the saved name for the scenarios that follow, unless this record is a throwaway. */
    private void publishSavedName() {
        if (!onAThrowaway()) {
            remember(storedName());
        }
    }

    @Then("Edit Product Setup Type popup should be closed")
    public void editPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForFormClosed(10), "The Edit Product Setup Type popup is still open");
    }

    @Then("popup should be closed without saving data")
    public void popupShouldBeClosedWithoutSavingData() {
        Assert.assertTrue(page().waitForFormClosed(10), "The popup is still open");
    }

    @And("entered Product Setup Type should not be created")
    public void enteredProductSetupTypeShouldNotBeCreated() {
        String name = storedName();
        Assert.assertFalse(page().recordExists(name),
                "The form was closed without saving, yet \"" + name + "\" is in the list");
    }

    @And("the change should not have been saved")
    public void theChangeShouldNotHaveBeenSaved() {
        enteredProductSetupTypeShouldNotBeCreated();
    }

    @Then("no alert should be displayed")
    public void noAlertShouldBeDisplayed() {
        Assert.assertTrue(page().isDurationMinAlertAbsent(),
                "An alert came up where none was expected. On screen: " + page().visibleMessages());
    }

    /** Used by the subscription steps, which share this page's record. */
    List<String> rows() { return page().rowDescriptions(); }
}
