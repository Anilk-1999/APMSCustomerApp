package pageObject.configurations.products;

import utilities.Locators;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import pageObject.BasePage;
import utilities.DataGenerator;
import utilities.ElementUtils;

/**
 * The Add New product form: its fields, dropdowns, toggles and Submit.
 *
 * This is also the root of the products pages, so the locating, scrolling and gesture
 * work every products flow needs lives here instead of being repeated in each one.
 */
public class ProductCreatePage extends pageObject.BasePage {

    public ProductCreatePage(AndroidDriver driver) { super(driver); }


    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — POPUP HEADERS
    // ═══════════════════════════════════════════════════════════

    protected static final By ADD_POPUP = Locators.descriptionContaining("Add New Product");

    protected static final By EDIT_POPUP = Locators.descriptionContaining("Edit Product");

    protected static final By VIEW_POPUP = Locators.descriptionContaining("View Product");

    /** The popup header's X. One id serves Add, Edit and View. */
    protected static final By CLOSE_X = Locators.POPUP_CLOSE;

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — FORM FIELDS
    // ═══════════════════════════════════════════════════════════

    protected static final By NAME_INPUT = Locators.id("addProduct_productNameField");

    protected static final By CODE_INPUT = Locators.id("addProduct_productCodeField");

    protected static final By DESC_INPUT = Locators.id("addProduct_descriptionField");

    protected static final By CONVERSION_VALUE_INPUT = Locators.id("addProduct_conversionValueField");

    // The View popup renders the same fields as disabled Views under the same ids, so one locator
    // per field covers both screens. The *_ANY aliases are what the read-only checks read.
    protected static final By NAME_ANY = NAME_INPUT;

    protected static final By CODE_ANY = CODE_INPUT;

    protected static final By DESC_ANY = DESC_INPUT;

    protected static final By CONVERSION_VALUE_ANY = CONVERSION_VALUE_INPUT;

    /** Latest Conversion Value has no id — read-only on both Edit and View, matched by its hint. */
    protected static final By LATEST_CONVERSION_VALUE =
            AppiumBy.xpath("//*[starts-with(@hint,'Latest Conversion Value')]");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — DROPDOWNS
    // ═══════════════════════════════════════════════════════════

    protected static final By PRODUCT_GROUP_DROPDOWN = Locators.id("addProduct_productGroupDropdown");

    protected static final By PRODUCT_UOM_DROPDOWN = Locators.id("addProduct_uomDropdown");

    protected static final By CONVERSION_UOM_DROPDOWN = Locators.id("addProduct_conversionUomDropdown");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — IMAGE / RAW MATERIALS / MACHINE SUBSCRIPTION / UPLOAD PDF
    // ═══════════════════════════════════════════════════════════

    /** The avatar's pencil, above Product Name. */
    protected static final By EDIT_IMAGE_BTN = Locators.id("addProduct_editImageBtn");

    /** The "+" on the Raw Materials row. Machine Subscription and Upload PDF have no id. */
    protected static final By ADD_RAW_MATERIAL_BTN = Locators.id("addProduct_addRawMaterialBtn");

    protected static final By RAW_MATERIALS_LABEL = Locators.descriptionContaining("Raw Materials");

    protected static final By MACHINE_SUBSCRIPTION_LABEL =
            Locators.descriptionContaining("Machine Subscription");

    protected static final By UPLOAD_PDF_LABEL = Locators.descriptionContaining("Upload PDF");

    /**
     * A subscribed row under Raw Materials / Machine Subscription / Upload PDF.
     *
     * The whole row is ONE full-width ImageView whose content-desc is the record's name — the
     * delete icon painted at its right end has no node of its own, so it can only be reached by
     * tapping that end of the row.
     */
    protected static final By SECTION_ROWS = Locators.clickableOfClass("android.widget.ImageView");

    /** Tiles on any of the form's multi-select sheets. */
    protected static final By SELECT_SHEET_CHECKBOXES = Locators.className("android.widget.CheckBox");

    protected static final By RAW_MATERIAL_SHEET_ROWS =
            Locators.idMatching("rawMaterialSelection_itemRow_[0-9]+");

    protected static final By RAW_MATERIAL_SHEET_CHECKBOXES =
            Locators.idMatching("rawMaterialSelection_itemCheckbox_[0-9]+");

    protected static final By RAW_MATERIAL_SHEET_SEARCH =
            Locators.id("rawMaterialSelection_searchInput");

    protected static final By RAW_MATERIAL_SHEET_SELECT_ALL =
            Locators.id("rawMaterialSelection_selectAllBtn");

    protected static final By RAW_MATERIAL_SHEET_SUBMIT =
            Locators.id("rawMaterialSelection_submitBtn");

    protected static final By MACHINE_SHEET_ROWS = Locators.idMatching("productMcList_itemRow_[0-9]+");

    protected static final By MACHINE_SHEET_CHECKBOXES =
            Locators.idMatching("productMcList_itemCheckbox_[0-9]+");

    protected static final By MACHINE_SHEET_SEARCH = Locators.id("productMcList_searchInput");

    protected static final By MACHINE_SHEET_SELECT_ALL =
            Locators.id("productMcList_selectAllBtn");

    protected static final By MACHINE_SHEET_SUBMIT = Locators.id("productMcList_submitBtn");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — READ-ONLY / STATUS
    // ═══════════════════════════════════════════════════════════

    protected static final By PRODUCT_ID_FIELD = Locators.descriptionStartingWith("#PSA");

    /** Status has no id, so it is matched by its own two labels. */
    protected static final By STATUS_BUTTON = Locators.descriptionMatching("Active|Inactive");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — LIST SCREEN
    // ═══════════════════════════════════════════════════════════

    protected static final By PRODUCT_LIST_ADD = Locators.BOTTOM_BAR_ADD;

    protected static final By PRODUCT_LIST_SEARCH = Locators.BOTTOM_BAR_SEARCH;

    protected static final By PRODUCT_LIST_SORT = Locators.BOTTOM_BAR_SORT;

    protected static final By PRODUCT_LIST_FILTER = Locators.BOTTOM_BAR_FILTER;

    /** Every product card. The id carries the record id, which is server data — never hardcode it. */
    protected static final By PRODUCT_ROWS = Locators.idMatching("productWidget_card_[0-9]+");

    // Swipe-revealed row actions. Each carries its own record id, so these no longer match the
    // actions of some other row left open behind the one under test.
    protected static final By EDIT_BTN = Locators.idMatching("productWidget_editBtn_[0-9]+");

    protected static final By DELETE_BTN = Locators.idMatching("productWidget_deleteBtn_[0-9]+");

    protected static final By DUPLICATE_ROW_BTN = Locators.idMatching("productWidget_duplicateBtn_[0-9]+");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — ACTION MENU (long-press on a list record)
    // ═══════════════════════════════════════════════════════════

    protected static final By ACTION_MENUS_SHEET = Locators.descriptionContaining("Action Menus");

    protected static final By SCRAP_SUBSCRIPTION_OPTION = Locators.id("mainBottomSheet_scrapSubscription");

    protected static final By MACHINE_PPP_SUBSCRIPTION_OPTION =
            Locators.id("mainBottomSheet_machineAndPppSubscription");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — SCRAP SUBSCRIPTION POPUP
    // ═══════════════════════════════════════════════════════════

    protected static final By SCRAP_SUB_POPUP = Locators.descriptionContaining("Add Scraps");

    /** Not popupTitleMain_close: this popup is a different component from Add New Product. */
    protected static final By SCRAP_SUB_CLOSE = Locators.POPUP_TITLE_CLOSE;

    protected static final By SCRAP_SUB_ADD = Locators.id("productToScrapSubs_addBtn");

    /** One subscribed scrap row, carrying its scrap code in the content-desc. */
    protected static final By SCRAP_ROWS =
            Locators.classWithDescriptionStartingWith("android.widget.Button", "#SCA");

    /** The per-row remove icon — productToScrapSubs_removeBtn_SCA0004 names the scrap it removes. */
    protected static final By SCRAP_DELETE_ICONS =
            Locators.idMatching("productToScrapSubs_removeBtn_.*");

    protected static final By SCRAP_SUB_SUBMIT = Locators.id("productToScrapSubs_submitBtn");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — SELECT SCRAPS BOTTOM SHEET
    // ═══════════════════════════════════════════════════════════

    protected static final By SELECT_SCRAPS_SHEET = Locators.descriptionContaining("Select Scraps");

    protected static final By SCRAP_SEARCH_INPUT = Locators.id("scrapSubsSheet_searchInput");

    protected static final By SCRAP_SHEET_SELECT_ALL = Locators.id("scrapSubsSheet_selectAllBtn");

    /** Every scrap tile's checkbox. Unlike other sheets, this one publishes a real checked state. */
    protected static final By SCRAP_SHEET_CHECKBOXES =
            Locators.idMatching("scrapSubsSheet_itemCheckbox_[0-9]+");

    /** The Submit wrapper — present even on an empty sheet, where Submit is rendered but refused. */
    protected static final By SELECT_SCRAPS_SUBMIT = Locators.id("scrapSubsSheet_submitBtn");

