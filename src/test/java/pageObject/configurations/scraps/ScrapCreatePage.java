package pageObject.configurations.scraps;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import pageObject.BasePage;
import utilities.Locators;

import java.util.ArrayList;
import java.util.List;

public class ScrapCreatePage extends BasePage {

    public ScrapCreatePage(AndroidDriver driver) { super(driver); }

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — LIST SCREEN
    // ═══════════════════════════════════════════════════════════

    protected static final By LIST_SCREEN = Locators.descriptionContaining("All Scraps In The Unit");

    // App v1.0.21 / APMS__07 renamed scrapCard_* to scrapWidget_*; the list's own scrapPage_* ids are unchanged.
    protected static final By ROWS = Locators.idMatching("scrapWidget_scrapCard_.*");

    // the suffix was the literal "null" before the rename; match any suffix
    protected static final By ROW_EDIT = Locators.idMatching("scrapWidget_editBtn_.*");

    protected static final By ROW_DELETE = Locators.idMatching("scrapWidget_deleteBtn_.*");

    protected static final By LIST_ADD = Locators.BOTTOM_BAR_ADD;

    protected static final By LIST_SEARCH = Locators.BOTTOM_BAR_SEARCH;

    protected static final By LIST_SORT = Locators.BOTTOM_BAR_SORT;

    protected static final By LIST_FILTER = Locators.BOTTOM_BAR_FILTER;

    protected static final By SEARCH_FIELD = Locators.id("scrapPage_searchField");

    protected static final By EMPTY_STATE = Locators.descriptionContaining("No results found");

    protected static final By END_OF_LIST = Locators.description("End Of List");

    protected static final By ACTION_MENUS_MARKER = Locators.description("Action Menus");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — THE FORM
    // ═══════════════════════════════════════════════════════════

    protected static final By ADD_POPUP = Locators.descriptionContaining("Add New Scrap Item");

    protected static final By EDIT_POPUP = Locators.descriptionContaining("Edit Scrap Item");

    protected static final By VIEW_POPUP = Locators.descriptionContaining("View Scrap Item");

    protected static final By CLOSE_X = Locators.POPUP_TITLE_CLOSE;

    // were scrapForm_* before app v1.0.21
    protected static final By NAME_INPUT = Locators.id("addScrap_nameField");

    protected static final By DESC_INPUT = Locators.id("addScrap_descriptionField");

    protected static final By IMAGE_TILE = Locators.id("addImageTile_addBtn");

    protected static final By SUBMIT_BTN = Locators.description("Submit");

    protected static final By SAVE_BTN = Locators.description("Save");

    protected static final By RECORD_ID = Locators.descriptionStartingWith("#SCA");

    public static final String REQUIRED_MESSAGE = "This field is required";

    protected static final By REQUIRED_ERROR = Locators.description(REQUIRED_MESSAGE);

    protected static final By CONFIRMATION_ALERT = Locators.descriptionContaining("Confirmation Alert");

    protected static final By CONFIRMATION_MESSAGE =
            Locators.descriptionContaining("Any unsaved changes will be lost");

    protected static final By YES_EXIT = Locators.EXIT_CONFIRM;

    protected static final By IMAGE_GALLERY = Locators.descriptionContaining("Gallery");

    protected static final By IMAGE_CAMERA = Locators.descriptionContaining("Camera");

    protected static final By GALLERY_IMAGE = Locators.className("android.widget.ImageView");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — THE THREE DROPDOWNS
    // ═══════════════════════════════════════════════════════════

    public static final String SCRAP_TYPE = "Scrap Type";

    public static final String MATRICS = "Matrics";

    public static final String UOM = "UOM";

    protected static final By DROPDOWN_BARRIER = Locators.SCRIM_DISMISS;

    protected static final By ANY_BUTTON = Locators.className("android.widget.Button");

    public static final List<String> SCRAP_TYPES = List.of("Process", "Damage", "Rejected");

    public static final List<String> METRICS = List.of("None", "Length", "Weight");

    public static final List<String> UNITS = List.of(
            "Centimeter", "Grams", "Kilo grams", "Kilometer", "Liter", "Meters",
            "Milligram", "Milliliter", "Millimeter", "Nos", "Piece", "Set", "Unit");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — SORT AND FILTER
    // ═══════════════════════════════════════════════════════════

    protected static final By SORT_MARKER = Locators.descriptionContaining("Ascending");

    protected static final By SORT_APPLY = Locators.description("Apply");

    protected static final By SORT_ASCENDING = Locators.description("Asc");

    protected static final By SORT_DESCENDING = Locators.description("Desc");

    protected static final By FILTER_APPLY = Locators.FILTER_APPLY;

    protected static final By FILTER_CHIPS = Locators.idMatching("filterWidget_filterChip_.*");

    public static final List<String> SORT_FIELDS =
            List.of("Scrap Id", "Name", "Scrap Type", "Metric", "Uom", "Status");

    // ═══════════════════════════════════════════════════════════
    //  THE LIST
    // ═══════════════════════════════════════════════════════════

