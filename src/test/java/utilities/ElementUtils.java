package utilities;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Zero-implicit-wait element utilities.
 *
 * ROOT CAUSE CONTEXT:
 *  AppHooks.returnToListScreen() restores implicit wait to 10 s after every
 *  scenario. Without explicit management here, every findElements() call waits
 *  up to 10 s before returning an empty list — making state polls (isPresent,
 *  isSearchBarOpen, getRecordByName) catastrophically slow.
 *
 * DESIGN:
 *  - disableImplicitWait() / restoreImplicitWait() are the primitives.
 *  - All public methods call them in a BATCH (one disable, one restore per
 *    method call — NOT one pair per individual findElements() call).
 *  - Callers that need multiple related checks should call disableImplicitWait()
 *    once, do all findElements() calls directly, then restoreImplicitWait().
 *  - This keeps Appium HTTP overhead at 2 extra calls per method, not 2n.
 *
 * RULE: Never call findElements() without FIRST calling disableImplicitWait().
 *
 * EXPLICIT WAITS live here and nowhere else: pages, steps and other utilities call
 * waitUntil / waitForFirst / waitForAll / waitForPresence / waitForAbsence / require*
 * instead of building their own WebDriverWait.
 */
public class ElementUtils {

    private final AndroidDriver driver;

    // Framework baseline — always zero. AppHooks keeps implicit wait at 0
    // throughout the session; all waiting is done via explicit WebDriverWait.
    public static final Duration FRAMEWORK_WAIT = Duration.ZERO;
    // Poll interval trades "how late we notice readiness" against round-trip traffic.
    // MEASURED on this wireless-ADB setup: dropping these to 120/150 ms made a 4-scenario
    // run go 113 s -> 190 s, because waits that run long or time out then issue 2-3x more
    // findElements() round-trips. Latency to notice readiness is NOT the bottleneck here;
    // round-trip count is. Do not tighten these without re-measuring.
    public static final Duration POLL_FAST       = Duration.ofMillis(300);
    public static final Duration POLL_STD        = Duration.ofMillis(400);
    // Two quick rect reads tell "still sliding" from "at rest"; a 300 ms gap would hide a short animation.
    public static final Duration POLL_SETTLE     = Duration.ofMillis(100);

    /**
     * Last implicit-wait value pushed to the Appium server, shared per JVM because the
     * timeout is server-side session state, not per-ElementUtils-instance state.
     * null = unknown (nothing pushed yet this run).
     */
    private static Duration appliedImplicitWait = null;

    public ElementUtils(AndroidDriver driver) {
        this.driver = driver;
    }

    // ═══════════════════════════════════════════════════════
    //  IMPLICIT WAIT MANAGEMENT
    // ═══════════════════════════════════════════════════════

    /**
     * Disables Appium server-side implicit wait.
     * Call ONCE before a batch of findElements() checks.
     * Each findElements() call returns immediately (~50 ms) with zero implicit wait.
     */
    public void disableImplicitWait() {
        applyImplicitWait(Duration.ZERO);
    }

    /**
     * Restores implicit wait to the framework baseline (zero — see FRAMEWORK_WAIT).
     * Call ONCE after a batch of findElements() checks completes.
     */
    public void restoreImplicitWait() {
        applyImplicitWait(FRAMEWORK_WAIT);
    }

    /**
     * Pushes an implicit-wait value to the server only when it actually differs from what the
     * session already has.
     *
     * Every wait/presence helper below brackets itself with disable…restore, and both ends set
     * ZERO (FRAMEWORK_WAIT is ZERO), so without this guard each check paid two extra HTTP
     * round-trips to change nothing — three round-trips to answer a one-round-trip question.
     * Over wireless ADB that dominated the suite's runtime.
     */
    private void applyImplicitWait(Duration value) {
        if (value.equals(appliedImplicitWait)) return;
        driver.manage().timeouts().implicitlyWait(value);
        appliedImplicitWait = value;
    }

    /** Call after anything sets the implicit wait outside this class (or on a new session). */
    public static void forgetImplicitWaitState() {
        appliedImplicitWait = null;
    }

    /**
     * No Appium session is attached (released while the screen is read over adb): a wait then only polls adb reads, and
     * must not push a timeout to the closed driver (2026-11-22: "Session ID is null" from a wait between two adb
     * screenshots). The next session starts with forgetImplicitWaitState().
     */
    public static void sessionReleased() {
        appliedImplicitWait = FRAMEWORK_WAIT;
    }

