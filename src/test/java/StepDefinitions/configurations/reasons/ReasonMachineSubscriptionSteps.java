package StepDefinitions.configurations.reasons;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.reasons.ReasonCreatePage.ReasonRow;
import pageObject.configurations.reasons.ReasonMachineSubscriptionPage;
import utilities.ScenarioContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static StepDefinitions.configurations.reasons.ReasonCreateSteps.DELETED;
import static StepDefinitions.configurations.reasons.ReasonCreateSteps.NAME;
import static StepDefinitions.configurations.reasons.ReasonCreateSteps.SHARED;
import static StepDefinitions.configurations.reasons.ReasonCreateSteps.SHARED_VALUES;
import static StepDefinitions.configurations.reasons.ReasonCreateSteps.currentRowId;
import static StepDefinitions.configurations.reasons.ReasonCreateSteps.saved;

public class ReasonMachineSubscriptionSteps {

    private static final String SUB_SAVED   = "REASON_SUB_SAVED";
    private static final String SUB_PENDING = "REASON_SUB_PENDING";
    private static final String SUB_TICKED  = "REASON_SUB_TICKED";
    private static final String SUB_REMOVED = "REASON_SUB_REMOVED";
    private static final String SHEET_NOTED = "REASON_SHEET_NOTED";

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private ReasonMachineSubscriptionPage page;

    @SuppressWarnings("unused")
    public ReasonMachineSubscriptionSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private ReasonMachineSubscriptionPage page() {
        if (page == null) page = new ReasonMachineSubscriptionPage(driver);
        return page;
    }

    // ═══════════════════════════════════════════════════════
    //  SETUP
    // ═══════════════════════════════════════════════════════

    @And("the Reason holds no machine subscription")
    public void theReasonHoldsNoMachineSubscription() {
        page().clearSubscription(reasonName(), reasonId());
        context.set(SUB_SAVED, new ArrayList<String>());
    }

    @And("the Reason holds {int} subscribed machine(s)")
    public void theReasonHoldsSubscribedMachines(int count) {
        context.set(SUB_SAVED, page().subscribeMachines(reasonName(), reasonId(), count));
    }

    // ═══════════════════════════════════════════════════════
    //  ACTION MENUS
    // ═══════════════════════════════════════════════════════

    @When("User long presses the Reason record")
    public void userLongPressesTheReasonRecord() {
        page().longPressRecord(reasonName(), reasonId());
    }

    @Then("Action Menus should be displayed for the Reason")
    public void actionMenusShouldBeDisplayedForTheReason() {
        Assert.assertTrue(page().isActionMenusDisplayed(), "Action Menus did not open");
    }

    @And("Action Menus should offer {string}")
    public void actionMenusShouldOffer(String option) {
        Assert.assertTrue(page().isSubscriptionOptionShown(), "Action Menus offers no Machine Subscription option");
        Assert.assertEquals(page().subscriptionOptionLabel(), option, "The Action Menus option");
    }

    @When("User dismisses the Action Menus")
    public void userDismissesTheActionMenus() {
        page().dismissActionMenus();
    }

    @Then("Action Menus should be closed")
    public void actionMenusShouldBeClosed() {
        Assert.assertTrue(page().waitForActionMenusClosed(5), "Action Menus is still open");
    }

    @When("User clicks Machine Subscription in the Action Menus")
    public void userClicksMachineSubscriptionInTheActionMenus() {
        page().clickSubscriptionOption();
        context.set(SUB_PENDING, page().subscribedRows());
    }

    // ═══════════════════════════════════════════════════════
    //  THE POPUP
    // ═══════════════════════════════════════════════════════

