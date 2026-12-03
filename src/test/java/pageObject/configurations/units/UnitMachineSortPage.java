package pageObject.configurations.units;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import pageObject.BasePage;
import utilities.Locators;
import utilities.ScreenSnapshot;
import utilities.ScreenSnapshot.Node;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.regex.Pattern;

/** A unit's Machine Sort: the display order of its machines, changed by dragging a row. */
public class UnitMachineSortPage extends BasePage {

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS
    // ═══════════════════════════════════════════════════════════

    private static final By BACK_BTN   = Locators.id("machineSubscription_backBtn");
    private static final By SUBMIT_BTN = Locators.id("machineSubscription_submitBtn");
    private static final By HEADER     = Locators.descriptionContaining("Drag and drop machines to reorder their display priority.");
    private static final By EXIT_YES   = Locators.id("backPop_confirmExitBtn");
    private static final By EXIT_CLOSE = Locators.id("backPop_closeBtn");
    private static final Pattern CODE  = Pattern.compile("^# ?(MCA[0-9]+)");
    private String firstCode;
    private static final Pattern BANNER = Pattern.compile("(?s)^(Success|Invalid|Alert|Error|Failed|Warning)\\b.*");

    public UnitMachineSortPage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════════
    //  READING
    // ═══════════════════════════════════════════════════════════

    public boolean isDisplayed() {
        firstCode = null;
        return elementUtils.waitForPresence(HEADER, 15);
    }

    public int headerCount() {
        WebElement header = elementUtils.waitForFirst(HEADER, 10);
        if (header == null) return -1;
        String[] lines = String.valueOf(header.getAttribute("content-desc")).split("\n");
        try {
            return lines.length > 1 ? Integer.parseInt(lines[1].trim()) : -1;
        } catch (NumberFormatException unreadable) {
            return -1;
        }
    }

    public List<String> order() {
        if (!elementUtils.waitForPresence(Locators.idMatching("machineSubscription_machineItem_[0-9]+"), 15)) {
            throw new IllegalStateException("Machine Sort lists no machine after 15 s. On screen: " + visibleMessages());
        }
        if (firstCode == null) firstCode = codesOnScreen().get(0);
        scrollToTop();
        LinkedHashSet<String> seen = new LinkedHashSet<>();
        for (int step = 0; step < 30; step++) {
            int before = seen.size();
            seen.addAll(codesOnScreen());
            if (step > 0 && seen.size() == before) break;
            edgeScroll(true);
        }
        scrollToTop();
        return new ArrayList<>(seen);
    }

    private List<String> codesOnScreen() {
        List<Node> rows = new ArrayList<>();
        for (Node n : ScreenSnapshot.read(driver)) {
            if (CODE.matcher(n.desc()).find()) rows.add(n);
        }
        rows.sort(Comparator.comparingInt(Node::top));
        List<String> codes = new ArrayList<>();
        for (Node n : rows) {
            java.util.regex.Matcher m = CODE.matcher(n.desc());
            if (m.find()) codes.add(m.group(1));
        }
        return codes;
    }

    // ═══════════════════════════════════════════════════════════
    //  REORDERING
    // ═══════════════════════════════════════════════════════════

