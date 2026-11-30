package StepDefinitions.insights.machines;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.stream.Collectors;

import org.testng.Assert;

import hmi.HmiDevice;
import hmi.HmiNode;
import hmi.HmiRunData;
import hooks.AppHooks;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pageObject.hmi.HmiWaitingPage;
import pageObject.insights.machines.DowntimeSessions;
import pageObject.insights.machines.DowntimeSessions.Session;
import pageObject.insights.machines.DowntimeSummaryPage;
import pageObject.insights.machines.DowntimeSummaryPage.Details;
import pageObject.insights.machines.DowntimeSummaryPage.Tile;

/**
 * HmiSessionSequences.feature: the machine's downtime sessions in the customer app's Downtime Summary, read from the
 * bottom (oldest) up, against the user's order rules (docs/feature-notes/HmiSessionSequences.md), and the HMI actions
 * the sequences need beyond the production-day steps.
 */
public class DowntimeSessionSteps extends HmiFlowSteps {

    private static final DowntimeSessions.Rules RULES = new DowntimeSessions.Rules();

    private DowntimeSummaryPage page;
    /** Every session of the range, oldest first, as last read. */
    private List<Session> day = List.of();
    private Set<String> shiftEnds = Set.of();
    /** The session noted before the scenario's actions, and the ones after it, oldest first. */
    private Session noted;
    private List<Session> fresh = List.of();
    private Map<String, Tile> tiles;
    private Session current;
    private Details details;

    private DowntimeSummaryPage page() {
        // a list read over adb ends with a new Appium session: the page object is built again on it
        if (page == null || !page.isOn(AppHooks.getDriver())) page = new DowntimeSummaryPage(AppHooks.getDriver());
        return page;
    }

    // ═══════════════════════════════════════════════════════
    //  THE ORDER RULES (Background)
    // ═══════════════════════════════════════════════════════

    @Given("the machine's statuses may follow each other only in this order:")
    public void theMachinesStatusesMayFollowEachOtherOnlyInThisOrder(DataTable table) {
        if (!RULES.isEmpty()) return;
        for (Map<String, String> row : table.asMaps()) RULES.allow(row.get("From"), row.get("To"));
    }

    @Given("any status may be followed by {string} with the reason {string}, as after an HMI app crash")
    public void anyStatusMayBeFollowedByWithTheReason(String status, String reason) {
        RULES.allowFromAnyWithReason(status, reason);
    }

    @Given("a status may follow itself only after a changeover, marked with its icon on the earlier session")
    public void aStatusMayFollowItselfOnlyAfterAChangeover() {
        RULES.allowSameAfterChangeover();
    }

    // ═══════════════════════════════════════════════════════
    //  OPENING THE SUMMARY
    // ═══════════════════════════════════════════════════════

    @When("User opens the machine's Downtime Summary in the customer app")
    public void userOpensTheMachinesDowntimeSummaryInTheCustomerApp() {
        showInformation();
        page().openFromMachineView();
        tiles = null;
        // the shift day the Summary opens on: before the first shift's start (08:00) it is the calendar's yesterday
        // (2026-11-22 00:09: "today" was 21 Nov 08:00 to 22 Nov 07:59)
        shiftToday = LocalDate.parse(page().rangeParts().group(1), DateTimeFormatter.ofPattern("dd MMM yy", Locale.ENGLISH));
    }

    private LocalDate shiftToday;

    /** "today" or "yesterday" as shift days - the day the Summary opened on, and the one before it. */
    public LocalDate shiftDay(String name) {
        Assert.assertNotNull(shiftToday, "the Downtime Summary was not opened in this scenario, so its shift day is not known");
        return switch (name) {
            case "today" -> shiftToday;
            case "yesterday" -> shiftToday.minusDays(1);
            default -> throw new IllegalArgumentException("Downtime: no day called \"" + name + "\" (today or yesterday)");
        };
    }

    @Then("the Downtime Summary path should read {string}, {string}, {string} and {string}")
    public void theDowntimeSummaryPathShouldRead(String a, String b, String c, String d) {
        Assert.assertEquals(page().breadcrumb(), String.join(" > ", a, b, c, d), "Downtime Summary: the path at its top");
    }

    @Then("the Downtime Summary range should run from the start of the machine's first shift today to one minute before it tomorrow")
    public void theDowntimeSummaryRangeShouldRunFromTheStartOfTheMachinesFirstShift() {
        Matcher m = page().rangeParts();
        DateTimeFormatter day = DateTimeFormatter.ofPattern("dd MMM yy", Locale.ENGLISH);
        LocalDate from = LocalDate.parse(m.group(1), day), to = LocalDate.parse(m.group(3), day);
        Assert.assertEquals(to, from.plusDays(1), "Downtime Summary range " + page().range() + ": it should end the day after it starts");
        Assert.assertTrue(!from.isAfter(LocalDate.now()) && !from.isBefore(LocalDate.now().minusDays(1)),
                "Downtime Summary range " + page().range() + ": it should be today's shift day");
        int start = DowntimeSessions.minuteOfDay(m.group(2)), end = DowntimeSessions.minuteOfDay(m.group(4));
        Assert.assertEquals(end, Math.floorMod(start - 1, 24 * 60), "Downtime Summary range " + page().range() + ": it should end one minute before it starts, the next day");
        List<String> starts = page().shiftChips().stream().map(c -> c.replaceAll(".*?(\\d{2}:\\d{2}) to .*", "$1")).toList();
        Assert.assertTrue(starts.contains(m.group(2)), "Downtime Summary range " + page().range() + ": it should start when one of the machine's shifts starts " + page().shiftChips());
    }

    @Then("the Downtime Summary should show a chip for each shift of the machine")
    public void theDowntimeSummaryShouldShowAChipForEachShiftOfTheMachine() {
        List<String> chips = page().shiftChips();
        Assert.assertFalse(chips.isEmpty(), "Downtime Summary: no shift chip");
        for (String chip : chips) Assert.assertTrue(chip.matches(".*\\d{2}:\\d{2} to \\d{2}:\\d{2}.*"), "Downtime Summary: the shift chip \"" + chip + "\" names no time range");
    }

    @Then("the Downtime Summary should show the hour chart")
    public void theDowntimeSummaryShouldShowTheHourChart() {
        Assert.assertTrue(page().hasHourChart(), "Downtime Summary: no hour chart (sessionsPage_hourChart)");
    }

    @Then("the Downtime Summary should have the {string} and {string} status cards selected")
    public void theDowntimeSummaryShouldHaveTheStatusCardsSelected(String a, String b) {
        Map<String, Tile> now = page().tiles();
        for (Tile t : now.values()) {
            boolean want = t.status().equals(a) || t.status().equals(b);
            Assert.assertEquals(t.selected(), want, "Downtime Summary: is the \"" + t.status() + "\" status card selected? Cards: " + now.values());
        }
    }

    @Then("the Downtime Summary should have no status card selected")
    public void theDowntimeSummaryShouldHaveNoStatusCardSelected() {
        Map<String, Tile> now = page().tiles();
        Assert.assertTrue(now.values().stream().noneMatch(Tile::selected), "Downtime Summary: status cards still selected: " + now.values());
    }

    @When("User unselects the {string} and {string} status cards in the Downtime Summary")
    public void userUnselectsTheStatusCardsInTheDowntimeSummary(String a, String b) {
        Map<String, Tile> now = page().tiles();
        for (String status : List.of(a, b)) {
            Tile t = now.get(status);
            if (t != null && t.selected()) page().toggle(status);
        }
        Map<String, Tile> after = page().tiles();
        for (String status : List.of(a, b)) {
            Tile t = after.get(status);
            Assert.assertTrue(t == null || !t.selected(), "Downtime Summary: the \"" + status + "\" status card is still selected after a tap: " + after.values());
        }
        tiles = after;
    }

