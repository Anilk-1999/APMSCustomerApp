package StepDefinitions.configurations.productgroups;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.productgroups.ProductGroupCreatePage;
import pageObject.configurations.productgroups.ProductGroupCreatePage.Field;
import pageObject.configurations.productgroups.ProductGroupCreatePage.GroupRow;
import utilities.DataGenerator;
import utilities.GlobalEntityStore;
import utilities.ScenarioContext;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

public class ProductGroupCreateSteps {

    static final String SAVED        = "PGROUP_SAVED";
    static final String PENDING      = "PGROUP_PENDING";
    static final String TYPED        = "PGROUP_TYPED";
    static final String SHARED       = "PGROUP_SHARED";
    static final String OTHER        = "PGROUP_OTHER";
    static final String ROW_CURRENT  = "PGROUP_ROW_CURRENT";
    static final String ROW_PREVIOUS = "PGROUP_ROW_PREVIOUS";
    static final String COUNT_NOTED  = "PGROUP_COUNT_NOTED";
    static final String SEARCH_TERM  = "PGROUP_SEARCH_TERM";
    static final String NAMED_COUNT  = "PGROUP_COUNT_";

    static final Map<Field, String> SHARED_VALUES = new EnumMap<>(Field.class);

    private static final String FIELD = "(Product Group Name|Product Group Code|Description)";

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private ProductGroupCreatePage page;

    @SuppressWarnings("unused")
    public ProductGroupCreateSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private ProductGroupCreatePage page() {
        if (page == null) page = new ProductGroupCreatePage(driver);
        return page;
    }

    // ═══════════════════════════════════════════════════════
    //  BACKGROUND + SETUP
    // ═══════════════════════════════════════════════════════

