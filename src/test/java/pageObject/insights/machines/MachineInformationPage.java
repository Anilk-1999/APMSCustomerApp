package pageObject.insights.machines;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;

import io.appium.java_client.android.AndroidDriver;
import utilities.Locators;
import utilities.ScreenSnapshot.Node;

/**
 * Insights > Machines > a machine > Information (M2): the machine's live status card and its menu (⋮).
 * The status card is one merged description: "[Action Required\n<n>\n]#<GID>\n/ <last sync>\n<status since>\n<status>\n
 * <duration>[\n<shift line>\n<shift progress %>][\n<label> Reason :\n<reason>]". The operator, the team chip ("<team>\n
 * <present>/<members>") and the product are separate tiles that exist only while someone is signed in.
 * The screen does not update by itself: {@link #refresh()} pulls it down.
 */
public class MachineInformationPage extends ProductionPlanBasePage {

    private static final String MORE = "machine2Page_moreMenuBtn";
    private static final String MENU_ITEM = "machine2Page_menuItem_\\d+";
    private static final String OPERATOR_TILE = "machine2Page_operatorTile";
    private static final String TEAM_CHIP = "machine2Page_teamChip";
    private static final String PRODUCT_TILE = "machine2Page_productApprovalTile";
    private static final Pattern GID_LINE = Pattern.compile("#[A-Z]{3}\\d{4}");
    /** "Log Off Reason :" with the reason on the next line, or "Tentative Reason : Air Compressor" on one line. */
    private static final Pattern REASON_LABEL = Pattern.compile("(.+?) Reason :\\s*(.*)");

    public record StatusCard(String gid, String lastSync, String since, String status, String duration, String shift,
                             String reasonLabel, String reason) {
    }

    public record TeamChip(String team, int present, int members) {
    }

    public MachineInformationPage(AndroidDriver driver) {
        super(driver);
    }

    public boolean isOpen(int secs) {
        return elementUtils.waitForPresence(Locators.id(MORE), secs);
    }

    /** One look, no waiting: is the machine view (its ⋮) on screen right now. */
    public boolean isShown() {
        return elementUtils.isPresent(Locators.id(MORE)) && !elementUtils.isPresent(Locators.description("Check Approval"));
    }

    // ═══════════════════════════════════════════════════════
    //  STATUS CARD
    // ═══════════════════════════════════════════════════════

    /**
     * Fresh data from the server: back to the Machines list and the machine opened again (user, 2026-11-18: "instead of
     * refresh go back and navigate machine information screen"). The pull to refresh needed the view at its very top
     * and did not reload at all on runs 52-55 - the status card kept "Waiting 2m 1s" from 09:31 for 5 minutes.
     */
    public void refresh() {
        reopen();
    }

    /** The machine view opened again; returns its page source. */
    private List<Node> reload() {
        reopen();
        return snapshot();
    }

    /** Leaves the machine view with its own back arrow and opens it again from the Machines list: a fresh load. */
    private void reopen() {
        pageObject.insights.InsightsNavigationPage navigation = new pageObject.insights.InsightsNavigationPage(driver);
        String machine = navigation.machineViewTitle();
        tapRequired(Locators.id("machine2Page_backBtn"), "the machine view's back arrow");
        navigation.openMachineCard(machine);
        if (!elementUtils.waitUntilTrue("the machine view opened again", 20, () -> statusCardDesc(snapshot()) != null)) {
            throw new IllegalStateException("Customer app: the machine view of " + machine + " did not open again. On screen: " + visibleMessages());
        }
    }

    /**
     * The status card's text, or null when the card is not on screen. The card's text can sit on the scroll view's
     * node, which keeps it at every scroll position (2026-11-12, with the "Action Required" accordion on top: the view
     * at its bottom still "had" the card), so the card counts as on screen only with its own bookmark button.
     */
    private static String statusCardDesc(List<Node> nodes) {
        if (byId(nodes, "machine2Page_favoriteBtn") == null) return null;
        for (Node n : nodes) {
            for (String line : n.desc().split("\n")) {
                if (GID_LINE.matcher(line.trim()).matches()) return n.desc();
            }
        }
        return null;
    }

    public StatusCard statusCard() {
        return statusCard(snapshot());
    }

