package StepDefinitions.insights.maintenance;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.insights.maintenance.BdmCancelPage;
import pageObject.insights.maintenance.BdmTestData;
import utilities.ScenarioContext;

import java.time.LocalDate;
import java.util.List;

/**
 * Step Definitions — cancel a Breakdown (BDM): the Cancel Record popup and the cancelled view's "Cancelled" section.
 * Covers: BdmCancel.feature. The list, filter and view steps it shares live in BdmCreateSteps.
 */
public class BdmCancelSteps {

    private final AndroidDriver driver;
    private final ScenarioContext context;
    private BdmCancelPage cancelPage;

    @SuppressWarnings("unused")
    public BdmCancelSteps(AppHooks hooks, ScenarioContext context) {
        this.driver = AppHooks.getDriver();
        this.context = context;
    }

    private BdmCancelPage page() {
        if (cancelPage == null) cancelPage = new BdmCancelPage(driver);
        return cancelPage;
    }

    private String cause() {
        String cause = context.getString(BdmCreateSteps.NOTED_CAUSE);
        Assert.assertNotNull(cause, "Test setup problem, not an app defect: this step needs the BDM that an earlier step of the scenario notes by its Cause, and none was noted");
        return cause;
    }

    private String bdm() {
        String rq = context.getString(BdmCreateSteps.NOTED_RQ);
        String cause = context.getString(BdmCreateSteps.NOTED_CAUSE);
        return "the BDM" + (rq == null ? "" : " #" + rq) + (cause == null ? "" : " with Cause \"" + cause + "\"");
    }

    private String cancelledView() {
        return "Breakdown Maintenance view (Maintenance > Cancelled > View) of " + bdm();
    }

    // ═══════════════════════════════════════════════════════
    //  PRECONDITION
    // ═══════════════════════════════════════════════════════

    @Given("a BDM on {string} cancelled today is listed in Cancelled > Breakdown \\(BDM)")
    public void aBdmCancelledTodayIsListed(String machine) {
        context.set(BdmCreateSteps.NOTED_CAUSE, BdmTestData.cancelledToday(page(), machine));
        context.set(BdmCreateSteps.NOTED_MACHINE, machine);
    }

    // ═══════════════════════════════════════════════════════
    //  CANCEL RECORD POPUP
    // ═══════════════════════════════════════════════════════

    @Then("the Cancel Record popup should show the noted request number as {string}")
    public void theCancelRecordPopupShouldShowTheNotedRequestNumberAs(String format) {
        String rq = context.getString(BdmCreateSteps.NOTED_RQ);
        Assert.assertNotNull(rq, "Test setup problem, not an app defect: the request number of the BDM card must be noted in the list before the Cancel Record popup is opened, and none was noted");
        if (!page().showsRequestNumber(rq)) Assert.fail("The Cancel Record popup opened from the card of " + bdm() + " should show the request number as \"" + format.replace("<request number>", rq) + "\", but it does not show that text. On screen instead: " + page().visibleMessages());
    }

    @Then("the Cancel Record popup should read {string}")
    public void theCancelRecordPopupShouldRead(String text) {
        if (!page().popupReads(text)) Assert.fail("The Cancel Record popup of " + bdm() + " should read \"" + text + "\", but that text is not shown. On screen instead: " + page().visibleMessages());
    }

    @Then("the Cancel Record popup's close X should be visible")
    public void theCancelRecordPopupsCloseXShouldBeVisible() {
        Assert.assertTrue(page().isCloseShown(), "The Cancel Record popup of " + bdm() + " should show its close X, but there is none");
    }

    @When("User enters the Reason to cancel {string}")
    public void userEntersTheReasonToCancel(String reason) {
        page().typeReason(reason);
    }

    @When("User enters the Reason to cancel on two lines {string} and {string}")
    public void userEntersTheReasonToCancelOnTwoLines(String first, String second) {
        page().typeReason(first + "\n" + second);
    }

