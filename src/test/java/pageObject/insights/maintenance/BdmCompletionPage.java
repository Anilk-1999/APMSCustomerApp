package pageObject.insights.maintenance;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import utilities.Locators;
import utilities.ScreenSnapshot.Node;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Complete a Breakdown (BDM): the "BDM View Form" an Upcoming card opens, its Start screen ("Breakdown
 * Maintenance(BDM)", Maintenance > Upcoming > Start) and the completed BDM's view (Maintenance > Completed > View).
 */
public class BdmCompletionPage extends BdmCreatePage {

    public BdmCompletionPage(AndroidDriver driver) { super(driver); }

    // ═══════════════════════════════════════════════════════
    //  LOCATORS
    // ═══════════════════════════════════════════════════════

    private static final By VIEW_FORM_START = Locators.id("scheduleEdit_startBtn");
    private static final By START_DATE = Locators.id("scheduleTasks_startDateField");
    private static final By START_SUBMIT = Locators.id("scheduleTasks_submitBtn");
    private static final By ADD_MEMBER = Locators.id("scheduleTasks_addMemberBtn");
    private static final By REMOVE_MEMBER = Locators.idMatching("scheduleTasks_removeMemberBtn_\\d+");
    private static final By ADD_ADDITIONAL = Locators.id("scheduleTasks_addAdditionalActivityBtn");
    private static final By ADD_CUSTOM = Locators.id("scheduleTasks_addCustomActivityBtn");
    private static final By START_ADD_IMAGE = Locators.id("scheduleTasks_addImageBtn");
    private static final By ACTIVITY_CARD = Locators.idMatching("scheduleTasks_activityCard_\\d+_\\d+");
    private static final By DOWNLOAD = Locators.id("completedForm_downloadBtn");
    private static final By SHARE = Locators.id("completedForm_shareBtn");
    private static final By SAVE_SCREEN_NAME = AppiumBy.androidUIAutomator(
            "new UiSelector().packageName(\"com.google.android.documentsui\").className(\"android.widget.EditText\")");
    private static final By SAVE_SCREEN_SAVE = AppiumBy.androidUIAutomator(
            "new UiSelector().packageName(\"com.google.android.documentsui\").resourceId(\"android:id/button1\")");
    private static final By COMPLETED_CAUSE = Locators.id("completedForm_causeField");
    private static final By SHARE_SHEET = AppiumBy.androidUIAutomator(
            "new UiSelector().packageNameMatches(\"android|com.android.intentresolver|com.google.android.intentresolver\")");
    private static final Map<String, By> SECTION_TOGGLES = Map.of(
            "Activity Groups", Locators.id("completedForm_activityGroupsToggleBtn"),
            "Additional Activities", Locators.id("completedForm_additionalActivitiesToggleBtn"),
            "Custom Activities", Locators.id("completedForm_customActivitiesToggleBtn"),
            "Service Team Info", Locators.id("completedForm_serviceTeamToggleBtn"));
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.ENGLISH);

    // ═══════════════════════════════════════════════════════
    //  BDM VIEW FORM
    // ═══════════════════════════════════════════════════════

    public boolean isViewFormStartShown() { return elementUtils.waitForPresence(VIEW_FORM_START, 8); }

    public void tapViewFormField(String label) {
        By by = fieldOnScreen(label);
        if (by == null) throw new IllegalArgumentException("Test setup problem, not an app defect: no View Form field \"" + label + "\"");
        tapRequired(by, "the View Form's \"" + label + "\"");
    }

    public void clickViewFormStart() {
        tapRequired(VIEW_FORM_START, "the View Form's Start");
        if (!elementUtils.waitForPresence(START_DATE, 15)) {
            throw new IllegalStateException("Start did not open the Start screen. On screen: " + visibleMessages());
        }
    }

    // ═══════════════════════════════════════════════════════
    //  START SCREEN
    // ═══════════════════════════════════════════════════════

    public void clickStartBack() {
        for (int tap = 1; tap <= 3; tap++) {
            tapRequired(START_BACK, "the Start screen's back arrow");
            if (elementUtils.waitUntilTrue("back arrow took", 3, () -> elementUtils.isPresent(CONFIRMATION) || !elementUtils.isPresent(START_BACK))) return;
            System.out.println("[BdmCompletionPage] The Start screen's back arrow did not take (tap " + tap + ")");
        }
        throw new IllegalStateException("The Start screen's back arrow did not respond to 3 taps. On screen: " + visibleMessages());
    }

    public boolean isStartClosed() {
        return elementUtils.waitUntilTrue("Start screen closed", 20, () -> !elementUtils.isPresent(START_BACK));
    }

    public void typeOnStart(String label, String text) {
        By by = fieldOnScreen(label);
        if (by == null) throw new IllegalArgumentException("Test setup problem, not an app defect: no Start screen field \"" + label + "\"");
        formReveal(by, 12);
        typeInto(by, "\"" + label + "\"", text);
        closeFormKeyboard("the Start screen after typing " + label);
    }

    public LocalDateTime startScreenStamp(String label) {
        return LocalDateTime.parse(fieldTextOnScreen(label), STAMP);
    }

    private WebElement removeButtonOf(String name) {
        formReveal(ADD_MEMBER, 12);
        for (int pass = 0; pass < 2; pass++) {
            String id = removeButtonIdOnScreen(name);
            if (id != null) return elementUtils.waitForFirst(Locators.id(id), 3);
            dragInGutter(0.70, 0.45);
        }
        return null;
    }

    /** The delete icon's id of the member row showing {@code name} on the current screen; no scrolling. */
    private String removeButtonIdOnScreen(String name) {
        List<Node> nodes = snapshot();
        for (Node button : nodes) {
            if (!button.id().matches("scheduleTasks_removeMemberBtn_\\d+")) continue;
            for (Node n : nodes) {
                if (n.desc().trim().equals(name) && n.midY() >= button.top() - 10 && n.midY() <= button.bottom() + 10) return button.id();
            }
        }
        return null;
    }

    public boolean isMemberListedWithDelete(String name) { return removeButtonOf(name) != null; }

    /** Taps the member's delete icon until its row is gone - a tap right after the reveal's drag is often dropped. */
    public void removeMember(String name) {
        for (int tap = 1; tap <= 2; tap++) {
            WebElement remove = removeButtonOf(name);
            if (remove == null) {
                if (tap > 1) return;
                throw new org.openqa.selenium.NoSuchElementException("No delete icon for the member \"" + name + "\". On screen: " + visibleMessages());
            }
            elementUtils.waitForSettledRect(remove, 3);
            tapElementRealistic(remove);
            if (elementUtils.waitUntilTrue("\"" + name + "\" removed", 4, () -> removeButtonIdOnScreen(name) == null)) return;
        }
        throw new IllegalStateException("The member \"" + name + "\" is still listed after 2 taps on its delete icon. On screen: " + visibleMessages());
    }

    public boolean hasNoMember() {
        formReveal(ADD_MEMBER, 12);
        return driver.findElements(REMOVE_MEMBER).isEmpty();
    }

    public boolean isAddMemberShown() { return formReveal(ADD_MEMBER, 12); }

    public void clickAddMember() {
        formReveal(ADD_MEMBER, 12);
        tapRequired(ADD_MEMBER, "the Start screen's Assign Members \"+\"");
        if (!elementUtils.waitForPresence(MEMBERS_SHEET, 10)) {
            throw new IllegalStateException("The Select Members sheet did not open. On screen: " + visibleMessages());
        }
    }

    public String tickFirstOtherMember(String exclude) {
        elementUtils.waitForPresence(CHECKBOX, 10);
        for (WebElement box : driver.findElements(CHECKBOX)) {
            String name = String.valueOf(box.getAttribute("content-desc")).trim();
            if (name.isEmpty() || name.equals(exclude) || "true".equals(box.getAttribute("checked"))) continue;
            tickInSheet(name);
            return name;
        }
        throw new org.openqa.selenium.NoSuchElementException("The Select Members sheet offers no member besides \"" + exclude + "\". On screen: " + visibleMessages());
    }

    public boolean isActivityGroupListed(String group) { return formReveal(Locators.description(group), 12); }

    private WebElement activityCheckbox(String activity) {
        formReveal(Locators.description(activity), 12);
        for (WebElement card : driver.findElements(ACTIVITY_CARD)) {
            if (!String.valueOf(card.getAttribute("content-desc")).trim().equals(activity)) continue;
            String suffix = String.valueOf(card.getAttribute("resource-id")).replace("scheduleTasks_activityCard_", "");
            return elementUtils.waitForFirst(Locators.id("scheduleTasks_activityCheckbox_" + suffix), 3);
        }
        return null;
    }

    public boolean isActivityTicked(String activity) {
        WebElement box = activityCheckbox(activity);
        if (box == null) throw new org.openqa.selenium.NoSuchElementException("The Start screen lists no activity \"" + activity + "\". On screen: " + visibleMessages());
        return "true".equals(box.getAttribute("checked"));
    }

    public void untickActivity(String activity) {
        WebElement box = activityCheckbox(activity);
        if (box == null) throw new org.openqa.selenium.NoSuchElementException("The Start screen lists no activity \"" + activity + "\". On screen: " + visibleMessages());
        tapElementRealistic(box);
        elementUtils.waitUntilTrue("\"" + activity + "\" unticked", 5, () -> !isActivityTicked(activity));
    }

    public boolean isPlusShown(String section) {
        return formReveal(section.equals("Additional Activities") ? ADD_ADDITIONAL : ADD_CUSTOM, 12);
    }

    public String startImageCounter() {
        formReveal(IMAGE_COUNTER, 12);
        WebElement counter = elementUtils.waitForFirst(IMAGE_COUNTER, 5);
        return counter == null ? "" : String.valueOf(counter.getAttribute("content-desc")).trim();
    }

    public void addPhotoOnStart(int position) {
        formReveal(START_ADD_IMAGE, 12);
        tapRequired(START_ADD_IMAGE, "the Start screen's Add Image");
        pickGalleryPhoto(position, START_BACK, "Start screen");
    }

    public boolean isSubmitShown() { return formReveal(START_SUBMIT, 12); }

    public void clickStartSubmit() {
        if (!formReveal(START_SUBMIT, 12)) throw new org.openqa.selenium.NoSuchElementException("Submit is not on the Start screen. On screen: " + visibleMessages());
        tapRequired(START_SUBMIT, "the Start screen's Submit");
    }

    public List<String> clickStartSubmitAndRead() {
        if (!formReveal(START_SUBMIT, 12)) throw new org.openqa.selenium.NoSuchElementException("Submit is not on the Start screen. On screen: " + visibleMessages());
        return submitAndRead(START_SUBMIT, "the Start screen's Submit", START_BACK);
    }

    public void doubleTapStartSubmit() {
        if (!formReveal(START_SUBMIT, 12)) throw new org.openqa.selenium.NoSuchElementException("Submit is not on the Start screen. On screen: " + visibleMessages());
        doubleClickGestureElement(elementUtils.waitForFirst(START_SUBMIT, 5));
    }

    public void completeFromTracker(String cause) {
        clickTrackerTile("Upcoming");
        openTab("Upcoming", "Breakdown (BDM)");
        openBdmCard(cause);
        clickViewFormStart();
        pickDateOf("Start Date&Time *", java.time.LocalDate.now());
        pickDateTimeOf("End Date&Time *", startScreenStamp("Start Date&Time *").plusHours(1));
        clickStartSubmit();
        if (!isStartClosed()) throw new IllegalStateException("Completing \"" + cause + "\" left the Start screen open. On screen: " + visibleMessages());
        clickListBack();
        if (!isTrackerDisplayed()) throw new IllegalStateException("Back from Upcoming did not reach the tracker. On screen: " + visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  COMPLETED VIEW
    // ═══════════════════════════════════════════════════════

    public boolean isDownloadShown() { return elementUtils.waitForPresence(DOWNLOAD, 5); }

    public boolean isShareShown() { return elementUtils.waitForPresence(SHARE, 5); }

    public void tapDownload() { tapRequired(DOWNLOAD, "the completed view's Download"); }

    public String saveScreenFileName() {
        WebElement name = elementUtils.waitForFirst(SAVE_SCREEN_NAME, 10);
        return name == null ? "" : String.valueOf(name.getText());
    }

    public void tapSaveOnSaveScreen() {
        tapRequired(SAVE_SCREEN_SAVE, "the Android save screen's SAVE button");
        if (!elementUtils.waitUntilTrue("save screen closed", 10, () -> !elementUtils.isPresent(SAVE_SCREEN_SAVE))) {
            throw new IllegalStateException("The Android save screen stayed open after SAVE. On screen: " + visibleMessages());
        }
    }

    public void tapShare() { tapRequired(SHARE, "the completed view's Share"); }

    public boolean isShareSheetShown() { return elementUtils.waitForPresence(SHARE_SHEET, 8); }

    public void closeShareSheet() {
        tapAtRealistic(screenSize().getWidth() / 2, utilities.DeviceMetrics.statusBarHeight(driver) + 120);
        if (!elementUtils.waitUntilTrue("share sheet closed", 8, () -> !elementUtils.isPresent(SHARE_SHEET))) {
            throw new IllegalStateException("The Android share sheet stayed open after a tap outside it. On screen: " + visibleMessages());
        }
    }

    public void tapCompletedCause() { tapRequired(COMPLETED_CAUSE, "the completed view's Cause"); }

    public void toggleSection(String section) {
        By toggle = SECTION_TOGGLES.get(section);
        if (toggle == null) throw new IllegalArgumentException("Test setup problem, not an app defect: no section \"" + section + "\" with a toggle");
        if (!formReveal(toggle, 8)) throw new org.openqa.selenium.NoSuchElementException("The completed view has no \"" + section + "\" toggle. On screen: " + visibleMessages());
        tapRequired(toggle, "the \"" + section + "\" toggle");
        elementUtils.waitForPresence(toggle, 3);
    }

    public boolean revealViewText(String text) {
        return revealLine(line -> line.contains(text));
    }

    public Boolean isCompletedActivityTicked(String activity) {
        revealViewText(activity);
        List<Node> nodes = snapshot();
        Node row = null;
        for (Node n : nodes) if (n.desc().trim().equals(activity)) { row = n; break; }
        if (row == null) return null;
        for (Node n : nodes) {
            if (n.cls().endsWith("CheckBox") && Math.abs(n.midY() - row.midY()) <= 40) return n.checked();
        }
        return null;
    }

    public boolean serviceTeamLists(String member) {
        revealViewText("Submitted By");
        List<String> lines = screenLines();
        int from = lines.indexOf("Service Team / Member Names");
        int to = lines.indexOf("Submitted By");
        return from >= 0 && to > from && lines.subList(from + 1, to).contains(member);
    }

    public String serviceTeamValue(String label) {
        revealViewText(label);
        return viewValue(label);
    }

    public boolean serviceTeamReads(String sentence) {
        String wanted = sentence.replaceAll("\\s+", " ").trim();
        revealViewText("Estimated duration");
        for (String line : screenLines()) {
            if (line.replaceAll("\\s+", " ").trim().equals(wanted)) return true;
        }
        return false;
    }
}
