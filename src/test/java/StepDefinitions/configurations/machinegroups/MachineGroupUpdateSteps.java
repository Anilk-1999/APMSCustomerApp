package StepDefinitions.configurations.machinegroups;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.machinegroups.MachineGroupCreatePage.GroupRow;
import pageObject.configurations.machinegroups.MachineGroupCreatePage.Tile;
import pageObject.configurations.machinegroups.MachineGroupUpdatePage;
import utilities.DataGenerator;
import utilities.GlobalEntityStore;
import utilities.ScenarioContext;

import java.util.ArrayList;
import java.util.List;

import static StepDefinitions.configurations.machinegroups.MachineGroupCreateSteps.GROUP_NAME;
import static StepDefinitions.configurations.machinegroups.MachineGroupCreateSteps.NAME_PENDING;
import static StepDefinitions.configurations.machinegroups.MachineGroupCreateSteps.NOTED_MACHINES;
import static StepDefinitions.configurations.machinegroups.MachineGroupCreateSteps.REMOVED;
import static StepDefinitions.configurations.machinegroups.MachineGroupCreateSteps.ROW_CURRENT;
import static StepDefinitions.configurations.machinegroups.MachineGroupCreateSteps.ROW_PREVIOUS;
import static StepDefinitions.configurations.machinegroups.MachineGroupCreateSteps.SHARED;
import static StepDefinitions.configurations.machinegroups.MachineGroupCreateSteps.SHEET_TERM;
import static StepDefinitions.configurations.machinegroups.MachineGroupCreateSteps.assertNotOffered;
import static StepDefinitions.configurations.machinegroups.MachineGroupCreateSteps.assertPopupListsExactly;
import static StepDefinitions.configurations.machinegroups.MachineGroupCreateSteps.currentName;
import static StepDefinitions.configurations.machinegroups.MachineGroupCreateSteps.names;
import static StepDefinitions.configurations.machinegroups.MachineGroupCreateSteps.notedMachines;
import static StepDefinitions.configurations.machinegroups.MachineGroupCreateSteps.picked;
import static StepDefinitions.configurations.machinegroups.MachineGroupCreateSteps.row;
import static StepDefinitions.configurations.machinegroups.MachineGroupCreateSteps.startPopupSession;
import static StepDefinitions.configurations.machinegroups.MachineGroupCreateSteps.typeInto;
import static StepDefinitions.configurations.machinegroups.MachineGroupCreateSteps.typeName;

