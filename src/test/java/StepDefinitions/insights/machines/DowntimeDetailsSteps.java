package StepDefinitions.insights.machines;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.testng.Assert;

import hooks.AppHooks;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pageObject.insights.machines.DowntimeDetailsPage;
import pageObject.insights.machines.DowntimeDetailsPage.Event;
import pageObject.insights.machines.DowntimeSessions;
import pageObject.insights.machines.DowntimeSessions.Session;

/**
 * The Downtime Details tab (downtimeDetails/DowntimeDetails.feature): its screen, its status dropdown, its event list
 * against the Summary's sessions of the same day, its date ranges and filters. The Summary's sessions come from
 * DowntimeSessionSteps (the same scenario, picocontainer).
 */
public class DowntimeDetailsSteps {

    private final DowntimeSessionSteps summary;
    private DowntimeDetailsPage page;

    public DowntimeDetailsSteps(DowntimeSessionSteps summary) {
        this.summary = summary;
    }

    private DowntimeDetailsPage page() {
        if (page == null || !page.isOn(AppHooks.getDriver())) page = new DowntimeDetailsPage(AppHooks.getDriver());
        return page;
    }

    // ═══════════════════════════════════════════════════════
    //  THE SCREEN
    // ═══════════════════════════════════════════════════════

    @When("User opens the Details tab of the Downtime Summary")
    public void userOpensTheDetailsTabOfTheDowntimeSummary() {
        page().openFromTabs();
    }

    @Then("the Downtime Details path should read {string}, {string}, {string} and {string}")
    public void theDowntimeDetailsPathShouldRead(String a, String b, String c, String d) {
        Assert.assertEquals(page().breadcrumb(), String.join(" > ", a, b, c, d), "Downtime Details: the path at its top");
    }

    @Then("the Downtime Details range should be the range the Downtime Summary showed")
    public void theDowntimeDetailsRangeShouldBeTheSummarys() {
        Assert.assertFalse(summary.summaryRange().isBlank(), "the Summary's range was not noted before the Details opened");
        Assert.assertEquals(page().range(), summary.summaryRange(), "Downtime Details: its Selected Range against the Summary's");
    }

    @Then("the Downtime Details status dropdown should show {string}")
    public void theDowntimeDetailsStatusDropdownShouldShow(String status) {
        Assert.assertEquals(page().status(), status, "Downtime Details: the status dropdown");
    }

    @Then("the Downtime Details status dropdown should offer {string}, {string}, {string}, {string}, {string} and {string}")
    public void theDowntimeDetailsStatusDropdownShouldOffer(String a, String b, String c, String d, String e, String f) {
        Assert.assertEquals(page().statusOptions(), List.of(a, b, c, d, e, f), "Downtime Details: the status dropdown's options, top to bottom");
    }

    @Then("the Downtime Details should show the note {string}")
    public void theDowntimeDetailsShouldShowTheNote(String note) {
        Assert.assertTrue(page().shows(note), "Downtime Details: no note \"" + note + "\". On screen: " + page().range());
    }

    // ═══════════════════════════════════════════════════════
    //  THE EVENTS AGAINST THE SUMMARY
    // ═══════════════════════════════════════════════════════

