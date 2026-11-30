package StepDefinitions.insights.machines;

import hooks.AppHooks;
import io.cucumber.java.After;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.insights.machines.ProductionPlanMachineControlPlanPage;
import utilities.ScenarioContext;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Step Definitions — setting the machine's Control Plan (checks, events, Mandate Entry) before a production plan is
 * created, and putting every changed switch back after the scenario. Covers: ProductionPlanControlPlan.feature
 * (@machinecp scenarios).
 */
public class ProductionPlanMachineControlPlanSteps {

    private static final String RECORD = "PP_MACHINE_CP_RECORD";
    private static final Pattern EVENTS = Pattern.compile("^(\\d+) of (\\d+) events(?: . (\\d+) mandatory)?.*");

    private final ScenarioContext context;
    private ProductionPlanMachineControlPlanPage machine;

    @SuppressWarnings("unused")
    public ProductionPlanMachineControlPlanSteps(AppHooks hooks, ScenarioContext context) {
        this.context = context;
    }

    private ProductionPlanMachineControlPlanPage page() {
        if (machine == null || !machine.isOn(AppHooks.getDriver())) machine = new ProductionPlanMachineControlPlanPage(AppHooks.getDriver());
        return machine;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Boolean> record() {
        if (!context.contains(RECORD)) context.set(RECORD, new LinkedHashMap<String, Boolean>());
        return (Map<String, Boolean>) context.get(RECORD);
    }

    private static List<String> checks(String list) {
        return Arrays.stream(list.split(",")).map(String::trim).toList();
    }

    private int[] events(String check) {
        String summary = page().machineSummary(check);
        Matcher m = EVENTS.matcher(summary);
        Assert.assertTrue(m.matches(), "The machine's Control Plan should show an event count such as \"3 of 5 events\" under \"" + check + "\", but it reads \"" + summary + "\"");
        return new int[] {Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), m.group(3) == null ? 0 : Integer.parseInt(m.group(3))};
    }

    // ═══════════════════════════════════════════════════════
    //  CHECKS
    // ═══════════════════════════════════════════════════════

    @When("User opens the machine's Control Plan")
    public void userOpensTheMachinesControlPlan() {
        page().returnToMachineView();
        page().openMachineControlPlan();
    }

    @When("User switches every check on in the machine's Control Plan")
    public void userSwitchesEveryCheckOnInTheMachinesControlPlan() {
        for (String check : page().checks()) page().setMachineSwitch(check, true, record());
    }

    @When("User switches every check off in the machine's Control Plan")
    public void userSwitchesEveryCheckOffInTheMachinesControlPlan() {
        for (String check : page().checks()) page().setMachineSwitch(check, false, record());
    }

    @When("User leaves only {string} on in the machine's Control Plan")
    public void userLeavesOnlyOnInTheMachinesControlPlan(String list) {
        List<String> on = checks(list);
        for (String check : page().checks()) page().setMachineSwitch(check, on.contains(check), record());
    }

    @When("User switches {string} off in the machine's Control Plan")
    public void userSwitchesOffInTheMachinesControlPlan(String checkRaw) {
        page().setMachineSwitch(hmi.HmiRunData.resolve(checkRaw), false, record());
    }

    @Then("{string} should be on in the machine's Control Plan")
    public void shouldBeOnInTheMachinesControlPlan(String checkRaw) {
        String check = hmi.HmiRunData.resolve(checkRaw);
        Assert.assertTrue(page().machineSwitchOn(check), "Machine's Control Plan: \"" + check + "\" should be switched on");
    }

    @Then("{string} should be off in the machine's Control Plan")
    public void shouldBeOffInTheMachinesControlPlan(String checkRaw) {
        String check = hmi.HmiRunData.resolve(checkRaw);
        Assert.assertFalse(page().machineSwitchOn(check), "Machine's Control Plan: \"" + check + "\" should be switched off");
    }

    @Then("only {string} should be on in the machine's Control Plan")
    public void onlyShouldBeOnInTheMachinesControlPlan(String list) {
        List<String> on = checks(list);
        for (String check : page().checks()) {
            Assert.assertEquals(page().machineSwitchOn(check), on.contains(check), "Machine's Control Plan: is the check \"" + check + "\" switched on? (only " + on + " should be on)");
        }
    }

    @Then("every check should be on in the machine's Control Plan")
    public void everyCheckShouldBeOnInTheMachinesControlPlan() {
        for (String check : page().checks()) {
            Assert.assertTrue(page().machineSwitchOn(check), "Every check of the machine's Control Plan should be switched on, but \"" + check + "\" is off");
        }
    }