    /**
     * With the day's Running and Stopped cards selected the list holds only those statuses. A day without either has no
     * such card to select (2026-11-20 morning): then nothing is selected and the list holds every status of the day.
     */
    @Then("the Downtime Summary should list only {string} and {string} sessions")
    public void theDowntimeSummaryShouldListOnlySessions(String a, String b) {
        List<Session> listed = page().allSessions();
        Set<String> statuses = listed.stream().map(Session::status).collect(Collectors.toCollection(LinkedHashSet::new));
        Map<String, Tile> now = tiles();
        if (!now.containsKey(a) && !now.containsKey(b)) {
            System.out.println("[App] no \"" + a + "\" or \"" + b + "\" card in this range: nothing is selected, the list shows every status");
            for (Tile t : now.values()) {
                if (DowntimeSessions.seconds(t.duration()) > 0) {
                    Assert.assertTrue(statuses.contains(t.status()), "Downtime Summary with no card selected: no \"" + t.status() + "\" session listed though its card reads " + t.duration());
                }
            }
            return;
        }
        statuses.removeAll(List.of(a, b));
        Assert.assertTrue(statuses.isEmpty(), "Downtime Summary with only \"" + a + "\" and \"" + b + "\" selected also lists " + statuses);
    }

    @Then("the Downtime Summary should list the sessions of every status")
    public void theDowntimeSummaryShouldListTheSessionsOfEveryStatus() {
        day = page().allSessions();
        Set<String> listed = day.stream().map(Session::status).collect(Collectors.toSet());
        for (Tile t : tiles().values()) {
            if (DowntimeSessions.seconds(t.duration()) == 0) continue;
            Assert.assertTrue(listed.contains(t.status()), "Downtime Summary: the \"" + t.status() + "\" card reads " + t.duration() + " but no " + t.status() + " session is listed");
        }
    }

    @Then("the Downtime Summary icon legend should list {string}, {string}, {string}, {string}, {string}, {string}, {string}, {string}, {string} and {string}")
    public void theDowntimeSummaryIconLegendShouldList(String a, String b, String c, String d, String e, String f, String g, String h, String i, String j) {
        Set<String> legend = page().legendIcons().keySet();
        List<String> missing = new ArrayList<>(List.of(a, b, c, d, e, f, g, h, i, j));
        missing.removeAll(legend);
        Assert.assertTrue(missing.isEmpty(), "Downtime Summary legend: missing " + missing + "; it lists " + legend);
    }

    @Then("the Downtime Summary should offer the tabs {string}, {string} and {string}")
    public void theDowntimeSummaryShouldOfferTheTabs(String a, String b, String c) {
        Assert.assertEquals(page().tabs(), List.of(a, b, c), "Downtime Summary: the tabs at the bottom");
    }

    private Map<String, Tile> tiles() {
        if (tiles == null) tiles = page().tiles();
        return tiles;
    }

    // ═══════════════════════════════════════════════════════
    //  READING THE SESSIONS
    // ═══════════════════════════════════════════════════════

    /** The newest session before the scenario's actions, kept by status and id (never by time). */
    @When("User notes the newest Downtime session of the machine in the customer app")
    public void userNotesTheNewestDowntimeSessionOfTheMachineInTheCustomerApp() {
        userOpensTheMachinesDowntimeSummaryInTheCustomerApp();
        userUnselectsTheStatusCardsInTheDowntimeSummary("Running", "Stopped");
        List<Session> all = page().allSessions();
        Assert.assertFalse(all.isEmpty(), "Downtime Summary: no session listed to note");
        noted = all.get(all.size() - 1);
        HmiRunData.put("noted downtime session", noted.key());
        System.out.println("[App] newest downtime session noted: " + noted.label());
        page().leave();
    }

    @When("User reads every session of the day in the Downtime Summary from the bottom up")
    public void userReadsEverySessionOfTheDayInTheDowntimeSummary() {
        // the shift chips sit above the list: read while it is at its top (a session is split at a shift's end)
        shiftEnds = shiftEnds(page().shiftChips());
        summaryRange = page().range();
        // a finished day's every-status list does not change: read once a run (2026-11-22: 20 Nov's 88 sessions, ~4 min
        // over adb, were read again by four scenarios). Only with no status card selected (every status listed)
        boolean everyStatus = tiles != null && tiles.values().stream().noneMatch(Tile::selected);
        boolean finished = LocalDate.parse(summaryRange.substring(0, 9), DateTimeFormatter.ofPattern("dd MMM yy", Locale.ENGLISH)).isBefore(shiftDay("today"));
        String key = page().machineTitle() + "|" + summaryRange;
        List<Session> known = everyStatus && finished ? FINISHED_DAYS.get(key) : null;
        if (known != null) {
            day = known;
            System.out.println("[App] " + day.size() + " sessions of " + summaryRange + ", read earlier this run (a finished day does not change)");
            return;
        }
        day = page().allSessions();
        Assert.assertFalse(day.isEmpty(), "Downtime Summary: no session listed");
        if (everyStatus && finished) FINISHED_DAYS.put(key, day);
        // a live session grows while the list is read (a minute or two over adb): the cards are read again with it,
        // so cards and sessions are compared at the same moment (2026-11-21: 10h 17m 46s against 10h 18m 46s)
        if (day.stream().anyMatch(Session::live)) tiles = page().tiles();
        System.out.println("[App] " + day.size() + " sessions read, the oldest " + day.get(0).label() + ", the newest " + day.get(day.size() - 1).label());
    }

    /**
     * The sessions of yesterday, or of the newest day before it (a week back at most) that has the kind of session the
     * checks need, each day's cards unselected and its list read whole (user, 2026-11-22: "data illa andagalu handle
     * madbeku"; a check over sessions the day does not have would pass without checking anything). When no day has
     * them, the scenario is skipped with that said.
     */
    @When("User reads every session of yesterday, or of the newest day before it with {string}, in the Downtime Summary from the bottom up")
    public void userReadsTheNewestDayWith(String kind) {
        java.util.function.Predicate<List<Session>> has = switch (kind) {
            case "a 0-second session" -> l -> l.stream().anyMatch(s -> !s.live() && s.seconds() == 0);
            case "sessions under a minute, under an hour and of an hour or more, and status cards under and over an hour" -> l ->
                    l.stream().anyMatch(s -> s.seconds() < 60) && l.stream().anyMatch(s -> s.seconds() >= 60 && s.seconds() < 3600)
                            && l.stream().anyMatch(s -> s.seconds() >= 3600)
                            && tiles().values().stream().anyMatch(t -> DowntimeSessions.seconds(t.duration()) < 3600)
                            && tiles().values().stream().anyMatch(t -> DowntimeSessions.seconds(t.duration()) >= 3600);
            default -> throw new IllegalArgumentException("No such kind of session to look for: \"" + kind + "\"");
        };
        LocalDate yesterday = shiftDay("yesterday");
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd MMM yy", Locale.ENGLISH);
        List<String> without = new ArrayList<>();
        for (int back = 0; back <= 7; back++) {
            LocalDate d = yesterday.minusDays(back);
            page().pickDate(d);
            forgetTheDay();
            if (page().tiles().isEmpty()) {
                without.add(d.format(f) + " (no session)");
                continue;
            }
            userUnselectsTheStatusCardsInTheDowntimeSummary("Running", "Stopped");
            userReadsEverySessionOfTheDayInTheDowntimeSummary();
            if (has.test(day)) {
                System.out.println("[App] Downtime Summary " + d.format(f) + " has " + kind + (without.isEmpty() ? "" : " (not " + without + ")"));
                return;
            }
            without.add(d.format(f));
        }
        throw new org.junit.AssumptionViolatedException("No data: no day from yesterday back a week has " + kind + " in the Downtime Summary " + without);
    }

    /** Finished days' every-status session lists read this run, by "<machine>|<range>". */
    private static final Map<String, List<Session>> FINISHED_DAYS = new java.util.concurrent.ConcurrentHashMap<>();

    /** The sessions after the noted one: read once per scenario, after its actions. */
    private List<Session> fresh() {
        if (!fresh.isEmpty()) return fresh;
        if (day.isEmpty()) userReadsEverySessionOfTheDayInTheDowntimeSummary();
        String key = noted != null ? noted.key() : HmiRunData.get("noted downtime session");
        int at = -1;
        // the live session noted before the actions (status@start) has its number by now: found by status and start
        for (int i = 0; i < day.size(); i++) {
            Session s = day.get(i);
            if (s.key().equals(key) || (s.status() + "@" + s.start()).equals(key)) at = i;
        }
        Assert.assertTrue(at >= 0, "Downtime Summary: the noted session " + key + " is not listed any more");
        noted = day.get(at);
        fresh = new ArrayList<>(day.subList(at + 1, day.size()));
        return fresh;
    }

