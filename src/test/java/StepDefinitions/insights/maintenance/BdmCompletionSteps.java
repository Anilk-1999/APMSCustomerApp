package StepDefinitions.insights.maintenance;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.insights.maintenance.BdmCompletionPage;
import pageObject.insights.maintenance.BdmTestData;
import utilities.ScenarioContext;

import java.time.LocalDateTime;

/**
 * Step Definitions — complete a Breakdown (BDM): the BDM View Form, its Start screen and the completed view. Covers:
 * BdmCompletion.feature. Shared list, filter and view steps live in BdmCreateSteps.
 */
public class BdmCompletionSteps {

    private static final String NOTED_START = "BDM_NOTED_START";
    private static final String NOTED_END = "BDM_NOTED_END";
    private static final String NOTED_MEMBER = "BDM_NOTED_MEMBER";

    private final AndroidDriver driver;
    private final ScenarioContext context;
    private BdmCompletionPage completionPage;

    @SuppressWarnings("unused")
    public BdmCompletionSteps(AppHooks hooks, ScenarioContext context) {
        this.driver = AppHooks.getDriver();
        this.context = context;
    }

    private BdmCompletionPage page() {
        if (completionPage == null) completionPage = new BdmCompletionPage(driver);
        return completionPage;
    }

    private String cause() {
        String cause = context.getString(BdmCreateSteps.NOTED_CAUSE);
        Assert.assertNotNull(cause, "Test setup problem, not an app defect: this step needs the Cause of the scenario's BDM, which the scenario's Given step notes, and none was noted");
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
        String number = rq == null ? "the BDM" : "BDM #" + rq;
        return cause == null ? number : number + " with Cause \"" + cause + "\"";
    }

    private String viewForm() { return "BDM View Form of " + bdm(); }

    private String startScreen() { return "Start screen \"Breakdown Maintenance(BDM)\" (Maintenance > Upcoming > Start) of " + bdm(); }

    private String completedView() { return "Completed view \"Breakdown Maintenance\" (Maintenance > Completed > View) of " + bdm(); }

    private String seenAfterSubmit() {
        Object seen = context.get(BdmCreateSteps.SEEN_MESSAGES);
        return seen == null ? "" : " What the app showed right after Submit: " + seen + ".";
    }

    // ═══════════════════════════════════════════════════════
    //  PRECONDITION
    // ═══════════════════════════════════════════════════════

    @Given("a BDM on {string} completed today is listed in Completed > Breakdown \\(BDM)")
    public void aBdmCompletedTodayIsListed(String machine) {
        context.set(BdmCreateSteps.NOTED_CAUSE, BdmTestData.completedToday(page(), machine));
        context.set(BdmCreateSteps.NOTED_MACHINE, machine);
    }

    // ═══════════════════════════════════════════════════════
    //  BDM VIEW FORM
    // ═══════════════════════════════════════════════════════

    @Then("the View Form's {string} should read {string}")
    public void theViewFormsShouldRead(String label, String value) {
        Assert.assertEquals(page().fieldTextOnScreen(label), value, viewForm() + ": \"" + label + "\"");
    }

    @Then("the View Form's {string} should read the noted Cause")
    public void theViewFormsShouldReadTheNotedCause(String label) {
        Assert.assertEquals(page().fieldTextOnScreen(label), cause(), viewForm() + ": \"" + label + "\" (the record's Cause)");
    }

    @Then("the View Form's {string} should read the noted schedule date")
    public void theViewFormsShouldReadTheNotedScheduleDate(String label) {
        Assert.assertEquals(page().fieldTextOnScreen(label), noted(BdmCreateSteps.NOTED_SCHEDULE, "schedule date of the BDM card"), viewForm() + ": \"" + label + "\" (the schedule date its Upcoming card shows)");
    }

    @Then("the View Form's {string} should read the noted stop date")
    public void theViewFormsShouldReadTheNotedStopDate(String label) {
        Assert.assertEquals(page().fieldTextOnScreen(label), noted(BdmCreateSteps.NOTED_STOP, "stop date of the BDM card"), viewForm() + ": \"" + label + "\" (the stop date its Upcoming card shows)");
    }

