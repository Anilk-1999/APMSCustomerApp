package pageObject.hmi;

import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import hmi.HmiNode;

/**
 * "Raw Materials (RM)", shown in SETUP once the setup verification is approved, and Switch Job's "Raw Materials" popup
 * ({@link #forSwitchJob()}). The setup's screen: "Add New Raw Material", then SELECTED
 * <n> (the cards picked, each with a Remove icon) and AVAILABLE <n> (cards described "Select"; "All serials are in use -
 * add a new one above." when none is left). A card shows the raw material's name; its serial is not in the HMI's
 * accessibility tree. Back and Continue (enabled once a serial is selected) at the bottom.
 */
public class HmiRawMaterialPage extends HmiPage {

    public static final String TITLE = "Raw Materials (RM)";
    /** Switch Job's popup, after its In-Process Quality Check (run 21, 2026-11-13): the new job sheet's serials. */
    public static final String SWITCH_JOB_TITLE = "Raw Materials";
    public static final String SWITCH_JOB_SUBTITLE = "Load serials for this product — pick an existing one or add new";
    /** Switch Job's footer line ("No materials loaded yet", "1 material loaded") and its button before a serial is picked. */
    private static final Pattern LOADED = Pattern.compile("No materials loaded yet|\\d+ materials? loaded");
    public static final String SWITCH_JOB_NOTHING_PICKED = "Select a raw material";
    private static final int CARD_MIN_HEIGHT = 100;

    private final String title;
    /** A text only this screen shows, to tell it from the other one: the setup's Continue, Switch Job's subtitle. */
    private final String mark;

    /** The setup's screen: "Raw Materials (RM)" with Back and Continue. */
    public HmiRawMaterialPage() {
        this(TITLE, "Continue");
    }

    private HmiRawMaterialPage(String title, String mark) {
        this.title = title;
        this.mark = mark;
    }

    /**
     * Switch Job's popup: "Raw Materials", "Load serials for this product - pick an existing one or add new", a close X,
     * the same Add New Raw Material, SELECTED and AVAILABLE cards as the setup's, a footer line and one button: "Select a
     * raw material" (disabled) until a serial is picked, then "Submit", which completes the switch.
     */
    public static HmiRawMaterialPage forSwitchJob() {
        return new HmiRawMaterialPage(SWITCH_JOB_TITLE, SWITCH_JOB_SUBTITLE);
    }

    /** The raw materials screen that is open now: Switch Job's popup when it shows, else the setup's screen. */
    public static HmiRawMaterialPage current() {
        HmiRawMaterialPage switchJob = forSwitchJob();
        return switchJob.isOpen(0) ? switchJob : new HmiRawMaterialPage();
    }

    public boolean isOpen(int secs) {
        return waitFor("the " + title + " screen", secs, nodes -> first(nodes, text(title)).isPresent()
                && first(nodes, text(mark)).isPresent() ? Boolean.TRUE : null) != null;
    }

    public boolean isClosed(int secs) {
        return waitFor("the " + title + " screen to close", secs, nodes -> first(nodes, text(title)).isEmpty() ? Boolean.TRUE : null) != null;
    }

    /** Switch Job's footer line: "No materials loaded yet" or "<n> material(s) loaded"; "" when not shown. */
    public String loadedLine() {
        return first(nodes(), n -> LOADED.matcher(n.text()).matches()).map(HmiNode::text).orElse("");
    }

    /** Switch Job's one button, right of the footer line: its label and whether it is enabled. */
    public HmiNode switchJobButton() {
        return require("the button right of the loaded line", WAIT_SECS, n -> n.y() > 640 && n.x() > 900 && n.width() > 150
                && (n.text().equals(SWITCH_JOB_NOTHING_PICKED) || n.text().equals("Submit")));
    }

    public String subtitle() {
        HmiNode title = require(this.title, WAIT_SECS, text(this.title));
        return first(nodes(), n -> n.y() > title.y() + 10 && n.y() < title.y() + 60 && !n.text().isEmpty()).map(HmiNode::text).orElse("");
    }

    /**
     * What the readers look at: the whole tree for the setup's screen; for Switch Job's popup only its own nodes, from its
     * title on - the Switch Job screen beneath it has SELECTED labels of its own, earlier in the tree.
     */
    private List<HmiNode> nodes() {
        List<HmiNode> all = screen();
        if (title.equals(TITLE)) return all;
        int from = all.stream().filter(HmiNode::onScreen).filter(text(title).and(n -> n.x() < 300 && n.y() < 160)).mapToInt(HmiNode::index)
                .findFirst().orElse(Integer.MAX_VALUE);
        return all.stream().filter(n -> n.index() >= from).collect(Collectors.toList());
    }

    /** The number next to "SELECTED" or "AVAILABLE", or -1 when that section is not shown. */
    public int count(String section) {
        List<HmiNode> nodes = nodes();
        return first(nodes, text(section)).flatMap(label -> first(nodes, n -> Math.abs(n.y() - label.y()) < 4 && n.x() > label.x() + label.width()
                && n.x() < label.x() + label.width() + 40 && n.text().matches("\\d+"))).map(n -> Integer.parseInt(n.text())).orElse(-1);
    }

