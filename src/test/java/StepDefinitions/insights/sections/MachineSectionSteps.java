package StepDefinitions.insights.sections;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import org.testng.Assert;

import StepDefinitions.insights.reports.ReportPopupSteps;
import StepDefinitions.insights.machines.SetupToProductionSteps;
import hooks.AppHooks;
import io.cucumber.java.After;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pageObject.insights.machines.MachineInformationPage;
import pageObject.insights.machines.MachineSectionPage;
import pageObject.insights.machines.MachineSectionPage.Highlight;
import pageObject.insights.machines.MachineSectionPage.HighlightList;
import pageObject.insights.machines.MachineSectionPage.Log;
import pageObject.insights.machines.MachineSectionPage.Option;
import pageObject.insights.machines.MachineSectionPage.SummaryCard;
import pageObject.insights.machines.ProductionPlanControlPlanPage;
import pageObject.insights.machines.ProductionPlanMachineControlPlanPage;
import pageObject.insights.reports.ReportRanges;
import pageObject.insights.reports.ReportsPage;
import utilities.ReportFiles;

/**
 * A machine view section with its own screens - Scrap (Rejection and Production follow): the section on the machine
 * view (today's newest records), its Summary, Details and Analysis, their range, Sort &amp; Filter, Download and Share.
 */
public class MachineSectionSteps {

    private static final DateTimeFormatter SHOWN = DateTimeFormatter.ofPattern("dd MMM yy", Locale.ENGLISH);
    private static final DateTimeFormatter SHOWN_TIME = DateTimeFormatter.ofPattern("dd MMM yy HH:mm", Locale.ENGLISH);

    private final ReportPopupSteps calendar;
    private final Map<String, MachineSectionPage> pages = new LinkedHashMap<>();
    private String sectionCount;
    private List<MachineInformationPage.EntryCard> records = List.of();
    private final Map<String, String> presetRanges = new LinkedHashMap<>();
    private LocalDateTime presetsAt;
    private List<SummaryCard> cards = List.of();
    private List<Log> logs = List.of();
    private String detailsRange;
    private int notedCount = -1;
    private Option ticked;
    private final Map<String, Option> tickedByType = new LinkedHashMap<>();
    /** Per filter option applied alone: "type|option" -> [option count, events or logs shown, names shown]. */
    private final Map<String, Object[]> perOption = new LinkedHashMap<>();
    /** Per sort: "column|direction" -> the values of that column in the order shown. */
    private final Map<String, List<String>> sorted = new LinkedHashMap<>();
    private ReportsPage.Download download;
    private ReportFiles.Content content;
    private ReportsPage.Share share;
    /** Highlight lists opened in this scenario: item -> its list. */
    private final Map<String, HighlightList> highlightLists = new LinkedHashMap<>();
    /** Per filter type of the Details, each option applied alone: type -> option -> scrap rows listed. */
    private final Map<String, Map<String, Long>> rowsPerOption = new LinkedHashMap<>();
    /** The events of a check of the machine's Control Plan, as their toggle-id keys (product_change). */
    private Set<String> controlPlanEvents = Set.of();

    @SuppressWarnings("unused")
    public MachineSectionSteps(AppHooks hooks, ReportPopupSteps calendar) {
        this.calendar = calendar;
    }

    private MachineSectionPage page(String section) {
        MachineSectionPage p = pages.get(section);
        if (p == null || !p.isOn(AppHooks.getDriver())) {
            p = new MachineSectionPage(AppHooks.getDriver(), section);
            pages.put(section, p);
        }
        return p;
    }

    private static String rangeOf(MachineSectionPage p) {
        return p.rangeAndCount()[0];
    }

    private static int summaryCount(MachineSectionPage p) {
        String c = p.rangeAndCount()[1];
        return c.isEmpty() ? -1 : Integer.parseInt(c);
    }

    private static int events(List<SummaryCard> cards) {
        return cards.stream().mapToInt(SummaryCard::events).sum();
    }

    /**
     * After a section scenario: a sheet left open is closed and the dashboard left by its back arrow, so the machine view
     * the next scenario starts from is kept (no walk back to a list).
     */
    /**
     * Before a section scenario: a Scrap / Rejection / Production screen left open (a run stopped half way, a cleanup
     * that could not finish) is left by its own back arrow, its sheets closed first - the Background opens the machine
     * view from the dashboard or the machine view only (2026-11-24: "Account Preferences drawer did not open" on the
     * Scrap Details with a filter applied).
     */
    @io.cucumber.java.Before(value = "@scrap or @rejection or @production", order = 20005)
    public void startFromTheMachineView() {
        List<utilities.ScreenSnapshot.Node> nodes = new MachineSectionPage(AppHooks.getDriver(), "Scrap").snapshotNow();
        for (String section : List.of("Scrap", "Rejection", "Production")) {
            String lower = section.toLowerCase(Locale.ROOT);
            if (nodes.stream().anyMatch(n -> n.id().startsWith(lower + "Dashboard_") || n.id().startsWith(lower + "Filter_")
                    || n.id().startsWith("rangeFilter" + section + "_") || n.id().startsWith(lower + "HighBottomSheet_"))) {
                System.out.println("[MachineSectionSteps] a " + section + " screen was left open - going back to the machine view");
                page(section).leaveToMachineView();
                return;
            }
        }
    }

    @After(value = "@scrap or @rejection or @production", order = 20005)
    public void leaveToTheMachineView() {
        for (MachineSectionPage p : pages.values()) {
            try {
                p.leaveToMachineView();
                AppHooks.keepScreenForNextScenario();
                return;
            } catch (RuntimeException e) {
                System.out.println("[MachineSectionSteps] could not leave the " + p.section() + " screens: " + e.getMessage());
            }
        }
    }

    // ═══════════════════════════════════════════════════════
    //  THE MACHINE VIEW SECTION
    // ═══════════════════════════════════════════════════════

    @When("User scrolls to the {string} section of the machine view")
    public void userScrollsToTheSection(String section) {
        page(section).scrollToSection();
    }

    @Then("the {string} section should show the note {string}")
    public void theSectionShouldShowTheNote(String section, String note) {
        Assert.assertTrue(page(section).sectionLines().contains(note), "Machine view: the \"" + section + "\" section " + page(section).sectionLines() + " should read \"" + note + "\"");
    }

    @Then("the {string} section should show a count")
    public void theSectionShouldShowACount(String section) {
        List<String> lines = page(section).sectionLines();
        Assert.assertTrue(lines.size() > 1 && lines.get(1).matches("\\d+"), "Machine view: the \"" + section + "\" section shows no count after its name: " + lines);
    }

    @When("User clicks the arrow of the {string} section")
    public void userClicksTheArrowOfTheSection(String section) {
        page(section).clickArrow();
    }

    /**
     * The machine view loads its sections when it opens and does not update them while it stays open (25 Nov: Scrap 0
     * on a view open since the morning, Scrap 1 once opened again) - the live records are read from a view just opened.
     */
    @When("User opens the machine view of {string} again from the Machines list")
    public void userOpensTheMachineViewAgain(String machineRaw) {
        String machine = hmi.HmiRunData.resolve(machineRaw);
        pageObject.insights.InsightsNavigationPage nav = new pageObject.insights.InsightsNavigationPage(AppHooks.getDriver());
        Assert.assertTrue(nav.isOnMachineView(machine), "The machine view of " + machine + " is not shown to go back from. On screen: " + nav.visibleMessages());
        nav.clickMachineViewBack();
        Assert.assertTrue(nav.isMachinesTabShown("All"), "The Machines list did not show after the machine view's back arrow. On screen: " + nav.visibleMessages());
        nav.openMachineCard(machine);
        Assert.assertTrue(new MachineInformationPage(AppHooks.getDriver()).isOpen(60) && nav.isOnMachineView(machine), "The machine view of " + machine + " did not open again within 60 s. On screen: " + nav.visibleMessages());
    }

    @When("User notes the count and the records of the {string} section")
    public void userNotesTheCountAndRecords(String section) {
        sectionCount = page(section).sectionLines().get(1);
        records = new MachineInformationPage(AppHooks.getDriver()).entryCards(section);
        System.out.println("[" + section + "] machine view count " + sectionCount + ", records " + records);
        if (records.isEmpty()) Assert.assertEquals(sectionCount, "0", "Machine view: the \"" + section + "\" section lists no record, so its count should be 0");
    }

    /**
     * The record checks need records: on a day without any (nothing entered on the HMI yet) the scenario is skipped
     * with the reason, after the count was checked to read 0. The count against the Summary still runs on such a day.
     */
    @Then("the {string} section should show at most {int} records")
    public void theSectionShouldShowAtMostRecords(String section, int most) {
        if (records.isEmpty()) {
            throw new org.junit.AssumptionViolatedException("No " + section.toLowerCase() + " today: the machine view lists no record, so the live records cannot be checked (its count reads 0, as it should)");
        }
        Assert.assertTrue(records.size() <= most, "Machine view: the \"" + section + "\" section shows " + records.size() + " records, more than " + most + ": " + records);
    }

    private static LocalDateTime recordTime(MachineInformationPage.EntryCard r) {
        return LocalDateTime.parse(r.time().trim(), SHOWN_TIME);
    }

    @Then("every record of the {string} section should be from today")
    public void everyRecordShouldBeFromToday(String section) {
        LocalDate today = ReportRanges.shiftDay(LocalDateTime.now());
        LocalDateTime from = today.atTime(8, 0), to = today.plusDays(1).atTime(7, 59, 59);
        List<String> other = records.stream().filter(r -> recordTime(r).isBefore(from) || recordTime(r).isAfter(to)).map(MachineInformationPage.EntryCard::text).toList();
        Assert.assertTrue(other.isEmpty(), "Machine view: \"" + section + "\" records outside today's shift day " + from + " to " + to + ": " + other);
    }