    public void moveSecondAboveFirst() {
        scrollToTop();
        List<Node> rows = rowsOnScreen();
        if (rows.size() < 2) throw new IllegalStateException("Machine Sort shows " + rows.size() + " machine(s), so none can be moved above another");
        Node first = rows.get(0), second = rows.get(1);
        String secondCode = codesOnScreen().get(1);
        PointerInput touch = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence drag = new Sequence(touch, 0);
        drag.addAction(touch.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), second.midX(), second.midY()));
        drag.addAction(touch.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        drag.addAction(new Pause(touch, Duration.ofMillis(900)));
        drag.addAction(touch.createPointerMove(Duration.ofMillis(900), PointerInput.Origin.viewport(), second.midX(), first.top() + 10));
        drag.addAction(new Pause(touch, Duration.ofMillis(400)));
        drag.addAction(touch.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(drag));
        firstCode = secondCode;
    }

    private List<Node> rowsOnScreen() {
        List<Node> rows = new ArrayList<>();
        for (Node n : ScreenSnapshot.read(driver)) {
            if (n.id().startsWith("machineSubscription_machineItem_")) rows.add(n);
        }
        rows.sort(Comparator.comparingInt(Node::top));
        return rows;
    }

    private void scrollToTop() {
        if (firstCode == null) throw new IllegalStateException("Machine Sort was not read since it opened, so its first machine is not known");
        for (int step = 0; step < 12; step++) {
            Node header = null, first = null;
            for (Node n : ScreenSnapshot.read(driver)) {
                if (n.desc().contains("Drag and drop machines to reorder their display priority.")) header = n;
                java.util.regex.Matcher m = CODE.matcher(n.desc());
                if (m.find() && m.group(1).equals(firstCode)) first = n;
            }
            if (header == null) throw new IllegalStateException("Machine Sort shows no header. On screen: " + visibleMessages());
            if (first != null && first.top() >= header.bottom() - 2) return;
            int height = utilities.DeviceMetrics.screenSize(driver).getHeight();
            int distance = first != null ? header.bottom() - first.top() : (int) (height * 0.40);
            edgeDrag(height / 2, Math.min(height - 120, height / 2 + distance));
        }
        throw new IllegalStateException("Machine Sort did not come back to its top. On screen: " + visibleMessages());
    }

    private void edgeScroll(boolean down) {
        Dimension size = utilities.DeviceMetrics.screenSize(driver);
        edgeDrag((int) (size.getHeight() * 0.80), (int) (size.getHeight() * 0.40));
    }

    private void edgeDrag(int from, int to) {
        Dimension size = utilities.DeviceMetrics.screenSize(driver);
        int x = size.getWidth() - 3;
        PointerInput touch = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence drag = new Sequence(touch, 0);
        drag.addAction(touch.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, from));
        drag.addAction(touch.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        drag.addAction(touch.createPointerMove(Duration.ofMillis(350), PointerInput.Origin.viewport(), x, to));
        drag.addAction(new Pause(touch, Duration.ofMillis(120)));
        drag.addAction(touch.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(drag));
        settle();
    }

    private void settle() {
        List<List<String>> last = new ArrayList<>(List.of(codesOnScreen()));
        elementUtils.waitUntilTrue("Machine Sort settled", 3, () -> {
            List<String> now = codesOnScreen();
            boolean same = now.equals(last.get(0));
            last.set(0, now);
            return same;
        });
    }

    // ═══════════════════════════════════════════════════════════
    //  SUBMIT AND LEAVE
    // ═══════════════════════════════════════════════════════════

    public boolean isSubmitShown() {
        return elementUtils.isPresent(SUBMIT_BTN);
    }

    public String submit() {
        WebElement submit = elementUtils.waitForFirst(SUBMIT_BTN, 5);
        if (submit == null) throw new NoSuchElementException("Machine Sort has no Submit button. On screen: " + visibleMessages());
        tapElementRealistic(submit);
        String[] banner = {null};
        elementUtils.waitUntilTrue("Machine Sort banner", 15, () -> {
            for (String label : messagesOnScreen()) {
                if (BANNER.matcher(label).matches()) {
                    banner[0] = label;
                    return true;
                }
            }
            return false;
        });
        if (banner[0] == null) throw new IllegalStateException("No banner within 15 s of the Machine Sort Submit. On screen: " + visibleMessages());
        return banner[0];
    }

    public void tapBack() {
        elementUtils.waitUntilTrue("Machine Sort banners cleared", 10,
                () -> messagesOnScreen().stream().noneMatch(l -> BANNER.matcher(l).matches()));
        WebElement back = elementUtils.waitForFirst(BACK_BTN, 10);
        if (back == null) throw new NoSuchElementException("Machine Sort has no back arrow. On screen: " + visibleMessages());
        tapElementRealistic(back);
    }

    public boolean isExitAlertShown() {
        return elementUtils.waitForPresence(EXIT_YES, 4);
    }

    public void answerExitAlert(boolean exit) {
        WebElement button = elementUtils.waitForFirst(exit ? EXIT_YES : EXIT_CLOSE, 5);
        if (button == null) throw new NoSuchElementException("No Confirmation Alert to answer");
        tapElementRealistic(button);
        if (!elementUtils.waitForAbsence(EXIT_YES, 6)) throw new IllegalStateException("The Confirmation Alert stayed open");
    }

    public boolean isClosed() {
        return elementUtils.waitForAbsence(HEADER, 10);
    }

    public boolean isDisplayedNow() {
        return elementUtils.isPresent(AppiumBy.accessibilityId("Machine Sort")) || elementUtils.isPresent(HEADER);
    }
}