    // ═══════════════════════════════════════════════════════
    //  ZERO-WAIT PRESENCE CHECKS
    // ═══════════════════════════════════════════════════════

    /**
     * Instant presence check — guaranteed zero implicit wait.
     * Disable → findElements → restore. One round-trip to the Appium server.
     * Use for isolated checks. For batched checks, call disableImplicitWait()
     * once before the group and restoreImplicitWait() after.
     */
    public boolean isElementPresent(By locator) {
        SessionHealth.failFastIfWedged();
        disableImplicitWait();
        long startedAt = System.currentTimeMillis();
        try {
            return !driver.findElements(locator).isEmpty();
        } finally {
            ActionTimeline.record("find", locator.toString(), startedAt);
            restoreImplicitWait();
        }
    }

    // Named aliases — backed by the zero-wait isElementPresent().
    public boolean isPresent(By locator) {
        return isElementPresent(locator);
    }

    public boolean isPresentByAccessibility(String id) {
        return isElementPresent(AppiumBy.accessibilityId(id));
    }

    public boolean isPresentByUIAutomator(String selector) {
        return isElementPresent(AppiumBy.androidUIAutomator(selector));
    }

    public boolean isPresentByXPath(String xpath) {
        return isElementPresent(AppiumBy.xpath(xpath));
    }

    // ═══════════════════════════════════════════════════════
    //  INSTANT ELEMENT RETRIEVAL (zero wait)
    // ═══════════════════════════════════════════════════════

    /**
     * Returns the first matching element or null — zero implicit wait.
     * Result cached in local variable; one round-trip to Appium server.
     */
    public WebElement firstOrNull(By locator) {
        SessionHealth.failFastIfWedged();
        disableImplicitWait();
        try {
            List<WebElement> list = driver.findElements(locator);
            return list.isEmpty() ? null : list.get(0);
        } finally {
            restoreImplicitWait();
        }
    }

    public WebElement firstOrNullByAccessibility(String id) {
        return firstOrNull(AppiumBy.accessibilityId(id));
    }

    public WebElement firstOrNullByUIAutomator(String selector) {
        return firstOrNull(AppiumBy.androidUIAutomator(selector));
    }

    // ═══════════════════════════════════════════════════════
    //  EXPLICIT WAITS — every wait in the framework goes through here
    // ═══════════════════════════════════════════════════════

    /**
     * The one explicit wait. Polls {@code condition} until it returns something other than null or
     * FALSE and returns that value, or null once {@code timeoutSecs} run out. Every other wait in this
     * class is a named case of it, so pages and steps never build a WebDriverWait of their own.
     *
     * Zero implicit wait for the whole poll, and the time spent is recorded in the WaitBudget under
     * {@code what}. A read that throws only means "look again": UiAutomator2 reports a node that went
     * stale mid-read as a generic server error as often as a StaleElementReferenceException. Only a
     * dead UiAutomator2 server ends the wait early. A condition that must abort the wait cannot do it
     * by throwing: capture the reason, return non-null, and throw after the wait.
     */
    public <T> T waitUntil(String what, int timeoutSecs, Function<AndroidDriver, T> condition) {
        return waitUntil(what, timeoutSecs, POLL_FAST, condition);
    }

    /** {@link #waitUntil(String, int, Function)} with a caller-chosen poll interval. */
    public <T> T waitUntil(String what, int timeoutSecs, Duration poll, Function<AndroidDriver, T> condition) {
        return waitUntil(what, Duration.ofSeconds(timeoutSecs), poll, condition);
    }

    /** {@link #waitUntil(String, int, Function)} for a timeout that is not whole seconds. */
    public <T> T waitUntil(String what, Duration timeout, Duration poll, Function<AndroidDriver, T> condition) {
        SessionHealth.failFastIfWedged();
        disableImplicitWait();
        long startedAt = System.currentTimeMillis();
        boolean timedOut = true;
        int depth = ActionTimeline.enter();
        try {
            T value = new WebDriverWait(driver, timeout)
                    .pollingEvery(poll)
                    .until(d -> {
                        try {
                            return condition.apply(driver);
                        } catch (RuntimeException failedRead) {
                            SessionHealth.note(failedRead);
                            SessionHealth.failFastIfWedged();
                            return null;
                        }
                    });
            timedOut = false;
            return value;
        } catch (Exception e) {
            SessionHealth.note(e);
            return null;
        } finally {
            ActionTimeline.leave(depth);
            ActionTimeline.record(timedOut ? "wait-timeout" : "wait", what + " (max " + timeout.toSeconds() + " s)", startedAt);
            WaitBudget.record(what, System.currentTimeMillis() - startedAt, timedOut);
            restoreImplicitWait();
        }
    }

