package pageObject.configurations.units;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import pageObject.BasePage;
import utilities.Locators;
import utilities.ScreenSnapshot;
import utilities.ScreenSnapshot.Node;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A unit's Notification Setting: tabs of notification events, each with its own switch. */
public class UnitNotificationPage extends BasePage {

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS
    // ═══════════════════════════════════════════════════════════

    private static final By BACK_BTN = Locators.id("faultsPage_backBtn");
    private static final By TITLE    = Locators.description("Notification Setting");
    private static final Pattern TAB = Pattern.compile("(?s)([^\\n]+)\\nTab (\\d+) of (\\d+)");
    private static final By SUBMIT_BTN = Locators.description("Submit");
    private static final By EXIT_YES   = Locators.id("backPop_confirmExitBtn");
    private static final By EXIT_CLOSE = Locators.id("backPop_closeBtn");
    private static final Pattern BANNER = Pattern.compile("(?s)^(Success|Invalid|Alert|Error|Failed|Warning)\\b.*");

    public UnitNotificationPage(AndroidDriver driver) {
        super(driver);
    }

    public record Event(String title, String switchId, boolean on) {
    }

    // ═══════════════════════════════════════════════════════════
    //  READING
    // ═══════════════════════════════════════════════════════════

    public boolean isDisplayed() {
        return elementUtils.waitForPresence(BACK_BTN, 15) && elementUtils.waitForPresence(TITLE, 10)
                && elementUtils.waitForPresence(Locators.idMatching("faultsPage_faultItem_.*"), 15);
    }

    public List<String> tabs() {
        Map<Integer, String> found = new LinkedHashMap<>();
        int total = -1;
        for (int step = 0; step < 12; step++) {
            for (Node n : ScreenSnapshot.read(driver)) {
                Matcher m = TAB.matcher(n.desc());
                if (m.matches()) {
                    found.putIfAbsent(Integer.parseInt(m.group(2)), m.group(1).trim());
                    total = Integer.parseInt(m.group(3));
                }
            }
            if (total > 0 && found.size() >= total) break;
            scrollTabBar("right");
        }
        if (total < 0 || found.size() != total) throw new IllegalStateException("Notification Setting shows " + found.size() + " of " + total + " tabs: " + found);
        for (int step = 0; step < 12 && !tabOnScreen(found.get(1)); step++) scrollTabBar("left");
        List<String> names = new ArrayList<>();
        for (int i = 1; i <= total; i++) names.add(found.get(i));
        return names;
    }

    public void openTab(String name) {
        for (String direction : new String[]{"right", "left"}) {
            for (int step = 0; step < 12 && !tabOnScreen(name); step++) scrollTabBar(direction);
            if (tabOnScreen(name)) break;
        }
        Node tab = tabNode(name);
        if (tab == null) throw new NoSuchElementException("Notification Setting has no tab \"" + name + "\"");
        tapAtRealistic(tab.midX(), tab.midY());
        settledEvents();
    }

    public List<Event> events() {
        for (int step = 0; step < 15; step++) {
            List<Event> before = eventsOnScreen();
            scrollList("up");
            if (eventsOnScreen().equals(before)) break;
        }
        Map<String, Event> seen = new LinkedHashMap<>();
        for (Event e : settledEvents()) seen.putIfAbsent(e.title(), e);
        for (int step = 0; step < 30; step++) {
            int before = seen.size();
            scrollList("down");
            for (Event e : settledEvents()) seen.putIfAbsent(e.title(), e);
            if (seen.size() == before) break;
        }
        return new ArrayList<>(seen.values());
    }

    public boolean isOn(String title) {
        return revealEvent(title).on();
    }

    // ═══════════════════════════════════════════════════════════
    //  CHANGING
    // ═══════════════════════════════════════════════════════════

    public void setOn(String title, boolean on) {
        for (int tap = 1; tap <= 2; tap++) {
            Event e = revealEvent(title);
            if (e.on() == on) return;
            Node sw = nodeById(e.switchId());
            tapAtRealistic(sw.midX(), sw.midY());
            if (elementUtils.waitUntilTrue("\"" + title + "\" switched", 6, () -> revealEvent(title).on() == on)) return;
        }
        throw new IllegalStateException("The switch of \"" + title + "\" did not turn " + (on ? "on" : "off") + " after two taps");
    }

    // ═══════════════════════════════════════════════════════════
    //  LEAVING
    // ═══════════════════════════════════════════════════════════

    public boolean isSubmitShown() { return elementUtils.isPresent(SUBMIT_BTN); }

    public String submit() {
        WebElement submit = elementUtils.waitForFirst(SUBMIT_BTN, 5);
        if (submit == null) throw new NoSuchElementException("Notification Setting shows no Submit. On screen: " + visibleMessages());
        tapElementRealistic(submit);
        String[] banner = {null};
        elementUtils.waitUntilTrue("Notification Setting banner", 15, () -> {
            for (String label : messagesOnScreen()) {
                if (BANNER.matcher(label).matches()) {
                    banner[0] = label;
                    return true;
                }
            }
            return false;
        });
        if (banner[0] == null) throw new IllegalStateException("No banner within 15 s of the Notification Setting Submit. On screen: " + visibleMessages());
        return banner[0];
    }