    @Then("the records of the {string} section should be newest first")
    public void theRecordsShouldBeNewestFirst(String section) {
        for (int i = 1; i < records.size(); i++) {
            Assert.assertFalse(recordTime(records.get(i)).isAfter(recordTime(records.get(i - 1))), "Machine view: \"" + section + "\" record " + (i + 1) + " is newer than the one above it: " + records);
        }
    }

    @Then("every record of the {string} section should show its job sheet, quantity with unit, product, operator, event and time")
    public void everyRecordShouldShowItsDetails(String section) {
        List<String> missed = records.stream().filter(r -> r.jobSheet().isBlank() || !r.quantity().matches("[\\d.,]+ \\S+") || r.product().isBlank()
                || r.operator().isBlank() || r.event().isBlank() || r.time().isBlank()).map(MachineInformationPage.EntryCard::text).toList();
        Assert.assertTrue(missed.isEmpty(), "Machine view: \"" + section + "\" records missing a detail: " + missed);
    }

    @Then("the count in the {string} section should equal the scrap/rejection events/entries in the {string} Summary")
    public void theSectionCountShouldBeTheSummaryEvents(String section, String same) {
        List<SummaryCard> today = page(section).summaryCards();
        Assert.assertEquals(Integer.parseInt(sectionCount), events(today), "Machine view \"" + section + "\" count against the scrap events of today's " + section + " Summary " + today);
    }

    // ═══════════════════════════════════════════════════════
    //  THE DASHBOARD
    // ═══════════════════════════════════════════════════════

    @Then("the {string} Summary should be displayed")
    public void theSummaryShouldBeDisplayed(String section) {
        Assert.assertTrue(page(section).isTabShown("Summary", 10), "The " + section + " Summary did not show. On screen: " + page(section).visibleMessages());
    }

    @Then("the {string} Details should be displayed")
    public void theDetailsShouldBeDisplayed(String section) {
        Assert.assertTrue(page(section).isTabShown("Details", 10), "The " + section + " Details did not show. On screen: " + page(section).visibleMessages());
    }

    @Then("the {string} Analysis should be displayed")
    public void theAnalysisShouldBeDisplayed(String section) {
        Assert.assertTrue(page(section).isTabShown("Analysis", 10), "The " + section + " Analysis did not show. On screen: " + page(section).visibleMessages());
    }

    @Then("the {string} screen should show the machine name {string} at the top")
    public void theScreenShouldShowTheMachineName(String section, String machine) {
        Assert.assertEquals(page(section).machineName(), hmi.HmiRunData.resolve(machine), "The " + section + " screen: the machine name at the top");
    }

    @Then("the {string} screen path should read {string}")
    public void theScreenPathShouldRead(String section, String path) {
        Assert.assertEquals(page(section).breadcrumb(), path, "The " + section + " screen: the path under its title");
    }

    @Then("the {string} screen should have the tabs {string}, {string} and {string}")
    public void theScreenShouldHaveTheTabs(String section, String a, String b, String c) {
        Assert.assertEquals(page(section).tabs(), List.of(a, b, c), "The " + section + " screen: its tabs at the bottom");
    }

    @When("User clicks the back arrow of the {string} screen")
    public void userClicksTheBackArrow(String section) {
        page(section).clickBack();
    }

    @When("User clicks the {string} tab of the {string} screen")
    public void userClicksTheTab(String tab, String section) {
        page(section).clickTab(tab);
    }

    // ═══════════════════════════════════════════════════════
    //  RANGE
    // ═══════════════════════════════════════════════════════

    @When("User clicks the Filter button of the {string} Summary")
    public void userOpensTheFilterSheetOfTheSummary(String section) {
        page(section).openFilterSheet("Summary");
    }

    @When("User clicks the Filter button of the {string} Details")
    public void userOpensTheFilterSheetOfTheDetails(String section) {
        page(section).openFilterSheet("Details");
    }

    @When("User clicks the Date Range button of the {string} Analysis")
    public void userOpensTheRangeSheetOfTheAnalysis(String section) {
        page(section).openFilterSheet("Analysis");
    }

    @When("User clicks Date Range in the {string} filter")
    public void userOpensTheRangeSheet(String section) {
        page(section).openRangeSheet();
    }

    @When("User selects {string} in the {string} Date Range")
    public void userPicksOnTheRangeSheet(String chip, String section) {
        page(section).tapChip(chip);
    }

    @When("User clicks Apply in the {string} Date Range")
    public void userClicksApplyOnTheRangeSheet(String section) {
        page(section).applyRangeSheet();
    }

    @When("User clicks Apply in the {string} filter")
    public void userClicksApplyOnTheFilterSheet(String section) {
        page(section).applyFilterSheet();
    }

    @Then("the {string} {word} should show the dates of {string}")
    public void theRangeShouldBeThePreset(String section, String tab, String preset) {
        Assert.assertEquals(rangeOf(page(section)), ReportRanges.preset(preset, LocalDateTime.now()), "The dates the " + section + " " + tab + " shows, against \"" + preset + "\"");
    }

    private String applyPreset(MachineSectionPage p, String tab, String preset) {
        p.openFilterSheet(tab);
        if (!tab.equals("Analysis")) p.openRangeSheet();
        p.tapChip(preset);
        p.applyRangeSheet();
        if (!tab.equals("Analysis")) p.applyFilterSheet();
        return rangeOf(p);
    }

    @When("User selects each Date Range option of the {string} {word} one by one")
    public void userPicksEachRangePreset(String section, String tab) {
        MachineSectionPage p = page(section);
        p.openFilterSheet(tab);
        if (!tab.equals("Analysis")) p.openRangeSheet();
        List<String> presets = p.presets().stream().filter(c -> !c.equalsIgnoreCase("Custom")).toList();
        p.tapChip(presets.get(0));
        p.applyRangeSheet();
        if (!tab.equals("Analysis")) p.applyFilterSheet();
        presetsAt = LocalDateTime.now();
        presetRanges.put(presets.get(0), rangeOf(p));
        for (String preset : presets.subList(1, presets.size())) presetRanges.put(preset, applyPreset(p, tab, preset));
        System.out.println("[" + section + "] presets: " + presetRanges);
    }

    @Then("each Date Range option of the {string} {word} should show its own dates, each day from 08:00 to 07:59 next morning")
    public void eachRangePresetShouldSetItsDays(String section, String tab) {
        Assert.assertFalse(presetRanges.isEmpty(), "The " + section + " range sheet offered no preset but Custom");
        List<String> missed = new ArrayList<>();
        for (Map.Entry<String, String> e : presetRanges.entrySet()) {
            String expected = ReportRanges.preset(e.getKey(), presetsAt);
            if (expected == null) missed.add(e.getKey() + ": a preset these checks do not know (it set " + e.getValue() + ")");
            else if (!expected.equals(e.getValue())) missed.add(e.getKey() + ": " + e.getValue() + ", expected " + expected);
        }
        Assert.assertTrue(missed.isEmpty(), "The " + section + " " + tab + " Date Range options - " + missed);
    }

    @Then("the {string} {word} should show the dates from 08:00 on the first day picked to 07:59 after the last day picked")
    public void theRangeShouldRunOverTheDaysPicked(String section, String tab) {
        List<LocalDate> picked = calendar.pickedDays();
        Assert.assertEquals(rangeOf(page(section)), ReportRanges.shown(picked.get(0), picked.get(1)), "The " + section + " " + tab + " range shown after the Custom days " + picked + " were applied");
    }

    /** The newest preset with scrap: Today first, then wider ones - a range without data is passed by, not failed. */
    @When("User selects the nearest Date Range option that has scrap/rejections in the {string} Summary")
    public void userSetsTheSummaryToTheNewestRangeWithData(String section) {
        MachineSectionPage p = page(section);
        p.openFilterSheet("Summary");
        p.openRangeSheet();
        List<String> presets = p.presets().stream().filter(c -> !c.equalsIgnoreCase("Custom")).toList();
        p.tapChip(presets.get(0));
        p.applyRangeSheet();
        p.applyFilterSheet();
        for (String preset : presets) {
            if (!preset.equals(presets.get(0))) applyPreset(p, "Summary", preset);
            if (summaryCount(p) > 0) {
                System.out.println("[" + section + "] Summary range with data: " + preset + " " + rangeOf(p));
                return;
            }
        }
        Assert.fail("The " + section + " Summary shows nothing for any preset " + presets + ", the widest included");
    }

    /**
     * The newest day with scrap, from yesterday back, picked as a custom range: a day already over, so an entry made on
     * the HMI meanwhile cannot change the numbers compared.
     */
    @When("User selects the latest past day that has scrap/rejections in the {string} Details")
    public void userSetsTheDetailsToTheNewestDayWithData(String section) {
        MachineSectionPage p = page(section);
        LocalDate day = ReportRanges.shiftDay(LocalDateTime.now()).minusDays(1);
        for (int back = 0; back < 60; back++, day = day.minusDays(1)) {
            p.openFilterSheet("Details");
            p.openRangeSheet();
            p.tapChip("Custom");
            new pageObject.insights.reports.ReportPopupPage(AppHooks.getDriver()).pickDays(day, day);
            p.applyRangeSheet();
            p.applyFilterSheet();
            if (p.logsCount() > 0) {
                detailsRange = rangeOf(p);
                System.out.println("[" + section + "] Details day with data: " + day + " (" + p.logsCount() + " logs)");
                return;
            }
        }
        Assert.fail("The " + section + " Details list nothing for any single day of the 60 before today");
    }

