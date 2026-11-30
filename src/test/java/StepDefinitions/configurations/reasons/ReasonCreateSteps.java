package StepDefinitions.configurations.reasons;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.reasons.ReasonCreatePage;
import pageObject.configurations.reasons.ReasonCreatePage.Created;
import pageObject.configurations.reasons.ReasonCreatePage.Dropdown;
import pageObject.configurations.reasons.ReasonCreatePage.ReasonRow;
import pageObject.configurations.reasons.ReasonLedger;
import utilities.ScenarioContext;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

public class ReasonCreateSteps {

    static final String SAVED        = "REASON_SAVED";
    static final String PENDING      = "REASON_PENDING";
    static final String NOTED        = "REASON_NOTED";
    static final String SHARED       = "REASON_SHARED";
    static final String ROW_CURRENT  = "REASON_ROW_CURRENT";
    static final String ROW_PREVIOUS = "REASON_ROW_PREVIOUS";
    static final String COUNT_NOTED  = "REASON_COUNT_NOTED";
    static final String SEARCH_TERM  = "REASON_SEARCH_TERM";
    static final String DELETED      = "REASON_DELETED";
    static final String DISCARDED    = "REASON_DISCARDED";
    static final String OFFERED_TYPES = "REASON_OFFERED_TYPES";

    static final String NAME    = "Reason Name";
    static final String TYPES   = "Reason Types";
    static final String GROUP   = "Reason Group";
    static final String TIMEOUT = "Timeout";
    static final String STOP    = "Stop Trigger";

    static final Map<String, String> SHARED_VALUES = new LinkedHashMap<>();


    static final String TYPES_DEFAULT = "Downtime";
    static final String GROUP_DEFAULT = "Mechanical";

    private static final String DROPDOWN = "(Reason Name|Reason Group)";

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private ReasonCreatePage page;

    @SuppressWarnings("unused")
    public ReasonCreateSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private ReasonCreatePage page() {
        if (page == null) page = new ReasonCreatePage(driver);
        return page;
    }

    // ═══════════════════════════════════════════════════════
    //  BACKGROUND + SETUP
    // ═══════════════════════════════════════════════════════

    @And("the Reasons an earlier scenario left behind are deleted")
    public void theReasonsAnEarlierScenarioLeftBehindAreDeleted() {
        String keep = SHARED_VALUES.get("id");
        for (String claimed : ReasonLedger.claims()) page().recordClaimedReasons(claimed);
        for (Map.Entry<String, String> left : ReasonLedger.entries().entrySet()) {
            if (left.getKey().equals(keep)) continue;
            page().deleteOwnReason(left.getKey(), left.getValue());
        }
        Assert.assertTrue(page().verifyReturnedToList(), "Not back on the Reasons list after deleting the Reasons left behind");
    }

    @And("User has already created a Reason")
    public void userHasAlreadyCreatedAReason() {
        if (SHARED_VALUES.isEmpty()) {
            Created created = page().createReason(List.of(TYPES_DEFAULT), GROUP_DEFAULT);
            SHARED_VALUES.put("id", created.id());
            SHARED_VALUES.put(NAME, created.name());
            SHARED_VALUES.put(TYPES, TYPES_DEFAULT);
            SHARED_VALUES.put(GROUP, GROUP_DEFAULT);
            SHARED_VALUES.put(TIMEOUT, "off");
            SHARED_VALUES.put(STOP, "");
        }
        Map<String, String> saved = new LinkedHashMap<>(SHARED_VALUES);
        saved.remove("id");
        context.set(SAVED, saved);
        context.set(SHARED, Boolean.TRUE);
    }

    // ═══════════════════════════════════════════════════════
    //  LIST SCREEN
    // ═══════════════════════════════════════════════════════

    @Then("Reasons list should be displayed")
    public void reasonsListShouldBeDisplayed() {
        Assert.assertTrue(page().isListScreenDisplayed(), "Reasons list not displayed");
    }

    @And("Reasons header should read \"Reasons\", a count and \"All Reasons In The Unit\"")
    public void reasonsHeaderShouldReadTitleCountAndSubtitle() {
        String header = page().headerText();
        Assert.assertNotNull(header, "The Reasons header is not on screen");
        Assert.assertTrue(header.matches("Reasons\n[0-9]+\nAll Reasons In The Unit"),
                "The Reasons header does not read 'Reasons / <count> / All Reasons In The Unit': " + header);
    }

    @And("the Reasons header count should not be below the number of rendered rows")
    public void theReasonsHeaderCountShouldNotBeBelowTheRenderedRows() {
        int rendered = renderedRowsRequired().size();
        Assert.assertTrue(page().headerCount() >= rendered,
                "The header counts " + page().headerCount() + " reasons but " + rendered + " rows are rendered");
    }

    @And("every rendered Reason row should show an id and the status {string}, or {string} for a Reason this run deleted")
    public void everyRenderedReasonRowShouldShowAnIdAndTheStatus(String status, String pendingStatus) {
        Map<String, String> queued = ReasonLedger.queuedDeletes();
        for (ReasonRow r : renderedRowsRequired()) {
            Assert.assertTrue(r.id().matches("#ALA[0-9]+"), "A Reason row shows no #ALA id: " + r);
            if (queued.containsKey(r.id())) {
                Assert.assertTrue(r.status().equals(pendingStatus) || r.status().equals(status), "Status of the Reason row " + r);
            } else {
                Assert.assertEquals(r.status(), status, "Status of the Reason row " + r);
            }
        }
    }

    @And("every rendered Reason row should show a Reason Group")
    public void everyRenderedReasonRowShouldShowAReasonGroup() {
        for (ReasonRow r : renderedRowsRequired()) {
            Assert.assertFalse(r.group().isEmpty(), "A Reason row shows no Reason Group: " + r);
        }
    }

    @And("every rendered Reason row should show at least one Reason Type")
    public void everyRenderedReasonRowShouldShowAtLeastOneReasonType() {
        for (ReasonRow r : renderedRowsRequired()) {
            Assert.assertFalse(r.types().isEmpty(), "A Reason row shows no Reason Type: " + r);
        }
    }

    @And("^(Search|Add|Sort|Filter) button should be visible in Reasons list$")
    public void buttonShouldBeVisibleInReasonsList(String which) {
        Assert.assertTrue(page().isListButtonVisible(which), which + " button not visible on the Reasons list");
    }

    @When("User clicks on {string} button in Reasons list screen")
    public void userClicksAddButtonInReasonsListScreen(String label) {
        page().clickAddButton();
        context.set(PENDING, emptyForm());
    }

    @When("User clicks on {string} button multiple times quickly in Reasons list screen")
    public void userClicksAddButtonMultipleTimesQuickly(String label) {
        page().clickAddButtonTwiceQuickly();
        context.set(PENDING, emptyForm());
    }

    @Then("exactly one Add New Reason popup should be open")
    public void exactlyOneAddNewReasonPopupShouldBeOpen() {
        Assert.assertEquals(page().addPopupCount(), 1, "Add New Reason popups open");
    }

