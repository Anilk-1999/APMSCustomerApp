package pageObject.insights.machines;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Rectangle;
import utilities.Locators;
import utilities.ScreenSnapshot.Node;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * A production plan product's Control Plan (Reminder) screen - on the Add form, on a plan's View and under the
 * machine's Product & PPP - with its checks, reminders, limits, evidence, the reasons and scraps popups and sheets,
 * and the Select Duration popup.
 */
public class ProductionPlanControlPlanPage extends ProductionPlanBasePage {

    // ═══════════════════════════════════════════════════════
    //  LOCATORS
    // ═══════════════════════════════════════════════════════

    private static final By DONE = Locators.id("jsCp_doneBtn");
    private static final By BACK = Locators.idMatching("jsCp_backBtn|common_backButton");
    private static final By FORM_SUBMIT = Locators.id("addNewPlan_submitBtn");
    private static final By EXIT_CONFIRM = Locators.idMatching("jobAlert_confirmExitBtn|backPop_confirmExitBtn");
    private static final By REASONS_SHEET_SEARCH = Locators.idMatching("productRejectionSheet_searchField|scrapSubsSheet_searchInput");
    private static final By REASONS_SHEET_SUBMIT = Locators.idMatching("productRejectionSheet_submitBtn|scrapSubsSheet_submitBtn");
    private static final By REASONS_SHEET_TICK = Locators.idMatching("productRejectionSheet_reasonCheckbox_.*|scrapSubsSheet_itemCheckbox_.*");
    private static final By DURATION_TITLE = Locators.descriptionStartingWith("Select Duration");
    private static final By DURATION_SAVE = AppiumBy.accessibilityId("Save");
    private static final By DURATION_DRUMS = AppiumBy.className("android.widget.SeekBar");
    private static final String POPUP_TITLES = "Rejection Subscription|Scrap Subscription";
    private static final int DRUM_STEP_PX = 70;

    private static final Map<String, String> FIELD_SUFFIX = Map.of(
            "Remind At (Pcs)", "_notify",
            "Limit (Pcs)", "_target");

    private static final Map<String, String> SWITCH_SUFFIX = Map.of(
            "Stop Machine at Limit", "_mandatory",
            "Evidence Required", "_evidence",
            "Image", "_evidence_IMAGE");

    public ProductionPlanControlPlanPage(AndroidDriver driver) { super(driver); }

    // ═══════════════════════════════════════════════════════
    //  OPENING
    // ═══════════════════════════════════════════════════════

    // After a drag the row is taken only once two looks put it in the same place: a tap on a form still springing back
    // is dropped by the app.
    private Node rowOf(String product) {
        int dragsBefore = drags();
        By block = Locators.descriptionStartingWith(product + "\n");
        By loaded = Locators.idMatching("addNewPlan_machineDropdown|jsCp_row_.*");
        if (!elementUtils.waitUntilTrue("plan content loaded", 15, () -> elementUtils.isPresent(block) || elementUtils.isPresent(loaded))) {
            throw new IllegalStateException("The plan's content did not load. On screen: " + visibleMessages());
        }
        if (!reveal(block, 12)) throw new NoSuchElementException("No product \"" + product + "\" on screen. On screen: " + visibleMessages());
        Node seen = null;
        for (int i = 0; i < 7; i++) {
            Node row = fullyShownRow(snapshot(), product);
            if (row != null && (drags() == dragsBefore || (seen != null && seen.top() == row.top()))) return row;
            if (row == null) gutterDrag(0.65, 0.45);
            seen = row;
        }
        throw new NoSuchElementException("No Control Plan (Reminder) row fully shown inside \"" + product + "\". On screen: " + visibleMessages());
    }

    private Node fullyShownRow(List<Node> nodes, String product) {
        Node submit = byId(nodes, "addNewPlan_submitBtn");
        int lowest = submit != null ? submit.top() - 2 : screenSize().getHeight() - 120;
        Node productNode = null;
        for (Node n : nodes) if (n.desc().startsWith(product + "\n") && n.desc().contains("Raw Materials")) productNode = n;
        if (productNode == null) return null;
        for (Node n : byIdPattern(nodes, "jsCp_row_.*")) {
            if (n.top() < productNode.top() || n.bottom() > productNode.bottom() + 4) continue;
            if (n.bottom() - n.top() >= 70 && n.bottom() <= lowest) return n;
        }
        return null;
    }

    public String rowText(String product) { return rowOf(product).desc().trim(); }

    public void open(String product) {
        prefixes.clear();
        closeKeyboardIfShown();
        By opened = Locators.idMatching("jsCp_section_.*|jsCp_machine");
        tapNode(rowOf(product));
        if (elementUtils.waitForPresence(opened, 8)) return;
        tapNode(rowOf(product));
        if (!elementUtils.waitForPresence(opened, 15)) {
            throw new IllegalStateException("The Control Plan of \"" + product + "\" did not open. On screen: " + visibleMessages());
        }
    }

    /** The screen title: the label beside the back arrow, on its row. A fixed y band (150-220) fitted the emulator
     *  only; on the Samsung A21s that band holds the breadcrumb (sanity run, 26 Nov). */
    public String title() {
        List<Node> nodes = snapshot();
        Node back = null;
        for (Node n : nodes) if ("jsCp_backBtn".equals(n.id())) back = n;
        if (back == null) return "";
        for (Node n : nodes) {
            if (n.id().isEmpty() && !n.desc().isBlank() && n.left() >= back.right()
                    && n.midY() >= back.top() && n.midY() <= back.bottom()) return n.desc().trim();
        }
        return "";
    }

    public String[] header() {
        Node header = headerNode(snapshot());
        if (header == null) {
            scrollToTop();
            header = headerNode(snapshot());
        }
        return header == null ? new String[0] : header.desc().split("\n");
    }

    private static Node headerNode(List<Node> nodes) {
        for (Node n : nodes) if (n.desc().startsWith("Control Plan (Reminder)\n")) return n;
        return null;
    }

    public String machine() {
        Node n = byId(snapshot(), "jsCp_machine");
        if (n == null) return "";
        String[] lines = n.desc().split("\n");
        return lines.length > 1 ? lines[1].trim() : "";
    }

    public String[] section(String section) {
        String id = "jsCp_section_" + section.toLowerCase();
        reveal(Locators.id(id), 8);
        Node n = byId(snapshot(), id);
        if (n == null) throw new NoSuchElementException("No \"" + section + "\" section on the Control Plan");
        return n.desc().split("\n");
    }

    public boolean isDoneVisible() { return elementUtils.waitForPresence(DONE, 5); }

    public void clickDone() {
        tapRequired(DONE, "the Control Plan's Done");
        if (!elementUtils.waitForPresence(FORM_SUBMIT, 10)) {
            throw new IllegalStateException("Done did not return to the form. On screen: " + visibleMessages());
        }
    }

