package StepDefinitions.insights.reports;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.testng.Assert;

import hooks.AppHooks;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pageObject.insights.reports.ReportPopupPage;
import pageObject.insights.reports.ReportPopupPage.FilterItem;
import pageObject.insights.reports.ReportRanges;
import pageObject.insights.reports.ReportsPage.Category;
import pageObject.insights.reports.ReportsPage.Download;
import pageObject.insights.reports.ReportsPage.Message;
import utilities.ReportFiles;
import utilities.ReportFiles.Content;

/**
 * A report popup's range (presets, the Custom calendar, the days it offers, a range limit), its Sort, Filter and Column
 * tabs read back in the saved file, Clear All, and closing it with and without changes.
 */
public class ReportPopupSteps {

    private ReportPopupPage popup;
    private final Map<String, String> presetRanges = new LinkedHashMap<>();
    private LocalDateTime presetsPickedAt;
    private List<LocalDate> picked = List.of();
    private Message dayMessage = Message.NONE;
    private String range;
    private Download download;
    private Content content;
    private String sortColumn;
    private List<ReportPopupPage.ColumnRow> columnRows = List.of();
    private FilterItem filterItem;
    private String closeQuestion;
    private final Map<String, Download> noDataDownloads = new LinkedHashMap<>();

    @SuppressWarnings("unused")
    public ReportPopupSteps(AppHooks hooks) { }

    private ReportPopupPage page() {
        if (popup == null || !popup.isOn(AppHooks.getDriver())) popup = new ReportPopupPage(AppHooks.getDriver());
        return popup;
    }

    private static LocalDate today() {
        return ReportRanges.shiftDay(LocalDateTime.now());
    }

    // ═══════════════════════════════════════════════════════
    //  THE POPUP
    // ═══════════════════════════════════════════════════════

    @When("User opens the {string} report category")
    public void userOpensTheReportCategory(String name) {
        Category category = page().categories().stream().filter(c -> c.name().equals(name)).findFirst().orElse(null);
        Assert.assertNotNull(category, "The Categories tab lists no \"" + name + "\"");
        page().openCategory(category);
        Assert.assertTrue(page().isPopupOpen(), "The \"" + name + "\" popup did not open");
    }

    @When("User picks its first sub category")
    public void userPicksItsFirstSubCategory() {
        String first = page().subCategories().get(0);
        page().pickSubCategory(first);
        Assert.assertEquals(page().subCategory(), first, "Report popup \"" + page().popupTitle() + "\": Sub Category after picking the first one offered");
    }

    @When("User sets the report popup's range to its longest preset")
    public void userSetsTheRangeToTheLongestPreset() {
        range = page().pickLongestPresetRange().range();
    }

    @When("User opens the report popup's range sheet")
    public void userOpensTheRangeSheet() {
        page().openRangeSheet();
    }

    @When("User picks each range preset in turn")
    public void userPicksEachRangePreset() {
        presetsPickedAt = LocalDateTime.now();
        List<String> labels = page().presetLabels();
        page().cancelRangeSheet();
        for (String label : labels) {
            if (label.equalsIgnoreCase("Custom")) continue;
            page().openRangeSheet();
            page().tapChip(label);
            presetRanges.put(label, page().applyRange());
        }
        System.out.println("[Report] presets: " + presetRanges);
    }

    @Then("each range preset should set the shift days it names, a shift day running from 08:00 to 07:59 the next morning")
    public void eachRangePresetShouldSetItsShiftDays() {
        Assert.assertFalse(presetRanges.isEmpty(), "The range sheet offered no preset but Custom");
        List<String> missed = new ArrayList<>();
        for (Map.Entry<String, String> e : presetRanges.entrySet()) {
            String expected = ReportRanges.preset(e.getKey(), presetsPickedAt);
            if (expected == null) missed.add(e.getKey() + ": a preset these checks do not know (it set " + e.getValue() + ")");
            else if (!expected.equals(e.getValue())) missed.add(e.getKey() + ": the popup shows " + e.getValue() + ", expected " + expected);
        }
        Assert.assertTrue(missed.isEmpty(), "Report popup range presets (picked at " + presetsPickedAt + ") - " + missed);
    }

    @When("User picks {string} on the range sheet")
    public void userPicksOnTheRangeSheet(String chip) {
        page().tapChip(chip);
    }

    @When("User picks from {int} days ago to yesterday on the Custom calendar")
    public void userPicksFromDaysAgoToYesterday(int daysAgo) {
        LocalDate from = today().minusDays(daysAgo), to = today().minusDays(1);
        dayMessage = page().pickDays(from, to);
        picked = List.of(from, to);
    }

    /** The days picked on the Custom calendar in this scenario: [from, to] (the machine section steps use them too). */
    public List<LocalDate> pickedDays() {
        return picked;
    }

