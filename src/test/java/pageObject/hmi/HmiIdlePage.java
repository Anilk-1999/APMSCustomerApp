package pageObject.hmi;

import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import hmi.HmiNode;

/**
 * The HMI's IDLE screen: a team is signed in, the machine does not run. Top bar "IDLE | auto-logout HH:MM:SS" (an
 * inactivity countdown that starts again on every touch), greeting, Log out, the signed-in team and operator, and four
 * tiles. The tiles' subtitles are not in the screen's accessibility (docs finding F15), so only their names are read.
 */
public class HmiIdlePage extends HmiPage {

    private static final Pattern AUTO_LOGOUT = Pattern.compile("auto-logout (\\d{2}):(\\d{2}):(\\d{2})");
    public static final List<String> TILES = List.of("Machine Setup", "Production", "Maintenance", "Sync Data");

    public boolean isOpen(int secs) {
        return waitFor("the IDLE screen", secs, nodes -> first(nodes, text("IDLE").and(n -> n.y() < 56)).isPresent()
                && first(nodes, desc("Log out")).isPresent() && first(nodes, text("TEAMS SIGNED IN")).isPresent() ? Boolean.TRUE : null) != null;
    }

    public String autoLogout() {
        return require("the auto-logout countdown", WAIT_SECS, n -> n.y() < 56 && AUTO_LOGOUT.matcher(n.text()).matches()).text();
    }

    public int autoLogoutSeconds() {
        Matcher m = AUTO_LOGOUT.matcher(autoLogout());
        if (!m.matches()) {
            throw new IllegalStateException("HMI auto-logout is not HH:MM:SS");
        }
        return Integer.parseInt(m.group(1)) * 3600 + Integer.parseInt(m.group(2)) * 60 + Integer.parseInt(m.group(3));
    }

    public String greeting() {
        return require("the greeting", WAIT_SECS, n -> n.text().startsWith("Welcome Back, Good ")).text();
    }

    private HmiNode signedInLabel() {
        return require("TEAMS SIGNED IN", WAIT_SECS, text("TEAMS SIGNED IN"));
    }

    public List<String> signedInTeams() {
        return screen().stream().filter(HmiNode::onScreen).filter(desc("Team")).filter(n -> !n.text().isEmpty())
                .sorted(Comparator.comparingInt(HmiNode::x)).map(HmiNode::text).collect(Collectors.toList());
    }

    public String operatorName() {
        HmiNode label = signedInLabel();
        return first(screen(), n -> n.x() == label.x() && n.y() > label.y() + 20 && n.y() < label.y() + 60 && !n.text().isEmpty())
                .map(HmiNode::text).orElse("");
    }

    public String operatorCode() {
        HmiNode label = signedInLabel();
        return first(screen(), n -> n.x() == label.x() && n.y() > label.y() && n.text().matches("[A-Z]{3}\\d{4}")).map(HmiNode::text).orElse("");
    }

    public String operatorPhone() {
        HmiNode icon = require("the operator's phone icon", WAIT_SECS, desc("Phone"));
        return first(screen(), n -> Math.abs(n.centerY() - icon.centerY()) < 8 && n.x() > icon.x() && n.text().matches("\\d{6,}"))
                .map(HmiNode::text).orElse("");
    }

    public String operatorRating() {
        HmiNode icon = require("the operator's phone icon", WAIT_SECS, desc("Phone"));
        return first(screen(), n -> Math.abs(n.centerY() - icon.centerY()) < 8 && n.x() > icon.x() && n.text().matches("\\d+\\.\\d"))
                .map(HmiNode::text).orElse("");
    }

    public List<String> tiles() {
        return screen().stream().filter(HmiNode::onScreen)
                .filter(n -> TILES.contains(n.description()) && n.height() > 150)
                .sorted(Comparator.comparingInt(HmiNode::x)).map(HmiNode::description).collect(Collectors.toList());
    }

    public void openTeamAttendance() {
        hmi.tap(require("the signed-in team chip", WAIT_SECS, desc("Team").and(n -> !n.text().isEmpty())));
    }
}
