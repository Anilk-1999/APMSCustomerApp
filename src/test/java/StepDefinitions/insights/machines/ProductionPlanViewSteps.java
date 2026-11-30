package StepDefinitions.insights.machines;

import hooks.AppHooks;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.insights.machines.ProductionPlanControlPlanPage;
import pageObject.insights.machines.ProductionPlanCreatePage;
import pageObject.insights.machines.ProductionPlanLedger;
import pageObject.insights.machines.ProductionPlanTestData;
import pageObject.insights.machines.ProductionPlanViewPage;
import pageObject.insights.machines.ProductionPlanViewPage.Card;
import utilities.ScenarioContext;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Step Definitions — a machine's Production Plan section, its plan lists, a plan's View, the swipe actions, the
 * dashboard Plan tab and the 10-plan limit preconditions. Covers: ProductionPlanCreation.feature.
 */
public class ProductionPlanViewSteps {

    static final String NOTED_COUNT = "PP_NOTED_COUNT_";
    private static final String NOTED_LIST = "PP_NOTED_LIST_";
    private static final String NOTED_NUMBERS = "PP_NOTED_NUMBERS";
    private static final String NEW_PLAN = "PP_NEW_PLAN";
    static final String THAT_PLAN = "PP_THAT_PLAN";
    static final String CANCELLED_PLAN = "PP_CANCELLED_PLAN";
    static final String CANCELLED_INSTRUCTION = "PP_CANCELLED_INSTRUCTION";
    private static final String NOTED_TEMPLATES = "PP_NOTED_TEMPLATES";

    private final ScenarioContext context;
    private ProductionPlanViewPage view;
    private List<Card> lastListed;

    @SuppressWarnings("unused")
    public ProductionPlanViewSteps(AppHooks hooks, ScenarioContext context) {
        this.context = context;
    }

    private ProductionPlanViewPage page() {
        if (view == null || !view.isOn(AppHooks.getDriver())) view = new ProductionPlanViewPage(AppHooks.getDriver());
        return view;
    }

    private String noted(String key) {
        Object value = context.get(key);
        Assert.assertNotNull(value, "Test setup problem, not an app defect: this step needs the value " + key + " that an earlier step of the scenario notes, and none was noted");
        return String.valueOf(value);
    }

    @SuppressWarnings("unchecked")
    private Set<String> notedNumbers() {
        Object value = context.get(NOTED_NUMBERS);
        Assert.assertNotNull(value, "Test setup problem, not an app defect: the plans already on the machine were not noted before this step");
        return (Set<String>) value;
    }

    // Names the plan open on View Production Plan in failure messages: the plan this scenario saved, or else "that plan".
    private String viewed() {
        Object plan = context.contains(NEW_PLAN) ? context.get(NEW_PLAN) : context.get(THAT_PLAN);
        return "View Production Plan" + (plan == null ? "" : " of plan " + plan);
    }

    private String newPlan() {
        if (!context.contains(NEW_PLAN)) {
            List<String> added = newCardsNotNoted();
            Assert.assertEquals(added.size(), 1, "Production Plan list after the save: New plans that were not listed before (exactly one expected, the plan just saved): " + added);
            context.set(NEW_PLAN, added.get(0));
            ProductionPlanLedger.record(added.get(0), context.getString(ProductionPlanCreateSteps.INSTRUCTION));
        }
        return noted(NEW_PLAN);
    }

    private List<String> newCardsNotNoted() {
        lastListed = page().cards();
        List<String> added = new ArrayList<>();
        for (Card c : lastListed) if (c.status().equals("New") && !notedNumbers().contains(c.number())) added.add(c.number());
        return added;
    }

    private Card newPlanCard() {
        String number = newPlan();
        for (Card c : page().cards()) if (c.number().equals(number)) return c;
        throw new AssertionError("The plan " + number + " should be in the Production Plan list, but it is not listed");
    }

    private void noteNumbers(List<Card> cards) {
        Set<String> numbers = new LinkedHashSet<>();
        for (Card c : cards) numbers.add(c.number());
        context.set(NOTED_NUMBERS, numbers);
    }

    // ═══════════════════════════════════════════════════════
    //  THE MACHINE'S PRODUCTION PLAN SECTION
    // ═══════════════════════════════════════════════════════

    @When("User scrolls to the machine's Production Plan section")
    public void userScrollsToTheMachinesProductionPlanSection() {
        page().scrollToSection();
    }