    @When("User picks the same day {int} year(s) ago on the Custom calendar")
    public void userPicksTheSameDayYearsAgo(int years) {
        LocalDate day = today().minusYears(years);
        dayMessage = page().pickDays(day, day);
        picked = List.of(day, day);
    }

    @When("User picks yesterday alone on the Custom calendar")
    public void userPicksYesterdayAlone() {
        LocalDate day = today().minusDays(1);
        dayMessage = page().pickDays(day, day);
        picked = List.of(day, day);
    }

    @When("User picks the {int} days up to yesterday on the Custom calendar")
    public void userPicksTheDaysUpToYesterday(int days) {
        LocalDate to = today().minusDays(1), from = to.minusDays(days - 1L);
        dayMessage = page().pickDays(from, to);
        picked = List.of(from, to);
    }

    @Then("the Custom calendar should show the days picked")
    public void theCustomCalendarShouldShowTheDaysPicked() {
        Assert.assertEquals(dayMessage, Message.NONE, "Custom calendar: a message came when " + picked + " was picked");
        Assert.assertEquals(page().pickedDays(), picked, "Custom calendar: the range shown over its days");
    }

    @Then("the Custom calendar should refuse the last day with {string} and {string}")
    public void theCustomCalendarShouldRefuseTheLastDay(String title, String text) {
        Assert.assertEquals(dayMessage.title() + " / " + dayMessage.text(), title + " / " + text, "Custom calendar: the message when " + picked + " was picked (" + dayMessage + ")");
        Assert.assertEquals(page().pickedDays(), List.of(picked.get(0), picked.get(0)), "Custom calendar: the range shown over its days after the refused last day");
    }

    @Then("the Custom calendar should offer today")
    public void theCustomCalendarShouldOfferToday() {
        Assert.assertTrue(page().daysOffered().contains(today()), "Custom calendar: today " + today() + " is not offered. Offered: " + page().daysOffered());
    }

    @Then("the Custom calendar should offer no day after today")
    public void theCustomCalendarShouldOfferNoDayAfterToday() {
        List<LocalDate> later = page().daysOffered().stream().filter(d -> d.isAfter(today())).toList();
        Assert.assertTrue(later.isEmpty(), "Custom calendar: days after today " + today() + " are offered: " + later);
    }

    @When("User applies the range")
    public void userAppliesTheRange() {
        range = page().applyRange();
    }

    @When("User cancels the range sheet")
    public void userCancelsTheRangeSheet() {
        page().cancelRangeSheet();
    }

    @Then("the report popup's range should run from 08:00 of the first day picked to 07:59 after the last day picked")
    public void theRangeShouldRunOverTheDaysPicked() {
        Assert.assertEquals(range, ReportRanges.shown(picked.get(0), picked.get(1)), "Report popup: Selected Range after the Custom days " + picked + " were applied");
    }

    // ═══════════════════════════════════════════════════════
    //  THE FILTER SHEET
    // ═══════════════════════════════════════════════════════

    @When("User opens the report popup's filter sheet")
    public void userOpensTheFilterSheet() {
        page().openFilterSheet();
    }

    @When("User opens the {string} tab of the filter sheet")
    public void userOpensTheTabOfTheFilterSheet(String tab) {
        page().openSheetTab(tab);
    }

    @When("User picks {string} for the first sort column")
    public void userPicksForTheFirstSortColumn(String direction) {
        List<String> columns = page().sortColumns();
        Assert.assertFalse(columns.isEmpty(), "The filter sheet's Sort tab offers no column");
        sortColumn = columns.get(0);
        page().sortBy(sortColumn, direction);
    }

    @When("User reads the columns of the Column tab")
    public void userReadsTheColumnsOfTheColumnTab() {
        columnRows = page().columnRows();
        System.out.println("[Report] Column tab: " + columnRows);
    }

    @Then("every column of the Column tab should be ticked and fixed")
    public void everyColumnShouldBeTickedAndFixed() {
        Assert.assertFalse(columnRows.isEmpty(), "The Column tab lists no column");
        List<ReportPopupPage.ColumnRow> other = columnRows.stream().filter(c -> !c.ticked() || c.changeable()).toList();
        Assert.assertTrue(other.isEmpty(), "Column tab rows not ticked, or taking a tap: " + other);
    }

    @Then("the saved file's first sheet should have the Column tab's columns in the same order")
    public void theSavedFileShouldHaveTheColumnTabsColumns() {
        List<String> header = content.sheets().get(0).rows().get(0).stream().map(String::trim).toList();
        List<String> labels = columnRows.stream().map(ReportPopupPage.ColumnRow::label).toList();
        Assert.assertTrue(header.size() >= labels.size(), "The saved file's first sheet has fewer columns " + header + " than the Column tab lists " + labels);
        for (int i = 0; i < labels.size(); i++) {
            Assert.assertTrue(header.get(i).equalsIgnoreCase(labels.get(i)), "Column " + (i + 1) + " of the saved file is \"" + header.get(i) + "\", the Column tab lists \""
                    + labels.get(i) + "\" there (file " + header + ", Column tab " + labels + ")");
        }
    }

