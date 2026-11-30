package StepDefinitions.configurations.products;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.products.ProductViewPage;
import utilities.ScenarioContext;

import java.util.List;
import java.util.Map;

/**
 * Step Definitions — Product VIEW flow (ProductView.feature).
 *
 * The View popup takes no input: fields are disabled Views, dropdowns are Buttons with
 * clickable=false, section rows carry no delete icon and no "+", and the only action is
 * Duplicate. The rest of its steps come from the Creation and Update glue.
 */
public class ProductViewSteps {

    /** Context key: every value the Product was created with, for the data-accuracy scenario. */
    private static final String PRODUCT_FIELD_VALUES = "PRODUCT_FIELD_VALUES";

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private ProductViewPage productPage;

    @SuppressWarnings("unused")
    public ProductViewSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private ProductViewPage page() {
        if (productPage == null) productPage = new ProductViewPage(driver);
        return productPage;
    }

    private String storedName() {
        return context.getString(ScenarioContext.PRODUCT_NAME);
    }

    // ═══════════════════════════════════════════════════════
    //  OPEN / CLOSE THE VIEW POPUP
    // ═══════════════════════════════════════════════════════

    @When("User clicks on the Product record")
    public void userClicksOnTheProductRecord() {
        String name = storedName();
        Assert.assertNotNull(name, "Product name not in context for record click");
        page().clickRecordByName(name);
    }

    @Then("{string} popup should be closed")
    public void popupShouldBeClosed(String name) {
        Assert.assertTrue(page().waitForViewPopupClosed(10), "\"" + name + "\" popup did not close");
    }

    @When("User scrolls View Product popup to the bottom")
    public void userScrollsViewProductPopupToTheBottom() {
        page().scrollPopupToBottom();
    }

    @When("User clicks Duplicate button in View Product popup")
    public void userClicksDuplicateButtonInViewProductPopup() {
        page().clickDuplicateButton();
    }

    // ═══════════════════════════════════════════════════════
    //  FIELD VISIBILITY
    // ═══════════════════════════════════════════════════════

    @And("Raw Materials section should be visible")
    public void rawMaterialsSectionShouldBeVisible() {
        Assert.assertTrue(page().isRawMaterialsSectionVisible(),
                "Raw Materials section not visible in View Product popup");
    }

    @And("Machine Subscription section should be visible")
    public void machineSubscriptionSectionShouldBeVisible() {
        Assert.assertTrue(page().isMachineSubscriptionSectionVisible(),
                "Machine Subscription section not visible in View Product popup");
    }

    // ═══════════════════════════════════════════════════════
    //  READ-ONLY — NOTHING ON THIS SCREEN CAN BE CHANGED
    // ═══════════════════════════════════════════════════════

    @Then("Product Name field should not be editable")
    public void productNameFieldShouldNotBeEditable() {
        Assert.assertTrue(page().isProductNameFieldNonEditable(),
                "Product Name field is editable in View popup — expected read-only");
    }

    @Then("Product Code field should not be editable")
    public void productCodeFieldShouldNotBeEditable() {
        Assert.assertTrue(page().isProductCodeFieldNonEditable(),
                "Product Code field is editable in View popup — expected read-only");
    }

    @Then("Description field should not be editable")
    public void descriptionFieldShouldNotBeEditable() {
        Assert.assertTrue(page().isDescriptionFieldNonEditable(),
                "Description field is editable in View popup — expected read-only");
    }

    @Then("Conversion Value field should not be editable")
    public void conversionValueFieldShouldNotBeEditable() {
        Assert.assertTrue(page().isConversionValueFieldNonEditable(),
                "Conversion Value field is editable in View popup — expected read-only");
    }

    @Then("Product Group field should not be editable")
    public void productGroupFieldShouldNotBeEditable() {
        Assert.assertTrue(page().isProductGroupFieldNonEditable(),
                "Product Group dropdown is clickable in View popup — expected read-only");
    }

    @Then("Product UOM field should not be editable")
    public void productUOMFieldShouldNotBeEditable() {
        Assert.assertTrue(page().isProductUOMFieldNonEditable(),
                "Product UOM dropdown is clickable in View popup — expected read-only");
    }

    @Then("Conversion UOM field should not be editable")
    public void conversionUOMFieldShouldNotBeEditable() {
        Assert.assertTrue(page().isConversionUOMFieldNonEditable(),
                "Conversion UOM dropdown is clickable in View popup — expected read-only");
    }

    // ═══════════════════════════════════════════════════════
    //  BUTTONS THE READ-ONLY SCREEN MUST NOT CARRY
    // ═══════════════════════════════════════════════════════

    @Then("Save button should not be visible")
    public void saveButtonShouldNotBeVisible() {
        Assert.assertFalse(page().isSaveButtonVisible(),
                "Save button is visible in View popup — it should NOT be");
    }

    @Then("Submit button should not be visible")
    public void submitButtonShouldNotBeVisible() {
        Assert.assertFalse(page().isSubmitButtonVisible(),
                "Submit button is visible in View popup — it should NOT be");
    }

    @Then("Product image edit pencil should not be visible")
    public void productImageEditPencilShouldNotBeVisible() {
        Assert.assertFalse(page().isEditImageButtonVisible(),
                "The avatar's edit pencil is visible in View popup — it should NOT be");
    }

    @And("Duplicate button should be visible")
    public void duplicateButtonShouldBeVisible() {
        Assert.assertTrue(page().isDuplicateButtonVisible(),
                "Duplicate button not visible in View Product popup");
    }

    @Then("no Confirmation Alert should appear")
    public void noConfirmationAlertShouldAppear() {
        Assert.assertTrue(page().isConfirmationAlertAbsent(),
                "Unexpected Confirmation Alert appeared when closing the View popup");
    }

