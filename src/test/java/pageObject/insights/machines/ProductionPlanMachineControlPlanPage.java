package pageObject.insights.machines;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import utilities.Locators;
import utilities.ScreenSnapshot.Node;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Page Object — the machine's Control Plan (Machine > Information > Action Menus > Control Plan) as a production plan
 * sees it: the five checks' switches, each check's events and Mandate Entry switches in its Edit popup, and the
 * summary lines. Every switch changed is recorded with the value it had, so {@link #restore} puts the machine back.
 */
public class ProductionPlanMachineControlPlanPage extends ProductionPlanControlPlanPage {

    private static final By SAVE = Locators.id("controlPlan_updateBtn");
    private static final By EVENTS_DONE = Locators.idMatching("controlPlan_eventsDoneBtn|controlPlan_approvalDoneBtn");
    private static final By MACHINE_FAB = Locators.id("machine2Page_addFabBtn");

    public ProductionPlanMachineControlPlanPage(AndroidDriver driver) { super(driver); }

    /** One lookup for the whole framework: the checks read off the screen first, then the ones known by name. */
    private static String keyOf(String check) {
        return ProductionPlanControlPlanPage.key(check);
    }

    /**
     * Every check the machine's Control Plan lists, in screen order - read off the open Control Plan on first use in the
     * run, so a check the app adds is switched and restored like the others (user, 2026-11-18).
     */
    public List<String> checks() {
        if (discoveredChecks().isEmpty()) machineControlPlanAll();
        return discoveredChecks();
    }

    // ═══════════════════════════════════════════════════════
    //  SWITCHES
    // ═══════════════════════════════════════════════════════

    private Node fullyShown(String id) {
        By by = Locators.id(id);
        if (!reveal(by, 10)) throw new NoSuchElementException("No " + id + " on the machine Control Plan. On screen: " + visibleMessages());
        int bottom = screenSize().getHeight() - 200;
        Node n = byId(snapshot(), id);
        for (int i = 0; i < 3 && n != null && (n.bottom() > bottom || n.top() < 260); i++) {
            if (n.bottom() > bottom) pointerDrag(100, (int) (screenSize().getHeight() * 0.65), (int) (screenSize().getHeight() * 0.45));
            else pointerDrag(100, (int) (screenSize().getHeight() * 0.45), (int) (screenSize().getHeight() * 0.60));
            n = byId(snapshot(), id);
        }
        if (n == null) throw new NoSuchElementException("No " + id + " on the machine Control Plan");
        return n;
    }

    private boolean isOn(String id) { return blueShare(fullyShown(id).box()) > 0.25; }

    private void set(String id, boolean on, Map<String, Boolean> record) {
        Node toggle = fullyShown(id);
        boolean now = blueShare(toggle.box()) > 0.25;
        if (now == on) return;
        record.putIfAbsent(id, now);
        for (int tap = 0; tap < 2; tap++) {
            tapNode(toggle);
            Node tapped = toggle;
            if (elementUtils.waitUntilTrue(id + " switched", 4, () -> (blueShare(tapped.box()) > 0.25) == on)) return;
            toggle = fullyShown(id);
            if ((blueShare(toggle.box()) > 0.25) == on) return;
        }
        throw new IllegalStateException(id + " did not switch " + (on ? "on" : "off") + ". On screen: " + visibleMessages());
    }

    public boolean machineSwitchOn(String check) { return isOn("controlPlan_masterToggle_" + keyOf(check)); }

    public void setMachineSwitch(String check, boolean on, Map<String, Boolean> record) {
        set("controlPlan_masterToggle_" + keyOf(check), on, record);
    }

    /**
     * An approval's "Evidence Required" switch in its Edit popup (controlPlan_evidenceToggle_<KEY>, probe 2026-11-18): on,
     * the approver must send evidence from the customer app after approving on the HMI. Read by colour like the others.
     * The popup must be open (openEvents).
     */
    public boolean evidenceOn(String approval) {
        revealInPopup("controlPlan_evidenceToggle_" + keyOf(approval));
        return isOn("controlPlan_evidenceToggle_" + keyOf(approval));
    }

    public void setEvidence(String approval, boolean on, Map<String, Boolean> record) {
        revealInPopup("controlPlan_evidenceToggle_" + keyOf(approval));
        set("controlPlan_evidenceToggle_" + keyOf(approval), on, record);
    }

    /**
     * A switch further down an Edit popup comes into the tree only once the popup is scrolled to it (run 2026-11-18: In-
     * Process Quality Check's evidence switch sits under its two events and its Default Reminder): drags inside the
     * popup until it is there, at most until the popup stops moving.
     */
    private void revealInPopup(String id) {
        By by = Locators.id(id);
        String before = "";
        for (int drag = 0; drag < 8 && !elementUtils.isPresent(by); drag++) {
            String now = position(snapshot());
            if (now.equals(before)) break;
            before = now;
            popupDrag(true);
            lookAfterDrag(now);
        }
        if (!elementUtils.isPresent(by)) throw new NoSuchElementException("No " + id + " in the Edit popup, also after scrolling it to its end. On screen: " + visibleMessages());
    }

    public String machineSummary(String check) {
        String id = "controlPlan_summary_" + keyOf(check);
        Node n = fullyShown(id);
        return n.desc().trim();
    }

    // ═══════════════════════════════════════════════════════
    //  EVENTS POPUP
    // ═══════════════════════════════════════════════════════

    public void openEvents(String check) {
        String key = keyOf(check);
        tapNode(fullyShown("controlPlan_box_" + key));
        if (!elementUtils.waitForPresence(Locators.id("controlPlan_popupToggle_" + key), 10)) {
            tapNode(fullyShown("controlPlan_box_" + key));
            if (!elementUtils.waitForPresence(Locators.id("controlPlan_popupToggle_" + key), 10)) {
                // the box's middle took no tap twice (2026-11-20 journey, Scrap Entry at the foot of the list): its summary
                // line with the ">" opens the same popup
                tapNode(fullyShown("controlPlan_summary_" + key));
                if (!elementUtils.waitForPresence(Locators.id("controlPlan_popupToggle_" + key), 10)) {
                    throw new IllegalStateException("The Edit " + check + " popup did not open. On screen: " + visibleMessages());
                }
            }
        }
    }

    private Map<String, Boolean> shownStates(String key, int[] window) {
        List<Node> nodes = snapshot();
        java.awt.image.BufferedImage shot = screen();
        Map<String, Boolean> states = new LinkedHashMap<>();
        for (Node n : nodes) {
            if (!n.id().matches("controlPlan_(enable|mandate)Toggle_" + key + "_.*")) continue;
            if (n.top() < window[0] || n.bottom() > window[1]) continue;
            states.put(n.id(), blueShare(shot, n.box()) > 0.25);
        }
        return states;
    }

    private static boolean eventsEnded(List<Node> nodes, int windowBottom) {
        for (Node n : nodes) if (n.desc().startsWith("Default Reminder") && n.top() < windowBottom) return true;
        return false;
    }

    private void popupToTop() {
        List<Node> nodes = snapshot();
        for (Node n : nodes) if (n.id().startsWith("controlPlan_popupToggle_")) return;
        String before = position(nodes);
        for (int i = 0; i < 5; i++) {
            popupDrag(false);
            String now = position(lookAfterDrag(before));
            if (now.equals(before)) return;
            before = now;
        }
    }

    private int[] popupWindow() {
        int top = 400, bottom = screenSize().getHeight() - 220;
        for (Node n : snapshot()) {
            if (n.id().isEmpty() && n.desc().startsWith("Edit ")) top = n.bottom();
            if (n.id().matches("controlPlan_eventsDoneBtn|controlPlan_approvalDoneBtn")) bottom = n.top();
        }
        return new int[] {top, bottom};
    }

    private void popupDrag(boolean down) {
        popupDrag(down, 0.30);
    }

    private void popupDrag(boolean down, double share) {
        int h = screenSize().getHeight();
        if (down) pointerDrag(100, (int) (h * 0.75), (int) (h * (0.75 - share)));
        else pointerDrag(100, (int) (h * (0.75 - share)), (int) (h * 0.75));
    }

    public void setAllEvents(String check, boolean enabled, Boolean mandatory, Map<String, Boolean> record) {
        String enable = "controlPlan_enableToggle_" + keyOf(check) + "_";
        if (!enabled) eventStates(check).forEach(record::putIfAbsent);
        Map<String, Boolean> seen = applyEvents(check, id -> id.startsWith(enable) ? Boolean.valueOf(enabled) : mandatory, new LinkedHashMap<>());
        if (seen.keySet().stream().noneMatch(id -> id.startsWith(enable))) throw new IllegalStateException("The Edit " + check + " popup shows no events");
        seen.forEach(record::putIfAbsent);
    }

    /**
     * Every event switch of the check's Edit popup. When an enabled event's Mandate Entry switch was not read (a drag
     * carried its row past the popup's window between two looks: 2026-11-19, Scrap Entry's Manual Button), the popup is
     * read again with drags half as long.
     */
    public Map<String, Boolean> eventStates(String check) {
        Map<String, Boolean> states = readEventStates(check, 0.30);
        if (!unreadMandates(states, keyOf(check)).isEmpty()) {
            readEventStates(check, 0.15).forEach(states::putIfAbsent);
        }
        return states;
    }

    /** The enabled events whose Mandate Entry switch is not in the states read. */
    private static List<String> unreadMandates(Map<String, Boolean> states, String key) {
        String enable = "controlPlan_enableToggle_" + key + "_", mandate = "controlPlan_mandateToggle_" + key + "_";
        return states.entrySet().stream().filter(e -> e.getKey().startsWith(enable) && Boolean.TRUE.equals(e.getValue()))
                .map(e -> e.getKey().substring(enable.length())).filter(event -> !states.containsKey(mandate + event)).toList();
    }

    private Map<String, Boolean> readEventStates(String check, double dragShare) {
        String key = keyOf(check);
        Map<String, Boolean> states = new LinkedHashMap<>();
        popupToTop();
        int[] window = popupWindow();
        String before = "";
        for (int page = 0; page < 24; page++) {
            shownStates(key, window).forEach(states::putIfAbsent);
            List<Node> shownNodes = snapshot();
            String now = position(shownNodes);
            if (now.equals(before) || eventsEnded(shownNodes, window[1])) break;
            before = now;
            popupDrag(true, dragShare);
        }
        return states;
    }

    public boolean restoreEvents(String check, Map<String, Boolean> wanted) {
        Map<String, Boolean> tapped = new LinkedHashMap<>();
        Map<String, Boolean> seen = applyEvents(check, wanted::get, tapped);
        Map<String, Boolean> missing = new LinkedHashMap<>(wanted);
        missing.keySet().removeAll(seen.keySet());
        missing.entrySet().removeIf(e -> !e.getValue() && e.getKey().contains("_mandateToggle_"));
        if (!missing.isEmpty()) throw new IllegalStateException("Could not set " + check + " " + missing);
        return !tapped.isEmpty();
    }

    /**
     * Sets the check's event switches as wanted, then reads them all back: a drag can carry a row past the popup's window
     * before it is set (2026-11-19 full run: "every Scrap event on and mandatory" saved 7 of 9 mandatory), so any switch
     * not as wanted is set in a second pass with drags half as long.
     */
    private Map<String, Boolean> applyEvents(String check, java.util.function.Function<String, Boolean> want, Map<String, Boolean> tappedAll) {
        Map<String, Boolean> seen = applyEvents(check, want, tappedAll, 0.30);
        Map<String, Boolean> now = eventStates(check);
        boolean off = now.entrySet().stream().anyMatch(e -> { Boolean w = want.apply(e.getKey()); return w != null && !w.equals(e.getValue()); });
        if (off) {
            System.out.println("[App] " + check + ": a switch was not set on the first pass, setting them again with shorter drags: " + now);
            applyEvents(check, want, tappedAll, 0.15);
            now = eventStates(check);
        }
        Map<String, Boolean> result = new LinkedHashMap<>(seen);
        result.putAll(now);
        return result;
    }

    private Map<String, Boolean> applyEvents(String check, java.util.function.Function<String, Boolean> want, Map<String, Boolean> tappedAll, double dragShare) {
        String key = keyOf(check);
        Map<String, Boolean> seen = new LinkedHashMap<>();
        popupToTop();
        int[] window = popupWindow();
        String before = "";
        for (int page = 0; page < 12; page++) {
            Map<String, Integer> tries = new LinkedHashMap<>();
            for (int round = 0; round < 40; round++) {
                String next = null;
                Boolean nextWant = null;
                for (Map.Entry<String, Boolean> s : shownStates(key, window).entrySet()) {
                    Boolean wanted = want.apply(s.getKey());
                    seen.putIfAbsent(s.getKey(), s.getValue());
                    if (next == null && wanted != null && wanted != s.getValue()) { next = s.getKey(); nextWant = wanted; }
                }
                if (next == null) break;
                if (tries.merge(next, 1, Integer::sum) > 3) throw new IllegalStateException("The Edit " + check + " popup did not take " + next + " = " + nextWant);
                tappedAll.put(next, nextWant);
                tapNode(byId(snapshot(), next));
                String id = next;
                boolean target = nextWant;
                elementUtils.waitUntilTrue(id + " set", 5, () -> Boolean.valueOf(target).equals(shownStates(key, window).get(id)));
            }
            List<Node> shownNodes = snapshot();
            String now = position(shownNodes);
            if (now.equals(before) || eventsEnded(shownNodes, window[1])) break;
            before = now;
            popupDrag(true, dragShare);
        }
        return seen;
    }

    public void closeEvents() {
        tapRequired(EVENTS_DONE, "Done on the Edit popup");
        if (!elementUtils.waitUntilTrue("Edit popup closed", 8, () -> !elementUtils.isPresent(EVENTS_DONE))) {
            throw new IllegalStateException("The Edit popup did not close");
        }
    }

    // ═══════════════════════════════════════════════════════
    //  SAVE AND RESTORE
    // ═══════════════════════════════════════════════════════

    public void save() {
        if (!reveal(SAVE, 6)) {
            // Done shows only while something differs from the saved plan: the switches tapped ended where they started
            // (2026-11-19 full run, the first scenario on a plan the previous run had left in its very state). Not a
            // silent pass - the scenario reopens the plan next and checks every setting.
            System.out.println("[App] the machine Control Plan shows no Done: nothing differs from the saved plan; the read-back checks it");
            leaveMachineControlPlan();
            return;
        }
        tapElementRealistic(revealed(SAVE, "the machine Control Plan's Done"));
        java.util.Set<String> messages = messagesUntil(15, () -> elementUtils.isPresent(MACHINE_FAB));
        if (!elementUtils.isPresent(MACHINE_FAB)) throw new IllegalStateException("The machine Control Plan was not saved. Messages: " + messages);
    }

    public void restore(Map<String, Boolean> record) {
        if (record.isEmpty()) return;
        returnToMachineView();
        openMachineControlPlan();
        Map<String, Boolean> ignored = new LinkedHashMap<>(), tapped = new LinkedHashMap<>();
        boolean changed = false;
        List<String> checks = checks();
        for (String check : checks) {
            String key = keyOf(check);
            Map<String, Boolean> events = new LinkedHashMap<>();
            record.forEach((id, value) -> { if (id.matches("controlPlan_(enable|mandate)Toggle_" + key + "_.*")) events.put(id, value); });
            if (events.isEmpty()) continue;
            setMachineSwitch(check, true, ignored);
            openEvents(check);
            changed |= restoreEvents(check, events);
            closeEvents();
        }
        record.forEach((id, value) -> { if (id.startsWith("controlPlan_masterToggle_")) set(id, value, tapped); });
        for (String check : checks) {
            String id = "controlPlan_masterToggle_" + keyOf(check);
            if (!record.containsKey(id) && ignored.containsKey(id)) set(id, ignored.get(id), tapped);
        }
        changed |= !ignored.isEmpty() || !tapped.isEmpty();
        if (changed) save();
        else leaveMachineControlPlan();
        record.clear();
    }
}
