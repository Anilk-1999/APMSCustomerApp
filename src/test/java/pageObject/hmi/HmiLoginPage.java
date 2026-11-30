package pageObject.hmi;

import java.util.List;
import java.util.function.Predicate;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import hmi.HmiNode;

public class HmiLoginPage extends HmiPage {

    private static final String STATUS_REGEX = "LOGOFF|STOPPED|RUNNING|SETUP|IDLE|WAITING|MAINTENANCE|LOG OFF";

    // ═══════════════════════════════════════════════════════
    //  TOP BAR AND FOOTER
    // ═══════════════════════════════════════════════════════

    public String status() {
        return require("the machine status in the top bar", WAIT_SECS, n -> n.y() < 56 && n.text().matches(STATUS_REGEX)).text();
    }

    public String machineChip() {
        return require("the machine name in the top bar", WAIT_SECS, desc("Open registration")).text();
    }

    public String footerVersion() {
        return require("the version in the footer", WAIT_SECS, n -> n.y() > 760 && n.text().matches("· v\\S+ -\\(.+\\)")).text();
    }

    private static final List<String> BACK_CONTROLS = List.of("Done", "Back to registration", "Back", "Back to login", "Skip");

    private static boolean isLogoff(List<HmiNode> nodes) {
        return first(nodes, desc("Open registration")).isPresent()
                && (first(nodes, text("TEAM LOGIN")).isPresent() || first(nodes, text("Machine Configuration")).isPresent());
    }

    public boolean onFirstLaunchScreen() {
        List<HmiNode> nodes = screen();
        return first(nodes, text("Machine Configuration")).isPresent() && first(nodes, text("Required")).isPresent()
                && first(nodes, desc("PLC or MQTT disconnected")).isPresent() && first(nodes, text("TEAM LOGIN")).isEmpty();
    }

    public boolean onLogoffScreen(int secs) {
        return waitFor("the LOGOFF screen", secs, nodes -> isLogoff(nodes) ? Boolean.TRUE : null) != null;
    }

    /**
     * Walks the HMI back to LOGOFF with its own controls: closes a Team Attendance popup, logs a signed-in team out
     * (the first logout reason listed), and otherwise taps the screen's Done / Back / Skip controls.
     */
    public boolean returnToLogoff(int maxSteps) {
        blockedByEvidence = false;
        blockedByManualHealth = false;
        for (int i = 0; i < maxSteps; i++) {
            List<HmiNode> nodes = screen();
            if (isLogoff(nodes)) {
                return true;
            }
            try {
                if (leaveSignedInScreen(nodes)) {
                    continue;
                }
                if (blockedByEvidence || blockedByManualHealth) {
                    return false;
                }
            } catch (IllegalStateException screenMovedOn) {
                // The control vanished while the screen was still changing (a popup closing, SETUP turning into IDLE):
                // look again.
                continue;
            }
            HmiNode back = null;
            for (String control : BACK_CONTROLS) {
                back = first(nodes, text(control)).orElse(null);
                if (back != null) {
                    break;
                }
            }
            if (back == null) {
                // between two screens (Exit Production's rejection entry opens a few seconds after its scrap): wait for a
                // screen this walk knows before giving up
                if (waitFor("a screen the walk back knows", 8, now -> first(now, n -> NEXT_SCREENS.contains(n.text())).isPresent() ? Boolean.TRUE : null) != null) {
                    continue;
                }
                return false;
            }
            String before = nodes.stream().map(HmiNode::text).collect(Collectors.joining("|"));
            try {
                hmi.tap(settled(back.text()));
            } catch (IllegalStateException screenMovedOn) {
                continue;
            }
            waitFor("the HMI screen to change after " + back.text(), 8,
                    now -> now.stream().map(HmiNode::text).collect(Collectors.joining("|")).equals(before) ? null : Boolean.TRUE);
        }
        return onLogoffScreen(2);
    }

    /** Titles of the screens and popups {@link #returnToLogoff(int)} knows how to leave (or LOGOFF itself). */
    private static final Set<String> NEXT_SCREENS = Set.of("Rejection Entry", "Scrap entry", "Exit reason", "On Hold reason",
            "Exit Machine setup?", "Exit first piece?", "Exit production?", "Select logout reason", "TEAMS SIGNED IN", "TEAM LOGIN",
            "Confirm the actual stop reason", "Tentative reason time completed", "Update Conversion Value", "Setup Completed!", "Time completed");

