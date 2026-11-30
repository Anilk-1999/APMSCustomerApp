package StepDefinitions.insights.machines;

import java.time.Duration;
import java.util.List;

import org.testng.Assert;

import hmi.HmiNode;
import hmi.HmiRunData;
import hooks.AppHooks;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pageObject.hmi.HmiRawMaterialPage;
import pageObject.hmi.HmiReasonPage;
import pageObject.hmi.HmiRejectionEntryPage;
import pageObject.hmi.HmiScrapEntryPage;
import pageObject.hmi.HmiStoppedPage;
import pageObject.hmi.HmiTeamAttendancePage;
import pageObject.hmi.HmiWaitingPage;
import pageObject.insights.machines.MachineInformationPage;
import pageObject.insights.machines.ProductionPlanCreatePage;
import pageObject.insights.machines.ProductionPlanViewPage;
import pageObject.insights.machines.ProductionPlanViewPage.HmiJobSheet;
import utilities.ElementUtils;

/**
 * The production journey after the first WAITING (user, 2026-11-12, one end-to-end scenario): manual scrap and
 * rejection, STOP with the tentative and the actual reason, Switch Job to a second job sheet, Machine Setup from
 * WAITING, the operator change and the run's second job sheet. The scrap / rejection entries, approvals, evidence,
 * notifications and the customer app checks reuse the steps of the setup flow.
 */
public class WaitingJourneySteps extends HmiFlowSteps {

    // made on first use: a step of this class that only uses the customer app (the journey's job sheet, its completion)
    // must not connect to the HMI - an HMI page connects on creation (user, 2026-11-17: the HMI was in use elsewhere)
    private HmiWaitingPage waitingPage;
    private HmiStoppedPage stoppedPage;

    private HmiWaitingPage waiting() {
        if (waitingPage == null) waitingPage = new HmiWaitingPage();
        return waitingPage;
    }

    private HmiStoppedPage stopped() {
        if (stoppedPage == null) stoppedPage = new HmiStoppedPage();
        return stoppedPage;
    }

    // ═══════════════════════════════════════════════════════
    //  THE RUN'S SECOND JOB SHEET
    // ═══════════════════════════════════════════════════════

    /**
     * The journey's one job sheet, created before the HMI part starts (user, 2026-11-17: one new job sheet for the whole
     * end-to-end flow, completed at its end): <job sheet> with two products - <product> for the setups, <second product>
     * for the Switch Job - and every Control Plan reminder on. <second job sheet> is the same job sheet.
     */
    /**
     * Resuming a journey that stopped part way (user, 2026-11-18: "continue from this screen itself"): the stopped run's
     * test data, as its [Data] lines printed it, read back from a key=value file.
     */
    @Given("the run's test data is read from {string}")
    public void theRunsTestDataIsReadFrom(String path) throws java.io.IOException {
        for (String line : java.nio.file.Files.readAllLines(java.nio.file.Paths.get(path), java.nio.charset.StandardCharsets.UTF_8)) {
            int eq = line.indexOf('=');
            if (line.isBlank() || line.startsWith("#") || eq < 1) continue;
            HmiRunData.put(line.substring(0, eq).trim(), line.substring(eq + 1).trim().replace("\\n", "\n"));
        }
        Assert.assertTrue(HmiRunData.has("job sheet") && HmiRunData.has("second product"), "The resumed run's data has no job sheet or second product: " + path);
    }

    @Given("a new job sheet with two products and every Control Plan reminder is created for {string} in the customer app")
    public void aNewJobSheetWithTwoProductsAndEveryControlPlanReminderIsCreated(String machineRaw) {
        createJobSheet(machineRaw, true);
    }

    /** The job sheet of the downtime scenarios: the machine's Control Plan has its checks off, so the plan lists none. */
    public void aNewJobSheetWithTwoProductsIsCreatedWithTheMachinesControlPlan(String machineRaw) {
        createJobSheet(machineRaw, false);
    }

