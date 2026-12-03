package StepDefinitions.configurations.units;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.After;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.units.UnitMachineSortPage;
import pageObject.configurations.units.UnitPage;
import pageObject.configurations.users.UserCreatePage;
import pageObject.insights.InsightsNavigationPage;
import utilities.ScenarioContext;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class UnitMachineSortSteps {

    private static final Path ORIGINAL_ORDER = Paths.get("target", "machine-sort-original.txt");
    private static final String NOTED  = "MACHINE_SORT_NOTED";
    private static final String NEW    = "MACHINE_SORT_NEW";
    private static final String BANNER = "MACHINE_SORT_BANNER";

    private AndroidDriver   driver;
    private final ScenarioContext context;
    private UnitMachineSortPage page;

    @SuppressWarnings("unused")
    public UnitMachineSortSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private UnitMachineSortPage page() {
        if (page == null) page = new UnitMachineSortPage(driver);
        return page;
    }

    // ═══════════════════════════════════════════════════════
    //  MACHINE SORT
    // ═══════════════════════════════════════════════════════

    @Then("Machine Sort should be displayed")
    public void machineSortShouldBeDisplayed() {
        Assert.assertTrue(page().isDisplayed(), "Machine Sort is not displayed");
    }

    @And("the Machine Sort header count should equal the number of machines listed")
    public void theMachineSortHeaderCountShouldEqualTheMachinesListed() {
        List<String> order = page().order();
        Assert.assertFalse(order.isEmpty(), "Machine Sort lists no machine");
        Assert.assertEquals(page().headerCount(), order.size(), "Machine Sort header count against the machines listed " + order);
    }

    @When("User notes the Machine Sort order")
    public void userNotesTheMachineSortOrder() {
        List<String> order = page().order();
        Assert.assertTrue(order.size() >= 2, "Machine Sort lists " + order.size() + " machine(s); an order needs two");
        context.set(NOTED, order);
    }

    @When("User moves the second machine above the first in Machine Sort")
    public void userMovesTheSecondMachineAboveTheFirst() {
        List<String> noted = noted();
        if (!Files.exists(ORIGINAL_ORDER)) {
            try {
                Files.createDirectories(ORIGINAL_ORDER.getParent());
                Files.writeString(ORIGINAL_ORDER, String.join(",", noted));
            } catch (IOException e) {
                throw new UncheckedIOException("The Machine Sort order could not be saved for the restore", e);
            }
        }
        page().moveSecondAboveFirst();
        List<String> expected = new ArrayList<>(noted);
        expected.set(0, noted.get(1));
        expected.set(1, noted.get(0));
        context.set(NEW, expected);
    }

    @Then("Machine Sort should show the first two machines swapped")
    public void machineSortShouldShowTheFirstTwoMachinesSwapped() {
        Assert.assertEquals(page().order(), newOrder(), "Machine Sort order after moving the second machine above the first");
    }

    @Then("^Machine Sort should (offer|not offer) Submit$")
    public void machineSortShouldOfferSubmit(String offer) {
        Assert.assertEquals(page().isSubmitShown(), offer.equals("offer"), "Machine Sort shows its Submit button");
    }

    @When("User submits the Machine Sort")
    public void userSubmitsTheMachineSort() {
        context.set(BANNER, page().submit());
    }

    @Then("the Machine Sort should be saved with the message {string}")
    public void theMachineSortShouldBeSavedWithTheMessage(String message) {
        String banner = context.getString(BANNER);
        Assert.assertNotNull(banner, "Machine Sort was not submitted in this scenario");
        Assert.assertTrue(UserCreatePage.labelHasLine(banner, "Success") && UserCreatePage.labelHasLine(banner, message),
                "The banner after the Machine Sort Submit reads \"" + banner.replace("\n", " / ") + "\", expected Success / " + message);
    }

    @When("User reopens the Machine Sort of the noted unit")
    public void userReopensTheMachineSortOfTheNotedUnit() {
        UnitPage list = new UnitPage(driver);
        if (page().isDisplayedNow()) {
            page().tapBack();
            Assert.assertFalse(page().isExitAlertShown(), "Leaving Machine Sort after the Submit asked the Confirmation Alert");
        }
        Assert.assertTrue(list.isListScreenDisplayed(), "The Units list did not show after leaving Machine Sort");
        list.longPressRow(UnitListSteps.noted(context).id());
        list.openActionMenuOption("Machine Sort");
        Assert.assertTrue(page().isDisplayed(), "Machine Sort did not open again");
    }

    @Then("Machine Sort should show the new order")
    public void machineSortShouldShowTheNewOrder() {
        Assert.assertEquals(page().order(), newOrder(), "Machine Sort order after it was saved");
    }

    @Then("Machine Sort should show the noted order")
    public void machineSortShouldShowTheNotedOrder() {
        Assert.assertEquals(page().order(), noted(), "Machine Sort order");
    }

    @When("User taps the back arrow of Machine Sort")
    public void userTapsTheBackArrowOfMachineSort() {
        page().tapBack();
    }

    @Then("Machine Sort should close without a Confirmation Alert")
    public void machineSortShouldCloseWithoutAConfirmationAlert() {
        Assert.assertFalse(page().isExitAlertShown(), "Machine Sort asked the Confirmation Alert though nothing was moved");
        Assert.assertTrue(page().isClosed(), "Machine Sort stayed open after its back arrow");
    }

    @Then("the Confirmation Alert should be shown for Machine Sort")
    public void theConfirmationAlertShouldBeShownForMachineSort() {
        Assert.assertTrue(page().isExitAlertShown(), "No Confirmation Alert after leaving Machine Sort with a machine moved");
    }

    @When("User answers {string} on the Confirmation Alert of Machine Sort")
    public void userAnswersOnTheConfirmationAlertOfMachineSort(String answer) {
        page().answerExitAlert(answer.equals("Yes, Exit"));
    }

    // ═══════════════════════════════════════════════════════
    //  THE MACHINES SCREEN
    // ═══════════════════════════════════════════════════════

    @When("User opens the Machines screen from Insights")
    public void userOpensTheMachinesScreenFromInsights() {
        InsightsNavigationPage insights = new InsightsNavigationPage(driver);
        insights.clickInsightsTile("Machines");
        Assert.assertTrue(insights.isMachinesTabShown("All"), "The Machines screen did not open on its All tab");
    }

    @Then("^the All tab of the Machines screen should list every machine in the (noted|new) Machine Sort order$")
    public void theAllTabShouldListEveryMachineInTheOrder(String which) {
        InsightsNavigationPage insights = new InsightsNavigationPage(driver);
        insights.openMachinesTab("machinePage_tab_all");
        Assert.assertEquals(insights.machineCodesOnOpenTab(), which.equals("new") ? newOrder() : noted(), "Machines screen, All tab, against the Machine Sort order");
    }

    // ═══════════════════════════════════════════════════════
    //  PUTTING THE ORDER BACK
    // ═══════════════════════════════════════════════════════

    @After(value = "@machinesort", order = 5000)
    public void putTheMachineSortBack() throws IOException {
        driver = AppHooks.getDriver();
        page = null;
        if (!Files.exists(ORIGINAL_ORDER)) return;
        List<String> original = Arrays.asList(Files.readString(ORIGINAL_ORDER).trim().split(","));
        UnitPage list = new UnitPage(driver);
        list.backOutToAccountPreferences();
        new UserCreatePage(driver).clickOnSectionHeader("Configurations");
        new UserCreatePage(driver).clickOnFeature("Units");
        Assert.assertTrue(list.isListScreenDisplayed(), "Restore: the Units list did not open");
        list.longPressRow(list.waitForRows(r -> !r.isEmpty(), 10).get(0).id());
        list.openActionMenuOption("Machine Sort");
        List<String> now = page().order();
        if (!now.equals(original)) {
            List<String> swapped = new ArrayList<>(now);
            swapped.set(0, now.get(1));
            swapped.set(1, now.get(0));
            Assert.assertEquals(swapped, original, "Restore: Machine Sort reads " + now + ", which is not the original " + original
                    + " with its first two machines swapped, so it cannot be put back by one move");
            page().moveSecondAboveFirst();
            Assert.assertEquals(page().order(), original, "Restore: Machine Sort order after moving the first two back");
            String banner = page().submit();
            Assert.assertTrue(UserCreatePage.labelHasLine(banner, "Success"), "Restore: Machine Sort answered \"" + banner + "\"");
            page().tapBack();
            list.longPressRow(list.waitForRows(r -> !r.isEmpty(), 10).get(0).id());
            list.openActionMenuOption("Machine Sort");
            Assert.assertEquals(page().order(), original, "Restore: Machine Sort order read back after the restore");
        }
        page().tapBack();
        if (page().isExitAlertShown()) page().answerExitAlert(true);
        Files.delete(ORIGINAL_ORDER);
        System.out.println("[MachineSort] the original order is in place: " + original);
    }

    @SuppressWarnings("unchecked")
    private List<String> noted() {
        Object order = context.get(NOTED);
        Assert.assertNotNull(order, "The Machine Sort order was not noted in this scenario");
        return (List<String>) order;
    }

    @SuppressWarnings("unchecked")
    private List<String> newOrder() {
        Object order = context.get(NEW);
        Assert.assertNotNull(order, "No machine was moved in this scenario");
        return (List<String>) order;
    }
}
