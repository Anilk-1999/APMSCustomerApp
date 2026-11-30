package StepDefinitions.insights.machines;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.ProductionPlanControlPlanPage;
import pageObject.insights.machines.ProductionPlanCreatePage;
import pageObject.insights.machines.ProductionPlanTestData;
import pageObject.insights.machines.ProductionPlanViewPage;
import utilities.ScenarioContext;

import java.util.List;
import java.util.Map;

/**
 * Step Definitions — a production plan product's Control Plan (Reminder) and the machine configuration it inherits.
 * Covers: ProductionPlanControlPlan.feature.
 */
public class ProductionPlanControlPlanSteps {

    private static final String SWITCHED_OFF = "PP_MACHINE_CHECK_OFF";
    private static final String CP_PRODUCT = "PP_CP_PRODUCT";
    private static final String REASONS_CHECK = "PP_REASONS_CHECK";
    private static final String ADDED_REASON = "PP_ADDED_REASON";
    private static final String PPP_REMINDERS = "PP_PPP_REMINDERS";
    private static final String PLAN_CONTROL_PLAN = "PP_PLAN_CONTROL_PLAN";
    private static final String NOTED_ENTRIES = "PP_NOTED_ENTRIES_";

    private final ScenarioContext context;
    private ProductionPlanControlPlanPage plan;

    @SuppressWarnings("unused")
    public ProductionPlanControlPlanSteps(AppHooks hooks, ScenarioContext context) {
        this.context = context;
    }

    private ProductionPlanControlPlanPage page() {
        if (plan == null || !plan.isOn(AppHooks.getDriver())) plan = new ProductionPlanControlPlanPage(AppHooks.getDriver());
        return plan;
    }

    private void assertPairs(String check, List<String> summary, String... pairs) {
        for (int i = 0; i < pairs.length; i += 2) {
            int at = summary.indexOf(pairs[i]);
            Assert.assertTrue(at >= 0 && at + 1 < summary.size() && summary.get(at + 1).equals(pairs[i + 1]),
                    "On the " + controlPlan() + ", the summary of \"" + check + "\" should show \"" + pairs[i] + "\" for \"" + pairs[i + 1] + "\", but it reads " + summary);
        }
    }

    // Names the screen in failure messages, with the product when this scenario opened its Control Plan by name.
    private String controlPlan() {
        Object product = context.get(CP_PRODUCT);
        return "Control Plan (Reminder)" + (product == null ? "" : " of \"" + product + "\"");
    }

    // Rejection Entry's reasons open the "Rejection Subscription" popup and its "Select Reasons" sheet, Scrap Entry's the
    // "Scrap Subscription" popup and its "Select Scraps" sheet.
    private static String reasonsPopup(Object check) {
        if (check == null) return "reasons popup";
        return ("Scrap Entry".equals(check) ? "Scrap Subscription" : "Rejection Subscription") + " popup of " + check;
    }

    private static String reasonsSheet(Object check) {
        if (check == null) return "reasons sheet";
        return ("Scrap Entry".equals(check) ? "Select Scraps" : "Select Reasons") + " sheet of " + check;
    }

    // ═══════════════════════════════════════════════════════
    //  OPENING AND LEAVING
    // ═══════════════════════════════════════════════════════

    @Then("the Control Plan row of {string} should read {string} with the count {string}")
    public void theControlPlanRowOfShouldReadWithTheCount(String product, String label, String count) {
        String[] lines = page().rowText(product).split("\n");
        Assert.assertEquals(lines[0].trim(), label, "Add Production Plan form: label of the Control Plan row of the product \"" + product + "\"");
        Assert.assertEquals(lines.length > 1 ? lines[1].trim() : "", count, "Add Production Plan form: number of checks on the Control Plan row of the product \"" + product + "\"");
    }

    @Then("the Control Plan row of {string} should read {string}")
    public void theControlPlanRowOfShouldRead(String product, String text) {
        String row = page().rowText(product);
        Assert.assertTrue(List.of(row.split("\n")).contains(text), "Add Production Plan form: the Control Plan row of the product \"" + product + "\" should read \"" + text + "\", but it reads \"" + row.replace("\n", " / ") + "\"");
    }

