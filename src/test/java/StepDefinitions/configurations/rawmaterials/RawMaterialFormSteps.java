package StepDefinitions.configurations.rawmaterials;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.rawmaterials.RawMaterialUpdatePage;
import utilities.DataGenerator;
import utilities.GlobalEntityStore;
import utilities.ScenarioContext;

public class RawMaterialFormSteps {

    private static final String TYPED_NAME        = "RM_TYPED_NAME";
    private static final String VIEWED_VALUES     = "RM_VIEWED_VALUES";
    private static final String OFFERED_UNITS     = "RM_OFFERED_UNITS";

    private static final String SPECIAL_CHARACTERS = "@#$%&*RawMat";

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private RawMaterialUpdatePage page;

    @SuppressWarnings("unused")
    public RawMaterialFormSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private RawMaterialUpdatePage page() {
        if (page == null) page = new RawMaterialUpdatePage(driver);
        return page;
    }

    private void rememberName(String name) {
        context.set(TYPED_NAME, name);
    }

    private void publishSavedName() {
        String typed = context.getString(TYPED_NAME);
        if (typed == null || context.get(RawMaterialSteps.EDITING_THROWAWAY) != null) {
            return;
        }
        context.set(ScenarioContext.RAW_MATERIAL_NAME, typed);
        GlobalEntityStore.setLatestName(GlobalEntityStore.RAW_MATERIAL, typed);
    }

    private String typedName() {
        String name = context.getString(TYPED_NAME);
        Assert.assertNotNull(name, "The scenario never entered a name to compare against");
        return name;
    }

    // ═══════════════════════════════════════════════════════
    //  THE POPUPS
    // ═══════════════════════════════════════════════════════

    @Then("{string} popup should be closed")
    public void popupShouldBeClosed(String title) {
        Assert.assertTrue(isClosed(title), "The \"" + title + "\" popup is still on screen");
    }

    @Then("{string} popup should remain open")
    public void popupShouldRemainOpen(String title) {
        Assert.assertTrue(isOpen(title),
                "The \"" + title + "\" popup closed, although nothing should have closed it");
    }

    @Then("only one {string} popup should be displayed")
    public void onlyOnePopupShouldBeDisplayed(String title) {
        int open = page().openFormCount();
        Assert.assertEquals(open, 1, "Rapid taps left " + open + " \"" + title + "\" popups open");
    }

    private boolean isOpen(String title) {
        if (title.startsWith("Edit")) return page().isEditFormDisplayed();
        if (title.startsWith("View")) return page().isViewPopupDisplayed();
        return page().isAddFormDisplayed();
    }

    private boolean isClosed(String title) {
        if (title.startsWith("Edit")) return page().isEditFormClosed();
        if (title.startsWith("View")) return page().isViewPopupClosed();
        return page().isAddFormClosed();
    }

    @When("User clicks Close {string} button in Raw Material popup")
    public void userClicksClose(String label) {
        page().clickClose();
    }

    @And("Close {string} button should be visible in Raw Material popup")
    public void closeShouldBeVisible(String label) {
        Assert.assertTrue(page().isCloseVisible(), "The popup header carries no close " + label);
    }

    // ═══════════════════════════════════════════════════════
    //  THE FIELDS
    // ═══════════════════════════════════════════════════════

    @And("Raw Material Name field should be visible")
    public void nameShouldBeVisible() {
        Assert.assertTrue(page().isNameFieldVisible(), "The form has no Raw Material Name field");
    }

    @And("Raw Material Name field should be visible in View popup")
    public void nameShouldBeVisibleInView() {
        nameShouldBeVisible();
    }

    @And("Description field should be visible")
    public void descriptionShouldBeVisible() {
        Assert.assertTrue(page().isDescriptionFieldVisible(), "The form has no Description field");
    }

    @And("Description field should be visible in View popup")
    public void descriptionShouldBeVisibleInView() {
        descriptionShouldBeVisible();
    }