    public boolean isListScreenDisplayed() { return elementUtils.waitForPresence(LIST_SCREEN, 10); }

    public boolean isAddButtonVisible()    { return elementUtils.isPresent(LIST_ADD); }

    public boolean isSearchButtonVisible() { return elementUtils.isPresent(LIST_SEARCH); }

    public boolean isSortButtonVisible()   { return elementUtils.isPresent(LIST_SORT); }

    public boolean isFilterButtonVisible() { return elementUtils.isPresent(LIST_FILTER); }

    public boolean isCountBadgeVisible()   { return elementUtils.waitForPresence(LIST_SCREEN, 10); }

    public boolean isEmptyStateShown()     { return elementUtils.waitForPresence(EMPTY_STATE, 8); }

    public boolean isEndOfListShown()      { return elementUtils.isPresent(END_OF_LIST); }

    public void clickAdd() {
        closeSearch();
        if (!tapUntilOpens(LIST_ADD, ADD_POPUP, "the Add button") || !isAddFormDisplayed()) {
            throw new IllegalStateException(
                    "The Add New Scrap Item form did not open. On screen: " + visibleMessages());
        }
    }

    public void clickAddMultipleTimes() {
        closeSearch();
        WebElement add = elementUtils.waitForFirst(LIST_ADD, 10);
        if (add == null) {
            throw new NoSuchElementException("No Add button on the Scraps list.");
        }
        Point at = add.getLocation();
        Dimension box = add.getSize();
        for (int i = 0; i < 3; i++) {
            tapAt(at.getX() + box.getWidth() / 2, at.getY() + box.getHeight() / 2);
        }
    }

    public void clickSort()   { tapRequired(LIST_SORT, "the Sort button"); }

    public void clickFilter() { tapRequired(LIST_FILTER, "the Filter button"); }

