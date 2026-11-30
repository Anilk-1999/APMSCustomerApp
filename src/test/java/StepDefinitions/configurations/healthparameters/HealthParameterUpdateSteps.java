package StepDefinitions.configurations.healthparameters;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.healthparameters.HealthParameterCreatePage;
import pageObject.configurations.healthparameters.HealthParameterCreatePage.HealthRow;
import pageObject.configurations.healthparameters.HealthParameterCreatePage.SavedHealth;
import pageObject.configurations.healthparameters.HealthParameterUpdatePage;
import utilities.DataGenerator;
import utilities.GlobalEntityStore;
import utilities.ScenarioContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

import static StepDefinitions.configurations.healthparameters.HealthParameterCreateSteps.CURRENT_UOMS;
import static StepDefinitions.configurations.healthparameters.HealthParameterCreateSteps.MACHINE_SLOT;
import static StepDefinitions.configurations.healthparameters.HealthParameterCreateSteps.NOTED_FORM;
import static StepDefinitions.configurations.healthparameters.HealthParameterCreateSteps.PARAMETER;
import static StepDefinitions.configurations.healthparameters.HealthParameterCreateSteps.TICKED_USER;
import static StepDefinitions.configurations.healthparameters.HealthParameterCreateSteps.TYPED_NAME;
import static StepDefinitions.configurations.healthparameters.HealthParameterCreateSteps.UOM_CHOSEN;

public class HealthParameterUpdateSteps {

    private static final Map<String, SavedHealth> SAVED = new ConcurrentHashMap<>();

    private static final String RECORD_KEY        = "HEALTH_RECORD_KEY";
    private static final String NAME_PENDING      = "HEALTH_NAME_PENDING";
    private static final String PARAMETER_PENDING = "HEALTH_PARAMETER_PENDING";
    private static final String ROW_ID            = "HEALTH_ROW_ID";

    private final AndroidDriver       driver;
    private final ScenarioContext     context;
    private HealthParameterUpdatePage page;
    private String                    feature = "";

    @SuppressWarnings("unused")
    public HealthParameterUpdateSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private HealthParameterUpdatePage page() {
        if (page == null) page = new HealthParameterUpdatePage(driver);
        return page;
    }

    @Before
    public void noteFeature(Scenario scenario) {
        String uri = scenario.getUri().toString();
        feature = uri.substring(uri.lastIndexOf('/') + 1);
    }

    static SavedHealth savedRecord(ScenarioContext context) {
        Object key = context.get(RECORD_KEY);
        Assert.assertNotNull(key, "No Health record was set up in this scenario");
        SavedHealth saved = SAVED.get((String) key);
        Assert.assertNotNull(saved, "The Health record " + key + " is not known");
        return saved;
    }

    // ═══════════════════════════════════════════════════════
    //  SHARED RECORDS
    // ═══════════════════════════════════════════════════════

    /**
     * A record is reused only while every scenario that touched it passed. Proving it was still listed meant
     * scrolling a list that grows by ~50 rows a run, in every scenario; a scenario that fails instead drops
     * the record it was using (forgetFailedRecord), so the next scenario that needs it creates a fresh one.
     */
    private boolean needsRecord(SavedHealth saved) {
        return saved == null;
    }

    /** Called when the run moves to a new test machine: the stored records stay listed on the old one. */
    static void forgetEveryRecord() {
        SAVED.clear();
    }

    @After
    public void forgetFailedRecord(Scenario scenario) {
        Object key = context.get(RECORD_KEY);
        if (scenario.isFailed() && key != null) SAVED.remove((String) key);
    }

    @When("User has already created a {string} Health Parameter")
    public void userHasAlreadyCreatedAHealthParameter(String source) {
        String key = feature + ":" + source;
        SavedHealth saved = SAVED.get(key);
        if (needsRecord(saved)) {
            saved = page().createRecord(source);
            SAVED.put(key, saved);
        }
        context.set(RECORD_KEY, key);
        context.set(TYPED_NAME, saved.name());
    }

    @When("User has already created a {string} Health Parameter with two PDFs and two images")
    public void userHasAlreadyCreatedAHealthParameterWithTwoPdfsAndTwoImages(String source) {
        String key = feature + ":" + source + ":two of each";
        SavedHealth saved = SAVED.get(key);
        if (needsRecord(saved)) {
            saved = page().createRecord(source, true);
            SAVED.put(key, saved);
        }
        context.set(RECORD_KEY, key);
        context.set(TYPED_NAME, saved.name());
    }

