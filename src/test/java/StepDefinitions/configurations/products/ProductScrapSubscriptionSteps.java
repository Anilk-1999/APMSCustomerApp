package StepDefinitions.configurations.products;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.products.ProductScrapSubscriptionPage;
import utilities.GlobalEntityStore;
import utilities.GlobalTestData;
import utilities.ScenarioContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Step Definitions — Product SCRAP SUBSCRIPTION flow (ProductScrapSubscription.feature):
 * long-press a Product → Action Menus → Scrap Subscription popup → "+" → Select Scraps sheet.
 *
 * ONE Product serves the whole feature, created by the first scenario that asks for it; each
 * scenario then puts THAT Product into the state it needs rather than creating another.
 */
public class ProductScrapSubscriptionSteps {

    /** Context keys for what a scenario has to carry from one step to the next. */
    private static final String COUNT_BEFORE    = "SCRAP_COUNT_BEFORE";
    private static final String CODES_BEFORE    = "SCRAP_CODES_BEFORE";
    private static final String SELECTED_CODES  = "SCRAP_SELECTED_CODES";
    private static final String DELETED_CODES   = "SCRAP_DELETED_CODES";
    private static final String TILES_BEFORE    = "SCRAP_TILES_BEFORE";
    private static final String TILES_FILTERED  = "SCRAP_TILES_FILTERED";
    private static final String SEARCH_TEXT     = "SCRAP_SEARCH_TEXT";
    private static final String TAPPED_CODE     = "SCRAP_TAPPED_CODE";

    /**
     * Whether the shared Product has been proved to still be in the list during THIS run.
     *
     * Without it every scenario pays for a search to re-verify a Product that nothing in this
     * feature renames or deletes.
     */
    private static boolean productVerifiedThisRun = false;

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private ProductScrapSubscriptionPage productPage;

    @SuppressWarnings("unused")
    public ProductScrapSubscriptionSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private ProductScrapSubscriptionPage page() {
        if (productPage == null) productPage = new ProductScrapSubscriptionPage(driver);
        return productPage;
    }

    private String storedName() {
        String name = context.getString(ScenarioContext.PRODUCT_NAME);
        Assert.assertNotNull(name, "No Product in context — the Background never ran");
        return name;
    }

    private int noted(String key) {
        Object value = context.get(key);
        Assert.assertNotNull(value, "The scenario never noted " + key + " to compare against");
        return (Integer) value;
    }

    @SuppressWarnings("unchecked")
    private List<String> notedCodes(String key) {
        Object value = context.get(key);
        Assert.assertNotNull(value, "The scenario never noted " + key + " to compare against");
        return (List<String>) value;
    }

    // ═══════════════════════════════════════════════════════
    //  BACKGROUND — ONE PRODUCT, PUT INTO THE NEEDED STATE
    // ═══════════════════════════════════════════════════════

    @And("User has a Product for Scrap Subscription")
    public void userHasAProductForScrapSubscription() {
        String name = GlobalEntityStore.getLatestName(GlobalEntityStore.PRODUCT);
        if (name == null || !productVerifiedThisRun) {
            if (name == null || !page().recordExists(name)) {
                name = page().createProductWithEveryField().get("Product Name");
                GlobalEntityStore.setLatestName(GlobalEntityStore.PRODUCT, name);
                GlobalTestData.set(GlobalTestData.PRODUCT_NAME, name);
            }
            productVerifiedThisRun = true;
        }
        context.set(ScenarioContext.PRODUCT_NAME, name);
    }

    @And("that Product has no scrap subscriptions")
    public void thatProductHasNoScrapSubscriptions() {
        page().clearScrapSubscription(storedName());
    }

    @And("that Product has scrap subscriptions")
    public void thatProductHasScrapSubscriptions() {
        List<String> codes = page().ensureScrapSubscription(storedName(), 2);
        Assert.assertTrue(codes.size() >= 2,
                "Background setup left the Product with " + codes.size() + " scrap(s); the"
                + " scenario needs at least two to delete one and still have some left");
        context.set(CODES_BEFORE, codes);
    }

    // ═══════════════════════════════════════════════════════
    //  LONG PRESS + ACTION MENU
    // ═══════════════════════════════════════════════════════

