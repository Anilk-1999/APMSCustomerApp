package utilities;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebElement;

/**
 * Keyboard operations — safe wrappers that never throw on no-op.
 *
 * Flutter fields:
 *  - clear() may leave residual text → clearField() uses backspace fallback
 *  - isKeyboardShown() is reliable on Android/UiAutomator2
 */
public class KeyboardUtils {

    private final AndroidDriver driver;

    public KeyboardUtils(AndroidDriver driver) {
        this.driver = driver;
    }

    // ═══════════════════════════════════════════════════════
    //  KEYBOARD STATE
    // ═══════════════════════════════════════════════════════

    // The IME's own furniture. XPath on purpose: UiSelector searches only the app's window, the page
    // source (enableMultiWindows) holds the keyboard's window too.
    private static final org.openqa.selenium.By KEYBOARD_MARKERS = io.appium.java_client.AppiumBy.xpath(
            "//*[@content-desc='Switch input method' or @content-desc='Symbol keyboard'"
            + " or @content-desc='Symbol/Numeric keyboard' or @content-desc='Letter keyboard']");

    private static final String GBOARD = "com.google.android.inputmethod.latin";

    // Plain text on the app's screen: a label that takes no tap. In tree order the first one is the
    // popup's title or the list's breadcrumb, both above the keyboard.
    private static final org.openqa.selenium.By PLAIN_TEXT = io.appium.java_client.AppiumBy.androidUIAutomator(
            "new UiSelector().clickable(false).descriptionMatches(\"(?s).+\")");

    // The default IME, read once per run.
    private static volatile String imePackage;

    private String imePackage() {
        if (imePackage == null) {
            String ime = "";
            try {
                Object id = driver.executeScript("mobile: shell", java.util.Map.of("command", "settings",
                        "args", java.util.List.of("get", "secure", "default_input_method")));
                String value = String.valueOf(id).trim();
                if (value.contains("/")) ime = value.substring(0, value.indexOf('/'));
            } catch (Exception shellRefused) { /* the driver's own check below */ }
            imePackage = ime;
        }
        return imePackage;
    }

    // ═══════════════════════════════════════════════════════
    //  NO ON-SCREEN KEYBOARD DURING RUNS (user, 26 Nov 2026)
    //  BaseClass asks Appium for hideKeyboard: the session switches the device to Appium's EmptyIME,
    //  which draws nothing, and back to the device's own keyboard when it ends. A tapped field still
    //  takes the focus and the typed text as user input, but no keyboard covers the form or slows
    //  every call (a keyboard check took 0.9-1 s with Gboard up, 0.1 s without). Scenarios that check
    //  the keyboard itself carry @devicekeyboard and get the device's keyboard back (AppHooks).
    // ═══════════════════════════════════════════════════════

    private static final String NO_KEYBOARD_IME = "io.appium.settings/.EmptyIME";
    private static final String APPIUM_IMES = "io.appium.settings";

    /** True when the run's keyboard is Appium's, which draws nothing: no keyboard can be up. */
    private boolean noKeyboardDrawn() {
        return APPIUM_IMES.equals(imePackage());
    }

    /** The device's own keyboards back, for a scenario that checks the keyboard itself. "ime reset" restores the
     *  device's defaults, so no keyboard is named here and it works on any device. */
    public static void useDeviceKeyboard(AndroidDriver driver) {
        imeShell(driver, "reset");
        // The device applies the switch a moment later. Read in that moment, the keyboard in use still read as
        // Appium's and was cached so for the whole scenario: every check then said "no keyboard" over the number
        // keypad on screen (Edit User, Emergency No, 26 Nov). Wait until the device reports its own keyboard.
        String now = ElementUtils.waitFor("the device keyboard switched on", java.time.Duration.ofSeconds(5),
                java.time.Duration.ofMillis(300), () -> {
                    String ime = currentIme(driver);
                    return ime.contains("/") && !ime.startsWith(APPIUM_IMES) ? ime : null;
                });
        if (now == null) {
            throw new IllegalStateException("The device keyboard did not come back after \"ime reset\": the device"
                    + " still reports \"" + currentIme(driver) + "\".");
        }
        imePackage = now.substring(0, now.indexOf('/'));
        System.out.println("[Keyboard] the device's own keyboard is on for this scenario (" + imePackage + ")");
    }

