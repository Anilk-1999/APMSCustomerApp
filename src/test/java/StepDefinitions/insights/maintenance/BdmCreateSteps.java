package StepDefinitions.insights.maintenance;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.insights.maintenance.BdmCreatePage;
import pageObject.insights.maintenance.BdmTestData;
import utilities.ScenarioContext;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Step Definitions — Breakdown (BDM) maintenance request (Insights > Maintenance > Maintenance Tracker).
 * Covers: BdmCreation.feature. Each step is one page call and, for a check, one assertion; the work is in
 * BdmCreatePage.
 */
public class BdmCreateSteps {

    static final String NOTED_VALUES = "BDM_NOTED_VALUES";
    static final String NOTED_CAUSE = "BDM_NOTED_CAUSE";
    static final String CURRENT_LIST = "BDM_CURRENT_LIST";
    static final String CURRENT_TAB = "BDM_CURRENT_TAB";
    static final String SEEN_MESSAGES = "BDM_SEEN_MESSAGES";

    private final AndroidDriver driver;
    private final ScenarioContext context;
    private BdmCreatePage bdmPage;

    @SuppressWarnings("unused")
    public BdmCreateSteps(AppHooks hooks, ScenarioContext context) {
        this.driver = AppHooks.getDriver();
        this.context = context;
    }

    private BdmCreatePage page() {
        if (bdmPage == null) bdmPage = new BdmCreatePage(driver);
        return bdmPage;
    }

    private static LocalDate day(String when) { return BdmTestData.day(when); }

    @SuppressWarnings("unchecked")
    private Map<String, String> noted() {
        Object values = context.get(NOTED_VALUES);
        Assert.assertNotNull(values, "Test setup problem, not an app defect: this step compares against the values noted from the BDM Request Form, and no values were noted earlier in this scenario");
        return (Map<String, String>) values;
    }

    private String notedCause() {
        String cause = context.getString(NOTED_CAUSE);
        Assert.assertNotNull(cause, "Test setup problem, not an app defect: this step needs the Cause of the scenario's BDM, and no Cause was entered or noted earlier in this scenario");
        return cause;
    }

    private String thatBdm() {
        String rq = context.getString(NOTED_RQ);
        String cause = context.getString(NOTED_CAUSE);
        return "the BDM" + (rq == null ? "" : " #" + rq) + (cause == null ? "" : " with the Cause \"" + cause + "\"");
    }

    private String listName() {
        String list = context.getString(CURRENT_LIST) == null ? "Maintenance" : context.getString(CURRENT_LIST);
        String tab = context.getString(CURRENT_TAB);
        return tab == null ? list + " list" : list + " > " + tab + " tab";
    }

    // ═══════════════════════════════════════════════════════
    //  NAVIGATION — tracker
    // ═══════════════════════════════════════════════════════

    @Then("the Maintenance Tracker should be displayed")
    public void theMaintenanceTrackerShouldBeDisplayed() {
        if (!page().isTrackerDisplayed()) Assert.fail("The Maintenance Tracker with its + button should be open, but it is not. On screen instead: " + page().visibleMessages());
    }

    @Then("the Maintenance Tracker should read {string}")
    public void theMaintenanceTrackerShouldRead(String text) {
        Assert.assertEquals(page().trackerDescription(), text, "Maintenance Tracker: description under its title");
    }

    @Then("the {string} tracker tile should be visible with its count")
    public void theTrackerTileShouldBeVisibleWithItsCount(String tile) {
        int count = page().trackerTileCount(tile);
        Assert.assertTrue(count >= 0, "The Maintenance Tracker should show the \"" + tile + "\" tile with its count, but the tile is missing or shows no count");
    }

    @Then("the Maintenance Tracker {string} button should be visible")
    public void theMaintenanceTrackerButtonShouldBeVisible(String button) {
        Assert.assertTrue(page().isTrackerAddVisible(), "The Maintenance Tracker should show its \"" + button + "\" button, but it is not shown");
    }

    @When("User clicks the Maintenance Tracker {string} button")
    public void userClicksTheMaintenanceTrackerButton(String button) {
        page().clickTrackerAdd();
    }

    @When("User clicks the {string} tracker tile")
    public void userClicksTheTrackerTile(String tile) {
        page().clickTrackerTile(tile);
        context.set(CURRENT_LIST, List.of("Completed", "Cancelled", "Rescheduled").contains(tile) ? tile + " Maintenance" : tile);
    }

    // ═══════════════════════════════════════════════════════
    //  NAVIGATION — Active Machines route
    // ═══════════════════════════════════════════════════════

    @When("User scrolls to the machine's Maintenance Tracker")
    public void userScrollsToTheMachinesMaintenanceTracker() {
        page().scrollToMachineTracker();
    }

    @Then("the machine's Maintenance Tracker should read {string}")
    public void theMachinesMaintenanceTrackerShouldRead(String text) {
        Assert.assertEquals(page().machineTrackerDescription(), text, "Machine view, Maintenance Tracker: description under its title");
    }

    @Then("the machine's {string} maintenance card should be visible with its count")
    public void theMachinesMaintenanceCardShouldBeVisibleWithItsCount(String card) {
        Assert.assertTrue(page().machineTrackerCardCount(card) >= 0, "The machine view's Maintenance Tracker should show the \"" + card + "\" card with its count, but the card is missing or shows no count");
    }

    @When("User clicks the machine's Maintenance Tracker {string} button")
    public void userClicksTheMachinesMaintenanceTrackerButton(String button) {
        page().clickMachineTrackerAdd();
    }

    // ═══════════════════════════════════════════════════════
    //  SELECT REQUEST FORM AND SHEETS
    // ═══════════════════════════════════════════════════════

    @Then("the {string} sheet should be displayed")
    public void theSheetShouldBeDisplayed(String title) {
        boolean shown = title.equals("Select Request Form") ? page().isRequestSheetDisplayed() : page().isSheetDisplayed(title);
        if (!shown) Assert.fail("The \"" + title + "\" sheet should be open, but it is not. On screen instead: " + page().visibleMessages());
    }

    @Then("the {string} sheet should be closed")
    public void theSheetShouldBeClosed(String title) {
        Assert.assertTrue(page().isRequestSheetClosed(), "The \"" + title + "\" sheet should be closed, but it is still open");
    }

    @When("User closes the Select Request Form sheet with its X")
    public void userClosesTheSelectRequestFormSheetWithItsX() {
        page().closeRequestSheet();
    }

    @Then("the request form option {string} should read {string}")
    public void theRequestFormOptionShouldRead(String option, String text) {
        Assert.assertEquals(page().requestOptionDescription(option), text, "Select Request Form sheet: description under the \"" + option + "\" option");
    }

    @When("User chooses the {string} request form")
    public void userChoosesTheRequestForm(String form) {
        page().chooseRequestForm(form);
    }

    // ═══════════════════════════════════════════════════════
    //  BDM REQUEST FORM — structure
    // ═══════════════════════════════════════════════════════

    @Then("the {string} screen should be displayed")
    public void theScreenShouldBeDisplayed(String title) {
        boolean shown = title.equals("BDM Request Form") ? page().isBdmFormDisplayed() : page().isViewDisplayed(title);
        if (!shown) Assert.fail("The \"" + title + "\" screen should be open, but it is not. On screen instead: " + page().visibleMessages());
    }

    @Then("the BDM breadcrumb should read {string} > {string}")
    public void theBdmBreadcrumbShouldRead(String first, String second) {
        Assert.assertTrue(page().isBreadcrumbShown(first, second), "The breadcrumb at the top of the screen should read \"" + first + "\" > \"" + second + "\", but it does not");
    }

    @Then("the {string} mode should be selected")
    public void theModeShouldBeSelected(String mode) {
        Assert.assertTrue(page().isModeSelected(mode), "On the BDM Request Form the \"" + mode + "\" radio should be selected, but it is not");
    }

    @Then("the {string} mode should not be selected")
    public void theModeShouldNotBeSelected(String mode) {
        Assert.assertFalse(page().isModeSelected(mode), "On the BDM Request Form the \"" + mode + "\" radio should not be selected, but it is");
    }

    @When("User selects the {string} mode")
    public void userSelectsTheMode(String mode) {
        page().selectMode(mode);
    }

    @Then("the {string} dropdown should be visible")
    public void theDropdownShouldBeVisible(String label) {
        Assert.assertTrue(page().isMachineDropdownVisible(), "The BDM Request Form should show the \"" + label + "\" dropdown, but no dropdown with that label is shown");
    }

    @Then("the {string} field should be visible")
    public void theFieldShouldBeVisible(String label) {
        Assert.assertTrue(page().isFieldVisible(label), "The BDM Request Form should show the \"" + label + "\" field, but no field with that label is shown");
    }

    @Then("the Maintenance Stop section should read {string}")
    public void theMaintenanceStopSectionShouldRead(String text) {
        Assert.assertTrue(page().isFormTextShown(text), "The Maintenance Stop section of the BDM Request Form should read \"" + text + "\", but that text is not on the form");
    }

    @Then("the Maintenance Activities section should read {string}")
    public void theMaintenanceActivitiesSectionShouldRead(String text) {
        Assert.assertTrue(page().isFormTextShown(text), "The Maintenance Activities section of the BDM Request Form should read \"" + text + "\", but that text is not on the form");
    }