    @And("UOM dropdown should be visible")
    public void uomShouldBeVisible() {
        Assert.assertTrue(page().isUomControlVisible(), "The form has no UOM dropdown");
    }

    @And("UOM dropdown should be visible in View popup")
    public void uomShouldBeVisibleInView() {
        uomShouldBeVisible();
    }

    @And("Raw Material Name field should be marked mandatory")
    public void nameShouldBeMandatory() {
        Assert.assertTrue(page().nameHint().startsWith("Name *"),
                "The Name field's hint reads \"" + page().nameHint() + "\", with no mandatory marker");
    }

    @And("UOM dropdown should be marked mandatory")
    public void uomShouldBeMandatory() {
        Assert.assertTrue(page().uomLabel().startsWith("UOM *"),
                "The UOM control reads \"" + page().uomLabel().replace("\n", " / ")
                + "\", with no mandatory marker");
    }

    @And("Raw Material Name field should be empty")
    public void nameShouldBeEmpty() {
        Assert.assertEquals(page().nameValue(), "",
                "The Name field holds \"" + page().nameValue() + "\" on a form that should be empty");
    }

    @And("Description field should be empty")
    public void descriptionShouldBeEmpty() {
        Assert.assertEquals(page().descriptionValue(), "",
                "The Description holds \"" + page().descriptionValue() + "\", expected empty");
    }

    @And("Raw Material Name field should be editable")
    public void nameShouldBeEditable() {
        Assert.assertTrue(page().isNameEditable(), "The Name field cannot be typed into");
    }

    @And("Description field should be editable")
    public void descriptionShouldBeEditable() {
        Assert.assertTrue(page().isDescriptionEditable(), "The Description cannot be typed into");
    }

    @And("Raw Material Name field should be non-editable in View popup")
    public void nameShouldBeReadOnly() {
        Assert.assertFalse(page().isNameEditable(),
                "The Name field takes input on the View popup — expected read-only");
    }

    @And("Description field should be non-editable in View popup")
    public void descriptionShouldBeReadOnly() {
        Assert.assertFalse(page().isDescriptionEditable(),
                "The Description takes input on the View popup — expected read-only");
    }

    // ═══════════════════════════════════════════════════════
    //  TYPING
    // ═══════════════════════════════════════════════════════

    @When("User enters a valid Raw Material Name")
    public void userEntersAValidName() {
        String name = DataGenerator.randomRawMaterialName();
        page().enterName(name);
        rememberName(name);
    }

    @When("User enters a new Raw Material Name")
    public void userEntersANewName() {
        userEntersAValidName();
    }

    @When("User enters the same Raw Material Name again")
    public void userEntersTheSameNameAgain() {
        page().enterName(typedName());
    }

    @When("User enters the name of the first throwaway Raw Material")
    public void userEntersTheNameOfTheFirstThrowaway() {
        String name = context.getString("RM_THROWAWAY_NAME");
        Assert.assertNotNull(name, "The scenario never created a first throwaway Raw Material");
        page().enterName(name);
    }

    @When("User enters a Raw Material Name padded with spaces")
    public void userEntersAPaddedName() {
        String name = DataGenerator.randomRawMaterialName();
        page().enterName("  " + name + "  ");
        rememberName(name);
    }

    @When("User enters a Raw Material Name of 50 characters")
    public void userEntersA50CharacterName() {
        String name = fill(DataGenerator.randomRawMaterialName(), 50);
        page().enterName(name);
        rememberName(name);
    }

    @When("User enters 80 characters in Raw Material Name")
    public void userEnters80Characters() {
        page().enterName(fill("RawMat", 80));
    }

    @When("User enters a Raw Material Name made of special characters")
    public void userEntersASpecialCharacterName() {
        String name = SPECIAL_CHARACTERS + DataGenerator.randomRawMaterialName();
        page().enterName(name);
        rememberName(name);
    }

    @When("User enters only spaces in Raw Material Name")
    public void userEntersOnlySpaces() {
        page().enterName("     ");
    }