    @When("User unticks every item of the Filter tab")
    public void userUnticksEveryItemOfTheFilterTab() {
        Assert.assertFalse(page().filterItems().isEmpty(), "The Filter tab lists no item (drawers " + page().filterDrawers() + ")");
        page().untickEveryFilterItem();
    }

    @Then("every item of the Filter tab should be ticked")
    public void everyItemOfTheFilterTabShouldBeTicked() {
        List<FilterItem> items = page().filterItems();
        Assert.assertFalse(items.isEmpty(), "The Filter tab lists no item");
        Assert.assertTrue(items.stream().allMatch(FilterItem::ticked), "Filter tab rows not ticked: " + items.stream().filter(i -> !i.ticked()).toList());
    }

    @Then("the report popup's range should be back to the {string} preset")
    public void theRangeShouldBeBackToThePreset(String preset) {
        Assert.assertEquals(range, ReportRanges.preset(preset, LocalDateTime.now()), "Report popup: Selected Range after Clear All");
    }

    @When("User notes the first item of the Filter tab that has data")
    public void userNotesTheFirstFilterItem() {
        List<FilterItem> items = page().filterItems();
        filterItem = items.stream().filter(i -> i.count() > 0 && i.ticked()).findFirst().orElse(null);
        Assert.assertNotNull(filterItem, "The Filter tab shows no ticked item with data (count > 0): " + items + " (drawers " + page().filterDrawers() + ")");
    }

    @When("User unticks the noted item of the Filter tab")
    public void userUnticksTheNotedItem() {
        page().toggleFilterItem(filterItem);
    }

    @When("User clicks Clear All on the filter sheet")
    public void userClicksClearAll() {
        range = page().clearAll();
    }

    @When("User applies the filter sheet")
    public void userAppliesTheFilterSheet() {
        page().applyFilterSheet();
    }

    // ═══════════════════════════════════════════════════════
    //  DOWNLOAD AND THE FILE
    // ═══════════════════════════════════════════════════════

    @When("User downloads the report")
    public void userDownloadsTheReport() {
        download = page().download();
        content = null;
        if (download.phoneFile() != null) {
            Path file = ReportFiles.pullAdded(download.phoneFile());
            content = ReportFiles.read(file);
        }
        System.out.println("[Report] download " + download + " -> " + (content == null ? "no file" : content.summary()));
    }

    @Then("the download should be saved with {string} and {string}")
    public void theDownloadShouldBeSaved(String title, String text) {
        Assert.assertNotNull(download.savedAs(), "Download opened no Save screen; the app said " + download.message());
        Assert.assertEquals(download.message().title() + " / " + download.message().text(), title + " / " + text, "The app's message after SAVE");
        Assert.assertNotNull(content, "The saved file \"" + download.savedAs() + "\" was not found as one new file in the phone's Download folder");
    }

    @Then("the report popup should say {string} with {string} and save nothing")
    public void theReportPopupShouldSayAndSaveNothing(String title, String text) {
        Assert.assertNull(download.savedAs(), "Download opened Android's Save screen with \"" + download.savedAs() + "\"");
        Assert.assertEquals(download.message().title() + " / " + download.message().text(), title + " / " + text, "The app's message after Download (" + download.message() + ")");
    }

    private List<String> firstSheetColumn(String header) {
        List<List<String>> rows = content.sheets().get(0).rows();
        int index = -1;
        for (int i = 0; i < rows.get(0).size(); i++) if (rows.get(0).get(i).trim().equalsIgnoreCase(header)) index = i;
        Assert.assertTrue(index >= 0, "The saved file's first sheet has no column \"" + header + "\": " + rows.get(0));
        List<String> values = new ArrayList<>();
        for (List<String> row : rows.subList(1, rows.size())) if (row.size() > index && !row.get(index).isBlank()) values.add(row.get(index).trim());
        return values;
    }

    @Then("the saved file's rows should run from the {word} to the {word} value of the sort column")
    public void theSavedFilesRowsShouldBeSorted(String first, String last) {
        List<String> values = firstSheetColumn(sortColumn);
        Assert.assertTrue(values.size() >= 2, "The saved file has fewer than two rows to order by \"" + sortColumn + "\": " + values);
        List<String> sorted = new ArrayList<>(values);
        // a column of numbers (ids, hours) is ordered by value, anything else by its text
        boolean numbers = values.stream().allMatch(v -> v.matches("-?\\d+(\\.\\d+)?(E-?\\d+)?"));
        if (numbers) sorted.sort(java.util.Comparator.comparingDouble(Double::parseDouble));
        else sorted.sort(String.CASE_INSENSITIVE_ORDER);
        if (first.equals("highest")) java.util.Collections.reverse(sorted);
        Assert.assertEquals(values, sorted, "The saved file's \"" + sortColumn + "\" column, from its first row down, after " + (first.equals("highest") ? "Desc" : "Asc"));
    }

