package StepDefinitions.configurations.spares;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.spares.SpareCreatePage.Field;
import pageObject.configurations.spares.SpareViewPage;
import utilities.ScenarioContext;

import static StepDefinitions.configurations.spares.SpareCreateSteps.currentRowId;
import static StepDefinitions.configurations.spares.SpareCreateSteps.saved;

public class SpareViewSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private SpareViewPage page;

    @SuppressWarnings("unused")
    public SpareViewSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private SpareViewPage page() {
        if (page == null) page = new SpareViewPage(driver);
        return page;
    }

    // ═══════════════════════════════════════════════════════
    //  READ-ONLY
    // ═══════════════════════════════════════════════════════

    @And("^(Spare Name|Spare Code|UOM|Current Stock|Description) field should be read-only in View$")
    public void fieldShouldBeReadOnlyInView(String field) {
        Assert.assertTrue(page().isViewPopupDisplayed(), "The View Spare popup is not open");
        Assert.assertTrue(page().isReadOnly(Field.of(field)), field + " is editable in the View popup");
    }

    @When("User taps on Spare Name field in View popup")
    public void userTapsOnSpareNameFieldInViewPopup() {
        page().tapField(Field.NAME);
    }

    @Then("keyboard should NOT be displayed for Spare")
    public void keyboardShouldNotBeDisplayedForSpare() {
        Assert.assertFalse(page().isKeyboardOpenWithin(3), "A keyboard opened on the read-only View popup");
    }

    @When("User taps on UOM in View popup")
    public void userTapsOnUomInViewPopup() {
        page().tapField(Field.UOM);
    }

    @Then("the UOM dropdown should NOT open in View")
    public void theUomDropdownShouldNotOpenInView() {
        Assert.assertTrue(page().isViewPopupDisplayed(), "The View Spare popup closed after tapping UOM");
        Assert.assertFalse(page().isUomDropdownOpen(), "Tapping UOM in the View popup opened the UOM dropdown");
    }

    @And("no Save or Submit button should be in the Spare popup")
    public void noSaveOrSubmitButtonShouldBeInTheSparePopup() {
        Assert.assertTrue(page().isViewPopupDisplayed(), "The View Spare popup is not open");
        Assert.assertFalse(page().value(Field.NAME).isEmpty(), "The View popup has not loaded its values yet");
        Assert.assertFalse(page().isFormButtonPresent(), "The View popup offers a Save or Submit button");
    }

    // ═══════════════════════════════════════════════════════
    //  RAPID TAPS
    // ═══════════════════════════════════════════════════════

    @When("User clicks Spare record multiple times quickly")
    public void userClicksSpareRecordMultipleTimesQuickly() {
        page().doubleTapRecord(saved(context, Field.NAME), currentRowId(context));
    }

    @Then("only one View Spare popup should open")
    public void onlyOneViewSparePopupShouldOpen() {
        Assert.assertTrue(page().isViewPopupDisplayed(), "View Spare popup not displayed");
        Assert.assertEquals(page().getViewPopupCount(), 1, "View Spare popups open");
    }
}