    /** The status card in a page source already read; the view is dragged to its top first when the card is not in it. */
    private StatusCard statusCard(List<Node> nodes) {
        String desc = statusCardDesc(nodes);
        if (desc == null) {
            scrollToTop(nodes);
            desc = statusCardDesc(snapshot());
        }
        if (desc == null) throw new IllegalStateException("Customer app machine view: no status card with the machine's GID. On screen: " + visibleMessages());
        List<String> lines = new ArrayList<>(Arrays.stream(desc.split("\n")).map(String::trim).toList());
        int gid = 0;
        while (gid < lines.size() && !GID_LINE.matcher(lines.get(gid)).matches()) gid++;
        List<String> rest = lines.subList(gid, lines.size());
        String shift = "", reasonLabel = "", reason = "";
        for (int i = 5; i < rest.size(); i++) {
            Matcher label = REASON_LABEL.matcher(rest.get(i));
            if (label.matches()) {
                reasonLabel = label.group(1);
                reason = !label.group(2).isEmpty() ? label.group(2) : i + 1 < rest.size() ? rest.get(i + 1) : "";
                break;
            }
            if (shift.isEmpty() && rest.get(i).contains("(")) shift = rest.get(i);
        }
        return new StatusCard(rest.get(0).substring(1), field(rest, 1).replaceFirst("^/\\s*", ""), field(rest, 2), field(rest, 3), field(rest, 4),
                shift, reasonLabel, reason);
    }

    private static String field(List<String> lines, int i) {
        return i < lines.size() ? lines.get(i) : "";
    }

    /**
     * Reopens the view until the card shows the status, or the time runs out; returns the last card read. The card is
     * read from the page source the reopened view was waited for with: one read per reload.
     */
    public StatusCard waitForStatus(String status, int secs) {
        StatusCard[] last = {statusCard()};
        elementUtils.waitUntilTrue("machine status " + status, secs, () -> {
            if (last[0].status().equals(status)) return true;
            last[0] = statusCard(reload());
            return last[0].status().equals(status);
        });
        return last[0];
    }

    /** The operator tile: name, rating and the time the operator signed in; empty when nobody is signed in. */
    public List<String> operatorTile() {
        Node tile = byId(snapshot(), OPERATOR_TILE);
        return tile == null ? List.of() : Arrays.stream(tile.desc().split("\n")).map(String::trim).toList();
    }

    public TeamChip teamChip() {
        Node chip = byId(snapshot(), TEAM_CHIP);
        if (chip == null) return null;
        String[] lines = chip.desc().split("\n");
        String[] counts = lines.length > 1 ? lines[1].trim().split("/") : new String[0];
        if (counts.length != 2) throw new IllegalStateException("Customer app team chip is not \"<team>\\n<present>/<members>\": " + chip.desc());
        return new TeamChip(lines[0].trim(), Integer.parseInt(counts[0].trim()), Integer.parseInt(counts[1].trim()));
    }

    public List<String> productTile() {
        Node tile = byId(snapshot(), PRODUCT_TILE);
        return tile == null ? List.of() : Arrays.stream(tile.desc().split("\n")).map(String::trim).toList();
    }

    // ═══════════════════════════════════════════════════════
    //  SCRAP AND REJECTION CARDS (below the status card)
    // ═══════════════════════════════════════════════════════

    /** One entry of the Scrap or Rejection list: "#<job sheet>\n<quantity unit>\n<product>\n<operator>\n<event>\n<time>". */
    public record EntryCard(String key, String jobSheet, String quantity, String product, String operator, String event, String time) {
        public String text() {
            return String.join(" | ", "#" + jobSheet, quantity, product, operator, event, time);
        }
    }

    /**
     * The Scrap ("Scrap") or Rejection ("Rejection") cards, newest first, keyed by their ids (m2Scrap_card_<uuid>). They
     * sit below the fold: the view is dragged down to them, read and dragged back to the top (where refresh() works).
     * The list is the one loaded when the view last refreshed.
     */
    public List<EntryCard> entryCards(String kind) {
        return entryCardsOfBoth().get(kind);
    }

    /**
     * The Scrap and the Rejection cards in one trip down the view (they are neighbours): the view is dragged until the
     * section after the Rejection list shows, both lists are read, and the view is dragged back to the top.
     */
    public Map<String, List<EntryCard>> entryCardsOfBoth() {
        return entryCardsOfBoth(true);
    }

