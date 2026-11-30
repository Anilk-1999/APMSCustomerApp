package StepDefinitions.insights.machines;

import org.testng.Assert;

import hmi.HmiRunData;
import hooks.AppHooks;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pageObject.hmi.HmiLoginPage;
import pageObject.hmi.HmiRejectionEntryPage;
import pageObject.hmi.HmiScrapEntryPage;
import pageObject.insights.machines.ProductionPlanViewPage;

import java.util.List;

/**
 * Steps the HMI end-to-end scenarios under each Control Plan set-up need besides the journey's own
 * (HmiEndToEndScenarios.feature, docs/HMI_END_TO_END_CONTROL_PLAN_VARIANTS.md): one job sheet carried from scenario to
 * scenario (Control Plan event changes reach existing job sheets, user 2026-11-18), the HMI's own data sync from TEAM
 * LOGIN after a Control Plan change, and the Skip an optional scrap or rejection entry offers.
 */
public class HmiVariantSteps extends HmiFlowSteps {

    private final WaitingJourneySteps waiting;
    private final ProductSetupSteps productSetup;
    private String syncTitle;

    public HmiVariantSteps(WaitingJourneySteps waiting, ProductSetupSteps productSetup) {
        this.waiting = waiting;
        this.productSetup = productSetup;
    }

    /**
     * The machine's manual health reminder comes on its own clock: once missed, the HMI shows "Manual health update for
     * <name> was not received - the machine cannot run ..." and refuses actions (2026-11-19: STOP did nothing). The value
     * it asks for is sent from the customer app's Upcoming Manual Health; when it asks for none, nothing is done.
     */
    @When("User sends the manual health value the HMI asks for from the customer app")
    public void userSendsTheManualHealthValueTheHmiAsksFor() {
        String due = login().manualHealthDue();
        System.out.println("[HMI] manual health asked for: " + (due.isEmpty() ? "none" : due));
        productSetup.keepManualHealthUpToDate();
        Assert.assertTrue(login().manualHealthDue().isEmpty() || login().waitUntilGone("was not received", 30),
                "HMI: still asks for the manual health value of " + login().manualHealthDue() + " after it was sent from the customer app." + hmiSeen());
    }

    // ═══════════════════════════════════════════════════════
    //  ONE JOB SHEET FOR THE SCENARIOS
    // ═══════════════════════════════════════════════════════

    private static final String SHEET = "scenarios job sheet";

    /**
     * The job sheet a scenario before this one left open (On Hold after its Exit Production, or In-progress), with its
     * first product and serial again as <product> and <serial> and its other one as <second product>; a new job sheet
     * with two products and every reminder when there is none (the first scenario of a run, or the last one completed it).
     */
    @Given("the job sheet a previous scenario left open is used, or a new one with two products is created for {string}")
    public void theJobSheetWithTwoProductsIsUsedElseANewOneIsCreated(String machineRaw) {
        // a scenario of an earlier run (one scenario per run while they are made green) left it in the run data file
        if (!HmiRunData.has(SHEET) && java.nio.file.Files.exists(hooks.HmiHooks.RUN_DATA)) {
            try {
                for (String line : java.nio.file.Files.readAllLines(hooks.HmiHooks.RUN_DATA, java.nio.charset.StandardCharsets.UTF_8)) {
                    int eq = line.indexOf('=');
                    if (eq > 0 && line.startsWith(SHEET)) HmiRunData.put(line.substring(0, eq).trim(), line.substring(eq + 1).trim());
                }
            } catch (java.io.IOException e) {
                System.out.println("[Data] could not read " + hooks.HmiHooks.RUN_DATA + ": " + e.getMessage());
            }
        }
        if (HmiRunData.has(SHEET)) {
            String sheet = HmiRunData.get(SHEET);
            showInformation();
            String status = new ProductionPlanViewPage(AppHooks.getDriver()).planStatus(sheet);
            System.out.println("[Data] the scenarios' job sheet " + sheet + " reads \"" + status + "\" in the plan list");
            if (status.equals("On Hold") || status.equals("In-progress") || status.equals("New")) {
                HmiRunData.put("job sheet", sheet);
                HmiRunData.put("second job sheet", sheet);
                HmiRunData.put("product", HmiRunData.get(SHEET + " product"));
                HmiRunData.put("second product", HmiRunData.get(SHEET + " second product"));
                if (HmiRunData.has(SHEET + " serial")) HmiRunData.put("serial", HmiRunData.get(SHEET + " serial"));
                if (HmiRunData.has(SHEET + " second serial")) HmiRunData.put("second serial", HmiRunData.get(SHEET + " second serial"));
                HmiRunData.put("first product", HmiRunData.get("product"));
                return;
            }
        }
        waiting.aNewJobSheetWithTwoProductsIsCreatedWithTheMachinesControlPlan(machineRaw);
        HmiRunData.put(SHEET, HmiRunData.get("job sheet"));
        HmiRunData.put(SHEET + " product", HmiRunData.get("product"));
        HmiRunData.put(SHEET + " second product", HmiRunData.get("second product"));
        if (HmiRunData.has("serial")) HmiRunData.put(SHEET + " serial", HmiRunData.get("serial"));
        if (HmiRunData.has("second serial")) HmiRunData.put(SHEET + " second serial", HmiRunData.get("second serial"));
        // <product> becomes the second one at a Switch Job; <first product> keeps the one the day started with
        HmiRunData.put("first product", HmiRunData.get("product"));
    }

