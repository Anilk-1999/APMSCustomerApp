package StepDefinitions.insights.machines;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.testng.Assert;

import hmi.HmiRunData;
import hooks.AppHooks;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pageObject.hmi.HmiApprovalPage;
import pageObject.hmi.HmiConversionPage;
import pageObject.hmi.HmiEvidencePopup;
import pageObject.hmi.HmiIdlePage;
import pageObject.hmi.HmiLoginPage;
import pageObject.hmi.HmiProductSetupPage;
import pageObject.hmi.HmiRawMaterialPage;
import pageObject.hmi.HmiReasonPage;
import pageObject.hmi.HmiRejectionEntryPage;
import pageObject.hmi.HmiScrapEntryPage;
import pageObject.hmi.HmiSetupCompletedPage;
import pageObject.hmi.HmiTeamAttendancePage;
import pageObject.hmi.HmiWaitingPage;
import pageObject.insights.machines.MachineCheckApprovalPage;
import pageObject.insights.machines.MachineControlPlanLogsPage;
import pageObject.insights.machines.MachineControlPlanLogsPage.Log;
import pageObject.insights.machines.MachineInformationPage;
import pageObject.insights.machines.MachineManualHealthPage;
import pageObject.insights.machines.MachineQrScanPage;
import pageObject.insights.machines.ProductionPlanViewPage.HmiJobSheet;
import utilities.ElementUtils;
import utilities.EmulatorCamera;
import utilities.EvidencePhoto;

/**
 * Product setup on the HMI (setup type, job sheet and product, the start popup, SETUP with its timer, hold, exit, time
 * extension, and the setup verification approved with the code the customer app's QR Scan reads off the HMI's QR),
 * read back in the customer app.
 */
public class ProductSetupSteps extends HmiFlowSteps {

    private static final Pattern MIN_SEC = Pattern.compile("(\\d+)m:(\\d{2})s");

    private HmiProductSetupPage setup;
    private HmiApprovalPage approval;
    private MachineControlPlanLogsPage logs;

    private List<String> notedSetupTypes;
    private List<MachineInformationPage.SetupType> setupTypes;
    private String approvalCode;
    private int newestLog;

    private HmiProductSetupPage setup() {
        if (setup == null) setup = new HmiProductSetupPage();
        return setup;
    }

    private MachineControlPlanLogsPage logs() {
        if (logs == null || !logs.isOn(AppHooks.getDriver())) logs = new MachineControlPlanLogsPage(AppHooks.getDriver());
        return logs;
    }

    /** "1m:00s" (the HMI's way of writing a time) as seconds. */
    private static int seconds(String minSec) {
        Matcher m = MIN_SEC.matcher(minSec);
        if (!m.matches()) throw new IllegalArgumentException("Not \"<m>m:<ss>s\": " + minSec);
        return Integer.parseInt(m.group(1)) * 60 + Integer.parseInt(m.group(2));
    }

    // ═══════════════════════════════════════════════════════
    //  PRECONDITION: A SETUP THAT HAS STARTED
    // ═══════════════════════════════════════════════════════

    @Given("a {string} setup of {string} on the job sheet {string} has started on the HMI")
    public void aSetupHasStartedOnTheHmi(String typeRaw, String productRaw, String jobSheetRaw) {
        final String type = HmiRunData.resolve(typeRaw);
        final String product = HmiRunData.resolve(productRaw);
        final String jobSheet = HmiRunData.resolve(jobSheetRaw);
        HmiIdlePage idle = new HmiIdlePage();
        if (idle.isOpen(0) && idle.signedInTeams().contains(HmiRunData.get("team"))) {
            // user, 2026-11-12: the team signed in earlier in the run stays signed in - no logout and login in between
            keepManualHealthUpToDate();
        } else {
            Assert.assertTrue(returnHmiToLogoff(), "HMI: could not get back to LOGOFF." + hmiSeen());
            signTeamIn();
        }
        startSetup(type, product, jobSheet);
        if (setup().enabled("Run First Piece")) {
            // User, 2026-11-12: a job sheet and product whose setup verification is approved is not asked again until its
            // production ends - an earlier scenario or run left one open, so that cycle is finished first.
            System.out.println("[HMI] the setup verification of " + product + " on " + jobSheet + " is already approved (SETUP shows Run First Piece):"
                    + " finishing that cycle first");
            finishPendingCycle();
            startSetup(type, product, jobSheet);
            Assert.assertFalse(setup().enabled("Run First Piece"), "HMI: still \"Run First Piece\" after the pending cycle was finished." + hmiSeen());
        }
    }

    private void signTeamIn() {
        login().tapTeam(HmiRunData.get("team"));
        HmiTeamAttendancePage attendance = new HmiTeamAttendancePage();
        Assert.assertTrue(attendance.isOpen(10), "HMI: Team Attendance did not open for " + HmiRunData.get("team") + "." + hmiSeen());
        attendance.confirm();
        Assert.assertTrue(new HmiIdlePage().isOpen(15), "HMI: expected IDLE after signing " + HmiRunData.get("team") + " in." + hmiSeen());
    }

    /** From IDLE: Machine Setup > setup type > Continue > job sheet > product > Continue > Confirm, until SETUP. */
    private void startSetup(String type, String product, String jobSheet) {
        login().tap("Machine Setup");
        Assert.assertTrue(setup().setupTypesOpen(10), "HMI: Machine Setup did not open the setup types." + hmiSeen());
        setup().pickSetupType(type);
        login().tap("Continue");
        Assert.assertTrue(setup().jobSheetsOpen(10), "HMI: Continue did not open the job sheets." + hmiSeen());
        String sheet = jobSheet, item = product;
        try {
            setup().pickJobSheet(sheet);
        } catch (IllegalStateException notListed) {
            if (!String.valueOf(notListed.getMessage()).contains("is not listed")) throw notListed;
            // the job sheet an earlier run made is closed: a new one is created in the customer app and picked here
            System.out.println("[HMI] the HMI no longer lists " + sheet + ": a new job sheet is created in the customer app");
            HmiJobSheet created = HmiProductionDataSteps.newJobSheet();
            HmiRunData.put("job sheet", created.number());
            HmiRunData.put("product", created.product());
            if (!created.serial().isEmpty()) HmiRunData.put("serial", created.serial());
            sheet = created.number();
            item = created.product();
            setup().pickJobSheet(sheet);
        }
        setup().pickProduct(item);
        login().tap("Continue");
        Assert.assertTrue(setup().startPopupOpen(10), "HMI: Continue did not open \"Start machine setup?\"." + hmiSeen());
        login().tap("Confirm");
        Assert.assertTrue(login().waitUntilShown("SETUP", 15) && login().status().equals("SETUP"), "HMI: Confirm did not start the setup." + hmiSeen());
        // the bottom buttons come a moment after the status
        login().waitUntilShown("Exit Setup", 10);
    }