    public void clickDoneExpectingToStay() {
        tapRequired(DONE, "the Control Plan's Done");
        elementUtils.waitUntilTrue("validation shown", 5, () -> {
            for (Node n : snapshot()) {
                String t = (n.desc() + " " + n.hint()).toLowerCase();
                if (t.contains("set the") || t.contains("greater") || t.contains("required") || t.contains("must")) return true;
            }
            return elementUtils.isPresent(FORM_SUBMIT);
        });
    }

    public void clickBack() {
        closeKeyboardIfShown();
        tapRequired(BACK, "the Control Plan's back arrow");
        if (!elementUtils.waitForPresence(FORM_SUBMIT, 8) && elementUtils.isPresent(BACK) && !elementUtils.isPresent(EXIT_CONFIRM)) {
            tapRequired(BACK, "the Control Plan's back arrow");
        }
    }

    public boolean isPopupSubmitPainted() {
        popupNode();
        return findPaintedActionBar() != null;
    }

    public void confirmLeaveIfAsked() {
        if (elementUtils.waitForPresence(EXIT_CONFIRM, 4)) tapRequired(EXIT_CONFIRM, "\"Yes, Exit\"");
        if (!elementUtils.waitForPresence(FORM_SUBMIT, 10)) throw new IllegalStateException("Leaving the Control Plan did not return to the form");
    }

    // ═══════════════════════════════════════════════════════
    //  CHECKS
    // ═══════════════════════════════════════════════════════

    private Node expander(String check) {
        By by = Locators.descriptionStartingWith(check + "\n");
        if (!reveal(by, 10)) throw new NoSuchElementException("No check \"" + check + "\" on the Control Plan. On screen: " + visibleMessages());
        for (Node n : snapshot()) if (n.id().endsWith("_expandBtn") && n.desc().startsWith(check + "\n")) return n;
        throw new NoSuchElementException("No check \"" + check + "\" on the Control Plan");
    }

    public boolean listsCheck(String check) {
        List<Node> nodes = snapshot();
        Node header = headerNode(nodes);
        if (header == null) {
            scrollToTop();
            nodes = snapshot();
            header = headerNode(nodes);
        }
        boolean listed = false;
        int shown = 0;
        for (Node n : nodes) {
            if (!n.id().endsWith("_expandBtn")) continue;
            shown++;
            if (n.desc().startsWith(check + "\n")) listed = true;
        }
        String[] lines = header == null ? new String[0] : header.desc().split("\n");
        if (listed || (lines.length > 1 && lines[1].trim().matches("\\d+") && shown >= Integer.parseInt(lines[1].trim()))) return listed;
        return reveal(Locators.descriptionStartingWith(check + "\n"), 6);
    }

    /**
     * The ids of each check of the open Control Plan (jsCp_check_<uuid>), remembered once its header was seen. Finding
     * them meant revealing the check's header, so every field, chip and switch of a check first scrolled back up to its
     * header and down again (2026-11-17). Cleared whenever a Control Plan screen is opened.
     */
    private final Map<String, String> prefixes = new java.util.HashMap<>();

    private String prefix(String check) {
        String known = prefixes.get(check);
        if (known != null) return known;
        String p = expander(check).id().replace("_expandBtn", "");
        prefixes.put(check, p);
        return p;
    }

    /** The plan Control Plan's own error under a check with neither reminder chip selected. */
    public static final String NO_REMINDER = "Select Pieces or Running Time";

    /**
     * The check's header brought on screen going down only, its ids remembered - for a pass over the checks top to
     * bottom (the HMI journey's job sheet). False when the screen ends without it.
     */
    public boolean revealCheckBelow(String check) {
        // half a screen a drag while the header is not there yet: the checks above may be open and long
        if (!revealBelowUntil(Locators.descriptionStartingWith(check + "\n"), null, 12, 0.80, 0.30)) return false;
        // found as soon as its edge showed at the bottom, its switch maybe not yet in the tree (2026-11-17, "No switch on
        // Rejection Entry"): nudged on until its switch is on screen above Done (pinned to the bottom). The last check
        // cannot rise far - the screen ends - so the header's height on the screen is not asked for
        int h = screenSize().getHeight();
        for (int nudge = 0; nudge < 4; nudge++) {
            List<Node> nodes = snapshot();
            Node done = byId(nodes, "jsCp_doneBtn");
            int lowest = done != null ? done.top() : h - 120;
            for (Node n : nodes) {
                if (!n.id().endsWith("_expandBtn") || !n.desc().startsWith(check + "\n")) continue;
                String p = n.id().replace("_expandBtn", "");
                Node sw = byId(nodes, p + "_enabled");
                if (sw != null && sw.bottom() <= lowest) {
                    prefixes.put(check, p);
                    return true;
                }
            }
            String before = position(nodes);
            gutterDrag(0.65, 0.45);
            if (position(lookAfterDrag(before)).equals(before)) break;
        }
        // the list cannot rise further (the last check, under an open one above it): a switch whose upper part shows
        // above Done is taken - its visible part is tapped (2026-11-19 full run: Scrap Entry's switch half under Done)
        List<Node> nodes = snapshot();
        Node done = byId(nodes, "jsCp_doneBtn");
        int lowest = done != null ? done.top() : h - 120;
        for (Node n : nodes) {
            if (!n.id().endsWith("_expandBtn") || !n.desc().startsWith(check + "\n")) continue;
            String p = n.id().replace("_expandBtn", "");
            Node sw = byId(nodes, p + "_enabled");
            // its middle - where a tap lands - must be clear of Done
            if (sw != null && sw.midY() < lowest - 6) {
                prefixes.put(check, p);
                System.out.println("[App] " + check + "'s switch is partly under Done at the end of the list; its visible part is used");
                return true;
            }
        }
        throw new NoSuchElementException("\"" + check + "\"'s header and switch did not come on screen above Done. On screen: " + visibleMessages());
    }

    /** Whether the (expanded) check shows "Select Pieces or Running Time" by its reminder chips: going down to them only. */
    public boolean hasNoReminder(String check) {
        String chipId = prefix(check) + "_reminderChip_1";
        if (!revealBelow(Locators.id(chipId), 4)) throw new NoSuchElementException("No reminder chips under \"" + check + "\". On screen: " + visibleMessages());
        List<Node> nodes = snapshot();
        Node chip = byId(nodes, chipId);
        for (Node n : nodes) {
            if ((n.desc().contains(NO_REMINDER) || n.text().contains(NO_REMINDER)) && chip != null
                    && n.top() <= chip.bottom() + 150 && n.bottom() >= chip.top() - 150) return true;
        }
        return false;
    }

