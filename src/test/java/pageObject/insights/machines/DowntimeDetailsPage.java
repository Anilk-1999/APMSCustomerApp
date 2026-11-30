package pageObject.insights.machines;

import java.awt.image.BufferedImage;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.NoSuchElementException;

import io.appium.java_client.android.AndroidDriver;
import utilities.Locators;
import utilities.ScreenSnapshot.Node;

/**
 * Insights > Machines > a machine > Information > Downtime > Details (the dashboard's third tab): a status dropdown
 * (Setup, Running, Waiting, Stopped, Maintenance, Bypass - the statuses whose sessions have a sheet), "Selected Range",
 * a filter button, "Event List <n>", "Note: Live session data is not considered.", then one card per finished session
 * of the status ("# 1101 / Morning Shift / 21 Nov 26 | team 2 | Anil kumar m | 10*10 Products | 13:03 - 13:03 | 7s"),
 * "End Of List" under the last, or "No Events Occurred". Explored 2026-11-21.
 * <p>
 * The list is read over adb (a dump per page, a new UiAutomation connection each time): the Appium tree of these
 * dashboard lists goes stale after a drag or two (see DowntimeSummaryPage).
 */
public class DowntimeDetailsPage extends DowntimeSummaryPage {

    private static final String TAB = "machinesDashboard_detailsTab";
    private static final String DROPDOWN = "m2DowntimeDetail_statusDropdown";
    private static final String FILTER = "m2DowntimeDetail_filterBtn";
    public static final String NO_EVENTS = "No Events Occurred";
    public static final String END_OF_LIST = "End Of List";
    public static final String LIVE_NOTE = "Note: Live session data is not considered.";
    private static final Pattern COUNT = Pattern.compile("Event List\\s*\\n\\s*(\\d+)");
    private static final Pattern HEADER = Pattern.compile("#\\s*(\\d+)\\s*/\\s*(.+?)\\s*/\\s*(\\d{2} [A-Z][a-z]{2} \\d{2})");
    private static final Pattern TIMES = Pattern.compile("(\\d{2}:\\d{2})\\s*-\\s*(\\d{2}:\\d{2})");
    private static final Pattern DURATION = Pattern.compile("(\\d+h ?)?(\\d+m ?)?(\\d+s)?");

    public DowntimeDetailsPage(AndroidDriver driver) {
        super(driver);
    }

    /** One finished session as the Details list shows it. */
    public record Event(String id, String shift, String date, String start, String end, String duration, List<String> lines) {
        public int seconds() {
            return DowntimeSessions.seconds(duration);
        }

        public String label() {
            return "#" + id + " " + date + " " + start + "-" + end + " (" + duration + ")";
        }
    }

    // ═══════════════════════════════════════════════════════
    //  OPENING, STATUS, RANGE, COUNT
    // ═══════════════════════════════════════════════════════

    /** From the Summary (or Analysis): the Details tab, then its dropdown and its list (or empty note) waited for. */
    public void openFromTabs() {
        tapRequired(Locators.id(TAB), "the Details tab");
        waitForEvents("the Details tab");
    }

    /**
     * The list after a change: its count, its first card or its empty note in the tree; the page is then dragged back
     * to its top (a list read leaves it scrolled, 2026-11-22: the dropdown and the count off the screen).
     */
    private void waitForEvents(String after) {
        // 2026-11-22: a one-day custom range, then Stopped, showed the loading skeleton for over 20 s; the list is given
        // 60 s and a load over 10 s is printed, so a slow server shows in the report
        long from = System.currentTimeMillis();
        if (!elementUtils.waitUntilTrue("the Details list after " + after, 60, () -> {
            List<Node> nodes = snapshot();
            if (countOf(nodes) >= 0 || byDesc(nodes, NO_EVENTS) != null || byDesc(nodes, END_OF_LIST) != null) return true;
            for (Node n : nodes) if (HEADER.matcher(n.desc().split("\n")[0]).lookingAt()) return true;
            return false;
        })) {
            throw new IllegalStateException("Downtime Details: still loading (no Event List count, card or empty note) 60 s after " + after
                    + ". On screen: " + visibleMessages());
        }
        long took = System.currentTimeMillis() - from;
        if (took > 10_000) System.out.println("[App] Downtime Details: the list took " + took / 1000 + " s to load after " + after);
        dropdown();
        if (!elementUtils.waitUntilTrue("the Event List count", 10, () -> countOf(snapshot()) >= 0)) {
            throw new IllegalStateException("Downtime Details: no Event List count at the top after " + after + ". On screen: " + visibleMessages());
        }
    }

