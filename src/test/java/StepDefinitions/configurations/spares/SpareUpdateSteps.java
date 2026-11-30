package StepDefinitions.configurations.spares;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.spares.SpareCreatePage.Field;
import pageObject.configurations.spares.SpareCreatePage.SpareRow;
import pageObject.configurations.spares.SpareUpdatePage;
import utilities.GlobalEntityStore;
import utilities.ScenarioContext;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static StepDefinitions.configurations.spares.SpareCreateSteps.PENDING;
import static StepDefinitions.configurations.spares.SpareCreateSteps.ROW_CURRENT;
import static StepDefinitions.configurations.spares.SpareCreateSteps.ROW_PREVIOUS;
import static StepDefinitions.configurations.spares.SpareCreateSteps.SAVED;
import static StepDefinitions.configurations.spares.SpareCreateSteps.SHARED;
import static StepDefinitions.configurations.spares.SpareCreateSteps.SHARED_VALUES;
import static StepDefinitions.configurations.spares.SpareCreateSteps.createdSpare;
import static StepDefinitions.configurations.spares.SpareCreateSteps.currentRowId;
import static StepDefinitions.configurations.spares.SpareCreateSteps.row;
import static StepDefinitions.configurations.spares.SpareCreateSteps.saved;
import static StepDefinitions.configurations.spares.SpareCreateSteps.startForm;
import static StepDefinitions.configurations.spares.SpareCreateSteps.typeExact;
import static StepDefinitions.configurations.spares.SpareCreateSteps.values;

public class SpareUpdateSteps {

    static final String NOTED = "SPARE_NOTED";

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private SpareUpdatePage page;

    @SuppressWarnings("unused")
    public SpareUpdateSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private SpareUpdatePage page() {
        if (page == null) page = new SpareUpdatePage(driver);
        return page;
    }

    // ═══════════════════════════════════════════════════════
    //  SETUP
    // ═══════════════════════════════════════════════════════

    @Given("User has a Spare of its own to edit")
    public void userHasASpareOfItsOwnToEdit() {
        context.set(SAVED, createdSpare(page()));
        context.set(SHARED, Boolean.FALSE);
        context.set(ROW_CURRENT, null);
        context.set(ROW_PREVIOUS, null);
    }

    // ═══════════════════════════════════════════════════════
    //  SWIPE + EDIT
    // ═══════════════════════════════════════════════════════

    @When("User swipes Spare record from right to left")
    public void userSwipesSpareRecordFromRightToLeft() {
        page().swipeRecordRightToLeft(saved(context, Field.NAME), currentRowId(context));
    }

    @Then("Edit should be offered on the swiped Spare row")
    public void editShouldBeOfferedOnTheSwipedRow() {
        Assert.assertTrue(page().isRowEditShown(), "The swiped row does not offer Edit");
    }

    @And("Delete should be offered on the swiped Spare row")
    public void deleteShouldBeOfferedOnTheSwipedRow() {
        Assert.assertTrue(page().isRowDeleteShown(), "The swiped row does not offer Delete");
    }

    @When("User clicks Edit on the swiped Spare record")
    public void userClicksEditOnTheSwipedSpareRecord() {
        page().clickEditOnSwipedRow();
        startForm(context, values(context, SAVED));
    }

    @When("User retypes the saved Spare Name")
    public void userRetypesTheSavedSpareName() {
        typeExact(page(), context, Field.NAME, saved(context, Field.NAME));
    }

    @And("^(Spare Name|Spare Code|UOM|Description) field should be editable in Edit$")
    public void fieldShouldBeEditableInEdit(String field) {
        Assert.assertTrue(page().isEditable(Field.of(field)), field + " cannot be changed in Edit Spare");
    }

    @And("Current Stock field should be read-only in Edit")
    public void currentStockFieldShouldBeReadOnlyInEdit() {
        Assert.assertTrue(page().isReadOnly(Field.CURRENT_STOCK),
                "Current Stock is editable in Edit Spare — the stock changes only through Stock Update");
    }

    // ═══════════════════════════════════════════════════════
    //  SAVE
    // ═══════════════════════════════════════════════════════