    @When("User opens the Control Plan of {string}")
    public void userOpensTheControlPlanOf(String product) {
        page().open(product);
        context.set(CP_PRODUCT, product);
    }

    @When("User opens the Control Plan of {string} on the view")
    public void userOpensTheControlPlanOfOnTheView(String product) {
        page().open(product);
    }

    @When("User opens the Control Plan of the ticked product")
    public void userOpensTheControlPlanOfTheTickedProduct() {
        String product = context.getString(ProductionPlanCreateSteps.TICKED_PRODUCT);
        Assert.assertNotNull(product, "Test setup problem, not an app defect: no product was ticked earlier in this scenario");
        page().open(product);
    }

    @When("User opens the Control Plan of the new product")
    public void userOpensTheControlPlanOfTheNewProduct() {
        String product = context.getString(ProductionPlanCreateSteps.NEW_PRODUCT);
        Assert.assertNotNull(product, "Test setup problem, not an app defect: no product was created in the Add New Product popup earlier in this scenario");
        page().open(product);
    }

    @Then("the Control Plan screen should be titled {string}")
    public void theControlPlanScreenShouldBeTitled(String title) {
        Assert.assertEquals(page().title(), title, controlPlan() + ": screen title (the product name)");
    }

    @Then("the Control Plan breadcrumb should read {string}")
    public void theControlPlanBreadcrumbShouldRead(String crumbs) {
        Assert.assertEquals(page().breadcrumb(), crumbs, controlPlan() + ": breadcrumb at the top");
    }

    @Then("the Control Plan header should read {string} with the count {string}")
    public void theControlPlanHeaderShouldReadWithTheCount(String label, String count) {
        String[] header = page().header();
        Assert.assertEquals(header.length > 0 ? header[0] : "", label, controlPlan() + ": header label");
        Assert.assertEquals(header.length > 1 ? header[1] : "", count, controlPlan() + ": number of checks in the header");
    }

    @Then("the Control Plan should read {string}")
    public void theControlPlanShouldRead(String text) {
        if (!page().isTextShown(text, 5)) Assert.fail("The " + controlPlan() + " should show the text \"" + text + "\", but it does not. On screen: " + page().visibleMessages());
    }

    @Then("the Control Plan machine should read {string}")
    public void theControlPlanMachineShouldRead(String machine) {
        Assert.assertEquals(page().machine(), machine, controlPlan() + ": machine name");
    }

    @Then("the {string} section should read {string} with the count {string}")
    public void theSectionShouldReadWithTheCount(String section, String text, String count) {
        String[] lines = page().section(section);
        Assert.assertEquals(lines[0].trim(), section, controlPlan() + ": title of the \"" + section + "\" section");
        Assert.assertEquals(lines.length > 1 ? lines[1].trim() : "", count, controlPlan() + ": number of checks in the \"" + section + "\" section");
        Assert.assertEquals(lines.length > 2 ? lines[2].trim() : "", text, controlPlan() + ": description of the \"" + section + "\" section");
    }

    @Then("the Control Plan Done button should be visible")
    public void theControlPlanDoneButtonShouldBeVisible() {
        Assert.assertTrue(page().isDoneVisible(), "The " + controlPlan() + " should show its Done button, but it does not");
    }

    @When("User clicks Done on the Control Plan")
    public void userClicksDoneOnTheControlPlan() {
        page().clickDone();
    }

    @When("User clicks Done on the Control Plan with an invalid value")
    public void userClicksDoneOnTheControlPlanWithAnInvalidValue() {
        page().clickDoneExpectingToStay();
    }

    @Then("the reasons popup Submit button should be disabled")
    public void theReasonsPopupSubmitButtonShouldBeDisabled() {
        Assert.assertFalse(page().isPopupSubmitPainted(), "The " + reasonsPopup(context.get(REASONS_CHECK)) + " should keep Submit disabled while it lists no reasons, but Submit is enabled");
    }

    @When("User clicks the Control Plan back arrow")
    public void userClicksTheControlPlanBackArrow() {
        page().clickBack();
    }

    @When("User returns to the machine view")
    public void userReturnsToTheMachineView() {
        page().returnToMachineView();
    }

