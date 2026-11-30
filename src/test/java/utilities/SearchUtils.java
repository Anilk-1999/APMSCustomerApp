package utilities;

import utilities.Locators;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Centralized search-bar operations for list screens.
 * PERFORMANCE DESIGN:
 * - isSearchBarOpen(): ONE disable + ONE restore for 3 findElements() checks
 */
public class SearchUtils {

    private final AndroidDriver  driver;
    private final ElementUtils   elementUtils;

    // Search bar = EditText visible WITHOUT a popup (Submit/Save absent)
    // that id, and Activity, Holiday and Machine Group are already green. By.className is a
    // native UiAutomator strategy, not an xpath, so it is not the cost it looks like — measure
    private static final By SEARCH_BAR    = By.className("android.widget.EditText");
    private static final By SUBMIT_BUTTON = AppiumBy.accessibilityId("Submit");
    private static final By SAVE_BUTTON   = AppiumBy.accessibilityId("Save");

    // X button on the right side of the search field.
    // Anchored relative to the EditText so it can never accidentally match a list record.
    private static final By SEARCH_CLOSE_X = AppiumBy.xpath(
            "//android.widget.EditText/following-sibling::android.view.View "
          + "| //android.widget.EditText/../android.view.View");

    // Normal list-screen signals.
    // BOTTOM_BAR_ADD is the real resource-id and the only reliable one: the legacy FAB_ADD
    // description is "Add" (not "+ Add") on a non-clickable wrapper, so it never matches and
    private static final By BOTTOM_BAR_ADD = Locators.BOTTOM_BAR_ADD;
    private static final By FAB_ADD    = AppiumBy.androidUIAutomator("new UiSelector().description(\"+ Add\")");
    private static final By BTN_FILTER = Locators.BOTTOM_BAR_FILTER;
    private static final By BTN_SORT   = Locators.BOTTOM_BAR_SORT;
    private static final By BTN_SEARCH = Locators.BOTTOM_BAR_SEARCH;

    public SearchUtils(AndroidDriver driver) {
        this.driver       = driver;
        this.elementUtils = new ElementUtils(driver);
    }

    // ═══════════════════════════════════════════════════════
    //  STATE DETECTION
    // ═══════════════════════════════════════════════════════

    /**
     * True when the search bar (EditText) is visible and no popup is open.
     * BATCH PATTERN: implicit wait disabled ONCE before all three findElements()
     * calls, restored ONCE after — 2 extra Appium calls total, not 6.
     */
    /** What the search box currently holds, so a failure can say why the list looks filtered. */
    public String searchText() {
        try {
            WebElement box = driver.findElements(SEARCH_BAR).stream().findFirst().orElse(null);
            if (box == null) {
                return "";
            }
            String shown = box.getAttribute("text");
            return shown == null || "null".equals(shown) ? "" : shown;
        } catch (Exception gone) {
            return "";
        }
    }

