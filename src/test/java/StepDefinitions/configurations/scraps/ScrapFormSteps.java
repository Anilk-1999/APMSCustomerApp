package StepDefinitions.configurations.scraps;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.scraps.ScrapCreatePage;
import pageObject.configurations.scraps.ScrapUpdatePage;
import utilities.DataGenerator;

import java.util.List;

public class ScrapFormSteps {

    private static final String ALPHABET =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private final AndroidDriver driver;
    private ScrapUpdatePage page;

    @SuppressWarnings("unused")
    public ScrapFormSteps(AppHooks hooks) {
        this.driver = AppHooks.getDriver();
    }

    private ScrapUpdatePage page() {
        if (page == null) {
            page = new ScrapUpdatePage(driver);
        }
        return page;
    }

    // ═══════════════════════════════════════════════════════════
    //  THE POPUPS
    // ═══════════════════════════════════════════════════════════

    @Then("the {string} popup should be displayed")
    public void popupShouldBeDisplayed(String title) {
        Assert.assertTrue(isDisplayed(title),
                "The \"" + title + "\" popup is not on display. On screen: " + page().onScreen());
    }

    @Then("the {string} popup should remain open")
    public void popupShouldRemainOpen(String title) {
        Assert.assertTrue(isStillOpen(title),
                "The \"" + title + "\" popup closed when it should have stayed open.");
    }

    @Then("the {string} popup should be closed")
    public void popupShouldBeClosed(String title) {
        Assert.assertTrue(isClosed(title),
                "The \"" + title + "\" popup is still open. On screen: " + page().onScreen());
    }

    @Then("only one {string} popup should be displayed")
    public void onlyOnePopupShouldBeDisplayed(String title) {
        Assert.assertTrue(isDisplayed(title), "The \"" + title + "\" popup never opened.");
        int open = "View Scrap Item".equals(title) ? page().openViewPopupCount() : page().openFormCount();
        Assert.assertEquals(open, 1, open + " \"" + title + "\" popups are stacked on screen.");
    }

    private boolean isDisplayed(String title) {
        switch (title) {
            case "Add New Scrap Item":  return page().isAddFormDisplayed();
            case "Edit Scrap Item":     return page().isEditFormDisplayed();
            case "View Scrap Item":     return page().isViewPopupDisplayed();
            default: throw new IllegalArgumentException("Unknown Scrap popup \"" + title + "\".");
        }
    }

    private boolean isStillOpen(String title) {
        switch (title) {
            case "Add New Scrap Item":  return page().isAddFormStillOpen();
            case "Edit Scrap Item":     return page().isEditFormStillOpen();
            case "View Scrap Item":     return page().isViewPopupDisplayed();
            default: throw new IllegalArgumentException("Unknown Scrap popup \"" + title + "\".");
        }
    }