    public String checkSubtitle(String check) {
        String[] lines = expander(check).desc().split("\n");
        return lines.length > 1 ? lines[1].trim() : "";
    }

    public boolean isCheckOn(String check) {
        Node sw = byId(snapshot(), prefix(check) + "_enabled");
        if (sw == null) throw new NoSuchElementException("No switch on \"" + check + "\"");
        return blueShare(sw.box()) > 0.25;
    }

    public void switchCheck(String check, boolean on) {
        if (isCheckOn(check) == on) throw new IllegalStateException("\"" + check + "\" is already " + (on ? "on" : "off"));
        Node sw = byId(snapshot(), prefix(check) + "_enabled");
        tapNode(sw);
        if (!elementUtils.waitUntilTrue(check + " switched", 6, () -> isCheckOn(check) == on)) {
            throw new IllegalStateException("\"" + check + "\" did not switch " + (on ? "on" : "off"));
        }
    }

    public List<String> summary(String check) {
        Node exp = expander(check);
        for (Node n : snapshot()) {
            if (n.id().isEmpty() && n.top() == exp.top() && n.desc().contains("\n") && !n.desc().startsWith(check)) {
                return List.of(n.desc().split("\n"));
            }
        }
        return List.of();
    }

    public void expand(String check) {
        String p = prefix(check);
        By content = Locators.idMatching(p + "_(notify|listBtn|reminderChip_1)");
        if (elementUtils.isPresent(content)) return;
        Node exp = headerUp(check);
        // looked at again with the header up: an open check's content was below the fold before, and a tap on its header
        // then closed it (the header toggles) and cost a 4 s wait and a second tap (2026-11-17)
        if (elementUtils.isPresent(content)) return;
        tapNode(exp);
        if (elementUtils.waitForPresence(content, 4) || reveal(content, 4)) return;
        // the header toggles: a check already open with its content out of view is closed by that tap (run 35,
        // 2026-11-17: Rejection Entry of 20*20 Products) - its header is tapped once more to open it again
        tapNode(headerUp(check));
        if (!elementUtils.waitForPresence(content, 4) && !reveal(content, 4)) {
            throw new IllegalStateException("\"" + check + "\" did not expand (its header tapped twice). On screen: " + visibleMessages());
        }
    }

    /**
     * The check's header, dragged into the upper part of the screen so that its content opens on screen (run 34,
     * 2026-11-17: Scrap Entry under an open In-Process Quality Check and Rejection Entry). Stops when a drag no longer
     * moves the screen: the last check cannot rise past the screen's end, and 6 drags were spent there for nothing.
     */
    private Node headerUp(String check) {
        Node exp = expander(check);
        for (int drag = 0; drag < 6 && exp.bottom() > screenSize().getHeight() * 0.7; drag++) {
            String before = position(snapshot());
            gutterDrag(0.65, 0.40);
            if (position(lookAfterDrag(before)).equals(before)) break;
            exp = expander(check);
        }
        return exp;
    }

    public boolean checkShowsText(String check, String text) {
        String p = prefix(check);
        for (int i = 0; i < 6; i++) {
            List<Node> nodes = snapshot();
            for (Node n : nodes) if (n.desc().contains(text) && !n.desc().startsWith(check + "\n")) return true;
            Node last = null;
            for (Node n : nodes) if (n.id().startsWith(p)) last = n;
            if (last == null || last.bottom() < screenSize().getHeight() - 250) return false;
            gutterDrag(0.65, 0.45);
        }
        return false;
    }

    private By field(String check, String label) {
        String suffix = FIELD_SUFFIX.get(label);
        if (suffix == null) throw new IllegalArgumentException("No Control Plan field \"" + label + "\"");
        return Locators.id(prefix(check) + suffix);
    }

    public boolean isFieldShown(String check, String label) { return reveal(field(check, label), 6); }

    /**
     * As revealed(), and then fully above the Done button pinned to the bottom of the screen: a control half behind it is
     * in the tree, so it counts as found, yet a tap there is not taken (2026-11-17: Scrap Entry's "Stop Machine at Limit"
     * at the screen's foot "did not switch on"). Nudged forward - down the screen - until it clears Done.
     * The list ends 9 px above Done and Android clips a node's bounds to what is shown, so a switch cut off at the
     * list's edge still reports a bottom just above Done (runs 43/45: 24 px of an 84 px switch at [1424..1448], Done at
     * 1457). A bottom within 24 px of Done is therefore treated as cut off, not as shown.
     */
    private org.openqa.selenium.WebElement revealedAboveDone(By by, String what) {
        org.openqa.selenium.WebElement e = revealed(by, what);
        int h = screenSize().getHeight();
        for (int nudge = 0; nudge < 3 && e != null; nudge++) {
            List<Node> nodes = snapshot();
            Node done = byId(nodes, "jsCp_doneBtn");
            int lowest = done != null ? done.top() - 24 : h - 160;
            Rectangle r = e.getRect();
            if (r.getY() + r.getHeight() <= lowest) return e;
            String before = position(nodes);
            gutterDrag(0.65, 0.50);
            if (position(lookAfterDrag(before)).equals(before)) break;
            e = elementUtils.waitForFirst(by, 3);
        }
        return e != null ? e : revealed(by, what);
    }

    public void typeField(String check, String label, String value) {
        By by = field(check, label);
        revealedAboveDone(by, label + " of " + check);
        typeAllowingRefusal(by, label + " of " + check, value);
        closeKeyboardIfShown();
    }

    public void clearField(String check, String label) {
        By by = field(check, label);
        revealedAboveDone(by, label + " of " + check);
        clearFieldOrFail(by, label + " of " + check);
        closeKeyboardIfShown();
    }

    public String fieldValue(String check, String label) {
        return String.valueOf(revealedAboveDone(field(check, label), label + " of " + check).getAttribute("text")).trim();
    }

    public String fieldError(String check, String label) {
        org.openqa.selenium.WebElement f = revealedAboveDone(field(check, label), label + " of " + check);
        String hint = String.valueOf(f.getAttribute("hint"));
        int comma = hint.indexOf(", ");
        if (comma >= 0) return hint.substring(comma + 2).trim();
        Rectangle r = f.getRect();
        for (Node n : snapshot()) {
            if (!n.desc().isBlank() && !n.desc().contains("\n") && n.top() >= r.getY() + r.getHeight() - 4 && n.top() - (r.getY() + r.getHeight()) < 50) return n.desc().trim();
        }
        return "";
    }