public class MachineGroupUpdateSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private MachineGroupUpdatePage page;

    @SuppressWarnings("unused")
    public MachineGroupUpdateSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private MachineGroupUpdatePage page() {
        if (page == null) page = new MachineGroupUpdatePage(driver);
        return page;
    }

    // ═══════════════════════════════════════════════════════
    //  SETUP
    // ═══════════════════════════════════════════════════════

    @Given("User has a Machine Group of its own to rename")
    public void userHasAMachineGroupOfItsOwnToRename() {
        String name = page().createGroup(1).name();
        Assert.assertTrue(page().recordExists(name), "The Machine Group '" + name + "' was not found after creating it");
        context.set(GROUP_NAME, name);
        context.set(SHARED, Boolean.FALSE);
    }

    // ═══════════════════════════════════════════════════════
    //  SWIPE + EDIT
    // ═══════════════════════════════════════════════════════

    @When("User swipes Machine Group record from right to left")
    public void userSwipesMachineGroupRecordFromRightToLeft() {
        page().swipeRecordRightToLeft(currentName(context));
    }

    @Then("Edit and Delete should be offered on the swiped Machine Group row")
    public void editAndDeleteShouldBeOfferedOnTheSwipedRow() {
        Assert.assertTrue(page().areSwipeActionsShown(), "The swiped row does not offer both Edit and Delete");
    }

    @When("User clicks Edit on the swiped Machine Group record")
    public void userClicksEditOnTheSwipedMachineGroupRecord() {
        page().clickEditOnSwipedRow();
        startPopupSession(context);
    }

    // ═══════════════════════════════════════════════════════
    //  NAME
    // ═══════════════════════════════════════════════════════

    @When("User updates Machine Group Name with a valid value")
    public void userUpdatesMachineGroupNameWithAValidValue() {
        typeName(page(), context, DataGenerator.randomMachineGroupName());
    }

    @When("User restores the original Machine Group Name")
    public void userRestoresTheOriginalMachineGroupName() {
        typeInto(page(), context, currentName(context));
        context.set(NAME_PENDING, null);
    }

    @When("User clears Machine Group Name")
    public void userClearsMachineGroupName() {
        page().clearName();
    }

    // ═══════════════════════════════════════════════════════
    //  SAVE
    // ═══════════════════════════════════════════════════════

    @When("User clicks Save button in Machine Group popup")
    public void userClicksSaveButtonInMachineGroupPopup() {
        clearSharedIfRenaming();
        page().clickSubmitButton();
    }

    @When("User clicks Save button multiple times quickly in Machine Group popup")
    public void userClicksSaveButtonMultipleTimesQuicklyInMachineGroupPopup() {
        clearSharedIfRenaming();
        page().clickSubmitButtonMultipleTimes();
    }

    @Then("Machine Group should be updated successfully")
    public void machineGroupShouldBeUpdatedSuccessfully() {
        Assert.assertTrue(page().waitForUpdateSuccess(45),
                "Machine Group was not updated — the Edit popup is still open or the list never returned");
        String pending = context.getString(NAME_PENDING);
        if (pending != null) {
            context.set(GROUP_NAME, pending);
            context.set(NAME_PENDING, null);
        }
    }

    // ═══════════════════════════════════════════════════════
    //  THE ROW BEFORE AND AFTER
    // ═══════════════════════════════════════════════════════

    @And("Machine Group row should keep the ID it had before")
    public void machineGroupRowShouldKeepTheIdItHadBefore() {
        Assert.assertEquals(row(context, ROW_CURRENT, "current").id(), row(context, ROW_PREVIOUS, "earlier").id(),
                "The Machine Group found now is a different record from the one opened");
    }

    @And("Machine Group row should show the machine count it had before")
    public void machineGroupRowShouldShowTheMachineCountItHadBefore() {
        Assert.assertEquals(row(context, ROW_CURRENT, "current").machines(), row(context, ROW_PREVIOUS, "earlier").machines(),
                "The machine count changed");
    }

    @And("Machine Group row should show one more machine than before")
    public void machineGroupRowShouldShowOneMoreMachineThanBefore() {
        Assert.assertEquals(row(context, ROW_CURRENT, "current").machines(), row(context, ROW_PREVIOUS, "earlier").machines() + 1,
                "The machine count did not rise by exactly one");
    }

    @And("the renamed Machine Group should keep the ID it had before")
    public void theRenamedMachineGroupShouldKeepTheIdItHadBefore() {
        String name = currentName(context);
        String id = row(context, ROW_CURRENT, "renamed").id();
        List<GroupRow> named = page().renderedRows().stream().filter(g -> name.equals(g.name())).toList();
        Assert.assertTrue(named.stream().anyMatch(g -> id.equals(g.id())),
                "No Machine Group named '" + name + "' carries the renamed group's ID " + id + ": " + named);
    }

    // ═══════════════════════════════════════════════════════
    //  SAVED MACHINES
    // ═══════════════════════════════════════════════════════

    @When("User notes the machines listed in the Machine Group popup")
    public void userNotesTheMachinesListedInTheMachineGroupPopup() {
        int count = page().waitForMachineCountLabelShown(10);
        Assert.assertTrue(count > 0, "The popup shows no machines to note (count label: " + count + ")");
        List<String> listed = page().waitForPopupMachineNames(n -> n.size() == count, 10);
        Assert.assertEquals(listed.size(), count, "Machines listed vs the popup's count: " + listed);
        List<String> ids = page().checklistMachineIds();
        List<Tile> noted = new ArrayList<>();
        for (int i = 0; i < listed.size(); i++) {
            noted.add(new Tile(ids.size() == listed.size() ? ids.get(i) : null, listed.get(i)));
        }
        context.set(NOTED_MACHINES, noted);
    }

    @And("the Machine Group popup should list exactly the noted machines")
    public void theMachineGroupPopupShouldListExactlyTheNotedMachines() {
        assertPopupListsExactly(page(), names(notedMachines(context)), "the machines noted earlier");
    }

    @And("the Machine Group popup should list the noted machines plus the picked ones")
    public void theMachineGroupPopupShouldListTheNotedMachinesPlusThePickedOnes() {
        List<Tile> picked = picked(context);
        Assert.assertFalse(picked.isEmpty(), "No machine was added in this scenario");
        List<String> expected = names(notedMachines(context));
        expected.addAll(names(picked));
        assertPopupListsExactly(page(), expected, "the noted machines plus the picked ones");
    }

    @And("the Machine Group popup should list the noted machines plus the picked ones, without the removed one")
    public void theMachineGroupPopupShouldListTheNotedPlusPickedWithoutRemoved() {
        Object removed = context.get(REMOVED);
        Assert.assertNotNull(removed, "No saved machine was removed in this scenario");
        List<String> expected = names(notedMachines(context));
        expected.addAll(names(picked(context)));
        Assert.assertTrue(expected.remove(((Tile) removed).name()), "The removed machine was never listed: " + removed);
        assertPopupListsExactly(page(), expected, "the noted machines plus the picked ones, without the removed one");
    }

    @When("User removes the first saved machine from the Machine Group popup")
    public void userRemovesTheFirstSavedMachineFromTheMachineGroupPopup() {
        Tile first = notedMachines(context).get(0);
        Assert.assertNotNull(first.machineId(), "The noted machines carry no ids — they were noted outside Edit");
        page().removeMachine(first.machineId());
        context.set(REMOVED, first);
    }

    @Then("the Machine Group popup should not list the removed machine")
    public void theMachineGroupPopupShouldNotListTheRemovedMachine() {
        Tile removed = (Tile) context.get(REMOVED);
        Assert.assertNotNull(removed, "No saved machine was removed in this scenario");
        Assert.assertFalse(page().checklistMachineIds().contains(removed.machineId()),
                "Machine " + removed + " still has a remove button in the popup");
        Assert.assertFalse(page().popupMachineNames().contains(removed.name()),
                "Machine " + removed + " is still listed in the popup");
    }

    @When("User removes every machine from the Machine Group popup")
    public void userRemovesEveryMachineFromTheMachineGroupPopup() {
        page().removeEveryMachine();
        picked(context).clear();
    }

    @When("User searches Select Machines for the name of the first saved machine")
    public void userSearchesSelectMachinesForTheNameOfTheFirstSavedMachine() {
        Tile first = notedMachines(context).get(0);
        page().searchSheet(first.name());
        context.set(SHEET_TERM, first.name());
    }

    @Then("Select Machines should not offer the first saved machine")
    public void selectMachinesShouldNotOfferTheFirstSavedMachine() {
        Tile first = notedMachines(context).get(0);
        Assert.assertNotNull(first.machineId(), "The noted machines carry no ids — they were noted outside Edit");
        assertNotOffered(page(), context, first);
    }

    // ═══════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════

    private void clearSharedIfRenaming() {
        if (context.get(NAME_PENDING) != null && Boolean.TRUE.equals(context.get(SHARED))) {
            GlobalEntityStore.clear(GlobalEntityStore.MACHINE_GROUP);
        }
    }
}
