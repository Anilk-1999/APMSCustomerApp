package pageObject.hmi;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import hmi.HmiNode;

/**
 * "Rejection Entry": "EVENT · Asked because of: <event>" (Setup to Production at the first piece approval, Exit From
 * Production at Exit Production), "Enter the rejected quantity for each reason.", the product, "Mandatory", one card per
 * rejection reason (picture, name, "Tap to enter" or the pieces entered), "<n> pcs rejected", "<entered> of <reasons>
 * reasons", and the button "Enter at least one rejection" (disabled) / "Submit Rejection". A reason's value opens a
 * keypad popup headed by the reason, showing the number typed, with Done. The first piece approval's entry has a close
 * X; Exit Production's has none.
 */
public class HmiRejectionEntryPage extends HmiPage {

    public static final String TITLE = "Rejection Entry";

    public boolean isOpen(int secs) {
        return waitFor("the rejection entry", secs, nodes -> first(nodes, text(TITLE)).isPresent()
                && first(nodes, n -> n.text().startsWith("Asked because of:")).isPresent() ? Boolean.TRUE : null) != null;
    }

    public boolean isClosed(int secs) {
        return waitFor("the rejection entry to close", secs, nodes -> first(nodes, text(TITLE)).isEmpty() ? Boolean.TRUE : null) != null;
    }

    /** The popup: from its EVENT line (above the title) on. */
    private List<HmiNode> popup(List<HmiNode> nodes) {
        HmiNode event = first(nodes, n -> n.text().startsWith("Asked because of:"))
                .orElseThrow(() -> new IllegalStateException("HMI: no rejection entry. The HMI showed: " + visibleTexts()));
        return nodes.stream().filter(HmiNode::onScreen).filter(n -> n.index() >= event.index() - 2).collect(Collectors.toList());
    }

    public String event() {
        return popup(screen()).stream().filter(n -> n.text().startsWith("Asked because of:")).map(n -> n.text().substring("Asked because of:".length()).trim())
                .findFirst().orElse("");
    }

    /** The label right of the title row: the product, then "Mandatory" when the entry cannot be skipped. */
    public List<String> titleRow() {
        List<HmiNode> popup = popup(screen());
        HmiNode title = popup.stream().filter(text(TITLE)).findFirst().orElseThrow();
        return popup.stream().filter(n -> n.x() > 600 && Math.abs(n.centerY() - (title.y() + 25)) < 20 && !n.text().isEmpty())
                .sorted(Comparator.comparingInt(HmiNode::x)).map(HmiNode::text).collect(Collectors.toList());
    }

    public boolean hasClose() {
        return popup(screen()).stream().anyMatch(desc("Close").and(n -> n.x() > 1100 && n.y() < 180));
    }

    public void close() {
        hmi.tap(popup(screen()).stream().filter(desc("Close").and(n -> n.x() > 1100 && n.y() < 180)).findFirst()
                .orElseThrow(() -> new IllegalStateException("HMI rejection entry has no close X. The HMI showed: " + visibleTexts())));
    }

    public List<String> reasons() {
        return reasons(popup(screen()));
    }

    private static final Pattern COUNTED = Pattern.compile("\\d+ of (\\d+) reasons");

    /**
     * The reason names once the popup shows as many cards as its "<entered> of <reasons> reasons" line counts, or the last
     * reading after secs: like the scrap entry's, a card counts once its picture is in (run 20, 2026-11-13).
     */
    public List<String> reasonsOnceAllShown(int secs) {
        List<List<String>> last = new ArrayList<>(List.of(List.of()));
        waitFor("as many rejection reason cards as the totals count", secs, nodes -> {
            List<HmiNode> popup = popup(nodes);
            last.set(0, reasons(popup));
            Integer counted = totals(popup).stream().map(COUNTED::matcher).filter(Matcher::matches).map(m -> Integer.parseInt(m.group(1)))
                    .findFirst().orElse(null);
            return !last.get(0).isEmpty() && counted != null && last.get(0).size() == counted ? Boolean.TRUE : null;
        });
        return last.get(0);
    }

    /**
     * A card is its name with its value box right under it ("Tap to enter", or the number entered). The picture is not
     * required: a reason without an image shows a default icon that has no node (run 55, 2026-11-18: "material" was not
     * counted, so 1 card against the HMI's "0 of 2 reasons"). The totals at the bottom (y >= 640) are not cards.
     */
    private static List<String> reasons(List<HmiNode> popup) {
        return popup.stream().filter(n -> !n.text().isEmpty() && n.description().isEmpty() && n.y() > 250 && n.y() < 640)
                .filter(name -> popup.stream().anyMatch(v -> Math.abs(v.x() - name.x()) < 10 && v.y() > name.y() + 20 && v.y() < name.y() + 90
                        && v.width() >= 150 && !v.text().isEmpty()))
                .sorted(Comparator.comparingInt(HmiNode::y).thenComparingInt(HmiNode::x)).map(HmiNode::text).collect(Collectors.toList());
    }

    private HmiNode valueLabel(List<HmiNode> popup, String reason) {
        HmiNode name = popup.stream().filter(text(reason).and(n -> n.description().isEmpty() && n.y() > 250)).findFirst()
                .orElseThrow(() -> new IllegalStateException("HMI rejection entry: no reason " + reason + ". It lists " + reasons()));
        return popup.stream().filter(n -> Math.abs(n.x() - name.x()) < 10 && n.y() > name.y() + 20 && n.y() < name.y() + 90 && !n.text().isEmpty())
                .findFirst().orElseThrow(() -> new IllegalStateException("HMI rejection entry: nothing under " + reason + ". The HMI showed: " + visibleTexts()));
    }