    /**
     * As {@link #entryCardsOfBoth()}; with backToTop false the view stays near the lists, so a card can be opened next
     * ({@link #openEntryDetails} brings it into view).
     * The view is dragged down from the top 45% of the screen at a time and every Scrap and Rejection card is collected
     * by its id on the way, until the section after the lists (Machine Health Vitals, or one further down) shows. A drag
     * is shorter than the visible area, so no card row is skipped. The two list headers need not be on screen together:
     * with the "Action Required" accordion on top the window where both show is narrower than one drag (run 8,
     * 2026-11-12), and a busy view (a job running) publishes its tree up to a second after a drag.
     */
    public Map<String, List<EntryCard>> entryCardsOfBoth(boolean backToTop) {
        int w = screenSize().getWidth(), h = screenSize().getHeight();
        List<Node> nodes = snapshot();
        // a step left the view below the lists: back up only until the Scrap list's header shows (it went to the view's
        // top and all the way down again - 2026-11-17), then the lists are read going down
        for (int up = 0; up < 8 && !headerShown(nodes, SCRAP_HEADER) && pastTheLists(nodes); up++) {
            pointerDrag(w / 2, (int) (h * 0.40), (int) (h * 0.70));
            nodes = lookAfterDrag(position(nodes));
        }
        if (!headerShown(nodes, SCRAP_HEADER) && pastTheLists(nodes)) {
            scrollToTop(nodes);
            nodes = snapshot();
        }
        // From the top there is nothing to collect until the Scrap list's header or a card shows: 60% drags until then
        // (960 px, under the 1366 px visible, so the header cannot be passed unseen). Run 51 (2026-11-17) went down in
        // 30% drags all the way - 5 drags after every refresh while waiting for a new card.
        for (int drag = 0; drag < 8 && !headerShown(nodes, SCRAP_HEADER) && !headerShown(nodes, REJECTION_HEADER)
                && byIdPattern(nodes, "m2(Scrap|Rejection)_card_.+").isEmpty() && !pastTheLists(nodes); drag++) {
            pointerDrag(w / 2, (int) (h * 0.80), (int) (h * 0.20));
            nodes = lookAfterDrag(position(nodes));
        }
        Map<String, Map<String, EntryCard>> seen = new HashMap<>(Map.of("Scrap", new java.util.LinkedHashMap<>(), "Rejection", new java.util.LinkedHashMap<>()));
        java.util.Set<String> headers = new java.util.HashSet<>();
        collectEntryCards(nodes, seen, headers);
        // 30% of the screen per drag: a busy view can show a look from before the last drag, and even two drags then stay
        // shorter than the visible area (run 9, 2026-11-12: with 45% drags the Rejection header went past unseen)
        for (int drag = 0; drag < 14 && !pastTheLists(nodes); drag++) {
            pointerDrag(w / 2, (int) (h * 0.75), (int) (h * 0.45));
            nodes = lookAfterDrag(position(nodes));
            collectEntryCards(nodes, seen, headers);
        }
        // a list header still unseen went past between two looks: back up in small steps until both were seen
        for (int back = 0; back < 6 && !(headers.contains(SCRAP_HEADER) && headers.contains(REJECTION_HEADER)); back++) {
            pointerDrag(w / 2, (int) (h * 0.45), (int) (h * 0.75));
            nodes = lookAfterDrag(position(nodes));
            collectEntryCards(nodes, seen, headers);
        }
        if (!headers.contains(SCRAP_HEADER)) throw new IllegalStateException("Customer app machine view: no Scrap list (\"" + SCRAP_HEADER + "\") between the top and the sections after it. On screen: " + visibleMessages());
        if (!headers.contains(REJECTION_HEADER)) throw new IllegalStateException("Customer app machine view: no Rejection list (\"" + REJECTION_HEADER + "\") between the top and the sections after it. On screen: " + visibleMessages());
        Map<String, List<EntryCard>> both = new HashMap<>();
        both.put("Scrap", new ArrayList<>(seen.get("Scrap").values()));
        both.put("Rejection", new ArrayList<>(seen.get("Rejection").values()));
        if (backToTop) scrollToTop(nodes);
        return both;
    }