    @When("User leaves Raw Material Name empty")
    public void userLeavesNameEmpty() {
        Assert.assertEquals(page().nameValue(), "",
                "The Name field already holds \"" + page().nameValue() + "\"");
    }

    @When("User clears the Raw Material Name")
    public void userClearsTheName() {
        page().clearName();
    }

    @When("User enters a Description")
    public void userEntersADescription() {
        String description = "Raw material described at " + System.currentTimeMillis();
        page().enterDescription(description);
        context.set(ScenarioContext.TYPED_DESCRIPTION, description);
    }

    @When("User enters 300 characters in Description")
    public void userEnters300Characters() {
        page().enterDescription(fill("Description", 300));
    }

    @When("User leaves Description empty")
    public void userLeavesDescriptionEmpty() {
        Assert.assertEquals(page().descriptionValue(), "",
                "The Description already holds \"" + page().descriptionValue() + "\"");
    }

    @When("User clears the Description")
    public void userClearsTheDescription() {
        page().clearDescription();
    }

    private String fill(String seed, int length) {
        StringBuilder text = new StringBuilder(seed);
        while (text.length() < length) {
            text.append("ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".charAt(text.length() % 36));
        }
        return text.substring(0, length);
    }

    // ═══════════════════════════════════════════════════════
    //  WHAT THE FIELDS HOLD
    // ═══════════════════════════════════════════════════════

    @Then("Raw Material Name field should hold the name that was entered")
    public void nameShouldHoldWhatWasEntered() {
        Assert.assertEquals(page().nameValue(), typedName(),
                "The Name field holds \"" + page().nameValue() + "\"");
    }

    @Then("Raw Material Name field should hold exactly 50 characters")
    public void nameShouldHold50Characters() {
        Assert.assertEquals(page().nameValue().length(), 50,
                "The Name field kept " + page().nameValue().length() + " characters: \""
                + page().nameValue() + "\"");
    }

    @Then("Description field should hold exactly 250 characters")
    public void descriptionShouldHold250Characters() {
        Assert.assertEquals(page().descriptionValue().length(), 250,
                "The Description kept " + page().descriptionValue().length() + " characters");
    }

    @Then("Description field should hold the description that was entered")
    public void descriptionShouldHoldWhatWasEntered() {
        String typed = context.getString(ScenarioContext.TYPED_DESCRIPTION);
        Assert.assertNotNull(typed, "The scenario never entered a description to compare against");
        Assert.assertEquals(page().descriptionValue(), typed,
                "The Description holds \"" + page().descriptionValue() + "\"");
    }

    @And("Raw Material Name field should be pre-filled with the record's name")
    public void nameShouldBePreFilled() {
        String expected = context.getString(ScenarioContext.RAW_MATERIAL_NAME);
        Assert.assertEquals(page().nameValue(), expected,
                "The Edit form shows \"" + page().nameValue() + "\" for the record named \""
                + expected + "\"");
    }

    // ═══════════════════════════════════════════════════════
    //  THE RECORD ID
    // ═══════════════════════════════════════════════════════

    @And("Raw Material ID should be visible in Edit popup")
    public void recordIdShouldBeVisibleOnEdit() {
        Assert.assertTrue(page().isRecordIdVisible(), "The Edit form shows no record id");
    }

    @And("Raw Material ID should be visible in View popup")
    public void recordIdShouldBeVisibleInView() {
        Assert.assertTrue(page().isRecordIdVisible(), "The View popup shows no record id");
    }

    @And("Raw Material ID shown should start with hash RMA")
    public void recordIdShouldStartWithRMA() {
        String id = page().recordIdText();
        Assert.assertTrue(id.startsWith("#RMA"),
                "The record id reads \"" + id + "\", which does not start with #RMA");
    }

    // ═══════════════════════════════════════════════════════
    //  THE UOM DROPDOWN
    // ═══════════════════════════════════════════════════════

    @When("User clicks on UOM dropdown")
    public void userClicksTheUomDropdown() {
        page().tapUomControl();
    }