    @Then("User should return to Reasons list screen")
    public void userShouldReturnToReasonsListScreen() {
        Assert.assertTrue(page().verifyReturnedToList(), "Not on the Reasons list screen");
    }

    @When("User notes the Reason count")
    public void userNotesTheReasonCount() {
        for (Map.Entry<String, String> pending : ReasonLedger.queuedDeletes().entrySet()) {
            Assert.assertTrue(page().waitForDeletionProcessed(pending.getValue(), pending.getKey(), 300),
                    "Reason " + pending.getKey() + " was still listed 5 minutes after its delete was queued");
            ReasonLedger.deleteProcessed(pending.getKey());
        }
        page().closeSearch();
        int count = page().settledCount();
        Assert.assertTrue(count >= 0, "The Reasons header shows no count");
        context.set(COUNT_NOTED, count);
    }

    @And("Reason count should increase by 1")
    public void reasonCountShouldIncreaseBy1() {
        int expected = notedCount() + 1;
        Assert.assertEquals(page().waitForHeaderCount(n -> n == expected, 15), expected, "The Reason count did not rise by exactly one");
    }

    @And("Reason count should be unchanged")
    public void reasonCountShouldBeUnchanged() {
        int expected = notedCount();
        Assert.assertEquals(page().waitForHeaderCount(n -> n == expected, 10), expected, "The Reason count changed");
    }

    // ═══════════════════════════════════════════════════════
    //  SEARCH RESULTS + ROW CONTENT
    // ═══════════════════════════════════════════════════════

    @And("User enters newly created Reason Name")
    public void userEntersNewlyCreatedReasonName() {
        String name = saved(context, NAME);
        page().enterSearchText(name);
        context.set(SEARCH_TERM, name);
    }

    @Then("system should display matching Reasons")
    public void systemShouldDisplayMatchingReasons() {
        String term = searchTerm().toLowerCase(Locale.ROOT);
        List<ReasonRow> rows = page().waitForRows(r -> !r.isEmpty()
                && r.stream().allMatch(s -> s.name().toLowerCase(Locale.ROOT).contains(term)), 15);
        Assert.assertFalse(rows.isEmpty(), "No Reasons were listed for the search '" + term + "'");
        for (ReasonRow r : rows) {
            Assert.assertTrue(r.name().toLowerCase(Locale.ROOT).contains(term), "Search '" + term + "' listed a Reason that does not match it: " + r);
        }
    }

    @And("User verifies Reason appears in list")
    public void userVerifiesReasonAppearsInList() {
        String name = saved(context, NAME);
        String knownId = currentRowId(context);
        java.util.function.Predicate<ReasonRow> ours = s -> name.equals(s.name()) && (knownId == null || knownId.equals(s.id()))
                && !s.status().equals(ReasonCreatePage.DELETE_PENDING);
        List<ReasonRow> rows = page().waitForRows(r -> r.stream().anyMatch(ours), 15);
        ReasonRow found = rows.stream().filter(ours).findFirst().orElse(null);
        Assert.assertNotNull(found, "Reason '" + name + "'" + (knownId == null ? "" : " " + knownId) + " is not in the list. Listed: " + rows);
        if (context.get(ROW_CURRENT) != null) context.set(ROW_PREVIOUS, context.get(ROW_CURRENT));
        context.set(ROW_CURRENT, found);
        if (!Boolean.TRUE.equals(context.get(SHARED))) ReasonLedger.record(found.id(), name);
    }

    @Then("no Reason should be listed")
    public void noReasonShouldBeListed() {
        Assert.assertTrue(page().isSearchOpen(), "The list search is not open, so an empty list proves nothing");
        List<ReasonRow> rows = page().waitForRows(List::isEmpty, 10);
        Assert.assertTrue(rows.isEmpty(), "Reasons are listed for '" + searchTerm() + "': " + rows);
    }

    @And("Reasons header should count {int}")
    public void reasonsHeaderShouldCount(int count) {
        Assert.assertEquals(page().waitForHeaderCount(n -> n == count, 8), count, "The Reasons header count");
    }

    @And("\"No results found\" should be shown in the Reasons list")
    public void noResultsFoundShouldBeShownInTheReasonsList() {
        Assert.assertTrue(page().isNoResultsShown(), "The Reasons list does not say 'No results found'");
    }

    @And("exactly {int} Reason should be listed with the saved name")
    public void exactlyReasonShouldBeListedWithTheSavedName(int count) {
        String name = saved(context, NAME);
        List<ReasonRow> rows = page().waitForRows(r -> r.stream().filter(s -> name.equals(s.name())).count() == count, 10);
        Assert.assertEquals(rows.stream().filter(s -> name.equals(s.name())).count(), (long) count, "Reasons named '" + name + "': " + rows);
    }

    @And("Reason row should show Status {string}")
    public void reasonRowShouldShowStatus(String status) {
        Assert.assertEquals(row(context, ROW_CURRENT, "current").status(), status, "Reason row Status");
    }

    @And("Reason row should show the saved Reason Types")
    public void reasonRowShouldShowTheSavedReasonTypes() {
        ReasonRow r = row(context, ROW_CURRENT, "current");
        Assert.assertEquals(ReasonCreatePage.typesText(r.types()), saved(context, TYPES), "Reason row Reason Types");
    }

    @And("Reason row should show the saved Reason Group")
    public void reasonRowShouldShowTheSavedReasonGroup() {
        Assert.assertEquals(row(context, ROW_CURRENT, "current").group(), saved(context, GROUP), "Reason row Reason Group");
    }

    @And("Reason row should keep the ID it had before")
    public void reasonRowShouldKeepTheIdItHadBefore() {
        Assert.assertEquals(row(context, ROW_CURRENT, "current").id(), row(context, ROW_PREVIOUS, "earlier").id(), "Reason row ID");
    }

    // ═══════════════════════════════════════════════════════
    //  POPUP — FIELDS
    // ═══════════════════════════════════════════════════════

    @And("^" + DROPDOWN + " field should show the hint \"([^\"]*)\"$")
    public void fieldShouldShowTheHint(String field, String hint) {
        Assert.assertEquals(page().dropdownHint(Dropdown.of(field)), hint, field + " hint");
    }

    @And("^" + DROPDOWN + " field should be empty$")
    public void fieldShouldBeEmpty(String field) {
        Assert.assertEquals(page().dropdownValue(Dropdown.of(field)), "", field + " should be empty");
    }

    @And("^" + DROPDOWN + " should be \"([^\"]*)\"$")
    public void dropdownShouldBe(String field, String value) {
        Assert.assertEquals(page().dropdownValue(Dropdown.of(field)), value, field);
    }

    /** The shared Reason carries whatever group the last passing update saved (SHARED_VALUES), not a fixed one: after
     *  "Update the Reason Group only" passes it is "Electrical" (re-check of 27 Nov). */
    @And("Reason Group should still be the saved Reason Group")
    public void reasonGroupShouldStillBeTheSavedReasonGroup() {
        Assert.assertEquals(page().dropdownValue(Dropdown.GROUP), saved(context, GROUP), "Reason Group after changing only the Reason Types");
    }

