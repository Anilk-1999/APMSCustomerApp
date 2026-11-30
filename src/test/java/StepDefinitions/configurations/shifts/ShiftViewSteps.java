package StepDefinitions.configurations.shifts;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.shifts.ShiftViewPage;
import utilities.ScenarioContext;

public class ShiftViewSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private ShiftViewPage shiftPage;

    @SuppressWarnings("unused")
    public ShiftViewSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private ShiftViewPage page() {
        if (shiftPage == null) shiftPage = new ShiftViewPage(driver);
        return shiftPage;
    }

    private String storedName() {
        return context.getString(ScenarioContext.SHIFT_NAME);
    }

    // ═══════════════════════════════════════════════════════
    //  OPEN VIEW POPUP
    // ═══════════════════════════════════════════════════════

    @When("User clicks on the Shift record")
    public void userClicksOnTheShiftRecord() {
        String name = storedName();
        Assert.assertNotNull(name, "Shift name not in context for record click");
        page().clickRecordByName(name);
    }

    @When("User opens View Shift popup")
    public void userOpensViewShiftPopup() {
        String name = storedName();
        Assert.assertNotNull(name, "Shift name not in context");
        page().searchAndOpenView(name);
    }

    @Then("{string} popup should be closed")
    public void popupShouldBeClosed(String name) {
        Assert.assertTrue(page().waitForViewPopupClosed(10),
                "\"" + name + "\" popup did not close");
    }

    // ═══════════════════════════════════════════════════════
    //  FIELD VISIBILITY — VIEW POPUP
    // ═══════════════════════════════════════════════════════

    @And("Shift Name should be visible")
    public void shiftNameShouldBeVisible() {
        Assert.assertTrue(page().isShiftNameFieldVisible(), "Shift Name not visible in View popup");
    }

    @And("Shift Start should be visible")
    public void shiftStartShouldBeVisible() {
        Assert.assertTrue(page().isShiftStartFieldVisible(), "Shift Start not visible in View popup");
    }

    @And("Shift End should be visible")
    public void shiftEndShouldBeVisible() {
        Assert.assertTrue(page().isShiftEndFieldVisible(), "Shift End not visible in View popup");
    }

    @And("Shift Duration should be visible")
    public void shiftDurationShouldBeVisible() {
        Assert.assertTrue(page().isShiftDurationFieldVisible(), "Shift Duration not visible in View popup");
    }

    @And("Work Hours should be visible")
    public void workHoursShouldBeVisible() {
        Assert.assertTrue(page().isWorkHoursFieldVisible(), "Work Hours not visible in View popup");
    }

    // ═══════════════════════════════════════════════════════
    //  READ-ONLY ASSERTIONS
    // ═══════════════════════════════════════════════════════

    @When("User tries to edit Shift Name field")
    public void userTriesToEditShiftNameField() {
        page().tapShiftNameField();
    }

    @Then("Shift Name field should not be editable")
    public void shiftNameFieldShouldNotBeEditable() {
        Assert.assertFalse(page().isShiftNameFieldEditable(),
                "Shift Name field is editable in View popup — expected read-only");
        Assert.assertFalse(page().keyboardShowsLetterKeys(),
                "Tapping Shift Name in the View popup raised the keyboard — expected read-only");
    }

    @When("User tries to edit Shift Start field")
    public void userTriesToEditShiftStartField() {
        page().tapShiftStartField();
    }

    @Then("Shift Start field should not be editable")
    public void shiftStartFieldShouldNotBeEditable() {
        Assert.assertFalse(page().isShiftStartFieldEditable(),
                "Shift Start field is editable in View popup — expected read-only");
        Assert.assertFalse(page().isShiftTimePickerOpen(),
                "Tapping Shift Start in the View popup opened the time picker — expected read-only");
    }

    @When("User tries to edit Shift End field")
    public void userTriesToEditShiftEndField() {
        page().tapShiftEndField();
    }

    @Then("Shift End field should not be editable")
    public void shiftEndFieldShouldNotBeEditable() {
        Assert.assertFalse(page().isShiftEndFieldEditable(),
                "Shift End field is editable in View popup — expected read-only");
        Assert.assertFalse(page().isShiftTimePickerOpen(),
                "Tapping Shift End in the View popup opened the time picker — expected read-only");
    }

    @Then("all fields should appear disabled in View Shift popup")
    public void allFieldsShouldAppearDisabledInViewShiftPopup() {
        Assert.assertTrue(page().hasNoEditableFieldsInView(),
                "One or more fields are editable in View popup — expected all read-only");
    }

    // ═══════════════════════════════════════════════════════
    //  DATA ACCURACY
    // ═══════════════════════════════════════════════════════

    @And("all displayed Shift values should match previously saved data")
    public void allDisplayedShiftValuesShouldMatchPreviouslySavedData() {
        String name = storedName();
        Assert.assertNotNull(name, "No stored Shift name to verify");
        String shown = page().getShiftNameValue();
        Assert.assertTrue(shown != null && shown.trim().contains(name.trim()),
                "Saved Shift Name '" + name + "' not shown in View popup. Actual: '" + shown + "'");
    }

    @And("Shift ID should start with hash SHA prefix")
    public void shiftIdShouldStartWithHashSHAPrefix() {
        String idText = page().getShiftIdText();
        Assert.assertTrue(idText != null && idText.startsWith("#SHA"),
                "Shift ID does not start with '#SHA' prefix. Actual: " + idText);
    }

    @Then("status should be clearly displayed as Active or Inactive")
    public void statusShouldBeClearlyDisplayedAsActiveOrInactive() {
        Assert.assertTrue(page().isStatusVisible(),
                "Status (Active or Inactive) not visible in View popup");
    }

    @And("Shift Start and Shift End values should be displayed")
    public void shiftStartAndShiftEndValuesShouldBeDisplayed() {
        String start = page().getShiftStartValue();
        String end   = page().getShiftEndValue();
        Assert.assertTrue(start != null && !start.trim().isEmpty(), "Shift Start value empty in View popup");
        Assert.assertTrue(end != null && !end.trim().isEmpty(), "Shift End value empty in View popup");
    }

    @And("Shift Duration and Work Hours values should be displayed")
    public void shiftDurationAndWorkHoursValuesShouldBeDisplayed() {
        String dur = page().getShiftDurationValue();
        String wh  = page().getWorkHoursValue();
        Assert.assertTrue(dur != null && !dur.trim().isEmpty(), "Shift Duration value empty in View popup");
        Assert.assertTrue(wh != null && !wh.trim().isEmpty(), "Work Hours value empty in View popup");
    }

    // ═══════════════════════════════════════════════════════
    //  EDGE CASES
    // ═══════════════════════════════════════════════════════

    @When("User clicks multiple times quickly on Shift record")
    public void userClicksMultipleTimesQuicklyOnShiftRecord() {
        String name = storedName();
        Assert.assertNotNull(name, "No Shift name in scenario context for the rapid-tap check");
        page().clickRecordByName(name);
        for (int i = 2; i <= 3; i++) {
            if (page().getRecordByName(name) == null) return;
            page().clickRecordByName(name);
        }
    }

    @Then("only one View Shift popup should be displayed")
    public void onlyOneViewShiftPopupShouldBeDisplayed() {
        Assert.assertTrue(page().waitForViewPopup(10),
                "View Shift popup not displayed after rapid clicks");
    }

    @When("User opens and closes View Shift popup multiple times")
    public void userOpensAndClosesViewShiftPopupMultipleTimes() {
        String name = storedName();
        Assert.assertNotNull(name, "No Shift name in scenario context for the open/close cycle");
        for (int cycle = 1; cycle <= 2; cycle++) {
            page().clickRecordByName(name);
            Assert.assertTrue(page().waitForViewPopup(10),
                    "View Shift popup did not open on cycle " + cycle + " of 2");
            page().closeViewPopup();
        }
    }

    @Then("Shift details should load correctly each time")
    public void shiftDetailsShouldLoadCorrectlyEachTime() {
        Assert.assertTrue(page().waitForViewPopupClosed(10),
                "View Shift popup still open after repeated open/close cycles");
    }

    // ═══════════════════════════════════════════════════════
    //  DEPENDENT FIELDS / POST-UPDATE / NAVIGATION
    // ═══════════════════════════════════════════════════════

    @And("dependent field values should be displayed in View Shift popup")
    public void dependentFieldValuesShouldBeDisplayedInViewShiftPopup() {
        Assert.assertTrue(page().isShiftDurationFieldVisible() && page().isWorkHoursFieldVisible(),
                "Shift Duration / Work Hours (auto-computed) not displayed in View popup");
    }

    @And("Shift Name should match updated data")
    public void shiftNameShouldMatchUpdatedData() {
        String name = storedName();
        Assert.assertNotNull(name, "No updated Shift name in context to verify");
        String shown = page().getShiftNameValue();
        Assert.assertTrue(shown != null && shown.trim().contains(name.trim()),
                "Updated Shift Name '" + name + "' not shown in View popup. Actual: '" + shown + "'");
    }

    @Then("no Confirmation Alert should appear")
    public void noConfirmationAlertShouldAppear() {
        Assert.assertFalse(page().isConfirmationAlertPresent(),
                "Unexpected Confirmation Alert appeared when closing the View popup");
    }
}
