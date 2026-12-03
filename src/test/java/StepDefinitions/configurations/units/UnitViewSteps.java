package StepDefinitions.configurations.units;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import pageObject.configurations.units.UnitPage;
import pageObject.configurations.units.UnitPage.UnitRow;
import utilities.ScenarioContext;

public class UnitViewSteps {

    private final AndroidDriver   driver;
    private final ScenarioContext context;
    private UnitPage page;

    @SuppressWarnings("unused")
    public UnitViewSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private UnitPage page() {
        if (page == null) page = new UnitPage(driver);
        return page;
    }

    @Then("View Unit should be displayed")
    public void viewUnitShouldBeDisplayed() {
        Assert.assertTrue(page().isViewPopupDisplayed(), "View Unit is not displayed");
    }

    @And("View Unit should show the tab {string}")
    public void viewUnitShouldShowTheTab(String tab) {
        Assert.assertTrue(page().isViewTabShown(tab), "View Unit shows no \"" + tab + "\" tab");
    }

    @And("View Unit should show the noted unit's id")
    public void viewUnitShouldShowTheNotedUnitsId() {
        String id = UnitListSteps.noted(context).id();
        Assert.assertTrue(page().isViewUnitIdShown(id), "View Unit does not show " + id);
    }

    @And("View Unit should show the {string} page")
    public void viewUnitShouldShowThePage(String pageName) {
        Assert.assertTrue(page().isViewPageShown(pageName), "View Unit does not show its \"" + pageName + "\" page");
    }

    @And("the View Unit field {string} should show the noted unit's name")
    public void theViewUnitFieldShouldShowTheNotedUnitsName(String field) {
        UnitRow unit = UnitListSteps.noted(context);
        Assert.assertEquals(text(page().viewField(field)), unit.name(), "View Unit \"" + field + "\" against unit " + unit.id() + " card");
    }

    @And("the View Unit field {string} should show the noted unit's {string}")
    public void theViewUnitFieldShouldShowTheNotedUnits(String field, String cardLabel) {
        UnitRow unit = UnitListSteps.noted(context);
        Assert.assertEquals(text(page().viewField(field)), unit.detail(cardLabel), "View Unit \"" + field + "\" against unit " + unit.id() + " card \"" + cardLabel + "\"");
    }

    @And("the View Unit field {string} should show a value")
    public void theViewUnitFieldShouldShowAValue(String field) {
        Assert.assertFalse(text(page().viewField(field)).isEmpty(), "View Unit \"" + field + "\" is empty");
    }

    @And("the View Unit field {string} should be read-only")
    public void theViewUnitFieldShouldBeReadOnly(String field) {
        Assert.assertEquals(page().viewField(field).getAttribute("enabled"), "false", "View Unit \"" + field + "\" is editable");
    }

    @And("the View Unit field {string} should have the label {string}")
    public void theViewUnitFieldShouldHaveTheLabel(String field, String label) {
        String hint = page().viewField(field).getAttribute("hint");
        Assert.assertEquals(hint == null ? "" : hint.trim(), label, "The label of View Unit \"" + field + "\"");
    }

    @And("the View Unit field {string} should not have the label {string}")
    public void theViewUnitFieldShouldNotHaveTheLabel(String field, String label) {
        String hint = page().viewField(field).getAttribute("hint");
        Assert.assertNotEquals(hint == null ? "" : hint.trim(), label, "View Unit \"" + field + "\" carries another field's label");
    }

    @And("View Unit should offer no Save or Submit button")
    public void viewUnitShouldOfferNoSaveOrSubmit() {
        Assert.assertFalse(page().isSaveOrSubmitInView(), "View Unit offers a Save or Submit button");
    }

    @And("View Unit should show the Next button")
    public void viewUnitShouldShowTheNextButton() {
        Assert.assertTrue(page().isViewNextShown(), "View Unit shows no Next button");
    }

    @And("View Unit should show no Next button")
    public void viewUnitShouldShowNoNextButton() {
        Assert.assertFalse(page().isViewNextShown(), "View Unit shows a Next button on its last page");
    }

    @And("View Unit should show no Back button")
    public void viewUnitShouldShowNoBackButton() {
        Assert.assertFalse(page().isViewBackShown(), "View Unit shows a Back button on its first page");
    }

    @When("User taps Next in View Unit")
    public void userTapsNextInViewUnit() {
        page().tapViewNext();
    }

    @When("User taps Back in View Unit")
    public void userTapsBackInViewUnit() {
        page().tapViewBack();
    }

    @When("User closes View Unit")
    public void userClosesViewUnit() {
        page().closeViewPopup();
    }

    @Then("View Unit should be closed")
    public void viewUnitShouldBeClosed() {
        Assert.assertTrue(page().isViewPopupClosed(), "View Unit is still open");
    }

    private static String text(WebElement el) {
        String t = el.getAttribute("text");
        return t == null ? "" : t.trim();
    }
}
