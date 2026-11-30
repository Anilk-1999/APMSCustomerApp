package StepDefinitions.configurations.rawmaterials;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.rawmaterials.RawMaterialUpdatePage;
import utilities.DataGenerator;
import utilities.GlobalEntityStore;
import utilities.ScenarioContext;

import java.util.ArrayList;
import java.util.List;

public class RawMaterialSteps {

    private static final String COUNT_BEFORE  = "RM_COUNT_BEFORE";
    private static final String THROWAWAY     = "RM_THROWAWAY_NAME";
    private static final String THROWAWAY_TWO = "RM_THROWAWAY_TWO_NAME";
    private static final String MANDATORY_ONLY = "RM_MANDATORY_ONLY_NAME";
    private static final String NOTED_UOM     = "RM_NOTED_UOM";

    static final String EDITING_THROWAWAY = "RM_EDITING_THROWAWAY";

    private static boolean sharedRecordVerified;

    private static String sharedRecordUnit;
    private static String sharedRecordDescription;

    private static String viewRecordName;
    private static String viewRecordUnit;
    private static String viewRecordDescription;

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private RawMaterialUpdatePage page;

    @SuppressWarnings("unused")
    public RawMaterialSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private RawMaterialUpdatePage page() {
        if (page == null) page = new RawMaterialUpdatePage(driver);
        return page;
    }

    private String recordName() {
        String name = context.getString(ScenarioContext.RAW_MATERIAL_NAME);
        Assert.assertNotNull(name, "No Raw Material in context — the Background never ran");
        return name;
    }

    private void remember(String name) {
        context.set(ScenarioContext.RAW_MATERIAL_NAME, name);
        GlobalEntityStore.setLatestName(GlobalEntityStore.RAW_MATERIAL, name);
    }

    // ═══════════════════════════════════════════════════════
    //  THE RECORDS A FEATURE WORKS ON
    // ═══════════════════════════════════════════════════════

    @And("User has a Raw Material to edit")
    public void userHasARawMaterialToEdit() {
        remember(sharedRecord("Kilo grams", false));
        publishWhatTheRecordHolds();
    }

    @And("User has a Raw Material with every field filled")
    public void userHasARawMaterialWithEveryFieldFilled() {
        if (viewRecordName == null || !stillExists(viewRecordName)) {
            viewRecordUnit = "Kilo grams";
            viewRecordDescription = "Raw material viewed by the suite";
            viewRecordName = createRecord(DataGenerator.randomRawMaterialName(),
                    viewRecordUnit, viewRecordDescription);
        }
        context.set(ScenarioContext.RAW_MATERIAL_NAME, viewRecordName);
        context.set(ScenarioContext.PICKED_UOM, viewRecordUnit);
        context.set(ScenarioContext.TYPED_DESCRIPTION, viewRecordDescription);
    }

    private boolean stillExists(String name) {
        page().searchRecord(name);
        boolean found = page().rowNamed(name) != null;
        page().closeSearch();
        return found;
    }

    private void publishWhatTheRecordHolds() {
        context.set(ScenarioContext.PICKED_UOM, sharedRecordUnit);
        if (sharedRecordDescription != null) {
            context.set(ScenarioContext.TYPED_DESCRIPTION, sharedRecordDescription);
        }
    }

    @And("User has a Raw Material with the mandatory fields only")
    public void userHasARawMaterialWithMandatoryFieldsOnly() {
        String name = createRecord(DataGenerator.randomRawMaterialName(), "Grams", null);
        context.set(MANDATORY_ONLY, name);
    }

    @When("User has a throwaway Raw Material to edit")
    public void userHasAThrowawayRawMaterial() {
        String name = createRecord(DataGenerator.randomRawMaterialName(), "Liter", null);
        context.set(THROWAWAY, name);
        context.set(EDITING_THROWAWAY, Boolean.TRUE);
    }

    @When("User has two throwaway Raw Materials")
    public void userHasTwoThrowawayRawMaterials() {
        context.set(THROWAWAY, createRecord(DataGenerator.randomRawMaterialName(), "Liter", null));
        context.set(THROWAWAY_TWO, createRecord(DataGenerator.randomRawMaterialName(), "Grams", null));
        context.set(EDITING_THROWAWAY, Boolean.TRUE);
    }