    @And("Reason Group field should read {string}")
    public void reasonGroupFieldShouldRead(String text) {
        Assert.assertEquals(page().dropdownLabel(Dropdown.GROUP).replace("\n", " / "), "Reason Group * / " + text, "Reason Group field");
    }

    @And("^" + DROPDOWN + " dropdown should be disabled$")
    public void dropdownShouldBeDisabled(String field) {
        Assert.assertFalse(page().isDropdownClickable(Dropdown.of(field)), field + " can still be opened");
    }

    @And("^" + DROPDOWN + " dropdown should be enabled$")
    public void dropdownShouldBeEnabled(String field) {
        Assert.assertTrue(page().waitForDropdownClickable(Dropdown.of(field), 10), field + " cannot be opened");
    }

    @Then("^" + DROPDOWN + " field should show the error \"([^\"]*)\"$")
    public void fieldShouldShowTheError(String field, String error) {
        String expected = error.replace("\n", " / ");
        Assert.assertEquals(page().waitForDropdownLabel(Dropdown.of(field), expected::equals, 8), expected, field + " after Submit");
    }

    @And("^" + DROPDOWN + " should be the chosen value$")
    public void dropdownShouldBeTheChosenValue(String field) {
        String chosen = pending(context).get(field);
        Assert.assertNotNull(chosen, "No " + field + " was chosen in this scenario");
        Assert.assertFalse(chosen.isEmpty(), "No " + field + " was chosen in this scenario");
        Assert.assertEquals(page().dropdownValue(Dropdown.of(field)), chosen, field);
    }

    @And("Reason popup should offer no Status control")
    public void reasonPopupShouldOfferNoStatusControl() {
        Assert.assertTrue(page().isAnyPopupOpen(), "No Reason popup is open");
        Assert.assertFalse(page().offersStatusControl(), "The Reason popup offers a Status control");
    }

    @And("Reason popup should offer the Add Image tile")
    public void reasonPopupShouldOfferTheAddImageTile() {
        Assert.assertTrue(page().isImageTileShown(), "The Reason popup has no Add Image tile");
    }

    @And("Reason popup button should read {string}")
    public void reasonPopupButtonShouldRead(String caption) {
        Assert.assertEquals(page().formButtonCaption(), caption, "Reason popup button");
    }

    @And("Close \"X\" button should be visible in Reason popup")
    public void closeButtonShouldBeVisibleInReasonPopup() {
        Assert.assertTrue(page().isCloseButtonVisible(), "The popup's Close X is not visible");
    }

    @And("Reason ID in the popup should match the Reason row")
    public void reasonIdInThePopupShouldMatchTheRow() {
        Assert.assertEquals(page().popupReasonId(), row(context, ROW_CURRENT, "current").id(), "Reason ID in the popup");
    }

    @And("^" + DROPDOWN + " field should show the saved " + DROPDOWN + "$")
    public void fieldShouldShowTheSaved(String field, String savedField) {
        Assert.assertEquals(field, savedField, "A step must compare a field with its own saved value");
        Assert.assertEquals(page().dropdownValue(Dropdown.of(field)), saved(context, field), field + " in the popup vs the saved record");
    }

    @And("the Timeout note should read {string}")
    public void theTimeoutNoteShouldRead(String note) {
        Assert.assertEquals(page().timeoutNote(), note, "The note under Timeout");
    }

    // ═══════════════════════════════════════════════════════
    //  DROPDOWNS
    // ═══════════════════════════════════════════════════════

    @When("^User opens the " + DROPDOWN + " dropdown$")
    public void userOpensTheDropdown(String field) {
        page().openDropdown(Dropdown.of(field));
    }

    @Then("^the " + DROPDOWN + " dropdown should offer \"([^\"]*)\"$")
    public void theDropdownShouldOffer(String field, String option) {
        Assert.assertTrue(page().isMenuOpen(), "The " + field + " dropdown is not open");
        Assert.assertTrue(page().isOptionOffered(option), "The " + field + " dropdown does not offer '" + option + "'. Shown: " + page().menuOptionsShown());
    }

    @And("^the " + DROPDOWN + " dropdown should not offer \"([^\"]*)\"$")
    public void theDropdownShouldNotOffer(String field, String option) {
        Assert.assertTrue(page().isMenuOpen(), "The " + field + " dropdown is not open");
        Assert.assertFalse(page().isOptionOffered(option), "The " + field + " dropdown offers '" + option + "'. Shown: " + page().menuOptionsShown());
    }

    @Then("^the " + DROPDOWN + " dropdown should offer a search field$")
    public void theDropdownShouldOfferASearchField(String field) {
        Assert.assertTrue(page().isMenuOpen(), "The " + field + " dropdown is not open");
        Assert.assertTrue(page().menuHasSearch(), "The " + field + " dropdown offers no Search field");
    }

    @When("User closes the dropdown without choosing")
    public void userClosesTheDropdownWithoutChoosing() {
        page().dismissMenu();
    }

    @Then("the dropdown should be closed")
    public void theDropdownShouldBeClosed() {
        Assert.assertFalse(page().isMenuOpenNow(), "The dropdown is still open");
    }

    @When("^User selects " + DROPDOWN + " \"([^\"]*)\"$")
    public void userSelects(String field, String option) {
        page().chooseOption(Dropdown.of(field), option);
        pending(context).put(field, option);
    }

    @When("User selects a free Reason Name")
    public void userSelectsAFreeReasonName() {
        page().openDropdown(Dropdown.NAME);
        String name = page().firstPlainFreeName();
        page().chooseOption(Dropdown.NAME, name);
        pending(context).put(NAME, name);
    }

    @When("User searches the Reason Name dropdown for the first four letters of a free name")
    public void userSearchesTheReasonNameDropdownForTheFirstFourLetters() {
        String name = page().firstPlainFreeName();
        String term = name.substring(0, 4);
        page().searchMenu(term);
        context.set(SEARCH_TERM, term);
        pending(context).put(NAME, name);
    }

    @Then("every Reason Name offered should contain the searched letters")
    public void everyReasonNameOfferedShouldContainTheSearchedLetters() {
        String term = searchTerm().toLowerCase(Locale.ROOT);
        List<String> offered = page().menuOptionsShown();
        Assert.assertFalse(offered.isEmpty(), "The Reason Name search for '" + term + "' offers nothing");
        for (String name : offered) {
            Assert.assertTrue(name.toLowerCase(Locale.ROOT).contains(term), "Searching '" + term + "' offered '" + name + "'. Offered: " + offered);
        }
    }

    @And("the Reason Name dropdown should offer the name the search was made from")
    public void theReasonNameDropdownShouldOfferTheNameTheSearchWasMadeFrom() {
        String name = pending(context).get(NAME);
        Assert.assertTrue(page().menuOptionsShown().contains(name), "The search did not offer '" + name + "'. Offered: " + page().menuOptionsShown());
    }

