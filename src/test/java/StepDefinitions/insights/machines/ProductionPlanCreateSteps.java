package StepDefinitions.insights.machines;

import hooks.AppHooks;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.insights.machines.ProductionPlanCreatePage;
import pageObject.insights.machines.ProductionPlanTestData;
import utilities.ScenarioContext;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Step Definitions — Add Production Plan form of a machine (Insights > Machines > machine > Production Plan).
 * Covers: ProductionPlanCreation.feature. Each step is one page call and, for a check, one assertion.
 */
public class ProductionPlanCreateSteps {

    static final String INSTRUCTION = "PP_INSTRUCTION";
    static final String TEMPLATE_NAME = "PP_TEMPLATE_NAME";
    static final String NEW_PRODUCT = "PP_NEW_PRODUCT";
    static final String TICKED_PRODUCT = "PP_TICKED_PRODUCT";
    static final String TICKED_RAW_MATERIAL = "PP_TICKED_RAW_MATERIAL";
    static final String PRODUCT_INSTRUCTION = "PP_PRODUCT_INSTRUCTION_";
    static final String START = "PP_START";
    static final String END = "PP_END";
    static final String NOTED_PRODUCTS = "PP_NOTED_PRODUCTS";
    static final String NOTED_RAW_MATERIALS = "PP_NOTED_RAW_MATERIALS";
    static final String SUBMITTED = "PP_SUBMITTED";

    private final ScenarioContext context;
    private ProductionPlanCreatePage form;

    @SuppressWarnings("unused")
    public ProductionPlanCreateSteps(AppHooks hooks, ScenarioContext context) {
        this.context = context;
    }

    private ProductionPlanCreatePage page() {
        if (form == null || !form.isOn(AppHooks.getDriver())) form = new ProductionPlanCreatePage(AppHooks.getDriver());
        return form;
    }

    private String noted(String key) {
        Object value = context.get(key);
        Assert.assertNotNull(value, "Test setup problem, not an app defect: this step needs the value " + key + " that an earlier step of the scenario notes, and none was noted");
        return String.valueOf(value);
    }

    @SuppressWarnings("unchecked")
    private List<String> notedList(String key) {
        Object value = context.get(key);
        Assert.assertNotNull(value, "Test setup problem, not an app defect: this step needs the value " + key + " that an earlier step of the scenario notes, and none was noted");
        return (List<String>) value;
    }

    private String tickedRawMaterial() { return noted(TICKED_RAW_MATERIAL); }

    // ═══════════════════════════════════════════════════════
    //  THE FORM
    // ═══════════════════════════════════════════════════════

    @Then("the {string} form should be displayed")
    public void theFormShouldBeDisplayed(String title) {
        if (!page().isFormDisplayed()) Assert.fail("The \"" + title + "\" form should be open but is not. On screen instead: " + page().visibleMessages());
    }

    @Then("the form breadcrumb should read {string}")
    public void theFormBreadcrumbShouldRead(String crumbs) {
        Assert.assertEquals(page().breadcrumb(), crumbs, "Add Production Plan form: breadcrumb at the top");
    }

    @Then("the form should read {string}")
    public void theFormShouldRead(String text) {
        if (!page().formText(text).equals(text)) Assert.fail("The Add Production Plan form should show the text \"" + text + "\" but does not. On screen: " + page().visibleMessages());
    }

    @Then("the {string} field should be empty")
    public void theFieldShouldBeEmpty(String label) {
        Assert.assertEquals(page().fieldValue(label), "", "Add Production Plan form: \"" + label + "\" should be empty");
    }

    @Then("the {string} field should be visible")
    public void theFieldShouldBeVisible(String label) {
        Assert.assertTrue(page().isFieldVisible(label), "The \"" + label + "\" field should be on the Add Production Plan form but is not shown");
    }

    @Then("the {string} field should not be visible")
    public void theFieldShouldNotBeVisible(String label) {
        Assert.assertFalse(page().isFieldVisible(label), "The \"" + label + "\" field should not be on the Add Production Plan form but it is shown");
    }

    @Then("the {string} field should show {string}")
    public void theFieldShouldShow(String label, String error) {
        Assert.assertEquals(page().fieldError(label), error, "Add Production Plan form: validation message under \"" + label + "\"");
    }

    @Then("the {string} field should not show an error")
    public void theFieldShouldNotShowAnError(String label) {
        Assert.assertEquals(page().fieldError(label), "", "Add Production Plan form: \"" + label + "\" should show no validation message");
    }

    @Then("the production plan Submit button should be visible")
    public void theProductionPlanSubmitButtonShouldBeVisible() {
        Assert.assertTrue(page().isSubmitVisible(), "The Add Production Plan form should show its Submit button, but there is none");
    }

    @When("User clicks the production plan form back arrow")
    public void userClicksTheProductionPlanFormBackArrow() {
        page().clickBack();
    }

