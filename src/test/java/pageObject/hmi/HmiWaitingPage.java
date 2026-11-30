package pageObject.hmi;

import java.util.Comparator;
import java.util.List;

import hmi.HmiNode;

/**
 * WAITING, after "Proceed To Production" (the machine may run; production waits for its first piece): "auto-stop
 * hh:mm:ss" in the top bar; Scrap, Rejection, Machine Setup, Switch Job and Exit Production at the top; JOB SHEET (job
 * sheet, product, Product GID, Conversion Value "1 Pcs = 2 Kg", RAW MATERIAL (EST.) with the raw material, "coil
 * <serial>" and "<left> left · ~<n> pcs"), FIRST PIECE APPROVED (Approver, Approver ID, Approved at), LIVE PRODUCTION
 * (PRODUCTION, TARGET, APPROVED, REJECT, COMPLETION), and STOP. Exit Production asks "Exit production?" first.
 */
public class HmiWaitingPage extends HmiPage {

    public static final String EXIT = "Exit Production";
    public static final String EXIT_CONFIRM = "Exit production?";

    /** "auto-stop 12:56:10" -> "12:56:10", "" when not shown. */
    public String autoStop() {
        return first(screen(), n -> n.text().startsWith("auto-stop ")).map(n -> n.text().substring("auto-stop ".length())).orElse("");
    }

    /** The value right of a label on the same row (Product GID, Conversion Value, Approver, Approver ID, Approved at). */
    public String rightOf(String label) {
        List<HmiNode> nodes = screen();
        HmiNode heading = first(nodes, text(label).and(n -> n.x() < 400)).orElseThrow(
                () -> new IllegalStateException("HMI WAITING: no " + label + ". The HMI showed: " + visibleTexts()));
        return first(nodes, n -> Math.abs(n.centerY() - heading.centerY()) < 6 && n.x() > heading.x() + heading.width() && n.x() < 400 && !n.text().isEmpty())
                .map(HmiNode::text).orElse("");
    }

    /** The lines of the JOB SHEET block under its heading, top to bottom (job sheet, product, ...). */
    public List<String> jobSheetLines() {
        List<HmiNode> nodes = screen();
        HmiNode heading = first(nodes, text("JOB SHEET").and(n -> n.x() < 200)).orElseThrow(
                () -> new IllegalStateException("HMI WAITING: no JOB SHEET block. The HMI showed: " + visibleTexts()));
        return nodes.stream().filter(HmiNode::onScreen).filter(n -> n.x() < 400 && n.y() > heading.y() && n.y() < 700 && !n.text().isEmpty())
                .sorted(Comparator.comparingInt(HmiNode::y)).map(HmiNode::text).toList();
    }

    /** A LIVE PRODUCTION counter: the number under PRODUCTION, TARGET, APPROVED or REJECT. */
    public String counter(String label) {
        List<HmiNode> nodes = screen();
        HmiNode heading = first(nodes, text(label).and(n -> n.x() > 400 && n.x() < 1100 && n.y() > 300 && n.y() < 600)).orElseThrow(
                () -> new IllegalStateException("HMI WAITING: no " + label + " counter. The HMI showed: " + visibleTexts()));
        return first(nodes, n -> Math.abs(n.x() - heading.x()) < 6 && n.y() > heading.y() && n.y() < heading.y() + 40 && n.text().matches("\\d+"))
                .map(HmiNode::text).orElse("");
    }

    public HmiNode exitButton() {
        return require("Exit Production at the top", WAIT_SECS, text(EXIT).and(n -> n.y() < 300));
    }

    /** "Exit production?" comes before the screen behind it in the HMI's tree; its own Exit Production sits below its title. */
    public void confirmExit() {
        HmiNode title = require(EXIT_CONFIRM, WAIT_SECS, text(EXIT_CONFIRM));
        tapUncovered(require("the Exit Production of \"" + EXIT_CONFIRM + "\"", WAIT_SECS, text(EXIT).and(n -> n.y() > title.y() + 40 && n.y() < title.y() + 160)));
    }

    // ═══════════════════════════════════════════════════════
    //  THE JOURNEY'S ACTIONS ON WAITING (user's screenshots, 2026-11-12)
    // ═══════════════════════════════════════════════════════

    public static final String STOP = "STOP";
    public static final String STOP_CONFIRM = "Stop the machine?";
    public static final String SWITCH_JOB = "Switch Job";

    /** Scrap, Rejection, Machine Setup, Switch Job or Exit Production: the row of buttons at the top of WAITING. */
    public void tapTopButton(String label) {
        tapUncovered(require(label + " at the top of WAITING", WAIT_SECS, text(label).and(n -> n.y() < 300 && n.onScreen())));
    }

    /** Whether the row of buttons at the top of WAITING has this one. */
    public boolean offersTopButton(String label) {
        return first(screen(), text(label).and(n -> n.y() < 300 && n.onScreen())).isPresent();
    }

