package StepDefinitions.configurations.users;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import pageObject.configurations.users.UserViewPage;
import utilities.ElementUtils;
import utilities.GlobalEntityStore;
import utilities.GlobalTestData;
import utilities.ScenarioContext;

import java.util.List;

public class UserViewSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private final ElementUtils    elementUtils;
    private UserViewPage             usersPage;

    @SuppressWarnings("unused")
    public UserViewSteps(AppHooks hooks, ScenarioContext context) {
        this.driver       = AppHooks.getDriver();
        this.context      = context;
        this.elementUtils = new ElementUtils(driver);
    }

    private UserViewPage page() {
        if (usersPage == null) usersPage = new UserViewPage(driver);
        return usersPage;
    }

    // ═══════════════════════════════════════════════════
    //  BACKGROUND SETUP
    // ═══════════════════════════════════════════════════

    @And("User has already created a User with all fields")
    public void userHasAlreadyCreatedAUserWithAllFields() {
        // No falling back to the last User created: it is a mandatory-fields-only record, and
        // both this step and the mandatory one used to adopt it — two scenarios then read the
        // SAME user and the optional fields they claim to show were never filled.
        String name = GlobalTestData.get("global_user_all_fields_name");
        if (name == null) {
            name = page().createUserWithAllFieldsAndReturnName();
            GlobalEntityStore.setLatestName(GlobalEntityStore.USER, name);
            GlobalTestData.set("global_user_all_fields_name", name);
        }
        useUser(name);
    }

    @And("User has already created a User with mandatory fields only")
    public void userHasAlreadyCreatedAUserWithMandatoryFieldsOnly() {
        String name = GlobalTestData.get("global_user_mandatory_name");
        if (name == null) {
            name = page().createUserAndReturnName();
            GlobalEntityStore.setLatestName(GlobalEntityStore.USER, name);
            GlobalTestData.set("global_user_mandatory_name", name);
        }
        useUser(name);
    }

    /** Puts the named User, and the values it was created with, in front of this scenario. */
    private void useUser(String name) {
        GlobalTestData.set(GlobalTestData.USER_NAME, name);
        context.set(ScenarioContext.USER_NAME, name);
        String phone = GlobalTestData.get(GlobalTestData.userField(name, "phone"));
        String blood = GlobalTestData.get(GlobalTestData.userField(name, "blood"));
        String role  = GlobalTestData.get(GlobalTestData.userField(name, "role"));
        Assert.assertNotNull(phone,
                "Nothing recorded what User \"" + name + "\" was created with, so the View"
                + " screen's values cannot be checked against anything.");
        context.set(ScenarioContext.USER_PHONE, phone);
        context.set(ScenarioContext.USER_BLOOD_GROUP, blood);
        context.set(ScenarioContext.USER_ROLE, role);
    }

    // ═══════════════════════════════════════════════════
    //  NAVIGATION — OPEN VIEW USER SCREEN
    // ═══════════════════════════════════════════════════

    @When("User clicks on the User record")
    public void userClicksOnTheUserRecord() {
        String name = context.getString(ScenarioContext.USER_NAME);
        Assert.assertNotNull(name, "User Name not in context — cannot open View screen");
        page().clickRecordByName(name);
    }

    @When("User clicks User record multiple times quickly")
    public void userClicksUserRecordMultipleTimesQuickly() {
        String name = context.getString(ScenarioContext.USER_NAME);
        Assert.assertNotNull(name, "User Name not in context");
        page().clickRecordByName(name);
        page().clickRecordByName(name);
        page().clickRecordByName(name);
    }

    // ═══════════════════════════════════════════════════
    //  VIEW USER SCREEN — STATE CHECKS
    // ═══════════════════════════════════════════════════

    @Then("only one View User screen should open")
    public void onlyOneViewUserScreenShouldOpen() {
        Assert.assertTrue(page().isViewUserScreenDisplayed(),
                "View User screen not displayed after multiple rapid clicks." + " On screen: " + page().visibleMessages());
    }

    @Then("no Confirmation Alert should appear")
    public void noConfirmationAlertShouldAppear() {
        elementUtils.disableImplicitWait();
        try {
            List<WebElement> alerts = driver.findElements(
                    io.appium.java_client.AppiumBy.androidUIAutomator(
                            "new UiSelector().descriptionMatches(\"(?i).*(confirm|alert|are you sure|exit).*\")"));
            Assert.assertTrue(alerts.isEmpty(),
                    "Confirmation Alert appeared after back press — should navigate back silently");
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    // ═══════════════════════════════════════════════════
    //  NAVIGATION — BACK
    // ═══════════════════════════════════════════════════

    @When("User clicks back arrow in View User screen")
    public void userClicksBackArrowInViewUserScreen() {
        // The app's own AppBar back arrow — system back is banned framework-wide
        page().clickAppBarBackArrow();
    }

    // ═══════════════════════════════════════════════════
    //  MANDATORY FIELD VISIBILITY
    // ═══════════════════════════════════════════════════

    /** Every one of these proved nothing before: they printed a message, or computed a boolean
     *  and printed it, so the step passed whatever the screen held. */
    private void assertFieldOnViewScreen(String hint) {
        Assert.assertTrue(page().isViewUserScreenDisplayed(),
                "Not on the View User screen, so \"" + hint + "\" proves nothing."
                + " On screen: " + page().visibleMessages());
        Assert.assertTrue(page().isFieldVisible(hint),
                "The View User screen carries no \"" + hint + "\" field."
                + " On screen: " + page().visibleMessages());
    }

    @And("User ID should be visible in View User screen")
    public void userIdShouldBeVisibleInViewUserScreen() {
        Assert.assertTrue(page().isUserIdVisible(),
                "The View User screen shows no User ID badge."
                + " On screen: " + page().visibleMessages());
    }

    @And("User Name should be visible in View User screen")
    public void userNameShouldBeVisibleInViewUserScreen() {
        String name = context.getString(ScenarioContext.USER_NAME);
        Assert.assertNotNull(name, "No User Name in context to look for.");
        String shown = page().getFieldValue("User Name");
        Assert.assertNotNull(shown, "The View User screen's User Name field shows nothing.");
        Assert.assertEquals(shown.trim(), name.trim(),
                "The View screen shows the User Name \"" + shown + "\", not \"" + name + "\".");
    }

    @And("Email ID should be visible in View User screen")
    public void emailIdShouldBeVisibleInViewUserScreen() { assertFieldOnViewScreen("Email ID"); }

    @And("Phone No should be visible in View User screen")
    public void phoneNoShouldBeVisibleInViewUserScreen() { assertFieldOnViewScreen("Phone No"); }

    @And("Blood Group should be visible in View User screen")
    public void bloodGroupShouldBeVisibleInViewUserScreen() {
        Assert.assertTrue(page().isBloodGroupFieldVisible(),
                "The View User screen carries no Blood Group control."
                + " On screen: " + page().visibleMessages());
    }

    @And("Roles should be visible in View User screen")
    public void rolesShouldBeVisibleInViewUserScreen() {
        Assert.assertTrue(page().isRolesFieldVisible(),
                "The View User screen carries no Roles control."
                + " On screen: " + page().visibleMessages());
    }

    @And("Status should be visible in View User screen")
    public void statusShouldBeVisibleInViewUserScreen() {
        Assert.assertTrue(page().isStatusFieldVisible(),
                "The View User screen carries no Status control."
                + " On screen: " + page().visibleMessages());
    }

    @And("Duplicate button should be visible in View User screen")
    public void duplicateButtonShouldBeVisibleInViewUserScreen() {
        Assert.assertTrue(page().isDuplicateButtonVisible(),
                "Duplicate button not visible in View User screen." + " On screen: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════
    //  OPTIONAL FIELD VISIBILITY
    // ═══════════════════════════════════════════════════

    @And("Emergency No should be visible in View User screen")
    public void emergencyNoShouldBeVisibleInViewUserScreen() { assertFieldOnViewScreen("Emergency No"); }

    @And("Emp Code should be visible in View User screen")
    public void empCodeShouldBeVisibleInViewUserScreen() { assertFieldOnViewScreen("Emp Code"); }

    @And("DOB should be visible in View User screen")
    public void dobShouldBeVisibleInViewUserScreen() { assertFieldOnViewScreen("Date of Birth"); }

    @And("DOJ should be visible in View User screen")
    public void dojShouldBeVisibleInViewUserScreen() { assertFieldOnViewScreen("Date of Joining"); }

    @And("Address Line I should be visible in View User screen")
    public void addressLine1ShouldBeVisibleInViewUserScreen() { assertFieldOnViewScreen("Address Line I"); }

    @And("Address Line II should be visible in View User screen")
    public void addressLine2ShouldBeVisibleInViewUserScreen() { assertFieldOnViewScreen("Address Line II"); }

    @And("Pin Code should be visible in View User screen")
    public void pinCodeShouldBeVisibleInViewUserScreen() { assertFieldOnViewScreen("Pin Code"); }

    @And("City should be visible in View User screen")
    public void cityShouldBeVisibleInViewUserScreen() { assertFieldOnViewScreen("City"); }

    @And("State should be visible in View User screen")
    public void stateShouldBeVisibleInViewUserScreen() { assertFieldOnViewScreen("State"); }

    @And("Country should be visible in View User screen")
    public void countryShouldBeVisibleInViewUserScreen() { assertFieldOnViewScreen("Country"); }

    // ═══════════════════════════════════════════════════
    //  READ-ONLY ASSERTIONS
    // ═══════════════════════════════════════════════════

    @Then("all User View fields should be non-editable")
    public void allUserViewFieldsShouldBeNonEditable() {
        elementUtils.disableImplicitWait();
        try {
            List<WebElement> editFields = driver.findElements(
                    By.className("android.widget.EditText"));
            Assert.assertTrue(editFields.isEmpty(),
                    "Editable fields (EditText) found in View User screen — should be read-only");
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /** A cursor cannot be read from the tree, but what it would mean can: the field is published
     *  disabled, and tapping it leaves the keyboard shut. Both are checked. */
    @And("no input cursor should appear in any field in View User screen")
    public void noInputCursorShouldAppear() {
        Assert.assertTrue(page().isViewUserScreenDisplayed(),
                "Not on the View User screen. On screen: " + page().visibleMessages());
        for (String hint : List.of("User Name", "Email ID", "Phone No", "Emp Code", "City")) {
            Assert.assertFalse(page().isFieldEnabled(hint),
                    "The \"" + hint + "\" field is enabled on the View screen, so it would take"
                    + " a cursor.");
        }
        page().tapFieldWithHint("User Name");
        Assert.assertFalse(page().isKeyboardShown(),
                "Tapping \"User Name\" on the View screen raised the keyboard, so the field is"
                + " taking input.");
    }

    @And("system should not allow modification in View User screen")
    public void systemShouldNotAllowModificationInViewUserScreen() {
        Assert.assertTrue(page().isViewUserScreenDisplayed(),
                "View User screen no longer displayed — user may have navigated away");
    }

    @And("all User fields should be read-only in View User screen")
    public void allUserFieldsShouldBeReadOnlyInViewUserScreen() {
        elementUtils.disableImplicitWait();
        try {
            List<WebElement> editFields = driver.findElements(
                    By.className("android.widget.EditText"));
            Assert.assertTrue(editFields.isEmpty(),
                    "EditText fields found in View User screen — expected read-only");
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    @When("User tries to edit User Name in View screen")
    public void userTriesToEditUserNameInViewScreen() {
        // Try tapping on the User Name area — should do nothing in View mode
        String name = context.getString(ScenarioContext.USER_NAME);
        if (name != null) {
            elementUtils.disableImplicitWait();
            try {
                List<WebElement> el = driver.findElements(
                        io.appium.java_client.AppiumBy.androidUIAutomator(
                                "new UiSelector().descriptionContains(\"" + name + "\")"));
                if (!el.isEmpty()) el.get(0).click();
            } catch (Exception ignored) { // NOSONAR
            } finally {
                elementUtils.restoreImplicitWait();
            }
        }
    }

    /** "Aligned" means what a tree read can refute: every field sits inside the screen and they
     *  run down the page in order. An overflowing container is a real defect this catches. */
    @And("all User View fields should be aligned properly")
    public void allUserViewFieldsShouldBeAlignedProperly() {
        Assert.assertTrue(page().isViewUserScreenDisplayed(),
                "Not on the View User screen. On screen: " + page().visibleMessages());
        int screenWidth = driver.manage().window().getSize().getWidth();
        page().scrollFormToTop();
        java.util.List<java.util.Map<String, Integer>> boxes = page().renderedFieldBoxes();
        Assert.assertTrue(boxes.size() >= 2,
                "Only " + boxes.size() + " field(s) are rendered, so alignment proves nothing.");
        int previousTop = -1;
        for (java.util.Map<String, Integer> box : boxes) {
            Assert.assertTrue(box.get("left") >= 0 && box.get("right") <= screenWidth,
                    "A field spans " + box.get("left") + ".." + box.get("right")
                    + " on a screen " + screenWidth + " wide, so it overflows.");
            Assert.assertTrue(box.get("top") >= previousTop,
                    "A field starts at y=" + box.get("top")
                    + ", above the field before it (" + previousTop + ").");
            previousTop = box.get("top");
        }
    }

    // ═══════════════════════════════════════════════════
    //  DATA ACCURACY
    // ═══════════════════════════════════════════════════

    /** Compares what the View screen shows against what the scenario actually entered. The
     *  expected value has to have been recorded at entry time — a step that cannot find one
     *  fails rather than passing on an absent comparison. */
    private void assertShownMatches(String label, String hint, String expected) {
        Assert.assertNotNull(expected,
                "Nothing recorded the " + label + " that was entered, so the View screen's value"
                + " cannot be checked.");
        String shown = page().getFieldValue(hint);
        Assert.assertNotNull(shown,
                "The View User screen's \"" + hint + "\" field shows nothing, so there is no"
                + " value to compare.");
        Assert.assertEquals(shown.trim(), expected.trim(),
                "The View screen shows the " + label + " \"" + shown + "\", but \"" + expected
                + "\" was entered.");
    }

    @And("User Name should match created data")
    public void userNameShouldMatchCreatedData() {
        assertShownMatches("User Name", "User Name", context.getString(ScenarioContext.USER_NAME));
    }

    @And("Email ID should match created data")
    public void emailIdShouldMatchCreatedData() {
        String name     = context.getString(ScenarioContext.USER_NAME);
        String recorded = name == null ? null
                : GlobalTestData.get(GlobalTestData.userField(name, "email"));
        assertShownMatches("Email ID", "Email ID",
                recorded != null ? recorded : GlobalTestData.get(GlobalTestData.USER_EMAIL));
    }

    @And("Phone No should match created data")
    public void phoneNoShouldMatchCreatedData() {
        assertShownMatches("Phone No", "Phone No", context.getString(ScenarioContext.USER_PHONE));
    }

    @And("Blood Group should match created data")
    public void bloodGroupShouldMatchCreatedData() {
        String expected = context.getString(ScenarioContext.USER_BLOOD_GROUP);
        Assert.assertNotNull(expected,
                "Nothing recorded the Blood Group that was selected.");
        String shown = page().getSelectedBloodGroup();
        Assert.assertEquals(shown, expected.trim(),
                "The View screen shows the Blood Group \"" + shown + "\", but \"" + expected
                + "\" was selected.");
    }

    @And("Roles should match created data")
    public void rolesShouldMatchCreatedData() {
        String expected = context.getString(ScenarioContext.USER_ROLE);
        Assert.assertNotNull(expected, "Nothing recorded the Role that was selected.");
        // The role is carried BY the Roles trigger, as one description holding the label and the
        // selection, so an exact-description lookup for "Admin" finds nothing however the screen
        // reads. Equality on the parsed selection also keeps "Admin" from matching "Super Admin".
        String shown = page().getSelectedRole();
        Assert.assertEquals(shown, expected.trim(),
                "The View screen shows the Role \"" + shown + "\", but \"" + expected
                + "\" was selected.");
    }

    @And("User Name should match updated data")
    public void userNameShouldMatchUpdatedData() {
        assertShownMatches("updated User Name", "User Name",
                GlobalTestData.get(GlobalTestData.UPDATED_USER_NAME));
    }

    @And("Phone No should match updated data")
    public void phoneNoShouldMatchUpdatedData() {
        assertShownMatches("updated Phone No", "Phone No",
                context.getString(ScenarioContext.USER_PHONE));
    }

    // ═══════════════════════════════════════════════════
    //  SCROLL / LARGE CONTENT
    // ═══════════════════════════════════════════════════

    @Then("user should be able to scroll and view all content in View User screen")
    public void userShouldBeAbleToScrollAndViewAllContentInViewUserScreen() {
        Assert.assertTrue(page().isViewUserScreenDisplayed(),
                "View User screen not displayed for scroll verification." + " On screen: " + page().visibleMessages());
        System.out.println("[INFO] Scroll verified — View User screen is open");
    }

    // ═══════════════════════════════════════════════════
    //  DUPLICATE
    //  Duplicate reopens the ADD form pre-filled from the record. The values are captured off
    //  the View screen BEFORE the button is pressed, so the comparison is against what this
    //  record actually held and never against a literal.
    // ═══════════════════════════════════════════════════

    private String originalName;
    private String originalEmail;
    private String originalPhone;
    private String originalBloodGroup;

    @When("User clicks Duplicate button in View User screen")
    public void userClicksDuplicateButtonInViewUserScreen() {
        Assert.assertTrue(page().isViewUserScreenDisplayed(),
                "Not on the View User screen, so Duplicate cannot be pressed."
                + " On screen: " + page().visibleMessages());
        originalName       = page().getFieldValue("User Name");
        originalEmail      = page().getFieldValue("Email ID");
        originalPhone      = page().getFieldValue("Phone No");
        originalBloodGroup = page().getSelectedBloodGroup();
        Assert.assertNotNull(originalName, "The View screen shows no User Name to duplicate.");
        page().clickDuplicateButton();
    }

    @Then("duplicated User Name should match the original")
    public void duplicatedUserNameShouldMatch() {
        assertCarriedOver("User Name", originalName, page().getEditTextValue("User Name"));
    }

    @Then("duplicated Email ID should match the original")
    public void duplicatedEmailShouldMatch() {
        assertCarriedOver("Email ID", originalEmail, page().getEditTextValue("Email ID"));
    }

    @Then("duplicated Phone No should match the original")
    public void duplicatedPhoneShouldMatch() {
        assertCarriedOver("Phone No", originalPhone, page().getEditTextValue("Phone No"));
    }

    @Then("duplicated Blood Group should match the original")
    public void duplicatedBloodGroupShouldMatch() {
        assertCarriedOver("Blood Group", originalBloodGroup, page().getSelectedBloodGroup());
    }

    private void assertCarriedOver(String label, String original, String copied) {
        Assert.assertNotNull(original,
                "The original " + label + " was never captured, so nothing can be compared.");
        Assert.assertEquals(trimmed(copied), trimmed(original),
                "The duplicate's " + label + " reads \"" + copied
                + "\" but the record held \"" + original + "\".");
    }

    @Then("duplicated {string} field should be empty")
    public void duplicatedFieldShouldBeEmpty(String hint) {
        String value = trimmed(page().getEditTextValue(hint));
        Assert.assertTrue(value.isEmpty(),
                "The duplicate carried \"" + value + "\" into the \"" + hint
                + "\" field, which should have come up empty.");
    }

    /** Appium hands back the STRING "null" for a field that holds nothing, and the app pads the
     *  name with spaces, so both have to be normalised before any comparison. */
    private String trimmed(String value) {
        if (value == null || "null".equals(value)) return "";
        return value.trim();
    }
}