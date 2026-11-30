package pageObject.insights.machines;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import utilities.Locators;
import utilities.ScreenSnapshot.Node;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A machine's Production Plan section on its information screen (M2), the plan lists behind its cells, a plan's View,
 * the swipe actions with the Cancel Record popup, the dashboard Plan tab, and the 10-plan limit housekeeping.
 */
public class ProductionPlanViewPage extends ProductionPlanBasePage {

    // ═══════════════════════════════════════════════════════
    //  LOCATORS
    // ═══════════════════════════════════════════════════════

    private static final By FAB = Locators.id("machine2Page_addFabBtn");
    private static final By SECTION_ADD = Locators.id("m2ProductionPlan_addBtn");
    private static final By NEW_CELL = Locators.id("m2ProductionPlan_newJobCell");
    private static final By LAST_CELL = Locators.id("m2ProductionPlan_cancelledJobCell");
    private static final By ADD_MENU_ITEM = Locators.idMatching("machine2Page_addMenuItem_\\d+");
    private static final By FORM_SUBMIT = Locators.id("addNewPlan_submitBtn");
    private static final By PLAN_CARD = Locators.idMatching("m2PlanWidget_viewCard_.*");
    private static final By END_OF_LIST = Locators.description("End Of List");
    private static final By LIST_BACK = Locators.idMatching("common_backButton|jobTemplate_backBtn|completedJobSheet_backBtn|cancelledJob_backBtn");
    private static final By VIEW_TITLE = Locators.description("View Production Plan");
    private static final By VIEW_MACHINE = Locators.id("addNewPlan_machineDropdown");
    private static final By VIEW_DOWNLOAD = Locators.id("addNewPlan_downloadButton");
    private static final By VIEW_SHARE = Locators.id("addNewPlan_shareButton");
    private static final By CANCEL_TITLE = Locators.description("Cancel Record");
    private static final By CANCEL_REASON = Locators.id("cancelledJobSheet_reasonField");
    private static final By CANCEL_CONFIRM = Locators.id("cancelledJobSheet_confirmCancelBtn");
    private static final By TEMPLATE_ADD = Locators.id("jobTemplate_addBtn");
    private static final By PLAN_DASHBOARD_ADD = Locators.id("jobSheetPage_addPlanButton");
    private static final String CARD_TEXT = "(?s)#JS\\w+\\n.*";
    private static final String ACTION_IDS = "m2PlanWidget_(edit|reschedule|cancel|completed)Btn_\\d+";

    private static final Map<String, String> CELLS = Map.of(
            "New", "m2ProductionPlan_newJobCell",
            "In Progress", "m2ProductionPlan_inprogressJobCell",
            "On Hold", "m2ProductionPlan_onHoldJobCell",
            "Template", "m2ProductionPlan_templateJobCell",
            "Completed", "m2ProductionPlan_completedJobCell",
            "Cancelled", "m2ProductionPlan_cancelledJobCell");

    public record Card(String number, String status, String schedule, String duration) { }

    private Set<String> lastMessages = Set.of();
    private String swiped;

    public ProductionPlanViewPage(AndroidDriver driver) { super(driver); }

    private static String cellId(String cell) {
        String id = CELLS.get(cell);
        if (id == null) throw new IllegalArgumentException("No Production Plan cell \"" + cell + "\"");
        return id;
    }

    // ═══════════════════════════════════════════════════════
    //  THE MACHINE'S PRODUCTION PLAN SECTION
    // ═══════════════════════════════════════════════════════

    private boolean sectionFullyShown(List<Node> nodes) {
        Node first = byId(nodes, "m2ProductionPlan_newJobCell"), last = byId(nodes, "m2ProductionPlan_cancelledJobCell");
        int bottom = screenSize().getHeight() - 160;
        return first != null && last != null && first.box().getHeight() > 100 && last.box().getHeight() > 100 && last.bottom() < bottom;
    }

    public void scrollToSection() {
        List<Node> nodes = snapshot();
        if (byId(nodes, "machine2Page_addFabBtn") == null) {
            if (!elementUtils.waitForPresence(FAB, 20)) throw new IllegalStateException("The machine view is not shown. On screen: " + visibleMessages());
            nodes = snapshot();
        }
        String before = position(nodes);
        double[][] up = {{0.45, 0.65}, {0.35, 0.55}, {0.55, 0.75}};
        double[][] near = {{0.65, 0.45}, {0.55, 0.35}, {0.75, 0.55}};
        double[][] far = {{0.70, 0.25}, {0.60, 0.20}, {0.80, 0.35}};
        int still = 0, rebuilt = 0;
        for (int i = 0; i < 20 && !sectionFullyShown(nodes); i++) {
            Node first = byId(nodes, "m2ProductionPlan_newJobCell"), last = byId(nodes, "m2ProductionPlan_cancelledJobCell");
            Node header = sectionHeader(nodes, "Production Plan"), below = sectionHeader(nodes, "Maintenance Tracker");
            if (first == null && last == null && header != null && unlabelledCells(nodes, header) >= 6) {
                // While the HMI runs a job the app can keep drawing the six cells yet leave their ids and labels out of
                // the accessibility tree, for minutes (2026-11-05 22:30, 2026-11-06 02:08). Taking the section well
                // out of view and back makes the app build the cells again.
                if (rebuilt++ == 2) {
                    throw new IllegalStateException("The machine view draws the Production Plan cells, but they are not on screen for automation: "
                            + "the six cells carry no ids or labels in the accessibility tree, also after the section was scrolled away and back twice");
                }
                for (int drag = 0; drag < 2; drag++) gutterDrag(0.20, 0.95);
                for (int drag = 0; drag < 2; drag++) gutterDrag(0.95, 0.20);
                nodes = snapshot();
                before = position(nodes);
                continue;
            }
            if (first == null && last == null && (header != null || below != null) && elementUtils.waitForPresence(NEW_CELL, 20)) {
                nodes = snapshot();
                continue;
            }
            boolean above = (first == null && last != null) || (first != null && first.top() < 300)
                    || (first == null && header == null && below != null && below.top() < screenSize().getHeight() / 2);
            double[][] ways = above ? up : (first != null || header != null) ? near : far;
            gutterDrag(ways[still % 3][0], ways[still % 3][1]);
            nodes = lookAfterDrag(before);
            String now = position(nodes);
            still = now.equals(before) ? still + 1 : 0;
            if (still == 2) break;
            before = now;
        }
        if (!sectionFullyShown(nodes)) throw new IllegalStateException("The Production Plan section did not come fully into view. On screen: " + visibleMessages());
    }

    private static int unlabelledCells(List<Node> nodes, Node header) {
        int count = 0;
        for (Node n : nodes) {
            if (n.id().isEmpty() && n.desc().isBlank() && n.top() > header.top() + 100 && n.bottom() <= header.bottom()
                    && n.box().getHeight() > 100 && n.box().getHeight() < 200) count++;
        }
        return count;
    }

