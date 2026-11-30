package StepDefinitions.configurations.products;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.products.ProductCreatePage;
import utilities.ScenarioContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Step Definitions — what the Add New Product FORM does with each field: default state,
 * mandatory marker, retention, edge values, and what the saved record reads back as.
 *
 * Every assertion compares against a value the scenario recorded when it typed it. Reading a
 * field and comparing it to itself is how "the field kept my input" passes on a field that
 * kept nothing.
 */
public class ProductFieldSteps {

    private static final String PREVIOUS_UOM = "PREVIOUS_PRODUCT_UOM";
    private static final String MISSING_NAME = "MISSING_PRODUCT_NAME";

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private ProductCreatePage productPage;

    @SuppressWarnings("unused")
    public ProductFieldSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private ProductCreatePage page() {
        if (productPage == null) productPage = new ProductCreatePage(driver);
        return productPage;
    }

    private String recorded(String key) {
        String value = context.getString(key);
        Assert.assertNotNull(value,
                "The scenario never recorded " + key + ", so there is nothing to compare against");
        return value;
    }

    private void typeCode(String code) {
        context.set(ScenarioContext.TYPED_CODE, code);
        page().enterProductCode(code);
    }

    private void typeConversion(String value) {
        context.set(ScenarioContext.TYPED_CONVERSION, value);
        page().enterConversionValue(value);
    }

    private void typeDescription(String text) {
        context.set(ScenarioContext.TYPED_DESCRIPTION, text);
        page().enterDescription(text);
    }

    // ═══════════════════════════════════════════════════════
    //  DEFAULT STATE OF A FRESHLY OPENED POPUP
    // ═══════════════════════════════════════════════════════

    @And("Product Name field should be empty by default")
    public void productNameFieldShouldBeEmptyByDefault() {
        Assert.assertEquals(page().fieldValue(page().productNameLocator(), "Product Name"), "",
                "Product Name is not empty on a freshly opened Add New Product popup");
    }

    @And("Product Code field should be empty by default")
    public void productCodeFieldShouldBeEmptyByDefault() {
        Assert.assertEquals(page().fieldValue(page().productCodeLocator(), "Product Code"), "",
                "Product Code is not empty on a freshly opened Add New Product popup");
    }

    @And("Description field should be empty by default")
    public void descriptionFieldShouldBeEmptyByDefault() {
        Assert.assertEquals(page().fieldValue(page().descriptionLocator(), "Description"), "",
                "Description is not empty on a freshly opened Add New Product popup");
    }

    @And("Conversion Value field should be empty by default")
    public void conversionValueFieldShouldBeEmptyByDefault() {
        Assert.assertEquals(page().fieldValue(page().conversionValueLocator(), "Conversion Value"), "",
                "Conversion Value is not empty on a freshly opened Add New Product popup");
    }

    @And("Product Group should be empty by default")
    public void productGroupShouldBeEmptyByDefault() {
        Assert.assertEquals(page().dropdownValue(page().productGroupLocator(), "Product Group"), "",
                "Product Group already carries a value on a freshly opened popup");
    }

    @And("Product UOM should default to {string}")
    public void productUomShouldDefaultTo(String expected) {
        Assert.assertEquals(page().dropdownValue(page().productUomLocator(), "Product UOM"), expected,
                "Product UOM does not default to the expected unit");
    }

    @And("Conversion UOM should default to {string}")
    public void conversionUomShouldDefaultTo(String expected) {
        Assert.assertEquals(page().dropdownValue(page().conversionUomLocator(), "Conversion UOM"), expected,
                "Conversion UOM does not default to the expected unit");
    }

    // ═══════════════════════════════════════════════════════
    //  MANDATORY MARKERS — an asterisk on the field's caption
    // ═══════════════════════════════════════════════════════

    @And("Product Name field should be marked mandatory")
    public void productNameFieldShouldBeMarkedMandatory() {
        Assert.assertTrue(page().isFieldMandatory(page().productNameLocator(), "Product Name"),
                "Product Name carries no mandatory marker: "
                + page().fieldLabel(page().productNameLocator(), "Product Name"));
    }