    @Then("the saved file should name the noted item")
    public void theSavedFileShouldNameTheNotedItem() {
        Assert.assertTrue(content.sheets().get(0).rows().stream().anyMatch(r -> r.contains(filterItem.name())),
                "The saved file's first sheet never names \"" + filterItem.name() + "\", which the Filter tab counts " + filterItem.count() + " for");
    }

    @Then("the saved file should not name the noted item")
    public void theSavedFileShouldNotNameTheNotedItem() {
        Assert.assertTrue(content.sheets().get(0).rows().stream().noneMatch(r -> r.contains(filterItem.name())),
                "The saved file's first sheet still has rows of \"" + filterItem.name() + "\", unticked in the Filter tab");
    }

    @Then("the saved file's name should carry the days picked")
    public void theSavedFilesNameShouldCarryTheDaysPicked() {
        String expected = picked.get(0) + "_to_" + picked.get(1).plusDays(1);
        Assert.assertTrue(download.savedAs().contains(expected), "The saved file \"" + download.savedAs() + "\" does not carry " + expected);
    }

    @Then("the saved file's reporting period should be the days picked")
    public void theSavedFilesPeriodShouldBeTheDaysPicked() {
        String period = content.info().getOrDefault("Reporting Period", "").replaceAll("\\s+", " ");
        Assert.assertEquals(period, picked.get(0) + " to " + picked.get(1).plusDays(1), "The saved file's Info sheet \"Reporting Period\"");
    }

    // ═══════════════════════════════════════════════════════
    //  THE FILES AGAINST THE APP'S SCREENS
    // ═══════════════════════════════════════════════════════

    /** The status hours a Downtime Summary file shows for the machine: status -> seconds. */
    private final Map<String, Integer> fileStatusSeconds = new LinkedHashMap<>();
    private int pdfRunningSeconds = -1;
    private int pdfOtherSeconds = -1;

    @When("User picks the {string} sub category")
    public void userPicksTheSubCategory(String sub) {
        page().pickSubCategory(sub);
        Assert.assertEquals(page().subCategory(), sub, "Report popup \"" + page().popupTitle() + "\": Sub Category");
    }

    /**
     * The machine's row of the first sheet: its status columns are the ones between "Total Hours" and the first "(%)"
     * column, in fractions of a day.
     */
    @When("User notes each status's hours the saved file shows for {string}")
    public void userNotesEachStatusHoursForTheMachine(String machineRaw) {
        String machine = hmi.HmiRunData.resolve(machineRaw);
        List<List<String>> rows = content.sheets().get(0).rows();
        List<String> header = rows.get(0);
        int name = header.indexOf("Machine Name"), total = header.indexOf("Total Hours");
        Assert.assertTrue(name >= 0 && total >= 0, "The saved file's first sheet has no \"Machine Name\" and \"Total Hours\" columns: " + header);
        List<String> row = rows.stream().filter(r -> r.size() > name && r.get(name).equals(machine)).findFirst().orElse(null);
        Assert.assertNotNull(row, "The saved Downtime Summary file has no row for \"" + machine + "\"");
        fileStatusSeconds.clear();
        for (int i = total + 1; i < header.size() && !header.get(i).endsWith("(%)"); i++) {
            fileStatusSeconds.put(header.get(i).trim(), (int) Math.round(Double.parseDouble(row.get(i)) * 86400));
        }
        fileStatusSeconds.put("Total Hours", (int) Math.round(Double.parseDouble(row.get(total)) * 86400));
        System.out.println("[Report] " + machine + " in the file (seconds): " + fileStatusSeconds);
    }

    private static final java.util.regex.Pattern PDF_HOURS = java.util.regex.Pattern.compile("\\s+(\\d+)h (\\d+)m\\s+(\\d+)h (\\d+)m\\s+[\\d.]+%");

    @When("User notes the running and other hours the saved PDF shows for {string}")
    public void userNotesTheRunningAndOtherHours(String machineRaw) {
        String machine = hmi.HmiRunData.resolve(machineRaw);
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(java.util.regex.Pattern.quote(machine) + PDF_HOURS.pattern()).matcher(content.pdfText());
        Assert.assertTrue(m.find(), "The saved Machine Status PDF has no line \"" + machine + " <running> <other statuses> <run share>%\": " + content.pdfText());
        pdfRunningSeconds = Integer.parseInt(m.group(1)) * 3600 + Integer.parseInt(m.group(2)) * 60;
        pdfOtherSeconds = Integer.parseInt(m.group(3)) * 3600 + Integer.parseInt(m.group(4)) * 60;
        System.out.println("[Report] " + machine + " in the PDF: running " + pdfRunningSeconds + " s, other " + pdfOtherSeconds + " s");
    }