    private static String currentIme(AndroidDriver driver) {
        try {
            return String.valueOf(driver.executeScript("mobile: shell", java.util.Map.of("command", "settings",
                    "args", java.util.List.of("get", "secure", "default_input_method")))).trim();
        } catch (Exception refused) {
            return "";
        }
    }

    /** Back to the keyboard that draws nothing, after a @devicekeyboard scenario. Not when the run keeps the device
     *  keyboard throughout (-DdeviceKeyboard=true). */
    public static void useNoKeyboard(AndroidDriver driver) {
        if (Boolean.getBoolean("deviceKeyboard")) return;
        imeShell(driver, "enable", NO_KEYBOARD_IME);
        imeShell(driver, "set", NO_KEYBOARD_IME);
        imePackage = APPIUM_IMES;
    }

    private static void imeShell(AndroidDriver driver, String... args) {
        try {
            driver.executeScript("mobile: shell", java.util.Map.of("command", "ime", "args", java.util.List.of(args)));
        } catch (Exception refused) {
            throw new IllegalStateException("Could not switch the device keyboard (\"ime " + String.join(" ", args)
                    + "\"): the Appium server must be started with --allow-insecure=adb_shell. " + refused.getMessage(),
                    refused);
        }
    }

    /** Gboard's frame, which holds every layout it shows; null for any other IME. */
    private org.openqa.selenium.By keyboardFrame() {
        return GBOARD.equals(imePackage()) ? io.appium.java_client.AppiumBy.id(GBOARD + ":id/keyboard_holder") : null;
    }

    /**
     * Whether a keyboard is on screen.
     *
     * Gboard: one lookup of its frame by id (~0.1 s). An id lookup searches every window, the
     * keyboard's included. {@code driver.isKeyboardShown()} runs {@code adb shell dumpsys input_method}:
     * 1.9 s a call on the Android 15 AVD, 250 s over 134 calls in one run (Appium log, 2026-10-31).
     *
     * Any other IME: {@code isKeyboardShown()}, which reports false while the numeric keypad is up,
     * so also look for the keyboard's own captions.
     */
    public boolean isKeyboardVisible() {
        if (noKeyboardDrawn()) return false;
        org.openqa.selenium.By frame = keyboardFrame();
        if (frame != null) {
            try {
                java.util.List<WebElement> found = driver.findElements(frame);
                lastFrame = found.isEmpty() ? null : found.get(0);
                return lastFrame != null;
            }
            catch (Exception unreadable) { /* ask the driver below */ }
        }
        try { if (driver.isKeyboardShown()) return true; }
        catch (Exception unavailable) { /* fall through to looking for it */ }
        try { return !driver.findElements(KEYBOARD_MARKERS).isEmpty(); }
        catch (Exception unreadable) { return false; }
    }

