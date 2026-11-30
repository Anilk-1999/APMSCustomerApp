package StepDefinitions.configurations.machines;

import hooks.AppHooks;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.machines.MachineControlPlanPage;

import java.util.List;
import java.util.Map;

/** Steps for the Control Plan screen of the Production machine form (QA build 1.0.22). */
public class MachineControlPlanSteps {

    private static final String NOTED_SUMMARIES = "CONTROL_PLAN_SUMMARIES";

    private MachineControlPlanPage controlPlan;
    private final utilities.ScenarioContext context;

    public MachineControlPlanSteps(AppHooks hooks, utilities.ScenarioContext context) { this.context = context; }

    private String createdMachine() {
        String name = context.getString(utilities.ScenarioContext.MACHINE_NAME);
        Assert.assertNotNull(name, "Test setup problem, not an app defect: no machine was created earlier in this scenario");
        return name;
    }

    // ── mandatory events and the noted summaries ─────────────────────────────

    @When("User makes event {string} mandatory in the {string} editor")
    public void userMakesEventMandatory(String event, String card) { page().makeMandatory(card, event); }

    @When("User notes every Control Plan card summary")
    public void userNotesEveryControlPlanCardSummary() { context.set(NOTED_SUMMARIES, page().allSummaries()); }

    /**
     * Each card the Control Plan screen lists (found on the screen, so a card the app adds is covered): its editor opens,
     * turned off it says "Turn on <card> to edit it" (approvals) or "... to edit its events" (entries), turned on it is no
     * longer locked, and its close X closes it back to the Control Plan. Every card is checked; the ones that fail are
     * listed together.
     */
    @Then("every Control Plan card's editor should stay locked while the card is off")
    public void everyControlPlanCardsEditorShouldStayLockedWhileTheCardIsOff() {
        List<String> failed = new java.util.ArrayList<>();
        for (String card : page().cards()) {
            page().openCard(card);
            page().setCardOn(card, false);
            String notice = page().editorNotice(card);
            if (!("Turn on " + card + " to edit it").equals(notice) && !("Turn on " + card + " to edit its events").equals(notice)) {
                failed.add(card + ": turned off, its editor reads \"" + notice + "\", expected \"Turn on " + card + " to edit it\" or \"... to edit its events\"");
            }
            page().setCardOn(card, true);
            if (page().isEditorLocked(card)) failed.add(card + ": turned on, its editor still says to turn it on");
            page().closeEditor();
            if (!page().isEditorClosed(card)) failed.add(card + ": its editor did not close with its X");
            if (!page().isControlPlanOpen()) failed.add(card + ": closing its editor did not return to the Control Plan");
        }
        Assert.assertTrue(failed.isEmpty(), "Add New Machine > Control Plan card editors:\n  " + String.join("\n  ", failed));
    }

    // ── the SAVED plan (Machines list -> long press -> Action Menus -> Control Plan) ──

    @When("User opens the saved Control Plan of the created machine")
    public void userOpensTheSavedControlPlan() { page().openSavedControlPlan(createdMachine()); }

    @Then("Control Plan check {string} should be on in the saved plan")
    public void checkShouldBeOnInTheSavedPlan(String card) {
        Assert.assertTrue(page().savedCheckOn(card), "Machine \"" + createdMachine() + "\" > Action Menus > Control Plan: \"" + card
                + "\" should be switched on, as it was when the machine was added, but it is off");
    }

    @Then("every Control Plan card summary in the saved plan should read as noted")
    @SuppressWarnings("unchecked")
    public void everySummaryShouldReadAsNoted() {
        Object noted = context.get(NOTED_SUMMARIES);
        Assert.assertNotNull(noted, "Test setup problem, not an app defect: no Control Plan summaries were noted earlier in this scenario");
        for (Map.Entry<String, String> card : ((Map<String, String>) noted).entrySet()) {
            Assert.assertEquals(page().savedSummary(card.getKey()), card.getValue(), "Machine \"" + createdMachine()
                    + "\" > Action Menus > Control Plan: \"" + card.getKey() + "\" summary, against the one shown when the machine was added");
        }
    }

    @Then("the saved {string} events should be {string}")
    public void theSavedEventsShouldBe(String card, String events) {
        Map<String, List<String>> saved = page().savedEvents(card);
        Assert.assertEquals(saved.get("on"), sortedList(events), "Machine \"" + createdMachine() + "\" > Action Menus > Control Plan > \""
                + card + "\": events switched on (mandatory ones: " + saved.get("mandatory") + ")");
    }