    /** Adds the Scrap and Rejection cards in this look (by id, left to right) and notes which list headers it shows. */
    private static void collectEntryCards(List<Node> nodes, Map<String, Map<String, EntryCard>> seen, java.util.Set<String> headers) {
        for (String header : List.of(SCRAP_HEADER, REJECTION_HEADER)) if (headerShown(nodes, header)) headers.add(header);
        for (String kind : List.of("Scrap", "Rejection")) {
            List<Node> cards = byIdPattern(nodes, "m2" + kind + "_card_.+");
            cards.sort(java.util.Comparator.comparingInt(Node::left));
            for (Node n : cards) seen.get(kind).putIfAbsent(n.id(), entryCard(kind, n));
        }
    }

    private static EntryCard entryCard(String kind, Node n) {
        String[] lines = n.desc().split("\n");
        if (lines.length < 6) throw new IllegalStateException("Customer app " + kind + " card " + n.id() + " is not job sheet/quantity/product/operator/event/time: " + n.desc());
        return new EntryCard(n.id(), lines[0].trim().replaceFirst("^#", ""), lines[1].trim(), lines[2].trim(), lines[3].trim(), lines[4].trim(), lines[5].trim());
    }

    /** The section after the Rejection list (Machine Health Vitals) or one further down (PPP, Production Plan) is on screen. */
    private static boolean pastTheLists(List<Node> nodes) {
        return headerShown(nodes, HEALTH_HEADER) || headerShown(nodes, "Part Process Parameters (PPP)") || !byIdPattern(nodes, "m2ProductionPlan_.+").isEmpty();
    }

    private static final String SCRAP_HEADER = "Summary of today's scrap";
    private static final String REJECTION_HEADER = "Summary of today's rejections";
    private static final String HEALTH_HEADER = "Summary of health vital";

    /** Drags the view back down to its top (the status card), where refresh() works. */
    public void scrollToTop() {
        scrollToTop(snapshot());
    }

    private void scrollToTop(List<Node> nodes) {
        int w = screenSize().getWidth(), h = screenSize().getHeight();
        for (int drag = 0; drag < 6 && statusCardDesc(nodes) == null; drag++) {
            pointerDrag(w / 2, (int) (h * 0.30), (int) (h * 0.85));
            nodes = lookAfterDrag(position(nodes));
        }
    }

    /**
     * A Scrap or Rejection card's "Scrap Details" / "Rejection Details" popup: the event, the job sheet, the product,
     * Operator, Team, Date & Time, the number of scraps / reasons, the total, then one row per scrap ("<name>", "<qty>")
     * or reason ("<name>", "<group>", "<qty>").
     */
    public record EntryDetails(String event, String status, String jobSheet, String product, String operator, String team, String time,
                               String count, String total, List<String> rows) {
    }

    /**
     * Taps the card, reads its details popup and closes it with its X. The cards were read on the way down to the
     * section after the lists, so a card not on screen is above: the view is dragged back up until it shows.
     */
    public EntryDetails openEntryDetails(String kind, String cardKey) {
        Node card = cardInTheMiddle(kind, cardKey);
        String title = kind + " Details";
        boolean opened = false;
        for (int tap = 1; tap <= 2 && !opened; tap++) {
            tapNode(card);
            opened = elementUtils.waitForPresence(Locators.description(title), tap == 1 ? 5 : 8);
        }
        if (!opened) {
            throw new IllegalStateException("Customer app: tapping the " + kind + " card did not open " + title + ". On screen: " + visibleMessages());
        }
        List<String> lines = new ArrayList<>();
        boolean after = false;
        for (Node n : snapshot()) {
            String d = n.desc().trim();
            if (d.equals(title)) { after = true; continue; }
            if (!after || d.isEmpty() || !n.id().isEmpty()) continue;
            if (d.equals("Dismiss")) break;
            lines.add(d);
        }
        tapRequired(Locators.id("m2" + kind + "_detailCloseBtn"), "the " + title + " close X");
        elementUtils.waitForAbsence(Locators.description(title), 8);
        String label = "Rejection".equals(kind) ? "Rejections" : "Scraps";
        int op = lines.indexOf("Operator"), team = lines.indexOf("Team"), time = lines.indexOf("Date & Time"), count = lines.indexOf(label);
        // "Setup to Production" carries the machine status chip ("Setup") between the event and the job sheet; others have none
        int sheet = 0;
        while (sheet < lines.size() && !lines.get(sheet).startsWith("#")) sheet++;
        if (sheet < 1 || sheet > 2 || op != sheet + 2 || team < 0 || time < 0 || count < 0 || count + 2 >= lines.size()) {
            throw new IllegalStateException("Customer app " + title + " is not event/[status]/job sheet/product/Operator/Team/Date & Time/" + label + "/rows: " + lines);
        }
        return new EntryDetails(lines.get(0), sheet == 2 ? lines.get(1) : "", lines.get(sheet).replaceFirst("^#", ""), lines.get(sheet + 1),
                lines.get(op + 1), lines.get(team + 1), lines.get(time + 1), lines.get(count + 1), lines.get(count + 2), lines.subList(count + 3, lines.size()));
    }