    @And("Conversion Value field should be marked mandatory")
    public void conversionValueFieldShouldBeMarkedMandatory() {
        Assert.assertTrue(page().isFieldMandatory(page().conversionValueLocator(), "Conversion Value"),
                "Conversion Value carries no mandatory marker: "
                + page().fieldLabel(page().conversionValueLocator(), "Conversion Value"));
    }

    @And("Product UOM dropdown should be marked mandatory")
    public void productUomDropdownShouldBeMarkedMandatory() {
        Assert.assertTrue(page().isFieldMandatory(page().productUomLocator(), "Product UOM"),
                "Product UOM carries no mandatory marker: "
                + page().fieldLabel(page().productUomLocator(), "Product UOM"));
    }

    @And("Conversion UOM dropdown should be marked mandatory")
    public void conversionUomDropdownShouldBeMarkedMandatory() {
        Assert.assertTrue(page().isFieldMandatory(page().conversionUomLocator(), "Conversion UOM"),
                "Conversion UOM carries no mandatory marker: "
                + page().fieldLabel(page().conversionUomLocator(), "Conversion UOM"));
    }

    @And("Product Code field should not be marked mandatory")
    public void productCodeFieldShouldNotBeMarkedMandatory() {
        Assert.assertFalse(page().isFieldMandatory(page().productCodeLocator(), "Product Code"),
                "Product Code is marked mandatory, although a Product can be created without it");
    }

    @And("Description field should not be marked mandatory")
    public void descriptionFieldShouldNotBeMarkedMandatory() {
        Assert.assertFalse(page().isFieldMandatory(page().descriptionLocator(), "Description"),
                "Description is marked mandatory, although a Product can be created without it");
    }

    @And("Product Group dropdown should not be marked mandatory")
    public void productGroupDropdownShouldNotBeMarkedMandatory() {
        Assert.assertFalse(page().isFieldMandatory(page().productGroupLocator(), "Product Group"),
                "Product Group is marked mandatory, although a Product can be created without it");
    }

    // ═══════════════════════════════════════════════════════
    //  RETENTION — the field keeps exactly what went into it
    // ═══════════════════════════════════════════════════════

    @Then("Product Name field should retain the entered value")
    public void productNameFieldShouldRetainTheEnteredValue() {
        Assert.assertEquals(page().fieldValue(page().productNameLocator(), "Product Name"),
                recorded(ScenarioContext.PRODUCT_NAME),
                "Product Name does not hold what was typed into it");
    }

    @Then("Product Code field should retain the entered value")
    public void productCodeFieldShouldRetainTheEnteredValue() {
        Assert.assertEquals(page().fieldValue(page().productCodeLocator(), "Product Code"),
                recorded(ScenarioContext.TYPED_CODE),
                "Product Code does not hold what was typed into it");
    }

    @Then("Description field should retain the entered value")
    public void descriptionFieldShouldRetainTheEnteredValue() {
        Assert.assertEquals(page().fieldValue(page().descriptionLocator(), "Description"),
                recorded(ScenarioContext.TYPED_DESCRIPTION),
                "Description does not hold what was typed into it");
    }

    /**
     * Conversion Value, compared as a number where both sides are numbers.
     *
     * The app normalises what it keeps — "2.50" is shown back as "2.5" — so a string comparison
     * would report a loss on a field that kept the value perfectly.
     */
    @Then("Conversion Value field should retain the entered value")
    public void conversionValueFieldShouldRetainTheEnteredValue() {
        String shown  = page().fieldValue(page().conversionValueLocator(), "Conversion Value");
        String wanted = recorded(ScenarioContext.TYPED_CONVERSION);
        if (isNumber(shown) && isNumber(wanted)) {
            Assert.assertEquals(Double.parseDouble(shown), Double.parseDouble(wanted), 0.0,
                    "Conversion Value holds a different number than the one typed");
        } else {
            Assert.assertEquals(shown, wanted,
                    "Conversion Value does not hold what was typed into it");
        }
    }

