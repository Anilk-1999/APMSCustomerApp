package pageObject.insights.machines;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.NoSuchElementException;

import io.appium.java_client.android.AndroidDriver;
import utilities.Locators;
import utilities.ScreenSnapshot.Node;

/**
 * Insights > Machines > a machine > Information > Downtime > Analysis (the dashboard's middle tab), explored
 * 2026-11-21: "Selected Range" with its calendar button (`m2DowntimeAnalysis_dateRangeBtn`, the same "Select Date Range"
 * chips as the Details, straight away), "23h 59m | Total Hrs", "50s | MTBF | 2m 12s | MTTR", one node for the status
 * row ("79.99% | 19h 11m | Log Off | 0% | 0s | Data Lost | ... | Waiting"), the cards `m2DowntimeAnalysis_*Card`
 * ("0.57% | 8m 11s | Setup") and, for the card picked, "<Status> Highlights" with tiles
 * `m2DowntimeAnalysis_highlightTile_<i>` ("Reason | In Progress Quality Check | 14m 45s | 55.8%"). Opening it on
 * today's range put up the snackbar "Alert | Invalid session status" (`snackbar_failed`) every time.
 */
public class DowntimeAnalysisPage extends DowntimeDetailsPage {

    private static final String TAB = "machinesDashboard_analysisTab";
    private static final String RANGE_BTN = "m2DowntimeAnalysis_dateRangeBtn";
    private static final String CARD = "m2DowntimeAnalysis_(productSetup|running|stopped|bypass)Card";
    private static final String SNACKBAR = "snackbar_failed";

    public DowntimeAnalysisPage(AndroidDriver driver) {
        super(driver);
    }

    /** A status as the Analysis shows it: its share and its duration. */
    public record Figure(String status, String percent, String duration) {
        public double percentValue() {
            return Double.parseDouble(percent.replace("%", "").trim());
        }

        public int seconds() {
            return DowntimeSessions.seconds(duration);
        }
    }

    /** One highlight tile: "Reason", "In Progress Quality Check", "14m 45s", "55.8%". */
    public record Highlight(String category, String value, String duration, String percent) {
        public int seconds() {
            return DowntimeSessions.seconds(duration);
        }

        public double percentValue() {
            return Double.parseDouble(percent.replace("%", "").trim());
        }
    }

    // ═══════════════════════════════════════════════════════
    //  OPENING AND THE ALERT
    // ═══════════════════════════════════════════════════════

    private final List<String> alerts = new ArrayList<>();

    /**
     * The Analysis tab, waited for until "Total Hrs" shows; an error snackbar seen on the way is kept (alerts()), as the
     * screen's tree is empty for about a second after it opens.
     */
    public void openFromTabs() {
        tapRequired(Locators.id(TAB), "the Analysis tab");
        waitForFigures("the Analysis tab");
    }

    private void waitForFigures(String after) {
        if (!elementUtils.waitUntilTrue("the Analysis figures after " + after, 20, () -> {
            List<Node> nodes = snapshot();
            noteAlert(nodes);
            return totalNode(nodes) != null;
        })) {
            throw new IllegalStateException("Downtime Analysis: no \"Total Hrs\" after " + after + ". On screen: " + visibleMessages());
        }
        // a snackbar can come a moment after the figures
        elementUtils.waitUntilTrue("an Analysis alert", 2, () -> {
            noteAlert(snapshot());
            return !alerts.isEmpty();
        });
    }

    private void noteAlert(List<Node> nodes) {
        Node bar = byId(nodes, SNACKBAR);
        if (bar == null) return;
        String text = bar.desc().replace("\n", " | ").trim();
        for (Node n : nodes) if (n.desc().startsWith("Alert")) text = n.desc().replace("\n", " | ").trim();
        if (!text.isBlank() && !alerts.contains(text)) alerts.add(text);
    }

    /** The error snackbars seen since the page object was made ("Alert | Invalid session status"). */
    public List<String> alerts() {
        return List.copyOf(alerts);
    }

    // ═══════════════════════════════════════════════════════
    //  THE FIGURES
    // ═══════════════════════════════════════════════════════

    private static Node totalNode(List<Node> nodes) {
        for (Node n : nodes) if (n.desc().trim().endsWith("Total Hrs")) return n;
        return null;
    }

