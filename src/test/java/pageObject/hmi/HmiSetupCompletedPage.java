package pageObject.hmi;

import java.util.List;
import java.util.Optional;

import hmi.HmiNode;

/**
 * "Setup Completed!" - "The machine is ready for production.": OPERATOR (name, "Operator · ID <code>", the product),
 * TOTAL PRODUCT SETUP TIME (ALLOCATED, USAGE, "Exceeded allocated time by ..." when over), APPROVALS (each approval
 * with its approver and "11 Nov 2026, 08:59 PM") and "Proceed To Production".
 */
public class HmiSetupCompletedPage extends HmiPage {

    public static final String TITLE = "Setup Completed!";

    public boolean isOpen(int secs) {
        return waitFor("Setup Completed!", secs, nodes -> first(nodes, text(TITLE)).isPresent()
                && first(nodes, text("Proceed To Production")).isPresent() ? Boolean.TRUE : null) != null;
    }

    public boolean isClosed(int secs) {
        return waitFor("Setup Completed! to close", secs, nodes -> first(nodes, text(TITLE)).isEmpty() ? Boolean.TRUE : null) != null;
    }

    private static Optional<HmiNode> below(List<HmiNode> nodes, HmiNode label, int from, int to) {
        return nodes.stream().filter(HmiNode::onScreen).filter(n -> n.y() > label.y() + from && n.y() < label.y() + to
                && n.x() >= label.x() - 10 && n.x() < label.x() + 60 && !n.text().isEmpty()).findFirst();
    }

    /** The value under a label: OPERATOR > the name, ALLOCATED and USAGE > the times. */
    public String under(String label) {
        List<HmiNode> nodes = screen();
        HmiNode heading = first(nodes, text(label)).orElseThrow(() -> new IllegalStateException("HMI Setup Completed!: no " + label + ". The HMI showed: " + visibleTexts()));
        int from = label.equals("OPERATOR") ? 20 : 10;
        return below(nodes, heading, from, 60).map(HmiNode::text).orElse("");
    }

    /** "Operator · ID OPA0003" -> "OPA0003". */
    public String operatorId() {
        return first(screen(), n -> n.text().startsWith("Operator") && n.text().contains("ID ")).map(n -> n.text().replaceFirst(".*ID\\s+", "")).orElse("");
    }

    public boolean shows(String text) {
        return first(screen(), text(text)).isPresent();
    }

    /**
     * An approval switched off: "Not required" on its row under APPROVALS (next to its title or just under it, the
     * nearest such label to this title). Null when the approval is not listed.
     */
    public Boolean notRequired(String check) {
        List<HmiNode> nodes = screen();
        HmiNode approvals = first(nodes, text("APPROVALS")).orElse(null);
        if (approvals == null) return null;
        HmiNode title = first(nodes, text(check).and(n -> n.y() > approvals.y())).orElse(null);
        if (title == null) return null;
        return nodes.stream().filter(HmiNode::onScreen).filter(text("Not required"))
                .anyMatch(n -> Math.abs(n.centerY() - title.centerY()) < 20 || (n.y() > title.y() && n.y() < title.y() + 45 && Math.abs(n.x() - title.x()) < 60));
    }

    /** An approval under APPROVALS: [approver, time], or an empty list when it is not listed. */
    public List<String> approval(String check) {
        List<HmiNode> nodes = screen();
        HmiNode approvals = first(nodes, text("APPROVALS")).orElse(null);
        if (approvals == null) return List.of();
        HmiNode title = first(nodes, text(check).and(n -> n.y() > approvals.y())).orElse(null);
        if (title == null) return List.of();
        String approver = nodes.stream().filter(HmiNode::onScreen).filter(n -> n.y() > title.y() + 20 && n.y() < title.y() + 50
                && n.x() >= title.x() && n.x() < title.x() + 60 && n.text().length() > 2).map(HmiNode::text).findFirst().orElse("");
        String time = nodes.stream().filter(HmiNode::onScreen).filter(n -> n.y() > title.y() + 45 && n.y() < title.y() + 75
                && n.x() >= title.x() && n.x() < title.x() + 60 && !n.text().isEmpty()).map(HmiNode::text).findFirst().orElse("");
        return List.of(approver, time);
    }
}