    private static Node sectionHeader(List<Node> nodes, String title) {
        for (Node n : nodes) if (n.id().isEmpty() && n.desc().startsWith(title + "\n")) return n;
        return null;
    }

    public String sectionSubtitle() {
        for (Node n : snapshot()) {
            if (n.desc().startsWith("Production Plan\n") && n.id().isEmpty()) {
                String[] lines = n.desc().split("\n");
                return lines[lines.length - 1].trim();
            }
        }
        return "";
    }

    public boolean isCellVisible(String cell) { return elementUtils.waitForPresence(Locators.id(cellId(cell)), 5); }

    public int cellCount(String cell) {
        Node n = byId(snapshot(), cellId(cell));
        if (n == null) throw new NoSuchElementException("No \"" + cell + "\" cell in the Production Plan section");
        String first = n.desc().split("\n")[0].trim();
        if (!first.matches("\\d+")) throw new IllegalStateException("The \"" + cell + "\" cell shows no count: " + n.desc().replace('\n', '/'));
        return Integer.parseInt(first);
    }

    public int cellCountWithin(String cell, int expected, int seconds) {
        int[] shown = {cellCount(cell)};
        elementUtils.waitUntilTrue("\"" + cell + "\" count " + expected, seconds, () -> (shown[0] = cellCount(cell)) == expected);
        return shown[0];
    }

    public Set<String> clickSectionAddExpectingRefusal() {
        scrollToSection();
        tapNode(byId(snapshot(), "m2ProductionPlan_addBtn"));
        lastMessages = messagesUntil(6, () -> elementUtils.isPresent(FORM_SUBMIT));
        return lastMessages;
    }

    public Set<String> chooseAddMenuExpectingRefusal(String label) {
        for (Node n : byIdPattern(snapshot(), "machine2Page_addMenuItem_\\d+")) {
            if (n.desc().trim().equals(label)) {
                tapNode(n);
                lastMessages = messagesUntil(6, () -> elementUtils.isPresent(FORM_SUBMIT));
                return lastMessages;
            }
        }
        throw new NoSuchElementException("The add menu has no \"" + label + "\": " + addMenuItems());
    }

    public boolean isFormOpen() { return elementUtils.isPresent(FORM_SUBMIT); }

    public String cellLabel(String cell) {
        Node n = byId(snapshot(), cellId(cell));
        if (n == null) throw new NoSuchElementException("No \"" + cell + "\" cell in the Production Plan section");
        String[] lines = n.desc().split("\n");
        return lines[lines.length - 1].trim();
    }

    public boolean cellReadsWithoutCount(String cell) {
        Node n = byId(snapshot(), cellId(cell));
        return n != null && n.desc().trim().equals(cell);
    }

    public boolean isSectionAddVisible() { return elementUtils.waitForPresence(SECTION_ADD, 5); }

    public boolean isFabVisible() { return elementUtils.waitForPresence(FAB, 5); }

    public void clickCell(String cell) {
        scrollToSection();
        if (!tapUntilOpens(Locators.id(cellId(cell)), LIST_BACK, "the \"" + cell + "\" list")) {
            throw new IllegalStateException("The \"" + cell + "\" cell opened no list. On screen: " + visibleMessages());
        }
    }

    /**
     * Drags the machine view only until the cell's middle is on screen (user, 2026-11-12: no dragging once the section
     * shows): towards the cell when it is out of view, and never on once the view stops moving (its end).
     */
    private void revealCell(String cell) {
        String id = cellId(cell);
        int h = screenSize().getHeight();
        List<Node> nodes = snapshot();
        // in the middle: a drag along the machine view's left edge does not scroll it. Long drags while the cell is out of
        // view (the section is ~5 screens below the status card), short ones to place it. No stop on "no movement": a busy
        // machine view (a job running on the HMI) publishes a drag up to seconds late.
        int x = screenSize().getWidth() / 2;
        int rebuilt = 0;
        for (int drag = 0; drag < 14 && !tappable(byId(nodes, id), h); drag++) {
            Node n = byId(nodes, id);
            String before = position(nodes);
            Node header = sectionHeader(nodes, "Production Plan");
            Node below = sectionHeader(nodes, "Maintenance Tracker");
            if (n == null && (header != null || below != null) && elementUtils.waitForPresence(Locators.id(id), 3)) {
                // the section is in view or just above it, and the tree is behind the drags (run 71, 2026-11-18: the
                // cells were drawn on screen while the tree held only Maintenance Tracker; ten more drags went past them)
                nodes = snapshot();
                continue;
            }
            if (n == null && header == null && below != null) {
                // Maintenance Tracker is the section below the Production Plan: the cells are above, so the view goes up
                pointerDrag(x, (int) (h * 0.40), (int) (h * 0.75));
                nodes = lookAfterDrag(before);
                continue;
            }
            // the Part Process Parameters (PPP) section sits right above the Production Plan: with it in the tree and
            // the plan's header not, the tree has left the section out (2026-11-19 22:29 and 21:54: the screenshot showed
            // the plan's cells, the tree ended at "Add PPP") - the section is rebuilt as below
            boolean leftOut = header == null && sectionHeader(nodes, "Part Process Parameters (PPP)") != null;
            if (n == null && (header != null || leftOut) && rebuilt < 2) {
                // while the HMI runs a job the app can draw the cells but leave their ids out of the accessibility tree
                // (2026-11-05, 2026-11-12): taking the section well out of view and back makes it build them again
                rebuilt++;
                System.out.println("[App] the Production Plan cells have no ids yet: the section is scrolled away and back");
                for (int away = 0; away < 2; away++) pointerDrag(x, (int) (h * 0.25), (int) (h * 0.90));
                for (int back = 0; back < 2; back++) pointerDrag(x, (int) (h * 0.90), (int) (h * 0.25));
                nodes = lookAfterDrag(before);
                continue;
            }
            if (n == null) pointerDrag(x, (int) (h * 0.85), (int) (h * 0.30));
            else if (n.midY() < h * 0.12) pointerDrag(x, (int) (h * 0.45), (int) (h * 0.65));
            else pointerDrag(x, (int) (h * 0.70), (int) (h * 0.45));
            nodes = lookAfterDrag(before);
        }
        if (!tappable(byId(nodes, id), h)) {
            throw new IllegalStateException("The Production Plan \"" + cell + "\" cell did not come on screen. On screen: " + visibleMessages());
        }
    }

    /**
     * The status on the job sheet's own card ("New", "In-progress", "On Hold"), read from the machine's plan list: the
     * New or On Hold cell (whichever has plans) opens the list of every open plan with each card's status. "" when the
     * job sheet is not on it.
     */
    public String planStatus(String number) {
        for (String cell : List.of("On Hold", "New")) {
            revealCell(cell);
            if (cellCount(cell) == 0) continue;
            if (!tapUntilOpens(Locators.id(cellId(cell)), LIST_BACK, "the \"" + cell + "\" list")) {
                throw new IllegalStateException("The \"" + cell + "\" cell opened no list. On screen: " + visibleMessages());
            }
            String status = elementUtils.waitForPresence(VIEW_TITLE, 1) ? "" : statusInOpenList(number);
            clickListBack();
            if (!status.isEmpty()) return status;
        }
        return "";
    }