    @Then("no Confirmation Alert should appear")
    public void noConfirmationAlertShouldAppear() {
        Assert.assertFalse(page().isExitAlertShown(3), "Leaving (the form's back arrow or the popup's X) should close the screen without asking, but a Confirmation Alert appeared");
    }

    // ═══════════════════════════════════════════════════════
    //  MACHINE NAME
    // ═══════════════════════════════════════════════════════

    @Then("the Machine Name should read {string}")
    public void theMachineNameShouldRead(String machine) {
        Assert.assertEquals(page().machineName(), machine, "Add Production Plan form: Machine Name");
    }

    @Then("the Machine Name should be empty")
    public void theMachineNameShouldBeEmpty() {
        Assert.assertEquals(page().machineName(), "", "Add Production Plan form: Machine Name should be empty until a machine is chosen");
    }

    @Then("the Machine Name should not be changeable")
    public void theMachineNameShouldNotBeChangeable() {
        Assert.assertFalse(page().isMachineChangeable(), "On an Add Production Plan form opened from the machine view the Machine Name should be fixed, but it can be tapped to change the machine");
    }

    @Then("the Machine Name should show {string}")
    public void theMachineNameShouldShow(String error) {
        Assert.assertEquals(page().machineError(), error, "Add Production Plan form: validation message under Machine Name");
    }

    @When("User taps the Machine Name")
    public void userTapsTheMachineName() {
        page().tapMachineName();
    }

    @Then("no Machine Name dropdown should open")
    public void noMachineNameDropdownShouldOpen() {
        Assert.assertFalse(page().isMachineDropdownOpen(3), "Tapping the fixed Machine Name should do nothing, but the Machine Name dropdown opened");
    }

    @When("User opens the Machine Name dropdown")
    public void userOpensTheMachineNameDropdown() {
        page().openMachineDropdown();
    }

    @Then("the Machine Name dropdown should show a {string} field")
    public void theMachineNameDropdownShouldShowAField(String hint) {
        Assert.assertTrue(page().isMachineDropdownOpen(5), "The Machine Name dropdown should open with a \"" + hint + "\" search field, but no search field appeared within 5 s");
    }

    @Then("the Machine Name dropdown should list {string}")
    public void theMachineNameDropdownShouldList(String machine) {
        if (!page().machineListed(machine)) Assert.fail("The Machine Name dropdown should list the machine \"" + machine + "\" but does not. Machines it lists: " + page().machineOptions());
    }

    @When("User searches the Machine Name dropdown for {string}")
    public void userSearchesTheMachineNameDropdownFor(String text) {
        page().searchMachine(text);
    }

    @Then("the Machine Name dropdown should list only {string}")
    public void theMachineNameDropdownShouldListOnly(String machine) {
        Assert.assertEquals(page().machineOptions(), List.of(machine), "Machine Name dropdown: machines listed after the search (only this one expected)");
    }

    @When("User chooses {string} in the Machine Name dropdown")
    public void userChoosesInTheMachineNameDropdown(String machine) {
        page().chooseMachine(machine);
    }

    @When("User closes the Machine Name dropdown")
    public void userClosesTheMachineNameDropdown() {
        page().closeMachineDropdown();
    }

    // ═══════════════════════════════════════════════════════
    //  INSTRUCTION AND TEMPLATE
    // ═══════════════════════════════════════════════════════

    @When("User enters {string} as the plan Instruction")
    public void userEntersAsThePlanInstruction(String text) {
        page().typeField("Instruction", text);
        context.set(INSTRUCTION, text);
    }

    @When("User enters a new automation plan Instruction")
    public void userEntersANewAutomationPlanInstruction() {
        userEntersAsThePlanInstruction(ProductionPlanTestData.newInstruction());
    }

    @When("User enters a {int}-character automation plan Instruction")
    public void userEntersACharacterAutomationPlanInstruction(int length) {
        userEntersAsThePlanInstruction(ProductionPlanTestData.marked(ProductionPlanTestData.PLAN_MARK, length));
    }

    @When("User enters an automation plan Instruction ending in {string}")
    public void userEntersAnAutomationPlanInstructionEndingIn(String ending) {
        userEntersAsThePlanInstruction(ProductionPlanTestData.newInstruction() + " " + ending);
    }

    @Then("the plan Instruction should hold {int} characters")
    public void thePlanInstructionShouldHoldCharacters(int length) {
        Assert.assertEquals(page().fieldValue("Instruction").length(), length, "Add Production Plan form: number of characters the plan Instruction kept");
    }

    @Then("the template switch should be off")
    public void theTemplateSwitchShouldBeOff() {
        Assert.assertFalse(page().isTemplateOn(), "The \"save this plan as template\" switch should be off, but it is on (its Template Name field is shown)");
    }

    @Then("the template switch should be on")
    public void theTemplateSwitchShouldBeOn() {
        Assert.assertTrue(page().isTemplateOn(), "The \"save this plan as template\" switch should be on, but it is off (no Template Name field is shown)");
    }

