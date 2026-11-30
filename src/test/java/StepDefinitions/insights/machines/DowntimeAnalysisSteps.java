package StepDefinitions.insights.machines;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.testng.Assert;

import hooks.AppHooks;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pageObject.insights.machines.DowntimeAnalysisPage;
import pageObject.insights.machines.DowntimeAnalysisPage.Figure;
import pageObject.insights.machines.DowntimeAnalysisPage.Highlight;
import pageObject.insights.machines.DowntimeSessions;
import pageObject.insights.machines.DowntimeSessions.Session;
import pageObject.insights.machines.DowntimeSummaryPage.Tile;

/**
 * The Downtime Analysis tab (downtimeAnalysis/DowntimeAnalysis.feature): its figures against the Summary's status cards
 * and sessions of the same day, MTBF and MTTR from the sessions, the highlights of each card from the sessions behind
 * it. The Summary's data comes from DowntimeSessionSteps (the same scenario).
 */
public class DowntimeAnalysisSteps {

    private final DowntimeSessionSteps summary;
    private DowntimeAnalysisPage page;

    public DowntimeAnalysisSteps(DowntimeSessionSteps summary) {
        this.summary = summary;
    }

    private DowntimeAnalysisPage page() {
        if (page == null || !page.isOn(AppHooks.getDriver())) page = new DowntimeAnalysisPage(AppHooks.getDriver());
        return page;
    }

    @When("User opens the Analysis tab of the Downtime Summary")
    public void userOpensTheAnalysisTabOfTheDowntimeSummary() {
        page = new DowntimeAnalysisPage(AppHooks.getDriver());
        page.openFromTabs();
    }

    @Then("the Downtime Analysis path should read {string}, {string}, {string} and {string}")
    public void theDowntimeAnalysisPathShouldRead(String a, String b, String c, String d) {
        Assert.assertEquals(page().breadcrumb(), String.join(" > ", a, b, c, d), "Downtime Analysis: the path at its top");
    }

    @Then("the Downtime Analysis should put up no error alert")
    public void theDowntimeAnalysisShouldPutUpNoErrorAlert() {
        Assert.assertTrue(page().alerts().isEmpty(), "Downtime Analysis " + page().range() + ": the screen put up " + page().alerts());
    }

    @Then("the Downtime Analysis range should be the range the Downtime Summary showed")
    public void theDowntimeAnalysisRangeShouldBeTheSummarys() {
        Assert.assertEquals(page().range(), summary.summaryRange(), "Downtime Analysis: its Selected Range against the Summary's");
    }

    @Then("the Downtime Analysis Total Hrs should be the length of its range")
    public void theDowntimeAnalysisTotalHrsShouldBeTheLengthOfItsRange() {
        String[] parts = page().range().split(" to ");
        int start = DowntimeSessions.minuteOfDay(parts[0].substring(parts[0].length() - 5));
        int end = DowntimeSessions.minuteOfDay(parts[1].substring(parts[1].length() - 5));
        int days = (int) java.time.temporal.ChronoUnit.DAYS.between(page().rangeStartDay(), page().rangeEndDay());
        int minutes = days * 24 * 60 + end - start;
        String expected = (minutes / 60) + "h " + (minutes % 60) + "m";
        Assert.assertEquals(page().totalHours(), expected, "Downtime Analysis " + page().range() + ": Total Hrs");
    }

    /** Each status the Analysis shows against the Summary's card of that status (same day, same rounding). */
    @Then("every status figure of the Downtime Analysis should read as the Summary's status card")
    public void everyStatusFigureShouldReadAsTheSummarysStatusCard() {
        Map<String, Figure> figures = page().figures();
        Map<String, Tile> cards = summary.summaryTiles();
        List<String> problems = new ArrayList<>();
        for (Tile t : cards.values()) {
            Figure f = figures.get(t.status());
            if (f == null) problems.add(t.status() + ": a Summary card (" + t.duration() + ") but no Analysis figure");
            else if (!f.duration().equals(t.duration()) || !f.percent().equals(t.percent())) {
                problems.add(t.status() + ": Analysis " + f.percent() + " " + f.duration() + ", Summary " + t.percent() + " " + t.duration());
            }
        }
        for (Figure f : figures.values()) {
            if (!cards.containsKey(f.status()) && f.seconds() > 0) problems.add(f.status() + ": Analysis " + f.duration() + " but no Summary card");
        }
        Assert.assertTrue(problems.isEmpty(), "Downtime Analysis " + page().range() + " against the Summary's cards:\n  " + String.join("\n  ", problems));
    }