    @Then("the machine's Production Plan section should read {string}")
    public void theMachinesProductionPlanSectionShouldRead(String subtitle) {
        Assert.assertEquals(page().sectionSubtitle(), subtitle, "Machine view: subtitle of the Production Plan section");
    }

    @Then("the {string} Production Plan cell should be visible with its count")
    public void theProductionPlanCellShouldBeVisibleWithItsCount(String cell) {
        Assert.assertTrue(page().isCellVisible(cell), "The machine view's Production Plan section should show the \"" + cell + "\" cell, but it is not shown");
        Assert.assertEquals(page().cellLabel(cell), cell, "Machine view, Production Plan section: label of the \"" + cell + "\" cell");
        context.set(NOTED_COUNT + cell, String.valueOf(page().cellCount(cell)));
    }

    @Then("the {string} Production Plan cell should be visible")
    public void theProductionPlanCellShouldBeVisible(String cell) {
        Assert.assertTrue(page().cellReadsWithoutCount(cell), "The machine view's Production Plan section should show a \"" + cell + "\" cell reading just \"" + cell + "\" (no count), but the cell is missing or reads something else");
    }

    @Then("the Production Plan section {string} button should be visible")
    public void theProductionPlanSectionButtonShouldBeVisible(String button) {
        Assert.assertTrue(page().isSectionAddVisible(), "The machine view's Production Plan section should show its \"" + button + "\" button, but it does not");
    }

    @Then("the machine view {string} button should be visible")
    public void theMachineViewButtonShouldBeVisible(String button) {
        Assert.assertTrue(page().isFabVisible(), "The machine view should show its \"" + button + "\" button, but it does not");
    }

    @When("User clicks the machine view {string} button")
    public void userClicksTheMachineViewButton(String button) {
        page().clickFab();
    }

    @Then("the machine view add menu should list in this order:")
    public void theMachineViewAddMenuShouldListInThisOrder(List<String> items) {
        Assert.assertEquals(page().addMenuItems(), items, "Machine view: options of the \"+\" add menu, in order");
    }

    @When("User chooses {string} from the machine view add menu")
    public void userChoosesFromTheMachineViewAddMenu(String item) {
        page().chooseAddMenu(item);
    }

    @When("User clicks the Production Plan section {string} button")
    public void userClicksTheProductionPlanSectionButton(String button) {
        page().clickSectionAdd();
    }

    @When("User clicks the Production Plan section {string} button while 10 plans are open")
    public void userClicksTheProductionPlanSectionButtonWhile10PlansAreOpen(String button) {
        page().clickSectionAddExpectingRefusal();
    }

    @When("User chooses {string} from the machine view add menu while 10 plans are open")
    public void userChoosesFromTheMachineViewAddMenuWhile10PlansAreOpen(String item) {
        page().chooseAddMenuExpectingRefusal(item);
    }

    @Then("the plan limit message {string} should be shown")
    public void thePlanLimitMessageShouldBeShown(String message) {
        boolean shown = page().lastMessages().stream().anyMatch(m -> m.equals(message) || List.of(m.split("/")).contains(message));
        Assert.assertTrue(shown, "With 10 open plans on the machine the app should refuse a new plan with the message \"" + message + "\", but it did not show it. Messages it showed: " + page().lastMessages());
    }

    @Then("the Add Production Plan form should not open")
    public void theAddProductionPlanFormShouldNotOpen() {
        Assert.assertFalse(page().isFormOpen(), "With 10 open plans on the machine the Add Production Plan form should not open, but it opened");
    }

    @When("User clicks the {string} Production Plan cell")
    public void userClicksTheProductionPlanCell(String cell) {
        page().clickCell(cell);
    }

    @Given("the machine's {string} plan count is noted")
    public void theMachinesPlanCountIsNoted(String cell) {
        page().scrollToSection();
        context.set(NOTED_COUNT + cell, String.valueOf(page().cellCount(cell)));
    }

    // Reuses the list the step before read, so the list is not scrolled through a second time.
    @Then("the {string} plans in the list are noted")
    public void thePlansInTheListAreNoted(String status) {
        List<Card> cards = lastListed != null ? lastListed : page().cards();
        context.set(NOTED_LIST + status, String.valueOf(cards.stream().filter(c -> c.status().equals(status)).count()));
    }