    // ═══════════════════════════════════════════════════════
    //  CHECKS
    // ═══════════════════════════════════════════════════════

    @Then("the check {string} should read {string}")
    public void theCheckShouldRead(String check, String text) {
        String shownSubtitle = page().checkSubtitle(check);
        boolean subtitle = shownSubtitle.equals(text);
        Assert.assertTrue(subtitle || page().checkShowsText(check, text), "On the " + controlPlan() + ", the check \"" + check + "\" should show \"" + text + "\", but it does not (its subtitle reads \"" + shownSubtitle + "\")");
    }

    @Then("the check {string} should not read {string}")
    public void theCheckShouldNotRead(String check, String text) {
        Assert.assertFalse(page().checkShowsText(check, text), "On the " + controlPlan() + ", the check \"" + check + "\" should not show \"" + text + "\", but it does");
    }

    @Then("the check {string} should be on")
    public void theCheckShouldBeOn(String check) {
        Assert.assertTrue(page().isCheckOn(check), "On the " + controlPlan() + ", the check \"" + check + "\" should be switched on, but it is off");
    }

    @Then("the check {string} should be off")
    public void theCheckShouldBeOff(String check) {
        Assert.assertFalse(page().isCheckOn(check), "On the " + controlPlan() + ", the check \"" + check + "\" should be switched off, but it is on");
    }

    @When("User switches the check {string} off")
    public void userSwitchesTheCheckOff(String check) {
        page().switchCheck(check, false);
    }

    @Then("the check {string} should read {string} {string}, {string} {string} and {string} {string}")
    public void theCheckShouldReadThreePairs(String check, String v1, String l1, String v2, String l2, String v3, String l3) {
        assertPairs(check, page().summary(check), v1, l1, v2, l2, v3, l3);
    }

    @Then("the check {string} should read {string} for {string} and {string} for {string}")
    public void theCheckShouldReadTwoPairs(String check, String v1, String l1, String v2, String l2) {
        assertPairs(check, page().summary(check), v1, l1, v2, l2);
    }

    @Then("the check {string} should read {string} for {string}")
    public void theCheckShouldReadOnePair(String check, String v1, String l1) {
        assertPairs(check, page().summary(check), v1, l1);
    }

    @Then("the check {string} summary should not read {string}")
    public void theCheckSummaryShouldNotRead(String check, String label) {
        List<String> summary = page().summary(check);
        Assert.assertFalse(summary.contains(label), "On the " + controlPlan() + ", the summary of \"" + check + "\" should not show \"" + label + "\", but it reads " + summary);
    }

    @Then("the plan's Control Plan should not list {string}")
    public void thePlansControlPlanShouldNotList(String check) {
        Assert.assertFalse(page().listsCheck(check), "The plan's " + controlPlan() + " should not list the check \"" + check + "\" (it is off in the machine's Control Plan), but it lists it");
    }

    @When("User expands the check {string}")
    public void userExpandsTheCheck(String check) {
        page().expand(check);
    }

    // A check that is the only one on stays expanded and shows no summary line, so its fields are held to Product & PPP.
    @Then("the check {string} should show the noted Product & PPP reminders in its fields")
    public void theCheckShouldShowTheNotedProductPppRemindersInItsFields(String check) {
        @SuppressWarnings("unchecked")
        Map<String, List<String>> ppp = (Map<String, List<String>>) context.get(PPP_REMINDERS);
        Assert.assertNotNull(ppp, "Test setup problem, not an app defect: the Product & PPP reminders were not noted earlier in this scenario");
        List<String> expected = ppp.get(check);
        Assert.assertNotNull(expected, "Product & PPP of the product does not list the check \"" + check + "\": " + ppp.keySet());
        assertFieldAgainstPpp(check, expected, "Remind At", "Remind At (Pcs)");
        assertFieldAgainstPpp(check, expected, "Stops At", "Limit (Pcs)");
        int reasons = expected.indexOf("Reasons");
        if (reasons > 0) {
            Assert.assertEquals(page().reasonsCount(check), expected.get(reasons - 1), controlPlan() + ": rejection reasons of \"" + check + "\", against Product & PPP");
        }
    }