    private static final List<String> SHEET_KEYS = List.of("job sheet", "second job sheet", "product", "second product", "serial", "second serial");

    /**
     * Another job sheet for a job sheet changeover: a new one is made (with two products, as the creation step makes
     * them) and its first product kept as <other job sheet> and <other product>; the scenario's own job sheet, products
     * and serials stay what they were.
     */
    @Given("a second job sheet with one product is used, or created, for {string}")
    public void aSecondJobSheetWithOneProductIsUsedOrCreatedFor(String machineRaw) {
        java.util.Map<String, String> kept = new java.util.LinkedHashMap<>();
        for (String key : SHEET_KEYS) if (HmiRunData.has(key)) kept.put(key, HmiRunData.get(key));
        waiting.aNewJobSheetWithTwoProductsAndEveryControlPlanReminderIsCreated(machineRaw);
        HmiRunData.put("other job sheet", HmiRunData.get("job sheet"));
        HmiRunData.put("other product", HmiRunData.get("product"));
        if (HmiRunData.has("serial")) HmiRunData.put("other serial", HmiRunData.get("serial"));
        kept.forEach(HmiRunData::put);
        Assert.assertNotEquals(HmiRunData.get("other job sheet"), HmiRunData.get("job sheet"), "The second job sheet must differ from the scenario's own");
    }

    /**
     * A raw material an earlier run left loaded (a scenario that failed after loading it, or a manual session) shows
     * under SELECTED when the next Idle to Production opens the raw materials (2026-11-19: "All Checks Disabled" after a
     * failed "Only First Piece Approval"): each is taken off with its Remove, and the run says what it removed.
     */
    @When("User removes any raw material an earlier run left loaded on the HMI")
    public void userRemovesAnyRawMaterialAnEarlierRunLeftLoadedOnTheHmi() {
        pageObject.hmi.HmiRawMaterialPage rm = pageObject.hmi.HmiRawMaterialPage.forSwitchJob();
        Assert.assertTrue(rm.isOpen(15), "HMI: the raw materials did not open." + hmiSeen());
        for (int i = 0; i < 6 && rm.count("SELECTED") > 0; i++) {
            int before = rm.count("SELECTED");
            System.out.println("[HMI] " + before + " raw material(s) left loaded by an earlier run: removed");
            login().tap("Remove");
            Assert.assertTrue(waitForFewer(rm, before), "HMI raw materials: Remove did not take the loaded material off." + hmiSeen());
        }
    }

    private static boolean waitForFewer(pageObject.hmi.HmiRawMaterialPage rm, int before) {
        return utilities.ElementUtils.waitFor("a loaded raw material removed", java.time.Duration.ofSeconds(8), java.time.Duration.ofMillis(300),
                () -> rm.count("SELECTED") < before ? Boolean.TRUE : null) != null;
    }

    // ═══════════════════════════════════════════════════════
    //  THE HMI'S OWN DATA SYNC (TEAM LOGIN)
    // ═══════════════════════════════════════════════════════

    /** TEAM LOGIN > Sync data: the Control Plan as just set reaches the HMI (its events reach the open job sheet too). */
    @When("User syncs the HMI data from its TEAM LOGIN")
    public void userSyncsTheHmiDataFromItsTeamLogin() {
        syncTitle = login().syncFromTeamLogin(120);
        Assert.assertNotNull(syncTitle, "HMI TEAM LOGIN sync: no \"Sync complete\" within 120 s." + hmiSeen());
    }

    /** "Sync complete (N/N)": every API of the dialog synced; Done closes it. */
    @Then("the HMI sync should complete with every API synced")
    public void theHmiSyncShouldCompleteWithEveryApiSynced() {
        Assert.assertNotNull(syncTitle, "Test setup problem: the HMI was not synced before this check");
        int[] counts = HmiLoginPage.syncCounts(syncTitle);
        System.out.println("[HMI] TEAM LOGIN sync: " + syncTitle);
        Assert.assertTrue(counts[1] > 0 && counts[0] == counts[1], "HMI TEAM LOGIN sync: \"" + syncTitle + "\", expected every API synced." + hmiSeen());
        Assert.assertTrue(login().closeSyncDialog(), "HMI TEAM LOGIN sync: Done did not close the dialog." + hmiSeen());
    }

