package pageObject.hmi;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import hmi.HmiNode;

/**
 * The HMI's product setup: SELECT PRODUCT SETUP TYPE (one card per setup type subscribed to the machine; the card's
 * times are not in the accessibility tree), SELECT A JOB SHEET (job sheet cards by code, the first one pre-selected;
 * product cards described with "Setup verification required" when the setup needs approval), the "Start machine
 * setup?" popup with its countdown, and the SETUP screen: Product Setup Timer, the JOB SHEET block, Hold Setup (On Hold
 * reason, SETUP ON HOLD, RESUME SETUP), Exit Setup ("Exit Machine setup?", Exit reason) and the "Time completed" popup
 * with "Extend Product Setup +<time>" and "Custom time" (HRS / MIN / SEC drums).
 */
public class HmiProductSetupPage extends HmiPage {

    public static final String SETUP_TYPES_TITLE = "SELECT PRODUCT SETUP TYPE \\((\\d+)\\)";
    private static final Pattern TIMER = Pattern.compile("(\\d+)m:(\\d{2})s");

    // ═══════════════════════════════════════════════════════
    //  SELECT PRODUCT SETUP TYPE
    // ═══════════════════════════════════════════════════════

    public boolean setupTypesOpen(int secs) {
        return waitFor("SELECT PRODUCT SETUP TYPE", secs, nodes -> first(nodes, n -> n.text().matches(SETUP_TYPES_TITLE)).isPresent() ? Boolean.TRUE : null) != null;
    }

    public String setupTypesTitle() {
        return require("SELECT PRODUCT SETUP TYPE (n)", WAIT_SECS, n -> n.text().matches(SETUP_TYPES_TITLE)).text();
    }

    /** The setup type cards: the nodes after the title (the IDLE tiles can still be in the tree while the screen turns). */
    public List<String> setupTypes() {
        List<HmiNode> nodes = screen();
        HmiNode title = first(nodes, n -> n.text().matches(SETUP_TYPES_TITLE)).orElse(null);
        return title == null ? List.of() : setupTypeCards(nodes, title);
    }

    /**
     * The setup type cards once there are as many as the title counts: "SELECT PRODUCT SETUP TYPE (4)" comes a moment
     * before its cards (run 33, 2026-11-17, HMI 2.0.8.2: read at once, the list was empty while the screen showed 4).
     * What is shown when the count is not reached in time is returned, for the caller's assertion to name.
     */
    public List<String> setupTypesOnceAllShown(int secs) {
        List<String> all = waitFor("the setup type cards the title counts", secs, nodes -> {
            HmiNode title = first(nodes, n -> n.text().matches(SETUP_TYPES_TITLE)).orElse(null);
            if (title == null) return null;
            Matcher counted = Pattern.compile(SETUP_TYPES_TITLE).matcher(title.text());
            List<String> now = setupTypeCards(nodes, title);
            return counted.matches() && now.size() == Integer.parseInt(counted.group(1)) ? now : null;
        });
        return all != null ? all : setupTypes();
    }

    private static List<String> setupTypeCards(List<HmiNode> nodes, HmiNode title) {
        return nodes.stream().filter(HmiNode::onScreen).filter(n -> n.index() > title.index())
                .filter(n -> n.y() > 120 && n.y() < 680 && n.height() > 150 && !n.text().isEmpty() && n.text().equals(n.description()))
                .sorted(Comparator.comparingInt(HmiNode::y).thenComparingInt(HmiNode::x)).map(HmiNode::text).collect(Collectors.toList());
    }

    /**
     * Taps the card and waits until the HMI has taken the pick: "Continue" turns enabled. Run 47 (2026-11-17, 2.0.8.2)
     * tapped Continue 234 ms after the card, while it was still disabled - the tap was dropped and the screen stayed.
     */
    public void pickSetupType(String type) {
        hmi.tap(require("the setup type card " + type, WAIT_SECS, text(type).and(desc(type)).and(n -> n.height() > 150)));
        if (waitFor("\"Continue\" enabled after picking " + type, 5,
                nodes -> first(nodes, text("Continue").and(HmiNode::enabled)).isPresent() ? Boolean.TRUE : null) == null) {
            throw new IllegalStateException("HMI: \"Continue\" did not turn enabled within 5 s of picking the setup type " + type
                    + ", so the pick was not taken. The HMI showed: " + visibleTexts());
        }
    }