    /**
     * The card on screen between 22% and 72% of the height (at an edge, under the top bar or the "+", it takes no tap).
     * A card missing from a look is waited for (a busy view publishes its tree up to a second late - run 13, 2026-11-12:
     * a look right after a centring drag lacked it), then looked for above (the cards are read on the way down); a card
     * at an edge is dragged by its distance to the middle.
     */
    private Node cardInTheMiddle(String kind, String cardKey) {
        int w = screenSize().getWidth(), h = screenSize().getHeight();
        List<Node> nodes = snapshot();
        boolean reloaded = false;
        for (int attempt = 0; attempt < 8; attempt++) {
            Node card = byId(nodes, cardKey);
            if (card == null && byId(nodes, "machine2Page_addFabBtn") == null) {
                // the machine view reloads now and then (grey placeholder cards, no ids - run 40, 2026-11-17): it is
                // waited for without dragging, and it comes back at its top, so the card is then looked for below
                elementUtils.waitForPresence(Locators.id("machine2Page_addFabBtn"), 20);
                nodes = snapshot();
                card = byId(nodes, cardKey);
                reloaded = true;
            }
            if (card == null) {
                List<List<Node>> late = new ArrayList<>(List.of(nodes));
                elementUtils.waitUntilTrue("the " + kind + " card in a later look", 2, () -> {
                    late.set(0, snapshot());
                    return byId(late.get(0), cardKey) != null;
                });
                nodes = late.get(0);
                card = byId(nodes, cardKey);
            }
            if (card == null) {
                if (reloaded) pointerDrag(w / 2, (int) (h * 0.70), (int) (h * 0.35));
                else pointerDrag(w / 2, (int) (h * 0.40), (int) (h * 0.70));
                nodes = lookAfterDrag(position(nodes));
                continue;
            }
            if (card.midY() >= h * 0.22 && card.midY() <= h * 0.72) return card;
            // the content moves by the card's distance to the middle: a drag from half of it below the middle to half above
            int distance = Math.max(-(int) (h * 0.35), Math.min((int) (h * 0.35), card.midY() - h / 2));
            pointerDrag(w / 2, h / 2 + distance / 2, h / 2 - distance / 2);
            nodes = lookAfterDrag(position(nodes));
        }
        throw new IllegalStateException("Customer app machine view: the " + kind + " card " + cardKey + " could not be brought to the middle of the screen. On screen: " + visibleMessages());
    }

    private static boolean headerShown(List<Node> nodes, String header) {
        for (Node n : nodes) if (n.desc().contains(header)) return true;
        return false;
    }

    // ═══════════════════════════════════════════════════════
    //  MENU (⋮)
    // ═══════════════════════════════════════════════════════

    public List<String> menuItems() {
        openMenu();
        List<String> items = new ArrayList<>();
        for (Node n : byIdPattern(snapshot(), MENU_ITEM)) items.add(n.desc().trim());
        return items;
    }

    private void openMenu() {
        if (!byIdPattern(snapshot(), MENU_ITEM).isEmpty()) return;
        // a tap on ⋮ while the machine view is still loading is dropped: one more tap when the menu does not show
        for (int tap = 1; tap <= 2; tap++) {
            if (tap == 2 && !byIdPattern(snapshot(), MENU_ITEM).isEmpty()) return;
            tapRequired(Locators.id(MORE), "the machine view menu (⋮)");
            if (elementUtils.waitUntilTrue("the machine view menu", tap == 1 ? 5 : 10, () -> !byIdPattern(snapshot(), MENU_ITEM).isEmpty())) return;
        }
        throw new IllegalStateException("Customer app: the machine view menu did not open. On screen: " + visibleMessages());
    }