    /** "Tap to enter", or the pieces entered for the reason. */
    public String value(String reason) {
        return valueLabel(popup(screen()), reason).text();
    }

    private static final Predicate<HmiNode> KEY = n -> n.width() >= 100 && n.width() <= 140 && n.height() >= 50 && n.height() <= 60;

    /** Opens the reason's keypad, types the pieces one key at a time (its display is read back each time), and taps Done. */
    public void enter(String reason, String pieces) {
        Predicate<HmiNode> keypadHeader = text(reason).and(n -> n.x() > 400 && n.y() < 250);
        if (first(screen(), keypadHeader).isEmpty()) hmi.tap(valueLabel(popup(screen()), reason));
        HmiNode header = require("the keypad headed " + reason, WAIT_SECS, keypadHeader);
        atRestFor("the rejection keypad", text("1").and(KEY), Duration.ofMillis(600));
        if (!display(screen(), header).matches("0?")) {
            // a keypad left open with digits in it (an interrupted entry): cleared first
            hmi.tap(require("the rejection keypad's C", WAIT_SECS, text("C").and(KEY)));
            if (waitFor("the rejection keypad to clear", 3, nodes -> display(nodes, header).matches("0?") ? Boolean.TRUE : null) == null) {
                throw new IllegalStateException("HMI rejection keypad: C did not clear \"" + display(screen(), header) + "\"");
            }
        }
        StringBuilder typed = new StringBuilder();
        for (char c : pieces.toCharArray()) {
            String label = String.valueOf(c);
            hmi.tap(first(screen(), text(label).and(KEY)).orElseThrow(() -> new IllegalStateException("HMI rejection keypad has no key " + label)));
            typed.append(c);
            String want = String.valueOf(Integer.parseInt(typed.toString()));
            if (waitFor("the rejection keypad to show " + want, 3, nodes -> display(nodes, header).equals(want) ? Boolean.TRUE : null) == null) {
                throw new IllegalStateException("HMI rejection keypad: after key " + label + " it shows \"" + display(screen(), header) + "\", expected " + want);
            }
        }
        hmi.tap(require("the rejection keypad's Done", WAIT_SECS, text("Done").and(n -> n.width() > 300 && n.x() > 400)));
        String shown = waitFor(reason + " to read " + pieces, 5, nodes -> valueLabel(popup(nodes), reason).text().equals(pieces) ? pieces : null);
        if (shown == null) throw new IllegalStateException("HMI rejection entry: entered " + pieces + " for " + reason + " but it reads \"" + value(reason) + "\"");
    }

    /**
     * The number the keypad shows, on the row under its header and within the keypad's own column: the screen behind
     * has numbers on that row too (WAITING's "Critical" badge).
     */
    private static String display(List<HmiNode> nodes, HmiNode header) {
        return nodes.stream().filter(n -> n.index() > header.index() && n.x() >= header.x() && n.x() < header.x() + 420
                && n.y() > header.y() + 20 && n.y() < header.y() + 80 && n.text().matches("\\d+")).map(HmiNode::text).findFirst().orElse("");
    }

    /** "2 pcs rejected" and "1 of 1 reasons" at the bottom left. */
    public List<String> totals() {
        return totals(popup(screen()));
    }

    private static List<String> totals(List<HmiNode> popup) {
        return popup.stream().filter(n -> n.y() >= 650 && n.y() <= 700 && n.x() < 300 && !n.text().isEmpty())
                .sorted(Comparator.comparingInt(HmiNode::y)).map(HmiNode::text).collect(Collectors.toList());
    }

    /** The buttons at the bottom right, left to right ("Skip" comes left of the submit button when the entry is optional). */
    private static List<HmiNode> bottomButtons(List<HmiNode> popup) {
        // a button is one line, 56 px high at most; an HMI toast over the bottom row (77 px) is not one
        return popup.stream().filter(n -> n.y() >= 640 && n.y() <= 700 && n.width() >= 150 && n.height() <= 60 && n.x() > 300 && !n.text().isEmpty())
                .sorted(Comparator.comparingInt(HmiNode::x)).collect(Collectors.toList());
    }

    /** The action button: the rightmost one at the bottom (the scrap entry's Skip was once taken for its submit, 2026-11-17). */
    private Optional<HmiNode> bottomButton(List<HmiNode> popup) {
        return bottomButtons(popup).stream().reduce((left, right) -> right);
    }

    /** The buttons at the bottom, left to right, as "label (enabled|disabled)". */
    public List<String> bottomButtonStates() {
        return bottomButtons(popup(screen())).stream().map(n -> n.text() + (n.enabled() ? " (enabled)" : " (disabled)")).collect(Collectors.toList());
    }

    /** Taps "Skip", offered when the machine's Control Plan does not mandate this event's rejection entry. */
    public void skip() {
        HmiNode skip = bottomButtons(popup(screen())).stream().filter(text("Skip")).findFirst()
                .orElseThrow(() -> new IllegalStateException("HMI rejection entry offers no Skip. Its buttons: " + bottomButtonStates()));
        tapUncovered(skip);
    }

    public String button() {
        return bottomButton(popup(screen())).map(HmiNode::text).orElse("");
    }

    public boolean buttonEnabled() {
        return bottomButton(popup(screen())).map(HmiNode::enabled).orElse(false);
    }

    public void tapButton() {
        hmi.tap(bottomButton(popup(screen())).orElseThrow(() -> new IllegalStateException("HMI rejection entry has no button at the bottom. The HMI showed: " + visibleTexts())));
    }
}