    /**
     * The report's day picked by date on the machine's Downtime Summary - not by "yesterday", which counts from the day
     * the Summary opens on (2026-11-24 it opened on 23 Nov, so its "yesterday" was 22 Nov).
     */
    @When("User picks the report's day in the Downtime Summary's date picker")
    public void userPicksTheReportsDayInTheDowntimeSummary() {
        Assert.assertNotNull(range, "No report range was applied in this scenario");
        LocalDate day = LocalDate.parse(range.substring(0, 9), java.time.format.DateTimeFormatter.ofPattern("dd MMM yy", java.util.Locale.ENGLISH));
        pageObject.insights.machines.DowntimeSummaryPage summary = new pageObject.insights.machines.DowntimeSummaryPage(AppHooks.getDriver());
        summary.pickDate(day);
        Assert.assertEquals(summary.range(), range, "Downtime Summary: its Selected Range after the report's day " + day + " was picked");
    }

    /** A Stopped event of the Downtime Details report: shift, operator, product and seconds. */
    private record StopRow(String shift, String operator, String product, int seconds) {
    }

    private final List<StopRow> reportStops = new ArrayList<>();

    @When("User notes the Stopped events the saved file lists for {string}")
    public void userNotesTheStoppedEventsOfTheFile(String machineRaw) {
        String machine = hmi.HmiRunData.resolve(machineRaw);
        List<List<String>> rows = content.sheets().get(0).rows();
        List<String> header = rows.get(0);
        int m = header.indexOf("Machine Name"), s = header.indexOf("Shift Name"), o = header.indexOf("Operator Name"), p = header.indexOf("Product Name"),
                d = header.indexOf("Duration");
        Assert.assertTrue(m >= 0 && s >= 0 && o >= 0 && p >= 0 && d >= 0, "The Downtime Details file's first sheet lacks Machine / Shift / Operator / Product Name or Duration: " + header);
        reportStops.clear();
        for (List<String> r : rows.subList(1, rows.size())) {
            if (r.size() <= d || !r.get(m).equals(machine)) continue;
            reportStops.add(new StopRow(r.get(s).trim(), r.get(o).trim(), r.get(p).trim(), (int) Math.round(Double.parseDouble(r.get(d)) * 86400)));
        }
        Assert.assertFalse(reportStops.isEmpty(), "The Downtime Details file lists no Stopped event of \"" + machine + "\" for its range: nothing to compare");
        System.out.println("[Report] " + reportStops.size() + " Stopped events in the file: " + reportStops);
    }

    @When("User picks the report's day as a custom range in the Downtime Details filters")
    public void userPicksTheReportsDayInTheDowntimeDetails() {
        Assert.assertNotNull(range, "No report range was applied in this scenario");
        LocalDate day = LocalDate.parse(range.substring(0, 9), java.time.format.DateTimeFormatter.ofPattern("dd MMM yy", java.util.Locale.ENGLISH));
        new pageObject.insights.machines.DowntimeDetailsPage(AppHooks.getDriver()).pickCustomRange(day, day);
    }

    @Then("the Downtime Details should list the same Stopped events as the report, each with its shift, operator, product and duration")
    public void theDowntimeDetailsShouldListTheSameStops() {
        List<pageObject.insights.machines.DowntimeDetailsPage.Event> events = new pageObject.insights.machines.DowntimeDetailsPage(AppHooks.getDriver()).events();
        List<pageObject.insights.machines.DowntimeDetailsPage.Event> unmatched = new ArrayList<>(events);
        List<String> missed = new ArrayList<>();
        for (StopRow r : reportStops) {
            pageObject.insights.machines.DowntimeDetailsPage.Event hit = null;
            for (pageObject.insights.machines.DowntimeDetailsPage.Event e : unmatched) {
                if (e.shift().equals(r.shift()) && e.lines().contains(r.operator()) && e.lines().contains(r.product()) && Math.abs(e.seconds() - r.seconds()) <= 1) {
                    hit = e;
                    break;
                }
            }
            if (hit == null) missed.add("in the report only: " + r);
            else unmatched.remove(hit);
        }
        for (pageObject.insights.machines.DowntimeDetailsPage.Event e : unmatched) missed.add("on the Details screen only: " + e.label() + " " + e.lines());
        Assert.assertTrue(missed.isEmpty(), "Downtime Details report (" + reportStops.size() + " Stopped events) against the Downtime Details screen (" + events.size() + ") - " + missed);
    }

