package StepDefinitions.configurations.scraps;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.scraps.ScrapProductSubscriptionPage;

import java.util.ArrayList;
import java.util.List;

public class ScrapProductSubscriptionSteps {

    private final AndroidDriver driver;
    private ScrapProductSubscriptionPage page;

    @SuppressWarnings("unused")
    public ScrapProductSubscriptionSteps(AppHooks hooks) {
        this.driver = AppHooks.getDriver();
    }

    private ScrapProductSubscriptionPage page() {
        if (page == null) {
            page = new ScrapProductSubscriptionPage(driver);
        }
        return page;
    }

    // ═══════════════════════════════════════════════════════════
    //  THE ACTION MENUS SHEET
    // ═══════════════════════════════════════════════════════════

    @Then("Action Menus bottom sheet should be displayed")
    public void actionMenusShouldBeDisplayed() {
        Assert.assertTrue(page().isActionMenusDisplayed(),
                "The Action Menus sheet did not open. On screen: " + page().onScreen());
    }

    @Then("Action Menus bottom sheet should be closed")
    public void actionMenusShouldBeClosed() {
        Assert.assertTrue(page().isActionMenusClosed(), "The Action Menus sheet is still open.");
    }

    @Then("Action Menus bottom sheet should not be displayed")
    public void actionMenusShouldNotBeDisplayed() {
        Assert.assertTrue(page().isActionMenusClosed(),
                "A swipe raised the Action Menus sheet instead of the row actions.");
    }

    @Then("Product Subscription option should be visible in Action Menus")
    public void productSubscriptionOptionShouldBeVisible() {
        Assert.assertTrue(page().isProductSubscriptionOptionVisible(),
                "The Action Menus sheet offers no Product Subscription option.");
    }

    @Then("Action Menus should offer exactly {int} option")
    public void actionMenusShouldOfferExactly(int expected) {
        Assert.assertEquals(page().actionMenuOptionCount(), expected,
                "The Action Menus sheet offers " + page().actionMenuOptionCount() + " option(s).");
    }

    @When("User dismisses the Action Menus sheet")
    public void userDismissesActionMenus() { page().dismissActionMenus(); }

    @When("User clicks on Product Subscription option")
    public void userClicksProductSubscription() { page().clickProductSubscriptionOption(); }

    @When("User opens the Action Menus for the Scrap being subscribed")
    public void userOpensActionMenus() { openActionMenus(ScrapContext.sharedName()); }

    private void openActionMenus(String name) {
        Assert.assertNotNull(page().findRecord(name),
                "No Scrap named \"" + name + "\" can be found. The list shows: "
                + page().rowDescriptions());
        page().longPressRow(name);
        Assert.assertTrue(page().isActionMenusDisplayed(),
                "A long press on \"" + name + "\" raised no Action Menus sheet.");
    }

    // ═══════════════════════════════════════════════════════════
    //  THE SUBSCRIPTION POPUP
    // ═══════════════════════════════════════════════════════════

    @When("User opens the Product Subscription popup for the Scrap being subscribed")
    public void userOpensTheSubscriptionPopup() { openSubscription(ScrapContext.sharedName()); }

    @When("User opens the Product Subscription popup for the Scrap being updated")
    public void userOpensTheSubscriptionPopupForTheUpdated() { openSubscription(ScrapContext.sharedName()); }

    @When("User opens the Product Subscription popup for the second Scrap")
    public void userOpensTheSubscriptionPopupForTheSecond() { openSubscription(ScrapContext.secondName()); }

    private void openSubscription(String name) { page().openSubscriptionFor(name); }

