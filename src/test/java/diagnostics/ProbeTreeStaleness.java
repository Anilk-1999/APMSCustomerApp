package diagnostics;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.imageio.ImageIO;

import org.junit.Test;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import io.appium.java_client.android.AndroidDriver;
import testBase.BaseClass;
import utilities.ScreenSnapshot;
import utilities.ScreenSnapshot.Node;

/**
 * Diagnostic - read-only: on a Downtime Summary list that is already open (yesterday's, long), drags the list down a
 * page at a time and says after each drag whether the tree's session cards match the white card blocks on the screen;
 * when they do not, it changes the "ignoreUnimportantViews" setting (UiAutomation.setServiceInfo, which clears the
 * accessibility cache) and reads again. Nothing in the app is changed.
 *
 *   mvn test -o -Dtest=ProbeTreeStaleness -Dudid=emulator-5554
 */
public class ProbeTreeStaleness {

    @Test
    public void dragAndCompare() throws Exception {
        System.setProperty("keepAppState", "true");
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            boolean flag = false;
            for (int i = 0; i < 25; i++) {
                drag(driver, 1280, 800);
                List<Node> nodes = ScreenSnapshot.read(driver);
                BufferedImage shot = ImageIO.read(new ByteArrayInputStream(driver.getScreenshotAs(OutputType.BYTES)));
                boolean ok = matches(nodes, shot);
                System.out.println("[Stale] drag " + i + ": tree matches the screen " + ok + " " + cards(nodes));
                if (ok) continue;
                for (int r = 0; r < 3 && !ok; r++) {
                    nodes = ScreenSnapshot.read(driver);
                    ok = matches(nodes, shot);
                    System.out.println("[Stale]   plain re-read " + r + ": " + ok);
                }
                if (ok) continue;
                // 1. the cards found as elements (a search, not the page source)
                long t = System.currentTimeMillis();
                List<Node> found = new ArrayList<>();
                for (org.openqa.selenium.WebElement e : driver.findElements(io.appium.java_client.AppiumBy.androidUIAutomator(
                        "new UiSelector().resourceIdMatches(\"sessionsPage_sessionItem_\\\\d+\")"))) {
                    org.openqa.selenium.Rectangle r = e.getRect();
                    found.add(new Node("", "", e.getAttribute("resource-id"), "", "", "", r, false, false, true, true));
                }
                System.out.println("[Stale]   findElements (" + (System.currentTimeMillis() - t) + " ms): " + matches(found, shot) + " " + cards(found));
                // 2. a semantics change: a card's sheet opened (tapped where the screen shows a card) and closed by its scrim
                t = System.currentTimeMillis();
                int y = whiteRunMiddle(shot);
                driver.perform(List.of(tap(360, y)));
                boolean sheet = false;
                for (int k = 0; k < 20 && !sheet; k++) sheet = ScreenSnapshot.read(driver).stream().anyMatch(n -> n.id().equals("sessionsPage_sheet"));
                Node scrim = ScreenSnapshot.read(driver).stream().filter(n -> n.desc().trim().equals("Scrim")).findFirst().orElse(null);
                if (scrim != null) driver.perform(List.of(tap(scrim.midX(), scrim.top() + 60)));
                boolean closed = false;
                for (int k = 0; k < 20 && !closed; k++) closed = ScreenSnapshot.read(driver).stream().noneMatch(n -> n.id().equals("sessionsPage_sheet"));
                nodes = ScreenSnapshot.read(driver);
                shot = ImageIO.read(new ByteArrayInputStream(driver.getScreenshotAs(OutputType.BYTES)));
                System.out.println("[Stale]   after a card's sheet opened (" + sheet + ") and closed (" + closed + ") (" + (System.currentTimeMillis() - t) + " ms): "
                        + matches(nodes, shot) + " " + cards(nodes));
            }
        } finally {
            base.quitDriver();
        }
    }

    private static void drag(AndroidDriver driver, int fromY, int toY) {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence s = new Sequence(finger, 0);
        s.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), 560, fromY));
        s.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        s.addAction(finger.createPointerMove(Duration.ofMillis(400), PointerInput.Origin.viewport(), 560, toY));
        s.addAction(new Pause(finger, Duration.ofMillis(500)));
        s.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(s));
    }

    private static int whiteRunMiddle(BufferedImage shot) {
        int start = -1;
        for (int y = 560; y < 1440; y++) {
            boolean w = white(shot, y);
            if (w && start < 0) start = y;
            if (!w && start >= 0) {
                if (y - start > 150) return (start + y) / 2;
                start = -1;
            }
        }
        return 1000;
    }

    private static Sequence tap(int x, int y) {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence s = new Sequence(finger, 0);
        s.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
        s.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        s.addAction(new Pause(finger, Duration.ofMillis(80)));
        s.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        return s;
    }

    private static void side(AndroidDriver driver, int fromX, int toX, int y) {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence s = new Sequence(finger, 0);
        s.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), fromX, y));
        s.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        s.addAction(new Pause(finger, Duration.ofMillis(100)));
        s.addAction(finger.createPointerMove(Duration.ofMillis(500), PointerInput.Origin.viewport(), toX, y));
        s.addAction(new Pause(finger, Duration.ofMillis(300)));
        s.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(s));
    }

    private static List<Node> cardNodes(List<Node> nodes) {
        List<Node> out = new ArrayList<>();
        for (Node n : nodes) if (n.id().matches("sessionsPage_sessionItem_\\d+")) out.add(n);
        out.sort(Comparator.comparingInt(Node::top));
        return out;
    }

    private static String cards(List<Node> nodes) {
        StringBuilder b = new StringBuilder();
        for (Node n : cardNodes(nodes)) b.append(n.id().replace("sessionsPage_sessionItem_", "#")).append(' ').append(n.top()).append('-').append(n.bottom()).append("  ");
        return b.toString();
    }

    private static boolean matches(List<Node> nodes, BufferedImage shot) {
        List<Node> cards = cardNodes(nodes);
        if (cards.size() < 2) return false;
        for (int i = 0; i < cards.size(); i++) {
            Node c = cards.get(i);
            if (i > 0 && !white(shot, c.top() + 12)) return false;
            if (i < cards.size() - 1 && (!white(shot, c.bottom() - 30) || white(shot, c.bottom() - 8))) return false;
        }
        return true;
    }

    private static boolean white(BufferedImage shot, int y) {
        if (y < 0 || y >= shot.getHeight()) return false;
        int rgb = shot.getRGB(30, y);
        return (rgb >> 16 & 0xff) > 252 && (rgb >> 8 & 0xff) > 252 && (rgb & 0xff) > 252;
    }
}