    private List<HmiNode> cards(List<HmiNode> nodes, String section) {
        HmiNode label = first(nodes, text(section)).orElse(null);
        if (label == null) return List.of();
        int end = "SELECTED".equals(section) ? first(nodes, text("AVAILABLE")).map(HmiNode::y).orElse(Integer.MAX_VALUE) : Integer.MAX_VALUE;
        return nodes.stream().filter(HmiNode::onScreen).filter(n -> n.y() > label.y() && n.y() < end && n.height() >= CARD_MIN_HEIGHT
                && n.width() < 400 && !n.text().isEmpty()).sorted(Comparator.comparingInt(HmiNode::x)).collect(Collectors.toList());
    }

    public List<String> available() {
        return cards(nodes(), "AVAILABLE").stream().map(HmiNode::text).collect(Collectors.toList());
    }

    public List<String> selected() {
        return cards(nodes(), "SELECTED").stream().map(HmiNode::text).collect(Collectors.toList());
    }

    public String allInUseNote() {
        return first(nodes(), n -> n.text().startsWith("All serials are in use")).map(HmiNode::text).orElse("");
    }

    /** The USED cards: each "<serial> | <units>" (the line under its SERIAL NO and the units right of it). */
    public List<String> used() {
        List<HmiNode> nodes = nodes();
        return nodes.stream().filter(HmiNode::onScreen).filter(text("SERIAL NO"))
                .map(label -> {
                    String serial = first(nodes, n -> Math.abs(n.x() - label.x()) < 10 && n.y() > label.y() + 10 && n.y() < label.y() + 50 && !n.text().isEmpty())
                            .map(HmiNode::text).orElse("");
                    String units = first(nodes, n -> n.x() > label.x() + 150 && n.y() > label.y() && n.y() < label.y() + 40 && n.text().matches("\\d+(\\.\\d+)? \\S+"))
                            .map(HmiNode::text).orElse("");
                    return serial + " | " + units;
                }).collect(Collectors.toList());
    }

    private static final String ADD_FORM = "Choose a raw material, then enter its serial number and units.";

    /**
     * "Add New Raw Material": the raw material the form offers first, a serial number and its units typed in, then "Add
     * Raw Material"; waits until the new serial is AVAILABLE. Returns the raw material's name.
     */
    public String addNewSerial(String serial, String units) {
        int before = Math.max(0, count("AVAILABLE"));
        tap("Add New Raw Material");
        HmiNode subtitle = require("the Add New Raw Material form", WAIT_SECS, text(ADD_FORM));
        String rawMaterial = first(screen(), n -> n.y() > subtitle.y() + 50 && n.y() < subtitle.y() + 140 && n.width() > 300 && !n.text().isEmpty()
                && !n.text().equals("RAW MATERIAL")).map(HmiNode::text).orElse("");
        typeInto(0, serial);
        typeInto(1, units);
        hmi.tap(require("Add Raw Material", WAIT_SECS, text("Add Raw Material").and(HmiNode::enabled)));
        if (waitFor("the new serial to be AVAILABLE", 15, nodes -> first(nodes, text(ADD_FORM)).isEmpty() && count("AVAILABLE") > before ? Boolean.TRUE : null) == null) {
            throw new IllegalStateException("HMI raw materials: Add Raw Material did not make " + serial + " AVAILABLE. The HMI showed: " + visibleTexts());
        }
        System.out.println("[HMI] added the raw material serial " + serial + " (" + units + " units) of " + rawMaterial);
        return rawMaterial;
    }

    /** The form's text fields, left to right: serial number, units. The form moves while the keyboard opens, so they are read each time. */
    private void typeInto(int field, String value) {
        HmiNode subtitle = require("the Add New Raw Material form", WAIT_SECS, text(ADD_FORM));
        List<HmiNode> fields = screen().stream().filter(HmiNode::onScreen).filter(n -> n.role().equals("text") && n.y() > subtitle.y() + 100 && n.y() < subtitle.y() + 250)
                .sorted(Comparator.comparingInt(HmiNode::x)).collect(Collectors.toList());
        if (fields.size() < 2) throw new IllegalStateException("HMI Add New Raw Material: expected the serial number and units fields. The HMI showed: " + visibleTexts());
        hmi.tap(fields.get(field));
        hmi.typeText(value);
        int index = field;
        if (waitFor("the field to read " + value, 5, nodes -> {
            List<HmiNode> now = nodes.stream().filter(n -> n.role().equals("text") && n.y() > 400 && n.y() < 560).sorted(Comparator.comparingInt(HmiNode::x)).collect(Collectors.toList());
            return now.size() > index && now.get(index).text().equals(value) ? Boolean.TRUE : null;
        }) == null) {
            throw new IllegalStateException("HMI Add New Raw Material: typed \"" + value + "\" but the field does not read it. The HMI showed: " + visibleTexts());
        }
    }

    /** Picks the first available card with its select mark (the top-right corner of the card) and waits until it is selected. */
    public String selectFirstAvailable() {
        HmiNode card = cards(nodes(), "AVAILABLE").stream().findFirst()
                .orElseThrow(() -> new IllegalStateException("HMI raw materials: nothing AVAILABLE to select. The HMI showed: " + visibleTexts()));
        int before = Math.max(0, count("SELECTED"));
        hmi.tap(card.x() + card.width() - 30, card.y() + 34);
        if (waitFor(card.text() + " selected", 5, nodes -> count("SELECTED") > before ? Boolean.TRUE : null) == null) {
            throw new IllegalStateException("HMI raw materials: tapping " + card.text() + " did not select it. The HMI showed: " + visibleTexts());
        }
        return card.text();
    }
}
