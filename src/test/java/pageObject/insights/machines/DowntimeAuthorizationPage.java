package pageObject.insights.machines;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;

import io.appium.java_client.android.AndroidDriver;
import utilities.Locators;
import utilities.ScreenSnapshot.Node;

/**
 * The popup a Stopped session's sheet opens to authorize its reason or add to it (explored 2026-11-22): "Stopped", its
 * number, the Tentative and Actual Reason (dropdowns in the Details, read-only in the Summary's Edit), "Select Authorized
 * Reason" (the Details' "+ Authorize Reason" and Edit only), "Add Comment (n/250)", "Voice messages n / 2" (recorded with
 * the microphone, up to 60 s a clip: "Recording… 00:06 / 01:00", a stop button, then a clip with play and delete),
 * "Add Image" with "(n/10 Uploaded)" (Take a Photo / Choose from Gallery), and Submit. A save puts up the snackbar
 * "Success | Updated Successfully."; a Submit without an authorized reason closes the popup and saves nothing.
 */
public class DowntimeAuthorizationPage extends ProductionPlanBasePage {

    private static final String SUBMIT = "addAuthPopup_submitBtn";
    private static final String CLOSE = "addAuthPopup_closeBtn";
    private static final String COMMENT = "addAuthPopup_commentField";
    private static final String AUTHORIZED = "addAuthPopup_authorizedReasonDropdown";
    private static final String RECORD = "audioCommentRecorder_addRecordingBtn";
    private static final String STOP = "audioCommentRecorder_stopBtn";
    private static final String IMAGE = "addAuthPopup_addImageBtn";
    private static final String TAKE_PHOTO = "imagePickerOptions_takePhotoBtn";
    private static final String DELETE_CLIP = "audioCommentRecorder_deleteBtn_local_";
    private static final String ALERT_EXIT = "eventAlert_confirmExitBtn";
    private static final String ALERT_CLOSE = "eventAlert_closeBtn";
    private static final By SHUTTER = Locators.idMatching(".*:id/shutter_button");
    private static final By CAMERA_DONE = Locators.idMatching(".*:id/done_button");
    private static final Pattern VOICES = Pattern.compile("(\\d+) / (\\d+)");
    private static final Pattern IMAGES = Pattern.compile("\\((\\d+)/(\\d+) Uploaded\\)");
    private static final Pattern COMMENT_COUNT = Pattern.compile("Add Comment \\((\\d+)/(\\d+)\\)");
    private static final Pattern TIMER = Pattern.compile("(\\d{2}):(\\d{2}) / \\d{2}:\\d{2}");

    public DowntimeAuthorizationPage(AndroidDriver driver) {
        super(driver);
    }

    public boolean isOpen(int secs) {
        return elementUtils.waitUntilTrue("the stop popup", secs, () -> byId(snapshot(), SUBMIT) != null);
    }

    /**
     * From an open stop sheet (Summary or Details): its Edit (bottom bar) or its "+ Authorize Reason", then the popup
     * waited for.
     */
    public void openFromSheet(String button) {
        String suffix = switch (button) {
            case "Edit" -> "_editBottomNavBtn";
            case "+ Authorize Reason" -> "_authorizeReasonBtn";
            default -> throw new IllegalArgumentException("Stop sheet: no button called \"" + button + "\"");
        };
        Node[] found = {null};
        int h = (int) screenSize().getHeight();
        // Edit sits in the sheet's bottom bar; "+ Authorize Reason" in its content, where it can be under that bar or
        // below the fold: the content is dragged up until it is clear of the bar
        boolean inContent = !button.equals("Edit");
        for (int i = 0; i < 5 && found[0] == null; i++) {
            if (elementUtils.waitUntilTrue("\"" + button + "\" on the stop sheet", 3, () -> {
                for (Node n : snapshot()) if (n.id().endsWith(suffix) && (!inContent || n.bottom() < h - 150)) return (found[0] = n) != null;
                return false;
            })) break;
            String before = position(snapshot());
            pointerDrag(360, (int) (h * 0.80), (int) (h * 0.55));
            lookAfterDrag(before);
        }
        if (found[0] == null) throw new NoSuchElementException("Stop sheet: no \"" + button + "\". On screen: " + visibleMessages());
        tapNode(found[0]);
        if (!isOpen(10)) throw new IllegalStateException("Stop sheet: \"" + button + "\" opened no popup. On screen: " + visibleMessages());
    }