    @Then("UOM options sheet should be displayed")
    public void uomSheetShouldBeDisplayed() {
        Assert.assertTrue(page().isUomSheetDisplayed(),
                "The UOM options did not open. On screen: " + page().onScreen());
    }

    @Then("UOM options sheet should not be displayed")
    public void uomSheetShouldNotBeDisplayed() {
        Assert.assertFalse(page().isUomSheetDisplayed(),
                "The UOM options opened on a read-only screen");
    }

    @Then("UOM options sheet should be closed")
    public void uomSheetShouldBeClosed() {
        Assert.assertTrue(page().isUomSheetClosed(), "The UOM options sheet is still open");
    }

    @And("UOM options should include {string}")
    @SuppressWarnings("unchecked")
    public void uomOptionsShouldInclude(String unit) {
        Object cached = context.get(OFFERED_UNITS);
        java.util.List<String> offered = cached != null
                ? (java.util.List<String>) cached
                : page().offeredUnits();
        context.set(OFFERED_UNITS, offered);
        Assert.assertTrue(offered.contains(unit),
                "The sheet does not offer \"" + unit + "\". It offers: " + offered);
    }

    @When("User selects {string} from the UOM options")
    public void userSelectsFromTheOptions(String unit) {
        page().selectUom(unit);
        context.set(ScenarioContext.PICKED_UOM, unit);
    }

    @When("User selects {string} from the UOM dropdown")
    public void userSelectsFromTheDropdown(String unit) {
        page().selectUom(unit);
        context.set(ScenarioContext.PICKED_UOM, unit);
    }

    @When("User dismisses the UOM options sheet")
    public void userDismissesTheUomSheet() {
        page().dismissUomSheet();
    }

    @When("User leaves UOM unselected")
    public void userLeavesUomUnselected() {
        Assert.assertEquals(page().selectedUom(), "",
                "A unit is already chosen: \"" + page().selectedUom() + "\"");
    }

    @Then("UOM dropdown should show {string}")
    public void uomShouldShow(String unit) {
        Assert.assertEquals(page().selectedUom(), unit,
                "The UOM control reads \"" + page().uomLabel().replace("\n", " / ") + "\"");
    }

    @And("UOM dropdown should show no selection")
    public void uomShouldShowNoSelection() {
        Assert.assertEquals(page().selectedUom(), "",
                "The UOM control already shows \"" + page().selectedUom() + "\"");
    }

    @And("UOM dropdown should show the record's unit of measure")
    public void uomShouldShowTheRecordsUnit() {
        String picked = context.getString(ScenarioContext.PICKED_UOM);
        Assert.assertNotNull(picked, "No unit of measure was recorded for this Raw Material");
        Assert.assertEquals(page().selectedUom(), picked,
                "The form shows \"" + page().selectedUom() + "\" but the record was saved with \""
                + picked + "\"");
    }

    // ═══════════════════════════════════════════════════════
    //  SUBMIT, SAVE AND THE RESULT
    // ═══════════════════════════════════════════════════════

    @When("User clicks Submit button in Add Raw Material popup")
    public void userClicksSubmit() {
        page().clickSubmit();
    }

    @When("User clicks Submit button multiple times quickly")
    public void userClicksSubmitMultipleTimes() {
        page().clickSubmitMultipleTimes();
    }

    @When("User clicks Save button in Edit Raw Material popup")
    public void userClicksSave() {
        page().clickSave();
    }

    @When("User clicks Save button multiple times quickly")
    public void userClicksSaveMultipleTimes() {
        page().clickSaveMultipleTimes();
    }

    @Then("Raw Material should be created successfully")
    public void rawMaterialShouldBeCreated() {
        boolean saved = page().waitForCreateSaved();
        if (saved) {
            publishSavedName();
        }
        Assert.assertTrue(saved,
                "The Add form did not close over the list, so the Raw Material was not saved."
                + " On screen: " + page().onScreen());
    }

