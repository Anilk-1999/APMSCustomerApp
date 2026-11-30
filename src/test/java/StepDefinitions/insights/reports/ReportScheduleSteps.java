package StepDefinitions.insights.reports;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.testng.Assert;

import hmi.HmiRunData;
import hooks.AppHooks;
import io.cucumber.java.After;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pageObject.insights.reports.ReportSchedulesPage;
import pageObject.insights.reports.ReportSchedulesPage.Row;
import pageObject.insights.reports.ReportsPage.Message;

/**
 * Insights > Report > Schedules: the list, a schedule created for the signed-in user only (name "AutoSchedule_..."),
 * read back on View, edited, and deleted; the form's required fields, its close confirmation and the name length.
 */
public class ReportScheduleSteps {

    private ReportSchedulesPage schedules;
    private List<Row> listed;
    private Integer countBefore;
    private final Map<String, String> saved = new LinkedHashMap<>();
    private Row created;
    private boolean deleted;
    private Message lastMessage;
    private String filterTitle;
    private String alert;
    private String typedName;
    private final Map<String, String> notes = new LinkedHashMap<>();
    private final Map<String, String> viewNotes = new LinkedHashMap<>();

    @SuppressWarnings("unused")
    public ReportScheduleSteps(AppHooks hooks) { }

    private ReportSchedulesPage page() {
        if (schedules == null || !schedules.isOn(AppHooks.getDriver())) schedules = new ReportSchedulesPage(AppHooks.getDriver());
        return schedules;
    }

    private Row newRow() {
        Assert.assertNotNull(created, "No schedule was created in this scenario yet");
        return created;
    }