    @When("User opens the Edit form for the second throwaway Raw Material")
    public void userOpensTheEditFormForTheSecondThrowaway() {
        page().openEditFor(throwaway(THROWAWAY_TWO));
    }

    @When("User searches for the first throwaway Raw Material")
    public void userSearchesForTheFirstThrowaway() {
        page().searchRecord(throwaway(THROWAWAY));
    }

    @Then("two Raw Materials with the first throwaway's name should be listed")
    public void twoRecordsWithTheFirstThrowawayName() {
        String name = throwaway(THROWAWAY);
        Assert.assertEquals(page().settledRowsNamed(name, 2), 2,
                "The list holds " + page().countRowsNamed(name) + " rows named \"" + name
                + "\", expected two");
    }

    private String throwaway(String key) {
        String name = context.getString(key);
        Assert.assertNotNull(name, "The scenario never created that throwaway Raw Material");
        return name;
    }

    private String sharedRecord(String unit, boolean withDescription) {
        String known = GlobalEntityStore.getLatestName(GlobalEntityStore.RAW_MATERIAL);
        if (known != null && sharedRecordVerified) {
            return known;
        }
        sharedRecordUnit = unit;
        if (known != null) {
            page().searchRecord(known);
            if (page().rowNamed(known) != null) {
                page().closeSearch();
                sharedRecordVerified = true;
                return known;
            }
            page().closeSearch();
        }
        String description = withDescription ? "Shared raw material for the suite" : null;
        String name = createRecord(DataGenerator.randomRawMaterialName(), unit, description);
        sharedRecordVerified = true;
        sharedRecordUnit = unit;
        sharedRecordDescription = description;
        return name;
    }

    private String createRecord(String name, String unit, String description) {
        page().closeSearch();
        page().clickAdd();
        page().enterName(name);
        page().selectUom(unit);
        if (description != null) {
            page().enterDescription(description);
        }
        page().clickSubmit();
        Assert.assertTrue(page().waitForCreateSaved(),
                "The Raw Material \"" + name + "\" was not saved — the form stayed open");
        context.set(ScenarioContext.PICKED_UOM, unit);
        if (description != null) {
            context.set(ScenarioContext.TYPED_DESCRIPTION, description);
        }
        return name;
    }

    // ═══════════════════════════════════════════════════════
    //  THE LIST SCREEN
    // ═══════════════════════════════════════════════════════

    @Then("Raw Materials list should be displayed")
    public void rawMaterialsListShouldBeDisplayed() {
        Assert.assertTrue(page().isListScreenDisplayed(), "The Raw Materials list is not on screen");
    }

    @And("Raw Materials count badge should be visible")
    public void countBadgeShouldBeVisible() {
        int badge = page().listCount();
        int rendered = page().rowCount();
        Assert.assertTrue(badge >= rendered,
                "The badge counts " + badge + " Raw Materials while " + rendered
                + " rows are on screen");
    }

    @And("Add button should be visible in Raw Materials list screen")
    public void addButtonShouldBeVisible() {
        Assert.assertTrue(page().isAddButtonVisible(), "The list screen has no Add button");
    }

    @And("Search button should be visible in Raw Materials list screen")
    public void searchButtonShouldBeVisible() {
        Assert.assertTrue(page().isSearchButtonVisible(), "The list screen has no Search button");
    }

    @And("Sort button should be visible in Raw Materials list screen")
    public void sortButtonShouldBeVisible() {
        Assert.assertTrue(page().isSortButtonVisible(), "The list screen has no Sort button");
    }

    @And("Filter button should be visible in Raw Materials list screen")
    public void filterButtonShouldBeVisible() {
        Assert.assertTrue(page().isFilterButtonVisible(), "The list screen has no Filter button");
    }

    @When("User notes the Raw Materials count")
    public void userNotesTheCount() {
        context.set(COUNT_BEFORE, page().settledCount());
    }