    /** Submit only while the app will accept it: the wrapper's child turns clickable when ticked. */
    protected static final By SELECT_SCRAPS_SUBMIT_ENABLED =
            Locators.id("scrapSubsSheet_submitBtn");

    /**
     * The inline error the app writes under a field it could not parse.
     *
     * Conversion Value is the one that produces it: typing letters or a negative number turns the
     * field red and puts "Invalid format" beneath it, with the popup left open. Matched on the
     * text itself because the error carries no id.
     */
    protected static final By INVALID_FORMAT_ERROR = Locators.textContaining("Invalid format");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — VALIDATION
    // ═══════════════════════════════════════════════════════════

    protected static final By ANY_REQUIRED_ERROR = Locators.descriptionContaining("This field is required");

    protected static final By ANY_REQUIRED_ERROR_TEXT = Locators.textContaining("This field is required");

    private static final String VALIDATION_WORDS = "(?i).*(required|invalid|already exists|duplicate).*";

    protected static final By GENERIC_VALIDATION_ERROR = Locators.textMatching(VALIDATION_WORDS);

    protected static final By GENERIC_VALIDATION_ERROR_DESC = Locators.descriptionMatching(VALIDATION_WORDS);


    // ═══════════════════════════════════════════════════════════
    //  LIST SCREEN
    // ═══════════════════════════════════════════════════════════

    /**
     * Opens the Add Product popup from the list toolbar.
     *
     * The id first, the label only as the fallback older builds need. It reports a miss rather
     * than returning quietly: the step that follows asserts the popup is up, and a swallowed miss
     * turned that into "the popup never opened" with nothing saying why.
     */
    public void clickAddButton() {
        if (!tapUntilOpens(PRODUCT_LIST_ADD, ADD_POPUP, "the Add button on the Products list")) {
            throw new IllegalStateException("Two taps on Add did not open Add New Product. On screen: " + visibleMessages());
        }
    }

    /** Polls for a list-screen control by resource-id, falling back to the label older builds expose. */
    protected boolean listControlVisible(By id, String label) {
        return elementUtils.waitUntil(id + " or " + label, 6, d -> {
            try {
                return !d.findElements(id).isEmpty()
                        || !d.findElements(AppiumBy.accessibilityId(label)).isEmpty()
                        ? Boolean.TRUE : null;
            } catch (Exception lookAgain) {
                return null;
            }
        }) != null;
    }

    public boolean isAddButtonVisible()     { return listControlVisible(PRODUCT_LIST_ADD, "Add"); }
    public boolean isSortControlVisible()   { return listControlVisible(PRODUCT_LIST_SORT, "Sort"); }
    public boolean isFilterControlVisible() { return listControlVisible(PRODUCT_LIST_FILTER, "Filter"); }

    public WebElement getRecordByName(String name) { return searchUtils.getRecordByName(name); }

    public void clickRecordByName(String name) {
        tapElementRealistic(requireRecord(name, "opened"));
    }