    public boolean isShown() {
        return byId(snapshot(), DROPDOWN) != null;
    }

    /**
     * The status dropdown, the page dragged down to its top first when a read of the list left it scrolled away
     * (2026-11-21: after the events were read the dropdown was off the screen).
     */
    private Node dropdown() {
        for (int i = 0; i < 30; i++) {
            List<Node> nodes = snapshot();
            Node dd = byId(nodes, DROPDOWN);
            if (dd != null && dd.top() > 0) return dd;
            String now = position(nodes);
            pointerDrag(DRAG_X, (int) (screenSize().getHeight() * 0.35), (int) (screenSize().getHeight() * 0.85));
            lookAfterDrag(now);
        }
        throw new NoSuchElementException("Downtime Details: no status dropdown after 30 drags to the top. On screen: " + visibleMessages());
    }

    /** The dropdown's chosen status. */
    public String status() {
        Node dd = dropdown();
        List<Node> nodes = snapshot();
        for (Node n : nodes) {
            if (!n.desc().isBlank() && n.top() >= dd.top() && n.bottom() <= dd.bottom() && n != dd) return n.desc().trim();
        }
        return dd.desc().trim();
    }

    /** Every status the dropdown offers, top to bottom; the dropdown is closed again. */
    public List<String> statusOptions() {
        Node dd = dropdown();
        if (dd == null) throw new NoSuchElementException("Downtime Details: no status dropdown");
        tapNode(dd);
        List<Node>[] menu = new List[] {List.of()};
        if (!elementUtils.waitUntilTrue("the status menu", 6, () -> !(menu[0] = menuItems(snapshot(), dd)).isEmpty())) {
            throw new IllegalStateException("Downtime Details: the status dropdown opened no menu. On screen: " + visibleMessages());
        }
        List<String> out = new ArrayList<>();
        for (Node n : menu[0]) out.add(n.desc().trim());
        tapAtRealistic(360, (int) (screenSize().getHeight() * 0.85));
        elementUtils.waitUntilTrue("the status menu to close", 6, () -> menuItems(snapshot(), dd).isEmpty());
        return out;
    }

    /** Menu rows: one-line nodes under the dropdown, each the dropdown's width. */
    private static List<Node> menuItems(List<Node> nodes, Node dd) {
        List<Node> out = new ArrayList<>();
        for (Node n : nodes) {
            String d = n.desc().trim();
            if (d.isBlank() || d.contains("\n") || d.equals("Dismiss") || n.top() < dd.bottom()) continue;
            if (Math.abs(n.left() - dd.left()) <= 4 && n.box().getWidth() > dd.box().getWidth() * 0.8 && n.box().getHeight() < 120) out.add(n);
        }
        out.sort(java.util.Comparator.comparingInt(Node::top));
        return out;
    }

    /** Picks the status in the dropdown and waits for the dropdown to show it. */
    public void pickStatus(String status) {
        if (status().equals(status)) return;
        Node dd = dropdown();
        tapNode(dd);
        Node[] row = {null};
        if (!elementUtils.waitUntilTrue("\"" + status + "\" in the status menu", 6, () -> {
            for (Node n : menuItems(snapshot(), dd)) if (n.desc().trim().equals(status)) return (row[0] = n) != null;
            return false;
        })) {
            throw new NoSuchElementException("Downtime Details: the status menu has no \"" + status + "\". On screen: " + visibleMessages());
        }
        tapNode(row[0]);
        if (!elementUtils.waitUntilTrue("the dropdown to read " + status, 10, () -> status().equals(status))) {
            throw new IllegalStateException("Downtime Details: after picking \"" + status + "\" the dropdown reads " + status());
        }
        waitForEvents("picking " + status);
    }

    /** "21 Nov 26 08:00 to 22 Nov 26 07:59" - in the Details, one node holds "Selected Range" and the range. */
    @Override
    public String range() {
        for (Node n : snapshot()) {
            Matcher m = RANGE.matcher(n.desc());
            if (m.find() && n.desc().startsWith("Selected Range")) return m.group();
        }
        throw new NoSuchElementException("Downtime Details: no Selected Range. On screen: " + visibleMessages());
    }