    private static final org.openqa.selenium.By FOCUSED_FIELD = io.appium.java_client.AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.EditText\").focused(true)");

    /**
     * True when the keyboard is up, or is on its way up for a field that has just taken focus.
     *
     * The keyboard rises a moment after the tap that focused the field, and a popup slides up with it.
     * Answering "no keyboard" in that moment left it to arrive later and move the form under the next
     * tap: RawMaterials' Submit landed on the keyboard and the form stayed open (speed1 run, 2026-10-31).
     */
    private boolean keyboardUpOrRising() {
        if (noKeyboardDrawn()) { keyboardExpected = false; return false; }
        if (isKeyboardVisible()) { keyboardExpected = false; return true; }
        if (!waitsForRisingKeyboard) {
            // Such a page waits only for the keyboard of a field it has just tapped itself (expectKeyboard): typing
            // that fast reaches the read-back before the keyboard is up, and a keyboard that arrives after the check
            // hides the field being read ("The keyboard would not close before reading back User Name", 26 Nov).
            if (!keyboardExpected) return false;
            keyboardExpected = false;
            return new ElementUtils(driver).waitUntilTrue("KEYBOARD up", 2, this::isKeyboardVisible);
        }
        java.util.List<WebElement> focused = driver.findElements(FOCUSED_FIELD);
        if (focused.isEmpty()) return false;
        // The field the keyboard was put away for keeps the focus, and its keyboard does not come back by itself: no
        // wait for it. Run 51 (2026-11-17) waited the full 2 s before every field of the job sheet form this way.
        // The resting-focus shortcut (skip the wait for the field the keyboard was put away for) is OFF: run 54
        // (2026-11-18) then failed to open the second product's Control Plan with the raw material Quantity still
        // focused. It stays off until proven on its own; restingFocus is still recorded.
        return new ElementUtils(driver).waitUntilTrue("KEYBOARD up", 2, this::isKeyboardVisible);
    }

    private boolean waitsForRisingKeyboard = true;

    /**
     * For a page whose fields are each typed and then closed by the test itself (Add / Edit User, Add / Edit Operator):
     * a field still holding the focus there is the one just typed, whose keyboard was closed on purpose and does not
     * come back, so "is a keyboard on its way up?" is answered by looking once instead of waiting 2 s for it. Measured
     * on 1.0.25 (26 Nov, timeline 125943): that wait ran out once or twice on every field of Create User with all
     * fields - 2 to 4 s a field, about 40 s of its 174 s. Per page object, so no other module changes.
     */
    public void skipWaitingForRisingKeyboard() {
        waitsForRisingKeyboard = false;
    }

    private boolean keyboardExpected;

    /** The caller has just tapped a text field: the next keyboard check waits (up to 2 s) for its keyboard to come
     *  up, even on a page that otherwise does not wait for a rising keyboard. */
    public void expectKeyboard() {
        keyboardExpected = true;
    }

    /** The focused field the keyboard is known to be down for (after it was closed, or did not rise for it). */
    private static volatile String restingFocus;

    /** A focused field's identity: its resource-id, or its bounds when it has none. */
    private static String focusOf(WebElement field) {
        try {
            String id = field.getAttribute("resource-id");
            return id != null && !id.isEmpty() ? id : "bounds:" + field.getAttribute("bounds");
        } catch (Exception gone) {
            return null;
        }
    }

    /** After the keyboard was closed: the field still holding the focus is remembered as resting. A page that does not
     *  wait for a rising keyboard never reads it, so it is not worked out there (two lookups, 0.3-0.5 s a field). */
    private void rememberRestingFocus() {
        if (!waitsForRisingKeyboard) return;
        try {
            java.util.List<WebElement> focused = driver.findElements(FOCUSED_FIELD);
            restingFocus = focused.isEmpty() ? null : focusOf(focused.get(0));
        } catch (Exception unreadable) {
            restingFocus = null;
        }
    }

    /**
     * Taps the first plain-text label above the keyboard, the way a user puts the keyboard away.
     * The app takes the focus off the field on a tap that lands on no control (device check
     * 2026-10-31: a popup title and a list header each closed the keyboard and left the screen as it was).
     * False when no such label is on screen.
     */
    private boolean tapPlainTextAboveKeyboard() {
        int top = DeviceMetrics.statusBarHeight(driver);
        int bottom = keyboardTop();
        for (WebElement text : driver.findElements(PLAIN_TEXT)) {
            try {
                // Where the label has come to rest: the popup is still sliding up with the keyboard.
                org.openqa.selenium.Rectangle r = new ElementUtils(driver).waitForSettledRect(text, 2);
                if (r == null) continue;                  // went stale on every read
                int y = r.getY() + r.getHeight() / 2;
                if (r.getWidth() == 0 || r.getHeight() > 150 || r.getY() < top || y >= bottom) continue;
                new ActionHelper(driver).tapAtRealistic(r.getX() + r.getWidth() / 2, y);
                return true;
            } catch (org.openqa.selenium.StaleElementReferenceException gone) { /* next label */ }
        }
        return false;
    }

    /** The keyboard frame the last look found. Searching for it again costs what the look did - 0.5-1 s while the
     *  keyboard is up (its window is searched too) - where its box from this handle costs 0.06 s. */
    private WebElement lastFrame;

    /** The keyboard's top edge, or the screen's bottom when it cannot be read. */
    private int keyboardTop() {
        if (lastFrame != null) {
            try { return lastFrame.getRect().getY(); }
            catch (Exception gone) { lastFrame = null; /* look it up below */ }
        }
        org.openqa.selenium.By frame = keyboardFrame();
        if (frame != null) {
            try {
                java.util.List<WebElement> found = driver.findElements(frame);
                if (!found.isEmpty()) return found.get(0).getRect().getY();
            } catch (Exception unreadable) { /* screen bottom */ }
        }
        return DeviceMetrics.screenSize(driver).getHeight();
    }

    /**
     * Waits for a keyboard that is on its way out to finish leaving; true once it is gone.
     *
     * Call it after something took the focus away (closing the search bar), BEFORE forcing the
     * keyboard down. {@code mobile: hideKeyboard} is appium-adb's hideKeyboard: it sends ESC, waits
     * a second, and sends a real BACK if the keyboard still reports itself shown. Sent to a keyboard
     * already closing by itself, that BACK reaches the app instead: run162 walked from the Health
     * list back to Machines with the X button's job done.
     */
    public boolean waitForKeyboardGone(int timeoutSecs) {
        boolean gone = new ElementUtils(driver).waitUntilTrue("KEYBOARD gone", timeoutSecs, () -> !isKeyboardVisible());
        if (gone) rememberRestingFocus();
        return gone;
    }

    // ═══════════════════════════════════════════════════════
    //  KEYBOARD DISMISS
    // ═══════════════════════════════════════════════════════

    /** Hides the keyboard. No-op if already hidden. */
    /**
     * Hides the keyboard with Appium's own call — which on Android is a BACK KEY PRESS.
     *
     * Back is banned in this project's flows: it pops the open form or popup as well as the
     * keyboard. Call {@link #dismissKeyboardWithoutBack()} instead; this is kept only as that
     * method's last resort, once the IME's own "done" action has failed.
     */
    /**
     * Kept for its 88 call sites, but it no longer does what it used to.
     *
     * It was {@code driver.hideKeyboard()}, which on Android is a BACK KEY PRESS — the thing this
     * project bans, because Back also pops the open form and, chained, walks the app out to the
     * launcher. It swallowed every exception too, so when it closed a form instead of a keyboard
     * nothing said so and the failure surfaced somewhere unrelated.
     *
     * It is also what made every text field cost seconds: the old call went to the device and
     * threw whether or not a keyboard was up, on every single field. The delegate below returns
     * immediately when there is nothing to close.
     */
    public void hideKeyboardSafely() {
        dismissKeyboardWithoutBack();
    }

    /**
     * Closes the keyboard WITHOUT pressing Back.
     *
     * Appium's {@code hideKeyboard()} on Android is implemented as a BACK key press. In this app
     * Back also pops the open popup — and, chained, walks the app right out to the launcher,
     * where the next downward gesture pulls the notification shade over everything. So: ask the
     * IME to perform its "done" action instead, and only fall back to the Back-based call if the
     * keyboard is somehow still up.
     */
    /**
     * Closes the keyboard with UiAutomator2's own hide and nothing else.
     *
     * No IME "done" fallback: performing the editor action advances focus to the next field, and
     * where that field is a dropdown the dropdown OPENS — covering the Submit button that was
     * about to be tapped. Use this before tapping a form's primary action; use
     * {@link #dismissKeyboardWithoutBack()} where the keyboard simply has to go and the focus
     * moving on does no harm.
     */
    public void hideKeyboardOnly() {
        if (!keyboardUpOrRising()) return;
        try {
            if (tapPlainTextAboveKeyboard() && waitForKeyboardGone(2)) { rememberRestingFocus(); return; }
        } catch (Exception noTap) { /* UiAutomator2's hide below */ }
        try {
            driver.executeScript("mobile: hideKeyboard", java.util.Map.of());
        } catch (Exception notSupported) { /* the caller's own check decides what happens next */ }
        if (!isKeyboardVisible()) rememberRestingFocus();
    }

    public void dismissKeyboardWithoutBack() {
        if (!keyboardUpOrRising()) return;

        // A tap on plain text outside the keyboard: ~0.5 s, no key event at all. It also closes the
        // NUMERIC keypad, which ignores both calls below.
        try {
            if (tapPlainTextAboveKeyboard() && waitForKeyboardGone(2)) { rememberRestingFocus(); return; }
        } catch (Exception noTap) { /* the calls below */ }

        // Last resort. appium-adb's hideKeyboard: ESC, then a real BACK if the keyboard still reports
        // itself shown, with a dumpsys (1.3-1.9 s) before each; 5.3 s a call on the Android 15 AVD.
        // A keyboard that is up and staying up takes that BACK itself; one already leaving does not,
        // and the BACK reaches the app.
        try {
            driver.executeScript("mobile: hideKeyboard", java.util.Map.of());
        } catch (Exception notSupported) { /* try the editor action */ }
        if (!isKeyboardVisible()) { rememberRestingFocus(); return; }

        try {
            driver.executeScript("mobile: performEditorAction", java.util.Map.of("action", "done"));
        } catch (Exception noImeAction) { /* report below */ }
        if (!isKeyboardVisible()) { rememberRestingFocus(); return; }

        // Deliberately NOT falling back to hideKeyboardSafely(): that is a Back press, which pops
        // the form as well as the keyboard. Leaving the keyboard up is the lesser problem — but
        // say so, because every scroll gesture then lands ON the keyboard and types into the
        // field, which looks like the runner hammering the keys.
        System.out.println("[Keyboard] still open after hideKeyboard and the IME done action — "
                + "gestures will land on it until it closes");
    }

    /**
     * Closes the keyboard and REFUSES to continue while it is still up.
     *
     * Call this before reading the screen. An open keypad removes every node beneath it from the
     * accessibility tree, so a validation message that is painted on screen reads as absent and a
     * field below the fold reads as empty. Both then fail as something they are not — "validation
     * not displayed", "Emergency No holds \"\"" — and point the investigation at the wrong thing.
     *
     * Failing here instead names the real problem the first time.
     */
    public void requireKeyboardClosed(String about) {
        dismissKeyboardWithoutBack();
        if (!isKeyboardVisible()) return;
        // It came up after the look above: a keyboard just switched back on (@devicekeyboard) took over 2 s to rise
        // the first time, so there was nothing to close yet (Edit User, 26 Nov). It is up now - close it.
        keyboardExpected = false;
        dismissKeyboardWithoutBack();
        if (!isKeyboardVisible()) return;
        throw new IllegalStateException(
                "The keyboard would not close before " + about + ", and while it is up every"
                + " widget beneath it is missing from the accessibility tree, so nothing read"
                + " from this screen can be trusted.");
    }

    /** Hides keyboard only if currently visible — avoids an unnecessary Appium call. */
    public void hideKeyboardIfVisible() {
        if (isKeyboardVisible()) hideKeyboardSafely();
    }

    // ═══════════════════════════════════════════════════════
    //  FIELD CLEARING
    // ═══════════════════════════════════════════════════════

    /**
     * Robustly clears a text field:
     *  1. click() to focus
     *  2. clear() to remove content
     *  3. Backspace over any text that clear() left behind (Flutter quirk)
     */
    /**
     * Empties a text field.
     *
     * The backspace loop is the LAST resort. It used to run first, sending one BACK_SPACE per
     * character plus two — fourteen separate Appium commands to clear a name like
     * "Machine_1234" — which is slow and looks like the runner hammering the keyboard. The
     * driver's own clear, and then UiAutomator2's "mobile: clearElement", each do it in one.
     */
    public void clearField(WebElement field) {
        try {
            field.click();
            field.clear();
            if (isEmpty(field)) return;

            // One command, and it empties the field outright rather than key by key.
            try {
                driver.executeScript("mobile: clearElement",
                        java.util.Map.of("elementId", ((RemoteWebElement) field).getId()));
                if (isEmpty(field)) return;
            } catch (Exception notSupported) { /* fall through to the key presses */ }

            String remaining = field.getAttribute("text");
            if (remaining != null && !remaining.isEmpty()) {
                for (int i = 0; i < remaining.length() + 2; i++) {
                    field.sendKeys(Keys.BACK_SPACE);
                }
            }
        } catch (Exception ignored) {}
    }

    /** True when the field holds no text. */
    private boolean isEmpty(WebElement field) {
        try {
            String text = field.getAttribute("text");
            return text == null || text.isEmpty();
        } catch (Exception stale) {
            return true;      // gone from the tree — nothing left to clear
        }
    }

    /**
     * Clears a field and then types the given text.
     * Equivalent to clearField() + field.sendKeys(text).
     */
    public void clearAndType(WebElement field, String text) {
        clearField(field);
        try { field.sendKeys(text); } catch (Exception ignored) {}
    }
}
