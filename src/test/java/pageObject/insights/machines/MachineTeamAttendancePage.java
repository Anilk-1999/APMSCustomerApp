package pageObject.insights.machines;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import io.appium.java_client.android.AndroidDriver;
import utilities.Locators;
import utilities.ScreenSnapshot.Node;

/**
 * Machine Information > ⋮ > Team Attendance: one card per team and shift in the selected range ("#OPTA0003\nteam 2\n
 * <shift>", the lead's line under it), and Attendance Details behind a card: every member of the team with IN / OUT,
 * First In, Last Out and the sessions (In, Out, Duration).
 */
public class MachineTeamAttendancePage extends ProductionPlanBasePage {

    private static final String CARD = "teamAttendancePage_card_[0-9a-f-]+";
    private static final String MEMBER = "teamAttendanceDetail_member_\\d+";
    private static final String SESSION = "teamAttendanceDetail_session_\\d+";

    public record AttendanceCard(String id, String teamCode, String team, String shift) {
    }

    /**
     * A member on Attendance Details. lines: "#OPA0003 · Team Lead", "IN|OUT", [total], name, "First In", <late>,
     * "Last Out", <Active | early/late>, or "#OPA0001", "OUT", name, "No sessions recorded".
     */
    public record Member(String code, boolean lead, String state, String name, String firstIn, String lastOut, boolean noSessions, String sessionsToggleId) {
    }

    public record Session(String in, String out, String duration) {
    }

    public MachineTeamAttendancePage(AndroidDriver driver) {
        super(driver);
    }

    public boolean isOpen(int secs) {
        return elementUtils.waitForPresence(Locators.id("teamAttendancePage_dateRangeFilterButton"), secs);
    }

    public String selectedRange() {
        Node range = byId(snapshot(), "teamAttendancePage_dateRangeFilterButton");
        return range == null ? "" : range.desc().replace('\n', ' ').trim();
    }

    public List<AttendanceCard> cards() {
        List<AttendanceCard> cards = new ArrayList<>();
        for (Node n : byIdPattern(snapshot(), CARD)) {
            String[] lines = n.desc().split("\n");
            cards.add(new AttendanceCard(n.id().substring("teamAttendancePage_card_".length()), lines[0].trim(),
                    lines.length > 1 ? lines[1].trim() : "", lines.length > 2 ? lines[2].trim() : ""));
        }
        return cards;
    }

    public static boolean sameShift(String a, String b) {
        return a.replaceAll("[–—-]", "-").replaceAll("\\s+", " ").equals(b.replaceAll("[–—-]", "-").replaceAll("\\s+", " "));
    }

    public void openCard(AttendanceCard card) {
        tapRequired(Locators.id("teamAttendancePage_card_" + card.id()), "the attendance card " + card.teamCode() + " " + card.shift());
        if (!elementUtils.waitForPresence(Locators.idMatching(MEMBER), 15)) {
            throw new IllegalStateException("Customer app: Attendance Details did not open from " + card.teamCode() + ". On screen: " + visibleMessages());
        }
    }

    // ═══════════════════════════════════════════════════════
    //  ATTENDANCE DETAILS
    // ═══════════════════════════════════════════════════════

    public String detailsMemberCount() {
        for (Node n : snapshot()) {
            String[] lines = n.desc().split("\n");
            if (lines.length == 2 && lines[0].trim().equals("Team Members")) return lines[1].trim();
        }
        return "";
    }

    public List<Member> members() {
        List<Node> nodes = snapshot();
        List<Member> members = new ArrayList<>();
        for (Node n : byIdPattern(nodes, MEMBER)) {
            members.add(parseMember(n.desc(), n.id().replace("teamAttendanceDetail_member_", "teamAttendanceDetail_sessionsToggle_")));
        }
        return members;
    }

    static Member parseMember(String desc, String toggleId) {
        List<String> lines = Arrays.stream(desc.split("\n")).map(String::trim).toList();
        String[] head = lines.get(0).split("·");
        String code = head[0].trim().replaceFirst("^#", "");
        boolean lead = head.length > 1 && head[1].trim().equals("Team Lead");
        String state = lines.size() > 1 ? lines.get(1) : "";
        boolean none = lines.contains("No sessions recorded");
        int firstIn = lines.indexOf("First In");
        int lastOut = lines.indexOf("Last Out");
        String name = none ? lines.get(lines.indexOf("No sessions recorded") - 1) : firstIn > 0 ? lines.get(firstIn - 1) : "";
        return new Member(code, lead, state, name, firstIn > 0 && firstIn + 1 < lines.size() ? lines.get(firstIn + 1) : "",
                lastOut > 0 && lastOut + 1 < lines.size() ? lines.get(lastOut + 1) : "", none, toggleId);
    }

    public Member member(String name) {
        for (Member m : members()) if (m.name().equals(name)) return m;
        throw new IllegalStateException("Customer app Attendance Details lists no member \"" + name + "\". It lists: " + members());
    }

    /** Opens the member's sessions (if closed) and reads them: "In\nOut\nDuration" rows inside the member's card. */
    public List<Session> sessions(String name) {
        Member m = member(name);
        if (m.noSessions()) return List.of();
        List<Node> nodes = snapshot();
        Node card = null;
        for (Node n : byIdPattern(nodes, MEMBER)) if (parseMember(n.desc(), "").name().equals(name)) card = n;
        if (card != null && !card.desc().contains("\nDuration")) {
            Node toggle = byId(nodes, m.sessionsToggleId());
            if (toggle == null) throw new IllegalStateException("Customer app Attendance Details: no Session toggle for " + name);
            tapNode(toggle);
            elementUtils.waitUntilTrue(name + "'s sessions open", 5, () -> {
                for (Node n : byIdPattern(snapshot(), MEMBER)) if (n.desc().contains(name) && n.desc().contains("\nDuration")) return true;
                return false;
            });
            nodes = snapshot();
            for (Node n : byIdPattern(nodes, MEMBER)) if (parseMember(n.desc(), "").name().equals(name)) card = n;
        }
        List<Session> sessions = new ArrayList<>();
        if (card == null) return sessions;
        for (Node s : byIdPattern(nodes, SESSION)) {
            if (s.top() < card.top() || s.bottom() > card.bottom()) continue;
            String[] lines = s.desc().split("\n");
            sessions.add(new Session(lines[0].trim(), lines.length > 1 ? lines[1].trim() : "", lines.length > 2 ? lines[2].trim() : ""));
        }
        return sessions;
    }

    public String sessionsToggle(String name) {
        Node toggle = byId(snapshot(), member(name).sessionsToggleId());
        return toggle == null ? "" : toggle.desc().trim();
    }
}