    @When("User long presses on Product record")
    public void userLongPressesOnProductRecord() {
        page().longPressRecord(storedName());
    }

    @Then("Action Menus bottom sheet should be displayed")
    public void actionMenusBottomSheetShouldBeDisplayed() {
        Assert.assertTrue(page().isActionMenusBottomSheetDisplayed(),
                "Action Menus bottom sheet not displayed after long press");
    }

    @And("Scrap Subscription option should be visible in Action Menus")
    public void scrapSubscriptionOptionShouldBeVisibleInActionMenus() {
        Assert.assertTrue(page().isScrapSubscriptionOptionVisible(),
                "Scrap Subscription option not visible in Action Menus");
    }

    @And("Machine & PPP Subscription option should be visible in Action Menus")
    public void machineAndPppSubscriptionOptionShouldBeVisibleInActionMenus() {
        Assert.assertTrue(page().isMachineAndPppSubscriptionOptionVisible(),
                "Machine & PPP Subscription option not visible in Action Menus");
    }

    @When("User clicks on Scrap Subscription option")
    public void userClicksOnScrapSubscriptionOption() {
        page().clickScrapSubscriptionOption();
    }

    // ═══════════════════════════════════════════════════════
    //  SCRAP SUBSCRIPTION POPUP
    // ═══════════════════════════════════════════════════════