    /** The HMI's refusal to leave SETUP while the setup verification evidence is still to come from the customer app. */
    private static final String EVIDENCE_PENDING = "Upload the approval image";
    private boolean blockedByEvidence;
    private boolean blockedByManualHealth;

    /** True when the last {@link #returnToLogoff(int)} stopped at "Action required first" (a manual health value overdue). */
    public boolean blockedByManualHealth() {
        return blockedByManualHealth;
    }

    /**
     * True when the last {@link #returnToLogoff(int)} stopped at a Control Plan evidence the customer app has not sent yet
     * (SETUP refuses to exit, or WAITING's First Piece Approval evidence popup): only the app's upload frees the HMI.
     */
    public boolean blockedByEvidence() {
        return blockedByEvidence;
    }

    /**
     * Clean-up only: completes a Switch Job left on its raw materials popup - the first AVAILABLE serial (a new one when
     * every serial is in use), then Submit. Its Exit Production beneath cannot be reached while the popup is open.
     */
    public String submitSwitchJobRawMaterial(String newSerial) {
        HmiRawMaterialPage rm = HmiRawMaterialPage.forSwitchJob();
        if (rm.selected().isEmpty()) {
            if (rm.available().isEmpty() && !rm.allInUseNote().isEmpty()) rm.addNewSerial(newSerial, "100");
            rm.selectFirstAvailable();
        }
        tap("Submit");
        rm.isClosed(10);
        return "Switch Job raw material, Submit";
    }

    /**
     * Clean-up only: closes Change Team (its Back) or the Operator Profile panel (its close X; never its ADMIN "Restart
     * Application"), which cover WAITING's own buttons (run 22, 2026-11-13: Exit Production was tapped through them).
     * Returns what was done, or null when neither is open.
     */
    public String closeOperatorPanels(List<HmiNode> nodes) {
        HmiNode question = first(nodes, text(HmiWaitingPage.CHANGE_TEAM_QUESTION)).orElse(null);
        if (question != null) {
            hmi.tap(first(nodes, text("Back").and(n -> n.y() > question.y())).orElseThrow(
                    () -> new IllegalStateException("HMI Change Team without its Back. The HMI showed: " + visibleTexts())));
            return "Back on Change Team";
        }
        HmiNode profile = first(nodes, text("Operator Profile")).orElse(null);
        if (profile != null) {
            hmi.tap(first(nodes, desc("Close").and(n -> n.x() > 1150 && Math.abs(n.centerY() - profile.centerY()) < 30)).orElseThrow(
                    () -> new IllegalStateException("HMI Operator Profile without its close X. The HMI showed: " + visibleTexts())));
            return "close the Operator Profile";
        }
        return null;
    }

    /** The title of an evidence popup that holds WAITING until the customer app has sent its evidence. */
    private static Predicate<HmiNode> waitingEvidence() {
        return n -> HmiEvidencePopup.ON_WAITING.contains(n.text());
    }

    /**
     * Taps the OK of "Upload the approval image" when that dialog is the window on top; false when it is not open or
     * another popup covers it. The dialog is only a message: the evidence it names may have arrived after it opened.
     */
    public boolean dismissEvidencePending() {
        return dismissEvidencePending(topWindow(screen()));
    }

    private boolean dismissEvidencePending(List<HmiNode> top) {
        HmiNode title = first(top, text(EVIDENCE_PENDING)).orElse(null);
        if (title == null) {
            return false;
        }
        hmi.tap(first(top, text("OK").and(n -> n.y() > title.y())).orElseThrow(
                () -> new IllegalStateException("HMI \"" + EVIDENCE_PENDING + "\" without its OK. The HMI showed: " + visibleTexts())));
        return true;
    }

    private static final Pattern HEALTH_PENDING = Pattern.compile("Manual health update pending \\((.+?)\\)");
    private static final Pattern HEALTH_MISSED = Pattern.compile("Manual health update for (.+?) was not received");
    public static final String ACTION_REQUIRED = "Action required first";

