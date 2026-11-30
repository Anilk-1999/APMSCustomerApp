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
 * "Scrap entry", asked at the first piece approval (with a close X) and at Exit Production (without one): "Record scrap
 * quantities for this product · <entered> of <scraps> entered", a search field, one card per scrap (picture, name,
 * "Unit: <unit>", a value field that opens a side keypad with Next and Done), and one button at the bottom whose label
 * says what it does: "At least one scrap entry is required" (disabled), "Next" (first piece approval) or "Submit Scrap"
 * (Exit Production). The popup comes after the screen behind it in the HMI's tree.
 */
public class HmiScrapEntryPage extends HmiPage {

    public static final String TITLE = "Scrap entry";

    public boolean isOpen(int secs) {
        return waitFor("the scrap entry", secs, nodes -> first(nodes, text(TITLE)).isPresent()
                && first(nodes, n -> n.text().startsWith("Record scrap quantities")).isPresent() ? Boolean.TRUE : null) != null;
    }

    public boolean isClosed(int secs) {
        return waitFor("the scrap entry to close", secs, nodes -> first(nodes, text(TITLE)).isEmpty() ? Boolean.TRUE : null) != null;
    }

    private List<HmiNode> popup(List<HmiNode> nodes) {
        HmiNode heading = first(nodes, text(TITLE)).orElseThrow(() -> new IllegalStateException("HMI: no scrap entry. The HMI showed: " + visibleTexts()));
        return nodes.stream().filter(HmiNode::onScreen).filter(n -> n.index() > heading.index()).collect(Collectors.toList());
    }

    public String subtitle() {
        return subtitle(popup(screen()));
    }

    private static String subtitle(List<HmiNode> popup) {
        return popup.stream().filter(n -> n.text().startsWith("Record scrap quantities")).map(HmiNode::text).findFirst().orElse("");
    }

    private static final Pattern COUNTED = Pattern.compile(".* \\d+ of (\\d+) entered");

    /**
     * The scrap names once the popup shows as many cards as the line under its title counts, or the last reading after
     * secs. A card counts once its picture is in, and the pictures come one by one (run 20, 2026-11-13: the second of
     * the machine's two scraps was not in yet when the cards were read).
     */
    public List<String> scrapsOnceAllShown(int secs) {
        List<List<String>> last = new ArrayList<>(List.of(List.of()));
        waitFor("as many scrap cards as the line under the title counts", secs, nodes -> {
            List<HmiNode> popup = popup(nodes);
            last.set(0, scraps(popup));
            Matcher counted = COUNTED.matcher(subtitle(popup));
            return !last.get(0).isEmpty() && counted.matches() && last.get(0).size() == Integer.parseInt(counted.group(1)) ? Boolean.TRUE : null;
        });
        return last.get(0);
    }

    public boolean hasClose() {
        return popup(screen()).stream().anyMatch(desc("Close").and(n -> n.x() > 1100 && n.y() < 160));
    }

    public void close() {
        hmi.tap(popup(screen()).stream().filter(desc("Close").and(n -> n.x() > 1100 && n.y() < 160)).findFirst()
                .orElseThrow(() -> new IllegalStateException("HMI scrap entry has no close X. The HMI showed: " + visibleTexts())));
    }

    /** The scrap names, left to right: each card's picture is described with the scrap's name, the label under it repeats it. */
    public List<String> scraps() {
        return scraps(popup(screen()));
    }

    private static List<String> scraps(List<HmiNode> popup) {
        return popup.stream().filter(n -> !n.description().isEmpty() && n.text().isEmpty() && n.height() >= 80)
                .filter(picture -> popup.stream().anyMatch(n -> n.text().equals(picture.description()) && n.y() > picture.y()))
                .sorted(Comparator.comparingInt(HmiNode::y).thenComparingInt(HmiNode::x)).map(HmiNode::description).collect(Collectors.toList());
    }

    private Optional<HmiNode> nameLabel(List<HmiNode> popup, String scrap) {
        return popup.stream().filter(text(scrap).and(n -> n.description().isEmpty())).findFirst();
    }

    public String unit(String scrap) {
        List<HmiNode> popup = popup(screen());
        HmiNode name = nameLabel(popup, scrap).orElseThrow(() -> new IllegalStateException("HMI scrap entry: no scrap " + scrap + ". It lists " + scraps()));
        return popup.stream().filter(n -> Math.abs(n.x() - name.x()) < 10 && n.y() > name.y() && n.y() < name.y() + 50 && n.text().startsWith("Unit:"))
                .map(n -> n.text().substring("Unit:".length()).trim()).findFirst().orElse("");
    }