    private boolean isNumber(String value) {
        return value != null && value.matches("-?\\d+(\\.\\d+)?");
    }

    @Then("Product Group field should retain the selected option")
    public void productGroupFieldShouldRetainTheSelectedOption() {
        Assert.assertEquals(page().dropdownValue(page().productGroupLocator(), "Product Group"),
                recorded(ScenarioContext.PICKED_GROUP),
                "Product Group does not show the option that was chosen");
    }

    @Then("Product UOM field should retain the selected option")
    public void productUomFieldShouldRetainTheSelectedOption() {
        Assert.assertEquals(page().dropdownValue(page().productUomLocator(), "Product UOM"),
                recorded(ScenarioContext.PICKED_UOM),
                "Product UOM does not show the option that was chosen");
    }

    @Then("Conversion UOM field should retain the selected option")
    public void conversionUomFieldShouldRetainTheSelectedOption() {
        Assert.assertEquals(page().dropdownValue(page().conversionUomLocator(), "Conversion UOM"),
                recorded(ScenarioContext.PICKED_CONV_UOM),
                "Conversion UOM does not show the option that was chosen");
    }

    // ═══════════════════════════════════════════════════════
    //  EDGE VALUES
    // ═══════════════════════════════════════════════════════

    @When("User enters single character Product Name")
    public void userEntersSingleCharacterProductName() {
        String name = "P";
        context.set(ScenarioContext.PRODUCT_NAME, name);
        page().enterProductName(name);
    }

    @When("User enters numeric Product Name")
    public void userEntersNumericProductName() {
        String name = String.valueOf(System.currentTimeMillis() % 1000000L);
        context.set(ScenarioContext.PRODUCT_NAME, name);
        page().enterProductName(name);
    }

    @When("User enters maximum length Product Code")
    public void userEntersMaximumLengthProductCode() {
        typeCode("PRD" + "C".repeat(47));
    }

    @When("User enters special characters in Product Code field")
    public void userEntersSpecialCharactersInProductCodeField() {
        typeCode("@#$%&*-_PRD");
    }

    @When("User enters only spaces in Product Code field")
    public void userEntersOnlySpacesInProductCodeField() {
        typeCode("   ");
    }

    @When("User enters existing Product Code")
    public void userEntersExistingProductCode() {
        page().enterProductCode(recorded(ScenarioContext.TYPED_CODE));
    }

    @When("User enters zero Conversion Value")
    public void userEntersZeroConversionValue() {
        typeConversion("0");
    }

    @When("User enters decimal Conversion Value")
    public void userEntersDecimalConversionValue() {
        typeConversion("12.75");
    }

    /**
     * The largest Conversion Value the app accepts.
     *
     * It refuses more than four digits before the decimal point, in its own words: "Maximum 4
     * digits allowed before decimal". Six digits were being used here, so the Product was never
     * created and the scenario blamed the save.
     */
    @When("User enters maximum length Conversion Value")
    public void userEntersMaximumLengthConversionValue() {
        typeConversion("9999");
    }

    @When("User enters a Conversion Value with too many digits")
    public void userEntersAConversionValueWithTooManyDigits() {
        typeConversion("99999");
    }

    @Then("the digit limit error should be displayed for Conversion Value")
    public void theDigitLimitErrorShouldBeDisplayedForConversionValue() {
        Assert.assertTrue(page().isTextVisible("Maximum 4 digits allowed before decimal"),
                "The app did not refuse a five-digit Conversion Value with its digit-limit"
                + " message. On screen: " + page().visibleMessages());
    }

    @When("User enters only spaces in Conversion Value field")
    public void userEntersOnlySpacesInConversionValueField() {
        typeConversion("   ");
    }

    @When("User enters special characters in Description field")
    public void userEntersSpecialCharactersInDescriptionField() {
        typeDescription("@#$%&*() description");
    }