    @And("User has already created a Product Group")
    public void userHasAlreadyCreatedAProductGroup() {
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.PRODUCT_GROUP);
        if (name == null || SHARED_VALUES.isEmpty()) {
            Map<Field, String> values = createdGroup(page());
            SHARED_VALUES.clear();
            SHARED_VALUES.putAll(values);
            GlobalEntityStore.setLatestName(GlobalEntityStore.PRODUCT_GROUP, values.get(Field.NAME));
        }
        context.set(SAVED, new EnumMap<>(SHARED_VALUES));
        context.set(SHARED, Boolean.TRUE);
    }

    @Given("another Product Group exists with a known name and code")
    public void anotherProductGroupExistsWithAKnownNameAndCode() {
        context.set(OTHER, createdGroup(page()));
    }

    // ═══════════════════════════════════════════════════════
    //  LIST SCREEN
    // ═══════════════════════════════════════════════════════

    @Then("Product Group list should be displayed")
    public void productGroupListShouldBeDisplayed() {
        Assert.assertTrue(page().isListScreenDisplayed(), "Product Groups list not displayed");
    }

    @And("Product Group header should show the number of groups")
    public void productGroupHeaderShouldShowTheNumberOfGroups() {
        String header = page().headerText();
        Assert.assertNotNull(header, "The Product Groups header is not on screen");
        Assert.assertTrue(header.matches("Product Groups\n[0-9]+\nAll Product Groups Information In The Unit"),
                "The Product Groups header does not read 'Product Groups / <count> / All Product Groups Information In The Unit': " + header);
        int rendered = page().renderedRows().size();
        Assert.assertTrue(rendered > 0, "The Product Groups list renders no rows");
        Assert.assertTrue(page().headerCount() >= rendered,
                "The header counts " + page().headerCount() + " groups but " + rendered + " rows are rendered");
    }

    @And("every rendered Product Group row should show an id and a status")
    public void everyRenderedProductGroupRowShouldShowAnIdAndAStatus() {
        List<GroupRow> rows = page().waitForRows(r -> !r.isEmpty(), 10);
        Assert.assertFalse(rows.isEmpty(), "The Product Groups list renders no rows");
        for (GroupRow r : rows) {
            Assert.assertTrue(r.hasIdAndStatus(), "A Product Group row is missing its id or status: " + r);
        }
    }

    @And("^(Search|Add|Sort|Filter) button should be visible in Product Group list$")
    public void buttonShouldBeVisibleInProductGroupList(String which) {
        Assert.assertTrue(page().isListButtonVisible(which), which + " button not visible on the Product Groups list");
    }

    @When("User clicks on {string} button in Product Group list screen")
    public void userClicksAddButtonInProductGroupListScreen(String label) {
        page().clickAddButton();
        startForm(context, new EnumMap<>(Map.of(Field.NAME, "", Field.CODE, "", Field.DESCRIPTION, "")));
    }

    @When("User clicks on {string} button multiple times quickly in Product Group list screen")
    public void userClicksAddButtonMultipleTimesQuickly(String label) {
        page().clickAddButtonTwiceQuickly();
        startForm(context, new EnumMap<>(Map.of(Field.NAME, "", Field.CODE, "", Field.DESCRIPTION, "")));
    }

    @Then("exactly one Add Product Group popup should be open")
    public void exactlyOneAddNewProductGroupPopupShouldBeOpen() {
        Assert.assertEquals(page().addPopupCount(), 1, "Add Product Group popups open");
    }

    @Then("User should return to Product Group list screen")
    public void userShouldReturnToProductGroupListScreen() {
        Assert.assertTrue(page().verifyReturnedToList(), "Not on the Product Groups list screen");
    }

    @When("User notes the Product Group count")
    public void userNotesTheProductGroupCount() {
        int count = page().settledCount();
        Assert.assertTrue(count >= 0, "The Product Groups header shows no count");
        context.set(COUNT_NOTED, count);
    }

    @And("Product Group count should increase by 1")
    public void productGroupCountShouldIncreaseBy1() {
        int expected = notedCount() + 1;
        Assert.assertEquals(page().waitForHeaderCount(n -> n == expected, 15), expected,
                "The Product Group count did not rise by exactly one");
    }

    @And("Product Group count should be unchanged")
    public void productGroupCountShouldBeUnchanged() {
        int expected = notedCount();
        Assert.assertEquals(page().waitForHeaderCount(n -> n == expected, 10), expected, "The Product Group count changed");
    }

    // ═══════════════════════════════════════════════════════
    //  SEARCH RESULTS + ROW CONTENT
    // ═══════════════════════════════════════════════════════

    @And("User enters newly created Product Group Name")
    public void userEntersNewlyCreatedProductGroupName() {
        String name = saved(context, Field.NAME);
        page().enterSearchText(name);
        context.set(SEARCH_TERM, name);
    }

    @And("User enters the discarded Product Group Name")
    public void userEntersTheDiscardedProductGroupName() {
        String discarded = values(context, PENDING).get(Field.NAME);
        Assert.assertNotNull(discarded, "No Product Group Name was typed in this scenario");
        Assert.assertFalse(discarded.isEmpty(), "No Product Group Name was typed in this scenario");
        page().enterSearchText(discarded);
        context.set(SEARCH_TERM, discarded);
    }

    @Then("system should display matching Product Groups")
    public void systemShouldDisplayMatchingProductGroups() {
        String term = context.getString(SEARCH_TERM).toLowerCase();
        List<GroupRow> rows = page().waitForRows(r -> !r.isEmpty()
                && r.stream().allMatch(g -> g.name().toLowerCase().contains(term)), 15);
        Assert.assertFalse(rows.isEmpty(), "No Product Groups were listed for the search '" + term + "'");
        for (GroupRow r : rows) {
            Assert.assertTrue(r.name().toLowerCase().contains(term),
                    "Search '" + term + "' listed a Product Group that does not match it: " + r);
        }
    }

    @And("User verifies Product Group appears in list")
    public void userVerifiesProductGroupAppearsInList() {
        String name = saved(context, Field.NAME);
        String knownId = context.get(ROW_CURRENT) == null ? null : ((GroupRow) context.get(ROW_CURRENT)).id();
        List<GroupRow> rows = page().waitForRows(r -> r.stream().anyMatch(g -> name.equals(g.name())
                && (knownId == null || knownId.equals(g.id()))), 15);
        GroupRow found = rows.stream().filter(g -> name.equals(g.name()) && (knownId == null || knownId.equals(g.id())))
                .findFirst().orElse(null);
        Assert.assertNotNull(found, "Product Group '" + name + "'" + (knownId == null ? "" : " " + knownId)
                + " is not in the list. Listed: " + rows);
        Assert.assertTrue(found.hasIdAndStatus(), "The Product Group row is missing its id or status: " + found);
        if (context.get(ROW_CURRENT) != null) context.set(ROW_PREVIOUS, context.get(ROW_CURRENT));
        context.set(ROW_CURRENT, found);
        if (Boolean.TRUE.equals(context.get(SHARED))) {
            GlobalEntityStore.setLatestName(GlobalEntityStore.PRODUCT_GROUP, name);
        }
    }

    @Then("no Product Group should be listed")
    public void noProductGroupShouldBeListed() {
        Assert.assertTrue(page().isSearchOpen(), "The list search is not open, so an empty list proves nothing");
        List<GroupRow> rows = page().waitForRows(List::isEmpty, 10);
        Assert.assertTrue(rows.isEmpty(), "Product Groups are listed for '" + context.getString(SEARCH_TERM) + "': " + rows);
        Assert.assertEquals(page().waitForHeaderCount(n -> n == 0, 8), 0, "The header count for an empty search");
        Assert.assertTrue(page().isNoResultsShown(), "The empty search does not say 'No results found'");
    }

    @And("exactly {int} Product Groups should be listed with the entered name, each with its own ID")
    public void exactlyProductGroupsShouldBeListedWithTheEnteredName(int count) {
        String name = saved(context, Field.NAME);
        List<GroupRow> rows = page().waitForRows(r -> r.stream().filter(g -> name.equals(g.name())).count() == count, 10);
        List<GroupRow> named = rows.stream().filter(g -> name.equals(g.name())).toList();
        Assert.assertEquals(named.size(), count, "Product Groups named '" + name + "': " + rows);
        Assert.assertEquals(named.stream().map(GroupRow::id).distinct().count(), (long) count,
                "Product Groups named '" + name + "' do not each have their own ID: " + named);
    }

    @And("Product Group row should show Status {string}")
    public void productGroupRowShouldShowStatus(String status) {
        Assert.assertEquals(row(context, ROW_CURRENT, "current").status(), status, "Product Group row Status");
    }

    @And("Product Group row should show the saved Product Group Code")
    public void productGroupRowShouldShowTheSavedCode() {
        Assert.assertEquals(row(context, ROW_CURRENT, "current").code(), saved(context, Field.CODE), "Product Group row Code");
    }

    @And("Product Group row should show the saved Description")
    public void productGroupRowShouldShowTheSavedDescription() {
        Assert.assertEquals(row(context, ROW_CURRENT, "current").description(), saved(context, Field.DESCRIPTION),
                "Product Group row Description");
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

    @When("^User enters a valid " + FIELD + "$")
    public void userEntersAValidValue(String field) {
        Field f = Field.of(field);
        typeExact(page(), context, f, freshValue(f));
    }

    @When("^User enters " + FIELD + " with special characters$")
    public void userEntersValueWithSpecialCharacters(String field) {
        Field f = Field.of(field);
        String special = switch (f) {
            case NAME -> DataGenerator.randomProductGroupName() + "@#$&*";
            case CODE -> DataGenerator.randomProductGroupCode() + "-_@#";
            case DESCRIPTION -> DataGenerator.randomProductGroupDescription() + " @#$&*()";
        };
        typeExact(page(), context, f, special);
    }

    @When("^User enters " + FIELD + " with leading and trailing spaces$")
    public void userEntersValueWithLeadingAndTrailingSpaces(String field) {
        Field f = Field.of(field);
        typeExact(page(), context, f, "  " + freshValue(f) + "  ");
    }

    @When("^User enters only spaces in " + FIELD + "$")
    public void userEntersOnlySpacesIn(String field) {
        typeExact(page(), context, Field.of(field), "     ");
    }

    @When("User enters the name of the other Product Group")
    public void userEntersTheNameOfTheOtherProductGroup() {
        typeExact(page(), context, Field.NAME, values(context, OTHER).get(Field.NAME));
    }

    @When("User enters the code of the other Product Group")
    public void userEntersTheCodeOfTheOtherProductGroup() {
        typeExact(page(), context, Field.CODE, values(context, OTHER).get(Field.CODE));
    }

    @When("^User types a (\\d+)-character " + FIELD + "$")
    public void userTypesALongValue(int length, String field) {
        Field f = Field.of(field);
        String prefix = freshValue(f) + "_";
        Assert.assertTrue(prefix.length() < length, "A " + length + "-character value cannot start with '" + prefix + "'");
        String value = prefix + "X".repeat(length - prefix.length());
        String landed = page().typeInto(f, value);
        values(context, TYPED).put(f, value);
        values(context, PENDING).put(f, landed.trim());
    }

    @Then("^" + FIELD + " field should hold exactly (\\d+) characters$")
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
        Assert.assertNotNull(typed, "Nothing was typed into " + field + " in this scenario");
        Assert.assertEquals(page().value(f), typed, field + " field");
    }

    @Then("^" + FIELD + " field should show \"([^\"]*)\"$")
    public void fieldShouldShow(String field, String expected) {
        Assert.assertEquals(page().waitForHint(Field.of(field), expected::equals, 8), expected, field + " hint after Submit");
    }

    @When("^User clears " + FIELD + "$")
    public void userClears(String field) {
        Field f = Field.of(field);
        page().clear(f);
        values(context, TYPED).put(f, "");
        values(context, PENDING).put(f, "");
    }

    @And("Product Group popup should offer no Status control")
    public void productGroupPopupShouldOfferNoStatusControl() {
        Assert.assertTrue(page().isAnyPopupOpen(), "No Product Group popup is open");
        Assert.assertFalse(page().offersStatusControl(), "The Product Group popup offers a Status control");
    }

    @And("Product Group popup button should read {string}")
    public void productGroupPopupButtonShouldRead(String caption) {
        Assert.assertEquals(page().formButtonCaption(), caption, "Product Group popup button");
    }

    @And("Close \"X\" button should be visible in Product Group popup")
    public void closeButtonShouldBeVisibleInProductGroupPopup() {
        Assert.assertTrue(page().isCloseButtonVisible(), "The popup's Close X is not visible");
    }

    @And("Product Group ID in the popup should match the Product Group row")
    public void productGroupIdInThePopupShouldMatchTheRow() {
        Assert.assertEquals(page().popupGroupId(), row(context, ROW_CURRENT, "current").id(), "Product Group ID in the popup");
    }

    @And("the Product Group popup should show the saved Name, Code and Description")
    public void theProductGroupPopupShouldShowTheSavedValues() {
        assertPopupShows(page(), values(context, SAVED), "the saved record");
    }

    // ═══════════════════════════════════════════════════════
    //  SUBMIT / CLOSE / BANNERS
    // ═══════════════════════════════════════════════════════

    @When("User clicks Submit button in Product Group popup")
    public void userClicksSubmitButtonInProductGroupPopup() {
        page().clickSubmitButton();
    }

    @When("User clicks Submit button multiple times in Product Group popup")
    public void userClicksSubmitButtonMultipleTimesInProductGroupPopup() {
        page().clickSubmitButtonMultipleTimes();
    }

    @Then("Product Group should be created successfully")
    public void productGroupShouldBeCreatedSuccessfully() {
        Assert.assertTrue(page().waitForCreateSuccess(30),
                "Product Group was not created — the Add popup is still open or the list never returned");
        context.set(SAVED, new EnumMap<>(values(context, PENDING)));
        context.set(SHARED, Boolean.FALSE);
        context.set(ROW_CURRENT, null);
        context.set(ROW_PREVIOUS, null);
    }

    @Then("the Product Group banner should read {string}")
    public void theProductGroupBannerShouldRead(String message) {
        String missing = page().bannerMissing(message, 8);
        Assert.assertNull(missing, "Product Group: the banner '" + message + "' did not appear. On screen meanwhile: " + missing);
    }

    @When("User clicks Close \"X\" button in Product Group popup")
    public void userClicksCloseButtonInProductGroupPopup() {
        page().clickCloseButton();
    }

    @Then("Product Group popup should be closed")
    public void productGroupPopupShouldBeClosed() {
        boolean closed = page().waitForAllPopupsClosed(10);
        Assert.assertTrue(closed, page().isExitAlertPresentNow()
                ? "The Confirmation Alert appeared instead of the popup closing"
                : "A Product Group popup is still open");
    }

    @And("Product Group popup should still be displayed")
    public void productGroupPopupShouldStillBeDisplayed() {
        Assert.assertTrue(page().isAnyPopupOpen(), "The Product Group popup closed even though the save was rejected");
    }

    // ═══════════════════════════════════════════════════════
    //  EXIT CONFIRMATION
    // ═══════════════════════════════════════════════════════

    @Then("exit Confirmation Alert should be displayed for Product Group")
    public void exitConfirmationAlertShouldBeDisplayedForProductGroup() {
        Assert.assertTrue(page().isExitAlertDisplayed(5), "The exit Confirmation Alert did not appear");
        Assert.assertTrue(page().isExitAlertMessageShown(), "The Confirmation Alert does not carry the exit warning");
    }

    @When("User clicks \"Yes, Exit\" on the Product Group Confirmation Alert")
    public void userClicksYesExitOnTheProductGroupConfirmationAlert() {
        page().confirmExit();
    }

    @When("User dismisses the Product Group Confirmation Alert")
    public void userDismissesTheProductGroupConfirmationAlert() {
        page().dismissExitAlert();
    }

    @Then("the Product Group Confirmation Alert should be closed")
    public void theProductGroupConfirmationAlertShouldBeClosed() {
        Assert.assertTrue(page().waitForExitAlertGone(5), "The Confirmation Alert is still open");
    }

    // ═══════════════════════════════════════════════════════
    //  OPENING A RECORD
    // ═══════════════════════════════════════════════════════

    @When("User clicks on the Product Group record")
    public void userClicksOnTheProductGroupRecord() {
        page().clickRecord(saved(context, Field.NAME), currentRowId(context));
    }

    // ═══════════════════════════════════════════════════════
    //  SORT
    // ═══════════════════════════════════════════════════════

    @When("User clicks the Sort button on the Product Groups list")
    public void userClicksTheSortButtonOnTheProductGroupsList() {
        page().openSortPopup();
    }

    @Then("Product Group Sort popup should be displayed")
    public void productGroupSortPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isSortPopupDisplayed(), "The Product Group Sort popup is not open");
    }

    @And("Product Group Sort popup should offer {string}")
    public void productGroupSortPopupShouldOffer(String option) {
        Assert.assertTrue(page().isSortOptionOffered(option),
                "The Product Group Sort popup does not offer '" + option + "' with Asc and Desc");
    }

    @When("User closes the Product Group Sort popup with its X")
    public void userClosesTheProductGroupSortPopupWithItsX() {
        page().closeSortOrFilterPopup();
    }

    @Then("Product Group Sort popup should be closed")
    public void productGroupSortPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForSortPopupClosed(8), "The Product Group Sort popup is still open");
    }

    @When("User chooses {string} {string} in the Product Group Sort popup")
    public void userChoosesInTheProductGroupSortPopup(String option, String direction) {
        page().chooseSort(option, direction);
    }

    @And("User applies the Product Group Sort")
    public void userAppliesTheProductGroupSort() {
        page().applySort();
    }

    @And("Product Groups should be ordered by name {string}")
    public void productGroupsShouldBeOrderedByName(String direction) {
        assertOrdered(GroupRow::name, nameOrder(), direction, "name");
    }

    @And("Product Groups should be ordered by id {string}")
    public void productGroupsShouldBeOrderedById(String direction) {
        assertOrdered(GroupRow::idNumber, Comparator.naturalOrder(), direction, "id");
    }

    // ═══════════════════════════════════════════════════════
    //  FILTER
    // ═══════════════════════════════════════════════════════

    @When("User clicks the Filter button on the Product Groups list")
    public void userClicksTheFilterButtonOnTheProductGroupsList() {
        page().openFilterPopup();
    }

    @Then("Product Group Filter popup should be displayed")
    public void productGroupFilterPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isFilterPopupDisplayed(), "The Product Group Filter popup is not open");
    }

    @And("Product Group Filter popup should offer {string} under {string}")
    public void productGroupFilterPopupShouldOfferUnder(String chip, String group) {
        Assert.assertTrue(page().isFilterChipUnderGroup(chip, group),
                "The Product Group Filter popup does not offer '" + chip + "' under '" + group + "'");
    }

    @And("Product Group Filter popup should offer exactly {int} chips")
    public void productGroupFilterPopupShouldOfferExactlyChips(int count) {
        Assert.assertEquals(page().filterChipCount(), count, "Filter chips in the Product Group Filter popup");
    }

    @When("User closes the Product Group Filter popup with its X")
    public void userClosesTheProductGroupFilterPopupWithItsX() {
        page().closeSortOrFilterPopup();
    }

    @Then("Product Group Filter popup should be closed")
    public void productGroupFilterPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForFilterPopupClosed(8), "The Product Group Filter popup is still open");
    }

    @When("User selects the {string} Product Group filter chip")
    public void userSelectsTheProductGroupFilterChip(String chip) {
        page().selectFilterChip(chip);
    }

    @And("User applies the Product Group Filter")
    public void userAppliesTheProductGroupFilter() {
        page().applyFilter();
    }

    @And("every listed Product Group should have Status {string}")
    public void everyListedProductGroupShouldHaveStatus(String status) {
        List<GroupRow> rows = page().waitForRows(r -> (!r.isEmpty() && r.stream().allMatch(g -> status.equals(g.status())))
                || (r.isEmpty() && page().isNoResultsShown()), 12);
        if (rows.isEmpty()) {
            Assert.assertTrue(page().isNoResultsShown(), "The '" + status + "' filter lists nothing and does not say 'No results found'");
            Assert.assertEquals(page().waitForHeaderCount(n -> n == 0, 5), 0, "The header count of an empty '" + status + "' filter");
            return;
        }
        for (GroupRow r : rows) {
            Assert.assertEquals(r.status(), status, "A Product Group with the wrong Status survived the filter: " + r);
        }
    }

    @And("User notes the filtered Product Group count as {string}")
    public void userNotesTheFilteredProductGroupCountAs(String label) {
        int total = notedCount();
        int count = page().waitForHeaderCount(n -> n >= 0 && n != total, 6);
        Assert.assertTrue(count >= 0, "The Product Groups header shows no count after filtering");
        context.set(NAMED_COUNT + label, count);
    }

    @And("the {string} and {string} Product Group counts should add up to the noted count")
    public void theProductGroupCountsShouldAddUpToTheNotedCount(String first, String second) {
        Object a = context.get(NAMED_COUNT + first);
        Object b = context.get(NAMED_COUNT + second);
        Assert.assertNotNull(a, "No '" + first + "' count was noted");
        Assert.assertNotNull(b, "No '" + second + "' count was noted");
        Assert.assertEquals((int) (Integer) a + (Integer) b, notedCount(),
                "'" + first + "' (" + a + ") plus '" + second + "' (" + b + ") Product Groups");
    }

    // ═══════════════════════════════════════════════════════
    //  LIST SEARCH
    // ═══════════════════════════════════════════════════════

    @And("User enters the Product Group search term {string}")
    public void userEntersTheProductGroupSearchTerm(String which) {
        String term = switch (which) {
            case "the exact name"             -> saved(context, Field.NAME);
            case "a partial name"             -> saved(context, Field.NAME).substring(0, saved(context, Field.NAME).length() - 2);
            case "the name in upper case"     -> saved(context, Field.NAME).toUpperCase();
            case "the name in lower case"     -> saved(context, Field.NAME).toLowerCase();
            case "a name that does not exist" -> "NoSuchGroup" + (System.currentTimeMillis() % 100000);
            default -> throw new IllegalArgumentException("Unknown Product Group search term: " + which);
        };
        page().enterSearchText(term);
        context.set(SEARCH_TERM, term);
    }

    @Then("Product Group search results should be {string}")
    public void productGroupSearchResultsShouldBe(String result) {
        String term = context.getString(SEARCH_TERM);
        Assert.assertNotNull(term, "No Product Group search term was entered in this scenario");
        switch (result) {
            case "the Product Group listed" -> {
                String name = saved(context, Field.NAME);
                String lower = term.toLowerCase();
                List<GroupRow> rows = page().waitForRows(r -> r.stream().anyMatch(g -> name.equals(g.name()))
                        && r.stream().allMatch(g -> g.name().toLowerCase().contains(lower)), 15);
                Assert.assertTrue(rows.stream().anyMatch(g -> name.equals(g.name())),
                        "Searching '" + term + "' did not list '" + name + "'. Listed: " + rows);
                for (GroupRow r : rows) {
                    Assert.assertTrue(r.name().toLowerCase().contains(lower),
                            "Searching '" + term + "' listed a Product Group that does not match it: " + r);
                }
            }
            case "no Product Groups listed" -> noProductGroupShouldBeListed();
            default -> throw new IllegalArgumentException("Unknown Product Group search result: " + result);
        }
    }

    @And("the Product Group header should count exactly the listed groups")
    public void theProductGroupHeaderShouldCountExactlyTheListedGroups() {
        List<GroupRow> rows = page().renderedRows();
        Assert.assertFalse(rows.isEmpty(), "The search lists no Product Groups");
        Assert.assertEquals(page().waitForHeaderCount(n -> n == rows.size(), 8), rows.size(),
                "The header count while searching vs the listed groups " + rows);
    }

    // ═══════════════════════════════════════════════════════
    //  LIST NAVIGATION
    // ═══════════════════════════════════════════════════════

    @When("User goes back to Account Preferences from the Product Groups list")
    public void userGoesBackToAccountPreferencesFromTheProductGroupsList() {
        page().goBackToAccountPreferences();
    }

    // ═══════════════════════════════════════════════════════
    //  SHARED HELPERS
    // ═══════════════════════════════════════════════════════

    static Map<Field, String> createdGroup(ProductGroupCreatePage page) {
        Map<Field, String> values = new EnumMap<>(Field.class);
        for (Field f : Field.values()) values.put(f, freshValue(f));
        page.createGroup(values.get(Field.NAME), values.get(Field.CODE), values.get(Field.DESCRIPTION));
        Assert.assertTrue(page.recordExists(values.get(Field.NAME)),
                "The Product Group '" + values.get(Field.NAME) + "' was not found after creating it");
        return values;
    }

    static String freshValue(Field field) {
        return switch (field) {
            case NAME -> DataGenerator.randomProductGroupName();
            case CODE -> DataGenerator.randomProductGroupCode();
            case DESCRIPTION -> DataGenerator.randomProductGroupDescription();
        };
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

    static GroupRow row(ScenarioContext context, String key, String what) {
        Object row = context.get(key);
        Assert.assertNotNull(row, "No " + what + " Product Group row was recorded — the search block must run first");
        return (GroupRow) row;
    }

    static String currentRowId(ScenarioContext context) {
        Object row = context.get(ROW_CURRENT);
        return row == null ? null : ((GroupRow) row).id();
    }

    static void startForm(ScenarioContext context, Map<Field, String> loaded) {
        context.set(PENDING, new EnumMap<>(loaded));
        context.set(TYPED, new EnumMap<Field, String>(Field.class));
    }

    static void typeExact(ProductGroupCreatePage page, ScenarioContext context, Field field, String value) {
        String landed = page.typeInto(field, value);
        for (int attempt = 2; attempt <= 3 && !value.equals(landed); attempt++) {
            landed = page.typeInto(field, value);
        }
        if (!value.equals(landed)) {
            throw new IllegalStateException("Typed '" + value + "' into " + field.label + " three times but it holds '" + landed + "'");
        }
        values(context, TYPED).put(field, value);
        values(context, PENDING).put(field, value.trim());
    }

    static void assertPopupShows(ProductGroupCreatePage page, Map<Field, String> expected, String what) {
        for (Field f : Field.values()) {
            Assert.assertNotNull(expected.get(f), "No " + f.label + " is known for " + what);
            Assert.assertEquals(page.value(f), expected.get(f), f.label + " in the popup vs " + what);
        }
    }

    private static Comparator<String> nameOrder() {
        Collator collator = Collator.getInstance(Locale.ENGLISH);
        collator.setStrength(Collator.SECONDARY);
        return collator::compare;
    }

    private int notedCount() {
        Object noted = context.get(COUNT_NOTED);
        Assert.assertNotNull(noted, "The Product Group count was never noted in this scenario");
        return (Integer) noted;
    }

    private <T> void assertOrdered(Function<GroupRow, T> key, Comparator<T> order, String direction, String what) {
        Comparator<T> expectedOrder = "desc".equalsIgnoreCase(direction) ? order.reversed() : order;
        List<GroupRow> rows = page().waitForRows(r -> r.size() >= 2 && isOrdered(keys(r, key), expectedOrder), 12);
        Assert.assertTrue(rows.size() >= 2, "Only " + rows.size() + " Product Group row(s) are rendered — an order cannot be judged");
        List<T> actual = keys(rows, key);
        List<T> expected = new ArrayList<>(actual);
        expected.sort(expectedOrder);
        Assert.assertEquals(actual, expected, "Product Groups are not ordered by " + what + " " + direction + ". Rows: " + rows);
    }

    private static <T> List<T> keys(List<GroupRow> rows, Function<GroupRow, T> key) {
        List<T> out = new ArrayList<>();
        for (GroupRow r : rows) out.add(key.apply(r));
        return out;
    }

    private static <T> boolean isOrdered(List<T> values, Comparator<T> order) {
        for (int i = 1; i < values.size(); i++) {
            if (order.compare(values.get(i - 1), values.get(i)) > 0) return false;
        }
        return true;
    }
}