    /**
     * Every status the dropdown offers (read from the app), one by one: its "Event List" count and its cards against the
     * Summary's finished sessions of that status (a live session is not considered) - number, start, end, duration.
     */
    @Then("every status of the Details dropdown should list exactly the Summary's finished sessions of that status")
    public void everyStatusOfTheDetailsDropdownShouldListTheSummarysFinishedSessions() {
        List<Session> sessions = summary.summarySessions();
        List<String> problems = new ArrayList<>();
        StringBuilder report = new StringBuilder();
        for (String status : page().statusOptions()) {
            page().pickStatus(status);
            int count = page().eventCount();
            boolean emptyNote = page().shows(DowntimeDetailsPage.NO_EVENTS);
            List<Event> events = page().events();
            Map<String, Session> expected = new LinkedHashMap<>();
            for (Session s : sessions) if (s.status().equals(status) && !s.live()) expected.put(s.id(), s);
            report.append(status).append(": ").append(events.size()).append(" events, count ").append(count)
                    .append(", Summary ").append(expected.size()).append('\n');
            if (count != events.size()) problems.add(status + ": \"Event List\" reads " + count + " but " + events.size() + " cards are listed");
            if (events.isEmpty() != emptyNote) problems.add(status + ": " + events.size() + " cards, \"" + DowntimeDetailsPage.NO_EVENTS + "\" shown " + emptyNote);
            Map<String, Event> listed = new LinkedHashMap<>();
            for (Event e : events) {
                if (listed.put(e.id(), e) != null) problems.add(status + ": #" + e.id() + " listed twice");
            }
            for (Session s : expected.values()) {
                Event e = listed.get(s.id());
                if (e == null) {
                    problems.add(status + ": the Summary's " + s.label() + " is not in the Details");
                    continue;
                }
                if (!e.start().equals(s.start()) || !e.end().equals(s.end())) problems.add(status + " #" + s.id() + ": Details " + e.start() + "-" + e.end() + ", Summary " + s.start() + "-" + s.end());
                if (!e.duration().equals(s.duration())) problems.add(status + " #" + s.id() + ": Details " + e.duration() + ", Summary " + s.duration());
            }
            for (Event e : events) {
                if (!expected.containsKey(e.id())) problems.add(status + ": the Details' " + e.label() + " is not a finished " + status + " session of the Summary");
            }
        }
        System.out.println("[App] Downtime Details against the Summary " + summary.summaryRange() + ":\n" + report);
        Assert.assertTrue(problems.isEmpty(), "Downtime Details " + page().range() + " against the Summary:\n  " + String.join("\n  ", problems) + "\n" + report);
    }

    // ═══════════════════════════════════════════════════════
    //  DATE RANGES
    // ═══════════════════════════════════════════════════════

    @When("User picks the {string} range in the Downtime Details filters")
    public void userPicksTheRangeInTheDowntimeDetailsFilters(String chip) {
        page().pickRangePreset(chip);
        lastPreset = chip;
    }

    @Then("the Downtime Details range should run over {word}'s shift day")
    public void theDowntimeDetailsRangeShouldRunOverTheShiftDay(String name) {
        LocalDate start = summary.shiftDay(name);
        Assert.assertEquals(page().rangeStartDay(), start, "Downtime Details range " + page().range() + ": the start day");
        Assert.assertEquals(page().rangeEndDay(), start.plusDays(1), "Downtime Details range " + page().range() + ": the end day");
        String[] parts = page().range().split(" to ");
        Assert.assertEquals(DowntimeSessions.minuteOfDay(parts[1].substring(parts[1].length() - 5)),
                Math.floorMod(DowntimeSessions.minuteOfDay(parts[0].substring(parts[0].length() - 5)) - 1, 24 * 60),
                "Downtime Details range " + page().range() + ": it should end one minute before it starts");
    }

    @When("User picks the same day a year ago as a custom range in the Downtime Details filters")
    public void userPicksTheSameDayAYearAgoAsACustomRange() {
        LocalDate day = summary.shiftDay("today").minusYears(1);
        page().pickCustomRange(day, day);
    }

    @Then("the Downtime Details should show {string} with an Event List of 0")
    public void theDowntimeDetailsShouldShowWithAnEventListOf0(String note) {
        Assert.assertTrue(page().shows(note), "Downtime Details " + page().range() + ": no \"" + note + "\"");
        Assert.assertEquals(page().eventCount(), 0, "Downtime Details " + page().range() + ": the Event List count on an empty range");
    }

    @Then("the Downtime Details custom calendar should not offer tomorrow")
    public void theDowntimeDetailsCustomCalendarShouldNotOfferTomorrow() {
        Assert.assertFalse(page().customCalendarOffers(LocalDate.now().plusDays(1)), "Select Date Range: the Custom calendar offers tomorrow");
        Assert.assertTrue(page().customCalendarOffers(LocalDate.now()), "Select Date Range: the Custom calendar does not offer today");
    }

    // ═══════════════════════════════════════════════════════
    //  FILTERS
    // ═══════════════════════════════════════════════════════

    @When("User picks {string} in the Downtime Details status dropdown")
    public void userPicksInTheDowntimeDetailsStatusDropdown(String status) {
        page().pickStatus(status);
    }