    private void assertFieldAgainstPpp(String check, List<String> ppp, String summaryLabel, String field) {
        int at = ppp.indexOf(summaryLabel);
        Assert.assertTrue(at > 0, "Product & PPP shows no \"" + summaryLabel + "\" for \"" + check + "\": " + ppp);
        String want = ppp.get(at - 1).replace(" pcs", "").trim();
        Assert.assertEquals(page().fieldValue(check, field), want, controlPlan() + ": \"" + field + "\" of \"" + check + "\", against Product & PPP (" + ppp.get(at - 1) + ")");
    }

    @Then("the check {string} should offer the reminders {string} and {string}")
    public void theCheckShouldOfferTheReminders(String check, String first, String second) {
        Assert.assertTrue(page().offersReminders(check, first, second), "On the " + controlPlan() + ", the check \"" + check + "\" should offer the reminders \"" + first + "\" and \"" + second + "\", but it does not");
    }

    @Then("the check {string} should show the {string} field")
    public void theCheckShouldShowTheField(String check, String label) {
        Assert.assertTrue(page().isFieldShown(check, label), "On the " + controlPlan() + ", the check \"" + check + "\" should show the \"" + label + "\" field, but it does not");
    }

    @Then("the check {string} should not show the {string} field")
    public void theCheckShouldNotShowTheField(String check, String label) {
        Assert.assertFalse(page().isFieldShown(check, label), "On the " + controlPlan() + ", the check \"" + check + "\" should not show the \"" + label + "\" field, but it does");
    }

    @When("User enters {string} as the {string} of {string}")
    public void userEntersAsTheOf(String value, String label, String check) {
        page().typeField(check, label, value);
    }

    @When("User clears the {string} of {string}")
    public void userClearsTheOf(String label, String check) {
        page().clearField(check, label);
    }

    @Then("the {string} of {string} should read {string}")
    public void theOfShouldRead(String label, String check, String value) {
        Assert.assertEquals(page().fieldValue(check, label), value, controlPlan() + ": \"" + label + "\" of the check \"" + check + "\"");
    }

    @Then("the {string} of {string} should show {string}")
    public void theOfShouldShow(String label, String check, String error) {
        Assert.assertEquals(page().fieldError(check, label), error, controlPlan() + ": validation message under \"" + label + "\" of the check \"" + check + "\"");
    }

    @When("User switches {string} off for {string}")
    public void userSwitchesOffFor(String label, String check) {
        page().setSwitch(check, label, false);
    }

    @When("User switches {string} on for {string}")
    public void userSwitchesOnFor(String label, String check) {
        page().setSwitch(check, label, true);
    }

    @Then("the {string} evidence of {string} should be on")
    public void theEvidenceOfShouldBeOn(String label, String check) {
        Assert.assertTrue(page().isSwitchOn(check, label), "On the " + controlPlan() + ", the \"" + label + "\" evidence of the check \"" + check + "\" should be on, but it is off");
    }

    @When("User taps the {string} evidence of {string}")
    public void userTapsTheEvidenceOf(String label, String check) {
        page().tapSwitch(check, label);
    }

    @When("User chooses the {string} reminder of {string}")
    public void userChoosesTheReminderOf(String reminder, String check) {
        page().chooseReminder(check, reminder);
    }

    @Then("the {string} reminder of {string} should read {string}")
    public void theReminderOfShouldRead(String reminder, String check, String value) {
        Assert.assertEquals(page().runningTimeValue(check), value, controlPlan() + ": \"" + reminder + "\" reminder of the check \"" + check + "\"");
    }

    @Then("the {string} count of {string} should read {string}")
    public void theCountOfShouldRead(String label, String check, String count) {
        Assert.assertEquals(page().reasonsCount(check), count, controlPlan() + ": \"" + label + "\" count of the check \"" + check + "\"");
    }

    @Then("the evidence Time Limit of {string} should read {string}")
    public void theEvidenceTimeLimitOfShouldRead(String check, String minutes) {
        Assert.assertEquals(page().evidenceTimeout(check), minutes, controlPlan() + ": evidence Time Limit (Min) of the check \"" + check + "\"");
    }