    // Plans the HMI starts or holds meanwhile make "one more than before the save" wrong, so the cell is held to the
    // list it was opened from a moment ago.
    @Then("the machine's {string} plan count should match the noted list within {int} seconds without a refresh")
    public void theMachinesPlanCountShouldMatchTheNotedListWithinSecondsWithoutARefresh(String cell, int seconds) {
        int expected = Integer.parseInt(noted(NOTED_LIST + cell));
        page().scrollToSection();
        Assert.assertEquals(page().cellCountWithin(cell, expected, seconds), expected, "Machine view, Production Plan section: \"" + cell + "\" count " + seconds + " s after the New list was opened, without a refresh (the number of New plans that list showed)");
    }


    @After(value = "@productionplan", order = 20001)
    public void leaveProductionPlanScreens() {
        ProductionPlanControlPlanPage screens = new ProductionPlanControlPlanPage(AppHooks.getDriver());
        try {
            screens.returnToMachineView();
            AppHooks.keepScreenForNextScenario();
            return;
        } catch (RuntimeException e) {
            System.out.println("[ProductionPlanViewSteps] could not return to the machine view, going to the dashboard: " + e.getMessage());
        }
        try {
            screens.leaveToDashboard();
        } catch (RuntimeException e) {
            System.out.println("[ProductionPlanViewSteps] could not close the Production Plan screens: " + e.getMessage());
        }
    }

    @After(value = "@productionplan", order = 20002)
    public void recordAPlanThisScenarioSaved() {
        if (!context.contains(ProductionPlanCreateSteps.SUBMITTED) || context.contains(NEW_PLAN) || !context.contains(NOTED_NUMBERS)) return;
        try {
            new ProductionPlanControlPlanPage(AppHooks.getDriver()).returnToMachineView();
            page().clickCell("New");
            List<Card> cards = page().cards();
            for (Card c : cards) {
                if (c.status().equals("New") && !notedNumbers().contains(c.number())) {
                    ProductionPlanLedger.record(c.number(), context.getString(ProductionPlanCreateSteps.INSTRUCTION));
                    System.out.println("[ProductionPlanViewSteps] recorded " + c.number() + " saved by this scenario");
                }
            }
            page().clickListBack();
        } catch (RuntimeException | AssertionError e) {
            System.out.println("[ProductionPlanViewSteps] could not record the plan this scenario saved: " + e.getMessage());
        }
    }

    @Then("the machine's {string} plan count should equal the noted count")
    public void theMachinesPlanCountShouldEqualTheNotedCount(String cell) {
        page().scrollToSection();
        Assert.assertEquals(page().cellCount(cell), Integer.parseInt(noted(NOTED_COUNT + cell)), "Machine view, Production Plan section: \"" + cell + "\" count, against the count noted earlier (should be unchanged, nothing was saved)");
    }

    // ═══════════════════════════════════════════════════════
    //  PRECONDITIONS - THE 10-PLAN LIMIT
    // ═══════════════════════════════════════════════════════

    @Given("the machine has room for a new production plan")
    public void theMachineHasRoomForANewProductionPlan() {
        noteNumbers(page().roomForNewPlan());
    }

    @Given("the machine can take a new production plan")
    public void theMachineCanTakeANewProductionPlan() {
        page().ensureBelowLimit();
    }

    @Given("a New production plan created by automation is listed on the machine")
    public void aNewProductionPlanCreatedByAutomationIsListedOnTheMachine() {
        page().clickCell("New");
        String plan = page().oldestLedgerNewPlan(page().cards());
        page().clickListBack();
        if (plan == null) {
            noteNumbers(page().roomForNewPlan());
            plan = page().createQuickPlan(new ProductionPlanCreatePage(AppHooks.getDriver()), 0);
        }
        context.set(THAT_PLAN, plan);
    }

    @Given("the machine has exactly 10 production plans")
    public void theMachineHasExactly10ProductionPlans() {
        fillToLimit();
    }

    @Given("the machine has exactly 10 production plans, one of them a New plan created by automation")
    public void theMachineHasExactly10ProductionPlansOneOfThemANewPlanCreatedByAutomation() {
        List<Card> cards = fillToLimit();
        Assert.assertNotNull(page().oldestLedgerNewPlan(cards), "Precondition not met: none of the 10 plans on the machine is a New plan created by automation (the only plans a test may cancel). Plans listed: " + cards);
    }

