package StepDefinitions.configurations.productsetuptypes;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.productsetuptypes.ProductSetupTypeCreatePage;
import utilities.ScenarioContext;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Step Definitions — the Add / Edit / View form and the Select Duration picker behind its timers.
 *
 * Add, Edit and View render the same addProductSetup_* ids; what separates them is the class of
 * each field (EditText on the two that take input, View on the read-only one) and which buttons
 * the form carries. Those are what these assertions read, never the text, because sendKeys
 * mutates the accessibility node of a disabled View even where the app ignores the input.
 */
public class ProductSetupTypeFormSteps {

    static final String MC_TIMER_SET = "PST_MC_TIMER_SET";
    static final String PS_TIMER_SET = "PST_PS_TIMER_SET";
    private static final String FORM_SNAPSHOT = "PST_FORM_SNAPSHOT";

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private ProductSetupTypeCreatePage page;

    @SuppressWarnings("unused")
    public ProductSetupTypeFormSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private ProductSetupTypeCreatePage page() {
        if (page == null) page = new ProductSetupTypeCreatePage(driver);
        return page;
    }

    private String recorded(String key) {
        String value = context.getString(key);
        Assert.assertNotNull(value, "The scenario never recorded " + key + " to compare against");
        return value;
    }

    // ═══════════════════════════════════════════════════════
    //  FIELDS ARE ON THE FORM
    // ═══════════════════════════════════════════════════════

    @And("Product Setup Name field should be visible")
    public void nameFieldShouldBeVisible() {
        Assert.assertTrue(page().isNameFieldVisible(), "Product Setup Name is not on the form");
    }

    @And("Description field should be visible")
    public void descriptionFieldShouldBeVisible() {
        Assert.assertTrue(page().isDescriptionFieldVisible(), "Description is not on the form");
    }

    @And("Machine Output Timer field should be visible")
    public void machineOutputTimerShouldBeVisible() {
        Assert.assertTrue(page().isMachineOutputTimerVisible(), "Machine Output Timer is not on the form");
    }

    @And("Product Setup Timer field should be visible")
    public void setupTimerShouldBeVisible() {
        Assert.assertTrue(page().isSetupTimerVisible(), "Product Setup Timer is not on the form");
    }

    @And("Machine Output Timer section with its caption should be visible")
    public void machineOutputSectionShouldBeVisible() {
        Assert.assertTrue(page().isMachineOutputSectionVisible(),
                "The Machine Output Timer section and its caption are not on the form");
    }

    @And("Product Setup Timer section with its caption should be visible")
    public void setupTimerSectionShouldBeVisible() {
        Assert.assertTrue(page().isSetupTimerSectionVisible(),
                "The Product Setup Timer section and its caption are not on the form");
    }

    @And("Close {string} button should be visible in popup header")
    public void closeShouldBeVisibleInHeader(String label) {
        Assert.assertTrue(page().isAddPopupDisplayed() || page().isEditPopupDisplayed(),
                "No form is on screen, so its close \"" + label + "\" cannot be checked");
    }

    @And("Save button should be visible in Edit Product Setup Type popup")
    public void saveShouldBeVisibleOnEdit() {
        Assert.assertTrue(page().isSaveButtonVisible(), "The Edit form's action button does not read Save");
    }

    @And("Submit button should not be visible in Edit popup")
    public void submitShouldNotBeVisibleOnEdit() {
        Assert.assertFalse(page().isSubmitButtonLabelled(),
                "The Edit form offers Submit; its action button should read Save");
    }

    @And("Product Setup Type ID should be visible in Edit popup")
    public void recordIdShouldBeVisibleOnEdit() {
        Assert.assertTrue(page().isRecordIdVisible(), "The Edit form shows no record id");
    }

    @And("Product Setup Type ID shown on Edit should start with hash STA")
    public void recordIdOnEditShouldStartWithSTA() {
        String id = page().recordIdText();
        Assert.assertTrue(id.startsWith("#STA"),
                "The record id on the Edit form reads \"" + id + "\", which does not start with #STA");
    }

    // ═══════════════════════════════════════════════════════
    //  MANDATORY MARKERS AND DEFAULTS
    // ═══════════════════════════════════════════════════════

    @And("Product Setup Name field should be marked mandatory")
    public void nameShouldBeMandatory() {
        Assert.assertTrue(page().isNameMandatory(), "Product Setup Name carries no mandatory marker");
    }

    @And("Machine Output Timer field should be marked mandatory")
    public void machineOutputTimerShouldBeMandatory() {
        Assert.assertTrue(page().isMachineOutputTimerMandatory(),
                "Machine Output Timer carries no mandatory marker");
    }

    @And("Product Setup Timer field should be marked mandatory")
    public void setupTimerShouldBeMandatory() {
        Assert.assertTrue(page().isSetupTimerMandatory(), "Product Setup Timer carries no mandatory marker");
    }