    @Then("the View Form's {string} button should be visible")
    public void theViewFormsButtonShouldBeVisible(String button) {
        Assert.assertTrue(page().isViewFormStartShown(), "The " + viewForm() + " should show the \"" + button + "\" button, but it is not shown");
    }

    @When("User taps the View Form's {string}")
    public void userTapsTheViewForms(String label) {
        page().tapViewFormField(label);
    }

    @When("User clicks the View Form's Start button")
    public void userClicksTheViewFormsStartButton() {
        page().clickViewFormStart();
    }

    // ═══════════════════════════════════════════════════════
    //  START SCREEN
    // ═══════════════════════════════════════════════════════

    @Then("the Start screen's {string} should read the noted Cause")
    public void theStartScreensShouldReadTheNotedCause(String label) {
        Assert.assertEquals(page().fieldTextOnScreen(label), cause(), startScreen() + ": \"" + label + "\" (the record's Cause)");
    }

    @Then("the {string} field should be visible on the Start screen")
    public void theFieldShouldBeVisibleOnTheStartScreen(String label) {
        Assert.assertTrue(page().isFieldShownOnScreen(label), "The " + startScreen() + " should show the \"" + label + "\" field, but it is not shown");
    }

    @Then("the Start screen should list the member {string} with its delete icon")
    public void theStartScreenShouldListTheMemberWithItsDeleteIcon(String member) {
        Assert.assertTrue(page().isMemberListedWithDelete(member), "The " + startScreen() + " should list the member \"" + member + "\" under Assign Members with its delete icon, but it does not");
    }

    @Then("the Start screen should list the noted member with its delete icon")
    public void theStartScreenShouldListTheNotedMemberWithItsDeleteIcon() {
        String member = noted(NOTED_MEMBER, "member ticked in the Select Members sheet");
        Assert.assertTrue(page().isMemberListedWithDelete(member), "After \"" + member + "\" was ticked in the Select Members sheet, the " + startScreen() + " should list that member under Assign Members with its delete icon, but it does not");
    }

    @Then("the Start screen should list no member")
    public void theStartScreenShouldListNoMember() {
        Assert.assertTrue(page().hasNoMember(), "The " + startScreen() + " should list no member under Assign Members, but it still lists a member with a delete icon");
    }

    @Then("the Start screen's Assign Members {string} should be visible")
    public void theStartScreensAssignMembersShouldBeVisible(String plus) {
        Assert.assertTrue(page().isAddMemberShown(), "The " + startScreen() + " should show the Assign Members \"" + plus + "\" button, but it is not shown");
    }

    @When("User clicks the Start screen's Assign Members {string}")
    public void userClicksTheStartScreensAssignMembers(String plus) {
        page().clickAddMember();
    }

    @When("User ticks the first member in the sheet that is not {string}")
    public void userTicksTheFirstMemberInTheSheetThatIsNot(String member) {
        context.set(NOTED_MEMBER, page().tickFirstOtherMember(member));
    }

    @When("User removes the member {string} on the Start screen")
    public void userRemovesTheMemberOnTheStartScreen(String member) {
        page().removeMember(member);
    }

    @Then("the Start screen should list the activity group {string}")
    public void theStartScreenShouldListTheActivityGroup(String group) {
        Assert.assertTrue(page().isActivityGroupListed(group), "The " + startScreen() + " should list the activity group \"" + group + "\", but it does not");
    }

    @Then("the activity {string} should be ticked")
    public void theActivityShouldBeTicked(String activity) {
        Assert.assertTrue(page().isActivityTicked(activity), "On the " + startScreen() + ", the activity \"" + activity + "\" should be ticked, but its checkbox is not ticked");
    }

    @Then("the activity {string} should not be ticked")
    public void theActivityShouldNotBeTicked(String activity) {
        Assert.assertFalse(page().isActivityTicked(activity), "On the " + startScreen() + ", the activity \"" + activity + "\" should not be ticked, but its checkbox is ticked");
    }

