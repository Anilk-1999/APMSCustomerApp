package pageObject.configurations.productsetuptypes;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
import utilities.Locators;

import java.util.ArrayList;
import java.util.List;

/**
 * The Product Setup Types list and the Add / Edit / View form behind it.
 *
 * Every control carries a resource-id, read off the live screens on 2026-10-08. Two of them
 * decide how this page is written:
 *
 *   The form's fields and its close X report clickable=false and have no tappable child — the
 *   whole popup body is one clickable View — so they are tapped where they are painted.
 *
 *   Every list row shares the id productSetupWidget_card_, with no record suffix, so a record is
 *   found by the name in its content-desc and never by an index.
 */
public class ProductSetupTypeCreatePage extends pageObject.BasePage {

    public ProductSetupTypeCreatePage(AndroidDriver driver) { super(driver); }

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — LIST SCREEN
    // ═══════════════════════════════════════════════════════════

    /** A list row. Its content-desc reads "#STA0029 | name | Active | 01h 00m | Machine Output Timer | ...". */
    protected static final By ROWS = Locators.id("productSetupWidget_card_");

    protected static final By ROW_EDIT = Locators.id("productSetupWidget_card__edit");

    protected static final By ROW_DELETE = Locators.id("productSetupWidget_card__delete");

    protected static final By LIST_ADD = Locators.BOTTOM_BAR_ADD;

    protected static final By LIST_SEARCH = Locators.BOTTOM_BAR_SEARCH;

    protected static final By LIST_SORT = Locators.BOTTOM_BAR_SORT;

    protected static final By LIST_FILTER = Locators.BOTTOM_BAR_FILTER;

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — ADD / EDIT / VIEW FORM
    //  All three render the same ids; only the classes differ.
    // ═══════════════════════════════════════════════════════════

    protected static final By ADD_POPUP = Locators.descriptionContaining("Add Product Setup Type");

    protected static final By EDIT_POPUP = Locators.descriptionContaining("Edit Product Setup Type");

    protected static final By VIEW_POPUP = Locators.descriptionContaining("View Product Setup Type");

    protected static final By CLOSE_X = Locators.id("productSetupTitle_close");

    protected static final By PROFILE_IMAGE = Locators.id("addProductSetup_profileImage");

    protected static final By EDIT_IMAGE_BTN = Locators.id("addProductSetup_editProfileImageBtn");

    protected static final By NAME_INPUT = Locators.id("addProductSetup_nameField");

    protected static final By DESC_INPUT = Locators.id("addProductSetup_descriptionField");

    protected static final By MC_OUTPUT_TIMER = Locators.id("addProductSetup_mcOutputTimeField");

    protected static final By SETUP_TIMER = Locators.id("addProductSetup_productSetupTimeField");

    protected static final By SUBMIT_BTN = Locators.id("addProductSetup_submitBtn");

    /** The record id shown above the name on the Edit and View forms. */
    protected static final By RECORD_ID = Locators.descriptionStartingWith("#STA");

    protected static final By MC_OUTPUT_SECTION = Locators.descriptionContaining("Set machine runtime limit");

    protected static final By SETUP_TIMER_SECTION = Locators.descriptionContaining("Set a timer to define");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — SELECT DURATION PICKER
    //  The readout lives in the popup's own content-desc:
    //  "Select Duration\n00:00:00". The wheels are SeekBars whose
    //  content-desc carries the value they are showing.
    // ═══════════════════════════════════════════════════════════

    protected static final By DURATION_POPUP = Locators.descriptionContaining("Select Duration");

    protected static final By DURATION_CLOSE = Locators.id("timerSelector_closeBtn");

    protected static final By DURATION_SAVE = Locators.id("timerSelector_saveBtn");

    protected static final By DURATION_WHEELS = Locators.className("android.widget.SeekBar");

    protected static final By DURATION_MIN_ALERT =
            Locators.descriptionContaining("Duration should be at least 1 minute");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — ALERTS, ERRORS AND THE IMAGE SHEET
    // ═══════════════════════════════════════════════════════════

    protected static final By CONFIRMATION_ALERT = Locators.descriptionContaining("Confirmation Alert");

