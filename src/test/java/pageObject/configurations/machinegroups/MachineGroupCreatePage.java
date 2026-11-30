package pageObject.configurations.machinegroups;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import pageObject.BasePage;
import utilities.DataGenerator;
import utilities.ElementUtils;
import utilities.Locators;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class MachineGroupCreatePage extends BasePage {

    public MachineGroupCreatePage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — LIST SCREEN
    // ═══════════════════════════════════════════════════════════

    protected static final By ADD_BTN     = Locators.BOTTOM_BAR_ADD;
    protected static final By SEARCH_BTN  = Locators.BOTTOM_BAR_SEARCH;
    protected static final By SORT_BTN    = Locators.BOTTOM_BAR_SORT;
    protected static final By FILTER_BTN  = Locators.BOTTOM_BAR_FILTER;
    protected static final By ROWS        = Locators.idMatching("mcGroup_row_[0-9]+");
    protected static final By ROW_EDIT    = Locators.idMatching("mcGroup_editBtn_[0-9]+");
    protected static final By ROW_DELETE  = Locators.idMatching("mcGroup_deleteBtn_[0-9]+");
    protected static final By LIST_HEADER = Locators.descriptionContaining("All Machine Groups In The Unit");
    protected static final By EDIT_TEXT   = By.className("android.widget.EditText");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — ADD / EDIT / VIEW POPUP
    // ═══════════════════════════════════════════════════════════

    protected static final By ADD_POPUP  = AppiumBy.accessibilityId("Add New Machine Group");
    protected static final By EDIT_POPUP = AppiumBy.accessibilityId("Edit Machine Group");
    protected static final By VIEW_POPUP = AppiumBy.accessibilityId("View Machine Group");

    protected static final String REMOVE_PREFIX = "addMcGroup_removeMachineBtn_";

    protected static final By CLOSE_BTN       = Locators.POPUP_TITLE_CLOSE;
    protected static final By NAME_FIELD      = Locators.id("addMcGroup_nameField");
    protected static final By ADD_MACHINE     = Locators.id("addMcGroup_addMachineBtn");
    protected static final By SUBMIT_BTN      = Locators.id("addMcGroup_submitBtn");
    protected static final By REMOVE_BUTTONS  = Locators.idMatching(REMOVE_PREFIX + "[0-9]+");
    protected static final By GROUP_ID        = Locators.descriptionMatching("#MGA[0-9]+");
    protected static final By DESC_FIELD      = Locators.idMatching("addMcGroup_desc.*");
    protected static final By STATUS_CONTROL  = Locators.idMatching("addMcGroup_status.*");

    protected static final String SECTION_LABEL =
            "//android.view.View[@content-desc='Add Machines' or @content-desc='Machines List']";
    protected static final By MACHINE_COUNT  = AppiumBy.xpath(SECTION_LABEL
            + "/following-sibling::android.view.View[string-length(@content-desc)>0"
            + " and translate(@content-desc,'0123456789','')='']");
    protected static final By MACHINE_ROWS   = AppiumBy.xpath(SECTION_LABEL
            + "/following-sibling::*//android.view.View[string-length(@content-desc)>0]");
    protected static final By MANDATORY_STAR = AppiumBy.xpath(
            "//android.view.View[@content-desc='Add Machines']/following-sibling::android.view.View[@content-desc='*']");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — SELECT MACHINES SHEET
    // ═══════════════════════════════════════════════════════════

    protected static final String TILE_PREFIX = "mcGroupBottomList_machineTile_";

    protected static final By SHEET_TITLE      = Locators.descriptionStartingWith("Select Machines");
    protected static final By SHEET_NO_RESULTS = Locators.descriptionContaining("No results found");
    protected static final By SHEET_SEARCH     = Locators.id("mcGroupBottomList_searchField");
    protected static final By SHEET_CLEAR      = Locators.id("mcGroupBottomList_clearSearchBtn");
    protected static final By SHEET_SELECT_ALL = Locators.id("mcGroupBottomList_selectAllBtn");
    protected static final By SHEET_SUBMIT     = Locators.id("mcGroupBottomList_submitBtn");
    protected static final By SHEET_TILES      = Locators.idMatching(TILE_PREFIX + "[0-9]+");
    protected static final By SHEET_CHECKBOXES = AppiumBy.xpath(
            "//*[starts-with(@resource-id,'" + TILE_PREFIX + "')]/android.widget.CheckBox");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — BANNERS, EXIT CONFIRMATION, SORT, FILTER
    // ═══════════════════════════════════════════════════════════

    protected static final By BANNER_TITLES = Locators.descriptionMatching("(?s)(Success|Invalid|Alert).*");

    protected static final By EXIT_ALERT       = Locators.EXIT_ALERT;
    protected static final By EXIT_ALERT_TEXT  = AppiumBy.accessibilityId("Are you sure you want to exit? Any unsaved changes will be lost.");
    protected static final By EXIT_CONFIRM     = Locators.EXIT_CONFIRM;
    protected static final By EXIT_DISMISS     = Locators.EXIT_ALERT_CLOSE;

    protected static final By SORT_APPLY       = Locators.id("mcGroupSort_applyBtn");
    protected static final By FILTER_APPLY     = Locators.FILTER_APPLY;

    protected static final Map<String, String> SORT_KEYS = Map.of(
            "Id", "mc_group_gid",
            "Name", "mc_group_name",
            "Status", "status");

    protected static final By BACK_ARROW          = Locators.BACK_BUTTON;
    protected static final By ACCOUNT_PREFERENCES = Locators.ACCOUNT_PREFERENCES_HEADER;

    // ═══════════════════════════════════════════════════════════
    //  THE ROW, TILE AND CREATED-GROUP MODELS
    // ═══════════════════════════════════════════════════════════

    public record GroupRow(String id, String name, String status, int machines) {

        static GroupRow parse(String desc) {
            if (desc == null) return null;
            String[] lines = desc.split("\n");
            int n = lines.length;
            if (n < 4 || !lines[n - 1].trim().equals("Machine Count")) return null;
            int machines;
            try {
                machines = Integer.parseInt(lines[n - 2].trim());
            } catch (NumberFormatException notANumber) {
                machines = -1;
            }
            StringBuilder name = new StringBuilder();
            for (int i = 1; i < n - 3; i++) {
                if (name.length() > 0) name.append('\n');
                name.append(lines[i]);
            }
            return new GroupRow(lines[0].trim(), name.toString().trim(), lines[n - 3].trim(), machines);
        }

        public int idNumber() {
            return Integer.parseInt(id.replaceAll("[^0-9]", ""));
        }

        public boolean hasIdStatusAndCount() {
            return id.matches("#MGA[0-9]+") && (status.equals("Active") || status.equals("Inactive")) && machines >= 0;
        }
    }

    public record Tile(String machineId, String name) {}

    public record CreatedGroup(String name, List<Tile> machines) {}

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
        return elementUtils.waitForValue("Machine Groups poll", timeoutSecs, ElementUtils.POLL_STD, read, done);
    }

    protected static String idSuffix(WebElement element, String prefix) {
        String id = element.getAttribute("resource-id");
        return id != null && id.startsWith(prefix) ? id.substring(prefix.length()) : null;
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

    // ═══════════════════════════════════════════════════════════
    //  PAINT-CORRECTED TAPS
    // ═══════════════════════════════════════════════════════════

    protected int paintOffset() {
        WebElement submit = elementUtils.firstOrNull(SUBMIT_BTN);
        if (submit == null) return 0;
        Point painted = findPaintedActionBar();
        if (painted == null) return 0;
        Rectangle box = submit.getRect();
        return painted.getY() - (box.getY() + box.getHeight() / 2);
    }

    protected void tapBody(WebElement node) {
        int offset = paintOffset();
        Rectangle box = node.getRect();
        actionHelper.tapAtRealistic(box.getX() + box.getWidth() / 2, box.getY() + box.getHeight() / 2 - offset);
    }

    // ═══════════════════════════════════════════════════════════
    //  LIST SCREEN
    // ═══════════════════════════════════════════════════════════

    public void clickAddButton() {
        if (!tapUntilOpens(ADD_BTN, ADD_POPUP, "Add button on the Machine Groups list")) {
            throw new IllegalStateException("Add New Machine Group popup did not open. On screen: " + labelsOnScreen());
        }
    }

    public boolean isListScreenDisplayed()  { return elementUtils.waitForPresence(ADD_BTN, 15); }
    public boolean isAddButtonVisible()     { return elementUtils.waitForPresence(ADD_BTN, 5); }
    public boolean isSearchButtonVisible()  { return elementUtils.waitForPresence(SEARCH_BTN, 5); }
    public boolean isSortButtonVisible()    { return elementUtils.waitForPresence(SORT_BTN, 5); }
    public boolean isFilterButtonVisible()  { return elementUtils.waitForPresence(FILTER_BTN, 5); }

    public boolean verifyReturnedToList() {
        return poll(15, this::isOnGroupList, Boolean::booleanValue);
    }

    protected boolean isOnGroupList() {
        if (!findAll(ADD_POPUP).isEmpty() || !findAll(EDIT_POPUP).isEmpty()
                || !findAll(VIEW_POPUP).isEmpty() || !findAll(EXIT_ALERT).isEmpty()
                || !findAll(SHEET_TITLE).isEmpty()) {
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
        return settledHeaderCount("Machine Groups", this::headerCount, ROWS, 10);
    }

    public List<GroupRow> renderedRows() {
        List<GroupRow> rows = new ArrayList<>();
        for (WebElement row : findAll(ROWS)) {
            try {
                GroupRow parsed = GroupRow.parse(row.getAttribute("content-desc"));
                if (parsed != null) rows.add(parsed);
            } catch (Exception rebuilt) {
                return poll(3, this::renderedRowsStrict, r -> true);
            }
        }
        return rows;
    }

    protected List<GroupRow> renderedRowsStrict() {
        List<GroupRow> rows = new ArrayList<>();
        for (WebElement row : findAll(ROWS)) {
            try {
                GroupRow parsed = GroupRow.parse(row.getAttribute("content-desc"));
                if (parsed != null) rows.add(parsed);
            } catch (Exception rebuiltAgain) {
                throw new IllegalStateException("The Machine Groups list kept rebuilding while it was being read");
            }
        }
        return rows;
    }

    public List<GroupRow> waitForRows(Predicate<List<GroupRow>> done, int timeoutSecs) {
        return poll(timeoutSecs, this::renderedRows, done);
    }

    protected WebElement rowElementByName(String name, int timeoutSecs) {
        return poll(timeoutSecs, () -> {
            for (WebElement row : findAll(ROWS)) {
                try {
                    GroupRow parsed = GroupRow.parse(row.getAttribute("content-desc"));
                    if (parsed != null && name.equals(parsed.name())) return row;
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
        boolean found = rowElementByName(name, 15) != null;
        searchUtils.ensureSearchClosed();
        return found;
    }

    public void clickRecordByName(String name) {
        WebElement row = rowElementByName(name, 10);
        if (row == null) throw new NoSuchElementException("Machine Group not found in list: " + name);
        actionHelper.tapElementRealistic(row);
        if (!elementUtils.waitForPresence(VIEW_POPUP, 15)) {
            throw new IllegalStateException("View Machine Group did not open after tapping '" + name + "'");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  POPUP — NAME FIELD
    // ═══════════════════════════════════════════════════════════

    public String typeName(String value) {
        keyboardUtils.clearAndType(required(NAME_FIELD, "Machine Group Name field", 10), value);
        return nameValue();
    }

    public String nameValue() {
        String text = required(NAME_FIELD, "Machine Group Name field", 10).getText();
        return text == null ? "" : text;
    }

    public String nameHint() {
        return required(NAME_FIELD, "Machine Group Name field", 10).getAttribute("hint");
    }

    public String waitForNameHint(Predicate<String> done, int timeoutSecs) {
        String hint = poll(timeoutSecs, this::nameHint, done);
        if (done.test(hint)) return hint;
        closeKeyboard();
        return poll(3, this::nameHint, done);
    }

    public String popupGroupId() {
        WebElement id = elementUtils.waitForFirst(GROUP_ID, 10);
        return id == null ? null : id.getAttribute("content-desc");
    }

    public boolean offersDescriptionOrStatus() {
        return !findAll(DESC_FIELD).isEmpty() || !findAll(STATUS_CONTROL).isEmpty()
                || !findAll(AppiumBy.accessibilityId("Description")).isEmpty()
                || !findAll(AppiumBy.accessibilityId("Status")).isEmpty();
    }

    // ═══════════════════════════════════════════════════════════
    //  POPUP — MACHINES SECTION
    // ═══════════════════════════════════════════════════════════

    public boolean isAddMachinesMarkedMandatory() {
        return elementUtils.waitForPresence(MANDATORY_STAR, 5);
    }

    public int machineCountLabel() {
        WebElement count = elementUtils.firstOrNull(MACHINE_COUNT);
        if (count == null) return -1;
        try {
            return Integer.parseInt(count.getAttribute("content-desc").trim());
        } catch (Exception unreadable) {
            return -1;
        }
    }

    public int waitForMachineCountLabel(int expected, int timeoutSecs) {
        return poll(timeoutSecs, this::machineCountLabel, n -> n == expected);
    }

    public int waitForMachineCountLabelShown(int timeoutSecs) {
        return poll(timeoutSecs, this::machineCountLabel, n -> n >= 0);
    }

    public List<String> checklistMachineIds() {
        List<String> ids = new ArrayList<>();
        for (WebElement button : findAll(REMOVE_BUTTONS)) {
            try {
                String id = idSuffix(button, REMOVE_PREFIX);
                if (id != null) ids.add(id);
            } catch (Exception rebuilt) {
                return new ArrayList<>();
            }
        }
        return ids;
    }

    public List<String> popupMachineNames() {
        List<String> names = new ArrayList<>();
        for (WebElement row : findAll(MACHINE_ROWS)) {
            try {
                names.add(row.getAttribute("content-desc"));
            } catch (Exception rebuilt) {
                return poll(3, this::popupMachineNamesStrict, n -> true);
            }
        }
        return names;
    }

    protected List<String> popupMachineNamesStrict() {
        List<String> names = new ArrayList<>();
        for (WebElement row : findAll(MACHINE_ROWS)) names.add(row.getAttribute("content-desc"));
        return names;
    }

    public List<String> waitForPopupMachineNames(Predicate<List<String>> done, int timeoutSecs) {
        return poll(timeoutSecs, this::popupMachineNames, done);
    }

    public boolean everyListedMachineHasARemoveButton() {
        List<String> ids = checklistMachineIds();
        return !ids.isEmpty() && ids.size() == popupMachineNames().size();
    }

    public void clickAddMachines() {
        closeKeyboard();
        for (int attempt = 1; attempt <= 2; attempt++) {
            List<String> before = checklistMachineIds();
            WebElement plus = elementUtils.waitForFirst(ADD_MACHINE, 10);
            if (plus == null) plus = required(ADD_MACHINE, "'+' Add Machines button", 2);
            tapBody(plus);
            if (elementUtils.waitForPresence(SHEET_SUBMIT, 8)) return;
            List<String> after = checklistMachineIds();
            if (!after.equals(before)) {
                throw new IllegalStateException("Tapping '+' changed the machine list from " + before + " to " + after
                        + " instead of opening Select Machines — the tap landed on a remove icon");
            }
        }
        throw new IllegalStateException("Select Machines did not open after two taps on '+'. On screen: " + labelsOnScreen());
    }

    public void doubleTapAddMachines() {
        closeKeyboard();
        WebElement plus = elementUtils.waitForFirst(ADD_MACHINE, 10);
        if (plus == null) plus = required(ADD_MACHINE, "'+' Add Machines button", 2);
        int offset = paintOffset();
        Rectangle box = plus.getRect();
        driver.executeScript("mobile: doubleClickGesture", Map.of(
                "x", box.getX() + box.getWidth() / 2, "y", box.getY() + box.getHeight() / 2 - offset));
    }

    public void removeMachine(String machineId) {
        closeKeyboard();
        By button = Locators.id(REMOVE_PREFIX + machineId);
        for (int attempt = 1; attempt <= 2; attempt++) {
            List<String> before = checklistMachineIds();
            if (!before.contains(machineId)) {
                throw new IllegalStateException("Machine " + machineId + " is not in the list to remove: " + before);
            }
            tapBody(required(button, "remove icon of machine " + machineId, 5));
            List<String> expected = new ArrayList<>(before);
            expected.remove(machineId);
            List<String> after = poll(5, this::checklistMachineIds, l -> !l.equals(before));
            if (after.equals(expected)) return;
            if (!after.equals(before)) {
                throw new IllegalStateException("Removing machine " + machineId + " changed the list from " + before
                        + " to " + after + " — a different machine went");
            }
        }
        throw new IllegalStateException("Machine " + machineId + " is still listed after two taps on its remove icon");
    }

    // ═══════════════════════════════════════════════════════════
    //  SELECT MACHINES SHEET
    // ═══════════════════════════════════════════════════════════

    public boolean isSheetDisplayed() {
        return elementUtils.waitForPresence(SHEET_SUBMIT, 10) && elementUtils.isPresent(SHEET_TITLE);
    }

    public boolean waitForSheetClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(SHEET_SUBMIT, timeoutSecs);
    }

    public int sheetCount() { return findAll(SHEET_SEARCH).size(); }

    public String sheetSearchHint() {
        return required(SHEET_SEARCH, "the Select Machines search field", 5).getAttribute("hint");
    }

    public boolean isSelectAllPresent() { return elementUtils.waitForPresence(SHEET_SELECT_ALL, 5); }

    public List<Tile> sheetTiles() {
        List<Tile> tiles = new ArrayList<>();
        for (WebElement tile : findAll(SHEET_TILES)) {
            try {
                tiles.add(new Tile(idSuffix(tile, TILE_PREFIX), tileName(tile.getAttribute("content-desc"))));
            } catch (Exception rebuilt) {
                return poll(3, this::sheetTilesStrict, t -> true);
            }
        }
        return tiles;
    }

    protected List<Tile> sheetTilesStrict() {
        List<Tile> tiles = new ArrayList<>();
        for (WebElement tile : findAll(SHEET_TILES)) {
            tiles.add(new Tile(idSuffix(tile, TILE_PREFIX), tileName(tile.getAttribute("content-desc"))));
        }
        return tiles;
    }

    /** Build 1.0.25: a Select Machines tile reads "#MCA0052" over the name, while the popup lists the name only. */
    protected static String tileName(String desc) {
        return nameBelowCode(desc);
    }

    public List<Tile> waitForSheetTiles(Predicate<List<Tile>> done, int timeoutSecs) {
        return poll(timeoutSecs, this::sheetTiles, done);
    }

    protected static By tileCheckBox(String machineId) {
        return AppiumBy.xpath("//*[@resource-id='" + TILE_PREFIX + machineId + "']/android.widget.CheckBox");
    }

    public boolean isTileTicked(String machineId) {
        WebElement box = elementUtils.waitForFirst(tileCheckBox(machineId), 5);
        if (box == null) {
            List<String> present = new ArrayList<>();
            for (WebElement other : findAll(SHEET_CHECKBOXES)) {
                try { present.add(other.getAttribute("resource-id")); } catch (Exception rebuilt) { present.add("<stale>"); }
            }
            throw new NoSuchElementException("Machine " + machineId + " has no check box in the sheet. Check boxes present: "
                    + present + ", tiles: " + sheetTiles());
        }
        return Boolean.parseBoolean(box.getAttribute("checked"));
    }

    public int tickedTileCount() {
        int ticked = 0;
        for (WebElement box : findAll(SHEET_CHECKBOXES)) {
            try {
                if (Boolean.parseBoolean(box.getAttribute("checked"))) ticked++;
            } catch (Exception rebuilt) {
                return -1;
            }
        }
        return ticked;
    }

    public int tileCheckBoxCount() { return findAll(SHEET_CHECKBOXES).size(); }

    public int waitForTickedTileCount(Predicate<Integer> done, int timeoutSecs) {
        return poll(timeoutSecs, this::tickedTileCount, done);
    }

    public void setTileTicked(String machineId, boolean ticked) {
        By tile = Locators.id(TILE_PREFIX + machineId);
        for (int attempt = 1; attempt <= 2; attempt++) {
            if (isTileTicked(machineId) == ticked) return;
            tapRealistic(tile, "machine tile " + machineId, 5);
            if (poll(4, () -> isTileTicked(machineId), v -> v == ticked) == ticked) return;
        }
        throw new IllegalStateException("Machine tile " + machineId + " did not become " + (ticked ? "ticked" : "unticked")
                + " after two taps");
    }

    protected List<Tile> tickFirstTiles(int count) {
        List<Tile> tiles = waitForSheetTiles(t -> t.size() >= count, 10);
        if (tiles.size() < count) {
            throw new IllegalStateException("Select Machines offers " + tiles.size() + " machines, " + count + " are needed");
        }
        List<Tile> picked = new ArrayList<>(tiles.subList(0, count));
        for (Tile tile : picked) setTileTicked(tile.machineId(), true);
        return picked;
    }

    public boolean isSheetSubmitEnabled() {
        return required(SHEET_SUBMIT, "Submit in Select Machines", 5).isEnabled();
    }

    public void searchSheet(String text) {
        WebElement field = required(SHEET_SEARCH, "the Select Machines search field", 8);
        keyboardUtils.clearAndType(field, text);
        String landed = required(SHEET_SEARCH, "the Select Machines search field", 5).getText();
        if (!text.equals(landed)) {
            throw new IllegalStateException("Typed '" + text + "' into the sheet search but it holds '" + landed + "'");
        }
        closeKeyboard();
    }

    public String sheetSearchText() {
        String text = required(SHEET_SEARCH, "the Select Machines search field", 5).getText();
        return text == null ? "" : text;
    }

    public boolean sheetShowsNoResults(int timeoutSecs) {
        return elementUtils.waitForPresence(SHEET_NO_RESULTS, timeoutSecs);
    }

    public void clearSheetSearchWithButton() {
        tapRealistic(SHEET_CLEAR, "the clear button of the Select Machines search", 5);
        if (!poll(5, this::sheetSearchText, String::isEmpty).isEmpty()) {
            throw new IllegalStateException("The sheet search still holds '" + sheetSearchText() + "' after its clear button");
        }
        closeKeyboard();
    }

    public void clickSelectAll() {
        tapRealistic(SHEET_SELECT_ALL, "Select All in Select Machines", 5);
    }

    public void submitSheet() {
        for (int attempt = 1; attempt <= 2; attempt++) {
            tapRealistic(SHEET_SUBMIT, "Submit in Select Machines", 5);
            if (waitForSheetClosed(8)) return;
        }
        throw new IllegalStateException("Select Machines stayed open after two taps on its Submit");
    }

    public void dismissSheet() {
        WebElement title = required(SHEET_TITLE, "the Select Machines title", 5);
        int y = Math.max(statusBarHeight() + 40, title.getRect().getY() - 80);
        actionHelper.tapAtRealistic(driver.manage().window().getSize().getWidth() / 2, y);
        if (!waitForSheetClosed(8)) {
            throw new IllegalStateException("Select Machines stayed open after tapping above it");
        }
    }

    public boolean isTileOffered(String machineId) {
        return !findAll(Locators.id(TILE_PREFIX + machineId)).isEmpty();
    }

    // ═══════════════════════════════════════════════════════════
    //  SUBMIT / CLOSE / BANNERS
    // ═══════════════════════════════════════════════════════════

    public void clickSubmitButton() {
        closeKeyboard();
        Point painted = findPaintedActionBar();
        if (painted != null) {
            actionHelper.tapAtRealistic(painted.getX(), painted.getY());
        } else {
            tapRealistic(SUBMIT_BTN, "Submit/Save button", 10);
        }
    }

    public void clickSubmitButtonMultipleTimes() {
        closeKeyboard();
        Point painted = findPaintedActionBar();
        if (painted == null) {
            WebElement submit = required(SUBMIT_BTN, "Submit/Save button", 10);
            Rectangle box = submit.getRect();
            painted = new Point(box.getX() + box.getWidth() / 2, box.getY() + box.getHeight() / 2);
        }
        driver.executeScript("mobile: doubleClickGesture", Map.of("x", painted.getX(), "y", painted.getY()));
    }

    public String formButtonCaption() {
        WebElement button = elementUtils.waitForFirst(SUBMIT_BTN, 10);
        return button == null ? null : button.getAttribute("content-desc");
    }

    public boolean isCloseButtonVisible() { return elementUtils.waitForPresence(CLOSE_BTN, 5); }

    public void clickCloseButton() {
        closeKeyboard();
        for (By banner : List.of(Locators.descriptionStartingWith("Success"), Locators.descriptionStartingWith("Invalid"))) {
            if (elementUtils.isPresent(banner) && !elementUtils.waitForAbsence(banner, 15)) {
                throw new IllegalStateException("A banner stayed over the popup for 15 s, so its Close X could not be reached");
            }
        }
        boolean measurable = elementUtils.isPresent(SUBMIT_BTN);
        int[] lifts = measurable ? new int[]{0, 0} : new int[]{0, 40, 80};
        for (int lift : lifts) {
            WebElement close = elementUtils.waitForFirst(CLOSE_BTN, 10);
            if (close == null) close = required(CLOSE_BTN, "popup Close (X)", 2);
            if (measurable) {
                tapBody(close);
            } else {
                Rectangle box = close.getRect();
                actionHelper.tapAtRealistic(box.getX() + box.getWidth() / 2, box.getY() + box.getHeight() / 2 - lift);
            }
            if (poll(3, () -> isExitAlertPresentNow() || !isAnyPopupOpen(), Boolean::booleanValue)) return;
        }
        throw new IllegalStateException("Taps on the popup's Close X neither closed it nor raised the Confirmation Alert");
    }

    public boolean isBannerShown(String message) {
        return elementUtils.waitForPresence(Locators.descriptionContaining(message), 8);
    }

    public void dismissBanner(String message) {
        if (!elementUtils.isPresent(Locators.descriptionContaining(message))) {
            throw new IllegalStateException("The banner '" + message + "' is not on screen to dismiss");
        }
        dismissToastMessage(message);
    }

    public boolean waitForBannerGone(String message, int timeoutSecs) {
        return elementUtils.waitForAbsence(Locators.descriptionContaining(message), timeoutSecs);
    }

    protected boolean waitForAllBannersGone(int timeoutSecs) {
        return elementUtils.waitForAbsence(BANNER_TITLES, timeoutSecs);
    }

    // ═══════════════════════════════════════════════════════════
    //  EXIT CONFIRMATION
    // ═══════════════════════════════════════════════════════════

    public boolean isExitAlertDisplayed(int timeoutSecs)  { return elementUtils.waitForPresence(EXIT_ALERT, timeoutSecs); }
    public boolean isExitAlertMessageShown()             { return elementUtils.isPresent(EXIT_ALERT_TEXT); }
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

    public boolean isEditPopupOpenNow() { return elementUtils.isPresent(EDIT_POPUP); }

    public boolean isAnyPopupOpen() {
        return elementUtils.isPresent(ADD_POPUP) || elementUtils.isPresent(EDIT_POPUP) || elementUtils.isPresent(VIEW_POPUP);
    }

    public boolean waitForAllPopupsClosed(int timeoutSecs) {
        return !poll(timeoutSecs, this::isAnyPopupOpen, open -> !open);
    }

    public boolean waitForCreateSuccess(int timeoutSecs) {
        return waitForPopupToGiveWayToList(ADD_POPUP, timeoutSecs);
    }

    protected boolean waitForPopupToGiveWayToList(By popup, int timeoutSecs) {
        boolean gone = poll(timeoutSecs, () -> findAll(popup).isEmpty() && findAll(SUBMIT_BTN).isEmpty(),
                Boolean::booleanValue);
        if (!gone) return false;
        closeKeyboard();
        return verifyReturnedToList();
    }

    // ═══════════════════════════════════════════════════════════
    //  SORT POPUP
    // ═══════════════════════════════════════════════════════════

    public void openSortPopup() {
        tapRealistic(SORT_BTN, "Sort button on the Machine Groups list", 10);
        if (!elementUtils.waitForPresence(SORT_APPLY, 10)) {
            throw new IllegalStateException("The Machine Group Sort popup did not open");
        }
    }

    public boolean isSortPopupDisplayed() { return elementUtils.waitForPresence(SORT_APPLY, 10); }

    public boolean waitForSortPopupClosed(int timeoutSecs) { return elementUtils.waitForAbsence(SORT_APPLY, timeoutSecs); }

    protected static String sortKey(String label) {
        String key = SORT_KEYS.get(label);
        if (key == null) throw new IllegalArgumentException("No Machine Group sort option is called '" + label + "'");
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
            throw new IllegalStateException("The Machine Group Sort popup stayed open after Apply");
        }
    }

    public void closeSortOrFilterPopup() {
        tapRealistic(CLOSE_BTN, "Close X of the Sort/Filter popup", 5);
    }

    // ═══════════════════════════════════════════════════════════
    //  FILTER POPUP
    // ═══════════════════════════════════════════════════════════

    public void openFilterPopup() {
        tapRealistic(FILTER_BTN, "Filter button on the Machine Groups list", 10);
        if (!elementUtils.waitForPresence(FILTER_APPLY, 10)) {
            throw new IllegalStateException("The Machine Group Filter popup did not open");
        }
    }

    public boolean isFilterPopupDisplayed() { return elementUtils.waitForPresence(FILTER_APPLY, 10); }

    public boolean waitForFilterPopupClosed(int timeoutSecs) { return elementUtils.waitForAbsence(FILTER_APPLY, timeoutSecs); }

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

    public int filterChipCount() {
        return findAll(Locators.idMatching("filterWidget_filterChip_[0-9]+")).size();
    }

    public void selectFilterChip(String label) {
        tapRealistic(filterChip(label), "'" + label + "' filter chip", 5);
    }

    public void applyFilter() {
        tapRealistic(FILTER_APPLY, "Apply in the Filter popup", 5);
        if (!elementUtils.waitForAbsence(FILTER_APPLY, 10)) {
            throw new IllegalStateException("The Machine Group Filter popup stayed open after Apply");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  NAVIGATION
    // ═══════════════════════════════════════════════════════════

    public void goBackToAccountPreferences() {
        if (!waitForAllBannersGone(15)) {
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

    public CreatedGroup createGroup(int machines) {
        return createGroup(DataGenerator.randomMachineGroupName(), machines);
    }

    public CreatedGroup createGroup(String name, int machines) {
        clickAddButton();
        String landed = typeName(name);
        if (!name.equals(landed)) {
            throw new IllegalStateException("Setup typed '" + name + "' but Machine Group Name holds '" + landed + "'");
        }
        clickAddMachines();
        List<Tile> picked = tickFirstTiles(machines);
        submitSheet();
        if (waitForMachineCountLabel(machines, 8) != machines) {
            throw new IllegalStateException("Setup picked " + machines + " machines but the popup counts " + machineCountLabel());
        }
        clickSubmitButton();
        if (!waitForCreateSuccess(45)) {
            throw new IllegalStateException("Setup failed: Machine Group '" + name + "' was not created. On screen: " + labelsOnScreen());
        }
        return new CreatedGroup(name, picked);
    }
}
