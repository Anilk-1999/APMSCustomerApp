package StepDefinitions.insights.reports;

import java.util.List;
import java.util.Map;

import org.testng.Assert;

import hmi.HmiRunData;
import hooks.AppHooks;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pageObject.insights.reports.ReportCoverage;
import pageObject.insights.reports.ReportsPage;
import pageObject.insights.reports.ReportsPage.Category;

/**
 * Insights > Report > Categories tab: the Reports screen, every report category's popup, and its Share, Download and
 * Email for every sub category it offers.
 */
public class ReportCategorySteps {

    /** The signed-in user as Account Preferences names them - noted once per run, when the Reports screen is opened. */
    private static String signedInUser;
    private static String signedInEmail;

    /** The signed-in user's name as Account Preferences shows it (the Schedules and MIS steps use it too). */
    public static String signedInUser() {
        if (signedInUser == null) throw new IllegalStateException("The signed-in user is not noted yet: the step \"the Reports screen is open\" notes it");
        return signedInUser;
    }

    public static String signedInEmail() {
        signedInUser();
        return signedInEmail;
    }

    private ReportsPage reports;
    private List<Category> categories;
    private ReportCoverage coverage;

    @SuppressWarnings("unused")
    public ReportCategorySteps(AppHooks hooks) { }

    private ReportsPage page() {
        if (reports == null || !reports.isOn(AppHooks.getDriver())) reports = new ReportsPage(AppHooks.getDriver());
        return reports;
    }

    private static String failures(String what, List<String> missed) {
        return what + " - " + missed.size() + " report(s):\n  " + String.join("\n  ", missed);
    }

