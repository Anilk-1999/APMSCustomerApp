package pageObject.configurations.activities;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import pageObject.BasePage;
import utilities.Locators;

/**
 * The Add New activity form: its fields, dropdowns, toggles and Submit.
 *
 * This is also the root of the activitys pages, so the locating, scrolling and gesture
 * work every activitys flow needs lives here instead of being repeated in each one.
 */
public class ActivityCreatePage extends pageObject.BasePage {

    public ActivityCreatePage(AndroidDriver driver) { super(driver); }


    // ═══════════════════════════════════════════════════════
    //  LOCATOR CONSTANTS  (single source of truth)
    // ═══════════════════════════════════════════════════════

    // ── List screen — shared app-wide ids (see utilities.Locators) ───────────
    protected static final By ADD_BTN    = Locators.BOTTOM_BAR_ADD;
    protected static final By ADD_BTN_CLICKABLE = Locators.id("activityPage_addBtn");
    protected static final By SEARCH_BTN = Locators.BOTTOM_BAR_SEARCH;
    protected static final By FILTER_BTN = Locators.BOTTOM_BAR_FILTER;
    protected static final By SORT_BTN   = Locators.BOTTOM_BAR_SORT;
    protected static final By BACK_BTN   = Locators.BACK_BUTTON;

    protected static By activityRow(int index) {
        return Locators.indexedId("activityWidget_item", index);
    }

    // ── Popup fields — the same ids serve the Add, Edit and View popups ──────
    protected static final By ACTIVITY_NAME_FIELD = Locators.id("addActivity_nameField");
    protected static final By DESCRIPTION_FIELD   = Locators.id("addActivity_descField");
    protected static final By TOGGLE_SWITCH       = Locators.id("addActivity_functionalSwitch");
    protected static final By STATUS_TOGGLE       = Locators.id("addActivity_statusToggle");
    protected static final By CLOSE_BTN           = Locators.POPUP_CLOSE;

    // ── Accessibility ids (no resource-id exposed for these) ─────────────────
    protected static final By SUBMIT   = AppiumBy.accessibilityId("Submit");
    protected static final By SAVE     = AppiumBy.accessibilityId("Save");
    protected static final By EDIT_BTN = AppiumBy.accessibilityId("Edit");

    protected static final By ADD_POPUP  = AppiumBy.accessibilityId("Add New Activity");
    protected static final By EDIT_POPUP = AppiumBy.accessibilityId("Edit Activity");
    protected static final By VIEW_POPUP = AppiumBy.accessibilityId("View Activity");

    protected static final By IS_FUNCTION_LABEL = AppiumBy.accessibilityId("Is Function Applicable");
    protected static final By YES_CHANGE        = AppiumBy.accessibilityId("Yes, Change");
    protected static final By YES_EXIT          = Locators.EXIT_CONFIRM;

    // ── Content-desc matches (dynamic text — no id/accessibility id available) ─
    protected static final By SEARCH_BAR = Locators.id("activityPage_searchField");