    // ═══════════════════════════════════════════════════════
    //  SECTIONS — LISTED, WITH NO WAY TO ADD OR REMOVE
    // ═══════════════════════════════════════════════════════

    @And("Raw Materials rows should be listed in View Product popup")
    public void rawMaterialsRowsShouldBeListedInViewProductPopup() {
        List<String> rows = page().rawMaterialRowNames();
        Assert.assertFalse(rows.isEmpty(),
                "The Product was created with a Raw Material, but the View popup lists none");
    }

    @And("Raw Materials section should have no {string} button")
    public void rawMaterialsSectionShouldHaveNoButton(String button) {
        Assert.assertFalse(page().hasSectionAddButton("Raw Materials"),
                "Raw Materials still offers its \"" + button + "\" button on the read-only View screen");
    }

    @And("Machine Subscription section should have no {string} button")
    public void machineSubscriptionSectionShouldHaveNoButton(String button) {
        Assert.assertFalse(page().hasSectionAddButton("Machine Subscription"),
                "Machine Subscription still offers its \"" + button + "\" button on the read-only View screen");
    }

    @And("no section row should have a delete icon")
    public void noSectionRowShouldHaveADeleteIcon() {
        int deletable = page().deletableSectionRowCount();
        Assert.assertEquals(deletable, 0,
                "The View popup lists " + deletable + " row(s) that are still clickable — on this "
                + "screen a clickable row is one carrying a delete icon");
    }

    // ═══════════════════════════════════════════════════════
    //  DATA ACCURACY
    // ═══════════════════════════════════════════════════════

    @And("User has already created a Product with all fields filled")
    public void userHasAlreadyCreatedAProductWithAllFieldsFilled() {
        Map<String, String> entered = page().createProductWithEveryField();
        context.set(ScenarioContext.PRODUCT_NAME, entered.get("Product Name"));
        context.set(PRODUCT_FIELD_VALUES, entered);
    }

    /** What the Product was given at creation, by the label a failure should name the field with. */
    @SuppressWarnings("unchecked")
    private Map<String, String> enteredValues() {
        Object stored = context.get(PRODUCT_FIELD_VALUES);
        Assert.assertNotNull(stored,
                "No created Product values in context — the scenario must create the Product with"
                + " all fields filled before it can check them");
        return (Map<String, String>) stored;
    }

    private String expected(String field) {
        String value = enteredValues().get(field);
        Assert.assertNotNull(value, "No " + field + " was recorded when the Product was created");
        return value;
    }

    private void assertShown(String field, String shown) {
        Assert.assertEquals(shown, expected(field),
                "View Product shows a different " + field + " than the one the Product was created with");
    }

    @And("Product Name shown should match the created Product Name")
    public void productNameShownShouldMatchTheCreatedProductName() {
        String expected = storedName();
        Assert.assertNotNull(expected, "No stored Product name to verify against");
        Assert.assertEquals(page().productNameShownValue(), expected,
                "View popup shows a different Product Name than the one that was created");
    }

    @And("Product Code shown should match the created Product Code")
    public void productCodeShownShouldMatchTheCreatedProductCode() {
        assertShown("Product Code", page().productCodeShownValue());
    }

    @And("Description shown should match the created Description")
    public void descriptionShownShouldMatchTheCreatedDescription() {
        assertShown("Description", page().descriptionShownValue());
    }

    @And("Product Group shown should match the selected Product Group")
    public void productGroupShownShouldMatchTheSelectedProductGroup() {
        assertShown("Product Group", page().productGroupShownValue());
    }

    @And("Product UOM shown should match the selected Product UOM")
    public void productUOMShownShouldMatchTheSelectedProductUOM() {
        assertShown("Product UOM", page().productUomShownValue());
    }

    @And("Conversion UOM shown should match the selected Conversion UOM")
    public void conversionUOMShownShouldMatchTheSelectedConversionUOM() {
        assertShown("Conversion UOM", page().conversionUomShownValue());
    }

    /**
     * Conversion Value, compared as a number.
     *
     * The app normalises what it stores — "2.50" is shown back as "2.5" — so comparing the two
     * strings would fail on a value the app kept perfectly.
     */
    @And("Conversion Value shown should match the created Conversion Value")
    public void conversionValueShownShouldMatchTheCreatedConversionValue() {
        String shown = page().conversionValueShownValue();
        String wanted = expected("Conversion Value");
        Assert.assertFalse(shown.isEmpty(), "Conversion Value is blank in the View popup");
        Assert.assertEquals(Double.parseDouble(shown), Double.parseDouble(wanted), 0.0,
                "View Product shows Conversion Value \"" + shown + "\", created with \"" + wanted + "\"");
    }

    @And("subscribed Raw Material should be listed in View Product popup")
    public void subscribedRawMaterialShouldBeListedInViewProductPopup() {
        String wanted = expected("Raw Material");
        List<String> rows = page().rawMaterialRowNames();
        Assert.assertTrue(rows.contains(wanted),
                "Raw Materials lists " + rows + " in the View popup — \"" + wanted + "\" is not there");
    }

    @And("subscribed Machine should be listed in View Product popup")
    public void subscribedMachineShouldBeListedInViewProductPopup() {
        String wanted = expected("Machine");
        List<String> rows = page().machineRowNames();
        Assert.assertTrue(rows.contains(wanted),
                "Machine Subscription lists " + rows + " in the View popup — \"" + wanted + "\" is not there");
    }

    @And("Product ID should start with hash PSA prefix")
    public void productIdShouldStartWithHashPSAPrefix() {
        String idText = page().getProductIdText();
        Assert.assertTrue(idText != null && idText.startsWith("#PSA"),
                "Product ID does not start with '#PSA' prefix. Actual: " + idText);
    }
}