    private Node switchNode(String check, String label) {
        String suffix = SWITCH_SUFFIX.get(label);
        if (suffix == null) throw new IllegalArgumentException("No Control Plan switch \"" + label + "\"");
        By by = Locators.id(prefix(check) + suffix);
        revealedAboveDone(by, label + " of " + check);
        Node n = byId(snapshot(), prefix(check) + suffix);
        if (n == null) throw new NoSuchElementException("No \"" + label + "\" switch on \"" + check + "\"");
        return n;
    }

    public boolean isSwitchOn(String check, String label) { return blueShare(switchNode(check, label).box()) > 0.25; }

    public void tapSwitch(String check, String label) { tapNode(switchNode(check, label)); }

    public void setSwitch(String check, String label, boolean on) {
        if (isSwitchOn(check, label) == on) throw new IllegalStateException("\"" + label + "\" of " + check + " is already " + (on ? "on" : "off"));
        tapSwitch(check, label);
        if (!elementUtils.waitUntilTrue(label + " switched", 6, () -> isSwitchOn(check, label) == on)) {
            throw new IllegalStateException("\"" + label + "\" of " + check + " did not switch " + (on ? "on" : "off"));
        }
    }

    public void chooseReminder(String check, String reminder) {
        String chip = reminder.equals("Pieces") ? "_reminderChip_1" : "_reminderChip_2";
        By by = Locators.id(prefix(check) + chip);
        revealedAboveDone(by, reminder + " of " + check);
        tapNode(byId(snapshot(), prefix(check) + chip));
        if (reminder.equals("Pieces") || elementUtils.waitForPresence(DURATION_TITLE, 3)) return;
        Node chipNode = byId(snapshot(), prefix(check) + chip);
        Node field = null;
        for (Node n : snapshot()) {
            if (chipNode != null && n.top() > chipNode.bottom() && n.top() - chipNode.bottom() < 200 && n.id().startsWith(prefix(check))
                    && !n.id().endsWith("_mandatory") && !n.id().endsWith("_evidence")) { field = n; break; }
        }
        if (field == null) throw new NoSuchElementException("No Running Time field under the chips of " + check + ". On screen: " + visibleMessages());
        tapNode(field);
        if (!elementUtils.waitForPresence(DURATION_TITLE, 8)) throw new IllegalStateException("The Running Time field of " + check + " opened no Select Duration. On screen: " + visibleMessages());
    }

    public boolean offersReminders(String check, String first, String second) {
        String p = prefix(check);
        reveal(Locators.id(p + "_reminderChip_2"), 6);
        List<Node> nodes = snapshot();
        Node one = byId(nodes, p + "_reminderChip_1"), two = byId(nodes, p + "_reminderChip_2");
        if (one == null || two == null) return false;
        boolean firstLabel = false, secondLabel = false;
        for (Node n : nodes) {
            if (n.box().equals(one.box()) && n.desc().trim().equals(first)) firstLabel = true;
            if (n.box().equals(two.box()) && n.desc().trim().equals(second)) secondLabel = true;
        }
        return firstLabel && secondLabel;
    }

    public String runningTimeValue(String check) {
        String id = prefix(check) + "_notify";
        revealedAboveDone(Locators.id(id), "the Running Time reminder of " + check);
        Node notify = byId(snapshot(), id);
        if (notify == null) throw new NoSuchElementException("No Running Time reminder on " + check);
        return notify.text().trim();
    }

    public String reasonsCount(String check) {
        String id = prefix(check) + "_listBtn";
        revealedAboveDone(Locators.id(id), "the reasons of " + check);
        String[] lines = byId(snapshot(), id).desc().split("\n");
        return lines.length > 1 ? lines[1].trim() : "";
    }

    public String entriesCount(String check) {
        List<String> summary = summary(check);
        for (int i = 1; i < summary.size(); i++) {
            if (summary.get(i).trim().matches("Reasons|Scraps")) return summary.get(i - 1).trim();
        }
        return reasonsCount(check);
    }

    public Map<String, List<String>> summaries() {
        Map<String, List<String>> all = new java.util.LinkedHashMap<>();
        for (String check : List.of("In-Process Quality Check", "Rejection Entry", "Scrap Entry")) {
            if (listsCheck(check)) all.put(check, summary(check));
        }
        return all;
    }

    // ═══════════════════════════════════════════════════════
    //  EVIDENCE TIME LIMIT
    // ═══════════════════════════════════════════════════════

    private Node timeoutWheel(String check) {
        By by = Locators.id(prefix(check) + "_evidenceTimeout");
        revealedAboveDone(by, "the evidence Time Limit of " + check);
        Node n = byId(snapshot(), prefix(check) + "_evidenceTimeout");
        if (n == null) throw new NoSuchElementException("No evidence Time Limit on " + check);
        return n;
    }

    public String evidenceTimeout(String check) {
        List<Node> nodes = snapshot();
        Node wheel = byId(nodes, prefix(check) + "_evidenceTimeout");
        if (wheel == null) {
            wheel = timeoutWheel(check);
            nodes = snapshot();
        }
        for (Node n : nodes) {
            if (n.desc().trim().matches("\\d+") && n.top() >= wheel.top() && n.bottom() <= wheel.bottom() && n.midY() > wheel.top() + wheel.box().getHeight() / 4
                    && n.midY() < wheel.bottom() - wheel.box().getHeight() / 4) return n.desc().trim();
        }
        return "";
    }

    // The wheel offers 5 to 30 in steps of 5. It is turned the whole way in one slow drag of as many notches as needed
    // (positive = towards higher values), not a notch at a time with a read after each - that cost ~5 s a notch.
    private void turnTimeoutBy(String check, int notches) {
        int left = notches;
        while (left != 0) {
            Node wheel = timeoutWheel(check);
            int room = left > 0 ? (wheel.midY() - 260) / DRUM_STEP_PX : (screenSize().getHeight() - 80 - wheel.midY()) / DRUM_STEP_PX;
            int now = Integer.signum(left) * Math.max(1, Math.min(Math.abs(left), room));
            pointerDrag(wheel.midX(), wheel.midY(), wheel.midY() - now * DRUM_STEP_PX);
            left -= now;
        }
    }

    // The wheel snaps after a drag; the value counts once two reads in a row agree.
    private String settledTimeout(String check) {
        String[] last = {evidenceTimeout(check)};
        elementUtils.waitUntilTrue(check + " Time Limit settled", 3, () -> {
            String now = evidenceTimeout(check);
            boolean same = now.equals(last[0]);
            last[0] = now;
            return same;
        });
        return last[0];
    }

    public void setTimeout(String check, String minutes) {
        int target = Integer.parseInt(minutes);
        String now = evidenceTimeout(check);
        for (int attempt = 0; attempt < 3 && !now.equals(minutes); attempt++) {
            if (!now.matches("\\d+")) throw new IllegalStateException("The evidence Time Limit of " + check + " shows no value. On screen: " + visibleMessages());
            turnTimeoutBy(check, (target - Integer.parseInt(now)) / 5);
            now = settledTimeout(check);
        }
        if (!now.equals(minutes)) throw new IllegalStateException("The evidence Time Limit of " + check + " did not reach " + minutes + "; it reads " + now);
    }