    /** "Event List\n<n>\n..." - the count beside the heading; -1 while it is not on screen. */
    public int eventCount() {
        return countOf(snapshot());
    }

    private static int countOf(List<Node> nodes) {
        for (Node n : nodes) {
            Matcher m = COUNT.matcher(n.desc());
            if (m.find()) return Integer.parseInt(m.group(1));
        }
        return -1;
    }

    public boolean shows(String text) {
        return byDesc(snapshot(), text) != null;
    }

    public boolean hasDownloadAndShare() {
        List<Node> nodes = snapshot();
        return byId(nodes, "m2DowntimeDetail_downloadBtn") != null && byId(nodes, "m2DowntimeDetail_shareBtn") != null;
    }

    // ═══════════════════════════════════════════════════════
    //  THE EVENT LIST (read over adb)
    // ═══════════════════════════════════════════════════════

    /**
     * Every event card of the list from its top to "End Of List" (or "No Events Occurred"), in the list's order. Read
     * over adb; a new Appium session is attached at the end, so the step classes build their page objects again.
     */
    public List<Event> events() {
        int h = (int) screenSize().getHeight();
        switchToAdb();
        try {
            Map<String, Event> seen = new LinkedHashMap<>();
            for (int page = 0; page < 300; page++) {
                List<Node> nodes = readNodes();
                BufferedImage shot = readScreen();
                // the card's id sits on a node without text, its text on the node inside it: the cards are found by
                // the header their text starts with ("# 1101 / Morning Shift / 21 Nov 26", 2026-11-21)
                for (Node n : nodes) {
                    if (!HEADER.matcher(n.desc().split("\n")[0]).lookingAt()) continue;
                    Event e = parse(n.desc());
                    seen.putIfAbsent(e.id() + "@" + e.date() + " " + e.start(), e);
                }
                if (byDesc(nodes, NO_EVENTS) != null || byDesc(nodes, END_OF_LIST) != null) {
                    if (TRACE) System.out.println("[DT-trace] Details list read: " + seen.size() + " events");
                    return new ArrayList<>(seen.values());
                }
                dragUntilMoved(shot, (int) (h * 0.80), (int) (h * 0.45), "down the Details list");
            }
            throw new IllegalStateException("Downtime Details: no \"" + END_OF_LIST + "\" after 300 pages");
        } finally {
            overAdb = false;
            hooks.AppHooks.reopenSession();
        }
    }

    /**
     * The first event of the list (from its top) that the test accepts, read over adb only as far as needed; null when
     * the list ends without one. A new Appium session is attached at the end.
     */
    public Event findEvent(java.util.function.Predicate<Event> wanted) {
        int h = (int) screenSize().getHeight();
        dropdown();
        switchToAdb();
        try {
            for (int page = 0; page < 300; page++) {
                List<Node> nodes = readNodes();
                BufferedImage shot = readScreen();
                for (Node n : nodes) {
                    if (!HEADER.matcher(n.desc().split("\n")[0]).lookingAt()) continue;
                    Event e = parse(n.desc());
                    if (wanted.test(e)) return e;
                }
                if (byDesc(nodes, NO_EVENTS) != null || byDesc(nodes, END_OF_LIST) != null) return null;
                dragUntilMoved(shot, (int) (h * 0.80), (int) (h * 0.45), "down the Details list");
            }
            return null;
        } finally {
            overAdb = false;
            hooks.AppHooks.reopenSession();
        }
    }

    /**
     * Opens the sheet of the event with this number: the list read from its top over adb until the card ("# 481 / ...")
     * is whole on the screen, a new Appium session attached (without starting the app, so nothing on screen closes),
     * then the card tapped until the screen dims behind its sheet. Page objects are built again on the new session.
     */
    public void openEventSheet(String id) {
        int h = (int) screenSize().getHeight();
        dropdown();
        int[] at = null;
        switchToAdb();
        try {
            for (int page = 0; page < 300 && at == null; page++) {
                List<Node> nodes = readNodes();
                BufferedImage shot = readScreen();
                for (Node n : nodes) {
                    if (n.desc().startsWith("# " + id + " /") && n.top() > 250 && n.bottom() < h - 140 && n.box().getHeight() > 100) {
                        at = new int[] {n.midX(), n.top() + Math.min(60, n.box().getHeight() / 2)};
                    }
                }
                if (at != null || byDesc(nodes, END_OF_LIST) != null || byDesc(nodes, NO_EVENTS) != null) break;
                dragUntilMoved(shot, (int) (h * 0.80), (int) (h * 0.45), "down to #" + id);
            }
        } finally {
            overAdb = false;
            hooks.AppHooks.reopenSession();
        }
        if (at == null) throw new NoSuchElementException("Downtime Details: no card for #" + id + " from the list's top to its end");
        new DowntimeDetailsPage(hooks.AppHooks.getDriver()).tapUntilSheet(at[0], at[1], "#" + id);
    }

