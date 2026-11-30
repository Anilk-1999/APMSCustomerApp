package StepDefinitions.insights.maintenance;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.insights.maintenance.BdmReschedulePage;
import pageObject.insights.maintenance.BdmTestData;
import utilities.ScenarioContext;

import java.time.LocalDate;

/**
 * Step Definitions — reschedule a Breakdown (BDM): the BDM Reschedule popup, the card's new date and count, and the
 * Reschedule History of the rescheduled view. Covers: BdmReschedule.feature. Shared list, filter and view steps live in
 * BdmCreateSteps.
 */
public class BdmRescheduleSteps {

    private static final String NOTED_RESCHEDULE_DATE = "BDM_NOTED_RESCHEDULE_DATE";
    private static final String NOTED_RESCHEDULE_STOP = "BDM_NOTED_RESCHEDULE_STOP";

    private final AndroidDriver driver;
    private final ScenarioContext context;
    private BdmReschedulePage reschedulePage;

    @SuppressWarnings("unused")
    public BdmRescheduleSteps(AppHooks hooks, ScenarioContext context) {
        this.driver = AppHooks.getDriver();
        this.context = context;
    }

    private BdmReschedulePage page() {
        if (reschedulePage == null) reschedulePage = new BdmReschedulePage(driver);
        return reschedulePage;
    }

    private String cause() {
        String cause = context.getString(BdmCreateSteps.NOTED_CAUSE);
        Assert.assertNotNull(cause, "Test setup problem, not an app defect: this step needs the BDM that an earlier step of the scenario notes by its Cause, and none was noted");
        return cause;
    }

    private String noted(String key, String what) {
        String value = context.getString(key);
        Assert.assertNotNull(value, "Test setup problem, not an app defect: this step needs the " + what + " that an earlier step of the scenario notes, and none was noted");
        return value;
    }

    private String bdm() {
        String rq = context.getString(BdmCreateSteps.NOTED_RQ);
        String cause = context.getString(BdmCreateSteps.NOTED_CAUSE);
        return "the BDM" + (rq == null ? "" : " #" + rq) + (cause == null ? "" : " with Cause \"" + cause + "\"");
    }

    private String card() {
        String list = context.getString(BdmCreateSteps.CURRENT_LIST);
        String tab = context.getString(BdmCreateSteps.CURRENT_TAB);
        return (list == null ? "Maintenance list" : list) + (tab == null ? "" : " > " + tab + " tab") + ", card of " + bdm();
    }

    private String rescheduledView() {
        return "Rescheduled view (Maintenance > Rescheduled > BDM) of " + bdm();
    }

    // ═══════════════════════════════════════════════════════
    //  PRECONDITION
    // ═══════════════════════════════════════════════════════

    @Given("a BDM on {string} rescheduled today is listed in Rescheduled > Breakdown \\(BDM)")
    public void aBdmRescheduledTodayIsListed(String machine) {
        context.set(BdmCreateSteps.NOTED_CAUSE, BdmTestData.rescheduled(page(), machine));
        context.set(BdmCreateSteps.NOTED_MACHINE, machine);
    }

    // ═══════════════════════════════════════════════════════
    //  BDM RESCHEDULE POPUP
    // ═══════════════════════════════════════════════════════

    @Then("the BDM Reschedule popup should show the noted request number as {string}")
    public void theBdmReschedulePopupShouldShowTheNotedRequestNumberAs(String format) {
        String rq = context.getString(BdmCreateSteps.NOTED_RQ);
        Assert.assertNotNull(rq, "Test setup problem, not an app defect: the request number of the BDM card must be noted in the list before the BDM Reschedule popup is opened, and none was noted");
        if (!page().showsRequestNumber(rq)) Assert.fail("The BDM Reschedule popup opened from the card of " + bdm() + " should show the request number as \"" + format.replace("<request number>", rq) + "\", but it does not show that text. On screen instead: " + page().visibleMessages());
    }

    @Then("the BDM Reschedule popup should show {string} as its {string}")
    public void theBdmReschedulePopupShouldShowAsIts(String value, String label) {
        Assert.assertEquals(page().viewValue(label), value, "BDM Reschedule popup of " + bdm() + ": \"" + label + "\"");
    }