    /**
     * Drives an open cycle to its end with the first values offered: Run First Piece, the raw material, the first piece
     * approval (one scrap, one rejection, the conversion value kept, approved with the code the customer app reads off the
     * QR), Proceed To Production, any evidence sent from the customer app, then Exit Production with one scrap and one
     * rejection - back on IDLE. Only for a cycle an earlier scenario or run left open; scenarios check every step.
     */
    void finishPendingCycle() {
        String last = "";
        int idle = 0;
        for (int step = 0; step < 40; step++) {
            String done = finishOneStep();
            if (done == null) {
                if (new HmiIdlePage().isOpen(0)) {
                    System.out.println("[HMI] pending cycle finished: IDLE");
                    return;
                }
                if (++idle > 20) break;
                login().waitUntilShown("__nothing__", 1);
                continue;
            }
            idle = 0;
            System.out.println("[HMI] finishing the pending cycle: " + done);
            last = done;
        }
        throw new IllegalStateException("HMI: the pending cycle did not reach IDLE (last step: " + last + ")." + hmiSeen());
    }

    /**
     * Clean-up after a scenario (user, 2026-11-12: forward, not backward): a setup whose setup verification is already
     * approved is finished through WAITING and Exit Production rather than exited, so its approval does not stay open
     * for the next run. Returns false (and does nothing) when the HMI is not past that approval.
     */
    public boolean finishCycleIfPastApproval() {
        HmiLoginPage l = login();
        boolean fpaPanel = new HmiApprovalPage("First Piece Approval").isOpen(0);
        boolean past = fpaPanel || setup().enabled("Run First Piece") || l.shows("Machine Setup Completed") || l.shows(HmiRawMaterialPage.TITLE)
                || l.shows(HmiScrapEntryPage.TITLE) || l.shows(HmiRejectionEntryPage.TITLE) || l.shows(HmiConversionPage.TITLE)
                || l.shows(HmiSetupCompletedPage.TITLE) || l.shows(HmiEvidencePopup.SETUP_VERIFICATION) || l.shows("WAITING");
        if (!past) return false;
        System.out.println("[HMI] clean-up goes forward: the setup is past its setup verification approval, so the cycle is finished through WAITING");
        finishPendingCycle();
        return true;
    }

    /** One forward step of {@link #finishPendingCycle()}, or null when nothing on screen is known. */
    private String finishOneStep() {
        HmiScrapEntryPage scrap = new HmiScrapEntryPage();
        HmiRejectionEntryPage rejection = new HmiRejectionEntryPage();
        if (login().shows(HmiLoginPage.ACTION_REQUIRED)) {
            keepManualHealthUpToDate();
            return "manual health value sent from the customer app";
        }
        // "Upload the approval image" is answered only on top: under the setup's "Time completed" it waits for the extension
        boolean refused = login().dismissEvidencePending();
        if (refused || HmiEvidencePopup.ON_WAITING.stream().anyMatch(login()::shows) || login().shows(HmiEvidencePopup.SETUP_VERIFICATION)) {
            // the app's Control Plan Logs show a new log only when opened again: a popup still up is tried on the next step
            if (!sendPendingEvidence()) {
                return refused ? "OK on \"Upload the approval image\" (no evidence was due in the customer app)" : "evidence popup up, its log not yet in the customer app";
            }
            for (String popup : HmiEvidencePopup.ON_WAITING) new HmiEvidencePopup(popup).isClosed(60);
            new HmiEvidencePopup(HmiEvidencePopup.SETUP_VERIFICATION).isClosed(60);
            return "evidence sent from the customer app";
        }
        String stop = login().clearStop(login().screen());
        if (stop != null) return stop;
        if (login().shows(HmiWaitingPage.EXIT_CONFIRM)) {
            new HmiWaitingPage().confirmExit();
            return "Exit production? confirmed";
        }
        if (login().shows(HmiScrapEntryPage.TITLE)) {
            String first = scrap.scraps().get(0);
            if (scrap.value(first).isEmpty()) scrap.enter(first, "1");
            String button = scrap.button();
            scrap.tapButton();
            scrap.isClosed(10);
            return "scrap 1 for " + first + ", " + button;
        }
        if (login().shows(HmiRejectionEntryPage.TITLE)) {
            String first = rejection.reasons().get(0);
            if (!rejection.value(first).matches("\\d+")) rejection.enter(first, "1");
            rejection.tapButton();
            rejection.isClosed(10);
            return "rejection 1 for " + first;
        }
        if (login().shows(HmiConversionPage.TITLE)) {
            login().tap("Approve");
            new HmiConversionPage().isClosed(10);
            return "conversion value kept";
        }
        if (login().shows("Select an approver.")) {
            approval = new HmiApprovalPage("First Piece Approval");
            if (!HmiRunData.has("approver")) HmiProductionDataSteps.findApprover(machine());
            approval.selectApprover(hmiApprover(HmiRunData.get("approver")));
            approval.typeCode(readApprovalCode());
            login().tap("Approve");
            approval.isClosed(15);
            return "first piece approved with the customer app's code";
        }
        if (login().shows(HmiSetupCompletedPage.TITLE)) {
            login().tap("Proceed To Production");
            return "Proceed To Production";
        }
        if (HmiRawMaterialPage.forSwitchJob().isOpen(0)) {
            return login().submitSwitchJobRawMaterial(newSerial());
        }
        String panel = login().closeOperatorPanels(login().screen());
        if (panel != null) return panel;
        if (login().shows(HmiRawMaterialPage.TITLE)) {
            HmiRawMaterialPage rm = new HmiRawMaterialPage();
            if (!login().steadyEnabledState("Continue", true) && rm.available().isEmpty() && !rm.allInUseNote().isEmpty()) {
                rm.addNewSerial(newSerial(), "100");
            }
            if (!login().steadyEnabledState("Continue", true) && !rm.available().isEmpty()) rm.selectFirstAvailable();
            login().tap("Continue");
            rm.isClosed(10);
            return "raw material, Continue";
        }
        if (setup().timeCompletedOpen(0)) {
            login().tap(setup().extendButton());
            return "setup time extended";
        }
        if (setup().enabled("Run First Piece")) {
            login().tap("Run First Piece");
            return "Run First Piece";
        }
        if (setup().enabled("First Piece Approval")) {
            login().tap("First Piece Approval");
            return "First Piece Approval";
        }
        if (login().cancelJobSheetScreen(login().screen())) {
            return "Cancel on SELECT A JOB SHEET";
        }
        if (login().shows("WAITING") && new HmiWaitingPage().exitButton().enabled()) {
            new HmiWaitingPage().tapTopButton(HmiWaitingPage.EXIT);
            return "Exit Production";
        }
        return null;
    }