    @When("User switches the template on")
    public void userSwitchesTheTemplateOn() {
        page().switchTemplate(true);
    }

    @When("User switches the template off")
    public void userSwitchesTheTemplateOff() {
        page().switchTemplate(false);
    }

    @When("User enters {string} as the Template Name")
    public void userEntersAsTheTemplateName(String name) {
        page().typeField("Template Name *", name);
        context.set(TEMPLATE_NAME, name);
    }

    @When("User enters a new automation Template Name")
    public void userEntersANewAutomationTemplateName() {
        userEntersAsTheTemplateName(ProductionPlanTestData.newTemplateName());
    }

    @When("User enters a {int}-character automation Template Name")
    public void userEntersACharacterAutomationTemplateName(int length) {
        userEntersAsTheTemplateName(ProductionPlanTestData.marked(ProductionPlanTestData.TEMPLATE_MARK, length));
    }

    @Then("the Template Name should hold {int} characters")
    public void theTemplateNameShouldHoldCharacters(int length) {
        Assert.assertEquals(page().fieldValue("Template Name *").length(), length, "Add Production Plan form: number of characters the Template Name kept");
    }

    @Then("the Template Name should read {string}")
    public void theTemplateNameShouldRead(String name) {
        Assert.assertEquals(page().fieldValue("Template Name *"), name, "Add Production Plan form: Template Name");
    }

    @When("User enters {string} as the template Description")
    public void userEntersAsTheTemplateDescription(String text) {
        page().typeField("Description *", text);
    }

    @When("User enters a {int}-character template Description")
    public void userEntersACharacterTemplateDescription(int length) {
        page().typeField("Description *", ProductionPlanTestData.plain(length));
    }

    @Then("the template Description should hold {int} characters")
    public void theTemplateDescriptionShouldHoldCharacters(int length) {
        Assert.assertEquals(page().fieldValue("Description *").length(), length, "Add Production Plan form: number of characters the template Description kept");
    }

    // ═══════════════════════════════════════════════════════
    //  SCHEDULE DATES
    // ═══════════════════════════════════════════════════════

    @When("User picks {string} at {string} as the Schedule Start Date")
    public void userPicksAtAsTheScheduleStartDate(String day, String time) {
        LocalDateTime at = ProductionPlanTestData.at(day, time);
        page().pickDateTime("Schedule Start Date *", at);
        context.set(START, at);
    }

    @When("User picks {string} at {string} as the Schedule End Date")
    public void userPicksAtAsTheScheduleEndDate(String day, String time) {
        LocalDateTime at = ProductionPlanTestData.at(day, time);
        page().pickDateTime("Schedule End Date *", at);
        context.set(END, at);
    }

    @When("User picks today at the current time as the Schedule Start Date")
    public void userPicksTodayAtTheCurrentTimeAsTheScheduleStartDate() {
        context.set(START, page().pickNow("Schedule Start Date *"));
    }

    @Then("the Schedule Start Date should read {string} at {string}")
    public void theScheduleStartDateShouldReadAt(String day, String time) {
        Assert.assertEquals(page().fieldValue("Schedule Start Date *"), ProductionPlanTestData.fieldValue(ProductionPlanTestData.at(day, time)), "Add Production Plan form: Schedule Start Date after picking " + day + " at " + time);
    }

    @Then("the Schedule End Date should read {string} at {string}")
    public void theScheduleEndDateShouldReadAt(String day, String time) {
        Assert.assertEquals(page().fieldValue("Schedule End Date *"), ProductionPlanTestData.fieldValue(ProductionPlanTestData.at(day, time)), "Add Production Plan form: Schedule End Date after picking " + day + " at " + time);
    }

    @Then("the Schedule Start Date should read today at the time it was picked")
    public void theScheduleStartDateShouldReadTodayAtTheTimeItWasPicked() {
        LocalDateTime picked = (LocalDateTime) context.get(START);
        Assert.assertNotNull(picked, "Test setup problem, not an app defect: no Schedule Start Date was picked earlier in this scenario");
        Assert.assertEquals(picked.toLocalDate(), LocalDate.now(), "Add Production Plan form: day of the Schedule Start Date picked as today at the current time");
        Assert.assertTrue(Math.abs(java.time.Duration.between(picked, LocalDateTime.now()).toMinutes()) <= 5,
                "The Schedule Start Date picked as the current time should be within 5 minutes of now, but the form holds " + picked.format(ProductionPlanTestData.FIELD));
    }

    @When("User opens the Schedule Start Date calendar")
    public void userOpensTheScheduleStartDateCalendar() {
        page().openCalendar("Schedule Start Date *");
    }

    @When("User opens the Schedule End Date calendar")
    public void userOpensTheScheduleEndDateCalendar() {
        page().openCalendar("Schedule End Date *");
    }

    @When("User picks today in the calendar")
    public void userPicksTodayInTheCalendar() {
        page().pickDayInCalendar(LocalDate.now());
    }