    @Then("the BDM Reschedule popup should show the noted Cause as its {string}")
    public void theBdmReschedulePopupShouldShowTheNotedCauseAsIts(String label) {
        Assert.assertEquals(page().viewValue(label), cause(), "BDM Reschedule popup of " + bdm() + ": \"" + label + "\" (the Cause of the BDM the popup was opened for)");
    }

    @Then("the BDM Reschedule popup should show the noted schedule date as its {string}")
    public void theBdmReschedulePopupShouldShowTheNotedScheduleDateAsIts(String label) {
        Assert.assertEquals(page().viewValue(label), noted(BdmCreateSteps.NOTED_SCHEDULE, "schedule date"), "BDM Reschedule popup of " + bdm() + ": \"" + label + "\" (the schedule date its card showed in the list)");
    }

    @Then("the BDM Reschedule popup's close X should be visible")
    public void theBdmReschedulePopupsCloseXShouldBeVisible() {
        Assert.assertTrue(page().isCloseShown(), "The BDM Reschedule popup of " + bdm() + " should show its close X, but there is none");
    }

    @When("User opens the {string} calendar in the popup")
    public void userOpensTheCalendarInThePopup(String label) {
        page().openPickerOf(label);
    }

    @When("^User sets the Reschedule Date to (today|tomorrow|the day after tomorrow|in \\d+ days)$")
    public void userSetsTheRescheduleDateTo(String when) {
        LocalDate day = BdmTestData.day(when);
        page().pickDateOf("Reschedule Date *", day);
        context.set(NOTED_RESCHEDULE_DATE, BdmTestData.fieldDate(day));
    }

    @When("^User sets the reschedule Maintenance Stop Date & Time to (today|tomorrow|the day after tomorrow|in \\d+ days)$")
    public void userSetsTheRescheduleStopTo(String when) {
        page().pickDateOf("Maintenance Stop Date & Time *", BdmTestData.day(when));
        context.set(NOTED_RESCHEDULE_STOP, page().fieldTextOnScreen("Maintenance Stop Date & Time *"));
    }

    @When("User enters the reschedule Remarks {string}")
    public void userEntersTheRescheduleRemarks(String remarks) {
        page().typeRemarks(remarks);
    }

    @When("^User enters reschedule Remarks of (\\d+) characters$")
    public void userEntersRescheduleRemarksOfCharacters(int length) {
        String text = BdmTestData.longText(length);
        page().typeRemarks(text);
        context.set(BdmCreateSteps.LONG_TEXT_ON_SCREEN + "Remarks *", text);
    }

    @When("User clicks {string} on the BDM Reschedule popup")
    public void userClicksOnTheBdmReschedulePopup(String button) {
        // marked even when the call throws after its tap reached the app - a used record must leave the pool
        try { context.set(BdmCreateSteps.SEEN_MESSAGES, page().update()); } finally { BdmTestData.rescheduledOnce(context.getString(BdmCreateSteps.NOTED_MACHINE), context.getString(BdmCreateSteps.NOTED_CAUSE)); }
    }

    @When("User double-taps {string} on the BDM Reschedule popup")
    public void userDoubleTapsOnTheBdmReschedulePopup(String button) {
        // marked even when the call throws after its tap reached the app - a used record must leave the pool
        try { page().doubleTapUpdate(); } finally { BdmTestData.rescheduledOnce(context.getString(BdmCreateSteps.NOTED_MACHINE), context.getString(BdmCreateSteps.NOTED_CAUSE)); }
    }

    @When("User closes the BDM Reschedule popup with its X")
    public void userClosesTheBdmReschedulePopupWithItsX() {
        page().closePopup();
    }

    @When("User taps outside the BDM Reschedule popup")
    public void userTapsOutsideTheBdmReschedulePopup() {
        page().tapOutsidePopup();
    }

