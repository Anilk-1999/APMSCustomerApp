package pageObject.hmi;

import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import hmi.HmiNode;

/**
 * The popup that waits for a Control Plan check's evidence from the customer app: "Setup verification evidence" (after
 * the raw materials, in SETUP) or "First Piece Approval evidence" (in WAITING). "Upload ALL of the following in the APMS
 * app. ...", the kinds asked for (Image, Documents), a countdown (4m:58s), Refresh, and - for the setup verification
 * only - Later. It closes by itself once the customer app has sent everything.
 */
public class HmiEvidencePopup extends HmiPage {

    public static final String SETUP_VERIFICATION = "Setup verification evidence";
    public static final String FIRST_PIECE = "First Piece Approval evidence";
    /** After a Switch Job's In-Process Quality Check, once its raw material is submitted (run 21, 2026-11-13). */
    public static final String IN_PROCESS_QUALITY_CHECK = "In-Process Quality Check evidence";
    /** The evidence popups that hold WAITING until the customer app has sent everything (no Later). */
    public static final java.util.List<String> ON_WAITING = java.util.List.of(FIRST_PIECE, IN_PROCESS_QUALITY_CHECK);
    private static final Pattern COUNTDOWN = Pattern.compile("(\\d+)m:(\\d{2})s");

    private final String title;

    public HmiEvidencePopup(String title) {
        this.title = title;
    }

    public boolean isOpen(int secs) {
        return waitFor("the " + title + " popup", secs, nodes -> first(nodes, text(title)).isPresent() ? Boolean.TRUE : null) != null;
    }

    public boolean isClosed(int secs) {
        return waitFor("the " + title + " popup to close", secs, nodes -> first(nodes, text(title)).isEmpty() ? Boolean.TRUE : null) != null;
    }

    private List<HmiNode> after(List<HmiNode> nodes) {
        HmiNode heading = first(nodes, text(title)).orElseThrow(() -> new IllegalStateException("HMI: no \"" + title + "\". The HMI showed: " + visibleTexts()));
        return nodes.stream().filter(HmiNode::onScreen).filter(n -> n.index() > heading.index()).collect(Collectors.toList());
    }

    public String instruction() {
        return after(screen()).stream().filter(n -> n.text().startsWith("Upload")).map(HmiNode::text).findFirst().orElse("");
    }

    private HmiNode countdownNode(List<HmiNode> popup) {
        return popup.stream().filter(n -> COUNTDOWN.matcher(n.text()).matches()).findFirst().orElse(null);
    }

    /** The kinds of evidence asked for, left to right: the labels between the instruction and the countdown. */
    public List<String> asks() {
        List<HmiNode> popup = after(screen());
        HmiNode instruction = popup.stream().filter(n -> n.text().startsWith("Upload")).findFirst().orElse(null);
        HmiNode countdown = countdownNode(popup);
        if (instruction == null || countdown == null) return List.of();
        return popup.stream().filter(n -> n.y() >= instruction.y() + instruction.height() && n.y() < countdown.y() && !n.text().isEmpty())
                .sorted(Comparator.comparingInt(HmiNode::x)).map(HmiNode::text).collect(Collectors.toList());
    }

    /** The countdown in seconds, or -1 when the popup shows none. */
    public int countdownSeconds() {
        HmiNode node = countdownNode(after(screen()));
        if (node == null) return -1;
        Matcher m = COUNTDOWN.matcher(node.text());
        return m.matches() ? Integer.parseInt(m.group(1)) * 60 + Integer.parseInt(m.group(2)) : -1;
    }

    public boolean offers(String button) {
        return after(screen()).stream().anyMatch(text(button));
    }

    public void tapButton(String button) {
        hmi.tap(after(screen()).stream().filter(text(button)).findFirst()
                .orElseThrow(() -> new IllegalStateException("HMI " + title + ": no " + button + ". The HMI showed: " + visibleTexts())));
    }
}
