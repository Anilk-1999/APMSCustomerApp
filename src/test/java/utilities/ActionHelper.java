package utilities;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;

import java.time.Duration;

/**
 * Reusable UI-action helpers: tap, type, toggle, getText.
 * Always waits before acting — no raw element.click() without wait.
 */
public class ActionHelper {

    private final AndroidDriver driver;
    private final ElementUtils  elementUtils;

    public ActionHelper(AndroidDriver driver) {
        this.driver       = driver;
        this.elementUtils = new ElementUtils(driver);
    }

    // ── Tap / Click ───────────────────────────────────────────────────────────

    public void tap(WebElement element) {
        elementUtils.requireClickable(element, 15);
        element.click();
    }

    /** W3C PointerInput tap at the center of the given element — works for Flutter ImageViews that ignore .click(). */
    public void tapCenter(WebElement element) {
        Point loc = element.getLocation();
        int x = loc.getX() + element.getSize().getWidth() / 2;
        int y = loc.getY() + element.getSize().getHeight() / 2;
        tapAt(x, y);
    }

    /** Appium mobile: clickGesture anchored to the ELEMENT (taps its exact center via elementId) —
     *  the most reliable Flutter tap: immune to hierarchy/screen coordinate scaling and lands on the
     *  widget itself (e.g. a CheckBox) rather than a computed point that may fall on inert padding. */
    public void clickGestureElement(WebElement element) {
        java.util.Map<String, Object> args = new java.util.HashMap<>();
        args.put("elementId", ((org.openqa.selenium.remote.RemoteWebElement) element).getId());
        driver.executeScript("mobile: clickGesture", args);
    }

    /** Appium mobile: doubleClickGesture anchored to the element — two taps as ONE fast gesture (no
     *  round-trip between them), the faithful simulation of a user double-tapping a single control. */
    public void doubleClickGestureElement(WebElement element) {
        java.util.Map<String, Object> args = new java.util.HashMap<>();
        args.put("elementId", ((org.openqa.selenium.remote.RemoteWebElement) element).getId());
        driver.executeScript("mobile: doubleClickGesture", args);
    }

    /** Appium mobile: clickGesture tap at absolute screen coordinates — reliable on Flutter. */
    public void tapAt(int x, int y) {
        java.util.Map<String, Object> args = new java.util.HashMap<>();
        args.put("x", x);
        args.put("y", y);
        driver.executeScript("mobile: clickGesture", args);
    }

    /** W3C touch tap with a real press → brief hold → release at the element's center. Some Flutter
     *  GestureDetectors (e.g. CheckboxListTile rows) ignore the instantaneous mobile: clickGesture /
     *  W3C .click() but DO fire on a held pointer-down/up that mimics a finger tap. */
    /** The navy the app paints its primary action buttons in. */
    private static final int[] PRIMARY_BUTTON_RGB = {5, 79, 153};

    private boolean isPrimaryNavy(int argb) {
        int r = (argb >> 16) & 0xFF, g = (argb >> 8) & 0xFF, b = argb & 0xFF;
        return Math.abs(r - PRIMARY_BUTTON_RGB[0]) <= 18
            && Math.abs(g - PRIMARY_BUTTON_RGB[1]) <= 18
            && Math.abs(b - PRIMARY_BUTTON_RGB[2]) <= 18;
    }