    private List<Card> fillToLimit() {
        page().clickCell("New");
        List<Card> cards = page().cards();
        page().clickListBack();
        Assert.assertTrue(cards.size() <= ProductionPlanTestData.PLAN_LIMIT, "A machine should hold at most " + ProductionPlanTestData.PLAN_LIMIT + " open production plans, but its Production Plan list shows " + cards.size() + ": " + cards);
        for (int slot = cards.size(); slot < ProductionPlanTestData.PLAN_LIMIT; slot++) {
            page().createQuickPlan(new ProductionPlanCreatePage(AppHooks.getDriver()), slot);
        }
        page().clickCell("New");
        cards = page().cards();
        page().clickListBack();
        Assert.assertEquals(cards.size(), ProductionPlanTestData.PLAN_LIMIT, "Production Plan list after filling the machine up to the plan limit: plans listed");
        noteNumbers(cards);
        return cards;
    }

    // ═══════════════════════════════════════════════════════
    //  THE PLAN LIST
    // ═══════════════════════════════════════════════════════

    @Then("the Production Plan list should be displayed")
    public void theProductionPlanListShouldBeDisplayed() {
        if (!page().isListDisplayed()) Assert.fail("The machine's Production Plan list should be open but is not. On screen instead: " + page().visibleMessages());
    }

    @Then("the list breadcrumb should read {string}")
    public void theListBreadcrumbShouldRead(String crumbs) {
        Assert.assertEquals(page().breadcrumb(), crumbs, "Production Plan list: breadcrumb at the top");
    }

    @Then("the list should read {string}")
    public void theListShouldRead(String text) {
        if (!page().listText(text).equals(text)) Assert.fail("The Production Plan list should show the text \"" + text + "\" but does not. On screen: " + page().visibleMessages());
    }

    @Then("the list header count should equal the New, In Progress and On Hold cell counts")
    public void theListHeaderCountShouldEqualTheNewInProgressAndOnHoldCellCounts() {
        int cells = Integer.parseInt(noted(NOTED_COUNT + "New")) + Integer.parseInt(noted(NOTED_COUNT + "In Progress"))
                + Integer.parseInt(noted(NOTED_COUNT + "On Hold"));
        Assert.assertEquals(page().listHeaderCount(), cells, "Production Plan list: header count, against the New + In Progress + On Hold cell counts on the machine view");
    }

    @Then("the list header count should read {string}")
    public void theListHeaderCountShouldRead(String count) {
        Assert.assertEquals(String.valueOf(page().listHeaderCount()), count, "Production Plan list: header count");
    }

    @Then("every plan card should show a plan number, a status, a Job Schedule and a Job Duartion")
    public void everyPlanCardShouldShowAPlanNumberAStatusAJobScheduleAndAJobDuartion() {
        List<Card> cards = page().cards();
        Assert.assertEquals(cards.size(), page().listHeaderCount(), "Production Plan list: plan cards listed (found) against the count in the list header (expected)");
        for (Card c : cards) {
            Assert.assertTrue(c.number().matches("#JS\\w+"), "Production Plan list: every plan number should read like \"#JS...\", but a card shows \"" + c.number() + "\" (card: " + c.status() + ", " + c.schedule() + ", " + c.duration() + ")");
            Assert.assertTrue(List.of("New", "In-progress", "On Hold").contains(c.status()), "Production Plan list: plan " + c.number() + " should show the status New, In-progress or On Hold, but shows \"" + c.status() + "\"");
            Assert.assertTrue(c.schedule().matches("\\d{2} \\w{3} \\d{2} \\d{2}:\\d{2}"), "Production Plan list: Job Schedule of plan " + c.number() + " should read a date and time like \"06 Nov 26 10:00\", but reads \"" + c.schedule() + "\"");
            Assert.assertTrue(c.duration().matches("(\\d+h )?(\\d+m )?\\d+s"), "Production Plan list: Job Duartion of plan " + c.number() + " should read hours, minutes and seconds like \"1h 30m 0s\", but reads \"" + c.duration() + "\"");
        }
    }


    @Then("the list should show as many {string} plans as the noted {string} cell count")
    public void theListShouldShowAsManyPlansAsTheNotedCellCount(String status, String cell) {
        long shown = page().cards().stream().filter(c -> c.status().equals(status)).count();
        Assert.assertEquals(shown, Long.parseLong(noted(NOTED_COUNT + cell)), "Production Plan list: \"" + status + "\" plans, against the \"" + cell + "\" cell count noted on the machine view");
    }

    @Then("the number of {string} cards should equal the noted {string} cell count")
    public void theNumberOfCardsShouldEqualTheNotedCellCount(String status, String cell) {
        long shown = page().cards().stream().filter(c -> c.status().equals(status)).count();
        Assert.assertEquals(String.valueOf(shown), noted(NOTED_COUNT + cell), "Production Plan list: \"" + status + "\" cards, against the \"" + cell + "\" cell count on the machine view");
    }

