package StepDefinitions.configurations.units;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.units.UnitPage;
import pageObject.configurations.units.UnitPage.UnitRow;
import pageObject.configurations.users.UserCreatePage;
import utilities.ScenarioContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.regex.Pattern;

public class UnitListSteps {

    static final String NOTED       = "UNIT_NOTED";
    static final String SEARCH_TERM = "UNIT_SEARCH_TERM";
    static final String ORDER       = "UNIT_ORDER";

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private UnitPage page;

    @SuppressWarnings("unused")
    public UnitListSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private UnitPage page() {
        if (page == null) page = new UnitPage(driver);
        return page;
    }

    // ═══════════════════════════════════════════════════════
    //  THE LIST
    // ═══════════════════════════════════════════════════════

    @Then("the Units list should be displayed")
    public void theUnitsListShouldBeDisplayed() {
        Assert.assertTrue(page().isListScreenDisplayed(), "The Units list is not displayed");
    }

    @And("the Units header should read {string}, a count and {string}")
    public void theUnitsHeaderShouldRead(String title, String subtitle) {
        String header = page().headerText();
        Assert.assertNotNull(header, "The Units header is not on screen");
        Assert.assertTrue(header.matches(Pattern.quote(title) + "\n[0-9]+\n" + Pattern.quote(subtitle)),
                "The Units header does not read '" + title + " / <count> / " + subtitle + "': " + header.replace("\n", " / "));
    }

    @And("the Units header count should equal the number of listed units")
    public void theUnitsHeaderCountShouldEqualTheListedUnits() {
        int listed = renderedRowsRequired().size();
        Assert.assertEquals(page().waitForHeaderCount(n -> n == listed, 10), listed, "The Units header count against the listed units");
    }

    @And("^the (Search|Sort) button should be visible on the Units list$")
    public void theButtonShouldBeVisible(String which) {
        Assert.assertTrue(page().isListButtonVisible(which), which + " button not visible on the Units list");
    }

    @And("the Units list should have no Add button")
    public void theUnitsListShouldHaveNoAddButton() {
        Assert.assertFalse(page().isAddButtonShown(), "The Units list shows an Add button");
    }

    @Then("every listed unit should show an id and a name")
    public void everyListedUnitShouldShowAnIdAndAName() {
        for (UnitRow r : renderedRowsRequired()) {
            Assert.assertTrue(r.id().matches("#UTA[0-9]+"), "A unit card shows no #UTA id: " + r);
            Assert.assertFalse(r.name().isEmpty(), "A unit card shows no name: " + r);
        }
    }

    @And("every listed unit should show {string}")
    public void everyListedUnitShouldShow(String label) {
        for (UnitRow r : renderedRowsRequired()) {
            Assert.assertTrue(r.details().containsKey(label), "Unit " + r.id() + " card shows no \"" + label + "\": " + r.details());
            Assert.assertFalse(r.details().get(label).isEmpty(), "Unit " + r.id() + " card shows \"" + label + "\" with no value");
        }
    }

    @When("User goes back to Account Preferences from the Units list")
    public void userGoesBackToAccountPreferences() {
        page().goBack();
    }

    @Then("the Account Preferences screen should be displayed")
    public void theAccountPreferencesScreenShouldBeDisplayed() {
        Assert.assertEquals(new UserCreatePage(driver).getAccountPreferenceHeader(), "Account Preferences", "The screen header");
    }

    // ═══════════════════════════════════════════════════════
    //  THE NOTED UNIT
    // ═══════════════════════════════════════════════════════

    @When("User notes the first listed unit")
    public void userNotesTheFirstListedUnit() {
        context.set(NOTED, renderedRowsRequired().get(0));
    }

    @When("User clicks on the noted unit")
    public void userClicksOnTheNotedUnit() {
        page().clickRow(noted(context).id());
    }

    @When("User clicks the noted unit twice quickly")
    public void userClicksTheNotedUnitTwiceQuickly() {
        page().clickRowTwiceQuickly(noted(context).id());
    }

    @Then("only one View Unit popup should open")
    public void onlyOneViewUnitPopupShouldOpen() {
        Assert.assertEquals(page().viewPopupCount(), 1, "View Unit popups open");
    }

    @When("User long presses the noted unit")
    public void userLongPressesTheNotedUnit() {
        page().longPressRow(noted(context).id());
    }

