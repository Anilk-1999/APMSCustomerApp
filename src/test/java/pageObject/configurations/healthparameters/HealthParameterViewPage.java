package pageObject.configurations.healthparameters;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import utilities.Locators;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/**
 * View Health: the read-only form, Duplicate on a Manual record, the image Preview, and PDF Preview with
 * Android's Save and Share screens behind its Download and Share.
 */
public class HealthParameterViewPage extends HealthParameterCreatePage {

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — PDF PREVIEW AND THE ANDROID SAVE AND SHARE SCREENS
    // ═══════════════════════════════════════════════════════════

    private static final By PDF_PREVIEW  = AppiumBy.accessibilityId("PDF Preview");
    private static final By PDF_PAGES    = Locators.descriptionMatching("1 / [0-9]+");
    private static final By PDF_DOWNLOAD = Locators.id("pdfViewer_downloadBtn");
    private static final By PDF_SHARE    = Locators.id("pdfViewer_shareBtn");

    private static final By SAVE_AS_NAME   = By.xpath("//android.widget.EditText[@resource-id='android:id/title']");
    private static final By SAVE_AS_BUTTON = By.id("android:id/button1");
    private static final By SHARE_TEXTS    = org.openqa.selenium.By.className("android.widget.TextView");
    private static final String DOWNLOADS  = "/sdcard/Download/";

    public HealthParameterViewPage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════════
    //  READ-ONLY VIEW
    // ═══════════════════════════════════════════════════════════

    public boolean isFormButtonPresent() {
        return present(SUBMIT);
    }

    /**
     * Everything on View Health that would let the record be changed: an editable text field, a dropdown that
     * opens, an upload, add or delete control.
     *
     * It was two checks, each scrolling to the top, down to the bottom and back to the top again: three full
     * passes per check. This is one pass, from the top down to where the form stops moving. It goes to the true
     * bottom, not just to the image counter, because the image tiles and their delete icons sit below the counter.
     */
    public List<String> editAffordances() {
        List<String> found = new ArrayList<>();
        closeKeyboard();
        scrollFormToTop();
        sweep(false, () -> {
            if (present(EDIT_TEXT)) found.add("an editable text field: " + attrOf(EDIT_TEXT, "resource-id"));
            for (Map.Entry<String, By> dropdown : DROPDOWNS.entrySet()) {
                WebElement element = first(dropdown.getValue());
                if (element != null && attr(element, "clickable").equals("true")) found.add(dropdown.getKey() + " opens");
            }
            for (By control : List.of(PDF_BTN, IMAGE_ADD, ADD_STATUS, ADD_USERS, DELETE_CONTROLS)) {
                for (WebElement e : findAll(control)) found.add(attr(e, "resource-id"));
            }
        }, () -> false);
        return new ArrayList<>(new LinkedHashSet<>(found));
    }

    // ═══════════════════════════════════════════════════════════
    //  DUPLICATE AND LISTED STATUSES
    // ═══════════════════════════════════════════════════════════

    public void clickDuplicate() {
        WebElement button = elementUtils.waitForFirst(SUBMIT, 8);
        if (button == null || !attr(button, "content-desc").equals("Duplicate")) {
            throw new IllegalStateException("View Health offers no Duplicate button");
        }
        actionHelper.tapElementRealistic(button);
        // The clone's title and Submit come first; its fields follow once the saved record is fetched, which took
        // longer than the usual 10 s late in run162 ("Add New Health | Submit" and nothing else).
        boolean opened = elementUtils.waitForPresence(ADD_SCREEN, 15)
                && poll(30, () -> present(NAME) || present(MACHINE_NAME), Boolean::booleanValue);
        if (!opened) throw new IllegalStateException("Duplicate did not open a filled Add New Health: " + labelsOnScreen());
    }

    public void tapListedStatusOnly(String shown) {
        int index = statusIndex(shown);
        tapRealistic(Locators.id("addHealth_statusItem_" + index), "status " + shown, 5);
    }

    // ═══════════════════════════════════════════════════════════
    //  IMAGE PREVIEW
    // ═══════════════════════════════════════════════════════════

    public void tapFirstImage() {
        revealBlock(IMAGE_COUNTER, IMAGE_ROW_BELOW);
        tapRealistic(IMAGE_TILES, "the first image", 5);
    }