    @Then("the {string} section should be visible with its {string} button")
    public void theSectionShouldBeVisibleWithItsButton(String section, String button) {
        Assert.assertTrue(page().isSectionWithAddShown(section), "The BDM Request Form should show the \"" + section + "\" section with its \"" + button + "\" button, but the section or its button is missing");
    }

    @Then("the {string} button should be visible with {string}")
    public void theButtonShouldBeVisibleWith(String button, String counter) {
        Assert.assertTrue(page().isAddImageShown(), "The BDM Request Form should show the \"" + button + "\" button, but it is not shown");
        Assert.assertEquals(page().imageCounter(), counter, "BDM Request Form: image counter next to \"" + button + "\"");
    }

    @Then("the BDM Submit button should be visible")
    public void theBdmSubmitButtonShouldBeVisible() {
        Assert.assertTrue(page().isSubmitVisible(), "The BDM Request Form should show its Submit button, but there is none");
    }

    @When("User clicks the BDM form back arrow")
    public void userClicksTheBdmFormBackArrow() {
        page().clickFormBack();
    }

    @Then("the BDM Request Form should still be displayed")
    public void theBdmRequestFormShouldStillBeDisplayed() {
        Assert.assertTrue(page().isFormStillDisplayed(), "The BDM Request Form should still be open, but it is no longer shown");
    }

    // ═══════════════════════════════════════════════════════
    //  BDM REQUEST FORM — filling
    // ═══════════════════════════════════════════════════════

    @When("User selects {string} in the Machine Name dropdown")
    public void userSelectsInTheMachineNameDropdown(String machine) {
        page().selectMachine(machine);
    }

    @Then("the BDM Request Form's End Date&Time should read one hour after its Start Date&Time")
    public void theBdmRequestFormsEndDateTimeShouldReadOneHourAfterItsStart() {
        String start = page().fieldText("Start Date&Time *");
        String expected = java.time.LocalDateTime.parse(start, BdmTestData.STAMP).plusHours(1).format(BdmTestData.STAMP);
        Assert.assertEquals(page().fieldText("End Date&Time *"), expected, "BDM Request Form (Serviced): End Date&Time, one hour after the Start Date&Time \"" + start + "\" on the form");
    }

    @Then("the Machine Name dropdown should not offer {string}")
    public void theMachineNameDropdownShouldNotOffer(String machine) {
        if (page().machineDropdownOffers(machine)) Assert.fail("The BDM Request Form's Machine Name list should not offer \"" + machine + "\" (its license is inactive), but it does");
    }

    @Then("the Machine Name dropdown should offer {string}")
    public void theMachineNameDropdownShouldOffer(String machine) {
        if (!page().machineDropdownOffers(machine)) Assert.fail("The BDM Request Form's Machine Name list should offer \"" + machine + "\", but it does not");
    }

    @Then("the Machine Name should be fixed to {string}")
    public void theMachineNameShouldBeFixedTo(String machine) {
        Assert.assertEquals(page().machineNameFieldText(), machine, "BDM Request Form opened from the machine view: the Machine Name field (the machine already chosen, no dropdown)");
    }

    @Then("the Machine Name dropdown should show {string}")
    public void theMachineNameDropdownShouldShow(String machine) {
        Assert.assertEquals(page().machineDropdownText(), "Machine Name * " + machine, "BDM Request Form: Machine Name dropdown, its label and the chosen machine");
    }

    @Then("no {string} error should be shown")
    public void noErrorShouldBeShown(String error) {
        Assert.assertFalse(page().isMessageShown(error, 1), "The BDM Request Form should not show the error \"" + error + "\", but it does");
    }

    @When("^User sets the (Reporting Date&Time|Schedule Date&Time|Maintenance Stop Date & Time|Start Date&Time|End Date&Time) to (today at the current time|tomorrow|the day after tomorrow)$")
    public void userSetsTheDateTimeTo(String field, String when) {
        page().setDateTimeOnScreen(field + " *", day(when));
    }

    @Then("^the (Reporting Date&Time|Schedule Date&Time|Maintenance Stop Date & Time|Start Date&Time|End Date&Time) should show (today's|tomorrow's|the day after tomorrow's) date$")
    public void theDateTimeShouldShowDate(String field, String when) {
        if (!page().fieldShowsDay(field + " *", day(when))) Assert.fail("The BDM Request Form's " + field + " should show " + when + " date, " + BdmTestData.fieldDate(day(when)) + ", but it shows \"" + page().fieldText(field + " *") + "\"");
    }

    @When("User sets the Duration to {int} day {int} hour {int} min")
    public void userSetsTheDurationTo(int days, int hours, int minutes) {
        page().setDuration(days, hours, minutes);
    }

    @Then("the Duration field should show {string}")
    public void theDurationFieldShouldShow(String duration) {
        Assert.assertEquals(page().fieldText("Duration *"), duration, "BDM Request Form: Duration field");
    }

    @When("User enters a new BDM Cause")
    public void userEntersANewBdmCause() {
        String cause = "AUTO BDM " + System.currentTimeMillis() % 100000000;
        page().typeInField("Cause *", cause);
        context.set(NOTED_CAUSE, cause);
    }

    @Then("the Cause field should hold the entered Cause")
    public void theCauseFieldShouldHoldTheEnteredCause() {
        Assert.assertEquals(page().fieldText("Cause *"), notedCause(), "BDM Request Form: Cause field, against the Cause entered earlier");
    }

    @When("User enters BDM Instructions {string}")
    public void userEntersBdmInstructions(String text) {
        page().typeInField("Instructions", text);
    }

    @When("User adds the member {string}")
    public void userAddsTheMember(String name) {
        page().addMember(name);
    }

    @When("User adds the activity group {string}")
    public void userAddsTheActivityGroup(String name) {
        page().addActivityGroup(name);
    }

    @When("User adds the additional activity {string}")
    public void userAddsTheAdditionalActivity(String name) {
        page().addAdditionalActivity(name);
    }

    @When("User adds the custom activity {string}")
    public void userAddsTheCustomActivity(String text) {
        page().addCustomActivity(text);
    }

    @Then("^the (member|activity group|additional activity|custom activity) \"([^\"]*)\" should be listed under (Assign Members|Activity Groups|Additional Activities|Custom Activities)$")
    public void shouldBeListedUnder(String kind, String name, String section) {
        Assert.assertTrue(page().isListedOnForm(name), "The BDM Request Form should list the " + kind + " \"" + name + "\" under " + section + ", but it is not on the form");
    }

    @When("User adds photo {int} from the gallery")
    public void userAddsPhotoFromTheGallery(int position) {
        page().addPhotoFromGallery(position);
    }

    @Then("the image counter should read {string}")
    public void theImageCounterShouldRead(String counter) {
        Assert.assertEquals(page().imageCounter(), counter, "BDM Request Form: image counter next to Add Image");
    }

    // ═══════════════════════════════════════════════════════
    //  SUBMIT, MESSAGES, ERRORS
    // ═══════════════════════════════════════════════════════

    @When("User notes every value on the BDM Request Form")
    public void userNotesEveryValueOnTheBdmRequestForm() {
        Map<String, String> values = page().noteFormValues();
        context.set(NOTED_VALUES, values);
        System.out.println("[BdmCreateSteps] noted: " + values);
    }

    @When("User clicks the BDM Submit button")
    public void userClicksTheBdmSubmitButton() {
        page().clickSubmit();
    }

    @Then("the BDM Request Form should close")
    public void theBdmRequestFormShouldClose() {
        context.set(SEEN_MESSAGES, page().awaitSaveAndMessages());
        if (!page().isFormClosed()) Assert.fail("After Submit, " + thatBdm() + " should be saved and the BDM Request Form should close, but the form is still open 20 s later." + messagesSeenWhileClosing() + " On screen instead: " + page().visibleMessages());
    }

    @SuppressWarnings("unchecked")
    private boolean seenWhileClosing(String text) {
        Object seen = context.get(SEEN_MESSAGES);
        return seen != null && ((List<String>) seen).stream().anyMatch(m -> m.equals(text) || m.contains(text));
    }

    @SuppressWarnings("unchecked")
    private String messagesSeenWhileClosing() {
        Object seen = context.get(SEEN_MESSAGES);
        if (seen == null) return "";
        java.util.Set<String> shown = new java.util.LinkedHashSet<>((List<String>) seen);
        return " Messages the app showed while the form or popup was closing: " + (shown.isEmpty() ? "none" : String.join(" | ", shown)) + ".";
    }

    @Then("the BDM banner should read {string} and {string}")
    public void theBdmBannerShouldReadAnd(String title, String message) {
        if (!(seenWhileClosing(message) || page().isMessageShown(message, 6))) Assert.fail("The app should show the banner \"" + title + "\" with \"" + message + "\", but no \"" + message + "\" appeared."
                + messagesSeenWhileClosing() + " On screen instead: " + page().visibleMessages());
        Assert.assertTrue(seenWhileClosing(title) || page().isMessageShown(title, 2), "The banner \"" + message + "\" should carry the title \"" + title + "\", but no \"" + title + "\" was shown." + messagesSeenWhileClosing());
        page().rememberBanner(message);
    }

