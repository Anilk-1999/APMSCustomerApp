package StepDefinitions.configurations.productgroups;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.productgroups.ProductGroupCreatePage.Field;
import pageObject.configurations.productgroups.ProductGroupCreatePage.GroupRow;
import pageObject.configurations.productgroups.ProductGroupUpdatePage;
import utilities.GlobalEntityStore;
import utilities.ScenarioContext;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static StepDefinitions.configurations.productgroups.ProductGroupCreateSteps.PENDING;
import static StepDefinitions.configurations.productgroups.ProductGroupCreateSteps.ROW_CURRENT;
import static StepDefinitions.configurations.productgroups.ProductGroupCreateSteps.ROW_PREVIOUS;
import static StepDefinitions.configurations.productgroups.ProductGroupCreateSteps.SAVED;
import static StepDefinitions.configurations.productgroups.ProductGroupCreateSteps.SHARED;
import static StepDefinitions.configurations.productgroups.ProductGroupCreateSteps.SHARED_VALUES;
import static StepDefinitions.configurations.productgroups.ProductGroupCreateSteps.assertPopupShows;
import static StepDefinitions.configurations.productgroups.ProductGroupCreateSteps.createdGroup;
import static StepDefinitions.configurations.productgroups.ProductGroupCreateSteps.currentRowId;
import static StepDefinitions.configurations.productgroups.ProductGroupCreateSteps.row;
import static StepDefinitions.configurations.productgroups.ProductGroupCreateSteps.saved;
import static StepDefinitions.configurations.productgroups.ProductGroupCreateSteps.startForm;
import static StepDefinitions.configurations.productgroups.ProductGroupCreateSteps.typeExact;
import static StepDefinitions.configurations.productgroups.ProductGroupCreateSteps.values;

public class ProductGroupUpdateSteps {

    static final String NOTED = "PGROUP_NOTED";

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private ProductGroupUpdatePage page;

    @SuppressWarnings("unused")
    public ProductGroupUpdateSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private ProductGroupUpdatePage page() {
        if (page == null) page = new ProductGroupUpdatePage(driver);
        return page;
    }

    // ═══════════════════════════════════════════════════════
    //  SETUP
    // ═══════════════════════════════════════════════════════

    @Given("User has a Product Group of its own to edit")
    public void userHasAProductGroupOfItsOwnToEdit() {
        context.set(SAVED, createdGroup(page()));
        context.set(SHARED, Boolean.FALSE);
        context.set(ROW_CURRENT, null);
        context.set(ROW_PREVIOUS, null);
    }

    // ═══════════════════════════════════════════════════════
    //  SWIPE + EDIT
    // ═══════════════════════════════════════════════════════

    @When("User swipes Product Group record from right to left")
    public void userSwipesProductGroupRecordFromRightToLeft() {
        page().swipeRecordRightToLeft(saved(context, Field.NAME), currentRowId(context));
    }

    @Then("Edit and Delete should be offered on the swiped Product Group row")
    public void editAndDeleteShouldBeOfferedOnTheSwipedRow() {
        Assert.assertTrue(page().areSwipeActionsShown(), "The swiped row does not offer both Edit and Delete");
    }

    @When("User clicks Edit on the swiped Product Group record")
    public void userClicksEditOnTheSwipedProductGroupRecord() {
        page().clickEditOnSwipedRow();
        startForm(context, values(context, SAVED));
    }

    @When("User retypes the saved Product Group Name")
    public void userRetypesTheSavedProductGroupName() {
        typeExact(page(), context, Field.NAME, saved(context, Field.NAME));
    }

    // ═══════════════════════════════════════════════════════
    //  SAVE
    // ═══════════════════════════════════════════════════════

    @When("User clicks Save button in Product Group popup")
    public void userClicksSaveButtonInProductGroupPopup() {
        forgetSharedIfChanging();
        page().clickSubmitButton();
    }

    @When("User clicks Save button multiple times quickly in Product Group popup")
    public void userClicksSaveButtonMultipleTimesQuicklyInProductGroupPopup() {
        forgetSharedIfChanging();
        page().clickSubmitButtonMultipleTimes();
    }

    @Then("Product Group should be updated successfully")
    public void productGroupShouldBeUpdatedSuccessfully() {
        Assert.assertTrue(page().waitForUpdateSuccess(30),
                "Product Group was not updated — the Edit popup is still open or the list never returned");
        Map<Field, String> savedNow = new EnumMap<>(values(context, PENDING));
        context.set(SAVED, savedNow);
        if (Boolean.TRUE.equals(context.get(SHARED))) {
            SHARED_VALUES.clear();
            SHARED_VALUES.putAll(savedNow);
            GlobalEntityStore.setLatestName(GlobalEntityStore.PRODUCT_GROUP, savedNow.get(Field.NAME));
        }
    }

    // ═══════════════════════════════════════════════════════
    //  THE ROW BEFORE AND AFTER
    // ═══════════════════════════════════════════════════════

    @And("Product Group row should keep the ID it had before")
    public void productGroupRowShouldKeepTheIdItHadBefore() {
        Assert.assertEquals(row(context, ROW_CURRENT, "current").id(), row(context, ROW_PREVIOUS, "earlier").id(),
                "The Product Group found now is a different record from the one opened");
    }

    @And("the renamed Product Group should keep the ID it had before")
    public void theRenamedProductGroupShouldKeepTheIdItHadBefore() {
        String name = saved(context, Field.NAME);
        String id = row(context, ROW_CURRENT, "renamed").id();
        List<GroupRow> named = page().renderedRows().stream().filter(g -> name.equals(g.name())).toList();
        Assert.assertTrue(named.stream().anyMatch(g -> id.equals(g.id())),
                "No Product Group named '" + name + "' carries the renamed group's ID " + id + ": " + named);
    }

    // ═══════════════════════════════════════════════════════
    //  VALUES LOADED IN EDIT
    // ═══════════════════════════════════════════════════════

    @When("User notes the values in the Product Group popup")
    public void userNotesTheValuesInTheProductGroupPopup() {
        Map<Field, String> noted = new EnumMap<>(Field.class);
        for (Field f : Field.values()) noted.put(f, page().value(f));
        Assert.assertFalse(noted.get(Field.NAME).isEmpty(), "The popup shows no Product Group Name to note");
        context.set(NOTED, noted);
    }

    @And("the Product Group popup should show the noted values")
    @SuppressWarnings("unchecked")
    public void theProductGroupPopupShouldShowTheNotedValues() {
        Object noted = context.get(NOTED);
        Assert.assertNotNull(noted, "The popup's values were never noted in this scenario");
        assertPopupShows(page(), (Map<Field, String>) noted, "the values noted in Edit");
    }

    // ═══════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════

    private void forgetSharedIfChanging() {
        if (Boolean.TRUE.equals(context.get(SHARED)) && !values(context, PENDING).equals(values(context, SAVED))) {
            GlobalEntityStore.clear(GlobalEntityStore.PRODUCT_GROUP);
            SHARED_VALUES.clear();
        }
    }
}