    public void turnTimeoutPastEnd(String check, boolean up) {
        turnTimeoutBy(check, up ? 7 : -7);
        settledTimeout(check);
    }

    // ═══════════════════════════════════════════════════════
    //  REASONS AND SCRAPS
    // ═══════════════════════════════════════════════════════

    public void openReasons(String check) {
        By by = Locators.id(prefix(check) + "_listBtn");
        revealedAboveDone(by, "the reasons of " + check);
        tapNode(byId(snapshot(), prefix(check) + "_listBtn"));
        if (!elementUtils.waitForPresence(Locators.descriptionMatching("(?s)(" + POPUP_TITLES + ").*"), 10)) {
            throw new IllegalStateException("The reasons popup of " + check + " did not open. On screen: " + visibleMessages());
        }
        if (!elementUtils.waitUntilTrue("reasons popup body", 10, () -> popupAdd(snapshot()) != null)) {
            throw new IllegalStateException("The reasons popup of " + check + " showed only its title. On screen: " + visibleMessages());
        }
    }

    public boolean isPopupDisplayed(String title) {
        return elementUtils.waitForPresence(Locators.descriptionStartingWith(title), 10);
    }

    private Node popupNode() {
        for (Node n : snapshot()) if (n.desc().matches("(?s)(" + POPUP_TITLES + ")(\\n.*)?")) return n;
        throw new NoSuchElementException("No reasons popup on screen. On screen: " + visibleMessages());
    }

    public String popupText() {
        popupNode();
        StringBuilder text = new StringBuilder();
        for (Node n : snapshot()) if (!n.desc().isBlank()) text.append(n.desc()).append('\n');
        return text.toString();
    }

    public int popupRowCount() {
        int rows = 0;
        for (Node n : snapshot()) if (n.desc().matches("(?s)#[A-Z]+\\d+\\n.*") && n.cls().endsWith("Button")) rows++;
        return rows;
    }

    public List<String> popupRowCodes() {
        List<String> codes = new ArrayList<>();
        for (Node n : snapshot()) if (n.desc().matches("(?s)#[A-Z]+\\d+\\n.*") && n.cls().endsWith("Button")) codes.add(n.desc().split("\n")[0].trim());
        return codes;
    }

    public void removePopupRow(String code) {
        String bare = code.replace("#", "");
        List<Node> removes = byIdPattern(snapshot(), ".*_removeBtn_" + java.util.regex.Pattern.quote(bare));
        if (removes.isEmpty()) throw new NoSuchElementException("No remove button for " + code + " on the reasons popup");
        tapInPopup(removes.get(0));
        if (!elementUtils.waitUntilTrue(code + " removed", 6, () -> !popupRowCodes().contains("#" + bare))) {
            throw new IllegalStateException(code + " is still listed on the reasons popup");
        }
    }

