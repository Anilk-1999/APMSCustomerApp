package StepDefinitions.configurations.productsetuptypes;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.productsetuptypes.ProductSetupTypeMachineSubscriptionPage;
import utilities.ScenarioContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Step Definitions — the Machine Subscription for a Product Setup Type: long press a row, pick
 * the one option the Action Menus sheet offers, then add and remove machines.
 *
 * Every assertion compares against something the scenario recorded: which machines it ticked,
 * which code it asked to remove, what the count read before. A step that only checks "the list
 * is not empty" cannot tell a working flow from a broken one.
 */
public class ProductSetupTypeMachineSubscriptionSteps {

    private static final String COUNT_BEFORE   = "MCS_COUNT_BEFORE";
    private static final String CODES_BEFORE   = "MCS_CODES_BEFORE";
    private static final String NAMES_BEFORE   = "MCS_NAMES_BEFORE";
    private static final String SELECTED_NAMES = "MCS_SELECTED_NAMES";
    private static final String REMOVED_CODES  = "MCS_REMOVED_CODES";
    private static final String TILES_FILTERED = "MCS_TILES_FILTERED";
    private static final String SEARCH_TEXT    = "MCS_SEARCH_TEXT";
    private static final String TAPPED_CODE    = "MCS_TAPPED_CODE";

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private ProductSetupTypeMachineSubscriptionPage page;

    @SuppressWarnings("unused")
    public ProductSetupTypeMachineSubscriptionSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private ProductSetupTypeMachineSubscriptionPage page() {
        if (page == null) page = new ProductSetupTypeMachineSubscriptionPage(driver);
        return page;
    }

    private String recordName() {
        String name = context.getString(ScenarioContext.PRODUCT_SETUP_NAME);
        Assert.assertNotNull(name, "No Product Setup Type in context — the Background never ran");
        return name;
    }

    private int noted(String key) {
        Object value = context.get(key);
        Assert.assertNotNull(value, "The scenario never noted " + key + " to compare against");
        return (Integer) value;
    }

    @SuppressWarnings("unchecked")
    private List<String> notedList(String key) {
        Object value = context.get(key);
        Assert.assertNotNull(value, "The scenario never noted " + key + " to compare against");
        return (List<String>) value;
    }

    // ═══════════════════════════════════════════════════════
    //  BACKGROUND — THE RECORD'S SUBSCRIPTION STATE
    // ═══════════════════════════════════════════════════════

    /**
     * Whether the shared record is known to carry no machines right now.
     *
     * Most scenarios here start from an empty subscription, and emptying one that is already
     * empty still costs a search, a long press, the Action Menus sheet and a popup — about
     * twenty seconds of opening and closing with nothing to do, once per scenario. The state is
     * remembered instead, and forgotten the moment a scenario saves a subscription.
     */
    private static boolean knownEmpty = false;

    @And("that Product Setup Type has no machine subscriptions")
    public void thatRecordHasNoMachineSubscriptions() {
        if (knownEmpty) {
            return;
        }
        page().clearSubscription(recordName());
        knownEmpty = true;
    }

    @And("that Product Setup Type has machine subscriptions")
    public void thatRecordHasMachineSubscriptions() {
        knownEmpty = false;
        List<String> codes = page().ensureSubscription(recordName(), 2);
        Assert.assertTrue(codes.size() >= 2,
                "Background setup left the record with " + codes.size() + " machine(s); the scenario"
                + " needs at least two to remove one and still have some left");
        context.set(CODES_BEFORE, codes);
    }

    // ═══════════════════════════════════════════════════════
    //  LONG PRESS AND THE ACTION MENU
    // ═══════════════════════════════════════════════════════

    @When("User long presses on Product Setup Type record")
    public void userLongPressesOnRecord() {
        page().longPressRecord(recordName());
    }

    @Then("Action Menus bottom sheet should be displayed")
    public void actionMenusShouldBeDisplayed() {
        Assert.assertTrue(page().isActionMenusDisplayed(),
                "The Action Menus sheet did not open after the long press");
    }

