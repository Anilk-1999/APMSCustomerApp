package StepDefinitions.configurations.spares;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.spares.SpareCreatePage;
import pageObject.configurations.spares.SpareCreatePage.Field;
import pageObject.configurations.spares.SpareCreatePage.SpareRow;
import utilities.DataGenerator;
import utilities.GlobalEntityStore;
import utilities.ScenarioContext;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

public class SpareCreateSteps {

    static final String SAVED        = "SPARE_SAVED";
    static final String PENDING      = "SPARE_PENDING";
    static final String TYPED        = "SPARE_TYPED";
    static final String SHARED       = "SPARE_SHARED";
    static final String OTHER        = "SPARE_OTHER";
    static final String ROW_CURRENT  = "SPARE_ROW_CURRENT";
    static final String ROW_PREVIOUS = "SPARE_ROW_PREVIOUS";
    static final String COUNT_NOTED  = "SPARE_COUNT_NOTED";
    static final String SEARCH_TERM  = "SPARE_SEARCH_TERM";
    static final String NAMED_COUNT  = "SPARE_COUNT_";

    static final Map<Field, String> SHARED_VALUES = new EnumMap<>(Field.class);

    /** Units the dropdown offers on the test unit; a spare is created with one of these, the others are edit targets. */
    static final String UOM_DEFAULT = "Kilo grams";
    static final String UOM_OTHER   = "Meters";

    private static final String TEXT_FIELD = "(Spare Name|Spare Code|Current Stock|Description)";
    private static final String FIELD      = "(Spare Name|Spare Code|UOM|Current Stock|Description)";

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private SpareCreatePage page;

    @SuppressWarnings("unused")
    public SpareCreateSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private SpareCreatePage page() {
        if (page == null) page = new SpareCreatePage(driver);
        return page;
    }

    // ═══════════════════════════════════════════════════════
    //  BACKGROUND + SETUP
    // ═══════════════════════════════════════════════════════