    @Then("the BDM banner should read {string}")
    public void theBdmBannerShouldRead(String message) {
        if (!(seenWhileClosing(message) || page().isMessageShown(message, 6))) Assert.fail("The app should show the banner \"" + message + "\", but it did not appear."
                + messagesSeenWhileClosing() + " On screen instead: " + page().visibleMessages());
        page().rememberBanner(message);
    }

    @When("User taps the BDM banner")
    public void userTapsTheBdmBanner() {
        page().tapBanner();
    }

    @Then("the BDM banner should be dismissed")
    public void theBdmBannerShouldBeDismissed() {
        Assert.assertTrue(page().isBannerDismissed(), "Tapping the banner should dismiss it, but the banner is still shown");
    }

    @Then("the Machine Name dropdown should show the error {string}")
    public void theMachineNameDropdownShouldShowTheError(String error) {
        Assert.assertEquals(page().machineDropdownText(), error, "BDM Request Form: Machine Name dropdown with its validation message");
    }

    @Then("the {string} field should show the error {string}")
    public void theFieldShouldShowTheError(String label, String error) {
        Assert.assertEquals(page().fieldErrorOnScreen(label), error, "\"" + label + "\" field: validation message under it");
    }

    // ═══════════════════════════════════════════════════════
    //  CONFIRMATION ALERT
    // ═══════════════════════════════════════════════════════

    @Then("the {string} popup should be displayed")
    public void thePopupShouldBeDisplayed(String title) {
        boolean shown = title.equals("Confirmation Alert") ? page().isConfirmationDisplayed() : page().isPopupDisplayed(title);
        if (!shown) Assert.fail("The \"" + title + "\" popup should be open, but it is not. On screen instead: " + page().visibleMessages());
    }

    @Then("the Confirmation Alert should read {string}")
    public void theConfirmationAlertShouldRead(String text) {
        Assert.assertEquals(page().confirmationMessage(), text, "Confirmation Alert: message");
    }

    @When("User clicks {string} on the Confirmation Alert")
    public void userClicksOnTheConfirmationAlert(String button) {
        page().confirmYesExit();
    }

    @When("User closes the Confirmation Alert with its X")
    public void userClosesTheConfirmationAlertWithItsX() {
        page().closeConfirmation();
    }

    // ═══════════════════════════════════════════════════════
    //  CALENDARS AND DURATION
    // ═══════════════════════════════════════════════════════

    @When("^User opens the (Reporting Date&Time|Schedule Date&Time|Maintenance Stop Date & Time|Start Date&Time|End Date&Time) calendar$")
    public void userOpensTheCalendar(String field) {
        page().openCalendar(field + " *");
    }

    @Then("^(today|yesterday|tomorrow) should be (enabled|disabled) in the calendar$")
    public void dayShouldBeInTheCalendar(String when, String state) {
        Assert.assertEquals(page().isDayEnabled(day(when)), state.equals("enabled"), "Calendar: " + when + " (" + BdmTestData.fieldDate(day(when)) + ") can be picked");
    }

    @When("User cancels the calendar")
    public void userCancelsTheCalendar() {
        page().cancelCalendar();
    }

    @When("User opens the Duration popup")
    public void userOpensTheDurationPopup() {
        page().openDurationPopup();
    }

    @Then("the {string} popup should show {string}, {string} and {string}")
    public void thePopupShouldShowAnd(String popup, String days, String hours, String minutes) {
        Assert.assertEquals(page().durationDrumReadings(), List.of(days, hours, minutes), popup + " popup: day, hour and min drum readings");
    }

    @When("User sets the duration drums to {int} day {int} hour {int} min")
    public void userSetsTheDurationDrumsTo(int days, int hours, int minutes) {
        page().setDurationDrums(days, hours, minutes);
    }

    @When("User clicks Apply in the Select Duration popup")
    public void userClicksApplyInTheSelectDurationPopup() {
        page().applyDuration();
    }

    @Then("the Duration should be refused")
    public void theDurationShouldBeRefused() {
        Assert.assertFalse(page().isDurationPopupClosed(3), "Apply in the Select Duration popup should refuse the duration and keep the popup open, but the popup closed and took the duration");
        System.out.println("[BdmCreateSteps] refusal on screen: " + page().visibleMessages());
    }

    @When("User closes the Select Duration popup with its X")
    public void userClosesTheSelectDurationPopupWithItsX() {
        page().closeDurationPopup();
    }

    @Then("the Duration field should be empty")
    public void theDurationFieldShouldBeEmpty() {
        Assert.assertEquals(page().fieldText("Duration *"), "", "BDM Request Form: Duration should be empty");
    }

    // ═══════════════════════════════════════════════════════
    //  SHEETS' "+" POPUPS, IMAGE OPTIONS
    // ═══════════════════════════════════════════════════════

    @When("User opens the Activity Groups sheet")
    public void userOpensTheActivityGroupsSheet() {
        page().openActivityGroupsSheet();
    }

    @When("User opens the Additional Activities sheet")
    public void userOpensTheAdditionalActivitiesSheet() {
        page().openAdditionalActivitiesSheet();
    }

    @When("User clicks the sheet's {string} button")
    public void userClicksTheSheetsButton(String button) {
        page().clickSheetAdd();
    }

    @Then("the {string} field should be visible in the popup")
    public void theFieldShouldBeVisibleInThePopup(String hint) {
        Assert.assertTrue(page().isFieldShownOnScreen(hint) || page().isPopupFieldShown(hint), "The popup should show the \"" + hint + "\" field, but it does not");
    }

    @Then("the {string} section should be visible in the popup")
    public void theSectionShouldBeVisibleInThePopup(String label) {
        Assert.assertTrue(page().isPopupLabelShown(label), "The popup should show the \"" + label + "\" section, but it does not");
    }

    @Then("the {string} switch should be visible in the popup")
    public void theSwitchShouldBeVisibleInThePopup(String label) {
        Assert.assertTrue(page().isPopupLabelShown(label), "The popup should show the \"" + label + "\" label, but it does not");
        Assert.assertTrue(page().isSwitchShown(), "The popup should show the \"" + label + "\" switch, but there is no switch");
    }

    @When("User closes the popup with its X")
    public void userClosesThePopupWithItsX() {
        page().closePopup();
    }

    @When("User dismisses the sheet")
    public void userDismissesTheSheet() {
        page().dismissSheet();
    }

    @When("User clicks the Add Image button")
    public void userClicksTheAddImageButton() {
        page().clickAddImage();
    }

    @Then("the image options should offer {string}")
    public void theImageOptionsShouldOffer(String option) {
        Assert.assertTrue(page().isImageOptionShown(option), "The Add Image options should offer \"" + option + "\", but they do not");
    }

    @When("User dismisses the image options")
    public void userDismissesTheImageOptions() {
        page().dismissImageOptions();
    }

    // ═══════════════════════════════════════════════════════
    //  LISTS AND READ-BACK
    // ═══════════════════════════════════════════════════════

    @Then("the {string} maintenance list should be displayed")
    public void theMaintenanceListShouldBeDisplayed(String title) {
        if (!page().isListDisplayed(title)) Assert.fail("The \"" + title + "\" list should be open, but it is not. On screen instead: " + page().visibleMessages());
    }

    @Then("the list should read {string}")
    public void theListShouldRead(String text) {
        Assert.assertEquals(page().listDescription(context.getString(CURRENT_LIST)), text, context.getString(CURRENT_LIST) + " list: description under its title");
    }

    @Then("the completed list should show its {string}")
    public void theCompletedListShouldShowIts(String label) {
        Assert.assertTrue(page().completedRange().startsWith(label + " "), "The Completed Maintenance list should show its \"" + label + "\", but it does not");
    }

    @Then("the {string} tab should be visible with its count")
    public void theTabShouldBeVisibleWithItsCount(String tab) {
        Assert.assertTrue(page().tabCount(context.getString(CURRENT_LIST), tab) >= 0, "The " + context.getString(CURRENT_LIST) + " list should show the \"" + tab + "\" tab with its count, but the tab is missing or shows no count");
    }

    @When("User clicks the maintenance list back arrow")
    public void userClicksTheMaintenanceListBackArrow() {
        page().clickListBack();
    }

    @When("User notes the {string} tracker tile count")
    public void userNotesTheTrackerTileCount(String tile) {
        int count = page().trackerTileCount(tile);
        Assert.assertTrue(count >= 0, "The Maintenance Tracker should show the \"" + tile + "\" tile with its count, but the tile is missing or shows no count");
        context.set("BDM_TILE_" + tile, count);
    }

    @Then("the {string} tracker tile count should be one more than noted")
    public void theTrackerTileCountShouldBeOneMoreThanNoted(String tile) {
        Assert.assertEquals(page().trackerTileCount(tile), (int) context.get("BDM_TILE_" + tile) + 1, "Maintenance Tracker: \"" + tile + "\" tile count, against the count noted earlier plus one");
    }

    @When("User notes the {word} {string} count")
    public void userNotesTheCount(String tile, String tab) {
        context.set("BDM_TAB_" + tile + tab, page().countInList(tile, tab));
    }

