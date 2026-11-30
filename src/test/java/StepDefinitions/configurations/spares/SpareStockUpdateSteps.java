package StepDefinitions.configurations.spares;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.spares.SpareCreatePage;
import pageObject.configurations.spares.SpareCreatePage.Field;
import pageObject.configurations.spares.SpareCreatePage.SpareRow;
import pageObject.configurations.spares.SpareStockUpdatePage;
import pageObject.configurations.spares.SpareStockUpdatePage.StockField;
import utilities.DataGenerator;
import utilities.GlobalEntityStore;
import utilities.ScenarioContext;

import java.util.EnumMap;
import java.util.Map;

import static StepDefinitions.configurations.spares.SpareCreateSteps.ROW_CURRENT;
import static StepDefinitions.configurations.spares.SpareCreateSteps.SAVED;
import static StepDefinitions.configurations.spares.SpareCreateSteps.SHARED;
import static StepDefinitions.configurations.spares.SpareCreateSteps.SHARED_VALUES;
import static StepDefinitions.configurations.spares.SpareCreateSteps.currentRowId;
import static StepDefinitions.configurations.spares.SpareCreateSteps.row;
import static StepDefinitions.configurations.spares.SpareCreateSteps.saved;
import static StepDefinitions.configurations.spares.SpareCreateSteps.values;

/**
 * Stock Update REPLACES the current stock: a spare at 10 saved with 5 shows 5.0, then saved with 2.25 shows 2.25.
 * The row then carries the remark of the latest update.
 */
public class SpareStockUpdateSteps {

    static final String STOCK_PENDING = "SPARE_STOCK_PENDING";
    static final String STOCK_TYPED   = "SPARE_STOCK_TYPED";
    static final String REMARK_SAVED  = "SPARE_REMARK_SAVED";

    private static final String INPUT     = "(New Update Stock|Remarks)";
    private static final String READ_ONLY = "(Spare Name|Part No|Current Stock)";

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private SpareStockUpdatePage page;

    @SuppressWarnings("unused")
    public SpareStockUpdateSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private SpareStockUpdatePage page() {
        if (page == null) page = new SpareStockUpdatePage(driver);
        return page;
    }

    // ═══════════════════════════════════════════════════════
    //  LONG PRESS + ACTION MENU
    // ═══════════════════════════════════════════════════════

    @When("User long presses on the Spare record")
    public void userLongPressesOnTheSpareRecord() {
        page().longPressRecord(saved(context, Field.NAME), currentRowId(context));
    }

    @Then("Action Menus should be displayed")
    public void actionMenusShouldBeDisplayed() {
        Assert.assertTrue(page().isActionMenuDisplayed(), "The Action Menus sheet did not open");
    }

    @And("Action Menus should offer {string}")
    public void actionMenusShouldOffer(String action) {
        Assert.assertEquals(page().stockUpdateActionLabel(), action, "The Action Menus action");
    }

    @When("User clicks Stock Update in the Action Menus")
    public void userClicksStockUpdateInTheActionMenus() {
        page().clickStockUpdateAction();
        context.set(STOCK_PENDING, new EnumMap<StockField, String>(Map.of(StockField.NEW_STOCK, "", StockField.REMARKS, "")));
        context.set(STOCK_TYPED, new EnumMap<StockField, String>(StockField.class));
    }

    @When("User dismisses the Action Menus")
    public void userDismissesTheActionMenus() {
        page().dismissActionMenu();
    }

    @Then("Action Menus should be closed")
    public void actionMenusShouldBeClosed() {
        Assert.assertTrue(page().waitForActionMenuClosed(5), "The Action Menus sheet is still open");
    }

    // ═══════════════════════════════════════════════════════
    //  STOCK UPDATE POPUP — WHAT IT SHOWS
    // ═══════════════════════════════════════════════════════

    @And("Stock Update Spare Name should show the saved Spare Name")
    public void stockUpdateSpareNameShouldShowTheSavedSpareName() {
        Assert.assertEquals(page().value(StockField.SPARE_NAME), saved(context, Field.NAME), "Spare Name in Stock Update");
    }

    @And("Stock Update Part No should show the saved Spare Code")
    public void stockUpdatePartNoShouldShowTheSavedSpareCode() {
        Assert.assertEquals(page().value(StockField.PART_NO), saved(context, Field.CODE), "Part No in Stock Update");
    }

