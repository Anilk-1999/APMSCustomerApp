package pageObject.insights.reports;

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
import utilities.ScreenSnapshot.Node;

/**
 * A report popup's range and its "Date, Sort, Filter &amp; Column" sheet: the preset chips, the Custom calendar (a day
 * is "24, Tuesday, November 24, 2026"; the picked range shows over it as "22/11/2026 to 23/11/2026", in App Usage and
 * MIS as "23 Aug 26 to 20 Nov 26"; the first tap sets the start, the next the end, a tap after a whole range starts a new
 * one; days after today are greyed and not in the tree), the Sort tab (a column with Asc / Desc - the choice is drawn,
 * not in the tree), the Filter tab (a list per drawer item, "Name (count)" rows), the Column tab (a ticked row per
 * column of the file), Clear All and Apply.
 */
public class ReportPopupPage extends ReportsPage {

    private static final Pattern DAY = Pattern.compile("(\\d{1,2}), (\\w+), (\\w+) (\\d{1,2}), (\\d{4})");
    private static final DateTimeFormatter SLASHED = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("dd MMM yy", Locale.ENGLISH);
    private static final String SHEET_CLEAR = "reportFilter_clearAllBtn";
    private static final Pattern SORT_TITLE = Pattern.compile("reportFilter_sortTitle_(\\d+)");
    private static final Pattern FILTER_ITEM = Pattern.compile("reportTab_checkboxItem_(\\d+)");
    private static final Pattern DRAWER = Pattern.compile("reportFilter_drawerItem_(\\d+)");
    private static final Pattern COUNTED = Pattern.compile("(.+) \\((\\d+)\\)");

    /** Whether the open range sheet was reached through the "Date, Sort, Filter & Column" sheet (category popups). */
    private boolean viaFilterSheet;
    private String prefix;

    public ReportPopupPage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════
    //  THE RANGE SHEET
    // ═══════════════════════════════════════════════════════

    /** The popup's range button, then (category popups) the filter sheet's range button: the preset chips show. */
    public List<Node> openRangeSheet() {
        List<Node>[] look = new List[1];
        if (!elementUtils.waitUntilTrue("the report popup's range button", 5, () -> {
            look[0] = snapshot();
            return popupClose(look[0]) != null && byId(look[0], RANGE_BUTTON) != null;
        })) throw new NoSuchElementException("The report popup's range button (" + RANGE_BUTTON + ") did not show. On screen: " + visibleMessages());
        prefix = popupPrefix(look[0]);
        tapNode(byId(look[0], RANGE_BUTTON));
        if (!elementUtils.waitUntilTrue("the range sheet or the filter sheet", 10, () -> {
            look[0] = snapshot();
            return !chips(look[0]).isEmpty() || byId(look[0], FILTER_SHEET_RANGE) != null;
        })) throw new IllegalStateException("The report popup's range button opened no sheet. On screen: " + visibleMessages());
        viaFilterSheet = chips(look[0]).isEmpty();
        if (viaFilterSheet) {
            tapNode(byId(look[0], RANGE_BUTTON));
            if (!elementUtils.waitUntilTrue("the Select Date Range sheet", 10, () -> !chips(look[0] = snapshot()).isEmpty())) {
                throw new IllegalStateException("The filter sheet's range button opened no Select Date Range sheet. On screen: " + visibleMessages());
            }
        }
        return look[0];
    }

    /** The preset chips of the open range sheet, in order. */
    public List<String> presetLabels() {
        return presetLabels(snapshot());
    }

    public List<String> presetLabels(List<Node> sheet) {
        List<String> labels = new ArrayList<>();
        for (Node chip : chips(sheet)) labels.add(chip.desc().trim());
        return labels;
    }

    /** Taps the chip; for Custom waits for the calendar's days. */
    public void tapChip(String label) {
        Node chip = null;
        for (Node c : chips(snapshot())) if (c.desc().trim().equals(label)) chip = c;
        if (chip == null) throw new NoSuchElementException("The Select Date Range sheet has no \"" + label + "\" chip. On screen: " + visibleMessages());
        tapNode(chip);
        if (label.equalsIgnoreCase("Custom") && !elementUtils.waitUntilTrue("the Custom calendar", 8, () -> !days(snapshot()).isEmpty())) {
            throw new IllegalStateException("The Custom chip opened no calendar. On screen: " + visibleMessages());
        }
    }

