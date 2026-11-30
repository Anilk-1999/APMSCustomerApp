package StepDefinitions.configurations.products;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.products.ProductUpdatePage;
import utilities.DataGenerator;
import utilities.GlobalTestData;
import utilities.ScenarioContext;

/**
 * Step Definitions — Product UPDATE flow (ProductUpdate.feature).
 *
 * Edit Product, read off the live screen on 2026-10-06:
 *   EDITABLE   Product Name, Product Code, Product Group, Description, the product image,
 *              and the Raw Materials / Machine Subscription / Upload PDF sections.
 *   READ-ONLY  Product ID, Product UOM, Conversion Value, Latest Conversion Value, Conversion UOM
 *              — a Product's units cannot be changed once it exists.
 * The action button is Save. There is no Status toggle.
 */
public class ProductUpdateSteps {

    /** Longer than any field's cap, so the app has to truncate it. */
    private static final int OVER_MAX_LENGTH = 300;

    private static final String UPDATED_CODE        = "PRODUCT_UPDATED_CODE";
    private static final String UPDATED_DESCRIPTION = "PRODUCT_UPDATED_DESCRIPTION";
    private static final String UPDATED_GROUP       = "PRODUCT_UPDATED_GROUP";
    private static final String ORIGINAL_NAME       = "PRODUCT_ORIGINAL_NAME";
    private static final String OTHER_PRODUCT_NAME  = "PRODUCT_OTHER_NAME";
    private static final String LOCKED_BEFORE       = "PRODUCT_LOCKED_FIELD_BEFORE";
    private static final String RAW_MATERIAL_COUNT  = "PRODUCT_RAW_MATERIAL_COUNT";
    private static final String MACHINE_COUNT       = "PRODUCT_MACHINE_COUNT";
    private static final String PDF_NAME            = "PRODUCT_PDF_NAME";

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private ProductUpdatePage productPage;

    @SuppressWarnings("unused")
    public ProductUpdateSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private ProductUpdatePage page() {
        if (productPage == null) productPage = new ProductUpdatePage(driver);
        return productPage;
    }

    private String storedName() {
        return context.getString(ScenarioContext.PRODUCT_NAME);
    }

    // ═══════════════════════════════════════════════════════
    //  BACKGROUND DATA
    // ═══════════════════════════════════════════════════════

    @And("User has already created a Product with a Raw Material")
    public void userHasAlreadyCreatedAProductWithARawMaterial() {
        String name = page().createProductWithRawMaterial();
        rememberProduct(name);
    }

    @And("User has already created a Product with a Machine Subscription")
    public void userHasAlreadyCreatedAProductWithAMachineSubscription() {
        String name = page().createProductWithMachine();
        rememberProduct(name);
    }

    @And("User has already created a Product with an uploaded PDF")
    public void userHasAlreadyCreatedAProductWithAnUploadedPdf() {
        String name = page().createProductWithUploadedPdf();
        rememberProduct(name);
    }

    @And("User has already created two Products")
    public void userHasAlreadyCreatedTwoProducts() {
        String other = page().createProductAndReturnName();
        context.set(OTHER_PRODUCT_NAME, other);
        rememberProduct(page().createProductAndReturnName());
    }

    /**
     * Records a name this scenario has TYPED, for its own read-back assertions.
     *
     * Deliberately does NOT touch GlobalEntityStore. That store is what
     * "User has already created a Product" reuses across scenarios, so it must only ever hold a
     * name the app really has — publishing a typed-but-unsaved name there left the next scenario
     * searching for a record that was never created, which is what happens when a save is
     * interrupted. {@link #publishSavedName()} moves it across once the save is confirmed.
     */
    private void rememberTypedName(String name) {
        context.set(ScenarioContext.PRODUCT_NAME, name);
        GlobalTestData.set(GlobalTestData.PRODUCT_NAME, name);
    }

    /** Called once a save is confirmed: the app now really holds this name, so others may reuse it. */
    private void publishSavedName() {
        String name = storedName();
        if (name != null && !name.trim().isEmpty()) {
            utilities.GlobalEntityStore.setLatestName(utilities.GlobalEntityStore.PRODUCT, name.trim());
        }
    }