    private int paintedOffset() {
        Node popup = popupNode();
        try {
            java.awt.image.BufferedImage shot = javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(
                    driver.getScreenshotAs(org.openqa.selenium.OutputType.BYTES)));
            int x = popup.midX();
            for (int y = Math.max(0, popup.top() - 400); y < Math.min(shot.getHeight(), popup.top() + 400); y++) {
                int rgb = shot.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF, g = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
                if (r > 185 && r < 225 && g > 240 && b > 230) return y - popup.top();
            }
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException("The screenshot could not be read", e);
        }
        throw new IllegalStateException("The reasons popup's header is not painted on screen");
    }

    private void tapInPopup(Node n) {
        int offset = paintedOffset();
        tapAtRealistic(n.midX(), n.midY() + offset);
    }

    private static Node popupAdd(List<Node> nodes) {
        Node add = null;
        for (Node n : byIdPattern(nodes, ".*(Subs|Subscription|Popup|popup)_?(addBtn|addButton)")) add = n;
        if (add == null) for (Node n : byIdPattern(nodes, ".*_(addBtn|addButton)")) if (!n.id().startsWith("addNewPlan_")) add = n;
        return add;
    }

    public void clickPopupAdd() {
        List<Node> nodes = snapshot();
        Node add = popupAdd(nodes);
        if (add == null) {
            List<String> ids = new ArrayList<>();
            for (Node n : nodes) if (!n.id().isEmpty()) ids.add(n.id());
            throw new NoSuchElementException("No \"+\" on the reasons popup. Ids on screen: " + ids);
        }
        tapInPopup(add);
        if (!elementUtils.waitForPresence(REASONS_SHEET_SEARCH, 10)) throw new IllegalStateException("The reasons sheet did not open. On screen: " + visibleMessages());
    }

    public void closePopup() {
        Node close = byId(snapshot(), "popupTitle_close");
        if (close == null) throw new NoSuchElementException("No X on the reasons popup");
        tapInPopup(close);
        if (!elementUtils.waitUntilTrue("reasons popup closed", 8, () -> !elementUtils.isPresent(Locators.descriptionMatching("(?s)(" + POPUP_TITLES + ").*")))) {
            throw new IllegalStateException("The reasons popup did not close");
        }
    }

    public void submitPopup() {
        org.openqa.selenium.Point bar = findPaintedActionBar();
        if (bar == null) throw new IllegalStateException("No painted Submit bar on the reasons popup");
        tapAtRealistic(bar.getX(), bar.getY());
        lastMessages = messagesUntil(8, () -> !elementUtils.isPresent(Locators.descriptionMatching("(?s)(" + POPUP_TITLES + ").*")));
    }

    private java.util.Set<String> lastMessages = java.util.Set.of();

    public java.util.Set<String> lastMessages() { return lastMessages; }

    public void removeEveryRow() {
        for (int i = 0; i < 20; i++) {
            List<Node> removes = byIdPattern(snapshot(), ".*(Subs|Subscription|Popup|popup)_?removeBtn_.*");
            if (removes.isEmpty()) return;
            int before = popupRowCount();
            tapInPopup(removes.get(0));
            elementUtils.waitUntilTrue("row removed", 5, () -> popupRowCount() < before);
        }
        throw new IllegalStateException("The reasons popup still lists rows after 20 removals");
    }

    public boolean isSheetSearchShown(String hint) {
        org.openqa.selenium.WebElement s = elementUtils.waitForFirst(REASONS_SHEET_SEARCH, 5);
        return s != null && hint.equals(String.valueOf(s.getAttribute("hint")).trim());
    }

    public boolean isSheetSubmitEnabled() {
        for (Node n : snapshot()) if (n.id().matches("productRejectionSheet_submitBtn|scrapSubsSheet_submitBtn")) return n.enabled();
        throw new NoSuchElementException("No Submit on the reasons sheet");
    }

    public String tickFirstUnlisted() {
        if (elementUtils.waitForFirst(REASONS_SHEET_TICK, 8) == null) throw new NoSuchElementException("The reasons sheet lists nothing to tick");
        Rectangle[] last = {null};
        elementUtils.waitUntilTrue("reasons sheet settled", 4, () -> {
            Rectangle now = elementUtils.waitForFirst(REASONS_SHEET_TICK, 1).getRect();
            boolean still = now.equals(last[0]);
            last[0] = now;
            return still;
        });
        tapElementRealistic(elementUtils.waitForFirst(REASONS_SHEET_TICK, 3));
        elementUtils.waitUntilTrue("submit enabled", 5, this::isSheetSubmitEnabled);
        List<String> ticked = new ArrayList<>();
        for (org.openqa.selenium.WebElement box : driver.findElements(REASONS_SHEET_TICK)) {
            if ("true".equals(box.getAttribute("checked"))) ticked.add(box.getAttribute("resource-id"));
        }
        if (ticked.size() != 1) throw new IllegalStateException("One tap ticked " + ticked.size() + " reasons: " + ticked);
        return "#" + ticked.get(0).substring(ticked.get(0).lastIndexOf('_') + 1);
    }

    public void submitSheet() {
        tapRequired(REASONS_SHEET_SUBMIT, "Submit on the reasons sheet");
        if (!elementUtils.waitUntilTrue("reasons sheet closed", 8, () -> !elementUtils.isPresent(REASONS_SHEET_SEARCH))) {
            throw new IllegalStateException("The reasons sheet stayed open after Submit");
        }
    }

    public void closeSheet() {
        tapScrimToDismissOverlay();
        if (!elementUtils.waitUntilTrue("reasons sheet closed", 8, () -> !elementUtils.isPresent(REASONS_SHEET_SEARCH))) {
            throw new IllegalStateException("The reasons sheet did not close");
        }
    }

    // ═══════════════════════════════════════════════════════
    //  SELECT DURATION
    // ═══════════════════════════════════════════════════════

    public void setDuration(int hours, int minutes, int seconds) {
        int[] wanted = {hours, minutes, seconds};
        for (int column = 0; column < 3; column++) {
            for (int step = 0; step < 70; step++) {
                List<org.openqa.selenium.WebElement> drums = driver.findElements(DURATION_DRUMS);
                if (drums.size() < 3) throw new IllegalStateException("The duration popup shows " + drums.size() + " drums");
                int now = Integer.parseInt(String.valueOf(drums.get(column).getAttribute("content-desc")).replaceAll("\\D", ""));
                if (now == wanted[column]) break;
                Rectangle r = drums.get(column).getRect();
                int x = r.getX() + r.getWidth() / 2, y = r.getY() + r.getHeight() / 2;
                // up to 5 values a drag (it was one): the drum is read again after every drag, so an overshoot is turned
                // back on the next one (user, 2026-11-17: Select Duration should be quick)
                int steps = Math.min(Math.min(Math.abs(wanted[column] - now), 5), Math.max(1, (int) (r.getHeight() * 0.8 / DRUM_STEP_PX)));
                int dy = (now < wanted[column] ? -DRUM_STEP_PX : DRUM_STEP_PX) * steps;
                driver.executeScript("mobile: dragGesture", Map.of("startX", x, "startY", y, "endX", x, "endY", y + dy, "speed", 300));
            }
        }
        tapRequired(DURATION_SAVE, "Save on Select Duration");
        if (!elementUtils.waitUntilTrue("duration popup closed", 6, () -> !elementUtils.isPresent(DURATION_TITLE))) throw new IllegalStateException("Not done: " + "duration popup closed" + ". On screen: " + visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  MACHINE > ACTION MENUS
    // ═══════════════════════════════════════════════════════

    private static final By FAB = Locators.id("machine2Page_addFabBtn");
    private static final By MORE = Locators.id("machine2Page_moreMenuBtn");
    private static final By ACTION_MENUS = Locators.description("Action Menus");
    private static final By MACHINE_CP_ITEM = Locators.id("confBottomSheet_controlPlan");
    private static final By MACHINE_CP_SECTION = Locators.id("controlPlan_section_approvals");
    private static final By MACHINE_CP_DONE = Locators.id("controlPlan_updateBtn");
    private static final By MACHINE_CP_BACK = Locators.id("controlPlan_backBtn");
    private static final Map<String, String> CHECK_KEYS = Map.of(
            "Setup Verification", "SVA", "In-Process Quality Check", "IPQC", "First Piece Approval", "FPI",
            "Rejection Entry", "REJ", "Scrap Entry", "SCRAP");

    private static final String CLOSE_IDS = "popupTitleMain_close|popupTitle_close|productSheet_closeBtn|cancelledJobSheet_closeBtn|cancelledJobDts_closeBtn|rescheduleJob_closeBtn"
            + "|durationSelector_closeButton|timerSelector_closeBtn|jobAlert_confirmExitBtn|backPop_confirmExitBtn";
    private static final String BACK_IDS = "jsCp_backBtn|common_backButton|controlPlan_backBtn|jobTemplate_backBtn"
            + "|completedJobSheet_backBtn|cancelledJob_backBtn|inprogressJob_backBtn";

    public void returnToMachineView() { leaveTo(false); }

    public void leaveToDashboard() { leaveTo(true); }

    private void dismissOverlay(boolean bottomSheet) {
        int h = screenSize().getHeight(), w = screenSize().getWidth();
        tapAtRealistic(w / 2, bottomSheet ? (int) (h * 0.12) : (int) (h * 0.95));
    }

    private void leaveTo(boolean dashboard) {
        for (int i = 0; i < 12; i++) {
            List<Node> nodes = snapshot();
            boolean sheet = false, menu = false, popup = false, dialog = false;
            Node close = null, back = null;
            for (Node n : nodes) {
                if (n.id().matches("rawMaterialBottomSheet_searchField|productRejectionSheet_searchField|scrapSubsSheet_searchInput")
                        || n.desc().equals("Action Menus")) sheet = true;
                if (n.desc().equals("Dismiss") || n.hint().equals("Search...") || n.id().startsWith("machine2Page_addMenuItem_")) menu = true;
                if (n.desc().matches("(?s)(" + POPUP_TITLES + ")(\n.*)?")) popup = true;
                if (n.desc().equals("Cancel") && n.cls().endsWith("Button") && n.id().isEmpty()) dialog = true;
                if (close == null && n.id().matches(CLOSE_IDS)) close = n;
                if (back == null && n.id().matches(BACK_IDS + (dashboard ? "|machine2Page_backBtn" : ""))) back = n;
            }
            if (dialog) { tapRequired(AppiumBy.accessibilityId("Cancel"), "the picker's Cancel"); continue; }
            if (popup) { closePopup(); continue; }
            if (close != null) { tapNode(close); elementUtils.waitUntilTrue("overlay closed", 5, () -> !position(snapshot()).equals(position(nodes))); continue; }
            if (sheet || menu) {
                dismissOverlay(sheet);
                elementUtils.waitUntilTrue("overlay dismissed", 5, () -> !position(snapshot()).equals(position(nodes)));
                continue;
            }
            if (!dashboard && byId(nodes, "machine2Page_addFabBtn") != null) return;
            if (dashboard && byId(nodes, "common_profileButton") != null) return;
            if (back == null) break;
            tapNode(back);
            elementUtils.waitUntilTrue("screen left", 8, () -> !position(snapshot()).equals(position(nodes)));
        }
        By target = dashboard ? Locators.PROFILE_BUTTON : FAB;
        if (!elementUtils.waitForPresence(target, 10)) {
            throw new IllegalStateException("Could not get back to the " + (dashboard ? "dashboard" : "machine view") + ". On screen: " + visibleMessages());
        }
    }

    public void openActionMenus() {
        if (!tapUntilOpens(MORE, ACTION_MENUS, "the machine view menu")) throw new IllegalStateException("The machine view menu did not open");
        tapRequired(ACTION_MENUS, "\"Action Menus\"");
        if (!elementUtils.waitUntilTrue("Action Menus sheet", 10, () -> !elementUtils.isPresent(Locators.description("Control Plan Logs")))) {
            throw new IllegalStateException("The Action Menus sheet did not open");
        }
    }

    private void sheetReveal(By by, String what) {
        for (int i = 0; i < 8 && !elementUtils.isPresent(by); i++) {
            int h = screenSize().getHeight();
            pointerDrag(360, (int) (h * 0.85), (int) (h * 0.60));
        }
        if (!elementUtils.isPresent(by)) throw new NoSuchElementException("No " + what + " in the Action Menus sheet");
    }

    /** Checks read off the machine's Control Plan screen (name -> key), so a check the app adds needs no code change. */
    private static final Map<String, String> DISCOVERED_KEYS = java.util.Collections.synchronizedMap(new java.util.LinkedHashMap<>());

    /** The checks found under the Control Plan's Entries header (scrap, rejection, ...); the others are approvals. */
    private static final java.util.Set<String> DISCOVERED_ENTRIES = java.util.Collections.synchronizedSet(new java.util.LinkedHashSet<>());

    public static boolean isEntry(String check) {
        return DISCOVERED_ENTRIES.contains(check);
    }

    /** The checks found on the machine's Control Plan so far in this run, in screen order (empty before the first walk). */
    public static List<String> discoveredChecks() {
        synchronized (DISCOVERED_KEYS) {
            return new java.util.ArrayList<>(DISCOVERED_KEYS.keySet());
        }
    }

    /** The key of a machine Control Plan check in its ids ("In-Process Quality Check" -> "IPQC": controlPlan_summary_IPQC). */
    public static String key(String check) {
        String key = DISCOVERED_KEYS.getOrDefault(check, CHECK_KEYS.get(check));
        if (key == null) throw new IllegalArgumentException("No machine Control Plan check \"" + check + "\" (known: " + DISCOVERED_KEYS.keySet() + ")");
        return key;
    }

    public void openMachineControlPlan() {
        prefixes.clear();
        openActionMenus();
        sheetReveal(MACHINE_CP_ITEM, "Control Plan");
        tapRequired(MACHINE_CP_ITEM, "Control Plan in Action Menus");
        if (!elementUtils.waitForPresence(MACHINE_CP_SECTION, 15)) throw new IllegalStateException("The machine's Control Plan did not open");
    }

    /**
     * Several checks' master switches with as few screenshots as possible (user, 2026-11-12: no waiting on the Control
     * Plan): every switch in view is read from one screenshot, and the view moves only to the ones still out of it.
     */
    public Map<String, Boolean> machineChecks(List<String> checks) {
        Map<String, Boolean> on = new java.util.LinkedHashMap<>();
        int h = screenSize().getHeight();
        for (int round = 0; round < 4 && on.size() < checks.size(); round++) {
            List<Node> nodes = snapshot();
            java.awt.image.BufferedImage shot = null;
            for (String check : checks) {
                if (on.containsKey(check)) continue;
                Node toggle = byId(nodes, "controlPlan_masterToggle_" + key(check));
                if (toggle == null || toggle.top() < 0 || toggle.bottom() > h - 40 || toggle.box().getHeight() < 10) continue;
                if (shot == null) shot = screen();
                on.put(check, blueShare(shot, toggle.box()) > 0.25);
            }
            String missing = checks.stream().filter(c -> !on.containsKey(c)).findFirst().orElse(null);
            if (missing != null) revealed(Locators.id("controlPlan_masterToggle_" + key(missing)), missing + " switch");
        }
        if (on.size() < checks.size()) throw new IllegalStateException("The machine's Control Plan shows no switch for " + checks + " (read " + on + ")");
        return on;
    }

    /** What one walk down the machine's Control Plan shows: each check's switch and its summary line. */
    public record MachineControlPlan(Map<String, Boolean> on, Map<String, String> summaries) {
    }

    /**
     * Every check's switch and summary line (controlPlan_summary_<KEY>, e.g. "2 of 2 events · ... · By Role · With
     * evidence") read in one walk down the screen: the checks are listed in screen order and each is read when it is on
     * screen, so nothing is scrolled to twice (user, 2026-11-17: the machine's Control Plan was opened once for the
     * approval type and again for the In-Process Quality Check summary).
     */
    public MachineControlPlan machineControlPlan(List<String> checks) {
        Map<String, Boolean> on = new java.util.LinkedHashMap<>();
        Map<String, String> summaries = new java.util.LinkedHashMap<>();
        int h = screenSize().getHeight();
        for (String check : checks) {
            String k = key(check);
            By toggleBy = Locators.id("controlPlan_masterToggle_" + k);
            if (!revealBelow(toggleBy, 8)) throw new IllegalStateException("The machine's Control Plan shows no switch for " + check + " below " + on.keySet());
            List<Node> nodes = snapshot();
            Node toggle = byId(nodes, "controlPlan_masterToggle_" + k);
            if (toggle.bottom() > h - 40 || toggle.box().getHeight() < 10) {
                gutterDrag(0.65, 0.45);
                nodes = lookAfterDrag(position(nodes));
                toggle = byId(nodes, "controlPlan_masterToggle_" + k);
            }
            on.put(check, blueShare(screen(), toggle.box()) > 0.25);
            Node summary = byId(nodes, "controlPlan_summary_" + k);
            if (summary == null && revealBelow(Locators.id("controlPlan_summary_" + k), 2)) summary = byId(snapshot(), "controlPlan_summary_" + k);
            summaries.put(check, summary == null ? "" : summary.desc().replace('\n', ' ').trim());
        }
        return new MachineControlPlan(on, summaries);
    }

    /**
     * Every check the machine's Control Plan lists, found on the screen - no list of checks in code or feature (user,
     * 2026-11-18: "today there are 5 options, tomorrow there may be more"). Each card (controlPlan_box_<KEY>, its name the
     * card's first line) is read with its switch and summary when both are fully on screen, going down until the screen
     * stops moving; one page source and one screenshot serve every card in view. The names found are remembered for
     * key(), so the steps that act on one check work for a new one too.
     */
    public MachineControlPlan machineControlPlanAll() {
        Map<String, Boolean> on = new java.util.LinkedHashMap<>();
        Map<String, String> summaries = new java.util.LinkedHashMap<>();
        int h = screenSize().getHeight();
        String before = null;
        boolean entriesPassed = false;
        // the walk goes down from the top: a Control Plan left lower down (a check read just before) is taken back up first,
        // until the Approvals header shows or the view stops moving
        for (int up = 0; up < 6 && byId(snapshot(), "controlPlan_section_approvals") == null; up++) {
            String at = position(snapshot());
            gutterDrag(0.35, 0.80);
            if (position(lookAfterDrag(at)).equals(at)) break;
        }
        for (int look = 0; look < 15; look++) {
            List<Node> nodes = snapshot();
            java.awt.image.BufferedImage shot = null;
            Node entriesHeader = byId(nodes, "controlPlan_section_entries");
            for (Node box : byIdPattern(nodes, "controlPlan_box_.+")) {
                String k = box.id().substring("controlPlan_box_".length());
                String name = box.desc().split("\n")[0].trim();
                if (name.isEmpty() || on.containsKey(name)) continue;
                // the cards under the Entries header (scrap, rejection, ...) are entries, the ones above it approvals
                if (entriesPassed || (entriesHeader != null && box.top() > entriesHeader.top())) DISCOVERED_ENTRIES.add(name);
                Node toggle = byId(nodes, "controlPlan_masterToggle_" + k);
                Node summary = byId(nodes, "controlPlan_summary_" + k);
                boolean inView = toggle != null && toggle.top() > 0 && toggle.bottom() < h - 40 && toggle.box().getHeight() >= 10
                        && (summary == null || summary.bottom() < h - 40);
                if (!inView) continue;
                if (shot == null) shot = screen();
                DISCOVERED_KEYS.put(name, k);
                on.put(name, blueShare(shot, toggle.box()) > 0.25);
                summaries.put(name, summary == null ? "" : summary.desc().replace('\n', ' ').trim());
            }
            if (entriesHeader != null) entriesPassed = true;
            String now = position(nodes);
            if (now.equals(before)) break;
            before = now;
            gutterDrag(0.70, 0.40);
            lookAfterDrag(now);
        }
        if (on.isEmpty()) throw new IllegalStateException("The machine's Control Plan shows no check cards. On screen: " + visibleMessages());
        return new MachineControlPlan(on, summaries);
    }

    public boolean isMachineCheckOn(String check) {
        By toggle = Locators.id("controlPlan_masterToggle_" + key(check));
        revealed(toggle, check + " switch");
        return blueShare(byId(snapshot(), "controlPlan_masterToggle_" + key(check)).box()) > 0.25;
    }

    public void setMachineCheck(String check, boolean on) {
        if (isMachineCheckOn(check) == on) {
            leaveMachineControlPlan();
            return;
        }
        String id = "controlPlan_masterToggle_" + key(check);
        if (byId(snapshot(), id).midY() > screenSize().getHeight() * 0.7) gutterDrag(0.65, 0.40);
        Node toggle = byId(snapshot(), id);
        boolean switched = false;
        for (int tap = 0; tap < 2 && !switched; tap++) {
            tapNode(toggle);
            Node tapped = toggle;
            switched = elementUtils.waitUntilTrue(check + " switched", 4, () -> (blueShare(tapped.box()) > 0.25) == on);
        }
        if (!switched) {
            throw new IllegalStateException("The machine's \"" + check + "\" did not switch " + (on ? "on" : "off") + ". On screen: " + visibleMessages());
        }
        tapElementRealistic(revealed(MACHINE_CP_DONE, "the machine Control Plan's Done"));
        lastMessages = messagesUntil(15, () -> elementUtils.isPresent(FAB));
        if (!elementUtils.isPresent(FAB)) throw new IllegalStateException("The machine Control Plan was not saved. Messages: " + lastMessages);
    }

    public void openProductPppControlPlan(String product) {
        prefixes.clear();
        returnToMachineView();
        openActionMenus();
        By item = Locators.id("confBottomSheet_productAndPpp");
        sheetReveal(item, "Product & PPP");
        tapRequired(item, "Product & PPP in Action Menus");
        if (!elementUtils.waitForPresence(Locators.descriptionContaining("#PSA"), 20)) throw new IllegalStateException("The Product & PPP list did not load");
        By card = Locators.descriptionMatching("(?s)#PSA\\w+\\n" + java.util.regex.Pattern.quote(product) + "\\n.*");
        if (!reveal(card, 12)) throw new NoSuchElementException("Product & PPP lists no \"" + product + "\"");
        Node cardNode = null;
        for (Node n : snapshot()) if (n.desc().matches("(?s)#PSA\\w+\\n" + java.util.regex.Pattern.quote(product) + "\\n.*")) cardNode = n;
        Node link = null;
        for (Node n : snapshot()) {
            if (cardNode != null && n.desc().trim().equals("Control Plan (Reminder)") && n.top() >= cardNode.top() && n.bottom() <= cardNode.bottom() + 4) link = n;
        }
        if (link == null) throw new NoSuchElementException("No Control Plan (Reminder) link on the \"" + product + "\" card");
        tapNode(link);
        if (!elementUtils.waitForPresence(Locators.descriptionStartingWith("Control Plan (Reminder)\n"), 15)) {
            throw new IllegalStateException("The Product & PPP Control Plan of \"" + product + "\" did not open. On screen: " + visibleMessages());
        }
    }

    public void leaveMachineControlPlan() {
        if (elementUtils.isPresent(FAB)) return;
        tapRequired(MACHINE_CP_BACK, "the machine Control Plan back arrow");
        if (!elementUtils.waitForPresence(FAB, 15)) throw new IllegalStateException("The machine Control Plan back arrow did not return to the machine view");
    }
}
