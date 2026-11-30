package StepDefinitions.configurations.users;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.users.UserCreatePage;

import java.util.List;

public class UserListSteps {

    private static int notedCount = -1;
    private static List<String> notedOrder;

    private final AndroidDriver driver;
    private UserCreatePage page;

    @SuppressWarnings("unused")
    public UserListSteps(AppHooks hooks) {
        this.driver = AppHooks.getDriver();
    }

    private UserCreatePage page() {
        if (page == null) {
            page = new UserCreatePage(driver);
        }
        return page;
    }

    // ═══════════════════════════════════════════════════════════
    //  THE COUNT BADGE
    // ═══════════════════════════════════════════════════════════

    @Then("Users count badge should be visible")
    public void countBadgeShouldBeVisible() {
        Assert.assertTrue(page().isUserListHeaderVisible(), "The Users list shows no count badge.");
        int badge = page().userListCount();
        int rendered = page().renderedUserRowCount();
        Assert.assertTrue(badge >= rendered,
                "The badge reads " + badge + " but " + rendered + " row(s) are rendered.");
    }

    @When("User notes the Users count")
    public void userNotesTheCount() {
        page().exitSearch();
        notedCount = page().settledCount();
    }

    @Then("Users count should have grown by {int}")
    public void countShouldHaveGrownBy(int growth) {
        page().exitSearch();
        requireNotedCount();
        int expected = notedCount + growth;
        int actual = page().settledUserListCount(expected);
        Assert.assertEquals(actual, expected,
                "The Users count went from " + notedCount + " to " + actual
                + " when a growth of " + growth + " was expected.");
    }

    @Then("Users count should be unchanged")
    public void countShouldBeUnchanged() {
        page().exitSearch();
        requireNotedCount();
        int actual = page().settledUserListCount(notedCount);
        Assert.assertEquals(actual, notedCount,
                "The Users count changed from " + notedCount + " to " + actual + ".");
    }

    private void requireNotedCount() {
        if (notedCount < 0) {
            throw new IllegalStateException(
                    "No Users count was noted, so this step has nothing to compare against.");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  SORT
    // ═══════════════════════════════════════════════════════════

    @Then("Sort button should be visible in Users list screen")
    public void sortButtonShouldBeVisible() {
        Assert.assertTrue(page().isSortButtonVisible(), "No Sort button on the Users list.");
    }

    @Then("Filter button should be visible in Users list screen")
    public void filterButtonShouldBeVisible() {
        Assert.assertTrue(page().isFilterButtonVisible(), "No Filter button on the Users list.");
    }

    @When("User clicks on Sort button in Users list screen")
    public void userClicksSort() { page().clickSortButton(); }

    @When("User clicks on Filter button in Users list screen")
    public void userClicksFilter() { page().clickFilterButton(); }

    @Then("Sort popup should be displayed for Users")
    public void sortPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isSortPopupDisplayed(),
                "The Sort popup is not on display. On screen: " + page().visibleMessages());
    }

    @Then("Sort popup should be closed for Users")
    public void sortPopupShouldBeClosed() {
        Assert.assertTrue(page().isSortPopupClosed(), "The Sort popup is still open.");
    }

    @Then("Sort popup should offer the field {string} for Users")
    public void sortShouldOfferField(String field) {
        Assert.assertTrue(page().doesSortOfferField(field),
                "The Sort popup offers no \"" + field + "\". On screen: " + page().visibleMessages());
    }

    @Then("every sortable User field should offer Asc and Desc")
    public void everyFieldOffersBothDirections() {
        Assert.assertEquals(page().sortDirectionCount(), UserCreatePage.USER_SORT_FIELDS.size(),
                "The Sort popup shows " + page().sortDirectionCount() + " Asc control(s) for "
                + UserCreatePage.USER_SORT_FIELDS.size() + " field(s).");
    }

    @Then("Apply button should be visible in Users Sort popup")
    public void sortApplyVisible() {
        Assert.assertTrue(page().isSortApplyVisible(), "The Sort popup carries no Apply button.");
    }

    @When("User selects {string} with direction {string} in the Users Sort popup")
    public void userSelectsSort(String field, String direction) {
        page().sortUsersBy(field, "Asc".equalsIgnoreCase(direction));
    }

    @When("User clicks Apply button in Users Sort popup")
    public void userAppliesSort() { page().applyUserSort(); }

    @When("User notes the order of the User rows")
    public void userNotesTheOrder() {
        Assert.assertTrue(page().waitForUserRows(), "The Users list rendered no rows to note.");
        notedOrder = page().renderedUserNames();
    }

    @Then("the order of the User rows should be unchanged")
    public void orderShouldBeUnchanged() {
        Assert.assertTrue(page().waitForUserRows(), "The Users list rendered no rows to compare.");
        Assert.assertNotNull(notedOrder, "No row order was noted.");
        List<String> now = page().renderedUserNames();
        // The list is virtualised: how many rows are in the tree depends on where it is scrolled,
        // so only the rows present BOTH times can be compared.
        int common = Math.min(now.size(), notedOrder.size());
        Assert.assertTrue(common >= 2,
                "Only " + common + " row(s) were rendered both times, so the order proves nothing."
                + " Before: " + notedOrder + " now: " + now);
        Assert.assertEquals(now.subList(0, common), notedOrder.subList(0, common),
                "The row order changed. Before: " + notedOrder + " now: " + now);
    }

