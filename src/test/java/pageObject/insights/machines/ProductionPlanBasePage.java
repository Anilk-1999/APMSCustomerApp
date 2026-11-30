package pageObject.insights.machines;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import pageObject.BasePage;
import testBase.BaseClass;
import utilities.ScreenSnapshot;
import utilities.ScreenSnapshot.Node;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * What the Production Plan screens share: one page source per look, gutter drags that never land on a field, the
 * breadcrumb row and the messages shown while a screen closes.
 */
public abstract class ProductionPlanBasePage extends BasePage {

    private static final int BREADCRUMB_TOP = 240;
    private static final int BREADCRUMB_BOTTOM = 300;
    private static final Pattern COUNT = Pattern.compile("^\\d+$");

    protected ProductionPlanBasePage(AndroidDriver driver) { super(driver); }

    // ═══════════════════════════════════════════════════════
    //  READING THE SCREEN
    // ═══════════════════════════════════════════════════════

    protected List<Node> snapshot() {
        List<Node> app = new ArrayList<>();
        for (Node n : ScreenSnapshot.read(driver)) {
            if (n.pkg().isEmpty() || n.pkg().equals(BaseClass.APP_PACKAGE)) app.add(n);
        }
        return app;
    }

    protected static Node byId(List<Node> nodes, String id) {
        for (Node n : nodes) if (n.id().equals(id)) return n;
        return null;
    }

    protected static List<Node> byIdPattern(List<Node> nodes, String regex) {
        Pattern p = Pattern.compile(regex);
        List<Node> out = new ArrayList<>();
        for (Node n : nodes) if (p.matcher(n.id()).matches()) out.add(n);
        return out;
    }

    protected static Node byDesc(List<Node> nodes, String desc) {
        for (Node n : nodes) if (n.desc().trim().equals(desc)) return n;
        return null;
    }

    protected static boolean anyDescContains(List<Node> nodes, String text) {
        for (Node n : nodes) if (n.desc().contains(text) || n.text().contains(text)) return true;
        return false;
    }

    protected static String countRightOf(List<Node> nodes, Node label) {
        if (label == null) return "";
        Node best = null;
        for (Node n : nodes) {
            if (!COUNT.matcher(n.desc().trim()).matches() || n.left() < label.right() - 4) continue;
            if (Math.abs(n.midY() - label.midY()) > 20) continue;
            if (best == null || n.left() < best.left()) best = n;
        }
        return best == null ? "" : best.desc().trim();
    }

    public String breadcrumb() {
        List<Node> nodes = snapshot();
        int top = BREADCRUMB_TOP, bottom = BREADCRUMB_BOTTOM;
        // the strip above is the emulator's; on another screen (the Galaxy A21s, 2026-11-24: 175-227) the path is the
        // row of its "Machine" crumb
        for (Node n : nodes) {
            if (n.id().isEmpty() && n.desc().trim().equals("Machine") && n.top() < 400 && (n.top() < BREADCRUMB_TOP || n.bottom() > BREADCRUMB_BOTTOM)) {
                top = n.top() - 5;
                bottom = n.bottom() + 5;
                break;
            }
        }
        List<Node> crumbs = crumbsIn(nodes, top, bottom);
        if (crumbs.isEmpty()) {
            // a path with no "Machine" crumb ("Production Plan > Control Plan") on a screen other than the emulator's:
            // the path is the row just below the screen's back arrow (A21s: arrow to 166, crumbs 184-219, 27 Nov)
            for (Node n : nodes) {
                if (n.id().matches("(?i).*back(Btn|Button)") && n.top() < 300) {
                    crumbs = crumbsIn(nodes, n.bottom(), n.bottom() + 70);
                    break;
                }
            }
        }
        crumbs.sort(Comparator.comparingInt(Node::left));
        List<String> names = new ArrayList<>();
        for (Node n : crumbs) names.add(n.desc().trim());
        return String.join(" > ", names);
    }

    /** The one-line labels without an id lying between {@code top} and {@code bottom}. */
    private static List<Node> crumbsIn(List<Node> nodes, int top, int bottom) {
        List<Node> crumbs = new ArrayList<>();
        for (Node n : nodes) {
            if (n.desc().isBlank() || n.desc().contains("\n") || !n.id().isEmpty()) continue;
            if (n.top() >= top && n.bottom() <= bottom) crumbs.add(n);
        }
        return crumbs;
    }

    public boolean isTextShown(String text, int seconds) {
        return elementUtils.waitUntilTrue("\"" + text + "\" on screen", seconds, () -> anyDescContains(snapshot(), text));
    }