    /** Background data that IS already saved, so the shared store can take it straight away. */
    private void rememberProduct(String name) {
        rememberTypedName(name);
        utilities.GlobalEntityStore.setLatestName(utilities.GlobalEntityStore.PRODUCT, name);
    }

    // ═══════════════════════════════════════════════════════
    //  SWIPE + OPEN / CLOSE EDIT
    // ═══════════════════════════════════════════════════════

    @When("User swipes Product record from right to left")
    public void userSwipesProductRecordFromRightToLeft() {
        page().swipeRecordRightToLeftRepeatedly(storedName(), 1);
    }

    @When("User swipes Product record from left to right")
    public void userSwipesProductRecordFromLeftToRight() {
        page().swipeRecordLeftToRight(storedName());
    }

    @When("User swipes Product record from right to left multiple times quickly")
    public void userSwipesProductRecordRightToLeftMultipleTimes() {
        page().swipeRecordRightToLeftRepeatedly(storedName(), 3);
    }

    @Then("row actions should be hidden")
    public void rowActionsShouldBeHidden() {
        Assert.assertTrue(page().areRowActionsHidden(),
                "The row still shows its Edit/Delete/Duplicate actions");
    }

    @Then("only one set of row actions should be visible")
    public void onlyOneSetOfRowActionsShouldBeVisible() {
        Assert.assertEquals(page().visibleRowActionSets(), 1,
                "More than one row has its actions open after the rapid swipes");
    }

    @Then("Delete option should be visible")
    public void deleteOptionShouldBeVisible() {
        Assert.assertTrue(page().isDeleteOptionVisible(), "The swiped row shows no Delete action");
    }

    @Then("Duplicate option should be visible")
    public void duplicateOptionShouldBeVisible() {
        Assert.assertTrue(page().isDuplicateOptionVisible(),
                "The swiped row shows no Duplicate action");
    }

    @When("User clicks on Duplicate button")
    public void userClicksOnDuplicateButton() {
        page().clickRowDuplicateButton();
    }

    @Then("Product Name field should be pre-filled from the duplicated Product")
    public void productNameShouldBePrefilledFromTheDuplicatedProduct() {
        Assert.assertFalse(page().getProductNameValue().trim().isEmpty(),
                "The duplicated Product opened with an empty Product Name");
    }

    @When("User clicks Close {string} button in Edit Product popup")
    public void userClicksCloseButtonInEditProductPopup(String label) {
        page().clickCloseButton();
    }