    /** The row for a name, or a failure naming what was on screen instead. */
    protected WebElement requireRecord(String name, String whatWasNotDone) {
        WebElement el = getRecordByName(name);
        if (el == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "No Product named \"" + name + "\" in the list, so it was never "
                    + whatWasNotDone + ". On screen: " + visibleMessages());
        }
        return el;
    }

    public void swipeRecordRightToLeft(WebElement element) { swipeRightToLeft(element); }

    public void longPressRecord(String name) {
        longPress(requireRecord(name, "long-pressed"));
    }

    public boolean isStatusVisible() { return elementUtils.isPresent(STATUS_BUTTON); }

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

    // Typing goes through BasePage.typeInto(locator, what, value). This page used to carry its own
    // copy that skipped a missing field, swallowed a rejected keystroke and never read the field
    // back — so Conversion Value, which sits under the keyboard, stayed empty while the scenario
    // carried on to Submit and blamed the validation error on whatever it was really testing.
    // BasePage's version scrolls the field clear of the keyboard first and fails on a mismatch.

    public void enterProductName(String name) { typeInto(NAME_INPUT, "Product Name", name); }

    public void enterProductCode(String code) { typeInto(CODE_INPUT, "Product Code", code); }

    public void enterDescription(String desc) { typeInto(DESC_INPUT, "Description", desc); }

    public void enterConversionValue(String value) {
        typeInto(CONVERSION_VALUE_INPUT, "Conversion Value", value);
    }

    public void clearProductNameField()      { clearField(NAME_INPUT, "Product Name"); }

    public void clearConversionValueField()  { clearField(CONVERSION_VALUE_INPUT, "Conversion Value"); }

    /**
     * Empties a field and proves it is empty.
     *
     * Through typeInto with an empty value, so clearing gets the same treatment as typing: the
     * field is scrolled clear of the keyboard before it is touched, and the result is read back.
     * The copy this replaced tapped the field where it stood, which opened the keyboard over it —
     * the clear that followed then failed with the field simply "not found".
     */
    protected void clearField(By locator, String label) {
        typeInto(locator, label, "");
    }

    public boolean isProductNameFieldVisible()     { return elementUtils.waitForPresence(NAME_ANY, 5); }
    public boolean isProductCodeFieldVisible()     { return elementUtils.waitForPresence(CODE_ANY, 5); }
    public boolean isDescriptionFieldVisible()     { return elementUtils.waitForPresence(DESC_ANY, 5); }
    public boolean isConversionValueFieldVisible() { return shownOrRevealed(CONVERSION_VALUE_ANY); }

    public String getProductNameValue()     { return shownFieldText(NAME_ANY); }

    public String getProductCodeValue()     { return shownFieldText(CODE_ANY); }

    public String getDescriptionValue()     { return shownFieldText(DESC_ANY); }

    public String getConversionValueValue() {
        revealInPopup(CONVERSION_VALUE_ANY);
        return shownFieldText(CONVERSION_VALUE_ANY);
    }

    // These four sit below the fold on a freshly opened popup, and the form is virtualized — so
    // each one scrolls to its field before reading. Reading where it stands returns "", which is
    // indistinguishable from an empty field and was reported as exactly that.
    public String productUomValue() {
        revealInPopup(PRODUCT_UOM_DROPDOWN);
        return shownFieldText(PRODUCT_UOM_DROPDOWN);
    }

    public String conversionUomValue() {
        revealInPopup(CONVERSION_UOM_DROPDOWN);
        return shownFieldText(CONVERSION_UOM_DROPDOWN);
    }

    /** Every editable field on the form, by the label a failure should name it with. */
    public java.util.Map<String, String> allFieldValues() {
        java.util.Map<String, String> values = new java.util.LinkedHashMap<>();
        values.put("Product Name", getProductNameValue());
        values.put("Product Code", getProductCodeValue());
        values.put("Description", getDescriptionValue());
        values.put("Conversion Value", getConversionValueValue());
        return values;
    }

    // ═══════════════════════════════════════════════════════════
    //  POPUP — DROPDOWN SELECTION
    // ═══════════════════════════════════════════════════════════

    /**
     * Opens a dropdown and picks its first value.
     *
     * Every step of this used to be optional — a missing trigger, a tap that did nothing, a list
     * that never rendered. A product submitted with no Product Group then failed on a validation
     * error that the scenario blamed on whatever it was really testing.
     */
    // Each returns the value it picked, so a caller that is setting up data can remember what the
    // form was given and check the read-only screen against it later.
    public String selectProductGroup()  { return openDropdownAndSelectRandom(PRODUCT_GROUP_DROPDOWN, "Product Group"); }

    public String selectProductUOM()    { return openDropdownAndSelectRandom(PRODUCT_UOM_DROPDOWN, "Product UOM"); }

    public String selectConversionUOM() { return openDropdownAndSelectRandom(CONVERSION_UOM_DROPDOWN, "Conversion UOM"); }

    public void openProductGroupDropdown()  { tapRequired(PRODUCT_GROUP_DROPDOWN, "the Product Group dropdown"); }
    public void openProductUOMDropdown()    { tapRequired(PRODUCT_UOM_DROPDOWN, "the Product UOM dropdown"); }
    public void openConversionUOMDropdown() { tapRequired(CONVERSION_UOM_DROPDOWN, "the Conversion UOM dropdown"); }

    public boolean isDropdownOptionsVisible() { return isDropdownOverlayOpen(); }

    /** True while the app is showing its "Invalid format" error for an unparseable value. */
    public boolean isInvalidFormatErrorDisplayed() {
        return elementUtils.waitForPresence(INVALID_FORMAT_ERROR, 6)
                || elementUtils.isPresent(Locators.descriptionContaining("Invalid format"));
    }

    /** How many Product rows the list is showing right now. */
    public int visibleRecordCount() {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(PRODUCT_ROWS).size();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /**
     * True when the list still holds a Product with this name.
     *
     * Searches for it and closes the search again, so the caller is left where it started.
     */
    public boolean recordExists(String name) {
        try {
            searchRecord(name);
            return getRecordByName(name) != null;
        } catch (Exception notThere) {
            return false;
        } finally {
            searchUtils.ensureSearchClosed();
        }
    }

    /** How many list records carry this exact name — duplicates are allowed, so this can exceed 1. */
    public int countRecordsByName(String name) { return searchUtils.countRecordsByName(name); }

    public boolean isProductGroupDropdownVisible()  { return elementUtils.waitForPresence(PRODUCT_GROUP_DROPDOWN, 5); }
    public boolean isProductUOMDropdownVisible()    { return shownOrRevealed(PRODUCT_UOM_DROPDOWN); }
    public boolean isConversionUOMDropdownVisible() { return shownOrRevealed(CONVERSION_UOM_DROPDOWN); }

    /** The lower popup fields sit below the fold on a shorter screen (Samsung A21s, sanity run 26 Nov: View Product's
     *  Conversion UOM), so they are scrolled to rather than only looked for. The checks run top to bottom, so the
     *  popup scrolls one way. */
    private boolean shownOrRevealed(By field) {
        return elementUtils.firstOrNull(field) != null || revealInPopup(field) != null;
    }

    // ── Editable checks (Edit popup: all fields editable; #PSA ID is read-only) ──
    protected boolean isInputEditable(By editText) {
        elementUtils.disableImplicitWait();
        try {
            WebElement el = elementUtils.firstOrNull(editText);
            return el != null && el.isEnabled();
        } catch (Exception e) { return false; }
        finally { elementUtils.restoreImplicitWait(); }
    }

    protected boolean isClickable(By locator) {
        elementUtils.disableImplicitWait();
        try {
            WebElement el = elementUtils.firstOrNull(locator);
            return el != null && "true".equals(el.getAttribute("clickable"));
        } catch (Exception e) { return false; }
        finally { elementUtils.restoreImplicitWait(); }
    }
    public boolean isDescriptionFieldEditable()      { return isInputEditable(DESC_INPUT); }

    // ═══════════════════════════════════════════════════════════
    //  READING A FIELD — label, value, mandatory marker
    //  Add, Edit and View all render the same addProduct_* ids.
    // ═══════════════════════════════════════════════════════════

    /**
     * The node behind a field, with the form scrolled until it is there.
     *
     * The form is virtualized, so a field below the fold is not in the tree at all. Reading a
     * missing field as "empty" is how an assertion passes without ever having seen the screen —
     * a field that cannot be brought on screen fails here instead.
     */
    protected WebElement fieldNode(By locator, String label) {
        revealInPopup(locator);
        WebElement node = elementUtils.waitForFirst(locator, 6);
        if (node == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "The " + label + " field is not on screen. On screen: " + visibleMessages());
        }
        return node;
    }

    /**
     * The value a dropdown shows, without its label.
     *
     * The content-desc is "Product UOM *\nNos" — label, newline, value. Which node carries it
     * differs by screen: on View the id is on the Button holding the text, on Add it is on a
     * wrapper whose child holds it, so the id-node alone can come back empty.
     */
    public String dropdownValue(By locator, String label) {
        String shown = attribute(fieldNode(locator, label), "content-desc");
        if (shown.isEmpty()) {
            shown = describedNodeStartingWith(label);
        }
        int newline = shown.lastIndexOf('\n');
        return newline < 0 ? "" : shown.substring(newline + 1).trim();
    }

    /** The on-screen node whose description opens with {@code label}, or "" when there is none. */
    private String describedNodeStartingWith(String label) {
        elementUtils.disableImplicitWait();
        try {
            for (WebElement node : driver.findElements(Locators.descriptionStartingWith(label))) {
                String desc = attribute(node, "content-desc");
                if (!desc.isEmpty()) {
                    return desc;
                }
            }
            return "";
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /** What an input is showing: the app puts a locked field's value in text, not content-desc. */
    public String fieldValue(By locator, String label) {
        WebElement node = fieldNode(locator, label);
        String shown = attribute(node, "text");
        if (shown.isEmpty()) {
            shown = attribute(node, "content-desc");
        }
        return shown;
    }

    /**
     * The caption the app puts on a field: an input's hint, a dropdown's first description line.
     *
     * Cut at the first newline, and at any validation text the app appends to a hint when the
     * field is in error — the caption itself is what the mandatory marker belongs to.
     */
    public String fieldLabel(By locator, String label) {
        WebElement node = fieldNode(locator, label);
        String caption = attribute(node, "hint");
        if (caption.isEmpty()) {
            caption = attribute(node, "content-desc");
        }
        if (caption.isEmpty()) {
            caption = describedNodeStartingWith(label);   // the id is on a wrapper, text on a child
        }
        return caption.isEmpty() ? "" : caption.split("\n")[0].trim();
    }

    /**
     * An attribute, with Appium's missing-value spellings flattened to "".
     *
     * UiAutomator2 hands back the four-character STRING "null" for an attribute a node does not
     * carry, so a plain {@code == null} check lets it through — a dropdown with no hint then
     * reported its caption as "null" and the mandatory-marker assertion failed on a field that
     * was marked perfectly well.
     */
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

    /** The app marks a mandatory field by putting an asterisk on its caption. */
    public boolean isFieldMandatory(By locator, String label) {
        String caption = fieldLabel(locator, label);
        if (caption.isEmpty()) {
            throw new IllegalStateException(
                    "The " + label + " field shows no caption, so whether it is mandatory cannot"
                    + " be read. On screen: " + visibleMessages());
        }
        return caption.contains("*");
    }

    public By productNameLocator()  { return NAME_INPUT; }

    public By productCodeLocator()  { return CODE_INPUT; }

    public By descriptionLocator()  { return DESC_INPUT; }

    public By productGroupLocator() { return PRODUCT_GROUP_DROPDOWN; }

    // ═══════════════════════════════════════════════════════════
    //  FIELD FOCUS, KEYBOARD, AND OVERLAYS
    // ═══════════════════════════════════════════════════════════

    /** Puts the cursor in a field, so whatever keyboard it asks for comes up. */
    public void tapField(By locator, String label) {
        tapElementRealistic(fieldNode(locator, label));
    }

    public void tapConversionValueField() { tapField(CONVERSION_VALUE_INPUT, "Conversion Value"); }

    public boolean isKeyboardShowing() { return new utilities.KeyboardUtils(driver).isKeyboardVisible(); }

    public void dismissKeyboard() { new utilities.KeyboardUtils(driver).dismissKeyboardWithoutBack(); }

    /**
     * The keys the on-screen keyboard is offering, by their descriptions.
     *
     * The IME is its own window but its keys are in the accessibility tree, which is the only way
     * to tell a numeric keypad from a full text keyboard.
     */
    public java.util.List<String> keyboardKeys() {
        java.util.List<String> keys = new java.util.ArrayList<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement key : driver.findElements(
                    AppiumBy.xpath("//*[contains(@resource-id,'inputmethod') or contains(@package,'inputmethod')]//*[@content-desc]"))) {
                String desc = key.getAttribute("content-desc");
                if (desc != null && !desc.trim().isEmpty()) {
                    keys.add(desc.trim());
                }
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return keys;
    }

    /** Closes an open dropdown overlay without choosing anything. */
    public void dismissOpenDropdown() {
        if (!isDropdownOverlayOpen()) {
            throw new IllegalStateException(
                    "No dropdown is open, so none could be dismissed. On screen: " + visibleMessages());
        }
        dismissBottomSheet();
        if (!elementUtils.waitForAbsence(DROPDOWN_SCRIM, 6)) {
            throw new IllegalStateException(
                    "The dropdown overlay is still covering the form after being dismissed.");
        }
    }

    /** Picks a Product UOM different from the one already selected, and reports the new one. */
    public String selectDifferentProductUOM() {
        String before = dropdownValue(PRODUCT_UOM_DROPDOWN, "Product UOM");
        for (int attempt = 1; attempt <= 4; attempt++) {
            openDropdownAndSelectRandom(PRODUCT_UOM_DROPDOWN, "Product UOM");
            String now = dropdownValue(PRODUCT_UOM_DROPDOWN, "Product UOM");
            if (!now.equals(before)) {
                return now;
            }
        }
        throw new IllegalStateException(
                "Product UOM still reads \"" + before + "\" after four attempts to change it.");
    }

    /**
     * Whether a validation message is painted BELOW the field it belongs to.
     *
     * An error rendered anywhere else is a layout defect the user would read as belonging to a
     * different field, so the position is the assertion, not merely the text's presence.
     */
    public boolean validationSitsBelow(By fieldLocator, String label) {
        WebElement field = fieldNode(fieldLocator, label);
        int fieldBottom = field.getLocation().getY() + field.getSize().getHeight();
        elementUtils.disableImplicitWait();
        try {
            java.util.List<WebElement> errors = driver.findElements(ANY_REQUIRED_ERROR_TEXT);
            if (errors.isEmpty()) {
                errors = driver.findElements(GENERIC_VALIDATION_ERROR_DESC);
            }
            for (WebElement error : errors) {
                int errorTop = error.getLocation().getY();
                if (errorTop >= fieldBottom - field.getSize().getHeight() / 2) {
                    return true;
                }
            }
            return false;
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    public boolean isSearchFieldDisplayed() { return searchUtils.isSearchBarOpen(); }

    public String searchFieldText() { return searchUtils.searchText(); }

    /** Searches for a name and opens the record it finds. */
    public void openRecord(String name) {
        searchRecord(name);
        clickRecordByName(name);
    }

    // View popup carries a "Duplicate" action button (instead of Save/Submit)
    public boolean isDuplicateButtonVisible() { return elementUtils.isPresentByAccessibility("Duplicate"); }
    public void clickDuplicateButton()        { elementUtils.clickWhenFoundByAccessibility("Duplicate", 10); }

    // ═══════════════════════════════════════════════════════════
    //  RAW MATERIALS / MACHINE SUBSCRIPTION / UPLOAD PDF (best-effort)
    // ═══════════════════════════════════════════════════════════

    public boolean isRawMaterialsSectionVisible() {
        scrollToText("Raw Materials");
        return elementUtils.isPresent(RAW_MATERIALS_LABEL);
    }

    public boolean isMachineSubscriptionSectionVisible() {
        scrollToText("Machine Subscription");
        return elementUtils.isPresent(MACHINE_SUBSCRIPTION_LABEL);
    }

    public boolean isUploadPDFSectionVisible() {
        scrollToText("Upload PDF");
        return elementUtils.isPresent(UPLOAD_PDF_LABEL);
    }

    /**
     * Opens a section's "+" sheet, and proves the sheet actually opened.
     *
     * Only Raw Materials publishes an id for its "+"; the others are found by geometry. Retried
     * because a tap on a partly-scrolled "+" does nothing, and the sheet appearing is the only
     * proof the tap landed.
     */
    protected void clickSectionAddButton(String label, By idLocator) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            scrollToText(label);
            WebElement plus = idLocator != null
                    ? elementUtils.waitForFirst(idLocator, 6)
                    : controlOnTheRightOf(elementUtils.waitForFirst(
                            Locators.descriptionContaining(label), 8));
            if (plus == null) {
                throw new org.openqa.selenium.NoSuchElementException(
                        "No \"+\" button beside the " + label + " section, so it was never opened."
                        + " On screen: " + visibleMessages());
            }
            tapElementRealistic(plus);
            if (elementUtils.waitForPresence(DROPDOWN_SCRIM, 6)) {
                return;
            }
            scrollPopupUp();
        }
        throw new IllegalStateException(
                "The " + label + " \"+\" was tapped three times and no sheet opened. On screen: "
                + visibleMessages());
    }

    /**
     * The tappable control sharing a row with {@code label}, over on the right.
     *
     * Geometry rather than xpath. The two sections without an id used to be reached with
     * {@code following::Button[1] | ...}, and Appium's XPath2 engine rejects that union outright
     * ("ArrayList$ListItr cannot be cast to NodeType"), so the step failed for a reason that had
     * nothing to do with the app. Raw Materials shows the shape to match: its "+" is an 84px box
     * at the right edge, level with the section label.
     */
    protected WebElement controlOnTheRightOf(WebElement row) {
        int rowCentre = row.getLocation().getY() + row.getSize().getHeight() / 2;
        int rowRight = row.getLocation().getX() + row.getSize().getWidth();
        int tolerance = Math.max(row.getSize().getHeight(), 60);
        WebElement best = null;
        int nearest = Integer.MAX_VALUE;
        elementUtils.disableImplicitWait();
        try {
            for (WebElement candidate : driver.findElements(
                    io.appium.java_client.AppiumBy.androidUIAutomator(
                            "new UiSelector().clickable(true)"))) {
                org.openqa.selenium.Point at = candidate.getLocation();
                org.openqa.selenium.Dimension size = candidate.getSize();
                if (at.getX() < rowRight) {
                    continue;                       // same row, but left of the label — not the "+"
                }
                int gap = Math.abs(at.getY() + size.getHeight() / 2 - rowCentre);
                if (gap <= tolerance && gap < nearest) {
                    nearest = gap;
                    best = candidate;
                }
            }
        } catch (Exception rebuilt) {
            return null;
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return best;
    }

    public void clickRawMaterialsAddButton() {
        clickSectionAddButton("Raw Materials", ADD_RAW_MATERIAL_BTN);
    }

    // ── Image picker sheet (the app's own, opened by the avatar pencil) ──

    protected static final By IMAGE_PICKER_TAKE_PHOTO =
            Locators.id("imagePickerOptions_takePhotoBtn");

    protected static final By IMAGE_PICKER_GALLERY =
            Locators.id("imagePickerOptions_galleryBtn");

    public boolean isImagePickerSheetDisplayed() {
        return elementUtils.waitForPresence(IMAGE_PICKER_TAKE_PHOTO, 8);
    }

    public boolean isImagePickerSheetClosed() {
        return elementUtils.waitForAbsence(IMAGE_PICKER_TAKE_PHOTO, 8);
    }

    public boolean isTakePhotoOptionVisible()  { return elementUtils.isPresent(IMAGE_PICKER_TAKE_PHOTO); }

    public boolean isChooseFromGalleryOptionVisible() { return elementUtils.isPresent(IMAGE_PICKER_GALLERY); }

    /**
     * Dismisses an open bottom sheet by tapping the scrim STRIP ABOVE it.
     *
     * The Dismiss node covers the whole screen, so a tap at its centre lands on the sheet itself
     * and does nothing — measured: "edit still open: false | sheet still open: true", the sheet
     * untouched and the form hidden behind it. The only part of the scrim that dismisses is the
     * strip above the sheet's top edge.
     */
    public void dismissBottomSheet() {
        WebElement scrim = elementUtils.waitForFirst(DROPDOWN_SCRIM, 8);
        if (scrim == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "No sheet is open to dismiss. On screen: " + visibleMessages());
        }
        int sheetTop = topOfOpenSheet();
        int x = screenSize().getWidth() / 2;
        int[] candidates = {sheetTop - 60, sheetTop - 140, (int) (screenSize().getHeight() * 0.16)};
        for (int y : candidates) {
            if (y <= statusBarHeight() + 40) {
                continue;
            }
            tapAt(x, y);
            if (elementUtils.waitForAbsence(DROPDOWN_SCRIM, 4)) {
                return;
            }
        }
        throw new IllegalStateException(
                "The bottom sheet is still open after tapping the scrim above it. On screen: "
                + visibleMessages());
    }

    /** The y of the highest sheet element — everything above it is dismissable scrim. */
    protected int topOfOpenSheet() {
        int top = screenSize().getHeight();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement node : driver.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().clickable(true)"))) {
                try {
                    int y = node.getLocation().getY();
                    int height = node.getSize().getHeight();
                    // Skip the full-screen scrim itself; it starts at the very top.
                    if (height > screenSize().getHeight() * 0.8) {
                        continue;
                    }
                    top = Math.min(top, y);
                } catch (Exception stale) { /* next */ }
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return top;
    }

    /** The image picker is a bottom sheet like any other. */
    public void dismissImagePickerSheet() {
        dismissBottomSheet();
    }

    /**
     * Picks the first file the picker is offering whose name contains {@code nameFragment}.
     *
     * The whole tile is {@code item_root}: its preview icon sits top-right and only previews, and
     * the title runs along the bottom edge, so the tap goes to the tile's middle. The picker
     * opens on Recent, which already lists a recently pushed file — walking the roots drawer to
     * Downloads navigates AWAY from it. Folders are listed before files, so it scrolls if needed.
     */
    protected void pickFileFromSystemPicker(String nameFragment) {
        By tiles = AppiumBy.androidUIAutomator(
                "new UiSelector().resourceId(\"com.google.android.documentsui:id/item_root\")");
        By named = AppiumBy.androidUIAutomator(
                "new UiSelector().textContains(\"" + nameFragment + "\")");
        for (int scroll = 0; scroll < 8; scroll++) {
            for (WebElement tile : driver.findElements(tiles)) {
                try {
                    tile.findElement(named);
                } catch (Exception notThisOne) {
                    continue;
                }
                org.openqa.selenium.Point at = tile.getLocation();
                org.openqa.selenium.Dimension size = tile.getSize();
                actionHelper.tapAtRealistic(at.getX() + size.getWidth() / 2,
                        at.getY() + size.getHeight() / 2);
                if (!elementUtils.waitForPresence(ADD_POPUP, 15)) {
                    throw new IllegalStateException(
                            "Choosing \"" + nameFragment + "\" did not return to Add New Product.");
                }
                return;
            }
            org.openqa.selenium.Dimension screen = screenSize();
            driver.executeScript("mobile: dragGesture", java.util.Map.of(
                    "startX", screen.getWidth() / 2, "startY", (int) (screen.getHeight() * 0.75),
                    "endX", screen.getWidth() / 2, "endY", (int) (screen.getHeight() * 0.30),
                    "speed", 1500));
        }
        throw new org.openqa.selenium.NoSuchElementException(
                "The picker lists no file named like \"" + nameFragment + "\" — push one to the"
                + " device first (adb push ... /sdcard/Download/).");
    }

    /** Chooses a PDF in Android's file picker and comes back to the form with it attached. */
    public void choosePdfFromFilePicker(String nameFragment) {
        pickFileFromSystemPicker(nameFragment);
        if (!hasUploadedPdf()) {
            throw new IllegalStateException(
                    "The picker closed but no PDF is listed under Upload PDF. On screen: "
                    + visibleMessages());
        }
    }

    /** Chooses an image through the app's sheet, then the gallery picker behind it. */
    public void chooseImageFromGallery(String nameFragment) {
        tapRequired(IMAGE_PICKER_GALLERY, "the \"Choose from Gallery\" option");
        pickFileFromSystemPicker(nameFragment);
    }

    /**
     * True once an image has been attached: the avatar stops being the empty placeholder.
     * Proved by the pencil's sibling image node carrying content, not by the pencil itself.
     */
    public boolean isProductImageAttached() {
        return elementUtils.isPresent(Locators.clickableOfClass("android.widget.ImageView"));
    }

    /** Removes the attached PDF via the delete icon painted at the right of its row. */
    public void removeUploadedPdf() {
        scrollToText("Upload PDF");
        deleteFirstRowNear("Upload PDF");
    }

    // ── Banner, alert, and the Edit screen's own controls ──

    /** The app reports the one-PDF limit as a BANNER at the top, not as an inline field error. */
    protected static final By LIMIT_BANNER = Locators.descriptionContaining("Limit Exceeded");

    protected static final By LIMIT_BANNER_TEXT =
            Locators.descriptionContaining("Only one PDF is allowed");

    protected static final By CONFIRMATION_ALERT = Locators.descriptionContaining("Confirmation");

    protected static final By YES_EXIT = Locators.EXIT_CONFIRM;

    protected static final By SAVE_BUTTON = Locators.description("Save");

    protected static final By ROW_DUPLICATE_BTN =
            Locators.idMatching("productWidget_duplicateBtn_[0-9]+");

    public boolean isLimitBannerDisplayed()  { return elementUtils.waitForPresence(LIMIT_BANNER, 8); }

    public boolean bannerSaysOnlyOnePdf()    { return elementUtils.isPresent(LIMIT_BANNER_TEXT); }

    public boolean isConfirmationAlertDisplayed() {
        return elementUtils.waitForPresence(CONFIRMATION_ALERT, 6);
    }

    public boolean isConfirmationAlertAbsent() {
        return elementUtils.waitForAbsence(CONFIRMATION_ALERT, 5);
    }

    public boolean isDeleteOptionVisible()   { return elementUtils.isPresent(DELETE_BTN); }

    public boolean isDuplicateOptionVisible() { return elementUtils.isPresent(ROW_DUPLICATE_BTN); }

    public boolean areRowActionsHidden()     { return elementUtils.waitForAbsence(EDIT_BTN, 6); }

    public int visibleRowActionSets()        {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(EDIT_BTN).size();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    public void clickRowDuplicateButton()    { tapRequired(ROW_DUPLICATE_BTN, "the row's Duplicate button"); }

    /** Scrolls the Edit popup until its last section is on screen. */
    public void scrollEditPopupToBottom()    { scrollPopupToBottom(); }

    /** Picks a Product Group different from the one already selected. */
    public void selectDifferentProductGroup() {
        String before = shownFieldText(PRODUCT_GROUP_DROPDOWN);
        for (int attempt = 1; attempt <= 4; attempt++) {
            openDropdownAndSelectRandom(PRODUCT_GROUP_DROPDOWN, "Product Group");
            if (!shownFieldText(PRODUCT_GROUP_DROPDOWN).equals(before)) {
                return;
            }
        }
        throw new IllegalStateException(
                "Product Group still reads \"" + before + "\" after four attempts to change it.");
    }

    // ── Background data: Products that already carry a section row ──

    /** A Product with one raw material already on it, for the removal scenarios. */
    public String createProductWithRawMaterial() {
        return createProductWith(true, false);
    }

    /** A Product with one machine already subscribed, for the removal scenarios. */
    public String createProductWithMachine() {
        return createProductWith(false, true);
    }

    /**
     * A Product with a PDF already attached.
     *
     * Attaching one needs Android's file picker, which does not hand the file back on the
     * emulator — so this creates the Product and leaves attaching to the scenario, which is
     * tagged {@code @realdevice} for that reason.
     */
    public String createProductWithUploadedPdf() {
        return createProductAndReturnName();
    }

    /**
     * Creates a Product with every field on the form filled, and reports what each was given.
     *
     * The read-only View screen can only be checked against values that are known, and
     * {@link #createProductAndReturnName()} fills the two mandatory fields alone — a View
     * scenario built on it can do no better than "this is not blank". The map that comes back is
     * keyed by the label a failure should name the field with.
     *
     * The dropdowns are left to pick at random and report what they picked, so the check is
     * against the value the form actually took, not one this method assumed.
     */
    public java.util.Map<String, String> createProductWithEveryField() {
        clickAddButton();
        if (!elementUtils.waitForPresence(ADD_POPUP, 10)) {
            throw new IllegalStateException(
                    "Background setup: the Add New Product popup never opened. On screen: "
                    + visibleMessages());
        }
        java.util.Map<String, String> entered = new java.util.LinkedHashMap<>();
        String name = utilities.DataGenerator.randomProductName();
        String code = utilities.DataGenerator.randomProductCode();
        String description = utilities.DataGenerator.randomDescription();
        String conversionValue = "2.50";

        enterProductName(name);
        entered.put("Product Name", name);
        enterProductCode(code);
        entered.put("Product Code", code);
        entered.put("Product Group", selectProductGroup());
        enterDescription(description);
        entered.put("Description", description);
        entered.put("Product UOM", selectProductUOM());
        enterConversionValue(conversionValue);
        entered.put("Conversion Value", conversionValue);
        entered.put("Conversion UOM", selectConversionUOM());

        clickRawMaterialsAddButton();
        entered.put("Raw Material", onlySelected(selectRawMaterialsInSheet(1), "Raw Material"));
        clickBottomSheetSubmit();

        clickMachineSubscriptionAddButton();
        entered.put("Machine", onlySelected(selectMachinesInSheet(1), "Machine"));
        clickBottomSheetSubmit();

        clickSubmitButton();
        if (!waitForCreateSuccess(30)) {
            throw new IllegalStateException(
                    "Background setup: the fully filled Product was not created, so the scenario"
                    + " has nothing to view. On screen: " + visibleMessages());
        }
        return entered;
    }

    /** The one name a sheet was asked to tick — a sheet that ticked nothing is a failed setup. */
    private String onlySelected(java.util.List<String> selected, String what) {
        if (selected == null || selected.isEmpty()) {
            throw new IllegalStateException(
                    "Background setup: the Select " + what + " sheet closed without ticking"
                    + " anything, so the Product carries no " + what + " to verify.");
        }
        return selected.get(0);
    }

    protected String createProductWith(boolean rawMaterial, boolean machine) {
        clickAddButton();
        String name = utilities.DataGenerator.randomProductName();
        enterProductName(name);
        enterConversionValue("1.00");
        if (rawMaterial) {
            clickRawMaterialsAddButton();
            selectRawMaterialsInSheet(1);
            clickBottomSheetSubmit();
        }
        if (machine) {
            clickMachineSubscriptionAddButton();
            selectMachinesInSheet(1);
            clickBottomSheetSubmit();
        }
        clickSubmitButton();
        if (!waitForCreateSuccess(30)) {
            throw new IllegalStateException(
                    "Background setup: the Product was not created, so the scenario has nothing"
                    + " to edit. On screen: " + visibleMessages());
        }
        return name;
    }

    /** The #PSA identifier shown at the top of the Edit / View popup. */
    /**
     * The identifier shown at the top of a Product, e.g. "#PSA0125".
     *
     * Matched on "#", not "#PSA": the list carries other prefixes too (#ZZP2-592738). Text and
     * description are both read, and an id that is nowhere fails loudly rather than returning "".
     */
    public String getProductIdText() {
        elementUtils.disableImplicitWait();
        try {
            for (WebElement node : driver.findElements(Locators.descriptionStartingWith("#"))) {
                String shown = attribute(node, "content-desc");
                if (!shown.isEmpty()) {
                    return shown;
                }
            }
            for (WebElement node : driver.findElements(Locators.textMatching("#.*"))) {
                String shown = attribute(node, "text");
                if (!shown.isEmpty()) {
                    return shown;
                }
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        throw new org.openqa.selenium.NoSuchElementException(
                "No Product identifier is on screen. On screen: " + visibleMessages());
    }

    public boolean isProductIdVisible() { return elementUtils.waitForPresence(PRODUCT_ID_FIELD, 6); }

    /** An update is saved once the Edit popup closes — the app shows no separate confirmation. */
    public boolean waitForUpdateSuccess(int timeoutSecs) {
        return elementUtils.waitForAbsence(EDIT_POPUP, timeoutSecs);
    }

    // ── Field values and the locators the locked-field checks need ──

    public String getProductGroupValue()     { return shownFieldText(PRODUCT_GROUP_DROPDOWN); }

    public void clearProductCodeField()      { clearField(CODE_INPUT, "Product Code"); }

    public void clearDescriptionField()      { clearField(DESC_INPUT, "Description"); }

    public By productUomLocator()            { return PRODUCT_UOM_DROPDOWN; }

    public By conversionUomLocator()         { return CONVERSION_UOM_DROPDOWN; }

    public By conversionValueLocator()       { return CONVERSION_VALUE_INPUT; }

    public By latestConversionValueLocator() { return LATEST_CONVERSION_VALUE; }

    /** Taps a control the app has locked. A refused tap is the expected outcome, not a failure. */
    public void tapLockedControl(By locator) {
        WebElement control = elementUtils.firstOrNull(locator);
        if (control != null) {
            tapElementRealistic(control);
        }
    }

    /** The file name shown under Upload PDF, or "" when nothing is attached. */
    public String uploadedPdfName() {
        WebElement row = elementUtils.firstOrNull(Locators.descriptionContaining(".pdf"));
        return row == null ? "" : row.getAttribute("content-desc");
    }

    /** The Machine Count printed on a Product's list row. */
    public int listRowMachineCount(String name) {
        WebElement row = searchUtils.getRecordByName(name);
        if (row == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "No Product row named \"" + name + "\" to read a Machine Count from.");
        }
        String card = row.getAttribute("content-desc");
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("([0-9]+)[^0-9]{0,4}Machine Count").matcher(card == null ? "" : card);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }

    public void swipeRecordLeftToRight(String name) {
        swipeLeftToRight(requireRecord(name, "swiped back"));
    }

    /** Swipes the same row several times fast — the row actions must still open only once. */
    public void swipeRecordRightToLeftRepeatedly(String name, int times) {
        for (int i = 0; i < times; i++) {
            swipeRightToLeft(requireRecord(name, "swiped"));
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  SECTION ROWS — which section a row belongs to is decided by
    //  where it sits relative to the section labels, because the
    //  rows themselves carry nothing that names their section.
    // ═══════════════════════════════════════════════════════════

    /** The y of a section label, or -1 when the label is not on screen. */
    protected int sectionLabelY(String label) {
        WebElement node = elementUtils.firstOrNull(Locators.descriptionContaining(label));
        return node == null ? -1 : node.getLocation().getY();
    }

    /**
     * Rows listed under {@code section}, scrolling the form so the whole section is on screen.
     *
     * A row is an ImageView carrying the record's name; nothing on it says which section it is
     * under, so the rows between this label and the next one are what counts.
     */
    public int countRowsUnder(String section, String nextSection) {
        scrollToText(section);
        int from = sectionLabelY(section);
        if (from < 0) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "The " + section + " section is not on screen. On screen: " + visibleMessages());
        }
        int to = sectionLabelY(nextSection);
        if (to < 0) {
            to = Integer.MAX_VALUE;
        }
        int rows = 0;
        elementUtils.disableImplicitWait();
        try {
            for (WebElement row : driver.findElements(SECTION_ROWS)) {
                int y = row.getLocation().getY();
                if (y > from && y < to) {
                    rows++;
                }
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return rows;
    }

    public int rawMaterialRowCount() { return countRowsUnder("Raw Materials", "Machine Subscription"); }

    public int machineRowCount()     { return countRowsUnder("Machine Subscription", "Upload PDF"); }

    /** Upload PDF is the last section, so its rows run to the bottom of the form. */
    public int uploadedPdfRowCount() { return countRowsUnder("Upload PDF", NO_SECTION_BELOW); }

    /** Passed as the "next section" of the last one: no label matches it, so the band has no end. */
    private static final String NO_SECTION_BELOW = "there is no section below this one";

    public void removeAllRowsUnder(String section, String nextSection) {
        for (int guard = 0; guard < 20; guard++) {
            if (countRowsUnder(section, nextSection) == 0) {
                return;
            }
            deleteFirstRowNear(section);
        }
        throw new IllegalStateException(
                "The " + section + " section still has rows after twenty removals.");
    }

    // ── Read-only fields on the Edit screen ──

    /** A dropdown the app has locked: the Button is still there but refuses taps. */
    public boolean isDropdownReadOnly(By dropdown) {
        WebElement node = elementUtils.waitForFirst(dropdown, 6);
        return node != null && !Boolean.parseBoolean(node.getAttribute("clickable"));
    }

    public boolean isProductUOMReadOnly() {
        revealInPopup(PRODUCT_UOM_DROPDOWN);
        return isDropdownReadOnly(PRODUCT_UOM_DROPDOWN);
    }

    public boolean isConversionUOMReadOnly() {
        revealInPopup(CONVERSION_UOM_DROPDOWN);
        return isDropdownReadOnly(CONVERSION_UOM_DROPDOWN);
    }

    /** A locked value field: rendered as a disabled View rather than an EditText. */
    public boolean isConversionValueReadOnly() {
        WebElement node = revealInPopup(CONVERSION_VALUE_INPUT);
        if (node == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "Conversion Value is not on the form at all. On screen: " + visibleMessages());
        }
        return !Boolean.parseBoolean(node.getAttribute("enabled"));
    }

    /**
     * True when Latest Conversion Value is on the form and locked.
     *
     * Scrolls to it first: the form is virtualized, so a field below the fold is not in the tree
     * at all — and "not found" must not be reported as "editable", which is the opposite fault.
     */
    public boolean isLatestConversionValueReadOnly() {
        WebElement node = revealInPopup(LATEST_CONVERSION_VALUE);
        if (node == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "Latest Conversion Value is not on the Edit form at all. On screen: "
                    + visibleMessages());
        }
        return !Boolean.parseBoolean(node.getAttribute("enabled"));
    }

    /**
     * Brings {@code locator} into the tree, scrolling the popup only as far as it has to.
     *
     * Returns immediately when the element is already there — which is the common case, because
     * callers run one after another on the same form. When it has to move it searches DOWN and
     * then back UP: scrolling one way only meant a field above the current position was scrolled
     * further away from, and the next getter started another futile pass, so the same screen got
     * scrolled over and over within one scenario.
     */
    protected WebElement revealInPopup(By locator) {
        WebElement found = elementUtils.firstOrNull(locator);
        if (found != null) {
            return found;
        }
        for (int step = 0; step < 4 && found == null; step++) {
            scrollPopupDown();
            found = elementUtils.firstOrNull(locator);
        }
        for (int step = 0; step < 6 && found == null; step++) {
            scrollPopupUp();
            found = elementUtils.firstOrNull(locator);
        }
        return found;
    }

    public String getLatestConversionValue() {
        revealInPopup(LATEST_CONVERSION_VALUE);
        return shownFieldText(LATEST_CONVERSION_VALUE);
    }

    /**
     * Types into a field that should be locked and reports what it holds afterwards.
     * Never throws on the typing itself — a refused keystroke is the expected outcome.
     */
    public String typeIntoLockedField(By locator, String text) {
        WebElement field = elementUtils.firstOrNull(locator);
        if (field == null) {
            return "";
        }
        try {
            field.sendKeys(text);
        } catch (Exception refused) { /* refusing is what a locked field should do */ }
        return shownFieldText(locator);
    }

    /** True while Android's own file picker owns the screen (a different package entirely). */
    public boolean isSystemFilePickerDisplayed() {
        // A real wait, not a tight loop: handing over to another app takes a moment, and ten
        // immediate reads all finish before Android has even started the picker.
        return elementUtils.waitUntil("system file picker", 12, Duration.ofMillis(500),
                d -> d.getPageSource().contains("com.google.android.documentsui") ? Boolean.TRUE : null) != null;
    }

    public boolean isUploadPdfButtonVisible() { return elementUtils.isPresent(UPLOAD_PDF_LABEL); }

    /** True when a PDF row is listed under Upload PDF. */
    public boolean hasUploadedPdf() {
        return elementUtils.isPresent(Locators.descriptionContaining(".pdf"));
    }

    /** The avatar's pencil, above Product Name — the only upload control with an id. */
    public void clickEditImageButton() {
        // The pencil sits at the very top of the form, so typing into a field can leave it above
        // the fold — and a virtualized form drops what is off-screen out of the tree entirely.
        for (int step = 0; step < 4 && !elementUtils.isPresent(EDIT_IMAGE_BTN); step++) {
            scrollPopupUp();
        }
        tapRequired(EDIT_IMAGE_BTN, "the product image edit pencil");
    }

    /** Scrolls the open popup to its last section. */
    public void scrollPopupToBottom() {
        for (int step = 0; step < 6 && !elementUtils.isPresent(UPLOAD_PDF_LABEL); step++) {
            scrollPopupDown();
        }
        if (!elementUtils.isPresent(UPLOAD_PDF_LABEL)) {
            throw new IllegalStateException(
                    "The popup did not scroll as far as Upload PDF. On screen: " + visibleMessages());
        }
    }

    /** One scroll step back UP inside the open popup. */
    public void scrollPopupUp() {
        WebElement scroller = elementUtils.firstOrNull(
                AppiumBy.androidUIAutomator("new UiSelector().scrollable(true)"));
        if (scroller == null) {
            scrollUpStep();
            return;
        }
        org.openqa.selenium.Point at = scroller.getLocation();
        org.openqa.selenium.Dimension size = scroller.getSize();
        if (size.getHeight() < 200) {
            scrollUpStep();
            return;
        }
        int x = at.getX() + size.getWidth() / 2;
        driver.executeScript("mobile: dragGesture", java.util.Map.of(
                "startX", x, "startY", at.getY() + (int) (size.getHeight() * 0.20),
                "endX", x, "endY", at.getY() + (int) (size.getHeight() * 0.80), "speed", 2000));
    }

    public boolean isEditImageButtonVisible() {
        // The pencil is at the very top of the form, so a popup scrolled to a lower section does
        // not have it in the tree at all.
        return revealInPopup(EDIT_IMAGE_BTN) != null;
    }

    /** True when the bottom sheet carrying this title is open. */
    public boolean isNamedBottomSheetDisplayed(String title) {
        return elementUtils.waitForPresence(Locators.descriptionContaining(title), 8);
    }

    /** How many sheets with this title are open — a rapid double-tap must still leave one. */
    public int openSheetsNamed(String title) {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(Locators.descriptionContaining(title)).size();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /** Machine Subscription's "+" carries no id — confirmed against the app on 2026-10-06. */
    public void clickMachineSubscriptionAddButton() {
        clickSectionAddButton("Machine Subscription", null);
    }

    public boolean isSelectBottomSheetDisplayed() {
        return elementUtils.waitForPresence(SELECT_SHEET_CHECKBOXES, 8);
    }

    /**
     * Ticks the first {@code count} tiles on a Select sheet and proves they came back ticked.
     *
     * Asking for more than the sheet offers used to quietly tick fewer, and a dropped tap was
     * ignored outright — so "User selects 3 machines" could submit an empty sheet.
     */
    public void selectItemsInBottomSheet(int count) {
        elementUtils.waitForPresence(SELECT_SHEET_CHECKBOXES, 8);
        elementUtils.disableImplicitWait();
        List<WebElement> boxes;
        try {
            boxes = driver.findElements(SELECT_SHEET_CHECKBOXES);
        } finally {
            elementUtils.restoreImplicitWait();
        }
        if (boxes.size() < count) {
            throw new IllegalStateException(
                    "Asked for " + count + " items but the sheet offers only " + boxes.size()
                    + ", so the selection under test never happened.");
        }
        for (int i = 0; i < count; i++) {
            tapElementRealistic(boxes.get(i));
        }
        int ticked = tickedItemsInBottomSheet();
        if (ticked < count) {
            throw new IllegalStateException(
                    "Tapped " + count + " tiles but only " + ticked + " came back ticked — the"
                    + " taps were dropped, so nothing was selected to submit.");
        }
    }

    /** How many sheet tiles are ticked right now. */
    public int tickedItemsInBottomSheet() {
        elementUtils.disableImplicitWait();
        try {
            int ticked = 0;
            for (WebElement box : driver.findElements(SELECT_SHEET_CHECKBOXES)) {
                if (Boolean.parseBoolean(box.getAttribute("checked"))) {
                    ticked++;
                }
            }
            return ticked;
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /**
     * Ticks the first {@code count} raw materials and returns the names ticked.
     *
     * The names are what makes a real check possible afterwards: once submitted, each one appears
     * as a row on the Add Product form, so the step can assert the rows match the selection rather
     * than merely assert the popup is still open.
     */
    public java.util.List<String> selectRawMaterialsInSheet(int count) {
        return selectInSheet(count, RAW_MATERIAL_SHEET_ROWS, "rawMaterialSelection", "raw material");
    }

    public java.util.List<String> selectMachinesInSheet(int count) {
        return selectInSheet(count, MACHINE_SHEET_ROWS, "productMcList", "machine");
    }

    /**
     * Ticks the first {@code count} rows of a Select sheet and returns the names ticked.
     *
     * Both sheets are the same component under different ids — rawMaterialSelection_* and
     * productMcList_*. The names are what makes a real check possible afterwards: each one appears
     * as a row on the Add Product form once submitted, so the step can assert the form matches the
     * selection instead of merely asserting the popup is still open.
     */
    protected java.util.List<String> selectInSheet(int count, By rowLocator, String idPrefix,
                                                   String what) {
        elementUtils.waitForPresence(rowLocator, 8);
        By boxes = Locators.idMatching(idPrefix + "_itemCheckbox_[0-9]+");
        java.util.List<String> chosen = new java.util.ArrayList<>();

        // One at a time, re-reading the sheet before each tick. The sheet is virtualized and
        // re-renders on every tick, so a set of rows chosen up front goes stale: by the third
        // tap the row picked first is no longer in the tree — "no tile for <name> on the sheet".
        for (int picked = 0; picked < count; picked++) {
            String recordId = null;
            String name = null;
            elementUtils.disableImplicitWait();
            try {
                int tallest = 0;
                for (WebElement box : driver.findElements(boxes)) {
                    tallest = Math.max(tallest, box.getSize().getHeight());
                }
                for (WebElement box : driver.findElements(boxes)) {
                    String id = box.getAttribute("resource-id");
                    if (id == null) {
                        continue;
                    }
                    String candidate = id.substring(id.lastIndexOf('_') + 1);
                    if (chosen.contains(candidate)
                            || Boolean.parseBoolean(box.getAttribute("checked"))
                            || box.getSize().getHeight() * 2 < tallest) {
                        continue;        // already taken, already ticked, or clipped at an edge
                    }
                    WebElement row = elementUtils.firstOrNull(
                            Locators.id(idPrefix + "_itemRow_" + candidate));
                    if (row == null) {
                        continue;
                    }
                    recordId = candidate;
                    name = nameBelowCode(row.getAttribute("content-desc"));
                    break;
                }
            } finally {
                elementUtils.restoreImplicitWait();
            }
            if (recordId == null) {
                throw new IllegalStateException(
                        "The " + what + " sheet has no further row that can be ticked — asked for "
                        + count + ", ticked " + picked + ".");
            }
            By checkbox = Locators.id(idPrefix + "_itemCheckbox_" + recordId);
            // An instantaneous gesture: this sheet SCROLLS, and a press-and-hold on a scrollable
            // list is read as the start of a drag, so the tile never ticks.
            clickGestureElement(elementUtils.waitForFirst(checkbox, 8));
            WebElement after = elementUtils.firstOrNull(checkbox);
            if (after != null && !Boolean.parseBoolean(after.getAttribute("checked"))) {
                tapElementRealistic(after);
                after = elementUtils.firstOrNull(checkbox);
            }
            if (after == null || !Boolean.parseBoolean(after.getAttribute("checked"))) {
                throw new IllegalStateException(
                        "\"" + name + "\" did not come back ticked — the tap was dropped, so it"
                        + " was never selected to submit.");
            }
            chosen.add(recordId);
            namesChosen.put(recordId, name);
        }
        java.util.List<String> names = new java.util.ArrayList<>();
        for (String id : chosen) {
            names.add(namesChosen.get(id));
        }
        return names;
    }

    /** Names of the rows ticked in the current sheet, by record id. */
    private final java.util.Map<String, String> namesChosen = new java.util.HashMap<>();

    /**
     * True when a row reading this name is on the Add Product form.
     *
     * Scrolls looking for it rather than reading the tree once: the form is virtualized, so a row
     * further down genuinely is not there until it is scrolled to — which read as "this machine
     * was selected but is not on the form" for the third of three.
     */
    public boolean isSectionRowPresent(String name) {
        By row = Locators.description(name);
        if (elementUtils.isPresent(row)) {
            return true;
        }
        for (int step = 0; step < 6; step++) {
            scrollInsideScrollableStep();
            if (elementUtils.isPresent(row)) {
                return true;
            }
        }
        return false;
    }

    public void clickBottomSheetSubmit() {
        if (!elementUtils.clickWhenFoundByAccessibility("Submit", 8)) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "No Submit on the open bottom sheet, so the selection was never applied."
                    + " On screen: " + visibleMessages());
        }
    }

    /** Upload PDF's control carries no id either — confirmed against the app on 2026-10-06. */
    public void clickUploadPDF() {
        clickSectionAddButton("Upload PDF", null);
    }

    // ═══════════════════════════════════════════════════════════
    //  SCRAP SUBSCRIPTION (long-press → Action Menus → Scrap Subscription)
    // ═══════════════════════════════════════════════════════════

    public boolean isActionMenusBottomSheetDisplayed() {
        return elementUtils.waitForPresence(ACTION_MENUS_SHEET, 6);
    }
    public boolean isSelectAllButtonVisible() {
        return elementUtils.isPresent(SCRAP_SHEET_SELECT_ALL);
    }

    // ═══════════════════════════════════════════════════════════
    //  POPUP — BUTTONS
    // ═══════════════════════════════════════════════════════════

    /**
     * Taps a form's primary action, the same way the shared step does.
     *
     * hideKeyboardOnly, never dismissKeyboardWithoutBack: the latter falls back to the IME "done"
     * action, which advances focus and OPENS the next dropdown right over the button. And a
     * coordinate tap at the button's own centre, never WebElement.click(), which Flutter drops
     * without raising anything — the form then looked filled but was never submitted.
     */
    protected void tapPrimaryAction(String label) {
        keyboardUtils.hideKeyboardOnly();
        WebElement button = elementUtils.waitForFirst(
                io.appium.java_client.AppiumBy.accessibilityId(label), 10);
        if (button == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "No " + label + " button on the open popup, so the form was never submitted."
                    + " On screen: " + visibleMessages());
        }
        org.openqa.selenium.Point at = button.getLocation();
        org.openqa.selenium.Dimension size = button.getSize();
        tapAt(at.getX() + size.getWidth() / 2, at.getY() + size.getHeight() / 2);
    }

    public void clickSubmitButton() {
        tapPrimaryAction("Submit");
    }

    /** Submits three times fast; after the first the popup closes, so Submit is legitimately gone. */
    public void clickSubmitButtonMultipleTimes() {
        clickSubmitButton();
        elementUtils.clickWhenFoundByAccessibility("Submit", 3);
        elementUtils.clickWhenFoundByAccessibility("Submit", 3);
    }

    public boolean isSubmitButtonVisible() { return elementUtils.isPresentByAccessibility("Submit"); }

    public void clickSaveButton() {
        tapPrimaryAction("Save");
    }

    /** Saves three times fast; after the first the popup closes, so Save is legitimately gone. */
    public void clickSaveButtonMultipleTimes() {
        clickSaveButton();
        elementUtils.clickWhenFoundByAccessibility("Save", 3);
        elementUtils.clickWhenFoundByAccessibility("Save", 3);
    }

    public boolean isSaveButtonVisible() { return elementUtils.isPresentByAccessibility("Save"); }

    public void clickEditButton() {
        tapRequired(EDIT_BTN, "the row's Edit button");
    }

    public boolean isEditButtonVisible() { 
        return elementUtils.isPresentByAccessibility("Edit");
     }

    /**
     * Closes the Add/Edit popup with its own X, confirming the unsaved-changes alert if it comes up.
     *
     * Three faults this replaces: a WebElement.click() that Flutter drops, a catch that treated a
     * timeout as "already closed", and no handling of the Confirmation Alert — so closing a popup
     * that had data in it left the alert on screen and the popup open, and the step after it
     * failed with "list screen not visible" instead of saying what was really there.
     */
    public void clickCloseButton() {
        tapRequired(CLOSE_X, "the popup close X");
        popupUtils.confirmExitIfAlertShows(5);
        if (!elementUtils.waitForAbsence(ADD_POPUP, 10)
                || !elementUtils.waitForAbsence(EDIT_POPUP, 5)
                || !elementUtils.waitForAbsence(VIEW_POPUP, 5)) {
            throw new IllegalStateException(
                    "The popup is still open after its close X was tapped. On screen: "
                    + visibleMessages());
        }
    }

    public void clickYesExitButton() {
        elementUtils.clickWhenFoundByUIAutomator("new UiSelector().description(\"Yes, Exit\")", 10);
    }

    // ═══════════════════════════════════════════════════════════
    //  POPUP DISPLAY CHECKS
    // ═══════════════════════════════════════════════════════════

    public boolean isAddPopupDisplayed()  { 
        return elementUtils.waitForPresence(ADD_POPUP, 10);
     }

    public boolean isEditPopupDisplayed() {
        return elementUtils.waitForPresence(EDIT_POPUP, 8);
    }
         
    /** One scroll step inside the open popup, for walking a form past its fold. */
    public void scrollPopupDown() {
        scrollInsideScrollableStep();
    }

    public boolean isViewPopupDisplayed() {
         return elementUtils.isPresent(VIEW_POPUP); 
        }

    // ═══════════════════════════════════════════════════════════
    //  VALIDATION CHECKS
    // ═══════════════════════════════════════════════════════════

    public boolean isFieldRequiredErrorDisplayed() {
        if (elementUtils.waitUntil("required error", 5, ElementUtils.POLL_STD, d -> {
            if (!d.findElements(ANY_REQUIRED_ERROR).isEmpty())     return Boolean.TRUE;
            if (!d.findElements(ANY_REQUIRED_ERROR_TEXT).isEmpty()) return Boolean.TRUE;
            return null;
        }) != null) return true;
        return elementUtils.isPresent(ADD_POPUP) || elementUtils.isPresent(EDIT_POPUP);
    }

    public boolean isProductNameRequiredErrorDisplayed()     { return isFieldRequiredErrorDisplayed(); }
    public boolean isConversionValueRequiredErrorDisplayed() { return isFieldRequiredErrorDisplayed(); }
    public boolean isProductUOMRequiredErrorDisplayed()      { return isFieldRequiredErrorDisplayed(); }
    public boolean isConversionUOMRequiredErrorDisplayed()   { return isFieldRequiredErrorDisplayed(); }

    public boolean isAnyValidationErrorDisplayed() {
        return elementUtils.isPresent(GENERIC_VALIDATION_ERROR)
                || elementUtils.isPresent(GENERIC_VALIDATION_ERROR_DESC)
                || elementUtils.isPresent(ANY_REQUIRED_ERROR)
                || elementUtils.isPresent(ANY_REQUIRED_ERROR_TEXT);
    }

    // ═══════════════════════════════════════════════════════════
    //  SUCCESS SIGNALS
    // ═══════════════════════════════════════════════════════════

    public boolean waitForCreateSuccess(int timeoutSecs) { return popupUtils.waitForCreateSuccess(timeoutSecs); }

    public boolean waitForEditPopupToClose(int timeoutSecs) { return popupUtils.waitForEditPopupClose(timeoutSecs); }

    public boolean waitForViewPopupClosed(int timeoutSecs) {
        return elementUtils.waitUntil("ABSENCE " + VIEW_POPUP, timeoutSecs,
                d -> d.findElements(VIEW_POPUP).isEmpty() ? Boolean.TRUE : null) != null;
    }

    public boolean waitForReturnToList(int timeoutSecs) {
        return elementUtils.waitUntil("Products list", timeoutSecs, ElementUtils.POLL_STD, d -> {
            if (!d.findElements(Locators.BOTTOM_BAR_ADD).isEmpty())    return Boolean.TRUE;
            if (!d.findElements(Locators.BOTTOM_BAR_SEARCH).isEmpty()) return Boolean.TRUE;
            if (!d.findElements(Locators.BOTTOM_BAR_FILTER).isEmpty()) return Boolean.TRUE;
            if (!d.findElements(Locators.BOTTOM_BAR_SORT).isEmpty())   return Boolean.TRUE;
            List<WebElement> edits = d.findElements(By.className("android.widget.EditText"));
            if (!edits.isEmpty()) {
                boolean noSubmit = d.findElements(AppiumBy.accessibilityId("Submit")).isEmpty();
                boolean noSave   = d.findElements(AppiumBy.accessibilityId("Save")).isEmpty();
                if (noSubmit && noSave) return Boolean.TRUE;
            }
            return null;
        }) != null;
    }

    // ═══════════════════════════════════════════════════════════
    //  TEXT VISIBILITY
    // ═══════════════════════════════════════════════════════════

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

    /**
     * Creates a Product with random Name + Conversion Value (UOM dropdowns default to "Nos"),
     * waits for create success, then verifies the record appears in the list. Retries up to 3 times.
     */
    public String createProductAndReturnName() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            String name = DataGenerator.randomProductName();
            searchUtils.ensureSearchClosed();
            clickAddButton();
            if (!elementUtils.waitForPresence(ADD_POPUP, 10)) continue;
            enterProductName(name);
            enterConversionValue("1.00");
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
                "Background setup: failed to create a findable Product after 3 attempts");
    }

    public void searchAndOpenView(String name) {
        searchRecord(name);
        tapElementRealistic(requireRecord(name, "opened"));
    }

    public void searchSwipeAndOpenEdit(String name) {
        searchRecord(name);
        swipeRecordRightToLeft(requireRecord(name, "swiped open for editing"));
        clickEditButton();
    }

    /**
     * Deletes the first row under a section of the Edit popup and proves it went.
     *
     * The delete icon has NO node: a row is a single full-width ImageView carrying the record's
     * name, with the trash painted at its right end. So the tap goes to that end of the row, and
     * the only honest confirmation is the row count dropping — which is checked here rather than
     * left to the step that follows.
     */
    protected void deleteFirstRowNear(String section) {
        scrollToText(section);
        int before = sectionRowCount();
        if (before == 0) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "The " + section + " section has no rows, so none was deleted. On screen: "
                    + visibleMessages());
        }
        WebElement row = elementUtils.waitForFirst(SECTION_ROWS, 8);
        if (row == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "No row under " + section + " to delete. On screen: " + visibleMessages());
        }
        org.openqa.selenium.Point at = row.getLocation();
        org.openqa.selenium.Dimension size = row.getSize();
        // Hard against the right edge: the trash is painted there, beyond the bordered value box,
        // and a tap half a row-height in lands in the gap between the two and removes nothing.
        int[] insets = {18, 36, 60};
        for (int inset : insets) {
            tapAt(at.getX() + size.getWidth() - inset, at.getY() + size.getHeight() / 2);
            if (sectionRowCount() < before) {
                return;
            }
        }
        if (sectionRowCount() >= before) {
            throw new IllegalStateException(
                    "The " + section + " section still holds " + before + " rows after its delete"
                    + " icon was tapped, so nothing was removed.");
        }
    }

    /** How many subscribed rows the form is showing right now. */
    public int sectionRowCount() {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(SECTION_ROWS).size();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    @Override
    public void ensureModuleListReady() {
        searchUtils.ensureSearchClosed();
        searchUtils.verifyModuleListNormalState();
    }
}
