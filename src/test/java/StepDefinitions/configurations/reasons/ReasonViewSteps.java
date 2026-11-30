package StepDefinitions.configurations.reasons;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.reasons.ReasonCreatePage.Dropdown;
import pageObject.configurations.reasons.ReasonViewPage;
import utilities.ScenarioContext;

import static StepDefinitions.configurations.reasons.ReasonCreateSteps.NAME;
import static StepDefinitions.configurations.reasons.ReasonCreateSteps.currentRowId;
import static StepDefinitions.configurations.reasons.ReasonCreateSteps.saved;

public class ReasonViewSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private ReasonViewPage page;

    @SuppressWarnings("unused")
    public ReasonViewSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private ReasonViewPage page() {
        if (page == null) page = new ReasonViewPage(driver);
        return page;
    }

    // ═══════════════════════════════════════════════════════
    //  READ-ONLY CHECKS
    // ═══════════════════════════════════════════════════════

    @And("Reason Name field should be read-only in View")
    public void reasonNameFieldShouldBeReadOnlyInView() {
        Assert.assertTrue(page().isViewPopupDisplayed(), "View Reason is not open");
        Assert.assertTrue(page().isReasonNameReadOnly(), "Reason Name can be changed in View");
    }

    @And("Reason Group dropdown should be read-only in View")
    public void reasonGroupDropdownShouldBeReadOnlyInView() {
        Assert.assertTrue(page().isViewPopupDisplayed(), "View Reason is not open");
        Assert.assertTrue(page().isDropdownReadOnly(Dropdown.GROUP), "Reason Group can be opened in View");
    }

    @And("Reason Types should offer no way to add or remove a type in View")
    public void reasonTypesShouldOfferNoWayToAddOrRemoveATypeInView() {
        Assert.assertTrue(page().isViewPopupDisplayed(), "View Reason is not open");
        Assert.assertFalse(page().canChangeReasonTypes(), "View Reason offers a + or a remove button on Reason Types");
    }

    @And("Stop Trigger field should be read-only in View")
    public void stopTriggerFieldShouldBeReadOnlyInView() {
        Assert.assertTrue(page().isStopTriggerReadOnly(), "The Stop Trigger can be changed in View");
    }

    @And("no Save or Submit button should be in the Reason popup")
    public void noSaveOrSubmitButtonShouldBeInTheReasonPopup() {
        Assert.assertFalse(page().hasFormButton(), "View Reason offers a Save or Submit button");
    }

    @When("User taps the Reason Group dropdown in View")
    public void userTapsTheReasonGroupDropdownInView() {
        page().tapDropdownWithoutExpectingMenu(Dropdown.GROUP);
    }

    @When("User taps a Reason Type in View")
    public void userTapsAReasonTypeInView() {
        page().tapFirstReasonType();
    }

    @Then("no Select Reason Types sheet should open in View")
    public void noSelectReasonTypesSheetShouldOpenInView() {
        Assert.assertFalse(page().waitForReasonTypesSheet(3), "Select Reason Types opened in View Reason");
    }

    @When("User taps the Timeout switch in View")
    public void userTapsTheTimeoutSwitchInView() {
        page().tapTimeoutSwitchInView();
    }

    @Then("no dropdown should open in View")
    public void noDropdownShouldOpenInView() {
        Assert.assertFalse(page().isMenuOpen(), "A dropdown opened in View Reason");
    }

    @When("User clicks Reason record multiple times quickly")
    public void userClicksReasonRecordMultipleTimesQuickly() {
        page().clickRecordTwiceQuickly(saved(context, NAME), currentRowId(context));
    }

    @Then("only one View Reason popup should open")
    public void onlyOneViewReasonPopupShouldOpen() {
        Assert.assertEquals(page().viewPopupCount(), 1, "View Reason popups open");
    }
}