    /** "23h 59m" of "23h 59m\nTotal Hrs". */
    public String totalHours() {
        Node n = totalNode(snapshot());
        if (n == null) throw new NoSuchElementException("Downtime Analysis: no Total Hrs. On screen: " + visibleMessages());
        return n.desc().split("\n")[0].trim();
    }

    /** "MTBF" and "MTTR" with their values ("50s", "2m 12s"). */
    public Map<String, String> mtbfMttr() {
        for (Node n : snapshot()) {
            String[] l = n.desc().split("\n");
            if (l.length == 4 && l[1].trim().equals("MTBF") && l[3].trim().equals("MTTR")) {
                Map<String, String> out = new LinkedHashMap<>();
                out.put("MTBF", l[0].trim());
                out.put("MTTR", l[2].trim());
                return out;
            }
        }
        throw new NoSuchElementException("Downtime Analysis: no MTBF / MTTR. On screen: " + visibleMessages());
    }

    /** Every status with its share and duration: the status row and the cards under it. */
    public Map<String, Figure> figures() {
        Map<String, Figure> out = new LinkedHashMap<>();
        for (Node n : snapshot()) {
            String[] l = n.desc().split("\n");
            if (l.length >= 6 && l.length % 3 == 0 && l[0].trim().endsWith("%") && !n.id().matches(CARD)) {
                for (int i = 0; i + 2 < l.length; i += 3) out.put(l[i + 2].trim(), new Figure(l[i + 2].trim(), l[i].trim(), l[i + 1].trim()));
            }
        }
        // the cards' ids sit on nodes without text, their text ("0.57%\n8m 11s\nSetup") on the node inside (2026-11-22)
        for (Node n : snapshot()) {
            String[] l = n.desc().split("\n");
            if (l.length == 3 && l[0].trim().endsWith("%") && !l[2].trim().isEmpty()) out.putIfAbsent(l[2].trim(), new Figure(l[2].trim(), l[0].trim(), l[1].trim()));
        }
        if (out.isEmpty()) throw new NoSuchElementException("Downtime Analysis: no status figures. On screen: " + visibleMessages());
        return out;
    }

    /** Taps the card of the status (Setup, Running, Stopped, Bypass) and waits for "<Status> Highlights". */
    public void pickCard(String status) {
        String id = switch (status) {
            case "Setup" -> "m2DowntimeAnalysis_productSetupCard";
            case "Running" -> "m2DowntimeAnalysis_runningCard";
            case "Stopped" -> "m2DowntimeAnalysis_stoppedCard";
            case "Bypass" -> "m2DowntimeAnalysis_bypassCard";
            default -> throw new IllegalArgumentException("Downtime Analysis: no card for \"" + status + "\"");
        };
        // the highlights of the card before left the page scrolled down (2026-11-22: the Stopped and Bypass cards were
        // off the screen): the page is dragged back towards its top until the card shows, then down if it is below
        Node card = revealCard(id);
        if (card == null) throw new NoSuchElementException("Downtime Analysis: no " + status + " card (" + id + "). On screen: " + visibleMessages());
        tapNode(card);
        if (!elementUtils.waitUntilTrue(status + " Highlights", 10, () -> highlightsTitle(snapshot()).startsWith(status + " Highlights"))) {
            throw new IllegalStateException("Downtime Analysis: after the " + status + " card the highlights read \"" + highlightsTitle(snapshot()) + "\"");
        }
    }

    /** The card's node once it is on the screen clear of the app bar; null when neither way of dragging brings it. */
    private Node revealCard(String id) {
        int h = (int) screenSize().getHeight();
        for (int[] way : new int[][] {{40, 80}, {80, 40}}) {
            for (int i = 0; i < 6; i++) {
                List<Node> nodes = snapshot();
                Node card = byId(nodes, id);
                if (card != null && card.top() > h * 0.15 && card.bottom() < h - 150) return card;
                String now = position(nodes);
                pointerDrag(DRAG_X, h * way[0] / 100, h * way[1] / 100);
                if (position(lookAfterDrag(now)).equals(now)) break;
            }
        }
        Node card = byId(snapshot(), id);
        return card != null && card.top() > h * 0.15 && card.bottom() < h - 150 ? card : null;
    }

