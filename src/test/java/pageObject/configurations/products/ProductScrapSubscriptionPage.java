package pageObject.configurations.products;

import io.appium.java_client.android.AndroidDriver;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import utilities.Locators;

/**
 * The scrap subscription for a Product, reached by long-pressing its row and picking the
 * subscription from the action menu.
 *
 * Every control here carries a resource-id. A subscribed row has a remove icon and nothing else
 * — there is no enable toggle in this build — and the sheet's Submit stays unclickable until
 * something is ticked.
 */
public class ProductScrapSubscriptionPage extends ProductViewPage {

    public ProductScrapSubscriptionPage(AndroidDriver driver) { super(driver); }

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — the controls this flow owns. The rest come from
    //  ProductCreatePage, which already carries the SCRAP_* ids.
    // ═══════════════════════════════════════════════════════════

    /** A scrap tile on the sheet; its index matches its checkbox's. */
    private static final By SHEET_ITEM_ROWS = Locators.idMatching("scrapSubsSheet_itemRow_[0-9]+");

    /**
     * The selected count is NOT a node of its own: the app appends it to the SHEET TITLE, which
     * reads "Select Scraps\n2 selected" once something is ticked. Looking for a standalone
     * "2 selected" node found nothing, on a sheet that was showing the count perfectly well.
     */
    private static final By SHEET_TITLE = Locators.descriptionContaining("Select Scraps");

    /** The link beside the count that unticks everything. */
    private static final By SHEET_CLEAR_LINK = Locators.id("scrapSubsSheet_clearSelectedBtn");

    /** The empty-state the popup shows when the Product carries no scraps. */
    private static final By SUBSCRIPTION_EMPTY_STATE = Locators.descriptionContaining("No results found");

    /** The scrim above the sheet — the only way out of it that is not Submit. */
    private static final By SHEET_SCRIM = Locators.SCRIM_DISMISS;

    /**
     * The per-row remove buttons, which are what actually identify a subscribed scrap.
     *
     * Not SCRAP_ROWS: a subscribed row and a tile on the Select Scraps sheet are both Buttons
     * described "#SCA...", so counting rows while the sheet is open counted the sheet's hundreds
     * of tiles instead of the handful of subscribed rows. These ids exist only in the popup, and
     * each one names its scrap — productToScrapSubs_removeBtn_SCA0008.
     */
    private static final By SUBSCRIBED_REMOVE_BUTTONS =
            Locators.idMatching("productToScrapSubs_removeBtn_.*");

    // ── Action menu ──

    public boolean isScrapSubscriptionOptionVisible() {
        return elementUtils.waitForPresence(SCRAP_SUBSCRIPTION_OPTION, 6);
    }

    public boolean isMachineAndPppSubscriptionOptionVisible() {
        return elementUtils.waitForPresence(MACHINE_PPP_SUBSCRIPTION_OPTION, 6);
    }

    public void clickScrapSubscriptionOption() {
        tapRequired(SCRAP_SUBSCRIPTION_OPTION, "the Scrap Subscription action menu option");
    }

    // ── Scrap Subscription popup ──

    public boolean isScrapSubscriptionPopupDisplayed() {
        return elementUtils.waitForPresence(SCRAP_SUB_POPUP, 10);
    }

    /**
     * The popup header, which the app publishes as ONE node:
     * "Scrap Subscription\nAdd Scraps\n3\nNote: If enabled, scrap entry is mandatory on the HMI."
     */
    private String popupHeader() {
        WebElement header = elementUtils.waitForFirst(SCRAP_SUB_POPUP, 10);
        if (header == null) {
            throw new NoSuchElementException(
                    "The Scrap Subscription popup is not open, so its header cannot be read."
                    + " On screen: " + visibleMessages());
        }
        String desc = header.getAttribute("content-desc");
        return desc == null ? "" : desc;
    }

    public boolean isAddScrapsLabelVisible() {
        return popupHeader().contains("Add Scraps");
    }

    public boolean isHmiNoteDisplayed() {
        return popupHeader().contains("scrap entry is mandatory on the HMI");
    }

