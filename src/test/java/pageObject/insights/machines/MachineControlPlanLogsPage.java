package pageObject.insights.machines;

import java.util.ArrayList;
import java.util.List;

import io.appium.java_client.android.AndroidDriver;
import utilities.Locators;
import utilities.ScreenSnapshot.Node;

/**
 * Machine Information > ⋮ > Control Plan Logs: one card per Control Plan sign-off in the selected range, newest first:
 * "# <id>\n<job sheet>\n<type>" (Setup Verification, First Piece Approval), Product, "<approver> (Role)" Approved By,
 * Approved At and, once evidence was sent, Updated At.
 */
public class MachineControlPlanLogsPage extends ProductionPlanBasePage {

    private static final String CARD = "cpApprovalLogs_approvalCard_(\\d+)";

    public record Log(int id, String jobSheet, String type, String product, String approver, String approvedAt, String updatedAt) {
    }

    public MachineControlPlanLogsPage(AndroidDriver driver) {
        super(driver);
    }

    /** The screen with its cards loaded: the cards come a moment after the range button (none at all in an empty range). */
    public boolean isOpen(int secs) {
        if (!elementUtils.waitForPresence(Locators.id("cpLogsPage_dateRangeFilterButton"), secs)) return false;
        elementUtils.waitForPresence(Locators.idMatching(CARD), 10);
        return true;
    }

    /** The cards on screen (the newest ones, at the top of the list). */
    public List<Log> logs() {
        List<Node> nodes = snapshot();
        List<Log> logs = new ArrayList<>();
        for (Node card : byIdPattern(nodes, CARD)) {
            String id = card.id().replaceAll("\\D+", "");
            String[] lines = card.desc().split("\n");
            logs.add(new Log(Integer.parseInt(id), lines.length > 1 ? lines[1].trim() : "", lines.length > 2 ? lines[2].trim() : "",
                    firstLine(nodes, "cpApprovalLogs_product_" + id), firstLine(nodes, "cpApprovalLogs_approver_" + id),
                    firstLine(nodes, "cpApprovalLogs_approvedAt_" + id), firstLine(nodes, "cpApprovalLogs_updatedAt_" + id)));
        }
        return logs;
    }

    private static String firstLine(List<Node> nodes, String id) {
        Node n = byId(nodes, id);
        return n == null ? "" : n.desc().split("\n")[0].trim();
    }

    public int newestId() {
        return logs().stream().mapToInt(Log::id).max().orElse(0);
    }

    /** The log with this id among the cards on screen, or null. */
    public Log log(int id) {
        return logs().stream().filter(l -> l.id() == id).findFirst().orElse(null);
    }

    /**
     * Opens the log's "Check Approval" popup, where its evidence is sent: a left swipe on the card shows its Edit action
     * (cpApprovalLogs_editSlide_<id>).
     */
    public void openEvidence(int id) {
        Node card = byId(snapshot(), "cpApprovalLogs_approvalCard_" + id);
        if (card == null) throw new IllegalStateException("Customer app Control Plan Logs: no card #" + id + " on screen. It lists " + logs());
        String edit = "cpApprovalLogs_editSlide_" + id;
        for (int swipe = 0; swipe < 2 && !elementUtils.waitForPresence(Locators.id(edit), swipe == 0 ? 0 : 2); swipe++) {
            slowSwipeLeft(card.box());
        }
        tapRequired(Locators.id(edit), "the Edit action of Control Plan Log #" + id);
        if (!elementUtils.waitForPresence(Locators.description("Check Approval"), 10)) {
            throw new IllegalStateException("Customer app: Edit on Control Plan Log #" + id + " did not open Check Approval. On screen: " + visibleMessages());
        }
    }
}