    // ═══════════════════════════════════════════════════════
    //  SELECT A JOB SHEET
    // ═══════════════════════════════════════════════════════

    /**
     * The selection screen opens in the view used last (the HMI remembers it): "SELECT A JOB SHEET" in Job Sheet View,
     * "SELECT A PRODUCT" in Product View. This waits for either and switches to Job Sheet View.
     */
    public boolean jobSheetsOpen(int secs) {
        String shown = waitFor("SELECT A JOB SHEET or SELECT A PRODUCT", secs, nodes -> first(nodes,
                n -> n.text().matches("SELECT A (JOB SHEET|PRODUCT) \\(\\d+\\)")).map(HmiNode::text).orElse(null));
        if (shown == null) return false;
        if (shown.startsWith("SELECT A PRODUCT")) {
            tap("Job Sheet View");
        }
        return waitFor("SELECT A JOB SHEET", 10, nodes -> first(nodes, n -> n.text().matches("SELECT A JOB SHEET \\(\\d+\\)")).isPresent() ? Boolean.TRUE : null) != null;
    }

    /** The same screen in Product View: "SELECT A PRODUCT (n)", the products, then "SELECT THE JOB SHEET (n)" for the one picked. */
    public boolean productViewOpen(int secs) {
        String shown = waitFor("SELECT A JOB SHEET or SELECT A PRODUCT", secs, nodes -> first(nodes,
                n -> n.text().matches("SELECT A (JOB SHEET|PRODUCT) \\(\\d+\\)")).map(HmiNode::text).orElse(null));
        if (shown == null) return false;
        if (shown.startsWith("SELECT A JOB SHEET")) {
            tap("Product View");
        }
        return waitFor("SELECT A PRODUCT", 10, nodes -> first(nodes, n -> n.text().matches("SELECT A PRODUCT \\(\\d+\\)")).isPresent() ? Boolean.TRUE : null) != null;
    }

    public String jobSheetsTitle() {
        return require("SELECT A JOB SHEET (n)", WAIT_SECS, n -> n.text().matches("SELECT A JOB SHEET \\(\\d+\\)")).text();
    }

    /** Job sheet cards: the code is the card's text (the cards scroll sideways; codes off screen are listed too). */
    public List<String> jobSheets() {
        return screen().stream().filter(n -> n.text().matches("JS\\d{2}[A-Z]\\d{4}") && n.height() > 100 && n.y() < 300)
                .sorted(Comparator.comparingInt(HmiNode::x)).map(HmiNode::text).collect(Collectors.toList());
    }

    /** The code above the products: the job sheet that is selected. */
    public String selectedJobSheet() {
        return require("the selected job sheet's code above its products", WAIT_SECS,
                n -> n.text().matches("JS\\d{2}[A-Z]\\d{4}") && n.y() > 280 && n.y() < 360 && n.height() < 60).text();
    }