    /** The big STOP button at the bottom of WAITING (the dialog's own STOP comes later, under "Stop the machine?"). */
    public void tapStop() {
        HmiNode stop = require("STOP at the bottom of WAITING", WAIT_SECS, text(STOP).and(n -> n.y() > 450 && n.onScreen()));
        // banners above WAITING (Upcoming Maintenance, an overdue manual health) push STOP half under the footer (y 755+,
        // 2026-11-19): its middle is then off screen, so the tap goes on its visible part
        if (stop.centerY() > 745) {
            hmi.tap(stop.centerX(), Math.min(745, stop.y() + 12));
        } else {
            tapUncovered(stop);
        }
    }

    /** "Stop the machine?" - "Production stops and you will be asked for the stop reason." Cancel / STOP: its own STOP. */
    public void confirmStop() {
        HmiNode title = require(STOP_CONFIRM, WAIT_SECS, text(STOP_CONFIRM));
        tapUncovered(require("the STOP of \"" + STOP_CONFIRM + "\"", WAIT_SECS, text(STOP).and(n -> n.y() > title.y() + 40 && n.y() < title.y() + 200)));
    }

    /**
     * SELECT A JOB SHEET opened by Switch Job ends with Cancel / Switch Job: its Switch Job is the lowest one on screen.
     * The tap has taken when the next screen comes - the scrap entry, the rejection entry, the approval panel or the
     * Switch Job raw materials, listed after the button in the tree (the job sheet screen itself stays in the HMI's tree
     * beneath it: run 72, 2026-11-18) - or the job sheet screen is gone. A tap with neither (a toast came over the button,
     * run 68) is tapped again once; a screen that never moves on fails here, not later.
     */
    public void confirmSwitchJob() {
        for (int tap = 1; tap <= 2; tap++) {
            HmiNode button = screen().stream().filter(HmiNode::onScreen).filter(text(SWITCH_JOB)).max(Comparator.comparingInt(HmiNode::y))
                    .orElseThrow(() -> new IllegalStateException("HMI: no Switch Job button. The HMI showed: " + visibleTexts()));
            if (button.y() < 300) throw new IllegalStateException("HMI: only the WAITING Switch Job is on screen, not the job sheet screen's. The HMI showed: " + visibleTexts());
            if (!button.enabled()) throw new IllegalStateException("HMI: the job sheet screen's Switch Job is disabled (no product picked?). The HMI showed: " + visibleTexts());
            tapUncovered(button);
            java.util.function.Predicate<HmiNode> nextScreen = text(HmiScrapEntryPage.TITLE).or(text(HmiRejectionEntryPage.TITLE))
                    .or(text("Select an approver.")).or(text(HmiRawMaterialPage.SWITCH_JOB_SUBTITLE)).and(n -> n.index() > button.index());
            if (waitFor("the screen after Switch Job", 8, nodes -> first(nodes, nextScreen).isPresent()
                    || first(nodes, n -> n.text().matches(JOB_SHEETS_TITLE)).isEmpty() ? Boolean.TRUE : null) != null) return;
            System.out.println("[HMI] no screen came after Switch Job tap " + tap);
        }
        throw new IllegalStateException("HMI: nothing came after the job sheet screen's Switch Job was tapped twice. The HMI showed: " + visibleTexts());
    }

    private static final String JOB_SHEETS_TITLE = "SELECT A JOB SHEET \\(\\d+\\)";

    /** The operator's name in the top bar (right), tapped to open the operator's profile (with Change Team). */
    public void openOperatorProfile(String operator) {
        hmi.tap(require("the operator " + operator + " in the top bar", WAIT_SECS, text(operator).and(n -> n.y() < 80 && n.x() > 900)));
    }

    public boolean showsOperator(String operator) {
        return first(screen(), text(operator).and(n -> n.y() < 80 && n.x() > 900)).isPresent();
    }

    public static final String CHANGE_TEAM_QUESTION = "Which team is taking over the machine?";

    /**
     * The team cards of Change Team (operator profile > Change Team), one shown at a time between two arrows. A card is one
     * node: its text is the team's CODE and its description the team lead; the team's name is drawn on the card but is not
     * in the HMI's accessibility tree (run 22, 2026-11-13: "OT002" described "Aru" for APMS Team 001).
     */
    public List<HmiNode> changeTeamCards(int secs) {
        List<HmiNode> cards = waitFor("the Change Team cards", secs, nodes -> {
            HmiNode question = first(nodes, text(CHANGE_TEAM_QUESTION)).orElse(null);
            if (question == null) return null;
            List<HmiNode> now = nodes.stream().filter(HmiNode::onScreen).filter(n -> n.index() > question.index() && n.y() > question.y()
                    && n.height() > 200 && !n.text().isEmpty() && !n.description().isEmpty()).toList();
            return now.isEmpty() ? null : now;
        });
        return cards == null ? List.of() : cards;
    }

    /** Taps the Change Team card of this team code. */
    public void pickChangeTeamCard(HmiNode card) {
        hmi.tap(card);
    }
}