    @Then("the Reason Name dropdown should not offer the saved Reason Name")
    public void theReasonNameDropdownShouldNotOfferTheSavedReasonName() {
        String name = saved(context, NAME);
        Assert.assertFalse(page().isOptionOffered(name), "The Reason Name dropdown still offers '" + name + "', which a saved Reason uses");
    }

    @Then("the Reason Name dropdown should offer the deleted Reason Name again")
    public void theReasonNameDropdownShouldOfferTheDeletedReasonNameAgain() {
        String name = deletedName();
        Assert.assertTrue(page().isOptionOffered(name), "Deleting the Reason did not give '" + name + "' back to the dropdown");
    }

    @Then("the Reason Name dropdown should not offer the deleted Reason Name")
    public void theReasonNameDropdownShouldNotOfferTheDeletedReasonName() {
        String name = deletedName();
        Assert.assertFalse(page().isOptionOffered(name), "The Reason Name dropdown offers '" + name + "' while its delete is still queued");
    }

    @Then("the Reason Name dropdown should still offer the discarded Reason Name")
    public void theReasonNameDropdownShouldStillOfferTheDiscardedReasonName() {
        String name = discardedName();
        Assert.assertTrue(page().isOptionOffered(name), "Discarding the popup used up '" + name + "'");
    }

    // ═══════════════════════════════════════════════════════
    //  REASON TYPES ON THE FORM
    // ═══════════════════════════════════════════════════════

    @When("User selects Reason Types {string}")
    public void userSelectsReasonTypes(String types) {
        page().setReasonTypes(ReasonCreatePage.typesList(types));
        pending(context).put(TYPES, ReasonCreatePage.typesText(ReasonCreatePage.typesList(types)));
    }

    @When("User removes Reason Type {string}")
    public void userRemovesReasonType(String type) {
        page().removeReasonType(type);
        pending(context).put(TYPES, ReasonCreatePage.typesText(page().pickedReasonTypes()));
    }

    @Then("Reason Types should be {string}")
    public void reasonTypesShouldBe(String types) {
        Assert.assertEquals(ReasonCreatePage.typesText(page().pickedReasonTypes()),
                ReasonCreatePage.typesText(ReasonCreatePage.typesList(types)), "Picked Reason Types");
    }

    @And("no Reason Type should be picked")
    public void noReasonTypeShouldBePicked() {
        Assert.assertEquals(page().shownReasonTypes(), List.of(), "Picked Reason Types");
        Assert.assertEquals(page().reasonTypesCount(), 0, "The count beside Reason Types");
    }

    @And("the Reason Types count should read {int}")
    public void theReasonTypesCountShouldRead(int count) {
        Assert.assertEquals(page().reasonTypesCount(), count, "The count beside Reason Types");
    }

    @And("the note under Reason Types should read {string}")
    public void theNoteUnderReasonTypesShouldRead(String note) {
        Assert.assertEquals(page().reasonTypesNote(), note, "The note under Reason Types");
    }

    @And("Reason Types should show {int} types and a {string} button")
    public void reasonTypesShouldShowTypesAndAButton(int shown, String caption) {
        Assert.assertEquals(page().shownReasonTypes().size(), shown, "Reason Types shown before Show More: " + page().shownReasonTypes());
        Assert.assertEquals(page().showMoreCaption(), caption, "The button under Reason Types");
    }

    @When("User taps the Show More button under Reason Types")
    public void userTapsTheShowMoreButtonUnderReasonTypes() {
        page().tapShowMore();
    }

    @And("Reason Types should show every offered Reason Type")
    public void reasonTypesShouldShowEveryOfferedReasonType() {
        Assert.assertEquals(ReasonCreatePage.typesText(page().shownReasonTypes()), offeredTypes(), "Reason Types shown");
    }

    @And("Reason Types field should show the saved Reason Types")
    public void reasonTypesFieldShouldShowTheSavedReasonTypes() {
        Assert.assertEquals(ReasonCreatePage.typesText(page().pickedReasonTypes()), saved(context, TYPES), "Reason Types in the popup vs the saved record");
    }

    // ═══════════════════════════════════════════════════════
    //  SELECT REASON TYPES SHEET
    // ═══════════════════════════════════════════════════════

    @When("User opens the Select Reason Types sheet")
    public void userOpensTheSelectReasonTypesSheet() {
        page().openReasonTypesSheet();
    }

    @Then("the Select Reason Types sheet title should read {string}")
    public void theSelectReasonTypesSheetTitleShouldRead(String title) {
        Assert.assertEquals(page().reasonTypesSheetTitle(), title, "Select Reason Types title");
    }

    @And("the Select Reason Types sheet should offer a search field")
    public void theSelectReasonTypesSheetShouldOfferASearchField() {
        Assert.assertTrue(page().reasonTypesSheetHasSearch(), "Select Reason Types offers no search field");
    }

    @And("the Select Reason Types sheet should offer the Reason Type {string}")
    public void theSelectReasonTypesSheetShouldOfferTheReasonType(String type) {
        List<String> offered = page().reasonTypesOffered();
        Assert.assertTrue(offered.contains(type), "Select Reason Types does not offer '" + type + "'. Offered: " + offered);
        context.set(OFFERED_TYPES, ReasonCreatePage.typesText(offered));
    }

    @And("the Select Reason Types sheet should offer the {string} button")
    public void theSelectReasonTypesSheetShouldOfferTheButton(String caption) {
        Assert.assertEquals(page().selectAllCaption(), caption, "The Select All button");
    }

    @And("^(no|every) Reason Type should be ticked in the Select Reason Types sheet$")
    public void reasonTypesShouldBeTickedInTheSheet(String which) {
        boolean expected = which.equals("every");
        for (String type : page().reasonTypesOffered()) {
            Assert.assertEquals(page().isReasonTypeTicked(type), expected, "'" + type + "' ticked in Select Reason Types");
        }
    }

    @And("^Reason Type \"([^\"]*)\" should be (ticked|unticked) in the Select Reason Types sheet$")
    public void reasonTypeShouldBeTickedInTheSheet(String type, String state) {
        Assert.assertEquals(page().isReasonTypeTicked(type), state.equals("ticked"), "'" + type + "' ticked in Select Reason Types");
    }

    @And("^the Select Reason Types Submit should be (enabled|disabled)$")
    public void theSelectReasonTypesSubmitShouldBe(String state) {
        Assert.assertEquals(page().isReasonTypesSubmitEnabled(), state.equals("enabled"), "Submit enabled in Select Reason Types");
    }

    @When("User ticks Reason Type {string} in the Select Reason Types sheet")
    public void userTicksReasonTypeInTheSheet(String type) {
        page().tickReasonType(type);
    }

    @When("User taps {string} in the Select Reason Types sheet")
    public void userTapsInTheSheet(String caption) {
        context.set(OFFERED_TYPES, ReasonCreatePage.typesText(page().reasonTypesOffered()));
        page().tapSheetButton(caption);
    }