    /** True once {@code condition} holds, false when {@code timeoutSecs} run out. */
    public boolean waitUntilTrue(String what, int timeoutSecs, BooleanSupplier condition) {
        return waitUntilTrue(what, timeoutSecs, POLL_FAST, condition);
    }

    public boolean waitUntilTrue(String what, int timeoutSecs, Duration poll, BooleanSupplier condition) {
        return waitUntil(what, timeoutSecs, poll, d -> condition.getAsBoolean() ? Boolean.TRUE : null) != null;
    }

    /**
     * Reads {@code read} until {@code done} accepts the value, and returns the LAST value read,
     * accepted or not, so a caller that then fails can say what the screen showed.
     */
    public <T> T waitForValue(String what, int timeoutSecs, Supplier<T> read, Predicate<T> done) {
        return waitForValue(what, timeoutSecs, POLL_FAST, read, done);
    }

    public <T> T waitForValue(String what, int timeoutSecs, Duration poll, Supplier<T> read, Predicate<T> done) {
        AtomicReference<T> last = new AtomicReference<>();
        waitUntil(what, timeoutSecs, poll, d -> {
            T value = read.get();
            last.set(value);
            return done.test(value) ? Boolean.TRUE : null;
        });
        return last.get();
    }

    public static <T> T waitFor(String what, Duration timeout, Duration poll, Supplier<T> condition) {
        long startedAt = System.currentTimeMillis();
        boolean timedOut = true;
        int depth = ActionTimeline.enter();
        try {
            T value = new org.openqa.selenium.support.ui.FluentWait<>(Boolean.TRUE)
                    .withTimeout(timeout)
                    .pollingEvery(poll)
                    .ignoring(RuntimeException.class)
                    .until(ignored -> {
                        T read = condition.get();
                        return read == null || Boolean.FALSE.equals(read) ? null : read;
                    });
            timedOut = false;
            return value;
        } catch (TimeoutException e) {
            return null;
        } finally {
            ActionTimeline.leave(depth);
            ActionTimeline.record(timedOut ? "wait-timeout" : "wait", what + " (max " + timeout.toSeconds() + " s)", startedAt);
            WaitBudget.record(what, System.currentTimeMillis() - startedAt, timedOut);
        }
    }

    /** {@link #waitUntil(String, int, Function)} that throws instead of returning null. */
    public <T> T require(String what, int timeoutSecs, Function<AndroidDriver, T> condition) {
        T value = waitUntil(what, timeoutSecs, condition);
        if (value == null) throw new TimeoutException("Waited " + timeoutSecs + " s for " + what);
        return value;
    }

    // ── by locator ──────────────────────────────────────────

    /** The first match once there is one, or null on timeout. */
    public WebElement waitForFirst(By locator, int timeoutSecs) {
        return waitUntil(locator.toString(), timeoutSecs, d -> first(d.findElements(locator)));
    }

    public WebElement waitForFirstByAccessibility(String id, int timeoutSecs) {
        return waitForFirst(AppiumBy.accessibilityId(id), timeoutSecs);
    }

    public WebElement waitForFirstByUIAutomator(String selector, int timeoutSecs) {
        return waitForFirst(AppiumBy.androidUIAutomator(selector), timeoutSecs);
    }

    /** Every match once there is at least one, or an empty list on timeout. */
    public List<WebElement> waitForAll(By locator, int timeoutSecs) {
        List<WebElement> found = waitUntil(locator.toString(), timeoutSecs, d -> {
            List<WebElement> matches = d.findElements(locator);
            return matches.isEmpty() ? null : matches;
        });
        return found == null ? List.of() : found;
    }

    /** True when the element appears within timeoutSecs. */
    public boolean waitForPresence(By locator, int timeoutSecs) {
        return waitForPresence(locator, timeoutSecs, POLL_STD);
    }

