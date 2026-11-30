package StepDefinitions.insights.machines;

import java.time.Duration;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.testng.Assert;

import hmi.HmiRunData;
import hooks.AppHooks;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pageObject.hmi.HmiConversionPage;
import pageObject.hmi.HmiEvidencePopup;
import pageObject.hmi.HmiLoginPage;
import pageObject.hmi.HmiProductSetupPage;
import pageObject.hmi.HmiRawMaterialPage;
import pageObject.hmi.HmiRejectionEntryPage;
import pageObject.hmi.HmiScrapEntryPage;
import pageObject.hmi.HmiSetupCompletedPage;
import pageObject.hmi.HmiWaitingPage;
import pageObject.insights.machines.MachineInformationPage;
import pageObject.insights.machines.MachineInformationPage.EntryCard;
import pageObject.insights.machines.ProductionPlanControlPlanPage;
import pageObject.insights.machines.ProductionPlanViewPage;
import reporting.SoftFailures;
import utilities.ElementUtils;

/**
 * From the approved setup verification to production on the HMI: the raw materials, the evidence popups, the first
 * piece approval's scrap entry, rejection entry and conversion value, "Setup Completed!", WAITING, and Exit Production
 * with its own scrap and rejection entries - each read back in the customer app (the Scrap and Rejection cards of the
 * machine view; notifications and Control Plan Logs have their own steps).
 */
public class SetupToProductionSteps extends HmiFlowSteps {

    private static final String APP_CARD_TIME = "\\d{2} [A-Z][a-z]{2} \\d{2} \\d{2}:\\d{2}";

    /**
     * How long a new Scrap or Rejection card may take to show in the machine view. Usually 13-16 s after the HMI entry
     * (runs 10-14), but on 2026-11-13 the manual entries' cards came 95-200 s (run 19), 102 s (run 22) and 180-240 s
     * (run 23) after them, their notifications on time and the HMI's MQTT outbox empty: the card must still come, only
     * later; past APP_WAIT_SECS it is a FINDING (F-W7).
     */
    private static final int CARD_WAIT_SECS = 300;

    private final Set<String> notedScrapCards = new HashSet<>();
    private final Set<String> notedRejectionCards = new HashSet<>();

    // ═══════════════════════════════════════════════════════
    //  THE MACHINE'S CONTROL PLAN, SET BY EACH SCENARIO
    // ═══════════════════════════════════════════════════════

    /**
     * The checks' positions as last read or saved in this run. Only the automation changes this test machine's Control
     * Plan, so the run's test data step reads every check in one visit and the Control Plan steps answer from here.
     */
    private static final Map<String, Boolean> KNOWN_CHECKS = new java.util.LinkedHashMap<>();

    /** What the run's test data step read on its one visit to the machine's Control Plan. */
    static void rememberControlPlan(Map<String, Boolean> checks) {
        KNOWN_CHECKS.putAll(checks);
        System.out.println("[App] machine Control Plan: " + KNOWN_CHECKS);
    }

    /** Each check's summary line as read on that one visit ("... · By Role · With evidence"). */
    private static final Map<String, String> KNOWN_SUMMARIES = new HashMap<>();

    static String knownSummary(String check) {
        return KNOWN_SUMMARIES.get(check);
    }

    /** Every check's summary as last read, in screen order. */
    static Map<String, String> knownSummaries() {
        return new java.util.LinkedHashMap<>(KNOWN_SUMMARIES);
    }

    /** Whether the check was on when the machine's Control Plan was last read or set. */
    static boolean knownOn(String check) {
        return Boolean.TRUE.equals(KNOWN_CHECKS.get(check));
    }

    /**
     * The one visit to the machine's Control Plan (user, 2026-11-17: "avoid reopening screens and repeating validations
     * already completed"): every check's switch and summary read in one walk down the screen, then left. The Control
     * Plan steps, the In-Process Quality Check evidence step and the run's test data (the Setup Verification approver
     * type) answer from what was read here.
     */
    static void readMachineControlPlan(MachineInformationPage info) {
        info.openControlPlan();
        ProductionPlanControlPlanPage plan = new ProductionPlanControlPlanPage(AppHooks.getDriver());
        ProductionPlanControlPlanPage.MachineControlPlan read = plan.machineControlPlanAll();
        // every entry check (its summary counts mandatory events: Scrap Entry, Rejection Entry, any the app adds) gets every
        // event on and mandated here, on the same visit, from the bottom up (the walk ended at the last check), and the
        // Control Plan is saved only when something was switched (a check switched off has no events)
        boolean switched = false;
        List<String> bottomUp = new java.util.ArrayList<>(read.on().keySet());
        java.util.Collections.reverse(bottomUp);
        for (String check : bottomUp) {
            String summary = read.summaries().getOrDefault(check, "");
            if (!Boolean.TRUE.equals(read.on().get(check)) || !summary.contains("mandatory")) continue;
            // a summary "N of N events · N mandatory" already shows every event on and mandated: its popup adds nothing
            // (run 53, 2026-11-18: the tap opening Rejection Entry's right after Scrap Entry's closed was dropped twice).
            // Scrap Entry's popup is still read - the run needs its events one by one (SCRAP_EVENTS).
            if (!check.equals("Scrap Entry") && everyEventMandated(summary)) {
                System.out.println("[App] machine Control Plan, " + check + " reads \"" + summary + "\": every event on and mandated, its events popup not opened");
                continue;
            }
            switched |= everyEventAndMandateOn(check);
        }
        if (switched) new pageObject.insights.machines.ProductionPlanMachineControlPlanPage(AppHooks.getDriver()).save();
        else plan.leaveMachineControlPlan();
        rememberControlPlan(read.on());
        KNOWN_SUMMARIES.putAll(read.summaries());
        System.out.println("[App] machine Control Plan summaries: " + KNOWN_SUMMARIES);
    }

    /**
     * Scrap Entry's events as the machine's Control Plan sets them (controlPlan_enableToggle_SCRAP_<event> and
     * controlPlan_mandateToggle_SCRAP_<event> -> on), read once on the same visit: whether the HMI may let a scrap entry
     * be skipped follows its event's Mandate Entry (2026-11-17: the Switch Job's Product Change entry offered "Skip").
     */
    private static final Map<String, Boolean> SCRAP_EVENTS = new HashMap<>();

    /**
     * Every event of the check enabled and every Mandate Entry on (user, 2026-11-17: "all Control Plans enabled" - Scrap
     * Entry's Product Change was left not mandated and the run went on): read in the check's events popup, any switch
     * that is off switched on, read back, the popup closed. True when something was switched (the caller saves).
     */
    private static boolean everyEventAndMandateOn(String check) {
        pageObject.insights.machines.ProductionPlanMachineControlPlanPage events = new pageObject.insights.machines.ProductionPlanMachineControlPlanPage(AppHooks.getDriver());
        events.openEvents(check);
        Map<String, Boolean> states = events.eventStates(check);
        List<String> off = states.entrySet().stream().filter(e -> !e.getValue()).map(Map.Entry::getKey).toList();
        boolean switched = !off.isEmpty();
        if (switched) {
            System.out.println("[App] machine Control Plan: switching on " + off + " of " + check);
            events.setAllEvents(check, true, true, new java.util.LinkedHashMap<>());
            states = events.eventStates(check);
            List<String> stillOff = states.entrySet().stream().filter(e -> !e.getValue()).map(Map.Entry::getKey).toList();
            Assert.assertTrue(stillOff.isEmpty(), "Customer app machine Control Plan: " + check + " events still off after switching every event and Mandate Entry on: " + stillOff);
        }
        if (check.equals("Scrap Entry")) SCRAP_EVENTS.putAll(states);
        events.closeEvents();
        System.out.println("[App] machine Control Plan, " + check + " events: " + states);
        return switched;
    }