    /** The open plan list read down only until the job sheet's card: its status line, "" when the list ends first. */
    private String statusInOpenList(String number) {
        waitForList();
        // the plan in progress is pinned at the top and comes a moment after the others: the list is read once it has
        // stopped changing, before any drag takes the top out of view
        String[] last = {""};
        List<Node> settled = utilities.ElementUtils.waitFor("the plan list to settle", java.time.Duration.ofSeconds(6), java.time.Duration.ofMillis(700), () -> {
            List<Node> now = snapshot();
            String cards = now.stream().map(Node::desc).filter(d -> d.startsWith("#JS")).map(d -> d.split("\n")[0]).reduce("", String::concat);
            boolean same = cards.equals(last[0]) && !cards.isEmpty();
            last[0] = cards;
            return same ? now : null;
        });
        String before = "";
        for (int i = 0; i < 12; i++) {
            List<Node> nodes = i == 0 ? (settled != null ? settled : snapshot()) : lookAfterDrag(before);
            for (Node n : nodes) if (n.desc().startsWith("#" + number + "\n")) return n.desc().split("\n")[1].trim();
            if (byDesc(nodes, "End Of List") != null) return "";
            String now = position(nodes);
            if (now.equals(before)) return "";
            before = now;
            gutterDrag(0.70, 0.40);
        }
        return "";
    }

    /** Drawn (its full height) with its middle on screen, clear of the top bar and the bottom edge. */
    private static boolean tappable(Node cell, int screenHeight) {
        return cell != null && cell.box().getHeight() > 100 && cell.midY() > screenHeight * 0.12 && cell.midY() < screenHeight * 0.90;
    }

    public void clickSectionAdd() {
        scrollToSection();
        if (!tapUntilOpens(SECTION_ADD, FORM_SUBMIT, "the Add Production Plan form")) {
            throw new IllegalStateException("The section \"+\" did not open the form. On screen: " + visibleMessages());
        }
    }

    public void clickFab() {
        if (!tapUntilOpens(FAB, ADD_MENU_ITEM, "the machine view add menu")) {
            throw new IllegalStateException("The machine view \"+\" opened no menu. On screen: " + visibleMessages());
        }
    }

    public List<String> addMenuItems() {
        List<Node> items = byIdPattern(snapshot(), "machine2Page_addMenuItem_\\d+");
        items.sort(Comparator.comparingInt(Node::top));
        List<String> labels = new ArrayList<>();
        for (Node n : items) labels.add(n.desc().trim());
        return labels;
    }

    public void chooseAddMenu(String label) {
        for (Node n : byIdPattern(snapshot(), "machine2Page_addMenuItem_\\d+")) {
            if (n.desc().trim().equals(label)) {
                tapNode(n);
                return;
            }
        }
        throw new NoSuchElementException("The add menu has no \"" + label + "\": " + addMenuItems());
    }

    // ═══════════════════════════════════════════════════════
    //  THE PLAN LIST
    // ═══════════════════════════════════════════════════════

    public boolean waitForList() {
        return elementUtils.waitUntilTrue("plan list loaded", 25, () -> elementUtils.isPresent(PLAN_CARD) || elementUtils.isPresent(END_OF_LIST));
    }

    private Node listHeader(String title) {
        for (Node n : snapshot()) if (n.desc().startsWith(title + "\n") && n.id().isEmpty() && !n.desc().contains("Efficiently")) return n;
        return null;
    }

    private Node listHeaderInView(String title) {
        Node header = listHeader(title);
        for (int i = 0; i < 8 && header == null; i++) {
            gutterDrag(0.45, 0.55);
            header = listHeader(title);
        }
        return header;
    }

    public boolean isListDisplayed() { return waitForList() && listHeader("Production Plan") != null; }

    public int listHeaderCount() {
        waitForList();
        Node header = listHeaderInView("Production Plan");
        if (header == null) throw new NoSuchElementException("No Production Plan list header. On screen: " + visibleMessages());
        return Integer.parseInt(header.desc().split("\n")[1].trim());
    }

    public List<Card> cards() {
        waitForList();
        for (int i = 0; i < 6 && listHeader("Production Plan") == null; i++) gutterDrag(0.40, 0.60);
        Map<String, Card> seen = new LinkedHashMap<>();
        String before = "";
        for (int i = 0; i < 12; i++) {
            List<Node> nodes = i == 0 ? snapshot() : lookAfterDrag(before);
            for (Node n : nodes) {
                if (!n.desc().matches(CARD_TEXT)) continue;
                String[] l = n.desc().split("\n");
                if (l.length >= 5) seen.putIfAbsent(l[0].trim(), new Card(l[0].trim(), l[1].trim(), l[2].trim(), l[4].trim()));
            }
            if (byDesc(nodes, "End Of List") != null) break;
            String now = position(nodes);
            if (now.equals(before)) break;
            before = now;
            gutterDrag(0.70, 0.40);
        }
        return new ArrayList<>(seen.values());
    }

    public Set<String> cardNumbers() {
        Set<String> numbers = new LinkedHashSet<>();
        for (Card c : cards()) numbers.add(c.number());
        return numbers;
    }

    public boolean isPlanListedWithin(String number, boolean listed, int seconds) {
        return elementUtils.waitUntilTrue(number + (listed ? " listed" : " gone"), seconds, () -> cardNumbers().contains(number) == listed);
    }

    private Node cardNode(String number) {
        By by = Locators.descriptionStartingWith(number + "\n");
        if (!reveal(by, 10)) throw new NoSuchElementException("No plan " + number + " in the list. On screen: " + visibleMessages());
        for (Node n : snapshot()) if (n.desc().startsWith(number + "\n")) return n;
        throw new NoSuchElementException("No plan " + number + " in the list");
    }

    public void openCard(String number) {
        Node card = cardNode(number);
        tapAtRealistic(card.left() + 90, card.midY());
        if (!elementUtils.waitForPresence(VIEW_TITLE, 15)) throw new IllegalStateException("Plan " + number + " did not open its view. On screen: " + visibleMessages());
    }

    public void swipeCard(String number) {
        for (int attempt = 0; attempt < 2; attempt++) {
            slowSwipeLeft(stillCard(number).box());
            // a New plan shows Edit, Reschedule and Cancel; an On Hold plan only Completed
            if (elementUtils.waitForPresence(Locators.idMatching(ACTION_IDS), 5)) {
                swiped = number;
                return;
            }
        }
        throw new IllegalStateException("Swiping plan " + number + " left twice showed no action (Edit, Reschedule, Cancel or Completed). On screen: " + visibleMessages());
    }