    @Then("the Downtime Summary should list these new sessions after the noted one, from the bottom up:")
    public void theDowntimeSummaryShouldListTheseNewSessions(DataTable table) {
        List<Map<String, String>> rows = table.asMaps();
        List<Session> got = fresh();
        String seen = got.stream().map(s -> s.label() + " " + s.product() + " " + s.reason() + " " + s.icons()).collect(Collectors.joining("\n  ", "\n  ", ""));
        Assert.assertEquals(got.size(), rows.size(), "Downtime Summary: new sessions after " + noted.label() + "; listed:" + seen);
        for (int i = 0; i < rows.size(); i++) {
            Map<String, String> want = rows.get(i);
            Session s = got.get(i);
            String where = "Downtime Summary new session " + (i + 1) + " (" + s.label() + ")";
            Assert.assertEquals(s.status(), want.get("Status"), where + ": status; listed:" + seen);
            Assert.assertEquals(s.product(), resolve(want.get("Product")), where + ": product");
            Assert.assertEquals(s.reason(), resolve(want.get("Reason")), where + ": reason");
            Set<String> icons = new LinkedHashSet<>(s.icons());
            icons.remove("Unauthorized");
            Set<String> wantIcons = new LinkedHashSet<>();
            for (String icon : resolve(want.get("Icons")).split(",")) if (!icon.isBlank()) wantIcons.add(icon.trim());
            Assert.assertEquals(icons, wantIcons, where + ": icons");
        }
    }

    private static String resolve(String cell) {
        return cell == null ? "" : HmiRunData.resolve(cell.trim());
    }

    @Then("the noted session should end at the minute the first new session started")
    public void theNotedSessionShouldEndAtTheMinuteTheFirstNewSessionStarted() {
        List<Session> got = fresh();
        Assert.assertFalse(got.isEmpty(), "Downtime Summary: no new session after " + noted.label());
        Assert.assertEquals(noted.end(), got.get(0).start(), "Downtime Summary: " + noted.label() + " should end when " + got.get(0).label() + " starts");
    }

    @Then("every new session should start at the minute the session below it ended")
    public void everyNewSessionShouldStartAtTheMinuteTheSessionBelowItEnded() {
        assertNoGaps(withNoted());
    }

    @Then("every session of the day should start at the minute the session below it ended")
    public void everySessionOfTheDayShouldStartAtTheMinuteTheSessionBelowItEnded() {
        assertNoGaps(dayRead());
    }

    /** The end time of each shift chip: "Morning Shift (08:00 to 19:59)" gives "19:59". */
    private static Set<String> shiftEnds(List<String> chips) {
        Set<String> ends = new LinkedHashSet<>();
        for (String chip : chips) {
            Matcher m = java.util.regex.Pattern.compile("\\((\\d{2}:\\d{2}) to (\\d{2}:\\d{2})\\)\\s*$").matcher(chip.trim());
            if (m.find()) ends.add(m.group(2));
        }
        System.out.println("[App] shift ends from the chips " + chips + ": " + ends);
        return ends;
    }

    private void assertNoGaps(List<Session> sessions) {
        List<String> gaps = DowntimeSessions.gaps(sessions, shiftEnds);
        Assert.assertTrue(gaps.isEmpty(), "Downtime Summary: sessions that do not follow on (a gap or an overlap is data loss):\n  " + String.join("\n  ", gaps));
    }

    @Then("every two sessions next to each other should follow the allowed order")
    public void everyTwoSessionsNextToEachOtherShouldFollowTheAllowedOrder() {
        assertOrder(withNoted());
    }

    @Then("every two sessions of the day next to each other should follow the allowed order")
    public void everyTwoSessionsOfTheDayNextToEachOtherShouldFollowTheAllowedOrder() {
        assertOrder(dayRead());
    }

    private static void assertOrder(List<Session> sessions) {
        Assert.assertFalse(RULES.isEmpty(), "The order rules were not given (the feature's Background)");
        List<String> wrong = DowntimeSessions.orderViolations(sessions, RULES);
        Assert.assertTrue(wrong.isEmpty(), "Downtime Summary: sessions out of the allowed order:\n  " + String.join("\n  ", wrong));
    }

    @Then("no new session should read {string}")
    public void noNewSessionShouldRead(String status) {
        List<Session> bad = fresh().stream().filter(s -> s.status().equals(status)).toList();
        Assert.assertTrue(bad.isEmpty(), "Downtime Summary: new \"" + status + "\" sessions " + bad.stream().map(Session::label).toList());
    }

    @Then("no session of the day should read {string}")
    public void noSessionOfTheDayShouldRead(String status) {
        List<Session> bad = dayRead().stream().filter(s -> s.status().equals(status)).toList();
        Assert.assertTrue(bad.isEmpty(), "Downtime Summary: \"" + status + "\" sessions today " + bad.stream().map(Session::label).toList());
    }

    @Then("each new session should last from its start to its end")
    public void eachNewSessionShouldLastFromItsStartToItsEnd() {
        assertDurations(fresh());
    }

    @Then("each session of the day should last from its start to its end")
    public void eachSessionOfTheDayShouldLastFromItsStartToItsEnd() {
        assertDurations(dayRead());
    }

    private void assertDurations(List<Session> sessions) {
        List<String> bad = DowntimeSessions.durationMismatches(sessions, page().rangeStart());
        Assert.assertTrue(bad.isEmpty(), "Downtime Summary: durations that do not fit their start and end:\n  " + String.join("\n  ", bad));
    }

    @Then("the oldest session of the day should start at the start of the Downtime Summary range")
    public void theOldestSessionOfTheDayShouldStartAtTheStartOfTheDowntimeSummaryRange() {
        Assert.assertEquals(dayRead().get(0).start(), page().rangeStart(), "Downtime Summary: the oldest session " + dayRead().get(0).label() + " should start when the range starts");
    }

    @Then("no new session should show the {string} icon")
    public void noNewSessionShouldShowTheIcon(String icon) {
        List<Session> with = fresh().stream().filter(s -> s.icons().contains(icon)).toList();
        Assert.assertTrue(with.isEmpty(), "Downtime Summary: new sessions with the \"" + icon + "\" icon: " + with.stream().map(Session::label).toList());
    }

    @Then("the newest session should be {string} without the {string} icon")
    public void theNewestSessionShouldBeWithoutTheIcon(String status, String icon) {
        Session newest = dayRead().get(dayRead().size() - 1);
        Assert.assertEquals(newest.status(), status, "Downtime Summary: the newest session " + newest.label());
        Assert.assertFalse(newest.icons().contains(icon), "Downtime Summary: the newest session " + newest.label() + " shows the \"" + icon + "\" icon");
    }

    private List<Session> withNoted() {
        List<Session> all = new ArrayList<>();
        fresh();
        all.add(noted);
        all.addAll(fresh);
        return all;
    }

    private List<Session> dayRead() {
        if (day.isEmpty()) userReadsEverySessionOfTheDayInTheDowntimeSummary();
        return day;
    }

    /** For the Details and Analysis steps: the day's sessions as the Summary listed them, oldest first. */
    public List<Session> summarySessions() {
        return dayRead();
    }

    /** For the Details and Analysis steps: the Summary's status cards as last read. */
    public Map<String, Tile> summaryTiles() {
        return tiles();
    }

    /** The Summary's range when its sessions were read (or noted). */
    public String summaryRange() {
        return summaryRange;
    }

    @When("User notes the Downtime Summary's range")
    public void userNotesTheDowntimeSummarysRange() {
        summaryRange = page().range();
        System.out.println("[App] the Downtime Summary's range: " + summaryRange);
    }

    private String summaryRange = "";

    // ═══════════════════════════════════════════════════════
    //  STATUS CARDS AGAINST THE SESSIONS
    // ═══════════════════════════════════════════════════════