    @And("User has already created a Spare")
    public void userHasAlreadyCreatedASpare() {
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.SPARE);
        if (name == null || SHARED_VALUES.isEmpty()) {
            Map<Field, String> values = createdSpare(page());
            SHARED_VALUES.clear();
            SHARED_VALUES.putAll(values);
            GlobalEntityStore.setLatestName(GlobalEntityStore.SPARE, values.get(Field.NAME));
        }
        context.set(SAVED, new EnumMap<>(SHARED_VALUES));
        context.set(SHARED, Boolean.TRUE);
    }

    @Given("another Spare exists with a known name and code")
    public void anotherSpareExistsWithAKnownNameAndCode() {
        context.set(OTHER, createdSpare(page()));
    }

    // ═══════════════════════════════════════════════════════
    //  LIST SCREEN
    // ═══════════════════════════════════════════════════════

    @Then("Spares list should be displayed")
    public void sparesListShouldBeDisplayed() {
        Assert.assertTrue(page().isListScreenDisplayed(), "Spares list not displayed");
    }

    @And("Spares header should read \"Spares\", a count and \"All spares information in the unit\"")
    public void sparesHeaderShouldReadTitleCountAndSubtitle() {
        String header = page().headerText();
        Assert.assertNotNull(header, "The Spares header is not on screen");
        Assert.assertTrue(header.matches("Spares\n[0-9]+\nAll spares information in the unit"),
                "The Spares header does not read 'Spares / <count> / All spares information in the unit': " + header);
    }

    @And("the Spares header count should not be below the number of rendered rows")
    public void theSparesHeaderCountShouldNotBeBelowTheRenderedRows() {
        int rendered = page().waitForRows(r -> !r.isEmpty(), 10).size();
        Assert.assertTrue(rendered > 0, "The Spares list renders no rows");
        Assert.assertTrue(page().headerCount() >= rendered,
                "The header counts " + page().headerCount() + " spares but " + rendered + " rows are rendered");
    }

    @And("every rendered Spare row should show an id and the status {string}")
    public void everyRenderedSpareRowShouldShowAnIdAndTheStatus(String status) {
        for (SpareRow r : renderedRowsRequired()) {
            Assert.assertTrue(r.id().matches("#SPA[0-9]+"), "A Spare row shows no #SPA id: " + r);
            Assert.assertEquals(r.status(), status, "Status of the Spare row " + r);
        }
    }

    @And("^every rendered Spare row should show a (Spare Code|UOM|decimal Stock)$")
    public void everyRenderedSpareRowShouldShowA(String what) {
        for (SpareRow r : renderedRowsRequired()) {
            switch (what) {
                case "Spare Code" -> Assert.assertFalse(r.code().isEmpty(), "A Spare row shows no Spare Code: " + r);
                case "UOM" -> Assert.assertFalse(r.uom().isEmpty(), "A Spare row shows no UOM: " + r);
                default -> Assert.assertTrue(r.stock().matches("[0-9]+\\.[0-9]+"), "A Spare row shows no decimal Stock: " + r);
            }
        }
    }

    @And("^(Search|Add|Sort|Filter) button should be visible in Spares list$")
    public void buttonShouldBeVisibleInSparesList(String which) {
        Assert.assertTrue(page().isListButtonVisible(which), which + " button not visible on the Spares list");
    }

    @When("User clicks on {string} button in Spares list screen")
    public void userClicksAddButtonInSparesListScreen(String label) {
        page().clickAddButton();
        startForm(context, emptyForm());
    }

    @When("User clicks on {string} button multiple times quickly in Spares list screen")
    public void userClicksAddButtonMultipleTimesQuickly(String label) {
        page().clickAddButtonTwiceQuickly();
        startForm(context, emptyForm());
    }

    @Then("exactly one Add New Spare popup should be open")
    public void exactlyOneAddNewSparePopupShouldBeOpen() {
        Assert.assertEquals(page().addPopupCount(), 1, "Add New Spare popups open");
    }

    @Then("User should return to Spares list screen")
    public void userShouldReturnToSparesListScreen() {
        Assert.assertTrue(page().verifyReturnedToList(), "Not on the Spares list screen");
    }

    @When("User notes the Spare count")
    public void userNotesTheSpareCount() {
        int count = page().settledCount();
        Assert.assertTrue(count >= 0, "The Spares header shows no count");
        context.set(COUNT_NOTED, count);
    }

    @And("Spare count should increase by 1")
    public void spareCountShouldIncreaseBy1() {
        int expected = notedCount() + 1;
        Assert.assertEquals(page().waitForHeaderCount(n -> n == expected, 15), expected,
                "The Spare count did not rise by exactly one");
    }

    @And("Spare count should be unchanged")
    public void spareCountShouldBeUnchanged() {
        int expected = notedCount();
        Assert.assertEquals(page().waitForHeaderCount(n -> n == expected, 10), expected, "The Spare count changed");
    }

    // ═══════════════════════════════════════════════════════
    //  SEARCH RESULTS + ROW CONTENT
    // ═══════════════════════════════════════════════════════

    @And("User enters newly created Spare Name")
    public void userEntersNewlyCreatedSpareName() {
        String name = saved(context, Field.NAME);
        page().enterSearchText(name);
        context.set(SEARCH_TERM, name);
    }

    @And("User enters the discarded Spare Name")
    public void userEntersTheDiscardedSpareName() {
        String discarded = values(context, PENDING).get(Field.NAME);
        Assert.assertNotNull(discarded, "No Spare Name was typed in this scenario");
        Assert.assertFalse(discarded.isEmpty(), "No Spare Name was typed in this scenario");
        page().enterSearchText(discarded);
        context.set(SEARCH_TERM, discarded);
    }

    @Then("system should display matching Spares")
    public void systemShouldDisplayMatchingSpares() {
        String term = context.getString(SEARCH_TERM).toLowerCase();
        List<SpareRow> rows = page().waitForRows(r -> !r.isEmpty()
                && r.stream().allMatch(s -> s.name().toLowerCase().contains(term)), 15);
        Assert.assertFalse(rows.isEmpty(), "No Spares were listed for the search '" + term + "'");
        for (SpareRow r : rows) {
            Assert.assertTrue(r.name().toLowerCase().contains(term),
                    "Search '" + term + "' listed a Spare that does not match it: " + r);
        }
    }

    @And("User verifies Spare appears in list")
    public void userVerifiesSpareAppearsInList() {
        String name = saved(context, Field.NAME);
        String knownId = currentRowId(context);
        List<SpareRow> rows = page().waitForRows(r -> r.stream().anyMatch(s -> name.equals(s.name())
                && (knownId == null || knownId.equals(s.id()))), 15);
        SpareRow found = rows.stream().filter(s -> name.equals(s.name()) && (knownId == null || knownId.equals(s.id())))
                .findFirst().orElse(null);
        Assert.assertNotNull(found, "Spare '" + name + "'" + (knownId == null ? "" : " " + knownId)
                + " is not in the list. Listed: " + rows);
        Assert.assertTrue(found.hasIdAndStatus(), "The Spare row is missing its id or status: " + found);
        if (context.get(ROW_CURRENT) != null) context.set(ROW_PREVIOUS, context.get(ROW_CURRENT));
        context.set(ROW_CURRENT, found);
        if (Boolean.TRUE.equals(context.get(SHARED))) {
            GlobalEntityStore.setLatestName(GlobalEntityStore.SPARE, name);
        }
    }

    /** Guarded by the open search: with the search closed an empty list would prove nothing. */
    @Then("no Spare should be listed")
    public void noSpareShouldBeListed() {
        Assert.assertTrue(page().isSearchOpen(), "The list search is not open, so an empty list proves nothing");
        List<SpareRow> rows = page().waitForRows(List::isEmpty, 10);
        Assert.assertTrue(rows.isEmpty(), "Spares are listed for '" + context.getString(SEARCH_TERM) + "': " + rows);
    }

    @And("Spares header should count {int}")
    public void sparesHeaderShouldCount(int count) {
        Assert.assertEquals(page().waitForHeaderCount(n -> n == count, 8), count, "The Spares header count");
    }

    @And("\"No results found\" should be shown in the Spares list")
    public void noResultsFoundShouldBeShownInTheSparesList() {
        Assert.assertTrue(page().isNoResultsShown(), "The Spares list does not say 'No results found'");
    }

    @And("exactly {int} Spares should be listed with the entered name")
    public void exactlySparesShouldBeListedWithTheEnteredName(int count) {
        String name = saved(context, Field.NAME);
        List<SpareRow> rows = page().waitForRows(r -> r.stream().filter(s -> name.equals(s.name())).count() == count, 10);
        Assert.assertEquals(rows.stream().filter(s -> name.equals(s.name())).count(), (long) count, "Spares named '" + name + "': " + rows);
    }

    @And("the Spares listed with the entered name should each have their own ID")
    public void theSparesListedWithTheEnteredNameShouldEachHaveTheirOwnId() {
        String name = saved(context, Field.NAME);
        List<SpareRow> named = page().renderedRows().stream().filter(s -> name.equals(s.name())).toList();
        Assert.assertFalse(named.isEmpty(), "No Spare named '" + name + "' is listed");
        Assert.assertEquals(named.stream().map(SpareRow::id).distinct().count(), (long) named.size(),
                "Spares named '" + name + "' share an ID: " + named);
    }

    @And("Spare row should show Status {string}")
    public void spareRowShouldShowStatus(String status) {
        Assert.assertEquals(row(context, ROW_CURRENT, "current").status(), status, "Spare row Status");
    }

    @And("^Spare row should show the saved (Spare Code|UOM|Stock)$")
    public void spareRowShouldShowTheSaved(String what) {
        SpareRow r = row(context, ROW_CURRENT, "current");
        switch (what) {
            case "Spare Code" -> Assert.assertEquals(r.code(), saved(context, Field.CODE), "Spare row Spare Code");
            case "UOM" -> Assert.assertEquals(r.uom(), saved(context, Field.UOM), "Spare row UOM");
            default -> Assert.assertEquals(r.stock(), saved(context, Field.CURRENT_STOCK), "Spare row Stock");
        }
    }

    // ═══════════════════════════════════════════════════════
    //  POPUP — FIELDS
    // ═══════════════════════════════════════════════════════

    @And("^" + FIELD + " field should show the hint \"([^\"]*)\"$")
    public void fieldShouldShowTheHint(String field, String hint) {
        Assert.assertEquals(page().hint(Field.of(field)), hint, field + " hint");
    }

    @And("^" + FIELD + " field should be empty$")
    public void fieldShouldBeEmpty(String field) {
        Assert.assertEquals(page().value(Field.of(field)), "", field + " should be empty");
    }

    @When("^User enters a valid " + TEXT_FIELD + "$")
    public void userEntersAValidValue(String field) {
        Field f = Field.of(field);
        typeExact(page(), context, f, freshValue(f));
    }

    @When("User selects UOM {string}")
    public void userSelectsUom(String unit) {
        typeExact(page(), context, Field.UOM, unit);
    }

    @When("User selects a UOM other than the saved one")
    public void userSelectsAUomOtherThanTheSavedOne() {
        String other = UOM_OTHER.equals(saved(context, Field.UOM)) ? UOM_DEFAULT : UOM_OTHER;
        typeExact(page(), context, Field.UOM, other);
    }

    @When("^User enters Current Stock as \"([^\"]*)\"$")
    public void userEntersCurrentStockAs(String stock) {
        typeExact(page(), context, Field.CURRENT_STOCK, stock);
    }

    @When("^User enters " + TEXT_FIELD + " with special characters$")
    public void userEntersValueWithSpecialCharacters(String field) {
        Field f = Field.of(field);
        String special = switch (f) {
            case NAME -> DataGenerator.randomSpareName() + "@#$&*";
            case CODE -> DataGenerator.randomSpareCode() + "-_@#";
            case DESCRIPTION -> DataGenerator.randomSpareDescription() + " @#$&*()";
            default -> throw new IllegalArgumentException(field + " takes only a number from the keypad");
        };
        typeExact(page(), context, f, special);
    }

    @When("^User enters " + TEXT_FIELD + " with leading and trailing spaces$")
    public void userEntersValueWithLeadingAndTrailingSpaces(String field) {
        Field f = Field.of(field);
        typeExact(page(), context, f, "  " + freshValue(f) + "  ");
    }

    @When("^User enters only spaces in " + TEXT_FIELD + "$")
    public void userEntersOnlySpacesIn(String field) {
        typeExact(page(), context, Field.of(field), "     ");
    }

    @When("User enters the name of the other Spare")
    public void userEntersTheNameOfTheOtherSpare() {
        typeExact(page(), context, Field.NAME, values(context, OTHER).get(Field.NAME));
    }

    @When("User enters the code of the other Spare")
    public void userEntersTheCodeOfTheOtherSpare() {
        typeExact(page(), context, Field.CODE, values(context, OTHER).get(Field.CODE));
    }

    @When("^User types a (\\d+)-character (Spare Name|Spare Code|Description)$")
    public void userTypesALongValue(int length, String field) {
        Field f = Field.of(field);
        String prefix = freshValue(f) + "_";
        Assert.assertTrue(prefix.length() < length, "A " + length + "-character value cannot start with '" + prefix + "'");
        String value = prefix + "X".repeat(length - prefix.length());
        String landed = page().typeInto(f, value);
        values(context, TYPED).put(f, value);
        values(context, PENDING).put(f, stored(f, landed));
    }

    @Then("^(Spare Name|Spare Code|Description) field should hold exactly (\\d+) characters$")
    public void fieldShouldHoldExactlyCharacters(String field, int length) {
        Field f = Field.of(field);
        String typed = values(context, TYPED).get(f);
        Assert.assertNotNull(typed, "Nothing was typed into " + field + " in this scenario");
        String held = page().value(f);
        Assert.assertEquals(held.length(), length, "Characters kept by " + field + ": '" + held + "'");
        Assert.assertEquals(held, typed.substring(0, length), field + " kept other text than the first " + length + " characters typed");
    }

    @Then("^" + FIELD + " field should contain the entered value$")
    public void fieldShouldContainTheEnteredValue(String field) {
        Field f = Field.of(field);
        String typed = values(context, TYPED).get(f);
        Assert.assertNotNull(typed, "Nothing was entered into " + field + " in this scenario");
        Assert.assertEquals(page().value(f), typed, field + " field");
    }

    @Then("^" + FIELD + " field should show \"([^\"]*)\"$")
    public void fieldShouldShow(String field, String expected) {
        Assert.assertEquals(page().waitForHint(Field.of(field), expected::equals, 8), expected, field + " hint after Submit");
    }

    @When("^User clears (Spare Name|Spare Code|Description)$")
    public void userClears(String field) {
        Field f = Field.of(field);
        page().clear(f);
        values(context, TYPED).put(f, "");
        values(context, PENDING).put(f, "");
    }

    @When("User taps the Current Stock field")
    public void userTapsTheCurrentStockField() {
        page().tapField(Field.CURRENT_STOCK);
    }

    @Then("a keyboard should be open")
    public void aKeyboardShouldBeOpen() {
        Assert.assertTrue(page().isKeyboardOpenWithin(5), "No keyboard opened");
    }

    @And("the keyboard should offer digit keys")
    public void theKeyboardShouldOfferDigitKeys() {
        Assert.assertTrue(page().keyboardShowsDigitKeys(), "The open keyboard shows no digit keys");
    }

    @And("the keyboard should offer no letter keys")
    public void theKeyboardShouldOfferNoLetterKeys() {
        Assert.assertFalse(page().keyboardShowsLetterKeys(), "The open keyboard shows letter keys, so it is not the number keypad");
    }

    @And("Spare popup should offer no Status control")
    public void sparePopupShouldOfferNoStatusControl() {
        Assert.assertTrue(page().isAnyPopupOpen(), "No Spare popup is open");
        Assert.assertFalse(page().offersStatusControl(), "The Spare popup offers a Status control");
    }

    @And("Spare popup should offer the Add Image tile")
    public void sparePopupShouldOfferTheAddImageTile() {
        Assert.assertTrue(page().isImageTileShown(), "The Spare popup has no Add Image tile");
    }

    @And("Spare popup button should read {string}")
    public void sparePopupButtonShouldRead(String caption) {
        Assert.assertEquals(page().formButtonCaption(), caption, "Spare popup button");
    }

    @And("Close \"X\" button should be visible in Spare popup")
    public void closeButtonShouldBeVisibleInSparePopup() {
        Assert.assertTrue(page().isCloseButtonVisible(), "The popup's Close X is not visible");
    }

    @And("Spare ID in the popup should match the Spare row")
    public void spareIdInThePopupShouldMatchTheRow() {
        Assert.assertEquals(page().popupSpareId(), row(context, ROW_CURRENT, "current").id(), "Spare ID in the popup");
    }

    /** "Spare Name field should show the saved Spare Name": the field and the saved value must be the same one. */
    @And("^" + FIELD + " field should show the saved " + FIELD + "$")
    public void fieldShouldShowTheSaved(String field, String savedField) {
        Assert.assertEquals(field, savedField, "A step must compare a field with its own saved value");
        Field f = Field.of(field);
        Assert.assertEquals(page().value(f), saved(context, f), field + " in the popup vs the saved record");
    }

    // ═══════════════════════════════════════════════════════
    //  UOM DROPDOWN
    // ═══════════════════════════════════════════════════════

    @When("User opens the UOM dropdown")
    public void userOpensTheUomDropdown() {
        page().openUomDropdown();
    }

    @Then("the UOM dropdown should offer {string}")
    public void theUomDropdownShouldOffer(String unit) {
        Assert.assertTrue(page().isUomDropdownOpen(), "The UOM dropdown is not open");
        List<String> offered = page().uomOptionsShown();
        Assert.assertTrue(offered.contains(unit), "The UOM dropdown does not offer '" + unit + "'. Offered: " + offered);
    }

    @When("User closes the UOM dropdown without choosing")
    public void userClosesTheUomDropdownWithoutChoosing() {
        page().dismissUomDropdown();
    }

    @Then("UOM should still be unselected")
    public void uomShouldStillBeUnselected() {
        Assert.assertEquals(page().uomValue(), "", "UOM after closing the dropdown without choosing");
    }

    // ═══════════════════════════════════════════════════════
    //  SUBMIT / CLOSE / BANNERS
    // ═══════════════════════════════════════════════════════

    @When("User clicks Submit button in Spare popup")
    public void userClicksSubmitButtonInSparePopup() {
        page().clickSubmitButton();
    }

    @When("User clicks Submit button multiple times in Spare popup")
    public void userClicksSubmitButtonMultipleTimesInSparePopup() {
        page().clickSubmitButtonMultipleTimes();
    }

    @Then("Spare should be created successfully")
    public void spareShouldBeCreatedSuccessfully() {
        Assert.assertTrue(page().waitForCreateSuccess(30),
                "Spare was not created — the Add popup is still open or the list never returned");
        context.set(SAVED, new EnumMap<>(values(context, PENDING)));
        context.set(SHARED, Boolean.FALSE);
        context.set(ROW_CURRENT, null);
        context.set(ROW_PREVIOUS, null);
    }

    @Then("the Spare banner should read {string}")
    public void theSpareBannerShouldRead(String message) {
        String missing = page().bannerMissing(message, 8);
        Assert.assertNull(missing, "Spare: the banner '" + message + "' did not appear. On screen meanwhile: " + missing);
    }

    @When("User clicks Close \"X\" button in Spare popup")
    public void userClicksCloseButtonInSparePopup() {
        page().clickCloseButton();
    }

    @Then("Spare popup should be closed")
    public void sparePopupShouldBeClosed() {
        boolean closed = page().waitForAllPopupsClosed(10);
        Assert.assertTrue(closed, page().isExitAlertPresentNow()
                ? "The Confirmation Alert appeared instead of the popup closing"
                : "A Spare popup is still open");
    }

    @And("Spare popup should still be displayed")
    public void sparePopupShouldStillBeDisplayed() {
        Assert.assertTrue(page().isAnyPopupOpen(), "The Spare popup closed even though the save was rejected");
    }

    // ═══════════════════════════════════════════════════════
    //  EXIT CONFIRMATION
    // ═══════════════════════════════════════════════════════

    @Then("exit Confirmation Alert should be displayed for Spare")
    public void exitConfirmationAlertShouldBeDisplayedForSpare() {
        Assert.assertTrue(page().isExitAlertDisplayed(5), "The exit Confirmation Alert did not appear");
    }

    @And("the Spare Confirmation Alert should read {string}")
    public void theSpareConfirmationAlertShouldRead(String message) {
        Assert.assertTrue(page().isTextShown(message), "The Confirmation Alert does not read '" + message + "'");
    }

    @When("User clicks \"Yes, Exit\" on the Spare Confirmation Alert")
    public void userClicksYesExitOnTheSpareConfirmationAlert() {
        page().confirmExit();
    }

    @When("User dismisses the Spare Confirmation Alert")
    public void userDismissesTheSpareConfirmationAlert() {
        page().dismissExitAlert();
    }

    @Then("the Spare Confirmation Alert should be closed")
    public void theSpareConfirmationAlertShouldBeClosed() {
        Assert.assertTrue(page().waitForExitAlertGone(5), "The Confirmation Alert is still open");
    }

    // ═══════════════════════════════════════════════════════
    //  OPENING A RECORD
    // ═══════════════════════════════════════════════════════

    @When("User clicks on the Spare record")
    public void userClicksOnTheSpareRecord() {
        page().clickRecord(saved(context, Field.NAME), currentRowId(context));
    }

    // ═══════════════════════════════════════════════════════
    //  SORT
    // ═══════════════════════════════════════════════════════

    @When("User clicks the Sort button on the Spares list")
    public void userClicksTheSortButtonOnTheSparesList() {
        page().openSortPopup();
    }

    @Then("Spare Sort popup should be displayed")
    public void spareSortPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isSortPopupDisplayed(), "The Spare Sort popup is not open");
    }

    @And("Spare Sort popup should offer {string}")
    public void spareSortPopupShouldOffer(String option) {
        Assert.assertTrue(page().isSortOptionOffered(option),
                "The Spare Sort popup does not offer '" + option + "' with Asc and Desc");
    }

    @When("User closes the Spare Sort popup with its X")
    public void userClosesTheSpareSortPopupWithItsX() {
        page().closeSortOrFilterPopup();
    }

    @Then("Spare Sort popup should be closed")
    public void spareSortPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForSortPopupClosed(8), "The Spare Sort popup is still open");
    }

    @When("User chooses {string} {string} in the Spare Sort popup")
    public void userChoosesInTheSpareSortPopup(String option, String direction) {
        page().chooseSort(option, direction);
    }

    @And("User applies the Spare Sort")
    public void userAppliesTheSpareSort() {
        page().applySort();
    }

    @And("Spares should be ordered by name {string}")
    public void sparesShouldBeOrderedByName(String direction) {
        assertOrdered(SpareRow::name, textOrder(), direction, "name");
    }

    @And("Spares should be ordered by UOM {string}")
    public void sparesShouldBeOrderedByUom(String direction) {
        assertOrdered(SpareRow::uom, textOrder(), direction, "UOM");
    }

    @And("Spares should be ordered by id {string}")
    public void sparesShouldBeOrderedById(String direction) {
        assertOrdered(SpareRow::idNumber, Comparator.naturalOrder(), direction, "id");
    }

    // ═══════════════════════════════════════════════════════
    //  FILTER
    // ═══════════════════════════════════════════════════════

    @When("User clicks the Filter button on the Spares list")
    public void userClicksTheFilterButtonOnTheSparesList() {
        page().openFilterPopup();
    }

    @Then("Spare Filter popup should be displayed")
    public void spareFilterPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isFilterPopupDisplayed(), "The Spare Filter popup is not open");
    }

    @And("Spare Filter popup should offer only {string} under {string}")
    public void spareFilterPopupShouldOfferOnlyUnder(String chip, String group) {
        Assert.assertEquals(page().filterChipsUnderGroup(group), List.of(chip), "Chips under '" + group + "'");
    }

    @And("Spare Filter popup should offer the saved UOM under {string}")
    public void spareFilterPopupShouldOfferTheSavedUomUnder(String group) {
        String uom = saved(context, Field.UOM);
        Assert.assertTrue(page().isFilterChipUnderGroup(uom, group),
                "The Spare Filter popup does not offer the saved UOM '" + uom + "' under '" + group + "'");
    }

    @When("User closes the Spare Filter popup with its X")
    public void userClosesTheSpareFilterPopupWithItsX() {
        page().closeSortOrFilterPopup();
    }

    @Then("Spare Filter popup should be closed")
    public void spareFilterPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForFilterPopupClosed(8), "The Spare Filter popup is still open");
    }

    @When("User selects the {string} Spare filter chip")
    public void userSelectsTheSpareFilterChip(String chip) {
        page().selectFilterChip(chip);
    }

    @When("User selects the saved UOM as a Spare filter chip")
    public void userSelectsTheSavedUomAsASpareFilterChip() {
        page().selectFilterChip(saved(context, Field.UOM));
    }

    @And("User applies the Spare Filter")
    public void userAppliesTheSpareFilter() {
        page().applyFilter();
    }

    @And("every listed Spare should have Status {string}")
    public void everyListedSpareShouldHaveStatus(String status) {
        assertEveryListed(SpareRow::status, status, "Status");
    }

    @And("every listed Spare should have the saved UOM")
    public void everyListedSpareShouldHaveTheSavedUom() {
        assertEveryListed(SpareRow::uom, saved(context, Field.UOM), "UOM");
    }

    @And("the filtered Spare count should be at least {int}")
    public void theFilteredSpareCountShouldBeAtLeast(int minimum) {
        int filtered = page().waitForHeaderCount(n -> n >= minimum, 8);
        Assert.assertTrue(filtered >= minimum, "The filter counts " + filtered + " spares, fewer than " + minimum);
    }

    @And("the filtered Spare count should be below the noted count")
    public void theFilteredSpareCountShouldBeBelowTheNotedCount() {
        int total = notedCount();
        int filtered = page().waitForHeaderCount(n -> n >= 0 && n < total, 8);
        Assert.assertTrue(filtered >= 0 && filtered < total,
                "The filter counts " + filtered + " of " + total + " spares — it dropped none");
    }

    // ═══════════════════════════════════════════════════════
    //  LIST SEARCH
    // ═══════════════════════════════════════════════════════

    @And("User enters the Spare search term {string}")
    public void userEntersTheSpareSearchTerm(String which) {
        String term = switch (which) {
            case "the exact name"             -> saved(context, Field.NAME);
            case "a partial name"             -> saved(context, Field.NAME).substring(0, saved(context, Field.NAME).length() - 2);
            case "the name in upper case"     -> saved(context, Field.NAME).toUpperCase();
            case "the name in lower case"     -> saved(context, Field.NAME).toLowerCase();
            case "the Spare Code"             -> saved(context, Field.CODE);
            case "the Spare Code in upper case" -> saved(context, Field.CODE).toUpperCase(Locale.ROOT);
            case "a name that does not exist" -> "NoSuchSpare" + (System.currentTimeMillis() % 100000);
            default -> throw new IllegalArgumentException("Unknown Spare search term: " + which);
        };
        page().enterSearchText(term);
        context.set(SEARCH_TERM, term);
    }

    @Then("the searched Spare should be listed")
    public void theSearchedSpareShouldBeListed() {
        String term = searchTerm();
        String name = saved(context, Field.NAME);
        List<SpareRow> rows = page().waitForRows(r -> r.stream().anyMatch(s -> name.equals(s.name())), 15);
        Assert.assertTrue(rows.stream().anyMatch(s -> name.equals(s.name())),
                "Searching '" + term + "' did not list '" + name + "'. Listed: " + rows);
    }

    /** The search matches the name and the Spare Code, so a code search may also list spares whose name holds the term. */
    @And("^every listed Spare should match the search term by (name|name or code)$")
    public void everyListedSpareShouldMatchTheSearchTermBy(String by) {
        String lower = searchTerm().toLowerCase(Locale.ROOT);
        boolean codeToo = by.equals("name or code");
        for (SpareRow r : renderedRowsRequired()) {
            boolean byName = r.name().toLowerCase(Locale.ROOT).contains(lower);
            boolean byCode = r.code().toLowerCase(Locale.ROOT).contains(lower);
            Assert.assertTrue(byName || (codeToo && byCode),
                    "Searching '" + lower + "' listed a Spare that matches it by neither " + by + ": " + r);
        }
    }

    @And("the Spare header should count exactly the listed spares")
    public void theSpareHeaderShouldCountExactlyTheListedSpares() {
        List<SpareRow> rows = page().renderedRows();
        Assert.assertFalse(rows.isEmpty(), "The search lists no Spares");
        Assert.assertEquals(page().waitForHeaderCount(n -> n == rows.size(), 8), rows.size(),
                "The header count while searching vs the listed spares " + rows);
    }

    // ═══════════════════════════════════════════════════════
    //  LIST NAVIGATION
    // ═══════════════════════════════════════════════════════

    @When("User goes back to Account Preferences from the Spares list")
    public void userGoesBackToAccountPreferencesFromTheSparesList() {
        page().goBackToAccountPreferences();
    }

    // ═══════════════════════════════════════════════════════
    //  SHARED HELPERS
    // ═══════════════════════════════════════════════════════

    /** A spare with every field set; the map holds the values as the app shows them once saved. */
    static Map<Field, String> createdSpare(SpareCreatePage page) {
        Map<Field, String> typed = new LinkedHashMap<>();
        typed.put(Field.NAME, freshValue(Field.NAME));
        typed.put(Field.CODE, freshValue(Field.CODE));
        typed.put(Field.UOM, UOM_DEFAULT);
        typed.put(Field.CURRENT_STOCK, freshValue(Field.CURRENT_STOCK));
        typed.put(Field.DESCRIPTION, freshValue(Field.DESCRIPTION));
        page.createSpare(typed);
        Assert.assertTrue(page.recordExists(typed.get(Field.NAME)),
                "The Spare '" + typed.get(Field.NAME) + "' was not found after creating it");
        Map<Field, String> values = new EnumMap<>(Field.class);
        typed.forEach((f, v) -> values.put(f, stored(f, v)));
        return values;
    }

    static String freshValue(Field field) {
        return switch (field) {
            case NAME -> DataGenerator.randomSpareName();
            case CODE -> DataGenerator.randomSpareCode();
            case UOM -> UOM_DEFAULT;
            case CURRENT_STOCK -> DataGenerator.randomStockValue();
            case DESCRIPTION -> DataGenerator.randomSpareDescription();
        };
    }

    /**
     * How the app shows a value once saved: text trimmed, the Spare Code in lower case ("SPP87036" is saved as
     * "spp87036"), a stock as a decimal number ("10" is shown as "10.0"). A stock the app refuses ("-5", "1.2.3")
     * is never saved, so it is kept as typed.
     */
    static String stored(Field field, String typed) {
        return switch (field) {
            case CODE -> typed.trim().toLowerCase(Locale.ROOT);
            case CURRENT_STOCK -> SpareCreatePage.isPlainStock(typed) ? SpareCreatePage.shownStock(typed) : typed.trim();
            default -> typed.trim();
        };
    }

    static Map<Field, String> emptyForm() {
        Map<Field, String> empty = new EnumMap<>(Field.class);
        for (Field f : Field.values()) empty.put(f, "");
        return empty;
    }

    @SuppressWarnings("unchecked")
    static Map<Field, String> values(ScenarioContext context, String key) {
        Object values = context.get(key);
        if (values == null) {
            values = new EnumMap<Field, String>(Field.class);
            context.set(key, values);
        }
        return (Map<Field, String>) values;
    }

    static String saved(ScenarioContext context, Field field) {
        String value = values(context, SAVED).get(field);
        Assert.assertNotNull(value, "No saved " + field.label + " is known in this scenario");
        return value;
    }

    static SpareRow row(ScenarioContext context, String key, String what) {
        Object row = context.get(key);
        Assert.assertNotNull(row, "No " + what + " Spare row was recorded — the search block must run first");
        return (SpareRow) row;
    }

    static String currentRowId(ScenarioContext context) {
        Object row = context.get(ROW_CURRENT);
        return row == null ? null : ((SpareRow) row).id();
    }

    static void startForm(ScenarioContext context, Map<Field, String> loaded) {
        context.set(PENDING, new EnumMap<>(loaded));
        context.set(TYPED, new EnumMap<Field, String>(Field.class));
    }

    static void typeExact(SpareCreatePage page, ScenarioContext context, Field field, String value) {
        String landed = page.typeInto(field, value);
        for (int attempt = 2; attempt <= 3 && !value.equals(landed); attempt++) {
            landed = page.typeInto(field, value);
        }
        if (!value.equals(landed)) {
            throw new IllegalStateException("Entered '" + value + "' into " + field.label + " three times but it holds '" + landed + "'");
        }
        values(context, TYPED).put(field, value);
        values(context, PENDING).put(field, stored(field, value));
    }

    private static Comparator<String> textOrder() {
        Collator collator = Collator.getInstance(Locale.ENGLISH);
        collator.setStrength(Collator.SECONDARY);
        return collator::compare;
    }

    private String searchTerm() {
        String term = context.getString(SEARCH_TERM);
        Assert.assertNotNull(term, "No Spare search term was entered in this scenario");
        return term;
    }

    private List<SpareRow> renderedRowsRequired() {
        List<SpareRow> rows = page().waitForRows(r -> !r.isEmpty(), 10);
        Assert.assertFalse(rows.isEmpty(), "The Spares list renders no rows");
        return rows;
    }

    private int notedCount() {
        Object noted = context.get(COUNT_NOTED);
        Assert.assertNotNull(noted, "The Spare count was never noted in this scenario");
        return (Integer) noted;
    }

    private void assertEveryListed(Function<SpareRow, String> key, String expected, String what) {
        List<SpareRow> rows = page().waitForRows(r -> (!r.isEmpty() && r.stream().allMatch(s -> expected.equals(key.apply(s))))
                || (r.isEmpty() && page().isNoResultsShown()), 12);
        if (rows.isEmpty()) {
            Assert.assertTrue(page().isNoResultsShown(), "The '" + expected + "' filter lists nothing and does not say 'No results found'");
            Assert.assertEquals(page().waitForHeaderCount(n -> n == 0, 5), 0, "The header count of an empty '" + expected + "' filter");
            return;
        }
        for (SpareRow r : rows) {
            Assert.assertEquals(key.apply(r), expected, "A Spare with the wrong " + what + " survived the filter: " + r);
        }
    }

    private <T> void assertOrdered(Function<SpareRow, T> key, Comparator<T> order, String direction, String what) {
        Comparator<T> expectedOrder = "desc".equalsIgnoreCase(direction) ? order.reversed() : order;
        List<SpareRow> rows = page().waitForRows(r -> r.size() >= 2 && isOrdered(keys(r, key), expectedOrder), 12);
        Assert.assertTrue(rows.size() >= 2, "Only " + rows.size() + " Spare row(s) are rendered — an order cannot be judged");
        List<T> actual = keys(rows, key);
        List<T> expected = new ArrayList<>(actual);
        expected.sort(expectedOrder);
        Assert.assertEquals(actual, expected, "Spares are not ordered by " + what + " " + direction + ". Rows: " + rows);
    }

    private static <T> List<T> keys(List<SpareRow> rows, Function<SpareRow, T> key) {
        List<T> out = new ArrayList<>();
        for (SpareRow r : rows) out.add(key.apply(r));
        return out;
    }

    private static <T> boolean isOrdered(List<T> values, Comparator<T> order) {
        for (int i = 1; i < values.size(); i++) {
            if (order.compare(values.get(i - 1), values.get(i)) > 0) return false;
        }
        return true;
    }
}