    @Then("every check should be off in the machine's Control Plan")
    public void everyCheckShouldBeOffInTheMachinesControlPlan() {
        for (String check : page().checks()) {
            Assert.assertFalse(page().machineSwitchOn(check), "Every check of the machine's Control Plan should be switched off, but \"" + check + "\" is on");
        }
    }

    // ═══════════════════════════════════════════════════════
    //  EVENTS AND MANDATE ENTRY
    // ═══════════════════════════════════════════════════════

    @When("User switches every event of {string} on without Mandate Entry")
    public void userSwitchesEveryEventOfOnWithoutMandateEntry(String check) {
        page().openEvents(check);
        page().setAllEvents(check, true, false, record());
        page().closeEvents();
    }

    @When("User switches every event of {string} on with Mandate Entry")
    public void userSwitchesEveryEventOfOnWithMandateEntry(String check) {
        page().openEvents(check);
        page().setAllEvents(check, true, true, record());
        page().closeEvents();
    }

    @When("User switches every event of {string} off")
    public void userSwitchesEveryEventOfOff(String check) {
        page().openEvents(check);
        page().setAllEvents(check, false, null, record());
        page().closeEvents();
    }

    @Then("every event of {string} should be on with none mandatory")
    public void everyEventOfShouldBeOnWithNoneMandatory(String check) {
        int[] e = events(check);
        Assert.assertTrue(e[1] > 0 && e[0] == e[1], "Every event of \"" + check + "\" in the machine's Control Plan should be on, but its summary reads " + e[0] + " of " + e[1] + " events on");
        Assert.assertEquals(e[2], 0, "Machine's Control Plan: mandatory events of \"" + check + "\" (Mandate Entry left off, so none)");
    }

    @Then("every event of {string} should be on and mandatory")
    public void everyEventOfShouldBeOnAndMandatory(String check) {
        int[] e = events(check);
        Assert.assertTrue(e[1] > 0 && e[0] == e[1], "Every event of \"" + check + "\" in the machine's Control Plan should be on, but its summary reads " + e[0] + " of " + e[1] + " events on");
        Assert.assertEquals(e[2], e[1], "Machine's Control Plan: mandatory events of \"" + check + "\" (Mandate Entry on, so all " + e[1] + ")");
    }

    @Then("every event of {string} should be off")
    public void everyEventOfShouldBeOff(String check) {
        int[] e = events(check);
        Assert.assertTrue(e[1] > 0, "The machine's Control Plan should list events under \"" + check + "\", but its summary reads 0 events");
        Assert.assertEquals(e[0], 0, "Machine's Control Plan: events of \"" + check + "\" still on after every event was switched off (none expected)");
    }

    /** An approval's "Evidence Required" switch, in its Edit popup (opened and closed with Done here). */
    @When("User switches the evidence of {string} {word} in the machine's Control Plan")
    public void userSwitchesTheEvidenceOfInTheMachinesControlPlan(String check, String state) {
        Assert.assertTrue(state.equals("on") || state.equals("off"), "Test setup problem: evidence \"" + state + "\", expected on or off");
        page().openEvents(check);
        page().setEvidence(check, state.equals("on"), record());
        page().closeEvents();
    }

    @Then("{string} should ask for evidence in the machine's Control Plan")
    public void shouldAskForEvidenceInTheMachinesControlPlan(String check) {
        String summary = page().machineSummary(check);
        Assert.assertTrue(summary.contains("With evidence"), "Machine's Control Plan: \"" + check + "\" should ask for evidence, its summary reads \"" + summary + "\"");
    }

    @Then("{string} should ask for no evidence in the machine's Control Plan")
    public void shouldAskForNoEvidenceInTheMachinesControlPlan(String check) {
        String summary = page().machineSummary(check);
        Assert.assertFalse(summary.contains("With evidence"), "Machine's Control Plan: \"" + check + "\" should ask for no evidence, its summary reads \"" + summary + "\"");
    }

    // When the machine already had the wanted setting nothing was switched, and the app offers no Save; the back arrow
    // then has to leave without a Confirmation Alert, which proves nothing was left unsaved.
    @When("User saves the machine's Control Plan")
    public void userSavesTheMachinesControlPlan() {
        if (record().isEmpty()) {
            System.out.println("[ProductionPlanMachineControlPlanSteps] the machine's Control Plan already had this setting - nothing to save");
            page().leaveMachineControlPlan();
            return;
        }
        page().save();
    }

    // ═══════════════════════════════════════════════════════
    //  PUT THE MACHINE BACK
    // ═══════════════════════════════════════════════════════

    @After(value = "@machinecp", order = 20004)
    public void putTheMachineControlPlanBack() {
        if (!context.contains(RECORD) || record().isEmpty()) return;
        System.out.println("[ProductionPlanMachineControlPlanSteps] restoring the machine's Control Plan: " + record().keySet());
        page().restore(record());
    }
}