    /** A record of its own, for a scenario whose saved changes no other scenario may inherit. */
    @When("User has just created a new {string} Health Parameter")
    public void userHasJustCreatedANewHealthParameter(String source) {
        SavedHealth saved = page().createRecord(source);
        String key = feature + ":" + source + ":" + saved.name();
        SAVED.put(key, saved);
        context.set(RECORD_KEY, key);
        context.set(TYPED_NAME, saved.name());
    }

    // ═══════════════════════════════════════════════════════
    //  SEARCH AND ROW
    // ═══════════════════════════════════════════════════════

    @And("User enters the Health record's name in search")
    public void userEntersTheHealthRecordsNameInSearch() {
        page().typeSearch(record().name());
    }

    @Then("the Health record should be the only one listed")
    public void theHealthRecordShouldBeTheOnlyOneListed() {
        String name = record().name();
        List<HealthRow> rows = page().waitForRows(r -> r.size() == 1 && r.get(0).name().equals(name), 10);
        if (rows.isEmpty()) {
            // The app's search can lag behind a save: run172 found nothing for a renamed record the list did hold
            // (probe listrows). Search again once, as a user would; the checks below stay exact.
            page().typeSearch(name);
            rows = page().waitForRows(r -> r.size() == 1 && r.get(0).name().equals(name), 20);
        }
        Assert.assertEquals(rows.size(), 1, "Searching '" + name + "' lists " + rows);
        Assert.assertEquals(rows.get(0).name(), name, "Searching '" + name + "' lists " + rows);
        // The first sighting in a scenario fixes the id; every later search must find that same record.
        Object seen = context.get(ROW_ID);
        if (seen == null) context.set(ROW_ID, rows.get(0).id());
        else Assert.assertEquals(rows.get(0).id(), seen, "Searching '" + name + "' found another record: " + rows);
    }

    @When("User swipes the Health record from right to left")
    public void userSwipesTheHealthRecordFromRightToLeft() {
        page().swipeRow(record().name());
    }

    @Then("Edit and Delete should be offered on the swiped Health row")
    public void editAndDeleteShouldBeOfferedOnTheSwipedHealthRow() {
        Assert.assertTrue(page().areSwipeActionsShown(), "The swiped Health row does not offer Edit and Delete");
    }

    @When("User clicks Edit on the swiped Health row")
    public void userClicksEditOnTheSwipedHealthRow() {
        page().clickEditOnSwipedRow();
    }

    @When("User taps the Health record")
    public void userTapsTheHealthRecord() {
        page().openView(record().name());
    }

    @And("Health record id on the form should match the Health row")
    public void healthRecordIdOnTheFormShouldMatchTheHealthRow() {
        Assert.assertEquals(page().recordIdOnForm(), rowId(), "Record id on the form");
    }

    @And("the Health row should keep its id")
    public void theHealthRowShouldKeepItsId() {
        HealthRow row = page().findRow(record().name());
        Assert.assertNotNull(row, "'" + record().name() + "' is not listed");
        Assert.assertEquals(row.id(), rowId(), "Row id after the update: " + row);
    }

    @And("the Health row should show the status {string}")
    public void theHealthRowShouldShowTheStatus(String status) {
        HealthRow row = page().waitForRow(record().name(), 10);
        Assert.assertNotNull(row, "'" + record().name() + "' is not listed");
        Assert.assertEquals(row.status(), status, "Row status: " + row);
    }

    // ═══════════════════════════════════════════════════════
    //  EDIT AND SAVE
    // ═══════════════════════════════════════════════════════

    @When("User clicks Save on the Health form")
    public void userClicksSaveOnTheHealthForm() {
        page().clickSubmit();
    }

    @Then("the Health record should be updated")
    public void theHealthRecordShouldBeUpdated() {
        if (!page().waitForUpdated(30)) Assert.fail("No 'Record updated successfully' banner. On screen: " + page().labelsOnScreen());
        page().dismissBanner("Success");
        Assert.assertTrue(page().isOnHealthListOf(GlobalEntityStore.getLatestName(MACHINE_SLOT), 15), "Saving did not return to the Health list");
        String key = (String) context.get(RECORD_KEY);
        Object noted = context.get(NOTED_FORM);
        if (noted != null) {
            // The form was read just before Save, so it IS the record now: later scenarios that
            // reuse this record compare against what was saved, not against the setup values.
            SAVED.put(key, ((SavedHealth) noted).expectedAfterSave());
            context.set(NAME_PENDING, null);
            context.set(PARAMETER_PENDING, null);
            return;
        }
        Object pending = context.get(NAME_PENDING);
        if (pending != null) {
            SAVED.put(key, SAVED.get(key).renamed((String) pending));
            context.set(NAME_PENDING, null);
        }
        Object parameter = context.get(PARAMETER_PENDING);
        if (parameter != null) {
            SAVED.put(key, SAVED.get(key).withParameter((String) parameter, (String) context.get(UOM_CHOSEN)));
            context.set(PARAMETER_PENDING, null);
        }
    }