    @And("Machine Subscription option should be visible in Action Menus")
    public void subscriptionOptionShouldBeVisible() {
        Assert.assertTrue(page().isSubscriptionOptionVisible(),
                "The Action Menus sheet does not offer Machine Subscription");
    }

    @When("User clicks on Machine Subscription option")
    public void userClicksOnSubscriptionOption() {
        page().clickSubscriptionOption();
    }

    // ═══════════════════════════════════════════════════════
    //  THE SUBSCRIPTION POPUP
    // ═══════════════════════════════════════════════════════

    @Then("Machine Subscription popup should be displayed")
    public void subscriptionPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isSubscriptionPopupDisplayed(),
                "The Machine Subscription popup is not on screen");
    }

    @Then("Machine Subscription popup should be closed")
    public void subscriptionPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForSubscriptionPopupClosed(10),
                "The Machine Subscription popup is still open");
    }

    @And("Add Machines label should be visible in Machine Subscription popup")
    public void addMachinesLabelShouldBeVisible() {
        Assert.assertTrue(page().isAddMachinesLabelVisible(),
                "The popup header carries no \"Add Machines\" label");
    }

    @And("Add Machines count should be {int}")
    public void addMachinesCountShouldBe(int expected) {
        Assert.assertEquals(page().addMachinesCount(), expected,
                "The Add Machines badge does not show the expected count");
    }

    @And("Add Machines count should match the number of machine rows")
    public void addMachinesCountShouldMatchRows() {
        Assert.assertEquals(page().addMachinesCount(), page().subscribedCount(),
                "The Add Machines badge and the number of rows under it disagree");
    }

    @And("User notes the current Add Machines count")
    public void userNotesTheCurrentCount() {
        context.set(COUNT_BEFORE, page().addMachinesCount());
    }

    @And("Add Machines count should have grown by {int}")
    public void countShouldHaveGrownBy(int by) {
        Assert.assertEquals(page().addMachinesCount(), noted(COUNT_BEFORE) + by,
                "The Add Machines badge did not grow by " + by);
    }

    @And("Add Machines count should have dropped by {int}")
    public void countShouldHaveDroppedBy(int by) {
        Assert.assertEquals(page().addMachinesCount(), noted(COUNT_BEFORE) - by,
                "The Add Machines badge did not drop by " + by);
    }

    @And("Add Machines count should be unchanged")
    public void countShouldBeUnchanged() {
        Assert.assertEquals(page().addMachinesCount(), noted(COUNT_BEFORE),
                "The Add Machines badge changed when it should have stayed the same");
    }

    @And("User notes the subscribed machine names")
    public void userNotesTheSubscribedNames() {
        List<String> names = new ArrayList<>();
        for (String row : page().subscribedRows()) {
            String[] parts = row.split("\n");
            if (parts.length > 1) {
                names.add(parts[1].trim());
            }
        }
        Assert.assertFalse(names.isEmpty(), "The record carries no subscribed machines to note");
        context.set(NAMES_BEFORE, names);
    }

    @And("Machine Subscription list should show empty state")
    public void listShouldShowEmptyState() {
        Assert.assertTrue(page().isEmptyStateShown(),
                "The popup does not show its \"No results found\" empty state");
    }

    @Then("Machine Subscription list should be empty")
    public void listShouldBeEmpty() {
        Assert.assertEquals(page().subscribedCount(), 0,
                "The subscription still holds machines after they were all removed");
    }

    @And("{string} add machine button should be visible")
    public void addButtonShouldBeVisible(String label) {
        Assert.assertTrue(page().isPopupAddButtonVisible(),
                "The \"" + label + "\" button is not on the Machine Subscription popup");
    }

    @And("Submit button should be visible in Machine Subscription popup")
    public void popupSubmitShouldBeVisible() {
        Assert.assertTrue(page().isPopupSubmitVisible(),
                "Submit is not on the Machine Subscription popup");
    }

    @And("Close {string} button should be visible in Machine Subscription popup")
    public void popupCloseShouldBeVisible(String label) {
        Assert.assertTrue(page().isPopupCloseVisible(),
                "The close \"" + label + "\" is not on the Machine Subscription popup");
    }

    @When("User clicks {string} button in Machine Subscription popup")
    public void userClicksAddInPopup(String label) {
        page().clickPopupAdd();
    }

    @When("User clicks {string} button in Machine Subscription popup multiple times quickly")
    public void userClicksAddMultipleTimes(String label) {
        page().clickPopupAddMultipleTimes();
    }

    @When("User clicks Submit button in Machine Subscription popup")
    public void userClicksPopupSubmit() {
        page().clickPopupSubmit();
    }

    @When("User clicks Submit button in Machine Subscription popup multiple times quickly")
    public void userClicksPopupSubmitMultipleTimes() {
        page().clickPopupSubmitMultipleTimes();
    }

    @When("User clicks Close {string} button in Machine Subscription popup")
    public void userClicksPopupClose(String label) {
        page().clickPopupClose();
    }

    @Then("Machine Subscription should be saved successfully")
    public void subscriptionShouldBeSaved() {
        // A save changes what the record carries, so the remembered "it is empty" no longer holds.
        knownEmpty = false;
        Assert.assertTrue(page().waitForSubscriptionSaved(20),
                "The subscription was not saved — the popup did not close over the list");
    }

    @And("each machine in list should have a delete icon")
    public void eachMachineShouldHaveADeleteIcon() {
        Assert.assertTrue(page().areDeleteIconsVisible(),
                "No subscribed machine carries a delete icon");
    }

    @And("each machine row should show its machine code and name")
    public void eachRowShouldShowCodeAndName() {
        Assert.assertTrue(page().everyRowCarriesCodeAndName(),
                "A subscribed row is missing its code or its name. Rows: " + page().subscribedRows());
    }

    // ═══════════════════════════════════════════════════════
    //  THE SELECT MACHINES SHEET
    // ═══════════════════════════════════════════════════════

    @Then("{string} bottom sheet should be displayed")
    public void sheetShouldBeDisplayed(String title) {
        Assert.assertTrue(page().isSheetDisplayed(), "The \"" + title + "\" sheet is not on screen");
    }

    @Then("{string} bottom sheet should be closed")
    public void sheetShouldBeClosed(String title) {
        Assert.assertTrue(page().waitForSheetClosed(10), "The \"" + title + "\" sheet is still open");
    }

    @Then("only one {string} bottom sheet should be displayed")
    public void onlyOneSheetShouldBeDisplayed(String title) {
        int open = page().openSheetCount();
        Assert.assertEquals(open, 1, "Rapid taps left " + open + " \"" + title + "\" sheets open");
    }

    @And("Search machine field should be visible in bottom sheet")
    public void sheetSearchShouldBeVisible() {
        Assert.assertTrue(page().isSheetSearchVisible(), "The sheet has no search field");
    }

    @And("Select All button should be visible in bottom sheet")
    public void selectAllShouldBeVisible() {
        Assert.assertEquals(page().selectAllLabel(), "Select All",
                "The sheet's select-all control does not read \"Select All\"");
    }

    @And("Select All button should now read {string}")
    public void selectAllShouldNowRead(String label) {
        Assert.assertEquals(page().selectAllLabel(), label,
                "The select-all control did not change its label after everything was ticked");
    }

    @And("machines list should be displayed in bottom sheet")
    public void machinesListShouldBeDisplayed() {
        Assert.assertTrue(page().tileCount() > 0, "The sheet lists no machines");
    }

    @And("multi-selection should be enabled in Select Machines bottom sheet")
    public void multiSelectionShouldBeEnabled() {
        Assert.assertTrue(page().tileCount() > 1,
                "The sheet offers fewer than two machines, so nothing can be multi-selected");
    }

    @And("Submit button should be visible in Select Machines bottom sheet")
    public void sheetSubmitShouldBeVisible() {
        Assert.assertTrue(page().isSheetSubmitVisible(), "Submit is not on the Select Machines sheet");
    }

    @And("Submit button should be disabled in Select Machines bottom sheet")
    public void sheetSubmitShouldBeDisabled() {
        Assert.assertFalse(page().isSheetSubmitEnabled(),
                "The sheet's Submit is accepting taps with nothing ticked");
    }

    @And("Submit button should be enabled in Select Machines bottom sheet")
    public void sheetSubmitShouldBeEnabled() {
        Assert.assertTrue(page().isSheetSubmitEnabled(),
                "The sheet's Submit is still refusing taps although a machine is ticked");
    }

    @Then("no machines should be selected in bottom sheet")
    public void noMachinesShouldBeSelected() {
        Assert.assertEquals(page().tickedCount(), 0, "The sheet still has machines ticked");
    }

    @Then("all machines should be selected")
    public void allMachinesShouldBeSelected() {
        int tiles  = page().tileCount();
        int ticked = page().tickedCount();
        Assert.assertTrue(tiles > 0, "The sheet lists no machines to select");
        Assert.assertEquals(ticked, tiles,
                "Select All ticked " + ticked + " of the " + tiles + " machines on screen");
        // The list is virtualised: Select All takes every machine the tenant has, while the tree
        // only holds the handful on screen, so the sheet's own count runs ahead of the tiles.
        int counted = page().selectedCount();
        Assert.assertTrue(counted >= tiles,
                "The sheet reads \"" + counted + " selected\" although " + tiles
                + " machines are ticked on screen");
    }

    @Then("selected count should match the ticked machines")
    public void selectedCountShouldMatchTicked() {
        int ticked = page().tickedCount();
        Assert.assertTrue(ticked > 0, "No machine is ticked on the sheet");
        Assert.assertEquals(page().selectedCount(), ticked,
                "The sheet's selected count and the ticked machines " + page().tickedNames()
                + " disagree");
    }

    @And("Clear link should be visible in bottom sheet")
    public void clearLinkShouldBeVisible() {
        Assert.assertTrue(page().isClearLinkVisible(),
                "The Clear link is not shown beside the selected count");
    }

    @When("User clicks Clear in Select Machines bottom sheet")
    public void userClicksClear() {
        page().clickClear();
    }

    @When("User clicks Select All in Select Machines bottom sheet")
    public void userClicksSelectAll() {
        page().clickSelectAll();
    }

    @When("User clicks Deselect All in Select Machines bottom sheet")
    public void userClicksDeselectAll() {
        page().clickSelectAll();
    }

    @When("User selects one machine from bottom sheet")
    public void userSelectsOneMachine() {
        context.set(SELECTED_NAMES, page().selectMachines(1));
    }

    @When("User selects multiple machines from bottom sheet")
    public void userSelectsMultipleMachines() {
        context.set(SELECTED_NAMES, page().selectMachines(2));
    }

    @When("User clicks Submit button in Select Machines bottom sheet")
    public void userClicksSheetSubmit() {
        page().clickSheetSubmit();
    }

    @When("User dismisses the Select Machines bottom sheet")
    public void userDismissesTheSheet() {
        page().dismissSheet();
    }

    @And("already subscribed machines should not be listed in bottom sheet")
    public void subscribedMachinesShouldNotBeListed() {
        List<String> offered = page().tileNames();
        for (String name : notedList(NAMES_BEFORE)) {
            Assert.assertFalse(offered.contains(name),
                    "Machine \"" + name + "\" is already subscribed but the sheet offers it again,"
                    + " so it could be added twice");
        }
    }

    // ── searching the sheet ──

    @When("User searches for a machine in Select Machines bottom sheet")
    public void userSearchesForAMachine() {
        List<String> names = page().tileNames();
        Assert.assertFalse(names.isEmpty(), "The sheet lists no machines to search for");
        String name = names.get(0);
        String fragment = name.length() > 4 ? name.substring(0, 4) : name;
        context.set(SEARCH_TEXT, fragment);
        page().searchSheet(fragment);
    }

    /** Narrows the sheet to ONE machine, so Select All ticks a handful rather than all 372. */
    @When("User searches one machine by its full name in Select Machines bottom sheet")
    public void userSearchesOneMachineByFullName() {
        List<String> names = page().tileNames();
        Assert.assertFalse(names.isEmpty(), "The sheet lists no machines to search for");
        context.set(SEARCH_TEXT, names.get(0));
        page().searchSheet(names.get(0));
    }

    /**
     * Exactly the ticked machines were subscribed — no more.
     *
     * Select All over a filtered sheet reports the whole tenant in its own count ("372 selected"),
     * so this is what proves the app subscribed the machines on screen rather than all of them.
     */
    @And("Add Machines count should match the machines that were ticked")
    public void countShouldMatchTheTickedMachines() {
        int ticked = notedList(SELECTED_NAMES).size();
        Assert.assertEquals(page().addMachinesCount(), ticked,
                "The popup counts " + page().addMachinesCount() + " machines after Select All"
                + " subscribed " + ticked + ": " + notedList(SELECTED_NAMES));
    }

    @When("User notes the ticked machines")
    public void userNotesTheTickedMachines() {
        List<String> ticked = page().tickedNames();
        Assert.assertFalse(ticked.isEmpty(), "No machine is ticked, so there is nothing to note");
        context.set(SELECTED_NAMES, ticked);
    }

    @Then("matching machines should be displayed in bottom sheet")
    public void matchingMachinesShouldBeDisplayed() {
        int matching = page().tileCount();
        Assert.assertTrue(matching > 0,
                "Searching \"" + context.getString(SEARCH_TEXT) + "\" left the sheet empty");
        context.set(TILES_FILTERED, matching);
    }

    @And("every machine shown should match the search text")
    public void everyMachineShownShouldMatch() {
        String wanted = context.getString(SEARCH_TEXT).toLowerCase();
        for (String name : page().tileNames()) {
            Assert.assertTrue(name.toLowerCase().contains(wanted),
                    "\"" + name + "\" does not match the search \"" + wanted + "\"");
        }
    }

    @When("User clears the machine search in bottom sheet")
    public void userClearsTheSheetSearch() {
        page().clearSheetSearch();
    }

    @Then("the full machine list should be displayed again")
    public void theFullMachineListShouldBeDisplayedAgain() {
        int restored = page().tileCount();
        Assert.assertTrue(restored >= noted(TILES_FILTERED),
                "Clearing the search left " + restored + " machines, fewer than the "
                + noted(TILES_FILTERED) + " the filter itself showed");
        String wanted = context.getString(SEARCH_TEXT).toLowerCase();
        boolean nonMatchingIsBack = false;
        for (String name : page().tileNames()) {
            if (!name.toLowerCase().contains(wanted)) {
                nonMatchingIsBack = true;
                break;
            }
        }
        Assert.assertTrue(nonMatchingIsBack,
                "Every machine still matches \"" + wanted + "\", so the filter is still applied");
    }

    // ═══════════════════════════════════════════════════════
    //  WHAT WAS ADDED AND WHAT WAS REMOVED
    // ═══════════════════════════════════════════════════════

    @Then("selected machine should be added to Machine Subscription list")
    public void selectedMachineShouldBeAdded() {
        everySelectedMachineShouldBeListed();
    }

    @Then("selected machines should be added to Machine Subscription list")
    public void selectedMachinesShouldBeAdded() {
        everySelectedMachineShouldBeListed();
    }

    @And("every selected machine should be listed in Machine Subscription")
    public void everySelectedMachineShouldBeListed() {
        List<String> selected = notedList(SELECTED_NAMES);
        List<String> rows = page().waitForSubscribedRows(
                shown -> selected.stream().allMatch(name -> shown.stream().anyMatch(row -> row.contains(name))), 10);
        for (String name : notedList(SELECTED_NAMES)) {
            boolean listed = rows.stream().anyMatch(row -> row.contains(name));
            Assert.assertTrue(listed,
                    "Machine \"" + name + "\" was selected but is not in the subscription list " + rows);
        }
    }

    @When("User clicks delete icon on one machine in list")
    public void userClicksDeleteIconOnOneMachine() {
        List<String> before = page().subscribedCodes();
        context.set(TAPPED_CODE, page().removeOneMachine());
        page().waitForSubscribedCountToSettle(before.size());
        rememberWhatWentMissing(before);
    }

    @When("User clicks delete icon multiple times quickly on one machine")
    public void userClicksDeleteIconMultipleTimes() {
        List<String> before = page().subscribedCodes();
        context.set(COUNT_BEFORE, before.size());
        page().removeOneMachineMultipleTimes();
        page().waitForSubscribedCountToSettle(before.size());
        rememberWhatWentMissing(before);
    }

    @When("User deletes all machines from Machine Subscription list")
    public void userDeletesAllMachines() {
        List<String> before = page().subscribedCodes();
        page().removeAllMachines();
        context.set(REMOVED_CODES, before);
    }

    /** Which codes the list lost, so later steps can name them instead of counting rows. */
    private void rememberWhatWentMissing(List<String> before) {
        List<String> after   = page().subscribedCodes();
        List<String> removed = new ArrayList<>();
        for (String code : before) {
            if (!after.contains(code)) {
                removed.add(code);
            }
        }
        Assert.assertFalse(removed.isEmpty(),
                "The delete icon was tapped but the list still holds every machine it had: " + after);
        context.set(REMOVED_CODES, removed);
    }

    @Then("one machine should disappear from the Machine Subscription list")
    public void oneMachineShouldDisappear() {
        List<String> removed    = notedList(REMOVED_CODES);
        List<String> subscribed = page().subscribedCodes();
        Assert.assertEquals(removed.size(), 1,
                "One tap on the delete icon removed " + removed.size() + " machines: " + removed);
        Assert.assertFalse(subscribed.contains(removed.get(0)),
                "Machine " + removed.get(0) + " is still listed after being removed");
    }

    /**
     * The row that LEAVES THE SCREEN is the one whose icon was tapped.
     *
     * It is not: the popup drops a different row and the save then removes the tapped one, which
     * is why this belongs to the scenario tagged @appdefect rather than to the delete flows.
     */
    @Then("the machine whose delete icon was tapped should disappear from the list")
    public void tappedMachineShouldDisappear() {
        String tapped = context.getString(TAPPED_CODE);
        Assert.assertNotNull(tapped, "No delete icon was tapped in this scenario");
        Assert.assertEquals(notedList(REMOVED_CODES), List.of(tapped),
                "The delete icon of " + tapped + " was tapped but the list dropped "
                + notedList(REMOVED_CODES));
    }

    @Then("the machine whose delete icon was tapped should no longer be subscribed")
    public void tappedMachineShouldNoLongerBeSubscribed() {
        String tapped = context.getString(TAPPED_CODE);
        Assert.assertNotNull(tapped, "No delete icon was tapped in this scenario");
        Assert.assertFalse(page().subscribedCodes().contains(tapped),
                "Machine " + tapped + " had its delete icon tapped and the save went through,"
                + " yet it is still subscribed: " + page().subscribedCodes());
    }

    @Then("that machine should be removed only once from Machine Subscription list")
    public void thatMachineShouldBeRemovedOnlyOnce() {
        Assert.assertEquals(notedList(REMOVED_CODES).size(), 1,
                "Rapid taps on one delete icon removed more than one machine");
        Assert.assertEquals(page().subscribedCount(), noted(COUNT_BEFORE) - 1,
                "Rapid taps on one delete icon changed the list by more than one row");
    }

    @And("remaining machines should still be displayed")
    public void remainingMachinesShouldStillBeDisplayed() {
        List<String> removed    = notedList(REMOVED_CODES);
        List<String> subscribed = page().subscribedCodes();
        Assert.assertFalse(subscribed.isEmpty(),
                "Removing one machine emptied the whole subscription");
        for (String code : notedList(CODES_BEFORE)) {
            if (!removed.contains(code)) {
                Assert.assertTrue(subscribed.contains(code),
                        "Machine " + code + " was not the one removed but has gone from the list");
            }
        }
    }
}