    /** "# 1101 / Morning Shift / 21 Nov 26\nteam 2\nAnil kumar m\n10*10 Products\n13:03 - 13:03\n7s". */
    public static Event parse(String desc) {
        List<String> lines = new ArrayList<>();
        for (String l : desc.split("\n")) if (!l.isBlank()) lines.add(l.trim());
        Matcher head = lines.isEmpty() ? null : HEADER.matcher(lines.get(0));
        if (head == null || !head.find()) throw new IllegalArgumentException("Not a Details event card: \"" + desc.replace("\n", " | ") + "\"");
        String start = "", end = "", duration = "";
        for (String l : lines) {
            Matcher t = TIMES.matcher(l);
            if (start.isEmpty() && t.matches()) {
                start = t.group(1);
                end = t.group(2);
            } else if (!start.isEmpty() && duration.isEmpty() && !l.isBlank() && DURATION.matcher(l).matches()) {
                duration = l;
            }
        }
        if (start.isEmpty() || duration.isEmpty()) throw new IllegalArgumentException("Details event card without times or duration: \"" + desc.replace("\n", " | ") + "\"");
        return new Event(head.group(1), head.group(2), head.group(3), start, end, duration, List.copyOf(lines));
    }

    // ═══════════════════════════════════════════════════════
    //  FILTERS: DATE RANGE, OPERATOR, TEAM, SHIFT, PRODUCT
    // ═══════════════════════════════════════════════════════

    private void openFilters() {
        tapRequired(Locators.id(FILTER), "the Details filter button");
        if (!elementUtils.waitUntilTrue("Filters", 8, () -> byDesc(snapshot(), "Filters") != null)) {
            throw new IllegalStateException("Downtime Details: the filter button opened no Filters sheet. On screen: " + visibleMessages());
        }
    }

    /** "Select Date Range" from the Filters sheet: a preset chip (Today ... This year) applied, then the filters applied. */
    public void pickRangePreset(String chip) {
        String before = range();
        openFilters();
        openRangeChooser();
        tapChip(chip);
        tapRequired(Locators.id("filterPage_applyBtn"), "Apply on Select Date Range");
        applyFilters();
        if (!chip.equals("Today") && !chip.equals("Custom")) waitRangeChange(before, chip);
    }

    /**
     * The preset chips "Select Date Range" offers (Today ... This year; Custom left out), read from the app. The range is
     * left as it was: the current preset's chip is applied again.
     */
    public List<String> rangePresets(String current) {
        openFilters();
        openRangeChooser();
        List<String> out = new ArrayList<>();
        for (Node n : byIdPattern(snapshot(), "filterPage_filterChip_\\d+")) {
            String chip = n.desc().trim();
            if (!chip.isEmpty() && !chip.equals("Custom")) out.add(chip);
        }
        tapChip(current);
        tapRequired(Locators.id("filterPage_applyBtn"), "Apply on Select Date Range");
        applyFilters();
        waitForEvents(current);
        return out;
    }

    /** Custom: the month calendar's two days tapped (the start, then the end), Apply, then the filters applied. */
    public void pickCustomRange(LocalDate from, LocalDate to) {
        openFilters();
        openRangeChooser();
        tapChip("Custom");
        tapCalendarDay(from);
        tapCalendarDay(to);
        tapRequired(Locators.id("filterPage_applyBtn"), "Apply on Select Date Range");
        applyFilters();
        waitForEvents("a custom range");
    }

    /** Whether the Custom calendar offers the day (days after today are greyed out and leave the tree). */
    public boolean customCalendarOffers(LocalDate day) {
        openFilters();
        openRangeChooser();
        tapChip("Custom");
        boolean offered = byDesc(snapshot(), dayDesc(day)) != null;
        tapRequired(Locators.id("filterPage_cancelBtn"), "Cancel on Select Date Range");
        closeFilters();
        return offered;
    }

