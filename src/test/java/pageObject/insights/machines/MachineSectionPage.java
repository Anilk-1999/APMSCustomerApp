package pageObject.insights.machines;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.NoSuchElementException;

import io.appium.java_client.android.AndroidDriver;
import utilities.ScreenSnapshot.Node;

/**
 * A machine view section with its own screens - Scrap today; Rejection and Production follow the same build - from its
 * arrow (m2Scrap_summaryArrowBtn): the dashboard (scrapDashboard_*) with the tabs Summary, Analysis and Details at the
 * bottom, the path "Machine > Info > Scrap > Summary" under the machine's name, and per tab its range.
 * <ul>
 * <li>Summary: "Selected Range\n9\n01 Nov 26 08:00 to 25 Nov 26 07:59" (count, range), its filter button
 * (scrapSummary_filterBtn), a card per scrap ("#9\nRejected Scrap\nScrap of \n3927085512.0 Kg\n is generated over \n23\n
 * scrap events.\nLast update : \n..."), "No results found" when the range has none. A card tap opens nothing.</li>
 * <li>Details: "Selected Range\n<range>", its filter button (scrapDetails_filterBtn), Download / Share, "Scrap Logs\n403\n
 * <note>", a card per log ("Exit From Production\nAnil kumar m\n10*10 Products\nJS26A0353\n20 Nov 26 20:15\nDate &amp;
 * Time") with its scrap rows inside ("Damage Scrap\nScrap Name\n44.0 Kg\nQuantity").</li>
 * <li>Analysis: "Selected Range\n<range>", its range button (scrapAnalysis_dateRangeBtn), "Highlights for Scrap" and a
 * highlight per item (scrapAnalysis_highlightItem_N, "Operator\nAnil kumar m\n123\n80.92%"; "---" when there is none).</li>
 * <li>The "Sort &amp; Filter" sheet (scrapFilter_*): its range tile and button, tabs Sort and Filter, the drawer items
 * ("Scrap Name\n0 selected") with their options ("Damage Scrap (328)"), the sort columns with Asc / Desc, Clear All and
 * Apply. The range sheet's chips (rangeFilterScrap_filterChip_N, Today ... This year, Custom).</li>
 * </ul>
 * Each tab keeps its own range.
 */
public class MachineSectionPage extends ProductionPlanBasePage {

    private static final Pattern RANGE = Pattern.compile("(\\d{2} [A-Z][a-z]{2} \\d{2} \\d{2}:\\d{2}) to (\\d{2} [A-Z][a-z]{2} \\d{2} \\d{2}:\\d{2})");
    private static final Pattern COUNTED = Pattern.compile("(.+) \\((\\d+)\\)");
    public static final String NO_RESULTS = "No results found";

    private final String section;
    private final String lower;

    /** @param section the section's name as the machine view shows it: "Scrap", "Rejection", "Production" */
    public String section() {
        return section;
    }

    /** One look at the screen, for a hook that decides where the app was left. */
    public List<Node> snapshotNow() {
        return snapshot();
    }

    public MachineSectionPage(AndroidDriver driver, String section) {
        super(driver);
        this.section = section;
        this.lower = section.substring(0, 1).toLowerCase() + section.substring(1);
    }

    private String arrowId() { return "m2" + section + "_summaryArrowBtn"; }
    private String dashboard(String part) { return lower + "Dashboard_" + part; }
    private String filter(String part) { return lower + "Filter_" + part; }
    private String rangeChipPrefix() { return "rangeFilter" + section + "_"; }

    // ═══════════════════════════════════════════════════════
    //  THE MACHINE VIEW SECTION
    // ═══════════════════════════════════════════════════════

    /**
     * Drags the machine view until the section's header ("Scrap\n0\nSummary of today's scrap") shows whole in the upper
     * part of the screen: lower down, the floating "Talk &amp; Go" mic button (right edge, about 1320-1410 of 1600) and the
     * "+" button cover the section's arrow, and a tap there went to them (2026-11-24, the arrow "opened nothing" twice).
     */
    public void scrollToSection() {
        int height = screenSize().getHeight();
        int still = 0;
        boolean up = false;
        for (int drag = 0; drag < 24; drag++) {
            Node header = sectionHeader(snapshot());
            if (header != null && header.top() > 240 && header.bottom() < height * 0.65) return;
            String before = position(snapshot());
            if (up || (header != null && header.top() <= 240)) pointerDrag(12, (int) (height * 0.40), (int) (height * 0.65));
            else pointerDrag(12, (int) (height * 0.70), (int) (height * 0.40));
            // an end of the view: two looks in a row, as with a job running the tree lags a drag (25 Nov). At the
            // bottom without the section the view was left below it (25 Nov: at the Maintenance Tracker) - up then;
            // with the section on screen it cannot come higher, its arrow is tapped where it is
            if (position(lookAfterDrag(before)).equals(before)) {
                if (++still < 2) continue;
                if (sectionHeader(snapshot()) != null || up) break;
                up = true;
                still = 0;
            } else {
                still = 0;
            }
        }
        if (sectionHeader(snapshot()) == null) throw new NoSuchElementException("Customer app machine view: no \"" + section + "\" section. On screen: " + visibleMessages());
    }

    private Node sectionHeader(List<Node> nodes) {
        for (Node n : nodes) if (n.desc().startsWith(section + "\n") && n.desc().contains("Summary of today")) return n;
        return null;
    }

    /** The section's lines: name, count, note ("Scrap", "0", "Summary of today's scrap"). */
    public List<String> sectionLines() {
        Node header = sectionHeader(snapshot());
        if (header == null) throw new NoSuchElementException("Customer app machine view: no \"" + section + "\" section on screen. On screen: " + visibleMessages());
        List<String> lines = new ArrayList<>();
        for (String l : header.desc().split("\n")) if (!l.isBlank()) lines.add(l.trim());
        return lines;
    }