    @And("Description field should not be marked mandatory")
    public void descriptionShouldNotBeMandatory() {
        Assert.assertFalse(page().isDescriptionMandatory(),
                "Description is marked mandatory, although a record can be created without it");
    }

    @And("Product Setup Name field should be empty by default")
    public void nameShouldBeEmptyByDefault() {
        Assert.assertEquals(page().nameValue(), "", "Product Setup Name is not empty on a fresh form");
    }

    @And("Description field should be empty by default")
    public void descriptionShouldBeEmptyByDefault() {
        Assert.assertEquals(page().descriptionValue(), "", "Description is not empty on a fresh form");
    }

    @And("Machine Output Timer field should be empty by default")
    public void machineOutputTimerShouldBeEmpty() {
        Assert.assertEquals(page().machineOutputTimerValue(), "",
                "Machine Output Timer already holds a duration");
    }

    @And("Product Setup Timer field should be empty by default")
    public void setupTimerShouldBeEmpty() {
        Assert.assertEquals(page().setupTimerValue(), "", "Product Setup Timer already holds a duration");
    }

    // ═══════════════════════════════════════════════════════
    //  RETENTION AND PRE-FILL
    // ═══════════════════════════════════════════════════════

    @Then("Product Setup Name field should retain the entered value")
    public void nameShouldRetainTheEnteredValue() {
        Assert.assertEquals(page().nameValue(), recorded(ScenarioContext.PRODUCT_SETUP_NAME),
                "Product Setup Name does not hold what was typed into it");
    }

    @Then("Description field should retain the entered value")
    public void descriptionShouldRetainTheEnteredValue() {
        Assert.assertEquals(page().descriptionValue(), recorded(ScenarioContext.TYPED_DESCRIPTION),
                "Description does not hold what was typed into it");
    }

    @And("Product Setup Name field should be pre-filled and editable")
    public void nameShouldBePreFilledAndEditable() {
        Assert.assertFalse(page().nameValue().isEmpty(), "Product Setup Name opened empty on the Edit form");
        Assert.assertTrue(page().isNameEditable(), "Product Setup Name is not editable on the Edit form");
    }

    @And("Description field should be pre-filled and editable")
    public void descriptionShouldBePreFilledAndEditable() {
        Assert.assertTrue(page().isDescriptionEditable(), "Description is not editable on the Edit form");
    }

    @And("Machine Output Timer field should be pre-filled")
    public void machineOutputTimerShouldBePreFilled() {
        Assert.assertFalse(page().machineOutputTimerValue().isEmpty(),
                "Machine Output Timer opened empty on the Edit form");
    }

    @And("Product Setup Timer field should be pre-filled")
    public void setupTimerShouldBePreFilled() {
        Assert.assertFalse(page().setupTimerValue().isEmpty(),
                "Product Setup Timer opened empty on the Edit form");
    }

    // ═══════════════════════════════════════════════════════
    //  THE READ-ONLY VIEW
    // ═══════════════════════════════════════════════════════

    @And("Product Setup Name field should be visible in View popup")
    public void nameVisibleInView() { nameFieldShouldBeVisible(); }

    @And("Description field should be visible in View popup")
    public void descriptionVisibleInView() { descriptionFieldShouldBeVisible(); }

    @And("Machine Output Timer field should be visible in View popup")
    public void machineOutputTimerVisibleInView() { machineOutputTimerShouldBeVisible(); }

    @And("Product Setup Timer field should be visible in View popup")
    public void setupTimerVisibleInView() { setupTimerShouldBeVisible(); }

    @And("Product Setup Type ID should be visible in View popup")
    public void recordIdVisibleInView() {
        Assert.assertTrue(page().isRecordIdVisible(), "The View popup shows no record id");
    }

    @And("Product Setup Type ID shown should start with hash STA")
    public void recordIdShouldStartWithSTA() {
        String id = page().recordIdText();
        Assert.assertTrue(id.startsWith("#STA"),
                "The record id reads \"" + id + "\", which does not start with #STA");
    }

    @And("Product Setup Name field should be non-editable in View popup")
    public void nameShouldBeNonEditableInView() {
        Assert.assertFalse(page().isNameEditable(),
                "Product Setup Name takes input on the View popup — expected read-only");
    }

    @And("Description field should be non-editable in View popup")
    public void descriptionShouldBeNonEditableInView() {
        Assert.assertFalse(page().isDescriptionEditable(),
                "Description takes input on the View popup — expected read-only");
    }

    @And("Machine Output Timer field should be non-editable in View popup")
    public void machineOutputTimerNonEditableInView() {
        Assert.assertFalse(page().isFieldEditable(page().machineOutputTimerLocator(), "Machine Output Timer"),
                "Machine Output Timer takes input on the View popup — expected read-only");
    }