    // ═══════════════════════════════════════════════════════
    //  OPTIONAL SCRAP AND REJECTION ENTRIES
    // ═══════════════════════════════════════════════════════

    /** An optional entry with nothing entered: "Skip" enabled, its submit button disabled until something is entered. */
    @Then("the HMI scrap entry should offer Skip")
    public void theHmiScrapEntryShouldOfferSkip() {
        List<String> buttons = new HmiScrapEntryPage().bottomButtonStates();
        Assert.assertEquals(buttons, List.of("Skip (enabled)", "Submit Scrap (disabled)"), "HMI scrap entry with nothing entered, its event's entry optional: the buttons at its bottom");
    }

    @Then("the HMI rejection entry should offer Skip")
    public void theHmiRejectionEntryShouldOfferSkip() {
        List<String> buttons = new HmiRejectionEntryPage().bottomButtonStates();
        Assert.assertTrue(!buttons.isEmpty() && buttons.get(0).equals("Skip (enabled)"),
                "HMI rejection entry with nothing entered, its event's entry optional: the buttons at its bottom read " + buttons + ", expected \"Skip\" enabled first");
    }

    // ═══════════════════════════════════════════════════════
    //  WHAT A SWITCHED-OFF CHECK MUST NOT BRING
    // ═══════════════════════════════════════════════════════

    /**
     * An evidence popup ("Setup verification evidence", "First Piece Approval evidence", ...) that must not come, its
     * approval asking for no evidence: not shown within 5 s (it comes within about a second when it is asked for).
     */
    @Then("the HMI should not ask for the {string}")
    public void theHmiShouldNotAskForThe(String popupRaw) {
        final String popup = HmiRunData.resolve(popupRaw);
        Assert.assertFalse(login().waitUntilShown(popup, 5), "HMI: \"" + popup + "\" came, although the machine's Control Plan asks for no evidence." + hmiSeen());
    }

    /** An approval switched off in the machine's Control Plan: its approver panel ("Select an approver.") does not come. */
    @Then("the HMI should not ask for the {string} approval")
    public void theHmiShouldNotAskForTheApproval(String approvalRaw) {
        final String approval = HmiRunData.resolve(approvalRaw);
        Assert.assertFalse(login().waitUntilShown("Select an approver.", 5),
                "HMI: an approver panel came (" + approval + "?), although the machine's Control Plan has \"" + approval + "\" off." + hmiSeen());
    }

    /** A button the WAITING top row must not offer, its check (Scrap Entry, Rejection Entry) switched off. */
    @Then("the HMI WAITING should not offer {string}")
    public void theHmiWaitingShouldNotOffer(String buttonRaw) {
        final String button = HmiRunData.resolve(buttonRaw);
        Assert.assertTrue(login().waitUntilShown("WAITING", 15), "HMI: not on WAITING." + hmiSeen());
        Assert.assertFalse(new pageObject.hmi.HmiWaitingPage().offersTopButton(button),
                "HMI WAITING offers \"" + button + "\" at its top, although its check is off in the machine's Control Plan." + hmiSeen());
    }

    /** An entry the operator opened (WAITING's Scrap or Rejection button) is left with its close X: nothing is recorded. */
    @When("User closes the HMI scrap entry with its X")
    public void userClosesTheHmiScrapEntryWithItsX() {
        HmiScrapEntryPage scrap = new HmiScrapEntryPage();
        scrap.close();
        Assert.assertTrue(scrap.isClosed(10), "HMI: the scrap entry stayed open after its close X." + hmiSeen());
    }

    @When("User closes the HMI rejection entry with its X")
    public void userClosesTheHmiRejectionEntryWithItsX() {
        HmiRejectionEntryPage rejection = new HmiRejectionEntryPage();
        rejection.close();
        Assert.assertTrue(rejection.isClosed(10), "HMI: the rejection entry stayed open after its close X." + hmiSeen());
    }

    @When("User skips the HMI scrap entry")
    public void userSkipsTheHmiScrapEntry() {
        HmiScrapEntryPage scrap = new HmiScrapEntryPage();
        scrap.skip();
        Assert.assertTrue(scrap.isClosed(10), "HMI: the scrap entry stayed open after Skip." + hmiSeen());
    }

    @When("User skips the HMI rejection entry")
    public void userSkipsTheHmiRejectionEntry() {
        HmiRejectionEntryPage rejection = new HmiRejectionEntryPage();
        rejection.skip();
        Assert.assertTrue(rejection.isClosed(10), "HMI: the rejection entry stayed open after Skip." + hmiSeen());
    }
}