    @When("User clicks Save button in Spare popup")
    public void userClicksSaveButtonInSparePopup() {
        forgetSharedIfChanging();
        page().clickSubmitButton();
    }

    @When("User clicks Save button multiple times quickly in Spare popup")
    public void userClicksSaveButtonMultipleTimesQuicklyInSparePopup() {
        forgetSharedIfChanging();
        page().clickSubmitButtonMultipleTimes();
    }

    @Then("Spare should be updated successfully")
    public void spareShouldBeUpdatedSuccessfully() {
        Assert.assertTrue(page().waitForUpdateSuccess(30),
                "Spare was not updated — the Edit popup is still open or the list never returned");
        Map<Field, String> savedNow = new EnumMap<>(values(context, PENDING));
        context.set(SAVED, savedNow);
        if (Boolean.TRUE.equals(context.get(SHARED))) {
            SHARED_VALUES.clear();
            SHARED_VALUES.putAll(savedNow);
            GlobalEntityStore.setLatestName(GlobalEntityStore.SPARE, savedNow.get(Field.NAME));
        }
    }

    // ═══════════════════════════════════════════════════════
    //  THE ROW BEFORE AND AFTER
    // ═══════════════════════════════════════════════════════

    @And("Spare row should keep the ID it had before")
    public void spareRowShouldKeepTheIdItHadBefore() {
        Assert.assertEquals(row(context, ROW_CURRENT, "current").id(), row(context, ROW_PREVIOUS, "earlier").id(),
                "The Spare found now is a different record from the one opened");
    }

    @And("the renamed Spare should keep the ID it had before")
    public void theRenamedSpareShouldKeepTheIdItHadBefore() {
        String name = saved(context, Field.NAME);
        String id = row(context, ROW_CURRENT, "renamed").id();
        List<SpareRow> named = page().renderedRows().stream().filter(s -> name.equals(s.name())).toList();
        Assert.assertTrue(named.stream().anyMatch(s -> id.equals(s.id())),
                "No Spare named '" + name + "' carries the renamed spare's ID " + id + ": " + named);
    }

    // ═══════════════════════════════════════════════════════
    //  VALUES LOADED IN EDIT
    // ═══════════════════════════════════════════════════════

    @When("User notes the values in the Spare popup")
    public void userNotesTheValuesInTheSparePopup() {
        Map<Field, String> noted = new EnumMap<>(Field.class);
        for (Field f : Field.values()) noted.put(f, page().value(f));
        Assert.assertFalse(noted.get(Field.NAME).isEmpty(), "The popup shows no Spare Name to note");
        context.set(NOTED, noted);
    }

    /** "Spare Name field should show the noted Spare Name": the value Edit showed for the same field. */
    @And("^(Spare Name|Spare Code|UOM|Current Stock|Description) field should show the noted "
            + "(Spare Name|Spare Code|UOM|Current Stock|Description)$")
    @SuppressWarnings("unchecked")
    public void fieldShouldShowTheNoted(String field, String notedField) {
        Assert.assertEquals(field, notedField, "A step must compare a field with its own noted value");
        Object noted = context.get(NOTED);
        Assert.assertNotNull(noted, "The popup's values were never noted in this scenario");
        Field f = Field.of(field);
        Assert.assertEquals(page().value(f), ((Map<Field, String>) noted).get(f), field + " in the popup vs the value noted in Edit");
    }

    // ═══════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════

    /**
     * A save that can change the shared spare forgets it until the save is confirmed. One the app refuses (a blank
     * Name or Code, a Code over 20 characters) cannot change it, so the next scenario keeps using it.
     */
    private void forgetSharedIfChanging() {
        Map<Field, String> pending = values(context, PENDING);
        boolean couldSave = !pending.get(Field.NAME).isEmpty() && !pending.get(Field.CODE).isEmpty()
                && pending.get(Field.CODE).length() <= 20;
        if (couldSave && Boolean.TRUE.equals(context.get(SHARED)) && !pending.equals(values(context, SAVED))) {
            GlobalEntityStore.clear(GlobalEntityStore.SPARE);
            SHARED_VALUES.clear();
        }
    }
}