    @Then("Raw Material should be updated successfully")
    public void rawMaterialShouldBeUpdated() {
        boolean saved = page().waitForUpdateSaved();
        if (saved) {
            publishSavedName();
        }
        Assert.assertTrue(saved,
                "The Edit form did not close over the list, so the change was not saved."
                + " On screen: " + page().onScreen());
    }

    @And("Submit button should be visible in Add Raw Material popup")
    public void submitShouldBeVisible() {
        Assert.assertTrue(page().isSubmitVisible(), "The Add form has no Submit button");
    }

    @And("Save button should be visible in Edit Raw Material popup")
    public void saveShouldBeVisible() {
        Assert.assertTrue(page().isSaveVisible(), "The Edit form has no Save button");
    }

    @And("Submit button should not be visible in Edit Raw Material popup")
    public void submitShouldNotBeVisibleOnEdit() {
        Assert.assertFalse(page().isSubmitVisible(),
                "The Edit form offers Submit; its action button should read Save");
    }

    @And("Submit button should not be visible in View popup")
    public void submitShouldNotBeVisibleInView() {
        Assert.assertFalse(page().isSubmitVisible(),
                "The View popup carries a Submit button, although it takes no input");
    }

    @And("Save button should not be visible in View popup")
    public void saveShouldNotBeVisibleInView() {
        Assert.assertFalse(page().isSaveVisible(),
                "The View popup carries a Save button, although it takes no input");
    }

    // ═══════════════════════════════════════════════════════
    //  VALIDATION
    // ═══════════════════════════════════════════════════════

    @And("Raw Material Name field should show the error {string}")
    public void nameShouldShowTheError(String message) {
        Assert.assertTrue(page().isNameErrorShown(),
                "The Name field shows no \"" + message + "\". On screen: " + page().onScreen());
        Assert.assertTrue(page().doesNameHintCarryError(),
                "The message is on screen but the Name field's own hint does not carry it: \""
                + page().nameHint() + "\"");
    }

    @And("Raw Material Name field should show no error")
    public void nameShouldShowNoError() {
        Assert.assertTrue(page().isNameErrorAbsent(),
                "The Name field is still showing its required message");
    }

    @And("UOM dropdown should show the error {string}")
    public void uomShouldShowTheError(String message) {
        Assert.assertTrue(page().isUomErrorShown(),
                "The UOM shows no \"" + message + "\". On screen: " + page().onScreen());
    }

    @And("UOM dropdown should show no error")
    public void uomShouldShowNoError() {
        Assert.assertTrue(page().isUomErrorAbsent(), "The UOM is still showing its error");
    }

    @And("Description field should show no error")
    public void descriptionShouldShowNoError() {
        Assert.assertFalse(page().doesDescriptionHintCarryError(),
                "The optional Description is showing a validation message: \""
                + page().descriptionHint() + "\"");
    }

    // ═══════════════════════════════════════════════════════
    //  THE CONFIRMATION ALERT
    // ═══════════════════════════════════════════════════════

    @Then("Confirmation Alert should be displayed")
    public void confirmationAlertShouldBeDisplayed() {
        Assert.assertTrue(page().isConfirmationAlertDisplayed(),
                "No Confirmation Alert came up. On screen: " + page().onScreen());
    }

    @Then("no Confirmation Alert should be displayed for Raw Material")
    public void noConfirmationAlertShouldBeDisplayed() {
        Assert.assertTrue(page().isConfirmationAlertAbsent(),
                "A Confirmation Alert came up although nothing was changed");
    }

    @Then("Confirmation Alert should be closed")
    public void confirmationAlertShouldBeClosed() {
        Assert.assertTrue(page().isConfirmationAlertAbsent(), "The Confirmation Alert is still up");
    }

    @And("confirmation message should read {string}")
    public void confirmationMessageShouldRead(String expected) {
        Assert.assertEquals(page().confirmationMessage(), expected,
                "The alert reads \"" + page().confirmationMessage() + "\"");
    }

    @When("User clicks on {string} button on the confirmation popup")
    public void userClicksOnTheConfirmationButton(String label) {
        page().clickYesExit();
    }

