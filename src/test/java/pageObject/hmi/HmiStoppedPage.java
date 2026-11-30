package pageObject.hmi;

import java.util.Comparator;
import java.util.List;

import hmi.HmiNode;

/**
 * STOPPED (user's screenshots, 2026-11-12): STOP on WAITING > "Stop the machine?" > STOPPED with the full-screen
 * "Machine stopped — tentative reason" picker (an HmiReasonPage); after a reason and its scrap entry, the STOPPED main
 * screen: a stop timer ("0:40") left of the buttons, and a bar at the bottom with the tentative reason, its time,
 * "Tentative Reason", Change and "Update Actual Reason". Update Actual Reason opens "Confirm the actual stop reason"
 * ("Tentative: <reason>. Apply the actual reason to resume."), and an actual reason takes the machine back to WAITING.
 */
public class HmiStoppedPage extends HmiPage {

    public static final String TENTATIVE = "Machine stopped — tentative reason";
    public static final String GO_TO_MACHINE_SETUP = "GO TO MACHINE SETUP";
    public static final String ACTUAL = HmiLoginPage.ACTUAL_REASON;
    public static final String UPDATE_ACTUAL = "Update Actual Reason";

    public HmiReasonPage tentativeReasons() {
        return new HmiReasonPage(TENTATIVE);
    }

    public HmiReasonPage actualReasons() {
        return new HmiReasonPage(ACTUAL);
    }

    /** The texts of the bar at the bottom of the STOPPED main screen, left to right. */
    public List<String> bottomBar() {
        HmiNode update = require("\"" + UPDATE_ACTUAL + "\" at the bottom of STOPPED", WAIT_SECS, text(UPDATE_ACTUAL));
        return screen().stream().filter(HmiNode::onScreen).filter(n -> !n.text().isEmpty() && n.y() > update.y() - 60 && n.y() < update.y() + update.height() + 60)
                .sorted(Comparator.comparingInt(HmiNode::x).thenComparingInt(HmiNode::y)).map(HmiNode::text).toList();
    }

    /** The stop timer left of the buttons ("0:40"), "" when not shown. */
    public String stopTimer() {
        return first(screen(), n -> n.text().matches("\\d+:\\d{2}") && n.x() < 200 && n.y() > 150 && n.y() < 300).map(HmiNode::text).orElse("");
    }
}