    @When("User renames the Health record to a new unique name")
    public void userRenamesTheHealthRecordToANewUniqueName() {
        String name = DataGenerator.randomHealthName();
        page().typeField("Health Name", name);
        context.set(NAME_PENDING, name);
        context.set(TYPED_NAME, name);
    }

    @When("User renames the Health record to a unique name of {int} characters")
    public void userRenamesTheHealthRecordToAUniqueNameOfCharacters(int length) {
        StringBuilder name = new StringBuilder(DataGenerator.randomHealthName());
        Assert.assertTrue(name.length() <= length, "The unique part alone is longer than " + length + ": " + name);
        while (name.length() < length) name.append((char) ('a' + name.length() % 26));
        page().typeField("Health Name", name.toString());
        context.set(NAME_PENDING, name.toString());
        context.set(TYPED_NAME, name.toString());
    }

    @When("User removes every saved user from Add Users")
    public void userRemovesEverySavedUserFromAddUsers() {
        Assert.assertFalse(record().users().isEmpty(), "The saved record has no user to remove");
        for (String user : record().users()) page().removeUser(user);
    }

    @When("User removes every user from Add Users")
    public void userRemovesEveryUserFromAddUsers() {
        List<String> cards = page().listedUserCards();
        Assert.assertFalse(cards.isEmpty(), "The Manual record lists no user to remove");
        for (String card : cards) {
            String[] parts = card.split(" / ");
            Assert.assertTrue(parts.length >= 2, "Unexpected user card '" + card + "'");
            page().removeUser(parts[1].trim());
        }
    }

    @When("User clears the Health field {string}")
    public void userClearsTheHealthField(String field) {
        page().typeRaw(field, "");
        Assert.assertEquals(page().fieldText(field), "", field + " is not empty");
    }

    @When("User selects another Parameter Name that has a UOM")
    public void userSelectsAnotherParameterNameThatHasAUom() {
        String current = record().parameter();
        String parameter = page().selectParameterWithUom(Set.of("Count", current));
        Assert.assertNotEquals(parameter, current, "The same Parameter Name was chosen again");
        context.set(PARAMETER, parameter);
        context.set(PARAMETER_PENDING, parameter);
        context.set(CURRENT_UOMS, page().optionsOf("UOM"));
    }

    @And("Reserved Range should read {string} and {string} followed by the saved UOM")
    public void reservedRangeShouldReadAndFollowedByTheSavedUom(String lower, String upper) {
        String uom = record().uom();
        Assert.assertEquals(page().reservedRange(), List.of("Reserved Range :", lower + " " + uom, upper + " " + uom), "Reserved Range");
    }

    @And("Reserved Range should read {string} followed by the saved UOM")
    public void reservedRangeShouldReadFollowedByTheSavedUom(String range) {
        Assert.assertEquals(page().reservedRange(), List.of("Reserved Range : " + range + " " + record().uom()), "Reserved Range");
    }

    // ═══════════════════════════════════════════════════════
    //  STATUS CHIP
    // ═══════════════════════════════════════════════════════

    @And("Health status chip should read {string}")
    public void healthStatusChipShouldRead(String status) {
        Assert.assertEquals(page().statusChip(), status, "Status chip");
    }

    @When("User taps the Health status chip")
    public void userTapsTheHealthStatusChip() {
        page().tapStatusChip();
    }

    @Then("Status Update should read {string}")
    public void statusUpdateShouldRead(String message) {
        Assert.assertTrue(page().isStatusUpdateShown(5), "Status Update did not appear");
        Assert.assertTrue(page().isStatusUpdateMessageShown(message), "Status Update does not read '" + message + "'");
    }

    @When("User closes the Status Update")
    public void userClosesTheStatusUpdate() {
        page().closeStatusUpdate();
    }

    @Then("Status Update should be closed")
    public void statusUpdateShouldBeClosed() {
        Assert.assertTrue(page().waitForStatusUpdateClosed(5), "Status Update is still open");
    }

    @When("User confirms the Status Update")
    public void userConfirmsTheStatusUpdate() {
        page().confirmStatusUpdate();
    }

    // ═══════════════════════════════════════════════════════
    //  SAVED VALUES ON THE FORM
    // ═══════════════════════════════════════════════════════

    @And("the Health form should hold the saved record")
    public void theHealthFormShouldHoldTheSavedRecord() {
        List<String> wrong = differences(page(), record(), true);
        Assert.assertTrue(wrong.isEmpty(), "The form does not hold the saved " + record().source() + " record: " + wrong);
    }