    /**
     * Each status figure against the Summary's finished sessions of that status - the Analysis says "Live session data is
     * not considered". A figure without seconds ("6h 9m") is compared by the minute.
     */
    @Then("every status figure of the Downtime Analysis should add up the Summary's finished sessions of that status")
    public void everyStatusFigureShouldAddUpTheFinishedSessions() {
        Map<String, Figure> figures = page().figures();
        List<Session> sessions = summary.summarySessions();
        List<String> problems = new ArrayList<>();
        for (Figure f : figures.values()) {
            int finished = sessions.stream().filter(s -> s.status().equals(f.status()) && !s.live()).mapToInt(Session::seconds).sum();
            if (!DowntimeSessions.cardShows(f.duration(), finished)) {
                int live = sessions.stream().filter(s -> s.status().equals(f.status()) && s.live()).mapToInt(Session::seconds).sum();
                problems.add(f.status() + ": Analysis " + f.duration() + ", finished sessions " + DowntimeSessions.text(finished)
                        + (live > 0 ? " (with the live one " + DowntimeSessions.text(finished + live) + ")" : ""));
            }
        }
        Assert.assertTrue(problems.isEmpty(), "Downtime Analysis " + page().range() + " against the Summary's finished sessions:\n  " + String.join("\n  ", problems));
    }

    /** MTTR = the Stopped time per stop; MTBF = the Running time per stop (20 Nov: 26m 26s / 12 = 2m 12s, 10m 3s / 12 = 50s). */
    @Then("the Downtime Analysis MTTR should be the Stopped time per stop and MTBF the Running time per stop")
    public void theMttrAndMtbfShouldFollowTheSessions() {
        List<Session> sessions = summary.summarySessions();
        List<Session> stops = sessions.stream().filter(s -> s.status().equals("Stopped") && !s.live()).toList();
        int stopped = stops.stream().mapToInt(Session::seconds).sum();
        int running = sessions.stream().filter(s -> s.status().equals("Running") && !s.live()).mapToInt(Session::seconds).sum();
        Map<String, String> shown = page().mtbfMttr();
        String mttr = DowntimeSessions.text(stops.isEmpty() ? 0 : stopped / stops.size());
        String mtbf = DowntimeSessions.text(stops.isEmpty() ? 0 : running / stops.size());
        Assert.assertEquals(shown.get("MTTR"), mttr, "Downtime Analysis " + page().range() + ": MTTR (Stopped " + DowntimeSessions.text(stopped) + " over " + stops.size() + " stops)");
        Assert.assertEquals(shown.get("MTBF"), mtbf, "Downtime Analysis " + page().range() + ": MTBF (Running " + DowntimeSessions.text(running) + " over " + stops.size() + " stops)");
    }

