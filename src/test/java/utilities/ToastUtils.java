package utilities;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.List;

/**
 * Generic, FAST toast/snackbar handling — reusable on every screen.
 *
 * Framework-wide rules implemented here:
 *  - DETECT fast: ONE polling loop checks text AND content-desc together (200 ms poll) and
 *    returns the moment the toast appears — never two sequential locator timeouts.
 *  - DISMISS immediately: swipe the toast right-to-left across ITS OWN bounds — never wait
 *    for the ~4-8 s auto-expiry. Toasts overlay the AppBar and intercept taps (e.g. the back
 *    arrow), so clearing them promptly also prevents dropped taps.
 *  - NEVER block: if a toast cannot be swiped away, proceed as soon as it is gone — after a
 *    best-effort second swipe the caller continues regardless. No Thread.sleep anywhere;
 *    implicit wait stays 0 (explicit ElementUtils polling only).
 */
public class ToastUtils {

    private static final Duration POLL = Duration.ofMillis(200);

    private final AndroidDriver driver;
    private final ElementUtils  elementUtils;

    public ToastUtils(AndroidDriver driver) {
        this.driver       = driver;
        this.elementUtils = new ElementUtils(driver);
    }

    // ── Locators (toast text may surface as text OR content-desc depending on Flutter widget) ──

    private By byText(String message) {
        return AppiumBy.androidUIAutomator(
                "new UiSelector().textContains(\"" + esc(message) + "\")");
    }

    private By byDesc(String message) {
        return AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionContains(\"" + esc(message) + "\")");
    }

    private String esc(String s) { return s.replace("\"", "\\\""); }

    /** Single non-blocking lookup across BOTH locators — no implicit-wait guard (callers add it). */
    private WebElement rawFind(String message) {
        List<WebElement> hits = driver.findElements(byText(message));
        if (!hits.isEmpty()) return hits.get(0);
        hits = driver.findElements(byDesc(message));
        return hits.isEmpty() ? null : hits.get(0);
    }

    // ── Detection ───────────────────────────────────────────────────────────────

    /** Instant, non-blocking: the visible toast element matching {@code message}, or null. */
    public WebElement findToast(String message) {
        elementUtils.disableImplicitWait();
        try { return rawFind(message); }
        catch (Exception e) { return null; }
        finally { elementUtils.restoreImplicitWait(); }
    }

    /**
     * Polls text + content-desc TOGETHER every 200 ms and returns the element the MOMENT the
     * toast appears (null on timeout). Replaces the slow two-sequential-poll pattern.
     */
    public WebElement waitForToast(String message, int timeoutSecs) {
        return elementUtils.waitUntil("toast " + message, timeoutSecs, POLL, d -> {
            try { return rawFind(message); } catch (Exception notYet) { return null; }
        });
    }

    /** True the moment a toast matching {@code message} appears within the window. */
    public boolean isToastDisplayed(String message, int timeoutSecs) {
        return waitForToast(message, timeoutSecs) != null;
    }

    // ── Verification + immediate dismissal ──────────────────────────────────────

    /**
     * Detects the toast (fast combined poll), then swipes it away IMMEDIATELY — the next step
     * can run without waiting for auto-expiry. Returns true if the toast was displayed
     * (verification result); false if it never appeared.
     */
    public boolean verifyAndDismissToast(String message, int timeoutSecs) {
        WebElement toast = waitForToast(message, timeoutSecs);
        if (toast == null) return false;
        dismissNow(toast, message);
        return true;
    }

    /** Swipe-dismisses a currently visible toast matching {@code message}; instant no-op if none. */
    public void dismissToastIfPresent(String message) {
        WebElement toast = findToast(message);
        if (toast != null) dismissNow(toast, message);
    }

    /** Polls (200 ms) until no element matches the toast text/desc; true when gone. */
    public boolean waitForToastGone(String message, int timeoutSecs) {
        return elementUtils.waitUntil("ABSENCE toast " + message, timeoutSecs, POLL, d -> {
            try { return rawFind(message) == null ? Boolean.TRUE : null; }
            catch (Exception e) { return Boolean.TRUE; } // tree churn = toast leaving
        }) != null;
    }

    // ── Internals ───────────────────────────────────────────────────────────────

    /**
     * Swipe right-to-left across the toast's OWN bounds, confirm it left the tree (≤2 s poll),
     * retry once, then proceed regardless — dismissal must never become a new wait.
     */
    private void dismissNow(WebElement toast, String message) {
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                Point loc = toast.getLocation();
                Dimension sz = toast.getSize();
                int y     = loc.getY() + sz.getHeight() / 2;
                int fromX = loc.getX() + (int) (sz.getWidth() * 0.90);
                int toX   = Math.max(5, loc.getX() + (int) (sz.getWidth() * 0.05));
                dragGesture(fromX, y, toX, y);
            } catch (Exception ignored) { /* stale element = toast already gone */ }
            if (waitForToastGone(message, 2)) return;
            WebElement again = findToast(message);
            if (again == null) return;
            toast = again;                       // re-anchor and swipe once more
        }
        // Still visible after two swipes (non-dismissible variant) — proceed; it is transient
        // and the caller must not block on it.
    }

    /** mobile: dragGesture — horizontal swipe that neither scrolls the form nor navigates. */
    private void dragGesture(int startX, int startY, int endX, int endY) {
        java.util.Map<String, Object> args = new java.util.HashMap<>();
        args.put("startX", startX);
        args.put("startY", startY);
        args.put("endX", endX);
        args.put("endY", endY);
        args.put("speed", 2500);
        driver.executeScript("mobile: dragGesture", args);
    }
}
