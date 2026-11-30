package StepDefinitions.configurations.scraps;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.scraps.ScrapCreatePage;
import pageObject.configurations.scraps.ScrapUpdatePage;
import utilities.DataGenerator;

public class ScrapRecordSteps {

    private static final String ALPHABET =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private final AndroidDriver driver;
    private ScrapUpdatePage page;

    @SuppressWarnings("unused")
    public ScrapRecordSteps(AppHooks hooks) {
        this.driver = AppHooks.getDriver();
    }

    private ScrapUpdatePage page() {
        if (page == null) {
            page = new ScrapUpdatePage(driver);
        }
        return page;
    }

    // ═══════════════════════════════════════════════════════════
    //  THE SHARED RECORD
    // ═══════════════════════════════════════════════════════════

    @And("User has a Scrap with every field filled")
    public void userHasAScrapWithEveryFieldFilled() {
        ensureSharedScrap("view", true);
    }

    @And("User has a Scrap to update")
    public void userHasAScrapToUpdate() {
        ensureSharedScrap("update", true);
    }

    @And("User has a Scrap for Product Subscription")
    public void userHasAScrapForSubscription() {
        ensureSharedScrap("subscription", false);
        new pageObject.configurations.scraps.ScrapProductSubscriptionPage(driver)
                .clearSubscriptionsFor(ScrapContext.sharedName());
    }

    /**
     * Each feature gets its OWN record. They run in file order, so a record shared between them
     * arrives at the next feature carrying whatever the last one did to it — a View scenario
     * asserting the type it was created with then fails because an Update scenario changed it.
     */
    private void ensureSharedScrap(String purpose, boolean withDescription) {
        boolean sameRecordStillServes = purpose.equals(ScrapContext.sharedPurpose())
                && ScrapContext.hasSharedName()
                && page().recordExists(ScrapContext.sharedName());
        if (sameRecordStillServes) {
            page().closeSearch();
            ScrapContext.notedName(ScrapContext.sharedName());
            ScrapContext.notedDescription(ScrapContext.sharedDescription());
            return;
        }
        ScrapContext.sharedPurpose(purpose);
        String name = DataGenerator.randomScrapName();
        String description = withDescription ? "Shared scrap description" : "";
        createScrap(name, description, "Process", "Length", null);
        ScrapContext.sharedName(name);
        ScrapContext.sharedDescription(description);
        ScrapContext.notedName(name);
        ScrapContext.notedDescription(description);
        ScrapContext.sharedType("Process");
        ScrapContext.sharedMetric("Length");
        ScrapContext.sharedUom("Meters");
        Assert.assertTrue(page().recordExists(name),
                "The shared Scrap was created but cannot be found by searching. "
                + page().lookupReport(name));
        page().closeSearch();
    }

    @When("User creates a Scrap with no Description")
    public void userCreatesAScrapWithNoDescription() {
        String name = DataGenerator.randomScrapName();
        createScrap(name, "", "Process", "Length", null);
        rememberAsCurrent(name, "", "Process", "Length", "Meters");
    }

    @When("^User creates a Scrap with a (\\d+) character name and a (\\d+) character Description$")
    public void userCreatesAScrapAtTheLimits(int nameLength, int descriptionLength) {
        String name = textOf(nameLength);
        String description = textOf(descriptionLength);
        createScrap(name, description, "Process", "Length", null);
        rememberAsCurrent(name, description, "Process", "Length", "Meters");
    }

    @When("User creates a Scrap with Matrics left as None and UOM {string}")
    public void userCreatesAScrapWithMatricsNone(String unit) {
        String name = DataGenerator.randomScrapName();
        createScrap(name, "", "Process", null, unit);
        rememberAsCurrent(name, "", "Process", "None", unit);
    }

    @When("User creates a second Scrap for Product Subscription")
    public void userCreatesASecondScrap() {
        String name = DataGenerator.randomScrapName();
        createScrap(name, "", "Damage", "Weight", null);
        ScrapContext.secondName(name);
    }

    @When("User creates a throwaway Scrap to rename")
    public void userCreatesAThrowaway() {
        String name = DataGenerator.randomScrapName();
        createScrap(name, "", "Process", "Length", null);
        ScrapContext.throwawayName(name);
    }

