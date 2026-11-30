package StepDefinitions.insights.machines;

import hooks.AppHooks;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.insights.machines.ProductionPlanCancelPage;
import pageObject.insights.machines.ProductionPlanTestData;
import utilities.ScenarioContext;

import java.util.Arrays;
import java.util.List;

/**
 * Step Definitions — cancelling a New production plan: swipe actions by status, the Cancel Record popup, its
 * Confirmation Alert, the Cancelled list and the Cancelled Plan Details. Covers: ProductionPlanCancel.feature.
 */
public class ProductionPlanCancelSteps {

    private static final String CANCEL_REASON = "PP_CANCEL_REASON";
    private static final String THAT_SCHEDULE = "PP_THAT_SCHEDULE";

    private final ScenarioContext context;
    private ProductionPlanCancelPage cancel;

    @SuppressWarnings("unused")
    public ProductionPlanCancelSteps(AppHooks hooks, ScenarioContext context) {
        this.context = context;
    }

    private ProductionPlanCancelPage page() {
        if (cancel == null || !cancel.isOn(AppHooks.getDriver())) cancel = new ProductionPlanCancelPage(AppHooks.getDriver());
        return cancel;
    }

    private String noted(String key) {
        Object value = context.get(key);
        Assert.assertNotNull(value, "Test setup problem, not an app defect: this step needs the value " + key + " that an earlier step of the scenario notes, and none was noted");
        return String.valueOf(value);
    }

    // ═══════════════════════════════════════════════════════
    //  PLANS BY STATUS AND THEIR SWIPE ACTIONS
    // ═══════════════════════════════════════════════════════

    @Given("the New list is open with a New plan created by automation")
    public void theNewListIsOpenWithANewPlanCreatedByAutomation() {
        context.set(ProductionPlanViewSteps.THAT_PLAN, page().openNewListWithAutomationPlan());
    }

    @Given("the list has a plan in {string} status")
    public void theListHasAPlanInStatus(String status) {
        String plan = page().firstPlanWithStatus(status);
        Assert.assertNotNull(plan, "Precondition not met (test data, not an app defect): the Production Plan list has no plan in \"" + status + "\" status - a plan reaches it only from the HMI");
        context.set(ProductionPlanViewSteps.THAT_PLAN, plan);
    }

    @When("User swipes that plan left to see its actions")
    public void userSwipesThatPlanLeftToSeeItsActions() {
        page().swipeForActions(noted(ProductionPlanViewSteps.THAT_PLAN));
    }

    @Then("the plan should show no actions")
    public void thePlanShouldShowNoActions() {
        Assert.assertEquals(page().shownActions(), List.of(), "Production Plan list: actions shown after swiping plan " + context.get(ProductionPlanViewSteps.THAT_PLAN) + " left (none expected for its status)");
    }

    @Then("the plan should show only the {string} action")
    public void thePlanShouldShowOnlyTheAction(String action) {
        Assert.assertEquals(page().shownActions(), List.of(action), "Production Plan list: actions shown after swiping plan " + context.get(ProductionPlanViewSteps.THAT_PLAN) + " left (only \"" + action + "\" expected for its status)");
    }

    @Then("that plan should be listed as {string}")
    public void thatPlanShouldBeListedAs(String status) {
        Assert.assertEquals(page().planStatus(noted(ProductionPlanViewSteps.THAT_PLAN)), status, "Production Plan list: status of plan " + noted(ProductionPlanViewSteps.THAT_PLAN));
    }

    @When("that plan's Job Schedule is noted")
    public void thatPlansJobScheduleIsNoted() {
        context.set(THAT_SCHEDULE, page().planSchedule(noted(ProductionPlanViewSteps.THAT_PLAN)));
    }

    // ═══════════════════════════════════════════════════════
    //  CANCEL RECORD POPUP
    // ═══════════════════════════════════════════════════════

    @Then("the cancel popup should show the {string} field")
    public void theCancelPopupShouldShowTheField(String label) {
        Assert.assertEquals(page().cancelReasonLabel(), label, "Cancel Record popup of plan " + context.get(ProductionPlanViewSteps.THAT_PLAN) + ": label of the reason field");
    }

    @Then("the cancel popup's {string} button should be visible")
    public void theCancelPopupsButtonShouldBeVisible(String button) {
        Assert.assertTrue(page().isYesCancelShown(), "The Cancel Record popup of plan " + context.get(ProductionPlanViewSteps.THAT_PLAN) + " should show its \"" + button + "\" button, but it does not");
    }