    @Then("the list should end with {string}")
    public void theListShouldEndWith(String text) {
        page().cards();
        if (!page().isTextShown(text, 3)) Assert.fail("The Production Plan list should end with \"" + text + "\", but that text is not shown at its bottom. On screen: " + page().visibleMessages());
    }

    @When("User clicks the list back arrow")
    public void userClicksTheListBackArrow() {
        page().clickListBack();
    }

    @Then("the new plan should be listed as {string} for {string} at {string} with the duration {string}")
    public void theNewPlanShouldBeListedAsForAtWithTheDuration(String status, String day, String time, String duration) {
        Card card = newPlanCard();
        Assert.assertEquals(card.status(), status, "Production Plan list, plan " + card.number() + " just saved: status");
        Assert.assertEquals(card.schedule(), ProductionPlanTestData.cardValue(ProductionPlanTestData.at(day, time)), "Production Plan list, plan " + card.number() + " just saved: Job Schedule (the Schedule Start Date picked, " + day + " at " + time + ")");
        Assert.assertEquals(card.duration(), duration, "Production Plan list, plan " + card.number() + " just saved: Job Duartion (Schedule End Date minus Start Date)");
    }

    @Then("the new plan should be listed as {string} with its start and the duration between its start and end")
    public void theNewPlanShouldBeListedAsWithItsStartAndTheDurationBetweenItsStartAndEnd(String status) {
        LocalDateTime start = (LocalDateTime) context.get(ProductionPlanCreateSteps.START);
        LocalDateTime end = (LocalDateTime) context.get(ProductionPlanCreateSteps.END);
        Assert.assertNotNull(start, "Test setup problem, not an app defect: no Schedule Start Date was picked earlier in this scenario");
        Assert.assertNotNull(end, "Test setup problem, not an app defect: no Schedule End Date was picked earlier in this scenario");
        Card card = newPlanCard();
        Assert.assertEquals(card.status(), status, "Production Plan list, plan " + card.number() + " just saved: status");
        Assert.assertEquals(card.schedule(), ProductionPlanTestData.cardValue(start), "Production Plan list, plan " + card.number() + " just saved: Job Schedule (the Schedule Start Date picked, " + ProductionPlanTestData.fieldValue(start) + ")");
        Assert.assertEquals(card.duration(), ProductionPlanTestData.duration(start.withSecond(0), end), "Production Plan list, plan " + card.number() + " just saved: Job Duartion (Schedule End Date " + ProductionPlanTestData.fieldValue(end) + " minus Start Date " + ProductionPlanTestData.fieldValue(start) + ")");
    }

    @Then("exactly one new plan should be listed")
    public void exactlyOneNewPlanShouldBeListed() {
        List<String> added = newCardsNotNoted();
        Assert.assertEquals(added.size(), 1, "Production Plan list after the save: New plans that were not listed before (exactly one expected, the plan just saved): " + added);
        context.set(NEW_PLAN, added.get(0));
        ProductionPlanLedger.record(added.get(0), context.getString(ProductionPlanCreateSteps.INSTRUCTION));
    }

    @When("User opens the new plan")
    public void userOpensTheNewPlan() {
        page().openCard(newPlan());
    }

    @When("User opens that plan")
    public void userOpensThatPlan() {
        page().openCard(noted(THAT_PLAN));
    }

    @When("User swipes that plan left")
    public void userSwipesThatPlanLeft() {
        page().swipeCard(noted(THAT_PLAN));
    }

    @When("User swipes the oldest New automation plan left")
    public void userSwipesTheOldestNewAutomationPlanLeft() {
        String plan = page().oldestLedgerNewPlan(page().cards());
        Assert.assertNotNull(plan, "Precondition not met: the Production Plan list shows no New plan created by automation, and only those may be cancelled by a test");
        context.set(CANCELLED_PLAN, plan);
        context.set(THAT_PLAN, plan);
        page().swipeCard(plan);
    }

    @Then("the plan's {string} action should be visible")
    public void thePlansActionShouldBeVisible(String action) {
        Assert.assertTrue(page().isActionVisible(action), "Production Plan list: after swiping plan " + context.get(THAT_PLAN) + " left its \"" + action + "\" action should show, but it does not");
    }

    @When("User clicks the plan's {string} action")
    public void userClicksThePlansAction(String action) {
        page().clickAction(action);
    }

    // ═══════════════════════════════════════════════════════
    //  CANCEL RECORD POPUP
    // ═══════════════════════════════════════════════════════