    /**
     * The Details day picked on the Analysis range sheet. The range the Analysis then shows is not compared here: it
     * stays on the range it opened with (app defect, @scrapanalysisrange); the highlight lists prove the day applied.
     */
    @When("User selects the same day in the {string} {word} as in the Details")
    public void userSetsTheTabToTheDetailsRange(String section, String tab) {
        Assert.assertNotNull(detailsRange, "The Details range was not set in this scenario");
        LocalDate day = LocalDate.parse(detailsRange.substring(0, 9), SHOWN);
        MachineSectionPage p = page(section);
        p.openFilterSheet(tab);
        if (!tab.equals("Analysis")) p.openRangeSheet();
        p.tapChip("Custom");
        new pageObject.insights.reports.ReportPopupPage(AppHooks.getDriver()).pickDays(day, day);
        p.applyRangeSheet();
        if (!tab.equals("Analysis")) p.applyFilterSheet();
    }

    // ═══════════════════════════════════════════════════════
    //  SUMMARY CARDS
    // ═══════════════════════════════════════════════════════

    private static double amount(String quantity) {
        return Double.parseDouble(quantity.trim().split("\\s+")[0].replace(",", ""));
    }

    private static String unit(String quantity) {
        String[] parts = quantity.trim().split("\\s+");
        return parts.length > 1 ? parts[1] : "";
    }

    /**
     * Each card against the Details logs of the same day: its scrap events are the scrap entries of that name, its
     * quantity their sum (same unit), its last update the time of the newest of them; and no scrap of the Details
     * is without a card.
     */
    @Then("every card of the {string} Summary should match the rejection entries, quantity and last update of its reason in the Details")
    public void everyRejectionCardShouldMatchTheDetails(String section) {
        everyCardShouldMatchTheDetails(section);
    }

    @Then("every card of the {string} Summary should match the scrap events, quantity and last update of its scrap in the Details")
    public void everyCardShouldMatchTheDetails(String section) {
        Assert.assertFalse(logs.isEmpty(), "No " + section + " Details logs were read to compare the Summary with");
        Assert.assertFalse(cards.isEmpty(), "No " + section + " Summary cards were read");
        Map<String, int[]> events = new TreeMap<>();
        Map<String, Double> sums = new TreeMap<>();
        Map<String, java.util.Set<String>> units = new TreeMap<>();
        Map<String, LocalDateTime> newest = new TreeMap<>();
        for (Log l : logs) {
            LocalDateTime t = LocalDateTime.parse(l.time(), SHOWN_TIME);
            for (String[] r : l.rows()) {
                events.computeIfAbsent(r[0], k -> new int[1])[0]++;
                sums.merge(r[0], amount(r[1]), Double::sum);
                units.computeIfAbsent(r[0], k -> new TreeSet<>()).add(unit(r[1]));
                newest.merge(r[0], t, (a, b) -> a.isAfter(b) ? a : b);
            }
        }
        List<String> wrong = new ArrayList<>();
        for (SummaryCard c : cards) {
            if (!events.containsKey(c.name())) {
                wrong.add(c.name() + ": a card, but the Details list no scrap of that name");
                continue;
            }
            if (c.events() != events.get(c.name())[0]) wrong.add(c.name() + ": card says " + c.events() + " scrap events, Details list " + events.get(c.name())[0]);
            if (Math.abs(amount(c.quantity()) - sums.get(c.name())) > 0.05 || !units.get(c.name()).equals(java.util.Set.of(unit(c.quantity())))) {
                wrong.add(c.name() + ": card says " + c.quantity() + ", Details add up to " + String.format(Locale.ENGLISH, "%.1f", sums.get(c.name())) + " " + units.get(c.name()));
            }
            LocalDateTime t = newest.get(c.name());
            String shown = c.lastUpdate();
            boolean timeShown = shown.contains(t.format(DateTimeFormatter.ofPattern("HH:mm"))) || shown.contains(t.format(DateTimeFormatter.ofPattern("hh:mm")));
            boolean dayShown = shown.contains(t.format(DateTimeFormatter.ofPattern("dd"))) || shown.contains(t.format(SHOWN));
            if (!timeShown || !dayShown) wrong.add(c.name() + ": card last update \"" + shown + "\", newest Details log of it " + t.format(SHOWN_TIME));
        }
        java.util.Set<String> carded = new TreeSet<>(cards.stream().map(SummaryCard::name).toList());
        for (String name : events.keySet()) if (!carded.contains(name)) wrong.add(name + ": in the Details, but no Summary card");
        if (!wrong.isEmpty()) for (Log l : logs) System.out.println("[" + section + "]   Details log of " + detailsRange + ": " + l.key());
        Assert.assertTrue(wrong.isEmpty(), "The " + section + " Summary cards against the " + section + " Details of " + detailsRange + " - " + wrong);
    }

    @When("User reads all cards of the {string} Summary")
    public void userReadsEveryCard(String section) {
        cards = page(section).summaryCards();
        System.out.println("[" + section + "] Summary cards: " + cards);
    }

    @Then("every card of the {string} Summary should show its number, rejection reason, quantity with unit, number of entries and last update")
    public void everyRejectionCardShouldShowItsDetails(String section) {
        everyCardShouldShowItsDetails(section);
    }

    @Then("every card of the {string} Summary should show its number, scrap name, quantity with unit, number of events and last update")
    public void everyCardShouldShowItsDetails(String section) {
        Assert.assertFalse(cards.isEmpty(), "The " + section + " Summary shows no card");
        List<SummaryCard> missed = cards.stream().filter(c -> c.number().isBlank() || c.name().isBlank() || !c.quantity().matches("[\\d.,]+ \\S+") || c.events() < 1 || c.lastUpdate().isBlank()).toList();
        Assert.assertTrue(missed.isEmpty(), "The " + section + " Summary cards missing a detail: " + missed);
    }

    @Then("the count on the {string} Summary should equal the number of cards")
    public void theSummaryCountShouldBeTheCards(String section) {
        Assert.assertEquals(summaryCount(page(section)), cards.size(), "The " + section + " Summary: the count by its range against its cards " + cards);
    }

    /** A Rejection Analysis without data shows "No results found" and no highlight (Scrap shows "---"; 2026-11-24). */
    @Then("the {string} Analysis should show {string} and no highlight")
    public void theAnalysisShouldShowNoResults(String section, String text) {
        Assert.assertTrue(page(section).showsNoResults(8), "The " + section + " Analysis should show \"" + text + "\". On screen: " + page(section).visibleMessages());
        Assert.assertTrue(page(section).highlightsNow().isEmpty(), "The " + section + " Analysis shows \"" + text + "\" and still highlights: " + page(section).highlightsNow());
    }

    @Then("the {string} Summary should show {string}")
    public void theSummaryShouldShow(String section, String text) {
        Assert.assertTrue(page(section).showsNoResults(8), "The " + section + " Summary should show \"" + text + "\". On screen: " + page(section).visibleMessages());
    }

    @Then("the count on the {string} Summary should be {string}")
    public void theSummaryCountShouldBe(String section, String count) {
        Assert.assertEquals(String.valueOf(summaryCount(page(section))), count, "The " + section + " Summary: the count by its range");
    }

    // ═══════════════════════════════════════════════════════
    //  FILTER
    // ═══════════════════════════════════════════════════════

    /**
     * Every option (with data) of the filter types applied alone; what the tab then shows is noted. A type without
     * one option that has data fails: it would check nothing.
     */
    private void applyEveryOption(String section, String tab, List<String> only) {
        MachineSectionPage p = page(section);
        p.openFilterSheet(tab);
        p.openSheetTab("Filter");
        List<String> types = p.filterTypes();
        p.applyFilterSheet();
        if (only != null) {
            Assert.assertTrue(types.containsAll(only), "The " + section + " " + tab + " filter types " + types + " do not include " + only);
            types = only;
        }
        for (String type : types) {
            p.openFilterSheet(tab);
            p.openSheetTab("Filter");
            p.openFilterType(type);
            List<Option> all = p.options();
            List<Option> options = all.stream().filter(o -> o.count() != 0).toList();
            p.applyFilterSheet();
            Assert.assertFalse(options.isEmpty(), "The " + section + " " + tab + " filter \"" + type + "\" offers no option with a count for " + rangeOf(p) + ". Options: " + all);
            for (Option o : options) {
                p.openFilterSheet(tab);
                p.openSheetTab("Filter");
                p.openFilterType(type);
                p.toggleOption(o);
                p.applyFilterSheet();
                if (tab.equals("Summary")) {
                    List<SummaryCard> shown = p.summaryCards();
                    perOption.put(type + "|" + o.name(), new Object[] {o.count(), events(shown), shown.stream().map(SummaryCard::name).toList()});
                } else {
                    List<Log> shown = p.logs();
                    perOption.put(type + "|" + o.name(), new Object[] {o.count(), shown.size(), shown});
                }
                p.openFilterSheet(tab);
                p.openSheetTab("Filter");
                p.openFilterType(type);
                p.toggleOption(new Option(o.id(), o.name(), o.count(), true));
                p.applyFilterSheet();
            }
        }
        System.out.println("[" + section + "] " + tab + " per filter option: " + perOption.keySet());
    }

    @When("User applies each filter option of the {string} Summary one by one")
    public void userAppliesEveryOptionOfTheSummary(String section) {
        applyEveryOption(section, "Summary", null);
    }

    @When("User applies each filter option of the {string} Details one by one")
    public void userAppliesEveryOptionOfTheDetails(String section) {
        applyEveryOption(section, "Details", null);
    }

    @When("User applies each {string} filter option of the {string} {word} one by one")
    public void userAppliesEveryOptionOfTheType(String type, String section, String tab) {
        applyEveryOption(section, tab, List.of(type));
    }

