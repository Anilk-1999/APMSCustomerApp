package pageObject.configurations.shifts;

import utilities.Locators;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import pageObject.BasePage;
import utilities.DataGenerator;
import utilities.ElementUtils;

public class ShiftCreatePage extends pageObject.BasePage {

    public ShiftCreatePage(AndroidDriver driver) { super(driver); }

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — POPUP HEADERS
    // ═══════════════════════════════════════════════════════════

    protected static final By ADD_POPUP = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"Add New Shift\")");
    protected static final By EDIT_POPUP = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"Edit Shift\")");
    protected static final By VIEW_POPUP = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"View Shift\")");

    protected static final By CLOSE_X     = Locators.id("popupTitleShift_close");
    protected static final By CLOSE_X_ANY = Locators.id("popupTitleShift_close");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — LIST SCREEN
    // ═══════════════════════════════════════════════════════════

    protected static final By ADD_BTN_ID    = Locators.id("shiftPage_addBtn");
    protected static final By SEARCH_BTN_ID = Locators.id("shiftPage_searchBtn");
    protected static final By SORT_BTN_ID   = Locators.id("shiftPage_sortBtn");
    protected static final By FILTER_BTN_ID = Locators.id("shiftPage_filterBtn");

    protected static final String ROW_PREFIX = "shiftWidget_shiftCard_";
    protected static final By ROW_ANY    = Locators.idMatching(ROW_PREFIX + "[^_]+");
    protected static final By ROW_EDIT   = Locators.idMatching(ROW_PREFIX + ".*_edit");
    protected static final By ROW_DELETE = Locators.idMatching(ROW_PREFIX + ".*_delete");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — ADD SHIFT FIELDS
    // ═══════════════════════════════════════════════════════════

    protected static final String NAME_ID       = "addNewShift_shiftNameField";
    protected static final String START_ID      = "addNewShift_shiftStartField";
    protected static final String END_ID        = "addNewShift_shiftEndField";
    protected static final String DURATION_ID   = "addNewShift_shiftHoursField";
    protected static final String WORK_HOURS_ID = "addNewShift_workHoursField";

    protected static final By NAME_INPUT = Locators.id(NAME_ID);
    protected static final By NAME_ANY   = NAME_INPUT;

    protected static final By SHIFT_START_FIELD = Locators.id(START_ID);
    protected static final By SHIFT_END_FIELD   = Locators.id(END_ID);

    protected static final By SHIFT_DURATION_ANY = Locators.id(DURATION_ID);
    protected static final By WORK_HOURS_ANY     = Locators.id(WORK_HOURS_ID);

    protected static final By SUBMIT_BTN     = Locators.id("addNewShift_submitBtn");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — TIME PICKER ("Start Time" / "End Time" popup)
    // ═══════════════════════════════════════════════════════════

    protected static final By START_TIME_PICKER = Locators.description("Start Time");
    protected static final By END_TIME_PICKER   = Locators.description("End Time");

    protected static final By SHIFT_PICKER_SAVE     = Locators.id("addNewShift_saveTimeBtn");
    protected static final By PICKER_SAVE_LABEL     = AppiumBy.accessibilityId("Save");
    protected static final By PICKER_SPINNERS       = Locators.idMatching("timeRangePicker_.*");
    protected static final By TIME_PICKER_CLOSE     = Locators.id("popupTitleShift_close");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — SHIFT BREAKS / ADD BREAK SHEET
    // ═══════════════════════════════════════════════════════════

    protected static final By SHIFT_BREAKS_LABEL = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"Shift Breaks\")");
    protected static final By SHIFT_BREAKS_ADD = Locators.id("addNewShift_addBreakBtn");

    protected static final By ADD_BREAK_SHEET = Locators.id("customAddBreak_breakNameField");
    protected static final By BREAK_NAME_INPUT     = Locators.id("customAddBreak_breakNameField");
    protected static final By BREAK_START_FIELD    = Locators.id("customAddBreak_breakStartField");
    protected static final By BREAK_END_FIELD      = Locators.id("customAddBreak_breakEndField");
    protected static final By BREAK_DURATION_FIELD = Locators.id("customAddBreak_breakDurationField");
    protected static final By BREAK_SUBMIT_BTN     = Locators.id("customAddBreak_submitBtn");
    protected static final By BREAK_ROWS = Locators.idMatching("addNewShift_breakItem_[0-9]+");
    protected static final By BREAK_DELETE_ICONS =
            Locators.idMatching("addNewShift_deleteBreakBtn_[0-9]+");
    protected static final By ANY_BREAK_NODE = Locators.idMatching("(?i).*break.*");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — READ-ONLY / STATUS / VALIDATION
    // ═══════════════════════════════════════════════════════════

    protected static final By SHIFT_ID_FIELD = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionStartsWith(\"#SHA\")");
    protected static final By STATUS_BUTTON = io.appium.java_client.AppiumBy.androidUIAutomator("new UiSelector().className(\"android.view.View\").descriptionMatches(\"Active|Inactive\")");
    protected static final By STATUS_CONFIRM_CLOSE = AppiumBy.xpath(
            "//android.view.View[@content-desc='Status Update']//android.widget.Button[not(@content-desc)]");
    protected static final By YES_EXIT   = Locators.EXIT_CONFIRM;
    protected static final By YES_CHANGE = AppiumBy.accessibilityId("Yes, Change");
    protected static final By EDIT_BTN = ROW_EDIT;

    protected static final By DELETE_BTN = utilities.Locators.classWithDescription("android.widget.Button", "Delete");
    protected static final By DELETE_CONFIRMATION_POPUP = AppiumBy.xpath(
            "//*[contains(@content-desc,'Delete Confirmation') or contains(@text,'Delete Confirmation') "
            + "or contains(@content-desc,'Are you sure') or contains(@text,'Are you sure')]");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — SORT / FILTER POPUPS
    // ═══════════════════════════════════════════════════════════

    protected static final By SORT_APPLY   = Locators.id("shiftSort_applyBtn");
    protected static final By FILTER_APPLY = Locators.FILTER_APPLY;
    protected static final By FILTER_CHIPS = Locators.idMatching("filterWidget_filterChip_.*");

    protected static final java.util.Map<String, String> SORT_KEY_BY_LABEL = java.util.Map.of(
            "Id", "shift_gid",
            "Name", "shift_name",
            "Status", "status");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — VALIDATION
    // ═══════════════════════════════════════════════════════════

    protected static final String REQUIRED_SUFFIX = "This field is required";

    protected static final By ANY_REQUIRED_ERROR = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"This field is required\")");
    protected static final By ANY_REQUIRED_ERROR_TEXT = AppiumBy.androidUIAutomator(
            "new UiSelector().textContains(\"This field is required\")");
    protected static final By GENERIC_VALIDATION_ERROR = AppiumBy.androidUIAutomator(
            "new UiSelector().textMatches(\"(?i).*(required|invalid).*\")");
    protected static final By GENERIC_VALIDATION_ERROR_DESC = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\"(?i).*(required|invalid).*\")");

    // ═══════════════════════════════════════════════════════════
    //  LIST SCREEN
    // ═══════════════════════════════════════════════════════════

    public void clickAddButton()            { tapRequired(ADD_BTN_ID, "the Shifts list Add button"); }
    public boolean isAddButtonVisible()     { return elementUtils.isPresent(ADD_BTN_ID); }
    public boolean isSortControlVisible()   { return elementUtils.isPresent(SORT_BTN_ID); }
    public boolean isFilterControlVisible() { return elementUtils.isPresent(FILTER_BTN_ID); }
    public boolean isSearchControlVisible() { return elementUtils.isPresent(SEARCH_BTN_ID); }

    public WebElement getRecordByName(String name) { return searchUtils.getRecordByName(name); }

    protected WebElement requireRecord(String name) {
        keyboardUtils.dismissKeyboardWithoutBack();
        WebElement el = getRecordByName(name);
        if (el == null) {
            throw new RuntimeException("Shift record not found in list: " + name);
        }
        return el;
    }

    public void swipeRecordByName(String name) {
        swipeRightToLeft(requireRecord(name));
    }

    public void clickRecordByName(String name) {
        tapElementRealistic(requireRecord(name));
    }

    public void swipeRecordRightToLeft(WebElement element) {
        keyboardUtils.dismissKeyboardWithoutBack();
        swipeRightToLeft(element);
    }

    public void longPressRecord(String name) { longPress(requireRecord(name)); }

    public void partialSwipeOnRecord(String name) {
        WebElement row = requireRecord(name);
        org.openqa.selenium.Rectangle box = row.getRect();
        int y = box.getY() + box.getHeight() / 2;
        int startX = box.getX() + (int) (box.getWidth() * 0.85);
        int endX = startX - (int) (box.getWidth() * 0.20);
        dragFromTo(startX, y, endX, y);
    }

    public boolean isDeleteActionRevealed() { return elementUtils.waitForPresence(ROW_DELETE, 5); }

    public boolean isStatusVisible() { return elementUtils.waitForPresence(STATUS_BUTTON, 8); }
    public boolean isEditButtonVisible() { return elementUtils.waitForPresence(ROW_EDIT, 5); }
    public void clickEditButton() {
        tapRequired(EDIT_BTN, "the row's Edit button");
    }

    // ═══════════════════════════════════════════════════════════
    //  SORT / FILTER POPUPS
    // ═══════════════════════════════════════════════════════════

    public void openSortPopup()   { tapRequired(SORT_BTN_ID, "the Sort button"); }
    public void openFilterPopup() { tapRequired(FILTER_BTN_ID, "the Filter button"); }

    public boolean isSortPopupDisplayed()   { return elementUtils.waitForPresence(SORT_APPLY, 8); }
    public boolean isFilterPopupDisplayed() { return elementUtils.waitForPresence(FILTER_APPLY, 8); }

    public void applySort() {
        tapRequired(SORT_APPLY, "the Sort popup's Apply button");
        waitForRowsOnList();
    }

    public void applyFilter() {
        tapRequired(FILTER_APPLY, "the Filter popup's Apply button");
        waitForRowsOnList();
    }

    protected void waitForRowsOnList() {
        if (!elementUtils.waitUntilTrue("Shifts rows after Sort/Filter", 10,
                () -> driver.findElements(CLOSE_X_ANY).isEmpty() && !driver.findElements(ROW_ANY).isEmpty())) {
            throw new RuntimeException("The Shifts list did not come back with any rows after "
                    + "applying the Sort/Filter choice.");
        }
    }

    public void closePopupByX() { tapRequired(CLOSE_X, "the popup's close button"); }

    public boolean isSortOptionAvailable(String label) {
        return elementUtils.isPresent(Locators.id("sortWidget_option_" + sortKey(label)));
    }

    public void chooseSort(String label, String direction) {
        String button = "asc".equalsIgnoreCase(direction) ? "ascBtn" : "descBtn";
        tapRequired(Locators.id("sortWidget_" + button + "_" + sortKey(label)),
                "the " + direction + " button for Sort option '" + label + "'");
    }

    protected String sortKey(String label) {
        String key = SORT_KEY_BY_LABEL.get(label);
        if (key == null) {
            throw new IllegalArgumentException("The Shifts Sort popup has no option called '" + label
                    + "'. It offers: " + SORT_KEY_BY_LABEL.keySet());
        }
        return key;
    }

    public List<String> filterChipLabels() {
        elementUtils.waitForPresence(FILTER_CHIPS, 8);
        List<String> labels = new java.util.ArrayList<>();
        for (WebElement chip : driver.findElements(FILTER_CHIPS)) {
            String desc = chip.getAttribute("content-desc");
            if (desc != null && !desc.isBlank()) labels.add(desc.trim());
        }
        return labels;
    }

    public void tapFilterChip(String label) {
        elementUtils.waitForPresence(FILTER_CHIPS, 8);
        for (WebElement chip : driver.findElements(FILTER_CHIPS)) {
            if (label.equalsIgnoreCase(String.valueOf(chip.getAttribute("content-desc")).trim())) {
                tapElementRealistic(chip);
                return;
            }
        }
        throw new RuntimeException("The Filter popup has no '" + label + "' chip. It offers: "
                + filterChipLabels());
    }

    // ══════════════════════════════════════════════════════════════
    //  LIST SCREEN — READING THE ROWS
    // ══════════════════════════════════════════════════════════════

    public List<String> statusOnEachRow() {
        List<String> statuses = new java.util.ArrayList<>();
        for (WebElement row : driver.findElements(ROW_ANY)) {
            String desc = row.getAttribute("content-desc");
            if (desc == null) continue;
            for (String line : desc.split("\n")) {
                String trimmed = line.trim();
                if ("Active".equalsIgnoreCase(trimmed) || "Inactive".equalsIgnoreCase(trimmed)) {
                    statuses.add(trimmed);
                    break;
                }
            }
        }
        return statuses;
    }

    public List<String> namesOnEachRow() {
        List<String> names = new java.util.ArrayList<>();
        for (WebElement row : driver.findElements(ROW_ANY)) {
            try {
                String desc = row.getAttribute("content-desc");
                if (desc == null) continue;
                String[] lines = desc.split("\n");
                if (lines.length >= 2) names.add(lines[1].trim());
            } catch (RuntimeException repainted) {
            }
        }
        return names;
    }
    public int rowsNamed(String name) {
        int count = 0;
        for (String rendered : namesOnEachRow()) {
            if (rendered.equals(name)) count++;
        }
        return count;
    }

    /**
     * rowsNamed once the search has filtered the list. searchRecord returns when the term is in
     * the field, before the list filters, so an immediate read sees the unfiltered list and counts
     * 0 (qa.52 sanity, 2026-11-02: 0 counted, the failure screenshot showed the row once).
     */
    public int searchedRowsNamed(String name) {
        elementUtils.waitUntilTrue("a Shift row named " + name, 15, () -> rowsNamed(name) > 0);
        return rowsNamed(name);
    }

    public List<String> idsOnEachRow() {
        List<String> ids = new java.util.ArrayList<>();
        for (WebElement row : driver.findElements(ROW_ANY)) {
            try {
                String desc = row.getAttribute("content-desc");
                if (desc == null) continue;
                String first = desc.split("\n")[0].trim();
                if (first.startsWith("#")) ids.add(first);
            } catch (RuntimeException repainted) {
            }
        }
        return ids;
    }

    public int renderedRowCount() { return driver.findElements(ROW_ANY).size(); }

    // ═══════════════════════════════════════════════════════════
    //  SEARCH HELPERS
    // ═══════════════════════════════════════════════════════════

    public void tapSearchInput()              { searchUtils.tapSearchInput(); }
    public void clearSearchField()            { searchUtils.clearSearch(); }
    public void enterSearchText(String text)  { searchUtils.typeSearchText(text); }
    public void searchRecord(String name)     { searchUtils.searchRecord(name); }
    public void exitSearch()                  { searchUtils.ensureSearchClosed(); }

    // ═══════════════════════════════════════════════════════════
    //  POPUP — FIELD INPUT
    // ═══════════════════════════════════════════════════════════

    public void enterShiftName(String name) {
        typeInto(NAME_INPUT, "Shift Name", name);
        keyboardUtils.hideKeyboardSafely();
    }

    public void clearShiftNameField() {
        clearFieldOrFail(NAME_INPUT, "Shift Name");
        keyboardUtils.hideKeyboardSafely();
    }

    public boolean isShiftNameFieldVisible() { return elementUtils.waitForPresence(NAME_ANY, 5); }
    public String getShiftNameValue() { return shownFieldText(NAME_ANY); }

    public boolean isShiftStartFieldVisible()    { return elementUtils.waitForPresence(SHIFT_START_FIELD, 5); }
    public boolean isShiftEndFieldVisible()      { return elementUtils.waitForPresence(SHIFT_END_FIELD, 5); }
    public boolean isShiftDurationFieldVisible() { return elementUtils.waitForPresence(SHIFT_DURATION_ANY, 5); }
    public boolean isWorkHoursFieldVisible()     { return elementUtils.waitForPresence(WORK_HOURS_ANY, 5); }
    public boolean isShiftBreaksSectionVisible() { return elementUtils.waitForPresence(SHIFT_BREAKS_LABEL, 5); }

    public boolean isShiftDurationNonEditable() { return isReadOnlyField(SHIFT_DURATION_ANY, "Shift Duration"); }
    public boolean isWorkHoursNonEditable()     { return isReadOnlyField(WORK_HOURS_ANY, "Work Hours"); }

    protected boolean isReadOnlyField(By locator, String label) {
        WebElement field = elementUtils.waitForFirst(locator, 8);
        if (field == null) {
            throw new RuntimeException("Cannot judge '" + label + "': the field is not on screen.");
        }
        return !field.isEnabled();
    }

    public boolean isShiftNameFieldEditable() {
        elementUtils.disableImplicitWait();
        try {
            WebElement el = elementUtils.firstOrNull(NAME_INPUT);
            return el != null && el.isEnabled();
        } catch (Exception e) { return false; }
        finally { elementUtils.restoreImplicitWait(); }
    }

    protected String fieldText(By locator) {
        WebElement el = elementUtils.firstOrNull(locator);
        try { return el != null ? el.getText() : ""; } catch (Exception e) { return ""; }
    }
    public String getShiftStartValue()    { return fieldText(SHIFT_START_FIELD); }
    public String getShiftEndValue()      { return fieldText(SHIFT_END_FIELD); }
    public String getShiftDurationValue() { return fieldText(SHIFT_DURATION_ANY); }
    public String getWorkHoursValue()     { return fieldText(WORK_HOURS_ANY); }
    public String getBreakNameValue()     { return fieldText(BREAK_NAME_INPUT); }
    public String getBreakStartValue()    { return fieldText(BREAK_START_FIELD); }
    public String getBreakEndValue()      { return fieldText(BREAK_END_FIELD); }
    public String getBreakDurationValue() { return fieldText(BREAK_DURATION_FIELD); }

    protected String settledTimeValue(By field) {
        String settled = elementUtils.waitUntil("settled time value", TIME_SETTLE_SECS, Duration.ofMillis(250), d -> {
            String text = fieldText(field);
            return text.matches(TIME_PATTERN) ? text : null;
        });
        return settled != null ? settled : fieldText(field);
    }

    private static final int    TIME_SETTLE_SECS = 8;
    private static final String TIME_PATTERN     = "\\d{1,2}:\\d{2}:\\d{2}";

    public String getSettledShiftStartValue()    { return settledTimeValue(SHIFT_START_FIELD); }
    public String getSettledShiftEndValue()      { return settledTimeValue(SHIFT_END_FIELD); }
    public String getSettledShiftDurationValue() { return settledTimeValue(SHIFT_DURATION_ANY); }
    public String getSettledWorkHoursValue()     { return settledTimeValue(WORK_HOURS_ANY); }
    public String getSettledBreakStartValue()    { return settledTimeValue(BREAK_START_FIELD); }
    public String getSettledBreakEndValue()      { return settledTimeValue(BREAK_END_FIELD); }

    // ═══════════════════════════════════════════════════════════
    //  TIME PICKER — open field, accept default, Save
    // ═══════════════════════════════════════════════════════════

    public void openShiftStartPicker() { tapRequired(SHIFT_START_FIELD, "the Shift Start field"); }
    public void openShiftEndPicker()   { tapRequired(SHIFT_END_FIELD, "the Shift End field"); }

    public void tapShiftNameField()  { tapRequired(NAME_INPUT, "the Shift Name field"); }
    public void tapShiftStartField() { tapRequired(SHIFT_START_FIELD, "the Shift Start field"); }
    public void tapShiftEndField()   { tapRequired(SHIFT_END_FIELD, "the Shift End field"); }

    public boolean isShiftStartFieldEditable() { return isFieldEditable(SHIFT_START_FIELD); }
    public boolean isShiftEndFieldEditable()   { return isFieldEditable(SHIFT_END_FIELD); }

    protected boolean isFieldEditable(By locator) {
        elementUtils.disableImplicitWait();
        try {
            WebElement el = elementUtils.firstOrNull(locator);
            return el != null && el.isEnabled();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    public boolean isStartTimePickerDisplayed() { return elementUtils.waitForPresence(START_TIME_PICKER, 8); }
    public boolean isEndTimePickerDisplayed()   { return elementUtils.waitForPresence(END_TIME_PICKER, 8); }

    public void clickTimePickerSave() {
        if (elementUtils.isPresent(SHIFT_PICKER_SAVE)) {
            tapRequired(SHIFT_PICKER_SAVE, "the time picker's Save button");
            return;
        }
        tapRequired(PICKER_SAVE_LABEL, "the time picker's Save button");
    }

    public void clickTimePickerClose() { tapRequired(TIME_PICKER_CLOSE, "the time picker's close button"); }

    public void setShiftStartTime() {
        openShiftStartPicker();
        requirePicker(SHIFT_PICKER_SAVE, "Start Time");
        nudgeWheel("Hour", SHIFT_START_HOUR_ROWS);
        tapRequired(SHIFT_PICKER_SAVE, "the time picker's Save button");
    }

    public void setShiftEndTime() {
        openShiftEndPicker();
        requirePicker(SHIFT_PICKER_SAVE, "End Time");
        nudgeWheel("Hour", SHIFT_END_HOUR_ROWS);
        tapRequired(SHIFT_PICKER_SAVE, "the time picker's Save button");
    }

    // ══════════════════════════════════════════════════════════════
    //  TIME ARITHMETIC
    // ══════════════════════════════════════════════════════════════

    public long shiftRangeSeconds() {
        long start = secondsOfDay(getSettledShiftStartValue());
        long end   = secondsOfDay(getSettledShiftEndValue());
        if (start < 0 || end < 0) return -1;
        return end - start;
    }

    public long secondsBetween(String from, String to) {
        long a = secondsOfDay(from);
        long b = secondsOfDay(to);
        if (a < 0 || b < 0) return -1;
        return b - a;
    }

    public long secondsOfDayPublic(String time) { return secondsOfDay(time); }

    protected long secondsOfDay(String time) {
        if (time == null || !time.matches(TIME_PATTERN)) return -1;
        String[] parts = time.split(":");
        return Integer.parseInt(parts[0]) * 3600L
                + Integer.parseInt(parts[1]) * 60L
                + Integer.parseInt(parts[2]);
    }

    public boolean isShiftTimePickerOpen() { return elementUtils.isPresent(SHIFT_PICKER_SAVE); }

    // ═══════════════════════════════════════════════════════════
    //  TIME PICKER — CHOOSING A TIME ON THE WHEEL
    // ═══════════════════════════════════════════════════════════

    private static final By WHEEL_VALUES = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\"[0-9]{1,2}\")");

    private static final int WHEEL_ROW_PX = 52;

    private static final long MIN_BREAK_SECONDS    = 60;
    private static final long BREAK_LENGTH_SECONDS = 120;
    private static final long BREAK_SLOT_SECONDS   = 300;
    private static final long BREAK_START_OFFSET_SECONDS = 600;
    private static final int  SHORT_SHIFT_MINUTE_ROWS = 20;
    private static final int  SPINNER_PROBE_ROWS = 3;
    private int breaksWhenSheetOpened;
    private long breakStartSecondsAtEndPicker = -1;
    private long breakEndSecondsOfferedByPicker = -1;

    private static final int SPINNER_ROW_PX = 70;

    private static final int SHIFT_START_HOUR_ROWS =  3;
    private static final int SHIFT_END_HOUR_ROWS   = -3;
    protected static final By BREAK_MINUTE_SPINNER = Locators.id("timeRangePicker_minuteSpinner");
    protected static final By BREAK_HOUR_SPINNER   = Locators.id("timeRangePicker_hourSpinner");
    protected static final By BREAK_SECOND_SPINNER = Locators.id("timeRangePicker_secondSpinner");

    private static final int MAX_ROWS_PER_DRAG = 20;

    public void setShiftShorterThanAnHour() {
        openShiftStartPicker();
        requirePicker(SHIFT_PICKER_SAVE, "Start Time");
        tapRequired(SHIFT_PICKER_SAVE, "the time picker's Save button");

        openShiftEndPicker();
        requirePicker(SHIFT_PICKER_SAVE, "End Time");
        nudgeWheel("Minute", -SHORT_SHIFT_MINUTE_ROWS);
        tapRequired(SHIFT_PICKER_SAVE, "the time picker's Save button");
    }

    public String setShiftStartTimeOnWheel(int hourRows, int minuteRows) {
        openShiftStartPicker();
        requirePicker(SHIFT_PICKER_SAVE, "Start Time");
        nudgeWheel("Hour", hourRows);
        nudgeWheel("Minute", minuteRows);
        tapRequired(SHIFT_PICKER_SAVE, "the time picker's Save button");
        return getShiftStartValue();
    }

    public String setShiftEndTimeOnWheel(int hourRows, int minuteRows) {
        openShiftEndPicker();
        requirePicker(SHIFT_PICKER_SAVE, "End Time");
        nudgeWheel("Hour", hourRows);
        nudgeWheel("Minute", minuteRows);
        tapRequired(SHIFT_PICKER_SAVE, "the time picker's Save button");
        return getShiftEndValue();
    }

    public void nudgeWheel(String label, int rows) {
        if (rows == 0) return;
        Integer before = wheelValue(label);
        if (before == null) {
            throw new RuntimeException("The time picker shows no " + label + " value.");
        }
        dragWheelColumn(label, rows * WHEEL_ROW_PX);
        Integer after = wheelValue(label);
        if (after == null || after.equals(before)) {
            dragWheelColumn(label, -rows * WHEEL_ROW_PX);
            after = wheelValue(label);
        }
        if (after == null || after.equals(before)) {
            throw new RuntimeException("The " + label + " wheel did not move in either direction; "
                    + "it is stuck at " + before);
        }
    }

    protected void dragWheelColumn(String label, int deltaY) {
        WebElement columnLabel = elementUtils.waitForFirst(AppiumBy.accessibilityId(label), 8);
        if (columnLabel == null) {
            throw new RuntimeException("No '" + label + "' column on the time picker.");
        }
        org.openqa.selenium.Rectangle box = columnLabel.getRect();
        int x = box.getX() + box.getWidth() / 2;
        int y = box.getY() - 50;                                  // the values sit above the label
        driver.executeScript("mobile: dragGesture", java.util.Map.of(
                "startX", x, "startY", y,
                "endX", x, "endY", y + deltaY,
                "speed", 400));
    }

    protected Integer wheelValue(String label) {
        WebElement columnLabel = elementUtils.waitForFirst(AppiumBy.accessibilityId(label), 8);
        if (columnLabel == null) return null;
        elementUtils.disableImplicitWait();
        try {
            org.openqa.selenium.Rectangle labelBox = columnLabel.getRect();
            int columnX = labelBox.getX() + labelBox.getWidth() / 2;
            Integer best = null;
            int bestDistance = Integer.MAX_VALUE;
            for (WebElement value : driver.findElements(WHEEL_VALUES)) {
                try {
                    org.openqa.selenium.Rectangle box = value.getRect();
                    if (box.getY() >= labelBox.getY()) continue;         // below the label: not a value
                    int distance = Math.abs(box.getX() + box.getWidth() / 2 - columnX);
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        best = Integer.valueOf(value.getAttribute("content-desc").trim());
                    }
                } catch (RuntimeException skip) {
                }
            }
            return best;
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    protected void requirePicker(By picker, String label) {
        if (!elementUtils.waitForPresence(picker, 8)) {
            throw new RuntimeException("The '" + label + "' picker did not open.");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  SHIFT BREAKS / ADD BREAK SHEET
    // ═══════════════════════════════════════════════════════════

    public void clickAddBreak() {
        breaksWhenSheetOpened = breakCount();
        tapRequired(SHIFT_BREAKS_ADD, "the Add Break + button");
        if (addBreakTapLanded()) return;

        WebElement plus = elementUtils.waitForFirst(SHIFT_BREAKS_ADD, 5);
        if (plus == null) {
            throw new RuntimeException("The Add Break + button is no longer on the form.");
        }
        org.openqa.selenium.Rectangle box = plus.getRect();
        int x = box.getX() + box.getWidth() / 2;
        int y = box.getY() + box.getHeight() / 2;

        int gap = actionBarPaintGap();
        int[] offsets = gap != 0
                ? new int[] {-gap, gap, -2 * gap, 2 * gap}
                : new int[] {-40, 40, -80, 80, -120, 120};
        for (int offset : offsets) {
            int corrected = y + offset;
            System.out.println("[Shift] Add Break + did not open the sheet at y=" + y
                    + "; retrying at y=" + corrected
                    + (gap != 0 ? " (measured layout error " + gap + "px)." : " (bar not paintable;"
                            + " walking offsets)."));
            tapAt(x, corrected);
            if (addBreakTapLanded()) return;
        }
        throw new RuntimeException("The + did nothing: tapped it at its reported position y=" + y
                + " and at " + offsets.length + " offsets around it, and neither the Add Break "
                + "sheet nor the refusal banner appeared. On screen: " + visibleMessages());
    }

    protected boolean addBreakTapLanded() {
        return isAddBreakSheetDisplayed() || isBreaksBeforeTimesToastDisplayed();
    }

    protected int actionBarPaintGap() {
        org.openqa.selenium.Point painted = findPaintedActionBar();
        if (painted == null) return 0;
        WebElement submit = elementUtils.firstOrNull(SUBMIT_BTN);
        if (submit == null) return 0;
        org.openqa.selenium.Rectangle box = submit.getRect();
        return painted.getY() - (box.getY() + box.getHeight() / 2);
    }

    public boolean isAddBreakSheetDisplayed() { return elementUtils.waitForPresence(ADD_BREAK_SHEET, 8); }

    public boolean waitForAddBreakSheetClosed(int timeoutSecs) {
        return elementUtils.waitUntilTrue("ABSENCE " + ADD_BREAK_SHEET, timeoutSecs,
                () -> driver.findElements(ADD_BREAK_SHEET).isEmpty());
    }

    public void enterBreakName(String name) {
        typeInto(BREAK_NAME_INPUT, "Break Name", name);
        keyboardUtils.hideKeyboardSafely();
    }

    public String setBreakStartTime() {
        tapRequired(BREAK_START_FIELD, "the Break Start field");
        requirePicker(PICKER_SPINNERS, "Break Start");
        long opensAt = pickerTimeSeconds();
        if (opensAt < 0) {
            throw new RuntimeException("The break time picker shows no time at all.");
        }
        setPickerTo(opensAt + breaksWhenSheetOpened * BREAK_SLOT_SECONDS);
        tapRequired(PICKER_SAVE_LABEL, "the break time picker's Save button");
        return getSettledBreakStartValue();
    }

    public String setBreakEndTime() {
        String start = getSettledBreakStartValue();
        long startSeconds = secondsOfDay(start);
        if (startSeconds < 0) {
            throw new RuntimeException("Break Start reads \"" + start + "\", so Break End cannot "
                    + "be placed relative to it.");
        }
        tapRequired(BREAK_END_FIELD, "the Break End field");
        requirePicker(PICKER_SPINNERS, "Break End");
        setPickerTo(startSeconds + BREAK_LENGTH_SECONDS);
        tapRequired(PICKER_SAVE_LABEL, "the break time picker's Save button");

        String end = getSettledBreakEndValue();
        if (secondsBetween(start, end) < MIN_BREAK_SECONDS) {
            throw new RuntimeException("Break End came back \"" + end + "\" against a start of \""
                    + start + "\"; the app refuses a break shorter than a minute and clears it.");
        }
        return end;
    }

    // ═══════════════════════════════════════════════════════════
    //  BREAKS — DELIBERATELY ILLEGAL TIMES, TO PROVE THE APP REFUSES THEM
    // ═══════════════════════════════════════════════════════════

    public String setBreakStartWellIntoShift() {
        tapRequired(BREAK_START_FIELD, "the Break Start field");
        requirePicker(PICKER_SPINNERS, "Break Start");
        long opensAt = pickerTimeSeconds();
        if (opensAt < 0) {
            throw new RuntimeException("The break time picker shows no time at all.");
        }
        setPickerTo(opensAt + BREAK_START_OFFSET_SECONDS);
        tapRequired(PICKER_SAVE_LABEL, "the break time picker's Save button");
        return getSettledBreakStartValue();
    }

    public String setBreakEndBeforeStart() {
        long startSeconds = secondsOfDay(getSettledBreakStartValue());
        tapRequired(BREAK_END_FIELD, "the Break End field");
        requirePicker(PICKER_SPINNERS, "Break End");
        setPickerTo(startSeconds - BREAK_LENGTH_SECONDS);
        tapRequired(PICKER_SAVE_LABEL, "the break time picker's Save button");
        return getBreakEndValue();
    }

    public int lowestBreakEndMinuteOffered() {
        String start = getSettledBreakStartValue();
        long startSeconds = secondsOfDay(start);
        if (startSeconds < 0) {
            throw new RuntimeException("Break Start reads \"" + start + "\", so the shortest "
                    + "break the app offers cannot be measured against it.");
        }
        breakStartSecondsAtEndPicker = startSeconds;
        int startMinute = (int) ((startSeconds % 3600) / 60);

        tapRequired(BREAK_END_FIELD, "the Break End field");
        requirePicker(PICKER_SPINNERS, "Break End");

        int settled;
        if (moveSpinnerTo(BREAK_MINUTE_SPINNER, "Minute", startMinute)) {
            settled = startMinute;
        } else {
            Integer read = spinnerValue(BREAK_MINUTE_SPINNER);
            if (read == null) {
                throw new RuntimeException("The break picker's Minute column reads nothing, so "
                        + "the shortest break the app offers cannot be measured.");
            }
            settled = read;
        }
        breakEndSecondsOfferedByPicker = pickerTimeSeconds();
        if (breakEndSecondsOfferedByPicker >= 0) {
            System.out.println("[Shift] The nearest Break End the picker would offer is "
                    + (breakEndSecondsOfferedByPicker - startSeconds) + "s after a start of "
                    + start + ". The app discards it either way - whether it insists on MORE "
                    + "than a minute, or whether Save commits nothing when no column moved, is "
                    + "still unmeasured (SHIFT_MISSING_IDS item 13).");
        }
        return settled;
    }

    public int breakStartMinuteAtEndPicker() {
        requireEndPickerMeasured();
        return (int) ((breakStartSecondsAtEndPicker % 3600) / 60);
    }

    private void requireEndPickerMeasured() {
        if (breakStartSecondsAtEndPicker < 0) {
            throw new RuntimeException("The Break End picker has not been measured yet; call "
                    + "lowestBreakEndMinuteOffered() first.");
        }
    }

    public void setBreakTimesOverlappingExisting() {
        tapRequired(BREAK_START_FIELD, "the Break Start field");
        requirePicker(PICKER_SPINNERS, "Break Start");
        long opensAt = pickerTimeSeconds();
        tapRequired(PICKER_SAVE_LABEL, "the break time picker's Save button");

        tapRequired(BREAK_END_FIELD, "the Break End field");
        requirePicker(PICKER_SPINNERS, "Break End");
        setPickerTo(opensAt + BREAK_LENGTH_SECONDS);
        tapRequired(PICKER_SAVE_LABEL, "the break time picker's Save button");
    }

    // ══════════════════════════════════════════════════════════════
    //  BREAK TIME PICKER — OPENING, READING AND DRIVING IT
    // ══════════════════════════════════════════════════════════════

    public void openBreakStartPicker() {
        tapRequired(BREAK_START_FIELD, "the Break Start field");
        requirePicker(PICKER_SPINNERS, "Break Start");
    }

    public void saveBreakTimePicker() {
        tapRequired(PICKER_SAVE_LABEL, "the break time picker's Save button");
    }

    public void closeAddBreakSheet() {
        elementUtils.disableImplicitWait();
        WebElement lowest = null;
        try {
            for (WebElement candidate : driver.findElements(CLOSE_X_ANY)) {
                if (lowest == null || candidate.getRect().getY() > lowest.getRect().getY()) {
                    lowest = candidate;
                }
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        if (lowest == null) {
            throw new RuntimeException("No close X on screen, so the Add Break sheet was not closed.");
        }
        tapElementRealistic(lowest);
    }

    public boolean isShiftFormOpen() {
        return elementUtils.isPresent(SUBMIT_BTN);
    }

    public boolean isBreakEndEmpty() {
        String value = getBreakEndValue();
        return value == null || value.trim().isEmpty();
    }

    public boolean isBreakEndBeforeStartMessageDisplayed() {
        return isToastDisplayed("Break end must be after start time")
                || isToastDisplayed("must be after start time")
                || isToastDisplayed("Invalid Time");
    }

    protected boolean raiseSpinner(By spinner, String label, int rows) {
        Integer before = spinnerValue(spinner);
        if (before == null) return false;                 // outside the shift's range: not offered
        dragSpinner(spinner, label, -Math.abs(rows) * SPINNER_ROW_PX);
        Integer after = spinnerValue(spinner);
        return after != null && !after.equals(before);
    }

    public boolean isBreakColumnAdjustable(String column) {
        By spinner = breakSpinnerFor(column);
        Integer before = spinnerValue(spinner);
        if (before == null) return false;
        for (int attempt = 1; attempt <= 2; attempt++) {
            dragSpinner(spinner, column, -SPINNER_PROBE_ROWS * SPINNER_ROW_PX);
            Integer after = spinnerValue(spinner);
            if (after != null && !after.equals(before)) {
                dragSpinner(spinner, column, SPINNER_PROBE_ROWS * SPINNER_ROW_PX);
                return true;
            }
        }
        return false;
    }

    protected boolean moveSpinnerTo(By spinner, String label, int target) {
        java.util.List<Integer> trail = new java.util.ArrayList<>();
        for (int attempt = 1; attempt <= 5; attempt++) {
            Integer current = spinnerValue(spinner);
            trail.add(current);
            if (current == null) return false;
            if (current == target) return true;

            int rows = current - target;
            // A one-row drag is short enough that the wheel often swallows it - the same thing
            // that left the Shift form's wheel "stuck at 51". Overshoot by two and let the next
            // pass bring it back, which is a drag long enough to register in both directions.
            if (Math.abs(rows) == 1) {
                rows += rows > 0 ? 2 : -2;
            }
            dragSpinner(spinner, label, rows * SPINNER_ROW_PX);
        }
        Integer settled = spinnerValue(spinner);
        if (settled == null || settled != target) {
            System.out.println("[Shift] " + label + " would not reach " + target + "; it reads "
                    + settled + " after " + java.util.Arrays.toString(trail.toArray())
                    + " (the value read before each drag - all the same means a clamped column).");
        }
        return settled != null && settled == target;
    }

    /** The time the break picker shows, or -1. Polled for up to 3 s: on the Samsung A21s (e2e run, 26 Nov) the picker
     *  opened with its Minute column still blank - Hour 21 and Second 45 drawn, no minute - and three reads in a row
     *  with no wait between them all came back empty. */
    protected long pickerTimeSeconds() {
        Long seconds = elementUtils.waitUntil("the break picker's time", 3, ElementUtils.POLL_STD, d -> {
            Integer h = spinnerValue(BREAK_HOUR_SPINNER);
            Integer m = spinnerValue(BREAK_MINUTE_SPINNER);
            Integer sec = spinnerValue(BREAK_SECOND_SPINNER);
            return h != null && m != null && sec != null ? h * 3600L + m * 60L + sec : null;
        });
        return seconds == null ? -1 : seconds;
    }

    protected void setPickerTo(long secondsOfDay) {
        int h = (int) (secondsOfDay / 3600) % 24;
        int m = (int) ((secondsOfDay % 3600) / 60);
        int sec = (int) (secondsOfDay % 60);

        Integer currentHour = spinnerValue(BREAK_HOUR_SPINNER);
        if (currentHour != null && currentHour != h && !moveSpinnerTo(BREAK_HOUR_SPINNER, "Hour", h)) {
            throw new RuntimeException("The break picker's Hour column will not reach " + h
                    + "; this shift leaves no room for it.");
        }
        if (!moveSpinnerTo(BREAK_MINUTE_SPINNER, "Minute", m)) {
            throw new RuntimeException("The break picker's Minute column will not reach " + m + ".");
        }
        // Seconds are deliberately best-effort, and the result is deliberately not asserted.
        // The column is clamped by the shift's own bounds - measured sitting at 59 and refusing
        // to move at all - while the hour and the minute are what decide whether a break is
        // legal. Landing on the right minute with the wrong second is still the right break, so
        // this reports and carries on rather than failing a scenario over a second.
        if (!moveSpinnerTo(BREAK_SECOND_SPINNER, "Second", sec)) {
            System.out.println("[Shift] The break picker's Second column would not reach " + sec
                    + "; the shift's bounds pin it. Continuing - the minute is what matters.");
        }
    }

    protected By breakSpinnerFor(String column) {
        switch (column.trim().toLowerCase()) {
            case "hour":   return BREAK_HOUR_SPINNER;
            case "minute": return BREAK_MINUTE_SPINNER;
            case "second": return BREAK_SECOND_SPINNER;
            default: throw new IllegalArgumentException(
                    "The break time picker has no '" + column + "' column.");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  SHIFT BREAKS — ADDING, COUNTING AND READING THE LIST
    // ═══════════════════════════════════════════════════════════

    protected Integer spinnerValue(By spinner) {
        WebElement column = elementUtils.waitForFirst(spinner, 8);
        if (column == null) return null;
        elementUtils.disableImplicitWait();
        try {
            org.openqa.selenium.Rectangle box = column.getRect();
            int centreY = box.getY() + box.getHeight() / 2;
            Integer best = null;
            int bestDistance = Integer.MAX_VALUE;
            for (WebElement value : driver.findElements(WHEEL_VALUES)) {
                try {
                    org.openqa.selenium.Rectangle valueBox = value.getRect();
                    int valueX = valueBox.getX() + valueBox.getWidth() / 2;
                    if (valueX < box.getX() || valueX > box.getX() + box.getWidth()) {
                        continue;                                      // belongs to another column
                    }
                    int distance = Math.abs(valueBox.getY() + valueBox.getHeight() / 2 - centreY);
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        best = Integer.valueOf(value.getAttribute("content-desc").trim());
                    }
                } catch (RuntimeException skip) {
                }
            }
            return best;
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    protected void dragSpinner(By spinner, String label, int deltaY) {
        WebElement column = elementUtils.waitForFirst(spinner, 8);
        if (column == null) {
            throw new RuntimeException("No '" + label + "' column on the break time picker.");
        }
        org.openqa.selenium.Rectangle box = column.getRect();
        int x = box.getX() + box.getWidth() / 2;
        int y = box.getY() + box.getHeight() / 2;
        driver.executeScript("mobile: dragGesture", java.util.Map.of(
                "startX", x, "startY", y,
                "endX", x, "endY", y + deltaY,
                "speed", 400));
    }

    public void clickAddBreakSubmit() { tapRequired(BREAK_SUBMIT_BTN, "the Add Break sheet's Add button"); }

    public boolean isBreakDurationFieldVisible() { return elementUtils.isPresent(BREAK_DURATION_FIELD); }

    public boolean hasBreaksInList() {
        return elementUtils.isPresent(BREAK_ROWS);
    }

    public String describeBreakNodes() {
        StringBuilder sb = new StringBuilder();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement node : driver.findElements(ANY_BREAK_NODE)) {
                try {
                    sb.append("[").append(node.getAttribute("resource-id")).append(" desc=\"")
                      .append(String.valueOf(node.getAttribute("content-desc")).replace('\n', '/'))
                      .append("\"] ");
                } catch (RuntimeException repainted) {
                }
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return sb.length() == 0 ? "<no node with 'break' in its id>" : sb.toString();
    }

    public int breakCount() {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(BREAK_ROWS).size();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    public boolean waitForBreakCountBelow(int before, int timeoutSecs) {
        return elementUtils.waitUntilTrue("break row count", timeoutSecs,
                () -> driver.findElements(BREAK_ROWS).size() < before);
    }

    public boolean isBreaksBeforeTimesToastDisplayed() {
        return isToastDisplayed("Start and End Time must be set before adding breaks")
                || isToastDisplayed("before adding breaks");
    }

    // ═══════════════════════════════════════════════════════════
    //  POPUP — BUTTONS
    // ═══════════════════════════════════════════════════════════

    public void clickSubmitButton() {
        keyboardUtils.hideKeyboardSafely();
        tapRequired(SUBMIT_BTN, "the form's Submit button");
    }

    public void clickSubmitButtonMultipleTimes() { clickFormButtonRepeatedly(3); }

    public boolean isSubmitButtonVisible() { return elementUtils.isPresent(SUBMIT_BTN); }

    public void clickSaveButton() {
        keyboardUtils.hideKeyboardSafely();
        tapRequired(SUBMIT_BTN, "the form's Save button");
    }

    public void clickSaveButtonMultipleTimes() { clickFormButtonRepeatedly(3); }

    public boolean isSaveButtonVisible() { return elementUtils.isPresent(SUBMIT_BTN); }

    protected void clickFormButtonRepeatedly(int times) {
        keyboardUtils.hideKeyboardSafely();
        tapRequired(SUBMIT_BTN, "the form's submit button");
        for (int i = 1; i < times; i++) {
            WebElement btn = elementUtils.firstOrNull(SUBMIT_BTN);
            if (btn == null) return;
            try {
                tapElementRealistic(btn);
            } catch (org.openqa.selenium.StaleElementReferenceException closedUnderUs) {
                return;
            }
        }
    }

    public void clickStatusButtonMultipleTimes() {
        tapRequired(STATUS_BUTTON, "the Status toggle");
        for (int i = 1; i < 3; i++) {
            WebElement btn = elementUtils.firstOrNull(STATUS_BUTTON);
            if (btn == null) return;
            try {
                tapElementRealistic(btn);
            } catch (org.openqa.selenium.StaleElementReferenceException closedUnderUs) {
                return;                       // same race as clickFormButtonRepeatedly above
            }
        }
    }

    public void dismissStatusConfirmation() {
        tapRequired(STATUS_CONFIRM_CLOSE, "the Status Update confirmation's close button");
    }

    public void clickCloseButton() {
        tapRequired(CLOSE_X, "the popup's close button");
        confirmExitIfAsked();
    }

    public void closeViewPopup() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            clickCloseButton();
            if (waitForViewPopupClosed(6)) return;
            System.out.println("[Shift] The View popup is still open after tapping its X at the "
                    + "reported position; re-resolving the X and trying again.");
        }
        throw new RuntimeException("The View Shift popup would not close after three taps on its "
                + "X. On screen: " + visibleMessages());
    }

    protected void confirmExitIfAsked() {
        if (elementUtils.isPresent(YES_EXIT)) {
            tapRequired(YES_EXIT, "the Confirmation Alert's 'Yes, Exit' button");
        }
    }

    public void clickYesExitButton() {
        tapRequired(YES_EXIT, "the Confirmation Alert's 'Yes, Exit' button");
    }

    public boolean isAddPopupDisplayed()  { return elementUtils.waitForPresence(ADD_POPUP, 10); }
    public boolean isEditPopupDisplayed() { return elementUtils.isPresent(EDIT_POPUP); }
    public boolean waitForViewPopup(int timeoutSecs) { return elementUtils.waitForPresence(VIEW_POPUP, timeoutSecs); }

    public boolean hasNoEditableFieldsInView() {
        By[] fields = {NAME_INPUT, SHIFT_START_FIELD, SHIFT_END_FIELD, SHIFT_DURATION_ANY, WORK_HOURS_ANY};
        elementUtils.disableImplicitWait();
        try {
            for (By field : fields) {
                WebElement el = elementUtils.firstOrNull(field);
                if (el == null) {
                    System.out.println("[Shift] A View Shift field is not on screen at all, so "
                            + "'nothing is editable' cannot be judged.");
                    return false;
                }
                if (el.isEnabled()) return false;
            }
            return true;
        } finally { elementUtils.restoreImplicitWait(); }
    }

    public boolean waitForViewPopupClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(AppiumBy.androidUIAutomator(
                        "new UiSelector().descriptionContains(\"View Shift\")"), timeoutSecs)
                || !elementUtils.isPresent(VIEW_POPUP);
    }

    public boolean isConfirmationAlertPresent() {
        return elementUtils.isPresentByUIAutomator("new UiSelector().descriptionContains(\"Confirmation Alert\")")
                || elementUtils.isPresentByUIAutomator("new UiSelector().textContains(\"Confirmation Alert\")");
    }

    // ═══════════════════════════════════════════════════════════
    //  VALIDATION
    // ═══════════════════════════════════════════════════════════

    public boolean isFieldRequiredErrorDisplayed() {
        return elementUtils.waitUntil("Shift required error", 5, ElementUtils.POLL_STD, d -> {
            if (!d.findElements(ANY_REQUIRED_ERROR).isEmpty())      return Boolean.TRUE;
            if (!d.findElements(ANY_REQUIRED_ERROR_TEXT).isEmpty()) return Boolean.TRUE;
            return null;
        }) != null;
    }

    protected boolean isRequiredErrorOn(By field, String label) {
        return elementUtils.waitUntil("required hint " + label, 5, d -> {
            List<WebElement> found = d.findElements(field);
            if (found.isEmpty()) return null;
            String hint = found.get(0).getAttribute("hint");
            return hint != null && hint.contains(REQUIRED_SUFFIX) ? Boolean.TRUE : null;
        }) != null;
    }

    public boolean isShiftNameRequiredErrorDisplayed()  { return isRequiredErrorOn(NAME_INPUT, "Shift Name"); }
    public boolean isShiftStartRequiredErrorDisplayed() { return isRequiredErrorOn(SHIFT_START_FIELD, "Shift Start"); }
    public boolean isShiftEndRequiredErrorDisplayed()   { return isRequiredErrorOn(SHIFT_END_FIELD, "Shift End"); }

    public boolean isAnyValidationErrorDisplayed() {
        return elementUtils.isPresent(GENERIC_VALIDATION_ERROR)
                || elementUtils.isPresent(GENERIC_VALIDATION_ERROR_DESC)
                || elementUtils.isPresent(ANY_REQUIRED_ERROR)
                || elementUtils.isPresent(ANY_REQUIRED_ERROR_TEXT);
    }

    public boolean isToastDisplayed(String message) {
        return toastUtils.isToastDisplayed(message, 5);
    }

    // ═══════════════════════════════════════════════════════════
    //  SUCCESS SIGNALS
    // ═══════════════════════════════════════════════════════════

    public boolean waitForCreateSuccess(int timeoutSecs) { return popupUtils.waitForCreateSuccess(timeoutSecs); }
    public boolean waitForEditPopupToClose(int timeoutSecs) { return popupUtils.waitForEditPopupClose(timeoutSecs); }

    public boolean waitForReturnToList(int timeoutSecs) {
        return elementUtils.waitUntilTrue("Shift return to list", timeoutSecs,
                () -> !driver.findElements(ADD_BTN_ID).isEmpty() && driver.findElements(CLOSE_X_ANY).isEmpty());
    }

    public boolean isTextVisible(String text) {
        if (text == null || text.isEmpty()) return true;
        String escaped = text.replace("\"", "\\\"");
        if (elementUtils.isPresent(AppiumBy.androidUIAutomator(
                "new UiSelector().textContains(\"" + escaped + "\")"))) return true;
        return elementUtils.isPresent(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionContains(\"" + escaped + "\")"));
    }

    // ═══════════════════════════════════════════════════════════
    //  COMPOSITE HELPERS
    // ═══════════════════════════════════════════════════════════

    public String createShiftAndReturnName() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            String name = DataGenerator.randomShiftName();
            searchUtils.ensureSearchClosed();
            clickAddButton();
            if (!elementUtils.waitForPresence(ADD_POPUP, 10)) continue;
            enterShiftName(name);
            setShiftStartTime();
            setShiftEndTime();
            clickSubmitButton();
            if (!popupUtils.waitForCreateSuccess(30)) {
                searchUtils.ensureSearchClosed();
                continue;
            }
            searchRecord(name);
            WebElement found = getRecordByName(name);
            searchUtils.ensureSearchClosed();
            if (found != null) return name;
        }
        throw new RuntimeException(
                "Background setup: failed to create a findable Shift after 3 attempts");
    }

    public void searchAndOpenView(String name) {
        searchRecord(name);
        tapElementRealistic(requireRecord(name));
    }

    public void searchSwipeAndOpenEdit(String name) {
        searchRecord(name);
        swipeRecordRightToLeft(requireRecord(name));
        clickEditButton();
    }

    // ═══════════════════════════════════════════════════════════
    //  DELETE FLOW  (locators/handling identical to the Scrap module)
    // ═══════════════════════════════════════════════════════════

    public boolean isDeleteButtonVisible() {
        return elementUtils.isPresentByAccessibility("Delete")
                || elementUtils.isPresent(DELETE_BTN);
    }

    public boolean isDeleteConfirmationPopupDisplayed() {
        return elementUtils.waitForPresence(DELETE_CONFIRMATION_POPUP, 10, ElementUtils.POLL_FAST);
    }

    public boolean waitForDeleteConfirmation(int timeoutSecs) {
        return elementUtils.waitForPresence(DELETE_CONFIRMATION_POPUP, timeoutSecs, ElementUtils.POLL_FAST);
    }

    public boolean isDeleteConfirmationMessageDisplayed() {
        return elementUtils.isPresent(DELETE_CONFIRMATION_POPUP);
    }

    public boolean isDeleteConfirmationCloseButtonVisible() {
        return elementUtils.isPresentByAccessibility("X")
                || elementUtils.isPresentByAccessibility("Close")
                || elementUtils.isPresent(AppiumBy.xpath(
                        "//*[contains(@content-desc,'Delete Confirmation')]"
                        + "//android.widget.Button[not(@content-desc) or @content-desc='X' or @content-desc='Close']"));
    }

    public void confirmDeleteInPopup() {
        WebElement btn = elementUtils.waitUntil("Delete confirmation button", 8, d -> {
            List<WebElement> els = d.findElements(AppiumBy.accessibilityId("Delete"));
            if (els.isEmpty()) els = d.findElements(DELETE_BTN);
            return els.isEmpty() ? null : els.get(0);
        });
        if (btn == null) {
            throw new RuntimeException("No Delete button in the Delete Confirmation popup, so the "
                    + "deletion was never confirmed. On screen: " + visibleMessages());
        }
        tapElementRealistic(btn);
    }

    public boolean waitForDeleteConfirmationClosed(int timeoutSecs) {
        return elementUtils.waitUntilTrue("ABSENCE " + DELETE_CONFIRMATION_POPUP, timeoutSecs,
                () -> driver.findElements(DELETE_CONFIRMATION_POPUP).isEmpty());
    }

    public void closeDeleteConfirmationPopup() {
        WebElement closeBtn;
        elementUtils.disableImplicitWait();
        try {
            closeBtn = elementUtils.firstOrNull(AppiumBy.xpath(
                    "//android.widget.Button[@content-desc='X' or @content-desc='Close' "
                    + "or @content-desc='close']"));
            if (closeBtn == null) {
                closeBtn = elementUtils.firstOrNull(AppiumBy.xpath(
                        "//*[contains(@content-desc,'Delete Confirmation')]"
                        + "//android.widget.Button[not(@content-desc) or @content-desc='X'][1]"));
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }

        if (closeBtn != null) {
            tapElementRealistic(closeBtn);
        } else {
            tapScrimToDismissOverlay();          // no X on screen; the scrim is the way out
        }
        if (!waitForDeleteConfirmationClosed(8)) {
            throw new RuntimeException("The Delete Confirmation popup is still up after trying to "
                    + "close it without confirming. On screen: " + visibleMessages());
        }
    }

    public boolean isDeleteSuccessMessageDisplayed(String deletedName) {
        if (isToastDisplayed("deleted") || isToastDisplayed("Deleted")
                || isToastDisplayed("successfully")) return true;
        if (!waitForReturnToList(15)) return false;
        searchRecord(deletedName);
        return getRecordByName(deletedName) == null;
    }

    @Override
    public void ensureModuleListReady() {
        searchUtils.ensureSearchClosed();
        searchUtils.verifyModuleListNormalState();
    }
}