    protected String position(List<Node> nodes) {
        java.util.TreeSet<String> shown = new java.util.TreeSet<>();
        for (Node n : nodes) {
            if (n.desc().isBlank() && n.id().isBlank()) continue;
            shown.add(n.id() + '|' + n.desc().hashCode());
        }
        return String.join(";", shown);
    }

    // A busy screen (a running job's timers, charts loading) publishes its new layout up to a second after a drag, so a
    // look that still matches the one before the drag is read again for 1.5 s before it counts as "did not move".
    protected List<Node> lookAfterDrag(String before) {
        List<Node> nodes = snapshot();
        long until = System.currentTimeMillis() + 1500;
        while (position(nodes).equals(before) && System.currentTimeMillis() < until) nodes = snapshot();
        return nodes;
    }

    // ═══════════════════════════════════════════════════════
    //  MOVING ABOUT
    // ═══════════════════════════════════════════════════════

    private int dragX = 12;
    private By popupTitle;
    private int drags;

    /** How many drags this page has made: a tap right after one can land while the list still springs back. */
    protected int drags() { return drags; }

    protected void inPopup(By title, Runnable action) {
        dragX = 40;
        popupTitle = title;
        try {
            action.run();
        } finally {
            dragX = 12;
            popupTitle = null;
        }
    }

    protected void gutterDrag(double fromRatio, double toRatio) {
        int height = screenSize().getHeight();
        pointerDrag(dragX, (int) (height * fromRatio), (int) (height * toRatio));
    }

    protected void pointerDrag(int x, int fromY, int toY) {
        utilities.ActionTimeline.run("drag", x + "," + fromY + "->" + toY, () -> pointerDragNow(x, fromY, toY));
    }