    // ═══════════════════════════════════════════════════════
    //  SETUP TYPES, JOB SHEETS, THE START POPUP
    // ═══════════════════════════════════════════════════════

    @When("User notes the product setup types subscribed to the machine in the customer app")
    public void userNotesTheProductSetupTypesSubscribedToTheMachineInTheCustomerApp() {
        showInformation();
        setupTypes = info().subscribedSetupTypes();
        notedSetupTypes = setupTypes.stream().map(MachineInformationPage.SetupType::name).toList();
        Assert.assertFalse(notedSetupTypes.isEmpty(), "Customer app: the machine's Product Setup Type subscription lists nothing");
    }

    @Then("the HMI setup timer should start from the product setup time the customer app shows for {string}")
    public void theHmiSetupTimerShouldStartFromTheProductSetupTimeTheCustomerAppShowsFor(String typeRaw) {
        final String type = HmiRunData.resolve(typeRaw);
        Assert.assertNotNull(setupTypes, "The machine's setup types were not noted in the customer app");
        MachineInformationPage.SetupType noted = setupTypes.stream().filter(t -> t.name().equals(type)).findFirst()
                .orElseThrow(() -> new AssertionError("Customer app Product Setup Type subscription has no " + type + ": " + setupTypes));
        int expected = HmiProductionDataSteps.appSeconds(noted.productSetup());
        int shown = setup().timerSeconds();
        Assert.assertTrue(shown <= expected && shown >= expected - 15, "HMI Product Setup Timer reads " + setup().timerText()
                + "; the customer app's Product Setup time of " + type + " is " + noted.productSetup() + " (" + expected + " s)");
    }

    @Then("the HMI should list exactly the noted product setup types")
    public void theHmiShouldListExactlyTheNotedProductSetupTypes() {
        Assert.assertTrue(setup().setupTypesOpen(10), "HMI: SELECT PRODUCT SETUP TYPE is not open." + hmiSeen());
        List<String> hmiTypes = setup().setupTypesOnceAllShown(10);
        Assert.assertEquals(new TreeSet<>(hmiTypes), new TreeSet<>(notedSetupTypes),
                "HMI setup types " + hmiTypes + " vs the machine's Product Setup Type subscription in the customer app " + notedSetupTypes);
    }

    @Then("the HMI setup types title should count the setup types listed")
    public void theHmiSetupTypesTitleShouldCountTheSetupTypesListed() {
        Assert.assertEquals(setup().setupTypesTitle(), "SELECT PRODUCT SETUP TYPE (" + setup().setupTypes().size() + ")", "HMI setup types title");
    }

    @Then("the HMI should list exactly the setup types again with {string} offered")
    public void theHmiShouldListExactlyTheSetupTypesAgainWithOffered(String typeRaw) {
        final String type = HmiRunData.resolve(typeRaw);
        Assert.assertTrue(setup().setupTypesOpen(10), "HMI: Back did not return to SELECT PRODUCT SETUP TYPE." + hmiSeen());
        List<String> shown = setup().setupTypesOnceAllShown(10);
        Assert.assertTrue(shown.contains(type), "HMI setup types: " + type + " is not offered among " + shown + "." + hmiSeen());
        if (notedSetupTypes != null) {
            // the journey noted the machine's Product Setup Type subscription: every setup start offers exactly that list
            Assert.assertEquals(new TreeSet<>(shown), new TreeSet<>(notedSetupTypes),
                    "HMI setup types " + shown + " vs the machine's Product Setup Type subscription in the customer app " + notedSetupTypes);
        }
        theHmiSetupTypesTitleShouldCountTheSetupTypesListed();
    }

    @Then("the HMI start popup should be counting down")
    public void theHmiStartPopupShouldBeCountingDown() {
        Assert.assertTrue(setup().startPopupOpen(10), "HMI: \"Start machine setup?\" is not open." + hmiSeen());
        int first = setup().startCountdown();
        Assert.assertTrue(first > 0, "HMI start popup: no countdown number above \"Start machine setup?\"." + hmiSeen());
        Integer later = ElementUtils.waitFor("the start countdown to go down", Duration.ofSeconds(4), Duration.ofMillis(300),
                () -> setup().startCountdown() < first ? setup().startCountdown() : null);
        Assert.assertNotNull(later, "HMI start popup countdown stayed at " + first);
    }

    @When("User holds the HMI setup with the first reason listed")
    public void userHoldsTheHmiSetupWithTheFirstReasonListed() {
        login().tap("Hold Setup");
        HmiReasonPage hold = new HmiReasonPage(HmiReasonPage.HOLD_SETUP);
        Assert.assertTrue(hold.isOpen(10), "HMI: Hold Setup did not open \"On Hold reason\"." + hmiSeen());
        Assert.assertEquals(hold.subtitle(), "Select a reason for putting the setup on hold.", "HMI On Hold reason: the line under the title");
        String reason = hold.reasons().get(0);
        HmiRunData.put("hold reason", reason);
        hold.pick(reason);
        Assert.assertTrue(login().waitUntilShown("SETUP ON HOLD", 10), "HMI: picking " + reason + " did not put the setup on hold." + hmiSeen());
    }

    @When("User picks the first exit reason listed on the HMI")
    public void userPicksTheFirstExitReasonListedOnTheHmi() {
        HmiReasonPage exit = new HmiReasonPage(HmiReasonPage.EXIT_SETUP);
        Assert.assertTrue(exit.isOpen(10), "HMI: the exit reasons did not open." + hmiSeen());
        String reason = exit.reasons().get(0);
        HmiRunData.put("exit reason", reason);
        exit.pick(reason);
        Assert.assertTrue(exit.isClosed(15), "HMI: the exit reasons stayed open after picking " + reason + "." + hmiSeen());
    }

    @Then("the HMI custom time button should read the setup type's time plus {int} minute(s) and {int} seconds")
    public void theHmiCustomTimeButtonShouldReadTheSetupTypesTimePlus(int minutes, int secs) {
        int total = seconds(HmiRunData.get("setup type time")) + minutes * 60 + secs;
        String expected = HmiProductionDataSteps.hmiTime(total);
        HmiRunData.put("custom time", expected);
        Assert.assertEquals(setup().customExtendButton(), "Extend +" + expected, "HMI CUSTOM TIME: the extend button");
    }

