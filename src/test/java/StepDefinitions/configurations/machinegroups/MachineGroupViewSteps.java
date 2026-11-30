package StepDefinitions.configurations.machinegroups;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.machinegroups.MachineGroupViewPage;
import utilities.ScenarioContext;

import static StepDefinitions.configurations.machinegroups.MachineGroupCreateSteps.currentName;

public class MachineGroupViewSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private MachineGroupViewPage  page;

    @SuppressWarnings("unused")
    public MachineGroupViewSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private MachineGroupViewPage page() {
        if (page == null) page = new MachineGroupViewPage(driver);
        return page;
    }

    // ═══════════════════════════════════════════════════════
    //  VIEW POPUP CONTENT
    // ═══════════════════════════════════════════════════════

    @And("the Machine Group popup should show {string}")
    public void theMachineGroupPopupShouldShow(String text) {
        Assert.assertTrue(page().isTextShown(text), "The popup does not show '" + text + "'");
    }

    // ═══════════════════════════════════════════════════════
    //  READ-ONLY
    // ═══════════════════════════════════════════════════════

    @And("Machine Group Name field should be non-editable")
    public void machineGroupNameFieldShouldBeNonEditable() {
        Assert.assertTrue(page().isViewPopupDisplayed(), "The View Machine Group popup is not open");
        Assert.assertTrue(page().isNameReadOnly(), "Machine Group Name is editable in the View popup");
    }

    @When("User taps on Machine Group Name field in View popup")
    public void userTapsOnMachineGroupNameFieldInViewPopup() {
        page().tapName();
    }

    @Then("keyboard should NOT be displayed for Machine Group")
    public void keyboardShouldNotBeDisplayedForMachineGroup() {
        Assert.assertFalse(page().isKeyboardShownWithin(3), "A keyboard opened on the read-only View popup");
    }

    @And("no Add Machines button should be in the Machine Group popup")
    public void noAddMachinesButtonShouldBeInTheMachineGroupPopup() {
        requireViewLoaded();
        Assert.assertFalse(page().isAddMachinesButtonPresent(), "The View popup offers the '+' Add Machines button");
    }

    @And("no machine should offer a remove button")
    public void noMachineShouldOfferARemoveButton() {
        requireViewLoaded();
        Assert.assertFalse(page().anyRemoveButton(), "A machine in the View popup offers a remove button");
    }

    @And("no Save or Submit button should be in the Machine Group popup")
    public void noSaveOrSubmitButtonShouldBeInTheMachineGroupPopup() {
        requireViewLoaded();
        Assert.assertFalse(page().isFormButtonPresent(), "The View popup offers a Save or Submit button");
    }

    // ═══════════════════════════════════════════════════════
    //  RAPID TAPS
    // ═══════════════════════════════════════════════════════

    @When("User clicks Machine Group record multiple times quickly")
    public void userClicksMachineGroupRecordMultipleTimesQuickly() {
        page().doubleTapRecordByName(currentName(context));
    }

    @Then("only one View Machine Group popup should open")
    public void onlyOneViewMachineGroupPopupShouldOpen() {
        Assert.assertTrue(page().isViewPopupDisplayed(), "View Machine Group popup not displayed");
        Assert.assertEquals(page().getViewPopupCount(), 1, "View Machine Group popups open");
    }

    // ═══════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════

    private void requireViewLoaded() {
        Assert.assertTrue(page().isViewPopupDisplayed(), "The View Machine Group popup is not open");
        Assert.assertFalse(page().waitForPopupMachineNames(n -> !n.isEmpty(), 10).isEmpty(),
                "The View popup lists no machines, so it has not finished loading");
    }
}