    @When("User opens the {string} tab")
    public void userOpensTheTab(String tab) {
        page().openTab(context.getString(CURRENT_LIST), tab);
        context.set(CURRENT_TAB, tab);
    }

    @Then("the {string} tab should be selected")
    public void theTabShouldBeSelected(String tab) {
        Assert.assertTrue(page().isTabSelected(context.getString(CURRENT_LIST), tab), "The " + context.getString(CURRENT_LIST) + " list should have the \"" + tab + "\" tab selected, but that tab is not selected");
    }

    @Then("the {word} {string} count should be one more than noted")
    public void theCountShouldBeOneMoreThanNoted(String tile, String tab) {
        Assert.assertEquals(page().tabCount(context.getString(CURRENT_LIST), tab), (int) context.get("BDM_TAB_" + tile + tab) + 1,
                tile + " list: \"" + tab + "\" tab count, against the count noted earlier plus one");
    }

    @Then("the {word} {string} count should be as noted")
    public void theCountShouldBeAsNoted(String tile, String tab) {
        Assert.assertEquals(page().countInList(tile, tab), (int) context.get("BDM_TAB_" + tile + tab), tile + " list: \"" + tab + "\" tab count, against the count noted earlier");
    }

    @Then("a BDM card with the noted Cause should be listed")
    public void aBdmCardWithTheNotedCauseShouldBeListed() {
        Assert.assertNotNull(page().bdmCardWith(notedCause()), "The " + listName() + " should show a BDM card with the Cause \"" + notedCause() + "\", but no such card is listed");
    }

    @Then("that BDM card should show {string}")
    public void thatBdmCardShouldShow(String text) {
        String card = page().bdmCardText(notedCause());
        Assert.assertTrue(card.contains(text), "On the " + listName() + ", the card of " + thatBdm() + " should show \"" + text + "\", but " + (card.isEmpty() ? "no such card is listed" : "the card reads \"" + card + "\""));
    }

    @Then("that BDM card should show the noted Schedule Date&Time")
    public void thatBdmCardShouldShowTheNotedScheduleDateTime() {
        String schedule = noted().get("Schedule Date&Time");
        Assert.assertTrue(page().bdmCardText(notedCause()).contains(schedule), "On the " + listName() + ", the card of " + thatBdm() + " should show the Schedule Date&Time \"" + schedule + "\" given on the BDM Request Form, but it does not");
    }

    @Then("that BDM card should read {string} the noted Maintenance Stop Date & Time")
    public void thatBdmCardShouldReadTheNotedMaintenanceStop(String prefix) {
        String expected = prefix + " " + noted().get("Maintenance Stop Date & Time") + ".";
        Assert.assertEquals(page().stopNoticeUnder(notedCause()), expected, listName() + ", card of " + thatBdm() + ": stop notice, with the Maintenance Stop Date & Time given on the BDM Request Form");
    }

    @When("User opens that BDM card")
    public void userOpensThatBdmCard() {
        page().openBdmCard(notedCause());
    }

    @Then("^the BDM view should show the noted (Machine Name|Reporting Date&Time|Schedule Date&Time|Duration|Maintenance Stop Date & Time|Cause|Instructions|Start Date&Time|End Date&Time|Remarks|Corrective Measure)$")
    public void theBdmViewShouldShowTheNoted(String field) {
        String value = noted().get(field);
        Assert.assertNotNull(value, "Test setup problem, not an app defect: no " + field + " was noted from the BDM Request Form earlier in this scenario");
        Assert.assertTrue(page().bdmViewText().contains(value), "The view of " + thatBdm() + " should show the " + field + " \"" + value + "\" given on the BDM Request Form, but it does not");
    }

    @Then("the BDM view's \"Date & Time\" should show today's date")
    public void theBdmViewsDateTimeShouldShowTodaysDate() {
        String today = BdmTestData.fieldDate(LocalDate.now());
        Assert.assertTrue(page().bdmViewText().contains(today), "The view of " + thatBdm() + " should show today's date " + today + " as its \"Date & Time\", but that date is not in the view");
    }

    @Then("^the BDM view should show the noted (member|activity group|additional activity|custom activity) \"([^\"]*)\"$")
    public void theBdmViewShouldShowTheNotedItem(String kind, String name) {
        if (kind.equals("member")) {
            List<String> members = page().viewMembers();
            Assert.assertTrue(members.contains(name), "The view of " + thatBdm() + " should list the member \"" + name
                    + "\" under Assign Members, but it lists " + members);
            return;
        }
        Assert.assertTrue(page().bdmViewText().contains(name), "The view of " + thatBdm() + " should show the " + kind + " \"" + name + "\" added on the BDM Request Form, but it does not");
    }

    @Then("the BDM view should show {int} image")
    public void theBdmViewShouldShowImage(int images) {
        Assert.assertTrue(page().bdmViewText().contains(images + "/10"), "The view of " + thatBdm() + " should show " + images + " image(s) as \"" + images + "/10\", but it does not");
    }

    // ═══════════════════════════════════════════════════════
    //  FORM EDGE CASES — new groups, rows, double Submit, drums, limits, images
    // ═══════════════════════════════════════════════════════

    private static final String NEW_GROUP = "BDM_NEW_ACTIVITY_GROUP";
    private static final String NEW_ACTIVITY = "BDM_NEW_ACTIVITY";
    private static final String LONG_TEXT = "BDM_LONG_TEXT_";

    @Then("no Confirmation Alert should appear")
    public void noConfirmationAlertShouldAppear() {
        Assert.assertTrue(page().isConfirmationAbsent(), "The back arrow with nothing entered should close the screen without asking, but a Confirmation Alert appeared");
    }

    @When("User opens the Assign Members sheet")
    public void userOpensTheAssignMembersSheet() {
        page().openMembersSheet();
    }

    @When("User taps Select All in the sheet")
    public void userTapsSelectAllInTheSheet() {
        page().tapSelectAllInSheet();
    }

    @When("User submits the sheet")
    public void userSubmitsTheSheet() {
        page().submitSheet();
    }

    @When("User searches the sheet for {string}")
    public void userSearchesTheSheetFor(String text) {
        page().searchSheet(text);
    }

    @Then("the sheet should list {string}")
    public void theSheetShouldList(String name) {
        Assert.assertTrue(page().doesSheetList(name), "The sheet should list \"" + name + "\", but it does not");
    }

    @Then("the sheet should not list {string}")
    public void theSheetShouldNotList(String name) {
        Assert.assertFalse(page().doesSheetListNow(name), "The sheet should not list \"" + name + "\", but it does");
    }

    // ── New activity group / activity from a sheet's "+" ────────────────────────────────────────────────────────

    @When("User enters a new activity group Form Name in the popup")
    public void userEntersANewActivityGroupFormNameInThePopup() {
        String name = "AUTO BDM AG " + BdmTestData.stamp();
        page().typeInPopup("Form Name", name);
        context.set(NEW_GROUP, name);
    }

    @When("User enters the Form Description {string} in the popup")
    public void userEntersTheFormDescriptionInThePopup(String text) {
        page().typeInPopup("Form Description", text);
    }

    @When("User adds the activity {string} to the popup's Activity Checklist")
    public void userAddsTheActivityToThePopupsActivityChecklist(String activity) {
        page().addToPopupChecklist(activity);
    }

    @Then("the popup's Activity Checklist should list {string}")
    public void thePopupsActivityChecklistShouldList(String activity) {
        Assert.assertTrue(page().doesPopupChecklistList(activity), "The Add Activity Group popup's Activity Checklist should list \"" + activity + "\", but it does not");
    }

    @When("User enters a new Activity Name in the popup")
    public void userEntersANewActivityNameInThePopup() {
        String name = "AUTO BDM ACT " + BdmTestData.stamp();
        page().typeInPopup("Activity Name", name);
        context.set(NEW_ACTIVITY, name);
    }

    @When("User enters the Description {string} in the popup")
    public void userEntersTheDescriptionInThePopup(String text) {
        page().typeInPopup("Description", text);
    }

    @When("User submits the popup")
    public void userSubmitsThePopup() {
        page().submitPopup();
    }

    private String created(String kind) {
        String name = context.getString(kind.equals("activity group") ? NEW_GROUP : NEW_ACTIVITY);
        Assert.assertNotNull(name, "Test setup problem, not an app defect: no new " + kind + " was created earlier in this scenario");
        return name;
    }

    @Then("^the sheet should list the new (activity group|activity)$")
    public void theSheetShouldListTheNew(String kind) {
        Assert.assertTrue(page().doesSheetFind(created(kind)), "The sheet should list the new " + kind + " \"" + created(kind)
                + "\" saved in its popup, but neither its first screen nor its search by that exact name shows it");
    }

    @When("^User picks the new (activity group|activity) in the sheet$")
    public void userPicksTheNewInTheSheet(String kind) {
        page().tickInSheet(created(kind));
    }

    @Then("^the new (activity group|activity) should be listed under (Activity Groups|Additional Activities)$")
    public void theNewShouldBeListedUnder(String kind, String section) {
        Assert.assertTrue(page().isListedOnForm(created(kind)), "The BDM Request Form should list the new " + kind + " \"" + created(kind) + "\" under " + section + ", but it is not on the form");
    }