    public void openMenuItem(String label) {
        openMenu();
        for (Node n : byIdPattern(snapshot(), MENU_ITEM)) {
            if (n.desc().trim().equals(label)) {
                tapNode(n);
                if (!elementUtils.waitUntilTrue(label + " to open", 15, () -> byIdPattern(snapshot(), MENU_ITEM).isEmpty())) {
                    throw new IllegalStateException("Customer app: \"" + label + "\" did not open from the machine view menu. On screen: " + visibleMessages());
                }
                return;
            }
        }
        throw new IllegalStateException("Customer app machine view menu has no \"" + label + "\". It lists: " + menuItems());
    }

    /** A Product Setup Type subscribed to the machine: "#STA0001", "Half Setup", Machine Out "1m", Product Setup "1m". */
    public record SetupType(String code, String name, String machineOut, String productSetup) {
    }

    /**
     * ⋮ > Action Menus > Product Setup Type: a screen (not a popup) listing the subscribed setup types as
     * "#<code>\n<name>\n<machine out>\n<product setup>" (the HMI shows Full Setup "5m /4m" as Product Setup 4m, Machine
     * Out 5m), with the count under its subtitle. Left with its back arrow.
     */
    public List<SetupType> subscribedSetupTypes() {
        openMenuItem("Action Menus");
        if (!elementUtils.waitForPresence(Locators.id("confBottomSheet_productSetupType"), 10)) {
            throw new IllegalStateException("Customer app Action Menus has no Product Setup Type. On screen: " + visibleMessages());
        }
        tapRequired(Locators.id("confBottomSheet_productSetupType"), "Product Setup Type in Action Menus");
        if (!elementUtils.waitForPresence(Locators.idMatching("mcProdset_itemTile_\\d+"), 15)) {
            throw new IllegalStateException("Customer app: the Product Setup Type subscription lists nothing. On screen: " + visibleMessages());
        }
        List<Node> nodes = snapshot();
        List<SetupType> types = new ArrayList<>();
        for (Node n : byIdPattern(nodes, "mcProdset_itemTile_\\d+")) {
            String[] lines = n.desc().split("\n");
            if (lines.length < 4) throw new IllegalStateException("Customer app Product Setup Type row is not code/name/times: " + n.desc());
            types.add(new SetupType(lines[0].trim(), lines[1].trim(), lines[2].trim(), lines[3].trim()));
        }
        // The count is the first number after the subtitle in the screen's own order (it sits beside the heading).
        String count = "";
        boolean afterSubtitle = false;
        for (Node n : nodes) {
            if (n.desc().trim().equals("Select product setup types to subscribe for this machine.")) afterSubtitle = true;
            else if (afterSubtitle && n.desc().trim().matches("\\d+")) { count = n.desc().trim(); break; }
        }
        if (!count.equals(String.valueOf(types.size()))) {
            throw new IllegalStateException("Customer app Product Setup Type says \"" + count + "\" but lists " + types + " (the list may need scrolling)");
        }
        tapRequired(Locators.id("mcProdset_backBtn"), "the Product Setup Type back arrow");
        if (!isOpen(10) && !returnToMachineView()) {
            throw new IllegalStateException("Customer app: the Product Setup Type back arrow did not return to the machine view. On screen: " + visibleMessages());
        }
        return types;
    }

    /** ⋮ > Action Menus > Control Plan: the machine's own Control Plan (left with its back arrow or saved with Done). */
    public void openControlPlan() {
        openMenuItem("Action Menus");
        By item = Locators.id("confBottomSheet_controlPlan");
        // the sheet opens with its first items; Control Plan sits further down: once the sheet is there, drag until it
        // shows, looking once per drag (run 48, 2026-11-17: waiting 3 s for the item itself always ran out first)
        if (!elementUtils.waitForPresence(Locators.idMatching("confBottomSheet_.*"), 10)) {
            throw new IllegalStateException("Customer app: Action Menus opened no sheet. On screen: " + visibleMessages());
        }
        for (int i = 0; i < 6 && !elementUtils.isPresent(item); i++) {
            int h = screenSize().getHeight();
            pointerDrag(screenSize().getWidth() / 2, (int) (h * 0.85), (int) (h * 0.55));
        }
        tapRequired(item, "Control Plan in Action Menus");
        if (!elementUtils.waitForPresence(Locators.id("controlPlan_section_approvals"), 15)) {
            throw new IllegalStateException("Customer app: the machine's Control Plan did not open. On screen: " + visibleMessages());
        }
    }