    public boolean isPreviewShowing(String counter) {
        return elementUtils.waitForPresence(PREVIEW, 8) && present(AppiumBy.accessibilityId(counter));
    }

    public void leavePreview() {
        tapRealistic(LIST_BACK, "the Preview back arrow", 5);
        if (!elementUtils.waitForAbsence(PREVIEW, 6)) throw new IllegalStateException("Preview stayed open after its back arrow");
    }

    // ═══════════════════════════════════════════════════════════
    //  PDF PREVIEW
    // ═══════════════════════════════════════════════════════════

    public void tapSavedPdf(String fileName) {
        revealBlock(UPLOAD_PDF_LBL, PDF_BLOCK_BELOW);
        for (WebElement row : findAll(PDF_ROWS)) {
            if (attr(row, "content-desc").equals(fileName)) {
                actionHelper.tapElementRealistic(row);
                return;
            }
        }
        throw new NoSuchElementException("No saved PDF " + fileName + ". Listed: " + uploadedPdfs());
    }

    public boolean isPdfPreviewShowingPages(int timeoutSecs) {
        return elementUtils.waitForPresence(PDF_PREVIEW, timeoutSecs) && elementUtils.waitForPresence(PDF_PAGES, timeoutSecs);
    }

    public boolean pdfPreviewOffersDownloadAndShare() {
        return present(PDF_DOWNLOAD) && present(PDF_SHARE);
    }

    public void leavePdfPreview() {
        tapRealistic(LIST_BACK, "the PDF Preview back arrow", 5);
        if (!elementUtils.waitForAbsence(PDF_PREVIEW, 6)) throw new IllegalStateException("PDF Preview stayed open after its back arrow");
    }

    // ═══════════════════════════════════════════════════════════
    //  PDF DOWNLOAD AND SHARE (ANDROID SCREENS)
    // ═══════════════════════════════════════════════════════════

    public void tapPdfDownload() {
        tapRealistic(PDF_DOWNLOAD, "Download on PDF Preview", 5);
    }

    /** The file name Android's Save screen proposes, or "" when that screen did not open. */
    public String saveAsName(int timeoutSecs) {
        WebElement name = elementUtils.waitForFirst(SAVE_AS_NAME, timeoutSecs);
        return name == null ? "" : attr(name, "text");
    }

    /** Taps SAVE only: the app's "PDF saved to disk" banner lasts about a second, so the next step must look at once. */
    public void saveOnSaveAsScreen() {
        tapRealistic(SAVE_AS_BUTTON, "SAVE on the Android Save screen", 5);
    }

    public boolean isInDownloads(String fileName) {
        Object listing = driver.executeScript("mobile: shell", Map.of("command", "ls", "args", List.of(DOWNLOADS)));
        return List.of(String.valueOf(listing).split("\\R")).contains(fileName);
    }

    public void deleteFromDownloads(String fileName) {
        if (!fileName.matches("[A-Za-z0-9_ ().-]+\\.pdf")) throw new IllegalArgumentException("Refusing to delete '" + fileName + "'");
        driver.executeScript("mobile: shell", Map.of("command", "rm", "args", List.of(DOWNLOADS + fileName)));
    }

    public void tapPdfShare() {
        tapRealistic(PDF_SHARE, "Share on PDF Preview", 5);
    }

    /** The texts of Android's share sheet once it shows the shared file, or an empty list. */
    public List<String> shareSheetTexts(int timeoutSecs) {
        return poll(timeoutSecs, () -> {
            List<String> texts = new ArrayList<>();
            if (!String.valueOf(driver.getCurrentPackage()).equals("android")) return texts;
            for (WebElement e : findAll(SHARE_TEXTS)) texts.add(attr(e, "text"));
            return texts;
        }, texts -> texts.contains("Share") && texts.stream().anyMatch(t -> t.endsWith(".pdf")));
    }

    public void dismissShareSheet() {
        actionHelper.tapAtRealistic(driver.manage().window().getSize().getWidth() / 2, statusBarHeight() + 60);
        if (!poll(8, () -> String.valueOf(driver.getCurrentPackage()).equals(testBase.BaseClass.APP_PACKAGE), Boolean::booleanValue)) {
            throw new IllegalStateException("The share sheet stayed open after tapping above it");
        }
    }
}