    @Then("the cancel popup should show the plan's number")
    public void theCancelPopupShouldShowThePlansNumber() {
        Assert.assertEquals(page().cancelPopupNumber(), noted(THAT_PLAN), "Cancel Record popup: plan number shown (should be the plan that was swiped)");
    }

    @Then("the cancel popup should read {string}")
    public void theCancelPopupShouldRead(String text) {
        if (!page().isTextShown(text, 5)) Assert.fail("The Cancel Record popup of plan " + context.get(THAT_PLAN) + " should show the text \"" + text + "\", but it does not. On screen: " + page().visibleMessages());
    }

    @When("User enters {string} as the cancel reason")
    public void userEntersAsTheCancelReason(String reason) {
        page().typeCancelReason(reason);
    }

    @When("User clicks {string} on the cancel popup")
    public void userClicksOnTheCancelPopup(String button) {
        String plan = noted(THAT_PLAN);
        context.set(CANCELLED_PLAN, plan);
        context.set(CANCELLED_INSTRUCTION, ProductionPlanLedger.entries().getOrDefault(plan, ""));
        page().confirmCancel();
        ProductionPlanLedger.forget(plan);
    }

    @Then("the cancelled plan should no longer be listed")
    public void theCancelledPlanShouldNoLongerBeListed() {
        Assert.assertTrue(page().isPlanListedWithin(noted(CANCELLED_PLAN), false, 10), "The plan " + noted(CANCELLED_PLAN) + " should leave the Production Plan list within 10 s of \"Yes, Cancel\", but it is still listed");
        if (!context.contains(NOTED_NUMBERS)) return;
        Set<String> numbers = new LinkedHashSet<>(notedNumbers());
        numbers.remove(noted(CANCELLED_PLAN));
        context.set(NOTED_NUMBERS, numbers);
    }

    // ═══════════════════════════════════════════════════════
    //  VIEW PRODUCTION PLAN
    // ═══════════════════════════════════════════════════════

    @Then("the {string} screen should be displayed")
    public void theScreenShouldBeDisplayed(String title) {
        if (!page().isViewDisplayed()) Assert.fail("The \"" + title + "\" screen should be open but is not. On screen instead: " + page().visibleMessages());
    }

    @Then("the view breadcrumb should read {string}")
    public void theViewBreadcrumbShouldRead(String crumbs) {
        Assert.assertEquals(page().breadcrumb(), crumbs, viewed() + ": breadcrumb at the top");
    }

    @Then("the view should show the new plan's number")
    public void theViewShouldShowTheNewPlansNumber() {
        Assert.assertEquals(page().viewNumber(), newPlan(), "View Production Plan: plan number shown (should be the plan just saved and opened from the list)");
    }

    @Then("the view should show that plan's number")
    public void theViewShouldShowThatPlansNumber() {
        Assert.assertEquals(page().viewNumber(), noted(THAT_PLAN), "View Production Plan: plan number shown (should be the plan opened from the list)");
    }

    @Then("the view's Machine Name should read {string}")
    public void theViewsMachineNameShouldRead(String machine) {
        Assert.assertEquals(page().viewMachine(), machine, viewed() + ": Machine Name");
    }

    @Then("the view's Schedule Start Date should read {string} at {string}")
    public void theViewsScheduleStartDateShouldReadAt(String day, String time) {
        Assert.assertEquals(page().viewDate("Schedule Start Date"), ProductionPlanTestData.fieldValue(ProductionPlanTestData.at(day, time)), viewed() + ": saved Schedule Start Date (picked as " + day + " at " + time + ")");
    }

    @Then("the view's Schedule End Date should read {string} at {string}")
    public void theViewsScheduleEndDateShouldReadAt(String day, String time) {
        Assert.assertEquals(page().viewDate("Schedule End Date"), ProductionPlanTestData.fieldValue(ProductionPlanTestData.at(day, time)), viewed() + ": saved Schedule End Date (picked as " + day + " at " + time + ")");
    }

    @Then("the view's Schedule Start Date should read today at the time it was picked")
    public void theViewsScheduleStartDateShouldReadTodayAtTheTimeItWasPicked() {
        LocalDateTime start = (LocalDateTime) context.get(ProductionPlanCreateSteps.START);
        Assert.assertNotNull(start, "Test setup problem, not an app defect: no Schedule Start Date was picked earlier in this scenario");
        Assert.assertEquals(page().viewDate("Schedule Start Date"), ProductionPlanTestData.fieldValue(start), viewed() + ": saved Schedule Start Date (picked as today at the current time)");
    }