    public boolean isSearchBarOpen() {
        elementUtils.disableImplicitWait();
        try {
            // Result cached in local list — not re-queried
            List<WebElement> searchBars = driver.findElements(SEARCH_BAR);
            if (searchBars.isEmpty()) return false;

            List<WebElement> submits = driver.findElements(SUBMIT_BUTTON);
            if (!submits.isEmpty()) return false;

            List<WebElement> saves = driver.findElements(SAVE_BUTTON);
            return saves.isEmpty();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    // ═══════════════════════════════════════════════════════
    //  OPEN / CLOSE
    // ═══════════════════════════════════════════════════════

    /**
     * Clicks the Search icon. Skips if the bar is already open.
     * One batch zero-wait block for the presence check + click.
     */
    public void openSearch() {
        elementUtils.disableImplicitWait();
        try {
            // The Search icon click can be swallowed by a post-action transition (e.g. the success
            // toast / list reload right after creating a record), so retry until the bar appears.
            for (int attempt = 0; attempt < 3; attempt++) {
                List<WebElement> searchBars = driver.findElements(SEARCH_BAR);
                if (!searchBars.isEmpty()) {
                    List<WebElement> submits = driver.findElements(SUBMIT_BUTTON);
                    List<WebElement> saves   = driver.findElements(SAVE_BUTTON);
                    if (submits.isEmpty() && saves.isEmpty()) return; // already in search mode
                }
                // Wait for the icon rather than sampling for it once: this runs straight after the
                // list has reloaded, and a list still rendering publishes no toolbar at all. When it
                // never comes, the next attempt looks again.
                WebElement icon = elementUtils.waitUntil("Search icon", 5, d -> {
                    try {
                        List<WebElement> found = d.findElements(Locators.BOTTOM_BAR_SEARCH);
                        return found.isEmpty() ? null : found.get(0);
                    } catch (Exception notYet) {
                        return null;
                    }
                });
                if (icon != null) { try { icon.click(); } catch (Exception ignored) { /* retry */ } }
                boolean opened = elementUtils.waitUntilTrue("search bar open", 3, () -> {
                    try { return !driver.findElements(SEARCH_BAR).isEmpty(); } catch (Exception notYet) { return false; }
                });
                if (opened) return;                          // bar opened
                // swallowed click — loop and retry
            }
            // Never return quietly. A caller that believes it searched then reads the UNFILTERED
            // list and reports a record it never looked for as missing.
            throw new org.openqa.selenium.NoSuchElementException(
                    "Search bar did not open after 3 attempts — the list screen never published its"
                    + " Search control, so no search was performed");
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /**
     * Exits search mode without navigating away from the current list screen.
     * Strategy (app UI only — the system Back key is banned framework-wide):
     * 1. Clear the EditText content and hide the keyboard.
     */
    public void exitSearchMode() {
        if (!isSearchBarOpen()) return;
        WebElement input = elementUtils.waitForFirst(SEARCH_BAR, 3);
        if (input != null) try { input.clear(); } catch (Exception ignored) {}
        new KeyboardUtils(driver).dismissKeyboardWithoutBack();
        // Close via the search bar's own X button — never the system Back key
        clickSearchCloseXIfOpen();
        elementUtils.waitForAbsence(SEARCH_BAR, 5);
    }

    // ═══════════════════════════════════════════════════════
    //  GLOBAL SEARCH CLOSE — X BUTTON (all modules except Activity)
    // ═══════════════════════════════════════════════════════

    /** True when the search bar is open on a list screen (alias for isSearchBarOpen). */
    public boolean isSearchOpen() {
        return isSearchBarOpen();
    }

    /**
     * Clicks the X button to close the search bar.
     * Flutter X button first clears text, then on a second click closes the bar.
     * Handles both cases: click once, check if still open, click again if needed.
     */
    public void clickSearchCloseXIfOpen() {
        // Tap the DEDICATED close button (right of the field). Flutter often ignores Selenium
        // .click(), so this is a coordinate gesture, retried up to 3x and verified after each tap.
        // No Back-key fallback, so a genuine close-button failure still surfaces.
        // One open-check, then the absence wait's own answer: re-asking isSearchBarOpen() before
        // every tap cost 3 lookups (0.5-3 s) a time.
        boolean wasOpen = isSearchBarOpen();
        boolean open = wasOpen;
        for (int i = 0; i < 3 && open; i++) {
            clickSearchCloseX();
            open = !elementUtils.waitForAbsence(SEARCH_BAR, 3);
        }
        // Closing the bar does not always put the keyboard away, and while it is up the list's bottom
        // toolbar is not drawn. It usually slides away by itself once the field loses focus, so only
        // one still up after that is dismissed. Both checks are one id lookup each (KeyboardUtils).
        KeyboardUtils keyboard = new KeyboardUtils(driver);
        if (wasOpen && keyboard.isKeyboardVisible() && !keyboard.waitForKeyboardGone(2)) {
            keyboard.dismissKeyboardWithoutBack();
        }
    }

    /**
     * Ensures search is closed — delegates to clickSearchCloseXIfOpen for consistency.
     * Called from "search field should be closed" step as a safety retry.
     */
    public void ensureSearchClosed() {
        clickSearchCloseXIfOpen();
    }

    /**
     * Polls up to 5 s for the list screen to be in normal (non-search) state.
     * Returns true when FAB, Filter, Sort, Search, or "Add" button is visible.
     * Users module uses an "Add" bottom-bar button (not "+ Add" FAB).
     */
    private static org.openqa.selenium.Point lastKnownToolbarSearch;

    private void rememberToolbarPosition() {
        try {
            java.util.List<org.openqa.selenium.WebElement> s = driver.findElements(BTN_SEARCH);
            if (s.isEmpty()) return;
            org.openqa.selenium.Rectangle r = s.get(0).getRect();
            lastKnownToolbarSearch = new org.openqa.selenium.Point(
                    r.getX() + r.getWidth() / 2, r.getY() + r.getHeight() / 2);
        } catch (Exception stale) { /* keep whatever we had */ }
    }

    /**
     * Wakes the list's bottom toolbar back into the accessibility tree.
     * After the Action Menus bottom sheet closes, this app draws the toolbar perfectly well but
     * never re-publishes its semantics, so every query for it comes back empty while the strip is
     */
    /**
     * Pokes the bottom toolbar strip to make the app re-publish it to the accessibility tree.
     * App defect: after a sheet or popup closes the toolbar is still PAINTED but missing from the
     * tree, so "Add"/"Search" cannot be found until something touches it.
     */
    public boolean wakeBottomToolbar() {
        if (lastKnownToolbarSearch == null) return false;
        try {
            driver.executeScript("mobile: clickGesture", java.util.Map.of(
                    "x", lastKnownToolbarSearch.getX(), "y", lastKnownToolbarSearch.getY()));
            if (!isSearchBarOpen()) return false;      // the poke did nothing — really not there
            clickSearchCloseXIfOpen();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean verifyModuleListNormalState() {
        // The bottom toolbar is not drawn while the soft keyboard is up, so put it away before
        // deciding the list never came back — otherwise a leftover keyboard reads as a broken list.
        new KeyboardUtils(driver).dismissKeyboardWithoutBack();
        elementUtils.disableImplicitWait();
        try {
            // After closing search the list re-renders: a 5 s budget failed while the very next assertion
            // passed, and on a slow backend (Health run172) the skeleton rows were still loading at 10 s.
            // The wait returns the moment the toolbar is back, so the longer budget costs nothing when fast.
            elementUtils.require("list toolbar", 20, d -> {
                if (!d.findElements(BOTTOM_BAR_ADD).isEmpty())                        return Boolean.TRUE;
                if (!d.findElements(FAB_ADD).isEmpty())                               return Boolean.TRUE;
                if (!d.findElements(BTN_FILTER).isEmpty())                            return Boolean.TRUE;
                if (!d.findElements(BTN_SORT).isEmpty())                              return Boolean.TRUE;
                if (!d.findElements(BTN_SEARCH).isEmpty())                            return Boolean.TRUE;
                // Users list uses "Add" in the bottom toolbar (no "+" prefix)
                if (!d.findElements(Locators.BOTTOM_BAR_ADD).isEmpty())       return Boolean.TRUE;
                return null;
            });
            rememberToolbarPosition();
            return true;
        } catch (Exception notInTheTree) {
            // Drawn but unpublished? Poke the strip and ask once more.
            if (!wakeBottomToolbar()) return false;
            boolean back = !driver.findElements(BOTTOM_BAR_ADD).isEmpty()
                    || !driver.findElements(BTN_SEARCH).isEmpty();
            if (back) {
                System.out.println("[SearchUtils] the bottom toolbar was drawn but missing from the"
                        + " accessibility tree — poking it brought it back (app a11y defect)");
                rememberToolbarPosition();
            }
            return back;
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /**
     * Closes the search bar (if open) then verifies the module list is in normal state.
     * Use at the start of a step that expects to be on a clean list screen.
     */
    public void ensureModuleListReady() {
        ensureSearchClosed();
        verifyModuleListNormalState();
    }

    /**
     * Clicks the X (clear) button on the right side of the search field via XPath sibling.
     */
    private void clickSearchCloseX() {
        elementUtils.disableImplicitWait();
        try {
            List<WebElement> edits = driver.findElements(SEARCH_BAR);
            if (edits.isEmpty()) return;
            org.openqa.selenium.Rectangle er = edits.get(0).getRect();
            int editRight = er.getX() + er.getWidth();
            int editTop = er.getY();
            int editBottom = er.getY() + er.getHeight();
            // Two sibling Views flank the field: the in-field CLEAR X sits INSIDE (x < editRight) and
            // only shows when there's text; the dedicated CLOSE button sits to the RIGHT (x >= editRight).
            // CRITICAL: candidates must be in the SAME VERTICAL BAND as the EditText — the list-header
            WebElement close = null; int maxX = Integer.MIN_VALUE;
            for (WebElement v : driver.findElements(SEARCH_CLOSE_X)) {
                try {
                    org.openqa.selenium.Rectangle r = v.getRect();
                    int centerY = r.getY() + r.getHeight() / 2;
                    if (centerY < editTop || centerY > editBottom) continue;   // outside the field's band
                    if (r.getX() >= editRight - 5 && r.getX() > maxX) { maxX = r.getX(); close = v; }
                } catch (Exception ignored) { /* stale element — skip */ }
            }
            if (close != null) tapElementGesture(close);
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /** Taps an element via Appium's element-anchored clickGesture (Flutter often ignores .click()). */
    private void tapElementGesture(WebElement el) {
        try {
            java.util.Map<String, Object> args = new java.util.HashMap<>();
            args.put("elementId", ((org.openqa.selenium.remote.RemoteWebElement) el).getId());
            driver.executeScript("mobile: clickGesture", args);
        } catch (Exception e) {
            try { el.click(); } catch (Exception ignored) { /* surfaced by the post-tap absence check */ }
        }
    }

    // ═══════════════════════════════════════════════════════
    //  FULL SEARCH FLOW
    // ═══════════════════════════════════════════════════════

    /**
     * Full search flow: open bar → get EditText → tap → clear → type, then confirm it landed.
     * The EditText reference comes from waitForFirst(), which disables the implicit wait for the
     * whole poll rather than per findElements call.
     */
    public void searchRecord(String text) {
        openSearch();
        KeyboardUtils keyboardUtils = new KeyboardUtils(driver);
        for (int attempt = 0; attempt < 3; attempt++) {
            // waitForFirst() disables implicit wait for the entire poll, restores after.
            WebElement input = elementUtils.waitForFirst(SEARCH_BAR, 10);
            if (input == null) {
                throw new org.openqa.selenium.NoSuchElementException(
                        "Search field is not on screen, so \"" + text + "\" was never searched for");
            }
            keyboardUtils.clearAndType(input, text);
            if (searchFieldHasExactly(text)) return;
            System.out.println("[SearchUtils] Search term did not land cleanly — retyping: " + text);
        }
        // Fail here rather than let the caller read an UNFILTERED list and report the record missing.
        throw new IllegalStateException(
                "Search term \"" + text + "\" never landed in the search field after 3 attempts;"
                + " the field holds \"" + currentSearchText() + "\"");
    }

    /** What the search field currently holds, for a failure message. */
    private String currentSearchText() {
        WebElement input = elementUtils.waitForFirst(SEARCH_BAR, 2);
        if (input == null) return "<field gone>";
        try { return String.valueOf(input.getAttribute("text")); }
        catch (Exception e) { return "<unreadable>"; }
    }

    /**
     * Re-reads the field (the earlier reference may be stale) and requires an EXACT match.
     * "contains" is not good enough: the failure being guarded against is clear() leaving the
     * previous term in place, which yields "oldNameNewName" — that contains the new term, so a
     */
    private boolean searchFieldHasExactly(String text) {
        WebElement input = elementUtils.waitForFirst(SEARCH_BAR, 3);
        if (input == null) return false;
        try {
            String actual = input.getAttribute("text");
            return actual != null && actual.trim().equals(text.trim());
        } catch (Exception e) {
            return false;
        }
    }

    // ═══════════════════════════════════════════════════════
    //  INDIVIDUAL FIELD OPERATIONS (used by ActivityPage direct callers)
    // ═══════════════════════════════════════════════════════

    public void tapSearchInput() {
        WebElement input = elementUtils.waitForFirst(SEARCH_BAR, 10);
        if (input != null) { try { input.click(); } catch (Exception ignored) {} }
    }

    public void clearSearch() {
        WebElement input = elementUtils.waitForFirst(SEARCH_BAR, 10);
        if (input != null) { try { input.clear(); } catch (Exception ignored) {} }
    }

    /**
     * Types the search term and proves the WHOLE term landed.
     *
     * This used to be a bare {@code sendKeys} with the result thrown away: no check that the
     * field was even there, an empty catch around the typing, and nothing comparing the field
     * against the text. Flutter drops characters from a fast {@code sendKeys}, so the field could
     * end up holding just the first letter — searching for "S" instead of "Shift_1042_xyz" — and
     * the caller then read a list filtered by the wrong term and judged a record missing or
     * present on that basis.
     *
     * Same contract as {@link #searchRecord(String)}: retype up to three times, then fail loudly.
     */
    public void typeSearchText(String text) {
        KeyboardUtils keyboardUtils = new KeyboardUtils(driver);
        for (int attempt = 1; attempt <= 3; attempt++) {
            WebElement input = elementUtils.waitForFirst(SEARCH_BAR, 10);
            if (input == null) {
                throw new org.openqa.selenium.NoSuchElementException(
                        "Search field is not on screen, so \"" + text + "\" was never typed");
            }
            keyboardUtils.clearAndType(input, text);
            if (searchFieldHasExactly(text)) {
                keyboardUtils.dismissKeyboardWithoutBack();
                return;
            }
            System.out.println("[SearchUtils] Search term did not land cleanly — retyping: " + text);
        }
        throw new IllegalStateException(
                "Search term \"" + text + "\" never landed in the search field after 3 attempts;"
                + " the field holds \"" + currentSearchText() + "\"");
    }

    // ═══════════════════════════════════════════════════════
    //  RECORD RETRIEVAL
    // ═══════════════════════════════════════════════════════

    /**
     * Returns the first list record whose content-desc contains the given name.
     * Delegates to elementUtils.waitForFirst() which:
     * - Disables implicit wait ONCE before the WebDriverWait loop starts
     */
    public WebElement getRecordByName(String name) {
        return getRecordByName(name, 15);
    }

    /**
     * Same lookup with a caller-chosen budget. Absence assertions ("record must NOT be there")
     * pay the full timeout every single time, so they pass a short one instead of 15 s.
     */
    public WebElement getRecordByName(String name, int timeoutSecs) {
        return elementUtils.waitForFirst(
                AppiumBy.androidUIAutomator(
                        "new UiSelector().descriptionContains(\"" + name + "\")"),
                timeoutSecs);
    }

    /**
     * How many list rows carry this name. A "no duplicate record was created" assertion needs a
     * COUNT - getRecordByName returns the first match and so cannot tell one row from three.
     * Call it with the list already filtered to the name (searchRecord) so virtualization cannot
     */
    public int countRecordsByName(String name) {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().descriptionContains(\"" + name + "\")")).size();
        } catch (Exception listGone) {
            return 0;
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }
}
