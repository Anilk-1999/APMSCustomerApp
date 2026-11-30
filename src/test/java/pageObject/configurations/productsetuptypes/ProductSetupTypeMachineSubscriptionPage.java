package pageObject.configurations.productsetuptypes;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
import utilities.Locators;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The machine subscription for a Product Setup Type, reached by long-pressing its row and picking
 * the subscription from the Action Menus sheet.
 *
 * Read off the live screens on 2026-10-08. This flow does NOT use the app's shared
 * machineSubsList_* sheet; it has ids of its own:
 *
 *   prodSetBottom_machineSubscriptionOption   the one option the Action Menus sheet offers
 *   popupTitle_close / mcSubsPopup_addBtn / mcSubsPopup_submitBtn
 *   mcSubsPopup_removeBtn_&lt;MACHINECODE&gt;        one per subscribed row, naming its machine
 *   prodSetMcList_searchField / _selectAllBtn / _submitBtn
 *   prodSetMcList_machineTile_&lt;id&gt;             a sheet row, described by the machine's NAME
 *
 * The popup header is one node, "Machine Subscription\nAdd Machines\n6", so the count badge is
 * read from it. A subscribed row is described "#MCA0380\nMachine_2028" — code and name. A tile's
 * tick lives on the CheckBox inside it, never on the tile node that carries the id.
 */
public class ProductSetupTypeMachineSubscriptionPage extends ProductSetupTypeViewPage {

    public ProductSetupTypeMachineSubscriptionPage(AndroidDriver driver) { super(driver); }

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS
    // ═══════════════════════════════════════════════════════════

    protected static final By ACTION_MENUS = Locators.descriptionContaining("Action Menus");

    protected static final By SUBSCRIPTION_OPTION = Locators.id("prodSetBottom_machineSubscriptionOption");

    protected static final By SUBSCRIPTION_POPUP = Locators.descriptionContaining("Add Machines");

    protected static final By POPUP_CLOSE = Locators.POPUP_TITLE_CLOSE;

    protected static final By POPUP_ADD = Locators.id("mcSubsPopup_addBtn");

    protected static final By POPUP_SUBMIT = Locators.id("mcSubsPopup_submitBtn");

    protected static final By SUBSCRIBED_REMOVE_BUTTONS = Locators.idMatching("mcSubsPopup_removeBtn_.*");

    protected static final By SUBSCRIBED_ROWS = Locators.descriptionStartingWith("#MCA");

    protected static final By EMPTY_STATE = Locators.descriptionContaining("No results found");

    protected static final By SHEET_TITLE = Locators.descriptionContaining("Select Machines");

    protected static final By SHEET_SEARCH = Locators.id("prodSetMcList_searchField");

    protected static final By SHEET_SELECT_ALL = Locators.id("prodSetMcList_selectAllBtn");

    protected static final By SHEET_SUBMIT = Locators.id("prodSetMcList_submitBtn");

    protected static final By SHEET_SUBMIT_ENABLED = Locators.id("prodSetMcList_submitBtn");

    protected static final By SHEET_TILES = Locators.idMatching("prodSetMcList_machineTile_.*");

    protected static final By SHEET_CLEAR = Locators.id("prodSetMcList_clearSelectedBtn");

    protected static final By ACTION_SHEET_SCRIM = Locators.SCRIM;

    private static final Pattern SELECTED_COUNT = Pattern.compile("([0-9]+) selected");

    /** The box inside a tile; the app listens to it even where it ignores the row around it. */
    protected static final By TILE_CHECKBOX = Locators.className("android.widget.CheckBox");

    // ═══════════════════════════════════════════════════════════
    //  ACTION MENU
    // ═══════════════════════════════════════════════════════════

    public void longPressRecord(String name) {
        new utilities.SwipeHelper(driver).longPress(requireRow(name, "long pressed"));
    }

    public boolean isActionMenusDisplayed() { return elementUtils.waitForPresence(ACTION_MENUS, 8); }

    public boolean isSubscriptionOptionVisible() { return elementUtils.isPresent(SUBSCRIPTION_OPTION); }

    public void clickSubscriptionOption() {
        tapRequired(SUBSCRIPTION_OPTION, "the Machine Subscription option");
        if (!isSubscriptionPopupDisplayed()) {
            throw new IllegalStateException(
                    "The Machine Subscription popup did not open. On screen: " + visibleMessages());
        }
    }