    /**
     * Nothing is named in the feature (user, 2026-11-22: "dont do hardcode keep all dynamic", "data illa andagalu
     * handle madbeku"): the range on screen first (yesterday), then every other preset the app offers, and in each the
     * dropdown's statuses top to bottom, until one lists events (21 Nov had none of any status). Where no range has any
     * event there is nothing to filter: the scenario is skipped with that said - not passed, not failed.
     */
    @When("User picks a range and a status of the Downtime Details that list events, the range on screen first")
    public void userPicksARangeAndAStatusThatListEvents() {
        String first = page().range();
        List<String> ranges = new ArrayList<>(List.of(""));
        String current = currentPreset();
        for (String chip : page().rangePresets(current)) if (!chip.equals(current)) ranges.add(chip);
        List<String> statuses = page().statusOptions();
        List<String> empty = new ArrayList<>();
        for (String chip : ranges) {
            if (!chip.isEmpty()) page().pickRangePreset(chip);
            for (String status : statuses) {
                page().pickStatus(status);
                int events = page().eventCount();
                if (events > 0) {
                    System.out.println("[App] Downtime Details " + page().range() + ": filtering its " + events + " " + status + " events"
                            + (empty.isEmpty() ? "" : " (nothing in " + empty + ")"));
                    return;
                }
            }
            empty.add((chip.isEmpty() ? current : chip) + " " + page().range());
        }
        throw new org.junit.AssumptionViolatedException("No data to filter: Downtime Details lists no event of any status " + statuses
                + " in " + first + " nor in any other range the app offers " + empty);
    }

    /** The preset the scenario put on screen last ("Yesterday" by default). */
    private String currentPreset() {
        return lastPreset == null ? "Yesterday" : lastPreset;
    }

    private String lastPreset;

    /** The filters a Details card names on its face, so each listed event can be checked to name the option picked. */
    private static final List<String> NAMED_ON_THE_CARD = List.of("Operator", "Operator Team", "Shift", "Product");

    /**
     * Every filter the sheet offers for the status and range on screen (read from the app: Stopped has Master Group,
     * Reason, Product, Operator..., Setup has Product Setup Type...), each option of it (with the number it shows)
     * applied alone: the list should hold that many events - each naming the option where the card shows that field -
     * and, for a filter every event has one value of, the options add up to the whole list; Clear All brings it back.
     */
    @Then("each option of every filter of the Downtime Details should list only its own events, as many as it counts")
    public void eachOptionOfEveryFilterShouldListOnlyItsOwnEvents() {
        int all = page().eventCount();
        Assert.assertTrue(all > 0, "Downtime Details " + page().status() + " " + page().range() + ": no events to filter");
        List<String> filters = page().filterNames();
        Assert.assertFalse(filters.isEmpty(), "Downtime Details: the Filters sheet offers no filter");
        List<String> problems = new ArrayList<>();
        StringBuilder report = new StringBuilder();
        for (String filter : filters) {
            Map<String, Integer> options = page().filterOptions(filter);
            report.append(filter).append(": ").append(options).append('\n');
            if (options.isEmpty()) {
                problems.add(filter + ": no option for " + all + " events");
                continue;
            }
            int sum = 0;
            for (Map.Entry<String, Integer> o : options.entrySet()) {
                page().applyFilter(filter, o.getKey());
                List<Event> events = page().events();
                sum += o.getValue();
                if (events.size() != o.getValue()) problems.add(filter + " = " + o.getKey() + ": counts " + o.getValue() + " but " + events.size() + " events are listed");
                if (NAMED_ON_THE_CARD.contains(filter)) {
                    for (Event e : events) {
                        if (e.lines().stream().noneMatch(l -> l.contains(o.getKey()))) problems.add(filter + " = " + o.getKey() + ": " + e.label() + " does not name it " + e.lines());
                    }
                }
                // ticked off again (Clear All would clear the picked date range too)
                page().removeFilter(filter, o.getKey());
                if (page().eventCount() != all) problems.add(filter + " = " + o.getKey() + " ticked off: the Event List reads " + page().eventCount() + ", not " + all + " again");
            }
            if (!filter.equals("Operator") && sum != all) problems.add(filter + ": the options count " + sum + " events in all, the list " + all);
        }
        System.out.println("[App] Downtime Details filters on " + page().status() + " " + page().range() + ":\n" + report);
        Assert.assertEquals(page().eventCount(), all, "Downtime Details: the Event List with every filter ticked off again");
        Assert.assertTrue(problems.isEmpty(), "Downtime Details filters on " + page().status() + " " + page().range() + ":\n  " + String.join("\n  ", problems) + "\n" + report);
    }
}
