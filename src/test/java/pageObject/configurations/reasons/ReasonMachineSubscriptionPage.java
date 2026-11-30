package pageObject.configurations.reasons;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import utilities.Locators;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ReasonMachineSubscriptionPage extends ReasonViewPage {

    public ReasonMachineSubscriptionPage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS
    // ═══════════════════════════════════════════════════════════

    protected static final By ACTION_MENUS        = Locators.descriptionContaining("Action Menus");
    protected static final By SUBSCRIPTION_OPTION = Locators.id("confBottomSheet_machineSubscription");
    protected static final By ACTION_MENUS_SCRIM  = Locators.SCRIM;

    protected static final By SUBSCRIPTION_POPUP = AppiumBy.accessibilityId("Machine Subscription");
    protected static final By ADD_MACHINES       = AppiumBy.accessibilityId("Add Machines");
    protected static final By POPUP_ADD          = Locators.id("machinePopup_addBtn");
    protected static final By POPUP_SUBMIT       = Locators.id("machinePopup_submitBtn");
    protected static final By REMOVE_BUTTONS     = Locators.idMatching("machinePopup_removeBtn_.+");
    protected static final By SUBSCRIBED_ROWS    = Locators.descriptionMatching("#MCA[0-9]+\n(.|\n)+");

    protected static final By SHEET_TITLE      = Locators.descriptionStartingWith("Select Machines");
    protected static final By SHEET_SEARCH     = Locators.id("alarmBottomSheet_searchField");
    protected static final By SHEET_SELECT_ALL = Locators.id("alarmBottomSheet_selectAllBtn");
    protected static final By SHEET_SUBMIT     = Locators.id("alarmBottomSheet_submitBtn");
    protected static final By SHEET_TILES      = Locators.idMatching("alarmBottomSheet_machineItem_[0-9]+");

    private static final Pattern SELECTED = Pattern.compile("([0-9]+) selected");

    // ═══════════════════════════════════════════════════════════
    //  ACTION MENUS
    // ═══════════════════════════════════════════════════════════

    public void longPressRecord(String name, String id) {
        longPress(requiredRow(name, id));
        if (!elementUtils.waitForPresence(ACTION_MENUS, 8)) {
            throw new IllegalStateException("Long pressing Reason '" + name + "' opened no Action Menus. On screen: " + labelsOnScreen());
        }
    }

    public void longPressPendingRow(String name, String id) {
        longPress(requiredPendingRow(name, id));
    }

    public boolean isActionMenusDisplayed() { return elementUtils.waitForPresence(ACTION_MENUS, 5); }

    public boolean isSubscriptionOptionShown() { return elementUtils.waitForPresence(SUBSCRIPTION_OPTION, 5); }

    public String subscriptionOptionLabel() {
        return attr(required(SUBSCRIPTION_OPTION, "the Machine Subscription option", 5), "content-desc");
    }

    public void clickSubscriptionOption() {
        tapRealistic(SUBSCRIPTION_OPTION, "the Machine Subscription option", 5);
        if (!elementUtils.waitForPresence(POPUP_SUBMIT, 10)) {
            throw new IllegalStateException("The Machine Subscription popup did not open. On screen: " + labelsOnScreen());
        }
        waitForPopupContent();
    }

    public void dismissActionMenus() {
        tapAt(screenSize().getWidth() / 2, (int) (screenSize().getHeight() * 0.12));
        if (!elementUtils.waitForAbsence(ACTION_MENUS, 6)) {
            throw new IllegalStateException("Action Menus stayed open after a tap on its scrim");
        }
    }

    public boolean waitForActionMenusClosed(int timeoutSecs) { return elementUtils.waitForAbsence(ACTION_MENUS, timeoutSecs); }

    // ═══════════════════════════════════════════════════════════
    //  THE SUBSCRIPTION POPUP
    // ═══════════════════════════════════════════════════════════

    public boolean isSubscriptionPopupDisplayed() { return elementUtils.waitForPresence(POPUP_SUBMIT, 10); }

    public boolean waitForSubscriptionPopupClosed(int timeoutSecs) {
        return poll(timeoutSecs, () -> findAll(POPUP_SUBMIT).isEmpty() && findAll(SUBSCRIPTION_POPUP).isEmpty(), Boolean::booleanValue);
    }

    private void waitForPopupContent() {
        if (!poll(10, () -> !findAll(ADD_MACHINES).isEmpty() && (!findAll(NO_RESULTS).isEmpty() || !findAll(REMOVE_BUTTONS).isEmpty()),
                Boolean::booleanValue)) {
            throw new IllegalStateException("The Machine Subscription popup never listed its machines. On screen: " + labelsOnScreen());
        }
    }

    public boolean isPopupTextShown(String text) {
        return elementUtils.waitForPresence(AppiumBy.accessibilityId(text), 5);
    }

    public boolean isPopupAddShown()    { return elementUtils.waitForPresence(POPUP_ADD, 5); }

    public boolean isPopupSubmitShown() { return elementUtils.waitForPresence(POPUP_SUBMIT, 5); }

    public boolean isPopupCloseShown()  { return elementUtils.waitForPresence(CLOSE_BTN, 5); }

    public int addMachinesCount() {
        Rectangle label = required(ADD_MACHINES, "the Add Machines label", 5).getRect();
        for (WebElement badge : findAll(COUNT_BADGES)) {
            Rectangle b = badge.getRect();
            int middle = b.getY() + b.getHeight() / 2;
            if (middle >= label.getY() && middle <= label.getY() + label.getHeight()) {
                return Integer.parseInt(attr(badge, "content-desc").trim());
            }
        }
        throw new NoSuchElementException("No count beside Add Machines. On screen: " + labelsOnScreen());
    }

    public int waitForAddMachinesCount(int expected, int timeoutSecs) {
        return poll(timeoutSecs, this::addMachinesCount, n -> n == expected);
    }

    public List<String> subscribedRows() {
        List<String> rows = new ArrayList<>();
        for (WebElement row : findAll(SUBSCRIBED_ROWS)) {
            try {
                rows.add(attr(row, "content-desc").replace("\n", " / "));
            } catch (Exception rebuilt) {
                return poll(3, this::subscribedRows, r -> true);
            }
        }
        return rows;
    }

    public List<String> subscribedNames() {
        List<String> names = new ArrayList<>();
        for (String row : subscribedRows()) names.add(row.substring(row.indexOf(" / ") + 3));
        return names;
    }

    public List<String> removeButtonCodes() {
        List<String> codes = new ArrayList<>();
        for (WebElement remove : findAll(REMOVE_BUTTONS)) {
            String id = attr(remove, "resource-id");
            codes.add("#" + id.substring(id.lastIndexOf("removeBtn_") + "removeBtn_".length()));
        }
        return codes;
    }

    public boolean isEmptyStateShown() {
        return elementUtils.waitForPresence(NO_RESULTS, 5) && findAll(REMOVE_BUTTONS).isEmpty();
    }

    private void tapInPopup(By control, String what, BooleanSupplier effect) {
        Point painted = findPaintedActionBar();
        WebElement submit = elementUtils.firstOrNull(POPUP_SUBMIT);
        int gap = 0;
        if (painted != null && submit != null) {
            Rectangle box = submit.getRect();
            gap = painted.getY() - (box.getY() + box.getHeight() / 2);
        }
        for (int shift : gap == 0 ? new int[] {0} : new int[] {0, -gap, gap}) {
            Rectangle box = required(control, what, 8).getRect();
            tapAtRealistic(box.getX() + box.getWidth() / 2, box.getY() + box.getHeight() / 2 + shift);
            if (poll(3, effect::getAsBoolean, Boolean::booleanValue)) return;
        }
        throw new IllegalStateException(what + " had no effect. On screen: " + labelsOnScreen());
    }

    public void clickPopupAdd() {
        tapInPopup(POPUP_ADD, "The \"+\" on Machine Subscription", () -> !findAll(SHEET_TITLE).isEmpty());
        waitForTiles(1);
    }

    public void clickPopupSubmit() {
        Point painted = findPaintedActionBar();
        if (painted == null) throw new IllegalStateException("No painted Submit bar on Machine Subscription. On screen: " + labelsOnScreen());
        tapAtRealistic(painted.getX(), painted.getY());
    }

    public void clickPopupSubmitMultipleTimes() {
        Point painted = findPaintedActionBar();
        if (painted == null) throw new IllegalStateException("No painted Submit bar on Machine Subscription. On screen: " + labelsOnScreen());
        for (int i = 0; i < 3; i++) tapAt(painted.getX(), painted.getY());
    }

    public void clickPopupClose() {
        tapInPopup(CLOSE_BTN, "The close X on Machine Subscription",
                () -> !findAll(EXIT_ALERT).isEmpty() || findAll(POPUP_SUBMIT).isEmpty());
    }

    public void removeMachine(String code) {
        By remove = Locators.id("machinePopup_removeBtn_" + code.replace("#", ""));
        int before = removeButtonCodes().size();
        tapInPopup(remove, "Remove on " + code, () -> removeButtonCodes().size() < before);
    }

    public String firstSubscribedCode() {
        List<String> codes = removeButtonCodes();
        if (codes.isEmpty()) throw new NoSuchElementException("No machine is subscribed in the popup");
        return codes.get(0);
    }

    public void removeAllMachines() {
        for (int guard = 0; guard < 50 && !removeButtonCodes().isEmpty(); guard++) removeMachine(removeButtonCodes().get(0));
        if (!removeButtonCodes().isEmpty()) throw new IllegalStateException("Machines left after removing all: " + removeButtonCodes());
    }

    // ═══════════════════════════════════════════════════════════
    //  THE SELECT MACHINES SHEET
    // ═══════════════════════════════════════════════════════════

    public boolean isSheetDisplayed() { return elementUtils.waitForPresence(SHEET_TITLE, 8); }

    public boolean waitForSheetClosed(int timeoutSecs) { return elementUtils.waitForAbsence(SHEET_TITLE, timeoutSecs); }

    public String sheetTitle() {
        return attr(required(SHEET_TITLE, "the Select Machines title", 5), "content-desc").replace("\n", " / ");
    }

    public int selectedCount() {
        Matcher m = SELECTED.matcher(sheetTitle());
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }

    public int waitForSelectedCount(int expected, int timeoutSecs) {
        return poll(timeoutSecs, this::selectedCount, n -> n == expected);
    }

    public String sheetSearchHint() {
        return attr(required(SHEET_SEARCH, "the Select Machines search field", 5), "hint");
    }

    public boolean isSelectAllShown() { return elementUtils.waitForPresence(SHEET_SELECT_ALL, 5); }

    public String selectAllLabel() {
        WebElement wrapper = required(SHEET_SELECT_ALL, "the Select All control", 5);
        String own = attr(wrapper, "content-desc");
        if (!own.isEmpty()) return own;
        for (WebElement child : wrapper.findElements(By.className("android.widget.Button"))) {
            String label = attr(child, "content-desc");
            if (!label.isEmpty()) return label;
        }
        for (String label : List.of("Deselect All", "Select All")) {
            if (!findAll(AppiumBy.accessibilityId(label)).isEmpty()) return label;
        }
        throw new NoSuchElementException("The Select All control shows no label");
    }

    public String waitForSelectAllLabel(String expected, int timeoutSecs) {
        return poll(timeoutSecs, this::selectAllLabel, expected::equals);
    }

    public void clickSelectAll() {
        int before = selectedCount();
        tapRealistic(SHEET_SELECT_ALL, "the Select All control", 5);
        if (poll(4, this::selectedCount, n -> n != before) == before) {
            throw new IllegalStateException("Select All left the selection at " + before);
        }
    }

    public boolean isClearShown() { return elementUtils.waitForPresence(SHEET_CLEAR, 3); }

    public boolean isClearShownNow() { return !findAll(SHEET_CLEAR).isEmpty(); }

    public void clickClear() {
        tapRealistic(SHEET_CLEAR, "Clear on the Select Machines sheet", 5);
    }

    public boolean isSheetSubmitShown() { return elementUtils.waitForPresence(SHEET_SUBMIT, 5); }

    public boolean isSheetSubmitEnabled() {
        WebElement submit = required(SHEET_SUBMIT, "the sheet's Submit", 5);
        return submit.isEnabled();
    }

    public void clickSheetSubmit() {
        tapRealistic(SHEET_SUBMIT, "the sheet's Submit", 5);
    }

    public void dismissSheet() {
        Rectangle title = required(SHEET_TITLE, "the Select Machines title", 5).getRect();
        tapAt(screenSize().getWidth() / 2, Math.max(statusBarHeight() + 40, title.getY() - 120));
        if (!waitForSheetClosed(6)) throw new IllegalStateException("The Select Machines sheet stayed open after a tap above it");
    }

    private List<WebElement> tiles() { return findAll(SHEET_TILES); }

    public List<String> tileNames() {
        List<String> names = new ArrayList<>();
        for (WebElement tile : tiles()) {
            try {
                names.add(nameBelowCode(attr(tile, "content-desc")));
            } catch (Exception rebuilt) {
                return poll(3, this::tileNames, n -> true);
            }
        }
        return names;
    }

    public List<String> waitForTileNames(java.util.function.Predicate<List<String>> done, int timeoutSecs) {
        return poll(timeoutSecs, this::tileNames, done);
    }

    private void waitForTiles(int wanted) {
        int shown = this.<Integer>poll(8, () -> tiles().size(), n -> n >= wanted);
        if (shown < wanted) {
            throw new IllegalStateException("The Select Machines sheet offers fewer than " + wanted + " machine(s). Offered: " + tileNames());
        }
    }

    private WebElement checkbox(WebElement tile) {
        String id = attr(tile, "resource-id").replace("machineItem", "machineCheckbox");
        return required(Locators.id(id.substring(id.indexOf("alarmBottomSheet_"))), "the checkbox of '" + nameBelowCode(attr(tile, "content-desc")) + "'", 5);
    }

    public boolean isTicked(String name) {
        for (WebElement tile : tiles()) {
            if (name.equals(nameBelowCode(attr(tile, "content-desc")))) return "true".equals(attr(checkbox(tile), "checked"));
        }
        throw new NoSuchElementException("Machine '" + name + "' is not on the Select Machines sheet. Offered: " + tileNames());
    }

    public List<String> tickedNames() {
        List<String> names = new ArrayList<>();
        for (WebElement tile : tiles()) {
            if ("true".equals(attr(checkbox(tile), "checked"))) names.add(nameBelowCode(attr(tile, "content-desc")));
        }
        return names;
    }

    public List<String> tickMachines(int count) {
        waitForTiles(count);
        List<String> picked = new ArrayList<>();
        for (WebElement tile : tiles()) {
            if (picked.size() == count) break;
            String name = nameBelowCode(attr(tile, "content-desc"));
            if ("true".equals(attr(checkbox(tile), "checked"))) continue;
            int before = selectedCount();
            tapElementRealistic(checkbox(tile));
            if (poll(4, this::selectedCount, n -> n == before + 1) != before + 1) {
                throw new IllegalStateException("Ticking '" + name + "' left the sheet at " + selectedCount() + " selected");
            }
            picked.add(name);
        }
        if (picked.size() < count) throw new IllegalStateException("Only " + picked.size() + " machine(s) could be ticked. Offered: " + tileNames());
        return picked;
    }

    public void searchSheet(String text) {
        WebElement field = required(SHEET_SEARCH, "the Select Machines search field", 5);
        tapElementRealistic(field);
        field.clear();
        field.sendKeys(text);
        closeKeyboard();
    }

    public void clearSheetSearch() {
        WebElement field = required(SHEET_SEARCH, "the Select Machines search field", 5);
        keyboardUtils.clearField(field);
        closeKeyboard();
        String left = attr(required(SHEET_SEARCH, "the Select Machines search field", 5), "text");
        if (!left.isEmpty() && !left.equals(sheetSearchHint())) {
            throw new IllegalStateException("The machine search still reads '" + left + "' after being cleared");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  COMPOSITE — SETUP
    // ═══════════════════════════════════════════════════════════

    public void openSubscriptionFor(String name, String id) {
        searchFor(name);
        longPressRecord(name, id);
        clickSubscriptionOption();
    }

    public void leaveSubscription() {
        if (findAll(POPUP_SUBMIT).isEmpty()) return;
        if (!findAll(SHEET_TITLE).isEmpty()) dismissSheet();
        clickPopupClose();
        if (isExitAlertPresentNow()) confirmExit();
        if (!waitForSubscriptionPopupClosed(8)) throw new IllegalStateException("Machine Subscription stayed open after its close X");
    }

    public void clearSubscription(String name, String id) {
        openSubscriptionFor(name, id);
        if (removeButtonCodes().isEmpty()) {
            leaveSubscription();
            closeSearch();
            return;
        }
        removeAllMachines();
        clickPopupSubmit();
        if (!waitForSubscriptionPopupClosed(15)) {
            throw new IllegalStateException("Setup: emptying the Machine Subscription was not saved. On screen: " + labelsOnScreen());
        }
        closeSearch();
    }

    public List<String> subscribeMachines(String name, String id, int count) {
        clearSubscription(name, id);
        openSubscriptionFor(name, id);
        clickPopupAdd();
        tickMachines(count);
        clickSheetSubmit();
        if (!waitForSheetClosed(8)) throw new IllegalStateException("Setup: the Select Machines sheet stayed open after Submit");
        if (waitForAddMachinesCount(count, 8) != count) {
            throw new IllegalStateException("Setup: the popup lists " + addMachinesCount() + " machine(s), not " + count);
        }
        List<String> rows = subscribedRows();
        clickPopupSubmit();
        if (!waitForSubscriptionPopupClosed(15)) {
            throw new IllegalStateException("Setup: the Machine Subscription was not saved. On screen: " + labelsOnScreen());
        }
        closeSearch();
        return rows;
    }
}
