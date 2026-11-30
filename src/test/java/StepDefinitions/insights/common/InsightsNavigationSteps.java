package StepDefinitions.insights.common;

import hooks.AppHooks;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.insights.InsightsNavigationPage;

/**
 * Step Definitions — Insights navigation shared by the Insights modules: Account Preferences tiles, the dashboard tabs,
 * the Machines list and a machine's information screen.
 */
public class InsightsNavigationSteps {

    private InsightsNavigationPage navigation;

    @SuppressWarnings("unused")
    public InsightsNavigationSteps(AppHooks hooks) { }

    private InsightsNavigationPage page() {
        if (navigation == null || !navigation.isOn(AppHooks.getDriver())) navigation = new InsightsNavigationPage(AppHooks.getDriver());
        return navigation;
    }

    // ═══════════════════════════════════════════════════════
    //  ACCOUNT PREFERENCES AND DASHBOARD
    // ═══════════════════════════════════════════════════════

    @io.cucumber.java.en.Given("the machine view of {string} is open")
    public void theMachineViewOfIsOpen(String machine) {
        page().openMachineView(machine);
        Assert.assertEquals(page().machineViewTitle(), machine, "Machine view opened from Account Preferences > Insights > Machines > the machine's card: machine name in the title at the top (blank when the machine view did not show within 20 s)");
    }

    @And("User clicks on the {string} Insights tile")
    public void userClicksOnTheInsightsTile(String label) {
        page().clickInsightsTile(label);
    }

    @Then("the {string} Insights tile should be visible")
    public void theInsightsTileShouldBeVisible(String label) {
        Assert.assertTrue(page().isInsightsTileVisible(label), "Account Preferences should show the \"" + label + "\" tile under Insights, but it did not appear within 10 s");
    }

    @When("User clicks on the {string} dashboard tab")
    public void userClicksOnTheDashboardTab(String tab) {
        page().clickDashboardTab(tab);
    }

    // ═══════════════════════════════════════════════════════
    //  MACHINES LIST AND MACHINE VIEW
    // ═══════════════════════════════════════════════════════

    @Then("the machines list should show the {string} tab")
    public void theMachinesListShouldShowTheTab(String tab) {
        if (!page().isMachinesTabShown(tab)) Assert.fail("The Machines list should show its \"" + tab + "\" tab with machine cards, but the tab or its machine cards did not appear. On screen instead: " + page().visibleMessages());
    }

    @When("User opens the machine card of {string}")
    public void userOpensTheMachineCardOf(String machine) {
        page().openMachineCard(machine);
    }

    @Then("the machine view of {string} should be displayed")
    public void theMachineViewOfShouldBeDisplayed(String machine) {
        // "<machine>" is the run's machine (hmi.HmiRunData); a plain name is used as written
        Assert.assertEquals(page().machineViewTitle(), hmi.HmiRunData.resolve(machine), "Machine view: machine name in the title at the top (blank when the machine view did not show within 20 s)");
    }

    @When("User clicks the machine view back arrow")
    public void userClicksTheMachineViewBackArrow() {
        page().clickMachineViewBack();
    }
}
