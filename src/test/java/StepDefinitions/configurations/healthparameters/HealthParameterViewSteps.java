package StepDefinitions.configurations.healthparameters;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.healthparameters.HealthParameterCreatePage.HealthRow;
import pageObject.configurations.healthparameters.HealthParameterCreatePage.SavedHealth;
import pageObject.configurations.healthparameters.HealthParameterViewPage;
import utilities.GlobalEntityStore;
import utilities.ScenarioContext;

import java.util.List;

import static StepDefinitions.configurations.healthparameters.HealthParameterCreateSteps.MACHINE_SLOT;
import static StepDefinitions.configurations.healthparameters.HealthParameterCreateSteps.TYPED_NAME;

public class HealthParameterViewSteps {

    private static final String SAVED_PDF = "HEALTH_SAVED_PDF";

    private final AndroidDriver     driver;
    private final ScenarioContext   context;
    private HealthParameterViewPage page;

    @SuppressWarnings("unused")
    public HealthParameterViewSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private HealthParameterViewPage page() {
        if (page == null) page = new HealthParameterViewPage(driver);
        return page;
    }

    private SavedHealth record() {
        return HealthParameterUpdateSteps.savedRecord(context);
    }

    // ═══════════════════════════════════════════════════════
    //  READ-ONLY VIEW
    // ═══════════════════════════════════════════════════════

    @And("every Health field should be read-only with no upload or delete control")
    public void everyHealthFieldShouldBeReadOnlyWithNoUploadOrDeleteControl() {
        List<String> found = page().editAffordances();
        Assert.assertTrue(found.isEmpty(), "View Health lets the record change through " + found);
    }

    @And("Health View should offer no button")
    public void healthViewShouldOfferNoButton() {
        if (page().isFormButtonPresent()) Assert.fail("View Health offers '" + page().formButtonCaption() + "'");
    }

    @Then("Status Update should not appear")
    public void statusUpdateShouldNotAppear() {
        Assert.assertFalse(page().isStatusUpdateShown(3), "Status Update appeared on View Health");
    }

    @When("User taps the listed status {string} in View")
    public void userTapsTheListedStatusInView(String status) {
        page().tapListedStatusOnly(status);
    }

    @Then("Add Status and Values sheet should not open")
    public void addStatusAndValuesSheetShouldNotOpen() {
        Assert.assertFalse(page().isStatusSheetOpen(3), "The status sheet opened on View Health");
    }

    // ═══════════════════════════════════════════════════════
    //  DUPLICATE (MANUAL)
    // ═══════════════════════════════════════════════════════

    @When("User clicks Duplicate on View Health")
    public void userClicksDuplicateOnViewHealth() {
        page().clickDuplicate();
    }

    @And("Health dropdown {string} should read the Health test machine")
    public void healthDropdownShouldReadTheHealthTestMachine(String name) {
        Assert.assertEquals(page().dropdown(name).value(), GlobalEntityStore.getLatestName(MACHINE_SLOT), name);
    }

    @And("the Health form should hold the cloned record")
    public void theHealthFormShouldHoldTheClonedRecord() {
        List<String> wrong = HealthParameterUpdateSteps.differences(page(), record(), false);
        Assert.assertTrue(wrong.isEmpty(), "The cloned form differs from the original: " + wrong);
    }

    @And("the Health record should be listed as {string} with the cloned Parameter Name and UOM")
    public void theHealthRecordShouldBeListedAsWithTheClonedParameterNameAndUom(String source) {
        String name = (String) context.get(TYPED_NAME);
        HealthRow row = page().findRow(name);
        Assert.assertNotNull(row, "'" + name + "' is not listed");
        Assert.assertEquals(row.dataSource(), source, "Row Data Source: " + row);
        Assert.assertEquals(row.parameter(), record().parameter(), "Row Parameter Name: " + row);
        Assert.assertTrue(row.uom().equals(record().uom()) || row.uom().endsWith("(" + record().uom() + ")"), "Row UOM: " + row);
    }

    // ═══════════════════════════════════════════════════════
    //  IMAGE PREVIEW
    // ═══════════════════════════════════════════════════════

    @When("User taps the first uploaded image")
    public void userTapsTheFirstUploadedImage() {
        page().tapFirstImage();
    }

