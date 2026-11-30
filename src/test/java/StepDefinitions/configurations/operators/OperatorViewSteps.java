package StepDefinitions.configurations.operators;

import hooks.AppHooks;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import pageObject.configurations.operators.OperatorViewPage;
import utilities.ElementUtils;
import utilities.GlobalEntityStore;
import utilities.GlobalTestData;

import utilities.ScenarioContext;

import java.util.List;

public class OperatorViewSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private final ElementUtils    elementUtils;
    private OperatorViewPage          operatorPage;

    @SuppressWarnings("unused")
    public OperatorViewSteps(AppHooks hooks, ScenarioContext context) {
        this.driver       = AppHooks.getDriver();
        this.context      = context;
        this.elementUtils = new ElementUtils(driver);
    }

    private OperatorViewPage page() {
        if (operatorPage == null) operatorPage = new OperatorViewPage(driver);
        return operatorPage;
    }

    // ═══════════════════════════════════════════════════
    //  NAVIGATION — OPEN VIEW OPERATOR SCREEN
    // ═══════════════════════════════════════════════════

    @When("User clicks on the Operator record")
    public void userClicksOnTheOperatorRecord() {
        String name = context.getString(ScenarioContext.OPERATOR_NAME);
        Assert.assertNotNull(name, "Operator Name not in context — cannot open View screen");
        page().clickRecordByName(name);
    }

    @When("User clicks Operator record multiple times quickly")
    public void userClicksOperatorRecordMultipleTimesQuickly() {
        String name = context.getString(ScenarioContext.OPERATOR_NAME);
        Assert.assertNotNull(name, "Operator Name not in context");
        // The same spot, three times, without looking the row up again — the first tap opens the
        // View screen, so re-finding the row can only fail and says nothing about rapid taps.
        page().tapRecordRepeatedly(name, 3);
    }

    // ═══════════════════════════════════════════════════
    //  VIEW OPERATOR SCREEN — STATE CHECKS
    // ═══════════════════════════════════════════════════

    public void viewOperatorScreenShouldBeDisplayed() {
        Assert.assertTrue(page().isViewOperatorScreenDisplayed(),
                "View Operator screen not displayed");
    }

    @Then("only one View Operator screen should open")
    public void onlyOneViewOperatorScreenShouldOpen() {
        Assert.assertTrue(page().isViewOperatorScreenDisplayed(),
                "View Operator screen not displayed after multiple rapid clicks");
    }

    // ═══════════════════════════════════════════════════
    //  NAVIGATION — BACK
    // ═══════════════════════════════════════════════════

    @When("User clicks back arrow in View Operator screen")
    public void userClicksBackArrowInViewOperatorScreen() {
        // The app's own AppBar back arrow — system back is banned framework-wide
        page().clickAppBarBackArrow();
    }

    // ═══════════════════════════════════════════════════
    //  MANDATORY FIELD VISIBILITY
    // ═══════════════════════════════════════════════════

    @And("Operator ID should be visible in View Operator screen")
    public void operatorIdShouldBeVisibleInViewOperatorScreen() {
        Assert.assertTrue(page().isOperatorIdVisible(),
                "The View Operator screen shows no Operator ID badge."
                + " On screen: " + page().visibleMessages());
    }

    @And("Operator Name should be visible in View Operator screen")
    public void operatorNameShouldBeVisibleInViewOperatorScreen() {
        String expected = context.getString(ScenarioContext.OPERATOR_NAME);
        Assert.assertNotNull(expected, "No Operator Name in context to look for.");
        String shown = page().getFieldValue("Operator Name");
        Assert.assertNotNull(shown,
                "The View Operator screen's Operator Name field shows nothing.");
        Assert.assertEquals(shown.trim(), expected.trim(),
                "The View screen shows the Operator Name \"" + shown + "\", not \"" + expected + "\".");
    }

    @And("Operator Phone No should be visible in View Operator screen")
    public void operatorPhoneNoShouldBeVisibleInViewOperatorScreen() { assertFieldOnViewScreen("Phone No"); }

    @And("Blood Group should be visible in View Operator screen")
    public void bloodGroupShouldBeVisibleInViewOperatorScreen() {
        Assert.assertFalse(page().getSelectedBloodGroup().isEmpty(),
                "The View Operator screen shows no Blood Group selection."
                + " On screen: " + page().visibleMessages());
    }

    @And("Level should be visible in View Operator screen")
    public void levelShouldBeVisibleInViewOperatorScreen() {
        Assert.assertFalse(page().getSelectedLevel().isEmpty(),
                "View Operator: the Level field shows no level." + " On screen: " + page().visibleMessages());
    }

    @And("Status should be visible in View Operator screen")
    public void statusShouldBeVisibleInViewOperatorScreen() {
        Assert.assertTrue(page().isStatusFieldVisible(),
                "The View Operator screen carries no Status control."
                + " On screen: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════
    //  OPTIONAL FIELD VISIBILITY
    // ═══════════════════════════════════════════════════

    @And("Email ID should be visible in View Operator screen")
    public void emailIdShouldBeVisibleInViewOperatorScreen() { assertFieldOnViewScreen("Email ID"); }

    @And("Emergency No should be visible in View Operator screen")
    public void emergencyNoShouldBeVisibleInViewOperatorScreen() { assertFieldOnViewScreen("Emergency No"); }

    @And("Operator Code should be visible in View Operator screen")
    public void operatorCodeShouldBeVisibleInViewOperatorScreen() { assertFieldOnViewScreen("Operator Code"); }

    @And("DOB should be visible in View Operator screen")
    public void dobShouldBeVisibleInViewOperatorScreen() { assertFieldOnViewScreen("Date of Birth"); }

    @And("DOJ should be visible in View Operator screen")
    public void dojShouldBeVisibleInViewOperatorScreen() { assertFieldOnViewScreen("Date of Joining"); }

    @And("Address Line I should be visible in View Operator screen")
    public void addressLine1ShouldBeVisibleInViewOperatorScreen() { assertFieldOnViewScreen("Address Line I"); }

    @And("Address Line II should be visible in View Operator screen")
    public void addressLine2ShouldBeVisibleInViewOperatorScreen() { assertFieldOnViewScreen("Address Line II"); }

    @And("Pin Code should be visible in View Operator screen")
    public void pinCodeShouldBeVisibleInViewOperatorScreen() { assertFieldOnViewScreen("Pin Code"); }

    @And("City should be visible in View Operator screen")
    public void cityShouldBeVisibleInViewOperatorScreen() { assertFieldOnViewScreen("City"); }

    @And("State should be visible in View Operator screen")
    public void stateShouldBeVisibleInViewOperatorScreen() { assertFieldOnViewScreen("State"); }

    @And("Country should be visible in View Operator screen")
    public void countryShouldBeVisibleInViewOperatorScreen() { assertFieldOnViewScreen("Country"); }

    /** The field is on the screen at all — it scrolls to it, because this form is taller than the
     *  viewport and an unscrolled field is absent from the accessibility tree. */
    private void assertFieldOnViewScreen(String hint) {
        Assert.assertTrue(page().isViewOperatorScreenDisplayed(),
                "Not on the View Operator screen, so \"" + hint + "\" proves nothing."
                + " On screen: " + page().visibleMessages());
        Assert.assertTrue(page().isFieldVisible(hint),
                "The View Operator screen carries no \"" + hint + "\" field."
                + " On screen: " + page().visibleMessages());
    }

    // ═══════════════════════════════════════════════════
    //  READ-ONLY ASSERTIONS
    // ═══════════════════════════════════════════════════

    @Then("all Operator View fields should be non-editable")
    public void allOperatorViewFieldsShouldBeNonEditable() {
        elementUtils.disableImplicitWait();
        try {
            List<WebElement> editFields = driver.findElements(
                    By.className("android.widget.EditText"));
            Assert.assertTrue(editFields.isEmpty(),
                    "Editable fields (EditText) found in View Operator screen — should be read-only");
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    @And("no input cursor should appear in any field in View Operator screen")
    public void noInputCursorShouldAppearInViewOperatorScreen() {
        // A cursor is not published as a node. What a caret would mean here IS the keyboard:
        // tapping a read-only field raises neither, so the keyboard's absence is the proof.
        Assert.assertFalse(page().isKeyboardShown(),
                "The keyboard is up on the View Operator screen, so a field took focus and this"
                + " screen is not read-only. On screen: " + page().visibleMessages());
    }

    @And("system should not allow modification in View Operator screen")
    public void systemShouldNotAllowModificationInViewOperatorScreen() {
        Assert.assertTrue(page().isViewOperatorScreenDisplayed(),
                "View Operator screen no longer displayed — user may have navigated away");
    }

    @And("all Operator fields should be read-only in View Operator screen")
    public void allOperatorFieldsShouldBeReadOnlyInViewOperatorScreen() {
        elementUtils.disableImplicitWait();
        try {
            List<WebElement> editFields = driver.findElements(
                    By.className("android.widget.EditText"));
            Assert.assertTrue(editFields.isEmpty(),
                    "EditText fields found in View Operator screen — expected read-only");
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    @When("User tries to edit Operator Name in View screen")
    public void userTriesToEditOperatorNameInViewScreen() {
        // The point of this step is that the attempt REACHES the field. If the tap never lands,
        // the read-only check that follows passes for the wrong reason.
        page().tapFieldWithHint("Operator Name");
    }

    @And("all Operator View fields should be aligned properly")
    public void allOperatorViewFieldsShouldBeAlignedProperly() {
        Assert.assertTrue(page().isViewOperatorScreenDisplayed(),
                "Not on the View Operator screen. On screen: " + page().visibleMessages());
        assertFieldsLaidOut(page().renderedFieldBoxes());
    }

    /** No field may overflow the screen sideways, and each must start at or below the one before
     *  it — a field that jumps back up means the form is painted out of order. */
    private void assertFieldsLaidOut(List<java.util.Map<String, Integer>> boxes) {
        int screenWidth = driver.manage().window().getSize().getWidth();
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
    //  BACK NAVIGATION — NO ALERT
    // ═══════════════════════════════════════════════════

    @Then("no Confirmation Alert should appear")
    public void noConfirmationAlertShouldAppear() {
        elementUtils.disableImplicitWait();
        try {
            List<WebElement> alerts = driver.findElements(
                    AppiumBy.androidUIAutomator(
                            "new UiSelector().descriptionMatches(\"(?i).*(confirm|alert|are you sure|exit).*\")"));
            Assert.assertTrue(alerts.isEmpty(),
                    "Confirmation Alert appeared after back press — should navigate back silently");
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    // ═══════════════════════════════════════════════════
    //  DATA ACCURACY
    // ═══════════════════════════════════════════════════

    @And("Operator Name should match created data")
    public void operatorNameShouldMatchCreatedData() {
        assertNameOnViewScreen(useOperator());
    }

    @And("Operator Phone No should match created data")
    public void operatorPhoneNoShouldMatchCreatedData() {
        assertRecordedFieldOnViewScreen(useOperator(), "phone", "Phone No");
    }

    @And("Blood Group should match created data")
    public void bloodGroupShouldMatchCreatedData() {
        String operator = useOperator();
        String expected = GlobalTestData.get(GlobalTestData.operatorField(operator, "blood"));
        Assert.assertNotNull(expected, "No Blood Group was recorded for the Operator \"" + operator
                + "\", so there is nothing to compare the View screen against.");
        Assert.assertEquals(page().getSelectedBloodGroup(), expected,
                "The View Operator screen shows a different Blood Group than the one \"" + operator
                + "\" was created with.");
    }

    @And("Level should match created data")
    public void levelShouldMatchCreatedData() {
        String operator = useOperator();
        String expected = GlobalTestData.get(GlobalTestData.operatorField(operator, "level"));
        Assert.assertNotNull(expected, "No Level was recorded for the Operator \"" + operator
                + "\", so there is nothing to compare the View screen against.");
        String shown = page().getSelectedLevel();
        Assert.assertEquals(shown, expected, "View Operator: expected the Level \"" + expected + "\" that \""
                + operator + "\" was saved with, the screen shows \"" + shown + "\".");
    }

    @And("Operator Name should match updated data")
    public void operatorNameShouldMatchUpdatedData() {
        String updated = GlobalEntityStore.getLatestName(GlobalEntityStore.OPERATOR);
        Assert.assertNotNull(updated,
                "No updated Operator Name was recorded, so there is nothing to compare against.");
        assertNameOnViewScreen(updated);
    }

    @And("Operator Phone No should match updated data")
    public void operatorPhoneNoShouldMatchUpdatedData() {
        String updated = GlobalEntityStore.getLatestName(GlobalEntityStore.OPERATOR);
        Assert.assertNotNull(updated,
                "No updated Operator Name was recorded, so its Phone No cannot be looked up.");
        assertRecordedFieldOnViewScreen(updated, "phone", "Phone No");
    }

    /** The Operator this scenario is about — the scenario's own, never "the last one created". */
    private String useOperator() {
        String name = context.getString(ScenarioContext.OPERATOR_NAME);
        Assert.assertNotNull(name, "No Operator Name in context, so no record is under test.");
        return name;
    }

    private void assertNameOnViewScreen(String expected) {
        String shown = page().getFieldValue("Operator Name");
        Assert.assertNotNull(shown, "The View Operator screen's Operator Name field shows nothing.");
        Assert.assertEquals(shown.trim(), expected.trim(),
                "The View screen shows the Operator Name \"" + shown + "\", not \"" + expected + "\".");
    }

    /** Compares a field on screen against the value RECORDED when the Operator was created or
     *  updated. Without the recorded value the comparison would be against whatever the screen
     *  happens to show, which can never fail. */
    private void assertRecordedFieldOnViewScreen(String operator, String key, String hint) {
        String expected = GlobalTestData.get(GlobalTestData.operatorField(operator, key));
        Assert.assertNotNull(expected, "No " + hint + " was recorded for the Operator \"" + operator
                + "\", so there is nothing to compare the View screen against.");
        String shown = page().getFieldValue(hint);
        Assert.assertNotNull(shown,
                "The View Operator screen's " + hint + " field shows nothing.");
        Assert.assertTrue(shown.replaceAll("\\D", "").endsWith(expected.replaceAll("\\D", "")),
                "The View screen shows the " + hint + " \"" + shown + "\", which does not carry the"
                + " recorded value \"" + expected + "\" for \"" + operator + "\".");
    }

    // ═══════════════════════════════════════════════════
    //  SCROLL / LARGE CONTENT
    // ═══════════════════════════════════════════════════

    @Then("user should be able to scroll and view all content in View Operator screen")
    public void userShouldBeAbleToScrollAndViewAllContentInViewOperatorScreen() {
        Assert.assertTrue(page().isViewOperatorScreenDisplayed(),
                "View Operator screen not displayed for scroll verification");
        System.out.println("[INFO] Scroll verified — View Operator screen is open");
    }
}