    @When("User submits the Select Reason Types sheet")
    public void userSubmitsTheSelectReasonTypesSheet() {
        String ticked = ReasonCreatePage.typesText(page().tickedReasonTypes());
        page().submitReasonTypesSheet();
        pending(context).put(TYPES, ticked);
    }

    @When("User closes the Select Reason Types sheet without submitting")
    public void userClosesTheSelectReasonTypesSheetWithoutSubmitting() {
        page().dismissReasonTypesSheet();
    }

    @Then("the Select Reason Types sheet should be closed")
    public void theSelectReasonTypesSheetShouldBeClosed() {
        Assert.assertTrue(page().waitForReasonTypesSheetClosed(5), "Select Reason Types is still open");
    }

    // ═══════════════════════════════════════════════════════
    //  TIMEOUT + SELECT DURATION
    // ═══════════════════════════════════════════════════════

    @When("^User turns Timeout (on|off)$")
    public void userTurnsTimeout(String state) {
        boolean on = state.equals("on");
        page().setTimeout(on);
        pending(context).put(TIMEOUT, state);
        if (!on) pending(context).put(STOP, "");
    }

    @Then("^Timeout should be (on|off)$")
    public void timeoutShouldBe(String state) {
        Assert.assertEquals(page().isTimeoutOn() ? "on" : "off", state, "Timeout");
    }

    @And("Stop Trigger field should be shown")
    public void stopTriggerFieldShouldBeShown() {
        Assert.assertTrue(page().isTimeoutOn(), "The Stop Trigger field is not on the popup");
    }

    @And("Stop Trigger field should not be shown")
    public void stopTriggerFieldShouldNotBeShown() {
        Assert.assertFalse(page().isTimeoutOn(), "The Stop Trigger field is on the popup");
    }

    @And("Stop Trigger field should show the hint {string}")
    public void stopTriggerFieldShouldShowTheHint(String hint) {
        Assert.assertEquals(page().stopTriggerHint(), hint, "Stop Trigger hint");
    }

    @And("Stop Trigger field should be empty")
    public void stopTriggerFieldShouldBeEmpty() {
        Assert.assertEquals(page().stopTrigger(), "", "Stop Trigger");
    }

    @And("Stop Trigger field should show {string}")
    public void stopTriggerFieldShouldShow(String shown) {
        Assert.assertEquals(page().stopTrigger(), shown, "Stop Trigger");
    }

    @Then("Stop Trigger field should show the error {string}")
    public void stopTriggerFieldShouldShowTheError(String error) {
        Assert.assertEquals(page().waitForStopTriggerHint(error::equals, 8), error, "Stop Trigger after Submit");
    }

    @And("Stop Trigger field should show the saved Stop Trigger")
    public void stopTriggerFieldShouldShowTheSavedStopTrigger() {
        Assert.assertEquals(page().stopTrigger(), saved(context, STOP), "Stop Trigger in the popup vs the saved record");
    }

    @And("Timeout should be the saved Timeout")
    public void timeoutShouldBeTheSavedTimeout() {
        Assert.assertEquals(page().isTimeoutOn() ? "on" : "off", saved(context, TIMEOUT), "Timeout in the popup vs the saved record");
    }

    @When("User taps the Stop Trigger field")
    public void userTapsTheStopTriggerField() {
        page().openDuration();
    }

    @Then("Select Duration should be displayed")
    public void selectDurationShouldBeDisplayed() {
        Assert.assertTrue(page().isDurationOpen(5), "Select Duration did not open");
    }

    @And("Select Duration should read {string}")
    public void selectDurationShouldRead(String total) {
        Assert.assertEquals(page().durationTitle(), total, "Select Duration total");
    }

    @And("^the (hour|min|sec) wheel should read \"([^\"]*)\"$")
    public void theWheelShouldRead(String unit, String shown) {
        Assert.assertEquals(page().wheel(unit), shown, "The " + unit + " wheel");
    }

    @When("User sets the duration wheels to {string}")
    public void userSetsTheDurationWheelsTo(String hhmmss) {
        page().setDuration(hhmmss);
    }

    @When("User saves the duration")
    public void userSavesTheDuration() {
        page().saveDuration();
    }

    @And("Select Duration should still be displayed")
    public void selectDurationShouldStillBeDisplayed() {
        Assert.assertTrue(page().isDurationOpen(2), "Select Duration closed although it refused the duration");
    }

    @When("User closes Select Duration with its X")
    public void userClosesSelectDurationWithItsX() {
        page().closeDuration();
    }

    @Then("Select Duration should be closed")
    public void selectDurationShouldBeClosed() {
        Assert.assertTrue(page().waitForDurationClosed(5), "Select Duration is still open");
    }

    @And("Stop Trigger field should show the duration {string} as {string}")
    public void stopTriggerFieldShouldShowTheDurationAs(String hhmmss, String shown) {
        Assert.assertTrue(page().waitForDurationClosed(5), "Select Duration is still open after Save");
        Assert.assertEquals(page().stopTrigger(), shown, "Stop Trigger after saving " + hhmmss);
        pending(context).put(STOP, shown);
    }

    // ═══════════════════════════════════════════════════════
    //  SUBMIT / CLOSE / BANNERS
    // ═══════════════════════════════════════════════════════

    @When("^User clicks (Submit|Save) button in Reason popup$")
    public void userClicksSubmitButtonInReasonPopup(String which) {
        claimSubmittedName(which);
        page().clickSubmitButton();
    }

    @When("^User clicks (Submit|Save) button multiple times in Reason popup$")
    public void userClicksSubmitButtonMultipleTimesInReasonPopup(String which) {
        claimSubmittedName(which);
        page().clickSubmitButtonMultipleTimes();
    }

    private void claimSubmittedName(String which) {
        String name = pending(context).get(NAME);
        if (which.equals("Submit") && name != null && !name.isEmpty()) ReasonLedger.claim(name);
    }

    @Then("Reason should be created successfully")
    public void reasonShouldBeCreatedSuccessfully() {
        Assert.assertTrue(page().waitForCreateSuccess(30), "Reason was not created — the Add popup is still open or the list never returned");
        Map<String, String> created = new LinkedHashMap<>(pending(context));
        created.putIfAbsent(TIMEOUT, "off");
        created.putIfAbsent(STOP, "");
        context.set(SAVED, created);
        context.set(SHARED, Boolean.FALSE);
        context.set(ROW_CURRENT, null);
        context.set(ROW_PREVIOUS, null);
    }

    @Then("the Reason banner should read {string}")
    public void theReasonBannerShouldRead(String message) {
        Assert.assertTrue(page().isBannerShown(message), "The banner '" + message + "' did not appear. With the last banner line"
                + " found, the screen read: " + page().lastBannerSnapshot());
    }

    @When("User clicks Close \"X\" button in Reason popup")
    public void userClicksCloseButtonInReasonPopup() {
        page().clickCloseButton();
    }

