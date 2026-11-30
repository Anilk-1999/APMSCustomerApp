package pageObject.insights.machines;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Rectangle;

import io.appium.java_client.android.AndroidDriver;
import pageObject.insights.machines.DowntimeSessions.Session;
import utilities.Locators;
import utilities.ScreenSnapshot.Node;

/**
 * Insights > Machines > a machine > Information > Downtime > Summary: "Selected Range" (the shift day, "19 Nov 26 08:00
 * to 20 Nov 26 07:59"), a chip per shift, the hour chart, the status tiles ("5.27%\n37m 50s\nSetup", Running and
 * Stopped selected when the screen opens - a selected tile has a dark-blue border and a light-blue fill, the
 * accessibility tree says nothing), then the session cards newest first ("#\n<id>\n<HH:mm> - <HH:mm>\n<status>..."), and
 * the icon legend at the bottom. A card is one node: its icons are drawn, not named. Tapping a card opens its sheet
 * (sessionsPage_sheet).
 */
public class DowntimeSummaryPage extends ProductionPlanBasePage {

    private static final String ARROW = "m2Session_downtimeArrowBtn";
    private static final String CHART = "sessionsPage_hourChart";
    private static final String TILE = "sessionsPage_statusFilter_\\d+";
    private static final String SHIFT = "sessionsPage_shiftFilter_\\d+";
    private static final Pattern CARD = Pattern.compile("sessionsPage_sessionItem_(\\d+)");
    private static final String SHEET = "sessionsPage_sheet";
    private static final String BACK = "machinesDashboard_backButton";
    /** Drags run down the list right of its middle: clear of the hour chart's gestures and left of the voice button. */
    protected static final int DRAG_X = 560;
    /** -DdowntimeTrace=true prints every page of cards the list read sees, and how far each drag moved the list. */
    protected static final boolean TRACE = Boolean.getBoolean("downtimeTrace");
    protected static final Pattern RANGE = Pattern.compile("(\\d{2} [A-Z][a-z]{2} \\d{2}) (\\d{2}:\\d{2}) to (\\d{2} [A-Z][a-z]{2} \\d{2}) (\\d{2}:\\d{2})");

    public DowntimeSummaryPage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════
    //  OPENING AND LEAVING
    // ═══════════════════════════════════════════════════════

    /** From the machine view: the Downtime tile's arrow, then the Summary waited for. */
    public void openFromMachineView() {
        if (!reveal(Locators.id(ARROW), 8)) {
            throw new NoSuchElementException("Customer app machine view: no Downtime tile arrow (" + ARROW + "). On screen: " + visibleMessages());
        }
        // the arrow can be in the tree while it sits under the app bar or at the foot of the screen (the machine view left
        // scrolled by the scenario before - 2026-11-20 runs: two taps opened nothing): it is brought to the middle first,
        // then its own middle is tapped, and the tap is repeated once the screen is still the machine view
        int h = screenSize().getHeight();
        for (int attempt = 0; attempt < 6; attempt++) {
            Node arrow = byId(snapshot(), ARROW);
            if (arrow == null) {
                reveal(Locators.id(ARROW), 4);
                continue;
            }
            if (arrow.midY() < 320) {
                pointerDrag(DRAG_X, (int) (h * 0.40), (int) (h * 0.65));
                continue;
            }
            if (arrow.midY() > h - 260) {
                pointerDrag(DRAG_X, (int) (h * 0.65), (int) (h * 0.40));
                continue;
            }
            tapNode(arrow);
            if (isOpen(12)) {
                waitForList();
                return;
            }
        }
        throw new IllegalStateException("Customer app: the Downtime Summary did not open. On screen: " + visibleMessages());
    }

    /**
     * The list comes a moment after the screen (and again after a new date): a card that reads as a session, or the
     * legend at the foot of an empty list. 2026-11-20: a read straight after the date was picked found no card and stopped.
     */
    private void waitForList() {
        if (!elementUtils.waitUntilTrue("the Downtime Summary's session list", 20, () -> {
            List<Node> nodes = snapshot();
            if (legendShown(nodes) || byDesc(nodes, NO_SESSIONS) != null) return true;
            for (Node n : nodes) if (CARD.matcher(n.id()).matches() && n.desc().contains(" - ")) return true;
            // a day whose status cards are all unselected ones - 14 Nov had only Idle and Log Off, Running and Stopped
            // (selected by default) none - lists no card at all (2026-11-22)
            List<Node> tiles = byIdPattern(nodes, TILE);
            if (tiles.isEmpty()) return false;
            BufferedImage shot = screen();
            return tiles.stream().noneMatch(t -> selected(shot, t.box()));
        })) {
            throw new IllegalStateException("Downtime Summary: no session card, no legend and no \"" + NO_SESSIONS + "\" within 20 s. On screen: " + visibleMessages());
        }
    }

    /** A day without a session: the range, then only this note (no chips, chart, status cards or list; 2026-11-21). */
    public static final String NO_SESSIONS = "No Sessions Occurred";

    /** What the screen shows under its range: the empty-day note, status cards, shift chips, hour chart, cards. */
    public record Body(boolean noSessionsNote, int statusCards, int shiftChips, boolean hourChart, int sessionCards) {
    }

    public Body body() {
        List<Node> nodes = snapshot();
        return new Body(byDesc(nodes, NO_SESSIONS) != null, byIdPattern(nodes, TILE).size(), byIdPattern(nodes, SHIFT).size(),
                byId(nodes, CHART) != null, byIdPattern(nodes, CARD.pattern()).size());
    }

    /**
     * Opens the calendar on the selected day and drags its day wheel one row on, past it; returns the three wheels as
     * they settle ("November 21 2026"), then confirms with OK. The wheel greys out the days after today.
     */
    public String dayWheelOnePastSelected() {
        tapRequired(Locators.id("singleDatePick_openBtn"), "the Downtime Summary's calendar button");
        if (!elementUtils.waitUntilTrue("Select Date", 8, () -> byDesc(snapshot(), "Select Date") != null)) {
            throw new IllegalStateException("Downtime Summary: the calendar did not open. On screen: " + visibleMessages());
        }
        Node day = wheels().get(1);
        pointerDrag(day.midX(), day.midY(), day.midY() - 57);
        String[] last = {""};
        // the wheel settles where it is allowed to: read until two reads agree
        elementUtils.waitUntilTrue("the day wheel to settle", 5, () -> {
            List<Node> w = wheels();
            String now = w.size() == 3 ? w.get(0).desc().trim() + " " + w.get(1).desc().trim() + " " + w.get(2).desc().trim() : "";
            boolean same = !now.isEmpty() && now.equals(last[0]);
            last[0] = now;
            return same;
        });
        tapRequired(Locators.id("singleDatePick_okBtn"), "OK on Select Date");
        waitForList();
        return last[0];
    }

    public boolean isOpen(int secs) {
        return elementUtils.waitUntilTrue("the Downtime Summary", secs, () -> {
            List<Node> nodes = snapshot();
            return (!byIdPattern(nodes, TILE).isEmpty() || byDesc(nodes, NO_SESSIONS) != null) && byDesc(nodes, "Selected Range") != null;
        });
    }

    // ═══════════════════════════════════════════════════════
    //  THE MACHINE SELECTOR (the title's dropdown)
    // ═══════════════════════════════════════════════════════

    private static final String MACHINE_TITLE = "machineAppTitle_selectorBtn";
    private static final String MACHINE_ITEM = "machineAppTitle_machineItem_\\d+";

    /** The machine the screen shows: the title's name. */
    public String machineTitle() {
        Node btn = byId(snapshot(), MACHINE_TITLE);
        if (btn == null) throw new NoSuchElementException("Downtime Summary: no machine title (" + MACHINE_TITLE + "). On screen: " + visibleMessages());
        for (Node n : snapshot()) {
            if (!n.desc().isBlank() && n.top() >= btn.top() - 4 && n.bottom() <= btn.bottom() + 4 && n.left() >= btn.left() - 4) return n.desc().trim();
        }
        throw new NoSuchElementException("Downtime Summary: the machine title has no name");
    }

    /**
     * Every machine the title's dropdown ("Select Machines") offers, top to bottom - the list read down to its end, the
     * sheet then closed by its handle. The machine on screen is not in the list (2026-11-21).
     */
    public List<String> offeredMachines() {
        openMachineSheet();
        java.util.LinkedHashSet<String> names = new java.util.LinkedHashSet<>();
        for (int i = 0; i < 60; i++) {
            List<Node> nodes = snapshot();
            int before = names.size();
            for (Node n : machineItems(nodes)) names.add(machineName(n));
            if (i > 0 && names.size() == before) break;
            pointerDrag(360, (int) (screenSize().getHeight() * 0.90), (int) (screenSize().getHeight() * 0.62));
            lookAfterDrag(position(nodes));
        }
        closeMachineSheet();
        System.out.println("[App] the machine list offers " + names.size() + " machines");
        return new ArrayList<>(names);
    }