    @Then("the view's Schedule Start Date should not be changeable")
    public void theViewsScheduleStartDateShouldNotBeChangeable() {
        Assert.assertFalse(page().isViewDateChangeable("Schedule Start Date"), "The Schedule Start Date on " + viewed() + " should be read-only, but it is enabled for editing");
    }

    @Then("the view's Schedule End Date should not be changeable")
    public void theViewsScheduleEndDateShouldNotBeChangeable() {
        Assert.assertFalse(page().isViewDateChangeable("Schedule End Date"), "The Schedule End Date on " + viewed() + " should be read-only, but it is enabled for editing");
    }

    @Then("the view should show the download and share buttons")
    public void theViewShouldShowTheDownloadAndShareButtons() {
        Assert.assertTrue(page().hasDownloadAndShare(), viewed() + " should show the download and share buttons, but one or both are missing");
    }

    @Then("the view should read {string}")
    public void theViewShouldRead(String text) {
        Assert.assertEquals(page().viewDurationNote(), text, viewed() + ": allocated duration note (Schedule End Date minus Start Date)");
    }

    @Then("the view's allocated duration should match its start and end")
    public void theViewsAllocatedDurationShouldMatchItsStartAndEnd() {
        LocalDateTime start = (LocalDateTime) context.get(ProductionPlanCreateSteps.START);
        LocalDateTime end = (LocalDateTime) context.get(ProductionPlanCreateSteps.END);
        Assert.assertNotNull(start, "Test setup problem, not an app defect: no Schedule Start Date was picked earlier in this scenario");
        Assert.assertNotNull(end, "Test setup problem, not an app defect: no Schedule End Date was picked earlier in this scenario");
        Assert.assertEquals(page().viewDurationNote(), "Allocated duration is " + ProductionPlanTestData.duration(start.withSecond(0), end) + ".", viewed() + ": allocated duration note (Schedule End Date " + ProductionPlanTestData.fieldValue(end) + " minus Start Date " + ProductionPlanTestData.fieldValue(start) + ")");
    }

    @Then("the view's Products count should read {string}")
    public void theViewsProductsCountShouldRead(String count) {
        Assert.assertEquals(page().viewProductsCount(), count, viewed() + ": Products count");
    }

    @Then("the view should list the product {string} with the Target Quantity {string}")
    public void theViewShouldListTheProductWithTheTargetQuantity(String product, String target) {
        Assert.assertEquals(page().viewTarget(product), target, viewed() + ": saved Target Quantity of the product \"" + product + "\"");
    }

    @Then("the view should list the ticked product with the Target Quantity {string}")
    public void theViewShouldListTheTickedProductWithTheTargetQuantity(String target) {
        theViewShouldListTheProductWithTheTargetQuantity(noted(ProductionPlanCreateSteps.TICKED_PRODUCT), target);
    }

    @Then("the view should list the new product with the Target Quantity {string}")
    public void theViewShouldListTheNewProductWithTheTargetQuantity(String target) {
        theViewShouldListTheProductWithTheTargetQuantity(noted(ProductionPlanCreateSteps.NEW_PRODUCT), target);
    }

    @Then("the view's Raw Materials count of {string} should read {string}")
    public void theViewsRawMaterialsCountOfShouldRead(String product, String count) {
        Assert.assertEquals(page().viewRawMaterialsCount(product), count, viewed() + ": saved Raw Materials count of the product \"" + product + "\"");
    }

    @Then("the view's Raw Materials count of {string} should equal the noted raw material count")
    @SuppressWarnings("unchecked")
    public void theViewsRawMaterialsCountOfShouldEqualTheNotedRawMaterialCount(String product) {
        List<String> noted = (List<String>) context.get(ProductionPlanCreateSteps.NOTED_RAW_MATERIALS);
        Assert.assertNotNull(noted, "Test setup problem, not an app defect: the raw materials were not noted from the Raw Material List sheet earlier in this scenario");
        Assert.assertEquals(page().viewRawMaterialsCount(product), String.valueOf(noted.size()), viewed() + ": saved Raw Materials count of the product \"" + product + "\", against the raw materials noted in its Raw Material List sheet " + noted);
    }

