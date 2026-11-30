package StepDefinitions.configurations.reasons;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.reasons.ReasonCreatePage;
import pageObject.configurations.reasons.ReasonCreatePage.Dropdown;
import pageObject.configurations.reasons.ReasonUpdatePage;
import utilities.ScenarioContext;

import java.util.LinkedHashMap;
import java.util.Map;

import static StepDefinitions.configurations.reasons.ReasonCreateSteps.NAME;
import static StepDefinitions.configurations.reasons.ReasonCreateSteps.NOTED;
import static StepDefinitions.configurations.reasons.ReasonCreateSteps.PENDING;
import static StepDefinitions.configurations.reasons.ReasonCreateSteps.SAVED;
import static StepDefinitions.configurations.reasons.ReasonCreateSteps.SHARED;
import static StepDefinitions.configurations.reasons.ReasonCreateSteps.SHARED_VALUES;
import static StepDefinitions.configurations.reasons.ReasonCreateSteps.STOP;
import static StepDefinitions.configurations.reasons.ReasonCreateSteps.TIMEOUT;
import static StepDefinitions.configurations.reasons.ReasonCreateSteps.TYPES;
import static StepDefinitions.configurations.reasons.ReasonCreateSteps.GROUP;

public class ReasonUpdateSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private ReasonUpdatePage page;

    @SuppressWarnings("unused")
    public ReasonUpdateSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private ReasonUpdatePage page() {
        if (page == null) page = new ReasonUpdatePage(driver);
        return page;
    }

    @After
    public void dropTheSharedReasonAfterAFailure(Scenario scenario) {
        if (scenario.isFailed() && Boolean.TRUE.equals(context.get(SHARED))) SHARED_VALUES.clear();
    }

    // ═══════════════════════════════════════════════════════
    //  EDIT POPUP
    // ═══════════════════════════════════════════════════════

    @And("Reason Name field should be read-only")
    public void reasonNameFieldShouldBeReadOnly() {
        Assert.assertTrue(page().isReasonNameReadOnly(), "Reason Name can be changed");
    }

    @And("Reason Types should offer the + button and a remove button on every type")
    public void reasonTypesShouldOfferThePlusButtonAndARemoveButtonOnEveryType() {
        Assert.assertTrue(page().offersAddTypeButton(), "Edit Reason offers no + beside Reason Types");
        int shown = page().shownReasonTypes().size();
        Assert.assertTrue(shown > 0, "Edit Reason lists no Reason Type");
        Assert.assertEquals(page().typeRemoveButtonCount(), shown, "Remove buttons on the " + shown + " Reason Types shown");
    }

    @When("User taps on the Reason Name field")
    public void userTapsOnTheReasonNameField() {
        page().tapReasonNameField();
    }

    @Then("keyboard should NOT be displayed for Reason")
    public void keyboardShouldNotBeDisplayedForReason() {
        Assert.assertFalse(page().isKeyboardOpenWithin(2), "A keyboard opened for the read-only Reason Name");
    }

    @Then("Reason should be updated successfully")
    public void reasonShouldBeUpdatedSuccessfully() {
        Assert.assertTrue(page().waitForUpdateSuccess(30), "Reason was not updated — Edit Reason is still open or the list never returned");
        Map<String, String> updated = new LinkedHashMap<>(savedValues());
        updated.putAll(pendingValues());
        context.set(SAVED, updated);
        if (Boolean.TRUE.equals(context.get(SHARED))) {
            String id = SHARED_VALUES.get("id");
            SHARED_VALUES.clear();
            SHARED_VALUES.put("id", id);
            SHARED_VALUES.putAll(updated);
        }
    }

    // ═══════════════════════════════════════════════════════
    //  NOTED VALUES (View vs Edit)
    // ═══════════════════════════════════════════════════════

    @When("User notes the values in the Reason popup")
    public void userNotesTheValuesInTheReasonPopup() {
        Map<String, String> noted = new LinkedHashMap<>();
        noted.put(NAME, page().reasonName());
        noted.put(TYPES, ReasonCreatePage.typesText(page().pickedReasonTypes()));
        noted.put(GROUP, page().dropdownValue(Dropdown.GROUP));
        noted.put(TIMEOUT, page().isTimeoutOn() ? "on" : "off");
        noted.put(STOP, page().isTimeoutOn() ? page().stopTrigger() : "");
        context.set(NOTED, noted);
    }

    @And("^(Reason Name|Reason Group) field should show the noted (Reason Name|Reason Group)$")
    public void fieldShouldShowTheNoted(String field, String notedField) {
        Assert.assertEquals(field, notedField, "A step must compare a field with its own noted value");
        Assert.assertEquals(page().dropdownValue(Dropdown.of(field)), noted().get(field), field + " in View vs Edit");
    }

    @And("Reason Types field should show the noted Reason Types")
    public void reasonTypesFieldShouldShowTheNotedReasonTypes() {
        Assert.assertEquals(ReasonCreatePage.typesText(page().pickedReasonTypes()), noted().get(TYPES), "Reason Types in View vs Edit");
    }

    @And("Timeout should be the noted Timeout")
    public void timeoutShouldBeTheNotedTimeout() {
        Assert.assertEquals(page().isTimeoutOn() ? "on" : "off", noted().get(TIMEOUT), "Timeout in View vs Edit");
    }

    // ═══════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════

    @SuppressWarnings("unchecked")
    private Map<String, String> savedValues() {
        Object saved = context.get(SAVED);
        Assert.assertNotNull(saved, "No saved Reason is known in this scenario");
        return (Map<String, String>) saved;
    }

    @SuppressWarnings("unchecked")
    private Map<String, String> pendingValues() {
        Object pending = context.get(PENDING);
        Assert.assertNotNull(pending, "Edit Reason was never opened in this scenario");
        return (Map<String, String>) pending;
    }

    @SuppressWarnings("unchecked")
    private Map<String, String> noted() {
        Object noted = context.get(NOTED);
        Assert.assertNotNull(noted, "No values were noted in this scenario");
        return (Map<String, String>) noted;
    }
}