    @Then("each {string} filter option should show as many scrap/rejection events/entries as its count in the filter")
    public void everyOptionOfTheTypeShouldShowItsCountOfEvents(String type) {
        List<String> missed = new ArrayList<>();
        perOption.forEach((k, v) -> {
            if (k.startsWith(type + "|") && !v[0].equals(v[1])) missed.add(k + ": filter count " + v[0] + ", scrap events in the cards " + v[1]);
        });
        Assert.assertTrue(perOption.keySet().stream().anyMatch(k -> k.startsWith(type + "|")), "No \"" + type + "\" option was applied");
        Assert.assertTrue(missed.isEmpty(), "\"" + type + "\" options whose count is not the scrap events shown - " + missed);
    }

    /** For options shown without a count (the Rejection Category): each lists something. */
    @Then("each {string} filter option should show at least one log/card")
    public void everyOptionOfTheTypeShouldShowSomething(String type) {
        Assert.assertTrue(perOption.keySet().stream().anyMatch(k -> k.startsWith(type + "|")), "No \"" + type + "\" option was applied");
        List<String> empty = perOption.entrySet().stream().filter(e -> e.getKey().startsWith(type + "|") && ((Number) e.getValue()[1]).intValue() == 0).map(Map.Entry::getKey).toList();
        Assert.assertTrue(empty.isEmpty(), "\"" + type + "\" options offered for " + detailsRange + " that list nothing - " + empty);
    }

    /**
     * An entry has one product, one shift, one reason (of one category): the entries the options of a type show, one
     * at a time, add up to the entries of the whole Summary - none left out, none counted twice.
     */
    @Then("the {string} filter options together should show all the scrap/rejection events/entries of the {string} Summary")
    public void theOptionsTogetherShouldShowAllEntries(String type, String section) {
        Assert.assertFalse(cards.isEmpty(), "No " + section + " Summary cards were read before the filter options were applied");
        int sum = 0;
        List<String> per = new ArrayList<>();
        for (Map.Entry<String, Object[]> e : perOption.entrySet()) {
            if (!e.getKey().startsWith(type + "|")) continue;
            int shown = ((Number) e.getValue()[1]).intValue();
            sum += shown;
            per.add(e.getKey().substring(type.length() + 1) + " " + shown);
        }
        Assert.assertFalse(per.isEmpty(), "No \"" + type + "\" option was applied");
        Assert.assertEquals(sum, events(cards), "The " + section + " Summary entries of each \"" + type + "\" option " + per + " added up, against the entries of all its cards " + cards);
    }

    /** The options of a type, applied one at a time, between them list every log the day has - and no other. */
    @SuppressWarnings("unchecked")
    @Then("the {string} filter options together should show every log of the {string} Details")
    public void theOptionsTogetherShouldShowEveryLog(String type, String section) {
        Assert.assertFalse(logs.isEmpty(), "No " + section + " Details logs were read before the filter options were applied");
        Set<String> all = new TreeSet<>(logs.stream().map(Log::key).toList());
        Set<String> listed = new TreeSet<>();
        perOption.forEach((k, v) -> {
            if (k.startsWith(type + "|")) for (Log l : (List<Log>) v[2]) listed.add(l.key());
        });
        Set<String> missing = new TreeSet<>(all);
        missing.removeAll(listed);
        Set<String> extra = new TreeSet<>(listed);
        extra.removeAll(all);
        Assert.assertTrue(missing.isEmpty() && extra.isEmpty(), "The \"" + type + "\" options of the " + section + " Details " + detailsRange
                + " - logs no option lists: " + missing + "; logs listed that the day does not have: " + extra);
    }

    @Then("each {string} filter option should show as many logs as its count in the filter")
    public void everyOptionOfTheTypeShouldListItsCountOfLogs(String type) {
        List<String> missed = new ArrayList<>();
        perOption.forEach((k, v) -> {
            if (k.startsWith(type + "|") && !v[0].equals(v[1])) missed.add(k + ": filter count " + v[0] + ", logs listed " + v[1]);
        });
        Assert.assertTrue(perOption.keySet().stream().anyMatch(k -> k.startsWith(type + "|")), "No \"" + type + "\" option was applied");
        Assert.assertTrue(missed.isEmpty(), "\"" + type + "\" options whose count is not the logs listed - " + missed);
    }

    // ── filter counts, Cancel on the Date Range ──

    private List<Option> notedOptions = List.of();
    private String notedRange;

    @When("User notes the counts of the {string} filter options of the {string} {word}")
    public void userNotesTheOptionCounts(String type, String section, String tab) {
        MachineSectionPage p = page(section);
        p.openFilterSheet(tab);
        p.openSheetTab("Filter");
        p.openFilterType(type);
        notedOptions = p.options();
        p.applyFilterSheet();
        System.out.println("[" + section + "] " + tab + " \"" + type + "\" options: " + notedOptions);
    }

    @Then("the {string} filter counts should add up to the {string} count")
    public void theFilterCountsShouldAddUp(String type, String label) {
        Assert.assertFalse(notedOptions.isEmpty(), "The \"" + type + "\" filter offered no option");
        int sum = notedOptions.stream().mapToInt(Option::count).sum();
        int shown = page(label.replace(" Logs", "")).logsCount();
        Assert.assertEquals(sum, shown, "The \"" + type + "\" filter counts " + notedOptions.stream().map(o -> o.name() + " " + o.count()).toList() + " added up, against \"" + label + "\" " + shown);
    }

    @When("User notes the dates of the {string} {word}")
    public void userNotesTheDates(String section, String tab) {
        notedRange = rangeOf(page(section));
    }

    @When("User pulls the {string} {word} list down to refresh")
    public void userPullsTheListDownToRefresh(String section, String tab) {
        page(section).pullToRefresh();
    }

    @When("User clicks Cancel in the {string} Date Range")
    public void userClicksCancelInTheDateRange(String section) {
        page(section).cancelRangeSheet();
    }

    @Then("the dates in the {string} filter should still be the dates noted")
    public void theFilterShouldStillShowTheDatesNoted(String section) {
        Assert.assertEquals(page(section).sheetRange(), notedRange, "The dates on the " + section + " filter after Cancel on the Date Range");
    }

    /** Clear All clears the filters and also puts the dates back to the ones the screen opened with (2026-11-24). */
    @Then("the {string} {word} should be back on the dates noted")
    public void theTabShouldBeBackOnTheDatesNoted(String section, String tab) {
        Assert.assertEquals(rangeOf(page(section)), notedRange, "The dates the " + section + " " + tab + " shows after Clear All");
    }

    @When("User selects the same past day again in the {string} Details")
    public void userSelectsTheSameDayAgain(String section) {
        userSetsTheTabToTheDetailsRange(section, "Details");
    }

    @Then("the {string} {word} should still show the dates noted")
    public void theTabShouldStillShowTheDatesNoted(String section, String tab) {
        Assert.assertEquals(rangeOf(page(section)), notedRange, "The dates the " + section + " " + tab + " shows now, against the dates noted before");
    }

    @Then("each {string} filter option should show only its own card")
    public void everyOptionShouldLeaveOnlyItsCard(String type) {
        List<String> missed = new ArrayList<>();
        perOption.forEach((k, v) -> {
            if (k.startsWith(type + "|") && !v[2].equals(List.of(k.substring(type.length() + 1)))) missed.add(k + " shows " + v[2]);
        });
        Assert.assertTrue(perOption.keySet().stream().anyMatch(k -> k.startsWith(type + "|")), "No \"" + type + "\" option was applied");
        Assert.assertTrue(missed.isEmpty(), "\"" + type + "\" options that left other cards - " + missed);
    }

    @Then("each filter option should show as many scrap/rejection events/entries as its count in the filter")
    public void everyOptionShouldShowItsCountOfEvents() {
        List<String> missed = new ArrayList<>();
        perOption.forEach((k, v) -> {
            if (!v[0].equals(v[1])) missed.add(k + ": filter count " + v[0] + ", events in the cards " + v[1]);
        });
        Assert.assertTrue(missed.isEmpty(), "Filter options whose count is not the events shown - " + missed);
    }

    @Then("each filter option should show as many logs as its count in the filter")
    public void everyOptionShouldListItsCountOfLogs() {
        List<String> missed = new ArrayList<>();
        perOption.forEach((k, v) -> {
            if (!v[0].equals(v[1])) missed.add(k + ": filter count " + v[0] + ", logs listed " + v[1]);
        });
        Assert.assertTrue(missed.isEmpty(), "Filter options whose count is not the logs listed - " + missed);
    }

    @SuppressWarnings("unchecked")
    @Then("each {string} filter option should show only logs of that {word}")
    public void everyOptionShouldListOnlyItsLogs(String type, String what) {
        List<String> missed = new ArrayList<>();
        boolean any = false;
        for (Map.Entry<String, Object[]> e : perOption.entrySet()) {
            if (!e.getKey().startsWith(type + "|")) continue;
            any = true;
            String name = e.getKey().substring(type.length() + 1);
            for (Log l : (List<Log>) e.getValue()[2]) {
                boolean ok = switch (what) {
                    case "scrap", "reason" -> l.rows().stream().anyMatch(r -> r[0].equals(name));
                    case "product" -> l.product().equals(name);
                    default -> l.operator().equals(name);
                };
                if (!ok) missed.add(e.getKey() + " lists " + l.key());
            }
        }
        Assert.assertTrue(any, "No \"" + type + "\" option was applied");
        Assert.assertTrue(missed.isEmpty(), "\"" + type + "\" options that listed other logs - " + missed);
    }

    @When("User selects the first option of the first filter type in the {string} filter")
    public void userTicksTheFirstOption(String section) {
        MachineSectionPage p = page(section);
        p.openSheetTab("Filter");
        String type = p.filterTypes().get(0);
        p.openFilterType(type);
        ticked = p.options().stream().filter(o -> o.count() != 0).findFirst().orElse(null);
        Assert.assertNotNull(ticked, "The \"" + type + "\" filter offers no option with data");
        p.toggleOption(ticked);
    }