    @When("^User enters a Reason to cancel of (\\d+) characters$")
    public void userEntersAReasonToCancelOfCharacters(int length) {
        String text = BdmTestData.longText(length);
        page().typeReason(text);
        context.set(BdmCreateSteps.LONG_TEXT_ON_SCREEN + "Reason to cancel *", text);
    }

    @When("User clicks {string} on the Cancel Record popup")
    public void userClicksOnTheCancelRecordPopup(String button) {
        // marked even when the call throws after its tap reached the app - a used record must leave the pool
        try { context.set(BdmCreateSteps.SEEN_MESSAGES, page().yesCancel()); } finally { BdmTestData.usedUp(context.getString(BdmCreateSteps.NOTED_MACHINE), context.getString(BdmCreateSteps.NOTED_CAUSE)); }
    }

    @When("User double-taps {string} on the Cancel Record popup")
    public void userDoubleTapsOnTheCancelRecordPopup(String button) {
        // marked even when the call throws after its tap reached the app - a used record must leave the pool
        try { page().doubleTapYesCancel(); } finally { BdmTestData.usedUp(context.getString(BdmCreateSteps.NOTED_MACHINE), context.getString(BdmCreateSteps.NOTED_CAUSE)); }
    }

    @When("User closes the Cancel Record popup with its X")
    public void userClosesTheCancelRecordPopupWithItsX() {
        page().closePopup();
    }

    @When("User taps outside the Cancel Record popup")
    public void userTapsOutsideTheCancelRecordPopup() {
        page().tapOutsidePopup();
    }

    @Then("the Cancel Record popup should be closed")
    public void theCancelRecordPopupShouldBeClosed() {
        if (!page().isPopupClosed()) Assert.fail("The Cancel Record popup of " + bdm() + " should have closed, but it is still open 10 s later. On screen instead: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  CANCELLED SECTION
    // ═══════════════════════════════════════════════════════

    private List<String> section() {
        List<String> section = page().cancelledSection();
        if (section.size() < 3) Assert.fail("The " + cancelledView() + " should show a complete \"Cancelled\" section (date and time, the user who cancelled, the reason), but it does not. On screen instead: " + page().screenLines());
        return section;
    }

    @Then("the Cancelled section should show today's date")
    public void theCancelledSectionShouldShowTodaysDate() {
        String time = section().get(0);
        if (!time.startsWith(BdmTestData.fieldDate(LocalDate.now()))) Assert.fail("The \"Cancelled\" section on the " + cancelledView() + " should be dated today, " + BdmTestData.fieldDate(LocalDate.now()) + ", but it reads \"" + time + "\"");
    }

    @Then("the Cancelled section should show the user {string}")
    public void theCancelledSectionShouldShowTheUser(String user) {
        Assert.assertEquals(section().get(1), user, cancelledView() + ", \"Cancelled\" section: user who cancelled the record");
    }

    @Then("the Cancelled section should show the reason {string}")
    public void theCancelledSectionShouldShowTheReason(String reason) {
        List<String> lines = section();
        Assert.assertEquals(String.join("\n", lines.subList(2, lines.size())), reason, cancelledView() + ", \"Cancelled\" section: reason to cancel");
    }

    @Then("the Cancelled section should show the reason {string} and {string} on two lines")
    public void theCancelledSectionShouldShowTheReasonOnTwoLines(String first, String second) {
        List<String> lines = section();
        Assert.assertEquals(lines.subList(2, lines.size()), List.of(first, second), cancelledView() + ", \"Cancelled\" section: reason to cancel, line by line (typed on two lines)");
    }

    @Then("the Cancelled section should show the 250-character reason")
    public void theCancelledSectionShouldShowThe250CharacterReason() {
        String typed = context.getString(BdmCreateSteps.LONG_TEXT_ON_SCREEN + "Reason to cancel *");
        Assert.assertNotNull(typed, "Test setup problem, not an app defect: this step needs the long Reason to cancel that an earlier step of the scenario types, and none was typed");
        List<String> lines = section();
        Assert.assertEquals(String.join(" ", lines.subList(2, lines.size())), typed.substring(0, 250), cancelledView() + ", \"Cancelled\" section: reason to cancel (the first 250 characters typed)");
    }
}