    /** Apply on the range sheet, and on the filter sheet after it; returns the popup's range. */
    public String applyRange() {
        Node apply = null;
        for (Node n : snapshot()) if (n.id().endsWith("_applyBtn") && !n.id().equals(FILTER_SHEET_APPLY)) apply = n;
        if (apply == null) throw new NoSuchElementException("The Select Date Range sheet has no Apply button. On screen: " + visibleMessages());
        tapNode(apply);
        if (viaFilterSheet) applyFilterSheet();
        return popupRangeNow();
    }

    /** Cancel on the range sheet, then the filter sheet's Apply where it was opened through it. */
    public void cancelRangeSheet() {
        tapRequired(utilities.Locators.id(chips(snapshot()).get(0).id().replaceAll("(?:filterChip|presetChip|Chip)_\\d+$", "cancelBtn")),
                "Cancel on the Select Date Range sheet");
        if (viaFilterSheet) applyFilterSheet();
        else popupRangeNow();
    }

    /** The popup's range once it is back from its sheets: "25 Aug 26 08:00 to 24 Nov 26 07:59". */
    private String popupRangeNow() {
        String[] shown = {null};
        if (!elementUtils.waitUntilTrue("the report popup back with its range", 10, () -> {
            List<Node> nodes = snapshot();
            if (byId(nodes, prefix + "_downloadBtn") == null || byId(nodes, FILTER_SHEET_APPLY) != null || !chips(nodes).isEmpty()) return false;
            Node tile = byId(nodes, prefix + "_dateRangeTile");
            Matcher m = tile == null ? null : RANGE_TEXT.matcher(tile.desc());
            if (m == null || !m.find()) return false;
            shown[0] = m.group(1) + " to " + m.group(2);
            return true;
        })) throw new IllegalStateException("The report popup did not come back with a range. On screen: " + visibleMessages());
        return shown[0];
    }

    // ── the Custom calendar ──────────────────────────────────────────────────

    /** The days the calendar offers now, read from their labels. */
    private static Map<LocalDate, Node> days(List<Node> nodes) {
        Map<LocalDate, Node> days = new LinkedHashMap<>();
        for (Node n : nodes) {
            Matcher m = DAY.matcher(n.desc().trim());
            if (!m.matches()) continue;
            LocalDate d = LocalDate.of(Integer.parseInt(m.group(5)), java.time.Month.valueOf(m.group(3).toUpperCase()), Integer.parseInt(m.group(4)));
            days.put(d, n);
        }
        return days;
    }

    public List<LocalDate> daysOffered() {
        return new ArrayList<>(days(snapshot()).keySet());
    }

    /** The calendar's "Previous month" / "Next month" until it shows the day's month (at most 40 taps). */
    private Map<LocalDate, Node> showMonthOf(LocalDate day) {
        for (int tap = 0; tap < 40; tap++) {
            Map<LocalDate, Node> shown = days(snapshot());
            if (shown.isEmpty()) throw new IllegalStateException("The Custom calendar shows no day. On screen: " + visibleMessages());
            LocalDate any = shown.keySet().iterator().next();
            int diff = (day.getYear() * 12 + day.getMonthValue()) - (any.getYear() * 12 + any.getMonthValue());
            if (diff == 0) return shown;
            String arrow = diff < 0 ? "Previous month" : "Next month";
            Node button = byDesc(snapshot(), arrow);
            if (button == null) throw new NoSuchElementException("The Custom calendar has no \"" + arrow + "\" to reach " + day + ". On screen: " + visibleMessages());
            String before = shown.keySet().toString();
            tapNode(button);
            elementUtils.waitUntilTrue("the calendar month changed", 4, () -> !days(snapshot()).keySet().toString().equals(before));
        }
        throw new IllegalStateException("The Custom calendar did not reach " + day.getMonth() + " " + day.getYear());
    }

    /** The day label the calendar gives a date: "24, Tuesday, November 24, 2026". */
    static String dayLabel(LocalDate d) {
        return d.getDayOfMonth() + ", " + d.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + ", "
                + d.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + d.getDayOfMonth() + ", " + d.getYear();
    }