    @When("User sets the evidence Time Limit of {string} to {string}")
    public void userSetsTheEvidenceTimeLimitOfTo(String check, String minutes) {
        page().setTimeout(check, minutes);
    }

    @When("User turns the evidence Time Limit of {string} past its lowest value")
    public void userTurnsTheEvidenceTimeLimitOfPastItsLowestValue(String check) {
        page().turnTimeoutPastEnd(check, false);
    }

    @When("User turns the evidence Time Limit of {string} past its highest value")
    public void userTurnsTheEvidenceTimeLimitOfPastItsHighestValue(String check) {
        page().turnTimeoutPastEnd(check, true);
    }

    // ═══════════════════════════════════════════════════════
    //  SELECT DURATION
    // ═══════════════════════════════════════════════════════

    @When("User sets the duration to {int} hour {int} min {int} sec and saves it")
    public void userSetsTheDurationToHourMinSecAndSavesIt(int hours, int minutes, int seconds) {
        page().setDuration(hours, minutes, seconds);
    }

    // ═══════════════════════════════════════════════════════
    //  REASONS AND SCRAPS
    // ═══════════════════════════════════════════════════════

    @When("User opens the reasons of {string}")
    public void userOpensTheReasonsOf(String check) {
        page().openReasons(check);
        context.set(REASONS_CHECK, check);
    }

    @Then("the reasons popup should read {string}")
    public void theReasonsPopupShouldRead(String text) {
        List<String> lines = List.of(page().popupText().split("\n"));
        Assert.assertTrue(lines.stream().map(String::trim).anyMatch(text::equals), "The " + reasonsPopup(context.get(REASONS_CHECK)) + " should show the line \"" + text + "\", but its lines are: " + lines);
    }

    @Then("the reasons popup should list {int} reason(s)")
    public void theReasonsPopupShouldListReasons(int count) {
        Assert.assertEquals(page().popupRowCount(), count, reasonsPopup(context.get(REASONS_CHECK)) + ": reasons listed");
    }

    // The product's reasons are the user's Product & PPP configuration and may change, so the popup is held to the count
    // its check showed; an enabled Rejection or Scrap Entry needs at least one (user's rules, 2026-11-04).
    @Then("the reasons popup should list the noted count of {string}")
    public void theReasonsPopupShouldListTheNotedCountOf(String check) {
        int noted = Integer.parseInt(context.getString(NOTED_ENTRIES + check));
        Assert.assertTrue(noted >= 1, "On the " + controlPlan() + ", \"" + check + "\" is on, so it should have at least one reason or scrap, but its count read " + noted);
        Assert.assertEquals(page().popupRowCount(), noted, reasonsPopup(check) + ": reasons listed, against the count shown on the check");
    }

    @Then("the reasons popup should list one more than the noted count of {string}")
    public void theReasonsPopupShouldListOneMoreThanTheNotedCountOf(String check) {
        int noted = Integer.parseInt(context.getString(NOTED_ENTRIES + check));
        Assert.assertEquals(page().popupRowCount(), noted + 1, reasonsPopup(check) + ": reasons listed after adding one (one more than the count noted on the check)");
    }

    @When("User clicks the reasons popup {string} button")
    public void userClicksTheReasonsPopupButton(String button) {
        page().clickPopupAdd();
    }

    @Then("the reasons sheet should show a {string} field")
    public void theReasonsSheetShouldShowAField(String hint) {
        Assert.assertTrue(page().isSheetSearchShown(hint), "The " + reasonsSheet(context.get(REASONS_CHECK)) + " should show a \"" + hint + "\" search field, but it does not");
    }

    @Then("the reasons sheet Submit button should be disabled")
    public void theReasonsSheetSubmitButtonShouldBeDisabled() {
        Assert.assertFalse(page().isSheetSubmitEnabled(), "The " + reasonsSheet(context.get(REASONS_CHECK)) + " Submit should be disabled while nothing is ticked, but it is enabled");
    }

    @When("User ticks the first reason not yet listed")
    public void userTicksTheFirstReasonNotYetListed() {
        context.set(ADDED_REASON, page().tickFirstUnlisted());
    }