    protected static final By CONFIRMATION_MESSAGE =
            Locators.descriptionContaining("Are you sure you want to exit");

    protected static final By YES_EXIT = Locators.EXIT_CONFIRM;

    protected static final By REQUIRED_ERRORS = Locators.descriptionContaining("This field is required");

    protected static final By IMAGE_TAKE_PHOTO = Locators.id("imagePickerOptions_takePhotoBtn");

    protected static final By IMAGE_GALLERY = Locators.id("imagePickerOptions_galleryBtn");

    protected static final By SHEET_SCRIM = Locators.SCRIM_DISMISS;

    // ═══════════════════════════════════════════════════════════
    //  LIST SCREEN
    // ═══════════════════════════════════════════════════════════

    public boolean isAddButtonVisible()    { return elementUtils.isPresent(LIST_ADD); }

    public boolean isSearchControlVisible() { return elementUtils.isPresent(LIST_SEARCH); }

    public boolean isSortControlVisible()   { return elementUtils.isPresent(LIST_SORT); }

    public boolean isFilterControlVisible() { return elementUtils.isPresent(LIST_FILTER); }

    public void clickAddButton() {
        tapRequired(LIST_ADD, "the Add button on the Product Setup Types list");
        if (!elementUtils.waitForPresence(ADD_POPUP, 10)) {
            throw new IllegalStateException(
                    "The Add Product Setup Type popup did not open. On screen: " + visibleMessages());
        }
    }

    /** Every row's description, e.g. "#STA0029\nbdbsbbd\nActive\n01h 00m\nMachine Output Timer...". */
    public List<String> rowDescriptions() {
        List<String> rows = new ArrayList<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement row : driver.findElements(ROWS)) {
                String desc = attribute(row, "content-desc");
                if (!desc.isEmpty()) {
                    rows.add(desc);
                }
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return rows;
    }

    public int visibleRecordCount() { return rowDescriptions().size(); }