    @When("User selects the first {string} option in the {string} filter")
    public void userTicksTheFirstOptionOfType(String type, String section) {
        MachineSectionPage p = page(section);
        p.openSheetTab("Filter");
        p.openFilterType(type);
        Option o = p.options().stream().filter(x -> x.count() != 0).findFirst().orElse(null);
        Assert.assertNotNull(o, "The \"" + type + "\" filter offers no option with data");
        p.toggleOption(o);
        tickedByType.put(type, o);
        ticked = o;
    }

    /**
     * The option's own entries: its count when the option shows one; never more than before, and not none. Fewer than
     * before only when other options have entries too (25 Nov: today held 2 entries, both Damage Scrap).
     */
    @Then("the {string} Summary should show only the scrap/rejection events/entries of the option selected")
    public void theSummaryShouldShowOnlyTheOptionsEvents(String section) {
        int now = events(page(section).summaryCards());
        int before = events(cards);
        Assert.assertTrue(now > 0 && now <= before && (ticked.count() < 0 || now == ticked.count()),
                "The " + section + " Summary after ticking \"" + ticked.name() + "\" (" + ticked.count() + "): " + now + " entries, before " + before);
    }

    @When("User clicks Clear All in the {string} filter")
    public void userClicksClearAll(String section) {
        page(section).clearAll();
        if (page(section).isTabShown("Summary", 1) || page(section).isTabShown("Details", 1)) return;
        page(section).applyFilterSheet();
    }

    @Then("the {string} Summary should show the same cards as before")
    public void theSummaryShouldShowTheSameCards(String section) {
        Assert.assertEquals(page(section).summaryCards(), cards, "The " + section + " Summary after Clear All against before the filter");
    }

    @When("User notes the {string} count")
    public void userNotesTheCount(String label) {
        notedCount = page(label.replace(" Logs", "")).logsCount();
    }

    @Then("the {string} count should be the count of the option selected")
    public void theCountShouldBeTheOptionCount(String label) {
        int shown = page(label.replace(" Logs", "")).logsCount();
        if (ticked.count() >= 0) {
            Assert.assertEquals(shown, ticked.count(), "\"" + label + "\" after ticking \"" + ticked.name() + "\"");
        } else {
            // a Rejection option shows no count (25 Nov): it lists some of the logs noted, and not none
            Assert.assertTrue(shown > 0 && shown <= notedCount,"\"" + label + "\" after ticking \"" + ticked.name() + "\" (an option with no count): " + shown + " logs, " + notedCount + " before");
        }
    }

    @Then("the {string} count should be the same as noted")
    public void theCountShouldBeTheCountNoted(String label) {
        Assert.assertEquals(page(label.replace(" Logs", "")).logsCount(), notedCount, "\"" + label + "\" after Clear All");
    }

    @Then("the {string} count should be {string}")
    public void theCountShouldBe(String label, String count) {
        Assert.assertEquals(String.valueOf(page(label.replace(" Logs", "")).logsCount()), count, "\"" + label + "\"");
    }

    // ═══════════════════════════════════════════════════════
    //  DETAILS LOGS
    // ═══════════════════════════════════════════════════════

    @Then("the {string} Details should show {string} with a count")
    public void theDetailsShouldShowWithACount(String section, String label) {
        Assert.assertTrue(page(section).logsCount() >= 0, "The " + section + " Details show no \"" + label + "\" count");
    }

    @Then("the {string} Details should show neither Download nor Share")
    public void theDetailsShouldShowNoDownloadOrShare(String section) {
        Assert.assertFalse(page(section).showsDownloadOrShare(), "The " + section + " Details without logs still show Download or Share. On screen: " + page(section).visibleMessages());
    }

    @Then("the {string} Details should show the Download and Share buttons")
    public void theDetailsShouldShowDownloadAndShare(String section) {
        Assert.assertTrue(page(section).hasDownloadAndShare(), "The " + section + " Details show no Download and Share. On screen: " + page(section).visibleMessages());
    }

    @When("User reads all logs of the {string} Details")
    public void userReadsEveryLog(String section) {
        measureFor(section);
        logs = page(section).logs();
        if (detailsRange == null) detailsRange = rangeOf(page(section));
        System.out.println("[" + section + "] " + logs.size() + " logs read");
        int shown = page(section).logsCount();
        if (shown != logs.size()) for (Log l : logs) System.out.println("[" + section + "]   read (\"" + section + " Logs\" says " + shown + "): " + l.key());
    }

    @Then("every log of the {string} Details should show its event, operator, product, job sheet, date and time, scrap/rejection name/reason and quantity with unit")
    public void everyLogShouldShowItsDetails(String section) {
        Assert.assertFalse(logs.isEmpty(), "The " + section + " Details list no log");
        List<String> missed = logs.stream().filter(l -> l.event().isBlank() || l.operator().isBlank() || l.product().isBlank() || l.jobSheet().isBlank()
                || l.time().isBlank() || l.rows().isEmpty() || l.rows().stream().anyMatch(r -> r[0].isBlank() || !r[1].matches("[\\d.,]+ \\S+"))).map(Log::key).toList();
        Assert.assertTrue(missed.isEmpty(), "The " + section + " logs missing a detail: " + missed);
    }

    @Then("every log of the {string} Details should be inside the selected dates")
    public void everyLogShouldBeInsideTheRange(String section) {
        String[] ends = detailsRange.split(" to ");
        LocalDateTime from = LocalDateTime.parse(ends[0], SHOWN_TIME), to = LocalDateTime.parse(ends[1], SHOWN_TIME).plusSeconds(59);
        List<String> out = logs.stream().filter(l -> {
            LocalDateTime t = LocalDateTime.parse(l.time(), SHOWN_TIME);
            return t.isBefore(from) || t.isAfter(to);
        }).map(Log::key).toList();
        Assert.assertTrue(out.isEmpty(), "The " + section + " logs outside the range " + detailsRange + ": " + out);
    }

    @Then("the {string} count should equal the number of logs shown")
    public void theCountShouldBeTheLogsListed(String label) {
        Assert.assertEquals(page(label.replace(" Logs", "")).logsCount(), logs.size(), "\"" + label + "\" against the logs listed");
    }

    @Then("every log of the {string} Details should be of the selected product and scrap/reason")
    public void everyLogShouldBeOfTheProductAndScrapTicked(String section) {
        Option product = tickedByType.get("Product"), scrap = tickedByType.containsKey("Scrap Name") ? tickedByType.get("Scrap Name") : tickedByType.get("Rejection Reason");
        List<String> other = logs.stream().filter(l -> !l.product().equals(product.name()) || l.rows().stream().noneMatch(r -> r[0].equals(scrap.name()))).map(Log::key).toList();
        Assert.assertTrue(other.isEmpty(), "The " + section + " logs not of \"" + product.name() + "\" and \"" + scrap.name() + "\": " + other);
    }