    @Then("Action Menus should be displayed for the unit")
    public void actionMenusShouldBeDisplayed() {
        Assert.assertTrue(page().isActionMenusDisplayed(), "Action Menus is not displayed");
    }

    @And("Action Menus should offer {string}")
    public void actionMenusShouldOffer(String option) {
        Assert.assertTrue(page().isActionMenuOptionShown(option), "Action Menus does not offer \"" + option + "\"");
    }

    @When("User closes the unit Action Menus")
    public void userClosesTheUnitActionMenus() {
        page().dismissActionMenus();
    }

    @When("User opens {string} from the noted unit's Action Menus")
    public void userOpensFromTheNotedUnitsActionMenus(String option) {
        page().longPressRow(noted(context).id());
        page().openActionMenuOption(option);
    }

    // ═══════════════════════════════════════════════════════
    //  SEARCH
    // ═══════════════════════════════════════════════════════

    @And("User enters the noted unit name in the search field")
    public void userEntersTheNotedUnitName() {
        search(noted(context).name());
    }

    @And("User enters the noted unit name in capital letters in the search field")
    public void userEntersTheNotedUnitNameInCapitals() {
        search(noted(context).name().toUpperCase(Locale.ROOT));
    }

    @And("User enters the first three letters of the noted unit name in the search field")
    public void userEntersTheFirstThreeLetters() {
        search(noted(context).name().substring(0, 3));
    }

    private void search(String term) {
        page().enterSearchText(term);
        context.set(SEARCH_TERM, term);
    }

    @Then("every listed unit name should contain the search term")
    public void everyListedUnitNameShouldContainTheSearchTerm() {
        String term = context.getString(SEARCH_TERM);
        Assert.assertNotNull(term, "No unit search term was entered in this scenario");
        String lower = term.toLowerCase(Locale.ROOT);
        List<UnitRow> rows = page().waitForRows(r -> !r.isEmpty()
                && r.stream().allMatch(s -> s.name().toLowerCase(Locale.ROOT).contains(lower)), 15);
        Assert.assertFalse(rows.isEmpty(), "No unit was listed for the search '" + term + "'");
        for (UnitRow r : rows) {
            Assert.assertTrue(r.name().toLowerCase(Locale.ROOT).contains(lower), "Search '" + term + "' listed " + r);
        }
    }

    @And("the noted unit should be listed")
    public void theNotedUnitShouldBeListed() {
        String id = noted(context).id();
        List<UnitRow> rows = page().waitForRows(r -> r.stream().anyMatch(u -> u.id().equals(id)), 10);
        Assert.assertTrue(rows.stream().anyMatch(u -> u.id().equals(id)), "Unit " + id + " is not listed. Listed: " + rows);
    }

    @Then("no unit should be listed")
    public void noUnitShouldBeListed() {
        Assert.assertTrue(page().isSearchOpen(), "The list search is not open, so an empty list proves nothing");
        List<UnitRow> rows = page().waitForRows(List::isEmpty, 10);
        Assert.assertTrue(rows.isEmpty(), "Units are listed: " + rows);
    }

    @And("the Units header should count {int}")
    public void theUnitsHeaderShouldCount(int expected) {
        Assert.assertEquals(page().waitForHeaderCount(n -> n == expected, 10), expected, "The Units header count");
    }

    @And("\"No results found\" should be shown in the Units list")
    public void noResultsFoundShouldBeShown() {
        Assert.assertTrue(page().isNoResultsShown(), "'No results found' is not shown");
    }

    // ═══════════════════════════════════════════════════════
    //  SORT
    // ═══════════════════════════════════════════════════════

    @When("User notes the order of the listed units")
    public void userNotesTheOrderOfTheListedUnits() {
        context.set(ORDER, ids(renderedRowsRequired()));
    }

    @When("User clicks the Sort button on the Units list")
    public void userClicksTheSortButton() {
        page().openSortPopup();
    }