    /**
     * The badge beside "Add Scraps".
     *
     * It is the line after "Add Scraps" in the header. Reading it as "the first number in the
     * header" would pick up a digit out of the note or the title instead.
     */
    public int addScrapsCount() {
        String[] lines = popupHeader().split("\n");
        for (int i = 0; i < lines.length - 1; i++) {
            if (lines[i].trim().equals("Add Scraps")) {
                String badge = lines[i + 1].trim();
                if (!badge.matches("\\d+")) {
                    throw new IllegalStateException(
                            "The Add Scraps badge reads \"" + badge + "\", which is not a count."
                            + " Whole header: " + popupHeader().replace("\n", " | "));
                }
                return Integer.parseInt(badge);
            }
        }
        throw new IllegalStateException(
                "The Scrap Subscription header carries no Add Scraps count: "
                + popupHeader().replace("\n", " | "));
    }

    public void clickAddScrapsPlus() {
        tapRequired(SCRAP_SUB_ADD, "the + button in the Scrap Subscription popup");
    }

    /**
     * Taps "+" three times in a row to prove a rapid repeat opens one sheet, not three. The second
     * and third taps land on the sheet the first one opened, so "+" is genuinely gone by then —
     * that is the expected outcome here, not a missing control.
     */
    public void clickAddScrapsPlusMultipleTimes() {
        clickAddScrapsPlus();
        for (int i = 0; i < 2; i++) {
            WebElement plus = elementUtils.firstOrNull(SCRAP_SUB_ADD);
            if (plus == null) {
                return;
            }
            tapElementRealistic(plus);
        }
    }

    /**
     * Closes the popup with its X, and says what is on screen when it will not close.
     *
     * The X works on an untouched popup but was seen failing on one carrying unsaved scraps, and
     * "the popup did not close" on its own does not say whether the app put a confirmation over
     * it, moved the X, or simply ignored the tap.
     */
    public void clickScrapSubscriptionClose() {
        // Two attempts. The X is exactly where the app reports it (checked against a screenshot
        // on 2026-10-07, so this is not the wrong-bounds defect), but a tap sent while the Select
        // Scraps sheet is still fading out is swallowed, and the popup then just stays open.
        for (int attempt = 1; attempt <= 2; attempt++) {
            elementUtils.waitForAbsence(SHEET_SCRIM, 4);
            tapRequired(SCRAP_SUB_CLOSE, "the close X of the Scrap Subscription popup");
            popupUtils.confirmExitIfAlertShows(3);
            if (waitForScrapSubscriptionPopupClosed(6)) {
                return;
            }
        }
        throw new IllegalStateException(
                "The Scrap Subscription popup is still open after its close X was tapped twice."
                + " On screen: " + visibleMessages());
    }

    /**
     * Submits the subscription by tapping the bar the app PAINTED, not the box it reports.
     *
     * The reported bounds of every node in this popup are wrong, so a tap derived from the Submit
     * element lands somewhere else and the app receives nothing — the popup simply stays open with
     * Submit still showing. Same defect the Machine subscription popups hit, same remedy.
     */
    public void clickScrapSubscriptionSubmit() {
        WebElement submit = elementUtils.waitForFirst(SCRAP_SUB_SUBMIT, 10);
        if (submit == null) {
            throw new NoSuchElementException(
                    "No Submit button on the Scrap Subscription popup, so the subscription was"
                    + " never submitted. On screen: " + visibleMessages());
        }
        org.openqa.selenium.Point painted = findPaintedActionBar();
        if (painted != null) {
            tapAt(painted.getX(), painted.getY());
            if (waitForScrapSubscriptionPopupClosed(6)) {
                return;
            }
        }
        tapElementRealistic(submit);
    }

    /** Submits three times fast; after the first the popup closes, so Submit is legitimately gone. */
    public void clickScrapSubscriptionSubmitMultipleTimes() {
        clickScrapSubscriptionSubmit();
        for (int i = 0; i < 2; i++) {
            WebElement submit = elementUtils.firstOrNull(SCRAP_SUB_SUBMIT);
            if (submit == null) {
                return;
            }
            tapElementRealistic(submit);
        }
    }

    public boolean waitForScrapSubscriptionPopupClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(SCRAP_SUB_POPUP, timeoutSecs);
    }

    /**
     * True once the subscription has been saved: the popup has closed and the Products list is
     * showing underneath it.
     *
     * Not by the bottom toolbar. This flow reaches the popup by searching for the product, so the
     * list is in SEARCH mode, where the toolbar's Add/Search/Filter/Sort are hidden — a toolbar
     * check reports "never returned to the list" on a save that worked perfectly well. The popup
     * closing is the app's own signal that it accepted the submit; it stays open on one it refuses.
     */
    public boolean waitForSubscriptionSaved(int timeoutSecs) {
        return waitForScrapSubscriptionPopupClosed(timeoutSecs)
                && elementUtils.waitForPresence(PRODUCT_ROWS, 10);
    }

    // ── Subscribed scrap rows ──

    public boolean hasScrapsInSubscriptionList() { return elementUtils.isPresent(SCRAP_ROWS); }

    public boolean areScrapDeleteIconsVisible() { return elementUtils.isPresent(SCRAP_DELETE_ICONS); }

    /** How many scraps the popup lists, counted by their remove buttons. */
    public int subscribedScrapCount() {
        return subscribedScrapCodes().size();
    }

    /**
     * The empty state, proved by the message the app shows and not merely by the absence of rows.
     *
     * "No rows found" is also what a popup that failed to render looks like, so the old version
     * passed on a screen that had nothing on it at all.
     */
    public boolean isScrapSubscriptionEmptyState() {
        return elementUtils.isPresent(SUBSCRIPTION_EMPTY_STATE) && !hasScrapsInSubscriptionList();
    }

    /**
     * Each subscribed row's description: "#SCA0008\ncgctcc(m)\nProcess".
     *
     * Rows carry no id while the Select Scraps sheet's tiles do, and both are Buttons described
     * "#SCA..." — so a row is one of those WITHOUT an id. Without that filter every row read
     * picked up the sheet's whole catalogue whenever the sheet happened to be open.
     */
    public List<String> subscribedScrapRows() {
        List<String> rows = new java.util.ArrayList<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement row : driver.findElements(SCRAP_ROWS)) {
                String id = row.getAttribute("resource-id");
                if (id != null && !id.trim().isEmpty()) {
                    continue;                      // a tile on the Select Scraps sheet
                }
                String desc = row.getAttribute("content-desc");
                if (desc != null && !desc.trim().isEmpty()) {
                    rows.add(desc.trim());
                }
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return rows;
    }

    /** The scrap codes currently subscribed, e.g. [SCA0008, SCA0011], from the remove buttons. */
    public List<String> subscribedScrapCodes() {
        List<String> codes = new java.util.ArrayList<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement remove : driver.findElements(SUBSCRIBED_REMOVE_BUTTONS)) {
                String id = remove.getAttribute("resource-id");
                if (id == null) {
                    continue;
                }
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

    /** The code out of a row or tile description — the "#SCA0008" on its first line. */
    public static String scrapCodeOf(String description) {
        String first = description.split("\n")[0].trim();
        return first.startsWith("#") ? first.substring(1) : first;
    }

    /** True when every subscribed row carries a code, a name and a scrap type. */
    public boolean everySubscribedRowIsComplete() {
        List<String> rows = subscribedScrapRows();
        if (rows.isEmpty()) {
            return false;
        }
        for (String row : rows) {
            if (!rowCarriesCodeNameAndType(row)) {
                return false;
            }
        }
        return true;
    }

    private boolean rowCarriesCodeNameAndType(String description) {
        String[] parts = description.split("\n");
        return parts.length >= 3
                && parts[0].trim().startsWith("#SCA")
                && !parts[1].trim().isEmpty()
                && !parts[2].trim().isEmpty();
    }

    /**
     * Waits until the list has stopped moving after a removal.
     *
     * Two reads in a row have to agree, and the count has to be below what it was: a single read
     * taken while the rows restack can miss one that is still there, which is how a scenario
     * ended up tracking the wrong scrap.
     */
    public void waitForSubscribedCountToSettle(int wasBefore) {
        boolean settled = elementUtils.waitUntilTrue("subscribed scraps settled below " + wasBefore, 8, () -> {
            try {
                int first = subscribedScrapCount();
                return first < wasBefore && first == subscribedScrapCount();
            } catch (Exception lookAgain) {
                return false;
            }
        });
        if (!settled) {
            throw new IllegalStateException(
                    "The subscription list still holds " + subscribedScrapCount() + " scrap(s)"
                    + " after a removal from " + wasBefore + ", so nothing was removed.");
        }
    }

    /**
     * Taps one row's remove icon and says WHICH scrap that icon belonged to.
     *
     * The id names it — productToScrapSubs_removeBtn_SCA0008 — so the scrap the user asked to
     * remove is known exactly. Without it a scenario can see that the list changed but not
     * whether the app removed the row that was tapped, which is the difference between a display
     * defect and a save defect.
     *
     * @return the scrap code whose remove icon was tapped
     */
    public String deleteOneScrapFromSubscription() {
        WebElement icon = elementUtils.waitForFirst(SUBSCRIBED_REMOVE_BUTTONS, 8);
        if (icon == null) {
            throw new NoSuchElementException(
                    "No subscribed scrap carries a remove icon, so none could be removed."
                    + " On screen: " + visibleMessages());
        }
        String id = icon.getAttribute("resource-id");
        String code = id == null ? "" : id.substring(id.lastIndexOf("removeBtn_") + "removeBtn_".length());
        tapElementRealistic(icon);
        return code;
    }

    /**
     * Taps ONE row's remove icon three times in a row, to prove a double tap removes one row.
     *
     * The icon is found once and then tapped where it stood. Re-finding it between taps, which
     * this used to do, deletes a DIFFERENT row each time — the row beneath moves up into the
     * place the first one left — so the step removed three scraps and then reported the app for
     * it. Tapping the same spot is what a user's double tap actually does.
     */
    public void deleteOneScrapMultipleTimes() {
        WebElement icon = elementUtils.firstOrNull(SCRAP_DELETE_ICONS);
        if (icon == null) {
            throw new NoSuchElementException(
                    "No remove icon on any subscribed scrap, so none could be tapped. On screen: "
                    + visibleMessages());
        }
        org.openqa.selenium.Point at = icon.getLocation();
        org.openqa.selenium.Dimension box = icon.getSize();
        int x = at.getX() + box.getWidth() / 2;
        int y = at.getY() + box.getHeight() / 2;
        for (int i = 0; i < 3; i++) {
            tapAt(x, y);
        }
    }

    public void deleteAllScrapsFromSubscription() {
        int before = subscribedScrapCount();
        for (int i = 0; i < 30 && before > 0; i++) {
            WebElement icon = elementUtils.firstOrNull(SCRAP_DELETE_ICONS);
            if (icon == null) {
                return;
            }
            tapElementRealistic(icon);
            int after = subscribedScrapCount();
            if (after >= before) {
                throw new IllegalStateException(
                        "Removing a subscribed scrap left the list at " + after + " rows, so the"
                        + " remove icon was tapped without removing anything.");
            }
            before = after;
        }
    }

    // ── Select Scraps bottom sheet ──

    public boolean isSelectScrapsBottomSheetDisplayed() {
        return elementUtils.waitForPresence(SELECT_SCRAPS_SHEET, 8);
    }

    public boolean isScrapMultiSelectionEnabled() {
        return elementUtils.waitForPresence(SCRAP_SHEET_CHECKBOXES, 6);
    }

    public boolean isSearchScrapFieldVisible() { return elementUtils.isPresent(SCRAP_SEARCH_INPUT); }

    public boolean isSelectScrapsSubmitVisible() {
        return elementUtils.isPresent(SELECT_SCRAPS_SUBMIT);
    }

    /** Submit is rendered on an empty sheet but refuses taps until a scrap is ticked. */
    public boolean isSelectScrapsSubmitEnabled() {
        return elementUtils.isPresent(SELECT_SCRAPS_SUBMIT_ENABLED);
    }

    public void searchScrapInSheet(String text) {
        WebElement field = elementUtils.waitForFirst(SCRAP_SEARCH_INPUT, 8);
        if (field == null) {
            throw new NoSuchElementException(
                    "The Select Scraps sheet has no search field, so " + text + " was never"
                    + " searched for. On screen: " + visibleMessages());
        }
        tapElementRealistic(field);
        field.clear();
        field.sendKeys(text);
    }

    /** Empties the sheet's search box so the full scrap list comes back. */
    public void clearScrapSearch() {
        WebElement field = elementUtils.waitForFirst(SCRAP_SEARCH_INPUT, 8);
        if (field == null) {
            throw new NoSuchElementException(
                    "The Select Scraps sheet has no search field to clear. On screen: "
                    + visibleMessages());
        }
        field.clear();
        String left = field.getAttribute("text");
        if (left != null && !left.trim().isEmpty()) {
            throw new IllegalStateException(
                    "The scrap search still reads \"" + left + "\" after being cleared, so the"
                    + " list was never restored.");
        }
    }

    public void clickSelectAllScraps() {
        tapRequired(SCRAP_SHEET_SELECT_ALL, "the Select All button on the Select Scraps sheet");
    }

    /**
     * The label on the select-all control, which flips to "Deselect All" once everything is ticked.
     *
     * The id sits on the wrapper and the label on the tappable child, so the text is read off the
     * child rather than the node the id finds.
     */
    public String selectAllButtonLabel() {
        WebElement button = elementUtils.waitForFirst(SCRAP_SHEET_SELECT_ALL, 8);
        if (button == null) {
            throw new NoSuchElementException(
                    "The Select Scraps sheet has no Select All button. On screen: " + visibleMessages());
        }
        String label = button.getAttribute("content-desc");
        return label == null ? "" : label.trim();
    }

    public boolean isClearLinkVisible() { return elementUtils.isPresent(SHEET_CLEAR_LINK); }

    /** Taps "Clear" and proves the selection really went back to nothing. */
    public void clickClearSelection() {
        tapRequired(SHEET_CLEAR_LINK, "the Clear link on the Select Scraps sheet");
        if (tickedScrapCount() != 0) {
            throw new IllegalStateException(
                    "Clear left " + tickedScrapCount() + " scrap(s) ticked, so the selection was"
                    + " never reset.");
        }
    }

    /**
     * The "N selected" counter the sheet shows once something is ticked.
     *
     * @return the number it reports, or -1 when the counter is not on screen at all.
     */
    public int reportedSelectedCount() {
        WebElement title = elementUtils.firstOrNull(SHEET_TITLE);
        if (title == null) {
            return -1;
        }
        String shown = title.getAttribute("content-desc");
        if (shown == null) {
            return -1;
        }
        java.util.regex.Matcher counted =
                java.util.regex.Pattern.compile("(\\d+)\\s+selected").matcher(shown);
        return counted.find() ? Integer.parseInt(counted.group(1)) : -1;
    }

    /** Each scrap tile's description: "#SCA0008\ncgctcc\nProcess". */
    public List<String> scrapTileDescriptions() {
        List<String> tiles = new java.util.ArrayList<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement tile : driver.findElements(SHEET_ITEM_ROWS)) {
                String desc = tile.getAttribute("content-desc");
                if (desc != null && !desc.trim().isEmpty()) {
                    tiles.add(desc.trim());
                }
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return tiles;
    }

    public boolean everyScrapTileIsComplete() {
        List<String> tiles = scrapTileDescriptions();
        if (tiles.isEmpty()) {
            return false;
        }
        for (String tile : tiles) {
            if (!rowCarriesCodeNameAndType(tile)) {
                return false;
            }
        }
        return true;
    }

    /**
     * The codes of the tiles that are ticked.
     *
     * A tile and its checkbox share an index — scrapSubsSheet_itemRow_39 goes with
     * scrapSubsSheet_itemCheckbox_39 — which is the only thing tying a checked box to a scrap.
     */
    public List<String> tickedScrapCodes() {
        List<String> codes = new java.util.ArrayList<>();
        elementUtils.disableImplicitWait();
        try {
            java.util.Map<String, String> codeByIndex = new java.util.HashMap<>();
            for (WebElement tile : driver.findElements(SHEET_ITEM_ROWS)) {
                String desc = tile.getAttribute("content-desc");
                if (desc != null && !desc.trim().isEmpty()) {
                    codeByIndex.put(indexOf(tile), scrapCodeOf(desc.trim()));
                }
            }
            for (WebElement box : driver.findElements(SCRAP_SHEET_CHECKBOXES)) {
                if (Boolean.parseBoolean(box.getAttribute("checked"))) {
                    String code = codeByIndex.get(indexOf(box));
                    if (code != null) {
                        codes.add(code);
                    }
                }
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return codes;
    }

    /** The trailing number of a sheet node's id, which pairs a checkbox with its tile. */
    private String indexOf(WebElement node) {
        String id = node.getAttribute("resource-id");
        if (id == null) {
            return "";
        }
        int underscore = id.lastIndexOf('_');
        return underscore < 0 ? "" : id.substring(underscore + 1);
    }

    /** Leaves the sheet without submitting, by the scrim strip above it. */
    public void dismissSelectScrapsSheet() {
        WebElement sheet = elementUtils.firstOrNull(SELECT_SCRAPS_SHEET);
        if (sheet == null) {
            return;
        }
        dismissBottomSheet();
        if (!elementUtils.waitForAbsence(SCRAP_SHEET_CHECKBOXES, 8)) {
            throw new IllegalStateException(
                    "The Select Scraps sheet is still open after being dismissed. On screen: "
                    + visibleMessages());
        }
        elementUtils.waitForAbsence(SHEET_SCRIM, 5);
    }

    public boolean waitForSelectScrapsSheetClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(SCRAP_SHEET_CHECKBOXES, timeoutSecs);
    }

    public int scrapTilesInSheet() {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(SCRAP_SHEET_CHECKBOXES).size();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /** How many scrap tiles are ticked. This sheet's checkboxes publish a real checked state. */
    public int tickedScrapCount() {
        elementUtils.disableImplicitWait();
        try {
            int ticked = 0;
            for (WebElement box : driver.findElements(SCRAP_SHEET_CHECKBOXES)) {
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
     * Ticks {@code count} scraps that are NOT ticked already, and says which ones it picked.
     *
     * Taking the first boxes on the sheet would untick an already-subscribed scrap instead of
     * adding one, because the sheet opens with those boxes checked — the scenario would then
     * report that it had added a scrap while it had in fact removed one.
     */
    public List<String> selectScraps(int count) {
        waitForTiles(count);
        List<String> picked = new java.util.ArrayList<>();
        for (int guard = 0; guard < count * 4 && picked.size() < count; guard++) {
            WebElement box = firstUntickedBox(picked);
            if (box == null) {
                break;
            }
            String code = codeForBox(box);
            tapElementRealistic(box);
            picked.add(code);
        }
        if (picked.size() < count) {
            throw new IllegalStateException(
                    "Asked for " + count + " unticked scraps but the Select Scraps sheet offers"
                    + " only " + picked.size() + ", so the selection under test never happened.");
        }
        List<String> ticked = tickedScrapCodes();
        for (String code : picked) {
            if (!ticked.contains(code)) {
                throw new IllegalStateException(
                        "Tapped scrap " + code + " but it did not come back ticked — the tap was"
                        + " dropped, so it was never selected to submit. Ticked: " + ticked);
            }
        }
        return picked;
    }

    /**
     * Waits until the sheet has rendered at least {@code wanted} tiles.
     *
     * The list is virtualized and fills in after the sheet animates open, so reading it straight
     * away can see two tiles where there are hundreds — which looked like "the sheet only offers
     * 2 scraps" on a sheet that offers the lot.
     */
    private void waitForTiles(int wanted) {
        elementUtils.waitForPresence(SCRAP_SHEET_CHECKBOXES, 8);
        boolean filled = elementUtils.waitUntilTrue("Select Scraps tiles >= " + wanted, 8, () -> {
            try { return scrapTilesInSheet() >= wanted; } catch (Exception lookAgain) { return false; }
        });
        if (!filled) {
            throw new IllegalStateException(
                    "The Select Scraps sheet offers only " + scrapTilesInSheet() + " scrap(s),"
                    + " fewer than the " + wanted + " this step has to tick. The sheet leaves out"
                    + " the scraps the Product already carries, so this is the tenant running out"
                    + " of unsubscribed scraps, not the app refusing a tap. Offered: "
                    + scrapTileDescriptions());
        }
    }

    /** The first checkbox that is neither ticked nor already picked in this pass. */
    private WebElement firstUntickedBox(List<String> alreadyPicked) {
        elementUtils.disableImplicitWait();
        try {
            for (WebElement box : driver.findElements(SCRAP_SHEET_CHECKBOXES)) {
                if (Boolean.parseBoolean(box.getAttribute("checked"))) {
                    continue;
                }
                if (!alreadyPicked.contains(codeForBox(box))) {
                    return box;
                }
            }
            return null;
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /** The scrap a checkbox belongs to, found through the tile that shares its index. */
    private String codeForBox(WebElement box) {
        String index = indexOf(box);
        elementUtils.disableImplicitWait();
        try {
            for (WebElement tile : driver.findElements(SHEET_ITEM_ROWS)) {
                if (indexOf(tile).equals(index)) {
                    String desc = tile.getAttribute("content-desc");
                    return desc == null ? index : scrapCodeOf(desc.trim());
                }
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return index;
    }

    public List<String> selectOneScrap()       { return selectScraps(1); }

    /**
     * "Multiple" is two, not three.
     *
     * This unit's catalogue holds only a handful of scraps, and the sheet leaves out the ones the
     * Product already carries — asking for three could find nothing left to tick and fail on the
     * tenant's data rather than on the app.
     */
    public List<String> selectMultipleScraps() { return selectScraps(2); }

    public void clickSelectScrapsSubmit() {
        tapRequired(SELECT_SCRAPS_SUBMIT, "the Submit button of the Select Scraps sheet");
    }

    // ═══════════════════════════════════════════════════════════
    //  BACKGROUND SETUP — one Product serves the whole feature, so
    //  each scenario puts THAT Product into the state it needs
    //  instead of creating another one.
    // ═══════════════════════════════════════════════════════════

    /** Searches the Product and opens its Scrap Subscription popup. */
    public void openScrapSubscriptionFor(String name) {
        searchRecord(name);
        longPressRecord(name);
        if (!elementUtils.waitForPresence(ACTION_MENUS_SHEET, 8)) {
            throw new IllegalStateException(
                    "Long pressing \"" + name + "\" did not open the Action Menus sheet. On screen: "
                    + visibleMessages());
        }
        clickScrapSubscriptionOption();
        if (!isScrapSubscriptionPopupDisplayed()) {
            throw new IllegalStateException(
                    "The Scrap Subscription popup did not open for \"" + name + "\". On screen: "
                    + visibleMessages());
        }
    }

    /** Leaves the popup and the search behind, whatever state they are in. */
    public void leaveScrapSubscription() {
        if (elementUtils.isPresent(SCRAP_SUB_POPUP)) {
            clickScrapSubscriptionClose();
            waitForScrapSubscriptionPopupClosed(8);
        }
        searchUtils.ensureSearchClosed();
    }

    /**
     * Empties the Product's scrap subscription, saving only when there was something to remove.
     *
     * A freshly created Product opens with an empty popup, so this costs one open and one close
     * the first time it is asked for.
     */
    public void clearScrapSubscription(String name) {
        openScrapSubscriptionFor(name);
        if (subscribedScrapCount() == 0) {
            leaveScrapSubscription();
            return;
        }
        deleteAllScrapsFromSubscription();
        clickScrapSubscriptionSubmit();
        if (!waitForSubscriptionSaved(20)) {
            throw new IllegalStateException(
                    "Background setup: clearing the scrap subscription was not saved, so the"
                    + " scenario would start with scraps it does not expect.");
        }
        searchUtils.ensureSearchClosed();
    }

    /** Makes sure the Product carries at least {@code atLeast} scraps, and says which ones. */
    public List<String> ensureScrapSubscription(String name, int atLeast) {
        openScrapSubscriptionFor(name);
        if (subscribedScrapCount() >= atLeast) {
            List<String> already = subscribedScrapCodes();
            leaveScrapSubscription();
            return already;
        }
        // Counted BEFORE the sheet opens: the sheet covers the popup, and a count taken with it
        // open used to come back as the whole scrap catalogue.
        int missing = atLeast - subscribedScrapCount();
        clickAddScrapsPlus();
        if (!isSelectScrapsBottomSheetDisplayed()) {
            throw new IllegalStateException(
                    "Background setup: the Select Scraps sheet did not open, so the Product cannot"
                    + " be given the scraps the scenario needs.");
        }
        selectScraps(missing);
        clickSelectScrapsSubmit();
        if (!waitForSelectScrapsSheetClosed(10)) {
            throw new IllegalStateException(
                    "Background setup: the Select Scraps sheet stayed open after Submit.");
        }
        List<String> codes = subscribedScrapCodes();
        clickScrapSubscriptionSubmit();
        if (!waitForSubscriptionSaved(20)) {
            throw new IllegalStateException(
                    "Background setup: the scrap subscription was not saved, so the scenario has"
                    + " nothing to work on.");
        }
        searchUtils.ensureSearchClosed();
        return codes;
    }
}
