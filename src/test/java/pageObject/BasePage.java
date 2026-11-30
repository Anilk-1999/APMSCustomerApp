package pageObject;

import utilities.Locators;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import utilities.*;

import java.time.Duration;
import java.util.List;

/**
 * Abstract base for all Page Objects.
 *
 * Provides protected convenience wrappers so page classes never interact with
 * the driver, wait strategy, or swipe helper directly — all infrastructure
 * lives here.
 *
 * WAIT STRATEGY (enterprise rule — global implicit wait = 0):
 *  - Use elementUtils.isPresent()        for instant absence/presence checks
 *  - Use elementUtils.waitForPresence()  for polling until an element appears
 *  - Use elementUtils.waitForAbsence()   for polling until an element disappears
 *  - Use flutterUtils.waitForFab()       for post-action list-screen detection
 *  - PageFactory fields (via AppiumFieldDecorator 5 s) are still used for
 *    elements that are GUARANTEED present when the method is called (e.g. form
 *    fields inside an open popup). For optional/conditional elements use
 *    elementUtils.firstOrNull() instead of touching the PageFactory proxy.
 */
public abstract class BasePage {

    protected final AndroidDriver  driver;
    protected final SwipeHelper    swipeHelper;
    protected final ActionHelper   actionHelper;
    protected final ElementUtils   elementUtils;
    protected final SearchUtils    searchUtils;
    protected final PopupUtils     popupUtils;
    protected final FlutterUtils   flutterUtils;
    protected final KeyboardUtils  keyboardUtils;
    protected final RetryUtils     retryUtils;
    protected final ToastUtils     toastUtils;

    protected BasePage(AndroidDriver driver) {
        this.driver       = driver;
        this.swipeHelper  = new SwipeHelper(driver);
        this.actionHelper = new ActionHelper(driver);
        this.elementUtils = new ElementUtils(driver);
        this.searchUtils  = new SearchUtils(driver);
        this.popupUtils   = new PopupUtils(driver);
        this.flutterUtils = new FlutterUtils(driver);
        this.keyboardUtils = new KeyboardUtils(driver);
        this.retryUtils   = new RetryUtils(driver);
        this.toastUtils   = new ToastUtils(driver);

        // AppiumFieldDecorator 5 s: PageFactory proxies wait up to 5 s when an element is
        // absent. Use ONLY for elements that are expected to be present (form fields, buttons
        // inside a confirmed-open popup). For presence checks on optional elements, use
        // elementUtils.firstOrNull() or elementUtils.isPresent() instead.
        PageFactory.initElements(
                new AppiumFieldDecorator(driver, Duration.ofSeconds(5)), this);
    }

    // ── Tap / Click ───────────────────────────────────────────────────────────

    protected void tap(WebElement element) {
        actionHelper.tap(element);
    }

    /** W3C PointerInput tap at element center — use for Flutter widgets that ignore .click(). */
    protected void tapCenter(WebElement element) {
        actionHelper.tapCenter(element);
    }

    /** W3C PointerInput tap at absolute screen coordinates. */
    protected void tapAt(int x, int y) {
        actionHelper.tapAt(x, y);
    }

    /** mobile: clickGesture anchored to the element (elementId) — most reliable Flutter tap; lands on
     *  the widget itself (e.g. a CheckBox), immune to coordinate scaling. */
    protected void clickGestureElement(WebElement element) {
        actionHelper.clickGestureElement(element);
    }

    /** W3C touch tap with a real press → brief hold → release — for Flutter widgets (e.g. checkbox
     *  rows) that ignore the instantaneous clickGesture/.click() but fire on a held finger tap. */
    protected void tapElementRealistic(WebElement element) {
        utilities.ActionTimeline.run("tap", "element", () -> actionHelper.tapElementRealistic(element));
    }

    /** W3C realistic (press → hold → release) tap at absolute screen coordinates — for Flutter
     *  Row(Text, Switch) tiles where only the trailing Switch (right edge) carries the gesture. */
    protected void tapAtRealistic(int x, int y) {
        utilities.ActionTimeline.run("tap", x + "," + y, () -> actionHelper.tapAtRealistic(x, y));
    }

    /**
     * Taps a control the step requires, and fails loudly when it is not there.
     *
     * This replaces the shape {@code WebElement e = waitForFirst(LOC, 10); if (e != null) e.click();},
     * which hid two faults at once. A control that never rendered did nothing and reported nothing,
     * so the step passed having performed no action. And Flutter drops a synthetic {@code click()}
     * without throwing, so even a control that WAS found could go untapped and still look fine.
     *
     * @param what how to name the control in the failure, e.g. "the Blood Group dropdown"
     */
    protected void tapRequired(By locator, String what) {
        WebElement element = elementUtils.waitForFirst(locator, 10);
        if (element == null) {
            throw new NoSuchElementException(
                    what + " is not on screen, so it was never tapped. On screen: "
                    + visibleMessages());
        }
        tapElementRealistic(element);
    }

    /**
     * Types into the field holding the focus when the field itself cannot be reached (it is behind the keyboard).
     * One adb "input text" for the whole value, about 1.5 s; W3C key actions cost about 0.3 s a character (Address
     * Line II, 14 characters: 5.2 s, timeline 125943). A value with characters "input text" would mangle, or a server
     * started without adb_shell, goes key by key as before. The caller reads the field back either way.
     */
    private void typeIntoFocusedField(String previous, String value) {
        if (previous != null && !previous.isEmpty()) {
            new org.openqa.selenium.interactions.Actions(driver).keyDown(org.openqa.selenium.Keys.CONTROL).sendKeys("a")
                    .keyUp(org.openqa.selenium.Keys.CONTROL).sendKeys(org.openqa.selenium.Keys.BACK_SPACE).perform();
        }
        if (value == null) return;
        if (SHELL_TYPABLE.matcher(value).matches() && typedWithShell(value)) return;
        for (int from = 0; from < value.length(); from += 40) {
            new org.openqa.selenium.interactions.Actions(driver).sendKeys(value.substring(from, Math.min(value.length(), from + 40))).perform();
        }
    }

    // What adb's "input text" passes through unchanged ("%s" stands for a space); anything else goes key by key.
    private static final java.util.regex.Pattern SHELL_TYPABLE = java.util.regex.Pattern.compile("[A-Za-z0-9 .,@_+-]+");

    private boolean typedWithShell(String value) {
        try {
            driver.executeScript("mobile: shell", java.util.Map.of(
                    "command", "input", "args", List.of("text", value.replace(" ", "%s"))));
            return true;
        } catch (RuntimeException notAllowed) {
            return false;       // the Appium server was started without --allow-insecure=adb_shell
        }
    }

    /**
     * Taps a control that opens a popup or form, and taps once more when nothing opened: a tap that
     * lands while the list is still settling is dropped. Never taps again once the popup is there.
     */
    protected boolean tapUntilOpens(By control, By opened, String what) {
        for (int attempt = 1; attempt <= 2; attempt++) {
            if (!driver.findElements(opened).isEmpty()) return true;
            tapRequired(control, what);
            if (elementUtils.waitForPresence(opened, attempt == 1 ? 8 : 15)) return true;
        }
        return false;
    }

    /** Double-tap a single element as one fast gesture (simulates an accidental rapid double-tap). */
    protected void doubleClickGestureElement(WebElement element) {
        actionHelper.doubleClickGestureElement(element);
    }

    /** Drag between absolute screen coordinates (e.g. swipe-dismiss a toast/banner). */
    protected void dragFromTo(int startX, int startY, int endX, int endY) {
        actionHelper.dragFromTo(startX, startY, endX, endY);
    }

    // ── Text input ────────────────────────────────────────────────────────────

    protected void clearAndType(WebElement element, String text) {
        actionHelper.clearAndType(element, text);
    }

    protected void typeText(WebElement element, String text) {
        actionHelper.typeText(element, text);
    }

    protected void clearField(WebElement element) {
        actionHelper.clearField(element);
    }

    // ── Read ──────────────────────────────────────────────────────────────────

    protected String getText(WebElement element) {
        return actionHelper.getText(element);
    }

    // ── Toggle ────────────────────────────────────────────────────────────────

    protected void enableToggle(WebElement toggle) {
        actionHelper.enableToggle(toggle);
    }

    protected void disableToggle(WebElement toggle) {
        actionHelper.disableToggle(toggle);
    }

    protected void clickToggle(WebElement toggle) {
        actionHelper.clickToggle(toggle);
    }

    protected boolean isToggleOn(WebElement toggle) {
        return actionHelper.isToggleOn(toggle);
    }

    // ── State checks (PageFactory proxy — use for guaranteed-present elements) ─

    protected boolean isDisplayed(WebElement element) {
        return actionHelper.isDisplayed(element);
    }

    protected boolean isEnabled(WebElement element) {
        return actionHelper.isEnabled(element);
    }

    // ── Zero-wait presence check (use for optional / conditional elements) ─────

    /** Instant true/false — never blocks. Replaces isDisplayed() for optional elements. */
    protected boolean isPresent(By locator) {
        return elementUtils.isPresent(locator);
    }

    /** First matching element or null — never blocks. */
    protected WebElement firstOrNull(By locator) {
        return elementUtils.firstOrNull(locator);
    }

    /** Polls until element appears, returns element or null. */
    protected WebElement waitForFirst(By locator, int timeoutSecs) {
        return elementUtils.waitForFirst(locator, timeoutSecs);
    }

    // ── Scroll / Swipe ────────────────────────────────────────────────────────

    protected void scrollDown() {
        swipeHelper.scrollDown();
    }

    protected void scrollUp() {
        swipeHelper.scrollUp();
    }

    protected void scrollUntilVisible(WebElement element) {
        swipeHelper.scrollUntilVisible(element);
    }

