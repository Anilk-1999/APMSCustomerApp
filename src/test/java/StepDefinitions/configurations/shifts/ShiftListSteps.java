package StepDefinitions.configurations.shifts;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.shifts.ShiftCreatePage;

import java.util.ArrayList;
import java.util.List;

public class ShiftListSteps {

    private final AndroidDriver driver;
    private ShiftCreatePage shiftPage;

    @SuppressWarnings("unused")
    public ShiftListSteps(AppHooks hooks) {
        this.driver = AppHooks.getDriver();
    }

    private ShiftCreatePage page() {
        if (shiftPage == null) shiftPage = new ShiftCreatePage(driver);
        return shiftPage;
    }

    // ═══════════════════════════════════════════════════════
    //  SORT POPUP
    // ═══════════════════════════════════════════════════════

    @When("User opens the Shifts Sort popup")
    public void userOpensTheShiftsSortPopup() {
        page().openSortPopup();
        Assert.assertTrue(page().isSortPopupDisplayed(), "The Sort popup did not open");
    }

    @Then("Sort popup should offer the {string} option")
    public void sortPopupShouldOfferTheOption(String option) {
        Assert.assertTrue(page().isSortOptionAvailable(option),
                "The Shifts Sort popup does not offer a '" + option + "' option");
    }

    @When("User sorts Shifts by {string} {string}")
    public void userSortsShiftsBy(String option, String direction) {
        page().chooseSort(option, direction);
        page().applySort();
    }

    @Then("Shifts list should be ordered by name {string}")
    public void shiftsListShouldBeOrderedByName(String direction) {
        assertOrdered(page().namesOnEachRow(), direction, "name");
    }

    @Then("Shifts list should be ordered by id {string}")
    public void shiftsListShouldBeOrderedById(String direction) {
        assertOrdered(page().idsOnEachRow(), direction, "id");
    }

    private void assertOrdered(List<String> actual, String direction, String what) {
        Assert.assertTrue(actual.size() >= 2,
                "Only " + actual.size() + " Shift row(s) are rendered, which cannot show an order; "
                        + "the " + what + " sort cannot be judged.");
        List<String> expected = new ArrayList<>(actual);
        expected.sort(java.util.Comparator.naturalOrder());
        if ("desc".equalsIgnoreCase(direction)) {
            java.util.Collections.reverse(expected);
        }
        Assert.assertEquals(actual, expected,
                "Shifts are not ordered by " + what + " " + direction + ". On screen: " + actual);
    }

    @And("User closes the Shifts popup")
    public void userClosesTheShiftsPopup() {
        page().closePopupByX();
    }
}