    /**
     * On the open Control Plan: a check's summary line (Setup Verification = "SVA", First Piece Approval = "FPI", IPQC,
     * REJ, SCRAP), e.g. "At Setup Verification · By Role · With evidence"; "" when not shown.
     */
    public String openControlPlanSummary(String key) {
        Node n = byId(snapshot(), "controlPlan_summary_" + key);
        return n == null ? "" : n.desc().replace('\n', ' ').trim();
    }

    /**
     * ⋮ > Action Menus > Operator Team: the teams subscribed to the machine ("Operator Team Subscription n", rows
     * "<initial>\n#OPTA0003\n<team>"). The popup is closed with its X and the sheet with its scrim.
     */
    public List<String> subscribedOperatorTeams() {
        List<String> teams = new ArrayList<>();
        for (List<String> row : subscriptionRows("confBottomSheet_operatorTeam", "Operator Team Subscription")) teams.add(row.get(2));
        return teams;
    }

    /**
     * ⋮ > Action Menus > a subscription (Operator Team, Product Setup Type, Reason, ...): every row of its popup as its
     * description lines ("<initial>", "#<code>", "<name>", ...), checked against the count in the popup's title. The popup
     * is closed with its X and the sheet with its scrim.
     */
    public List<List<String>> subscriptionRows(String sheetItemId, String title) {
        openMenuItem("Action Menus");
        if (!elementUtils.waitForPresence(Locators.id(sheetItemId), 10)) {
            throw new IllegalStateException("Customer app Action Menus has no " + sheetItemId + ". On screen: " + visibleMessages());
        }
        tapRequired(Locators.id(sheetItemId), title + " in Action Menus");
        if (!elementUtils.waitForPresence(Locators.descriptionStartingWith(title), 10)) {
            throw new IllegalStateException("Customer app: " + title + " did not open. On screen: " + visibleMessages());
        }
        elementUtils.waitUntilTrue(title + " rows", 10, () -> {
            for (Node n : snapshot()) if (n.desc().split("\n").length >= 3 && n.desc().split("\n")[1].trim().matches("#[A-Z]+\\d+")) return true;
            return false;
        });
        List<List<String>> rows = new ArrayList<>();
        String count = "";
        for (Node n : snapshot()) {
            String[] lines = n.desc().split("\n");
            if (lines.length >= 3 && lines[1].trim().matches("#[A-Z]+\\d+")) rows.add(Arrays.stream(lines).map(String::trim).toList());
            if (lines.length >= 2 && lines[0].trim().equals(title)) count = lines[lines.length - 1].trim();
        }
        System.out.println("[App] " + title + " " + count + ": " + rows);
        if (rows.isEmpty() || !count.equals(String.valueOf(rows.size()))) {
            StringBuilder screen = new StringBuilder();
            for (Node n : snapshot()) if (!n.desc().isBlank() || !n.id().isBlank()) screen.append(n.id()).append('=').append(n.desc().replace('\n', '/')).append(" | ");
            throw new IllegalStateException("Customer app " + title + " says \"" + count + "\" but lists " + rows.size() + " rows " + rows + ". On screen: " + screen);
        }
        tapRequired(Locators.id("popupTitle_close"), "the " + title + " close X");
        elementUtils.waitForAbsence(Locators.descriptionStartingWith(title), 8);
        if (elementUtils.isPresent(Locators.description("Scrim"))) tapRequired(Locators.description("Scrim"), "the Action Menus scrim");
        elementUtils.waitForAbsence(Locators.id(sheetItemId), 8);
        return rows;
    }

    /**
     * After a login the app can put a "Setup Approval" popup over the dashboard for an approval still waiting for its
     * images ("#388 ... QA (Product Change) ... Add Image (0/10 Uploaded) ... Save", 2026-11-12). It has no close X: it
     * is closed on the dimmed area outside it - never with Save, which would send that approval. Returns what it read,
     * or null when no such popup is open.
     */
    public String closeSetupApprovalPopup() {
        List<Node> nodes = snapshot();
        Node title = byDesc(nodes, "Setup Approval");
        if (title == null) return null;
        StringBuilder text = new StringBuilder();
        for (Node n : nodes) if (!n.desc().isBlank() && n.top() >= title.top()) text.append(n.desc().replace('\n', ' ')).append(" | ");
        // the dimmed area above the popup
        tapAtRealistic(screenSize().getWidth() / 2, Math.max(260, title.top() - 120));
        if (!elementUtils.waitUntilTrue("the Setup Approval popup to close", 5, () -> byDesc(snapshot(), "Setup Approval") == null)) {
            throw new IllegalStateException("Customer app: a Setup Approval popup (an approval waiting for its images) covers the screen and"
                    + " did not close on the area outside it. It reads: " + text);
        }
        return text.toString();
    }