    private void rememberAsCurrent(String name, String description,
                                   String type, String metric, String unit) {
        ScrapContext.typedName(name);
        ScrapContext.typedDescription(description);
        ScrapContext.notedName(name);
        ScrapContext.notedDescription(description);
        ScrapContext.current(type, metric, unit);
    }

    private void createScrap(String name, String description,
                             String type, String metric, String unit) {
        page().closeSearch();
        page().clickAdd();
        page().enterName(name);
        Assert.assertEquals(page().nameValue(), name.trim(),
                "The Scrap Name did not land on the form before Submit.");
        if (!description.isEmpty()) {
            page().enterDescription(description);
            Assert.assertEquals(page().descriptionValue().length(), description.length(),
                    "The Description did not land on the form before Submit: the field holds "
                    + page().descriptionValue().length() + " of " + description.length()
                    + " characters.");
        }
        page().selectOption(ScrapCreatePage.SCRAP_TYPE, type);
        if (metric != null) {
            page().selectOption(ScrapCreatePage.MATRICS, metric);
        }
        if (unit != null) {
            page().selectOption(ScrapCreatePage.UOM, unit);
        }
        page().clickSubmit();
        Assert.assertTrue(page().waitForCreateSaved(),
                "The Scrap \"" + name + "\" was not saved. On screen: " + page().onScreen());
    }

    private String textOf(int length) {
        String token = Long.toString(System.nanoTime() % 1_000_000L);
        StringBuilder text = new StringBuilder(length);
        if (length >= token.length() + 4) {
            text.append(token);
        }
        while (text.length() < length) {
            text.append(ALPHABET.charAt(text.length() % ALPHABET.length()));
        }
        return text.substring(0, length);
    }

    // ═══════════════════════════════════════════════════════════
    //  SEARCHING FOR A KNOWN RECORD
    // ═══════════════════════════════════════════════════════════

    @When("User enters newly created Scrap Name")
    public void userSearchesForTheNewScrap() { page().typeIntoSearch(ScrapContext.typedName().trim()); }

    @When("User enters the Scrap Name being updated")
    public void userSearchesForTheUpdatedScrap() { page().typeIntoSearch(ScrapContext.sharedName()); }

    @When("User enters the Scrap Name being viewed")
    public void userSearchesForTheViewedScrap() { page().typeIntoSearch(ScrapContext.sharedName()); }

    @When("User enters the Scrap Name being subscribed")
    public void userSearchesForTheSubscribedScrap() { page().typeIntoSearch(ScrapContext.sharedName()); }

    @When("User enters the name of an existing Scrap")
    public void userSearchesForAnExistingScrap() {
        String name = ScrapContext.hasSharedName()
                ? ScrapContext.sharedName() : page().rowNames().get(0);
        ScrapContext.notedName(name);
        page().typeIntoSearch(name);
    }

    @When("User enters a Scrap Name that does not exist")
    public void userSearchesForNothing() { page().typeIntoSearch("ZZZnotascrapZZZ"); }

    // ═══════════════════════════════════════════════════════════
    //  OPENING A RECORD
    // ═══════════════════════════════════════════════════════════

    @When("User clicks on the Scrap record")
    public void userClicksTheRecord() { page().openRecord(nameInPlay()); }

    @When("User clicks on the Scrap record multiple times quickly")
    public void userClicksTheRecordRapidly() { page().openRecordMultipleTimes(nameInPlay()); }

    @When("User opens the View popup for the Scrap being viewed")
    public void userOpensTheViewPopup() { openView(ScrapContext.sharedName()); }

    @When("User opens the View popup for the Scrap being updated")
    public void userOpensTheViewPopupForTheUpdated() { openView(ScrapContext.sharedName()); }

    @When("User opens the View popup for that Scrap")
    public void userOpensTheViewPopupForThatScrap() { openView(ScrapContext.notedName()); }

    @When("User opens the Edit popup for the Scrap being updated")
    public void userOpensTheEditPopup() { openEdit(ScrapContext.sharedName()); }