    /**
     * The manual health parameter the HMI asks the customer app to update now: its banner "Manual health update pending
     * (<name>) - update the value before ..." (the update window is open) or "Manual health update for <name> was not
     * received - the machine cannot run ..." (missed: the HMI then refuses actions with "Action required first"). ""
     * when it asks for none.
     */
    public String manualHealthDue() {
        for (HmiNode n : screen()) {
            Matcher m = HEALTH_PENDING.matcher(n.text());
            if (m.find()) return m.group(1);
            m = HEALTH_MISSED.matcher(n.text());
            if (m.find()) return m.group(1);
        }
        return "";
    }

    private boolean leaveSignedInScreen(List<HmiNode> nodes) {
        HmiReasonPage logoutReason = new HmiReasonPage(HmiReasonPage.LOGOUT);
        if (first(nodes, text(HmiReasonPage.LOGOUT)).isPresent()) {
            List<String> reasons = logoutReason.reasons();
            if (reasons.isEmpty() && logoutReason.hasSearchField()) {
                logoutReason.clearSearch();
                reasons = logoutReason.reasons();
            }
            if (reasons.isEmpty()) {
                return false;
            }
            logoutReason.pick(reasons.get(0));
            System.out.println("[HMI] back to LOGOFF: logged the signed-in team out with the reason " + reasons.get(0));
            onLogoffScreen(15);
            return true;
        }
        if (first(nodes, text("Team Attendance")).isPresent() && first(nodes, desc("Close")).isPresent()) {
            new HmiTeamAttendancePage().cancel();
            return true;
        }
        if (leaveProduction(nodes) || leaveSetup(nodes)) {
            return true;
        }
        if (first(nodes, desc("Log out")).isPresent() && first(nodes, text("TEAMS SIGNED IN")).isPresent()) {
            tap("Log out");
            logoutReason.isOpen(10);
            return true;
        }
        return false;
    }