    @When("User dismisses the Confirmation Alert")
    public void userDismissesTheConfirmationAlert() {
        page().dismissConfirmationAlert();
    }

    // ═══════════════════════════════════════════════════════
    //  THE IMAGE TILE
    // ═══════════════════════════════════════════════════════

    @And("Add Image tile should be visible")
    public void imageTileShouldBeVisible() {
        Assert.assertTrue(page().isImageTileVisible(), "The form has no Add Image tile");
    }

    @And("Add Image tile should not be visible in View popup")
    public void imageTileShouldNotBeVisibleInView() {
        Assert.assertTrue(page().isImageTileAbsent(),
                "The View popup offers an Add Image tile, although it takes no input");
    }

    @When("User clicks the Add Image tile")
    public void userClicksTheImageTile() {
        page().clickImageTile();
    }

    @Then("image source options should be displayed")
    public void imageSourceOptionsShouldBeDisplayed() {
        Assert.assertTrue(page().areImageSourceOptionsDisplayed(),
                "Tapping the image tile opened nothing. On screen: " + page().onScreen());
    }

    @When("User dismisses the image source options")
    public void userDismissesTheImageSourceOptions() {
        page().dismissImageSourceOptions();
    }

    @Then("image source options should be closed")
    public void imageSourceOptionsShouldBeClosed() {
        Assert.assertTrue(page().areImageSourceOptionsClosed(),
                "The image source options are still on screen");
    }

    @When("User chooses an image from the gallery")
    public void userChoosesAnImageFromTheGallery() {
        page().chooseFirstGalleryImage();
    }

    @Then("the chosen image should be shown on the form")
    public void theChosenImageShouldBeShown() {
        Assert.assertTrue(page().isImageAttached(),
                "The form still offers \"Add Image\", so nothing came back from the gallery");
    }

    // ═══════════════════════════════════════════════════════
    //  WHAT THE VIEW POPUP SHOWS
    // ═══════════════════════════════════════════════════════

    @And("Raw Material Name shown should be the name that was created")
    public void nameShownShouldMatch() {
        String expected = context.getString(ScenarioContext.RAW_MATERIAL_NAME);
        Assert.assertEquals(page().nameValue(), expected,
                "The View popup shows \"" + page().nameValue() + "\" for the record named \""
                + expected + "\"");
    }

    @And("UOM shown should be the unit of measure that was created")
    public void uomShownShouldMatch() {
        String picked = context.getString(ScenarioContext.PICKED_UOM);
        Assert.assertNotNull(picked, "No unit of measure was recorded for this Raw Material");
        Assert.assertEquals(page().selectedUom(), picked,
                "The View popup shows \"" + page().selectedUom() + "\"");
    }

    @And("Description shown should be the description that was created")
    public void descriptionShownShouldMatch() {
        String typed = context.getString(ScenarioContext.TYPED_DESCRIPTION);
        Assert.assertNotNull(typed, "No description was recorded for this Raw Material");
        Assert.assertEquals(page().descriptionValue(), typed,
                "The View popup shows \"" + page().descriptionValue() + "\"");
    }

    @And("Description shown should be empty")
    public void descriptionShownShouldBeEmpty() {
        Assert.assertEquals(page().descriptionValue(), "",
                "The View popup shows a description of \"" + page().descriptionValue()
                + "\" for a record saved without one");
    }

    @And("User notes the values shown in the View popup")
    public void userNotesTheValuesShown() {
        context.set(VIEWED_VALUES,
                page().nameValue() + "|" + page().selectedUom() + "|" + page().descriptionValue());
    }

    @And("the View popup should show the values that were noted")
    public void theViewPopupShouldShowTheNotedValues() {
        String noted = context.getString(VIEWED_VALUES);
        Assert.assertNotNull(noted, "The scenario never noted the values to compare against");
        String now = page().nameValue() + "|" + page().selectedUom() + "|" + page().descriptionValue();
        Assert.assertEquals(now, noted,
                "Reopening the popup shows \"" + now + "\" where it showed \"" + noted + "\"");
    }
}
