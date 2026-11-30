package pageObject.configurations.holidays;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import pageObject.BasePage;
import utilities.DataGenerator;
import utilities.ElementUtils;
import utilities.Locators;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;

public class HolidayPage extends BasePage {

    public static final DateTimeFormatter FIELD_DATE  = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter CELL_DATE   = DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter HEADER_DATE = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.ENGLISH);
    private static final DateTimeFormatter MONTH_SHOWN = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);

    public static final String NAME_HINT = "Holiday Name *";
    public static final String DATE_HINT = "Holiday Date *";

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — LIST SCREEN
    // ═══════════════════════════════════════════════════════════

    private static final By ADD_BTN    = Locators.BOTTOM_BAR_ADD;
    private static final By SEARCH_BTN = Locators.BOTTOM_BAR_SEARCH;
    private static final By SORT_BTN   = Locators.BOTTOM_BAR_SORT;
    private static final By FILTER_BTN = Locators.BOTTOM_BAR_FILTER;

    private static final By ROW_ANY     = Locators.idMatching("holidayWidget_item_[0-9]+");
    private static final By ROW_EDIT    = Locators.idMatching("holidayWidget_item_[0-9]+_edit");
    private static final By LIST_HEADER = Locators.descriptionContaining("All Holidays In The Unit");
    private static final By EDIT_TEXT   = By.className("android.widget.EditText");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — ADD / EDIT / VIEW POPUP
    // ═══════════════════════════════════════════════════════════

    private static final By ADD_POPUP  = AppiumBy.accessibilityId("Add New Holiday");
    private static final By EDIT_POPUP = AppiumBy.accessibilityId("Edit Holiday");
    private static final By VIEW_POPUP = AppiumBy.accessibilityId("View Holiday");

    private static final By NAME_FIELD      = Locators.id("addHoliday_nameField");
    private static final By DATE_FIELD      = Locators.id("addHoliday_dateField");
    private static final By DATE_CALENDAR_BTN = Locators.id("addHoliday_dateCalendarBtn");
    private static final By NATIONAL_SWITCH = Locators.id("addHoliday_nationalSwitch");
    private static final By STATUS_TOGGLE   = Locators.id("addHoliday_statusToggle");
    private static final By SUBMIT_BTN      = Locators.id("addHoliday_submitBtn");
    private static final By CLOSE_BTN       = Locators.POPUP_TITLE_CLOSE;
    private static final By HOLIDAY_ID      = Locators.descriptionMatching("#HDA[0-9]+");
    private static final By YES_CHANGE      = AppiumBy.accessibilityId("Yes, Change");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — EXIT CONFIRMATION
    // ═══════════════════════════════════════════════════════════

    public static final String EXIT_MESSAGE = "Are you sure you want to exit? Any unsaved changes will be lost.";

    private static final By EXIT_ALERT       = Locators.EXIT_ALERT;
    private static final By EXIT_ALERT_TEXT  = AppiumBy.accessibilityId(EXIT_MESSAGE);
    private static final By EXIT_CONFIRM     = Locators.EXIT_CONFIRM;
    private static final By EXIT_DISMISS     = Locators.EXIT_ALERT_CLOSE;

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — NATIVE DATE PICKER
    // ═══════════════════════════════════════════════════════════

    private static final By PICKER_OK     = AppiumBy.accessibilityId("OK");
    private static final By PICKER_CANCEL = AppiumBy.accessibilityId("Cancel");
    private static final By PICKER_NEXT   = AppiumBy.accessibilityId("Next month");
    private static final By PICKER_PREV   = AppiumBy.accessibilityId("Previous month");
    private static final By PICKER_HEADER = Locators.descriptionStartingWith("Select date");
    private static final By PICKER_MONTH  = Locators.descriptionStartingWith("Select year");
    private static final By PICKER_DAYS   = Locators.descriptionMatching(".*[A-Z][a-z]+ [0-9]{1,2}, [0-9]{4}.*");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — SORT / FILTER POPUPS
    // ═══════════════════════════════════════════════════════════

    private static final By SORT_APPLY       = Locators.id("holidaySort_applyBtn");
    private static final By FILTER_APPLY     = Locators.FILTER_APPLY;

    private static final Map<String, String> SORT_KEYS = Map.of(
            "Holiday Id", "holiday_id",
            "Name", "holiday_name",
            "Date", "holiday_date",
            "Is National", "is_national",
            "Status", "status");

    public HolidayPage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════════
    //  THE ROW MODEL
    // ═══════════════════════════════════════════════════════════

    public record HolidayRow(String id, String name, String status, String date, String type) {

        static HolidayRow parse(String desc) {
            if (desc == null) return null;
            String[] lines = desc.split("\n");
            String id = null, status = null, date = null, type = null;
            for (String raw : lines) {
                String line = raw.trim();
                if (id == null && line.matches("#[A-Z]+[0-9]+")) id = line;
                else if (status == null && (line.equals("Active") || line.equals("Inactive"))) status = line;
                else if (date == null && line.matches("[0-9]{2}-[0-9]{2}-[0-9]{4}")) date = line;
                else if (type == null && (line.equals("State") || line.equals("National"))) type = line;
            }
            String name = lines.length > 1 ? lines[1].trim() : null;
            return new HolidayRow(id, name, status, date, type);
        }

        public boolean isComplete() {
            return id != null && name != null && !name.isEmpty() && status != null && date != null && type != null;
        }

        public int idNumber() {
            return Integer.parseInt(id.replaceAll("[^0-9]", ""));
        }

        public LocalDate localDate() {
            return LocalDate.parse(date, FIELD_DATE);
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  SHARED HELPERS
    // ═══════════════════════════════════════════════════════════

    private List<WebElement> findAll(By locator) {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(locator);
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    private WebElement required(By locator, String what, int timeoutSecs) {
        WebElement element = elementUtils.waitForFirst(locator, timeoutSecs);
        if (element == null) {
            throw new NoSuchElementException(what + " not found (" + locator + ")");
        }
        return element;
    }

    private void tapRealistic(By locator, String what, int timeoutSecs) {
        actionHelper.tapElementRealistic(required(locator, what, timeoutSecs));
    }

    private <T> T poll(int timeoutSecs, java.util.function.Supplier<T> read, Predicate<T> done) {
        T first = read.get();
        if (done.test(first)) return first;
        return elementUtils.waitForValue("Holidays poll", timeoutSecs, ElementUtils.POLL_STD, read, done);
    }

    private void blurActiveField() {
        WebElement title = elementUtils.firstOrNull(ADD_POPUP);
        if (title == null) title = elementUtils.firstOrNull(EDIT_POPUP);
        if (title != null) actionHelper.tapElementRealistic(title);
    }

    // ═══════════════════════════════════════════════════════════
    //  LIST SCREEN
    // ═══════════════════════════════════════════════════════════

    public void clickAddButton() {
        WebElement add = elementUtils.waitForFirst(ADD_BTN, 10);
        if (add == null) add = elementUtils.waitForFirst(Locators.BOTTOM_BAR_ADD, 5);
        if (add == null) {
            throw new NoSuchElementException("Add button not found on the Holidays list");
        }
        actionHelper.tapElementRealistic(add);
        if (!elementUtils.waitForPresence(ADD_POPUP, 15)) {
            throw new IllegalStateException("Add New Holiday popup did not open");
        }
    }

    public boolean isListScreenDisplayed() {
        return elementUtils.waitForPresence(ROW_ANY, 15) || elementUtils.isPresent(ADD_BTN);
    }

    public boolean isAddButtonVisible()    { return elementUtils.waitForPresence(ADD_BTN, 5); }
    public boolean isSearchButtonVisible() { return elementUtils.waitForPresence(SEARCH_BTN, 5); }
    public boolean isSortButtonVisible()   { return elementUtils.waitForPresence(SORT_BTN, 5); }
    public boolean isFilterButtonVisible() { return elementUtils.waitForPresence(FILTER_BTN, 5); }

    public boolean verifyReturnedToList() {
        return poll(15, this::isOnHolidaysList, Boolean::booleanValue);
    }

    private boolean isOnHolidaysList() {
        if (!findAll(ADD_POPUP).isEmpty() || !findAll(EDIT_POPUP).isEmpty()
                || !findAll(VIEW_POPUP).isEmpty() || !findAll(EXIT_ALERT).isEmpty()) {
            return false;
        }
        return !findAll(ROW_ANY).isEmpty() || !findAll(ADD_BTN).isEmpty() || !findAll(SEARCH_BTN).isEmpty()
                || !findAll(EDIT_TEXT).isEmpty();
    }

    public String headerText() {
        WebElement header = elementUtils.waitForFirst(LIST_HEADER, 10);
        return header == null ? null : header.getAttribute("content-desc");
    }

    public int headerCount() {
        WebElement header = elementUtils.firstOrNull(LIST_HEADER);
        if (header == null) return -1;
        try {
            String[] lines = header.getAttribute("content-desc").split("\n");
            return lines.length > 1 ? Integer.parseInt(lines[1].trim()) : -1;
        } catch (Exception unreadable) {
            return -1;
        }
    }

    public int waitForHeaderCount(Predicate<Integer> done, int timeoutSecs) {
        return poll(timeoutSecs, this::headerCount, done);
    }

    /** The header count once the list behind it has loaded (see BasePage.settledHeaderCount). */
    public int settledCount() {
        return settledHeaderCount("Holidays", this::headerCount, ROW_ANY, 10);
    }

    public List<HolidayRow> renderedRows() {
        List<HolidayRow> rows = new ArrayList<>();
        for (WebElement row : findAll(ROW_ANY)) {
            try {
                HolidayRow parsed = HolidayRow.parse(row.getAttribute("content-desc"));
                if (parsed != null) rows.add(parsed);
            } catch (Exception rebuilt) {
                return renderedRowsOnce();
            }
        }
        return rows;
    }

    private List<HolidayRow> renderedRowsOnce() {
        List<HolidayRow> rows = new ArrayList<>();
        for (WebElement row : findAll(ROW_ANY)) {
            try {
                rows.add(HolidayRow.parse(row.getAttribute("content-desc")));
            } catch (Exception rebuiltAgain) {
                throw new IllegalStateException("The Holidays list kept rebuilding while it was being read");
            }
        }
        return rows;
    }

    public List<HolidayRow> waitForRows(Predicate<List<HolidayRow>> done, int timeoutSecs) {
        return poll(timeoutSecs, this::renderedRows, done);
    }

    public WebElement rowElementByName(String name, int timeoutSecs) {
        return poll(timeoutSecs, () -> {
            for (WebElement row : findAll(ROW_ANY)) {
                try {
                    HolidayRow parsed = HolidayRow.parse(row.getAttribute("content-desc"));
                    if (parsed != null && name.equals(parsed.name())) return row;
                } catch (Exception rebuilt) {
                    return null;
                }
            }
            return null;
        }, row -> row != null);
    }

    // ═══════════════════════════════════════════════════════════
    //  SEARCH
    // ═══════════════════════════════════════════════════════════

    public void enterSearchText(String text) { searchUtils.typeSearchText(text); }

    public boolean recordExists(String name) {
        searchUtils.ensureSearchClosed();
        searchUtils.searchRecord(name);
        boolean found = rowElementByName(name, 15) != null;
        searchUtils.ensureSearchClosed();
        return found;
    }

    // ═══════════════════════════════════════════════════════════
    //  ROW ACTIONS
    // ═══════════════════════════════════════════════════════════

    public void clickRecordByName(String name) {
        WebElement row = rowElementByName(name, 10);
        if (row == null) {
            throw new NoSuchElementException("Holiday record not found in list: " + name);
        }
        actionHelper.tapElementRealistic(row);
    }

    public void doubleTapRecordByName(String name) {
        WebElement row = rowElementByName(name, 10);
        if (row == null) {
            throw new NoSuchElementException("Holiday record not found in list: " + name);
        }
        doubleClickGestureElement(row);
    }

    public void swipeRecordRightToLeft(String name) {
        WebElement row = rowElementByName(name, 10);
        if (row == null) {
            throw new NoSuchElementException("Holiday record not found to swipe: " + name);
        }
        swipeRightToLeft(row);
        if (elementUtils.waitForPresence(ROW_EDIT, 3)) return;
        WebElement again = rowElementByName(name, 5);
        if (again == null) {
            throw new IllegalStateException("Holiday row '" + name + "' vanished after the first swipe");
        }
        swipeRightToLeft(again);
    }

    public void clickEditOnSwipedRow() {
        tapRealistic(ROW_EDIT, "Edit action on the swiped Holiday row", 10);
        if (!elementUtils.waitForPresence(EDIT_POPUP, 15)) {
            throw new IllegalStateException("Edit Holiday popup did not open after tapping Edit");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  POPUP — HOLIDAY NAME
    // ═══════════════════════════════════════════════════════════

    public String enterHolidayName(String name) {
        WebElement field = required(NAME_FIELD, "Holiday Name field", 10);
        keyboardUtils.clearAndType(field, name);
        return required(NAME_FIELD, "Holiday Name field", 5).getText();
    }

    public void clearHolidayName() {
        keyboardUtils.clearField(required(NAME_FIELD, "Holiday Name field", 10));
        String left = required(NAME_FIELD, "Holiday Name field", 5).getText();
        if (left != null && !left.isEmpty()) {
            throw new IllegalStateException("Holiday Name could not be cleared, it still holds: " + left);
        }
    }

    public String getHolidayNameValue() {
        return required(NAME_FIELD, "Holiday Name field", 10).getText();
    }

    public String getNameHint() {
        return required(NAME_FIELD, "Holiday Name field", 10).getAttribute("hint");
    }

    public String waitForNameHint(Predicate<String> done, int timeoutSecs) {
        String hint = poll(timeoutSecs, this::getNameHint, done);
        if (done.test(hint)) return hint;
        blurActiveField();
        return poll(3, this::getNameHint, done);
    }

    public boolean isHolidayNameReadOnly() {
        WebElement field = required(NAME_FIELD, "Holiday Name field", 10);
        return !field.isEnabled() && !"android.widget.EditText".equals(field.getAttribute("className"));
    }

    public void tapHolidayNameField() {
        tapRealistic(NAME_FIELD, "Holiday Name field", 10);
    }

    // ═══════════════════════════════════════════════════════════
    //  POPUP — HOLIDAY DATE
    // ═══════════════════════════════════════════════════════════

    public void clickHolidayDateField() {
        try {
            tapRealistic(DATE_CALENDAR_BTN, "the calendar button in the Holiday Date field", 10);
        } catch (NoSuchElementException notInTree) {
            blurActiveField();
            tapRealistic(DATE_CALENDAR_BTN, "the calendar button in the Holiday Date field", 10);
        }
        if (!elementUtils.waitForPresence(PICKER_OK, 10)) {
            throw new IllegalStateException("Date picker did not open after tapping the Holiday Date field's calendar button");
        }
    }

    public void doubleTapHolidayDateField() {
        doubleClickGestureElement(required(DATE_CALENDAR_BTN, "the calendar button in the Holiday Date field", 10));
        if (!elementUtils.waitForPresence(PICKER_OK, 10)) {
            throw new IllegalStateException("Date picker did not open after rapid taps on the Holiday Date field's calendar button");
        }
    }

    public String getHolidayDateValue() {
        return required(DATE_FIELD, "Holiday Date field", 10).getText();
    }

    public String getDateHint() {
        return required(DATE_FIELD, "Holiday Date field", 10).getAttribute("hint");
    }

    public String waitForDateHint(Predicate<String> done, int timeoutSecs) {
        String hint = poll(timeoutSecs, this::getDateHint, done);
        if (done.test(hint)) return hint;
        blurActiveField();
        return poll(3, this::getDateHint, done);
    }

    public boolean isHolidayDateReadOnly() {
        return !required(DATE_FIELD, "Holiday Date field", 10).isEnabled();
    }

    // ═══════════════════════════════════════════════════════════
    //  NATIVE DATE PICKER
    // ═══════════════════════════════════════════════════════════

    public boolean isDatePickerDisplayed() {
        return elementUtils.waitForPresence(PICKER_OK, 10);
    }

    public boolean isDatePickerClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(PICKER_OK, timeoutSecs);
    }

    public int getDatePickerCount() {
        return findAll(PICKER_OK).size();
    }

    public boolean isCalendarVisible() {
        return elementUtils.isPresent(PICKER_NEXT) && elementUtils.isPresent(PICKER_PREV)
                && findAll(PICKER_DAYS).size() >= 28;
    }

    public boolean isDatePickerOkVisible()     { return elementUtils.isPresent(PICKER_OK); }
    public boolean isDatePickerCancelVisible() { return elementUtils.isPresent(PICKER_CANCEL); }

    public String pickerHeaderDate() {
        String desc = required(PICKER_HEADER, "date picker header", 5).getAttribute("content-desc");
        String[] lines = desc.split("\n");
        return lines.length > 1 ? lines[1].trim() : "";
    }

    public static String headerFormat(LocalDate date) {
        return date.format(HEADER_DATE);
    }

    private YearMonth monthShown() {
        String desc = required(PICKER_MONTH, "date picker month", 5).getAttribute("content-desc");
        String[] lines = desc.split("\n");
        return YearMonth.parse(lines[lines.length - 1].trim(), MONTH_SHOWN);
    }

    private boolean showMonth(YearMonth target) {
        for (int step = 0; step < 36; step++) {
            YearMonth shown = monthShown();
            if (shown.equals(target)) return true;
            By arrow = target.isAfter(shown) ? PICKER_NEXT : PICKER_PREV;
            WebElement button = elementUtils.firstOrNull(arrow);
            if (button == null || !button.isEnabled()) return false;
            actionHelper.tapElementRealistic(button);
            poll(5, this::monthShown, now -> !now.equals(shown));
        }
        return monthShown().equals(target);
    }

    private WebElement dayCell(LocalDate date) {
        return elementUtils.waitForFirst(Locators.descriptionContaining(date.format(CELL_DATE)), 5);
    }

    public void selectDate(LocalDate date) {
        if (!showMonth(YearMonth.from(date))) {
            throw new IllegalStateException("The date picker cannot show " + YearMonth.from(date));
        }
        WebElement cell = dayCell(date);
        if (cell == null) {
            throw new NoSuchElementException("No calendar cell for " + date.format(CELL_DATE));
        }
        actionHelper.tapElementRealistic(cell);
        String expected = headerFormat(date);
        String shown = poll(5, this::pickerHeaderDate, expected::equals);
        if (!expected.equals(shown)) {
            throw new IllegalStateException("Tapped " + date.format(CELL_DATE)
                    + " but the picker header still reads '" + shown + "'");
        }
    }

    public Boolean dateCellEnabled(LocalDate date) {
        if (!showMonth(YearMonth.from(date))) return null;
        WebElement cell = dayCell(date);
        if (cell == null) {
            throw new NoSuchElementException("The picker shows " + YearMonth.from(date)
                    + " but has no cell for " + date.format(CELL_DATE));
        }
        return cell.isEnabled();
    }

    public void clickDatePickerOk() {
        tapRealistic(PICKER_OK, "date picker OK", 10);
        if (!elementUtils.waitForAbsence(PICKER_OK, 10)) {
            throw new IllegalStateException("Date picker did not close after OK");
        }
    }

    public void clickDatePickerCancel() {
        tapRealistic(PICKER_CANCEL, "date picker Cancel", 10);
        if (!elementUtils.waitForAbsence(PICKER_CANCEL, 10)) {
            throw new IllegalStateException("Date picker did not close after Cancel");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  POPUP — NATIONAL HOLIDAY SWITCH
    // ═══════════════════════════════════════════════════════════

    public void clickNationalHolidayToggle() {
        tapRealistic(NATIONAL_SWITCH, "Is National Holiday switch", 10);
    }

    public boolean isNationalSwitchLabelledAs(String label) {
        WebElement toggle = elementUtils.waitForFirst(NATIONAL_SWITCH, 10);
        WebElement caption = elementUtils.waitForFirst(AppiumBy.accessibilityId(label), 5);
        if (toggle == null || caption == null) return false;
        Rectangle s = toggle.getRect();
        int captionMiddle = caption.getRect().getY() + caption.getRect().getHeight() / 2;
        return captionMiddle >= s.getY() && captionMiddle <= s.getY() + s.getHeight();
    }

    // ═══════════════════════════════════════════════════════════
    //  POPUP — STATUS
    // ═══════════════════════════════════════════════════════════

    public String getStatusValue() {
        WebElement status = elementUtils.waitForFirst(STATUS_TOGGLE, 10);
        return status == null ? null : status.getAttribute("content-desc");
    }

    public void clickStatusButton() {
        tapRealistic(STATUS_TOGGLE, "Status control", 10);
    }

    public void clickYesChangeButton() {
        tapRealistic(YES_CHANGE, "'Yes, Change' button", 10);
    }

    // ═══════════════════════════════════════════════════════════
    //  POPUP — SUBMIT / SAVE / CLOSE
    // ═══════════════════════════════════════════════════════════

    public void clickSubmitButton() {
        try {
            tapRealistic(SUBMIT_BTN, "Submit/Save button", 10);
        } catch (NoSuchElementException notInTree) {
            blurActiveField();
            tapRealistic(SUBMIT_BTN, "Submit/Save button", 10);
        }
    }

    public void clickSubmitButtonMultipleTimes() {
        blurActiveField();
        WebElement submit = elementUtils.waitForFirst(SUBMIT_BTN, 10);
        if (submit == null) submit = required(SUBMIT_BTN, "Submit/Save button", 5);
        doubleClickGestureElement(submit);
    }

    public String formButtonCaption() {
        WebElement button = elementUtils.waitForFirst(SUBMIT_BTN, 10);
        return button == null ? null : button.getAttribute("content-desc");
    }

    public boolean isFormButtonPresent() {
        return elementUtils.isPresent(SUBMIT_BTN);
    }

    public boolean isCloseButtonVisible() {
        return elementUtils.waitForPresence(CLOSE_BTN, 5);
    }

    public void clickCloseButton() {
        tapRealistic(CLOSE_BTN, "popup Close (X)", 10);
    }

    // ═══════════════════════════════════════════════════════════
    //  EXIT CONFIRMATION
    // ═══════════════════════════════════════════════════════════

    public boolean isExitAlertDisplayed(int timeoutSecs) {
        return elementUtils.waitForPresence(EXIT_ALERT, timeoutSecs);
    }

    public boolean isExitAlertMessageShown() {
        return elementUtils.isPresent(EXIT_ALERT_TEXT);
    }

    public boolean isExitAlertPresentNow() {
        return elementUtils.isPresent(EXIT_ALERT);
    }

    public void confirmExit() {
        tapRealistic(EXIT_CONFIRM, "'Yes, Exit' on the Confirmation Alert", 5);
        if (!elementUtils.waitForAbsence(EXIT_ALERT, 8)) {
            throw new IllegalStateException("The Confirmation Alert stayed open after 'Yes, Exit'");
        }
    }

    public void dismissExitAlert() {
        tapRealistic(EXIT_DISMISS, "the Confirmation Alert's close button", 5);
    }

    public boolean waitForExitAlertGone(int timeoutSecs) {
        return elementUtils.waitForAbsence(EXIT_ALERT, timeoutSecs);
    }

    // ═══════════════════════════════════════════════════════════
    //  POPUP PRESENCE
    // ═══════════════════════════════════════════════════════════

    public boolean isEditPopupOpenNow() { return elementUtils.isPresent(EDIT_POPUP); }

    public boolean isViewHolidayPopupDisplayed() { return elementUtils.waitForPresence(VIEW_POPUP, 10); }

    public int getViewPopupCount() {
        return findAll(VIEW_POPUP).size();
    }

    public boolean isAnyPopupOpen() {
        return elementUtils.isPresent(ADD_POPUP) || elementUtils.isPresent(EDIT_POPUP)
                || elementUtils.isPresent(VIEW_POPUP);
    }

    public boolean waitForAllPopupsClosed(int timeoutSecs) {
        return !poll(timeoutSecs, this::isAnyPopupOpen, open -> !open);
    }

    public String popupHolidayId() {
        WebElement id = elementUtils.waitForFirst(HOLIDAY_ID, 10);
        return id == null ? null : id.getAttribute("content-desc");
    }

    public boolean isHolidayIdReadOnly() {
        WebElement id = elementUtils.waitForFirst(HOLIDAY_ID, 10);
        return id != null && !"android.widget.EditText".equals(id.getAttribute("className"));
    }

    public boolean areEditTextsAbsent() {
        return findAll(EDIT_TEXT).isEmpty();
    }

    public boolean isKeyboardShownWithin(int timeoutSecs) {
        return poll(timeoutSecs, keyboardUtils::isKeyboardVisible, Boolean::booleanValue);
    }

    // ═══════════════════════════════════════════════════════════
    //  SUCCESS SIGNALS
    // ═══════════════════════════════════════════════════════════

    public boolean waitForCreateSuccess(int timeoutSecs) {
        return waitForPopupToGiveWayToList(ADD_POPUP, timeoutSecs);
    }

    public boolean waitForUpdateSuccess(int timeoutSecs) {
        return waitForPopupToGiveWayToList(EDIT_POPUP, timeoutSecs);
    }

    private boolean waitForPopupToGiveWayToList(By popup, int timeoutSecs) {
        boolean gone = poll(timeoutSecs, () -> findAll(popup).isEmpty() && findAll(SUBMIT_BTN).isEmpty(),
                Boolean::booleanValue);
        if (!gone) return false;
        keyboardUtils.dismissKeyboardWithoutBack();
        return verifyReturnedToList();
    }

    // ═══════════════════════════════════════════════════════════
    //  SORT POPUP
    // ═══════════════════════════════════════════════════════════

    public void openSortPopup() {
        tapRealistic(SORT_BTN, "Sort button on the Holidays list", 10);
        if (!elementUtils.waitForPresence(SORT_APPLY, 10)) {
            throw new IllegalStateException("The Holiday Sort popup did not open");
        }
    }

    public boolean isSortPopupDisplayed() { return elementUtils.waitForPresence(SORT_APPLY, 10); }

    public boolean waitForSortPopupClosed(int timeoutSecs) { return elementUtils.waitForAbsence(SORT_APPLY, timeoutSecs); }

    private static String sortKey(String label) {
        String key = SORT_KEYS.get(label);
        if (key == null) throw new IllegalArgumentException("No Holiday sort option is called '" + label + "'");
        return key;
    }

    public boolean isSortOptionOffered(String label) {
        WebElement option = elementUtils.waitForFirst(Locators.id("sortWidget_option_" + sortKey(label)), 5);
        return option != null && label.equals(option.getAttribute("content-desc"));
    }

    public void chooseSort(String label, String direction) {
        String key = sortKey(label);
        String dir = direction.equalsIgnoreCase("asc") ? "asc" : "desc";
        tapRealistic(Locators.id("sortWidget_option_" + key), label + " sort option", 5);
        tapRealistic(Locators.id("sortWidget_" + dir + "Btn_" + key), label + " " + direction, 5);
    }

    public void applySort() {
        tapRealistic(SORT_APPLY, "Apply in the Sort popup", 5);
        if (!elementUtils.waitForAbsence(SORT_APPLY, 10)) {
            throw new IllegalStateException("The Holiday Sort popup stayed open after Apply");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  FILTER POPUP
    // ═══════════════════════════════════════════════════════════

    public void openFilterPopup() {
        tapRealistic(FILTER_BTN, "Filter button on the Holidays list", 10);
        if (!elementUtils.waitForPresence(FILTER_APPLY, 10)) {
            throw new IllegalStateException("The Holiday Filter popup did not open");
        }
    }

    public boolean isFilterPopupDisplayed() { return elementUtils.waitForPresence(FILTER_APPLY, 10); }

    public boolean waitForFilterPopupClosed(int timeoutSecs) { return elementUtils.waitForAbsence(FILTER_APPLY, timeoutSecs); }

    private static By filterChip(String label) {
        return AppiumBy.androidUIAutomator("new UiSelector().resourceIdMatches(\"filterWidget_filterChip_[0-9]+\")"
                + ".description(\"" + label + "\")");
    }

    public boolean isFilterChipUnderGroup(String chip, String group) {
        WebElement chipEl = elementUtils.waitForFirst(filterChip(chip), 5);
        WebElement groupEl = elementUtils.waitForFirst(AppiumBy.accessibilityId(group), 5);
        if (chipEl == null || groupEl == null) return false;
        int chipY = chipEl.getRect().getY();
        int groupY = groupEl.getRect().getY();
        if (chipY <= groupY) return false;
        for (String other : List.of("Holiday Type", "Status")) {
            if (other.equals(group)) continue;
            WebElement otherEl = elementUtils.firstOrNull(AppiumBy.accessibilityId(other));
            if (otherEl == null) continue;
            int otherY = otherEl.getRect().getY();
            if (otherY > groupY && chipY > otherY) return false;
        }
        return true;
    }

    public void selectFilterChip(String label) {
        tapRealistic(filterChip(label), "'" + label + "' filter chip", 5);
    }

    public void applyFilter() {
        tapRealistic(FILTER_APPLY, "Apply in the Filter popup", 5);
        if (!elementUtils.waitForAbsence(FILTER_APPLY, 10)) {
            throw new IllegalStateException("The Holiday Filter popup stayed open after Apply");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  COMPOSITE — SETUP
    // ═══════════════════════════════════════════════════════════

    public record CreatedHoliday(String name, LocalDate date) {}

    public CreatedHoliday createHoliday() {
        String name = DataGenerator.randomHolidayName();
        LocalDate date = LocalDate.now().plusDays(1 + (int) (System.nanoTime() % 21));
        clickAddButton();
        String landed = enterHolidayName(name);
        if (!name.equals(landed)) {
            throw new IllegalStateException("Setup typed '" + name + "' but the field holds '" + landed + "'");
        }
        clickHolidayDateField();
        selectDate(date);
        clickDatePickerOk();
        clickSubmitButton();
        if (!waitForCreateSuccess(45)) {
            throw new IllegalStateException("Setup failed: Holiday '" + name + "' was not created");
        }
        return new CreatedHoliday(name, date);
    }
}