    @Then("User rows should be ordered by name {string}")
    public void rowsShouldBeOrdered(String direction) {
        boolean ascending = "ascending".equalsIgnoreCase(direction);
        Assert.assertTrue(page().waitForUserRows(),
                "The Users list rendered no rows to compare.");
        // The re-sorted list arrives a moment after Apply: read right away, the rows were still in the old order
        // (26 Nov: the two Users just created stood on top of "Name Asc"). Read until they are in order, 8 s at most.
        List<String> inOrder = utilities.ElementUtils.waitFor("Users rows in " + direction + " name order",
                java.time.Duration.ofSeconds(8), java.time.Duration.ofMillis(500), () -> {
                    List<String> now = page().renderedUserNamesAsShown();
                    return now.size() > 1 && utilities.NameOrder.firstOutOfOrder(now, ascending) < 0 ? now : null;
                });
        if (inOrder != null) return;
        List<String> names = page().renderedUserNamesAsShown();
        Assert.assertTrue(names.size() > 1,
                "The list rendered " + names.size() + " row(s), so an order cannot be proved.");
        int at = utilities.NameOrder.firstOutOfOrder(names, ascending);
        Assert.assertTrue(at < 0, "Users list sorted by Name " + direction + ": \"" + names.get(Math.max(at, 0))
                + "\" is listed before \"" + names.get(Math.max(at, 0) + 1) + "\" (case ignored; spaces, then symbols,"
                + " digits, letters), still so after 8 s. Rows on screen: " + names);
    }

    // ═══════════════════════════════════════════════════════════
    //  FILTER
    // ═══════════════════════════════════════════════════════════

    @Then("Filter popup should be displayed for Users")
    public void filterPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isFilterPopupDisplayed(),
                "The Filter popup is not on display. On screen: " + page().visibleMessages());
    }

    @Then("Filter popup should be closed for Users")
    public void filterPopupShouldBeClosed() {
        Assert.assertTrue(page().isFilterPopupClosed(), "The Filter popup is still open.");
    }

    @Then("Filter popup should offer the group {string} for Users")
    public void filterShouldOfferGroup(String group) {
        Assert.assertTrue(page().doesFilterOfferGroup(group),
                "The Filter popup offers no \"" + group + "\" group. On screen: " + page().visibleMessages());
    }

    @Then("Filter popup should offer the chip {string} for Users")
    public void filterShouldOfferChip(String chip) {
        Assert.assertTrue(page().userFilterChipLabels().contains(chip),
                "The Filter popup offers no \"" + chip + "\" chip. It offers: "
                + page().userFilterChipLabels());
    }

    @Then("every User filter chip should start unselected")
    public void everyChipStartsUnselected() {
        Assert.assertTrue(page().isEveryUserFilterChipUnselected(),
                "A filter chip is already selected: " + page().userFilterChipLabels());
    }

    @Then("Apply button should be visible in Users Filter popup")
    public void filterApplyVisible() {
        Assert.assertTrue(page().isFilterApplyVisible(), "The Filter popup carries no Apply button.");
    }

    @When("User selects the User filter chip {string}")
    public void userSelectsChip(String chip) { page().selectUserFilterChip(chip); }

    @When("User clicks Apply button in Users Filter popup")
    public void userAppliesFilter() { page().applyUserFilter(); }

    @When("User clicks close X on the Users list popup")
    public void userClosesListPopup() { page().closeListPopup(); }

    // ═══════════════════════════════════════════════════════════
    //  FIELD LIMITS
    // ═══════════════════════════════════════════════════════════

    @When("User enters {int} characters in the {string} field")
    public void userEntersCharacters(int count, String hint) {
        page().typeCharactersInto(hint, count);
    }

    @Then("the {string} field should hold exactly {int} characters")
    public void fieldShouldHoldExactly(String hint, int expected) {
        int held = page().charactersHeldBy(hint);
        Assert.assertEquals(held, expected,
                "The \"" + hint + "\" field holds " + held + " character(s).");
    }

    @Then("Users list should hold at least one row")
    public void listHoldsRows() {
        Assert.assertTrue(page().waitForUserRows(),
                "The Users list rendered no rows. On screen: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════════════
    //  OPTION AND CHIP INVENTORIES
    // ═══════════════════════════════════════════════════════════

    @Then("Blood Group dropdown should offer exactly {int} options")
    public void bloodGroupOptionCount(int expected) {
        List<String> options = page().bloodGroupOptionLabels();
        Assert.assertEquals(options.size(), expected,
                "The Blood Group dropdown offers " + options.size() + " option(s): " + options);
    }

    @Then("Blood Group dropdown should offer the option {string}")
    public void bloodGroupOffersOption(String option) {
        List<String> options = page().bloodGroupOptionLabels();
        Assert.assertTrue(options.contains(option),
                "The Blood Group dropdown offers no \"" + option + "\". It offers: " + options);
    }

    // ═══════════════════════════════════════════════════════════
    //  COUNTRY CODE
    // ═══════════════════════════════════════════════════════════

    @Then("the form should show exactly {int} country code controls")
    public void countryCodeControlCount(int expected) {
        List<String> codes = page().countryCodeLabels();
        Assert.assertEquals(codes.size(), expected,
                "The form shows " + codes.size() + " country code control(s): " + codes);
    }

    @Then("every country code control should read {string}")
    public void everyCountryCodeReads(String expected) {
        List<String> codes = page().countryCodeLabels();
        Assert.assertFalse(codes.isEmpty(), "The form shows no country code control at all.");
        for (String code : codes) {
            Assert.assertEquals(code, expected,
                    "A country code control reads \"" + code + "\". All of them: " + codes);
        }
    }
}
