package pageObject.configurations.healthparameters;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import pageObject.BasePage;
import pageObject.configurations.machines.MachineUserSubscriptionPage;
import utilities.DataGenerator;
import utilities.ElementUtils;
import utilities.Locators;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Health Parameters of a machine: the Machines list's Action Menus, the Health Parameters list, and the
 * Add / Edit / View Health form with its sheets and popups. {@link HealthParameterUpdatePage} and
 * {@link HealthParameterViewPage} extend it, as every module does (see Activities).
 *
 * Read top to bottom it follows the app: locators, then one section per screen in the order a user meets them,
 * then the read-back of a whole form and the setup composites, and last the private scrolling, keyboard and
 * element helpers every section uses.
 */
public class HealthParameterCreatePage extends BasePage {

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — MACHINES LIST AND ACTION MENUS
    // ═══════════════════════════════════════════════════════════

    protected static final By MACHINES_HEADER      = Locators.descriptionContaining("All Machines In The Unit");
    protected static final By ACTION_MENUS         = Locators.description("Action Menus");
    protected static final By HEALTH_OPTION        = Locators.id("confBottomSheet_healthParameters");
    protected static final By REGISTER_SORT_OPTION = Locators.id("confBottomSheet_healthRegisterSort");
    protected static final By MACHINE_ROWS         = Locators.idMatching("machineWidget_row_[0-9]+");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — HEALTH PARAMETERS LIST
    // ═══════════════════════════════════════════════════════════

    protected static final By LIST_HEADER = Locators.descriptionContaining("All Health Parameter Information In This Machine");
    protected static final By LIST_BACK   = Locators.BACK_BUTTON;
    protected static final By ADD_BTN     = Locators.id("healthVitals_addBtn");
    protected static final By SEARCH_BTN  = Locators.id("healthVitals_searchBtn");
    protected static final By SORT_BTN    = Locators.id("healthVitals_sortBtn");
    protected static final By FILTER_BTN  = Locators.id("healthVitals_filterBtn");
    protected static final By ROWS        = Locators.idMatching("healthConf_card_[0-9]+");
    protected static final By ROW_EDIT    = Locators.idMatching("healthConf_editBtn_[0-9]+");
    protected static final By ROW_DELETE  = Locators.idMatching("healthConf_deleteBtn_[0-9]+");
    protected static final By END_OF_LIST = AppiumBy.accessibilityId("End Of List");
    protected static final By NO_RESULTS  = Locators.NO_RESULTS;
    private static final By CAP_ALERT = Locators.descriptionMatching("Maximum [0-9]+ Health Parameters allowed");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — ADD / EDIT / VIEW HEALTH
    // ═══════════════════════════════════════════════════════════

    protected static final By ADD_SCREEN = AppiumBy.accessibilityId("Add New Health");
    protected static final By FORM_BACK      = Locators.id("addHealth_backButton");
    protected static final By NAME           = Locators.id("addHealth_healthNameField");
    protected static final By DESCRIPTION    = Locators.id("addHealth_descriptionField");
    protected static final By HARDWARE       = Locators.id("addHealth_hardwareDescField");
    protected static final By DATA_SOURCE    = Locators.id("addHealth_dataSourceDropdown");
    protected static final By MACHINE_STATUS = Locators.id("addHealth_machineStatusDropdown");
    protected static final By MACHINE_NAME   = Locators.id("addHealth_machineNameDropdown");
    protected static final By PARAMETER      = Locators.id("addHealth_parameterDropdown");
    protected static final By UOM            = Locators.id("addHealth_uomDropdown");
    protected static final By RANGE_TYPE     = Locators.id("addHealth_rangeTypeDropdown");
    protected static final By DECIMAL        = Locators.descriptionStartingWith("No of Decimal");
    protected static final By SAFE_MIN       = Locators.id("addHealth_safeMinField");
    protected static final By SAFE_MAX       = Locators.id("addHealth_safeMaxField");
    protected static final By CRIT_MIN       = Locators.id("addHealth_criticalMinField");
    protected static final By CRIT_MAX       = Locators.id("addHealth_criticalMaxField");
    protected static final By SAFE_ONE_SIDED = Locators.idMatching("addHealth_safeM(in|ax)Field");
    protected static final By CRIT_ONE_SIDED = Locators.idMatching("addHealth_criticalM(in|ax)Field");
    private static final By RANGE_INPUTS = Locators.idMatching("addHealth_(safe|critical)M(in|ax)Field");
    protected static final By RESERVED       = Locators.descriptionStartingWith("Reserved Range");
    protected static final By RANGE_NOTE     = Locators.descriptionStartingWith("Safe range must be a valid number");
    protected static final By TIMEOUT_TOGGLE = Locators.id("addHealth_stopTriggerToggle");
    protected static final By STOP_TRIGGER   = Locators.id("addHealth_stopTriggerField");
    protected static final By REMINDER       = Locators.id("addHealth_reminderField");
    protected static final By ADD_USERS      = Locators.id("addHealth_addUserButton");
    protected static final By ADD_USERS_LBL  = Locators.descriptionMatching("(?s)(Add )?Users \\*.*");
    protected static final By USER_CARDS     = Locators.descriptionStartingWith("# USA");
    protected static final By USER_REMOVERS  = Locators.idMatching("addHealth_removeUserButton_[0-9]+");
    protected static final By ADD_STATUS     = Locators.id("addHealth_addStatusButton");
    protected static final By ADD_STATUS_LBL = Locators.descriptionStartingWith("Add status and values");
    private static final By STATUS_ITEMS = Locators.idMatching("addHealth_statusItem_[0-9]+");
    protected static final By STATUS_TOGGLE  = Locators.id("addHealth_statusToggle");
    protected static final By RECORD_ID      = Locators.descriptionMatching("#HPA[0-9]+");
    protected static final By UPLOAD_PDF_LBL = Locators.descriptionStartingWith("Upload PDF");
    protected static final By PDF_BTN        = Locators.id("addHealth_uploadPdfButton");
    protected static final By PDF_ROWS       = Locators.idMatching("addHealth_(pdfFile|savedPdfFile)_[^_]+");
    protected static final By UPLOAD_IMG_LBL = Locators.descriptionStartingWith("Upload Image");
    protected static final By IMAGE_COUNTER  = Locators.descriptionMatching("\\([0-9]+/2 Uploaded\\)");
    protected static final By IMAGE_ADD      = Locators.id("addImageTile_addBtn");
    protected static final By IMAGE_TILES    = Locators.idMatching("addHealth_(uploadedImageTile|remoteImageTile)_[0-9]+");
    protected static final By DELETE_CONTROLS = Locators.idMatching("addHealth_.*(_delete|deleteStatusButton_[0-9]+|removeUserButton_[0-9]+)");
    protected static final By SUBMIT         = Locators.id("addHealth_submitBtn");
    protected static final By STATUS_UPDATE       = AppiumBy.accessibilityId("Status Update");
    protected static final By STATUS_UPDATE_CLOSE = Locators.id("addHealth_statusChangeCloseButton");
    protected static final By STATUS_UPDATE_YES   = Locators.id("addHealth_statusChangeButton");
    protected static final By EDIT_TEXT      = By.className("android.widget.EditText");

    /** The breadcrumb's first crumb sits above Health Name, so both on screen means the form is already at its top. */
    private static final By BREADCRUMB_ROOT = AppiumBy.accessibilityId("Configuration");