    /** Switches the screen to the machine: its row in "Select Machines" tapped, then its name awaited in the title. */
    public void switchMachine(String name) {
        openMachineSheet();
        for (int i = 0; i < 60; i++) {
            List<Node> nodes = snapshot();
            for (Node n : machineItems(nodes)) {
                if (machineName(n).equals(name) && n.midY() < screenSize().getHeight() - 60) {
                    tapNode(n);
                    if (!elementUtils.waitUntilTrue("the title to read " + name, 15, () -> {
                        try {
                            return machineTitle().equals(name);
                        } catch (NoSuchElementException notYet) {
                            return false;
                        }
                    })) {
                        throw new IllegalStateException("Downtime Summary: after picking \"" + name + "\" the title reads " + machineTitle());
                    }
                    if (!isOpen(20)) {
                        // 2026-11-22 23:13: picking "Control plan Machine" here once opened its machine view instead (the
                        // same pick passed an hour before): told as an app finding, and the Downtime opened from there
                        if (byId(snapshot(), "machine2Page_moreMenuBtn") == null) {
                            throw new IllegalStateException("Downtime Summary of \"" + name + "\" did not come up. On screen: " + visibleMessages());
                        }
                        System.out.println("[App finding] picking \"" + name + "\" in the Downtime Summary's machine dropdown opened its machine view, not its Downtime Summary; the Downtime is opened from the machine view");
                        openFromMachineView();
                    }
                    waitForList();
                    return;
                }
            }
            String now = position(nodes);
            pointerDrag(360, (int) (screenSize().getHeight() * 0.90), (int) (screenSize().getHeight() * 0.62));
            if (position(lookAfterDrag(now)).equals(now)) break;
        }
        throw new NoSuchElementException("Select Machines: no \"" + name + "\" in the list");
    }

    private void openMachineSheet() {
        tapRequired(Locators.id(MACHINE_TITLE), "the machine title's dropdown");
        // the sheet's title comes before its rows (the machines are fetched): both are waited for (2026-11-21: a search
        // right after the title found no row)
        if (!elementUtils.waitUntilTrue("Select Machines and its rows", 15, () -> {
            List<Node> nodes = snapshot();
            return byDesc(nodes, "Select Machines") != null && !machineItems(nodes).isEmpty();
        })) {
            throw new IllegalStateException("The machine dropdown did not show \"Select Machines\" with its machines. On screen: " + visibleMessages());
        }
    }

    /** Closes "Select Machines" if a failed step left it open. */
    public void closeMachineSheetIfOpen() {
        if (byDesc(snapshot(), "Select Machines") != null) closeMachineSheet();
    }

    /** The sheet is closed by dragging its handle (above its title) down: a tap on the dimmed screen does not close it. */
    private void closeMachineSheet() {
        Node title = byDesc(snapshot(), "Select Machines");
        if (title == null) return;
        pointerDrag(360, title.top() - 40, screenSize().getHeight() - 10);
        if (!elementUtils.waitUntilTrue("Select Machines to close", 8, () -> byDesc(snapshot(), "Select Machines") == null)) {
            throw new IllegalStateException("\"Select Machines\" stayed open after its handle was dragged down");
        }
    }

    private static List<Node> machineItems(List<Node> nodes) {
        List<Node> out = new ArrayList<>();
        for (Node n : nodes) if (n.desc().contains("\n") && n.id().isBlank() && "android.widget.RadioButton".equals(n.cls())) out.add(n);
        if (out.isEmpty()) for (Node n : byIdPattern(nodes, MACHINE_ITEM)) if (n.desc().contains("\n")) out.add(n);
        return out;
    }

    /** "production\nApms Stage Test": the machine's name is the first line (the unit the second). */
    private static String machineName(Node item) {
        return item.desc().split("\n")[0].trim();
    }

    /** From the Analysis or the Details: the Summary tab, then its list (or empty note) waited for. */
    public void openSummaryTab() {
        tapRequired(Locators.id("machinesDashboard_summaryTab"), "the Summary tab");
        // 2026-11-22 evening: after a Submit the Summary showed its loading skeleton for over 22 s
        long from = System.currentTimeMillis();
        if (!isOpen(60)) throw new IllegalStateException("Downtime Summary: the Summary tab still loading 60 s after it was tapped. On screen: " + visibleMessages());
        slowLoad("the Summary tab", from);
        waitForList();
    }

    /** A load the app took over 10 s for is told in the log (the app's time, not the test's). */
    protected static void slowLoad(String what, long fromMillis) {
        long s = (System.currentTimeMillis() - fromMillis) / 1000;
        if (s > 10) System.out.println("[App] Downtime Summary: " + what + " took " + s + " s to load");
    }

    /** Back to the machine view with the screen's own back arrow. */
    public void leave() {
        closeDetailsIfOpen();
        tapRequired(Locators.id(BACK), "the Downtime Summary's back arrow");
    }

    // ═══════════════════════════════════════════════════════
    //  THE HEAD OF THE SCREEN
    // ═══════════════════════════════════════════════════════

    /** "19 Nov 26 08:00 to 20 Nov 26 07:59". */
    public String range() {
        for (Node n : snapshot()) if (RANGE.matcher(n.desc().trim()).matches()) return n.desc().trim();
        throw new NoSuchElementException("Downtime Summary: no Selected Range. On screen: " + visibleMessages());
    }

    /** The range's start "HH:mm" ("08:00"). */
    public String rangeStart() {
        Matcher m = RANGE.matcher(range());
        if (!m.matches()) throw new IllegalStateException("Downtime Summary range not read: " + range());
        return m.group(2);
    }

    public Matcher rangeParts() {
        Matcher m = RANGE.matcher(range());
        if (!m.matches()) throw new IllegalStateException("Downtime Summary range not read: " + range());
        return m;
    }

    private static final List<String> MONTHS = List.of("January", "February", "March", "April", "May", "June", "July", "August",
            "September", "October", "November", "December");

    /**
     * Picks a day with the calendar button's "Select Date" wheels (month, day, year side by side, each wheel's chosen
     * value its own node) - each wheel turned one row at a time until it reads the day's value - then OK, and waits for
     * the Selected Range to start that day.
     */
    public void pickDate(java.time.LocalDate day) {
        tapRequired(Locators.id("singleDatePick_openBtn"), "the Downtime Summary's calendar button");
        if (!elementUtils.waitUntilTrue("Select Date", 8, () -> byDesc(snapshot(), "Select Date") != null)) {
            throw new IllegalStateException("Downtime Summary: the calendar did not open. On screen: " + visibleMessages());
        }
        turnWheel(0, MONTHS.get(day.getMonthValue() - 1), MONTHS.indexOf(MONTHS.get(day.getMonthValue() - 1)));
        turnWheel(2, String.valueOf(day.getYear()), day.getYear());
        turnWheel(1, String.valueOf(day.getDayOfMonth()), day.getDayOfMonth());
        tapRequired(Locators.id("singleDatePick_okBtn"), "OK on Select Date");
        String start = day.format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yy", java.util.Locale.ENGLISH));
        // 2026-11-22: after OK on 19 Nov the screen showed its loading skeleton for over 15 s
        long from = System.currentTimeMillis();
        if (!elementUtils.waitUntilTrue("the range starting " + start, 60, () -> {
            for (Node n : snapshot()) if (n.desc().trim().startsWith(start + " ") && RANGE.matcher(n.desc().trim()).matches()) return true;
            return false;
        })) {
            String shown = snapshot().stream().map(n -> n.desc().trim()).filter(d -> RANGE.matcher(d).matches()).findFirst()
                    .orElse("nothing (still loading)");
            throw new IllegalStateException("Downtime Summary: 60 s after OK on " + start + " the Selected Range reads " + shown + ". On screen: " + visibleMessages());
        }
        slowLoad(start, from);
        waitForList();
    }

    /** The three wheels' chosen values, left to right. */
    private List<Node> wheels() {
        List<Node> nodes = snapshot();
        Node title = byDesc(nodes, "Select Date");
        List<Node> out = new ArrayList<>();
        if (title == null) return out;
        for (Node n : nodes) {
            if (n.top() > title.bottom() - 2 && n.box().getHeight() > 200 && !n.desc().isBlank() && !n.desc().equals("OK")) out.add(n);
        }
        out.sort(java.util.Comparator.comparingInt(Node::left));
        return out;
    }

    /** Turns one wheel a row at a time (a drag of one row's height) until it reads the value. */
    private void turnWheel(int index, String value, int target) {
        for (int i = 0; i < 40; i++) {
            List<Node> w = wheels();
            if (w.size() != 3) throw new IllegalStateException("Select Date: expected 3 wheels, found " + w.size() + ". On screen: " + visibleMessages());
            Node wheel = w.get(index);
            String now = wheel.desc().trim();
            if (now.equals(value)) return;
            int current = index == 0 ? MONTHS.indexOf(now) : Integer.parseInt(now);
            // dragging down shows the earlier values above: one row is about 57 px on the 720 x 1600 screen
            int x = wheel.midX(), y = wheel.midY(), row = 57;
            pointerDrag(x, y, current > target ? y + row : y - row);
            String before = now;
            elementUtils.waitUntilTrue("the wheel to settle", 3, () -> {
                List<Node> again = wheels();
                return again.size() == 3 && !again.get(index).desc().trim().equals(before);
            });
        }
        throw new IllegalStateException("Select Date: the wheel " + index + " did not reach " + value);
    }

    /** The shift chips: "Morning Shift (08:00 to 19:59)". */
    public List<String> shiftChips() {
        List<String> out = new ArrayList<>();
        for (Node n : byIdPattern(snapshot(), SHIFT)) out.add(n.desc().trim());
        return out;
    }

    public boolean hasHourChart() {
        return byId(snapshot(), CHART) != null;
    }