    /** "7 of 7 events · 7 mandatory · ...": every event enabled and every one mandated. */
    static boolean everyEventMandated(String summary) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+) of (\\d+) events " + java.util.regex.Pattern.quote(DOT) + " (\\d+) mandatory").matcher(summary);
        return m.find() && m.group(1).equals(m.group(2)) && m.group(2).equals(m.group(3));
    }

    /** "Product Change" -> product_change: the event's part of the Control Plan's toggle ids. */
    public static String eventKey(String event) {
        // the one event whose id is not its caption (controlPlan_enableToggle_SCRAP_product_setup)
        if (event.trim().equals("Setup to Production")) return "product_setup";
        return event.trim().toLowerCase(java.util.Locale.ROOT).replaceAll("\\s+", "_");
    }

    /**
     * The machine's Control Plan as the scenario has just set it step by step (its Control Plan screen open), read in one
     * walk and remembered for the steps that follow: every check's switch and summary, and Scrap Entry's events with
     * their Mandate Entry. Nothing is switched here, so what the scenario set (an optional entry, a check off) is what the
     * HMI and customer app steps expect; the Control Plan is then left without saving.
     */
    @When("User notes the machine's Control Plan settings and closes it")
    public void userNotesTheMachinesControlPlanAndLeavesIt() {
        ProductionPlanControlPlanPage plan = new ProductionPlanControlPlanPage(AppHooks.getDriver());
        ProductionPlanControlPlanPage.MachineControlPlan read = plan.machineControlPlanAll();
        Map<String, Boolean> scrapEvents = new java.util.LinkedHashMap<>();
        if (Boolean.TRUE.equals(read.on().get("Scrap Entry"))) {
            pageObject.insights.machines.ProductionPlanMachineControlPlanPage events = new pageObject.insights.machines.ProductionPlanMachineControlPlanPage(AppHooks.getDriver());
            events.openEvents("Scrap Entry");
            scrapEvents.putAll(events.eventStates("Scrap Entry"));
            events.closeEvents();
        }
        plan.leaveMachineControlPlan();
        KNOWN_CHECKS.clear();
        KNOWN_CHECKS.putAll(read.on());
        KNOWN_SUMMARIES.clear();
        KNOWN_SUMMARIES.putAll(read.summaries());
        SCRAP_EVENTS.clear();
        SCRAP_EVENTS.putAll(scrapEvents);
        System.out.println("[App] machine Control Plan as set: " + KNOWN_CHECKS + " " + KNOWN_SUMMARIES + (scrapEvents.isEmpty() ? "" : " Scrap Entry events " + scrapEvents));
    }

    /**
     * Every check the machine's Control Plan lists - read off the screen, so a check the app adds is covered without a
     * feature change (user, 2026-11-18) - is switched on and read back.
     */
    @Given("every check of the machine's Control Plan is switched on")
    public void everyCheckOfTheMachinesControlPlanIsSwitchedOn() {
        if (KNOWN_CHECKS.isEmpty()) {
            showInformation();
            readMachineControlPlan(info());
        }
        Assert.assertFalse(KNOWN_CHECKS.isEmpty(), "Customer app machine Control Plan: no checks found on the screen");
        System.out.println("[App] machine Control Plan checks on the screen: " + KNOWN_CHECKS.keySet());
        for (String check : new java.util.ArrayList<>(KNOWN_CHECKS.keySet())) theMachinesControlPlanHasSwitched(check, "on");
    }

    /**
     * Machine view > ⋮ > Action Menus > Control Plan: the check is switched to the position the scenario needs (saved
     * with Done) and read back. User, 2026-11-12: the machine and the HMI are for testing only, so nothing is put back
     * afterwards - every scenario sets the checks it depends on at its start.
     */
    @Given("the machine's Control Plan has {string} switched {word}")
    public void theMachinesControlPlanHasSwitched(String checkRaw, String state) {
        final String check = HmiRunData.resolve(checkRaw);
        Assert.assertTrue(state.equals("on") || state.equals("off"), "Test setup problem: switched \"" + state + "\", expected on or off");
        boolean on = state.equals("on");
        if (KNOWN_CHECKS.isEmpty()) {
            showInformation();
            readMachineControlPlan(info());
        }
        Assert.assertTrue(KNOWN_CHECKS.containsKey(check), "Customer app machine Control Plan: no check \"" + check + "\"; the screen lists " + KNOWN_CHECKS.keySet());
        if (KNOWN_CHECKS.containsKey(check) && KNOWN_CHECKS.get(check) == on) return;
        showInformation();
        ProductionPlanControlPlanPage plan = new ProductionPlanControlPlanPage(AppHooks.getDriver());
        info().openControlPlan();
        System.out.println("[App] machine Control Plan: switching " + check + " " + state);
        KNOWN_CHECKS.remove(check);
        plan.setMachineCheck(check, on);
        info().openControlPlan();
        boolean now = plan.isMachineCheckOn(check);
        plan.leaveMachineControlPlan();
        Assert.assertEquals(now, on, "Customer app machine Control Plan: " + check + " after switching it " + state + " and Done");
        KNOWN_CHECKS.put(check, now);
    }

    /**
     * The check's summary line on the machine's Control Plan must ask for evidence ("2 of 2 events · Reminder at 30 pcs,
     * stops at 40 pcs · By Role · With evidence" on Quick QA, 2026-11-12); kept as <name summary> for the defect message
     * when the HMI does not ask for it.
     */
    @Given("the machine's Control Plan summary of {string} should ask for evidence")
    public void theMachinesControlPlanSummaryOfShouldAskForEvidence(String checkRaw) {
        final String check = HmiRunData.resolve(checkRaw);
        if (knownSummary(check) == null) {
            showInformation();
            readMachineControlPlan(info());
        }
        String summary = knownSummary(check);
        Assert.assertTrue(summary.contains("With evidence"), "Customer app machine Control Plan: " + check + " should ask for evidence (\"With evidence\"), its summary reads \"" + summary + "\"");
        HmiRunData.put(check + " summary", summary);
    }

    // ═══════════════════════════════════════════════════════
    //  RAW MATERIALS
    // ═══════════════════════════════════════════════════════

    @Then("the HMI raw materials should be open with nothing selected yet")
    public void theHmiRawMaterialsShouldBeOpenWithNothingSelectedYet() {
        HmiRawMaterialPage rm = new HmiRawMaterialPage();
        Assert.assertTrue(rm.isOpen(15), "HMI: \"" + HmiRawMaterialPage.TITLE + "\" did not open." + hmiSeen());
        Assert.assertEquals(rm.subtitle(), "Add raw materials, or pick existing serials \u2014 used ones are locked.", "HMI raw materials: the line under the title");
        Assert.assertTrue(login().shows("Add New Raw Material"), "HMI raw materials: no \"Add New Raw Material\"." + hmiSeen());
        Assert.assertEquals(rm.count("SELECTED"), -1, "HMI raw materials: a SELECTED section before anything is picked." + hmiSeen());
        List<String> available = availableOrNewSerial(rm);
        Assert.assertEquals(rm.count("AVAILABLE"), available.size(), "HMI raw materials: the AVAILABLE count vs the cards " + available);
        Assert.assertTrue(login().steadyEnabledState("Continue", false), "HMI raw materials: Continue should be disabled before a serial is picked." + hmiSeen());
    }

    /**
     * The AVAILABLE raw material cards of the open raw materials screen (the setup's or Switch Job's), once they show. When
     * the HMI offers none because every serial sits under USED, that is F26 (user, 2026-11-12: a serial moves to USED only
     * once it is 100% used, and the machine has produced nothing on these): the defect is recorded with the screens and the
     * scenario goes on the way an operator would - a new serial is added, and it becomes the run's <serial>.
     */
    static List<String> availableOrNewSerial(HmiRawMaterialPage rm) {
        // the cards come a moment after the screen (longer on a just-registered HMI)
        List<String> available = ElementUtils.waitFor("the AVAILABLE raw materials", Duration.ofSeconds(10), Duration.ofMillis(400),
                () -> rm.available().isEmpty() ? null : rm.available());
        if (available == null && !rm.allInUseNote().isEmpty()) {
            SoftFailures.record("HMI raw materials offer nothing AVAILABLE (\"" + rm.allInUseNote() + "\") while the job sheet's serial(s) "
                    + rm.used() + " sit under USED although the machine produced nothing on them (a serial moves to USED only when 100% used) - F26");
            String serial = newSerial();
            rm.addNewSerial(serial, "100");
            HmiRunData.put("serial", serial);
            available = rm.available();
        }
        Assert.assertTrue(available != null && !available.isEmpty(), "HMI raw materials: nothing AVAILABLE for the job sheet within 10 s"
                + (rm.allInUseNote().isEmpty() ? "" : " (\"" + rm.allInUseNote() + "\")") + ". The HMI showed: " + new HmiLoginPage().visibleTexts());
        return available;
    }

    /** The first AVAILABLE serial on the raw materials screen that is open: the setup's, or Switch Job's popup. */
    @When("User selects the first available raw material on the HMI")
    public void userSelectsTheFirstAvailableRawMaterialOnTheHmi() {
        HmiRunData.put("raw material", HmiRawMaterialPage.current().selectFirstAvailable());
    }

    @Then("the HMI raw materials should show {string} selected")
    public void theHmiRawMaterialsShouldShowSelected(String rawMaterialRaw) {
        final String rawMaterial = HmiRunData.resolve(rawMaterialRaw);
        HmiRawMaterialPage rm = new HmiRawMaterialPage();
        Assert.assertEquals(rm.selected(), List.of(rawMaterial), "HMI raw materials: SELECTED cards");
        Assert.assertEquals(rm.count("SELECTED"), 1, "HMI raw materials: the SELECTED count");
        Assert.assertTrue(login().steadyEnabledState("Continue", true), "HMI raw materials: Continue should be enabled once a serial is picked." + hmiSeen());
    }

    @Then("the HMI SETUP raw materials should show {string} on the serial {string}")
    public void theHmiSetupRawMaterialsShouldShowOnTheSerial(String rawMaterialRaw, String serialRaw) {
        final String rawMaterial = HmiRunData.resolve(rawMaterialRaw);
        final String serial = HmiRunData.resolve(serialRaw);
        HmiProductSetupPage setup = new HmiProductSetupPage();
        List<List<String>> rows = ElementUtils.waitFor("the RAW MATERIALS block on SETUP", Duration.ofSeconds(10), Duration.ofMillis(300),
                () -> setup.rawMaterialRows().isEmpty() ? null : setup.rawMaterialRows());
        Assert.assertNotNull(rows, "HMI SETUP: no RAW MATERIALS block after the raw materials." + hmiSeen());
        Assert.assertEquals(rows.size(), 1, "HMI SETUP RAW MATERIALS rows " + rows);
        Assert.assertEquals(rows.get(0).get(0), rawMaterial, "HMI SETUP RAW MATERIALS: the raw material");
        Assert.assertTrue(rows.get(0).get(1).matches(Pattern.quote(serial) + " " + DOT + " \\d+(\\.\\d+)? \\S+"),
                "HMI SETUP RAW MATERIALS: expected \"" + serial + " " + DOT + " <quantity> <unit>\", it reads \"" + rows.get(0).get(1) + "\"");
    }

    // ═══════════════════════════════════════════════════════
    //  EVIDENCE POPUPS
    // ═══════════════════════════════════════════════════════

    @Then("the HMI {string} popup should ask for {string} with its countdown running")
    public void theHmiPopupShouldAskForWithItsCountdownRunning(String titleRaw, String asksRaw) {
        final String title = HmiRunData.resolve(titleRaw);
        final List<String> asks = Arrays.asList(HmiRunData.resolve(asksRaw).split(" and "));
        HmiEvidencePopup popup = new HmiEvidencePopup(title);
        Assert.assertTrue(popup.isOpen(15), "HMI: no \"" + title + "\" popup." + hmiSeen());
        Assert.assertEquals(popup.instruction(), "Upload ALL of the following in the APMS app. This updates automatically once everything is received, or tap Refresh.",
                "HMI " + title + ": the instruction");
        Assert.assertEquals(popup.asks(), asks, "HMI " + title + ": what it asks for");
        int first = popup.countdownSeconds();
        Assert.assertTrue(first > 0, "HMI " + title + ": no countdown." + hmiSeen());
        Integer later = ElementUtils.waitFor("the " + title + " countdown to go down", Duration.ofSeconds(4), Duration.ofMillis(300),
                () -> popup.countdownSeconds() >= 0 && popup.countdownSeconds() < first ? popup.countdownSeconds() : null);
        Assert.assertNotNull(later, "HMI " + title + ": the countdown stayed at " + first + " s");
        Assert.assertTrue(popup.offers("Refresh"), "HMI " + title + ": no Refresh." + hmiSeen());
    }

    @Then("the HMI {string} popup should offer {string}")
    public void theHmiPopupShouldOffer(String titleRaw, String buttonRaw) {
        final String title = HmiRunData.resolve(titleRaw);
        final String button = HmiRunData.resolve(buttonRaw);
        Assert.assertTrue(new HmiEvidencePopup(title).offers(button), "HMI " + title + ": no \"" + button + "\"." + hmiSeen());
    }

    @Then("the HMI {string} popup should not offer {string}")
    public void theHmiPopupShouldNotOffer(String titleRaw, String buttonRaw) {
        final String title = HmiRunData.resolve(titleRaw);
        final String button = HmiRunData.resolve(buttonRaw);
        Assert.assertFalse(new HmiEvidencePopup(title).offers(button), "HMI " + title + ": should not offer \"" + button + "\"." + hmiSeen());
    }

    @Then("the HMI {string} popup should close by itself")
    public void theHmiPopupShouldCloseByItself(String titleRaw) {
        final String title = HmiRunData.resolve(titleRaw);
        Assert.assertTrue(new HmiEvidencePopup(title).isClosed(90), "HMI: \"" + title + "\" is still open 90 s after the customer app sent the evidence." + hmiSeen());
    }

    // ═══════════════════════════════════════════════════════
    //  SCRAP ENTRY
    // ═══════════════════════════════════════════════════════

    private HmiScrapEntryPage scrap() {
        return new HmiScrapEntryPage();
    }

    /**
     * The scrap entry of an event whose Mandate Entry the machine's Control Plan decides (Product Change, Operator Change,
     * Product Setup): mandated - one disabled "At least one scrap entry is required"; not mandated - "Skip" (enabled)
     * left of a disabled "Submit Scrap" (HMI 2.0.8.2, 2026-11-17). The event must be enabled for the HMI to ask at all.
     */
    @Then("the HMI scrap entry should be open with nothing entered, asked because of {string}")
    public void theHmiScrapEntryShouldBeOpenWithNothingEnteredAskedBecauseOf(String eventRaw) {
        final String event = HmiRunData.resolve(eventRaw);
        Assert.assertFalse(SCRAP_EVENTS.isEmpty(), "The machine's Control Plan Scrap Entry events were not read before this check");
        String enable = "controlPlan_enableToggle_SCRAP_" + eventKey(event), mandate = "controlPlan_mandateToggle_SCRAP_" + eventKey(event);
        Assert.assertEquals(SCRAP_EVENTS.get(enable), Boolean.TRUE, "Customer app machine Control Plan: Scrap Entry's event \"" + event
                + "\" should be enabled for the HMI to ask for scrap at it; the events read: " + SCRAP_EVENTS);
        Assert.assertTrue(SCRAP_EVENTS.containsKey(mandate), "Customer app machine Control Plan: Scrap Entry's event \"" + event + "\" has no Mandate Entry switch; the events read: " + SCRAP_EVENTS);
        // WAITING's Scrap button (Manual Button) is mandatory by design whatever its Mandate Entry says: the operator
        // closes it with its X when there is nothing to enter (user, 2026-11-20 - F28 withdrawn)
        boolean mandated = event.equals("Manual Button") || SCRAP_EVENTS.get(mandate);
        HmiScrapEntryPage scrap = scrapOpenWithNothingEntered();
        List<String> expected = mandated ? List.of("At least one scrap entry is required (disabled)") : List.of("Skip (enabled)", "Submit Scrap (disabled)");
        Assert.assertEquals(scrap.bottomButtonStates(), expected, "HMI scrap entry for \"" + event + "\" with nothing entered: its buttons, the machine's Control Plan "
                + (mandated ? "mandating" : "not mandating") + " that event's scrap entry");
    }

    @Then("the HMI scrap entry should be open with nothing entered")
    public void theHmiScrapEntryShouldBeOpenWithNothingEntered() {
        HmiScrapEntryPage scrap = scrapOpenWithNothingEntered();
        Assert.assertEquals(scrap.button(), "At least one scrap entry is required", "HMI scrap entry: the button with nothing entered");
        Assert.assertFalse(scrap.buttonEnabled(), "HMI scrap entry: the button should be disabled with nothing entered");
    }

    /** Open, every scrap card shown with "Unit:", "0 of N entered" and nothing in any field. */
    private HmiScrapEntryPage scrapOpenWithNothingEntered() {
        HmiScrapEntryPage scrap = scrap();
        Assert.assertTrue(scrap.isOpen(15), "HMI: the scrap entry did not open." + hmiSeen());
        // the cards come a moment after the title (longer on a just-registered HMI), one by one as their pictures load
        List<String> scraps = scrap.scrapsOnceAllShown(10);
        Assert.assertFalse(scraps.isEmpty(), "HMI scrap entry lists no scrap within 10 s." + hmiSeen());
        Assert.assertEquals(scrap.subtitle(), "Record scrap quantities for this product " + DOT + " 0 of " + scraps.size() + " entered",
                "HMI scrap entry: the line under the title (scraps " + scraps + ")");
        for (String s : scraps) {
            Assert.assertEquals(scrap.value(s), "", "HMI scrap entry: " + s + " before anything is entered");
            Assert.assertFalse(scrap.unit(s).isEmpty(), "HMI scrap entry: " + s + " shows no \"Unit:\"." + hmiSeen());
        }
        return scrap;
    }

    @Then("the HMI scrap entry should have a close X")
    public void theHmiScrapEntryShouldHaveACloseX() {
        Assert.assertTrue(scrap().hasClose(), "HMI scrap entry: no close X." + hmiSeen());
    }

    @Then("the HMI scrap entry should have no close X")
    public void theHmiScrapEntryShouldHaveNoCloseX() {
        Assert.assertFalse(scrap().hasClose(), "HMI scrap entry: a close X where the entry cannot be skipped." + hmiSeen());
    }

    private static final Random RANDOM = new Random();

    /** User, 2026-11-12: a random quantity (2 to 9) each time, kept as <scrap qty> for the checks that follow. */
    @When("User enters a random quantity for the first scrap on the HMI")
    public void userEntersARandomQuantityForTheFirstScrapOnTheHmi() {
        String quantity = String.valueOf(2 + RANDOM.nextInt(8));
        HmiRunData.put("scrap qty", quantity);
        userEntersForTheFirstScrapOnTheHmi(quantity);
    }

    /** A random number of pieces (2 to 9) each time, kept as <rejected pcs> for the checks that follow. */
    @When("User enters a random number of pieces for the first rejection reason on the HMI")
    public void userEntersARandomNumberOfPiecesForTheFirstRejectionReasonOnTheHmi() {
        String pieces = String.valueOf(2 + RANDOM.nextInt(8));
        HmiRunData.put("rejected pcs", pieces);
        userEntersPiecesForTheFirstRejectionReasonOnTheHmi(pieces);
    }

    @When("User enters {string} for the first scrap on the HMI")
    public void userEntersForTheFirstScrapOnTheHmi(String valueRaw) {
        final String value = HmiRunData.resolve(valueRaw);
        HmiScrapEntryPage scrap = scrap();
        String first = scrap.scraps().get(0);
        HmiRunData.put("scrap", first);
        HmiRunData.put("scrap unit", scrap.unit(first));
        scrap.enter(first, value);
    }

    @Then("the HMI scrap entry should show {string} for {string} with 1 entered")
    public void theHmiScrapEntryShouldShowForWith1Entered(String valueRaw, String scrapRaw) {
        final String value = HmiRunData.resolve(valueRaw);
        final String name = HmiRunData.resolve(scrapRaw);
        HmiScrapEntryPage scrap = scrap();
        hmiTickedAnotherScrap = false;
        Assert.assertEquals(scrap.value(name), value, "HMI scrap entry: " + name);
        List<String> scraps = scrap.scraps();
        String expected = "Record scrap quantities for this product " + DOT + " 1 of " + scraps.size() + " entered";
        String shown = scrap.subtitle();
        if (!shown.equals(expected)) {
            // Run 51 (2026-11-17, HMI 2.0.8.2, the second product's Production To Setup entry): "2 of 8 entered" after one
            // quantity - the card next to it ("reject grams") was ticked with an empty field although no tap went near it.
            // Kept as a finding for the user to confirm only when it is provable: every other field is empty.
            List<String> filled = new java.util.ArrayList<>();
            for (String s : scraps) if (!s.equals(name) && !scrap.value(s).isEmpty()) filled.add(s);
            Assert.assertTrue(filled.isEmpty() && shown.matches(java.util.regex.Pattern.quote("Record scrap quantities for this product " + DOT + " ")
                            + "[2-9] of " + scraps.size() + " entered"),
                    "HMI scrap entry: the line under the title expected [" + expected + "] but found [" + shown + "]"
                    + (filled.isEmpty() ? "" : "; other scraps hold quantities: " + filled));
            SoftFailures.record("HMI scrap entry " + name + " = " + value + " and every other field empty, yet the line under the title reads \""
                    + shown + "\" (expected \"" + expected + "\") - the HMI counts a card it ticked by itself as entered (docs/HMI_PRODUCTION_FLOW_DEFECTS.md F27)");
            hmiTickedAnotherScrap = true;
        }
    }

    /**
     * Set when the scrap entry just checked had a card the HMI ticked by itself (the FINDING above). Run 63 (2026-11-18):
     * that card was saved too, with the same number in its own unit ("2 Kg · 2 g" for Process Scrap 2 Kg), so the card
     * and details checks of this entry record the extra scrap as an app defect and check everything else.
     */
    private boolean hmiTickedAnotherScrap;

    @Then("the HMI scrap entry button should read {string}")
    public void theHmiScrapEntryButtonShouldRead(String labelRaw) {
        final String label = HmiRunData.resolve(labelRaw);
        // a passing HMI toast sits in the button's row for a moment (resume run, 2026-11-18: "Manual Update Alert
        // updated" read as the button): the button is read once the row shows a label again, up to 6 s
        String shown = ElementUtils.waitFor("the HMI scrap entry button to read " + label, Duration.ofSeconds(6), Duration.ofMillis(300),
                () -> label.equals(scrap().button()) ? label : null);
        Assert.assertEquals(shown != null ? shown : scrap().button(), label, "HMI scrap entry: the button");
        Assert.assertTrue(scrap().buttonEnabled(), "HMI scrap entry: \"" + label + "\" should be enabled");
    }

    // ═══════════════════════════════════════════════════════
    //  REJECTION ENTRY
    // ═══════════════════════════════════════════════════════

    private HmiRejectionEntryPage rejection() {
        return new HmiRejectionEntryPage();
    }

    @Then("the HMI rejection entry should be open for {string}, asked because of {string}, marked {string}, with nothing entered")
    public void theHmiRejectionEntryShouldBeOpen(String productRaw, String eventRaw, String markRaw) {
        final String product = HmiRunData.resolve(productRaw);
        final String event = HmiRunData.resolve(eventRaw);
        final String mark = HmiRunData.resolve(markRaw);
        HmiRejectionEntryPage rejection = rejection();
        Assert.assertTrue(rejection.isOpen(15), "HMI: the rejection entry did not open." + hmiSeen());
        Assert.assertEquals(rejection.event(), event, "HMI rejection entry: \"Asked because of\"");
        Assert.assertTrue(login().shows("Enter the rejected quantity for each reason."), "HMI rejection entry: no instruction line." + hmiSeen());
        Assert.assertEquals(rejection.titleRow(), List.of(product, mark), "HMI rejection entry: the labels right of its title");
        // the cards come one by one as their pictures load
        List<String> reasons = rejection.reasonsOnceAllShown(10);
        Assert.assertFalse(reasons.isEmpty(), "HMI rejection entry lists no reason within 10 s." + hmiSeen());
        for (String r : reasons) Assert.assertEquals(rejection.value(r), "Tap to enter", "HMI rejection entry: " + r + " before anything is entered");
        Assert.assertEquals(rejection.totals(), List.of("0 pcs rejected", "0 of " + reasons.size() + " reasons"), "HMI rejection entry: the totals");
        // "Mandatory": one disabled "Enter at least one rejection"; "Optional": a disabled "Submit Rejection" right of "Skip"
        String button = mark.equals("Optional") ? "Submit Rejection" : "Enter at least one rejection";
        Assert.assertEquals(rejection.button(), button, "HMI rejection entry marked \"" + mark + "\": the button with nothing entered");
        Assert.assertFalse(rejection.buttonEnabled(), "HMI rejection entry: the button should be disabled with nothing entered");
    }

    @Then("the HMI rejection entry should have a close X")
    public void theHmiRejectionEntryShouldHaveACloseX() {
        Assert.assertTrue(rejection().hasClose(), "HMI rejection entry: no close X." + hmiSeen());
    }

    @Then("the HMI rejection entry should have no close X")
    public void theHmiRejectionEntryShouldHaveNoCloseX() {
        Assert.assertFalse(rejection().hasClose(), "HMI rejection entry: a close X where the entry cannot be skipped." + hmiSeen());
    }

    @When("User enters {string} pieces for the first rejection reason on the HMI")
    public void userEntersPiecesForTheFirstRejectionReasonOnTheHmi(String piecesRaw) {
        final String pieces = HmiRunData.resolve(piecesRaw);
        HmiRejectionEntryPage rejection = rejection();
        String first = rejection.reasons().get(0);
        HmiRunData.put("rejection reason", first);
        rejection.enter(first, pieces);
    }

    @Then("the HMI rejection entry should show {string} for {string} and total {string} with 1 reason entered")
    public void theHmiRejectionEntryShouldShowForAndTotal(String piecesRaw, String reasonRaw, String totalRaw) {
        final String pieces = HmiRunData.resolve(piecesRaw);
        final String reason = HmiRunData.resolve(reasonRaw);
        final String total = HmiRunData.resolve(totalRaw);
        HmiRejectionEntryPage rejection = rejection();
        Assert.assertEquals(rejection.value(reason), pieces, "HMI rejection entry: " + reason);
        Assert.assertEquals(rejection.totals(), List.of(total, "1 of " + rejection.reasons().size() + " reasons"), "HMI rejection entry: the totals");
        Assert.assertEquals(rejection.button(), "Submit Rejection", "HMI rejection entry: the button once a rejection is entered");
        Assert.assertTrue(rejection.buttonEnabled(), "HMI rejection entry: Submit Rejection should be enabled");
    }

    // ═══════════════════════════════════════════════════════
    //  CONVERSION VALUE
    // ═══════════════════════════════════════════════════════

    @Then("the HMI conversion value should be open for {string} with its current value in the field")
    public void theHmiConversionValueShouldBeOpenFor(String productRaw) {
        final String product = HmiRunData.resolve(productRaw);
        HmiConversionPage conversion = new HmiConversionPage();
        Assert.assertTrue(conversion.isOpen(15), "HMI: \"" + HmiConversionPage.TITLE + "\" did not open." + hmiSeen());
        Assert.assertEquals(conversion.subtitle(), "Confirm or correct the conversion value for " + product + " before approval.", "HMI conversion value: the line under the title");
        Matcher current = Pattern.compile("(\\d+(?:\\.\\d+)?) (\\S.*)").matcher(conversion.current());
        Assert.assertTrue(current.matches(), "HMI conversion value: CURRENT CONVERSION reads \"" + conversion.current() + "\"");
        HmiRunData.put("conversion", current.group(1));
        HmiRunData.put("conversion unit", current.group(2));
        Assert.assertEquals(conversion.value(), current.group(1), "HMI conversion value: the field vs CURRENT CONVERSION " + conversion.current());
        Assert.assertTrue(conversion.hasClose(), "HMI conversion value: no close X." + hmiSeen());
        Assert.assertTrue(login().steadyEnabledState("Approve", true), "HMI conversion value: Approve should be enabled." + hmiSeen());
    }

    /**
     * The conversion value without a First Piece Approval (it is off in the machine's Control Plan): after Start
     * Production's entries, "Confirm or correct the conversion value for <product>." with the current value in the field
     * and the button that ends the setup ("Complete", 2026-11-19), no approval after it.
     */
    @Then("the HMI conversion value should be open for {string} with its current value in the field and {string} to finish the setup")
    public void theHmiConversionValueShouldBeOpenForWithItsButton(String productRaw, String buttonRaw) {
        final String product = HmiRunData.resolve(productRaw);
        final String button = HmiRunData.resolve(buttonRaw);
        HmiConversionPage conversion = new HmiConversionPage();
        Assert.assertTrue(conversion.isOpen(15), "HMI: \"" + HmiConversionPage.TITLE + "\" did not open." + hmiSeen());
        Assert.assertEquals(conversion.subtitle(), "Confirm or correct the conversion value for " + product + ".", "HMI conversion value: the line under the title");
        Matcher current = Pattern.compile("(\\d+(?:\\.\\d+)?) (\\S.*)").matcher(conversion.current());
        Assert.assertTrue(current.matches(), "HMI conversion value: CURRENT CONVERSION reads \"" + conversion.current() + "\"");
        HmiRunData.put("conversion", current.group(1));
        HmiRunData.put("conversion unit", current.group(2));
        Assert.assertEquals(conversion.value(), current.group(1), "HMI conversion value: the field vs CURRENT CONVERSION " + conversion.current());
        Assert.assertTrue(login().steadyEnabledState(button, true), "HMI conversion value: " + button + " should be enabled." + hmiSeen());
    }

    // ═══════════════════════════════════════════════════════
    //  SETUP COMPLETED
    // ═══════════════════════════════════════════════════════

    @Then("the HMI Setup Completed should show the operator {string} and the product {string}")
    public void theHmiSetupCompletedShouldShowTheOperatorAndTheProduct(String operatorRaw, String productRaw) {
        final String operator = HmiRunData.resolve(operatorRaw);
        final String product = HmiRunData.resolve(productRaw);
        HmiSetupCompletedPage done = new HmiSetupCompletedPage();
        Assert.assertTrue(done.isOpen(20), "HMI: no \"" + HmiSetupCompletedPage.TITLE + "\"." + hmiSeen());
        Assert.assertTrue(done.shows("The machine is ready for production."), "HMI Setup Completed!: no \"The machine is ready for production.\"." + hmiSeen());
        Assert.assertEquals(done.under("OPERATOR"), operator, "HMI Setup Completed!: OPERATOR");
        Assert.assertTrue(done.operatorId().matches("[A-Z]{3}\\d{4}"), "HMI Setup Completed!: \"Operator " + DOT + " ID <code>\" reads " + done.operatorId());
        Assert.assertTrue(done.shows(product), "HMI Setup Completed!: no product " + product + "." + hmiSeen());
    }

    @Then("the HMI Setup Completed should show the allocated time {string} and the time used")
    public void theHmiSetupCompletedShouldShowTheAllocatedTime(String allocatedRaw) {
        final String allocated = HmiRunData.resolve(allocatedRaw);
        HmiSetupCompletedPage done = new HmiSetupCompletedPage();
        Assert.assertTrue(done.shows("TOTAL PRODUCT SETUP TIME"), "HMI Setup Completed!: no TOTAL PRODUCT SETUP TIME." + hmiSeen());
        Assert.assertEquals(done.under("ALLOCATED"), allocated, "HMI Setup Completed!: ALLOCATED");
        Assert.assertTrue(done.under("USAGE").matches("\\d+m:\\d{2}s"), "HMI Setup Completed!: USAGE reads \"" + done.under("USAGE") + "\"");
    }

    @Then("the HMI Setup Completed should show {string} approved by {string}")
    public void theHmiSetupCompletedShouldShowApprovedBy(String checkRaw, String approverRaw) {
        final String check = HmiRunData.resolve(checkRaw);
        final String approver = HmiRunData.resolve(approverRaw);
        List<String> approval = new HmiSetupCompletedPage().approval(check);
        Assert.assertEquals(approval.size(), 2, "HMI Setup Completed!: APPROVALS lists no " + check + "." + hmiSeen());
        Assert.assertEquals(approval.get(0), approver, "HMI Setup Completed!: " + check + " approver");
        Assert.assertTrue(approval.get(1).matches("\\d{1,2} [A-Z][a-z]{2} \\d{4}, \\d{2}:\\d{2} [AP]M"), "HMI Setup Completed!: " + check + " time reads \"" + approval.get(1) + "\"");
    }

    /** An approval switched off in the machine's Control Plan: Setup Completed! lists it as "Not required" (2026-11-19). */
    @Then("the HMI Setup Completed should show {string} as not required")
    public void theHmiSetupCompletedShouldShowAsNotRequired(String checkRaw) {
        final String check = HmiRunData.resolve(checkRaw);
        Boolean notRequired = new HmiSetupCompletedPage().notRequired(check);
        Assert.assertNotNull(notRequired, "HMI Setup Completed!: APPROVALS lists no " + check + "." + hmiSeen());
        Assert.assertTrue(notRequired, "HMI Setup Completed!: " + check + " should read \"Not required\", it is off in the machine's Control Plan." + hmiSeen());
    }

    // ═══════════════════════════════════════════════════════
    //  WAITING
    // ═══════════════════════════════════════════════════════

    @Then("the HMI WAITING should show the job sheet {string} and the product {string}")
    public void theHmiWaitingShouldShowTheJobSheetAndTheProduct(String jobSheetRaw, String productRaw) {
        final String jobSheet = HmiRunData.resolve(jobSheetRaw);
        final String product = HmiRunData.resolve(productRaw);
        HmiWaitingPage waiting = new HmiWaitingPage();
        // right after Idle to Production's Submit the job sheet screen's nodes are still in the tree a moment (2026-11-19:
        // the block read "JS26A0347, JS26A0347, 10*10 Products ss, SELECTED, ..."): read until WAITING's own block shows
        List<List<String>> last = new java.util.ArrayList<>(List.of(List.of()));
        utilities.ElementUtils.waitFor("WAITING's JOB SHEET block to read " + jobSheet + " then " + product, java.time.Duration.ofSeconds(10),
                java.time.Duration.ofMillis(300), () -> {
                    List<String> l = waiting.jobSheetLines();
                    last.set(0, l);
                    return l.size() >= 2 && l.get(0).equals(jobSheet) && l.get(1).equals(product) ? Boolean.TRUE : null;
                });
        List<String> lines = last.get(0);
        Assert.assertTrue(lines.size() >= 2 && lines.get(0).equals(jobSheet) && lines.get(1).equals(product),
                "HMI WAITING JOB SHEET block: expected " + jobSheet + " then " + product + ", it reads " + lines);
        Assert.assertTrue(waiting.rightOf("Product GID").matches("PSA\\d{4}"), "HMI WAITING: Product GID reads \"" + waiting.rightOf("Product GID") + "\"");
    }

    @Then("the HMI WAITING conversion value should read {string}")
    public void theHmiWaitingConversionValueShouldRead(String valueRaw) {
        final String value = HmiRunData.resolve(valueRaw);
        Assert.assertEquals(new HmiWaitingPage().rightOf("Conversion Value"), value, "HMI WAITING: Conversion Value");
    }

    @Then("the HMI WAITING should show the raw material {string} on the coil {string}")
    public void theHmiWaitingShouldShowTheRawMaterialOnTheCoil(String rawMaterialRaw, String serialRaw) {
        final String rawMaterial = HmiRunData.resolve(rawMaterialRaw);
        final String serial = HmiRunData.resolve(serialRaw);
        List<String> lines = new HmiWaitingPage().jobSheetLines();
        int at = lines.indexOf(rawMaterial);
        Assert.assertTrue(at >= 0 && at + 1 < lines.size() && lines.get(at + 1).equals("coil " + serial),
                "HMI WAITING RAW MATERIAL (EST.): expected " + rawMaterial + " then \"coil " + serial + "\", the block reads " + lines);
        Assert.assertTrue(at + 2 < lines.size() && lines.get(at + 2).matches("\\d+(\\.\\d+)? \\S+ left " + DOT + " ~\\d+ pcs"),
                "HMI WAITING RAW MATERIAL (EST.): expected \"<n> <unit> left " + DOT + " ~<n> pcs\" under the coil, the block reads " + lines);
    }

    @Then("the HMI WAITING should show the first piece approved by {string}")
    public void theHmiWaitingShouldShowTheFirstPieceApprovedBy(String approverRaw) {
        final String approver = HmiRunData.resolve(approverRaw);
        HmiWaitingPage waiting = new HmiWaitingPage();
        Assert.assertTrue(login().shows("FIRST PIECE APPROVED"), "HMI WAITING: no FIRST PIECE APPROVED." + hmiSeen());
        Assert.assertEquals(waiting.rightOf("Approver"), approver, "HMI WAITING FIRST PIECE APPROVED: Approver");
        Assert.assertTrue(waiting.rightOf("Approver ID").matches("[A-Z]{3}\\d{4}"), "HMI WAITING: Approver ID reads \"" + waiting.rightOf("Approver ID") + "\"");
        Assert.assertTrue(waiting.rightOf("Approved at").matches("\\d{1,2} [A-Z][a-z]{2}, \\d{2}:\\d{2}"), "HMI WAITING: Approved at reads \"" + waiting.rightOf("Approved at") + "\"");
    }

    @Then("the HMI WAITING {string} counter should read {string}")
    public void theHmiWaitingCounterShouldRead(String labelRaw, String valueRaw) {
        final String label = HmiRunData.resolve(labelRaw);
        final String value = HmiRunData.resolve(valueRaw);
        Assert.assertEquals(new HmiWaitingPage().counter(label), value, "HMI WAITING LIVE PRODUCTION: " + label);
    }

    @Then("the HMI WAITING auto-stop countdown should be running")
    public void theHmiWaitingAutoStopCountdownShouldBeRunning() {
        HmiWaitingPage waiting = new HmiWaitingPage();
        String first = waiting.autoStop();
        Assert.assertTrue(first.matches("\\d{2}:\\d{2}:\\d{2}"), "HMI WAITING: \"auto-stop hh:mm:ss\" reads \"" + first + "\"." + hmiSeen());
        String later = ElementUtils.waitFor("the auto-stop countdown to move", Duration.ofSeconds(4), Duration.ofMillis(300),
                () -> waiting.autoStop().equals(first) ? null : waiting.autoStop());
        Assert.assertNotNull(later, "HMI WAITING: auto-stop stayed at " + first);
    }

    @When("User confirms Exit Production on the HMI")
    public void userConfirmsExitProductionOnTheHmi() {
        new HmiWaitingPage().confirmExit();
    }

    // ═══════════════════════════════════════════════════════
    //  CUSTOMER APP: PRODUCTION PLAN STATUS OF THE JOB SHEET
    // ═══════════════════════════════════════════════════════

    /**
     * User, 2026-11-12: a job sheet the HMI is using is In Progress in the machine's Production Plan section; once the
     * HMI changes to another one or exits it, it is On Hold.
     */
    @Then("the customer app Production Plan should show {string} as {string}")
    public void theCustomerAppProductionPlanShouldShowAs(String jobSheetRaw, String statusRaw) {
        final String jobSheet = HmiRunData.resolve(jobSheetRaw);
        final String status = HmiRunData.resolve(statusRaw);
        showInformation();
        ProductionPlanViewPage plans = new ProductionPlanViewPage(AppHooks.getDriver());
        // user, 2026-11-12: one navigation - the Production Plan section, its On Hold card once (its list shows every open
        // plan, the one in progress included, each with its status), the job sheet's own card read there, back to the
        // machine view
        String card = plans.planStatus(jobSheet);
        Assert.assertEquals(card, status, "Customer app Production Plan: the status on " + jobSheet + "'s card in the plan list"
                + (card.isEmpty() ? " (the job sheet is not in the list)" : ""));
    }

    // ═══════════════════════════════════════════════════════
    //  CUSTOMER APP: SCRAP AND REJECTION CARDS
    // ═══════════════════════════════════════════════════════

    @When("User notes the Scrap and Rejection cards of the machine in the customer app")
    public void userNotesTheScrapAndRejectionCardsOfTheMachineInTheCustomerApp() {
        showInformation();
        info().refresh();
        notedScrapCards.clear();
        notedRejectionCards.clear();
        Map<String, List<EntryCard>> both = info().entryCardsOfBoth();
        both.get("Scrap").forEach(c -> notedScrapCards.add(c.key()));
        both.get("Rejection").forEach(c -> notedRejectionCards.add(c.key()));
        rememberNotedCards();
    }

    private static final String CARD_SEPARATOR = " ;; ";

    /** The noted cards in the run data, so a resumed run knows which cards were there before (tools/resume_hmi_scenario.py). */
    private void rememberNotedCards() {
        HmiRunData.put("noted scrap cards", notedCardsValue(notedScrapCards));
        HmiRunData.put("noted rejection cards", notedCardsValue(notedRejectionCards));
    }

    /** "none" when the machine view listed no card (2026-11-19: no Scrap card after a run whose Exit had no entry). */
    private static final String NO_CARDS = "none";

    private static String notedCardsValue(Set<String> cards) {
        return cards.isEmpty() ? NO_CARDS : String.join(CARD_SEPARATOR, cards);
    }

    private static void readNotedCards(String key, Set<String> into) {
        String value = HmiRunData.get(key);
        if (NO_CARDS.equals(value)) return;
        for (String k : value.split(java.util.regex.Pattern.quote(CARD_SEPARATOR))) if (!k.isBlank()) into.add(k);
    }

    @Given("User continues from the Scrap and Rejection cards the stopped run had noted")
    public void userContinuesFromTheCardsTheStoppedRunHadNoted() {
        Assert.assertTrue(HmiRunData.has("noted scrap cards") && HmiRunData.has("noted rejection cards"), "The stopped run's data has no noted cards to continue from");
        notedScrapCards.clear();
        notedRejectionCards.clear();
        readNotedCards("noted scrap cards", notedScrapCards);
        readNotedCards("noted rejection cards", notedRejectionCards);
        System.out.println("[App] cards continue from the stopped run's noted " + notedScrapCards.size() + " Scrap and " + notedRejectionCards.size() + " Rejection cards");
    }

    /** The last read of both lists and when it was made: a check right after another reuses it instead of reading again. */
    private Map<String, List<EntryCard>> lastCards;
    private long lastCardsAt;

    /**
     * A card the machine view did not list when the cards were noted: "#<job sheet> | <quantity> | <product> | <operator>
     * | <event> | <time>". The quantity's unit is matched without case (the HMI writes "KG" where the app writes "Kg").
     */
    @Then("a new {string} card of the machine should read {string} in the customer app")
    public void aNewCardOfTheMachineShouldReadInTheCustomerApp(String kindRaw, String expectedRaw) {
        final String kind = HmiRunData.resolve(kindRaw);
        final String expected = HmiRunData.resolve(expectedRaw);
        Set<String> noted = "Rejection".equals(kind) ? notedRejectionCards : notedScrapCards;
        String[] want = expected.split(" \\| ");
        Assert.assertEquals(want.length, 6, "Test setup problem: the expected card needs six parts: " + expected);
        String extraSplit = " " + java.util.regex.Pattern.quote(DOT) + " ";
        // the card of THIS entry: this run's job sheet, not seen before, its event and the quantity entered (the first
        // part when the HMI added a scrap, F27). The list shows only the cards it has drawn, so after a reload older cards
        // of other job sheets (run 62) or of this one (resume 4, 2026-11-18: a Tentative Reason card of 11:44 with
        // "21 Kg · 21 g" taken for the entry of 11:46) can come into it.
        final String jobSheet = want[0].trim().replaceFirst("^#", "");
        java.util.function.Predicate<EntryCard> ours = c -> !noted.contains(c.key()) && c.jobSheet().equals(jobSheet)
                && c.event().equals(want[4]) && sameQuantity(want[1], c.quantity().split(extraSplit)[0]);
        List<EntryCard> fresh = null;
        if (lastCards != null && System.currentTimeMillis() - lastCardsAt < 60_000) {
            // the check just before read both lists (scrap and rejection are entered together): looked at first
            List<EntryCard> seen = lastCards.get(kind).stream().filter(ours).toList();
            if (!seen.isEmpty()) fresh = seen;
        }
        // user, 2026-11-18: "check 2 times, if not appear make it app defect and proceed next step" - two looks, each after
        // a refresh (the view does not update by itself), then the missing card is recorded and the run goes on
        for (int look = 0; look < 2 && fresh == null; look++) {
            showInformation();
            info().refresh();
            lastCards = info().entryCardsOfBoth(false);
            lastCardsAt = System.currentTimeMillis();
            List<EntryCard> now = lastCards.get(kind).stream().filter(ours).toList();
            if (!now.isEmpty()) fresh = now;
        }
        if (fresh == null) {
            SoftFailures.record("Customer app machine view: no new " + kind + " card \"" + expected + "\" after two looks (each after a refresh); the "
                    + kind + " cards it lists: " + (lastCards == null ? "(the list could not be read)" : lastCards.get(kind)));
            lastNewCard.remove(kind);
            return;
        }
        if (fresh.size() > 1) System.out.println("[App] " + fresh.size() + " new " + kind + " cards match \"" + expected + "\"; the newest is checked: " + fresh);
        EntryCard card = fresh.get(0);
        String[] got = card.text().split(" \\| ");
        if ("Scrap".equals(kind) && got.length == 6 && got[1].contains(" " + DOT + " ")) {
            SoftFailures.record("Customer app Scrap card \"" + card.text() + "\": the HMI saved a second scrap next to the one entered ("
                    + want[1] + ") - the card it ticked by itself on the scrap entry, with the same number (F27)");
            got[1] = got[1].split(extraSplit)[0];
        }
        boolean same = got.length == 6 && got[0].equals(want[0]) && sameQuantity(want[1], got[1]) && got[2].equals(want[2])
                && got[3].equals(want[3]) && got[4].equals(want[4]) && got[5].matches(want[5].replace("<time>", APP_CARD_TIME));
        Assert.assertTrue(same, "Customer app new " + kind + " card: expected \"" + expected + "\", it reads \"" + card.text() + "\"");
        // checked: from now on it is one of the cards seen, so the next check needs no new noting
        noted.add(card.key());
        rememberNotedCards();
        lastNewCard.put(kind, card.key());
    }

    private final Map<String, String> lastNewCard = new HashMap<>();

    /**
     * After an entry the HMI skipped, or an event whose entry is switched off: the machine view must list no new card of
     * this job sheet from that event (one look after a refresh, or the read of the check just before).
     */
    @Then("the customer app should show no new {string} card from {string}")
    public void noNewCardFromTheEventShouldBeInTheCustomerApp(String kindRaw, String eventRaw) {
        final String kind = HmiRunData.resolve(kindRaw);
        final String event = HmiRunData.resolve(eventRaw);
        final String jobSheet = HmiRunData.get("job sheet");
        Set<String> noted = "Rejection".equals(kind) ? notedRejectionCards : notedScrapCards;
        if (lastCards == null || System.currentTimeMillis() - lastCardsAt > 60_000) {
            showInformation();
            info().refresh();
            lastCards = info().entryCardsOfBoth(false);
            lastCardsAt = System.currentTimeMillis();
        }
        List<EntryCard> unexpected = lastCards.get(kind).stream()
                .filter(c -> !noted.contains(c.key()) && c.jobSheet().equals(jobSheet) && c.event().equals(event)).toList();
        Assert.assertTrue(unexpected.isEmpty(), "Customer app machine view: a new " + kind + " card of " + jobSheet + " from \"" + event
                + "\", although the HMI recorded no " + kind.toLowerCase() + " there: " + unexpected);
    }

    /** "3" and "3.0 Kg", "3 KG" and "3.0 Kg": the same quantity (the app writes decimals and its own unit case). */
    private static boolean sameQuantity(String expected, String shown) {
        String[] e = expected.trim().split("\\s+", 2), s = shown.trim().split("\\s+", 2);
        try {
            if (Double.parseDouble(e[0]) != Double.parseDouble(s[0])) return false;
        } catch (NumberFormatException notANumber) {
            return false;
        }
        return e.length == 1 || (s.length == 2 && e[1].equalsIgnoreCase(s[1]));
    }

    /**
     * User, 2026-11-12: the new card is opened and its details read (what the HMI entered, shown in the customer app):
     * the event, job sheet, product, operator, team, time, one entry, its total and its row.
     */
    @Then("the new {string} card's details should show {string} of {string} from the event {string}, entered by {string} of {string} on {string} for {string}")
    public void theNewCardsDetailsShouldShow(String kindRaw, String quantityRaw, String nameRaw, String eventRaw, String operatorRaw, String teamRaw,
                                             String jobSheetRaw, String productRaw) {
        final String kind = HmiRunData.resolve(kindRaw);
        final String quantity = HmiRunData.resolve(quantityRaw);
        final String name = HmiRunData.resolve(nameRaw);
        String key = lastNewCard.get(kind);
        if (key == null) {
            // the card did not appear (recorded as an app defect by the step before): nothing to open
            System.out.println("[App] no new " + kind + " card was found, so its details are not read (recorded above)");
            return;
        }
        MachineInformationPage.EntryDetails d = info().openEntryDetails(kind, key);
        System.out.println("[App] " + kind + " Details: " + d);
        String where = "Customer app " + kind + " Details of " + key;
        Assert.assertEquals(d.event(), HmiRunData.resolve(eventRaw), where + ": event");
        Assert.assertEquals(d.jobSheet(), HmiRunData.resolve(jobSheetRaw), where + ": job sheet");
        Assert.assertEquals(d.product(), HmiRunData.resolve(productRaw), where + ": product");
        Assert.assertEquals(d.operator(), HmiRunData.resolve(operatorRaw), where + ": Operator");
        Assert.assertEquals(d.team(), HmiRunData.resolve(teamRaw), where + ": Team");
        Assert.assertTrue(d.time().matches(APP_CARD_TIME), where + ": Date & Time reads \"" + d.time() + "\"");
        Assert.assertFalse(d.rows().isEmpty(), where + ": no row under the total");
        Assert.assertEquals(d.rows().get(0), name, where + ": the entry's name (rows " + d.rows() + ")");
        if ("Scrap".equals(kind) && hmiTickedAnotherScrap && !"1".equals(d.count())) {
            // the scrap the HMI added by itself (hmiTickedAnotherScrap): the entered one is the first row, then its number
            SoftFailures.record(where + ": " + d.count() + " scraps saved (rows " + d.rows() + ", total \"" + d.total() + "\") where one was entered ("
                    + name + " " + quantity + ") - the HMI saved the card it ticked by itself (F27)");
            Assert.assertTrue(d.rows().size() >= 2 && sameQuantity(quantity, d.rows().get(1)), where + ": " + name + "'s quantity should be " + quantity + ", rows " + d.rows());
            hmiTickedAnotherScrap = false;
            return;
        }
        Assert.assertEquals(d.count(), "1", where + ": the number of " + ("Rejection".equals(kind) ? "reasons" : "scraps") + " entered");
        Assert.assertTrue(sameQuantity(quantity, d.total()), where + ": the total should be " + quantity + ", it reads \"" + d.total() + "\"");
        Assert.assertTrue(sameQuantity(quantity, d.rows().get(d.rows().size() - 1)), where + ": the entry's quantity should be " + quantity + ", rows " + d.rows());
    }
}