    @When("User sets the clock to one hour before the current time")
    public void userSetsTheClockToOneHourBeforeTheCurrentTime() {
        page().setClock(LocalDateTime.now().minusHours(1));
    }

    @Then("the Schedule Start Date should not be set to a time before now")
    public void theScheduleStartDateShouldNotBeSetToATimeBeforeNow() {
        String shown = page().fieldValue("Schedule Start Date *");
        boolean refused = shown.isEmpty() || !ProductionPlanTestData.fromField(shown).isBefore(LocalDateTime.now().minusMinutes(1));
        Assert.assertTrue(refused, "The Schedule Start Date should refuse a time earlier than now, but the form accepted \"" + shown + "\"");
    }

    @Then("the calendar should show today selected")
    public void theCalendarShouldShowTodaySelected() {
        Assert.assertEquals(page().calendarSelectedDay(), ProductionPlanCreatePage.calendarDay(LocalDate.now()), "Schedule date calendar: day shown as selected when it opens (today expected)");
    }

    @Then("every day before today in the calendar should be disabled")
    public void everyDayBeforeTodayInTheCalendarShouldBeDisabled() {
        Map<LocalDate, Boolean> days = page().calendarDays();
        List<LocalDate> open = days.entrySet().stream().filter(e -> e.getKey().isBefore(LocalDate.now()) && e.getValue()).map(Map.Entry::getKey).toList();
        Assert.assertEquals(open, List.of(), "Schedule date calendar: past days that can still be picked (all days before today should be disabled)");
    }

    @Then("every day before {string} in the calendar should be disabled")
    public void everyDayBeforeInTheCalendarShouldBeDisabled(String when) {
        LocalDate first = ProductionPlanTestData.day(when);
        Map<LocalDate, Boolean> days = page().calendarDays();
        Assert.assertTrue(days.keySet().stream().anyMatch(d -> d.isBefore(first)), "The Schedule date calendar should show days before " + first + " (greyed out), but it shows none to check");
        List<LocalDate> open = days.entrySet().stream().filter(e -> e.getKey().isBefore(first) && e.getValue()).map(Map.Entry::getKey).toList();
        Assert.assertEquals(open, List.of(), "Schedule date calendar: days before " + first + " that can still be picked (all should be disabled)");
    }

    @Then("today and every later day of this month should be enabled")
    public void todayAndEveryLaterDayOfThisMonthShouldBeEnabled() {
        Map<LocalDate, Boolean> days = page().calendarDays();
        Assert.assertFalse(days.isEmpty(), "The Schedule date calendar should show the days of this month, but it shows none");
        List<LocalDate> closed = days.entrySet().stream().filter(e -> !e.getKey().isBefore(LocalDate.now()) && !e.getValue()).map(Map.Entry::getKey).toList();
        Assert.assertEquals(closed, List.of(), "Schedule date calendar: days from today on that cannot be picked (all should be enabled)");
    }

    @Then("the calendar's {string} button should be disabled")
    public void theCalendarsButtonShouldBeDisabled(String label) {
        Assert.assertFalse(page().isCalendarButtonEnabled(label), "The Schedule date calendar's \"" + label + "\" button should be disabled, but it is enabled");
    }

    @When("User cancels the calendar")
    public void userCancelsTheCalendar() {
        page().cancelCalendar();
    }

    @When("User cancels the clock")
    public void userCancelsTheClock() {
        page().cancelClock();
    }

    // ═══════════════════════════════════════════════════════
    //  PRODUCT SHEET
    // ═══════════════════════════════════════════════════════

    @When("User clicks the Add Products {string} button")
    public void userClicksTheAddProductsButton(String button) {
        page().openProductSheet();
    }

    @Then("the {string} sheet should be displayed")
    public void theSheetShouldBeDisplayed(String title) {
        boolean shown = title.equals("Raw Material List") ? page().isRawMaterialSheetDisplayed() : page().isSheetDisplayed(title);
        if (!shown) Assert.fail("The \"" + title + "\" sheet should be open but is not. On screen instead: " + page().visibleMessages());
    }

    @When("User ticks the product {string}")
    public void userTicksTheProduct(String product) {
        page().tickProduct(product);
        context.set(TICKED_PRODUCT, product);
    }

    @When("User unticks the product {string}")
    public void userUnticksTheProduct(String product) {
        page().untickProduct(product);
    }

    @When("User ticks the first {string} product")
    public void userTicksTheFirstProduct(String group) {
        context.set(TICKED_PRODUCT, page().tickFirstProductOf(group));
    }

    @Then("the {string} products should read {string}")
    public void theProductsShouldRead(String group, String selected) {
        Assert.assertEquals(page().groupSelected(group), selected, "Select Products sheet: selection counter of the \"" + group + "\" products");
    }

    @When("User notes the {string} product count")
    public void userNotesTheProductCount(String group) {
        context.set(NOTED_PRODUCTS, String.valueOf(page().groupCount(group)));
    }