    public List<String> tabs() {
        List<String> out = new ArrayList<>();
        for (String id : List.of("machinesDashboard_summaryTab", "machinesDashboard_analysisTab", "machinesDashboard_detailsTab")) {
            Node n = byId(snapshot(), id);
            if (n != null) out.add(n.desc().trim());
        }
        return out;
    }

    // ═══════════════════════════════════════════════════════
    //  STATUS TILES
    // ═══════════════════════════════════════════════════════

    /** One status tile: "5.27%", "37m 50s", "Setup", and whether it is selected (from its drawn border). */
    public record Tile(String status, String percent, String duration, boolean selected) {
        public double percentValue() {
            return Double.parseDouble(percent.replace("%", "").trim());
        }
    }

    /** Every tile, the row swiped from left to right until no new one comes; the row is swiped back afterwards. */
    public Map<String, Tile> tiles() {
        return tiles(java.util.Set.of());
    }

    /**
     * The tiles, read only until every one in enough has been seen in full view (2026-11-22: reading the whole row, six
     * swipes there and six back, cost 15 s a day when only Running and Stopped were needed); with enough empty, every
     * tile. A status not in the row is only known after the whole row was read.
     */
    public Map<String, Tile> tiles(java.util.Set<String> enough) {
        Map<String, Tile> tiles = new LinkedHashMap<>();
        java.util.Set<String> seenWhole = new java.util.HashSet<>();
        String before = "";
        int swiped = 0;
        for (int i = 0; i < 6; i++) {
            List<Node> nodes = snapshot();
            BufferedImage shot = screen();
            for (Node n : byIdPattern(nodes, TILE)) {
                String[] lines = n.desc().split("\n");
                if (lines.length < 3) continue;
                String status = lines[2].trim();
                // a tile cut by the screen's edge cannot be judged by its border: read again once it is in full view
                boolean whole = n.left() >= 0 && n.right() <= shot.getWidth() - 2 && n.box().getWidth() > 150;
                if (whole || !tiles.containsKey(status)) {
                    tiles.put(status, new Tile(status, lines[0].trim(), lines[1].trim(), whole && selected(shot, n.box())));
                }
                if (whole) seenWhole.add(status);
            }
            if (!enough.isEmpty() && seenWhole.containsAll(enough)) break;
            String now = String.join("|", tiles.keySet()) + tiles.values().stream().filter(t -> t.selected).count();
            if (now.equals(before)) break;
            before = now;
            swipeTiles(true);
            swiped++;
        }
        // back to the first tile: as many swipes as were made (a tree read costs up to 5 s on a long day's list)
        for (int i = 0; i < swiped; i++) swipeTiles(false);
        return tiles;
    }

    /**
     * Taps the status's tile (it toggles its selection) once the tile is in full view, and waits for its border to show
     * the change. On a long day the app takes about 10 s to draw the new list (yesterday's, 2026-11-20), and a second
     * tap in that time toggles the tile back.
     */
    public void toggle(String status) {
        for (int i = 0; i < 6; i++) {
            for (Node n : byIdPattern(snapshot(), TILE)) {
                String[] lines = n.desc().split("\n");
                if (lines.length >= 3 && lines[2].trim().equals(status) && n.box().getWidth() > 150) {
                    Rectangle box = n.box();
                    boolean was = selected(screen(), box);
                    tapNode(n);
                    String turned = was ? "unselected" : "selected";
                    if (!elementUtils.waitUntilTrue("the \"" + status + "\" card to turn " + turned, 30, () -> selected(screen(), box) != was)) {
                        throw new IllegalStateException("Downtime Summary: the \"" + status + "\" status card did not turn " + turned
                                + " within 30 s of a tap. On screen: " + visibleMessages());
                    }
                    return;
                }
            }
            swipeTiles(true);
        }
        throw new NoSuchElementException("Downtime Summary: no \"" + status + "\" status tile. On screen: " + visibleMessages());
    }

    private void swipeTiles(boolean towardsRight) {
        Node row = null;
        for (Node n : byIdPattern(snapshot(), TILE)) if (row == null || n.top() < row.top()) row = n;
        if (row == null) return;
        int y = row.midY(), w = screenSize().getWidth();
        if (towardsRight) sideDrag(w * 3 / 4, w / 4, y);
        else sideDrag(w / 4, w * 3 / 4, y);
    }

