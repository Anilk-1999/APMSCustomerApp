package StepDefinitions.configurations.operatorteams;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.After;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.machines.MachineCreatePage;
import pageObject.configurations.operatorteams.OperatorTeamPage;
import pageObject.configurations.users.UserCreatePage;
import pageObject.configurations.operatorteams.OperatorTeamPage.Field;
import pageObject.configurations.operatorteams.OperatorTeamPage.Member;
import pageObject.configurations.operatorteams.OperatorTeamPage.TeamRow;
import utilities.DataGenerator;
import utilities.GlobalEntityStore;
import utilities.ScenarioContext;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OperatorTeamSteps {

    static final String TEAM_NAME    = "OPTEAM_NAME";
    static final String NAME_PENDING = "OPTEAM_NAME_PENDING";
    static final String SEARCH_TERM  = "OPTEAM_SEARCH_TERM";
    static final String SHARED       = "OPTEAM_SHARED";
    static final String COUNT_NOTED  = "OPTEAM_COUNT_NOTED";

    private static final String TYPED        = "OPTEAM_TYPED_";
    private static final String ROW_CURRENT  = "OPTEAM_ROW_CURRENT";
    private static final String ROW_PREVIOUS = "OPTEAM_ROW_PREVIOUS";
    private static final String SAVED_COUNT  = "OPTEAM_SAVED_MEMBER_COUNT";
    private static final String NEW_LEAD     = "OPTEAM_NEW_LEAD";
    static final String OTHER_CODE   = "OPTEAM_OTHER_CODE";
    private static final String OTHER_TEAM        = "OPTEAM_OTHER_TEAM";
    private static final String TYPED_RAW_CODE    = "OPTEAM_TYPED_RAW_CODE";
    private static final String TRIMMED_CODE      = "OPTEAM_TRIMMED_CODE";
    private static final String REPLACED_OPERATOR = "OPTEAM_REPLACED_OPERATOR";
    private static final String ROLE_LEVELS       = "OPTEAM_ROLE_LEVELS";
    private static final String TEAM_MACHINE      = "OPTEAM_TEAM_MACHINE";
    private static final String OPERATOR_COL = "memberOperatorField";
    private static final String LEVEL_COL    = "memberLevelField";

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private final Map<Integer, String> pickedOperators = new HashMap<>();
    private final Map<Integer, String> pickedLevels = new HashMap<>();
    private OperatorTeamPage page;

    @SuppressWarnings("unused")
    public OperatorTeamSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private OperatorTeamPage page() {
        if (page == null) page = new OperatorTeamPage(driver);
        return page;
    }

    private String currentName() {
        String name = context.getString(TEAM_NAME);
        Assert.assertNotNull(name, "No Operator Team name is known in this scenario");
        return name;
    }

    private TeamRow row(String key, String what) {
        Object row = context.get(key);
        Assert.assertNotNull(row, "No " + what + " Operator Team row was recorded — the search block must run first");
        return (TeamRow) row;
    }

    private static int index(int member) {
        return member - 1;
    }

    private void typeInto(Field field, String value) {
        String landed = page().type(field, value);
        for (int attempt = 2; attempt <= 3 && !value.equals(landed); attempt++) {
            landed = page().type(field, value);
        }
        if (!value.equals(landed)) {
            throw new IllegalStateException("Typed '" + value + "' into " + field + " three times but it holds '" + landed + "'");
        }
        context.set(TYPED + field, value);
    }

    private void typeName(String value) {
        typeInto(Field.NAME, value);
        String saved = value.trim();
        if (page().isEditPopupOpenNow()) {
            context.set(NAME_PENDING, saved);
        } else {
            context.set(TEAM_NAME, saved);
        }
    }

    private void clearSharedIfRenaming() {
        if (context.get(NAME_PENDING) != null && Boolean.TRUE.equals(context.get(SHARED))) {
            GlobalEntityStore.clear(GlobalEntityStore.OPERATOR_TEAM);
        }
    }

    // ═══════════════════════════════════════════════════════
    //  BACKGROUND
    // ═══════════════════════════════════════════════════════

    @And("User has already created an Operator Team")
    public void userHasAlreadyCreatedAnOperatorTeam() {
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.OPERATOR_TEAM);
        if (name == null) {
            name = page().createTeam().name();
            Assert.assertTrue(page().recordExists(name), "The shared Operator Team '" + name + "' was not found after creating it");
            GlobalEntityStore.setLatestName(GlobalEntityStore.OPERATOR_TEAM, name);
        }
        context.set(TEAM_NAME, name);
        context.set(SHARED, Boolean.TRUE);
    }

    // ═══════════════════════════════════════════════════════
    //  LIST SCREEN
    // ═══════════════════════════════════════════════════════

    @Then("Operator Team list should be displayed")
    public void operatorTeamListShouldBeDisplayed() {
        Assert.assertTrue(page().isListScreenDisplayed(), "Operator Team list not displayed");
    }

    @And("Operator Team header should show the number of teams")
    public void operatorTeamHeaderShouldShowTheNumberOfTeams() {
        String header = page().headerText();
        Assert.assertNotNull(header, "The Operator Team header is not on screen");
        Assert.assertTrue(header.matches("Operator Team\n[0-9]+\nView the list of all available operator teams here\\."),
                "The Operator Team header does not read 'Operator Team / <count> / View the list …': " + header);
        int rendered = page().renderedRows().size();
        Assert.assertTrue(page().headerCount() >= rendered,
                "The header counts " + page().headerCount() + " teams but " + rendered + " rows are rendered");
    }

    @And("every rendered Operator Team row should show an id, a name, a status and an operator count")
    public void everyRenderedOperatorTeamRowShouldShowAllColumns() {
        List<TeamRow> rows = page().waitForRows(r -> !r.isEmpty(), 10);
        Assert.assertFalse(rows.isEmpty(), "The Operator Team list renders no rows");
        for (TeamRow r : rows) {
            Assert.assertTrue(r.isComplete(), "An Operator Team row is missing a column: " + r);
        }
    }

    @And("Search button should be visible in Operator Team list")
    public void searchButtonShouldBeVisibleInOperatorTeamList() {
        Assert.assertTrue(page().isSearchButtonVisible(), "Search button not visible on the Operator Team list");
    }

    @And("Add button should be visible in Operator Team list")
    public void addButtonShouldBeVisibleInOperatorTeamList() {
        Assert.assertTrue(page().isAddButtonVisible(), "Add button not visible on the Operator Team list");
    }

    @When("User clicks on {string} button in Operator Team list screen")
    public void userClicksAddButtonInOperatorTeamListScreen(String label) {
        page().clickAddButton();
    }

    @Then("User should return to Operator Team list screen")
    public void userShouldReturnToOperatorTeamListScreen() {
        Assert.assertTrue(page().verifyReturnedToList(), "Not on the Operator Team list screen");
    }

    @When("User notes the Operator Team count")
    public void userNotesTheOperatorTeamCount() {
        int count = page().settledCount();
        Assert.assertTrue(count >= 0, "The Operator Team header shows no count");
        context.set(COUNT_NOTED, count);
    }

    @And("Operator Team count should increase by 1")
    public void operatorTeamCountShouldIncreaseBy1() {
        int expected = (Integer) context.get(COUNT_NOTED) + 1;
        Assert.assertEquals(page().waitForHeaderCount(n -> n == expected, 15), expected,
                "The Operator Team count did not rise by exactly one");
    }

    @And("Operator Team count should be unchanged")
    public void operatorTeamCountShouldBeUnchanged() {
        Object noted = context.get(COUNT_NOTED);
        Assert.assertNotNull(noted, "The Operator Team count was never noted in this scenario");
        int expected = (Integer) noted;
        Assert.assertEquals(page().waitForHeaderCount(n -> n == expected, 10), expected, "The Operator Team count changed");
    }

    // ═══════════════════════════════════════════════════════
    //  SEARCH RESULTS
    // ═══════════════════════════════════════════════════════

    @And("User enters newly created Operator Team Name")
    public void userEntersNewlyCreatedOperatorTeamName() {
        String name = currentName();
        page().enterSearchText(name);
        context.set(SEARCH_TERM, name);
    }

    @And("User enters the discarded Operator Team Name")
    public void userEntersTheDiscardedOperatorTeamName() {
        String discarded = context.getString(NAME_PENDING);
        Assert.assertNotNull(discarded, "No discarded Team Name was typed in this scenario");
        page().enterSearchText(discarded);
        context.set(SEARCH_TERM, discarded);
    }

    @Then("system should display matching Operator Teams")
    public void systemShouldDisplayMatchingOperatorTeams() {
        String term = context.getString(SEARCH_TERM).toLowerCase();
        List<TeamRow> rows = page().waitForRows(r -> !r.isEmpty()
                && r.stream().allMatch(t -> t.name().toLowerCase().contains(term)), 15);
        Assert.assertFalse(rows.isEmpty(), "No Operator Teams were listed for the search '" + term + "'");
        for (TeamRow r : rows) {
            Assert.assertTrue(r.name().toLowerCase().contains(term),
                    "Search '" + term + "' listed an Operator Team that does not match it: " + r);
        }
    }

    @And("User verifies Operator Team appears in list")
    public void userVerifiesOperatorTeamAppearsInList() {
        String name = currentName();
        List<TeamRow> rows = page().waitForRows(r -> r.stream().anyMatch(t -> name.equals(t.name())), 15);
        TeamRow found = rows.stream().filter(t -> name.equals(t.name())).findFirst().orElse(null);
        Assert.assertNotNull(found, "Operator Team '" + name + "' is not in the list. Listed: " + rows);
        Assert.assertTrue(found.isComplete(), "The Operator Team row is missing a column: " + found);
        if (context.get(ROW_CURRENT) != null) context.set(ROW_PREVIOUS, context.get(ROW_CURRENT));
        context.set(ROW_CURRENT, found);
        if (Boolean.TRUE.equals(context.get(SHARED))) {
            GlobalEntityStore.setLatestName(GlobalEntityStore.OPERATOR_TEAM, name);
        }
    }

    @Then("no Operator Team should be listed")
    public void noOperatorTeamShouldBeListed() {
        List<TeamRow> rows = page().waitForRows(List::isEmpty, 10);
        Assert.assertTrue(rows.isEmpty(), "Operator Teams are listed for '" + context.getString(SEARCH_TERM) + "': " + rows);
    }

    @And("exactly one Operator Team should be listed with the entered Team Name")
    public void exactlyOneOperatorTeamShouldBeListedWithTheEnteredTeamName() {
        String name = currentName();
        long matches = page().renderedRows().stream().filter(t -> name.equals(t.name())).count();
        Assert.assertEquals(matches, 1L, "Operator Teams named '" + name + "' in the list");
    }

    // ═══════════════════════════════════════════════════════
    //  ROW CONTENT
    // ═══════════════════════════════════════════════════════

    @And("Operator Team row should show Status {string}")
    public void operatorTeamRowShouldShowStatus(String status) {
        Assert.assertEquals(row(ROW_CURRENT, "current").status(), status, "Operator Team row Status");
    }

    @And("Operator Team row should show {int} operator(s)")
    public void operatorTeamRowShouldShowOperators(int count) {
        Assert.assertEquals(row(ROW_CURRENT, "current").operators(), count, "Operator Team row operator count");
    }

    @And("Operator Team row should show the entered Team Code")
    public void operatorTeamRowShouldShowTheEnteredTeamCode() {
        Assert.assertEquals(row(ROW_CURRENT, "current").code(), context.getString(TYPED + Field.CODE), "Operator Team row Team Code");
    }

    @And("Operator Team row should keep the ID it had before")
    public void operatorTeamRowShouldKeepTheIdItHadBefore() {
        Assert.assertEquals(row(ROW_CURRENT, "current").id(), row(ROW_PREVIOUS, "earlier").id(),
                "The Operator Team found now is a different record from the one opened");
    }

    @And("Operator Team row should show the Team Code it had before")
    public void operatorTeamRowShouldShowTheTeamCodeItHadBefore() {
        Assert.assertEquals(row(ROW_CURRENT, "current").code(), row(ROW_PREVIOUS, "earlier").code(), "The Team Code changed");
    }

    @And("Operator Team row should show the operator count it had before")
    public void operatorTeamRowShouldShowTheOperatorCountItHadBefore() {
        Assert.assertEquals(row(ROW_CURRENT, "current").operators(), row(ROW_PREVIOUS, "earlier").operators(),
                "The operator count changed");
    }

    @And("Operator Team row should show one more operator than before")
    public void operatorTeamRowShouldShowOneMoreOperatorThanBefore() {
        Assert.assertEquals(row(ROW_CURRENT, "current").operators(), row(ROW_PREVIOUS, "earlier").operators() + 1,
                "The operator count did not rise by exactly one");
    }

    @And("Operator Team row should show the operator count the Edit popup was saved with")
    public void operatorTeamRowShouldShowTheOperatorCountTheEditPopupWasSavedWith() {
        Object saved = context.get(SAVED_COUNT);
        Assert.assertNotNull(saved, "The member count at Save was never recorded");
        Assert.assertEquals(row(ROW_CURRENT, "current").operators(), (int) (Integer) saved, "Operator Team row operator count");
    }

    // ═══════════════════════════════════════════════════════
    //  POPUP FIELDS
    // ═══════════════════════════════════════════════════════

    @And("Team Code field should show the hint {string}")
    public void teamCodeFieldShouldShowTheHint(String hint) {
        Assert.assertEquals(page().hint(Field.CODE), hint, "Team Code hint");
    }

    @And("Team Name field should show the hint {string}")
    public void teamNameFieldShouldShowTheHint(String hint) {
        Assert.assertEquals(page().hint(Field.NAME), hint, "Team Name hint");
    }

    @And("Description field should show the hint {string}")
    public void descriptionFieldShouldShowTheHint(String hint) {
        Assert.assertEquals(page().hint(Field.DESCRIPTION), hint, "Description hint");
    }

    @And("Team Code field should be empty")
    public void teamCodeFieldShouldBeEmpty() {
        Assert.assertEquals(page().value(Field.CODE), "", "Team Code should be empty");
    }

    @And("Team Name field should be empty")
    public void teamNameFieldShouldBeEmpty() {
        Assert.assertEquals(page().value(Field.NAME), "", "Team Name should be empty");
    }

    @And("Description field should be empty")
    public void descriptionFieldShouldBeEmpty() {
        Assert.assertEquals(page().value(Field.DESCRIPTION), "", "Description should be empty");
    }

    @And("Add Team Members section should be marked mandatory")
    public void addTeamMembersSectionShouldBeMarkedMandatory() {
        Assert.assertTrue(page().isMembersSectionMarkedMandatory(), "'Add Team Members' carries no mandatory '*'");
    }

    @And("Add Team Members section should explain {string}")
    public void addTeamMembersSectionShouldExplain(String text) {
        Assert.assertTrue(page().isTextShown(text), "The member section does not explain: " + text);
    }

    @And("Add Team Members section should say {string}")
    public void addTeamMembersSectionShouldSay(String text) {
        Assert.assertTrue(page().isTextShown(text), "The member section does not say: " + text);
    }

    @And("Operator Team popup button should read {string}")
    public void operatorTeamPopupButtonShouldRead(String caption) {
        Assert.assertEquals(page().formButtonCaption(), caption, "Operator Team popup button caption");
    }

    @And("Close \"X\" button should be visible in Operator Team popup")
    public void closeButtonShouldBeVisibleInOperatorTeamPopup() {
        Assert.assertTrue(page().isCloseButtonVisible(), "Close 'X' not visible in the Operator Team popup");
    }

    @And("Operator Team ID in the popup should match the Operator Team row")
    public void operatorTeamIdInThePopupShouldMatchTheRow() {
        Assert.assertEquals(page().popupTeamId(), row(ROW_CURRENT, "current").id(), "Operator Team ID in the popup");
    }

    @And("Team Name in the popup should match the Operator Team row")
    public void teamNameInThePopupShouldMatchTheRow() {
        Assert.assertEquals(page().value(Field.NAME), row(ROW_CURRENT, "current").name(), "Team Name in the popup");
    }

    @And("Team Code in the popup should match the Operator Team row")
    public void teamCodeInThePopupShouldMatchTheRow() {
        Assert.assertEquals(page().value(Field.CODE), row(ROW_CURRENT, "current").code(), "Team Code in the popup");
    }

    @And("Add Team Members count should match the Operator Team row")
    public void addTeamMembersCountShouldMatchTheRow() {
        assertMemberCountMatchesRow();
    }

    @And("Team Members count should match the Operator Team row")
    public void teamMembersCountShouldMatchTheRow() {
        assertMemberCountMatchesRow();
    }

    private void assertMemberCountMatchesRow() {
        int expected = row(ROW_CURRENT, "current").operators();
        Assert.assertEquals(page().waitForMemberCountLabel(expected, 5), expected, "Member count label in the popup");
        Assert.assertEquals(page().memberCount(), expected, "Team members listed in the popup");
    }

    @And("Team Name in the popup should equal the entered Team Name")
    public void teamNameInThePopupShouldEqualTheEnteredTeamName() {
        Assert.assertEquals(page().value(Field.NAME), currentName(), "Team Name in the popup");
    }

    @And("Description in the popup should equal the entered Description")
    public void descriptionInThePopupShouldEqualTheEnteredDescription() {
        Assert.assertEquals(page().value(Field.DESCRIPTION), context.getString(TYPED + Field.DESCRIPTION), "Description in the popup");
    }

    // ═══════════════════════════════════════════════════════
    //  TYPING
    // ═══════════════════════════════════════════════════════

    @When("User enters valid Team Name")
    public void userEntersValidTeamName() {
        typeName(DataGenerator.randomOperatorTeamName());
    }

    @When("User updates Team Name with a valid value")
    public void userUpdatesTeamNameWithAValidValue() {
        typeName(DataGenerator.randomOperatorTeamName());
    }

    @When("User enters Team Name with special characters")
    public void userEntersTeamNameWithSpecialCharacters() {
        typeName(DataGenerator.randomOperatorTeamName() + "@#$&*");
    }

    @When("User enters Team Name with leading and trailing spaces")
    public void userEntersTeamNameWithLeadingAndTrailingSpaces() {
        typeName("  " + DataGenerator.randomOperatorTeamName() + "  ");
    }

    @When("User enters only spaces in Team Name")
    public void userEntersOnlySpacesInTeamName() {
        typeInto(Field.NAME, "     ");
    }

    @When("User enters valid Team Code")
    public void userEntersValidTeamCode() {
        typeInto(Field.CODE, DataGenerator.randomOperatorTeamCode());
    }

    @When("User enters valid Description")
    public void userEntersValidDescription() {
        typeInto(Field.DESCRIPTION, DataGenerator.randomOperatorTeamDescription());
    }

    @When("User types {int} characters into Team Name")
    public void userTypesCharactersIntoTeamName(int length) {
        page().type(Field.NAME, "N".repeat(length));
    }

    @When("User types {int} characters into Description")
    public void userTypesCharactersIntoDescription(int length) {
        page().type(Field.DESCRIPTION, "D".repeat(length));
    }

    @Then("Team Name field should hold exactly {int} characters")
    public void teamNameFieldShouldHoldExactlyCharacters(int length) {
        Assert.assertEquals(page().value(Field.NAME).length(), length, "Characters kept by Team Name");
    }

    @Then("Description field should hold exactly {int} characters")
    public void descriptionFieldShouldHoldExactlyCharacters(int length) {
        Assert.assertEquals(page().value(Field.DESCRIPTION).length(), length, "Characters kept by Description");
    }

    @When("User types a {int}-character Team Code")
    public void userTypesACharacterTeamCode(int length) {
        String unique = DataGenerator.randomOperatorTeamCode();
        String code = length <= unique.length() ? unique.substring(0, length) : unique + "X".repeat(length - unique.length());
        typeInto(Field.CODE, code);
    }

    @Then("Team Code field should show {string}")
    public void teamCodeFieldShouldShow(String message) {
        String expected = OperatorTeamPage.CODE_HINT + ", " + message;
        Assert.assertEquals(page().waitForHint(Field.CODE, expected::equals, 8), expected, "Team Code validation");
    }

    @Then("Team Code field should not show an error")
    public void teamCodeFieldShouldNotShowAnError() {
        Assert.assertEquals(page().waitForHint(Field.CODE, OperatorTeamPage.CODE_HINT::equals, 5), OperatorTeamPage.CODE_HINT,
                "Team Code shows an error");
    }

    @Given("another Operator Team exists with a known Team Code")
    public void anotherOperatorTeamExistsWithAKnownTeamCode() {
        String code = DataGenerator.randomOperatorTeamCode();
        page().createTeam(code);
        context.set(OTHER_CODE, code);
    }

    @When("User enters the Team Code of the other Operator Team")
    public void userEntersTheTeamCodeOfTheOtherOperatorTeam() {
        String code = context.getString(OTHER_CODE);
        Assert.assertNotNull(code, "No other Operator Team was created in this scenario");
        typeInto(Field.CODE, code);
    }

    @And("the Operator Team banner should name the duplicated Team Code")
    public void theOperatorTeamBannerShouldNameTheDuplicatedTeamCode() {
        String message = "Operator team code '" + context.getString(OTHER_CODE) + "' already exists in this unit";
        Assert.assertTrue(page().isBannerShown(message), "The banner '" + message + "' did not appear");
    }

    @When("User clears Team Name")
    public void userClearsTeamName() {
        page().clear(Field.NAME);
    }

    @Then("Team Name field should contain the entered Team Name")
    public void teamNameFieldShouldContainTheEnteredTeamName() {
        Assert.assertEquals(page().value(Field.NAME), context.getString(TYPED + Field.NAME), "Team Name field");
    }

    @Then("Team Code field should contain the entered Team Code")
    public void teamCodeFieldShouldContainTheEnteredTeamCode() {
        Assert.assertEquals(page().value(Field.CODE), context.getString(TYPED + Field.CODE), "Team Code field");
    }

    @Then("Description field should contain the entered Description")
    public void descriptionFieldShouldContainTheEnteredDescription() {
        Assert.assertEquals(page().value(Field.DESCRIPTION), context.getString(TYPED + Field.DESCRIPTION), "Description field");
    }

    @Then("Team Name field should show {string}")
    public void teamNameFieldShouldShow(String message) {
        String expected = OperatorTeamPage.NAME_HINT + ", " + message;
        Assert.assertEquals(page().waitForHint(Field.NAME, expected::equals, 8), expected, "Team Name validation");
    }

    // ═══════════════════════════════════════════════════════
    //  TEAM MEMBERS
    // ═══════════════════════════════════════════════════════

    @When("User clicks the Add Team Member button")
    public void userClicksTheAddTeamMemberButton() {
        page().clickAddMember();
    }

    @Then("team member {int} should be added")
    public void teamMemberShouldBeAdded(int member) {
        Assert.assertTrue(page().memberCount() >= member, "Only " + page().memberCount() + " team members are listed");
        Assert.assertNull(page().member(index(member)).operator(), "A freshly added member already carries an operator");
    }

    @When("User picks operator {int} for team member {int}")
    public void userPicksOperatorForTeamMember(int option, int member) {
        pickedOperators.put(member, page().pickMenuOption(OPERATOR_COL, index(member), option - 1));
    }

    /** Build 1.0.25: a member's Level is not picked in the team any more - it fills itself with the operator's own
     *  Level (set on the Operator form). Notes the Level shown, for the checks that follow. */
    @Then("team member {int} Level should be filled from its operator")
    public void teamMemberLevelShouldBeFilledFromItsOperator(int member) {
        pickedLevels.put(member, levelFilledFor(member));
    }

    private String levelFilledFor(int member) {
        String level = page().levelFilledFromOperator(index(member));
        Assert.assertFalse(level.isEmpty(), "Add/Edit Operator Team > team member " + member + ": no Level field after"
                + " operator '" + pickedOperators.get(member) + "' was picked; build 1.0.25 shows the operator's own Level");
        if (OperatorTeamPage.NO_LEVEL.equals(level)) {
            // Operators made before build 1.0.25 have no Level; the team then shows "No Level" for them.
            System.out.println("[OperatorTeams] operator '" + pickedOperators.get(member) + "' has no Level - the team shows '"
                    + OperatorTeamPage.NO_LEVEL + "'");
        }
        return level;
    }

    @Then("team member {int} Level should be locked")
    public void teamMemberLevelShouldBeLocked(int member) {
        String before = page().memberFieldValue(LEVEL_COL, index(member));
        Assert.assertFalse(page().isMemberFieldTappable(LEVEL_COL, index(member)),
                "Operator Team > team member " + member + ": the Level is tappable (clickable) - build 1.0.25 locks it"
                        + " to the operator's own Level");
        Assert.assertFalse(page().doesTappingOpenMemberMenu(LEVEL_COL, index(member)),
                "Operator Team > team member " + member + ": tapping the Level opened a menu - build 1.0.25 locks it");
        Assert.assertEquals(page().memberFieldValue(LEVEL_COL, index(member)), before,
                "Operator Team > team member " + member + ": the Level after it was tapped");
    }

    @When("User picks an operator not yet in the team for the new team member")
    public void userPicksAnOperatorNotYetInTheTeamForTheNewTeamMember() {
        int last = page().memberCount();
        List<String> taken = new ArrayList<>();
        for (Member m : page().members()) if (m.operator() != null) taken.add(m.operator());
        pickedOperators.put(last, page().pickMenuOptionNotIn(OPERATOR_COL, index(last), taken));
    }

    @Then("the new team member's Level should be filled from its operator")
    public void theNewTeamMembersLevelShouldBeFilledFromItsOperator() {
        int last = page().memberCount();
        pickedLevels.put(last, levelFilledFor(last));
    }

    @Then("team member {int} should show the picked operator")
    public void teamMemberShouldShowThePickedOperator(int member) {
        String picked = pickedOperators.get(member);
        Assert.assertNotNull(picked, "No operator was picked for team member " + member);
        Assert.assertEquals(page().member(index(member)).operator(), picked, "Operator in team member " + member + "'s header");
    }

    @Then("team member {int} header should show its Level")
    public void teamMemberHeaderShouldShowItsLevel(int member) {
        String shown = pickedLevels.get(member);
        Assert.assertNotNull(shown, "No Level was noted for team member " + member);
        Assert.assertEquals(page().member(index(member)).level(), shown, "Level in team member " + member + "'s header");
    }

    @Then("Add Team Members count should read {int}")
    public void addTeamMembersCountShouldRead(int count) {
        Assert.assertEquals(page().waitForMemberCountLabel(count, 5), count, "Add Team Members count");
        Assert.assertEquals(page().memberCount(), count, "Team members listed");
    }

    @Then("team member {int} should be the Team lead")
    public void teamMemberShouldBeTheTeamLead(int member) {
        Assert.assertTrue(page().member(index(member)).lead(), "Team member " + member + " is not marked Team lead");
        Assert.assertEquals(page().leadButtonCaption(index(member)), "Lead", "Lead button of team member " + member);
    }

    @Then("team member {int} should not be the Team lead")
    public void teamMemberShouldNotBeTheTeamLead(int member) {
        Assert.assertFalse(page().member(index(member)).lead(), "Team member " + member + " is still marked Team lead");
        Assert.assertEquals(page().leadButtonCaption(index(member)), "Make team lead", "Lead button of team member " + member);
    }

    @When("User makes team member {int} the Team lead")
    public void userMakesTeamMemberTheTeamLead(int member) {
        page().makeLead(index(member));
    }

    @Then("the Operator menu of team member {int} should not offer the operator picked for team member {int}")
    public void theOperatorMenuShouldNotOfferThePickedOperator(int member, int other) {
        String taken = pickedOperators.get(other);
        Assert.assertNotNull(taken, "No operator was picked for team member " + other);
        List<String> offered = page().openMemberMenu(OPERATOR_COL, index(member));
        page().closeMenu();
        Assert.assertFalse(offered.contains(taken),
                "Team member " + member + "'s Operator menu offers '" + taken + "', which team member " + other + " already holds: " + offered);
    }

    @When("User removes team member {int}")
    public void userRemovesTeamMember(int member) {
        page().removeMember(index(member));
    }

    @When("User removes the last team member")
    public void userRemovesTheLastTeamMember() {
        page().removeMember(page().memberCount() - 1);
    }

    @When("User removes every team member")
    public void userRemovesEveryTeamMember() {
        while (page().memberCount() > 0) {
            page().removeMember(page().memberCount() - 1);
        }
    }

    @Then("no team member should be listed")
    public void noTeamMemberShouldBeListed() {
        Assert.assertEquals(page().memberCount(), 0, "Team members listed");
    }

    @When("User makes sure the team has at least {int} members")
    public void userMakesSureTheTeamHasAtLeastMembers(int wanted) {
        while (page().memberCount() < wanted) {
            List<String> taken = new ArrayList<>();
            for (Member m : page().members()) if (m.operator() != null) taken.add(m.operator());
            page().clickAddMember();
            int last = page().memberCount();
            pickedOperators.put(last, page().pickMenuOptionNotIn(OPERATOR_COL, index(last), taken));
            pickedLevels.put(last, levelFilledFor(last));
        }
    }

    @When("User makes a member who is not the Team lead the Team lead")
    public void userMakesAMemberWhoIsNotTheTeamLeadTheTeamLead() {
        List<Member> members = page().members();
        for (int i = 0; i < members.size(); i++) {
            if (!members.get(i).lead()) {
                page().makeLead(i);
                context.set(NEW_LEAD, page().member(i).operator());
                return;
            }
        }
        Assert.fail("Every team member is already Team lead: " + members);
    }

    @Then("that member should be the Team lead")
    public void thatMemberShouldBeTheTeamLead() {
        String newLead = context.getString(NEW_LEAD);
        long leads = page().members().stream().filter(Member::lead).count();
        Assert.assertEquals(leads, 1L, "Team leads in the popup");
        Member lead = page().members().stream().filter(Member::lead).findFirst().orElseThrow();
        Assert.assertEquals(lead.operator(), newLead, "Team lead");
    }

    @And("the Team lead in the popup should be the operator picked for team member {int}")
    public void theTeamLeadInThePopupShouldBeTheOperatorPickedForTeamMember(int member) {
        assertSingleLead(pickedOperators.get(member));
    }

    @And("the Team lead in the popup should be the member made Team lead")
    public void theTeamLeadInThePopupShouldBeTheMemberMadeTeamLead() {
        assertSingleLead(context.getString(NEW_LEAD));
    }

    private void assertSingleLead(String expected) {
        Assert.assertNotNull(expected, "No Team lead was chosen in this scenario");
        List<Member> members = page().members();
        List<Member> leads = members.stream().filter(Member::lead).toList();
        Assert.assertEquals(leads.size(), 1, "Team leads in the popup: " + members);
        Assert.assertEquals(leads.get(0).operator(), expected, "Team lead in the popup");
    }

    @And("exactly one team member should be the Team lead")
    public void exactlyOneTeamMemberShouldBeTheTeamLead() {
        List<Member> members = page().members();
        Assert.assertEquals(members.stream().filter(Member::lead).count(), 1L, "Team leads in the popup: " + members);
    }

    @Then("team member {int} Operator should show {string}")
    public void teamMemberOperatorShouldShow(int member, String message) {
        Assert.assertEquals(OperatorTeamPage.REQUIRED, message, "Only the required message is modelled");
        Assert.assertTrue(page().waitForMemberFieldError(OPERATOR_COL, index(member), 8),
                "Team member " + member + "'s Operator does not show '" + message + "'");
    }

    /** Build 1.0.25: the Level is not required any more (no "*"); an empty member's Level shows "No Level", no error. */
    @And("team member {int} Level should not show an error")
    public void teamMemberLevelShouldNotShowAnError(int member) {
        Assert.assertFalse(page().memberFieldShowsError(LEVEL_COL, index(member)),
                "Operator Team > team member " + member + ": the Level shows an error - build 1.0.25 does not require it");
        Assert.assertEquals(page().memberFieldValue(LEVEL_COL, index(member)), OperatorTeamPage.NO_LEVEL,
                "Operator Team > team member " + member + ": the Level with no operator picked");
    }

    @And("team member {int} Operator should not show an error")
    public void teamMemberOperatorShouldNotShowAnError(int member) {
        Assert.assertFalse(page().memberFieldShowsError(OPERATOR_COL, index(member)),
                "Team member " + member + "'s Operator shows an error although one was picked");
    }

    // ═══════════════════════════════════════════════════════
    //  VIEW POPUP — READ-ONLY
    // ═══════════════════════════════════════════════════════

    @And("no Save or Submit button should be in the Operator Team popup")
    public void noSaveOrSubmitButtonShouldBeInTheOperatorTeamPopup() {
        Assert.assertFalse(page().isFormButtonPresent(), "The View popup shows a Save/Submit button");
    }

    @And("no Add Team Member button should be in the Operator Team popup")
    public void noAddTeamMemberButtonShouldBeInTheOperatorTeamPopup() {
        Assert.assertFalse(page().isAddMemberButtonPresent(), "The View popup offers Add Team Member");
    }

    @And("no team member should offer a Remove button")
    public void noTeamMemberShouldOfferARemoveButton() {
        Assert.assertFalse(page().anyRemoveButton(), "A team member offers Remove in the View popup");
    }

    @And("Team Code field should be non-editable")
    public void teamCodeFieldShouldBeNonEditable() {
        Assert.assertTrue(page().isReadOnly(Field.CODE), "Team Code is editable in the View popup");
    }

    @And("Team Name field should be non-editable")
    public void teamNameFieldShouldBeNonEditable() {
        Assert.assertTrue(page().isReadOnly(Field.NAME), "Team Name is editable in the View popup");
    }

    @And("Description field should be non-editable in Operator Team popup")
    public void descriptionFieldShouldBeNonEditable() {
        Assert.assertTrue(page().isReadOnly(Field.DESCRIPTION), "Description is editable in the View popup");
    }

    @And("no input cursor should be displayed in any Operator Team field")
    public void noInputCursorShouldBeDisplayedInAnyOperatorTeamField() {
        Assert.assertTrue(page().areEditTextsAbsent(), "The View popup renders editable text fields");
    }

    @When("User taps on Team Name field in View popup")
    public void userTapsOnTeamNameFieldInViewPopup() {
        page().tap(Field.NAME);
    }

    @Then("keyboard should NOT be displayed for Operator Team")
    public void keyboardShouldNotBeDisplayedForOperatorTeam() {
        Assert.assertFalse(page().isKeyboardShownWithin(2), "The keyboard opened on a read-only View field");
    }

    @And("every team member's Lead button should be disabled")
    public void everyTeamMembersLeadButtonShouldBeDisabled() {
        int count = page().memberCount();
        Assert.assertTrue(count > 0, "The View popup lists no team members");
        for (int i = 0; i < count; i++) {
            Assert.assertFalse(page().isLeadButtonEnabled(i), "Team member " + (i + 1) + "'s Lead button is enabled in View");
        }
    }

    @When("User expands team member {int}")
    public void userExpandsTeamMember(int member) {
        page().expandMember(index(member));
    }

    @Then("team member {int} Operator and Level should match its header")
    public void teamMemberOperatorAndLevelShouldMatchItsHeader(int member) {
        Member header = page().member(index(member));
        Assert.assertEquals(page().memberFieldValue(OPERATOR_COL, index(member)), header.operator(), "Operator field vs header");
        Assert.assertEquals(page().memberFieldValue(LEVEL_COL, index(member)), header.level(), "Level field vs header");
    }

    @And("team member {int} Operator and Level should be read-only")
    public void teamMemberOperatorAndLevelShouldBeReadOnly(int member) {
        Assert.assertFalse(page().doesTappingOpenMemberMenu(OPERATOR_COL, index(member)),
                "Tapping team member " + member + "'s Operator in the View popup opened its menu");
        Assert.assertFalse(page().doesTappingOpenMemberMenu(LEVEL_COL, index(member)),
                "Tapping team member " + member + "'s Level in the View popup opened its menu");
    }

    // ═══════════════════════════════════════════════════════
    //  SUBMIT / SAVE / CLOSE
    // ═══════════════════════════════════════════════════════

    @When("User clicks Submit button in Operator Team popup")
    public void userClicksSubmitButtonInOperatorTeamPopup() {
        page().clickSubmitButton();
    }

    @When("User clicks Submit button multiple times in Operator Team popup")
    public void userClicksSubmitButtonMultipleTimesInOperatorTeamPopup() {
        page().clickSubmitButtonMultipleTimes();
    }

    @When("User clicks Save button in Operator Team popup")
    public void userClicksSaveButtonInOperatorTeamPopup() {
        clearSharedIfRenaming();
        context.set(SAVED_COUNT, page().memberCount());
        page().clickSubmitButton();
    }

    @When("User clicks Save button multiple times quickly in Operator Team popup")
    public void userClicksSaveButtonMultipleTimesQuicklyInOperatorTeamPopup() {
        clearSharedIfRenaming();
        context.set(SAVED_COUNT, page().memberCount());
        page().clickSubmitButtonMultipleTimes();
    }

    @Then("Operator Team should be created successfully")
    public void operatorTeamShouldBeCreatedSuccessfully() {
        Assert.assertTrue(page().waitForCreateSuccess(45),
                "Operator Team was not created — the Add popup is still open or the list never returned");
    }

    @Then("Operator Team should be updated successfully")
    public void operatorTeamShouldBeUpdatedSuccessfully() {
        Assert.assertTrue(page().waitForUpdateSuccess(45),
                "Operator Team was not updated — the Edit popup is still open or the list never returned");
        String pending = context.getString(NAME_PENDING);
        if (pending != null) {
            context.set(TEAM_NAME, pending);
            context.set(NAME_PENDING, null);
        }
    }

    @When("User clicks Close \"X\" button in Operator Team popup")
    public void userClicksCloseButtonInOperatorTeamPopup() {
        page().clickCloseButton();
    }

    @Then("Operator Team popup should be closed")
    public void operatorTeamPopupShouldBeClosed() {
        boolean closed = page().waitForAllPopupsClosed(10);
        Assert.assertTrue(closed, page().isExitAlertPresentNow()
                ? "The Confirmation Alert appeared instead of the popup closing"
                : "An Operator Team popup is still open");
    }

    @And("Operator Team popup should still be displayed")
    public void operatorTeamPopupShouldStillBeDisplayed() {
        Assert.assertTrue(page().isAnyPopupOpen(), "The Operator Team popup closed even though the save was rejected");
    }

    @Then("the Operator Team banner should read {string}")
    public void theOperatorTeamBannerShouldRead(String message) {
        Assert.assertTrue(page().isBannerShown(message), "The banner '" + message + "' did not appear");
    }

    @And("the Operator Team banner {string} should go away")
    public void theOperatorTeamBannerShouldGoAway(String message) {
        Assert.assertTrue(page().waitForBannerGone(message, 15), "The banner '" + message + "' never went away");
    }

    @Then("exit Confirmation Alert should be displayed for Operator Team")
    public void exitConfirmationAlertShouldBeDisplayedForOperatorTeam() {
        Assert.assertTrue(page().isExitAlertDisplayed(5), "The exit Confirmation Alert did not appear");
        Assert.assertTrue(page().isExitAlertMessageShown(), "The Confirmation Alert does not carry the exit warning");
    }

    @When("User clicks \"Yes, Exit\" on the Operator Team Confirmation Alert")
    public void userClicksYesExitOnTheOperatorTeamConfirmationAlert() {
        page().confirmExit();
    }

    @When("User dismisses the Operator Team Confirmation Alert")
    public void userDismissesTheOperatorTeamConfirmationAlert() {
        page().dismissExitAlert();
    }

    @Then("the Operator Team Confirmation Alert should be closed")
    public void theOperatorTeamConfirmationAlertShouldBeClosed() {
        Assert.assertTrue(page().waitForExitAlertGone(5), "The Confirmation Alert is still open");
    }

    // ═══════════════════════════════════════════════════════
    //  RECORD INTERACTIONS
    // ═══════════════════════════════════════════════════════

    @When("User clicks on the Operator Team record")
    public void userClicksOnTheOperatorTeamRecord() {
        page().clickRecordByName(currentName());
    }

    @When("User clicks Operator Team record multiple times quickly")
    public void userClicksOperatorTeamRecordMultipleTimesQuickly() {
        page().doubleTapRecordByName(currentName());
    }

    @Then("only one View Operator Team popup should open")
    public void onlyOneViewOperatorTeamPopupShouldOpen() {
        Assert.assertTrue(page().isViewPopupDisplayed(), "View Operator Team popup not displayed");
        Assert.assertEquals(page().getViewPopupCount(), 1, "View Operator Team popups open");
    }

    @When("User swipes Operator Team record from right to left")
    public void userSwipesOperatorTeamRecordFromRightToLeft() {
        page().swipeRecordRightToLeft(currentName());
    }

    @When("User clicks Edit on the swiped Operator Team record")
    public void userClicksEditOnTheSwipedOperatorTeamRecord() {
        page().clickEditOnSwipedRow();
    }

    // ═══════════════════════════════════════════════════════
    //  ANOTHER TEAM — NAME, CODE, MEMBER
    // ═══════════════════════════════════════════════════════

    private OperatorTeamPage.CreatedTeam otherTeam() {
        Object other = context.get(OTHER_TEAM);
        Assert.assertNotNull(other, "No other Operator Team was created in this scenario");
        return (OperatorTeamPage.CreatedTeam) other;
    }

    @Given("another Operator Team exists with a known Team Name")
    public void anotherOperatorTeamExistsWithAKnownTeamName() {
        context.set(OTHER_TEAM, page().createTeam());
    }

    @Given("another Operator Team exists with a known member")
    public void anotherOperatorTeamExistsWithAKnownMember() {
        context.set(OTHER_TEAM, page().createTeam());
    }

    @When("User enters the Team Name of the other Operator Team")
    public void userEntersTheTeamNameOfTheOtherOperatorTeam() {
        typeName(otherTeam().name());
    }

    @And("exactly {int} Operator Teams should be listed with the entered Team Name, each with its own ID")
    public void exactlyOperatorTeamsShouldBeListedWithTheEnteredTeamName(int count) {
        String name = currentName();
        List<TeamRow> rows = page().waitForRows(r -> r.stream().filter(t -> name.equals(t.name())).count() == count, 10);
        List<TeamRow> named = rows.stream().filter(t -> name.equals(t.name())).toList();
        Assert.assertEquals(named.size(), count, "Operator Teams named '" + name + "': " + rows);
        Assert.assertEquals(named.stream().map(TeamRow::id).distinct().count(), (long) count,
                "Operator Teams named '" + name + "' do not each have their own ID: " + named);
    }

    @When("User enters the other Operator Team Name")
    public void userEntersTheOtherOperatorTeamName() {
        String name = otherTeam().name();
        page().enterSearchText(name);
        context.set(SEARCH_TERM, name);
    }

    @Then("the other Operator Team should be listed")
    public void theOtherOperatorTeamShouldBeListed() {
        String name = otherTeam().name();
        List<TeamRow> rows = page().waitForRows(r -> r.stream().anyMatch(t -> name.equals(t.name())), 15);
        Assert.assertTrue(rows.stream().anyMatch(t -> name.equals(t.name())), "Operator Team '" + name + "' is not listed: " + rows);
    }

    @When("User clicks on the other Operator Team record")
    public void userClicksOnTheOtherOperatorTeamRecord() {
        page().clickRecordByName(otherTeam().name());
    }

    @And("the other Operator Team should still list its operator with its original level")
    public void theOtherOperatorTeamShouldStillListItsOperatorWithItsOriginalLevel() {
        OperatorTeamPage.CreatedTeam other = otherTeam();
        List<Member> members = page().members();
        Assert.assertEquals(members.size(), 1, "Members of '" + other.name() + "': " + members);
        Assert.assertEquals(members.get(0).operator(), other.operator(), "Operator of '" + other.name() + "'");
        Assert.assertEquals(members.get(0).level(), other.level(), "Level of '" + other.name() + "'");
    }

    @When("User picks the other Operator Team's operator for team member {int}")
    public void userPicksTheOtherOperatorTeamsOperatorForTeamMember(int member) {
        pickedOperators.put(member, page().pickMenuOptionLabelled(OPERATOR_COL, index(member), otherTeam().operator()));
    }

    /** Build 1.0.25: the Level is the operator's own, so the same operator shows the same Level in every team. */
    @Then("team member {int} Level should be the one the other Operator Team shows for that operator")
    public void teamMemberLevelShouldBeTheOneTheOtherOperatorTeamShows(int member) {
        String level = levelFilledFor(member);
        pickedLevels.put(member, level);
        OperatorTeamPage.CreatedTeam other = otherTeam();
        Assert.assertEquals(level, other.level(), "Add Operator Team > Level of operator '" + other.operator()
                + "' here vs in Operator Team '" + other.name() + "'");
    }

    // ═══════════════════════════════════════════════════════
    //  TEAM CODE — CASE, SPACES, SPECIAL CHARACTERS, GENERATION
    // ═══════════════════════════════════════════════════════

    @When("User types a lower-case Team Code")
    public void userTypesALowerCaseTeamCode() {
        String raw = DataGenerator.randomOperatorTeamCode().toLowerCase();
        page().type(Field.CODE, raw);
        context.set(TYPED_RAW_CODE, raw);
    }

    @When("User enters the Team Code of the other Operator Team in lower case")
    public void userEntersTheTeamCodeOfTheOtherOperatorTeamInLowerCase() {
        String code = context.getString(OTHER_CODE);
        Assert.assertNotNull(code, "No other Operator Team code is known in this scenario");
        String raw = code.toLowerCase();
        page().type(Field.CODE, raw);
        context.set(TYPED_RAW_CODE, raw);
    }

    @Then("Team Code field should show the typed code in upper case")
    public void teamCodeFieldShouldShowTheTypedCodeInUpperCase() {
        String raw = context.getString(TYPED_RAW_CODE);
        Assert.assertNotNull(raw, "No Team Code was typed in this scenario");
        Assert.assertEquals(page().value(Field.CODE), raw.toUpperCase(), "Team Code field");
    }

    @When("User enters a Team Code with leading and trailing spaces")
    public void userEntersATeamCodeWithLeadingAndTrailingSpaces() {
        String code = DataGenerator.randomOperatorTeamCode();
        typeInto(Field.CODE, " " + code + " ");
        context.set(TRIMMED_CODE, code);
    }

    @And("Operator Team row should show the entered Team Code without its spaces")
    public void operatorTeamRowShouldShowTheEnteredTeamCodeWithoutItsSpaces() {
        Assert.assertEquals(row(ROW_CURRENT, "current").code(), context.getString(TRIMMED_CODE), "Operator Team row Team Code");
    }

    @When("User enters a Team Code with special characters")
    public void userEntersATeamCodeWithSpecialCharacters() {
        typeInto(Field.CODE, "@#" + DataGenerator.randomOperatorTeamCode());
    }

    @When("User enters a Team Code of only spaces")
    public void userEntersATeamCodeOfOnlySpaces() {
        typeInto(Field.CODE, "   ");
    }

    @And("Operator Team row should show a Team Code generated from the Team Name")
    public void operatorTeamRowShouldShowATeamCodeGeneratedFromTheTeamName() {
        String expected = currentName().toUpperCase().replace('_', '-');
        Assert.assertEquals(row(ROW_CURRENT, "current").code(), expected, "Team Code generated from '" + currentName() + "'");
    }

    @When("User clears Team Code")
    public void userClearsTeamCode() {
        page().clear(Field.CODE);
    }

    // ═══════════════════════════════════════════════════════
    //  EDITING EXISTING MEMBERS + PAIRS IN VIEW
    // ═══════════════════════════════════════════════════════


    @When("User picks an operator not yet in the team for team member {int}")
    public void userPicksAnOperatorNotYetInTheTeamForTeamMember(int member) {
        List<String> taken = new ArrayList<>();
        for (Member m : page().members()) if (m.operator() != null) taken.add(m.operator());
        context.set(REPLACED_OPERATOR, page().member(index(member)).operator());
        pickedOperators.put(member, page().pickMenuOptionNotIn(OPERATOR_COL, index(member), taken));
    }

    @And("the popup should list the picked operator and no longer list the operator it replaced")
    public void thePopupShouldListThePickedOperatorAndNoLongerListTheOperatorItReplaced() {
        String replaced = context.getString(REPLACED_OPERATOR);
        Assert.assertNotNull(replaced, "No operator was replaced in this scenario");
        List<String> operators = page().members().stream().map(Member::operator).toList();
        Assert.assertTrue(operators.containsAll(pickedOperators.values()), "Picked operators missing from the popup: " + operators);
        Assert.assertFalse(operators.contains(replaced), "The replaced operator '" + replaced + "' is still listed: " + operators);
    }

    @And("the popup should list exactly the operators picked for the team with their Levels")
    public void thePopupShouldListExactlyTheOperatorAndLevelPairsPickedForTheTeam() {
        List<String> expected = new ArrayList<>();
        for (Integer member : pickedOperators.keySet()) expected.add(pickedOperators.get(member) + " | " + pickedLevels.get(member));
        List<String> shown = new ArrayList<>();
        for (Member m : page().members()) shown.add(m.operator() + " | " + m.level());
        expected.sort(String::compareTo);
        shown.sort(String::compareTo);
        Assert.assertEquals(shown, expected, "Operator | level pairs in the popup");
    }

    @When("User collapses team member {int}")
    public void userCollapsesTeamMember(int member) {
        page().collapseMember(index(member));
    }

    @Then("team member {int} Operator and Level fields should be hidden")
    public void teamMemberOperatorAndLevelFieldsShouldBeHidden(int member) {
        Assert.assertFalse(page().isMemberFieldPresent(OPERATOR_COL, index(member)), "Operator field still shown for team member " + member);
        Assert.assertFalse(page().isMemberFieldPresent(LEVEL_COL, index(member)), "Level field still shown for team member " + member);
    }

    @Then("team member {int} Operator field should show the picked operator")
    public void teamMemberOperatorFieldShouldShowThePickedOperator(int member) {
        Assert.assertEquals(page().memberFieldValue(OPERATOR_COL, index(member)), pickedOperators.get(member), "Operator field of team member " + member);
    }

    @And("team member {int} Level field should show its Level")
    public void teamMemberLevelFieldShouldShowThePickedLevel(int member) {
        Assert.assertEquals(page().memberFieldValue(LEVEL_COL, index(member)), pickedLevels.get(member), "Level field of team member " + member);
    }

    // ═══════════════════════════════════════════════════════
    //  NAVIGATION — ACCOUNT PREFERENCES, ROLES & LEVELS
    // ═══════════════════════════════════════════════════════

    @When("User goes back to Account Preferences from the list")
    public void userGoesBackToAccountPreferencesFromTheList() {
        page().goBackToAccountPreferences();
    }

    @Then("Account Preferences should be displayed")
    public void accountPreferencesShouldBeDisplayed() {
        Assert.assertTrue(page().isAccountPreferencesDisplayed(), "Account Preferences is not displayed");
    }

    @When("User opens Roles & Levels from Configurations")
    public void userOpensRolesAndLevelsFromConfigurations() {
        page().openRolesAndLevels();
    }

    @Then("Roles & Levels should list at least one role")
    public void rolesAndLevelsShouldListAtLeastOneRole() {
        Assert.assertTrue(page().roleCount() > 0, "Roles & Levels lists no role");
    }

    @When("User reads the skill levels of every role in Roles & Levels")
    public void userReadsTheSkillLevelsOfEveryRoleInRolesAndLevels() {
        context.set(ROLE_LEVELS, page().readSkillLevelsOfAllRoles());
    }

    @Then("team member {int} Level should be one of the skill levels from Roles & Levels")
    @SuppressWarnings("unchecked")
    public void teamMemberLevelShouldBeOneOfTheSkillLevelsFromRolesAndLevels(int member) {
        List<String> defined = (List<String>) context.get(ROLE_LEVELS);
        Assert.assertNotNull(defined, "The Roles & Levels skill levels were never read");
        String shown = pickedLevels.get(member);
        Assert.assertNotNull(shown, "No Level was noted for team member " + member);
        Assert.assertTrue(defined.contains(shown), "Add Operator Team > team member " + member + " shows Level '" + shown
                + "', which Roles & Levels does not define: " + defined);
    }

    // ═══════════════════════════════════════════════════════
    //  MACHINE — OPERATOR TEAM SUBSCRIPTION
    // ═══════════════════════════════════════════════════════

    private MachineCreatePage machines() {
        return new MachineCreatePage(driver);
    }

    @After(value = "@integration", order = 1)
    public void returnToOperatorTeamListAfterIntegration() {
        AndroidDriver current = AppHooks.getDriver();
        if (current == null) return;
        OperatorTeamPage teams = new OperatorTeamPage(current);
        if (!teams.isOnOperatorTeamList()) teams.returnToOperatorTeamList();
    }

    private String teamMachine() {
        String name = context.getString(TEAM_MACHINE);
        Assert.assertNotNull(name, "No team-operated machine is known in this scenario");
        return name;
    }

    @Given("a Production machine operated by a team exists")
    public void aProductionMachineOperatedByATeamExists() {
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.MACHINE_TEAM);
        if (name == null) {
            page().goBackToAccountPreferences();
            new UserCreatePage(driver).clickOnFeature("Machines");
            name = DataGenerator.randomMachineName();
            MachineCreatePage machines = machines();
            machines.ensureModuleListReady();
            machines.clickAddButton();
            if (!machines.isAddScreenDisplayed()) throw new IllegalStateException("Add New Machine did not open");
            machines.enterMachineName(name);
            machines.addNonOverlappingShifts(2);
            machines.selectLicenseType("Production");
            machines.setFormSetting("Machine Operated By Team", true);
            machines.clickSubmitButton();
            if (!machines.waitForReturnToList(25)) throw new IllegalStateException("The team-operated machine '" + name + "' was not saved");
            GlobalEntityStore.setLatestName(GlobalEntityStore.MACHINE_TEAM, name);
            page().goBackToAccountPreferences();
            new UserCreatePage(driver).clickOnFeature("Operator Team");
            Assert.assertTrue(page().isListScreenDisplayed(), "Did not return to the Operator Team list after creating the machine");
        }
        context.set(TEAM_MACHINE, name);
    }

    @When("User searches for the team-operated machine")
    public void userSearchesForTheTeamOperatedMachine() {
        machines().searchRecord(teamMachine());
    }

    @When("User long presses the team-operated machine")
    public void userLongPressesTheTeamOperatedMachine() {
        machines().longPressRecord(teamMachine());
    }

    @Then("Action Menus should offer {string}")
    public void actionMenusShouldOffer(String option) {
        Assert.assertTrue(machines().isActionMenusBottomSheetDisplayed(), "Action Menus did not open");
        Assert.assertTrue(page().isActionMenuOptionOffered(option), "Action Menus does not offer '" + option + "'");
    }

    @When("User opens Operator Team Subscription from Action Menus")
    public void userOpensOperatorTeamSubscriptionFromActionMenus() {
        page().openOperatorTeamSubscription();
    }

    @Then("Operator Team Subscription popup should be displayed")
    public void operatorTeamSubscriptionPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isOperatorTeamSubscriptionDisplayed(), "Operator Team Subscription is not displayed");
    }

    @When("User clicks the add button in Operator Team Subscription")
    public void userClicksTheAddButtonInOperatorTeamSubscription() {
        page().clickOperatorTeamSubscriptionAdd();
    }

    @Then("Select Operator Teams sheet should be displayed")
    public void selectOperatorTeamsSheetShouldBeDisplayed() {
        Assert.assertTrue(page().isSelectTeamsSheetDisplayed(), "Select Operator Teams is not displayed");
    }

    @When("User searches the Select Operator Teams sheet for the new Operator Team")
    public void userSearchesTheSelectOperatorTeamsSheetForTheNewOperatorTeam() {
        page().searchSelectTeamsSheet(currentName());
    }

    @Then("the Select Operator Teams sheet should offer the new Operator Team with its ID")
    public void theSelectOperatorTeamsSheetShouldOfferTheNewOperatorTeamWithItsId() {
        String expected = row(ROW_CURRENT, "current").id() + "\n" + currentName();
        String term = currentName().toLowerCase();
        List<String> rows = page().selectTeamsSheetRows(r -> r.contains(expected)
                && r.stream().allMatch(d -> d.toLowerCase().contains(term)), 10);
        Assert.assertTrue(rows.contains(expected), "Select Operator Teams does not offer '" + expected.replace("\n", " / ") + "': " + rows);
        for (String row : rows) {
            Assert.assertTrue(row.toLowerCase().contains(term), "Select Operator Teams lists a team that does not match the search: " + row);
        }
    }

    @When("User dismisses the Select Operator Teams sheet")
    public void userDismissesTheSelectOperatorTeamsSheet() {
        page().dismissSelectTeamsSheet();
    }

    @Then("Select Operator Teams sheet should be closed")
    public void selectOperatorTeamsSheetShouldBeClosed() {
        Assert.assertTrue(page().waitForSelectTeamsSheetClosed(8), "Select Operator Teams is still open");
    }

    @When("User closes the Operator Team Subscription popup")
    public void userClosesTheOperatorTeamSubscriptionPopup() {
        page().closeOperatorTeamSubscription();
    }

    @Then("Operator Team Subscription popup should be closed")
    public void operatorTeamSubscriptionPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForOperatorTeamSubscriptionClosed(8), "Operator Team Subscription is still open");
    }
}