    public void clickArrow() {
        scrollToSection();
        tapRequired(utilities.Locators.id(arrowId()), "the \"" + section + "\" section's arrow");
        // 2026-11-24: right after a return to the machine view the first tap on the arrow was not taken (the view
        // still showed the section 15 s later); a second tap is made once, and logged
        if (!elementUtils.waitUntilTrue("the " + section + " screen", 8, () -> byId(snapshot(), dashboard("backBtn")) != null)) {
            System.out.println("[" + section + "] the arrow's first tap opened nothing - tapping it again");
            scrollToSection();
            tapRequired(utilities.Locators.id(arrowId()), "the \"" + section + "\" section's arrow");
        }
        // 25 Nov: the Rejection Summary drew its content over 15 s after the screen opened
        if (!isTabShown("Summary", 30)) throw new IllegalStateException("The \"" + section + "\" arrow opened no " + section + " Summary. On screen: " + visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  THE DASHBOARD
    // ═══════════════════════════════════════════════════════

    /** The tab is the open one: its own filter / range button shows. */
    public boolean isTabShown(String tab, int seconds) {
        return elementUtils.waitUntilTrue("the " + section + " " + tab, seconds, () -> tabButton(snapshot(), tab) != null);
    }

    /**
     * The tab's own filter / range button. Scrap names it (scrapSummary_filterBtn, scrapDetails_filterBtn,
     * scrapAnalysis_dateRangeBtn); Rejection shows its range box (rejectionSummary_dateRangeFilter) with the shared
     * dateRangeTile_filterBtn inside it (2026-11-24).
     */
    private Node tabButton(List<Node> nodes, String tab) {
        Node own = byId(nodes, tab.equals("Analysis") ? lower + "Analysis_dateRangeBtn" : lower + tab + "_filterBtn");
        if (own != null) return own;
        Node box = byId(nodes, lower + tab + "_dateRangeFilter");
        if (box == null) return null;
        for (Node n : nodes) if (n.id().equals("dateRangeTile_filterBtn") && n.top() >= box.top() && n.bottom() <= box.bottom()) return n;
        return null;
    }

    public void clickTab(String tab) {
        tapRequired(utilities.Locators.id(dashboard(tab.toLowerCase() + "Tab")), "the \"" + tab + "\" tab of the " + section + " screen");
        if (!isTabShown(tab, 15)) throw new IllegalStateException("The " + section + " \"" + tab + "\" tab did not open. On screen: " + visibleMessages());
    }

    public List<String> tabs() {
        List<String> tabs = new ArrayList<>();
        for (String t : List.of("summary", "analysis", "details")) {
            Node n = byId(snapshot(), dashboard(t + "Tab"));
            if (n != null) tabs.add(n.desc().trim());
        }
        return tabs;
    }

    /** The machine's name under the app bar. */
    public String machineName() {
        Node back = byId(snapshot(), dashboard("backBtn"));
        if (back == null) throw new NoSuchElementException("The " + section + " screen has no back arrow. On screen: " + visibleMessages());
        for (Node n : snapshot()) if (n.id().isEmpty() && !n.desc().isBlank() && Math.abs(n.midY() - back.midY()) < 20 && n.left() > back.right()) return n.desc().trim();
        return "";
    }

    public void clickBack() {
        tapRequired(utilities.Locators.id(dashboard("backBtn")), "the back arrow of the " + section + " screen");
    }

    /** The range of the open tab and, for Summary, its count: [range, count or ""]. */
    public String[] rangeAndCount() {
        String[] out = {"", ""};
        elementUtils.waitUntilTrue("the " + section + " range", 10, () -> {
            for (Node n : snapshot()) {
                if (!n.desc().startsWith("Selected Range")) continue;
                String flat = n.desc().replaceAll("[\\p{Z}\\s]+", " ");
                Matcher m = RANGE.matcher(flat);
                if (!m.find()) return false;
                out[0] = m.group(1) + " to " + m.group(2);
                String[] lines = n.desc().split("\n");
                out[1] = lines.length > 2 && lines[1].trim().matches("\\d+") ? lines[1].trim() : "";
                return true;
            }
            return false;
        });
        if (out[0].isEmpty()) throw new NoSuchElementException("The " + section + " screen shows no Selected Range. On screen: " + visibleMessages());
        return out;
    }

    public boolean showsNoResults(int seconds) {
        return elementUtils.waitUntilTrue("\"" + NO_RESULTS + "\"", seconds, () -> byDesc(snapshot(), NO_RESULTS) != null);
    }

    // ── Summary cards ───────────────────────────────────────────────────────

    /** A Summary card: number, scrap name, quantity with unit, events and last update. */
    public record SummaryCard(String number, String name, String quantity, int events, String lastUpdate) {
    }

    // the unit may be missing: 25 Nov, a scrap named "0" with no unit showed "Scrap of | 0.0 | is generated over | 1"
    private static final Pattern SUMMARY_CARD = Pattern.compile("#(\\S+)\\n(.+?)\\n.*?\\n([\\d.,]+(?: \\S+)?)\\s*\\n.*?\\n(\\d+)\\n.*?(?:Last update :\\s*\\n?(.*))?", Pattern.DOTALL);

    /** Every Summary card, the list dragged to its end (and back to its top). */
    public List<SummaryCard> summaryCards() {
        Map<String, SummaryCard> all = new LinkedHashMap<>();
        java.util.Set<String> unread = new java.util.HashSet<>();
        int height = screenSize().getHeight();
        for (int drag = 0; drag < 30; drag++) {
            List<Node> nodes = snapshot();
            for (Node n : nodes) {
                if (!n.id().isEmpty() || !n.desc().startsWith("#")) continue;
                Matcher m = SUMMARY_CARD.matcher(n.desc());
                if (!m.matches()) {
                    // 2026-11-24: "Scrap Summary 6" with 5 cards read - a card this pattern does not take is shown here
                    if (n.desc().startsWith("#") && unread.add(n.desc())) System.out.println("[" + section + "] a Summary card not read: " + n.desc().replace("\n", " | "));
                    continue;
                }
                SummaryCard c = new SummaryCard(m.group(1), m.group(2).trim(), m.group(3).trim(), Integer.parseInt(m.group(4)), m.group(5) == null ? "" : m.group(5).trim());
                if (!all.containsKey(c.number()) || !c.lastUpdate().isEmpty()) all.put(c.number(), c);
            }
            String before = position(nodes);
            pointerDrag(12, (int) (height * 0.80), (int) (height * 0.40));
            if (position(lookAfterDrag(before)).equals(before)) break;
        }
        backToTop(height, this::isPathCrumb);
        return new ArrayList<>(all.values());
    }

    // ── Details logs ────────────────────────────────────────────────────────

    /** A Details log: its event, operator, product, job sheet, time, and its scrap rows (name, quantity). */
    public record Log(String event, String operator, String product, String jobSheet, String time, List<String[]> rows) {
        public String key() {
            StringBuilder k = new StringBuilder(event + "|" + operator + "|" + product + "|" + jobSheet + "|" + time);
            for (String[] r : rows) k.append("|").append(r[0]).append("=").append(r[1]);
            return k.toString();
        }
    }

    /** The "Scrap Logs" count of the Details ("Scrap Logs\n403\n<note>"). */
    public int logsCount() {
        int[] count = {-1};
        // 25 Nov: after a filter the Details stayed blank (title and tabs only) for over 10 s
        elementUtils.waitUntilTrue("the " + section + " Logs count", 20, () -> {
            for (Node n : snapshot()) {
                String[] lines = n.desc().split("\n");
                if (lines.length >= 2 && lines[0].trim().equals(section + " Logs") && lines[1].trim().matches("\\d+")) {
                    count[0] = Integer.parseInt(lines[1].trim());
                    return true;
                }
            }
            return false;
        });
        if (count[0] < 0) throw new NoSuchElementException("The " + section + " Details show no \"" + section + " Logs\" count. On screen: " + visibleMessages());
        return count[0];
    }

    /**
     * A card's own lines, read from both ends: the event first, then the time, job sheet, product and operator counted
     * back from "Date &amp; Time"; a "Setup to Production" card has the setup type ("Setup") between event and operator
     * (2026-11-24: read by position it gave operator "Setup" and a time "JS26A0286").
     */
    private static String[] cardLines(Node card) {
        String[] l = card.desc().split("\n");
        if (l.length < 6 || !l[l.length - 1].trim().equals("Date & Time")) return null;
        int n = l.length;
        return new String[] {l[0].trim(), l[n - 5].trim(), l[n - 4].trim(), l[n - 3].trim(), l[n - 2].trim()};
    }

    /**
     * Every log of the Details, the list dragged to its end (and back to its top). A card is known by its own lines;
     * its scrap rows are gathered over every look by their distance from the card's foot, which stays put while the
     * card is cut at the top: a card cut there still shows its lines but only the rows below the cut (2026-11-24: 21
     * logs read where "Scrap Logs" said 15). A card cut at the foot (by the tabs) is passed by until it shows whole.
     */
    public List<Log> logs() {
        Map<String, String[]> lines = new LinkedHashMap<>();
        Map<String, Map<Integer, String[]>> rows = new LinkedHashMap<>();
        int height = screenSize().getHeight();
        int expected = logsCount();
        readLogsPass(lines, rows, 0.25);
        if (lines.size() < expected) {
            // 25 Nov: 12 of 15 read in one pass (three Setup to Production logs never read) - a second pass with
            // shorter drags, its logs merged into the first
            System.out.println("[" + section + "] " + lines.size() + " of " + expected + " logs read - reading the list again with shorter drags");
            backToTop(height, this::isPathCrumb);
            readLogsPass(lines, rows, 0.15);
        }
        backToTop(height, this::isPathCrumb);
        List<Log> out = new ArrayList<>();
        lines.forEach((key, l) -> out.add(new Log(l[0], l[1], l[2], l[3], l[4], new ArrayList<>(rows.get(key).values()))));
        return out;
    }

    /** One pass down the list, each drag a share of the screen, its logs merged into the ones read before. */
    private void readLogsPass(Map<String, String[]> lines, Map<String, Map<Integer, String[]>> rows, double step) {
        int height = screenSize().getHeight();
        for (int drag = 0; drag < 200; drag++) {
            List<Node> nodes = snapshot();
            int tabsTop = height;
            for (Node n : nodes) if (n.id().equals(dashboard("summaryTab"))) tabsTop = Math.min(tabsTop, n.top());
            for (Node card : nodes) {
                if (!card.id().isEmpty() || !card.desc().endsWith("Date & Time")) continue;
                if (card.bottom() >= tabsTop - 2) continue;
                String[] l = cardLines(card);
                if (l == null) continue;
                String key = card.desc();
                lines.putIfAbsent(key, l);
                Map<Integer, String[]> mine = rows.computeIfAbsent(key, k -> new java.util.TreeMap<>(java.util.Comparator.reverseOrder()));
                for (Node n : nodes) {
                    if (!n.id().isEmpty() || n == card || n.top() < card.top() || n.bottom() > card.bottom()) continue;
                    String[] r = n.desc().split("\n");
                    if (r.length == 4 && r[1].trim().endsWith("Name") && r[3].trim().equals("Quantity")) {
                        int fromFoot = card.bottom() - n.bottom();
                        // the same row seen in another look sits near where it was (6 px let one row count twice on
                        // 25 Nov); rows are about 90 px apart
                        if (mine.keySet().stream().noneMatch(d -> Math.abs(d - fromFoot) <= 30)) mine.put(fromFoot, new String[] {r[0].trim(), r[2].trim()});
                    }
                }
            }
            readFieldLogs(nodes, tabsTop, false, lines, rows);
            String before = position(nodes);
            pointerDrag(12, (int) (height * 0.75), (int) (height * (0.75 - step)));
            if (position(lookAfterDrag(before)).equals(before)) {
                List<Node> last = snapshot();
                int lastTabs = height;
                for (Node n : last) if (n.id().equals(dashboard("summaryTab"))) lastTabs = Math.min(lastTabs, n.top());
                readFieldLogs(last, lastTabs, true, lines, rows);
                break;
            }
        }
    }

    /**
     * Back up the list until its first item (the range box, the "Logs" header) shows - and not one drag more: a drag
     * down at the top of the list is a pull to refresh, and the refresh put the dates back to the default (2026-11-24:
     * the Details read on 20 Nov, the Sort &amp; Filter sheet then showed 23 Nov and no filter options).
     */
    /**
     * The "Machine" crumb of the path row: the first thing of the screen's content - the range box and the "Logs"
     * header stay pinned while the list scrolls, the path row (with Download and Share) does not (2026-11-24: back up
     * to the pinned header only, Download was not on screen).
     */
    private boolean isPathCrumb(Node n) {
        return n.id().isEmpty() && n.desc().trim().equals("Machine") && n.top() < 400;
    }

    private void backToTop(int height, java.util.function.Predicate<Node> top) {
        for (int drag = 0; drag < 200; drag++) {
            List<Node> now = snapshot();
            if (now.stream().anyMatch(top)) return;
            String before = position(now);
            pointerDrag(12, (int) (height * 0.40), (int) (height * 0.85));
            if (position(lookAfterDrag(before)).equals(before)) return;
        }
    }

    /** A pull down on the list at its top: the app reloads the tab. */
    public void pullToRefresh() {
        int height = screenSize().getHeight();
        backToTop(height, this::isPathCrumb);
        String before = position(snapshot());
        pointerDrag(360, (int) (height * 0.35), (int) (height * 0.75));
        lookAfterDrag(before);
    }

    /** One line of a field-by-field log: the nodes side by side (product and time share a line). */
    private record Line(int top, int bottom, List<Node> cells) {
        String left() { return cells.get(0).desc().trim(); }
        String right() { return cells.get(cells.size() - 1).desc().trim(); }
        boolean has(String text) { return cells.stream().anyMatch(c -> c.desc().trim().equals(text)); }
    }

    /**
     * The Rejection Details show a log field by field - no card node (2026-11-24):
     * <pre>
     *   Exit From Production            (event; "Setup to Production" has its setup type on the next line)
     *   Anil kumar m                    (operator)
     *   team 2                          (team)
     *   10*10 Products   20 Nov 26 20:15 (product, time)
     *   JS26A0353        Date &amp; Time     (job sheet)
     *   dimensional      222 pcs         (each rejection: reason, quantity)
     *   Rejection Reason Quantity
     * </pre>
     * A log is taken only when it shows from its event line to its last row (a line after it, or the end of the list);
     * the drags are short enough that each log does in some look.
     * Its rows are kept by their order from "Date &amp; Time".
     */
    private void readFieldLogs(List<Node> nodes, int tabsTop, boolean listEnd, Map<String, String[]> lines, Map<String, Map<Integer, String[]>> rows) {
        if (nodes.stream().noneMatch(n -> n.id().isEmpty() && n.desc().trim().equals("Date & Time"))) return;
        int listTop = 0;
        for (Node n : nodes) {
            if (n.desc().startsWith(section + " Logs\n")) listTop = Math.max(listTop, n.bottom());
            if (n.id().equals(lower + "Details_dateRangeFilter") || n.id().equals(dashboard("backBtn"))) listTop = Math.max(listTop, n.bottom());
            if (n.id().isEmpty() && n.top() < 320 && List.of("Machine", "Info", section, "Details").contains(n.desc().trim())) listTop = Math.max(listTop, n.bottom());
        }
        List<Node> tokens = new ArrayList<>();
        for (Node n : nodes) {
            if (!n.id().isEmpty() || n.desc().isBlank() || n.desc().contains("\n") || n.desc().startsWith("Talk & Go")) continue;
            if (n.top() < listTop || n.bottom() > tabsTop) continue;
            tokens.add(n);
        }
        tokens.sort(java.util.Comparator.comparingInt(Node::top).thenComparingInt(Node::left));
        List<Line> ls = new ArrayList<>();
        for (Node t : tokens) {
            Line last = ls.isEmpty() ? null : ls.get(ls.size() - 1);
            if (last != null && t.top() < last.bottom() - 4) last.cells().add(t);
            else ls.add(new Line(t.top(), t.bottom(), new ArrayList<>(List.of(t))));
        }
        for (Line l : ls) l.cells().sort(java.util.Comparator.comparingInt(Node::left));
        // A log's event line is the one indented like its team line (both have an icon) above the operator line, 4 lines
        // over "Date & Time" - 5 when a setup line sits between. The range box and the "Logs" header stay pinned while
        // the list scrolls under them, so the top of the screen says nothing about where a log starts (2026-11-24: the
        // rows of a log cut at the top read as a log whose event was "dimensional").
        int low = 0;
        for (int i = 0; i < ls.size(); i++) {
            if (!ls.get(i).has("Date & Time")) continue;
            int dateLine = i;
            int next = dateLine + 1;
            List<String[]> items = new ArrayList<>();
            while (next + 1 < ls.size() && ls.get(next + 1).has("Quantity")) {
                items.add(new String[] {ls.get(next).left(), ls.get(next).right()});
                next += 2;
            }
            int start = -1;
            if (dateLine - 3 >= low) {
                int operatorX = ls.get(dateLine - 3).cells().get(0).left();
                for (int s : new int[] {dateLine - 5, dateLine - 4}) {
                    if (s >= low && !ls.get(s).has("Quantity") && ls.get(s).cells().get(0).left() > operatorX) {
                        start = s;
                        break;
                    }
                }
            }
            low = next;
            i = next - 1;
            boolean whole = start >= 0 && (next < ls.size() || listEnd);
            if (!whole || items.isEmpty()) continue;
            Line js = ls.get(dateLine), productTime = ls.get(dateLine - 1);
            String[] l = {ls.get(start).left(), ls.get(dateLine - 3).left(), productTime.left(), js.left(), productTime.right()};
            String key = String.join("|", l) + "|" + ls.get(dateLine - 2).left();
            lines.putIfAbsent(key, l);
            Map<Integer, String[]> mine = rows.computeIfAbsent(key, k -> new java.util.TreeMap<>());
            for (int r = 0; r < items.size(); r++) mine.putIfAbsent(r, items.get(r));
        }
    }

    public boolean hasDownloadAndShare() {
        List<Node> nodes = snapshot();
        return byId(nodes, lower + "Details_downloadBtn") != null && byId(nodes, lower + "Details_shareBtn") != null;
    }

    public boolean showsDownloadOrShare() {
        List<Node> nodes = snapshot();
        return byId(nodes, lower + "Details_downloadBtn") != null || byId(nodes, lower + "Details_shareBtn") != null;
    }

    public void clickDownload() {
        tapRequired(utilities.Locators.id(lower + "Details_downloadBtn"), "Download of the " + section + " Details");
    }

    public void clickShare() {
        tapRequired(utilities.Locators.id(lower + "Details_shareBtn"), "Share of the " + section + " Details");
    }

    // ── Analysis ────────────────────────────────────────────────────────────

    /** A highlight: its item, top name, count and share ("---" each when there is none). */
    public record Highlight(String item, String name, String count, String share) {
    }

    /** The highlights on screen now, without waiting for them (an Analysis without data has none). */
    public List<Highlight> highlightsNow() {
        Pattern id = Pattern.compile(lower + "Analysis_highlightItem_(\\d+)");
        List<Highlight> out = new ArrayList<>();
        for (Node n : snapshot()) {
            if (!id.matcher(n.id()).matches()) continue;
            String[] l = n.desc().split("\n");
            out.add(new Highlight(l[0].trim(), l.length > 1 ? l[1].trim() : "", l.length > 2 ? l[2].trim() : "", l.length > 3 ? l[3].trim() : ""));
        }
        return out;
    }

    /**
     * Every highlight, the ones below the tabs too: on the Samsung A21s (sanity run, 26 Nov) Rejection's seventh
     * highlight, Phase, is under the Summary / Analysis / Details tabs until the list is dragged up. Reads, drags the
     * list up while new highlights appear, then drags it back down so the next step finds the tiles where they were.
     */
    public List<Highlight> highlights() {
        Map<Integer, Highlight> all = new TreeMap<>();
        Pattern id = Pattern.compile(lower + "Analysis_highlightItem_(\\d+)");
        elementUtils.waitUntilTrue("the " + section + " highlights", 10, () -> snapshot().stream().anyMatch(n -> id.matcher(n.id()).matches()));
        int dragged = 0;
        for (int drag = 0; drag <= 3; drag++) {
            List<Node> nodes = snapshot();
            int before = all.size();
            for (Node n : nodes) {
                Matcher m = id.matcher(n.id());
                if (!m.matches()) continue;
                String[] l = n.desc().split("\n");
                all.put(Integer.parseInt(m.group(1)), new Highlight(l[0].trim(), l.length > 1 ? l[1].trim() : "", l.length > 2 ? l[2].trim() : "", l.length > 3 ? l[3].trim() : ""));
            }
            if (drag > 0 && all.size() == before) break;
            if (!lastHighlightCutOff(nodes, id)) break;
            int moved = dragHighlightsUp(nodes, id);
            if (moved == 0) break;
            dragged += moved;
        }
        if (dragged > 0) {
            List<Node> nodes = snapshot();
            List<Node> tiles = nodes.stream().filter(n -> id.matcher(n.id()).matches()).toList();
            if (!tiles.isEmpty()) {
                int from = tiles.get(0).top() + 10;
                pointerDrag(screenSize().getWidth() / 2, from, Math.min(from + dragged + 40, tabsTop(nodes) - 10));
                lookAfterDrag(position(nodes));
            }
        }
        return new ArrayList<>(all.values());
    }

    /** The top of the Summary / Analysis / Details tabs, below which no highlight can be read or tapped. */
    private int tabsTop(List<Node> nodes) {
        for (Node n : nodes) if (n.id().endsWith("Dashboard_summaryTab")) return n.top();
        return screenSize().getHeight() - 160;
    }

    /** True when the last highlight drawn is cut off (shorter than the tallest one) - more may be below it. */
    private boolean lastHighlightCutOff(List<Node> nodes, Pattern id) {
        List<Node> tiles = nodes.stream().filter(n -> id.matcher(n.id()).matches()).toList();
        if (tiles.isEmpty()) return false;
        int full = tiles.stream().mapToInt(n -> n.bottom() - n.top()).max().orElse(0);
        Node last = tiles.get(tiles.size() - 1);
        return last.bottom() - last.top() < full - 4 || last.bottom() >= tabsTop(nodes) - 4;
    }

    /** Drags the highlight list up by up to 400 px; returns how far it moved (0 when it did not move). */
    private int dragHighlightsUp(List<Node> nodes, Pattern id) {
        List<Node> tiles = nodes.stream().filter(n -> id.matcher(n.id()).matches()).toList();
        if (tiles.isEmpty()) return 0;
        int from = Math.min(tiles.get(tiles.size() - 1).top() + 10, tabsTop(nodes) - 20);
        int to = Math.max(tiles.get(0).top(), from - 400);
        if (from - to < 80) return 0;
        String before = position(nodes);
        pointerDrag(screenSize().getWidth() / 2, from, to);
        return position(lookAfterDrag(before)).equals(before) ? 0 : from - to;
    }

    /** The highlight tile for {@code item}, dragged fully into view when it is cut off or below the tabs. */
    private Node highlightTile(String item) {
        Pattern id = Pattern.compile(lower + "Analysis_highlightItem_\\d+");
        for (int drag = 0; drag <= 3; drag++) {
            List<Node> nodes = snapshot();
            List<Node> tiles = nodes.stream().filter(n -> id.matcher(n.id()).matches()).toList();
            int full = tiles.stream().mapToInt(n -> n.bottom() - n.top()).max().orElse(0);
            Node tile = null;
            for (Node n : tiles) if (n.desc().startsWith(item + "\n")) tile = n;
            if (tile != null && tile.bottom() - tile.top() >= full - 4) return tile;
            if (dragHighlightsUp(nodes, id) == 0) return tile;
        }
        return null;
    }

    /** The full list of a highlight: its total and, per name, [count, share] ("97.37%"). */
    public record HighlightList(String item, int total, Map<String, String[]> entries) {
    }

    /**
     * Taps the highlight: the "Highlights" sheet ("All | Operator | 418 | Count", then per name "Anil kumar m | 97.37% of
     * scrap is attributed by this operator. | 407 | Count") is read to its end and closed with a tap on its scrim.
     */
    public HighlightList openHighlightList(String item) {
        Node tile = highlightTile(item);
        if (tile == null) throw new NoSuchElementException("The " + section + " Analysis has no \"" + item + "\" highlight. On screen: " + visibleMessages());
        tapNode(tile);
        Pattern row = Pattern.compile(lower + "HighBottomSheet_item_(\\d+)");
        int[] total = {-1};
        if (!elementUtils.waitUntilTrue("the " + item + " highlight list", 10, () -> {
            for (Node n : snapshot()) {
                String[] l = n.desc().split("\n");
                if (l.length >= 3 && l[0].trim().equals("All") && l[1].trim().equals(item) && l[2].trim().matches("\\d+")) total[0] = Integer.parseInt(l[2].trim());
            }
            return total[0] >= 0;
        })) throw new IllegalStateException("A tap on the \"" + item + "\" highlight opened no list. On screen: " + visibleMessages());
        Map<String, String[]> entries = new LinkedHashMap<>();
        Pattern share = Pattern.compile("([\\d.]+%)");
        int height = screenSize().getHeight();
        for (int drag = 0; drag < 20; drag++) {
            List<Node> nodes = snapshot();
            for (Node n : nodes) {
                if (!row.matcher(n.id()).matches()) continue;
                String[] l = n.desc().split("\n");
                if (l.length < 3) continue;
                Matcher m = share.matcher(l[1]);
                entries.putIfAbsent(l[0].trim(), new String[] {l[2].trim(), m.find() ? m.group(1) : l[1].trim()});
            }
            String before = position(nodes);
            List<Node> rows = nodes.stream().filter(n -> row.matcher(n.id()).matches()).toList();
            if (rows.isEmpty() || rows.get(rows.size() - 1).bottom() < height - 120) break;
            int from = rows.get(rows.size() - 1).top() + 10;
            int to = Math.max(rows.get(0).top(), from - 400);
            // a list of one row had a drag of no length - a tap on that row, which opens the Details (25 Nov)
            if (from - to < 80) break;
            pointerDrag(360, from, to);
            if (position(lookAfterDrag(before)).equals(before)) break;
        }
        closeBottomSheet();
        return new HighlightList(item, total[0], entries);
    }

    /**
     * The highlight's list opened and its top name tapped: the Details open, filtered to that name, on the Analysis'
     * dates (25 Nov: "Anil kumar m" -> Details of this month, Operator "1 selected"). Returns the name and its count.
     */
    public String[] clickTopNameOfHighlight(String item) {
        Node tile = highlightTile(item);
        if (tile == null) throw new NoSuchElementException("The " + section + " Analysis has no \"" + item + "\" highlight. On screen: " + visibleMessages());
        tapNode(tile);
        String rowId = lower + "HighBottomSheet_item_0";
        if (!elementUtils.waitUntilTrue("the " + item + " highlight list", 10, () -> byId(snapshot(), rowId) != null)) {
            throw new IllegalStateException("A tap on the \"" + item + "\" highlight opened no list with a name. On screen: " + visibleMessages());
        }
        Node row = byId(snapshot(), rowId);
        String[] l = row.desc().split("\n");
        String name = l[0].trim(), count = l.length > 2 ? l[2].trim() : "";
        tapNode(row);
        if (!isTabShown("Details", 15)) throw new IllegalStateException("A tap on \"" + name + "\" in the \"" + item + "\" list opened no " + section + " Details. On screen: " + visibleMessages());
        return new String[] {name, count};
    }

    /** A sheet over the screen closed with a tap on its scrim, above it. */
    public void closeBottomSheet() {
        // only an open sheet is tapped away: a tap meant for the scrim of a sheet already closed went to the screen
        // under it (25 Nov: the Scrap Analysis was left for the Details after the Operator list)
        List<Node> nodes = snapshot();
        Node title = byDesc(nodes, "Highlights");
        int sheetTop = title != null ? title.top() : Integer.MAX_VALUE;
        for (Node n : nodes) if (n.id().startsWith(lower + "HighBottomSheet_")) sheetTop = Math.min(sheetTop, n.top());
        if (sheetTop == Integer.MAX_VALUE || byDesc(nodes, "Dismiss") == null) return;
        // the scrim between the app bar and the sheet's top
        Node back = byId(nodes, dashboard("backBtn"));
        int barBottom = back == null ? 240 : back.bottom() + 20;
        tapAtRealistic(screenSize().getWidth() / 2, Math.max(barBottom, (barBottom + sheetTop) / 2));
        elementUtils.waitUntilTrue("the sheet closed", 6, () -> byDesc(snapshot(), "Dismiss") == null);
    }

    /**
     * After a scenario: a range sheet left open (Cancel), a Sort &amp; Filter sheet (Apply), a Highlights sheet (its
     * scrim), then the dashboard's back arrow - the machine view is where every scenario starts.
     */
    public void leaveToMachineView() {
        // what is on top is closed, then the screen is looked at again - one pass closed the range sheet but left the
        // Sort & Filter sheet under it open (2026-11-24, the next Background found no machine view)
        for (int round = 0; round < 6; round++) {
            List<Node> nodes = snapshot();
            if (!chips(nodes).isEmpty()) {
                Node cancel = byId(nodes, rangeChipPrefix() + "cancelBtn");
                if (cancel != null) tapNode(cancel);
                elementUtils.waitUntilTrue("the range sheet closed", 6, () -> chips(snapshot()).isEmpty());
            } else if (byId(nodes, filter("applyBtn")) != null) {
                applyFilterSheet();
            } else if (nodes.stream().anyMatch(n -> n.id().startsWith(lower + "HighBottomSheet_")) || byDesc(nodes, "Highlights") != null) {
                closeBottomSheet();
            } else if (byId(nodes, dashboard("backBtn")) != null) {
                clickBack();
                elementUtils.waitUntilTrue("the machine view", 10, () -> byId(snapshot(), dashboard("backBtn")) == null);
            } else {
                return;
            }
        }
        throw new IllegalStateException("The " + section + " screens did not close in 6 rounds. On screen: " + visibleMessages());
    }

    /** "Highlights for Scrap" and its note, as lines. */
    public List<String> highlightsHeader() {
        // the Analysis draws its heading a moment after the tab opens (the phone, 2026-11-24)
        List<List<String>> found = new ArrayList<>();
        elementUtils.waitUntilTrue("the " + section + " Analysis heading", 10, () -> {
            for (Node n : snapshot()) {
                if (n.desc().startsWith("Highlights for")) {
                    found.add(List.of(n.desc().split("\n")));
                    return true;
                }
            }
            return false;
        });
        return found.isEmpty() ? List.of() : found.get(0);
    }

    // ═══════════════════════════════════════════════════════
    //  THE "SORT & FILTER" SHEET AND THE RANGE SHEET
    // ═══════════════════════════════════════════════════════

    public void openFilterSheet(String tab) {
        // the tab shows its dates once it has loaded: a sheet opened before that showed "Selected Range / to" with no
        // dates and no filter, and took no Apply (the phone, 2026-11-24)
        rangeAndCount();
        Node[] found = {null};
        elementUtils.waitUntilTrue("the filter button of the " + section + " " + tab, 10, () -> (found[0] = tabButton(snapshot(), tab)) != null);
        Node button = found[0];
        if (button != null) {
            tapNode(button);
        } else {
            // 2026-11-24: the Details showed its range and logs, its filter button not in the tree - the button is the
            // icon at the right end of the "Selected Range" box
            Node box = null;
            for (Node n : snapshot()) if (n.desc().startsWith("Selected Range") && n.top() < screenSize().getHeight() / 2 && (box == null || n.top() < box.top())) box = n;
            if (box == null) throw new NoSuchElementException("The " + section + " " + tab + " shows no filter button and no range. On screen: " + visibleMessages());
            System.out.println("[" + section + "] " + tab + ": no filter button in the tree - tapping the icon at the right of the range");
            tapAtRealistic(box.right() - 45, (box.top() + box.bottom()) / 2);
        }
        boolean rangeOnly = tab.equals("Analysis");
        if (!elementUtils.waitUntilTrue("the " + (rangeOnly ? "range" : "Sort & Filter") + " sheet", 10,
                () -> rangeOnly ? !chips(snapshot()).isEmpty() : byId(snapshot(), filter("applyBtn")) != null)) {
            throw new IllegalStateException("The filter button of the " + section + " " + tab + " opened no sheet. On screen: " + visibleMessages());
        }
        if (!rangeOnly) {
            elementUtils.waitUntilTrue("the dates on the Sort & Filter sheet", 6, () -> {
                Node tile = byId(snapshot(), filter("dateRangeTile"));
                return tile != null && RANGE.matcher(tile.desc().replace("\n", " ").replaceAll("[\\p{Z}\\s]+", " ")).find();
            });
        }
    }

    /** The range button of the Sort & Filter sheet: the range sheet's chips show. */
    public void openRangeSheet() {
        Node tile = byId(snapshot(), filter("dateRangeTile"));
        Node button = null;
        for (Node n : snapshot()) if (n.id().equals("dateRangeTile_filterBtn") && tile != null && n.top() >= tile.top() && n.bottom() <= tile.bottom()) button = n;
        if (button == null) throw new NoSuchElementException("The " + section + " Sort & Filter sheet has no range button. On screen: " + visibleMessages());
        tapNode(button);
        if (!elementUtils.waitUntilTrue("the range sheet", 10, () -> !chips(snapshot()).isEmpty())) {
            throw new IllegalStateException("The range button opened no range sheet. On screen: " + visibleMessages());
        }
    }

    private List<Node> chips(List<Node> nodes) {
        Map<Integer, Node> chips = new TreeMap<>();
        Pattern p = Pattern.compile(Pattern.quote(rangeChipPrefix()) + "filterChip_(\\d+)");
        for (Node n : nodes) {
            Matcher m = p.matcher(n.id());
            if (m.matches()) chips.put(Integer.parseInt(m.group(1)), n);
        }
        return new ArrayList<>(chips.values());
    }

    public List<String> presets() {
        List<String> labels = new ArrayList<>();
        for (Node c : chips(snapshot())) labels.add(c.desc().trim());
        return labels;
    }

    public void tapChip(String label) {
        Node chip = null;
        for (Node c : chips(snapshot())) if (c.desc().trim().equals(label)) chip = c;
        if (chip == null) throw new NoSuchElementException("The range sheet has no \"" + label + "\" chip. Chips: " + presets());
        tapNode(chip);
        String id = chip.id();
        elementUtils.waitUntilTrue("the \"" + label + "\" chip selected", 6, () -> {
            Node c = byId(snapshot(), id);
            return c != null && c.selected();
        });
    }

    /** Apply on the range sheet (its button moves when the Custom calendar closes: found again each time). */
    public void applyRangeSheet() {
        tapRequired(utilities.Locators.id(rangeChipPrefix() + "applyBtn"), "Apply on the range sheet");
        // 2026-11-24: an Apply right after a chip was tapped was not always taken - a second tap, logged
        if (!elementUtils.waitUntilTrue("the range sheet closed", 5, () -> chips(snapshot()).isEmpty())) {
            System.out.println("[" + section + "] Apply on the range sheet was not taken - tapping it again");
            tapRequired(utilities.Locators.id(rangeChipPrefix() + "applyBtn"), "Apply on the range sheet");
        }
        if (!elementUtils.waitUntilTrue("the range sheet closed", 8, () -> chips(snapshot()).isEmpty())) {
            throw new IllegalStateException("The range sheet stayed open after Apply. On screen: " + visibleMessages());
        }
    }

    /** Cancel on the range sheet: the sheet closes and nothing picked on it is applied. */
    public void cancelRangeSheet() {
        tapRequired(utilities.Locators.id(rangeChipPrefix() + "cancelBtn"), "Cancel on the range sheet");
        if (!elementUtils.waitUntilTrue("the range sheet closed", 10, () -> chips(snapshot()).isEmpty())) {
            throw new IllegalStateException("The range sheet stayed open after Cancel. On screen: " + visibleMessages());
        }
    }

    public String sheetRange() {
        // the sheet draws again after the range sheet closes: its range tile comes back a moment later
        elementUtils.waitUntilTrue("the range on the Sort & Filter sheet", 6, () -> byId(snapshot(), filter("dateRangeTile")) != null);
        Node tile = byId(snapshot(), filter("dateRangeTile"));
        if (tile == null) throw new NoSuchElementException("The " + section + " Sort & Filter sheet shows no range. On screen: " + visibleMessages());
        Matcher m = RANGE.matcher(tile.desc().replace("\n", " ").replaceAll("[\\p{Z}\\s]+", " "));
        if (!m.find()) throw new IllegalStateException("The " + section + " Sort & Filter sheet's range does not read as one: " + tile.desc());
        return m.group(1) + " to " + m.group(2);
    }

    public void openSheetTab(String tab) {
        Node node = null;
        for (Node n : snapshot()) if (n.desc().startsWith(tab + "\nTab ")) node = n;
        if (node == null) throw new NoSuchElementException("The Sort & Filter sheet has no \"" + tab + "\" tab. On screen: " + visibleMessages());
        tapNode(node);
        elementUtils.waitUntilTrue("the " + tab + " tab selected", 6, () -> snapshot().stream().anyMatch(n -> n.desc().startsWith(tab + "\nTab ") && n.selected()));
    }

    /** The filter types (drawer items) in order. */
    public List<String> filterTypes() {
        Map<Integer, String> types = new TreeMap<>();
        Pattern p = Pattern.compile(Pattern.quote(filter("drawerItem_")) + "(\\d+)");
        for (Node n : snapshot()) {
            Matcher m = p.matcher(n.id());
            if (m.matches()) types.put(Integer.parseInt(m.group(1)), n.desc().split("\n")[0].trim());
        }
        return new ArrayList<>(types.values());
    }

    public void openFilterType(String type) {
        Pattern p = Pattern.compile(Pattern.quote(filter("drawerItem_")) + "\\d+");
        for (Node n : snapshot()) {
            if (p.matcher(n.id()).matches() && n.desc().split("\n")[0].trim().equals(type)) {
                tapNode(n);
                elementUtils.waitUntilTrue("the " + type + " options", 6, () -> {
                    for (Node d : snapshot()) if (d.id().equals(n.id())) return d.selected();
                    return false;
                });
                // the options render a moment after the type is selected (2026-11-24: "Shift" read as no option)
                elementUtils.waitUntilTrue("the " + type + " option rows", 6, () -> snapshot().stream()
                        .anyMatch(d -> d.id().startsWith("filterMainPageMachineTab_checkbox_") || d.desc().equalsIgnoreCase("No Filter Available")));
                // and they come one after another: read once two looks show as many named rows (25 Nov: Night Shift,
                // the 4th Shift row, was not yet drawn when the options were read)
                int[] last = {-1};
                elementUtils.waitUntilTrue("the " + type + " option rows drawn", 4, () -> {
                    List<Node> nodes = snapshot();
                    int named = 0;
                    for (Node row : nodes) {
                        if (!row.id().startsWith("filterMainPageMachineTab_checkbox_")) continue;
                        for (Node t : nodes) if (t.id().isEmpty() && !t.desc().isBlank() && t.box().equals(row.box())) { named++; break; }
                    }
                    boolean settled = named > 0 && named == last[0];
                    last[0] = named;
                    return settled || nodes.stream().anyMatch(d -> d.desc().equalsIgnoreCase("No Filter Available"));
                });
                return;
            }
        }
        throw new NoSuchElementException("The Filter tab has no type \"" + type + "\". Types: " + filterTypes());
    }

    /** An option of the open filter type: its row id, name, count and whether it is ticked. */
    public record Option(String id, String name, int count, boolean ticked) {
    }

    /** The open filter type's options, the list dragged to its end. */
    public List<Option> options() {
        Map<String, Option> all = new LinkedHashMap<>();
        int dragged = 0;
        int height = screenSize().getHeight();
        for (int drag = 0; drag < 20; drag++) {
            List<Node> nodes = snapshot();
            for (Node row : nodes) {
                if (!row.id().startsWith("filterMainPageMachineTab_checkbox_")) continue;
                for (Node n : nodes) {
                    if (!n.id().isEmpty() || !n.box().equals(row.box())) continue;
                    Matcher c = COUNTED.matcher(n.desc().trim());
                    if (c.matches()) all.putIfAbsent(row.id(), new Option(row.id(), c.group(1).trim(), Integer.parseInt(c.group(2)), n.checked()));
                    // an option shown without a count (the Rejection Category, 2026-11-24): its count is -1
                    else if (!n.desc().isBlank()) all.putIfAbsent(row.id(), new Option(row.id(), n.desc().trim(), -1, n.checked()));
                }
            }
            Node apply = byId(nodes, filter("applyBtn"));
            List<Node> rows = nodes.stream().filter(n -> n.id().startsWith("filterMainPageMachineTab_checkbox_")).toList();
            if (rows.isEmpty() || apply == null) break;
            Node last = rows.get(rows.size() - 1);
            if (last.bottom() < apply.top() - 40) break;
            String before = position(nodes);
            pointerDrag(500, last.top(), Math.max(rows.get(0).top() + 10, last.top() - 300));
            if (position(lookAfterDrag(before)).equals(before)) break;
            dragged++;
        }
        // back to the list's top: a tap on an option looks for its row from there (2026-11-24: "no row Damage Scrap
        // to tap" - the list was left at its end, the first option above it)
        for (int back = 0; back < dragged; back++) {
            List<Node> nodes = snapshot();
            List<Node> rows = nodes.stream().filter(n -> n.id().startsWith("filterMainPageMachineTab_checkbox_")).toList();
            if (rows.isEmpty()) break;
            String before = position(nodes);
            pointerDrag(500, rows.get(0).top() + 10, Math.min(rows.get(0).top() + 310, rows.get(rows.size() - 1).bottom()));
            if (position(lookAfterDrag(before)).equals(before)) break;
        }
        return new ArrayList<>(all.values());
    }

    public void toggleOption(Option option) {
        int height = screenSize().getHeight();
        for (int drag = 0; drag < 20; drag++) {
            Node row = byId(snapshot(), option.id());
            Node apply = byId(snapshot(), filter("applyBtn"));
            if (row != null && (apply == null || row.bottom() < apply.top())) {
                tapNode(row);
                // looked at where it is: a read of every option drags the list, and a drag that starts on a row was
                // taken as a tap on it (2026-11-24: other options than the ones ticked were applied)
                elementUtils.waitUntilTrue("the option switched", 5, () -> {
                    List<Node> nodes = snapshot();
                    Node r = byId(nodes, option.id());
                    if (r == null) return false;
                    for (Node n : nodes) if (n.id().isEmpty() && n.box().equals(r.box()) && !n.desc().isBlank()) return n.checked() != option.ticked();
                    return false;
                });
                return;
            }
            pointerDrag(500, (int) (height * 0.80), (int) (height * 0.65));
        }
        throw new NoSuchElementException("The Filter tab has no row \"" + option.name() + "\" to tap");
    }

    public void clearAll() {
        tapRequired(utilities.Locators.id(filter("clearAllBtn")), "Clear All on the " + section + " Sort & Filter sheet");
    }

    public void applyFilterSheet() {
        tapRequired(utilities.Locators.id(filter("applyBtn")), "Apply on the " + section + " Sort & Filter sheet");
        // 2026-11-24: one Apply was not taken (the same step had closed the sheet before in the run) - a second tap, logged
        if (!elementUtils.waitUntilTrue("the Sort & Filter sheet closed", 5, () -> byId(snapshot(), filter("applyBtn")) == null)) {
            System.out.println("[" + section + "] Apply on the Sort & Filter sheet was not taken - tapping it again");
            tapRequired(utilities.Locators.id(filter("applyBtn")), "Apply on the " + section + " Sort & Filter sheet");
        }
        if (!elementUtils.waitUntilTrue("the Sort & Filter sheet closed", 8, () -> byId(snapshot(), filter("applyBtn")) == null)) {
            throw new IllegalStateException("The " + section + " Sort & Filter sheet stayed open after Apply. On screen: " + visibleMessages());
        }
    }

    /** The Sort tab's columns, in order. */
    public List<String> sortColumns() {
        Map<Integer, String> cols = new TreeMap<>();
        Pattern p = Pattern.compile(Pattern.quote(filter("sortTitle_")) + "(\\d+)");
        for (Node n : snapshot()) {
            Matcher m = p.matcher(n.id());
            if (m.matches()) cols.put(Integer.parseInt(m.group(1)), n.desc().trim());
        }
        return new ArrayList<>(cols.values());
    }

    public void sortBy(String column, String direction) {
        Pattern p = Pattern.compile(Pattern.quote(filter("sortTitle_")) + "(\\d+)");
        for (Node n : snapshot()) {
            Matcher m = p.matcher(n.id());
            if (!m.matches() || !n.desc().trim().equals(column)) continue;
            tapRequired(utilities.Locators.id(filter("sort" + (direction.equals("Asc") ? "Asc" : "Desc") + "_" + m.group(1))), direction + " of the sort \"" + column + "\"");
            return;
        }
        throw new NoSuchElementException("The Sort tab has no column \"" + column + "\". Columns: " + sortColumns());
    }
}