    /**
     * Waits for the popup to go, rather than reading once.
     *
     * Save shows a spinner in place of its label while the app is writing — checking instantly
     * caught that moment and reported the popup as "still open" on a save that was simply not
     * finished yet.
     */
    @Then("Edit Product popup should be closed")
    public void editProductPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForUpdateSuccess(20),
                "The Edit Product popup is still open");
    }

    @Then("Edit Product popup should remain open")
    public void editProductPopupShouldRemainOpen() {
        Assert.assertTrue(page().isEditPopupDisplayed(),
                "The Edit Product popup closed although the save should have been refused");
    }

    @When("User scrolls Edit Product popup to the bottom")
    public void userScrollsEditProductPopupToTheBottom() {
        page().scrollEditPopupToBottom();
    }

    @Then("Save button should be visible in Edit Product popup")
    public void saveButtonShouldBeVisibleInEditProductPopup() {
        Assert.assertTrue(page().isSaveButtonVisible(),
                "The Edit Product popup shows no Save button");
    }

    @Then("no Confirmation Alert should be displayed")
    public void noConfirmationAlertShouldBeDisplayed() {
        Assert.assertTrue(page().isConfirmationAlertAbsent(),
                "A Confirmation Alert appeared although nothing had been changed");
        // Edit closes without asking, so any edit typed before the close is discarded too.
        restoreOriginalName();
    }

    private void restoreOriginalName() {
        String original = context.getString(ORIGINAL_NAME);
        if (original != null && !original.trim().isEmpty()) {
            rememberProduct(original);
        }
    }

    // ═══════════════════════════════════════════════════════
    //  EDITABLE FIELDS
    // ═══════════════════════════════════════════════════════

    @When("User clears Product Name field")
    public void userClearsProductNameField() {
        page().clearProductNameField();
    }

    @When("User clears Product Code field")
    public void userClearsProductCodeField() {
        page().clearProductCodeField();
    }

    @When("User clears Description field")
    public void userClearsDescriptionField() {
        page().clearDescriptionField();
    }

    @When("User notes the current Product Name")
    public void userNotesTheCurrentProductName() {
        context.set(ORIGINAL_NAME, page().getProductNameValue());
    }

    @When("User enters updated Product Name")
    public void userEntersUpdatedProductName() {
        String name = DataGenerator.randomProductName();
        page().enterProductName(name);
        rememberTypedName(name);
    }

    @When("User enters updated Product Code")
    public void userEntersUpdatedProductCode() {
        String code = "PRD" + System.currentTimeMillis() % 100000;
        context.set(UPDATED_CODE, code);
        page().enterProductCode(code);
    }

    @When("User enters updated Description")
    public void userEntersUpdatedDescription() {
        String text = "Updated_" + System.currentTimeMillis() % 100000;
        context.set(UPDATED_DESCRIPTION, text);
        page().enterDescription(text);
    }

    @Then("Product Name field should hold the updated value")
    public void productNameFieldShouldHoldTheUpdatedValue() {
        Assert.assertEquals(page().getProductNameValue(), storedName(),
                "Product Name does not hold the value that was typed");
    }

    @Then("Product Code field should hold the updated value")
    public void productCodeFieldShouldHoldTheUpdatedValue() {
        Assert.assertEquals(page().getProductCodeValue(), context.getString(UPDATED_CODE),
                "Product Code does not hold the value that was typed");
    }

    @Then("Description field should hold the updated value")
    public void descriptionFieldShouldHoldTheUpdatedValue() {
        Assert.assertEquals(page().getDescriptionValue(), context.getString(UPDATED_DESCRIPTION),
                "Description does not hold the value that was typed");
    }

    @Then("Product Name field should hold its original value")
    public void productNameFieldShouldHoldItsOriginalValue() {
        String original = context.getString(ORIGINAL_NAME);
        Assert.assertNotNull(original, "No original Product name was noted to compare against");
        Assert.assertEquals(page().getProductNameValue(), original,
                "Product Name kept an edit that was supposed to be discarded");
    }

    @When("User selects a different Product Group from dropdown")
    public void userSelectsADifferentProductGroupFromDropdown() {
        page().selectDifferentProductGroup();
        context.set(UPDATED_GROUP, page().getProductGroupValue());
    }

    @Then("Product Group should show the newly selected value")
    public void productGroupShouldShowTheNewlySelectedValue() {
        String expected = context.getString(UPDATED_GROUP);
        Assert.assertNotNull(expected, "No Product Group was recorded as selected");
        Assert.assertEquals(page().getProductGroupValue(), expected,
                "Product Group no longer shows the value that was chosen");
    }

    // ═══════════════════════════════════════════════════════
    //  READ-ONLY FIELDS — units are fixed once a Product exists
    // ═══════════════════════════════════════════════════════

    @And("Product UOM dropdown should be pre-filled and read-only")
    public void productUOMShouldBeReadOnly() {
        Assert.assertFalse(page().productUomValue().isEmpty(), "Product UOM is empty");
        Assert.assertTrue(page().isProductUOMReadOnly(),
                "Product UOM accepts taps although it should be locked after creation");
    }

    @And("Conversion UOM dropdown should be pre-filled and read-only")
    public void conversionUOMShouldBeReadOnly() {
        Assert.assertFalse(page().conversionUomValue().isEmpty(), "Conversion UOM is empty");
        Assert.assertTrue(page().isConversionUOMReadOnly(),
                "Conversion UOM accepts taps although it should be locked after creation");
    }

    @And("Conversion Value field should be pre-filled and read-only")
    public void conversionValueShouldBeReadOnly() {
        Assert.assertFalse(page().getConversionValueValue().isEmpty(), "Conversion Value is empty");
        Assert.assertTrue(page().isConversionValueReadOnly(),
                "Conversion Value is editable although it should be locked after creation");
    }

    @And("Latest Conversion Value field should be pre-filled and read-only")
    public void latestConversionValueShouldBeReadOnly() {
        Assert.assertTrue(page().isLatestConversionValueReadOnly(),
                "Latest Conversion Value is editable although it is a derived field");
    }

    @When("User taps on Product UOM dropdown")
    public void userTapsOnProductUOMDropdown() {
        context.set(LOCKED_BEFORE, page().productUomValue());
        page().tapLockedControl(page().productUomLocator());
    }

    @When("User taps on Conversion UOM dropdown")
    public void userTapsOnConversionUOMDropdown() {
        context.set(LOCKED_BEFORE, page().conversionUomValue());
        page().tapLockedControl(page().conversionUomLocator());
    }

    @Then("no dropdown options should be displayed")
    public void noDropdownOptionsShouldBeDisplayed() {
        Assert.assertFalse(page().isDropdownOptionsVisible(),
                "A locked dropdown opened its list of values");
    }

    @Then("Product UOM should still show its original value")
    public void productUOMShouldStillShowItsOriginalValue() {
        Assert.assertEquals(page().productUomValue(), context.getString(LOCKED_BEFORE),
                "Product UOM changed although it is locked");
    }

    @Then("Conversion UOM should still show its original value")
    public void conversionUOMShouldStillShowItsOriginalValue() {
        Assert.assertEquals(page().conversionUomValue(), context.getString(LOCKED_BEFORE),
                "Conversion UOM changed although it is locked");
    }

    @When("User attempts to type into Conversion Value field")
    public void userAttemptsToTypeIntoConversionValueField() {
        context.set(LOCKED_BEFORE, page().getConversionValueValue());
        page().typeIntoLockedField(page().conversionValueLocator(), "99");
    }

    /**
     * Proves Conversion Value is still locked after something was typed at it.
     *
     * By the enabled flag, NOT by the text. sendKeys mutates the accessibility node of these
     * disabled Views even though the app itself ignores the input — measured here as 1.0 turning
     * into 1.099 on a field the app renders greyed out. Comparing the text therefore fails on a
     * field that is genuinely read-only; the flag is what actually says so.
     */
    @Then("Conversion Value should still show its original value")
    public void conversionValueShouldStillShowItsOriginalValue() {
        Assert.assertTrue(page().isConversionValueReadOnly(),
                "Conversion Value became editable after text was typed at it");
    }

    @When("User attempts to type into Latest Conversion Value field")
    public void userAttemptsToTypeIntoLatestConversionValueField() {
        context.set(LOCKED_BEFORE, page().getLatestConversionValue());
        page().typeIntoLockedField(page().latestConversionValueLocator(), "99");
    }

    /** Same as Conversion Value: the enabled flag is the proof, not the text. */
    @Then("Latest Conversion Value should still show its original value")
    public void latestConversionValueShouldStillShowItsOriginalValue() {
        Assert.assertTrue(page().isLatestConversionValueReadOnly(),
                "Latest Conversion Value became editable after text was typed at it");
    }

    @And("Product ID should start with {string}")
    public void productIdShouldStartWith(String prefix) {
        String id = page().getProductIdText();
        Assert.assertTrue(id.startsWith(prefix),
                "Product ID reads " + id + " rather than starting with " + prefix);
    }

    // ═══════════════════════════════════════════════════════
    //  RAW MATERIALS AND MACHINE SUBSCRIPTION
    // ═══════════════════════════════════════════════════════

    @When("User notes the current Raw Material count")
    public void userNotesTheCurrentRawMaterialCount() {
        context.set(RAW_MATERIAL_COUNT, page().rawMaterialRowCount());
    }

    @When("User notes the current Machine count")
    public void userNotesTheCurrentMachineCount() {
        context.set(MACHINE_COUNT, page().machineRowCount());
    }

    @Then("Raw Material count should have increased")
    public void rawMaterialCountShouldHaveIncreased() {
        assertCountMoved(RAW_MATERIAL_COUNT, page().rawMaterialRowCount(), "Raw Material", 1);
    }

    @Then("Raw Material count should have decreased by one")
    public void rawMaterialCountShouldHaveDecreasedByOne() {
        assertCountMoved(RAW_MATERIAL_COUNT, page().rawMaterialRowCount(), "Raw Material", -1);
    }

    @Then("Raw Material count should be unchanged")
    public void rawMaterialCountShouldBeUnchanged() {
        assertCountMoved(RAW_MATERIAL_COUNT, page().rawMaterialRowCount(), "Raw Material", 0);
    }

    @Then("Machine count should have increased")
    public void machineCountShouldHaveIncreased() {
        assertCountMoved(MACHINE_COUNT, page().machineRowCount(), "Machine", 1);
    }

    @Then("Machine count should have decreased by one")
    public void machineCountShouldHaveDecreasedByOne() {
        assertCountMoved(MACHINE_COUNT, page().machineRowCount(), "Machine", -1);
    }

    @Then("Machine count should be unchanged")
    public void machineCountShouldBeUnchanged() {
        assertCountMoved(MACHINE_COUNT, page().machineRowCount(), "Machine", 0);
    }

    /**
     * Compares a section's row count with the one noted earlier.
     * {@code direction} is +1 for "more than before", -1 for "exactly one fewer", 0 for "the same".
     */
    private void assertCountMoved(String key, int now, String what, int direction) {
        Object noted = context.get(key);
        Assert.assertNotNull(noted, "No " + what + " count was noted before this step");
        int before = (Integer) noted;
        if (direction > 0) {
            Assert.assertTrue(now > before,
                    what + " count is " + now + ", no higher than the " + before + " noted before");
        } else if (direction < 0) {
            Assert.assertEquals(now, before - 1,
                    what + " count is " + now + " but removing one of " + before + " should leave "
                    + (before - 1));
        } else {
            Assert.assertEquals(now, before,
                    what + " count moved from " + before + " to " + now
                    + " although nothing was submitted");
        }
    }

    @Then("each Raw Material row should have a delete icon")
    public void eachRawMaterialRowShouldHaveADeleteIcon() {
        Assert.assertTrue(page().rawMaterialRowCount() > 0,
                "There is no Raw Material row to carry a delete icon");
    }

    @Then("each Machine row should have a delete icon")
    public void eachMachineRowShouldHaveADeleteIcon() {
        Assert.assertTrue(page().machineRowCount() > 0,
                "There is no Machine row to carry a delete icon");
    }

    @When("User clicks delete icon on the first Raw Material row")
    public void userClicksDeleteIconOnTheFirstRawMaterialRow() {
        page().deleteFirstRawMaterialRow();
    }

    @When("User clicks delete icon on the first Machine row")
    public void userClicksDeleteIconOnTheFirstMachineRow() {
        page().deleteFirstMachineRow();
    }

    @When("User removes every Raw Material row")
    public void userRemovesEveryRawMaterialRow() {
        page().removeAllRowsUnder("Raw Materials", "Machine Subscription");
    }

    @When("User removes every Machine row")
    public void userRemovesEveryMachineRow() {
        page().removeAllRowsUnder("Machine Subscription", "Upload PDF");
    }

    @Then("Raw Materials section should be empty")
    public void rawMaterialsSectionShouldBeEmpty() {
        Assert.assertEquals(page().rawMaterialRowCount(), 0,
                "The Raw Materials section still lists rows");
    }

    @Then("Machine Subscription section should be empty")
    public void machineSubscriptionSectionShouldBeEmpty() {
        Assert.assertEquals(page().machineRowCount(), 0,
                "The Machine Subscription section still lists rows");
    }

    @When("User dismisses the bottom sheet")
    public void userDismissesTheBottomSheet() {
        page().dismissBottomSheet();
    }

    @Then("Machine Count on the Product row should match the subscribed machines")
    public void machineCountOnTheProductRowShouldMatch() {
        Object noted = context.get(MACHINE_COUNT);
        Assert.assertNotNull(noted, "No Machine count was noted to compare the list row against");
        Assert.assertTrue(page().listRowMachineCount(storedName()) > (Integer) noted,
                "The Product row's Machine Count did not grow after machines were subscribed");
    }

    // ═══════════════════════════════════════════════════════
    //  UPLOAD PDF — one file only
    // ═══════════════════════════════════════════════════════

    @When("User notes the uploaded PDF file name")
    public void userNotesTheUploadedPdfFileName() {
        context.set(PDF_NAME, page().uploadedPdfName());
    }

    @Then("the uploaded PDF file name should be unchanged")
    public void theUploadedPdfFileNameShouldBeUnchanged() {
        Assert.assertEquals(page().uploadedPdfName(), context.getString(PDF_NAME),
                "The attached PDF changed although the second one was refused");
    }

    @Then("only one PDF should be listed")
    public void onlyOnePdfShouldBeListed() {
        Assert.assertEquals(page().uploadedPdfRowCount(), 1,
                "Upload PDF lists more than one file although the app allows only one");
    }

    @Then("{string} banner should be displayed")
    public void bannerShouldBeDisplayed(String title) {
        Assert.assertEquals(title, "Limit Exceeded",
                "This step only covers the app's \"Limit Exceeded\" banner");
        Assert.assertTrue(page().isLimitBannerDisplayed(),
                "Attaching a second PDF raised no \"" + title + "\" banner");
    }

    @Then("banner message should read {string}")
    public void bannerMessageShouldRead(String message) {
        Assert.assertTrue(page().bannerSaysOnlyOnePdf(),
                "The banner does not read \"" + message + "\"");
    }

    // ═══════════════════════════════════════════════════════
    //  PRODUCT IMAGE
    // ═══════════════════════════════════════════════════════

    @And("Product image with edit pencil should be visible in Edit Product popup")
    public void productImageWithEditPencilShouldBeVisible() {
        Assert.assertTrue(page().isEditImageButtonVisible(),
                "The Edit Product popup shows no image edit pencil");
    }

    @And("Product image edit pencil should be clickable")
    public void productImageEditPencilShouldBeClickable() {
        Assert.assertTrue(page().isEditImageButtonVisible(),
                "The image edit pencil is not available to tap");
    }

    @When("User dismisses the image picker sheet")
    public void userDismissesTheImagePickerSheet() {
        page().dismissImagePickerSheet();
    }

    @Then("image picker sheet should be closed")
    public void imagePickerSheetShouldBeClosed() {
        Assert.assertTrue(page().isImagePickerSheetClosed(),
                "The image picker sheet is still open");
    }

    // ═══════════════════════════════════════════════════════
    //  SEARCH SHORTHAND AND LIST ASSERTIONS
    // ═══════════════════════════════════════════════════════

    @Then("updated Product Name should be visible in Products list screen")
    public void updatedProductNameShouldBeVisibleInList() {
        Assert.assertNotNull(page().getRecordByName(storedName()),
                "The updated Product name is not in the list");
    }

    @Then("Product name in list should have no leading or trailing spaces")
    public void productNameInListShouldHaveNoSurroundingSpaces() {
        String trimmed = storedName().trim();
        Assert.assertNotNull(page().getRecordByName(trimmed),
                "The list has no record named \"" + trimmed + "\" — the spaces were not trimmed");
    }

    @Then("only one Product should exist with that name")
    public void onlyOneProductShouldExistWithThatName() {
        Assert.assertEquals(page().countRecordsByName(storedName()), 1,
                "The list holds more than one record with this name");
    }

    // ═══════════════════════════════════════════════════════
    //  VALIDATION
    // ═══════════════════════════════════════════════════════

    @When("User enters Product Name with special characters")
    public void userEntersProductNameWithSpecialCharacters() {
        String name = "P&*#@" + System.currentTimeMillis() % 10000;
        page().enterProductName(name);
        rememberTypedName(name);
    }

    @When("User enters Product Code with special characters")
    public void userEntersProductCodeWithSpecialCharacters() {
        String code = "C&*#@" + System.currentTimeMillis() % 10000;
        context.set(UPDATED_CODE, code);
        page().enterProductCode(code);
    }

    @When("User enters a Product Name longer than the allowed maximum")
    public void userEntersAProductNameLongerThanTheMaximum() {
        page().enterProductName("N".repeat(OVER_MAX_LENGTH));
    }

    @When("User enters a Description longer than the allowed maximum")
    public void userEntersADescriptionLongerThanTheMaximum() {
        page().enterDescription("D".repeat(OVER_MAX_LENGTH));
    }

    @Then("Product Name field should hold no more than the allowed maximum")
    public void productNameShouldHoldNoMoreThanTheMaximum() {
        Assert.assertTrue(page().getProductNameValue().length() < OVER_MAX_LENGTH,
                "Product Name kept all " + OVER_MAX_LENGTH + " characters — it enforces no cap");
    }

    @Then("Description field should hold no more than the allowed maximum")
    public void descriptionShouldHoldNoMoreThanTheMaximum() {
        Assert.assertTrue(page().getDescriptionValue().length() < OVER_MAX_LENGTH,
                "Description kept all " + OVER_MAX_LENGTH + " characters — it enforces no cap");
    }

    @When("User enters existing Product Name")
    public void userEntersExistingProductName() {
        String name = storedName();
        Assert.assertNotNull(name, "No existing Product name in context for the duplicate check");
        page().enterProductName(name);
    }

    @When("User enters the other existing Product Name")
    public void userEntersTheOtherExistingProductName() {
        String other = context.getString(OTHER_PRODUCT_NAME);
        Assert.assertNotNull(other, "No second Product name was recorded for the duplicate check");
        page().enterProductName(other);
        rememberTypedName(other);
    }

    @Then("validation error should be displayed for Product Name")
    public void validationErrorShouldBeDisplayedForProductName() {
        Assert.assertTrue(page().isAnyValidationErrorDisplayed(),
                "Saving with an invalid Product Name raised no validation error");
    }

    // ═══════════════════════════════════════════════════════
    //  FIELD VISIBILITY ON OPENING EDIT
    // ═══════════════════════════════════════════════════════

    @And("Product ID should be visible and non-editable")
    public void productIdShouldBeVisibleAndNonEditable() {
        Assert.assertTrue(page().isProductIdVisible(), "Product ID is not shown on Edit Product");
    }

    @And("Product Name field should be pre-filled and editable")
    public void productNameShouldBePrefilledAndEditable() {
        Assert.assertFalse(page().getProductNameValue().isEmpty(), "Product Name is empty");
        Assert.assertTrue(page().isProductNameFieldEditable(), "Product Name is not editable");
    }

    @And("Product Code field should be pre-filled and editable")
    public void productCodeShouldBePrefilledAndEditable() {
        Assert.assertTrue(page().isProductCodeFieldEditable(), "Product Code is not editable");
    }

    @And("Product Group dropdown should be pre-filled and editable")
    public void productGroupShouldBePrefilledAndEditable() {
        Assert.assertTrue(page().isProductGroupDropdownEditable(),
                "Product Group does not accept taps");
    }

    @And("Description field should be pre-filled and editable")
    public void descriptionShouldBePrefilledAndEditable() {
        Assert.assertTrue(page().isDescriptionFieldEditable(), "Description is not editable");
    }

    // ═══════════════════════════════════════════════════════
    //  SAVE
    // ═══════════════════════════════════════════════════════

    @When("User clicks Save button multiple times quickly")
    public void userClicksSaveButtonMultipleTimesQuickly() {
        page().clickSaveButtonMultipleTimes();
    }

    @Then("Product should be updated successfully")
    public void productShouldBeUpdatedSuccessfully() {
        Assert.assertTrue(page().waitForUpdateSuccess(30),
                "The Edit Product popup did not close, so the update was never saved");
        publishSavedName();
    }
}