    /** The request numbers of the Maintenance Details report by type: "PM" / "BDM" -> RQ numbers. */
    private final Map<String, java.util.Set<String>> reportRequests = new LinkedHashMap<>();
    private pageObject.insights.maintenance.CompletedMaintenancePage completed;

    @When("User notes the requests the saved file lists, by maintenance type")
    public void userNotesTheRequestsByType() {
        List<List<String>> rows = content.sheets().get(0).rows();
        List<String> header = rows.get(0);
        int id = header.indexOf("Request ID"), type = header.indexOf("Maintenance Type");
        Assert.assertTrue(id >= 0 && type >= 0, "The Maintenance Details file's first sheet has no \"Request ID\" and \"Maintenance Type\": " + header);
        reportRequests.clear();
        reportRequests.put("PM", new java.util.LinkedHashSet<>());
        reportRequests.put("BDM", new java.util.LinkedHashSet<>());
        for (List<String> r : rows.subList(1, rows.size())) {
            if (r.size() <= type || r.get(id).isBlank()) continue;
            String kind = r.get(type).contains("(PM)") ? "PM" : r.get(type).contains("(BDM)") ? "BDM" : r.get(type);
            reportRequests.computeIfAbsent(kind, k -> new java.util.LinkedHashSet<>()).add(r.get(id).trim());
        }
        System.out.println("[Report] requests in the file: " + reportRequests);
    }

    @Then("the Maintenance Tracker's Completed tile should count the report's PM and BDM requests together")
    public void theCompletedTileShouldCountPmAndBdm() {
        int pm = reportRequests.getOrDefault("PM", java.util.Set.of()).size(), bdm = reportRequests.getOrDefault("BDM", java.util.Set.of()).size();
        int tile = new pageObject.insights.maintenance.CompletedMaintenancePage(AppHooks.getDriver()).trackerCompletedCount();
        Assert.assertEquals(tile, pm + bdm, "Maintenance Tracker: the Completed tile against the report's PM (" + pm + ") and BDM (" + bdm + ") requests together");
    }

    @When("User opens the Completed list of the Maintenance Tracker")
    public void userOpensTheCompletedList() {
        completed = new pageObject.insights.maintenance.CompletedMaintenancePage(AppHooks.getDriver());
        completed.openFromTracker();
    }