    private List<WebElement> rows() {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(ROWS);
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    public int rowCount() { return rows().size(); }

    public List<String> rowDescriptions() {
        List<String> all = new ArrayList<>();
        for (WebElement row : rows()) {
            all.add(attribute(row, "content-desc"));
        }
        return all;
    }

    public String codeOf(String rowDescription)   { return lineOf(rowDescription, 0); }

    public String nameOf(String rowDescription)   { return lineOf(rowDescription, 1); }

    public String typeOf(String rowDescription)   { return valueBefore(rowDescription, "Scrap Type"); }

    public String metricOf(String rowDescription) { return valueBefore(rowDescription, "Metric"); }

    public String uomOf(String rowDescription)    { return valueBefore(rowDescription, "Uom"); }

    private String lineOf(String rowDescription, int index) {
        String[] lines = rowDescription.split("\n");
        return lines.length > index ? lines[index].trim() : "";
    }

    private String valueBefore(String rowDescription, String label) {
        String[] lines = rowDescription.split("\n");
        for (int i = 3; i < lines.length; i++) {
            if (lines[i].trim().equals(label)) return lines[i - 1].trim();
        }
        return "";
    }

    public int countRowsNamed(String name) {
        int found = 0;
        for (String desc : rowDescriptions()) {
            if (nameOf(desc).equals(name)) {
                found++;
            }
        }
        return found;
    }

    public int settledRowsNamed(String name, int expected) {
        int count = countRowsNamed(name);
        if (count == expected) {
            return count;
        }
        Integer settled = elementUtils.waitForValue("Scrap rows named " + name, 15,
                () -> countRowsNamed(name), n -> n == expected);
        return settled != null ? settled : count;
    }

    public WebElement rowNamed(String name) {
        for (WebElement row : rows()) {
            if (nameOf(attribute(row, "content-desc")).equals(name)) {
                return row;
            }
        }
        return null;
    }

    public WebElement requireRow(String name, String what) {
        WebElement row = elementUtils.waitUntil("Scrap row " + name, 12, d -> rowNamed(name));
        if (row != null) {
            return row;
        }
        throw new NoSuchElementException("No Scrap named \"" + name + "\" to be " + what
                + ". The list holds: " + rowDescriptions());
    }

    public WebElement requireRowAt(int index) {
        List<WebElement> all = rows();
        if (all.size() <= index) {
            throw new NoSuchElementException(
                    "The list holds " + all.size() + " row(s), so row " + index + " does not exist.");
        }
        return all.get(index);
    }

    public String rowDescriptionNamed(String name) {
        WebElement row = rowNamed(name);
        return row == null ? null : attribute(row, "content-desc");
    }

    public List<String> rowNames() {
        List<String> names = new ArrayList<>();
        for (String row : rowDescriptions()) {
            String name = nameOf(row);
            if (!name.isEmpty()) {
                names.add(name);
            }
        }
        return names;
    }

    public int listCount() {
        WebElement header = elementUtils.waitForFirst(LIST_SCREEN, 10);
        if (header == null) {
            throw new NoSuchElementException(
                    "The Scraps list is not on screen. On screen: " + visibleMessages());
        }
        for (String line : attribute(header, "content-desc").split("\n")) {
            if (line.trim().matches("[0-9]+")) {
                return Integer.parseInt(line.trim());
            }
        }
        throw new IllegalStateException("The list header carries no count: \""
                + attribute(header, "content-desc").replace("\n", " / ") + "\"");
    }

    /** The header count once the list behind it has loaded (see BasePage.settledHeaderCount). */
    public int settledCount() {
        return settledHeaderCount("Scraps", this::listCount, ROWS, 10);
    }

    public int settledListCount(int expected) {
        int count = listCount();
        if (count == expected) {
            return count;
        }
        Integer settled = elementUtils.waitForValue("Scraps list count " + expected, 10,
                this::listCount, n -> n == expected);
        return settled != null ? settled : count;
    }

    public void searchRecord(String name) { searchUtils.searchRecord(name); }

    public String findRecord(String name) {
        String row = rowDescriptionNamed(name);
        if (row != null) {
            return row;
        }
        for (int attempt = 1; attempt <= 2; attempt++) {
            searchRecord(name);
            row = elementUtils.waitUntil("Scrap row " + name, 10, d -> rowDescriptionNamed(name));
            if (row != null) {
                return row;
            }
            closeSearch();
        }
        return null;
    }

    public boolean recordExists(String name) { return findRecord(name) != null; }

    public String lookupReport(String name) {
        WebElement field = elementUtils.firstOrNull(SEARCH_FIELD);
        return "looking for \"" + name + "\""
             + "; search field " + (field == null ? "is CLOSED" : "holds \"" + attribute(field, "text") + "\"")
             + "; header says " + headerCount()
             + "; " + rowCount() + " row(s) rendered: " + rowDescriptions();
    }

    private String headerCount() {
        WebElement header = elementUtils.firstOrNull(LIST_SCREEN);
        return header == null ? "(no list header)"
                : "\"" + attribute(header, "content-desc").replace("\n", " / ") + "\"";
    }

    public boolean waitForRows() {
        return elementUtils.waitUntilTrue("Scrap rows", 12, () -> rowCount() > 0);
    }

    public void typeIntoSearch(String text) { searchUtils.typeSearchText(text); }

    public void closeSearch() { searchUtils.ensureSearchClosed(); }

    public boolean isSearchFieldOpen() { return elementUtils.isPresent(SEARCH_FIELD); }

    /**
     * A tap on a row is sometimes taken as a LONG PRESS — the hold is 120 ms by design but slips
     * past the 500 ms threshold on a loaded device — and that raises the Action Menus sheet
     * instead of the View popup. Dismiss it and tap again; three attempts, then give up loudly.
     */
    public void openRecord(String name) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            dismissActionMenusIfOpen();
            tapElementRealistic(requireRow(name, "opened"));
            if (elementUtils.isPresent(ACTION_MENUS_MARKER)) {
                continue;
            }
            if (isViewPopupDisplayed()) {
                return;
            }
        }
        dismissActionMenusIfOpen();
        throw new IllegalStateException("Three taps on \"" + name
                + "\" did not open the View popup. On screen: " + visibleMessages());
    }

    private void dismissActionMenusIfOpen() {
        if (!elementUtils.isPresent(ACTION_MENUS_MARKER)) {
            return;
        }
        Dimension screen = screenSize();
        tapAtRealistic(screen.getWidth() / 2, (int) (screen.getHeight() * 0.08));
        if (!elementUtils.waitForAbsence(ACTION_MENUS_MARKER, 8)) {
            throw new IllegalStateException(
                    "The Action Menus sheet will not close. On screen: " + visibleMessages());
        }
    }

    public void openRecordAt(int index) {
        tapElementRealistic(requireRowAt(index));
        if (!isViewPopupDisplayed()) {
            throw new IllegalStateException(
                    "Tapping row " + index + " did not open the View popup. On screen: " + visibleMessages());
        }
    }

    public void openRecordMultipleTimes(String name) {
        WebElement row = requireRow(name, "opened");
        Point at = row.getLocation();
        Dimension box = row.getSize();
        for (int i = 0; i < 3; i++) {
            tapAt(at.getX() + box.getWidth() / 2, at.getY() + box.getHeight() / 2);
        }
    }

    public int openViewPopupCount() { return countOf(VIEW_POPUP); }

    public void swipeRowOpen(String name) { swipeRightToLeft(requireRow(name, "swiped")); }

    public void swipeRowOpen(int index)   { swipeRightToLeft(requireRowAt(index)); }

    public void swipeRowClosed(String name) { swipeLeftToRight(requireRow(name, "swiped back")); }

    public void longPressRow(String name) { longPress(requireRow(name, "long pressed")); }

    public void longPressRow(int index)   { longPress(requireRowAt(index)); }

    public boolean isRowEditVisible()   { return elementUtils.waitForPresence(ROW_EDIT, 8); }

    public boolean isRowEditAbsent()    { return elementUtils.waitForAbsence(ROW_EDIT, 8); }

    public boolean isRowDeleteVisible() { return elementUtils.isPresent(ROW_DELETE); }

    public boolean isRowDeleteAbsent()  { return elementUtils.waitForAbsence(ROW_DELETE, 8); }

    public int openRowActionCount() { return countOf(ROW_EDIT); }

    public void clickRowEdit() {
        tapRequired(ROW_EDIT, "the row's Edit button");
        if (!isEditFormDisplayed()) {
            throw new IllegalStateException(
                    "Edit did not open the form. On screen: " + visibleMessages());
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  THE FORM
    // ═══════════════════════════════════════════════════════════

    public boolean isAddFormDisplayed() {
        return elementUtils.waitForPresence(ADD_POPUP, 10)
            && elementUtils.waitForPresence(SUBMIT_BTN, 15);
    }

    public boolean isEditFormDisplayed() {
        return elementUtils.waitForPresence(EDIT_POPUP, 10)
            && elementUtils.waitForPresence(SAVE_BTN, 20);
    }

    public boolean isViewPopupDisplayed() {
        return elementUtils.waitForPresence(VIEW_POPUP, 10)
            && elementUtils.waitForPresence(RECORD_ID, 20);
    }

    public boolean isAddFormClosed()   { return elementUtils.waitForAbsence(ADD_POPUP, 10); }

    public boolean isEditFormClosed()  { return elementUtils.waitForAbsence(EDIT_POPUP, 10); }

    public boolean isViewPopupClosed() { return elementUtils.waitForAbsence(VIEW_POPUP, 10); }

    public boolean isAddFormStillOpen() { return elementUtils.waitForPresence(SUBMIT_BTN, 8); }

    public boolean isEditFormStillOpen() { return elementUtils.waitForPresence(SAVE_BTN, 8); }

    public int openFormCount() { return countOf(ADD_POPUP); }

    public boolean isNameFieldVisible()        { return onForm(NAME_INPUT); }

    public boolean isDescriptionFieldVisible() { return onForm(DESC_INPUT); }

    public boolean isImageTileVisible()        { return onForm(IMAGE_TILE); }

    public boolean isImageTileAbsent()         { return elementUtils.waitForAbsence(IMAGE_TILE, 5); }

    public boolean isSubmitVisible()           { return elementUtils.isPresent(SUBMIT_BTN); }

    public boolean isSubmitAbsent()            { return elementUtils.waitForAbsence(SUBMIT_BTN, 5); }

    public boolean isSaveVisible()             { return elementUtils.isPresent(SAVE_BTN); }

    public boolean isSaveAbsent()              { return elementUtils.waitForAbsence(SAVE_BTN, 5); }

    public boolean isCloseVisible()            { return onForm(CLOSE_X); }

    public boolean isCloseAbsent()             { return elementUtils.waitForAbsence(CLOSE_X, 5); }

    private boolean onForm(By control) { return elementUtils.waitForPresence(control, 8); }

    public String recordIdText() { return readNode(RECORD_ID, "the Scrap ID"); }

    public String nameValue() { return readNode(NAME_INPUT, "Scrap Name"); }

    public String descriptionValue() { return readNode(DESC_INPUT, "Description"); }

    public String nameHint()        { return hintOf(NAME_INPUT); }

    public String descriptionHint() { return hintOf(DESC_INPUT); }

    public boolean doesNameHintCarryError() { return nameHint().contains("required"); }

    public boolean isNameFieldEditable() {
        return "android.widget.EditText".equals(classOf(NAME_INPUT)) && enabledOf(NAME_INPUT);
    }

    public boolean isNameFieldDisabledView() {
        return "android.view.View".equals(classOf(NAME_INPUT)) && !enabledOf(NAME_INPUT);
    }

    public boolean isDescriptionFieldDisabledView() {
        return "android.view.View".equals(classOf(DESC_INPUT)) && !enabledOf(DESC_INPUT);
    }

    public void tapNameField() { tapRequired(NAME_INPUT, "the Scrap Name field"); }

    public void tapDescriptionField() { tapRequired(DESC_INPUT, "the Description field"); }

    public void tapRecordId() { tapRequired(RECORD_ID, "the Scrap ID"); }

    public boolean isKeyboardShown() { return keyboardUtils.isKeyboardVisible(); }

    public void enterName(String name) { typeIntoField(NAME_INPUT, name, "Scrap Name"); }

    public void enterDescription(String description) {
        typeIntoField(DESC_INPUT, description, "Description");
    }

    private void typeIntoField(By locator, String value, String label) {
        WebElement field = elementUtils.waitForFirst(locator, 10);
        if (field == null) {
            throw new NoSuchElementException("No " + label + " field on the form.");
        }
        tapElementRealistic(field);
        field.sendKeys(value);
        keyboardUtils.dismissKeyboardWithoutBack();
    }

    public void clearName() { clearFieldAt(NAME_INPUT, "Scrap Name"); }

    public void clearDescription() { clearFieldAt(DESC_INPUT, "Description"); }

    private void clearFieldAt(By locator, String label) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            WebElement field = elementUtils.waitForFirst(locator, 10);
            if (field == null) {
                throw new NoSuchElementException("No " + label + " field on the form.");
            }
            tapElementRealistic(field);
            field.clear();
            if (attribute(field, "text").isEmpty()) {
                keyboardUtils.dismissKeyboardWithoutBack();
                return;
            }
            backspaceOut(field);
            if (attribute(field, "text").isEmpty()) {
                keyboardUtils.dismissKeyboardWithoutBack();
                return;
            }
        }
        keyboardUtils.dismissKeyboardWithoutBack();
        throw new IllegalStateException(label + " still reads \""
                + attribute(elementUtils.waitForFirst(locator, 5), "text") + "\" after being cleared.");
    }

    private void backspaceOut(WebElement field) {
        int left = attribute(field, "text").length();
        for (int i = 0; i < left + 2; i++) {
            driver.pressKey(new KeyEvent(AndroidKey.DEL));
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  THE DROPDOWNS
    // ═══════════════════════════════════════════════════════════

    public String dropdownLabel(String kind) {
        WebElement control = elementUtils.waitForFirst(controlFor(kind), 8);
        if (control == null) {
            throw new NoSuchElementException(
                    "No " + kind + " dropdown on the form. On screen: " + visibleMessages());
        }
        return attribute(control, "content-desc");
    }

    public String dropdownSelection(String kind) {
        String[] lines = dropdownLabel(kind).split("\n");
        if (lines.length < 2) {
            return "";
        }
        return lines[1].replace(", " + REQUIRED_MESSAGE, "").trim();
    }

    public boolean doesDropdownCarryError(String kind) {
        return dropdownLabel(kind).contains(REQUIRED_MESSAGE);
    }

    public boolean isDropdownMandatory(String kind) {
        return dropdownLabel(kind).split("\n")[0].contains("*");
    }

    protected By controlFor(String kind) { return Locators.descriptionStartingWith(kind); }

    public boolean isDropdownOpen() { return elementUtils.waitForPresence(DROPDOWN_BARRIER, 5); }

    public boolean isDropdownClosed() { return elementUtils.waitForAbsence(DROPDOWN_BARRIER, 8); }

    public boolean openDropdown(String kind) {
        if (isDropdownOpenNow()) {
            return true;
        }
        optionsThisOpen.clear();
        for (int attempt = 1; attempt <= 3; attempt++) {
            WebElement control = elementUtils.waitForFirst(controlFor(kind), 10);
            if (control == null) {
                throw new NoSuchElementException(
                        "No " + kind + " dropdown on the form. On screen: " + visibleMessages());
            }
            Point at = control.getLocation();
            Dimension box = control.getSize();
            tapAtRealistic(at.getX() + box.getWidth() / 2, at.getY() + box.getHeight() / 2);
            if (elementUtils.waitForPresence(DROPDOWN_BARRIER, 4)) {
                return true;
            }
        }
        return false;
    }

    public void openDropdownOrFail(String kind) {
        if (!openDropdown(kind)) {
            throw new IllegalStateException("Three taps on the " + kind
                    + " dropdown opened no options. On screen: " + visibleMessages());
        }
    }

    public void openDropdownMultipleTimes(String kind) {
        WebElement control = elementUtils.waitForFirst(controlFor(kind), 10);
        if (control == null) {
            throw new NoSuchElementException("No " + kind + " dropdown on the form.");
        }
        Point at = control.getLocation();
        Dimension box = control.getSize();
        for (int i = 0; i < 3; i++) {
            tapAt(at.getX() + box.getWidth() / 2, at.getY() + box.getHeight() / 2);
        }
    }

    public int openDropdownCount() { return countOf(DROPDOWN_BARRIER); }

    private boolean isDropdownOpenNow() { return countOf(DROPDOWN_BARRIER) > 0; }

    private final List<String> optionsThisOpen = new ArrayList<>();

    public List<String> dropdownOptions() {
        if (!isDropdownOpenNow()) {
            throw new IllegalStateException(
                    "No dropdown is open to read. On screen: " + visibleMessages());
        }
        if (!optionsThisOpen.isEmpty()) {
            return new ArrayList<>(optionsThisOpen);
        }
        List<String> offered = new ArrayList<>(visibleOptions());
        for (int drag = 0; drag < 6; drag++) {
            int before = offered.size();
            Rectangle box = optionsBox();
            dragFromTo(box.getX() + box.getWidth() / 2, box.getY() + box.getHeight() - 30,
                       box.getX() + box.getWidth() / 2, box.getY() + 30);
            for (String option : visibleOptions()) {
                if (!offered.contains(option)) {
                    offered.add(option);
                }
            }
            if (offered.size() == before) {
                break;
            }
        }
        optionsThisOpen.clear();
        optionsThisOpen.addAll(offered);
        return offered;
    }

    private List<String> visibleOptions() {
        List<String> out = new ArrayList<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement button : driver.findElements(ANY_BUTTON)) {
                String desc = attribute(button, "content-desc");
                if (desc.isEmpty() || desc.equals("Dismiss") || out.contains(desc)) {
                    continue;
                }
                out.add(desc);
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return out;
    }

    private Rectangle optionsBox() {
        int left = Integer.MAX_VALUE, right = 0, top = Integer.MAX_VALUE, bottom = 0;
        elementUtils.disableImplicitWait();
        try {
            for (WebElement button : driver.findElements(ANY_BUTTON)) {
                if ("Dismiss".equals(attribute(button, "content-desc"))) {
                    continue;
                }
                Rectangle box = button.getRect();
                left = Math.min(left, box.getX());
                right = Math.max(right, box.getX() + box.getWidth());
                top = Math.min(top, box.getY());
                bottom = Math.max(bottom, box.getY() + box.getHeight());
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        if (right == 0) {
            throw new IllegalStateException("The open dropdown offers no options to measure.");
        }
        return new Rectangle(left, top, bottom - top, right - left);
    }

    public void selectOption(String kind, String value) {
        openDropdownOrFail(kind);
        By option = Locators.description(value);
        for (int drag = 0; drag < 8 && !elementUtils.isPresent(option); drag++) {
            List<String> before = visibleOptions();
            Rectangle box = optionsBox();
            dragFromTo(box.getX() + box.getWidth() / 2, box.getY() + box.getHeight() - 30,
                       box.getX() + box.getWidth() / 2, box.getY() + 30);
            if (visibleOptions().equals(before)) {
                break;
            }
        }
        if (!elementUtils.isPresent(option)) {
            throw new NoSuchElementException("The " + kind + " dropdown offers no \"" + value
                    + "\". It offers: " + dropdownOptions());
        }
        tapRequired(option, "the " + kind + " option \"" + value + "\"");
        optionsThisOpen.clear();
        dismissDropdownIfOpen();
        if (!value.equals(dropdownSelection(kind))) {
            throw new IllegalStateException("Tapped \"" + value + "\" but the " + kind
                    + " dropdown reads \"" + dropdownLabel(kind).replace("\n", " / ") + "\".");
        }
    }

    public void dismissDropdown() {
        optionsThisOpen.clear();
        if (!isDropdownOpenNow()) {
            return;
        }
        Rectangle box = optionsBox();
        int x = box.getX() > 60 ? box.getX() / 2 : 30;
        int y = box.getY() > 200 ? box.getY() / 2 : 200;
        tapAtRealistic(x, y);
        if (!isDropdownClosed()) {
            throw new IllegalStateException(
                    "The dropdown options are still open after the barrier was tapped at "
                    + x + "," + y + ".");
        }
    }

    private void dismissDropdownIfOpen() {
        if (isDropdownOpenNow()) {
            dismissDropdown();
        }
    }

    public boolean doesDropdownStayShut(String kind) {
        WebElement control = elementUtils.waitForFirst(controlFor(kind), 10);
        if (control == null) {
            throw new NoSuchElementException(
                    "No " + kind + " dropdown on the form. On screen: " + visibleMessages());
        }
        Point at = control.getLocation();
        Dimension box = control.getSize();
        tapAtRealistic(at.getX() + box.getWidth() / 2, at.getY() + box.getHeight() / 2);
        return !elementUtils.waitForPresence(DROPDOWN_BARRIER, 5);
    }

    // ═══════════════════════════════════════════════════════════
    //  SUBMIT, SAVE AND CLOSE
    // ═══════════════════════════════════════════════════════════

    public void clickSubmit() {
        keyboardUtils.hideKeyboardOnly();
        tapRequired(SUBMIT_BTN, "the Submit button");
    }

    public void clickSubmitMultipleTimes() { tapThreeTimes(SUBMIT_BTN, "Submit"); }

    public void clickSave() {
        keyboardUtils.hideKeyboardOnly();
        tapRequired(SAVE_BTN, "the Save button");
    }

    public void clickSaveMultipleTimes() { tapThreeTimes(SAVE_BTN, "Save"); }

    private void tapThreeTimes(By locator, String label) {
        keyboardUtils.hideKeyboardOnly();
        WebElement button = elementUtils.waitForFirst(locator, 10);
        if (button == null) {
            throw new NoSuchElementException("No " + label + " button on the form.");
        }
        Point at = button.getLocation();
        Dimension box = button.getSize();
        for (int i = 0; i < 3; i++) {
            tapAt(at.getX() + box.getWidth() / 2, at.getY() + box.getHeight() / 2);
        }
    }

    public void clickClose() { tapRequired(CLOSE_X, "the popup close X"); }

    public boolean waitForSaved(By form) {
        return elementUtils.waitForAbsence(form, 20) && elementUtils.waitForPresence(LIST_SCREEN, 10);
    }

    public boolean waitForCreateSaved() { return waitForSaved(ADD_POPUP); }

    public boolean waitForUpdateSaved() { return waitForSaved(EDIT_POPUP); }

    // ═══════════════════════════════════════════════════════════
    //  VALIDATION AND THE CONFIRMATION ALERT
    // ═══════════════════════════════════════════════════════════

    public boolean isNameErrorShown()  { return waitForNameError(true); }

    public boolean isNameErrorAbsent() { return waitForNameError(false); }

    private boolean waitForNameError(boolean wanted) {
        // A form that is not on screen must still fail the step as such, not read as "no error".
        NoSuchElementException[] formGone = { null };
        boolean reached = elementUtils.waitUntilTrue("Scrap Name error " + wanted, 6, () -> {
            try {
                return nameFieldCarriesAnError() == wanted;
            } catch (NoSuchElementException e) {
                formGone[0] = e;
                return true;
            }
        });
        if (formGone[0] != null) {
            throw formGone[0];
        }
        return reached;
    }

    private boolean nameFieldCarriesAnError() {
        WebElement scrapType = elementUtils.firstOrNull(controlFor(SCRAP_TYPE));
        if (scrapType == null) {
            throw new NoSuchElementException(
                    "The form is not on screen, so the Scrap Name field cannot be read. On screen: "
                    + visibleMessages());
        }
        int firstDropdownTop = scrapType.getRect().getY();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement error : driver.findElements(REQUIRED_ERROR)) {
                if (error.getRect().getY() < firstDropdownTop) {
                    return true;
                }
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return false;
    }

    public int validationErrorCount() { return countOf(REQUIRED_ERROR); }

    public boolean isConfirmationAlertDisplayed() {
        return elementUtils.waitForPresence(CONFIRMATION_ALERT, 8);
    }

    public boolean isConfirmationAlertAbsent() {
        return elementUtils.waitForAbsence(CONFIRMATION_ALERT, 6);
    }

    public String confirmationMessage() {
        return readNode(CONFIRMATION_MESSAGE, "the confirmation message");
    }

    public void clickYesExit() {
        tapRequired(YES_EXIT, "the \"Yes, Exit\" button");
        if (!isConfirmationAlertAbsent()) {
            throw new IllegalStateException("The Confirmation Alert is still up after Yes, Exit.");
        }
    }

    public void dismissConfirmationAlert() {
        WebElement alert = elementUtils.waitForFirst(CONFIRMATION_ALERT, 8);
        if (alert == null) {
            throw new NoSuchElementException("No Confirmation Alert is on screen to dismiss.");
        }
        Point at = alert.getLocation();
        Dimension box = alert.getSize();
        tapAtRealistic(at.getX() + box.getWidth() - box.getHeight() / 2,
                       at.getY() + box.getHeight() / 2);
        if (!isConfirmationAlertAbsent()) {
            throw new IllegalStateException(
                    "The Confirmation Alert is still up after its X was tapped. On screen: "
                    + visibleMessages());
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  THE IMAGE TILE
    // ═══════════════════════════════════════════════════════════

    public void clickImageTile() { tapRequired(IMAGE_TILE, "the Add Image tile"); }

    public boolean areImageSourceOptionsDisplayed() {
        return elementUtils.waitForPresence(IMAGE_CAMERA, 8)
            || elementUtils.waitForPresence(IMAGE_GALLERY, 8);
    }

    public boolean areImageSourceOptionsClosed() {
        return elementUtils.waitForAbsence(IMAGE_GALLERY, 8);
    }

    public void dismissImageSourceOptions() {
        Dimension screen = screenSize();
        tapAtRealistic(screen.getWidth() / 2, (int) (screen.getHeight() * 0.12));
    }

    public void chooseFirstGalleryImage() {
        tapRequired(IMAGE_GALLERY, "the Gallery option");
        WebElement first = elementUtils.waitForFirst(GALLERY_IMAGE, 15);
        if (first == null) {
            throw new NoSuchElementException("The gallery offered no image to choose.");
        }
        tapElementRealistic(first);
    }

    public boolean isImageAttached() {
        WebElement tile = elementUtils.firstOrNull(IMAGE_TILE);
        return tile != null && !attribute(tile, "content-desc").contains("Add Image");
    }

    // ═══════════════════════════════════════════════════════════
    //  SORT
    // ═══════════════════════════════════════════════════════════

    public boolean isSortPopupDisplayed() {
        return elementUtils.waitForPresence(SORT_MARKER, 8)
            && elementUtils.waitForPresence(SORT_APPLY, 8);
    }

    public boolean isSortPopupClosed() { return elementUtils.waitForAbsence(SORT_MARKER, 8); }

    public boolean isSortApplyVisible() { return elementUtils.isPresent(SORT_APPLY); }

    public boolean isFilterApplyVisible() { return elementUtils.isPresent(FILTER_APPLY); }

    public boolean doesSortOfferField(String field) {
        return elementUtils.isPresent(Locators.description(field));
    }

    public int sortDirectionCount() { return countOf(SORT_ASCENDING); }

    public void sortBy(String field, boolean ascending) {
        if (!isSortPopupDisplayed()) {
            clickSort();
        }
        WebElement label = elementUtils.waitForFirst(Locators.description(field), 8);
        if (label == null) {
            throw new NoSuchElementException(
                    "The Sort popup offers no \"" + field + "\". On screen: " + visibleMessages());
        }
        int top = label.getLocation().getY();
        int bottom = top + label.getSize().getHeight();
        WebElement choice = null;
        for (WebElement option : driver.findElements(ascending ? SORT_ASCENDING : SORT_DESCENDING)) {
            int centre = option.getLocation().getY() + option.getSize().getHeight() / 2;
            if (centre >= top && centre <= bottom) {
                choice = option;
                break;
            }
        }
        if (choice == null) {
            throw new NoSuchElementException("No " + (ascending ? "Asc" : "Desc")
                    + " control sits beside \"" + field + "\" on the Sort popup.");
        }
        tapElementRealistic(choice);
    }

    public void applySort() {
        tapRequired(SORT_APPLY, "the Sort popup's Apply button");
        if (!isSortPopupClosed()) {
            throw new IllegalStateException("The Sort popup stayed open after Apply.");
        }
        if (!elementUtils.waitForPresence(LIST_SCREEN, 10)) {
            throw new IllegalStateException("Apply did not return to the Scraps list.");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  FILTER
    // ═══════════════════════════════════════════════════════════

    public boolean isFilterPopupDisplayed() { return elementUtils.waitForPresence(FILTER_APPLY, 8); }

    public boolean isFilterPopupClosed()    { return elementUtils.waitForAbsence(FILTER_APPLY, 8); }

    public boolean doesFilterOfferGroup(String group) {
        return elementUtils.isPresent(Locators.description(group));
    }

    public List<String> filterChipLabels() {
        List<String> labels = new ArrayList<>();
        for (WebElement chip : filterChips()) {
            labels.add(attribute(chip, "content-desc"));
        }
        return labels;
    }

    private List<WebElement> filterChips() {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(FILTER_CHIPS);
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    private WebElement chipLabelled(String label) {
        for (WebElement chip : filterChips()) {
            if (label.equals(attribute(chip, "content-desc"))) {
                return chip;
            }
        }
        return null;
    }

    public boolean isEveryFilterChipUnselected() {
        for (WebElement chip : filterChips()) {
            if ("true".equals(attribute(chip, "selected"))) {
                return false;
            }
        }
        return true;
    }

    public boolean isFilterChipSelected(String label) {
        WebElement chip = chipLabelled(label);
        if (chip == null) {
            throw new NoSuchElementException("The Filter popup offers no \"" + label
                    + "\" chip. It offers: " + filterChipLabels());
        }
        return "true".equals(attribute(chip, "selected"));
    }

    public void selectFilterChip(String label) {
        if (!isFilterPopupDisplayed()) {
            clickFilter();
        }
        WebElement chip = chipLabelled(label);
        if (chip == null) {
            throw new NoSuchElementException("The Filter popup offers no \"" + label
                    + "\" chip. It offers: " + filterChipLabels());
        }
        tapElementRealistic(chip);
    }

    public void applyFilter() {
        tapRequired(FILTER_APPLY, "the Filter popup's Apply button");
        if (!isFilterPopupClosed()) {
            throw new IllegalStateException("The Filter popup stayed open after Apply.");
        }
        if (!elementUtils.waitForPresence(LIST_SCREEN, 10)) {
            throw new IllegalStateException("Apply did not return to the Scraps list.");
        }
    }

    public void clearFilter() {
        clickFilter();
        if (!isFilterPopupDisplayed()) {
            throw new IllegalStateException("The Filter popup did not open to be cleared.");
        }
        for (WebElement chip : filterChips()) {
            if ("true".equals(attribute(chip, "selected"))) {
                tapElementRealistic(chip);
            }
        }
        applyFilter();
    }

    public void dismissPopup() {
        tapRequired(CLOSE_X, "the popup's close X");
    }

    // ═══════════════════════════════════════════════════════════
    //  SHARED HELPERS
    // ═══════════════════════════════════════════════════════════

    public String onScreen() { return visibleMessages(); }

    protected int countOf(By locator) {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(locator).size();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    protected String readNode(By locator, String label) {
        WebElement node = elementUtils.waitForFirst(locator, 10);
        if (node == null) {
            throw new NoSuchElementException(
                    "The " + label + " is not on screen. On screen: " + visibleMessages());
        }
        String shown = attribute(node, "text");
        return shown.isEmpty() ? attribute(node, "content-desc") : shown;
    }

    private String hintOf(By field) {
        WebElement node = elementUtils.waitForFirst(field, 8);
        if (node == null) {
            throw new NoSuchElementException(
                    "The field is not on screen. On screen: " + visibleMessages());
        }
        return attribute(node, "hint");
    }

    private String classOf(By locator) {
        WebElement node = elementUtils.waitForFirst(locator, 10);
        if (node == null) {
            throw new NoSuchElementException(
                    "The field is not on screen. On screen: " + visibleMessages());
        }
        return attribute(node, "class");
    }

    private boolean enabledOf(By locator) {
        WebElement node = elementUtils.waitForFirst(locator, 10);
        if (node == null) {
            throw new NoSuchElementException(
                    "The field is not on screen. On screen: " + visibleMessages());
        }
        return "true".equals(attribute(node, "enabled"));
    }

    protected Dimension screenSize() { return driver.manage().window().getSize(); }

    protected String attribute(WebElement element, String name) {
        try {
            String value = element.getAttribute(name);
            return value == null || value.equals("null") ? "" : value.trim();
        } catch (Exception stale) {
            return "";
        }
    }
}