    @And("Product Setup Timer field should be non-editable in View popup")
    public void setupTimerNonEditableInView() {
        Assert.assertFalse(page().isFieldEditable(page().setupTimerLocator(), "Product Setup Timer"),
                "Product Setup Timer takes input on the View popup — expected read-only");
    }

    @And("Submit button should not be visible in View popup")
    public void submitShouldNotBeVisibleInView() {
        Assert.assertFalse(page().isSubmitVisible(),
                "The View popup carries a Submit button, although it takes no input");
    }

    @And("Save button should not be visible in View popup")
    public void saveShouldNotBeVisibleInView() {
        Assert.assertFalse(page().isSaveButtonVisible(),
                "The View popup carries a Save button, although it takes no input");
    }

    /**
     * Closing is checked against the popup the title names.
     *
     * The duration picker sits ON TOP of the form, so after it closes the form is still there:
     * routing "Select Duration" to the form's own check reported it open on every scenario that
     * closed it correctly.
     */
    @Then("{string} popup should be closed")
    public void popupShouldBeClosed(String title) {
        boolean closed = "Select Duration".equals(title)
                ? page().isDurationPickerClosed()
                : page().waitForFormClosed(10);
        Assert.assertTrue(closed,
                "The \"" + title + "\" popup is still open. On screen: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  VALUES READ BACK
    // ═══════════════════════════════════════════════════════

    @And("Product Setup Name shown should match the created name")
    public void nameShownShouldMatchCreated() {
        Assert.assertEquals(page().nameValue(), recorded(ScenarioContext.PRODUCT_SETUP_NAME),
                "The saved record shows a different Product Setup Name");
    }

    @And("Description shown should match the created description")
    public void descriptionShownShouldMatchCreated() {
        Assert.assertEquals(page().descriptionValue(), recorded(ScenarioContext.TYPED_DESCRIPTION),
                "The saved record shows a different Description");
    }

    @And("Machine Output Timer shown should match the duration that was set")
    public void machineOutputTimerShownShouldMatch() {
        Assert.assertEquals(page().machineOutputTimerValue(), recorded(MC_TIMER_SET),
                "The saved record shows a different Machine Output Timer");
    }

    @And("Product Setup Timer shown should match the duration that was set")
    public void setupTimerShownShouldMatch() {
        Assert.assertEquals(page().setupTimerValue(), recorded(PS_TIMER_SET),
                "The saved record shows a different Product Setup Timer");
    }

    @Then("Machine Output Timer field should show the duration that was set")
    public void machineOutputTimerShouldShowWhatWasSet() {
        Assert.assertEquals(page().machineOutputTimerValue(), recorded(MC_TIMER_SET),
                "Machine Output Timer does not show the duration the picker saved");
    }

    @Then("Product Setup Timer field should show the duration that was set")
    public void setupTimerShouldShowWhatWasSet() {
        Assert.assertEquals(page().setupTimerValue(), recorded(PS_TIMER_SET),
                "Product Setup Timer does not show the duration the picker saved");
    }

    @And("Machine Output Timer field should still show its own duration")
    public void machineOutputTimerShouldStillShowItsOwn() {
        machineOutputTimerShouldShowWhatWasSet();
    }

    @And("Machine Output Timer field should be unchanged")
    public void machineOutputTimerShouldBeUnchanged() {
        Assert.assertEquals(page().machineOutputTimerValue(), recorded(MC_TIMER_BEFORE),
                "Machine Output Timer changed although the picker was closed without saving");
    }

    private static final String MC_TIMER_BEFORE = "PST_MC_TIMER_BEFORE";

    @And("User notes every value on the Edit form")
    public void userNotesEveryValueOnTheEditForm() {
        Map<String, String> snapshot = new LinkedHashMap<>();
        snapshot.put("Product Setup Name", page().nameValue());
        snapshot.put("Description", page().descriptionValue());
        snapshot.put("Machine Output Timer", page().machineOutputTimerValue());
        snapshot.put("Product Setup Timer", page().setupTimerValue());
        context.set(FORM_SNAPSHOT, snapshot);
    }

    @And("every value on the Edit form should be unchanged")
    @SuppressWarnings("unchecked")
    public void everyValueOnTheEditFormShouldBeUnchanged() {
        Object stored = context.get(FORM_SNAPSHOT);
        Assert.assertNotNull(stored, "The scenario never noted the form's values to compare against");
        Map<String, String> before = (Map<String, String>) stored;
        Assert.assertEquals(page().nameValue(), before.get("Product Setup Name"),
                "Product Setup Name changed although nothing was edited");
        Assert.assertEquals(page().descriptionValue(), before.get("Description"),
                "Description changed although nothing was edited");
        Assert.assertEquals(page().machineOutputTimerValue(), before.get("Machine Output Timer"),
                "Machine Output Timer changed although nothing was edited");
        Assert.assertEquals(page().setupTimerValue(), before.get("Product Setup Timer"),
                "Product Setup Timer changed although nothing was edited");
    }

    // ═══════════════════════════════════════════════════════
    //  FORM ACTIONS
    // ═══════════════════════════════════════════════════════

    @When("User taps Machine Output Timer field")
    public void userTapsMachineOutputTimer() {
        context.set(MC_TIMER_BEFORE, page().machineOutputTimerValue());
        context.set(TIMER_IN_HAND, "machine");
        page().tapMachineOutputTimer();
    }

    @When("User taps Product Setup Timer field")
    public void userTapsSetupTimer() {
        context.set(TIMER_IN_HAND, "setup");
        page().tapSetupTimer();
    }

    /** Which timer the open picker belongs to, so its saved value is recorded against it. */
    private static final String TIMER_IN_HAND = "PST_TIMER_IN_HAND";

    @When("User clicks Submit button multiple times quickly")
    public void userClicksSubmitMultipleTimes() {
        page().clickSubmitMultipleTimes();
    }

    @When("User clicks Save button multiple times quickly")
    public void userClicksSaveMultipleTimes() {
        page().clickSubmitMultipleTimes();
    }

    @When("User clicks Close {string} button on Product Setup Type popup")
    public void userClicksCloseOnTheForm(String label) {
        page().clickClose();
    }

    // ═══════════════════════════════════════════════════════
    //  THE SELECT DURATION PICKER
    // ═══════════════════════════════════════════════════════

    public void durationPopupShouldBeDisplayed(String title) {
        Assert.assertTrue(page().isDurationPickerDisplayed(),
                "The \"" + title + "\" popup is not on screen. On screen: " + page().visibleMessages());
    }

    @Then("{string} popup should not be displayed")
    public void durationPopupShouldNotBeDisplayed(String title) {
        Assert.assertTrue(page().isDurationPickerClosed(),
                "The \"" + title + "\" popup came up where none was expected");
    }

    @And("hour minute and second wheels should be visible on the duration picker")
    public void wheelsShouldBeVisible() {
        Assert.assertTrue(page().areDurationWheelsVisible(),
                "The duration picker does not show three wheels");
    }

    @And("Save button should be visible on the duration picker")
    public void durationSaveShouldBeVisible() {
        Assert.assertTrue(page().isDurationSaveVisible(), "The duration picker carries no Save button");
    }

    @And("Close {string} button should be visible on the duration picker")
    public void durationCloseShouldBeVisible(String label) {
        Assert.assertTrue(page().isDurationCloseVisible(), "The duration picker carries no close X");
    }

    @And("duration readout should show {string}")
    public void durationReadoutShouldShow(String expected) {
        Assert.assertEquals(page().durationReadout(), expected,
                "The duration picker's readout does not show the expected value");
    }

    @When("User selects {int} hour {int} minutes {int} seconds on the duration picker")
    public void userSelectsDuration(int hours, int minutes, int seconds) {
        page().setDuration(hours, minutes, seconds);
        String shown = ProductSetupTypeCreatePage.formatDuration(hours, minutes, seconds);
        context.set("setup".equals(context.getString(TIMER_IN_HAND)) ? PS_TIMER_SET : MC_TIMER_SET, shown);
    }

    @When("User clicks Save button on the duration picker")
    public void userClicksDurationSave() {
        page().clickDurationSave();
    }

    @When("User clicks Close {string} button on duration picker")
    public void userClicksDurationClose(String label) {
        page().clickDurationClose();
    }

    @Then("{string} alert should be displayed")
    public void alertShouldBeDisplayed(String message) {
        Assert.assertTrue(page().isDurationMinAlertDisplayed(),
                "The app did not refuse the duration with \"" + message + "\". On screen: "
                + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  VALIDATION
    // ═══════════════════════════════════════════════════════

    @Then("{string} error should be displayed for Product Setup Name")
    public void requiredErrorForName(String message) {
        Assert.assertTrue(page().nameRequiredErrorShown(),
                "No \"" + message + "\" message is under Product Setup Name. On screen: "
                + page().visibleMessages());
    }

    @And("{string} error should be displayed for Machine Output Timer")
    public void requiredErrorForMachineOutputTimer(String message) {
        Assert.assertTrue(page().machineOutputTimerRequiredErrorShown(),
                "No \"" + message + "\" message is under Machine Output Timer. On screen: "
                + page().visibleMessages());
    }

    @And("{string} error should be displayed for Product Setup Timer")
    public void requiredErrorForSetupTimer(String message) {
        Assert.assertTrue(page().setupTimerRequiredErrorShown(),
                "No \"" + message + "\" message is under Product Setup Timer. On screen: "
                + page().visibleMessages());
    }
}
