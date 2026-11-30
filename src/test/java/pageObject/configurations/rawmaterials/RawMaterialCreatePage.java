package pageObject.configurations.rawmaterials;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
import pageObject.BasePage;
import utilities.Locators;

import java.util.ArrayList;
import java.util.List;

public class RawMaterialCreatePage extends BasePage {

    public RawMaterialCreatePage(AndroidDriver driver) { super(driver); }

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — LIST SCREEN
    // ═══════════════════════════════════════════════════════════

    protected static final By LIST_SCREEN = Locators.descriptionContaining("All Raw Materials In The Unit");

    // App v1.0.21 / APMS__07 renamed rawMaterialCard_* to rawWidget_* and dropped the page's own bottom-bar
    // key (rawMaterialPage_*): the list now carries the shared bottomBarConf_* ids, like Holidays and Operators.
    protected static final By ROWS = Locators.idMatching("rawWidget_rawCard_.*");

    // the suffix was the literal "null" before the rename; match any suffix
    protected static final By ROW_EDIT = Locators.idMatching("rawWidget_editBtn_.*");

    protected static final By ROW_DELETE = Locators.idMatching("rawWidget_deleteBtn_.*");

    protected static final By LIST_ADD = Locators.BOTTOM_BAR_ADD;

    protected static final By LIST_SEARCH = Locators.BOTTOM_BAR_SEARCH;

    protected static final By LIST_SORT = Locators.BOTTOM_BAR_SORT;

    protected static final By LIST_FILTER = Locators.BOTTOM_BAR_FILTER;

    protected static final By EMPTY_STATE = Locators.descriptionContaining("No results found");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — THE FORM
    // ═══════════════════════════════════════════════════════════

    protected static final By ADD_POPUP = Locators.descriptionContaining("Add New Raw Material");

    protected static final By EDIT_POPUP = Locators.descriptionContaining("Edit Raw Material");

    protected static final By VIEW_POPUP = Locators.descriptionContaining("View Raw Material");

    protected static final By CLOSE_X = Locators.POPUP_TITLE_CLOSE;

    // were rawMaterialForm_* before app v1.0.21
    protected static final By NAME_INPUT = Locators.id("addRawMaterial_nameField");

    protected static final By DESC_INPUT = Locators.id("addRawMaterial_descriptionField");

    protected static final By UOM_CONTROL = Locators.descriptionStartingWith("UOM *");

    protected static final By IMAGE_TILE = Locators.id("addImageTile_addBtn");

    protected static final By SUBMIT_BTN = Locators.description("Submit");

    protected static final By SAVE_BTN = Locators.description("Save");

    protected static final By RECORD_ID = Locators.descriptionStartingWith("#RMA");

    protected static final By SHEET_DISMISS = Locators.SCRIM_DISMISS;

    protected static final By SHEET_APPLY = Locators.description("Apply");

    protected static final By SORT_ASCENDING = Locators.description("Asc");

    protected static final By SORT_DESCENDING = Locators.description("Desc");

    protected static final By SORT_SHEET_MARKER = Locators.descriptionContaining("Ascending");

    protected static final By FILTER_SHEET_MARKER = Locators.description("Active");

    protected static final By IMAGE_GALLERY = Locators.descriptionContaining("Gallery");

    protected static final By IMAGE_CAMERA = Locators.descriptionContaining("Camera");

    protected static final By GALLERY_IMAGE = Locators.className("android.widget.ImageView");

    protected static final By REQUIRED_ERROR = Locators.description("This field is required");

    protected static final By UOM_ERROR = Locators.description("Please select a UOM");

    protected static final By CONFIRMATION_ALERT = Locators.descriptionContaining("Confirmation Alert");

    protected static final By CONFIRMATION_MESSAGE =
            Locators.descriptionContaining("Any unsaved changes will be lost");

    protected static final By YES_EXIT = Locators.EXIT_CONFIRM;

    public static final List<String> UNITS = List.of(
            "Centimeter", "Grams", "Kilo grams", "Kilometer", "Liter",
            "Meters", "Milligram", "Milliliter", "Millimeter");

    protected static final By UOM_ANY_OPTION = Locators.descriptionMatching(String.join("|", UNITS));

    // ═══════════════════════════════════════════════════════════
    //  THE LIST
    // ═══════════════════════════════════════════════════════════

    public boolean isListScreenDisplayed()  { return elementUtils.waitForPresence(LIST_SCREEN, 10); }

    public boolean isAddButtonVisible()     { return elementUtils.isPresent(LIST_ADD); }

