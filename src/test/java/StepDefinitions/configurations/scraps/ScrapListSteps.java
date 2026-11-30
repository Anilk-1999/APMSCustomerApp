package StepDefinitions.configurations.scraps;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.scraps.ScrapCreatePage;

import io.cucumber.java.Before;

import java.util.List;

public class ScrapListSteps {

    private final AndroidDriver driver;
    private ScrapCreatePage page;

    @SuppressWarnings("unused")
    public ScrapListSteps(AppHooks hooks) {
        this.driver = AppHooks.getDriver();
    }

    @Before
    public void clearWhatTheLastScenarioNoted() { ScrapContext.reset(); }

    private ScrapCreatePage page() {
        if (page == null) {
            page = new ScrapCreatePage(driver);
        }
        return page;
    }

    // ═══════════════════════════════════════════════════════════
    //  THE LIST SCREEN
    // ═══════════════════════════════════════════════════════════

    @Then("Scraps list should be displayed")
    public void scrapsListShouldBeDisplayed() {
        Assert.assertTrue(page().isListScreenDisplayed(),
                "The Scraps list screen is not on display. On screen: " + page().onScreen());
    }

    @Then("Scraps count badge should be visible")
    public void scrapsCountBadgeShouldBeVisible() {
        Assert.assertTrue(page().isCountBadgeVisible(), "The Scraps list shows no count badge.");
        int badge = page().listCount();
        int rendered = page().rowCount();
        Assert.assertTrue(badge >= rendered,
                "The badge reads " + badge + " but " + rendered + " row(s) are rendered.");
    }

    @Then("Add button should be visible in Scraps list screen")
    public void addButtonShouldBeVisible() {
        Assert.assertTrue(page().isAddButtonVisible(), "No Add button on the Scraps list.");
    }

    @Then("Search button should be visible in Scraps list screen")
    public void searchButtonShouldBeVisible() {
        Assert.assertTrue(page().isSearchButtonVisible(), "No Search button on the Scraps list.");
    }

    @Then("Sort button should be visible in Scraps list screen")
    public void sortButtonShouldBeVisible() {
        Assert.assertTrue(page().isSortButtonVisible(), "No Sort button on the Scraps list.");
    }

    @Then("Filter button should be visible in Scraps list screen")
    public void filterButtonShouldBeVisible() {
        Assert.assertTrue(page().isFilterButtonVisible(), "No Filter button on the Scraps list.");
    }

    @When("User clicks on Add button in Scraps list screen")
    public void userClicksAdd() { page().clickAdd(); }

    @When("User clicks on Add button multiple times quickly")
    public void userClicksAddRapidly() { page().clickAddMultipleTimes(); }

    @When("User clicks on Sort button in Scraps list screen")
    public void userClicksSort() { page().clickSort(); }

    @When("User clicks on Filter button in Scraps list screen")
    public void userClicksFilter() { page().clickFilter(); }

    // ═══════════════════════════════════════════════════════════
    //  THE COUNT
    // ═══════════════════════════════════════════════════════════

    @When("User notes the Scraps count")
    public void userNotesTheCount() {
        page().closeSearch();
        ScrapContext.notedListCount(page().settledCount());
    }

    @Then("Scraps count should have grown by {int}")
    public void countShouldHaveGrownBy(int growth) {
        page().closeSearch();
        int expected = ScrapContext.notedListCount() + growth;
        int actual = page().settledListCount(expected);
        Assert.assertEquals(actual, expected,
                "The Scraps count went from " + ScrapContext.notedListCount() + " to " + actual
                + " when a growth of " + growth + " was expected.");
    }

    @Then("Scraps count should be unchanged")
    public void countShouldBeUnchanged() {
        page().closeSearch();
        int expected = ScrapContext.notedListCount();
        int actual = page().settledListCount(expected);
        Assert.assertEquals(actual, expected,
                "The Scraps count changed from " + expected + " to " + actual + ".");
    }

    // ═══════════════════════════════════════════════════════════
    //  THE ROWS
    // ═══════════════════════════════════════════════════════════

    @Then("every Scrap row should carry a Scrap ID starting with {string}")
    public void everyRowShouldCarryACode(String prefix) {
        Assert.assertTrue(page().waitForRows(), "The Scraps list rendered no rows to check.");
        List<String> rows = page().rowDescriptions();
        Assert.assertFalse(rows.isEmpty(), "The Scraps list holds no rows to check.");
        for (String row : rows) {
            Assert.assertTrue(page().codeOf(row).startsWith(prefix),
                    "A row's code does not start with " + prefix + ": \"" + flat(row) + "\"");
        }
    }

    @Then("every Scrap row should carry a name")
    public void everyRowShouldCarryAName() { everyRowCarries(1, "a name"); }

    @Then("every Scrap row should carry a scrap type")
    public void everyRowShouldCarryAType() { everyRowCarries(2, "a scrap type"); }