    // The card once two looks agree on its place: on a busy screen the layout read just after a scroll is a moment
    // old, and a swipe at the old place misses the card.
    private Node stillCard(String number) {
        Node seen = cardNode(number);
        for (int look = 0; look < 3; look++) {
            Node now = cardNode(number);
            if (now.top() == seen.top()) return now;
            seen = now;
        }
        return seen;
    }

    public boolean isActionVisible(String action) {
        for (Node n : byIdPattern(snapshot(), ACTION_IDS)) {
            if (n.desc().trim().equals(action)) return true;
        }
        return false;
    }

    // A tap on a card that is still sliding open lands on the card and closes it, so the tap waits for the button to
    // stop moving; a tap that closed the card anyway swipes it open again before the second try.
    public void clickAction(String action) {
        By opened = switch (action) {
            case "Cancel" -> CANCEL_TITLE;
            case "Reschedule" -> Locators.descriptionStartingWith("Production Plan Reschedule");
            case "Edit" -> Locators.description("Edit Production Plan");
            default -> throw new IllegalArgumentException("No screen is known for the \"" + action + "\" action");
        };
        for (int tap = 0; tap < 2; tap++) {
            Node button = settledAction(action);
            if (button == null && tap > 0 && swiped != null) {
                swipeCard(swiped);
                button = settledAction(action);
            }
            if (button == null) throw new NoSuchElementException("No \"" + action + "\" action is shown. On screen: " + visibleMessages());
            tapAtRealistic(button.left() + 10, button.midY());
            if (elementUtils.waitForPresence(opened, 8)) return;
        }
        throw new IllegalStateException("\"" + action + "\" opened nothing. On screen: " + visibleMessages());
    }

    private Node settledAction(String action) {
        Node previous = null;
        for (int read = 0; read < 4; read++) {
            Node button = null;
            for (Node n : byIdPattern(snapshot(), ACTION_IDS)) if (n.desc().trim().equals(action)) button = n;
            if (button == null || (previous != null && button.left() == previous.left() && button.top() == previous.top())) return button;
            previous = button;
        }
        return previous;
    }

    public void clickListBack() {
        if (!tapUntilOpens(LIST_BACK, FAB, "the machine view")) {
            throw new IllegalStateException("The list back arrow did not return to the machine view. On screen: " + visibleMessages());
        }
    }

    // ═══════════════════════════════════════════════════════
    //  CANCEL RECORD POPUP
    // ═══════════════════════════════════════════════════════

    public boolean isCancelPopupShown() { return elementUtils.waitForPresence(CANCEL_TITLE, 8); }

    public String cancelPopupNumber() {
        for (Node n : snapshot()) if (n.desc().trim().matches("#JS\\w+")) return n.desc().trim();
        return "";
    }

    public void typeCancelReason(String reason) {
        typeInto(CANCEL_REASON, "Reason to Cancel", reason);
        closeKeyboardIfShown();
    }

    public void confirmCancel() {
        tapRequired(CANCEL_CONFIRM, "\"Yes, Cancel\"");
        lastMessages = messagesUntil(10, () -> !elementUtils.isPresent(CANCEL_TITLE));
        if (elementUtils.isPresent(CANCEL_TITLE)) throw new IllegalStateException("The Cancel Record popup stayed open. Messages: " + lastMessages);
    }

    public Set<String> lastMessages() { return lastMessages; }

    // ═══════════════════════════════════════════════════════
    //  VIEW PRODUCTION PLAN
    // ═══════════════════════════════════════════════════════

    public boolean isViewDisplayed() {
        return elementUtils.waitForPresence(VIEW_TITLE, 15) && elementUtils.waitForPresence(VIEW_MACHINE, 20);
    }

    public String viewNumber() {
        scrollToTop();
        for (Node n : snapshot()) if (n.desc().trim().matches("#JS\\w+")) return n.desc().trim();
        return "";
    }

    public String viewMachine() {
        String[] shown = {""};
        elementUtils.waitUntilTrue("machine name on the view", 10, () -> {
            Node n = byId(snapshot(), "addNewPlan_machineDropdown");
            String[] lines = n == null ? new String[0] : n.desc().split("\n");
            shown[0] = lines.length > 1 ? lines[1].trim() : "";
            return !shown[0].isEmpty();
        });
        return shown[0];
    }

    private Node viewDateNode(String label) {
        String id = label.equals("Schedule Start Date") ? "addNewPlan_scheduleStartDateField" : "addNewPlan_scheduleEndDateField";
        reveal(Locators.id(id), 6);
        Node n = byId(snapshot(), id);
        if (n == null) throw new NoSuchElementException("No " + label + " on the view");
        return n;
    }

    public String viewDate(String label) { return viewDateNode(label).text().trim(); }

    public boolean isViewDateChangeable(String label) { return viewDateNode(label).enabled() || viewDateNode(label).clickable(); }

    public boolean hasDownloadAndShare() { return elementUtils.isPresent(VIEW_DOWNLOAD) && elementUtils.isPresent(VIEW_SHARE); }

    public String viewDurationNote() {
        reveal(Locators.descriptionStartingWith("Allocated duration"), 6);
        List<Node> nodes = snapshot();
        Node label = byDesc(nodes, "Allocated duration is");
        if (label == null) return "";
        List<Node> row = new ArrayList<>();
        for (Node n : nodes) if (!n.desc().isBlank() && Math.abs(n.midY() - label.midY()) < 12 && n.left() >= label.left()) row.add(n);
        row.sort(Comparator.comparingInt(Node::left));
        StringBuilder text = new StringBuilder();
        for (Node n : row) text.append(n.desc());
        return text.toString().trim();
    }

    public String viewProductsCount() {
        reveal(Locators.description("Products"), 6);
        List<Node> nodes = snapshot();
        return countRightOf(nodes, byDesc(nodes, "Products"));
    }

    private Node viewProductBlock(String product) {
        By by = Locators.descriptionStartingWith(product + "\n");
        if (!reveal(by, 10)) return null;
        for (Node n : snapshot()) if (n.desc().startsWith(product + "\n") && n.desc().contains("Raw Materials")) return n;
        return null;
    }

    public String viewTarget(String product) {
        for (int drag = 0; drag < 4; drag++) {
            Node block = viewProductBlock(product);
            if (block == null) throw new NoSuchElementException("The view lists no product \"" + product + "\". On screen: " + visibleMessages());
            for (Node n : byIdPattern(snapshot(), "addNewPlan_targetQuantityField_\\d+")) {
                if (n.top() >= block.top() && n.bottom() <= block.bottom()) return n.text().trim();
            }
            gutterDrag(0.65, 0.45);
        }
        throw new NoSuchElementException("No Target Quantity inside \"" + product + "\" on the view. On screen: " + visibleMessages());
    }