    public boolean offersAuthorizedReason() {
        return byId(snapshot(), AUTHORIZED) != null;
    }

    // ═══════════════════════════════════════════════════════
    //  AUTHORIZED REASON
    // ═══════════════════════════════════════════════════════

    /** Opens "Select Authorized Reason", taps the first reason it offers and waits for the dropdown to show it. */
    public String pickFirstAuthorizedReason() {
        Node dd = byId(snapshot(), AUTHORIZED);
        if (dd == null) throw new NoSuchElementException("Stop popup: no \"Select Authorized Reason\". On screen: " + visibleMessages());
        tapNode(dd);
        List<Node>[] menu = new List[] {List.of()};
        if (!elementUtils.waitUntilTrue("the authorized reasons", 8, () -> !(menu[0] = menuRows(snapshot(), dd)).isEmpty())) {
            throw new IllegalStateException("Stop popup: \"Select Authorized Reason\" opened no list. On screen: " + visibleMessages());
        }
        String reason = menu[0].get(0).desc().trim();
        tapNode(menu[0].get(0));
        if (!elementUtils.waitUntilTrue("the authorized reason to read " + reason, 8, () -> authorizedReason().equals(reason))) {
            throw new IllegalStateException("Stop popup: after picking \"" + reason + "\" the authorized reason reads \"" + authorizedReason() + "\"");
        }
        return reason;
    }

    /** "Select Authorized Reason\nBand feed" gives "Band feed"; "" while none is picked. */
    public String authorizedReason() {
        Node dd = byId(snapshot(), AUTHORIZED);
        if (dd == null) return "";
        for (Node n : snapshot()) {
            String d = n.desc();
            if (d.startsWith("Select Authorized Reason")) {
                String[] l = d.split("\n");
                return l.length > 1 ? l[1].trim() : "";
            }
        }
        return "";
    }

    /** The reasons listed under the dropdown: one-line nodes below it, the dropdown's width. */
    private static List<Node> menuRows(List<Node> nodes, Node dd) {
        List<Node> out = new ArrayList<>();
        for (Node n : nodes) {
            String d = n.desc().trim();
            if (d.isEmpty() || d.contains("\n") || d.equals("Dismiss") || n.top() < dd.bottom() - 4) continue;
            if (n.box().getWidth() > dd.box().getWidth() * 0.8 && n.box().getHeight() < 120 && n.left() >= dd.left() - 4) out.add(n);
        }
        out.sort(java.util.Comparator.comparingInt(Node::top));
        return out;
    }

    // ═══════════════════════════════════════════════════════
    //  COMMENT
    // ═══════════════════════════════════════════════════════

    /** The comment field emptied and the text typed in; the text the field holds afterwards is returned. */
    public String typeComment(String text) {
        WebElement field = elementUtils.waitForFirst(Locators.id(COMMENT), 8);
        if (field == null) throw new NoSuchElementException("Stop popup: no comment field. On screen: " + visibleMessages());
        field.click();
        field.clear();
        field.sendKeys(text);
        // the open keyboard takes Add Image, the voice messages and Submit out of the tree (2026-11-22: "Add Image is
        // not on screen" right after a comment), so it is closed - without Back, which would close the popup
        keyboardUtils.dismissKeyboardWithoutBack();
        return comment();
    }

    public String comment() {
        WebElement field = elementUtils.firstOrNull(Locators.id(COMMENT));
        return field == null ? "" : String.valueOf(field.getText()).trim();
    }

