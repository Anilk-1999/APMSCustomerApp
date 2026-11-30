package StepDefinitions.configurations.productgroups;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.productgroups.ProductGroupCreatePage.Field;
import pageObject.configurations.productgroups.ProductGroupViewPage;
import utilities.ScenarioContext;

import static StepDefinitions.configurations.productgroups.ProductGroupCreateSteps.currentRowId;
import static StepDefinitions.configurations.productgroups.ProductGroupCreateSteps.saved;

public class ProductGroupViewSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private ProductGroupViewPage  page;

    @SuppressWarnings("unused")
    public ProductGroupViewSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private ProductGroupViewPage page() {
        if (page == null) page = new ProductGroupViewPage(driver);
        return page;
    }

    // ═══════════════════════════════════════════════════════
    //  READ-ONLY
    // ═══════════════════════════════════════════════════════

    @And("^(Product Group Name|Product Group Code|Description) field should be read-only$")
    public void fieldShouldBeReadOnly(String field) {
        Assert.assertTrue(page().isViewPopupDisplayed(), "The View Product Group popup is not open");
        Assert.assertTrue(page().isReadOnly(Field.of(field)), field + " is editable in the View popup");
    }

    @When("User taps on Product Group Name field in View popup")
    public void userTapsOnProductGroupNameFieldInViewPopup() {
        page().tapField(Field.NAME);
    }

    @Then("keyboard should NOT be displayed for Product Group")
    public void keyboardShouldNotBeDisplayedForProductGroup() {
        Assert.assertFalse(page().isKeyboardShownWithin(3), "A keyboard opened on the read-only View popup");
    }

    @And("no Save or Submit button should be in the Product Group popup")
    public void noSaveOrSubmitButtonShouldBeInTheProductGroupPopup() {
        Assert.assertTrue(page().isViewPopupDisplayed(), "The View Product Group popup is not open");
        Assert.assertFalse(page().value(Field.NAME).isEmpty(), "The View popup has not loaded its values yet");
        Assert.assertFalse(page().isFormButtonPresent(), "The View popup offers a Save or Submit button");
    }

    // ═══════════════════════════════════════════════════════
    //  RAPID TAPS
    // ═══════════════════════════════════════════════════════

    @When("User clicks Product Group record multiple times quickly")
    public void userClicksProductGroupRecordMultipleTimesQuickly() {
        page().doubleTapRecord(saved(context, Field.NAME), currentRowId(context));
    }

    @Then("only one View Product Group popup should open")
    public void onlyOneViewProductGroupPopupShouldOpen() {
        Assert.assertTrue(page().isViewPopupDisplayed(), "View Product Group popup not displayed");
        Assert.assertEquals(page().getViewPopupCount(), 1, "View Product Group popups open");
    }
}