    @When("User enters only spaces in Description field")
    public void userEntersOnlySpacesInDescriptionField() {
        typeDescription("   ");
    }

    // ═══════════════════════════════════════════════════════
    //  FOCUS, KEYBOARD, OVERLAYS
    // ═══════════════════════════════════════════════════════

    @When("User taps Conversion Value field")
    public void userTapsConversionValueField() {
        page().tapConversionValueField();
        Assert.assertTrue(page().isKeyboardShowing(),
                "Tapping Conversion Value opened no keyboard, so there is none to inspect");
    }

    /**
     * A field that takes a number must not offer letters.
     *
     * The keyboard is its own window, but its keys are in the accessibility tree, so what it is
     * offering can be read rather than assumed.
     */
    @Then("Conversion Value field should show numeric keyboard only")
    public void conversionValueFieldShouldShowNumericKeyboardOnly() {
        List<String> keys = page().keyboardKeys();
        Assert.assertFalse(keys.isEmpty(),
                "No keyboard keys are readable, so the kind of keyboard cannot be checked");
        List<String> letters = new ArrayList<>();
        for (String key : keys) {
            if (key.length() == 1 && Character.isLetter(key.charAt(0))) {
                letters.add(key);
            }
        }
        Assert.assertTrue(letters.isEmpty(),
                "Conversion Value opened a text keyboard — it offers the letter keys " + letters
                + ", which is how non-numeric input reaches a field that only takes numbers");
    }

    @When("User dismisses the keyboard")
    public void userDismissesTheKeyboard() {
        page().dismissKeyboard();
        Assert.assertFalse(page().isKeyboardShowing(),
                "The keyboard is still up after being dismissed");
    }

    @When("User dismisses the open dropdown")
    public void userDismissesTheOpenDropdown() {
        page().dismissOpenDropdown();
    }

    @When("User dismisses the Raw Material bottom sheet")
    public void userDismissesTheRawMaterialBottomSheet() {
        page().dismissBottomSheet();
        Assert.assertTrue(page().isAddPopupDisplayed(),
                "Dismissing the Raw Material sheet did not leave the Add New Product popup on screen");
    }

    @When("User dismisses the Machine bottom sheet")
    public void userDismissesTheMachineBottomSheet() {
        page().dismissBottomSheet();
        Assert.assertTrue(page().isAddPopupDisplayed(),
                "Dismissing the Machine sheet did not leave the Add New Product popup on screen");
    }

    @When("User selects one raw material")
    public void userSelectsOneRawMaterial() {
        context.set(ScenarioContext.SELECTED_ITEM_NAMES, page().selectRawMaterialsInSheet(1));
    }

    @When("User selects one machine")
    public void userSelectsOneMachine() {
        context.set(ScenarioContext.SELECTED_ITEM_NAMES, page().selectMachinesInSheet(1));
    }

    @When("User selects a different Product UOM from dropdown")
    public void userSelectsADifferentProductUomFromDropdown() {
        context.set(PREVIOUS_UOM, recorded(ScenarioContext.PICKED_UOM));
        context.set(ScenarioContext.PICKED_UOM, page().selectDifferentProductUOM());
    }

    @Then("previously selected Product UOM should no longer be shown")
    public void previouslySelectedProductUomShouldNoLongerBeShown() {
        Assert.assertNotEquals(page().dropdownValue(page().productUomLocator(), "Product UOM"),
                recorded(PREVIOUS_UOM),
                "Product UOM still shows the option that was replaced");
    }

    // ═══════════════════════════════════════════════════════
    //  READ-BACK AFTER CREATION
    // ═══════════════════════════════════════════════════════

    @When("User opens the newly created Product record")
    public void userOpensTheNewlyCreatedProductRecord() {
        page().openRecord(recorded(ScenarioContext.PRODUCT_NAME));
    }