    @Then("Raw Materials count should have grown by {int}")
    public void countShouldHaveGrownBy(int by) {
        Assert.assertEquals(page().settledListCount(noted(COUNT_BEFORE) + by), noted(COUNT_BEFORE) + by,
                "The list counted " + page().listCount() + " Raw Materials, expected "
                + (noted(COUNT_BEFORE) + by));
    }

    @Then("Raw Materials count should be unchanged")
    public void countShouldBeUnchanged() {
        Assert.assertEquals(page().settledListCount(noted(COUNT_BEFORE)), noted(COUNT_BEFORE),
                "The Raw Materials count moved from " + noted(COUNT_BEFORE) + " to " + page().listCount());
    }

    @When("User clicks on Add button in Raw Materials list screen")
    public void userClicksAdd() {
        page().clickAdd();
    }

    @When("User clicks on Add button multiple times quickly")
    public void userClicksAddMultipleTimes() {
        page().clickAddMultipleTimes();
    }

    @When("User clicks on Sort button in Raw Materials list screen")
    public void userClicksSort() {
        page().clickSort();
    }

    @When("User clicks on Filter button in Raw Materials list screen")
    public void userClicksFilter() {
        page().clickFilter();
    }

    @Then("Sort options should be displayed for Raw Materials")
    public void sortOptionsShouldBeDisplayed() {
        Assert.assertTrue(page().isOptionsSheetDisplayed("Sort"),
                "Tapping Sort opened nothing. On screen: " + page().onScreen());
    }

    @Then("Filter options should be displayed for Raw Materials")
    public void filterOptionsShouldBeDisplayed() {
        Assert.assertTrue(page().isOptionsSheetDisplayed("Filter"),
                "Tapping Filter opened nothing. On screen: " + page().onScreen());
    }

    @When("User dismisses the Sort options")
    public void userDismissesSort() {
        page().dismissSheet();
    }

    @When("User dismisses the Filter options")
    public void userDismissesFilter() {
        page().dismissSheet();
    }

    @Then("Sort options should be closed")
    public void sortOptionsShouldBeClosed() {
        Assert.assertTrue(page().isOptionsSheetClosed("Sort"), "The Sort options are still open");
    }

    @Then("Filter options should be closed")
    public void filterOptionsShouldBeClosed() {
        Assert.assertTrue(page().isOptionsSheetClosed("Filter"), "The Filter options are still open");
    }

    @When("User sorts Raw Materials by {string} ascending")
    public void userSortsAscending(String field) {
        page().sortBy(field, true);
    }

    @When("User sorts Raw Materials by {string} descending")
    public void userSortsDescending(String field) {
        page().sortBy(field, false);
    }

    @Then("Raw Materials should be listed in ascending order of name")
    public void listedAscending() {
        List<String> shown = page().rowNames();
        Assert.assertTrue(shown.size() > 1, "The list holds too few rows to prove an order: " + shown);
        List<String> sorted = new ArrayList<>(shown);
        sorted.sort(String.CASE_INSENSITIVE_ORDER);
        Assert.assertEquals(shown, sorted, "The list is not in ascending order of name");
    }

    @Then("Raw Materials should be listed in descending order of name")
    public void listedDescending() {
        List<String> shown = page().rowNames();
        Assert.assertTrue(shown.size() > 1, "The list holds too few rows to prove an order: " + shown);
        List<String> sorted = new ArrayList<>(shown);
        sorted.sort(String.CASE_INSENSITIVE_ORDER.reversed());
        Assert.assertEquals(shown, sorted, "The list is not in descending order of name");
    }

    @When("User filters Raw Materials by {string}")
    public void userFiltersBy(String status) {
        context.set(COUNT_BEFORE, page().listCount());
        page().filterBy(status);
    }

    @And("the filtered list should hold no more Raw Materials than before")
    public void filteredListIsNotLarger() {
        Assert.assertTrue(page().listCount() <= noted(COUNT_BEFORE),
                "Filtering grew the list from " + noted(COUNT_BEFORE) + " to " + page().listCount());
    }