    @Then("the {string} product count should equal the noted count")
    public void theProductCountShouldEqualTheNotedCount(String group) {
        Assert.assertEquals(String.valueOf(page().groupCount(group)), noted(NOTED_PRODUCTS), "Select Products sheet: product count of the \"" + group + "\" group, against the count noted earlier");
    }

    @Then("the {string} products should read every noted product as selected")
    public void theProductsShouldReadEveryNotedProductAsSelected(String group) {
        Assert.assertEquals(page().groupSelected(group), noted(NOTED_PRODUCTS) + " selected", "Select Products sheet: selection counter of the \"" + group + "\" products (every product of the group should be selected)");
    }

    @When("User clicks {string} for the {string} products")
    public void userClicksForTheProducts(String button, String group) {
        page().clickGroupSelectAll(group);
    }

    @Then("the product sheet should show a {string} field")
    public void theProductSheetShouldShowAField(String hint) {
        Assert.assertTrue(page().isSheetSearchShown(hint), "The Select Products sheet should show a \"" + hint + "\" search field, but it does not");
    }

    @Then("the product sheet should show the {string} group with its count")
    public void theProductSheetShouldShowTheGroupWithItsCount(String group) {
        Assert.assertEquals(page().groupCount(group), page().groupItemCount(group), "Select Products sheet: the count shown next to the \"" + group + "\" group (found) should equal the number of products listed under it (expected)");
    }

    @Then("the product sheet Submit button should be disabled")
    public void theProductSheetSubmitButtonShouldBeDisabled() {
        Assert.assertFalse(page().isSheetSubmitEnabled(), "The Select Products sheet Submit should be disabled while no product is ticked, but it is enabled");
    }

    @Then("the product sheet Submit button should be enabled")
    public void theProductSheetSubmitButtonShouldBeEnabled() {
        Assert.assertTrue(page().isSheetSubmitEnabled(), "The Select Products sheet Submit should be enabled once a product is ticked, but it is disabled");
    }

    @When("User searches the product sheet for {string}")
    public void userSearchesTheProductSheetFor(String text) {
        page().searchProducts(text);
    }

    @When("User clears the product sheet search")
    public void userClearsTheProductSheetSearch() {
        page().clearProductSearch();
    }

    @Then("the product sheet should list only {string}")
    public void theProductSheetShouldListOnly(String product) {
        Assert.assertEquals(page().sheetProducts(), List.of(product), "Select Products sheet: products listed after the search (only this one expected)");
    }

    @Then("the product sheet should list {string}")
    public void theProductSheetShouldList(String product) {
        Assert.assertTrue(page().sheetListsProduct(product), "The Select Products sheet should list the product \"" + product + "\", but it does not");
    }

    @Then("the product sheet should not list {string}")
    public void theProductSheetShouldNotList(String product) {
        Assert.assertFalse(page().sheetListsProduct(product), "The Select Products sheet should not list the product \"" + product + "\", but it does");
    }

    @When("User clicks Submit on the product sheet")
    public void userClicksSubmitOnTheProductSheet() {
        page().submitProductSheet();
    }

    // ═══════════════════════════════════════════════════════
    //  ADD NEW PRODUCT POPUP
    // ═══════════════════════════════════════════════════════

    @When("User clicks the product sheet {string} button")
    public void userClicksTheProductSheetButton(String button) {
        page().openNewProductPopup();
    }

    @Then("the {string} popup should be displayed")
    public void thePopupShouldBeDisplayed(String title) {
        if (!page().isPopupDisplayed(title)) Assert.fail("The \"" + title + "\" popup should be open but is not. On screen instead: " + page().visibleMessages());
    }

    @Then("the {string} field of the new product should be visible")
    public void theFieldOfTheNewProductShouldBeVisible(String label) {
        Assert.assertTrue(page().isNewProductFieldVisible(label), "The Add New Product popup should show the \"" + label + "\" field, but it does not");
    }

    @When("User enters a new automation Product Name")
    public void userEntersANewAutomationProductName() {
        String name = ProductionPlanTestData.newProductName();
        page().typeNewProductField("Product Name *", name);
        context.set(NEW_PRODUCT, name);
    }

    @When("User enters {string} as the new product's Product Name")
    public void userEntersAsTheNewProductsProductName(String name) {
        page().typeNewProductField("Product Name *", name);
    }

    @When("User chooses {string} as the new product's Product UOM")
    public void userChoosesAsTheNewProductsProductUOM(String uom) {
        page().chooseNewProductOption("Product UOM *", uom);
    }

    @When("User chooses {string} as the new product's Conversion UOM")
    public void userChoosesAsTheNewProductsConversionUOM(String uom) {
        page().chooseNewProductOption("Conversion UOM *", uom);
    }

    @When("User enters {string} as the new product's Conversion Value")
    public void userEntersAsTheNewProductsConversionValue(String value) {
        page().typeNewProductField("Conversion Value *", value);
    }