    @Then("Reason popup should be closed")
    public void reasonPopupShouldBeClosed() {
        boolean closed = page().waitForAllPopupsClosed(10);
        Assert.assertTrue(closed, page().isExitAlertPresentNow()
                ? "The Confirmation Alert appeared instead of the popup closing" : "A Reason popup is still open");
    }

    @And("Reason popup should still be displayed")
    public void reasonPopupShouldStillBeDisplayed() {
        Assert.assertTrue(page().isAnyPopupOpen(), "The Reason popup closed even though the save was refused");
    }

    // ═══════════════════════════════════════════════════════
    //  EXIT CONFIRMATION
    // ═══════════════════════════════════════════════════════

    @Then("exit Confirmation Alert should be displayed for Reason")
    public void exitConfirmationAlertShouldBeDisplayedForReason() {
        Assert.assertTrue(page().isExitAlertDisplayed(5), "The exit Confirmation Alert did not appear");
    }

    @And("the Reason Confirmation Alert should read {string}")
    public void theReasonConfirmationAlertShouldRead(String message) {
        Assert.assertTrue(page().isTextShown(message), "The Confirmation Alert does not read '" + message + "'");
    }

    @When("User clicks \"Yes, Exit\" on the Reason Confirmation Alert")
    public void userClicksYesExitOnTheReasonConfirmationAlert() {
        page().confirmExit();
        String name = pending(context).get(NAME);
        if (name != null && !name.isEmpty()) context.set(DISCARDED, name);
    }

    @When("User dismisses the Reason Confirmation Alert")
    public void userDismissesTheReasonConfirmationAlert() {
        page().dismissExitAlert();
    }

    @Then("the Reason Confirmation Alert should be closed")
    public void theReasonConfirmationAlertShouldBeClosed() {
        Assert.assertTrue(page().waitForExitAlertGone(5), "The Confirmation Alert is still open");
    }

    // ═══════════════════════════════════════════════════════
    //  OPENING, SWIPING AND DELETING A RECORD
    // ═══════════════════════════════════════════════════════

    @When("User clicks on the Reason record")
    public void userClicksOnTheReasonRecord() {
        page().clickRecord(saved(context, NAME), currentRowId(context));
    }

    @When("User swipes Reason record from right to left")
    public void userSwipesReasonRecordFromRightToLeft() {
        page().swipeRecord(saved(context, NAME), currentRowId(context));
    }

    @Then("Edit should be offered on the swiped Reason row")
    public void editShouldBeOfferedOnTheSwipedReasonRow() {
        Assert.assertTrue(page().isRowEditShown(), "The swiped Reason row offers no Edit");
    }

    @And("Delete should be offered on the swiped Reason row")
    public void deleteShouldBeOfferedOnTheSwipedReasonRow() {
        Assert.assertTrue(page().isRowDeleteShown(), "The swiped Reason row offers no Delete");
    }

    @When("User clicks Edit on the swiped Reason record")
    public void userClicksEditOnTheSwipedReasonRecord() {
        page().clickRowEdit();
        context.set(PENDING, new LinkedHashMap<>(savedMap()));
    }

    @When("User clicks Delete on the swiped Reason record")
    public void userClicksDeleteOnTheSwipedReasonRecord() {
        page().clickRowDelete();
    }

    @Then("Delete Confirmation should be displayed for Reason")
    public void deleteConfirmationShouldBeDisplayedForReason() {
        Assert.assertTrue(page().isDeleteConfirmationDisplayed(5), "The Delete Confirmation did not appear");
    }

    @And("the Reason Delete Confirmation should read {string}")
    public void theReasonDeleteConfirmationShouldRead(String message) {
        Assert.assertTrue(page().isTextShown(message), "The Delete Confirmation does not read '" + message + "'");
    }

    @When("User confirms the Reason delete")
    public void userConfirmsTheReasonDelete() {
        ReasonRow r = row(context, ROW_CURRENT, "current");
        Assert.assertTrue(ReasonLedger.owns(r.id()), "Refusing to delete " + r.id() + ": this suite did not create it");
        page().confirmDelete();
        context.set(DELETED, r);
    }

    @Then("Review Deletion should be displayed for the Reason")
    public void reviewDeletionShouldBeDisplayedForTheReason() {
        ReasonRow r = deletedRow();
        Assert.assertTrue(page().isReviewDeletionDisplayed(5), "Review Deletion did not appear");
        Assert.assertTrue(page().isTextShown(r.id()), "Review Deletion does not name " + r.id());
        Assert.assertTrue(page().isTextShown(r.name()), "Review Deletion does not name '" + r.name() + "'");
    }

    @And("the Review Deletion should say the Reason can be deleted with no replacement")
    public void theReviewDeletionShouldSayTheReasonCanBeDeletedWithNoReplacement() {
        String expected = deletedName() + " can be deleted — no replacement is required.";
        String note = page().reviewDeletionNote();
        // a Reason machines subscribe to gets the impact sentence after it (e2e run 2, 27 Nov: a Reason this scenario had
        // just created showed "1 machine(s) subscribe ...") - still deletable with no replacement
        String withImpact = java.util.regex.Pattern.quote(expected)
                + " \\d+ machine\\(s\\) subscribe to this reason and will be unsubscribed when it is deleted\\.";
        if (!note.equals(expected) && note.matches(withImpact)) {
            System.out.println("[Reasons] Review Deletion also names machine subscriptions: \"" + note + "\"");
            return;
        }
        Assert.assertEquals(note, expected, "The Review Deletion note");
    }

    @When("User confirms the Review Deletion")
    public void userConfirmsTheReviewDeletion() {
        page().confirmReviewDeletion();
        ReasonLedger.deleteQueued(deletedRow().id(), deletedRow().name());
    }

    @And("the deleted Reason should be listed as {string}")
    public void theDeletedReasonShouldBeListedAs(String status) {
        ReasonRow deleted = deletedRow();
        List<ReasonRow> rows = page().waitForRows(r -> r.stream().anyMatch(s -> deleted.id().equals(s.id()) && status.equals(s.status())), 15);
        ReasonRow shown = rows.stream().filter(s -> deleted.id().equals(s.id()) && status.equals(s.status())).findFirst()
                .orElse(rows.stream().filter(s -> deleted.id().equals(s.id())).findFirst().orElse(null));
        Assert.assertNotNull(shown, "Reason " + deleted.id() + " left the list at once; it should wait as '" + status + "'. Listed: " + rows);
        Assert.assertEquals(shown.status(), status, "Status of the deleted Reason " + deleted.id());
    }

    // A Reason nothing depends on is deleted at once (1.0.22 stage); only one with machines subscribed waits as Delete Pending.
    @And("the deleted Reason should no longer be listed")
    public void theDeletedReasonShouldNoLongerBeListed() {
        ReasonRow deleted = deletedRow();
        Assert.assertTrue(page().isSearchOpen(), "The list search is not open, so a missing row proves nothing");
        List<ReasonRow> rows = page().waitForRows(r -> r.isEmpty() ? page().isNoResultsShown() : r.stream().noneMatch(s -> deleted.id().equals(s.id())), 10);
        Assert.assertTrue(rows.stream().noneMatch(s -> deleted.id().equals(s.id())),
                "Reason " + deleted.id() + " is still listed 10 s after a delete that needed no replacement: " + rows);
        Assert.assertTrue(!rows.isEmpty() || page().isNoResultsShown(), "The Reasons list neither lists rows nor says 'No results found'");
        ReasonLedger.deleteProcessed(deleted.id());
    }