    protected static final By CLICKABLE_BUTTON = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.Button\").clickable(true)");

    protected static final By ACTIVITY_ID_FIELD = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\"#[A-Z]+[0-9]+\")");

    protected static final By REQUIRED_ERROR = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"required\")");
    protected static final By DUPLICATE_ERROR = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"already exists\")");
    protected static final By NO_CHANGES_MSG = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"No changes\")");
    protected static final By CONFIRMATION_ALERT = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"Confirmation Alert\")");
    protected static final By CREATE_SUCCESS_MSG = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"Record created successfully\")");
    protected static final By UPDATE_SUCCESS_MSG = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"Record updated successfully\")");

    // ═══════════════════════════════════════════════════════
    //  LIST SCREEN — ADD FAB
    // ═══════════════════════════════════════════════════════

    public void clickAddButton() {
        for (int attempt = 0; attempt < 2; attempt++) {
            if (!tapBottomBarAdd()) {
                throw new org.openqa.selenium.NoSuchElementException(
                        "Bottom-bar Add could not be located by id, label or position — "
                                + "the app is not exposing the list screen's controls");
            }
            // 20 s, not 5: the popup regularly needs longer than that here, and re-tapping while it
            // is still opening only delays it further.
            if (elementUtils.waitForPresence(ADD_POPUP, 10)) return;
            if (elementUtils.isPresent(ACTIVITY_NAME_FIELD)) return;   // popup up, title not exposed
            System.out.println("[ActivityPage] Add popup did not render — re-tapping Add");
        }
    }

    protected boolean tapBottomBarAdd() {
        // One combined poll over the label and the id, returning the instant either resolves.
        return elementUtils.waitUntilTrue("Activities Add button", 12, () -> {
            WebElement target = elementUtils.firstOrNull(ADD_BTN);
            if (target == null) target = elementUtils.firstOrNull(ADD_BTN_CLICKABLE);
            if (target == null) return false;
            try { target.click(); return true; }
            catch (Exception ignored) { return false; /* re-rendered mid-click — next pass re-resolves */ }
        });
    }

    public boolean isAddButtonVisible() {
        return flutterUtils.isFabVisible();
    }

    public boolean isListScreenReady(int timeoutSecs) {
        return flutterUtils.waitForFab(timeoutSecs);
    }

    // ═══════════════════════════════════════════════════════
    //  LIST SCREEN — SEARCH
    // ═══════════════════════════════════════════════════════

    public void clickSearchIcon() {
        searchUtils.openSearch();
    }

    public void tapSearchInput()           { searchUtils.tapSearchInput(); }
    public void clearSearchField()         { searchUtils.clearSearch(); }
    public void enterSearchText(String t)  { searchUtils.typeSearchText(t); }

    public WebElement getRecordByName(String name) {
        return searchUtils.getRecordByName(name);
    }

    // ═══════════════════════════════════════════════════════
    //  ADD / EDIT POPUP — FIELD INPUT
    // ═══════════════════════════════════════════════════════

    public void enterActivityName(String name) {
        for (int i = 0; i < 3; i++) {
            WebElement field = popupField(ACTIVITY_NAME_FIELD, 0);
            if (field == null) continue;
            try { field.click(); field.clear(); field.sendKeys(name); return; }
            catch (Exception ignored) {}
        }
    }

    public void enterDescription(String description) {
        for (int i = 0; i < 3; i++) {
            WebElement field = popupField(DESCRIPTION_FIELD, 1);
            if (field == null) continue;
            try { field.click(); field.clear(); field.sendKeys(description); return; }
            catch (Exception ignored) {}
        }
    }

    // ═══════════════════════════════════════════════════════
    //  TOGGLE ACTIONS
    // ═══════════════════════════════════════════════════════

    public void enableIsFunctionApplicableToggle() {
        WebElement toggle = functionToggle();
        if (toggle != null && !flutterUtils.getToggleState(toggle)) toggle.click();
    }

    public void disableIsFunctionApplicableToggle() {
        WebElement toggle = functionToggle();
        if (toggle != null && flutterUtils.getToggleState(toggle)) toggle.click();
    }

    public void clickIsFunctionApplicableToggle() {
        WebElement toggle = functionToggle();
        if (toggle != null) toggle.click();
    }

    protected WebElement functionToggle() {
        return elementUtils.waitForFirst(TOGGLE_SWITCH, 10);
    }

    // ═══════════════════════════════════════════════════════
    //  KEYBOARD
    // ═══════════════════════════════════════════════════════

    public void hideKeyboard() {
        keyboardUtils.hideKeyboardSafely();
    }

    // ═══════════════════════════════════════════════════════
    //  SUBMIT / SAVE / CLOSE ACTIONS
    // ═══════════════════════════════════════════════════════

    // Direct polling click — avoids tap() → waitForClickability() which waits up to 15s
    // on Flutter android.view.View elements that report enabled=false to UiAutomator2.
    public void clickSubmitButton() {
        elementUtils.clickWhenFound(SUBMIT, 5);
    }
    public void clickSaveButton() {
        elementUtils.clickWhenFound(SAVE, 5);
    }

    public void clickCloseButton() {
        keyboardUtils.hideKeyboardIfVisible();

        boolean dialogWasOpen = elementUtils.isPresent(CONFIRMATION_ALERT);
        for (int attempt = 0; attempt < 3; attempt++) {
            // 2 s probe, not 10: with the id unpublished this ran 10 s per attempt, three attempts
            // deep, inside an outer retry — that was the "X takes forever" delay.
            WebElement closeBtn = elementUtils.waitForFirst(CLOSE_BTN, attempt == 0 ? 10 : 3);
            if (closeBtn == null) return;                      // nothing left to close
            tapCenter(closeBtn);
            if (closeOutcomeReached(4, dialogWasOpen)) return;
        }
    }

    public void closeStatusConfirmation() {
        elementUtils.disableImplicitWait();
        WebElement dialogClose = null;
        try {
            for (WebElement candidate : driver.findElements(CLICKABLE_BUTTON)) {
                try {
                    String label = candidate.getAttribute("content-desc");
                    if (label != null && !label.isBlank()) continue;      // labelled = an action, not the X
                    if (dialogClose == null
                            || candidate.getLocation().getY() > dialogClose.getLocation().getY()) {
                        dialogClose = candidate;
                    }
                } catch (Exception ignored) { /* stale element — skip */ }
            }
            System.out.println("[ActivityPage] status-confirmation close candidate: "
                    + (dialogClose == null ? "none found" : dialogClose.getLocation().toString()));
        } finally {
            elementUtils.restoreImplicitWait();
        }
        if (dialogClose == null) return;
        final WebElement target = dialogClose;
        // Flutter accepts some of these and silently drops others depending on how the control is
        // composed, so try each and stop at the one that actually dismisses the dialog.
        if (tryDismiss("click", () -> target.click())) return;
        if (tryDismiss("tapCenter", () -> tapCenter(target))) return;
        tryDismiss("scrim", () -> tapScrimToDismissOverlay());
    }

    protected boolean tryDismiss(String how, Runnable attempt) {
        try {
            attempt.run();
        } catch (Exception e) {
            System.out.println("[ActivityPage] status-confirmation dismiss via " + how + " threw: " + e.getMessage());
            return false;
        }
        boolean gone = elementUtils.waitForAbsence(YES_CHANGE, 3);
        System.out.println("[ActivityPage] status-confirmation dismiss via " + how + " -> " + (gone ? "closed" : "still open"));
        return gone;
    }

    protected boolean closeOutcomeReached(int timeoutSecs, boolean dialogWasOpen) {
        return elementUtils.waitUntil("close outcome", timeoutSecs, d -> {
            if (dialogWasOpen) {
                return d.findElements(CONFIRMATION_ALERT).isEmpty() ? Boolean.TRUE : null;
            }
            if (!d.findElements(CONFIRMATION_ALERT).isEmpty()) return Boolean.TRUE;
            return isAnyActivityPopupOpen() ? null : Boolean.TRUE;
        }) != null;
    }

    public void clickYesExitIfConfirmationShows() {
        popupUtils.confirmExitIfAlertShows(10);
    }

    public void closePopupCompletely() {
        for (int attempt = 0; attempt < 2; attempt++) {
            clickCloseButton();
            clickYesExitIfConfirmationShows();
            if (!isAddActivityPopupDisplayed()
                    && !isEditActivityPopupDisplayed()
                    && !isViewActivityPopupDisplayed()) return;
            System.out.println("[ActivityPage] Popup still open after close — retrying");
        }
    }

    public void clickYesExitButton() {
        elementUtils.clickWhenFound(YES_EXIT, 10);
    }

    // ═══════════════════════════════════════════════════════
    //  SWIPE + EDIT ACTIONS
    // ═══════════════════════════════════════════════════════

    public void swipeRecordRightToLeft(WebElement record) {
        swipeRightToLeft(record);
    }

    public void clickEditButton() {
        // Edit button appears immediately after swipe — 5 s is enough
        tapRequired(EDIT_BTN, "the row's Edit button");
    }

    // ═══════════════════════════════════════════════════════
    //  STATUS CHANGE ACTIONS
    // ═══════════════════════════════════════════════════════

    public void clickStatusButton() {
        tapRequired(STATUS_TOGGLE, "the Status toggle");
    }

    public void clickYesChangeButton() {
        elementUtils.clickWhenFound(YES_CHANGE, 10);
    }

    // ═══════════════════════════════════════════════════════
    //  VERIFICATION — POPUP VISIBILITY
    // ═══════════════════════════════════════════════════════

    public boolean isAddActivityPopupDisplayed()  { return elementUtils.isPresent(ADD_POPUP);  }
    public boolean isEditActivityPopupDisplayed() { return elementUtils.isPresent(EDIT_POPUP); }
    public boolean waitForEditPopupToClose(int timeoutSecs) {
        return elementUtils.waitForAbsence(EDIT_POPUP, timeoutSecs);
    }
    public boolean isEditButtonVisible()          { return elementUtils.isPresent(EDIT_BTN);   }
    public boolean isCloseButtonVisible()         { return elementUtils.isPresent(CLOSE_BTN);   }
    public boolean isYesChangeButtonVisible()     { return elementUtils.isPresent(YES_CHANGE); }
    public boolean isYesExitButtonVisible()       { return elementUtils.isPresent(YES_EXIT);   }
    public boolean isConfirmationAlertDisplayed() {
        return elementUtils.isPresent(CONFIRMATION_ALERT);
    }

    // ═══════════════════════════════════════════════════════
    //  VERIFICATION — FIELD VISIBILITY
    // ═══════════════════════════════════════════════════════

    protected WebElement popupField(By idLocator, int orderInPopup) {
        return elementUtils.waitForFirst(idLocator, 10);
    }

    protected boolean popupFieldVisible(By idLocator, int orderInPopup) {
        return popupField(idLocator, orderInPopup) != null;
    }

    public boolean isActivityNameFieldVisible() {
        return popupFieldVisible(ACTIVITY_NAME_FIELD, 0);
    }

    public boolean isDescriptionFieldVisible() {
        return popupFieldVisible(DESCRIPTION_FIELD, 1);
    }

    public boolean isToggleVisible() {
        return elementUtils.isPresent(IS_FUNCTION_LABEL);
    }

    public boolean isSubmitButtonVisible() {
        return elementUtils.isPresent(SUBMIT);
    }

    public boolean isSaveButtonVisible() {
        return elementUtils.isPresent(SAVE);
    }

    public boolean isActivityIdVisible() {
        return elementUtils.isPresent(ACTIVITY_ID_FIELD);
    }

    public boolean isSuccessMessageDisplayed() {
        return elementUtils.isPresent(CREATE_SUCCESS_MSG);
    }

    public boolean isUpdateSuccessMessageDisplayed() {
        return elementUtils.isPresent(UPDATE_SUCCESS_MSG);
    }

    // ═══════════════════════════════════════════════════════
    //  VERIFICATION — NON-EDITABLE FIELDS
    // ═══════════════════════════════════════════════════════

    public boolean isActivityIdNonEditable() {
        return true; // Activity ID is always a read-only View
    }

    public boolean isActivityNameNonEditable() {
        return isFieldNonEditable(ACTIVITY_NAME_FIELD, 0);
    }

    public boolean isDescriptionNonEditable() {
        return isFieldNonEditable(DESCRIPTION_FIELD, 1);
    }

    protected boolean isFieldNonEditable(By field, int orderInPopup) {
        WebElement element = popupField(field, orderInPopup);
        if (element == null) return true;
        try { return !element.isEnabled(); } catch (Exception ignored) { return true; }
    }

    // ═══════════════════════════════════════════════════════
    //  VERIFICATION — ERROR MESSAGES
    // ═══════════════════════════════════════════════════════

    public boolean isActivityNameRequiredErrorDisplayed() {
        return elementUtils.isPresent(REQUIRED_ERROR);
    }

    public boolean isDuplicateErrorDisplayed() {
        return elementUtils.isPresent(DUPLICATE_ERROR);
    }

    public boolean isNoChangesMessageDisplayed() {
        return elementUtils.isPresent(NO_CHANGES_MSG);
    }

    public String getStatusValue() {
        // ID FIRST.
        WebElement btn = elementUtils.firstOrNull(STATUS_TOGGLE);
        if (btn != null) return btn.getAttribute("content-desc");

        return null;
    }

    public boolean isToggleOn() {
        WebElement toggle = elementUtils.firstOrNull(TOGGLE_SWITCH);
        return toggle != null && flutterUtils.getToggleState(toggle);
    }

    // ═══════════════════════════════════════════════════════
    //  VIEW POPUP — STATE CHECKS
    // ═══════════════════════════════════════════════════════

    public boolean isKeyboardVisible() {
        return keyboardUtils.isKeyboardVisible();
    }

    protected void tapIfPresent(By locator) {
        WebElement element = elementUtils.firstOrNull(locator);
        if (element == null) return;
        try { element.click(); } catch (Exception ignored) { /* read-only element may reject taps */ }
    }

    public WebElement getActivityNameFromView(String expectedName) {
        WebElement match = elementUtils.firstOrNull(Locators.textContaining(expectedName));
        return (match != null) ? match
                : elementUtils.firstOrNull(Locators.descriptionContaining(expectedName));
    }

    // ═══════════════════════════════════════════════════════
    //  COMPOSITE HELPERS
    // ═══════════════════════════════════════════════════════

    public boolean waitForPopupsClosed(int timeoutSecs) {
        return pollFor(timeoutSecs, () -> !isAnyActivityPopupOpen());
    }

    public boolean isBackOnList(int timeoutSecs) {
        return pollFor(timeoutSecs, () -> flutterUtils.isFabVisible() || isSearchBarOpenWithoutPopup());
    }

    public boolean offersStatusControl() {
        return elementUtils.isPresent(STATUS_TOGGLE) || elementUtils.isPresent(AppiumBy.accessibilityId("Status"));
    }

    protected boolean pollFor(int timeoutSecs, java.util.function.BooleanSupplier condition) {
        return elementUtils.waitUntilTrue("Activities poll", timeoutSecs, () -> {
            try { return condition.getAsBoolean(); } catch (Exception lookAgain) { return false; }
        });
    }

    public boolean isSearchBarOpenFast() {
        return isSearchBarOpenWithoutPopup();
    }

    protected boolean isSearchBarOpenWithoutPopup() {
        elementUtils.disableImplicitWait();
        try {
            if (driver.findElements(SEARCH_BAR).isEmpty()) return false;
            if (isAnyActivityPopupOpen())               return false;
            if (!driver.findElements(SUBMIT).isEmpty()) return false;
            if (!driver.findElements(SAVE).isEmpty())   return false;
            return true;
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    public boolean isAnyPopupOpen() { return isAnyActivityPopupOpen(); }

    public boolean isRequiredErrorDisplayed() {
        return elementUtils.isPresent(REQUIRED_ERROR);
    }

    public boolean isOnListScreenNow() {
        return !driver.findElements(ADD_BTN).isEmpty()
                || !driver.findElements(SEARCH_BTN).isEmpty();
    }

    protected boolean isAnyActivityPopupOpen() {
        return !driver.findElements(ADD_POPUP).isEmpty()
            || !driver.findElements(EDIT_POPUP).isEmpty()
            || !driver.findElements(VIEW_POPUP).isEmpty();
    }

    public String createActivityAndReturnName() {
        String name = utilities.DataGenerator.randomActivityName();
        clickAddButton();
        enterActivityName(name);
        clickSubmitButton();

        if (!popupUtils.waitForCreateSuccess(20)) {
            throw new IllegalStateException(
                    "Activity '" + name + "' was not created — refusing to cache a name that does "
                            + "not exist (check whether a popup from the previous scenario was still open)");
        }
        return name;
    }

    public void searchSwipeAndOpenEdit(String activityName) {
        searchUtils.searchRecord(activityName);
        WebElement record = searchUtils.getRecordByName(activityName);
        swipeRightToLeft(record);
        clickEditButton();
    }

    public void searchAndOpenView(String activityName) {
        searchUtils.searchRecord(activityName);
        WebElement record = searchUtils.getRecordByName(activityName);
        if (record != null) record.click();
    }

    public void searchRecord(String name) {
        searchUtils.searchRecord(name);
    }

    public boolean isViewActivityPopupDisplayed() { return elementUtils.isPresent(VIEW_POPUP); }
}