    @Then("every Scrap row should carry a metric")
    public void everyRowShouldCarryAMetric() { everyRowCarries(4, "a metric"); }

    @Then("every Scrap row should carry a UOM")
    public void everyRowShouldCarryAUom() { everyRowCarries(6, "a UOM"); }

    private void everyRowCarries(int line, String what) {
        Assert.assertTrue(page().waitForRows(), "The Scraps list rendered no rows to check.");
        List<String> rows = page().rowDescriptions();
        Assert.assertFalse(rows.isEmpty(), "The Scraps list holds no rows to check.");
        for (String row : rows) {
            String value = valueAt(row, line);
            Assert.assertFalse(value.isEmpty(),
                    "A row carries no " + what + ": \"" + flat(row) + "\"");
        }
    }

    private String valueAt(String row, int line) {
        switch (line) {
            case 1:  return page().nameOf(row);
            case 2:  return page().typeOf(row);
            case 4:  return page().metricOf(row);
            default: return page().uomOf(row);
        }
    }

    @Then("every Scrap row listed should contain the searched text")
    public void everyRowShouldContainTheSearchedText() {
        String searched = ScrapContext.hasSharedName()
                ? ScrapContext.sharedName() : ScrapContext.notedName();
        List<String> rows = page().rowDescriptions();
        Assert.assertFalse(rows.isEmpty(), "The search returned no rows.");
        for (String row : rows) {
            Assert.assertTrue(page().nameOf(row).toLowerCase().contains(searched.toLowerCase()),
                    "A row named \"" + page().nameOf(row) + "\" does not contain \"" + searched + "\".");
        }
    }

    @Then("every Scrap row listed should show the metric {string}")
    public void everyRowShouldShowMetric(String metric) {
        List<String> rows = page().rowDescriptions();
        Assert.assertFalse(rows.isEmpty(), "The filtered list holds no rows to check.");
        for (String row : rows) {
            Assert.assertEquals(page().metricOf(row), metric,
                    "A row shows the metric \"" + page().metricOf(row) + "\": \"" + flat(row) + "\"");
        }
    }

    @Then("every Scrap row listed should show the scrap type {string}")
    public void everyRowShouldShowType(String type) {
        List<String> rows = page().rowDescriptions();
        Assert.assertFalse(rows.isEmpty(), "The filtered list holds no rows to check.");
        for (String row : rows) {
            Assert.assertEquals(page().typeOf(row), type,
                    "A row shows the scrap type \"" + page().typeOf(row) + "\": \"" + flat(row) + "\"");
        }
    }

    @Then("system should display matching Scrap results")
    public void systemShouldDisplayMatchingResults() {
        Assert.assertTrue(page().rowCount() > 0,
                "The search returned no Scraps. On screen: " + page().onScreen());
    }

    @Then("no Scrap results should be displayed")
    public void noResultsShouldBeDisplayed() {
        Assert.assertEquals(page().rowCount(), 0,
                "The search still lists " + page().rowDescriptions());
    }

    @Then("empty state message should be displayed for Scraps")
    public void emptyStateShouldBeDisplayed() {
        Assert.assertTrue(page().isEmptyStateShown(),
                "No empty-state message. On screen: " + page().onScreen());
    }

    @Then("only one Scrap with that name should be listed")
    public void onlyOneScrapShouldBeListed() {
        String name = ScrapContext.hasSharedName() ? currentName() : ScrapContext.typedName();
        int found = page().settledRowsNamed(name, 1);
        Assert.assertEquals(found, 1,
                "The list holds " + found + " Scrap(s) named \"" + name + "\".");
    }

    @Then("two Scraps with that name should be listed")
    public void twoScrapsShouldBeListed() {
        String name = ScrapContext.typedName();
        int found = page().settledRowsNamed(name, 2);
        Assert.assertEquals(found, 2,
                "The list holds " + found + " Scrap(s) named \"" + name + "\".");
    }