    public void tapBack() {
        elementUtils.waitUntilTrue("Notification banners cleared", 10,
                () -> messagesOnScreen().stream().noneMatch(l -> BANNER.matcher(l).matches()));
        tapRequired(BACK_BTN, "the Notification Setting back arrow");
    }

    public boolean isExitAlertShown() { return elementUtils.waitForPresence(EXIT_YES, 4); }

    public void answerExitAlert(boolean exit) {
        WebElement button = elementUtils.waitForFirst(exit ? EXIT_YES : EXIT_CLOSE, 5);
        if (button == null) throw new NoSuchElementException("No Confirmation Alert to answer");
        tapElementRealistic(button);
        if (!elementUtils.waitForAbsence(EXIT_YES, 6)) throw new IllegalStateException("The Confirmation Alert stayed open");
    }

    public boolean isClosed() { return elementUtils.waitForAbsence(TITLE, 10); }

    public boolean isOpenNow() { return elementUtils.isPresent(BACK_BTN); }

    // ═══════════════════════════════════════════════════════════
    //  ROWS
    // ═══════════════════════════════════════════════════════════

    private List<Event> eventsOnScreen() {
        List<Node> nodes = ScreenSnapshot.read(driver);
        List<Node> rows = new ArrayList<>();
        for (Node row : nodes) {
            if (row.id().startsWith("faultsPage_faultItem_") && !row.desc().isEmpty()) rows.add(row);
        }
        rows.sort(java.util.Comparator.comparingInt(Node::top));
        List<Event> events = new ArrayList<>();
        for (Node row : rows) {
            for (Node sw : nodes) {
                if (sw.id().startsWith("customEvent_faultSwitch_") && sw.midY() >= row.top() && sw.midY() <= row.bottom()) {
                    events.add(new Event(row.desc().split("\n")[0].trim(), sw.id(), sw.checked()));
                    break;
                }
            }
        }
        return events;
    }

    private List<Event> settledEvents() {
        List<List<Event>> last = new ArrayList<>(List.of(eventsOnScreen()));
        elementUtils.waitUntilTrue("Notification events settled", 4, () -> {
            List<Event> now = eventsOnScreen();
            boolean same = now.equals(last.get(0));
            last.set(0, now);
            return same;
        });
        return last.get(0);
    }

    private Event revealEvent(String title) {
        for (String direction : new String[]{"down", "up"}) {
            for (int step = 0; step < 25; step++) {
                for (Event e : settledEvents()) {
                    if (!e.title().equals(title)) continue;
                    Node sw = nodeById(e.switchId());
                    int height = utilities.DeviceMetrics.screenSize(driver).getHeight();
                    if (sw != null && sw.midY() > height * 0.25 && sw.midY() < height * 0.88) return e;
                    scrollList(sw != null && sw.midY() >= height * 0.88 ? "down" : "up", 0.25);
                }
                if (!scrollList(direction)) break;
            }
        }
        throw new NoSuchElementException("Notification Setting shows no event \"" + title + "\" on the open tab");
    }

    private Node nodeById(String id) {
        for (Node n : ScreenSnapshot.read(driver)) {
            if (n.id().equals(id)) return n;
        }
        return null;
    }

    private boolean tabOnScreen(String name) { return tabNode(name) != null; }

    private Node tabNode(String name) {
        for (Node n : ScreenSnapshot.read(driver)) {
            Matcher m = TAB.matcher(n.desc());
            if (m.matches() && m.group(1).trim().equals(name)) return n;
        }
        return null;
    }

    private boolean scrollList(String direction) {
        return scrollList(direction, 0.6);
    }

    private boolean scrollList(String direction, double percent) {
        String before = ScreenSnapshot.fingerprint(driver);
        Dimension size = utilities.DeviceMetrics.screenSize(driver);
        driver.executeScript("mobile: scrollGesture", Map.of(
                "left", (int) (size.getWidth() * 0.06), "top", (int) (size.getHeight() * 0.35),
                "width", (int) (size.getWidth() * 0.55), "height", (int) (size.getHeight() * 0.45),
                "direction", direction, "percent", percent));
        return !ScreenSnapshot.fingerprint(driver).equals(before);
    }

    private Node tabBar() {
        for (Node n : ScreenSnapshot.read(driver)) {
            if (n.cls().endsWith("HorizontalScrollView")) return n;
        }
        return null;
    }

    private void scrollTabBar(String direction) {
        Node[] found = {tabBar()};
        if (found[0] == null) elementUtils.waitUntilTrue("the Notification tab bar", 5, () -> (found[0] = tabBar()) != null);
        Node bar = found[0];
        if (bar == null) throw new NoSuchElementException("Notification Setting shows no tab bar. On screen: " + visibleMessages());
        int inset = bar.box().getWidth() / 6;
        driver.executeScript("mobile: scrollGesture", Map.of(
                "left", bar.left() + inset, "top", bar.top() + 5, "width", bar.box().getWidth() - 2 * inset, "height", bar.box().getHeight() - 10,
                "direction", direction, "percent", 0.8));
    }
}