    @When("User enters a new automation cancel reason")
    public void userEntersANewAutomationCancelReason() {
        String reason = "AUTO CANCEL " + ProductionPlanTestData.stamp();
        page().typeCancelReason(reason);
        context.set(CANCEL_REASON, reason);
    }

    @When("User enters a {int}-character automation cancel reason")
    public void userEntersACharacterAutomationCancelReason(int length) {
        String reason = ProductionPlanTestData.marked("AUTO CANCEL", length);
        page().typeCancelReason(reason);
        context.set(CANCEL_REASON, reason);
    }

    @When("User enters {string} as the cancel reason and keeps it")
    public void userEntersAsTheCancelReasonAndKeepsIt(String reason) {
        page().typeCancelReason(reason);
        context.set(CANCEL_REASON, reason);
    }

    @When("User types {string} into the cancel reason")
    public void userTypesIntoTheCancelReason(String reason) {
        page().typeCancelReasonAllowingRefusal(reason);
    }

    @When("User types {int} characters into the cancel reason")
    public void userTypesCharactersIntoTheCancelReason(int length) {
        page().typeCancelReasonAllowingRefusal(ProductionPlanTestData.marked("AUTO CANCEL", length));
    }

    @When("User clicks {string} on the cancel popup expecting a refusal")
    public void userClicksOnTheCancelPopupExpectingARefusal(String button) {
        page().tryYesCancel();
    }

    @Then("the cancel reason should show {string}")
    public void theCancelReasonShouldShow(String error) {
        Assert.assertEquals(page().cancelReasonError(), error, "Cancel Record popup of plan " + context.get(ProductionPlanViewSteps.THAT_PLAN) + ": validation message under Reason to Cancel");
    }

    @Then("the cancel reason should read {string}")
    public void theCancelReasonShouldRead(String text) {
        Assert.assertEquals(page().cancelReason(), text, "Cancel Record popup of plan " + context.get(ProductionPlanViewSteps.THAT_PLAN) + ": text in Reason to Cancel");
    }

    @Then("the cancel reason should hold {int} characters")
    public void theCancelReasonShouldHoldCharacters(int length) {
        Assert.assertEquals(page().cancelReason().length(), length, "Cancel Record popup of plan " + context.get(ProductionPlanViewSteps.THAT_PLAN) + ": number of characters Reason to Cancel kept");
    }

    @Then("the cancel reason label should read {string}")
    public void theCancelReasonLabelShouldRead(String label) {
        Assert.assertEquals(page().cancelReasonLabel(), label, "Cancel Record popup of plan " + context.get(ProductionPlanViewSteps.THAT_PLAN) + ": label of the reason field, with its character counter");
    }

    @When("User closes the cancel popup with its X")
    public void userClosesTheCancelPopupWithItsX() {
        page().closeCancelPopup();
    }

    @Then("the cancel popup should be closed")
    public void theCancelPopupShouldBeClosed() {
        Assert.assertTrue(page().isCancelPopupClosed(), "The Cancel Record popup of plan " + context.get(ProductionPlanViewSteps.THAT_PLAN) + " should have closed, but it is still open");
    }

    @Then("the Cancel Record popup should still be open")
    public void theCancelRecordPopupShouldStillBeOpen() {
        Assert.assertTrue(page().isCancelPopupShown(), "The Cancel Record popup of plan " + context.get(ProductionPlanViewSteps.THAT_PLAN) + " should still be open, but it closed");
    }

    // ═══════════════════════════════════════════════════════
    //  CONFIRMATION ALERT
    // ═══════════════════════════════════════════════════════

    @Then("the Confirmation Alert should be displayed")
    public void theConfirmationAlertShouldBeDisplayed() {
        if (!page().isExitAlertShown(5)) Assert.fail("Leaving with unsaved changes should ask first with a Confirmation Alert, but none appeared within 5 s. On screen: " + page().visibleMessages());
    }

    @Then("the Confirmation Alert should read {string}")
    public void theConfirmationAlertShouldRead(String text) {
        if (!page().isTextShown(text, 5)) Assert.fail("The Confirmation Alert should read \"" + text + "\", but that text is not shown. On screen: " + page().visibleMessages());
    }

    @When("User confirms the Confirmation Alert with {string}")
    public void userConfirmsTheConfirmationAlertWith(String button) {
        page().confirmExit();
    }

    @When("User closes the Confirmation Alert")
    public void userClosesTheConfirmationAlert() {
        page().closeExitAlert();
    }

    // ═══════════════════════════════════════════════════════
    //  CANCELLED LIST AND DETAILS
    // ═══════════════════════════════════════════════════════