    @Then("the Completed list's range should be the report's range")
    public void theCompletedListsRangeShouldBeTheReportsRange() {
        java.time.format.DateTimeFormatter longYear = java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy", java.util.Locale.ENGLISH);
        java.time.format.DateTimeFormatter shortYear = java.time.format.DateTimeFormatter.ofPattern("dd MMM yy", java.util.Locale.ENGLISH);
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d{2} \\w{3} \\d{4}) (\\d{2}:\\d{2}) to (\\d{2} \\w{3} \\d{4}) (\\d{2}:\\d{2})").matcher(completed.range());
        Assert.assertTrue(m.matches(), "The Completed list's Selected Range does not read \"dd MMM yyyy HH:mm to dd MMM yyyy HH:mm\": " + completed.range());
        String shown = LocalDate.parse(m.group(1), longYear).format(shortYear) + " " + m.group(2) + " to " + LocalDate.parse(m.group(3), longYear).format(shortYear) + " " + m.group(4);
        Assert.assertEquals(shown, range, "The Completed list's Selected Range against the report's range");
    }

    /** The tab's own count against the report - the list is not scrolled (user, 2026-11-24: the tabs show the counts). */
    @Then("the Completed list's {string} tab should count the report's {word} requests")
    public void theCompletedListsTabShouldCountTheRequests(String tab, String kind) {
        java.util.Set<String> expected = reportRequests.getOrDefault(kind, java.util.Set.of());
        Assert.assertEquals(completed.tabCount(tab), expected.size(), "The Completed list's \"" + tab + "\" count against the report's " + kind + " requests " + expected);
    }

    /** The session the Summary still shows "In Progress" on the report's day: its status and seconds (none: null). */
    private pageObject.insights.machines.DowntimeSessions.Session openSession;

    /**
     * With no status card selected the list shows every status, newest on top: a session still "In Progress" is the top
     * card. 2026-11-24: 23 Nov's Waiting session from 20:00 was still "In Progress" a day later - the app's card counts
     * it, the report leaves it out (it counts closed sessions).
     */
    @When("User notes the session still in progress on the report's day, if there is one")
    public void userNotesTheSessionStillInProgress() {
        openSession = null;
        List<utilities.ScreenSnapshot.Node> nodes = utilities.ScreenSnapshot.read(AppHooks.getDriver());
        for (utilities.ScreenSnapshot.Node n : nodes) {
            if (!n.id().startsWith("sessionsPage_sessionItem_") || !n.desc().contains(pageObject.insights.machines.DowntimeSessions.IN_PROGRESS)) continue;
            openSession = pageObject.insights.machines.DowntimeSessions.parse(n.desc(), List.of());
        }
        System.out.println("[Report] session still in progress on the report's day: " + (openSession == null ? "none" : openSession));
        if (openSession != null) {
            io.qameta.allure.Allure.addAttachment("Session still in progress on the report's day", "text/plain",
                    openSession.status() + " from " + openSession.start() + ", " + openSession.duration() + " - the app's card counts it, the report leaves it out");
        }
    }

    private Map<String, Integer> statusCardSeconds() {
        Map<String, Integer> cards = new LinkedHashMap<>();
        for (Map.Entry<String, pageObject.insights.machines.DowntimeSummaryPage.Tile> e
                : new pageObject.insights.machines.DowntimeSummaryPage(AppHooks.getDriver()).tiles().entrySet()) {
            cards.put(e.getKey(), pageObject.insights.machines.DowntimeSessions.seconds(e.getValue().duration()));
        }
        // the report counts closed sessions only: the one still in progress is taken off its card
        if (openSession != null) cards.computeIfPresent(openSession.status(), (k, v) -> v - openSession.seconds());
        System.out.println("[Report] status cards (seconds" + (openSession == null ? "" : ", without the session in progress") + "): " + cards);
        return cards;
    }

    /** The app's statuses that the report has no column for and counts in its "No Data" column (build 1.0.25). */
    private static final List<String> REPORT_NO_DATA_STATUSES = List.of("Data Lost", "HMI Off", "Bypass");

    /**
     * The cards as the report groups them: build 1.0.25's Downtime Summary report has one "No Data" column for the
     * time the machine sent no status. 27 Nov, two accounts: report "No Data" 6m 25s, the app's "Data Lost" card
     * 6m 25s and no "No Data" card. A status the report does have its own column for is left as it is.
     */
    private Map<String, Integer> foldedIntoReportNoData(Map<String, Integer> cards) {
        if (!fileStatusSeconds.containsKey("No Data")) return cards;
        Map<String, Integer> folded = new LinkedHashMap<>(cards);
        List<String> moved = new ArrayList<>();
        for (String status : REPORT_NO_DATA_STATUSES) {
            if (fileStatusSeconds.containsKey(status) || !folded.containsKey(status)) continue;
            int seconds = folded.remove(status);
            folded.merge("No Data", seconds, Integer::sum);
            moved.add(status);
        }
        if (!moved.isEmpty()) System.out.println("[Report] the report's No Data column counts the cards " + moved + ": " + folded);
        return folded;
    }

    /** A card of an hour or more shows hours and minutes only: one minute either way is the rounding. */
    private static final int ROUNDING = 60;

    @Then("every status card should show the hours the Downtime Summary report shows for that status, leaving out a session still in progress")
    public void everyStatusCardShouldShowTheReportHours() {
        Assert.assertFalse(fileStatusSeconds.isEmpty(), "The Downtime Summary file's hours were not noted");
        Map<String, Integer> cards = foldedIntoReportNoData(statusCardSeconds());
        List<String> missed = new ArrayList<>();
        for (Map.Entry<String, Integer> e : fileStatusSeconds.entrySet()) {
            if (e.getKey().equals("Total Hours")) continue;
            int card = cards.getOrDefault(e.getKey(), 0);
            if (Math.abs(card - e.getValue()) > ROUNDING) {
                missed.add(e.getKey() + ": report " + pageObject.insights.machines.DowntimeSessions.text(e.getValue()) + ", card "
                        + (cards.containsKey(e.getKey()) ? pageObject.insights.machines.DowntimeSessions.text(card) : "none"));
            }
        }
        for (Map.Entry<String, Integer> e : cards.entrySet()) {
            if (!fileStatusSeconds.containsKey(e.getKey()) && e.getValue() > 0) missed.add(e.getKey() + ": card " + pageObject.insights.machines.DowntimeSessions.text(e.getValue()) + ", no column in the report");
        }
        Assert.assertTrue(missed.isEmpty(), "Yesterday's Downtime Summary report against the machine's Downtime Summary status cards - " + missed);
    }

    @Then("the Running card should show the running hours the Machine Status report shows")
    public void theRunningCardShouldShowThePdfRunningHours() {
        Assert.assertTrue(pdfRunningSeconds >= 0, "The Machine Status PDF's hours were not noted");
        int card = statusCardSeconds().getOrDefault("Running", 0);
        Assert.assertTrue(Math.abs(card - pdfRunningSeconds) <= ROUNDING, "Running: Machine Status report " + pageObject.insights.machines.DowntimeSessions.text(pdfRunningSeconds)
                + ", Downtime Summary card " + pageObject.insights.machines.DowntimeSessions.text(card));
    }

    @Then("the other status cards together should show the other hours the Machine Status report shows, leaving out a session still in progress")
    public void theOtherCardsShouldShowThePdfOtherHours() {
        int other = statusCardSeconds().entrySet().stream().filter(e -> !e.getKey().equals("Running")).mapToInt(Map.Entry::getValue).sum();
        Assert.assertTrue(Math.abs(other - pdfOtherSeconds) <= ROUNDING * 2, "Other statuses: Machine Status report " + pageObject.insights.machines.DowntimeSessions.text(pdfOtherSeconds)
                + ", Downtime Summary cards but Running together " + pageObject.insights.machines.DowntimeSessions.text(other));
    }

    @Then("the saved file should list the signed-in user with a duration and an open count")
    public void theSavedFileShouldListTheSignedInUser() {
        String user = ReportCategorySteps.signedInUser();
        List<List<String>> rows = content.sheets().get(0).rows();
        List<String> row = rows.stream().filter(r -> !r.isEmpty() && r.get(0).trim().equalsIgnoreCase(user)).findFirst().orElse(null);
        Assert.assertNotNull(row, "The saved App Usage file does not list the signed-in user \"" + user + "\": " + rows);
        Assert.assertTrue(row.size() >= 4 && !row.get(2).isBlank(), "App Usage: \"" + user + "\" has no duration: " + row);
        Assert.assertTrue(row.get(3).matches("\\d+(\\.0)?") && Double.parseDouble(row.get(3)) >= 1, "App Usage: \"" + user + "\" has no open count of 1 or more: " + row);
    }

    // ═══════════════════════════════════════════════════════
    //  CLOSING
    // ═══════════════════════════════════════════════════════

    @When("User clicks the report popup's X")
    public void userClicksTheReportPopupsX() {
        closeQuestion = page().clickPopupClose();
    }

    @Then("the report popup should close without asking")
    public void theReportPopupShouldCloseWithoutAsking() {
        Assert.assertEquals(closeQuestion, "", "Report popup: its X without a change asked to confirm");
    }

    @Then("the report popup should ask {string}")
    public void theReportPopupShouldAsk(String question) {
        Assert.assertTrue(closeQuestion != null && closeQuestion.startsWith(question), "Report popup: after its X with a change the Confirmation Alert should ask \"" + question + "\"; it showed \"" + closeQuestion + "\"");
    }

    @When("User answers {string} on the report's Confirmation Alert")
    public void userAnswersOnTheReportsConfirmationAlert(String answer) {
        Assert.assertEquals(answer, "Yes, Exit", "This step answers \"Yes, Exit\" only");
        page().answerYesExit();
    }

    // ═══════════════════════════════════════════════════════
    //  A DAY WITHOUT DATA, EVERY REPORT
    // ═══════════════════════════════════════════════════════

    @When("User downloads every report with a sub category for the same day {int} years ago")
    public void userDownloadsEveryReportForADayYearsAgo(int years) {
        LocalDate day = today().minusYears(years);
        for (Category c : page().categories()) {
            page().openCategory(c);
            if (!page().hasSubCategoryField()) {
                page().closePopup();
                continue;
            }
            String first = page().subCategories().get(0);
            if (!first.equals(page().subCategory())) page().pickSubCategory(first);
            String kind = page().awaitEntityFieldFor(first);
            if (kind != null) page().pickEntity(page().entityOptionsOnFirstScreen().get(0));
            if (page().hasHealthField()) page().pickHealth(page().healthOptionsOnFirstScreen().get(0));
            page().openRangeSheet();
            page().tapChip("Custom");
            page().pickDays(day, day);
            page().applyRange();
            Download d = page().download();
            if (d.phoneFile() != null) ReportFiles.pullAdded(d.phoneFile());
            noDataDownloads.put(c.name() + " > " + first, d);
            page().closePopup();
        }
        System.out.println("[Report] a day without data (" + day + "): " + noDataDownloads);
    }

    @Then("every one of those downloads should say {string} with {string} and save nothing")
    public void everyOneOfThoseDownloadsShouldSay(String title, String text) {
        Assert.assertFalse(noDataDownloads.isEmpty(), "No report was downloaded");
        List<String> missed = new ArrayList<>();
        for (Map.Entry<String, Download> e : noDataDownloads.entrySet()) {
            Download d = e.getValue();
            if (d.savedAs() != null || !(d.message().title() + " / " + d.message().text()).equals(title + " / " + text)) {
                missed.add(e.getKey() + ": " + (d.savedAs() != null ? "saved \"" + d.savedAs() + "\"" : d.message().toString()));
            }
        }
        Assert.assertTrue(missed.isEmpty(), "Reports for a day without data that did not say \"" + title + " / " + text + "\" - " + missed);
    }
}