    /**
     * The popup opens a few seconds after the app comes up (a session start or a login): waits for it only while the app
     * is within those first secs, then closes it. Later in a run it is one look - run 48 (2026-11-17) waited the full 5 s
     * twice for a popup that could no longer come.
     */
    public String closeCheckApprovalPopupIfItAppears(int secs) {
        long left = secs * 1000L - hooks.AppHooks.msSinceAppCameUp();
        if (left > 0 && !elementUtils.waitForPresence(Locators.description("Check Approval"), (int) Math.ceil(left / 1000.0))) return null;
        return closeCheckApprovalPopup();
    }

    /**
     * The app puts a "Check Approval" popup in front of whatever is open when a Control Plan sign-off's evidence is
     * due or overdue (left by an earlier setup that never got its image). It is closed with its X; the text is
     * returned so the caller can log which sign-off it was (null when no popup is open).
     */
    public String closeCheckApprovalPopup() {
        List<Node> nodes = snapshot();
        Node title = byDesc(nodes, "Check Approval");
        if (title == null) return null;
        StringBuilder text = new StringBuilder();
        for (Node n : nodes) if (!n.desc().isBlank() && n.top() >= title.top()) text.append(n.desc().replace('\n', ' ')).append(" | ");
        Node close = byId(nodes, "cpEvidence_closeButton");
        if (close == null) throw new IllegalStateException("Customer app: a Check Approval popup is open and has no close X. It reads: " + text);
        tapNode(close);
        elementUtils.waitUntilTrue("the Check Approval popup to close", 8, () -> byDesc(snapshot(), "Check Approval") == null);
        return text.toString();
    }

    /** Taps the screen's own back arrow until the machine view is there again (never the system Back). */
    public boolean returnToMachineView() {
        for (int i = 0; i < 4; i++) {
            List<Node> nodes = snapshot();
            if (byDesc(nodes, "Check Approval") != null) {
                // the app's own Check Approval sits over any screen while an evidence is due; the screen behind (even the
                // machine view's ⋮) stays in the tree but takes no taps
                System.out.println("[App] closed the app's Check Approval popup to go on: " + closeCheckApprovalPopup());
                continue;
            }
            if (byId(nodes, MORE) != null) return true;
            Node back = null;
            for (Node n : nodes) if (n.id().matches("cpEvidence_closeButton|common_backButton|dataSync_backBtn|popupTitle_close|[a-zA-Z]+Dashboard_backBtn|machinesDashboard_backButton|manualHealthPage_backBtn|mcProdset_backBtn")) { back = n; break; }
            if (back == null) {
                // A menu or bottom sheet left open over the machine view (Action Menus, the ⋮ menu) closes on its scrim.
                Node scrim = null;
                for (Node n : nodes) if (n.desc().equals("Scrim") || n.desc().equals("Dismiss")) scrim = n;
                if (scrim != null) {
                    tapScrimToDismissOverlay();
                    elementUtils.waitUntilTrue("the overlay to close", 5, () -> !position(snapshot()).equals(position(nodes)));
                    continue;
                }
                // Not the machine view at all (the dashboard): nothing to wait for - run 48 (2026-11-17) waited 3 s here.
                if (byId(nodes, "dashboardPage_navOverview") != null && byIdPattern(nodes, "machine2Page_.*").isEmpty()) return false;
                // A refreshing machine view drops its ⋮ from the tree for a moment: wait for it while the view is there
                // (done the moment it shows), a short look on an unknown screen.
                int secs = byIdPattern(nodes, "machine2Page_.*").isEmpty() ? 3 : 15;
                return elementUtils.waitUntilTrue("the machine view", secs, () -> byId(snapshot(), MORE) != null);
            }
            tapNode(back);
            elementUtils.waitUntilTrue("the screen to change after its back arrow", 5, () -> !position(snapshot()).equals(position(nodes)));
        }
        return isOpen(2);
    }
}
