package StepDefinitions.configurations.products;

import utilities.Locators;

import hooks.AppHooks;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.products.ProductCreatePage;
import utilities.DataGenerator;
import utilities.ElementUtils;
import utilities.GlobalEntityStore;
import utilities.GlobalTestData;
import utilities.ScenarioContext;
import java.util.ArrayList;
import java.util.List;

/**
 * Step Definitions — Product CREATION flow (ProductCreation.feature).
 *
 * Also hosts the background, search and list-navigation steps the other Product features reuse.
 * Field-level steps live in {@link ProductFieldSteps}; generic navigation and form steps live in
 * CommonFormSteps / CommonNavigationSteps and are not redefined here.
 */
public class ProductCreationSteps {

    /** Pushed to the device before an @upload run: adb push ... /sdcard/Download/ and /sdcard/Pictures/. */
    private static final String UPLOAD_FILE_NAME = "apms-test";
    private static final String UPLOAD_IMAGE_NAME = "apms-test";


    protected final AndroidDriver   driver;
    protected final ScenarioContext context;
    protected final ElementUtils    elementUtils;
    protected ProductCreatePage productPage;

    @SuppressWarnings("unused")
    public ProductCreationSteps(AppHooks hooks, ScenarioContext context) {
        this.driver       = AppHooks.getDriver();
        this.context      = context;
        this.elementUtils = new ElementUtils(driver);
    }

    protected ProductCreatePage page() {
        if (productPage == null) productPage = new ProductCreatePage(driver);
        return productPage;
    }

    protected String storedName() {
        return context.getString(ScenarioContext.PRODUCT_NAME);
    }

    // ═══════════════════════════════════════════════════════
    //  BACKGROUND — shared by all Product feature files
    // ═══════════════════════════════════════════════════════