    private void createJobSheet(String machineRaw, boolean everyCheckListed) {
        final String machine = HmiRunData.resolve(machineRaw);
        HmiRunData.put("machine", machine);
        new OperatorLoginSteps().theCustomerAppShowsTheInformationOf(machine);
        ProductionPlanViewPage.HmiJourneyJobSheet sheet = new ProductionPlanViewPage(AppHooks.getDriver())
                .createHmiJourneyJobSheet(new ProductionPlanCreatePage(AppHooks.getDriver()), newSerial(), everyCheckListed);
        System.out.println("[Data] the journey's job sheet " + sheet.number() + ": " + sheet.product() + " and " + sheet.secondProduct());
        HmiRunData.put("job sheet", sheet.number());
        HmiRunData.put("product", sheet.product());
        if (!sheet.serial().isEmpty()) HmiRunData.put("serial", sheet.serial());
        HmiRunData.put("second job sheet", sheet.number());
        HmiRunData.put("second product", sheet.secondProduct());
        if (!sheet.secondSerial().isEmpty()) HmiRunData.put("second serial", sheet.secondSerial());
    }

    // ═══════════════════════════════════════════════════════
    //  THE JOB SHEET COMPLETED IN THE CUSTOMER APP
    // ═══════════════════════════════════════════════════════

    private static final java.time.format.DateTimeFormatter CARD_TIME = java.time.format.DateTimeFormatter.ofPattern("dd MMM yy HH:mm", java.util.Locale.ENGLISH);
    /** The target the journey's job sheet gives each of its products (ProductionPlanViewPage.createHmiJourneyJobSheet). */
    private static final int TARGET_PER_PRODUCT = 1000;
    private static List<ProductionPlanViewPage.CompleteRecordProduct> completedProducts = List.of();

    @When("User opens the Complete Record of the job sheet {string} from its On Hold card in the customer app")
    public void userOpensTheCompleteRecordOfTheJobSheet(String jobSheetRaw) {
        final String jobSheet = HmiRunData.resolve(jobSheetRaw);
        showInformation();
        new ProductionPlanViewPage(AppHooks.getDriver()).openCompleteRecord(jobSheet);
    }

    @Then("the customer app Complete Record should show {string}, {string} and {string}")
    public void theCustomerAppCompleteRecordShouldShow(String numberRaw, String questionRaw, String instructionRaw) {
        List<String> expected = List.of("Complete Record", HmiRunData.resolve(numberRaw), HmiRunData.resolve(questionRaw), HmiRunData.resolve(instructionRaw));
        Assert.assertEquals(new ProductionPlanViewPage(AppHooks.getDriver()).completeRecordLines(), expected, "Customer app Complete Record: its title, plan number, question and instruction");
    }

    @Then("the Complete Record should list the products {string} and {string}, each with its Produced Count as its Approved Count")
    public void theCompleteRecordShouldListTheProducts(String firstRaw, String secondRaw) {
        final String first = HmiRunData.resolve(firstRaw);
        final String second = HmiRunData.resolve(secondRaw);
        completedProducts = new ProductionPlanViewPage(AppHooks.getDriver()).completeRecordProducts();
        Assert.assertEquals(new java.util.TreeSet<>(completedProducts.stream().map(ProductionPlanViewPage.CompleteRecordProduct::product).toList()),
                new java.util.TreeSet<>(List.of(first, second)), "Customer app Complete Record: the job sheet's products " + completedProducts);
        for (ProductionPlanViewPage.CompleteRecordProduct p : completedProducts) {
            Assert.assertTrue(p.produced().matches("\\d+"), "Customer app Complete Record: " + p.product() + "'s Produced Count reads \"" + p.produced() + "\"");
            Assert.assertEquals(p.approved(), p.produced(), "Customer app Complete Record: " + p.product() + "'s Approved Count (filled with its Produced Count)");
        }
    }

