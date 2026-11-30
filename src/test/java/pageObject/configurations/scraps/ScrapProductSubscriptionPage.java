package pageObject.configurations.scraps;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
import utilities.Locators;

import java.util.ArrayList;
import java.util.List;

public class ScrapProductSubscriptionPage extends ScrapCreatePage {

    public ScrapProductSubscriptionPage(AndroidDriver driver) { super(driver); }

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — ACTION MENUS
    // ═══════════════════════════════════════════════════════════

    protected static final By ACTION_MENUS = Locators.description("Action Menus");

    protected static final By ACTION_MENU_OPTIONS = Locators.idMatching("confBottomSheet_.*");

    protected static final By PRODUCT_SUBSCRIPTION_OPTION =
            Locators.id("confBottomSheet_productSubscription");

    protected static final By ACTION_MENUS_SCRIM = Locators.SCRIM;

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — THE SUBSCRIPTION POPUP
    // ═══════════════════════════════════════════════════════════

    protected static final By SUBS_POPUP = Locators.descriptionStartingWith("Product Subscription");

    protected static final By SUBS_ADD = Locators.id("scrapToProductSubs_addBtn");

    protected static final By SUBS_SUBMIT = Locators.id("scrapToProductSubs_submitBtn");

    protected static final By SUBS_REMOVE_BUTTONS = Locators.idMatching("scrapToProductSubs_removeBtn_.*");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — THE SELECT PRODUCTS SHEET
    // ═══════════════════════════════════════════════════════════

    protected static final By SHEET_TITLE = Locators.descriptionStartingWith("Select Products");

    protected static final By SHEET_SEARCH = Locators.id("scrapProductSheet_searchField");

    protected static final By SHEET_SELECT_ALL = Locators.id("scrapProductSheet_selectAllBtn");

    protected static final By SHEET_CLEAR = Locators.SHEET_CLEAR;

    protected static final By SHEET_TILES = Locators.idMatching("scrapProductSheet_productTile_.*");

    protected static final By SHEET_SUBMIT = Locators.id("scrapProductSheet_submitBtn");

    protected static final By SHEET_DISMISS = Locators.SCRIM_DISMISS;

    // ═══════════════════════════════════════════════════════════
    //  THE ACTION MENUS SHEET
    // ═══════════════════════════════════════════════════════════

    public boolean isActionMenusDisplayed() { return elementUtils.waitForPresence(ACTION_MENUS, 10); }

    public boolean isActionMenusClosed()    { return elementUtils.waitForAbsence(ACTION_MENUS, 10); }

    public boolean isProductSubscriptionOptionVisible() {
        return elementUtils.waitForPresence(PRODUCT_SUBSCRIPTION_OPTION, 8);
    }

    public int actionMenuOptionCount() { return countOf(ACTION_MENU_OPTIONS); }

    public void clickProductSubscriptionOption() {
        tapRequired(PRODUCT_SUBSCRIPTION_OPTION, "the Product Subscription option");
        if (!isSubscriptionPopupDisplayed()) {
            throw new IllegalStateException(
                    "The Product Subscription popup did not open. On screen: " + visibleMessages());
        }
    }