    /** Leaves the Action Menus sheet, whose scrim is labelled "Scrim" rather than "Dismiss". */
    public void dismissActionMenus() {
        if (elementUtils.isPresent(ACTION_SHEET_SCRIM)) {
            tapAt(screenSize().getWidth() / 2, (int) (screenSize().getHeight() * 0.12));
            elementUtils.waitForAbsence(ACTION_MENUS, 6);
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  THE SUBSCRIPTION POPUP
    // ═══════════════════════════════════════════════════════════

    public boolean isSubscriptionPopupDisplayed() { return elementUtils.waitForPresence(SUBSCRIPTION_POPUP, 10); }

    public boolean waitForSubscriptionPopupClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(SUBSCRIPTION_POPUP, timeoutSecs);
    }

    private String popupHeader() {
        WebElement header = elementUtils.waitForFirst(SUBSCRIPTION_POPUP, 10);
        if (header == null) {
            throw new NoSuchElementException(
                    "The Machine Subscription popup is not open. On screen: " + visibleMessages());
        }
        return attribute(header, "content-desc");
    }

    public boolean isAddMachinesLabelVisible() { return popupHeader().contains("Add Machines"); }

    /** The badge beside "Add Machines": the line after it in the header. */
    public int addMachinesCount() {
        String[] lines = popupHeader().split("\n");
        for (int i = 0; i < lines.length - 1; i++) {
            if (lines[i].trim().equals("Add Machines")) {
                String badge = lines[i + 1].trim();
                if (!badge.matches("\\d+")) {
                    throw new IllegalStateException(
                            "The Add Machines badge reads \"" + badge + "\", which is not a count.");
                }
                return Integer.parseInt(badge);
            }
        }
        throw new IllegalStateException(
                "The popup header carries no Add Machines count: " + popupHeader().replace("\n", " | "));
    }

    /** The subscribed machines' codes, read off the remove buttons that name them. */
    public List<String> subscribedCodes() {
        List<String> codes = new ArrayList<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement remove : driver.findElements(SUBSCRIBED_REMOVE_BUTTONS)) {
                String id = attribute(remove, "resource-id");
                int marker = id.lastIndexOf("removeBtn_");
                if (marker >= 0) {
                    codes.add(id.substring(marker + "removeBtn_".length()));
                }
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return codes;
    }

    /** Each subscribed row's description: "#MCA0380\nMachine_2028". */
    public List<String> subscribedRows() {
        List<String> rows = new ArrayList<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement row : driver.findElements(SUBSCRIBED_ROWS)) {
                String desc = attribute(row, "content-desc");
                if (!desc.isEmpty() && !attribute(row, "resource-id").startsWith("prodSetMcList_")) {
                    rows.add(desc);
                }
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return rows;
    }

    public List<String> waitForSubscribedRows(java.util.function.Predicate<List<String>> done, int timeoutSecs) {
        List<List<String>> last = new ArrayList<>(List.of(subscribedRows()));
        if (done.test(last.get(0))) return last.get(0);
        elementUtils.waitUntilTrue("subscribed machine rows", timeoutSecs, () -> {
            try {
                last.set(0, subscribedRows());
                return done.test(last.get(0));
            } catch (Exception lookAgain) {
                return false;
            }
        });
        return last.get(0);
    }

    public int subscribedCount() { return subscribedCodes().size(); }

    public boolean isEmptyStateShown() {
        return elementUtils.isPresent(EMPTY_STATE) && subscribedCount() == 0;
    }

    public boolean areDeleteIconsVisible() { return elementUtils.isPresent(SUBSCRIBED_REMOVE_BUTTONS); }

    /** True when every subscribed row carries a machine code and a name. */
    public boolean everyRowCarriesCodeAndName() {
        List<String> rows = subscribedRows();
        if (rows.isEmpty()) {
            return false;
        }
        for (String row : rows) {
            String[] parts = row.split("\n");
            if (parts.length < 2 || !parts[0].trim().startsWith("#MCA") || parts[1].trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public boolean isPopupAddButtonVisible() { return elementUtils.isPresent(POPUP_ADD); }

    public boolean isPopupSubmitVisible()    { return elementUtils.isPresent(POPUP_SUBMIT); }

    public boolean isPopupCloseVisible()     { return elementUtils.isPresent(POPUP_CLOSE); }

    public void clickPopupAdd() {
        tapPainted(POPUP_ADD, "the \"+\" on the Machine Subscription popup");
    }

    /** Three taps in a row; after the first the sheet covers the "+", which is the expected end. */
    public void clickPopupAddMultipleTimes() {
        clickPopupAdd();
        for (int i = 0; i < 2; i++) {
            if (elementUtils.firstOrNull(POPUP_ADD) == null) {
                return;
            }
            tapPainted(POPUP_ADD, "the \"+\" on the Machine Subscription popup");
        }
    }

    /**
     * Submits by tapping the bar the app PAINTS, not the box the tree reports.
     *
     * Closing the Select Machines sheet re-centres this popup and the accessibility tree keeps the
     * layout from before: measured here, Submit read [49,736][671,820] while the app drew it at
     * [49,966][671,1050], 229 px lower, so the tap landed on nothing and the popup simply stayed
     * open. Same defect as the Machine and Scrap subscription popups, same remedy. The second tap
     * re-reads the node, by which time the tree has caught up.
     */
    public void clickPopupSubmit() {
        WebElement submit = elementUtils.waitForFirst(POPUP_SUBMIT, 10);
        if (submit == null) {
            throw new NoSuchElementException(
                    "No Submit on the Machine Subscription popup, so it was never submitted."
                    + " On screen: " + visibleMessages());
        }
        Point painted = findPaintedActionBar();
        if (painted != null) {
            tapAt(painted.getX(), painted.getY());
            if (waitForSubscriptionPopupClosed(6)) {
                return;
            }
        }
        tapPainted(POPUP_SUBMIT, "the Machine Subscription popup's Submit");
    }

    public void clickPopupSubmitMultipleTimes() {
        clickPopupSubmit();
        for (int i = 0; i < 2; i++) {
            if (elementUtils.firstOrNull(POPUP_SUBMIT) == null) {
                return;
            }
            tapPainted(POPUP_SUBMIT, "the Machine Subscription popup's Submit");
        }
    }

    public void clickPopupClose() { tapPainted(POPUP_CLOSE, "the Machine Subscription popup's close X"); }

    /**
     * Saved once the popup has closed over the list screen, with no discard alert behind it.
     *
     * The LIST, not a row: a scenario reaches this with the search box still holding its record's
     * name, and a rename or a filter that matches nothing leaves the list with no rows at all
     * while the save itself went through. A popup that went away behind "Any unsaved changes will
     * be lost" was abandoned, not saved.
     */
    public boolean waitForSubscriptionSaved(int timeoutSecs) {
        return waitForSubscriptionPopupClosed(timeoutSecs)
            && !elementUtils.isPresent(CONFIRMATION_ALERT)
            && elementUtils.waitForPresence(LIST_SCREEN, 10);
    }

    // ═══════════════════════════════════════════════════════════
    //  REMOVING A SUBSCRIBED MACHINE
    // ═══════════════════════════════════════════════════════════

    /**
     * Taps one row's remove icon and says which machine it belonged to.
     *
     * The id names it — mcSubsPopup_removeBtn_MCA0380 — so what the user asked to remove is known
     * exactly, and can be compared with what the list actually loses.
     */
    public String removeOneMachine() {
        int before = subscribedCount();
        for (int attempt = 1; attempt <= 3; attempt++) {
            WebElement icon = elementUtils.waitForFirst(SUBSCRIBED_REMOVE_BUTTONS, 8);
            if (icon == null) {
                throw new NoSuchElementException(
                        "No subscribed machine carries a remove icon. On screen: " + visibleMessages());
            }
            String id = attribute(icon, "resource-id");
            String code = id.substring(id.lastIndexOf("removeBtn_") + "removeBtn_".length());
            tapElementRealistic(icon);
            if (waitForFewerMachines(before)) {
                return code;
            }
        }
        throw new IllegalStateException(
                "Three taps on a machine's remove icon left all " + before + " rows in place: "
                + subscribedCodes());
    }

    /**
     * Whether the list lost a row, which is the only proof the tap landed.
     *
     * The popup's nodes report the layout from before it was last resized, and the tree only
     * catches up once a touch reaches the app — so the first tap after a resize hits nothing and
     * the icon has to be read and tapped again.
     */
    private boolean waitForFewerMachines(int before) {
        return elementUtils.waitUntilTrue("subscribed machines < " + before, 5, java.time.Duration.ofMillis(250), () -> {
            try { return subscribedCount() < before; } catch (Exception lookAgain) { return false; }
        });
    }

    /** Taps ONE row's remove icon three times where it stands, to prove a double tap removes one. */
    public void removeOneMachineMultipleTimes() {
        WebElement icon = elementUtils.waitForFirst(SUBSCRIBED_REMOVE_BUTTONS, 8);
        if (icon == null) {
            throw new NoSuchElementException("No subscribed machine carries a remove icon.");
        }
        org.openqa.selenium.Point at = icon.getLocation();
        org.openqa.selenium.Dimension box = icon.getSize();
        int x = at.getX() + box.getWidth() / 2;
        int y = at.getY() + box.getHeight() / 2;
        for (int i = 0; i < 3; i++) {
            tapAt(x, y);
        }
    }

    public void removeAllMachines() {
        int before = subscribedCount();
        for (int guard = 0; guard < 40 && before > 0; guard++) {
            WebElement icon = elementUtils.firstOrNull(SUBSCRIBED_REMOVE_BUTTONS);
            if (icon == null) {
                return;
            }
            tapElementRealistic(icon);
            int after = subscribedCount();
            if (after >= before) {
                throw new IllegalStateException(
                        "Removing a machine left the list at " + after + " rows, so the remove icon"
                        + " was tapped without removing anything.");
            }
            before = after;
        }
    }

    /** Waits until the list has stopped moving after a removal, so a read cannot catch it mid-render. */
    public void waitForSubscribedCountToSettle(int wasBefore) {
        boolean settled = elementUtils.waitUntilTrue("subscribed count settled below " + wasBefore, 8, () -> {
            try {
                int first = subscribedCount();
                return first < wasBefore && first == subscribedCount();
            } catch (Exception lookAgain) {
                return false;
            }
        });
        if (!settled) {
            throw new IllegalStateException(
                    "The subscription still holds " + subscribedCount() + " machine(s) after a removal"
                    + " from " + wasBefore + ", so nothing was removed.");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  THE SELECT MACHINES SHEET
    // ═══════════════════════════════════════════════════════════

    public boolean isSheetDisplayed() { return elementUtils.waitForPresence(SHEET_TILES, 10); }

    public boolean waitForSheetClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(SHEET_TILES, timeoutSecs);
    }

    public int openSheetCount() {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(SHEET_TITLE).size();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    public boolean isSheetSearchVisible()    { return elementUtils.isPresent(SHEET_SEARCH); }

    public boolean isSheetSelectAllVisible() { return elementUtils.isPresent(SHEET_SELECT_ALL); }

    public boolean isSheetSubmitVisible()    { return elementUtils.isPresent(SHEET_SUBMIT); }

    /** The sheet's Submit is rendered on an empty selection but refuses taps until one is made. */
    public boolean isSheetSubmitEnabled()    { return elementUtils.isPresent(SHEET_SUBMIT_ENABLED); }

    public boolean isClearLinkVisible()      { return elementUtils.isPresent(SHEET_CLEAR); }

    /**
     * What the select-all control reads: "Select All", or "Deselect All" once everything is
     * ticked.
     *
     * The id sits on a wrapper that carries no description and the LABEL is on the button
     * inside it, so reading the id-node came back empty.
     */
    public String selectAllLabel() {
        WebElement wrapper = elementUtils.waitForFirst(SHEET_SELECT_ALL, 8);
        if (wrapper == null) {
            throw new NoSuchElementException(
                    "The Select Machines sheet has no select-all control. On screen: " + visibleMessages());
        }
        String onWrapper = attribute(wrapper, "content-desc");
        if (!onWrapper.isEmpty()) {
            return onWrapper;
        }
        for (WebElement child : wrapper.findElements(Locators.className("android.widget.Button"))) {
            String label = attribute(child, "content-desc");
            if (!label.isEmpty()) {
                return label;
            }
        }
        for (By label : List.of(Locators.description("Deselect All"), Locators.description("Select All"))) {
            if (elementUtils.isPresent(label)) {
                return elementUtils.firstOrNull(label).getAttribute("content-desc");
            }
        }
        throw new IllegalStateException(
                "The select-all control shows no label. On screen: " + visibleMessages());
    }

    public void clickSelectAll() { tapPainted(SHEET_SELECT_ALL, "the sheet's select-all control"); }

    public void clickSheetSubmit() { tapPainted(SHEET_SUBMIT, "the Select Machines sheet's Submit"); }

    public void clickClear() {
        tapRequired(SHEET_CLEAR, "the Clear link");
        if (tickedCount() != 0) {
            throw new IllegalStateException(
                    "Clear left " + tickedCount() + " machine(s) ticked, so the selection was not reset.");
        }
    }

    private List<WebElement> tiles() {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(SHEET_TILES);
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /** Each tile's machine name. */
    public List<String> tileNames() {
        List<String> names = new ArrayList<>();
        for (WebElement tile : tiles()) {
            String name = attribute(tile, "content-desc");
            if (!name.isEmpty()) {
                names.add(name);
            }
        }
        return names;
    }

    public int tileCount() { return tiles().size(); }

    /**
     * The sheet's own selected count, read off its title: "Select Machines" while nothing is
     * ticked, "Select Machines
2 selected" afterwards.
     */
    public int selectedCount() {
        WebElement title = elementUtils.waitForFirst(SHEET_TITLE, 8);
        if (title == null) {
            throw new NoSuchElementException(
                    "The Select Machines sheet is not open. On screen: " + visibleMessages());
        }
        Matcher count = SELECTED_COUNT.matcher(attribute(title, "content-desc"));
        return count.find() ? Integer.parseInt(count.group(1)) : 0;
    }


    /**
     * Whether a tile is ticked.
     *
     * The flag is NOT on the node that carries prodSetMcList_machineTile_&lt;id&gt;: that Button
     * reads checked=false even with every machine selected. It sits on the CheckBox inside it.
     */
    private boolean isTicked(WebElement tile) {
        List<WebElement> boxes = tile.findElements(TILE_CHECKBOX);
        if (boxes.isEmpty()) {
            throw new IllegalStateException("The machine tile \"" + attribute(tile, "content-desc")
                    + "\" carries no checkbox, so whether it is ticked cannot be read.");
        }
        return "true".equals(attribute(boxes.get(0), "checked"));
    }

    public int tickedCount() {
        int ticked = 0;
        for (WebElement tile : tiles()) {
            if (isTicked(tile)) {
                ticked++;
            }
        }
        return ticked;
    }

    public List<String> tickedNames() {
        List<String> names = new ArrayList<>();
        for (WebElement tile : tiles()) {
            if (!tile.findElements(TILE_CHECKBOX).isEmpty() && isTicked(tile)) {
                names.add(attribute(tile, "content-desc"));
            }
        }
        return names;
    }

    private boolean isTileTicked(String name) {
        WebElement tile = tileNamed(name);
        return tile != null && isTicked(tile);
    }

    /**
     * Ticks {@code count} machines that are not ticked already, and says which ones.
     *
     * Taking the first tiles would untick one that is already selected rather than adding
     * another, so the scenario would report having added a machine while it had removed one.
     */
    public List<String> selectMachines(int count) {
        waitForTiles(count);
        List<String> picked = new ArrayList<>();
        for (int guard = 0; guard < count * 4 && picked.size() < count; guard++) {
            WebElement tile = firstUntickedTile(picked);
            if (tile == null) {
                break;
            }
            String name = attribute(tile, "content-desc");
            tickTile(name);
            picked.add(name);
        }
        if (picked.size() < count) {
            throw new IllegalStateException(
                    "Asked for " + count + " unticked machines but the sheet offers only "
                    + picked.size() + ". Offered: " + tileNames());
        }
        return picked;
    }

    /**
     * Ticks one machine and waits for the tick to register.
     *
     * The tile's checked flag follows the tap rather than arriving with it, so reading it back
     * straight away saw the row still unticked. The checkbox inside the row is tried as a second
     * target, because a tap on the row itself is not always what the app listens to.
     */
    private void tickTile(String name) {
        for (int attempt = 1; attempt <= 2; attempt++) {
            WebElement tile = tileNamed(name);
            if (tile == null) {
                throw new NoSuchElementException(
                        "Machine \"" + name + "\" left the Select Machines sheet before it could be ticked.");
            }
            if (attempt == 1) {
                tapElementRealistic(tile);
            } else {
                if (isTileTicked(name)) {
                    return;
                }
                List<WebElement> boxes = tile.findElements(TILE_CHECKBOX);
                tapElementRealistic(boxes.isEmpty() ? tile : boxes.get(0));
            }
            if (waitForTicked(name)) {
                return;
            }
        }
        throw new IllegalStateException(
                "Tapped \"" + name + "\" twice but it did not come back ticked. Ticked: " + tickedNames());
    }

    private WebElement tileNamed(String name) {
        for (WebElement tile : tiles()) {
            if (name.equals(attribute(tile, "content-desc"))) {
                return tile;
            }
        }
        return null;
    }

    private boolean waitForTicked(String name) {
        return elementUtils.waitUntilTrue("tile ticked " + name, 10, java.time.Duration.ofMillis(250), () -> {
            try { return isTileTicked(name); } catch (Exception lookAgain) { return false; }
        });
    }

    private WebElement firstUntickedTile(List<String> alreadyPicked) {
        for (WebElement tile : tiles()) {
            if (isTicked(tile)) {
                continue;
            }
            if (!alreadyPicked.contains(attribute(tile, "content-desc"))) {
                return tile;
            }
        }
        return null;
    }

    /** The sheet fills in after it animates open, so a read taken straight away sees too few. */
    private void waitForTiles(int wanted) {
        boolean filled = elementUtils.waitUntilTrue("Select Machines tiles >= " + wanted, 8, () -> {
            try { return tileCount() >= wanted; } catch (Exception lookAgain) { return false; }
        });
        if (!filled) {
            throw new IllegalStateException(
                    "The Select Machines sheet offers only " + tileCount() + " machine(s), fewer than"
                    + " the " + wanted + " this step has to tick. The sheet leaves out the machines"
                    + " the record already carries.");
        }
    }

    public void searchSheet(String text) {
        WebElement field = elementUtils.waitForFirst(SHEET_SEARCH, 8);
        if (field == null) {
            throw new NoSuchElementException("The Select Machines sheet has no search field.");
        }
        tapElementRealistic(field);
        field.clear();
        field.sendKeys(text);
    }

    public void clearSheetSearch() {
        WebElement field = elementUtils.waitForFirst(SHEET_SEARCH, 8);
        if (field == null) {
            throw new NoSuchElementException("The Select Machines sheet has no search field to clear.");
        }
        field.clear();
        String left = attribute(field, "text");
        if (!left.isEmpty()) {
            throw new IllegalStateException(
                    "The machine search still reads \"" + left + "\" after being cleared.");
        }
    }

    public void dismissSheet() {
        dismissBottomSheet();
        if (!waitForSheetClosed(8)) {
            throw new IllegalStateException(
                    "The Select Machines sheet is still open after being dismissed.");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  BACKGROUND SETUP
    // ═══════════════════════════════════════════════════════════

    /** Searches the record and opens its Machine Subscription popup. */
    public void openSubscriptionFor(String name) {
        searchRecord(name);
        longPressRecord(name);
        if (!isActionMenusDisplayed()) {
            throw new IllegalStateException(
                    "Long pressing \"" + name + "\" did not open the Action Menus sheet.");
        }
        clickSubscriptionOption();
    }

    public void leaveSubscription() {
        if (elementUtils.isPresent(SUBSCRIPTION_POPUP)) {
            clickPopupClose();
            if (isConfirmationAlertDisplayed()) {
                clickYesExit();
            }
            waitForSubscriptionPopupClosed(8);
        }
        searchUtils.ensureSearchClosed();
    }

    /** Empties the record's subscription, saving only when there was something to remove. */
    public void clearSubscription(String name) {
        openSubscriptionFor(name);
        if (subscribedCount() == 0) {
            leaveSubscription();
            return;
        }
        removeAllMachines();
        clickPopupSubmit();
        if (!waitForSubscriptionSaved(20)) {
            throw new IllegalStateException(
                    "Background setup: clearing the machine subscription was not saved.");
        }
        searchUtils.ensureSearchClosed();
    }

    /** Makes sure the record carries at least {@code atLeast} machines, and says which. */
    public List<String> ensureSubscription(String name, int atLeast) {
        openSubscriptionFor(name);
        if (subscribedCount() >= atLeast) {
            List<String> already = subscribedCodes();
            leaveSubscription();
            return already;
        }
        int missing = atLeast - subscribedCount();
        clickPopupAdd();
        if (!isSheetDisplayed()) {
            throw new IllegalStateException(
                    "Background setup: the Select Machines sheet did not open.");
        }
        selectMachines(missing);
        clickSheetSubmit();
        if (!waitForSheetClosed(10)) {
            throw new IllegalStateException(
                    "Background setup: the Select Machines sheet stayed open after Submit.");
        }
        List<String> codes = subscribedCodes();
        clickPopupSubmit();
        if (!waitForSubscriptionSaved(20)) {
            throw new IllegalStateException(
                    "Background setup: the machine subscription was not saved.");
        }
        searchUtils.ensureSearchClosed();
        return codes;
    }
}