    @And("Stock Update UOM should show the saved UOM")
    public void stockUpdateUomShouldShowTheSavedUom() {
        Assert.assertEquals(page().stockUomValue(), saved(context, Field.UOM), "UOM in Stock Update");
    }

    @And("Stock Update Current Stock should show the saved Current Stock")
    public void stockUpdateCurrentStockShouldShowTheSavedCurrentStock() {
        Assert.assertEquals(page().value(StockField.CURRENT_STOCK), saved(context, Field.CURRENT_STOCK), "Current Stock in Stock Update");
    }

    @And("^Stock Update " + READ_ONLY + " field should be read-only$")
    public void stockUpdateFieldShouldBeReadOnly(String field) {
        Assert.assertTrue(page().isReadOnly(StockField.of(field)), field + " is editable in Spare Stock Update");
    }

    @And("Stock Update UOM should be read-only")
    public void stockUpdateUomShouldBeReadOnly() {
        Assert.assertTrue(page().isStockUomReadOnly(), "UOM opens a dropdown in Spare Stock Update");
    }

    @And("^Stock Update " + INPUT + " field should be editable$")
    public void stockUpdateFieldShouldBeEditable(String field) {
        Assert.assertTrue(page().isEditable(StockField.of(field)), field + " cannot be typed into in Spare Stock Update");
    }

    @And("^Stock Update " + INPUT + " field should be empty$")
    public void stockUpdateFieldShouldBeEmpty(String field) {
        Assert.assertEquals(page().value(StockField.of(field)), "", field + " should be empty");
    }

    @And("^Stock Update " + INPUT + " field should show the hint \"([^\"]*)\"$")
    public void stockUpdateFieldShouldShowTheHint(String field, String hint) {
        Assert.assertEquals(page().hint(StockField.of(field)), hint, field + " hint");
    }

    @Then("^Stock Update " + INPUT + " field should show \"([^\"]*)\"$")
    public void stockUpdateFieldShouldShow(String field, String expected) {
        Assert.assertEquals(page().waitForHint(StockField.of(field), expected::equals, 8), expected, field + " hint after Save");
    }

    @And("Stock Update popup button should read {string}")
    public void stockUpdatePopupButtonShouldRead(String caption) {
        Assert.assertEquals(page().saveButtonCaption(), caption, "Spare Stock Update button");
    }

    // ═══════════════════════════════════════════════════════
    //  STOCK UPDATE POPUP — INPUT
    // ═══════════════════════════════════════════════════════

    @When("User enters New Update Stock as {string}")
    public void userEntersNewUpdateStockAs(String stock) {
        typeExact(StockField.NEW_STOCK, stock);
    }

    @When("User enters valid Remarks")
    public void userEntersValidRemarks() {
        typeExact(StockField.REMARKS, "Stock remark " + DataGenerator.randomSpareCode());
    }

    @When("User enters Remarks with leading and trailing spaces")
    public void userEntersRemarksWithLeadingAndTrailingSpaces() {
        typeExact(StockField.REMARKS, "  Stock remark " + DataGenerator.randomSpareCode() + "  ");
    }

    @When("User enters only spaces in Remarks")
    public void userEntersOnlySpacesInRemarks() {
        typeExact(StockField.REMARKS, "     ");
    }

    @When("^User types a (\\d+)-character Remarks$")
    public void userTypesALongRemarks(int length) {
        String prefix = "Stock remark " + DataGenerator.randomSpareCode() + "_";
        String value = prefix + "X".repeat(length - prefix.length());
        String landed = page().typeInto(StockField.REMARKS, value);
        stockValues(STOCK_TYPED).put(StockField.REMARKS, value);
        stockValues(STOCK_PENDING).put(StockField.REMARKS, landed.trim());
    }

    @Then("^Remarks field should hold exactly (\\d+) characters$")
    public void remarksFieldShouldHoldExactlyCharacters(int length) {
        String typed = stockValues(STOCK_TYPED).get(StockField.REMARKS);
        Assert.assertNotNull(typed, "Nothing was typed into Remarks in this scenario");
        String held = page().value(StockField.REMARKS);
        Assert.assertEquals(held.length(), length, "Characters kept by Remarks: '" + held + "'");
        Assert.assertEquals(held, typed.substring(0, length), "Remarks kept other text than the first " + length + " characters typed");
    }

