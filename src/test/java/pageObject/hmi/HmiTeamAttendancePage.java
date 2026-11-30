package pageObject.hmi;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import hmi.HmiNode;

/**
 * The HMI's "Team Attendance" popup. It opens when a team is tapped on the LOGOFF screen (the team lead is signed in
 * at that tap, the IDLE screen is already behind the popup) and from the team chip on IDLE. The lead sits in the top
 * row; members not present are on the left (tap a row to mark them present), members present on the right (the exit
 * icon "Mark absent" takes them back). Changes stay pending until Save (n); Cancel and the close X drop them.
 */
public class HmiTeamAttendancePage extends HmiPage {

    private static final String DOT = "·";
    private static final int COLUMN_SPLIT_X = 640;

    public record Member(String name, String status) {
    }

    public boolean isOpen(int secs) {
        return waitFor("the Team Attendance popup", secs,
                nodes -> first(nodes, text("Team Attendance")).isPresent() && first(nodes, desc("Close")).isPresent() ? Boolean.TRUE : null) != null;
    }

    private HmiNode title() {
        return require("the Team Attendance title", WAIT_SECS, text("Team Attendance"));
    }

    public String team() {
        HmiNode title = title();
        return first(screen(), n -> n.x() == title.x() && n.y() > title.y() && n.y() < title.y() + 40 && !n.text().isEmpty())
                .map(HmiNode::text).orElse("");
    }

    public String counter() {
        return require("the \"n / m present\" counter", WAIT_SECS, n -> n.text().matches("\\d+ / \\d+ present")).text();
    }

    // ═══════════════════════════════════════════════════════
    //  THE TEAM LEAD ROW
    // ═══════════════════════════════════════════════════════

    public String leadName() {
        HmiNode tag = require("the TEAM LEAD tag", WAIT_SECS, text("TEAM LEAD"));
        return first(screen(), n -> Math.abs(n.y() - tag.y()) < 6 && n.x() > 180 && n.x() < tag.x() && !n.text().isEmpty())
                .map(HmiNode::text).orElse("");
    }

    public List<String> leadTags() {
        HmiNode tag = require("the TEAM LEAD tag", WAIT_SECS, text("TEAM LEAD"));
        return screen().stream().filter(HmiNode::onScreen)
                .filter(n -> Math.abs(n.y() - tag.y()) < 6 && n.x() >= tag.x() && n.x() < COLUMN_SPLIT_X && !n.text().isEmpty())
                .sorted(Comparator.comparingInt(HmiNode::x)).map(HmiNode::text).collect(Collectors.toList());
    }

    public String leadStatus() {
        return require("the team lead's status", WAIT_SECS, n -> n.text().startsWith("Present " + DOT + " signed in at")).text();
    }

    // ═══════════════════════════════════════════════════════
    //  MEMBERS
    // ═══════════════════════════════════════════════════════

    private HmiNode leftHint() {
        return require("\"Tap a member to mark them present\"", WAIT_SECS, text("Tap a member to mark them present"));
    }

    private HmiNode rightHint() {
        return require("\"Tap the exit icon to mark someone absent\"", WAIT_SECS, text("Tap the exit icon to mark someone absent"));
    }

    /**
     * Members on the left: each row is one node whose text and description are the member's name, aligned with the
     * hint above the list (the IDLE screen behind the popup is in the tree too, so position matters).
     */
    public List<String> notPresentMembers() {
        HmiNode hint = leftHint();
        return screen().stream().filter(HmiNode::onScreen)
                .filter(n -> Math.abs(n.x() - hint.x()) <= 10 && n.width() > 400 && n.y() > hint.y() && n.y() < 680
                        && !n.text().isEmpty() && n.text().equals(n.description()))
                .sorted(Comparator.comparingInt(HmiNode::y)).map(HmiNode::text).collect(Collectors.toList());
    }

    /** Members on the right: the avatar (described with the name), and the status line right of it. */
    public List<Member> presentMembers() {
        HmiNode hint = rightHint();
        List<HmiNode> nodes = screen();
        return nodes.stream().filter(HmiNode::onScreen)
                .filter(n -> n.x() >= hint.x() && n.x() < hint.x() + 30 && n.y() > hint.y() && n.y() < 680 && n.text().isEmpty()
                        && !n.description().isEmpty() && !n.description().equals("Mark absent") && n.width() <= 60)
                .sorted(Comparator.comparingInt(HmiNode::y))
                .map(avatar -> new Member(avatar.description(), first(nodes, n -> n.x() > avatar.x() + avatar.width() && n.y() > avatar.y() + 10
                        && n.y() < avatar.y() + 40 && !n.text().isEmpty()).map(HmiNode::text).orElse("")))
                .collect(Collectors.toList());
    }