    /** The next scenario starts on the Reports screen: whatever a failed step left open is closed with its own controls. */
    @io.cucumber.java.After(value = "@reports", order = 20001)
    public void stayOnTheReportsScreen() {
        try {
            page().leaveOverlays();
            if (page().isOpen(3)) AppHooks.keepScreenForNextScenario();
        } catch (RuntimeException e) {
            System.out.println("[ReportCategorySteps] could not bring the Reports screen back: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════════════════════════
    //  REPORTS SCREEN
    // ═══════════════════════════════════════════════════════

    @Given("the Reports screen is open")
    public void theReportsScreenIsOpen() {
        // a run stopped part-way can leave a popup, a sheet or Android's Save screen over the Reports screen
        page().leaveOverlays();
        if (page().isOpen(2) && signedInUser != null) return;
        if (page().isOpen(0)) page().clickBack();
        ReportsPage.SignedIn user = page().openFromAccountPreferences();
        signedInUser = user.name();
        signedInEmail = user.email();
    }

    @When("User clicks the Reports screen back arrow")
    public void userClicksTheReportsScreenBackArrow() {
        page().clickBack();
    }

    @Then("the Reports screen should be closed")
    public void theReportsScreenShouldBeClosed() {
        Assert.assertTrue(page().isClosed(), "Reports screen: still open after its back arrow. On screen: " + page().visibleMessages());
    }

    @Then("the Reports screen should be displayed")
    public void theReportsScreenShouldBeDisplayed() {
        Assert.assertTrue(page().isOpen(10), "Reports screen: its title \"Reports\" and its Categories tab did not show within 10 s. On screen: " + page().visibleMessages());
    }

    @Then("the Reports screen should show the tabs {string}, {string} and {string} in this order")
    public void theReportsScreenShouldShowTheTabs(String first, String second, String third) {
        Assert.assertEquals(List.copyOf(page().tabs().keySet()), List.of(first, second, third), "Reports screen: tabs from left to right");
    }

    @When("User reads every report category of the Categories tab")
    public void userReadsEveryReportCategoryOfTheCategoriesTab() {
        categories = page().categories();
        coverage = new ReportCoverage(page());
        System.out.println("[Report] categories: " + categories.stream().map(Category::name).toList());
    }

    @Then("every report category should show its name and a description")
    public void everyReportCategoryShouldShowItsNameAndADescription() {
        List<String> missed = categories.stream().filter(c -> c.name().isBlank() || c.description().isBlank())
                .map(c -> "card " + c.index() + ": name \"" + c.name() + "\", description \"" + c.description() + "\"").toList();
        Assert.assertTrue(missed.isEmpty(), failures("Categories tab: cards without a name or a description", missed));
    }

    @Then("the Categories tab's count should equal the number of report categories")
    public void theCategoriesTabsCountShouldEqualTheNumberOfReportCategories() {
        Map<String, String> tabs = page().tabs();
        Assert.assertEquals(tabs.get("Categories"), String.valueOf(categories.size()),
                "Reports screen: the count on the Categories tab against the cards it lists " + categories.stream().map(Category::name).toList());
    }

    // ═══════════════════════════════════════════════════════
    //  EVERY REPORT: DOWNLOAD, SHARE, EMAIL
    // ═══════════════════════════════════════════════════════

    @When("User downloads, shares and emails every report that has a sub category, for each of its sub categories, with {string} as the machine")
    public void userRunsEveryReportWithSubCategories(String machine) {
        coverage.runWithSubCategories(categories, HmiRunData.resolve(machine));
    }

    @When("User downloads and shares every report that has no sub category, over the range its popup opens with")
    public void userRunsEveryReportWithoutSubCategory() {
        coverage.runWithoutSubCategory(categories);
    }

    @Then("every report category of the Categories tab should have been opened")
    public void everyReportCategoryShouldHaveBeenOpened() {
        List<String> missed = coverage.categoriesNotOpened(categories);
        Assert.assertTrue(missed.isEmpty(), failures("Report categories never opened", missed));
    }

    @Then("at least one report should have a sub category")
    public void atLeastOneReportShouldHaveASubCategory() {
        Assert.assertFalse(coverage.openedOfKind(true).isEmpty(), "No report popup of " + categories.stream().map(Category::name).toList() + " has a Sub Category field");
    }

    @Then("at least one report should have no sub category")
    public void atLeastOneReportShouldHaveNoSubCategory() {
        Assert.assertFalse(coverage.openedOfKind(false).isEmpty(), "Every report popup of " + categories.stream().map(Category::name).toList() + " has a Sub Category field");
    }

    @Then("every sub category each report offers should have been run")
    public void everySubCategoryShouldHaveBeenRun() {
        List<String> missed = coverage.subCategoriesNotRun();
        Assert.assertTrue(missed.isEmpty(), failures("Sub categories offered but never run", missed));
    }

    @Then("every report with a sub category should offer {string}, {string} and {string}")
    public void everyReportWithASubCategoryShouldOffer(String a, String b, String c) {
        for (String button : List.of(a, b, c)) {
            List<String> missed = coverage.popupsWithoutButton(button, true);
            Assert.assertTrue(missed.isEmpty(), failures("Report popups with a Sub Category but no " + button + " button", missed));
        }
    }

    @Then("every report without a sub category should offer {string} and {string}")
    public void everyReportWithoutASubCategoryShouldOffer(String a, String b) {
        for (String button : List.of(a, b)) {
            List<String> missed = coverage.popupsWithoutButton(button, false);
            Assert.assertTrue(missed.isEmpty(), failures("Report popups without a Sub Category and without a " + button + " button", missed));
        }
    }

    @When("User downloads, shares and emails the first report that has a sub category, for its first sub category, with {string} as the machine")
    public void userRunsTheFirstReport(String machine) {
        coverage.runFirstReport(categories, HmiRunData.resolve(machine));
    }

    @Then("every report without data in its range should say {string} to Download, Share and Email alike")
    public void everyReportWithoutDataShouldSayItToEveryAction(String text) {
        Assert.assertEquals(text, ReportCoverage.NO_DATA, "The feature's no-data wording against the one the checks know");
        List<String> none = coverage.reportsWithoutData();
        System.out.println("[Report] reports without data in their range: " + (none.isEmpty() ? "none" : none));
        if (!none.isEmpty()) io.qameta.allure.Allure.addAttachment("Reports without data in their range (not checked for a file)", "text/plain", String.join("\n", none));
        List<String> missed = coverage.noDataProblems(text);
        Assert.assertTrue(missed.isEmpty(), failures("Reports that said \"" + text + "\" to Download but not to Share or Email", missed));
    }

    @Then("at least one report should have saved a file")
    public void atLeastOneReportShouldHaveSavedAFile() {
        Assert.assertTrue(coverage.reportsSaved() > 0, "No report saved a file; reports without data: " + coverage.reportsWithoutData());
    }

    @Then("the saved file's {string} should read the signed-in user's name exactly as Account Preferences shows it")
    public void theSavedFilesGeneratedByShouldReadTheSignedInUser(String label) {
        Assert.assertEquals(label, "Generated By", "This step checks the Info sheet's Generated By");
        Assert.assertTrue(coverage.reportsSaved() > 0, "No report saved a file to read \"" + label + "\" from; reports without data: " + coverage.reportsWithoutData());
        List<String> missed = coverage.generatedByProblems(signedInUser);
        Assert.assertTrue(missed.isEmpty(), failures("Files whose \"Generated By\" is not the signed-in user's name as Account Preferences shows it", missed));
    }

    @Then("every download should open Android's Save screen and then show {string} with {string}")
    public void everyDownloadShouldOpenTheSaveScreenAndShow(String title, String text) {
        List<String> missed = coverage.downloadMessageProblems(title, text);
        Assert.assertTrue(missed.isEmpty(), failures("Downloads that did not save with \"" + title + " / " + text + "\"", missed));
    }

    @Then("every download should open Android's Save screen and then show {string} saying the file was saved successfully")
    public void everyDownloadShouldOpenTheSaveScreenAndShowSaved(String title) {
        List<String> missed = coverage.downloadSuccessProblems(title);
        Assert.assertTrue(missed.isEmpty(), failures("Downloads that did not save with a \"" + title + "\" message", missed));
    }

    @Then("every saved file should carry its range in its name")
    public void everySavedFileShouldCarryItsRangeInItsName() {
        List<String> missed = coverage.fileNameProblems();
        Assert.assertTrue(missed.isEmpty(), failures("Saved files whose name does not carry the popup's range", missed));
    }

    @Then("every saved file should open and hold data")
    public void everySavedFileShouldOpenAndHoldData() {
        List<String> missed = coverage.fileContentProblems();
        Assert.assertTrue(missed.isEmpty(), failures("Saved files that do not open or hold no data", missed));
    }

    @Then("every saved file should name its sub category, range, unit, the signed-in user and what it was made for")
    public void everySavedFileShouldNameItsDetails() {
        List<String> missed = coverage.fileDetailProblems(page().unit(), signedInUser);
        Assert.assertTrue(missed.isEmpty(), failures("Saved files whose details do not match the popup (unit \"" + page().unit() + "\", user \"" + signedInUser + "\")", missed));
    }

    @Then("every share should open Android's share sheet reading {string} with the report file")
    public void everyShareShouldOpenTheShareSheet(String headline) {
        List<String> missed = coverage.shareProblems(headline);
        Assert.assertTrue(missed.isEmpty(), failures("Shares that did not offer the report file", missed));
    }

    @Then("every email should show {string} with the report file and {string}")
    public void everyEmailShouldShow(String title, String ending) {
        List<String> missed = coverage.emailProblems(title, ending);
        Assert.assertTrue(missed.isEmpty(), failures("Emails that did not report the file as sent", missed));
    }

    // ═══════════════════════════════════════════════════════
    //  WITHOUT A SUB CATEGORY
    // ═══════════════════════════════════════════════════════

    @When("User opens the first report category whose Sub Category is empty")
    public void userOpensTheFirstReportCategoryWhoseSubCategoryIsEmpty() {
        Category opened = page().openFirstWithEmptySubCategory();
        System.out.println("[Report] opened with an empty Sub Category: " + opened.name());
    }

    @Then("the Sub Category field should be empty with no message under it")
    public void theSubCategoryFieldShouldBeEmptyWithNoMessageUnderIt() {
        Assert.assertEquals(page().subCategory(), "", "Report popup \"" + page().popupTitle() + "\": Sub Category value when the popup opens");
        Assert.assertEquals(page().subCategoryError(), "", "Report popup \"" + page().popupTitle() + "\": message under Sub Category when the popup opens");
    }

    @When("User clicks the report popup's {string} button")
    public void userClicksTheReportPopupsButton(String button) {
        page().clickPopupButton(button);
    }

    @Then("the Sub Category field should show {string}")
    public void theSubCategoryFieldShouldShow(String message) {
        Assert.assertEquals(page().awaitSubCategoryError(message, 5), message, "Report popup \"" + page().popupTitle() + "\": message under the empty Sub Category field");
    }

    @Then("nothing should open over the report popup")
    public void nothingShouldOpenOverTheReportPopup() {
        Assert.assertEquals(page().whatOpenedOverPopup(2), "", "Report popup \"" + page().popupTitle() + "\" with an empty Sub Category: something opened over it");
    }

    @When("User closes the report popup with its X")
    public void userClosesTheReportPopupWithItsX() {
        page().closePopup();
    }

    @Then("the Reports screen should show the Categories list")
    public void theReportsScreenShouldShowTheCategoriesList() {
        Assert.assertTrue(page().isCategoriesListShown(), "Reports screen: the Categories list did not show after the popup closed. On screen: " + page().visibleMessages());
    }
}
