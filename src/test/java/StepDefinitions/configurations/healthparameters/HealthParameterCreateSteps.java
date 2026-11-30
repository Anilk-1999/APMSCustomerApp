package StepDefinitions.configurations.healthparameters;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.healthparameters.HealthParameterCreatePage;
import pageObject.configurations.healthparameters.HealthParameterCreatePage.Dropdown;
import pageObject.configurations.healthparameters.HealthParameterCreatePage.HealthRow;
import pageObject.configurations.healthparameters.HealthParameterCreatePage.SavedHealth;
import utilities.DataGenerator;
import utilities.GlobalEntityStore;
import utilities.ScenarioContext;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class HealthParameterCreateSteps {

    static final String MACHINE_SLOT   = "HEALTH_MACHINE";
    static final String TYPED_NAME     = "HEALTH_TYPED_NAME";
    static final String COUNT_NOTED    = "HEALTH_COUNT_NOTED";
    static final String PARAMETER      = "HEALTH_PARAMETER";
    static final String FIRST_UOMS     = "HEALTH_FIRST_UOMS";
    static final String CURRENT_UOMS   = "HEALTH_CURRENT_UOMS";
    static final String UOM_CHOSEN     = "HEALTH_UOM";
    static final String SEARCHED       = "HEALTH_SEARCHED";
    static final String TICKED_USER    = "HEALTH_TICKED_USER";
    static final String NOTED_FORM     = "HEALTH_NOTED_FORM";

    private static final String COLOR_LOOKS   = "HEALTH_COLOR_LOOKS";
    private static final String LISTED_USERS  = "HEALTH_LISTED_USERS";
    private static final String SUMMARY       = "HEALTH_REMINDER_SUMMARY";
    private static final String IMAGES_BEFORE = "HEALTH_IMAGES_BEFORE";
    private static final String USERS_BEFORE_SEARCH = "HEALTH_USERS_BEFORE_SEARCH";
    private static final String PADDED_NAME   = "HEALTH_PADDED_NAME";

    private static final int USERS_TO_SUBSCRIBE = 2;
    private static boolean machineReady;

    private final AndroidDriver       driver;
    private final ScenarioContext     context;
    private HealthParameterCreatePage page;

    @SuppressWarnings("unused")
    public HealthParameterCreateSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private HealthParameterCreatePage page() {
        if (page == null) page = new HealthParameterCreatePage(driver);
        return page;
    }

    // ═══════════════════════════════════════════════════════
    //  SETUP AND NAVIGATION
    // ═══════════════════════════════════════════════════════

    @And("User has a machine for Health Parameters")
    public void userHasAMachineForHealthParameters() {
        if (machineReady && GlobalEntityStore.hasLatestName(MACHINE_SLOT)) return;
        if (page().isOnHealthListNow()) page().backToMachines();
        if (!GlobalEntityStore.hasLatestName(MACHINE_SLOT)) GlobalEntityStore.setLatestName(MACHINE_SLOT, page().createTestMachine());
        String name = GlobalEntityStore.getLatestName(MACHINE_SLOT);
        int users = page().subscribeUsers(name, USERS_TO_SUBSCRIBE);
        Assert.assertTrue(users >= USERS_TO_SUBSCRIBE + 1, name + " has only " + users + " subscribed users");
        machineReady = true;
    }

    /**
     * A full suite creates more Health Parameters than one machine may hold (the cap is 45), so a machine this
     * close to it is retired before the scenario starts. A scenario creates at most two records: its setup record
     * and its own.
     */
    private static final int ROLL_OVER_AT = HealthParameterCreatePage.HEALTH_CAP - 5;

    @And("User is on the Health Parameters list of the Health test machine")
    public void userIsOnTheHealthParametersListOfTheHealthTestMachine() {
        openHealthListOf(machine());
        int count = page().waitForHeaderCount(c -> c >= 0, 10);
        Assert.assertTrue(count >= 0, "The Health Parameters header shows no count: " + page().headerText());
        if (count < ROLL_OVER_AT) return;

        String full = machine();
        page().backToMachines();
        String fresh = page().createTestMachine();
        GlobalEntityStore.setLatestName(MACHINE_SLOT, fresh);
        int users = page().subscribeUsers(fresh, USERS_TO_SUBSCRIBE);
        Assert.assertTrue(users >= USERS_TO_SUBSCRIBE + 1, fresh + " has only " + users + " subscribed users");
        // Every stored setup record is on the retired machine's list, out of reach from the new one.
        HealthParameterUpdateSteps.forgetEveryRecord();
        System.out.println("[Health] " + full + " holds " + count + " of " + HealthParameterCreatePage.HEALTH_CAP
                + " Health Parameters; continuing on the new machine " + fresh);
        openHealthListOf(fresh);
        int freshCount = page().waitForHeaderCount(c -> c >= 0, 10);
        Assert.assertEquals(freshCount, 0, "The new machine " + fresh + " already lists Health Parameters");
    }

    private void openHealthListOf(String machine) {
        if (page().isOnHealthListOf(machine, 3)) return;
        if (page().isOnHealthListNow()) page().backToMachines();
        if (!page().isMachinesListDisplayed()) Assert.fail("Neither the Health list nor the Machines list is on screen: " + page().labelsOnScreen());
        page().searchMachine(machine);
        page().openActionMenusOf(machine);
        page().openHealthParametersFromActionMenus();
        Assert.assertTrue(page().isOnHealthListOf(machine, 10), "The Health Parameters list of " + machine + " did not open");
    }

    @When("User clicks the back arrow on the Health Parameters list")
    public void userClicksTheBackArrowOnTheHealthParametersList() {
        page().backToMachines();
    }

    @Then("Machines list should be displayed")
    public void machinesListShouldBeDisplayed() {
        if (!page().isMachinesListDisplayed()) Assert.fail("The Machines list is not displayed: " + page().labelsOnScreen());
    }

    @And("User enters the Health test machine name in search")
    public void userEntersTheHealthTestMachineNameInSearch() {
        page().typeSearch(machine());
    }

    @Then("the Health test machine should be the only machine listed")
    public void theHealthTestMachineShouldBeTheOnlyMachineListed() {
        List<String> rows = page().waitForMachineRows(r -> r.size() == 1 && r.get(0).contains(machine()), 10);
        Assert.assertEquals(rows.size(), 1, "Searching '" + machine() + "' lists " + rows);
        Assert.assertTrue(rows.get(0).contains(machine()), "Searching '" + machine() + "' lists " + rows);
    }

    @And("User enters the new Health Name in search")
    public void userEntersTheNewHealthNameInSearch() {
        page().typeSearch(typedName());
    }

    @Then("the new Health record should be the only one listed")
    public void theNewHealthRecordShouldBeTheOnlyOneListed() {
        String name = typedName();
        List<HealthRow> rows = page().waitForRows(r -> r.size() == 1 && r.get(0).name().equals(name), 10);
        if (rows.isEmpty()) {
            // The app's search can lag behind a save (run172, after a rename). Search again once; the checks stay exact.
            page().typeSearch(name);
            rows = page().waitForRows(r -> r.size() == 1 && r.get(0).name().equals(name), 20);
        }
        Assert.assertEquals(rows.size(), 1, "Searching '" + name + "' lists " + rows);
        Assert.assertEquals(rows.get(0).name(), name, "Searching '" + name + "' lists " + rows);
        Assert.assertTrue(rows.get(0).id().matches("#HPA[0-9]+"), "The new row has no record id: " + rows.get(0));
        Assert.assertEquals(rows.get(0).status(), "Active", "A new record should be Active: " + rows.get(0));
    }

    @And("User long presses the Health test machine")
    public void userLongPressesTheHealthTestMachine() {
        page().openActionMenusOf(machine());
    }

    @Then("Action Menus should be displayed")
    public void actionMenusShouldBeDisplayed() {
        Assert.assertTrue(page().isActionMenusDisplayed(), "Action Menus is not displayed");
    }

    @And("Action Menus should offer {string}")
    public void actionMenusShouldOffer(String option) {
        Assert.assertTrue(page().isActionMenuOptionShown(option), "Action Menus does not offer '" + option + "'");
    }

    @When("User taps {string} in Action Menus")
    public void userTapsInActionMenus(String option) {
        Assert.assertEquals(option, "Health Parameters", "Only Health Parameters is opened from Action Menus here");
        page().openHealthParametersFromActionMenus();
    }

    // ═══════════════════════════════════════════════════════
    //  HEALTH PARAMETERS LIST
    // ═══════════════════════════════════════════════════════

    @Then("Health Parameters list should be displayed for the Health test machine")
    public void healthParametersListShouldBeDisplayedForTheHealthTestMachine() {
        if (!page().isOnHealthListOf(machine(), 15)) {
            Assert.fail("The Health Parameters list of " + machine() + " is not displayed: " + page().labelsOnScreen());
        }
    }

    @And("Health Parameters breadcrumb should read {string}")
    public void healthParametersBreadcrumbShouldRead(String expected) {
        Assert.assertEquals(String.join(" > ", page().breadcrumb()), expected, "Health Parameters breadcrumb");
    }

    @And("Health Parameters header should read {string}")
    public void healthParametersHeaderShouldRead(String expected) {
        List<String> lines = Arrays.asList(page().headerText().split("\n"));
        Assert.assertEquals(lines.get(0).trim(), "Health Parameters", "Header title: " + lines);
        Assert.assertEquals(lines.get(lines.size() - 1).trim(), expected, "Header subtitle: " + lines);
    }

    @And("Health Parameters header should show the number of health parameters")
    public void healthParametersHeaderShouldShowTheNumberOfHealthParameters() {
        int count = page().headerCount();
        Assert.assertTrue(count >= 0, "The header shows no count: " + page().headerText());
        Assert.assertTrue(page().isListEndShown(), "The list does not fit on one screen, so its rows cannot all be counted");
        Assert.assertEquals(page().renderedRows().size(), count, "Rows listed vs the header count");
    }

    @And("Health Parameters list should offer Search, Add, Sort and Filter")
    public void healthParametersListShouldOfferSearchAddSortAndFilter() {
        Assert.assertTrue(page().areListButtonsShown(), "Search, Add, Sort and Filter are not all on the Health list");
    }

    @When("User notes the Health Parameters count")
    public void userNotesTheHealthParametersCount() {
        int count = page().headerCount();
        Assert.assertTrue(count >= 0, "The header shows no count: " + page().headerText());
        context.set(COUNT_NOTED, count);
    }

    @And("Health Parameters header should show the noted count")
    public void healthParametersHeaderShouldShowTheNotedCount() {
        int noted = (Integer) context.get(COUNT_NOTED);
        Assert.assertEquals(page().waitForHeaderCount(n -> n == noted, 8), noted, "Health Parameters count");
    }

    @And("Health Parameters header should show one more than the noted count")
    public void healthParametersHeaderShouldShowOneMoreThanTheNotedCount() {
        int noted = (Integer) context.get(COUNT_NOTED);
        Assert.assertEquals(page().waitForHeaderCount(n -> n == noted + 1, 10), noted + 1, "Health Parameters count after a create");
    }

    @When("User clicks Add on the Health Parameters list")
    public void userClicksAddOnTheHealthParametersList() {
        page().clickAdd();
    }

    // ═══════════════════════════════════════════════════════
    //  FORM — SCREEN AND FIELDS
    // ═══════════════════════════════════════════════════════

    @Then("{string} screen should be displayed")
    public void screenShouldBeDisplayed(String title) {
        if (!page().isScreenDisplayed(title)) Assert.fail("'" + title + "' is not displayed: " + page().labelsOnScreen());
    }

    @And("{string} screen should still be displayed")
    public void screenShouldStillBeDisplayed(String title) {
        if (!page().isScreenStillDisplayed(title)) Assert.fail("'" + title + "' is no longer displayed: " + page().labelsOnScreen());
    }

    @And("Health breadcrumb should read {string}")
    public void healthBreadcrumbShouldRead(String expected) {
        page().scrollFormToTop();
        Assert.assertEquals(String.join(" > ", page().breadcrumb()), expected, "Health form breadcrumb");
    }

    @And("Health field {string} should show the hint {string}")
    public void healthFieldShouldShowTheHint(String field, String hint) {
        Assert.assertEquals(page().fieldHint(field).split("\n")[0], hint, field + " label");
    }

    @And("Health field {string} should be empty")
    public void healthFieldShouldBeEmpty(String field) {
        Assert.assertEquals(page().fieldText(field), "", field + " should be empty");
    }

    @And("Health field {string} should hold {string}")
    public void healthFieldShouldHold(String field, String value) {
        Assert.assertEquals(page().fieldText(field), value, field);
    }

    @And("Health field {string} should show the error {string}")
    public void healthFieldShouldShowTheError(String field, String error) {
        Assert.assertEquals(page().fieldError(field), error, field + " error (hint: " + page().fieldHint(field) + ")");
    }

    @Then("Health fields {string} should each show the error {string}")
    public void healthFieldsShouldEachShowTheError(String fields, String error) {
        List<String> wrong = new ArrayList<>();
        for (String name : split(fields)) {
            String actual = isDropdown(name) ? page().dropdown(name).error() : page().fieldError(name);
            if (!actual.equals(error)) wrong.add(name + " shows '" + actual + "'");
        }
        Assert.assertTrue(wrong.isEmpty(), "Expected '" + error + "' on every one of " + fields + ", but " + wrong);
    }

    private static boolean isDropdown(String name) {
        return List.of("Data Source", "Machine Status", "Parameter Name", "UOM", "Range Type", "No of Decimal").contains(name);
    }

    @When("User taps the Health field {string}")
    public void userTapsTheHealthField(String field) {
        if (field.equals("Stop Trigger")) {
            page().openDuration();
        } else if (field.equals("Set Reminder")) {
            page().openReminder();
        } else {
            page().tapField(field);
        }
    }

    @When("User enters {string} in the Health field {string}")
    public void userEntersInTheHealthField(String value, String field) {
        page().typeField(field, value);
    }

    @When("User enters a unique Health Name")
    public void userEntersAUniqueHealthName() {
        String name = DataGenerator.randomHealthName();
        page().typeField("Health Name", name);
        context.set(TYPED_NAME, name);
    }

    @When("User enters a unique Health Name with symbols and digits")
    public void userEntersAUniqueHealthNameWithSymbolsAndDigits() {
        String name = "Hlth #@&-9_" + DataGenerator.randomHealthName().replace("Health_", "");
        page().typeField("Health Name", name);
        context.set(TYPED_NAME, name);
    }

    @When("User enters a unique Health Name with leading and trailing spaces")
    public void userEntersAUniqueHealthNameWithLeadingAndTrailingSpaces() {
        String name = DataGenerator.randomHealthName();
        page().typeRaw("Health Name", "  " + name + "  ");
        context.set(TYPED_NAME, name);
        context.set(PADDED_NAME, "  " + name + "  ");
    }

    @Then("Health field {string} should hold the name with its spaces")
    public void healthFieldShouldHoldTheNameWithItsSpaces(String field) {
        Assert.assertEquals(page().fieldText(field), context.get(PADDED_NAME), field);
    }

    @And("the Health record should be listed under the trimmed name")
    public void theHealthRecordShouldBeListedUnderTheTrimmedName() {
        String padded = (String) context.get(PADDED_NAME);
        Assert.assertNotNull(page().findRow(typedName()), "'" + typedName() + "' is not listed");
        Assert.assertTrue(page().renderedRows().stream().noneMatch(r -> r.name().equals(padded)), "The name was listed with its spaces");
    }

    @When("User enters only spaces in the Health Name")
    public void userEntersOnlySpacesInTheHealthName() {
        page().typeRaw("Health Name", "     ");
        Assert.assertEquals(page().fieldText("Health Name").trim(), "", "Health Name should hold only spaces");
    }

    @Then("Health field {string} should hold only spaces")
    public void healthFieldShouldHoldOnlySpaces(String field) {
        String text = page().fieldText(field);
        Assert.assertFalse(text.isEmpty(), field + " is empty: the spaces were not typed");
        Assert.assertTrue(text.isBlank(), field + " holds '" + text + "'");
    }

    @When("User types {int} characters into the Health field {string}")
    public void userTypesCharactersIntoTheHealthField(int length, String field) {
        page().typeRaw(field, filler(length));
    }

    private static String filler(int length) {
        StringBuilder text = new StringBuilder();
        while (text.length() < length) text.append("Abcde12345");
        return text.substring(0, length);
    }

    @Then("Health field {string} should hold exactly {int} characters")
    public void healthFieldShouldHoldExactlyCharacters(String field, int length) {
        String text = page().fieldText(field);
        Assert.assertEquals(text.length(), length, field + " holds '" + text + "'");
        Assert.assertEquals(text, filler(length), field + " should keep the first " + length + " characters typed");
    }

    @And("Health field {string} should hold the entered name")
    public void healthFieldShouldHoldTheEnteredName(String field) {
        Assert.assertEquals(page().fieldText(field), typedName(), field);
    }

    @And("Health field {string} should hold exactly {int} characters of the entered name")
    public void healthFieldShouldHoldExactlyCharactersOfTheEnteredName(String field, int length) {
        String text = page().fieldText(field);
        Assert.assertEquals(text.length(), length, field + " holds '" + text + "'");
        Assert.assertEquals(text, typedName(), field);
    }

    @And("Health field {string} should show the prefix {string}")
    public void healthFieldShouldShowThePrefix(String field, String prefix) {
        Assert.assertEquals(page().prefixOf(field), prefix, field + " prefix");
    }

    @And("Health note {string} should be displayed")
    public void healthNoteShouldBeDisplayed(String note) {
        Assert.assertTrue(page().isNoteShown(note), "The note '" + note + "' is not on the form");
    }

    /** Both checks from one sweep of the form: two sweeps cost ~12 s each. */
    @Then("the Health form should show {string} and not show {string}")
    public void theHealthFormShouldShowAndNotShow(String shownNames, String hiddenNames) {
        Set<String> shown = new LinkedHashSet<>(split(shownNames));
        Set<String> hidden = new LinkedHashSet<>(split(hiddenNames));
        Set<String> all = new LinkedHashSet<>(shown);
        all.addAll(hidden);
        Set<String> seen = page().sectionsOnForm(all);
        Set<String> missing = new LinkedHashSet<>(shown);
        missing.removeAll(seen);
        Set<String> wrongly = new LinkedHashSet<>(hidden);
        wrongly.retainAll(seen);
        Assert.assertTrue(missing.isEmpty() && wrongly.isEmpty(),
                "The Health form does not show " + missing + " and shows " + wrongly + ", which do not belong to this choice");
    }

    @And("the Health form should not show {string}")
    public void theHealthFormShouldNotShow(String names) {
        Set<String> seen = page().sectionsOnForm(new LinkedHashSet<>(split(names)));
        Assert.assertTrue(seen.isEmpty(), "The Health form shows " + seen + ", which do not belong to this choice");
    }

    @And("Health Timeout toggle should be off")
    public void healthTimeoutToggleShouldBeOff() {
        Assert.assertFalse(page().isTimeoutOn(), "Health Timeout is on: Stop Trigger is shown");
    }

    @Then("Health Timeout toggle should be on")
    public void healthTimeoutToggleShouldBeOn() {
        Assert.assertTrue(page().isTimeoutOn(), "Health Timeout is off: Stop Trigger is not shown");
    }

    @And("Health form button should read {string}")
    public void healthFormButtonShouldRead(String caption) {
        Assert.assertEquals(page().formButtonCaption(), caption, "Health form button");
    }

    @When("User clicks Submit on the Health form")
    public void userClicksSubmitOnTheHealthForm() {
        page().clickSubmit();
    }

    @When("User clicks the back arrow on the Health form")
    public void userClicksTheBackArrowOnTheHealthForm() {
        page().clickFormBack();
    }

    // ═══════════════════════════════════════════════════════
    //  DROPDOWNS
    // ═══════════════════════════════════════════════════════

    @And("Health dropdown {string} should be empty and {word}")
    public void healthDropdownShouldBeEmptyAnd(String name, String state) {
        Dropdown dropdown = page().dropdown(name);
        Assert.assertEquals(dropdown.value(), "", name + " should be empty");
        Assert.assertEquals(dropdown.label(), name + " *", name + " label should carry the mandatory mark");
        Assert.assertEquals(dropdown.enabled(), state.equals("enabled"), name + " should be " + state);
    }

    @And("Health dropdown {string} should read {string}")
    public void healthDropdownShouldRead(String name, String value) {
        Assert.assertEquals(page().dropdown(name).value(), value, name);
    }

    @And("Health dropdown {string} should hold no value")
    public void healthDropdownShouldHoldNoValue(String name) {
        Assert.assertEquals(page().dropdown(name).value(), "", name + " still holds a value");
    }

    @And("Health dropdown {string} should be {word}")
    public void healthDropdownShouldBe(String name, String state) {
        Assert.assertTrue(state.equals("enabled") || state.equals("disabled"), "Unknown state " + state);
        Assert.assertEquals(page().dropdown(name).enabled(), state.equals("enabled"), name + " should be " + state);
    }

    @And("Health dropdown {string} should show the error {string}")
    public void healthDropdownShouldShowTheError(String name, String error) {
        Dropdown dropdown = page().dropdown(name);
        Assert.assertEquals(dropdown.error(), error, name + " error (" + dropdown + ")");
    }

    @When("User opens the Health dropdown {string}")
    public void userOpensTheHealthDropdown(String name) {
        page().openDropdown(name);
    }

    @Then("the open Health dropdown should offer exactly {string}")
    public void theOpenHealthDropdownShouldOfferExactly(String options) {
        Assert.assertEquals(page().openDropdownOptions(), split(options), "Dropdown options");
    }

    @When("User dismisses the open Health dropdown")
    public void userDismissesTheOpenHealthDropdown() {
        page().dismissDropdown();
    }

    @Then("the Health dropdown options should be closed")
    public void theHealthDropdownOptionsShouldBeClosed() {
        Assert.assertTrue(page().waitForDropdownClosed(5), "The dropdown options are still open");
    }

    @When("User selects {string} in the Health dropdown {string}")
    public void userSelectsInTheHealthDropdown(String option, String name) {
        page().select(name, option);
    }

    @When("User selects {string} in the Health dropdown {string} unless it is fixed")
    public void userSelectsInTheHealthDropdownUnlessItIsFixed(String option, String name) {
        Dropdown dropdown = page().dropdown(name);
        if (dropdown.enabled()) {
            page().select(name, option);
        } else {
            Assert.assertEquals(dropdown.value(), option, name + " is fixed at another value");
        }
    }

    @When("User selects the first Parameter Name that has a UOM")
    public void userSelectsTheFirstParameterNameThatHasAUom() {
        String parameter = page().selectParameterWithUom();
        List<String> uoms = page().optionsOf("UOM");
        Assert.assertFalse(uoms.isEmpty(), parameter + " enables UOM but offers no UOM");
        context.set(PARAMETER, parameter);
        context.set(FIRST_UOMS, uoms);
        context.set(CURRENT_UOMS, uoms);
    }

    @Then("Health dropdown {string} should read the chosen Parameter Name")
    public void healthDropdownShouldReadTheChosenParameterName(String name) {
        Object parameter = context.get(PARAMETER);
        Assert.assertNotNull(parameter, "No Parameter Name was chosen in this scenario");
        Assert.assertEquals(page().dropdown(name).value(), parameter, name);
    }

    @SuppressWarnings("unchecked")
    @Then("Health dropdown {string} should read the first UOM the Parameter Name offers")
    public void healthDropdownShouldReadTheFirstUomTheParameterNameOffers(String name) {
        List<String> uoms = (List<String>) context.get(CURRENT_UOMS);
        Assert.assertNotNull(uoms, "No Parameter Name was chosen in this scenario");
        Assert.assertEquals(page().dropdown(name).value(), uoms.get(0), name + " after choosing " + context.get(PARAMETER));
    }

    @When("User selects the last offered UOM")
    public void userSelectsTheLastOfferedUom() {
        List<String> uoms = page().chooseUom(true);
        context.set(UOM_CHOSEN, uoms.get(uoms.size() - 1));
    }

    @When("User selects another Parameter Name with a different UOM list")
    @SuppressWarnings("unchecked")
    public void userSelectsAnotherParameterNameWithADifferentUomList() {
        String first = (String) context.get(PARAMETER);
        List<String> firstUoms = (List<String>) context.get(FIRST_UOMS);
        Assert.assertNotNull(first, "No first Parameter Name was chosen");
        Set<String> skip = new LinkedHashSet<>(List.of("Count", first));
        for (int attempt = 0; attempt < 6; attempt++) {
            String parameter = page().selectParameterWithUom(skip);
            List<String> uoms = page().optionsOf("UOM");
            if (!uoms.isEmpty() && !uoms.equals(firstUoms)) {
                context.set(PARAMETER, parameter);
                context.set(CURRENT_UOMS, uoms);
                return;
            }
            skip.add(parameter);
        }
        Assert.fail("No other Parameter Name offers a UOM list different from " + firstUoms);
    }

    @And("the UOM dropdown should offer a different list than the first Parameter Name did")
    @SuppressWarnings("unchecked")
    public void theUomDropdownShouldOfferADifferentListThanTheFirstParameterNameDid() {
        List<String> now = page().optionsOf("UOM");
        Assert.assertFalse(now.isEmpty(), "UOM offers nothing for " + context.get(PARAMETER));
        Assert.assertNotEquals(now, context.get(FIRST_UOMS), "UOM still offers the first Parameter Name's list");
    }

    @When("User selects the first offered UOM")
    public void userSelectsTheFirstOfferedUom() {
        context.set(UOM_CHOSEN, page().chooseUom(false).get(0));
    }

    @Then("Health dropdown {string} should read the chosen UOM")
    public void healthDropdownShouldReadTheChosenUom(String name) {
        Assert.assertEquals(page().dropdown(name).value(), context.get(UOM_CHOSEN), name);
    }

    @Then("the open Health dropdown should offer a search box")
    public void theOpenHealthDropdownShouldOfferASearchBox() {
        Assert.assertTrue(page().dropdownHasSearch(), "The open dropdown has no search box");
    }

    @When("User searches the open Health dropdown for the first three letters of its first option")
    public void userSearchesTheOpenHealthDropdownForTheFirstThreeLettersOfItsFirstOption() {
        List<String> options = page().visibleDropdownOptions();
        Assert.assertFalse(options.isEmpty(), "The open dropdown offers nothing to search");
        String letters = options.get(0).substring(0, Math.min(3, options.get(0).length()));
        context.set(SEARCHED, letters);
        page().searchOpenDropdown(letters);
    }

    @When("User searches the open Health dropdown for {string}")
    public void userSearchesTheOpenHealthDropdownFor(String text) {
        context.set(SEARCHED, text);
        page().searchOpenDropdown(text);
    }

    @Then("every option in the open Health dropdown should contain the searched letters")
    public void everyOptionInTheOpenHealthDropdownShouldContainTheSearchedLetters() {
        String letters = ((String) context.get(SEARCHED)).toLowerCase();
        List<String> options = page().visibleDropdownOptions();
        Assert.assertFalse(options.isEmpty(), "Searching '" + letters + "' left no option");
        for (String option : options) Assert.assertTrue(option.toLowerCase().contains(letters), "'" + option + "' does not contain '" + letters + "'");
    }

    @Then("the open Health dropdown should offer no options")
    public void theOpenHealthDropdownShouldOfferNoOptions() {
        // A closed dropdown also offers no options: prove it is still open before believing the empty list.
        Assert.assertTrue(page().isDropdownOpen(), "The dropdown closed, so its emptiness proves nothing");
        Assert.assertEquals(page().visibleDropdownOptions(), List.of(), "Searching '" + context.get(SEARCHED) + "' still offers options");
    }

    // ═══════════════════════════════════════════════════════
    //  RANGE
    // ═══════════════════════════════════════════════════════

    @Then("the numeric keypad should be shown")
    public void theNumericKeypadShouldBeShown() {
        Assert.assertTrue(page().isNumericKeypadShown(), "The keyboard on screen is not the numeric keypad");
    }

    @When("User closes the keypad")
    public void userClosesTheKeypad() {
        page().closeKeypad();
    }

    @Then("the numeric keypad should be hidden")
    public void theNumericKeypadShouldBeHidden() {
        Assert.assertTrue(page().waitForKeypadClosed(3), "The keypad is still on screen");
    }

    @Then("the Health range should be {word} for {int} decimals")
    public void theHealthRangeShouldBeForDecimals(String verdict, int decimals) {
        List<String> errors = page().rangeFieldErrors();
        String note = page().rangeNote();
        if (verdict.equals("accepted")) {
            Assert.assertFalse(errors.isEmpty(), "No range field is on the form");
            for (String error : errors) Assert.assertTrue(error.endsWith("="), "A range field shows an error: " + errors);
            Assert.assertEquals(note, "", "The range note is shown for an accepted range");
        } else if (verdict.equals("rejected")) {
            Assert.assertFalse(errors.isEmpty(), "No range field is on the form");
            for (String error : errors) Assert.assertTrue(error.endsWith("=" + HealthParameterCreatePage.INVALID_RANGE), "Not every range field is marked invalid: " + errors);
            Assert.assertEquals(note, "Safe range must be a valid number (8 digits, " + decimals
                    + " decimal) and the values should be within the critical range.", "Range note");
        } else {
            Assert.fail("Unknown verdict " + verdict);
        }
    }

    @And("Reserved Range should read {string} and {string}")
    public void reservedRangeShouldReadAnd(String lower, String upper) {
        Assert.assertEquals(page().reservedRange(), List.of("Reserved Range :", lower, upper), "Reserved Range");
    }

    @Then("Reserved Range should read {string} and {string} followed by the chosen UOM")
    public void reservedRangeShouldReadAndFollowedByTheChosenUom(String lower, String upper) {
        String uom = (String) context.get(UOM_CHOSEN);
        Assert.assertNotNull(uom, "No UOM was chosen");
        Assert.assertEquals(page().reservedRange(), List.of("Reserved Range :", lower + " " + uom, upper + " " + uom), "Reserved Range");
    }

    @And("Reserved Range should read {string} followed by the chosen UOM")
    public void reservedRangeShouldReadFollowedByTheChosenUom(String range) {
        String uom = (String) context.get(UOM_CHOSEN);
        Assert.assertNotNull(uom, "No UOM was chosen");
        Assert.assertEquals(page().reservedRange(), List.of("Reserved Range : " + range + " " + uom), "Reserved Range");
    }

    @And("Reserved Range should read {string}")
    public void reservedRangeShouldRead(String range) {
        Assert.assertEquals(page().reservedRange(), List.of("Reserved Range : " + range), "Reserved Range");
    }

    // ═══════════════════════════════════════════════════════
    //  HEALTH TIMEOUT AND SELECT DURATION
    // ═══════════════════════════════════════════════════════

    @When("User switches the Health Timeout on")
    public void userSwitchesTheHealthTimeoutOn() {
        page().setTimeout(true);
    }

    @When("User switches the Health Timeout off")
    public void userSwitchesTheHealthTimeoutOff() {
        page().setTimeout(false);
    }

    @Then("Select Duration popup should be displayed")
    public void selectDurationPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isDurationOpen(6), "Select Duration is not open");
    }

    @Then("Select Duration popup should be closed")
    public void selectDurationPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForDurationClosed(6), "Select Duration is still open");
    }

    @And("Select Duration should read {string}")
    public void selectDurationShouldRead(String time) {
        Assert.assertEquals(page().durationTitle(), time, "Select Duration title");
    }

    @And("Select Duration wheels should read {string}, {string} and {string}")
    public void selectDurationWheelsShouldReadAnd(String hour, String min, String sec) {
        Assert.assertEquals(List.of(page().wheel("hour"), page().wheel("min"), page().wheel("sec")), List.of(hour, min, sec), "Select Duration wheels");
    }

    @When("User saves Select Duration")
    public void userSavesSelectDuration() {
        page().saveDuration();
    }

    @When("User closes Select Duration with its X")
    public void userClosesSelectDurationWithItsX() {
        page().closeDuration();
    }

    // ═══════════════════════════════════════════════════════
    //  DIGITAL STATUS
    // ═══════════════════════════════════════════════════════

    @When("User clicks Add status and values")
    public void userClicksAddStatusAndValues() {
        page().openStatusSheet();
    }

    @Then("Add Status and Values sheet should be displayed")
    public void addStatusAndValuesSheetShouldBeDisplayed() {
        Assert.assertTrue(page().isStatusSheetOpen(5), "Add Status and Values is not open");
    }

    @Then("Add Status and Values sheet should be closed")
    public void addStatusAndValuesSheetShouldBeClosed() {
        Assert.assertTrue(page().waitForStatusSheetClosed(5), "Add Status and Values is still open");
    }

    @And("Status field {string} should show the hint {string}")
    public void statusFieldShouldShowTheHint(String field, String hint) {
        Assert.assertEquals(page().statusHint(field), hint, field + " hint");
    }

    @And("Status field {string} should be empty")
    public void statusFieldShouldBeEmpty(String field) {
        Assert.assertEquals(page().statusText(field), "", field);
    }

    @And("Status field {string} should hold {string}")
    public void statusFieldShouldHold(String field, String value) {
        Assert.assertEquals(page().statusText(field), value, field);
    }

    @And("Status field {string} should show the error {string}")
    public void statusFieldShouldShowTheError(String field, String error) {
        Assert.assertEquals(page().statusHint(field), field + " *, " + error, field + " hint");
    }

    @And("Status Color should offer {string}")
    public void statusColorShouldOffer(String colors) {
        Assert.assertEquals(page().statusColors(), split(colors), "Status colours");
    }

    @And("the Status note {string} should be displayed")
    public void theStatusNoteShouldBeDisplayed(String note) {
        Assert.assertEquals(note, "Please select a color", "Unknown Status note");
        Assert.assertTrue(page().isColorNoteShown(), "'" + note + "' is not shown");
    }

    @Then("the Status note {string} should not be displayed")
    public void theStatusNoteShouldNotBeDisplayed(String note) {
        Assert.assertEquals(note, "Please select a color", "Unknown Status note");
        Assert.assertFalse(page().isColorNoteShown(), "'" + note + "' is still shown");
    }

    @When("User closes the Add Status and Values sheet")
    public void userClosesTheAddStatusAndValuesSheet() {
        page().closeStatusSheet();
    }

    @And("no status should be listed on the Health form")
    public void noStatusShouldBeListedOnTheHealthForm() {
        Assert.assertEquals(page().listedStatuses(), List.of(), "Statuses listed");
    }

    @When("User clears the Status field {string}")
    public void userClearsTheStatusField(String field) {
        page().typeStatus(field, "");
    }

    @When("User enters {string} in the Status field {string}")
    public void userEntersInTheStatusField(String value, String field) {
        page().typeStatus(field, value);
    }

    @When("User taps the Status field {string}")
    public void userTapsTheStatusField(String field) {
        page().tapStatusField(field);
    }

    @When("User picks the Status Color {string}")
    public void userPicksTheStatusColor(String color) {
        page().pickColor(color);
    }

    @When("User clicks Add on the Add Status and Values sheet")
    public void userClicksAddOnTheAddStatusAndValuesSheet() {
        page().clickStatusAdd();
    }

    @And("Add Status and Values sheet button should read {string}")
    public void addStatusAndValuesSheetButtonShouldRead(String caption) {
        Assert.assertEquals(page().statusAddCaption(), caption, "Status sheet button");
    }

    @When("User notes how the Status Colors look")
    public void userNotesHowTheStatusColorsLook() {
        context.set(COLOR_LOOKS, page().colorLooks());
    }

    @SuppressWarnings("unchecked")
    private Map<String, Integer> notedLooks() {
        Object looks = context.get(COLOR_LOOKS);
        Assert.assertNotNull(looks, "The Status Colors were never noted");
        return (Map<String, Integer>) looks;
    }

    @Then("Status Color {string} should now look selected")
    public void statusColorShouldNowLookSelected(String color) {
        Assert.assertNotEquals(lookOf(page().colorLooks(), color), lookOf(notedLooks(), color), color + " looks the same as before it was picked");
    }

    @And("Status Color {string} should no longer look selected")
    public void statusColorShouldNoLongerLookSelected(String color) {
        Assert.assertNotEquals(lookOf(page().colorLooks(), color), lookOf(notedLooks(), color), color + " still looks selected after another colour was picked");
    }

    @And("Status Colors {string} should look unchanged")
    public void statusColorsShouldLookUnchanged(String colors) {
        Map<String, Integer> now = page().colorLooks();
        for (String color : split(colors)) Assert.assertEquals(lookOf(now, color), lookOf(notedLooks(), color), color + " changed although it was not touched");
    }

    /** A colour's look, failing when the colour is not offered: a missing colour read as null on both sides and "matched". */
    private static Integer lookOf(Map<String, Integer> looks, String color) {
        Integer look = looks.get(color);
        Assert.assertNotNull(look, "No Status Color '" + color + "' among " + looks.keySet());
        return look;
    }

    @Then("the Health form should list the statuses {string}")
    public void theHealthFormShouldListTheStatuses(String statuses) {
        Assert.assertEquals(page().listedStatuses(), split(statuses), "Statuses listed");
    }

    @When("User taps the listed status {string}")
    public void userTapsTheListedStatus(String status) {
        page().tapStatus(status);
    }

    @When("User clicks delete on the listed status {string}")
    public void userClicksDeleteOnTheListedStatus(String status) {
        page().deleteStatus(status);
    }

    @Then("the Health delete confirmation should read {string}")
    public void theHealthDeleteConfirmationShouldRead(String message) {
        Assert.assertTrue(page().isDeleteMessageShown(message), "The delete confirmation does not read '" + message + "'");
    }

    @When("User closes the Health delete confirmation")
    public void userClosesTheHealthDeleteConfirmation() {
        page().closeDeleteConfirmation();
    }

    @Then("the Health delete confirmation should be closed")
    public void theHealthDeleteConfirmationShouldBeClosed() {
        Assert.assertTrue(page().waitForDeleteConfirmationClosed(5), "The delete confirmation is still open");
    }

    @And("User confirms the Health delete")
    public void userConfirmsTheHealthDelete() {
        page().confirmDelete();
    }

    @Then("the Health form should refuse a single status")
    public void theHealthFormShouldRefuseASingleStatus() {
        if (!page().isBannerShown("Invalid", "Please add at least 2 health statuses and values.", 10)) {
            Assert.fail("No 'Please add at least 2 health statuses and values.' banner. On screen: " + page().labelsOnScreen());
        }
        page().dismissBanner("Invalid");
    }

    // ═══════════════════════════════════════════════════════
    //  MANUAL — REMINDER
    // ═══════════════════════════════════════════════════════

    @Then("Manual Health Reminder popup should be displayed")
    public void manualHealthReminderPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isReminderOpen(6), "Manual Health Reminder is not open");
    }

    @Then("Manual Health Reminder popup should be closed")
    public void manualHealthReminderPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForReminderClosed(6), "Manual Health Reminder is still open");
    }

    @And("Manual Health Reminder should offer the days {string}")
    public void manualHealthReminderShouldOfferTheDays(String days) {
        Assert.assertEquals(page().reminderDays(), split(days), "Reminder days");
    }

    @And("Manual Health Reminder should offer Add Time Slots")
    public void manualHealthReminderShouldOfferAddTimeSlots() {
        Assert.assertTrue(page().isAddSlotOffered(), "Add Time Slots + is missing");
    }

    @And("Manual Health Reminder should show {string} set to {string}")
    public void manualHealthReminderShouldShowSetTo(String label, String value) {
        Assert.assertTrue(page().isReminderLabelShown(label), "'" + label + "' is not shown");
        String shown = page().valueBeside(label);
        if (!shown.equals(value)) Assert.fail(label + " reads '" + shown + "', expected '" + value + "'. Numbers beside it (value@offset): " + page().numbersBeside(label));
    }

    @And("Manual Health Reminder should not show {string}")
    public void manualHealthReminderShouldNotShow(String label) {
        Assert.assertTrue(page().isReminderLabelAbsent(label), "'" + label + "' is shown");
    }

    @And("the Manual Health Reminder note {string} should be displayed")
    public void theManualHealthReminderNoteShouldBeDisplayed(String note) {
        Assert.assertTrue(page().isReminderLabelShown(note), "'" + note + "' is not shown");
    }

    @And("the reminder summary should end with {string}")
    public void theReminderSummaryShouldEndWith(String end) {
        String summary = page().reminderSummary();
        Assert.assertTrue(summary.endsWith(end), "Reminder summary: " + summary);
    }

    @Then("the reminder summary should name the days {string}")
    public void theReminderSummaryShouldNameTheDays(String days) {
        String summary = page().reminderSummary();
        int every = summary.indexOf("every ");
        Assert.assertTrue(every >= 0, "Reminder summary names no days: " + summary);
        String named = summary.substring(every + 6, summary.indexOf('.', every)).trim();
        Assert.assertEquals(named, days, "Days in the reminder summary: " + summary);
    }

    @And("the reminder summary should name the listed time slot")
    public void theReminderSummaryShouldNameTheListedTimeSlot() {
        List<String> slots = page().listedSlots();
        Assert.assertEquals(slots.size(), 1, "Slots listed: " + slots);
        Assert.assertTrue(page().reminderSummary().startsWith("Reminder notifications set for " + slots.get(0) + " every"),
                "Reminder summary: " + page().reminderSummary());
    }

    @When("User closes the Manual Health Reminder popup")
    public void userClosesTheManualHealthReminderPopup() {
        page().closeReminder();
    }

    @When("User submits the Manual Health Reminder")
    public void userSubmitsTheManualHealthReminder() {
        context.set(SUMMARY, page().reminderSummary());
        page().submitReminder();
    }

    @When("User clicks Add Time Slots")
    public void userClicksAddTimeSlots() {
        page().openSlotPopup();
    }

    @Then("Add Time Slot popup should be displayed")
    public void addTimeSlotPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isSlotPopupOpen(5), "Add Time Slot is not open");
    }

    @Then("Add Time Slot popup should be closed")
    public void addTimeSlotPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForSlotPopupClosed(5), "Add Time Slot is still open");
    }

    @And("Add Time Slot should offer an Hour and a Minute")
    public void addTimeSlotShouldOfferAnHourAndAMinute() {
        Assert.assertTrue(page().slotPopupOffersHourAndMinute(), "Add Time Slot does not offer Hour and Minute");
    }

    @When("User saves the time slot")
    public void userSavesTheTimeSlot() {
        int before = page().listedSlots().size();
        page().saveSlot();
        Assert.assertEquals(page().listedSlots().size(), before + 1, "Saving the slot did not list it");
    }

    @When("User saves the time slot without moving the wheels")
    public void userSavesTheTimeSlotWithoutMovingTheWheels() {
        page().saveRepeatedSlot();
    }

    @Then("the reminder should list one time slot")
    public void theReminderShouldListOneTimeSlot() {
        List<String> slots = page().listedSlots();
        Assert.assertEquals(slots.size(), 1, "Slots listed: " + slots);
        Assert.assertTrue(slots.get(0).matches("[0-9]{2}:00"), "Slot reads " + slots.get(0));
    }

    @Then("the reminder should list no time slot")
    public void theReminderShouldListNoTimeSlot() {
        Assert.assertEquals(page().listedSlots(), List.of(), "Slots listed");
    }

    @When("User removes the listed time slot")
    public void userRemovesTheListedTimeSlot() {
        List<String> slots = page().listedSlots();
        Assert.assertEquals(slots.size(), 1, "Slots listed: " + slots);
        page().removeSlot(slots.get(0));
    }

    @When("User selects the reminder days {string}")
    public void userSelectsTheReminderDays(String days) {
        for (String day : split(days)) {
            if (!page().summaryNamesDay(day)) page().tapDay(day);
            Assert.assertTrue(page().summaryNamesDay(day), day + " did not join the reminder: " + page().reminderSummary());
        }
    }

    @When("User deselects the reminder day {string}")
    public void userDeselectsTheReminderDay(String day) {
        Assert.assertTrue(page().summaryNamesDay(day), day + " is not selected: " + page().reminderSummary());
        page().tapDay(day);
    }

    @When("User taps the reminder day {string}")
    public void userTapsTheReminderDay(String day) {
        page().tapDay(day);
    }

    @When("User turns the reminder wheel {string} to its highest value")
    public void userTurnsTheReminderWheelToItsHighestValue(String wheel) {
        page().turnReminderWheelToEnd(wheel, true);
    }

    @When("User turns the reminder wheel {string} to its lowest value")
    public void userTurnsTheReminderWheelToItsLowestValue(String wheel) {
        page().turnReminderWheelToEnd(wheel, false);
    }

    @When("User switches Set Machine Stop Trigger on")
    public void userSwitchesSetMachineStopTriggerOn() {
        page().setReminderStop(true);
    }

    @When("User switches Set Machine Stop Trigger off")
    public void userSwitchesSetMachineStopTriggerOff() {
        page().setReminderStop(false);
    }

    @And("Health field {string} should hold the reminder summary")
    public void healthFieldShouldHoldTheReminderSummary(String field) {
        String summary = (String) context.get(SUMMARY);
        Assert.assertNotNull(summary, "The reminder was never submitted");
        Assert.assertEquals(page().fieldText(field).replace('\n', ' ').replaceAll("\\s+", " ").trim(), summary, field);
    }

    /**
     * With Set Machine Stop Trigger on, the popup's summary reports 0 minutes whatever the wheels hold
     * (app defect, docs/HEALTH_PARAMETER_MISSING_IDS.md item 10); the field it fills reports the real
     * minutes. So the field must equal the summary with the real minutes in place of the wrong ones.
     */
    @And("Health field {string} should hold the reminder summary with trigger and stop timeouts of {string} minutes")
    public void healthFieldShouldHoldTheReminderSummaryWithTriggerAndStopTimeoutsOfMinutes(String field, String minutes) {
        String summary = (String) context.get(SUMMARY);
        Assert.assertNotNull(summary, "The reminder was never submitted");
        Assert.assertTrue(summary.contains("Machine Timeout Enabled"), "Set Machine Stop Trigger was not on: " + summary);
        String expected = summary.replaceAll("Trigger timeout: \\d+ minutes, Stop timeout: \\d+ minutes",
                "Trigger timeout: " + minutes + " minutes, Stop timeout: " + minutes + " minutes");
        Assert.assertEquals(page().fieldText(field).replace('\n', ' ').replaceAll("\\s+", " ").trim(), expected, field);
    }

    @And("Health field {string} should name the days {string}")
    public void healthFieldShouldNameTheDays(String field, String days) {
        String text = page().fieldText(field).replace('\n', ' ').replaceAll("\\s+", " ").trim();
        int every = text.indexOf("every ");
        Assert.assertTrue(every >= 0, field + " names no days: " + text);
        Assert.assertEquals(text.substring(every + 6, text.indexOf('.', every)).trim(), days, field + ": " + text);
    }

    // ═══════════════════════════════════════════════════════
    //  MANUAL — SELECT USERS
    // ═══════════════════════════════════════════════════════

    @When("User clicks Add Users on the Health form")
    public void userClicksAddUsersOnTheHealthForm() {
        page().openUsers();
    }

    @Then("Select Users sheet should be displayed")
    public void selectUsersSheetShouldBeDisplayed() {
        Assert.assertTrue(page().isUsersOpen(5), "Select Users is not open");
    }

    @Then("Select Users sheet should be closed")
    public void selectUsersSheetShouldBeClosed() {
        Assert.assertTrue(page().waitForUsersClosed(5), "Select Users is still open");
    }

    @And("Select Users search should show the hint {string}")
    public void selectUsersSearchShouldShowTheHint(String hint) {
        Assert.assertEquals(page().usersSearchHint(), hint, "Select Users search hint");
    }

    @And("Select Users should offer Select All")
    public void selectUsersShouldOfferSelectAll() {
        Assert.assertTrue(page().isUsersSelectAllShown(), "Select All is missing");
    }

    @And("every listed user should be unticked")
    public void everyListedUserShouldBeUnticked() {
        List<Boolean> ticks = page().userTicks();
        Assert.assertFalse(ticks.isEmpty(), "Select Users lists nobody");
        Assert.assertFalse(ticks.contains(true), "A user is ticked already: " + ticks);
    }

    @When("User searches Select Users for {string}")
    public void userSearchesSelectUsersFor(String text) {
        if (context.get(USERS_BEFORE_SEARCH) == null) context.set(USERS_BEFORE_SEARCH, page().listedUsers());
        page().searchUsers(text);
    }

    @When("User searches Select Users for the first letters of the first listed user")
    public void userSearchesSelectUsersForTheFirstLettersOfTheFirstListedUser() {
        List<String> users = page().listedUsers();
        Assert.assertFalse(users.isEmpty(), "Select Users lists nobody to search for");
        if (context.get(USERS_BEFORE_SEARCH) == null) context.set(USERS_BEFORE_SEARCH, users);
        String letters = users.get(0).substring(0, Math.min(4, users.get(0).length()));
        context.set(SEARCHED, letters);
        page().searchUsers(letters);
    }

    @Then("Select Users should list only users containing the searched letters")
    public void selectUsersShouldListOnlyUsersContainingTheSearchedLetters() {
        String letters = ((String) context.get(SEARCHED)).toLowerCase();
        List<String> users = page().listedUsers();
        Assert.assertFalse(users.isEmpty(), "Searching '" + letters + "' listed nobody");
        for (String user : users) Assert.assertTrue(user.toLowerCase().contains(letters), "'" + user + "' does not contain '" + letters + "'");
    }

    @Then("Select Users title should read {string}")
    public void selectUsersTitleShouldRead(String title) {
        Assert.assertEquals(page().usersTitle(), title, "Select Users title");
    }

    @When("User taps Submit on Select Users with no user ticked")
    public void userTapsSubmitOnSelectUsersWithNoUserTicked() {
        Assert.assertFalse(page().userTicks().contains(true), "A user is ticked: " + page().userTicks());
        page().tapUsersSubmit();
    }

    @Then("Select Users sheet should still be displayed")
    public void selectUsersSheetShouldStillBeDisplayed() {
        Assert.assertFalse(page().waitForUsersClosed(2), "Select Users closed");
    }

    @SuppressWarnings("unchecked")
    @Then("Select Users should list the users it listed before the search")
    public void selectUsersShouldListTheUsersItListedBeforeTheSearch() {
        List<String> before = (List<String>) context.get(USERS_BEFORE_SEARCH);
        Assert.assertNotNull(before, "Select Users was never searched in this scenario");
        Assert.assertEquals(page().listedUsers(), before, "Users listed once the search was cleared");
    }

    @Then("the ticked user should be ticked on Select Users")
    public void theTickedUserShouldBeTickedOnSelectUsers() {
        String user = (String) context.get(TICKED_USER);
        Assert.assertNotNull(user, "No user was ticked in this scenario");
        Assert.assertTrue(page().isUserTicked(user), user + " is not ticked");
    }

    @Then("Select Users should list no user")
    public void selectUsersShouldListNoUser() {
        Assert.assertEquals(page().listedUsers(), List.of(), "Users listed");
        Assert.assertEquals(page().usersTitle(), "Select Users No results found", "Select Users title");
    }

    @When("User clears the Select Users search")
    public void userClearsTheSelectUsersSearch() {
        page().searchUsers("");
        Assert.assertFalse(page().listedUsers().isEmpty(), "Clearing the search listed nobody");
    }

    @When("User ticks the first listed user")
    public void userTicksTheFirstListedUser() {
        context.set(TICKED_USER, page().tickFirstUser());
    }

    @When("User clicks Select All on Select Users")
    public void userClicksSelectAllOnSelectUsers() {
        context.set(LISTED_USERS, page().listedUsers());
        page().clickUsersSelectAll();
    }

    @Then("every listed user should be ticked")
    public void everyListedUserShouldBeTicked() {
        List<Boolean> ticks = page().userTicks();
        Assert.assertFalse(ticks.isEmpty(), "Select Users lists nobody");
        Assert.assertFalse(ticks.contains(false), "Not every user is ticked: " + ticks);
    }

    @SuppressWarnings("unchecked")
    @And("Select Users title should count every listed user as selected")
    public void selectUsersTitleShouldCountEveryListedUserAsSelected() {
        List<String> users = (List<String>) context.get(LISTED_USERS);
        Assert.assertTrue(users.size() >= 2, "Select All needs at least two users to mean anything; listed " + users);
        Assert.assertEquals(page().usersTitle(), "Select Users " + users.size() + " selected", "Select Users title");
    }

    @When("User submits Select Users")
    public void userSubmitsSelectUsers() {
        page().submitUsers();
    }

    @When("User dismisses Select Users")
    public void userDismissesSelectUsers() {
        page().dismissUsers();
    }

    @And("the Health form should list the ticked user under Add Users")
    public void theHealthFormShouldListTheTickedUserUnderAddUsers() {
        String user = (String) context.get(TICKED_USER);
        List<String> cards = page().listedUserCards();
        Assert.assertEquals(cards.size(), 1, "User cards: " + cards);
        Assert.assertTrue(cards.get(0).contains(" / " + user + " / "), "The card '" + cards.get(0) + "' is not " + user);
    }

    @SuppressWarnings("unchecked")
    @Then("the Health form should list every user that was listed")
    public void theHealthFormShouldListEveryUserThatWasListed() {
        List<String> users = (List<String>) context.get(LISTED_USERS);
        List<String> cards = page().listedUserCards();
        Assert.assertEquals(cards.size(), users.size(), "User cards " + cards + " vs listed users " + users);
        List<String> missing = new ArrayList<>();
        for (String user : users) if (cards.stream().noneMatch(c -> c.contains(" / " + user + " / "))) missing.add(user);
        Assert.assertTrue(missing.isEmpty(), "No card for " + missing + " among " + cards);
    }

    @When("User removes the ticked user from Add Users")
    public void userRemovesTheTickedUserFromAddUsers() {
        page().removeUser((String) context.get(TICKED_USER));
    }

    @Then("no user should be listed under Add Users")
    public void noUserShouldBeListedUnderAddUsers() {
        Assert.assertEquals(page().listedUserCards(), List.of(), "User cards");
    }

    @Then("Select Users should offer the ticked user again")
    public void selectUsersShouldOfferTheTickedUserAgain() {
        Assert.assertTrue(page().isUsersOpen(5), "Select Users is not open");
        Assert.assertTrue(page().listedUsers().contains((String) context.get(TICKED_USER)),
                "The removed user is not offered again: " + page().listedUsers());
    }

    @Then("Select Users should no longer offer the ticked user")
    public void selectUsersShouldNoLongerOfferTheTickedUser() {
        Assert.assertTrue(page().isUsersOpen(5), "Select Users is not open");
        Assert.assertFalse(page().listedUsers().contains((String) context.get(TICKED_USER)), "The added user is offered again: " + page().listedUsers());
    }

    // ═══════════════════════════════════════════════════════
    //  UPLOADS
    // ═══════════════════════════════════════════════════════

    @And("Upload PDF should be marked mandatory with no file attached")
    public void uploadPdfShouldBeMarkedMandatoryWithNoFileAttached() {
        Assert.assertTrue(page().isUploadPdfMandatory(), "Upload PDF is not marked mandatory");
        Assert.assertEquals(page().uploadedPdfs(), List.of(), "PDFs attached");
    }

    @And("Upload Image should be marked mandatory and read {string}")
    public void uploadImageShouldBeMarkedMandatoryAndRead(String counter) {
        Assert.assertTrue(page().isUploadImageMandatory(), "Upload Image is not marked mandatory");
        Assert.assertEquals(page().imageCounter(), counter, "Image counter");
    }

    @Then("the file picker should be displayed")
    public void theFilePickerShouldBeDisplayed() {
        Assert.assertTrue(page().didFilePickerOpen(8), "The file picker did not open");
    }

    @When("User picks {string} in the file picker")
    public void userPicksInTheFilePicker(String file) {
        page().pickInPicker(file);
    }

    @When("User chooses {string} on the image source sheet")
    public void userChoosesOnTheImageSourceSheet(String option) {
        page().chooseImageSource(option);
    }

    @Then("the image editor should be displayed")
    public void theImageEditorShouldBeDisplayed() {
        Assert.assertTrue(page().isImageEditorShown(12), "The image editor did not open");
    }

    @When("User confirms the image editor")
    public void userConfirmsTheImageEditor() {
        page().confirmImageEditor();
    }

    @When("User leaves the image editor with its back arrow")
    public void userLeavesTheImageEditorWithItsBackArrow() {
        page().leaveImageEditor();
    }

    @Then("the image editor should be closed")
    public void theImageEditorShouldBeClosed() {
        Assert.assertTrue(page().waitForEditorClosed(8), "The image editor is still open");
    }

    @Then("Upload Image should show one more image")
    public void uploadImageShouldShowOneMoreImage() {
        int before = (Integer) context.get(IMAGES_BEFORE);
        Assert.assertEquals(page().waitForImageTiles(before + 1, 8), before + 1, "Image tiles after the upload");
        Assert.assertEquals(page().imageCounter(), "(" + (before + 1) + "/2 Uploaded)", "Image counter");
    }

    @Then("the camera should be displayed")
    public void theCameraShouldBeDisplayed() {
        Assert.assertTrue(page().isCameraShown(20), "Take a Photo opened no camera");
    }

    @When("User presses the camera shutter")
    public void userPressesTheCameraShutter() {
        page().pressShutter();
    }

    @Then("the camera should offer Done for the picture")
    public void theCameraShouldOfferDoneForThePicture() {
        Assert.assertTrue(page().isCameraDoneShown(5), "The camera offers no Done for the picture");
    }

    @And("User accepts the camera picture")
    public void userAcceptsTheCameraPicture() {
        page().acceptCameraPicture();
    }

    @When("User turns the {string} wheel of Select Duration to {int}")
    public void userTurnsTheWheelOfSelectDurationTo(String unit, int value) {
        page().setWheel(unit, value);
    }

    @Then("Upload PDF should list exactly {string}")
    public void uploadPdfShouldListExactly(String files) {
        // Exactly these files, each once - in any order: Edit lists a PDF added now above the one already saved.
        List<String> listed = new ArrayList<>(page().uploadedPdfs());
        List<String> expected = new ArrayList<>(split(files));
        listed.sort(null);
        expected.sort(null);
        Assert.assertEquals(listed, expected, "Upload PDF lists " + page().uploadedPdfs());
    }

    @When("User taps Upload PDF")
    public void userTapsUploadPdf() {
        page().revealUploadPdf();
        page().tapUploadPdf();
    }

    @And("the file picker should not have opened")
    public void theFilePickerShouldNotHaveOpened() {
        Assert.assertFalse(page().didFilePickerOpen(2), "The file picker opened past the 2-PDF limit");
    }

    @When("User removes the uploaded PDF {string}")
    public void userRemovesTheUploadedPdf(String file) {
        page().removePdf(file);
    }

    @When("User taps Add Image")
    public void userTapsAddImage() {
        context.set(IMAGES_BEFORE, page().imageTileCount());
        page().tapAddImage();
    }

    @Then("the image source sheet should offer {string} and {string}")
    public void theImageSourceSheetShouldOfferAnd(String photo, String gallery) {
        Assert.assertEquals(photo, "Take a Photo", "Unexpected first option");
        Assert.assertEquals(gallery, "Choose from Gallery", "Unexpected second option");
        Assert.assertTrue(page().imageSheetOffersBoth(), "The image source sheet does not offer both options");
    }

    @When("User dismisses the image source sheet")
    public void userDismissesTheImageSourceSheet() {
        page().dismissImageSheet();
    }

    @Then("the image source sheet should be closed")
    public void theImageSourceSheetShouldBeClosed() {
        Assert.assertTrue(page().waitForImageSheetClosed(5), "The image source sheet is still open");
    }

    @Then("Upload Image should read {string}")
    public void uploadImageShouldRead(String counter) {
        Assert.assertEquals(page().imageCounter(), counter, "Image counter");
    }

    @And("Add Image should no longer be offered")
    public void addImageShouldNoLongerBeOffered() {
        Assert.assertFalse(page().isAddImageOffered(), "Add Image is still offered at 2/2");
    }

    @And("Add Image should be offered")
    public void addImageShouldBeOffered() {
        Assert.assertTrue(page().isAddImageOffered(), "Add Image is not offered");
    }

    @When("User removes the first uploaded image")
    public void userRemovesTheFirstUploadedImage() {
        page().removeFirstImage();
    }

    @When("User removes every uploaded PDF")
    public void userRemovesEveryUploadedPdf() {
        List<String> pdfs = page().uploadedPdfs();
        Assert.assertFalse(pdfs.isEmpty(), "There is no uploaded PDF to remove");
        for (String pdf : pdfs) page().removePdf(pdf);
    }

    @When("User removes every uploaded image")
    public void userRemovesEveryUploadedImage() {
        int images = page().imageTileCount();
        Assert.assertTrue(images > 0, "There is no uploaded image to remove");
        for (int i = 0; i < images; i++) page().removeFirstImage();
    }

    // ═══════════════════════════════════════════════════════
    //  BANNERS AND EXIT CONFIRMATION
    // ═══════════════════════════════════════════════════════

    @Then("the Health banner {string} should read {string}")
    public void theHealthBannerShouldRead(String title, String message) {
        if (!page().isBannerShown(title, message, 10)) Assert.fail("No banner '" + title + " / " + message + "'. On screen: " + page().labelsOnScreen());
        page().dismissBanner(title);
    }

    @Then("the Health banner {string} should be displayed")
    public void theHealthBannerShouldBeDisplayed(String title) {
        if (!page().isBannerShown(title, null, 10)) Assert.fail("No banner '" + title + "'. On screen: " + page().labelsOnScreen());
        page().dismissBanner(title);
    }

    @Then("the Health exit alert should be displayed")
    public void theHealthExitAlertShouldBeDisplayed() {
        Assert.assertTrue(page().isExitAlertDisplayed(6), "The Confirmation Alert did not appear");
    }

    @And("the Health exit alert should read {string}")
    public void theHealthExitAlertShouldRead(String message) {
        Assert.assertTrue(page().isExitAlertMessageShown(), "The Confirmation Alert does not read '" + message + "'");
    }

    @When("User confirms the Health exit alert")
    public void userConfirmsTheHealthExitAlert() {
        Assert.assertTrue(page().isExitAlertDisplayed(6), "The Confirmation Alert did not appear");
        page().confirmExit();
    }

    @When("User closes the Health exit alert")
    public void userClosesTheHealthExitAlert() {
        page().closeExitAlert();
    }

    @Then("the Health exit alert should be closed")
    public void theHealthExitAlertShouldBeClosed() {
        Assert.assertTrue(page().waitForExitAlertClosed(5), "The Confirmation Alert is still open");
    }

    @Then("the Health exit alert should not be displayed")
    public void theHealthExitAlertShouldNotBeDisplayed() {
        Assert.assertFalse(page().isExitAlertDisplayed(3), "The Confirmation Alert appeared");
    }

    // ═══════════════════════════════════════════════════════
    //  CREATED RECORD
    // ═══════════════════════════════════════════════════════

    @Then("the Health record should be created")
    public void theHealthRecordShouldBeCreated() {
        if (!page().waitForCreated(30)) Assert.fail("No 'Record created successfully' banner. On screen: " + page().labelsOnScreen());
        page().dismissBanner("Success");
        Assert.assertTrue(page().isOnHealthListOf(machine(), 15), "Saving did not return to the Health Parameters list");
    }

    // ═══════════════════════════════════════════════════════
    //  READ-BACK OF A SAVED RECORD
    // ═══════════════════════════════════════════════════════

    @When("User notes every value on the Health form")
    public void userNotesEveryValueOnTheHealthForm() {
        context.set(NOTED_FORM, page().readForm());
    }

    static SavedHealth notedForm(ScenarioContext context) {
        Object noted = context.get(NOTED_FORM);
        Assert.assertNotNull(noted, "The Health form was never noted in this scenario");
        return (SavedHealth) noted;
    }

    @And("the Health record should be listed with the noted Data Source, Parameter Name and UOM")
    public void theHealthRecordShouldBeListedWithTheNotedDataSourceParameterNameAndUom() {
        SavedHealth noted = notedForm(context).expectedAfterSave();
        HealthRow row = page().findRow(noted.name());
        Assert.assertNotNull(row, "'" + noted.name() + "' is not listed: " + page().renderedRows());
        Assert.assertTrue(row.id().matches("#HPA[0-9]+"), "Row id: " + row);
        Assert.assertEquals(row.dataSource(), noted.source(), "Row Data Source: " + row);
        Assert.assertEquals(row.parameter(), noted.parameter(), "Row Parameter Name: " + row);
        Assert.assertTrue(row.uom().equals(noted.uom()) || row.uom().endsWith("(" + noted.uom() + ")"),
                "Row UOM '" + row.uom() + "' vs noted '" + noted.uom() + "'");
    }

    @When("User taps the new Health record")
    public void userTapsTheNewHealthRecord() {
        page().openView(typedName().trim());
    }

    @Then("View Health should hold every value noted before saving")
    public void viewHealthShouldHoldEveryValueNotedBeforeSaving() {
        SavedHealth expected = notedForm(context).expectedAfterSave();
        List<String> wrong = HealthParameterUpdateSteps.differences(page(), expected, true);
        Assert.assertTrue(wrong.isEmpty(), "The saved " + expected.source() + " record differs from the form that was submitted: " + wrong);
    }

    @When("User types a unique Health Name of {int} characters")
    public void userTypesAUniqueHealthNameOfCharacters(int length) {
        StringBuilder name = new StringBuilder(DataGenerator.randomHealthName());
        Assert.assertTrue(name.length() <= length, "The unique part alone is longer than " + length + ": " + name);
        while (name.length() < length) name.append((char) ('a' + name.length() % 26));
        page().typeRaw("Health Name", name.toString());
        context.set(TYPED_NAME, name.substring(0, Math.min(length, 50)));
    }

    @When("User picks the first Parameter Name the search offers")
    public void userPicksTheFirstParameterNameTheSearchOffers() {
        String parameter = page().chooseFirstVisibleOption();
        context.set(PARAMETER, parameter);
        context.set(CURRENT_UOMS, page().optionsOf("UOM"));
    }

    // ═══════════════════════════════════════════════════════
    //  PRIVATE HELPERS
    // ═══════════════════════════════════════════════════════

    private String machine() {
        String name = GlobalEntityStore.getLatestName(MACHINE_SLOT);
        Assert.assertNotNull(name, "No Health test machine has been set up in this run");
        return name;
    }

    private String typedName() {
        Object name = context.get(TYPED_NAME);
        Assert.assertNotNull(name, "No Health Name was entered in this scenario");
        return (String) name;
    }

    static List<String> split(String list) {
        List<String> out = new ArrayList<>();
        for (String part : list.split(",")) if (!part.isBlank()) out.add(part.trim());
        return out;
    }
}