    @Then("the {string} status card should show the total duration of the day's sessions of that status")
    public void theStatusCardShouldShowTheTotalDurationOfTheDaysSessionsOfThatStatus(String status) {
        int total = DowntimeSessions.total(dayRead(), status);
        Tile tile = tiles().get(status);
        if (tile == null) {
            Assert.assertEquals(total, 0, "Downtime Summary: no \"" + status + "\" status card, but its sessions add up to " + DowntimeSessions.text(total));
            return;
        }
        Assert.assertTrue(DowntimeSessions.cardShows(tile.duration(), total), "Downtime Summary: the \"" + status + "\" status card reads " + tile.duration()
                + " but the day's " + status + " sessions add up to " + DowntimeSessions.text(total));
    }

    /**
     * Every status the day has - each status card the app shows and each status a session of the day carries, read
     * from the app, so a status with no session that day is not looked for and a new status is not missed - card
     * against the sum of its sessions. A session status without a card, or a card without sessions, fails too.
     */
    @Then("every status card should show the total duration of the day's sessions of that status")
    public void everyStatusCardShouldShowTheTotalDurationOfTheDaysSessionsOfThatStatus() {
        Set<String> statuses = new LinkedHashSet<>(tiles().keySet());
        for (Session s : dayRead()) statuses.add(s.status());
        List<String> problems = new ArrayList<>();
        StringBuilder seen = new StringBuilder();
        for (String status : statuses) {
            int total = DowntimeSessions.total(dayRead(), status);
            Tile tile = tiles().get(status);
            seen.append(status).append(" card ").append(tile == null ? "none" : tile.duration()).append(", sessions ").append(DowntimeSessions.text(total)).append("; ");
            if (tile == null) {
                if (total > 0) problems.add(status + ": no status card, but its sessions add up to " + DowntimeSessions.text(total));
            } else if (!DowntimeSessions.cardShows(tile.duration(), total)) {
                problems.add(status + ": the card reads " + tile.duration() + " but the day's " + status + " sessions add up to " + DowntimeSessions.text(total));
            }
        }
        System.out.println("[App] status cards against the sessions, " + page().range() + ": " + seen);
        Assert.assertTrue(problems.isEmpty(), "Downtime Summary " + page().range() + ": status cards against the day's sessions:\n  " + String.join("\n  ", problems));
    }

    @Then("the status cards together should show the total duration of every session of the day")
    public void theStatusCardsTogetherShouldShowTheTotalDurationOfEverySessionOfTheDay() {
        int sessions = dayRead().stream().mapToInt(Session::seconds).sum();
        int cards = 0, slack = 0;
        for (Tile t : tiles().values()) {
            cards += DowntimeSessions.seconds(t.duration());
            if (t.duration().contains("h") && !t.duration().contains("s")) slack += 59;
        }
        Assert.assertTrue(cards <= sessions && sessions - cards <= slack, "Downtime Summary: the status cards add up to " + DowntimeSessions.text(cards)
                + " but every session of the day to " + DowntimeSessions.text(sessions) + " (cards: " + tiles().values() + ")");
    }

    @Then("each status card's percentage should be its share of the day's total")
    public void eachStatusCardsPercentageShouldBeItsShareOfTheDaysTotal() {
        int all = dayRead().stream().mapToInt(Session::seconds).sum();
        Assert.assertTrue(all > 0, "Downtime Summary: the day's sessions add up to nothing");
        for (Tile t : tiles().values()) {
            double share = 100.0 * DowntimeSessions.total(dayRead(), t.status()) / all;
            Assert.assertEquals(t.percentValue(), share, 0.06, "Downtime Summary: the \"" + t.status() + "\" card reads " + t.percent()
                    + "; its sessions are " + String.format(Locale.ENGLISH, "%.2f%%", share) + " of the day's " + DowntimeSessions.text(all));
        }
    }

    // ═══════════════════════════════════════════════════════
    //  A FINISHED DAY (YESTERDAY) AND THE STATUS FILTER
    // ═══════════════════════════════════════════════════════

    /** "today" or "yesterday": the shift day that starts on that date. */
    private LocalDate dayNamed(String name) {
        return shiftDay(name);
    }

    @When("User picks {word} in the Downtime Summary's date picker")
    public void userPicksADayInTheDowntimeSummarysDatePicker(String name) {
        page().pickDate(dayNamed(name));
        forgetTheDay();
    }

    /**
     * Yesterday, or the newest day before it whose status cards show time in one of the statuses named - read from the
     * cards (user, 2026-11-22: "data illa andagalu handle madbeku"; 21 Nov had only Log Off). When no day of the last 30
     * has any, there is no data to check: the scenario is skipped with that said - not passed, not failed.
     */
    @When("User picks yesterday, or the newest day before it with time in {string}, in the Downtime Summary's date picker")
    public void userPicksTheNewestDayWithTimeIn(String statuses) {
        pickNewestDayWithTime(List.of(statusList(statuses)));
    }

    /** The same, the day having time in one status of each list ("Setup, Running or Stopped" and "Log Off or Idle"). */
    @When("User picks yesterday, or the newest day before it with time in {string} and in {string}, in the Downtime Summary's date picker")
    public void userPicksTheNewestDayWithTimeInBoth(String some, String others) {
        pickNewestDayWithTime(List.of(statusList(some), statusList(others)));
    }