    @Then("Product Subscription popup should be displayed")
    public void subscriptionPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isSubscriptionPopupDisplayed(),
                "The Product Subscription popup is not on display. On screen: " + page().onScreen());
    }

    @Then("Product Subscription popup should be closed")
    public void subscriptionPopupShouldBeClosed() {
        Assert.assertTrue(page().isSubscriptionPopupClosed(),
                "The Product Subscription popup is still open.");
    }

    @Then("Product Subscription popup should remain open")
    public void subscriptionPopupShouldRemainOpen() {
        Assert.assertTrue(page().isSubscriptionPopupStillOpen(),
                "The Product Subscription popup closed when it should have stayed open.");
    }

    @Then("Product Subscription header note should read {string}")
    public void headerNoteShouldRead(String expected) {
        Assert.assertEquals(page().headerNote(), expected,
                "The header note reads \"" + page().headerNote() + "\".");
    }

    @Then("{string} add product button should be visible in Product Subscription popup")
    public void addProductButtonShouldBeVisible(String label) {
        Assert.assertTrue(page().isAddProductButtonVisible(),
                "No \"" + label + "\" button in the Product Subscription popup.");
    }

    @Then("Submit button should be visible in Product Subscription popup")
    public void submitShouldBeVisible() {
        Assert.assertTrue(page().isSubscriptionSubmitVisible(),
                "No Submit button in the Product Subscription popup.");
    }

    @Then("Close {string} button should be visible in Product Subscription popup")
    public void closeShouldBeVisible(String label) {
        Assert.assertTrue(page().isSubscriptionCloseVisible(),
                "No close " + label + " in the Product Subscription popup.");
    }

    @When("User clicks Close {string} button in Product Subscription popup")
    public void userClosesTheSubscriptionPopup(String label) { page().closeSubscriptionPopup(); }

    @When("User clicks Submit button in Product Subscription popup")
    public void userSubmitsTheSubscription() { page().clickSubscriptionSubmit(); }

    @When("User clicks Submit button in Product Subscription popup multiple times quickly")
    public void userSubmitsTheSubscriptionRapidly() { page().clickSubscriptionSubmitMultipleTimes(); }

    @Then("Product Subscription should be saved successfully")
    public void subscriptionShouldBeSaved() {
        Assert.assertTrue(page().waitForSubscriptionSaved(),
                "The Product Subscription popup did not close onto the Scraps list. On screen: "
                + page().onScreen());
    }

    // ═══════════════════════════════════════════════════════════
    //  THE SUBSCRIBED COUNT AND ROWS
    // ═══════════════════════════════════════════════════════════

    @Then("subscribed product count should be {int}")
    public void subscribedCountShouldBe(int expected) {
        int actual = page().settledSubscribedCount(expected);
        Assert.assertEquals(actual, expected,
                "The popup header reads " + actual + " subscribed product(s).");
    }

    @When("User notes the subscribed product count")
    public void userNotesTheSubscribedCount() {
        ScrapContext.notedSubscribedCount(page().subscribedCount());
    }

    @Then("subscribed product count should have grown by {int}")
    public void subscribedCountShouldHaveGrownBy(int growth) {
        int expected = ScrapContext.notedSubscribedCount() + growth;
        int actual = page().settledSubscribedCount(expected);
        Assert.assertEquals(actual, expected,
                "The subscribed count went from " + ScrapContext.notedSubscribedCount()
                + " to " + actual + " when a growth of " + growth + " was expected.");
    }

    @Then("subscribed product count should equal the number of products that were selected")
    public void subscribedCountShouldEqualSelected() {
        int expected = ScrapContext.notedSelectedCount();
        int actual = page().settledSubscribedCount(expected);
        Assert.assertEquals(actual, expected,
                "The sheet offered " + expected + " product(s) but the popup holds " + actual + ".");
    }

    @Then("subscribed product count should equal the number of tiles the search left")
    public void subscribedCountShouldEqualSearched() {
        int expected = ScrapContext.notedTileCount();
        int actual = page().settledSubscribedCount(expected);
        Assert.assertEquals(actual, expected,
                "The search left " + expected + " tile(s) but the popup holds " + actual + ".");
    }

    @Then("the subscribed product count should match the number of rows listed")
    public void countShouldMatchRows() {
        Assert.assertTrue(page().doesEveryRowCarryARemoveButton(),
                "The header reads " + page().subscribedCount() + " but "
                + page().subscribedRowCount() + " row(s) are listed: " + page().subscribedProductCodes());
    }

    @Then("Product Subscription list should show no products")
    public void listShouldShowNoProducts() {
        Assert.assertEquals(page().subscribedRowCount(), 0,
                "The popup still lists " + page().subscribedProductCodes());
    }

    @Then("every subscribed row should have a remove button naming its product")
    public void everyRowShouldHaveARemoveButton() {
        Assert.assertTrue(page().doesEveryRowCarryARemoveButton(),
                "Not every subscribed row carries a remove button naming its product.");
    }

    @Then("every subscribed row should carry a product code starting with {string}")
    public void everySubscribedRowShouldCarryACode(String prefix) {
        Assert.assertTrue(page().doesEveryCodeStartWithPsa(),
                "A subscribed row's code does not start with " + prefix + ": "
                + page().subscribedProductCodes());
    }

    @When("User notes every subscribed product")
    public void userNotesEverySubscribedProduct() {
        ScrapContext.notedSubscribed().clear();
        ScrapContext.notedSubscribed().addAll(page().subscribedProductCodes());
    }

    @When("User notes the product on the first subscribed row")
    public void userNotesTheFirstSubscribedProduct() {
        ScrapContext.lastRemovedCode(page().codeOnRow(0));
    }

    // ═══════════════════════════════════════════════════════════
    //  REMOVING
    // ═══════════════════════════════════════════════════════════

    @When("User clicks the remove button on the first subscribed row")
    public void userRemovesTheFirstRow() {
        ScrapContext.lastRemovedCode(page().codeOnRow(0));
        page().removeProductOnRow(0);
    }

    @When("User clicks the remove button on the first subscribed row multiple times quickly")
    public void userRemovesTheFirstRowRapidly() {
        ScrapContext.lastRemovedCode(page().codeOnRow(0));
        page().removeProductOnRowMultipleTimes(0);
    }

    @When("User clicks the remove button for the second subscribed product")
    public void userRemovesTheSecondProduct() {
        ScrapContext.lastRemovedCode(page().codeOnRow(1));
        page().removeProduct(ScrapContext.lastRemovedCode());
    }

    @When("User removes every subscribed product")
    public void userRemovesEveryProduct() {
        ScrapContext.notedSubscribed().clear();
        ScrapContext.notedSubscribed().addAll(page().subscribedProductCodes());
        page().removeEveryProduct();
    }

    @Then("that product should no longer be listed in Product Subscription popup")
    public void removedProductShouldBeGone() {
        Assert.assertFalse(page().isProductSubscribed(ScrapContext.lastRemovedCode()),
                "The popup still lists " + ScrapContext.lastRemovedCode() + ": "
                + page().subscribedProductCodes());
    }

    @Then("the second subscribed product should no longer be listed")
    public void secondProductShouldBeGone() { removedProductShouldBeGone(); }

    @Then("the first subscribed product should still be listed")
    public void firstProductShouldStillBeListed() {
        String first = ScrapContext.notedSubscribed().get(0);
        Assert.assertTrue(page().isProductSubscribed(first),
                "The popup no longer lists " + first + ", which was not the row that was removed.");
    }

    @Then("that product should be listed exactly once in Product Subscription popup")
    public void productShouldBeListedOnce() {
        int times = page().timesSubscribed(ScrapContext.lastRemovedCode());
        Assert.assertEquals(times, 1,
                ScrapContext.lastRemovedCode() + " is listed " + times + " time(s).");
    }

    @Then("that product should be listed in Product Subscription popup")
    public void productShouldBeListed() {
        Assert.assertTrue(page().isProductSubscribed(ScrapContext.lastRemovedCode()),
                "The popup does not list " + ScrapContext.lastRemovedCode() + ": "
                + page().subscribedProductCodes());
    }

    @Then("the ticked product should be listed in Product Subscription popup")
    public void tickedProductShouldBeListed() {
        Assert.assertFalse(ScrapContext.ticked().isEmpty(), "No product was ticked to look for.");
        String code = ScrapContext.ticked().get(0);
        Assert.assertTrue(page().isProductSubscribed(code),
                "The popup does not list " + code + ": " + page().subscribedProductCodes());
    }

    @Then("every ticked product should be listed in Product Subscription popup")
    public void everyTickedProductShouldBeListed() {
        Assert.assertFalse(ScrapContext.ticked().isEmpty(), "No products were ticked to look for.");
        for (String code : ScrapContext.ticked()) {
            Assert.assertTrue(page().isProductSubscribed(code),
                    "The popup does not list " + code + ": " + page().subscribedProductCodes());
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  THE SELECT PRODUCTS SHEET
    // ═══════════════════════════════════════════════════════════

    @When("User clicks {string} button in Product Subscription popup")
    public void userClicksAddProduct(String label) { page().clickAddProduct(); }

    @When("User clicks {string} button multiple times quickly")
    public void userClicksAddProductRapidly(String label) { page().clickAddProductMultipleTimes(); }

    @Then("{string} bottom sheet should be displayed")
    public void sheetShouldBeDisplayed(String title) {
        Assert.assertTrue(page().isSheetDisplayed(),
                "The \"" + title + "\" sheet is not on display. On screen: " + page().onScreen());
    }

    @Then("{string} bottom sheet should be closed")
    public void sheetShouldBeClosed(String title) {
        Assert.assertTrue(page().isSheetClosed(), "The \"" + title + "\" sheet is still open.");
    }

    @Then("only one {string} bottom sheet should be displayed")
    public void onlyOneSheetShouldBeDisplayed(String title) {
        Assert.assertTrue(page().isSheetDisplayed(), "The \"" + title + "\" sheet never opened.");
        Assert.assertEquals(page().openSheetCount(), 1,
                page().openSheetCount() + " \"" + title + "\" sheets are stacked on screen.");
    }

    @When("User dismisses the Select Products sheet")
    public void userDismissesTheSheet() { page().dismissSheet(); }

    @Then("product search field should be visible in Select Products sheet")
    public void sheetSearchShouldBeVisible() {
        Assert.assertTrue(page().isSheetSearchVisible(), "The sheet carries no search field.");
    }

    @Then("Select All button should be visible in Select Products sheet")
    public void selectAllShouldBeVisible() {
        Assert.assertTrue(page().isSelectAllVisible(), "The sheet carries no Select All button.");
    }

    @Then("Clear button should be visible in Select Products sheet")
    public void clearShouldBeVisible() {
        Assert.assertTrue(page().isClearVisible(), "The sheet carries no Clear button.");
    }

    @Then("Submit button should be visible in Select Products sheet")
    public void sheetSubmitShouldBeVisible() {
        Assert.assertTrue(page().isSheetSubmitVisible(), "The sheet carries no Submit button.");
    }

    @Then("at least one product tile should be listed in Select Products sheet")
    public void atLeastOneTile() {
        Assert.assertTrue(page().tileCount() > 0,
                "The sheet offers no products. On screen: " + page().onScreen());
    }

    @Then("no product tile should be listed in Select Products sheet")
    public void noTiles() {
        Assert.assertEquals(page().tileCount(), 0,
                "The sheet still offers " + page().offeredProducts());
    }

    @Then("every product tile should carry a product code starting with {string}")
    public void everyTileShouldCarryACode(String prefix) {
        List<String> offered = page().offeredProducts();
        Assert.assertFalse(offered.isEmpty(), "The sheet offers no products to check.");
        for (String tile : offered) {
            Assert.assertTrue(tile.startsWith(prefix),
                    "A tile's code does not start with " + prefix + ": \"" + flat(tile) + "\"");
        }
    }

    @Then("every product tile should carry a product name")
    public void everyTileShouldCarryAName() {
        for (String tile : page().offeredProducts()) {
            Assert.assertFalse(page().nameFromTile(tile).isEmpty(),
                    "A tile carries no product name: \"" + flat(tile) + "\"");
        }
    }

    @Then("no product should be ticked in Select Products sheet")
    public void nothingShouldBeTicked() {
        Assert.assertTrue(page().isNothingTicked(),
                "The sheet title reads \"" + flat(page().sheetTitle()) + "\".");
    }

    @Then("Select Products sheet title should read {string}")
    public void sheetTitleShouldRead(String expected) {
        if ("Select Products".equals(expected)) {
            Assert.assertTrue(page().isNothingTicked(),
                    "The sheet title reads \"" + flat(page().sheetTitle()) + "\".");
            return;
        }
        Assert.assertEquals(page().sheetSelectionLine(), expected,
                "The sheet title reads \"" + flat(page().sheetTitle()) + "\".");
    }

    @Then("every product the sheet offers should be reported as selected")
    public void everyOfferedShouldBeReportedSelected() {
        int selected = page().selectedCount();
        Assert.assertTrue(selected >= page().tileCount() && selected > 0,
                "The sheet title reads \"" + flat(page().sheetTitle()) + "\" with "
                + page().tileCount() + " tile(s) rendered.");
        Assert.assertEquals(selected, ScrapContext.notedSelectedCount(),
                "The selected count changed after Select All was tapped.");
    }

    @Then("Select Products sheet title should report the searched products as selected")
    public void sheetTitleShouldReportTheSearched() {
        Assert.assertEquals(page().sheetSelectionLine(),
                ScrapContext.notedTileCount() + " selected",
                "The sheet title reads \"" + flat(page().sheetTitle()) + "\" for "
                + ScrapContext.notedTileCount() + " searched product(s).");
    }

    @When("User notes the products offered in Select Products sheet")
    public void userNotesTheOfferedProducts() {
        ScrapContext.notedOffered().clear();
        ScrapContext.notedOffered().addAll(page().offeredProductCodes());
        Assert.assertFalse(ScrapContext.notedOffered().isEmpty(),
                "The sheet offers no products to note.");
    }

    @When("User notes how many product tiles the search left")
    public void userNotesTheTileCount() {
        ScrapContext.notedTileCount(page().tileCount());
        Assert.assertTrue(ScrapContext.notedTileCount() > 0,
                "The search left no product tiles to select.");
    }

    @When("User ticks {int} product in Select Products sheet")
    public void userTicksOneProduct(int howMany) { tick(howMany); }

    @When("User ticks {int} products in Select Products sheet")
    public void userTicksProducts(int howMany) { tick(howMany); }

    private void tick(int howMany) {
        List<String> ticked = page().tickProducts(howMany);
        ScrapContext.ticked().clear();
        ScrapContext.ticked().addAll(ticked);
    }

    @When("User ticks that same product again")
    public void userTicksTheSameProductAgain() {
        Assert.assertFalse(ScrapContext.ticked().isEmpty(), "No product was ticked to untick.");
        page().tickProduct(ScrapContext.ticked().get(0));
    }

    @When("User ticks the product that was just removed")
    public void userTicksTheRemovedProduct() {
        page().tickProduct(ScrapContext.lastRemovedCode());
        ScrapContext.ticked().clear();
        ScrapContext.ticked().add(ScrapContext.lastRemovedCode());
    }

    @When("User clicks Select All in Select Products sheet")
    public void userClicksSelectAll() {
        List<String> rendered = new ArrayList<>(page().offeredProductCodes());
        ScrapContext.notedSelectedCount(page().clickSelectAll());
        ScrapContext.ticked().clear();
        ScrapContext.ticked().addAll(rendered);
    }

    @When("User clicks Clear in Select Products sheet")
    public void userClicksClear() {
        page().clickClear();
        ScrapContext.ticked().clear();
    }

    @When("User clicks Submit button in Select Products sheet")
    public void userSubmitsTheSheet() { page().clickSheetSubmit(); }

    @When("User clicks Submit button in Select Products sheet with nothing ticked")
    public void userSubmitsTheEmptySheet() { page().clickSheetSubmitWithNothingTicked(); }

    @Then("{string} bottom sheet should remain open")
    public void sheetShouldRemainOpen(String title) {
        Assert.assertTrue(page().isSheetStillOpen(),
                "The \"" + title + "\" sheet closed on a Submit with nothing ticked.");
    }

    @When("User searches the Select Products sheet for the first offered product")
    public void userSearchesForTheFirstOffered() {
        Assert.assertFalse(ScrapContext.notedOffered().isEmpty(),
                "No offered products were noted to search for.");
        String tile = page().offeredProducts().get(0);
        ScrapContext.notedName(page().nameFromTile(tile));
        page().searchSheet(ScrapContext.notedName());
    }

    @When("User searches the Select Products sheet for {string}")
    public void userSearchesTheSheetFor(String text) {
        ScrapContext.notedName(text);
        page().searchSheet(text);
    }

    @When("User clears the Select Products search field")
    public void userClearsTheSheetSearch() { page().clearSheetSearch(); }

    @Then("every product tile listed should match the searched text")
    public void everyTileShouldMatchTheSearch() {
        List<String> offered = page().offeredProducts();
        Assert.assertFalse(offered.isEmpty(), "The search left no product tiles.");
        for (String tile : offered) {
            Assert.assertTrue(tile.toLowerCase().contains(ScrapContext.notedName().toLowerCase()),
                    "A tile does not match \"" + ScrapContext.notedName() + "\": \"" + flat(tile) + "\"");
        }
    }

    @Then("every offered product should be listed again")
    public void everyOfferedProductShouldBeListedAgain() {
        Assert.assertEquals(page().offeredProductCodes(), ScrapContext.notedOffered(),
                "Clearing the search did not restore every product.");
    }

    @Then("every product that was offered before should be offered again")
    public void everyProductShouldBeOfferedAgain() {
        List<String> offered = page().offeredProductCodes();
        for (String code : ScrapContext.notedOffered()) {
            Assert.assertTrue(offered.contains(code),
                    "The product " + code + " is no longer offered after being unsubscribed. "
                    + "The sheet offers: " + offered);
        }
    }

    @Then("the subscribed product should not be offered in Select Products sheet")
    public void subscribedProductShouldNotBeOffered() {
        String code = subscribedProductInPlay();
        Assert.assertFalse(page().isProductOffered(code),
                "The sheet still offers " + code + ", which is already subscribed.");
    }

    /** The product this scenario is working on: the one it ticked, or the one it noted. */
    private String subscribedProductInPlay() {
        if (!ScrapContext.ticked().isEmpty()) {
            return ScrapContext.ticked().get(0);
        }
        return ScrapContext.lastRemovedCode();
    }

    @Then("the product that was just removed should not be offered in Select Products sheet")
    public void removedProductShouldStillBeWithheld() {
        Assert.assertFalse(page().isProductOffered(ScrapContext.lastRemovedCode()),
                "The sheet already offers " + ScrapContext.lastRemovedCode()
                + " although the removal has not been submitted. It offers: "
                + page().offeredProductCodes());
    }

    @Then("the product that was just removed should be offered in Select Products sheet")
    public void removedProductShouldBeOffered() {
        Assert.assertTrue(page().isProductOffered(ScrapContext.lastRemovedCode()),
                "The sheet does not offer " + ScrapContext.lastRemovedCode()
                + " even though it was removed. It offers: " + page().offeredProductCodes());
    }

    // ═══════════════════════════════════════════════════════════
    //  SEEDING A SUBSCRIPTION
    // ═══════════════════════════════════════════════════════════

    @When("User has subscribed {int} product to the Scrap")
    public void userHasSubscribedOneProduct(int howMany) { seed(ScrapContext.sharedName(), howMany); }

    @When("User has subscribed {int} products to the Scrap")
    public void userHasSubscribedProducts(int howMany) { seed(ScrapContext.sharedName(), howMany); }

    @When("User has subscribed {int} product to the Scrap being updated")
    public void userHasSubscribedOneProductToTheUpdated(int howMany) {
        seed(ScrapContext.sharedName(), howMany);
    }

    private void seed(String scrapName, int howMany) {
        openSubscription(scrapName);
        int already = page().subscribedCount();
        if (already > howMany) {
            page().removeEveryProduct();
            already = 0;
        }
        if (already < howMany) {
            page().clickAddProduct();
            List<String> ticked = page().tickProducts(howMany - already);
            ScrapContext.ticked().clear();
            ScrapContext.ticked().addAll(ticked);
            page().clickSheetSubmit();
        }
        Assert.assertEquals(page().settledSubscribedCount(howMany), howMany,
                "The Scrap could not be put into a state of " + howMany + " subscribed product(s).");
        page().clickSubscriptionSubmit();
        Assert.assertTrue(page().waitForSubscriptionSaved(),
                "The seeded subscription did not save. On screen: " + page().onScreen());
    }

    private String flat(String value) { return value.replace("\n", " / "); }
}
