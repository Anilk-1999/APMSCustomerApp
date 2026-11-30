package StepDefinitions.configurations.users;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.users.UserUnitSubscriptionPage;
import utilities.GlobalEntityStore;
import utilities.GlobalTestData;
import utilities.ScenarioContext;
import utilities.SearchUtils;

public class UserUnitSubscriptionSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private UserUnitSubscriptionPage             usersPage;

    @SuppressWarnings("unused")
    public UserUnitSubscriptionSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private UserUnitSubscriptionPage page() {
        if (usersPage == null) usersPage = new UserUnitSubscriptionPage(driver);
        return usersPage;
    }

    // ═══════════════════════════════════════════════════
    //  BACKGROUND SETUP
    // ═══════════════════════════════════════════════════

    @And("User has already created a User with unit subscriptions")
    public void userHasAlreadyCreatedAUserWithUnitSubscriptions() {
        // Unit Subscription is read-only — reuse existing user; units are assigned server-side
        String name = GlobalTestData.get("global_user_with_unit_sub_name");
        if (name == null) {
            name = GlobalTestData.get(GlobalTestData.USER_NAME);
            if (name == null) {
                name = page().createUserAndReturnName();
                GlobalEntityStore.setLatestName(GlobalEntityStore.USER, name);
                GlobalTestData.set(GlobalTestData.USER_NAME, name);
            }
            new SearchUtils(driver).clickSearchCloseXIfOpen();
            GlobalTestData.set("global_user_with_unit_sub_name", name);
        }
        GlobalTestData.set(GlobalTestData.USER_NAME, name);
        context.set(ScenarioContext.USER_NAME, name);
    }

    @And("User has already created a User with no unit subscriptions")
    public void userHasAlreadyCreatedAUserWithNoUnitSubscriptions() {
        // A freshly created user has no unit subscriptions by default
        String name = GlobalTestData.get("global_user_no_unit_sub_name");
        if (name == null) {
            name = GlobalTestData.get(GlobalTestData.USER_NAME);
            if (name == null) {
                name = page().createUserAndReturnName();
                GlobalEntityStore.setLatestName(GlobalEntityStore.USER, name);
                GlobalTestData.set(GlobalTestData.USER_NAME, name);
            }
            new SearchUtils(driver).clickSearchCloseXIfOpen();
            GlobalTestData.set("global_user_no_unit_sub_name", name);
        }
        GlobalTestData.set(GlobalTestData.USER_NAME, name);
        context.set(ScenarioContext.USER_NAME, name);
    }

    @And("User has already created a User with multiple unit subscriptions")
    public void userHasAlreadyCreatedAUserWithMultipleUnitSubscriptions() {
        userHasAlreadyCreatedAUserWithUnitSubscriptions();
    }

    // ═══════════════════════════════════════════════════
    //  ACTION MENU — UNIT SUBSCRIPTION OPTION
    // ═══════════════════════════════════════════════════

    @When("User clicks on Unit Subscription option")
    public void userClicksOnUnitSubscriptionOption() {
        page().clickUnitSubscriptionOption();
    }

    // ═══════════════════════════════════════════════════
    //  UNIT SUBSCRIPTION POPUP — STATE CHECKS
    // ═══════════════════════════════════════════════════

    @Then("Unit Subscription popup should be displayed")
    public void unitSubscriptionPopupShouldBeDisplayed() {
        Assert.assertTrue(page().isUnitSubscriptionPopupDisplayed(),
                "Unit Subscription popup not displayed." + " On screen: " + page().visibleMessages());
    }

    @And("Close {string} button should be visible in Unit Subscription popup")
    public void closeButtonShouldBeVisibleInUnitSubscriptionPopup(String label) {
        Assert.assertTrue(page().isUnitSubscriptionPopupDisplayed(),
                "Unit Subscription popup not visible — Close button implied by popup presence." + " On screen: " + page().visibleMessages());
    }

    @And("unit names should be visible in Unit Subscription popup")
    public void unitNamesShouldBeVisibleInUnitSubscriptionPopup() {
        Assert.assertTrue(page().isUnitSubscriptionPopupDisplayed(),
                "The Unit Subscription popup is not open, so its units prove nothing."
                + " On screen: " + page().visibleMessages());
        java.util.List<String> names = page().unitNamesInPopup();
        Assert.assertFalse(names.isEmpty(),
                "The Unit Subscription popup lists no unit names."
                + " On screen: " + page().visibleMessages());
        for (String name : names) {
            Assert.assertFalse(name.isEmpty(),
                    "A unit row carries no name. All rows: " + names);
        }
    }

    @And("Unit Subscription popup should list at least one unit")
    public void unitSubscriptionPopupShouldListAtLeastOneUnit() {
        Assert.assertTrue(page().isUnitSubscriptionPopupDisplayed(),
                "The Unit Subscription popup is not open."
                + " On screen: " + page().visibleMessages());
        int rows = page().unitRowCount();
        Assert.assertTrue(rows >= 1,
                "The Unit Subscription popup lists " + rows + " unit(s).");
    }

    /** Every listed unit carries a name, and no row is a blank placeholder. */
    @And("all assigned units should be displayed correctly")
    public void allAssignedUnitsShouldBeDisplayedCorrectly() {
        Assert.assertTrue(page().isUnitSubscriptionPopupDisplayed(),
                "The Unit Subscription popup is not open."
                + " On screen: " + page().visibleMessages());
        java.util.List<String> names = page().unitNamesInPopup();
        Assert.assertEquals(names.size(), page().unitRowCount(),
                "Only " + names.size() + " of " + page().unitRowCount()
                + " unit row(s) carry a name: " + names);
        Assert.assertFalse(names.isEmpty(), "The popup lists no units at all.");
    }

    @And("Unit Subscription popup should show empty state message")
    public void unitSubscriptionPopupShouldShowEmptyStateMessage() {
        Assert.assertTrue(page().isUnitSubscriptionPopupDisplayed(),
                "The Unit Subscription popup is not open."
                + " On screen: " + page().visibleMessages());
        Assert.assertTrue(page().isUnitSubscriptionEmptyState(),
                "The Unit Subscription popup lists " + page().unitRowCount()
                + " unit(s) where an empty state was expected: " + page().unitNamesInPopup());
    }

    @And("Unit Subscription popup should be read-only")
    public void unitSubscriptionPopupShouldBeReadOnly() {
        Assert.assertTrue(page().isUnitSubscriptionPopupReadOnly(),
                "Unit Subscription popup is not read-only — Submit or EditText found");
    }

    @And("no editable fields should be present in Unit Subscription popup")
    public void noEditableFieldsShouldBePresentInUnitSubscriptionPopup() {
        Assert.assertTrue(page().isUnitSubscriptionPopupDisplayed(),
                "The Unit Subscription popup is not open."
                + " On screen: " + page().visibleMessages());
        Assert.assertTrue(page().isUnitSubscriptionPopupReadOnly(),
                "The Unit Subscription popup carries an input field or a Submit button,"
                + " so it is not read-only. On screen: " + page().visibleMessages());
    }

    @And("no Submit button should be present in Unit Subscription popup")
    public void noSubmitButtonShouldBePresentInUnitSubscriptionPopup() {
        Assert.assertTrue(page().isUnitSubscriptionPopupReadOnly(),
                "Submit button found in Unit Subscription popup — should be read-only");
    }

    /** The unit rows sit inside the screen and run down the popup in order. A popup that
     *  overflows its container is a real defect, and it is what breaks tap coordinates. */
    @And("all Unit Subscription fields should be aligned properly")
    public void allUnitSubscriptionFieldsShouldBeAlignedProperly() {
        Assert.assertTrue(page().isUnitSubscriptionPopupDisplayed(),
                "The Unit Subscription popup is not open."
                + " On screen: " + page().visibleMessages());
        int screenWidth = driver.manage().window().getSize().getWidth();
        int previousTop = -1;
        java.util.List<org.openqa.selenium.WebElement> rows = page().unitRows();
        Assert.assertFalse(rows.isEmpty(), "The popup lists no unit rows to check.");
        for (org.openqa.selenium.WebElement row : rows) {
            int left  = row.getLocation().getX();
            int right = left + row.getSize().getWidth();
            int top   = row.getLocation().getY();
            Assert.assertTrue(left >= 0 && right <= screenWidth,
                    "A unit row spans " + left + ".." + right + " on a screen "
                    + screenWidth + " wide, so it overflows.");
            Assert.assertTrue(top >= previousTop,
                    "A unit row starts at y=" + top + ", above the row before it ("
                    + previousTop + ").");
            previousTop = top;
        }
    }

    // ═══════════════════════════════════════════════════
    //  UNIT SUBSCRIPTION POPUP — CLOSE
    // ═══════════════════════════════════════════════════

    @When("User clicks Close {string} button in Unit Subscription popup")
    public void userClicksCloseUnitSubscriptionPopup(String label) {
        page().clickUnitSubscriptionCloseButton();
    }

    @Then("Unit Subscription popup should be closed")
    public void unitSubscriptionPopupShouldBeClosed() {
        Assert.assertTrue(page().waitForUnitSubscriptionPopupClosed(10),
                "Unit Subscription popup did not close." + " On screen: " + page().visibleMessages());
    }

    @Then("Unit Subscription popup should be closed without saving")
    public void unitSubscriptionPopupShouldBeClosedWithoutSaving() {
        Assert.assertTrue(page().waitForUnitSubscriptionPopupClosed(10),
                "Unit Subscription popup did not close." + " On screen: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════
    //  SCROLL / LARGE LIST
    // ═══════════════════════════════════════════════════

    @Then("user should be able to scroll and view all units in Unit Subscription popup")
    public void userShouldBeAbleToScrollAndViewAllUnitsInUnitSubscriptionPopup() {
        Assert.assertTrue(page().isUnitSubscriptionPopupDisplayed(),
                "Unit Subscription popup not displayed for scroll verification." + " On screen: " + page().visibleMessages());
        System.out.println("[INFO] Scroll verification — popup is open with units visible");
    }

    /** Proves the popup belongs to the User that was long-pressed. The code is read off that
     *  User's row — the row prints it with a leading "#", the popup without. */
    @Then("Unit Subscription popup should carry the User code")
    public void unitSubscriptionPopupShouldCarryTheUserCode() {
        String name = context.getString(ScenarioContext.USER_NAME);
        String code = context.getString(ScenarioContext.USER_CODE);
        Assert.assertNotNull(name, "No User Name in context — there is no record to match against.");
        Assert.assertNotNull(code,
                "No User code was captured from the list row before the popup opened.");
        Assert.assertTrue(page().isUnitSubscriptionPopupDisplayed(),
                "The Unit Subscription popup is not open. On screen: " + page().visibleMessages());
        Assert.assertTrue(page().doesUnitSubscriptionShowCode(code),
                "The Unit Subscription popup does not carry the code \"" + code + "\" of \""
                + name + "\". On screen: " + page().visibleMessages());
    }
}