    @When("User clicks Submit on the reasons sheet")
    public void userClicksSubmitOnTheReasonsSheet() {
        page().submitSheet();
    }

    @When("User closes the reasons sheet")
    public void userClosesTheReasonsSheet() {
        page().closeSheet();
    }

    @When("User closes the reasons popup with its X")
    public void userClosesTheReasonsPopupWithItsX() {
        page().closePopup();
    }

    @When("User clicks Submit on the reasons popup")
    public void userClicksSubmitOnTheReasonsPopup() {
        page().submitPopup();
    }

    @When("User removes every reason from the reasons popup")
    public void userRemovesEveryReasonFromTheReasonsPopup() {
        page().removeEveryRow();
    }

    // ═══════════════════════════════════════════════════════
    //  MACHINE AND PRODUCT & PPP CONFIGURATION
    // ═══════════════════════════════════════════════════════

    @Given("the machine's Control Plan check {string} is switched off")
    public void theMachinesControlPlanCheckIsSwitchedOff(String check) {
        page().openMachineControlPlan();
        page().setMachineCheck(check, false);
        context.set(SWITCHED_OFF, check);
        page().openMachineControlPlan();
        Assert.assertFalse(page().isMachineCheckOn(check), "The machine's Control Plan check \"" + check + "\" should be off after it was switched off and saved, but it is still on");
        page().leaveMachineControlPlan();
    }

    @Then("the machine's Control Plan check {string} is switched back on")
    public void theMachinesControlPlanCheckIsSwitchedBackOn(String check) {
        page().returnToMachineView();
        page().openMachineControlPlan();
        page().setMachineCheck(check, true);
        page().openMachineControlPlan();
        Assert.assertTrue(page().isMachineCheckOn(check), "The machine's Control Plan check \"" + check + "\" should be on again after it was switched back on and saved, but it is still off");
        context.set(SWITCHED_OFF, null);
        page().leaveMachineControlPlan();
    }

    @When("User opens the Product & PPP Control Plan of {string}")
    public void userOpensTheProductPppControlPlanOf(String product) {
        page().openProductPppControlPlan(product);
    }

    @When("the Product & PPP reminders of {string} are noted")
    public void theProductPppRemindersOfAreNoted(String product) {
        page().openProductPppControlPlan(product);
        Map<String, List<String>> reminders = page().summaries();
        Assert.assertFalse(reminders.isEmpty(), "The Product & PPP Control Plan (Reminder) of \"" + product + "\" should list its checks, but it lists none");
        context.set(PPP_REMINDERS, reminders);
        page().returnToMachineView();
    }

    @Then("each check of the plan's Control Plan should read the noted Product & PPP reminders")
    public void eachCheckOfThePlansControlPlanShouldReadTheNotedProductPppReminders() {
        @SuppressWarnings("unchecked")
        Map<String, List<String>> ppp = (Map<String, List<String>>) context.get(PPP_REMINDERS);
        Assert.assertNotNull(ppp, "Test setup problem, not an app defect: the Product & PPP reminders were not noted earlier in this scenario");
        Map<String, List<String>> plan = page().summaries();
        Assert.assertFalse(plan.isEmpty(), "The plan's " + controlPlan() + " should list the checks it takes from Product & PPP, but it lists none");
        for (Map.Entry<String, List<String>> check : plan.entrySet()) {
            List<String> expected = ppp.get(check.getKey());
            Assert.assertNotNull(expected, "The plan's " + controlPlan() + " lists the check \"" + check.getKey() + "\", which the product's Product & PPP Control Plan does not have (it has " + ppp.keySet() + ")");
            for (int i = 1; i < expected.size(); i += 2) {
                String label = expected.get(i), value = expected.get(i - 1);
                int at = check.getValue().indexOf(label);
                Assert.assertTrue(at > 0 && check.getValue().get(at - 1).equals(value),
                        "A new plan should take its reminders from Product & PPP: \"" + check.getKey() + "\" " + label + " is " + value + " in Product & PPP, but the plan's " + controlPlan() + " shows " + check.getValue());
            }
        }
    }