    @Then("the {string} Details should show {string}")
    public void theDetailsShouldShow(String section, String text) {
        Assert.assertTrue(page(section).showsNoResults(8), "The " + section + " Details should show \"" + text + "\". On screen: " + page(section).visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  SORT
    // ═══════════════════════════════════════════════════════

    private void sortEvery(String section, String tab) {
        MachineSectionPage p = page(section);
        p.openFilterSheet(tab);
        p.openSheetTab("Sort");
        List<String> columns = p.sortColumns();
        p.applyFilterSheet();
        for (String column : columns) {
            for (String dir : List.of("Asc", "Desc")) {
                p.openFilterSheet(tab);
                p.openSheetTab("Sort");
                p.sortBy(column, dir);
                p.applyFilterSheet();
                List<String> values = new ArrayList<>();
                if (tab.equals("Summary")) {
                    for (SummaryCard c : p.summaryCards()) values.add(switch (column) {
                        case "Count" -> String.valueOf(c.events());
                        default -> column.endsWith("Name") || column.endsWith("Reason") ? c.name() : c.lastUpdate();
                    });
                } else {
                    for (Log l : p.logs()) values.add(switch (column) {
                        case "Count" -> l.rows().isEmpty() ? "" : l.rows().get(0)[1].replaceAll("[^\\d.]", "");
                        default -> column.endsWith("Name") || column.endsWith("Reason") ? (l.rows().isEmpty() ? "" : l.rows().get(0)[0]) : l.time();
                    });
                }
                sorted.put(column + "|" + dir, values);
            }
        }
        System.out.println("[" + section + "] " + tab + " sorts: " + sorted);
    }

    @When("User sorts the {string} Summary by each sort option, Ascending and then Descending")
    public void userSortsTheSummary(String section) {
        sortEvery(section, "Summary");
    }

    @When("User sorts the {string} Details by each sort option, Ascending and then Descending")
    public void userSortsTheDetails(String section) {
        sortEvery(section, "Details");
    }

    private static Comparator<String> orderOf(String column) {
        if (column.equals("Count")) return Comparator.comparingDouble(v -> v.isEmpty() ? 0 : Double.parseDouble(v));
        // "Scrap Name" on Scrap, "Rejection Name" on Rejection (2026-11-24). The backend sorts names with their case, as
        // in Shifts: capitals first ("Damage Scrap, Process Scrap, Rejected Scrap, process length, reject grams", 25 Nov)
        if (column.endsWith("Name") || column.endsWith("Reason")) return Comparator.naturalOrder();
        return Comparator.comparing(v -> {
            try {
                return LocalDateTime.parse(v.trim(), SHOWN_TIME);
            } catch (RuntimeException notATime) {
                return LocalDateTime.MIN;
            }
        });
    }

    private void assertSorted(String what) {
        Assert.assertFalse(sorted.isEmpty(), "No sort was applied");
        List<String> missed = new ArrayList<>();
        for (Map.Entry<String, List<String>> e : sorted.entrySet()) {
            String[] k = e.getKey().split("\\|");
            List<String> expected = new ArrayList<>(e.getValue());
            expected.sort(k[1].equals("Asc") ? orderOf(k[0]) : orderOf(k[0]).reversed());
            if (!expected.equals(e.getValue())) missed.add(e.getKey() + ": shown " + e.getValue());
        }
        Assert.assertTrue(missed.isEmpty(), "Sorts that did not order the " + what + " - " + missed);
    }

    @Then("each sort option should put the cards of the {string} Summary in the right order, Ascending and Descending")
    public void everySortShouldOrderTheCards(String section) {
        assertSorted(section + " Summary cards");
    }

    @Then("each sort option should put the logs of the {string} Details in the right order, Ascending and Descending")
    public void everySortShouldOrderTheLogs(String section) {
        assertSorted(section + " Details logs");
    }

    // ═══════════════════════════════════════════════════════
    //  DOWNLOAD AND SHARE
    // ═══════════════════════════════════════════════════════

    @When("User clicks Download on the {string} Details")
    public void userClicksDownload(String section) {
        MachineSectionPage p = page(section);
        download = new ReportsPage(AppHooks.getDriver()).download(section + " Details", p::clickDownload);
        content = download.phoneFile() == null ? null : ReportFiles.read(ReportFiles.pullAdded(download.phoneFile()));
        detailsRange = rangeOf(p);
        System.out.println("[" + section + "] download " + download + " -> " + (content == null ? "no file" : content.summary()));
    }

    @Then("the {string} download should show {string} and {string}")
    public void theDownloadShouldBeSaved(String section, String title, String text) {
        Assert.assertNotNull(download.savedAs(), "The " + section + " Details' Download opened no Save screen; the app said " + download.message());
        Assert.assertEquals(download.message().title() + " / " + download.message().text(), title + " / " + text, "The app's message after SAVE");
        Assert.assertNotNull(content, "The saved file \"" + download.savedAs() + "\" was not found as one new file in the phone's Download folder");
    }

    @Then("the downloaded file name should have the dates of the {string} Details")
    public void theSavedFileNameShouldCarryTheRange(String section) {
        String[] ends = detailsRange.split(" to ");
        String expected = LocalDate.parse(ends[0].substring(0, 9), SHOWN) + "_to_" + LocalDate.parse(ends[1].substring(0, 9), SHOWN);
        Assert.assertTrue(download.savedAs().contains(expected), "The saved file \"" + download.savedAs() + "\" does not carry the range " + expected);
    }

    @Then("the downloaded file should have as many scrap rows as the count noted")
    public void theSavedFileShouldHoldTheRows() {
        Assert.assertEquals(content.firstSheetDataRows(), notedCount, "The saved file's first sheet rows against the Logs count noted (" + content.summary() + ")");
    }

    private static boolean sameNumber(String cell, double value) {
        try {
            return Math.abs(Double.parseDouble(cell.trim().replace(",", "")) - value) < 0.0001;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Each scrap entry of the logs shown has its own row in the file - a row naming its event, operator, product, job
     * sheet and scrap with a cell of its quantity - and the file has no other data row.
     */
    @Then("every scrap/rejection entry of the {string} Details should be a row of the downloaded file, and the file should have no other rows")
    public void everyScrapEntryShouldBeARowOfTheFile(String section) {
        Assert.assertNotNull(content, "The download gave no file to read");
        Assert.assertFalse(logs.isEmpty(), "No " + section + " Details logs were read to compare the file with");
        // the sheet opens with a blank row and a title ("Scrap Detail Report") above its column row ("Job Sheet Id |
        // Product | ... | Date Time", 25 Nov): the data rows are the ones under the first row with 5 or more cells
        List<List<String>> rows = new ArrayList<>(content.sheets().get(0).rows());
        List<String> header = List.of();
        while (!rows.isEmpty()) {
            List<String> first = rows.remove(0);
            if (first.stream().filter(c -> !c.isBlank()).count() >= 5) {
                header = first;
                break;
            }
        }
        List<String> missing = new ArrayList<>();
        List<String> differ = new ArrayList<>();
        int entries = 0;
        for (Log l : logs) {
            for (String[] r : l.rows()) {
                entries++;
                double qty = amount(r[1]);
                String app = l.time() + " " + l.event() + " / " + l.operator() + " / " + l.product() + " / " + l.jobSheet() + " / " + r[0] + " " + r[1];
                // the entry's row: same time, job sheet, scrap and quantity
                List<String> row = rows.stream().filter(cells -> cells.stream().anyMatch(c -> c.trim().equals(l.time()))
                        && cells.stream().anyMatch(c -> c.trim().equalsIgnoreCase(l.jobSheet()))
                        && cells.stream().anyMatch(c -> c.trim().equalsIgnoreCase(r[0]))
                        && cells.stream().anyMatch(c -> sameNumber(c, qty))).findFirst().orElse(null);
                if (row == null) {
                    missing.add(app);
                    continue;
                }
                rows.remove(row);
                // then the rest of what the app shows for it
                for (String[] field : new String[][] {{"event", l.event()}, {"operator", l.operator()}, {"product", l.product()}}) {
                    if (row.stream().noneMatch(c -> c.trim().equalsIgnoreCase(field[1]))) {
                        String d = app + ": the file has no " + field[0] + " \"" + field[1] + "\" - its row " + row;
                        // 25 Nov: a Reminder entry's event is "---" in the file - its own @appdefect scenario checks it
                        if (field[0].equals("event") && l.event().equals("Reminder")) reminderEventsInFile.add(d);
                        else differ.add(d);
                    }
                }
            }
        }
        Assert.assertTrue(missing.isEmpty(), "The downloaded " + section + " file (" + content.fileName() + ", columns " + header + ") has no row for these entries of the app: " + missing);
        Assert.assertTrue(differ.isEmpty(), "The downloaded " + section + " file (" + content.fileName() + ", columns " + header + ") differs from the app - " + differ);
        List<List<String>> extra = rows.stream().filter(cells -> cells.stream().anyMatch(c -> !c.isBlank())).toList();
        Assert.assertTrue(extra.isEmpty(), "The downloaded " + section + " file has " + extra.size() + " rows beyond the " + entries + " scrap entries the app shows: " + extra);
    }

    /** The Reminder entries' events the file wrote otherwise than the app (the step above lets them pass). */
    private final List<String> reminderEventsInFile = new ArrayList<>();

    @Then("the downloaded file should name the event of every entry as the app does, Reminder included")
    public void theFileShouldNameReminderEvents() {
        Assert.assertNotNull(content, "The download gave no file to read");
        Assert.assertTrue(logs.stream().anyMatch(l -> l.event().equals("Reminder")), "The day downloaded has no Reminder entry to check: " + detailsRange);
        Assert.assertTrue(reminderEventsInFile.isEmpty(), "The downloaded file (" + content.fileName() + ") names Reminder entries otherwise than the app - " + reminderEventsInFile);
    }

    @When("User clicks Share on the {string} Details")
    public void userClicksShare(String section) {
        share = new ReportsPage(AppHooks.getDriver()).share(section + " Details", page(section)::clickShare, () -> page(section).isTabShown("Details", 1));
    }

    @Then("the phone's share screen should show {string} with the same file")
    public void theShareSheetShouldRead(String headline) {
        Assert.assertNotNull(share.fileName(), "Share opened no share sheet; the app said " + share.message());
        // Samsung's share sheet (the A21s) has no headline (null); the stock one reads "Sharing 1 file"
        if (share.headline() != null) Assert.assertEquals(share.headline(), headline, "Android's share sheet headline (" + share + ")");
        // Share makes the file again, with its own stamp: "..._to_2026-11-21_20261125_091222.xlsx" saved, "..._091231" shared
        String stem = download.savedAs().replaceAll("_\\d{8}_?\\d{6}\\.\\w+$", "");
        Assert.assertTrue(share.fileName().startsWith(stem), "The share sheet offers \"" + share.fileName() + "\", not the report Download saved (\"" + download.savedAs() + "\")");
    }

    // ═══════════════════════════════════════════════════════
    //  ANALYSIS
    // ═══════════════════════════════════════════════════════

    @Then("the {string} Analysis should show {string} with the note {string}")
    public void theAnalysisShouldShowTheHeader(String section, String title, String note) {
        Assert.assertEquals(page(section).highlightsHeader().stream().map(String::trim).toList(), List.of(title, note), "The " + section + " Analysis heading");
    }

    @Then("the {string} Analysis should show the highlights {string}, {string}, {string}, {string}, {string}, {string} and {string}")
    public void theAnalysisShouldShowSevenHighlights(String section, String a, String b, String c, String d, String e, String f, String g) {
        Assert.assertEquals(page(section).highlights().stream().map(Highlight::item).toList(), List.of(a, b, c, d, e, f, g), "The " + section + " Analysis highlights");
    }

    @Then("the {string} Analysis should show the highlights {string}, {string}, {string}, {string}, {string} and {string}")
    public void theAnalysisShouldShowSixHighlights(String section, String a, String b, String c, String d, String e, String f) {
        Assert.assertEquals(page(section).highlights().stream().map(Highlight::item).toList(), List.of(a, b, c, d, e, f), "The " + section + " Analysis highlights");
    }

    @Then("the {string} Analysis should show the highlights {string}, {string}, {string}, {string} and {string}")
    public void theAnalysisShouldShowTheHighlights(String section, String a, String b, String c, String d, String e) {
        Assert.assertEquals(page(section).highlights().stream().map(Highlight::item).toList(), List.of(a, b, c, d, e), "The " + section + " Analysis highlights");
    }

    // ── the highlight lists against the Details of the same day ──

    /**
     * What the Analysis adds up: the Scrap Analysis counts scrap entries (a log with two scrap rows counts 2), the
     * Rejection Analysis adds up the rejected pieces ("170815781 pcs", 2026-11-24). Set from the section of the
     * Details read.
     */
    private boolean pieces;

    private void measureFor(String section) {
        pieces = !section.equals("Scrap");
    }

    /**
     * A log as the Analysis counts it: the Scrap Analysis counts scrap entries - each scrap row of a log (25 Nov, this
     * month: Operator "Anil kumar m 672" while the Details filtered to him list 390 logs; on 20 Nov rows and logs were
     * both 15) - the Rejection Analysis adds up the pieces.
     */
    private long measure(List<String[]> rows) {
        if (pieces) return rows.stream().mapToLong(r -> Math.round(amount(r[1]))).sum();
        return rows.size();
    }

    private long rowsTotal() {
        return logs.stream().mapToLong(l -> measure(l.rows())).sum();
    }

    /** The logs read added up per operator, product, event or row name (scrap name, rejection reason). */
    private Map<String, Long> rowsPer(String what) {
        Assert.assertFalse(logs.isEmpty(), "No Details logs were read to compare the Analysis with");
        Map<String, Long> counts = new TreeMap<>();
        for (Log l : logs) {
            switch (what) {
                case "operator" -> counts.merge(l.operator(), measure(l.rows()), Long::sum);
                case "product" -> counts.merge(l.product(), measure(l.rows()), Long::sum);
                case "event" -> counts.merge(l.event(), measure(l.rows()), Long::sum);
                case "scrap name", "reason" -> {
                    // a name counts its pieces (Rejection), or its scrap entries (Scrap)
                    l.rows().forEach(r -> counts.merge(r[0], measure(List.<String[]>of(r)), Long::sum));
                }
                default -> {
                    Map<String, Long> noted = rowsPerOption.entrySet().stream().filter(e -> e.getKey().equalsIgnoreCase(what)).map(Map.Entry::getValue).findFirst().orElse(null);
                    if (noted == null) throw new IllegalArgumentException("No Details field \"" + what + "\" (operator, product, event, scrap name, reason) and no noted \"" + what + "\" filter counts");
                    return noted;
                }
            }
        }
        return counts;
    }

    private String unitWord() {
        return pieces ? "rejected pieces" : "scrap entries";
    }

    private HighlightList list(String item) {
        HighlightList l = highlightLists.get(item);
        Assert.assertNotNull(l, "The \"" + item + "\" highlight list was not opened in this scenario");
        return l;
    }

    private static Map<String, Long> counts(HighlightList l) {
        Map<String, Long> out = new TreeMap<>();
        l.entries().forEach((name, v) -> out.put(name, Long.parseLong(v[0])));
        return out;
    }

    private static double percent(String shown) {
        return Double.parseDouble(shown.replace("%", "").trim());
    }

    /** Name by name: "Anil kumar m: Analysis 407, Details 405" for every name whose counts differ or that one side lacks. */
    private void assertSameCounts(String what, Map<String, Long> analysis, Map<String, Long> details) {
        Set<String> names = new TreeSet<>(analysis.keySet());
        names.addAll(details.keySet());
        List<String> differ = new ArrayList<>();
        for (String n : names) {
            Long a = analysis.get(n), d = details.get(n);
            if (!java.util.Objects.equals(a, d)) differ.add(n + ": Analysis " + (a == null ? "not listed" : a) + ", Details " + (d == null ? "not listed" : d));
        }
        Assert.assertTrue(differ.isEmpty(), what + " (" + detailsRange + ") do not match - " + differ + ". Analysis " + analysis + ", Details " + details);
    }

    @When("User clicks the {string} highlight of the {string} Analysis to see its full list")
    public void userOpensTheHighlightList(String item, String section) {
        HighlightList l = page(section).openHighlightList(item);
        highlightLists.put(item, l);
        Assert.assertTrue(page(section).isTabShown("Analysis", 5), "The " + section + " Analysis is not shown after its \"" + item + "\" list was closed. On screen: " + page(section).visibleMessages());
        StringBuilder shown = new StringBuilder();
        l.entries().forEach((n, v) -> shown.append(n).append(" ").append(v[0]).append(" (").append(v[1]).append("); "));
        System.out.println("[" + section + "] " + item + " highlight list, total " + l.total() + ": " + shown);
    }

    @Then("the {string} list total should equal the total scrap/rejection in the {string} Details")
    public void theHighlightListShouldTotalTheDetails(String item, String section) {
        HighlightList l = list(item);
        Assert.assertEquals((long) l.total(), rowsTotal(), "The \"" + item + "\" highlight list total (\"All\") against the " + unitWord() + " of the " + section + " Details "
                + detailsRange + " (" + logs.size() + " logs, " + rowsTotal() + " " + unitWord() + ")");
        long sum = counts(l).values().stream().mapToLong(Long::longValue).sum();
        Assert.assertEquals(sum, (long) l.total(), "The \"" + item + "\" highlight list: the counts of its names " + counts(l) + " against its total \"All\"");
    }

    @Then("the scrap/rejection count/quantity of each {word} in the {string} list should be the same as in the {string} Details")
    public void theHighlightListShouldMatchTheDetailsPer(String what, String item, String section) {
        assertSameCounts("The \"" + item + "\" highlight list of the " + section + " Analysis and the " + unitWord() + " per " + what + " of the " + section + " Details",
                counts(list(item)), rowsPer(what));
    }

    /**
     * A column of the downloaded file added up the way the Scrap Analysis counts: the logs (time and job sheet) that
     * name each value; "---" and blank are no value. The Scrap reason shows only in the file ("Reason" column, 25 Nov).
     */
    private Map<String, Long> fileLogsPer(String column) {
        Assert.assertNotNull(content, "No file was downloaded in this scenario to read \"" + column + "\" from");
        List<List<String>> rows = new ArrayList<>(content.sheets().get(0).rows());
        List<String> header = List.of();
        while (!rows.isEmpty()) {
            List<String> first = rows.remove(0);
            if (first.stream().filter(c -> !c.isBlank()).count() >= 5) {
                header = first;
                break;
            }
        }
        int value = -1, time = -1, jobSheet = -1, qty = -1;
        for (int i = 0; i < header.size(); i++) {
            String h = header.get(i).trim();
            if (h.equalsIgnoreCase(column)) value = i;
            if (h.equalsIgnoreCase("Date Time")) time = i;
            if (h.equalsIgnoreCase("Job Sheet Id")) jobSheet = i;
            if (h.startsWith("Qty")) qty = i;
        }
        Assert.assertTrue(value >= 0 && time >= 0 && jobSheet >= 0, "The downloaded file has no \"" + column + "\", \"Date Time\" or \"Job Sheet Id\" column: " + header);
        // one row of the file is one entry: the Rejection Analysis adds up its pieces ("Qty (Pcs)"), the Scrap Analysis
        // counts the entries
        Map<String, Long> out = new TreeMap<>();
        for (List<String> r : rows) {
            if (r.size() <= Math.max(value, Math.max(time, jobSheet))) continue;
            String v = r.get(value).trim();
            if (v.isBlank() || v.equals("---")) continue;
            long add = pieces ? (qty >= 0 && r.size() > qty ? Math.round(amount(r.get(qty))) : 0) : 1;
            out.merge(v, add, Long::sum);
        }
        return out;
    }

    /** A highlight the Details do not show - the Scrap reason, the Rejection phase - against its column of the file. */
    @Then("the scrap/rejection count/quantity of each {word} in the {string} list should be the same as in the downloaded file")
    public void theHighlightListShouldMatchTheFileColumn(String word, String item) {
        String column = word.substring(0, 1).toUpperCase(Locale.ROOT) + word.substring(1);
        Map<String, Long> file = fileLogsPer(column);
        HighlightList l = list(item);
        assertSameCounts("The \"" + item + "\" highlight list of the Analysis and the " + unitWord() + " per " + word + " in the downloaded Details file " + content.fileName(), counts(l), file);
        Assert.assertEquals((long) l.total(), file.values().stream().mapToLong(Long::longValue).sum(), "The \"" + item + "\" highlight list total (\"All\") against the " + unitWord() + " with a " + word + " in the downloaded file");
    }

    @Then("the scrap count of each scrap name in the {string} list should be the same as in the {string} Details")
    public void theHighlightListShouldMatchTheDetailsPerScrapName(String item, String section) {
        assertSameCounts("The \"" + item + "\" highlight list of the " + section + " Analysis and the scrap entries per scrap name of the " + section + " Details",
                counts(list(item)), rowsPer("scrap name"));
    }

    /** Each option of the filter type ticked alone in the Details, and what it lists added up (entries, or pieces). */
    @When("User notes the scrap/rejection count/quantity of each {word} in the {string} Details")
    public void userNotesTheScrapCountOfEveryOption(String word, String section) {
        measureFor(section);
        String type = word.substring(0, 1).toUpperCase(Locale.ROOT) + word.substring(1);
        MachineSectionPage p = page(section);
        p.openFilterSheet("Details");
        p.openSheetTab("Filter");
        p.openFilterType(type);
        List<Option> all = p.options();
        List<Option> options = all.stream().filter(o -> o.count() != 0).toList();
        String shown = p.visibleMessages();
        p.applyFilterSheet();
        Assert.assertFalse(options.isEmpty(), "The " + section + " Details filter \"" + type + "\" offers no option with a count for " + detailsRange + ". Options read: " + all + ". On screen: " + shown);
        Map<String, Long> rows = new TreeMap<>();
        for (Option o : options) {
            p.openFilterSheet("Details");
            p.openSheetTab("Filter");
            p.openFilterType(type);
            p.toggleOption(o);
            p.applyFilterSheet();
            rows.put(o.name(), p.logs().stream().mapToLong(l -> measure(l.rows())).sum());
            p.openFilterSheet("Details");
            p.openSheetTab("Filter");
            p.openFilterType(type);
            p.toggleOption(new Option(o.id(), o.name(), o.count(), true));
            p.applyFilterSheet();
        }
        rowsPerOption.put(type, rows);
        System.out.println("[" + section + "] Details scrap entries per " + type + ": " + rows);
    }

    /** The share is checked to the decimals it shows: Scrap "97.37%", Rejection "100.0%" (2026-11-24). */
    @Then("each percentage in the {string} list should be its count/quantity out of the total")
    public void everyNameShouldShowItsShare(String item) {
        HighlightList l = list(item);
        List<String> wrong = new ArrayList<>();
        l.entries().forEach((name, v) -> {
            double expected = Long.parseLong(v[0]) * 100.0 / l.total();
            String shown = v[1];
            int decimals = shown.contains(".") ? shown.length() - shown.indexOf('.') - 2 : 0;
            double tolerance = 0.5 * Math.pow(10, -decimals) + 1e-9;
            if (!shown.matches("\\d+(\\.\\d{1,2})?%") || Math.abs(percent(shown) - expected) > tolerance) {
                wrong.add(name + ": shows " + shown + ", " + v[0] + " of " + l.total() + " is " + String.format(Locale.ENGLISH, "%.2f%%", expected));
            }
        });
        Assert.assertTrue(wrong.isEmpty(), "The \"" + item + "\" highlight list shares - " + wrong);
    }

    @Then("the {string} highlight card of the {string} Analysis should show the top name of its list, with its count/quantity and percentage")
    public void theHighlightShouldShowTheTopOfItsList(String item, String section) {
        HighlightList l = list(item);
        Map<String, Long> counts = counts(l);
        long top = counts.values().stream().max(Long::compare).orElse(0L);
        List<String> tops = counts.entrySet().stream().filter(e -> e.getValue() == top).map(Map.Entry::getKey).toList();
        Highlight h = page(section).highlights().stream().filter(x -> x.item().equals(item)).findFirst().orElse(null);
        Assert.assertNotNull(h, "The " + section + " Analysis has no \"" + item + "\" highlight");
        if (counts.isEmpty()) {
            // an empty list: its card shows "---" (the Scrap Reason on 20 Nov, no entry with a reason)
            Assert.assertEquals(h.name() + " | " + h.count() + " | " + h.share(), "--- | --- | ---", "The \"" + item + "\" highlight of an empty list");
            return;
        }
        Assert.assertTrue(tops.contains(h.name()),"The \"" + item + "\" highlight names \"" + h.name() + "\"; its list has most for " + tops + " (" + counts + ")");
        // Scrap shows "407", Rejection "170815781 pcs"
        Assert.assertEquals(h.count().trim().split("\\s+")[0], String.valueOf(top), "The \"" + item + "\" highlight count against its list's top \"" + h.name() + "\"");
        String listShare = l.entries().get(h.name())[1];
        Assert.assertTrue(h.share().matches("[\\d.]+%") && Math.abs(percent(h.share()) - percent(listShare)) < 0.0001,
                "The \"" + item + "\" highlight share \"" + h.share() + "\" against its list's \"" + listShare + "\" for \"" + h.name() + "\"");
    }

    // ── a click on a name of a highlight list: the Details of that name ──

    /** The highlight, the name clicked and its count in the list. */
    private String[] clicked;

    @When("User clicks the top name of the {string} highlight list of the {string} Analysis")
    public void userClicksTheTopName(String item, String section) {
        String[] top = page(section).clickTopNameOfHighlight(item);
        clicked = new String[] {item, top[0], top[1]};
        System.out.println("[" + section + "] clicked \"" + top[0] + "\" (" + top[1] + ") in the " + item + " list");
    }

    @Then("the {string} Details should show the same day as before")
    public void theDetailsShouldShowTheSameDay(String section) {
        Assert.assertEquals(rangeOf(page(section)), detailsRange, "The dates of the " + section + " Details opened from the \"" + clicked[0] + "\" list");
    }

    /** "Operator" is the Operator filter; Rejection's "Reason" is its "Rejection Reason" filter. */
    @Then("the {string} filter of the {string} Details should have only the name clicked selected")
    public void theFilterShouldHaveOnlyTheNameClicked(String item, String section) {
        MachineSectionPage p = page(section);
        p.openFilterSheet("Details");
        p.openSheetTab("Filter");
        String type = p.filterTypes().stream().filter(t -> t.equals(item) || t.endsWith(" " + item)).findFirst().orElse(null);
        Assert.assertNotNull(type, "The " + section + " Details filter has no type for \"" + item + "\": " + p.filterTypes());
        p.openFilterType(type);
        List<String> ticked = p.options().stream().filter(Option::ticked).map(Option::name).toList();
        p.applyFilterSheet();
        Assert.assertEquals(ticked, List.of(clicked[1]), "The \"" + type + "\" options selected in the " + section + " Details opened from \"" + clicked[1] + "\"");
    }

    @Then("every log of the {string} Details should be of the name clicked")
    public void everyLogShouldBeOfTheNameClicked(String section) {
        Assert.assertFalse(logs.isEmpty(), "The " + section + " Details opened from \"" + clicked[1] + "\" list no log");
        List<String> other = logs.stream().filter(l -> !isOfClicked(l)).map(Log::key).toList();
        Assert.assertTrue(other.isEmpty(), "The " + section + " Details opened from \"" + clicked[1] + "\" (" + clicked[0] + ") list other logs: " + other);
    }

    private boolean isOfClicked(Log l) {
        return switch (clicked[0]) {
            case "Operator" -> l.operator().equals(clicked[1]);
            case "Product" -> l.product().equals(clicked[1]);
            case "Event" -> l.event().equals(clicked[1]);
            default -> l.rows().stream().anyMatch(r -> r[0].equals(clicked[1]));
        };
    }

    @Then("the scrap/rejection count/quantity of the name clicked should be the same in the {string} Details")
    public void theCountOfTheNameClickedShouldBeTheDetails(String section) {
        long details = 0;
        for (Log l : logs) {
            if (clicked[0].equals("Operator") || clicked[0].equals("Product") || clicked[0].equals("Event")) details += measure(l.rows());
            else details += measure(l.rows().stream().filter(r -> r[0].equals(clicked[1])).toList());
        }
        Assert.assertEquals(String.valueOf(details), clicked[2], "\"" + clicked[1] + "\" in the " + clicked[0] + " list of the " + section + " Analysis against the " + unitWord() + " of the Details it opened (" + logs.size() + " logs)");
    }

    // ── the events against the machine's Control Plan ──

    /** The check's events popup read (nothing switched), closed with Done, and the Control Plan left without saving. */
    @When("User notes the event names of {string} in the machine's Control Plan and goes back")
    public void userNotesTheEventsOfTheCheck(String check) {
        ProductionPlanMachineControlPlanPage cp = new ProductionPlanMachineControlPlanPage(AppHooks.getDriver());
        cp.openEvents(check);
        Map<String, Boolean> states = cp.eventStates(check);
        // the popup ends with the check's "Default Reminder" (read to it above): an entry the reminder asks for is
        // logged with the event "Reminder" (2026-11-20 Details)
        boolean reminder = cp.visibleMessages().contains("Default Reminder");
        cp.closeEvents();
        cp.leaveMachineControlPlan();
        String enable = "controlPlan_enableToggle_" + ProductionPlanControlPlanPage.key(check) + "_";
        controlPlanEvents = states.keySet().stream().filter(k -> k.startsWith(enable)).map(k -> k.substring(enable.length()))
                .collect(java.util.stream.Collectors.toCollection(TreeSet::new));
        if (reminder) controlPlanEvents.add(SetupToProductionSteps.eventKey("Reminder"));
        Assert.assertFalse(controlPlanEvents.isEmpty(), "The machine's Control Plan lists no event under \"" + check + "\"");
        System.out.println("[Control Plan] " + check + " events: " + controlPlanEvents);
    }

    private List<String> notInControlPlan(java.util.Collection<String> events) {
        return events.stream().distinct().filter(e -> !controlPlanEvents.contains(SetupToProductionSteps.eventKey(e))).toList();
    }

    @Then("the event of every log in the {string} Details should be a {string} event of the Control Plan")
    public void everyLogShouldBeOfAControlPlanEvent(String section, String check) {
        Assert.assertFalse(logs.isEmpty(), "No " + section + " Details logs were read");
        List<String> other = notInControlPlan(logs.stream().map(Log::event).toList());
        Assert.assertTrue(other.isEmpty(), "The " + section + " Details " + detailsRange + " list events that are not " + check + " events of the machine's Control Plan "
                + controlPlanEvents + ": " + other);
    }

    @Then("every event in the {string} list should be a {string} event of the Control Plan")
    public void everyHighlightNameShouldBeAControlPlanEvent(String item, String check) {
        List<String> other = notInControlPlan(list(item).entries().keySet());
        Assert.assertTrue(other.isEmpty(), "The \"" + item + "\" highlight list names events that are not " + check + " events of the machine's Control Plan "
                + controlPlanEvents + ": " + other);
    }

    @Then("every highlight of the {string} Analysis should show {string}")
    public void everyHighlightShouldShow(String section, String dash) {
        List<Highlight> hs = page(section).highlights();
        Assert.assertFalse(hs.isEmpty(), "The " + section + " Analysis shows no highlight");
        List<Highlight> other = hs.stream().filter(h -> !h.name().equals(dash) || !h.count().equals(dash) || !h.share().equals(dash)).toList();
        Assert.assertTrue(other.isEmpty(), "The " + section + " Analysis highlights not \"" + dash + "\": " + other);
    }
}