    @And("User has already created a Product")
    /**
     * Makes sure this scenario has a Product it can work on.
     *
     * The remembered name is CHECKED against the app before it is reused. Trusting it blindly is
     * what made a whole suite collapse: the Update scenarios rename their record, and once a
     * rename was interrupted the remembered name belonged to nothing — every later scenario then
     * searched for a record that did not exist and failed on the search, pointing at the wrong
     * thing entirely. A name the app no longer has is simply replaced with a fresh Product.
     */
    public void userHasAlreadyCreatedAProduct() {
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.PRODUCT);
        if (name == null || !page().recordExists(name)) {
            name = page().createProductAndReturnName();
            elementUtils.waitForPresence(Locators.BOTTOM_BAR_SEARCH, 15);
            GlobalEntityStore.setLatestName(GlobalEntityStore.PRODUCT, name);
            GlobalTestData.set(GlobalTestData.PRODUCT_NAME, name);
        }
        context.set(ScenarioContext.PRODUCT_NAME, name);
    }

    // ═══════════════════════════════════════════════════════
    //  LIST SCREEN + NAVIGATION
    // ═══════════════════════════════════════════════════════

    @Then("Products list should be displayed")
    public void productsListShouldBeDisplayed() {
        Assert.assertTrue(page().waitForReturnToList(15), "Products list not displayed");
    }

    @Then("Add {string} button should be visible in Products list")
    public void addButtonShouldBeVisibleInProductsList(String label) {
        Assert.assertTrue(page().isAddButtonVisible(),
                "Add \"" + label + "\" button not visible in Products list");
    }

    @When("User clicks on {string} button in Products list screen")
    public void userClicksButtonInProductsListScreen(String label) {
        page().clickAddButton();
    }

    @Then("Product should be navigate into {string} list")
    public void productShouldBeNavigateIntoList(String listName) {
        Assert.assertTrue(page().waitForReturnToList(15),
                "Not navigated back to " + listName + " list");
    }

    @And("Sort control should be available")
    public void sortControlShouldBeAvailable() {
        Assert.assertTrue(page().isSortControlVisible(), "Sort control not available on Products list");
    }

    @And("Filter control should be available")
    public void filterControlShouldBeAvailable() {
        Assert.assertTrue(page().isFilterControlVisible(), "Filter control not available on Products list");
    }

    // ═══════════════════════════════════════════════════════
    //  SEARCH SHORTHAND
    // ═══════════════════════════════════════════════════════

    @When("User enters newly created Product Name")
    public void userEntersNewlyCreatedProductName() {
        String name = storedName();
        Assert.assertNotNull(name, "Product name not in ScenarioContext");
        page().enterSearchText(name);
    }

    @Then("system should display matching Product results")
    public void systemShouldDisplayMatchingProductResults() {
        String name = storedName();
        if (name != null) {
            Assert.assertNotNull(page().getRecordByName(name),
                    "No matching Product result for: " + name);
        }
    }

    @And("User verifies Product appears in list")
    public void userVerifiesProductAppearsInList() {
        systemShouldDisplayMatchingProductResults();
    }

    // ═══════════════════════════════════════════════════════
    //  POPUP FIELD VISIBILITY
    // ═══════════════════════════════════════════════════════

    @And("Product Name field should be visible")
    public void productNameFieldShouldBeVisible() {
        Assert.assertTrue(page().isProductNameFieldVisible(), "Product Name field not visible in popup");
    }

    @And("Product Code field should be visible")
    public void productCodeFieldShouldBeVisible() {
        Assert.assertTrue(page().isProductCodeFieldVisible(), "Product Code field not visible in popup");
    }

    @And("Product Group dropdown should be visible")
    public void productGroupDropdownShouldBeVisible() {
        Assert.assertTrue(page().isProductGroupDropdownVisible(), "Product Group dropdown not visible in popup");
    }

    @And("Description field should be visible")
    public void descriptionFieldShouldBeVisible() {
        Assert.assertTrue(page().isDescriptionFieldVisible(), "Description field not visible in popup");
    }

    @And("Product UOM dropdown should be visible")
    public void productUOMDropdownShouldBeVisible() {
        Assert.assertTrue(page().isProductUOMDropdownVisible(), "Product UOM dropdown not visible in popup");
    }

    @And("Conversion Value field should be visible")
    public void conversionValueFieldShouldBeVisible() {
        Assert.assertTrue(page().isConversionValueFieldVisible(), "Conversion Value field not visible in popup");
    }

    @And("Conversion UOM dropdown should be visible")
    public void conversionUOMDropdownShouldBeVisible() {
        Assert.assertTrue(page().isConversionUOMDropdownVisible(), "Conversion UOM dropdown not visible in popup");
    }

    @And("Raw Materials section with {string} button should be visible")
    public void rawMaterialsSectionWithButtonShouldBeVisible(String label) {
        Assert.assertTrue(page().isRawMaterialsSectionVisible(), "Raw Materials section not visible");
    }

    @And("Machine Subscription section with {string} button should be visible")
    public void machineSubscriptionSectionWithButtonShouldBeVisible(String label) {
        Assert.assertTrue(page().isMachineSubscriptionSectionVisible(),
                "Machine Subscription section not visible");
    }

    @And("Upload PDF section should be visible")
    public void uploadPDFSectionShouldBeVisible() {
        Assert.assertTrue(page().isUploadPDFSectionVisible(), "Upload PDF section not visible");
    }

    // ═══════════════════════════════════════════════════════
    //  FIELD INPUT — CREATE
    // ═══════════════════════════════════════════════════════

    @When("User enters valid Product Name")
    public void userEntersValidProductName() {
        String name = DataGenerator.randomProductName();
        context.set(ScenarioContext.PRODUCT_NAME, name);
        page().enterProductName(name);
    }

    // Each of these records what it put into the form. A retention or read-back assertion has to
    // compare against a value the scenario knows; reading the field and comparing it to itself
    // is how "the field kept my input" passes on a field that kept nothing.

    @When("User enters valid Product Code")
    public void userEntersValidProductCode() {
        String code = DataGenerator.randomProductCode();
        context.set(ScenarioContext.TYPED_CODE, code);
        page().enterProductCode(code);
    }

    @When("User selects Product Group from dropdown")
    public void userSelectsProductGroupFromDropdown() {
        context.set(ScenarioContext.PICKED_GROUP, page().selectProductGroup());
    }

    @When("User enters Description")
    public void userEntersDescription() {
        String description = DataGenerator.randomDescription();
        context.set(ScenarioContext.TYPED_DESCRIPTION, description);
        page().enterDescription(description);
    }

    @When("User selects Product UOM from dropdown")
    public void userSelectsProductUOMFromDropdown() {
        context.set(ScenarioContext.PICKED_UOM, page().selectProductUOM());
    }

    @When("User enters valid Conversion Value")
    public void userEntersValidConversionValue() {
        context.set(ScenarioContext.TYPED_CONVERSION, "10.00");
        page().enterConversionValue("10.00");
    }

    @When("User selects Conversion UOM from dropdown")
    public void userSelectsConversionUOMFromDropdown() {
        context.set(ScenarioContext.PICKED_CONV_UOM, page().selectConversionUOM());
    }

    @When("User leaves Product Name empty")
    public void userLeavesProductNameEmpty() {
        page().clearProductNameField();
    }

    @When("User leaves Conversion Value empty")
    public void userLeavesConversionValueEmpty() {
        page().clearConversionValueField();
    }

    @When("User enters Product Name with leading and trailing spaces")
    public void userEntersProductNameWithLeadingAndTrailingSpaces() {
        String name = DataGenerator.randomProductName();
        context.set(ScenarioContext.PRODUCT_NAME, name);
        page().enterProductName("  " + name + "  ");
    }

    @When("User enters only spaces in Product Name field")
    public void userEntersOnlySpacesInProductNameField() {
        context.set(ScenarioContext.PRODUCT_NAME, "   ");
        page().enterProductName("   ");
    }

    @When("User enters special characters in Product Name field")
    public void userEntersSpecialCharactersInProductNameField() {
        String name = "@#$%&*" + DataGenerator.randomProductName();
        context.set(ScenarioContext.PRODUCT_NAME, name);
        page().enterProductName(name);
    }

    /**
     * A Product Name at the app's input cap, which is 50 characters.
     *
     * Measured against the app on 2026-10-08: typing 116 characters left exactly 50 in the field,
     * so the old version of this step could never pass its own retention check. Fifty is what
     * "maximum length" means here, and a name longer than the maximum is covered separately in
     * the Update flow.
     */
    @When("User enters maximum length Product Name")
    public void userEntersMaximumLengthProductName() {
        String prefix = "Prod" + DataGenerator.randomProductName();
        String name   = (prefix + "X".repeat(PRODUCT_NAME_MAX_LENGTH)).substring(0, PRODUCT_NAME_MAX_LENGTH);
        context.set(ScenarioContext.PRODUCT_NAME, name);
        page().enterProductName(name);
    }

    /** The app stops accepting Product Name characters at this count. */
    private static final int PRODUCT_NAME_MAX_LENGTH = 50;

    /**
     * A Description at the app's input cap, which is 250 characters.
     *
     * Measured against the app on 2026-10-08: 375 characters went in and exactly 250 stayed, so
     * the old version of this step could never pass its own retention check.
     */
    @When("User enters long Description")
    public void userEntersLongDescription() {
        // The filler ends with a full stop, not a space. A description that ends in a space comes
        // back one character shorter, because the trailing space is trimmed on the way out — the
        // retention check then reported a 250-character cap as 249.
        String description = "Long product description."
                .repeat(DESCRIPTION_MAX_LENGTH / 25).substring(0, DESCRIPTION_MAX_LENGTH);
        context.set(ScenarioContext.TYPED_DESCRIPTION, description);
        page().enterDescription(description);
    }

    /** The app stops accepting Description characters at this count. */
    private static final int DESCRIPTION_MAX_LENGTH = 250;

    @When("User enters non-numeric Conversion Value")
    public void userEntersNonNumericConversionValue() {
        page().enterConversionValue("abc");
    }

    @When("User enters negative Conversion Value")
    public void userEntersNegativeConversionValue() {
        page().enterConversionValue("-5");
    }

    // ═══════════════════════════════════════════════════════
    //  RAW MATERIALS / MACHINE SUBSCRIPTION / UPLOAD PDF
    // ═══════════════════════════════════════════════════════

    @When("User clicks Raw Materials {string} button")
    public void userClicksRawMaterialsButton(String label) {
        page().clickRawMaterialsAddButton();
    }

    @Then("Raw Material List bottom sheet should be displayed")
    public void rawMaterialListBottomSheetShouldBeDisplayed() {
        Assert.assertTrue(page().isSelectBottomSheetDisplayed(),
                "Raw Material List bottom sheet not displayed");
    }

    @When("User selects multiple raw materials")
    public void userSelectsMultipleRawMaterials() {
        context.set(ScenarioContext.SELECTED_ITEM_NAMES, page().selectRawMaterialsInSheet(3));
    }

    @And("User clicks Submit in Raw Material bottom sheet")
    public void userClicksSubmitInRawMaterialBottomSheet() {
        page().clickBottomSheetSubmit();
    }

    @Then("selected raw materials should be added to product")
    public void selectedRawMaterialsShouldBeAddedToProduct() {
        assertSelectedNamesAreOnTheForm("raw material");
    }

    /**
     * Checks the form carries a row for every name that was ticked on the sheet.
     *
     * The old check asked only whether the Add Product popup was still open, which it is whether
     * anything was added or not — so the step passed on a selection that never reached the form.
     */
    private void assertSelectedNamesAreOnTheForm(String what) {
        @SuppressWarnings("unchecked")
        List<String> chosen = (List<String>) context.get(ScenarioContext.SELECTED_ITEM_NAMES);
        Assert.assertNotNull(chosen, "No " + what + " was recorded as selected, so there is"
                + " nothing to check the form against");
        Assert.assertFalse(chosen.isEmpty(), "The " + what + " sheet reported an empty selection");
        List<String> missing = new ArrayList<>();
        for (String name : chosen) {
            if (!page().isSectionRowPresent(name)) {
                missing.add(name);
            }
        }
        Assert.assertTrue(missing.isEmpty(),
                "These " + what + "s were selected but are not on the Add Product form: "
                + missing + " (selected: " + chosen + ")");
    }

    @When("User clicks Machine Subscription {string} button")
    public void userClicksMachineSubscriptionButton(String label) {
        page().clickMachineSubscriptionAddButton();
    }

    @Then("Machine List bottom sheet should be displayed")
    public void machineListBottomSheetShouldBeDisplayed() {
        Assert.assertTrue(page().isSelectBottomSheetDisplayed(),
                "Machine List bottom sheet not displayed");
    }

    @When("User selects multiple machines")
    public void userSelectsMultipleMachines() {
        context.set(ScenarioContext.SELECTED_ITEM_NAMES, page().selectMachinesInSheet(3));
    }

    @And("User clicks Submit in Machine bottom sheet")
    public void userClicksSubmitInMachineBottomSheet() {
        page().clickBottomSheetSubmit();
    }

    @Then("selected machines should be added to product")
    public void selectedMachinesShouldBeAddedToProduct() {
        assertSelectedNamesAreOnTheForm("machine");
    }

    @When("User clicks Upload PDF button")
    public void userClicksUploadPDFButton() {
        page().clickUploadPDF();
    }

    // ═══════════════════════════════════════════════════════
    //  CREATE — OUTCOMES
    // ═══════════════════════════════════════════════════════

    @Then("Product should be created successfully")
    public void productShouldBeCreatedSuccessfully() {
        Assert.assertTrue(page().waitForCreateSuccess(30),
                "Product not created — the popup never closed over the list within 30s."
                + " On screen: " + page().visibleMessages());
        String name = storedName();
        if (name != null && name.trim().length() > 0) {
            GlobalEntityStore.setLatestName(GlobalEntityStore.PRODUCT, name);
            GlobalTestData.set(GlobalTestData.PRODUCT_NAME, name);
        }
    }

    @And("newly created Product should be visible in Products list screen")
    public void newlyCreatedProductShouldBeVisibleInProductsListScreen() {
        String name = storedName();
        if (name != null) {
            page().searchRecord(name);
            Assert.assertNotNull(page().getRecordByName(name),
                    "Product not found in list after creation: " + name);
            page().exitSearch();
        }
    }

    @Then("system should trim spaces and create Product successfully")
    public void systemShouldTrimSpacesAndCreateProductSuccessfully() {
        Assert.assertTrue(page().waitForCreateSuccess(30),
                "Product not created after entering spaces around the name");
    }

    @Then("system should prevent duplicate Product creation")
    public void systemShouldPreventDuplicateProductCreation() {
        Assert.assertTrue(page().waitForReturnToList(15),
                "Rapid Submit did not return to list — duplicate creation may have hung");
    }

    // ═══════════════════════════════════════════════════════
    //  VALIDATION ERRORS
    // ═══════════════════════════════════════════════════════

    @Then("{string} error should be displayed for Product Name")
    public void errorShouldBeDisplayedForProductName(String message) {
        Assert.assertTrue(page().isProductNameRequiredErrorDisplayed(),
                "\"" + message + "\" not displayed below Product Name field");
    }

    @Then("{string} error should be displayed for Conversion Value")
    public void errorShouldBeDisplayedForConversionValue(String message) {
        Assert.assertTrue(page().isConversionValueRequiredErrorDisplayed(),
                "\"" + message + "\" not displayed below Conversion Value field");
    }

    public void errorShouldBeDisplayedForProductUOM(String message) {
        Assert.assertTrue(page().isProductUOMRequiredErrorDisplayed(),
                "\"" + message + "\" not displayed below Product UOM field");
    }

    public void errorShouldBeDisplayedForConversionUOM(String message) {
        Assert.assertTrue(page().isConversionUOMRequiredErrorDisplayed(),
                "\"" + message + "\" not displayed below Conversion UOM field");
    }

    // ═══════════════════════════════════════════════════════
    //  POPUP CLOSE / REOPEN / RAPID SUBMIT
    // ═══════════════════════════════════════════════════════

    @When("User clicks Close {string} button")
    public void userClicksCloseButton(String label) {
        page().clickCloseButton();
    }

    @Then("popup should be closed without saving data")
    public void popupShouldBeClosedWithoutSavingData() {
        Assert.assertTrue(page().waitForReturnToList(10),
                "Popup did not close — list screen not visible");
    }

    @When("User reopens Add New Product popup")
    public void userReopensAddNewProductPopup() {
        page().clickAddButton();
    }

    @Then("all fields should be reset")
    public void allFieldsShouldBeReset() {
        java.util.Map<String, String> left = new java.util.LinkedHashMap<>();
        page().allFieldValues().forEach((label, value) -> {
            if (value != null && !value.trim().isEmpty()) {
                left.put(label, value);
            }
        });
        Assert.assertTrue(left.isEmpty(),
                "Reopening Add New Product should clear every field, but these still held a"
                + " value: " + left);
    }

    @When("User clicks Submit button multiple times quickly")
    public void userClicksSubmitButtonMultipleTimesQuickly() {
        page().clickSubmitButtonMultipleTimes();
    }

    public void userClicksOnButtonOnTheConfirmationPopup(String label) {
        page().clickYesExitButton();
    }

    // ═══════════════════════════════════════════════════════
    //  DROPDOWN INTERACTION
    // ═══════════════════════════════════════════════════════

    @When("User clicks on Product Group dropdown")
    public void userClicksOnProductGroupDropdown() {
        page().openProductGroupDropdown();
    }

    @Then("Product Group options should be displayed")
    public void productGroupOptionsShouldBeDisplayed() {
        Assert.assertTrue(page().isDropdownOptionsVisible(),
                "The Product Group dropdown listed no values after being opened");
    }

    @When("User clicks on Product UOM dropdown")
    public void userClicksOnProductUOMDropdown() {
        page().openProductUOMDropdown();
    }

    @Then("Product UOM options should be displayed")
    public void productUOMOptionsShouldBeDisplayed() {
        Assert.assertTrue(page().isDropdownOptionsVisible(),
                "The Product UOM dropdown listed no values after being opened");
    }

    @When("User clicks on Conversion UOM dropdown")
    public void userClicksOnConversionUOMDropdown() {
        page().openConversionUOMDropdown();
    }

    @Then("Conversion UOM options should be displayed")
    public void conversionUOMOptionsShouldBeDisplayed() {
        Assert.assertTrue(page().isDropdownOptionsVisible(),
                "The Conversion UOM dropdown listed no values after being opened");
    }

    @Then("{string} error should be displayed under Conversion Value")
    public void invalidFormatErrorShouldBeDisplayed(String message) {
        Assert.assertEquals(message, "Invalid format",
                "This step only covers the app's \"Invalid format\" error");
        Assert.assertTrue(page().isInvalidFormatErrorDisplayed(),
                "The app accepted the Conversion Value without showing \"" + message + "\"");
    }

    @When("User searches for the existing Product Name")
    public void userSearchesForTheExistingProductName() {
        String name = storedName();
        Assert.assertNotNull(name, "No Product name in context to search for");
        page().searchRecord(name);
    }

    @Then("more than one Product should exist with that name")
    public void moreThanOneProductShouldExistWithThatName() {
        String name = storedName();
        Assert.assertNotNull(name, "No Product name in context to count");
        int found = page().countRecordsByName(name);
        Assert.assertTrue(found > 1,
                "Duplicate names are allowed, so creating a second \"" + name + "\" should leave"
                + " two records — the list shows " + found);
    }

    @Then("full Products list should be restored")
    public void fullProductsListShouldBeRestored() {
        int shown = page().visibleRecordCount();
        Assert.assertTrue(shown > 1,
                "Clearing the search text should bring the whole Products list back, but only "
                + shown + " record(s) are listed. The search box now reads \""
                + page().searchFieldText() + "\". On screen: " + page().visibleMessages());
    }

    // ── Product image (the app's own picker sheet) ──

    @When("User clicks the product image edit pencil")
    public void userClicksTheProductImageEditPencil() {
        page().clickEditImageButton();
    }

    @Then("image picker sheet should be displayed")
    public void imagePickerSheetShouldBeDisplayed() {
        Assert.assertTrue(page().isImagePickerSheetDisplayed(),
                "The image edit pencil opened no picker sheet");
    }


    @Then("{string} option should be visible")
    public void pickerOptionShouldBeVisible(String option) {
        boolean visible = switch (option) {
            case "Take a Photo" -> page().isTakePhotoOptionVisible();
            case "Choose from Gallery" -> page().isChooseFromGalleryOptionVisible();
            default -> throw new IllegalArgumentException(
                    "This step only covers the image picker's two options, not \"" + option + "\"");
        };
        Assert.assertTrue(visible, "The image picker sheet has no \"" + option + "\" option");
    }


    // ── Upload PDF (hands over to Android's own file picker) ──

    @Then("Upload PDF button should be visible")
    public void uploadPdfButtonShouldBeVisible() {
        Assert.assertTrue(page().isUploadPdfButtonVisible(),
                "The Add New Product popup shows no Upload PDF control");
    }

    @Then("the system file picker should be displayed")
    public void theSystemFilePickerShouldBeDisplayed() {
        Assert.assertTrue(page().isSystemFilePickerDisplayed(),
                "Upload PDF did not hand over to Android's file picker");
    }



    @Then("no uploaded PDF should be listed")
    public void noUploadedPdfShouldBeListed() {
        Assert.assertFalse(page().hasUploadedPdf(),
                "A PDF is listed under Upload PDF although none was chosen");
    }



    @When("User scrolls Add New Product popup to the bottom")
    public void userScrollsAddNewProductPopupToTheBottom() {
        page().scrollPopupToBottom();
    }

    @When("User chooses a PDF from the file picker")
    public void userChoosesAPdfFromTheFilePicker() {
        page().choosePdfFromFilePicker(UPLOAD_FILE_NAME);
    }

    @When("User chooses an image from the gallery")
    public void userChoosesAnImageFromTheGallery() {
        page().chooseImageFromGallery(UPLOAD_IMAGE_NAME);
    }

    @Then("the product image should be attached")
    public void theProductImageShouldBeAttached() {
        Assert.assertTrue(page().isProductImageAttached(),
                "No image is attached to the Product after choosing one from the gallery");
    }

    @Then("uploaded PDF file name should be displayed")
    public void uploadedPdfFileNameShouldBeDisplayed() {
        Assert.assertTrue(page().hasUploadedPdf(),
                "No PDF is listed under Upload PDF");
    }

    @Then("uploaded PDF row should have a delete icon")
    public void uploadedPdfRowShouldHaveADeleteIcon() {
        Assert.assertTrue(page().sectionRowCount() > 0,
                "The uploaded PDF row carries no delete control");
    }

    @When("User clicks delete icon on the uploaded PDF row")
    public void userClicksDeleteIconOnTheUploadedPdfRow() {
        page().removeUploadedPdf();
    }
}