    @Then("the HMI should refuse the approval code")
    public void theHmiShouldRefuseTheApprovalCode() {
        Boolean approved = ElementUtils.waitFor("the setup to be approved", Duration.ofSeconds(5), Duration.ofMillis(300),
                () -> login().shows("Raw Materials (RM)") ? Boolean.TRUE : null);
        Assert.assertNull(approved, "HMI: a wrong approval code approved the setup (Raw Materials (RM) opened)");
        Assert.assertTrue(login().shows("Select an approver."), "HMI: the approval panel closed after a wrong code." + hmiSeen());
        Assert.assertTrue(login().waitUntilShown("Invalid code. Try again.", 5), "HMI: no \"Invalid code. Try again.\" after a wrong approval code." + hmiSeen());
    }

    @When("User picks the setup type {string} on the HMI")
    public void userPicksTheSetupTypeOnTheHmi(String typeRaw) {
        final String type = HmiRunData.resolve(typeRaw);
        setup().pickSetupType(type);
    }

    @Then("the HMI job sheets should be open with the first job sheet selected")
    public void theHmiJobSheetsShouldBeOpenWithTheFirstJobSheetSelected() {
        Assert.assertTrue(setup().jobSheetsOpen(10), "HMI: SELECT A JOB SHEET is not open." + hmiSeen());
        List<String> sheets = setup().jobSheets();
        Assert.assertFalse(sheets.isEmpty(), "HMI: no job sheet listed." + hmiSeen());
        Assert.assertEquals(setup().jobSheetsTitle(), "SELECT A JOB SHEET (" + sheets.size() + ")", "HMI job sheets title vs the cards " + sheets);
        Assert.assertEquals(setup().selectedJobSheet(), sheets.get(0), "HMI: the job sheet selected when the screen opens");
    }

    @When("User picks the job sheet {string} on the HMI")
    public void userPicksTheJobSheetOnTheHmi(String jobSheetRaw) {
        final String jobSheet = HmiRunData.resolve(jobSheetRaw);
        setup().pickJobSheet(jobSheet);
    }

    @Then("the HMI job sheet {string} should list the product {string} marked {string}")
    public void theHmiJobSheetShouldListTheProductMarked(String jobSheetRaw, String productRaw, String markedRaw) {
        final String jobSheet = HmiRunData.resolve(jobSheetRaw);
        final String product = HmiRunData.resolve(productRaw);
        final String marked = HmiRunData.resolve(markedRaw);
        Assert.assertEquals(setup().selectedJobSheet(), jobSheet, "HMI: the selected job sheet");
        Assert.assertTrue(setup().products().contains(product), "HMI job sheet " + jobSheet + ": products " + setup().products());
        Assert.assertEquals(setup().productNeeds(product), marked, "HMI product card " + product + ": what it is marked with");
    }

    @When("User switches the HMI selection to Product View")
    public void userSwitchesTheHmiSelectionToProductView() {
        Assert.assertTrue(setup().productViewOpen(10), "HMI: Product View did not open." + hmiSeen());
    }

    @When("User switches the HMI selection to Job Sheet View")
    public void userSwitchesTheHmiSelectionToJobSheetView() {
        Assert.assertTrue(setup().jobSheetsOpen(10), "HMI: Job Sheet View did not open." + hmiSeen());
    }

    @Then("the HMI Product View should list the product {string} marked {string}")
    public void theHmiProductViewShouldListTheProductMarked(String productRaw, String markedRaw) {
        final String product = HmiRunData.resolve(productRaw);
        final String marked = HmiRunData.resolve(markedRaw);
        List<String> products = setup().productViewCards().stream().map(n -> n.text()).toList();
        Assert.assertEquals(setup().productViewTitle(), "SELECT A PRODUCT (" + products.size() + ")", "HMI Product View title vs the cards " + products);
        String needs = setup().productViewCards().stream().filter(n -> n.text().equals(product)).map(n -> n.description()).findFirst()
                .orElseThrow(() -> new AssertionError("HMI Product View: no product " + product + " among " + products));
        Assert.assertEquals(needs, marked, "HMI Product View: what " + product + " is marked with");
    }

    @When("User picks the product {string} in the HMI Product View")
    public void userPicksTheProductInTheHmiProductView(String productRaw) {
        final String product = HmiRunData.resolve(productRaw);
        setup().pickProductInProductView(product);
    }

    @Then("the HMI Product View should list the job sheet {string} for it")
    public void theHmiProductViewShouldListTheJobSheetForIt(String jobSheetRaw) {
        final String jobSheet = HmiRunData.resolve(jobSheetRaw);
        List<String> sheets = setup().productViewJobSheets();
        Assert.assertEquals(setup().productViewJobSheetsTitle(), "SELECT THE JOB SHEET (" + sheets.size() + ")", "HMI Product View: job sheets title vs the cards " + sheets);
        Assert.assertTrue(sheets.contains(jobSheet), "HMI Product View: job sheets of the product " + sheets);
    }

    @When("User picks the product {string} on the HMI")
    public void userPicksTheProductOnTheHmi(String productRaw) {
        final String product = HmiRunData.resolve(productRaw);
        setup().pickProduct(product);
    }

    @When("User goes back from the HMI start popup")
    public void userGoesBackFromTheHmiStartPopup() {
        String back = setup().startPopupBackButton();
        Assert.assertTrue(back.startsWith("Back"), "HMI start popup: the button left of Confirm reads \"" + back + "\"");
        login().tap(back);
    }

    // ═══════════════════════════════════════════════════════
    //  SETUP SCREEN
    // ═══════════════════════════════════════════════════════

    @Then("the HMI setup timer should show {string} counting down from at most {string}")
    public void theHmiSetupTimerShouldShowCountingDownFromAtMost(String typeRaw, String maxRaw) {
        final String type = HmiRunData.resolve(typeRaw);
        final String max = HmiRunData.resolve(maxRaw);
        Assert.assertEquals(setup().timerType(), type, "HMI Product Setup Timer: the setup type under it");
        int first = setup().timerSeconds();
        Assert.assertTrue(first <= seconds(max), "HMI Product Setup Timer reads " + setup().timerText() + ", more than " + max);
        Integer later = ElementUtils.waitFor("the setup timer to go down", Duration.ofSeconds(4), Duration.ofMillis(300),
                () -> setup().timerSeconds() < first ? setup().timerSeconds() : null);
        Assert.assertNotNull(later, "HMI Product Setup Timer stayed at " + setup().timerText());
    }