    /**
     * Taps a day of the Custom calendar (the month is reached first). Returns the app's message when one comes - a range
     * longer than the popup allows answers "Invalid Date Range" - or Message.NONE.
     */
    public Message tapDay(LocalDate day) {
        Node node = showMonthOf(day).get(day);
        if (node == null) throw new NoSuchElementException("The Custom calendar does not offer " + dayLabel(day) + ". Offered: " + daysOffered());
        tapNode(node);
        Node[] bar = {null};
        elementUtils.waitUntilTrue("a message after the day was tapped", 2, () -> (bar[0] = snackbar(snapshot())) != null);
        if (bar[0] == null) return Message.NONE;
        Message message = messageOf(bar[0]);
        closeSnackbar();
        return message;
    }

    /** The range picked so far, as the calendar shows it over its days: [from, to] (empty when it shows none). */
    public List<LocalDate> pickedDays() {
        List<Node> shown = new ArrayList<>();
        for (Node n : snapshot()) {
            String v = n.desc().trim();
            if (v.matches("\\d{2}/\\d{2}/\\d{4}") || v.matches("\\d{2} [A-Z][a-z]{2} \\d{2}")) shown.add(n);
        }
        shown.sort(java.util.Comparator.comparingInt(Node::left));
        List<LocalDate> days = new ArrayList<>();
        for (Node n : shown) {
            String v = n.desc().trim();
            days.add(v.contains("/") ? LocalDate.parse(v, SLASHED) : LocalDate.parse(v, SHORT));
        }
        return days;
    }

    /**
     * Picks from and to on the Custom calendar: a tap on from (a second one when the first only ended an earlier range),
     * then a tap on to. Returns the message the second tap brought (Message.NONE when it was taken).
     */
    public Message pickDays(LocalDate from, LocalDate to) {
        tapDay(from);
        if (!pickedDays().equals(List.of(from, from))) tapDay(from);
        if (!pickedDays().equals(List.of(from, from))) {
            throw new IllegalStateException("The Custom calendar shows " + pickedDays() + " after two taps on " + from + ", not " + from + " to " + from);
        }
        if (to.equals(from)) return Message.NONE;
        return tapDay(to);
    }

    // ═══════════════════════════════════════════════════════
    //  THE "DATE, SORT, FILTER & COLUMN" SHEET
    // ═══════════════════════════════════════════════════════

    public void openFilterSheet() {
        List<Node>[] look = new List[1];
        if (!elementUtils.waitUntilTrue("the report popup's range button", 5, () -> {
            look[0] = snapshot();
            return popupClose(look[0]) != null && byId(look[0], RANGE_BUTTON) != null;
        })) throw new NoSuchElementException("The report popup's filter button (" + RANGE_BUTTON + ") did not show. On screen: " + visibleMessages());
        prefix = popupPrefix(look[0]);
        tapNode(byId(look[0], RANGE_BUTTON));
        if (!elementUtils.waitUntilTrue("the \"Date, Sort, Filter & Column\" sheet", 10, () -> byId(snapshot(), FILTER_SHEET_RANGE) != null)) {
            throw new IllegalStateException("The report popup's filter button opened no \"Date, Sort, Filter & Column\" sheet. On screen: " + visibleMessages());
        }
        viaFilterSheet = true;
    }

    public void openSheetTab(String tab) {
        Node node = null;
        for (Node n : snapshot()) if (n.desc().startsWith(tab + "\nTab ")) node = n;
        if (node == null) throw new NoSuchElementException("The filter sheet has no \"" + tab + "\" tab. On screen: " + visibleMessages());
        tapNode(node);
        if (!elementUtils.waitUntilTrue("the " + tab + " tab selected", 6, () -> {
            for (Node n : snapshot()) if (n.desc().startsWith(tab + "\nTab ") && n.selected()) return true;
            return false;
        })) throw new IllegalStateException("The filter sheet's \"" + tab + "\" tab did not become selected. On screen: " + visibleMessages());
    }