    public String viewRawMaterialsCount(String product) {
        Node block = viewProductBlock(product);
        if (block == null) throw new NoSuchElementException("The view lists no product \"" + product + "\"");
        String[] lines = block.desc().split("\n");
        for (int i = 0; i < lines.length - 1; i++) if (lines[i].trim().equals("Raw Materials")) return lines[i + 1].trim();
        return "";
    }

    public List<String[]> viewRawMaterialRows(String rawMaterial) {
        List<String[]> rows = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        scrollToTop();
        String before = "";
        for (int i = 0; i < 10; i++) {
            List<Node> nodes = i == 0 ? snapshot() : lookAfterDrag(before);
            Node block = null;
            for (Node n : nodes) if (n.desc().startsWith(rawMaterial + " (") || n.desc().startsWith(rawMaterial + "\n")) block = n;
            if (block != null) {
                for (Node serial : byIdPattern(nodes, "addNewPlan_rmSerialNoField_\\d+_\\d+_\\d+")) {
                    if (serial.top() < block.top() || serial.bottom() > block.bottom() || !seen.add(serial.id())) continue;
                    Node quantity = byId(nodes, serial.id().replace("rmSerialNoField", "rmQuantityField"));
                    rows.add(new String[] {serial.text().trim(), quantity == null ? "" : quantity.text().trim()});
                }
            }
            String now = position(nodes);
            if (now.equals(before)) break;
            before = now;
            gutterDrag(0.70, 0.45);
        }
        return rows;
    }

    public boolean viewShowsPdfFor(String rawMaterial) {
        reveal(Locators.descriptionStartingWith(rawMaterial), 10);
        return !byIdPattern(snapshot(), "addNewPlan_(rm)?[vV]iewPdfBtn_.*").isEmpty();
    }

    public boolean viewContainsText(String text) {
        scrollToTop();
        String before = "";
        for (int i = 0; i < 10; i++) {
            List<Node> nodes = i == 0 ? snapshot() : lookAfterDrag(before);
            if (anyDescContains(nodes, text)) return true;
            String now = position(nodes);
            if (now.equals(before)) return false;
            before = now;
            gutterDrag(0.70, 0.45);
        }
        return false;
    }