    @When("User clicks on the deleted Reason record")
    public void userClicksOnTheDeletedReasonRecord() {
        ReasonRow deleted = deletedRow();
        page().tapPendingRow(deleted.name(), deleted.id());
    }

    @And("no Reason popup should open")
    public void noReasonPopupShouldOpen() {
        Assert.assertFalse(page().waitForAnyPopup(3), "A Reason popup opened");
    }

    @When("User swipes the deleted Reason record from right to left")
    public void userSwipesTheDeletedReasonRecordFromRightToLeft() {
        ReasonRow deleted = deletedRow();
        page().swipePendingRow(deleted.name(), deleted.id());
    }

    @Then("neither Edit nor Delete should be offered on the deleted Reason row")
    public void neitherEditNorDeleteShouldBeOfferedOnTheDeletedReasonRow() {
        Assert.assertFalse(page().isRowEditShown(), "The Delete Pending row offers Edit");
        Assert.assertFalse(page().isRowDeleteShown(), "The Delete Pending row offers Delete");
    }

    @When("User waits until the deletion of the Reason is processed")
    public void userWaitsUntilTheDeletionOfTheReasonIsProcessed() {
        ReasonRow deleted = deletedRow();
        Assert.assertTrue(page().waitForDeletionProcessed(deleted.name(), deleted.id(), 300),
                "Reason " + deleted.id() + " was still listed 5 minutes after its delete was queued");
        ReasonLedger.deleteProcessed(deleted.id());
    }

    @When("User cancels the Review Deletion")
    public void userCancelsTheReviewDeletion() {
        page().cancelReviewDeletion();
        context.set(DELETED, null);
    }

    @Then("the Reason delete dialogs should be closed")
    public void theReasonDeleteDialogsShouldBeClosed() {
        Assert.assertTrue(page().waitForDeleteDialogsClosed(8), "A delete dialog is still open");
    }

    @When("User closes the Reason Delete Confirmation with its X")
    public void userClosesTheReasonDeleteConfirmationWithItsX() {
        page().closeDeleteConfirmation();
    }

    // ═══════════════════════════════════════════════════════
    //  SORT
    // ═══════════════════════════════════════════════════════

    @When("User clicks the Sort button on the Reasons list")
    public void userClicksTheSortButtonOnTheReasonsList() {
        page().openSortPopup();
    }