    private HmiNode field(List<HmiNode> popup, String scrap) {
        HmiNode name = nameLabel(popup, scrap).orElseThrow(() -> new IllegalStateException("HMI scrap entry: no scrap " + scrap + ". It lists " + scraps()));
        return popup.stream().filter(n -> n.role().equals("text") && Math.abs(n.x() - name.x()) < 10 && n.y() > name.y() && n.y() < name.y() + 100)
                .findFirst().orElseThrow(() -> new IllegalStateException("HMI scrap entry: no value field under " + scrap + ". The HMI showed: " + visibleTexts()));
    }

    /** The value in the scrap's field ("" while nothing is entered). */
    public String value(String scrap) {
        return field(popup(screen()), scrap).text();
    }

    /** Opens the scrap's keypad, types the value on it, closes it with Done and checks the field reads the value. */
    public void enter(String scrap, String value) {
        hmi.tap(field(popup(screen()), scrap));
        Predicate<HmiNode> key = n -> n.x() > 980 && n.width() < 20 && n.y() > 200 && n.y() < 500;
        // taps during the keypad's slide-in are lost: wait until it is at rest
        atRestFor("the scrap keypad", text("1").and(key), Duration.ofMillis(600));
        // keys from the popup only: the screen behind has a number on the keypad's rows (WAITING's "Critical" badge "2")
        List<HmiNode> nodes = popup(screen());
        for (char c : value.toCharArray()) {
            String label = String.valueOf(c);
            hmi.tap(nodes.stream().filter(text(label).and(key)).findFirst()
                    .orElseThrow(() -> new IllegalStateException("HMI scrap keypad has no key " + label + ". The HMI showed: " + visibleTexts())));
        }
        hmi.tap(popup(screen()).stream().filter(text("Done").and(n -> n.x() > 1100 && n.y() > 500)).findFirst()
                .orElseThrow(() -> new IllegalStateException("HMI scrap keypad has no Done. The HMI showed: " + visibleTexts())));
        String shown = waitFor(scrap + " to read " + value, 5, now -> {
            String v = field(popup(now), scrap).text();
            return v.equals(value) ? v : null;
        });
        if (shown == null) {
            throw new IllegalStateException("HMI scrap entry: typed " + value + " for " + scrap + " but its field reads \"" + value(scrap) + "\"");
        }
    }

    /**
     * The action button at the bottom: the rightmost one. A scrap entry the machine's Control Plan does not mandate shows
     * "Skip" left of "Submit Scrap" (HMI 2.0.8.2, Switch Job, 2026-11-17); the first one found was Skip, so a submit
     * would have skipped.
     */
    private Optional<HmiNode> bottomButton(List<HmiNode> popup) {
        return bottomButtons(popup).stream().reduce((left, right) -> right);
    }

    private static List<HmiNode> bottomButtons(List<HmiNode> popup) {
        // a button is one line, 52 px high; an HMI toast over the bottom row ("Manual Analog updated", 77 px, 2026-11-19) is not one
        return popup.stream().filter(n -> n.y() >= 640 && n.y() <= 700 && n.width() > 300 && n.height() <= 60 && !n.text().isEmpty())
                .sorted(java.util.Comparator.comparingInt(HmiNode::x)).toList();
    }

    /** The buttons at the bottom, left to right, as "label (enabled|disabled)". */
    public List<String> bottomButtonStates() {
        return bottomButtons(popup(screen())).stream().map(n -> n.text() + (n.enabled() ? " (enabled)" : " (disabled)")).toList();
    }

    /** Taps "Skip", offered when the machine's Control Plan does not mandate this event's scrap entry. */
    public void skip() {
        HmiNode skip = bottomButtons(popup(screen())).stream().filter(text("Skip")).findFirst()
                .orElseThrow(() -> new IllegalStateException("HMI scrap entry offers no Skip. Its buttons: " + bottomButtonStates()));
        tapUncovered(skip);
    }

    /** The label of the button at the bottom. */
    public String button() {
        return bottomButton(popup(screen())).map(HmiNode::text).orElse("");
    }

    public boolean buttonEnabled() {
        return bottomButton(popup(screen())).map(HmiNode::enabled).orElse(false);
    }

    public void tapButton() {
        hmi.tap(bottomButton(popup(screen())).orElseThrow(() -> new IllegalStateException("HMI scrap entry has no button at the bottom. The HMI showed: " + visibleTexts())));
    }
}