    public boolean isSearchButtonVisible()  { return elementUtils.isPresent(LIST_SEARCH); }

    public boolean isSortButtonVisible()    { return elementUtils.isPresent(LIST_SORT); }

    public boolean isFilterButtonVisible()  { return elementUtils.isPresent(LIST_FILTER); }

    public boolean isEmptyStateShown()      { return elementUtils.waitForPresence(EMPTY_STATE, 8); }

    public void clickAdd() {
        tapRequired(LIST_ADD, "the Add button");
        if (!isAddFormDisplayed()) {
            throw new IllegalStateException(
                    "The Add New Raw Material form did not open. On screen: " + visibleMessages());
        }
    }

    public void clickAddMultipleTimes() {
        WebElement add = elementUtils.waitForFirst(LIST_ADD, 10);
        if (add == null) {
            throw new NoSuchElementException("No Add button on the Raw Materials list.");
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
        Integer settled = elementUtils.waitForValue("Raw Material rows named " + name, 15,
                () -> countRowsNamed(name), n -> n == expected);
        return settled != null ? settled : count;
    }

    public String nameOf(String rowDescription) {
        String[] lines = rowDescription.split("\n");
        if (lines.length < 2) {
            return "";
        }
        String withUnit = lines[1];
        int bracket = withUnit.lastIndexOf(" (");
        return bracket < 0 ? "" : withUnit.substring(0, bracket);
    }

    public String unitOf(String rowDescription) {
        String[] lines = rowDescription.split("\n");
        if (lines.length < 2 || !lines[1].endsWith(")")) {
            return "";
        }
        String withUnit = lines[1];
        int bracket = withUnit.lastIndexOf(" (");
        return bracket < 0 ? "" : withUnit.substring(bracket + 2, withUnit.length() - 1);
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
        WebElement row = elementUtils.waitUntil("Raw Material row " + name, 12, d -> rowNamed(name));
        if (row != null) {
            return row;
        }
        throw new NoSuchElementException("No Raw Material named \"" + name + "\" to be " + what
                + ". The list holds: " + rowDescriptions());
    }

    public void searchRecord(String name) { searchUtils.searchRecord(name); }

    public void typeIntoSearch(String text) { searchUtils.typeSearchText(text); }

    public void closeSearch() { searchUtils.ensureSearchClosed(); }

    public int listCount() {
        WebElement header = elementUtils.waitForFirst(LIST_SCREEN, 10);
        if (header == null) {
            throw new NoSuchElementException(
                    "The Raw Materials list is not on screen. On screen: " + visibleMessages());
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
        return settledHeaderCount("Raw Materials", this::listCount, ROWS, 10);
    }

    public int settledListCount(int expected) {
        int count = listCount();
        if (count == expected) {
            return count;
        }
        Integer settled = elementUtils.waitForValue("Raw Materials list count " + expected, 10,
                this::listCount, n -> n == expected);
        return settled != null ? settled : count;
    }

    public String rowDescriptionNamed(String name) {
        WebElement row = rowNamed(name);
        return row == null ? null : attribute(row, "content-desc");
    }

    public boolean isOptionsSheetDisplayed(String kind) {
        return elementUtils.waitForPresence(SHEET_APPLY, 8)
            && elementUtils.waitForPresence(sheetMarker(kind), 8);
    }

    public boolean isOptionsSheetClosed(String kind) {
        return elementUtils.waitForAbsence(SHEET_APPLY, 8)
            && elementUtils.waitForAbsence(sheetMarker(kind), 8);
    }

    private By sheetMarker(String kind) {
        return "Sort".equals(kind) ? SORT_SHEET_MARKER : FILTER_SHEET_MARKER;
    }

    public void dismissSheet() {
        tapRequired(CLOSE_X, "the sheet's close X");
        if (!elementUtils.waitForAbsence(SHEET_APPLY, 8)) {
            throw new IllegalStateException(
                    "The sheet is still open after its close X was tapped. On screen: " + visibleMessages());
        }
    }

    public void sortBy(String field, boolean ascending) {
        if (!isOptionsSheetDisplayed("Sort")) {
            clickSort();
        }
        WebElement label = elementUtils.waitForFirst(Locators.description(field), 8);
        if (label == null) {
            throw new NoSuchElementException(
                    "The Sort sheet offers no \"" + field + "\". On screen: " + visibleMessages());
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
                    + " control sits beside \"" + field + "\" on the Sort sheet.");
        }
        tapElementRealistic(choice);
        applySheet();
    }

    public void filterBy(String status) {
        if (!isOptionsSheetDisplayed("Filter")) {
            clickFilter();
        }
        tapRequired(Locators.description(status), "the \"" + status + "\" filter chip");
        applySheet();
    }

    private void applySheet() {
        tapRequired(SHEET_APPLY, "the sheet's Apply button");
        if (!elementUtils.waitForAbsence(SHEET_APPLY, 10)) {
            throw new IllegalStateException(
                    "The sheet stayed open after Apply. On screen: " + visibleMessages());
        }
        if (!elementUtils.waitForPresence(LIST_SCREEN, 10)) {
            throw new IllegalStateException("Apply did not return to the Raw Materials list.");
        }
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

    public String onScreen() { return visibleMessages(); }

    public boolean waitForCreateSaved() { return waitForSaved(ADD_POPUP); }

    public void openRecord(String name) {
        tapElementRealistic(requireRow(name, "opened"));
        if (!isViewPopupDisplayed()) {
            throw new IllegalStateException(
                    "Tapping \"" + name + "\" did not open the View popup. On screen: " + visibleMessages());
        }
    }

    public void swipeRowOpen(String name) {
        swipeRightToLeft(requireRow(name, "swiped"));
    }

    public void swipeRowOpen(int index) {
        List<WebElement> all = rows();
        if (all.size() <= index) {
            throw new NoSuchElementException(
                    "The list holds " + all.size() + " row(s), so row " + index + " cannot be swiped.");
        }
        swipeRightToLeft(all.get(index));
    }

    public boolean isRowEditVisible()   { return elementUtils.waitForPresence(ROW_EDIT, 8); }

    public boolean isRowDeleteVisible() { return elementUtils.isPresent(ROW_DELETE); }

    public int openRowActionCount() {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(ROW_EDIT).size();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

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
            && elementUtils.waitForPresence(SAVE_BTN, 15);
    }

    public boolean isViewPopupDisplayed() {
        return elementUtils.waitForPresence(VIEW_POPUP, 10)
            && elementUtils.waitForPresence(RECORD_ID, 15);
    }

    public boolean waitForFormClosed(By form, int timeoutSecs) {
        return elementUtils.waitForAbsence(form, timeoutSecs);
    }

    public boolean isAddFormClosed()  { return waitForFormClosed(ADD_POPUP, 10); }

    public boolean isEditFormClosed() { return waitForFormClosed(EDIT_POPUP, 10); }

    public boolean isViewPopupClosed() { return waitForFormClosed(VIEW_POPUP, 10); }

    public int openFormCount() {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(ADD_POPUP).size();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    public boolean isNameFieldVisible()        { return onForm(NAME_INPUT); }

    public boolean isDescriptionFieldVisible() { return onForm(DESC_INPUT); }

    public boolean isUomControlVisible()       { return onForm(UOM_CONTROL); }

    public boolean isImageTileVisible()        { return onForm(IMAGE_TILE); }

    public boolean isImageTileAbsent()         { return elementUtils.waitForAbsence(IMAGE_TILE, 5); }

    public boolean isSubmitVisible()           { return elementUtils.isPresent(SUBMIT_BTN); }

    public boolean isSaveVisible()             { return elementUtils.isPresent(SAVE_BTN); }

    public boolean isCloseVisible()            { return onForm(CLOSE_X); }

    public boolean isRecordIdVisible()         { return elementUtils.waitForPresence(RECORD_ID, 8); }

    private boolean onForm(By control) { return elementUtils.waitForPresence(control, 8); }

    public String nameHint()        { return hintOf(NAME_INPUT); }

    public String descriptionHint() { return hintOf(DESC_INPUT); }

    private String hintOf(By field) {
        WebElement node = elementUtils.waitForFirst(field, 8);
        if (node == null) {
            throw new NoSuchElementException(
                    "The field is not on screen. On screen: " + visibleMessages());
        }
        return attribute(node, "hint");
    }

    public boolean doesNameHintCarryError()        { return nameHint().contains("required"); }

    public boolean doesDescriptionHintCarryError() { return descriptionHint().contains("required"); }

    public boolean isImageAttached() {
        WebElement tile = elementUtils.firstOrNull(IMAGE_TILE);
        return tile != null && !attribute(tile, "content-desc").contains("Add Image");
    }

    public void chooseFirstGalleryImage() {
        tapRequired(IMAGE_GALLERY, "the Gallery option");
        WebElement first = elementUtils.waitForFirst(GALLERY_IMAGE, 15);
        if (first == null) {
            throw new NoSuchElementException("The gallery offered no image to choose.");
        }
        tapElementRealistic(first);
    }

    public String recordIdText() { return readNode(RECORD_ID, "the record id"); }

    public String nameValue() { return readNode(NAME_INPUT, "Raw Material Name"); }

    public String descriptionValue() { return readNode(DESC_INPUT, "Description"); }

    private String readNode(By locator, String label) {
        WebElement node = elementUtils.waitForFirst(locator, 8);
        if (node == null) {
            throw new NoSuchElementException(
                    "The " + label + " field is not on screen. On screen: " + visibleMessages());
        }
        String shown = attribute(node, "text");
        return shown.isEmpty() ? attribute(node, "content-desc") : shown;
    }

    public void enterName(String name) {
        WebElement field = elementUtils.waitForFirst(NAME_INPUT, 10);
        if (field == null) {
            throw new NoSuchElementException("No Raw Material Name field on the form.");
        }
        tapElementRealistic(field);
        field.sendKeys(name);
        keyboardUtils.dismissKeyboardWithoutBack();
    }

    public void clearName() { clearFieldAt(NAME_INPUT, "Raw Material Name"); }

    public void enterDescription(String description) {
        WebElement field = elementUtils.waitForFirst(DESC_INPUT, 10);
        if (field == null) {
            throw new NoSuchElementException("No Description field on the form.");
        }
        tapElementRealistic(field);
        field.sendKeys(description);
        keyboardUtils.dismissKeyboardWithoutBack();
    }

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
            driver.pressKey(new io.appium.java_client.android.nativekey.KeyEvent(
                    io.appium.java_client.android.nativekey.AndroidKey.DEL));
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  THE UOM CONTROL AND ITS SHEET
    // ═══════════════════════════════════════════════════════════

    public String uomLabel() {
        WebElement control = elementUtils.waitForFirst(UOM_CONTROL, 8);
        if (control == null) {
            throw new NoSuchElementException(
                    "No UOM control on the form. On screen: " + visibleMessages());
        }
        return attribute(control, "content-desc");
    }

    public String selectedUom() {
        String[] lines = uomLabel().split("\n");
        return lines.length > 1 ? lines[1].trim() : "";
    }

    public boolean tapUomControl() {
        if (elementUtils.isPresent(UOM_ANY_OPTION)) {
            return true;
        }
        for (int attempt = 1; attempt <= 3; attempt++) {
            WebElement control = elementUtils.waitForFirst(UOM_CONTROL, 10);
            if (control == null) {
                throw new NoSuchElementException(
                        "No UOM control on the form. On screen: " + visibleMessages());
            }
            Point at = control.getLocation();
            Dimension box = control.getSize();
            tapAtRealistic(at.getX() + box.getWidth() / 2, at.getY() + box.getHeight() / 2);
            if (elementUtils.waitForPresence(UOM_ANY_OPTION, 4)) {
                return true;
            }
        }
        return false;
    }

    public void openUomSheet() {
        if (elementUtils.isPresent(UOM_ANY_OPTION)) {
            return;
        }
        for (int attempt = 1; attempt <= 3; attempt++) {
            WebElement control = elementUtils.waitForFirst(UOM_CONTROL, 10);
            if (control == null) {
                throw new NoSuchElementException(
                        "No UOM dropdown on the form. On screen: " + visibleMessages());
            }
            Point at = control.getLocation();
            Dimension box = control.getSize();
            tapAtRealistic(at.getX() + box.getWidth() / 2, at.getY() + box.getHeight() / 2);
            if (elementUtils.waitForPresence(UOM_ANY_OPTION, 4)) {
                return;
            }
        }
        throw new IllegalStateException(
                "Three taps on the UOM dropdown opened no options sheet. On screen: " + visibleMessages());
    }

    public boolean isUomSheetDisplayed() {
        return elementUtils.waitForPresence(UOM_ANY_OPTION, 4);
    }

    public boolean isUomSheetClosed() {
        return elementUtils.waitForAbsence(UOM_ANY_OPTION, 8);
    }

    public List<String> offeredUnits() {
        if (!isUomSheetDisplayed()) {
            throw new IllegalStateException(
                    "The UOM options sheet is not open. On screen: " + visibleMessages());
        }
        List<String> offered = new ArrayList<>();
        collectOffered(offered);
        for (int drag = 0; drag < 4 && offered.size() < UNITS.size(); drag++) {
            int before = offered.size();
            Dimension screen = screenSize();
            dragFromTo(screen.getWidth() / 2, (int) (screen.getHeight() * 0.72),
                       screen.getWidth() / 2, (int) (screen.getHeight() * 0.52));
            collectOffered(offered);
            if (offered.size() == before) {
                break;
            }
        }
        return offered;
    }

    private void collectOffered(List<String> offered) {
        for (String unit : UNITS) {
            if (!offered.contains(unit) && elementUtils.isPresent(Locators.description(unit))) {
                offered.add(unit);
            }
        }
    }

    public void selectUom(String unit) {
        if (!UNITS.contains(unit)) {
            throw new IllegalArgumentException("\"" + unit + "\" is not a unit this app offers: " + UNITS);
        }
        openUomSheet();
        By option = Locators.description(unit);
        if (!elementUtils.isPresent(option)) {
            Dimension screen = screenSize();
            dragFromTo(screen.getWidth() / 2, (int) (screen.getHeight() * 0.72),
                       screen.getWidth() / 2, (int) (screen.getHeight() * 0.52));
        }
        tapRequired(option, "the UOM option \"" + unit + "\"");
        if (!unit.equals(selectedUom())) {
            throw new IllegalStateException("Tapped \"" + unit + "\" but the UOM control reads \""
                    + uomLabel() + "\".");
        }
    }

    public void dismissUomSheet() {
        if (!elementUtils.isPresent(UOM_ANY_OPTION)) {
            return;
        }
        if (!elementUtils.isPresent(SHEET_DISMISS)) {
            throw new IllegalStateException(
                    "The UOM options are open but carry no scrim to dismiss them. On screen: "
                    + visibleMessages());
        }
        Dimension screen = screenSize();
        tapAtRealistic(screen.getWidth() / 2, (int) (screen.getHeight() * 0.12));
        if (!isUomSheetClosed()) {
            throw new IllegalStateException("The UOM options sheet is still open after the scrim was tapped.");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  SUBMIT, SAVE AND CLOSE
    // ═══════════════════════════════════════════════════════════

    public void clickSubmit() {
        keyboardUtils.hideKeyboardOnly();
        tapRequired(SUBMIT_BTN, "the Submit button");
    }

    public void clickSubmitMultipleTimes() {
        keyboardUtils.hideKeyboardOnly();
        WebElement submit = elementUtils.waitForFirst(SUBMIT_BTN, 10);
        if (submit == null) {
            throw new NoSuchElementException("No Submit button on the form.");
        }
        Point at = submit.getLocation();
        Dimension box = submit.getSize();
        for (int i = 0; i < 3; i++) {
            tapAt(at.getX() + box.getWidth() / 2, at.getY() + box.getHeight() / 2);
        }
    }

    public void clickSave() {
        keyboardUtils.hideKeyboardOnly();
        tapRequired(SAVE_BTN, "the Save button");
    }

    public void clickSaveMultipleTimes() {
        keyboardUtils.hideKeyboardOnly();
        WebElement save = elementUtils.waitForFirst(SAVE_BTN, 10);
        if (save == null) {
            throw new NoSuchElementException("No Save button on the Edit form.");
        }
        Point at = save.getLocation();
        Dimension box = save.getSize();
        for (int i = 0; i < 3; i++) {
            tapAt(at.getX() + box.getWidth() / 2, at.getY() + box.getHeight() / 2);
        }
    }

    public void clickClose() { tapRequired(CLOSE_X, "the popup close X"); }

    public boolean waitForSaved(By form) {
        return waitForFormClosed(form, 20) && elementUtils.waitForPresence(LIST_SCREEN, 10);
    }

    // ═══════════════════════════════════════════════════════════
    //  VALIDATION AND THE CONFIRMATION ALERT
    // ═══════════════════════════════════════════════════════════

    public boolean isNameErrorShown() { return elementUtils.waitForPresence(REQUIRED_ERROR, 6); }

    public boolean isNameErrorAbsent() { return elementUtils.waitForAbsence(REQUIRED_ERROR, 6); }

    public boolean isUomErrorShown()  { return elementUtils.waitForPresence(UOM_ERROR, 6); }

    public boolean isUomErrorAbsent() { return elementUtils.waitForAbsence(UOM_ERROR, 6); }

    public boolean isConfirmationAlertDisplayed() { return elementUtils.waitForPresence(CONFIRMATION_ALERT, 8); }

    public boolean isConfirmationAlertAbsent()    { return elementUtils.waitForAbsence(CONFIRMATION_ALERT, 6); }

    public String confirmationMessage() { return readNode(CONFIRMATION_MESSAGE, "the confirmation message"); }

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

    // ═══════════════════════════════════════════════════════════
    //  SHARED HELPERS
    // ═══════════════════════════════════════════════════════════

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