    @When("User unticks the activity {string}")
    public void userUnticksTheActivity(String activity) {
        page().untickActivity(activity);
    }

    @Then("^the Start screen's (Additional Activities|Custom Activities) \"([^\"]*)\" should be visible$")
    public void theStartScreensPlusShouldBeVisible(String section, String plus) {
        Assert.assertTrue(page().isPlusShown(section), "The " + startScreen() + " should show the " + section + " \"" + plus + "\" button, but it is not shown");
    }

    @Then("the Start screen's image counter should read {string}")
    public void theStartScreensImageCounterShouldRead(String counter) {
        Assert.assertEquals(page().startImageCounter(), counter, startScreen() + ": Add Image counter");
    }

    @When("User adds photo {int} from the gallery on the Start screen")
    public void userAddsPhotoFromTheGalleryOnTheStartScreen(int position) {
        page().addPhotoOnStart(position);
    }

    @Then("the Start screen's {string} button should be visible")
    public void theStartScreensButtonShouldBeVisible(String button) {
        Assert.assertTrue(page().isSubmitShown(), "The " + startScreen() + " should show the \"" + button + "\" button at the bottom, but it is not shown");
    }

    @When("User clicks the Start screen's back arrow")
    public void userClicksTheStartScreensBackArrow() {
        page().clickStartBack();
    }

    @When("User opens the {string} calendar on the Start screen")
    public void userOpensTheCalendarOnTheStartScreen(String label) {
        page().openPickerOf(label);
    }

    @When("User sets the Start Date&Time to earlier today")
    public void userSetsTheStartDateTimeToEarlierToday() {
        page().pickDateTimeOf("Start Date&Time *", BdmTestData.earlierToday());
    }

    @When("^User sets the End Date&Time to today one (hour|minute) (after|before) the Start time$")
    public void userSetsTheEndDateTimeRelativeToTheStart(String unit, String side) {
        LocalDateTime start = page().startScreenStamp("Start Date&Time *");
        long amount = side.equals("after") ? 1 : -1;
        page().pickDateTimeOf("End Date&Time *", unit.equals("hour") ? start.plusHours(amount) : start.plusMinutes(amount));
    }

    @When("User sets the End Date&Time to the Start Date&Time")
    public void userSetsTheEndDateTimeToTheStartDateTime() {
        page().pickDateTimeOf("End Date&Time *", page().startScreenStamp("Start Date&Time *"));
    }

    @Then("the {string} field should read one hour after the Start Date&Time")
    public void theFieldShouldReadOneHourAfterTheStartDateTime(String label) {
        String expected = page().startScreenStamp("Start Date&Time *").plusHours(1).format(BdmTestData.STAMP);
        Assert.assertEquals(page().fieldTextOnScreen(label), expected, startScreen() + ": \"" + label + "\" (one hour after the Start Date&Time on the same screen)");
    }

    @When("^User enters the completion (Instructions|Remarks|Corrective Measure) \"([^\"]*)\"$")
    public void userEntersTheCompletion(String field, String text) {
        page().typeOnStart(field, text);
    }

    @When("^User enters completion (Remarks|Corrective Measure) of (\\d+) characters$")
    public void userEntersCompletionOfCharacters(String field, int length) {
        String text = BdmTestData.longText(length);
        page().typeOnStart(field, text);
        context.set(BdmCreateSteps.LONG_TEXT_ON_SCREEN + field, text);
    }

    @Then("the {string} field on the Start screen should hold {string}")
    public void theFieldOnTheStartScreenShouldHold(String label, String text) {
        Assert.assertEquals(page().fieldTextOnScreen(label), text, startScreen() + ": text in the \"" + label + "\" field");
    }

    @Then("the {string} field on the Start screen should hold the first {int} characters")
    public void theFieldOnTheStartScreenShouldHoldTheFirstCharacters(String label, int length) {
        String typed = noted(BdmCreateSteps.LONG_TEXT_ON_SCREEN + label, "text typed into \"" + label + "\"");
        Assert.assertEquals(page().fieldTextOnScreen(label), typed.substring(0, length), startScreen() + ": text in the \"" + label + "\" field after typing " + typed.length() + " characters (only the first " + length + " should be kept)");
    }