    @Then("the BDM Reschedule popup should be closed")
    public void theBdmReschedulePopupShouldBeClosed() {
        if (!page().isPopupClosed()) Assert.fail("The BDM Reschedule popup of " + bdm() + " should have closed, but it is still open 10 s later. On screen instead: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  THE CARD AND THE VIEW
    // ═══════════════════════════════════════════════════════

    @Then("that BDM card should show the noted Reschedule Date at 00:00")
    public void thatBdmCardShouldShowTheNotedRescheduleDateAt0000() {
        Assert.assertEquals(page().cardDate(cause()), noted(NOTED_RESCHEDULE_DATE, "Reschedule Date") + " 00:00", card() + ": schedule date (the Reschedule Date picked, at 00:00)");
    }

    @Then("that BDM card should read {string} the noted reschedule Maintenance Stop Date & Time")
    public void thatBdmCardShouldReadTheNotedRescheduleStop(String prefix) {
        String stop = BdmTestData.withTime(noted(NOTED_RESCHEDULE_STOP, "reschedule Maintenance Stop Date & Time"));
        Assert.assertEquals(page().cardStopDate(cause()), stop, card() + ": date after \"" + prefix + "\" (the Maintenance Stop Date & Time picked in the BDM Reschedule popup; blank when the card has no such line)");
    }

    @Then("^that BDM card should show a reschedule count (one|two) more than noted$")
    public void thatBdmCardShouldShowARescheduleCountMoreThanNoted(String more) {
        Object before = context.get(BdmCreateSteps.NOTED_RESCHEDULE_COUNT);
        Assert.assertNotNull(before, "Test setup problem, not an app defect: this step needs the reschedule count of the BDM card that an earlier step of the scenario notes, and none was noted");
        Assert.assertEquals(page().cardRescheduleCount(cause()), (int) before + (more.equals("one") ? 1 : 2), card() + ": reschedule count \"(n/5)\", " + more + " more than the " + before + " noted before (0 when the card shows no count)");
    }

    @Then("the view's {string} should read the noted Reschedule Date at 00:00")
    public void theViewsShouldReadTheNotedRescheduleDateAt0000(String label) {
        Assert.assertEquals(page().viewValue(label), noted(NOTED_RESCHEDULE_DATE, "Reschedule Date") + " 00:00", rescheduledView() + ": \"" + label + "\" (the Reschedule Date picked, at 00:00)");
    }

    private BdmReschedulePage.HistoryEntry latest() {
        BdmReschedulePage.HistoryEntry entry = page().latestHistoryEntry();
        if (entry == null) Assert.fail("The " + rescheduledView() + " should show a complete Reschedule History entry (Scheduled and Rescheduled To dates, the user, date and time, remarks), but none is shown. On screen instead: " + page().screenLines());
        return entry;
    }

    @Then("the latest reschedule entry should show the noted schedule date as {string}")
    public void theLatestRescheduleEntryShouldShowTheNotedScheduleDateAs(String label) {
        Assert.assertEquals(latest().valueAbove(label), BdmCreateSteps.notedSchedule(context), rescheduledView() + ", latest Reschedule History entry: \"" + label + "\" date (the schedule date the BDM had before this reschedule)");
    }

    @Then("the latest reschedule entry should show the noted Reschedule Date at 00:00 as {string}")
    public void theLatestRescheduleEntryShouldShowTheNotedRescheduleDateAs(String label) {
        Assert.assertEquals(latest().valueAbove(label), noted(NOTED_RESCHEDULE_DATE, "Reschedule Date") + " 00:00", rescheduledView() + ", latest Reschedule History entry: \"" + label + "\" date (the Reschedule Date picked, at 00:00)");
    }

    @Then("the latest reschedule entry should be by {string}")
    public void theLatestRescheduleEntryShouldBeBy(String user) {
        Assert.assertEquals(latest().by(), user, rescheduledView() + ", latest Reschedule History entry: user who rescheduled");
    }

    @Then("the latest reschedule entry should be dated today")
    public void theLatestRescheduleEntryShouldBeDatedToday() {
        String when = latest().when();
        Assert.assertTrue(when.startsWith(BdmTestData.fieldDate(LocalDate.now())), "The latest Reschedule History entry on the " + rescheduledView() + " should be dated today, " + BdmTestData.fieldDate(LocalDate.now()) + ", but it reads \"" + when + "\"");
    }

    @Then("the latest reschedule entry should show the remarks {string}")
    public void theLatestRescheduleEntryShouldShowTheRemarks(String remarks) {
        Assert.assertEquals(latest().remarks(), remarks, rescheduledView() + ", latest Reschedule History entry: remarks");
    }
}