    /** The Sort tab's columns, in order. */
    public List<String> sortColumns() {
        Map<Integer, String> columns = new java.util.TreeMap<>();
        for (Node n : snapshot()) {
            Matcher m = SORT_TITLE.matcher(n.id());
            if (m.matches()) columns.put(Integer.parseInt(m.group(1)), n.desc().trim());
        }
        return new ArrayList<>(columns.values());
    }

    /** Taps "Asc" or "Desc" of the sort column. */
    public void sortBy(String column, String direction) {
        List<Node> nodes = snapshot();
        for (Node n : nodes) {
            Matcher m = SORT_TITLE.matcher(n.id());
            if (!m.matches() || !n.desc().trim().equals(column)) continue;
            String id = "reportFilter_sort" + (direction.equalsIgnoreCase("Asc") ? "Asc" : "Desc") + "_" + m.group(1);
            Node button = byId(nodes, id);
            if (button == null) throw new NoSuchElementException("The Sort tab has no " + direction + " for \"" + column + "\" (" + id + ")");
            tapNode(button);
            return;
        }
        throw new NoSuchElementException("The Sort tab has no column \"" + column + "\". Columns: " + sortColumns());
    }

    /** The Column tab's rows: label -> ticked. */
    public Map<String, Boolean> columns() {
        Map<String, Boolean> columns = new LinkedHashMap<>();
        List<Node> nodes = snapshot();
        Node apply = byId(nodes, FILTER_SHEET_APPLY);
        for (Node n : nodes) {
            if (!n.id().isEmpty() || !n.clickable() || n.desc().isBlank() || n.desc().contains("\n")) continue;
            if (apply != null && n.top() >= apply.top()) continue;
            if (n.desc().trim().equals("Dismiss") || n.desc().trim().equals("Clear All") || n.desc().trim().equals("Apply")) continue;
            if (n.left() > 10) continue;
            columns.put(n.desc().trim(), n.checked());
        }
        return columns;
    }

    /** A row of the Column tab: its label, whether it is ticked, and whether it takes a tap (none did on 2026-11-24). */
    public record ColumnRow(String label, boolean ticked, boolean changeable) {
    }

    public List<ColumnRow> columnRows() {
        List<ColumnRow> rows = new ArrayList<>();
        List<Node> nodes = snapshot();
        Node apply = byId(nodes, FILTER_SHEET_APPLY);
        for (Node n : nodes) {
            if (!n.id().isEmpty() || !n.clickable() || n.desc().isBlank() || n.desc().contains("\n") || n.left() > 10) continue;
            if (apply != null && n.top() >= apply.top()) continue;
            if (List.of("Dismiss", "Clear All", "Apply").contains(n.desc().trim())) continue;
            rows.add(new ColumnRow(n.desc().trim(), n.checked(), n.enabled()));
        }
        return rows;
    }

    /** Unticks every ticked row of the Filter tab's open list. */
    public void untickEveryFilterItem() {
        for (FilterItem item : filterItems()) if (item.ticked()) toggleFilterItem(item);
        if (filterItems().stream().anyMatch(FilterItem::ticked)) {
            throw new IllegalStateException("The Filter tab still has ticked rows after each was tapped: " + filterItems());
        }
    }

    public void toggleColumn(String label) {
        for (Node n : snapshot()) {
            if (n.id().isEmpty() && n.clickable() && n.desc().trim().equals(label) && n.left() <= 10) {
                boolean before = n.checked();
                tapNode(n);
                if (!elementUtils.waitUntilTrue("the column \"" + label + "\" switched", 5, () -> columns().getOrDefault(label, before) != before)) {
                    throw new IllegalStateException("The Column tab's \"" + label + "\" did not change after a tap. On screen: " + visibleMessages());
                }
                return;
            }
        }
        throw new NoSuchElementException("The Column tab has no \"" + label + "\". Columns: " + columns().keySet());
    }

    /** A row of the Filter tab: its id, name, count and whether it is ticked. */
    public record FilterItem(String id, String name, int count, boolean ticked) {
    }

    /** The drawer items of the Filter tab ("Machine | 2 selected"). */
    public List<String> filterDrawers() {
        Map<Integer, String> drawers = new java.util.TreeMap<>();
        for (Node n : snapshot()) {
            Matcher m = DRAWER.matcher(n.id());
            if (m.matches()) drawers.put(Integer.parseInt(m.group(1)), n.desc().split("\n")[0].trim());
        }
        return new ArrayList<>(drawers.values());
    }