    /**
     * One step out of the setup's later screens and WAITING. Where the HMI offers no way back the step goes forward:
     * the setup verification evidence is put off with Later; the scrap, rejection and conversion popups of the first
     * piece approval close with their X, while Exit Production's scrap and rejection (no X) get one entry and are
     * submitted; Setup Completed proceeds to production; the raw materials continue (a serial is selected first); WAITING
     * leaves through Exit Production and its confirmation. The First Piece Approval evidence popup has no way out on the
     * HMI: only the customer app's upload (or its time running out) ends it. Returns false when none of these is on screen.
     */
    private boolean leaveProduction(List<HmiNode> nodes) {
        String step = null;
        // the two refusals are answered only on top: under another popup (the setup's "Time completed") they wait for it
        List<HmiNode> top = topWindow(nodes);
        if (first(top, text(ACTION_REQUIRED)).isPresent()) {
            // "A manual health update deadline has passed. Update the health value in the APMS Customer application."
            HmiNode title = first(top, text(ACTION_REQUIRED)).get();
            first(top, text("OK").and(n -> n.y() > title.y())).ifPresent(hmi::tap);
            blockedByManualHealth = true;
            System.out.println("[HMI] back to LOGOFF: blocked - \"" + ACTION_REQUIRED + "\": a manual health value is overdue in the customer app");
            return false;
        }
        if (dismissEvidencePending(top)) {
            // "The setup verification evidence upload is still pending. Upload it in the APMS app before exiting the setup."
            blockedByEvidence = true;
            System.out.println("[HMI] back to LOGOFF: blocked - \"" + EVIDENCE_PENDING + "\": the customer app must send the evidence first");
            return false;
        }
        if (first(nodes, waitingEvidence()).isPresent() && first(nodes, text(HmiWaitingPage.EXIT).and(n -> n.y() < 300 && n.enabled())).isEmpty()) {
            blockedByEvidence = true;
        }
        String stopStep = clearStop(nodes);
        String panel;
        if (stopStep != null) {
            step = stopStep;
        } else if ((panel = closeOperatorPanels(nodes)) != null) {
            step = panel;
        } else if (first(nodes, text(HmiRawMaterialPage.SWITCH_JOB_SUBTITLE)).isPresent()) {
            // run 21 (2026-11-13): Exit Production was tapped 40 times through this popup; the switch is completed instead
            step = submitSwitchJobRawMaterial("AUTO" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("MMddHHmmss")));
        } else if (first(nodes, text(HmiEvidencePopup.SETUP_VERIFICATION)).isPresent() && first(nodes, text("Later")).isPresent()) {
            step = "Later on the setup verification evidence";
            new HmiEvidencePopup(HmiEvidencePopup.SETUP_VERIFICATION).tapButton("Later");
        } else if (first(nodes, text(HmiWaitingPage.EXIT_CONFIRM)).isPresent()) {
            step = "Exit Production on \"" + HmiWaitingPage.EXIT_CONFIRM + "\"";
            new HmiWaitingPage().confirmExit();
        } else if (first(nodes, text(HmiScrapEntryPage.TITLE)).isPresent()) {
            HmiScrapEntryPage scrap = new HmiScrapEntryPage();
            if (scrap.hasClose()) {
                step = "close the scrap entry";
                scrap.close();
            } else {
                String first = scrap.scraps().get(0);
                if (scrap.value(first).isEmpty()) scrap.enter(first, "1");
                step = "scrap 1 for " + first + ", then " + scrap.button();
                scrap.tapButton();
            }
        } else if (first(nodes, text(HmiRejectionEntryPage.TITLE)).isPresent()) {
            HmiRejectionEntryPage rejection = new HmiRejectionEntryPage();
            if (rejection.hasClose()) {
                step = "close the rejection entry";
                rejection.close();
            } else {
                String first = rejection.reasons().get(0);
                if (!rejection.value(first).matches("\\d+")) rejection.enter(first, "1");
                step = "rejection 1 for " + first + ", then " + rejection.button();
                rejection.tapButton();
            }
        } else if (first(nodes, text(HmiConversionPage.TITLE)).isPresent()) {
            step = "close the conversion value";
            HmiNode title = first(nodes, text(HmiConversionPage.TITLE)).get();
            hmi.tap(first(nodes, desc("Close").and(n -> n.index() > title.index() && n.x() > 1100)).orElseThrow(
                    () -> new IllegalStateException("HMI conversion value without its close X. The HMI showed: " + visibleTexts())));
        } else if (first(nodes, text(HmiSetupCompletedPage.TITLE)).isPresent()) {
            step = "Proceed To Production on Setup Completed!";
            tap("Proceed To Production");
        } else if (first(nodes, text(HmiRawMaterialPage.TITLE)).isPresent()) {
            HmiRawMaterialPage rm = new HmiRawMaterialPage();
            if (!first(nodes, text("Continue").and(HmiNode::enabled)).isPresent() && !rm.available().isEmpty()) rm.selectFirstAvailable();
            boolean canContinue = first(screen(), text("Continue").and(HmiNode::enabled)).isPresent();
            step = canContinue ? "Continue on the raw materials" : "Back on the raw materials";
            tap(canContinue ? "Continue" : "Back");
        } else if (cancelJobSheetScreen(nodes)) {
            step = "Cancel on SELECT A JOB SHEET";
        } else if (first(nodes, text(HmiWaitingPage.EXIT).and(n -> n.y() < 300 && n.enabled())).isPresent()
                && first(nodes, waitingEvidence()).isEmpty()) {
            step = "Exit Production on WAITING";
            tapUncovered(first(nodes, text(HmiWaitingPage.EXIT).and(n -> n.y() < 300)).get());
        }
        if (step == null) {
            first(nodes, waitingEvidence()).ifPresent(popup -> System.out.println("[HMI] back to LOGOFF: blocked by \"" + popup.text()
                    + "\" - it ends only when the customer app sends the evidence"));
            return false;
        }
        System.out.println("[HMI] back to LOGOFF: " + step);
        String before = nodes.stream().map(HmiNode::text).collect(Collectors.joining("|"));
        waitFor("the HMI screen to change after: " + step, 8,
                now -> now.stream().map(HmiNode::text).collect(Collectors.joining("|")).equals(before) ? null : Boolean.TRUE);
        return true;
    }

    /**
     * Cancels a job sheet screen (Machine Setup's or Switch Job's) left open; false when none is open. Run 68
     * (2026-11-18): Switch Job's was left open and the clean-up tapped Exit Production, beneath it, 50 times.
     */
    public boolean cancelJobSheetScreen(List<HmiNode> nodes) {
        java.util.Optional<HmiNode> cancel = first(nodes, text("Cancel").and(n -> n.y() > 650));
        if (cancel.isEmpty() || first(nodes, n -> n.text().matches("SELECT A (JOB SHEET|PRODUCT) \\(\\d+\\)")).isEmpty()) return false;
        tapUncovered(cancel.get());
        return true;
    }

    private static final java.util.regex.Pattern SYNC_TITLE = java.util.regex.Pattern.compile("(Syncing data\\.\\.\\.|Sync complete) \\((\\d+)/(\\d+)\\)");

    /**
     * TEAM LOGIN > Sync data (probe 2026-11-18): a dialog "Syncing data... (k/N)" with a tick per API and Cancel Sync,
     * ending "Sync complete (N/N)" with Done. Returns the final title once it reads "Sync complete", or null after secs.
     */
    public String syncFromTeamLogin(int secs) {
        tapUncovered(require("Sync data on TEAM LOGIN", WAIT_SECS, text("Sync data").and(n -> n.y() > 600)));
        return waitFor("Sync complete", secs, nodes -> first(nodes, n -> n.text().startsWith("Sync complete (")).map(HmiNode::text).orElse(null));
    }

    /** "Sync complete (19/19)" -> {19, 19}: what the dialog counts as synced and in all. */
    public static int[] syncCounts(String title) {
        java.util.regex.Matcher m = SYNC_TITLE.matcher(title);
        if (!m.matches()) throw new IllegalStateException("HMI sync: unreadable title \"" + title + "\"");
        return new int[] {Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3))};
    }

    /** Done on "Sync complete": true once the dialog has gone. */
    public boolean closeSyncDialog() {
        tapUncovered(require("Done on the sync dialog", WAIT_SECS, text("Done")));
        return waitFor("the sync dialog to close", 10, nodes -> first(nodes, n -> SYNC_TITLE.matcher(n.text()).matches()).isEmpty() ? Boolean.TRUE : null) != null;
    }

    public static final String ACTUAL_REASON = "Confirm the actual stop reason";

    /**
     * One step out of STOPPED (e.g. the tentative reason "No FPA Image" after the first piece approval evidence ran out
     * of time): "Tentative reason time completed" is extended by its own time, then Update Actual Reason > "Confirm the
     * actual stop reason" > the first reason, which takes the machine back to WAITING. Returns the step taken, or null
     * when none of these is on screen.
     */
    public String clearStop(List<HmiNode> nodes) {
        if (first(nodes, text("Tentative reason time completed")).isPresent()) {
            HmiNode extend = first(nodes, n -> n.text().matches("Extend \\d+m:\\d{2}s")).orElseThrow(
                    () -> new IllegalStateException("HMI \"Tentative reason time completed\" without its Extend. The HMI showed: " + visibleTexts()));
            hmi.tap(extend);
            return "\"" + extend.text() + "\" on Tentative reason time completed";
        }
        if (first(nodes, text(ACTUAL_REASON)).isPresent()) {
            HmiReasonPage actual = new HmiReasonPage(ACTUAL_REASON);
            List<String> reasons = actual.reasons();
            if (reasons.isEmpty()) return null;
            actual.pick(reasons.get(0));
            return "actual stop reason " + reasons.get(0);
        }
        if (first(nodes, text("Update Actual Reason")).isPresent()) {
            tap("Update Actual Reason");
            return "Update Actual Reason";
        }
        return null;
    }

    /**
     * One step out of a product setup, with the HMI's own controls: a finished timer is extended (the screen is locked
     * until then), a hold is resumed, the custom time and the approval panel are closed, and the setup is exited with
     * the first exit reason. Returns false when none of these is on screen.
     */
    private boolean leaveSetup(List<HmiNode> nodes) {
        HmiReasonPage exitReason = new HmiReasonPage(HmiReasonPage.EXIT_SETUP);
        HmiReasonPage holdReason = new HmiReasonPage(HmiReasonPage.HOLD_SETUP);
        String step = null;
        if (first(nodes, text(HmiReasonPage.EXIT_SETUP)).isPresent() && !exitReason.reasons().isEmpty()) {
            step = "exit reason " + exitReason.reasons().get(0);
            exitReason.pick(exitReason.reasons().get(0));
        } else if (first(nodes, text(HmiReasonPage.HOLD_SETUP)).isPresent() && !holdReason.reasons().isEmpty()) {
            step = "hold reason " + holdReason.reasons().get(0) + " (then resumed)";
            holdReason.pick(holdReason.reasons().get(0));
        } else if (first(nodes, text("CUSTOM TIME")).isPresent()) {
            step = "Back on CUSTOM TIME";
            tap("Back");
        } else if (first(nodes, n -> n.text().startsWith("Extend Product Setup +")).isPresent()) {
            step = "extend the finished setup timer";
            hmi.tap(first(nodes, n -> n.text().startsWith("Extend Product Setup +")).get());
        } else if (first(nodes, text("RESUME SETUP")).isPresent()) {
            step = "RESUME SETUP";
            tap("RESUME SETUP");
        } else if (first(nodes, text("Select an approver.")).isPresent()) {
            step = "close the approval panel";
            hmi.tap(first(nodes, desc("Close").and(n -> n.x() > 480 && n.y() < 160)).orElseThrow(
                    () -> new IllegalStateException("HMI approval panel without its close X. The HMI showed: " + visibleTexts())));
        } else if (first(nodes, text("Exit Machine setup?").or(text("Exit first piece?"))).isPresent()) {
            // after the setup verification SETUP's own button also reads "Exit" and asks "Exit first piece?": take the
            // dialog's Exit, below its title
            HmiNode title = first(nodes, text("Exit Machine setup?").or(text("Exit first piece?"))).get();
            step = "Exit on \"" + title.text() + "\"";
            hmi.tap(first(nodes, text("Exit").and(n -> n.y() > title.y() + 40 && n.y() < title.y() + 220)).orElseThrow(
                    () -> new IllegalStateException("HMI \"Exit Machine setup?\" without its Exit. The HMI showed: " + visibleTexts())));
        } else if (first(nodes, text("Start machine setup?")).isPresent()) {
            step = "Confirm the setup start (it would start by itself)";
            tap("Confirm");
        } else if (first(nodes, text("Exit Setup").and(n -> n.y() > 680 && n.enabled())).isPresent()) {
            step = "Exit Setup";
            tap("Exit Setup");
        } else if (first(nodes, text("Exit").and(n -> n.y() > 680 && n.x() < 400 && n.enabled())).isPresent()
                && first(nodes, text("SETUP")).isPresent()) {
            step = "Exit (SETUP after the setup verification)";
            hmi.tap(first(nodes, text("Exit").and(n -> n.y() > 680 && n.x() < 400)).get());
        } else if (first(nodes, n -> n.onScreen() && n.text().matches(HmiProductSetupPage.SETUP_TYPES_TITLE)).isPresent()
                && first(nodes, text("Cancel").and(HmiNode::onScreen)).isPresent()) {
            // both on screen: the title stays in the tree after its screen has gone, and run 51 (2026-11-17) then waited
            // 10 s for a Cancel that was not there, 24 times (242 s)
            step = "Cancel on the setup types";
            hmi.tap(first(nodes, text("Cancel").and(HmiNode::onScreen)).get());
        }
        if (step == null) {
            return false;
        }
        System.out.println("[HMI] back to LOGOFF: " + step);
        String before = nodes.stream().map(HmiNode::text).collect(Collectors.joining("|"));
        waitFor("the HMI screen to change after: " + step, 8,
                now -> now.stream().map(HmiNode::text).collect(Collectors.joining("|")).equals(before) ? null : Boolean.TRUE);
        return true;
    }

    public List<String> teamNames() {
        List<HmiNode> nodes = screen();
        HmiNode title = first(nodes, text("TEAM LOGIN")).orElseThrow(() -> new IllegalStateException("HMI: no TEAM LOGIN. The HMI showed: " + visibleTexts()));
        return nodes.stream().filter(HmiNode::onScreen)
                .filter(n -> n.y() > title.y() && n.y() < 680 && !n.text().isEmpty() && !n.description().isEmpty())
                .sorted((a, b) -> Integer.compare(a.x(), b.x()))
                .map(HmiNode::text).collect(Collectors.toList());
    }

    public void tapTeam(String team) {
        HmiNode title = require("TEAM LOGIN", WAIT_SECS, text("TEAM LOGIN"));
        HmiNode card = require("the team card \"" + team + "\"", WAIT_SECS,
                text(team).and(n -> n.y() > title.y() && n.y() < 680 && !n.description().isEmpty()));
        hmi.tap(card);
    }

    public String waitForCountdown(int secs) {
        String seen = waitFor("the resend countdown", secs, nodes -> {
            String now = countdown();
            return now.isEmpty() ? null : now;
        });
        return seen != null ? seen : countdown();
    }

    public boolean onOperatorLogin(String machine) {
        return onOperatorLogin(machine, 30);
    }

    public boolean onOperatorLogin(String machine, int secs) {
        return waitFor("the operator login (TEAM LOGIN, PLC & MQTT connected)", secs, nodes -> first(nodes, text("TEAM LOGIN")).isPresent()
                && first(nodes, desc("PLC & MQTT connected")).isPresent() && first(nodes, text("LOGOFF")).isPresent() ? Boolean.TRUE : null) != null;
    }

    public String waitForMachineChip(String machine, int secs) {
        String seen = waitFor("the machine chip to read " + machine, secs, nodes -> first(nodes, desc("Open registration").and(text(machine))).map(HmiNode::text).orElse(null));
        return seen != null ? seen : machineChip();
    }

    public List<String> teams() {
        List<HmiNode> nodes = screen();
        HmiNode title = first(nodes, text("TEAM LOGIN")).orElseThrow(() -> new IllegalStateException("HMI: no TEAM LOGIN. The HMI showed: " + visibleTexts()));
        return nodes.stream().filter(HmiNode::onScreen)
                .filter(n -> n.y() > title.y() && n.y() < 680 && !n.text().isEmpty() && !n.description().isEmpty())
                .map(n -> n.text() + " led by " + n.description())
                .collect(Collectors.toList());
    }

    // ═══════════════════════════════════════════════════════
    //  MOBILE NUMBER STEP
    // ═══════════════════════════════════════════════════════

    public String counter() {
        return require("the mobile number counter", WAIT_SECS, n -> n.text().matches("\\d+ / 10")).text();
    }

    public String waitForCounter(String expected) {
        String seen = waitFor("counter " + expected, 5, nodes -> first(nodes, text(expected)).map(HmiNode::text).orElse(null));
        return seen != null ? seen : counter();
    }

    public void tapMobileNumberAfterDigit(int digits) {
        HmiNode field = require("the mobile number field", WAIT_SECS, n -> n.width() == 420 && n.height() == 64);
        int x = field.x() + 18 + Math.round(digits * 15.5f + (digits > 5 ? 8 : 0));
        hmi.tap(x, field.centerY());
    }

    // ═══════════════════════════════════════════════════════
    //  CODE STEP
    // ═══════════════════════════════════════════════════════

    public String sentTo() {
        HmiNode label = require("\"Sent to\" on the code step", WAIT_SECS, text("Sent to"));
        List<HmiNode> nodes = screen();
        return first(nodes, n -> Math.abs(n.y() - label.y()) < 4 && n.x() > label.x() && n.text().matches("\\d{5} \\d{5}"))
                .map(HmiNode::text).orElse("");
    }

    public String countdown() {
        List<HmiNode> nodes = screen();
        return first(nodes, text("Resend in")).flatMap(label -> first(nodes, n -> Math.abs(n.y() - label.y()) < 4
                && n.x() > label.x() && n.text().matches("\\d:\\d\\d"))).map(HmiNode::text).orElse("");
    }

    public String codeBoxes() {
        HmiNode title = require("Enter the code", WAIT_SECS, text("Enter the code"));
        return screen().stream().filter(HmiNode::onScreen)
                .filter(n -> n.y() > title.y() + 60 && n.y() < title.y() + 160 && n.height() > 40 && n.width() < 30 && n.text().matches("\\d"))
                .sorted((a, b) -> Integer.compare(a.x(), b.x()))
                .map(HmiNode::text).collect(Collectors.joining(" "));
    }

    public boolean waitUntilExpired(int secs) {
        return waitFor("the code to expire (Resend code)", secs, nodes -> first(nodes, text("Resend code")).orElse(null)) != null;
    }
}
