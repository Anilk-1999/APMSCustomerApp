package StepDefinitions.configurations.machinegroups;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.machinegroups.MachineGroupCreatePage;
import pageObject.configurations.machinegroups.MachineGroupCreatePage.CreatedGroup;
import pageObject.configurations.machinegroups.MachineGroupCreatePage.GroupRow;
import pageObject.configurations.machinegroups.MachineGroupCreatePage.Tile;
import utilities.DataGenerator;
import utilities.GlobalEntityStore;
import utilities.ScenarioContext;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

public class MachineGroupCreateSteps {

    static final String GROUP_NAME       = "MGROUP_NAME";
    static final String SEARCH_TERM      = "MGROUP_SEARCH_TERM";
    static final String COUNT_NOTED      = "MGROUP_COUNT_NOTED";
    static final String NAME_PENDING     = "MGROUP_NAME_PENDING";
    static final String TYPED_NAME       = "MGROUP_TYPED_NAME";
    static final String SHARED           = "MGROUP_SHARED";
    static final String ROW_CURRENT      = "MGROUP_ROW_CURRENT";
    static final String ROW_PREVIOUS     = "MGROUP_ROW_PREVIOUS";
    static final String OTHER_GROUP      = "MGROUP_OTHER_GROUP";
    static final String NOTED_TILE       = "MGROUP_NOTED_TILE";
    static final String SHEET_TERM       = "MGROUP_SHEET_TERM";
    static final String NOTED_MACHINES   = "MGROUP_NOTED_MACHINES";
    static final String REMOVED          = "MGROUP_REMOVED_MACHINE";
    static final String PICKED           = "MGROUP_PICKED";
    static final String SHEET_TICKS      = "MGROUP_SHEET_TICKS";
    static final String ROWS_BEFORE_SORT = "MGROUP_ROWS_BEFORE_SORT";
    static final String NAMED_COUNT      = "MGROUP_COUNT_";

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private MachineGroupCreatePage page;

    @SuppressWarnings("unused")
    public MachineGroupCreateSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private MachineGroupCreatePage page() {
        if (page == null) page = new MachineGroupCreatePage(driver);
        return page;
    }

    // ═══════════════════════════════════════════════════════
    //  BACKGROUND + SETUP
    // ═══════════════════════════════════════════════════════