    public String presentStatusOf(String member) {
        return presentMembers().stream().filter(m -> m.name().equals(member)).map(Member::status).findFirst()
                .orElseThrow(() -> new IllegalStateException("HMI Team Attendance: " + member + " is not in the Present list. The HMI showed: " + visibleTexts()));
    }

    public int markAbsentIcons() {
        return (int) screen().stream().filter(HmiNode::onScreen).filter(desc("Mark absent")).count();
    }

    public String notPresentCount() {
        return countRightOf("Team members");
    }

    public String presentCount() {
        return countRightOf("Present");
    }

    private String countRightOf(String heading) {
        HmiNode label = require("\"" + heading + "\"", WAIT_SECS, text(heading).and(n -> n.y() > 250 && n.y() < 300));
        return first(screen(), n -> Math.abs(n.y() - label.y()) < 6 && n.x() > label.x() && n.text().startsWith(DOT))
                .map(n -> n.text().substring(1).trim()).orElse("");
    }

    public String footer() {
        HmiNode cancel = require("the Cancel button", WAIT_SECS, text("Cancel").and(n -> n.y() > 600));
        return first(screen(), n -> n.x() < cancel.x() && Math.abs(n.centerY() - cancel.centerY()) < 12 && !n.text().isEmpty())
                .map(HmiNode::text).orElse("");
    }

    /** "Done" while nothing changed, "Save (n)" with n pending changes. */
    public String confirmButton() {
        return require("the Done / Save button", WAIT_SECS, n -> n.y() > 600 && n.x() > 900 && n.text().matches("Done|Save \\(\\d+\\)")).text();
    }

    // ═══════════════════════════════════════════════════════
    //  ACTIONS
    // ═══════════════════════════════════════════════════════

    public void markPresent(String member) {
        int before = presentMembers().size();
        HmiNode hint = leftHint();
        HmiNode row = require(member + " in the Team members list", WAIT_SECS,
                n -> Math.abs(n.x() - hint.x()) <= 10 && n.width() > 400 && n.y() > hint.y() && n.text().equals(HmiNode.normalize(member))
                        && n.description().equals(n.text()));
        hmi.tap(row);
        if (waitFor(member + " moved to Present", 5, nodes -> presentMembers().size() == before + 1 ? Boolean.TRUE : null) == null) {
            throw new IllegalStateException("HMI Team Attendance: tapping " + member + " did not move them to Present. The HMI showed: " + visibleTexts());
        }
    }

    public void markAbsent(String member) {
        Member present = presentMembers().stream().filter(m -> m.name().equals(member)).findFirst()
                .orElseThrow(() -> new IllegalStateException("HMI Team Attendance: " + member + " is not in the Present list. The HMI showed: " + visibleTexts()));
        HmiNode avatar = require(member + " in the Present list", WAIT_SECS, desc(present.name()).and(n -> n.x() > COLUMN_SPLIT_X));
        HmiNode exit = require("the exit icon of " + member, WAIT_SECS, desc("Mark absent").and(n -> Math.abs(n.y() - avatar.y()) < 8));
        hmi.tap(exit);
        if (waitFor(member + " back in Team members", 5, nodes -> notPresentMembers().contains(member) ? Boolean.TRUE : null) == null) {
            throw new IllegalStateException("HMI Team Attendance: the exit icon did not move " + member + " back to Team members. The HMI showed: " + visibleTexts());
        }
    }

    public void markAllPresent() {
        tap("Mark all present");
        if (waitFor("everyone present", 5, nodes -> first(nodes, text("Everyone is present")).isPresent() ? Boolean.TRUE : null) == null) {
            throw new IllegalStateException("HMI Team Attendance: Mark all present left members unmarked. The HMI showed: " + visibleTexts());
        }
    }

    public void confirm() {
        String button = confirmButton();
        tap(button);
        if (waitFor("the Team Attendance popup to close", 10, nodes -> first(nodes, text("Team Attendance")).isEmpty() ? Boolean.TRUE : null) == null) {
            throw new IllegalStateException("HMI Team Attendance stayed open after " + button + ". The HMI showed: " + visibleTexts());
        }
    }

    public void cancel() {
        tap("Cancel");
        if (waitFor("the Team Attendance popup to close", 10, nodes -> first(nodes, text("Team Attendance")).isEmpty() ? Boolean.TRUE : null) == null) {
            throw new IllegalStateException("HMI Team Attendance stayed open after Cancel. The HMI showed: " + visibleTexts());
        }
    }

    public void close() {
        hmi.tap(require("the close X", WAIT_SECS, desc("Close")));
        if (waitFor("the Team Attendance popup to close", 10, nodes -> first(nodes, text("Team Attendance")).isEmpty() ? Boolean.TRUE : null) == null) {
            throw new IllegalStateException("HMI Team Attendance stayed open after its close X. The HMI showed: " + visibleTexts());
        }
    }
}
