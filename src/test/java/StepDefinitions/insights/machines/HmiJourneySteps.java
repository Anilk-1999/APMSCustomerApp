package StepDefinitions.insights.machines;

import java.util.List;
import java.util.Map;

import org.testng.Assert;

import hmi.HmiRunData;
import hmi.HmiTestData;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/**
 * Business-level steps of the HMI journey: each is a sequence the journey repeats (a QR approval, a scrap or rejection
 * entry, a product setup start, a Scrap/Rejection card with its details), made of the existing steps so every action
 * and every check of the sequence still runs. Picocontainer hands in the scenario's own step instances, so the state
 * those steps keep (the approval code, the extra scrap the HMI ticked, the last new card) is shared.
 */
public class HmiJourneySteps {

    private final HmiSetupSteps hmiSetup;
    private final OperatorLoginSteps operatorLogin;
    private final ProductSetupSteps productSetup;
    private final SetupToProductionSteps setupToProduction;
    private final WaitingJourneySteps waiting;

    public HmiJourneySteps(HmiSetupSteps hmiSetup, OperatorLoginSteps operatorLogin, ProductSetupSteps productSetup,
                           SetupToProductionSteps setupToProduction, WaitingJourneySteps waiting) {
        this.hmiSetup = hmiSetup;
        this.operatorLogin = operatorLogin;
        this.productSetup = productSetup;
        this.setupToProduction = setupToProduction;
        this.waiting = waiting;
    }

    /** The run settings (hmi.HmiTestData: -D, the local file, the committed defaults) as the feature's placeholders. */
    @Given("the settings of the HMI, its machine and its PLC are loaded")
    public void theSettingsOfTheHmiItsMachineAndItsPlcAreLoaded() {
        for (Map.Entry<String, String> setting : HmiTestData.placeholders().entrySet()) {
            HmiRunData.put(setting.getKey(), setting.getValue());
        }
    }

    @Then("the HMI should show these texts:")
    public void theHmiShouldShowTheseTexts(DataTable texts) {
        for (String text : texts.asList()) {
            hmiSetup.theHmiShouldShow(text);
        }
    }

    /** The approval panel open on the HMI: approver picked, its QR read with the customer app, the code typed, Approve. */
    @When("User approves it as {string} with the code the customer app reads off the HMI's QR")
    public void userApprovesItWithTheCodeTheCustomerAppReadsOffTheHmisQr(String approver) {
        productSetup.userSelectsTheApproverOnTheHmi(approver);
        productSetup.userScansTheHmiApprovalQrWithTheCustomerApp();
        productSetup.userTypesTheApprovalCodeFromTheCustomerAppOnTheHmi();
        hmiSetup.userTapsOnTheHmi("Approve");
        productSetup.theHmiApprovalPanelShouldBeClosed();
    }

    /** Setup type, job sheet and product picked, the start popup counting down, Confirm: the HMI in SETUP. */
    @When("User starts the {string} setup of {string} from the job sheet {string} on the HMI")
    public void userStartsTheSetupOfFromTheJobSheetOnTheHmi(String setupType, String product, String jobSheet) {
        productSetup.userPicksTheSetupTypeOnTheHmi(setupType);
        hmiSetup.userTapsOnTheHmi("Continue");
        productSetup.userPicksTheJobSheetOnTheHmi(jobSheet);
        productSetup.userPicksTheProductOnTheHmi(product);
        hmiSetup.userTapsOnTheHmi("Continue");
        productSetup.theHmiStartPopupShouldBeCountingDown();
        hmiSetup.userTapsOnTheHmi("Confirm");
        operatorLogin.theHmiStatusShouldChangeTo("SETUP");
    }

    /** A random quantity for the first scrap, read back ("1 of N entered"), then the named button - checked first. */
    @When("User enters a random scrap quantity on the HMI and taps {string}")
    public void userEntersARandomScrapQuantityOnTheHmiAndTaps(String button) {
        enterScrap();
        setupToProduction.theHmiScrapEntryButtonShouldRead(button);
        hmiSetup.userTapsOnTheHmi(button);
    }

    /** As above, submitted with the entry's own submit button (its label depends on the event). */
    @When("User enters a random scrap quantity on the HMI and submits it")
    public void userEntersARandomScrapQuantityOnTheHmiAndSubmitsIt() {
        enterScrap();
        waiting.userSubmitsTheHmiScrapEntry();
    }

    private void enterScrap() {
        setupToProduction.userEntersARandomQuantityForTheFirstScrapOnTheHmi();
        setupToProduction.theHmiScrapEntryShouldShowForWith1Entered("<scrap qty>", "<scrap>");
    }

    /** A random number of pieces for the first reason, read back with its total, then Submit Rejection. */
    @When("User enters a random rejection on the HMI and submits it")
    public void userEntersARandomRejectionOnTheHmiAndSubmitsIt() {
        setupToProduction.userEntersARandomNumberOfPiecesForTheFirstRejectionReasonOnTheHmi();
        setupToProduction.theHmiRejectionEntryShouldShowForAndTotal("<rejected pcs>", "<rejection reason>", "<rejected pcs> pcs rejected");
        hmiSetup.userTapsOnTheHmi("Submit Rejection");
    }

    /**
     * The new Scrap or Rejection card ("#job sheet | quantity | product | operator | event", its time matched) and its
     * Details popup: the same event, job sheet, product and operator, the team, the scrap or reason and the quantity.
     */
    @Then("the customer app should show a new {string} card {string} for {string} of the team {string}")
    public void theCustomerAppShouldShowANewCardForOfTheTeam(String kind, String cardRaw, String entryRaw, String teamRaw) {
        String card = HmiRunData.resolve(cardRaw);
        List<String> parts = List.of(card.split(" \\| "));
        Assert.assertEquals(parts.size(), 5, "Test setup problem: the card needs five parts (job sheet | quantity | product | operator | event): " + card);
        setupToProduction.aNewCardOfTheMachineShouldReadInTheCustomerApp(kind, card + " | <time>");
        setupToProduction.theNewCardsDetailsShouldShow(kind, parts.get(1), entryRaw, parts.get(4), parts.get(3), teamRaw,
                parts.get(0).replaceFirst("^#", ""), parts.get(2));
    }
}