    @And("User has already created a Machine Group")
    public void userHasAlreadyCreatedAMachineGroup() {
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.MACHINE_GROUP);
        if (name == null) {
            name = page().createGroup(2).name();
            Assert.assertTrue(page().recordExists(name), "The shared Machine Group '" + name + "' was not found after creating it");
            GlobalEntityStore.setLatestName(GlobalEntityStore.MACHINE_GROUP, name);
        }
        context.set(GROUP_NAME, name);
        context.set(SHARED, Boolean.TRUE);
    }

    @Given("another Machine Group exists with a known name")
    public void anotherMachineGroupExistsWithAKnownName() {
        CreatedGroup other = page().createGroup(1);
        Assert.assertTrue(page().recordExists(other.name()), "The other Machine Group '" + other.name() + "' was not found after creating it");
        context.set(OTHER_GROUP, other);
    }

    // ═══════════════════════════════════════════════════════
    //  LIST SCREEN
    // ═══════════════════════════════════════════════════════

    @Then("Machine Group list should be displayed")
    public void machineGroupListShouldBeDisplayed() {
        Assert.assertTrue(page().isListScreenDisplayed(), "Machine Groups list not displayed");
    }

    @And("Machine Group header should show the number of groups")
    public void machineGroupHeaderShouldShowTheNumberOfGroups() {
        String header = page().headerText();
        Assert.assertNotNull(header, "The Machine Groups header is not on screen");
        Assert.assertTrue(header.matches("Machine Groups\n[0-9]+\nAll Machine Groups In The Unit"),
                "The Machine Groups header does not read 'Machine Groups / <count> / All Machine Groups In The Unit': " + header);
        int rendered = page().renderedRows().size();
        Assert.assertTrue(rendered > 0, "The Machine Groups list renders no rows");
        Assert.assertTrue(page().headerCount() >= rendered,
                "The header counts " + page().headerCount() + " groups but " + rendered + " rows are rendered");
    }

    @And("every rendered Machine Group row should show an id, a status and a machine count")
    public void everyRenderedMachineGroupRowShouldShowAllColumns() {
        List<GroupRow> rows = page().waitForRows(r -> !r.isEmpty(), 10);
        Assert.assertFalse(rows.isEmpty(), "The Machine Groups list renders no rows");
        for (GroupRow r : rows) {
            Assert.assertTrue(r.hasIdStatusAndCount(), "A Machine Group row is missing a column: " + r);
        }
    }

    @And("Search button should be visible in Machine Group list")
    public void searchButtonShouldBeVisibleInMachineGroupList() {
        Assert.assertTrue(page().isSearchButtonVisible(), "Search button not visible on the Machine Groups list");
    }

    @And("Add button should be visible in Machine Group list")
    public void addButtonShouldBeVisibleInMachineGroupList() {
        Assert.assertTrue(page().isAddButtonVisible(), "Add button not visible on the Machine Groups list");
    }

    @And("Sort button should be visible in Machine Group list")
    public void sortButtonShouldBeVisibleInMachineGroupList() {
        Assert.assertTrue(page().isSortButtonVisible(), "Sort button not visible on the Machine Groups list");
    }

    @And("Filter button should be visible in Machine Group list")
    public void filterButtonShouldBeVisibleInMachineGroupList() {
        Assert.assertTrue(page().isFilterButtonVisible(), "Filter button not visible on the Machine Groups list");
    }

    @When("User clicks on {string} button in Machine Group list screen")
    public void userClicksAddButtonInMachineGroupListScreen(String label) {
        page().clickAddButton();
        startPopupSession(context);
    }

    @Then("User should return to Machine Group list screen")
    public void userShouldReturnToMachineGroupListScreen() {
        Assert.assertTrue(page().verifyReturnedToList(), "Not on the Machine Groups list screen");
    }

    @When("User notes the Machine Group count")
    public void userNotesTheMachineGroupCount() {
        int count = page().settledCount();
        Assert.assertTrue(count >= 0, "The Machine Groups header shows no count");
        context.set(COUNT_NOTED, count);
    }

    @And("Machine Group count should increase by 1")
    public void machineGroupCountShouldIncreaseBy1() {
        int expected = notedCount() + 1;
        Assert.assertEquals(page().waitForHeaderCount(n -> n == expected, 15), expected,
                "The Machine Group count did not rise by exactly one");
    }

    @And("Machine Group count should be unchanged")
    public void machineGroupCountShouldBeUnchanged() {
        int expected = notedCount();
        Assert.assertEquals(page().waitForHeaderCount(n -> n == expected, 10), expected, "The Machine Group count changed");
    }

    // ═══════════════════════════════════════════════════════
    //  SEARCH RESULTS + ROW CONTENT
    // ═══════════════════════════════════════════════════════

    @And("User enters newly created Machine Group Name")
    public void userEntersNewlyCreatedMachineGroupName() {
        String name = currentName(context);
        page().enterSearchText(name);
        context.set(SEARCH_TERM, name);
    }

    @And("User enters the discarded Machine Group Name")
    public void userEntersTheDiscardedMachineGroupName() {
        String pending = context.getString(NAME_PENDING);
        String discarded = pending != null ? pending : currentName(context);
        page().enterSearchText(discarded);
        context.set(SEARCH_TERM, discarded);
    }

    @Then("system should display matching Machine Groups")
    public void systemShouldDisplayMatchingMachineGroups() {
        String term = context.getString(SEARCH_TERM).toLowerCase();
        List<GroupRow> rows = page().waitForRows(r -> !r.isEmpty()
                && r.stream().allMatch(g -> g.name().toLowerCase().contains(term)), 15);
        Assert.assertFalse(rows.isEmpty(), "No Machine Groups were listed for the search '" + term + "'");
        for (GroupRow r : rows) {
            Assert.assertTrue(r.name().toLowerCase().contains(term),
                    "Search '" + term + "' listed a Machine Group that does not match it: " + r);
        }
    }

    @And("User verifies Machine Group appears in list")
    public void userVerifiesMachineGroupAppearsInList() {
        String name = currentName(context);
        List<GroupRow> rows = page().waitForRows(r -> r.stream().anyMatch(g -> name.equals(g.name())), 15);
        GroupRow found = rows.stream().filter(g -> name.equals(g.name())).findFirst().orElse(null);
        Assert.assertNotNull(found, "Machine Group '" + name + "' is not in the list. Listed: " + rows);
        Assert.assertTrue(found.hasIdStatusAndCount(), "The Machine Group row is missing a column: " + found);
        if (context.get(ROW_CURRENT) != null) context.set(ROW_PREVIOUS, context.get(ROW_CURRENT));
        context.set(ROW_CURRENT, found);
        if (Boolean.TRUE.equals(context.get(SHARED))) {
            GlobalEntityStore.setLatestName(GlobalEntityStore.MACHINE_GROUP, name);
        }
    }

    @Then("no Machine Group should be listed")
    public void noMachineGroupShouldBeListed() {
        Assert.assertTrue(page().isSearchOpen(), "The list search is not open, so an empty list proves nothing");
        List<GroupRow> rows = page().waitForRows(List::isEmpty, 10);
        Assert.assertTrue(rows.isEmpty(), "Machine Groups are listed for '" + context.getString(SEARCH_TERM) + "': " + rows);
    }

    @And("exactly {int} Machine Groups should be listed with the entered name, each with its own ID")
    public void exactlyMachineGroupsShouldBeListedWithTheEnteredName(int count) {
        String name = currentName(context);
        List<GroupRow> rows = page().waitForRows(r -> r.stream().filter(g -> name.equals(g.name())).count() == count, 10);
        List<GroupRow> named = rows.stream().filter(g -> name.equals(g.name())).toList();
        Assert.assertEquals(named.size(), count, "Machine Groups named '" + name + "': " + rows);
        Assert.assertEquals(named.stream().map(GroupRow::id).distinct().count(), (long) count,
                "Machine Groups named '" + name + "' do not each have their own ID: " + named);
    }

    @And("Machine Group row should show Status {string}")
    public void machineGroupRowShouldShowStatus(String status) {
        Assert.assertEquals(row(context, ROW_CURRENT, "current").status(), status, "Machine Group row Status");
    }

    @And("Machine Group row should show {int} machine(s)")
    public void machineGroupRowShouldShowMachines(int count) {
        Assert.assertEquals(row(context, ROW_CURRENT, "current").machines(), count, "Machine Group row machine count");
    }

    // ═══════════════════════════════════════════════════════
    //  POPUP — NAME FIELD
    // ═══════════════════════════════════════════════════════

    @And("Machine Group Name field should show the hint {string}")
    public void machineGroupNameFieldShouldShowTheHint(String hint) {
        Assert.assertEquals(page().nameHint(), hint, "Machine Group Name hint");
    }

    @And("Machine Group Name field should be empty")
    public void machineGroupNameFieldShouldBeEmpty() {
        Assert.assertEquals(page().nameValue(), "", "Machine Group Name should be empty");
    }

    @When("User enters valid Machine Group Name")
    public void userEntersValidMachineGroupName() {
        typeName(page(), context, DataGenerator.randomMachineGroupName());
    }

    @When("User enters Machine Group Name with special characters")
    public void userEntersMachineGroupNameWithSpecialCharacters() {
        typeName(page(), context, DataGenerator.randomMachineGroupName() + "@#$&*");
    }

    @When("User enters Machine Group Name with leading and trailing spaces")
    public void userEntersMachineGroupNameWithLeadingAndTrailingSpaces() {
        typeName(page(), context, "  " + DataGenerator.randomMachineGroupName() + "  ");
    }

    @When("User enters only spaces in Machine Group Name")
    public void userEntersOnlySpacesInMachineGroupName() {
        typeInto(page(), context, "     ");
    }

    @When("User enters the name of the other Machine Group")
    public void userEntersTheNameOfTheOtherMachineGroup() {
        Object other = context.get(OTHER_GROUP);
        Assert.assertNotNull(other, "No other Machine Group was created in this scenario");
        typeName(page(), context, ((CreatedGroup) other).name());
    }

    @When("User types a {int}-character Machine Group Name")
    public void userTypesACharacterMachineGroupName(int length) {
        String prefix = DataGenerator.randomMachineGroupName() + "_";
        Assert.assertTrue(prefix.length() < length, "A " + length + "-character name cannot start with '" + prefix + "'");
        String value = prefix + "N".repeat(length - prefix.length());
        String landed = page().typeName(value);
        context.set(TYPED_NAME, value);
        context.set(page().isEditPopupOpenNow() ? NAME_PENDING : GROUP_NAME, landed.trim());
    }

    @Then("Machine Group Name field should hold exactly {int} characters")
    public void machineGroupNameFieldShouldHoldExactlyCharacters(int length) {
        String typed = context.getString(TYPED_NAME);
        Assert.assertNotNull(typed, "No Machine Group Name was typed in this scenario");
        String held = page().nameValue();
        Assert.assertEquals(held.length(), length, "Characters kept by Machine Group Name: '" + held + "'");
        Assert.assertEquals(held, typed.substring(0, length), "Machine Group Name kept other text than the first " + length + " characters typed");
    }

    @Then("Machine Group Name field should contain the entered name")
    public void machineGroupNameFieldShouldContainTheEnteredName() {
        String typed = context.getString(TYPED_NAME);
        Assert.assertNotNull(typed, "No Machine Group Name was typed in this scenario");
        Assert.assertEquals(page().nameValue(), typed, "Machine Group Name field");
    }

    @Then("Machine Group Name field should show {string}")
    public void machineGroupNameFieldShouldShow(String expected) {
        Assert.assertEquals(page().waitForNameHint(expected::equals, 8), expected, "Machine Group Name hint after Submit");
    }

    @And("Machine Group Name in the popup should equal the entered name")
    public void machineGroupNameInThePopupShouldEqualTheEnteredName() {
        Assert.assertEquals(page().nameValue(), currentName(context), "Machine Group Name in the popup");
    }

    @And("Machine Group Name in the popup should match the Machine Group row")
    public void machineGroupNameInThePopupShouldMatchTheRow() {
        Assert.assertEquals(page().nameValue(), row(context, ROW_CURRENT, "current").name(), "Machine Group Name in the popup");
    }

    @And("Machine Group ID in the popup should match the Machine Group row")
    public void machineGroupIdInThePopupShouldMatchTheRow() {
        Assert.assertEquals(page().popupGroupId(), row(context, ROW_CURRENT, "current").id(), "Machine Group ID in the popup");
    }

    // ═══════════════════════════════════════════════════════
    //  POPUP — STATIC CONTENT
    // ═══════════════════════════════════════════════════════

    @And("Add Machines section should be marked mandatory")
    public void addMachinesSectionShouldBeMarkedMandatory() {
        Assert.assertTrue(page().isAddMachinesMarkedMandatory(), "'Add Machines' carries no mandatory '*'");
    }

    @And("Machine Group popup should offer no Description field and no Status control")
    public void machineGroupPopupShouldOfferNoDescriptionOrStatus() {
        Assert.assertTrue(page().isAnyPopupOpen(), "No Machine Group popup is open");
        Assert.assertTrue(page().waitForMachineCountLabelShown(5) >= 0,
                "The popup's machine count never rendered, so its fields cannot be judged");
        Assert.assertFalse(page().offersDescriptionOrStatus(),
                "The Machine Group popup offers a Description field or a Status control again");
    }

    @And("Machine Group popup button should read {string}")
    public void machineGroupPopupButtonShouldRead(String caption) {
        Assert.assertEquals(page().formButtonCaption(), caption, "Machine Group popup button");
    }

    @And("Close \"X\" button should be visible in Machine Group popup")
    public void closeButtonShouldBeVisibleInMachineGroupPopup() {
        Assert.assertTrue(page().isCloseButtonVisible(), "The popup's Close X is not visible");
    }

    // ═══════════════════════════════════════════════════════
    //  POPUP — MACHINES
    // ═══════════════════════════════════════════════════════

    @And("Machine Group machine count should read {int}")
    public void machineGroupMachineCountShouldRead(int count) {
        Assert.assertEquals(page().waitForMachineCountLabel(count, 8), count, "Machine count shown in the popup");
    }

    @And("Machine Group machine count should match the Machine Group row")
    public void machineGroupMachineCountShouldMatchTheRow() {
        int expected = row(context, ROW_CURRENT, "current").machines();
        Assert.assertEquals(page().waitForMachineCountLabel(expected, 10), expected, "Machine count shown in the popup");
    }

    @And("the number of machines listed should match the Machine Group row")
    public void theNumberOfMachinesListedShouldMatchTheRow() {
        int expected = row(context, ROW_CURRENT, "current").machines();
        List<String> listed = page().waitForPopupMachineNames(n -> n.size() == expected, 10);
        Assert.assertEquals(listed.size(), expected, "Machines listed in the popup: " + listed);
    }

    @And("no machine should be listed in the Machine Group popup")
    public void noMachineShouldBeListedInTheMachineGroupPopup() {
        Assert.assertTrue(page().isAnyPopupOpen(), "No Machine Group popup is open");
        List<String> listed = page().waitForPopupMachineNames(List::isEmpty, 5);
        Assert.assertTrue(listed.isEmpty(), "Machines are listed in the popup: " + listed);
    }

    @And("every listed machine should have a remove button")
    public void everyListedMachineShouldHaveARemoveButton() {
        Assert.assertTrue(page().everyListedMachineHasARemoveButton(),
                "Listed machines " + page().popupMachineNames() + " vs remove buttons " + page().checklistMachineIds());
    }

    @And("the Machine Group popup should list exactly the picked machines")
    public void theMachineGroupPopupShouldListExactlyThePickedMachines() {
        List<Tile> picked = picked(context);
        Assert.assertFalse(picked.isEmpty(), "No machine was added in this scenario");
        assertPopupListsExactly(page(), names(picked), "the machines picked");
    }

    @When("User removes picked machine {int} from the Machine Group popup")
    public void userRemovesPickedMachineFromTheMachineGroupPopup(int number) {
        Tile tile = pickedMachine(number);
        page().removeMachine(tile.machineId());
        picked(context).remove(tile);
    }

    // ═══════════════════════════════════════════════════════
    //  SELECT MACHINES SHEET
    // ═══════════════════════════════════════════════════════

    @When("User clicks the Add Machines button")
    public void userClicksTheAddMachinesButton() {
        page().clickAddMachines();
        sheetTicks(context).clear();
    }

    @When("User clicks the Add Machines button twice quickly")
    public void userClicksTheAddMachinesButtonTwiceQuickly() {
        page().doubleTapAddMachines();
        sheetTicks(context).clear();
    }

    @Then("exactly one Select Machines sheet should be open")
    public void exactlyOneSelectMachinesSheetShouldBeOpen() {
        Assert.assertTrue(page().isSheetDisplayed(), "Select Machines did not open");
        Assert.assertEquals(page().sheetCount(), 1, "Select Machines sheets open");
    }

    @Then("Select Machines sheet should be displayed")
    public void selectMachinesSheetShouldBeDisplayed() {
        Assert.assertTrue(page().isSheetDisplayed(), "Select Machines is not open");
    }

    @Then("Select Machines sheet should be closed")
    public void selectMachinesSheetShouldBeClosed() {
        Assert.assertTrue(page().waitForSheetClosed(8), "Select Machines is still open");
    }

    @And("Select Machines search field should show the hint {string}")
    public void selectMachinesSearchFieldShouldShowTheHint(String hint) {
        Assert.assertEquals(page().sheetSearchHint(), hint, "Select Machines search hint");
    }

    @And("Select Machines should offer Select All")
    public void selectMachinesShouldOfferSelectAll() {
        Assert.assertTrue(page().isSelectAllPresent(), "Select Machines offers no Select All");
    }

    @And("every machine tile should have an unticked check box")
    public void everyMachineTileShouldHaveAnUntickedCheckBox() {
        List<Tile> tiles = page().waitForSheetTiles(t -> !t.isEmpty(), 10);
        Assert.assertFalse(tiles.isEmpty(), "Select Machines lists no machines");
        Assert.assertEquals(page().tileCheckBoxCount(), tiles.size(), "Check boxes vs machine tiles");
        for (Tile tile : tiles) {
            Assert.assertNotNull(tile.name(), "A machine tile has no name: " + tile);
            Assert.assertFalse(tile.name().isBlank(), "A machine tile has no name: " + tile);
            Assert.assertFalse(page().isTileTicked(tile.machineId()), "Machine " + tile + " is ticked before any tap");
        }
    }

    @And("Select Machines Submit should be disabled")
    public void selectMachinesSubmitShouldBeDisabled() {
        Assert.assertFalse(page().isSheetSubmitEnabled(), "Select Machines Submit is enabled");
    }

    @And("Select Machines Submit should be enabled")
    public void selectMachinesSubmitShouldBeEnabled() {
        Assert.assertTrue(page().isSheetSubmitEnabled(), "Select Machines Submit is disabled");
    }

    @When("User ticks machine {int} in Select Machines")
    public void userTicksMachineInSelectMachines(int position) {
        List<Tile> tiles = page().waitForSheetTiles(t -> t.size() >= position, 10);
        Assert.assertTrue(tiles.size() >= position, "Select Machines lists " + tiles.size() + " machines; " + position + " is needed");
        Tile tile = tiles.get(position - 1);
        page().setTileTicked(tile.machineId(), true);
        sheetTicks(context).put(position, tile);
    }

    @When("User unticks machine {int} in Select Machines")
    public void userUnticksMachineInSelectMachines(int position) {
        Tile tile = sheetTicks(context).remove(position);
        Assert.assertNotNull(tile, "Machine " + position + " was never ticked in this sheet");
        page().setTileTicked(tile.machineId(), false);
    }

    @Then("machine {int} should be ticked in Select Machines")
    public void machineShouldBeTickedInSelectMachines(int position) {
        Tile tile = sheetTicks(context).get(position);
        Assert.assertNotNull(tile, "Machine " + position + " was never ticked in this sheet");
        Assert.assertTrue(page().isTileTicked(tile.machineId()), "Machine " + tile + " is not ticked");
    }

    @Then("machine {int} should be unticked in Select Machines")
    public void machineShouldBeUntickedInSelectMachines(int position) {
        List<Tile> tiles = page().sheetTiles();
        Assert.assertTrue(tiles.size() >= position, "Select Machines lists " + tiles.size() + " machines");
        Assert.assertFalse(page().isTileTicked(tiles.get(position - 1).machineId()),
                "Machine " + tiles.get(position - 1) + " is still ticked");
    }

    @When("User submits Select Machines")
    public void userSubmitsSelectMachines() {
        Map<Integer, Tile> ticks = sheetTicks(context);
        Assert.assertFalse(ticks.isEmpty(), "No machine was ticked in this sheet");
        page().submitSheet();
        picked(context).addAll(ticks.values());
        ticks.clear();
    }

    @When("User dismisses Select Machines")
    public void userDismissesSelectMachines() {
        page().dismissSheet();
        sheetTicks(context).clear();
    }

    @When("User searches Select Machines for the name of the machine at position {int}")
    public void userSearchesSelectMachinesForTheNameOfTheMachineAtPosition(int position) {
        List<Tile> tiles = page().waitForSheetTiles(t -> t.size() >= position, 10);
        Assert.assertTrue(tiles.size() >= position, "Select Machines lists " + tiles.size() + " machines; " + position + " is needed");
        Tile tile = tiles.get(position - 1);
        context.set(NOTED_TILE, tile);
        page().searchSheet(tile.name());
        context.set(SHEET_TERM, tile.name());
    }

    @When("User searches Select Machines for the noted machine's name in upper case")
    public void userSearchesSelectMachinesForTheNotedMachinesNameInUpperCase() {
        String term = notedTile().name().toUpperCase();
        page().searchSheet(term);
        context.set(SHEET_TERM, term);
    }

    @When("User searches Select Machines for a machine that does not exist")
    public void userSearchesSelectMachinesForAMachineThatDoesNotExist() {
        String term = "NoSuchMachine" + (System.currentTimeMillis() % 100000);
        page().searchSheet(term);
        context.set(SHEET_TERM, term);
    }

    @When("User searches Select Machines for the name of picked machine {int}")
    public void userSearchesSelectMachinesForTheNameOfPickedMachine(int number) {
        Tile tile = pickedMachine(number);
        page().searchSheet(tile.name());
        context.set(SHEET_TERM, tile.name());
    }

    @Then("Select Machines should list only machines matching the search")
    public void selectMachinesShouldListOnlyMachinesMatchingTheSearch() {
        String term = context.getString(SHEET_TERM).toLowerCase();
        List<Tile> tiles = page().waitForSheetTiles(t -> !t.isEmpty()
                && t.stream().allMatch(m -> m.name().toLowerCase().contains(term)), 10);
        Assert.assertFalse(tiles.isEmpty(), "Searching Select Machines for '" + term + "' lists nothing");
        for (Tile tile : tiles) {
            Assert.assertTrue(tile.name().toLowerCase().contains(term),
                    "Searching Select Machines for '" + term + "' listed " + tile);
        }
    }

    @And("the noted machine should be offered in Select Machines")
    public void theNotedMachineShouldBeOfferedInSelectMachines() {
        Tile noted = notedTile();
        List<Tile> tiles = page().waitForSheetTiles(t -> t.contains(noted), 10);
        Assert.assertTrue(tiles.contains(noted), "Select Machines does not offer " + noted + ": " + tiles);
    }

    @When("User ticks the noted machine in Select Machines")
    public void userTicksTheNotedMachineInSelectMachines() {
        Tile noted = notedTile();
        page().setTileTicked(noted.machineId(), true);
        sheetTicks(context).put(-1, noted);
    }

    @Then("the noted machine should be ticked in Select Machines")
    public void theNotedMachineShouldBeTickedInSelectMachines() {
        Tile noted = notedTile();
        List<Tile> tiles = page().waitForSheetTiles(t -> t.contains(noted), 10);
        Assert.assertTrue(tiles.contains(noted), "Select Machines does not show " + noted);
        Assert.assertTrue(page().isTileTicked(noted.machineId()), "Machine " + noted + " is not ticked");
    }

    @And("exactly {int} machine(s) should be ticked in Select Machines")
    public void exactlyMachinesShouldBeTickedInSelectMachines(int count) {
        Assert.assertEquals(page().tickedTileCount(), count, "Ticked machines in Select Machines");
    }

    @Then("Select Machines should show no results")
    public void selectMachinesShouldShowNoResults() {
        Assert.assertTrue(page().sheetShowsNoResults(10), "Select Machines does not say 'No results found'");
        Assert.assertTrue(page().sheetTiles().isEmpty(), "Select Machines lists machines: " + page().sheetTiles());
    }

    @When("User clears the Select Machines search with its clear button")
    public void userClearsTheSelectMachinesSearchWithItsClearButton() {
        page().clearSheetSearchWithButton();
    }

    @Then("Select Machines should not offer picked machine {int}")
    public void selectMachinesShouldNotOfferPickedMachine(int number) {
        assertNotOffered(page(), context, pickedMachine(number));
    }

    @When("User taps Select All in Select Machines")
    public void userTapsSelectAllInSelectMachines() {
        page().clickSelectAll();
    }

    @Then("every listed machine tile should be ticked")
    public void everyListedMachineTileShouldBeTicked() {
        int boxes = page().tileCheckBoxCount();
        Assert.assertTrue(boxes > 0, "Select Machines lists no machines");
        int ticked = page().waitForTickedTileCount(n -> n == page().tileCheckBoxCount(), 5);
        Assert.assertEquals(ticked, page().tileCheckBoxCount(), "Ticked tiles vs listed tiles after Select All");
    }

    // ═══════════════════════════════════════════════════════
    //  SUBMIT / CLOSE / BANNERS
    // ═══════════════════════════════════════════════════════

    @When("User clicks Submit button in Machine Group popup")
    public void userClicksSubmitButtonInMachineGroupPopup() {
        page().clickSubmitButton();
    }

    @When("User clicks Submit button multiple times in Machine Group popup")
    public void userClicksSubmitButtonMultipleTimesInMachineGroupPopup() {
        page().clickSubmitButtonMultipleTimes();
    }

    @Then("Machine Group should be created successfully")
    public void machineGroupShouldBeCreatedSuccessfully() {
        Assert.assertTrue(page().waitForCreateSuccess(45),
                "Machine Group was not created — the Add popup is still open or the list never returned");
    }

    @When("User clicks Close \"X\" button in Machine Group popup")
    public void userClicksCloseButtonInMachineGroupPopup() {
        page().clickCloseButton();
    }

    @Then("Machine Group popup should be closed")
    public void machineGroupPopupShouldBeClosed() {
        boolean closed = page().waitForAllPopupsClosed(10);
        Assert.assertTrue(closed, page().isExitAlertPresentNow()
                ? "The Confirmation Alert appeared instead of the popup closing"
                : "A Machine Group popup is still open");
    }

    @And("Machine Group popup should still be displayed")
    public void machineGroupPopupShouldStillBeDisplayed() {
        Assert.assertTrue(page().isAnyPopupOpen(), "The Machine Group popup closed even though the save was rejected");
    }

    @Then("the Machine Group banner should read {string}")
    public void theMachineGroupBannerShouldRead(String message) {
        String missing = page().bannerMissing(message, 8);
        Assert.assertNull(missing, "Machine Group: the banner '" + message + "' did not appear. On screen meanwhile: " + missing);
    }

    @When("User dismisses the Machine Group banner {string}")
    public void userDismissesTheMachineGroupBanner(String message) {
        page().dismissBanner(message);
    }

    @Then("the Machine Group banner {string} should be gone")
    public void theMachineGroupBannerShouldBeGone(String message) {
        Assert.assertTrue(page().waitForBannerGone(message, 3), "The banner '" + message + "' is still on screen");
    }

    // ═══════════════════════════════════════════════════════
    //  EXIT CONFIRMATION
    // ═══════════════════════════════════════════════════════

    @Then("exit Confirmation Alert should be displayed for Machine Group")
    public void exitConfirmationAlertShouldBeDisplayedForMachineGroup() {
        Assert.assertTrue(page().isExitAlertDisplayed(5), "The exit Confirmation Alert did not appear");
        Assert.assertTrue(page().isExitAlertMessageShown(), "The Confirmation Alert does not carry the exit warning");
    }

    @When("User clicks \"Yes, Exit\" on the Machine Group Confirmation Alert")
    public void userClicksYesExitOnTheMachineGroupConfirmationAlert() {
        page().confirmExit();
    }

    @When("User dismisses the Machine Group Confirmation Alert")
    public void userDismissesTheMachineGroupConfirmationAlert() {
        page().dismissExitAlert();
    }

    @Then("the Machine Group Confirmation Alert should be closed")
    public void theMachineGroupConfirmationAlertShouldBeClosed() {
        Assert.assertTrue(page().waitForExitAlertGone(5), "The Confirmation Alert is still open");
    }

    // ═══════════════════════════════════════════════════════
    //  OPENING A RECORD
    // ═══════════════════════════════════════════════════════

    @When("User clicks on the Machine Group record")
    public void userClicksOnTheMachineGroupRecord() {
        page().clickRecordByName(currentName(context));
    }

    // ═══════════════════════════════════════════════════════
    //  SORT
    // ═══════════════════════════════════════════════════════

    @When("User clicks the Sort button on the Machine Groups list")
    public void userClicksTheSortButtonOnTheMachineGroupsList() {
        page().openSortPopup();
    }

    @Then("Machine Group Sort popup should be displayed")
    public void machineGroupSortPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isSortPopupDisplayed(), "The Machine Group Sort popup is not open");
    }

    @And("Machine Group Sort popup should offer {string}")
    public void machineGroupSortPopupShouldOffer(String option) {
        Assert.assertTrue(page().isSortOptionOffered(option),
                "The Machine Group Sort popup does not offer '" + option + "' with Asc and Desc");
    }

    @When("User closes the Machine Group Sort popup with its X")
    public void userClosesTheMachineGroupSortPopupWithItsX() {
        page().closeSortOrFilterPopup();
    }

    @Then("Machine Group Sort popup should be closed")
    public void machineGroupSortPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForSortPopupClosed(8), "The Machine Group Sort popup is still open");
    }

    @When("User chooses {string} {string} in the Machine Group Sort popup")
    public void userChoosesInTheMachineGroupSortPopup(String option, String direction) {
        page().chooseSort(option, direction);
    }

    @And("User applies the Machine Group Sort")
    public void userAppliesTheMachineGroupSort() {
        context.set(ROWS_BEFORE_SORT, page().renderedRows());
        page().applySort();
    }

    @And("Machine Groups should be ordered by name {string}")
    public void machineGroupsShouldBeOrderedByName(String direction) {
        assertOrdered(GroupRow::name, nameOrder(), direction, "name");
    }

    @And("Machine Groups should be ordered by id {string}")
    public void machineGroupsShouldBeOrderedById(String direction) {
        assertOrdered(GroupRow::idNumber, Comparator.naturalOrder(), direction, "id");
    }

    @And("Machine Groups should be grouped by Status")
    @SuppressWarnings("unchecked")
    public void machineGroupsShouldBeGroupedByStatus() {
        List<GroupRow> before = (List<GroupRow>) context.get(ROWS_BEFORE_SORT);
        Assert.assertNotNull(before, "The rows before the sort were never noted in this scenario");
        page().waitForRows(r -> !r.equals(before), 6);
        List<GroupRow> rows = page().waitForRows(r -> r.size() >= 2 && changes(keys(r, GroupRow::status)) <= 1, 12);
        Assert.assertTrue(rows.size() >= 2, "Only " + rows.size() + " Machine Group row(s) are rendered — grouping cannot be judged");
        Assert.assertTrue(changes(keys(rows, GroupRow::status)) <= 1,
                "Machine Groups are not grouped by Status: " + keys(rows, GroupRow::status));
    }

    @And("the first Machine Group row should have Status {string}")
    public void theFirstMachineGroupRowShouldHaveStatus(String status) {
        List<GroupRow> rows = page().waitForRows(r -> !r.isEmpty() && status.equals(r.get(0).status()), 12);
        Assert.assertFalse(rows.isEmpty(), "The Machine Groups list renders no rows");
        Assert.assertEquals(rows.get(0).status(), status, "Status of the first Machine Group row. Rows: " + rows);
    }

    // ═══════════════════════════════════════════════════════
    //  FILTER
    // ═══════════════════════════════════════════════════════

    @When("User clicks the Filter button on the Machine Groups list")
    public void userClicksTheFilterButtonOnTheMachineGroupsList() {
        page().openFilterPopup();
    }

    @Then("Machine Group Filter popup should be displayed")
    public void machineGroupFilterPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isFilterPopupDisplayed(), "The Machine Group Filter popup is not open");
    }

    @And("Machine Group Filter popup should offer {string} under {string}")
    public void machineGroupFilterPopupShouldOfferUnder(String chip, String group) {
        Assert.assertTrue(page().isFilterChipUnderGroup(chip, group),
                "The Machine Group Filter popup does not offer '" + chip + "' under '" + group + "'");
    }

    @And("Machine Group Filter popup should offer exactly {int} chips")
    public void machineGroupFilterPopupShouldOfferExactlyChips(int count) {
        Assert.assertEquals(page().filterChipCount(), count, "Filter chips in the Machine Group Filter popup");
    }

    @When("User closes the Machine Group Filter popup with its X")
    public void userClosesTheMachineGroupFilterPopupWithItsX() {
        page().closeSortOrFilterPopup();
    }

    @Then("Machine Group Filter popup should be closed")
    public void machineGroupFilterPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForFilterPopupClosed(8), "The Machine Group Filter popup is still open");
    }

    @When("User selects the {string} Machine Group filter chip")
    public void userSelectsTheMachineGroupFilterChip(String chip) {
        page().selectFilterChip(chip);
    }

    @And("User applies the Machine Group Filter")
    public void userAppliesTheMachineGroupFilter() {
        page().applyFilter();
    }

    @And("every rendered Machine Group should have Status {string}")
    public void everyRenderedMachineGroupShouldHaveStatus(String status) {
        List<GroupRow> rows = page().waitForRows(r -> !r.isEmpty() && r.stream().allMatch(g -> status.equals(g.status())), 12);
        Assert.assertFalse(rows.isEmpty(), "The filtered Machine Groups list renders no rows");
        for (GroupRow r : rows) {
            Assert.assertEquals(r.status(), status, "A Machine Group with the wrong Status survived the filter: " + r);
        }
    }

    @And("User notes the filtered Machine Group count as {string}")
    public void userNotesTheFilteredMachineGroupCountAs(String label) {
        int total = notedCount();
        int count = page().waitForHeaderCount(n -> n >= 0 && n != total, 6);
        Assert.assertTrue(count >= 0, "The Machine Groups header shows no count after filtering");
        context.set(NAMED_COUNT + label, count);
    }

    @And("the {string} and {string} Machine Group counts should add up to the noted count")
    public void theMachineGroupCountsShouldAddUpToTheNotedCount(String first, String second) {
        Object a = context.get(NAMED_COUNT + first);
        Object b = context.get(NAMED_COUNT + second);
        Assert.assertNotNull(a, "No '" + first + "' count was noted");
        Assert.assertNotNull(b, "No '" + second + "' count was noted");
        Assert.assertEquals((int) (Integer) a + (Integer) b, notedCount(),
                "'" + first + "' (" + a + ") plus '" + second + "' (" + b + ") Machine Groups");
    }

    // ═══════════════════════════════════════════════════════
    //  LIST SEARCH
    // ═══════════════════════════════════════════════════════

    @And("User enters the Machine Group search term {string}")
    public void userEntersTheMachineGroupSearchTerm(String which) {
        String term = switch (which) {
            case "the exact name"             -> currentName(context);
            case "a partial name"             -> currentName(context).substring(0, currentName(context).length() - 2);
            case "the name in upper case"     -> currentName(context).toUpperCase();
            case "the name in lower case"     -> currentName(context).toLowerCase();
            case "a name that does not exist" -> "NoSuchGroup" + (System.currentTimeMillis() % 100000);
            default -> throw new IllegalArgumentException("Unknown Machine Group search term: " + which);
        };
        page().enterSearchText(term);
        context.set(SEARCH_TERM, term);
    }

    @Then("Machine Group search results should be {string}")
    public void machineGroupSearchResultsShouldBe(String result) {
        String term = context.getString(SEARCH_TERM);
        Assert.assertNotNull(term, "No Machine Group search term was entered in this scenario");
        switch (result) {
            case "the Machine Group listed" -> {
                String name = currentName(context);
                String lower = term.toLowerCase();
                List<GroupRow> rows = page().waitForRows(r -> r.stream().anyMatch(g -> name.equals(g.name()))
                        && r.stream().allMatch(g -> g.name().toLowerCase().contains(lower)), 15);
                Assert.assertTrue(rows.stream().anyMatch(g -> name.equals(g.name())),
                        "Searching '" + term + "' did not list '" + name + "'. Listed: " + rows);
                for (GroupRow r : rows) {
                    Assert.assertTrue(r.name().toLowerCase().contains(lower),
                            "Searching '" + term + "' listed a Machine Group that does not match it: " + r);
                }
            }
            case "no Machine Groups listed" -> {
                Assert.assertTrue(page().isSearchOpen(), "The list search is not open, so an empty list proves nothing");
                List<GroupRow> rows = page().waitForRows(List::isEmpty, 10);
                Assert.assertEquals(rows, Collections.emptyList(), "Searching '" + term + "' listed Machine Groups");
            }
            default -> throw new IllegalArgumentException("Unknown Machine Group search result: " + result);
        }
    }

    @And("the Machine Group header should count exactly the listed groups")
    public void theMachineGroupHeaderShouldCountExactlyTheListedGroups() {
        List<GroupRow> rows = page().renderedRows();
        Assert.assertFalse(rows.isEmpty(), "The search lists no Machine Groups");
        Assert.assertEquals(page().waitForHeaderCount(n -> n == rows.size(), 8), rows.size(),
                "The header count while searching vs the listed groups " + rows);
    }

    // ═══════════════════════════════════════════════════════
    //  LIST NAVIGATION
    // ═══════════════════════════════════════════════════════

    @When("User goes back to Account Preferences from the Machine Groups list")
    public void userGoesBackToAccountPreferencesFromTheMachineGroupsList() {
        page().goBackToAccountPreferences();
    }

    // ═══════════════════════════════════════════════════════
    //  SHARED HELPERS
    // ═══════════════════════════════════════════════════════

    static String currentName(ScenarioContext context) {
        String name = context.getString(GROUP_NAME);
        Assert.assertNotNull(name, "No Machine Group name is known in this scenario");
        return name;
    }

    static GroupRow row(ScenarioContext context, String key, String what) {
        Object row = context.get(key);
        Assert.assertNotNull(row, "No " + what + " Machine Group row was recorded — the search block must run first");
        return (GroupRow) row;
    }

    @SuppressWarnings("unchecked")
    static List<Tile> picked(ScenarioContext context) {
        Object picked = context.get(PICKED);
        if (picked == null) {
            picked = new ArrayList<Tile>();
            context.set(PICKED, picked);
        }
        return (List<Tile>) picked;
    }

    @SuppressWarnings("unchecked")
    static Map<Integer, Tile> sheetTicks(ScenarioContext context) {
        Object ticks = context.get(SHEET_TICKS);
        if (ticks == null) {
            ticks = new LinkedHashMap<Integer, Tile>();
            context.set(SHEET_TICKS, ticks);
        }
        return (Map<Integer, Tile>) ticks;
    }

    static void startPopupSession(ScenarioContext context) {
        picked(context).clear();
        sheetTicks(context).clear();
    }

    @SuppressWarnings("unchecked")
    static List<Tile> notedMachines(ScenarioContext context) {
        Object noted = context.get(NOTED_MACHINES);
        Assert.assertNotNull(noted, "The machines listed in the popup were never noted in this scenario");
        return (List<Tile>) noted;
    }

    static List<String> names(List<Tile> tiles) {
        List<String> out = new ArrayList<>();
        for (Tile tile : tiles) out.add(tile.name());
        return out;
    }

    static void assertPopupListsExactly(MachineGroupCreatePage page, List<String> expected, String what) {
        List<String> want = sorted(expected);
        List<String> listed = page.waitForPopupMachineNames(n -> sorted(n).equals(want), 10);
        Assert.assertEquals(sorted(listed), want, "Machines listed in the popup vs " + what);
    }

    static void assertNotOffered(MachineGroupCreatePage page, ScenarioContext context, Tile machine) {
        String term = context.getString(SHEET_TERM).toLowerCase();
        List<Tile> tiles = page.waitForSheetTiles(t -> t.stream().allMatch(m -> m.name().toLowerCase().contains(term))
                && (!t.isEmpty() || page.sheetShowsNoResults(0)), 10);
        Assert.assertTrue(page.sheetSearchText().equalsIgnoreCase(term), "The sheet search does not hold '" + term + "'");
        Assert.assertFalse(page.isTileOffered(machine.machineId()),
                "Select Machines offers " + machine + " although it is already in the group. Listed: " + tiles);
    }

    static void typeInto(MachineGroupCreatePage page, ScenarioContext context, String value) {
        String landed = page.typeName(value);
        for (int attempt = 2; attempt <= 3 && !value.equals(landed); attempt++) {
            landed = page.typeName(value);
        }
        if (!value.equals(landed)) {
            throw new IllegalStateException("Typed '" + value + "' into Machine Group Name three times but it holds '" + landed + "'");
        }
        context.set(TYPED_NAME, value);
    }

    static void typeName(MachineGroupCreatePage page, ScenarioContext context, String value) {
        typeInto(page, context, value);
        context.set(page.isEditPopupOpenNow() ? NAME_PENDING : GROUP_NAME, value.trim());
    }

    private static List<String> sorted(List<String> values) {
        List<String> copy = new ArrayList<>(values);
        copy.sort(String::compareTo);
        return copy;
    }

    private static Comparator<String> nameOrder() {
        Collator collator = Collator.getInstance(Locale.ENGLISH);
        collator.setStrength(Collator.SECONDARY);
        return collator::compare;
    }

    private int notedCount() {
        Object noted = context.get(COUNT_NOTED);
        Assert.assertNotNull(noted, "The Machine Group count was never noted in this scenario");
        return (Integer) noted;
    }

    private Tile notedTile() {
        Object tile = context.get(NOTED_TILE);
        Assert.assertNotNull(tile, "No machine was noted in Select Machines in this scenario");
        return (Tile) tile;
    }

    private Tile pickedMachine(int number) {
        List<Tile> picked = picked(context);
        Assert.assertTrue(number >= 1 && number <= picked.size(),
                "Only " + picked.size() + " machine(s) were added in this scenario; machine " + number + " does not exist");
        return picked.get(number - 1);
    }

    private <T> void assertOrdered(Function<GroupRow, T> key, Comparator<T> order, String direction, String what) {
        Comparator<T> expectedOrder = "desc".equalsIgnoreCase(direction) ? order.reversed() : order;
        List<GroupRow> rows = page().waitForRows(r -> r.size() >= 2 && isOrdered(keys(r, key), expectedOrder), 12);
        Assert.assertTrue(rows.size() >= 2, "Only " + rows.size() + " Machine Group row(s) are rendered — an order cannot be judged");
        List<T> actual = keys(rows, key);
        List<T> expected = new ArrayList<>(actual);
        expected.sort(expectedOrder);
        Assert.assertEquals(actual, expected, "Machine Groups are not ordered by " + what + " " + direction + ". Rows: " + rows);
    }

    private static <T> List<T> keys(List<GroupRow> rows, Function<GroupRow, T> key) {
        List<T> out = new ArrayList<>();
        for (GroupRow r : rows) out.add(key.apply(r));
        return out;
    }

    private static <T> boolean isOrdered(List<T> values, Comparator<T> order) {
        for (int i = 1; i < values.size(); i++) {
            if (order.compare(values.get(i - 1), values.get(i)) > 0) return false;
        }
        return true;
    }

    private static int changes(List<String> values) {
        int changes = 0;
        for (int i = 1; i < values.size(); i++) {
            if (!values.get(i).equals(values.get(i - 1))) changes++;
        }
        return changes;
    }
}