    @Then("^the BDM view should show the new (activity group|activity)$")
    public void theBdmViewShouldShowTheNew(String kind) {
        Assert.assertTrue(page().bdmViewText().contains(created(kind)), "The view of " + thatBdm() + " should show the new " + kind + " \"" + created(kind) + "\" it was saved with, but it does not");
    }

    // ── Serviced texts, typed values ─────────────────────────────────────────────────────────────────────────────

    @When("User enters BDM Remarks {string}")
    public void userEntersBdmRemarks(String text) {
        page().typeInField("Remarks", text);
    }

    @When("User enters BDM Corrective Measure {string}")
    public void userEntersBdmCorrectiveMeasure(String text) {
        page().typeInField("Corrective Measure", text);
    }

    @Then("^the (Instructions|Remarks|Corrective Measure) field should hold \"([^\"]*)\"$")
    public void theFieldShouldHold(String field, String text) {
        Assert.assertEquals(page().fieldText(field), text, "BDM Request Form: " + field + " field");
    }

    @When("User enters the BDM Cause {string}")
    public void userEntersTheBdmCause(String cause) {
        page().typeInField("Cause *", cause);
        context.set(NOTED_CAUSE, cause);
    }

    @Then("the {string} field should show an error")
    public void theFieldShouldShowAnError(String label) {
        String error = page().fieldErrorOnScreen(label);
        System.out.println("[BdmCreateSteps] \"" + label + "\" error: \"" + error + "\"");
        Assert.assertFalse(error.isEmpty(), "The \"" + label + "\" field should show a validation message, but it shows none");
    }

    @Then("^the (Reporting Date&Time|Schedule Date&Time|Maintenance Stop Date & Time|Start Date&Time|End Date&Time|Cause) field should be empty$")
    public void theFieldShouldBeEmpty(String field) {
        Assert.assertEquals(page().fieldText(field + " *"), "", "BDM Request Form: " + field + " should be empty");
    }

    @When("User sets the Schedule Date&Time to today one hour before the Reporting time")
    public void userSetsTheScheduleToTodayOneHourBeforeTheReportingTime() {
        page().setTodayOneHourBefore("Schedule Date&Time *", "Reporting Date&Time *");
    }

    @Then("the Machine Name dropdown should show the message {string}")
    public void theMachineNameDropdownShouldShowTheMessage(String message) {
        if (!page().doesMachineDropdownShow(message)) Assert.fail("For the chosen machine the BDM Request Form should show \"" + message + "\" in the Machine Name dropdown or a banner, but it shows neither. The Machine Name dropdown reads instead: \"" + page().machineDropdownText() + "\"");
    }

    // ── Rows, removal ────────────────────────────────────────────────────────────────────────────────────────────

    @Then("^no (member|activity group) should be listed under (Assign Members|Activity Groups)$")
    public void noRowShouldBeListedUnder(String kind, String section) {
        Assert.assertTrue(page().hasNoRows(kind), "The BDM Request Form should list no " + kind + " under " + section + ", but at least one is listed there");
    }

    @When("^User removes the (member|activity group|additional activity|custom activity) \"([^\"]*)\" with its delete icon$")
    public void userRemovesWithItsDeleteIcon(String kind, String name) {
        page().removeRow(kind, name);
    }

    @Then("^the (member|activity group|additional activity|custom activity) \"([^\"]*)\" should not be listed under (Assign Members|Activity Groups|Additional Activities|Custom Activities)$")
    public void shouldNotBeListedUnder(String kind, String name, String section) {
        Assert.assertTrue(page().isNotListedOnForm(name), "The " + kind + " \"" + name + "\" should no longer be listed under " + section + " on the BDM Request Form, but it is still there");
    }

    @When("User removes the added image")
    public void userRemovesTheAddedImage() {
        page().removeFirstImage();
    }

    // ── Submit twice, one card ───────────────────────────────────────────────────────────────────────────────────

    @When("User double-taps the BDM Submit button")
    public void userDoubleTapsTheBdmSubmitButton() {
        page().doubleTapSubmit();
    }

    @Then("no BDM card with the noted Cause should be listed")
    public void noBdmCardWithTheNotedCauseShouldBeListed() {
        Assert.assertEquals(page().countBdmCardsWith(notedCause()), 0, listName() + ": BDM cards with the Cause \"" + notedCause() + "\" (none expected)");
    }

    @Then("exactly one BDM card with the noted Cause should be listed")
    public void exactlyOneBdmCardWithTheNotedCauseShouldBeListed() {
        Assert.assertEquals(page().countBdmCardsWith(notedCause()), 1, listName() + ": BDM cards with the Cause \"" + notedCause() + "\" (exactly one expected)");
    }

    // ── Duration drums, long texts, counters ─────────────────────────────────────────────────────────────────────

    @When("^User enters (?:a )?BDM (Cause|Instructions|Remarks|Corrective Measure) of (\\d+) characters$")
    public void userEntersTextOfCharacters(String field, int length) {
        String text = BdmTestData.longText(length);
        page().typeInField(field.equals("Cause") ? "Cause *" : field, text);
        context.set(LONG_TEXT + field, text);
    }

    @Then("^the (Cause|Instructions) field should hold all (\\d+) characters$")
    public void theFieldShouldHoldAllCharacters(String field, int length) {
        String typed = context.getString(LONG_TEXT + field);
        Assert.assertEquals(page().fieldText(field.equals("Cause") ? "Cause *" : field), typed.substring(0, length), "BDM Request Form: " + field + " field after typing " + typed.length() + " characters (all of them should be kept)");
    }

    @Then("^the (Cause|Instructions) field should hold the first (\\d+) characters$")
    public void theFieldShouldHoldTheFirstCharacters(String field, int length) {
        String typed = context.getString(LONG_TEXT + field);
        Assert.assertEquals(page().fieldText(field.equals("Cause") ? "Cause *" : field), typed.substring(0, length), "BDM Request Form: " + field + " field after typing " + typed.length() + " characters (only the first " + length + " should be kept)");
    }

    @Then("the {string} counter should read {string}")
    public void theCounterShouldRead(String field, String counter) {
        Assert.assertEquals(page().fieldCounter(field), counter, "BDM Request Form: character counter of the " + field + " field");
    }

    // ── Images at the limit ──────────────────────────────────────────────────────────────────────────────────────

    @When("User adds photos {int} to {int} from the gallery")
    public void userAddsPhotosFromTheGallery(int first, int last) {
        page().addPhotosFromGallery(first, last);
    }

    @When("User tries to add another image")
    public void userTriesToAddAnotherImage() {
        context.set(SEEN_MESSAGES, page().tryAddingAnotherPhoto());
    }

    // ── Waiting for data ─────────────────────────────────────────────────────────────────────────────────────────

    @When("User adds activities that add up to {int}")
    public void userAddsActivitiesThatAddUpTo(int count) {
        throw new io.cucumber.java.PendingException("Needs test data from the user: activities (and groups) that add up to " + count);
    }

    // ═══════════════════════════════════════════════════════
    //  SHARED BY CANCEL, RESCHEDULE AND COMPLETION
    // ═══════════════════════════════════════════════════════

    static final String NOTED_MACHINE = "BDM_NOTED_MACHINE";
    static final String NOTED_RQ = "BDM_NOTED_RQ";
    static final String NOTED_SCHEDULE = "BDM_NOTED_SCHEDULE";
    static final String NOTED_STOP = "BDM_NOTED_STOP";
    static final String NOTED_RESCHEDULE_COUNT = "BDM_NOTED_RESCHEDULE_COUNT";
    static final String NOTED_RANGE = "BDM_NOTED_RANGE";
    static final String NOTED_MACHINE_COUNT = "BDM_NOTED_MACHINE_COUNT";
    static final String LONG_TEXT_ON_SCREEN = "BDM_LONG_TEXT_ON_SCREEN_";

    private String noted(String key, String what) {
        String value = context.getString(key);
        Assert.assertNotNull(value, "Test setup problem, not an app defect: no " + what + " was noted earlier in this scenario");
        return value;
    }

    // ── Preconditions ────────────────────────────────────────────────────────────────────────────────────────────

    @Given("a new Schedule BDM is created on {string} with the member {string} and the activity group {string}")
    public void aNewScheduleBdmIsCreatedOn(String machine, String member, String group) {
        String cause = BdmTestData.newCause();
        context.set(NOTED_VALUES, page().createNotedScheduleBdm(machine, member, group, cause));
        context.set(NOTED_CAUSE, cause);
        context.set(NOTED_MACHINE, machine);
    }

    @Given("a Schedule BDM on {string} is listed in Upcoming > Breakdown \\(BDM)")
    public void aScheduleBdmIsListedInUpcoming(String machine) {
        context.set(NOTED_CAUSE, BdmTestData.upcoming(page(), machine));
        context.set(NOTED_MACHINE, machine);
    }

    // ── Cards ────────────────────────────────────────────────────────────────────────────────────────────────────

    @When("User notes the request number of that BDM card")
    public void userNotesTheRequestNumberOfThatBdmCard() {
        String rq = page().cardRequestNumber(notedCause());
        Assert.assertTrue(rq.matches("RQ\\w+"), "On the " + listName() + ", the BDM card with the Cause \"" + notedCause() + "\" should show a request number like \"#RQ26A0054\", but it shows \"" + rq + "\"");
        context.set(NOTED_RQ, rq);
    }