    // ═══════════════════════════════════════════════════════
    //  SEARCHING FOR THE RECORDS
    // ═══════════════════════════════════════════════════════

    @And("User enters newly created Raw Material Name")
    public void userEntersNewlyCreatedName() {
        page().typeIntoSearch(recordName());
    }

    @And("User enters the Raw Material Name being edited")
    public void userEntersTheNameBeingEdited() {
        page().typeIntoSearch(recordName());
    }

    @And("User enters the Raw Material Name being viewed")
    public void userEntersTheNameBeingViewed() {
        page().typeIntoSearch(recordName());
    }

    @And("User enters a Raw Material Name that does not exist")
    public void userEntersANameThatDoesNotExist() {
        page().typeIntoSearch("NoSuchRawMaterial_" + System.currentTimeMillis());
    }

    @When("User searches for the Raw Material being edited")
    public void userSearchesForTheRecord() {
        page().searchRecord(recordName());
    }

    @Then("system should display matching Raw Material results")
    public void systemShouldDisplayMatchingResults() {
        Assert.assertEquals(page().settledRowsNamed(recordName(), 1), 1,
                "The search for \"" + recordName() + "\" should match exactly one row."
                + " The list holds: " + page().rowDescriptions());
    }

    @Then("no Raw Material results should be displayed")
    public void noResultsShouldBeDisplayed() {
        Assert.assertEquals(page().rowCount(), 0,
                "The search matched " + page().rowCount() + " row(s) although nothing should match");
    }

    @And("empty state message should be displayed for Raw Materials")
    public void emptyStateShouldBeDisplayed() {
        Assert.assertTrue(page().isEmptyStateShown(), "No empty state message is shown");
    }

    @Then("only one Raw Material with that name should be listed")
    public void onlyOneRecordWithThatName() {
        Assert.assertEquals(page().settledRowsNamed(recordName(), 1), 1,
                "The list holds " + page().countRowsNamed(recordName())
                + " rows named \"" + recordName() + "\"");
    }

    @Then("two Raw Materials with that name should be listed")
    public void twoRecordsWithThatName() {
        Assert.assertEquals(page().settledRowsNamed(recordName(), 2), 2,
                "The list holds " + page().countRowsNamed(recordName())
                + " rows named \"" + recordName() + "\", expected two");
    }

    @Then("the Raw Material row should carry the new name")
    public void rowShouldCarryTheNewName() {
        Assert.assertEquals(page().settledRowsNamed(recordName(), 1), 1,
                "No row carries the new name \"" + recordName() + "\". The list holds: "
                + page().rowDescriptions());
    }

    @And("the Raw Material row should still carry its original name")
    public void rowShouldStillCarryItsOriginalName() {
        Assert.assertEquals(page().settledRowsNamed(recordName(), 1), 1,
                "The record no longer carries its original name \"" + recordName()
                + "\". The list holds: " + page().rowDescriptions());
    }

    @And("the newly created Raw Material row should carry its name and UOM")
    public void rowShouldCarryNameAndUom() {
        String row = page().rowDescriptionNamed(recordName());
        Assert.assertNotNull(row, "No row for \"" + recordName() + "\"");
        Assert.assertTrue(row.startsWith("#RMA"),
                "The row reads \"" + row.replace("\n", " / ") + "\", which carries no record code");
        Assert.assertFalse(page().unitOf(row).isEmpty(),
                "The row reads \"" + row.replace("\n", " / ") + "\", which shows no unit of measure");
    }

    @And("the stored Raw Material Name should have no leading or trailing spaces")
    public void storedNameShouldBeTrimmed() {
        String stored = page().nameOf(page().rowDescriptionNamed(recordName()));
        Assert.assertEquals(stored, stored.trim(),
                "The saved name reads \"" + stored + "\", which still carries padding");
    }

    @Then("every Raw Material row should carry a code starting with hash RMA")
    public void everyRowShouldCarryACode() {
        List<String> rows = page().rowDescriptions();
        Assert.assertFalse(rows.isEmpty(), "The Raw Materials list holds no rows to check");
        for (String row : rows) {
            Assert.assertTrue(row.startsWith("#RMA"),
                    "A row reads \"" + row.replace("\n", " / ") + "\", which has no #RMA code");
        }
    }