    /** A slow sideways drag along the tile row (a fast one flings past the tiles). */
    private void sideDrag(int fromX, int toX, int y) {
        org.openqa.selenium.interactions.PointerInput finger = new org.openqa.selenium.interactions.PointerInput(
                org.openqa.selenium.interactions.PointerInput.Kind.TOUCH, "finger");
        org.openqa.selenium.interactions.Sequence drag = new org.openqa.selenium.interactions.Sequence(finger, 0);
        drag.addAction(finger.createPointerMove(java.time.Duration.ZERO, org.openqa.selenium.interactions.PointerInput.Origin.viewport(), fromX, y));
        drag.addAction(finger.createPointerDown(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
        drag.addAction(new org.openqa.selenium.interactions.Pause(finger, java.time.Duration.ofMillis(100)));
        drag.addAction(finger.createPointerMove(java.time.Duration.ofMillis(600), org.openqa.selenium.interactions.PointerInput.Origin.viewport(), toX, y));
        drag.addAction(finger.createPointerUp(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(drag));
    }

    /** A selected tile's border is dark blue; an unselected one's is light grey. */
    private static boolean selected(BufferedImage shot, Rectangle box) {
        int dark = 0, all = 0;
        for (int x = box.getX() + 24; x < box.getX() + box.getWidth() - 24; x += 3) {
            for (int dy = 0; dy <= 4; dy++) {
                int y = box.getY() + dy;
                if (y < 0 || y >= shot.getHeight() || x >= shot.getWidth()) continue;
                int rgb = shot.getRGB(x, y), r = rgb >> 16 & 0xff, g = rgb >> 8 & 0xff, b = rgb & 0xff;
                all++;
                if (b > 90 && b > r + 50 && r < 120 && g < 140) dark++;
            }
        }
        return all > 0 && dark * 5 >= all / 5;
    }

    // ═══════════════════════════════════════════════════════
    //  SESSION CARDS
    // ═══════════════════════════════════════════════════════

    /**
     * Every session card of the range, the list flung to its foot and read from there up to its top; returned oldest
     * first. A list whose Appium tree goes stale is read over adb from then on, and a new Appium session is attached at
     * the end: page objects built on the old one are built again (see {@link #isOn}).
     */
    public List<Session> allSessions() {
        try {
            return readAllSessions();
        } finally {
            if (overAdb) {
                overAdb = false;
                hooks.AppHooks.reopenSession();
            }
        }
    }

    /**
     * User, 2026-11-21: "first scroll full down, then from down check properly, instead of scrolling slowly". The list
     * is flung to its foot (the legend) without reading it on the way, then read page by page upwards - the oldest
     * session first, as the sessions are checked - until its top (the hour chart).
     */
    private List<Session> readAllSessions() {
        int h = (int) screenSize().getHeight();
        Look look = flingToFoot();
        // oldest first: each page's cards bottom up, page after page upwards
        Map<String, Session> seen = new LinkedHashMap<>();
        // a card's icons are cut from the screen once it is in full view, and named once every card is read
        Map<String, List<BufferedImage>> crops = new LinkedHashMap<>();
        String stop = "400 pages";
        java.util.Set<String> previous = java.util.Set.of();
        int backs = 0;
        for (int page = 0; page < 400; page++) {
            if (page > 0) look = matchingLook(true);
            List<Node> nodes = look.nodes();
            BufferedImage shot = look.shot();
            if (page == 0 && legend.isEmpty()) {
                readLegend(nodes, shot);
                saveLegendToCache();
            }
            // the tree's own order is the list's order (a dump taken while a slow app still draws can hold two cards'
            // places swapped, 2026-11-21: Log Off #960 under Idle #1207); read bottom up, it is reversed
            List<Node> cards = new ArrayList<>(byIdPattern(nodes, CARD.pattern()));
            Collections.reverse(cards);
            Map<String, Session> onPage = new LinkedHashMap<>();
            Map<String, Node> cardNodes = new LinkedHashMap<>();
            for (Node n : cards) {
                Session s = DowntimeSessions.parse(n.desc(), List.of());
                onPage.put(s.status() + "#" + s.id(), s);
                cardNodes.put(s.status() + "#" + s.id(), n);
            }
            if (TRACE) System.out.println("[DT-trace] page " + page + " (bottom up): " + onPage.values().stream().map(Session::label).toList());
            // a page must meet the one below it: one that does not came after two drags landed (one the busy app
            // seemed to drop was drawn later), and the cards between them are fetched by going back
            if (!previous.isEmpty() && !onPage.isEmpty() && Collections.disjoint(previous, onPage.keySet())) {
                if (++backs > 8) {
                    throw new IllegalStateException("Downtime Summary: the list jumped past cards above " + lastLabel(seen)
                            + " and 8 drags back did not find them; the screen shows " + onPage.values().stream().map(Session::label).toList());
                }
                dragUntilMoved(shot, (int) (h * 0.75), (int) (h * 0.50), "back to the cards above " + lastLabel(seen));
                continue;
            }
            backs = 0;
            for (Map.Entry<String, Session> e : onPage.entrySet()) {
                seen.putIfAbsent(e.getKey(), e.getValue());
                Node n = cardNodes.get(e.getKey());
                // the live card's first row is its coloured "Live" mark, not icons (2026-11-21: read as Product Approved,
                // Auth Image...); a session gets its changeover icon only once a later one follows it
                if (!crops.containsKey(e.getKey()) && wholeOnScreen(n, shot) && !e.getValue().live()) crops.put(e.getKey(), iconCrops(shot, n));
            }
            if (byId(nodes, CHART) != null) {
                stop = "the hour chart (the list's top)";
                break;
            }
            if (!onPage.isEmpty()) previous = onPage.keySet();
            // 600 px asked, 480-600 px moved: the list shows 897 px, so every card (up to 290 px) is once in full view
            dragUntilMoved(shot, (int) (h * 0.40), (int) (h * 0.775), "up past " + lastLabel(seen));
        }
        List<Session> out = new ArrayList<>();
        for (Map.Entry<String, Session> e : seen.entrySet()) {
            List<BufferedImage> c = crops.get(e.getKey());
            out.add(c == null ? e.getValue() : withIcons(e.getValue(), nameIcons(c)));
        }
        System.out.println("[App] Downtime Summary: " + out.size() + " session cards read from the foot up, stopped at " + stop
                + (legend.isEmpty() ? " (no legend read: icons not named)" : ""));
        return out;
    }

    /**
     * Flings the list up until it stops at its foot, reading nothing on the way, and returns the first look there (the
     * legend in view). A fling counts as stopped when two screenshots line up unshifted; the foot is where a fling no
     * longer moves the list. A busy app can let a fling go by: the foot is believed only with the legend in the tree.
     */
    private Look flingToFoot() {
        int h = (int) screenSize().getHeight();
        for (int round = 0; round < 3; round++) {
            flingUntilStill((int) (h * 0.85), (int) (h * 0.20));
            Look look = matchingLook(true);
            if (legendShown(look.nodes())) return look;
            if (TRACE) System.out.println("[DT-trace] the flings stopped without the legend in view; flinging again");
        }
        throw new IllegalStateException("Downtime Summary: the list did not reach its foot (the legend) in three rounds of flings. Cards on screen: " + shownCards());
    }

    /**
     * The list's top (the hour chart in view), reached with flings that read nothing on the way, and the look there.
     * A list already at its top is not moved. Before 2026-11-22 the way up was dragged a page at a time with a tree
     * read on each (3-5 s a page over adb): from the legend's foot back up a day's Stopped list took most of a 135 s
     * pick (user: "actions are delay").
     */
    private Look flingToTop() {
        int h = (int) screenSize().getHeight();
        Look look = matchingLook(true);
        for (int round = 0; round < 3; round++) {
            if (byId(look.nodes(), CHART) != null) return look;
            // from just under the pinned status tiles to the list's foot (the list shows 0.34h to 0.90h)
            flingUntilStill((int) (h * 0.38), (int) (h * 0.88));
            look = matchingLook(true);
        }
        if (byId(look.nodes(), CHART) != null) return look;
        throw new IllegalStateException("Downtime Summary: the list did not reach its top (the hour chart) in three rounds of flings. Cards on screen: " + shownCards());
    }

    /** Flings the list until two flings in a row leave it where it was (a busy app can let one go by). */
    private void flingUntilStill(int fromY, int toY) {
        int stillFlings = 0;
        for (int i = 0; i < 150 && stillFlings < 2; i++) {
            BufferedImage before = readScreen();
            fling(fromY, toY);
            BufferedImage[] last = {before};
            boolean moved = elementUtils.waitUntilTrue("the flung list to move", 3, () -> Math.abs(shift(before, last[0] = readScreen())) >= 40);
            if (moved) {
                stillFlings = 0;
                elementUtils.waitUntilTrue("the flung list to stop", 10, () -> {
                    BufferedImage now = readScreen();
                    boolean still = shift(last[0], now) == 0;
                    last[0] = now;
                    return still;
                });
            } else {
                stillFlings++;
            }
        }
    }

    /** A quick swipe that lifts while moving, so the list flings on. */
    private void fling(int fromY, int toY) {
        if (overAdb) {
            adb("shell", "input swipe " + DRAG_X + " " + fromY + " " + DRAG_X + " " + toY + " 120");
            return;
        }
        utilities.ActionTimeline.run("fling", DRAG_X + "," + fromY + "->" + toY, () -> {
            org.openqa.selenium.interactions.PointerInput finger = new org.openqa.selenium.interactions.PointerInput(
                    org.openqa.selenium.interactions.PointerInput.Kind.TOUCH, "finger");
            org.openqa.selenium.interactions.Sequence s = new org.openqa.selenium.interactions.Sequence(finger, 0);
            s.addAction(finger.createPointerMove(java.time.Duration.ZERO, org.openqa.selenium.interactions.PointerInput.Origin.viewport(), DRAG_X, fromY));
            s.addAction(finger.createPointerDown(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
            s.addAction(finger.createPointerMove(java.time.Duration.ofMillis(120), org.openqa.selenium.interactions.PointerInput.Origin.viewport(), DRAG_X, toY));
            s.addAction(finger.createPointerUp(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
            driver.perform(List.of(s));
        });
    }

    private static Session withIcons(Session s, List<String> icons) {
        return new Session(s.id(), s.status(), s.start(), s.end(), s.product(), s.duration(), s.reasonLabel(), s.reason(), s.setupType(), icons, s.marks());
    }

    private boolean fullyShown(Node card) {
        return card.top() > 0 && card.box().getHeight() > 100 && card.bottom() < screenSize().getHeight() - 140;
    }

    /**
     * The whole card is on the screen, its first row (the icons) included: grey gap just inside its node's top and
     * bottom, white block within. A node cut by the pinned tiles starts at the list's top with the card's white going
     * on above it (2026-11-21, read bottom up: icons were cut from a Setup card's red rows, "Unauthorized" five times).
     */
    private static boolean wholeOnScreen(Node card, BufferedImage shot) {
        return card.box().getHeight() > 100
                && !white(shot, card.top() + 1) && white(shot, card.top() + 12)
                && white(shot, card.bottom() - 30) && !white(shot, card.bottom() - 8);
    }

    private record Look(List<Node> nodes, BufferedImage shot) {
    }

    // ═══════════════════════════════════════════════════════
    //  READING OVER ADB (a long day's list)
    // ═══════════════════════════════════════════════════════

    // On a long finished day (no live card ticking) the app's accessibility tree goes stale within one Appium session
    // after a drag or two: the cards keep their places but are cut by the list's old edges, then vanish (2026-11-20,
    // yesterday's list; re-reads, 30 s waits, the settings ignoreUnimportantViews / enableMultiWindows /
    // simpleBoundsCalculation, a tile-row swipe and a card sheet opened and closed did not bring it back). A new
    // UiAutomation connection reads it right every time, and adb's uiautomator dump makes one per read - but not while
    // an Appium session holds the device (its dump comes back empty). So such a list is read over adb.
    protected boolean overAdb;
    private static final String DUMP = "/sdcard/apms-downtime.xml";

    protected void switchToAdb() {
        System.out.println("[App] Downtime Summary: the Appium tree no longer matches the screen - the list is read over adb");
        hooks.AppHooks.releaseSession();
        overAdb = true;
    }

    protected List<Node> readNodes() {
        if (!overAdb) return snapshot();
        return utilities.ActionTimeline.time("read-screen", "customer app tree over adb (uiautomator dump)", () -> {
            // the old file is removed first: a dump that fails must not hand back the one before it
            String xml = new String(adb("exec-out", "rm -f " + DUMP + "; uiautomator dump " + DUMP + " >/dev/null 2>&1; cat " + DUMP),
                    java.nio.charset.StandardCharsets.UTF_8);
            List<Node> app = new ArrayList<>();
            for (Node n : utilities.ScreenSnapshot.parse(xml)) {
                if (n.pkg().isEmpty() || n.pkg().equals(testBase.BaseClass.APP_PACKAGE)) app.add(n);
            }
            return app;
        });
    }

    protected BufferedImage readScreen() {
        if (!overAdb) return screen();
        return utilities.ActionTimeline.time("screenshot", "customer app screen over adb", () -> {
            try {
                BufferedImage img = javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(adb("exec-out", "screencap", "-p")));
                if (img == null) throw new IllegalStateException("adb screencap gave no image");
                return img;
            } catch (java.io.IOException e) {
                throw new java.io.UncheckedIOException("The adb screenshot could not be read", e);
            }
        });
    }

    /** A drag made of single touch events: four steps down the move, then a second touch at its end, then the lift. */
    protected void adbDrag(int fromY, int toY) {
        StringBuilder s = new StringBuilder("input motionevent DOWN " + DRAG_X + " " + fromY);
        for (int i = 1; i <= 4; i++) s.append("; input motionevent MOVE ").append(DRAG_X).append(' ').append(fromY + (toY - fromY) * i / 4);
        s.append("; input motionevent MOVE ").append(DRAG_X).append(' ').append(toY);
        s.append("; input motionevent UP ").append(DRAG_X).append(' ').append(toY);
        adb("shell", s.toString());
    }

    protected static byte[] adb(String... args) {
        List<String> cmd = new ArrayList<>(List.of(testBase.LocalSetup.adbCommand(), "-s", System.getProperty("udid", "emulator-5554")));
        cmd.addAll(List.of(args));
        try {
            Process p = new ProcessBuilder(cmd).redirectError(ProcessBuilder.Redirect.DISCARD).start();
            byte[] out = p.getInputStream().readAllBytes();
            if (!p.waitFor(60, java.util.concurrent.TimeUnit.SECONDS)) {
                p.destroyForcibly();
                throw new IllegalStateException("adb did not finish in 60 s: " + String.join(" ", args));
            }
            return out;
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException("adb could not be run: " + String.join(" ", args), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while adb ran: " + String.join(" ", args), e);
        }
    }

    private String shownCards() {
        return byIdPattern(readNodes(), CARD.pattern()).stream().map(n -> DowntimeSessions.parse(n.desc(), List.of()).label()).toList().toString();
    }

    /**
     * The tree with a screenshot that agrees with it. On a long day's list the app answers a tree read late: a read can
     * hold the cards from before the last drag, or no card at all (2026-11-20, yesterday's list: the same cards after
     * a 428 px drag, then four reads without a card). On the screen each card is a white block on the list's grey,
     * and a card node runs from 4 px above its block to the middle of the grey gap under it. A read counts when every
     * card edge that is not cut by the list's edges falls there; it is read again, up to 30 s, until it does.
     */
    private Look matchingLook(boolean adbAllowed) {
        Look[] last = {null};
        int[] reads = {0};
        java.util.function.BooleanSupplier read = () -> {
            List<Node> nodes = readNodes();
            last[0] = new Look(nodes, readScreen());
            reads[0]++;
            return treeMatchesScreen(nodes, last[0].shot());
        };
        // the Appium tree gets 5 s when adb may take over (a stale one does not come back), 30 s otherwise
        boolean ok = elementUtils.waitUntilTrue("the tree's session cards to match the screen", overAdb || !adbAllowed ? 30 : 5, read);
        if (!ok && !overAdb && adbAllowed) {
            switchToAdb();
            reads[0] = 0;
            ok = elementUtils.waitUntilTrue("the session cards read over adb to match the screen", 30, read);
        }
        if (TRACE && reads[0] > 1) System.out.println("[DT-trace] the tree matched the screen on read " + reads[0]);
        if (!ok) {
            throw new IllegalStateException("Downtime Summary: for 30 s (" + reads[0] + " reads" + (overAdb ? ", over adb" : "") + ") the session cards in the tree"
                    + " did not match the cards on the screen; the last read: " + byIdPattern(last[0].nodes(), CARD.pattern()).stream()
                    .map(n -> DowntimeSessions.parse(n.desc(), List.of()).label() + " " + n.top() + "-" + n.bottom()).toList());
        }
        return last[0];
    }

    private static boolean treeMatchesScreen(List<Node> nodes, BufferedImage shot) {
        List<Node> cards = new ArrayList<>(byIdPattern(nodes, CARD.pattern()));
        // the tree's order and the cards' places must agree: a dump taken while the list still moves can mix frames
        for (int i = 1; i < cards.size(); i++) if (cards.get(i).top() < cards.get(i - 1).top()) return false;
        // every card block the screen shows must be a card in the tree (2026-11-21: at the list's foot the tree held
        // Waiting #1077 but not Log Off #949 under it)
        if (!everyWhiteBlockIsACard(nodes, cards, shot)) return false;
        boolean anchored = byId(nodes, CHART) != null || legendShown(nodes);
        // a list of one card, or none, is only believed with its top (the hour chart) or its foot (the legend) in view
        if (cards.size() < 2) return anchored;
        // an edge is checked only where the card shows enough of itself: a card cut to a few pixels by the list's top
        // has no white 30 px above its bottom (2026-11-20: Idle #1187 at 545-550)
        for (int i = 0; i < cards.size(); i++) {
            Node c = cards.get(i);
            int shown = c.bottom() - c.top();
            if (i > 0 && shown >= 24 && !white(shot, c.top() + 12)) return false;
            if (i < cards.size() - 1 && shown >= 40 && (!white(shot, c.bottom() - 30) || white(shot, c.bottom() - 8))) return false;
        }
        return true;
    }

    /**
     * Each white block (50 px or taller) at x = 30 between the status tiles and the bottom tabs is covered by a card
     * node, or holds some other named node (the hour chart, the legend); a block with nothing in the tree is a card the
     * tree has missed.
     */
    private static boolean everyWhiteBlockIsACard(List<Node> nodes, List<Node> cards, BufferedImage shot) {
        int from = 0, to = shot.getHeight() - 150;
        for (Node n : byIdPattern(nodes, TILE)) from = Math.max(from, n.bottom());
        for (Node n : nodes) if (n.id().startsWith("machinesDashboard_") && n.id().endsWith("Tab")) to = Math.min(to, n.top());
        int start = -1;
        for (int y = from + 1; y <= to; y++) {
            boolean w = y < to && white(shot, y);
            if (w && start < 0) start = y;
            if (!w && start >= 0) {
                // only inside the list's grey frame (x = 12 grey, 249): above the list, at its top, the page's own white
                // background shows between the status tiles and the frame
                if (y - start >= 50 && !whiteAt(shot, 12, (start + y) / 2)) {
                    int a = start, b = y;
                    // overlapping a card node by more than 10 px: a card cut by the pinned tiles shows white from the
                    // tiles' foot (506) while its node starts at the list's top (546)
                    boolean covered = cards.stream().anyMatch(c -> Math.min(b, c.bottom()) - Math.max(a, c.top()) > 10);
                    boolean other = nodes.stream().anyMatch(n -> !CARD.matcher(n.id()).matches()
                            && (!n.desc().isBlank() || n.id().equals(CHART)) && n.midY() >= a && n.midY() <= b);
                    if (!covered && !other) return false;
                }
                start = -1;
            }
        }
        return true;
    }

    /** The card's left padding, 30 px from the screen's left edge: white on a card, grey (249) between cards. */
    private static boolean white(BufferedImage shot, int y) {
        return whiteAt(shot, 30, y);
    }

    protected static boolean whiteAt(BufferedImage shot, int x, int y) {
        if (y < 0 || y >= shot.getHeight()) return false;
        int rgb = shot.getRGB(x, y);
        return (rgb >> 16 & 0xff) > 252 && (rgb >> 8 & 0xff) > 252 && (rgb & 0xff) > 252;
    }

    private static String lastLabel(Map<String, Session> seen) {
        return seen.isEmpty() ? "the top" : seen.values().stream().reduce((a, b) -> b).get().label();
    }

    /**
     * One drag of the list, made again while the screen shows it did not move. A tree read of a long day's list costs
     * the app up to 5 s, and a drag that comes in meanwhile is dropped (2026-11-20, yesterday's list: 6 drags in a row).
     * Movement is judged on screenshots (cheap, no tree): the list counts as moved when its region lines up shifted by
     * 40 px or more, and the tree is read again only once two screenshots line up unshifted (the list stands still).
     * Fails when 60 s of drags have not moved it.
     */
    protected void dragUntilMoved(BufferedImage before, int fromY, int toY, String where) {
        long until = System.currentTimeMillis() + 60_000;
        for (int tries = 1; ; tries++) {
            if (overAdb) adbDrag(fromY, toY);
            else restingDrag(fromY, toY);
            BufferedImage[] last = {before};
            // a drag that comes in while the app is busy is drawn up to ~10 s later, or never: dragging again sooner
            // moves the list twice
            if (elementUtils.waitUntilTrue("the list to move " + where, 10, () -> Math.abs(shift(before, last[0] = readScreen())) >= 40)) {
                if (TRACE) System.out.println("[DT-trace] drag " + fromY + "->" + toY + " moved the list " + shift(before, last[0]) + " px (try " + tries + ")");
                elementUtils.waitUntilTrue("the list to stand still", 6, () -> {
                    BufferedImage now = readScreen();
                    boolean still = shift(last[0], now) == 0;
                    last[0] = now;
                    return still;
                });
                return;
            }
            if (System.currentTimeMillis() > until) {
                throw new IllegalStateException("Downtime Summary: the list did not move " + where + " in 60 s (" + tries + " drags). Cards on screen: " + shownCards());
            }
        }
    }

    /**
     * A drag that rests 500 ms before the finger lifts, so the list stops under the finger. The shared drag lifts 60 ms
     * after its move, and on a long day's list the fling that follows runs on for seconds and overshoots whole pages
     * (2026-11-20: from 22:06 to 21:47 in one drag).
     */
    private void restingDrag(int fromY, int toY) {
        utilities.ActionTimeline.run("drag", DRAG_X + "," + fromY + "->" + toY + " (resting)", () -> {
            org.openqa.selenium.interactions.PointerInput finger = new org.openqa.selenium.interactions.PointerInput(
                    org.openqa.selenium.interactions.PointerInput.Kind.TOUCH, "finger");
            org.openqa.selenium.interactions.Sequence drag = new org.openqa.selenium.interactions.Sequence(finger, 0);
            drag.addAction(finger.createPointerMove(java.time.Duration.ZERO, org.openqa.selenium.interactions.PointerInput.Origin.viewport(), DRAG_X, fromY));
            drag.addAction(finger.createPointerDown(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
            drag.addAction(finger.createPointerMove(java.time.Duration.ofMillis(400), org.openqa.selenium.interactions.PointerInput.Origin.viewport(), DRAG_X, toY));
            drag.addAction(new org.openqa.selenium.interactions.Pause(finger, java.time.Duration.ofMillis(500)));
            drag.addAction(finger.createPointerUp(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
            driver.perform(List.of(drag));
        });
    }

    /**
     * How far the list's region (35% to 88% of the screen's height) moved from one screenshot to the next: positive
     * when its content went up, negative when it came down, 0 when it lines up unshifted. A ticking live card changes a
     * few pixels, not the line-up.
     */
    protected static int shift(BufferedImage a, BufferedImage b) {
        // span a multiple of the step, so that 0 is one of the shifts tried
        int top = (int) (a.getHeight() * 0.35), bottom = (int) (a.getHeight() * 0.88), span = (int) ((bottom - top) * 0.65) / 4 * 4;
        int best = 0;
        double bestScore = Double.MAX_VALUE;
        for (int d = -span; d <= span; d += 4) {
            long diff = 0;
            int n = 0;
            for (int y = Math.max(top, top - d); y < Math.min(bottom, bottom - d); y += 9) {
                for (int x = 20; x < a.getWidth() - 20; x += 23) {
                    diff += Math.abs(grey(a.getRGB(x, y + d)) - grey(b.getRGB(x, y)));
                    n++;
                }
            }
            double score = n == 0 ? Double.MAX_VALUE : (double) diff / n;
            if (score < bestScore - 0.01 || (Math.abs(score - bestScore) <= 0.01 && Math.abs(d) < Math.abs(best))) {
                bestScore = score;
                best = d;
            }
        }
        return best;
    }

    private static int grey(int rgb) {
        return ((rgb >> 16 & 0xff) + (rgb >> 8 & 0xff) + (rgb & 0xff)) / 3;
    }

    private static boolean legendShown(List<Node> nodes) {
        for (Node n : nodes) if (n.desc().contains("Auth Audio")) return true;
        return false;
    }

    /** Opens the card of the session (status and id) by scrolling the list to it and tapping it. */
    /**
     * Opens the session's sheet: the list read from its top down, on looks checked against the screen (the Appium tree
     * of the list goes stale after drags, 2026-11-21: a tap on a stale node opened nothing), the card tapped once it is
     * whole on the screen. A list read over adb is tapped over adb, and a new Appium session is attached with the sheet
     * open: the step classes build their page objects again on it.
     */
    public void openDetails(Session s) {
        int[] at;
        try {
            at = locateWholeCard(s);
        } finally {
            if (overAdb) {
                // a new Appium session closes a sheet that is open (2026-11-21): it is attached before the tap
                overAdb = false;
                hooks.AppHooks.reopenSession();
            }
        }
        DowntimeSummaryPage on = isOn(hooks.AppHooks.getDriver()) ? this : new DowntimeSummaryPage(hooks.AppHooks.getDriver());
        on.tapUntilSheet(at[0], at[1], s);
    }

    /**
     * Taps the session's card twice, a few seconds apart (a busy app lets a single tap go by), and tells whether a sheet
     * came up - closing it if it did.
     */
    public boolean opensSheetOnTap(Session s) {
        int[] at;
        try {
            at = locateWholeCard(s);
        } finally {
            if (overAdb) {
                overAdb = false;
                hooks.AppHooks.reopenSession();
            }
        }
        DowntimeSummaryPage on = isOn(hooks.AppHooks.getDriver()) ? this : new DowntimeSummaryPage(hooks.AppHooks.getDriver());
        for (int attempt = 1; attempt <= 2; attempt++) {
            on.tapAtRealistic(at[0], at[1]);
            if (on.elementUtils.waitUntilTrue("a sheet for " + s.label(), 4, () -> dimmed(on.screen()))) {
                on.closeDetails();
                return true;
            }
        }
        return false;
    }

    /** Where to tap the session's card: the list read from its top down on checked looks, until the card is whole. */
    /** A card found on the list, with its icons, and where to tap it. */
    public record Found(Session session, int x, int y) {
    }

    /**
     * The first card from the list's top (the newest) that the test accepts, read with its icons, and the list left
     * on it - only as far down as needed, not the whole day (user, 2026-11-22: "why its taking this much time": three
     * whole reads of one day took 473 s of a 614 s scenario). Each card is judged once it is in full view; the live
     * card (no icons yet) is judged without them. null when the list ends without one. A read over adb attaches a new
     * Appium session at the end.
     */
    public Found findFromTop(java.util.function.Predicate<Session> wanted) {
        try {
            // the icons are named after the legend at the list's foot: saved per app build (target/downtime-legend) and
            // read from there; else flung down to once, then flung back up. A list that went over adb on the way stays
            // over adb until the search ends (one new Appium session, not two)
            loadLegendFromCache();
            if (legend.isEmpty()) {
                Look foot = flingToFoot();
                readLegend(foot.nodes(), foot.shot());
                if (legend.isEmpty()) throw new IllegalStateException("Downtime Summary: no icon legend at the list's foot. On screen: " + shownCards());
                saveLegendToCache();
            }
            return searchDown(wanted, 200);
        } finally {
            if (overAdb) {
                overAdb = false;
                hooks.AppHooks.reopenSession();
            }
        }
    }

    /**
     * The first card the test accepts among those in full view on the list's first pages (the list at its top, then
     * dragged a page at a time), null when none is. No legend is read for it (user, 2026-11-22: "any Unauthorized
     * Stopped session will do, why search even a minute"): icons are named only when a legend is known, an unnamed one
     * still counts as an icon.
     */
    public Found findNearTop(java.util.function.Predicate<Session> wanted, int pages) {
        try {
            loadLegendFromCache();
            return searchDown(wanted, pages);
        } finally {
            if (overAdb) {
                overAdb = false;
                hooks.AppHooks.reopenSession();
            }
        }
    }

    private Found searchDown(java.util.function.Predicate<Session> wanted, int pages) {
        int h = (int) screenSize().getHeight();
        Look look = flingToTop();
        java.util.Set<String> judged = new java.util.HashSet<>();
        for (int page = 0; page < pages; page++) {
            if (page > 0) look = matchingLook(true);
            for (Node n : byIdPattern(look.nodes(), CARD.pattern())) {
                Session s = DowntimeSessions.parse(n.desc(), List.of());
                if (!wholeOnScreen(n, look.shot()) || !judged.add(s.status() + "#" + s.id())) continue;
                if (!s.live()) s = withIcons(s, nameIcons(iconCrops(look.shot(), n)));
                if (wanted.test(s)) return new Found(s, n.midX(), n.top() + Math.min(60, n.box().getHeight() / 2));
            }
            if (legendShown(look.nodes()) || page == pages - 1) return null;
            dragUntilMoved(look.shot(), (int) (h * 0.82), (int) (h * 0.445), "down the list");
        }
        return null;
    }

    // ── the legend saved per app build and screen size, so later runs need not fling to the list's foot for it ──

    private static boolean legendCacheTried;

    private java.nio.file.Path legendCacheDir() {
        String line = new String(adb("shell", "dumpsys package " + testBase.BaseClass.APP_PACKAGE + " | grep -m 1 versionName"),
                java.nio.charset.StandardCharsets.UTF_8).trim();
        String version = line.replace("versionName=", "").trim();
        if (version.isEmpty()) return null;
        org.openqa.selenium.Dimension d = screenSize();
        return java.nio.file.Paths.get("target", "downtime-legend", (version + "_" + d.getWidth() + "x" + d.getHeight()).replaceAll("[^A-Za-z0-9._-]", "_"));
    }

    private void loadLegendFromCache() {
        if (!legend.isEmpty() || legendCacheTried) return;
        legendCacheTried = true;
        java.nio.file.Path dir = legendCacheDir();
        if (dir == null || !java.nio.file.Files.isDirectory(dir)) return;
        try (java.util.stream.Stream<java.nio.file.Path> files = java.nio.file.Files.list(dir)) {
            for (java.nio.file.Path f : files.sorted().toList()) {
                String file = f.getFileName().toString();
                if (!file.endsWith(".png") || file.length() < 8) continue;
                BufferedImage icon = javax.imageio.ImageIO.read(f.toFile());
                if (icon == null) throw new java.io.IOException("not an image: " + f);
                legend.put(java.net.URLDecoder.decode(file.substring(3, file.length() - 4), java.nio.charset.StandardCharsets.UTF_8), icon);
            }
        } catch (java.io.IOException e) {
            legend.clear();
            System.out.println("[App] Downtime Summary: the saved icon legend in " + dir + " could not be read (" + e.getMessage() + "); it is read from the app");
            return;
        }
        if (!legend.isEmpty()) System.out.println("[App] Downtime Summary: icon legend read from " + dir + " " + legend.keySet());
    }

    private void saveLegendToCache() {
        java.nio.file.Path dir = legendCacheDir();
        if (dir == null || legend.isEmpty()) return;
        try {
            java.nio.file.Files.createDirectories(dir);
            int i = 0;
            for (Map.Entry<String, BufferedImage> e : legend.entrySet()) {
                String file = String.format("%02d-%s.png", i++, java.net.URLEncoder.encode(e.getKey(), java.nio.charset.StandardCharsets.UTF_8));
                javax.imageio.ImageIO.write(e.getValue(), "png", dir.resolve(file).toFile());
            }
        } catch (java.io.IOException e) {
            System.out.println("[App] Downtime Summary: the icon legend could not be saved to " + dir + ": " + e.getMessage());
        }
    }

    /** Opens the sheet of a card findFromTop() left on the screen. */
    public void openFound(Found f) {
        DowntimeSummaryPage on = isOn(hooks.AppHooks.getDriver()) ? this : new DowntimeSummaryPage(hooks.AppHooks.getDriver());
        on.tapUntilSheet(f.x(), f.y(), f.session());
    }

    private int[] locateWholeCard(Session s) {
        int h = (int) screenSize().getHeight();
        Look look = flingToTop();
        for (int page = 0; page < 200; page++) {
            if (page > 0) look = matchingLook(true);
            for (Node n : byIdPattern(look.nodes(), CARD.pattern())) {
                Session shown = DowntimeSessions.parse(n.desc(), List.of());
                if (!shown.key().equals(s.key()) && !(shown.status() + "@" + shown.start()).equals(s.key())) continue;
                if (wholeOnScreen(n, look.shot())) return new int[] {n.midX(), n.top() + Math.min(60, n.box().getHeight() / 2)};
            }
            if (legendShown(look.nodes())) break;
            dragUntilMoved(look.shot(), (int) (h * 0.82), (int) (h * 0.445), "down to " + s.label());
        }
        throw new NoSuchElementException("Downtime Summary: no card for " + s.label() + " from the list's top to its foot");
    }

    /**
     * Taps the card until its sheet shows: a tap the busy app lets go by (2026-11-21, Log Off #966) is made again, and
     * the sheet is seen first as the screen dimming behind it, so a second tap never lands on an open sheet.
     */
    private void tapUntilSheet(int x, int y, Session s) {
        tapUntilSheet(x, y, s.label());
    }

    protected void tapUntilSheet(int x, int y, String what) {
        boolean open = false;
        for (int attempt = 1; attempt <= 3 && !open; attempt++) {
            tapAtRealistic(x, y);
            open = elementUtils.waitUntilTrue("the screen to dim behind the sheet of " + what, 6, () -> dimmed(screen()));
        }
        if (!open) throw new IllegalStateException("Downtime: the sheet of " + what + " did not open after 3 taps on its card");
        // the sheet is read by details(): from the Appium tree, or over adb when that tree has not caught up with it
    }

    /**
     * The open sheet's nodes: the Appium tree when it holds the sheet within 5 s, else a dump over adb (2026-11-21: the
     * sheet on the screen, the tree without it) with a new Appium session attached afterwards, the sheet left open.
     */
    protected List<Node> sheetNodes() {
        List<Node>[] seen = new List[] {List.of()};
        // the sheet counts once its content is in the tree too: its id can come before its texts (2026-11-21: "#",
        // "Start :" and the rest read empty)
        if (elementUtils.waitUntilTrue("the session's sheet in the tree", 5, () -> sheetWithContent(seen[0] = snapshot()))) return seen[0];
        if (!dimmed(screen())) throw new NoSuchElementException("Downtime Summary: no session sheet open (the screen is not dimmed behind one)");
        switchToAdb();
        try {
            if (!elementUtils.waitUntilTrue("the session's sheet over adb", 20, () -> sheetWithContent(seen[0] = readNodes()))) {
                throw new NoSuchElementException("Downtime Summary: the screen is dimmed but no session sheet is in the tree, over adb either");
            }
            return seen[0];
        } finally {
            overAdb = false;
            hooks.AppHooks.reopenSession();
        }
    }

    /**
     * A sheet's scrim greys the screen behind it. Read on the page's empty white margins beside "Selected Range" (x = 5
     * and x = 705; the middle of that row is the range's own dark text, 2026-11-21).
     */
    protected static boolean dimmed(BufferedImage shot) {
        int y = (int) (shot.getHeight() * 0.19);
        int sum = 0;
        for (int[] p : new int[][] {{5, y}, {705, y}, {705, y - 40}}) {
            int rgb = shot.getRGB(p[0], p[1]);
            sum += ((rgb >> 16 & 0xff) + (rgb >> 8 & 0xff) + (rgb & 0xff)) / 3;
        }
        return sum / 3 < 200;
    }

    // ═══════════════════════════════════════════════════════
    //  THE SESSION SHEET
    // ═══════════════════════════════════════════════════════

    /**
     * The sheet of one session: its status (the sheet's own name), "#" and the id, "Start : " and "19 Nov 26 18:06",
     * "End : " and the end, one block "team\noperator\nshift\nproduct\njob sheet\n<duration>\nDuration", the approver
     * and its role ("First Piece Approver", "Setup Approver", "Quality Approver") with "Date & Time", and on a stop
     * its reasons ("Band feed" over "Tentative Reason"), and "Unauthorized".
     */
    public record Details(String status, String id, String start, String end, List<String> block, Map<String, String> approvers,
                          Map<String, String> reasons, boolean unauthorized, List<String> texts) {

        /** The duration in the block: the line before "Duration". */
        public String duration() {
            int i = block.indexOf("Duration");
            return i > 0 ? block.get(i - 1) : "";
        }
    }

    public Details details() {
        List<Node> nodes = sheetNodes();
        Node sheet = byId(nodes, SHEET);
        if (sheet == null) sheet = byId(nodes, "m2DowntimeDetailSheet_sheet");
        if (sheet == null) throw new NoSuchElementException("Downtime Summary: no session sheet open");
        List<Node> inside = new ArrayList<>();
        for (Node n : nodes) {
            if (n == sheet || n.desc().isBlank() || n.top() < sheet.top() || n.desc().equals("Scrim")) continue;
            inside.add(n);
        }
        inside.sort((a, b) -> a.top() != b.top() ? Integer.compare(a.top(), b.top()) : Integer.compare(a.left(), b.left()));
        List<String> texts = new ArrayList<>();
        for (Node n : inside) texts.add(n.desc().trim());
        String id = after(texts, "#"), start = after(texts, "Start :"), end = after(texts, "End :");
        List<String> block = List.of();
        for (String t : texts) {
            if (t.endsWith("\nDuration") || t.endsWith("Duration") && t.contains("\n")) {
                block = List.of(t.split("\n")).stream().map(String::trim).toList();
            }
        }
        Map<String, String> approvers = new LinkedHashMap<>(), reasons = new LinkedHashMap<>();
        boolean unauthorized = false;
        for (int i = 0; i < texts.size(); i++) {
            String t = texts.get(i);
            if (t.endsWith("Approver") && i > 0) approvers.put(t, texts.get(i - 1));
            if (t.endsWith("Reason") && !t.startsWith("+") && i > 0 && !t.equals("Authorized Reason")) reasons.put(t.replace(" Reason", ""), texts.get(i - 1));
            if (t.contains("Unauthorized")) unauthorized = true;
        }
        return new Details(sheet.desc().trim(), id, start, end, block, approvers, reasons, unauthorized, texts);
    }

    private static String after(List<String> texts, String label) {
        for (int i = 0; i + 1 < texts.size(); i++) if (texts.get(i).replace(" ", "").equals(label.replace(" ", ""))) return texts.get(i + 1);
        return "";
    }

    /**
     * Closes the sheet with a tap on its scrim (the dimmed screen above it; the Scrim node when the tree has it), and
     * waits for the screen to brighten again - judged on the screen, as the tree can lag the sheet.
     */
    public void closeDetails() {
        if (!dimmed(screen())) throw new IllegalStateException("Downtime Summary: no session sheet to close (the screen is not dimmed)");
        int h = screenSize().getHeight();
        // the scrim under the app bar (a tall sheet - Waiting's - covers the screen's middle, 2026-11-21)
        tapAtRealistic(360, (int) (h * 0.12));
        if (elementUtils.waitUntilTrue("the session's sheet to close", 5, () -> !dimmed(screen()))) return;
        // else its handle dragged down: the sheet's top is the first row from the top that is not dimmed
        int top = sheetTop(screen());
        pointerDrag(360, top + 25, h - 10);
        if (!elementUtils.waitUntilTrue("the session's sheet to close", 6, () -> !dimmed(screen()))) {
            throw new IllegalStateException("Downtime Summary: the session sheet stayed open after a tap on its scrim and a drag of its handle");
        }
    }

    /**
     * A Stopped session's sheet as its authorization shows it (Summary or Details): the chip beside its number
     * ("Unauthorized", "Closed" once authorized), the authorized reason and who authorized it ("Band feed | Authorized
     * Reason | 01:25 | 22 Nov 26", "Anil Kumar M | Authorized By | ..."), the comment, and what it still offers.
     */
    public record SheetState(String id, String chip, String authorizedReason, String authorizedBy, String comment,
                             boolean offersEdit, boolean offersAuthorize, int images, int voices, List<String> texts) {
    }

    /**
     * Every node of the open sheet: its content dragged up until it no longer moves, so the rows and buttons below the
     * fold are read too (2026-11-22: "+ Authorize Reason" under a Quality Approver row was off the screen), merged in
     * the order they came.
     */
    protected List<Node> wholeSheetNodes() {
        List<Node> all = new ArrayList<>(sheetNodes());
        // sheetNodes() may have read over adb and attached a new Appium session: the drags go through that one
        DowntimeSummaryPage on = isOn(hooks.AppHooks.getDriver()) ? this : new DowntimeSummaryPage(hooks.AppHooks.getDriver());
        int h = (int) on.screenSize().getHeight();
        // a sheet an earlier read left scrolled down (2026-11-22: #473's photo made its sheet long, and the next read
        // found no "#<number>") is dragged back to its head first; the drags stop once the head shows, so the sheet
        // itself is never pulled down
        for (int i = 0; i < 6 && !hasHead(all); i++) {
            String before = on.position(on.snapshot());
            on.pointerDrag(360, (int) (h * 0.55), (int) (h * 0.80));
            List<Node> now = on.lookAfterDrag(before);
            if (!dimmed(on.screen())) throw new IllegalStateException("Stop sheet: dragging its content back to its head closed it");
            if (position(now).equals(before)) break;
            all = new ArrayList<>(now);
        }
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (Node n : all) seen.add(n.id() + "|" + n.desc());
        for (int i = 0; i < 6; i++) {
            String before = on.position(on.snapshot());
            on.pointerDrag(360, (int) (h * 0.80), (int) (h * 0.55));
            List<Node> now = on.lookAfterDrag(before);
            if (position(now).equals(before)) break;
            int had = all.size();
            for (Node n : now) if (seen.add(n.id() + "|" + n.desc())) all.add(n);
            // the content's foot reached: the drag only moved what was already read
            if (all.size() == had) break;
        }
        return all;
    }

    /** The sheet's head is in view: "#" and the session's number side by side. */
    private static boolean hasHead(List<Node> nodes) {
        for (int i = 0; i + 1 < nodes.size(); i++) {
            if (nodes.get(i).desc().trim().equals("#") && nodes.get(i + 1).desc().trim().matches("\\d+")) return true;
        }
        return false;
    }

    public SheetState sheetState() {
        List<Node> nodes = wholeSheetNodes();
        String id = "", chip = "", reason = "", by = "", comment = "";
        boolean edit = false, authorize = false;
        List<String> texts = new ArrayList<>();
        // a saved image is a tile "showImageList_imageTile_<i>", a saved clip a play button "showAudioList_playBtn_<uuid>"
        // (2026-11-22); the nodes come from several looks down the sheet, so they are counted by id
        java.util.Set<String> images = new java.util.HashSet<>(), voices = new java.util.HashSet<>();
        for (int i = 0; i < nodes.size(); i++) {
            Node n = nodes.get(i);
            String d = n.desc().trim();
            if (!d.isEmpty()) texts.add(d.replace("\n", " | "));
            if (d.equals("Unauthorized") || d.equals("Closed")) chip = d;
            String[] l = d.split("\n");
            if (l.length >= 2 && l[1].trim().equals("Authorized Reason")) reason = l[0].trim();
            if (l.length >= 2 && l[1].trim().equals("Authorized By")) by = l[0].trim();
            if (d.matches("\\d+") && i > 0 && nodes.get(i - 1).desc().trim().equals("#")) id = d;
            if (n.id().endsWith("_commentField")) comment = n.text().trim();
            if (n.id().endsWith("_editBottomNavBtn")) edit = true;
            if (n.id().endsWith("_authorizeReasonBtn")) authorize = true;
            if (n.id().startsWith("showImageList_imageTile_")) images.add(n.id());
            if (n.id().startsWith("showAudioList_playBtn_")) voices.add(n.id());
        }
        return new SheetState(id, chip, reason, by, comment, edit, authorize, images.size(), voices.size(), texts);
    }

    /** The Summary's session sheet and the Details' event sheet: the same content under two ids. */
    private static final List<String> SHEETS = List.of(SHEET, "m2DowntimeDetailSheet_sheet");

    /**
     * The sheet's id and its content: "Start :" at its top, or - once its content is scrolled (a Closed stop's sheet is
     * longer than the screen, 2026-11-22) - the labels further down.
     */
    private static boolean sheetWithContent(List<Node> nodes) {
        if (SHEETS.stream().noneMatch(id -> byId(nodes, id) != null)) return false;
        for (Node n : nodes) {
            String d = n.desc();
            if (d.replace(" ", "").equals("Start:") || d.contains("Duration") || d.contains("Approver") || d.endsWith("Reason")
                    || d.contains("Reason\n") || d.contains("Authorized By")) return true;
        }
        return false;
    }

    /** The open sheet's top edge: at x = 5 the scrim is grey and the sheet light. */
    private static int sheetTop(BufferedImage shot) {
        for (int y = (int) (shot.getHeight() * 0.15); y < shot.getHeight() - 100; y++) {
            int rgb = shot.getRGB(5, y);
            if (((rgb >> 16 & 0xff) + (rgb >> 8 & 0xff) + (rgb & 0xff)) / 3 > 200) return y;
        }
        throw new IllegalStateException("Downtime Summary: no sheet edge found on the dimmed screen");
    }

    private void closeDetailsIfOpen() {
        if (dimmed(screen())) closeDetails();
    }

    // ═══════════════════════════════════════════════════════
    //  ICONS (drawn, not named): matched against the legend
    // ═══════════════════════════════════════════════════════

    // the app's legend, the same on every page object (one is built again after a read over adb)
    private static final Map<String, BufferedImage> legend = new LinkedHashMap<>();

    /** The legend's icons, cut from its rows once (each row: the icon, then "- <name>"). */
    public Map<String, BufferedImage> legendIcons() {
        loadLegendFromCache();
        if (legend.isEmpty()) allSessions();
        return legend;
    }

    /** A legend row is three things side by side: the icon (drawn, no node), a "- " node and the name's node. */
    private void readLegend(List<Node> nodes, BufferedImage shot) {
        for (Node dash : nodes) {
            if (!dash.desc().trim().equals("-")) continue;
            Node name = null;
            for (Node n : nodes) {
                if (n != dash && Math.abs(n.top() - dash.top()) <= 6 && Math.abs(n.left() - dash.right()) <= 6 && !n.desc().isBlank()) name = n;
            }
            if (name == null) continue;
            int size = dash.box().getHeight() + 8;
            int x = Math.max(0, dash.left() - size - 6), y = Math.max(0, dash.top() - 4);
            legend.put(name.desc().replace("\n", " ").trim(), shot.getSubimage(x, y, Math.min(size, shot.getWidth() - x), Math.min(size, shot.getHeight() - y)));
        }
    }

    /** The coloured shapes on a card's first row, right of its grey "#<id>", left to right. */
    private static List<BufferedImage> iconCrops(BufferedImage shot, Node card) {
        int top = card.top() + 12, bottom = Math.min(card.top() + 70, card.bottom());
        int from = card.left() + 20, to = card.left() + card.box().getWidth() / 2;
        List<BufferedImage> out = new ArrayList<>();
        int start = -1;
        for (int x = from; x < to; x++) {
            boolean coloured = false;
            for (int y = top; y < bottom && !coloured; y++) coloured = saturated(shot.getRGB(x, y));
            if (coloured && start < 0) start = x;
            if (!coloured && start >= 0) {
                if (x - start > 6) out.add(shot.getSubimage(start, top, x - start, bottom - top));
                start = -1;
            }
        }
        return out;
    }

    /** A red shape is the "Unauthorized" mark; any other is named by the legend icon it looks most like. */
    private List<String> nameIcons(List<BufferedImage> crops) {
        List<String> out = new ArrayList<>();
        for (BufferedImage icon : crops) {
            if (mostlyRed(icon)) {
                out.add("Unauthorized");
                continue;
            }
            String best = null;
            double bestScore = Double.MAX_VALUE;
            for (Map.Entry<String, BufferedImage> e : legend.entrySet()) {
                double score = difference(icon, e.getValue());
                if (score < bestScore) {
                    bestScore = score;
                    best = e.getKey();
                }
            }
            // with no legend read an icon is still counted, unnamed: a card with it is never taken for one with nothing on it
            out.add(best != null ? best : "an icon (no legend read)");
        }
        return out;
    }

    private static boolean saturated(int rgb) {
        int r = rgb >> 16 & 0xff, g = rgb >> 8 & 0xff, b = rgb & 0xff;
        int max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
        return max > 60 && max - min > 60;
    }

    private static boolean mostlyRed(BufferedImage icon) {
        int red = 0, coloured = 0;
        for (int x = 0; x < icon.getWidth(); x++) {
            for (int y = 0; y < icon.getHeight(); y++) {
                int rgb = icon.getRGB(x, y);
                if (!saturated(rgb)) continue;
                coloured++;
                int r = rgb >> 16 & 0xff, g = rgb >> 8 & 0xff, b = rgb & 0xff;
                if (r > 150 && g < 100 && b < 100) red++;
            }
        }
        return coloured > 0 && red * 2 > coloured;
    }

    /** Mean colour difference of the two pictures' coloured pixels, both scaled to 24x24. */
    private static double difference(BufferedImage a, BufferedImage b) {
        BufferedImage sa = scaled(cropToInk(a)), sb = scaled(cropToInk(b));
        double sum = 0;
        for (int x = 0; x < 24; x++) {
            for (int y = 0; y < 24; y++) {
                int p = sa.getRGB(x, y), q = sb.getRGB(x, y);
                sum += Math.abs((p >> 16 & 0xff) - (q >> 16 & 0xff)) + Math.abs((p >> 8 & 0xff) - (q >> 8 & 0xff)) + Math.abs((p & 0xff) - (q & 0xff));
            }
        }
        return sum / (24 * 24);
    }

    private static BufferedImage cropToInk(BufferedImage img) {
        int x0 = img.getWidth(), y0 = img.getHeight(), x1 = -1, y1 = -1;
        for (int x = 0; x < img.getWidth(); x++) {
            for (int y = 0; y < img.getHeight(); y++) {
                if (!saturated(img.getRGB(x, y))) continue;
                x0 = Math.min(x0, x); y0 = Math.min(y0, y); x1 = Math.max(x1, x); y1 = Math.max(y1, y);
            }
        }
        if (x1 < x0) return img;
        return img.getSubimage(x0, y0, x1 - x0 + 1, y1 - y0 + 1);
    }

    private static BufferedImage scaled(BufferedImage img) {
        BufferedImage out = new BufferedImage(24, 24, BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g = out.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(img, 0, 0, 24, 24, null);
        g.dispose();
        return out;
    }
}