    @When("User searches for the newly created Product")
    public void userSearchesForTheNewlyCreatedProduct() {
        page().searchRecord(recorded(ScenarioContext.PRODUCT_NAME));
    }

    @And("Product Name should match created data")
    public void productNameShouldMatchCreatedData() {
        Assert.assertEquals(page().fieldValue(page().productNameLocator(), "Product Name"),
                recorded(ScenarioContext.PRODUCT_NAME),
                "The saved Product shows a different Product Name than the one created");
    }

    @And("Product Code should match created data")
    public void productCodeShouldMatchCreatedData() {
        Assert.assertEquals(page().fieldValue(page().productCodeLocator(), "Product Code"),
                recorded(ScenarioContext.TYPED_CODE),
                "The saved Product shows a different Product Code");
    }

    @And("Description should match created data")
    public void descriptionShouldMatchCreatedData() {
        Assert.assertEquals(page().fieldValue(page().descriptionLocator(), "Description"),
                recorded(ScenarioContext.TYPED_DESCRIPTION),
                "The saved Product shows a different Description");
    }

    @And("Conversion Value should match created data")
    public void conversionValueShouldMatchCreatedData() {
        String shown = page().fieldValue(page().conversionValueLocator(), "Conversion Value");
        Assert.assertEquals(Double.parseDouble(shown),
                Double.parseDouble(recorded(ScenarioContext.TYPED_CONVERSION)), 0.0,
                "The saved Product shows a different Conversion Value");
    }

    @And("Product UOM should match created data")
    public void productUomShouldMatchCreatedData() {
        Assert.assertEquals(page().dropdownValue(page().productUomLocator(), "Product UOM"),
                recorded(ScenarioContext.PICKED_UOM),
                "The saved Product shows a different Product UOM");
    }

    @And("Conversion UOM should match created data")
    public void conversionUomShouldMatchCreatedData() {
        Assert.assertEquals(page().dropdownValue(page().conversionUomLocator(), "Conversion UOM"),
                recorded(ScenarioContext.PICKED_CONV_UOM),
                "The saved Product shows a different Conversion UOM");
    }

    // ═══════════════════════════════════════════════════════
    //  OUTCOMES
    // ═══════════════════════════════════════════════════════

    @And("entered Product should not be created")
    public void enteredProductShouldNotBeCreated() {
        String name = recorded(ScenarioContext.PRODUCT_NAME);
        Assert.assertFalse(page().recordExists(name),
                "The popup was closed without saving, yet \"" + name + "\" is in the list");
    }

    @And("no raw materials should be added to product")
    public void noRawMaterialsShouldBeAddedToProduct() {
        Assert.assertEquals(page().rawMaterialRowCount(), 0,
                "The Raw Materials section carries rows although the sheet was dismissed");
    }

    @And("no machines should be added to product")
    public void noMachinesShouldBeAddedToProduct() {
        Assert.assertEquals(page().machineRowCount(), 0,
                "The Machine Subscription section carries rows although the sheet was dismissed");
    }

    @When("User searches for a Product name that does not exist")
    public void userSearchesForAProductNameThatDoesNotExist() {
        String missing = "NoSuchProduct" + System.currentTimeMillis();
        context.set(MISSING_NAME, missing);
        page().enterSearchText(missing);
    }

    @Then("no matching Product results should be displayed")
    public void noMatchingProductResultsShouldBeDisplayed() {
        Assert.assertEquals(page().visibleRecordCount(), 0,
                "Searching for a name no Product has still listed Products");
    }

    @Then("search field should be displayed")
    public void searchFieldShouldBeDisplayed() {
        Assert.assertTrue(page().isSearchFieldDisplayed(),
                "The search field is not open after the search icon was tapped");
    }

    @And("validation messages should be displayed below their fields")
    public void validationMessagesShouldBeDisplayedBelowTheirFields() {
        Assert.assertTrue(page().validationSitsBelow(page().productNameLocator(), "Product Name"),
                "The validation message is not painted below the Product Name field it belongs to");
    }
}