    private boolean isClosed(String title) {
        switch (title) {
            case "Add New Scrap Item":  return page().isAddFormClosed();
            case "Edit Scrap Item":     return page().isEditFormClosed();
            case "View Scrap Item":     return page().isViewPopupClosed();
            default: throw new IllegalArgumentException("Unknown Scrap popup \"" + title + "\".");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  THE FIELDS
    // ═══════════════════════════════════════════════════════════

    @Then("Scrap Name field should be visible")
    public void nameShouldBeVisible() {
        Assert.assertTrue(page().isNameFieldVisible(), "No Scrap Name field on the form.");
    }

    @Then("Scrap Name field should be visible in View popup")
    public void nameShouldBeVisibleInView() { nameShouldBeVisible(); }

    @Then("Description field should be visible")
    public void descriptionShouldBeVisible() {
        Assert.assertTrue(page().isDescriptionFieldVisible(), "No Description field on the form.");
    }

    @Then("Description field should be visible in View popup")
    public void descriptionShouldBeVisibleInView() { descriptionShouldBeVisible(); }

    @Then("Scrap Name field should be marked mandatory")
    public void nameShouldBeMandatory() {
        Assert.assertTrue(page().nameHint().contains("*"),
                "The Scrap Name hint carries no asterisk: \"" + page().nameHint() + "\"");
    }

    @Then("Scrap Name field should be empty")
    public void nameShouldBeEmpty() {
        Assert.assertEquals(page().nameValue(), "",
                "The Scrap Name field reads \"" + page().nameValue() + "\".");
    }

    @Then("Description field should be empty")
    public void descriptionShouldBeEmpty() {
        Assert.assertEquals(page().descriptionValue(), "",
                "The Description field reads \"" + page().descriptionValue() + "\".");
    }

    @Then("^Scrap Name field should hold exactly (\\d+) characters?$")
    public void nameShouldHoldExactly(int length) {
        String value = page().nameValue();
        Assert.assertEquals(value.length(), length,
                "The Scrap Name field holds " + value.length() + " character(s): \"" + value + "\"");
    }

    @Then("^Description field should hold exactly (\\d+) characters?$")
    public void descriptionShouldHoldExactly(int length) {
        String value = page().descriptionValue();
        Assert.assertEquals(value.length(), length,
                "The Description field holds " + value.length() + " character(s).");
    }

    @Then("Scrap Name field should hold the name that was entered")
    public void nameShouldHoldWhatWasEntered() {
        Assert.assertEquals(page().nameValue(), ScrapContext.typedName().trim(),
                "The Scrap Name field does not hold what was entered.");
    }

    @Then("Scrap Name field should hold the name that was noted")
    public void nameShouldHoldWhatWasNoted() {
        Assert.assertEquals(page().nameValue(), ScrapContext.notedName(),
                "The Scrap Name field does not hold the name that was noted.");
    }

    @Then("Scrap Name field should hold the name being updated")
    public void nameShouldHoldTheSharedName() {
        Assert.assertEquals(page().nameValue(), ScrapContext.sharedName(),
                "The Edit form does not hold the shared Scrap's name.");
    }

    @Then("Description field should hold the description that was entered")
    public void descriptionShouldHoldWhatWasEntered() {
        Assert.assertEquals(page().descriptionValue(), ScrapContext.typedDescription(),
                "The Description field does not hold what was entered.");
    }

    @Then("Scrap Name field should be a disabled view in View popup")
    public void nameShouldBeADisabledView() {
        Assert.assertTrue(page().isNameFieldDisabledView(),
                "The Scrap Name field is not a disabled view on the View popup.");
    }

    @Then("Description field should be a disabled view in View popup")
    public void descriptionShouldBeADisabledView() {
        Assert.assertTrue(page().isDescriptionFieldDisabledView(),
                "The Description field is not a disabled view on the View popup.");
    }

    @When("User taps on Scrap Name field in View popup")
    public void userTapsName() { page().tapNameField(); }

    @When("User taps on Description field in View popup")
    public void userTapsDescription() { page().tapDescriptionField(); }

    @When("User taps on the Scrap ID on the Edit form")
    public void userTapsRecordId() { page().tapRecordId(); }

    @Then("the keyboard should not be shown")
    public void keyboardShouldNotBeShown() {
        Assert.assertFalse(page().isKeyboardShown(),
                "The keyboard opened, so the field accepted focus.");
    }

    // ═══════════════════════════════════════════════════════════
    //  TYPING
    // ═══════════════════════════════════════════════════════════

    @When("User enters a valid Scrap Name")
    public void userEntersAValidName() { typeName(DataGenerator.randomScrapName()); }

    @When("User enters a new Scrap Name")
    public void userEntersANewName() {
        page().clearName();
        typeName(DataGenerator.randomScrapName());
    }

    @When("User enters a Description")
    public void userEntersADescription() { typeDescription("Scrap description " + System.nanoTime()); }

    @When("User enters a new Description")
    public void userEntersANewDescription() {
        page().clearDescription();
        typeDescription("Scrap description " + System.nanoTime());
    }

    @When("^User enters a Scrap Name of (\\d+) characters?$")
    public void userEntersANameOfLength(int length) { typeName(textOf(length)); }

    @When("^User enters a new Scrap Name of (\\d+) characters?$")
    public void userEntersANewNameOfLength(int length) {
        page().clearName();
        typeName(textOf(length));
    }

    @When("^User enters a Description of (\\d+) characters?$")
    public void userEntersADescriptionOfLength(int length) { typeDescription(textOf(length)); }

    @When("^User enters (\\d+) characters? in Scrap Name$")
    public void userEntersCharactersInName(int length) { typeName(textOf(length)); }

    @When("^User enters (\\d+) characters? in Description$")
    public void userEntersCharactersInDescription(int length) { typeDescription(textOf(length)); }

    @When("User enters a Scrap Name padded with spaces")
    public void userEntersAPaddedName() { typeName("  " + DataGenerator.randomScrapName() + "  "); }

    @When("User enters a new Scrap Name padded with spaces")
    public void userEntersANewPaddedName() {
        page().clearName();
        typeName("  " + DataGenerator.randomScrapName() + "  ");
    }

    @When("^User enters (\\d+) characters padded with a space at each end in Scrap Name$")
    public void userEntersAPaddedNameOfLength(int length) { typeName(" " + textOf(length) + " "); }

    @When("User enters a Scrap Name made of special characters")
    public void userEntersASpecialCharacterName() { typeName("S#" + System.nanoTime() % 10_000 + "@!&-_."); }

    @When("User enters a Scrap Name made only of digits")
    public void userEntersADigitName() { typeName(String.valueOf(1_000_000 + System.nanoTime() % 9_000_000)); }

    @When("User enters only spaces in Scrap Name")
    public void userEntersOnlySpaces() {
        ScrapContext.typedName("     ");
        page().enterName("     ");
    }

    @When("User enters the same Scrap Name again")
    public void userEntersTheSameNameAgain() { page().enterName(ScrapContext.typedName()); }

    @When("User enters the same Scrap Name in a different case")
    public void userEntersTheSameNameInADifferentCase() {
        page().enterName(ScrapContext.typedName().toUpperCase());
    }

    @When("User enters the Scrap Name being updated as the new name")
    public void userEntersTheSharedNameAsTheNewName() {
        page().clearName();
        page().enterName(ScrapContext.sharedName());
        ScrapContext.typedName(ScrapContext.sharedName());
    }

    @When("User enters the Scrap Name that was noted")
    public void userEntersTheNotedName() {
        page().clearName();
        page().enterName(ScrapContext.notedName());
        ScrapContext.typedName(ScrapContext.notedName());
    }

    @When("User leaves Scrap Name empty")
    public void userLeavesNameEmpty() {
        Assert.assertEquals(page().nameValue(), "",
                "The Scrap Name field is not empty; it reads \"" + page().nameValue() + "\".");
    }

    @When("User leaves Description empty")
    public void userLeavesDescriptionEmpty() {
        Assert.assertEquals(page().descriptionValue(), "",
                "The Description field is not empty.");
    }

    @When("User clears the Scrap Name field")
    public void userClearsName() { page().clearName(); }

    @When("User clears the Description field")
    public void userClearsDescription() { page().clearDescription(); }

    private void typeName(String value) {
        ScrapContext.typedName(value);
        page().enterName(value);
    }

    private void typeDescription(String value) {
        ScrapContext.typedDescription(value);
        page().enterDescription(value);
    }

    private String textOf(int length) {
        String token = Long.toString(System.nanoTime() % 1_000_000L);
        StringBuilder text = new StringBuilder(length);
        if (length >= token.length() + 4) {
            text.append(token);
        }
        while (text.length() < length) {
            text.append(ALPHABET.charAt(text.length() % ALPHABET.length()));
        }
        return text.substring(0, length);
    }

    // ═══════════════════════════════════════════════════════════
    //  THE DROPDOWNS
    // ═══════════════════════════════════════════════════════════

    @Then("^(Scrap Type|Matrics|UOM) dropdown should be visible$")
    public void dropdownShouldBeVisible(String kind) {
        Assert.assertFalse(page().dropdownLabel(kind).isEmpty(),
                "No " + kind + " dropdown on the form.");
    }

    @Then("^(Scrap Type|Matrics|UOM) dropdown should be visible in View popup$")
    public void dropdownShouldBeVisibleInView(String kind) { dropdownShouldBeVisible(kind); }

    @Then("^(Scrap Type|Matrics|UOM) dropdown should be marked mandatory$")
    public void dropdownShouldBeMandatory(String kind) {
        Assert.assertTrue(page().isDropdownMandatory(kind),
                "The " + kind + " dropdown carries no asterisk: \"" + page().dropdownLabel(kind) + "\"");
    }

    @Then("^(Scrap Type|Matrics|UOM) dropdown should show \"([^\"]*)\"$")
    public void dropdownShouldShow(String kind, String value) {
        Assert.assertEquals(page().dropdownSelection(kind), value,
                "The " + kind + " dropdown reads \"" + flat(page().dropdownLabel(kind)) + "\".");
    }

    @Then("^(Scrap Type|Matrics|UOM) dropdown should show no selection$")
    public void dropdownShouldShowNoSelection(String kind) {
        Assert.assertEquals(page().dropdownSelection(kind), "",
                "The " + kind + " dropdown already reads \"" + flat(page().dropdownLabel(kind)) + "\".");
    }

    @Then("^(Scrap Type|Matrics|UOM) dropdown should show the error \"([^\"]*)\"$")
    public void dropdownShouldShowTheError(String kind, String message) {
        String label = page().dropdownLabel(kind);
        Assert.assertTrue(label.contains(message),
                "The " + kind + " dropdown reads \"" + flat(label) + "\" and carries no \"" + message + "\".");
    }

    @Then("^(Scrap Type|Matrics|UOM) dropdown should show no error$")
    public void dropdownShouldShowNoError(String kind) {
        Assert.assertFalse(page().doesDropdownCarryError(kind),
                "The " + kind + " dropdown carries an error: \"" + flat(page().dropdownLabel(kind)) + "\"");
    }

    @Then("Scrap Type dropdown should show the scrap type that was created")
    public void typeShouldShowTheCreatedType() {
        Assert.assertEquals(page().dropdownSelection(ScrapCreatePage.SCRAP_TYPE), ScrapContext.currentType(),
                "The Scrap Type does not match what the record was created with.");
    }

    @Then("Matrics dropdown should show the metric that was created")
    public void matricsShouldShowTheCreatedMetric() {
        Assert.assertEquals(page().dropdownSelection(ScrapCreatePage.MATRICS), ScrapContext.currentMetric(),
                "The Matrics does not match what the record was created with.");
    }

    @Then("UOM dropdown should show the unit of measure that was created")
    public void uomShouldShowTheCreatedUnit() {
        Assert.assertEquals(page().dropdownSelection(ScrapCreatePage.UOM), ScrapContext.currentUom(),
                "The UOM does not match what the record was created with.");
    }

    @Then("Scrap Type dropdown should match the type on the row")
    public void typeShouldMatchTheRow() {
        Assert.assertEquals(page().dropdownSelection(ScrapCreatePage.SCRAP_TYPE),
                page().typeOf(ScrapContext.notedRowDescription()),
                "The popup's Scrap Type does not match the row it was opened from.");
    }

    @Then("Matrics dropdown should match the metric on the row")
    public void matricsShouldMatchTheRow() {
        Assert.assertEquals(page().dropdownSelection(ScrapCreatePage.MATRICS),
                page().metricOf(ScrapContext.notedRowDescription()),
                "The popup's Matrics does not match the row it was opened from.");
    }

    @Then("UOM dropdown should match the UOM on the row")
    public void uomShouldMatchTheRow() {
        String onRow = page().uomOf(ScrapContext.notedRowDescription());
        String onPopup = page().dropdownSelection(ScrapCreatePage.UOM);
        Assert.assertTrue(onPopup.toLowerCase().startsWith(onRow.toLowerCase())
                       || onPopup.equalsIgnoreCase(onRow),
                "The popup shows the UOM \"" + onPopup + "\" for a row showing \"" + onRow + "\".");
    }

    @When("^User clicks on (Scrap Type|Matrics|UOM) dropdown$")
    public void userClicksDropdown(String kind) { page().openDropdown(kind); }

    @When("^User clicks on (Scrap Type|Matrics|UOM) dropdown multiple times quickly$")
    public void userClicksDropdownRapidly(String kind) { page().openDropdownMultipleTimes(kind); }

    @When("^User clicks on UOM dropdown without selecting Matrics$")
    public void userClicksUomWithoutMatrics() { page().openDropdown(ScrapCreatePage.UOM); }

    @Then("^(Scrap Type|Matrics|UOM) options should be displayed$")
    public void optionsShouldBeDisplayed(String kind) {
        Assert.assertTrue(page().isDropdownOpen(),
                "The " + kind + " options did not open. On screen: " + page().onScreen());
    }

    @Then("^(Scrap Type|Matrics|UOM) options should include \"([^\"]*)\"$")
    public void optionsShouldInclude(String kind, String option) {
        List<String> offered = page().dropdownOptions();
        Assert.assertTrue(offered.contains(option),
                "The " + kind + " dropdown offers no \"" + option + "\". It offers: " + offered);
    }

    @Then("^(Scrap Type|Matrics|UOM) options should be exactly (\\d+)$")
    public void optionsShouldBeExactly(String kind, int expected) {
        List<String> offered = page().dropdownOptions();
        Assert.assertEquals(offered.size(), expected,
                "The " + kind + " dropdown offers " + offered.size() + " option(s): " + offered);
    }

    @Then("dropdown options should be closed")
    public void dropdownOptionsShouldBeClosed() {
        Assert.assertTrue(page().isDropdownClosed(),
                "A dropdown's options are still open. On screen: " + page().onScreen());
    }

    @Then("dropdown options should not be displayed")
    public void dropdownOptionsShouldNotBeDisplayed() {
        Assert.assertFalse(page().isDropdownOpen(),
                "The dropdown opened when it should be fixed. On screen: " + page().onScreen());
    }

    @Then("only one dropdown options overlay should be displayed")
    public void onlyOneOverlayShouldBeDisplayed() {
        Assert.assertTrue(page().isDropdownOpen(), "No dropdown options opened at all.");
        Assert.assertEquals(page().openDropdownCount(), 1,
                page().openDropdownCount() + " dropdown overlays are stacked on screen.");
    }

    @When("User dismisses the open dropdown options")
    public void userDismissesTheOptions() { page().dismissDropdown(); }

    @When("^User selects \"([^\"]*)\" from the (Scrap Type|Matrics|UOM) dropdown$")
    public void userSelectsFromDropdown(String value, String kind) { selectAndRemember(kind, value); }

    @When("^User selects \"([^\"]*)\" from the (Scrap Type|Matrics|UOM) options$")
    public void userSelectsFromOpenOptions(String value, String kind) { selectAndRemember(kind, value); }

    private void selectAndRemember(String kind, String value) {
        page().selectOption(kind, value);
        if (ScrapCreatePage.SCRAP_TYPE.equals(kind)) {
            ScrapContext.sharedType(value);
        } else if (ScrapCreatePage.MATRICS.equals(kind)) {
            ScrapContext.sharedMetric(value);
            ScrapContext.sharedUom(page().dropdownSelection(ScrapCreatePage.UOM));
        } else {
            ScrapContext.sharedUom(value);
        }
    }

    @When("^User leaves (Scrap Type|UOM) unselected$")
    public void userLeavesDropdownUnselected(String kind) {
        Assert.assertEquals(page().dropdownSelection(kind), "",
                "The " + kind + " dropdown already reads \"" + flat(page().dropdownLabel(kind)) + "\".");
    }

    @Then("^(Save|Submit) button should not be reachable while dropdown options are open$")
    public void actionButtonShouldNotBeReachable(String label) {
        Assert.assertTrue(page().isDropdownOpen(), "No dropdown options are open.");
        boolean absent = "Save".equals(label) ? page().isSaveAbsent() : page().isSubmitAbsent();
        Assert.assertTrue(absent,
                "The " + label + " button is still reachable behind the open dropdown options.");
    }

    @Then("Close {string} button should not be reachable while dropdown options are open")
    public void closeShouldNotBeReachable(String label) {
        Assert.assertTrue(page().isDropdownOpen(), "No dropdown options are open.");
        Assert.assertTrue(page().isCloseAbsent(),
                "The close " + label + " is still reachable behind the open dropdown options.");
    }

    // ═══════════════════════════════════════════════════════════
    //  SUBMIT, SAVE AND CLOSE
    // ═══════════════════════════════════════════════════════════

    @Then("Submit button should be visible in Add Scrap popup")
    public void submitShouldBeVisible() {
        Assert.assertTrue(page().isSubmitVisible(), "No Submit button on the Add form.");
    }

    @Then("Save button should be visible in Edit Scrap popup")
    public void saveShouldBeVisible() {
        Assert.assertTrue(page().isSaveVisible(), "No Save button on the Edit form.");
    }

    @Then("Close {string} button should be visible in Scrap popup")
    public void closeShouldBeVisible(String label) {
        Assert.assertTrue(page().isCloseVisible(), "No close " + label + " on the popup.");
    }

    @Then("Add Image tile should be visible")
    public void imageTileShouldBeVisible() {
        Assert.assertTrue(page().isImageTileVisible(), "No Add Image tile on the form.");
    }

    @Then("no Submit button should be present in View Scrap popup")
    public void noSubmitOnView() {
        Assert.assertTrue(page().isSubmitAbsent(), "The View popup carries a Submit button.");
    }

    @Then("no Save button should be present in View Scrap popup")
    public void noSaveOnView() {
        Assert.assertTrue(page().isSaveAbsent(), "The View popup carries a Save button.");
    }

    @Then("no Add Image tile should be present in View Scrap popup")
    public void noImageTileOnView() {
        Assert.assertTrue(page().isImageTileAbsent(), "The View popup carries an Add Image tile.");
    }

    @When("User clicks Submit button in Add Scrap popup")
    public void userClicksSubmit() { page().clickSubmit(); }

    @When("User clicks Submit button multiple times quickly")
    public void userClicksSubmitRapidly() { page().clickSubmitMultipleTimes(); }

    @When("User clicks Save button in Edit Scrap popup")
    public void userClicksSave() { page().clickSave(); }

    @When("User clicks Save button multiple times quickly")
    public void userClicksSaveRapidly() { page().clickSaveMultipleTimes(); }

    @When("User clicks Close {string} button in Scrap popup")
    public void userClicksClose(String label) { page().clickClose(); }

    @Then("Scrap should be created successfully")
    public void scrapShouldBeCreated() {
        Assert.assertTrue(page().waitForCreateSaved(),
                "The Add form did not close onto the Scraps list. On screen: " + page().onScreen());
    }

    @Then("Scrap should be updated successfully")
    public void scrapShouldBeUpdated() {
        Assert.assertTrue(page().waitForUpdateSaved(),
                "The Edit form did not close onto the Scraps list. On screen: " + page().onScreen());
        if (!ScrapContext.editingShared() || !ScrapContext.hasSharedName()) {
            return;
        }
        try {
            ScrapContext.sharedName(ScrapContext.typedName().trim());
        } catch (IllegalStateException theNameWasNotChanged) {
            ScrapContext.sharedName(ScrapContext.sharedName());
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  VALIDATION AND THE CONFIRMATION ALERT
    // ═══════════════════════════════════════════════════════════

    @Then("Scrap Name field should show the error {string}")
    public void nameShouldShowTheError(String message) {
        Assert.assertTrue(page().isNameErrorShown(),
                "The Scrap Name field carries no \"" + message + "\"; its hint reads \""
                + page().nameHint() + "\". On screen: " + page().onScreen());
    }

    @Then("Scrap Name field should show no error")
    public void nameShouldShowNoError() {
        Assert.assertTrue(page().isNameErrorAbsent(),
                "The Scrap Name field still carries an error; its hint reads \""
                + page().nameHint() + "\".");
    }

    @Then("Description field should show no error")
    public void descriptionShouldShowNoError() {
        Assert.assertFalse(page().descriptionHint().contains("required"),
                "The Description hint carries an error: \"" + page().descriptionHint() + "\"");
    }

    @Then("exactly {int} validation errors should be displayed")
    public void exactlyThisManyErrors(int expected) {
        int shown = page().validationErrorCount();
        Assert.assertEquals(shown, expected,
                "The form shows " + shown + " validation error(s). On screen: " + page().onScreen());
    }

    @Then("Confirmation Alert should be displayed")
    public void confirmationAlertShouldBeDisplayed() {
        Assert.assertTrue(page().isConfirmationAlertDisplayed(),
                "No Confirmation Alert. On screen: " + page().onScreen());
    }

    @Then("Confirmation Alert should be closed")
    public void confirmationAlertShouldBeClosed() {
        Assert.assertTrue(page().isConfirmationAlertAbsent(), "The Confirmation Alert is still up.");
    }

    @Then("no Confirmation Alert should be displayed for Scrap")
    public void noConfirmationAlert() {
        Assert.assertTrue(page().isConfirmationAlertAbsent(),
                "A Confirmation Alert appeared when nothing had been changed.");
    }

    @Then("confirmation message should read {string}")
    public void confirmationMessageShouldRead(String expected) {
        Assert.assertEquals(page().confirmationMessage(), expected,
                "The confirmation message reads \"" + page().confirmationMessage() + "\".");
    }

    @When("User clicks on {string} button on the confirmation popup")
    public void userClicksYesExit(String label) {
        Assert.assertEquals(label, "Yes, Exit",
                "This step only knows the \"Yes, Exit\" button, not \"" + label + "\".");
        page().clickYesExit();
    }

    @When("User dismisses the Confirmation Alert")
    public void userDismissesTheAlert() { page().dismissConfirmationAlert(); }

    // ═══════════════════════════════════════════════════════════
    //  THE IMAGE TILE
    // ═══════════════════════════════════════════════════════════

    @When("User clicks the Add Image tile")
    public void userClicksTheImageTile() { page().clickImageTile(); }

    @Then("image source options should be displayed")
    public void imageOptionsShouldBeDisplayed() {
        Assert.assertTrue(page().areImageSourceOptionsDisplayed(),
                "No image source options. On screen: " + page().onScreen());
    }

    @Then("image source options should be closed")
    public void imageOptionsShouldBeClosed() {
        Assert.assertTrue(page().areImageSourceOptionsClosed(), "The image source options are still open.");
    }

    @When("User dismisses the image source options")
    public void userDismissesTheImageOptions() { page().dismissImageSourceOptions(); }

    @When("User chooses an image from the gallery")
    public void userChoosesAnImage() { page().chooseFirstGalleryImage(); }

    @Then("the chosen image should be shown on the form")
    public void chosenImageShouldBeShown() {
        Assert.assertTrue(page().isImageAttached(),
                "The form still shows the empty Add Image tile.");
    }

    // ═══════════════════════════════════════════════════════════
    //  NON-EDITABLE CONTROLS
    // ═══════════════════════════════════════════════════════════

    @Then("Scrap ID should be visible in Edit popup")
    public void recordIdShouldBeVisibleOnEdit() {
        Assert.assertTrue(page().isScrapIdVisible(), "The Edit form shows no Scrap ID.");
    }

    @Then("Scrap ID should be visible in View popup")
    public void recordIdShouldBeVisibleOnView() {
        Assert.assertTrue(page().isScrapIdVisible(), "The View popup shows no Scrap ID.");
    }

    @Then("Scrap ID shown should start with hash SCA")
    public void recordIdShouldStartWithSca() {
        Assert.assertTrue(page().recordIdText().startsWith("#SCA"),
                "The Scrap ID reads \"" + page().recordIdText() + "\".");
    }

    @Then("Scrap ID should not be an editable field")
    public void recordIdShouldNotBeEditable() {
        Assert.assertTrue(page().isScrapIdNonEditable(),
                "The Scrap ID is rendered as an editable field.");
    }

    @When("User notes the Scrap ID on the Edit form")
    public void userNotesTheRecordId() { ScrapContext.notedRecordId(page().recordIdText()); }

    @When("User notes the Scrap ID of the newly created Scrap")
    public void userNotesTheNewRecordId() { ScrapContext.notedRecordId(codeOfTheNewRecord()); }

    @Then("Scrap ID shown should match the one that was noted")
    public void recordIdShouldMatchTheNotedOne() {
        Assert.assertEquals(page().recordIdText(), ScrapContext.notedRecordId(),
                "The Scrap ID changed.");
    }

    @Then("Scrap ID on the popup should match the row")
    public void recordIdShouldMatchTheRow() {
        Assert.assertEquals(page().recordIdText(), ScrapContext.notedRecordId(),
                "The popup shows a different Scrap ID from the row it was opened from.");
    }

    @Then("the Scrap ID of the newly created Scrap should differ from the one that was noted")
    public void recordIdShouldDiffer() {
        String latest = codeOfTheNewRecord();
        Assert.assertNotEquals(latest, ScrapContext.notedRecordId(),
                "Both Scraps carry the Scrap ID " + latest + ".");
    }

    private String codeOfTheNewRecord() {
        String name = ScrapContext.typedName().trim();
        String row = page().findRecord(name);
        Assert.assertNotNull(row, "The Scrap \"" + name + "\" cannot be found to read its Scrap ID.");
        String code = page().codeOf(row);
        page().closeSearch();
        return code;
    }

    // ═══════════════════════════════════════════════════════════
    //  NOTING VALUES FOR A LATER COMPARISON
    // ═══════════════════════════════════════════════════════════

    @And("User notes the Scrap Name on the Edit form")
    public void userNotesTheName() { ScrapContext.notedName(page().nameValue()); }

    @And("User notes the Description on the Edit form")
    public void userNotesTheDescription() { ScrapContext.notedDescription(page().descriptionValue()); }

    @And("User notes every value on the Edit form")
    public void userNotesEveryValue() {
        ScrapContext.notedName(page().nameValue());
        ScrapContext.notedDescription(page().descriptionValue());
        ScrapContext.sharedType(page().dropdownSelection(ScrapCreatePage.SCRAP_TYPE));
        ScrapContext.sharedMetric(page().dropdownSelection(ScrapCreatePage.MATRICS));
        ScrapContext.sharedUom(page().dropdownSelection(ScrapCreatePage.UOM));
    }

    private String flat(String value) { return value.replace("\n", " / "); }
}
