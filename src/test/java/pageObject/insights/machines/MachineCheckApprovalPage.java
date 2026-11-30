package pageObject.insights.machines;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import utilities.ElementUtils;
import utilities.EvidencePhoto.Photo;
import utilities.Locators;
import utilities.ScreenSnapshot.Node;

/**
 * The "Check Approval" popup of a Control Plan sign-off (Control Plan Logs > swipe a card > Edit, or opened by the app
 * by itself while evidence is due): "# <id>", the job sheet and the check, Product, Machine, Approved By, Approved At,
 * "Due in m:ss" / "Overdue by m:ss", then Attachments - one section per kind the Control Plan asks for (Image with
 * "(n/5 Added)", Document) - and Submit.
 * Images come from Android's photo picker and go through the app's image editor (kept as they are); documents come from
 * Android's file picker.
 */
public class MachineCheckApprovalPage extends ProductionPlanBasePage {

    private static final String TITLE = "Check Approval";
    private static final Pattern IMAGES_ADDED = Pattern.compile("\\((\\d+)/(\\d+) Added\\)");
    private static final String PHOTO_PICKER = "com.google.android.providers.media.module";
    private static final By PICKER_ADD = AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"" + PHOTO_PICKER + ":id/button_add\")");
    /** The photo picker's full-screen preview of one photo: its "Select" button and its "Navigate up" back to the grid. */
    private static final By PREVIEW_SELECT = AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"" + PHOTO_PICKER + ":id/preview_add_or_select_button\")");
    private static final By PREVIEW_UP = AppiumBy.androidUIAutomator("new UiSelector().packageName(\"" + PHOTO_PICKER + "\").description(\"Navigate up\")");
    private static final By EDITOR_CROP = Locators.description("Crop");
    /** qa.67's screen after the picker: "Edit Images (0 / 1)" with "Done (1)" (the crop editor opens only from a photo's tile). */
    private static final By EDIT_IMAGES = Locators.descriptionStartingWith("Edit Images (");
    private static final By EDIT_IMAGES_DONE = Locators.descriptionStartingWith("Done (");
    private static final By EDITOR_BACK = AppiumBy.androidUIAutomator("new UiSelector().className(\"android.widget.Button\").description(\"Back\")");
    private static final By FILE_TILES = AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"com.google.android.documentsui:id/item_root\")");
    private static final By PICKER_SELECT = AppiumBy.androidUIAutomator(
            "new UiSelector().packageName(\"com.google.android.documentsui\").textMatches(\"(?i)select\")");

    public record Header(String id, String jobSheet, String check, String product, String machine, String approver, String approvedAt, String due) {
    }

    public MachineCheckApprovalPage(AndroidDriver driver) {
        super(driver);
    }

    public boolean isOpen(int secs) {
        return elementUtils.waitForPresence(Locators.description(TITLE), secs);
    }

    public boolean isClosed(int secs) {
        return elementUtils.waitForAbsence(Locators.description(TITLE), secs);
    }

    private static String firstLine(List<Node> nodes, String id) {
        Node n = byId(nodes, id);
        return n == null ? "" : n.desc().split("\n")[0].trim();
    }

    /** The lines under the title: "# <id>", the job sheet and the check come as three separate labels. */
    public Header header() {
        List<Node> nodes = snapshot();
        Node title = byDesc(nodes, TITLE);
        if (title == null) throw new IllegalStateException("Customer app: Check Approval is not open. On screen: " + visibleMessages());
        List<String> labels = new ArrayList<>();
        for (Node n : nodes) {
            if (n.top() <= title.bottom() || !n.id().isEmpty() || n.desc().isBlank() || n.desc().contains("\n")) continue;
            if (Math.abs(n.top() - title.bottom()) > 220) continue;
            labels.add(n.desc().trim());
        }
        String id = labels.stream().filter(l -> l.matches("# \\d+")).findFirst().orElse("");
        int at = labels.indexOf(id);
        return new Header(id.replace("# ", ""), at >= 0 && at + 1 < labels.size() ? labels.get(at + 1) : "",
                at >= 0 && at + 2 < labels.size() ? labels.get(at + 2) : "",
                firstLine(nodes, "cpEvidence_product"), firstLine(nodes, "cpEvidence_machine"), firstLine(nodes, "cpEvidence_approver"),
                firstLine(nodes, "cpEvidence_approvedAt"), firstLine(nodes, "cpEvidence_dueText"));
    }

    /** The attachment kinds the popup asks for, in order: its "Add Image" / "Add Document" buttons. */
    public List<String> attachmentKinds() {
        List<String> kinds = new ArrayList<>();
        for (Node n : byIdPattern(snapshot(), "cpEvidence_addButton_[A-Z]+")) kinds.add(n.id().replace("cpEvidence_addButton_", ""));
        return kinds;
    }

    /** "(1/5 Added)": the images added so far, or -1 while they upload ("Uploading images ..."). */
    public int imagesAdded() {
        for (Node n : snapshot()) {
            Matcher m = IMAGES_ADDED.matcher(n.desc().trim());
            if (m.matches()) return Integer.parseInt(m.group(1));
        }
        return -1;
    }

    public List<String> documents() {
        List<String> names = new ArrayList<>();
        for (Node n : byIdPattern(snapshot(), "cpEvidence_file_DOCUMENT_\\d+")) names.add(n.desc().trim());
        return names;
    }

    /** The message the app shows after a refused image ("Invalid Image" and its line), or "". */
    public String refusal() {
        List<Node> nodes = snapshot();
        Node title = byDesc(nodes, "Invalid Image");
        if (title == null) return "";
        StringBuilder text = new StringBuilder("Invalid Image");
        for (Node n : nodes) if (n.top() > title.top() && n.top() < title.bottom() + 120 && !n.desc().isBlank()) text.append(" - ").append(n.desc().trim());
        return text.toString();
    }

    /**
     * Add Image > Choose from Gallery > the photo picker's tile of this photo > "Add (1)" > the image editor's done (the
     * right-most button level with its Back arrow; the photo is kept as it is), then waits until the image has uploaded.
     */
    public void addPhoto(Photo photo) {
        int before = Math.max(0, imagesAdded());
        tapRequired(Locators.id("cpEvidence_addButton_IMAGE"), "Add Image");
        tapRequired(Locators.id("imagePickerOptions_galleryBtn"), "Choose from Gallery");
        By tile = AppiumBy.androidUIAutomator("new UiSelector().packageName(\"" + PHOTO_PICKER + "\").descriptionStartsWith(\"" + photo.pickerTile() + "\")");
        WebElement shot = elementUtils.waitForFirst(tile, 15);
        if (shot == null) {
            throw new IllegalStateException("Android's photo picker shows no \"" + photo.pickerTile() + "\" (the photo " + photo.deviceFile() + "). On screen: " + visibleMessages());
        }
        clickGesture(shot);
        elementUtils.waitUntilTrue("the photo ticked, or the picker's preview of it", 5,
                () -> elementUtils.isPresent(PICKER_ADD) || elementUtils.isPresent(PREVIEW_SELECT));
        if (elementUtils.isPresent(PREVIEW_SELECT)) {
            // Run 18, 2026-11-13: the busy emulator took the tap on the tile as a long press, and the picker opened its
            // preview of the photo instead of ticking it. The preview's Select ticks it and Navigate up returns to the
            // grid with "Add (1)" (the way BdmCreatePage picks its photos).
            WebElement select = elementUtils.waitForFirst(PREVIEW_SELECT, 2);
            if (select != null && "Select".equals(select.getText())) clickGesture(select);
            WebElement up = elementUtils.waitForFirst(PREVIEW_UP, 3);
            if (up == null) throw new IllegalStateException("Android's photo picker preview shows no Navigate up back to its grid. On screen: " + visibleMessages());
            clickGesture(up);
        }
        WebElement add = elementUtils.waitForFirst(PICKER_ADD, 5);
        if (add == null || !"Add (1)".equals(String.valueOf(add.getText()).trim())) {
            throw new IllegalStateException("Android's photo picker should show \"Add (1)\" after picking \"" + photo.pickerTile() + "\", but it shows "
                    + (add == null ? "no Add button" : "\"" + add.getText() + "\"") + ". On screen: " + visibleMessages());
        }
        clickGesture(add);
        if (!elementUtils.waitUntilTrue("the app's image editor", 15, () -> elementUtils.isPresent(EDITOR_CROP) || elementUtils.isPresent(EDIT_IMAGES))) {
            throw new IllegalStateException("Adding the photo did not open the app's image editor. On screen: " + visibleMessages());
        }
        if (elementUtils.isPresent(EDIT_IMAGES)) {
            // qa.67 (2026-11-17): "Edit Images (0 / 1)" lists the picked photos, each editable from its tile;
            // "Done (1)" keeps them as picked
            tapRequired(EDIT_IMAGES_DONE, "\"Done (1)\" of Edit Images");
            if (!elementUtils.waitForAbsence(EDIT_IMAGES, 15)) throw new IllegalStateException("Edit Images stayed open after its Done. On screen: " + visibleMessages());
        } else {
            WebElement done = editorDone();
            if (done == null) throw new IllegalStateException("The image editor shows no button right of its Back arrow to keep the photo. On screen: " + visibleMessages());
            clickGesture(done);
            if (!elementUtils.waitForAbsence(EDITOR_CROP, 15)) throw new IllegalStateException("The image editor stayed open after its done button");
        }
        Integer added = ElementUtils.waitFor("the photo to upload", Duration.ofSeconds(90), Duration.ofSeconds(1), () -> {
            if (!refusal().isEmpty()) return -2;
            int now = imagesAdded();
            return now > before ? now : null;
        });
        if (added == null || added == -2) {
            throw new IllegalStateException("Customer app Check Approval: the photo did not upload" + (added == null ? " within 90 s" : ": " + refusal())
                    + ". On screen: " + visibleMessages());
        }
    }

    /** Add Document > Android's file picker (it opens on Recent) > the file with this name. */
    public void addDocument(String name) {
        int before = documents().size();
        tapRequired(Locators.id("cpEvidence_addButton_DOCUMENT"), "Add Document");
        // the file was copied for this upload, so the picker's Recent lists it first: no scrolling
        By named = AppiumBy.androidUIAutomator("new UiSelector().text(\"" + name + "\")");
        WebElement file = null;
        if (elementUtils.waitForPresence(named, 15)) {
            for (WebElement tile : driver.findElements(FILE_TILES)) {
                if (!tile.findElements(named).isEmpty()) { file = tile; break; }
            }
        }
        if (file == null) throw new IllegalStateException("Android's file picker does not list \"" + name + "\" on its first screen. On screen: " + visibleMessages());
        Rectangle r = file.getRect();
        tapAtRealistic(r.getX() + r.getWidth() / 2, r.getY() + r.getHeight() / 2);
        // The app asks for several documents, so Android 15's picker (the emulator's) opens in select mode: the tap ticks the
        // file and its "Select" at the top right hands it over. Other pickers (a real phone's) return on the tap itself.
        elementUtils.waitUntilTrue("the picker's Select, or the document back in Check Approval", 8,
                () -> elementUtils.isPresent(PICKER_SELECT) || documents().contains(name));
        if (!documents().contains(name)) {
            WebElement select = elementUtils.waitForFirst(PICKER_SELECT, 1);
            if (select == null) throw new IllegalStateException("Android's file picker neither returned " + name + " nor shows Select. On screen: " + visibleMessages());
            select.click();
        }
        if (!elementUtils.waitUntilTrue("the document " + name + " in Check Approval", 30, () -> documents().size() > before && documents().contains(name))) {
            throw new IllegalStateException("Customer app Check Approval: " + name + " was not added; documents " + documents() + ". On screen: " + visibleMessages());
        }
    }

    public void submit() {
        tapRequired(Locators.id("cpEvidence_submitButton"), "Check Approval's Submit");
        if (!isClosed(30)) throw new IllegalStateException("Customer app Check Approval stayed open after Submit. On screen: " + visibleMessages());
    }

    private void clickGesture(WebElement element) {
        driver.executeScript("mobile: clickGesture", Map.of("elementId", ((org.openqa.selenium.remote.RemoteWebElement) element).getId()));
    }

    private WebElement editorDone() {
        WebElement back = elementUtils.waitForFirst(EDITOR_BACK, 5);
        if (back == null) return null;
        Rectangle b = back.getRect();
        int row = b.getY() + b.getHeight() / 2;
        WebElement done = null;
        int right = -1;
        for (WebElement button : driver.findElements(By.className("android.widget.Button"))) {
            Rectangle r = button.getRect();
            if (Math.abs(r.getY() + r.getHeight() / 2 - row) > b.getHeight() / 2 || r.getX() <= b.getX()) continue;
            if (r.getX() + r.getWidth() > right) {
                right = r.getX() + r.getWidth();
                done = button;
            }
        }
        return done;
    }
}