    @When("User notes the schedule date of that BDM card")
    public void userNotesTheScheduleDateOfThatBdmCard() {
        String date = page().cardDate(notedCause());
        Assert.assertTrue(date.matches("\\d{2} \\w{3} \\d{4} \\d{2}:\\d{2}"), "On the " + listName() + ", the card of " + thatBdm() + " should show its schedule date like \"07 Nov 2026 10:00\", but it shows \"" + date + "\"");
        context.set(NOTED_SCHEDULE, date);
    }

    @When("User notes the stop date of that BDM card")
    public void userNotesTheStopDateOfThatBdmCard() {
        String stop = page().cardStopDate(notedCause());
        Assert.assertTrue(stop.matches("\\d{2} \\w{3} \\d{4} \\d{2}:\\d{2}"), "On the " + listName() + ", the card of " + thatBdm() + " should read \"Machine will stop on\" with a date like \"08 Nov 2026 23:59\", but " + (stop.isEmpty() ? "the card has no stop notice" : "it shows \"" + stop + "\""));
        context.set(NOTED_STOP, stop);
    }

    @When("User notes the reschedule count of that BDM card")
    public void userNotesTheRescheduleCountOfThatBdmCard() {
        context.set(NOTED_RESCHEDULE_COUNT, page().cardRescheduleCount(notedCause()));
    }

    @Then("that BDM card should show the noted request number")
    public void thatBdmCardShouldShowTheNotedRequestNumber() {
        Assert.assertEquals(page().cardRequestNumber(notedCause()), noted(NOTED_RQ, "request number"), listName() + ", BDM card with the Cause \"" + notedCause() + "\": request number, against the number noted earlier");
    }

    @Then("that BDM card should show the noted schedule date")
    public void thatBdmCardShouldShowTheNotedScheduleDate() {
        Assert.assertEquals(page().cardDate(notedCause()), noted(NOTED_SCHEDULE, "schedule date"), listName() + ", card of " + thatBdm() + ": schedule date, against the date noted earlier");
    }

    @Then("that BDM card should show the noted reschedule count")
    public void thatBdmCardShouldShowTheNotedRescheduleCount() {
        Assert.assertEquals(page().cardRescheduleCount(notedCause()), (int) context.get(NOTED_RESCHEDULE_COUNT), listName() + ", card of " + thatBdm() + ": reschedule count (n/5), against the count noted earlier");
    }

    @Then("that BDM card should list the member {string}")
    public void thatBdmCardShouldListTheMember(String member) {
        Assert.assertTrue(page().cardListsMember(notedCause(), member), "On the " + listName() + ", the card of " + thatBdm() + " should list the member \"" + member + "\", but it does not");
    }

    @When("^User swipes that BDM card from (right to left|left to right)$")
    public void userSwipesThatBdmCard(String direction) {
        page().swipeCard(notedCause(), direction.equals("right to left"));
    }

    @Then("that BDM card should show the {string} action")
    public void thatBdmCardShouldShowTheAction(String action) {
        Assert.assertTrue(page().isCardActionShown(notedCause(), action, 3), "After the swipe, the card of " + thatBdm() + " on the " + listName() + " should show the \"" + action + "\" action, but it does not");
    }

    @Then("that BDM card should not show the {string} action")
    public void thatBdmCardShouldNotShowTheAction(String action) {
        Assert.assertFalse(page().isCardActionShown(notedCause(), action, 1), "The card of " + thatBdm() + " on the " + listName() + " should not show the \"" + action + "\" action, but it does");
    }

    @When("User clicks the maintenance list back arrow if one is shown")
    public void userClicksTheMaintenanceListBackArrowIfOneIsShown() {
        page().clickListBackIfShown();
    }

    @When("User clicks the machine's {string} maintenance card")
    public void userClicksTheMachinesMaintenanceCard(String label) {
        page().clickMachineTrackerCard(label);
        context.set(CURRENT_LIST, label);
    }

    // ── The list: search, every card, counts ─────────────────────────────────────────────────────────────────────

    @When("User searches the maintenance list for {string}")
    public void userSearchesTheMaintenanceListFor(String text) {
        page().searchList(context.getString(CURRENT_LIST), text);
    }

    @When("User searches the maintenance list for the noted Cause")
    public void userSearchesTheMaintenanceListForTheNotedCause() {
        page().searchList(context.getString(CURRENT_LIST), notedCause());
    }

    @When("User searches the maintenance list for the noted request number")
    public void userSearchesTheMaintenanceListForTheNotedRequestNumber() {
        page().searchList(context.getString(CURRENT_LIST), noted(NOTED_RQ, "request number"));
    }

    @When("User clears the maintenance list search")
    public void userClearsTheMaintenanceListSearch() {
        page().clearListSearch(context.getString(CURRENT_LIST));
    }

    @Then("no cards should be listed")
    public void noCardsShouldBeListed() {
        Assert.assertTrue(page().isListEmpty(), "The " + listName() + " should show no cards and read \"No results found\", but cards are still shown or \"No results found\" is missing");
    }

    @Then("the list should show {string}")
    public void theListShouldShow(String text) {
        Assert.assertTrue(page().isListTextShown(text), "The " + listName() + " should show \"" + text + "\", but it does not");
    }

    @Then("the list should show the {string} label")
    public void theListShouldShowTheLabel(String label) {
        Assert.assertTrue(page().isListLabelShown(label), "The " + listName() + " should show the \"" + label + "\" label, but it does not");
    }

    @Then("the list's filter button should be visible")
    public void theListsFilterButtonShouldBeVisible() {
        Assert.assertTrue(page().isListFilterShown(context.getString(CURRENT_LIST)), "The " + context.getString(CURRENT_LIST) + " list should show its filter button, but it does not");
    }

    @Then("the list's search field should show {string}")
    public void theListsSearchFieldShouldShow(String hint) {
        Assert.assertEquals(page().listSearchHint(context.getString(CURRENT_LIST)), hint, context.getString(CURRENT_LIST) + " list: hint in the search field");
    }

    @Then("every listed card should show {string}")
    public void everyListedCardShouldShow(String text) {
        List<String> cards = page().listedCards();
        int tabCount = currentTabCount();
        Assert.assertEquals(cards.isEmpty(), tabCount == 0, listName() + ": the tab count reads " + tabCount + " and " + cards.size() + " cards are listed; \"no cards listed\" (found) against \"tab count is 0\" (expected)");
        Assert.assertEquals(BdmCreatePage.cardsWithout(cards, text), List.of(), listName() + ": listed cards that do not show \"" + text + "\" (none expected)");
    }

    @Then("every listed card should show one of {string} and {string}")
    public void everyListedCardShouldShowOneOf(String first, String second) {
        List<String> cards = page().listedCards();
        Assert.assertFalse(cards.isEmpty(), "The " + listName() + " should show at least one card with \"" + first + "\" or \"" + second + "\" to check, but it shows no cards");
        Assert.assertEquals(BdmCreatePage.cardsWithout(cards, first, second), List.of(), listName() + ": listed cards that show neither \"" + first + "\" nor \"" + second + "\" (none expected)");
    }

    @Then("every listed card should be a {string} card")
    public void everyListedCardShouldBeACard(String type) {
        List<String> cards = page().listedCards();
        int tabCount = currentTabCount();
        Assert.assertEquals(cards.isEmpty(), tabCount == 0, listName() + ": the tab count reads " + tabCount + " and " + cards.size() + " cards are listed; \"no cards listed\" (found) against \"tab count is 0\" (expected)");
        Assert.assertEquals(BdmCreatePage.cardsNotOfType(cards, type), List.of(), listName() + ": listed cards that are not \"" + type + "\" cards (none expected)");
    }

    private int currentTabCount() {
        String tab = context.getString(CURRENT_TAB) == null ? "Breakdown (BDM)" : context.getString(CURRENT_TAB);
        return page().tabCount(context.getString(CURRENT_LIST), tab);
    }

    @Then("the {string} tab count should equal the cards listed")
    public void theTabCountShouldEqualTheCardsListed(String tab) {
        Assert.assertEquals(page().settledTabCount(context.getString(CURRENT_LIST), tab), page().listedCards().size(), context.getString(CURRENT_LIST) + " list: count on the \"" + tab + "\" tab (found) against the cards listed under it (expected)");
    }

    @When("User notes the {string} tab count")
    public void userNotesTheTabCount(String tab) {
        int count = page().settledTabCount(context.getString(CURRENT_LIST), tab);
        Assert.assertTrue(count >= 0, "The " + context.getString(CURRENT_LIST) + " list should show the \"" + tab + "\" tab with its count, but the tab is missing or shows no count");
        context.set("BDM_TAB_COUNT_" + tab, count);
    }

    @Then("the {string} tab count should be as noted")
    public void theTabCountShouldBeAsNoted(String tab) {
        Assert.assertEquals(page().settledTabCount(context.getString(CURRENT_LIST), tab), (int) context.get("BDM_TAB_COUNT_" + tab), context.getString(CURRENT_LIST) + " list: \"" + tab + "\" tab count, against the count noted earlier");
    }