    @Then("the HMI setup timer should stay paused")
    public void theHmiSetupTimerShouldStayPaused() {
        int first = setup().timerSeconds();
        Integer moved = ElementUtils.waitFor("the setup timer to move", Duration.ofSeconds(3), Duration.ofMillis(300),
                () -> setup().timerSeconds() != first ? setup().timerSeconds() : null);
        Assert.assertNull(moved, "HMI Product Setup Timer moved from " + first + " s to " + moved + " s while the setup is on hold");
    }

    @Then("the HMI JOB SHEET block should show {string} {string}")
    public void theHmiJobSheetBlockShouldShow(String labelRaw, String valueRaw) {
        final String label = HmiRunData.resolve(labelRaw);
        final String value = HmiRunData.resolve(valueRaw);
        Assert.assertEquals(setup().jobSheetBlock(label), value, "HMI SETUP, JOB SHEET block: " + label);
    }

    @Then("the HMI JOB SHEET block {string} should match {string}")
    public void theHmiJobSheetBlockShouldMatch(String labelRaw, String regexRaw) {
        final String label = HmiRunData.resolve(labelRaw);
        final String regex = HmiRunData.resolve(regexRaw);
        String value = setup().jobSheetBlock(label);
        Assert.assertTrue(value.matches(regex), "HMI SETUP, JOB SHEET block: " + label + " reads \"" + value + "\", expected " + regex);
    }

    @Then("the HMI should show the setup on hold for {string}")
    public void theHmiShouldShowTheSetupOnHoldFor(String reasonRaw) {
        final String reason = HmiRunData.resolve(reasonRaw);
        for (String text : List.of("SETUP ON HOLD", "The setup is paused and the screen is locked. Resume the hold to continue.", "HOLD REASON", reason, "RESUME SETUP")) {
            Assert.assertTrue(login().shows(text), "HMI SETUP ON HOLD: expected \"" + text + "\"." + hmiSeen());
        }
    }

    @When("User waits until the HMI setup timer runs out")
    public void userWaitsUntilTheHmiSetupTimerRunsOut() {
        int left = setup().timerSeconds();
        Assert.assertTrue(setup().timeCompletedOpen(left + 20), "HMI: no \"Time completed\" popup " + (left + 20) + " s after the timer read " + left + " s." + hmiSeen());
    }

    @Then("the HMI Time completed popup should offer {string} and {string}")
    public void theHmiTimeCompletedPopupShouldOffer(String extendRaw, String customRaw) {
        final String extend = HmiRunData.resolve(extendRaw);
        final String custom = HmiRunData.resolve(customRaw);
        Assert.assertEquals(setup().extendButton(), extend, "HMI Time completed: the extend button");
        Assert.assertTrue(login().shows(custom), "HMI Time completed: expected \"" + custom + "\"." + hmiSeen());
        Assert.assertTrue(login().shows("Extend to continue — the machine stays locked until the completed timer is extended."),
                "HMI Time completed: the explanation line." + hmiSeen());
    }

    @When("User turns the HMI custom time {string} drum by {int}")
    public void userTurnsTheHmiCustomTimeDrumBy(String drumRaw, int notches) {
        final String drum = HmiRunData.resolve(drumRaw);
        setup().turnCustomDrum(drum, notches);
    }

    @Then("the HMI custom time button should read {string}")
    public void theHmiCustomTimeButtonShouldRead(String buttonRaw) {
        final String button = HmiRunData.resolve(buttonRaw);
        Assert.assertEquals(setup().customExtendButton(), button, "HMI CUSTOM TIME: the extend button");
    }

    @Then("the HMI setup button {string} should be disabled")
    public void theHmiSetupButtonShouldBeDisabled(String buttonRaw) {
        final String button = HmiRunData.resolve(buttonRaw);
        Assert.assertFalse(setup().enabled(button), "HMI SETUP: \"" + button + "\" should be disabled." + hmiSeen());
    }

    // ═══════════════════════════════════════════════════════
    //  APPROVAL WITH THE CUSTOMER APP'S QR SCAN
    // ═══════════════════════════════════════════════════════

    @When("User opens the HMI {string} approval panel")
    public void userOpensTheHmiApprovalPanel(String titleRaw) {
        final String title = HmiRunData.resolve(titleRaw);
        approval = new HmiApprovalPage(title);
        login().tap(title);
        Assert.assertTrue(approval.isOpen(10), "HMI: " + title + " did not open its approver panel." + hmiSeen());
    }

    @Then("the HMI approval panel should have its first approver selected")
    public void theHmiApprovalPanelShouldHaveItsFirstApproverSelected() {
        List<String> approvers = approval.approvers();
        Assert.assertFalse(approvers.isEmpty(), "HMI approval panel lists no approver." + hmiSeen());
        Assert.assertEquals(approval.selectedApprover(), approvers.get(0), "HMI approval panel: the approver selected when it opens");
    }

    @Then("the HMI approval panel should list the approver {string}")
    public void theHmiApprovalPanelShouldListTheApprover(String approverRaw) {
        hmiApprover(HmiRunData.resolve(approverRaw));
    }

    /**
     * The customer app's profile writes the user "Anil kumar m", the HMI's approver list (and the notifications and
     * Control Plan Logs) "Anil Kumar M" (finding F20): the same user, matched without case; the HMI's spelling is kept
     * as <approver> for the checks that follow.
     */
    private String hmiApprover(String approver) {
        List<String> approvers = approval.approvers();
        String same = approvers.contains(approver) ? approver
                : approvers.stream().filter(a -> a.equalsIgnoreCase(approver)).findFirst().orElse(null);
        Assert.assertNotNull(same, "HMI approval panel: the customer app's user \"" + approver + "\" is not among the approvers " + approvers);
        if (HmiRunData.has("approver") && HmiRunData.get("approver").equalsIgnoreCase(same)) HmiRunData.put("approver", same);
        return same;
    }

    @Then("the HMI approval panel should show a QR with a running countdown and four empty code boxes")
    public void theHmiApprovalPanelShouldShowAQrWithARunningCountdownAndFourEmptyCodeBoxes() {
        Assert.assertEquals(approval.scanHint(), "Scan this QR in the APMS app to receive the 4-digit code.", "HMI approval panel: the line above the QR");
        int first = approval.qrCountdown();
        Assert.assertTrue(first > 0 && first <= 60, "HMI approval panel: the QR countdown reads " + first);
        Integer later = ElementUtils.waitFor("the QR countdown to go down", Duration.ofSeconds(4), Duration.ofMillis(300),
                () -> approval.qrCountdown() < first ? approval.qrCountdown() : null);
        Assert.assertNotNull(later, "HMI approval panel: the QR countdown stayed at " + first);
        Assert.assertEquals(approval.codeShown(), "", "HMI approval panel: the code boxes before typing");
    }