    @When("the plan's Control Plan is noted")
    public void thePlansControlPlanIsNoted() {
        Map<String, List<String>> shown = page().summaries();
        Assert.assertFalse(shown.isEmpty(), "The plan's " + controlPlan() + " should list its checks before they are noted, but it lists none");
        context.set(PLAN_CONTROL_PLAN, shown);
    }

    @Then("the saved plan's Control Plan should read the noted Control Plan")
    public void theSavedPlansControlPlanShouldReadTheNotedControlPlan() {
        Assert.assertEquals(page().summaries(), context.get(PLAN_CONTROL_PLAN), "Saved plan's " + controlPlan() + " on View Production Plan, against what it showed on the Add Production Plan form before Submit (a plan keeps the Control Plan it was created with)");
    }

    @Then("the plan's Control Plan should read the noted Control Plan")
    public void thePlansControlPlanShouldReadTheNotedControlPlan() {
        Assert.assertEquals(page().summaries(), context.get(PLAN_CONTROL_PLAN), "Plan's " + controlPlan() + ", against what it showed when it was noted earlier in this scenario");
    }

    @Then("the Product & PPP Control Plan should read the noted Product & PPP reminders")
    public void theProductPppControlPlanShouldReadTheNotedProductPppReminders() {
        Assert.assertEquals(page().summaries(), context.get(PPP_REMINDERS), "Product & PPP Control Plan (Reminder), against what it showed before the plan's Control Plan was changed (a change inside a plan must not reach Product & PPP)");
    }

    @When("the {string} count of {string} is noted")
    public void theCountOfIsNoted(String label, String check) {
        context.set(NOTED_ENTRIES + check, page().entriesCount(check));
    }

    @Then("the {string} count of {string} should read the noted count")
    public void theCountOfShouldReadTheNotedCount(String label, String check) {
        Assert.assertEquals(page().entriesCount(check), context.getString(NOTED_ENTRIES + check), controlPlan() + ": \"" + label + "\" count of the check \"" + check + "\", against the count noted earlier");
    }

    @Then("the {string} count of {string} should read one more than the noted count")
    public void theCountOfShouldReadOneMoreThanTheNotedCount(String label, String check) {
        int noted = Integer.parseInt(context.getString(NOTED_ENTRIES + check));
        Assert.assertEquals(page().entriesCount(check), String.valueOf(noted + 1), controlPlan() + ": \"" + label + "\" count of the check \"" + check + "\" after adding one (one more than noted)");
    }

    @After(value = "@configchange", order = 20003)
    public void putTheMachineCheckBack() {
        Object check = context.get(SWITCHED_OFF);
        if (check == null) return;
        System.out.println("[ProductionPlanControlPlanSteps] restoring the machine's \"" + check + "\" after a failed scenario");
        page().returnToMachineView();
        page().openMachineControlPlan();
        page().setMachineCheck(String.valueOf(check), true);
        page().leaveMachineControlPlan();
    }

    @After(value = "@reasonchange", order = 20000)
    public void removeTheAddedReason() {
        Object reason = context.get(ADDED_REASON), product = context.get(CP_PRODUCT), check = context.get(REASONS_CHECK);
        if (reason == null || product == null || check == null) return;
        System.out.println("[ProductionPlanControlPlanSteps] removing " + reason + " from " + product + "'s " + check + " subscription");
        AndroidDriver driver = AppHooks.getDriver();
        ProductionPlanCreatePage form = new ProductionPlanCreatePage(driver);
        ProductionPlanViewPage view = new ProductionPlanViewPage(driver);
        new InsightsNavigationPage(driver).openMachineView(ProductionPlanTestData.MACHINE);
        view.ensureBelowLimit();
        view.clickSectionAdd();
        form.openProductSheet();
        form.tickProduct(String.valueOf(product));
        form.submitProductSheet();
        page().open(String.valueOf(product));
        page().expand(String.valueOf(check));
        page().openReasons(String.valueOf(check));
        if (page().popupRowCodes().contains(String.valueOf(reason))) {
            page().removePopupRow(String.valueOf(reason));
            page().submitPopup();
        } else {
            page().closePopup();
        }
        page().returnToMachineView();
    }
}
