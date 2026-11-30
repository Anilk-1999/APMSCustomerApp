package pageObject.configurations.spares;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import pageObject.BasePage;
import utilities.ElementUtils;
import utilities.Locators;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class SpareCreatePage extends BasePage {

    public SpareCreatePage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — LIST SCREEN
    // ═══════════════════════════════════════════════════════════

    protected static final By ADD_BTN     = Locators.BOTTOM_BAR_ADD;
    protected static final By SEARCH_BTN  = Locators.BOTTOM_BAR_SEARCH;
    protected static final By SORT_BTN    = Locators.BOTTOM_BAR_SORT;
    protected static final By FILTER_BTN  = Locators.BOTTOM_BAR_FILTER;
    protected static final By ROWS        = Locators.idMatching("spareWidget_item_[0-9]+");
    protected static final By ROW_EDIT    = Locators.idMatching("spareWidget_editBtn_[0-9]+");
    protected static final By ROW_DELETE  = Locators.idMatching("spareWidget_deleteBtn_[0-9]+");
    protected static final By LIST_HEADER = Locators.descriptionContaining("All spares information in the unit");
    protected static final By NO_RESULTS  = Locators.NO_RESULTS;
    protected static final By EDIT_TEXT   = By.className("android.widget.EditText");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — ADD / EDIT / VIEW POPUP
    // ═══════════════════════════════════════════════════════════

    protected static final By ADD_POPUP  = AppiumBy.accessibilityId("Add New Spare");
    protected static final By EDIT_POPUP = AppiumBy.accessibilityId("Edit Spare");
    protected static final By VIEW_POPUP = AppiumBy.accessibilityId("View Spare");

    protected static final By CLOSE_BTN      = Locators.POPUP_CLOSE;
    protected static final By SUBMIT_BTN     = Locators.id("addSpare_submitBtn");
    protected static final By SPARE_ID       = Locators.descriptionMatching("#SPA[0-9]+");
    protected static final By STATUS_CONTROL = Locators.idMatching("addSpare_status.*");
    protected static final By IMAGE_TILE     = Locators.id("addSpare_addImageTile");

    protected static final By UOM_DROPDOWN   = Locators.id("addSpare_uomDropdown");
    protected static final By UOM_SEARCH     = AppiumBy.xpath("//android.widget.EditText[@hint='Search...']");
    protected static final By UOM_OPTIONS    = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.Button\").descriptionMatches(\".+\")");

    /** UOM is the dropdown: its value and its hint both live in the button's content-desc. */
    public enum Field {
        NAME("Spare Name", Locators.id("addSpare_spareNameField")),
        CODE("Spare Code", Locators.id("addSpare_partNoField")),
        UOM("UOM", Locators.id("addSpare_uomDropdown")),
        CURRENT_STOCK("Current Stock", Locators.id("addSpare_currentStockField")),
        DESCRIPTION("Description", Locators.id("addSpare_descriptionField"));

        public final String label;
        final By locator;

        Field(String label, By locator) {
            this.label = label;
            this.locator = locator;
        }

        public static Field of(String label) {
            return Arrays.stream(values()).filter(f -> f.label.equals(label)).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("No Spare field is called '" + label + "'"));
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — BANNERS, EXIT CONFIRMATION, SORT, FILTER, NAVIGATION
    // ═══════════════════════════════════════════════════════════

    protected static final By BANNER_TITLES = Locators.descriptionMatching("(?s)(Success|Invalid|Alert).*");

    protected static final By EXIT_ALERT       = Locators.EXIT_ALERT;
    protected static final By EXIT_CONFIRM     = Locators.EXIT_CONFIRM;
    protected static final By EXIT_DISMISS     = Locators.EXIT_ALERT_CLOSE;

    protected static final By SORT_APPLY       = Locators.id("spareSort_applyBtn");
    protected static final By FILTER_APPLY     = Locators.FILTER_APPLY;

    protected static final Map<String, String> SORT_KEYS = Map.of(
            "Spare Id", "ms_spare_gid",
            "Name", "ms_spare_name",
            "UOM", "gs_uom_name",
            "Status", "status");

    protected static final By BACK_ARROW          = Locators.BACK_BUTTON;
    protected static final By ACCOUNT_PREFERENCES = Locators.ACCOUNT_PREFERENCES_HEADER;

    // ═══════════════════════════════════════════════════════════
    //  THE ROW MODEL
    // ═══════════════════════════════════════════════════════════

    /**
     * "#SPA0024 / name / Active / code / Spare Code / uom / UOM / stock / Stock" — and, once a stock update has
     * saved one, "/ remark / Stock Remark" after it. Each value sits on the line before its label.
     */
    public record SpareRow(String id, String name, String status, String code, String uom, String stock, String remark) {

        static SpareRow parse(String desc) {
            if (desc == null) return null;
            String[] lines = desc.split("\n");
            if (lines.length < 9 || !lines[0].trim().matches("#SPA[0-9]+")) return null;
            return new SpareRow(lines[0].trim(), lines[1].trim(), lines[2].trim(), valueBefore(lines, "Spare Code"),
                    valueBefore(lines, "UOM"), valueBefore(lines, "Stock"), valueBefore(lines, "Stock Remark"));
        }

        private static String valueBefore(String[] lines, String label) {
            for (int i = 4; i < lines.length; i++) {
                if (lines[i].trim().equals(label)) return lines[i - 1].trim();
            }
            return "";
        }

        public int idNumber() {
            return Integer.parseInt(id.replaceAll("[^0-9]", ""));
        }

        public boolean hasIdAndStatus() {
            return id.matches("#SPA[0-9]+") && (status.equals("Active") || status.equals("Inactive"));
        }
    }

    /** Digits with at most one decimal point and at least one digit: "10", "2.25", ".5", "5.". */
    public static boolean isPlainStock(String typed) {
        return typed.trim().matches("[0-9]*\\.?[0-9]*") && typed.trim().matches(".*[0-9].*");
    }

    /** A stock the app saves: at most 6 digits before the point and 2 after ("999999.99"). */
    public static boolean isSavableStock(String typed) {
        return isPlainStock(typed) && typed.trim().matches("[0-9]{0,6}(\\.[0-9]{0,2})?");
    }

    /** The app shows a stock as a decimal number: "10" is listed as "10.0", "2.50" as "2.5". */
    public static String shownStock(String typed) {
        String plain = new BigDecimal(typed.trim()).stripTrailingZeros().toPlainString();
        return plain.contains(".") ? plain : plain + ".0";
    }

    // ═══════════════════════════════════════════════════════════
    //  SHARED HELPERS
    // ═══════════════════════════════════════════════════════════

    protected List<WebElement> findAll(By locator) {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(locator);
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    protected WebElement required(By locator, String what, int timeoutSecs) {
        WebElement element = elementUtils.waitForFirst(locator, timeoutSecs);
        if (element == null) {
            throw new NoSuchElementException(what + " not found (" + locator + ")");
        }
        return element;
    }

    protected void tapRealistic(By locator, String what, int timeoutSecs) {
        actionHelper.tapElementRealistic(required(locator, what, timeoutSecs));
    }

    protected <T> T poll(int timeoutSecs, Supplier<T> read, Predicate<T> done) {
        T first = read.get();
        if (done.test(first)) return first;
        return elementUtils.waitForValue("Spares poll", timeoutSecs, ElementUtils.POLL_STD, read, done);
    }

    protected void closeKeyboard() {
        keyboardUtils.dismissKeyboardWithoutBack();
    }

    protected String labelsOnScreen() {
        List<String> labels = new ArrayList<>();
        for (WebElement e : findAll(Locators.descriptionMatching(".+"))) {
            try {
                String d = e.getAttribute("content-desc");
                if (!d.contains("notification") && labels.size() < 15) labels.add(d.replace("\n", " / "));
            } catch (Exception stale) {
                return String.join(" | ", labels);
            }
        }
        return String.join(" | ", labels);
    }

    /**
     * A popup grown to full height (a 250-character Description does it) puts its Close X at y 94-178, under a
     * 145 px status bar. A tap at the X's centre then lands on the status bar and the app never sees it. So tap
     * inside the X, below the status bar.
     */
    protected void tapCloseX(String what) {
        Rectangle r = required(CLOSE_BTN, what, 10).getRect();
        int y = Math.min(Math.max(r.getY() + r.getHeight() / 2, statusBarHeight() + 12), r.getY() + r.getHeight() - 4);
        actionHelper.tapAtRealistic(r.getX() + r.getWidth() / 2, y);
    }

    // ═══════════════════════════════════════════════════════════
    //  LIST SCREEN
    // ═══════════════════════════════════════════════════════════

    public void clickAddButton() {
        if (!tapUntilOpens(ADD_BTN, ADD_POPUP, "Add button on the Spares list")) {
            throw new IllegalStateException("Add New Spare popup did not open. On screen: " + labelsOnScreen());
        }
    }

    public void clickAddButtonTwiceQuickly() {
        doubleClickGestureElement(required(ADD_BTN, "Add button on the Spares list", 10));
    }

    public int addPopupCount() {
        elementUtils.waitForPresence(ADD_POPUP, 15);
        return findAll(ADD_POPUP).size();
    }

    public boolean isListScreenDisplayed() { return elementUtils.waitForPresence(ADD_BTN, 15); }

    public boolean isListButtonVisible(String which) {
        By button = switch (which) {
            case "Search" -> SEARCH_BTN;
            case "Add"    -> ADD_BTN;
            case "Sort"   -> SORT_BTN;
            case "Filter" -> FILTER_BTN;
            default -> throw new IllegalArgumentException("The Spares list has no '" + which + "' button");
        };
        return elementUtils.waitForPresence(button, 5);
    }

    public boolean verifyReturnedToList() {
        return poll(15, this::isOnSpareList, Boolean::booleanValue);
    }

    protected boolean isOnSpareList() {
        if (isAnyPopupOpenNow() || !findAll(EXIT_ALERT).isEmpty()) {
            return false;
        }
        return !findAll(ROWS).isEmpty() || !findAll(ADD_BTN).isEmpty() || !findAll(SEARCH_BTN).isEmpty()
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
        return settledHeaderCount("Spares", this::headerCount, ROWS, 10);
    }

    public boolean isNoResultsShown() { return elementUtils.isPresent(NO_RESULTS); }

    public List<SpareRow> renderedRows() {
        List<SpareRow> rows = new ArrayList<>();
        for (WebElement row : findAll(ROWS)) {
            try {
                SpareRow parsed = SpareRow.parse(row.getAttribute("content-desc"));
                if (parsed != null) rows.add(parsed);
            } catch (Exception rebuilt) {
                return poll(3, this::renderedRowsStrict, r -> true);
            }
        }
        return rows;
    }

    protected List<SpareRow> renderedRowsStrict() {
        List<SpareRow> rows = new ArrayList<>();
        for (WebElement row : findAll(ROWS)) {
            try {
                SpareRow parsed = SpareRow.parse(row.getAttribute("content-desc"));
                if (parsed != null) rows.add(parsed);
            } catch (Exception rebuiltAgain) {
                throw new IllegalStateException("The Spares list kept rebuilding while it was being read");
            }
        }
        return rows;
    }

    public List<SpareRow> waitForRows(Predicate<List<SpareRow>> done, int timeoutSecs) {
        return poll(timeoutSecs, this::renderedRows, done);
    }

    /**
     * The row, with the search keyboard closed first. A tap on a row while the keyboard is still up opened View and
     * lost it again: the screen came back as the list with the search focused and the keyboard up (sign-off run,
     * 2026-10-24). Every row gesture (tap, swipe, long press) finds its row through here.
     */
    protected WebElement rowElement(String name, String id, int timeoutSecs) {
        closeKeyboard();
        return poll(timeoutSecs, () -> {
            for (WebElement row : findAll(ROWS)) {
                try {
                    SpareRow parsed = SpareRow.parse(row.getAttribute("content-desc"));
                    if (parsed != null && name.equals(parsed.name()) && (id == null || id.equals(parsed.id()))) return row;
                } catch (Exception rebuilt) {
                    return null;
                }
            }
            return null;
        }, row -> row != null);
    }

    // ═══════════════════════════════════════════════════════════
    //  SEARCH + OPENING A RECORD
    // ═══════════════════════════════════════════════════════════

    public void enterSearchText(String text) { searchUtils.typeSearchText(text); }

    public boolean recordExists(String name) {
        searchUtils.ensureSearchClosed();
        searchUtils.searchRecord(name);
        boolean found = rowElement(name, null, 15) != null;
        searchUtils.ensureSearchClosed();
        return found;
    }

    public void clickRecord(String name, String id) {
        WebElement row = rowElement(name, id, 10);
        if (row == null) throw new NoSuchElementException("Spare " + name + " " + id + " not found in the list");
        actionHelper.tapElementRealistic(row);
        if (!elementUtils.waitForPresence(VIEW_POPUP, 15)) {
            throw new IllegalStateException("View Spare did not open after tapping '" + name + "'");
        }
        waitForValuesLoaded();
    }

    protected void waitForValuesLoaded() {
        if (poll(10, () -> value(Field.NAME), v -> !v.isEmpty()).isEmpty()) {
            throw new IllegalStateException("The Spare popup opened but its Name never loaded. On screen: " + labelsOnScreen());
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  POPUP — FIELDS
    // ═══════════════════════════════════════════════════════════

    public String typeInto(Field field, String value) {
        if (field == Field.UOM) {
            chooseUom(value);
            return uomValue();
        }
        keyboardUtils.clearAndType(required(field.locator, field.label + " field", 10), value);
        return value(field);
    }

    public void clear(Field field) {
        if (field == Field.UOM) throw new IllegalArgumentException("UOM is a dropdown; it cannot be cleared");
        keyboardUtils.clearField(required(field.locator, field.label + " field", 10));
        String left = value(field);
        if (!left.isEmpty()) {
            throw new IllegalStateException(field.label + " could not be cleared, it still holds: " + left);
        }
    }

    public String value(Field field) {
        if (field == Field.UOM) return uomValue();
        String text = required(field.locator, field.label + " field", 10).getText();
        return text == null ? "" : text;
    }

    public String hint(Field field) {
        if (field == Field.UOM) return uomLabel().split("\n")[0];
        return required(field.locator, field.label + " field", 10).getAttribute("hint");
    }

    public String waitForHint(Field field, Predicate<String> done, int timeoutSecs) {
        String hint = poll(timeoutSecs, () -> hint(field), done);
        if (done.test(hint)) return hint;
        closeKeyboard();
        return poll(3, () -> hint(field), done);
    }

    /** UOM is a Button that stays enabled everywhere; only its clickable flag says whether it opens the dropdown. */
    public boolean isEditable(Field field) {
        WebElement node = required(field.locator, field.label + " field", 10);
        if (field == Field.UOM) return "true".equals(node.getAttribute("clickable"));
        return node.isEnabled() && "android.widget.EditText".equals(node.getAttribute("className"));
    }

    public boolean isReadOnly(Field field) {
        WebElement node = required(field.locator, field.label + " field", 10);
        if (field == Field.UOM) return !"true".equals(node.getAttribute("clickable"));
        return !node.isEnabled() && !"android.widget.EditText".equals(node.getAttribute("className"));
    }

    public void tapField(Field field) {
        tapRealistic(field.locator, field.label + " field", 10);
    }

    public boolean isKeyboardOpenWithin(int timeoutSecs) {
        return poll(timeoutSecs, keyboardUtils::isKeyboardVisible, Boolean::booleanValue);
    }

    /** A label, banner or alert line on screen whose content-desc is exactly this text. */
    public boolean isTextShown(String text) {
        return elementUtils.waitForPresence(AppiumBy.accessibilityId(text), 5);
    }

    public String popupSpareId() {
        WebElement id = elementUtils.waitForFirst(SPARE_ID, 10);
        return id == null ? null : id.getAttribute("content-desc");
    }

    public boolean offersStatusControl() {
        return !findAll(STATUS_CONTROL).isEmpty() || !findAll(AppiumBy.accessibilityId("Status")).isEmpty();
    }

    public boolean isImageTileShown() { return elementUtils.waitForPresence(IMAGE_TILE, 5); }

    // ═══════════════════════════════════════════════════════════
    //  POPUP — UOM DROPDOWN
    // ═══════════════════════════════════════════════════════════

    /** "UOM *" until a unit is chosen, then "UOM *\nKilo grams"; a refused Submit makes it "UOM *, This field is required". */
    public String uomLabel() {
        String desc = required(UOM_DROPDOWN, "UOM dropdown", 10).getAttribute("content-desc");
        return desc == null ? "" : desc;
    }

    public String uomValue() {
        String[] lines = uomLabel().split("\n");
        return lines.length > 1 ? lines[1].trim() : "";
    }

    public void openUomDropdown() {
        closeKeyboard();
        tapRealistic(UOM_DROPDOWN, "UOM dropdown", 10);
        if (!elementUtils.waitForPresence(UOM_SEARCH, 8)) {
            throw new IllegalStateException("The UOM dropdown did not open. On screen: " + labelsOnScreen());
        }
    }

    public boolean isUomDropdownOpen() { return elementUtils.waitForPresence(UOM_SEARCH, 5); }

    public List<String> uomOptionsShown() {
        List<String> options = new ArrayList<>();
        for (WebElement o : findAll(UOM_OPTIONS)) {
            try {
                String d = o.getAttribute("content-desc");
                if (!d.startsWith("UOM") && !d.equals("Dismiss") && !d.equals("Submit") && !d.equals("Save")) options.add(d);
            } catch (Exception rebuilt) {
                return options;
            }
        }
        return options;
    }

    /**
     * Taps the unit when the open list already shows it whole. Otherwise (below the fold, or cut off like the last
     * row "Milligram" at 4 px tall) types it into the dropdown's own search, which costs a keyboard open and close.
     */
    public void chooseUom(String unit) {
        if (findAll(UOM_SEARCH).isEmpty()) openUomDropdown();
        WebElement option = poll(1, () -> fullyShownOption(unit), o -> o != null);
        if (option == null) {
            keyboardUtils.clearAndType(required(UOM_SEARCH, "the UOM dropdown's Search field", 5), unit);
            closeKeyboard();
            option = poll(8, () -> fullyShownOption(unit), o -> o != null);
        }
        if (option == null) {
            throw new NoSuchElementException("The UOM dropdown offers no '" + unit + "'. Offered: " + uomOptionsShown());
        }
        actionHelper.tapElementRealistic(option);
        if (!poll(8, () -> findAll(UOM_SEARCH).isEmpty() && unit.equals(uomValue()), Boolean::booleanValue)) {
            throw new IllegalStateException("Chose '" + unit + "' but the UOM dropdown reads '" + uomLabel().replace("\n", " / ") + "'");
        }
    }

    /** An option is a 84 px row; one under 40 px is the list's cut-off last row, not safe to tap. */
    private WebElement fullyShownOption(String unit) {
        for (WebElement o : findAll(UOM_OPTIONS)) {
            try {
                if (unit.equals(o.getAttribute("content-desc")) && o.getRect().getHeight() >= 40) return o;
            } catch (Exception rebuilt) {
                return null;
            }
        }
        return null;
    }

    /** The dropdown's barrier covers the screen; a tap on it outside the menu closes the menu and picks nothing. */
    public void dismissUomDropdown() {
        closeKeyboard();
        Rectangle menu = required(UOM_SEARCH, "the UOM dropdown", 5).getRect();
        actionHelper.tapAtRealistic(screenSize().getWidth() / 2, Math.max(statusBarHeight() + 40, menu.getY() - 120));
        if (!elementUtils.waitForAbsence(UOM_SEARCH, 6)) {
            throw new IllegalStateException("The UOM dropdown stayed open after tapping outside it");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  SUBMIT / CLOSE / BANNERS
    // ═══════════════════════════════════════════════════════════

    public void clickSubmitButton() {
        closeKeyboard();
        tapRealistic(SUBMIT_BTN, "Submit/Save button", 10);
    }

    public void clickSubmitButtonMultipleTimes() {
        closeKeyboard();
        WebElement button = elementUtils.waitForFirst(SUBMIT_BTN, 10);
        if (button == null) button = required(SUBMIT_BTN, "Submit/Save button", 2);
        doubleClickGestureElement(button);
    }

    public String formButtonCaption() {
        WebElement button = elementUtils.waitForFirst(SUBMIT_BTN, 10);
        return button == null ? null : button.getAttribute("content-desc");
    }

    public boolean isCloseButtonVisible() { return elementUtils.waitForPresence(CLOSE_BTN, 5); }

    public void clickCloseButton() {
        closeKeyboard();
        if (elementUtils.isPresent(BANNER_TITLES) && !elementUtils.waitForAbsence(BANNER_TITLES, 15)) {
            throw new IllegalStateException("A banner stayed over the popup for 15 s, so its Close X could not be reached");
        }
        for (int attempt = 1; attempt <= 2; attempt++) {
            tapCloseX("popup Close (X)");
            if (poll(4, () -> isExitAlertPresentNow() || !isAnyPopupOpenNow(), Boolean::booleanValue)) return;
        }
        throw new IllegalStateException("Two taps on the popup's Close X neither closed it nor raised the Confirmation Alert");
    }

    public boolean isBannerShown(String message) {
        return elementUtils.waitForPresence(Locators.descriptionContaining(message), 8);
    }

    // ═══════════════════════════════════════════════════════════
    //  EXIT CONFIRMATION
    // ═══════════════════════════════════════════════════════════

    public boolean isExitAlertDisplayed(int timeoutSecs)  { return elementUtils.waitForPresence(EXIT_ALERT, timeoutSecs); }
    public boolean isExitAlertPresentNow()               { return elementUtils.isPresent(EXIT_ALERT); }
    public boolean waitForExitAlertGone(int timeoutSecs) { return elementUtils.waitForAbsence(EXIT_ALERT, timeoutSecs); }

    public void confirmExit() {
        tapRealistic(EXIT_CONFIRM, "'Yes, Exit' on the Confirmation Alert", 5);
        if (!elementUtils.waitForAbsence(EXIT_ALERT, 8)) {
            throw new IllegalStateException("The Confirmation Alert stayed open after 'Yes, Exit'");
        }
    }

    public void dismissExitAlert() {
        tapRealistic(EXIT_DISMISS, "the Confirmation Alert's close button", 5);
    }

    // ═══════════════════════════════════════════════════════════
    //  POPUP PRESENCE + SUCCESS SIGNALS
    // ═══════════════════════════════════════════════════════════

    /** Every Spare popup, the Stock Update one included. */
    protected List<By> popups() {
        return List.of(ADD_POPUP, EDIT_POPUP, VIEW_POPUP, SpareStockUpdatePage.STOCK_POPUP);
    }

    /** The fields of Add, Edit and View (addSpare_*) and of Stock Update (stockUpdate_*). */
    protected static final By POPUP_FIELDS = Locators.idMatching("(addSpare|stockUpdate)_.+");

    /**
     * A title OR a field. With the keyboard up the popup scrolls its focused field into view and its title leaves
     * the tree (measured: Name, Code ... Submit listed, "Add New Spare" absent), so the title alone reads an open
     * popup as closed.
     */
    protected boolean isAnyPopupOpenNow() {
        for (By popup : popups()) if (!findAll(popup).isEmpty()) return true;
        return !findAll(POPUP_FIELDS).isEmpty();
    }

    public boolean isAnyPopupOpen() {
        return isAnyPopupOpenNow();
    }

    public boolean waitForAllPopupsClosed(int timeoutSecs) {
        return !poll(timeoutSecs, this::isAnyPopupOpenNow, open -> !open);
    }

    public boolean waitForCreateSuccess(int timeoutSecs) {
        return waitForPopupToGiveWayToList(ADD_POPUP, SUBMIT_BTN, timeoutSecs);
    }

    protected boolean waitForPopupToGiveWayToList(By popup, By button, int timeoutSecs) {
        boolean gone = poll(timeoutSecs, () -> findAll(popup).isEmpty() && findAll(button).isEmpty(),
                Boolean::booleanValue);
        if (!gone) return false;
        closeKeyboard();
        return verifyReturnedToList();
    }

    // ═══════════════════════════════════════════════════════════
    //  SORT POPUP
    // ═══════════════════════════════════════════════════════════

    public void openSortPopup() {
        tapRealistic(SORT_BTN, "Sort button on the Spares list", 10);
        if (!elementUtils.waitForPresence(SORT_APPLY, 10)) {
            throw new IllegalStateException("The Spare Sort popup did not open");
        }
    }

    public boolean isSortPopupDisplayed() { return elementUtils.waitForPresence(SORT_APPLY, 10); }

    public boolean waitForSortPopupClosed(int timeoutSecs) { return elementUtils.waitForAbsence(SORT_APPLY, timeoutSecs); }

    protected static String sortKey(String label) {
        String key = SORT_KEYS.get(label);
        if (key == null) throw new IllegalArgumentException("No Spare sort option is called '" + label + "'");
        return key;
    }

    public boolean isSortOptionOffered(String label) {
        String key = sortKey(label);
        WebElement option = elementUtils.waitForFirst(Locators.id("sortWidget_option_" + key), 5);
        return option != null && label.equals(option.getAttribute("content-desc"))
                && elementUtils.isPresent(Locators.id("sortWidget_ascBtn_" + key))
                && elementUtils.isPresent(Locators.id("sortWidget_descBtn_" + key));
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
            throw new IllegalStateException("The Spare Sort popup stayed open after Apply");
        }
    }

    public void closeSortOrFilterPopup() {
        tapCloseX("Close X of the Sort/Filter popup");
    }

    // ═══════════════════════════════════════════════════════════
    //  FILTER POPUP
    // ═══════════════════════════════════════════════════════════

    public void openFilterPopup() {
        tapRealistic(FILTER_BTN, "Filter button on the Spares list", 10);
        if (!elementUtils.waitForPresence(FILTER_APPLY, 10)) {
            throw new IllegalStateException("The Spare Filter popup did not open");
        }
    }

    public boolean isFilterPopupDisplayed() { return elementUtils.waitForPresence(FILTER_APPLY, 10); }

    public boolean waitForFilterPopupClosed(int timeoutSecs) { return elementUtils.waitForAbsence(FILTER_APPLY, timeoutSecs); }

    /** Chip ids number a value within its group ("Active" and "Kilo grams" are both filterChip_1), so match by label. */
    protected static By filterChip(String label) {
        return AppiumBy.androidUIAutomator("new UiSelector().resourceIdMatches(\"filterWidget_filterChip_[0-9]+\")"
                + ".description(\"" + label + "\")");
    }

    public boolean isFilterChipUnderGroup(String chip, String group) {
        WebElement chipEl = elementUtils.waitForFirst(filterChip(chip), 5);
        WebElement groupEl = elementUtils.waitForFirst(AppiumBy.accessibilityId(group), 5);
        if (chipEl == null || groupEl == null) return false;
        Rectangle c = chipEl.getRect();
        Rectangle g = groupEl.getRect();
        return c.getY() >= g.getY() && c.getY() + c.getHeight() <= g.getY() + g.getHeight();
    }

    public List<String> filterChipsUnderGroup(String group) {
        WebElement groupEl = required(AppiumBy.accessibilityId(group), "'" + group + "' in the Filter popup", 5);
        Rectangle g = groupEl.getRect();
        List<String> chips = new ArrayList<>();
        for (WebElement chip : findAll(Locators.idMatching("filterWidget_filterChip_[0-9]+"))) {
            Rectangle c = chip.getRect();
            if (c.getY() >= g.getY() && c.getY() + c.getHeight() <= g.getY() + g.getHeight()) {
                chips.add(chip.getAttribute("content-desc"));
            }
        }
        return chips;
    }

    public void selectFilterChip(String label) {
        tapRealistic(filterChip(label), "'" + label + "' filter chip", 5);
    }

    public void applyFilter() {
        tapRealistic(FILTER_APPLY, "Apply in the Filter popup", 5);
        if (!elementUtils.waitForAbsence(FILTER_APPLY, 10)) {
            throw new IllegalStateException("The Spare Filter popup stayed open after Apply");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  NAVIGATION
    // ═══════════════════════════════════════════════════════════

    public void goBackToAccountPreferences() {
        if (!elementUtils.waitForAbsence(BANNER_TITLES, 15)) {
            throw new IllegalStateException("A banner stayed over the back arrow for 15 s");
        }
        tapRealistic(BACK_ARROW, "the list's back arrow", 10);
        if (elementUtils.waitForPresence(ACCOUNT_PREFERENCES, 6)) return;
        if (elementUtils.isPresent(BACK_ARROW)) {
            tapRealistic(BACK_ARROW, "the list's back arrow (second tap)", 5);
            if (elementUtils.waitForPresence(ACCOUNT_PREFERENCES, 10)) return;
        }
        throw new IllegalStateException("The back arrow did not return to Account Preferences. On screen: " + labelsOnScreen());
    }

    // ═══════════════════════════════════════════════════════════
    //  COMPOSITE — SETUP
    // ═══════════════════════════════════════════════════════════

    public void createSpare(Map<Field, String> values) {
        clickAddButton();
        for (Map.Entry<Field, String> entry : values.entrySet()) {
            String landed = typeInto(entry.getKey(), entry.getValue());
            if (!entry.getValue().equals(landed)) {
                throw new IllegalStateException("Setup typed '" + entry.getValue() + "' but " + entry.getKey().label + " holds '" + landed + "'");
            }
        }
        clickSubmitButton();
        if (!waitForCreateSuccess(30)) {
            throw new IllegalStateException("Setup failed: Spare '" + values.get(Field.NAME) + "' was not created. On screen: " + labelsOnScreen());
        }
    }
}
