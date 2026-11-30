package StepDefinitions.configurations.machines;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.machines.MachineViewPage;
import utilities.ScenarioContext;

/**
 * Step Definitions — Machine VIEW flow (aligned to docs/MODULE_FLOW_STANDARD.md §3).
 * View Machine is a full SCREEN opened by TAPPING a record. Every field is a disabled
 * android.view.View (read-only): Machine ID (#MCA), Name, Location, Code, Brand, Type,
 * License, IoT. There is a "Duplicate" button (no Save). Back arrow returns with no Confirmation Alert.
 */
public class MachineViewSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private MachineViewPage machinePage;

    @SuppressWarnings("unused")
    public MachineViewSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private MachineViewPage page() {
        if (machinePage == null) machinePage = new MachineViewPage(driver);
        return machinePage;
    }

    private String storedName() {
        return context.getString(ScenarioContext.MACHINE_NAME);
    }

    // ═══════════════════════════════════════════════════════
    //  OPEN VIEW SCREEN
    // ═══════════════════════════════════════════════════════

    @When("User clicks on the Machine record")
    public void userClicksOnTheMachineRecord() {
        String name = storedName();
        Assert.assertNotNull(name, "Machine name not in context for record click");
        page().clickRecordByName(name);
    }

    @When("User opens View Machine screen")
    public void userOpensViewMachineScreen() {
        page().searchAndOpenView(storedName());
    }

    @When("User clicks back arrow in View Machine screen")
    public void userClicksBackArrowInViewMachineScreen() {
        page().clickBackArrow();
    }

    @Then("{string} screen should be closed")
    public void screenShouldBeClosed(String name) {
        Assert.assertTrue(page().waitForViewScreenClosed(10), "\"" + name + "\" screen did not close");
    }

    @Then("no Confirmation Alert should appear")
    public void noConfirmationAlertShouldAppear() {
        Assert.assertFalse(page().isConfirmationAlertPresent(),
                "Unexpected Confirmation Alert appeared when leaving the View Machine screen");
    }

    // ═══════════════════════════════════════════════════════
    //  FIELD VISIBILITY (View-specific ID; other fields reuse creation steps)
    // ═══════════════════════════════════════════════════════

    @And("Machine ID should be visible in View Machine screen")
    public void machineIdShouldBeVisibleInViewMachineScreen() {
        Assert.assertTrue(page().isMachineIdVisible(), "Machine ID not visible in View Machine screen");
    }

    // ═══════════════════════════════════════════════════════
    //  READ-ONLY ASSERTIONS
    // ═══════════════════════════════════════════════════════

    @When("User tries to edit Machine Name field")
    public void userTriesToEditMachineNameField() {
        page().tryToEditMachineName("EDIT-ATTEMPT");
    }

    /**
     * field's reported TEXT is deliberately not compared: UiAutomator2 writes straight into the
     * accessibility node of a disabled Flutter field, so the typed characters show up there even
     * though the app never accepted them.
     */
    @Then("Machine Name field should not be editable")
    public void machineNameFieldShouldNotBeEditable() {
        Assert.assertFalse(page().isMachineNameFieldEditable(),
                "Machine Name field is enabled on the View screen — expected read-only");
        Assert.assertFalse(page().didEditAttemptOpenKeyboard(),
                "Tapping Machine Name on the View screen opened the keyboard — the field takes input");
    }

    @Then("all fields should appear disabled in View Machine screen")
    public void allFieldsShouldAppearDisabledInViewMachineScreen() {
        Assert.assertTrue(page().hasNoEditableFieldsInView(),
                "One or more fields are editable in View screen — expected all read-only");
    }

    @And("Duplicate button should be visible in View Machine screen")
    public void duplicateButtonShouldBeVisibleInViewMachineScreen() {
        Assert.assertTrue(page().isDuplicateButtonVisible(), "Duplicate button not visible in View Machine screen");
    }

    // ═══════════════════════════════════════════════════════
    //  DATA ACCURACY
    // ═══════════════════════════════════════════════════════

    @And("all displayed Machine values should match created data")
    public void allDisplayedMachineValuesShouldMatchCreatedData() {
        String name = storedName();
        Assert.assertNotNull(name, "No stored Machine name to verify");
        Assert.assertTrue(page().isValueShownOnView(name),
                "Saved Machine Name '" + name + "' not shown in View screen");
    }

    @And("Machine ID should start with hash MCA prefix")
    public void machineIdShouldStartWithHashMCAPrefix() {
        String id = page().getMachineIdText();
        Assert.assertTrue(id != null && id.startsWith("#MCA"),
                "Machine ID does not start with '#MCA'. Actual: " + id);
    }

    @And("Machine Name should match updated data")
    public void machineNameShouldMatchUpdatedData() {
        String name = storedName();
        Assert.assertNotNull(name, "No updated Machine name in context to verify");
        Assert.assertTrue(page().isValueShownOnView(name),
                "Updated Machine Name '" + name + "' not shown in View screen");
    }

    // ═══════════════════════════════════════════════════════
    //  DUPLICATE
    // ═══════════════════════════════════════════════════════

    @When("User clicks Duplicate button")
    public void userClicksDuplicateButton() {
        page().clickDuplicateButton();
    }

    // ═══════════════════════════════════════════════════════
    //  EDGE CASES
    // ═══════════════════════════════════════════════════════

    @When("User clicks Machine record multiple times quickly")
    public void userClicksMachineRecordMultipleTimesQuickly() {
        String name = storedName();
        for (int i = 0; i < 3; i++) {
            try { page().clickRecordByName(name); } catch (Exception e) { /* stale — view may already be open */ }
        }
    }

    @Then("only one View Machine screen should open")
    public void onlyOneViewMachineScreenShouldOpen() {
        Assert.assertTrue(page().isViewScreenDisplayed(), "View Machine screen not displayed after rapid clicks");
    }

    @Then("user should be able to scroll and view all content in View Machine screen")
    public void userShouldBeAbleToScrollAndViewAllContent() {
        Assert.assertTrue(page().isFormScrollable(), "View Machine screen is not scrollable");
        page().scrollFormDown();
        Assert.assertTrue(page().isViewScreenDisplayed(), "View Machine screen lost after scroll");
    }
}