    /**
     * Finds the full-width primary action bar by its PAINT rather than its reported box.
     *
     * APP DEFECT: inside this app's Flutter popups a node's reported bounds can be offset from
     * where it is drawn. Captured at the moment of the tap, the Add Product form was filled
     * correctly with Submit unobstructed, yet a tap anchored to the Submit element opened a UOM
     * dropdown — the box it reported sat on a dropdown row further up the form.
     *
     * @return the painted centre, or null when no such bar is on screen
     */
    public Point findPaintedActionBar() {
        try {
            byte[] png = driver.getScreenshotAs(org.openqa.selenium.OutputType.BYTES);
            java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(
                    new java.io.ByteArrayInputStream(png));
            if (img == null) return null;

            // Collect SOLID bands, not every row that happens to carry navy. A focused field
            // draws a full-width navy OUTLINE, and averaging the first and last navy row put the
            // tap in the empty space between that outline and the real bar further down.
            int bandTop = -1, bandBottom = -1, bandX0 = 0, bandX1 = 0;
            int bestTop = -1, bestBottom = -1, bestX0 = 0, bestX1 = 0;
            for (int y = 0; y <= img.getHeight(); y += 2) {
                int run = 0, start = -1, rowBest = 0, rs = 0, re = 0;
                if (y < img.getHeight()) {
                    for (int x = 0; x < img.getWidth(); x++) {
                        if (isPrimaryNavy(img.getRGB(x, y))) {
                            if (run == 0) start = x;
                            run++;
                        } else {
                            if (run > rowBest) { rowBest = run; rs = start; re = x; }
                            run = 0;
                        }
                    }
                    if (run > rowBest) { rowBest = run; rs = start; re = img.getWidth(); }
                }
                boolean wide = y < img.getHeight() && rowBest > img.getWidth() / 2;
                if (wide) {
                    if (bandTop < 0) { bandTop = y; bandX0 = rs; bandX1 = re; }
                    bandBottom = y;
                } else if (bandTop >= 0) {
                    if (bandBottom - bandTop > bestBottom - bestTop) {
                        bestTop = bandTop; bestBottom = bandBottom; bestX0 = bandX0; bestX1 = bandX1;
                    }
                    bandTop = -1;
                }
            }
            // A filled action bar is tens of pixels tall; a field's outline is two or three.
            if (bestTop < 0 || bestBottom - bestTop < 20) return null;

            org.openqa.selenium.Dimension screen = driver.manage().window().getSize();
            double sx = (double) screen.getWidth() / img.getWidth();
            double sy = (double) screen.getHeight() / img.getHeight();
            return new Point((int) (((bestX0 + bestX1) / 2) * sx),
                             (int) (((bestTop + bestBottom) / 2) * sy));
        } catch (Exception cannotLook) {
            return null;
        }
    }

    /**
     * Small icons painted in one colour in the right-hand part of the screen, top to bottom, by their
     * PAINT - for dialog controls whose reported boxes are wrong (see findPaintedActionBar). Each icon
     * is a band of rows holding the colour; bands closer than 8 px are one icon.
     *
     * @param rgb       the icon's colour, matched within 18 per channel
     * @param fromXPart where the scanned strip starts, as a share of the width (0.75 = the right quarter)
     * @return the painted centres, top first; empty when none or the screen could not be read
     */
    public java.util.List<Point> findPaintedIcons(int[] rgb, double fromXPart) {
        return findPaintedIcons(rgb, fromXPart, null);
    }

