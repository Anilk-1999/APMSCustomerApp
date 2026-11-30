package StepDefinitions.configurations.reasongroups;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.reasongroups.ReasonGroupPage.ReasonGroupRow;
import pageObject.configurations.reasongroups.ReasonGroupViewPage;
import pageObject.configurations.reasongroups.ReasonGroupViewPage.Field;
import utilities.ScenarioContext;

import static StepDefinitions.configurations.reasongroups.ReasonGroupListSteps.noted;

public class ReasonGroupViewSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private ReasonGroupViewPage page;

    @SuppressWarnings("unused")
    public ReasonGroupViewSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private ReasonGroupViewPage page() {
        if (page == null) page = new ReasonGroupViewPage(driver);
        return page;
    }

    private static Field field(String which) {
        return which.equals("name") ? Field.NAME : Field.DESCRIPTION;
    }

    // ═══════════════════════════════════════════════════════
    //  VALUES
    // ═══════════════════════════════════════════════════════

    @And("Reason Group ID in the popup should match the noted row")
    public void reasonGroupIdShouldMatchTheNotedRow() {
        Assert.assertEquals(page().popupGroupId(), noted(context).id(), "Reason Group ID in View");
    }

    @And("^Reason Group (name|description) in the popup should match the noted row$")
    public void valueShouldMatchTheNotedRow(String which) {
        ReasonGroupRow row = noted(context);
        String expected = which.equals("name") ? row.name() : row.description();
        Assert.assertEquals(page().waitForValue(field(which), expected), expected, "Reason Group " + which + " in View");
    }

    @And("^Reason Group (name|description) field should show the hint \"([^\"]*)\"$")
    public void fieldShouldShowTheHint(String which, String hint) {
        Assert.assertEquals(page().hint(field(which)), hint, "Hint of the Reason Group " + which + " field");
    }

    @And("the View Reason Group popup should show {string}")
    public void theViewPopupShouldShow(String label) {
        Assert.assertTrue(page().isLabelShown(label), "View Reason Group does not show '" + label + "'");
    }

    @And("the View Reason Group popup should show a creation date and time")
    public void theViewPopupShouldShowACreationDateAndTime() {
        Assert.assertTrue(page().isCreationDateShown(), "View Reason Group shows no date and time in the form dd-MM-yyyy HH:mm");
    }

    // ═══════════════════════════════════════════════════════
    //  READ-ONLY
    // ═══════════════════════════════════════════════════════

    @And("^Reason Group (name|description) field should be read-only$")
    public void fieldShouldBeReadOnly(String which) {
        Assert.assertTrue(page().isReadOnly(field(which)), "The Reason Group " + which + " can be edited in View");
    }

    @And("no Save or Submit button should be in the View Reason Group popup")
    public void noSaveOrSubmitButton() {
        Assert.assertFalse(page().hasFormButton(), "View Reason Group offers a Save or Submit button");
    }

    @When("User taps on the Reason Group name field")
    public void userTapsOnTheNameField() {
        page().tapField(Field.NAME);
    }

    @Then("keyboard should NOT be displayed for Reason Group")
    public void keyboardShouldNotBeDisplayed() {
        Assert.assertFalse(page().isKeyboardOpenWithin(2), "A keyboard opened for the read-only Reason Group name");
    }

    // ═══════════════════════════════════════════════════════
    //  CLOSE
    // ═══════════════════════════════════════════════════════

    @When("User closes the View Reason Group popup")
    public void userClosesTheViewPopup() {
        page().closeViewPopup();
    }

    @Then("View Reason Group popup should be closed")
    public void viewPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForViewPopupClosed(10), "View Reason Group is still open");
    }
}