    @When("User selects the approver {string} on the HMI")
    public void userSelectsTheApproverOnTheHmi(String approverRaw) {
        approval.selectApprover(hmiApprover(HmiRunData.resolve(approverRaw)));
    }

    @When("User scans the HMI approval QR with the customer app")
    public void userScansTheHmiApprovalQrWithTheCustomerApp() {
        approvalCode = readApprovalCode();
    }

    /** The approval panel's QR, shown to the emulator camera and read with the customer app's QR Scan: its 4-digit code. */
    private String readApprovalCode() {
        EmulatorCamera.show(approval.qrImage());
        showInformation();
        MachineQrScanPage scan = new MachineQrScanPage(AppHooks.getDriver());
        scan.openScanner();
        // an HMI QR lives about 60 s: read within 50 s; a camera that has just booted can need longer for its first scan
        // (run 6, 2026-11-12: the code came 45.4 s after the scanner opened), so the HMI's current QR is shown once more
        List<String> popup = scan.waitForCode(50);
        if (popup == null) {
            System.out.println("[App] QR Scan read no code within 50 s - showing the HMI's current QR to the camera again");
            EmulatorCamera.show(approval.qrImage());
            popup = scan.waitForCode(50);
        }
        Assert.assertNotNull(popup, "Customer app QR Scan read no code from the HMI QR within 100 s (the QR was shown twice; is the emulator started with -camera-back virtualscene?)");
        Assert.assertEquals(popup.get(1), "Log in using the OTP for " + machine(), "Customer app code popup message");
        Assert.assertTrue(popup.get(2).matches("\\d{4}"), "Customer app code popup: the code reads \"" + popup.get(2) + "\"");
        scan.closeCodePopup();
        return popup.get(2);
    }

    @When("User types the approval code from the customer app on the HMI")
    public void userTypesTheApprovalCodeFromTheCustomerAppOnTheHmi() {
        Assert.assertNotNull(approvalCode, "No approval code was read in the customer app");
        approval.typeCode(approvalCode);
        Assert.assertEquals(approval.codeShown(), approvalCode, "HMI approval panel: the code boxes after typing");
    }

    @When("User types {string} as the approval code on the HMI")
    public void userTypesAsTheApprovalCodeOnTheHmi(String codeRaw) {
        final String code = HmiRunData.resolve(codeRaw);
        approval.typeCode(code);
    }

    @When("User types a wrong approval code on the HMI")
    public void userTypesAWrongApprovalCodeOnTheHmi() {
        Assert.assertNotNull(approvalCode, "No approval code was read in the customer app to differ from");
        String wrong = String.format("%04d", (Integer.parseInt(approvalCode) + 5011) % 10000);
        approval.typeCode(wrong);
    }

    @Then("the HMI {string} approval panel should open")
    public void theHmiApprovalPanelShouldOpen(String titleRaw) {
        final String title = HmiRunData.resolve(titleRaw);
        approval = new HmiApprovalPage(title);
        Assert.assertTrue(approval.isOpen(15), "HMI: the " + title + " approver panel did not open." + hmiSeen());
    }

    @Then("the HMI approval panel should be closed")
    public void theHmiApprovalPanelShouldBeClosed() {
        Assert.assertTrue(approval.isClosed(10), "HMI: the approval panel is still open." + hmiSeen());
    }

    @When("User closes the HMI approval panel")
    public void userClosesTheHmiApprovalPanel() {
        approval.close();
    }

    // ═══════════════════════════════════════════════════════
    //  CUSTOMER APP
    // ═══════════════════════════════════════════════════════

    @Then("the customer app product tile should show {string}")
    public void theCustomerAppProductTileShouldShow(String productRaw) {
        final String product = HmiRunData.resolve(productRaw);
        showInformation();
        List<String> tile = ElementUtils.waitFor("the product tile " + product, Duration.ofSeconds(60), Duration.ofSeconds(1), () -> {
            List<String> now = info().productTile();
            if (!now.isEmpty() && now.get(0).equals(product)) return now;
            info().refresh();
            return null;
        });
        Assert.assertNotNull(tile, "Customer app machine view: the product tile should show " + product + ", it shows " + info().productTile());
    }

    @When("User notes the newest Control Plan Log in the customer app")
    public void userNotesTheNewestControlPlanLogInTheCustomerApp() {
        showInformation();
        info().openMenuItem("Control Plan Logs");
        Assert.assertTrue(logs().isOpen(15), "Customer app: Control Plan Logs did not open");
        newestLog = logs().newestId();
        HmiRunData.put("noted control plan log", String.valueOf(newestLog));
        showInformation();
    }

    /** A resumed run (tools/resume_hmi_scenario.py) goes on from the Control Plan Log the stopped run had noted. */
    @Given("User continues from the Control Plan Log the stopped run had noted")
    public void userContinuesFromTheControlPlanLogTheStoppedRunHadNoted() {
        Assert.assertTrue(HmiRunData.has("noted control plan log"), "The stopped run's data has no noted Control Plan Log to continue from");
        newestLog = Integer.parseInt(HmiRunData.get("noted control plan log"));
    }

    /**
     * A check switched off in the machine's Control Plan writes no Control Plan Log: none of its kind since the newest one
     * noted (user, 2026-11-19: IDLE > Production without the In-Process Quality Check must leave no IPQC log either).
     */
    @Then("the customer app should show no new {string} Control Plan Log")
    public void theCustomerAppShouldShowNoNewControlPlanLog(String typeRaw) {
        final String type = HmiRunData.resolve(typeRaw);
        if (!logs().isOpen(0)) {
            showInformation();
            info().openMenuItem("Control Plan Logs");
            Assert.assertTrue(logs().isOpen(15), "Customer app: Control Plan Logs did not open");
        }
        List<Log> unexpected = logs().logs().stream().filter(l -> l.id() > newestLog && l.type().equals(type)).toList();
        showInformation();
        Assert.assertTrue(unexpected.isEmpty(), "Customer app Control Plan Logs: a new " + type + " log after #" + newestLog
                + ", although " + type + " is off in the machine's Control Plan: " + unexpected);
    }