    /** "Setup, Running or Stopped" gives [Setup, Running, Stopped]. */
    private static List<String> statusList(String text) {
        return java.util.Arrays.stream(text.split(",|\\bor\\b")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    private void pickNewestDayWithTime(List<List<String>> groups) {
        LocalDate yesterday = shiftDay("yesterday");
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd MMM yy", Locale.ENGLISH);
        List<String> without = new ArrayList<>();
        for (int back = 0; back <= 30; back++) {
            LocalDate d = yesterday.minusDays(back);
            page().pickDate(d);
            forgetTheDay();
            List<String> timed = new ArrayList<>();
            for (Tile t : page().tiles().values()) {
                if (DowntimeSessions.isDuration(t.duration()) && DowntimeSessions.seconds(t.duration()) > 0) timed.add(t.status());
            }
            if (groups.stream().allMatch(g -> g.stream().anyMatch(timed::contains))) {
                System.out.println("[App] Downtime Summary " + d.format(f) + " has time in " + timed + (without.isEmpty() ? "" : " (not " + without + ")"));
                return;
            }
            without.add(d.format(f) + " " + timed);
        }
        throw new org.junit.AssumptionViolatedException("No data: no day from yesterday back 30 days has time in " + groups
                + " in the Downtime Summary " + without);
    }

    /** The first day of the range the Summary showed when its sessions were read ("21 Nov 26 08:00 to ..." gives 21 Nov). */
    public LocalDate summaryDay() {
        Assert.assertFalse(summaryRange.isBlank(), "the Summary's range was not noted (its sessions were not read)");
        return LocalDate.parse(summaryRange.substring(0, 9), DateTimeFormatter.ofPattern("dd MMM yy", Locale.ENGLISH));
    }

    private void forgetTheDay() {
        tiles = null;
        day = List.of();
        fresh = List.of();
    }

    @Then("the Downtime Summary range should run over {word}'s shift day")
    public void theDowntimeSummaryRangeShouldRunOverTheShiftDay(String name) {
        Matcher m = page().rangeParts();
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd MMM yy", Locale.ENGLISH);
        LocalDate start = dayNamed(name);
        Assert.assertEquals(LocalDate.parse(m.group(1), f), start, "Downtime Summary range " + page().range() + ": the start day");
        Assert.assertEquals(LocalDate.parse(m.group(3), f), start.plusDays(1), "Downtime Summary range " + page().range() + ": the end day");
        Assert.assertEquals(DowntimeSessions.minuteOfDay(m.group(4)), Math.floorMod(DowntimeSessions.minuteOfDay(m.group(2)) - 1, 24 * 60),
                "Downtime Summary range " + page().range() + ": it should end one minute before it starts");
    }

    /** A finished shift day is 24 hours: every second of it in one session or another (a missing range is lost data). */
    @Then("the sessions of the day should add up to 24 hours")
    public void theSessionsOfTheDayShouldAddUpTo24Hours() {
        int all = dayRead().stream().mapToInt(Session::seconds).sum();
        Assert.assertTrue(all >= 24 * 3600 - 60 && all <= 24 * 3600, "Downtime Summary " + page().range() + ": the day's " + dayRead().size()
                + " sessions add up to " + DowntimeSessions.text(all) + " (" + all + " s), not 24h 0m 0s (86400 s)");
    }

    @Then("the sessions of the day should run from the oldest at the bottom to the newest at the top")
    public void theSessionsOfTheDayShouldRunFromTheOldestAtTheBottom() {
        String start = page().rangeStart();
        List<Session> all = dayRead();
        for (int i = 1; i < all.size(); i++) {
            Session below = all.get(i - 1), above = all.get(i);
            Assert.assertTrue(DowntimeSessions.minuteInRange(above.start(), start) >= DowntimeSessions.minuteInRange(below.start(), start),
                    "Downtime Summary: " + above.label() + " is listed above " + below.label() + " but starts before it");
        }
    }

    @Then("the newest session of the day should end at the end of the Downtime Summary range")
    public void theNewestSessionOfTheDayShouldEndAtTheEndOfTheRange() {
        Session newest = dayRead().get(dayRead().size() - 1);
        Matcher m = page().rangeParts();
        Assert.assertTrue(newest.end().equals(m.group(4)) || newest.end().equals(m.group(2)),
                "Downtime Summary " + page().range() + ": the newest session " + newest.label() + " should end when the range ends (" + m.group(4) + ")");
    }

    /** Each status card on its own: tapped, the list holds only that status, its sessions add up to the card, tapped again. */
    @Then("each status card selected alone should list only the sessions of its status, adding up to its duration")
    public void eachStatusCardSelectedAloneShouldListOnlyItsSessions() {
        for (Tile t : tiles().values()) {
            page().toggle(t.status());
            List<Session> listed = page().allSessions();
            List<String> others = listed.stream().filter(s -> !s.status().equals(t.status())).map(Session::label).toList();
            Assert.assertTrue(others.isEmpty(), "Downtime Summary with only \"" + t.status() + "\" selected also lists " + others);
            int sum = listed.stream().mapToInt(Session::seconds).sum();
            Assert.assertTrue(DowntimeSessions.cardShows(t.duration(), sum), "Downtime Summary with only \"" + t.status() + "\" selected: the card reads "
                    + t.duration() + " but its " + listed.size() + " sessions add up to " + DowntimeSessions.text(sum));
            page().toggle(t.status());
        }
    }

    // ═══════════════════════════════════════════════════════
    //  0-SECOND SESSIONS AND DURATION FORMATS
    // ═══════════════════════════════════════════════════════

    @Then("every 0-second session of the day should start and end at the same minute and read {string}")
    public void everyZeroSecondSessionShouldStartAndEndAtTheSameMinuteAndRead(String text) {
        Assert.assertTrue(dayRead().stream().anyMatch(s -> !s.live() && s.seconds() == 0), "Downtime Summary " + summaryRange + ": no 0-second session to check");
        for (Session s : dayRead()) {
            if (s.seconds() != 0) continue;
            Assert.assertEquals(s.duration(), text, "Downtime Summary: " + s.label() + " duration");
            Assert.assertEquals(s.start(), s.end(), "Downtime Summary: the 0-second " + s.label() + " should start and end at the same minute");
        }
    }

    @Then("every 0-second session of the day should be followed by a session of the same status starting that minute")
    public void everyZeroSecondSessionShouldBeFollowedByASessionOfTheSameStatus() {
        List<Session> all = dayRead();
        for (int i = 0; i + 1 < all.size(); i++) {
            Session s = all.get(i), next = all.get(i + 1);
            if (s.seconds() != 0) continue;
            Assert.assertEquals(next.status(), s.status(), "Downtime Summary: the 0-second " + s.label() + " is followed by " + next.label());
            Assert.assertEquals(next.start(), s.end(), "Downtime Summary: the 0-second " + s.label() + " is followed by " + next.label());
        }
    }

    @Then("every session of the day shorter than a minute should read its duration in seconds only, like 45s")
    public void everyShortSessionShouldReadSecondsOnly() {
        Assert.assertTrue(dayRead().stream().anyMatch(s -> s.seconds() < 60), "Downtime Summary " + summaryRange + ": no session under a minute to check");
        for (Session s : dayRead()) if (s.seconds() < 60) Assert.assertTrue(s.duration().matches("\\d{1,2}s"), "Downtime Summary: " + s.label());
    }

    @Then("every session of the day from a minute to under an hour should read its duration in minutes and seconds, like 23m 57s")
    public void everyMinuteSessionShouldReadMinutesAndSeconds() {
        Assert.assertTrue(dayRead().stream().anyMatch(s -> s.seconds() >= 60 && s.seconds() < 3600), "Downtime Summary " + summaryRange + ": no session from a minute to an hour to check");
        for (Session s : dayRead()) if (s.seconds() >= 60 && s.seconds() < 3600) Assert.assertTrue(s.duration().matches("\\d{1,2}m \\d{1,2}s"), "Downtime Summary: " + s.label());
    }

    @Then("every session of the day of an hour or more should read its duration in hours, minutes and seconds, like 6h 6m 49s")
    public void everyHourSessionShouldReadHoursMinutesAndSeconds() {
        Assert.assertTrue(dayRead().stream().anyMatch(s -> s.seconds() >= 3600), "Downtime Summary " + summaryRange + ": no session of an hour or more to check");
        for (Session s : dayRead()) if (s.seconds() >= 3600) Assert.assertTrue(s.duration().matches("\\d+h \\d{1,2}m \\d{1,2}s"), "Downtime Summary: " + s.label());
    }

    @Then("every status card under an hour should read its duration in minutes and seconds, like 32m 55s")
    public void everyShortCardShouldReadMinutesAndSeconds() {
        Assert.assertTrue(tiles().values().stream().anyMatch(t -> DowntimeSessions.seconds(t.duration()) < 3600), "Downtime Summary " + summaryRange + ": no status card under an hour to check");
        for (Tile t : tiles().values()) {
            if (DowntimeSessions.seconds(t.duration()) < 3600) Assert.assertTrue(t.duration().matches("(\\d{1,2}m )?\\d{1,2}s"), "Downtime Summary card " + t);
        }
    }

    @Then("every status card of an hour or more should read its duration in hours and minutes, like 6h 9m")
    public void everyHourCardShouldReadHoursAndMinutes() {
        Assert.assertTrue(tiles().values().stream().anyMatch(t -> DowntimeSessions.seconds(t.duration()) >= 3600), "Downtime Summary " + summaryRange + ": no status card of an hour or more to check");
        for (Tile t : tiles().values()) {
            if (DowntimeSessions.seconds(t.duration()) >= 3600) Assert.assertTrue(t.duration().matches("\\d+h \\d{1,2}m"), "Downtime Summary card " + t);
        }
    }

    // ═══════════════════════════════════════════════════════
    //  A SESSION'S SHEET
    // ═══════════════════════════════════════════════════════

    @When("User opens the details of new session {int} in the Downtime Summary")
    public void userOpensTheDetailsOfNewSession(int n) {
        List<Session> got = fresh();
        Assert.assertTrue(n >= 1 && n <= got.size(), "Downtime Summary: there is no new session " + n + " (" + got.size() + " new)");
        current = got.get(n - 1);
        page().openDetails(current);
        details = page().details();
        System.out.println("[App] sheet of " + current.label() + ": " + details.texts());
    }

    @When("User closes the session details")
    public void userClosesTheSessionDetails() {
        page().closeDetails();
    }

    @Then("the session details should show the status, start, end and duration of its card")
    public void theSessionDetailsShouldShowTheStatusStartEndAndDurationOfItsCard() {
        String where = "Downtime Summary sheet of " + current.label();
        Assert.assertEquals(details.status(), current.status(), where + ": status");
        Assert.assertEquals(details.id(), current.id(), where + ": number");
        Assert.assertTrue(details.start().endsWith(current.start()), where + ": Start reads \"" + details.start() + "\"");
        Assert.assertTrue(details.end().endsWith(current.end()), where + ": End reads \"" + details.end() + "\"");
        Assert.assertEquals(details.duration(), current.duration(), where + ": duration");
    }

    @Then("the session details should show the team {string} and the operator {string}")
    public void theSessionDetailsShouldShowTheTeamAndTheOperator(String teamRaw, String operatorRaw) {
        String team = HmiRunData.resolve(teamRaw), operator = HmiRunData.resolve(operatorRaw);
        Assert.assertTrue(details.block().size() >= 2, "Downtime Summary sheet of " + current.label() + ": no team and operator; it shows " + details.texts());
        Assert.assertEquals(details.block().get(0), team, "Downtime Summary sheet of " + current.label() + ": team");
        Assert.assertEquals(details.block().get(1), operator, "Downtime Summary sheet of " + current.label() + ": operator");
    }

    @Then("the session details should show the product {string} and the job sheet {string}")
    public void theSessionDetailsShouldShowTheProductAndTheJobSheet(String productRaw, String jobSheetRaw) {
        String product = HmiRunData.resolve(productRaw), jobSheet = HmiRunData.resolve(jobSheetRaw);
        Assert.assertTrue(details.block().contains(product), "Downtime Summary sheet of " + current.label() + ": product " + product + "; it shows " + details.block());
        Assert.assertTrue(details.block().contains(jobSheet), "Downtime Summary sheet of " + current.label() + ": job sheet " + jobSheet + "; it shows " + details.block());
    }

    @Then("the session details should show the shift the customer app shows for the machine")
    public void theSessionDetailsShouldShowTheShiftTheCustomerAppShowsForTheMachine() {
        List<String> shifts = page().shiftChips().stream().map(c -> c.replaceAll("\\s*\\(.*", "").trim()).toList();
        Assert.assertTrue(details.block().stream().anyMatch(shifts::contains),
                "Downtime Summary sheet of " + current.label() + ": none of the machine's shifts " + shifts + " in " + details.block());
    }

    @Then("the session details should show the tentative reason {string} and the actual reason {string}")
    public void theSessionDetailsShouldShowTheTentativeReasonAndTheActualReason(String tentativeRaw, String actualRaw) {
        Assert.assertEquals(details.reasons().get("Tentative"), HmiRunData.resolve(tentativeRaw), "Downtime Summary sheet of " + current.label() + ": Tentative Reason; it shows " + details.texts());
        Assert.assertEquals(details.reasons().get("Actual"), HmiRunData.resolve(actualRaw), "Downtime Summary sheet of " + current.label() + ": Actual Reason; it shows " + details.texts());
    }

    @Then("the session details should mark the stop {string}")
    public void theSessionDetailsShouldMarkTheStop(String mark) {
        Assert.assertTrue(details.texts().stream().anyMatch(t -> t.contains(mark)), "Downtime Summary sheet of " + current.label() + ": no \"" + mark + "\"; it shows " + details.texts());
    }

    @Then("the session details should show the setup type {string}")
    public void theSessionDetailsShouldShowTheSetupType(String typeRaw) {
        String type = HmiRunData.resolve(typeRaw);
        Assert.assertTrue(current.setupType().startsWith(type) || details.texts().stream().anyMatch(t -> t.startsWith(type)),
                "Downtime Summary " + current.label() + ": setup type " + type + "; card \"" + current.setupType() + "\", sheet " + details.texts());
    }

    @Then("the session details should show {string} as the {string}")
    public void theSessionDetailsShouldShowAsThe(String nameRaw, String role) {
        Assert.assertEquals(details.approvers().get(role), HmiRunData.resolve(nameRaw), "Downtime Summary sheet of " + current.label() + ": " + role + "; it shows " + details.texts());
    }

    // ═══════════════════════════════════════════════════════
    //  HMI ACTIONS THE SEQUENCES NEED
    // ═══════════════════════════════════════════════════════

    @When("User opens the operator profile of {string} on the HMI top bar")
    public void userOpensTheOperatorProfileOfOnTheHmiTopBar(String operatorRaw) {
        new HmiWaitingPage().openOperatorProfile(HmiRunData.resolve(operatorRaw));
    }

    @When("User taps {string} at the top of the HMI STOPPED")
    public void userTapsAtTheTopOfTheHmiStopped(String labelRaw) {
        new HmiWaitingPage().tapTopButton(HmiRunData.resolve(labelRaw));
    }

    @Then("the HMI should not offer {string}")
    public void theHmiShouldNotOffer(String labelRaw) {
        String label = HmiRunData.resolve(labelRaw);
        Assert.assertFalse(login().waitUntilShown(label, 3), "HMI: \"" + label + "\" is offered here." + hmiSeen());
    }

    /** At LOGOFF nobody is signed in: no operator name in the top bar (right of the status), so no profile to open. */
    @Then("the HMI LOGOFF screen should show no operator profile to open")
    public void theHmiLogoffScreenShouldShowNoOperatorProfileToOpen() {
        Assert.assertTrue(login().onLogoffScreen(10), "HMI: not on LOGOFF." + hmiSeen());
        List<HmiNode> names = login().screen().stream().filter(HmiNode::onScreen)
                .filter(n -> n.y() < 60 && n.x() > 900 && !n.text().isEmpty() && !n.text().matches(".*\\d.*")).toList();
        Assert.assertTrue(names.isEmpty(), "HMI LOGOFF: an operator in the top bar " + names.stream().map(HmiNode::text).toList() + hmiSeen());
    }

    @When("the HMI app is killed and started again, as after a crash or a power cut")
    public void theHmiAppIsKilledAndStartedAgain() {
        HmiDevice.get().killAndStartApp();
    }

    @When("the HMI app is killed, as in a crash")
    public void theHmiAppIsKilledAsInACrash() {
        HmiDevice.get().killApp();
    }

    /**
     * The HMI sends nothing while its app is down, and the sessions of the outage ("HMI Off", then "Log Off" for "Power
     * cut") come only once it is opened again after more than a minute (user, 2026-11-20): the app is watched staying
     * down for the whole time.
     */
    @When("the HMI app stays closed for {int} minutes")
    public void theHmiAppStaysClosedForMinutes(int minutes) {
        long until = System.currentTimeMillis() + minutes * 60_000L;
        Object stillDown = utilities.ElementUtils.waitFor("the HMI app to stay closed for " + minutes + " minutes", java.time.Duration.ofSeconds(minutes * 60L + 30),
                java.time.Duration.ofSeconds(5), () -> {
                    Assert.assertEquals(HmiDevice.get().appPid(), 0, "The HMI app came back by itself while it should stay closed");
                    return System.currentTimeMillis() >= until ? Boolean.TRUE : null;
                });
        Assert.assertNotNull(stillDown, "The HMI app did not stay closed for " + minutes + " minutes");
    }

    @When("the HMI app is started again")
    public void theHmiAppIsStartedAgain() {
        HmiDevice.get().startApp();
    }

    /** "HMI Off" comes once the HMI has been silent for over a minute (user, 2026-11-20): waited for up to the given minutes. */
    @Then("the customer app machine status should change to {string} within {int} minutes")
    public void theCustomerAppMachineStatusShouldChangeToWithinMinutes(String statusRaw, int minutes) {
        String status = HmiRunData.resolve(statusRaw);
        showInformation();
        pageObject.insights.machines.MachineInformationPage.StatusCard card = info().waitForStatus(status, minutes * 60);
        Assert.assertEquals(card.status(), status, "Customer app machine view: status after " + minutes + " minutes (card " + card + ")");
    }

    // ═══════════════════════════════════════════════════════
    //  DATE BOUNDARIES AND THE EMPTY DAY
    // ═══════════════════════════════════════════════════════

    private String wheelAfterPastToday;

    @When("User picks the same day a year ago in the Downtime Summary's date picker")
    public void userPicksTheSameDayAYearAgoInTheDowntimeSummarysDatePicker() {
        page().pickDate(shiftDay("today").minusYears(1));
        forgetTheDay();
    }

    @Then("the Downtime Summary range should run over the same day a year ago")
    public void theDowntimeSummaryRangeShouldRunOverTheSameDayAYearAgo() {
        Matcher m = page().rangeParts();
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd MMM yy", Locale.ENGLISH);
        LocalDate start = shiftDay("today").minusYears(1);
        Assert.assertEquals(LocalDate.parse(m.group(1), f), start, "Downtime Summary range " + page().range() + ": the start day");
        Assert.assertEquals(LocalDate.parse(m.group(3), f), start.plusDays(1), "Downtime Summary range " + page().range() + ": the end day");
    }

    @Then("the Downtime Summary should show {string} with no status card, shift chip, hour chart or session")
    public void theDowntimeSummaryShouldShowWithNoStatusCardShiftChipHourChartOrSession(String note) {
        Assert.assertEquals(note, DowntimeSummaryPage.NO_SESSIONS, "the feature's empty-day note and the page's");
        DowntimeSummaryPage.Body body = page().body();
        Assert.assertTrue(body.noSessionsNote(), "Downtime Summary " + page().range() + ": no \"" + note + "\" on an empty day; the screen shows " + body);
        Assert.assertEquals(body.statusCards(), 0, "Downtime Summary " + page().range() + ": status cards on an empty day (" + body + ")");
        Assert.assertEquals(body.shiftChips(), 0, "Downtime Summary " + page().range() + ": shift chips on an empty day (" + body + ")");
        Assert.assertFalse(body.hourChart(), "Downtime Summary " + page().range() + ": an hour chart on an empty day (" + body + ")");
        Assert.assertEquals(body.sessionCards(), 0, "Downtime Summary " + page().range() + ": session cards on an empty day (" + body + ")");
    }

    @When("User turns the Downtime Summary's day wheel one day past today and confirms")
    public void userTurnsTheDayWheelOneDayPastTodayAndConfirms() {
        wheelAfterPastToday = page().dayWheelOnePastSelected();
        System.out.println("[App] the date wheels after a turn past today: " + wheelAfterPastToday);
        forgetTheDay();
    }

    @Then("the day wheel should have stayed on today")
    public void theDayWheelShouldHaveStayedOnToday() {
        LocalDate today = LocalDate.now();
        String expected = today.getMonth().getDisplayName(java.time.format.TextStyle.FULL, Locale.ENGLISH) + " " + today.getDayOfMonth() + " " + today.getYear();
        Assert.assertEquals(wheelAfterPastToday, expected, "Select Date: a day after today should not be chosen - the wheels should come back to today");
    }

    /** The calendar's today: the latest day the wheel allows (before 08:00 it is a shift day still to come). */
    @Then("the Downtime Summary range should start on today's date")
    public void theDowntimeSummaryRangeShouldStartOnTodaysDate() {
        LocalDate start = LocalDate.parse(page().rangeParts().group(1), DateTimeFormatter.ofPattern("dd MMM yy", Locale.ENGLISH));
        Assert.assertEquals(start, LocalDate.now(), "Downtime Summary range " + page().range() + ": the start day after the wheel settled");
    }

    @Then("the Downtime Summary should list the live session at the top")
    public void theDowntimeSummaryShouldListTheLiveSessionAtTheTop() {
        List<Session> all = dayRead();
        Session newest = all.get(all.size() - 1);
        Assert.assertTrue(newest.live(), "Downtime Summary " + page().range() + ": the newest session should be the live one (\"In Progress\"), but it is " + newest.label());
        Assert.assertEquals(all.stream().filter(Session::live).count(), 1L, "Downtime Summary " + page().range() + ": live sessions listed "
                + all.stream().filter(Session::live).map(Session::label).toList());
    }

    // ═══════════════════════════════════════════════════════
    //  EVERY CARD COMPLETE, MIDNIGHT, SHEET AGAINST CARD
    // ═══════════════════════════════════════════════════════

    @Then("every session card of the day should show its number, start, end, status and duration")
    public void everySessionCardOfTheDayShouldShowItsNumberStartEndStatusAndDuration() {
        List<String> bad = new ArrayList<>();
        for (Session s : dayRead()) {
            List<String> missing = new ArrayList<>();
            if (!s.id().matches("\\d+") && !(s.live() && s.id().equals("Live"))) missing.add("number (\"" + s.id() + "\")");
            if (!s.start().matches("\\d{2}:\\d{2}")) missing.add("start");
            if (!s.live() && !s.end().matches("\\d{2}:\\d{2}")) missing.add("end");
            if (s.status().isBlank()) missing.add("status");
            if (!s.duration().matches("(\\d+h ?)?(\\d+m ?)?(\\d+s)?") || s.duration().isBlank()) missing.add("duration (\"" + s.duration() + "\")");
            if (!missing.isEmpty()) bad.add(s.label() + " lacks " + missing);
        }
        Assert.assertTrue(bad.isEmpty(), "Downtime Summary " + page().range() + ": session cards missing information:\n  " + String.join("\n  ", bad));
    }

    @Then("every Stopped session of the day should show its actual reason")
    public void everyStoppedSessionOfTheDayShouldShowItsActualReason() {
        List<String> bad = new ArrayList<>();
        for (Session s : dayRead()) {
            if (!s.status().equals("Stopped") || s.live()) continue;
            // the card reads "Actual Reason : Band feed", and "Authorized Reason : ..." once the stop is authorized; the
            // parser keeps "Actual" / "Authorized" as the label
            boolean labelled = s.reasonLabel().startsWith("Actual") || s.reasonLabel().startsWith("Authorized");
            if (!labelled || s.reason().isBlank()) bad.add(s.label() + " reads \"" + s.reasonLabel() + ": " + s.reason() + "\"");
        }
        Assert.assertTrue(bad.isEmpty(), "Downtime Summary " + page().range() + ": Stopped sessions without an actual reason:\n  " + String.join("\n  ", bad));
    }

    /** The sessions cover the day without a break, so one of them holds midnight: it runs through it or starts on it. */
    @Then("exactly one session of the day should hold midnight, lasting across it")
    public void exactlyOneSessionOfTheDayShouldHoldMidnight() {
        String rangeStart = page().rangeStart();
        int midnight = DowntimeSessions.minuteInRange("00:00", rangeStart);
        List<Session> holding = new ArrayList<>();
        for (Session s : dayRead()) {
            int a = DowntimeSessions.minuteInRange(s.start(), rangeStart), b = s.live() ? 24 * 60 : DowntimeSessions.minuteInRange(s.end(), rangeStart);
            if (a == midnight || (a < midnight && b >= midnight)) holding.add(s);
        }
        Assert.assertEquals(holding.size(), 1, "Downtime Summary " + page().range() + ": sessions holding midnight " + holding.stream().map(Session::label).toList());
        Session s = holding.get(0);
        List<String> wrong = DowntimeSessions.durationMismatches(List.of(s), rangeStart);
        Assert.assertTrue(wrong.isEmpty(), "Downtime Summary " + page().range() + ": the session across midnight, " + wrong);
    }

    /**
     * The statuses whose cards open a sheet - those the Details tab's dropdown offers. A tap on a Log Off or an Idle
     * card opens nothing (2026-11-21, checked by hand: Live Log Off, Idle #1214 none, Waiting #1101 a sheet).
     */
    private static final List<String> SHEET_STATUSES = List.of("Setup", "Running", "Waiting", "Stopped", "Maintenance", "Bypass");

    /** The newest finished session of each status with a sheet the day has: its sheet against its card. */
    @Then("the sheet of the newest finished session of each status with a sheet should repeat its card")
    public void theSheetOfTheNewestFinishedSessionOfEachStatusShouldRepeatItsCard() {
        Map<String, Session> newest = new java.util.LinkedHashMap<>();
        for (Session s : dayRead()) if (!s.live() && SHEET_STATUSES.contains(s.status())) newest.put(s.status(), s);
        Assert.assertFalse(newest.isEmpty(), "Downtime Summary " + page().range() + ": no finished session to open");
        List<String> bad = new ArrayList<>();
        for (Session s : newest.values()) {
            page().openDetails(s);
            Details d = page().details();
            page().closeDetails();
            if (!d.status().equals(s.status())) bad.add(s.label() + ": the sheet's status reads \"" + d.status() + "\"");
            if (!d.id().equals(s.id())) bad.add(s.label() + ": the sheet's number reads \"" + d.id() + "\"");
            if (!d.start().endsWith(" " + s.start())) bad.add(s.label() + ": the sheet's start reads \"" + d.start() + "\"");
            if (!d.end().endsWith(" " + s.end())) bad.add(s.label() + ": the sheet's end reads \"" + d.end() + "\"");
            if (!d.duration().equals(s.duration())) bad.add(s.label() + ": the sheet's duration reads \"" + d.duration() + "\"");
            if (s.status().equals("Stopped") && s.reasonLabel().startsWith("Actual") && !s.reason().equals(d.reasons().getOrDefault("Actual", ""))) {
                bad.add(s.label() + ": the card's actual reason \"" + s.reason() + "\", the sheet's \"" + d.reasons().getOrDefault("Actual", "") + "\"");
            }
        }
        Assert.assertTrue(bad.isEmpty(), "Downtime Summary " + page().range() + ": sheets that differ from their cards:\n  " + String.join("\n  ", bad));
    }

    /** The newest finished session of each of the two statuses the day has (one of them at least) is tapped. */
    @Then("the cards of {string} and {string} sessions should open no sheet")
    public void theCardsOfSessionsShouldOpenNoSheet(String a, String b) {
        List<String> opened = new ArrayList<>(), tapped = new ArrayList<>(), absent = new ArrayList<>();
        for (String status : List.of(a, b)) {
            Session newest = null;
            for (Session s : dayRead()) if (s.status().equals(status) && !s.live()) newest = s;
            if (newest == null) {
                absent.add(status);
                continue;
            }
            tapped.add(newest.label());
            if (page().opensSheetOnTap(newest)) opened.add(newest.label());
        }
        Assert.assertFalse(tapped.isEmpty(), "Downtime Summary " + page().range() + ": no finished " + a + " or " + b + " session to tap");
        if (!absent.isEmpty()) System.out.println("[App] Downtime Summary " + page().range() + ": no finished " + absent + " session that day; tapped " + tapped);
        Assert.assertTrue(opened.isEmpty(), "Downtime Summary: a tap opened a sheet for " + opened + " - " + a + " and " + b + " sessions have none");
    }

    // ═══════════════════════════════════════════════════════
    //  EVERY MACHINE'S YESTERDAY (the machine dropdown)
    // ═══════════════════════════════════════════════════════

    /** Machine by machine: its name, the sessions read, and what failed (empty when it passed). */
    private record MachineDay(String machine, String range, int sessions, String note, List<String> failures) {
        boolean passed() {
            return failures.isEmpty();
        }
    }

    private final List<MachineDay> machineDays = new ArrayList<>();

    /**
     * Every machine the title's dropdown offers - read from the app, so a new machine is checked without a change here -
     * then for each: switched to, yesterday picked, the default Running and Stopped cards unselected, the whole day read
     * from the bottom up, and the yesterday checks run. A failing check is noted against its machine and the next check
     * still runs; the Then step fails with every machine's result.
     */
    @When("User checks yesterday's Downtime Summary of every machine the machine dropdown offers")
    public void userChecksYesterdaysDowntimeSummaryOfEveryMachine() {
        // the machine on screen first; the dropdown may list it too (2026-11-21)
        LinkedHashSet<String> offered = new LinkedHashSet<>();
        offered.add(page().machineTitle());
        offered.addAll(page().offeredMachines());
        List<String> machines = new ArrayList<>(offered);
        System.out.println("[App] machines to check: " + machines.size() + " " + machines);
        Set<String> previousKeys = Set.of();
        String previousMachine = "";
        for (String machine : machines) {
            List<String> failures = new ArrayList<>();
            String note = "";
            int count = 0;
            String range = "";
            try {
                if (!page().machineTitle().equals(machine)) page().switchMachine(machine);
                page().pickDate(shiftDay("yesterday"));
                forgetTheDay();
                range = page().range();
                check(failures, "the title", () -> Assert.assertEquals(page().machineTitle(), machine, "the title after switching"));
                check(failures, "yesterday's range", () -> theDowntimeSummaryRangeShouldRunOverTheShiftDay("yesterday"));
                DowntimeSummaryPage.Body body = page().body();
                if (body.noSessionsNote()) {
                    note = "no sessions yesterday";
                    check(failures, "the empty day", () -> theDowntimeSummaryShouldShowWithNoStatusCardShiftChipHourChartOrSession(DowntimeSummaryPage.NO_SESSIONS));
                } else {
                    Map<String, Tile> now = page().tiles();
                    for (String status : List.of("Running", "Stopped")) {
                        if (now.containsKey(status) && now.get(status).selected()) page().toggle(status);
                    }
                    tiles = page().tiles();
                    userReadsEverySessionOfTheDayInTheDowntimeSummary();
                    count = day.size();
                    Set<String> keys = day.stream().map(Session::key).collect(Collectors.toSet());
                    if (!previousKeys.isEmpty()) {
                        Set<String> carried = new LinkedHashSet<>(keys);
                        carried.retainAll(previousKeys);
                        String from = previousMachine;
                        check(failures, "no sessions of the machine before", () -> Assert.assertTrue(carried.isEmpty(),
                                "sessions of " + from + " also listed for " + machine + ": " + carried));
                    }
                    previousKeys = keys;
                    check(failures, "order from the bottom up", this::theSessionsOfTheDayShouldRunFromTheOldestAtTheBottom);
                    check(failures, "starts at the range start", this::theOldestSessionOfTheDayShouldStartAtTheStartOfTheDowntimeSummaryRange);
                    check(failures, "ends at the range end", this::theNewestSessionOfTheDayShouldEndAtTheEndOfTheRange);
                    check(failures, "no gap or overlap", this::everySessionOfTheDayShouldStartAtTheMinuteTheSessionBelowItEnded);
                    check(failures, "24 hours", this::theSessionsOfTheDayShouldAddUpTo24Hours);
                    check(failures, "start to end = duration", this::eachSessionOfTheDayShouldLastFromItsStartToItsEnd);
                    check(failures, "card information", this::everySessionCardOfTheDayShouldShowItsNumberStartEndStatusAndDuration);
                    for (Tile t : tiles.values()) {
                        check(failures, "the " + t.status() + " card", () -> theStatusCardShouldShowTheTotalDurationOfTheDaysSessionsOfThatStatus(t.status()));
                    }
                    check(failures, "the cards together", this::theStatusCardsTogetherShouldShowTheTotalDurationOfEverySessionOfTheDay);
                    check(failures, "the percentages", this::eachStatusCardsPercentageShouldBeItsShareOfTheDaysTotal);
                }
            } catch (RuntimeException | AssertionError e) {
                failures.add("could not be read: " + String.valueOf(e.getMessage()).split("\n")[0]);
                // the next machine starts from the Summary: a sheet the failure left open is closed
                try {
                    page().closeMachineSheetIfOpen();
                } catch (RuntimeException stillOpen) {
                    failures.add("the machine dropdown could not be closed: " + stillOpen.getMessage());
                }
            }
            MachineDay result = new MachineDay(machine, range, count, note, failures);
            machineDays.add(result);
            System.out.println("[App] " + (result.passed() ? "PASS" : "FAIL") + " " + machine + " - " + range + " - " + count + " sessions"
                    + (note.isEmpty() ? "" : " (" + note + ")") + (failures.isEmpty() ? "" : "\n    " + String.join("\n    ", failures)));
            previousMachine = machine;
        }
    }

    private static void check(List<String> failures, String what, Runnable check) {
        try {
            check.run();
        } catch (AssertionError | RuntimeException e) {
            failures.add(what + ": " + String.valueOf(e.getMessage()).replace("\n", " ").replaceAll(" +", " "));
        }
    }

    @Then("every machine's yesterday should be complete and add up, machine by machine")
    public void everyMachinesYesterdayShouldBeCompleteAndAddUp() {
        Assert.assertFalse(machineDays.isEmpty(), "no machine was checked");
        StringBuilder report = new StringBuilder("Machine | Range | Sessions | Result\n");
        for (MachineDay m : machineDays) {
            report.append(m.machine()).append(" | ").append(m.range()).append(" | ").append(m.sessions()).append(m.note().isEmpty() ? "" : " (" + m.note() + ")")
                    .append(" | ").append(m.passed() ? "PASS" : "FAIL: " + String.join("; ", m.failures())).append('\n');
        }
        long failed = machineDays.stream().filter(m -> !m.passed()).count();
        String text = machineDays.size() + " machines, " + (machineDays.size() - failed) + " passed, " + failed + " failed\n" + report;
        System.out.println("[App] yesterday's Downtime Summary, machine by machine:\n" + text);
        io.qameta.allure.Allure.addAttachment("Yesterday's Downtime Summary, machine by machine", "text/plain", text);
        Assert.assertEquals(failed, 0L, "Yesterday's Downtime Summary failed on " + failed + " of " + machineDays.size() + " machines:\n" + text);
    }
}
