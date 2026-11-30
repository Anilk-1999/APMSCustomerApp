package pageObject.insights.maintenance;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import pageObject.BasePage;
import utilities.Locators;
import utilities.ScreenSnapshot;
import utilities.ScreenSnapshot.Node;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Insights > Maintenance: the Maintenance Tracker, the BDM Request Form (Schedule and Serviced) with its pickers and
 * sheets, and the lists, filters and views a BDM is read back in. Shared by the Cancel, Reschedule and Completion pages.
 * Ids are qa.52's runtime ids (InspectMaintenanceIds, 2026-11-03), several unlike the static id list.
 */
public class BdmCreatePage extends BasePage {

    public BdmCreatePage(AndroidDriver driver) { super(driver); }

    public static final String AUTOMATION_MACHINE = "Quick QA APMS Production Machine";

    // ═══════════════════════════════════════════════════════
    //  LOCATORS
    // ═══════════════════════════════════════════════════════

    // ── Tracker (dashboard Maintenance tab) and the machine view's tracker widget ─────────────────────────────────
    protected static final By TRACKER_ADD = Locators.id("maintenanceAnalysis_addBtn");
    protected static final By TRACKER_HEADER = Locators.descriptionStartingWith("Maintenance Tracker");
    protected static final By NAV_MAINTENANCE = Locators.id("dashboardPage_navMaintenance");
    protected static final By NAV_OVERVIEW = Locators.DASHBOARD_NAV_OVERVIEW;
    protected static final By MACHINE_TRACKER_ADD = Locators.id("m2MaintenanceWidget_addButton");
    protected static final By MACHINE_TRACKER_UPCOMING = Locators.id("m2MaintenanceWidget_upcomingCard");
    protected static final By MACHINE_TRACKER_LAST_CARD = Locators.id("m2MaintenanceWidget_rescheduledCard");
    private static final Map<String, String[]> TILES = Map.of(
            "Upcoming", new String[] {"upcoming", "upcoming"}, "Delayed", new String[] {"delayed", "delayed"},
            "Completed", new String[] {"completed", "completed"}, "PM", new String[] {"periodic", "pm"},
            "Cancelled", new String[] {"cancelled", "cancelled"}, "Rescheduled", new String[] {"rescheduled", "rescheduled"});

    // ── Select Request Form sheet ────────────────────────────────────────────────────────────────────────────────
    protected static final By REQUEST_SHEET = Locators.description("Select Request Form");
    protected static final By REQUEST_SHEET_CLOSE = Locators.id("formSelection_closeBtn");