    @When("User enters a completion reason in the Complete Record")
    public void userEntersACompletionReasonInTheCompleteRecord() {
        String reason = "Completed by automation " + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("ddMMHHmmss"));
        HmiRunData.put("completion reason", reason);
        new ProductionPlanViewPage(AppHooks.getDriver()).typeCompletionReason(reason);
    }

    @When("User taps \"Yes, Proceed\" in the Complete Record")
    public void userTapsYesProceedInTheCompleteRecord() {
        new ProductionPlanViewPage(AppHooks.getDriver()).confirmComplete();
    }

    @Then("the customer app Production Plan should no longer list {string} as an open plan")
    public void theCustomerAppProductionPlanShouldNoLongerListAsAnOpenPlan(String jobSheetRaw) {
        final String jobSheet = HmiRunData.resolve(jobSheetRaw);
        showInformation();
        String status = new ProductionPlanViewPage(AppHooks.getDriver()).planStatus(jobSheet);
        Assert.assertEquals(status, "", "Customer app Production Plan: " + jobSheet + " should have left the open plans after its completion, but its card reads \"" + status + "\"");
    }

    /**
     * The Completed card: the plan, the machine, the approved share of the target (the Approved Counts confirmed in the
     * Complete Record over the job sheet's targets: 91 of 1000 read "9.1%", 2026-11-17), and its Job Start, Job End and
     * Job Duration (the end not before the start).
     */
    @Then("the customer app Completed list should show {string} for {string} with the approved share of its target, its Job Start, Job End and Job Duration")
    public void theCustomerAppCompletedListShouldShow(String jobSheetRaw, String machineRaw) {
        final String jobSheet = HmiRunData.resolve(jobSheetRaw);
        final String machine = HmiRunData.resolve(machineRaw);
        showInformation();
        ProductionPlanViewPage.CompletedCard card = new ProductionPlanViewPage(AppHooks.getDriver()).completedCard(jobSheet);
        Assert.assertNotNull(card, "Customer app Completed list: no card for " + jobSheet + " in its default range");
        Assert.assertEquals(card.machine(), machine, "Customer app Completed card of " + jobSheet + ": the machine");
        Assert.assertFalse(completedProducts.isEmpty(), "The Complete Record's products were not read before the Completed card check");
        long approved = completedProducts.stream().mapToLong(p -> Long.parseLong(p.approved())).sum();
        double expected = 100.0 * approved / (TARGET_PER_PRODUCT * completedProducts.size());
        java.util.regex.Matcher share = java.util.regex.Pattern.compile("(\\d+(?:\\.\\d+)?)%").matcher(card.share());
        Assert.assertTrue(share.matches(), "Customer app Completed card of " + jobSheet + ": the share reads \"" + card.share() + "\"");
        Assert.assertEquals(Double.parseDouble(share.group(1)), expected, 0.051, "Customer app Completed card of " + jobSheet + ": the approved share "
                + card.share() + " vs " + approved + " approved of " + (TARGET_PER_PRODUCT * completedProducts.size()));
        java.time.LocalDateTime start = java.time.LocalDateTime.parse(card.start(), CARD_TIME);
        java.time.LocalDateTime end = java.time.LocalDateTime.parse(card.end(), CARD_TIME);
        Assert.assertFalse(end.isBefore(start), "Customer app Completed card of " + jobSheet + ": Job End " + card.end() + " before Job Start " + card.start());
        Assert.assertTrue(card.duration().matches("(\\d+d\\s*)?(\\d+h\\s*)?(\\d+m\\s*)?(\\d+s)?") && !card.duration().isBlank(),
                "Customer app Completed card of " + jobSheet + ": the Job Duration reads \"" + card.duration() + "\"");
    }

    /**
     * The job sheet the Switch Job moves to: <second job sheet>, <second product>, <second serial>. A new one every run
     * (user, 2026-11-17: the journey completes its job sheets in the customer app at its end), created from the machine
     * view; the HMI lists it once its Refresh Job Sheet is tapped (done by the job sheet pick when needed).
     */
    @Given("the run's second job sheet is ready in the customer app")
    public void theRunsSecondJobSheetIsReadyInTheCustomerApp() {
        showInformation();
        HmiJobSheet sheet = new ProductionPlanViewPage(AppHooks.getDriver()).createSecondHmiJobSheet(new ProductionPlanCreatePage(AppHooks.getDriver()), newSerial());
        showInformation();
        System.out.println("[Data] the run's second job sheet " + sheet.number() + " created in the customer app");
        HmiRunData.put("second job sheet", sheet.number());
        HmiRunData.put("second product", sheet.product());
        if (!sheet.serial().isEmpty()) HmiRunData.put("second serial", sheet.serial());
    }

    /**
     * After the Switch Job the HMI works on the second job sheet: <job sheet>, <product> and <serial> name it from here
     * on, and the one left is <previous job sheet> / <previous product>.
     */
    @When("the run now works on the job sheet's second product")
    public void theRunNowWorksOnTheSecondJobSheet() {
        HmiRunData.put("previous job sheet", HmiRunData.get("job sheet"));
        HmiRunData.put("previous product", HmiRunData.get("product"));
        HmiRunData.put("job sheet", HmiRunData.get("second job sheet"));
        HmiRunData.put("product", HmiRunData.get("second product"));
        if (HmiRunData.has("second serial")) HmiRunData.put("serial", HmiRunData.get("second serial"));
    }

    // ═══════════════════════════════════════════════════════
    //  SWITCH JOB: THE NEW JOB SHEET'S RAW MATERIAL
    // ═══════════════════════════════════════════════════════

    /**
     * After the Switch Job's In-Process Quality Check the HMI asks for the new job sheet's raw material in its own popup;
     * the switch completes only with its Submit (run 21, 2026-11-13: the In-Process Quality Check evidence popup and its
     * Control Plan Log come after it).
     */
    @Then("the HMI Switch Job raw materials should be open with nothing loaded yet")
    public void theHmiSwitchJobRawMaterialsShouldBeOpenWithNothingLoadedYet() {
        HmiRawMaterialPage rm = HmiRawMaterialPage.forSwitchJob();
        Assert.assertTrue(rm.isOpen(15), "HMI: Switch Job's \"" + HmiRawMaterialPage.SWITCH_JOB_TITLE + "\" did not open after the In-Process Quality Check." + hmiSeen());
        Assert.assertEquals(rm.subtitle(), HmiRawMaterialPage.SWITCH_JOB_SUBTITLE, "HMI Switch Job raw materials: the line under the title");
        Assert.assertTrue(login().shows("Add New Raw Material"), "HMI Switch Job raw materials: no \"Add New Raw Material\"." + hmiSeen());
        Assert.assertEquals(rm.count("SELECTED"), -1, "HMI Switch Job raw materials: a SELECTED section before anything is picked." + hmiSeen());
        List<String> available = SetupToProductionSteps.availableOrNewSerial(rm);
        Assert.assertEquals(rm.count("AVAILABLE"), available.size(), "HMI Switch Job raw materials: the AVAILABLE count vs the cards " + available);
        Assert.assertEquals(rm.loadedLine(), "No materials loaded yet", "HMI Switch Job raw materials: the line left of its button");
        HmiNode button = rm.switchJobButton();
        Assert.assertEquals(button.text(), HmiRawMaterialPage.SWITCH_JOB_NOTHING_PICKED, "HMI Switch Job raw materials: its button before a serial is picked");
        Assert.assertFalse(button.enabled(), "HMI Switch Job raw materials: \"" + button.text() + "\" should be disabled before a serial is picked." + hmiSeen());
    }

    @Then("the HMI Switch Job raw materials should show {string} selected and {string}")
    public void theHmiSwitchJobRawMaterialsShouldShowSelectedAnd(String rawMaterialRaw, String loadedRaw) {
        final String rawMaterial = HmiRunData.resolve(rawMaterialRaw);
        final String loaded = HmiRunData.resolve(loadedRaw);
        HmiRawMaterialPage rm = HmiRawMaterialPage.forSwitchJob();
        Assert.assertEquals(rm.selected(), List.of(rawMaterial), "HMI Switch Job raw materials: SELECTED cards");
        Assert.assertEquals(rm.count("SELECTED"), 1, "HMI Switch Job raw materials: the SELECTED count");
        Assert.assertEquals(rm.loadedLine(), loaded, "HMI Switch Job raw materials: the line left of its button");
        Assert.assertEquals(rm.switchJobButton().text(), "Submit", "HMI Switch Job raw materials: its button once a serial is picked");
        Assert.assertTrue(login().steadyEnabledState("Submit", true), "HMI Switch Job raw materials: Submit should be enabled once a serial is picked." + hmiSeen());
    }

    // ═══════════════════════════════════════════════════════
    //  WAITING
    // ═══════════════════════════════════════════════════════

    @When("User taps {string} at the top of the HMI WAITING")
    public void userTapsAtTheTopOfTheHmiWaiting(String buttonRaw) {
        waiting().tapTopButton(HmiRunData.resolve(buttonRaw));
    }

    @When("User taps STOP on the HMI WAITING")
    public void userTapsStopOnTheHmiWaiting() {
        waiting().tapStop();
    }

    @When("User confirms STOP on the HMI")
    public void userConfirmsStopOnTheHmi() {
        waiting().confirmStop();
    }

    @When("User confirms Switch Job on the HMI")
    public void userConfirmsSwitchJobOnTheHmi() {
        waiting().confirmSwitchJob();
    }

    @Then("the HMI WAITING should show the operator {string} in its top bar")
    public void theHmiWaitingShouldShowTheOperatorInItsTopBar(String operatorRaw) {
        final String operator = HmiRunData.resolve(operatorRaw);
        Assert.assertTrue(login().waitUntilShown(operator, 15) && waiting().showsOperator(operator), "HMI WAITING top bar: no operator " + operator + "." + hmiSeen());
    }

    // ═══════════════════════════════════════════════════════
    //  STOPPED: TENTATIVE AND ACTUAL REASON
    // ═══════════════════════════════════════════════════════

    /**
     * "Machine stopped — tentative reason": its reason cards, the search field, the refresh button and "GO TO MACHINE
     * SETUP". The line under the title is not in the HMI's accessibility tree (run 10, 2026-11-12), so it is not read.
     */
    @Then("the HMI tentative stop reasons should be open")
    public void theHmiTentativeStopReasonsShouldBeOpen() {
        HmiReasonPage reasons = stopped().tentativeReasons();
        Assert.assertTrue(reasons.isOpen(15), "HMI: no \"" + HmiStoppedPage.TENTATIVE + "\" with reason cards." + hmiSeen());
        Assert.assertTrue(login().shows(HmiStoppedPage.GO_TO_MACHINE_SETUP), "HMI tentative stop reasons: no \"" + HmiStoppedPage.GO_TO_MACHINE_SETUP + "\"." + hmiSeen());
        Assert.assertTrue(reasons.hasSearchField(), "HMI tentative stop reasons: no search field." + hmiSeen());
        Assert.assertTrue(reasons.hasRefresh(), "HMI tentative stop reasons: no refresh button (\"Refresh Reasons\")." + hmiSeen());
    }

    /** The first reason the HMI lists becomes <stop reason> (the machine's stop reasons are found at run time). */
    @When("User picks the first tentative stop reason on the HMI")
    public void userPicksTheFirstTentativeStopReasonOnTheHmi() {
        HmiReasonPage reasons = stopped().tentativeReasons();
        List<String> listed = reasons.reasons();
        Assert.assertFalse(listed.isEmpty(), "HMI tentative stop reasons: no reason listed." + hmiSeen());
        HmiRunData.put("stop reason", listed.get(0));
        reasons.pick(listed.get(0));
        Assert.assertTrue(reasons.isClosed(15), "HMI: the tentative stop reasons stayed open after picking " + listed.get(0) + "." + hmiSeen());
    }

    /**
     * A named reason becomes <stop reason> (user, 2026-11-17: "use the Band feed reason for tentative and actual reason
     * entry" - the first reason the HMI lists, Air Compressor, asks for a reason image from the customer app, whose
     * upload is covered later).
     */
    @When("User picks the tentative stop reason {string} on the HMI")
    public void userPicksTheTentativeStopReasonOnTheHmi(String reasonRaw) {
        final String reason = HmiRunData.resolve(reasonRaw);
        HmiReasonPage reasons = stopped().tentativeReasons();
        List<String> listed = reasons.reasons();
        Assert.assertTrue(listed.contains(reason), "HMI tentative stop reasons: \"" + reason + "\" is not listed; the HMI lists " + listed + "." + hmiSeen());
        HmiRunData.put("stop reason", reason);
        reasons.pick(reason);
        Assert.assertTrue(reasons.isClosed(15), "HMI: the tentative stop reasons stayed open after picking " + reason + "." + hmiSeen());
    }

    @Then("the HMI STOPPED bar should show the tentative reason {string}")
    public void theHmiStoppedBarShouldShowTheTentativeReason(String reasonRaw) {
        final String reason = HmiRunData.resolve(reasonRaw);
        Assert.assertTrue(login().waitUntilShown(HmiStoppedPage.UPDATE_ACTUAL, 15), "HMI STOPPED: no \"" + HmiStoppedPage.UPDATE_ACTUAL + "\"." + hmiSeen());
        List<String> bar = stopped().bottomBar();
        for (String part : List.of(reason, "Tentative Reason", "Change", HmiStoppedPage.UPDATE_ACTUAL)) {
            Assert.assertTrue(bar.contains(part), "HMI STOPPED bottom bar: expected \"" + part + "\", it reads " + bar);
        }
        Assert.assertTrue(stopped().stopTimer().matches("\\d+:\\d{2}"), "HMI STOPPED: no stop timer left of the buttons." + hmiSeen());
    }

    /**
     * The status card with its reason line ("Tentative Reason : Air Compressor"): the card shows "N/A" until the HMI's
     * reason reaches the server, so it is refreshed until both show, within the app's wait.
     */
    @Then("the customer app machine status should change to {string} with the reason {string} {string}")
    public void theCustomerAppMachineStatusShouldChangeToWithTheReason(String statusRaw, String labelRaw, String reasonRaw) {
        final String status = HmiRunData.resolve(statusRaw);
        final String label = HmiRunData.resolve(labelRaw);
        final String reason = HmiRunData.resolve(reasonRaw);
        showInformation();
        MachineInformationPage.StatusCard[] last = {null};
        MachineInformationPage.StatusCard card = ElementUtils.waitFor("the status " + status + " with " + label + " " + reason, Duration.ofSeconds(APP_WAIT_SECS),
                Duration.ofSeconds(1), () -> {
                    last[0] = info().statusCard();
                    if (last[0].status().equals(status) && last[0].reasonLabel().equals(label) && last[0].reason().equals(reason)) return last[0];
                    info().refresh();
                    return null;
                });
        Assert.assertNotNull(card, "Customer app machine view: expected the status " + status + " with \"" + label + " Reason : " + reason + "\" within "
                + APP_WAIT_SECS + " s, the card reads " + last[0]);
    }

    /**
     * "Confirm the actual stop reason" with the machine's reasons (the tentative one among them), the search field and the
     * refresh button. Its line "Tentative: <reason>. ..." is, like the tentative screen's, not in the HMI's tree.
     */
    @Then("the HMI actual stop reasons should be open for the tentative reason {string}")
    public void theHmiActualStopReasonsShouldBeOpenForTheTentativeReason(String reasonRaw) {
        final String reason = HmiRunData.resolve(reasonRaw);
        HmiReasonPage reasons = stopped().actualReasons();
        Assert.assertTrue(reasons.isOpen(15), "HMI: no \"" + HmiStoppedPage.ACTUAL + "\" with reason cards." + hmiSeen());
        Assert.assertTrue(reasons.reasons().contains(reason), "HMI actual stop reasons: expected the tentative reason " + reason + " among " + reasons.reasons());
        Assert.assertTrue(reasons.hasSearchField(), "HMI actual stop reasons: no search field." + hmiSeen());
        Assert.assertTrue(reasons.hasRefresh(), "HMI actual stop reasons: no refresh button (\"Refresh Reasons\")." + hmiSeen());
    }

    @When("User picks the actual stop reason {string} on the HMI")
    public void userPicksTheActualStopReasonOnTheHmi(String reasonRaw) {
        final String reason = HmiRunData.resolve(reasonRaw);
        HmiReasonPage reasons = stopped().actualReasons();
        reasons.pick(reason);
        Assert.assertTrue(reasons.isClosed(15), "HMI: the actual stop reasons stayed open after picking " + reason + "." + hmiSeen());
    }

    // ═══════════════════════════════════════════════════════
    //  SCRAP AND REJECTION ENTRIES WHOSE TEXTS THE SCREENSHOTS DID NOT SHOW
    // ═══════════════════════════════════════════════════════

    /**
     * A rejection entry whose event line the screenshots did not show (the manual Rejection button, the operator
     * change): open for the product with nothing entered; its event and mark are printed for the report.
     */
    @Then("the HMI rejection entry should be open for {string} with nothing entered")
    public void theHmiRejectionEntryShouldBeOpenForWithNothingEntered(String productRaw) {
        final String product = HmiRunData.resolve(productRaw);
        HmiRejectionEntryPage rejection = new HmiRejectionEntryPage();
        Assert.assertTrue(rejection.isOpen(15), "HMI: the rejection entry did not open." + hmiSeen());
        List<String> titleRow = rejection.titleRow();
        Assert.assertTrue(!titleRow.isEmpty() && titleRow.get(0).equals(product), "HMI rejection entry: the labels right of its title should start with " + product + ", they read " + titleRow);
        // the cards come one by one as their pictures load
        List<String> reasons = rejection.reasonsOnceAllShown(10);
        Assert.assertFalse(reasons.isEmpty(), "HMI rejection entry lists no reason within 10 s." + hmiSeen());
        for (String r : reasons) Assert.assertEquals(rejection.value(r), "Tap to enter", "HMI rejection entry: " + r + " before anything is entered");
        Assert.assertEquals(rejection.totals(), List.of("0 pcs rejected", "0 of " + reasons.size() + " reasons"), "HMI rejection entry: the totals");
        System.out.println("[HMI] rejection entry: event \"" + rejection.event() + "\", labels " + titleRow);
    }

    /** The event the open rejection entry was asked for ("EVENT · Asked because of: <event>"), kept as <name>. */
    @When("User notes the HMI rejection entry's event as {string}")
    public void userNotesTheHmiRejectionEntrysEventAs(String name) {
        String event = new HmiRejectionEntryPage().event();
        Assert.assertFalse(event.isEmpty(), "HMI rejection entry: no \"Asked because of\" line." + hmiSeen());
        HmiRunData.put(name, event);
    }

    /** The scrap entry's button, whatever it reads ("Next", "Continue" or "Submit Scrap"); it must be enabled. */
    @When("User submits the HMI scrap entry")
    public void userSubmitsTheHmiScrapEntry() {
        HmiScrapEntryPage scrap = new HmiScrapEntryPage();
        Assert.assertTrue(scrap.buttonEnabled(), "HMI scrap entry: \"" + scrap.button() + "\" should be enabled once a scrap is entered");
        System.out.println("[HMI] scrap entry button: \"" + scrap.button() + "\"");
        scrap.tapButton();
    }

    // ═══════════════════════════════════════════════════════
    //  OPERATOR CHANGE ON WAITING
    // ═══════════════════════════════════════════════════════

    /** User, 2026-11-12: the operator's profile (top bar, right) offers Change Team; the team list follows. */
    @When("User opens the operator profile of {string} on the HMI WAITING")
    public void userOpensTheOperatorProfileOfOnTheHmiWaiting(String operatorRaw) {
        waiting().openOperatorProfile(HmiRunData.resolve(operatorRaw));
    }

    /**
     * Change Team's cards carry the team's code and its lead, not its name (see HmiWaitingPage.changeTeamCards): the card
     * is found by the lead the run read for this team on TEAM LOGIN, exactly one card must have it, and its code is kept
     * as <other team code>.
     */
    @When("User picks the team {string} led by {string} to change to on the HMI")
    public void userPicksTheTeamLedByToChangeToOnTheHmi(String teamRaw, String leadRaw) {
        final String team = HmiRunData.resolve(teamRaw);
        final String lead = HmiRunData.resolve(leadRaw);
        List<HmiNode> cards = waiting().changeTeamCards(10);
        Assert.assertFalse(cards.isEmpty(), "HMI Change Team: no team card under \"" + HmiWaitingPage.CHANGE_TEAM_QUESTION + "\" within 10 s." + hmiSeen());
        List<HmiNode> led = cards.stream().filter(c -> c.description().equals(lead)).toList();
        Assert.assertEquals(led.size(), 1, "HMI Change Team: the cards led by " + lead + " (the lead of " + team + "); the cards shown, code / lead: "
                + cards.stream().map(c -> c.text() + " / " + c.description()).toList());
        HmiRunData.put("other team code", led.get(0).text());
        waiting().pickChangeTeamCard(led.get(0));
    }

    @When("User confirms the HMI Team Attendance")
    public void userConfirmsTheHmiTeamAttendance() {
        HmiTeamAttendancePage attendance = new HmiTeamAttendancePage();
        System.out.println("[HMI] Team Attendance confirmed with \"" + attendance.confirmButton() + "\" (" + attendance.counter() + ")");
        // confirm() waits for the popup to close and fails when it stays open
        attendance.confirm();
    }
}