    @When("User clears the new product's Conversion Value")
    public void userClearsTheNewProductsConversionValue() {
        page().clearNewProductField("Conversion Value *");
    }

    @When("User clicks Submit on the Add New Product popup")
    public void userClicksSubmitOnTheAddNewProductPopup() {
        page().submitNewProduct();
    }

    @Then("the new product should be ticked in the product sheet")
    public void theNewProductShouldBeTickedInTheProductSheet() {
        String product = noted(NEW_PRODUCT);
        page().noteNewProduct(product);
        context.set(TICKED_PRODUCT, product);
        Assert.assertTrue(page().isProductTicked(product), "The product \"" + product + "\" just saved in the Add New Product popup should come back ticked in the Select Products sheet, but it is not ticked");
    }

    @Then("the new product's {string} field should show {string}")
    public void theNewProductsFieldShouldShow(String label, String error) {
        Assert.assertEquals(page().newProductFieldError(label), error, "Add New Product popup: validation message under \"" + label + "\"");
    }

    @When("User closes the Add New Product popup with its X")
    public void userClosesTheAddNewProductPopupWithItsX() {
        page().closeNewProductPopup();
    }

    // ═══════════════════════════════════════════════════════
    //  PRODUCTS ON THE FORM
    // ═══════════════════════════════════════════════════════

    @Then("the Add Products count should read {string}")
    public void theAddProductsCountShouldRead(String count) {
        Assert.assertEquals(page().addProductsCount(), count, "Add Production Plan form: count next to Add Products");
    }

    @Then("the Add Products count should equal the noted {string} product count")
    public void theAddProductsCountShouldEqualTheNotedProductCount(String group) {
        Assert.assertEquals(page().addProductsCount(), noted(NOTED_PRODUCTS), "Add Production Plan form: count next to Add Products, against the \"" + group + "\" product count noted in the Select Products sheet");
    }

    @Then("the product {string} should be on the form")
    public void theProductShouldBeOnTheForm(String product) {
        Assert.assertTrue(page().isProductOnForm(product), "The product \"" + product + "\" should be listed on the Add Production Plan form, but it is not");
    }

    @Then("the product {string} should not be on the form")
    public void theProductShouldNotBeOnTheForm(String product) {
        Assert.assertFalse(page().isProductOnForm(product), "The product \"" + product + "\" should no longer be listed on the Add Production Plan form, but it still is");
    }

    @Then("the ticked product should be on the form")
    public void theTickedProductShouldBeOnTheForm() {
        theProductShouldBeOnTheForm(noted(TICKED_PRODUCT));
    }

    @Then("the new product should be on the form")
    public void theNewProductShouldBeOnTheForm() {
        theProductShouldBeOnTheForm(noted(NEW_PRODUCT));
    }

    @When("User removes the product {string} from the form")
    public void userRemovesTheProductFromTheForm(String product) {
        page().removeProduct(product);
    }

    @When("User enters {string} as the Target Quantity of {string}")
    public void userEntersAsTheTargetQuantityOf(String value, String product) {
        page().typeTarget(product, value);
    }

    @When("User enters {string} as the Target Quantity of the ticked product")
    public void userEntersAsTheTargetQuantityOfTheTickedProduct(String value) {
        page().typeTarget(noted(TICKED_PRODUCT), value);
    }

    @When("User enters {string} as the Target Quantity of the new product")
    public void userEntersAsTheTargetQuantityOfTheNewProduct(String value) {
        page().typeTarget(noted(NEW_PRODUCT), value);
    }

    @Then("the Target Quantity of {string} should read {string}")
    public void theTargetQuantityOfShouldRead(String product, String value) {
        Assert.assertEquals(page().target(product), value, "Add Production Plan form: Target Quantity of the product \"" + product + "\"");
    }

    @Then("the Target Quantity of {string} should be empty")
    public void theTargetQuantityOfShouldBeEmpty(String product) {
        Assert.assertEquals(page().target(product), "", "Add Production Plan form: Target Quantity of the product \"" + product + "\" should be empty");
    }

    @When("User enters {string} as the Instruction of {string}")
    public void userEntersAsTheInstructionOf(String text, String product) {
        page().typeProductInstruction(product, text);
        context.set(PRODUCT_INSTRUCTION + product, text);
    }

    @When("User enters a {int}-character Instruction for {string}")
    public void userEntersACharacterInstructionFor(int length, String product) {
        userEntersAsTheInstructionOf(ProductionPlanTestData.marked("AUTO PRODUCT", length), product);
    }

    @Then("the Instruction of {string} should hold {int} characters")
    public void theInstructionOfShouldHoldCharacters(String product, int length) {
        Assert.assertEquals(page().productInstruction(product).length(), length, "Add Production Plan form: number of characters the Instruction of the product \"" + product + "\" kept");
    }

    // ═══════════════════════════════════════════════════════
    //  RAW MATERIALS
    // ═══════════════════════════════════════════════════════