    /**
     * As {@link #findPaintedIcons(int[], double)}, scanning only the rows whose background (read at a tenth
     * of the width) is {@code rowRgb} - e.g. a dialog's title bar, so that dimmed content behind the dialog's
     * scrim, which can carry the same grey as an icon, is never taken for one. Null scans every row.
     */
    public java.util.List<Point> findPaintedIcons(int[] rgb, double fromXPart, int[] rowRgb) {
        java.util.List<Point> icons = new java.util.ArrayList<>();
        try {
            byte[] png = driver.getScreenshotAs(org.openqa.selenium.OutputType.BYTES);
            java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(png));
            if (img == null) return icons;
            int x0 = (int) (img.getWidth() * fromXPart);
            int top = -1, bottom = -1;
            long sumX = 0, hits = 0;
            for (int y = 0; y <= img.getHeight(); y++) {
                boolean rowHas = false;
                boolean rowInBand = rowRgb == null || (y < img.getHeight() && near(img.getRGB(img.getWidth() / 10, y), rowRgb, 6));
                if (y < img.getHeight() && rowInBand) {
                    for (int x = x0; x < img.getWidth(); x++) {
                        int argb = img.getRGB(x, y);
                        int r = (argb >> 16) & 0xFF, g = (argb >> 8) & 0xFF, b = argb & 0xFF;
                        if (Math.abs(r - rgb[0]) <= 18 && Math.abs(g - rgb[1]) <= 18 && Math.abs(b - rgb[2]) <= 18) {
                            rowHas = true;
                            sumX += x;
                            hits++;
                        }
                    }
                }
                if (rowHas) {
                    if (top < 0) top = y;
                    bottom = y;
                } else if (top >= 0 && (y - bottom > 8 || y == img.getHeight())) {
                    if (bottom - top >= 8) icons.add(new Point((int) (sumX / hits), (top + bottom) / 2));
                    top = -1;
                    sumX = 0;
                    hits = 0;
                }
            }
            org.openqa.selenium.Dimension screen = driver.manage().window().getSize();
            double sx = (double) screen.getWidth() / img.getWidth();
            double sy = (double) screen.getHeight() / img.getHeight();
            java.util.List<Point> scaled = new java.util.ArrayList<>();
            for (Point p : icons) scaled.add(new Point((int) (p.getX() * sx), (int) (p.getY() * sy)));
            return scaled;
        } catch (Exception cannotLook) {
            return icons;
        }
    }

    private static boolean near(int argb, int[] rgb, int tolerance) {
        int r = (argb >> 16) & 0xFF, g = (argb >> 8) & 0xFF, b = argb & 0xFF;
        return Math.abs(r - rgb[0]) <= tolerance && Math.abs(g - rgb[1]) <= tolerance && Math.abs(b - rgb[2]) <= tolerance;
    }

    public void tapElementRealistic(WebElement element) {
        Point loc = element.getLocation();
        org.openqa.selenium.Dimension sz = element.getSize();
        tapAtRealistic(loc.getX() + sz.getWidth() / 2, loc.getY() + sz.getHeight() / 2);
    }

    /** W3C touch tap (press → ~120 ms hold → release) at absolute screen coordinates. */
    public void tapAtRealistic(int x, int y) {
        org.openqa.selenium.interactions.PointerInput finger =
                new org.openqa.selenium.interactions.PointerInput(
                        org.openqa.selenium.interactions.PointerInput.Kind.TOUCH, "finger");
        org.openqa.selenium.interactions.Sequence tap =
                new org.openqa.selenium.interactions.Sequence(finger, 1);
        tap.addAction(finger.createPointerMove(Duration.ZERO,
                org.openqa.selenium.interactions.PointerInput.Origin.viewport(), x, y));
        tap.addAction(finger.createPointerDown(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
        tap.addAction(finger.createPointerMove(Duration.ofMillis(120),
                org.openqa.selenium.interactions.PointerInput.Origin.viewport(), x, y));
        tap.addAction(finger.createPointerUp(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(java.util.Collections.singletonList(tap));
    }

    /** Appium mobile: dragGesture between absolute screen coordinates — used to swipe-dismiss
     *  a toast/banner (right-to-left) without triggering a vertical scroll. */
    public void dragFromTo(int startX, int startY, int endX, int endY) {
        java.util.Map<String, Object> args = new java.util.HashMap<>();
        args.put("startX", startX);
        args.put("startY", startY);
        args.put("endX", endX);
        args.put("endY", endY);
        args.put("speed", 2500);
        driver.executeScript("mobile: dragGesture", args);
    }

    // ── Text input ────────────────────────────────────────────────────────────

    public void clearAndType(WebElement element, String text) {
        elementUtils.requireVisible(element, 15);
        element.click();
        // After clicking a Flutter text field, wait until it accepts clear() —
        // this replaces Thread.sleep and correctly handles the Flutter render cycle.
        elementUtils.require("field accepts clear()", 5, d -> {
            try { element.clear(); return true; }
            catch (Exception e) { return false; }
        });
        element.sendKeys(text);
    }

    public void typeText(WebElement element, String text) {
        elementUtils.requireVisible(element, 15);
        element.sendKeys(text);
    }

    public void clearField(WebElement element) {
        elementUtils.requireVisible(element, 15);
        element.clear();
    }

    // ── Read text ─────────────────────────────────────────────────────────────

    public String getText(WebElement element) {
        elementUtils.requireVisible(element, 15);
        return element.getText();
    }

    // ── Toggle ────────────────────────────────────────────────────────────────

    /**
     * Turns toggle ON if it isn't already.
     */
    public void enableToggle(WebElement toggle) {
        elementUtils.requireVisible(toggle, 15);
        if (!"true".equals(toggle.getAttribute("checked"))) {
            toggle.click();
        }
    }

    /**
     * Turns toggle OFF if it isn't already.
     */
    public void disableToggle(WebElement toggle) {
        elementUtils.requireVisible(toggle, 15);
        if ("true".equals(toggle.getAttribute("checked"))) {
            toggle.click();
        }
    }

    /**
     * Simply flips the toggle (use when you don't care about current state).
     */
    public void clickToggle(WebElement toggle) {
        elementUtils.requireClickable(toggle, 15);
        toggle.click();
    }

    public boolean isToggleOn(WebElement toggle) {
        elementUtils.requireVisible(toggle, 15);
        return "true".equals(toggle.getAttribute("checked"));
    }

    // ── State checks ──────────────────────────────────────────────────────────

    public boolean isDisplayed(WebElement element) {
        try {
            return elementUtils.waitForVisible(element, 5) && element.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isEnabled(WebElement element) {
        try {
            elementUtils.requireVisible(element, 5);
            return element.isEnabled();
        } catch (Exception e) {
            return false;
        }
    }
}