    private String currentName() {
        try {
            return ScrapContext.typedName();
        } catch (IllegalStateException noTypedName) {
            return ScrapContext.sharedName();
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  ROW DETAIL ASSERTIONS
    // ═══════════════════════════════════════════════════════════

    @Then("the newly created Scrap row should carry its code, name, type, metric and UOM")
    public void newRowShouldCarryEverything() {
        String row = requireRow(ScrapContext.typedName());
        Assert.assertTrue(page().codeOf(row).startsWith("#SCA"),
                "The row's code is \"" + page().codeOf(row) + "\".");
        Assert.assertEquals(page().nameOf(row), ScrapContext.typedName(),
                "The row's name does not match what was entered.");
        Assert.assertFalse(page().typeOf(row).isEmpty(), "The row shows no scrap type.");
        Assert.assertFalse(page().metricOf(row).isEmpty(), "The row shows no metric.");
        Assert.assertFalse(page().uomOf(row).isEmpty(), "The row shows no UOM.");
    }

    @Then("the newly created Scrap row should carry a Scrap ID starting with {string}")
    public void newRowShouldCarryACode(String prefix) {
        String row = requireRow(ScrapContext.typedName());
        Assert.assertTrue(page().codeOf(row).startsWith(prefix),
                "The row's code is \"" + page().codeOf(row) + "\", not one starting with " + prefix + ".");
        ScrapContext.notedRecordId(page().codeOf(row));
    }

    @Then("the Scrap row should carry a Scrap ID starting with {string}")
    public void rowShouldCarryACode(String prefix) {
        String row = requireRow(currentName());
        Assert.assertTrue(page().codeOf(row).startsWith(prefix),
                "The row's code is \"" + page().codeOf(row) + "\", not one starting with " + prefix + ".");
        ScrapContext.notedRecordId(page().codeOf(row));
    }

    @Then("the newly created Scrap row should show the scrap type {string}")
    public void newRowShouldShowType(String type) {
        Assert.assertEquals(page().typeOf(requireRow(ScrapContext.typedName())), type,
                "The new row does not show the scrap type " + type + ".");
    }

    @Then("the Scrap row should show the scrap type {string}")
    public void rowShouldShowType(String type) {
        Assert.assertEquals(page().typeOf(requireRow(currentName())), type,
                "The row does not show the scrap type " + type + ".");
    }

    @Then("the Scrap row should carry the name that was entered")
    public void rowShouldCarryTheTypedName() {
        Assert.assertNotNull(page().rowDescriptionNamed(ScrapContext.typedName()),
                "No row is named \"" + ScrapContext.typedName() + "\". The list holds: "
                + page().rowDescriptions());
    }

    @Then("the Scrap row should still show the metric that was created")
    public void rowShouldStillShowMetric() {
        Assert.assertEquals(page().metricOf(requireRow(currentName())), ScrapContext.sharedMetric(),
                "The row's metric changed.");
    }

    @Then("the Scrap row should still show the UOM that was created")
    public void rowShouldStillShowUom() {
        String shown = page().uomOf(requireRow(currentName()));
        Assert.assertFalse(shown.isEmpty(), "The row shows no UOM.");
        Assert.assertTrue(ScrapContext.sharedUom().toLowerCase().startsWith(shown.toLowerCase())
                       || shown.equalsIgnoreCase(ScrapContext.sharedUom()),
                "The row shows the UOM \"" + shown + "\" for a Scrap created with \""
                + ScrapContext.sharedUom() + "\".");
    }

    @Then("the stored Scrap Name should have no leading or trailing spaces")
    public void storedNameShouldBeTrimmed() {
        String stored = page().nameOf(requireRow(ScrapContext.typedName().trim()));
        Assert.assertEquals(stored, stored.trim(),
                "The stored name still carries padding: \"" + stored + "\"");
    }

    @Then("the stored Scrap Name should hold exactly {int} characters")
    public void storedNameShouldHoldExactly(int length) {
        String stored = page().nameOf(requireRow(ScrapContext.typedName().trim()));
        Assert.assertEquals(stored.length(), length,
                "The stored name holds " + stored.length() + " character(s): \"" + stored + "\"");
    }

    @When("User notes the Scrap row name, type, metric and UOM")
    public void userNotesTheRow() {
        ScrapContext.notedRowDescription(requireRow(currentName()));
    }

    @When("User notes the order of the Scrap rows")
    public void userNotesTheOrder() {
        Assert.assertTrue(page().waitForRows(), "The Scraps list rendered no rows to note.");
        ScrapContext.notedRowOrder().clear();
        ScrapContext.notedRowOrder().addAll(page().rowNames());
    }

    @Then("the order of the Scrap rows should be unchanged")
    public void orderShouldBeUnchanged() {
        Assert.assertTrue(page().waitForRows(), "The Scraps list rendered no rows to compare.");
        List<String> now = page().rowNames();
        List<String> before = ScrapContext.notedRowOrder();
        // The list is virtualised: how many rows are in the tree depends on where it is
        // scrolled, so only the rows present BOTH times can be compared.
        int common = Math.min(now.size(), before.size());
        Assert.assertTrue(common >= 2,
                "Only " + common + " row(s) were rendered both times, so the order proves nothing."
                + " Before: " + before + " now: " + now);
        Assert.assertEquals(now.subList(0, common), before.subList(0, common),
                "The row order changed. Before: " + before + " now: " + now);
    }

    @Then("Scrap rows should be ordered by name ascending")
    public void rowsShouldBeAscending() { assertOrdered(true); }

    @Then("Scrap rows should be ordered by name descending")
    public void rowsShouldBeDescending() { assertOrdered(false); }

    private void assertOrdered(boolean ascending) {
        Assert.assertTrue(page().waitForRows(), "The Scraps list rendered no rows to compare.");
        List<String> names = page().rowNames();
        Assert.assertTrue(names.size() > 1,
                "The list holds " + names.size() + " row(s), so an order cannot be proved.");
        for (int i = 1; i < names.size(); i++) {
            int order = names.get(i - 1).compareToIgnoreCase(names.get(i));
            boolean inOrder = ascending ? order <= 0 : order >= 0;
            Assert.assertTrue(inOrder,
                    "\"" + names.get(i - 1) + "\" comes before \"" + names.get(i) + "\" but the list is "
                    + (ascending ? "ascending" : "descending") + ": " + names);
        }
    }

    private String requireRow(String name) {
        String row = page().rowDescriptionNamed(name);
        Assert.assertNotNull(row, "No Scrap named \"" + name + "\" is listed. The list holds: "
                + page().rowDescriptions());
        return row;
    }

    private String flat(String value) { return value.replace("\n", " / "); }

    // ═══════════════════════════════════════════════════════════
    //  SORT
    // ═══════════════════════════════════════════════════════════

    @Then("Sort popup should be displayed")
    public void sortPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isSortPopupDisplayed(),
                "The Sort popup is not on display. On screen: " + page().onScreen());
    }