    private static String highlightsTitle(List<Node> nodes) {
        for (Node n : nodes) if (n.desc().contains(" Highlights\n")) return n.desc().split("\n")[0].trim();
        return "";
    }

    /** The highlight tiles under the picked card, top to bottom (the screen dragged up until the last one shows). */
    public List<Highlight> highlights() {
        Map<String, Highlight> out = new LinkedHashMap<>();
        for (int i = 0; i < 6; i++) {
            List<Node> nodes = snapshot();
            int before = out.size();
            // "Reason\nIn Progress Quality Check\n14m 45s\n55.8%" - found by its text, as the tile's id may sit on a node without it
            for (Node n : nodes) {
                String[] l = n.desc().split("\n");
                if (l.length == 4 && l[3].trim().endsWith("%") && !l[2].isBlank() && l[2].trim().matches("(\\d+h ?)?(\\d+m ?)?(\\d+s)?")) {
                    out.putIfAbsent(l[0].trim(), new Highlight(l[0].trim(), l[1].trim(), l[2].trim(), l[3].trim()));
                }
            }
            // read on until a look adds nothing once some are read; with none yet, until the page stops moving
            if (i > 0 && out.size() == before && !out.isEmpty()) break;
            String now = position(nodes);
            pointerDrag(DRAG_X, (int) (screenSize().getHeight() * 0.80), (int) (screenSize().getHeight() * 0.50));
            if (position(lookAfterDrag(now)).equals(now) && out.isEmpty() && i > 0) break;
        }
        return new ArrayList<>(out.values());
    }

    // ═══════════════════════════════════════════════════════
    //  THE RANGE
    // ═══════════════════════════════════════════════════════

    /** The calendar button opens "Select Date Range" straight away: a preset chip, then Apply. */
    @Override
    public void pickRangePreset(String chip) {
        String before = range();
        tapRequired(Locators.id(RANGE_BTN), "the Analysis calendar button");
        if (!elementUtils.waitUntilTrue("Select Date Range", 8, () -> byDesc(snapshot(), "Select Date Range") != null)) {
            throw new IllegalStateException("Downtime Analysis: no \"Select Date Range\" after the calendar button. On screen: " + visibleMessages());
        }
        for (Node n : byIdPattern(snapshot(), "filterPage_filterChip_\\d+")) {
            if (n.desc().trim().equals(chip)) {
                tapNode(n);
                tapRequired(Locators.id("filterPage_applyBtn"), "Apply on Select Date Range");
                if (!chip.equals("Today") && !elementUtils.waitUntilTrue("the range to change for " + chip, 15, () -> !range().equals(before))) {
                    throw new IllegalStateException("Downtime Analysis: the Selected Range stayed " + before + " after \"" + chip + "\"");
                }
                waitForFigures(chip);
                return;
            }
        }
        throw new NoSuchElementException("Select Date Range: no \"" + chip + "\" chip. On screen: " + visibleMessages());
    }

    /** One day as the range: "Custom", the day tapped as its start and its end in the month calendar, then Apply. */
    public void pickCustomDay(java.time.LocalDate day) {
        String before = range();
        tapRequired(Locators.id(RANGE_BTN), "the Analysis calendar button");
        if (!elementUtils.waitUntilTrue("Select Date Range", 8, () -> byDesc(snapshot(), "Select Date Range") != null)) {
            throw new IllegalStateException("Downtime Analysis: no \"Select Date Range\" after the calendar button. On screen: " + visibleMessages());
        }
        Node custom = null;
        for (Node n : byIdPattern(snapshot(), "filterPage_filterChip_\\d+")) if (n.desc().trim().equals("Custom")) custom = n;
        if (custom == null) throw new NoSuchElementException("Select Date Range: no \"Custom\" chip. On screen: " + visibleMessages());
        tapNode(custom);
        tapCalendarDay(day);
        tapCalendarDay(day);
        tapRequired(Locators.id("filterPage_applyBtn"), "Apply on Select Date Range");
        elementUtils.waitUntilTrue("the range to change for " + day, 15, () -> !range().equals(before));
        waitForFigures("the custom day " + day);
    }
}