    @Then("the {string} tab count should equal the noted machine count")
    public void theTabCountShouldEqualTheNotedMachineCount(String tab) {
        Assert.assertEquals(page().settledTabCount(context.getString(CURRENT_LIST), tab), (int) context.get(NOTED_MACHINE_COUNT),
                context.getString(CURRENT_LIST) + " list: \"" + tab + "\" tab count after filtering by the machine, against the machine's record count noted in the Filters sheet");
    }

    // ── Filters sheet and its date range ─────────────────────────────────────────────────────────────────────────

    @When("User clicks the list's filter button")
    public void userClicksTheListsFilterButton() {
        page().openFilters(context.getString(CURRENT_LIST));
    }

    @Then("the Filters sheet should be closed")
    public void theFiltersSheetShouldBeClosed() {
        Assert.assertTrue(page().isFiltersClosed(), "The Filters sheet should be closed, but it is still open");
    }

    @Then("the Filters sheet should show the {string} category with {string}")
    public void theFiltersSheetShouldShowTheCategoryWith(String category, String count) {
        Assert.assertEquals(page().filterCategoryCount(category), count, "Filters sheet: selection count of the \"" + category + "\" category");
    }

    @Then("the Filters sheet should not show the {string} category")
    public void theFiltersSheetShouldNotShowTheCategory(String category) {
        Assert.assertNull(page().filterCategoryCount(category), "The Filters sheet should not offer a \"" + category + "\" category, but it does");
    }

    @Then("the {string} category should be open")
    public void theCategoryShouldBeOpen(String category) {
        Assert.assertTrue(page().isFilterCategoryOpen(category), "The Filters sheet should have the \"" + category + "\" category open, but it is not open");
    }

    @When("User opens the {string} category in the Filters sheet")
    public void userOpensTheCategoryInTheFiltersSheet(String category) {
        page().openFilterCategory(category);
    }

    @Then("the Filters sheet should list {string} with its record count")
    public void theFiltersSheetShouldListWithItsRecordCount(String option) {
        Assert.assertTrue(page().filterOptionCount(option) >= 1, "The Filters sheet should list \"" + option + " (n)\" with a record count of 1 or more, but it does not list it or its count is 0");
    }

    @When("User notes the record count of {string} in the Filters sheet")
    public void userNotesTheRecordCountOfInTheFiltersSheet(String option) {
        int count = page().filterOptionCount(option);
        Assert.assertTrue(count >= 0, "The Filters sheet should list \"" + option + "\" with its record count, but it does not list it");
        context.set(NOTED_MACHINE_COUNT, count);
    }

    @When("User ticks {string} in the Filters sheet")
    public void userTicksInTheFiltersSheet(String option) {
        page().tickFilterOption(option);
    }

    @Then("{string} should be ticked in the Filters sheet")
    public void shouldBeTickedInTheFiltersSheet(String option) {
        Assert.assertTrue(page().isFilterOptionTicked(option), "In the Filters sheet \"" + option + "\" should be ticked, but it is not");
    }

    @Then("{string} should not be ticked in the Filters sheet")
    public void shouldNotBeTickedInTheFiltersSheet(String option) {
        Assert.assertFalse(page().isFilterOptionTicked(option), "In the Filters sheet \"" + option + "\" should not be ticked, but it is");
    }

    @When("User clicks {string} in the Filters sheet")
    public void userClicksInTheFiltersSheet(String button) {
        page().clickFiltersButton(button);
    }

    @Then("the {string} button should be visible in the Filters sheet")
    public void theButtonShouldBeVisibleInTheFiltersSheet(String button) {
        Assert.assertTrue(page().isFiltersButtonShown(button), "The Filters sheet should show its \"" + button + "\" button, but it does not");
    }

    @Then("the Filters sheet should show the {string} label")
    public void theFiltersSheetShouldShowTheLabel(String label) {
        Assert.assertTrue(page().isFiltersTextShown(label), "The Filters sheet should show the \"" + label + "\" label, but it does not");
    }

    @Then("the Filters sheet should read {string}")
    public void theFiltersSheetShouldRead(String text) {
        Assert.assertTrue(page().isFiltersTextShown(text), "The Filters sheet should read \"" + text + "\", but that text is not shown");
    }

    @Then("the Filters sheet's calendar button should be visible")
    public void theFiltersSheetsCalendarButtonShouldBeVisible() {
        Assert.assertTrue(page().isRangeButtonShown(), "The Filters sheet should show the calendar button of its Selected Range, but it does not");
    }

    @When("User taps outside the Filters sheet")
    public void userTapsOutsideTheFiltersSheet() {
        page().tapOutsideFilters();
    }

    @When("User notes the list's Selected Range")
    public void userNotesTheListsSelectedRange() {
        String range = page().listRange();
        Assert.assertFalse(range.isEmpty(), "The " + context.getString(CURRENT_LIST) + " list should show its Selected Range, but it shows none");
        context.set(NOTED_RANGE, range);
    }

    @Then("the Filters sheet's Selected Range should read the noted Selected Range")
    public void theFiltersSheetsSelectedRangeShouldReadTheNotedSelectedRange() {
        Assert.assertEquals(page().sheetRange(), noted(NOTED_RANGE, "Selected Range"), "Filters sheet: Selected Range, against the Selected Range noted on the " + context.getString(CURRENT_LIST) + " list");
    }

    @Then("^the (list's|Filters sheet's) Selected Range should read (the first of this month|the first of last month|today) 08:00 to (tomorrow|the first of this month|the first of next month) 07:59$")
    public void theSelectedRangeShouldRead(String where, String from, String to) {
        String shown = where.equals("list's") ? page().listRange() : page().sheetRange();
        Assert.assertEquals(shown, BdmTestData.selectedRange(from, to), (where.equals("list's") ? context.getString(CURRENT_LIST) + " list" : "Filters sheet") + ": Selected Range, from " + from + " 08:00 to " + to + " 07:59");
    }

    @When("User opens the Filters sheet's date range")
    public void userOpensTheFiltersSheetsDateRange() {
        page().openRangePicker();
    }

    @Then("the {string} picker should be displayed")
    public void thePickerShouldBeDisplayed(String title) {
        Assert.assertTrue(page().isRangePickerShown(), "The \"" + title + "\" picker should be open, but it is not");
    }

    @Then("the {string} picker should be closed")
    public void thePickerShouldBeClosed(String title) {
        Assert.assertTrue(page().isRangePickerClosed(), "The \"" + title + "\" picker should be closed, but it is still open");
    }

    @Then("the date range picker should offer {string}")
    public void theDateRangePickerShouldOffer(String range) {
        Assert.assertTrue(page().isRangeOffered(range), "The Select Date Range picker should offer \"" + range + "\", but it does not");
    }

    @Then("the {string} range should be selected")
    public void theRangeShouldBeSelected(String range) {
        Assert.assertTrue(page().isRangeSelected(range), "In the Select Date Range picker \"" + range + "\" should be selected, but it is not");
    }

    @When("User picks the {string} range")
    public void userPicksTheRange(String range) {
        page().pickRange(range);
    }

    @When("User applies the date range")
    public void userAppliesTheDateRange() {
        page().applyRange();
    }

    @When("User cancels the date range picker")
    public void userCancelsTheDateRangePicker() {
        page().cancelRange();
    }

    // ── Views ────────────────────────────────────────────────────────────────────────────────────────────────────

    @Then("the {string} view should be displayed")
    public void theViewShouldBeDisplayed(String title) {
        if (!page().isViewDisplayed(title)) Assert.fail("The \"" + title + "\" view of " + thatBdm() + " should be open, but it is not. On screen instead: " + page().visibleMessages());
    }

    @When("User clicks the view's back arrow")
    public void userClicksTheViewsBackArrow() {
        page().clickViewBack();
    }

    @Then("the view's breadcrumb should read {string} > {string} > {string}")
    public void theViewsBreadcrumbShouldRead(String first, String second, String third) {
        Assert.assertEquals(page().breadcrumb(), List.of(first, second, third), "View of " + thatBdm() + ": breadcrumb at the top");
    }

    @Then("the view should show {string}")
    public void theViewShouldShow(String text) {
        if (!page().viewShows(text)) Assert.fail("The view of " + thatBdm() + " should show \"" + text + "\", but it does not. On screen instead: " + page().screenLines());
    }

    @Then("the view should not show {string}")
    public void theViewShouldNotShow(String text) {
        Assert.assertTrue(page().viewLacks(text), "The view of " + thatBdm() + " should not show \"" + text + "\", but it does");
    }

    @Then("the view should show the {string} section")
    public void theViewShouldShowTheSection(String section) {
        Assert.assertTrue(page().viewShows(section), "The view of " + thatBdm() + " should show the \"" + section + "\" section, but it does not");
    }

    @Then("the view should show the noted request number")
    public void theViewShouldShowTheNotedRequestNumber() {
        String rq = noted(NOTED_RQ, "request number");
        if (!page().viewShowsMatching("^# ?" + Pattern.quote(rq) + "( /.*)?$")) Assert.fail("The view should show the request number \"#" + rq + "\" noted from the BDM card, but it does not. On screen instead: " + page().screenLines());
    }