    @Then("the view should list the ticked raw material with Serial No {string} and Quantity {string}")
    public void theViewShouldListTheTickedRawMaterialWithSerialNoAndQuantity(String serial, String quantity) {
        String rawMaterial = noted(ProductionPlanCreateSteps.TICKED_RAW_MATERIAL);
        List<String> rows = new ArrayList<>();
        for (String[] r : page().viewRawMaterialRows(rawMaterial)) rows.add(r[0] + " | " + r[1]);
        Assert.assertTrue(rows.contains(serial + " | " + quantity), viewed() + " should list the raw material \"" + rawMaterial + "\" with Serial No \"" + serial + "\" and Quantity \"" + quantity + "\", but its saved rows (Serial No | Quantity) are: " + rows);
    }

    @Then("the view should show a PDF for the ticked raw material")
    public void theViewShouldShowAPdfForTheTickedRawMaterial() {
        String rawMaterial = noted(ProductionPlanCreateSteps.TICKED_RAW_MATERIAL);
        Assert.assertTrue(page().viewShowsPdfFor(rawMaterial), viewed() + " should show the PDF attached to the raw material \"" + rawMaterial + "\", but no PDF is shown");
    }

    @Then("the view should show the plan's automation Instruction")
    public void theViewShouldShowThePlansAutomationInstruction() {
        String instruction = noted(ProductionPlanCreateSteps.INSTRUCTION);
        Assert.assertTrue(page().viewContainsText(instruction), viewed() + " should show the plan Instruction \"" + instruction + "\" typed on the form, but it does not");
    }

    @Then("the view should show the Instruction typed for {string}")
    public void theViewShouldShowTheInstructionTypedFor(String product) {
        String instruction = noted(ProductionPlanCreateSteps.PRODUCT_INSTRUCTION + product);
        Assert.assertTrue(page().viewContainsText(instruction), viewed() + " should show the Instruction typed for the product \"" + product + "\" (\"" + instruction + "\"), but it does not");
    }

    @When("User clicks the view back arrow")
    public void userClicksTheViewBackArrow() {
        page().clickViewBack();
    }

    // ═══════════════════════════════════════════════════════
    //  TEMPLATE, COMPLETED AND CANCELLED LISTS
    // ═══════════════════════════════════════════════════════

    @Then("the template list should be displayed")
    public void theTemplateListShouldBeDisplayed() {
        if (!page().isTemplateListDisplayed()) Assert.fail("The Template list should be open but is not. On screen instead: " + page().visibleMessages());
    }

    @Then("the template list should show the new Template Name")
    public void theTemplateListShouldShowTheNewTemplateName() {
        if (!page().isTemplateListDisplayed()) Assert.fail("The Template list should be open but is not. On screen instead: " + page().visibleMessages());
        String name = noted(ProductionPlanCreateSteps.TEMPLATE_NAME);
        Assert.assertTrue(page().templateListShows(name), "The Template list should show the template \"" + name + "\" saved with the plan, but it does not");
    }

    @Then("the template list should not show the typed Template Name")
    public void theTemplateListShouldNotShowTheTypedTemplateName() {
        String name = noted(ProductionPlanCreateSteps.TEMPLATE_NAME);
        Assert.assertFalse(page().templateListShows(name), "The Template list should not show \"" + name + "\" (typed, then the template switch was turned off before Submit), but it does");
    }

    @Given("the template list count is noted")
    public void theTemplateListCountIsNoted() {
        page().clickCell("Template");
        if (!page().isTemplateListDisplayed()) Assert.fail("The Template cell should open the Template list, but it did not. On screen instead: " + page().visibleMessages());
        context.set(NOTED_TEMPLATES, String.valueOf(page().templateCount()));
        page().clickListBack();
    }

    @Then("the template list count should equal the noted count")
    public void theTemplateListCountShouldEqualTheNotedCount() {
        if (!page().isTemplateListDisplayed()) Assert.fail("The Template list should be open but is not. On screen instead: " + page().visibleMessages());
        Assert.assertEquals(String.valueOf(page().templateCount()), noted(NOTED_TEMPLATES), "Template list: number of templates, against the count noted before the plan was saved (should be unchanged)");
    }

    // ═══════════════════════════════════════════════════════
    //  DASHBOARD PLAN TAB
    // ═══════════════════════════════════════════════════════

    @Then("the Plan dashboard should read {string}")
    public void thePlanDashboardShouldRead(String title) {
        Assert.assertEquals(page().planDashboardTitle(), title, "Dashboard Plan tab: title");
    }

    @When("User clicks the Plan dashboard {string} button")
    public void userClicksThePlanDashboardButton(String button) {
        page().clickPlanDashboardAdd();
    }
}
