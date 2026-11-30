package StepDefinitions.configurations.operators;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.operators.OperatorCreatePage;

import java.util.List;

/**
 * The Operators LIST screen: its count badge, and the Sort and Filter popups.
 *
 * The popups are built from shared widget ids, so only the labels are per module. They were read
 * off the running app by diagnostics/ProbeOperatorSortFilter — see docs/OPERATOR_MODULE_FACTS.md.
 */
public class OperatorListSteps {

    private static int notedCount = -1;

    private final AndroidDriver driver;
    private OperatorCreatePage page;

    @SuppressWarnings("unused")
    public OperatorListSteps(AppHooks hooks) {
        this.driver = AppHooks.getDriver();
    }

    private OperatorCreatePage page() {
        if (page == null) page = new OperatorCreatePage(driver);
        return page;
    }

    // ═══════════════════════════════════════════════════════════
    //  THE COUNT BADGE
    // ═══════════════════════════════════════════════════════════

    @Then("Operators count badge should be visible")
    public void countBadgeShouldBeVisible() {
        Assert.assertTrue(page().isOperatorListHeaderVisible(),
                "The Operators list shows no count badge.");
        int badge = page().operatorListCount();
        int rendered = page().renderedOperatorRowCount();
        Assert.assertTrue(badge >= rendered,
                "The badge reads " + badge + " but " + rendered + " row(s) are rendered.");
    }

    @Then("Operators list should hold at least one row")
    public void listShouldHoldAtLeastOneRow() {
        Assert.assertTrue(page().waitForOperatorRows(),
                "The Operators list rendered no rows. On screen: " + page().visibleMessages());
    }

    @When("User notes the Operators count")
    public void userNotesTheCount() {
        page().exitSearch();
        notedCount = page().settledCount();
    }

    @Then("Operators count should be unchanged")
    public void countShouldBeUnchanged() {
        page().exitSearch();
        if (notedCount < 0) {
            throw new IllegalStateException(
                    "No Operators count was noted, so this step has nothing to compare against.");
        }
        int actual = page().settledOperatorListCount(notedCount);
        Assert.assertEquals(actual, notedCount,
                "The Operators count changed from " + notedCount + " to " + actual + ".");
    }

    // ═══════════════════════════════════════════════════════════
    //  SORT
    // ═══════════════════════════════════════════════════════════

    @Then("Sort button should be visible in Operators list screen")
    public void sortButtonShouldBeVisible() {
        Assert.assertTrue(page().isSortButtonVisible(), "No Sort button on the Operators list.");
    }

    @Then("Filter button should be visible in Operators list screen")
    public void filterButtonShouldBeVisible() {
        Assert.assertTrue(page().isFilterButtonVisible(), "No Filter button on the Operators list.");
    }

    @When("User clicks on Sort button in Operators list screen")
    public void userClicksSort() { page().clickSortButton(); }

    @When("User clicks on Filter button in Operators list screen")
    public void userClicksFilter() { page().clickFilterButton(); }