    @Then("Sort popup should be closed")
    public void sortPopupShouldBeClosed() {
        Assert.assertTrue(page().isSortPopupClosed(), "The Sort popup is still open.");
    }

    @Then("Sort popup should offer the field {string}")
    public void sortShouldOfferField(String field) {
        Assert.assertTrue(page().doesSortOfferField(field),
                "The Sort popup offers no \"" + field + "\". On screen: " + page().onScreen());
    }

    @Then("Apply button should be visible in Sort popup")
    public void applyShouldBeVisibleInSort() {
        Assert.assertTrue(page().isSortApplyVisible(), "The Sort popup carries no Apply button.");
    }

    @Then("every sortable field should offer Asc and Desc")
    public void everyFieldShouldOfferBothDirections() {
        int directions = page().sortDirectionCount();
        Assert.assertEquals(directions, pageObject.configurations.scraps.ScrapCreatePage.SORT_FIELDS.size(),
                "The Sort popup shows " + directions + " Asc control(s) for "
                + pageObject.configurations.scraps.ScrapCreatePage.SORT_FIELDS.size() + " field(s).");
    }

    @When("User selects {string} with direction {string} in the Sort popup")
    public void userSelectsSort(String field, String direction) {
        page().sortBy(field, "Asc".equalsIgnoreCase(direction));
    }

    @When("User clicks Apply button in Sort popup")
    public void userAppliesSort() { page().applySort(); }

    // ═══════════════════════════════════════════════════════════
    //  FILTER
    // ═══════════════════════════════════════════════════════════

    @Then("Filter popup should be displayed")
    public void filterPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isFilterPopupDisplayed(),
                "The Filter popup is not on display. On screen: " + page().onScreen());
    }

    @Then("Filter popup should be closed")
    public void filterPopupShouldBeClosed() {
        Assert.assertTrue(page().isFilterPopupClosed(), "The Filter popup is still open.");
    }

    @Then("Filter popup should offer the group {string}")
    public void filterShouldOfferGroup(String group) {
        Assert.assertTrue(page().doesFilterOfferGroup(group),
                "The Filter popup offers no \"" + group + "\" group. On screen: " + page().onScreen());
    }

    @Then("Filter popup should offer the chip {string}")
    public void filterShouldOfferChip(String chip) {
        Assert.assertTrue(page().filterChipLabels().contains(chip),
                "The Filter popup offers no \"" + chip + "\" chip. It offers: " + page().filterChipLabels());
    }

    @Then("every filter chip should start unselected")
    public void everyChipShouldStartUnselected() {
        Assert.assertTrue(page().isEveryFilterChipUnselected(),
                "A filter chip is already selected: " + page().filterChipLabels());
    }

    @Then("Apply button should be visible in Filter popup")
    public void applyShouldBeVisibleInFilter() {
        Assert.assertTrue(page().isFilterApplyVisible(), "The Filter popup carries no Apply button.");
    }

    @When("User selects the filter chip {string}")
    public void userSelectsChip(String chip) { page().selectFilterChip(chip); }

    @Then("the filter chip {string} should be selected")
    public void chipShouldBeSelected(String chip) {
        Assert.assertTrue(page().isFilterChipSelected(chip),
                "The \"" + chip + "\" chip is not selected after being tapped.");
    }

    @When("User clicks Apply button in Filter popup")
    public void userAppliesFilter() { page().applyFilter(); }

    @And("User clears the Scraps filter")
    public void userClearsTheFilter() { page().clearFilter(); }
}