    private void openRangeChooser() {
        tapRequired(Locators.id("dateRangeTile_filterBtn"), "the Filters sheet's calendar button");
        if (!elementUtils.waitUntilTrue("Select Date Range", 8, () -> byDesc(snapshot(), "Select Date Range") != null)) {
            throw new IllegalStateException("Downtime Details: no \"Select Date Range\" after the calendar button. On screen: " + visibleMessages());
        }
    }

    private void tapChip(String chip) {
        for (Node n : byIdPattern(snapshot(), "filterPage_filterChip_\\d+")) {
            if (n.desc().trim().equals(chip)) {
                tapNode(n);
                return;
            }
        }
        throw new NoSuchElementException("Select Date Range: no \"" + chip + "\" chip. On screen: " + visibleMessages());
    }

    /** "21, Saturday, November 21, 2026". */
    private static String dayDesc(LocalDate d) {
        return d.getDayOfMonth() + ", " + d.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + ", "
                + d.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + d.getDayOfMonth() + ", " + d.getYear();
    }

    protected void tapCalendarDay(LocalDate day) {
        for (int i = 0; i < 24; i++) {
            Node n = byDesc(snapshot(), dayDesc(day));
            if (n != null) {
                tapNode(n);
                return;
            }
            Node prev = byDesc(snapshot(), "Previous month");
            if (prev == null) break;
            tapNode(prev);
        }
        throw new NoSuchElementException("Select Date Range: the calendar has no \"" + dayDesc(day) + "\". On screen: " + visibleMessages());
    }

    /** Apply on the Filters sheet; the sheet's closing is judged on the screen (its scrim gone), as the tree can lag. */
    private void applyFilters() {
        // the Filters sheet can close by itself once a choice is made (2026-11-22 00:09: no Apply left to tap)
        if (!elementUtils.waitUntilTrue("the Filters sheet's Apply", 3, () -> dimmed(screen()) && byId(snapshot(), "filterMainPage_applyBtn") != null)) {
            if (!dimmed(screen())) return;
        }
        tapRequired(Locators.id("filterMainPage_applyBtn"), "Apply on Filters");
        if (!elementUtils.waitUntilTrue("the Filters sheet to close", 8, () -> !dimmed(screen()))) {
            throw new IllegalStateException("Downtime Details: the Filters sheet stayed open after Apply");
        }
    }

    /** Closes the Filters sheet without applying: a tap on the dimmed screen above it (its scrim, 0 to 700 px). */
    public void closeFilters() {
        if (!dimmed(screen())) return;
        tapAtRealistic(360, (int) (screenSize().getHeight() * 0.20));
        if (!elementUtils.waitUntilTrue("the Filters sheet to close", 8, () -> !dimmed(screen()))) {
            throw new IllegalStateException("Downtime Details: the Filters sheet stayed open after a tap on its scrim");
        }
    }

    /** The filters the sheet offers for the status and range on screen ("Master Group", "Reason", "Operator"...). */
    public List<String> filterNames() {
        openFilters();
        java.util.LinkedHashSet<String> names = new java.util.LinkedHashSet<>();
        try {
            for (int i = 0; i < 5; i++) {
                List<Node> nodes = snapshot();
                int before = names.size();
                for (Node n : drawerItems(nodes)) names.add(n.desc().split("\n")[0].trim());
                if (i > 0 && names.size() == before) break;
                scrollDrawers(nodes);
            }
        } finally {
            closeFilters();
        }
        return new ArrayList<>(names);
    }

    /** "Operator\n0 selected": the filter rows down the sheet's left side. */
    private static List<Node> drawerItems(List<Node> nodes) {
        List<Node> out = new ArrayList<>();
        for (Node n : nodes) if (n.desc().matches("(?s)[^\n]+\n\\s*\\d+ selected\\s*")) out.add(n);
        out.sort(java.util.Comparator.comparingInt(Node::top));
        return out;
    }

    private void scrollDrawers(List<Node> nodes) {
        List<Node> items = drawerItems(nodes);
        if (items.isEmpty()) return;
        Node first = items.get(0), last = items.get(items.size() - 1);
        pointerDrag(first.midX(), last.midY(), first.midY());
        lookAfterDrag(position(nodes));
    }

    private void waitRangeChange(String before, String chip) {
        if (!elementUtils.waitUntilTrue("the range to change for " + chip, 15, () -> !range().equals(before))) {
            throw new IllegalStateException("Downtime Details: the Selected Range stayed " + before + " after \"" + chip + "\"");
        }
        waitForEvents(chip);
    }