    /** A job sheet created in the customer app moments ago reaches the HMI on "Refresh Job Sheet". */
    public void pickJobSheet(String code) {
        Predicate<HmiNode> card = text(code).and(n -> n.height() > 100 && n.y() < 300 && n.onScreen());
        if (waitFor("the job sheet card " + code, 5, nodes -> first(nodes, card).orElse(null)) == null) {
            hmi.tap(require("Refresh Job Sheet", WAIT_SECS, desc("Refresh Job Sheet")));
            if (waitFor("the job sheet card " + code + " after a refresh", 30, nodes -> first(nodes, card).orElse(null)) == null) {
                throw new IllegalStateException("HMI: the job sheet " + code + " is not listed, also after Refresh Job Sheet. Listed: " + jobSheets());
            }
        }
        HmiNode found = require("the job sheet card " + code, WAIT_SECS, card);
        if (found.x() > 1200) {
            throw new IllegalStateException("HMI: the job sheet " + code + " is off screen to the right (x " + found.x() + "); scrolling the list is not done yet");
        }
        if (found.x() + found.width() / 2 > 1200) {
            // partly on screen at the right edge (run 66, 2026-11-18: x 1093 with earlier runs' job sheets before it): the
            // tap goes on its visible part, and the check below proves it was this card that got selected
            hmi.tap(found.x() + (Math.min(found.x() + found.width(), 1270) - found.x()) / 2, found.y() + found.height() / 2);
        } else {
            hmi.tap(found);
        }
        if (waitFor(code + " selected", 5, nodes -> first(nodes, text(code).and(n -> n.y() > 280 && n.y() < 360)).isPresent() ? Boolean.TRUE : null) == null) {
            throw new IllegalStateException("HMI: tapping the job sheet " + code + " did not select it. The HMI showed: " + visibleTexts());
        }
    }

    /** Product cards of the selected job sheet: text = product, description = what it needs ("Setup verification required"). */
    public List<HmiNode> productCards() {
        return screen().stream().filter(HmiNode::onScreen)
                .filter(n -> n.y() > 340 && n.y() < 560 && n.height() > 120 && !n.text().isEmpty() && !n.description().isEmpty())
                .sorted(Comparator.comparingInt(HmiNode::x)).collect(Collectors.toList());
    }

    public List<String> products() {
        return productCards().stream().map(HmiNode::text).collect(Collectors.toList());
    }

    public String productNeeds(String product) {
        return productCards().stream().filter(n -> n.text().equals(HmiNode.normalize(product))).map(HmiNode::description).findFirst()
                .orElseThrow(() -> new IllegalStateException("HMI: no product card " + product + ". The HMI showed: " + visibleTexts()));
    }

    public boolean productSelected(String product) {
        List<HmiNode> nodes = screen();
        HmiNode card = first(nodes, text(product).and(n -> n.y() > 340 && n.height() > 120)).orElse(null);
        return card != null && first(nodes, text("SELECTED").and(n -> n.y() < card.y() && n.y() > card.y() - 20
                && n.x() > card.x() && n.x() < card.x() + card.width())).isPresent();
    }

    public void pickProduct(String product) {
        hmi.tap(require("the product card " + product, WAIT_SECS, text(product).and(n -> n.y() > 340 && n.height() > 120)));
        if (waitFor(product + " selected", 5, nodes -> productSelected(product) ? Boolean.TRUE : null) == null) {
            throw new IllegalStateException("HMI: tapping the product " + product + " did not select it. The HMI showed: " + visibleTexts());
        }
    }

    /** Product View, top row: one card per product (text = product, description = what it needs). */
    public List<HmiNode> productViewCards() {
        return screen().stream().filter(n -> n.y() > 120 && n.y() < 300 && n.height() > 120 && !n.text().isEmpty() && !n.description().isEmpty())
                .sorted(Comparator.comparingInt(HmiNode::x)).collect(Collectors.toList());
    }

    public String productViewTitle() {
        return require("SELECT A PRODUCT (n)", WAIT_SECS, n -> n.text().matches("SELECT A PRODUCT \\(\\d+\\)")).text();
    }

    public void pickProductInProductView(String product) {
        hmi.tap(require("the product card " + product, WAIT_SECS, text(product).and(n -> n.y() > 120 && n.y() < 300 && n.height() > 120)));
        if (waitFor("SELECT THE JOB SHEET for " + product, 5, nodes -> first(nodes, n -> n.text().matches("SELECT THE JOB SHEET \\(\\d+\\)")).isPresent() ? Boolean.TRUE : null) == null) {
            throw new IllegalStateException("HMI Product View: tapping " + product + " listed no job sheets. The HMI showed: " + visibleTexts());
        }
    }

