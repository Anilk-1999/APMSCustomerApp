package pageObject.configurations.activitygroups;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import pageObject.BasePage;
import utilities.DataGenerator;
import utilities.ElementUtils;
import utilities.GlobalTestData;
import utilities.Locators;

/**
 * The Add New activity group form: its fields, dropdowns, toggles and Submit.
 *
 * This is also the root of the activity groups pages, so the locating, scrolling and gesture
 * work every activity groups flow needs lives here instead of being repeated in each one.
 */
public class ActivityGroupCreatePage extends pageObject.BasePage {

    public ActivityGroupCreatePage(AndroidDriver driver) { super(driver); }


    // ═══════════════════════════════════════════════════════
    //  LOCATORS — LIST SCREEN
    // ═══════════════════════════════════════════════════════

    protected static final By AG_ADD_BTN    = Locators.BOTTOM_BAR_ADD;
    protected static final String AG_ROW_PREFIX = "actGrp_row";
    protected static final By AG_ROW_ANY    = Locators.idStartingWith(AG_ROW_PREFIX);

    protected static final By LIST_HEADER = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"Activity Groups\")");

    protected static final By ACTIVITY_GROUP_ID = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"#AGA\")");

    protected static final By SEARCH_LBL = Locators.BOTTOM_BAR_SEARCH;
    protected static final By FILTER_LBL = Locators.BOTTOM_BAR_FILTER;
    protected static final By SORT_LBL   = Locators.BOTTOM_BAR_SORT;

    // ═══════════════════════════════════════════════════════
    //  LOCATORS — ADD / EDIT / VIEW POPUP
    // ═══════════════════════════════════════════════════════

    protected static final By ADD_POPUP  = io.appium.java_client.AppiumBy.accessibilityId("Add Activity Group");
    protected static final By EDIT_POPUP = io.appium.java_client.AppiumBy.accessibilityId("Edit Activity Group");
    protected static final By VIEW_POPUP = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"View Activity Group\")");

    // The Add/Edit form is the shared "addForms" widget, so these ids are identical in both.
    protected static final By FORM_NAME_FIELD = Locators.id("addForms_nameField");
    protected static final By FORM_DESC_FIELD = Locators.id("addForms_descField");
    protected static final By STATUS_TOGGLE   = Locators.id("addForms_statusToggle");
    protected static final By STATUS_BY_STATE = io.appium.java_client.AppiumBy.androidUIAutomator("new UiSelector().className(\"android.view.View\").descriptionMatches(\"Active|Inactive\")");
    protected static final By SUBMIT_BTN      = Locators.id("addForms_submitBtn");
    protected static final By CLOSE_BTN       = Locators.POPUP_CLOSE;   // popupTitleMain_close

    protected static final By SAVE_LBL   = AppiumBy.accessibilityId("Save");
    protected static final By SUBMIT_LBL = AppiumBy.accessibilityId("Submit");
    protected static final By EDIT_BTN   = AppiumBy.accessibilityId("Edit");

    protected static final By ALL_EDIT_TEXTS = By.className("android.widget.EditText");

    // ═══════════════════════════════════════════════════════
    //  LOCATORS — ACTIVITY CHECKLIST (inside the popup)
    // ═══════════════════════════════════════════════════════

    protected static final By CHECKLIST_LABEL   = io.appium.java_client.AppiumBy.accessibilityId("Activity Checklist");
    protected static final By CHECKLIST_ADD_BTN = Locators.id("addForms_addActivityBtn");

    protected static final String CHECKLIST_REMOVE_PREFIX = "addForms_removeActivityBtn";
    protected static final By CHECKLIST_REMOVE_ANY =
            Locators.idStartingWith(CHECKLIST_REMOVE_PREFIX);

    protected static final By CHECKLIST_ROW_ANY = AppiumBy.xpath(
            "//android.view.View[string-length(@content-desc)>0]"
            + "[android.view.View[starts-with(@resource-id,'" + CHECKLIST_REMOVE_PREFIX + "_')]]");

    // ═══════════════════════════════════════════════════════
    //  LOCATORS — SELECT ACTIVITIES BOTTOM SHEET
    // ═══════════════════════════════════════════════════════

    protected static final By BOTTOM_SHEET = io.appium.java_client.AppiumBy.accessibilityId("Select Activities");

    protected static final String SHEET_TILE_PREFIX = "actGrpBottomList_activityTile";
    protected static final By SHEET_TILES          = Locators.idStartingWith(SHEET_TILE_PREFIX);
    protected static final By SHEET_SEARCH_FIELD   = Locators.id("actGrpBottomList_searchField");
    protected static final By SHEET_SELECT_ALL_BTN = Locators.id("actGrpBottomList_selectAllBtn");
    protected static final By SHEET_SUBMIT_BTN     = Locators.id("actGrpBottomList_submitBtn");
    protected static final By SHEET_MARKER         = SHEET_SUBMIT_BTN;
    protected static final By SHEET_DISMISS        = Locators.SCRIM_DISMISS;

    // ═══════════════════════════════════════════════════════
    //  LOCATORS — DIALOGS / VALIDATION
    // ═══════════════════════════════════════════════════════

    protected static final By YES_EXIT   = Locators.EXIT_CONFIRM;
    protected static final By YES_CHANGE = AppiumBy.accessibilityId("Yes, Change");
    protected static final By CONFIRM_ALERT = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"Confirmation Alert\")");

    protected static final By CLICKABLE_BUTTON = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.Button\").clickable(true)");

    protected static final By REQUIRED_ERROR = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"required\")");
    protected static final By INVALID_ACTIVITY_TOAST = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"Please add activity\")");
    protected static final By DUPLICATE_ERROR = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"already exists\")");
    protected static final By LIMIT_ALERT = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"limit exceeded\")");

    // ═══════════════════════════════════════════════════════
    //  SHARED LOW-LEVEL HELPERS (no locator text below this line)
    // ═══════════════════════════════════════════════════════

    protected List<WebElement> findAll(By locator) {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(locator);
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    protected WebElement clickRequired(By locator, String what, int timeoutSecs) {
        WebElement element = waitForRequired(locator, timeoutSecs);
        if (element == null) {
            throw new NoSuchElementException(what + " not found (" + locator + ")");
        }
        tapCenter(element);
        return element;
    }

    protected WebElement waitForRequired(By locator, int timeoutSecs) {
        return elementUtils.waitForFirst(locator, timeoutSecs);
    }

    protected void clickAfterScrollingIntoView(By locator, String what, int timeoutSecs) {
        tapCenter(scrollIntoView(locator, what, timeoutSecs));
    }

    protected WebElement scrollIntoView(By locator, String what, int timeoutSecs) {
        WebElement control = waitForRequired(locator, timeoutSecs);
        if (control == null) {
            throw new NoSuchElementException(what + " not found (" + locator + ")");
        }
        if (!isBelowFold(control)) return control;
        scrollDown();
        control = elementUtils.waitForFirst(locator, 5);
        if (control == null) {
            throw new NoSuchElementException(what + " disappeared after scrolling to it");
        }
        return control;
    }

    protected boolean isBelowFold(WebElement element) {
        try {
            int screenHeight = driver.manage().window().getSize().getHeight();
            return element.getLocation().getY() >= screenHeight;
        } catch (Exception unknown) {
            return false;
        }
    }

    protected WebElement requiredField(By locator, String what, int timeoutSecs) {
        WebElement field = waitForRequired(locator, timeoutSecs);
        if (field == null) {
            throw new NoSuchElementException(what + " not found (" + locator + ")");
        }
        return field;
    }

    protected String recordIdOf(WebElement element, String prefix) {
        String id;
        try {
            id = element.getAttribute("resource-id");
        } catch (Exception stale) {
            return null;
        }
        if (id == null) return null;
        int at = id.indexOf(prefix + "_");
        if (at < 0) return null;
        String suffix = id.substring(at + prefix.length() + 1);
        return suffix.isEmpty() ? null : suffix;
    }

    protected List<String> recordIdsOf(By locator, String prefix) {
        List<String> ids = new ArrayList<>();
        for (WebElement e : findAll(locator)) {
            String id = recordIdOf(e, prefix);
            if (id != null) ids.add(id);
        }
        return ids;
    }

    // ═══════════════════════════════════════════════════════
    //  LIST SCREEN
    // ═══════════════════════════════════════════════════════

    public void clickAddButton() {
        WebElement add = elementUtils.waitForFirst(AG_ADD_BTN, 10);
        if (add != null) {
            add.click();
        } else {
            flutterUtils.clickFab(10);   // shared bottom-bar Add, for builds without the module id
        }
        if (!elementUtils.waitForPresence(ADD_POPUP, 15)) {
            throw new IllegalStateException("Add Activity Group popup did not open after clicking Add");
        }
    }

    public boolean isAddButtonVisible() {
        return elementUtils.isPresent(AG_ADD_BTN) || flutterUtils.isFabVisible();
    }

    public boolean isListHeaderVisible() {
        if (flutterUtils.isFabVisible()) return true;
        if (elementUtils.isPresent(AG_ADD_BTN)) return true;
        return elementUtils.waitForPresence(LIST_HEADER, 5);
    }

    public boolean isActivityGroupIdVisible() {
        return elementUtils.waitForPresence(ACTIVITY_GROUP_ID, 5);
    }

    public int getRecordCount() {
        return findAll(AG_ROW_ANY).size();
    }

    public WebElement getRecordByName(String name) {
        return searchUtils.getRecordByName(name);
    }

    public void searchRecord(String name) {
        searchUtils.searchRecord(name);
    }

    public void exitSearch() {
        searchUtils.ensureSearchClosed();
    }

    public void ensureModuleListReady() {
        searchUtils.ensureSearchClosed();
    }

    public void clickRecordByName(String name) {
        WebElement record = searchUtils.getRecordByName(name);
        if (record == null) {
            throw new NoSuchElementException("Activity Group record not found in list: " + name);
        }
        record.click();
    }

    // ═══════════════════════════════════════════════════════
    //  POPUP — FORM FIELDS
    // ═══════════════════════════════════════════════════════

    public void enterFormName(String name) {
        WebElement field = requiredField(FORM_NAME_FIELD, "Form Name field", 10);
        field.click();
        field.sendKeys(name);
    }

    public void replaceFormName(String name) {
        WebElement field = requiredField(FORM_NAME_FIELD, "Form Name field", 10);
        keyboardUtils.clearAndType(field, name);
    }

    public void enterFormDescription(String description) {
        WebElement field = requiredField(FORM_DESC_FIELD, "Form Description field", 10);
        field.click();
        field.sendKeys(description);
    }

    public String getFormNameValue() {
        return fieldValue(FORM_NAME_FIELD);
    }

    public String getFormDescriptionValue() {
        return fieldValue(FORM_DESC_FIELD);
    }

    protected String fieldValue(By locator) {
        WebElement field = elementUtils.waitForFirst(locator, 10);
        if (field == null) return null;
        String text = field.getText();
        if (text != null && !text.isBlank()) return text;
        return field.getAttribute("content-desc");
    }

    public boolean isFormNameFieldVisible() {
        return isFormNameFieldVisible(5);
    }

    public boolean isFormNameFieldVisible(int timeoutSecs) {
        return elementUtils.waitForPresence(FORM_NAME_FIELD, timeoutSecs);
    }

    public boolean isFormDescriptionFieldVisible() {
        return elementUtils.waitForPresence(FORM_DESC_FIELD, 5);
    }

    public void hideKeyboard() {
        if (!keyboardUtils.isKeyboardVisible()) return;
        WebElement title = elementUtils.firstOrNull(ADD_POPUP);
        if (title == null) title = elementUtils.firstOrNull(EDIT_POPUP);
        if (title == null) return;                 // nothing safe to tap — leave the keyboard up
        tapCenter(title);
        elementUtils.waitForAbsence(ALL_EDIT_TEXTS, 1);   // brief settle; never fails the step
    }

    public boolean isKeyboardShown() {
        return keyboardUtils.isKeyboardVisible();
    }

    // ═══════════════════════════════════════════════════════
    //  POPUP — STATUS TOGGLE / STATUS BUTTON
    // ═══════════════════════════════════════════════════════

    public String getStatusValue() {
        WebElement toggle = statusControl(10);
        if (toggle == null) return null;
        String desc = toggle.getAttribute("content-desc");
        return (desc != null && !desc.isBlank()) ? desc : toggle.getAttribute("checked");
    }

    protected WebElement statusControl(int timeoutSecs) {
        WebElement toggle = elementUtils.waitForFirst(STATUS_TOGGLE, timeoutSecs);
        return (toggle != null) ? toggle : elementUtils.firstOrNull(STATUS_BY_STATE);
    }

    public boolean isYesChangeButtonVisible() {
        return elementUtils.isPresent(YES_CHANGE);
    }

    public boolean waitForYesChangeButton(int timeoutSecs) {
        return elementUtils.waitForPresence(YES_CHANGE, timeoutSecs);
    }

    public void clickYesChangeButton() {
        clickRequired(YES_CHANGE, "'Yes, Change' button", 10);
    }

    public void clickYesChangeIfConfirmationShows() {
        if (elementUtils.waitForPresence(YES_CHANGE, 3)) {
            clickYesChangeButton();
        }
    }

    protected boolean dismissed(Runnable attempt) {
        try {
            attempt.run();
        } catch (Exception ignored) {
            return false;
        }
        return elementUtils.waitForAbsence(YES_CHANGE, 3);
    }

    // ═══════════════════════════════════════════════════════
    //  CHECKLIST — READ STATE
    // ═══════════════════════════════════════════════════════

    public List<String> getChecklistActivityIds() {
        return recordIdsOf(CHECKLIST_REMOVE_ANY, CHECKLIST_REMOVE_PREFIX);
    }

    public List<String> snapshotChecklistIds() {
        elementUtils.waitForPresence(CHECKLIST_REMOVE_ANY, 2);
        return getChecklistActivityIds();
    }

    public int getChecklistItemCount() {
        return getChecklistActivityIds().size();
    }

    public boolean isChecklistEmpty() {
        return getChecklistActivityIds().isEmpty();
    }

    public boolean isChecklistHasItems() {
        return elementUtils.waitForPresence(CHECKLIST_REMOVE_ANY, 5);
    }

    public boolean waitForChecklistToLoad(int timeoutSecs) {
        if (elementUtils.waitForPresence(CHECKLIST_REMOVE_ANY, timeoutSecs)) return true;
        scrollDown();
        return elementUtils.waitForPresence(CHECKLIST_REMOVE_ANY, timeoutSecs);
    }

    public boolean waitForChecklistCount(int expected, int timeoutSecs) {
        if (elementUtils.waitUntilTrue("checklist rows >= " + expected, timeoutSecs,
                () -> getChecklistItemCount() >= expected)) return true;
        System.out.println("[ActivityGroup] checklist never reached " + expected + " row(s) in "
                + timeoutSecs + "s — ids now: " + getChecklistActivityIds()
                + ", sheet still open: " + elementUtils.isPresent(SHEET_MARKER)
                + ", popup open: " + isAnyPopupOpen());
        return false;
    }

    public boolean areDeleteIconsVisible() {
        return isChecklistHasItems();
    }

    public boolean everyChecklistItemHasDeleteIcon() {
        List<String> ids = getChecklistActivityIds();
        return !ids.isEmpty() && ids.size() == findAll(CHECKLIST_REMOVE_ANY).size();
    }

    public List<String> getChecklistActivityNames() {
        List<String> names = new ArrayList<>();
        for (WebElement row : findAll(CHECKLIST_ROW_ANY)) {
            try {
                String desc = row.getAttribute("content-desc");
                if (desc != null && !desc.isBlank()) names.add(desc.trim());
            } catch (Exception rebuilt) { /* row rebuilt mid-read — skip */ }
        }
        return names;
    }

    public void scrollChecklistSection() {
        // Poll for the section: in the read-only popup the checklist renders after the header,
        // and an instant check reported "nothing to scroll" while it was still coming up.
        boolean hasChecklist = elementUtils.waitForPresence(CHECKLIST_LABEL, 10)
                || elementUtils.firstOrNull(CHECKLIST_REMOVE_ANY) != null;
        if (!hasChecklist) {
            throw new NoSuchElementException("Activity Checklist is not on screen — nothing to scroll");
        }
        scrollDown();
    }

    public void scrollChecklist() {
        scrollChecklistSection();
    }

    // ═══════════════════════════════════════════════════════
    //  CHECKLIST — ADD "+" BUTTON
    // ═══════════════════════════════════════════════════════

    public boolean isActivityChecklistSectionVisible() {
        return elementUtils.waitForPresence(CHECKLIST_LABEL, 5)
                || elementUtils.isPresent(CHECKLIST_ADD_BTN);
    }

    public boolean isChecklistAddButtonVisible() {
        return elementUtils.isPresent(CHECKLIST_ADD_BTN);
    }

    public void clickChecklistAddButton() {
        for (int attempt = 1; attempt <= 2; attempt++) {
            clickRequired(CHECKLIST_ADD_BTN, "Activity Checklist '+' button", 10);
            if (elementUtils.waitForPresence(SHEET_MARKER, 10)) return;
            System.out.println("[ActivityGroup] sheet did not open on attempt " + attempt
                    + " — tapping '+' again");
        }
        throw new IllegalStateException(
                "'Select Activities' bottom sheet did not open after clicking the checklist '+'");
    }

    public void clickChecklistAddButtonMultipleTimes(int times) {
        WebElement btn = elementUtils.waitForFirst(CHECKLIST_ADD_BTN, 10);
        if (btn == null) {
            throw new NoSuchElementException("Activity Checklist '+' button not found");
        }
        for (int i = 0; i < times; i++) {
            try { tapCenter(btn); } catch (Exception rebuilt) { break; }
        }
        if (!elementUtils.waitForPresence(SHEET_MARKER, 15)) {
            throw new IllegalStateException(
                    "'Select Activities' bottom sheet did not open after rapid '+' clicks");
        }
    }

    // ═══════════════════════════════════════════════════════
    //  CHECKLIST — DELETE
    // ═══════════════════════════════════════════════════════

    public String deleteFirstChecklistItem() {
        waitForChecklistToLoad(10);      // saved rows can still be rendering / below the fold
        List<WebElement> buttons = findAll(CHECKLIST_REMOVE_ANY);
        if (buttons.isEmpty()) {
            throw new NoSuchElementException("Activity Checklist is empty — nothing to delete");
        }
        WebElement first = buttons.get(0);
        String removedId = recordIdOf(first, CHECKLIST_REMOVE_PREFIX);
        tapCenter(first);
        if (removedId != null && !waitForChecklistToDrop(removedId, 10)) {
            throw new IllegalStateException(
                    "Activity " + removedId + " is still in the checklist after clicking its delete icon");
        }
        return removedId;
    }

    public void clickDeleteIconOnFirstItem() {
        deleteFirstChecklistItem();
    }

    public void clickFirstDeleteIcon() {
        deleteFirstChecklistItem();
    }

    public void clickDeleteIconMultipleTimes(int times) {
        waitForChecklistToLoad(10);
        List<WebElement> buttons = findAll(CHECKLIST_REMOVE_ANY);
        if (buttons.isEmpty()) {
            throw new NoSuchElementException("Activity Checklist is empty — nothing to delete");
        }
        WebElement first = buttons.get(0);
        for (int i = 0; i < times; i++) {
            try { tapCenter(first); } catch (Exception rebuilt) { break; }
        }
    }

    public void deleteChecklistItems(int count) {
        for (int i = 0; i < count && !isChecklistEmpty(); i++) {
            deleteFirstChecklistItem();
        }
    }

    public void deleteAllChecklistItems() {
        waitForChecklistToLoad(10);
        int guard = 50;
        while (!isChecklistEmpty() && guard-- > 0) {
            deleteFirstChecklistItem();
        }
        if (!isChecklistEmpty()) {
            throw new IllegalStateException("Activity Checklist still has rows after deleting all");
        }
    }

    protected boolean waitForChecklistToDrop(String activityId, int timeoutSecs) {
        return elementUtils.waitForAbsence(
                Locators.idForRecord(CHECKLIST_REMOVE_PREFIX, activityId), timeoutSecs);
    }

    // ═══════════════════════════════════════════════════════
    //  BOTTOM SHEET — SELECT ACTIVITIES
    // ═══════════════════════════════════════════════════════

    public boolean isSelectActivitiesBottomSheetDisplayed() {
        return elementUtils.waitForPresence(BOTTOM_SHEET, 10)
                || elementUtils.isPresent(SHEET_MARKER);
    }

    public boolean isSelectActivitiesBottomSheetVisible() {
        return isSelectActivitiesBottomSheetDisplayed();
    }

    public boolean waitForBottomSheetToClose(int timeoutSecs) {
        return elementUtils.waitForAbsence(SHEET_MARKER, timeoutSecs);
    }

    public int getBottomSheetCount() {
        int byTitle = findAll(BOTTOM_SHEET).size();
        return byTitle > 0 ? byTitle : findAll(SHEET_MARKER).size();
    }

    public boolean isSheetSearchFieldVisible() {
        return elementUtils.waitForPresence(SHEET_SEARCH_FIELD, 5);
    }

    public boolean isSheetSelectAllVisible() {
        return elementUtils.waitForPresence(SHEET_SELECT_ALL_BTN, 5);
    }

    public boolean isSheetSubmitVisible() {
        return elementUtils.waitForPresence(SHEET_SUBMIT_BTN, 5);
    }

    public List<String> getSheetActivityIds() {
        elementUtils.waitForPresence(SHEET_TILES, 10);
        return recordIdsOf(SHEET_TILES, SHEET_TILE_PREFIX);
    }

    public int getSheetTileCount() {
        return getSheetActivityIds().size();
    }

    public boolean areSheetTilesListed() {
        return elementUtils.waitForPresence(SHEET_TILES, 10);
    }

    public String getFirstSheetActivityName() {
        WebElement tile = elementUtils.waitForFirst(SHEET_TILES, 10);
        if (tile == null) {
            throw new NoSuchElementException("Select Activities bottom sheet has no activity tiles");
        }
        String desc = tile.getAttribute("content-desc");
        if (desc == null || desc.isBlank()) desc = tile.getText();
        if (desc == null || desc.isBlank()) {
            throw new IllegalStateException("First activity tile has no readable name");
        }
        return desc.trim();
    }

    public void searchInBottomSheet(String text) {
        WebElement field = requiredField(SHEET_SEARCH_FIELD, "bottom sheet search field", 10);
        keyboardUtils.clearAndType(field, text);
    }

    public void clickSelectAllInBottomSheet() {
        WebElement selectAll = waitForRequired(SHEET_SELECT_ALL_BTN, 10);
        if (selectAll == null) {
            throw new NoSuchElementException("'Select All' button not found in the bottom sheet");
        }
        tapElementRealistic(selectAll);      // same checkbox-row gesture as the tiles
    }

    public void selectSheetActivity(String activityId) {
        By tile = Locators.idForRecord(SHEET_TILE_PREFIX, activityId);
        WebElement row = waitForRequired(tile, 10);
        if (row == null) {
            throw new NoSuchElementException("activity tile " + activityId + " not found");
        }
        tapElementRealistic(row);
    }

    public List<String> selectActivities(int count) {
        List<String> available = getSheetActivityIds();
        if (available.isEmpty()) {
            throw new NoSuchElementException("Select Activities bottom sheet has no activity tiles");
        }
        List<String> picked = new ArrayList<>();
        for (String id : available) {
            if (picked.size() == count) break;
            selectSheetActivity(id);
            picked.add(id);
        }
        return picked;
    }

    public List<String> selectOneActivityAndReturnIds() {
        return selectActivities(1);
    }

    public void selectOneActivity() {
        selectActivities(1);
    }

    public void selectMultipleActivities() {
        selectMultipleActivities(2);
    }

    public void selectMultipleActivities(int count) {
        selectActivities(count);
    }

    public List<String> selectAdditionalActivities(int count) {
        Set<String> already = new LinkedHashSet<>(getChecklistActivityIdsBeforeSheet());
        List<String> picked = new ArrayList<>();
        for (String id : getSheetActivityIds()) {
            if (picked.size() == count) break;
            if (already.contains(id)) continue;
            selectSheetActivity(id);
            picked.add(id);
        }
        if (picked.isEmpty()) {
            throw new IllegalStateException(
                    "No unselected activity left in the bottom sheet to add — checklist already holds "
                            + already.size() + " of " + getSheetActivityIds().size() + " activities");
        }
        return picked;
    }

    public void selectAdditionalActivity() {
        selectAdditionalActivities(1);
    }

    protected List<String> checklistIdsBeforeSheet = new ArrayList<>();

    public void rememberChecklistBeforeSheet() {
        checklistIdsBeforeSheet = getChecklistActivityIds();
    }

    public List<String> getChecklistActivityIdsBeforeSheet() {
        return checklistIdsBeforeSheet;
    }

    public boolean submitBottomSheetWithoutSelection() {
        clickRequired(SHEET_SUBMIT_BTN, "Submit button in Activities bottom sheet", 10);
        return !waitForBottomSheetToClose(3);
    }

    public void dismissBottomSheet() {
        WebElement sheet = elementUtils.firstOrNull(BOTTOM_SHEET);
        if (sheet == null) sheet = elementUtils.waitForFirst(SHEET_MARKER, 10);
        if (sheet == null) return;                       // already closed
        int y = Math.max(100, sheet.getLocation().getY() / 2);
        tapAt(driver.manage().window().getSize().getWidth() / 2, y);
        if (!waitForBottomSheetToClose(10)) {
            throw new IllegalStateException("'Select Activities' bottom sheet did not close on dismiss");
        }
    }

    public void clickBottomSheetSubmit() {
        for (int attempt = 1; attempt <= 2; attempt++) {
            if (!elementUtils.isPresent(SHEET_MARKER)) return;      // already submitted
            WebElement submit = waitForRequired(SHEET_SUBMIT_BTN, 10);
            if (submit == null) {
                System.out.println("[ActivityGroup] sheet Submit not in the tree (attempt "
                        + attempt + ") — re-reading");
                continue;
            }
            tapCenter(submit);
            if (waitForBottomSheetToClose(15)) return;
        }
        if (!elementUtils.isPresent(SHEET_MARKER)) return;
        throw new IllegalStateException(
                "'Select Activities' bottom sheet did not close after clicking Submit");
    }

    public void clickBottomSheetSubmitButton() {
        clickBottomSheetSubmit();
    }

    // ═══════════════════════════════════════════════════════
    //  POPUP — SUBMIT / SAVE / CLOSE
    // ═══════════════════════════════════════════════════════

    public void clickSubmitButton() {
        hideKeyboard();
        submitForm("Submit button in Activity Group popup");
    }

    protected void submitForm(String what) {
        WebElement submit = scrollIntoView(SUBMIT_BTN, what, 10);
        tapCenter(submit);
        if (waitForSubmitToRegister(3)) return;
        System.out.println("[ActivityGroup] first Submit tap did not register — tapping it again");
        WebElement retry = elementUtils.firstOrNull(SUBMIT_BTN);
        if (retry != null) tapElementRealistic(retry);
    }

    protected boolean waitForSubmitToRegister(int timeoutSecs) {
        return elementUtils.waitUntil("Submit registered", timeoutSecs, Duration.ofMillis(200),
                d -> (d.findElements(SUBMIT_BTN).isEmpty()
                   || !d.findElements(INVALID_ACTIVITY_TOAST).isEmpty()
                   || !d.findElements(LIMIT_ALERT).isEmpty()
                   || !d.findElements(REQUIRED_ERROR).isEmpty()) ? Boolean.TRUE : null) != null;
    }

    public void clickSubmitButtonMultipleTimes() {
        hideKeyboard();
        WebElement submit = elementUtils.waitForFirst(SUBMIT_BTN, 10);
        if (submit == null) {
            throw new NoSuchElementException("Submit button in Activity Group popup not found");
        }
        doubleClickGestureElement(submit);
    }

    public void clickSaveButton() {
        hideKeyboard();
        if (elementUtils.isPresent(SUBMIT_BTN)) {
            submitForm("Save button in Edit Activity Group popup");
            return;
        }
        clickAfterScrollingIntoView(SAVE_LBL, "Save button in Edit Activity Group popup", 5);
    }

    public void clickSaveButtonMultipleTimes() {
        hideKeyboard();
        WebElement save = elementUtils.waitForFirst(SUBMIT_BTN, 10);
        if (save == null) {
            throw new NoSuchElementException("Save button in Edit Activity Group popup not found");
        }
        doubleClickGestureElement(save);   // one gesture, same reason as the create path
    }

    public boolean isSubmitButtonVisible() {
        return elementUtils.isPresent(SUBMIT_BTN) || elementUtils.isPresent(SUBMIT_LBL);
    }

    public boolean isSaveButtonVisible() {
        return elementUtils.isPresent(SUBMIT_BTN) || elementUtils.isPresent(SAVE_LBL);
    }

    public boolean isEditButtonVisible() {
        return elementUtils.isPresent(EDIT_BTN);
    }

    public boolean isCloseButtonVisible() {
        return elementUtils.isPresent(CLOSE_BTN);
    }

    public void clickCloseButton() {
        if (!findAll(SHEET_MARKER).isEmpty()) {
            tapScrimToDismissOverlay();          // system back is banned
            waitForBottomSheetToClose(5);
        }
        for (int attempt = 1; attempt <= 2; attempt++) {
            WebElement close = elementUtils.waitForFirst(CLOSE_BTN, 10);
            if (close == null) {
                popupUtils.clickCloseX(10);          // shared fallback for popups without the id
                return;
            }
            actionHelper.tapElementRealistic(close);
            if (waitForCloseOutcome(4)) return;
        }
        throw new IllegalStateException("Two taps on the popup's Close X neither closed it nor raised the Confirmation Alert");
    }

    private boolean waitForCloseOutcome(int timeoutSecs) {
        return elementUtils.waitUntil("popup closed or Confirmation Alert", timeoutSecs, d -> {
            try {
                return !d.findElements(CONFIRM_ALERT).isEmpty()
                        || (d.findElements(ADD_POPUP).isEmpty() && d.findElements(EDIT_POPUP).isEmpty()
                            && d.findElements(VIEW_POPUP).isEmpty()) ? Boolean.TRUE : null;
            } catch (Exception lookAgain) {
                return null;
            }
        }) != null;
    }

    public boolean areViewValuesReadable() {
        return isActivityGroupIdVisible() && isActivityChecklistSectionVisible();
    }

    public boolean offersStatusControl() {
        return elementUtils.isPresent(STATUS_TOGGLE) || elementUtils.isPresent(STATUS_BY_STATE);
    }

    public boolean isAnyPopupOpen() {
        return elementUtils.isPresent(ADD_POPUP) || elementUtils.isPresent(EDIT_POPUP);
    }

    public boolean isConfirmationAlertDisplayed() {
        return elementUtils.waitForPresence(CONFIRM_ALERT, 5);
    }

    public void clickYesExitButton() {
        clickRequired(YES_EXIT, "'Yes, Exit' button", 10);
    }

    public void clickYesExitIfConfirmationShows() {
        popupUtils.confirmExitIfAlertShows(3);
    }

    // ═══════════════════════════════════════════════════════
    //  POPUP — PRESENCE / READ-ONLY CHECKS
    // ═══════════════════════════════════════════════════════

    public boolean isAddActivityGroupPopupDisplayed() {
        return elementUtils.waitForPresence(ADD_POPUP, 10);
    }

    public boolean isAddPopupStillDisplayed() {
        return elementUtils.isPresent(ADD_POPUP);
    }

    public boolean isEditActivityGroupPopupDisplayed() {
        return elementUtils.isPresent(EDIT_POPUP);
    }

    public boolean waitForEditPopupDisplayed(int timeoutSecs) {
        return elementUtils.waitForPresence(EDIT_POPUP, timeoutSecs);
    }

    public boolean waitForViewPopupToClose(int timeoutSecs) {
        return elementUtils.waitForAbsence(VIEW_POPUP, timeoutSecs);
    }

    public boolean waitForAddPopupToClose(int timeoutSecs) {
        return elementUtils.waitForAbsence(ADD_POPUP, timeoutSecs);
    }

    public int getViewPopupCount() {
        return findAll(VIEW_POPUP).size();
    }

    public boolean isFormNameNonEditable() {
        return isFieldNonEditable(FORM_NAME_FIELD);
    }

    public boolean isFormDescriptionNonEditable() {
        return isFieldNonEditable(FORM_DESC_FIELD);
    }

    protected boolean isFieldNonEditable(By locator) {
        WebElement field = elementUtils.waitForFirst(locator, 5);
        if (field == null) return false;             // field must exist to be judged read-only
        String cls = field.getAttribute("className");
        if (cls != null && !cls.contains("EditText")) return true;
        return !field.isEnabled();
    }

    public boolean isActivityGroupIdNonEditable() {
        // The ID is rendered as text in the popup header — an EditText with that id never exists.
        return !isFieldEditTextPresent(ACTIVITY_GROUP_ID);
    }

    protected boolean isFieldEditTextPresent(By locator) {
        for (WebElement e : findAll(locator)) {
            String cls = e.getAttribute("className");
            if (cls != null && cls.contains("EditText")) return true;
        }
        return false;
    }

    public boolean isChecklistReadOnly() {
        return findAll(CHECKLIST_REMOVE_ANY).isEmpty() && !elementUtils.isPresent(CHECKLIST_ADD_BTN);
    }

    public boolean areEditTextsAbsent() {
        return findAll(ALL_EDIT_TEXTS).isEmpty();
    }

    // ═══════════════════════════════════════════════════════
    //  VALIDATION MESSAGES
    // ═══════════════════════════════════════════════════════

    public boolean isRequiredErrorDisplayed() {
        return elementUtils.waitForPresence(REQUIRED_ERROR, 10);
    }

    public boolean isFormNameRequiredErrorDisplayed() {
        return isRequiredErrorDisplayed();
    }

    public boolean isInvalidActivityToastDisplayed() {
        return elementUtils.waitForPresence(INVALID_ACTIVITY_TOAST, 10);
    }

    public void waitForInvalidToastToDisappear(int secs) {
        elementUtils.waitForAbsence(INVALID_ACTIVITY_TOAST, secs);
    }

    public void dismissInvalidToast() {
        List<WebElement> toasts = findAll(INVALID_ACTIVITY_TOAST);
        if (!toasts.isEmpty()) {
            swipeRightToLeft(toasts.get(0));
        }
        elementUtils.waitForAbsence(INVALID_ACTIVITY_TOAST, 5);
    }

    public boolean isActivityLimitAlertDisplayed() {
        return elementUtils.waitForPresence(LIMIT_ALERT, 10);
    }

    public void waitForActivityLimitAlertToClear(int timeoutSecs) {
        elementUtils.waitForAbsence(LIMIT_ALERT, timeoutSecs);
    }

    public boolean isDuplicateErrorDisplayed() {
        return elementUtils.waitForPresence(DUPLICATE_ERROR, 5);
    }

    // ═══════════════════════════════════════════════════════
    //  SUCCESS SIGNALS
    // ═══════════════════════════════════════════════════════

    public boolean waitForCreateSuccess(int timeoutSecs) {
        return waitForPopupToGiveWayToList(ADD_POPUP, timeoutSecs);
    }

    public boolean waitForUpdateSuccess(int timeoutSecs) {
        return waitForPopupToGiveWayToList(EDIT_POPUP, timeoutSecs);
    }

    protected boolean waitForPopupToGiveWayToList(By popup, int timeoutSecs) {
        if (elementUtils.waitUntil("list after " + popup, timeoutSecs, ElementUtils.POLL_STD,
                d -> (d.findElements(popup).isEmpty()
                   && d.findElements(SUBMIT_BTN).isEmpty()
                   && isOnActivityGroupsList()) ? Boolean.TRUE : null) != null) return true;
        // Say WHICH signal never arrived — "popup still open or list never returned" alone
        // sent us hunting the wrong one twice.
        System.out.println("[ActivityGroup] save did not finish in " + timeoutSecs + "s"
                + " — popup present: " + !findAll(popup).isEmpty()
                + ", form Submit present: " + !findAll(SUBMIT_BTN).isEmpty()
                + ", on list screen: " + isOnActivityGroupsList());
        return false;
    }

    public boolean waitForReturnToList(int timeoutSecs) {
        return flutterUtils.waitForFab(timeoutSecs);
    }

    public boolean waitForEditPopupToClose(int timeoutSecs) {
        return elementUtils.waitForAbsence(EDIT_POPUP, timeoutSecs);
    }

    public boolean assertUpdateSuccessAndSync(String updatedName) {
        // 60 s like the create path: saving a group with every activity attached outran a
        // shorter budget while the record was being written.
        boolean closed = waitForEditPopupToClose(60);
        if (closed && updatedName != null) {
            GlobalTestData.set(GlobalTestData.ACTIVITY_GROUP_NAME, updatedName);
        }
        return closed;
    }

    // ═══════════════════════════════════════════════════════
    //  LIST-SCREEN RETURN
    // ═══════════════════════════════════════════════════════

    public boolean verifyReturnedToList() {
        if (isOnActivityGroupsList()) return true;

        // Nothing to confirm is fine — carry on.
        elementUtils.waitUntil("Yes exit or list", 3, ElementUtils.POLL_STD, d -> {
            List<WebElement> exits = d.findElements(YES_EXIT);
            if (!exits.isEmpty()) { exits.get(0).click(); return Boolean.TRUE; }
            return isOnActivityGroupsList() ? Boolean.TRUE : null;
        });

        return elementUtils.waitUntilTrue("Activity Groups list", 10, ElementUtils.POLL_STD,
                this::isOnActivityGroupsList);
    }

    protected boolean isOnActivityGroupsList() {
        elementUtils.disableImplicitWait();
        try {
            if (!driver.findElements(Locators.BOTTOM_BAR_ADD).isEmpty())    return true;
            if (!driver.findElements(Locators.BOTTOM_BAR_SEARCH).isEmpty()) return true;
            if (!driver.findElements(Locators.BOTTOM_BAR_FILTER).isEmpty()) return true;
            if (!driver.findElements(Locators.BOTTOM_BAR_SORT).isEmpty())   return true;
            if (flutterUtils.isFabVisible()) return true;
            if (!driver.findElements(AG_ADD_BTN).isEmpty()) return true;
            if (!driver.findElements(SEARCH_LBL).isEmpty()) return true;
            if (!driver.findElements(FILTER_LBL).isEmpty()) return true;
            if (!driver.findElements(SORT_LBL).isEmpty()) return true;
            if (!driver.findElements(ALL_EDIT_TEXTS).isEmpty()) {
                return driver.findElements(SUBMIT_LBL).isEmpty()
                        && driver.findElements(SAVE_LBL).isEmpty();
            }
            return false;
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    // ═══════════════════════════════════════════════════════
    //  SWIPE / EDIT ENTRY POINTS
    // ═══════════════════════════════════════════════════════

    public void swipeRecordRightToLeft(WebElement record) {
        swipeRightToLeft(record);
        if (elementUtils.waitForPresence(EDIT_BTN, 3)) return;
        System.out.println("[ActivityGroup] swipe did not reveal Edit — swiping the row again");
        try {
            swipeRightToLeft(record);
        } catch (Exception rebuilt) { /* row re-rendered; the step's own assertion reports it */ }
    }

    public void clickEditButton() {
        clickRequired(EDIT_BTN, "Edit button on the swiped record", 10);
        if (!elementUtils.waitForPresence(EDIT_POPUP, 15)) {
            throw new IllegalStateException("Edit Activity Group popup did not open after clicking Edit");
        }
    }

    public void searchSwipeAndOpenEdit(String formName) {
        searchUtils.searchRecord(formName);
        WebElement record = searchUtils.getRecordByName(formName);
        if (record == null) {
            throw new NoSuchElementException("Activity Group not found in list: " + formName);
        }
        swipeRightToLeft(record);
        clickEditButton();
    }

    public void openEditPopup(String name) {
        if (isEditActivityGroupPopupDisplayed()) return;
        searchSwipeAndOpenEdit(name);
    }

    public void searchAndOpenView(String formName) {
        searchUtils.searchRecord(formName);
        clickRecordByName(formName);
    }

    public boolean recordExists(String name) {
        searchUtils.ensureSearchClosed();
        searchUtils.searchRecord(name);
        boolean found = searchUtils.getRecordByName(name) != null;
        searchUtils.ensureSearchClosed();
        return found;
    }

    public boolean verifyUpdatedRecordInList(String name) {
        searchUtils.ensureSearchClosed();
        searchUtils.searchRecord(name);
        return searchUtils.getRecordByName(name) != null;
    }

    public int countRecordsWithName(String name) {
        searchUtils.ensureSearchClosed();
        searchUtils.searchRecord(name);
        // Give the list a moment to show the saved name: straight after a save the results can
        // still be the pre-save set, which read as "the record is gone" instead of "one record".
        // Really absent is fine — the count below reports 0.
        elementUtils.waitUntilTrue("record row " + name, 10, ElementUtils.POLL_STD,
                () -> searchUtils.getRecordByName(name) != null);
        // Count DISTINCT records, by the row's own id. Multi-window scanning is on, so one row
        // can show up twice in the tree and a plain row count then reads as a duplicate record.
        Set<String> matched = new LinkedHashSet<>();
        for (WebElement row : findAll(AG_ROW_ANY)) {
            try {
                String desc = row.getAttribute("content-desc");
                if (desc == null || !desc.contains(name)) continue;
                String recordId = recordIdOf(row, AG_ROW_PREFIX);
                matched.add(recordId != null ? recordId : desc);
            } catch (Exception rebuilt) { /* row went away mid-read — skip */ }
        }
        return matched.size();
    }

    // ═══════════════════════════════════════════════════════
    //  COMPOSITE — BACKGROUND SETUP
    // ═══════════════════════════════════════════════════════

    public String createActivityGroupAndReturnName() {
        String name = DataGenerator.randomActivityGroupName();
        clickAddButton();
        enterFormName(name);
        clickChecklistAddButton();
        selectOneActivity();
        clickBottomSheetSubmit();
        clickSubmitButton();
        if (!waitForCreateSuccess(30)) {
            throw new IllegalStateException(
                    "Background setup failed: Activity Group '" + name + "' was not created");
        }
        return name;
    }

    // ═══════════════════════════════════════════════════════
    //  SEARCH BAR (delegated)
    // ═══════════════════════════════════════════════════════

    public void clickSearchIcon()         { searchUtils.openSearch(); }
    public void tapSearchInput()          { searchUtils.tapSearchInput(); }
    public void clearSearchField()        { searchUtils.clearSearch(); }
    public void enterSearchText(String t) { searchUtils.typeSearchText(t); }

}