    @And("every Raw Material row should carry a name and a unit of measure")
    public void everyRowShouldCarryNameAndUnit() {
        for (String row : page().rowDescriptions()) {
            Assert.assertFalse(page().nameOf(row).isEmpty(),
                    "A row reads \"" + row.replace("\n", " / ") + "\", which shows no name");
            Assert.assertFalse(page().unitOf(row).isEmpty(),
                    "A row reads \"" + row.replace("\n", " / ") + "\", which shows no unit");
        }
    }

    // ═══════════════════════════════════════════════════════
    //  OPENING A RECORD
    // ═══════════════════════════════════════════════════════

    @When("User clicks on the Raw Material record")
    public void userClicksOnTheRecord() {
        page().openRecord(recordName());
    }

    @When("User opens the View popup for the Raw Material being viewed")
    public void userOpensTheViewPopup() {
        page().searchRecord(recordName());
        page().openRecord(recordName());
    }

    @When("User opens the View popup for the mandatory-only Raw Material")
    public void userOpensTheViewPopupForMandatoryOnly() {
        String name = context.getString(MANDATORY_ONLY);
        Assert.assertNotNull(name, "No mandatory-only Raw Material was created");
        context.set(ScenarioContext.RAW_MATERIAL_NAME, name);
        page().searchRecord(name);
        page().openRecord(name);
    }

    @When("User swipes the Raw Material record from right to left")
    public void userSwipesTheRecord() {
        page().swipeRowOpen(recordName());
    }

    @When("User swipes the first Raw Material row from right to left")
    public void userSwipesTheFirstRow() {
        page().swipeRowOpen(0);
    }

    @When("User swipes the second Raw Material row from right to left")
    public void userSwipesTheSecondRow() {
        page().swipeRowOpen(1);
    }

    @Then("Edit option should be visible for Raw Material")
    public void editOptionShouldBeVisible() {
        Assert.assertTrue(page().isRowEditVisible(),
                "Swiping the row revealed no Edit button. On screen: " + page().onScreen());
    }

    @And("Delete option should be visible for Raw Material")
    public void deleteOptionShouldBeVisible() {
        Assert.assertTrue(page().isRowDeleteVisible(), "Swiping the row revealed no Delete button");
    }

    @Then("only one row should show its Edit and Delete actions")
    public void onlyOneRowShowsItsActions() {
        Assert.assertEquals(page().openRowActionCount(), 1,
                page().openRowActionCount() + " rows have their actions open at once");
    }

    @When("User clicks on Edit button for Raw Material")
    public void userClicksRowEdit() {
        page().clickRowEdit();
    }

    @When("User opens the Edit form for the Raw Material being edited")
    public void userOpensTheEditForm() {
        page().openEditFor(recordName());
    }

    @When("User opens the Edit form for the Raw Material being viewed")
    public void userOpensTheEditFormForViewedRecord() {
        page().openEditFor(recordName());
    }

    @When("User opens the Edit form for the throwaway Raw Material")
    public void userOpensTheEditFormForThrowaway() {
        String name = context.getString(THROWAWAY);
        Assert.assertNotNull(name, "No throwaway Raw Material was created");
        page().openEditFor(name);
    }

    @When("User notes the current unit of measure")
    public void userNotesTheCurrentUnit() {
        context.set(NOTED_UOM, page().selectedUom());
    }

    @Then("UOM dropdown should show the unit of measure that was noted")
    public void uomShouldShowTheNotedUnit() {
        String noted = context.getString(NOTED_UOM);
        Assert.assertNotNull(noted, "No unit of measure was noted to compare against");
        Assert.assertEquals(page().selectedUom(), noted,
                "The UOM reads \"" + page().selectedUom() + "\" but was \"" + noted + "\" before the save");
    }

    private int noted(String key) {
        Object value = context.get(key);
        Assert.assertNotNull(value, "The scenario never noted " + key + " to compare against");
        return (Integer) value;
    }
}