    /** The options of one filter ("Operator", "Operator Team", "Shift", "Product"): name and its event count, "Anil kumar m (1)". */
    public Map<String, Integer> filterOptions(String filter) {
        openFilters();
        try {
            openDrawer(filter);
            Map<String, Integer> out = new LinkedHashMap<>();
            List<Node>[] rows = new List[] {List.of()};
            // the options come a moment after the filter is picked
            elementUtils.waitUntilTrue("the " + filter + " options", 6, () -> !(rows[0] = optionRows(snapshot())).isEmpty());
            for (Node n : rows[0]) {
                Matcher m = OPTION.matcher(n.desc().trim());
                if (m.matches()) out.put(m.group(1).trim(), Integer.parseInt(m.group(2)));
            }
            return out;
        } finally {
            closeFilters();
        }
    }

    /** "Anil kumar m (1)": an option and its event count. */
    private static final Pattern OPTION = Pattern.compile("(.+?)\\s*\\((\\d+)\\)");

    /**
     * The options of the filter picked: rows right of the filter column that read "name (n)". Their checkbox ids sit on
     * nodes without text (filterMainPageMachineTab_checkbox_9 beside "Anil kumar m (1)", 2026-11-21), so the rows are
     * found by their text.
     */
    private static List<Node> optionRows(List<Node> nodes) {
        int column = 0;
        for (Node n : drawerItems(nodes)) column = Math.max(column, n.right());
        List<Node> out = new ArrayList<>();
        for (Node n : nodes) {
            if (column > 0 && n.left() >= column - 2 && !n.desc().contains("\n") && OPTION.matcher(n.desc().trim()).matches()) out.add(n);
        }
        out.sort(java.util.Comparator.comparingInt(Node::top));
        return out;
    }

    /** One option of a filter ticked, then the filters applied. */
    public void applyFilter(String filter, String option) {
        openFilters();
        openDrawer(filter);
        Node[] box = {null};
        if (!elementUtils.waitUntilTrue("\"" + option + "\" under " + filter, 6, () -> {
            for (Node n : optionRows(snapshot())) if (n.desc().trim().startsWith(option + " (")) return (box[0] = n) != null;
            return false;
        })) {
            closeFilters();
            throw new NoSuchElementException("Downtime Details filters: no \"" + option + "\" under " + filter + ". On screen: " + visibleMessages());
        }
        tapNode(box[0]);
        applyFilters();
        waitForEvents(filter + " = " + option);
    }

    /**
     * The option ticked off again, then Apply - the range picked stays. (Clear All clears the date range too: the list
     * went back to today, 2026-11-22.)
     */
    public void removeFilter(String filter, String option) {
        applyFilter(filter, option);
    }

    /** Clear All on the Filters sheet, then Apply: every filter and the date range back to their defaults. */
    public void clearFilters() {
        openFilters();
        tapRequired(Locators.id("filterMainPage_clearAllBtn"), "Clear All on Filters");
        applyFilters();
        waitForEvents("Clear All");
    }

    /** The filter's row on the sheet's left ("Operator\n0 selected"), the rows dragged up when it is further down. */
    private void openDrawer(String filter) {
        for (int i = 0; i < 5; i++) {
            List<Node> nodes = snapshot();
            for (Node n : drawerItems(nodes)) {
                if (n.desc().split("\n")[0].trim().equals(filter)) {
                    tapNode(n);
                    return;
                }
            }
            scrollDrawers(nodes);
        }
        throw new NoSuchElementException("Downtime Details filters: no \"" + filter + "\" row. On screen: " + visibleMessages());
    }

    /** The range's first day, "21 Nov 26". */
    public LocalDate rangeStartDay() {
        Matcher m = RANGE.matcher(range());
        if (!m.matches()) throw new IllegalStateException("Downtime Details range not read: " + range());
        return LocalDate.parse(m.group(1), DateTimeFormatter.ofPattern("dd MMM yy", Locale.ENGLISH));
    }

    public LocalDate rangeEndDay() {
        Matcher m = RANGE.matcher(range());
        if (!m.matches()) throw new IllegalStateException("Downtime Details range not read: " + range());
        return LocalDate.parse(m.group(3), DateTimeFormatter.ofPattern("dd MMM yy", Locale.ENGLISH));
    }
}