    /** The row whose name line equals {@code name}; rows share one id, so the name is the key. */
    public WebElement rowFor(String name) {
        elementUtils.disableImplicitWait();
        try {
            for (WebElement row : driver.findElements(ROWS)) {
                if (nameOf(attribute(row, "content-desc")).equals(name)) {
                    return row;
                }
            }
            return null;
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /** The name line of a row description: the id comes first, the name second. */
    public static String nameOf(String rowDescription) {
        String[] lines = rowDescription.split("\n");
        return lines.length > 1 ? lines[1].trim() : "";
    }

    /** The "#STA...." line of a row description. */
    public static String idOf(String rowDescription) {
        String[] lines = rowDescription.split("\n");
        return lines.length > 0 ? lines[0].trim() : "";
    }

    /**
     * The row for a record, waited for: a search's results arrive a moment after the step that
     * asked for them, so a single read reports a row that is on its way as missing.
     */
    public WebElement requireRow(String name, String why) {
        WebElement row = elementUtils.waitUntil("Product Setup Type row " + name, 12, d -> {
            try { return rowFor(name); } catch (Exception lookAgain) { return null; }
        });
        if (row == null) {
            throw new NoSuchElementException(
                    "No Product Setup Type named \"" + name + "\" is in the list, so it could not be "
                    + why + ". On screen: " + visibleMessages());
        }
        return row;
    }

    public boolean recordExists(String name) {
        searchUtils.searchRecord(name);
        boolean found = rowFor(name) != null;
        searchUtils.ensureSearchClosed();
        return found;
    }

    public void clickRecord(String name) {
        tapElementRealistic(requireRow(name, "opened"));
        if (!elementUtils.waitForPresence(VIEW_POPUP, 10)) {
            throw new IllegalStateException(
                    "Tapping \"" + name + "\" did not open the View popup. On screen: " + visibleMessages());
        }
    }

    public void swipeRecord(String name) {
        new utilities.SwipeHelper(driver).swipeRightToLeft(requireRow(name, "swiped"));
        if (!elementUtils.waitForPresence(ROW_EDIT, 8)) {
            throw new IllegalStateException(
                    "Swiping \"" + name + "\" revealed no row actions. On screen: " + visibleMessages());
        }
    }

    public void swipeRecordBack(String name) {
        new utilities.SwipeHelper(driver).swipeLeftToRight(requireRow(name, "swiped back"));
    }

    public boolean isDeleteOptionVisible() { return elementUtils.isPresent(ROW_DELETE); }

    public boolean areRowActionsHidden()   { return elementUtils.waitForAbsence(ROW_EDIT, 6); }

    // ═══════════════════════════════════════════════════════════
    //  THE FORM — FIELDS
    // ═══════════════════════════════════════════════════════════

    public boolean isAddPopupDisplayed()  { return elementUtils.waitForPresence(ADD_POPUP, 10); }

    public boolean isEditPopupDisplayed() { return elementUtils.waitForPresence(EDIT_POPUP, 10); }

    public boolean isViewPopupDisplayed() { return elementUtils.waitForPresence(VIEW_POPUP, 10); }

    public boolean waitForFormClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(ADD_POPUP, timeoutSecs)
            && elementUtils.waitForAbsence(EDIT_POPUP, timeoutSecs)
            && elementUtils.waitForAbsence(VIEW_POPUP, timeoutSecs);
    }

    public void enterName(String name)        { typeInto(NAME_INPUT, "Product Setup Name", name); }

    public void enterDescription(String text) { typeInto(DESC_INPUT, "Description", text); }

    public void clearNameField()              { typeInto(NAME_INPUT, "Product Setup Name", ""); }

    public void clearDescriptionField()       { typeInto(DESC_INPUT, "Description", ""); }

    /** A control on the open form: the title is drawn before the body, so an instant read misses it. */
    private boolean onForm(By control) { return elementUtils.waitForPresence(control, 8); }

    public boolean isNameFieldVisible()        { return onForm(NAME_INPUT); }

    public boolean isDescriptionFieldVisible() { return onForm(DESC_INPUT); }

    public boolean isMachineOutputTimerVisible() { return onForm(MC_OUTPUT_TIMER); }

    public boolean isSetupTimerVisible()         { return onForm(SETUP_TIMER); }

    public boolean isMachineOutputSectionVisible() { return onForm(MC_OUTPUT_SECTION); }

    public boolean isSetupTimerSectionVisible()    { return onForm(SETUP_TIMER_SECTION); }

    /** The id is painted a beat after the popup's title, so an instant read misses it. */
    public boolean isRecordIdVisible()  { return elementUtils.waitForPresence(RECORD_ID, 8); }

    public String recordIdText()        { return readNode(RECORD_ID, "the record id"); }

    public String nameValue()           { return readNode(NAME_INPUT, "Product Setup Name"); }

    public String descriptionValue()    { return readNode(DESC_INPUT, "Description"); }

    public String machineOutputTimerValue() { return readNode(MC_OUTPUT_TIMER, "Machine Output Timer"); }

    public String setupTimerValue()         { return readNode(SETUP_TIMER, "Product Setup Timer"); }

    /** A field's value: the app puts it in text, and in content-desc on the read-only screen. */
    private String readNode(By locator, String label) {
        WebElement node = elementUtils.waitForFirst(locator, 8);
        if (node == null) {
            throw new NoSuchElementException(
                    "The " + label + " field is not on screen. On screen: " + visibleMessages());
        }
        String shown = attribute(node, "text");
        return shown.isEmpty() ? attribute(node, "content-desc") : shown;
    }

    /** A field is mandatory when the app puts an asterisk on its hint. */
    public boolean isFieldMandatory(By locator, String label) {
        WebElement node = elementUtils.waitForFirst(locator, 8);
        if (node == null) {
            throw new NoSuchElementException(
                    "The " + label + " field is not on screen, so its hint cannot be read.");
        }
        String hint = attribute(node, "hint");
        if (hint.isEmpty()) {
            throw new IllegalStateException(
                    "The " + label + " field carries no hint, so whether it is mandatory cannot be read.");
        }
        return hint.contains("*");
    }

    public boolean isNameMandatory()        { return isFieldMandatory(NAME_INPUT, "Product Setup Name"); }

    public boolean isDescriptionMandatory() { return isFieldMandatory(DESC_INPUT, "Description"); }

    public boolean isMachineOutputTimerMandatory() { return isFieldMandatory(MC_OUTPUT_TIMER, "Machine Output Timer"); }

    public boolean isSetupTimerMandatory()         { return isFieldMandatory(SETUP_TIMER, "Product Setup Timer"); }

    /** Editable on Add and Edit, where the field is an EditText; a View on the read-only screen. */
    public boolean isFieldEditable(By locator, String label) {
        WebElement node = elementUtils.waitForFirst(locator, 8);
        if (node == null) {
            throw new NoSuchElementException(
                    "The " + label + " field is not on screen. On screen: " + visibleMessages());
        }
        return "android.widget.EditText".equals(attribute(node, "class"));
    }

    public boolean isNameEditable()        { return isFieldEditable(NAME_INPUT, "Product Setup Name"); }

    public boolean isDescriptionEditable() { return isFieldEditable(DESC_INPUT, "Description"); }

    /** An attribute, with Appium's missing-value spellings flattened to "". */
    protected String attribute(WebElement node, String name) {
        try {
            String value = node.getAttribute(name);
            if (value == null || value.trim().isEmpty() || "null".equals(value.trim())) {
                return "";
            }
            return value.trim();
        } catch (Exception stale) {
            return "";
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  THE FORM — ACTIONS
    // ═══════════════════════════════════════════════════════════

    /**
     * Taps a control where the app paints it: the form's fields, close X and Submit all report
     * clickable=false with no tappable child, so a "clickable" lookup finds nothing.
     */
    protected void tapPainted(By locator, String what) {
        WebElement node = elementUtils.waitForFirst(locator, 10);
        if (node == null) {
            throw new NoSuchElementException(
                    "No " + what + " on screen, so it was never tapped. On screen: " + visibleMessages());
        }
        org.openqa.selenium.Rectangle box = elementUtils.waitForSettledRect(node, 2);
        if (box == null) box = node.getRect();   // every read failed: let the stale node say why
        tapAtRealistic(box.getX() + box.getWidth() / 2, box.getY() + box.getHeight() / 2);
    }

    public void tapMachineOutputTimer() { tapPainted(MC_OUTPUT_TIMER, "Machine Output Timer field"); }

    public void tapSetupTimer()         { tapPainted(SETUP_TIMER, "Product Setup Timer field"); }

    public void clickSubmit() {
        new utilities.KeyboardUtils(driver).hideKeyboardOnly();
        tapPainted(SUBMIT_BTN, "Submit button");
    }

    /**
     * Three taps on the same spot, to prove a double tap creates one record. The position is taken
     * ONCE: re-finding the button between taps races the popup closing and throws instead.
     */
    public void clickSubmitMultipleTimes() {
        new utilities.KeyboardUtils(driver).hideKeyboardOnly();
        WebElement submit = elementUtils.waitForFirst(SUBMIT_BTN, 10);
        if (submit == null) {
            throw new NoSuchElementException(
                    "No Submit button on the form. On screen: " + visibleMessages());
        }
        Point at = submit.getLocation();
        Dimension box = submit.getSize();
        int x = at.getX() + box.getWidth() / 2;
        int y = at.getY() + box.getHeight() / 2;
        for (int i = 0; i < 3; i++) {
            tapAt(x, y);
        }
    }

    public boolean isSubmitVisible() { return elementUtils.isPresent(SUBMIT_BTN); }

    /**
     * Add and Edit share the action button's id; its LABEL says which form this is — "Submit" on
     * Add, "Save" on Edit — so the label is what tells them apart.
     */
    public boolean isSaveButtonVisible() { return elementUtils.isPresentByAccessibility("Save"); }

    public boolean isSubmitButtonLabelled() { return elementUtils.isPresentByAccessibility("Submit"); }

    public By machineOutputTimerLocator() { return MC_OUTPUT_TIMER; }

    public By setupTimerLocator()         { return SETUP_TIMER; }

    public By descriptionLocator()        { return DESC_INPUT; }

    /** Picks the first image the gallery offers, for the scenarios tagged {@code @realdevice}. */
    public void chooseImageFromGallery(String nameFragment) {
        tapRequired(IMAGE_GALLERY, "the \"Choose from Gallery\" option");
        WebElement firstImage = elementUtils.waitForFirst(
                AppiumBy.androidUIAutomator("new UiSelector().className(\"android.widget.ImageView\").clickable(true)"), 15);
        if (firstImage == null) {
            throw new NoSuchElementException(
                    "The gallery offered no image to choose. On screen: " + visibleMessages());
        }
        tapElementRealistic(firstImage);
    }

    public void clickClose() {
        new utilities.KeyboardUtils(driver).hideKeyboardOnly();
        // The title and its X are drawn before the body; the dialog then grows and the X moves up
        // (Edit form: y 403 -> 269). A tap before the body is in lands on the dialog, not the X.
        onForm(NAME_INPUT);
        tapPainted(CLOSE_X, "popup close X");
    }

    public boolean isImageEditPencilVisible() { return elementUtils.isPresent(EDIT_IMAGE_BTN); }

    public boolean isProfileImageVisible()    { return onForm(PROFILE_IMAGE); }

    public void clickImageEditPencil() {
        tapPainted(EDIT_IMAGE_BTN, "the avatar's edit pencil");
        if (!elementUtils.waitForPresence(IMAGE_TAKE_PHOTO, 8)) {
            throw new IllegalStateException(
                    "The image picker sheet did not open. On screen: " + visibleMessages());
        }
    }

    public boolean isImageSheetDisplayed() { return elementUtils.isPresent(IMAGE_TAKE_PHOTO); }

    public boolean isImageSheetClosed()    { return elementUtils.waitForAbsence(IMAGE_TAKE_PHOTO, 8); }

    public boolean isTakePhotoVisible()    { return elementUtils.isPresent(IMAGE_TAKE_PHOTO); }

    public boolean isChooseFromGalleryVisible() { return elementUtils.isPresent(IMAGE_GALLERY); }

    public void dismissImageSheet() {
        dismissBottomSheet();
        if (!isImageSheetClosed()) {
            throw new IllegalStateException("The image picker sheet is still open after being dismissed.");
        }
    }

    /**
     * Leaves a bottom sheet by tapping the scrim ABOVE it: the scrim covers the whole screen, so
     * only the strip above the sheet dismisses anything — its centre lands ON the sheet.
     */
    public void dismissBottomSheet() {
        WebElement scrim = elementUtils.firstOrNull(SHEET_SCRIM);
        if (scrim == null) {
            return;
        }
        int sheetTop = topOfOpenSheet();
        int tapY = Math.max(sheetTop / 2, (int) (screenSize().getHeight() * 0.1));
        tapAt(screenSize().getWidth() / 2, tapY);
    }

    /** The y of the highest sheet-like panel on screen, or the screen's mid-point if none shows. */
    private int topOfOpenSheet() {
        int highest = screenSize().getHeight() / 2;
        elementUtils.disableImplicitWait();
        try {
            for (By sheet : List.of(IMAGE_TAKE_PHOTO, Locators.descriptionContaining("Select Machines"),
                                    Locators.descriptionContaining("Action Menus"))) {
                for (WebElement node : driver.findElements(sheet)) {
                    highest = Math.min(highest, node.getLocation().getY());
                }
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return highest;
    }

    // ═══════════════════════════════════════════════════════════
    //  SELECT DURATION PICKER
    // ═══════════════════════════════════════════════════════════

    public boolean isDurationPickerDisplayed() { return elementUtils.waitForPresence(DURATION_POPUP, 10); }

    public boolean isDurationPickerClosed()    { return elementUtils.waitForAbsence(DURATION_POPUP, 10); }

    public boolean areDurationWheelsVisible()  { return durationWheels().size() == 3; }

    public boolean isDurationSaveVisible()     { return elementUtils.isPresent(DURATION_SAVE); }

    public boolean isDurationCloseVisible()    { return elementUtils.isPresent(DURATION_CLOSE); }

    public void clickDurationSave()  { tapPainted(DURATION_SAVE, "the duration picker's Save button"); }

    /**
     * Closes the picker with its X, after the too-short-duration banner has gone: while that
     * banner is up the app swallows the first tap on the X.
     */
    public void clickDurationClose() {
        elementUtils.waitForAbsence(DURATION_MIN_ALERT, 8);
        tapPainted(DURATION_CLOSE, "the duration picker's close X");
        if (!isDurationPickerClosed()) {
            tapPainted(DURATION_CLOSE, "the duration picker's close X");
        }
        if (!isDurationPickerClosed()) {
            throw new IllegalStateException(
                    "The Select Duration popup is still open after its X was tapped. On screen: "
                    + visibleMessages());
        }
    }

    /**
     * The readout under the wheels, which the app keeps in the popup's own description:
     * "Select Duration\n00:00:00".
     */
    public String durationReadout() {
        WebElement popup = elementUtils.waitForFirst(DURATION_POPUP, 8);
        if (popup == null) {
            throw new NoSuchElementException("The Select Duration popup is not open.");
        }
        String desc = attribute(popup, "content-desc");
        for (String line : desc.split("\n")) {
            if (line.trim().matches("\\d{2}:\\d{2}:\\d{2}")) {
                return line.trim();
            }
        }
        throw new IllegalStateException(
                "The Select Duration popup shows no readout. Its description is: "
                + desc.replace("\n", " | "));
    }

    private List<WebElement> durationWheels() {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(DURATION_WHEELS);
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /** The hour, minute and second wheels, left to right. */
    private WebElement wheel(int index) {
        List<WebElement> wheels = durationWheels();
        if (wheels.size() < 3) {
            throw new IllegalStateException(
                    "The duration picker shows " + wheels.size() + " wheels, not three. On screen: "
                    + visibleMessages());
        }
        wheels.sort((a, b) -> Integer.compare(a.getLocation().getX(), b.getLocation().getX()));
        return wheels.get(index);
    }

    /** What a wheel is showing, as a number: its description reads "0 hour", "5 min", "30 sec". */
    private int wheelValue(WebElement wheel) {
        String desc = attribute(wheel, "content-desc");
        java.util.regex.Matcher digits = java.util.regex.Pattern.compile("(\\d+)").matcher(desc);
        if (!digits.find()) {
            throw new IllegalStateException("A duration wheel reads \"" + desc + "\", which is not a value.");
        }
        return Integer.parseInt(digits.group(1));
    }

    /**
     * Turns one wheel to {@code wanted}, one value per drag.
     *
     * These are drum pickers with momentum: the shared drag at 2500 px/s flings past the target,
     * so this one runs at 300 px/s, where the wheel follows the finger and one item's height
     * moves it exactly one place. Dragging UP brings the next value into the selection box, and
     * the value is read back after every drag — a drag that changes nothing is reported rather
     * than looped over.
     */
    private void setWheel(int index, int wanted, String label) {
        int itemPixels = measureItemHeight(index, label);
        for (int guard = 0; guard < 80; guard++) {
            int value = wheelValue(wheel(index));
            if (value == wanted) {
                return;
            }
            dragWheelSlowly(index, value < wanted, itemPixels);
            if (wheelValue(wheel(index)) == value) {
                throw new IllegalStateException(
                        "The " + label + " wheel still reads " + value + " after being dragged"
                        + " one item's height, so it is not taking the gesture.");
            }
        }
        throw new IllegalStateException(
                "The " + label + " wheel stopped at " + wheelValue(wheel(index)) + " instead of "
                + wanted + " within eighty steps.");
    }

    /**
     * One item's height in pixels, measured by dragging and counting what moved.
     *
     * Measured rather than assumed: a third of the wheel's height was a guess that moved it two
     * places at a time on this build.
     */
    private int measureItemHeight(int index, String label) {
        int probe  = Math.max(40, wheel(index).getSize().getHeight() / 4);
        int before = wheelValue(wheel(index));
        dragWheelSlowly(index, true, probe);
        int moved = Math.abs(wheelValue(wheel(index)) - before);
        if (moved == 0) {
            throw new IllegalStateException(
                    "The " + label + " wheel did not move when it was dragged " + probe
                    + " pixels, so no duration can be set on it.");
        }
        return Math.max(20, probe / moved);
    }

    /** One slow drag of {@code pixels}, up to count forwards or down to count back. */
    private void dragWheelSlowly(int index, boolean forwards, int pixels) {
        WebElement current = wheel(index);
        Point at = current.getLocation();
        Dimension box = current.getSize();
        int centreX = at.getX() + box.getWidth() / 2;
        int centreY = at.getY() + box.getHeight() / 2;
        int from = forwards ? centreY + pixels / 2 : centreY - pixels / 2;
        int to   = forwards ? centreY - pixels / 2 : centreY + pixels / 2;
        java.util.Map<String, Object> drag = new java.util.HashMap<>();
        drag.put("startX", centreX);
        drag.put("startY", from);
        drag.put("endX", centreX);
        drag.put("endY", to);
        drag.put("speed", WHEEL_DRAG_SPEED);
        driver.executeScript("mobile: dragGesture", drag);
    }

    /** Slow enough that the wheel follows the finger instead of flinging past it. */
    private static final int WHEEL_DRAG_SPEED = 300;

    /** Sets all three wheels and proves the readout agrees before the caller saves. */
    public void setDuration(int hours, int minutes, int seconds) {
        if (!isDurationPickerDisplayed()) {
            throw new IllegalStateException("The Select Duration popup is not open.");
        }
        setWheel(0, hours, "hour");
        setWheel(1, minutes, "minute");
        setWheel(2, seconds, "second");
        String wanted = String.format("%02d:%02d:%02d", hours, minutes, seconds);
        if (!durationReadout().equals(wanted)) {
            throw new IllegalStateException(
                    "The wheels were set to " + wanted + " but the readout shows "
                    + durationReadout() + ".");
        }
    }

    /** How the form shows a saved duration: "1h", "2m", "19s", "1h 30m". */
    public static String formatDuration(int hours, int minutes, int seconds) {
        StringBuilder shown = new StringBuilder();
        if (hours > 0)   shown.append(hours).append("h ");
        if (minutes > 0) shown.append(minutes).append("m ");
        if (seconds > 0) shown.append(seconds).append("s");
        return shown.toString().trim();
    }

    public boolean isDurationMinAlertDisplayed() { return elementUtils.waitForPresence(DURATION_MIN_ALERT, 8); }

    public boolean isDurationMinAlertAbsent()    { return elementUtils.waitForAbsence(DURATION_MIN_ALERT, 5); }

    // ═══════════════════════════════════════════════════════════
    //  ALERTS AND VALIDATION
    // ═══════════════════════════════════════════════════════════

    public boolean isConfirmationAlertDisplayed() { return elementUtils.waitForPresence(CONFIRMATION_ALERT, 8); }

    public boolean isConfirmationAlertAbsent()    { return elementUtils.waitForAbsence(CONFIRMATION_ALERT, 6); }

    public boolean isConfirmationMessageShown()   { return elementUtils.isPresent(CONFIRMATION_MESSAGE); }

    public boolean isYesExitVisible()             { return elementUtils.isPresent(YES_EXIT); }

    public void clickYesExit() {
        tapRequired(YES_EXIT, "the \"Yes, Exit\" button");
        if (!isConfirmationAlertAbsent()) {
            throw new IllegalStateException("The Confirmation Alert is still up after Yes, Exit.");
        }
    }

    /** The alert's own X, which leaves the form and its changes alone. */
    public void dismissConfirmationAlert() {
        WebElement alert = elementUtils.waitForFirst(CONFIRMATION_ALERT, 8);
        if (alert == null) {
            throw new NoSuchElementException("No Confirmation Alert is on screen to dismiss.");
        }
        Point at = alert.getLocation();
        Dimension box = alert.getSize();
        // The X sits at the right end of the alert's title bar.
        tapAtRealistic(at.getX() + box.getWidth() - box.getHeight() / 2,
                       at.getY() + box.getHeight() / 2);
        if (!isConfirmationAlertAbsent()) {
            throw new IllegalStateException("The Confirmation Alert is still up after its X was tapped.");
        }
    }

    /**
     * Whether the field shows its "This field is required" message. The messages carry no id and
     * read alike, so the field's own is the one painted INSIDE its box — a name field at
     * [53,484]-[668,612] holds its message at [81,584]-[285,612], the box having grown to fit it.
     */
    public boolean requiredErrorUnder(By fieldLocator, String label) {
        WebElement field = elementUtils.waitForFirst(fieldLocator, 8);
        if (field == null) {
            throw new NoSuchElementException(
                    "The " + label + " field is not on screen, so its error cannot be placed."
                    + " On screen: " + visibleMessages());
        }
        int fieldTop    = field.getLocation().getY();
        int fieldBottom = fieldTop + field.getSize().getHeight();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement error : driver.findElements(REQUIRED_ERRORS)) {
                int errorTop    = error.getLocation().getY();
                int errorBottom = errorTop + error.getSize().getHeight();
                if (errorTop >= fieldTop && errorBottom <= fieldBottom) {
                    return true;
                }
            }
            return false;
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    public boolean nameRequiredErrorShown()  { return requiredErrorUnder(NAME_INPUT, "Product Setup Name"); }

    public boolean machineOutputTimerRequiredErrorShown() {
        return requiredErrorUnder(MC_OUTPUT_TIMER, "Machine Output Timer");
    }

    public boolean setupTimerRequiredErrorShown() {
        return requiredErrorUnder(SETUP_TIMER, "Product Setup Timer");
    }

    // ═══════════════════════════════════════════════════════════
    //  CREATING A RECORD, FOR SCENARIOS THAT NEED ONE
    // ═══════════════════════════════════════════════════════════

    /**
     * The list screen itself, on show even when a search has filtered every row away. A ROW is the
     * wrong signal: after a rename the search box still holds the OLD name, so a good save lands
     * on an empty list.
     */
    protected static final By LIST_SCREEN =
            Locators.descriptionContaining("All Product Setup Types In This Unit");

    public boolean waitForCreateSuccess(int timeoutSecs) {
        return elementUtils.waitForAbsence(ADD_POPUP, timeoutSecs)
            && elementUtils.waitForPresence(LIST_SCREEN, 10);
    }

    public boolean waitForUpdateSuccess(int timeoutSecs) {
        return elementUtils.waitForAbsence(EDIT_POPUP, timeoutSecs)
            && elementUtils.waitForPresence(LIST_SCREEN, 10);
    }

    /** Creates a record with the mandatory fields and returns the name it was given. */
    public String createRecord() {
        return createRecord(utilities.DataGenerator.randomProductSetupName(), null, 2, 5);
    }

    /**
     * Creates a record and returns its name.
     *
     * @param description may be null to leave the optional field empty
     * @param outputMinutes minutes for the Machine Output Timer, at least one
     * @param setupMinutes  minutes for the Product Setup Timer, at least one
     */
    public String createRecord(String name, String description, int outputMinutes, int setupMinutes) {
        searchUtils.ensureSearchClosed();
        clickAddButton();
        enterName(name);
        if (description != null) {
            enterDescription(description);
        }
        tapMachineOutputTimer();
        setDuration(0, outputMinutes, 0);
        clickDurationSave();
        if (!isDurationPickerClosed()) {
            throw new IllegalStateException("The duration picker stayed open after Save.");
        }
        tapSetupTimer();
        setDuration(0, setupMinutes, 0);
        clickDurationSave();
        if (!isDurationPickerClosed()) {
            throw new IllegalStateException("The duration picker stayed open after Save.");
        }
        clickSubmit();
        if (!waitForCreateSuccess(30)) {
            throw new IllegalStateException(
                    "The Product Setup Type was not created. On screen: " + visibleMessages());
        }
        return name;
    }

    // ═══════════════════════════════════════════════════════════
    //  SEARCH
    // ═══════════════════════════════════════════════════════════

    public void searchRecord(String name)  { searchUtils.searchRecord(name); }

    public void enterSearchText(String text) { searchUtils.typeSearchText(text); }

    public boolean isSearchFieldDisplayed() { return searchUtils.isSearchBarOpen(); }

    public String searchFieldText()         { return searchUtils.searchText(); }

    public boolean waitForReturnToList(int timeoutSecs) {
        return elementUtils.waitForPresence(utilities.Locators.BOTTOM_BAR_SEARCH, timeoutSecs);
    }
}