    public List<FilterItem> filterItems() {
        List<FilterItem> items = new ArrayList<>();
        List<Node> nodes = snapshot();
        for (Node item : nodes) {
            Matcher m = FILTER_ITEM.matcher(item.id());
            if (!m.matches()) continue;
            for (Node n : nodes) {
                if (!n.id().isEmpty() || !n.box().equals(item.box())) continue;
                Matcher c = COUNTED.matcher(n.desc().trim());
                if (c.matches()) items.add(new FilterItem(m.group(1), c.group(1).trim(), Integer.parseInt(c.group(2)), n.checked()));
                else if (!n.desc().isBlank()) items.add(new FilterItem(m.group(1), n.desc().trim(), -1, n.checked()));
            }
        }
        return items;
    }

    public void toggleFilterItem(FilterItem item) {
        Node row = byId(snapshot(), "reportTab_checkboxItem_" + item.id());
        if (row == null) throw new NoSuchElementException("The Filter tab has no row " + item);
        tapNode(row);
        if (!elementUtils.waitUntilTrue("the filter row switched", 5, () -> filterItems().stream().anyMatch(i -> i.id().equals(item.id()) && i.ticked() != item.ticked()))) {
            throw new IllegalStateException("The Filter tab's \"" + item.name() + "\" did not change after a tap. On screen: " + visibleMessages());
        }
    }

    /** Clear All: the sheet closes by itself and the popup comes back (with its range back to Today); returns that range. */
    public String clearAll() {
        tapRequired(utilities.Locators.id(SHEET_CLEAR), "Clear All on the \"Date, Sort, Filter & Column\" sheet");
        return popupRangeNow();
    }

    /** Apply on the "Date, Sort, Filter & Column" sheet; waits for the popup. */
    public void applyFilterSheet() {
        if (!elementUtils.waitUntilTrue("the filter sheet's Apply", 10, () -> chips(snapshot()).isEmpty() && byId(snapshot(), FILTER_SHEET_APPLY) != null)) {
            throw new IllegalStateException("The \"Date, Sort, Filter & Column\" sheet is not open to Apply. On screen: " + visibleMessages());
        }
        tapRequired(utilities.Locators.id(FILTER_SHEET_APPLY), "Apply on the \"Date, Sort, Filter & Column\" sheet");
        popupRangeNow();
    }

    // ═══════════════════════════════════════════════════════
    //  CLOSING THE POPUP
    // ═══════════════════════════════════════════════════════

    /** The popup's X: the question of the Confirmation Alert it asks, or "" when it closed at once. */
    public String clickPopupClose() {
        List<Node> nodes = snapshot();
        Node close = popupClose(nodes);
        if (close == null) throw new IllegalStateException("No report popup is open to close. On screen: " + visibleMessages());
        tapNode(close);
        String[] question = {null};
        int[] closedReads = {0};
        if (!elementUtils.waitUntilTrue("the popup closed or its Confirmation Alert", 10, () -> {
            List<Node> now = snapshot();
            if (byId(now, EXIT_CONFIRM) != null) {
                question[0] = "";
                for (Node n : now) if (n.desc().trim().startsWith("Are you sure")) question[0] = n.desc().trim();
                return true;
            }
            boolean closed = popupClose(now) == null && !categoryNodes(now).isEmpty();
            closedReads[0] = closed ? closedReads[0] + 1 : 0;
            return closedReads[0] >= 2;
        })) throw new IllegalStateException("The report popup neither closed nor asked after its X. On screen: " + visibleMessages());
        return question[0] == null ? "" : question[0];
    }

    public void answerYesExit() {
        tapRequired(utilities.Locators.id(EXIT_CONFIRM), "\"Yes, Exit\" on the Confirmation Alert");
        if (!elementUtils.waitUntilTrue("the report popup closed", 10, () -> {
            List<Node> now = snapshot();
            return popupClose(now) == null && byId(now, EXIT_CONFIRM) == null && !categoryNodes(now).isEmpty();
        })) throw new IllegalStateException("The report popup did not close after \"Yes, Exit\". On screen: " + visibleMessages());
    }
}