    @When("User taps the New Update Stock field")
    public void userTapsTheNewUpdateStockField() {
        page().tapField(StockField.NEW_STOCK);
    }

    // ═══════════════════════════════════════════════════════
    //  SAVE
    // ═══════════════════════════════════════════════════════

    @When("User clicks Save button in Stock Update popup")
    public void userClicksSaveButtonInStockUpdatePopup() {
        forgetSharedIfChanging();
        page().clickSaveButton();
    }

    @When("User clicks Save button multiple times quickly in Stock Update popup")
    public void userClicksSaveButtonMultipleTimesQuicklyInStockUpdatePopup() {
        forgetSharedIfChanging();
        page().clickSaveButtonMultipleTimes();
    }

    @Then("Stock Update should be saved successfully")
    public void stockUpdateShouldBeSavedSuccessfully() {
        Assert.assertTrue(page().waitForStockUpdateSuccess(30),
                "The stock update was not saved — Spare Stock Update is still open or the list never returned");
        Map<StockField, String> pending = stockValues(STOCK_PENDING);
        Map<Field, String> savedNow = new EnumMap<>(values(context, SAVED));
        savedNow.put(Field.CURRENT_STOCK, SpareCreatePage.shownStock(pending.get(StockField.NEW_STOCK)));
        context.set(SAVED, savedNow);
        context.set(REMARK_SAVED, pending.get(StockField.REMARKS));
        if (Boolean.TRUE.equals(context.get(SHARED))) {
            SHARED_VALUES.clear();
            SHARED_VALUES.putAll(savedNow);
            GlobalEntityStore.setLatestName(GlobalEntityStore.SPARE, savedNow.get(Field.NAME));
        }
    }

    // ═══════════════════════════════════════════════════════
    //  THE ROW AFTER AN UPDATE
    // ═══════════════════════════════════════════════════════

    @And("Spare row should show the saved Stock Remark")
    public void spareRowShouldShowTheSavedStockRemark() {
        String remark = context.getString(REMARK_SAVED);
        Assert.assertNotNull(remark, "No Stock Update was saved in this scenario, so there is no remark to compare");
        Assert.assertEquals(row(context, ROW_CURRENT, "current").remark(), remark, "Spare row Stock Remark");
    }

    @And("Spare row should show no Stock Remark")
    public void spareRowShouldShowNoStockRemark() {
        Assert.assertEquals(row(context, ROW_CURRENT, "current").remark(), "", "Spare row Stock Remark");
    }

    // ═══════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════

    @SuppressWarnings("unchecked")
    private Map<StockField, String> stockValues(String key) {
        Object values = context.get(key);
        Assert.assertNotNull(values, "Spare Stock Update was never opened in this scenario");
        return (Map<StockField, String>) values;
    }

    private void typeExact(StockField field, String value) {
        String landed = page().typeInto(field, value);
        for (int attempt = 2; attempt <= 3 && !value.equals(landed); attempt++) {
            landed = page().typeInto(field, value);
        }
        if (!value.equals(landed)) {
            throw new IllegalStateException("Typed '" + value + "' into " + field.label + " three times but it holds '" + landed + "'");
        }
        stockValues(STOCK_TYPED).put(field, value);
        stockValues(STOCK_PENDING).put(field, value.trim());
    }

    /**
     * The shared spare's stock is part of what later scenarios compare, so a save that can change it forgets the
     * shared values until the save is confirmed. A save the app refuses (empty, blank or over-50-character Remarks,
     * a stock it rejects) cannot change it, and forgetting then only made the next scenario create a new spare.
     */
    private void forgetSharedIfChanging() {
        Map<StockField, String> pending = stockValues(STOCK_PENDING);
        String remarks = pending.get(StockField.REMARKS);
        boolean couldSave = SpareCreatePage.isSavableStock(pending.get(StockField.NEW_STOCK))
                && !remarks.isEmpty() && remarks.length() <= 50;
        if (couldSave && Boolean.TRUE.equals(context.get(SHARED))) {
            GlobalEntityStore.clear(GlobalEntityStore.SPARE);
            SHARED_VALUES.clear();
        }
    }
}