    /**
     * Every way the form on screen differs from {@code saved}. The form is read in one pass (readForm), so a
     * value that is missing on screen shows up here as "" — strictly, nothing is skipped.
     */
    static List<String> differences(HealthParameterCreatePage p, SavedHealth saved, boolean samePdfNames) {
        SavedHealth shown = p.readForm();
        List<String> wrong = new ArrayList<>();
        check(wrong, "Health Name", shown.name(), saved.name());
        check(wrong, "Description", shown.description(), saved.description());
        check(wrong, "Hardware Description", shown.hardware(), saved.hardware());
        check(wrong, "Data Source", shown.source(), saved.source());
        check(wrong, "Machine Status", shown.machineStatus(), saved.machineStatus());
        check(wrong, "Parameter Name", shown.parameter(), saved.parameter());
        check(wrong, "UOM", shown.uom(), saved.uom());
        check(wrong, "No of Decimal", shown.decimals(), saved.decimals());
        check(wrong, "Range Type", shown.rangeType(), saved.rangeType());
        check(wrong, "range values", new TreeMap<>(shown.values()).toString(), new TreeMap<>(saved.values()).toString());
        check(wrong, "statuses", shown.statuses().toString(), saved.statuses().toString());
        check(wrong, "Set Reminder", shown.reminder(), squash(saved.reminder()));
        check(wrong, "users", new TreeSet<>(shown.users()).toString(), new TreeSet<>(saved.users()).toString());
        // View writes a whole minute as "1m " - the space the empty seconds would follow - where the form showed "1m".
        check(wrong, "Stop Trigger", squash(shown.stopTrigger()), squash(saved.stopTrigger()));
        // The same files, in any order: Edit lists a newly added PDF above the saved one, View lists them by save.
        if (samePdfNames) check(wrong, "PDFs", sorted(shown.pdfs()).toString(), sorted(saved.pdfs()).toString());
        else check(wrong, "PDF count", String.valueOf(shown.pdfs().size()), String.valueOf(saved.pdfs().size()));
        check(wrong, "images", String.valueOf(shown.images()), String.valueOf(saved.images()));
        return wrong;
    }

    private static void check(List<String> wrong, String what, String actual, String expected) {
        if (!actual.equals(expected)) wrong.add(what + " is '" + actual + "', expected '" + expected + "'");
    }

    private static List<String> sorted(List<String> items) {
        List<String> copy = new ArrayList<>(items);
        copy.sort(null);
        return copy;
    }

    private static String squash(String text) {
        return text.replace('\n', ' ').replaceAll("\\s+", " ").trim();
    }

    @And("Health field {string} should hold the saved reminder")
    public void healthFieldShouldHoldTheSavedReminder(String field) {
        Assert.assertEquals(squash(page().fieldText(field)), record().reminder(), field);
    }

    @And("the Health form should list the saved users")
    public void theHealthFormShouldListTheSavedUsers() {
        Assert.assertFalse(record().users().isEmpty(), "The saved " + record().source() + " record holds no user to compare with");
        List<String> cards = page().listedUserCards();
        Assert.assertEquals(cards.size(), record().users().size(), "User cards " + cards);
        for (String user : record().users()) Assert.assertTrue(cards.stream().anyMatch(c -> c.contains(" / " + user + " / ")), "No card for " + user + " in " + cards);
    }

    @And("Select Users should no longer offer the saved users")
    public void selectUsersShouldNoLongerOfferTheSavedUsers() {
        Assert.assertTrue(page().isUsersOpen(5), "Select Users is not open");
        List<String> listed = page().listedUsers();
        Assert.assertFalse(listed.isEmpty(), "Select Users offers nobody to add");
        Assert.assertFalse(record().users().isEmpty(), "The saved " + record().source() + " record holds no user to look for");
        for (String user : record().users()) Assert.assertFalse(listed.contains(user), user + " is already on the record but offered again: " + listed);
    }

    @And("the Health form should list the saved users and the ticked user")
    public void theHealthFormShouldListTheSavedUsersAndTheTickedUser() {
        List<String> expected = new ArrayList<>(record().users());
        expected.add((String) context.get(TICKED_USER));
        List<String> cards = page().listedUserCards();
        Assert.assertEquals(cards.size(), expected.size(), "User cards " + cards + " vs " + expected);
        for (String user : expected) Assert.assertTrue(cards.stream().anyMatch(c -> c.contains(" / " + user + " / ")), "No card for " + user + " in " + cards);
    }

    // ═══════════════════════════════════════════════════════
    //  PRIVATE HELPERS
    // ═══════════════════════════════════════════════════════

    private SavedHealth record() {
        return savedRecord(context);
    }

    private String rowId() {
        Object id = context.get(ROW_ID);
        Assert.assertNotNull(id, "The Health row was never read in this scenario");
        return (String) id;
    }
}