    /** The Control Plan Log of this check written since the newest one noted; Control Plan Logs is left open on it. */
    private Log newLogOf(String type) {
        Log[] found = {null};
        ElementUtils.waitFor("a new " + type + " Control Plan Log", Duration.ofSeconds(60), Duration.ofSeconds(1), () -> {
            if (!logs().isOpen(0)) {
                showInformation();
                info().openMenuItem("Control Plan Logs");
                if (!logs().isOpen(15)) return null;
            }
            for (Log log : logs().logs()) if (log.id() > newestLog && log.type().equals(type)) found[0] = log;
            if (found[0] == null) {
                showInformation();
            }
            return found[0];
        });
        Assert.assertNotNull(found[0], "Customer app Control Plan Logs: no new " + type + " after #" + newestLog + ". Newest: "
                + (logs().isOpen(0) ? logs().logs() : "(Control Plan Logs did not open)"));
        return found[0];
    }

    @Then("a new Control Plan Log should show {string} on {string} for {string} approved by {string}")
    public void aNewControlPlanLogShouldShow(String typeRaw, String jobSheetRaw, String productRaw, String approverRaw) {
        final String type = HmiRunData.resolve(typeRaw);
        final String jobSheet = HmiRunData.resolve(jobSheetRaw);
        final String product = HmiRunData.resolve(productRaw);
        final String approver = HmiRunData.resolve(approverRaw);
        Log log = newLogOf(type);
        Assert.assertEquals(log.jobSheet(), jobSheet, "Control Plan Log #" + log.id() + ": job sheet");
        Assert.assertEquals(log.product(), product, "Control Plan Log #" + log.id() + ": product");
        Assert.assertEquals(log.approver(), approver, "Control Plan Log #" + log.id() + ": Approved By (name and the Control Plan's approver type)");
        Assert.assertTrue(log.approvedAt().matches("\\d{2} [A-Z][a-z]{2} \\d{2} \\d{2}:\\d{2}"), "Control Plan Log #" + log.id() + ": Approved At reads " + log.approvedAt());
    }

    // ═══════════════════════════════════════════════════════
    //  EVIDENCE SENT FROM THE CUSTOMER APP
    // ═══════════════════════════════════════════════════════

    @When("User uploads a new camera photo as the evidence of the new {string} Control Plan Log in the customer app")
    public void userUploadsANewCameraPhotoAsTheEvidence(String typeRaw) {
        uploadEvidence(HmiRunData.resolve(typeRaw), null);
    }

    @When("User uploads a new camera photo and a new PDF document as the evidence of the new {string} Control Plan Log in the customer app")
    public void userUploadsANewCameraPhotoAndANewPdfDocumentAsTheEvidence(String typeRaw) {
        uploadEvidence(HmiRunData.resolve(typeRaw), EvidencePhoto.documentForThisRun());
    }

    /**
     * Control Plan Logs > the new log of this check > Edit > Check Approval: its header must be the log's, it must ask
     * for exactly the kinds of evidence sent here, and be still on time ("Due in m:ss"). The photo is the HMI's screen at
     * this moment, taken with a fresh camera date (the app refuses screenshots and old photos).
     */
    /** The app's own Check Approval of a new log of this check, when it is open (the app puts it up while the evidence is due). */
    private MachineCheckApprovalPage.Header appCheckApprovalOf(MachineCheckApprovalPage check, String type) {
        if (!check.isOpen(0)) return null;
        MachineCheckApprovalPage.Header header = check.header();
        return header.check().equals(type) && header.id().matches("\\d+") && Integer.parseInt(header.id()) > newestLog ? header : null;
    }

    private void uploadEvidence(String type, String document) {
        EvidencePhoto.Photo photo = EvidencePhoto.forThisRun(() -> login().screenshotImage());
        MachineCheckApprovalPage check = new MachineCheckApprovalPage(AppHooks.getDriver());
        // the app puts this log's Check Approval up by itself while its evidence is due, also while the logs are being
        // opened (run 16, 2026-11-12: closing it to reach the logs only brought it back): every look takes it when it is
        // this check's, and closes it only when it is another check's
        Object[] found = {null};
        ElementUtils.waitFor("a new " + type + " Control Plan Log, or the app's own Check Approval of it", Duration.ofSeconds(60), Duration.ofSeconds(1), () -> {
            MachineCheckApprovalPage.Header own = appCheckApprovalOf(check, type);
            if (own != null) return found[0] = own;
            if (check.isOpen(0)) info().closeCheckApprovalPopup();
            if (!logs().isOpen(0)) {
                showInformation();
                info().openMenuItem("Control Plan Logs");
                if (!logs().isOpen(15)) return null;
            }
            // the list is newest first: the last match is the earliest log of this check after the one noted
            Log fresh = null;
            for (Log log : logs().logs()) if (log.id() > newestLog && log.type().equals(type)) fresh = log;
            if (fresh == null) showInformation();
            return found[0] = fresh;
        });
        Assert.assertNotNull(found[0], "Customer app: no new " + type + " after Control Plan Log #" + newestLog + " - neither the app's own Check Approval of it nor a card in Control Plan Logs");
        MachineCheckApprovalPage.Header header;
        int id;
        if (found[0] instanceof MachineCheckApprovalPage.Header own) {
            header = own;
            id = Integer.parseInt(own.id());
            System.out.println("[App] the app opened Check Approval #" + id + " by itself");
        } else {
            Log log = (Log) found[0];
            logs().openEvidence(log.id());
            header = check.header();
            id = log.id();
            Assert.assertEquals(header.id(), String.valueOf(log.id()), "Check Approval: the log number");
            Assert.assertEquals(header.jobSheet(), log.jobSheet(), "Check Approval #" + id + ": job sheet vs its Control Plan Log");
            Assert.assertEquals(header.product(), log.product(), "Check Approval #" + id + ": product vs its Control Plan Log");
            Assert.assertEquals(header.approver(), log.approver(), "Check Approval #" + id + ": Approved By vs its Control Plan Log");
        }
        System.out.println("[App] Check Approval of #" + id + ": " + header);
        Assert.assertEquals(header.check(), type, "Check Approval #" + id + ": the check");
        Assert.assertEquals(header.machine(), machine(), "Check Approval #" + id + ": machine");
        Assert.assertTrue(header.due().matches("Due in \\d+:\\d{2}"), "Check Approval #" + id + ": the evidence should still be on time, it reads \"" + header.due() + "\"");
        List<String> kinds = document == null ? List.of("IMAGE") : List.of("IMAGE", "DOCUMENT");
        Assert.assertEquals(check.attachmentKinds(), kinds, "Check Approval #" + id + ": the kinds of evidence it asks for");
        Assert.assertEquals(check.imagesAdded(), 0, "Check Approval #" + id + ": images before the upload");
        check.addPhoto(photo);
        Assert.assertEquals(check.imagesAdded(), 1, "Check Approval #" + id + ": images after adding the photo");
        if (document != null) {
            check.addDocument(document);
            Assert.assertEquals(check.documents(), List.of(document), "Check Approval #" + id + ": documents after adding " + document);
        }
        check.submit();
        lastCheckApproval = header;
        // the next new log of the same check is searched after this one (2026-11-19 full run: the Switch Job's In-Process
        // Quality Check evidence went looking for a new log after the one noted at the start and found #530 again, the
        // Idle to Production one already sent; the resumed runs had hidden it, each noting the newest log afresh)
        if (id > newestLog) {
            newestLog = id;
            HmiRunData.put("noted control plan log", String.valueOf(newestLog));
        }
        showInformation();
    }

