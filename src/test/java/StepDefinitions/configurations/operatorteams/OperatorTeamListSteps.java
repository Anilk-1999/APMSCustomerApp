package StepDefinitions.configurations.operatorteams;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.operatorteams.OperatorTeamPage;
import pageObject.configurations.operatorteams.OperatorTeamPage.TeamRow;
import utilities.ScenarioContext;

import java.util.Collections;
import java.util.List;

public class OperatorTeamListSteps {

    private static final String SEEN_IDS = "OPTEAM_SEEN_IDS";

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private OperatorTeamPage      page;

    @SuppressWarnings("unused")
    public OperatorTeamListSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private OperatorTeamPage page() {
        if (page == null) page = new OperatorTeamPage(driver);
        return page;
    }

    @And("Operator Team list should offer no Sort or Filter button")
    public void operatorTeamListShouldOfferNoSortOrFilterButton() {
        Assert.assertFalse(page().hasSortOrFilterButton(), "The Operator Team list shows a Sort or Filter button");
    }

    @And("User enters the Team Code of the other Operator Team in the search field")
    public void userEntersTheTeamCodeOfTheOtherOperatorTeamInTheSearchField() {
        String code = context.getString(OperatorTeamSteps.OTHER_CODE);
        Assert.assertNotNull(code, "No other Operator Team code is known in this scenario");
        page().enterSearchText(code);
        context.set(OperatorTeamSteps.SEARCH_TERM, code);
    }

    @Then("the Operator Team with that Team Code should be listed")
    public void theOperatorTeamWithThatTeamCodeShouldBeListed() {
        String code = context.getString(OperatorTeamSteps.OTHER_CODE);
        List<TeamRow> rows = page().waitForRows(r -> r.stream().anyMatch(t -> code.equals(t.code())), 15);
        Assert.assertTrue(rows.stream().anyMatch(t -> code.equals(t.code())), "No Operator Team with Team Code '" + code + "' is listed: " + rows);
    }

    @And("every listed Operator Team should match the search by name or Team Code")
    public void everyListedOperatorTeamShouldMatchTheSearchByNameOrTeamCode() {
        String term = context.getString(OperatorTeamSteps.SEARCH_TERM).toLowerCase();
        List<TeamRow> rows = page().renderedRows();
        Assert.assertFalse(rows.isEmpty(), "The search lists no Operator Teams");
        for (TeamRow r : rows) {
            Assert.assertTrue(r.name().toLowerCase().contains(term) || r.code().toLowerCase().contains(term),
                    "Searching '" + term + "' listed an Operator Team matching neither name nor code: " + r);
        }
    }

    @And("User scrolls the Operator Team list to the end")
    public void userScrollsTheOperatorTeamListToTheEnd() {
        context.set(SEEN_IDS, page().scrollToEndCollectingIds());
    }

    @Then("\"End Of List\" should be shown at the bottom of the Operator Team list")
    public void endOfListShouldBeShownAtTheBottomOfTheOperatorTeamList() {
        Assert.assertTrue(page().isEndOfListShown(), "'End Of List' is not shown");
    }

    @And("the distinct Operator Teams seen while scrolling should equal the noted count")
    @SuppressWarnings("unchecked")
    public void theDistinctOperatorTeamsSeenWhileScrollingShouldEqualTheNotedCount() {
        java.util.Set<String> seen = (java.util.Set<String>) context.get(SEEN_IDS);
        Object noted = context.get(OperatorTeamSteps.COUNT_NOTED);
        Assert.assertNotNull(seen, "The list was never scrolled in this scenario");
        Assert.assertNotNull(noted, "The Operator Team count was never noted");
        Assert.assertEquals(seen.size(), (int) (Integer) noted, "Distinct Operator Teams seen while scrolling: " + seen);
    }

    @When("User scrolls the Operator Team list back to the top")
    public void userScrollsTheOperatorTeamListBackToTheTop() {
        page().scrollListToTop();
    }

    @And("User enters the Operator Team search term {string}")
    public void userEntersTheOperatorTeamSearchTerm(String which) {
        String name = context.getString(OperatorTeamSteps.TEAM_NAME);
        Assert.assertNotNull(name, "No Operator Team name is known in this scenario");
        String term = switch (which) {
            case "the exact name"             -> name;
            case "a partial name"             -> name.substring(0, name.length() - 2);
            case "the name in upper case"     -> name.toUpperCase();
            case "a name that does not exist" -> "NoSuchTeam" + (System.currentTimeMillis() % 100000);
            default -> throw new IllegalArgumentException("Unknown Operator Team search term: " + which);
        };
        page().enterSearchText(term);
        context.set(OperatorTeamSteps.SEARCH_TERM, term);
    }

    @Then("Operator Team search results should be {string}")
    public void operatorTeamSearchResultsShouldBe(String result) {
        String term = context.getString(OperatorTeamSteps.SEARCH_TERM);
        String name = context.getString(OperatorTeamSteps.TEAM_NAME);
        switch (result) {
            case "the Operator Team listed" -> {
                String lower = term.toLowerCase();
                List<TeamRow> rows = page().waitForRows(r -> r.stream().anyMatch(t -> name.equals(t.name()))
                        && r.stream().allMatch(t -> t.name().toLowerCase().contains(lower)), 15);
                Assert.assertTrue(rows.stream().anyMatch(t -> name.equals(t.name())),
                        "Searching '" + term + "' did not list '" + name + "'. Listed: " + rows);
                for (TeamRow r : rows) {
                    Assert.assertTrue(r.name().toLowerCase().contains(lower),
                            "Searching '" + term + "' listed an Operator Team that does not match it: " + r);
                }
            }
            case "no Operator Teams listed" -> {
                List<TeamRow> rows = page().waitForRows(List::isEmpty, 10);
                Assert.assertEquals(rows, Collections.emptyList(), "Searching '" + term + "' listed Operator Teams");
            }
            default -> throw new IllegalArgumentException("Unknown Operator Team search result: " + result);
        }
    }
}