    @Then("Machine Subscription popup should be displayed")
    public void machineSubscriptionPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isSubscriptionPopupDisplayed(), "Machine Subscription did not open");
    }

    @And("the Machine Subscription popup should show {string}")
    public void theMachineSubscriptionPopupShouldShow(String text) {
        Assert.assertTrue(page().isPopupTextShown(text), "Machine Subscription does not show '" + text + "'");
    }

    @And("the Add Machines count should be {int}")
    public void theAddMachinesCountShouldBe(int expected) {
        Assert.assertEquals(page().waitForAddMachinesCount(expected, 8), expected, "The Add Machines count");
    }

    @And("the Machine Subscription popup should list no machine")
    public void theMachineSubscriptionPopupShouldListNoMachine() {
        Assert.assertTrue(page().isEmptyStateShown(), "Machine Subscription does not show 'No results found'");
        Assert.assertEquals(page().subscribedRows(), List.of(), "Machines listed in Machine Subscription");
    }

    @And("^the Machine Subscription popup should offer the (\"\\+\" button|Submit button|close X)$")
    public void theMachineSubscriptionPopupShouldOffer(String control) {
        boolean shown = switch (control) {
            case "\"+\" button" -> page().isPopupAddShown();
            case "Submit button" -> page().isPopupSubmitShown();
            default -> page().isPopupCloseShown();
        };
        Assert.assertTrue(shown, "Machine Subscription offers no " + control);
    }

    @When("User clicks the \"+\" in the Machine Subscription popup")
    public void userClicksThePlusInTheMachineSubscriptionPopup() {
        page().clickPopupAdd();
    }

    @When("User clicks Submit in the Machine Subscription popup")
    public void userClicksSubmitInTheMachineSubscriptionPopup() {
        context.set(SUB_PENDING, page().subscribedRows());
        page().clickPopupSubmit();
    }

    @When("User clicks Submit multiple times in the Machine Subscription popup")
    public void userClicksSubmitMultipleTimesInTheMachineSubscriptionPopup() {
        context.set(SUB_PENDING, page().subscribedRows());
        page().clickPopupSubmitMultipleTimes();
    }

    @Then("the Machine Subscription should be saved")
    public void theMachineSubscriptionShouldBeSaved() {
        Assert.assertTrue(page().waitForSubscriptionPopupClosed(15), "Machine Subscription is still open after Submit");
        Assert.assertFalse(page().isExitAlertPresentNow(), "The Confirmation Alert came up: the subscription was abandoned, not saved");
        Assert.assertTrue(page().verifyReturnedToList(), "Not back on the Reasons list after saving the subscription");
        context.set(SUB_SAVED, pendingRows());
    }

    @Then("Machine Subscription popup should be closed")
    public void machineSubscriptionPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForSubscriptionPopupClosed(10), "Machine Subscription is still open");
    }

    @And("Machine Subscription popup should still be displayed")
    public void machineSubscriptionPopupShouldStillBeDisplayed() {
        Assert.assertTrue(page().isSubscriptionPopupDisplayed(), "Machine Subscription closed");
    }

    @When("User clicks Close X in the Machine Subscription popup")
    public void userClicksCloseXInTheMachineSubscriptionPopup() {
        page().clickPopupClose();
    }

    @And("the Machine Subscription popup should list the saved machines")
    public void theMachineSubscriptionPopupShouldListTheSavedMachines() {
        List<String> expected = savedRows();
        Assert.assertEquals(page().waitForAddMachinesCount(expected.size(), 8), expected.size(), "The Add Machines count");
        Assert.assertEquals(sorted(page().subscribedRows()), sorted(expected), "Machines in the saved subscription");
        Assert.assertEquals(sorted(page().removeButtonCodes()), sorted(codes(expected)), "Machines with a remove button");
    }

    @And("the Machine Subscription popup should list the saved machines and the ticked machines")
    public void theMachineSubscriptionPopupShouldListTheSavedAndTickedMachines() {
        List<String> names = new ArrayList<>(names(savedRows()));
        names.addAll(ticked());
        Assert.assertEquals(page().waitForAddMachinesCount(names.size(), 8), names.size(), "The Add Machines count");
        Assert.assertEquals(sorted(page().subscribedNames()), sorted(names), "Machines listed in Machine Subscription");
        for (String row : page().subscribedRows()) {
            Assert.assertTrue(row.matches("#MCA[0-9]+ / .+"), "A subscribed row does not read '#MCA<id> / <name>': " + row);
        }
    }

    @And("every machine in the Machine Subscription popup should have a remove button")
    public void everyMachineShouldHaveARemoveButton() {
        Assert.assertEquals(sorted(page().removeButtonCodes()), sorted(codes(page().subscribedRows())), "Machines with a remove button");
    }

    @When("User removes the first subscribed machine")
    public void userRemovesTheFirstSubscribedMachine() {
        String code = page().firstSubscribedCode();
        String row = page().subscribedRows().stream().filter(r -> r.startsWith(code + " / ")).findFirst()
                .orElseThrow(() -> new AssertionError("No row for " + code + " in " + page().subscribedRows()));
        page().removeMachine(code);
        context.set(SUB_REMOVED, row);
    }

    @When("User removes every subscribed machine")
    public void userRemovesEverySubscribedMachine() {
        page().removeAllMachines();
    }

    @Then("the removed machine should not be listed in the Machine Subscription popup")
    public void theRemovedMachineShouldNotBeListed() {
        String removed = removedRow();
        Assert.assertFalse(page().subscribedRows().contains(removed), removed + " is still listed");
    }

    @And("the Machine Subscription popup should list the saved machines but the removed one")
    public void theMachineSubscriptionPopupShouldListTheSavedMachinesButTheRemovedOne() {
        List<String> expected = new ArrayList<>(savedRows());
        Assert.assertTrue(expected.remove(removedRow()), "The removed machine was not among the saved ones");
        Assert.assertEquals(sorted(page().subscribedRows()), sorted(expected), "Machines listed in Machine Subscription");
    }

    // ═══════════════════════════════════════════════════════
    //  THE SELECT MACHINES SHEET
    // ═══════════════════════════════════════════════════════

    @Then("Select Machines sheet should be displayed")
    public void selectMachinesSheetShouldBeDisplayed() {
        Assert.assertTrue(page().isSheetDisplayed(), "Select Machines did not open");
    }

    @And("the Select Machines sheet title should read {string}")
    public void theSelectMachinesSheetTitleShouldRead(String title) {
        Assert.assertEquals(page().sheetTitle(), title, "The Select Machines title");
    }

    @And("the machine search should show the hint {string}")
    public void theMachineSearchShouldShowTheHint(String hint) {
        Assert.assertEquals(page().sheetSearchHint(), hint, "The machine search hint");
    }

    @And("the Select All control should read {string}")
    public void theSelectAllControlShouldRead(String label) {
        Assert.assertTrue(page().isSelectAllShown(), "Select Machines offers no Select All control");
        Assert.assertEquals(page().waitForSelectAllLabel(label, 5), label, "The Select All control");
    }

    @And("the Select Machines sheet should list machines")
    public void theSelectMachinesSheetShouldListMachines() {
        Assert.assertFalse(page().waitForTileNames(n -> !n.isEmpty(), 8).isEmpty(), "Select Machines lists no machine");
    }

    @And("^the sheet Submit should be (enabled|disabled)$")
    public void theSheetSubmitShouldBe(String state) {
        Assert.assertTrue(page().isSheetSubmitShown(), "Select Machines offers no Submit");
        Assert.assertEquals(page().isSheetSubmitEnabled(), state.equals("enabled"), "Whether the sheet Submit is enabled");
    }

    @And("^the Select Machines sheet should (offer|not offer) Clear$")
    public void theSelectMachinesSheetShouldOfferClear(String offer) {
        if (offer.equals("offer")) Assert.assertTrue(page().isClearShown(), "Select Machines offers no Clear");
        else Assert.assertFalse(page().isClearShownNow(), "Select Machines offers Clear with nothing ticked");
    }

    @When("User ticks {int} machine(s) in the Select Machines sheet")
    public void userTicksMachinesInTheSelectMachinesSheet(int count) {
        List<String> picked = new ArrayList<>(ticked());
        picked.addAll(page().tickMachines(count));
        context.set(SUB_TICKED, picked);
    }

    @Then("the Select Machines sheet should count {int} selected")
    public void theSelectMachinesSheetShouldCountSelected(int count) {
        Assert.assertEquals(page().waitForSelectedCount(count, 5), count, "The Select Machines selected count");
    }

    @And("every ticked machine should show a tick")
    public void everyTickedMachineShouldShowATick() {
        for (String name : ticked()) Assert.assertTrue(page().isTicked(name), "'" + name + "' shows no tick");
    }

    @When("User clicks Submit in the Select Machines sheet")
    public void userClicksSubmitInTheSelectMachinesSheet() {
        page().clickSheetSubmit();
    }

    @Then("Select Machines sheet should be closed")
    public void selectMachinesSheetShouldBeClosed() {
        Assert.assertTrue(page().waitForSheetClosed(8), "Select Machines is still open");
    }

    @Then("Select Machines sheet should still be displayed")
    public void selectMachinesSheetShouldStillBeDisplayed() {
        Assert.assertTrue(page().isSheetDisplayed(), "Select Machines closed");
    }

    @When("User dismisses the Select Machines sheet")
    public void userDismissesTheSelectMachinesSheet() {
        page().dismissSheet();
        context.set(SUB_TICKED, new ArrayList<String>());
    }

    @When("User notes the machines the Select Machines sheet lists")
    public void userNotesTheMachinesTheSheetLists() {
        context.set(SHEET_NOTED, page().waitForTileNames(n -> !n.isEmpty(), 8));
    }

    @When("User searches the Select Machines sheet for {string}")
    public void userSearchesTheSelectMachinesSheetFor(String text) {
        page().searchSheet(text);
    }

    @Then("every machine the Select Machines sheet lists should contain {string}")
    public void everyMachineTheSheetListsShouldContain(String text) {
        String term = text.toLowerCase(Locale.ROOT);
        List<String> names = page().waitForTileNames(n -> !n.isEmpty() && n.stream().allMatch(s -> s.toLowerCase(Locale.ROOT).contains(term)), 8);
        Assert.assertFalse(names.isEmpty(), "The search '" + text + "' lists no machine");
        for (String name : names) Assert.assertTrue(name.toLowerCase(Locale.ROOT).contains(term), "'" + name + "' does not contain '" + text + "'");
    }

    @Then("the Select Machines sheet should list no machine")
    public void theSelectMachinesSheetShouldListNoMachine() {
        Assert.assertEquals(page().waitForTileNames(List::isEmpty, 8), List.of(), "Machines listed for a search that matches none");
    }

    @When("User clears the Select Machines search")
    public void userClearsTheSelectMachinesSearch() {
        page().clearSheetSearch();
    }

    @Then("the Select Machines sheet should list the machines it listed before the search")
    public void theSheetShouldListTheMachinesItListedBefore() {
        @SuppressWarnings("unchecked")
        List<String> before = (List<String>) context.get(SHEET_NOTED);
        Assert.assertNotNull(before, "The sheet's machines were never noted in this scenario");
        Assert.assertEquals(page().waitForTileNames(before::equals, 8), before, "Machines listed after clearing the search");
    }

    @When("User clicks Select All in the Select Machines sheet")
    public void userClicksSelectAllInTheSelectMachinesSheet() {
        page().clickSelectAll();
    }

    @Then("every machine the Select Machines sheet shows should be ticked")
    public void everyMachineTheSheetShowsShouldBeTicked() {
        List<String> shown = page().tileNames();
        Assert.assertFalse(shown.isEmpty(), "Select Machines shows no machine");
        Assert.assertEquals(page().tickedNames(), shown, "Ticked machines");
    }

    @Then("no machine the Select Machines sheet shows should be ticked")
    public void noMachineTheSheetShowsShouldBeTicked() {
        Assert.assertEquals(page().tickedNames(), List.of(), "Ticked machines");
    }

    @And("the Select Machines sheet should count every machine it shows as selected")
    public void theSheetShouldCountEveryMachineItShowsAsSelected() {
        List<String> shown = page().tileNames();
        Assert.assertEquals(page().waitForSelectedCount(shown.size(), 5), shown.size(), "Selected count against the machines shown " + shown);
        context.set(SUB_TICKED, page().tickedNames());
    }

    @Then("the Select Machines sheet should count the ticked machines as selected")
    public void theSheetShouldCountTheTickedMachinesAsSelected() {
        Assert.assertEquals(page().waitForSelectedCount(ticked().size(), 5), ticked().size(), "Selected count against the ticked " + ticked());
    }

    @When("User clicks Clear in the Select Machines sheet")
    public void userClicksClearInTheSelectMachinesSheet() {
        page().clickClear();
        context.set(SUB_TICKED, new ArrayList<String>());
    }

    @Then("the Select Machines sheet should not offer the saved machines")
    public void theSheetShouldNotOfferTheSavedMachines() {
        List<String> saved = names(savedRows());
        Assert.assertFalse(saved.isEmpty(), "No machine is saved, so there is nothing the sheet could leave out");
        for (String name : saved) {
            page().searchSheet(name);
            List<String> offered = page().waitForTileNames(n -> !n.contains(name), 5);
            Assert.assertFalse(offered.contains(name), "Select Machines offers '" + name + "', which the Reason already holds");
        }
        page().clearSheetSearch();
    }

    // ═══════════════════════════════════════════════════════
    //  DELETING A SUBSCRIBED REASON
    // ═══════════════════════════════════════════════════════

    @And("the Review Deletion should say the Reason can be deleted and its machines unsubscribed")
    public void theReviewDeletionShouldSayTheReasonCanBeDeletedAndItsMachinesUnsubscribed() {
        String impact = savedRows().size() + " machine(s) subscribe to this reason and will be unsubscribed when it is deleted.";
        String expected = reasonName() + " can be deleted \u2014 no replacement is required. " + impact;
        Assert.assertEquals(page().reviewDeletionNote(), expected, "The Review Deletion note");
    }

    @And("the Review Deletion should list the impact {string}")
    public void theReviewDeletionShouldListTheImpact(String impact) {
        Assert.assertTrue(page().isTextShown(impact), "Review Deletion does not list '" + impact + "'");
    }

    @And("the Review Deletion should show the heading {string} with {string}")
    public void theReviewDeletionShouldShowTheHeading(String heading, String text) {
        Assert.assertTrue(page().isTextShown(heading + "\n" + text), "Review Deletion does not show '" + heading + "' with '" + text + "'");
    }

    @When("User long presses the deleted Reason record")
    public void userLongPressesTheDeletedReasonRecord() {
        ReasonRow deleted = (ReasonRow) context.get(DELETED);
        Assert.assertNotNull(deleted, "No Reason was deleted in this scenario");
        page().longPressPendingRow(deleted.name(), deleted.id());
    }

    @Then("Action Menus should not be displayed")
    public void actionMenusShouldNotBeDisplayed() {
        Assert.assertFalse(page().isActionMenusDisplayed(), "Action Menus opened");
    }

    // ═══════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════

    private String reasonName() {
        return saved(context, NAME);
    }

    private String reasonId() {
        String id = currentRowId(context);
        if (id == null && Boolean.TRUE.equals(context.get(SHARED))) id = SHARED_VALUES.get("id");
        Assert.assertNotNull(id, "The Reason's #ID is not known yet: search it first");
        return id;
    }

    @SuppressWarnings("unchecked")
    private List<String> savedRows() {
        Object rows = context.get(SUB_SAVED);
        Assert.assertNotNull(rows, "The Reason's saved subscription is not known in this scenario");
        return (List<String>) rows;
    }

    @SuppressWarnings("unchecked")
    private List<String> pendingRows() {
        Object rows = context.get(SUB_PENDING);
        Assert.assertNotNull(rows, "Machine Subscription was never opened in this scenario");
        return (List<String>) rows;
    }

    @SuppressWarnings("unchecked")
    private List<String> ticked() {
        Object names = context.get(SUB_TICKED);
        return names == null ? new ArrayList<>() : (List<String>) names;
    }

    private String removedRow() {
        Object row = context.get(SUB_REMOVED);
        Assert.assertNotNull(row, "No machine was removed in this scenario");
        return (String) row;
    }

    private static List<String> names(List<String> rows) {
        List<String> names = new ArrayList<>();
        for (String row : rows) names.add(row.substring(row.indexOf(" / ") + 3));
        return names;
    }

    private static List<String> codes(List<String> rows) {
        List<String> codes = new ArrayList<>();
        for (String row : rows) codes.add(row.substring(0, row.indexOf(" / ")));
        return codes;
    }

    private static List<String> sorted(List<String> values) {
        List<String> copy = new ArrayList<>(values);
        copy.sort(String::compareTo);
        return copy;
    }
}
