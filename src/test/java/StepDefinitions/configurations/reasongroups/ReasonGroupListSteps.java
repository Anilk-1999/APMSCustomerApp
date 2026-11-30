package StepDefinitions.configurations.reasongroups;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.reasongroups.ReasonGroupPage;
import pageObject.configurations.reasongroups.ReasonGroupPage.ReasonGroupRow;
import utilities.ScenarioContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public class ReasonGroupListSteps {

    static final String NOTED       = "REASON_GROUP_NOTED";
    static final String SEARCH_TERM = "REASON_GROUP_SEARCH_TERM";

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private ReasonGroupPage page;

    @SuppressWarnings("unused")
    public ReasonGroupListSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private ReasonGroupPage page() {
        if (page == null) page = new ReasonGroupPage(driver);
        return page;
    }

    // ═══════════════════════════════════════════════════════
    //  THE LIST
    // ═══════════════════════════════════════════════════════

    @Then("Reason Groups list should be displayed")
    public void reasonGroupsListShouldBeDisplayed() {
        Assert.assertTrue(page().isListScreenDisplayed(), "The Reason Groups list is not displayed");
    }

    @And("Reason Groups header should read {string}, a count and {string}")
    public void reasonGroupsHeaderShouldRead(String title, String subtitle) {
        String header = page().headerText();
        Assert.assertNotNull(header, "The Reason Groups header is not on screen");
        Assert.assertTrue(header.matches(java.util.regex.Pattern.quote(title) + "\n[0-9]+\n" + java.util.regex.Pattern.quote(subtitle)),
                "The Reason Groups header does not read '" + title + " / <count> / " + subtitle + "': " + header.replace("\n", " / "));
    }

    @And("the Reason Groups header count should not be below the number of rendered rows")
    public void theHeaderCountShouldNotBeBelowTheRenderedRows() {
        int rendered = renderedRowsRequired().size();
        Assert.assertTrue(page().headerCount() >= rendered,
                "The header counts " + page().headerCount() + " Reason Groups but " + rendered + " rows are rendered");
    }

    @And("every rendered Reason Group row should show an id and the status {string} or {string}")
    public void everyRenderedRowShouldShowAnIdAndAStatus(String first, String second) {
        for (ReasonGroupRow r : renderedRowsRequired()) {
            Assert.assertTrue(r.id().matches("#AGA[0-9]+"), "A Reason Group row shows no #AGA id: " + r);
            Assert.assertFalse(r.name().isEmpty(), "A Reason Group row shows no name: " + r);
            Assert.assertTrue(r.status().equals(first) || r.status().equals(second), "Status of the Reason Group row " + r);
        }
    }

    @And("^(Search|Sort) button should be visible in Reason Groups list$")
    public void buttonShouldBeVisible(String which) {
        Assert.assertTrue(page().isListButtonVisible(which), which + " button not visible on the Reason Groups list");
    }

    @When("User goes back to Account Preferences from the Reason Groups list")
    public void userGoesBackToAccountPreferences() {
        page().goBack();
    }

    // ═══════════════════════════════════════════════════════
    //  THE NOTED RECORD
    // ═══════════════════════════════════════════════════════

    @When("User notes the first listed Reason Group")
    public void userNotesTheFirstListedReasonGroup() {
        List<ReasonGroupRow> rows = renderedRowsRequired();
        ReasonGroupRow noted = rows.stream().filter(r -> r.name().matches("[A-Za-z0-9 ]{3,}")).findFirst()
                .orElseThrow(() -> new AssertionError("No rendered Reason Group has a name of letters and digits to search by: " + rows));
        context.set(NOTED, noted);
    }

    @When("User clicks on the noted Reason Group")
    public void userClicksOnTheNotedReasonGroup() {
        page().clickRow(noted(context).id());
    }

    @When("User clicks the noted Reason Group multiple times quickly")
    public void userClicksTheNotedReasonGroupMultipleTimesQuickly() {
        page().clickRowTwiceQuickly(noted(context).id());
    }

    @Then("only one View Reason Group popup should open")
    public void onlyOneViewReasonGroupPopupShouldOpen() {
        Assert.assertEquals(page().viewPopupCount(), 1, "View Reason Group popups open");
    }

    // ═══════════════════════════════════════════════════════
    //  SEARCH
    // ═══════════════════════════════════════════════════════

    @And("User enters the noted Reason Group name in the search field")
    public void userEntersTheNotedReasonGroupName() {
        search(noted(context).name());
    }

    @And("User enters the first three letters of the noted Reason Group name in the search field")
    public void userEntersTheFirstThreeLetters() {
        search(noted(context).name().substring(0, 3));
    }

    private void search(String term) {
        page().enterSearchText(term);
        context.set(SEARCH_TERM, term);
    }

    @Then("every listed Reason Group name should contain the search term")
    public void everyListedNameShouldContainTheSearchTerm() {
        String term = context.getString(SEARCH_TERM);
        Assert.assertNotNull(term, "No Reason Group search term was entered in this scenario");
        String lower = term.toLowerCase(Locale.ROOT);
        List<ReasonGroupRow> rows = page().waitForRows(r -> !r.isEmpty()
                && r.stream().allMatch(s -> s.name().toLowerCase(Locale.ROOT).contains(lower)), 15);
        Assert.assertFalse(rows.isEmpty(), "No Reason Group was listed for the search '" + term + "'");
        for (ReasonGroupRow r : rows) {
            Assert.assertTrue(r.name().toLowerCase(Locale.ROOT).contains(lower), "Search '" + term + "' listed " + r);
        }
    }

    @And("the noted Reason Group should be listed")
    public void theNotedReasonGroupShouldBeListed() {
        ReasonGroupRow noted = noted(context);
        List<ReasonGroupRow> rows = page().waitForRows(r -> r.contains(noted), 10);
        Assert.assertTrue(rows.contains(noted), noted + " is not listed. Listed: " + rows);
    }

    @And("Reason Groups header should count the listed rows")
    public void reasonGroupsHeaderShouldCountTheListedRows() {
        int listed = renderedRowsRequired().size();
        Assert.assertEquals(page().waitForHeaderCount(n -> n == listed, 10), listed, "The Reason Groups header count");
    }

    @Then("no Reason Group should be listed")
    public void noReasonGroupShouldBeListed() {
        Assert.assertTrue(page().isSearchOpen(), "The list search is not open, so an empty list proves nothing");
        List<ReasonGroupRow> rows = page().waitForRows(List::isEmpty, 10);
        Assert.assertTrue(rows.isEmpty(), "Reason Groups are listed: " + rows);
    }

    @And("Reason Groups header should count {int}")
    public void reasonGroupsHeaderShouldCount(int expected) {
        Assert.assertEquals(page().waitForHeaderCount(n -> n == expected, 10), expected, "The Reason Groups header count");
    }

    @And("\"No results found\" should be shown in the Reason Groups list")
    public void noResultsFoundShouldBeShown() {
        Assert.assertTrue(page().isNoResultsShown(), "'No results found' is not shown");
    }

    // ═══════════════════════════════════════════════════════
    //  SORT
    // ═══════════════════════════════════════════════════════

    @When("User clicks the Sort button on the Reason Groups list")
    public void userClicksTheSortButton() {
        page().openSortPopup();
    }

    @Then("Reason Group Sort popup should be displayed")
    public void reasonGroupSortPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isSortPopupDisplayed(), "The Reason Group Sort popup is not displayed");
    }

    @And("Reason Group Sort popup should offer {string}")
    public void reasonGroupSortPopupShouldOffer(String option) {
        Assert.assertTrue(page().isSortOptionOffered(option), "The Reason Group Sort popup does not offer '" + option + "' with Asc and Desc");
    }

    @When("User chooses {string} {string} in the Reason Group Sort popup")
    public void userChoosesInTheSortPopup(String option, String direction) {
        page().chooseSort(option, direction);
    }

    @And("User applies the Reason Group Sort")
    public void userAppliesTheReasonGroupSort() {
        page().applySort();
    }

    @Then("^Reason Groups should be ordered by (id|name) \"([^\"]*)\"$")
    public void reasonGroupsShouldBeOrderedBy(String key, String direction) {
        if (key.equals("id")) assertOrdered(ReasonGroupRow::idNumber, Comparator.naturalOrder(), direction, key);
        else assertOrdered(ReasonGroupRow::name, String.CASE_INSENSITIVE_ORDER, direction, key);
    }

    // ═══════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════

    static ReasonGroupRow noted(ScenarioContext context) {
        Object row = context.get(NOTED);
        Assert.assertNotNull(row, "No Reason Group was noted in this scenario");
        return (ReasonGroupRow) row;
    }

    private List<ReasonGroupRow> renderedRowsRequired() {
        List<ReasonGroupRow> rows = page().waitForRows(r -> !r.isEmpty(), 10);
        Assert.assertFalse(rows.isEmpty(), "The Reason Groups list renders no rows");
        return rows;
    }

    private <T> void assertOrdered(Function<ReasonGroupRow, T> sortKey, Comparator<T> order, String direction, String what) {
        Comparator<T> expectedOrder = "desc".equalsIgnoreCase(direction) ? order.reversed() : order;
        List<ReasonGroupRow> rows = page().waitForRows(r -> r.size() >= 2 && isOrdered(keys(r, sortKey), expectedOrder), 12);
        Assert.assertTrue(rows.size() >= 2, "Only " + rows.size() + " Reason Group row(s) are rendered, so an order cannot be judged");
        List<T> actual = keys(rows, sortKey);
        List<T> expected = new ArrayList<>(actual);
        expected.sort(expectedOrder);
        Assert.assertEquals(actual, expected, "Reason Groups are not ordered by " + what + " " + direction + ". Rows: " + rows);
    }

    private static <T> List<T> keys(List<ReasonGroupRow> rows, Function<ReasonGroupRow, T> sortKey) {
        List<T> out = new ArrayList<>();
        for (ReasonGroupRow r : rows) out.add(sortKey.apply(r));
        return out;
    }

    private static <T> boolean isOrdered(List<T> values, Comparator<T> order) {
        for (int i = 1; i < values.size(); i++) {
            if (order.compare(values.get(i - 1), values.get(i)) > 0) return false;
        }
        return true;
    }
}
