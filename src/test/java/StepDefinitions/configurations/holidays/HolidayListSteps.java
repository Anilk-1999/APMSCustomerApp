package StepDefinitions.configurations.holidays;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.holidays.HolidayPage;
import pageObject.configurations.holidays.HolidayPage.HolidayRow;
import utilities.ScenarioContext;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

public class HolidayListSteps {

    private static final String ROWS_BEFORE_SORT = "HOLIDAY_ROWS_BEFORE_SORT";
    private static final String FIRST_ROW        = "HOLIDAY_FIRST_ROW";
    private static final String NAMED_COUNT      = "HOLIDAY_COUNT_";

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private HolidayPage           holidayPage;

    @SuppressWarnings("unused")
    public HolidayListSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private HolidayPage page() {
        if (holidayPage == null) holidayPage = new HolidayPage(driver);
        return holidayPage;
    }

    // ═══════════════════════════════════════════════════════
    //  SORT POPUP
    // ═══════════════════════════════════════════════════════

    @When("User clicks the Sort button on the Holidays list")
    public void userClicksTheSortButtonOnTheHolidaysList() {
        page().openSortPopup();
    }

    @Then("Holiday Sort popup should be displayed")
    public void holidaySortPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isSortPopupDisplayed(), "The Holiday Sort popup is not open");
    }

    @And("Holiday Sort popup should offer {string}")
    public void holidaySortPopupShouldOffer(String option) {
        Assert.assertTrue(page().isSortOptionOffered(option), "The Holiday Sort popup does not offer '" + option + "'");
    }

    @Then("Holiday Sort popup should be closed")
    public void holidaySortPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForSortPopupClosed(8), "The Holiday Sort popup is still open");
    }

    @When("User chooses {string} {string} in the Holiday Sort popup")
    public void userChoosesInTheHolidaySortPopup(String option, String direction) {
        page().chooseSort(option, direction);
    }

    @And("User applies the Holiday Sort")
    public void userAppliesTheHolidaySort() {
        context.set(ROWS_BEFORE_SORT, page().renderedRows());
        page().applySort();
    }

    // ═══════════════════════════════════════════════════════
    //  SORT ORDER
    // ═══════════════════════════════════════════════════════

    @And("Holidays should be ordered by name {string}")
    public void holidaysShouldBeOrderedByName(String direction) {
        assertOrdered(HolidayRow::name, String.CASE_INSENSITIVE_ORDER, direction, "name");
    }

    @And("Holidays should be ordered by date {string}")
    public void holidaysShouldBeOrderedByDate(String direction) {
        assertOrdered(HolidayRow::localDate, Comparator.naturalOrder(), direction, "date");
    }

    @And("Holidays should be ordered by id {string}")
    public void holidaysShouldBeOrderedById(String direction) {
        assertOrdered(HolidayRow::idNumber, Comparator.naturalOrder(), direction, "id");
    }

    private <T> void assertOrdered(Function<HolidayRow, T> key, Comparator<T> order, String direction, String what) {
        Comparator<T> expectedOrder = "desc".equalsIgnoreCase(direction) ? order.reversed() : order;
        List<HolidayRow> rows = page().waitForRows(r -> r.size() >= 2 && isOrdered(keys(r, key), expectedOrder), 12);
        Assert.assertTrue(rows.size() >= 2, "Only " + rows.size() + " Holiday row(s) are rendered — an order cannot be judged");
        List<T> actual = keys(rows, key);
        List<T> expected = new ArrayList<>(actual);
        expected.sort(expectedOrder);
        Assert.assertEquals(actual, expected, "Holidays are not ordered by " + what + " " + direction + ". Rows: " + rows);
    }

    private static <T> List<T> keys(List<HolidayRow> rows, Function<HolidayRow, T> key) {
        List<T> out = new ArrayList<>();
        for (HolidayRow r : rows) out.add(key.apply(r));
        return out;
    }

    private static <T> boolean isOrdered(List<T> values, Comparator<T> order) {
        for (int i = 1; i < values.size(); i++) {
            if (order.compare(values.get(i - 1), values.get(i)) > 0) return false;
        }
        return true;
    }

    @And("Holidays should be grouped by Holiday Type")
    public void holidaysShouldBeGroupedByHolidayType() {
        assertGrouped(HolidayRow::type, "Holiday Type");
    }

    @And("Holidays should be grouped by Status")
    public void holidaysShouldBeGroupedByStatus() {
        assertGrouped(HolidayRow::status, "Status");
    }

    @SuppressWarnings("unchecked")
    private void assertGrouped(Function<HolidayRow, String> key, String what) {
        List<HolidayRow> before = (List<HolidayRow>) context.get(ROWS_BEFORE_SORT);
        page().waitForRows(r -> !r.equals(before), 6);
        List<HolidayRow> rows = page().waitForRows(r -> r.size() >= 2 && changes(keys(r, key)) <= 1, 12);
        Assert.assertTrue(rows.size() >= 2, "Only " + rows.size() + " Holiday row(s) are rendered — grouping cannot be judged");
        Assert.assertTrue(changes(keys(rows, key)) <= 1, "Holidays are not grouped by " + what + ": " + keys(rows, key));
    }

    private static int changes(List<String> values) {
        int changes = 0;
        for (int i = 1; i < values.size(); i++) {
            if (!values.get(i).equals(values.get(i - 1))) changes++;
        }
        return changes;
    }

    @When("User notes the first Holiday row")
    public void userNotesTheFirstHolidayRow() {
        List<HolidayRow> rows = page().renderedRows();
        Assert.assertFalse(rows.isEmpty(), "The Holidays list renders no rows");
        context.set(FIRST_ROW, rows.get(0));
    }

    @And("the first Holiday row should have a different Holiday Type from the noted one")
    public void theFirstHolidayRowShouldHaveADifferentHolidayType() {
        assertFirstRowDiffers(HolidayRow::type, "Holiday Type");
    }

    @And("the first Holiday row should have a different Status from the noted one")
    public void theFirstHolidayRowShouldHaveADifferentStatus() {
        assertFirstRowDiffers(HolidayRow::status, "Status");
    }

    private void assertFirstRowDiffers(Function<HolidayRow, String> key, String what) {
        HolidayRow noted = (HolidayRow) context.get(FIRST_ROW);
        Assert.assertNotNull(noted, "No first row was noted");
        String before = key.apply(noted);
        List<HolidayRow> rows = page().waitForRows(r -> !r.isEmpty() && !key.apply(r.get(0)).equals(before), 12);
        Assert.assertFalse(rows.isEmpty(), "The Holidays list renders no rows");
        Assert.assertNotEquals(key.apply(rows.get(0)), before,
                "Reversing the sort left a " + before + " Holiday first: " + rows);
    }

    // ═══════════════════════════════════════════════════════
    //  FILTER POPUP
    // ═══════════════════════════════════════════════════════

    @When("User clicks the Filter button on the Holidays list")
    public void userClicksTheFilterButtonOnTheHolidaysList() {
        page().openFilterPopup();
    }

    @Then("Holiday Filter popup should be displayed")
    public void holidayFilterPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isFilterPopupDisplayed(), "The Holiday Filter popup is not open");
    }

    @And("Holiday Filter popup should offer {string} under {string}")
    public void holidayFilterPopupShouldOfferUnder(String chip, String group) {
        Assert.assertTrue(page().isFilterChipUnderGroup(chip, group),
                "The Holiday Filter popup does not offer '" + chip + "' under '" + group + "'");
    }

    @Then("Holiday Filter popup should be closed")
    public void holidayFilterPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForFilterPopupClosed(8), "The Holiday Filter popup is still open");
    }

    @When("User selects the {string} filter chip")
    public void userSelectsTheFilterChip(String chip) {
        page().selectFilterChip(chip);
    }

    @And("User applies the Holiday Filter")
    public void userAppliesTheHolidayFilter() {
        page().applyFilter();
    }

    @And("every rendered Holiday should have Holiday Type {string}")
    public void everyRenderedHolidayShouldHaveHolidayType(String type) {
        assertEveryRow(HolidayRow::type, type, "Holiday Type");
    }

    @And("every rendered Holiday should have Status {string}")
    public void everyRenderedHolidayShouldHaveStatus(String status) {
        assertEveryRow(HolidayRow::status, status, "Status");
    }

    private void assertEveryRow(Function<HolidayRow, String> key, String expected, String what) {
        List<HolidayRow> rows = page().waitForRows(r -> !r.isEmpty()
                && r.stream().allMatch(h -> expected.equals(key.apply(h))), 12);
        Assert.assertFalse(rows.isEmpty(), "The filtered Holidays list renders no rows");
        for (HolidayRow r : rows) {
            Assert.assertEquals(key.apply(r), expected, "A Holiday with the wrong " + what + " survived the filter: " + r);
        }
    }

    @And("User notes the filtered Holidays count as {string}")
    public void userNotesTheFilteredHolidaysCountAs(String label) {
        int total = (Integer) context.get(HolidaySteps.COUNT_NOTED);
        int count = page().waitForHeaderCount(n -> n >= 0 && n != total, 6);
        Assert.assertTrue(count >= 0, "The Holidays header shows no count after filtering");
        context.set(NAMED_COUNT + label, count);
    }

    @And("the {string} and {string} counts should add up to the noted Holidays count")
    public void theCountsShouldAddUpToTheNotedHolidaysCount(String first, String second) {
        Object a = context.get(NAMED_COUNT + first);
        Object b = context.get(NAMED_COUNT + second);
        Assert.assertNotNull(a, "No '" + first + "' count was noted");
        Assert.assertNotNull(b, "No '" + second + "' count was noted");
        int total = (Integer) context.get(HolidaySteps.COUNT_NOTED);
        Assert.assertEquals((int) (Integer) a + (Integer) b, total,
                "'" + first + "' (" + a + ") plus '" + second + "' (" + b + ") Holidays");
    }

    // ═══════════════════════════════════════════════════════
    //  SEARCH
    // ═══════════════════════════════════════════════════════

    @And("User enters the Holiday search term {string}")
    public void userEntersTheHolidaySearchTerm(String which) {
        String name = context.getString(ScenarioContext.HOLIDAY_NAME);
        Assert.assertNotNull(name, "No Holiday name is known in this scenario");
        String term = switch (which) {
            case "the exact name"             -> name;
            case "a partial name"             -> name.substring(0, name.length() - 2);
            case "the name in upper case"     -> name.toUpperCase();
            case "a name that does not exist" -> "NoSuchHoliday" + (System.currentTimeMillis() % 100000);
            default -> throw new IllegalArgumentException("Unknown Holiday search term: " + which);
        };
        page().enterSearchText(term);
        context.set(HolidaySteps.SEARCH_TERM, term);
    }

    @Then("Holiday search results should be {string}")
    public void holidaySearchResultsShouldBe(String result) {
        String term = context.getString(HolidaySteps.SEARCH_TERM);
        String name = context.getString(ScenarioContext.HOLIDAY_NAME);
        switch (result) {
            case "the Holiday listed" -> {
                String lower = term.toLowerCase();
                List<HolidayRow> rows = page().waitForRows(r -> r.stream().anyMatch(h -> name.equals(h.name()))
                        && r.stream().allMatch(h -> h.name() != null && h.name().toLowerCase().contains(lower)), 15);
                Assert.assertTrue(rows.stream().anyMatch(h -> name.equals(h.name())),
                        "Searching '" + term + "' did not list '" + name + "'. Listed: " + rows);
                for (HolidayRow r : rows) {
                    Assert.assertTrue(r.name().toLowerCase().contains(lower),
                            "Searching '" + term + "' listed a Holiday that does not match it: " + r);
                }
            }
            case "no Holidays listed" -> {
                List<HolidayRow> rows = page().waitForRows(List::isEmpty, 10);
                Assert.assertEquals(rows, Collections.emptyList(), "Searching '" + term + "' listed Holidays");
            }
            default -> throw new IllegalArgumentException("Unknown Holiday search result: " + result);
        }
    }
}