    /** "Add Comment (21/250)": the characters typed and the most allowed; {-1, -1} when the label is not shown. */
    public int[] commentCount() {
        for (Node n : snapshot()) {
            for (String s : List.of(n.desc(), n.text(), n.hint())) {
                Matcher m = COMMENT_COUNT.matcher(s);
                if (m.find()) return new int[] {Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2))};
            }
        }
        return new int[] {-1, -1};
    }

    // ═══════════════════════════════════════════════════════
    //  VOICE
    // ═══════════════════════════════════════════════════════

    /**
     * Records one clip with the microphone: the record button, the timer waited for until it reads the seconds asked,
     * then the stop button; the count ("1 / 2") is waited for to go up.
     */
    public void recordVoice(int seconds) {
        int before = voiceCount()[0];
        tapRequired(Locators.id(RECORD), "the record button of Voice messages");
        if (!elementUtils.waitUntilTrue("the recording to run " + seconds + " s", seconds + 15, () -> timerSeconds() >= seconds)) {
            throw new IllegalStateException("Stop popup: the recording timer did not reach " + seconds + " s. On screen: " + visibleMessages());
        }
        // a stop tap the busy app lets go by (2026-11-22, right after a camera photo: still "Recording..." at 00:16) is
        // made again while the stop button is still there; a second tap on a stopped recorder finds no stop button
        for (int tap = 1; tap <= 3; tap++) {
            if (byId(snapshot(), STOP) == null) break;
            tapRequired(Locators.id(STOP), "the stop button of the recording");
            if (elementUtils.waitUntilTrue("the voice count to go up", 6, () -> voiceCount()[0] == before + 1)) return;
        }
        if (!elementUtils.waitUntilTrue("the voice count to go up", 4, () -> voiceCount()[0] == before + 1)) {
            throw new IllegalStateException("Stop popup: the voice messages read " + voiceCount()[0] + " / " + voiceCount()[1] + " after a clip, not " + (before + 1)
                    + (byId(snapshot(), STOP) != null ? " - still recording after 3 taps on its stop button" : ""));
        }
    }

    private int timerSeconds() {
        for (Node n : snapshot()) {
            Matcher m = TIMER.matcher(n.desc());
            if (m.find() && n.desc().contains("01:00")) return Integer.parseInt(m.group(1)) * 60 + Integer.parseInt(m.group(2));
        }
        return -1;
    }

    /** "1 / 2": the clips recorded and the most allowed. */
    public int[] voiceCount() {
        for (Node n : snapshot()) {
            Matcher m = VOICES.matcher(n.desc().trim());
            if (m.matches()) return new int[] {Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2))};
        }
        return new int[] {-1, -1};
    }

    /** Whether another clip can be recorded (the record button is still offered). */
    public boolean offersRecording() {
        return byId(snapshot(), RECORD) != null;
    }

    /** "Maximum recordings reached", shown in place of the record button once 2 clips are in. */
    public boolean saysMaximumRecordingsReached() {
        return byDesc(snapshot(), "Maximum recordings reached") != null;
    }

    /** The newest clip's delete (×): removed at once, no confirmation (2026-11-22); the count is waited for to go down. */
    public void deleteNewestClip() {
        int before = voiceCount()[0];
        tapRequired(Locators.id(DELETE_CLIP + (before - 1)), "the delete (×) of voice message " + before);
        if (!elementUtils.waitUntilTrue("the voice count to go down", 8, () -> voiceCount()[0] == before - 1)) {
            throw new IllegalStateException("Stop popup: the voice messages read " + voiceCount()[0] + " / " + voiceCount()[1] + " after a delete, not " + (before - 1));
        }
    }

    // ═══════════════════════════════════════════════════════
    //  IMAGES
    // ═══════════════════════════════════════════════════════

    /**
     * Photos first..last of the gallery (the photo picker lists the newest first) added through the image options the
     * BDM form uses too. The popup takes only camera photos of the last 3 hours (the app's rule, user 2026-11-22) and
     * opens no image editor after the picker.
     */
    public void addImages(int first, int last) {
        int before = Math.max(0, imageCount()[0]);
        tapRequired(Locators.id(IMAGE), "Add Image on the stop popup");
        new pageObject.insights.maintenance.BdmCreatePage(driver).pickPhotosFromGallery(first, last, Locators.id(SUBMIT), "the stop popup", false);
        // the upload runs after the picker closes; a picture the app refuses never counts, so this only waits
        elementUtils.waitUntilTrue("the image count to go up", 15, () -> imageCount()[0] > before);
    }

    /**
     * Add Image > Take a Photo, the camera app's shutter and its Done, then the popup waited for to count one more
     * uploaded image.
     */
    public void takePhoto() {
        int before = Math.max(0, imageCount()[0]);
        tapRequired(Locators.id(IMAGE), "Add Image on the stop popup");
        tapRequired(Locators.id(TAKE_PHOTO), "Take a Photo in the image options");
        // the device's camera app (the emulator's: com.android.camera2): its shutter, then Done on the photo taken
        // a shutter tapped while the camera is still starting takes no photo: tapped again until Done shows
        for (int tap = 0; tap < 3 && !elementUtils.isPresent(CAMERA_DONE); tap++) {
            tapRequired(SHUTTER, "the camera's shutter");
            elementUtils.waitUntilTrue("the camera's Done", 8, () -> elementUtils.isPresent(CAMERA_DONE));
        }
        tapRequired(CAMERA_DONE, "the camera's Done after the photo");
        if (!elementUtils.waitUntilTrue("the photo to upload", 30, () -> imageCount()[0] == before + 1)) {
            throw new IllegalStateException("Stop popup: after a photo the images read \"(" + imageCount()[0] + "/" + imageCount()[1]
                    + " Uploaded)\", not " + (before + 1) + ". On screen: " + visibleMessages());
        }
    }

    /**
     * Add Image > Choose from Gallery, the picture taken at that time ticked in the photo picker (its tile reads "Photo
     * taken on Nov 22, 2026, 7:08:22 PM"; the picker is dragged down until it shows), Add, then the popup waited for.
     * The image count afterwards is returned: the app refuses some pictures without a word (only camera photos of
     * the last 3 hours are taken, user 2026-11-22), so it is waited for 10 s to go up and read either way.
     */
    public int addFromGalleryTakenAt(java.time.LocalDateTime taken) {
        int before = Math.max(0, imageCount()[0]);
        tapRequired(Locators.id(IMAGE), "Add Image on the stop popup");
        tapRequired(Locators.id("imagePickerOptions_galleryBtn"), "Choose from Gallery in the image options");
        String when = taken.format(java.time.format.DateTimeFormatter.ofPattern("MMM d, yyyy, h:mm:ss a", java.util.Locale.ENGLISH));
        Node[] tile = {null};
        int h = (int) screenSize().getHeight();
        for (int look = 0; look < 8 && tile[0] == null; look++) {
            elementUtils.waitUntilTrue("the picture of " + when + " in the photo picker", 4, () -> {
                for (Node n : snapshot()) {
                    // Android writes a narrow no-break space before AM/PM
                    if (n.desc().replace(' ', ' ').replace(' ', ' ').endsWith(when)) return (tile[0] = n) != null;
                }
                return false;
            });
            if (tile[0] == null) {
                String before2 = position(snapshot());
                pointerDrag(360, (int) (h * 0.80), (int) (h * 0.45));
                lookAfterDrag(before2);
            }
        }
        if (tile[0] == null) throw new NoSuchElementException("Photo picker: no picture taken " + when + ". On screen: " + visibleMessages());
        tapNode(tile[0]);
        By add = Locators.textMatching("Add \\(1\\)");
        tapRequired(add, "Add (1) in the photo picker");
        if (!isOpen(20)) throw new IllegalStateException("The photo picker did not return to the stop popup. On screen: " + visibleMessages());
        elementUtils.waitUntilTrue("the image count to go up", 10, () -> imageCount()[0] > before);
        return imageCount()[0];
    }

    /**
     * The device's camera app ready: its shutter shown (the emulator's camera takes ~8 s to start). The location
     * question it asks on its first start ("Allow Camera to access this device's location?") is answered Don't allow.
     */
    public void waitForCameraShutter() {
        By deny = Locators.idMatching(".*:id/permission_deny_button");
        boolean ready = elementUtils.waitUntilTrue("the camera's shutter", 20, () -> {
            if (elementUtils.isPresent(deny)) {
                WebElement d = elementUtils.firstOrNull(deny);
                if (d != null) d.click();
            }
            return elementUtils.isPresent(SHUTTER);
        });
        if (!ready) throw new NoSuchElementException("The camera app shows no shutter within 20 s. On screen: " + visibleMessages());
    }

    public void tapCameraShutter() {
        waitForCameraShutter();
        tapElementRealistic(elementUtils.firstOrNull(SHUTTER));
    }

    /** "(3/10 Uploaded)": the images added and the most allowed. */
    public int[] imageCount() {
        for (Node n : snapshot()) {
            Matcher m = IMAGES.matcher(n.desc());
            if (m.find()) return new int[] {Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2))};
        }
        return new int[] {-1, -1};
    }

    // ═══════════════════════════════════════════════════════
    //  SUBMIT AND CLOSE
    // ═══════════════════════════════════════════════════════

    /**
     * Submit, then the popup waited for to close; the snackbar the app puts up meanwhile ("Success | Updated
     * Successfully.") is returned, or "" when none was seen.
     */
    public String submit() {
        tapRequired(Locators.id(SUBMIT), "Submit on the stop popup");
        String[] bar = {""};
        boolean closed = elementUtils.waitUntilTrue("the stop popup to close", 30, () -> {
            List<Node> nodes = snapshot();
            for (Node n : nodes) {
                String d = n.desc();
                if (d.startsWith("Success") || d.startsWith("Alert") || d.contains("Updated Successfully")) bar[0] = d.replace("\n", " | ").trim();
            }
            return byId(nodes, SUBMIT) == null;
        });
        if (!closed) throw new IllegalStateException("Stop popup: still open 30 s after Submit. On screen: " + visibleMessages());
        if (bar[0].isEmpty()) {
            elementUtils.waitUntilTrue("the snackbar after Submit", 4, () -> {
                for (Node n : snapshot()) {
                    if (n.desc().startsWith("Success") || n.desc().startsWith("Alert")) bar[0] = n.desc().replace("\n", " | ").trim();
                }
                return !bar[0].isEmpty();
            });
        }
        return bar[0];
    }

    /** The popup's X; nothing is saved. */
    public void close() {
        tapRequired(Locators.id(CLOSE), "the stop popup's close button");
        if (!elementUtils.waitUntilTrue("the stop popup to close", 8, () -> byId(snapshot(), SUBMIT) == null)) {
            throw new IllegalStateException("Stop popup: still open after its close button");
        }
    }

    /** The popup's X only: with unsaved changes the app asks first ("Confirmation Alert"). */
    public void tapClose() {
        tapRequired(Locators.id(CLOSE), "the stop popup's close button");
    }

    /**
     * The "Confirmation Alert" put up over the popup: its title and message ("Confirmation Alert | Are you sure you want
     * to exit ? Any unsaved changes will be lost."), or "" when none came within 5 s.
     */
    public String confirmationAlert() {
        String[] text = {""};
        elementUtils.waitUntilTrue("the Confirmation Alert", 5, () -> {
            List<Node> nodes = snapshot();
            if (byId(nodes, ALERT_EXIT) == null) return false;
            List<String> parts = new ArrayList<>();
            for (Node n : nodes) {
                String d = n.desc().trim();
                if (d.equals("Confirmation Alert") || d.startsWith("Are you sure")) parts.add(d);
            }
            text[0] = String.join(" | ", parts);
            return true;
        });
        return text[0];
    }

    /** "Yes, Exit" on the Confirmation Alert: the alert and the popup are waited for to close. */
    public void confirmExit() {
        tapRequired(Locators.id(ALERT_EXIT), "\"Yes, Exit\" on the Confirmation Alert");
        if (!elementUtils.waitUntilTrue("the stop popup to close", 8, () -> {
            List<Node> nodes = snapshot();
            return byId(nodes, SUBMIT) == null && byId(nodes, ALERT_EXIT) == null;
        })) {
            throw new IllegalStateException("Stop popup: still open after \"Yes, Exit\". On screen: " + visibleMessages());
        }
    }

    /** The Confirmation Alert's own X: the alert goes, the popup stays. */
    public void closeConfirmationAlert() {
        tapRequired(Locators.id(ALERT_CLOSE), "the Confirmation Alert's close button");
        if (!elementUtils.waitUntilTrue("the Confirmation Alert to close", 8, () -> byId(snapshot(), ALERT_EXIT) == null)) {
            throw new IllegalStateException("Stop popup: the Confirmation Alert stayed after its close button");
        }
    }

    public static By submitButton() {
        return Locators.id(SUBMIT);
    }
}