    /** A schedule this scenario created and did not delete is deleted, and whatever form or dialog is open is closed. */
    @After(value = "@reportschedules", order = 20005)
    public void deleteTheScheduleThisScenarioMade() {
        try {
            if (page().deleteDialog(0).length() > 0) page().closeDeleteDialog();
            if (!page().formTitle(0).isEmpty()) {
                if (!page().clickClose().isEmpty()) page().confirmExit();
            }
            String name = saved.get("Name");
            if (name == null || deleted || !name.startsWith("AutoSchedule_")) return;
            Row row = page().rowNamed(name);
            if (row == null) return;
            page().swipeRow(row);
            page().clickDelete(row);
            page().deleteDialog(8);
            System.out.println("[Schedules] clean-up: deleted " + row.number() + " " + name + " -> " + page().confirmDelete());
        } catch (RuntimeException e) {
            System.out.println("[Schedules] clean-up could not finish: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════════════════════════
    //  THE LIST
    // ═══════════════════════════════════════════════════════

    @When("User opens the {string} tab of the Reports screen")
    public void userOpensTheTabOfTheReportsScreen(String tab) {
        page().openTab(tab);
    }

    @Then("the Schedules list should be displayed")
    public void theSchedulesListShouldBeDisplayed() {
        Assert.assertTrue(page().isListShown(10), "Reports > Schedules: the list with its \"+\" did not show within 10 s. On screen: " + page().visibleMessages());
    }

    @When("User reads every schedule of the Schedules list")
    public void userReadsEverySchedule() {
        listed = page().rows();
        if (countBefore == null) countBefore = listed.size();
        System.out.println("[Schedules] " + listed.size() + " listed: " + listed.stream().map(r -> r.number() + " " + r.name()).toList());
    }

    @Then("every schedule should show its number, name, report category and email note")
    public void everyScheduleShouldShowItsDetails() {
        Assert.assertFalse(listed.isEmpty(), "Reports > Schedules lists no schedule: nothing to check");
        List<String> missed = new ArrayList<>();
        for (Row r : listed) {
            if (!r.number().matches("#RSA\\d+") || r.name().isBlank() || r.category().isBlank() || !r.note().startsWith("An email will be sent")) {
                missed.add(r.toString());
            }
        }
        Assert.assertTrue(missed.isEmpty(), "Schedules list: rows without \"#RSA<number>\", a name, a report category or an email note \"An email will be sent ...\": " + missed);
    }

    @Then("the Schedules tab's count should equal the number of schedules listed")
    public void theSchedulesTabsCountShouldEqualTheNumberListed() {
        Assert.assertEquals(page().tabs().get("Schedules"), String.valueOf(listed.size()), "Reports screen: the count on the Schedules tab against the rows it lists");
    }

    @Then("the Schedules list should hold one schedule more than before")
    public void theSchedulesListShouldHoldOneMore() {
        Assert.assertNotNull(countBefore, "The schedules were not counted before");
        Assert.assertEquals(page().rows().size(), countBefore + 1, "Schedules list: rows after the new schedule was saved (before: " + countBefore + ")");
    }

    @Then("the Schedules list should hold as many schedules as before")
    public void theSchedulesListShouldHoldAsManyAsBefore() {
        Assert.assertNotNull(countBefore, "The schedules were not counted before");
        Assert.assertEquals(page().rows().size(), (int) countBefore, "Schedules list: rows now against before this scenario");
    }

    @Then("the new schedule should be listed with its name and report category")
    public void theNewScheduleShouldBeListed() {
        Row row = page().rowNamed(saved.get("Name"));
        Assert.assertNotNull(row, "Schedules list: no row named \"" + saved.get("Name") + "\"");
        Assert.assertEquals(row.category(), saved.get("Category"), "Schedules list: report category of the row \"" + row.name() + "\" " + row.number());
        if (created != null) Assert.assertEquals(row.number(), created.number(), "Schedules list: number of the schedule \"" + row.name() + "\" after the edit");
        created = row;
    }

    @Then("the new schedule should still be listed")
    public void theNewScheduleShouldStillBeListed() {
        Assert.assertNotNull(page().rowNamed(saved.get("Name")), "Schedules list: the schedule \"" + saved.get("Name") + "\" is gone, though Delete was not confirmed");
    }

    @Then("the new schedule should no longer be listed")
    public void theNewScheduleShouldNoLongerBeListed() {
        Assert.assertNull(page().rowNamed(saved.get("Name")), "Schedules list: the deleted schedule \"" + saved.get("Name") + "\" is still listed");
    }

    // ═══════════════════════════════════════════════════════
    //  THE FORM
    // ═══════════════════════════════════════════════════════

    @When("User clicks the add schedule button")
    public void userClicksTheAddScheduleButton() {
        page().clickAdd();
    }

    @Then("the schedule form {string} should be displayed")
    public void theFormShouldBeDisplayed(String title) {
        Assert.assertEquals(page().formTitle(10), title, "Reports > Schedules: the form's title");
    }

    @Then("the schedule form {string} should still be displayed")
    public void theFormShouldStillBeDisplayed(String title) {
        Assert.assertEquals(page().formTitle(2), title, "Reports > Schedules: the form's title after Submit was refused");
    }

    @When("User enters a new schedule name starting with {string}")
    public void userEntersANewScheduleName(String prefix) {
        String name = prefix + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        page().typeName(name);
        Assert.assertEquals(page().name(), name, "Schedule form: the name box after typing");
        saved.put("Name", name);
    }

    @When("User picks the first report category whose sub categories include {string}")
    public void userPicksTheFirstCategoryWithTheSubCategory(String sub) {
        List<String> tried = new ArrayList<>();
        for (String category : page().categoryOptions()) {
            page().pickCategory(category);
            List<String> subs = page().subCategoryOptions();
            if (subs.contains(sub)) {
                saved.put("Category", category);
                return;
            }
            tried.add(category + " " + subs);
        }
        Assert.fail("Schedule form: no report category offers the sub category \"" + sub + "\": " + tried);
    }

    @When("User picks {string} as the schedule's sub category")
    public void userPicksTheSubCategory(String sub) {
        page().pickSubCategoryOfSchedule(sub);
        saved.put("Sub Category", sub);
    }

    @When("User picks {string} as the schedule's machine")
    public void userPicksTheMachine(String machine) {
        String value = HmiRunData.resolve(machine);
        page().pickEntityOfSchedule(value);
        saved.put("Machine", value);
    }

    @When("User picks {string} as the email frequency")
    public void userPicksTheEmailFrequency(String frequency) {
        page().pickFrequency(frequency);
        saved.put("Email Frequency", frequency);
    }

    @Then("the email frequency note should read {string}")
    public void theEmailFrequencyNoteShouldRead(String note) {
        Assert.assertEquals(page().frequencyNote(), note, "Schedule form: the note under Email Frequency \"" + saved.get("Email Frequency") + "\"");
    }

    @When("User applies the schedule's filter as it is")
    public void userAppliesTheSchedulesFilter() {
        filterTitle = page().applyFilterAsItIs();
    }

    @Then("the schedule's filter sheet should have been {string}")
    public void theSchedulesFilterSheetShouldHaveBeen(String title) {
        Assert.assertEquals(filterTitle, title, "Schedule form: the title of the sheet its Filter button opened");
    }

    @When("User adds the signed-in user to the schedule")
    public void userAddsTheSignedInUser() {
        page().addUser(ReportCategorySteps.signedInUser(), ReportCategorySteps.signedInEmail());
    }

    @Then("the schedule should list only the signed-in user with the count {string}")
    public void theScheduleShouldListOnlyTheSignedInUser(String count) {
        List<ReportSchedulesPage.User> users = page().users();
        Assert.assertEquals(users.size(), 1, "Schedule form: users under User Subscription " + users);
        Assert.assertEquals(users.get(0).email(), ReportCategorySteps.signedInEmail(), "Schedule form: the one user's e-mail against the signed-in user's");
        Assert.assertEquals(page().userCount(), count, "Schedule form: the count after \"User Subscription\"");
    }

    @When("User submits the schedule form")
    public void userSubmitsTheScheduleForm() {
        lastMessage = page().submit();
    }

    @When("User submits the schedule form expecting it to be refused")
    public void userSubmitsTheScheduleFormExpectingRefusal() {
        page().submitExpectingErrors();
    }

    @Then("the app should say {string} with {string}")
    public void theAppShouldSay(String title, String text) {
        Assert.assertNotNull(lastMessage, "No message was read after the last action");
        Assert.assertEquals(lastMessage.title() + " / " + lastMessage.text(), title + " / " + text, "Reports > Schedules: the app's message (" + lastMessage + ")");
    }

    @When("User opens the new schedule")
    public void userOpensTheNewSchedule() {
        page().openView(newRow());
    }

    @Then("the schedule form should show the new schedule's number")
    public void theScheduleFormShouldShowTheNewSchedulesNumber() {
        Assert.assertEquals(page().number(), newRow().number(), "Schedule form: the schedule's number against its row in the list");
    }

    @Then("the schedule form should show the name, report category, sub category, machine and email frequency it was saved with")
    public void theScheduleFormShouldShowTheSavedValues() {
        Map<String, String> shown = page().fields();
        for (Map.Entry<String, String> e : saved.entrySet()) {
            Assert.assertEquals(shown.get(e.getKey()), e.getValue(), "Schedule form \"" + page().formTitle(0) + "\": " + e.getKey() + " (shows " + shown + ")");
        }
    }

    @When("User closes the schedule form with its X")
    public void userClosesTheScheduleFormWithItsX() {
        alert = page().clickClose();
    }

    @Then("the Confirmation Alert should ask {string}")
    public void theConfirmationAlertShouldAsk(String question) {
        Assert.assertTrue(alert != null && alert.startsWith(question), "Schedule form: after its X the Confirmation Alert should ask \"" + question + "\"; it showed \"" + alert + "\"");
    }

    @When("User answers {string} on the Confirmation Alert")
    public void userAnswersOnTheConfirmationAlert(String answer) {
        Assert.assertEquals(answer, "Yes, Exit", "This step answers the Confirmation Alert with \"Yes, Exit\" only");
        page().confirmExit();
    }

    @When("User swipes the new schedule's row from right to left")
    public void userSwipesTheNewSchedulesRow() {
        page().swipeRow(newRow());
    }

    @When("User clicks Edit on the new schedule's row")
    public void userClicksEditOnTheNewSchedulesRow() {
        page().clickEdit(newRow());
    }

    @When("User clicks Delete on the new schedule's row")
    public void userClicksDeleteOnTheNewSchedulesRow() {
        page().clickDelete(newRow());
    }

    @Then("the schedule form's {string} field should not take a tap")
    public void theScheduleFormsFieldShouldNotTakeATap(String label) {
        Assert.assertFalse(page().isFieldTappable(label), "Edit Schedule Report: the " + label + " field takes a tap, so it can be changed on Edit");
    }

    @Then("the schedule form's {string} field should take a tap")
    public void theScheduleFormsFieldShouldTakeATap(String label) {
        Assert.assertTrue(page().isFieldTappable(label), "Edit Schedule Report: the " + label + " field takes no tap, so it cannot be changed on Edit");
    }

    @When("User adds {string} to the end of the schedule name")
    public void userAddsToTheEndOfTheScheduleName(String more) {
        String name = saved.get("Name") + more;
        page().appendToName(more);
        Assert.assertEquals(page().name(), name, "Edit Schedule Report: the name box after typing at its end");
        saved.put("Name", name);
    }

    @Then("the Delete Confirmation dialog should ask {string}")
    public void theDeleteConfirmationDialogShouldAsk(String question) {
        Assert.assertEquals(page().deleteDialog(8), "Delete Confirmation | " + question, "Schedules list: the dialog after Delete");
    }

    @When("User closes the Delete Confirmation dialog with its X")
    public void userClosesTheDeleteConfirmationDialog() {
        page().closeDeleteDialog();
    }

    @When("User confirms Delete on the Delete Confirmation dialog")
    public void userConfirmsDelete() {
        lastMessage = page().confirmDelete();
        deleted = "success".equals(lastMessage.kind());
    }

    // ── frequencies, messages, name length ──────────────────────────────────

    @When("User picks each email frequency in turn")
    public void userPicksEachEmailFrequency() {
        for (String frequency : page().frequencyOptions()) {
            page().pickFrequency(frequency);
            notes.put(frequency, page().frequencyNote());
        }
        System.out.println("[Schedules] notes: " + notes);
    }

    /** The period each frequency's note names; a frequency the app adds later fails here until it is added. */
    private static final Map<String, String> PERIOD = Map.of("Daily", "day", "Weekly", "week", "Biweekly", "two weeks", "Monthly", "month", "Quarterly", "quarter");

    @Then("each email frequency should show {string} for its own period")
    public void eachEmailFrequencyShouldShowItsNote(String template) {
        Assert.assertFalse(notes.isEmpty(), "Schedule form: the Email Frequency dropdown offered nothing");
        List<String> missed = new ArrayList<>();
        for (Map.Entry<String, String> e : notes.entrySet()) {
            String period = PERIOD.get(e.getKey());
            if (period == null) {
                missed.add(e.getKey() + ": a frequency these checks do not know (note \"" + e.getValue() + "\")");
                continue;
            }
            String expected = template.replace("<period>", period);
            if (!expected.equals(e.getValue())) missed.add(e.getKey() + ": \"" + e.getValue() + "\", expected \"" + expected + "\"");
        }
        Assert.assertTrue(missed.isEmpty(), "Schedule form: Email Frequency notes that do not match - " + missed);
    }

    @Then("the schedule form's {string} field should say {string}")
    public void theScheduleFormsFieldShouldSay(String label, String message) {
        Map<String, String> errors = page().fieldErrors();
        Assert.assertEquals(errors.get(label), message, "Schedule form after Submit: the message under " + label + " (all messages: " + errors + ")");
    }

    @Then("no other field of the schedule form should show a message")
    public void noOtherFieldShouldShowAMessage() {
        Map<String, String> errors = page().fieldErrors();
        Assert.assertEquals(errors.keySet(), java.util.Set.of("User Subscription"), "Schedule form after Submit with every field but the users filled: fields with a message " + errors);
    }

    @When("User enters a schedule name of {int} characters")
    public void userEntersAScheduleNameOfCharacters(int length) {
        StringBuilder name = new StringBuilder("AutoSchedule_");
        while (name.length() < length) name.append((char) ('A' + name.length() % 26));
        typedName = name.substring(0, length);
        page().typeNameAsIs(typedName);
    }

    @Then("the schedule name should keep all {int} characters")
    public void theScheduleNameShouldKeepAll(int length) {
        Assert.assertEquals(typedName.length(), length, "The name typed");
        Assert.assertEquals(page().name(), typedName, "Schedule form: the name box after " + length + " characters were typed");
    }

    @Then("the schedule name should keep only its first {int} characters")
    public void theScheduleNameShouldKeepOnlyTheFirst(int length) {
        Assert.assertEquals(page().name(), typedName.substring(0, length), "Schedule form: the name box after " + typedName.length() + " characters were typed");
    }

    // ── the known defect: the list's note ───────────────────────────────────

    @When("User opens every schedule and notes the email frequency note it shows")
    public void userOpensEveryScheduleAndNotesItsNote() {
        for (Row row : listed) {
            page().openView(row);
            Assert.assertEquals(page().formTitle(10), "View Schedule Report", "Schedules list: tapping " + row.number() + " should open its View");
            viewNotes.put(row.number(), page().frequencyNote());
            Assert.assertEquals(page().clickClose(), "", "View Schedule Report of " + row.number() + ": its X asked for confirmation");
        }
    }

    @Then("every schedule's row should show the email frequency note of its own schedule")
    public void everySchedulesRowShouldShowItsOwnNote() {
        List<String> missed = new ArrayList<>();
        for (Row row : listed) {
            if (!row.note().equals(viewNotes.get(row.number()))) missed.add(row.number() + " " + row.name() + ": list \"" + row.note() + "\", View \"" + viewNotes.get(row.number()) + "\"");
        }
        Assert.assertTrue(missed.isEmpty(), "Schedules list: rows whose email note is not the one their schedule's View shows - " + missed);
    }
}