    /**
     * Presence at a caller-chosen poll interval. Each poll dumps the whole accessibility tree; while a
     * heavy screen is still loading, polling fast overwhelms the UiAutomator2 server ("socket hang up"),
     * so poll slowly there. The element is still reported the moment it appears.
     */
    public boolean waitForPresence(By locator, int timeoutSecs, Duration poll) {
        return waitUntil(locator.toString(), timeoutSecs, poll,
                d -> d.findElements(locator).isEmpty() ? null : Boolean.TRUE) != null;
    }

    public boolean waitForPresenceByAccessibility(String id, int timeoutSecs) {
        return waitForPresence(AppiumBy.accessibilityId(id), timeoutSecs);
    }

    public boolean waitForPresenceByUIAutomator(String selector, int timeoutSecs) {
        return waitForPresence(AppiumBy.androidUIAutomator(selector), timeoutSecs);
    }

    /** True when the locator matches nothing within timeoutSecs. */
    public boolean waitForAbsence(By locator, int timeoutSecs) {
        return waitUntil("ABSENCE " + locator, timeoutSecs, POLL_STD,
                d -> d.findElements(locator).isEmpty() ? Boolean.TRUE : null) != null;
    }

    public boolean waitForAbsenceByAccessibility(String id, int timeoutSecs) {
        return waitForAbsence(AppiumBy.accessibilityId(id), timeoutSecs);
    }

    public boolean waitForAbsenceByXPath(String xpath, int timeoutSecs) {
        return waitForAbsence(AppiumBy.xpath(xpath), timeoutSecs);
    }

    /** Taps the first match the moment it appears; false when it never does. */
    public boolean clickWhenFound(By locator, int timeoutSecs) {
        return clickWhenFound(locator, timeoutSecs, POLL_FAST);
    }

    /** {@link #clickWhenFound(By, int)} at a caller-chosen poll interval (see waitForPresence). */
    public boolean clickWhenFound(By locator, int timeoutSecs, Duration poll) {
        return waitUntil("CLICK " + locator, timeoutSecs, poll, d -> {
            WebElement found = first(d.findElements(locator));
            if (found == null) return null;
            new ActionHelper(driver).tapElementRealistic(found);
            return Boolean.TRUE;
        }) != null;
    }

    public boolean clickWhenFoundByAccessibility(String id, int timeoutSecs) {
        return clickWhenFound(AppiumBy.accessibilityId(id), timeoutSecs);
    }

    public boolean clickWhenFoundByUIAutomator(String selector, int timeoutSecs) {
        return clickWhenFound(AppiumBy.androidUIAutomator(selector), timeoutSecs);
    }

    // ── on an element already found ─────────────────────────

    /** True once the element is displayed, false on timeout. */
    public boolean waitForVisible(WebElement element, int timeoutSecs) {
        return waitUntilTrue("VISIBLE element", timeoutSecs, element::isDisplayed);
    }

    /** True once the element is gone or hidden, false on timeout. */
    public boolean waitForInvisible(WebElement element, int timeoutSecs) {
        return waitUntilTrue("INVISIBLE element", timeoutSecs, () -> {
            try { return !element.isDisplayed(); } catch (StaleElementReferenceException gone) { return true; }
        });
    }

    /** The element's bounds once two reads in a row agree (it has stopped moving); the last read on timeout. */
    public Rectangle waitForSettledRect(WebElement element, int timeoutSecs) {
        AtomicReference<Rectangle> previous = new AtomicReference<>();
        AtomicReference<Rectangle> last = new AtomicReference<>();
        waitUntil("SETTLED element", timeoutSecs, POLL_SETTLE, d -> {
            Rectangle now = element.getRect();
            last.set(now);
            return now.equals(previous.getAndSet(now)) ? Boolean.TRUE : null;
        });
        return last.get();
    }

    /** The element once it is displayed; throws when it is not within timeoutSecs. */
    public WebElement requireVisible(WebElement element, int timeoutSecs) {
        if (!waitForVisible(element, timeoutSecs)) {
            throw new TimeoutException("Element not displayed within " + timeoutSecs + " s: " + element);
        }
        return element;
    }

    /** The element once it is displayed and enabled; throws when it is not within timeoutSecs. */
    public WebElement requireClickable(WebElement element, int timeoutSecs) {
        if (!waitUntilTrue("CLICKABLE element", timeoutSecs, () -> element.isDisplayed() && element.isEnabled())) {
            throw new TimeoutException("Element not clickable within " + timeoutSecs + " s: " + element);
        }
        return element;
    }

    private static WebElement first(List<WebElement> matches) {
        return matches.isEmpty() ? null : matches.get(0);
    }
}