    @Then("the Cancelled list should show the cancelled plan")
    public void theCancelledListShouldShowTheCancelledPlan() {
        String[] card = page().cancelledCard(noted(ProductionPlanViewSteps.CANCELLED_PLAN));
        Assert.assertEquals(card[0].trim(), noted(ProductionPlanViewSteps.CANCELLED_PLAN), "Cancelled list: plan number on the card of the cancelled plan");
    }

    @Then("the cancelled card should read {string}")
    public void theCancelledCardShouldRead(String text) {
        List<String> lines = Arrays.stream(page().cancelledCard(noted(ProductionPlanViewSteps.CANCELLED_PLAN))).map(String::trim).toList();
        Assert.assertTrue(lines.contains(text), "Cancelled list: the card of plan " + noted(ProductionPlanViewSteps.CANCELLED_PLAN) + " should read \"" + text + "\", but its lines are " + lines);
    }

    @Then("the cancelled card should show the cancel reason")
    public void theCancelledCardShouldShowTheCancelReason() {
        List<String> lines = Arrays.stream(page().cancelledCard(noted(ProductionPlanViewSteps.CANCELLED_PLAN))).map(String::trim).toList();
        Assert.assertEquals(lines.get(lines.size() - 1), noted(CANCEL_REASON), "Cancelled list: reason on the card of plan " + noted(ProductionPlanViewSteps.CANCELLED_PLAN) + " (the reason typed in the Cancel Record popup, as its last line; card lines " + lines + ")");
    }

    @When("User opens the cancelled plan")
    public void userOpensTheCancelledPlan() {
        page().openCancelledCard(noted(ProductionPlanViewSteps.CANCELLED_PLAN));
    }

    @Then("the cancelled plan details should read {string}")
    public void theCancelledPlanDetailsShouldRead(String text) {
        List<String> lines = page().cancelledDetailsLines();
        Assert.assertTrue(lines.contains(text), "The Cancelled Plan Details of plan " + context.get(ProductionPlanViewSteps.CANCELLED_PLAN) + " should show the line \"" + text + "\", but its lines are " + lines);
    }

    @Then("the cancelled plan details should show the plan's number")
    public void theCancelledPlanDetailsShouldShowThePlansNumber() {
        theCancelledPlanDetailsShouldRead(noted(ProductionPlanViewSteps.CANCELLED_PLAN));
    }

    @Then("the cancelled plan details should show the cancel reason")
    public void theCancelledPlanDetailsShouldShowTheCancelReason() {
        theCancelledPlanDetailsShouldRead(noted(CANCEL_REASON));
    }

    @Then("the cancelled plan details should show the plan's Instruction")
    public void theCancelledPlanDetailsShouldShowThePlansInstruction() {
        String instruction = noted(ProductionPlanViewSteps.CANCELLED_INSTRUCTION);
        Assert.assertTrue(instruction.startsWith(ProductionPlanTestData.PLAN_MARK), "Test setup problem, not an app defect: the plan ledger holds no automation Instruction for the cancelled plan (found \"" + instruction + "\")");
        theCancelledPlanDetailsShouldRead(instruction);
    }

    @Then("the cancelled plan details should show the plan's Job Schedule as its start")
    public void theCancelledPlanDetailsShouldShowThePlansJobScheduleAsItsStart() {
        String start = noted(THAT_SCHEDULE) + " to ";
        List<String> lines = page().cancelledDetailsLines();
        String schedule = java.util.regex.Pattern.quote(start) + "\\d{2} [A-Z][a-z]{2} \\d{2} \\d{2}:\\d{2}";
        Assert.assertTrue(lines.stream().anyMatch(l -> l.matches(schedule)), "The Cancelled Plan Details of plan " + context.get(ProductionPlanViewSteps.CANCELLED_PLAN) + " should show the schedule as \"" + start + "<end date>\", starting at the Job Schedule its card showed in the list, but its lines are " + lines);
    }

    // ═══════════════════════════════════════════════════════
    //  MACHINE VIEW COUNT
    // ═══════════════════════════════════════════════════════

    @Then("the machine's {string} plan count should be one less than noted")
    public void theMachinesPlanCountShouldBeOneLessThanNoted(String cell) {
        int expected = Integer.parseInt(noted(ProductionPlanViewSteps.NOTED_COUNT + cell)) - 1;
        page().scrollToSection();
        Assert.assertEquals(page().cellCountWithin(cell, expected, 10), expected, "Machine view, Production Plan section: \"" + cell + "\" count after the cancel (one less than before)");
    }
}