    private static final By FORM_SCROLLER = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.ScrollView\").scrollable(true)");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — DROPDOWNS
    // ═══════════════════════════════════════════════════════════

    protected static final By DISMISS        = Locators.SCRIM_DISMISS;

    protected static final By OPTIONS        = AppiumBy.xpath("//android.widget.Button[@clickable='true' and @resource-id=''"
            + " and string-length(@content-desc)>0 and @content-desc!='Submit' and @content-desc!='Save']");

    protected static final By DROPDOWN_SEARCH = AppiumBy.xpath("//android.widget.EditText[not(starts-with(@resource-id,'addHealth_'))]");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — SHEETS AND POPUPS
    // ═══════════════════════════════════════════════════════════

    protected static final By STATUS_SHEET  = AppiumBy.accessibilityId("Add Status and Values");
    protected static final By STATUS_NAME   = Locators.id("healthData_statusNameInput");
    protected static final By STATUS_VALUE  = Locators.id("healthData_statusValueInput");
    protected static final By STATUS_ADD    = Locators.id("healthData_submitBtn");
    protected static final By STATUS_CLOSE  = Locators.id("popupTitleShift_close");
    protected static final By COLOR_NOTE    = AppiumBy.accessibilityId("Please select a color");
    private static final String SWATCH    = "healthData_colorSwatch_";
    protected static final By DELETE_POPUP   = AppiumBy.accessibilityId("Delete Confirmation");
    protected static final By DELETE_CONFIRM = Locators.id("deletePopup_deleteBtn");
    protected static final By DELETE_CLOSE   = Locators.id("deletePopup_closeBtn");
    protected static final By DURATION       = Locators.descriptionStartingWith("Select Duration");
    protected static final By DURATION_CLOSE = Locators.id("timerSelector_closeBtn");
    protected static final By DURATION_SAVE  = Locators.id("timerSelector_saveBtn");
    protected static final By REMINDER_POPUP  = AppiumBy.accessibilityId("Manual Health Reminder");
    private static final String DAY_CHIP    = "manualAlert_dayChip_";
    protected static final By ADD_SLOT        = Locators.id("manualAlert_addTimeSlotBtn");
    protected static final By SLOT_REMOVERS   = Locators.idMatching("manualAlert_removeTimeSlotBtn_.*");
    protected static final By REMINDER_STOP   = Locators.id("manualAlert_stopTriggerToggle");
    protected static final By REMINDER_SUBMIT = Locators.id("manualAlert_submitBtn");
    protected static final By POPUP_CLOSE     = Locators.POPUP_TITLE_CLOSE;
    protected static final By SUMMARY         = Locators.descriptionStartingWith("Reminder notifications set for");
    protected static final By SLOT_POPUP      = AppiumBy.accessibilityId("Add Time Slot");
    protected static final By SLOT_SAVE       = Locators.id("healthAlertTimer_saveBtn");
    protected static final By TRIGGER_TO_HMI  = AppiumBy.accessibilityId("Trigger to HMI (Mins)");
    protected static final By USERS_TITLE      = Locators.descriptionStartingWith("Select Users");
    protected static final By USERS_SEARCH     = Locators.id("healthUser_searchInput");
    protected static final By USERS_SELECT_ALL = Locators.id("healthUser_selectAllBtn");
    protected static final By USER_ROWS        = Locators.idMatching("healthUser_userRow_[0-9]+");
    protected static final By USER_BOXES       = Locators.idMatching("healthUser_userCheckbox_[0-9]+");
    protected static final By USERS_SUBMIT     = Locators.id("healthUser_submitBtn");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — PICKERS, CAMERA, BANNERS AND KEYBOARD
    // ═══════════════════════════════════════════════════════════

    protected static final By TAKE_PHOTO   = Locators.id("imagePickerOptions_takePhotoBtn");
    protected static final By GALLERY      = Locators.id("imagePickerOptions_galleryBtn");
    protected static final By EDITOR_CROP  = AppiumBy.accessibilityId("Crop");
    protected static final By EDITOR_BACK  = AppiumBy.accessibilityId("Back");
    protected static final By CAMERA_SHUTTER = AppiumBy.accessibilityId("Shutter");
    protected static final By CAMERA_DONE    = AppiumBy.accessibilityId("Done");

    protected static final By PERMISSION_ALLOW = AppiumBy.xpath(
            "//*[@resource-id='com.android.permissioncontroller:id/permission_allow_foreground_only_button'"
            + " or @resource-id='com.android.permissioncontroller:id/permission_allow_button']");

    protected static final By BUTTONS      = By.className("android.widget.Button");
    private static final String PICKER   = "documentsui";
    private static final By PICKER_LIST  = By.id("com.google.android.documentsui:id/dir_list");
    private static final By PICKER_SELECT = AppiumBy.xpath(
            "//*[@resource-id='com.google.android.documentsui:id/action_menu_select' or @text='SELECT' or @text='Select']");
    protected static final By PREVIEW        = AppiumBy.accessibilityId("Preview");
    protected static final By EXIT_ALERT   = Locators.EXIT_ALERT;
    protected static final By EXIT_TEXT    = AppiumBy.accessibilityId("Are you sure you want to exit? Any unsaved changes will be lost.");
    protected static final By EXIT_CONFIRM = Locators.EXIT_CONFIRM;
    protected static final By EXIT_CLOSE   = Locators.EXIT_ALERT_CLOSE;

    /** The on-screen keyboard's own keys: finding them is one quick lookup, unlike asking the device. */
    private static final By KEYBOARD_KEYS = AppiumBy.androidUIAutomator(
            "new UiSelector().packageName(\"com.google.android.inputmethod.latin\")");

    private static final Pattern ERROR_SUFFIX = Pattern.compile("^(.*?), (This field is required|Invalid range|Enter a valid number \\(max 8 digits\\))$", Pattern.DOTALL);

    // ═══════════════════════════════════════════════════════════
    //  FIELD MAPS AND FORM ORDER
    // ═══════════════════════════════════════════════════════════

    private static final List<String> RANGE_FIELDS = List.of("Safe Min", "Safe Max", "Critical Min", "Critical Max", "Safe", "Critical");
    protected static final Map<String, By> FIELDS = new LinkedHashMap<>();
    protected static final Map<String, By> DROPDOWNS = new LinkedHashMap<>();
    protected static final Map<String, By> SECTIONS = new LinkedHashMap<>();

    static {
        FIELDS.put("Health Name", NAME);
        FIELDS.put("Description", DESCRIPTION);
        FIELDS.put("Hardware Description", HARDWARE);
        FIELDS.put("Safe Min", SAFE_MIN);
        FIELDS.put("Safe Max", SAFE_MAX);
        FIELDS.put("Critical Min", CRIT_MIN);
        FIELDS.put("Critical Max", CRIT_MAX);
        FIELDS.put("Safe", SAFE_ONE_SIDED);
        FIELDS.put("Critical", CRIT_ONE_SIDED);
        FIELDS.put("Stop Trigger", STOP_TRIGGER);
        FIELDS.put("Set Reminder", REMINDER);
        DROPDOWNS.put("Data Source", DATA_SOURCE);
        DROPDOWNS.put("Machine Status", MACHINE_STATUS);
        DROPDOWNS.put("Parameter Name", PARAMETER);
        DROPDOWNS.put("UOM", UOM);
        DROPDOWNS.put("Range Type", RANGE_TYPE);
        DROPDOWNS.put("No of Decimal", DECIMAL);
        DROPDOWNS.put("Machine Name", MACHINE_NAME);
        SECTIONS.putAll(FIELDS);
        SECTIONS.putAll(DROPDOWNS);
        SECTIONS.put("Health Timeout", TIMEOUT_TOGGLE);
        SECTIONS.put("Add status and values", ADD_STATUS_LBL);
        SECTIONS.put("Add Users", ADD_USERS_LBL);
    }

    /** The Add/Edit/View Health form from top to bottom (No of Decimal sits by UOM on Digital Meter, by Range Type elsewhere). */
    private static final List<By> FORM_ORDER = List.of(NAME, DESCRIPTION, HARDWARE, DATA_SOURCE, MACHINE_STATUS, MACHINE_NAME,
            PARAMETER, UOM, REMINDER, ADD_USERS_LBL, ADD_STATUS_LBL, RANGE_TYPE, DECIMAL, SAFE_MIN, SAFE_MAX, CRIT_MIN, CRIT_MAX,
            TIMEOUT_TOGGLE, STOP_TRIGGER, UPLOAD_PDF_LBL, PDF_BTN, UPLOAD_IMG_LBL, IMAGE_COUNTER, IMAGE_ADD);

    // ═══════════════════════════════════════════════════════════
    //  CONSTANTS — APP LIMITS AND SCREEN MEASUREMENTS
    // ═══════════════════════════════════════════════════════════

    public static final String INVALID_RANGE = "Invalid range";

    /** The app's per-machine cap: Add on a full machine raises "Alert / Maximum 45 Health Parameters allowed" for ~2 s. */
    public static final int HEALTH_CAP = 45;

    /*
     * The drag band, measured on the 720x1600 screen: the form's ScrollView spans y 261-1380 (title bar above,
     * Submit bar from 1397) and the list's bottom bar starts at 1420. A step used to move a third of the screen,
     * so a field half a screen away took two or three drags; the pause before lifting stops the form dead, so a
     * 60% drag lands where it is aimed and cannot fling past it. Consecutive screens still overlap by ~40%, so a
     * sweep never skips a field. An upward drag starts lower because on the list y 304-416 is the
     * "Health Parameters / N" header card, and a drag that starts on it does not move the rows.
     */
    private static final double DRAG_HIGH     = 0.20;
    private static final double DRAG_LOW      = 0.80;
    private static final double DRAG_UP_START = 0.30;

    /*
     * How far below its anchor each block reaches, read off the 720x1600 dumps (health-60, health-19, health-40)
     * with room to spare. Range Type to the reserved-range lines is ~350 px; two PDF rows ~210 px under the label;
     * the image tiles ~160 px under the counter; the Stop Trigger field sits under the Health Timeout row.
     */
    protected static final int RANGE_BLOCK_BELOW = 420;
    protected static final int PDF_BLOCK_BELOW   = 240;
    protected static final int IMAGE_ROW_BELOW   = 170;
    protected static final int TIMEOUT_BELOW     = 250;
    protected static final int USER_CARD_BELOW   = 150;
    private static final int STATUS_ROW          = 98;

    public HealthParameterCreatePage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════════
    //  MACHINES LIST AND ACTION MENUS
    // ═══════════════════════════════════════════════════════════

    public boolean isMachinesListDisplayed() {
        return elementUtils.waitForPresence(MACHINES_HEADER, 15);
    }

    public List<String> waitForMachineRows(Predicate<List<String>> done, int timeoutSecs) {
        return poll(timeoutSecs, () -> {
            List<String> rows = new ArrayList<>();
            for (WebElement row : findAll(MACHINE_ROWS)) rows.add(squash(attr(row, "content-desc")));
            return rows;
        }, done);
    }

    public void searchMachine(String machine) {
        MachineUserSubscriptionPage machines = new MachineUserSubscriptionPage(driver);
        machines.ensureModuleListReady();
        machines.searchRecord(machine);
        if (!elementUtils.waitForPresence(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"machineWidget_row_[0-9]+\").descriptionContains(\"" + machine + "\")"), 15)) {
            throw new IllegalStateException("Searching the Machines list for '" + machine + "' found no row. On screen: " + labelsOnScreen());
        }
    }

    public void openActionMenusOf(String machine) {
        MachineUserSubscriptionPage machines = new MachineUserSubscriptionPage(driver);
        machines.longPressRecord(machine);
        if (!elementUtils.waitForPresence(ACTION_MENUS, 8)) {
            throw new IllegalStateException("Long-pressing '" + machine + "' did not open Action Menus. On screen: " + labelsOnScreen());
        }
    }

    public boolean isActionMenusDisplayed() {
        return elementUtils.waitForPresence(ACTION_MENUS, 8);
    }

    public boolean isActionMenuOptionShown(String option) {
        By locator = switch (option) {
            case "Health Parameters" -> HEALTH_OPTION;
            case "Health Register Sort" -> REGISTER_SORT_OPTION;
            default -> throw new IllegalArgumentException("Unknown Action Menus option: " + option);
        };
        return elementUtils.waitForPresence(locator, 5) && attrOf(locator, "content-desc").equals(option);
    }

    public void openHealthParametersFromActionMenus() {
        tapRealistic(HEALTH_OPTION, "Health Parameters in Action Menus", 8);
        if (!elementUtils.waitForPresence(LIST_HEADER, 15)) {
            throw new IllegalStateException("Health Parameters did not open from Action Menus. On screen: " + labelsOnScreen());
        }
    }

    public void backToMachines() {
        tapRealistic(LIST_BACK, "the Health Parameters back arrow", 8);
        if (!elementUtils.waitForPresence(MACHINES_HEADER, 15)) {
            throw new IllegalStateException("The back arrow did not return to the Machines list. On screen: " + labelsOnScreen());
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  HEALTH PARAMETERS LIST
    // ═══════════════════════════════════════════════════════════

    public boolean isOnHealthListOf(String machine, int timeoutSecs) {
        return poll(timeoutSecs, () -> present(LIST_HEADER) && present(AppiumBy.accessibilityId(machine))
                && !present(FORM_BACK), Boolean::booleanValue);
    }

    public boolean isOnHealthListNow() {
        return present(LIST_HEADER) && !present(FORM_BACK);
    }

    public String headerText() {
        WebElement header = elementUtils.waitForFirst(LIST_HEADER, 10);
        return header == null ? "" : attr(header, "content-desc");
    }

    public int headerCount() {
        String[] lines = headerText().split("\n");
        try {
            return lines.length > 1 ? Integer.parseInt(lines[1].trim()) : -1;
        } catch (NumberFormatException unreadable) {
            return -1;
        }
    }

    public int waitForHeaderCount(Predicate<Integer> done, int timeoutSecs) {
        return poll(timeoutSecs, this::headerCount, done);
    }

    public boolean areListButtonsShown() {
        return elementUtils.waitForPresence(SEARCH_BTN, 5) && present(ADD_BTN) && present(SORT_BTN) && present(FILTER_BTN);
    }

    public boolean isListEndShown() {
        return present(END_OF_LIST) || present(NO_RESULTS);
    }

    /** The crumbs paint after the screen's title, so an instant read straight after opening can come back empty. */
    public List<String> breadcrumb() {
        return poll(5, this::breadcrumbNow, crumbs -> !crumbs.isEmpty());
    }

    private List<String> breadcrumbNow() {
        WebElement header = present(LIST_HEADER) && !present(FORM_BACK) ? first(LIST_HEADER) : null;
        // The crumbs sit under the screen's own back arrow (list: common_backButton, form: addHealth_backButton).
        // A fixed y of 240 fitted the emulator only: on the Samsung A21s the crumbs are at y 184-194 (sanity, 26 Nov).
        WebElement back = first(FORM_BACK) != null ? first(FORM_BACK) : first(LIST_BACK);
        int top = back != null ? back.getRect().getY() + back.getRect().getHeight() : 0;
        int bottom = header != null ? header.getRect().getY() : top + 80;
        if (header == null) {
            WebElement anchor = first(NAME) != null ? first(NAME) : first(RECORD_ID);
            bottom = anchor != null ? anchor.getRect().getY() : 330;
        }
        Map<Integer, String> crumbs = new TreeMap<>();
        for (WebElement e : findAll(By.className("android.view.View"))) {
            String desc = attr(e, "content-desc");
            if (desc.isEmpty() || desc.contains("\n") || desc.matches("#HPA[0-9]+|Active|Inactive")) continue;
            Rectangle r = e.getRect();
            if (r.getY() >= top && r.getY() + r.getHeight() <= bottom + 2) crumbs.put(r.getX(), desc);
        }
        return new ArrayList<>(crumbs.values());
    }

    public void clickAdd() {
        tapRealistic(ADD_BTN, "Add on the Health Parameters list", 10);
        // Watch for the cap banner as well as the form: it is gone within ~2.5 s, and a failure reported after
        // the wait for the form showed only the list. That cost run161 46 scenarios.
        String outcome = poll(15, () -> present(ADD_SCREEN) ? "form" : present(CAP_ALERT) ? attrOf(CAP_ALERT, "content-desc") : "",
                s -> !s.isEmpty());
        if (!outcome.equals("form") && !outcome.isEmpty()) {
            throw new IllegalStateException("Add was refused with '" + outcome + "': the machine already holds " + headerCount()
                    + " Health Parameters");
        }
        if (outcome.isEmpty() || !elementUtils.waitForPresence(NAME, 10)) {
            throw new IllegalStateException("Add New Health did not open. On screen: " + labelsOnScreen());
        }
    }

    public void typeSearch(String text) {
        searchUtils.typeSearchText(text);
    }

    public List<HealthRow> renderedRows() {
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                List<HealthRow> rows = new ArrayList<>();
                for (WebElement element : findAll(ROWS)) {
                    String desc = element.getAttribute("content-desc");
                    HealthRow row = HealthRow.parse(desc);
                    if (row == null) throw new IllegalStateException("A Health Parameter row cannot be read: " + desc);
                    rows.add(row);
                }
                return rows;
            } catch (StaleElementReferenceException rebuilt) {
                elementUtils.waitForPresence(LIST_HEADER, 2);
            }
        }
        throw new IllegalStateException("The Health Parameters list kept rebuilding while it was being read");
    }

    public List<HealthRow> waitForRows(Predicate<List<HealthRow>> done, int timeoutSecs) {
        return poll(timeoutSecs, this::renderedRows, done);
    }

    public HealthRow waitForRow(String name, int timeoutSecs) {
        return poll(timeoutSecs, () -> renderedRows().stream().filter(r -> r.name().equals(name)).findFirst().orElse(null),
                row -> row != null);
    }

    public HealthRow findRow(String name) {
        HealthRow row = waitForRow(name, 4);
        if (row != null) return row;
        for (int step = 0; step < 15 && row == null && !isListEndShown(); step++) {
            scrollDownStep();
            row = renderedRows().stream().filter(r -> r.name().equals(name)).findFirst().orElse(null);
        }
        scrollToTopByGesture(15);
        return row;
    }

    protected WebElement rowElement(String name, int timeoutSecs) {
        return poll(timeoutSecs, () -> {
            for (WebElement element : findAll(ROWS)) {
                HealthRow row = HealthRow.parse(attr(element, "content-desc"));
                if (row != null && row.name().equals(name)) return element;
            }
            return null;
        }, element -> element != null);
    }

    protected WebElement rowElementAnywhere(String name) {
        WebElement row = rowElement(name, 4);
        for (int step = 0; step < 15 && row == null && !isListEndShown(); step++) {
            scrollDownStep();
            row = rowElement(name, 2);
        }
        if (row == null) {
            scrollToTopByGesture(15);
            row = rowElement(name, 3);
        }
        return row;
    }

    public void openView(String name) {
        WebElement row = rowElementAnywhere(name);
        if (row == null) throw new NoSuchElementException("Health Parameter '" + name + "' is not listed. Rows: " + renderedRows());
        actionHelper.tapElementRealistic(row);
        if (!isScreenDisplayed("View Health")) {
            throw new IllegalStateException("View Health did not open after tapping '" + name + "'. On screen: " + labelsOnScreen());
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  FORM — SCREEN, SECTIONS AND BUTTONS
    // ═══════════════════════════════════════════════════════════

    public boolean isScreenDisplayed(String title) {
        return elementUtils.waitForPresence(AppiumBy.accessibilityId(title), 15)
                && poll(10, () -> present(NAME) || present(RECORD_ID) || present(DATA_SOURCE), Boolean::booleanValue);
    }

    public boolean isScreenStillDisplayed(String title) {
        return present(AppiumBy.accessibilityId(title)) && present(FORM_BACK);
    }

    public void scrollFormToTop() {
        // scrollToTopByGesture drags until a drag no longer moves the form: one drag too many when it
        // arrives, a whole one when it was already there. The breadcrumb above Health Name says it has arrived.
        if (isAtFormTop()) return;
        String position = scrollPositionFingerprint();
        for (int step = 0; step < 10; step++) {
            scrollUpStep();
            String now = scrollPositionFingerprint();   // also the settle before the next look
            if (now.equals(position) || isAtFormTop()) return;
            position = now;
        }
    }

    private boolean isAtFormTop() {
        return present(BREADCRUMB_ROOT) && present(NAME);
    }

    public boolean isNoteShown(String note) {
        return reveal(AppiumBy.accessibilityId(note));
    }

    public Set<String> sectionsOnForm(Set<String> names) {
        Set<String> seen = new LinkedHashSet<>();
        // One pass from the end the form is at, over once every name has been seen. A name that is never seen
        // keeps it going to the far end, and that full pass is what proves the section absent.
        sweep(startSweep(), () -> {
            for (String name : names) {
                if (!seen.contains(name) && isSectionShown(name)) seen.add(name);
            }
        }, () -> seen.size() == names.size());
        return seen;
    }

    private boolean isSectionShown(String name) {
        By locator = SECTIONS.get(name);
        if (locator == null) throw new IllegalArgumentException("Unknown Health form section: " + name);
        if (!RANGE_FIELDS.contains(name)) return present(locator);
        for (WebElement field : findAll(locator)) {
            if (label(attr(field, "hint")).equals(name + " *")) return true;
        }
        return false;
    }

    public String formButtonCaption() {
        WebElement button = elementUtils.waitForFirst(SUBMIT, 8);
        return button == null ? "" : attr(button, "content-desc");
    }

    public void clickSubmit() {
        closeKeyboard();
        // A field left invalid (a Health Name of only spaces) takes the focus back when the title tap moves it away,
        // its keyboard returns, and the Submit bar under it leaves the accessibility tree: run162 failed all six
        // "only spaces" scenarios on that. Hiding a keyboard that is up and staying up keeps the focus where it is.
        if (!elementUtils.waitForPresence(SUBMIT, 2) && keyboardUtils.isKeyboardVisible()) {
            keyboardUtils.dismissKeyboardWithoutBack();
        }
        tapRealistic(SUBMIT, "the Health form's Submit/Save button", 8);
    }

    public void clickFormBack() {
        closeKeyboard();
        tapRealistic(FORM_BACK, "the Health form's back arrow", 8);
    }

    public boolean isStatusUpdateShown(int timeoutSecs) {
        return elementUtils.waitForPresence(STATUS_UPDATE, timeoutSecs);
    }

    public boolean waitForStatusUpdateClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(STATUS_UPDATE, timeoutSecs);
    }

    // ═══════════════════════════════════════════════════════════
    //  FORM — TEXT FIELDS
    // ═══════════════════════════════════════════════════════════

    public String fieldHint(String name) {
        return attr(revealed(fieldLocator(name), "Health field " + name), "hint");
    }

    public String fieldText(String name) {
        return attr(revealed(fieldLocator(name), "Health field " + name), "text");
    }

    public String fieldError(String name) {
        return splitError(fieldHint(name))[1];
    }

    public void tapField(String name) {
        actionHelper.tapElementRealistic(revealed(fieldLocator(name), "Health field " + name));
    }

    public void typeField(String name, String value) {
        By locator = fieldLocator(name);
        reveal(locator);
        typeInto(locator, "Health field " + name, value);
        if (fieldText(name).equals(value)) return;
        typeRaw(name, value);
        String held = fieldText(name);
        if (!held.equals(value)) throw new IllegalStateException("Health field " + name + " holds '" + held + "' after typing '" + value + "'");
    }

    public void typeRaw(String name, String value) {
        By locator = fieldLocator(name);
        WebElement field = revealed(locator, "Health field " + name);
        actionHelper.tapElementRealistic(field);
        field = required(locator, "Health field " + name, 5);
        keyboardUtils.clearField(field);
        field = required(locator, "Health field " + name, 5);
        field.sendKeys(value);
        // Not closeKeyboard(): a keyboard still sliding open has no keys in the tree yet, so that quick look found
        // none, did nothing, and the keyboard then covered Submit (run162: the six "only spaces" scenarios and
        // "Clearing the Health Name in Edit"). Asking the device sees a keyboard that is on its way up.
        closeKeyboardBeforeReadBack("typing into Health field " + name);
    }

    public String prefixOf(String name) {
        WebElement field = fullyRevealed(fieldLocator(name), "Health field " + name);
        Rectangle box = field.getRect();
        for (WebElement e : findAll(Locators.descriptionMatching("[≤≥<>]"))) {
            Rectangle r = e.getRect();
            if (r.getX() >= box.getX() && r.getX() + r.getWidth() <= box.getX() + box.getWidth()
                    && r.getY() >= box.getY() && r.getY() + r.getHeight() <= box.getY() + box.getHeight()) {
                return attr(e, "content-desc");
            }
        }
        return "";
    }

    // ═══════════════════════════════════════════════════════════
    //  DROPDOWNS
    // ═══════════════════════════════════════════════════════════

    public Dropdown dropdown(String name) {
        return parseDropdown(revealed(dropdownLocator(name), "Health dropdown " + name));
    }

    public void openDropdown(String name) {
        WebElement element = revealed(dropdownLocator(name), "Health dropdown " + name);
        closeKeyboard();
        for (int attempt = 0; attempt < 2; attempt++) {
            actionHelper.tapElementRealistic(element);
            if (elementUtils.waitForPresence(DISMISS, 4)) return;
            element = revealed(dropdownLocator(name), "Health dropdown " + name);
        }
        throw new IllegalStateException("The Health dropdown '" + name + "' did not open");
    }

    public boolean isDropdownOpen() {
        return present(DISMISS);
    }

    public boolean waitForDropdownClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(DISMISS, timeoutSecs);
    }

    public void dismissDropdown() {
        if (!present(DISMISS)) throw new IllegalStateException("No dropdown is open to dismiss");
        actionHelper.tapAtRealistic(driver.manage().window().getSize().getWidth() / 2, statusBarHeight() + 60);
        if (!elementUtils.waitForAbsence(DISMISS, 5)) throw new IllegalStateException("The dropdown stayed open after tapping outside it");
    }

    public List<String> openDropdownOptions() {
        if (!isDropdownOpen()) throw new IllegalStateException("No Health dropdown is open");
        Set<String> all = new LinkedHashSet<>(visibleOptions());
        for (int i = 0; i < 20; i++) {
            if (!scrollOptions()) break;
            int before = all.size();
            all.addAll(visibleOptions());
            if (all.size() == before) break;
        }
        return new ArrayList<>(all);
    }

    public List<String> optionsOf(String name) {
        openDropdown(name);
        List<String> options = openDropdownOptions();
        dismissDropdown();
        return options;
    }

    public List<String> visibleDropdownOptions() {
        return visibleOptions();
    }

    public void select(String name, String option) {
        openDropdown(name);
        WebElement pick = null;
        for (int i = 0; i < 20 && pick == null; i++) {
            for (WebElement e : optionElements()) {
                if (attr(e, "content-desc").equals(option)) pick = e;
            }
            if (pick == null && !scrollOptions()) break;
        }
        if (pick == null) {
            List<String> offered = openDropdownOptions();
            dismissDropdown();
            throw new NoSuchElementException("'" + option + "' is not offered by " + name + ". It offers: " + offered);
        }
        actionHelper.tapElementRealistic(pick);
        if (!elementUtils.waitForAbsence(DISMISS, 5)) throw new IllegalStateException(name + " stayed open after choosing '" + option + "'");
        String shown = poll(5, () -> dropdown(name).value(), option::equals);
        if (!option.equals(shown)) throw new IllegalStateException(name + " reads '" + shown + "' after choosing '" + option + "'");
    }

    public String selectParameterWithUom() {
        return selectParameterWithUom(Set.of("Count"));
    }

    /**
     * Picks the first offered Parameter Name, outside {@code skip}, that enables UOM. The pick is made in the
     * same open that reads the options; the dropdown is reopened only when a pick turns out to have no UOM.
     */
    public String selectParameterWithUom(Set<String> skip) {
        Set<String> tried = new LinkedHashSet<>(skip);
        for (int attempt = 0; attempt < 6; attempt++) {
            openDropdown("Parameter Name");
            WebElement pick = null;
            String parameter = null;
            for (WebElement option : optionElements()) {
                String text = attr(option, "content-desc");
                if (!tried.contains(text)) {
                    pick = option;
                    parameter = text;
                    break;
                }
            }
            if (pick == null) {
                List<String> offered = visibleOptions();
                dismissDropdown();
                throw new IllegalStateException("No Parameter Name outside " + tried + " is offered: " + offered);
            }
            actionHelper.tapElementRealistic(pick);
            if (!elementUtils.waitForAbsence(DISMISS, 5)) throw new IllegalStateException("Parameter Name stayed open after choosing '" + parameter + "'");
            String chosen = parameter;
            String shown = poll(5, () -> dropdown("Parameter Name").value(), chosen::equals);
            if (!chosen.equals(shown)) throw new IllegalStateException("Parameter Name reads '" + shown + "' after choosing '" + chosen + "'");
            if (dropdown("UOM").enabled()) return chosen;
            tried.add(chosen);
        }
        throw new IllegalStateException("None of the Parameter Names tried has a UOM: " + tried);
    }

    /** Opens UOM once, picks its first or last option in that same open, and returns every option it offered. */
    public List<String> chooseUom(boolean last) {
        openDropdown("UOM");
        List<String> offered = last ? openDropdownOptions() : visibleOptions();
        if (offered.isEmpty()) {
            dismissDropdown();
            throw new IllegalStateException("UOM offers nothing");
        }
        String wanted = last ? offered.get(offered.size() - 1) : offered.get(0);
        WebElement pick = null;
        for (WebElement option : optionElements()) if (attr(option, "content-desc").equals(wanted)) pick = option;
        if (pick == null) {
            dismissDropdown();
            throw new IllegalStateException("UOM option '" + wanted + "' is not on screen. Offered: " + offered);
        }
        actionHelper.tapElementRealistic(pick);
        if (!elementUtils.waitForAbsence(DISMISS, 5)) throw new IllegalStateException("UOM stayed open after choosing '" + wanted + "'");
        String shown = poll(5, () -> dropdown("UOM").value(), wanted::equals);
        if (!wanted.equals(shown)) throw new IllegalStateException("UOM reads '" + shown + "' after choosing '" + wanted + "'");
        return offered;
    }

    /** Taps the first option the open dropdown shows and returns it once the dropdown has closed. */
    public String chooseFirstVisibleOption() {
        List<WebElement> options = optionElements();
        if (options.isEmpty()) throw new IllegalStateException("The open dropdown offers nothing to choose");
        String option = attr(options.get(0), "content-desc");
        actionHelper.tapElementRealistic(options.get(0));
        if (!elementUtils.waitForAbsence(DISMISS, 5)) throw new IllegalStateException("The dropdown stayed open after choosing '" + option + "'");
        return option;
    }

    /** The search box paints a moment after the options: an instant read missed it on two of five Data Sources. */
    public boolean dropdownHasSearch() {
        return poll(4, () -> present(DROPDOWN_SEARCH) && attrOf(DROPDOWN_SEARCH, "hint").startsWith("Search"), Boolean::booleanValue);
    }

    public void searchOpenDropdown(String text) {
        actionHelper.tapElementRealistic(required(DROPDOWN_SEARCH, "the dropdown's search box", 5));
        WebElement box = required(DROPDOWN_SEARCH, "the dropdown's search box", 5);
        if (!attr(box, "text").isEmpty()) {
            box.clear();
            if (!poll(3, () -> attrOf(DROPDOWN_SEARCH, "text").isEmpty(), Boolean::booleanValue)) {
                throw new IllegalStateException("The dropdown search would not clear: '" + attrOf(DROPDOWN_SEARCH, "text") + "'");
            }
        }
        required(DROPDOWN_SEARCH, "the dropdown's search box", 5).sendKeys(text);
        keyboardUtils.hideKeyboardOnly();
        if (!isDropdownOpen()) throw new IllegalStateException("The dropdown closed while its search was typed");
        String typed = attrOf(DROPDOWN_SEARCH, "text");
        if (!typed.equals(text)) throw new IllegalStateException("The dropdown search holds '" + typed + "' after typing '" + text + "'");
        poll(4, this::visibleOptions, options -> options.stream().allMatch(o -> o.toLowerCase().contains(text.toLowerCase())));
    }

    private List<WebElement> optionElements() {
        return findAll(OPTIONS);
    }

    private List<String> visibleOptions() {
        List<String> out = new ArrayList<>();
        for (WebElement e : optionElements()) out.add(attr(e, "content-desc"));
        return out;
    }

    private boolean scrollOptions() {
        List<WebElement> options = optionElements();
        if (options.size() < 2) return false;
        Rectangle top = options.get(0).getRect();
        Rectangle bottom = options.get(options.size() - 1).getRect();
        List<String> before = visibleOptions();
        dragFromTo(bottom.getX() + bottom.getWidth() / 2, bottom.getY() + bottom.getHeight() / 2,
                top.getX() + top.getWidth() / 2, top.getY() + top.getHeight() / 2);
        return !poll(2, this::visibleOptions, now -> !now.equals(before)).equals(before);
    }

    // ═══════════════════════════════════════════════════════════
    //  RANGE
    // ═══════════════════════════════════════════════════════════

    public List<String> rangeFieldErrors() {
        revealRangeSection();
        List<String> errors = new ArrayList<>();
        for (By locator : List.of(SAFE_MIN, SAFE_MAX, CRIT_MIN, CRIT_MAX)) {
            WebElement field = first(locator);
            if (field == null) continue;
            String hint = attr(field, "hint");
            errors.add(label(hint) + "=" + splitError(hint.split("\n")[0])[1]);
        }
        return errors;
    }

    public String rangeNote() {
        // The note's place under the range block was never captured in a dump, so this one asks for more room.
        if (!present(RANGE_NOTE)) revealRangeSection(RANGE_BLOCK_BELOW + 200);
        return attrOf(RANGE_NOTE, "content-desc");
    }

    public List<String> reservedRange() {
        revealRangeSection();
        if (!present(RESERVED)) return List.of();
        WebElement anchor = first(RESERVED);
        int top = anchor.getRect().getY();
        Map<Integer, List<WebElement>> rows = new TreeMap<>();
        for (WebElement e : findAll(By.className("android.view.View"))) {
            String desc = attr(e, "content-desc");
            Rectangle r = e.getRect();
            if (desc.isEmpty() || r.getY() < top || r.getY() > top + 110) continue;
            if (desc.startsWith("Note") || desc.startsWith("Safe range") || desc.startsWith("Health Timeout")) continue;
            rows.computeIfAbsent(r.getY() / 10, k -> new ArrayList<>()).add(e);
        }
        List<String> lines = new ArrayList<>();
        for (List<WebElement> row : rows.values()) {
            row.sort((a, b) -> Integer.compare(a.getRect().getX(), b.getRect().getX()));
            List<String> parts = new ArrayList<>();
            for (WebElement e : row) parts.add(attr(e, "content-desc").trim());
            lines.add(String.join(" ", parts));
        }
        return lines;
    }

    public boolean isNumericKeypadShown() {
        return poll(5, () -> keyboardUtils.isKeyboardVisible() && keyboardShowsDigitKeys() && !keyboardShowsLetterKeys(),
                Boolean::booleanValue);
    }

    public void closeKeypad() {
        keyboardUtils.requireKeyboardClosed("leaving the keypad");
    }

    public boolean waitForKeypadClosed(int timeoutSecs) {
        return poll(timeoutSecs, () -> !keyboardUtils.isKeyboardVisible(), Boolean::booleanValue);
    }

    /** Range Type, the range fields under it and the reserved-range lines, all on screen; no drag if they already are. */
    private void revealRangeSection(int below) {
        closeKeyboard();
        if (!revealBlock(RANGE_TYPE, below)) throw new NoSuchElementException("The Health Range section is not on the form");
    }

    private void revealRangeSection() {
        revealRangeSection(RANGE_BLOCK_BELOW);
    }

    // ═══════════════════════════════════════════════════════════
    //  HEALTH TIMEOUT AND SELECT DURATION
    // ═══════════════════════════════════════════════════════════

    public boolean isTimeoutOn() {
        closeKeyboard();
        if (present(STOP_TRIGGER)) return true;   // Stop Trigger exists only while the toggle is on
        if (!revealBlock(TIMEOUT_TOGGLE, TIMEOUT_BELOW)) throw new NoSuchElementException("The Health Timeout toggle is not on the form");
        return present(STOP_TRIGGER);
    }

    public void setTimeout(boolean on) {
        if (isTimeoutOn() == on) throw new IllegalStateException("Health Timeout is already " + (on ? "on" : "off"));
        actionHelper.tapElementRealistic(required(TIMEOUT_TOGGLE, "the Health Timeout toggle", 3));
        boolean reached = on ? elementUtils.waitForPresence(STOP_TRIGGER, 5) : elementUtils.waitForAbsence(STOP_TRIGGER, 5);
        if (!reached) throw new IllegalStateException("Tapping Health Timeout did not switch it " + (on ? "on" : "off"));
    }

    public void openDuration() {
        tapField("Stop Trigger");
        if (!elementUtils.waitForPresence(DURATION, 6)) throw new IllegalStateException("Select Duration did not open");
    }

    public boolean isDurationOpen(int timeoutSecs) {
        return elementUtils.waitForPresence(DURATION, timeoutSecs);
    }

    public boolean waitForDurationClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(DURATION, timeoutSecs);
    }

    public String durationTitle() {
        String[] lines = attrOf(DURATION, "content-desc").split("\n");
        return lines.length > 1 ? lines[1].trim() : "";
    }

    public String wheel(String unit) {
        WebElement wheel = first(Locators.descriptionMatching("[0-9]+ " + unit));
        return wheel == null ? "" : attr(wheel, "content-desc");
    }

    public void setWheel(String unit, int target) {
        for (int attempt = 0; attempt < 80 && wheelValue(unit) != target; attempt++) {
            int current = wheelValue(unit);
            WebElement wheel = first(Locators.descriptionMatching("[0-9]+ " + unit));
            Rectangle r = wheel.getRect();
            int x = r.getX() + r.getWidth() / 2;
            int y = r.getY() + r.getHeight() / 2;
            // Up to 6 notches a drag at a speed that still stops dead on release: 3 a drag took 10 drags
            // and over a minute to reach 30 seconds.
            int notches = Math.max(-6, Math.min(6, target - current));
            driver.executeScript("mobile: dragGesture", Map.of("startX", x, "startY", y, "endX", x,
                    "endY", y - notches * 50, "speed", 300));
            poll(2, () -> wheelValue(unit), v -> v != current);
        }
        if (wheelValue(unit) != target) throw new IllegalStateException("The " + unit + " wheel stopped at " + wheel(unit) + ", not " + target);
    }

    public void closeDuration() {
        tapRealistic(DURATION_CLOSE, "Select Duration's X", 5);
        if (!waitForDurationClosed(5)) throw new IllegalStateException("Select Duration stayed open after its X");
    }

    public void saveDuration() {
        tapRealistic(DURATION_SAVE, "Select Duration's Save", 5);
    }

    private int wheelValue(String unit) {
        String text = wheel(unit);
        if (text.isEmpty()) throw new NoSuchElementException("Select Duration shows no " + unit + " wheel");
        return Integer.parseInt(text.split(" ")[0]);
    }

    // ═══════════════════════════════════════════════════════════
    //  DIGITAL STATUS
    // ═══════════════════════════════════════════════════════════

    public void openStatusSheet() {
        closeKeyboard();
        // The + sits on the label's row; the label is in FORM_ORDER, so this scrolls straight to it when it is off screen.
        if (!reveal(ADD_STATUS_LBL)) throw new NoSuchElementException("Add status and values is not on the form. On screen: " + labelsOnScreen());
        tapRealistic(ADD_STATUS, "Add status and values +", 8);
        if (!elementUtils.waitForPresence(STATUS_SHEET, 6)) throw new IllegalStateException("Add Status and Values did not open");
    }

    public boolean isStatusSheetOpen(int timeoutSecs) {
        return elementUtils.waitForPresence(STATUS_SHEET, timeoutSecs);
    }

    public boolean waitForStatusSheetClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(STATUS_SHEET, timeoutSecs);
    }

    public String statusHint(String name) {
        return attr(required(statusField(name), name, 5), "hint");
    }

    public String statusText(String name) {
        return attr(required(statusField(name), name, 5), "text");
    }

    public void typeStatus(String name, String value) {
        By locator = statusField(name);
        actionHelper.tapElementRealistic(required(locator, name, 5));
        WebElement field = required(locator, name, 5);
        keyboardUtils.clearField(field);
        if (!value.isEmpty()) required(locator, name, 5).sendKeys(value);
        closeKeyboard();
        String held = poll(3, () -> statusText(name), value::equals);
        if (!value.equals(held)) throw new IllegalStateException(name + " holds '" + held + "' after typing '" + value + "'");
    }

    public void tapStatusField(String name) {
        actionHelper.tapElementRealistic(required(statusField(name), name, 5));
    }

    public List<String> statusColors() {
        List<String> colors = new ArrayList<>();
        for (int i = 1; i <= 8; i++) {
            WebElement swatch = first(Locators.id(SWATCH + i));
            if (swatch == null) break;
            colors.add(attr(swatch, "content-desc"));
        }
        return colors;
    }

    public void pickColor(String color) {
        actionHelper.tapElementRealistic(swatch(color));
        elementUtils.waitForAbsence(COLOR_NOTE, 2);
    }

    public Map<String, Integer> colorLooks() {
        Map<String, Integer> looks = new LinkedHashMap<>();
        for (String color : statusColors()) looks.put(color, Arrays.hashCode(swatch(color).getScreenshotAs(OutputType.BYTES)));
        return looks;
    }

    public boolean isColorNoteShown() {
        return present(COLOR_NOTE);
    }

    public void clickStatusAdd() {
        closeKeyboard();
        tapRealistic(STATUS_ADD, "the status sheet's Add/Save button", 5);
    }

    public String statusAddCaption() {
        return attrOf(STATUS_ADD, "content-desc");
    }

    public void closeStatusSheet() {
        closeKeyboard();
        tapRealistic(STATUS_CLOSE, "the status sheet's X", 5);
        if (!waitForStatusSheetClosed(5)) throw new IllegalStateException("Add Status and Values stayed open after its X");
    }

    public void addStatus(String name, String value, String color) {
        openStatusSheet();
        typeStatus("Status Name", name);
        typeStatus("Status value", value);
        pickColor(color);
        clickStatusAdd();
        if (!waitForStatusSheetClosed(6)) {
            throw new IllegalStateException("Adding status " + value + " / " + name + " left the sheet open. On screen: " + labelsOnScreen());
        }
    }

    /**
     * The statuses in the order listed. Reads every row on screen, and drags the last one up only when it reaches
     * the bottom edge, the one place a further row can be hiding. The old loop looked for one row past the last
     * and scroll-searched the whole form for it, both ways, on every call.
     */
    public List<String> listedStatuses() {
        closeKeyboard();
        revealBlock(ADD_STATUS_LBL, STATUS_ROW * 2);
        Map<Integer, String> out = new TreeMap<>();
        for (int round = 0; round < 8; round++) {
            int before = out.size();
            WebElement last = null;
            int lastIndex = -1;
            for (WebElement e : findAll(STATUS_ITEMS)) {
                String id = attr(e, "resource-id").replace("addHealth_statusItem_", "");
                if (!id.matches("[0-9]+")) continue;
                int index = Integer.parseInt(id);
                out.putIfAbsent(index, attr(e, "content-desc").replace("\n", " / "));
                if (index > lastIndex) { lastIndex = index; last = e; }
            }
            if (last == null || (round > 0 && out.size() == before)) break;
            Rectangle r = last.getRect();
            if (r.getY() + r.getHeight() + STATUS_ROW <= formBottom()) break;   // room for one more, and none there
            int from = r.getY() + r.getHeight() / 2;
            fingerDragPixels(from, Math.max((int) (driver.manage().window().getSize().getHeight() * DRAG_HIGH), from - STATUS_ROW * 4));
            scrollPositionFingerprint();   // the round trip is the settle before the next look
        }
        return new ArrayList<>(out.values());
    }

    public void tapStatus(String shown) {
        int index = statusIndex(shown);
        tapRealistic(Locators.id("addHealth_statusItem_" + index), "status " + shown, 5);
        if (!isStatusSheetOpen(6)) throw new IllegalStateException("Tapping status " + shown + " did not open its sheet");
    }

    public void deleteStatus(String shown) {
        int index = statusIndex(shown);
        tapRealistic(Locators.id("addHealth_deleteStatusButton_" + index), "delete on status " + shown, 5);
        if (!elementUtils.waitForPresence(DELETE_POPUP, 5)) throw new IllegalStateException("Delete on status " + shown + " raised no confirmation");
    }

    public boolean isDeleteMessageShown(String message) {
        return elementUtils.waitForPresence(DELETE_POPUP, 3) && present(AppiumBy.accessibilityId(message));
    }

    public boolean waitForDeleteConfirmationClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(DELETE_POPUP, timeoutSecs);
    }

    public void closeDeleteConfirmation() {
        tapRealistic(DELETE_CLOSE, "the delete confirmation's X", 5);
        if (!elementUtils.waitForAbsence(DELETE_POPUP, 5)) throw new IllegalStateException("The delete confirmation stayed open after its X");
    }

    public void confirmDelete() {
        tapRealistic(DELETE_CONFIRM, "Delete on the confirmation", 5);
        if (!elementUtils.waitForAbsence(DELETE_POPUP, 5)) throw new IllegalStateException("The delete confirmation stayed open after Delete");
    }

    protected int statusIndex(String shown) {
        List<String> statuses = listedStatuses();
        int index = statuses.indexOf(shown);
        if (index < 0) throw new NoSuchElementException("No listed status '" + shown + "'. Listed: " + statuses);
        return index;
    }

    private static By statusField(String name) {
        return switch (name) {
            case "Status Name" -> STATUS_NAME;
            case "Status value" -> STATUS_VALUE;
            default -> throw new IllegalArgumentException("Unknown Status field: " + name);
        };
    }

    private WebElement swatch(String color) {
        for (int i = 1; i <= 8; i++) {
            WebElement swatch = first(Locators.id(SWATCH + i));
            if (swatch != null && attr(swatch, "content-desc").equals(color)) return swatch;
        }
        throw new NoSuchElementException("No Status Color '" + color + "'. Offered: " + statusColors());
    }

    // ═══════════════════════════════════════════════════════════
    //  MANUAL — REMINDER
    // ═══════════════════════════════════════════════════════════

    public void openReminder() {
        tapField("Set Reminder");
        if (!elementUtils.waitForPresence(REMINDER_POPUP, 6)) throw new IllegalStateException("Manual Health Reminder did not open");
    }

    public boolean isReminderOpen(int timeoutSecs) {
        return elementUtils.waitForPresence(REMINDER_POPUP, timeoutSecs);
    }

    public boolean waitForReminderClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(REMINDER_POPUP, timeoutSecs);
    }

    public List<String> reminderDays() {
        List<String> days = new ArrayList<>();
        for (int i = 1; i <= 7; i++) {
            WebElement chip = first(Locators.id(DAY_CHIP + i));
            if (chip != null) days.add(attr(chip, "content-desc"));
        }
        return days;
    }

    public void tapDay(String day) {
        String before = reminderSummary();
        int index = List.of("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").indexOf(day) + 1;
        if (index == 0) throw new IllegalArgumentException("Unknown day " + day);
        tapRealistic(Locators.id(DAY_CHIP + index), day, 5);
        // A settle, not a check: tapping the only selected day leaves the summary as it was (the app keeps the last
        // day), so the caller asserts the exact summary next - every day tap in the features is followed by one.
        poll(3, this::reminderSummary, now -> !now.equals(before));
    }

    public boolean summaryNamesDay(String day) {
        String summary = reminderSummary();
        int every = summary.indexOf("every");
        return every >= 0 && summary.substring(every).matches(".*\\b" + day + "\\b.*");
    }

    public String reminderSummary() {
        WebElement summary = first(SUMMARY);
        if (summary == null) scrollEitherWayUntilRendered(SUMMARY, 4);
        return squash(attrOf(SUMMARY, "content-desc"));
    }

    public boolean isAddSlotOffered() {
        return present(ADD_SLOT);
    }

    public void openSlotPopup() {
        tapRealistic(ADD_SLOT, "Add Time Slots +", 5);
        if (!elementUtils.waitForPresence(SLOT_POPUP, 5)) throw new IllegalStateException("Add Time Slot did not open");
    }

    public boolean isSlotPopupOpen(int timeoutSecs) {
        return elementUtils.waitForPresence(SLOT_POPUP, timeoutSecs);
    }

    public boolean waitForSlotPopupClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(SLOT_POPUP, timeoutSecs);
    }

    public boolean slotPopupOffersHourAndMinute() {
        return present(AppiumBy.accessibilityId("Hour")) && present(AppiumBy.accessibilityId("Minute"));
    }

    /** Saves a new time slot and proves it was added. */
    public void saveSlot() {
        int before = listedSlots().size();
        saveRepeatedSlot();
        int after = poll(3, () -> listedSlots().size(), n -> n > before);
        if (after <= before) throw new IllegalStateException("Saving the time slot listed no new slot: " + listedSlots());
    }

    /** Saves the slot the popup shows without proving a new one was added: the app ignores a repeated slot. */
    public void saveRepeatedSlot() {
        tapRealistic(SLOT_SAVE, "Add Time Slot's Save", 5);
        if (!elementUtils.waitForAbsence(SLOT_POPUP, 5)) throw new IllegalStateException("Add Time Slot stayed open after Save");
    }

    public List<String> listedSlots() {
        List<String> slots = new ArrayList<>();
        for (WebElement remover : findAll(SLOT_REMOVERS)) slots.add(attr(remover, "resource-id").replace("manualAlert_removeTimeSlotBtn_", ""));
        return slots;
    }

    public void removeSlot(String slot) {
        int before = listedSlots().size();
        tapRealistic(Locators.id("manualAlert_removeTimeSlotBtn_" + slot), "remove slot " + slot, 5);
        if (poll(4, () -> listedSlots().size(), n -> n < before) >= before) throw new IllegalStateException("Slot " + slot + " was not removed");
    }

    /**
     * Whether {@code label} - a value that appears under Set Machine Stop Trigger once it is on, such as Trigger to
     * HMI (Mins) - is absent from the reminder.
     *
     * Scroll-searching for a label that is not there dragged the popup down, to the top and down again; run166 lost
     * UiAutomator2 on one of those drags. The popup's last rows sit under the stop-trigger row, below its visible
     * area when Trigger to HMI is shown (health-45 dump), so ONE drag of that row up brings the popup's end on
     * screen. A popup with nothing below simply does not move. The drag runs down the middle of the popup, clear of
     * the toggle and the wheels on the right.
     */
    public boolean isReminderLabelAbsent(String label) {
        By locator = AppiumBy.accessibilityId(label);
        if (present(locator)) return false;
        Rectangle row = required(REMINDER_STOP, "Set Machine Stop Trigger", 5).getRect();
        int from = row.getY() + row.getHeight() / 2;
        fingerDragPixels(from, Math.max((int) (driver.manage().window().getSize().getHeight() * 0.30), from - 400));
        scrollPositionFingerprint();   // the round trip is the settle before the next look
        return poll(2, () -> !present(locator), Boolean::booleanValue);
    }

    public boolean isReminderLabelShown(String label) {
        By locator = AppiumBy.accessibilityId(label);
        return present(locator) || scrollEitherWayUntilRendered(locator, 4);
    }

    public String valueBeside(String label) {
        By labelLocator = AppiumBy.accessibilityId(label);
        if (!present(labelLocator)) scrollEitherWayUntilRendered(labelLocator, 4);
        WebElement anchor = first(labelLocator);
        if (anchor == null) return "";
        // A wheel also paints its neighbours (11 and 1 around a selected 12). Returning the first of them
        // in tree order read "1" for a wheel set to 12; the selected value is the one level with the label.
        int labelMiddle = middleY(anchor);
        return numbersNextTo(anchor).stream()
                .min(Comparator.comparingInt(number -> Math.abs(middleY(number) - labelMiddle)))
                .map(number -> attr(number, "content-desc"))
                .orElse("");
    }

    /** Every number painted beside {@code label} with its vertical distance from the label, for failure messages. */
    public String numbersBeside(String label) {
        WebElement anchor = first(AppiumBy.accessibilityId(label));
        if (anchor == null) return "label '" + label + "' not on screen";
        List<String> seen = new ArrayList<>();
        for (WebElement number : numbersNextTo(anchor)) {
            seen.add(attr(number, "content-desc") + "@" + (middleY(number) - middleY(anchor)));
        }
        return seen.toString();
    }

    /** The numbers painted right of {@code label} on its row: a wheel's selected value and the neighbours it shows. */
    private List<WebElement> numbersNextTo(WebElement label) {
        Rectangle a = label.getRect();
        List<WebElement> numbers = new ArrayList<>();
        for (WebElement number : findAll(Locators.descriptionMatching("[0-9]{1,2}"))) {
            Rectangle r = number.getRect();
            boolean rightOfLabel = r.getX() > a.getX() + a.getWidth();
            boolean onItsRow = r.getY() < a.getY() + a.getHeight() + 50 && r.getY() + r.getHeight() > a.getY() - 20;
            if (rightOfLabel && onItsRow) numbers.add(number);
        }
        return numbers;
    }

    private static int middleY(WebElement element) {
        Rectangle r = element.getRect();
        return r.getY() + r.getHeight() / 2;
    }

    public void turnReminderWheelToEnd(String label, boolean up) {
        if (!isReminderLabelShown(label)) throw new NoSuchElementException("'" + label + "' is not on the reminder");
        List<String> seen = new ArrayList<>();
        seen.add(valueBeside(label));
        for (int i = 0; i < 40; i++) {
            List<WebElement> numbers = numbersNextTo(required(AppiumBy.accessibilityId(label), label, 3));
            if (numbers.isEmpty()) throw new NoSuchElementException("No wheel beside '" + label + "'");
            WebElement value = numbers.get(numbers.size() - 1);
            Rectangle r = value.getRect();
            int x = r.getX() + r.getWidth() / 2;
            int y = r.getY() + r.getHeight() / 2;
            String before = attr(value, "content-desc");
            driver.executeScript("mobile: dragGesture", Map.of("startX", x, "startY", y, "endX", x,
                    "endY", up ? y - 200 : y + 200, "speed", 1500));
            String now = poll(2, () -> valueBeside(label), v -> !v.equals(before));
            seen.add(now);
            int n = seen.size();
            if (n >= 3 && seen.get(n - 1).equals(seen.get(n - 2)) && seen.get(n - 2).equals(seen.get(n - 3))) return;
        }
        throw new IllegalStateException("The wheel '" + label + "' never settled at an end: " + seen);
    }

    public void setReminderStop(boolean on) {
        if (!reveal(REMINDER_STOP)) throw new NoSuchElementException("Set Machine Stop Trigger is not on the reminder");
        tapRealistic(REMINDER_STOP, "Set Machine Stop Trigger", 5);
        boolean reached = on ? poll(4, () -> isReminderLabelShown("Trigger to HMI (Mins)"), Boolean::booleanValue)
                : poll(4, () -> !present(TRIGGER_TO_HMI), Boolean::booleanValue);
        if (!reached) throw new IllegalStateException("Set Machine Stop Trigger did not switch " + (on ? "on" : "off"));
    }

    public void submitReminder() {
        tapRealistic(REMINDER_SUBMIT, "the reminder's Submit", 5);
    }

    public void submitReminderAndWait() {
        submitReminder();
        if (!waitForReminderClosed(6)) throw new IllegalStateException("Manual Health Reminder stayed open after Submit: " + labelsOnScreen());
    }

    public void closeReminder() {
        tapRealistic(POPUP_CLOSE, "the reminder's X", 5);
        if (!waitForReminderClosed(5)) throw new IllegalStateException("Manual Health Reminder stayed open after its X");
    }

    // ═══════════════════════════════════════════════════════════
    //  MANUAL — USERS
    // ═══════════════════════════════════════════════════════════

    public void openUsers() {
        // It tapped without looking: after the uploads and a refused Submit the form stands at its bottom and the
        // + is two screens up (run162, "A complete Manual form without a user...").
        closeKeyboard();
        if (!reveal(ADD_USERS_LBL)) throw new NoSuchElementException("Add Users is not on the form. On screen: " + labelsOnScreen());
        tapRealistic(ADD_USERS, "Add Users +", 8);
        if (!elementUtils.waitForPresence(USERS_TITLE, 6)) throw new IllegalStateException("Select Users did not open");
    }

    public boolean isUsersOpen(int timeoutSecs) {
        return elementUtils.waitForPresence(USERS_TITLE, timeoutSecs);
    }

    public boolean waitForUsersClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(USERS_TITLE, timeoutSecs);
    }

    public String usersTitle() {
        return squash(attrOf(USERS_TITLE, "content-desc"));
    }

    public String usersSearchHint() {
        return attrOf(USERS_SEARCH, "hint");
    }

    public boolean isUsersSelectAllShown() {
        return present(USERS_SELECT_ALL);
    }

    public List<String> listedUsers() {
        List<String> users = new ArrayList<>();
        for (WebElement row : findAll(USER_ROWS)) users.add(squash(attr(row, "content-desc")));
        return users;
    }

    public boolean isUserTicked(String name) {
        for (WebElement row : findAll(USER_ROWS)) {
            if (!squash(attr(row, "content-desc")).equals(name)) continue;
            String id = attr(row, "resource-id").replace("healthUser_userRow_", "");
            return attrOf(Locators.id("healthUser_userCheckbox_" + id), "checked").equals("true");
        }
        throw new NoSuchElementException("Select Users does not list " + name + ". Listed: " + listedUsers());
    }

    public List<Boolean> userTicks() {
        List<Boolean> ticks = new ArrayList<>();
        for (WebElement box : findAll(USER_BOXES)) ticks.add(attr(box, "checked").equals("true"));
        return ticks;
    }

    public void searchUsers(String text) {
        WebElement search = required(USERS_SEARCH, "the Select Users search", 5);
        actionHelper.tapElementRealistic(search);
        search = required(USERS_SEARCH, "the Select Users search", 5);
        keyboardUtils.clearField(search);
        if (!text.isEmpty()) required(USERS_SEARCH, "the Select Users search", 5).sendKeys(text);
        closeKeyboard();
        poll(4, this::listedUsers, users -> users.stream().allMatch(u -> u.toLowerCase().contains(text.toLowerCase())));
    }

    public String tickFirstUser() {
        List<WebElement> rows = findAll(USER_ROWS);
        if (rows.isEmpty()) throw new IllegalStateException("Select Users lists no user to tick");
        String name = squash(attr(rows.get(0), "content-desc"));
        String id = attr(rows.get(0), "resource-id").replace("healthUser_userRow_", "");
        By box = Locators.id("healthUser_userCheckbox_" + id);
        actionHelper.tapElementRealistic(required(box, "the check box of " + name, 5));
        if (!poll(3, () -> attrOf(box, "checked").equals("true"), Boolean::booleanValue)) {
            throw new IllegalStateException("Ticking " + name + " did not tick its check box");
        }
        return name;
    }

    public void clickUsersSelectAll() {
        tapRealistic(USERS_SELECT_ALL, "Select All on Select Users", 5);
    }

    public void submitUsers() {
        tapUsersSubmit();
        if (!waitForUsersClosed(6)) throw new IllegalStateException("Select Users stayed open after Submit");
    }

    public void tapUsersSubmit() {
        tapRealistic(USERS_SUBMIT, "Submit on Select Users", 5);
    }

    public void dismissUsers() {
        WebElement title = required(USERS_TITLE, "the Select Users title", 5);
        int y = Math.max(statusBarHeight() + 40, title.getRect().getY() - 80);
        actionHelper.tapAtRealistic(driver.manage().window().getSize().getWidth() / 2, y);
        if (!waitForUsersClosed(6)) throw new IllegalStateException("Select Users stayed open after tapping above it");
    }

    public List<String> listedUserCards() {
        closeKeyboard();
        revealBlock(ADD_USERS_LBL, USER_CARD_BELOW);
        List<String> cards = new ArrayList<>();
        for (int step = 0; step < 4; step++) {
            int before = cards.size();
            for (WebElement card : findAll(USER_CARDS)) {
                String desc = squash(attr(card, "content-desc").replace("\n", " / "));
                if (!cards.contains(desc)) cards.add(desc);
            }
            if (present(RANGE_TYPE) || present(UPLOAD_PDF_LBL) || (step > 0 && cards.size() == before)) break;
            String position = scrollPositionFingerprint();
            scrollDownStep();
            if (scrollPositionFingerprint().equals(position)) break;
        }
        return cards;
    }

    public void removeUser(String name) {
        List<String> before = listedUserCards();
        revealBlock(ADD_USERS_LBL, USER_CARD_BELOW);
        for (WebElement card : findAll(USER_CARDS)) {
            if (!squash(attr(card, "content-desc").replace("\n", " / ")).contains(" / " + name + " / ")) continue;
            Rectangle c = card.getRect();
            for (WebElement remove : findAll(USER_REMOVERS)) {
                Rectangle r = remove.getRect();
                int middle = r.getY() + r.getHeight() / 2;
                if (middle >= c.getY() && middle <= c.getY() + c.getHeight()) {
                    actionHelper.tapElementRealistic(remove);
                    if (poll(5, () -> listedUserCards().size(), n -> n < before.size()) >= before.size()) {
                        throw new IllegalStateException("Removing " + name + " left the cards " + listedUserCards());
                    }
                    return;
                }
            }
            throw new NoSuchElementException("The card of " + name + " has no remove control");
        }
        throw new NoSuchElementException("No user card for " + name + ". Cards: " + before);
    }

    // ═══════════════════════════════════════════════════════════
    //  UPLOADS — PDF
    // ═══════════════════════════════════════════════════════════

    public boolean isUploadPdfMandatory() {
        return reveal(UPLOAD_PDF_LBL) && attrOf(UPLOAD_PDF_LBL, "content-desc").equals("Upload PDF *");
    }

    public void revealUploadPdf() {
        if (!reveal(PDF_BTN)) throw new NoSuchElementException("Upload PDF is not on the form");
    }

    public void tapUploadPdf() {
        closeKeyboard();
        if (!reveal(PDF_BTN)) throw new NoSuchElementException("Upload PDF is not on the form. On screen: " + labelsOnScreen());
        tapRealistic(PDF_BTN, "Upload PDF", 3);
    }

    /** True once the Files picker is up; from Android's photo picker (the A21s' gallery) it is reached by Browse. */
    public boolean didFilePickerOpen(int timeoutSecs) {
        boolean opened = poll(timeoutSecs, () -> {
            String pkg = String.valueOf(driver.getCurrentPackage());
            return pkg.contains(PICKER) || pkg.contains(PHOTO_PICKER);
        }, Boolean::booleanValue);
        if (!opened) return false;
        if (String.valueOf(driver.getCurrentPackage()).contains(PHOTO_PICKER)) openFilesPickerFromGallery();
        return waitForPackage(PICKER, 3);
    }

    public void uploadPdf(String fileName) {
        closeKeyboard();
        int before = uploadedPdfs().size();
        revealUploadPdf();
        tapUploadPdf();
        if (!waitForPackage(PICKER, 8)) throw new IllegalStateException("Upload PDF did not open the file picker. On screen: " + labelsOnScreen());
        pickFile(fileName);
        if (!waitForPackage(testBase.BaseClass.APP_PACKAGE, 10)) throw new IllegalStateException("The picker did not hand back to the app after choosing " + fileName);
        List<String> after = poll(8, this::uploadedPdfs, list -> list.size() > before);
        if (after.size() <= before || !after.contains(fileName)) {
            throw new IllegalStateException("Choosing " + fileName + " left Upload PDF listing " + after);
        }
    }

    public List<String> uploadedPdfs() {
        closeKeyboard();
        revealBlock(UPLOAD_PDF_LBL, PDF_BLOCK_BELOW);
        List<String> files = new ArrayList<>();
        for (WebElement row : findAll(PDF_ROWS)) files.add(attr(row, "content-desc"));
        return files;
    }

    public void removePdf(String fileName) {
        revealBlock(UPLOAD_PDF_LBL, PDF_BLOCK_BELOW);
        for (WebElement row : findAll(PDF_ROWS)) {
            if (attr(row, "content-desc").equals(fileName)) {
                String id = attr(row, "resource-id");
                int before = uploadedPdfs().size();
                tapRealistic(Locators.id(id + "_delete"), "delete on PDF " + fileName, 5);
                if (poll(5, () -> uploadedPdfs().size(), n -> n < before) >= before) {
                    throw new IllegalStateException("Deleting " + fileName + " left it listed");
                }
                return;
            }
        }
        throw new NoSuchElementException("No uploaded PDF " + fileName + ". Listed: " + uploadedPdfs());
    }

    // ═══════════════════════════════════════════════════════════
    //  UPLOADS — IMAGES AND CAMERA
    // ═══════════════════════════════════════════════════════════

    public boolean isUploadImageMandatory() {
        return reveal(UPLOAD_IMG_LBL) && attrOf(UPLOAD_IMG_LBL, "content-desc").equals("Upload Image *");
    }

    public String imageCounter() {
        closeKeyboard();
        reveal(IMAGE_COUNTER);
        return attrOf(IMAGE_COUNTER, "content-desc");
    }

    public int imageTileCount() {
        closeKeyboard();
        revealBlock(IMAGE_COUNTER, IMAGE_ROW_BELOW);
        return findAll(IMAGE_TILES).size();
    }

    public int waitForImageTiles(int count, int timeoutSecs) {
        return poll(timeoutSecs, this::imageTileCount, n -> n == count);
    }

    public boolean isAddImageOffered() {
        // Add Image sits in the tile row under the counter. Once that row is on screen its absence is the answer;
        // scroll-searching for a control that is gone dragged the form to both ends and back.
        closeKeyboard();
        revealBlock(IMAGE_COUNTER, IMAGE_ROW_BELOW);
        return present(IMAGE_ADD);
    }

    public void tapAddImage() {
        if (!reveal(IMAGE_ADD)) throw new NoSuchElementException("Add Image is not offered");
        tapRealistic(IMAGE_ADD, "Add Image", 3);
        if (!elementUtils.waitForPresence(GALLERY, 5)) throw new IllegalStateException("Add Image did not offer its source sheet");
    }

    public boolean imageSheetOffersBoth() {
        return attrOf(TAKE_PHOTO, "content-desc").equals("Take a Photo") && attrOf(GALLERY, "content-desc").equals("Choose from Gallery");
    }

    public void dismissImageSheet() {
        actionHelper.tapAtRealistic(driver.manage().window().getSize().getWidth() / 2, statusBarHeight() + 120);
        if (!elementUtils.waitForAbsence(GALLERY, 5)) throw new IllegalStateException("The image source sheet stayed open");
    }

    public boolean waitForImageSheetClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(GALLERY, timeoutSecs);
    }

    public void chooseImageSource(String option) {
        By source = switch (option) {
            case "Take a Photo" -> TAKE_PHOTO;
            case "Choose from Gallery" -> GALLERY;
            default -> throw new IllegalArgumentException("Unknown image source " + option);
        };
        tapRealistic(source, option, 3);
    }

    public void uploadImage(String fileName) {
        closeKeyboard();
        int before = imageTileCount();
        tapAddImage();
        chooseImageSource("Choose from Gallery");
        openFilesPickerFromGallery();
        pickInPicker(fileName);
        if (!isImageEditorShown(12)) throw new IllegalStateException("Choosing " + fileName + " did not open the image editor: " + labelsOnScreen());
        confirmImageEditor();
        if (waitForImageTiles(before + 1, 8) != before + 1) {
            throw new IllegalStateException("Uploading " + fileName + " left " + imageTileCount() + " images, expected " + (before + 1));
        }
    }

    private static final String PHOTO_PICKER = "com.google.android.providers.media.module";

    /**
     * "Choose from Gallery" opens the Files picker (documentsui) on the emulator, but Android's photo picker on the
     * Samsung A21s (sanity run, 26 Nov): a grid of photos named only by date ("Photo taken on 26 Nov 2026, ..."), so
     * a test file cannot be picked by its name there. The photo picker's menu (More options) offers Browse, which
     * opens the Files picker the upload picks from.
     */
    private void openFilesPickerFromGallery() {
        boolean opened = poll(8, () -> {
            String pkg = String.valueOf(driver.getCurrentPackage());
            return pkg.contains(PICKER) || pkg.contains(PHOTO_PICKER);
        }, Boolean::booleanValue);
        if (!opened) throw new IllegalStateException("Choose from Gallery did not open a picker. On screen: " + labelsOnScreen());
        if (String.valueOf(driver.getCurrentPackage()).contains(PICKER)) return;
        WebElement browse = null;
        // twice: on the emulator the first tap on More options once left the grid as it was (27 Nov)
        for (int attempt = 0; attempt < 2 && browse == null; attempt++) {
            WebElement more = elementUtils.waitForFirst(AppiumBy.androidUIAutomator(
                    "new UiSelector().packageName(\"" + PHOTO_PICKER + "\").description(\"More options\")"), 5);
            if (more == null) throw new IllegalStateException("Android's photo picker shows no More options menu to browse files from. On screen: " + labelsOnScreen());
            actionHelper.tapElementRealistic(more);
            browse = elementUtils.waitForFirst(AppiumBy.androidUIAutomator("new UiSelector().textStartsWith(\"Browse\")"), 5);
        }
        if (browse == null) throw new IllegalStateException("Android's photo picker menu offers no Browse. On screen: " + labelsOnScreen());
        actionHelper.tapElementRealistic(browse);
        if (!waitForPackage(PICKER, 8)) throw new IllegalStateException("Browse in the photo picker did not open the Files picker. On screen: " + labelsOnScreen());
    }

    public void pickInPicker(String fileName) {
        pickFile(fileName);
        if (!waitForPackage(testBase.BaseClass.APP_PACKAGE, 10)) throw new IllegalStateException("The picker did not hand back to the app after " + fileName);
    }

    public boolean isImageEditorShown(int timeoutSecs) {
        return waitForPackage(testBase.BaseClass.APP_PACKAGE, timeoutSecs) && poll(timeoutSecs, this::isEditorOpen, Boolean::booleanValue);
    }

    public void confirmImageEditor() {
        closeKeyboard();
        WebElement confirm = null;
        StringBuilder seen = new StringBuilder();
        for (WebElement button : findAll(BUTTONS)) {
            Rectangle r = button.getRect();
            seen.append(" | '").append(attr(button, "content-desc").replace("\n", "/")).append("' ").append(attr(button, "resource-id"))
                    .append(" [").append(r.getX()).append(',').append(r.getY()).append("][").append(r.getX() + r.getWidth()).append(',')
                    .append(r.getY() + r.getHeight()).append(']');
            if (attr(button, "content-desc").isEmpty() && r.getY() < 300 && (confirm == null || r.getX() > confirm.getRect().getX())) confirm = button;
        }
        // Build 1.0.25 (re-check of 27 Nov): the editor confirms with "Done (1)" at the bottom; its only unlabelled
        // button at the top is the back arrow, which drops the picked image
        for (WebElement button : findAll(BUTTONS)) {
            if (attr(button, "content-desc").startsWith("Done (")) confirm = button;
        }
        if (confirm == null || attr(confirm, "content-desc").isEmpty()) System.out.println("[Health] image editor buttons:" + seen);
        if (confirm == null) throw new NoSuchElementException("The image editor shows no confirm button");
        actionHelper.tapElementRealistic(confirm);
        if (!poll(12, () -> !isEditorOpen() && (present(UPLOAD_IMG_LBL) || present(FORM_BACK)), Boolean::booleanValue)) {
            throw new IllegalStateException("The image editor did not return to the form: " + labelsOnScreen());
        }
    }

    public void leaveImageEditor() {
        if (!isEditorOpen()) throw new IllegalStateException("The image editor is not open: " + labelsOnScreen());
        tapRealistic(EDITOR_BACK, "the image editor's back arrow", 5);
    }

    public boolean waitForEditorClosed(int timeoutSecs) {
        return poll(timeoutSecs, () -> !isEditorOpen() && present(FORM_BACK), Boolean::booleanValue);
    }

    public void removeFirstImage() {
        int before = imageTileCount();
        WebElement tile = findAll(IMAGE_TILES).isEmpty() ? null : findAll(IMAGE_TILES).get(0);
        if (tile == null) throw new NoSuchElementException("No uploaded image to remove");
        tapRealistic(Locators.id(attr(tile, "resource-id") + "_delete"), "the image's delete", 5);
        if (poll(5, this::imageTileCount, n -> n < before) >= before) throw new IllegalStateException("The image was not removed");
    }

    public boolean isCameraShown(int timeoutSecs) {
        return poll(timeoutSecs, () -> {
            WebElement allow = first(PERMISSION_ALLOW);
            if (allow != null) {
                System.out.println("[Health] Android asked for the camera permission — allowing it");
                actionHelper.tapElementRealistic(allow);
                return false;
            }
            return present(CAMERA_SHUTTER);
        }, Boolean::booleanValue);
    }

    /**
     * The camera publishes its Shutter before it can take a picture: run162's tap landed on a live preview and
     * nothing happened (screenshot: preview, shutter, no review). A tap is repeated only while the Shutter is
     * still there and no Done has come, so a second picture can never be taken — the review screen has no Shutter.
     */
    public void pressShutter() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            tapRealistic(CAMERA_SHUTTER, "the camera shutter", 5);
            if (elementUtils.waitForPresence(CAMERA_DONE, attempt == 3 ? 15 : 5)) return;
            if (!present(CAMERA_SHUTTER)) break;
        }
        throw new IllegalStateException("The camera offered no Done after the shutter. On screen: " + labelsOnScreen());
    }

    public boolean isCameraDoneShown(int timeoutSecs) {
        return elementUtils.waitForPresence(CAMERA_DONE, timeoutSecs);
    }

    public void acceptCameraPicture() {
        tapRealistic(CAMERA_DONE, "Done on the camera", 5);
        if (!waitForPackage(testBase.BaseClass.APP_PACKAGE, 10)) throw new IllegalStateException("The camera did not hand back to the app");
    }

    private boolean isEditorOpen() {
        // build 1.0.25's editor is "Edit Images (0 / 1)" with "Done (1)" (the emulator, 27 Nov)
        return present(EDITOR_CROP) || present(Locators.descriptionStartingWith("Edit Images ("))
                || (present(EDITOR_BACK) && !present(FORM_BACK) && !present(LIST_HEADER));
    }

    private boolean waitForPackage(String fragment, int timeoutSecs) {
        return poll(timeoutSecs, () -> String.valueOf(driver.getCurrentPackage()).contains(fragment), Boolean::booleanValue);
    }

    /**
     * A tap that the device stretches into a long press puts the picker into selection mode: the file is ticked,
     * the title reads "1 selected" and nothing goes back to the app until SELECT is tapped (run162, two
     * scenarios). Tapping SELECT is what a user does next; a picker that has already handed back costs nothing.
     */
    private void confirmIfSelectionMode() {
        if (waitForPackage(testBase.BaseClass.APP_PACKAGE, 3)) return;
        WebElement select = elementUtils.waitForFirst(PICKER_SELECT, 2);
        if (select != null) actionHelper.tapElementRealistic(select);
    }

    /** Types the file name into the Files picker's Search (its toolbar magnifier) and submits it. */
    private void searchPicker(String fileName) {
        WebElement search = elementUtils.firstOrNull(AppiumBy.androidUIAutomator(
                "new UiSelector().packageName(\"com.google.android.documentsui\").description(\"Search\")"));
        if (search == null) return;
        actionHelper.tapElementRealistic(search);
        WebElement box = elementUtils.waitForFirst(By.id("com.google.android.documentsui:id/search_src_text"), 5);
        if (box == null) return;
        box.sendKeys(fileName);
        driver.pressKey(new io.appium.java_client.android.nativekey.KeyEvent(io.appium.java_client.android.nativekey.AndroidKey.ENTER));
        System.out.println("[Health] " + fileName + " was not in the picker's Recent - searched the picker for it");
    }

    private void pickFile(String fileName) {
        By tile = AppiumBy.xpath("//*[@resource-id='com.google.android.documentsui:id/item_root'][.//*[@text='" + fileName + "']]"
                + " | //*[starts-with(@content-desc,'" + fileName + ",')]");
        Dimension screen = driver.manage().window().getSize();
        // A cold picker reports its package before it draws a single file; scrolling that blank
        // window found nothing and gave up while the list was still loading.
        if (!elementUtils.waitForPresence(PICKER_LIST, 20)) {
            throw new IllegalStateException("The file picker never drew its file list. Activity: " + driver.currentActivity());
        }
        // The picker opens on Recent, and newer files push the test files out of it (the emulator, 27 Nov: report
        // downloads and evidence PDFs filled Recent, health-doc-1.pdf of 2 Nov was not in it). Not in Recent: the
        // picker's own Search finds it by name.
        if (elementUtils.waitForFirst(tile, 2) == null) searchPicker(fileName);
        for (int scroll = 0; scroll < 8; scroll++) {
            WebElement found = elementUtils.waitForFirst(tile, 2);
            if (found != null) {
                Rectangle r = found.getRect();
                actionHelper.tapAtRealistic(r.getX() + r.getWidth() / 2, r.getY() + r.getHeight() / 2);
                confirmIfSelectionMode();
                return;
            }
            driver.executeScript("mobile: dragGesture", Map.of("startX", screen.getWidth() / 2, "startY", (int) (screen.getHeight() * 0.75),
                    "endX", screen.getWidth() / 2, "endY", (int) (screen.getHeight() * 0.35), "speed", 1500));
        }
        List<String> shown = new ArrayList<>();
        for (WebElement e : findAll(org.openqa.selenium.By.className("android.widget.TextView"))) {
            String text = attr(e, "text");
            if (!text.isEmpty() && shown.size() < 25) shown.add(text);
        }
        throw new NoSuchElementException("The file picker lists no " + fileName + " (is it in /sdcard/Download?). Activity "
                + driver.currentActivity() + " shows: " + shown);
    }

    // ═══════════════════════════════════════════════════════════
    //  BANNERS AND EXIT CONFIRMATION
    // ═══════════════════════════════════════════════════════════

    public boolean isBannerShown(String title, String message, int timeoutSecs) {
        return poll(timeoutSecs, () -> present(Locators.descriptionStartingWith(title))
                && (message == null || present(Locators.descriptionContaining(message))), Boolean::booleanValue);
    }

    public void dismissBanner(String title) {
        dismissToastMessage(title);
        if (!elementUtils.waitForAbsence(Locators.descriptionStartingWith(title), 5)) {
            throw new IllegalStateException("The '" + title + "' banner is still shown after dismissing it");
        }
    }

    public boolean waitForCreated(int timeoutSecs) {
        return isBannerShown("Success", "Record created successfully", timeoutSecs);
    }

    public boolean waitForUpdated(int timeoutSecs) {
        return isBannerShown("Success", "Record updated successfully", timeoutSecs);
    }

    public boolean isExitAlertDisplayed(int timeoutSecs) {
        return elementUtils.waitForPresence(EXIT_ALERT, timeoutSecs);
    }

    public boolean isExitAlertMessageShown() {
        return present(EXIT_TEXT);
    }

    public void confirmExit() {
        tapRealistic(EXIT_CONFIRM, "'Yes, Exit' on the Confirmation Alert", 5);
        if (!elementUtils.waitForAbsence(EXIT_ALERT, 8)) throw new IllegalStateException("The Confirmation Alert stayed open after 'Yes, Exit'");
    }

    public boolean waitForExitAlertClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(EXIT_ALERT, timeoutSecs);
    }

    public void closeExitAlert() {
        tapRealistic(EXIT_CLOSE, "the Confirmation Alert's X", 5);
        if (!elementUtils.waitForAbsence(EXIT_ALERT, 5)) throw new IllegalStateException("The Confirmation Alert stayed open after its X");
    }

    // ═══════════════════════════════════════════════════════════
    //  READ-BACK — THE WHOLE FORM IN ONE SWEEP
    // ═══════════════════════════════════════════════════════════

    /**
     * Everything the Add, Edit or View form holds, read in ONE pass from the end the form is at.
     *
     * Reading field by field went to the top first and back down again — before Submit the form sits at
     * its bottom, after the uploads — and every list reader repositioned on its own. This sweeps once,
     * up from the bottom or down from the top, and takes each value the first time it is on screen, so a
     * section that does not belong to the Data Source is simply never seen.
     */
    public SavedHealth readForm() {
        boolean upward = startSweep();
        Map<String, String> text = new LinkedHashMap<>();
        Map<String, String> drop = new LinkedHashMap<>();
        Map<String, String> range = new LinkedHashMap<>();
        Map<Integer, String> statuses = new TreeMap<>();
        List<String> users = new ArrayList<>();
        List<String> pdfs = new ArrayList<>();
        String[] counter = {null};
        // Health Name is the first value on the form and the image counter the last one read, so the sweep is
        // over once it has taken the one at its far end; dragging on to prove the end was reached is a wasted drag.
        sweep(upward, () -> collectVisible(upward, text, drop, range, statuses, users, pdfs, counter),
                () -> upward ? text.containsKey("Health Name") : counter[0] != null);
        if (!text.containsKey("Health Name")) throw new IllegalStateException("The sweep never reached Health Name: " + labelsOnScreen());
        // A Manual record's user cards can render after the rest of the form: run162 read none on View after an
        // abandoned Edit, while the record still had its user. Wait for them before taking "no users" as the answer.
        if (users.isEmpty() && "Manual".equals(drop.get("Data Source"))) {
            revealBlock(ADD_USERS_LBL, USER_CARD_BELOW);
            users.addAll(poll(5, this::userNamesOnScreen, names -> !names.isEmpty()));
        }
        int images = 0;
        if (counter[0] != null) {
            Matcher m = Pattern.compile("\\(([0-9]+)/2 Uploaded\\)").matcher(counter[0]);
            if (m.find()) images = Integer.parseInt(m.group(1));
        }
        return new SavedHealth(text.get("Health Name"), drop.getOrDefault("Data Source", ""), drop.getOrDefault("Machine Status", ""),
                drop.getOrDefault("Parameter Name", ""), drop.getOrDefault("UOM", ""), drop.getOrDefault("No of Decimal", ""),
                drop.getOrDefault("Range Type", ""), range, new ArrayList<>(statuses.values()),
                squash(text.getOrDefault("Set Reminder", "")), users, pdfs, images,
                text.getOrDefault("Description", ""), text.getOrDefault("Hardware Description", ""), text.getOrDefault("Stop Trigger", ""));
    }

    /**
     * Picks the way a one-pass sweep goes from where the form stands: up when it is at its bottom, otherwise
     * down from the top. The bottom is told by the image counter ("(N/2 Uploaded)", shown even at 0 on Add, Edit
     * and View), not by the "Upload Image" label: the label alone can sit at the screen's foot with the counter,
     * the last value a read-back takes, still below it.
     */
    protected boolean startSweep() {
        closeKeyboard();
        boolean upward = !present(NAME) && present(IMAGE_COUNTER);
        if (!upward && !present(NAME)) scrollFormToTop();
        return upward;
    }

    /**
     * Runs {@code onScreen} on the screen in view and on each screen after it, one drag at a time, until
     * {@code finished} holds or a drag no longer moves the form (its end). It never travels back.
     */
    protected void sweep(boolean upward, Runnable onScreen, BooleanSupplier finished) {
        onScreen.run();
        String position = scrollPositionFingerprint();
        for (int step = 0; step < 16 && !finished.getAsBoolean(); step++) {
            if (upward) scrollUpStep(); else scrollDownStep();
            String now = scrollPositionFingerprint();   // also the settle before the next look
            if (now.equals(position)) return;
            position = now;
            onScreen.run();
        }
    }

    private void collectVisible(boolean upward, Map<String, String> text, Map<String, String> drop, Map<String, String> range,
                                Map<Integer, String> statuses, List<String> users, List<String> pdfs, String[] counter) {
        for (Map.Entry<String, By> field : Map.of("Health Name", NAME, "Description", DESCRIPTION, "Hardware Description", HARDWARE,
                "Set Reminder", REMINDER, "Stop Trigger", STOP_TRIGGER).entrySet()) {
            if (text.containsKey(field.getKey())) continue;
            WebElement e = first(field.getValue());
            if (e != null) text.put(field.getKey(), attr(e, "text"));
        }
        for (String name : List.of("Data Source", "Machine Status", "Parameter Name", "UOM", "Range Type", "No of Decimal")) {
            if (drop.containsKey(name)) continue;
            WebElement e = first(dropdownLocator(name));
            if (e != null) drop.put(name, parseDropdown(e).value());
        }
        for (WebElement e : findAll(RANGE_INPUTS)) {
            String name = label(attr(e, "hint")).replace(" *", "").trim();
            if (!name.isEmpty() && !range.containsKey(name)) range.put(name, attr(e, "text"));
        }
        for (WebElement e : findAll(STATUS_ITEMS)) {
            String id = attr(e, "resource-id").replace("addHealth_statusItem_", "");
            if (id.matches("[0-9]+")) statuses.putIfAbsent(Integer.parseInt(id), attr(e, "content-desc").replace("\n", " / "));
        }
        addInScreenOrder(users, userNamesOnScreen(), upward);
        List<String> rows = new ArrayList<>();
        for (WebElement row : findAll(PDF_ROWS)) rows.add(attr(row, "content-desc"));
        addInScreenOrder(pdfs, rows, upward);
        if (counter[0] == null) {
            WebElement e = first(IMAGE_COUNTER);
            if (e != null) counter[0] = attr(e, "content-desc");
        }
    }

    /** Adds the items first seen on this screen in their on-screen order: before the rest when sweeping up. */
    /** The user names on the cards under Add Users that are on screen ("# USA0052 / name / phone" → name). */
    private List<String> userNamesOnScreen() {
        List<String> names = new ArrayList<>();
        for (WebElement card : findAll(USER_CARDS)) {
            String[] parts = squash(attr(card, "content-desc").replace("\n", " / ")).split(" / ");
            if (parts.length >= 2) names.add(parts[1].trim());
        }
        return names;
    }

    private static void addInScreenOrder(List<String> all, List<String> onScreen, boolean upward) {
        List<String> fresh = new ArrayList<>();
        for (String item : onScreen) if (!all.contains(item) && !fresh.contains(item)) fresh.add(item);
        if (upward) all.addAll(0, fresh);
        else all.addAll(fresh);
    }

    // ═══════════════════════════════════════════════════════════
    //  COMPOSITE — SETUP RECORDS AND THE TEST MACHINE
    // ═══════════════════════════════════════════════════════════

    public SavedHealth createRecord(String source) {
        return createRecord(source, false);
    }

    /**
     * Creates a complete {@code source} record from the open Health list and returns what it was saved with.
     * With {@code twoOfEach} it carries the maximum attachments: two PDFs and two images.
     */
    public SavedHealth createRecord(String source, boolean twoOfEach) {
        int countBefore = waitForHeaderCount(count -> count >= 0, 10);
        Draft draft = new Draft(source);
        clickAdd();
        typeField("Health Name", draft.name);
        typeField("Description", draft.description);
        typeField("Hardware Description", draft.hardware);
        select("Data Source", source);
        draft.machineStatus = dropdown("Machine Status").value();
        if (!source.equals("Digital Status")) chooseParameter(draft);
        switch (source) {
            case "Analog" -> fillAnalog(draft);
            case "Digital Duration", "Digital Counter" -> fillOneSidedRange(draft);
            case "Digital Meter" -> fillDigitalMeter(draft);
            case "Digital Status" -> fillDigitalStatus(draft);
            case "Manual" -> fillManual(draft);
            default -> throw new IllegalArgumentException("Unknown Data Source " + source);
        }
        attach(draft, twoOfEach ? 2 : 1);
        submitNewRecord(source, countBefore);
        return draft.toSaved();
    }

    private void chooseParameter(Draft draft) {
        draft.parameter = selectParameterWithUom();
        // Choosing a Parameter Name selects its first UOM by itself (probed 2026-10-15).
        draft.uom = dropdown("UOM").value();
        if (draft.uom.isEmpty()) throw new IllegalStateException(draft.parameter + " left UOM empty");
    }

    /** Analog: Running, 2 decimals, a Both range and a 2m 3s Health Timeout. */
    private void fillAnalog(Draft draft) {
        select("Machine Status", "Running");
        draft.machineStatus = "Running";
        select("No of Decimal", "2");
        draft.decimals = "2";
        draft.rangeType = "Both";
        typeRange(draft, "Safe Min", "10.5", "10.5");
        typeRange(draft, "Safe Max", "20.25", "20.25");
        typeRange(draft, "Critical Min", "5", "5.0");
        typeRange(draft, "Critical Max", "25", "25.0");
        setTimeout(true);
        openDuration();
        setWheel("hour", 0);
        setWheel("min", 2);
        setWheel("sec", 3);
        saveDuration();
        if (!waitForDurationClosed(5)) throw new IllegalStateException("Select Duration stayed open on Save");
        draft.stopTrigger = "2m 3s";
    }

    /** Digital Duration and Digital Counter: an upper limit only, in the one-sided Safe and Critical. */
    private void fillOneSidedRange(Draft draft) {
        draft.decimals = "0";
        draft.rangeType = "Upper Limit Only";
        typeRange(draft, "Safe", "40", "40");
        typeRange(draft, "Critical", "60", "60");
    }

    private void fillDigitalMeter(Draft draft) {
        select("No of Decimal", "3");
        draft.decimals = "3";
    }

    private void fillDigitalStatus(Draft draft) {
        addStatus("On", "1", "Green");
        addStatus("Off", "0", "Red");
        draft.statuses = List.of("1 / On", "0 / Off");
    }

    /** Manual: a reminder with one time slot, the first subscribed user, and a Both range. */
    private void fillManual(Draft draft) {
        openReminder();
        openSlotPopup();
        saveSlot();
        submitReminderAndWait();
        draft.reminder = squash(fieldText("Set Reminder"));
        openUsers();
        draft.users.add(tickFirstUser());
        submitUsers();
        draft.decimals = "0";
        draft.rangeType = "Both";
        typeRange(draft, "Safe Min", "10", "10");
        typeRange(draft, "Safe Max", "20", "20");
        typeRange(draft, "Critical Min", "5", "5");
        typeRange(draft, "Critical Max", "25", "25");
    }

    /** Types a range value and notes how View will show it ({@code shown}: with decimals a whole 5 reads "5.0"). */
    private void typeRange(Draft draft, String field, String typed, String shown) {
        typeField(field, typed);
        draft.values.put(field, shown);
    }

    /** Uploads {@code count} PDFs and {@code count} images (1 or 2: the app takes two of each). */
    private void attach(Draft draft, int count) {
        draft.pdfs = List.of("health-doc-1.pdf", "health-doc-2.pdf").subList(0, count);
        for (String pdf : draft.pdfs) uploadPdf(pdf);
        for (String image : List.of("health-img-1.jpg", "health-img-2.jpg").subList(0, count)) uploadImage(image);
        draft.images = count;
    }

    /** Submits and proves the record was created: the banner, the return to the list, and one more in its count. */
    private void submitNewRecord(String source, int countBefore) {
        clickSubmit();
        if (!waitForCreated(30)) throw new IllegalStateException("Setup could not create a " + source + " Health Parameter: " + labelsOnScreen());
        dismissBanner("Success");
        if (!isOnHealthListNow() && !elementUtils.waitForPresence(LIST_HEADER, 15)) {
            throw new IllegalStateException("Creating the " + source + " record did not return to the Health list");
        }
        // The count, not a scroll through a list that grows by dozens of rows a run, proves the row was added.
        int countAfter = waitForHeaderCount(count -> count == countBefore + 1, 10);
        if (countAfter != countBefore + 1) {
            throw new IllegalStateException("The Health list counts " + countAfter + " after creating a " + source
                    + " record, expected " + (countBefore + 1));
        }
    }

    public String createTestMachine() {
        MachineUserSubscriptionPage machines = new MachineUserSubscriptionPage(driver);
        String name = DataGenerator.randomHealthMachineName();
        machines.ensureModuleListReady();
        machines.clickAddButton();
        if (!machines.isAddScreenDisplayed()) throw new IllegalStateException("Add New Machine did not open for the Health test machine");
        machines.enterMachineName(name);
        machines.addNonOverlappingShifts(2);
        machines.selectLicenseType("Production");
        machines.clickSubmitButton();
        if (!machines.waitForReturnToList(25)) {
            throw new IllegalStateException("The Health test machine '" + name + "' was not saved: " + labelsOnScreen());
        }
        return name;
    }

    public int subscribeUsers(String machine, int extra) {
        MachineUserSubscriptionPage machines = new MachineUserSubscriptionPage(driver);
        searchMachine(machine);
        openActionMenusOf(machine);
        machines.clickUserSubscriptionOption();
        if (!machines.isUserSubscriptionPopupDisplayed()) throw new IllegalStateException("User Subscription did not open on " + machine);
        int target = 1 + extra;
        for (int round = 0; round < 3 && machines.countSubscribedUsers() < target; round++) {
            int missing = target - machines.countSubscribedUsers();
            machines.clickUserSubAddButton();
            if (!machines.isSelectUsersSheetDisplayed()) throw new IllegalStateException("Select Users did not open on " + machine);
            machines.selectMultipleUsers(missing);
            machines.clickSelectUsersSubmit();
            machines.waitForUserCountAtLeast(target, 10);
        }
        int subscribed = machines.countSubscribedUsers();
        if (subscribed < target) throw new IllegalStateException(machine + " lists " + subscribed + " users after three rounds, expected " + target);
        machines.clickUserSubscriptionSubmit();
        if (!machines.waitForUserSubscriptionPopupClosed(10)) throw new IllegalStateException("User Subscription stayed open after Submit");
        return subscribed;
    }

    // ═══════════════════════════════════════════════════════════
    //  SCROLLING AND REVEALING
    // ═══════════════════════════════════════════════════════════

    /**
     * Brings {@code locator} on screen, scrolling straight toward it.
     *
     * The shared helper scrolls DOWN first and only turns round at the bottom: a field above the screen
     * cost a trip to the bottom, back to the top and down again (67 s for Description once). The form's
     * fields are in a known order, so the direction is decided from the fields on screen now.
     */
    protected boolean reveal(By locator) {
        if (present(locator)) return true;
        int target = FORM_ORDER.indexOf(locator);
        if (target >= 0) {
            int topmost = -1;
            int bottommost = -1;
            for (int i = 0; i < FORM_ORDER.size(); i++) {
                if (!present(FORM_ORDER.get(i))) continue;
                if (topmost < 0) topmost = i;
                bottommost = i;
            }
            if (topmost >= 0 && (target < topmost || target > bottommost) && scrollToward(locator, target < topmost, 12)) return true;
        }
        return scrollEitherWayUntilRendered(locator, 12);
    }

    protected WebElement revealed(By locator, String what) {
        if (!reveal(locator)) throw new NoSuchElementException(what + " is not on the form. On screen: " + labelsOnScreen());
        return required(locator, what, 3);
    }

    /**
     * A field cut off by the form's bottom edge is in the tree with only a sliver of its box (Critical Min: 10 px on
     * the Samsung A21s, sanity run 26 Nov), so what is drawn inside it - the range prefix - lies outside that box.
     * Drags the field fully into view, taking the tallest field on screen as a field's full height.
     */
    protected WebElement fullyRevealed(By locator, String what) {
        WebElement field = revealed(locator, what);
        int full = 0;
        for (WebElement e : findAll(By.className("android.widget.EditText"))) full = Math.max(full, e.getRect().getHeight());
        int shown = field.getRect().getHeight();
        if (shown < full - 4) {
            revealBlock(locator, full - shown);
            field = required(locator, what, 3);
        }
        return field;
    }

    /**
     * Brings {@code anchor} on screen together with the {@code below} pixels under it, which hold what the caller
     * reads next: a section's rows, the reserved-range lines, the image tiles.
     *
     * Nothing is dragged when all of it is already on screen. A node cut off at the bottom edge is still in the
     * tree with its full text, so a partly shown row needs no scrolling to be read. When part of the block is
     * missing, the anchor itself is dragged up by that amount in one move. The old helper dragged any anchor in
     * the lower half up to a fixed line, even with everything it needed already in view.
     */
    protected boolean revealBlock(By anchor, int below) {
        if (!reveal(anchor)) return false;
        WebElement element = first(anchor);
        if (element == null) return false;
        Rectangle r = element.getRect();
        int missing = r.getY() + r.getHeight() + below - formBottom();
        if (missing <= 0) return true;
        int from = r.getY() + r.getHeight() / 2;
        // +40 covers the touch slop Flutter swallows before a drag starts moving the form.
        int to = Math.max((int) (driver.manage().window().getSize().getHeight() * DRAG_HIGH), from - Math.max(missing + 40, 120));
        if (from - to < 60) return true;   // the anchor is already as high as a drag can put it
        fingerDragPixels(from, to);
        scrollPositionFingerprint();   // the round trip is the settle before the next look
        return reveal(anchor);
    }

    /** Where the form's visible area ends: y 1380 on Add and Edit (the Submit bar is below it), lower on a View with no button. */
    private int formBottom() {
        WebElement scroller = first(FORM_SCROLLER);
        if (scroller != null) {
            Rectangle r = scroller.getRect();
            return r.getY() + r.getHeight();
        }
        return (int) (driver.manage().window().getSize().getHeight() * 0.86);
    }

    private boolean scrollToward(By locator, boolean up, int maxSteps) {
        String position = scrollPositionFingerprint();
        for (int step = 0; step < maxSteps; step++) {
            if (up) scrollUpStep(); else scrollDownStep();
            // Reading the position first is also the settle: a look taken the instant a drag returns misses rows still animating in.
            String now = scrollPositionFingerprint();
            if (present(locator)) return true;
            if (now.equals(position)) return false;
            position = now;
        }
        return false;
    }

    @Override
    protected void scrollDownStep() {
        fingerDrag(DRAG_LOW, DRAG_HIGH);
    }

    @Override
    protected void scrollUpStep() {
        fingerDrag(DRAG_UP_START, DRAG_LOW + 0.02);
    }

    private void fingerDrag(double from, double to) {
        int height = driver.manage().window().getSize().getHeight();
        fingerDragPixels((int) (height * from), (int) (height * to));
    }

    /** A vertical drag down the middle of the screen: no hold before it moves, and a pause before lifting so it cannot fling. */
    private void fingerDragPixels(int fromY, int toY) {
        int x = driver.manage().window().getSize().getWidth() / 2;
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        PointerInput.Origin screen = PointerInput.Origin.viewport();
        Sequence drag = new Sequence(finger, 1)
                .addAction(finger.createPointerMove(Duration.ZERO, screen, x, fromY))
                .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(finger.createPointerMove(Duration.ofMillis(350), screen, x, toY))
                .addAction(new Pause(finger, Duration.ofMillis(150)))
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(drag));
    }

    // ═══════════════════════════════════════════════════════════
    //  KEYBOARD
    // ═══════════════════════════════════════════════════════════

    /**
     * Called before almost every read on the form — ~30 times a scenario, nearly always with no keyboard
     * up. Asking the device (isKeyboardShown) cost ~0.4 s a time; the keyboard's keys are in the screen's
     * own tree whenever it is open, so looking for them answers the same question for a fraction of that.
     */
    protected void closeKeyboard() {
        if (!present(KEYBOARD_KEYS)) return;
        if (closeKeyboardByTappingTitle()) return;
        keyboardUtils.dismissKeyboardWithoutBack();
    }

    /**
     * The app writes the Reserved Range only from values typed with a keyboard. With none drawn (runs since 26 Nov)
     * it kept the OLD values after an edit, even for a field that had long lost the focus (emulator, 27 Nov:
     * "Reserved Range : 40 - 60 Hrs" after 45.5 and 65.5 were typed; a title tap after each field did not help), and
     * showed none after a one-sided range. With the device keyboard the same three scenarios passed. So every
     * scenario that types a range and reads the Reserved Range carries @devicekeyboard.
     */
    @Override
    protected void closeKeyboardBeforeReadBack(String about) {
        if (keyboardUtils.isKeyboardVisible() && closeKeyboardByTappingTitle()) return;
        keyboardUtils.requireKeyboardClosed(about);
    }

    /**
     * The field was on screen a moment ago, being typed into. The shared helper looks once with no wait and,
     * missing it while the form relays out after the keyboard went, scrolled DOWN to the bottom, back to the top
     * and down again. Wait for it where it is, and only if it really moved, scroll straight toward it.
     */
    @Override
    protected boolean revealAfterTyping(By locator) {
        return elementUtils.waitForPresence(locator, 2) || reveal(locator);
    }

    /**
     * The numeric keypad of the range fields ignores both "hide keyboard" and the IME's "done", so the
     * shared dismissal spent ~4 s on those two before tapping the screen's header — the one thing that
     * works. On a full-screen Health form the header goes first. Not under a sheet or popup: there the
     * header band is the scrim, and tapping it would close the sheet.
     */
    private boolean closeKeyboardByTappingTitle() {
        if (present(STATUS_SHEET) || present(REMINDER_POPUP) || present(SLOT_POPUP) || present(DURATION)
                || present(USERS_TITLE) || present(DISMISS) || present(EXIT_ALERT)) return false;
        WebElement title = null;
        for (String screen : List.of("Add New Health", "Edit Health", "View Health")) {
            title = first(AppiumBy.accessibilityId(screen));
            if (title != null) break;
        }
        if (title == null) return false;
        Rectangle r = title.getRect();
        actionHelper.tapAtRealistic(r.getX() + r.getWidth() / 2, r.getY() + r.getHeight() / 2);
        return poll(3, () -> !present(KEYBOARD_KEYS), Boolean::booleanValue);
    }

    // ═══════════════════════════════════════════════════════════
    //  ELEMENT AND TEXT HELPERS
    // ═══════════════════════════════════════════════════════════

    protected List<WebElement> findAll(By locator) {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(locator);
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    protected WebElement first(By locator) {
        List<WebElement> found = findAll(locator);
        return found.isEmpty() ? null : found.get(0);
    }

    protected boolean present(By locator) {
        return !findAll(locator).isEmpty();
    }

    protected WebElement required(By locator, String what, int timeoutSecs) {
        WebElement element = elementUtils.waitForFirst(locator, timeoutSecs);
        if (element == null) throw new NoSuchElementException(what + " not found (" + locator + "). On screen: " + labelsOnScreen());
        return element;
    }

    protected void tapRealistic(By locator, String what, int timeoutSecs) {
        actionHelper.tapElementRealistic(required(locator, what, timeoutSecs));
    }

    protected static String attr(WebElement element, String name) {
        try {
            String value = element.getAttribute(name);
            return value == null || value.equals("null") ? "" : value;
        } catch (StaleElementReferenceException | NoSuchElementException gone) {
            return "";
        }
    }

    protected String attrOf(By locator, String name) {
        WebElement element = first(locator);
        return element == null ? "" : attr(element, name);
    }

    protected <T> T poll(int timeoutSecs, Supplier<T> read, Predicate<T> done) {
        AtomicReference<T> seen = new AtomicReference<>(read.get());
        if (done.test(seen.get())) return seen.get();
        elementUtils.waitUntil("Health poll", timeoutSecs, ElementUtils.POLL_STD, d -> {
            T value = read.get();
            seen.set(value);
            return done.test(value) ? Boolean.TRUE : null;
        });
        return seen.get();
    }

    public String labelsOnScreen() {
        List<String> labels = new ArrayList<>();
        for (WebElement e : findAll(Locators.descriptionMatching(".+"))) {
            String d = attr(e, "content-desc");
            // 40, not 20: banners come last in the tree, and a 20-label cap cut off the very banner a failure was about.
            if (!d.isEmpty() && !d.contains("notification") && labels.size() < 40) labels.add(d.replace("\n", " / "));
        }
        return String.join(" | ", labels);
    }

    private static By fieldLocator(String name) {
        By locator = FIELDS.get(name);
        if (locator == null) throw new IllegalArgumentException("Unknown Health field: " + name);
        return locator;
    }

    private static By dropdownLocator(String name) {
        By locator = DROPDOWNS.get(name);
        if (locator == null) throw new IllegalArgumentException("Unknown Health dropdown: " + name);
        return locator;
    }

    private static Dropdown parseDropdown(WebElement element) {
        String desc = attr(element, "content-desc");
        String[] lines = desc.split("\n", 2);
        String[] lastSplit = splitError(lines[lines.length - 1]);
        String label = lines.length > 1 ? lines[0] : lastSplit[0];
        String value = lines.length > 1 ? lastSplit[0] : "";
        return new Dropdown(label, value.trim(), lastSplit[1], attr(element, "clickable").equals("true"));
    }

    private static String label(String hint) {
        return splitError(hint.split("\n")[0])[0].trim();
    }

    private static String[] splitError(String text) {
        Matcher m = ERROR_SUFFIX.matcher(text);
        return m.matches() ? new String[]{m.group(1), m.group(2)} : new String[]{text, ""};
    }

    private static String squash(String text) {
        return text.replace('\n', ' ').replaceAll("\\s+", " ").trim();
    }

    // ═══════════════════════════════════════════════════════════
    //  MODELS
    // ═══════════════════════════════════════════════════════════

    public record HealthRow(String id, String name, String status, String parameter, String uom, String dataSource) {

        static HealthRow parse(String desc) {
            if (desc == null) return null;
            List<String> lines = new ArrayList<>(Arrays.asList(desc.split("\n")));
            if (lines.size() < 5 || !lines.get(0).trim().matches("#HPA[0-9]+")) return null;
            Map<String, String> chips = new LinkedHashMap<>();
            int end = lines.size();
            while (end >= 2 && List.of("Parameter Name", "UOM", "Data Source").contains(lines.get(end - 1).trim())) {
                chips.put(lines.get(end - 1).trim(), lines.get(end - 2).trim());
                end -= 2;
            }
            if (!chips.containsKey("Data Source") || end < 3) return null;
            String status = lines.get(end - 1).trim();
            String name = String.join("\n", lines.subList(1, end - 1)).trim();
            return new HealthRow(lines.get(0).trim(), name, status,
                    chips.getOrDefault("Parameter Name", ""), chips.getOrDefault("UOM", ""), chips.get("Data Source"));
        }
    }

    public record Dropdown(String label, String value, String error, boolean enabled) {}

    public record SavedHealth(String name, String source, String machineStatus, String parameter, String uom,
                              String decimals, String rangeType, Map<String, String> values, List<String> statuses,
                              String reminder, List<String> users, List<String> pdfs, int images,
                              String description, String hardware, String stopTrigger) {

        public SavedHealth renamed(String newName) {
            return new SavedHealth(newName, source, machineStatus, parameter, uom, decimals, rangeType, values, statuses,
                    reminder, users, pdfs, images, description, hardware, stopTrigger);
        }

        public SavedHealth withParameter(String newParameter, String newUom) {
            return new SavedHealth(name, source, machineStatus, newParameter, newUom, decimals, rangeType, values, statuses,
                    reminder, users, pdfs, images, description, hardware, stopTrigger);
        }

        /**
         * What View Health shows once this form state is saved: the name trimmed, and a whole range
         * value written with ".0" when the record keeps decimals (5 with No of Decimal 2 reads "5.0").
         */
        public SavedHealth expectedAfterSave() {
            int places = decimals.isEmpty() ? 0 : Integer.parseInt(decimals);
            Map<String, String> shown = new LinkedHashMap<>();
            for (Map.Entry<String, String> value : values.entrySet()) {
                String v = value.getValue();
                shown.put(value.getKey(), places > 0 && !v.isEmpty() && !v.contains(".") ? v + ".0" : v);
            }
            return new SavedHealth(name.trim(), source, machineStatus, parameter, uom, decimals, rangeType, shown, statuses,
                    reminder, users, pdfs, images, description, hardware, stopTrigger);
        }
    }

    /** What a setup record is filled with, collected while {@link #createRecord} fills the form. */
    private static final class Draft {
        final String source;
        final String name = DataGenerator.randomHealthName();
        final String description;
        final String hardware;
        final Map<String, String> values = new LinkedHashMap<>();
        final List<String> users = new ArrayList<>();
        String machineStatus = "";
        String parameter = "";
        String uom = "";
        String decimals = "";
        String rangeType = "";
        String reminder = "";
        String stopTrigger = "";
        List<String> statuses = new ArrayList<>();
        List<String> pdfs = List.of();
        int images;

        Draft(String source) {
            this.source = source;
            this.description = "Desc " + source + " @#1";
            this.hardware = "HW " + source + " rev-2";
        }

        SavedHealth toSaved() {
            return new SavedHealth(name, source, machineStatus, parameter, uom, decimals, rangeType, values, statuses,
                    reminder, users, pdfs, images, description, hardware, stopTrigger);
        }
    }
}