    /**
     * The card's highlights against the Summary's sessions of that status: the top value of each category the cards
     * show (Reason and Product for Stopped, Product Setup Type and Product for Setup, Product for Running and Bypass) is
     * the one with the most time, with that time and its share of the status; every tile's share is its time over the
     * status total.
     */
    @Then("the {string} highlights of the Downtime Analysis should follow the Summary's sessions of that status")
    public void theHighlightsShouldFollowTheSessions(String status) {
        page().pickCard(status);
        List<Highlight> tiles = page().highlights();
        Assert.assertFalse(tiles.isEmpty(), "Downtime Analysis: no " + status + " highlights");
        List<Session> sessions = summary.summarySessions().stream().filter(s -> s.status().equals(status) && !s.live()).toList();
        int total = sessions.stream().mapToInt(Session::seconds).sum();
        Map<String, Function<Session, String>> derivable = new LinkedHashMap<>();
        derivable.put("Reason", Session::reason);
        derivable.put("Product", Session::product);
        // the Setup card reads "PSType_1035 (7m 4s)": the setup type, then its planned time in brackets
        derivable.put("Product Setup Type", s -> s.setupType().replaceFirst("\\s*\\([^)]*\\)\\s*$", "").trim());
        List<String> problems = new ArrayList<>();
        for (Highlight h : tiles) {
            double share = total == 0 ? 0 : 100.0 * h.seconds() / total;
            if (Math.abs(share - h.percentValue()) > 0.1) problems.add(h.category() + " " + h.value() + ": " + h.duration() + " of " + DowntimeSessions.text(total) + " is " + String.format("%.2f", share) + "%, it reads " + h.percent());
            Function<Session, String> key = derivable.get(h.category());
            if (key == null) continue;
            Map<String, Integer> byValue = new LinkedHashMap<>();
            for (Session s : sessions) byValue.merge(key.apply(s), s.seconds(), Integer::sum);
            Map.Entry<String, Integer> top = byValue.entrySet().stream().max(Map.Entry.comparingByValue()).orElse(null);
            if (top == null) continue;
            if (!top.getKey().equals(h.value())) problems.add(h.category() + ": the tile names \"" + h.value() + "\", the sessions' top is \"" + top.getKey() + "\" (" + DowntimeSessions.text(top.getValue()) + ")");
            int shownValue = byValue.getOrDefault(h.value(), -1);
            if (shownValue != h.seconds()) problems.add(h.category() + " " + h.value() + ": the tile reads " + h.duration() + ", its sessions add up to " + DowntimeSessions.text(Math.max(shownValue, 0)));
        }
        Assert.assertTrue(problems.isEmpty(), "Downtime Analysis " + page().range() + ", " + status + " highlights " + tiles + ":\n  " + String.join("\n  ", problems));
    }

    /** Every card the Analysis shows with time on it (Setup, Running, Stopped, Bypass - read from the app), one by one. */
    @Then("the highlights of every card of the Downtime Analysis should follow the Summary's sessions of its status")
    public void theHighlightsOfEveryCardShouldFollowTheSessions() {
        List<String> withTime = new ArrayList<>();
        for (Figure f : page().figures().values()) {
            if (List.of("Setup", "Running", "Stopped", "Bypass").contains(f.status()) && f.seconds() > 0) withTime.add(f.status());
        }
        if (withTime.isEmpty()) {
            // a day with no Setup, Running, Stopped or Bypass time (2026-11-22: 21 Nov, the machine not used): no card
            // has highlights to open, and the Summary must agree that no session of those statuses has time
            List<String> timed = summary.summarySessions().stream()
                    .filter(s -> List.of("Setup", "Running", "Stopped", "Bypass").contains(s.status()) && !s.live() && s.seconds() > 0)
                    .map(Session::label).toList();
            Assert.assertTrue(timed.isEmpty(), "Downtime Analysis " + page().range() + ": no Setup, Running, Stopped or Bypass card has time, but the Summary has " + timed);
            System.out.println("[App] Downtime Analysis " + page().range() + ": no Setup, Running, Stopped or Bypass time, so no highlights to check (the Summary agrees)");
            return;
        }
        List<String> problems = new ArrayList<>();
        for (String status : withTime) {
            try {
                theHighlightsShouldFollowTheSessions(status);
            } catch (AssertionError | RuntimeException e) {
                problems.add(e.getMessage());
            }
        }
        Assert.assertTrue(problems.isEmpty(), String.join(System.lineSeparator(), problems));
    }

    @Then("the Downtime Analysis range should run over {word}'s shift day")
    public void theDowntimeAnalysisRangeShouldRunOverTheShiftDay(String name) {
        java.time.LocalDate start = summary.shiftDay(name);
        Assert.assertEquals(page().rangeStartDay(), start, "Downtime Analysis range " + page().range() + ": the start day");
        Assert.assertEquals(page().rangeEndDay(), start.plusDays(1), "Downtime Analysis range " + page().range() + ": the end day");
    }

    /** The day the Summary shows, as a custom one-day range ("Custom", the day tapped as start and end). */
    @When("User picks the Downtime Summary's day as a custom range in the Downtime Analysis")
    public void userPicksTheSummarysDayAsACustomRange() {
        page().pickCustomDay(summary.summaryDay());
    }

    @When("User picks the {string} range in the Downtime Analysis")
    public void userPicksTheRangeInTheDowntimeAnalysis(String chip) {
        page().pickRangePreset(chip);
    }
}