    @Then("Sort popup should be displayed for Operators")
    public void sortPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isSortPopupDisplayed(),
                "The Sort popup is not on display. On screen: " + page().visibleMessages());
    }

    @Then("Sort popup should be closed for Operators")
    public void sortPopupShouldBeClosed() {
        Assert.assertTrue(page().isSortPopupClosed(), "The Sort popup is still open.");
    }

    @Then("Sort popup should offer the field {string} for Operators")
    public void sortShouldOfferField(String field) {
        Assert.assertTrue(page().doesSortOfferField(field),
                "The Sort popup offers no \"" + field + "\"."
                + " On screen: " + page().visibleMessages());
    }

    /** One Asc control per sortable field — a dropped row fails the count. */
    @Then("every sortable Operator field should offer Asc and Desc")
    public void everyFieldOffersBothDirections() {
        Assert.assertEquals(page().sortDirectionCount(),
                OperatorCreatePage.OPERATOR_SORT_FIELDS.size(),
                "The Sort popup shows " + page().sortDirectionCount() + " Asc control(s) for "
                + OperatorCreatePage.OPERATOR_SORT_FIELDS.size() + " field(s).");
    }

    @Then("Apply button should be visible in Operators Sort popup")
    public void sortApplyVisible() {
        Assert.assertTrue(page().isSortApplyVisible(), "The Sort popup carries no Apply button.");
    }

    @When("User selects {string} with direction {string} in the Operators Sort popup")
    public void userSelectsSort(String field, String direction) {
        page().sortOperatorsBy(field, "Asc".equalsIgnoreCase(direction));
    }

    @When("User clicks Apply button in Operators Sort popup")
    public void userAppliesSort() { page().applyOperatorSort(); }

    @Then("Operator rows should be ordered by name {string}")
    public void rowsShouldBeOrdered(String direction) {
        boolean ascending = "ascending".equalsIgnoreCase(direction);
        Assert.assertTrue(page().waitForOperatorRows(),
                "The Operators list rendered no rows to compare.");
        // The re-sorted list arrives a moment after Apply: read right away, the rows were still in the old order
        // (26 Nov: the two Operators just created stood on top of "Name Asc"). Read until they are in order, 8 s at most.
        List<String> inOrder = utilities.ElementUtils.waitFor("Operators rows in " + direction + " name order",
                java.time.Duration.ofSeconds(8), java.time.Duration.ofMillis(500), () -> {
                    List<String> now = page().renderedOperatorNamesAsShown();
                    return now.size() > 1 && utilities.NameOrder.firstOutOfOrder(now, ascending) < 0 ? now : null;
                });
        if (inOrder != null) return;
        List<String> names = page().renderedOperatorNamesAsShown();
        Assert.assertTrue(names.size() > 1,
                "The list rendered " + names.size() + " row(s), so an order cannot be proved.");
        int at = utilities.NameOrder.firstOutOfOrder(names, ascending);
        Assert.assertTrue(at < 0, "Operators list sorted by Name " + direction + ": \"" + names.get(Math.max(at, 0))
                + "\" is listed before \"" + names.get(Math.max(at, 0) + 1) + "\" (case ignored; spaces, then symbols,"
                + " digits, letters), still so after 8 s. Rows on screen: " + names);
    }

    // ═══════════════════════════════════════════════════════════
    //  FILTER
    // ═══════════════════════════════════════════════════════════

    @Then("Filter popup should be displayed for Operators")
    public void filterPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isFilterPopupDisplayed(),
                "The Filter popup is not on display. On screen: " + page().visibleMessages());
    }

    @Then("Filter popup should be closed for Operators")
    public void filterPopupShouldBeClosed() {
        Assert.assertTrue(page().isFilterPopupClosed(), "The Filter popup is still open.");
    }

    @Then("Filter popup should offer the group {string} for Operators")
    public void filterShouldOfferGroup(String group) {
        Assert.assertTrue(page().doesFilterOfferGroup(group),
                "The Filter popup offers no \"" + group + "\" group."
                + " On screen: " + page().visibleMessages());
    }

    @Then("Filter popup should offer the chip {string} for Operators")
    public void filterShouldOfferChip(String chip) {
        Assert.assertTrue(page().operatorFilterChipLabels().contains(chip),
                "The Filter popup offers no \"" + chip + "\" chip. It offers: "
                + page().operatorFilterChipLabels());
    }

    /** The chips the popup publishes, exactly — so a chip appearing or disappearing is caught. */
    @Then("Filter popup should offer exactly {int} chip\\(s) for Operators")
    public void filterShouldOfferExactlyNChips(int expected) {
        List<String> chips = page().operatorFilterChipLabels();
        Assert.assertEquals(chips.size(), expected,
                "The Filter popup offers " + chips.size() + " chip(s), not " + expected
                + ": " + chips);
    }

    @Then("every Operator filter chip should start unselected")
    public void everyChipStartsUnselected() {
        Assert.assertTrue(page().isEveryOperatorFilterChipUnselected(),
                "A filter chip is already selected: " + page().operatorFilterChipLabels());
    }

    @Then("Apply button should be visible in Operators Filter popup")
    public void filterApplyVisible() {
        Assert.assertTrue(page().isFilterApplyVisible(),
                "The Filter popup carries no Apply button.");
    }

    @When("User selects the Operator filter chip {string}")
    public void userSelectsChip(String chip) { page().selectOperatorFilterChip(chip); }

    @When("User clicks Apply button in Operators Filter popup")
    public void userAppliesFilter() { page().applyOperatorFilter(); }

    @When("User clicks close X on the Operators list popup")
    public void userClosesListPopup() { page().closeListPopup(); }

    /** Every rendered row carries this status — proves the filter actually filtered. */
    @Then("every Operator row should show status {string}")
    public void everyRowShouldShowStatus(String expected) {
        Assert.assertTrue(page().waitForOperatorRows(),
                "The Operators list rendered no rows after the filter was applied.");
        List<String> statuses = page().statusOnEachRow();
        for (int i = 0; i < statuses.size(); i++) {
            Assert.assertEquals(statuses.get(i), expected,
                    "Row " + (i + 1) + " shows \"" + statuses.get(i) + "\" after filtering to \""
                    + expected + "\". All rows: " + statuses);
        }
    }
}