    @Then("the product {string} should offer Raw Materials")
    public void theProductShouldOfferRawMaterials(String product) {
        Assert.assertTrue(page().offersRawMaterials(product), "The product \"" + product + "\" on the Add Production Plan form should offer a Raw Materials section, but none is shown");
    }

    @Then("the product {string} should not offer Raw Materials")
    public void theProductShouldNotOfferRawMaterials(String product) {
        Assert.assertFalse(page().offersRawMaterials(product), "The product \"" + product + "\" on the Add Production Plan form should not offer Raw Materials, but a Raw Materials section is shown");
    }

    @When("User clicks the Raw Materials {string} of {string}")
    public void userClicksTheRawMaterialsOf(String button, String product) {
        page().openRawMaterialSheet(product);
    }

    @When("User ticks the first raw material")
    public void userTicksTheFirstRawMaterial() {
        context.set(TICKED_RAW_MATERIAL, page().tickFirstRawMaterial());
    }

    @Then("the raw material sheet should read {string}")
    public void theRawMaterialSheetShouldRead(String text) {
        Assert.assertEquals(page().rawMaterialSheetTitle(), "Raw Material List\n" + text, "Raw Material List sheet: title and selection counter");
    }

    @Then("the ticked raw material's quantity should read {string}")
    public void theTickedRawMaterialsQuantityShouldRead(String quantity) {
        Assert.assertEquals(page().rawMaterialQuantity(tickedRawMaterial()), quantity, "Raw Material List sheet: quantity of the ticked raw material \"" + tickedRawMaterial() + "\"");
    }

    @When("User raises the ticked raw material's quantity to {int}")
    public void userRaisesTheTickedRawMaterialsQuantityTo(int quantity) {
        while (Integer.parseInt(page().rawMaterialQuantity(tickedRawMaterial())) < quantity) page().changeRawMaterialQuantity(tickedRawMaterial(), true);
    }

    @When("User lowers the ticked raw material's quantity once")
    public void userLowersTheTickedRawMaterialsQuantityOnce() {
        page().changeRawMaterialQuantity(tickedRawMaterial(), false);
    }

    @When("User clicks Submit on the raw material sheet")
    public void userClicksSubmitOnTheRawMaterialSheet() {
        page().submitRawMaterialSheet();
    }

    @When("User closes the raw material sheet")
    public void userClosesTheRawMaterialSheet() {
        page().closeRawMaterialSheet();
    }

    @When("User notes the raw materials in the sheet")
    public void userNotesTheRawMaterialsInTheSheet() {
        List<String> names = page().rawMaterialNames();
        Assert.assertFalse(names.isEmpty(), "The Raw Material List sheet should list the product's raw materials, but it lists none");
        context.set(NOTED_RAW_MATERIALS, names);
    }

    @When("User clicks {string} on the raw material sheet")
    public void userClicksOnTheRawMaterialSheet(String button) {
        page().clickRawMaterialSheet(button);
    }

    @Then("the raw material sheet should read every noted raw material as selected")
    public void theRawMaterialSheetShouldReadEveryNotedRawMaterialAsSelected() {
        Assert.assertEquals(page().tickedRawMaterialCount(), notedList(NOTED_RAW_MATERIALS).size(), "Raw Material List sheet: raw materials ticked after Select All (every listed raw material expected)");
        Assert.assertEquals(page().rawMaterialSheetTitle(), "Raw Material List\n" + notedList(NOTED_RAW_MATERIALS).size() + " selected", "Raw Material List sheet: title and selection counter after Select All");
    }

    @Then("the raw material sheet button should read {string}")
    public void theRawMaterialSheetButtonShouldRead(String label) {
        Assert.assertEquals(page().rawMaterialSelectAllLabel(), label, "Raw Material List sheet: label of the Select All / Deselect All button");
    }

    @Then("no raw material should be ticked")
    public void noRawMaterialShouldBeTicked() {
        Assert.assertEquals(page().tickedRawMaterialCount(), 0, "Raw Material List sheet: raw materials still ticked (none expected)");
    }

    @When("User searches the raw material sheet for the first noted raw material")
    public void userSearchesTheRawMaterialSheetForTheFirstNotedRawMaterial() {
        page().searchRawMaterials(notedList(NOTED_RAW_MATERIALS).get(0));
    }

    @Then("the raw material sheet should list only the first noted raw material")
    public void theRawMaterialSheetShouldListOnlyTheFirstNotedRawMaterial() {
        String first = notedList(NOTED_RAW_MATERIALS).get(0);
        Assert.assertEquals(page().rawMaterialNames(), List.of(first), "Raw Material List sheet: raw materials listed after searching for \"" + first + "\" (only this one expected)");
    }

    @Then("the Raw Materials count of {string} should read {string}")
    public void theRawMaterialsCountOfShouldRead(String product, String count) {
        Assert.assertEquals(page().rawMaterialsCount(product), count, "Add Production Plan form: Raw Materials count of the product \"" + product + "\"");
    }