    // ── BDM Request Form ─────────────────────────────────────────────────────────────────────────────────────────
    protected static final By FORM_TITLE = Locators.description("BDM Request Form");
    protected static final By FORM_BACK = Locators.id("newRequestForm_backBtn");
    private static final String FORM = "newRequestForm_";
    protected static final By FOCUSED_FIELD = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.EditText\").focused(true)");
    protected static final By IMAGE_COUNTER = Locators.descriptionContaining("Uploaded)");
    protected static final By IMAGE_GALLERY = Locators.id("imagePickerOptions_galleryBtn");
    private static final String PHOTO_PICKER = "com.google.android.providers.media.module";
    protected static final By PICKER_PHOTO = AppiumBy.androidUIAutomator(
            "new UiSelector().packageName(\"" + PHOTO_PICKER + "\").descriptionStartsWith(\"Photo taken on\")");
    protected static final By PICKER_SELECT = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceId(\"" + PHOTO_PICKER + ":id/preview_add_or_select_button\")");
    protected static final By PICKER_ADD = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceId(\"" + PHOTO_PICKER + ":id/button_add\")");
    /** The image editor qa.61 opens after the picker's "Add (1)": tools Crop, Brush, Text, Link, Flip, Rotate left/right. */
    protected static final By EDITOR_CROP = Locators.description("Crop");
    private static final By EDITOR_BACK = AppiumBy.androidUIAutomator("new UiSelector().className(\"android.widget.Button\").description(\"Back\")");
    private static final By BUTTONS = By.className("android.widget.Button");
    protected static final By PICKER_UP = AppiumBy.androidUIAutomator(
            "new UiSelector().packageName(\"" + PHOTO_PICKER + "\").description(\"Navigate up\")");
    protected static final By IMAGE_DELETE = Locators.id("imagePickerOptions_deleteBtn");
    protected static final By IMAGE_DELETE_CONFIRM = Locators.id("imagePickerOptions_deleteConfirmRemoveBtn");

    // ── Confirmation Alert (leaving the form with typed data) ────────────────────────────────────────────────────
    protected static final By CONFIRMATION = Locators.description("Confirmation Alert");
    protected static final By CONFIRMATION_MESSAGE = Locators.descriptionContaining("Are you sure");
    protected static final By CONFIRM_YES_EXIT = Locators.id("backPop_confirmExitBtn");
    protected static final By CONFIRM_CLOSE = Locators.id("backPop_closeBtn");

    // ── Pickers ──────────────────────────────────────────────────────────────────────────────────────────────────
    protected static final By DIALOG_OK = AppiumBy.accessibilityId("OK");
    protected static final By DIALOG_CANCEL = AppiumBy.accessibilityId("Cancel");
    protected static final By NEXT_MONTH = AppiumBy.accessibilityId("Next month");
    protected static final By CALENDAR_HEADER = Locators.descriptionStartingWith("Select date");
    protected static final By CLOCK = Locators.descriptionStartingWith("Select hours");
    protected static final By CLOCK_HEADER = Locators.descriptionContaining("Select time");
    protected static final By CLOCK_MINUTES = Locators.descriptionStartingWith("Select minutes");
    protected static final By CLOCK_TEXT_MODE = AppiumBy.accessibilityId("Switch to text input mode");
    protected static final By TEXT_FIELDS = AppiumBy.className("android.widget.EditText");
    protected static final By DURATION_APPLY = Locators.id("durationSelector_applyButton");
    protected static final By DURATION_CLOSE = Locators.id("durationSelector_closeButton");
    protected static final By DURATION_DRUMS = AppiumBy.className("android.widget.SeekBar");
    private static final int DRUM_STEP_PX = 70;

    // ── Members / activity sheets (both use addFormsNActivities_*) and the "+" popups ─────────────────────────────
    protected static final By MEMBERS_SHEET = Locators.description("Select Members");
    protected static final By CHECKBOX = AppiumBy.className("android.widget.CheckBox");
    protected static final By SHEET_SEARCH = Locators.id("addFormsNActivities_searchField");
    protected static final By SHEET_SELECT_ALL = Locators.id("addFormsNActivities_selectAllBtn");
    protected static final By SHEET_SUBMIT = Locators.id("addFormsNActivities_submitBtn");
    protected static final By SHEET_ADD = Locators.id("addFormsNActivities_addBtn");
    protected static final By POPUP_CLOSE = Locators.POPUP_CLOSE;
    protected static final By GROUP_POPUP_ADD_ACTIVITY = Locators.id("addForms_addActivityBtn");
    protected static final By ACTIVITIES_SHEET_SUBMIT = Locators.id("actGrpBottomList_submitBtn");
    protected static final By ACTIVITY_FUNCTION_SWITCH = Locators.id("addActivity_functionalSwitch");
    protected static final By NEW_GROUP_OR_ACTIVITY_SUBMIT = Locators.idMatching("addForms_submitBtn|addActivity_submitBtn");
    protected static final By CUSTOM_ACTIVITY_FIELD = Locators.id("customActivityDialog_activityField");
    protected static final By CUSTOM_ACTIVITY_SUBMIT = Locators.id("customActivityDialog_submitBtn");

    // ── Lists (Delayed shares the upcomingPage_ ids) ────────────────────────────────────────────────────────────
    protected static final By LIST_BACK = Locators.idMatching(".*Page_backBtn");
    protected static final By UPCOMING_BDM_TAB = Locators.id("upcomingPage_bdmTab");
    protected static final By COMPLETED_BDM_TAB = Locators.id("completedPage_bdmTab");
    protected static final By SELECTED_RANGE = Locators.descriptionStartingWith("Selected Range\n");
    protected static final By BDM_CARD = Locators.descriptionMatching("(?s)# ?RQ.*");
    protected static final By CARD_ACTION = Locators.idMatching(".*_(edit|reschedule|cancel)Btn_\\d+");
    protected static final By END_OF_LIST = Locators.description("End Of List");
    protected static final By NO_RESULTS = Locators.description("No results found");

    // ── Filters sheet and its date range ────────────────────────────────────────────────────────────────────────
    protected static final By FILTERS_TITLE = Locators.descriptionMatching("Filters?");
    protected static final By FILTER_APPLY = Locators.id("maintainFilterPage_applyBtn");
    protected static final By FILTER_CLEAR_ALL = Locators.id("maintainFilterPage_clearAllBtn");
    protected static final By FILTER_RANGE_TILE = Locators.id("maintainFilterPage_dateRangeTile");
    protected static final By FILTER_RANGE_BTN = Locators.id("dateRangeTile_filterBtn");
    protected static final By FILTER_CATEGORY = Locators.idMatching("maintainFilterPage_drawerItem_.*");
    protected static final By FILTER_OPTION = CHECKBOX;
    protected static final By RANGE_TITLE = Locators.description("Select Date Range");
    protected static final By RANGE_APPLY = Locators.id("maintenanceFilter_applyBtn");
    protected static final By RANGE_CANCEL = Locators.id("maintenanceFilter_cancelBtn");

    // ── Views and the popups over the list (View Form, Start screen, Cancelled, Rescheduled, Completed) ──────────
    protected static final By VIEW_BACK = Locators.idMatching(
            "scheduleEdit_backBtn|scheduleTasks_backBtn|rescheduleDetailView_backBtn|cancelledView_backBtn|completedForm_backBtn");
    protected static final By START_BACK = Locators.id("scheduleTasks_backBtn");
    protected static final By VIEW_FORM_BACK = Locators.id("scheduleEdit_backBtn");
    protected static final By CANCEL_POPUP = Locators.description("Cancel Record");
    protected static final By CANCEL_REASON = Locators.id("formCancel_reasonField");
    protected static final By RESCHEDULE_POPUP = Locators.description("BDM Reschedule");
    protected static final By RESCHEDULE_DATE_FIELD = Locators.id("reschedulePop_rescheduleDateField");

    protected static boolean isCardText(String desc) { return desc.matches("(?s)# ?RQ.*"); }

    protected static final DateTimeFormatter FIELD_DATE = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    private String mode = "schedule";

    // ═══════════════════════════════════════════════════════
    //  TRACKER
    // ═══════════════════════════════════════════════════════

    public void clickInsightsTile(String label) {
        try {
            tapRequired(Locators.id("drawerComponent_menuItem_" + label), "the \"" + label + "\" Insights tile");
        } catch (org.openqa.selenium.StaleElementReferenceException redrawn) {
            tapRequired(Locators.id("drawerComponent_menuItem_" + label), "the \"" + label + "\" Insights tile");
        }
    }

    public boolean isTrackerDisplayed() {
        long start = System.currentTimeMillis();
        boolean shown = trackerShownWithin(6);
        if (!shown && elementUtils.isPresent(NAV_MAINTENANCE)) {
            System.out.println("[BdmCreatePage] Maintenance Tracker still loading after 6 s - reopening the tab");
            tapRequired(NAV_OVERVIEW, "the Overview tab");
            elementUtils.waitForPresence(NAV_OVERVIEW, 5);
            tapRequired(NAV_MAINTENANCE, "the Maintenance tab");
            shown = trackerShownWithin(30);
        }
        long took = System.currentTimeMillis() - start;
        if (took > 5000) System.out.println("[BdmCreatePage] Maintenance Tracker took " + took / 1000 + " s to show (" + shown + ")");
        return shown;
    }

    private boolean trackerShownWithin(int seconds) {
        return elementUtils.waitUntilTrue("Maintenance Tracker", seconds,
                () -> elementUtils.isPresent(TRACKER_ADD) && elementUtils.isPresent(TRACKER_HEADER));
    }

    private String headerLine(By header) {
        WebElement e = elementUtils.waitForFirst(header, 10);
        if (e == null) return "";
        String[] lines = String.valueOf(e.getAttribute("content-desc")).split("\n", 2);
        return lines.length > 1 ? lines[1].trim() : "";
    }

    /**
     * Back from a list, the tracker reloads its counts and rebuilds its tiles; a tap during the rebuild is lost (full run
     * 5: three taps on "Cancelled" while the tiles were missing). Waits for the tile with the same count for 1 s.
     */
    private void tileSettled(By tile) {
        String[] last = {null};
        long[] since = {System.currentTimeMillis()};
        elementUtils.waitUntilTrue("tracker tile settled", 10, () -> {
            String now;
            try {
                WebElement t = elementUtils.firstOrNull(tile);
                now = t == null ? null : String.valueOf(t.getAttribute("content-desc"));
            } catch (org.openqa.selenium.StaleElementReferenceException rebuilt) {
                now = null;
            }
            if (now == null || !now.equals(last[0])) {
                last[0] = now;
                since[0] = System.currentTimeMillis();
                return false;
            }
            return System.currentTimeMillis() - since[0] >= 1000;
        });
    }

    private void trackerTopShowing(By target) {
        for (int drag = 0; drag < 4 && !elementUtils.isPresent(target); drag++) dragInGutter(0.30, 0.75);
    }

    public String trackerDescription() {
        trackerTopShowing(TRACKER_HEADER);
        return headerLine(TRACKER_HEADER);
    }

    protected static String tilePart(String label, int index) {
        String[] parts = TILES.get(label);
        if (parts == null) throw new IllegalArgumentException("Test setup problem, not an app defect: no tracker tile \"" + label + "\". Known: " + TILES.keySet());
        return parts[index];
    }

    /** The tracker rebuilds its tiles when its counts arrive, so a handle can go stale between the find and the read. */
    private int countOf(By tile, String label) {
        String desc = null;
        for (int read = 1; read <= 3 && desc == null; read++) {
            WebElement e = elementUtils.waitForFirst(tile, 10);
            if (e == null) return -1;
            try {
                desc = String.valueOf(e.getAttribute("content-desc"));
            } catch (org.openqa.selenium.StaleElementReferenceException rebuilt) { /* find it again */ }
        }
        if (desc == null) return -1;
        String[] lines = desc.split("\n");
        if (lines.length < 2 || !lines[1].trim().equals(label)) return -1;
        try { return Integer.parseInt(lines[0].trim()); } catch (NumberFormatException notACount) { return -1; }
    }

    public int trackerTileCount(String label) {
        By tile = Locators.id("maintenanceAnalysis_" + tilePart(label, 0) + "Tile");
        trackerTopShowing(tile);
        return countOf(tile, label);
    }

    public void clickTrackerTile(String label) {
        By tile = Locators.id("maintenanceAnalysis_" + tilePart(label, 0) + "Tile");
        trackerTopShowing(tile);
        tileSettled(tile);
        for (int attempt = 1; attempt <= 3; attempt++) {
            if (attempt > 1) tileSettled(tile);
            try {
                tapRequired(tile, "the \"" + label + "\" tracker tile");
            } catch (org.openqa.selenium.StaleElementReferenceException reloaded) {
                tapRequired(tile, "the \"" + label + "\" tracker tile");
            }
            boolean tookTheTap = elementUtils.waitUntilTrue("\"" + label + "\" tile tap", 3,
                    () -> elementUtils.isPresent(LIST_BACK) || !elementUtils.isPresent(tile));
            if (tookTheTap && elementUtils.waitForPresence(LIST_BACK, 10)) return;
            if (tookTheTap) break;
            System.out.println("[BdmCreatePage] The \"" + label + "\" tile did not take the tap (tap " + attempt + ")");
        }
        throw new IllegalStateException("The \"" + label + "\" tile did not open its list. On screen: " + visibleMessages());
    }

    public void clickTrackerAdd() {
        tapRequired(TRACKER_ADD, "the Maintenance Tracker \"+\" button");
    }

    public boolean isTrackerAddVisible() { return elementUtils.waitForPresence(TRACKER_ADD, 5); }

    // ── Active Machines route ────────────────────────────────────────────────────────────────────────────────────

    public void scrollToMachineTracker() {
        for (int drag = 0; drag < 12 && !elementUtils.isPresent(MACHINE_TRACKER_LAST_CARD); drag++) dragPageUpInGutter();
        if (!elementUtils.isPresent(MACHINE_TRACKER_UPCOMING) || !elementUtils.isPresent(MACHINE_TRACKER_LAST_CARD)) {
            throw new org.openqa.selenium.NoSuchElementException("The machine view's Maintenance Tracker is not fully on screen after 12 drags (Upcoming to Rescheduled cards). On screen: " + visibleMessages());
        }
    }

    private void dragPageUpInGutter() { dragInGutter(0.70, 0.45); }

    protected void dragInGutter(double fromRatio, double toRatio) {
        int height = screenSize().getHeight();
        pointerDrag(12, (int) (height * fromRatio), (int) (height * toRatio));
    }

    protected boolean formReveal(By by, int maxDrags) {
        closeFormKeyboard("searching the BDM form");
        if (elementUtils.isPresent(by)) return true;
        for (double[] way : DRAG_WAYS) {
            String before = position(snapshot());
            for (int i = 0; i < maxDrags; i++) {
                dragInGutter(way[0], way[1]);
                if (elementUtils.isPresent(by)) return true;
                String now = positionAfterDrag(before);
                if (elementUtils.isPresent(by)) return true;
                if (now.equals(before)) break;
                before = now;
            }
        }
        return false;
    }

    /** The screen's position after a W3C drag; an unchanged look is read again for up to 1 s - the tree can lag. */
    private String positionAfterDrag(String before) { return positionAfterDrag(before, 1); }

    /** At the bottom of a list the next batch of cards loads after the drag stops: a longer look before calling it the end. */
    private String positionAfterDrag(String before, int seconds) {
        String[] now = {position(snapshot())};
        if (now[0].equals(before)) {
            elementUtils.waitUntilTrue("screen moved", seconds, () -> !(now[0] = position(snapshot())).equals(before));
        }
        return now[0];
    }

    /** W3C steps for the BDM lists and views (BasePage's mobile: dragGesture costs ~3 s a call). */
    @Override
    protected void scrollDownStep() {
        org.openqa.selenium.Dimension size = screenSize();
        pointerDrag(size.getWidth() / 2, (int) (size.getHeight() * 0.78), (int) (size.getHeight() * 0.45));
    }

    @Override
    protected void scrollUpStep() {
        org.openqa.selenium.Dimension size = screenSize();
        pointerDrag(size.getWidth() / 2, (int) (size.getHeight() * 0.40), (int) (size.getHeight() * 0.73));
    }

    private static final double[][] DRAG_WAYS = {{0.75, 0.35}, {0.30, 0.70}};

    protected boolean revealLine(java.util.function.Predicate<String> wanted) {
        closeFormKeyboard("searching the view");
        List<Node> screen = snapshot();
        if (linesOf(screen).stream().anyMatch(wanted)) return true;
        for (double[] way : DRAG_WAYS) {
            for (int i = 0; i < 8; i++) {
                dragInGutter(way[0], way[1]);
                List<Node> now = snapshot();
                if (linesOf(now).stream().anyMatch(wanted)) return true;
                if (position(now).equals(position(screen))) {
                    String before = position(screen);
                    if (!positionAfterDrag(before).equals(before)) now = snapshot();
                    if (linesOf(now).stream().anyMatch(wanted)) return true;
                    if (position(now).equals(before)) break;
                }
                screen = now;
            }
        }
        return false;
    }

    private static String position(List<Node> screen) {
        StringBuilder at = new StringBuilder();
        for (Node n : screen) at.append(n.id()).append(n.value().hashCode()).append('@').append(n.top()).append('|');
        return at.toString();
    }

    private void formToTop() {
        By top = Locators.id(FORM + "scheduleModeRadio");
        for (int i = 0; i < 12 && !elementUtils.isPresent(top); i++) dragInGutter(0.30, 0.75);
    }

    public String machineTrackerDescription() { return headerLine(TRACKER_HEADER); }

    public int machineTrackerCardCount(String label) {
        return countOf(Locators.id("m2MaintenanceWidget_" + tilePart(label, 1) + "Card"), label);
    }

    public void clickMachineTrackerAdd() {
        tapRequired(MACHINE_TRACKER_ADD, "the machine's Maintenance Tracker \"+\" button");
    }

    // ═══════════════════════════════════════════════════════
    //  SELECT REQUEST FORM
    // ═══════════════════════════════════════════════════════

    public boolean isRequestSheetDisplayed() { return elementUtils.waitForPresence(REQUEST_SHEET, 10); }

    public boolean isRequestSheetClosed() {
        return elementUtils.waitUntilTrue("Select Request Form closed", 8, () -> !elementUtils.isPresent(REQUEST_SHEET));
    }

    public String requestOptionDescription(String title) {
        return headerLine(Locators.descriptionStartingWith(title + "\n"));
    }

    public void chooseRequestForm(String title) {
        tapRequired(Locators.descriptionStartingWith(title + "\n"), "the \"" + title + "\" request form");
        mode = "schedule";
    }

    public void closeRequestSheet() { tapRequired(REQUEST_SHEET_CLOSE, "the Select Request Form X"); }

    // ═══════════════════════════════════════════════════════
    //  BDM REQUEST FORM — fields
    // ═══════════════════════════════════════════════════════

    public boolean isBdmFormDisplayed() {
        return elementUtils.waitForPresence(FORM_TITLE, 15)
                && elementUtils.waitForPresence(Locators.idMatching(FORM + mode + "(MachineDropdown|MachineNameField)"), 10);
    }

    public boolean machineDropdownOffers(String name) {
        By dropdown = Locators.id(FORM + mode + "MachineDropdown");
        for (int tap = 1; tap <= 2 && !elementUtils.isPresent(Locators.SCRIM_DISMISS); tap++) {
            WebElement field = reveal(dropdown, "Machine Name *");
            elementUtils.waitForSettledRect(field, 3);
            tapElementRealistic(field);
            elementUtils.waitForPresence(Locators.SCRIM_DISMISS, 5);
        }
        if (!elementUtils.isPresent(Locators.SCRIM_DISMISS)) {
            throw new IllegalStateException("The Machine Name list did not open after 2 taps. On screen: " + visibleMessages());
        }
        // the whole list, read by dragging inside it (it draws ~6 machines at a time - see selectMachine)
        List<String> all = popupListOptions();
        if (all.isEmpty()) {
            throw new IllegalStateException("The Machine Name list opened but showed no option, so it proves nothing about \""
                    + name + "\". On screen: " + visibleMessages());
        }
        boolean offered = all.contains(name);
        tapAtRealistic(screenSize().getWidth() / 2, utilities.DeviceMetrics.statusBarHeight(driver) + 60);
        if (!elementUtils.waitUntilTrue("machine list closed", 5, () -> !elementUtils.isPresent(Locators.SCRIM_DISMISS))) {
            throw new IllegalStateException("The Machine Name list stayed open after a tap above it. On screen: " + visibleMessages());
        }
        return offered;
    }

    public String machineNameFieldText() {
        WebElement field = elementUtils.waitForFirst(Locators.id(FORM + mode + "MachineNameField"), 5);
        return field == null ? "" : String.valueOf(field.getText()).trim();
    }

    public boolean isBreadcrumbShown(String first, String second) {
        return elementUtils.isPresent(Locators.description(first)) && elementUtils.isPresent(Locators.description(second));
    }

    public boolean isModeSelected(String modeLabel) {
        WebElement radio = elementUtils.waitForFirst(Locators.id(FORM + modeLabel.toLowerCase() + "ModeRadio"), 10);
        return radio != null && "true".equals(radio.getAttribute("checked"));
    }

    public void selectMode(String modeLabel) {
        formToTop();
        tapRequired(Locators.id(FORM + modeLabel.toLowerCase() + "ModeRadio"), "the \"" + modeLabel + "\" mode");
        mode = modeLabel.toLowerCase();
        elementUtils.waitForPresence(Locators.id(FORM + mode + "MachineDropdown"), 10);
    }

    private By fieldByLabel(String label) {
        String id = switch (label) {
            case "Reporting Date&Time *" -> mode + "ReportingDateField";
            case "Schedule Date&Time *" -> "scheduleDateField";
            case "Duration *" -> "durationField";
            case "Maintenance Stop Date & Time *" -> "stopDateField";
            case "Start Date&Time *" -> "servicedStartDateField";
            case "End Date&Time *" -> "servicedEndDateField";
            case "Cause *" -> mode + "CauseField";
            case "Instructions" -> mode + "InstructionsField";
            case "Remarks" -> "servicedRemarksField";
            case "Corrective Measure" -> "servicedCorrectiveMeasureField";
            default -> throw new IllegalArgumentException("Test setup problem, not an app defect: no BDM field labelled \"" + label + "\"");
        };
        return Locators.id(FORM + id);
    }

    private WebElement reveal(By by, String what) {
        if (!formReveal(by, 12)) {
            throw new org.openqa.selenium.NoSuchElementException(what + " is not on the BDM Request Form. On screen: " + visibleMessages());
        }
        return elementUtils.waitForFirst(by, 5);
    }

    public boolean isFieldVisible(String label) {
        WebElement field = reveal(fieldByLabel(label), "\"" + label + "\"");
        return field != null && String.valueOf(field.getAttribute("hint")).startsWith(label);
    }

    public boolean isMachineDropdownVisible() {
        WebElement d = reveal(Locators.id(FORM + mode + "MachineDropdown"), "Machine Name *");
        return d != null && String.valueOf(d.getAttribute("content-desc")).startsWith("Machine Name *");
    }

    public String fieldError(String label) {
        WebElement field = reveal(fieldByLabel(label), "\"" + label + "\"");
        String hint = String.valueOf(field.getAttribute("hint"));
        return hint.startsWith(label + ", ") ? hint.substring(label.length() + 2).trim() : "";
    }

    public String machineDropdownText() {
        WebElement d = reveal(Locators.id(FORM + mode + "MachineDropdown"), "Machine Name *");
        return String.valueOf(d.getAttribute("content-desc")).replace('\n', ' ').trim();
    }

    public boolean isFormTextShown(String text) {
        return formReveal(Locators.descriptionContaining(text), 12);
    }

    public boolean isSectionWithAddShown(String section) {
        String id = switch (section) {
            case "Assign Members" -> "AddMemberBtn";
            case "Activity Groups" -> "AddActivityGroupBtn";
            case "Additional Activities" -> "AddAdditionalActivityBtn";
            case "Custom Activities" -> "AddCustomActivityBtn";
            default -> throw new IllegalArgumentException("Test setup problem, not an app defect: no BDM section \"" + section + "\"");
        };
        return formReveal(Locators.description(section), 12) && formReveal(Locators.id(FORM + mode + id), 4);
    }

    public String imageCounter() {
        WebElement counter = reveal(IMAGE_COUNTER, "the image counter");
        return counter == null ? "" : String.valueOf(counter.getAttribute("content-desc")).trim();
    }

    public boolean isAddImageShown() {
        WebElement b = reveal(Locators.id(FORM + mode + "AddImageBtn"), "Add Image");
        return b != null && "Add Image".equals(b.getAttribute("content-desc"));
    }

    public boolean isSubmitVisible() {
        return reveal(Locators.id(FORM + mode + "SubmitBtn"), "Submit") != null;
    }

    public void clickSubmit() {
        tapElementRealistic(reveal(Locators.id(FORM + mode + "SubmitBtn"), "Submit"));
    }

    public void clickFormBack() {
        formToTop();
        for (int tap = 1; tap <= 3; tap++) {
            tapRequired(FORM_BACK, "the BDM form back arrow");
            if (elementUtils.waitUntilTrue("back arrow took", 3, () -> elementUtils.isPresent(CONFIRMATION) || !elementUtils.isPresent(FORM_TITLE))) return;
            System.out.println("[BdmCreatePage] The BDM form back arrow did not take (tap " + tap + ")");
        }
        throw new IllegalStateException("The BDM Request Form's back arrow did not respond to 3 taps. On screen: " + visibleMessages());
    }

    public boolean isMessageShown(String text, int seconds) {
        // build 1.0.25 draws a banner as one node, title over message ("Invalid\nEnd must be after Start"), so the
        // message is looked for inside a label, not as a whole one
        return elementUtils.waitUntilTrue("message \"" + text + "\"", seconds,
                () -> elementUtils.isPresent(Locators.descriptionContaining(text)) || elementUtils.isPresent(Locators.textContaining(text)));
    }

    private String lastBanner;

    public void rememberBanner(String text) { lastBanner = text; }

    public void tapBanner() {
        if (lastBanner == null) throw new IllegalStateException("Test setup problem, not an app defect: no banner was checked before tapping it");
        WebElement banner = elementUtils.firstOrNull(Locators.descriptionContaining(lastBanner));
        if (banner == null) throw new IllegalStateException("The \"" + lastBanner + "\" banner is not on screen to tap. On screen: " + visibleMessages());
        tapElementRealistic(banner);
    }

    public boolean isBannerDismissed() {
        return lastBanner != null && elementUtils.waitUntilTrue("banner dismissed", 5,
                () -> !elementUtils.isPresent(Locators.descriptionContaining(lastBanner)));
    }

    // ── Typing ───────────────────────────────────────────────────────────────────────────────────────────────────

    public void typeInField(String label, String value) {
        reveal(fieldByLabel(label), "\"" + label + "\"");
        typeInto(fieldByLabel(label), "\"" + label + "\"", value);
        closeFormKeyboard("anything else on the BDM form after typing " + label);
    }

    protected void closeFormKeyboard(String about) {
        if (!keyboardUtils.isKeyboardVisible()) return;
        driver.executeScript("mobile: pressKey", Map.of("keycode", 111));
        if (keyboardUtils.waitForKeyboardGone(2)) return;
        keyboardUtils.requireKeyboardClosed(about);
    }

    @Override
    protected void closeKeyboardBeforeReadBack(String about) { closeFormKeyboard(about); }

    @Override
    protected boolean revealAfterTyping(By locator) { return formReveal(locator, 12); }

    public String fieldText(String label) {
        WebElement field = reveal(fieldByLabel(label), "\"" + label + "\"");
        return String.valueOf(field.getAttribute("text")).trim();
    }

    // ── Machine dropdown ─────────────────────────────────────────────────────────────────────────────────────────

    public void selectMachine(String name) {
        By dropdown = Locators.id(FORM + mode + "MachineDropdown");
        WebElement field = reveal(dropdown, "Machine Name *");
        elementUtils.waitForSettledRect(field, 3);
        tapElementRealistic(field);
        By option = Locators.classWithDescription("android.widget.Button", name);
        WebElement choice = elementUtils.waitForFirst(option, 5);
        if (choice == null && elementUtils.isPresent(dropdown)) {
            tapElementRealistic(reveal(dropdown, "Machine Name *"));
            choice = elementUtils.waitForFirst(option, 10);
        }
        if (choice != null) {
            tapElementRealistic(choice);
        } else if (elementUtils.isPresent(Locators.SCRIM_DISMISS)) {
            // the list scrolls inside itself and draws ~6 machines in name order: "Quick QA APMS Production Machine" is
            // below them (emulator, 27 Nov - the old "Automation testing ..." machine was always first). Dragged
            // inside the list, down then up, until the name is fully drawn; throws naming every machine offered.
            tapPopupListOption(name, "Machine Name");
        } else {
            throw new org.openqa.selenium.NoSuchElementException("The Machine Name dropdown offers no \"" + name + "\". On screen: " + visibleMessages());
        }
        elementUtils.waitUntilTrue("machine chosen", 8, () -> machineDropdownText().contains(name));
    }

    // ═══════════════════════════════════════════════════════
    //  DATE & TIME PICKERS
    // ═══════════════════════════════════════════════════════

    protected static By dayButton(LocalDate day) {
        String desc = day.getDayOfMonth() + ", " + day.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + ", "
                + day.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + day.getDayOfMonth() + ", " + day.getYear();
        return Locators.descriptionStartingWith(desc);
    }

    public void openCalendar(String label) {
        reveal(fieldByLabel(label), "\"" + label + "\"");
        if (!tapUntilOpens(fieldByLabel(label), DIALOG_OK, "the \"" + label + "\" calendar")) {
            throw new IllegalStateException("The \"" + label + "\" calendar did not open. On screen: " + visibleMessages());
        }
    }

    /** Shows the day's month (one "Next month" at most) and reads whether the day can be picked. */
    public boolean isDayEnabled(LocalDate day) {
        if (!elementUtils.waitForPresence(dayButton(day), 1) && elementUtils.isPresent(NEXT_MONTH) && day.isAfter(LocalDate.now())) {
            tapRequired(NEXT_MONTH, "Next month");
        }
        WebElement d = elementUtils.waitForFirst(dayButton(day), 5);
        return d != null && "true".equals(d.getAttribute("enabled"));
    }

    public void cancelCalendar() {
        tapRequired(DIALOG_CANCEL, "the calendar's Cancel");
        elementUtils.waitUntilTrue("calendar closed", 6, () -> !elementUtils.isPresent(DIALOG_OK));
    }

    public void setDateTime(String label, LocalDate day) {
        openCalendar(label);
        if (!elementUtils.isPresent(dayButton(day)) && elementUtils.isPresent(NEXT_MONTH)) tapRequired(NEXT_MONTH, "Next month");
        tapRequired(dayButton(day), "day " + day + " in the \"" + label + "\" calendar");
        tapRequired(DIALOG_OK, "the calendar's OK");
        elementUtils.waitUntilTrue("clock opened", 6, () -> elementUtils.isPresent(CLOCK));
        tapRequired(DIALOG_OK, "the clock's OK");
        elementUtils.waitUntilTrue("clock closed", 6, () -> !elementUtils.isPresent(DIALOG_OK));
    }

    public boolean fieldShowsDay(String label, LocalDate day) {
        return fieldText(label).startsWith(day.format(FIELD_DATE));
    }

    // ═══════════════════════════════════════════════════════
    //  DURATION
    // ═══════════════════════════════════════════════════════

    public void openDurationPopup() {
        tapElementRealistic(reveal(fieldByLabel("Duration *"), "Duration *"));
        if (!elementUtils.waitForPresence(DURATION_APPLY, 5) && elementUtils.isPresent(fieldByLabel("Duration *"))) {
            tapElementRealistic(reveal(fieldByLabel("Duration *"), "Duration *"));
        }
        if (!elementUtils.waitForPresence(DURATION_APPLY, 10)) {
            throw new IllegalStateException("The Select Duration popup did not open. On screen: " + visibleMessages());
        }
    }

    public List<String> durationDrumReadings() {
        List<String> readings = new ArrayList<>();
        for (WebElement drum : driver.findElements(DURATION_DRUMS)) readings.add(String.valueOf(drum.getAttribute("content-desc")));
        return readings;
    }

    private int drumValue(int index) {
        String reading = String.valueOf(driver.findElements(DURATION_DRUMS).get(index).getAttribute("content-desc"));
        Matcher m = Pattern.compile("^(\\d+)").matcher(reading);
        if (!m.find()) throw new IllegalStateException("Duration drum " + index + " reads \"" + reading + "\". On screen: " + visibleMessages());
        return Integer.parseInt(m.group(1));
    }

    /**
     * One slow drag through the drum's CENTRE moves it exactly steps x 70 px (ProbeBdmDurationDrums, 2026-11-07: 70 px =
     * 1 day, 140 px = 2), up to 4 steps inside the 315 px drum; the old drag from the drum's edge missed and retried
     * (62 s for "2 day 2 hour 2 min"). Reads the value only once the drum has stopped.
     */
    private void setDrum(int index, int target) {
        boolean flingOvershot = false;
        int lastGap = Integer.MAX_VALUE;
        for (int attempt = 0; attempt < 120; attempt++) {
            int now = settledDrumValue(index);
            if (now == target) return;
            int gap = target - now;
            if (lastGap != Integer.MAX_VALUE && Integer.signum(gap) != Integer.signum(lastGap) && Math.abs(lastGap) > 4) flingOvershot = true;
            lastGap = gap;
            WebElement drum = driver.findElements(DURATION_DRUMS).get(index);
            Rectangle r = drum.getRect();
            int x = r.getX() + r.getWidth() / 2;
            int mid = r.getY() + r.getHeight() / 2;
            if (Math.abs(gap) > 4 && !flingOvershot) {
                // far away (999 days, 59 min): a fast flick (no rest before release) spins many steps and the drum stops
                // at its last value; mobile: flingGesture moved ~6 steps a call (rerun 6), a long W3C drag stalled at 963
                // of 999 (check run 7). A flick that overshoots hands over to the centre drags.
                int from = mid + Integer.signum(gap) * 140;
                flick(x, from, from - Integer.signum(gap) * 540);
            } else {
                // up to 4 steps in ONE W3C drag through the centre (exact; ~0.7 s, mobile: dragGesture ~3.4 s a call)
                int steps = Math.max(-4, Math.min(4, gap));
                int start = mid + steps * DRUM_STEP_PX / 2;
                pointerDrag(x, start, start - steps * DRUM_STEP_PX);
            }
        }
        throw new IllegalStateException("Duration drum " + index + " did not reach " + target + "; it reads " + drumValue(index) + ". On screen: " + visibleMessages());
    }

    /** Finger down, glide 300 ms, rest 60 ms (no fling), up - moves exactly the distance. */
    private void pointerDrag(int x, int fromY, int toY) {
        org.openqa.selenium.interactions.PointerInput finger =
                new org.openqa.selenium.interactions.PointerInput(org.openqa.selenium.interactions.PointerInput.Kind.TOUCH, "finger");
        org.openqa.selenium.interactions.Sequence drag = new org.openqa.selenium.interactions.Sequence(finger, 0);
        drag.addAction(finger.createPointerMove(java.time.Duration.ZERO, org.openqa.selenium.interactions.PointerInput.Origin.viewport(), x, fromY));
        drag.addAction(finger.createPointerDown(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
        drag.addAction(finger.createPointerMove(java.time.Duration.ofMillis(300), org.openqa.selenium.interactions.PointerInput.Origin.viewport(), x, toY));
        drag.addAction(new org.openqa.selenium.interactions.Pause(finger, java.time.Duration.ofMillis(60)));
        drag.addAction(finger.createPointerUp(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(drag));
    }

    /** Finger down, 540 px in 30 ms, released at speed - a fling the drum carries on with. */
    private void flick(int x, int fromY, int toY) {
        org.openqa.selenium.interactions.PointerInput finger =
                new org.openqa.selenium.interactions.PointerInput(org.openqa.selenium.interactions.PointerInput.Kind.TOUCH, "finger");
        org.openqa.selenium.interactions.Sequence fling = new org.openqa.selenium.interactions.Sequence(finger, 0);
        fling.addAction(finger.createPointerMove(java.time.Duration.ZERO, org.openqa.selenium.interactions.PointerInput.Origin.viewport(), x, fromY));
        fling.addAction(finger.createPointerDown(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
        fling.addAction(finger.createPointerMove(java.time.Duration.ofMillis(30), org.openqa.selenium.interactions.PointerInput.Origin.viewport(), x, toY));
        fling.addAction(finger.createPointerUp(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(fling));
    }

    private int settledDrumValue(int index) {
        int[] last = {drumValue(index)};
        long[] since = {System.currentTimeMillis()};
        elementUtils.waitUntilTrue("duration drum settled", 4, () -> {
            int now = drumValue(index);
            if (now != last[0]) {
                last[0] = now;
                since[0] = System.currentTimeMillis();
                return false;
            }
            return System.currentTimeMillis() - since[0] >= 600;
        });
        return last[0];
    }

    public void setDurationDrums(int days, int hours, int minutes) {
        setDrum(0, days);
        setDrum(1, hours);
        setDrum(2, minutes);
    }

    public void applyDuration() { tapRequired(DURATION_APPLY, "the Select Duration Apply"); }

    public boolean isDurationPopupClosed(int seconds) {
        return elementUtils.waitUntilTrue("duration popup closed", seconds, () -> !elementUtils.isPresent(DURATION_APPLY));
    }

    public void closeDurationPopup() {
        tapRequired(DURATION_CLOSE, "the Select Duration X");
        isDurationPopupClosed(6);
    }

    public void setDuration(int days, int hours, int minutes) {
        openDurationPopup();
        setDurationDrums(days, hours, minutes);
        applyDuration();
        if (!isDurationPopupClosed(6)) {
            throw new IllegalStateException("Apply did not close the Select Duration popup for " + days + "d " + hours
                    + "h " + minutes + "m. On screen: " + visibleMessages());
        }
    }

    // ═══════════════════════════════════════════════════════
    //  MEMBERS AND ACTIVITIES
    // ═══════════════════════════════════════════════════════

    private void openSheet(String buttonPart, String title) {
        tapElementRealistic(reveal(Locators.id(FORM + mode + buttonPart), "the \"" + title + "\" button"));
        if (!elementUtils.waitForPresence(Locators.description(title), 10)) {
            throw new IllegalStateException("The \"" + title + "\" sheet did not open. On screen: " + visibleMessages());
        }
    }

    public void openMembersSheet() { openSheet("AddMemberBtn", "Select Members"); }
    public void openActivityGroupsSheet() { openSheet("AddActivityGroupBtn", "Select Activity Group"); }
    public void openAdditionalActivitiesSheet() { openSheet("AddAdditionalActivityBtn", "Select Activity"); }

    public boolean isSheetDisplayed(String title) {
        return elementUtils.waitUntilTrue("\"" + title + "\" sheet", 10, () -> elementUtils.isPresent(Locators.description(title))
                || elementUtils.isPresent(Locators.descriptionStartingWith(title + "\n")));
    }

    private void pickInSheet(String name) {
        tickInSheet(name);
        submitSheet();
    }

    /**
     * Brings an item of the open sheet into view: on the first screen, else through the sheet's own search by its exact
     * name. Scrolling is the last resort: the lists hold hundreds of entries, and a drag down at the top closes the sheet.
     */
    private boolean bringIntoSheetView(By item, String name) {
        if (elementUtils.waitForPresence(item, 3)) return true;
        if (elementUtils.isPresent(SHEET_SEARCH)) {
            searchSheet(name);
            return elementUtils.waitForPresence(item, 5);
        }
        return scrollEitherWayUntilRendered(item, 15);
    }

    public void tickInSheet(String name) {
        By item = Locators.classWithDescription("android.widget.CheckBox", name);
        elementUtils.waitForPresence(CHECKBOX, 10);
        // Scrolled to, not searched for: an item ticked in a searched sheet did not reach the form (rerun 5b, 2026-11-07).
        if (!scrollEitherWayUntilRendered(item, 15)) {
            throw new org.openqa.selenium.NoSuchElementException("The sheet lists no \"" + name + "\". On screen: " + visibleMessages());
        }
        WebElement box = elementUtils.waitForFirst(item, 5);
        elementUtils.waitForSettledRect(box, 3);
        if (!"true".equals(box.getAttribute("checked"))) tapElementRealistic(box);
        if (!elementUtils.waitUntilTrue("\"" + name + "\" ticked", 5,
                () -> "true".equals(elementUtils.waitForFirst(item, 2).getAttribute("checked")))) {
            throw new IllegalStateException("\"" + name + "\" in the sheet is still not ticked. On screen: " + visibleMessages());
        }
    }

    public void submitSheet() {
        tapRequired(SHEET_SUBMIT, "the sheet's Submit");
        elementUtils.waitUntilTrue("sheet closed", 8, () -> !elementUtils.isPresent(SHEET_SUBMIT));
        closeKeyboardRisingAfterOverlay("the BDM form after the sheet closed");
    }

    /** A closed sheet or dialog hands the focus back to the last text field, and the keyboard rises a moment later. */
    private void closeKeyboardRisingAfterOverlay(String about) {
        if (!driver.findElements(FOCUSED_FIELD).isEmpty()) {
            elementUtils.waitUntilTrue("KEYBOARD rising after the overlay", 2, keyboardUtils::isKeyboardVisible);
        }
        closeFormKeyboard(about);
    }

    public void tapSelectAllInSheet() {
        tapRequired(SHEET_SELECT_ALL, "the sheet's Select All");
    }

    public void searchSheet(String text) {
        typeInto(SHEET_SEARCH, "the sheet's search", text);
        keyboardUtils.requireKeyboardClosed("reading the searched sheet");
    }

    public boolean doesSheetList(String name) {
        By item = Locators.classWithDescription("android.widget.CheckBox", name);
        return elementUtils.waitForPresence(item, 3) || scrollEitherWayUntilRendered(item, 15);
    }

    public boolean doesSheetFind(String name) {
        return bringIntoSheetView(Locators.classWithDescription("android.widget.CheckBox", name), name);
    }

    public boolean doesSheetListNow(String name) {
        return elementUtils.isPresent(Locators.classWithDescription("android.widget.CheckBox", name));
    }

    public void addMember(String name) { openMembersSheet(); pickInSheet(name); }
    public void addActivityGroup(String name) { openActivityGroupsSheet(); pickInSheet(name); }
    public void addAdditionalActivity(String name) { openAdditionalActivitiesSheet(); pickInSheet(name); }

    public void addCustomActivity(String text) {
        tapElementRealistic(reveal(Locators.id(FORM + mode + "AddCustomActivityBtn"), "Custom Activities +"));
        if (!elementUtils.waitForPresence(CUSTOM_ACTIVITY_FIELD, 10)) {
            throw new IllegalStateException("The Custom Activity dialog did not open. On screen: " + visibleMessages());
        }
        typeInto(CUSTOM_ACTIVITY_FIELD, "Custom Activity name", text);
        keyboardUtils.requireKeyboardClosed("the Custom Activity Submit");
        tapRequired(CUSTOM_ACTIVITY_SUBMIT, "the Custom Activity Submit");
        if (!elementUtils.waitUntilTrue("custom activity dialog closed", 8, () -> !elementUtils.isPresent(CUSTOM_ACTIVITY_FIELD))) {
            throw new IllegalStateException("The custom activity dialog is still open 8 s after its Submit. On screen: " + visibleMessages());
        }
        closeKeyboardRisingAfterOverlay("the BDM form after the custom activity dialog closed");
    }

    private static final List<String> VIEW_SECTIONS = List.of("Assign Members", "Activity Groups", "Additional Activities",
            "Custom Activities", "Service Team Info", "Post-Maintenance", "Start");

    /** Whether {@code item} is listed INSIDE the view's section, not anywhere ("Created By" also shows the user's name). */
    public boolean viewSectionLists(String section, String item) {
        if (!revealLine(line -> line.equals(section))) return false;
        boolean inSection = false;
        for (int look = 0; look < 3; look++) {
            for (String line : screenLines()) {
                if (line.equals(section)) { inSection = true; continue; }
                if (inSection && VIEW_SECTIONS.contains(line)) return false;
                if (inSection && line.equals(item)) return true;
            }
            if (!inSection) return false;
            dragInGutter(0.70, 0.50);
        }
        return false;
    }

    /** The names under "Assign Members" of the swept view - "Created By" also shows the logged-in user's name. */
    public List<String> viewMembers() {
        List<String> lines = new ArrayList<>();
        for (String line : bdmViewText().split(" \\| ")) lines.add(line.trim());
        int from = lines.indexOf("Assign Members");
        if (from < 0) return List.of();
        int to = lines.subList(from, lines.size()).indexOf("Activity Groups");
        return lines.subList(from + 1, to < 0 ? lines.size() : from + to);
    }

    public boolean isListedOnForm(String name) {
        return formReveal(Locators.descriptionContaining(name), 12);
    }

    public void clickSheetAdd() { tapRequired(SHEET_ADD, "the sheet's \"+\" button"); }

    public boolean isPopupDisplayed(String title) { return elementUtils.waitForPresence(Locators.description(title), 10); }

    public void closePopup() {
        tapRequired(POPUP_CLOSE, "the popup's X");
        elementUtils.waitUntilTrue("popup closed", 6, () -> !elementUtils.isPresent(POPUP_CLOSE));
    }

    public boolean isPopupFieldShown(String hint) {
        return elementUtils.isPresent(AppiumBy.xpath("//*[starts-with(@hint,'" + hint + "')]"));
    }

    public boolean isPopupLabelShown(String label) { return elementUtils.isPresent(Locators.description(label)); }

    public boolean isSwitchShown() { return elementUtils.isPresent(ACTIVITY_FUNCTION_SWITCH); }

    public void dismissSheet() {
        tapScrimToDismissOverlay();
        elementUtils.waitUntilTrue("sheet dismissed", 8, () -> elementUtils.isPresent(FORM_TITLE) && !elementUtils.isPresent(SHEET_SUBMIT));
    }

    // ── Images ───────────────────────────────────────────────────────────────────────────────────────────────────

    public void clickAddImage() {
        tapElementRealistic(reveal(Locators.id(FORM + mode + "AddImageBtn"), "Add Image"));
        if (!elementUtils.waitForPresence(IMAGE_GALLERY, 10)) {
            throw new IllegalStateException("Add Image did not offer its options. On screen: " + visibleMessages());
        }
    }

    public boolean isImageOptionShown(String label) { return elementUtils.isPresent(Locators.description(label)); }

    public void dismissImageOptions() {
        tapScrimToDismissOverlay();
        elementUtils.waitUntilTrue("image options closed", 6, () -> !elementUtils.isPresent(IMAGE_GALLERY));
    }

    /** Photos first..last in ONE picker session - the picker is multi-select ("Add (10)" at once). */
    public void addPhotosFromGallery(int first, int last) {
        clickAddImage();
        pickPhotosFromGallery(first, last, FORM_TITLE, "BDM Request Form");
    }

    /**
     * After any screen's "Add Image": "Choose from Gallery", photos first..last ticked in the photo picker, Add, the
     * app's image editor kept, and the screen waited for again (backOn). Shared with the Downtime stop authorization
     * popup, which uses the same image options.
     */
    public void pickPhotosFromGallery(int first, int last, By backOn, String screen) {
        pickPhotosFromGallery(first, last, backOn, screen, true);
    }

    /**
     * editorFollows false: the screen takes the photos without the app's image editor (the Downtime stop popup,
     * qa.76), so the 10 s wait for its Crop is not made (2026-11-22: two picks lost 20 s to it). Should an editor come
     * after all, it hides the screen and the wait for backOn fails.
     */
    public void pickPhotosFromGallery(int first, int last, By backOn, String screen, boolean editorFollows) {
        tapRequired(IMAGE_GALLERY, "the \"Choose from Gallery\" option");
        List<WebElement> photos = elementUtils.waitForAll(PICKER_PHOTO, 10);
        if (photos.size() < last) {
            throw new IllegalStateException("Test setup problem, not an app defect: the gallery shows " + photos.size() + " photo(s) and photos "
                    + first + " to " + last + " were asked for - push more images to /sdcard/Download. On screen: " + visibleMessages());
        }
        for (int position = first; position <= last; position++) clickInPicker(photos.get(position - 1));
        int count = last - first + 1;
        WebElement add = elementUtils.waitForFirst(PICKER_ADD, 5);
        String label = add == null ? "" : String.valueOf(add.getText()).trim();
        if (!label.equals("Add (" + count + ")")) {
            throw new IllegalStateException("After tapping photos " + first + " to " + last + " the picker's Add reads \"" + label + "\", not \"Add ("
                    + count + ")\". On screen: " + visibleMessages());
        }
        clickInPicker(add);
        // qa.61: several photos open "Edit Images (0 / N)" with one "Done (N)" (check run 7); a single photo opens the editor
        By multiDone = AppiumBy.xpath("//*[starts-with(@content-desc,'Done (" + count + ")') or starts-with(@text,'Done (" + count + ")')]");
        elementUtils.waitUntilTrue("image editor", 10, () -> elementUtils.isPresent(multiDone) || elementUtils.isPresent(EDITOR_CROP)
                || elementUtils.isPresent(backOn));
        if (elementUtils.isPresent(multiDone)) {
            for (int tap = 1; tap <= 2 && elementUtils.isPresent(multiDone); tap++) {
                WebElement done = elementUtils.firstOrNull(multiDone);
                if (done != null) tapElementRealistic(done);
                elementUtils.waitUntilTrue("Edit Images closed", 10, () -> !elementUtils.isPresent(multiDone));
            }
        } else if (editorFollows) {
            for (int edited = 0; edited < count && elementUtils.waitForPresence(EDITOR_CROP, 10); edited++) keepEditedPhoto(first + edited);
        }
        if (!elementUtils.waitForPresence(backOn, 10)) {
            throw new IllegalStateException("Adding photos " + first + " to " + last + " did not return to the " + screen + ". On screen: " + visibleMessages());
        }
    }

    public void addPhotoFromGallery(int position) {
        clickAddImage();
        pickGalleryPhoto(position, FORM_TITLE, "BDM Request Form");
    }

    private void clickInPicker(WebElement element) {
        driver.executeScript("mobile: clickGesture", Map.of("elementId", ((org.openqa.selenium.remote.RemoteWebElement) element).getId()));
    }

    protected void pickGalleryPhoto(int position, By backOn, String screen) {
        tapRequired(IMAGE_GALLERY, "the \"Choose from Gallery\" option");
        List<WebElement> photos = elementUtils.waitForAll(PICKER_PHOTO, 10);
        if (photos.size() < position) {
            throw new IllegalStateException("Test setup problem, not an app defect: the gallery shows " + photos.size() + " photo(s) and photo "
                    + position + " was asked for - push more images to /sdcard/Download. On screen: " + visibleMessages());
        }
        clickInPicker(photos.get(position - 1));
        elementUtils.waitUntilTrue("photo picked", 6, () -> elementUtils.isPresent(PICKER_ADD) || elementUtils.isPresent(PICKER_SELECT)
                || elementUtils.isPresent(EDITOR_CROP) || elementUtils.isPresent(backOn));
        if (elementUtils.isPresent(PICKER_SELECT)) {
            WebElement select = elementUtils.waitForFirst(PICKER_SELECT, 2);
            if (select != null && "Select".equals(select.getText())) clickInPicker(select);
            WebElement up = elementUtils.waitForFirst(PICKER_UP, 3);
            if (up == null) throw new IllegalStateException("The photo preview shows no back arrow. On screen: " + visibleMessages());
            clickInPicker(up);
            elementUtils.waitForPresence(PICKER_ADD, 6);
        }
        for (int tap = 1; tap <= 2; tap++) {
            WebElement add = elementUtils.waitForFirst(PICKER_ADD, 1);
            if (add == null) break;
            clickInPicker(add);
            if (elementUtils.waitUntilTrue("photo picker closed", 3, () -> !elementUtils.isPresent(PICKER_ADD))) break;
        }
        // The screen beneath shows for a moment before qa.61 pushes its image editor, so wait for the editor itself.
        // Build 1.0.25 opens "Edit Images (0 / 1)" with "Done (1)" for a single photo too (emulator, 27 Nov: never
        // tapped, the photo was never added - "(0/10 Uploaded)"), as several photos already did.
        By singleDone = AppiumBy.xpath("//*[starts-with(@content-desc,'Done (1)') or starts-with(@text,'Done (1)')]");
        elementUtils.waitUntilTrue("image editor", 10, () -> elementUtils.isPresent(singleDone) || elementUtils.isPresent(EDITOR_CROP));
        if (elementUtils.isPresent(singleDone)) {
            for (int tap = 1; tap <= 2 && elementUtils.isPresent(singleDone); tap++) {
                WebElement done = elementUtils.firstOrNull(singleDone);
                if (done != null) tapElementRealistic(done);
                elementUtils.waitUntilTrue("Edit Images closed", 10, () -> !elementUtils.isPresent(singleDone));
            }
        } else if (elementUtils.isPresent(EDITOR_CROP)) {
            keepEditedPhoto(position);
        }
        if (!elementUtils.waitForPresence(backOn, 10)) {
            throw new IllegalStateException("Choosing photo " + position + " in the gallery did not return to the " + screen + ". On screen: " + visibleMessages());
        }
    }

    /**
     * Leaves the image editor with its Done - the right-most button level with its Back arrow (it has no label). Tapped
     * again only when the editor is still open 10 s later: a second Done during a slow save would pop the form as well.
     */
    private void keepEditedPhoto(int position) {
        for (int tap = 1; tap <= 2 && elementUtils.isPresent(EDITOR_CROP); tap++) {
            WebElement done = editorDone();
            if (done == null) {
                throw new IllegalStateException("The image editor shows no button right of its Back arrow to keep photo " + position + ". On screen: " + visibleMessages());
            }
            clickInPicker(done);
            elementUtils.waitUntilTrue("image editor closed", 10, () -> !elementUtils.isPresent(EDITOR_CROP));
        }
    }

    private WebElement editorDone() {
        WebElement back = elementUtils.waitForFirst(EDITOR_BACK, 5);
        if (back == null) return null;
        Rectangle b = back.getRect();
        int row = b.getY() + b.getHeight() / 2;
        WebElement done = null;
        int right = -1;
        for (WebElement button : driver.findElements(BUTTONS)) {
            Rectangle r = button.getRect();
            if (Math.abs(r.getY() + r.getHeight() / 2 - row) > b.getHeight() / 2 || r.getX() <= b.getX()) continue;
            if (r.getX() + r.getWidth() > right) {
                right = r.getX() + r.getWidth();
                done = button;
            }
        }
        return done;
    }

    // ═══════════════════════════════════════════════════════
    //  CONFIRMATION ALERT
    // ═══════════════════════════════════════════════════════

    public boolean isConfirmationDisplayed() { return elementUtils.waitForPresence(CONFIRMATION, 8); }

    public String confirmationMessage() {
        WebElement m = elementUtils.waitForFirst(CONFIRMATION_MESSAGE, 5);
        return m == null ? "" : String.valueOf(m.getAttribute("content-desc")).trim();
    }

    public void confirmYesExit() {
        tapRequired(CONFIRM_YES_EXIT, "\"Yes, Exit\"");
        elementUtils.waitUntilTrue("form left", 10, () -> !elementUtils.isPresent(FORM_TITLE));
    }

    public void closeConfirmation() {
        tapRequired(CONFIRM_CLOSE, "the Confirmation Alert X");
        elementUtils.waitUntilTrue("confirmation closed", 6, () -> !elementUtils.isPresent(CONFIRMATION));
    }

    public boolean isFormStillDisplayed() { return elementUtils.waitForPresence(FORM_TITLE, 5); }

    // ═══════════════════════════════════════════════════════
    //  NOTED VALUES, SAVE, READ-BACK
    // ═══════════════════════════════════════════════════════

    public Map<String, String> noteFormValues() {
        Map<String, String> values = new LinkedHashMap<>();
        values.put("Machine Name", machineDropdownText().replace("Machine Name *", "").trim());
        List<String> labels = mode.equals("schedule")
                ? List.of("Reporting Date&Time *", "Schedule Date&Time *", "Duration *", "Maintenance Stop Date & Time *", "Cause *", "Instructions")
                : List.of("Reporting Date&Time *", "Start Date&Time *", "End Date&Time *", "Cause *", "Instructions", "Remarks", "Corrective Measure");
        for (String label : labels) values.put(label.replace(" *", ""), fieldText(label));
        return values;
    }

    public List<String> awaitSaveAndMessages() {
        List<String> seen = new ArrayList<>();
        elementUtils.waitUntilTrue("BDM saved", 20, () -> {
            seen.addAll(messagesOnScreen());
            return !elementUtils.isPresent(FORM_TITLE);
        });
        System.out.println("[BdmCreatePage] after Submit the app showed: " + new java.util.LinkedHashSet<>(seen));
        return seen;
    }

    public boolean isFormClosed() { return !elementUtils.isPresent(FORM_TITLE); }

    // ── Lists ────────────────────────────────────────────────────────────────────────────────────────────────────

    protected static String listPrefix(String list) {
        if (list.startsWith("Completed")) return "completedPage_";
        if (list.startsWith("Rescheduled")) return "rescheduledPage_";
        return list.startsWith("Cancelled") ? "cancelledPage_" : "upcomingPage_";
    }

    public boolean isListDisplayed(String title) {
        return elementUtils.waitForPresence(Locators.descriptionStartingWith(title + "\n"), 15);
    }

    public String listDescription(String title) { return headerLine(Locators.descriptionStartingWith(title + "\n")); }

    public String completedRange() {
        WebElement range = elementUtils.waitForFirst(SELECTED_RANGE, 5);
        return range == null ? "" : String.valueOf(range.getAttribute("content-desc")).replace('\n', ' ');
    }

    private By tab(String list, String tabTitle) {
        return Locators.id(listPrefix(list) + (tabTitle.startsWith("Breakdown") ? "bdmTab" : "pmTab"));
    }

    public int tabCount(String list, String tabTitle) {
        WebElement t = elementUtils.waitForFirst(tab(list, tabTitle), 10);
        if (t == null) return -1;
        String[] lines = String.valueOf(t.getAttribute("content-desc")).split("\n");
        if (lines.length < 3 || !lines[1].trim().equals(tabTitle)) return -1;
        try { return Integer.parseInt(lines[2].trim()); } catch (NumberFormatException notACount) { return -1; }
    }

    public int settledTabCount(String list, String tabTitle) {
        int[] last = {tabCount(list, tabTitle)};
        long[] since = {System.currentTimeMillis()};
        elementUtils.waitUntilTrue("\"" + tabTitle + "\" tab count settled", 8, () -> {
            int now = tabCount(list, tabTitle);
            if (now != last[0]) {
                last[0] = now;
                since[0] = System.currentTimeMillis();
            }
            return System.currentTimeMillis() - since[0] >= 1500;
        });
        return last[0];
    }

    public void openTab(String list, String tabTitle) {
        By t = tab(list, tabTitle);
        elementUtils.waitUntilTrue("list loaded", 10, () -> elementUtils.isPresent(BDM_CARD) || elementUtils.isPresent(NO_RESULTS));
        for (int attempt = 1; attempt <= 3 && !isTabSelected(list, tabTitle); attempt++) {
            tapRequired(t, "the \"" + tabTitle + "\" tab");
            if (elementUtils.waitUntilTrue("\"" + tabTitle + "\" tab selected", 3, () -> isTabSelected(list, tabTitle))) {
                waitForTabCards(tabTitle);
                return;
            }
        }
        if (!isTabSelected(list, tabTitle)) {
            throw new IllegalStateException("The \"" + tabTitle + "\" tab is still not selected after 3 taps. On screen: " + visibleMessages());
        }
    }

    public boolean isTabSelected(String list, String tabTitle) {
        WebElement t = elementUtils.firstOrNull(tab(list, tabTitle));
        return t != null && "true".equals(t.getAttribute("selected"));
    }

    public void clickListBack() {
        WebElement back = elementUtils.waitForFirst(LIST_BACK, 5);
        if (back == null) throw new IllegalStateException("The list's back arrow is not on screen. On screen: " + visibleMessages());
        By sameList = Locators.id(String.valueOf(back.getAttribute("resource-id")));
        for (int tap = 1; tap <= 3; tap++) {
            tapRequired(sameList, "the list's back arrow");
            if (elementUtils.waitUntilTrue("list left", 3, () -> !elementUtils.isPresent(sameList))) return;
            System.out.println("[BdmCreatePage] The list's back arrow did not take (tap " + tap + ") - tapping it again");
        }
        throw new IllegalStateException("The list's back arrow did not leave the list after 3 taps. On screen: " + visibleMessages());
    }

    public int countInList(String tile, String tabTitle) {
        clickTrackerTile(tile);
        String list = tile.equals("Completed") ? "Completed Maintenance" : tile;
        if (!isListDisplayed(list)) throw new IllegalStateException("The " + list + " list did not open. On screen: " + visibleMessages());
        int count = tabCount(tile, tabTitle);
        clickListBack();
        isTrackerDisplayed();
        return count;
    }

    public WebElement bdmCardWith(String text) {
        elementUtils.waitUntilTrue("BDM cards loaded", 10, this::isBdmCardShown);
        WebElement card = sweepForCard(text, true);
        return card != null ? card : sweepForCard(text, false);
    }

    private WebElement sweepForCard(String text, boolean down) {
        String before = "";
        for (int stop = 0; stop <= 15; stop++) {
            List<Node> screen = snapshot();
            if (screen.stream().anyMatch(n -> isCardText(n.desc()) && n.desc().contains(text))) {
                for (WebElement e : driver.findElements(Locators.descriptionContaining(text))) {
                    try {
                        if (isCardText(String.valueOf(e.getAttribute("content-desc")))) return e;
                    } catch (org.openqa.selenium.StaleElementReferenceException moving) { /* look again after the next stop */ }
                }
            }
            String now = position(screen);
            if (down && screen.stream().anyMatch(n -> n.desc().equals("End Of List"))) break;
            if (now.equals(before)) {
                if (positionAfterDrag(before, 3).equals(before)) break;
                continue;
            }
            before = now;
            if (down) scrollDownStep(); else scrollUpStep();
        }
        return null;
    }

    protected boolean isBdmCardShown() {
        return snapshot().stream().anyMatch(n -> isCardText(n.desc()) && List.of(n.desc().split("\n")).contains("BDM"));
    }

    public String bdmCardText(String cause) {
        WebElement card = bdmCardWith(cause);
        return card == null ? "" : String.valueOf(card.getAttribute("content-desc")).replace('\n', ' ');
    }

    public String stopNoticeUnder(String cause) {
        WebElement card = bdmCardWith(cause);
        if (card == null) return "";
        for (String line : String.valueOf(card.getAttribute("content-desc")).split("\n")) {
            if (line.trim().startsWith("Machine will stop on")) return line.trim();
        }
        return "";
    }

    public void openBdmCard(String cause) {
        WebElement card = bdmCardWith(cause);
        if (card == null) throw new org.openqa.selenium.NoSuchElementException("No BDM card with \"" + cause + "\". On screen: " + visibleMessages());
        tapElementRealistic(card);
        elementUtils.waitUntilTrue("BDM view opened", 15, () -> !elementUtils.isPresent(UPCOMING_BDM_TAB)
                && !elementUtils.isPresent(COMPLETED_BDM_TAB));
        if (!elementUtils.waitUntilTrue("BDM view loaded", 15, () -> elementUtils.isPresent(Locators.descriptionContaining(cause))
                || elementUtils.isPresent(Locators.textContaining(cause)))) {
            throw new IllegalStateException("The BDM view never showed the record's Cause \"" + cause + "\". On screen: " + visibleMessages());
        }
        viewText = null;
    }

    private String viewText;

    public String bdmViewText() {
        if (viewText == null) viewText = sweepViewText();
        return viewText;
    }

    private String sweepViewText() {
        StringBuilder all = new StringBuilder();
        String previous = "";
        for (int stop = 0; stop < 10; stop++) {
            String source = driver.getPageSource();
            Matcher m = Pattern.compile("(?:content-desc|text|hint)=\"([^\"]+)\"").matcher(source);
            while (m.find()) all.append(m.group(1).replace("&#10;", " ").replace("&amp;", "&")).append(" | ");
            if (source.equals(previous)) break;
            previous = source;
            scrollDownStep();
        }
        System.out.println("[BdmCreatePage] BDM view: " + all);
        return all.toString();
    }

    // ═══════════════════════════════════════════════════════
    //  FULL-COVERAGE ACTIONS (feature of 2026-11-03)
    // ═══════════════════════════════════════════════════════

    public boolean isConfirmationAbsent() { return !elementUtils.waitForPresence(CONFIRMATION, 2); }

    // ── The "+" popups opened from a sheet ───────────────────────────────────────────────────────────────────────

    public void typeInPopup(String hint, String value) {
        By field = AppiumBy.xpath("//android.widget.EditText[starts-with(@hint,'" + hint + "')]");
        typeInto(field, "the popup's \"" + hint + "\"", value);
        keyboardUtils.requireKeyboardClosed("the popup after typing " + hint);
    }

    public void addToPopupChecklist(String activity) {
        tapRequired(GROUP_POPUP_ADD_ACTIVITY, "the Activity Checklist \"+\"");
        By item = Locators.descriptionContaining(activity);
        if (!elementUtils.waitForPresence(ACTIVITIES_SHEET_SUBMIT, 10)) {
            throw new IllegalStateException("The Activity Checklist's Select Activities sheet did not open. On screen: " + visibleMessages());
        }
        if (!scrollEitherWayUntilRendered(item, 15)) {
            throw new org.openqa.selenium.NoSuchElementException("Select Activities lists no \"" + activity + "\". On screen: " + visibleMessages());
        }
        tapElementRealistic(elementUtils.waitForFirst(item, 5));
        tapRequired(ACTIVITIES_SHEET_SUBMIT, "Select Activities Submit");
        elementUtils.waitUntilTrue("Select Activities closed", 8, () -> !elementUtils.isPresent(ACTIVITIES_SHEET_SUBMIT));
    }

    public boolean doesPopupChecklistList(String activity) {
        return elementUtils.waitForPresence(Locators.descriptionContaining(activity), 5);
    }

    public void submitPopup() {
        WebElement submit = elementUtils.firstOrNull(NEW_GROUP_OR_ACTIVITY_SUBMIT);
        if (submit == null) throw new IllegalStateException("No popup Submit on screen. On screen: " + visibleMessages());
        tapElementRealistic(submit);
        elementUtils.waitUntilTrue("popup closed", 10, () -> !elementUtils.isPresent(POPUP_CLOSE));
    }

    // ── Rows on the form and their delete icons ──────────────────────────────────────────────────────────────────

    private static String removePart(String kind) {
        return switch (kind) {
            case "member" -> "RemoveMemberBtn_";
            case "activity group" -> "RemoveActivityGroupBtn_";
            case "additional activity" -> "RemoveActivityBtn_";
            case "custom activity" -> "RemoveCustomActivityBtn_";
            default -> throw new IllegalArgumentException("Test setup problem, not an app defect: no BDM row kind \"" + kind + "\"");
        };
    }

    /** Taps the row's delete icon until the row is gone (a registered tap removes the row, so no icon is found twice). */
    public void removeRow(String kind, String name) {
        By rowBy = Locators.descriptionContaining(name);
        for (int tap = 1; tap <= 2; tap++) {
            if (tap > 1 && !elementUtils.isPresent(rowBy)) return;
            WebElement row = reveal(rowBy, "the " + kind + " \"" + name + "\"");
            elementUtils.waitForSettledRect(row, 3);
            Rectangle r = row.getRect();
            int middle = r.getY() + r.getHeight() / 2;
            WebElement hit = null;
            for (WebElement icon : driver.findElements(Locators.idMatching(FORM + mode + removePart(kind) + ".+"))) {
                Rectangle i = icon.getRect();
                if (Math.abs(i.getY() + i.getHeight() / 2 - middle) < r.getHeight()) { hit = icon; break; }
            }
            if (hit == null) throw new org.openqa.selenium.NoSuchElementException("No delete icon on the " + kind + " \"" + name + "\" row. On screen: " + visibleMessages());
            tapElementRealistic(hit);
            if (elementUtils.waitUntilTrue(kind + " removed", 6, () -> !elementUtils.isPresent(rowBy))) return;
        }
        throw new IllegalStateException("The " + kind + " \"" + name + "\" is still listed after 2 taps on its delete icon. On screen: " + visibleMessages());
    }

    public boolean isNotListedOnForm(String name) {
        return !formReveal(Locators.descriptionContaining(name), 6);
    }

    public boolean hasNoRows(String kind) {
        return !formReveal(Locators.idMatching(FORM + mode + removePart(kind) + ".+"), 6);
    }

    // ── Images ───────────────────────────────────────────────────────────────────────────────────────────────────

    /**
     * qa.61: the thumbnail carries its own delete icon (<form><mode>Image_<n>_delete, top-right corner); a tap or long
     * press on the thumbnail itself opens a full-screen Preview (ProbeBdmImageRemove, 2026-11-07).
     */
    public void removeFirstImage() {
        By thumbnails = Locators.idMatching(FORM + mode + "Image_\\d+");
        WebElement delete = reveal(Locators.idMatching(FORM + mode + "Image_\\d+_delete"), "the added image's delete icon");
        elementUtils.waitForSettledRect(delete, 3);
        tapElementRealistic(delete);
        if (elementUtils.waitForPresence(IMAGE_DELETE_CONFIRM, 3)) tapRequired(IMAGE_DELETE_CONFIRM, "the image's Remove");
        if (!elementUtils.waitUntilTrue("image removed", 8, () -> !elementUtils.isPresent(thumbnails))) {
            throw new IllegalStateException("The added image is still on the BDM Request Form after its delete icon was tapped. On screen: " + visibleMessages());
        }
    }

    /**
     * At 10/10 qa.61 answers Add Image with the banner "Alert / You can only upload up to 10 images." (rerun 5b) instead
     * of its options. Returns what the app said; tapped again only when nothing at all answered the first tap.
     */
    public List<String> tryAddingAnotherPhoto() {
        By add = Locators.id(FORM + mode + "AddImageBtn");
        List<String> seen = new ArrayList<>();
        for (int tap = 1; tap <= 2; tap++) {
            WebElement button = reveal(add, "Add Image");
            elementUtils.waitForSettledRect(button, 3);
            tapElementRealistic(button);
            boolean answered = elementUtils.waitUntilTrue("Add Image answered", 5, () -> {
                for (String m : messagesOnScreen()) if (!seen.contains(m)) seen.add(m);
                return elementUtils.isPresent(IMAGE_GALLERY) || seen.stream().anyMatch(m -> m.contains("images"));
            });
            if (answered) break;
        }
        if (elementUtils.isPresent(IMAGE_GALLERY)) pickGalleryPhoto(11, FORM_TITLE, "BDM Request Form");
        return seen;
    }

    // ── Submit twice, one card ───────────────────────────────────────────────────────────────────────────────────

    /** A double tap fired while the button still moves (a reveal's drag, a popup re-centring) lands beside it. */
    @Override
    protected void doubleClickGestureElement(WebElement element) {
        if (element == null) throw new org.openqa.selenium.NoSuchElementException("The button to double-tap is not on screen. On screen: " + visibleMessages());
        elementUtils.waitForSettledRect(element, 3);
        super.doubleClickGestureElement(element);
    }

    public void doubleTapSubmit() {
        doubleClickGestureElement(reveal(Locators.id(FORM + mode + "SubmitBtn"), "Submit"));
    }

    public int countBdmCardsWith(String text) {
        if (!elementUtils.waitUntilTrue("list loaded", 10, () -> elementUtils.isPresent(BDM_CARD) || elementUtils.isPresent(NO_RESULTS))) {
            throw new IllegalStateException("The list showed neither cards nor \"No results found\" in 10 s, so no card could be counted. On screen: " + visibleMessages());
        }
        java.util.Set<String> cards = new java.util.HashSet<>();
        String before = "";
        for (int stop = 0; stop < 15; stop++) {
            List<Node> screen = snapshot();
            boolean end = false;
            for (Node n : screen) {
                if (isCardText(n.desc()) && n.desc().contains(text)) cards.add(n.desc().split("\n")[0].trim());
                end |= n.desc().equals("End Of List") || n.desc().equals("No results found");
            }
            String now = position(screen);
            if (end) break;
            if (now.equals(before)) {
                if (positionAfterDrag(before, 3).equals(before)) break;
                continue;
            }
            before = now;
            scrollDownStep();
        }
        return cards.size();
    }

    // ── Counters and long texts ──────────────────────────────────────────────────────────────────────────────────

    public String fieldCounter(String label) {
        String full = label.equals("Cause") ? "Cause *" : label;
        WebElement field = reveal(fieldByLabel(full), label);
        Matcher m = Pattern.compile("\\((\\d+/\\d+)\\)").matcher(String.valueOf(field.getAttribute("hint")));
        return m.find() ? "(" + m.group(1) + ")" : "";
    }

    // ── Times earlier than another field ─────────────────────────────────────────────────────────────────────────

    public void setTodayOneHourBefore(String label, String otherLabel) {
        String other = fieldText(otherLabel);       // "dd MMM yyyy HH:mm"
        java.time.LocalDateTime then = java.time.LocalDateTime.parse(other,
                DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.ENGLISH)).minusHours(1);
        openCalendar(label);
        tapRequired(dayButton(LocalDate.now()), "today in the \"" + label + "\" calendar");
        tapRequired(DIALOG_OK, "the calendar's OK");
        elementUtils.waitUntilTrue("clock opened", 6, () -> elementUtils.isPresent(CLOCK));
        tapRequired(CLOCK_TEXT_MODE, "the clock's text input");
        if (!elementUtils.waitForPresence(TEXT_FIELDS, 3) && elementUtils.isPresent(CLOCK_TEXT_MODE)) {
            tapRequired(CLOCK_TEXT_MODE, "the clock's text input (the first tap did not take)");
        }
        List<WebElement> boxes = elementUtils.waitForAll(TEXT_FIELDS, 6);
        if (boxes.size() < 2) throw new IllegalStateException("The clock's text input shows " + boxes.size() + " boxes. On screen: " + visibleMessages());
        int hour12 = then.getHour() % 12 == 0 ? 12 : then.getHour() % 12;
        clearAndType(boxes.get(0), String.valueOf(hour12));
        clearAndType(boxes.get(1), String.format("%02d", then.getMinute()));
        tapRequired(AppiumBy.accessibilityId(then.getHour() < 12 ? "AM" : "PM"), "AM/PM");
        if (!elementUtils.isPresent(DIALOG_OK)) keyboardUtils.requireKeyboardClosed("the clock's OK");
        tapRequired(DIALOG_OK, "the clock's OK");
        elementUtils.waitUntilTrue("clock closed", 6, () -> !elementUtils.isPresent(DIALOG_OK));
    }

    public boolean doesMachineDropdownShow(String message) {
        return machineDropdownText().contains(message) || isMessageShown(message, 3);
    }

    // ═══════════════════════════════════════════════════════
    //  A NEW SCHEDULE BDM (precondition of Cancel, Reschedule, Complete)
    // ═══════════════════════════════════════════════════════

    public void createScheduleBdm(String machine, String member, String activityGroup, String cause) {
        fillScheduleBdm(machine, member, activityGroup, cause);
        submitNewBdm();
    }

    public Map<String, String> createNotedScheduleBdm(String machine, String member, String activityGroup, String cause) {
        fillScheduleBdm(machine, member, activityGroup, cause);
        Map<String, String> values = noteFormValues();
        submitNewBdm();
        return values;
    }

    private void fillScheduleBdm(String machine, String member, String activityGroup, String cause) {
        clickTrackerAdd();
        chooseRequestForm("Breakdown (BDM)");
        if (!isBdmFormDisplayed()) throw new IllegalStateException("The BDM Request Form did not open. On screen: " + visibleMessages());
        selectMachine(machine);
        setDateTime("Reporting Date&Time *", LocalDate.now());
        setDateTime("Schedule Date&Time *", LocalDate.now().plusDays(1));
        setDuration(2, 2, 2);
        setDateTime("Maintenance Stop Date & Time *", LocalDate.now().plusDays(2));
        typeInField("Cause *", cause);
        addMember(member);
        if (!isListedOnForm(member)) throw new IllegalStateException("The member \"" + member + "\" was not added. On screen: " + visibleMessages());
        addActivityGroup(activityGroup);
        if (!isListedOnForm(activityGroup)) throw new IllegalStateException("The activity group \"" + activityGroup + "\" was not added. On screen: " + visibleMessages());
    }

    private void submitNewBdm() {
        clickSubmit();
        awaitSaveAndMessages();
        if (!isFormClosed()) throw new IllegalStateException("The BDM Request Form is still open 20 s after Submit. On screen: " + visibleMessages());
        if (!isTrackerDisplayed()) throw new IllegalStateException("The new BDM did not land on the Maintenance Tracker. On screen: " + visibleMessages());
    }

    public String findListedBdm(String tile, String machine, java.util.function.Predicate<List<String>> usable) {
        clickTrackerTile(tile);
        openTab(tile, "Breakdown (BDM)");
        List<String> card = firstCardWhere(lines -> {
            int at = lines.indexOf(machine);
            return at >= 0 && at + 1 < lines.size() && lines.get(at + 1).startsWith(BdmTestData.POOL_PREFIX) && usable.test(lines);
        });
        clickListBack();
        if (!isTrackerDisplayed()) throw new IllegalStateException("Back from the " + tile + " list did not reach the tracker. On screen: " + visibleMessages());
        return card == null ? null : card.get(card.indexOf(machine) + 1);
    }

    private List<String> firstCardWhere(java.util.function.Predicate<List<String>> test) {
        String before = "";
        for (int stop = 0; stop < 15; stop++) {
            List<Node> screen = snapshot();
            for (Node n : screen) {
                if (!isCardText(n.desc())) continue;
                List<String> lines = java.util.Arrays.stream(n.desc().split("\n")).map(String::trim).toList();
                if (test.test(lines)) return lines;
            }
            String now = position(screen);
            boolean end = screen.stream().anyMatch(n -> n.desc().equals("End Of List") || n.desc().equals("No results found"));
            if (end) return null;
            if (now.equals(before)) {
                if (positionAfterDrag(before, 3).equals(before)) return null;
                continue;
            }
            before = now;
            scrollDownStep();
        }
        return null;
    }

    // ═══════════════════════════════════════════════════════
    //  LIST CARDS
    // ═══════════════════════════════════════════════════════

    public List<String> cardLines(String cause) {
        WebElement card = bdmCardWith(cause);
        if (card == null) throw new org.openqa.selenium.NoSuchElementException("No BDM card with the Cause \"" + cause + "\". On screen: " + visibleMessages());
        List<String> lines = new ArrayList<>();
        for (String line : String.valueOf(card.getAttribute("content-desc")).split("\n")) lines.add(line.trim());
        return lines;
    }

    public String cardRequestNumber(String cause) { return cardLines(cause).get(0).replace("#", "").trim(); }

    public String cardDate(String cause) { return cardLines(cause).get(1); }

    public String cardStopDate(String cause) {
        for (String line : cardLines(cause)) {
            if (line.startsWith("Machine will stop on ")) return line.substring("Machine will stop on ".length()).replaceAll("\\.$", "");
        }
        return "";
    }

    public int cardRescheduleCount(String cause) { return rescheduleCountIn(cardLines(cause)); }

    private static final Pattern RESCHEDULE_COUNT = Pattern.compile("^\\((\\d+)/5\\)$");

    static int rescheduleCountIn(List<String> cardLines) {
        for (String line : cardLines) {
            if (line.trim().startsWith("Rescheduled limit reached")) return 5;
            Matcher m = RESCHEDULE_COUNT.matcher(line.trim());
            if (m.find()) return Integer.parseInt(m.group(1));
        }
        return 0;
    }

    public boolean cardListsMember(String cause, String member) {
        WebElement card = bdmCardWith(cause);
        if (card == null) return false;
        if (List.of(String.valueOf(card.getAttribute("content-desc")).split("\n")).contains(member)) return true;
        Rectangle box = card.getRect();
        for (WebElement chip : driver.findElements(Locators.description(member))) {
            Rectangle c = chip.getRect();
            int cy = c.getY() + c.getHeight() / 2;
            if (cy >= box.getY() && cy <= box.getY() + box.getHeight()) return true;
        }
        return false;
    }

    public void swipeCard(String cause, boolean rightToLeft) {
        WebElement card = bdmCardWith(cause);
        if (card == null) throw new org.openqa.selenium.NoSuchElementException("No BDM card with the Cause \"" + cause + "\" to swipe. On screen: " + visibleMessages());
        boolean clippedBelow = card.getRect().getY() + card.getRect().getHeight() > screenSize().getHeight() * 0.85;
        boolean clippedAbove = card.getRect().getHeight() < 300 && card.getRect().getY() < screenSize().getHeight() / 2;
        if (rightToLeft && (clippedBelow || clippedAbove)) {
            if (clippedBelow) scrollDownStep(); else scrollUpStep();
            card = bdmCardWith(cause);
            if (card == null) throw new org.openqa.selenium.NoSuchElementException("The card with \"" + cause + "\" left the screen. On screen: " + visibleMessages());
        }
        // a card found right after a fast W3C scroll may still be moving; a swipe on it misses (full run 5)
        elementUtils.waitForSettledRect(card, 3);
        dragAcross(card, rightToLeft);
        boolean offersActions = elementUtils.isPresent(UPCOMING_BDM_TAB);
        if (rightToLeft && offersActions) {
            final WebElement swiped = card;
            if (!elementUtils.waitUntilTrue("actions on that card", 3, () -> actionsShownOn(swiped))) {
                card = bdmCardWith(cause);
                if (card != null) {
                    elementUtils.waitForSettledRect(card, 3);
                    dragAcross(card, true);
                    final WebElement again = card;
                    elementUtils.waitUntilTrue("actions on that card", 3, () -> actionsShownOn(again));
                }
            }
        }
        if (!rightToLeft) elementUtils.waitUntilTrue("card actions hidden", 3, () -> !elementUtils.isPresent(CARD_ACTION));
    }

    /** Whether a revealed action button sits on THIS card's row (not a neighbour's). */
    private boolean actionsShownOn(WebElement card) {
        try {
            Rectangle box = card.getRect();
            for (WebElement a : driver.findElements(CARD_ACTION)) {
                Rectangle r = a.getRect();
                int cy = r.getY() + r.getHeight() / 2;
                if (cy >= box.getY() && cy <= box.getY() + box.getHeight()) return true;
            }
        } catch (org.openqa.selenium.StaleElementReferenceException moved) { /* read again */ }
        return false;
    }

    private void dragAcross(WebElement card, boolean rightToLeft) {
        Rectangle r = card.getRect();
        int y = r.getY() + Math.min(r.getHeight() / 2, 120);
        int right = Math.min(r.getX() + r.getWidth(), screenSize().getWidth()) - 12;
        int left = Math.max(r.getX(), 0) + 40;
        driver.executeScript("mobile: dragGesture", Map.of("startX", rightToLeft ? right : left, "startY", y,
                "endX", rightToLeft ? left : right, "endY", y, "speed", 1500));
    }

    private WebElement cardAction(String cause, String action) {
        WebElement card = bdmCardWith(cause);
        if (card == null) return null;
        Rectangle box = card.getRect();
        for (WebElement a : driver.findElements(Locators.idMatching(".*_" + action.toLowerCase() + "Btn_\\d+"))) {
            Rectangle r = a.getRect();
            int cy = r.getY() + r.getHeight() / 2;
            if (cy >= box.getY() && cy <= box.getY() + box.getHeight()) return a;
        }
        return null;
    }

    public boolean isCardActionShown(String cause, String action, int seconds) {
        return elementUtils.waitUntilTrue("\"" + action + "\" on the card", seconds, () -> cardAction(cause, action) != null);
    }

    public void openCardAction(String cause, String action) {
        tapCardAction(cause, action);
        if (action.equals("Cancel") && (!elementUtils.waitForPresence(CANCEL_POPUP, 8)
                || !elementUtils.waitForPresence(CANCEL_REASON, 12))) {
            throw new IllegalStateException("The Cancel Record popup did not open. On screen: " + visibleMessages());
        }
        if (action.equals("Reschedule") && (!elementUtils.waitForPresence(RESCHEDULE_POPUP, 8)
                || !elementUtils.waitForPresence(RESCHEDULE_DATE_FIELD, 12))) {
            throw new IllegalStateException("The BDM Reschedule popup did not open. On screen: " + visibleMessages());
        }
    }

    public void tapCardAction(String cause, String action) {
        WebElement a = cardAction(cause, action);
        if (a == null) throw new org.openqa.selenium.NoSuchElementException("The card with \"" + cause + "\" shows no \"" + action + "\" action. On screen: " + visibleMessages());
        tapElementRealistic(a);
    }

    public List<String> listedCards() {
        elementUtils.waitUntilTrue("list loaded", 10, () -> elementUtils.isPresent(BDM_CARD) || elementUtils.isPresent(NO_RESULTS)
                || elementUtils.isPresent(END_OF_LIST));
        Map<String, String> cards = new LinkedHashMap<>();
        int drags = 0;
        boolean complete = false;
        String before = "";
        for (int look = 0; look < 40 && drags < 25; look++) {
            List<Node> screen = snapshot();
            boolean end = false;
            for (Node n : screen) {
                if (isCardText(n.desc())) cards.putIfAbsent(n.desc().split("\n")[0].trim(), n.desc());
                end |= n.desc().equals("End Of List") || n.desc().equals("No results found");
            }
            String now = position(screen);
            if (end || cards.isEmpty()) { complete = true; break; }
            if (now.equals(before)) {
                if (positionAfterDrag(before, 3).equals(before)) { complete = true; break; }
                continue;   // the tree caught up with the drag: read that screen before dragging again (full run 4: 26 of 27)
            }
            before = now;
            scrollDownStep();
            drags++;
        }
        if (!complete) {
            throw new IllegalStateException("Test setup problem, not an app defect: the list did not end within 25 scroll steps, so the cards read ("
                    + cards.size() + ") are not all of them. On screen: " + visibleMessages());
        }
        for (int i = 0; i < drags; i++) scrollUpStep();
        return new ArrayList<>(cards.values());
    }

    public static List<String> cardsWithout(List<String> cards, String... anyOf) {
        return cards.stream().filter(card -> java.util.Arrays.stream(anyOf).noneMatch(card::contains)).toList();
    }

    public static List<String> cardsNotOfType(List<String> cards, String type) {
        return cards.stream().filter(card -> !List.of(card.split("\n")).contains(type)).toList();
    }

    public boolean isListEmpty() {
        return elementUtils.waitUntilTrue("no cards", 8, () -> elementUtils.isPresent(NO_RESULTS) && !elementUtils.isPresent(BDM_CARD));
    }

    public boolean isListTextShown(String text) { return elementUtils.waitForPresence(Locators.description(text), 8); }

    public String listRange() {
        WebElement range = elementUtils.waitForFirst(SELECTED_RANGE, 8);
        if (range == null) return "";
        String[] lines = String.valueOf(range.getAttribute("content-desc")).split("\n");
        return lines.length > 1 ? lines[1].trim() : "";
    }

    public boolean isListLabelShown(String label) {
        return elementUtils.waitForPresence(Locators.descriptionStartingWith(label + "\n"), 5) || elementUtils.isPresent(Locators.description(label));
    }

    public boolean isListFilterShown(String list) { return elementUtils.waitForPresence(Locators.id(listPrefix(list) + "filterBtn"), 5); }

    public String listSearchHint(String list) {
        WebElement field = elementUtils.waitForFirst(Locators.id(listPrefix(list) + "searchField"), 5);
        return field == null ? "" : String.valueOf(field.getAttribute("hint"));
    }

    public void searchList(String list, String text) {
        typeInto(Locators.id(listPrefix(list) + "searchField"), "the list's search", text);
        elementUtils.waitUntilTrue("search results", 8, () -> elementUtils.isPresent(NO_RESULTS)
                || elementUtils.isPresent(Locators.descriptionContaining(text)));
    }

    public void clearListSearch(String list) {
        WebElement field = elementUtils.waitForFirst(Locators.id(listPrefix(list) + "searchField"), 5);
        if (field == null) throw new org.openqa.selenium.NoSuchElementException("The " + list + " list has no search field. On screen: " + visibleMessages());
        tapElementRealistic(field);
        keyboardUtils.clearField(field);
        keyboardUtils.requireKeyboardClosed("the cleared list search");
        elementUtils.waitUntilTrue("cards back", 8, () -> elementUtils.isPresent(BDM_CARD));
    }

    public void waitForTabCards(String tabTitle) {
        String type = tabTitle.startsWith("Breakdown") ? "BDM" : "PM";
        elementUtils.waitUntilTrue("\"" + tabTitle + "\" cards", 10, () -> {
            List<Node> screen = snapshot();
            List<Node> cards = screen.stream().filter(n -> isCardText(n.desc())).toList();
            if (cards.isEmpty()) return screen.stream().anyMatch(n -> n.desc().equals("No results found") || n.desc().equals("End Of List"));
            return cards.stream().allMatch(c -> List.of(c.desc().split("\n")).contains(type));
        });
    }

    public void clickMachineTrackerCard(String label) {
        scrollToMachineTracker();
        tapRequired(Locators.id("m2MaintenanceWidget_" + tilePart(label, 1) + "Card"), "the machine's \"" + label + "\" card");
    }

    public void clickListBackIfShown() {
        if (elementUtils.isPresent(LIST_BACK)) clickListBack();
    }

    // ═══════════════════════════════════════════════════════
    //  FILTERS SHEET AND ITS DATE RANGE
    // ═══════════════════════════════════════════════════════

    public void openFilters(String list) {
        tapRequired(Locators.id(listPrefix(list) + "filterBtn"), "the list's filter button");
        if (!elementUtils.waitForPresence(FILTER_APPLY, 8)) throw new IllegalStateException("The Filters sheet did not open. On screen: " + visibleMessages());
    }

    public boolean isFiltersClosed() {
        return elementUtils.waitUntilTrue("Filters closed", 8, () -> !elementUtils.isPresent(FILTER_APPLY));
    }

    private WebElement filterCategory(String name) {
        for (WebElement c : elementUtils.waitForAll(FILTER_CATEGORY, 5)) {
            if (String.valueOf(c.getAttribute("content-desc")).split("\n")[0].trim().equals(name)) return c;
        }
        return null;
    }

    public String filterCategoryCount(String name) {
        WebElement c = filterCategory(name);
        if (c == null) return null;
        String[] lines = String.valueOf(c.getAttribute("content-desc")).split("\n");
        return lines.length > 1 ? lines[1].trim() : "";
    }

    public boolean isFilterCategoryOpen(String name) {
        WebElement c = filterCategory(name);
        return c != null && "true".equals(c.getAttribute("selected"));
    }

    public void openFilterCategory(String name) {
        WebElement c = filterCategory(name);
        if (c == null) throw new org.openqa.selenium.NoSuchElementException("The Filters sheet has no \"" + name + "\" category. On screen: " + visibleMessages());
        tapElementRealistic(c);
        elementUtils.waitUntilTrue("\"" + name + "\" open", 5, () -> isFilterCategoryOpen(name));
    }

    private WebElement filterOption(String name) {
        Pattern p = Pattern.compile("^" + Pattern.quote(name) + " \\((\\d+)\\)$");
        for (WebElement o : elementUtils.waitForAll(FILTER_OPTION, 5)) {
            if (p.matcher(String.valueOf(o.getAttribute("content-desc")).trim()).matches()) return o;
        }
        return null;
    }

    public int filterOptionCount(String name) {
        WebElement o = filterOption(name);
        if (o == null) return -1;
        Matcher m = Pattern.compile("\\((\\d+)\\)$").matcher(String.valueOf(o.getAttribute("content-desc")).trim());
        return m.find() ? Integer.parseInt(m.group(1)) : -1;
    }

    public void tickFilterOption(String name) {
        for (int tap = 1; tap <= 2; tap++) {
            WebElement o = filterOption(name);
            if (o == null) throw new org.openqa.selenium.NoSuchElementException("The Filters sheet lists no \"" + name + "\". On screen: " + visibleMessages());
            tapElementRealistic(o);
            if (elementUtils.waitUntilTrue("\"" + name + "\" ticked", 3, () -> isFilterOptionTicked(name))) return;
            System.out.println("[BdmCreatePage] \"" + name + "\" in the Filters sheet did not tick (tap " + tap + ")");
        }
        throw new IllegalStateException("\"" + name + "\" in the Filters sheet is still not ticked after 2 taps. On screen: " + visibleMessages());
    }

    public boolean isFilterOptionTicked(String name) {
        WebElement o = filterOption(name);
        return o != null && "true".equals(o.getAttribute("checked"));
    }

    /** Apply / Clear All both close the sheet on qa.61; a sheet still open 5 s later gets ONE more tap, then it fails. */
    public void clickFiltersButton(String label) {
        By button = label.equals("Apply") ? FILTER_APPLY : FILTER_CLEAR_ALL;
        tapRequired(button, "the Filters sheet's " + label);
        if (!elementUtils.waitUntilTrue("Filters closed", 5, () -> !elementUtils.isPresent(FILTER_APPLY))) {
            WebElement again = elementUtils.firstOrNull(button);
            if (again != null) tapElementRealistic(again);
            if (!elementUtils.waitUntilTrue("Filters closed", 5, () -> !elementUtils.isPresent(FILTER_APPLY))) {
                throw new IllegalStateException("The Filters sheet is still open after 2 taps on its " + label + ". On screen: " + visibleMessages());
            }
        }
        elementUtils.waitUntilTrue("list reloading", 2, () -> !elementUtils.isPresent(BDM_CARD) && !elementUtils.isPresent(NO_RESULTS));
        elementUtils.waitUntilTrue("list reloaded", 10, () -> elementUtils.isPresent(BDM_CARD) || elementUtils.isPresent(NO_RESULTS));
        // the reload can land after both waits above: on a fresh emulator the next read saw the UNFILTERED card (full
        // run 4) - so read only once the cards and tab counts have stayed the same for 1.5 s
        String[] last = {listSignature()};
        long[] since = {System.currentTimeMillis()};
        elementUtils.waitUntilTrue("filtered list settled", 8, () -> {
            String now = listSignature();
            if (!now.equals(last[0])) { last[0] = now; since[0] = System.currentTimeMillis(); return false; }
            return System.currentTimeMillis() - since[0] >= 1500;
        });
    }

    /** What the list shows now: its tab labels with their counts and the cards' first lines. */
    private String listSignature() {
        StringBuilder s = new StringBuilder();
        for (Node n : snapshot()) {
            if (n.desc().startsWith("Tab ") || n.desc().equals("No results found")) s.append(n.desc()).append('|');
            else if (isCardText(n.desc())) s.append(n.desc().split("\n")[0]).append('|');
        }
        return s.toString();
    }

    public boolean isFiltersButtonShown(String label) {
        return elementUtils.waitForPresence(label.equals("Apply") ? FILTER_APPLY : FILTER_CLEAR_ALL, 5);
    }

    public void tapOutsideFilters() {
        WebElement title = elementUtils.waitForFirst(FILTERS_TITLE, 5);
        if (title == null) throw new IllegalStateException("The Filters sheet is not open. On screen: " + visibleMessages());
        tapAtRealistic(screenSize().getWidth() / 2, Math.max(utilities.DeviceMetrics.statusBarHeight(driver) + 40, title.getRect().getY() - 150));
    }

    public boolean isFiltersTextShown(String text) {
        return elementUtils.waitUntilTrue("\"" + text + "\" in the Filters sheet", 5, () -> elementUtils.isPresent(Locators.description(text))
                || elementUtils.isPresent(Locators.descriptionStartingWith(text + "\n")));
    }

    public String sheetRange() {
        WebElement tile = elementUtils.waitForFirst(FILTER_RANGE_TILE, 5);
        if (tile == null) return "";
        List<String> lines = new ArrayList<>(List.of(String.valueOf(tile.getAttribute("content-desc")).split("\n")));
        if (!lines.isEmpty() && lines.get(0).trim().equals("Selected Range")) lines.remove(0);
        return String.join(" ", lines).replaceAll("\\s+", " ").trim();
    }

    public boolean isRangeButtonShown() { return elementUtils.waitForPresence(FILTER_RANGE_BTN, 5); }

    public void openRangePicker() {
        tapRequired(FILTER_RANGE_BTN, "the Filters sheet's date range");
        if (!elementUtils.waitForPresence(RANGE_TITLE, 6)) throw new IllegalStateException("The Select Date Range picker did not open. On screen: " + visibleMessages());
    }

    public boolean isRangePickerShown() { return elementUtils.waitForPresence(RANGE_TITLE, 6); }

    public boolean isRangePickerClosed() { return elementUtils.waitUntilTrue("range picker closed", 6, () -> !elementUtils.isPresent(RANGE_TITLE)); }

    private WebElement rangeChip(String label) {
        for (WebElement b : driver.findElements(Locators.classWithDescription("android.widget.Button", label))) return b;
        return null;
    }

    public boolean isRangeOffered(String label) { return rangeChip(label) != null; }

    public boolean isRangeSelected(String label) {
        WebElement b = rangeChip(label);
        return b != null && "true".equals(b.getAttribute("selected"));
    }

    public void pickRange(String label) {
        WebElement b = rangeChip(label);
        if (b == null) throw new org.openqa.selenium.NoSuchElementException("The date range picker offers no \"" + label + "\". On screen: " + visibleMessages());
        tapElementRealistic(b);
        elementUtils.waitUntilTrue("\"" + label + "\" selected", 5, () -> isRangeSelected(label));
    }

    public void applyRange() {
        tapRequired(RANGE_APPLY, "the date range's Apply");
        isRangePickerClosed();
    }

    public void cancelRange() {
        tapRequired(RANGE_CANCEL, "the date range's Cancel");
        isRangePickerClosed();
    }

    // ═══════════════════════════════════════════════════════
    //  VIEWS (View Form, Start screen, Cancelled, Rescheduled and Completed views)
    // ═══════════════════════════════════════════════════════

    public boolean isViewDisplayed(String title) {
        return elementUtils.waitUntilTrue("\"" + title + "\" view", 15, () -> elementUtils.isPresent(Locators.description(title))
                && elementUtils.isPresent(VIEW_BACK));
    }

    public void clickViewBack() { tapRequired(VIEW_BACK, "the view's back arrow"); }

    protected List<Node> snapshot() {
        List<Node> nodes = new ArrayList<>(ScreenSnapshot.read(driver));
        nodes.removeIf(n -> !testBase.BaseClass.APP_PACKAGE.equals(n.pkg()));
        return nodes;
    }

    protected static List<String> linesOf(List<Node> nodes) {
        List<String> lines = new ArrayList<>();
        for (Node n : nodes) {
            for (String part : n.desc().split("\n")) if (!part.trim().isEmpty()) lines.add(part.trim());
            if (!n.text().trim().isEmpty()) lines.add(n.text().trim());
        }
        return lines;
    }

    public List<String> screenLines() { return linesOf(snapshot()); }

    public boolean viewShows(String text) {
        return revealLine(line -> line.equals(text.trim()));
    }

    public boolean viewShowsNow(String text) { return screenLines().contains(text.trim()); }

    public boolean viewLacks(String text) {
        if (!elementUtils.waitUntilTrue("\"" + text + "\" gone", 3, () -> !viewShowsNow(text))) return false;
        return !revealLine(line -> line.equals(text.trim()));
    }

    public boolean popupShows(String text) {
        return elementUtils.waitUntilTrue("\"" + text + "\" on the popup", 5, () -> viewShowsNow(text));
    }

    public boolean viewShowsMatching(String regex) {
        Pattern p = Pattern.compile(regex);
        return elementUtils.waitUntilTrue("/" + regex + "/ on screen", 5, () -> screenLines().stream().anyMatch(l -> p.matcher(l).matches()));
    }

    private static final List<String> VALUE_ABOVE = List.of("Created By", "Date & Time", "Submitted Date", "Last Service",
            "Machine Name", "Team Members", "Cause", "Schedule Date & Time", "Reported Date", "Start Date", "Due Date", "End Date",
            "Estimated", "Actual");
    private static final List<String> VALUE_BELOW = List.of("Submitted By");

    public String viewValue(String label) {
        List<Node> nodes = snapshot();
        for (Node n : nodes) {
            if (n.hint().equals(label) || n.hint().startsWith(label + ",")) return n.text().trim().isEmpty() ? n.desc().trim() : n.text().trim();
        }
        Node caption = null;
        for (Node n : nodes) if (n.desc().trim().equals(label)) { caption = n; break; }
        if (caption != null) {
            Node best = null;
            for (Node n : nodes) {
                if (n == caption || n.value().isEmpty() || n.box().getHeight() > 200) continue;
                if (VALUE_ABOVE.contains(label)) {
                    if (n.bottom() <= caption.top() + 4 && caption.top() - n.bottom() <= 60 && n.overlapsX(caption)
                            && (best == null || n.bottom() > best.bottom())) best = n;
                } else if (VALUE_BELOW.contains(label)) {
                    if (n.top() >= caption.bottom() - 4 && n.top() - caption.bottom() <= 60 && n.overlapsX(caption)
                            && (best == null || n.top() < best.top())) best = n;
                } else if (Math.abs(n.midY() - caption.midY()) <= 20 && n.left() >= caption.right() - 5
                        && (best == null || n.left() < best.left())) {
                    best = n;
                }
            }
            if (best != null) return best.value();
        }
        List<String> lines = linesOf(nodes);
        int at = lines.indexOf(label);
        if (at < 0) return "";
        if (VALUE_ABOVE.contains(label)) return at > 0 ? lines.get(at - 1) : "";
        return at + 1 < lines.size() ? lines.get(at + 1) : "";
    }

    public List<String> breadcrumb() {
        List<Node> nodes = snapshot();
        Node first = null;
        for (Node n : nodes) if (n.desc().equals("Maintenance") && n.top() > 200 && n.top() < 320) { first = n; break; }
        if (first == null) return List.of();
        final Node anchor = first;
        return nodes.stream().filter(n -> !n.desc().isEmpty() && !n.desc().contains("\n") && Math.abs(n.midY() - anchor.midY()) <= 10)
                .sorted(java.util.Comparator.comparingInt(Node::left)).map(n -> n.desc().trim()).toList();
    }

    public boolean isKeyboardShownWithin(int seconds) {
        return elementUtils.waitUntilTrue("keyboard", seconds, keyboardUtils::isKeyboardVisible);
    }

    public boolean isMessageContainingShown(String text, int seconds) {
        return elementUtils.waitUntilTrue("message with \"" + text + "\"", seconds,
                () -> elementUtils.isPresent(Locators.descriptionContaining(text)) || elementUtils.isPresent(Locators.textContaining(text)));
    }

    public boolean isBannerGone(int seconds) {
        return lastBanner != null && elementUtils.waitUntilTrue("banner gone", seconds, () -> !elementUtils.isPresent(Locators.descriptionContaining(lastBanner)));
    }

    // ═══════════════════════════════════════════════════════
    //  FIELDS ON WHICHEVER SCREEN IS OPEN
    // ═══════════════════════════════════════════════════════

    private static final Map<String, String> CANCEL_FIELDS = Map.of("Reason to cancel *", "formCancel_reasonField");
    private static final Map<String, String> RESCHEDULE_FIELDS = Map.of("Reschedule Date *", "reschedulePop_rescheduleDateField",
            "Maintenance Stop Date & Time *", "reschedulePop_stopDateField", "Remarks *", "reschedulePop_remarksField");
    private static final Map<String, String> START_FIELDS = Map.of("Start Date&Time *", "scheduleTasks_startDateField",
            "End Date&Time *", "scheduleTasks_endDateField", "Cause *", "scheduleTasks_causeField",
            "Instructions", "scheduleTasks_instructionsField", "Remarks", "scheduleTasks_remarksField",
            "Corrective Measure", "scheduleTasks_correctiveMeasureField");
    private static final Map<String, String> VIEW_FORM_FIELDS = Map.of("Scheduled Date & Time", "scheduleEdit_scheduledDateField",
            "Estimated Duration", "scheduleEdit_estimatedDurationField", "Cause *", "scheduleEdit_causeField",
            "Instructions", "scheduleEdit_instructionsField", "Maintenance Stop Date & Time *", "scheduleEdit_stopDateField");

    protected By fieldOnScreen(String label) {
        if (CANCEL_FIELDS.containsKey(label) && elementUtils.isPresent(CANCEL_POPUP)) return Locators.id(CANCEL_FIELDS.get(label));
        if (RESCHEDULE_FIELDS.containsKey(label) && elementUtils.isPresent(RESCHEDULE_POPUP)) return Locators.id(RESCHEDULE_FIELDS.get(label));
        if (START_FIELDS.containsKey(label) && elementUtils.isPresent(START_BACK)) return Locators.id(START_FIELDS.get(label));
        if (VIEW_FORM_FIELDS.containsKey(label) && elementUtils.isPresent(VIEW_FORM_BACK)) return Locators.id(VIEW_FORM_FIELDS.get(label));
        return null;
    }

    private boolean onFullScreen() { return elementUtils.isPresent(START_BACK) || elementUtils.isPresent(VIEW_FORM_BACK); }

    private WebElement fieldElement(String label, By by) {
        WebElement field = onFullScreen() ? (formReveal(by, 12) ? elementUtils.waitForFirst(by, 5) : null) : elementUtils.waitForFirst(by, 8);
        if (field == null) throw new org.openqa.selenium.NoSuchElementException("\"" + label + "\" is not on screen. On screen: " + visibleMessages());
        return field;
    }

    public String fieldTextOnScreen(String label) {
        By by = fieldOnScreen(label);
        if (by == null) return fieldText(label);
        WebElement field = fieldElement(label, by);
        String text = String.valueOf(field.getAttribute("text")).trim();
        if (!text.isEmpty() && !"null".equals(text)) return text;
        String desc = String.valueOf(field.getAttribute("content-desc")).trim();
        return desc.equals("null") ? "" : desc.replace(label, "").trim();
    }

    public String fieldErrorOnScreen(String label) {
        By by = fieldOnScreen(label);
        if (by == null) return fieldError(label);
        WebElement field = fieldElement(label, by);
        String hint = String.valueOf(field.getAttribute("hint"));
        if (hint.startsWith(label + ", ")) return hint.substring(label.length() + 2).trim();
        Rectangle f = field.getRect();
        for (Node n : snapshot()) {
            if (n.desc().isEmpty() || n.desc().contains("\n")) continue;
            boolean below = n.top() >= f.getY() + f.getHeight() - 4 && n.top() - (f.getY() + f.getHeight()) <= 45;
            boolean sameColumn = n.left() < f.getX() + f.getWidth() && f.getX() < n.right();
            if (below && sameColumn && n.box().getHeight() < 60) return n.desc().trim();
        }
        return "";
    }

    public boolean isFieldShownOnScreen(String label) {
        By by = fieldOnScreen(label);
        return by != null && (onFullScreen() ? formReveal(by, 12) : elementUtils.waitForPresence(by, 5));
    }

    // ═══════════════════════════════════════════════════════
    //  DATE AND TIME PICKERS (any field)
    // ═══════════════════════════════════════════════════════

    public void openPickerOf(String label) {
        By by = fieldOnScreen(label);
        if (by == null && elementUtils.isPresent(FORM_TITLE)) {
            by = fieldByLabel(label);
            reveal(by, "\"" + label + "\"");
        }
        if (by == null) throw new IllegalArgumentException("No date field \"" + label + "\" on screen. On screen: " + visibleMessages());
        WebElement field = fieldElement(label, by);
        tapElementRealistic(field);
        if (!elementUtils.waitForPresence(DIALOG_OK, 8)) {
            tapElementRealistic(fieldElement(label, by));
            if (!elementUtils.waitForPresence(DIALOG_OK, 10)) throw new IllegalStateException("The \"" + label + "\" calendar did not open. On screen: " + visibleMessages());
        }
    }

    public void pickDayInOpenCalendar(LocalDate day) {
        if (!isDayEnabled(day)) {
            throw new IllegalStateException("Test setup problem, not an app defect: the calendar does not offer " + BdmTestData.fieldDate(day)
                    + ", so it cannot be picked. On screen: " + visibleMessages());
        }
        tapRequired(dayButton(day), "day " + day);
        tapRequired(DIALOG_OK, "the calendar's OK");
        if (elementUtils.waitForPresence(CLOCK, 3)) {
            tapRequired(DIALOG_OK, "the clock's OK");
        }
        elementUtils.waitUntilTrue("pickers closed", 6, () -> !elementUtils.isPresent(DIALOG_OK));
    }

    public void pickDayInOpenCalendarDateOnly(LocalDate day) {
        tapRequired(dayButton(day), "day " + day);
        tapRequired(DIALOG_OK, "the calendar's OK");
        if (!elementUtils.waitForPresence(CLOCK, 6)) throw new IllegalStateException("No clock followed the calendar. On screen: " + visibleMessages());
    }

    public void setDateTimeOnScreen(String label, LocalDate day) {
        if (fieldOnScreen(label) != null) pickDateOf(label, day);
        else setDateTime(label, day);
    }

    public void pickDateOf(String label, LocalDate day) {
        openPickerOf(label);
        pickDayInOpenCalendar(day);
    }

    public void pickDateTimeOf(String label, java.time.LocalDateTime at) {
        openPickerOf(label);
        if (!isDayEnabled(at.toLocalDate())) {
            throw new IllegalStateException("Test setup problem, not an app defect: the \"" + label + "\" calendar does not offer "
                    + BdmTestData.fieldDate(at.toLocalDate()) + ", so it cannot be set to " + at.format(BdmTestData.STAMP));
        }
        tapRequired(dayButton(at.toLocalDate()), "day " + at.toLocalDate());
        tapRequired(DIALOG_OK, "the calendar's OK");
        if (!elementUtils.waitForPresence(CLOCK, 6)) throw new IllegalStateException("The clock did not open after the \"" + label + "\" date. On screen: " + visibleMessages());
        tapRequired(CLOCK_TEXT_MODE, "the clock's text input");
        if (!elementUtils.waitForPresence(TEXT_FIELDS, 3) && elementUtils.isPresent(CLOCK_TEXT_MODE)) {
            tapRequired(CLOCK_TEXT_MODE, "the clock's text input (the first tap did not take)");
        }
        List<WebElement> boxes = elementUtils.waitForAll(TEXT_FIELDS, 6);
        if (boxes.size() < 2) throw new IllegalStateException("The clock's text input shows " + boxes.size() + " boxes. On screen: " + visibleMessages());
        int hour12 = at.getHour() % 12 == 0 ? 12 : at.getHour() % 12;
        clearAndType(boxes.get(0), String.valueOf(hour12));
        clearAndType(boxes.get(1), String.format("%02d", at.getMinute()));
        tapRequired(AppiumBy.accessibilityId(at.getHour() < 12 ? "AM" : "PM"), "AM/PM");
        if (!elementUtils.isPresent(DIALOG_OK)) keyboardUtils.requireKeyboardClosed("the clock's OK");
        tapRequired(DIALOG_OK, "the clock's OK");
        elementUtils.waitUntilTrue("clock closed", 6, () -> !elementUtils.isPresent(DIALOG_OK));
    }

    private String[] calendarHeader() {
        WebElement h = elementUtils.waitForFirst(CALENDAR_HEADER, 5);
        return h == null ? new String[0] : String.valueOf(h.getAttribute("content-desc")).split("\n");
    }

    public String calendarTitle() {
        String[] header = calendarHeader();
        return header.length > 0 ? header[0].trim() : "";
    }

    public String calendarSelectedDay() {
        String[] header = calendarHeader();
        return header.length > 1 ? header[1].trim() : "";
    }

    public boolean isDialogButtonEnabled(String label) {
        WebElement b = elementUtils.waitForFirst(AppiumBy.accessibilityId(label), 5);
        return b != null && "true".equals(b.getAttribute("enabled"));
    }

    public List<String> clockReadingLines() {
        WebElement c = elementUtils.waitForFirst(CLOCK_HEADER, 5);
        return c == null ? List.of() : List.of(String.valueOf(c.getAttribute("content-desc")).split("\n"));
    }

    public int[] clockHourMinute() {
        WebElement h = elementUtils.waitForFirst(CLOCK, 5);
        WebElement m = elementUtils.waitForFirst(CLOCK_MINUTES, 5);
        if (h == null || m == null) return new int[] {-1, -1};
        return new int[] {Integer.parseInt(String.valueOf(h.getAttribute("content-desc")).replaceAll("\\D", "")),
                Integer.parseInt(String.valueOf(m.getAttribute("content-desc")).replaceAll("\\D", ""))};
    }

    public boolean isClockOptionShown(String label) { return elementUtils.isPresent(AppiumBy.accessibilityId(label)); }

    public void cancelClock() {
        tapRequired(DIALOG_CANCEL, "the clock's Cancel");
        elementUtils.waitUntilTrue("clock closed", 6, () -> !elementUtils.isPresent(CLOCK));
    }

    private static boolean isValidationError(String message) {
        String m = message.toLowerCase();
        return m.contains("required") || m.contains("should be") || m.contains("must be") || m.contains("date <")
                || m.contains("date >") || m.startsWith("alert");
    }

    public List<String> messagesWhileClosing(By closing) {
        List<String> seen = collectWhileClosing(closing, 10, new ArrayList<>());
        System.out.println("[BdmCreatePage] while closing: " + seen);
        return seen;
    }

    /**
     * Taps a server-bound button (Update / Yes, Cancel / Start Submit) and reads what the app says while it closes. A
     * slow server looks like a dropped tap, so it is tapped again ONLY on evidence the first tap never reached the app:
     * still open, nothing said, and the same button still there with its label unchanged (in flight, its label leaves
     * the tree) - and never through a 10 s wait that could land the tap on the list behind a closing popup.
     */
    protected List<String> submitAndRead(By button, String what, By closing) {
        WebElement first = elementUtils.waitForFirst(button, 10);
        if (first == null) throw new org.openqa.selenium.NoSuchElementException(what + " is not on screen, so it was never tapped. On screen: " + visibleMessages());
        elementUtils.waitForSettledRect(first, 3);
        String label = labelOf(first);
        tapElementRealistic(first);
        List<String> seen = collectWhileClosing(closing, 3, new ArrayList<>());
        if (elementUtils.isPresent(closing) && seen.isEmpty()) {
            WebElement again = elementUtils.firstOrNull(button);
            if (again != null && label.equals(labelOf(again)) && !"false".equals(again.getAttribute("enabled"))) {
                System.out.println("[BdmCreatePage] " + what + " did not take - tapping it again");
                tapElementRealistic(again);
            }
        }
        collectWhileClosing(closing, 15, seen);
        System.out.println("[BdmCreatePage] while closing: " + seen);
        return seen;
    }

    private static String labelOf(WebElement e) {
        try {
            return String.valueOf(e.getAttribute("content-desc")) + "|" + e.getText();
        } catch (org.openqa.selenium.StaleElementReferenceException gone) {
            return "";
        }
    }

    private List<String> collectWhileClosing(By closing, int seconds, List<String> seen) {
        elementUtils.waitUntilTrue("closed with its message", seconds, () -> {
            for (String m : messagesOnScreen()) if (!seen.contains(m)) seen.add(m);
            boolean open = elementUtils.isPresent(closing);
            if (open) return seen.stream().anyMatch(BdmCreatePage::isValidationError);
            return seen.stream().anyMatch(m -> m.toLowerCase().contains("success"));
        });
        return seen;
    }
}