    private void pointerDragNow(int x, int fromY, int toY) {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence drag = new Sequence(finger, 0);
        drag.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, fromY));
        drag.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        drag.addAction(finger.createPointerMove(Duration.ofMillis(300), PointerInput.Origin.viewport(), x, toY));
        drag.addAction(new Pause(finger, Duration.ofMillis(60)));
        drag.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(drag));
        drags++;
    }

    /**
     * Drags until the element is on screen: down the screen first, then up. After each drag one lookup, then the screen
     * is read until it has moved (lookAfterDrag) and looked up again - no fixed wait for an element that the drag did
     * not bring (a 1 s wait per drag cost a second on every drag that did not reach it). Stops in a direction when the
     * screen no longer moves.
     */
    protected boolean reveal(By by, int maxDrags) {
        if (!keepKeyboard) closeKeyboardIfShown();
        if (elementUtils.isPresent(by)) return true;
        double[][] ways = {{0.65, 0.45}, {0.40, 0.62}};
        for (double[] way : ways) {
            String before = position(snapshot());
            for (int i = 0; i < maxDrags; i++) {
                gutterDrag(way[0], way[1]);
                if (elementUtils.isPresent(by)) return true;
                String now = position(lookAfterDrag(before));
                if (elementUtils.isPresent(by)) return true;
                if (now.equals(before)) break;
                before = now;
            }
        }
        return elementUtils.isPresent(by);
    }

    /**
     * Forward only: drags down until the element is on screen, never up - for a screen filled top to bottom, where what
     * comes next is below what was just done. reveal() searches down to the screen's end before it searches up, so a
     * forward flow that asked it for something already passed paid a trip to the end and back (2026-11-17, the HMI
     * journey's job sheet: the Control Plan screen and the plan form scrolled back and forth for every check and field).
     */
    protected boolean revealBelow(By by, int maxDrags) {
        return revealBelowUntil(by, null, maxDrags);
    }

    /**
     * As revealBelow, and false as soon as {@code stop} - what comes after the target on the screen - is on screen
     * without the target: the target is not there, known without searching to the screen's end.
     */
    protected boolean revealBelowUntil(By target, By stop, int maxDrags) {
        return revealBelowUntil(target, stop, maxDrags, 0.65, 0.45);
    }

    /**
     * As revealBelowUntil, each drag from {@code fromRatio} to {@code toRatio} of the screen height. A long drag (half a
     * screen) suits a target known to be far below, e.g. the next Control Plan check under an open one (2026-11-17:
     * 20% drags took 4 to reach Rejection Entry and 8 to reach Scrap Entry); a drag stays shorter than the visible area,
     * so nothing is passed unseen.
     */
    protected boolean revealBelowUntil(By target, By stop, int maxDrags, double fromRatio, double toRatio) {
        if (!keepKeyboard) closeKeyboardIfShown();
        if (elementUtils.isPresent(target)) return true;
        if (stop != null && elementUtils.isPresent(stop)) return false;
        String before = position(snapshot());
        for (int i = 0; i < maxDrags; i++) {
            gutterDrag(fromRatio, toRatio);
            String now = position(lookAfterDrag(before));
            if (elementUtils.isPresent(target)) return true;
            if (stop != null && elementUtils.isPresent(stop)) return false;
            if (now.equals(before)) return false;
            before = now;
        }
        return elementUtils.isPresent(target);
    }

    protected WebElement revealed(By by, String what) {
        if (!reveal(by, 12)) throw new org.openqa.selenium.NoSuchElementException("No " + what + " on screen. On screen: " + visibleMessages());
        return elementUtils.waitForFirst(by, 3);
    }

    protected void scrollToTop() {
        String before = position(snapshot());
        for (int i = 0; i < 12; i++) {
            gutterDrag(0.30, 0.75);
            String now = position(lookAfterDrag(before));
            if (now.equals(before)) return;
            before = now;
        }
    }

    protected void slowSwipeLeft(Rectangle r) {
        int y = r.getY() + r.getHeight() / 2;
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence drag = new Sequence(finger, 0);
        drag.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), r.getX() + (int) (r.getWidth() * 0.60), y));
        drag.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        drag.addAction(new Pause(finger, Duration.ofMillis(120)));
        drag.addAction(finger.createPointerMove(Duration.ofMillis(700), PointerInput.Origin.viewport(), r.getX() + (int) (r.getWidth() * 0.05), y));
        drag.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(drag));
    }

    protected void tapNode(Node n) { tapAtRealistic(n.midX(), n.midY()); }

    protected double blueShare(Rectangle r) { return blueShare(screen(), r); }

    protected java.awt.image.BufferedImage screen() {
        try {
            return javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(driver.getScreenshotAs(org.openqa.selenium.OutputType.BYTES)));
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException("The screenshot could not be read", e);
        }
    }

    protected static double blueShare(java.awt.image.BufferedImage shot, Rectangle r) {
        int blue = 0, sampled = 0;
        for (int y = r.y + r.height / 4; y < r.y + r.height * 3 / 4 && y < shot.getHeight(); y += 2) {
            for (int x = r.x; x < r.x + r.width && x < shot.getWidth(); x += 2) {
                int rgb = shot.getRGB(x, y);
                sampled++;
                if ((rgb & 0xFF) - ((rgb >> 16) & 0xFF) > 60) blue++;
            }
        }
        return sampled == 0 ? 0 : (double) blue / sampled;
    }

    protected void closeKeyboardIfShown() {
        if (!keyboardUtils.isKeyboardVisible()) return;
        if (popupTitle != null) {
            org.openqa.selenium.WebElement shown = elementUtils.waitForFirst(popupTitle, 3);
            if (shown == null) throw new org.openqa.selenium.NoSuchElementException("No popup title to tap to close the keyboard. On screen: " + visibleMessages());
            Rectangle title = shown.getRect();
            tapAtRealistic(title.getX() + title.getWidth() / 2, title.getY() + Math.min(40, title.getHeight() / 2));
            if (keyboardUtils.waitForKeyboardGone(3)) return;
            keyboardUtils.requireKeyboardClosed("the next step in the popup");
            return;
        }
        driver.executeScript("mobile: pressKey", Map.of("keycode", 111));
        if (keyboardUtils.waitForKeyboardGone(2)) return;
        keyboardUtils.requireKeyboardClosed("the next step on the Production Plan screen");
    }

    protected void typeAllowingRefusal(By locator, String what, String value) {
        try {
            typeInto(locator, what, value);
        } catch (IllegalStateException refused) {
            if (!String.valueOf(refused.getMessage()).contains(" holds \"")) throw refused;
            System.out.println("[ProductionPlan] " + what + " did not take all of \"" + value + "\": "
                    + refused.getMessage().substring(0, Math.min(160, refused.getMessage().length())));
        }
    }

    private boolean keepKeyboard;

    protected void typeKeepingKeyboard(By field, String what, String value) {
        keepKeyboard = true;
        try {
            typeInto(field, what, value);
        } finally {
            keepKeyboard = false;
        }
    }

    @Override
    protected boolean readsBackWithKeyboardOpen() { return keepKeyboard; }

    @Override
    protected void closeKeyboardBeforeReadBack(String about) { if (!keepKeyboard) closeKeyboardIfShown(); }

    @Override
    protected boolean revealAfterTyping(By locator) { return reveal(locator, 12); }

    // ═══════════════════════════════════════════════════════
    //  MESSAGES
    // ═══════════════════════════════════════════════════════

    protected Set<String> messagesUntil(int seconds, java.util.function.BooleanSupplier done) {
        Set<String> seen = new LinkedHashSet<>();
        elementUtils.waitUntilTrue("messages collected", seconds, () -> {
            seen.addAll(messagesOnScreen());
            return done.getAsBoolean();
        });
        seen.addAll(messagesOnScreen());
        return seen;
    }
}