    public void clickViewBack() {
        tapRequired(Locators.BACK_BUTTON, "the view back arrow");
        if (!elementUtils.waitUntilTrue("view closed", 10, () -> !elementUtils.isPresent(VIEW_TITLE))) throw new IllegalStateException("Not done: " + "view closed" + ". On screen: " + visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  TEMPLATE, COMPLETED AND CANCELLED LISTS
    // ═══════════════════════════════════════════════════════

    public boolean isTemplateListDisplayed() {
        return elementUtils.waitForPresence(TEMPLATE_ADD, 15)
                && elementUtils.waitUntilTrue("template list loaded", 15, () -> listHeader("Template") != null);
    }

    public int templateCount() {
        Node header = listHeader("Template");
        if (header == null) throw new NoSuchElementException("No Template list header");
        return Integer.parseInt(header.desc().split("\n")[1].trim());
    }

    public boolean templateListShows(String name) {
        elementUtils.waitUntilTrue("templates loaded", 10, () -> anyDescContains(snapshot(), name) || elementUtils.isPresent(Locators.NO_RESULTS));
        return viewContainsText(name);
    }

    public String listText(String text) { return isTextShown(text, 8) ? text : ""; }

    // ═══════════════════════════════════════════════════════
    //  DASHBOARD PLAN TAB
    // ═══════════════════════════════════════════════════════

    public String planDashboardTitle() {
        elementUtils.waitForPresence(PLAN_DASHBOARD_ADD, 20);
        for (Node n : snapshot()) if (n.desc().startsWith("Production Plan\n") && n.id().isEmpty()) return n.desc().split("\n")[0].trim();
        return "";
    }

    public void clickPlanDashboardAdd() {
        if (!tapUntilOpens(PLAN_DASHBOARD_ADD, FORM_SUBMIT, "the Add Production Plan form")) {
            throw new IllegalStateException("The Plan dashboard \"+\" did not open the form. On screen: " + visibleMessages());
        }
    }

    // ═══════════════════════════════════════════════════════
    //  THE 10-PLAN LIMIT
    // ═══════════════════════════════════════════════════════

    public String oldestLedgerNewPlan(List<Card> cards) {
        for (Card c : cards) if (c.status().equals("New") && ProductionPlanLedger.contains(c.number())) return c.number();
        return null;
    }

    public String lowestPriorityLedgerNewPlan(List<Card> cards) {
        String last = null;
        for (Card c : cards) if (c.status().equals("New") && ProductionPlanLedger.contains(c.number())) last = c.number();
        return last;
    }

    public void cancelPlan(String number, String reason) {
        if (!ProductionPlanLedger.contains(number)) {
            throw new IllegalStateException("Plan " + number + " was not created by automation - it is never cancelled by a test");
        }
        swipeCard(number);
        clickAction("Cancel");
        if (!number.equals(cancelPopupNumber())) throw new IllegalStateException("The Cancel Record popup is for " + cancelPopupNumber() + ", not " + number);
        typeCancelReason(reason);
        confirmCancel();
        ProductionPlanLedger.forget(number);
    }

    /**
     * At the 10-open-plan cap with On Hold plans the automation left (a journey that stopped after Exit Production leaves
     * its job sheet On Hold; run 71, 2026-11-18: 9 On Hold + 1 In Progress), the oldest of them - only plans in the
     * automation's ledger - are completed (Complete Record, as the journey's own end does) until 3 slots are free.
     */
    private void completeLedgerOnHoldPlansAtTheCap() {
        scrollToSection();
        int open = cellCount("New") + cellCount("In Progress") + cellCount("On Hold");
        if (open < ProductionPlanTestData.PLAN_LIMIT || cellCount("On Hold") == 0) return;
        clickCell("On Hold");
        java.util.Set<String> onHold = new LinkedHashSet<>();
        for (Card c : cards()) onHold.add(c.number());
        clickListBack();
        List<String> ours = new ArrayList<>();
        for (String number : ProductionPlanLedger.entries().keySet()) if (onHold.contains(number)) ours.add(number);
        System.out.println("[App] " + open + " open plans (the cap is " + ProductionPlanTestData.PLAN_LIMIT + "); automation's On Hold plans, oldest first: " + ours);
        for (int i = 0; i < ours.size() && open > ProductionPlanTestData.PLAN_LIMIT - 3; i++, open--) {
            String number = ours.get(i);
            openCompleteRecord(number.replaceFirst("^#", ""));
            typeCompletionReason("Completed by automation to free a slot");
            confirmComplete();
            ProductionPlanLedger.forget(number);
            System.out.println("[App] completed " + number + " to free a slot under the plan cap");
            if (elementUtils.isPresent(LIST_BACK)) clickListBack();
        }
    }

    public List<Card> roomForNewPlan() {
        completeLedgerOnHoldPlansAtTheCap();
        clickCell("New");
        List<Card> cards = cards();
        if (cards.size() >= ProductionPlanTestData.PLAN_LIMIT) {
            if (oldestLedgerNewPlan(cards) == null) {
                throw new IllegalStateException("The machine has " + cards.size() + " plans and none is a New plan automation created: " + cards);
            }
            while (cards.size() > ProductionPlanTestData.PLAN_LIMIT - 3 && oldestLedgerNewPlan(cards) != null) {
                cancelPlan(oldestLedgerNewPlan(cards), "Cancelled by automation to free a slot");
                cards = cards();
            }
        }
        clickListBack();
        return cards;
    }

    public void ensureBelowLimit() {
        scrollToSection();
        int open = cellCount("New") + cellCount("In Progress") + cellCount("On Hold");
        if (open >= ProductionPlanTestData.PLAN_LIMIT) roomForNewPlan();
    }

    public String createQuickPlan(ProductionPlanCreatePage form, int slot) {
        clickCell("New");
        Set<String> before = new LinkedHashSet<>();
        for (Card c : cards()) before.add(c.number());
        clickListBack();
        String plan = saveQuickPlanAndOpenNewList(form, slot, before);
        clickListBack();
        return plan;
    }

    /** A job sheet the HMI production flow runs on: number, product, and the raw material serial it was given (or ""). */
    public record HmiJobSheet(String number, String product, String serial) {
    }

    /**
     * Creates the run's own job sheet for the HMI flow (user, 2026-11-11: nothing hard-coded): scheduled from now, the
     * first product the product sheet offers that the form accepts, a target, and a raw material serial when the
     * product has raw materials. Recorded in the automation ledger so a later run may cancel it at the 10-plan cap.
     */
    private static final java.nio.file.Path HMI_JOB_SHEET = java.nio.file.Paths.get("target", "hmi-job-sheet.properties");
    private static final List<String> OPEN_CELLS = List.of("New", "In Progress", "On Hold");

    /**
     * The job sheet an earlier run created for the HMI flow (target/hmi-job-sheet.properties), or null. Whether it is
     * still open is checked on the HMI, which lists the machine's open job sheets (user, 2026-11-12: opening the app's
     * plan lists to check it took too long).
     */
    public static HmiJobSheet savedHmiJobSheet() {
        return savedHmiJobSheet(HMI_JOB_SHEET);
    }

    /** The second job sheet of the HMI journey (its Switch Job), kept apart from the first: target/hmi-job-sheet-2.properties. */
    private static final java.nio.file.Path HMI_SECOND_JOB_SHEET = java.nio.file.Paths.get("target", "hmi-job-sheet-2.properties");

    public static HmiJobSheet savedSecondHmiJobSheet() {
        return savedHmiJobSheet(HMI_SECOND_JOB_SHEET);
    }

    private static HmiJobSheet savedHmiJobSheet(java.nio.file.Path file) {
        if (!java.nio.file.Files.exists(file)) return null;
        java.util.Properties saved = new java.util.Properties();
        try (java.io.Reader in = java.nio.file.Files.newBufferedReader(file)) {
            saved.load(in);
        } catch (java.io.IOException e) {
            return null;
        }
        String number = saved.getProperty("number", "");
        return number.isEmpty() ? null : new HmiJobSheet(number, saved.getProperty("product", ""), saved.getProperty("serial", ""));
    }

    private static void saveHmiJobSheet(HmiJobSheet sheet, java.nio.file.Path file) {
        java.util.Properties out = new java.util.Properties();
        out.setProperty("number", sheet.number());
        out.setProperty("product", sheet.product());
        out.setProperty("serial", sheet.serial());
        try {
            java.nio.file.Files.createDirectories(file.getParent());
            try (java.io.Writer w = java.nio.file.Files.newBufferedWriter(file)) {
                out.store(w, "The job sheet the HMI production flow runs on (created by automation)");
            }
        } catch (java.io.IOException e) {
            System.out.println("[Data] could not remember the job sheet " + sheet.number() + ": " + e.getMessage());
        }
    }

    public HmiJobSheet createHmiJobSheet(ProductionPlanCreatePage form, String serial) {
        return createHmiJobSheet(form, serial, HMI_JOB_SHEET);
    }

    /**
     * The journey's second job sheet, for its Switch Job (user, 2026-11-12: a different job sheet; the same or another
     * product): the same first product the form offers, so the setup on it asks for the same raw material, scraps and
     * rejection reasons as the first one.
     */
    public HmiJobSheet createSecondHmiJobSheet(ProductionPlanCreatePage form, String serial) {
        return createHmiJobSheet(form, serial, HMI_SECOND_JOB_SHEET);
    }

    private HmiJobSheet createHmiJobSheet(ProductionPlanCreatePage form, String serial, java.nio.file.Path file) {
        roomForNewPlan();
        clickCell("New");
        Set<String> before = new LinkedHashSet<>();
        for (Card c : cards()) before.add(c.number());
        clickListBack();
        clickSectionAdd();
        LocalDateTime start = LocalDateTime.now().plusMinutes(5);
        form.pickDateTime("Schedule Start Date *", start);
        form.pickDateTime("Schedule End Date *", start.plusDays(7));
        String instruction = ProductionPlanTestData.newInstruction();
        form.typeField("Instruction", instruction);
        form.openProductSheet();
        List<String> offered = form.sheetProducts();
        if (offered.isEmpty()) throw new IllegalStateException("The plan form's product sheet offers no product for this machine");
        String product = offered.get(0);
        form.tickProduct(product);
        form.submitProductSheet();
        form.typeTarget(product, "1000");
        String usedSerial = "";
        if (form.offersRawMaterials(product)) {
            form.openRawMaterialSheet(product);
            form.tickFirstRawMaterial();
            form.submitRawMaterialSheet();
            form.fillEveryRawMaterial(product, serial, "100");
            usedSerial = serial + "-0-0";
        }
        form.submit();
        if (!form.isFormClosed(15)) throw new IllegalStateException("The HMI job sheet was not saved. Messages: " + form.lastMessages());
        scrollToSection();
        clickCell("New");
        List<String> added = new ArrayList<>(cardNumbers());
        added.removeAll(before);
        clickListBack();
        if (added.size() != 1) throw new IllegalStateException("Expected one new plan after saving the HMI job sheet, found " + added);
        ProductionPlanLedger.record(added.get(0), instruction);
        HmiJobSheet sheet = new HmiJobSheet(added.get(0).replaceFirst("^#", ""), product, usedSerial);
        saveHmiJobSheet(sheet, file);
        return sheet;
    }

    /**
     * The HMI journey's one job sheet (user, 2026-11-17: "create new jobsheet before starting hmi then reuse the same job
     * sheet for this full end to end scenario", then complete it; Switch Job moves to its second product): two products,
     * the first two the product sheet offers, each with a target, a raw material serial when it has raw materials, and
     * every Control Plan check with a reminder on ("create a jobsheet with all control plan with remainders").
     */
    public record HmiJourneyJobSheet(String number, String product, String serial, String secondProduct, String secondSerial) {
    }

    /** The plan Control Plan checks that carry a reminder (Pieces / Running Time) and a stop at a limit. */
    public static final List<String> REMINDER_CHECKS = List.of("In-Process Quality Check", "Rejection Entry", "Scrap Entry");
    private static final String REMIND_AT = "Remind At (Pcs)";
    private static final String LIMIT = "Limit (Pcs)";


    public HmiJourneyJobSheet createHmiJourneyJobSheet(ProductionPlanCreatePage form, String serial) {
        return createHmiJourneyJobSheet(form, serial, true);
    }

    /**
     * As above; with everyCheckListed false a check the machine's Control Plan has switched off (so the plan's Control
     * Plan does not list it) is left out instead of failing - the downtime scenarios switch every check off first.
     */
    public HmiJourneyJobSheet createHmiJourneyJobSheet(ProductionPlanCreatePage form, String serial, boolean everyCheckListed) {
        roomForNewPlan();
        clickCell("New");
        Set<String> before = new LinkedHashSet<>();
        for (Card c : cards()) before.add(c.number());
        clickListBack();
        clickSectionAdd();
        LocalDateTime start = LocalDateTime.now().plusMinutes(5);
        form.pickDateTime("Schedule Start Date *", start);
        form.pickDateTime("Schedule End Date *", start.plusDays(7));
        String instruction = ProductionPlanTestData.newInstruction();
        form.typeField("Instruction", instruction);
        form.openProductSheet();
        List<String> offered = form.sheetProducts();
        if (offered.size() < 2) {
            throw new IllegalStateException("The plan form's product sheet offers " + offered + " for this machine; the journey's job sheet needs two products (the second for the Switch Job)");
        }
        List<String> products = List.of(offered.get(0), offered.get(1));
        for (String product : products) form.tickProduct(product);
        form.submitProductSheet();
        List<String> serials = new ArrayList<>();
        for (int i = 0; i < products.size(); i++) {
            String product = products.get(i);
            form.typeTarget(product, "1000");
            String used = "";
            if (form.offersRawMaterials(product)) {
                String prefix = serial + (i == 0 ? "" : "B");
                form.openRawMaterialSheet(product);
                form.tickFirstRawMaterial();
                form.submitRawMaterialSheet();
                form.fillEveryRawMaterial(product, prefix, "100");
                used = prefix + "-0-0";
            }
            serials.add(used);
            everyControlPlanReminder(product, everyCheckListed);
        }
        form.submit();
        if (!form.isFormClosed(15)) throw new IllegalStateException("The HMI journey's job sheet was not saved. Messages: " + form.lastMessages());
        scrollToSection();
        clickCell("New");
        List<String> added = new ArrayList<>(cardNumbers());
        added.removeAll(before);
        clickListBack();
        if (added.size() != 1) throw new IllegalStateException("Expected one new plan after saving the HMI journey's job sheet, found " + added);
        ProductionPlanLedger.record(added.get(0), instruction);
        return new HmiJourneyJobSheet(added.get(0).replaceFirst("^#", ""), products.get(0), serials.get(0), products.get(1), serials.get(1));
    }

    /**
     * The product's Control Plan (Reminder) in the plan form: every check with a reminder on, reminding in pieces and
     * stopping the machine at a limit, In-Process Quality Check asking for evidence. Values the product already brings
     * (its Product & PPP or the machine's Control Plan) are kept; an empty reminder gets 10 pcs, an empty limit twice the
     * reminder (the limit must be above it).
     */
    /**
     * One pass down the screen (user, 2026-11-17: no scrolling back and forth): the checks come in screen order -
     * Approvals' In-Process Quality Check, then Entries' Rejection Entry and Scrap Entry - and inside a check its header
     * (on/off), its reminder chips, the reminder field and the evidence switch follow each other downwards, so each is
     * reached by dragging down only. Done is pinned to the bottom of the screen.
     */
    private void everyControlPlanReminder(String product, boolean everyCheckListed) {
        ProductionPlanControlPlanPage cp = new ProductionPlanControlPlanPage(driver);
        cp.open(product);
        List<String> done = new ArrayList<>();
        for (String check : REMINDER_CHECKS) {
            int dragsBefore = cp.drags();
            long startedAt = System.currentTimeMillis();
            if (!cp.revealCheckBelow(check)) {
                if (!everyCheckListed) {
                    done.add(check + " not listed (off in the machine's Control Plan)");
                    continue;
                }
                throw new IllegalStateException("The plan's Control Plan of " + product + " does not list \"" + check
                        + "\" (is it switched off in the machine's Control Plan?). On screen: " + visibleMessages());
            }
            boolean switchedOn = !cp.isCheckOn(check);
            if (switchedOn) cp.switchCheck(check, true);
            cp.expand(check);
            // every part of the check on (user, 2026-11-17: "if not enabled you should enable"), going down its content:
            // a Pieces reminder (a Running Time one - 20*20 Products' IPQC - or none is changed to Pieces, as Stop Machine
            // at Limit needs a pieces limit), Stop Machine at Limit on with a limit above the reminder, and for In-Process
            // Quality Check, Evidence Required on. The chips toggle - tapping the selected one deselects it (run 31) -
            // so Pieces is tapped only when the reminder is not already in pieces.
            String remind = cp.hasNoReminder(check) ? "" : cp.fieldValue(check, REMIND_AT);
            String was = remind.isEmpty() ? "none" : remind;
            if (!remind.matches("\\d+")) {
                cp.chooseReminder(check, "Pieces");
                remind = cp.fieldValue(check, REMIND_AT);
                if (!remind.matches("\\d+")) {
                    cp.typeField(check, REMIND_AT, "10");
                    remind = cp.fieldValue(check, REMIND_AT);
                }
                if (!remind.matches("\\d+")) {
                    throw new IllegalStateException("The plan's Control Plan of " + product + ": \"" + check + "\" Remind At (Pcs) reads \"" + remind
                            + "\" after choosing Pieces at 10. On screen: " + visibleMessages());
                }
            }
            boolean stopSwitched = !cp.isSwitchOn(check, "Stop Machine at Limit");
            if (stopSwitched) cp.setSwitch(check, "Stop Machine at Limit", true);
            String limit = cp.fieldValue(check, LIMIT);
            if (!limit.matches("\\d+") || Long.parseLong(limit) <= Long.parseLong(remind)) {
                cp.typeField(check, LIMIT, String.valueOf(Long.parseLong(remind) * 2));
                limit = cp.fieldValue(check, LIMIT);
            }
            if (!limit.matches("\\d+") || Long.parseLong(limit) <= Long.parseLong(remind)) {
                throw new IllegalStateException("The plan's Control Plan of " + product + ": \"" + check + "\" Limit (Pcs) reads \"" + limit
                        + "\", not above its reminder " + remind + ". On screen: " + visibleMessages());
            }
            boolean evidence = check.equals("In-Process Quality Check") && !cp.isSwitchOn(check, "Evidence Required");
            if (evidence) cp.setSwitch(check, "Evidence Required", true);
            done.add(check + (switchedOn ? " switched on" : " on") + ", reminder " + remind + " pcs (was " + was + "), stop at "
                    + limit + " pcs" + (stopSwitched ? " (switched on)" : "") + (evidence ? ", evidence switched on" : ""));
            // how the pass moved: drags for this check (reaching its header, its chips, its evidence switch) and its time
            System.out.println("[Control Plan] " + product + " / " + check + ": " + (cp.drags() - dragsBefore) + " drag(s), "
                    + (System.currentTimeMillis() - startedAt) / 100 / 10.0 + " s - " + done.get(done.size() - 1));
        }
        System.out.println("[Data] " + product + "'s Control Plan in the journey's job sheet: " + done);
        cp.clickDone();
    }

    // ═══════════════════════════════════════════════════════
    //  COMPLETE RECORD (an On Hold plan's "Completed" action) AND THE COMPLETED LIST
    // ═══════════════════════════════════════════════════════

    private static final By COMPLETE_REASON = Locators.id("completedJob_reasonField");
    private static final By COMPLETE_CONFIRM = Locators.id("completedJob_confirmProceedBtn");

    /** A product of the Complete Record popup: its "Produced Count : N" and the Approved Count field's value. */
    public record CompleteRecordProduct(String product, String produced, String approved) {
    }

    /** A card of the Completed list: "#JS.. | 9.1% | machine | start | Job Start | end | Job End | duration | Job Duration". */
    public record CompletedCard(String number, String share, String machine, String start, String end, String duration) {
    }

    /**
     * Opens the Complete Record popup of an On Hold plan (2026-11-17, qa.67): the machine's On Hold list, the plan's card
     * swiped left, its only action "Completed". The popup's content comes after its title (a spinner first): ready once
     * its reason field is there.
     */
    public void openCompleteRecord(String number) {
        revealCell("On Hold");
        if (!tapUntilOpens(Locators.id(cellId("On Hold")), LIST_BACK, "the \"On Hold\" list")) {
            throw new IllegalStateException("The \"On Hold\" cell opened no list. On screen: " + visibleMessages());
        }
        waitForList();
        swipeCard("#" + number);
        Node completed = settledAction("Completed");
        if (completed == null) throw new NoSuchElementException("Swiping " + number + " showed no \"Completed\" action. On screen: " + visibleMessages());
        tapAtRealistic(completed.left() + 10, completed.midY());
        if (!elementUtils.waitForPresence(COMPLETE_REASON, 20)) {
            throw new IllegalStateException("\"Completed\" on " + number + " opened no Complete Record with a reason field. On screen: " + visibleMessages());
        }
    }

    /** The Complete Record popup's own lines (title, plan number, question, instruction), top to bottom. */
    public List<String> completeRecordLines() {
        List<String> lines = new ArrayList<>();
        for (Node n : snapshot()) {
            String d = n.desc().trim();
            if (d.equals("Complete Record") || d.matches("#JS\\w+") || d.startsWith("Are you sure") || d.startsWith("Please provide")) lines.add(d);
        }
        return lines;
    }

    /** Each product of the popup: the line above its "Produced Count : N" is its name, its Approved Count field below. */
    public List<CompleteRecordProduct> completeRecordProducts() {
        List<Node> nodes = snapshot();
        List<CompleteRecordProduct> products = new ArrayList<>();
        int i = 0;
        for (int k = 0; k < nodes.size(); k++) {
            Node n = nodes.get(k);
            if (!n.desc().startsWith("Produced Count")) continue;
            String name = "";
            for (int j = k - 1; j >= 0 && name.isEmpty(); j--) {
                String d = nodes.get(j).desc().trim();
                if (!d.isEmpty() && !d.equals("*") && !d.equals("Approved Count")) name = d;
            }
            Node field = byId(nodes, "completedJob_approvedCountField_" + i);
            products.add(new CompleteRecordProduct(name, n.desc().replaceFirst("^Produced Count\\s*:\\s*", "").trim(), field == null ? "" : field.text().trim()));
            i++;
        }
        return products;
    }

    public void typeCompletionReason(String reason) {
        typeInto(COMPLETE_REASON, "Reason for completion", reason);
        closeKeyboardIfShown();
    }

    public void confirmComplete() {
        tapRequired(COMPLETE_CONFIRM, "\"Yes, Proceed\"");
        lastMessages = messagesUntil(15, () -> !elementUtils.isPresent(COMPLETE_CONFIRM));
        if (elementUtils.isPresent(COMPLETE_CONFIRM)) throw new IllegalStateException("The Complete Record popup stayed open. Messages: " + lastMessages + ". On screen: " + visibleMessages());
    }

    /** The plan's card on the Completed list (the list's default range is the current day), read and left; null if absent. */
    public CompletedCard completedCard(String number) {
        clickCell("Completed");
        waitForList();
        Node card = null;
        String before = "";
        for (int i = 0; i < 12 && card == null; i++) {
            List<Node> nodes = i == 0 ? snapshot() : lookAfterDrag(before);
            for (Node n : nodes) if (n.desc().startsWith("#" + number + "\n")) card = n;
            if (card != null || byDesc(nodes, "End Of List") != null) break;
            String now = position(nodes);
            if (now.equals(before)) break;
            before = now;
            gutterDrag(0.70, 0.40);
        }
        clickListBack();
        if (card == null) return null;
        String[] l = card.desc().split("\n");
        if (l.length < 9) throw new IllegalStateException("A Completed card of an unknown form: " + card.desc().replace('\n', '|'));
        return new CompletedCard(l[0].trim(), l[1].trim(), l[2].trim(), l[3].trim(), l[5].trim(), l[7].trim());
    }

    public String saveQuickPlanAndOpenNewList(ProductionPlanCreatePage form, int slot, Set<String> before) {
        clickSectionAdd();
        LocalDateTime start = LocalDateTime.now().plusDays(2).withHour(6).withMinute(0).plusMinutes(slot * 5L);
        form.pickDateTime("Schedule Start Date *", start);
        form.pickDateTime("Schedule End Date *", start.plusHours(1));
        String instruction = ProductionPlanTestData.newInstruction();
        form.typeField("Instruction", instruction);
        form.openProductSheet();
        form.tickProduct("10*10 Products");
        form.submitProductSheet();
        form.submit();
        if (!form.isFormClosed(10)) throw new IllegalStateException("A precondition plan was not saved. Messages: " + form.lastMessages());
        scrollToSection();
        clickCell("New");
        List<String> added = new ArrayList<>(cardNumbers());
        added.removeAll(before);
        if (added.size() != 1) throw new IllegalStateException("Expected one new plan, found " + added);
        ProductionPlanLedger.record(added.get(0), instruction);
        return added.get(0);
    }
}