    @Then("the view should show the noted Schedule Date&Time")
    public void theViewShouldShowTheNotedScheduleDateTime() {
        String date = noted().get("Schedule Date&Time");
        Assert.assertTrue(page().viewShowsMatching("^(/ )?" + Pattern.quote(date) + "$"), "The view of " + thatBdm() + " should show the Schedule Date&Time \"" + date + "\" given on the BDM Request Form, but it does not");
    }

    @Then("the view's {string} should read {string}")
    public void theViewsShouldRead(String label, String value) {
        Assert.assertEquals(page().viewValue(label), value, "View of " + thatBdm() + ": \"" + label + "\" value");
    }

    @Then("the view's {string} should read the noted Cause")
    public void theViewsShouldReadTheNotedCause(String label) {
        Assert.assertEquals(page().viewValue(label), notedCause(), "View of " + thatBdm() + ": \"" + label + "\" value, against the record's Cause");
    }

    @Then("the view's {string} should show today's date")
    public void theViewsShouldShowTodaysDate(String label) {
        String value = page().viewValue(label);
        Assert.assertTrue(value.startsWith(BdmTestData.fieldDate(LocalDate.now())), "The view of " + thatBdm() + " should show today's date " + BdmTestData.fieldDate(LocalDate.now()) + " in its \"" + label + "\", but it reads \"" + value + "\"");
    }

    @Then("the view's {string} count should read {string}")
    public void theViewsCountShouldRead(String label, String count) {
        Assert.assertEquals(page().viewValue(label), count, "View of " + thatBdm() + ": count shown for \"" + label + "\"");
    }

    @Then("the view's {string} should list {string}")
    public void theViewsShouldList(String section, String item) {
        // Members only inside their section: "Created By" shows the logged-in user's name too. Group / activity names
        // appear nowhere else, and on the Cancelled view their rows follow the header block in the tree (full run 3).
        boolean listed = section.equals("Assign Members") ? page().viewSectionLists(section, item) : page().viewShows(item);
        Assert.assertTrue(listed, "The view of " + thatBdm() + " should list \"" + item + "\" under \"" + section + "\", but it does not. On screen: "
                + page().screenLines());
    }

    @Then("the view's {string} button should be visible")
    public void theViewsButtonShouldBeVisible(String button) {
        Assert.assertTrue(page().viewShows(button), "The view of " + thatBdm() + " should show the \"" + button + "\" button, but it does not");
    }

    // ── Fields on whichever screen is open ───────────────────────────────────────────────────────────────────────

    @Then("the {string} field should be empty")
    public void theQuotedFieldShouldBeEmpty(String label) {
        Assert.assertEquals(page().fieldTextOnScreen(label), "", "\"" + label + "\" field: should be empty");
    }

    @Then("the {string} field should show no error")
    public void theFieldShouldShowNoError(String label) {
        Assert.assertEquals(page().fieldErrorOnScreen(label), "", "\"" + label + "\" field: validation message under it (none expected)");
    }

    @Then("the {string} field should hold {string}")
    public void theQuotedFieldShouldHold(String label, String text) {
        Assert.assertEquals(page().fieldTextOnScreen(label), text, "\"" + label + "\" field: value");
    }

    @Then("the {string} field should hold all {int} characters")
    public void theQuotedFieldShouldHoldAllCharacters(String label, int length) {
        String typed = noted(LONG_TEXT_ON_SCREEN + label, "long text for " + label);
        Assert.assertEquals(page().fieldTextOnScreen(label), typed.substring(0, length), "\"" + label + "\" field: value after typing " + typed.length() + " characters (all of them should be kept)");
    }

    @Then("the {string} field should hold the first {int} characters")
    public void theQuotedFieldShouldHoldTheFirstCharacters(String label, int length) {
        String typed = noted(LONG_TEXT_ON_SCREEN + label, "long text for " + label);
        Assert.assertEquals(page().fieldTextOnScreen(label), typed.substring(0, length), "\"" + label + "\" field: value after typing " + typed.length() + " characters (only the first " + length + " should be kept)");
    }

    @Then("^the \"([^\"]*)\" field should show (today's date|tomorrow's date|the day after tomorrow's date|the date in (?:\\d+) days)$")
    public void theQuotedFieldShouldShowTheDate(String label, String when) {
        String day = when.replace("'s date", "").replace("the date ", "");
        String expected = BdmTestData.fieldDate(day(day));
        String shown = page().fieldTextOnScreen(label);
        Assert.assertTrue(shown.startsWith(expected), "The \"" + label + "\" field should show " + when + ", " + expected + ", but it reads \"" + shown + "\"");
    }

    @Then("no keyboard should be shown")
    public void noKeyboardShouldBeShown() {
        Assert.assertFalse(page().isKeyboardShownWithin(1), "The keyboard should stay closed on the view of " + thatBdm() + ", but it came up");
    }

    @Then("the BDM banner should be gone within {int} seconds")
    public void theBdmBannerShouldBeGoneWithinSeconds(int seconds) {
        Assert.assertTrue(page().isBannerGone(seconds), "The banner should disappear by itself within " + seconds + " s, but it is still shown");
    }

    @Then("a message containing {string} should be shown")
    public void aMessageContainingShouldBeShown(String text) {
        if (!page().isMessageContainingShown(text, 8)) Assert.fail("The app should show a message containing \"" + text + "\", but none appeared. On screen instead: " + page().visibleMessages());
    }

    // ── Pickers ──────────────────────────────────────────────────────────────────────────────────────────────────

    @Then("the calendar should read {string}")
    public void theCalendarShouldRead(String title) {
        Assert.assertEquals(page().calendarTitle(), title, "Calendar: title at the top");
    }

    @Then("the calendar should show today selected")
    public void theCalendarShouldShowTodaySelected() {
        Assert.assertEquals(page().calendarSelectedDay(), BdmTestData.calendarDay(LocalDate.now()), "Calendar: day shown as selected when it opens (today expected)");
    }

    @Then("the calendar's {string} should be disabled")
    public void theCalendarsShouldBeDisabled(String button) {
        Assert.assertFalse(page().isDialogButtonEnabled(button), "The calendar's \"" + button + "\" button should be disabled, but it is enabled");
    }

    @When("User picks today in the calendar")
    public void userPicksTodayInTheCalendar() {
        page().pickDayInOpenCalendarDateOnly(LocalDate.now());
    }

    @Then("the clock should read {string}")
    public void theClockShouldRead(String text) {
        List<String> clock = page().clockReadingLines();
        Assert.assertTrue(clock.contains(text), "The clock should read \"" + text + "\", but " + (clock.isEmpty() ? "no clock is shown" : "it reads " + clock));
    }

    @Then("the clock should show the current hour and minute")
    public void theClockShouldShowTheCurrentHourAndMinute() {
        int[] shown = page().clockHourMinute();
        java.time.LocalTime now = java.time.LocalTime.now();
        int hour12 = now.getHour() % 12 == 0 ? 12 : now.getHour() % 12;
        Assert.assertEquals(shown[0], hour12, "Clock: hour shown when it opens (the current hour expected)");
        Assert.assertTrue(Math.abs(shown[1] - now.getMinute()) <= 1 || Math.abs(shown[1] - now.getMinute()) == 59, "The clock should open at the current minute, " + now.getMinute() + " give or take one, but it shows minute " + shown[1]);
    }

    @Then("the clock should offer {string} and {string}")
    public void theClockShouldOfferAnd(String first, String second) {
        Assert.assertTrue(page().isClockOptionShown(first), "The clock should offer \"" + first + "\", but it does not");
        Assert.assertTrue(page().isClockOptionShown(second), "The clock should offer \"" + second + "\", but it does not");
    }

    @When("User cancels the clock")
    public void userCancelsTheClock() {
        page().cancelClock();
    }

    @When("User taps the {string} action on that BDM card")
    public void userTapsTheActionOnThatBdmCard(String action) {
        page().openCardAction(notedCause(), action);
    }

    @Then("the {string} button should be visible in the popup")
    public void theButtonShouldBeVisibleInThePopup(String button) {
        Assert.assertTrue(page().popupShows(button), "The popup opened for " + thatBdm() + " should show the \"" + button + "\" button, but it does not");
    }

    @SuppressWarnings("unchecked")
    static String notedFormValue(ScenarioContext context, String field) {
        Object formValues = context.get(NOTED_VALUES);
        String value = formValues == null ? null : ((Map<String, String>) formValues).get(field);
        Assert.assertNotNull(value, "Test setup problem, not an app defect: no " + field + " was noted from the BDM Request Form earlier in this scenario");
        return value;
    }

    @SuppressWarnings("unchecked")
    static String notedSchedule(ScenarioContext context) {
        String fromCard = context.getString(NOTED_SCHEDULE);
        Object formValues = context.get(NOTED_VALUES);
        String schedule = fromCard != null ? fromCard
                : formValues == null ? null : ((Map<String, String>) formValues).get("Schedule Date&Time");
        Assert.assertNotNull(schedule, "Test setup problem, not an app defect: no schedule date was noted earlier in this scenario, neither from the BDM card nor from the BDM Request Form");
        return schedule;
    }
}
