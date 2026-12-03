package utilities;

import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebDriver;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * One page source, parsed once: every node with its id, label, text, hint, bounds and state. A check that reads the
 * snapshot costs one round trip (~350 ms) where a lookup per element costs ~200 ms each.
 */
public final class ScreenSnapshot {

    private ScreenSnapshot() { }

    /** A node of the page source; {@code desc} and {@code text} keep their line breaks. */
    public record Node(String pkg, String cls, String id, String desc, String text, String hint, Rectangle box,
                       boolean checked, boolean selected, boolean enabled, boolean clickable) {
        public int top() { return box.getY(); }
        public int bottom() { return box.getY() + box.getHeight(); }
        public int left() { return box.getX(); }
        public int right() { return box.getX() + box.getWidth(); }
        public int midX() { return box.getX() + box.getWidth() / 2; }
        public int midY() { return box.getY() + box.getHeight() / 2; }
        public boolean overlapsX(Node o) { return left() < o.right() && o.left() < right(); }
        public String value() { return (desc.isEmpty() ? text : desc).trim(); }
    }

    private static final Pattern NODE_TAG = Pattern.compile("<([\\w.$]+)\\s([^>]*?)/?>");
    private static final Pattern NODE_ATTR = Pattern.compile("([\\w:-]+)=\"([^\"]*)\"");
    private static final Pattern BOUNDS = Pattern.compile("\\[(-?\\d+),(-?\\d+)\\]\\[(-?\\d+),(-?\\d+)\\]");

    /** Every node on screen with bounds, in tree order. */
    public static List<Node> read(WebDriver driver) {
        return ActionTimeline.time("read-screen", "customer app page source", () -> parse(driver.getPageSource()));
    }

    /** Where the screen stands; equal fingerprints around a scroll mean it did not move. */
    public static String fingerprint(WebDriver driver) {
        StringBuilder sb = new StringBuilder();
        for (Node n : read(driver)) {
            if (!n.id().isEmpty() || !n.desc().isEmpty()) sb.append(n.id()).append(n.desc()).append('@').append(n.top()).append('|');
        }
        return sb.toString();
    }

    public static List<Node> parse(String pageSource) {
        List<Node> nodes = new ArrayList<>();
        Matcher tag = NODE_TAG.matcher(pageSource);
        while (tag.find()) {
            Map<String, String> a = new HashMap<>();
            Matcher m = NODE_ATTR.matcher(tag.group(2));
            while (m.find()) a.put(m.group(1), unescape(m.group(2)));
            Matcher b = BOUNDS.matcher(a.getOrDefault("bounds", ""));
            if (!b.find()) continue;
            int x1 = Integer.parseInt(b.group(1)), y1 = Integer.parseInt(b.group(2));
            int x2 = Integer.parseInt(b.group(3)), y2 = Integer.parseInt(b.group(4));
            nodes.add(new Node(a.getOrDefault("package", ""), tag.group(1), a.getOrDefault("resource-id", ""),
                    a.getOrDefault("content-desc", ""), a.getOrDefault("text", ""), a.getOrDefault("hint", ""),
                    new Rectangle(x1, y1, y2 - y1, x2 - x1),
                    "true".equals(a.get("checked")), "true".equals(a.get("selected")),
                    !"false".equals(a.get("enabled")), "true".equals(a.get("clickable"))));
        }
        return nodes;
    }

    private static String unescape(String s) {
        return s.replace("&#10;", "\n").replace("&quot;", "\"").replace("&apos;", "'")
                .replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&");
    }
}