    public void dismissActionMenus() {
        if (!elementUtils.isPresent(ACTION_MENUS_SCRIM)) {
            throw new IllegalStateException(
                    "The Action Menus sheet carries no Scrim to dismiss it. On screen: " + visibleMessages());
        }
        Dimension screen = screenSize();
        tapAtRealistic(screen.getWidth() / 2, (int) (screen.getHeight() * 0.10));
        if (!isActionMenusClosed()) {
            throw new IllegalStateException("The Action Menus sheet is still open after the Scrim was tapped.");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  THE SUBSCRIPTION POPUP
    // ═══════════════════════════════════════════════════════════

    public void openSubscriptionFor(String scrapName) {
        if (findRecord(scrapName) == null) {
            throw new NoSuchElementException("No Scrap named \"" + scrapName
                    + "\" to open a subscription for. " + lookupReport(scrapName));
        }
        longPressRow(scrapName);
        if (!isActionMenusDisplayed()) {
            throw new IllegalStateException("A long press on \"" + scrapName
                    + "\" raised no Action Menus sheet. On screen: " + visibleMessages());
        }
        clickProductSubscriptionOption();
    }

    /** Puts the Scrap back to no subscribed products, so a count in a scenario means something. */
    public void clearSubscriptionsFor(String scrapName) {
        openSubscriptionFor(scrapName);
        if (subscribedRowCount() == 0) {
            closeSubscriptionPopup();
            elementUtils.waitForAbsence(SUBS_ADD, 12);
            closeSearch();
            return;
        }
        removeEveryProduct();
        clickSubscriptionSubmit();
        if (!waitForSubscriptionSaved()) {
            throw new IllegalStateException(
                    "Clearing the subscription did not save. On screen: " + visibleMessages());
        }
        closeSearch();
    }

    public boolean isSubscriptionPopupDisplayed() {
        return elementUtils.waitForPresence(SUBS_POPUP, 10)
            && elementUtils.waitForPresence(SUBS_ADD, 25);
    }

    public boolean isSubscriptionPopupClosed() { return elementUtils.waitForAbsence(SUBS_ADD, 12); }

    public boolean isSubscriptionPopupStillOpen() { return elementUtils.waitForPresence(SUBS_ADD, 5); }

    public boolean isAddProductButtonVisible() { return elementUtils.isPresent(SUBS_ADD); }

    public boolean isSubscriptionSubmitVisible() { return elementUtils.isPresent(SUBS_SUBMIT); }

    public boolean isSubscriptionCloseVisible() { return elementUtils.isPresent(CLOSE_X); }

    public String headerText() { return readNode(SUBS_POPUP, "the Product Subscription header"); }

    public String headerNote() {
        for (String line : headerText().split("\n")) {
            if (line.startsWith("Note:")) {
                return line.trim();
            }
        }
        throw new IllegalStateException("The Product Subscription header carries no note: \""
                + headerText().replace("\n", " / ") + "\"");
    }

    public int subscribedCount() {
        for (String line : headerText().split("\n")) {
            if (line.trim().matches("[0-9]+")) {
                return Integer.parseInt(line.trim());
            }
        }
        throw new IllegalStateException("The Product Subscription header carries no count: \""
                + headerText().replace("\n", " / ") + "\"");
    }

    public int settledSubscribedCount(int expected) {
        int count = subscribedCount();
        if (count == expected) {
            return count;
        }
        Integer settled = elementUtils.waitForValue("Product Subscription count " + expected, 12,
                this::subscribedCount, n -> n == expected);
        return settled != null ? settled : count;
    }

    private List<WebElement> removeButtons() {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(SUBS_REMOVE_BUTTONS);
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    public int subscribedRowCount() { return removeButtons().size(); }

    public List<String> subscribedProductCodes() {
        List<String> codes = new ArrayList<>();
        for (WebElement button : removeButtons()) {
            String id = attribute(button, "resource-id");
            codes.add(id.substring(id.lastIndexOf('_') + 1));
        }
        return codes;
    }

    public boolean isProductSubscribed(String code) {
        return subscribedProductCodes().contains(code);
    }

    public int timesSubscribed(String code) {
        int found = 0;
        for (String subscribed : subscribedProductCodes()) {
            if (subscribed.equals(code)) {
                found++;
            }
        }
        return found;
    }

    public boolean doesEveryRowCarryARemoveButton() {
        return subscribedRowCount() == subscribedCount();
    }

    public boolean doesEveryCodeStartWithPsa() {
        for (String code : subscribedProductCodes()) {
            if (!code.startsWith("PSA")) {
                return false;
            }
        }
        return !subscribedProductCodes().isEmpty();
    }

    public String codeOnRow(int index) {
        List<String> codes = subscribedProductCodes();
        if (codes.size() <= index) {
            throw new NoSuchElementException("The popup lists " + codes.size()
                    + " product(s), so row " + index + " does not exist.");
        }
        return codes.get(index);
    }

    /**
     * The count is the only thing the display gets right after a removal: the popup takes a
     * DIFFERENT row off the screen (SCRAP_DEFECTS item 8), though the save is correct. So this
     * proves the count fell by one and leaves identity to be checked after the submit.
     */
    public void removeProduct(String code) {
        By button = Locators.id("scrapToProductSubs_removeBtn_" + code);
        int before = subscribedCount();
        tapRequired(button, "the remove button for " + code);
        if (settledSubscribedCount(before - 1) != before - 1) {
            throw new IllegalStateException("Removing " + code + " left the count at "
                    + subscribedCount() + " instead of " + (before - 1) + ".");
        }
    }

    public void removeProductOnRow(int index) { removeProduct(codeOnRow(index)); }

    public void removeProductOnRowMultipleTimes(int index) {
        By button = Locators.id("scrapToProductSubs_removeBtn_" + codeOnRow(index));
        WebElement element = elementUtils.waitForFirst(button, 10);
        if (element == null) {
            throw new NoSuchElementException("No remove button on row " + index + ".");
        }
        Point at = element.getLocation();
        Dimension box = element.getSize();
        for (int i = 0; i < 3; i++) {
            tapAt(at.getX() + box.getWidth() / 2, at.getY() + box.getHeight() / 2);
        }
    }

    public void removeEveryProduct() {
        int toRemove = subscribedCount();
        if (toRemove > MOST_A_SCENARIO_MAY_SUBSCRIBE) {
            throw new IllegalStateException("This Scrap holds " + toRemove
                    + " subscribed products; removing them one at a time would not finish."
                    + " Something subscribed far more than a scenario should.");
        }
        while (subscribedRowCount() > 0) {
            removeProduct(subscribedProductCodes().get(0));
        }
    }

    public void clickAddProduct() {
        tapRequired(SUBS_ADD, "the \"+\" add product button");
        if (!isSheetDisplayed()) {
            throw new IllegalStateException(
                    "The Select Products sheet did not open. On screen: " + visibleMessages());
        }
    }

    public void clickAddProductMultipleTimes() {
        WebElement add = elementUtils.waitForFirst(SUBS_ADD, 10);
        if (add == null) {
            throw new NoSuchElementException("No \"+\" button in the Product Subscription popup.");
        }
        Point at = add.getLocation();
        Dimension box = add.getSize();
        for (int i = 0; i < 3; i++) {
            tapAt(at.getX() + box.getWidth() / 2, at.getY() + box.getHeight() / 2);
        }
    }

    public int openSheetCount() { return countOf(SHEET_SUBMIT); }

    public void clickSubscriptionSubmit() {
        WebElement submit = elementUtils.waitForFirst(SUBS_SUBMIT, 10);
        if (submit == null) {
            throw new NoSuchElementException(
                    "No Submit button in the Product Subscription popup, so the subscription was"
                    + " never submitted. On screen: " + visibleMessages());
        }
        org.openqa.selenium.Point painted = findPaintedActionBar();
        if (painted != null) {
            tapAt(painted.getX(), painted.getY());
            if (elementUtils.waitForAbsence(SUBS_SUBMIT, 6)) {
                return;
            }
        }
        tapElementRealistic(submit);
    }

    public void clickSubscriptionSubmitMultipleTimes() {
        clickSubscriptionSubmit();
        for (int i = 0; i < 2; i++) {
            WebElement submit = elementUtils.firstOrNull(SUBS_SUBMIT);
            if (submit == null) {
                return;
            }
            org.openqa.selenium.Point painted = findPaintedActionBar();
            if (painted == null) {
                tapElementRealistic(submit);
            } else {
                tapAt(painted.getX(), painted.getY());
            }
        }
    }

    public boolean waitForSubscriptionSaved() {
        return elementUtils.waitForAbsence(SUBS_ADD, 20)
            && elementUtils.waitForPresence(LIST_SCREEN, 10);
    }

    public void closeSubscriptionPopup() { tapRequired(CLOSE_X, "the popup's close X"); }

    // ═══════════════════════════════════════════════════════════
    //  THE SELECT PRODUCTS SHEET
    // ═══════════════════════════════════════════════════════════

    public boolean isSheetDisplayed() {
        return elementUtils.waitForPresence(SHEET_TITLE, 10)
            && elementUtils.waitForPresence(SHEET_SUBMIT, 20);
    }

    public boolean isSheetClosed() { return elementUtils.waitForAbsence(SHEET_SUBMIT, 12); }

    public boolean isSheetSearchVisible()    { return elementUtils.isPresent(SHEET_SEARCH); }

    public boolean isSelectAllVisible()      { return elementUtils.isPresent(SHEET_SELECT_ALL); }

    public boolean isClearVisible()          { return elementUtils.isPresent(SHEET_CLEAR); }

    public boolean isSheetSubmitVisible()    { return elementUtils.isPresent(SHEET_SUBMIT); }

    public String sheetTitle() { return readNode(SHEET_TITLE, "the Select Products title"); }

    public String sheetSelectionLine() {
        String[] lines = sheetTitle().split("\n");
        return lines.length > 1 ? lines[1].trim() : "";
    }

    public boolean isNothingTicked() { return sheetSelectionLine().isEmpty(); }

    private List<WebElement> tiles() {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(SHEET_TILES);
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    public int tileCount() { return tiles().size(); }

    public List<String> offeredProducts() {
        List<String> offered = new ArrayList<>();
        for (WebElement tile : tiles()) {
            offered.add(attribute(tile, "content-desc"));
        }
        return offered;
    }

    public List<String> offeredProductCodes() {
        List<String> codes = new ArrayList<>();
        for (String desc : offeredProducts()) {
            codes.add(codeFromTile(desc));
        }
        return codes;
    }

    public String codeFromTile(String tileDescription) {
        String first = tileDescription.split("\n")[0].trim();
        return first.startsWith("#") ? first.substring(1) : first;
    }

    public String nameFromTile(String tileDescription) {
        String[] lines = tileDescription.split("\n");
        return lines.length > 1 ? lines[1].trim() : "";
    }

    public boolean isProductOffered(String code) { return offeredProductCodes().contains(code); }

    public List<String> tickProducts(int howMany) {
        List<WebElement> available = tiles();
        if (available.size() < howMany) {
            throw new IllegalStateException("The sheet offers " + available.size()
                    + " product(s), so " + howMany + " cannot be ticked. It offers: " + offeredProducts());
        }
        List<String> ticked = new ArrayList<>();
        for (int i = 0; i < howMany; i++) {
            WebElement tile = tiles().get(i);
            String code = codeFromTile(attribute(tile, "content-desc"));
            tapElementRealistic(tile);
            ticked.add(code);
        }
        if (!sheetSelectionLine().startsWith(String.valueOf(howMany))) {
            throw new IllegalStateException("Ticked " + howMany + " product(s) but the sheet title reads \""
                    + sheetTitle().replace("\n", " / ") + "\".");
        }
        return ticked;
    }

    public void tickProduct(String code) {
        for (WebElement tile : tiles()) {
            if (codeFromTile(attribute(tile, "content-desc")).equals(code)) {
                tapElementRealistic(tile);
                return;
            }
        }
        throw new NoSuchElementException("The sheet offers no product " + code
                + ". It offers: " + offeredProductCodes());
    }

    public int clickSelectAll() {
        int rendered = tileCount();
        tapRequired(SHEET_SELECT_ALL, "the Select All button");
        int selected = selectedCount();
        if (selected == 0 || selected < rendered) {
            throw new IllegalStateException("Select All was tapped with " + rendered
                    + " tile(s) rendered but the sheet title reads \""
                    + sheetTitle().replace("\n", " / ") + "\".");
        }
        return selected;
    }

    public int selectedCount() {
        String line = sheetSelectionLine();
        if (line.isEmpty()) {
            return 0;
        }
        String first = line.split(" ")[0];
        return first.matches("[0-9]+") ? Integer.parseInt(first) : 0;
    }

    public void clickClear() {
        tapRequired(SHEET_CLEAR, "the Clear button");
        if (!isNothingTicked()) {
            throw new IllegalStateException("Clear was tapped but the sheet title still reads \""
                    + sheetTitle().replace("\n", " / ") + "\".");
        }
    }

    public void searchSheet(String text) {
        keyboardUtils.dismissKeyboardWithoutBack();
        WebElement field = elementUtils.waitForFirst(SHEET_SEARCH, 10);
        if (field == null) {
            throw new NoSuchElementException(
                    "No search field on the Select Products sheet. On screen: " + visibleMessages());
        }
        tapElementRealistic(field);
        field.clear();
        field.sendKeys(text);
        keyboardUtils.dismissKeyboardWithoutBack();
    }

    public void clearSheetSearch() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            // An open keyboard takes nodes out of the tree, so put it away before looking.
            keyboardUtils.dismissKeyboardWithoutBack();
            WebElement field = elementUtils.waitForFirst(SHEET_SEARCH, 10);
            if (field == null) {
                continue;
            }
            tapElementRealistic(field);
            field.clear();
            if (!attribute(field, "text").isEmpty()) {
                backspaceOutOf(field);
            }
            keyboardUtils.dismissKeyboardWithoutBack();
            if (sheetSearchText().isEmpty() && waitForTiles()) {
                return;
            }
        }
        if (elementUtils.firstOrNull(SHEET_SEARCH) == null) {
            throw new NoSuchElementException(
                    "The Select Products sheet shows no search field to clear. On screen: "
                    + visibleMessages());
        }
        throw new IllegalStateException("The Select Products search still holds \""
                + sheetSearchText() + "\" and the sheet offers " + tileCount()
                + " product(s) after three attempts to clear it.");
    }

    public String sheetSearchText() {
        WebElement field = elementUtils.firstOrNull(SHEET_SEARCH);
        return field == null ? "" : attribute(field, "text");
    }

    private boolean waitForTiles() {
        return elementUtils.waitUntilTrue("Select Products sheet tiles", 10, () -> tileCount() > 0);
    }

    private void backspaceOutOf(WebElement field) {
        int left = attribute(field, "text").length();
        for (int i = 0; i < left + 2; i++) {
            driver.pressKey(new io.appium.java_client.android.nativekey.KeyEvent(
                    io.appium.java_client.android.nativekey.AndroidKey.DEL));
        }
    }

    /** No scenario means to subscribe the whole catalogue; a big selection means a search
     *  that was meant to narrow the sheet did not, and submitting would wreck the tenant data. */
    private static final int MOST_A_SCENARIO_MAY_SUBSCRIBE = 25;

    public void clickSheetSubmit() {
        int selected = selectedCount();
        if (selected > MOST_A_SCENARIO_MAY_SUBSCRIBE) {
            throw new IllegalStateException("Refusing to submit " + selected
                    + " products: no scenario subscribes more than " + MOST_A_SCENARIO_MAY_SUBSCRIBE
                    + ", so the sheet was not narrowed as the scenario intended.");
        }
        keyboardUtils.hideKeyboardOnly();
        tapRequired(SHEET_SUBMIT, "the sheet's Submit button");
        if (!isSheetClosed()) {
            throw new IllegalStateException("The Select Products sheet stayed open after Submit.");
        }
    }

    /** With nothing ticked the sheet's Submit does nothing and the sheet stays up, by design. */
    public void clickSheetSubmitWithNothingTicked() {
        if (selectedCount() != 0) {
            throw new IllegalStateException("Something is ticked: the sheet title reads \""
                    + sheetTitle().replace("\n", " / ") + "\".");
        }
        keyboardUtils.hideKeyboardOnly();
        tapRequired(SHEET_SUBMIT, "the sheet's Submit button");
    }

    public boolean isSheetStillOpen() { return elementUtils.waitForPresence(SHEET_SUBMIT, 6); }

    public void dismissSheet() {
        if (!elementUtils.isPresent(SHEET_DISMISS)) {
            throw new IllegalStateException(
                    "The Select Products sheet carries no Dismiss barrier. On screen: " + visibleMessages());
        }
        Dimension screen = screenSize();
        tapAtRealistic(screen.getWidth() / 2, (int) (screen.getHeight() * 0.10));
        if (!isSheetClosed()) {
            throw new IllegalStateException("The Select Products sheet is still open after the barrier was tapped.");
        }
    }
}