    @When("User opens the Edit popup for the Scrap being viewed")
    public void userOpensTheEditPopupForTheViewed() { openEdit(ScrapContext.sharedName()); }

    @When("User opens the Edit popup for that Scrap")
    public void userOpensTheEditPopupForThatScrap() {
        ScrapContext.editingShared(false);
        openEdit(ScrapContext.notedName());
    }

    @When("User opens the Edit popup for the throwaway Scrap")
    public void userOpensTheEditPopupForTheThrowaway() {
        ScrapContext.editingShared(false);
        openEdit(ScrapContext.throwawayName());
    }

    private void openView(String name) {
        findOnList(name);
        page().openRecord(name);
    }

    private void openEdit(String name) {
        findOnList(name);
        page().swipeRowOpen(name);
        page().clickRowEdit();
    }

    private void findOnList(String name) {
        Assert.assertNotNull(page().findRecord(name),
                "That Scrap cannot be found. " + page().lookupReport(name));
    }

    private String nameInPlay() {
        try {
            return ScrapContext.typedName().trim();
        } catch (IllegalStateException nothingTyped) {
            return ScrapContext.sharedName();
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  THE ROW ACTIONS
    // ═══════════════════════════════════════════════════════════

    @When("User swipes the Scrap row right to left")
    public void userSwipesTheRow() { page().swipeRowOpen(nameInPlay()); }

    @When("User swipes the Scrap row left to right")
    public void userSwipesTheRowBack() { page().swipeRowClosed(nameInPlay()); }

    @When("User swipes the first Scrap row right to left")
    public void userSwipesTheFirstRow() { page().swipeRowOpen(0); }

    @When("User swipes the second Scrap row right to left")
    public void userSwipesTheSecondRow() { page().swipeRowOpen(1); }

    @Then("Edit button should be visible on the Scrap row")
    public void editShouldBeVisible() {
        Assert.assertTrue(page().isRowEditVisible(),
                "The swipe revealed no Edit button. On screen: " + page().onScreen());
    }

    @Then("Delete button should be visible on the Scrap row")
    public void deleteShouldBeVisible() {
        Assert.assertTrue(page().isRowDeleteVisible(), "The swipe revealed no Delete button.");
    }

    @Then("Edit button should not be visible on the Scrap row")
    public void editShouldNotBeVisible() {
        Assert.assertTrue(page().isRowEditAbsent(), "The row still shows its Edit button.");
    }

    @Then("Delete button should not be visible on the Scrap row")
    public void deleteShouldNotBeVisible() {
        Assert.assertTrue(page().isRowDeleteAbsent(), "The row still shows its Delete button.");
    }

    @Then("only one Edit button should be visible on the list")
    public void onlyOneEditShouldBeVisible() {
        Assert.assertEquals(page().openRowActionCount(), 1,
                page().openRowActionCount() + " rows are swiped open at once.");
    }

    @Then("the second Scrap row should show its Edit button")
    public void secondRowShouldShowEdit() {
        Assert.assertTrue(page().isRowEditVisible(), "The second row shows no Edit button.");
    }

    @When("User clicks Edit button on the Scrap row")
    public void userClicksRowEdit() { page().clickRowEdit(); }

    @When("User long presses on the Scrap record")
    public void userLongPressesTheRecord() { page().longPressRow(ScrapContext.sharedName()); }

    @When("User long presses on the first Scrap row")
    public void userLongPressesTheFirstRow() { page().longPressRow(0); }

    @When("User long presses on the second Scrap row")
    public void userLongPressesTheSecondRow() { page().longPressRow(1); }

    // ═══════════════════════════════════════════════════════════
    //  WHAT THE VIEW POPUP SHOWS
    // ═══════════════════════════════════════════════════════════

    @Then("Scrap Name shown should be the name that was created")
    public void shownNameShouldBeTheCreatedOne() {
        Assert.assertEquals(page().nameValue(), ScrapContext.notedName(),
                "The View popup shows a different name from the one created.");
    }

    @Then("Scrap Name shown should be the name that was entered")
    public void shownNameShouldBeTheTypedOne() {
        Assert.assertEquals(page().nameValue(), ScrapContext.typedName().trim(),
                "The View popup shows a different name from the one entered.");
    }

    @Then("Scrap Name shown should be the name that was noted")
    public void shownNameShouldBeTheNotedOne() {
        Assert.assertEquals(page().nameValue(), ScrapContext.notedName(),
                "The View popup shows a different name from the one noted.");
    }

    @Then("Scrap Name shown should be the name being updated")
    public void shownNameShouldBeTheSharedOne() {
        Assert.assertEquals(page().nameValue(), ScrapContext.sharedName(),
                "The View popup shows a different name from the shared Scrap's.");
    }

    @Then("Scrap Name shown should match the name on the row")
    public void shownNameShouldMatchTheRow() {
        Assert.assertEquals(page().nameValue(), page().nameOf(ScrapContext.notedRowDescription()),
                "The View popup shows a different name from the row it was opened from.");
    }

    @Then("^Scrap Name shown should hold exactly (\\d+) characters?$")
    public void shownNameShouldHoldExactly(int length) {
        Assert.assertEquals(page().nameValue().length(), length,
                "The View popup shows a name of " + page().nameValue().length() + " character(s).");
    }

    @Then("Description shown should be the description that was created")
    public void shownDescriptionShouldBeTheCreatedOne() {
        Assert.assertEquals(page().descriptionValue(), ScrapContext.sharedDescription(),
                "The View popup shows a different description from the one created.");
    }

    @Then("Description shown should be the description that was entered")
    public void shownDescriptionShouldBeTheTypedOne() {
        Assert.assertEquals(page().descriptionValue(), ScrapContext.typedDescription(),
                "The View popup shows a different description from the one entered.");
    }

    @Then("Description shown should be unchanged")
    public void shownDescriptionShouldBeUnchanged() {
        Assert.assertEquals(page().descriptionValue(), ScrapContext.notedDescription(),
                "The description changed when only the name was updated.");
    }

    @Then("Description shown should be empty")
    public void shownDescriptionShouldBeEmpty() {
        Assert.assertEquals(page().descriptionValue(), "",
                "The View popup shows the description \"" + page().descriptionValue() + "\".");
    }

    @Then("Description shown should not read {string}")
    public void shownDescriptionShouldNotRead(String placeholder) {
        Assert.assertNotEquals(page().descriptionValue(), placeholder,
                "The View popup shows the placeholder \"" + placeholder + "\" as a description.");
    }

    @Then("^Description shown should hold exactly (\\d+) characters?$")
    public void shownDescriptionShouldHoldExactly(int length) {
        Assert.assertEquals(page().descriptionValue().length(), length,
                "The View popup shows a description of " + page().descriptionValue().length()
                + " character(s).");
    }

    @Then("every value shown should match what was noted")
    public void everyValueShouldMatch() {
        Assert.assertEquals(page().nameValue(), ScrapContext.notedName(), "The name changed.");
        Assert.assertEquals(page().descriptionValue(), ScrapContext.notedDescription(),
                "The description changed.");
        Assert.assertEquals(page().dropdownSelection(ScrapCreatePage.SCRAP_TYPE),
                ScrapContext.sharedType(), "The scrap type changed.");
        Assert.assertEquals(page().dropdownSelection(ScrapCreatePage.MATRICS),
                ScrapContext.sharedMetric(), "The metric changed.");
        Assert.assertEquals(page().dropdownSelection(ScrapCreatePage.UOM),
                ScrapContext.sharedUom(), "The unit changed.");
    }

    // ═══════════════════════════════════════════════════════════
    //  FIXED CONTROLS ON THE EDIT FORM
    // ═══════════════════════════════════════════════════════════

    @Then("Matrics cannot be opened on the Edit form")
    public void matricsCannotBeOpened() {
        Assert.assertTrue(page().isMatricsFixed(), "The Matrics dropdown opened on the Edit form.");
    }

    @Then("UOM cannot be opened on the Edit form")
    public void uomCannotBeOpened() {
        Assert.assertTrue(page().isUomFixed(), "The UOM dropdown opened on the Edit form.");
    }
}