    public String productViewJobSheetsTitle() {
        return require("SELECT THE JOB SHEET (n)", WAIT_SECS, n -> n.text().matches("SELECT THE JOB SHEET \\(\\d+\\)")).text();
    }

    /** Product View, bottom row: the job sheets of the product picked (codes, including those scrolled off to the side). */
    public List<String> productViewJobSheets() {
        return screen().stream().filter(n -> n.text().matches("JS\\d{2}[A-Z]\\d{4}") && n.y() > 360 && n.height() > 100)
                .sorted(Comparator.comparingInt(HmiNode::x)).map(HmiNode::text).collect(Collectors.toList());
    }

    public String dueDate() {
        return require("the job sheet's due date", WAIT_SECS, n -> n.text().startsWith("due ")).text();
    }

    // ═══════════════════════════════════════════════════════
    //  START MACHINE SETUP?
    // ═══════════════════════════════════════════════════════

    public boolean startPopupOpen(int secs) {
        return waitFor("Start machine setup?", secs, nodes -> first(nodes, text("Start machine setup?")).isPresent() ? Boolean.TRUE : null) != null;
    }

    public int startCountdown() {
        HmiNode title = require("Start machine setup?", WAIT_SECS, text("Start machine setup?"));
        return first(screen(), n -> n.text().matches("\\d{1,2}") && n.y() < title.y() && n.y() > title.y() - 120)
                .map(n -> Integer.parseInt(n.text())).orElse(-1);
    }

    public String startPopupBackButton() {
        HmiNode confirm = require("Confirm", WAIT_SECS, text("Confirm"));
        return first(screen(), n -> Math.abs(n.y() - confirm.y()) < 6 && n.x() < confirm.x() && !n.text().isEmpty())
                .map(HmiNode::text).orElse("");
    }

    // ═══════════════════════════════════════════════════════
    //  SETUP SCREEN
    // ═══════════════════════════════════════════════════════

    public String timerText() {
        HmiNode label = require("Product Setup Timer", WAIT_SECS, text("Product Setup Timer").and(n -> n.x() > 640));
        // after the setup verification the Machine Out Timer stands on the same row: keep to this label's column
        return first(screen(), n -> n.y() > label.y() && n.y() < label.y() + 50 && Math.abs(n.centerX() - label.centerX()) < 60
                && TIMER.matcher(n.text()).matches()).map(HmiNode::text).orElse("");
    }

    public int timerSeconds() {
        Matcher m = TIMER.matcher(timerText());
        if (!m.matches()) throw new IllegalStateException("HMI Product Setup Timer is not \"<m>m:<ss>s\". The HMI showed: " + visibleTexts());
        return Integer.parseInt(m.group(1)) * 60 + Integer.parseInt(m.group(2));
    }

    public String timerType() {
        HmiNode label = require("Product Setup Timer", WAIT_SECS, text("Product Setup Timer").and(n -> n.x() > 640));
        return first(screen(), n -> n.y() > label.y() + 60 && n.y() < label.y() + 100 && !n.text().isEmpty() && !TIMER.matcher(n.text()).matches())
                .map(HmiNode::text).orElse("");
    }

    /** A value of the JOB SHEET block: the text on the label's row, right of it. */
    public String jobSheetBlock(String label) {
        HmiNode heading = require("JOB SHEET", WAIT_SECS, text("JOB SHEET"));
        List<HmiNode> nodes = screen();
        HmiNode row = first(nodes, text(label).and(n -> n.y() > heading.y() && n.x() < 700)).orElseThrow(
                () -> new IllegalStateException("HMI JOB SHEET block has no \"" + label + "\". The HMI showed: " + visibleTexts()));
        return first(nodes, n -> Math.abs(n.y() - row.y()) < 4 && n.x() > row.x() + 100 && !n.text().isEmpty())
                .map(HmiNode::text).orElse("");
    }