    @Then("the saved {string} mandatory events should be {string}")
    public void theSavedMandatoryEventsShouldBe(String card, String events) {
        Map<String, List<String>> saved = page().savedEvents(card);
        Assert.assertEquals(saved.get("mandatory"), sortedList(events), "Machine \"" + createdMachine() + "\" > Action Menus > Control Plan > \""
                + card + "\": mandatory events (events on: " + saved.get("on") + ")");
    }

    private static List<String> sortedList(String commaSeparated) {
        if (commaSeparated.equalsIgnoreCase("none")) return List.of();
        List<String> items = new java.util.ArrayList<>();
        for (String s : commaSeparated.split(",")) items.add(s.trim());
        java.util.Collections.sort(items);
        return items;
    }

    private MachineControlPlanPage page() {
        if (controlPlan == null) controlPlan = new MachineControlPlanPage(AppHooks.getDriver());
        return controlPlan;
    }

    // ── the Control Plan screen ──────────────────────────────────────────────

    @When("User opens the Control Plan")
    public void userOpensTheControlPlan() { page().openControlPlan(); }

    @Then("the Control Plan screen should be displayed")
    public void controlPlanShouldBeDisplayed() {
        Assert.assertTrue(page().isControlPlanOpen(), "The Control Plan screen is not displayed");
    }

    @Then("the Control Plan screen should be closed")
    public void controlPlanShouldBeClosed() {
        Assert.assertTrue(page().isControlPlanClosed(), "The Control Plan screen is still open");
    }

    @Then("the Control Plan section {string} should read {string}")
    public void sectionShouldRead(String section, String explanation) {
        Assert.assertEquals(page().sectionText(section), section + "\n" + explanation,
                "The \"" + section + "\" section reads differently");
    }

    @Then("Control Plan card {string} should be described as {string}")
    public void cardShouldBeDescribedAs(String card, String description) {
        Assert.assertEquals(page().cardName(card), card, "The card's name is not \"" + card + "\"");
        Assert.assertEquals(page().cardDescription(card), description,
                "The \"" + card + "\" card has another description");
    }

    @Then("Control Plan card {string} summary should read {string}")
    public void cardSummaryShouldRead(String card, String summary) {
        Assert.assertEquals(page().cardSummary(card), summary, "The \"" + card + "\" card summary reads differently");
    }

    @Then("the Control Plan Done button should be visible")
    public void doneShouldBeVisible() {
        Assert.assertTrue(page().isDoneVisible(), "The Control Plan has no Done button");
    }

    @Then("the Control Plan Done button should not be visible")
    public void doneShouldNotBeVisible() {
        Assert.assertTrue(page().isDoneHidden(), "The Control Plan shows Done although nothing on it changed");
    }

    @When("User clicks Done on the Control Plan")
    public void userClicksDoneOnTheControlPlan() { page().clickDone(); }

    @When("User clicks back arrow on the Control Plan")
    public void userClicksBackOnTheControlPlan() { page().clickBack(); }

    // ── a card's editor ──────────────────────────────────────────────────────

    @When("User opens Control Plan card {string}")
    public void userOpensCard(String card) { page().openCard(card); }

    @Then("the {string} editor should be displayed")
    public void editorShouldBeDisplayed(String card) {
        Assert.assertTrue(page().isEditorOpen(card), "\"Edit " + card + "\" is not displayed");
    }

    @Then("the {string} editor should be closed")
    public void editorShouldBeClosed(String card) {
        Assert.assertTrue(page().isEditorClosed(card), "\"Edit " + card + "\" is still open");
    }

    @Then("the {string} editor should say {string}")
    public void editorShouldSay(String card, String notice) {
        Assert.assertEquals(page().editorNotice(card), notice, "The \"" + card + "\" editor shows another notice");
    }

    @Then("the {string} editor should not be locked")
    public void editorShouldNotBeLocked(String card) {
        Assert.assertFalse(page().isEditorLocked(card), "The \"" + card + "\" editor still says to turn it on");
    }

    @Then("the editor should show {string}")
    public void editorShouldShow(String text) {
        Assert.assertTrue(page().isEditorShowing(text), "The card editor does not show \"" + text + "\"");
    }

    @When("User turns on {string} in its editor")
    public void userTurnsOnCard(String card) { page().setCardOn(card, true); }

    @When("User turns off {string} in its editor")
    public void userTurnsOffCard(String card) { page().setCardOn(card, false); }

    @When("User switches event {string} in the {string} editor")
    public void userSwitchesEvent(String event, String card) { page().toggleEvent(card, event); }

    @When("User chooses {string} as the approver")
    public void userChoosesApprover(String approver) { page().chooseApprover(approver); }

    @When("User clicks Done in the card editor")
    public void userClicksDoneInTheEditor() { page().clickEditorDone(); }

    @When("User closes the card editor")
    public void userClosesTheEditor() { page().closeEditor(); }
}