    /**
     * Scrolls until something reading {@code text} is on screen, by gesture.
     *
     * NOT UiScrollable.scrollIntoView, which is what this used to call: that crashes the
     * UiAutomator2 instrumentation outright (proved in logcat), and the session it takes down
     * gets reported as "socket hang up" somewhere unrelated. Gesture scrolling only.
     */
    protected void scrollToText(String text) {
        By byText = utilities.Locators.textContaining(text);
        By byDescription = utilities.Locators.descriptionContaining(text);
        for (int step = 0; step < 8; step++) {
            if (elementUtils.isPresent(byText) || elementUtils.isPresent(byDescription)) {
                return;
            }
            scrollInsideScrollableStep();
        }
        if (!elementUtils.isPresent(byText) && !elementUtils.isPresent(byDescription)) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "Nothing reading \"" + text + "\" came into view after scrolling. On screen: "
                    + visibleMessages());
        }
    }

    protected void swipeRightToLeft(WebElement element) {
        swipeHelper.swipeRightToLeft(element);
    }

    protected void swipeLeftToRight(WebElement element) {
        swipeHelper.swipeLeftToRight(element);
    }

    protected void longPress(WebElement element) {
        swipeHelper.longPress(element);
    }

    // ── Wait on an element already found (throw on timeout) ───────────────────

    protected void waitForVisibility(WebElement element) {
        elementUtils.requireVisible(element, 15);
    }

    protected void waitForVisibility(WebElement element, int timeoutSeconds) {
        elementUtils.requireVisible(element, timeoutSeconds);
    }

    protected void waitForClickability(WebElement element) {
        elementUtils.requireClickable(element, 15);
    }

    // ── List header count ─────────────────────────────────────────────────────

    /**
     * The count a list header carries once the list behind it has loaded. The header is not live:
     * it reads 0 while the list first loads, and after the search bar closes it keeps the FILTERED
     * count for another 1-2 s while its rows are already gone (measured 2026-10-31 on Operator
     * Team: field gone at +1.2 s, no rows and "1" until +2.4-3.1 s, then rows back and "10").
     * A noted count read in that window made the later "count unchanged" checks fail (1 vs 10).
     * The count is taken from two equal reads in a row with rows on screen; a list that is
     * genuinely empty never shows rows, so it returns its header's 0 once the timeout runs out.
     */
    protected int settledHeaderCount(String list, java.util.function.IntSupplier header, By rows, int timeoutSecs) {
        int[] previous = {-1};
        Integer settled = elementUtils.waitForValue(list + " header count with rows on screen", timeoutSecs, () -> {
            int now = elementUtils.isPresent(rows) ? header.getAsInt() : -1;
            boolean repeated = now > 0 && now == previous[0];
            previous[0] = now;
            return repeated ? now : -1;
        }, n -> n > 0);
        return settled != null && settled > 0 ? settled : header.getAsInt();
    }

    protected void hideKeyboard() {
        keyboardUtils.hideKeyboardSafely();
    }

    // ── UI back navigation (NEVER the Android system back button) ─────────────
    //
    // Rule (framework-wide): all backward navigation goes through the APP'S OWN UI —
    // the AppBar back arrow for full screens, the Cancel button for date pickers, and a
    // scrim tap for dropdown/bottom-sheet overlays. The system back button pops Flutter
    // routes unpredictably and is banned.

    /**
     * Taps the app's own AppBar back arrow (the "&lt;" at the top-left of every full screen).
     *
     * List screens give the arrow the resource-id {@code common_backButton}, so that is tried
     * first. The full-screen Add/Edit forms expose no id for it at all, and it carries no label
     * either, so those fall back to position: an unlabelled clickable Button in the top-left
     * corner, which no body control (the avatar pencil, say) can be. The corner is measured as a
     * fraction of the screen — fixed pixel thresholds held only for the one device they were read
     * from.
     *
     * Returns false when no arrow is on screen, e.g. on a popup.
     */
    public boolean clickAppBarBackArrow() {
        elementUtils.disableImplicitWait();
        try {
            WebElement byId = elementUtils.firstOrNull(utilities.Locators.BACK_BUTTON);
            if (byId != null) {
                tapElementRealistic(byId);
                return true;
            }
            Dimension screen = screenSize();
            for (WebElement candidate : driver.findElements(By.xpath(
                    "//android.widget.Button[@clickable='true' and not(@content-desc)]"))) {
                try {
                    Point corner = candidate.getLocation();
                    if (corner.getY() < screen.getHeight() / 5 && corner.getX() < screen.getWidth() / 4) {
                        tapElementRealistic(candidate);
                        return true;
                    }
                } catch (Exception ignored) { /* stale — try next candidate */ }
            }
            // Some screens expose the arrow with an explicit "Back" label
            for (WebElement labelled : driver.findElements(utilities.Locators.descriptionMatching("Back|back"))) {
                try { tapElementRealistic(labelled); return true; } catch (Exception ignored) { /* stale — try next */ }
            }
            return false;
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /**
     * Dismisses a modal overlay (dropdown menu, bottom sheet, dialog) the way a user does —
     * tapping the dimmed scrim OUTSIDE it. Use ONLY when an overlay is confirmed open.
     *
     * Y = 16% of screen height — DELIBERATELY below the top band: live factory notifications pop
     * heads-up BANNERS at ~7-10% height and the unit-selector title ("APMS-…") sits at ~7%; a tap
     * there opens the notification / unit picker instead of dismissing the overlay. 16% is still
     * well above bottom sheets, centered dialogs, and dropdown menus (all render at ≥25% height).
     */
    public void tapScrimToDismissOverlay() {
        org.openqa.selenium.Point at = neutralTitleStripPoint();
        actionHelper.tapAt(at.getX(), at.getY());
    }

    /**
     * A point in the title strip that no control occupies.
     *
     * Every "tap somewhere harmless near the top" used the HORIZONTAL CENTRE at 12% or 16% of the
     * screen height. Measured against the real tree, the unit selector occupies [183,163][537,225]
     * on a 720x1380 viewport — so both of those points land INSIDE changeUnit_selectorBtn and
     * opened the change-unit picker instead of dismissing anything. Switching unit changes which
     * records exist, so this could empty a list mid-scenario. The far left is no better: the back
     * button is there.
     *
     * The selector is centred and the back button is on the left, which leaves the RIGHT end of
     * the same band free. The band is measured off the selector itself rather than guessed from a
     * percentage, so it holds on any screen size.
     */
    protected org.openqa.selenium.Point neutralTitleStripPoint() {
        org.openqa.selenium.Dimension screen = screenSize();
        int x = screen.getWidth() - Math.max(24, (int) (screen.getWidth() * 0.05));
        int y = (int) (screen.getHeight() * 0.12);
        WebElement unitSelector = elementUtils.firstOrNull(Locators.UNIT_SELECTOR);
        if (unitSelector != null) {
            try {
                org.openqa.selenium.Rectangle box = unitSelector.getRect();
                y = box.getY() + box.getHeight() / 2;
                x = Math.max(x, box.getX() + box.getWidth() + 20);
                x = Math.min(x, screen.getWidth() - 8);
            } catch (org.openqa.selenium.WebDriverException gone) {
                // The selector left the tree between the look and the read; the percentages above
                // still give a point at the right-hand end, clear of both controls.
            }
        }
        return new org.openqa.selenium.Point(x, y);
    }

    // ── Toast handling (generic, fast — see ToastUtils) ───────────────────────

    /** Fast toast verification: ONE combined text+desc poll (200 ms), returns on first appearance. */
    public boolean verifyToastDisplayed(String message, int timeoutSecs) {
        return toastUtils.isToastDisplayed(message, timeoutSecs);
    }

    /** Swipe-dismisses a visible toast IMMEDIATELY (no auto-expiry wait); instant no-op if absent. */
    public void dismissToastMessage(String message) {
        toastUtils.dismissToastIfPresent(message);
    }

    /** Verify + immediately dismiss in one call — the next step never waits on the toast. */
    public boolean verifyAndDismissToast(String message, int timeoutSecs) {
        return toastUtils.verifyAndDismissToast(message, timeoutSecs);
    }

    // ── Global search close (X button) — all modules except Activity ─────────

    /** True when the search bar is open on a list screen (no popup). */
    public boolean isSearchOpen() {
        return searchUtils.isSearchOpen();
    }

    /** Clicks the X button on the right of the search field if currently open. */
    public void clickSearchCloseXIfOpen() {
        searchUtils.clickSearchCloseXIfOpen();
    }

    /**
     * Clicks the X button and waits for the list to return to normal state.
     * Does nothing if search is already closed.
     */
    public void ensureSearchClosed() {
        searchUtils.ensureSearchClosed();
    }

    /**
     * Polls up to 5 s for the list screen to be in normal state
     * (FAB, Filter, or Search button visible).
     */
    public boolean verifyModuleListNormalState() {
        return searchUtils.verifyModuleListNormalState();
    }

    /** Closes search (if open) then verifies the list is in normal state. */
    public void ensureModuleListReady() {
        searchUtils.ensureModuleListReady();
    }

    // ── Device metrics ────────────────────────────────────────────────────────
    //  Asked of the DEVICE, never hard-coded. A gesture that starts inside the status bar pulls
    //  the notification shade down over the app, every tap then lands on the shade, and the app
    //  ends up back at the login screen. A figure right for one screen is wrong on the next.

    // ── Gesture scrolling ─────────────────────────────────────────────────────
    //  UiScrollable.scrollIntoView / scrollToBeginning / flingToBeginning CRASH the UiAutomator2
    //  instrumentation on this app (proved in logcat). Everything here scrolls by drag instead.

    /** One coarse scroll step down, about a third of a screen, clear of the pinned bottom bar. */
    protected void scrollDownStep() {
        org.openqa.selenium.Dimension size = screenSize();
        int x = size.getWidth() / 2;
        verticalDrag(x, (int) (size.getHeight() * 0.78), (int) (size.getHeight() * 0.45));
    }

    /**
     * Whether this page scrolls with a finger drag that does not hold before it moves. mobile: dragGesture begins
     * with a press-and-hold: started on a text field it is a LONG PRESS, which focuses the field and raises the
     * "Paste" bubble, and that bubble then took the Submit taps (Add New User, 26 Nov, once no keyboard covered the
     * lower form). The finger drag also costs about 0.5 s where dragGesture cost 2.6 s. Off by default.
     */
    protected boolean dragsWithoutHold() { return true; }    // every page since 26 Nov; proven first on Health, Users, Operators

    /** One vertical drag of the page's kind: dragGesture, or the no-hold finger drag (dragsWithoutHold). */
    protected void verticalDrag(int x, int fromY, int toY) {
        if (dragsWithoutHold()) {
            noHoldDrag(x, fromY, toY);
            return;
        }
        driver.executeScript("mobile: dragGesture", java.util.Map.of(
                "startX", x, "startY", fromY, "endX", x, "endY", toY, "speed", 2000));
    }

    /** A finger drag with no hold before it moves, and a pause before it lifts so the list does not fling. */
    protected void noHoldDrag(int x, int fromY, int toY) {
        org.openqa.selenium.interactions.PointerInput finger = new org.openqa.selenium.interactions.PointerInput(
                org.openqa.selenium.interactions.PointerInput.Kind.TOUCH, "finger");
        org.openqa.selenium.interactions.PointerInput.Origin screen =
                org.openqa.selenium.interactions.PointerInput.Origin.viewport();
        org.openqa.selenium.interactions.Sequence drag = new org.openqa.selenium.interactions.Sequence(finger, 1)
                .addAction(finger.createPointerMove(Duration.ZERO, screen, x, fromY))
                .addAction(finger.createPointerDown(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()))
                .addAction(finger.createPointerMove(Duration.ofMillis(350), screen, x, toY))
                .addAction(new org.openqa.selenium.interactions.Pause(finger, Duration.ofMillis(150)))
                .addAction(finger.createPointerUp(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(drag));
    }

    /**
     * One scroll step inside the scrollable area on screen, rather than across the screen.
     *
     * A popup SHRINKS when the keyboard opens: the Add Product dialog becomes [18,233][703,1005]
     * and its form scrolls within [53,366][668,868]. A drag measured against the screen starts at
     * 78% of 1600 = y 1248, which is below the popup altogether, so it lands on the scrim and
     * scrolls nothing — the field stays under the keyboard, the tap that follows reopens the
     * keyboard over it, and the keystrokes go nowhere. Measuring the drag against the scroller's
     * own bounds keeps it inside the thing it is meant to move.
     */
    protected void scrollInsideScrollableStep() {
        org.openqa.selenium.WebElement scroller = elementUtils.firstOrNull(
                io.appium.java_client.AppiumBy.androidUIAutomator(
                        "new UiSelector().scrollable(true)"));
        if (scroller == null) {
            scrollDownStep();
            return;
        }
        org.openqa.selenium.Point at;
        org.openqa.selenium.Dimension size;
        try {
            at = scroller.getLocation();
            size = scroller.getSize();
        } catch (Exception rebuilt) {
            scrollDownStep();
            return;
        }
        if (size.getHeight() < 200) {
            scrollDownStep();
            return;
        }
        int x = at.getX() + size.getWidth() / 2;
        verticalDrag(x, at.getY() + (int) (size.getHeight() * 0.80), at.getY() + (int) (size.getHeight() * 0.20));
    }

    /**
     * One coarse scroll step up, INSIDE the scrollable where there is one.
     *
     * The fixed-coordinate version below starts its drag at bannerBandY + 6% of the screen — about
     * y196 on this device. The Add New User form's ScrollView begins at y261, with the screen title
     * sitting above it, so the drag started on the fixed header and moved nothing: every
     * scrollToTopByGesture on that form was a no-op.
     *
     * That is why a validation message could never be found. These forms are virtualised, so a
     * field scrolled above the fold is not in the accessibility tree at all — and after Submit the
     * form stands below User Name. The sweep "returned to the top", stayed exactly where it was,
     * and reported the message absent. It was absent; the field carrying it was never rendered.
     *
     * Mirrors scrollInsideScrollableStep, which already drags within the scroller for going down.
     */
    protected void scrollUpStep() {
        org.openqa.selenium.WebElement scroller = elementUtils.firstOrNull(
                io.appium.java_client.AppiumBy.androidUIAutomator(
                        "new UiSelector().scrollable(true)"));
        if (scroller != null) {
            try {
                org.openqa.selenium.Point at = scroller.getLocation();
                org.openqa.selenium.Dimension box = scroller.getSize();
                if (box.getHeight() >= 200) {
                    int cx = at.getX() + box.getWidth() / 2;
                    verticalDrag(cx, at.getY() + (int) (box.getHeight() * 0.20), at.getY() + (int) (box.getHeight() * 0.80));
                    return;
                }
            } catch (Exception rebuilt) { /* fall through to the screen-relative drag */ }
        }
        org.openqa.selenium.Dimension size = screenSize();
        int x = size.getWidth() / 2;
        verticalDrag(x, contentTopY(), (int) (size.getHeight() * 0.72));
    }

    /**
     * The first y below the app's header strip — where a downward drag may safely begin.
     *
     * This drag used to start at {@code bannerBandY() + 6%} of the screen, about y196 here. The
     * change-unit selector occupies y163..225, so that start point was INSIDE it — and a
     * {@code dragGesture} opens with a press-and-hold, so every scroll-up attempt pressed the
     * selector and opened the "Select Unit" bottom sheet over the screen. Switching unit changes
     * which records exist, so this was not merely noisy.
     *
     * The selector is measured rather than assumed, so this holds on any screen size; where it is
     * absent the old percentage still applies, since nothing else sits in that band.
     */
    protected int contentTopY() {
        org.openqa.selenium.Dimension size = screenSize();
        int fallback = bannerBandY() + (int) (size.getHeight() * 0.06);
        WebElement unitSelector = elementUtils.firstOrNull(Locators.UNIT_SELECTOR);
        if (unitSelector == null) return fallback;
        try {
            org.openqa.selenium.Rectangle box = unitSelector.getRect();
            return Math.max(fallback, box.getY() + box.getHeight() + 20);
        } catch (org.openqa.selenium.WebDriverException gone) {
            return fallback;
        }
    }

    /**
     * Where the form is currently standing — cheap enough to take between gestures.
     *
     * Never returns the same value twice when it cannot read the screen, so an unreadable moment
     * is never mistaken for "the form did not move".
     */
    private static final org.openqa.selenium.By FIRST_FIELD_ANCHOR =
            io.appium.java_client.AppiumBy.androidUIAutomator(
                    "new UiSelector().className(\"android.widget.EditText\").instance(0)");

    // A READ-ONLY screen publishes no EditText at all — the View User screen has zero, every field
    // being a disabled android.view.View. Without a fallback the fingerprint is a fresh nanoTime
    // every call, two positions are never equal, and a sweep can never notice it has reached the
    // bottom: measured running all 10 steps over a screen that stopped moving at step 2.
    private static final org.openqa.selenium.By FIRST_HINT_ANCHOR =
            io.appium.java_client.AppiumBy.xpath("(//*[@hint!=''])[1]");

    protected String scrollPositionFingerprint() {
        elementUtils.disableImplicitWait();
        try {
            // ONE element by UiSelector, not a list by XPath. The XPath form
            // ("//android.widget.EditText | //android.widget.Button") makes UiAutomator2 serialise
            // the whole view hierarchy, and this runs twice per scroll step across every sweep in
            // the suite — enough extra load to help wedge the emulator mid-run. A UiSelector asks
            // the device for a single node instead.
            java.util.List<org.openqa.selenium.WebElement> anchor =
                    driver.findElements(FIRST_FIELD_ANCHOR);
            if (anchor.isEmpty()) anchor = driver.findElements(FIRST_HINT_ANCHOR);
            if (anchor.isEmpty()) return "?" + System.nanoTime();
            return anchor.get(0).getAttribute("hint") + "@" + anchor.get(0).getLocation().getY();
        } catch (Exception moving) {
            return "?" + System.nanoTime();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /**
     * Drags to the top, stopping as soon as the form stops moving.
     *
     * It used to drag maxSteps times unconditionally — ten gestures even when the form reached the
     * top on the second, which is seconds of nothing on every call that scrolls.
     */
    protected void scrollToTopByGesture(int maxSteps) {
        for (int i = 0; i < maxSteps; i++) {
            String before = scrollPositionFingerprint();
            scrollUpStep();
            if (scrollPositionFingerprint().equals(before)) return;
        }
    }

    /** Drags to the bottom, bounded. */
    protected void scrollToBottomByGesture(int maxSteps) {
        for (int i = 0; i < maxSteps; i++) {
            String before = scrollPositionFingerprint();
            scrollDownStep();
            if (scrollPositionFingerprint().equals(before)) return;
        }
    }

    /**
     * Scrolls DOWN until {@code by} renders. Returns false rather than throwing.
     * Keep {@code maxSteps} small for a popup list: every step is an Appium gesture, and a storm of
     * them is what wedges the UiAutomator2 server.
     */
    protected boolean scrollUntilRendered(org.openqa.selenium.By by, int maxSteps) {
        if (elementUtils.isPresent(by)) return true;
        String before = scrollPositionFingerprint();
        for (int i = 0; i < maxSteps; i++) {
            scrollDownStep();
            // Read where the form now stands BEFORE looking for the target. That round trip is
            // also the settle: a look taken the instant a drag returns finds nothing, because the
            // list is still animating and its rows are not in the accessibility tree yet. No
            // fixed wait is needed for it — and a fixed wait would cost a second on every step
            // that does not find the target, which is most of them.
            String after = scrollPositionFingerprint();
            if (elementUtils.isPresent(by)) return true;
            // The form did not move. Either it has reached its end, or something is eating the
            // gesture — and the gesture itself is capable of creating that something:
            // mobile: dragGesture begins with a press-and-hold, which on a text field is a LONG
            // PRESS. It selects a word and raises the app's Paste toolbar, and the nodes beneath
            // that toolbar leave the accessibility tree, so the next drag long-presses again and
            // the form never moves. An open keyboard does the same by covering the lower form.
            // Clear both, then try once with a swipe, which has no hold. Only if THAT fails to
            // move anything is the form genuinely at its end.
            if (after.equals(before)) {
                // Nothing was in the way, so the form really has reached its end.
                if (!dismissFloatingOverlays()) return false;
                // NOT an instant look: clearing an overlay repaints the form, and the nodes it was
                // covering are not back in the tree the moment the tap returns. A zero-timeout
                // read here answers "still missing" for a field that arrives a few hundred
                // milliseconds later — the same race that made Emergency No read as empty.
                if (elementUtils.waitForPresence(by, 2)) return true;
                before = scrollPositionFingerprint();
                continue;
            }
            before = after;
        }
        return false;
    }

    /**
     * As {@link #scrollUntilRendered}, but if the downward sweep misses it returns to the top and
     * sweeps again — for a long FORM where the target may be above where we started. Three times
     * the gestures, so only use it on a form, never on a popup list.
     */
    protected boolean scrollEitherWayUntilRendered(org.openqa.selenium.By by, int maxSteps) {
        if (scrollUntilRendered(by, maxSteps)) return true;
        scrollToTopByGesture(maxSteps);
        return scrollUntilRendered(by, maxSteps);
    }

    // ── Single-choice popup lists (Roles, Level) ──────────────────────────────
    //  1.0.25: Roles (Add / Edit User) and Level (Add / Edit Operator) open a list of Buttons over a
    //  full-screen "Dismiss" scrim, which takes the form out of the tree, and close themselves on a
    //  pick. A list taller than the room it has scrolls inside its own ScrollView: Roles holds 9 roles
    //  with about five drawn, so a role further down is not in the tree until the LIST is dragged. A
    //  drag measured on the screen starts outside the list and moves nothing.

    private static final By POPUP_LIST_ROWS = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.Button\").descriptionMatches(\".+\")");
    private static final By POPUP_LIST_SCROLLER = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.ScrollView\").scrollable(true)");

    /**
     * The rows of the open list as drawn now, top to bottom: label and its box on screen.
     *
     * Read from ONE page source, not row by row: the open list's scrim takes the form out of the tree, so the source is
     * small (0.2 s), where a label and a box per row cost 13 calls and 1.4-2 s a read (Roles, 6 rows drawn, Appium log
     * 26 Nov) - and every read is done twice to see the list has stopped moving.
     */
    private java.util.LinkedHashMap<String, org.openqa.selenium.Rectangle> popupRowsNow() {
        java.util.LinkedHashMap<String, org.openqa.selenium.Rectangle> rows = new java.util.LinkedHashMap<>();
        String source;
        try {
            source = driver.getPageSource();
        } catch (org.openqa.selenium.WebDriverException unreadable) {
            return rows;                       // the settle loop reads again
        }
        java.util.regex.Matcher node = POPUP_ROW_NODE.matcher(source);
        while (node.find()) {
            String tag = node.group();
            if (tag.contains("displayed=\"false\"")) continue;
            java.util.regex.Matcher desc = ROW_DESC.matcher(tag);
            java.util.regex.Matcher box = ROW_BOUNDS.matcher(tag);
            if (!desc.find() || !box.find()) continue;
            String label = unescapeXml(desc.group(1)).trim();
            if (label.isEmpty()) continue;
            int x1 = Integer.parseInt(box.group(1)), y1 = Integer.parseInt(box.group(2));
            int x2 = Integer.parseInt(box.group(3)), y2 = Integer.parseInt(box.group(4));
            // Selenium's Rectangle takes (x, y, HEIGHT, width)
            rows.put(label, new org.openqa.selenium.Rectangle(x1, y1, y2 - y1, x2 - x1));
        }
        return rows;
    }

    // A Button node of the page source; its attributes are read from the tag.
    private static final java.util.regex.Pattern POPUP_ROW_NODE =
            java.util.regex.Pattern.compile("<android\\.widget\\.Button\\b[^>]*>");
    private static final java.util.regex.Pattern ROW_DESC = java.util.regex.Pattern.compile("content-desc=\"([^\"]*)\"");
    private static final java.util.regex.Pattern ROW_BOUNDS =
            java.util.regex.Pattern.compile("bounds=\"\\[(\\d+),(\\d+)\\]\\[(\\d+),(\\d+)\\]\"");

    /** Reads until two reads in a row agree, so a list still moving after a drag is not taken as read. */
    private java.util.LinkedHashMap<String, org.openqa.selenium.Rectangle> settledPopupRows() {
        java.util.concurrent.atomic.AtomicReference<java.util.LinkedHashMap<String, org.openqa.selenium.Rectangle>>
                prior = new java.util.concurrent.atomic.AtomicReference<>(popupRowsNow());
        return elementUtils.waitForValue("popup list settled", 3, this::popupRowsNow,
                now -> !now.isEmpty() && now.equals(prior.getAndSet(now)));
    }

    /** The open list's own scroll box, or null when the whole list fits and nothing scrolls. */
    private org.openqa.selenium.Rectangle popupListBox() {
        WebElement scroller = elementUtils.firstOrNull(POPUP_LIST_SCROLLER);
        if (scroller == null) return null;
        try {
            return scroller.getRect();
        } catch (org.openqa.selenium.WebDriverException gone) {
            return null;
        }
    }

    /** One drag inside the list: {@code down} brings later rows up. A finger drag with no hold before
     *  it moves (dragGesture's press-and-hold is a long press on the row under it) and a pause before
     *  it lifts, so the list does not fling past rows. */
    private void dragPopupList(org.openqa.selenium.Rectangle box, boolean down) {
        int x = box.getX() + box.getWidth() / 2;
        int low = box.getY() + (int) (box.getHeight() * 0.80);
        int high = box.getY() + (int) (box.getHeight() * 0.20);
        noHoldDrag(x, down ? low : high, down ? high : low);
    }

    /** Every option of the open popup list, top to bottom, dragging the list to its end when it scrolls.
     *  Empty when no list opened. */
    protected List<String> popupListOptions() {
        if (!elementUtils.waitForPresence(POPUP_LIST_ROWS, 8)) return new java.util.ArrayList<>();
        java.util.LinkedHashMap<String, org.openqa.selenium.Rectangle> rows = settledPopupRows();
        java.util.LinkedHashSet<String> all = new java.util.LinkedHashSet<>(rows.keySet());
        org.openqa.selenium.Rectangle box = popupListBox();
        for (int step = 0; box != null && step < 12; step++) {
            dragPopupList(box, true);
            java.util.LinkedHashMap<String, org.openqa.selenium.Rectangle> now = settledPopupRows();
            all.addAll(now.keySet());
            if (now.equals(rows)) break;          // nothing moved: the end of the list
            rows = now;
        }
        return new java.util.ArrayList<>(all);
    }

    /**
     * Picks one of the options the open popup list draws whole, at random, other than {@code except} (may be null),
     * and returns it: the list is read once and the tap goes to the row of that read - no drag, no second read.
     */
    protected String pickAnyPopupListOption(String list, String except) {
        if (!elementUtils.waitForPresence(POPUP_LIST_ROWS, 8)) {
            throw new NoSuchElementException(list + ": the list did not open. On screen: " + visibleMessages());
        }
        java.util.LinkedHashMap<String, org.openqa.selenium.Rectangle> rows = settledPopupRows();
        List<String> whole = new java.util.ArrayList<>();
        for (String label : rows.keySet()) {
            if (rowFullyDrawn(label, rows) && !label.equals(except)) whole.add(label);
        }
        if (whole.isEmpty()) {
            throw new IllegalStateException(list + ": the list shows no option to pick"
                    + (except == null ? "" : " other than \"" + except + "\"") + ". It shows: " + rows.keySet());
        }
        String pick = whole.get(java.util.concurrent.ThreadLocalRandom.current().nextInt(whole.size()));
        org.openqa.selenium.Rectangle row = rows.get(pick);
        tapAtRealistic(row.getX() + row.getWidth() / 2, row.getY() + row.getHeight() / 2);
        return pick;
    }

    /** Taps {@code label} in the open popup list, dragging the list to it first - down to its end,
     *  then up - and fails with every option seen when the list has no such row. */
    protected void tapPopupListOption(String label, String list) {
        if (!elementUtils.waitForPresence(POPUP_LIST_ROWS, 8)) {
            throw new NoSuchElementException("The " + list + " list did not open, so \"" + label
                    + "\" was never picked. On screen: " + visibleMessages());
        }
        java.util.LinkedHashMap<String, org.openqa.selenium.Rectangle> rows = settledPopupRows();
        java.util.LinkedHashSet<String> seen = new java.util.LinkedHashSet<>(rows.keySet());
        org.openqa.selenium.Rectangle box = rowFullyDrawn(label, rows) ? null : popupListBox();
        boolean down = true;
        for (int step = 0; box != null && step < 24 && !rowFullyDrawn(label, rows); step++) {
            dragPopupList(box, down);
            java.util.LinkedHashMap<String, org.openqa.selenium.Rectangle> now = settledPopupRows();
            seen.addAll(now.keySet());
            if (now.equals(rows)) {               // an end of the list
                if (!down) break;                 // both ends seen
                down = false;
            }
            rows = now;
        }
        if (!rowFullyDrawn(label, rows)) {
            throw new NoSuchElementException("The " + list + " list offers no \"" + label
                    + "\", so it was never picked. The list offers: " + seen);
        }
        org.openqa.selenium.Rectangle row = rows.get(label);
        tapAtRealistic(row.getX() + row.getWidth() / 2, row.getY() + row.getHeight() / 2);
    }

    /**
     * Build 1.0.25: the shared Select sheets draw the record's code over its name - a row reads "#RMA0010", a line
     * break, then "bbb" - while the popup the pick lands in lists the name only. Returns the name: the text after a
     * leading "#..." line, or the label unchanged when it has none.
     */
    public static String nameBelowCode(String label) {
        if (label == null) return null;
        int cut = label.indexOf('\n');
        return cut > 0 && label.startsWith("#") ? label.substring(cut + 1).trim() : label;
    }

    /** A row the list's edge clips to a sliver is in the tree (Roles: "Quality" 3 px tall), but a tap
     *  on it can land on the scrim and close the list. */
    private static boolean rowFullyDrawn(String label, java.util.Map<String, org.openqa.selenium.Rectangle> rows) {
        org.openqa.selenium.Rectangle row = rows.get(label);
        if (row == null) return false;
        int tallest = rows.values().stream().mapToInt(org.openqa.selenium.Rectangle::getHeight).max().orElse(0);
        return row.getHeight() >= tallest * 0.9;
    }

    /**
     * Types {@code value} into a form field and PROVES it landed.
     *
     * The old shape — {@code if (f != null) { try { f.click(); f.clear(); f.sendKeys(v); } catch
     * (Exception ignored) {} }} — could fail four different ways in silence: field missing, typing
     * rejected, nothing verified, and a raw clear() that is a no-op on these Flutter inputs (so the
     * new text APPENDED to whatever was there). A form then reached Submit with an empty mandatory
     * field, the app answered "This field is required", and the scenario failed somewhere else.
     *
     * Accepts a shorter result than asked for: several fields cap their length, and the field is
     * then a prefix of the value.
     */
    /**
     * Types into a field that is expected to REFUSE the value (letters into a number-only field) and returns what it
     * then holds, claiming nothing: the step after it checks the refusal. typeInto would fail on the refusal itself
     * ("Emergency No holds \"\" after typing \"ABCDE\"", 26 Nov) before that check ran. The text still goes in
     * through a tapped, focused field, as a user's would.
     */
    protected String typeExpectingRefusal(org.openqa.selenium.By locator, String what, String value) {
        org.openqa.selenium.WebElement field = revealField(locator);
        if (field == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    what + " is not on screen, so \"" + value + "\" was never typed. On screen: " + visibleMessages());
        }
        tapElementRealistic(field);
        keyboardUtils.expectKeyboard();
        try {
            field.clear();
            field.sendKeys(value);
        } catch (org.openqa.selenium.WebDriverException refusedOrMoved) { /* what the field holds decides */ }
        closeKeyboardBeforeReadBack("reading back what " + what + " holds");
        revealAfterTyping(locator);
        return shownFieldText(locator);
    }

    protected void typeInto(org.openqa.selenium.By locator, String what, String value) {
        org.openqa.selenium.WebElement field = revealField(locator);
        if (field == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    what + " is not on screen, so \"" + value + "\" was never typed. On screen: "
                    + visibleMessages());
        }
        String wanted = value == null ? "" : value.trim();
        for (int attempt = 1; attempt <= 2; attempt++) {
            field = bringAboveKeyboard(locator, field);
            boolean typedByKeys = false;
            if (attempt == 2) {
                // clearField focuses with WebElement.click(), which Flutter drops without raising
                // anything — the keystrokes then go nowhere and the field reads back empty. A
                // realistic press-hold-release focuses it, and the handle is taken again
                // afterwards because the tap re-renders the row and staleness breaks sendKeys.
                String previous = textOf(field);
                tapElementRealistic(field);
                org.openqa.selenium.WebElement focused = elementUtils.waitForFirst(locator, 5);
                if (focused == null) {
                    if (!keyboardUtils.isKeyboardVisible()) break;
                    typeIntoFocusedField(previous, wanted.isEmpty() ? "" : value);
                    typedByKeys = true;
                    focused = elementUtils.waitForFirst(locator, 5);
                    if (focused == null) break;
                }
                field = focused;
            }
            String previous = textOf(field);
            // An empty field needs only the focus. clearField's clear and the read after it ran while the keyboard was
            // still rising from the tap: 1.1 s and 0.2 s on every field of a new record (Appium log, 26 Nov). The text
            // must still go in through a FOCUSED field: set on an unfocused one it shows but the app does not take it
            // (1.0.25 Add New User then answered "Email is Required" and raised no exit alert). A field read as empty
            // that was not is caught by the read-back below, and the second attempt clears it.
            if (!typedByKeys) {
                if (previous.isEmpty()) {
                    try { field.click(); } catch (org.openqa.selenium.WebDriverException moved) { /* sendKeys decides */ }
                } else {
                    keyboardUtils.clearField(field);
                }
            }
            keyboardUtils.expectKeyboard();      // the field was just tapped: its keyboard is on its way up
            try {
                if (!typedByKeys && !wanted.isEmpty()) field.sendKeys(value);
            } catch (org.openqa.selenium.StaleElementReferenceException scrolledAway) {
                // The tap that focused the field raised the keyboard. A form that does not move a low field above the
                // keyboard (Add New User, 1.0.25: Address Line II, Pin Code, City, State, Country) leaves it behind
                // the keyboard and out of the tree, so waiting for it cannot help - it cost 3.3 s on each of those
                // fields. With the keyboard up it is looked for once; the field keeps the focus and is typed into.
                boolean keyboardUp = keyboardUtils.isKeyboardVisible();
                org.openqa.selenium.WebElement fresh = keyboardUp
                        ? elementUtils.firstOrNull(locator) : elementUtils.waitForFirst(locator, 3);
                if (fresh != null) {
                    field = fresh;
                    keyboardUtils.clearField(field);
                    try { field.sendKeys(value); } catch (Exception stillRebuilding) { /* the read below decides */ }
                } else if (keyboardUp) {
                    typeIntoFocusedField(previous, value);
                }
            } catch (Exception rebuilt) { /* the read below decides */ }
            // Read the value back with the keyboard still open, skipping the close and the
            // re-sweep below. OFF by default, and deliberately so: leaving the keyboard up hands
            // it to the NEXT field, and on a tall form an open keyboard takes the lower half of
            // the form out of the accessibility tree, so the next field costs MORE to find than
            // was saved here. MEASURED on the Users module, which has the taller form: Pin Code
            // 18.3 s, Address Line II 16.8 s, State 16.2 s - none of which were slow before.
            // Operator's form is short enough to win, so it turns this on; see
            // OperatorCreatePage.readsBackWithKeyboardOpen.
            if (readsBackWithKeyboardOpen()) {
                String quick = shownFieldTextInstant(locator);
                if (!wanted.isEmpty() && (quick.equals(wanted)
                        || (!quick.isEmpty() && wanted.startsWith(quick)))) {
                    return;
                }
            }
            // Close the keyboard BEFORE reading the value back. While it is open it hides the
            // fields beneath it from the accessibility tree, so a field low on the form reads as
            // empty no matter how well the typing went — which is how "Emergency No holds \"\"
            // after typing 9820069606" was reported, every time, on the field directly below the
            // one just filled. Closing it also leaves the next step a readable screen.
            closeKeyboardBeforeReadBack("reading back what " + what + " holds");
            // Closing the keyboard relayouts the form, and the field just filled can end up off
            // screen — in a virtualised form that removes it from the accessibility tree, so the
            // read-back finds nothing and reports the field as EMPTY. That is what "Emergency No
            // holds \"\"" was: matches=0, keyboard closed, the form showing Roles and Teams.
            // Bring it back into view before believing what it says.
            revealAfterTyping(locator);
            String shown = shownFieldText(locator);
            if (wanted.isEmpty() || shown.equals(wanted)
                    || (!shown.isEmpty() && wanted.startsWith(shown))) {
                return;
            }
            field = elementUtils.waitForFirst(locator, 5);
            if (field == null) break;
        }
        revealAfterTyping(locator);
        if (driver.findElements(locator).isEmpty()) {
            throw new IllegalStateException(
                    what + " is no longer on the form after typing \"" + value + "\", so what it"
                    + " holds cannot be read. " + fieldDiagnostics(locator)
                    + " | On screen: " + visibleMessages());
        }
        throw new IllegalStateException(
                what + " holds \"" + shownFieldText(locator) + "\" after typing \"" + value + "\"."
                + " " + fieldDiagnostics(locator));
    }

    /**
     * Why a field would not take a value. Guessing at this from the bare message
     * ("X holds \"\" after typing ...") cost three wrong fixes, so the failure now carries the
     * state that distinguishes the possible causes: a field that is gone, disabled, covered by
     * the keyboard, or simply refusing input.
     */
    private String fieldDiagnostics(org.openqa.selenium.By locator) {
        StringBuilder out = new StringBuilder();
        try {
            java.util.List<org.openqa.selenium.WebElement> found = driver.findElements(locator);
            out.append("matches=").append(found.size());
            if (!found.isEmpty()) {
                org.openqa.selenium.WebElement f = found.get(0);
                out.append(" enabled=").append(f.getAttribute("enabled"))
                   .append(" focused=").append(f.getAttribute("focused"))
                   .append(" hint=\"").append(f.getAttribute("hint")).append('"')
                   .append(" text=\"").append(f.getAttribute("text")).append('"')
                   .append(" desc=\"").append(f.getAttribute("content-desc")).append('"')
                   .append(" at=").append(f.getLocation().getY())
                   .append(" h=").append(f.getSize().getHeight());
            }
        } catch (Exception unreadable) {
            out.append("field unreadable: ").append(unreadable.getClass().getSimpleName());
        }
        try {
            out.append(" keyboard=").append(keyboardUtils.isKeyboardVisible());
            out.append(" screenH=").append(screenSize().getHeight());
        } catch (Exception ignored) { /* best effort */ }
        out.append(" | On screen: ").append(visibleMessages());
        return out.toString();
    }

    /**
     * Finds a form field, putting the keyboard away and scrolling toward it if it is not there yet.
     *
     * Looking once is not enough on these forms. An open keyboard REMOVES the nodes beneath it
     * from the accessibility tree, and the forms are virtualized besides, so a field further down
     * genuinely does not exist to a lookup made while the previous field is still being typed
     * into. That read as "Conversion Value is not on screen" on a popup that was showing it.
     */
    private org.openqa.selenium.WebElement revealField(org.openqa.selenium.By locator) {
        org.openqa.selenium.WebElement field = elementUtils.waitForFirst(locator, 10);
        if (field != null) {
            return field;
        }
        keyboardUtils.dismissKeyboardWithoutBack();
        field = elementUtils.waitForFirst(locator, 5);
        // UP first, all the way to the top, then DOWN through the whole form.
        //
        // The old order went down four steps and only then back up six, which is a net two steps
        // up from wherever the form happened to be standing. A step that had just read the UOM
        // dropdowns left the form near the bottom, and Product Name — three steps above — was
        // never reached: "Product Name is not on screen, so ... was never typed", on a field that
        // was there all along. Starting from the top makes the sweep independent of where the
        // previous step left the form.
        // What ends these sweeps is the form running out of travel, NOT a step count. A fixed
        // "scroll eight times" is arbitrary: it keeps dragging against a form that reached its
        // end three steps ago, and on a longer form it gives up while there is still travel left.
        // The counts below are only a guard against an endless loop.
        //
        // Reading the new position also serves as the settle. A look taken the instant a drag
        // returns finds nothing, because the list is still animating and its rows are not yet in
        // the accessibility tree — which is how a sweep used to scroll straight past a field that
        // was on the form the whole time.
        field = sweepToward(locator, true, 12);
        if (field != null) return field;
        return sweepToward(locator, false, 12);
    }

    /**
     * Scrolls one way until the field renders or the form stops moving.
     *
     * @param up    true to travel toward the top, false toward the bottom
     * @param guard maximum drags, purely to stop a runaway loop
     */
    private org.openqa.selenium.WebElement sweepToward(
            org.openqa.selenium.By locator, boolean up, int guard) {
        String before = scrollPositionFingerprint();
        for (int i = 0; i < guard; i++) {
            if (up) scrollUpStep(); else scrollInsideScrollableStep();
            String after = scrollPositionFingerprint();
            org.openqa.selenium.WebElement found = elementUtils.firstOrNull(locator);
            if (found != null) return found;
            if (after.equals(before)) return null;
            before = after;
        }
        return elementUtils.firstOrNull(locator);
    }

    /**
     * Puts the keyboard away and scrolls the field clear of where the keyboard will reopen.
     * A field below the fold is still IN the tree, so a click and sendKeys look fine and land on
     * the keyboard instead: "Address Line I holds \"\" after typing ..." with nothing else wrong.
     */
    private org.openqa.selenium.WebElement bringAboveKeyboard(
            org.openqa.selenium.By locator, org.openqa.selenium.WebElement field) {
        keyboardUtils.dismissKeyboardWithoutBack();
        // The keyboard is now away, so the whole form area is usable and a field that is ON SCREEN
        // needs no scrolling whatsoever.
        //
        // This used to scroll anything below 55% of the screen height. That number was arbitrary,
        // and it was the entire source of the Emergency No failures: at y=887 on a 1600-high
        // screen the field sat seven pixels past the line, so it alone of all the form's fields
        // was dragged — by 60% of the scroller, hundreds of pixels, to correct seven — straight
        // off the top of a virtualised form and out of the accessibility tree. Every field that
        // stayed below the line typed perfectly, and a probe typed into this one at its
        // unscrolled position, keyboard up, every single time.
        //
        // So the test is now whether the field is actually reachable, not where it sits against a
        // made-up fraction.
        int usableBottom = screenSize().getHeight() - utilities.DeviceMetrics.navBarAllowance(driver);
        for (int step = 0; step < 4; step++) {
            int bottom;
            try {
                bottom = field.getLocation().getY() + field.getSize().getHeight();
            } catch (Exception rebuilt) {
                bottom = usableBottom + 1;
            }
            if (bottom <= usableBottom) return field;

            scrollInsideScrollableStep();

            // The drag is still settling when this line runs, and while it animates the field is
            // not in the accessibility tree at all. The old look was elementUtils.firstOrNull —
            // implicit wait 0, no retry — so it read mid-animation, got nothing, took that for
            // "the field is gone", broke out of the loop and handed the caller back the handle it
            // held BEFORE the scroll.
            //
            // That stale handle is what every later call then used. Its coordinates no longer
            // matched the screen, so the tap meant to focus the field landed on a different row;
            // the field was never focused; Flutter dropped the keystrokes; and because clearField
            // and typeInto both swallow their exceptions, nothing said so. It surfaced three
            // fields later as 'Emergency No holds ""' — on the only field of the form that sits
            // past the 55% line and therefore the only one that ever scrolls here.
            org.openqa.selenium.WebElement again = elementUtils.waitForFirst(locator, 2);
            if (again == null) {
                // The step is a drag over 60% of the scroller — some 900px — and this adjustment
                // is usually worth a handful: Emergency No sits at y=887 against a line at y=880.
                // So the field does not move up a little, it leaves the top of a virtualised form
                // and drops out of the accessibility tree altogether.
                //
                // Step back and take it where it is. Being a few pixels below the line is not
                // worth failing over: the probe typed into this field at its unscrolled position,
                // keyboard up, and the value landed every time.
                // A drag that begins on a text field focuses it and the keyboard comes back up,
                // and while it is up the form beneath it is not in the accessibility tree — so
                // the field reads as gone when it is merely covered. Put it away before deciding.
                keyboardUtils.dismissKeyboardWithoutBack();
                again = elementUtils.waitForFirst(locator, 2);
                if (again != null) return again;

                scrollUpStep();
                keyboardUtils.dismissKeyboardWithoutBack();
                again = elementUtils.waitForFirst(locator, 5);
                if (again == null) {
                    throw new org.openqa.selenium.NoSuchElementException(
                            "The field scrolled out of the form while it was being brought above"
                            + " the keyboard and did not come back, even after scrolling back."
                            + " Carrying on would type into a handle whose position no longer"
                            + " matches the screen. On screen: " + visibleMessages());
                }
                return again;
            }
            field = again;
        }
        return field;
    }

    /**
     * The text a field is showing, by @text then @content-desc. Empty string when unreadable.
     * Named shownFieldText because MachineCreatePage and ShiftPage already have private helpers
     * called readFieldText and fieldText, and those modules must not be disturbed.
     */
    /** What a field shows, with NO waiting - for a look that must not cost anything when the
     *  field is not in the tree. shownFieldText waits 3 s, which is right when the field is
     *  expected and wrong when its absence is the answer being tested for. */
    /** Whether this module's form is short enough that a field stays readable with the keyboard
     *  up. Only a module that has MEASURED the whole-run effect should turn this on - it is a
     *  trade, not a free win: see the note in typeInto. */
    protected boolean readsBackWithKeyboardOpen() { return false; }

    /** How {@link #typeInto} closes the keyboard before it reads a typed value back. A page may know a quicker way. */
    protected void closeKeyboardBeforeReadBack(String about) {
        keyboardUtils.requireKeyboardClosed(about);
    }

    /** How {@link #typeInto} finds the field it just typed into once the keyboard is away. A page that knows its form's order may do it with fewer drags. */
    protected boolean revealAfterTyping(org.openqa.selenium.By locator) {
        return scrollEitherWayUntilRendered(locator, 8);
    }

    protected String shownFieldTextInstant(org.openqa.selenium.By locator) {
        org.openqa.selenium.WebElement field = elementUtils.firstOrNull(locator);
        if (field == null) return "";
        try {
            String t = attributeOrEmpty(field, "text");
            if (t.isBlank()) t = attributeOrEmpty(field, "content-desc");
            return t.trim();
        } catch (Exception stale) {
            return "";
        }
    }

    protected String shownFieldText(org.openqa.selenium.By locator) {
        org.openqa.selenium.WebElement field = elementUtils.waitForFirst(locator, 3);
        if (field == null) return "";
        try {
            String t = attributeOrEmpty(field, "text");
            if (t.isBlank()) t = attributeOrEmpty(field, "content-desc");
            return t.trim();
        } catch (Exception stale) {
            return "";
        }
    }

    /**
     * An attribute, or "" when the node does not carry it.
     *
     * Appium hands back the four-character STRING "null" for a missing attribute, so the plain
     * read made an empty field report itself as holding "null" — which reads like the field
     * contains something and sent the Emergency No investigation looking for a value that was
     * never there.
     */
    private String attributeOrEmpty(org.openqa.selenium.WebElement field, String name) {
        String v = field.getAttribute(name);
        return v == null || v.equals("null") ? "" : v;
    }

    /** The screen size, read once per run. */
    /**
     * False once the Appium session this page object was built on has been replaced (the Downtime Summary reads a long
     * list over adb, then attaches a new session): a step class's cached page object is then built again.
     */
    public boolean isOn(AndroidDriver current) {
        return driver == current;
    }

    protected org.openqa.selenium.Dimension screenSize() {
        return utilities.DeviceMetrics.screenSize(driver);
    }

    // ═══════════════════════════════════════════════════════════
    //  DROPDOWNS — one implementation for every module
    // ═══════════════════════════════════════════════════════════

    /**
     * The values an open dropdown lists.
     *
     * No exclusions are needed: opening a dropdown takes the form out of the accessibility tree,
     * leaving only these Buttons and a full-screen "Dismiss" scrim.
     */
    protected static final By DROPDOWN_VALUE_OPTIONS =
            utilities.Locators.clickableOfClass("android.widget.Button");

    /**
     * The full-screen scrim an open dropdown puts behind itself.
     *
     * This, and not the form behind it, is what says whether a dropdown is open. The popup's own
     * header can be back in the accessibility tree while the overlay is still drawn over it, so
     * anchoring on the form reported a value as chosen when the list was still up — the scenario
     * then went on to Submit through an overlay and failed somewhere else entirely.
     */
    protected static final By DROPDOWN_SCRIM = utilities.Locators.SCRIM_DISMISS;

    /**
     * Opens a dropdown and chooses one of its values at random.
     *
     * @return the value that was chosen, so a caller setting up data can assert on it later.
     */
    protected String openDropdownAndSelectRandom(By trigger, String label) {
        tapRequired(trigger, "the " + label + " dropdown");
        if (!elementUtils.waitForPresence(DROPDOWN_SCRIM, 8)) {
            throw new IllegalStateException(
                    "The " + label + " dropdown did not open. On screen: " + visibleMessages());
        }
        org.openqa.selenium.WebElement option = randomTappableOption(label);
        String chosen = option.getAttribute("content-desc");
        // An instantaneous clickGesture first. The press-hold-release tap used elsewhere is read
        // by a SCROLLABLE option list as the start of a drag, so the value never gets chosen —
        // which is why a short Product Group list worked while the scrolling UOM list did not.
        clickGestureElement(option);
        if (!elementUtils.waitForAbsence(DROPDOWN_SCRIM, 5)) {
            tapElementRealistic(option);
        }
        if (!elementUtils.waitForAbsence(DROPDOWN_SCRIM, 8)) {
            throw new IllegalStateException(
                    "Tapping \"" + chosen + "\" left the " + label + " dropdown open, so no value"
                    + " was chosen and the overlay is still covering the form.");
        }
        // The value must be readable back on the trigger. An empty read is NOT a pass: letting it
        // through is how three dropdowns reported success while the form still showed nothing but
        // their captions, and the product was refused at Submit for a missing mandatory field.
        String showing = shownFieldText(trigger);
        if (showing == null || !showing.contains(chosen)) {
            throw new IllegalStateException(
                    label + " reads \"" + showing + "\" after choosing \"" + chosen + "\", so the"
                    + " value was never applied to the form.");
        }
        return chosen;
    }

    /**
     * A randomly chosen value from an open dropdown, out of those fully rendered.
     *
     * Random rather than "the first": the list is scrolled, so the value at each end is clipped to
     * a few pixels — Milligram came back 8px tall — and a tap at the centre of that box misses the
     * row, leaving the overlay up over the form. Choosing at random also exercises a different
     * value on each run instead of the same one every time.
     */
    protected org.openqa.selenium.WebElement randomTappableOption(String label) {
        elementUtils.disableImplicitWait();
        List<org.openqa.selenium.WebElement> options;
        try {
            options = driver.findElements(DROPDOWN_VALUE_OPTIONS);
        } finally {
            elementUtils.restoreImplicitWait();
        }
        if (options.isEmpty()) {
            throw new IllegalStateException(
                    "The " + label + " dropdown opened no values, so nothing was selected."
                    + " On screen: " + visibleMessages());
        }
        int tallest = 0;
        for (org.openqa.selenium.WebElement option : options) {
            tallest = Math.max(tallest, option.getSize().getHeight());
        }
        List<org.openqa.selenium.WebElement> whole = new java.util.ArrayList<>();
        for (org.openqa.selenium.WebElement option : options) {
            if (option.getSize().getHeight() * 2 >= tallest) {
                whole.add(option);
            }
        }
        if (whole.isEmpty()) {
            throw new IllegalStateException(
                    "Every value in the " + label + " dropdown is clipped too small to tap (tallest "
                    + tallest + "px), so none could be selected.");
        }
        return whole.get(new java.util.Random().nextInt(whole.size()));
    }

    /** True when a dropdown overlay is up: its scrim is drawn and values are listed on it. */
    protected boolean isDropdownOverlayOpen() {
        if (!elementUtils.waitForPresence(DROPDOWN_SCRIM, 5)) {
            return false;
        }
        elementUtils.disableImplicitWait();
        try {
            return !driver.findElements(DROPDOWN_VALUE_OPTIONS).isEmpty();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /** The navy the app paints its primary action buttons in. */
    protected static final int[] PRIMARY_BUTTON_RGB = {5, 79, 153};

    protected boolean isPrimaryNavy(int argb) {
        int r = (argb >> 16) & 0xFF, g = (argb >> 8) & 0xFF, b = argb & 0xFF;
        return Math.abs(r - PRIMARY_BUTTON_RGB[0]) <= 18
            && Math.abs(g - PRIMARY_BUTTON_RGB[1]) <= 18
            && Math.abs(b - PRIMARY_BUTTON_RGB[2]) <= 18;
    }

    /**
     * Finds a full-width primary action bar by its PAINT rather than by its reported box.
     *
     * APP DEFECT: inside this app's Flutter dialogs every node reports bounds that are wrong — by
     * about 229px with one row, and in the other direction on an empty popup — so no tap computed
     * from an element lands on the control. Proved against a screenshot of the same moment: the
     * app receives nothing, and a tap at the painted position saves instantly. Lives here rather
     * than in one module because every subscription popup in the app is built the same way.
     */
    protected org.openqa.selenium.Point findPaintedActionBar() {
        return actionHelper.findPaintedActionBar();
    }

    /** The device's status-bar height; nothing may be dragged or tapped inside it. */
    protected int statusBarHeight() {
        return utilities.DeviceMetrics.statusBarHeight(driver);
    }

    /** A y that is safely BELOW the status bar — where a top-of-screen banner is actually painted. */
    protected int bannerBandY() {
        return utilities.DeviceMetrics.bannerBandY(driver);
    }

    /**
     * The first validation-shaped message on screen, or null when the app is not complaining.
     * Real messages are SHORT: the long "If enabled, ..." help text under a switch also contains
     * "required", and reporting that is worse than saying nothing.
     */
    public String firstValidationMessage() {
        elementUtils.disableImplicitWait();
        try {
            for (org.openqa.selenium.WebElement e : driver.findElements(
                    io.appium.java_client.AppiumBy.androidUIAutomator(
                            "new UiSelector().descriptionMatches(\".*(required|Invalid|invalid|"
                            + "already|exist|taken|duplicate|Duplicate|"
                            + "must|cannot|Please|failed|error|exceed).*\")"))) {
                try {
                    String desc = e.getAttribute("content-desc");
                    if (desc != null && !desc.isBlank() && desc.length() <= 80) {
                        return desc.replace('\n', '/').trim();
                    }
                } catch (Exception stale) { /* skip */ }
            }
            return null;
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /**
     * Prints whatever the app answered in the moments after a Submit, so a later "it was not
     * created" assertion is not the first and only thing the log says about it.
     */
    protected void reportSubmitResponse(String tag) {
        // null = nothing on screen to report; the caller's own assertion decides what that means.
        String message = elementUtils.waitUntil("Submit response", 3, ElementUtils.POLL_STD, d -> {
            try { return firstValidationMessage(); } catch (Exception notYet) { return null; }
        });
        if (message != null && !message.isEmpty()) {
            System.out.println(tag + " Submit answered: " + message);
        }
    }

    // ═══════════════════════════════════════════════════
    //  WHAT THE APP ANSWERED
    // ═══════════════════════════════════════════════════

    private java.util.LinkedHashSet<String> lastSubmitAnswer = new java.util.LinkedHashSet<>();

    /**
     * Whatever the app put on screen that was not there before Submit was tapped.
     *
     * A refusal that comes from the SERVER — a duplicate email, say — carries wording this project
     * cannot know in advance: it is not in the app binary, only in the API response. It is painted
     * for a few seconds and then gone, so a check that scrolls before looking arrives too late.
     * Diffing the screen against itself names the message exactly, whatever it turns out to say.
     */
    protected void reportSubmitAnswer(String tag, java.util.Set<String> before) {
        reportSubmitAnswer(tag, before, 6000);
    }

    /**
     * As above, but with a budget — pass 0 once the outcome is already known.
     *
     * The loop below waits for something NEW to appear. When the app's answer was ALREADY on
     * screen before the tap — a message the previous step left, or a field still showing its
     * error — nothing is new, so it ran the full six seconds re-reading the page source every
     * time. MEASURED: that is most of the 9.6 s a Submit step cost, and it is exactly the
     * "the message is right there but validating is slow" complaint. The callers know the
     * outcome by the time they get here, so they ask for no wait at all.
     */
    protected void reportSubmitAnswer(String tag, java.util.Set<String> before, int maxWaitMs) {
        lastSubmitAnswer = new java.util.LinkedHashSet<>();
        // A budget of 0 still reads the screen once.
        elementUtils.waitUntil("Submit answer", Duration.ofMillis(maxWaitMs), Duration.ZERO, d -> {
            for (String message : messagesOnScreen()) {
                if (!before.contains(message)) lastSubmitAnswer.add(message);
            }
            return lastSubmitAnswer.isEmpty() ? null : Boolean.TRUE;
        });
        System.out.println(tag + " Submit answered: " + (lastSubmitAnswer.isEmpty()
                ? "<nothing new appeared on screen>" : String.join(" | ", lastSubmitAnswer)));
    }

    /** True when the app's answer to the last Submit matched {@code wording}. */
    protected boolean submitAnswerMentions(java.util.regex.Pattern wording) {
        for (String message : lastSubmitAnswer) {
            if (wording.matcher(message).find()) return true;
        }
        return false;
    }

    /** The same snapshot {@link #reportSubmitAnswer} diffs, exposed for diagnostics that need to
     *  watch a screen across an action from outside the page objects. */
    public java.util.LinkedHashSet<String> messagesOnScreenForProbe() {
        return messagesOnScreen();
    }

    /** True when the app's answer to the last Submit contained this text, ignoring case and any
     *  trailing punctuation the banner carries that the scenario's wording does not. */
    public boolean submitAnswerMentioned(String text) {
        String wanted = text.toLowerCase().replaceAll("[.\\s]+$", "");
        for (String message : lastSubmitAnswer) {
            if (message.toLowerCase().contains(wanted)) return true;
        }
        return false;
    }

    /** The app's answer to the last Submit, for a failure message. */
    public String submitAnswer() {
        return lastSubmitAnswer.isEmpty()
                ? "<the app said nothing when Submit was tapped>" : String.join(" | ", lastSubmitAnswer);
    }

    /**
     * Every readable label on screen right now, as one line.
     * For assertion messages: "the record was not created" says nothing on its own, while the same
     * failure with the app's own words beside it usually says WHY on the first read.
     */
    /**
     * What is readable on screen, for a failure message.
     *
     * ONE round-trip. This used to find every described node and then ask the device for each
     * one's content-desc separately — 50 to 100 round-trips on a normal screen, five to ten
     * seconds. That alone was the bulk of the suite's time, because it is built into assertion
     * messages like {@code "... On screen: " + visibleMessages()}, and Java evaluates a message
     * argument EAGERLY — so every passing assertion paid for it too. Steps that did nothing but
     * check a title were costing six seconds each.
     *
     * The page source carries every content-desc already, so one fetch and a scan over the text
     * gives the same answer.
     */
    // ═══════════════════════════════════════════════════════════
    //  KEYBOARD TYPE
    // ═══════════════════════════════════════════════════════════

    private static final By KEYBOARD_LETTER_KEYS = AppiumBy.xpath(
            "//*[@content-desc='q' or @content-desc='w' or @content-desc='e'"
            + " or @content-desc='a' or @content-desc='s' or @content-desc='d']");

    private static final By KEYBOARD_DIGIT_KEYS = AppiumBy.xpath(
            "//*[@content-desc='1' or @content-desc='2' or @content-desc='3'"
            + " or @content-desc='7' or @content-desc='8' or @content-desc='9']");

    /**
     * Whether the open keyboard offers letter keys.
     *
     * A field is numeric-only because the app asks for a numeric IME, so the keypad that opens
     * carries digits and no letters — that is the whole of what a user can do. It cannot be
     * proved by typing letters and reading the field back: sendKeys injects text straight into
     * the field and never goes near the keyboard, so it "proves" a defect the user cannot reach.
     *
     * The keyboard publishes its own keys into the accessibility tree, so read those instead.
     */
    public boolean keyboardShowsLetterKeys() {
        return elementUtils.isPresent(KEYBOARD_LETTER_KEYS);
    }

    public boolean keyboardShowsDigitKeys() {
        return elementUtils.isPresent(KEYBOARD_DIGIT_KEYS);
    }

    public String visibleMessages() {
        java.util.LinkedHashSet<String> seen = messagesOnScreen();
        if (seen.isEmpty()) return "<nothing readable on screen>";
        java.util.List<String> shortened = new java.util.ArrayList<>();
        for (String desc : seen) {
            if (shortened.size() >= 25) break;
            shortened.add(desc.length() > 60 ? desc.substring(0, 60) + "…" : desc);
        }
        return String.join(" | ", shortened);
    }

    // The status bar, the navigation bar and notification tickers, matched WHOLE. The old filter
    // dropped every label CONTAINING "Phone", which threw away the app's own "Phone No is
    // required" along with "Phone three bars." The clock belongs here too: it changes between two
    // reads of the same screen, and a diff would otherwise report it as something the app said.
    private static final java.util.regex.Pattern SYSTEM_CHROME = java.util.regex.Pattern.compile(
            "(?i)back|home|overview|wifi.*|battery.*|no internet"
            + "|phone (signal|no bars|one bar|two bars|three bars|four bars).*"
            + "|.*notification:.*|\\d{1,2}:\\d{2}( ?[ap]\\.?m\\.?)?");

    // A text-selection toolbar floats over the form offering these. Like the keyboard, it drops
    // the nodes beneath it out of the accessibility tree, so a field under it reads as absent.
    private static final org.openqa.selenium.By SELECTION_TOOLBAR =
            io.appium.java_client.AppiumBy.androidUIAutomator(
                    "new UiSelector().textMatches(\"(?i)paste|copy|cut|select all\")");

    private static final org.openqa.selenium.By SELECTION_TOOLBAR_DESC =
            io.appium.java_client.AppiumBy.androidUIAutomator(
                    "new UiSelector().descriptionMatches(\"(?i)paste|copy|cut|select all\")");

    /**
     * Writes the whole accessibility tree to target/ids and returns the path.
     *
     * For a failure where the summary line cannot settle the question: "no Pin Code field on the
     * form" was reported four runs running, and the hint list alone still did not say whether the
     * node was absent, renamed, or present-but-hidden under something.
     */
    protected String dumpScreen(String label) {
        try {
            java.nio.file.Path dir = java.nio.file.Paths.get("target", "ids");
            java.nio.file.Files.createDirectories(dir);
            java.nio.file.Path file = dir.resolve(label + "-" + System.currentTimeMillis() + ".xml");
            java.nio.file.Files.write(file,
                    driver.getPageSource().getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return file.toString();
        } catch (Exception couldNotWrite) {
            return "<no dump: " + couldNotWrite.getClass().getSimpleName() + ">";
        }
    }


    private static final org.openqa.selenium.By FOCUSED_INPUT =
            io.appium.java_client.AppiumBy.androidUIAutomator(
                    "new UiSelector().className(\"android.widget.EditText\").focused(true)");

    /**
     * Takes focus off whatever text field holds it.
     *
     * A focused field is not a cosmetic detail: the form keeps the focused field on screen, so it
     * undoes a scroll as fast as a gesture applies one. That reads from the outside as a form
     * that will not move — {@code mobile: scrollGesture} even answers {@code canScrollMore=false}
     * at the very top of a form with more content below it. No gesture can win against it, which
     * is why dragGesture, swipeGesture and scrollGesture all behaved identically here while the
     * same code scrolled the same form perfectly in a probe that had never focused anything.
     */
    protected void releaseFieldFocus() {
        if (!elementUtils.isPresent(FOCUSED_INPUT)) return;
        // The title strip, at the one point in it that carries no control — see
        // neutralTitleStripPoint: the centre of this band is the change-unit selector.
        org.openqa.selenium.Point at = neutralTitleStripPoint();
        tapAtRealistic(at.getX(), at.getY());
        keyboardUtils.dismissKeyboardWithoutBack();
    }

    /**
     * Closes whatever is floating over the form and releases a field holding focus.
     *
     * Returns whether anything was actually in the way. A scroll loop needs that answer: a form
     * that stops moving has either reached its end — in which case there is nothing to recover
     * from and it should stop — or is being blocked by one of these, in which case it should
     * clear the obstruction and carry on.
     */
    /** Closes a text-selection bubble ("Paste") left on the form, with a tap on the title strip: it took the taps
     *  meant for Submit (26 Nov). Two lookups when there is none. */
    protected void closeSelectionBubbleIfShown() {
        if (!elementUtils.isPresent(SELECTION_TOOLBAR) && !elementUtils.isPresent(SELECTION_TOOLBAR_DESC)) return;
        System.out.println("[Form] a text-selection bubble (Paste) is on the form - closing it before the tap");
        org.openqa.selenium.Point at = neutralTitleStripPoint();
        tapAtRealistic(at.getX(), at.getY());
        elementUtils.waitForAbsence(SELECTION_TOOLBAR, 3);
    }

    protected boolean dismissFloatingOverlays() {
        boolean cleared = false;
        if (keyboardUtils.isKeyboardVisible()) {
            keyboardUtils.dismissKeyboardWithoutBack();
            cleared = true;
        }
        if (elementUtils.isPresent(FOCUSED_INPUT)) {
            releaseFieldFocus();
            cleared = true;
        }
        if (!elementUtils.isPresent(SELECTION_TOOLBAR)
                && !elementUtils.isPresent(SELECTION_TOOLBAR_DESC)) {
            return cleared;
        }
        // The title strip: below the status bar so no gesture pulls the shade, away from the back
        // arrow on the left AND from the change-unit selector in the middle.
        org.openqa.selenium.Point at = neutralTitleStripPoint();
        tapAtRealistic(at.getX(), at.getY());
        elementUtils.waitForAbsence(SELECTION_TOOLBAR, 3);
        return true;
    }

    /**
     * Every field hint currently in the tree.
     *
     * "No field carrying the hint X is on the form" is not diagnosable on its own: it reads the
     * same whether the field is spelled differently, genuinely absent, scrolled away, or covered
     * by something that drops the nodes beneath it. Naming the fields that ARE there separates
     * those four on the first read.
     */
    protected String visibleHints() {
        String source;
        try {
            source = driver.getPageSource();
        } catch (Exception unavailable) {
            return "<screen could not be read>";
        }
        java.util.LinkedHashSet<String> seen = new java.util.LinkedHashSet<>();
        java.util.regex.Matcher m =
                java.util.regex.Pattern.compile("hint=\"([^\"]*)\"").matcher(source);
        while (m.find()) {
            String hint = unescapeXml(m.group(1)).trim();
            if (!hint.isEmpty()) seen.add(hint);
        }
        return seen.isEmpty() ? "<no hinted fields on screen>" : String.join(" | ", seen);
    }

    /**
     * Waits up to {@code timeoutSecs} for a label reading exactly {@code message} (the banner after Submit or Save),
     * reading the page source on each poll. Returns null once it shows; otherwise every label that was on screen
     * while waiting, so the failure says what the app showed instead. (Sanity run, 26 Nov: Spares and Machine Groups
     * saved, but no "Record ... successfully" node was ever found by its exact label, and the old check could not
     * say what the banner read.)
     */
    public String bannerMissing(String message, int timeoutSecs) {
        java.util.LinkedHashSet<String> seen = new java.util.LinkedHashSet<>();
        boolean shown = elementUtils.waitUntilTrue("banner " + message, timeoutSecs, () -> {
            java.util.LinkedHashSet<String> now = messagesOnScreen();
            for (String label : now) {
                if (labelHasLine(label, message)) return true;
            }
            seen.addAll(now);
            return false;
        });
        if (shown) return null;
        String all = String.join(" | ", seen);
        return all.length() > 900 ? all.substring(0, 900) + " ..." : all;
    }

    /**
     * True when {@code label} is {@code line} or has it as one of its lines. Build 1.0.25 draws a banner as ONE node,
     * title over message - "Success\nRecord updated successfully" (probed 26 Nov) - so neither part is a label of its
     * own. Lines are split on a line break or on the "/" that {@link #messagesOnScreen()} puts in its place.
     */
    public static boolean labelHasLine(String label, String line) {
        if (label == null || line == null) return false;
        if (label.equals(line)) return true;
        for (String part : label.split("\n|/")) {
            if (part.trim().equals(line)) return true;
        }
        return false;
    }

    /** Every app-authored label on screen, full length, in tree order. */
    protected java.util.LinkedHashSet<String> messagesOnScreen() {
        java.util.LinkedHashSet<String> seen = new java.util.LinkedHashSet<>();
        String source;
        long startedAt = System.currentTimeMillis();
        try {
            source = driver.getPageSource();
        } catch (Exception unavailable) {
            return seen;
        } finally {
            // getPageSource serialises the WHOLE tree — the most expensive call Appium offers.
            // It is reached from visibleMessages(), which 166 assertions build their failure
            // message with, and Java evaluates that message whether the assertion passes or not.
            utilities.WaitBudget.record("getPageSource (visibleMessages)",
                    System.currentTimeMillis() - startedAt, false);
        }
        java.util.regex.Matcher m =
                java.util.regex.Pattern.compile("content-desc=\"([^\"]*)\"").matcher(source);
        while (m.find()) {
            String desc = unescapeXml(m.group(1));
            if (desc.isBlank()) continue;
            desc = desc.replace(System.lineSeparator(), "/").replace("\n", "/").trim();
            if (SYSTEM_CHROME.matcher(desc).matches()) continue;
            seen.add(desc);
        }
        return seen;
    }

    private String unescapeXml(String raw) {
        String out = raw.replace("&amp;", "&").replace("&quot;", "\"").replace("&apos;", "'")
                        .replace("&lt;", "<").replace("&gt;", ">");
        java.util.regex.Matcher numeric =
                java.util.regex.Pattern.compile("&#(\\d+);").matcher(out);
        StringBuffer sb = new StringBuffer();
        while (numeric.find()) {
            numeric.appendReplacement(sb,
                    java.util.regex.Matcher.quoteReplacement(
                            String.valueOf((char) Integer.parseInt(numeric.group(1)))));
        }
        numeric.appendTail(sb);
        return sb.toString();
    }

    // ═══════════════════════════════════════════════════════════
    //  FORM FIELDS BY HINT
    //  Shared by every module: these forms publish hints, not ids.
    // ═══════════════════════════════════════════════════════════

    /** The field carrying this hint, scrolled into view — searching DOWN first and then from the
     *  top, because the form keeps whatever scroll position the previous step left it at. */
    public WebElement fieldWithHint(String hint) {
        // An open keyboard removes the nodes beneath it from the tree, and a focused field undoes
        // every scroll away from itself.
        keyboardUtils.dismissKeyboardWithoutBack();
        releaseFieldFocus();
        By by = AppiumBy.xpath("//*[starts-with(@hint,'" + hint + "')]");
        if (!scrollEitherWayUntilRendered(by, 8)) {
            dismissFloatingOverlays();
            if (!scrollEitherWayUntilRendered(by, 8)) {
                throw new NoSuchElementException("No field carrying the hint \"" + hint
                        + "\" is on the form. Fields that ARE on it: " + visibleHints()
                        + ". On screen: " + visibleMessages()
                        + ". Full tree: " + dumpScreen("missing-field"));
            }
        }
        WebElement f = elementUtils.firstOrNull(by);
        if (f == null) {
            throw new NoSuchElementException("The field \"" + hint
                    + "\" left the tree before it could be read.");
        }
        return f;
    }

    /** The value a field is showing, whatever class carries it — the View screen publishes ZERO
     *  EditText nodes, so getEditTextValue returns null there. docs/USER_MODULE_FACTS.md §2. */
    public String getFieldValue(String hint) {
        WebElement field = fieldWithHint(hint);
        String text = field.getText();
        if (text != null && !text.isEmpty() && !"null".equals(text)) return text;
        String desc = field.getAttribute("content-desc");
        if (desc != null && !desc.isEmpty() && !"null".equals(desc)) return desc;
        return null;
    }

    /** Whether a field carrying this hint is on the form at all. */
    public boolean isFieldVisible(String hint) {
        try {
            return fieldWithHint(hint) != null;
        } catch (NoSuchElementException absent) {
            return false;
        }
    }

    /** Whether the field accepts input. sendKeys MUTATES a read-only node without the app taking
     *  it, so read-only can only be proved by this flag, never by reading the text back. */
    public boolean isFieldEnabled(String hint) {
        return fieldWithHint(hint).isEnabled();
    }

    /** Scrolls until a field carrying this hint is on screen. By xpath because UiSelector has no
     *  hint matcher at all. */
    protected void scrollToHint(String hint) {
        scrollEitherWayUntilRendered(AppiumBy.xpath("//*[starts-with(@hint,'" + hint + "')]"), 8);
    }

    // ═══════════════════════════════════════════════════════════
    //  DROPDOWN TRIGGERS
    //  A trigger carries its own selection; the chosen value publishes no node of its own,
    //  so an exact-description lookup for the value finds nothing.
    // ═══════════════════════════════════════════════════════════

    /** A dropdown trigger, scrolled into view FIRST — reads above it pull the form back to the
     *  top, and a control below the fold then reads as absent. */
    protected WebElement triggerOnScreen(By trigger, String label) {
        WebElement found = elementUtils.firstOrNull(trigger);
        if (found == null && scrollUntilRendered(trigger, 6)) {
            found = elementUtils.waitForFirst(trigger, 3);
        }
        if (found == null) {
            throw new NoSuchElementException(
                    "No " + label + " control on screen. On screen: " + visibleMessages());
        }
        return found;
    }

    /** The selection a trigger carries, as label-newline-value. In the error state the message is
     *  appended to the VALUE, so everything after the first comma is dropped. */
    protected String selectionFrom(WebElement trigger) {
        String desc = String.valueOf(trigger.getAttribute("content-desc"));
        if ("null".equals(desc)) return "";
        String[] lines = desc.split("\n");
        if (lines.length < 2) return "";
        String value = lines[lines.length - 1].trim();
        int comma = value.indexOf(',');
        return comma >= 0 ? value.substring(0, comma).trim() : value;
    }

    // ═══════════════════════════════════════════════════════════
    //  MATERIAL DATE PICKER
    //  One implementation for every module that opens a date field.
    // ═══════════════════════════════════════════════════════════

    protected static final By YEAR_DROPDOWN_BTN = utilities.Locators.classWithDescriptionStartingWith("android.widget.Button", "Select year");

    protected static final By NEXT_MONTH_BTN = io.appium.java_client.AppiumBy.accessibilityId("Next month");

    protected static final By PREV_MONTH_BTN = io.appium.java_client.AppiumBy.accessibilityId("Previous month");

    /** Navigates the open picker to month/year and selects the day. TRUE only when BOTH the header
     *  reached the target AND the day reports selected — the caller must NOT tap OK otherwise,
     *  because OK then commits the picker's DEFAULT date and poisons the record. */
    protected boolean selectDateInPicker(String month, String year, String day) {
        WebElement yearBtn = elementUtils.waitForFirst(YEAR_DROPDOWN_BTN, 10);
        if (yearBtn == null) return false;

        String desc = yearBtn.getAttribute("content-desc");
        String target = month + " " + year;

        // Both the dropdown-open tap and the year-option tap can be dropped — retry each once.
        if (desc != null && !desc.contains(year)) {
            By yearOptionLoc = AppiumBy.androidUIAutomator(
                    "new UiSelector().className(\"android.widget.Button\")" +
                    ".description(\"" + year + "\")");
            for (int attempt = 0; attempt < 2; attempt++) {
                try { tapElementRealistic(yearBtn); } catch (Exception ignored) { }
                // One second tells "not rendered yet" from "not on this screenful".
                WebElement yearOption = elementUtils.waitForFirst(yearOptionLoc, 1);
                if (yearOption == null) {
                    // 14 steps, not 5: a year three decades back is ~36 rows away.
                    if (scrollUntilRendered(yearOptionLoc, 14)) {
                        yearOption = elementUtils.waitForFirst(yearOptionLoc, 3);
                    }
                }
                if (yearOption != null) {
                    try { tapElementRealistic(yearOption); } catch (Exception ignored) { }
                    if (waitForPickerHeaderContains(year, 3)) break;
                }
                yearBtn = elementUtils.waitForFirst(YEAR_DROPDOWN_BTN, 3);
                if (yearBtn == null) return false;
            }
            if (!waitForPickerHeaderContains(year, 2)) return false;   // year never reached — abort, no OK
        }

        // Navigate to the target month, choosing DIRECTION by comparing the header's current
        // (month,year) to the target. Self-correcting: re-reads the header each iteration,
        // so a dropped tap just retries.
        int targetMonthIdx = monthIndex(month);
        int targetYearNum  = parseIntSafe(year, -1);
        boolean headerOnTarget = false;

        // The year jump above already landed the right YEAR, so the month is at most 11 steps away.
        // Keep the per-step cost down: the header and the two arrows are all on screen for as long
        // as the picker is, so look them up WITHOUT a wait and hold the arrows across iterations.
        // The old loop did five waited round-trips per month and took 55-138 s for one date.
        WebElement next = elementUtils.firstOrNull(NEXT_MONTH_BTN);
        WebElement prev = elementUtils.firstOrNull(PREV_MONTH_BTN);
        String lastDesc = null;
        int stuck = 0;
        for (int i = 0; i < 16; i++) {
            yearBtn = elementUtils.firstOrNull(YEAR_DROPDOWN_BTN);
            if (yearBtn == null) {
                yearBtn = elementUtils.waitForFirst(YEAR_DROPDOWN_BTN, 3);   // picker still rendering
                if (yearBtn == null) break;
            }
            try { desc = yearBtn.getAttribute("content-desc"); }
            catch (Exception stale) { desc = null; }
            if (desc != null && desc.contains(target)) { headerOnTarget = true; break; }

            // The header did not move after the last tap — the arrow was dropped or is disabled.
            if (desc != null && desc.equals(lastDesc) && ++stuck >= 3) break;
            if (desc == null || !desc.equals(lastDesc)) stuck = 0;
            lastDesc = desc;

            boolean goForward = true;   // default forward if the header cannot be parsed
            int curMonthIdx = headerMonthIndex(desc);
            int curYearNum  = headerYear(desc);
            if (curMonthIdx >= 0 && curYearNum >= 0 && targetMonthIdx >= 0 && targetYearNum >= 0) {
                goForward = (curYearNum < targetYearNum)
                        || (curYearNum == targetYearNum && curMonthIdx < targetMonthIdx);
            }
            WebElement navBtn = goForward ? next : prev;
            if (navBtn == null) {
                navBtn = elementUtils.firstOrNull(goForward ? NEXT_MONTH_BTN : PREV_MONTH_BTN);
                if (goForward) next = navBtn; else prev = navBtn;
            }
            if (navBtn == null) break;
            try { navBtn.click(); }
            catch (Exception stale) {           // the arrow was rebuilt — pick it up again
                next = elementUtils.firstOrNull(NEXT_MONTH_BTN);
                prev = elementUtils.firstOrNull(PREV_MONTH_BTN);
            }
        }
        if (!headerOnTarget) return false;                             // wrong month — abort, no OK

        // Day button content-desc format from XML: "23, Friday, May 23, 2008".
        // Match by "startsWith(<day>, )" to avoid ambiguity between e.g. "1" and "11".
        // VERIFIED: the day tap can be dropped — confirm selected=true, retry once.
        By dayLoc = AppiumBy.androidUIAutomator(
                "new UiSelector().className(\"android.widget.Button\")" +
                ".descriptionStartsWith(\"" + day + ", \")");
        for (int attempt = 0; attempt < 2; attempt++) {
            WebElement dayBtn = elementUtils.waitForFirst(dayLoc, 5);
            if (dayBtn == null) return false;
            try { tapElementRealistic(dayBtn); } catch (Exception ignored) { /* re-find on retry */ }
            WebElement sel = elementUtils.firstOrNull(dayLoc);
            if (sel != null && "true".equals(sel.getAttribute("selected"))) return true;
        }
        WebElement sel = elementUtils.firstOrNull(dayLoc);
        return sel != null && "true".equals(sel.getAttribute("selected"));
    }

    /** Polls until the picker header ("Select year\n<Month> <Year>") contains the given text. */
    protected boolean waitForPickerHeaderContains(String expected, int timeoutSecs) {
        return elementUtils.waitUntil("picker header " + expected, timeoutSecs, d -> {
            try {
                for (WebElement h : d.findElements(YEAR_DROPDOWN_BTN)) {
                    String hd = h.getAttribute("content-desc");
                    if (hd != null && hd.contains(expected)) return Boolean.TRUE;
                }
                return null;
            } catch (Exception notYet) {
                return null;
            }
        }) != null;
    }

    protected static final String[] MONTH_NAMES = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December" };

    /** 0-based index of a full month name (e.g. "April" → 3), or -1 if not recognised. */
    protected int monthIndex(String month) {
        if (month == null) return -1;
        for (int i = 0; i < MONTH_NAMES.length; i++) {
            if (MONTH_NAMES[i].equalsIgnoreCase(month.trim())) return i;
        }
        return -1;
    }

    /** Month index parsed from the picker header content-desc "Select year\n<Month> <Year>", or -1. */
    protected int headerMonthIndex(String headerDesc) {
        if (headerDesc == null) return -1;
        for (int i = 0; i < MONTH_NAMES.length; i++) {
            if (headerDesc.contains(MONTH_NAMES[i])) return i;
        }
        return -1;
    }

    /** Four-digit year parsed from the picker header content-desc, or -1 if none found. */
    protected int headerYear(String headerDesc) {
        if (headerDesc == null) return -1;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d{4})").matcher(headerDesc);
        return m.find() ? parseIntSafe(m.group(1), -1) : -1;
    }

    protected int parseIntSafe(String s, int fallback) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return fallback; }
    }

    // ═══════════════════════════════════════════════════════════
    //  FORM GEOMETRY
    // ═══════════════════════════════════════════════════════════

    /** Whether a keyboard comes up, waiting up to 3 s for it: a keyboard opened by a tap rises a moment later (26 Nov:
     *  looked at once right after the tap, the number keypad was not up yet - the failure screenshot showed it). So a
     *  "no" means no keyboard came within 3 s, which is what a read-only field must prove. */
    /** Whether a keyboard is up right now, without waiting. */
    public boolean isKeyboardUpNow() { return keyboardUtils.isKeyboardVisible(); }

    public boolean isKeyboardShown() {
        return elementUtils.waitUntilTrue("KEYBOARD shown", 3, keyboardUtils::isKeyboardVisible);
    }

    protected String textOf(WebElement field) {
        try {
            String v = field.getAttribute("text");
            return v == null || v.equals("null") ? "" : v;
        } catch (Exception stale) {
            return "";
        }
    }

    protected void clearFieldOrFail(By locator, String label) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            WebElement field = elementUtils.firstOrNull(locator);
            if (field == null) {
                // Bring it into view before giving up: a field below the fold is not in the
                // accessibility tree at all, so looking harder where we stand can never find it.
                scrollEitherWayUntilRendered(locator, 8);
                field = elementUtils.waitForFirst(locator, 5);
            }
            if (field == null) {
                throw new NoSuchElementException("No " + label
                        + " field on screen, so it was never cleared. On screen: " + visibleMessages());
            }
            // A handle can go stale between finding the field and using it - tapping it
            // re-renders the row. With a UiSelector locator UiAutomator2 reports that as
            // UiObjectNotFoundException, NOT StaleElementReferenceException, and it was escaping
            // this loop instead of simply costing one attempt. Re-finding is what the loop is
            // for, so let it do its job.
            try {
                tapElementRealistic(field);
                keyboardUtils.expectKeyboard();
                field.clear();
                if (textOf(field).isEmpty()) {
                    keyboardUtils.hideKeyboardSafely();
                    return;
                }
                int left = textOf(field).length();
                for (int i = 0; i < left + 2; i++) {
                    driver.pressKey(new io.appium.java_client.android.nativekey.KeyEvent(
                            io.appium.java_client.android.nativekey.AndroidKey.DEL));
                }
                if (textOf(field).isEmpty()) {
                    keyboardUtils.hideKeyboardSafely();
                    return;
                }
            } catch (org.openqa.selenium.WebDriverException rebuilt) {
                if (attempt == 3) throw rebuilt;        // out of attempts: report it, never hide it
            }
        }
        keyboardUtils.hideKeyboardSafely();
        WebElement field = elementUtils.waitForFirst(locator, 5);
        throw new IllegalStateException(label + " still reads \""
                + (field == null ? "<gone>" : textOf(field))
                + "\" after three attempts to clear it.");
    }

    /** True when any of these is in the tree right now, with no waiting. */
    protected boolean anyPresent(org.openqa.selenium.By... locators) {
        for (org.openqa.selenium.By locator : locators) {
            if (elementUtils.isPresent(locator)) return true;
        }
        return false;
    }

    /**
     * Walks UP from where the form stands, looking at EVERY step, and stops at the first match.
     *
     * Submit and Save sit at the FOOT of a form that is several screens tall, while the app
     * attaches its refusal to the offending FIELD above them - out of the accessibility tree
     * entirely. Waiting where the button is can therefore never see the answer, however long it
     * waits: MEASURED, raising that wait from 5 s to 15 s made Save SLOWER (14.9 s to 28.4 s)
     * because it simply burned longer before tapping again. Going to look finds it a step or two
     * away.
     */
    protected boolean sweepUpFor(org.openqa.selenium.By... locators) {
        for (int step = 0; step < 8; step++) {
            // A drag starting on a text field raises the keypad, which blinds the rest of the sweep.
            keyboardUtils.dismissKeyboardWithoutBack();
            if (anyPresent(locators)) return true;
            String before = scrollPositionFingerprint();
            scrollUpStep();
            if (scrollPositionFingerprint().equals(before)) break;       // the top of the form
        }
        keyboardUtils.dismissKeyboardWithoutBack();
        return anyPresent(locators);
    }

    public void scrollFormToTop() { scrollToTopByGesture(8); }

    /** Whether the field is in the tree WITHOUT scrolling — lets a scroll test prove it moved. */
    public boolean isFieldPresentWithoutScrolling(String hint) {
        return elementUtils.isPresent(AppiumBy.xpath("//*[starts-with(@hint,'" + hint + "')]"));
    }

    /** A realistic press on the field carrying this hint, scrolled into view first. */
    public void tapFieldWithHint(String hint) { tapElementRealistic(fieldWithHint(hint)); }

    /** Every field in the tree, hint and bounds, in ONE pass — reading them one at a time lets the
     *  form scroll between reads and the positions stop being comparable. */
    public List<java.util.Map<String, Integer>> renderedFieldBoxes() {
        List<java.util.Map<String, Integer>> boxes = new java.util.ArrayList<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement f : driver.findElements(AppiumBy.xpath("//*[@hint]"))) {
                String hint = String.valueOf(f.getAttribute("hint"));
                if ("null".equals(hint) || hint.isEmpty() || "false".equals(hint)) continue;
                java.util.Map<String, Integer> box = new java.util.LinkedHashMap<>();
                box.put("left", f.getLocation().getX());
                box.put("right", f.getLocation().getX() + f.getSize().getWidth());
                box.put("top", f.getLocation().getY());
                box.put("bottom", f.getLocation().getY() + f.getSize().getHeight());
                boxes.add(box);
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return boxes;
    }
}