    @Then("the image Preview should be displayed reading {string}")
    public void theImagePreviewShouldBeDisplayedReading(String counter) {
        Assert.assertTrue(page().isPreviewShowing(counter), "The image Preview did not open reading " + counter);
    }

    @When("User clicks the back arrow on the image Preview")
    public void userClicksTheBackArrowOnTheImagePreview() {
        page().leavePreview();
    }

    // ═══════════════════════════════════════════════════════
    //  PDF PREVIEW
    // ═══════════════════════════════════════════════════════

    @When("User taps the saved PDF {string}")
    public void userTapsTheSavedPdf(String file) {
        page().tapSavedPdf(file);
    }

    @Then("PDF Preview should be displayed with its page counter")
    public void pdfPreviewShouldBeDisplayedWithItsPageCounter() {
        // The PDF is fetched from the server and rendered before "1 / N" shows: run162 saw the empty page still at 10 s.
        Assert.assertTrue(page().isPdfPreviewShowingPages(30), "PDF Preview did not open on page 1: " + page().labelsOnScreen());
    }

    @And("PDF Preview should offer Download and Share")
    public void pdfPreviewShouldOfferDownloadAndShare() {
        Assert.assertTrue(page().pdfPreviewOffersDownloadAndShare(), "PDF Preview does not offer Download and Share");
    }

    @When("User clicks the back arrow on PDF Preview")
    public void userClicksTheBackArrowOnPdfPreview() {
        page().leavePdfPreview();
    }

    @When("User taps Download on PDF Preview")
    public void userTapsDownloadOnPdfPreview() {
        page().tapPdfDownload();
    }

    @Then("the Android Save screen should offer a PDF file name")
    public void theAndroidSaveScreenShouldOfferAPdfFileName() {
        String name = page().saveAsName(10);
        Assert.assertTrue(isNameOfTheSavedPdf(name),
                "The Android Save screen offers '" + name + "', neither the record's PDF " + record().pdfs() + " nor file_NNNN.pdf");
        context.set(SAVED_PDF, name);
    }

    @When("User saves the PDF on the Android Save screen")
    public void userSavesThePdfOnTheAndroidSaveScreen() {
        page().saveOnSaveAsScreen();
    }

    @And("the device's Downloads should hold the saved PDF")
    public void theDevicesDownloadsShouldHoldTheSavedPdf() {
        Assert.assertTrue(page().isInDownloads(savedPdf()), savedPdf() + " is not in the device's Downloads");
    }

    @When("the saved PDF is deleted from the device's Downloads")
    public void theSavedPdfIsDeletedFromTheDevicesDownloads() {
        page().deleteFromDownloads(savedPdf());
    }

    @Then("the device's Downloads should no longer hold the saved PDF")
    public void theDevicesDownloadsShouldNoLongerHoldTheSavedPdf() {
        Assert.assertFalse(page().isInDownloads(savedPdf()), savedPdf() + " is still in the device's Downloads");
    }

    private String savedPdf() {
        Object name = context.get(SAVED_PDF);
        Assert.assertNotNull(name, "No PDF was saved in this scenario");
        return (String) name;
    }

    @When("User taps Share on PDF Preview")
    public void userTapsShareOnPdfPreview() {
        page().tapPdfShare();
    }

    @Then("the Android share sheet should offer a PDF file")
    public void theAndroidShareSheetShouldOfferAPdfFile() {
        List<String> texts = page().shareSheetTexts(10);
        List<String> files = texts.stream().filter(t -> t.endsWith(".pdf")).toList();
        Assert.assertTrue(texts.contains("Share"), "The Android share sheet is not open: " + texts);
        Assert.assertFalse(files.isEmpty(), "The Android share sheet offers no PDF: " + texts);
        for (String file : files) {
            Assert.assertTrue(isNameOfTheSavedPdf(file), "The share sheet offers '" + file + "', not the record's PDF " + record().pdfs());
        }
    }

    /**
     * The record's own PDF name, or the name the app gives every downloaded or shared PDF instead (file_NNNN.pdf,
     * docs finding 13). Anything else - an empty name, another extension, another file - is wrong.
     */
    private boolean isNameOfTheSavedPdf(String name) {
        return record().pdfs().contains(name) || name.matches("file_[0-9]+\\.pdf");
    }

    @When("User dismisses the Android share sheet")
    public void userDismissesTheAndroidShareSheet() {
        page().dismissShareSheet();
    }
}