    public boolean enabled(String button) {
        return first(screen(), text(button).and(n -> n.y() > 680)).map(HmiNode::enabled).orElse(false);
    }

    /**
     * SETUP after the raw materials: the RAW MATERIALS block's rows, each "<raw material>" and "<serial> · <quantity>"
     * on one line (e.g. ["RM Glass", "AUTO11111923-0-0 · 100 Kg"]); empty when SETUP shows no such block.
     */
    public List<List<String>> rawMaterialRows() {
        List<HmiNode> nodes = screen();
        HmiNode heading = first(nodes, text("RAW MATERIALS").and(n -> n.x() > 600)).orElse(null);
        if (heading == null) return List.of();
        int end = first(nodes, text("JOB SHEET").and(n -> n.x() > 600 && n.y() > heading.y())).map(HmiNode::y).orElse(heading.y() + 120);
        List<List<String>> rows = new ArrayList<>();
        // the block's own column only: an evidence popup over SETUP has labels on the same rows further left
        nodes.stream().filter(HmiNode::onScreen).filter(n -> n.y() > heading.y() + 20 && n.y() < end && n.x() >= heading.x() - 5
                        && n.x() < heading.x() + 20 && !n.text().isEmpty())
                .sorted(Comparator.comparingInt(HmiNode::y)).forEach(name -> rows.add(List.of(name.text(),
                        first(nodes, n -> Math.abs(n.y() - name.y()) < 4 && n.x() > name.x() + 100 && !n.text().isEmpty()).map(HmiNode::text).orElse(""))));
        return rows;
    }

    // ═══════════════════════════════════════════════════════
    //  TIME COMPLETED / CUSTOM TIME
    // ═══════════════════════════════════════════════════════

    public boolean timeCompletedOpen(int secs) {
        return waitFor("the Time completed popup", secs, nodes -> first(nodes, text("Time completed").and(n -> n.width() > 120)).isPresent()
                && first(nodes, n -> n.text().startsWith("Extend Product Setup +")).isPresent() ? Boolean.TRUE : null) != null;
    }

    public String extendButton() {
        return require("Extend Product Setup +<time>", WAIT_SECS, n -> n.text().startsWith("Extend Product Setup +")).text();
    }

    public String customExtendButton() {
        return require("Extend +<time>", WAIT_SECS, n -> n.text().matches("Extend \\+\\d+m:\\d{2}s")).text();
    }

    private static final Pattern CUSTOM = Pattern.compile("Extend \\+(\\d+)m:(\\d{2})s");

    private int customPart(String drum) {
        Matcher m = CUSTOM.matcher(customExtendButton());
        if (!m.matches()) throw new IllegalStateException("HMI CUSTOM TIME: the extend button is not \"Extend +<m>m:<ss>s\": " + customExtendButton());
        return Integer.parseInt(drum.equals("MIN") ? m.group(1) : m.group(2));
    }

    /**
     * Turns a CUSTOM TIME drum (MIN or SEC) by whole notches with the mouse wheel; positive = up the scale. A fast wheel
     * loses notches (30 gave 23), so the drum is turned, read back from the extend button and nudged until it moved by
     * exactly the notches asked.
     */
    public void turnCustomDrum(String drum, int notches) {
        HmiNode heading = require("the " + drum + " drum", WAIT_SECS, text(drum).and(n -> n.y() < 400));
        int target = customPart(drum) + notches;
        for (int attempt = 0; attempt < 6; attempt++) {
            int now = customPart(drum);
            if (now == target) return;
            int before = now;
            hmi.scroll(heading.centerX(), heading.y() + 100, target - now);
            waitFor("the " + drum + " drum to settle", 3, nodes -> {
                int a = customPart(drum);
                return a != before ? Boolean.TRUE : null;
            });
        }
        if (customPart(drum) != target) {
            throw new IllegalStateException("HMI CUSTOM TIME: the " + drum + " drum reads " + customPart(drum) + " after turning, expected " + target);
        }
    }
}