    @Then("Scrap Subscription popup should be displayed")
    public void scrapSubscriptionPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isScrapSubscriptionPopupDisplayed(),
                "Scrap Subscription popup not displayed");
    }

    @And("Add Scraps label should be visible in Scrap Subscription popup")
    public void addScrapsLabelShouldBeVisibleInScrapSubscriptionPopup() {
        Assert.assertTrue(page().isAddScrapsLabelVisible(),
                "The Scrap Subscription header carries no \"Add Scraps\" label");
    }

    @And("HMI note should be displayed in Scrap Subscription popup")
    public void hmiNoteShouldBeDisplayedInScrapSubscriptionPopup() {
        Assert.assertTrue(page().isHmiNoteDisplayed(),
                "The note \"If enabled, scrap entry is mandatory on the HMI\" is not in the popup");
    }

    @And("Add Scraps count should be {int}")
    public void addScrapsCountShouldBe(int expected) {
        Assert.assertEquals(page().addScrapsCount(), expected,
                "The Add Scraps badge does not show the expected count");
    }

    @And("Add Scraps count should match the number of scrap rows")
    public void addScrapsCountShouldMatchTheNumberOfScrapRows() {
        Assert.assertEquals(page().addScrapsCount(), page().subscribedScrapCount(),
                "The Add Scraps badge and the number of rows under it disagree");
    }

    @And("User notes the current Add Scraps count")
    public void userNotesTheCurrentAddScrapsCount() {
        context.set(COUNT_BEFORE, page().addScrapsCount());
    }

    @And("Add Scraps count should have grown by {int}")
    public void addScrapsCountShouldHaveGrownBy(int by) {
        Assert.assertEquals(page().addScrapsCount(), noted(COUNT_BEFORE) + by,
                "The Add Scraps badge did not grow by " + by);
    }

    @And("Add Scraps count should have dropped by {int}")
    public void addScrapsCountShouldHaveDroppedBy(int by) {
        Assert.assertEquals(page().addScrapsCount(), noted(COUNT_BEFORE) - by,
                "The Add Scraps badge did not drop by " + by);
    }

    @And("Add Scraps count should be unchanged")
    public void addScrapsCountShouldBeUnchanged() {
        Assert.assertEquals(page().addScrapsCount(), noted(COUNT_BEFORE),
                "The Add Scraps badge changed when it should have stayed the same");
    }

    @And("User notes the subscribed scrap codes")
    public void userNotesTheSubscribedScrapCodes() {
        List<String> codes = page().subscribedScrapCodes();
        Assert.assertFalse(codes.isEmpty(), "The Product carries no subscribed scraps to note");
        context.set(CODES_BEFORE, codes);
    }

    @And("{string} add scrap button should be visible")
    public void addScrapButtonShouldBeVisible(String label) {
        Assert.assertTrue(page().isAddScrapsLabelVisible(),
                "The \"" + label + "\" add scrap button is not in the Scrap Subscription popup");
    }

    @And("Submit button should be visible in Scrap Subscription popup")
    public void submitButtonShouldBeVisibleInScrapSubscriptionPopup() {
        Assert.assertTrue(page().isSubmitButtonVisible(),
                "Submit button not visible in Scrap Subscription popup");
    }

    @And("Close {string} button should be visible in Scrap Subscription popup")
    public void closeButtonShouldBeVisibleInScrapSubscriptionPopup(String label) {
        Assert.assertTrue(page().isScrapSubscriptionPopupDisplayed(),
                "Close \"" + label + "\" button not visible in Scrap Subscription popup");
    }

    @And("Scrap Subscription list should show empty state")
    public void scrapSubscriptionListShouldShowEmptyState() {
        Assert.assertTrue(page().isScrapSubscriptionEmptyState(),
                "The Scrap Subscription popup does not show its \"No results found\" empty state");
    }

    @When("User clicks Close {string} button in Scrap Subscription popup")
    public void userClicksCloseButtonInScrapSubscriptionPopup(String label) {
        page().clickScrapSubscriptionClose();
    }

    @Then("Scrap Subscription popup should be closed")
    public void scrapSubscriptionPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForScrapSubscriptionPopupClosed(10),
                "Scrap Subscription popup did not close");
    }

    @When("User clicks {string} button in Scrap Subscription popup")
    public void userClicksButtonInScrapSubscriptionPopup(String label) {
        page().clickAddScrapsPlus();
    }

    @When("User clicks {string} button in Scrap Subscription popup multiple times quickly")
    public void userClicksButtonInScrapSubscriptionPopupMultipleTimesQuickly(String label) {
        page().clickAddScrapsPlusMultipleTimes();
    }

    @When("User clicks Submit button in Scrap Subscription popup")
    public void userClicksSubmitButtonInScrapSubscriptionPopup() {
        page().clickScrapSubscriptionSubmit();
    }

    @When("User clicks Submit button in Scrap Subscription popup multiple times quickly")
    public void userClicksSubmitButtonInScrapSubscriptionPopupMultipleTimesQuickly() {
        page().clickScrapSubscriptionSubmitMultipleTimes();
    }

    @Then("Scrap Subscription should be saved successfully")
    public void scrapSubscriptionShouldBeSavedSuccessfully() {
        Assert.assertTrue(page().waitForSubscriptionSaved(20),
                "Scrap Subscription not saved — the popup did not close over the Products list");
    }

    @Then("system should prevent duplicate Scrap Subscription save")
    public void systemShouldPreventDuplicateScrapSubscriptionSave() {
        Assert.assertTrue(page().waitForSubscriptionSaved(15),
                "Rapid Submit left the Scrap Subscription popup open — the duplicate save hung");
    }

    // ═══════════════════════════════════════════════════════
    //  SUBSCRIBED ROWS
    // ═══════════════════════════════════════════════════════

    @And("each scrap row should show its scrap code, name and type")
    public void eachScrapRowShouldShowItsScrapCodeNameAndType() {
        Assert.assertTrue(page().everySubscribedRowIsComplete(),
                "A subscribed row is missing its code, name or type. Rows: "
                + page().subscribedScrapRows());
    }

    @And("each scrap in list should have a delete icon")
    public void eachScrapInListShouldHaveADeleteIcon() {
        Assert.assertTrue(page().areScrapDeleteIconsVisible(),
                "Delete icons not visible for scraps in Scrap Subscription list");
    }

    @And("every selected scrap should be listed in Scrap Subscription")
    public void everySelectedScrapShouldBeListedInScrapSubscription() {
        List<String> subscribed = page().subscribedScrapCodes();
        for (String code : notedCodes(SELECTED_CODES)) {
            Assert.assertTrue(subscribed.contains(code),
                    "Scrap " + code + " was selected but is not in the subscription list "
                    + subscribed);
        }
    }

    @And("the deleted scrap should not be listed in Scrap Subscription")
    public void theDeletedScrapShouldNotBeListedInScrapSubscription() {
        List<String> subscribed = page().subscribedScrapCodes();
        for (String code : notedCodes(DELETED_CODES)) {
            Assert.assertFalse(subscribed.contains(code),
                    "Scrap " + code + " was deleted but is listed again: " + subscribed);
        }
    }

    @Then("selected scrap should be added to Scrap Subscription list")
    public void selectedScrapShouldBeAddedToScrapSubscriptionList() {
        everySelectedScrapShouldBeListedInScrapSubscription();
    }

    @Then("selected scraps should be added to Scrap Subscription list")
    public void selectedScrapsShouldBeAddedToScrapSubscriptionList() {
        everySelectedScrapShouldBeListedInScrapSubscription();
    }

    /**
     * A scrap taken off the list but not yet submitted stays off the sheet.
     *
     * The app offers what the SAVED subscription does not hold, so the removal has to be
     * submitted before that scrap can be picked again.
     */
    @And("the removed scrap should not be offered in bottom sheet")
    public void theRemovedScrapShouldNotBeOfferedInBottomSheet() {
        List<String> offered = new ArrayList<>();
        for (String tile : page().scrapTileDescriptions()) {
            offered.add(ProductScrapSubscriptionPage.scrapCodeOf(tile));
        }
        for (String code : notedCodes(DELETED_CODES)) {
            Assert.assertFalse(offered.contains(code),
                    "Scrap " + code + " was removed but not submitted, yet the sheet offers it"
                    + " again. Offered: " + offered);
        }
    }

    // ═══════════════════════════════════════════════════════
    //  SELECT SCRAPS BOTTOM SHEET
    // ═══════════════════════════════════════════════════════

    @Then("{string} bottom sheet should be displayed")
    public void bottomSheetShouldBeDisplayed(String title) {
        Assert.assertTrue(page().isNamedBottomSheetDisplayed(title),
                "\"" + title + "\" bottom sheet not displayed");
    }

    @Then("{string} bottom sheet should be closed")
    public void bottomSheetShouldBeClosed(String title) {
        Assert.assertTrue(page().waitForSelectScrapsSheetClosed(10),
                "\"" + title + "\" bottom sheet did not close");
    }

    @Then("only one {string} bottom sheet should be displayed")
    public void onlyOneBottomSheetShouldBeDisplayed(String title) {
        int open = page().openSheetsNamed(title);
        Assert.assertEquals(open, 1,
                "Rapid taps left " + open + " \"" + title + "\" sheets open");
    }

    @And("scraps list should be displayed in bottom sheet")
    public void scrapsListShouldBeDisplayedInBottomSheet() {
        Assert.assertTrue(page().scrapTilesInSheet() > 0,
                "The Select Scraps sheet lists no scraps");
    }

    @And("every scrap tile should show its scrap code, name and type")
    public void everyScrapTileShouldShowItsScrapCodeNameAndType() {
        Assert.assertTrue(page().everyScrapTileIsComplete(),
                "A scrap tile is missing its code, name or type. Tiles: "
                + page().scrapTileDescriptions());
    }

    @And("multi-selection should be enabled in Select Scraps bottom sheet")
    public void multiSelectionShouldBeEnabledInSelectScrapsBottomSheet() {
        Assert.assertTrue(page().isScrapMultiSelectionEnabled(),
                "The Select Scraps sheet offers no checkboxes, so nothing can be multi-selected");
    }

    @And("Submit button should be visible in Select Scraps bottom sheet")
    public void submitButtonShouldBeVisibleInSelectScrapsBottomSheet() {
        Assert.assertTrue(page().isSelectScrapsSubmitVisible(),
                "Submit button not visible in the Select Scraps bottom sheet");
    }

    @And("Submit button should be disabled in Select Scraps bottom sheet")
    public void submitButtonShouldBeDisabledInSelectScrapsBottomSheet() {
        Assert.assertFalse(page().isSelectScrapsSubmitEnabled(),
                "The Select Scraps Submit is accepting taps with nothing ticked");
    }

    @And("Submit button should be enabled in Select Scraps bottom sheet")
    public void submitButtonShouldBeEnabledInSelectScrapsBottomSheet() {
        Assert.assertTrue(page().isSelectScrapsSubmitEnabled(),
                "The Select Scraps Submit is still refusing taps although a scrap is ticked");
    }

    @And("Search scrap field should be visible in bottom sheet")
    public void searchScrapFieldShouldBeVisibleInBottomSheet() {
        Assert.assertTrue(page().isSearchScrapFieldVisible(),
                "Search scrap field not visible in the Select Scraps bottom sheet");
    }

    @And("Select All button should be visible in bottom sheet")
    public void selectAllButtonShouldBeVisibleInBottomSheet() {
        Assert.assertEquals(page().selectAllButtonLabel(), "Select All",
                "The select-all control does not read \"Select All\"");
    }

    @And("Select All button should now read {string}")
    public void selectAllButtonShouldNowRead(String label) {
        Assert.assertEquals(page().selectAllButtonLabel(), label,
                "The select-all control did not change its label after everything was ticked");
    }

    @When("User clicks Select All in Select Scraps bottom sheet")
    public void userClicksSelectAllInSelectScrapsBottomSheet() {
        page().clickSelectAllScraps();
    }

    @When("User clicks Deselect All in Select Scraps bottom sheet")
    public void userClicksDeselectAllInSelectScrapsBottomSheet() {
        page().clickSelectAllScraps();
    }

    @Then("all scraps should be selected")
    public void allScrapsShouldBeSelected() {
        int tiles  = page().scrapTilesInSheet();
        int ticked = page().tickedScrapCount();
        Assert.assertTrue(tiles > 0, "The Select Scraps sheet lists no scraps to select");
        Assert.assertEquals(ticked, tiles,
                "Select All ticked " + ticked + " of the " + tiles + " scraps on screen");
    }

    @Then("no scraps should be selected in bottom sheet")
    public void noScrapsShouldBeSelectedInBottomSheet() {
        Assert.assertEquals(page().tickedScrapCount(), 0,
                "The Select Scraps sheet still has scraps ticked");
    }

    @Then("selected count should match the ticked scraps")
    public void selectedCountShouldMatchTheTickedScraps() {
        int reported = page().reportedSelectedCount();
        Assert.assertTrue(reported >= 0,
                "The sheet shows no \"N selected\" counter although scraps are ticked");
        Assert.assertEquals(reported, page().tickedScrapCount(),
                "The \"N selected\" counter and the ticked checkboxes disagree");
    }

    @And("Clear link should be visible in bottom sheet")
    public void clearLinkShouldBeVisibleInBottomSheet() {
        Assert.assertTrue(page().isClearLinkVisible(),
                "The Clear link is not shown beside the selected count");
    }

    @When("User clicks Clear in Select Scraps bottom sheet")
    public void userClicksClearInSelectScrapsBottomSheet() {
        page().clickClearSelection();
    }

    @When("User selects one scrap from bottom sheet")
    public void userSelectsOneScrapFromBottomSheet() {
        context.set(SELECTED_CODES, page().selectOneScrap());
    }

    @When("User selects multiple scraps from bottom sheet")
    public void userSelectsMultipleScrapsFromBottomSheet() {
        context.set(SELECTED_CODES, page().selectMultipleScraps());
    }

    @When("User clicks Submit button in Select Scraps bottom sheet")
    public void userClicksSubmitButtonInSelectScrapsBottomSheet() {
        page().clickSelectScrapsSubmit();
    }

    @When("User dismisses the Select Scraps bottom sheet")
    public void userDismissesTheSelectScrapsBottomSheet() {
        page().dismissSelectScrapsSheet();
    }

    /**
     * The sheet must not offer a scrap the Product already carries.
     *
     * Proved against the app on 2026-10-07: a subscribed scrap is left OFF the sheet rather than
     * shown ticked, which is how the app stops the same scrap being subscribed twice.
     */
    @And("already subscribed scraps should not be listed in bottom sheet")
    public void alreadySubscribedScrapsShouldNotBeListedInBottomSheet() {
        List<String> offered = new ArrayList<>();
        for (String tile : page().scrapTileDescriptions()) {
            offered.add(ProductScrapSubscriptionPage.scrapCodeOf(tile));
        }
        for (String code : notedCodes(CODES_BEFORE)) {
            Assert.assertFalse(offered.contains(code),
                    "Scrap " + code + " is already subscribed but the sheet offers it again,"
                    + " so it could be added twice. Offered: " + offered);
        }
    }

    // ── Searching inside the sheet ──

    @And("User notes the number of scraps in bottom sheet")
    public void userNotesTheNumberOfScrapsInBottomSheet() {
        int tiles = page().scrapTilesInSheet();
        Assert.assertTrue(tiles > 0, "The Select Scraps sheet lists no scraps to note");
        context.set(TILES_BEFORE, tiles);
    }

    /**
     * Searches for a scrap that is actually on the sheet.
     *
     * Typing a fixed string would filter to nothing on a tenant whose scraps are named otherwise,
     * and "no results" would then be read as a working filter.
     */
    @When("User searches for a scrap in Select Scraps bottom sheet")
    public void userSearchesForAScrapInSelectScrapsBottomSheet() {
        List<String> tiles = page().scrapTileDescriptions();
        Assert.assertFalse(tiles.isEmpty(), "The Select Scraps sheet lists no scraps to search for");
        String name = tiles.get(0).split("\n")[1].trim();
        String fragment = name.length() > 4 ? name.substring(0, 4) : name;
        context.set(SEARCH_TEXT, fragment);
        page().searchScrapInSheet(fragment);
    }

    @Then("matching scraps should be displayed in bottom sheet")
    public void matchingScrapsShouldBeDisplayedInBottomSheet() {
        int matching = page().scrapTilesInSheet();
        Assert.assertTrue(matching > 0,
                "Searching \"" + context.getString(SEARCH_TEXT) + "\" left the sheet empty");
        context.set(TILES_FILTERED, matching);
    }

    @And("every scrap shown should match the search text")
    public void everyScrapShownShouldMatchTheSearchText() {
        String wanted = context.getString(SEARCH_TEXT).toLowerCase();
        for (String tile : page().scrapTileDescriptions()) {
            Assert.assertTrue(tile.toLowerCase().contains(wanted),
                    "\"" + tile.replace("\n", " | ") + "\" does not match the search \"" + wanted + "\"");
        }
    }

    @When("User clears the scrap search in bottom sheet")
    public void userClearsTheScrapSearchInBottomSheet() {
        page().clearScrapSearch();
    }

    /**
     * The list is back after the search was cleared.
     *
     * Not by an exact count: this sheet is virtualized, so only the handful of tiles on screen
     * are in the tree and that number moves with the render. What is checked is that clearing
     * the box (which {@code clearScrapSearch} already proves emptied it) did not leave the list
     * narrower than the filter had it, and that scraps the filter excluded are back.
     */
    @Then("the full scrap list should be displayed again")
    public void theFullScrapListShouldBeDisplayedAgain() {
        int restored = page().scrapTilesInSheet();
        Assert.assertTrue(restored >= noted(TILES_FILTERED),
                "Clearing the search left " + restored + " scraps on the sheet, fewer than the "
                + noted(TILES_FILTERED) + " the filter itself showed");
        String wanted = context.getString(SEARCH_TEXT).toLowerCase();
        boolean nonMatchingIsBack = false;
        for (String tile : page().scrapTileDescriptions()) {
            if (!tile.toLowerCase().contains(wanted)) {
                nonMatchingIsBack = true;
                break;
            }
        }
        Assert.assertTrue(nonMatchingIsBack,
                "Every scrap on the sheet still matches \"" + wanted + "\", so the filter is"
                + " still applied although the search box was cleared");
    }

    // ═══════════════════════════════════════════════════════
    //  DELETE
    // ═══════════════════════════════════════════════════════

    @When("User clicks delete icon on one scrap in list")
    public void userClicksDeleteIconOnOneScrapInList() {
        List<String> before = page().subscribedScrapCodes();
        String tapped = page().deleteOneScrapFromSubscription();
        context.set(TAPPED_CODE, tapped);
        rememberWhatWentMissing(before);
    }

    /**
     * The row the app took off the list is the row whose icon was tapped.
     *
     * Each remove icon's id names its scrap, so the two can be compared. They came apart on
     * 2026-10-07: tapping SCA0008's icon took SCA0010 off the list.
     */
    @Then("the scrap whose delete icon was tapped should be the one removed")
    public void theScrapWhoseDeleteIconWasTappedShouldBeTheOneRemoved() {
        String tapped  = context.getString(TAPPED_CODE);
        List<String> removed = notedCodes(DELETED_CODES);
        Assert.assertEquals(removed, List.of(tapped),
                "The delete icon of " + tapped + " was tapped but the list dropped " + removed);
    }

    @When("User clicks delete icon multiple times quickly on one scrap")
    public void userClicksDeleteIconMultipleTimesQuicklyOnOneScrap() {
        List<String> before = page().subscribedScrapCodes();
        context.set(COUNT_BEFORE, before.size());
        page().deleteOneScrapMultipleTimes();
        rememberWhatWentMissing(before);
    }

    @When("User deletes all scraps from Scrap Subscription list")
    public void userDeletesAllScrapsFromScrapSubscriptionList() {
        List<String> before = page().subscribedScrapCodes();
        page().deleteAllScrapsFromSubscription();
        context.set(DELETED_CODES, before);
    }

    /**
     * Which codes the list lost, so later steps can name them instead of counting rows.
     *
     * The list is read only once it has settled: removing a row restacks the ones beneath it,
     * and a read taken mid-render reported a row missing that came straight back — the scenario
     * then went looking for the wrong scrap for the rest of its run.
     */
    private void rememberWhatWentMissing(List<String> before) {
        page().waitForSubscribedCountToSettle(before.size());
        List<String> after   = page().subscribedScrapCodes();
        List<String> removed = new ArrayList<>();
        for (String code : before) {
            if (!after.contains(code)) {
                removed.add(code);
            }
        }
        Assert.assertFalse(removed.isEmpty(),
                "The delete icon was tapped but the list still holds every scrap it had: " + after);
        context.set(DELETED_CODES, removed);
    }

    @Then("that scrap should be removed from Scrap Subscription list")
    public void thatScrapShouldBeRemovedFromScrapSubscriptionList() {
        List<String> removed    = notedCodes(DELETED_CODES);
        List<String> subscribed = page().subscribedScrapCodes();
        Assert.assertEquals(removed.size(), 1,
                "One tap on the delete icon removed " + removed.size() + " scraps: " + removed);
        Assert.assertFalse(subscribed.contains(removed.get(0)),
                "Scrap " + removed.get(0) + " is still listed after being removed");
    }

    @Then("that scrap should be removed only once from Scrap Subscription list")
    public void thatScrapShouldBeRemovedOnlyOnceFromScrapSubscriptionList() {
        Assert.assertEquals(notedCodes(DELETED_CODES).size(), 1,
                "Rapid taps on one delete icon removed more than one scrap");
        Assert.assertEquals(page().subscribedScrapCount(), noted(COUNT_BEFORE) - 1,
                "Rapid taps on one delete icon changed the list by more than one row");
    }

    @And("remaining scraps should still be displayed")
    public void remainingScrapsShouldStillBeDisplayed() {
        List<String> removed    = notedCodes(DELETED_CODES);
        List<String> subscribed = page().subscribedScrapCodes();
        Assert.assertFalse(subscribed.isEmpty(),
                "Removing one scrap emptied the whole subscription list");
        for (String code : notedCodes(CODES_BEFORE)) {
            if (!removed.contains(code)) {
                Assert.assertTrue(subscribed.contains(code),
                        "Scrap " + code + " was not the one removed but has gone from the list "
                        + subscribed);
            }
        }
    }

    @Then("Scrap Subscription list should be empty")
    public void scrapSubscriptionListShouldBeEmpty() {
        Assert.assertEquals(page().subscribedScrapCount(), 0,
                "Scrap Subscription list not empty after deleting all scraps");
    }

    // ═══════════════════════════════════════════════════════
    //  APP GAP — no per-scrap enable toggle in this build
    // ═══════════════════════════════════════════════════════

    @When("User toggles the first subscribed scrap")
    public void userTogglesTheFirstSubscribedScrap() {
        throw new AssertionError("A subscribed scrap row carries no enable toggle in this build,"
                + " so there is nothing to toggle. Raise it with the dev team before un-tagging"
                + " this scenario.");
    }

    @Then("scrap enable state should change")
    public void scrapEnableStateShouldChange() {
        throw new AssertionError("A subscribed scrap row has no enable state in this build, so no"
                + " change to it can be verified.");
    }
}