    @Then("the Raw Materials count of {string} should equal the noted raw material count")
    public void theRawMaterialsCountOfShouldEqualTheNotedRawMaterialCount(String product) {
        Assert.assertEquals(page().rawMaterialsCount(product), String.valueOf(notedList(NOTED_RAW_MATERIALS).size()), "Add Production Plan form: Raw Materials count of the product \"" + product + "\", against the raw materials listed in its sheet");
    }

    @Then("the ticked raw material should show {int} Serial No and Quantity row(s)")
    public void theTickedRawMaterialShouldShowSerialNoAndQuantityRows(int rows) {
        Assert.assertEquals(page().rawMaterialRowCount(), rows, "Add Production Plan form: Serial No and Quantity rows under the raw material \"" + tickedRawMaterial() + "\"");
    }

    @When("User enters {string} as Serial No {int} of the ticked raw material")
    public void userEntersAsSerialNoOfTheTickedRawMaterial(String value, int row) {
        page().typeRowField("SerialNo", row, value);
    }

    @When("User enters {string} as Quantity {int} of the ticked raw material")
    public void userEntersAsQuantityOfTheTickedRawMaterial(String value, int row) {
        page().typeRowField("Quantity", row, value);
    }

    @Then("Quantity {int} of the ticked raw material should read {string}")
    public void quantityOfTheTickedRawMaterialShouldRead(int row, String value) {
        Assert.assertEquals(page().rowFieldValue("Quantity", row), value, "Add Production Plan form: Quantity in row " + row + " of the raw material \"" + tickedRawMaterial() + "\"");
    }

    @Then("Serial No {int} of the ticked raw material should show {string}")
    public void serialNoOfTheTickedRawMaterialShouldShow(int row, String error) {
        Assert.assertEquals(page().rowFieldError("SerialNo", row), error, "Add Production Plan form: validation message under Serial No in row " + row + " of the ticked raw material");
    }

    @Then("Serial No {int} of the ticked raw material should not show an error")
    public void serialNoOfTheTickedRawMaterialShouldNotShowAnError(int row) {
        Assert.assertEquals(page().rowFieldError("SerialNo", row), "", "Add Production Plan form: Serial No in row " + row + " of the ticked raw material should show no validation message");
    }

    @When("User removes Serial No row {int} of the ticked raw material")
    public void userRemovesSerialNoRowOfTheTickedRawMaterial(int row) {
        page().removeRow(row);
    }

    @When("User enters {string} serial numbers and {string} quantities for every raw material of {string}")
    public void userEntersSerialNumbersAndQuantitiesForEveryRawMaterialOf(String prefix, String quantity, String product) {
        page().fillEveryRawMaterial(product, prefix, quantity);
    }

    @When("User uploads {string} for the ticked raw material")
    public void userUploadsForTheTickedRawMaterial(String file) {
        page().uploadPdf(file);
    }

    @Then("the ticked raw material should show its PDF attached")
    public void theTickedRawMaterialShouldShowItsPdfAttached() {
        Assert.assertTrue(page().hasPdfAttached(), "The raw material \"" + tickedRawMaterial() + "\" on the Add Production Plan form should show its PDF attached after the upload, but no PDF is attached. Messages the app showed: " + page().lastMessages());
    }

    @Then("the ticked raw material should show no PDF attached")
    public void theTickedRawMaterialShouldShowNoPdfAttached() {
        Assert.assertFalse(page().hasPdfAttached(), "The raw material \"" + tickedRawMaterial() + "\" on the Add Production Plan form should have no PDF attached, but a PDF is attached");
    }

    @When("User opens the PDF picker for the ticked raw material")
    public void userOpensThePdfPickerForTheTickedRawMaterial() {
        page().openPdfPicker();
    }

    @Then("the file picker should not offer {string}")
    public void theFilePickerShouldNotOffer(String file) {
        Assert.assertFalse(page().pickerOffers(file), "The raw material's file picker should not offer \"" + file + "\" (PDF files only), but it does");
    }

    @When("User picks {string} in the file picker")
    public void userPicksInTheFilePicker(String file) {
        page().pickFile(file);
    }

    // ═══════════════════════════════════════════════════════
    //  SUBMIT
    // ═══════════════════════════════════════════════════════

    @And("User clicks Submit on the production plan form")
    public void userClicksSubmitOnTheProductionPlanForm() {
        page().submit();
        if (page().isFormClosed(1)) context.set(SUBMITTED, "true");
    }

    @And("User clicks Submit on the production plan form twice quickly")
    public void userClicksSubmitOnTheProductionPlanFormTwiceQuickly() {
        page().submitTwiceQuickly();
        if (page().isFormClosed(1)) context.set(SUBMITTED, "true");
    }

    @Then("the message {string} should be shown")
    public void theMessageShouldBeShown(String message) {
        Assert.assertTrue(page().wasMessageShown(message), "The app should have shown the message \"" + message + "\", but it did not. Messages it showed: " + page().lastMessages());
    }
}