    @Then("the Unit Sort popup should be displayed")
    public void theUnitSortPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isSortPopupDisplayed(), "The Unit Sort popup is not displayed");
    }

    @And("the Unit Sort popup should offer {string}")
    public void theUnitSortPopupShouldOffer(String option) {
        Assert.assertTrue(page().isSortOptionOffered(option),
                "The Unit Sort popup does not offer '" + option + "' with Asc and Desc. It offers " + page().sortOptionsOffered());
    }

    @When("User chooses {string} {string} in the Unit Sort popup")
    public void userChoosesInTheUnitSortPopup(String option, String direction) {
        page().chooseSort(option, direction);
    }

    @And("User applies the Unit Sort")
    public void userAppliesTheUnitSort() {
        page().applySort();
    }

    @When("User closes the Unit Sort popup")
    public void userClosesTheUnitSortPopup() {
        page().tapSortClose();
    }

    @Then("the Confirmation Alert should be shown for the Unit Sort popup")
    public void theConfirmationAlertShouldBeShownForTheUnitSortPopup() {
        Assert.assertTrue(page().isExitAlertShown(), "Closing the Unit Sort popup with a choice made asked no Confirmation Alert");
    }

    @When("User answers \"Yes, Exit\" on the Confirmation Alert of the Unit Sort popup")
    public void userAnswersYesExitOnTheUnitSortAlert() {
        page().confirmExitAlert();
    }

    @Then("the Unit Sort popup should be closed")
    public void theUnitSortPopupShouldBeClosed() {
        Assert.assertTrue(page().isSortPopupClosed(), "The Unit Sort popup is still open");
    }

    @Then("the Unit Sort popup should close without a Confirmation Alert")
    public void theUnitSortPopupShouldCloseWithoutAConfirmationAlert() {
        Assert.assertFalse(page().isExitAlertShown(), "Closing the Unit Sort popup with no choice made asked the Confirmation Alert");
        Assert.assertTrue(page().isSortPopupClosed(), "The Unit Sort popup is still open");
    }

    @Then("^the units should be ordered by (id|name|alias name) \"([^\"]*)\"$")
    public void theUnitsShouldBeOrderedBy(String key, String direction) {
        switch (key) {
            case "id" -> assertOrdered(UnitRow::idNumber, Comparator.naturalOrder(), direction, key);
            case "name" -> assertOrdered(UnitRow::name, String.CASE_INSENSITIVE_ORDER, direction, key);
            default -> assertOrdered(r -> r.detail("Alias Name"), String.CASE_INSENSITIVE_ORDER, direction, key);
        }
    }

    @Then("the units should keep the noted order")
    public void theUnitsShouldKeepTheNotedOrder() {
        Object noted = context.get(ORDER);
        Assert.assertNotNull(noted, "The order of the units was not noted in this scenario");
        Assert.assertEquals(ids(renderedRowsRequired()), noted, "The order of the listed units");
    }

    // ═══════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════

    static UnitRow noted(ScenarioContext context) {
        Object row = context.get(NOTED);
        Assert.assertNotNull(row, "No unit was noted in this scenario");
        return (UnitRow) row;
    }

    private List<UnitRow> renderedRowsRequired() {
        List<UnitRow> rows = page().waitForRows(r -> !r.isEmpty(), 10);
        Assert.assertFalse(rows.isEmpty(), "The Units list renders no units");
        return rows;
    }

    private static List<String> ids(List<UnitRow> rows) {
        List<String> out = new ArrayList<>();
        for (UnitRow r : rows) out.add(r.id());
        return out;
    }

    private <T> void assertOrdered(Function<UnitRow, T> sortKey, Comparator<T> order, String direction, String what) {
        Comparator<T> expectedOrder = "desc".equalsIgnoreCase(direction) ? order.reversed() : order;
        List<UnitRow> rows = page().waitForRows(r -> r.size() >= 2 && isOrdered(keys(r, sortKey), expectedOrder), 12);
        Assert.assertTrue(rows.size() >= 2, "Only " + rows.size() + " unit(s) are listed, so an order cannot be judged");
        List<T> actual = keys(rows, sortKey);
        List<T> expected = new ArrayList<>(actual);
        expected.sort(expectedOrder);
        Assert.assertEquals(actual, expected, "Units are not ordered by " + what + " " + direction + ". Rows: " + rows);
    }

    private static <T> List<T> keys(List<UnitRow> rows, Function<UnitRow, T> sortKey) {
        List<T> out = new ArrayList<>();
        for (UnitRow r : rows) out.add(sortKey.apply(r));
        return out;
    }

    private static <T> boolean isOrdered(List<T> values, Comparator<T> order) {
        for (int i = 1; i < values.size(); i++) {
            if (order.compare(values.get(i - 1), values.get(i)) > 0) return false;
        }
        return true;
    }
}