    private MachineCheckApprovalPage.Header lastCheckApproval;

    /**
     * What the Check Approval popup of the upload above showed (user, 2026-11-12: no visit to Control Plan Logs after the
     * upload - the notifications are its read-back).
     */
    @Then("the customer app Check Approval should have shown the job sheet {string}, the product {string} and the approver {string}")
    public void theCustomerAppCheckApprovalShouldHaveShown(String jobSheetRaw, String productRaw, String approverRaw) {
        Assert.assertNotNull(lastCheckApproval, "No evidence was uploaded in this scenario");
        Assert.assertEquals(lastCheckApproval.jobSheet(), HmiRunData.resolve(jobSheetRaw), "Check Approval #" + lastCheckApproval.id() + ": job sheet");
        Assert.assertEquals(lastCheckApproval.product(), HmiRunData.resolve(productRaw), "Check Approval #" + lastCheckApproval.id() + ": product");
        Assert.assertEquals(lastCheckApproval.approver(), HmiRunData.resolve(approverRaw), "Check Approval #" + lastCheckApproval.id() + ": Approved By");
        Assert.assertTrue(lastCheckApproval.approvedAt().matches("\\d{2} [A-Z][a-z]{2} \\d{2} \\d{2}:\\d{2}"),
                "Check Approval #" + lastCheckApproval.id() + ": Approved At reads " + lastCheckApproval.approvedAt());
    }

    /**
     * The HMI walked back to LOGOFF with its own controls; when a pending Control Plan evidence holds it in SETUP or
     * WAITING, the evidence is sent from the customer app first and the walk is tried again.
     */
    public boolean returnHmiToLogoff() {
        keepManualHealthUpToDate();
        for (int attempt = 0; attempt < 3; attempt++) {
            if (login().returnToLogoff(12)) return true;
            if (login().blockedByManualHealth()) {
                keepManualHealthUpToDate();
            } else if (login().blockedByEvidence()) {
                sendPendingEvidence();
                login().waitUntilGone("Upload the approval image", 5);
            } else {
                return false;
            }
        }
        return login().returnToLogoff(12);
    }

    /**
     * The machine's manual health values must reach the server in their time window, or the HMI stops the machine and
     * refuses actions ("Action required first"), which would break any scenario. When the HMI asks for one (its banner
     * names it, or the popup says a deadline passed), its last value is sent again from the customer app's Upcoming
     * Manual Health, and the HMI's request is waited out.
     */
    public void keepManualHealthUpToDate() {
        String due = login().manualHealthDue();
        boolean blocked = login().shows(HmiLoginPage.ACTION_REQUIRED);
        if (due.isEmpty() && !blocked) return;
        showInformation();
        info().openMenuItem("Upcoming Manual Health");
        MachineManualHealthPage health = new MachineManualHealthPage(AppHooks.getDriver());
        Assert.assertTrue(health.isOpen(15), "Customer app: Upcoming Manual Health did not open");
        if (!due.isEmpty()) {
            health.sendLastValue(due);
        } else {
            // only the popup: every parameter due today
            String today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH));
            for (MachineManualHealthPage.Entry e : health.entries()) {
                if (e.dueDate().equals(today)) health.sendLastValue(e.name());
            }
        }
        showInformation();
        if (login().shows(HmiLoginPage.ACTION_REQUIRED)) login().tap("OK");
        String still = ElementUtils.waitFor("the HMI to take the manual health value", Duration.ofSeconds(30), Duration.ofSeconds(1),
                () -> login().manualHealthDue().isEmpty() ? "" : null);
        if (still == null) System.out.println("[HMI] FINDING: 30 s after the manual health value was sent the HMI still asks for " + login().manualHealthDue());
    }

    /**
     * Clean-up only: the HMI leaves neither SETUP nor WAITING while a Control Plan evidence is pending, so the evidence is
     * sent here - in the Check Approval popup the app opened by itself, or else in the newest Control Plan Log that has
     * no Updated At - with the run's camera photo and, when asked, its evidence PDF.
     */
    public boolean sendPendingEvidence() {
        MachineCheckApprovalPage check = new MachineCheckApprovalPage(AppHooks.getDriver());
        if (!check.isOpen(0)) {
            showInformation();
            info().openMenuItem("Control Plan Logs");
            // the app may put its own Check Approval popup over the list while the evidence is due: either will do
            Log pending = ElementUtils.waitFor("a Control Plan Log without evidence, or the app's Check Approval", Duration.ofSeconds(20), Duration.ofSeconds(1),
                    () -> check.isOpen(0) ? null : logs().logs().stream().filter(l -> l.updatedAt().isEmpty()).findFirst().orElse(null));
            if (!check.isOpen(0)) {
                if (pending == null) {
                    // the HMI's "Upload the approval image" is a message that stays until OK: the evidence it asked for can
                    // have arrived after it opened (run 18 clean-up, 2026-11-13: log #382 had its evidence a minute earlier)
                    System.out.println("[App] no Control Plan Log waits for evidence (" + logs().logs() + "): nothing to send");
                    showInformation();
                    return false;
                }
                logs().openEvidence(pending.id());
            }
        }
        MachineCheckApprovalPage.Header header = check.header();
        System.out.println("[App] sending the pending evidence of Control Plan Log #" + header.id() + " (" + header.check() + ", " + header.due() + ") so the HMI can leave");
        List<String> kinds = check.attachmentKinds();
        if (kinds.contains("IMAGE") && check.imagesAdded() < 1) check.addPhoto(EvidencePhoto.forThisRun(() -> login().screenshotImage()));
        if (kinds.contains("DOCUMENT") && check.documents().isEmpty()) check.addDocument(EvidencePhoto.documentForThisRun());
        check.submit();
        showInformation();
        return true;
    }
}