    @When("User notes the Start and End Date&Time on the Start screen")
    public void userNotesTheStartAndEndDateTimeOnTheStartScreen() {
        context.set(NOTED_START, page().fieldTextOnScreen("Start Date&Time *"));
        context.set(NOTED_END, page().fieldTextOnScreen("End Date&Time *"));
    }

    @When("User clicks the Start screen's Submit button")
    public void userClicksTheStartScreensSubmitButton() {
        // marked even when the call throws after its tap reached the app - a used record must leave the pool
        try { context.set(BdmCreateSteps.SEEN_MESSAGES, page().clickStartSubmitAndRead()); } finally { BdmTestData.usedUp(context.getString(BdmCreateSteps.NOTED_MACHINE), context.getString(BdmCreateSteps.NOTED_CAUSE)); }
    }

    @When("User double-taps the Start screen's Submit button")
    public void userDoubleTapsTheStartScreensSubmitButton() {
        // marked even when the call throws after its tap reached the app - a used record must leave the pool
        try { page().doubleTapStartSubmit(); } finally { BdmTestData.usedUp(context.getString(BdmCreateSteps.NOTED_MACHINE), context.getString(BdmCreateSteps.NOTED_CAUSE)); }
    }

    @Then("the Start screen should close")
    public void theStartScreenShouldClose() {
        if (!page().isStartClosed()) Assert.fail("The " + startScreen() + " should close after Submit, but it is still open." + seenAfterSubmit() + " On screen instead: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  COMPLETED CARD AND VIEW
    // ═══════════════════════════════════════════════════════

    @Then("that BDM card should show the noted End Date&Time")
    public void thatBdmCardShouldShowTheNotedEndDateTime() {
        Assert.assertEquals(page().cardDate(cause()), noted(NOTED_END, "End Date&Time of the Start screen"), "Completed Maintenance > Breakdown (BDM) tab, card of " + bdm() + ": date on the card (the End Date&Time set on the Start screen)");
    }

    @Then("that BDM card should list the noted member")
    public void thatBdmCardShouldListTheNotedMember() {
        String member = noted(NOTED_MEMBER, "member ticked in the Select Members sheet");
        Assert.assertTrue(page().cardListsMember(cause(), member), "The card of " + bdm() + " in Completed Maintenance > Breakdown (BDM) should list the member \"" + member + "\" added on the Start screen, but the card is not listed or does not show that member");
    }

    @Then("the completed view's Download button should be visible")
    public void theCompletedViewsDownloadButtonShouldBeVisible() {
        Assert.assertTrue(page().isDownloadShown(), "The " + completedView() + " should show the Download button, but it is not shown");
    }

    @Then("the completed view's Share button should be visible")
    public void theCompletedViewsShareButtonShouldBeVisible() {
        Assert.assertTrue(page().isShareShown(), "The " + completedView() + " should show the Share button, but it is not shown");
    }

    @When("User taps the completed view's Download button")
    public void userTapsTheCompletedViewsDownloadButton() {
        page().tapDownload();
    }

    @Then("the Android save screen should suggest a file name starting with {string} and ending with {string}")
    public void theAndroidSaveScreenShouldSuggestAFileName(String start, String end) {
        String name = page().saveScreenFileName();
        if (!name.startsWith(start) || !name.endsWith(end)) Assert.fail("After Download on the " + completedView() + ", Android's save screen should suggest a file named \"" + start + "...\" ending \"" + end + "\", but it suggests \"" + name + "\". On screen: " + page().visibleMessages());
    }

    @When("User taps SAVE on the Android save screen")
    public void userTapsSaveOnTheAndroidSaveScreen() {
        page().tapSaveOnSaveScreen();
    }

    @When("User taps the completed view's Share button")
    public void userTapsTheCompletedViewsShareButton() {
        page().tapShare();
    }

    @Then("the Android share sheet should be displayed")
    public void theAndroidShareSheetShouldBeDisplayed() {
        Assert.assertTrue(page().isShareSheetShown(), "After tapping Share on the " + completedView() + ", the Android share sheet should open, but it did not");
    }

    @When("User closes the Android share sheet by tapping outside it")
    public void userClosesTheAndroidShareSheetByTappingOutsideIt() {
        page().closeShareSheet();
    }

    @When("User taps the completed view's Cause")
    public void userTapsTheCompletedViewsCause() {
        page().tapCompletedCause();
    }

    @When("^User (expands|collapses) the completed view's \"([^\"]*)\" section$")
    public void userTogglesTheCompletedViewsSection(String how, String section) {
        page().toggleSection(section);
    }

    @Then("^the completed view should show the activity \"([^\"]*)\" (ticked|not ticked)$")
    public void theCompletedViewShouldShowTheActivity(String activity, String state) {
        Boolean ticked = page().isCompletedActivityTicked(activity);
        Assert.assertNotNull(ticked, "The " + completedView() + " should show the activity \"" + activity + "\" with a checkbox under Activity Groups, but the activity or its checkbox is not shown");
        Assert.assertEquals(ticked.booleanValue(), state.equals("ticked"), completedView() + ", Activity Groups: activity \"" + activity + "\" is ticked");
    }

    @Then("the Service Team Info should show {string}")
    public void theServiceTeamInfoShouldShow(String text) {
        if (!page().viewShows(text)) Assert.fail("The " + completedView() + " should show \"" + text + "\" in its Service Team Info, but it does not. On screen instead: " + page().screenLines());
    }

    @Then("the Service Team Info's {string} should read {string}")
    public void theServiceTeamInfosShouldRead(String label, String value) {
        Assert.assertEquals(page().serviceTeamValue(label), value, completedView() + ", Service Team Info: \"" + label + "\"");
    }

    @Then("^the Service Team Info's \"([^\"]*)\" should read the noted (Start|End|Schedule) Date&Time$")
    public void theServiceTeamInfosShouldReadTheNoted(String label, String which) {
        String expected = switch (which) {
            case "Start" -> noted(NOTED_START, "Start Date&Time of the Start screen");
            case "End" -> noted(NOTED_END, "End Date&Time of the Start screen");
            default -> BdmCreateSteps.notedSchedule(context);
        };
        Assert.assertEquals(page().serviceTeamValue(label), expected, completedView() + ", Service Team Info: \"" + label + "\" (the " + which + " Date&Time noted earlier in this scenario)");
    }

    @Then("^the Service Team Info's \"([^\"]*)\" should read the BDM Request Form's noted (Start|End) Date&Time$")
    public void theServiceTeamInfosShouldReadTheFormsNoted(String label, String which) {
        String expected = BdmCreateSteps.notedFormValue(context, which + " Date&Time");
        Assert.assertEquals(page().serviceTeamValue(label), expected, completedView() + ", Service Team Info: \"" + label
                + "\" (the " + which + " Date&Time given on the Serviced BDM Request Form)");
    }

    @Then("the Service Team Info should read {string}")
    public void theServiceTeamInfoShouldRead(String sentence) {
        if (!page().serviceTeamReads(sentence)) Assert.fail("The " + completedView() + " should read \"" + sentence + "\" in its Service Team Info, but no line reads that. On screen instead: " + page().screenLines());
    }

    @Then("the Service Team Info's member names should list {string}")
    public void theServiceTeamInfosMemberNamesShouldList(String member) {
        if (!page().serviceTeamLists(member)) Assert.fail("The " + completedView() + " should list \"" + member + "\" under Service Team / Member Names in its Service Team Info, but it does not. On screen instead: " + page().screenLines());
    }

    @Then("the Service Team Info's member names should list the noted member")
    public void theServiceTeamInfosMemberNamesShouldListTheNotedMember() {
        String member = noted(NOTED_MEMBER, "member ticked in the Select Members sheet");
        if (!page().serviceTeamLists(member)) Assert.fail("The " + completedView() + " should list \"" + member + "\", the member added on the Start screen, under Service Team / Member Names in its Service Team Info, but it does not. On screen instead: " + page().screenLines());
    }
}