    @Then("Reason Sort popup should be displayed")
    public void reasonSortPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isSortPopupDisplayed(), "The Reason Sort popup is not open");
    }

    @And("Reason Sort popup should offer {string}")
    public void reasonSortPopupShouldOffer(String option) {
        Assert.assertTrue(page().isSortOptionOffered(option), "The Reason Sort popup does not offer '" + option + "' with Asc and Desc");
    }

    @When("User closes the Reason Sort popup with its X")
    public void userClosesTheReasonSortPopupWithItsX() {
        page().closeSortOrFilterPopup();
    }

    @Then("Reason Sort popup should be closed")
    public void reasonSortPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForSortPopupClosed(8), "The Reason Sort popup is still open");
    }

    @When("User chooses {string} {string} in the Reason Sort popup")
    public void userChoosesInTheReasonSortPopup(String option, String direction) {
        page().chooseSort(option, direction);
    }

    @And("User applies the Reason Sort")
    public void userAppliesTheReasonSort() {
        page().applySort();
    }

    @And("^Reasons should be ordered by (id|name|Reason Group|Reason Type) \"([^\"]*)\"$")
    public void reasonsShouldBeOrderedBy(String key, String direction) {
        switch (key) {
            case "id" -> assertOrdered(ReasonRow::idNumber, Comparator.naturalOrder(), direction, "id");
            case "name" -> assertOrdered(ReasonRow::name, textOrder(), direction, "name");
            case "Reason Group" -> assertOrdered(ReasonRow::group, textOrder(), direction, "Reason Group");
            default -> assertOrdered(ReasonRow::firstType, textOrder(), direction, "first Reason Type");
        }
    }

    // ═══════════════════════════════════════════════════════
    //  FILTER
    // ═══════════════════════════════════════════════════════

    @When("User clicks the Filter button on the Reasons list")
    public void userClicksTheFilterButtonOnTheReasonsList() {
        page().openFilterPopup();
    }

    @Then("Reason Filter popup should be displayed")
    public void reasonFilterPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isFilterPopupDisplayed(), "The Reason Filter popup is not open");
    }

    @And("Reason Filter popup should offer {string} under {string}")
    public void reasonFilterPopupShouldOfferUnder(String chip, String group) {
        List<String> chips = page().filterChipsUnderGroup(group);
        Assert.assertTrue(chips.contains(chip), "No '" + chip + "' chip under '" + group + "'. Offered: " + chips);
    }

    @And("Reason Filter popup should offer only {string} under {string}")
    public void reasonFilterPopupShouldOfferOnlyUnder(String chip, String group) {
        Assert.assertEquals(page().filterChipsUnderGroup(group), List.of(chip), "Chips under '" + group + "'");
    }

    @When("User closes the Reason Filter popup with its X")
    public void userClosesTheReasonFilterPopupWithItsX() {
        page().closeSortOrFilterPopup();
    }

    @Then("Reason Filter popup should be closed")
    public void reasonFilterPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForFilterPopupClosed(8), "The Reason Filter popup is still open");
    }

    @When("User selects the {string} chip under {string} in the Reason Filter")
    public void userSelectsTheChipUnderInTheReasonFilter(String chip, String group) {
        page().selectFilterChip(chip, group);
    }

    @And("User applies the Reason Filter")
    public void userAppliesTheReasonFilter() {
        page().applyFilter();
    }

    @And("^every listed Reason should have (Reason Type|Reason Group|Status) \"([^\"]*)\"$")
    public void everyListedReasonShouldHave(String what, String expected) {
        Predicate<ReasonRow> has = switch (what) {
            case "Reason Type" -> r -> r.types().contains(expected);
            case GROUP -> r -> expected.equals(r.group());
            default -> r -> expected.equals(r.status());
        };
        List<ReasonRow> rows = page().waitForRows(r -> !r.isEmpty() && r.stream().allMatch(has), 12);
        Assert.assertFalse(rows.isEmpty(), "The '" + expected + "' filter lists no Reasons");
        for (ReasonRow r : rows) {
            Assert.assertTrue(has.test(r), "A Reason without " + what + " '" + expected + "' survived the filter: " + r);
        }
    }

    @And("the filtered Reason count should be below the noted count")
    public void theFilteredReasonCountShouldBeBelowTheNotedCount() {
        int total = notedCount();
        int filtered = page().waitForHeaderCount(n -> n >= 0 && n < total, 8);
        Assert.assertTrue(filtered >= 0 && filtered < total, "The filter counts " + filtered + " of " + total + " reasons — it dropped none");
    }

    // ═══════════════════════════════════════════════════════
    //  LIST SEARCH
    // ═══════════════════════════════════════════════════════

    @And("User enters the Reason search term {string}")
    public void userEntersTheReasonSearchTerm(String which) {
        String name = saved(context, NAME);
        String term = switch (which) {
            case "the exact name"             -> name;
            case "a partial name"             -> name.substring(0, name.length() - 2);
            case "the name in upper case"     -> name.toUpperCase(Locale.ROOT);
            case "the name in lower case"     -> name.toLowerCase(Locale.ROOT);
            default -> throw new IllegalArgumentException("Unknown Reason search term: " + which);
        };
        page().enterSearchText(term);
        context.set(SEARCH_TERM, term);
    }

    @And("User enters a Reason search term that matches no Reason")
    public void userEntersAReasonSearchTermThatMatchesNoReason() {
        String term = "NoSuchReason" + (System.currentTimeMillis() % 100000);
        page().enterSearchText(term);
        context.set(SEARCH_TERM, term);
    }

    @Then("the searched Reason should be listed")
    public void theSearchedReasonShouldBeListed() {
        String name = saved(context, NAME);
        List<ReasonRow> rows = page().waitForRows(r -> r.stream().anyMatch(s -> name.equals(s.name())), 15);
        Assert.assertTrue(rows.stream().anyMatch(s -> name.equals(s.name())), "Searching '" + searchTerm() + "' did not list '" + name + "'. Listed: " + rows);
        rows.stream().filter(s -> name.equals(s.name())).findFirst().ifPresent(found -> context.set(ROW_CURRENT, found));
    }

    @And("every listed Reason should match the search term")
    public void everyListedReasonShouldMatchTheSearchTerm() {
        String lower = searchTerm().toLowerCase(Locale.ROOT);
        for (ReasonRow r : renderedRowsRequired()) {
            Assert.assertTrue(r.name().toLowerCase(Locale.ROOT).contains(lower), "Searching '" + lower + "' listed a Reason that does not match it: " + r);
        }
    }

    // ═══════════════════════════════════════════════════════
    //  LIST NAVIGATION
    // ═══════════════════════════════════════════════════════

    @When("User goes back to Account Preferences from the Reasons list")
    public void userGoesBackToAccountPreferencesFromTheReasonsList() {
        page().goBackToAccountPreferences();
    }

    // ═══════════════════════════════════════════════════════
    //  SHARED HELPERS
    // ═══════════════════════════════════════════════════════

    static Map<String, String> emptyForm() {
        Map<String, String> empty = new LinkedHashMap<>();
        for (String f : List.of(NAME, TYPES, GROUP, STOP)) empty.put(f, "");
        empty.put(TIMEOUT, "off");
        return empty;
    }

    @SuppressWarnings("unchecked")
    static Map<String, String> pending(ScenarioContext context) {
        Object values = context.get(PENDING);
        if (values == null) {
            values = emptyForm();
            context.set(PENDING, values);
        }
        return (Map<String, String>) values;
    }

    @SuppressWarnings("unchecked")
    static String saved(ScenarioContext context, String field) {
        Object values = context.get(SAVED);
        Assert.assertNotNull(values, "No saved Reason is known in this scenario");
        String value = ((Map<String, String>) values).get(field);
        Assert.assertNotNull(value, "No saved " + field + " is known in this scenario");
        return value;
    }

    static ReasonRow row(ScenarioContext context, String key, String what) {
        Object row = context.get(key);
        Assert.assertNotNull(row, "No " + what + " Reason row was recorded — the search block must run first");
        return (ReasonRow) row;
    }

    static String currentRowId(ScenarioContext context) {
        Object row = context.get(ROW_CURRENT);
        return row == null ? null : ((ReasonRow) row).id();
    }

    @SuppressWarnings("unchecked")
    private Map<String, String> savedMap() {
        Object values = context.get(SAVED);
        Assert.assertNotNull(values, "No saved Reason is known in this scenario");
        return (Map<String, String>) values;
    }

    private String discardedName() {
        String name = context.getString(DISCARDED);
        Assert.assertNotNull(name, "No Reason Name was discarded through 'Yes, Exit' in this scenario");
        return name;
    }

    private ReasonRow deletedRow() {
        Object deleted = context.get(DELETED);
        Assert.assertNotNull(deleted, "No Reason was deleted in this scenario");
        return (ReasonRow) deleted;
    }

    private String deletedName() {
        return deletedRow().name();
    }

    private static Comparator<String> textOrder() {
        Collator collator = Collator.getInstance(Locale.ENGLISH);
        collator.setStrength(Collator.SECONDARY);
        return collator::compare;
    }

    private String offeredTypes() {
        String offered = context.getString(OFFERED_TYPES);
        Assert.assertNotNull(offered, "The Reason Types offered by Select Reason Types were never read in this scenario");
        return offered;
    }

    private String searchTerm() {
        String term = context.getString(SEARCH_TERM);
        Assert.assertNotNull(term, "No Reason search term was entered in this scenario");
        return term;
    }

    private List<ReasonRow> renderedRowsRequired() {
        List<ReasonRow> rows = page().waitForRows(r -> !r.isEmpty(), 10);
        Assert.assertFalse(rows.isEmpty(), "The Reasons list renders no rows");
        return rows;
    }

    private int notedCount() {
        Object noted = context.get(COUNT_NOTED);
        Assert.assertNotNull(noted, "The Reason count was never noted in this scenario");
        return (Integer) noted;
    }

    private <T> void assertOrdered(Function<ReasonRow, T> key, Comparator<T> order, String direction, String what) {
        Comparator<T> expectedOrder = "desc".equalsIgnoreCase(direction) ? order.reversed() : order;
        List<ReasonRow> rows = page().waitForRows(r -> r.size() >= 2 && isOrdered(keys(r, key), expectedOrder), 12);
        Assert.assertTrue(rows.size() >= 2, "Only " + rows.size() + " Reason row(s) are rendered — an order cannot be judged");
        List<T> actual = keys(rows, key);
        List<T> expected = new ArrayList<>(actual);
        expected.sort(expectedOrder);
        Assert.assertEquals(actual, expected, "Reasons are not ordered by " + what + " " + direction + ". Rows: " + rows);
    }

    private static <T> List<T> keys(List<ReasonRow> rows, Function<ReasonRow, T> key) {
        List<T> out = new ArrayList<>();
        for (ReasonRow r : rows) out.add(key.apply(r));
        return out;
    }

    private static <T> boolean isOrdered(List<T> values, Comparator<T> order) {
        for (int i = 1; i < values.size(); i++) {
            if (order.compare(values.get(i - 1), values.get(i)) > 0) return false;
        }
        return true;
    }
}
